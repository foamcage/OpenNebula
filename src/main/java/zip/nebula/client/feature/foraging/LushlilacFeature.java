package zip.nebula.client.feature.foraging;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.hunting.HuntingAntiStuck;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.RemoteRouteFetcher;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.ForagingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
public final class LushlilacFeature extends SkyblockMacroBase implements FeatureBase {
   public static final LushlilacFeature INSTANCE = new LushlilacFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting context = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle " + INSTANCE.getMacroName(), null, ((kotlin.jvm.functions.Function1) boolVal -> LushlilacFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.7, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null
   );
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List items = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Lushlilac Stats", null, ((kotlin.jvm.functions.Function0) LushlilacFeature::isReady), null, LushlilacFeature.LushlilacHudComposables.INSTANCE.getFunction(), 10, null
      )
   );
   public static final MacroTravelSettings macroTravel = new MacroTravelSettings(INSTANCE);
   public static final MacroStatsTracker.NamedEntry lushlilacs = INSTANCE.getSessionStats().getText("Lushlilacs");
   public static final MacroStatsTracker.NamedEntry whispers = INSTANCE.getSessionStats().getText("Whispers");
   public static final AreaRequirement contextPrimary = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.GALATEA);
   public static final IslandRoute defaultValue = new IslandRoute(
      "Default",
      SkyBlockProfileTracker.Stage.GALATEA,
      CollectionsKt.listOf(new WaitForPositionWaypoint(new BlockPos(-548, 108, -23), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS)))
   );
   public static String label;
   public static Set itemSet = SetsKt.emptySet();
   public static final Cache cache = Caffeine.newBuilder().expireAfterWrite(60L, TimeUnit.SECONDS).build();
   public static BlockPos blockPos;
   public static boolean enabled;
   public static final HashSet seenSet = new HashSet();
   public static int tickCounter;
   public static int tickCounterPrimary;
   public static final InputController.CpsClicker consumerCallback = new InputController.CpsClicker(5, 10);
   public static final CooldownTimer contextSecondary = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
   public static RotationHandle contextFallback;

   private static final BlockPos transformBlockPos(BlockPos pos, HashSet set) {
      BlockPos pos2 = ForagingAxeManager.invokeWithDefaults(ForagingAxeManager.INSTANCE, pos, 3.75, set, SetsKt.emptySet(), null, 16, null);
      if (pos2 != null) {
         BlockPos pos3 = pos2;
         set.add(pos3);
         pos2 = pos3;
      } else {
         pos2 = null;
      }

      return pos2;
   }

   public static final void processBlockPos(BlockPos pos, String str) {
      tickCounterPrimary++;
      if (tickCounterPrimary >= 5) {
         NebulaChatLogger.logText(INSTANCE.getMacroName(), "Swapping lobby: no path to " + tickCounterPrimary + " bushes in a row");
         SkyblockMacroBase.swapLobbyWithDefaults(INSTANCE, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
      } else {
         if (Objects.equals(blockPos, pos)) {
            INSTANCE.applyBlockPos(pos, "no path to it: " + str);
         }
      }
   }

   public final MacroStatsTracker.NamedEntry getLushlilacs() {
      return lushlilacs;
   }

   @Override
   public void resetTransientState() {
      HuntingAntiStuck.INSTANCE.resetState();
      this.clearRuntimeState();
      cache.invalidateAll();
      tickCounterPrimary = 0;
      HotbarSlotStack.INSTANCE.applyText(this.getMacroName());
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      HuntingAntiStuck.INSTANCE.canHandleLabel(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()), this);
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return contextPrimary;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf925d0} ({@code Java_zip_nebula_client_IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII}
    * @jniSymbol {@code lIIIIIlllIIlIIlIlIlIlllIIllllIlIIlIIlIIIIlIIIIlIIlIIllllIlIIlIlI}
    */
   @Override
   public native boolean onWarp();


   public static final Unit onLabel(String str) {
      INSTANCE.executeNativeLabel(str);
      if (label == null) {
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      }

      return Unit.INSTANCE;
   }

   private static final Unit onBlockPos(BlockPos pos, String str) {
      NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> LushlilacFeature.processBlockPos(pos, str)));
      return Unit.INSTANCE;
   }


   public static final Unit onEnabled(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf925d0} ({@code Java_zip_nebula_client_IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   @Override
   public void clearRuntimeState() {
      blockPos = null;
      enabled = false;
      seenSet.clear();
      tickCounter = 0;
      consumerCallback.reset();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      if (contextFallback != null) {
         contextFallback.processTarget();
      }

      contextFallback = null;
   }

   private boolean canHandleBlockPos(BlockPos pos) {
      return MinecraftAccessor.getLevel().isLoaded(pos) && WorldUtils.getBlockStateOrCached(pos).is(Blocks.FLOWERING_AZALEA);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf925d0} ({@code Java_zip_nebula_client_IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII}
    * @jniSymbol {@code lIllIIIIIIllIlIlllllIIllllIlIIlIlIlIIIIIIIIIIlIIIllIIIlIIIlIIlII}
    */
   private final native void executeNativeLabel(String str);

   public static final boolean matchesRemotePlayer(RemotePlayer remotePlayer) {
      return MobHeadTextureUtil.matchesPlayerPrimary(remotePlayer);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf925d0} ({@code Java_zip_nebula_client_IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII}
    * @jniSymbol {@code lIIlIIIIIIllIlIlIllIllIlIIlllIllllIlllIIIlIIllIIIIIIlIlIIlllllIl}
    */
   @Override
   public native boolean onDisconnect();

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf925d0} ({@code Java_zip_nebula_client_IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII}
    * @jniSymbol {@code llIIIIIlIlIllllIIIIIIIllIIIlllllIIlIlIIIlIIlIIIlIIllIIIlIIIlIlIl}
    */
   @Override
   public native void onReturned();

   @Override
   public KeybindSetting getToggleKeybind() {
      return context;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf925d0} ({@code Java_zip_nebula_client_IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   private void applyBlockPos(BlockPos pos, String str) {
      NebulaChatLogger.logText(this.getMacroName(), "Skipping the bush at " + pos + ": " + str);
      cache.put(pos, Unit.INSTANCE);
      this.clearRuntimeState();
   }

   private boolean canHandleBlockPos(BlockPos pos, BlockPos pos2) {
      return RaycastUtil.raycastEntityDefault(
            RaycastUtil.INSTANCE,
            WorldUtils.topCenterOf(pos).add(0.0, (double)MinecraftAccessor.getPlayer().getEyeHeight(), 0.0),
            WorldUtils.centerOf(pos2),
            null,
            4,
            null
         )
         == null;
   }

   @Override
   public NamedSettingOption getTargetLocation() {
      return this.getDefaultValue();
   }

   public static final boolean isReady() {
      return INSTANCE.getShowHud();
   }


   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (SkyBlockMenuHelper.INSTANCE.getTextAlt() != null) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      } else if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA && !this.isPaused()) {
         if (label == null) {
            RemoteRouteFetcher.INSTANCE
               .fetchRouteAsync(6273878553424477049L, ((kotlin.jvm.functions.Function1) str -> LushlilacFeature.onLabel((java.lang.String) str)));
         } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = player;
               if (!HuntingAntiStuck.INSTANCE.isReady()) {
                  if (player2.onGround() && player2.getY() < 106.0) {
                     NebulaChatLogger.logText(this.getMacroName(), "Swapping lobby: fell off the island");
                     SkyblockMacroBase.swapLobbyWithDefaults(this, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
                  } else if (blockPos == null) {
                     this.updateStatePrimary();
                  } else {
                     BlockPos pos = blockPos;
                     if (!this.canHandleBlockPos(pos)) {
                        if (tickCounter > 0) {
                           lushlilacs.applyDistance(1.0);
                        } else {
                           NebulaChatLogger.logText(this.getMacroName(), "Bush at " + pos + " was picked by someone else");
                        }

                        cache.put(pos, Unit.INSTANCE);
                        this.clearRuntimeState();
                     } else if (tickCounter >= 5) {
                        this.applyBlockPos(pos, "it didn't take 5 clicks");
                     } else if (!seenSet.contains(player2.blockPosition().below())
                        && ForagingAxeManager.invokeWithDefaults(ForagingAxeManager.INSTANCE, pos, player2.getEyePosition(), 4.0, null, 8, null) != null) {
                        this.applyBlockPos(pos);
                     } else {
                        if (contextFallback != null) {
                           contextFallback.processTarget();
                        }

                        contextFallback = null;
                        consumerCallback.reset();
                        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                           contextSecondary.reset();
                        } else if (!enabled) {
                           this.executeNativeBlockPos(pos);
                        } else {
                           if (CooldownTimer.hasElapsedWithDefaults(contextSecondary, false, 1, null)) {
                              this.applyBlockPos(pos, "it can't be seen from where the walk ended");
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf925d0} ({@code Java_zip_nebula_client_IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII}
    * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
   @Override
   public native void onSchedulerBreakStart();

   public final String getLabel() {
      return blockPos == null ? "Waiting for bushes to regrow" : (PathfindingEngine.INSTANCE.hasPathfindingEngine() ? "Walking to a bush" : "Picking a bush");
   }

   private static final void updateState() {
      tickCounterPrimary = 0;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }







   public IslandRoute getDefaultValue() {
      return defaultValue;
   }





   @Override
   public List getFeatureSettings() {
      return items;
   }

   private boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf925d0} ({@code Java_zip_nebula_client_IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII}
    * @jniSymbol {@code IllIllIIIIlIlIlIlllIIIlIIIllIIIlIIIIIlIIIlIlIllIIllIlIIIIlIIIlll}
    */
   private final native void executeNativeBlockPos(BlockPos pos);

   public LushlilacFeature() {
      super("Lushlilac", ForagingModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(LushlilacFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(LushlilacFeature.class, "showHud", "getShowHud()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf925d0}
    * JNI Export: {@code Java_zip_nebula_client_IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII}
    */
   private static native void $obliqa();

   @Override
   public MacroTravelSettings getTravelConfig() {
      return macroTravel;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf925d0} ({@code Java_zip_nebula_client_IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIlllIllIllIIllllIlIlllIIllIIlIllIIIllIIIIIIllIllllllIlllIlIIIII}
    * @jniSymbol {@code lIlllIlIIlIIllIlIlIllIIIIlIlIllllIllIIlIllIllllllIlIlIllllIlllIl}
    */
   @Override
   public native boolean onDeath();

   private boolean canHandleVec(Vec3 vec) {
      Iterable iterable = RangesKt.until(0, 8);
      Collection list = new ArrayList();
      Iterator it = iterable.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         double value = (double)idx * Math.PI / (double)4;
         Vec3 vec2 = PathGeometryHelper.INSTANCE.findGroundBelow(vec.add(Math.cos(value) * 4.0, 1.0, Math.sin(value) * 4.0), 3);
         if (vec2 != null) {
            Vec3 vec3 = vec2;
            list.add(vec3);
         }
      }

      List list2 = (List)list;
      return !list2.isEmpty() && PathfindingEngine.resolveWalkPath(PathfindingEngine.INSTANCE, vec, list2, 0.0F, 4000, false, false, 52, null).isEnabled();
   }

   private Number getRotationDurationMultiplier() {
      return (Number)rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final MacroStatsTracker.NamedEntry getWhispers() {
      return whispers;
   }

   private void applyBlockPos(BlockPos pos) {
      if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      if (CooldownTimer.hasElapsedWithDefaults(contextSecondary, false, 1, null)) {
         seenSet.add(MinecraftAccessor.getPlayer().blockPosition().below());
         if (seenSet.size() >= 3) {
            this.applyBlockPos(pos, "the crosshair couldn't get on it from " + seenSet.size() + " spots");
         } else {
            NebulaChatLogger.logText(this.getMacroName(), "The crosshair couldn't get on the bush at " + pos + ", moving");
            enabled = false;
         }
      } else {
         contextFallback = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(pos, 4.0, true),
            new AimSettings(this.getRotationDurationMultiplier().doubleValue()),
            false,
            4,
            null
         );
         HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
         BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
         if ((blockHitResult != null ? blockHitResult.getType() : null) == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos) && HotbarSlotStack.INSTANCE.isState()) {
            if (consumerCallback.tickLeftClick()) {
               int idx = tickCounter++;
               contextSecondary.reset();
            }
         } else {
            consumerCallback.chargeAccumulator();
         }
      }
   }


   private void updateStatePrimary() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      Sequence sequence = MobHeadTextureUtil.getSequence();
      List list = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(sequence, LushlilacFeature.ConsumerCallback.INSTANCE), ((kotlin.jvm.functions.Function1) remotePlayer -> LushlilacFeature.matchesRemotePlayer((RemotePlayer) remotePlayer))));
      Iterable iterable = itemSet;
      int idx = 0;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         boolean flag;
         label83: {
            BlockPos pos = (BlockPos)item;
            if (INSTANCE.canHandleBlockPos(pos) && cache.getIfPresent(pos) == null) {
               Iterable iterable2 = list;
               if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                  flag = true;
               } else {
                  label94: {
                     for (Object item2 : iterable2) {
                        RemotePlayer remotePlayer2 = (RemotePlayer)item2;
                        if (remotePlayer2.distanceToSqr(Vec3.atCenterOf(pos)) < 9.0) {
                           flag = false;
                           break label94;
                        }
                     }

                     flag = true;
                  }
               }

               if (flag) {
                  flag = true;
                  break label83;
               }
            }

            flag = false;
         }

         if (flag) {
            list2.add(item);
         }
      }

      iterable = (List)list2;
      idx = 0;
      Iterator it = iterable.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item3 = it.next();
         if (!it.hasNext()) {
            obj = (SkyBlockMenuHelper)item3;
         } else {
            BlockPos pos2 = (BlockPos)item3;
            double value = player.position().distanceTo(Vec3.atCenterOf(pos2)) + Math.abs((double)pos2.getY() - player.getY()) * 1.5;

            do {
               Object item4 = it.next();
               BlockPos pos3 = (BlockPos)item4;
               double value2 = player.position().distanceTo(Vec3.atCenterOf(pos3)) + Math.abs((double)pos3.getY() - player.getY()) * 1.5;
               if (Double.compare(value, value2) > 0) {
                  item3 = item4;
                  value = value2;
               }
            } while (it.hasNext());

            obj = (SkyBlockMenuHelper)item3;
         }
      }

      obj = (BlockPos)obj;
      if ((BlockPos)obj != null) {
         BlockPos pos4 = (BlockPos)obj;
         obj = SkyBlockMenuHelper.INSTANCE;
         String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
         Integer intVal = ((SkyBlockMenuHelper)(obj)).resolveCount(strs);
         if (intVal != null) {
            idx = intVal.intValue();
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, INSTANCE.getMacroName(), null, 4, null);
         }

         NebulaChatLogger.logText(this.getMacroName(), "Picking the bush at " + pos4);
         blockPos = pos4;
         contextSecondary.reset();
      }
   }

   public static final class ConsumerCallback implements Function1 {
      public static final LushlilacFeature.ConsumerCallback INSTANCE = new LushlilacFeature.ConsumerCallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof RemotePlayer;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   @Serializable
   public static final class LazyValueArrayHolder {
      public static final LushlilacFeature.LazyValueArrayHolder.Companion COMPANION = new LushlilacFeature.LazyValueArrayHolder.Companion(null);
      public final List bushes;
      @JvmField
      public static final Lazy[] lazyValueArray;

      public final List getBushes() {
         return this.bushes;
      }

      @JvmStatic
      public static final void writeSelf(LushlilacFeature.LazyValueArrayHolder lazyValueArrayHolder, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = lazyValueArray;
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), lazyValueArrayHolder.bushes);
      }

      public LazyValueArrayHolder(int idx, List bushes2, SerializationConstructorMarker serializationMarker) {
         if (1 != (1 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 1, LushlilacFeature.LazyValueArrayHolder.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.bushes = bushes2;
      }

      public static final KSerializer encodePayload() {
         return new ArrayListSerializer(new ArrayListSerializer(IntSerializer.INSTANCE));
      }

      public static final Lazy[] getLazyValueArray() {
         return lazyValueArray;
      }

      static {
         Lazy[] lazys = new Lazy[]{LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) LushlilacFeature.LazyValueArrayHolder::encodePayload))};
         lazyValueArray = lazys;
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final LushlilacFeature.LazyValueArrayHolder.Serializer INSTANCE = new LushlilacFeature.LazyValueArrayHolder.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, LushlilacFeature.LazyValueArrayHolder lazyValueArrayHolder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            LushlilacFeature.LazyValueArrayHolder.writeSelf(lazyValueArrayHolder, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final LushlilacFeature.LazyValueArrayHolder deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            byte sizeDp = 0;
            List list = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] lazyValueArray2 = LushlilacFeature.LazyValueArrayHolder.getLazyValueArray();
            if (compositeDecoder.decodeSequentially()) {
               list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)lazyValueArray2[0].getValue(), list);
               sizeDp |= 1;
            } else {
               while (flag) {
                  int idx = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (idx) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)lazyValueArray2[0].getValue(), list);
                        sizeDp |= 1;
                        break;
                     default:
                        throw new UnknownFieldException(idx);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new LushlilacFeature.LazyValueArrayHolder(sizeDp, list, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] lazyValueArray2 = LushlilacFeature.LazyValueArrayHolder.getLazyValueArray();
            return new KSerializer[]{(KSerializer)lazyValueArray2[0].getValue()};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (LushlilacFeature.LazyValueArrayHolder)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.foraging.macro.LushlilacMacro.Table", INSTANCE, 1
            );
            pluginGeneratedSerialDescriptor.addElement("bushes", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer getKSerializer() {
            return LushlilacFeature.LazyValueArrayHolder.Serializer.INSTANCE;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }

   public final static class LushlilacHudComposables {
      public static final LushlilacFeature.LushlilacHudComposables INSTANCE = new LushlilacFeature.LushlilacHudComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(-1049197627, false, ((kotlin.jvm.functions.Function2) (composer, number) -> LushlilacFeature.LushlilacHudComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getFunction() {
         return function;
      }

      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            LushlilacFeature.LushlilacHudComposables.LushlilacMacroHudView.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final static class LushlilacMacroHudView {
         public static final long TINT_COLOR = ColorKt.Color(4291263963L);

         @Composable
         @ComposableTarget(
            applier = "androidx.compose.ui.UiComposable"
         )
         public static final void renderSection(Composer composer2, int idx) {
            composer2 = composer2.startRestartGroup(-1428586199);
            if (composer2.shouldExecute(idx != 0, idx & 1)) {
               HudLayoutRegistry.INSTANCE.getTimestamp();
               String str = "Lushlilac Macro";
               String text = "flowering_azalea.png";
               Object obj = null;
               String label2 = LushlilacFeature.INSTANCE.getLabel();
               long val = TINT_COLOR;
               Object cachedValue = composer2.rememberedValue();
               Object item;
               if (cachedValue == Composer.Companion.getEmpty()) {
                  long val2 = val;
                  String text2 = label2;
                  Object item2 = null;
                  String text3 = "flowering_azalea.png";
                  String text4 = "Lushlilac Macro";
                  Function0 action = LushlilacFeature.LushlilacHudComposables.LushlilacMacroHudView::getRatio;
                  str = text4;
                  text = text3;
                  obj = item2;
                  label2 = text2;
                  val = val2;
                  composer2.updateRememberedValue(action);
                  item = action;
               } else {
                  item = cachedValue;
               }

               MacroHudComponents.renderSection(
                  str,
                  text,
                  (Painter)obj,
                  label2,
                  val,
                  (Function0)item,
                  null,
                  0.0F,
                  true,
                  false,
                  LushlilacFeature.LushlilacHudComposables.LushlilacMacroHudView.LushlilacStatsSection.INSTANCE.getFunction(),
                  composer2,
                  100884534,
                  6,
                  708
               );
            } else {
               composer2.skipToGroupEnd();
            }

            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> LushlilacFeature.LushlilacHudComposables.LushlilacMacroHudView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }
         }

         public static final float getRatio() {
            return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Foraging);
         }

         public static final Unit composeContent(int idx, Composer composer, int changed) {
            renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
            return Unit.INSTANCE;
         }

         public final static class LushlilacStatsSection {
            public static final LushlilacFeature.LushlilacHudComposables.LushlilacMacroHudView.LushlilacStatsSection INSTANCE = new LushlilacFeature.LushlilacHudComposables.LushlilacMacroHudView.LushlilacStatsSection();
            public static Function3 function = ComposableLambdaKt.composableLambdaInstance(960169800, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> LushlilacFeature.LushlilacHudComposables.LushlilacMacroHudView.LushlilacStatsSection.composeContent((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

            public final Function3 getFunction() {
               return function;
            }

            @Composable
            @ComposableTarget(
               applier = "androidx.compose.ui.UiComposable"
            )
            public static final Unit composeContent(ColumnScope columnScope, Composer composer, int idx) {
               if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                  String str = "%,.0f";
                  Object[] objs = new Object[]{LushlilacFeature.INSTANCE.getLushlilacs().getDistancePrimary()};
                  MacroHudComponents.renderSection("Lushlilacs / HR", String.format(str, objs), 0L, composer, 6, 4);
                  HudStat[] hudStats = new HudStat[4];
                  String text = "%,d";
                  Object[] objs2 = new Object[]{(int)LushlilacFeature.INSTANCE.getLushlilacs().getDistance()};
                  hudStats[0] = new HudStat("Lushlilacs", String.format(text, objs2));
                  hudStats[1] = MacroHudComponents.resolveHR("Whispers", LushlilacFeature.INSTANCE.getWhispers());
                  hudStats[2] = MacroHudComponents.rememberUiValuePrimary(LushlilacFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
                  hudStats[3] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Foraging);
                  List list = CollectionsKt.listOf(hudStats);
                  HudStat[] hudStats2 = new HudStat[]{
                     MacroHudComponents.createSessionTime(LushlilacFeature.INSTANCE.getSessionStats()),
                     MacroHudComponents.createText("Whispers", LushlilacFeature.INSTANCE.getWhispers()),
                     MacroHudComponents.resolveTarget(),
                     MacroHudComponents.getState(SkillXpTracker.CombatOption.Foraging)
                  };
                  MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats2), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
               } else {
                  composer.skipToGroupEnd();
               }

               return Unit.INSTANCE;
            }
         }
      }
   }
}
