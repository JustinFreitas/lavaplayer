package com.sedmelluq.discord.lavaplayer.container.mpeg

import com.sedmelluq.discord.lavaplayer.container.common.ReplayGainTools
import com.sedmelluq.discord.lavaplayer.format.StandardAudioDataFormats
import com.sedmelluq.discord.lavaplayer.player.AudioConfiguration
import com.sedmelluq.discord.lavaplayer.player.AudioPlayerOptions
import com.sedmelluq.discord.lavaplayer.tools.io.ByteArraySeekableInputStream
import com.sedmelluq.discord.lavaplayer.track.AudioTrackInfo
import com.sedmelluq.discord.lavaplayer.track.playback.AudioProcessingContext
import spock.lang.Specification

class MpegAudioTrackSpec extends Specification {

    private static AudioProcessingContext context(boolean replayGainEnabled) {
        def config = new AudioConfiguration()
        config.setReplayGainEnabled(replayGainEnabled)
        config.setOutputFormat(StandardAudioDataFormats.DISCORD_OPUS)
        new AudioProcessingContext(config, null, new AudioPlayerOptions(), config.getOutputFormat())
    }

    private static AudioTrackInfo info() {
        new AudioTrackInfo("Test", "Artist", 1000L, "test", false, "https://example.com")
    }

    private MpegFileLoader mockFile(Map<String, String> tags) {
        Stub(MpegFileLoader) {
            getTags() >> tags
            getTrackList() >> []
        }
    }

    private MpegTrackConsumer stubConsumer(boolean applied, Float gainDb) {
        def trackMeta = new MpegTrackInfo(1, "soun", "mp4a", 2, 48000, null)
        Stub(MpegTrackConsumer) {
            getTrack() >> trackMeta
            isReplayGainApplied() >> applied
            getReplayGainDb() >> gainDb
        }
    }

    def "defaultTags are used as fallback when container tags are absent"() {
        given:
        Map<String, String> seenTags = null
        def consumer = stubConsumer(true, -3.5f)
        def track = new MpegAudioTrack(
            info(),
            new ByteArraySeekableInputStream(new byte[0]),
            [(ReplayGainTools.TRACK_GAIN_TAG): "-3.50 dB"]
        ) {
            @Override
            protected MpegTrackConsumer selectAudioTrack(List<MpegTrackInfo> tracks, AudioProcessingContext ctx, Map<String, String> tags) {
                seenTags = tags
                return consumer
            }
        }

        when:
        track.loadAudioTrack(mockFile([:]), context(true))

        then:
        seenTags[ReplayGainTools.TRACK_GAIN_TAG] == "-3.50 dB"
        track.isReplayGainApplied()
        track.getReplayGainDb() == -3.5f
    }

    def "container tags override defaultTags"() {
        given:
        Map<String, String> seenTags = null
        def consumer = stubConsumer(true, -1.0f)
        def track = new MpegAudioTrack(
            info(),
            new ByteArraySeekableInputStream(new byte[0]),
            [(ReplayGainTools.TRACK_GAIN_TAG): "-4.00 dB"]
        ) {
            @Override
            protected MpegTrackConsumer selectAudioTrack(List<MpegTrackInfo> tracks, AudioProcessingContext ctx, Map<String, String> tags) {
                seenTags = tags
                return consumer
            }
        }

        when:
        track.loadAudioTrack(mockFile([(ReplayGainTools.TRACK_GAIN_TAG): "-1.00 dB"]), context(true))

        then:
        seenTags[ReplayGainTools.TRACK_GAIN_TAG] == "-1.00 dB"
        track.isReplayGainApplied()
        track.getReplayGainDb() == -1.0f
    }

    def "reports 0.0 dB when ReplayGain is enabled and effective gain tag parses to zero"() {
        given:
        def consumer = stubConsumer(false, null)
        def track = new MpegAudioTrack(
            info(),
            new ByteArraySeekableInputStream(new byte[0]),
            [(ReplayGainTools.TRACK_GAIN_TAG): "0.00 dB"]
        ) {
            @Override
            protected MpegTrackConsumer selectAudioTrack(List<MpegTrackInfo> tracks, AudioProcessingContext ctx, Map<String, String> tags) {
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
        def track = new MpegAudioTrack(info(), new ByteArraySeekableInputStream(new byte[0])) {
            @Override
            protected MpegTrackConsumer selectAudioTrack(List<MpegTrackInfo> tracks, AudioProcessingContext ctx, Map<String, String> tags) {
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
        def track = new MpegAudioTrack(
            info(),
            new ByteArraySeekableInputStream(new byte[0]),
            [(ReplayGainTools.TRACK_GAIN_TAG): "0.00 dB"]
        ) {
            @Override
            protected MpegTrackConsumer selectAudioTrack(List<MpegTrackInfo> tracks, AudioProcessingContext ctx, Map<String, String> tags) {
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
