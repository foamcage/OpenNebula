package zip.nebula.client.feature.rift;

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
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MushroomBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.api.MacroTravelTask;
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
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.inventory.DropsPickerTask;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.rift.farming.AgaricusCapHudOverlay;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
public final class AgaricusCapMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final AgaricusCapMacroFeature INSTANCE = new AgaricusCapMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting toggleAgaricusCapSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Agaricus Cap", null, ((kotlin.jvm.functions.Function1) boolVal -> AgaricusCapMacroFeature.handleCapMacro(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final MacroStatsTracker.NamedEntry collectedStat = INSTANCE.getSessionStats().getText("Collected");
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Agaricus Cap Stats", null, ((kotlin.jvm.functions.Function0) AgaricusCapMacroFeature::shouldCapMacro), null, AgaricusCapMacroFeature.AgaricusHudSingletons.INSTANCE.getComposableContent(), 10, null
      )
   );
   public static final AreaRequirement dreadfarm = new AreaRequirement("Dreadfarm", ((kotlin.jvm.functions.Function0) () -> AgaricusCapMacroFeature.canAgaricusCapMacroFeature((AgaricusCapMacroFeature)(INSTANCE))));
   public static BlockPos targetPos;
   public static BlockPos activeTargetPos;
   public static AgaricusCapMacroFeature.MacroState macroState = AgaricusCapMacroFeature.MacroState.Start;
   public static final InputController.CpsClicker isInFarmAreaRef = new InputController.CpsClicker(2, 3);
   public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
   public static final Cache activeLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
   public static final Cache currentLookupCache = Caffeine.newBuilder().expireAfterWrite(5L, TimeUnit.SECONDS).build();
   public static final List ACTIVE_ITEMS;
   public static final BlockPos ANCHOR_POS = new BlockPos(-25, 66, -228);
   public static final BlockPos ACTIVE_ANCHOR_POS = new BlockPos(27, 81, -177);
   public static final Color AMBER_COLOR = new Color(255, 165, 0, 64);
   public static final Color ACTIVE_AMBER_COLOR = new Color(255, 165, 0);
   public static final Color MINT_COLOR = new Color(0, 255, 0, 64);
   public static final Color ACTIVE_MINT_COLOR = new Color(0, 255, 0);

   public final boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final Unit collectText(String str) {
      activeTargetPos = null;
      currentLookupCache.put(targetPos, Unit.INSTANCE);
      targetPos = null;
      macroState = AgaricusCapMacroFeature.MacroState.FindTarget;
      return Unit.INSTANCE;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      switch (macroState) {
         case Start:
            this.updateCapMacro();
            break;
         case FindTarget:
            this.updateCapMacroCached();
            break;
         case GoToTarget:
            this.updateCapMacroSafe();
            break;
         case BreakTarget:
            this.updateCapMacroNow();
         case WaitForDrop:
            break;
         case CollectDrop:
            this.updateCapMacroFast();
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }
   }

   private void updateCapMacro() {
      if (!this.isCapMacro()) {
         this.returnOrStop("Not in Dreadfarm.");
      } else {
         if (!this.shouldCapMacroNow()) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
         }
      }
   }

   @Subscribe
   private void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
      HitResult hitResult = startAttack.getHitResult();
      if (hitResult instanceof BlockHitResult) {
         BlockHitResult blockHitResult = (hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null);
         if (Objects.equals(blockHitResult.getBlockPos(), targetPos)) {
            lookupCache.put(targetPos, Unit.INSTANCE);
         }
      }
   }

   public final String getText() {
      return switch (macroState) {
         case Start -> "Starting";
         case FindTarget -> "Finding target";
         case GoToTarget -> "Walking to target";
         case BreakTarget -> "Breaking mushroom";
         case WaitForDrop -> "Waiting for drop";
         case CollectDrop -> "Collecting drop";
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @Override
   public void onFullPause() {
      this.clearRuntimeState();
   }

   @Override
   public boolean onFailsafeResume() {
      this.resetTransientState();
      return true;
   }

   @Override
   public void resetTransientState() {
      this.clearRuntimeState();
      lookupCache.invalidateAll();
      currentLookupCache.invalidateAll();
      activeLookupCache.invalidateAll();
      macroState = AgaricusCapMacroFeature.MacroState.Start;
   }

   @Override
   public MacroTravelTask createReturnRoute() {
      return this.getDreadfarm();
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return dreadfarm;
   }

   public static final boolean canAgaricusCapMacroFeature(AgaricusCapMacroFeature agaricusCapMacroFeature) {
      return agaricusCapMacroFeature.isCapMacro();
   }


   public static final void handleClientboundSetEntityMotionPacket(ClientboundSetEntityMotionPacket clientboundSetEntityMotionPacket) {
      if (clientboundSetEntityMotionPacket.movement().z != 0.0 && clientboundSetEntityMotionPacket.movement().x != 0.0) {
         NebulaChatLogger.processText(INSTANCE.getMacroName(), "Failed to break the mushroom.");
         targetPos = null;
         activeTargetPos = null;
         DropsPickerTask.INSTANCE.stopIfRunning();
         macroState = AgaricusCapMacroFeature.MacroState.Start;
      }
   }

   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      Packet packet = receive.getPacket();
      if (packet instanceof ClientboundSetEntityMotionPacket) {
         ClientboundSetEntityMotionPacket clientboundSetEntityMotionPacket = (packet instanceof ClientboundSetEntityMotionPacket ? (ClientboundSetEntityMotionPacket)packet : null);
         if (MinecraftAccessor.getPlayer() != null && clientboundSetEntityMotionPacket.id() == MinecraftAccessor.getPlayer().getId()) {
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> AgaricusCapMacroFeature.handleClientboundSetEntityMotionPacket(clientboundSetEntityMotionPacket)));
         }
      }
   }

   public static final void handleBlockPos(BlockPos pos) {
      if (macroState == AgaricusCapMacroFeature.MacroState.BreakTarget && Objects.equals(targetPos, pos)) {
         currentLookupCache.put(pos, Unit.INSTANCE);
         INSTANCE.clearRuntimeState();
         macroState = AgaricusCapMacroFeature.MacroState.FindTarget;
      }
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa8ad0} ({@code Java_zip_nebula_client_IllIlIlIllllIIlIIlIlllIlllIIIIlllllIllllIlIIlIIllIIllIllIllIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIlIlIllllIIlIIlIlllIlllIIIIlllllIllllIlIIlIIllIIllIllIllIIIII}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();

   private void updateCapMacroNow() {
      if (targetPos != null && WorldUtils.getBlockStateOrCached(targetPos).getBlock() instanceof MushroomBlock) {
         if (!RotationController.INSTANCE.isRunning()) {
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            if (hitResult != null && hitResult.getType() == Type.BLOCK && Objects.equals(((BlockHitResult)hitResult).getBlockPos(), targetPos)) {
               Block block = MinecraftAccessor.getLevel().getBlockState(((BlockHitResult)hitResult).getBlockPos()).getBlock();
               if (block instanceof MushroomBlock && Objects.equals(block, Blocks.RED_MUSHROOM)) {
                  isInFarmAreaRef.tickLeftClick();
               }
            } else if (Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION, targetPos, 4.5, null, false, false, false, false, false, false, false, null, 2028, null
               )
               == null) {
               currentLookupCache.put(targetPos, Unit.INSTANCE);
               this.clearRuntimeState();
               macroState = AgaricusCapMacroFeature.MacroState.FindTarget;
            } else {
               BlockPos pos = targetPos;
               Runnable task = () -> AgaricusCapMacroFeature.handleBlockPos(pos);
               RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new BlockAim(pos),
                  new AimSettings(true, false, task),
                  false,
                  4,
                  null
               );
            }
         }
      } else {
         macroState = targetPos != null && lookupCache.getIfPresent(targetPos) != null
            ? AgaricusCapMacroFeature.MacroState.WaitForDrop
            : AgaricusCapMacroFeature.MacroState.FindTarget;
         targetPos = null;
      }
   }



   @Override
   public void clearRuntimeState() {
      targetPos = null;
      activeTargetPos = null;
      DropsPickerTask.INSTANCE.stopIfRunning();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopTask();
      InputController.INSTANCE.releaseAllInputs();
   }

   public static final Unit handleCapMacro(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   public RiftReturnAction getDreadfarm() {
      return new RiftReturnAction(RiftWarpDestination.THE_BABA_YAGA, "Dreadfarm", ((kotlin.jvm.functions.Function0) () -> AgaricusCapMacroFeature.canAgaricusCapMacroFeature((AgaricusCapMacroFeature)(this))));
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleAgaricusCapSetting;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa8ad0} ({@code Java_zip_nebula_client_IllIlIlIllllIIlIIlIlllIlllIIIIlllllIllllIlIIlIIllIIllIllIllIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIlIlIllllIIlIIlIlllIlllIIIIlllllIllllIlIIlIIllIIllIllIllIIIII}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   private void updateCapMacroSafe() {
      if (targetPos == null) {
         macroState = AgaricusCapMacroFeature.MacroState.FindTarget;
      } else {
         if (activeTargetPos == null) {
            activeTargetPos = this.resolveBlockPos();
            if (activeTargetPos == null) {
               currentLookupCache.put(targetPos, Unit.INSTANCE);
               this.clearRuntimeState();
               macroState = AgaricusCapMacroFeature.MacroState.FindTarget;
               return;
            }
         }

         if (this.isBlockPos(MinecraftAccessor.getPlayer().blockPosition())) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            RotationController.INSTANCE.stopTask();
            macroState = AgaricusCapMacroFeature.MacroState.BreakTarget;
            activeTargetPos = null;
         } else {
            SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(activeTargetPos);
            Vec3 vec = WorldUtils.topCenterOf(targetPos).add(0.0, -1.2, 0.0);
            Runnable task = AgaricusCapMacroFeature::updateCapMacroActive;
            PathfindingEngine.handlePathfindingEngineAlt(
               PathfindingEngine.INSTANCE,
               spatialTarget,
               null,
               new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> AgaricusCapMacroFeature.collectText((java.lang.String) str)), vec),
               null,
               10,
               null
            );
         }
      }
   }

   public static final void updateCapMacroDirect() {
      collectedStat.applyDistance(1.0);
      macroState = AgaricusCapMacroFeature.MacroState.FindTarget;
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa8ad0} ({@code Java_zip_nebula_client_IllIlIlIllllIIlIIlIlllIlllIIIIlllllIllllIlIIlIIllIIllIllIllIIIII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIlIlIllllIIlIIlIlllIlllIIIIlllllIllllIlIIlIIllIIllIllIllIIIII}
    * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
   @Override
   public native void onSchedulerBreakStart();

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   private void updateCapMacroFast() {
      if (!DropsPickerTask.INSTANCE.isRunning()) {
         macroState = AgaricusCapMacroFeature.MacroState.FindTarget;
      }
   }

   private void updateCapMacroCached() {
      List list = new ArrayList();

      for (AABB bounds : ((Iterable<AABB>)(ACTIVE_ITEMS))) {
         int minX = (int)bounds.minX;
         int maxX = (int)bounds.maxX;
         for (; minX <= maxX; minX++) {
               int minY = (int)bounds.minY;
               int maxY = (int)bounds.maxY;
               for (; minY <= maxY; minY++) {
                     int minZ = (int)bounds.minZ;
                     int maxZ = (int)bounds.maxZ;
                     for (; minZ <= maxZ; minZ++) {
                           BlockPos pos = new BlockPos(minX, minY, minZ);
                           if (currentLookupCache.getIfPresent(pos) == null && !this.canBlockPos(pos)) {
                              Block block = MinecraftAccessor.getLevel().getBlockState(pos).getBlock();
                              if (block instanceof MushroomBlock && Objects.equals(block, Blocks.BROWN_MUSHROOM)) {
                                 list.add(pos);
                              }
                           }

                     }

               }

         }
      }

      if (!list.isEmpty()) {
         Iterable iterable = list;
         Iterator it = iterable.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item = it.next();
            if (!it.hasNext()) {
               obj = item;
            } else {
               BlockPos pos2 = (BlockPos)item;
               double value = WorldUtils.distanceFromCorner(pos2, MinecraftAccessor.getPlayer().position());

               do {
                  Object item2 = it.next();
                  BlockPos pos3 = (BlockPos)item2;
                  double value2 = WorldUtils.distanceFromCorner(pos3, MinecraftAccessor.getPlayer().position());
                  if (Double.compare(value, value2) > 0) {
                     item = item2;
                     value = value2;
                  }
               } while (it.hasNext());

               obj = item;
            }
         }

         targetPos = (BlockPos)obj;
         macroState = AgaricusCapMacroFeature.MacroState.GoToTarget;
      }
   }

   public AgaricusCapMacroFeature() {
      super("Agaricus Cap Macro", RiftModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(AgaricusCapMacroFeature.class, "showHud", "getShowHud()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
      AABB[] boundsArr = new AABB[]{
         new AABB(-124.0, 68.0, -193.0, -10.0, 74.0, -121.0),
         new AABB(-94.0, 68.0, -121.0, -26.0, 74.0, -42.0),
         new AABB(-110.0, 68.0, -121.0, -95.0, 74.0, -95.0)
      };
      ACTIVE_ITEMS = CollectionsKt.listOf(boundsArr);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfa8ad0}
    * JNI Export: {@code Java_zip_nebula_client_IllIlIlIllllIIlIIlIlllIlllIIIIlllllIllllIlIIlIIllIIllIllIllIIIII__00024obliqa}
    * Original Class: {@code zip/nebula/client/IllIlIlIllllIIlIIlIlllIlllIIIIlllllIllllIlIIlIIllIIllIllIllIIIII}
    */
   private static native void $obliqa();

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level != null) {
            ClientLevel level2 = level;
            BlockPos pos = player2.blockPosition();

            for (int i = -25; i < 26; i++) {
               for (int j = -6; j < 7; j++) {
                  for (int k = -25; k < 26; k++) {
                     BlockPos pos2 = pos.offset(i, j, k);
                     Block block = level2.getBlockState(pos2).getBlock();
                     if (block instanceof MushroomBlock && Objects.equals(block, Blocks.BROWN_MUSHROOM)) {
                        boolean flag = Objects.equals(pos2, targetPos);
                        WorldRender3D.handleWorldRender(
                           WorldRender3D.INSTANCE,
                           render3DEvent,
                           new AABB(pos2),
                           flag ? MINT_COLOR : AMBER_COLOR,
                           flag ? ACTIVE_MINT_COLOR : ACTIVE_AMBER_COLOR,
                           0.0,
                           false,
                           false,
                           56,
                           null
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private boolean canBlockPos(BlockPos pos) {
      int x = ANCHOR_POS.getX();
      int x2 = ACTIVE_ANCHOR_POS.getX();
      int x3 = pos.getX();
      if ((x <= x3) && (x3 <= x2)) {
         x = ANCHOR_POS.getY();
         x2 = ACTIVE_ANCHOR_POS.getY();
         x3 = pos.getY();
         if ((x <= x3) && (x3 <= x2)) {
            x = ANCHOR_POS.getZ();
            x2 = ACTIVE_ANCHOR_POS.getZ();
            x3 = pos.getZ();
            if ((x <= x3) && (x3 <= x2)) {
               return true;
            }
         }
      }

      return false;
   }

   public static final void updateCapMacroActive() {
      activeTargetPos = null;
      macroState = AgaricusCapMacroFeature.MacroState.BreakTarget;
   }

   public final MacroStatsTracker.NamedEntry getCollectedStat() {
      return collectedStat;
   }

   private boolean isBlockPos(BlockPos pos) {
      if (targetPos == null) {
         return false;
      } else {
         Vec3 vec = WorldUtils.centerOf(pos).add(0.0, (double)MinecraftAccessor.getPlayer().getEyeHeight() - 1.0, 0.0);
         Vec3 vec2 = WorldUtils.topCenterOf(targetPos).add(0.0, -1.2, 0.0);
         if (vec.distanceTo(vec2) > 3.5) {
            return false;
         } else {
            BlockHitResult blockHitResult = RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, vec, vec2, false, false, false, false, null, 124, null);
            return blockHitResult.getType() == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), targetPos);
         }
      }
   }

   private boolean isCapMacro() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
         String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
         String[] strs = new String[]{"Dreadfarm", "West Village"};
         if (NebulaRuntime.isPayloadAlt(deferred_text, strs)) {
            return true;
         }
      }

      return false;
   }

   @Subscribe
   private void onEntityTrackEvent(EntityTrackEvent entityTrackEvent) {
      Entity entity = entityTrackEvent.getEntity();
      if (entity instanceof ItemEntity) {
         ItemEntity itemEntity = (entity instanceof ItemEntity ? (ItemEntity)entity : null);

         for (BlockPos pos : ((Iterable<BlockPos>)(lookupCache.asMap().keySet()))) {
            if (WorldUtils.distanceFromCorner(pos, itemEntity.position()) < 1.0) {
               lookupCache.invalidate(pos);
               macroState = AgaricusCapMacroFeature.MacroState.CollectDrop;
               NebulaChatLogger.processText(this.getMacroName(), "Collecting Agaricus Cap.");
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               ItemEntity[] itemEntitys = new ItemEntity[]{itemEntity};
               DropsPickerTask.INSTANCE.processTargetPrimary(
                  new DropsPickerTask.DropsPickerTarget(CollectionsKt.mutableListOf(itemEntitys)), new DropsPickerTask.DropsPickerSettings(true, ((Runnable) AgaricusCapMacroFeature::updateCapMacroDirect))
               );
               return;
            }
         }
      }
   }

   public static final boolean shouldCapMacro() {
      return INSTANCE.getShowHud();
   }

   private boolean shouldCapMacroNow() {
      String[] strs = new String[]{"Wand of Farming"};
      Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs);
      if (intVal == null) {
         NebulaChatLogger.processTextSecondary(this.getMacroName(), "You must have a Wand of Farming in your hotbar to use this macro.");
         return false;
      } else {
         HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal, false, null, 6, null);
         macroState = AgaricusCapMacroFeature.MacroState.FindTarget;
         return true;
      }
   }


   private BlockPos resolveBlockPos() {
      if (targetPos == null) {
         return null;
      } else {
         BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
         List list = new ArrayList();

         for (int i = -3; i < 4; i++) {
            for (int j = -3; j < 4; j++) {
               for (int k = -3; k < 4; k++) {
                  BlockPos pos2 = targetPos.offset(i, j, k);
                  if (!(WorldUtils.blockDistance(pos2, targetPos) > 3.0) && activeLookupCache.getIfPresent(pos2) == null) {
                     BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(pos2);
                     VoxelShape collisionShape = blockStateOrCached.getCollisionShape(MinecraftAccessor.getLevel(), pos2);
                     if (!collisionShape.isEmpty()) {
                        BlockPos pos3 = pos2.above();
                        BlockPos pos4 = pos3.above();
                        Iterable HORIZONTAL = Plane.HORIZONTAL;
                        boolean flag;
                        if (HORIZONTAL instanceof Collection && ((Collection)HORIZONTAL).isEmpty()) {
                           flag = false;
                        } else {
                           Iterator it = HORIZONTAL.iterator();

                           flag = false;
                           while (it.hasNext()) {

                              Object obj = it.next();
                              Direction direction = (Direction)obj;
                              if (WorldUtils.getBlockStateOrCached(pos2.relative(direction)).isAir()) {
                                 flag = true;
                                 break;
                              }
                           }
                        }

                        boolean matched = flag;
                        if (!matched
                           && WorldUtils.getBlockStateOrCached(pos3).getCollisionShape(MinecraftAccessor.getLevel(), pos3).isEmpty()
                           && WorldUtils.getBlockStateOrCached(pos4).getCollisionShape(MinecraftAccessor.getLevel(), pos4).isEmpty()) {
                           boolean isBlockPos = this.isBlockPos(pos2);
                           if (!isBlockPos) {
                              activeLookupCache.put(pos2, Unit.INSTANCE);
                           } else {
                              list.add(pos2);
                           }
                        }
                     }
                  }
               }
            }
         }

         Iterable iterable = list;
         Iterator it2 = iterable.iterator();
         Object item;
         if (!it2.hasNext()) {
            item = null;
         } else {
            Object item2 = it2.next();
            if (!it2.hasNext()) {
               item = item2;
            } else {
               BlockPos pos5 = (BlockPos)item2;
               double value = WorldUtils.blockDistance(pos5, pos);

               do {
                  Object item3 = it2.next();
                  BlockPos pos6 = (BlockPos)item3;
                  double value2 = WorldUtils.blockDistance(pos6, pos);
                  if (Double.compare(value, value2) > 0) {
                     item2 = item3;
                     value = value2;
                  }
               } while (it2.hasNext());

               item = item2;
            }
         }

         return (BlockPos)item;
      }
   }



   public static enum MacroState {
      Start,
      FindTarget,
      GoToTarget,
      BreakTarget,
      WaitForDrop,
      CollectDrop;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   

   public final static class AgaricusHudSingletons {
      public static final AgaricusCapMacroFeature.AgaricusHudSingletons INSTANCE = new AgaricusCapMacroFeature.AgaricusHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-860595853, false, ((kotlin.jvm.functions.Function2) (composer, number) -> AgaricusCapMacroFeature.AgaricusHudSingletons.renderAgaricusHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderAgaricusHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            AgaricusCapHudOverlay.renderAgaricusCap(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }
}
