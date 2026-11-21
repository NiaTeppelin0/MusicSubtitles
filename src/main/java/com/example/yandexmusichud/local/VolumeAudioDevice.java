package com.example.yandexmusichud.local;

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
    private final PcmDriftResampler resampler = new PcmDriftResampler();
    private final int[] outLenHolder = new int[1];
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

    public double updatePllRate(double driftMs, double dtSeconds) {
        return this.resampler.updateTargetRate(driftMs, dtSeconds);
    }

    public double getPlaybackRate() {
        return this.resampler.getCurrentRate();
    }

    public void resetResampler() {
        this.resampler.reset(this.channels);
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
        return this.resampler.computeAcousticPositionMs(startOffsetMs, hwFrames, this.sampleRate);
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
        this.resampler.reset(this.channels);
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
        byte[] pcm = this.resampler.resampleShortsDynamic(samples, offs, len, this.channels, this.volume, this.outLenHolder);
        int outBytes = this.outLenHolder[0];
        if (outBytes > 0) {
            line.write(pcm, 0, outBytes);
        }
    }
}
