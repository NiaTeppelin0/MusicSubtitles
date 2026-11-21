#define WIN32_LEAN_AND_MEAN
#define COBJMACROS
#include <windows.h>
#include <mmdeviceapi.h>
#include <audioclient.h>
#include <mmreg.h>
#include <math.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#ifndef M_PI
#define M_PI 3.14159265358979323846
#endif

static const GUID CLSID_MMDeviceEnumerator_Local = {
    0xbcde0395, 0xe52f, 0x467c, {0x8e, 0x3d, 0xc4, 0x57, 0x92, 0x91, 0x69, 0x2e}
};
static const GUID IID_IMMDeviceEnumerator_Local = {
    0xa95664d2, 0x9614, 0x4f35, {0xa7, 0x46, 0xde, 0x8d, 0xb6, 0x36, 0x17, 0xe6}
};
static const GUID IID_IAudioClient_Local = {
    0x1cb9ad4c, 0xdbfa, 0x4c32, {0xb1, 0x78, 0xc2, 0xf5, 0x68, 0xa7, 0x03, 0xb2}
};
static const GUID IID_IAudioCaptureClient_Local = {
    0xc8adbd64, 0xe71e, 0x48a0, {0xa4, 0xde, 0x18, 0x5c, 0x39, 0x5c, 0xd3, 0x17}
};
static const GUID KSDATAFORMAT_SUBTYPE_IEEE_FLOAT_Local = {
    0x00000003, 0x0000, 0x0010, {0x80, 0x00, 0x00, 0xaa, 0x00, 0x38, 0x9b, 0x71}
};
static const GUID KSDATAFORMAT_SUBTYPE_PCM_Local = {
    0x00000001, 0x0000, 0x0010, {0x80, 0x00, 0x00, 0xaa, 0x00, 0x38, 0x9b, 0x71}
};

static volatile LONG g_running = 1;
static HANDLE g_hOut = INVALID_HANDLE_VALUE;
static HANDLE g_hParent = NULL;

static int guid_eq(const GUID *a, const GUID *b) {
    return memcmp(a, b, sizeof(GUID)) == 0;
}

static void write_telemetry(double rms, double bassRms, double highRms) {
    if (g_hOut == INVALID_HANDLE_VALUE) {
        return;
    }
    if (rms < 0.0) rms = 0.0;
    if (rms > 1.0) rms = 1.0;
    if (bassRms < 0.0) bassRms = 0.0;
    if (bassRms > 1.0) bassRms = 1.0;
    if (highRms < 0.0) highRms = 0.0;
    if (highRms > 1.0) highRms = 1.0;
    char buf[96];
    int n = snprintf(buf, sizeof(buf), "%.4f %.4f %.4f\n", rms, bassRms, highRms);
    if (n <= 0) {
        return;
    }
    DWORD written = 0;
    if (!WriteFile(g_hOut, buf, (DWORD)n, &written, NULL)) {
        InterlockedExchange(&g_running, 0);
    }
}

static DWORD WINAPI stdin_watcher_thread(LPVOID param) {
    (void)param;
    HANDLE hIn = GetStdHandle(STD_INPUT_HANDLE);
    if (hIn == INVALID_HANDLE_VALUE || hIn == NULL) {
        return 0;
    }
    char buf[256];
    char line[256];
    int lineLen = 0;
    while (InterlockedCompareExchange(&g_running, 1, 1) != 0) {
        DWORD readBytes = 0;
        BOOL ok = ReadFile(hIn, buf, sizeof(buf), &readBytes, NULL);
        if (!ok || readBytes == 0) {
            InterlockedExchange(&g_running, 0);
            break;
        }
        for (DWORD i = 0; i < readBytes; i++) {
            char c = buf[i];
            if (c == '\n' || c == '\r') {
                line[lineLen] = '\0';
                if (_stricmp(line, "exit") == 0 || _stricmp(line, "quit") == 0) {
                    InterlockedExchange(&g_running, 0);
                    return 0;
                }
                lineLen = 0;
            } else if (lineLen < (int)(sizeof(line) - 1)) {
                line[lineLen++] = c;
            }
        }
    }
    return 0;
}

static int parent_dead(void) {
    if (g_hParent != NULL) {
        if (WaitForSingleObject(g_hParent, 0) == WAIT_OBJECT_0) {
            return 1;
        }
    }
    return 0;
}

typedef enum {
    FMT_UNKNOWN = 0,
    FMT_FLOAT32 = 1,
    FMT_PCM16 = 2,
    FMT_PCM32 = 3
} SampleKind;

static SampleKind detect_sample_kind(const WAVEFORMATEX *pwfx) {
    if (!pwfx) {
        return FMT_UNKNOWN;
    }
    if (pwfx->wFormatTag == WAVE_FORMAT_IEEE_FLOAT && pwfx->wBitsPerSample == 32) {
        return FMT_FLOAT32;
    }
    if (pwfx->wFormatTag == WAVE_FORMAT_PCM) {
        if (pwfx->wBitsPerSample == 16) return FMT_PCM16;
        if (pwfx->wBitsPerSample == 32) return FMT_PCM32;
        return FMT_UNKNOWN;
    }
    if (pwfx->wFormatTag == WAVE_FORMAT_EXTENSIBLE && pwfx->cbSize >= 22) {
        const WAVEFORMATEXTENSIBLE *ext = (const WAVEFORMATEXTENSIBLE *)pwfx;
        if (guid_eq(&ext->SubFormat, &KSDATAFORMAT_SUBTYPE_IEEE_FLOAT_Local) && pwfx->wBitsPerSample == 32) {
            return FMT_FLOAT32;
        }
        if (guid_eq(&ext->SubFormat, &KSDATAFORMAT_SUBTYPE_PCM_Local)) {
            if (pwfx->wBitsPerSample == 16) return FMT_PCM16;
            if (pwfx->wBitsPerSample == 32) return FMT_PCM32;
        }
    }
    return FMT_UNKNOWN;
}

int WINAPI WinMain(HINSTANCE hInst, HINSTANCE hPrev, LPSTR lpCmdLine, int nCmdShow) {
    (void)hInst;
    (void)hPrev;
    (void)nCmdShow;

    g_hOut = GetStdHandle(STD_OUTPUT_HANDLE);

    if (lpCmdLine != NULL) {
        while (*lpCmdLine == ' ' || *lpCmdLine == '\t') {
            lpCmdLine++;
        }
        if (*lpCmdLine != '\0') {
            unsigned long pid = strtoul(lpCmdLine, NULL, 10);
            if (pid > 0) {
                g_hParent = OpenProcess(SYNCHRONIZE, FALSE, (DWORD)pid);
            }
        }
    }

    HANDLE hStdinThread = CreateThread(NULL, 0, stdin_watcher_thread, NULL, 0, NULL);

    HRESULT hr = CoInitializeEx(NULL, COINIT_MULTITHREADED);
    int comInited = SUCCEEDED(hr) || hr == RPC_E_CHANGED_MODE;

    while (InterlockedCompareExchange(&g_running, 1, 1) != 0) {
        if (parent_dead()) {
            InterlockedExchange(&g_running, 0);
            break;
        }

        IMMDeviceEnumerator *pEnum = NULL;
        IMMDevice *pDevice = NULL;
        IAudioClient *pAudioClient = NULL;
        IAudioCaptureClient *pCaptureClient = NULL;
        WAVEFORMATEX *pwfx = NULL;

        hr = CoCreateInstance(&CLSID_MMDeviceEnumerator_Local, NULL, CLSCTX_ALL, &IID_IMMDeviceEnumerator_Local, (void **)&pEnum);
        if (FAILED(hr) || !pEnum) {
            Sleep(300);
            continue;
        }

        hr = IMMDeviceEnumerator_GetDefaultAudioEndpoint(pEnum, eRender, eConsole, &pDevice);
        if (FAILED(hr) || !pDevice) {
            IMMDeviceEnumerator_Release(pEnum);
            Sleep(300);
            continue;
        }

        hr = IMMDevice_Activate(pDevice, &IID_IAudioClient_Local, CLSCTX_ALL, NULL, (void **)&pAudioClient);
        if (FAILED(hr) || !pAudioClient) {
            IMMDevice_Release(pDevice);
            IMMDeviceEnumerator_Release(pEnum);
            Sleep(300);
            continue;
        }

        hr = IAudioClient_GetMixFormat(pAudioClient, &pwfx);
        if (FAILED(hr) || !pwfx) {
            IAudioClient_Release(pAudioClient);
            IMMDevice_Release(pDevice);
            IMMDeviceEnumerator_Release(pEnum);
            Sleep(300);
            continue;
        }

        SampleKind kind = detect_sample_kind(pwfx);
        int sr = (int)pwfx->nSamplesPerSec;
        if (sr < 8000) sr = 8000;
        if (sr > 384000) sr = 384000;
        int channels = (int)pwfx->nChannels;
        if (channels < 1) channels = 1;
        if (channels > 16) channels = 16;

        hr = IAudioClient_Initialize(
            pAudioClient,
            AUDCLNT_SHAREMODE_SHARED,
            AUDCLNT_STREAMFLAGS_LOOPBACK,
            1000000,
            0,
            pwfx,
            NULL
        );
        if (FAILED(hr)) {
            CoTaskMemFree(pwfx);
            IAudioClient_Release(pAudioClient);
            IMMDevice_Release(pDevice);
            IMMDeviceEnumerator_Release(pEnum);
            Sleep(300);
            continue;
        }

        hr = IAudioClient_GetService(pAudioClient, &IID_IAudioCaptureClient_Local, (void **)&pCaptureClient);
        if (FAILED(hr) || !pCaptureClient) {
            CoTaskMemFree(pwfx);
            IAudioClient_Release(pAudioClient);
            IMMDevice_Release(pDevice);
            IMMDeviceEnumerator_Release(pEnum);
            Sleep(300);
            continue;
        }

        hr = IAudioClient_Start(pAudioClient);
        if (FAILED(hr)) {
            IAudioCaptureClient_Release(pCaptureClient);
            CoTaskMemFree(pwfx);
            IAudioClient_Release(pAudioClient);
            IMMDevice_Release(pDevice);
            IMMDeviceEnumerator_Release(pEnum);
            Sleep(300);
            continue;
        }

        double alpha140 = 1.0 - exp(-2.0 * M_PI * 140.0 / (double)sr);
        double alpha400 = 1.0 - exp(-2.0 * M_PI * 400.0 / (double)sr);
        double lp140a = 0.0;
        double lp140b = 0.0;
        double lp400 = 0.0;
        double sumSqTotal = 0.0;
        double sumSqBass = 0.0;
        double sumSqHigh = 0.0;
        int winFrames = 0;
        int targetWinFrames = sr / 50;
        if (targetWinFrames < 1) targetWinFrames = 1;
        DWORD lastEmitTick = GetTickCount();

        while (InterlockedCompareExchange(&g_running, 1, 1) != 0) {
            if (parent_dead()) {
                InterlockedExchange(&g_running, 0);
                break;
            }

            UINT32 packetLength = 0;
            hr = IAudioCaptureClient_GetNextPacketSize(pCaptureClient, &packetLength);
            if (FAILED(hr)) {
                break;
            }

            if (packetLength == 0) {
                DWORD nowTick = GetTickCount();
                if (nowTick - lastEmitTick >= 80) {
                    write_telemetry(0.0, 0.0, 0.0);
                    lastEmitTick = nowTick;
                }
                Sleep(10);
                continue;
            }

            while (packetLength > 0 && InterlockedCompareExchange(&g_running, 1, 1) != 0) {
                BYTE *pData = NULL;
                UINT32 numFrames = 0;
                DWORD flags = 0;
                hr = IAudioCaptureClient_GetBuffer(pCaptureClient, &pData, &numFrames, &flags, NULL, NULL);
                if (FAILED(hr)) {
                    packetLength = 0;
                    break;
                }

                int silent = (flags & AUDCLNT_BUFFERFLAGS_SILENT) != 0 || pData == NULL || kind == FMT_UNKNOWN;
                for (UINT32 f = 0; f < numFrames; f++) {
                    double mono = 0.0;
                    if (!silent) {
                        if (kind == FMT_FLOAT32) {
                            const float *fp = (const float *)pData + (size_t)f * (size_t)channels;
                            for (int ch = 0; ch < channels; ch++) {
                                float v = fp[ch];
                                if (v == v) {
                                    mono += (double)v;
                                }
                            }
                            mono /= (double)channels;
                        } else if (kind == FMT_PCM16) {
                            const short *sp = (const short *)pData + (size_t)f * (size_t)channels;
                            for (int ch = 0; ch < channels; ch++) {
                                mono += (double)sp[ch] / 32768.0;
                            }
                            mono /= (double)channels;
                        } else if (kind == FMT_PCM32) {
                            const int *ip = (const int *)pData + (size_t)f * (size_t)channels;
                            for (int ch = 0; ch < channels; ch++) {
                                mono += (double)ip[ch] / 2147483648.0;
                            }
                            mono /= (double)channels;
                        }
                    }

                    lp140a += alpha140 * (mono - lp140a);
                    lp140b += alpha140 * (lp140a - lp140b);
                    double bass = lp140b;

                    lp400 += alpha400 * (mono - lp400);
                    double high = mono - lp400;

                    sumSqTotal += mono * mono;
                    sumSqBass += bass * bass;
                    sumSqHigh += high * high;
                    winFrames++;

                    if (winFrames >= targetWinFrames) {
                        double rms = sqrt(sumSqTotal / (double)winFrames);
                        double bassRms = sqrt(sumSqBass / (double)winFrames);
                        double highRms = sqrt(sumSqHigh / (double)winFrames);
                        write_telemetry(rms, bassRms, highRms);
                        lastEmitTick = GetTickCount();
                        sumSqTotal = 0.0;
                        sumSqBass = 0.0;
                        sumSqHigh = 0.0;
                        winFrames = 0;
                    }
                }

                IAudioCaptureClient_ReleaseBuffer(pCaptureClient, numFrames);
                if (InterlockedCompareExchange(&g_running, 1, 1) == 0) {
                    break;
                }
                hr = IAudioCaptureClient_GetNextPacketSize(pCaptureClient, &packetLength);
                if (FAILED(hr)) {
                    packetLength = 0;
                    break;
                }
            }
            if (FAILED(hr)) {
                break;
            }
        }

        IAudioClient_Stop(pAudioClient);
        IAudioCaptureClient_Release(pCaptureClient);
        CoTaskMemFree(pwfx);
        IAudioClient_Release(pAudioClient);
        IMMDevice_Release(pDevice);
        IMMDeviceEnumerator_Release(pEnum);

        if (InterlockedCompareExchange(&g_running, 1, 1) != 0) {
            Sleep(300);
        }
    }

    if (comInited) {
        CoUninitialize();
    }
    if (hStdinThread != NULL) {
        WaitForSingleObject(hStdinThread, 250);
        CloseHandle(hStdinThread);
    }
    if (g_hParent != NULL) {
        CloseHandle(g_hParent);
    }
    return 0;
}
