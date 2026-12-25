package com.sedmelluq.discord.lavaplayer.container.mpeg;

import com.sedmelluq.discord.lavaplayer.container.common.ReplayGainTools;
import com.sedmelluq.discord.lavaplayer.container.mpeg.reader.MpegFileTrackProvider;
import com.sedmelluq.discord.lavaplayer.tools.ExceptionTools;
import com.sedmelluq.discord.lavaplayer.tools.FriendlyException;
import com.sedmelluq.discord.lavaplayer.tools.io.SeekableInputStream;
import com.sedmelluq.discord.lavaplayer.track.AudioTrackInfo;
import com.sedmelluq.discord.lavaplayer.track.BaseAudioTrack;
import com.sedmelluq.discord.lavaplayer.track.playback.AudioProcessingContext;
import com.sedmelluq.discord.lavaplayer.track.playback.LocalAudioTrackExecutor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.sedmelluq.discord.lavaplayer.tools.FriendlyException.Severity.FAULT;
import static com.sedmelluq.discord.lavaplayer.tools.FriendlyException.Severity.SUSPICIOUS;

/**
 * Audio track that handles the processing of MP4 format
 */
public class MpegAudioTrack extends BaseAudioTrack {
    private static final Logger log = LoggerFactory.getLogger(MpegAudioTrack.class);

    private final SeekableInputStream inputStream;
    private final Map<String, String> defaultTags;
    private volatile boolean replayGainApplied = false;
    private volatile Float replayGainDb = null;

    /**
     * @param trackInfo   Track info
     * @param inputStream Input stream for the MP4 file
     */
    public MpegAudioTrack(AudioTrackInfo trackInfo, SeekableInputStream inputStream) {
        this(trackInfo, inputStream, Collections.emptyMap());
    }

    /**
     * @param trackInfo   Track info
     * @param inputStream Input stream for the MP4 file
     * @param defaultTags Fallback tags (e.g., ReplayGain metadata) used when the container does not supply them
     */
    public MpegAudioTrack(AudioTrackInfo trackInfo, SeekableInputStream inputStream, Map<String, String> defaultTags) {
        super(trackInfo);

        this.inputStream = inputStream;
        this.defaultTags = defaultTags != null ? Collections.unmodifiableMap(new HashMap<>(defaultTags)) : Collections.emptyMap();
    }

    @Override
    public void process(LocalAudioTrackExecutor localExecutor) {
        MpegFileLoader file = new MpegFileLoader(inputStream);
        file.parseHeaders();

        MpegTrackConsumer trackConsumer = loadAudioTrack(file, localExecutor.getProcessingContext());

        localExecutor.notifyReplayGainResolved(replayGainDb);

        try {
            MpegFileTrackProvider fileReader = file.loadReader(trackConsumer);
            if (fileReader == null) {
                throw new FriendlyException("Unknown MP4 format.", SUSPICIOUS, null);
            }

            accurateDuration.set(fileReader.getDuration());

            localExecutor.executeProcessingLoop(fileReader::provideFrames, fileReader::seekToTimecode);
        } finally {
            trackConsumer.close();
        }
    }

    protected MpegTrackConsumer loadAudioTrack(MpegFileLoader file, AudioProcessingContext context) {
        MpegTrackConsumer trackConsumer = null;
        boolean success = false;

        try {
            Map<String, String> effectiveTags = mergeTags(file.getTags());
            trackConsumer = selectAudioTrack(file.getTrackList(), context, effectiveTags);

            if (trackConsumer == null) {
                StringBuilder error = new StringBuilder();
                error.append("The audio codec used in the track is not supported, options:\n");
                file.getTrackList().forEach(track -> error.append(track.handler).append("|").append(track.codecName).append("\n"));
                throw new FriendlyException(error.toString(), SUSPICIOUS, null);
            } else {
                log.debug("Starting to play track with codec {}", trackConsumer.getTrack().codecName);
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
            return trackConsumer;
        } catch (Exception e) {
            throw ExceptionTools.wrapUnfriendlyExceptions("Something went wrong when loading an MP4 format track.", FAULT, e);
        } finally {
            if (!success && trackConsumer != null) {
                trackConsumer.close();
            }
        }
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

    protected MpegTrackConsumer selectAudioTrack(List<MpegTrackInfo> tracks, AudioProcessingContext context, Map<String, String> tags) {
        for (MpegTrackInfo track : tracks) {
            if ("soun".equals(track.handler) && "mp4a".equals(track.codecName)) {
                return new MpegAacTrackConsumer(context, track, tags);
            }
        }
        return null;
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
