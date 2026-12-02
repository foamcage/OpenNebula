package zip.nebula.client.feature.visuals;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LongSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.visuals.hud.MusicLyricScrollView;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.InputController;

public final class MusicHudFeature implements FeatureBase, SettingsOwner {
    public static final MusicHudFeature INSTANCE = new MusicHudFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(MusicHudFeature.class, "showMusicHud", "getShowMusicHud()Z", 0),
        new PropertyReference1Impl(MusicHudFeature.class, "showLyrics", "getShowLyrics()Z", 0),
        new PropertyReference1Impl(MusicHudFeature.class, "controlKeybind", "getControlKeybind()Lzip/nebula/client/config/setting/Keybind;", 0)
    };
    public static final SettingCategory musicIntegrationCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        VisualsModule.INSTANCE.getConfigManager(), "Music Integration", null, 2, null
    );
    public static final List music = CollectionsKt.listOf(
        new HudPanelEntry("Music", (Function0) MusicHudFeature::isReady, MusicHudFeature.MusicHudComposables.INSTANCE.getFunction())
    );
    public static final ToggleSetting showMusicHudSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Show Music HUD", "Display your currently playing song on your screen", null, null, 24, null
    );
    public static final ToggleSetting showLyricsSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE, false, "Show Lyrics", "Show time-synced lyrics in the music HUD when available", null, null, 24, null
    );
    public static final KeybindSetting playPauseSkipPreviousSongSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Play/Pause/Skip/Previous Song",
        "Once to play/pause, twice to skip, thrice to go to previous song",
        (Function1) boolVal -> MusicHudFeature.onEnabled(((Boolean) boolVal).booleanValue()),
        null,
        null,
        48,
        null
    );
    public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);

    public static final int getTickCounter() {
        return MusicMediaSessionController.getTickCounter();
    }

    public static final void setTickCounter(int idx) {
        MusicMediaSessionController.setTickCounter(idx);
    }

    public static final long getTIMESTAMP() {
        return MusicMediaSessionController.getLastKeyPressMs();
    }

    public final void setUiState(MusicHudFeature.MediaState mediaState) {
        uiState.setValue(mediaState);
    }

    public final MusicHudFeature.MediaState getUiState() {
        State state = uiState;
        return (MusicHudFeature.MediaState) state.getValue();
    }

    public final void runNativeAction() {
        MusicMediaSessionController.ensureNativeSessionInitialized();
    }

    public final boolean getShowMusicHud() {
        return (Boolean) showMusicHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final boolean getShowLyrics() {
        return (Boolean) showLyricsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final boolean isReady() {
        return INSTANCE.getShowMusicHud();
    }

    public static final void processShowMusicHudFeature(MusicHudFeature feature, MusicHudFeature.MediaState mediaState) {
        MusicMediaSessionController.mergeAndApplyMediaState(feature, mediaState);
    }

    public static final Unit onEnabled(boolean flag) {
        return MusicMediaSessionController.onControlKeyPressed(flag);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return musicIntegrationCategory;
    }

    @Override
    public List getFeatureSettings() {
        return music;
    }

    @Serializable
    public static final class MediaState {
        public static final MusicHudFeature.MediaState.Companion COMPANION = new MusicHudFeature.MediaState.Companion(null);
        public static final Lazy[] lazyValueArray = new Lazy[]{
            null, null, null, null, null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) MusicHudFeature.MediaState::encodePayload),
            null, null, null, null, null, null, null, null, null, null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) MusicHudFeature.MediaState::encodePayloadPrimary)
        };

        public final String title;
        public final String artist;
        public final String album;
        public final String albumArtist;
        public final int trackNumber;
        public final List genres;
        public final String playbackType;
        public final String subtitle;
        public final int duration;
        public final int position;
        public final int minSeekTime;
        public final int maxSeekTime;
        public final int startTime;
        public final int endTime;
        public final boolean isPlaying;
        public final String thumbnail;
        public final List lyrics;

        public MediaState(
            int seenMask, String title, String artist, String album, String albumArtist, int trackNumber, List genres,
            String playbackType, String subtitle, int duration, int position, int minSeekTime, int maxSeekTime,
            int startTime, int endTime, boolean isPlaying, String thumbnail, List lyrics,
            SerializationConstructorMarker serializationMarker
        ) {
            if ((0 & seenMask) != 0) {
                PluginExceptionsKt.throwMissingFieldException(seenMask, 0, MusicHudFeature.MediaState.Serializer.INSTANCE.getDescriptor());
            }
            this.title = (seenMask & 1) == 0 ? "" : title;
            this.artist = (seenMask & 2) == 0 ? "" : artist;
            this.album = (seenMask & 4) == 0 ? "" : album;
            this.albumArtist = (seenMask & 8) == 0 ? "" : albumArtist;
            this.trackNumber = (seenMask & 16) == 0 ? 0 : trackNumber;
            this.genres = (seenMask & 32) == 0 ? CollectionsKt.emptyList() : genres;
            this.playbackType = (seenMask & 64) == 0 ? "" : playbackType;
            this.subtitle = (seenMask & 128) == 0 ? "" : subtitle;
            this.duration = (seenMask & 256) == 0 ? 0 : duration;
            this.position = (seenMask & 512) == 0 ? 0 : position;
            this.minSeekTime = (seenMask & 1024) == 0 ? 0 : minSeekTime;
            this.maxSeekTime = (seenMask & 2048) == 0 ? 0 : maxSeekTime;
            this.startTime = (seenMask & 4096) == 0 ? 0 : startTime;
            this.endTime = (seenMask & 8192) == 0 ? 0 : endTime;
            this.isPlaying = (seenMask & 16384) != 0 && isPlaying;
            this.thumbnail = (seenMask & 32768) == 0 ? null : thumbnail;
            this.lyrics = (seenMask & 65536) == 0 ? null : lyrics;
        }

        public MediaState() {
            this(null, null, null, null, 0, null, null, null, 0, 0, 0, 0, 0, 0, false, null, null, 131071, null);
        }

        public MediaState(
            String title, String artist, String album, String albumArtist, int trackNumber, List genres,
            String playbackType, String subtitle, int duration, int position, int minSeekTime, int maxSeekTime,
            int startTime, int endTime, boolean isPlaying, String thumbnail, List lyrics
        ) {
            this.title = title;
            this.artist = artist;
            this.album = album;
            this.albumArtist = albumArtist;
            this.trackNumber = trackNumber;
            this.genres = genres;
            this.playbackType = playbackType;
            this.subtitle = subtitle;
            this.duration = duration;
            this.position = position;
            this.minSeekTime = minSeekTime;
            this.maxSeekTime = maxSeekTime;
            this.startTime = startTime;
            this.endTime = endTime;
            this.isPlaying = isPlaying;
            this.thumbnail = thumbnail;
            this.lyrics = lyrics;
        }

        public MediaState(
            String title, String artist, String album, String albumArtist, int trackNumber, List genres,
            String playbackType, String subtitle, int duration, int position, int minSeekTime, int maxSeekTime,
            int startTime, int endTime, boolean isPlaying, String thumbnail, List lyrics,
            int defaultsMask, DefaultConstructorMarker defaultMarker
        ) {
            this(
                defaultString(title, defaultsMask, 1),
                defaultString(artist, defaultsMask, 2),
                defaultString(album, defaultsMask, 4),
                defaultString(albumArtist, defaultsMask, 8),
                defaultInt(trackNumber, defaultsMask, 16),
                defaultGenres(genres, defaultsMask, 32),
                defaultString(playbackType, defaultsMask, 64),
                defaultString(subtitle, defaultsMask, 128),
                defaultInt(duration, defaultsMask, 256),
                defaultInt(position, defaultsMask, 512),
                defaultInt(minSeekTime, defaultsMask, 1024),
                defaultInt(maxSeekTime, defaultsMask, 2048),
                defaultInt(startTime, defaultsMask, 4096),
                defaultInt(endTime, defaultsMask, 8192),
                (defaultsMask & 16384) == 0 && isPlaying,
                defaultNullable(thumbnail, defaultsMask, 32768),
                defaultNullable(lyrics, defaultsMask, 65536)
            );
        }

        private static String defaultString(String val, int mask, int bit) {
            return (mask & bit) != 0 ? "" : val;
        }

        private static int defaultInt(int val, int mask, int bit) {
            return (mask & bit) != 0 ? 0 : val;
        }

        private static List defaultGenres(List val, int mask, int bit) {
            return (mask & bit) != 0 ? CollectionsKt.emptyList() : val;
        }

        private static <T> T defaultNullable(T val, int mask, int bit) {
            return (mask & bit) != 0 ? null : val;
        }

        public final String getTitle() { return this.title; }
        public final String getArtist() { return this.artist; }
        public final String getAlbum() { return this.album; }
        public final String getAlbumArtist() { return this.albumArtist; }
        public final int getTrackNumber() { return this.trackNumber; }
        public final List getGenres() { return this.genres; }
        public final String getPlaybackType() { return this.playbackType; }
        public final String getSubtitle() { return this.subtitle; }
        public final int getDuration() { return this.duration; }
        public final int getPosition() { return this.position; }
        public final int getMinSeekTime() { return this.minSeekTime; }
        public final int getMaxSeekTime() { return this.maxSeekTime; }
        public final int getStartTime() { return this.startTime; }
        public final int getEndTime() { return this.endTime; }
        public final boolean isPlaying() { return this.isPlaying; }
        public final String getThumbnail() { return this.thumbnail; }
        public final List getLyrics() { return this.lyrics; }

        public final MusicHudFeature.MediaState resolveMediaStateForLabel(
            String title, String artist, String album, String albumArtist, int trackNumber, List genres,
            String playbackType, String subtitle, int duration, int position, int minSeekTime, int maxSeekTime,
            int startTime, int endTime, boolean isPlaying, String thumbnail, List lyrics
        ) {
            return new MusicHudFeature.MediaState(
                title, artist, album, albumArtist, trackNumber, genres, playbackType, subtitle,
                duration, position, minSeekTime, maxSeekTime, startTime, endTime, isPlaying, thumbnail, lyrics
            );
        }

        public static final KSerializer encodePayload() {
            return new ArrayListSerializer(StringSerializer.INSTANCE);
        }

        public static final KSerializer encodePayloadPrimary() {
            return new ArrayListSerializer(MusicHudFeature.LyricLine.Serializer.INSTANCE);
        }

        public static final Lazy[] getLazyValueArray() {
            return lazyValueArray;
        }

        public static int getCountAlt() {
            return 0;
        }

        @JvmStatic
        public static final void writeSelf(
            MusicHudFeature.MediaState mediaState, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor
        ) {
            MusicMediaSessionController.writeMediaStateSelf(mediaState, compositeEncoder, serialDescriptor, lazyValueArray);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MusicHudFeature.MediaState that)) {
                return false;
            }
            return this.trackNumber == that.trackNumber
                && this.duration == that.duration
                && this.position == that.position
                && this.minSeekTime == that.minSeekTime
                && this.maxSeekTime == that.maxSeekTime
                && this.startTime == that.startTime
                && this.endTime == that.endTime
                && this.isPlaying == that.isPlaying
                && Objects.equals(this.title, that.title)
                && Objects.equals(this.artist, that.artist)
                && Objects.equals(this.album, that.album)
                && Objects.equals(this.albumArtist, that.albumArtist)
                && Objects.equals(this.genres, that.genres)
                && Objects.equals(this.playbackType, that.playbackType)
                && Objects.equals(this.subtitle, that.subtitle)
                && Objects.equals(this.thumbnail, that.thumbnail)
                && Objects.equals(this.lyrics, that.lyrics);
        }

        @Override
        public int hashCode() {
            int hash = this.title.hashCode();
            hash = hash * 31 + this.artist.hashCode();
            hash = hash * 31 + this.album.hashCode();
            hash = hash * 31 + this.albumArtist.hashCode();
            hash = hash * 31 + Integer.hashCode(this.trackNumber);
            hash = hash * 31 + this.genres.hashCode();
            hash = hash * 31 + this.playbackType.hashCode();
            hash = hash * 31 + this.subtitle.hashCode();
            hash = hash * 31 + Integer.hashCode(this.duration);
            hash = hash * 31 + Integer.hashCode(this.position);
            hash = hash * 31 + Integer.hashCode(this.minSeekTime);
            hash = hash * 31 + Integer.hashCode(this.maxSeekTime);
            hash = hash * 31 + Integer.hashCode(this.startTime);
            hash = hash * 31 + Integer.hashCode(this.endTime);
            hash = hash * 31 + Boolean.hashCode(this.isPlaying);
            int thumbHash = this.thumbnail == null ? 0 : this.thumbnail.hashCode();
            int lyricsHash = this.lyrics == null ? 0 : this.lyrics.hashCode();
            return (hash * 31 + thumbHash) * 31 + lyricsHash;
        }

        @Override
        public String toString() {
            return "MediaState(title=" + this.title + ", artist=" + this.artist + ", album=" + this.album
                + ", albumArtist=" + this.albumArtist + ", trackNumber=" + this.trackNumber + ", genres=" + this.genres
                + ", playbackType=" + this.playbackType + ", subtitle=" + this.subtitle + ", duration=" + this.duration
                + ", position=" + this.position + ", minSeekTime=" + this.minSeekTime + ", maxSeekTime=" + this.maxSeekTime
                + ", startTime=" + this.startTime + ", endTime=" + this.endTime + ", is_playing=" + this.isPlaying
                + ", thumbnail=" + this.thumbnail + ", lyrics=" + this.lyrics + ")";
        }

        public static final class Companion {
            public Companion() {
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }

            public final KSerializer getKSerializer() {
                return MusicHudFeature.MediaState.Serializer.INSTANCE;
            }
        }

        @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
        public static final class Serializer implements GeneratedSerializer {
            public static final MusicHudFeature.MediaState.Serializer INSTANCE = new MusicHudFeature.MediaState.Serializer();
            public static final SerialDescriptor DESCRIPTOR = MusicMediaSessionController.createMediaStateDescriptor(INSTANCE);

            public final void serializeTyped(Encoder encoder, MusicHudFeature.MediaState mediaState) {
                CompositeEncoder composite = encoder.beginStructure(DESCRIPTOR);
                MusicHudFeature.MediaState.writeSelf(mediaState, composite, DESCRIPTOR);
                composite.endStructure(DESCRIPTOR);
            }

            public final MusicHudFeature.MediaState deserializeTyped(Decoder decoder) {
                return MusicMediaSessionController.deserializeMediaState(decoder, DESCRIPTOR, MusicHudFeature.MediaState.getLazyValueArray());
            }

            @Override
            public final SerialDescriptor getDescriptor() {
                return DESCRIPTOR;
            }

            @Override
            public final KSerializer[] childSerializers() {
                Lazy[] lazys = MusicHudFeature.MediaState.getLazyValueArray();
                return new KSerializer[]{
                    StringSerializer.INSTANCE, StringSerializer.INSTANCE, StringSerializer.INSTANCE, StringSerializer.INSTANCE,
                    IntSerializer.INSTANCE, (KSerializer) lazys[5].getValue(), StringSerializer.INSTANCE, StringSerializer.INSTANCE,
                    IntSerializer.INSTANCE, IntSerializer.INSTANCE, IntSerializer.INSTANCE, IntSerializer.INSTANCE,
                    IntSerializer.INSTANCE, IntSerializer.INSTANCE, BooleanSerializer.INSTANCE,
                    BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
                    BuiltinSerializersKt.getNullable((KSerializer) lazys[16].getValue())
                };
            }

            @Override
            public void serialize(Encoder encoder, Object obj) {
                this.serializeTyped(encoder, (MusicHudFeature.MediaState) obj);
            }

            @Override
            public Object deserialize(Decoder decoder) {
                return this.deserializeTyped(decoder);
            }
        }
    }

    @Serializable
    public static final class LyricLine {
        public final long atMs;
        public final String text;

        public LyricLine(long atMs, String text) {
            this.atMs = atMs;
            this.text = text;
        }

        public LyricLine(long atMs, String text, int defaultsMask, DefaultConstructorMarker defaultMarker) {
            this((defaultsMask & 1) != 0 ? 0L : atMs, text, (defaultsMask & 2) != 0);
        }

        private LyricLine(long atMs, String text, boolean useDefaultText) {
            this(atMs, useDefaultText ? "" : text);
        }

        public LyricLine(int seenMask, long atMs, String text, SerializationConstructorMarker serializationMarker) {
            if ((0 & seenMask) != 0) {
                PluginExceptionsKt.throwMissingFieldException(seenMask, 0, MusicHudFeature.LyricLine.Serializer.INSTANCE.getDescriptor());
            }
            this.atMs = (seenMask & 1) == 0 ? 0L : atMs;
            this.text = (seenMask & 2) == 0 ? "" : text;
        }

        public LyricLine() {
            this(0L, null, 3, null);
        }

        public final long getAtMs() { return this.atMs; }
        public final String getText() { return this.text; }

        @JvmStatic
        public static final void writeSelf(
            MusicHudFeature.LyricLine lyricLine, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor
        ) {
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0) || lyricLine.atMs != 0L) {
                compositeEncoder.encodeLongElement(serialDescriptor, 0, lyricLine.atMs);
            }
            if (compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1) || !Objects.equals(lyricLine.text, "")) {
                compositeEncoder.encodeStringElement(serialDescriptor, 1, lyricLine.text);
            }
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof MusicHudFeature.LyricLine that)) {
                return false;
            }
            return this.atMs == that.atMs && Objects.equals(this.text, that.text);
        }

        @Override
        public int hashCode() {
            return Long.hashCode(this.atMs) * 31 + this.text.hashCode();
        }

        @Override
        public String toString() {
            return "LyricLine(at_ms=" + this.atMs + ", text=" + this.text + ")";
        }

        @Deprecated(message = "This synthesized declaration should not be used directly", level = DeprecationLevel.HIDDEN)
        public static final class Serializer implements GeneratedSerializer {
            public static final MusicHudFeature.LyricLine.Serializer INSTANCE = new MusicHudFeature.LyricLine.Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            static {
                PluginGeneratedSerialDescriptor desc = new PluginGeneratedSerialDescriptor(
                    "zip.nebula.client.modules.impl.visuals.features.MusicIntegration.LyricLine", INSTANCE, 2
                );
                desc.addElement("at_ms", true);
                desc.addElement("text", true);
                DESCRIPTOR = desc;
            }

            public final void serializeTyped(Encoder encoder, MusicHudFeature.LyricLine lyricLine) {
                CompositeEncoder composite = encoder.beginStructure(DESCRIPTOR);
                MusicHudFeature.LyricLine.writeSelf(lyricLine, composite, DESCRIPTOR);
                composite.endStructure(DESCRIPTOR);
            }

            public final MusicHudFeature.LyricLine deserializeTyped(Decoder decoder) {
                CompositeDecoder composite = decoder.beginStructure(DESCRIPTOR);
                int seenMask = 0;
                long atMs = 0L;
                String text = null;
                if (composite.decodeSequentially()) {
                    atMs = composite.decodeLongElement(DESCRIPTOR, 0);
                    text = composite.decodeStringElement(DESCRIPTOR, 1);
                    seenMask = 3;
                } else {
                    boolean reading = true;
                    while (reading) {
                        int idx = composite.decodeElementIndex(DESCRIPTOR);
                        switch (idx) {
                            case -1 -> reading = false;
                            case 0 -> { atMs = composite.decodeLongElement(DESCRIPTOR, 0); seenMask |= 1; }
                            case 1 -> { text = composite.decodeStringElement(DESCRIPTOR, 1); seenMask |= 2; }
                            default -> throw new UnknownFieldException(idx);
                        }
                    }
                }
                composite.endStructure(DESCRIPTOR);
                return new MusicHudFeature.LyricLine(seenMask, atMs, text, null);
            }

            @Override
            public final SerialDescriptor getDescriptor() {
                return DESCRIPTOR;
            }

            @Override
            public final KSerializer[] childSerializers() {
                return new KSerializer[]{LongSerializer.INSTANCE, StringSerializer.INSTANCE};
            }

            @Override
            public void serialize(Encoder encoder, Object obj) {
                this.serializeTyped(encoder, (MusicHudFeature.LyricLine) obj);
            }

            @Override
            public Object deserialize(Decoder decoder) {
                return this.deserializeTyped(decoder);
            }
        }
    }

    public static final class MusicHudComposables {
        public static final MusicHudFeature.MusicHudComposables INSTANCE = new MusicHudFeature.MusicHudComposables();
        public static Function2 function = ComposableLambdaKt.composableLambdaInstance(
            1067817609,
            false,
            (Function2) (composer, number) -> MusicHudFeature.MusicHudComposables.composeContent(
                (Composer) composer, ((Number) number).intValue()
            )
        );

        public final Function2 getFunction() {
            return function;
        }

        public static final Unit composeContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                MusicLyricScrollView.renderSection(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
