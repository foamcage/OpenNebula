package zip.nebula.client.feature.miningqol;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import zip.nebula.client.config.ConfigManager;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.qol.misc.AutoJoinFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class LobbySwapperFeature extends MacroBase implements FeatureBase {
   public static final LobbySwapperFeature INSTANCE = new LobbySwapperFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final boolean ACTIVE = false;
   public static final SettingCategory lobbySwapperCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiningQolModule.INSTANCE.getConfigManager(), "Lobby Swapper", null, 2, null);
   public static final boolean CURRENT_ACTIVE = false;
   public static final KeybindSetting lobbySwapperKeybindSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputConstants.UNKNOWN, "Lobby Swapper Keybind", null, ((kotlin.jvm.functions.Function1) boolVal -> LobbySwapperFeature.handleLobbySwapper(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final SliderSetting dayThresholdSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      5,
      "Max Lobby Day",
      "If the current Nucleus lobby's day counter is greater than this, swap to a fresher lobby.",
      0,
      20,
      0,
      null,
      null,
      null,
      448,
      null
   );
   public static final SliderSetting extraDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.0, "Additional Delay (s)", "Extra wait between warp steps (zero is preferred)", 0.0, 5.0, 1, null, null, null, 448, null
   );

   public static final void handleLobbySwapperFeature(LobbySwapperFeature lobbySwapperFeature) {
      lobbySwapperFeature.sendCommandLobbySwapper();
   }

   public static final Unit handleActionCallback(Function0 action) {
      INSTANCE.handleActionCallbackNow(action);
      return Unit.INSTANCE;
   }

   public static final boolean isStage(SkyBlockProfileTracker.Stage stage) {
      return SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.isAltActive() && SkyBlockProfileTracker.INSTANCE.getEntry() == stage && SkyBlockProfileTracker.INSTANCE.isFallbackActive();
   }

   private void handleActionCallbackNow(Function0 action) {
      long val = this.resolveLobbySwapperNow();
      if (KotlinStdlib.durationCompare(val, KotlinStdlib.durationZero()) <= 0) {
         action.invoke();
      } else {
         int idx = RangesKt.coerceAtLeast((int)(KotlinStdlib.durationInWholeMillis(val) / (long)50), 1);
         TickScheduler.COMPANION.getPreTickScheduler().scheduleDelayed(idx, ((kotlin.jvm.functions.Function0) () -> LobbySwapperFeature.dispatchActionCallback(action)));
      }
   }

   public static void handleLobbySwapperFeature(
      LobbySwapperFeature lobbySwapperFeature, String str, SkyBlockProfileTracker.Stage stage, String str2, Function0 action, int idx, boolean flag, int index, Object obj
   ) {
      if ((index & 16) != 0) {
         idx = 1;
      }

      if ((index & 32) != 0) {
         flag = false;
      }

      lobbySwapperFeature.handleText(str, stage, str2, action, idx, flag);
   }

   @Override
   public boolean shouldAllowMovementKeys() {
      return ACTIVE;
   }

   public static final Unit dispatchStage(SkyBlockProfileTracker.Stage stage, Function0 action, String str, String str2) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == stage && SkyBlockProfileTracker.INSTANCE.isFallbackActive()) {
         action.invoke();
      } else {
         handleLobbySwapperFeature(INSTANCE, str, stage, str2, action, 0, true, 16, null);
      }

      return Unit.INSTANCE;
   }

   public static final Unit updateLobbySwapper() {
      NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to reach the main lobby!");
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      return Unit.INSTANCE;
   }


   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (NebulaRuntime.parseTextSecondary(receive.getMessage().getString()).contains("You haven't unlocked this fast travel destination!")) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "You haven't unlocked the Nucleus warp destination!");
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
      }
   }

   private void updateLobbySwapperNow() {
      Long val = this.resolveLobbySwapper();
      if (val == null) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "Could not read world day counter.");
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
      } else {
         long val2 = this.getDayThreshold().longValue();
         if (val <= val2) {
            NebulaChatLogger.processTextAlternate(this.getMacroName(), "Found lobby on day " + val + " (threshold " + val2 + ").");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
         } else {
            NebulaChatLogger.processText(this.getMacroName(), "Lobby on day " + val + " > " + val2 + ", retrying.");
            this.handleActionCallbackFast(((kotlin.jvm.functions.Function0) () -> { LobbySwapperFeature.handleLobbySwapperFeatureSafe((LobbySwapperFeature)(this)); return kotlin.Unit.INSTANCE; }));
         }
      }
   }

   public static final Unit handleActionCallbackSafe(Function0 action) {
      if (!AutoJoinFeature.INSTANCE.getSkyblockEnabled() && MinecraftAccessor.getInstance().gui.screen() == null) {
         NebulaChatLogger.valueWithDefaults("/play skyblock", false, 2, null);
      }

      CooldownTimer cooldownTimer = new CooldownTimer(DurationKt.toDuration(4, DurationUnit.SECONDS));
      TickSchedulerUtils.waitUntil(
         TickScheduler.COMPANION.getPreTickScheduler(),
         ((kotlin.jvm.functions.Function0) () -> LobbySwapperFeature.canCooldownTimer(cooldownTimer)),
         DurationKt.toDuration(25, DurationUnit.SECONDS),
         ((kotlin.jvm.functions.Function0) LobbySwapperFeature::updateLobbySwapperDirect),
         ((kotlin.jvm.functions.Function0) () -> LobbySwapperFeature.handleActionCallback(action))
      );
      return Unit.INSTANCE;
   }

   public static final Unit dispatchActionCallback(Function0 action) {
      action.invoke();
      return Unit.INSTANCE;
   }

   private Number getExtraDelay() {
      return (Number)extraDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc8da0} ({@code Java_zip_nebula_client_llIIlIIllllIlIlIllIIIIlIIllIIlllIllIIIIIIlllIIllIlIlIIIlIllIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIIlIIllllIlIlIllIIIIlIIllIIlllIllIIIIIIlllIIllIlIlIIIlIllIIlIl}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   private Number getDayThreshold() {
      return (Number)dayThresholdSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final Unit handleActionCallbackDirect(Function0 action) {
      INSTANCE.handleActionCallbackNow(action);
      return Unit.INSTANCE;
   }

   private void handleActionCallbackFast(Function0 action) {
      handleLobbySwapperFeature(this, "/is", SkyBlockProfileTracker.Stage.PRIVATE_ISLAND, "Failed to warp to private island!", action, 0, false, 48, null);
   }

   public static final void handleLobbySwapperFeatureNow(LobbySwapperFeature lobbySwapperFeature) {
      lobbySwapperFeature.updateLobbySwapperNow();
   }

   @Override
   public boolean shouldReturnBack() {
      return CURRENT_ACTIVE;
   }

   private void handleText(String str, SkyBlockProfileTracker.Stage stage, String str2, Function0 action, int idx, boolean flag) {
      NebulaChatLogger.valueWithDefaults(str, false, 2, null);
      TickSchedulerUtils.waitUntil(
         TickScheduler.COMPANION.getPreTickScheduler(),
         ((kotlin.jvm.functions.Function0) () -> LobbySwapperFeature.isStage(stage)),
         DurationKt.toDuration(12, DurationUnit.SECONDS),
         ((kotlin.jvm.functions.Function0) () -> LobbySwapperFeature.handleTextAlt(idx, str, stage, str2, action, flag)),
         ((kotlin.jvm.functions.Function0) () -> LobbySwapperFeature.handleActionCallbackDirect(action))
      );
   }

   public static final boolean shouldLobbySwapper() {
      return SkyBlockProfileTracker.INSTANCE.isActive() && !SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.isAltActive();
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return lobbySwapperKeybindSetting;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc8da0} ({@code Java_zip_nebula_client_llIIlIIllllIlIlIllIIIIlIIllIIlllIllIIIIIIlllIIllIlIlIIIlIllIIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIIlIIllllIlIlIllIIIIlIIllIIlllIllIIIIIIlllIIllIlIlIIIlIllIIlIl}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   public static final boolean canCooldownTimer(CooldownTimer cooldownTimer) {
      if (!AutoJoinFeature.INSTANCE.getSkyblockEnabled()
         && !SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && cooldownTimer.hasElapsed(true)) {
         NebulaChatLogger.valueWithDefaults("/play skyblock", false, 2, null);
      }

      return SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.isAltActive() && SkyBlockProfileTracker.INSTANCE.isFallbackActive();
   }

   private void sendCommandLobbySwapper() {
      handleLobbySwapperFeature(
         this, "/warp nucleus", SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS, "Failed to warp to nucleus!", ((kotlin.jvm.functions.Function0) () -> { LobbySwapperFeature.handleLobbySwapperFeatureNow((LobbySwapperFeature)(this)); return kotlin.Unit.INSTANCE; }), 0, false, 48, null
      );
   }


   private Long resolveLobbySwapper() {
      ClientLevel level = MinecraftAccessor.getLevel();
      Long val;
      if (level != null) {
         long overworldClockTime = level.getOverworldClockTime();
         val = overworldClockTime / 24000L;
      } else {
         val = null;
      }

      return val;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return lobbySwapperCategory;
   }










   private void handleActionCallbackCached(Function0 action) {
      NebulaChatLogger.processTextPrimary(this.getMacroName(), "Warp timed out twice, rejoining SkyBlock...");
      NebulaChatLogger.valueWithDefaults("/lobby", false, 2, null);
      TickSchedulerUtils.waitUntil(
         TickScheduler.COMPANION.getPreTickScheduler(),
         ((kotlin.jvm.functions.Function0) LobbySwapperFeature::shouldLobbySwapper),
         DurationKt.toDuration(15, DurationUnit.SECONDS),
         ((kotlin.jvm.functions.Function0) LobbySwapperFeature::updateLobbySwapper),
         ((kotlin.jvm.functions.Function0) () -> LobbySwapperFeature.handleActionCallbackSafe(action))
      );
   }


   public LobbySwapperFeature() {
      super("Lobby Swapper", MiningQolModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(LobbySwapperFeature.class, "dayThreshold", "getDayThreshold()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(LobbySwapperFeature.class, "extraDelay", "getExtraDelay()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private void updateLobbySwapperSafe() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
         this.handleActionCallbackFast(((kotlin.jvm.functions.Function0) () -> { LobbySwapperFeature.handleLobbySwapperFeature((LobbySwapperFeature)(this)); return kotlin.Unit.INSTANCE; }));
      } else {
         this.sendCommandLobbySwapper();
      }
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfc8da0}
    * JNI Export: {@code Java_zip_nebula_client_llIIlIIllllIlIlIllIIIIlIIllIIlllIllIIIIIIlllIIllIlIlIIIlIllIIlIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/llIIlIIllllIlIlIllIIIIlIIllIIlllIllIIIIIIlllIIllIlIlIIIlIllIIlIl}
    */
   private static native void $obliqa();

   public static final Unit handleTextAlt(int idx, String str, SkyBlockProfileTracker.Stage stage, String str2, Function0 action, boolean flag) {
      if (idx < 2) {
         NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Warp timed out, retrying...");
         INSTANCE.handleText(str, stage, str2, action, idx + 1, flag);
      } else if (!flag) {
         INSTANCE.handleActionCallbackCached(((kotlin.jvm.functions.Function0) () -> LobbySwapperFeature.dispatchStage(stage, action, str, str2)));
      } else {
         NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), str2);
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      }

      return Unit.INSTANCE;
   }

   public static final Unit handleLobbySwapper(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   private long resolveLobbySwapperNow() {
      return DurationKt.toDuration(this.getExtraDelay().doubleValue(), DurationUnit.SECONDS);
   }

   public static final Unit updateLobbySwapperDirect() {
      NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to rejoin SkyBlock!");
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      return Unit.INSTANCE;
   }

   public static final void handleLobbySwapperFeatureSafe(LobbySwapperFeature lobbySwapperFeature) {
      lobbySwapperFeature.updateLobbySwapperSafe();
   }




}
