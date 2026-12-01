package zip.nebula.client.feature.visuals;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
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
import kotlinx.serialization.json.Json;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.nativebridge.KeepNative;
import zip.nebula.client.nativebridge.NativeBridge;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.visuals.hud.MusicLyricScrollView;
public final class MusicHudFeature implements FeatureBase, SettingsOwner {
   public static final MusicHudFeature INSTANCE = new MusicHudFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory musicIntegrationCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Music Integration", null, 2, null);
   public static final List music = CollectionsKt.listOf(
      new HudPanelEntry("Music", ((kotlin.jvm.functions.Function0) MusicHudFeature::isReady), MusicHudFeature.MusicHudComposables.INSTANCE.getFunction())
   );
   public static final ToggleSetting showMusicHudSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Show Music HUD", "Display your currently playing song on your screen", null, null, 24, null
   );
   public static final ToggleSetting showLyricsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Show Lyrics", "Show time-synced lyrics in the music HUD when available", null, null, 24, null
   );
   public static long TIMESTAMP;
   public static int tickCounter;
   public static final KeybindSetting playPauseSkipPreviousSongSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      InputController.INSTANCE.getKeyFromCode(-1),
      "Play/Pause/Skip/Previous Song",
      "Once to play/pause, twice to skip, thrice to go to previous song",
      ((kotlin.jvm.functions.Function1) boolVal -> MusicHudFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())),
      null,
      null,
      48,
      null
   );
   public static final MutableState uiState;


   public static final int getTickCounter() {
      return tickCounter;
   }

   public final void setUiState(MusicHudFeature.MediaState mediaState) {
      MutableState state = uiState;
      state.setValue(mediaState);
   }





   public static final void setTickCounter(int idx) {
      tickCounter = idx;
   }

   public static final long getTIMESTAMP() {
      return TIMESTAMP;
   }

   public final MusicHudFeature.MediaState getUiState() {
      State state = uiState;
      return (MusicHudFeature.MediaState)state.getValue();
   }

   private void applyMediaState(MusicHudFeature.MediaState mediaState) {
      MusicHudFeature.MediaState uiState2 = this.getUiState();
      if (uiState2 == null) {
         uiState2 = new MusicHudFeature.MediaState(null, null, null, null, 0, null, null, null, 0, 0, 0, 0, 0, 0, false, null, null, 131071, null);
      }

      MusicHudFeature.MediaState mediaState2 = uiState2;
      boolean flag = mediaState.getTitle().length() > 0 && !Objects.equals(mediaState.getTitle(), mediaState2.getTitle());
      String title = mediaState.getTitle();
      int idx = 0;
      String str = title.length() > 0 ? title : null;
      if (str == null) {
         str = mediaState2.getTitle();
      }

      String text2 = str;
      String artist = mediaState.getArtist();
      str = artist.length() > 0 ? artist : null;
      if (str == null) {
         str = mediaState2.getArtist();
      }

      String text3 = str;
      String album = mediaState.getAlbum();
      str = album.length() > 0 ? album : null;
      if (str == null) {
         str = mediaState2.getAlbum();
      }

      title = str;
      String albumArtist = mediaState.getAlbumArtist();
      int index = 0;
      str = albumArtist.length() > 0 ? albumArtist : null;
      if (str == null) {
         str = mediaState2.getAlbumArtist();
      }

      artist = str;
      Integer trackNumber = mediaState.getTrackNumber();
      index = trackNumber.intValue();
      int index2 = 0;
      idx = (index != 0 ? trackNumber : null) != null ? index != 0 ? trackNumber : null : mediaState2.getTrackNumber();
      List genres = mediaState.getGenres();
      int index3 = 0;
      List list = !genres.isEmpty() ? genres : null;
      if (list == null) {
         list = mediaState2.getGenres();
      }

      List list2 = list;
      String playbackType = mediaState.getPlaybackType();
      int index4 = 0;
      str = playbackType.length() > 0 ? playbackType : null;
      if (str == null) {
         str = mediaState2.getPlaybackType();
      }

      String text4 = str;
      String subtitle = mediaState.getSubtitle();
      int index5 = 0;
      str = subtitle.length() > 0 ? subtitle : null;
      if (str == null) {
         str = mediaState2.getSubtitle();
      }

      String text5 = str;
      Integer duration = mediaState.getDuration();
      index5 = duration.intValue();
      int index6 = 0;
      index2 = (index5 != 0 ? duration : null) != null ? index5 != 0 ? duration : null : mediaState2.getDuration();
      Integer position = mediaState.getPosition();
      index6 = position.intValue();
      int index7 = 0;
      index3 = (index6 != 0 ? position : null) != null ? index6 != 0 ? position : null : mediaState2.getPosition();
      Integer minSeekTime = mediaState.getMinSeekTime();
      index7 = minSeekTime.intValue();
      int index8 = 0;
      index4 = (index7 != 0 ? minSeekTime : null) != null ? index7 != 0 ? minSeekTime : null : mediaState2.getMinSeekTime();
      Integer maxSeekTime = mediaState.getMaxSeekTime();
      index8 = maxSeekTime.intValue();
      int index9 = 0;
      int index10 = (index8 != 0 ? maxSeekTime : null) != null ? index8 != 0 ? maxSeekTime : null : mediaState2.getMaxSeekTime();
      Integer startTime = mediaState.getStartTime();
      index9 = startTime.intValue();
      int index11 = 0;
      int index12 = (index9 != 0 ? startTime : null) != null ? index9 != 0 ? startTime : null : mediaState2.getStartTime();
      Integer endTime = mediaState.getEndTime();
      index11 = endTime.intValue();
      int index13 = (index11 != 0 ? endTime : null) != null ? index11 != 0 ? endTime : null : mediaState2.getEndTime();
      CharSequence thumbnail = mediaState.getThumbnail();
      String text6 = thumbnail != null && thumbnail.length() != 0 ? mediaState.getThumbnail() : (flag ? null : mediaState2.getThumbnail());
      Collection lyrics = mediaState.getLyrics();
      List list3 = lyrics != null && !lyrics.isEmpty() ? mediaState.getLyrics() : (flag ? null : mediaState2.getLyrics());
      boolean isPlaying = mediaState.isPlaying();
      this.setUiState(mediaState2.resolveMediaStateForLabel(text2, text3, title, artist, idx, list2, text4, text5, index2, index3, index4, index10, index12, index13, isPlaying, text6, list3));
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfae430} ({@code Java_zip_nebula_client_IlllIlllIlIllIIIlllllIllIlllIIlIIIIIlllIlIIIIlIIlllIIlIlIIllIlll__00024obliqa})
    * Original Class: {@code zip/nebula/client/IlllIlllIlIllIIIlllllIllIlllIIlIIIIIlllIlIIIIlIIlllIIlIlIIllIlll}
    * @jniSymbol {@code IlllIIlllIIlIIlIlIIIllIIlIIlIllllIIlIllIIIlIlIlIlIIIIlIllIllIIII}
    */
   public final native void runNativeAction();

   public final boolean getShowMusicHud() {
      return (Boolean)showMusicHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final boolean getShowLyrics() {
      return (Boolean)showLyricsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean isReady() {
      return INSTANCE.getShowMusicHud();
   }

   public static final void processShowMusicHudFeature(MusicHudFeature showMusicHudFeature, MusicHudFeature.MediaState mediaState) {
      showMusicHudFeature.applyMediaState(mediaState);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return musicIntegrationCategory;
   }











   @Override
   public List getFeatureSettings() {
      return music;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(MusicHudFeature.class, "showMusicHud", "getShowMusicHud()Z", 0),
         new PropertyReference1Impl(MusicHudFeature.class, "showLyrics", "getShowLyrics()Z", 0),
         new PropertyReference1Impl(
            MusicHudFeature.class,
            "controlKeybind",
            "getControlKeybind()Lzip/nebula/client/config/setting/Keybind;",
            0
         )
      };
      DELEGATED_PROPERTIES = kPropertys;
      MusicHudFeature.MediaState mediaState;
      if (!NebulaClient.INSTANCE.isNativeInitialized() && NativeBridge.nativeQueryMediaMetadataJson() != null) {
         Json json = NebulaRuntime.getJSON();
         String str = NativeBridge.nativeQueryMediaMetadataJson();
         json.getSerializersModule();
         mediaState = (MusicHudFeature.MediaState)json.decodeFromString(
            BuiltinSerializersKt.getNullable(MusicHudFeature.MediaState.COMPANION.getKSerializer()), str
         );
      } else {
         mediaState = null;
      }

      uiState = ComposeStateUtils.mutableStateOf(mediaState);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfae430}
    * JNI Export: {@code Java_zip_nebula_client_IlllIlllIlIllIIIlllllIllIlllIIlIIIIIlllIlIIIIlIIlllIIlIlIIllIlll__00024obliqa}
    * Original Class: {@code zip/nebula/client/IlllIlllIlIllIIIlllllIllIlllIIlIIIIIlllIlIIIIlIIlllIIlIlIIllIlll}
    */
   private static native void $obliqa();

   public static final Unit onEnabled(boolean flag) {
      if (!flag) {
         return Unit.INSTANCE;
      } else {
         long nowMs = System.currentTimeMillis();
         long val = nowMs - TIMESTAMP;
         if (val > 500L) {
            tickCounter = 1;
         } else {
            int idx = tickCounter++;
         }

         TIMESTAMP = nowMs;
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new MusicHudFeature.PlayingMusicTask(null));
         return Unit.INSTANCE;
      }
   }


   public static final class Holder {
      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfae890} ({@code Java_zip_nebula_client_IlllIlllIlIllIIIlllllIllIlllIIlIIIIIlllIlIIIIlIIlllIIlIlIIllIlll_00024IIIIIlIIIIllllIIlIlIIlllllIllIIlIllIIllIlIIllIIIllIlIIlIIlllIIII__00024obliqa})
       * Original Class: {@code zip/nebula/client/IlllIlllIlIllIIIlllllIllIlllIIlIIIIIlllIlIIIIlIIlllIIlIlIIllIlll$IIIIIlIIIIllllIIlIlIIlllllIllIIlIllIIllIlIIllIIIllIlIIlIIlllIIII}
       */
      @KeepNative
      public final native void onMediaStateChanged(String str);

      static {
         ObliqaBootstrapGuard.ensureBootstrapped();
         $obliqa();
      }

      /**
       * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * RVA: {@code 0xfae890}
       * JNI Export: {@code Java_zip_nebula_client_IlllIlllIlIllIIIlllllIllIlllIIlIIIIIlllIlIIIIlIIlllIIlIlIIllIlll_00024IIIIIlIIIIllllIIlIlIIlllllIllIIlIllIIllIlIIllIIIllIlIIlIIlllIIII__00024obliqa}
       * Original Class: {@code zip/nebula/client/IlllIlllIlIllIIIlllllIllIlllIIlIIIIIlllIlIIIIlIIlllIIlIlIIllIlll$IIIIIlIIIIllllIIlIlIIlllllIllIIlIllIIllIlIIllIIIllIlIIlIIlllIIII}
       */
      private static native void $obliqa();
   }

   @Serializable
   public static final class MediaState {
      public static final MusicHudFeature.MediaState.Companion COMPANION;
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
      public static final Lazy[] lazyValueArray;


      public final int getTrackNumber() {
         return this.trackNumber;
      }

      public final List getGenres() {
         return this.genres;
      }

      public final String getThumbnail() {
         return this.thumbnail;
      }

      public final MusicHudFeature.MediaState resolveMediaStateForLabel(
         String str,
         String str2,
         String str3,
         String str4,
         int idx,
         List list,
         String str5,
         String str6,
         int index,
         int offset,
         int step,
         int cursor,
         int count,
         int limit,
         boolean flag,
         String str7,
         List list2
      ) {
         return new MusicHudFeature.MediaState(str, str2, str3, str4, idx, list, str5, str6, index, offset, step, cursor, count, limit, flag, str7, list2);
      }

      public final String getArtist() {
         return this.artist;
      }

      public final String getAlbumArtist() {
         return this.albumArtist;
      }

      public final String getPlaybackType() {
         return this.playbackType;
      }

      public final int getPosition() {
         return this.position;
      }

      public final int getStartTime() {
         return this.startTime;
      }

      public final int getEndTime() {
         return this.endTime;
      }

      public static final KSerializer encodePayload() {
         return new ArrayListSerializer(StringSerializer.INSTANCE);
      }


      public final String getAlbum() {
         return this.album;
      }

      public final String getTitle() {
         return this.title;
      }

      public final int getDuration() {
         return this.duration;
      }

      public static final KSerializer encodePayloadPrimary() {
         return new ArrayListSerializer(MusicHudFeature.LyricLine.Serializer.INSTANCE);
      }

      public final String getSubtitle() {
         return this.subtitle;
      }

      public final boolean isPlaying() {
         return this.isPlaying;
      }

      public static final Lazy[] getLazyValueArray() {
         return lazyValueArray;
      }

      public static int getCountAlt() {
         return 0;
      }

      public final int getMinSeekTime() {
         return this.minSeekTime;
      }

      public final int getMaxSeekTime() {
         return this.maxSeekTime;
      }

      public MediaState(
         int idx,
         String str,
         String str2,
         String str3,
         String str4,
         int index,
         List list,
         String str5,
         String str6,
         int offset,
         int step,
         int cursor,
         int count,
         int limit,
         int bound,
         boolean flag,
         String str7,
         List list2,
         SerializationConstructorMarker serializationMarker
      ) {
         if ((0 & idx) != 0) {
            PluginExceptionsKt.throwMissingFieldException(idx, 0, MusicHudFeature.MediaState.Serializer.INSTANCE.getDescriptor());
         }

         super();
         if ((idx & 1) == 0) {
            this.title = "";
         } else {
            this.title = str;
         }

         if ((idx & 2) == 0) {
            this.artist = "";
         } else {
            this.artist = str2;
         }

         if ((idx & 4) == 0) {
            this.album = "";
         } else {
            this.album = str3;
         }

         if ((idx & 8) == 0) {
            this.albumArtist = "";
         } else {
            this.albumArtist = str4;
         }

         if ((idx & 16) == 0) {
            this.trackNumber = 0;
         } else {
            this.trackNumber = index;
         }

         if ((idx & 32) == 0) {
            this.genres = CollectionsKt.emptyList();
         } else {
            this.genres = list;
         }

         if ((idx & 64) == 0) {
            this.playbackType = "";
         } else {
            this.playbackType = str5;
         }

         if ((idx & 128) == 0) {
            this.subtitle = "";
         } else {
            this.subtitle = str6;
         }

         if ((idx & 256) == 0) {
            this.duration = 0;
         } else {
            this.duration = offset;
         }

         if ((idx & 512) == 0) {
            this.position = 0;
         } else {
            this.position = step;
         }

         if ((idx & 1024) == 0) {
            this.minSeekTime = 0;
         } else {
            this.minSeekTime = cursor;
         }

         if ((idx & 2048) == 0) {
            this.maxSeekTime = 0;
         } else {
            this.maxSeekTime = count;
         }

         if ((idx & 4096) == 0) {
            this.startTime = 0;
         } else {
            this.startTime = limit;
         }

         if ((idx & 8192) == 0) {
            this.endTime = 0;
         } else {
            this.endTime = bound;
         }

         if ((idx & 16384) == 0) {
            this.isPlaying = false;
         } else {
            this.isPlaying = flag;
         }

         if ((idx & 32768) == 0) {
            this.thumbnail = null;
         } else {
            this.thumbnail = str7;
         }

         if ((idx & 65536) == 0) {
            this.lyrics = null;
         } else {
            this.lyrics = list2;
         }
      }

      public MediaState() {
         this(null, null, null, null, 0, null, null, null, 0, 0, 0, 0, 0, 0, false, null, null, 131071, null);
      }

      public MediaState(
         String title2,
         String artist2,
         String album2,
         String albumArtist2,
         int trackNumber2,
         List genres2,
         String playbackType2,
         String subtitle2,
         int duration2,
         int position2,
         int minSeekTime2,
         int maxSeekTime2,
         int startTime2,
         int endTime2,
         boolean isPlaying2,
         String thumbnail2,
         List lyrics2
      ) {
         super();
         this.title = title2;
         this.artist = artist2;
         this.album = album2;
         this.albumArtist = albumArtist2;
         this.trackNumber = trackNumber2;
         this.genres = genres2;
         this.playbackType = playbackType2;
         this.subtitle = subtitle2;
         this.duration = duration2;
         this.position = position2;
         this.minSeekTime = minSeekTime2;
         this.maxSeekTime = maxSeekTime2;
         this.startTime = startTime2;
         this.endTime = endTime2;
         this.isPlaying = isPlaying2;
         this.thumbnail = thumbnail2;
         this.lyrics = lyrics2;
      }

      public MediaState(
         String str,
         String str2,
         String str3,
         String str4,
         int idx,
         List list,
         String str5,
         String str6,
         int index,
         int offset,
         int step,
         int cursor,
         int count,
         int limit,
         boolean flag,
         String str7,
         List list2,
         int bound,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((bound & 1) != 0) {
            str = "";
         }

         if ((bound & 2) != 0) {
            str2 = "";
         }

         if ((bound & 4) != 0) {
            str3 = "";
         }

         if ((bound & 8) != 0) {
            str4 = "";
         }

         if ((bound & 16) != 0) {
            idx = 0;
         }

         if ((bound & 32) != 0) {
            list = CollectionsKt.emptyList();
         }

         if ((bound & 64) != 0) {
            str5 = "";
         }

         if ((bound & 128) != 0) {
            str6 = "";
         }

         if ((bound & 256) != 0) {
            index = 0;
         }

         if ((bound & 512) != 0) {
            offset = 0;
         }

         if ((bound & 1024) != 0) {
            step = 0;
         }

         if ((bound & 2048) != 0) {
            cursor = 0;
         }

         if ((bound & 4096) != 0) {
            count = 0;
         }

         if ((bound & 8192) != 0) {
            limit = 0;
         }

         if ((bound & 16384) != 0) {
            flag = false;
         }

         if ((bound & 32768) != 0) {
            str7 = null;
         }

         if ((bound & 65536) != 0) {
            list2 = null;
         }

         this(str, str2, str3, str4, idx, list, str5, str6, index, offset, step, cursor, count, limit, flag, str7, list2);
      }

      static {
         if (getCountAlt() != 0) {
         }

         COMPANION = new MusicHudFeature.MediaState.Companion(null);
         Lazy[] lazys = new Lazy[]{
            null,
            null,
            null,
            null,
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) MusicHudFeature.MediaState::encodePayload)),
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) MusicHudFeature.MediaState::encodePayloadPrimary))
         };
         lazyValueArray = lazys;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MusicHudFeature.MediaState)) {
            return false;
         } else {
            MusicHudFeature.MediaState mediaState = (MusicHudFeature.MediaState)other;
            if (!Objects.equals(this.title, mediaState.title)) {
               return false;
            } else if (!Objects.equals(this.artist, mediaState.artist)) {
               return false;
            } else if (!Objects.equals(this.album, mediaState.album)) {
               return false;
            } else if (!Objects.equals(this.albumArtist, mediaState.albumArtist)) {
               return false;
            } else if (this.trackNumber != mediaState.trackNumber) {
               return false;
            } else if (!Objects.equals(this.genres, mediaState.genres)) {
               return false;
            } else if (!Objects.equals(this.playbackType, mediaState.playbackType)) {
               return false;
            } else if (!Objects.equals(this.subtitle, mediaState.subtitle)) {
               return false;
            } else if (this.duration != mediaState.duration) {
               return false;
            } else if (this.position != mediaState.position) {
               return false;
            } else if (this.minSeekTime != mediaState.minSeekTime) {
               return false;
            } else if (this.maxSeekTime != mediaState.maxSeekTime) {
               return false;
            } else if (this.startTime != mediaState.startTime) {
               return false;
            } else if (this.endTime != mediaState.endTime) {
               return false;
            } else if (this.isPlaying != mediaState.isPlaying) {
               return false;
            } else {
               return (Objects.equals(this.thumbnail, mediaState.thumbnail)) && (Objects.equals(this.lyrics, mediaState.lyrics));
            }
         }
      }

      @Override
      public String toString() {
         List lyrics2 = this.lyrics;
         String thumbnail2 = this.thumbnail;
         boolean isPlaying2 = this.isPlaying;
         int endTime2 = this.endTime;
         int startTime2 = this.startTime;
         int maxSeekTime2 = this.maxSeekTime;
         int minSeekTime2 = this.minSeekTime;
         int position2 = this.position;
         int duration2 = this.duration;
         String subtitle2 = this.subtitle;
         String playbackType2 = this.playbackType;
         List genres2 = this.genres;
         int trackNumber2 = this.trackNumber;
         String albumArtist2 = this.albumArtist;
         String album2 = this.album;
         String artist2 = this.artist;
         String title2 = this.title;
         return "MediaState(title="
            + title2
            + ", artist="
            + artist2
            + ", album="
            + album2
            + ", albumArtist="
            + albumArtist2
            + ", trackNumber="
            + trackNumber2
            + ", genres="
            + genres2
            + ", playbackType="
            + playbackType2
            + ", subtitle="
            + subtitle2
            + ", duration="
            + duration2
            + ", position="
            + position2
            + ", minSeekTime="
            + minSeekTime2
            + ", maxSeekTime="
            + maxSeekTime2
            + ", startTime="
            + startTime2
            + ", endTime="
            + endTime2
            + ", is_playing="
            + isPlaying2
            + ", thumbnail="
            + thumbnail2
            + ", lyrics="
            + lyrics2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.title.hashCode();
         idx = idx * 31 + this.artist.hashCode();
         idx = idx * 31 + this.album.hashCode();
         idx = idx * 31 + this.albumArtist.hashCode();
         idx = idx * 31 + Integer.hashCode(this.trackNumber);
         idx = idx * 31 + this.genres.hashCode();
         idx = idx * 31 + this.playbackType.hashCode();
         idx = idx * 31 + this.subtitle.hashCode();
         idx = idx * 31 + Integer.hashCode(this.duration);
         idx = idx * 31 + Integer.hashCode(this.position);
         idx = idx * 31 + Integer.hashCode(this.minSeekTime);
         idx = idx * 31 + Integer.hashCode(this.maxSeekTime);
         idx = idx * 31 + Integer.hashCode(this.startTime);
         idx = idx * 31 + Integer.hashCode(this.endTime);
         idx = idx * 31 + Boolean.hashCode(this.isPlaying);
         idx = idx * 31 + (this.thumbnail == null ? 0 : this.thumbnail.hashCode());
         return idx * 31 + (this.lyrics == null ? 0 : this.lyrics.hashCode());
      }

      public final List getLyrics() {
         return this.lyrics;
      }

      @JvmStatic
      public static final void writeSelf(MusicHudFeature.MediaState mediaState, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = lazyValueArray;
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!Objects.equals(mediaState.title, ""))) {
            compositeEncoder.encodeStringElement(serialDescriptor, 0, mediaState.title);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(mediaState.artist, ""))) {
            compositeEncoder.encodeStringElement(serialDescriptor, 1, mediaState.artist);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(mediaState.album, ""))) {
            compositeEncoder.encodeStringElement(serialDescriptor, 2, mediaState.album);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(mediaState.albumArtist, ""))) {
            compositeEncoder.encodeStringElement(serialDescriptor, 3, mediaState.albumArtist);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (mediaState.trackNumber != 0)) {
            compositeEncoder.encodeIntElement(serialDescriptor, 4, mediaState.trackNumber);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (!Objects.equals(mediaState.genres, CollectionsKt.emptyList()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 5, (SerializationStrategy)lazys[5].getValue(), mediaState.genres);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (!Objects.equals(mediaState.playbackType, ""))) {
            compositeEncoder.encodeStringElement(serialDescriptor, 6, mediaState.playbackType);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (!Objects.equals(mediaState.subtitle, ""))) {
            compositeEncoder.encodeStringElement(serialDescriptor, 7, mediaState.subtitle);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (mediaState.duration != 0)) {
            compositeEncoder.encodeIntElement(serialDescriptor, 8, mediaState.duration);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (mediaState.position != 0)) {
            compositeEncoder.encodeIntElement(serialDescriptor, 9, mediaState.position);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 10)) || (mediaState.minSeekTime != 0)) {
            compositeEncoder.encodeIntElement(serialDescriptor, 10, mediaState.minSeekTime);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 11)) || (mediaState.maxSeekTime != 0)) {
            compositeEncoder.encodeIntElement(serialDescriptor, 11, mediaState.maxSeekTime);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 12)) || (mediaState.startTime != 0)) {
            compositeEncoder.encodeIntElement(serialDescriptor, 12, mediaState.startTime);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 13)) || (mediaState.endTime != 0)) {
            compositeEncoder.encodeIntElement(serialDescriptor, 13, mediaState.endTime);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 14)) || (mediaState.isPlaying)) {
            compositeEncoder.encodeBooleanElement(serialDescriptor, 14, mediaState.isPlaying);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 15)) || (mediaState.thumbnail != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 15, StringSerializer.INSTANCE, mediaState.thumbnail);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 16)) || (mediaState.lyrics != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 16, (SerializationStrategy)lazys[16].getValue(), mediaState.lyrics);
         }
      }

      public static final class Companion {
         public final KSerializer getKSerializer() {
            return MusicHudFeature.MediaState.Serializer.INSTANCE;
         }

         public Companion() {
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final MusicHudFeature.MediaState.Serializer INSTANCE = new MusicHudFeature.MediaState.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, MusicHudFeature.MediaState mediaState) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            MusicHudFeature.MediaState.writeSelf(mediaState, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final MusicHudFeature.MediaState deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            String str = null;
            String text2 = null;
            String text3 = null;
            String text4 = null;
            int index = 0;
            List list = null;
            String text5 = null;
            String text6 = null;
            int index2 = 0;
            int index3 = 0;
            int index4 = 0;
            int index5 = 0;
            int index6 = 0;
            int index7 = 0;
            boolean matched = false;
            String text7 = null;
            List list2 = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] lazyValueArray2 = MusicHudFeature.MediaState.getLazyValueArray();
            if (compositeDecoder.decodeSequentially()) {
               str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
               idx |= 1;
               text2 = compositeDecoder.decodeStringElement(serialDescriptor, 1);
               idx |= 2;
               text3 = compositeDecoder.decodeStringElement(serialDescriptor, 2);
               idx |= 4;
               text4 = compositeDecoder.decodeStringElement(serialDescriptor, 3);
               idx |= 8;
               index = compositeDecoder.decodeIntElement(serialDescriptor, 4);
               idx |= 16;
               list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)lazyValueArray2[5].getValue(), list);
               idx |= 32;
               text5 = compositeDecoder.decodeStringElement(serialDescriptor, 6);
               idx |= 64;
               text6 = compositeDecoder.decodeStringElement(serialDescriptor, 7);
               idx |= 128;
               index2 = compositeDecoder.decodeIntElement(serialDescriptor, 8);
               idx |= 256;
               index3 = compositeDecoder.decodeIntElement(serialDescriptor, 9);
               idx |= 512;
               index4 = compositeDecoder.decodeIntElement(serialDescriptor, 10);
               idx |= 1024;
               index5 = compositeDecoder.decodeIntElement(serialDescriptor, 11);
               idx |= 2048;
               index6 = compositeDecoder.decodeIntElement(serialDescriptor, 12);
               idx |= 4096;
               index7 = compositeDecoder.decodeIntElement(serialDescriptor, 13);
               idx |= 8192;
               matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 14);
               idx |= 16384;
               text7 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 15, StringSerializer.INSTANCE, text7);
               idx |= 32768;
               list2 = (List)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 16, (DeserializationStrategy)lazyValueArray2[16].getValue(), list2);
               idx |= 65536;
            } else {
               while (flag) {
                  int index8 = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index8) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                        idx |= 1;
                        break;
                     case 1:
                        text2 = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                        idx |= 2;
                        break;
                     case 2:
                        text3 = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                        idx |= 4;
                        break;
                     case 3:
                        text4 = compositeDecoder.decodeStringElement(serialDescriptor, 3);
                        idx |= 8;
                        break;
                     case 4:
                        index = compositeDecoder.decodeIntElement(serialDescriptor, 4);
                        idx |= 16;
                        break;
                     case 5:
                        list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 5, (DeserializationStrategy)lazyValueArray2[5].getValue(), list);
                        idx |= 32;
                        break;
                     case 6:
                        text5 = compositeDecoder.decodeStringElement(serialDescriptor, 6);
                        idx |= 64;
                        break;
                     case 7:
                        text6 = compositeDecoder.decodeStringElement(serialDescriptor, 7);
                        idx |= 128;
                        break;
                     case 8:
                        index2 = compositeDecoder.decodeIntElement(serialDescriptor, 8);
                        idx |= 256;
                        break;
                     case 9:
                        index3 = compositeDecoder.decodeIntElement(serialDescriptor, 9);
                        idx |= 512;
                        break;
                     case 10:
                        index4 = compositeDecoder.decodeIntElement(serialDescriptor, 10);
                        idx |= 1024;
                        break;
                     case 11:
                        index5 = compositeDecoder.decodeIntElement(serialDescriptor, 11);
                        idx |= 2048;
                        break;
                     case 12:
                        index6 = compositeDecoder.decodeIntElement(serialDescriptor, 12);
                        idx |= 4096;
                        break;
                     case 13:
                        index7 = compositeDecoder.decodeIntElement(serialDescriptor, 13);
                        idx |= 8192;
                        break;
                     case 14:
                        matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 14);
                        idx |= 16384;
                        break;
                     case 15:
                        text7 = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 15, StringSerializer.INSTANCE, text7);
                        idx |= 32768;
                        break;
                     case 16:
                        list2 = (List)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 16, (DeserializationStrategy)lazyValueArray2[16].getValue(), list2);
                        idx |= 65536;
                        break;
                     default:
                        throw new UnknownFieldException(index8);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new MusicHudFeature.MediaState(
               idx, str, text2, text3, text4, index, list, text5, text6, index2, index3, index4, index5, index6, index7, matched, text7, list2, null
            );
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] lazyValueArray2 = MusicHudFeature.MediaState.getLazyValueArray();
            return new KSerializer[]{
               StringSerializer.INSTANCE,
               StringSerializer.INSTANCE,
               StringSerializer.INSTANCE,
               StringSerializer.INSTANCE,
               IntSerializer.INSTANCE,
               (KSerializer)lazyValueArray2[5].getValue(),
               StringSerializer.INSTANCE,
               StringSerializer.INSTANCE,
               IntSerializer.INSTANCE,
               IntSerializer.INSTANCE,
               IntSerializer.INSTANCE,
               IntSerializer.INSTANCE,
               IntSerializer.INSTANCE,
               IntSerializer.INSTANCE,
               BooleanSerializer.INSTANCE,
               BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable((KSerializer)lazyValueArray2[16].getValue())
            };
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (MusicHudFeature.MediaState)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.visuals.features.MusicIntegration.MediaState", INSTANCE, 17
            );
            pluginGeneratedSerialDescriptor.addElement("title", true);
            pluginGeneratedSerialDescriptor.addElement("artist", true);
            pluginGeneratedSerialDescriptor.addElement("album", true);
            pluginGeneratedSerialDescriptor.addElement("albumArtist", true);
            pluginGeneratedSerialDescriptor.addElement("trackNumber", true);
            pluginGeneratedSerialDescriptor.addElement("genres", true);
            pluginGeneratedSerialDescriptor.addElement("playbackType", true);
            pluginGeneratedSerialDescriptor.addElement("subtitle", true);
            pluginGeneratedSerialDescriptor.addElement("duration", true);
            pluginGeneratedSerialDescriptor.addElement("position", true);
            pluginGeneratedSerialDescriptor.addElement("minSeekTime", true);
            pluginGeneratedSerialDescriptor.addElement("maxSeekTime", true);
            pluginGeneratedSerialDescriptor.addElement("startTime", true);
            pluginGeneratedSerialDescriptor.addElement("endTime", true);
            pluginGeneratedSerialDescriptor.addElement("is_playing", true);
            pluginGeneratedSerialDescriptor.addElement("thumbnail", true);
            pluginGeneratedSerialDescriptor.addElement("lyrics", true);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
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
               long val = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
               Continuation continuation = this;
               this.label = 1;
               if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         if (System.currentTimeMillis() - MusicHudFeature.getTIMESTAMP() >= 500L) {
            switch (MusicHudFeature.getTickCounter()) {
               case 1:
                  MusicHudFeature.MediaState uiState2 = MusicHudFeature.INSTANCE.getUiState();
                  if ((uiState2 != null) && (!uiState2.isPlaying())) {
                     NativeBridge.nativeMediaNextTrack();
                     NebulaChatLogger.processTextInternal("Playing music");
                  } else {
                     NativeBridge.nativeMediaPlayPause();
                     NebulaChatLogger.processTextInternal("Pausing music");
                  }
                  break;
               case 2:
                  NativeBridge.nativeMediaPreviousTrack();
                  NebulaChatLogger.processTextInternal("Skipping to next song");
                  break;
               case 3:
                  NativeBridge.nativeStartMediaWatcher();
                  NebulaChatLogger.processTextInternal("Going to previous song");
            }

            MusicHudFeature.setTickCounter(0);
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new MusicHudFeature.PlayingMusicTask(continuation);
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((MusicHudFeature.PlayingMusicTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   @Serializable
   public static final class LyricLine {
      public final long atMs;
      public final String text;

      public LyricLine(long atMs2, String text2) {
         this.atMs = atMs2;
         this.text = text2;
      }

      public LyricLine(long longVal, String str, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            longVal = 0L;
         }

         if ((idx & 2) != 0) {
            str = "";
         }

         this(longVal, str);
      }

      public final long getAtMs() {
         return this.atMs;
      }

      public final String getText() {
         return this.text;
      }

      @Override
      public String toString() {
         String text2 = this.text;
         long atMs2 = this.atMs;
         return "LyricLine(at_ms=" + atMs2 + ", text=" + text2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Long.hashCode(this.atMs);
         return idx * 31 + this.text.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof MusicHudFeature.LyricLine)) {
            return false;
         } else {
            MusicHudFeature.LyricLine lyricLine = (MusicHudFeature.LyricLine)other;
            return !(this.atMs != lyricLine.atMs) && (Objects.equals(this.text, lyricLine.text));
         }
      }

      @JvmStatic
      public static final void writeSelf(MusicHudFeature.LyricLine lyricLine, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (lyricLine.atMs != 0L)) {
            compositeEncoder.encodeLongElement(serialDescriptor, 0, lyricLine.atMs);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(lyricLine.text, ""))) {
            compositeEncoder.encodeStringElement(serialDescriptor, 1, lyricLine.text);
         }
      }

      public LyricLine(int idx, long longVal, String str, SerializationConstructorMarker serializationMarker) {
         if ((0 & idx) != 0) {
            PluginExceptionsKt.throwMissingFieldException(idx, 0, MusicHudFeature.LyricLine.Serializer.INSTANCE.getDescriptor());
         }

         super();
         if ((idx & 1) == 0) {
            this.atMs = 0L;
         } else {
            this.atMs = longVal;
         }

         if ((idx & 2) == 0) {
            this.text = "";
         } else {
            this.text = str;
         }
      }

      public LyricLine() {
         this(0L, null, 3, null);
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final MusicHudFeature.LyricLine.Serializer INSTANCE = new MusicHudFeature.LyricLine.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, MusicHudFeature.LyricLine lyricLine) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            MusicHudFeature.LyricLine.writeSelf(lyricLine, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final MusicHudFeature.LyricLine deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            long val = 0L;
            String str = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            if (compositeDecoder.decodeSequentially()) {
               val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
               idx |= 1;
               str = compositeDecoder.decodeStringElement(serialDescriptor, 1);
               idx |= 2;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        val = compositeDecoder.decodeLongElement(serialDescriptor, 0);
                        idx |= 1;
                        break;
                     case 1:
                        str = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                        idx |= 2;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new MusicHudFeature.LyricLine(idx, val, str, null);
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
            this.serializeTyped(encoder, (MusicHudFeature.LyricLine)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.visuals.features.MusicIntegration.LyricLine", INSTANCE, 2
            );
            pluginGeneratedSerialDescriptor.addElement("at_ms", true);
            pluginGeneratedSerialDescriptor.addElement("text", true);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

   }

   public final static class MusicHudComposables {
      public static final MusicHudFeature.MusicHudComposables INSTANCE = new MusicHudFeature.MusicHudComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(1067817609, false, ((kotlin.jvm.functions.Function2) (composer, number) -> MusicHudFeature.MusicHudComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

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
