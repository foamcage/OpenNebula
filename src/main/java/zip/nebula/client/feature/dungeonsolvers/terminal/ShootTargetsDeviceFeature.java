package zip.nebula.client.feature.dungeonsolvers.terminal;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.DungeonSectionCompletionEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.qol.ItemTimersFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.world.MixinLocalPlayer;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.math.BowStats;
import zip.nebula.client.util.math.BowTrajectorySolver;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.human.MouseGcdGrid;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowBallisticsSolver;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver;
public final class ShootTargetsDeviceFeature implements FeatureBase {
   public static final ShootTargetsDeviceFeature INSTANCE = new ShootTargetsDeviceFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "auto", "getAuto()Z", 0),
         new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "mode", "getMode()I", 0),
         new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "delay", "getDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "targetColor", "getTargetColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "hitColor", "getHitColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(ShootTargetsDeviceFeature.class, "throughWalls", "getThroughWalls()Z", 0)
      };
   public static final SettingCategory shootTargetsDeviceCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Shoot Targets Device", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Shoot Targets Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> ShootTargetsDeviceFeature.handleTargetsDeviceAlt(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final ToggleSetting autoDelegate = INSTANCE.toggleSetting(
      false,
      "Auto Shoot Targets",
      "With a Terminator, spams the gaps between the targets so the side arrows hit them.",
      ((kotlin.jvm.functions.Function0) ShootTargetsDeviceFeature::shouldTargetsDeviceCached),
      ((kotlin.jvm.functions.Function1) boolVal -> ShootTargetsDeviceFeature.handleTargetsDeviceNowAlt(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final DropdownSetting modeDelegate;
   public static final SliderSetting delaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      200,
      "Shot Delay",
      "Between shots at the lit target with bows other than the Terminator.",
      50,
      1000,
      0,
      null,
      ((kotlin.jvm.functions.Function0) ShootTargetsDeviceFeature::shouldTargetsDeviceSafe),
      null,
      352,
      null
   );
   public static final SliderSetting rotationSpeedSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null, ((kotlin.jvm.functions.Function0) ShootTargetsDeviceFeature::shouldTargetsDeviceNow), null, 324, null
   );
   public static final ColorSetting targetColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.GREEN, "Target Color", null, ((kotlin.jvm.functions.Function0) ShootTargetsDeviceFeature::shouldTargetsDeviceActive), null, 20, null
   );
   public static final ColorSetting hitColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.RED, "Hit Target Color", null, ((kotlin.jvm.functions.Function0) ShootTargetsDeviceFeature::shouldTargetsDeviceNext), null, 20, null
   );
   public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Render Through Walls", null, ((kotlin.jvm.functions.Function0) ShootTargetsDeviceFeature::shouldTargetsDeviceFallback), null, 20, null
   );
   public static final List ITEMS;
   public static final List ACTIVE_ITEMS;
   public static final BlockPos ANCHOR_POS;
   public static final Map ENTRIES_BY_KEY;
   public static Boolean flag;
   public static final Set TRACKED_SET;
   public static final CooldownTimer cooldownTimer;
   public static final CooldownTimer activeCooldownTimer;
   public static BlockPos targetPos;
   public static boolean active;
   public static ShootTargetsDeviceFeature.WallDirection wallDirection;
   public static Integer count;
   public static boolean currentActive;
   public static int counter;
   public static int activeCounter;
   public static final HashMap cacheMap;
   public static BlockPos activeTargetPos;
   public static Rotation rotation;
   public static boolean primaryActive;
   public static boolean secondaryActive;
   public static int currentCounter;

   private ShootTargetsDeviceFeature.WallDirection resolveWallDirection() {
      Object wallDirection2 = wallDirection;
      if (wallDirection == null) {
         Iterable entries = ShootTargetsDeviceFeature.WallDirection.getEntries();
         Comparator targetDistanceComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         ShootTargetsDeviceFeature.WallDirection cmpWallDirection2 = (ShootTargetsDeviceFeature.WallDirection)_cmpB1;
         Comparable cmpComparable = ShootTargetsDeviceFeature.resolveShootTargetsDeviceFeature(ShootTargetsDeviceFeature.INSTANCE, cmpWallDirection2.getActiveCounter());
         cmpWallDirection2 = (ShootTargetsDeviceFeature.WallDirection)_cmpA1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, ShootTargetsDeviceFeature.resolveShootTargetsDeviceFeature(ShootTargetsDeviceFeature.INSTANCE, cmpWallDirection2.getActiveCounter()));
      });
         wallDirection2 = CollectionsKt.first(CollectionsKt.sortedWith(entries, ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         int cmpIdx = (targetDistanceComparator).compare(_cmpA2, _cmpB2);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            ShootTargetsDeviceFeature.WallDirection cmpWallDirection22 = (ShootTargetsDeviceFeature.WallDirection)_cmpA2;
            Comparable cmpComparable3 = ShootTargetsDeviceFeature.resolveShootTargetsDeviceFeatureAlt(ShootTargetsDeviceFeature.INSTANCE, cmpWallDirection22);
            cmpWallDirection22 = (ShootTargetsDeviceFeature.WallDirection)_cmpB2;
            Comparable cmpComparable22 = cmpComparable3;
            cmpIdx2 = ComparisonsKt.compareValues(cmpComparable22, ShootTargetsDeviceFeature.resolveShootTargetsDeviceFeatureAlt(ShootTargetsDeviceFeature.INSTANCE, cmpWallDirection22));
         }

         return cmpIdx2;
      })));
      }

      ShootTargetsDeviceFeature.WallDirection wallDirection3 = ((ShootTargetsDeviceFeature.WallDirection) wallDirection2);
      Iterable iterable = ACTIVE_ITEMS;
      Iterator it = iterable.iterator();

      wallDirection2 = null;
      while (it.hasNext()) {
            Object obj = it.next();
            BlockPos pos = (BlockPos)obj;
            if (!Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.EMERALD_BLOCK)) {
               continue;
            }

            wallDirection2 = obj;
            break;
         }

      Object pos2 = (wallDirection2);
      ShootTargetsDeviceFeature.WallDirection wallDirection4 = pos2 != null && ((BlockPos) pos2).getX() == wallDirection3.getWallDirection().getActiveCounter()
         ? wallDirection3.getWallDirection()
         : (this.resolveTargetsDevice(wallDirection3.getActiveCounter()) == 0 && this.resolveTargetsDevice(wallDirection3.getWallDirection().getActiveCounter()) > 0 ? wallDirection3.getWallDirection() : wallDirection3);
      if (wallDirection4 != wallDirection) {
         wallDirection = wallDirection4;
         count = null;
      }

      return wallDirection4;
   }

   private List collectItems(ShootTargetsDeviceFeature.WallDirection wallDirection2) {
      Iterable iterable = ITEMS;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         int idx = ((Number)item).intValue();
         if (!INSTANCE.collectItems(wallDirection2, idx).isEmpty()) {
            list.add(item);
         }
      }

      return (List)list;
   }

   private Color getTargetColor() {
      return (Color)targetColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final void handleTargetsDevice(int idx) {
      if (idx == currentCounter) {
         primaryActive = true;
         secondaryActive = false;
      }
   }

   public static final boolean shouldTargetsDevice() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      if (this.shouldTargetsDeviceFast()) {
         Packet packet = post.getPacket();
         switch ((Object) (packet)) {
            case ClientboundBlockUpdatePacket _ -> {
      this.matchesBlockPos(((ClientboundBlockUpdatePacket)packet).getPos(), ((ClientboundBlockUpdatePacket)packet).getBlockState());
            }
            case ClientboundSectionBlocksUpdatePacket _ -> {
      ((ClientboundSectionBlocksUpdatePacket)packet).runUpdates(((java.util.function.BiConsumer) (pos, blockState) -> ShootTargetsDeviceFeature.handleShootTargetsDeviceFeature(this, (BlockPos) pos, (BlockState) blockState)));
            }
            case null, default -> {}
         }
      }
   }

   private List collectItems(ShootTargetsDeviceFeature.WallDirection wallDirection2, int idx) {
      BlockPos[] posArr = new BlockPos[2];
      posArr[0] = new BlockPos(wallDirection2.getActiveCounter(), idx, 50);
      posArr[1] = new BlockPos(66, idx, 50);
      Iterable iterable = CollectionsKt.listOf(posArr);
      Collection list = new ArrayList();

      for (Object item : iterable) {
         BlockPos pos = (BlockPos)item;
         if (!TRACKED_SET.contains(pos)) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public static final int resolveShootTargetsDeviceFeature(ShootTargetsDeviceFeature shootTargetsDeviceFeature, int idx) {
      return shootTargetsDeviceFeature.resolveTargetsDevice(idx);
   }

   private void matchesBlockPos(BlockPos pos, BlockState blockState) {
      if (!Objects.equals(pos, ANCHOR_POS)) {
         if (ACTIVE_ITEMS.contains(pos)) {
            Block block = (Block)ENTRIES_BY_KEY.put(pos.immutable(), blockState.getBlock());
            if (Objects.equals(blockState.getBlock(), Blocks.EMERALD_BLOCK)) {
               TRACKED_SET.remove(pos);
            } else {
               if (Objects.equals(block, Blocks.EMERALD_BLOCK) && Objects.equals(blockState.getBlock(), Blocks.DYED_TERRACOTTA.blue())) {
                  TRACKED_SET.add(pos.immutable());
               }

               if (Objects.equals(targetPos, pos)) {
                  targetPos = null;
               }

               if (Objects.equals(activeTargetPos, pos)) {
                  this.updateTargetsDeviceDirect();
               }
            }
         }
      } else {
         boolean matched = blockState.hasProperty(BlockStateProperties.POWER) && ((Number)blockState.getValue(BlockStateProperties.POWER)).intValue() > 0;
         if (flag != null && !Objects.equals(flag, matched)) {
            TRACKED_SET.clear();
            targetPos = null;
            this.updateTargetsDeviceSafe();
            this.updateTargetsDeviceDirect();
         }

         flag = matched;
      }
   }

   private boolean canPosition(Vec3 vec2, Rotation rotation2, BlockPos pos) {
      BowTrajectorySolver.MultiTargetHit multiTargetHit = ShortbowBallisticsSolver.INSTANCE
         .resolveBallisticsQuery(vec2, rotation2, this.resolveShortbowSpec(), CollectionsKt.emptyList(), 20, ((kotlin.jvm.functions.Function1) vec -> ShootTargetsDeviceFeature.canPositionDirect((Vec3) vec)));
      return Objects.equals(multiTargetHit != null ? multiTargetHit.getHitBlock() : null, pos);
   }

   public static final void handleTargetsDeviceNow(int idx) {
      if (idx == currentCounter) {
         secondaryActive = false;
         rotation = null;
      }
   }

   private void updateTargetsDevice() {
      active = true;
      targetPos = null;
      this.updateTargetsDeviceSafe();
      this.updateTargetsDeviceDirect();
   }


   public static final boolean canPosition(Vec3 vec) {
      return true;
   }

   private boolean canBlockPos(BlockPos pos, Rotation rotation2) {
      if (!Objects.equals(activeTargetPos, pos)) {
         this.updateTargetsDeviceDirect();
         activeTargetPos = pos;
      }

      if (primaryActive) {
         return true;
      } else if (RotationController.INSTANCE.isRunning()) {
         return false;
      } else {
         int idx = currentCounter;
         secondaryActive = true;
         RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ExactAim(rotation2),
            new AimSettings(this.getRotationSpeed().doubleValue() * 0.3, false, ((Runnable) () -> ShootTargetsDeviceFeature.handleTargetsDeviceDirect(idx)), ((Runnable) () -> ShootTargetsDeviceFeature.handleTargetsDevice(idx))),
            false,
            4,
            null
         );
         return false;
      }
   }

   private int resolveTargetsDevice(int idx) {
      Iterable iterable = ITEMS;
      int index;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         index = 0;
      } else {
         int index2 = 0;

         for (Object item : iterable) {
            int index3 = ((Number)item).intValue();
            if (!TRACKED_SET.contains(new BlockPos(idx, index3, 50))) {
               if (++index2 < 0) {
                  CollectionsKt.throwCountOverflow();
               }
            }
         }

         index = index2;
      }

      return index;
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private Color getHitColor() {
      return (Color)hitColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   @Subscribe
   public final void onPre(HandleKeybindsEvent.Pre pre) {
      if (this.shouldTargetsDeviceFast()
         && this.getAuto()
         && !active
         && this.hasTargetsDevice()
         && DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow()
         && ShortbowEtherwarpSolver.COMPANION.isShortbow(MinecraftAccessor.getPlayer().getMainHandItem())) {
         if (!ItemTimersFeature.INSTANCE.isSecondaryActive()) {
            if (!this.shouldTargetsDeviceInternal() || !Objects.equals(flag, true) || !this.shouldTargetsDeviceDirect()) {
               this.updateTargetsDeviceNow();
            }
         }
      }
   }


   public static final boolean shouldTargetsDeviceNow() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getMode() != 0;
   }



   private boolean canPositionNow(Vec3 vec) {
      if (Math.abs(vec.y - 127.0) < 0.5) {
         double x = vec.x;
         if ((62.0 <= x) && (x <= 65.0)) {
            x = vec.z;
            if ((34.0 <= x) && (x <= 37.0)) {
               return true;
            }
         }
      }

      return false;
   }

   private Number getRotationSpeed() {
      return (Number)rotationSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final float resolveShootTargetsDeviceFeatureAlt(ShootTargetsDeviceFeature shootTargetsDeviceFeature, ShootTargetsDeviceFeature.WallDirection wallDirection2) {
      return shootTargetsDeviceFeature.resolveWallDirection(wallDirection2);
   }

   public final void resetTargetsDevice() {
      this.updateTargetsDeviceDirect();
      TRACKED_SET.clear();
      ENTRIES_BY_KEY.clear();
      cacheMap.clear();
      flag = null;
      targetPos = null;
      active = false;
      this.updateTargetsDeviceSafe();
      activeCounter = -2;
      cooldownTimer.reset();
      activeCooldownTimer.reset();
   }

   private boolean canPosition(Vec3 vec2, Rotation rotation2, List list, BowStats bowStats) {
      Iterable iterable = ShortbowBallisticsSolver.INSTANCE.collectItems(vec2, rotation2, bowStats, CollectionsKt.emptyList(), 20, ((kotlin.jvm.functions.Function1) vec -> ShootTargetsDeviceFeature.canPosition((Vec3) vec)));
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         BowTrajectorySolver.MultiTargetHit multiTargetHit = (BowTrajectorySolver.MultiTargetHit)item;
         BlockPos pos = multiTargetHit != null ? multiTargetHit.getHitBlock() : null;
         if (pos != null) {
            BlockPos pos2 = pos;
            list2.add(pos2);
         }
      }

      List list3 = (List)list2;
      iterable = list;
      boolean matched;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         matched = true;
      } else {
         Iterator it = iterable.iterator();

         matched = true;
         while (it.hasNext()) {

            Object obj = it.next();
            BlockPos pos3 = (BlockPos)obj;
            if (!list3.contains(pos3)) {
               matched = false;
               break;
            }
         }
      }

      return matched;
   }

   public static final Unit handleTargetsDeviceAlt(boolean flag2) {
      INSTANCE.resetTargetsDevice();
      return Unit.INSTANCE;
   }

   private Number getDelay() {
      return (Number)delaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private boolean getAuto() {
      return (Boolean)autoDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private BowStats resolveShortbowSpec() {
      return BowStats.COMPANION.resolveBowStatsForLabel(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem()));
   }

   private void updateTargetsDeviceNow() {
      if (targetPos == null) {
         cooldownTimer.setBaseDuration(DurationKt.toDuration(this.getDelay().longValue(), DurationUnit.MILLISECONDS));
         if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
            Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
            Iterable iterable = ACTIVE_ITEMS;
            Collection list = new ArrayList();

            for (Object item : iterable) {
               BlockPos pos = (BlockPos)item;
               if (Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.EMERALD_BLOCK)) {
                  list.add(item);
               }
            }

            iterable = (List)list;
            Iterator it = iterable.iterator();
            Object obj;
            if (!it.hasNext()) {
               obj = null;
            } else {
               Object item2 = it.next();
               if (!it.hasNext()) {
                  obj = item2;
               } else {
                  BlockPos pos2 = (BlockPos)item2;
                  float amount = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, Vec3.atCenterOf(pos2), null, 2, null)
                     .computeDistance(Rotation.COMPANION.getRotationSecondary());

                  do {
                     Object item3 = it.next();
                     BlockPos pos3 = (BlockPos)item3;
                     float amount2 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, Vec3.atCenterOf(pos3), null, 2, null)
                        .computeDistance(Rotation.COMPANION.getRotationSecondary());
                     if (Float.compare(amount, amount2) > 0) {
                        item2 = item3;
                        amount = amount2;
                     }
                  } while (it.hasNext());

                  obj = item2;
               }
            }

            obj = (BlockPos)obj;
            if ((BlockPos)obj == null) {
               this.updateTargetsDeviceDirect();
            } else {
               BlockPos pos4 = (BlockPos)obj;
               ShortbowBallisticsSolver.BallisticsQuery ballisticsQuery = new ShortbowBallisticsSolver.BallisticsQuery(CollectionsKt.emptyList(), ((kotlin.jvm.functions.Function1) vec -> ShootTargetsDeviceFeature.canPositionSafe((Vec3) vec)), ((kotlin.jvm.functions.Function1) multiTargetHit -> ShootTargetsDeviceFeature.canBlockPosAlt(pos4, (BowTrajectorySolver.MultiTargetHit) multiTargetHit)), ((kotlin.jvm.functions.Function1) multiTargetHit -> ShootTargetsDeviceFeature.canProjectileTrace((BowTrajectorySolver.MultiTargetHit) multiTargetHit)));
               obj = ShortbowBallisticsSolver.INSTANCE.resolveRotation(eyePosition, CollectionsKt.listOf(Vec3.atCenterOf(pos4)), this.resolveShortbowSpec(), ballisticsQuery);
               if (obj != null) {
                  Rotation rotation2 = (Rotation)obj;
                  if (!this.isTargetsDevice()) {
                     ShortbowEtherwarpSolver.COMPANION.sendUseItemPacket(rotation2);
                  } else if (this.canBlockPos(pos4, rotation2)) {
                     MixinLocalPlayer player = (MixinLocalPlayer)MinecraftAccessor.getPlayer();
                     Rotation rotation3 = new Rotation(player.getYRotLast(), player.getXRotLast());
                     if (this.canPosition(eyePosition, Rotation.COMPANION.getRotationSecondary(), pos4) && this.canPosition(eyePosition, rotation3, pos4)) {
                        PlayerInteractionUtil.useItemDefault(null, 1, null);
                     } else {
                        this.updateTargetsDeviceDirect();
                     }
                  }
               }
            }
         }
      }
   }

   public static final boolean canProjectileTrace(BowTrajectorySolver.MultiTargetHit multiTargetHit) {
      return false;
   }

   public static final Unit handleTargetsDeviceSafe(int idx) {
      INSTANCE.resetTargetsDevice();
      return Unit.INSTANCE;
   }


   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.resetTargetsDevice();
   }

   private boolean getThroughWalls() {
      return (Boolean)throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public static final boolean shouldTargetsDeviceSafe() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (!this.shouldTargetsDeviceFast()) {
         this.resetTargetsDevice();
      } else {
         int idx = counter++;

         for (BlockPos pos : ((Iterable<BlockPos>)(CollectionsKt.plus(ACTIVE_ITEMS, ANCHOR_POS)))) {
            if (MinecraftAccessor.getLevel().getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4)
               && (
                  Objects.equals(pos, ANCHOR_POS) && flag == null
                     || !Objects.equals(pos, ANCHOR_POS) && !ENTRIES_BY_KEY.containsKey(pos)
               )) {
               this.matchesBlockPos(pos, MinecraftAccessor.getLevel().getBlockState(pos));
            }
         }

         if (!active && DungeonDeviceDetector.INSTANCE.canPosition(WorldUtils.centerOf(ANCHOR_POS), "Active")) {
            this.updateTargetsDevice();
         }

         boolean hasTargetsDevice = this.hasTargetsDevice();
         if (!hasTargetsDevice) {
            targetPos = null;
            this.updateTargetsDeviceSafe();
            this.updateTargetsDeviceDirect();
         }

         if (!this.getAuto()
            || !hasTargetsDevice
            || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow()
            || !ShortbowEtherwarpSolver.COMPANION.isShortbow(MinecraftAccessor.getPlayer().getMainHandItem())) {
            this.updateTargetsDeviceDirect();
         }

         if (targetPos != null) {
            BlockPos pos2 = targetPos;
            if (!Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos2).getBlock(), Blocks.EMERALD_BLOCK)
               || CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null)) {
               targetPos = null;
            }
         }
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return shootTargetsDeviceCategory;
   }









   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.shouldTargetsDeviceFast() && !active) {
         Iterable iterable = ACTIVE_ITEMS;

         for (Object item : iterable) {
            BlockPos pos = (BlockPos)item;
            if (Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.EMERALD_BLOCK)) {
               DungeonDeviceDetector.INSTANCE.handleRenderDEvent(render3DEvent, pos, INSTANCE.getTargetColor(), !INSTANCE.getThroughWalls());
            } else if (TRACKED_SET.contains(pos)) {
               DungeonDeviceDetector.INSTANCE.handleRenderDEvent(render3DEvent, pos, INSTANCE.getHitColor(), !INSTANCE.getThroughWalls());
            }
         }
      }
   }



   public static final Unit handleTargetsDeviceNowAlt(boolean flag2) {
      INSTANCE.resetTargetsDevice();
      return Unit.INSTANCE;
   }

   public static final boolean canPositionSafe(Vec3 vec) {
      return true;
   }

   public static final Vec3 resolvePosition(Vec3 vec, double doubleVal) {
      return vec;
   }

   private int resolveWallDirection(ShootTargetsDeviceFeature.WallDirection wallDirection2, List list) {
      Iterable iterable = list;
      Iterator it = iterable.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         Object obj = it.next();
         Object item;
         if (!it.hasNext()) {
            item = obj;
         } else {
            int idx = ((Number)obj).intValue();
            float amount = Rotation.Companion.invokeWithDefaultsSecondary(
                  Rotation.COMPANION, new Vec3((double)wallDirection2.getCounter() + 0.5, (double)idx + 0.5, 50.0), null, 2, null
               )
               .computeDistance(Rotation.COMPANION.getRotationSecondary());

            do {
               Object item2 = it.next();
               int index = ((Number)item2).intValue();
               float amount2 = Rotation.Companion.invokeWithDefaultsSecondary(
                     Rotation.COMPANION, new Vec3((double)wallDirection2.getCounter() + 0.5, (double)index + 0.5, 50.0), null, 2, null
                  )
                  .computeDistance(Rotation.COMPANION.getRotationSecondary());
               if (Float.compare(amount, amount2) > 0) {
                  obj = item2;
                  amount = amount2;
               }
            } while (it.hasNext());

            item = obj;
         }

         return ((Number)item).intValue();
      }
   }

   static {
FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Legit", "Silent"};
      modeDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Auto Mode", null, strs, ((kotlin.jvm.functions.Function0) ShootTargetsDeviceFeature::shouldTargetsDevice), ((kotlin.jvm.functions.Function1) number -> ShootTargetsDeviceFeature.handleTargetsDeviceSafe(KotlinReflectBridge.unboxInt(number))), 4, null
      );
      Integer[] intVals = new Integer[]{130, 128, 126};
      ITEMS = CollectionsKt.listOf(intVals);
      Iterable iterable = ITEMS;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         int idx = ((Number)item).intValue();
         Integer[] intVals2 = new Integer[]{68, 66, 64};
         Iterable iterable2 = CollectionsKt.listOf(intVals2);
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

         for (Object item2 : iterable2) {
            int index = ((Number)item2).intValue();
            list2.add(new BlockPos(index, idx, 50));
         }

         Iterable iterable3 = (List)list2;
         CollectionsKt.addAll(list, iterable3);
      }

      ACTIVE_ITEMS = (List)list;
      ANCHOR_POS = new BlockPos(63, 127, 35);
      ENTRIES_BY_KEY = new LinkedHashMap();
      TRACKED_SET = new LinkedHashSet();
      cooldownTimer = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS));
      activeCooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
      currentActive = true;
      activeCounter = -2;
      cacheMap = new HashMap();
   }

   private boolean shouldTargetsDeviceDirect() {
      ShootTargetsDeviceFeature.WallDirection wallDirection2 = this.resolveWallDirection();
      List list = this.collectItems(wallDirection2);
      if (list.isEmpty()) {
         return false;
      } else {
         int idx;
         label68: {
            if (count != null) {
               Integer intVal = count;
               int index = intVal.intValue();
               Integer intVal2 = list.contains(index) ? intVal : null;
               if (intVal2 != null) {
                  idx = intVal2;
                  break label68;
               }
            }

            idx = this.resolveWallDirection(wallDirection2, list);
         }

         int index2 = idx;
         if (count == null || index2 != count) {
            count = index2;
            currentActive = index2 != ((Number)CollectionsKt.last(list)).intValue();
         }

         Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
         BowStats bowStats = this.resolveShortbowSpec();
         Rotation rotation2 = this.resolveRotation(eyePosition, wallDirection2, index2, bowStats);
         if (rotation2 == null) {
            return false;
         } else {
            Rotation rotation3 = rotation2;
            if (this.isTargetsDevice()) {
               this.handleRotation(rotation3);
            }

            if (counter - activeCounter < 2) {
               return true;
            } else {
               if (this.isTargetsDevice()) {
                  if (!this.canPosition(eyePosition, Rotation.COMPANION.getRotationSecondary(), this.collectItems(wallDirection2, index2), bowStats)) {
                     return true;
                  }

                  PlayerInteractionUtil.useItemDefault(null, 1, null);
               } else {
                  ShortbowEtherwarpSolver.COMPANION.sendUseItemPacket(rotation3);
               }

               activeCounter = counter;
               this.handleItems(list);
               return true;
            }
         }
      }
   }

   private boolean shouldTargetsDeviceFast() {
      return this.getEnabled() && DungeonDeviceDetector.INSTANCE.hasDeviceDetector();
   }

   private boolean hasTargetsDevice() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      boolean matched;
      if (player != null) {
         LocalPlayer player2 = player;
         matched = INSTANCE.canPositionNow(player2.position()) && player2.onGround();
      } else {
         matched = false;
      }

      return matched;
   }

   public static final boolean shouldTargetsDeviceCached() {
      return !INSTANCE.getEnabled();
   }

   private boolean isTargetsDevice() {
      return this.getMode() == 0;
   }

   @Subscribe
   public final void onDungeonSectionCompletionEvent(DungeonSectionCompletionEvent dungeonSectionCompletionEvent) {
      if (this.shouldTargetsDeviceFast() && Objects.equals(dungeonSectionCompletionEvent.getType(), "device")) {
         Iterable iterable = MinecraftAccessor.getLevel().players();
         boolean matched;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = false;
         } else {
            Iterator it = iterable.iterator();

            matched = false;
            while (it.hasNext()) {

               Object obj = it.next();
               AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)obj;
               if (Objects.equals(abstractClientPlayer.getName().getString(), dungeonSectionCompletionEvent.getName()) && INSTANCE.canPositionNow(abstractClientPlayer.position())) {
                  matched = true;
                  break;
               }
            }
         }

         if (matched || DungeonDeviceDetector.INSTANCE.canPosition(WorldUtils.centerOf(ANCHOR_POS), "Active")) {
            this.updateTargetsDevice();
         }
      }
   }

   private void updateTargetsDeviceSafe() {
      wallDirection = null;
      count = null;
   }

   private void handleRotation(Rotation rotation2) {
      if (!Objects.equals(rotation, rotation2) && (!RotationController.INSTANCE.isRunning() || secondaryActive)) {
         boolean matched = rotation != null;
         activeTargetPos = null;
         rotation = rotation2;
         primaryActive = false;
         currentCounter++;
         int idx = currentCounter;
         secondaryActive = true;
         RotationController.INSTANCE
            .computeRotationHandle(
               new ExactAim(rotation2),
               new AimSettings(this.getRotationSpeed().doubleValue() * 0.3, false, ((Runnable) () -> ShootTargetsDeviceFeature.handleTargetsDeviceNow(idx)), ((Runnable) () -> ShootTargetsDeviceFeature.handleTargetsDeviceFast(idx))),
               matched
            );
      }
   }

   public static final boolean canBlockPosAlt(BlockPos pos, BowTrajectorySolver.MultiTargetHit multiTargetHit) {
      return Objects.equals(multiTargetHit.getHitBlock(), pos);
   }

   private Rotation resolveRotation(Vec3 vec, ShootTargetsDeviceFeature.WallDirection wallDirection2, int idx, List list, BowStats bowStats) {
      Object sideArrows = bowStats.getSideArrows();
      if (sideArrows == null) {
         return null;
      } else {
         BowStats.SideArrows sideArrows2 = ((BowStats.SideArrows) sideArrows);
         Vec3 vec2 = new Vec3((double)wallDirection2.getCounter() + 0.5, (double)idx + 0.5 + sideArrows2.getDrop(), 50.0);
         BowTrajectorySolver.AimSolution aimSolution = BowTrajectorySolver.INSTANCE
            .solveLeadingAim(BowTrajectorySolver.INSTANCE.arrowSpawnOrigin(vec), bowStats.getSpeed(), ((kotlin.jvm.functions.Function1) number -> ShootTargetsDeviceFeature.resolvePosition(vec2, KotlinReflectBridge.unboxDouble(number))));
         if (aimSolution != null) {
            Rotation rotation2 = aimSolution.getRotation();
            if (rotation2 != null) {
               Rotation rotation3 = rotation2;
               int index = MathKt.roundToInt(12.0F);
               HashSet set = new HashSet();
               int index2 = -index;
               for (; index2 <= index; index2++) {
                     int index3 = -index;
                     for (; index3 <= index; index3++) {
                           if (this.canPosition(vec, rotation3.copy((float)index2 * 0.25F, (float)index3 * 0.25F), list, bowStats)) {
                              set.add(MouseGcdGrid.COMPANION.packStep(index2, index3));
                           }

                                                }

                                    }

               Iterable iterable = set;
               Iterator it = iterable.iterator();
               if (!it.hasNext()) {
                  sideArrows = null;
               } else {
                  Object obj = it.next();
                  if (!it.hasNext()) {
                     sideArrows = obj;
                  } else {
                     long val = ((Number)obj).longValue();
                     int index4 = MouseGcdGrid.COMPANION.unpackYawStep(val);
                     int index5 = MouseGcdGrid.COMPANION.unpackPitchStep(val);
                     Iterable intRange = new IntRange(-2, 2);
                     int index6 = 0;
                     Iterator it2 = intRange.iterator();

                     while (it2.hasNext()) {
                        int index7 = ((IntIterator)it2).nextInt();
                        int index8 = index7;
                        Iterable intRange2 = new IntRange(-2, 2);
                        int index9;
                        if (intRange2 instanceof Collection && ((Collection)intRange2).isEmpty()) {
                           index9 = 0;
                        } else {
                           int index10 = 0;
                           Iterator it3 = intRange2.iterator();

                           while (it3.hasNext()) {
                              int index11 = ((IntIterator)it3).nextInt();
                              if (set.contains(MouseGcdGrid.COMPANION.packStep(index4 + index8, index5 + index11))) {
                                 if (++index10 < 0) {
                                    CollectionsKt.throwCountOverflow();
                                 }
                              }
                           }

                           index9 = index10;
                        }

                        int index12 = index9;
                        index6 += index12;
                     }

                     int index13 = index6;

                     do {
                        Object item = it.next();
                        long val2 = ((Number)item).longValue();
                        int index14 = MouseGcdGrid.COMPANION.unpackYawStep(val2);
                        index6 = MouseGcdGrid.COMPANION.unpackPitchStep(val2);
                        Iterable intRange3 = new IntRange(-2, 2);
                        int index15 = 0;
                        Iterator it4 = intRange3.iterator();

                        while (it4.hasNext()) {
                           int index16 = ((IntIterator)it4).nextInt();
                           int index17 = index16;
                           Iterable intRange4 = new IntRange(-2, 2);
                           int index18;
                           if (intRange4 instanceof Collection && ((Collection)intRange4).isEmpty()) {
                              index18 = 0;
                           } else {
                              int index19 = 0;
                              Iterator it5 = intRange4.iterator();

                              while (it5.hasNext()) {
                                 int index20 = ((IntIterator)it5).nextInt();
                                 if (set.contains(MouseGcdGrid.COMPANION.packStep(index14 + index17, index6 + index20))) {
                                    if (++index19 < 0) {
                                       CollectionsKt.throwCountOverflow();
                                    }
                                 }
                              }

                              index18 = index19;
                           }

                           int index21 = index18;
                           index15 += index21;
                        }

                        if (index13 < index15) {
                           obj = item;
                           index13 = index15;
                        }
                     } while (it.hasNext());

                     sideArrows = obj;
                  }
               }

               Object val3 = (sideArrows);
               if ((java.lang.Long)(sideArrows) == null) {
                  return null;
               }

               long val4 = ((Long) val3);
               Rotation rotation4 = rotation3.copy(
                  (float)MouseGcdGrid.COMPANION.unpackYawStep(val4) * 0.25F, (float)MouseGcdGrid.COMPANION.unpackPitchStep(val4) * 0.25F
               );
               MouseGcdGrid mouseGcdGrid = MouseGcdGrid.Companion.forRotationDefault(MouseGcdGrid.COMPANION, null, 1, null);
               if (mouseGcdGrid != null) {
                  Rotation rotation5 = MouseGcdGrid.findNearestValidStepDefault(mouseGcdGrid, rotation4, 0, ((kotlin.jvm.functions.Function1) rotation -> ShootTargetsDeviceFeature.canPositionAlt(vec, list, bowStats, (Rotation) rotation)), 2, null);
                  if (rotation5 != null) {
                     return rotation5;
                  }
               }

               return rotation4;
            }
         }

         return null;
      }
   }

   public static final boolean canPositionDirect(Vec3 vec) {
      return true;
   }

   public static final boolean shouldTargetsDeviceActive() {
      return !INSTANCE.getEnabled();
   }

   public static final void handleTargetsDeviceDirect(int idx) {
      if (idx == currentCounter) {
         secondaryActive = false;
         INSTANCE.updateTargetsDeviceDirect();
      }
   }

   private Rotation resolveRotation(Vec3 vec, ShootTargetsDeviceFeature.WallDirection wallDirection2, int idx, BowStats bowStats) {
      List list = this.collectItems(wallDirection2, idx);
      ShootTargetsDeviceFeature.RowKey rowKey = new ShootTargetsDeviceFeature.RowKey(
         new Vec3i(MathKt.roundToInt(vec.x * (double)4), MathKt.roundToInt(vec.y * (double)4), MathKt.roundToInt(vec.z * (double)4)), wallDirection2, idx, list
      );
      Map map = cacheMap;
      Object obj = map.get(rowKey);
      Object item;
      if (obj == null) {
         Rotation rotation2 = INSTANCE.resolveRotation(vec, wallDirection2, idx, list, bowStats);
         map.put(rowKey, rotation2);
         item = rotation2;
      } else {
         item = obj;
      }

      return (Rotation)item;
   }

   private void updateTargetsDeviceDirect() {
      if (secondaryActive) {
         RotationController.INSTANCE.stopTask();
      }

      secondaryActive = false;
      primaryActive = false;
      activeTargetPos = null;
      rotation = null;
      int idx = currentCounter++;
   }

   public static final boolean canPositionAlt(Vec3 vec, List list, BowStats bowStats, Rotation rotation2) {
      return INSTANCE.canPosition(vec, rotation2, list, bowStats);
   }

   private int getMode() {
      return ((Number)modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   public static final void handleShootTargetsDeviceFeature(ShootTargetsDeviceFeature shootTargetsDeviceFeature, BlockPos pos, BlockState blockState) {
      shootTargetsDeviceFeature.matchesBlockPos(pos, blockState);
   }

   public static final boolean shouldTargetsDeviceNext() {
      return !INSTANCE.getEnabled();
   }

   private float resolveWallDirection(ShootTargetsDeviceFeature.WallDirection wallDirection2) {
      return Rotation.Companion.invokeWithDefaultsSecondary(
            Rotation.COMPANION,
            new Vec3((double)wallDirection2.getCounter() + 0.5, ((Number)ITEMS.get(1)).doubleValue() + 0.5, 50.0),
            null,
            2,
            null
         )
         .computeDistance(Rotation.COMPANION.getRotationSecondary());
   }

   public static final void handleTargetsDeviceFast(int idx) {
      if (idx == currentCounter) {
         secondaryActive = false;
      }
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   public final void onSend(PacketEvent.Send send) {
      if (!send.isCancelled()
         && MinecraftAccessor.getInstance().isSameThread()
         && this.shouldTargetsDeviceFast()
         && !active
         && this.hasTargetsDevice()
         && ShortbowEtherwarpSolver.COMPANION.isShortbow(MinecraftAccessor.getPlayer().getMainHandItem())
         && !this.shouldTargetsDeviceInternal()) {
         Packet packet = send.getPacket();
         Object rotation2;
         switch ((Object) (packet)) {
            case ServerboundUseItemPacket _ -> {
      if (((ServerboundUseItemPacket)packet).getHand() != InteractionHand.MAIN_HAND) {
                  return;
               }
      rotation2 = new Rotation(((ServerboundUseItemPacket)packet).getYRot(), ((ServerboundUseItemPacket)packet).getXRot());
            }
            case ServerboundSwingPacket _ -> {
      if (((ServerboundSwingPacket)packet).getHand() != InteractionHand.MAIN_HAND) {
                  return;
               }
      MixinLocalPlayer player = (MixinLocalPlayer)MinecraftAccessor.getPlayer();
      rotation2 = new Rotation(player.getYRotLast(), player.getXRotLast());
            }
            case null, default -> {
      return;
            }
         }

         Rotation rotation3 = ((Rotation) rotation2);
         Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
         Iterable iterable = ACTIVE_ITEMS;
         Iterator it = iterable.iterator();

         rotation2 = null;
         while (it.hasNext()) {

            Object obj = it.next();
            BlockPos pos = (BlockPos)obj;
            if (Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.EMERALD_BLOCK)
               && INSTANCE.canPosition(eyePosition, rotation3, pos)) {
               rotation2 = obj;
               break;
            }
         }

         Object pos2 = (rotation2);
         if ((BlockPos)(rotation2) != null) {
            BlockPos pos3 = ((BlockPos) pos2);
            targetPos = pos3;
            activeCooldownTimer.reset();
            cooldownTimer.reset();
            this.updateTargetsDeviceDirect();
         }
      }
   }

   private void handleItems(List list) {
      if (list.size() >= 2) {
         int idx = CollectionsKt.indexOf(list, count);
         if (currentActive && idx == CollectionsKt.getLastIndex(list)) {
            currentActive = false;
         } else if (!currentActive && idx <= 0) {
            currentActive = true;
         }

         count = (Integer)list.get(RangesKt.coerceIn(idx + (currentActive ? 1 : -1), 0, CollectionsKt.getLastIndex(list)));
      }
   }


   public static final boolean shouldTargetsDeviceFallback() {
      return !INSTANCE.getEnabled();
   }

   private boolean shouldTargetsDeviceInternal() {
      return Objects.equals(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem()), "TERMINATOR")
         && this.resolveShortbowSpec().getSideArrows() != null;
   }

   public static final class RowKey {
      public final Vec3i eye;
      public final ShootTargetsDeviceFeature.WallDirection gap;
      public final int row;
      public final List open;

      public RowKey(Vec3i eye2, ShootTargetsDeviceFeature.WallDirection gap2, int row2, List open2) {
         this.eye = eye2;
         this.gap = gap2;
         this.row = row2;
         this.open = open2;
      }

      @Override
      public String toString() {
         List open2 = this.open;
         int row2 = this.row;
         ShootTargetsDeviceFeature.WallDirection gap2 = this.gap;
         Vec3i eye2 = this.eye;
         return "RowKey(eye=" + eye2 + ", gap=" + gap2 + ", row=" + row2 + ", open=" + open2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.eye.hashCode();
         idx = idx * 31 + this.gap.hashCode();
         idx = idx * 31 + Integer.hashCode(this.row);
         return idx * 31 + this.open.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ShootTargetsDeviceFeature.RowKey)) {
            return false;
         } else {
            ShootTargetsDeviceFeature.RowKey rowKey = (ShootTargetsDeviceFeature.RowKey)other;
            if (!Objects.equals(this.eye, rowKey.eye)) {
               return false;
            } else if (this.gap != rowKey.gap) {
               return false;
            } else {
               return !(this.row != rowKey.row) && (Objects.equals(this.open, rowKey.open));
            }
         }
      }
   }

   public static enum WallDirection {
      EAST(67, 68),
      WEST(65, 64);

      public final int counter;
      public final int activeCounter;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

      public final ShootTargetsDeviceFeature.WallDirection getWallDirection() {
         return this == EAST ? WEST : EAST;
      }

      private WallDirection(int counter2, int activeCounter2) {
         this.counter = counter2;
         this.activeCounter = activeCounter2;
      }

      public final int getCounter() {
         return this.counter;
      }


      public final int getActiveCounter() {
         return this.activeCounter;
      }
   }


}
