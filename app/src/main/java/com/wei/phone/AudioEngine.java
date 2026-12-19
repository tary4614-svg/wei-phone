package com.wei.phone;
import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.SoundPool;

public class AudioEngine {
    private final SoundPool soundPool;
    private final int clickSoundId;
    private final int launchSoundId;
    private final boolean soundPoolReady;
    private boolean muted = false;

    public AudioEngine(Context context) {
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build();

        int cId = tryLoadRaw(context, "click");
        int lId = tryLoadRaw(context, "launch");
        clickSoundId = cId;
        launchSoundId = lId;
        soundPoolReady = (clickSoundId != 0 || launchSoundId != 0);
    }

    private int tryLoadRaw(Context context, String name) {
        int resId = context.getResources().getIdentifier(name, "raw", context.getPackageName());
        if (resId == 0) return 0;
        return soundPool.load(context, resId, 1);
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public void playClick() {
        if (muted) return;
        if (soundPoolReady && clickSoundId != 0) {
            soundPool.play(clickSoundId, 0.8f, 0.8f, 1, 0, 1.0f);
        } else {
            playToneAsync(760, 35);
        }
    }

    public void playLaunch() {
        if (muted) return;
        if (soundPoolReady && launchSoundId != 0) {
            soundPool.play(launchSoundId, 0.9f, 0.9f, 1, 0, 1.05f);
        } else {
            playToneAsync(520, 65);
        }
    }

    private void playToneAsync(int freqHz, int durationMs) {
        new Thread(() -> {
            try {
                int sampleRate = 22050;
                int count = (sampleRate * durationMs) / 1000;
                short[] samples = new short[count];
                for (int i = 0; i < count; i++) {
                    double angle = 2.0 * Math.PI * i * freqHz / sampleRate;
                    samples[i] = (short) (Math.sin(angle) * Short.MAX_VALUE * 0.25);
                }

                AudioTrack track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(samples.length * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build();

                track.write(samples, 0, samples.length);
                track.play();
                Thread.sleep(durationMs + 20);
                track.release();
            } catch (Exception ignored) {
            }
        }).start();
    }

    public void release() {
        soundPool.release();
    }
}
