package com.example.yandexmusichud.local;

public class PcmDriftResampler {
    private static final int MAX_CHANNELS = 8;

    private final short[] prevFrame = new short[MAX_CHANNELS];
    private boolean hasPrev = false;
    private double srcPos = 1.0;
    private long totalInputFrames = 0L;
    private long totalOutputFrames = 0L;
    private volatile double currentRate = 1.0;
    private double integralError = 0.0;
    private byte[] scratchOutBytes = new byte[16384];
    private short[] scratchInShorts = new short[8192];

    public synchronized void reset(int channels) {
        int ch = Math.max(1, Math.min(MAX_CHANNELS, channels));
        for (int i = 0; i < ch; i++) {
            this.prevFrame[i] = 0;
        }
        this.hasPrev = false;
        this.srcPos = 1.0;
        this.totalInputFrames = 0L;
        this.totalOutputFrames = 0L;
        this.currentRate = 1.0;
        this.integralError = 0.0;
    }

    public synchronized void resetRate() {
        this.currentRate = 1.0;
        this.integralError = 0.0;
    }

    public synchronized double getCurrentRate() {
        return this.currentRate;
    }

    public synchronized double updateTargetRate(double driftMs, double dtSeconds) {
        double absDrift = Math.abs(driftMs);
        double desiredDelta;
        if (absDrift <= 8.0) {
            this.integralError *= 0.85;
            desiredDelta = Math.max(-0.004, Math.min(0.004, this.integralError));
            if (Math.abs(desiredDelta) < 0.0003) {
                desiredDelta = 0.0;
            }
        } else {
            double error = -driftMs;
            double kp = absDrift <= 120.0 ? 0.00022 : 0.00040;
            double maxDelta = absDrift <= 120.0 ? 0.025 : 0.050;
            double dt = Math.max(0.05, Math.min(1.0, dtSeconds));
            this.integralError = Math.max(-0.006, Math.min(0.006, this.integralError + error * 0.000015 * dt));
            desiredDelta = Math.max(-maxDelta, Math.min(maxDelta, kp * error + this.integralError));
        }

        double targetRate = 1.0 + desiredDelta;
        double step = targetRate - this.currentRate;
        double maxStep = 0.008;
        if (step > maxStep) {
            targetRate = this.currentRate + maxStep;
        } else if (step < -maxStep) {
            targetRate = this.currentRate - maxStep;
        }
        this.currentRate = Math.max(0.95, Math.min(1.05, targetRate));
        return this.currentRate;
    }

    public synchronized int resampleShortsToBytes(short[] in, int sampleOffs, int sampleLen, int channels, float volume, byte[] outBytes) {
        int ch = Math.max(1, Math.min(MAX_CHANNELS, channels));
        int inFrames = sampleLen / ch;
        if (inFrames <= 0 || in == null || outBytes == null) {
            return 0;
        }
        if (!this.hasPrev) {
            this.srcPos = 1.0;
            this.hasPrev = true;
        }

        double rate = this.currentRate;
        int outFrames = 0;
        int maxOutFrames = outBytes.length / (ch * 2);

        while (this.srcPos < (double) inFrames && outFrames < maxOutFrames) {
            int i0 = (int) this.srcPos;
            double frac = this.srcPos - (double) i0;
            int outByteBase = outFrames * ch * 2;
            for (int c = 0; c < ch; c++) {
                double s0 = (i0 <= 0) ? (double) this.prevFrame[c] : (double) in[sampleOffs + (i0 - 1) * ch + c];
                double s1 = (double) in[sampleOffs + i0 * ch + c];
                double interp = s0 + (s1 - s0) * frac;
                int val = (int) Math.round(interp * (double) volume);
                if (val > 32767) {
                    val = 32767;
                } else if (val < -32768) {
                    val = -32768;
                }
                outBytes[outByteBase + c * 2] = (byte) (val & 0xFF);
                outBytes[outByteBase + c * 2 + 1] = (byte) ((val >> 8) & 0xFF);
            }
            this.srcPos += rate;
            outFrames++;
        }

        int lastFrameBase = sampleOffs + (inFrames - 1) * ch;
        for (int c = 0; c < ch; c++) {
            this.prevFrame[c] = in[lastFrameBase + c];
        }
        this.srcPos -= (double) inFrames;
        this.totalInputFrames += inFrames;
        this.totalOutputFrames += outFrames;
        return outFrames * ch * 2;
    }

    public synchronized byte[] resampleShortsDynamic(short[] in, int sampleOffs, int sampleLen, int channels, float volume, int[] outLenHolder) {
        int ch = Math.max(1, Math.min(MAX_CHANNELS, channels));
        int inFrames = sampleLen / ch;
        int worstOutFrames = (int) Math.ceil((double) (inFrames + 4) / Math.max(0.5, this.currentRate));
        int neededBytes = Math.max(256, worstOutFrames * ch * 2);
        if (this.scratchOutBytes.length < neededBytes) {
            this.scratchOutBytes = new byte[neededBytes];
        }
        int written = this.resampleShortsToBytes(in, sampleOffs, sampleLen, ch, volume, this.scratchOutBytes);
        if (outLenHolder != null && outLenHolder.length > 0) {
            outLenHolder[0] = written;
        }
        return this.scratchOutBytes;
    }

    public synchronized byte[] resamplePcmLe16BytesDynamic(byte[] inBytes, int byteLen, int channels, float volume, int[] outLenHolder) {
        int ch = Math.max(1, Math.min(MAX_CHANNELS, channels));
        int frameBytes = ch * 2;
        int validBytes = (byteLen / frameBytes) * frameBytes;
        int sampleCount = validBytes / 2;
        if (sampleCount <= 0 || inBytes == null) {
            if (outLenHolder != null && outLenHolder.length > 0) {
                outLenHolder[0] = 0;
            }
            return this.scratchOutBytes;
        }
        if (this.scratchInShorts.length < sampleCount) {
            this.scratchInShorts = new short[sampleCount];
        }
        for (int i = 0; i < sampleCount; i++) {
            int idx = i * 2;
            this.scratchInShorts[i] = (short) ((inBytes[idx] & 0xFF) | ((inBytes[idx + 1] & 0xFF) << 8));
        }
        return this.resampleShortsDynamic(this.scratchInShorts, 0, sampleCount, ch, volume, outLenHolder);
    }

    public synchronized long computeAcousticPositionMs(long startOffsetMs, long hardwarePlayedFrames, int sampleRate) {
        int sr = Math.max(1, sampleRate);
        double nextSourceFrame = Math.max(0.0, (double) this.totalInputFrames - 1.0 + this.srcPos);
        long queuedOutputFrames = Math.max(0L, this.totalOutputFrames - Math.max(0L, hardwarePlayedFrames));
        double speakerSourceFrame = Math.max(0.0, nextSourceFrame - (double) queuedOutputFrames * this.currentRate);
        return Math.max(0L, startOffsetMs + Math.round(speakerSourceFrame * 1000.0 / (double) sr));
    }
}
