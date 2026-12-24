package com.sedmelluq.discord.lavaplayer.natives;

import com.sedmelluq.discord.lavaplayer.natives.aac.AacDecoder;
import com.sedmelluq.discord.lavaplayer.natives.mp3.Mp3Decoder;
import com.sedmelluq.discord.lavaplayer.natives.opus.OpusDecoder;
import com.sedmelluq.discord.lavaplayer.natives.opus.OpusEncoder;
import com.sedmelluq.discord.lavaplayer.natives.samplerate.SampleRateConverter;
import com.sedmelluq.discord.lavaplayer.natives.vorbis.VorbisDecoder;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayer;
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.player.DefaultAudioPlayerManager;
import com.sedmelluq.discord.lavaplayer.source.local.LocalAudioSourceManager;
import com.sedmelluq.discord.lavaplayer.track.AudioTrack;
import com.sedmelluq.discord.lavaplayer.track.playback.AudioFrame;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class NativeSmokeTest {

    @BeforeAll
    static void checkNativesAvailable() {
        boolean available = NativeSmokeTest.class.getResource("/natives") != null;

        // CI sets this so that missing natives fail the build instead of silently skipping
        if (Boolean.parseBoolean(System.getenv("LAVAPLAYER_REQUIRE_NATIVES"))) {
            assertTrue(available, "Native binaries not available, but LAVAPLAYER_REQUIRE_NATIVES is set");
        }

        assumeTrue(available, "Native binaries not available, skipping smoke tests");
    }

    @Test
    void connectorNativeLibraryLoads() {
        assertDoesNotThrow(ConnectorNativeLibLoader::loadConnectorLibrary);
    }

    @Test
    void connectorCodecVersionsReportsRuntimeLibraries() throws Throwable {
        ConnectorNativeLibLoader.loadConnectorLibrary();

        SymbolLookup lookup = SymbolLookup.loaderLookup();
        MemorySegment symbol = lookup.find("connector_codec_versions")
            .orElseThrow(() -> new AssertionError("Missing exported symbol connector_codec_versions"));

        MethodHandle fn = Linker.nativeLinker().downcallHandle(
            symbol,
            FunctionDescriptor.of(ValueLayout.ADDRESS, ValueLayout.JAVA_INT)
        );

        MemorySegment ptr = (MemorySegment) fn.invokeExact(1);
        assertFalse(ptr.equals(MemorySegment.NULL),
            "connector_codec_versions(1) returned NULL (one or more codec runtime version probes failed)");

        String versions = ptr.reinterpret(1024).getString(0);
        assertTrue(versions.startsWith("lavaplayer-natives:"), "Unexpected version string: " + versions);
        assertTrue(versions.contains("fdk-aac"), "Missing fdk-aac version: " + versions);
        assertTrue(versions.contains("mpg123"), "Missing mpg123 version: " + versions);
        assertTrue(versions.contains("libopus"), "Missing libopus version: " + versions);
        assertTrue(versions.contains("libVorbis"), "Missing libVorbis version: " + versions);
        assertTrue(versions.contains("ogg"), "Missing ogg version: " + versions);
        assertTrue(versions.contains("libsamplerate"), "Missing libsamplerate version: " + versions);
    }

    @Test
    void mp3DecoderCreatesFeedsAndCloses() {
        try (Mp3Decoder decoder = new Mp3Decoder()) {
            // Feed a minimal zero-filled buffer; mpg123 returns NEED_MORE (mapped to 0) without crashing.
            ByteBuffer input = ByteBuffer.allocateDirect(16);
            ShortBuffer output = ByteBuffer.allocateDirect(1152 * 2 * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
            int decoded = decoder.decode(input, output);
            assertTrue(decoded >= 0, "Expected non-negative decoded sample count, got " + decoded);
        }
    }

    @Test
    void opusEncodeDecodeRoundtripUsesSevenArgAbi() {
        int sampleRate = 48000;
        int channels = 2;
        int frameSize = 960;

        ShortBuffer pcmIn = ByteBuffer.allocateDirect(frameSize * channels * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer();
        for (int i = 0; i < frameSize; i++) {
            short sample = (short) (Math.sin(2.0 * Math.PI * 440.0 * i / sampleRate) * 10000);
            pcmIn.put(i * channels, sample);
            pcmIn.put(i * channels + 1, sample);
        }

        ByteBuffer encoded = ByteBuffer.allocateDirect(4000);
        ShortBuffer pcmOut = ByteBuffer.allocateDirect(frameSize * channels * 2)
            .order(ByteOrder.nativeOrder())
            .asShortBuffer();

        try (OpusEncoder encoder = new OpusEncoder(sampleRate, channels, 10);
             OpusDecoder decoder = new OpusDecoder(sampleRate, channels)) {
            int encodedBytes = encoder.encode(pcmIn, frameSize, encoded);
            assertTrue(encodedBytes > 0, "Expected positive encoded byte count");

            // Exercises the 7-arg OpusDecoderLibrary.decode JNI signature
            int decodedSamples = decoder.decode(encoded, pcmOut);
            assertEquals(frameSize, decodedSamples, "Expected full decoded Opus frame");

            double sumSquares = 0.0;
            for (int i = 0; i < decodedSamples * channels; i++) {
                double s = pcmOut.get(i);
                sumSquares += s * s;
            }
            double rms = Math.sqrt(sumSquares / (decodedSamples * channels));
            assertTrue(rms > 100.0, "Expected audible decoded sine wave, RMS was " + rms);
        }
    }

    @Test
    void aacDecoderCreatesConfiguresAndCloses() {
        try (AacDecoder decoder = new AacDecoder()) {
            int result = decoder.configure(AacDecoder.AAC_LC, 44100, 2);
            assertEquals(0, result, "Expected AAC_DEC_OK (0) from configure");
        }
    }

    @Test
    void vorbisDecoderReturnsIntErrorCodeOnInvalidHeader() {
        try (VorbisDecoder decoder = new VorbisDecoder()) {
            ByteBuffer invalidId = ByteBuffer.allocateDirect(8);
            ByteBuffer invalidSetup = ByteBuffer.allocateDirect(8);

            // Fork's vorbis.c returns int with 0x01000000 set on id header failure (not boolean).
            IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> decoder.initialise(invalidId, invalidSetup)
            );
            String msg = ex.getMessage();
            assertNotNull(msg);
            String prefix = "Could not initialise library, error ";
            assertTrue(msg.startsWith(prefix) && msg.endsWith("."),
                "Unexpected Vorbis error message: " + msg);
            int code = Integer.parseInt(msg.substring(prefix.length(), msg.length() - 1));
            assertTrue((code & 0x01000000) != 0,
                "Expected int error code with 0x01000000 flag from fork vorbis.c, got " + code);
        }
    }

    @Test
    void sampleRateConverterProcessesAudio() {
        try (SampleRateConverter converter = new SampleRateConverter(
            SampleRateConverter.ResamplingType.LINEAR, 2, 44100, 48000)) {
            int inputFrames = 441;
            float[] input = new float[inputFrames * 2];
            for (int i = 0; i < inputFrames; i++) {
                float sample = (float) (0.5 * Math.sin(2.0 * Math.PI * 440.0 * i / 44100.0));
                input[i * 2] = sample;
                input[i * 2 + 1] = sample;
            }

            float[] output = new float[512 * 2];
            SampleRateConverter.Progress progress = new SampleRateConverter.Progress();
            converter.process(input, 0, inputFrames, output, 0, 512, true, progress);

            assertTrue(progress.getInputUsed() > 0, "Expected converter to consume input frames");
            assertTrue(progress.getOutputGenerated() > 0, "Expected converter to generate output frames");
            converter.reset();
        }
    }

    @Test
    void localFilePlayback(@TempDir Path tempDir) throws Exception {
        File wavFile = generateTestWav(tempDir.resolve("test.wav").toFile());

        AudioPlayerManager manager = new DefaultAudioPlayerManager();
        try {
            manager.registerSourceManager(new LocalAudioSourceManager());

            AudioTrack track = (AudioTrack) manager.loadItemSync(wavFile.getAbsolutePath());
            assertNotNull(track, "Track should be loaded from local WAV file");
            assertTrue(track.getDuration() > 0, "Track duration should be positive");

            AudioPlayer player = manager.createPlayer();
            player.playTrack(track);

            int framesRead = 0;
            for (int i = 0; i < 50; i++) {
                try {
                    AudioFrame frame = player.provide(500, TimeUnit.MILLISECONDS);
                    if (frame == null) {
                        break;
                    }
                    framesRead++;
                } catch (TimeoutException e) {
                    break;
                }
            }

            assertTrue(framesRead > 0, "Should have read at least one audio frame");

            player.stopTrack();
        } finally {
            manager.shutdown();
        }
    }

    private static File generateTestWav(File output) throws Exception {
        float sampleRate = 44100;
        int channels = 2;
        int durationMs = 500;
        int totalSamples = (int) (sampleRate * durationMs / 1000);

        byte[] data = new byte[totalSamples * channels * 2];
        for (int i = 0; i < totalSamples; i++) {
            short sample = (short) (Short.MAX_VALUE * 0.5 * Math.sin(2 * Math.PI * 440 * i / sampleRate));
            for (int ch = 0; ch < channels; ch++) {
                int offset = (i * channels + ch) * 2;
                data[offset] = (byte) (sample & 0xFF);
                data[offset + 1] = (byte) ((sample >> 8) & 0xFF);
            }
        }

        AudioFormat format = new AudioFormat(sampleRate, 16, channels, true, false);
        try (AudioInputStream ais = new AudioInputStream(new ByteArrayInputStream(data), format, totalSamples)) {
            AudioSystem.write(ais, AudioFileFormat.Type.WAVE, output);
        }

        return output;
    }
}
