package com.sedmelluq.discord.lavaplayer.source.soundcloud

import com.sedmelluq.discord.lavaplayer.tools.FriendlyException
import spock.lang.Specification

class DefaultSoundCloudFormatHandlerSpec extends Specification {
    def handler = new DefaultSoundCloudFormatHandler()

    def "selects HLS AAC format even when mimeType carries codec parameters"() {
        given:
        def encryptedOpus = format("1", "encrypted-hls", "audio/ogg; codecs=\"opus\"", "https://example.com/enc")
        def hlsAac = format("1", "hls", 'audio/mp4; codecs="mp4a.40.2"', "https://example.com/aac")

        when:
        def best = handler.chooseBestFormat([encryptedOpus, hlsAac])
        def identifier = handler.buildFormatIdentifier(best)
        def m3uInfo = handler.getM3uInfo(identifier)

        then:
        best.is(hlsAac)
        identifier == "A:https://example.com/aac"
        m3uInfo != null
        m3uInfo.lookupUrl == "https://example.com/aac"
        m3uInfo.decoderFactory.create({ null }) instanceof SoundCloudAacSegmentDecoder
    }

    def "throws FriendlyException when all formats are DRM-encrypted"() {
        given:
        def encryptedOpus = format("1", "encrypted-hls", "audio/ogg; codecs=\"opus\"", "https://example.com/enc1")
        def encryptedAac = format("1", "encrypted-hls", "audio/mp4; codecs=\"mp4a.40.2\"", "https://example.com/enc2")

        when:
        handler.chooseBestFormat([encryptedOpus, encryptedAac])

        then:
        def ex = thrown(FriendlyException)
        ex.severity == FriendlyException.Severity.COMMON
        ex.message.contains("DRM-protected")
    }

    def "throws RuntimeException when formats list is empty or has only unknown unencrypted formats"() {
        when:
        handler.chooseBestFormat([])

        then:
        thrown(RuntimeException)

        when:
        handler.chooseBestFormat([format("1", "progressive", "audio/flac", "https://example.com/flac")])

        then:
        thrown(RuntimeException)
    }

    private static SoundCloudTrackFormat format(String id, String protocol, String mimeType, String lookupUrl) {
        new SoundCloudTrackFormat() {
            @Override
            String getTrackId() { id }

            @Override
            String getProtocol() { protocol }

            @Override
            String getMimeType() { mimeType }

            @Override
            String getLookupUrl() { lookupUrl }
        }
    }
}
