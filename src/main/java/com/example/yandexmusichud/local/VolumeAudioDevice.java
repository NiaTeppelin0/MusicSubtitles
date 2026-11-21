package com.example.yandexmusichud.local;

import com.example.yandexmusichud.audio.AudioDropDetector;
import com.example.yandexmusichud.config.HudConfig;
import java.lang.reflect.Field;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.JavaSoundAudioDevice;

public class VolumeAudioDevice extends JavaSoundAudioDevice {
    private static final Field SOURCE_FIELD;
    private volatile float volume = 1.0f;
    private byte[] pcmOutBuffer = new byte[16384];
    private volatile int sampleRate = 44100;
    private volatile int channels = 2;

    static {
        Field f = null;
        try {
            f = JavaSoundAudioDevice.class.getDeclaredField("source");
            f.setAccessible(true);
        } catch (Throwable ignored) {
        }
        SOURCE_FIELD = f;
    }

    public void setVolume(float volume) {
        this.volume = Math.max(0.0f, Math.min(2.0f, volume));
    }

    public float getVolume() {
        return this.volume;
    }

    public double getPlaybackRate() {
        return 1.0;
    }

    public static int encodeShortsToLe16Pcm(short[] samples, int offs, int len, float volume, byte[] outBytes) {
        if (samples == null || outBytes == null || len <= 0 || offs < 0 || offs >= samples.length) {
            return 0;
        }
        int available = Math.min(len, samples.length - offs);
        int count = Math.min(available, outBytes.length / 2);
        if (count <= 0) {
            return 0;
        }
        if (volume == 1.0f) {
            for (int i = 0; i < count; i++) {
                short s = samples[offs + i];
                int b = i * 2;
                outBytes[b] = (byte) (s & 0xFF);
                outBytes[b + 1] = (byte) ((s >> 8) & 0xFF);
            }
        } else {
            for (int i = 0; i < count; i++) {
                int val = Math.round((float) samples[offs + i] * volume);
                if (val > 32767) {
                    val = 32767;
                } else if (val < -32768) {
                    val = -32768;
                }
                int b = i * 2;
                outBytes[b] = (byte) (val & 0xFF);
                outBytes[b + 1] = (byte) ((val >> 8) & 0xFF);
            }
        }
        return count * 2;
    }

    public long getAcousticPositionMs(long startOffsetMs) {
        SourceDataLine line = this.getSourceLine();
        long hwFrames = 0L;
        if (line != null) {
            try {
                hwFrames = Math.max(0L, line.getLongFramePosition());
            } catch (Throwable ignored) {
            }
        }
        int sr = Math.max(1, this.sampleRate);
        return Math.max(0L, startOffsetMs + Math.round((double) hwFrames * 1000.0 / (double) sr));
    }

    private SourceDataLine getSourceLine() {
        if (SOURCE_FIELD == null) {
            return null;
        }
        try {
            Object val = SOURCE_FIELD.get(this);
            if (val instanceof SourceDataLine line) {
                return line;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    @Override
    protected void createSource() throws JavaLayerException {
        if (SOURCE_FIELD == null) {
            super.createSource();
            return;
        }
        AudioFormat fmt = this.getAudioFormat();
        if (fmt == null) {
            super.createSource();
            return;
        }
        this.sampleRate = Math.max(8000, Math.round(fmt.getSampleRate()));
        this.channels = Math.max(1, fmt.getChannels());
        try {
            DataLine.Info info = this.getSourceLineInfo();
            SourceDataLine line = (SourceDataLine) AudioSystem.getLine(info);
            int frameSize = Math.max(1, fmt.getFrameSize());
            int targetFrames = Math.max(512, Math.round(fmt.getFrameRate() * 0.10f));
            int bufBytes = Math.max(8192, targetFrames * frameSize);
            line.open(fmt, bufBytes);
            line.start();
            SOURCE_FIELD.set(this, line);
        } catch (LineUnavailableException | IllegalAccessException e) {
            super.createSource();
        }
    }

    public void pauseLine() {
        SourceDataLine line = this.getSourceLine();
        if (line != null) {
            try {
                line.stop();
            } catch (Exception ignored) {
            }
        }
    }

    public void resumeLine() {
        SourceDataLine line = this.getSourceLine();
        if (line != null) {
            try {
                line.start();
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    protected void writeImpl(short[] samples, int offs, int len) throws JavaLayerException {
        SourceDataLine line = this.getSourceLine();
        if (line == null) {
            this.createSource();
            line = this.getSourceLine();
        }
        if (line == null) {
            super.writeImpl(samples, offs, len);
            return;
        }
        AudioFormat fmt = this.getAudioFormat();
        if (fmt != null) {
            int sr = Math.max(8000, Math.round(fmt.getSampleRate()));
            int ch = Math.max(1, fmt.getChannels());
            if (ch != this.channels || sr != this.sampleRate) {
                this.sampleRate = sr;
                this.channels = ch;
            }
        }
        if (samples == null || len <= 0) {
            return;
        }
        if (this.volume > 0.01f && HudConfig.INSTANCE != null && HudConfig.INSTANCE.subtitlesEnabled && HudConfig.INSTANCE.subtitlesDropReactionEnabled) {
            AudioDropDetector.INSTANCE.feedPcm16(samples, offs, len, this.sampleRate, this.channels);
        }
        int neededBytes = len * 2;
        if (this.pcmOutBuffer.length < neededBytes) {
            this.pcmOutBuffer = new byte[neededBytes];
        }
        int outBytes = encodeShortsToLe16Pcm(samples, offs, len, this.volume, this.pcmOutBuffer);
        if (outBytes > 0) {
            line.write(this.pcmOutBuffer, 0, outBytes);
        }
    }
}