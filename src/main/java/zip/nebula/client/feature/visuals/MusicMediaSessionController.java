package zip.nebula.client.feature.visuals;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Lazy;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class MusicMediaSessionController {
    private static long lastKeyPressMs;
    private static int tapCount;

    private MusicMediaSessionController() {
    }

    public static int getTickCounter() {
        return tapCount;
    }

    public static void setTickCounter(int count) {
        tapCount = count;
    }

    public static long getLastKeyPressMs() {
        return lastKeyPressMs;
    }

    public static void ensureNativeSessionInitialized() {
        if (!NebulaClient.INSTANCE.isNativeInitialized()) {
            new Holder();
        }
    }

    public static Unit onControlKeyPressed(boolean pressed) {
        if (!pressed) {
            return Unit.INSTANCE;
        }
        long nowMs = System.currentTimeMillis();
        if (nowMs - lastKeyPressMs > 500L) {
            tapCount = 1;
        } else {
            tapCount++;
        }
        lastKeyPressMs = nowMs;
        CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new PlayingMusicTask(null));
        return Unit.INSTANCE;
    }

    public static void mergeAndApplyMediaState(MusicHudFeature feature, MusicHudFeature.MediaState incoming) {
        MusicHudFeature.MediaState previous = feature.getUiState();
        if (previous == null) {
            previous = new MusicHudFeature.MediaState();
        }

        boolean titleChanged = !incoming.getTitle().isEmpty() && !Objects.equals(incoming.getTitle(), previous.getTitle());
        String title = nonEmptyOr(incoming.getTitle(), previous.getTitle());
        String artist = nonEmptyOr(incoming.getArtist(), previous.getArtist());
        String album = nonEmptyOr(incoming.getAlbum(), previous.getAlbum());
        String albumArtist = nonEmptyOr(incoming.getAlbumArtist(), previous.getAlbumArtist());
        int trackNumber = nonZeroOr(incoming.getTrackNumber(), previous.getTrackNumber());
        List genres = !incoming.getGenres().isEmpty() ? incoming.getGenres() : previous.getGenres();
        String playbackType = nonEmptyOr(incoming.getPlaybackType(), previous.getPlaybackType());
        String subtitle = nonEmptyOr(incoming.getSubtitle(), previous.getSubtitle());
        int duration = nonZeroOr(incoming.getDuration(), previous.getDuration());
        int position = nonZeroOr(incoming.getPosition(), previous.getPosition());
        int minSeek = nonZeroOr(incoming.getMinSeekTime(), previous.getMinSeekTime());
        int maxSeek = nonZeroOr(incoming.getMaxSeekTime(), previous.getMaxSeekTime());
        int startTime = nonZeroOr(incoming.getStartTime(), previous.getStartTime());
        int endTime = nonZeroOr(incoming.getEndTime(), previous.getEndTime());
        String thumbnail = resolveOptionalString(incoming.getThumbnail(), previous.getThumbnail(), titleChanged);
        List lyrics = resolveOptionalLyrics(incoming.getLyrics(), previous.getLyrics(), titleChanged);

        feature.setUiState(
            previous.resolveMediaStateForLabel(
                title, artist, album, albumArtist, trackNumber, genres, playbackType, subtitle,
                duration, position, minSeek, maxSeek, startTime, endTime, incoming.isPlaying(), thumbnail, lyrics
            )
        );
    }

    private static String nonEmptyOr(String candidate, String fallback) {
        return !candidate.isEmpty() ? candidate : fallback;
    }

    private static int nonZeroOr(int candidate, int fallback) {
        return candidate != 0 ? candidate : fallback;
    }

    private static String resolveOptionalString(String candidate, String fallback, boolean resetOnTrackChange) {
        if (candidate != null && !candidate.isEmpty()) {
            return candidate;
        }
        return resetOnTrackChange ? null : fallback;
    }

    private static List resolveOptionalLyrics(List candidate, List fallback, boolean resetOnTrackChange) {
        Collection items = candidate;
        if (items != null && !items.isEmpty()) {
            return candidate;
        }
        return resetOnTrackChange ? null : fallback;
    }

    public static PluginGeneratedSerialDescriptor createMediaStateDescriptor(GeneratedSerializer serializer) {
        PluginGeneratedSerialDescriptor desc = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.modules.impl.visuals.features.MusicIntegration.MediaState", serializer, 17
        );
        String[] elements = {
            "title", "artist", "album", "albumArtist", "trackNumber", "genres", "playbackType", "subtitle",
            "duration", "position", "minSeekTime", "maxSeekTime", "startTime", "endTime", "is_playing", "thumbnail", "lyrics"
        };
        for (String element : elements) {
            desc.addElement(element, true);
        }
        return desc;
    }

    public static void writeMediaStateSelf(
        MusicHudFeature.MediaState state, CompositeEncoder encoder, SerialDescriptor desc, Lazy[] lazys
    ) {
        writeMediaMetadataFields(state, encoder, desc, lazys);
        writeMediaTimingAndExtraFields(state, encoder, desc, lazys);
    }

    private static void writeMediaMetadataFields(
        MusicHudFeature.MediaState state, CompositeEncoder encoder, SerialDescriptor desc, Lazy[] lazys
    ) {
        if (encoder.shouldEncodeElementDefault(desc, 0) || !Objects.equals(state.title, "")) {
            encoder.encodeStringElement(desc, 0, state.title);
        }
        if (encoder.shouldEncodeElementDefault(desc, 1) || !Objects.equals(state.artist, "")) {
            encoder.encodeStringElement(desc, 1, state.artist);
        }
        if (encoder.shouldEncodeElementDefault(desc, 2) || !Objects.equals(state.album, "")) {
            encoder.encodeStringElement(desc, 2, state.album);
        }
        if (encoder.shouldEncodeElementDefault(desc, 3) || !Objects.equals(state.albumArtist, "")) {
            encoder.encodeStringElement(desc, 3, state.albumArtist);
        }
        if (encoder.shouldEncodeElementDefault(desc, 4) || state.trackNumber != 0) {
            encoder.encodeIntElement(desc, 4, state.trackNumber);
        }
        if (encoder.shouldEncodeElementDefault(desc, 5) || !Objects.equals(state.genres, CollectionsKt.emptyList())) {
            encoder.encodeSerializableElement(desc, 5, (SerializationStrategy) lazys[5].getValue(), state.genres);
        }
        if (encoder.shouldEncodeElementDefault(desc, 6) || !Objects.equals(state.playbackType, "")) {
            encoder.encodeStringElement(desc, 6, state.playbackType);
        }
        if (encoder.shouldEncodeElementDefault(desc, 7) || !Objects.equals(state.subtitle, "")) {
            encoder.encodeStringElement(desc, 7, state.subtitle);
        }
    }

    private static void writeMediaTimingAndExtraFields(
        MusicHudFeature.MediaState state, CompositeEncoder encoder, SerialDescriptor desc, Lazy[] lazys
    ) {
        if (encoder.shouldEncodeElementDefault(desc, 8) || state.duration != 0) {
            encoder.encodeIntElement(desc, 8, state.duration);
        }
        if (encoder.shouldEncodeElementDefault(desc, 9) || state.position != 0) {
            encoder.encodeIntElement(desc, 9, state.position);
        }
        if (encoder.shouldEncodeElementDefault(desc, 10) || state.minSeekTime != 0) {
            encoder.encodeIntElement(desc, 10, state.minSeekTime);
        }
        if (encoder.shouldEncodeElementDefault(desc, 11) || state.maxSeekTime != 0) {
            encoder.encodeIntElement(desc, 11, state.maxSeekTime);
        }
        if (encoder.shouldEncodeElementDefault(desc, 12) || state.startTime != 0) {
            encoder.encodeIntElement(desc, 12, state.startTime);
        }
        if (encoder.shouldEncodeElementDefault(desc, 13) || state.endTime != 0) {
            encoder.encodeIntElement(desc, 13, state.endTime);
        }
        if (encoder.shouldEncodeElementDefault(desc, 14) || state.isPlaying) {
            encoder.encodeBooleanElement(desc, 14, state.isPlaying);
        }
        if (encoder.shouldEncodeElementDefault(desc, 15) || state.thumbnail != null) {
            encoder.encodeNullableSerializableElement(desc, 15, StringSerializer.INSTANCE, state.thumbnail);
        }
        if (encoder.shouldEncodeElementDefault(desc, 16) || state.lyrics != null) {
            encoder.encodeNullableSerializableElement(desc, 16, (SerializationStrategy) lazys[16].getValue(), state.lyrics);
        }
    }

    public static MusicHudFeature.MediaState deserializeMediaState(Decoder decoder, SerialDescriptor desc, Lazy[] lazys) {
        CompositeDecoder composite = decoder.beginStructure(desc);
        MediaStateBuilder builder = new MediaStateBuilder();
        if (composite.decodeSequentially()) {
            decodeMediaStateSequentially(composite, desc, lazys, builder);
        } else {
            decodeMediaStateIndexed(composite, desc, lazys, builder);
        }
        composite.endStructure(desc);
        return builder.build();
    }

    private static void decodeMediaStateSequentially(
        CompositeDecoder composite, SerialDescriptor desc, Lazy[] lazys, MediaStateBuilder b
    ) {
        b.title = composite.decodeStringElement(desc, 0);
        b.artist = composite.decodeStringElement(desc, 1);
        b.album = composite.decodeStringElement(desc, 2);
        b.albumArtist = composite.decodeStringElement(desc, 3);
        b.trackNumber = composite.decodeIntElement(desc, 4);
        b.genres = (List) composite.decodeSerializableElement(desc, 5, (DeserializationStrategy) lazys[5].getValue(), null);
        b.playbackType = composite.decodeStringElement(desc, 6);
        b.subtitle = composite.decodeStringElement(desc, 7);
        b.duration = composite.decodeIntElement(desc, 8);
        b.position = composite.decodeIntElement(desc, 9);
        b.minSeekTime = composite.decodeIntElement(desc, 10);
        b.maxSeekTime = composite.decodeIntElement(desc, 11);
        b.startTime = composite.decodeIntElement(desc, 12);
        b.endTime = composite.decodeIntElement(desc, 13);
        b.isPlaying = composite.decodeBooleanElement(desc, 14);
        b.thumbnail = (String) composite.decodeNullableSerializableElement(desc, 15, StringSerializer.INSTANCE, null);
        b.lyrics = (List) composite.decodeNullableSerializableElement(desc, 16, (DeserializationStrategy) lazys[16].getValue(), null);
        b.seenMask = 131071;
    }

    private static void decodeMediaStateIndexed(
        CompositeDecoder composite, SerialDescriptor desc, Lazy[] lazys, MediaStateBuilder b
    ) {
        while (true) {
            int index = composite.decodeElementIndex(desc);
            if (index == -1) {
                return;
            }
            if (index < 8) {
                decodeMetadataElement(composite, desc, lazys, index, b);
            } else {
                decodeTimingOrExtraElement(composite, desc, lazys, index, b);
            }
            b.seenMask |= (1 << index);
        }
    }

    private static void decodeMetadataElement(
        CompositeDecoder composite, SerialDescriptor desc, Lazy[] lazys, int index, MediaStateBuilder b
    ) {
        switch (index) {
            case 0 -> b.title = composite.decodeStringElement(desc, 0);
            case 1 -> b.artist = composite.decodeStringElement(desc, 1);
            case 2 -> b.album = composite.decodeStringElement(desc, 2);
            case 3 -> b.albumArtist = composite.decodeStringElement(desc, 3);
            case 4 -> b.trackNumber = composite.decodeIntElement(desc, 4);
            case 5 -> b.genres = (List) composite.decodeSerializableElement(desc, 5, (DeserializationStrategy) lazys[5].getValue(), b.genres);
            case 6 -> b.playbackType = composite.decodeStringElement(desc, 6);
            case 7 -> b.subtitle = composite.decodeStringElement(desc, 7);
            default -> throw new UnknownFieldException(index);
        }
    }

    private static void decodeTimingOrExtraElement(
        CompositeDecoder composite, SerialDescriptor desc, Lazy[] lazys, int index, MediaStateBuilder b
    ) {
        switch (index) {
            case 8 -> b.duration = composite.decodeIntElement(desc, 8);
            case 9 -> b.position = composite.decodeIntElement(desc, 9);
            case 10 -> b.minSeekTime = composite.decodeIntElement(desc, 10);
            case 11 -> b.maxSeekTime = composite.decodeIntElement(desc, 11);
            case 12 -> b.startTime = composite.decodeIntElement(desc, 12);
            case 13 -> b.endTime = composite.decodeIntElement(desc, 13);
            case 14 -> b.isPlaying = composite.decodeBooleanElement(desc, 14);
            case 15 -> b.thumbnail = (String) composite.decodeNullableSerializableElement(desc, 15, StringSerializer.INSTANCE, b.thumbnail);
            case 16 -> b.lyrics = (List) composite.decodeNullableSerializableElement(desc, 16, (DeserializationStrategy) lazys[16].getValue(), b.lyrics);
            default -> throw new UnknownFieldException(index);
        }
    }

    private static final class MediaStateBuilder {
        int seenMask;
        String title;
        String artist;
        String album;
        String albumArtist;
        int trackNumber;
        List genres;
        String playbackType;
        String subtitle;
        int duration;
        int position;
        int minSeekTime;
        int maxSeekTime;
        int startTime;
        int endTime;
        boolean isPlaying;
        String thumbnail;
        List lyrics;

        MusicHudFeature.MediaState build() {
            return new MusicHudFeature.MediaState(
                this.seenMask, this.title, this.artist, this.album, this.albumArtist,
                this.trackNumber, this.genres, this.playbackType, this.subtitle,
                this.duration, this.position, this.minSeekTime, this.maxSeekTime,
                this.startTime, this.endTime, this.isPlaying, this.thumbnail, this.lyrics, null
            );
        }
    }

    public static final class Holder {
        public final void onMediaStateChanged(String payload) {
        }
    }

    public static final class PlayingMusicTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;

        public PlayingMusicTask(Continuation continuation) {
            super(2, continuation);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    long debounceDelay = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(debounceDelay, this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            if (System.currentTimeMillis() - MusicMediaSessionController.getLastKeyPressMs() >= 500L) {
                dispatchMediaKeyAction(MusicMediaSessionController.getTickCounter());
                MusicMediaSessionController.setTickCounter(0);
            }
            return Unit.INSTANCE;
        }

        private static void dispatchMediaKeyAction(int presses) {
            switch (presses) {
                case 1 -> {
                    MusicHudFeature.MediaState current = MusicHudFeature.INSTANCE.getUiState();
                    boolean shouldResume = current != null && !current.isPlaying();
                    NebulaChatLogger.processTextInternal(shouldResume ? "Playing music" : "Pausing music");
                }
                case 2 -> NebulaChatLogger.processTextInternal("Skipping to next song");
                case 3 -> NebulaChatLogger.processTextInternal("Going to previous song");
                default -> {
                }
            }
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new PlayingMusicTask(continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((PlayingMusicTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }
}
