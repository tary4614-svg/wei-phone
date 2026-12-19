package com.wei.phone;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.media.SoundPool;
import android.util.Log;

public class AudioEngine {
    private static final String TAG = "AudioEngine";

    private final SoundPool soundPool;
    private final int clickSoundId;
    private final int launchSoundId;
    private final boolean soundPoolReady;
    private boolean muted = false;

    public AudioEngine(Context context) {
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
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
            soundPool.play(clickSoundId, 0.9f, 0.9f, 1, 0, 1.0f);
        } else {
            playToneAsync(880, 90);
        }
    }

    public void playLaunch() {
        if (muted) return;
        if (soundPoolReady && launchSoundId != 0) {
            soundPool.play(launchSoundId, 1.0f, 1.0f, 1, 0, 1.05f);
        } else {
            playToneAsync(587, 140);
        }
    }

    private void playToneAsync(int freqHz, int durationMs) {
        new Thread(() -> {
            AudioTrack track = null;
            try {
                int sampleRate = 44100;
                int count = Math.max(1, (sampleRate * durationMs) / 1000);
                short[] samples = new short[count];

                int fadeSamples = Math.min(count / 4, sampleRate / 100); // ~10ms fade
                for (int i = 0; i < count; i++) {
                    double env = 1.0;
                    if (fadeSamples > 0) {
                        if (i < fadeSamples) {
                            env = (double) i / fadeSamples;
                        } else if (i > count - fadeSamples) {
                            env = (double) (count - i) / fadeSamples;
                        }
                    }
                    double angle = 2.0 * Math.PI * i * freqHz / sampleRate;
                    samples[i] = (short) (Math.sin(angle) * Short.MAX_VALUE * 0.45 * env);
                }

                int bytesNeeded = samples.length * 2;
                int minBuf = AudioTrack.getMinBufferSize(
                        sampleRate,
                        AudioFormat.CHANNEL_OUT_MONO,
                        AudioFormat.ENCODING_PCM_16BIT
                );
                int bufferSize = Math.max(bytesNeeded, minBuf > 0 ? minBuf : bytesNeeded);

                AudioAttributes attrs = new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build();

                AudioFormat format = new AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build();

                track = new AudioTrack.Builder()
                        .setAudioAttributes(attrs)
                        .setAudioFormat(format)
                        .setBufferSizeInBytes(bufferSize)
                        .setTransferMode(AudioTrack.MODE_STREAM)
                        .build();

                track.play();
                int offset = 0;
                while (offset < samples.length) {
                    int written = track.write(samples, offset, samples.length - offset);
                    if (written <= 0) break;
                    offset += written;
                }
                track.flush();
                Thread.sleep(durationMs + 40);
            } catch (Exception e) {
                Log.w(TAG, "AudioTrack fallback failed", e);
            } finally {
                if (track != null) {
                    try {
                        track.stop();
                    } catch (Exception ignored) {
                    }
                    track.release();
                }
            }
        }).start();
    }

    public void release() {
        soundPool.release();
    }
}
