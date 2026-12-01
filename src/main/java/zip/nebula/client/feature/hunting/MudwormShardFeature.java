package zip.nebula.client.feature.hunting;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import java.util.Arrays;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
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
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
public final class MudwormShardFeature extends SkyblockMacroBase implements FeatureBase {
   public static final MudwormShardFeature INSTANCE = new MudwormShardFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting component = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle " + INSTANCE.getMacroName(), null, ((kotlin.jvm.functions.Function1) boolVal -> MudwormShardFeature.handleMudwormShard(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final DropdownSetting shardTypeDelegate;
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Mudworm Stats", null, ((kotlin.jvm.functions.Function0) MudwormShardFeature::shouldMudwormShard), null, MudwormShardFeature.MudwormHudSingletons.INSTANCE.getComposableContent(), 10, null
      )
   );
   public static final DropdownSetting noMudwormsActionDelegate;
   public static final MacroTravelSettings travelController = new MacroTravelSettings(INSTANCE, INSTANCE.getSettingCategory());
   public static final ToggleSetting swapLobbyOnOutOfManaSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Swap Lobby When Out of Mana", null, null, null, 28, null
   );
   public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.5, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null
   );
   public static final MacroStatsTracker.NamedEntry shardsStat = INSTANCE.getSessionStats().getText("Shards");
   public static BlockPos targetPos;
   public static RotationHandle rotationHandle;
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(8, DurationUnit.SECONDS));
   public static final InputController.CpsClicker livingEntityFilter = new InputController.CpsClicker(5, 7);
   public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
   public static final Cache activeLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.MINUTES).build();
   public static final List ACTIVE_ITEMS;
   public static final List CURRENT_ITEMS;
   public static int selectedIndex = -1;
   public static int counter;

   public static final Unit handleBlockPos(BlockPos pos, String str) {
      if (HuntingAntiStuck.INSTANCE.isNotEnough(str, INSTANCE)) {
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.logText(INSTANCE.getMacroName(), "Failed to path to target: " + pos + " (" + str + ")");
         lookupCache.put(pos, Unit.INSTANCE);
         targetPos = null;
         HuntingAntiStuck.INSTANCE.updateState();
         return Unit.INSTANCE;
      }
   }

   private boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean canEntity(Entity entity) {
      return entity instanceof LivingEntity && !Objects.equals(entity, MinecraftAccessor.getPlayer());
   }

   private boolean getSwapLobbyOnOutOfMana() {
      return (Boolean)swapLobbyOnOutOfManaSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (SkyBlockMenuHelper.INSTANCE.getTextAlt() != null) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
      } else if (SkyBlockProfileTracker.INSTANCE.getEntry() == this.resolveLivingEntityFilter()) {
         if (!HuntingAntiStuck.INSTANCE.isReady()) {
            WorldCachingHudFeature.ChunkBounds chunkBounds = (WorldCachingHudFeature.ChunkBounds)WorldCachingHudFeature.INSTANCE.getENTRIES_BY_KEY().get(this.resolveLivingEntityFilter());
            Iterable iterable = MudwormEspFeature.INSTANCE.collectTrackedSet(SetsKt.plus(lookupCache.asMap().keySet(), activeLookupCache.asMap().keySet()));
            Collection list = new ArrayList();

            for (Object item : iterable) {
               BlockPos pos = (BlockPos)item;
               if ((INSTANCE.resolveLivingEntityFilter() != SkyBlockProfileTracker.Stage.GALATEA || pos.getY() >= 79) && (!(chunkBounds != null) || (chunkBounds.canBlockPos(pos)))) {
                  list.add(item);
               }
            }

            iterable = (List)list;
            list = new ArrayList();

            for (Object item2 : iterable) {
               BlockPos pos2 = (BlockPos)item2;
               AABB bounds = new AABB(pos2.above()).inflate(0.3, 1.0, 0.3);
               Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
               Sequence sequence2 = SequencesKt.filter(sequence, MudwormShardFeature.LivingEntityFilter.INSTANCE);
               Iterator it = sequence2.iterator();

               boolean matched;
               matched = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  LivingEntity livingEntity = (LivingEntity)obj;
                  if (!(livingEntity instanceof ArmorStand)
                     && !Objects.equals(livingEntity, MinecraftAccessor.getPlayer())
                     && Objects.equals(MobHeadTextureUtil.resolveBlockPosForEntity(livingEntity), pos2)) {
                     matched = true;
                     break;
                  }
               }

               boolean matched2 = matched;
               if (matched2) {
                  activeLookupCache.put(pos2, Unit.INSTANCE);
               }

               if (!matched2) {
                  list.add(item2);
               }
            }

            Set set = CollectionsKt.toSet((List)list);
            if (set.isEmpty()) {
               this.updateMudwormShard();
               this.updateMudwormShardSafe();
            } else {
               selectedIndex = -1;
               counter = 0;
               if (targetPos == null || !CollectionsKt.contains(set, targetPos)) {
                  Iterable iterable2 = set;
                  Iterator it2 = iterable2.iterator();
                  Object item3;
                  if (!it2.hasNext()) {
                     item3 = null;
                  } else {
                     Object item4 = it2.next();
                     if (!it2.hasNext()) {
                        item3 = item4;
                     } else {
                        BlockPos pos3 = (BlockPos)item4;
                        double value = pos3.distToCenterSqr(MinecraftAccessor.getPlayer().position());

                        do {
                           Object item5 = it2.next();
                           BlockPos pos4 = (BlockPos)item5;
                           double value2 = pos4.distToCenterSqr(MinecraftAccessor.getPlayer().position());
                           if (Double.compare(value, value2) > 0) {
                              item4 = item5;
                              value = value2;
                           }
                        } while (it2.hasNext());

                        item3 = item4;
                     }
                  }

                  item3 = (BlockPos)item3;
                  if ((BlockPos)item3 == null) {
                     return;
                  }

                  targetPos = (BlockPos)item3;
                  timeoutTimer.setBaseDuration(
                     this.getTravelConfig().isState() ? DurationKt.toDuration(8, DurationUnit.SECONDS) : DurationKt.toDuration(30, DurationUnit.SECONDS)
                  );
                  timeoutTimer.reset();
                  NebulaChatLogger.logText(this.getMacroName(), "Selected new target: " + targetPos);
               }

               Rotation rotation = this.resolveRotation(targetPos);
               if (rotation == null) {
                  this.updateMudwormShard();
                  BlockPos pos5 = targetPos;
                  if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                     lookupCache.put(pos5, Unit.INSTANCE);
                     targetPos = null;
                     PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                     return;
                  }

                  SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos5);
                  MacroTravelSettings travelConfig2 = this.getTravelConfig();
                  Vec3 vec = WorldUtils.topCenterOf(pos5);
                  PathfindingEngine.FallbackAction fallbackAction = HuntingAntiStuck.INSTANCE.resolveContextForEnabled(this.getSwapLobbyOnOutOfMana());
                  Runnable task = () -> MudwormShardFeature.handleBlockPos(pos5);
                  PathfindingEngine.handlePathfindingEngineExtra(
                     PathfindingEngine.INSTANCE,
                     spatialTarget,
                     travelConfig2,
                     new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> MudwormShardFeature.handleBlockPos(pos5, (java.lang.String) str)), vec, fallbackAction),
                     null,
                     8,
                     null
                  );
               } else {
                  timeoutTimer.reset();
                  if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                     PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  }

                  HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                  BlockPos pos6 = hitResult instanceof BlockHitResult
                     ? (hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null).getBlockPos()
                     : null;
                  if (pos6 != null && Objects.equals(pos6, targetPos)) {
                     livingEntityFilter.tickLeftClick();
                     return;
                  }

                  BlockPos pos7 = targetPos;
                  rotationHandle = RotationController.invokeWithDefaults(
                     RotationController.INSTANCE,
                     new BlockAim(pos7, 4.0),
                     new AimSettings(this.getRotationDurationMultiplier().doubleValue(), ((Runnable) () -> MudwormShardFeature.recordBlockPos(pos7))),
                     false,
                     4,
                     null
                  );
               }
            }
         }
      }
   }

   private int getNoMudwormsAction() {
      return ((Number)noMudwormsActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   @Override
   public void resetTransientState() {
      HuntingAntiStuck.INSTANCE.resetState();
      MudwormEspFeature.INSTANCE.updateMudwormEsp();
      targetPos = null;
      this.updateMudwormShard();
      selectedIndex = -1;
      counter = 0;
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return AreaRequirement.COMPANION.ofIsland(this.resolveLivingEntityFilter());
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
      if (!HuntingAntiStuck.INSTANCE.canHandleLabel(str, this)) {
         MatchResult match = KotlinStringUtils.regexFind(this.resolvePattern(), str);
         if (match != null) {
            MatchResult match2 = match;
            Integer parsedInt = StringsKt.toIntOrNull((String)match2.getGroupValues().get(1));
            int idx = parsedInt != null ? parsedInt : 1;
            shardsStat.applyDistance((double)idx);
         }
      }
   }


   public static final Unit handleText(String str) {
      if (HuntingAntiStuck.INSTANCE.isNotEnough(str, INSTANCE)) {
         return Unit.INSTANCE;
      } else {
         selectedIndex = (selectedIndex + 1) % INSTANCE.collectItems().size();
         HuntingAntiStuck.INSTANCE.updateState();
         return Unit.INSTANCE;
      }
   }


   private Regex resolvePattern() {
      return new Regex("You caught (?:a|x(\\d+)) " + this.getMudworm() + " Shards?!");
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfaa6d0} ({@code Java_zip_nebula_client_IllIllIlIIlIlIIIlllIIIIIlIIIlIllIllIlIIIIIllllIIIIlIIlIIlllIIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIllIlIIlIlIIIlllIIIIIlIIIlIllIllIlIIIIIllllIIIIlIIlIIlllIIlII}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   private Rotation resolveRotation(BlockPos pos) {
      Rotation rotation = Rotation.Companion.applyWithDefaults(
         Rotation.COMPANION, pos, 4.0, null, false, false, false, false, false, false, false, null, 2044, null
      );
      if (rotation == null) {
         return null;
      } else {
         Rotation rotation2 = rotation;
         return RaycastUtil.INSTANCE.raycastEntityByRotation(MinecraftAccessor.getPlayer().getEyePosition(), rotation2, 4.0, ((java.util.function.Predicate) entity -> MudwormShardFeature.canEntity((Entity) entity)))
               != null
            ? null
            : rotation2;
      }
   }

   @Override
   public void clearRuntimeState() {
   }

   private void updateMudwormShard() {
      if (rotationHandle != null) {
         rotationHandle.processTarget();
      }

      rotationHandle = null;
   }

   private int getShardType() {
      return ((Number)shardTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   private SkyBlockProfileTracker.Stage resolveLivingEntityFilter() {
      return this.getShardType() == 0 ? SkyBlockProfileTracker.Stage.GALATEA : SkyBlockProfileTracker.Stage.TORRHUS_CANYON;
   }

   @Override
   public void onReturned() {
      this.resetTransientState();
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return component;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfaa6d0} ({@code Java_zip_nebula_client_IllIllIlIIlIlIIIlllIIIIIlIIIlIllIllIlIIIIIllllIIIIlIIlIIlllIIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIllIlIIlIlIIIlllIIIIIlIIIlIllIllIlIIIIIllllIIIIlIIlIIlllIIlII}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   @Override
   public NamedSettingOption getTargetLocation() {
      return this.getShardType() == 0
         ? new IslandRoute(
            "Default",
            SkyBlockProfileTracker.Stage.GALATEA,
            CollectionsKt.listOf(new WaitForPositionWaypoint(new BlockPos(-548, 108, -23), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS)))
         )
         : new IslandRoute(
            "Default",
            SkyBlockProfileTracker.Stage.TORRHUS_CANYON,
            CollectionsKt.listOf(new WaitForPositionWaypoint(new BlockPos(-720, 93, 141), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS)))
         );
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfaa6d0} ({@code Java_zip_nebula_client_IllIllIlIIlIlIIIlllIIIIIlIIIlIllIllIlIIIIIllllIIIIlIIlIIlllIIlII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIllIlIIlIlIIIlllIIIIIlIIIlIllIllIlIIIIIllllIIIIlIIlIIlllIIlII}
    * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
   @Override
   public native void onSchedulerBreakStart();

   public static final void handleBlockPos(BlockPos pos) {
      if (Objects.equals(targetPos, pos) && INSTANCE.resolveRotation(pos) == null) {
         NebulaChatLogger.logText(INSTANCE.getMacroName(), "Reached target but can't see it: " + pos);
         lookupCache.put(pos, Unit.INSTANCE);
         targetPos = null;
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   public MudwormShardFeature() {
      super("Mudworm Shard", HuntingModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(MudwormShardFeature.class, "shardType", "getShardType()I", 0),
         new PropertyReference1Impl(MudwormShardFeature.class, "showHud", "getShowHud()Z", 0),
         new PropertyReference1Impl(MudwormShardFeature.class, "noMudwormsAction", "getNoMudwormsAction()I", 0),
         new PropertyReference1Impl(MudwormShardFeature.class, "swapLobbyOnOutOfMana", "getSwapLobbyOnOutOfMana()Z", 0),
         new PropertyReference1Impl(MudwormShardFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Mudworm (Galatea)", "Dung Beetle (Torrhus Canyon)"};
      shardTypeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Shard Type", null, strs, null, null, 52, null);
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Swap Lobby", "Circle Around Again"};
      noMudwormsActionDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "No Mudworms Action", null, strs2, null, null, 52, null);
      BlockPos[] posArr = new BlockPos[]{new BlockPos(-579, 112, 37), new BlockPos(-696, 119, 71), new BlockPos(-703, 119, -11), new BlockPos(-667, 115, -50)};
      ACTIVE_ITEMS = CollectionsKt.listOf(posArr);
      BlockPos[] posArr2 = new BlockPos[]{new BlockPos(-664, 92, 208), new BlockPos(-539, 109, 255), new BlockPos(-638, 94, 238), new BlockPos(-705, 88, 256)};
      CURRENT_ITEMS = CollectionsKt.listOf(posArr2);
   }

   public final String getMudworm() {
      return this.getShardType() == 0 ? "Mudworm" : "Dung Beetle";
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfaa6d0}
    * JNI Export: {@code Java_zip_nebula_client_IllIllIlIIlIlIIIlllIIIIIlIIIlIllIllIlIIIIIllllIIIIlIIlIIlllIIlII__00024obliqa}
    * Original Class: {@code zip/nebula/client/IllIllIlIIlIlIIIlllIIIIIlIIIlIllIllIlIIIIIllllIIIIlIIlIIlllIIlII}
    */
   private static native void $obliqa();

   @Override
   public MacroTravelSettings getTravelConfig() {
      return travelController;
   }

   public static final void recordBlockPos(BlockPos pos) {
      if (Objects.equals(targetPos, pos)) {
         lookupCache.put(pos, Unit.INSTANCE);
         targetPos = null;
      }
   }

   public final MacroStatsTracker.NamedEntry getShardsStat() {
      return shardsStat;
   }

   private Number getRotationDurationMultiplier() {
      return (Number)rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final boolean shouldMudwormShard() {
      return INSTANCE.getShowHud();
   }

   public static final void updateMudwormShardNow() {
      counter++;
      if (counter >= 3 && INSTANCE.getNoMudwormsAction() == 0) {
         SkyblockMacroBase.swapLobbyWithDefaults(INSTANCE, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
      } else {
         selectedIndex = (selectedIndex + 1) % INSTANCE.collectItems().size();
      }
   }

   public final String getCollecting() {
      return targetPos != null ? "Collecting" : "Searching";
   }

   private void updateMudwormShardSafe() {
      if (selectedIndex == -1) {
         Vec3 vec = MinecraftAccessor.getPlayer().position();
         Iterable indices = CollectionsKt.getIndices(this.collectItems());
         Iterator it = indices.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item = it.next();
            if (!it.hasNext()) {
               obj = item;
            } else {
               int idx = ((Number)item).intValue();
               double value = ((BlockPos)INSTANCE.collectItems().get(idx)).distToCenterSqr(vec);

               do {
                  Object item2 = it.next();
                  int index = ((Number)item2).intValue();
                  double value2 = ((BlockPos)INSTANCE.collectItems().get(index)).distToCenterSqr(vec);
                  if (Double.compare(value, value2) > 0) {
                     item = item2;
                     value = value2;
                  }
               } while (it.hasNext());

               obj = item;
            }
         }

         selectedIndex = (Integer)obj != null ? (Integer)obj : 0;
         NebulaChatLogger.logText(this.getMacroName(), "Still looking for " + this.getMudworm());
      }

      BlockPos pos = (BlockPos)this.collectItems().get(selectedIndex);
      SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos);
      MacroTravelSettings travelConfig2 = this.getTravelConfig();
      PathfindingEngine.FallbackAction fallbackAction = HuntingAntiStuck.INSTANCE.resolveContextForEnabled(this.getSwapLobbyOnOutOfMana());
      Runnable task = MudwormShardFeature::updateMudwormShardNow;
      PathfindingEngine.handlePathfindingEngineExtra(
         PathfindingEngine.INSTANCE,
         spatialTarget,
         travelConfig2,
         new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> MudwormShardFeature.handleText((java.lang.String) str)), fallbackAction),
         null,
         8,
         null
      );
   }

   private List collectItems() {
      return this.getShardType() == 0 ? ACTIVE_ITEMS : CURRENT_ITEMS;
   }


   public static final Unit handleMudwormShard(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   public static final class LivingEntityFilter implements Function1 {
      public static final MudwormShardFeature.LivingEntityFilter INSTANCE = new MudwormShardFeature.LivingEntityFilter();

      public final Boolean canEntityFilter(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canEntityFilter(obj);
      }
   }

   public final static class MudwormHudSingletons {
      public static final MudwormShardFeature.MudwormHudSingletons INSTANCE = new MudwormShardFeature.MudwormHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-897984290, false, ((kotlin.jvm.functions.Function2) (composer, number) -> MudwormShardFeature.MudwormHudSingletons.renderMudwormHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderMudwormHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MudwormShardHudOverlay.renderMudwormShard(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }

    public static final class MudwormShardHudOverlay {
       public static final long LAST_TIMESTAMP = ColorKt.Color(4294935552L);

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderMudwormShard(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(2133332385);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             String str = MudwormShardFeature.INSTANCE.getMudworm() + " Shard Macro";
             String text = "string.png";
             Object obj = null;
             String collecting = MudwormShardFeature.INSTANCE.getCollecting();
             long val = LAST_TIMESTAMP;
             Object cachedValue = composer2.rememberedValue();
             Object item;
             if (cachedValue == Composer.Companion.getEmpty()) {
                long val2 = val;
                String text2 = collecting;
                Object item2 = null;
                String text3 = "string.png";
                String text4 = str;
                Function0 action = MudwormShardHudOverlay::resolveShardHud;
                str = text4;
                text = text3;
                obj = item2;
                collecting = text2;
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
                collecting,
                val,
                (Function0)item,
                null,
                0.0F,
                true,
                false,
                MudwormShardHudOverlay.MudwormShardRateRow.INSTANCE.getComposableContent(),
                composer2,
                100884528,
                6,
                708
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MudwormShardHudOverlay.renderMudwormShard(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       public static final float resolveShardHud() {
          return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Hunting);
       }

       public static final Unit renderMudwormShard(int idx, Composer composer, int changed) {
          renderMudwormShard(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public final static class MudwormShardRateRow {
          public static final MudwormShardHudOverlay.MudwormShardRateRow INSTANCE = new MudwormShardHudOverlay.MudwormShardRateRow();
          public static Function3 composableContent = ComposableLambdaKt.composableLambdaInstance(-1404600512, false, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> MudwormShardHudOverlay.MudwormShardRateRow.renderRateRow((androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

          public final Function3 getComposableContent() {
             return composableContent;
          }

          @Composable
          @ComposableTarget(
             applier = "androidx.compose.ui.UiComposable"
          )
          public static final Unit renderRateRow(ColumnScope columnScope, Composer composer, int idx) {
             if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
                String str = "%,.0f";
                Object[] objs = new Object[]{MudwormShardFeature.INSTANCE.getShardsStat().getDistancePrimary()};
                MacroHudComponents.renderSection("Shards / HR", String.format(str, objs), 0L, composer, 6, 4);
                HudStat[] hudStats = new HudStat[3];
                String text = "%,d";
                Object[] objs2 = new Object[]{(int)MudwormShardFeature.INSTANCE.getShardsStat().getDistance()};
                hudStats[0] = new HudStat("Shards", String.format(text, objs2));
                hudStats[1] = MacroHudComponents.rememberUiValuePrimary(MudwormShardFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
                hudStats[2] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Hunting);
                List list = CollectionsKt.listOf(hudStats);
                HudStat[] hudStats2 = new HudStat[]{
                   MacroHudComponents.createSessionTime(MudwormShardFeature.INSTANCE.getSessionStats()),
                   MacroHudComponents.resolveTarget(),
                   MacroHudComponents.getState(SkillXpTracker.CombatOption.Hunting)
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
