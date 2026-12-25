package com.sedmelluq.discord.lavaplayer.container.matroska

import com.sedmelluq.discord.lavaplayer.container.common.ReplayGainTools
import com.sedmelluq.discord.lavaplayer.container.matroska.format.MatroskaFileTrack
import com.sedmelluq.discord.lavaplayer.format.StandardAudioDataFormats
import com.sedmelluq.discord.lavaplayer.player.AudioConfiguration
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerOptions
import com.sedmelluq.discord.lavaplayer.tools.io.ByteArraySeekableInputStream
import com.sedmelluq.discord.lavaplayer.track.AudioTrackInfo
import com.sedmelluq.discord.lavaplayer.track.playback.AudioProcessingContext
import spock.lang.Specification

class MatroskaAudioTrackSpec extends Specification {

    private static AudioProcessingContext context(boolean replayGainEnabled) {
        def config = new AudioConfiguration()
        config.setReplayGainEnabled(replayGainEnabled)
        config.setOutputFormat(StandardAudioDataFormats.DISCORD_OPUS)
        new AudioProcessingContext(config, null, new AudioPlayerOptions(), config.getOutputFormat())
    }

    private static AudioTrackInfo info() {
        new AudioTrackInfo("Test", "Artist", 1000L, "test", false, "https://example.com")
    }

    private MatroskaStreamingFile mockFile(Map<String, String> tags) {
        Stub(MatroskaStreamingFile) {
            getTags() >> tags
        }
    }

    private MatroskaTrackConsumer stubConsumer(boolean applied, Float gainDb) {
        def trackMeta = new MatroskaFileTrack(1, MatroskaFileTrack.Type.AUDIO, 1L, "Audio", MatroskaContainerProbe.OPUS_CODEC, null, null)
        Stub(MatroskaTrackConsumer) {
            getTrack() >> trackMeta
            isReplayGainApplied() >> applied
            getReplayGainDb() >> gainDb
        }
    }

    def "defaultTags are used as fallback when container tags are absent"() {
        given:
        Map<String, String> seenTags = null
        def consumer = stubConsumer(true, -4.0f)
        def track = new MatroskaAudioTrack(
            info(),
            new ByteArraySeekableInputStream(new byte[0]),
            [(ReplayGainTools.TRACK_GAIN_TAG): "-4.00 dB"]
        ) {
            @Override
            protected MatroskaTrackConsumer selectAudioTrack(MatroskaStreamingFile file, AudioProcessingContext ctx, Map<String, String> tags) {
                seenTags = tags
                return consumer
            }
        }

        when:
        track.loadAudioTrack(mockFile([:]), context(true))

        then:
        seenTags[ReplayGainTools.TRACK_GAIN_TAG] == "-4.00 dB"
        track.isReplayGainApplied()
        track.getReplayGainDb() == -4.0f
    }

    def "container tags override defaultTags"() {
        given:
        Map<String, String> seenTags = null
        def consumer = stubConsumer(true, -2.5f)
        def track = new MatroskaAudioTrack(
            info(),
            new ByteArraySeekableInputStream(new byte[0]),
            [(ReplayGainTools.TRACK_GAIN_TAG): "-4.00 dB"]
        ) {
            @Override
            protected MatroskaTrackConsumer selectAudioTrack(MatroskaStreamingFile file, AudioProcessingContext ctx, Map<String, String> tags) {
                seenTags = tags
                return consumer
            }
        }

        when:
        track.loadAudioTrack(mockFile([(ReplayGainTools.TRACK_GAIN_TAG): "-2.50 dB"]), context(true))

        then:
        seenTags[ReplayGainTools.TRACK_GAIN_TAG] == "-2.50 dB"
        track.isReplayGainApplied()
        track.getReplayGainDb() == -2.5f
    }

    def "reports 0.0 dB when ReplayGain is enabled and effective gain tag parses to zero"() {
        given:
        def consumer = stubConsumer(false, null)
        def track = new MatroskaAudioTrack(
            info(),
            new ByteArraySeekableInputStream(new byte[0]),
            [(ReplayGainTools.TRACK_GAIN_TAG): "0.00 dB"]
        ) {
            @Override
            protected MatroskaTrackConsumer selectAudioTrack(MatroskaStreamingFile file, AudioProcessingContext ctx, Map<String, String> tags) {
                return consumer
            }
        }

        when:
        track.loadAudioTrack(mockFile([:]), context(true))

        then:
        track.isReplayGainApplied()
        track.getReplayGainDb() == 0.0f
    }

    def "reports 0.0 dB when container tag alone parses to zero with no defaultTags"() {
        given:
        def consumer = stubConsumer(false, null)
        def track = new MatroskaAudioTrack(info(), new ByteArraySeekableInputStream(new byte[0])) {
            @Override
            protected MatroskaTrackConsumer selectAudioTrack(MatroskaStreamingFile file, AudioProcessingContext ctx, Map<String, String> tags) {
                return consumer
            }
        }

        when:
        track.loadAudioTrack(mockFile([(ReplayGainTools.TRACK_GAIN_TAG): "0.0 dB"]), context(true))

        then:
        track.isReplayGainApplied()
        track.getReplayGainDb() == 0.0f
    }

    def "does not report ReplayGain when disabled even if defaultTags has gain"() {
        given:
        def consumer = stubConsumer(false, null)
        def track = new MatroskaAudioTrack(
            info(),
            new ByteArraySeekableInputStream(new byte[0]),
            [(ReplayGainTools.TRACK_GAIN_TAG): "0.00 dB"]
        ) {
            @Override
            protected MatroskaTrackConsumer selectAudioTrack(MatroskaStreamingFile file, AudioProcessingContext ctx, Map<String, String> tags) {
                return consumer
            }
        }

        when:
        track.loadAudioTrack(mockFile([:]), context(false))

        then:
        !track.isReplayGainApplied()
        track.getReplayGainDb() == null
    }
}
