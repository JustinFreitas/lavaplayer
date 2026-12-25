package com.sedmelluq.discord.lavaplayer.container.matroska;

import com.sedmelluq.discord.lavaplayer.container.common.ReplayGainTools;
import com.sedmelluq.discord.lavaplayer.container.matroska.format.MatroskaFileTrack;
import com.sedmelluq.discord.lavaplayer.tools.ExceptionTools;
import com.sedmelluq.discord.lavaplayer.tools.io.SeekableInputStream;
import com.sedmelluq.discord.lavaplayer.track.AudioTrackInfo;
import com.sedmelluq.discord.lavaplayer.track.BaseAudioTrack;
import com.sedmelluq.discord.lavaplayer.track.playback.AudioProcessingContext;
import com.sedmelluq.discord.lavaplayer.track.playback.LocalAudioTrackExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Audio track that handles the processing of MKV and WEBM formats
 */
public class MatroskaAudioTrack extends BaseAudioTrack {
    private static final Logger log = LoggerFactory.getLogger(MatroskaAudioTrack.class);

    private final SeekableInputStream inputStream;
    private final Map<String, String> defaultTags;
    private volatile boolean replayGainApplied = false;
    private volatile Float replayGainDb = null;

    /**
     * @param trackInfo   Track info
     * @param inputStream Input stream for the file
     */
    public MatroskaAudioTrack(AudioTrackInfo trackInfo, SeekableInputStream inputStream) {
        this(trackInfo, inputStream, Collections.emptyMap());
    }

    /**
     * @param trackInfo   Track info
     * @param inputStream Input stream for the file
     * @param defaultTags Fallback tags (e.g., ReplayGain metadata) used when the container does not supply them
     */
    public MatroskaAudioTrack(AudioTrackInfo trackInfo, SeekableInputStream inputStream, Map<String, String> defaultTags) {
        super(trackInfo);

        this.inputStream = inputStream;
        this.defaultTags = defaultTags != null ? Collections.unmodifiableMap(new HashMap<>(defaultTags)) : Collections.emptyMap();
    }

    @Override
    public void process(LocalAudioTrackExecutor localExecutor) {
        MatroskaStreamingFile file = loadMatroskaFile();
        MatroskaTrackConsumer trackConsumer = loadAudioTrack(file, localExecutor.getProcessingContext());

        localExecutor.notifyReplayGainResolved(replayGainDb);

        try {
            localExecutor.executeProcessingLoop(() -> {
                file.provideFrames(trackConsumer);
            }, position -> {
                file.seekToTimecode(trackConsumer.getTrack().index, position);
            });
        } finally {
            ExceptionTools.closeWithWarnings(trackConsumer);
        }
    }

    private MatroskaStreamingFile loadMatroskaFile() {
        try {
            MatroskaStreamingFile file = new MatroskaStreamingFile(inputStream);
            file.readFile();

            accurateDuration.set((int) file.getDuration());
            return file;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    protected MatroskaTrackConsumer loadAudioTrack(MatroskaStreamingFile file, AudioProcessingContext context) {
        MatroskaTrackConsumer trackConsumer = null;
        boolean success = false;

        try {
            Map<String, String> effectiveTags = mergeTags(file.getTags());
            trackConsumer = selectAudioTrack(file, context, effectiveTags);

            if (trackConsumer == null) {
                throw new IllegalStateException("No supported audio tracks in the file.");
            } else {
                log.debug("Starting to play track with codec {}", trackConsumer.getTrack().codecId);
            }

            trackConsumer.initialise();
            if (trackConsumer.isReplayGainApplied()) {
                this.replayGainApplied = true;
                this.replayGainDb = trackConsumer.getReplayGainDb();
            } else if (context.configuration.isReplayGainEnabled()
                    && ReplayGainTools.parseGainDb(effectiveTags.get(ReplayGainTools.TRACK_GAIN_TAG)) != null) {
                this.replayGainApplied = true;
                this.replayGainDb = 0.0f;
            }
            success = true;
        } finally {
            if (!success && trackConsumer != null) {
                ExceptionTools.closeWithWarnings(trackConsumer);
            }
        }

        return trackConsumer;
    }

    private Map<String, String> mergeTags(Map<String, String> containerTags) {
        if (defaultTags.isEmpty()) {
            return containerTags;
        }
        Map<String, String> effectiveTags = new HashMap<>(defaultTags);
        if (containerTags != null) {
            effectiveTags.putAll(containerTags);
        }
        return effectiveTags;
    }

    protected MatroskaTrackConsumer selectAudioTrack(MatroskaStreamingFile file, AudioProcessingContext context, Map<String, String> tags) {
        MatroskaTrackConsumer trackConsumer = null;

        for (MatroskaFileTrack track : file.getTrackList()) {
            if (track.type == MatroskaFileTrack.Type.AUDIO) {
                if (MatroskaContainerProbe.OPUS_CODEC.equals(track.codecId)) {
                    trackConsumer = new MatroskaOpusTrackConsumer(context, track, tags);
                    break;
                } else if (MatroskaContainerProbe.VORBIS_CODEC.equals(track.codecId)) {
                    trackConsumer = new MatroskaVorbisTrackConsumer(context, track, tags);
                } else if (MatroskaContainerProbe.AAC_CODEC.equals(track.codecId)) {
                    trackConsumer = new MatroskaAacTrackConsumer(context, track, tags);
                }
            }
        }

        return trackConsumer;
    }

    @Override
    @SuppressWarnings("unused")
    public boolean isReplayGainApplied() {
        return replayGainApplied;
    }

    @Override
    @SuppressWarnings("unused")
    public Float getReplayGainDb() {
        return replayGainDb;
    }
}
