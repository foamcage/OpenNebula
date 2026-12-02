package zip.nebula.client.feature.dungeonsolvers.terminal;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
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
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.InteractionResult;
public final class SimonSaysDeviceFeature implements FeatureBase {
   public static final SimonSaysDeviceFeature INSTANCE = new SimonSaysDeviceFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "auto", "getAuto()Z", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "mode", "getMode()I", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "autoStart", "getAutoStart()Z", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "startClicks", "getStartClicks()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "startDelay", "getStartDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "clickDelay", "getClickDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "reach", "getReach()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "firstColor", "getFirstColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "secondColor", "getSecondColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "otherColor", "getOtherColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "numbers", "getNumbers()Z", 0),
         new PropertyReference1Impl(SimonSaysDeviceFeature.class, "throughWalls", "getThroughWalls()Z", 0)
      };
   public static final SettingCategory simonSaysDeviceCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Simon Says Device", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Simon Says Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> SimonSaysDeviceFeature.handleSaysDevice(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto Simon Says", null, ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDeviceDirect), ((kotlin.jvm.functions.Function1) boolVal -> SimonSaysDeviceFeature.handleSaysDeviceNow(((java.lang.Boolean) boolVal).booleanValue())), 4, null
   );
   public static final DropdownSetting modeDelegate;
   public static final SliderSetting rotationSpeedSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.1, 3.0, 1, null, ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDevice), null, 324, null
   );
   public static final ToggleSetting autoStartSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Auto Start", "Starts on P3.", ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDeviceActive), null, 16, null
   );
   public static final SliderSetting startClicksSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 3, "Start Clicks", null, 1, 10, 0, null, ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDevicePass), null, 356, null
   );
   public static final SliderSetting startDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 150, "Start Click Delay", null, 50, 1000, 0, null, ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDeviceFallback), null, 356, null
   );
   public static final SliderSetting clickDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 200, "Click Delay", null, 50, 1000, 0, null, ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDeviceHelper), null, 356, null
   );
   public static final SliderSetting reachSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 4.5, "Reach", null, 2.0, 6.0, 1, null, ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDeviceStep), null, 324, null
   );
   public static final ColorSetting firstColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.GREEN, "First Button Color", null, ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDeviceNow), null, 20, null
   );
   public static final ColorSetting secondColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.YELLOW, "Second Button Color", null, ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDeviceLocal), null, 20, null
   );
   public static final ColorSetting otherColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.RED, "Other Button Color", null, ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDeviceCached), null, 20, null
   );
   public static final ToggleSetting numbersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Button Numbers", null, ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDeviceNext), null, 20, null
   );
   public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Render Through Walls", null, ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDeviceInternal), null, 20, null
   );
   public static final BlockPos ANCHOR_POS = new BlockPos(110, 121, 91);
   public static final Vec3 TARGET_POSITION = new Vec3(110.5, 121.5, 93.5);
   public static final List ITEMS;
   public static final Set TRACKED_SET;
   public static final List ACTIVE_ITEMS;
   public static final SimonSaysDeviceFeature.SimonSaysButtonTracker simonSaysButtonTracker;
   public static boolean active;
   public static boolean currentActive;
   public static boolean primaryActive;
   public static boolean secondaryActive;
   public static int counter;
   public static final CooldownTimer cooldownTimer;
   public static final CooldownTimer activeCooldownTimer;
   public static final CooldownTimer currentCooldownTimer;
   public static final CooldownTimer primaryCooldownTimer;
   public static BlockPos targetPos;
   public static boolean cachedActive;
   public static boolean nextActive;
   public static int activeCounter;

   private void resetSaysDevice() {
      ACTIVE_ITEMS.clear();
      simonSaysButtonTracker.resetSaysButton();
      active = false;
      currentActive = false;
      primaryCooldownTimer.reset();
   }

   private Number getStartDelay() {
      return (Number)startDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private boolean getAuto() {
      return (Boolean)autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean shouldSaysDevice() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || INSTANCE.getMode() != 0;
   }

   public static final Unit handleSaysDevice(boolean flag) {
      INSTANCE.updateSaysDevice();
      return Unit.INSTANCE;
   }

   public static final boolean shouldSaysDeviceNow() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldSaysDeviceSafe() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   public static final boolean shouldSaysDeviceDirect() {
      return !INSTANCE.getEnabled();
   }

   private boolean getThroughWalls() {
      return (Boolean)throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   private Number getRotationSpeed() {
      return (Number)rotationSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }


   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (!this.shouldSaysDeviceFast()) {
         this.updateSaysDevice();
      } else if (MinecraftAccessor.getLevel().getChunkSource().hasChunk(ANCHOR_POS.getX() >> 4, ANCHOR_POS.getZ() >> 4)) {
         if (DungeonDeviceDetector.canDungeonDeviceDetector(DungeonDeviceDetector.INSTANCE, TARGET_POSITION, null, 2, null)) {
            this.updateSaysDeviceSafe();
            secondaryActive = true;
            counter = 0;
            simonSaysButtonTracker.resetSaysButton();
         } else {
            if (counter > 0
               && (!this.getAuto() || !this.getAutoStart() || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow() || !this.hasBlockPos(ANCHOR_POS))) {
               counter = 0;
            }

            if (!this.getAuto() || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetector() || secondaryActive || !DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow()) {
               this.updateSaysDeviceSafe();
            }

            Iterable iterable = ITEMS;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = true;
            } else {
               Iterator it = iterable.iterator();

               flag = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  BlockPos pos = (BlockPos)obj;
                  if (!Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.STONE_BUTTON)) {
                     flag = false;
                     break;
                  }
               }
            }

            boolean matched = flag;
            this.updateSaysDeviceNow();
            if (currentActive
               && simonSaysButtonTracker.getCounter() > simonSaysButtonTracker.getActiveCounter()
               && CooldownTimer.hasElapsedWithDefaults(currentCooldownTimer, false, 1, null)) {
               simonSaysButtonTracker.updateSaysButton();
            }

            if (primaryActive
               && counter == 0
               && !matched
               && TRACKED_SET.isEmpty()
               && CooldownTimer.hasElapsedWithDefaults(primaryCooldownTimer, false, 1, null)) {
               this.updateSaysDeviceDirect();
            }
         }
      }
   }

   public final void updateSaysDevice() {
      this.updateSaysDeviceSafe();
      this.updateSaysDeviceDirect();
   }

   private void updateSaysDeviceNow() {
      if (!currentActive && counter <= 0 && !ACTIVE_ITEMS.isEmpty() && TRACKED_SET.isEmpty() && !secondaryActive) {
         Iterable iterable = ITEMS;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            label67: {
               for (Object item : iterable) {
                  BlockPos pos = (BlockPos)item;
                  if (!Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos).getBlock(), Blocks.STONE_BUTTON)) {
                     flag = true;
                     break label67;
                  }
               }

               flag = false;
            }
         }

         if (!flag) {
            simonSaysButtonTracker.setItems(SimonSaysDeviceFeature.SimonSaysSequenceUtil.collectItems(ACTIVE_ITEMS, active));
            currentActive = true;
            currentCooldownTimer.reset();
         }
      }
   }




   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.shouldSaysDeviceFast() && !secondaryActive) {
         List list = currentActive ? simonSaysButtonTracker.getItems() : SimonSaysDeviceFeature.SimonSaysSequenceUtil.collectItems(ACTIVE_ITEMS, active);
         int idx = currentActive ? simonSaysButtonTracker.getCounter() : 0;
         Iterable iterable = CollectionsKt.distinct(list);

         for (Object item : iterable) {
            BlockPos pos = (BlockPos)item;
            int index = list.indexOf(pos);

            Color color = switch (index) {
               case 0 -> INSTANCE.getFirstColor();
               case 1 -> INSTANCE.getSecondColor();
               default -> INSTANCE.getOtherColor();
            };
            AABB bounds = new AABB(
               (double)pos.getX() + 0.875,
               (double)pos.getY() + 0.375,
               (double)pos.getZ() + 0.3125,
               (double)pos.getX() + 1.0,
               (double)pos.getY() + 0.625,
               (double)pos.getZ() + 0.6875
            );
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               bounds,
               ColorUtil.withAlpha(color, 80),
               color,
               0.0,
               !INSTANCE.getThroughWalls(),
               !INSTANCE.getThroughWalls(),
               8,
               null
            );
            if (INSTANCE.getNumbers()) {
               Iterable indices = CollectionsKt.getIndices(list);
               Collection list2 = new ArrayList();

               for (Object item2 : indices) {
                  int index2 = ((Number)item2).intValue();
                  if (Objects.equals(list.get(index2), pos)) {
                     list2.add(item2);
                  }
               }

               String str = KotlinStringUtils.joinToString((List)list2, ", ", ((kotlin.jvm.functions.Function1) number -> SimonSaysDeviceFeature.formatCharSequence(idx, KotlinReflectBridge.unboxInt(number))));
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  WorldUtils.centerOf(pos).add(0.25, 0.3, 0.0),
                  Component.literal(str),
                  null,
                  !INSTANCE.getThroughWalls(),
                  0.0,
                  false,
                  0.0F,
                  null,
                  244,
                  null
               );
            }
         }
      }
   }

   private boolean shouldSaysDeviceFast() {
      return this.getEnabled() && DungeonDeviceDetector.INSTANCE.hasDeviceDetector();
   }

   public static final boolean shouldSaysDeviceCached() {
      return !INSTANCE.getEnabled();
   }

   private void updateSaysDeviceSafe() {
      if (nextActive) {
         RotationController.INSTANCE.stopTask();
      }

      nextActive = false;
      cachedActive = false;
      targetPos = null;
      int idx = activeCounter++;
   }

   private Color getOtherColor() {
      return (Color)otherColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   public final void onSend(PacketEvent.Send send) {
      if (!send.isCancelled() && MinecraftAccessor.getInstance().isSameThread() && this.shouldSaysDeviceFast() && !secondaryActive) {
         Packet packet = send.getPacket();
         BlockPos pos;
         switch ((Object) (packet)) {
            case ServerboundUseItemOnPacket _ -> {
      pos = ((ServerboundUseItemOnPacket)packet).getHitResult().getBlockPos();
            }
            case ServerboundPlayerActionPacket _ -> {
      if (((ServerboundPlayerActionPacket)packet).getAction() != Action.START_DESTROY_BLOCK) {
                  return;
               }
      pos = ((ServerboundPlayerActionPacket)packet).getPos();
            }
            case null, default -> {
      return;
            }
         }

         BlockPos pos2 = pos;
         if (ITEMS.contains(pos2) && Objects.equals(MinecraftAccessor.getLevel().getBlockState(pos2).getBlock(), Blocks.STONE_BUTTON)) {
            this.updateSaysDeviceNow();
            if (currentActive && simonSaysButtonTracker.canSaysButton(pos2)) {
               currentCooldownTimer.reset();
               cooldownTimer.reset();
            }
         }
      }
   }

   private boolean getAutoStart() {
      return (Boolean)autoStartSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   @Subscribe
   public final void onPre(HandleKeybindsEvent.Pre pre) {
      if (this.shouldSaysDeviceFast() && this.getAuto() && DungeonDeviceDetector.INSTANCE.shouldDeviceDetector() && !secondaryActive && DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow()) {
         if (counter > 0 || !primaryActive && this.getAutoStart()) {
            if (!this.hasBlockPos(ANCHOR_POS)) {
               counter = 0;
               this.updateSaysDeviceSafe();
            } else if (Objects.equals(MinecraftAccessor.getLevel().getBlockState(ANCHOR_POS).getBlock(), Blocks.STONE_BUTTON)) {
               BlockHitResult blockHitResult = this.resolveBlockHitResult(ANCHOR_POS);
               if (blockHitResult != null) {
                  BlockHitResult blockHitResult2 = blockHitResult;
                  activeCooldownTimer.setBaseDuration(DurationKt.toDuration(this.getStartDelay().longValue(), DurationUnit.MILLISECONDS));
                  if (counter <= 0 || CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null)) {
                     if (counter == 0) {
                        this.updateSaysDeviceDirect();
                        primaryActive = true;
                        counter = this.getStartClicks().intValue();
                     }

                     if (PlayerInteractionUtil.interactBlockDefault(blockHitResult2, null, 2, null) instanceof Success) {
                        int idx = counter;
                        counter = idx + -1;
                        activeCooldownTimer.reset();
                        primaryCooldownTimer.reset();
                     }
                  }
               }
            }
         } else if (currentActive) {
            BlockPos saysButton = (BlockPos)simonSaysButtonTracker.getSaysButton();
            if (saysButton != null) {
               BlockPos pos = saysButton;
               BlockState blockState = MinecraftAccessor.getLevel().getBlockState(pos);
               if (Objects.equals(blockState.getBlock(), Blocks.STONE_BUTTON) && !(Boolean)blockState.getValue(ButtonBlock.POWERED)) {
                  BlockHitResult blockHitResult3 = this.resolveBlockHitResult(pos);
                  if (blockHitResult3 != null) {
                     BlockHitResult blockHitResult4 = blockHitResult3;
                     cooldownTimer.setBaseDuration(DurationKt.toDuration(this.getClickDelay().longValue(), DurationUnit.MILLISECONDS));
                     if (CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
                        if (PlayerInteractionUtil.interactBlockDefault(blockHitResult4, null, 2, null) instanceof Success) {
                           cooldownTimer.reset();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static final Unit handleSaysDeviceAlt(int idx) {
      INSTANCE.updateSaysDevice();
      return Unit.INSTANCE;
   }

   public static final Unit handleSaysDeviceNow(boolean flag) {
      INSTANCE.updateSaysDevice();
      return Unit.INSTANCE;
   }

   private Number getStartClicks() {
      return (Number)startClicksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }


   public static final boolean shouldSaysDeviceActive() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   public static final boolean shouldSaysDeviceNext() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldSaysDeviceFallback() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || !INSTANCE.getAutoStart();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return simonSaysDeviceCategory;
   }


   private boolean getNumbers() {
      return (Boolean)numbersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   public static final void handleSaysDeviceNowAlt(int idx) {
      if (idx == activeCounter) {
         nextActive = false;
         INSTANCE.updateSaysDeviceSafe();
      }
   }




   private Color getSecondColor() {
      return (Color)secondColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static final boolean shouldSaysDeviceInternal() {
      return !INSTANCE.getEnabled();
   }





   private void handleBlockPos(BlockPos pos, BlockState blockState) {
      if (Objects.equals(pos, ANCHOR_POS)) {
         if (Objects.equals(blockState.getBlock(), Blocks.STONE_BUTTON) && (Boolean)blockState.getValue(ButtonBlock.POWERED)) {
            if (counter == 0 && (!primaryActive || currentActive || secondaryActive)) {
               this.updateSaysDeviceDirect();
            }

            primaryActive = true;
            primaryCooldownTimer.reset();
         }
      } else {
         int y = pos.getY();
         if ((120 <= y) && (y < 124)) {
            y = pos.getZ();
            if ((92 <= y) && (y < 96)) {
               if (pos.getX() == 111) {
                  if (Objects.equals(blockState.getBlock(), Blocks.SEA_LANTERN)) {
                     if (TRACKED_SET.add(pos.immutable())) {
                        if (currentActive) {
                           this.resetSaysDevice();
                        }

                        ACTIVE_ITEMS.add(pos.west());
                        primaryActive = true;
                        primaryCooldownTimer.reset();
                     }
                  } else {
                     TRACKED_SET.remove(pos);
                  }

                  return;
               }

               if (pos.getX() != 110) {
                  return;
               }

               if (blockState.isAir() && currentActive) {
                  this.resetSaysDevice();
               }

               boolean flag = Objects.equals(blockState.getBlock(), Blocks.STONE_BUTTON) && (Boolean)blockState.getValue(ButtonBlock.POWERED);
               int activeCounter2 = simonSaysButtonTracker.getActiveCounter();
               simonSaysButtonTracker.recordSaysButton(pos.immutable(), flag);
               if (simonSaysButtonTracker.getActiveCounter() > activeCounter2) {
                  currentCooldownTimer.reset();
                  cooldownTimer.reset();
               }

               return;
            }
         }
      }
   }



   private Number getClickDelay() {
      return (Number)clickDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public static final CharSequence formatCharSequence(int idx, int index) {
      return String.valueOf(idx + index + 1);
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateSaysDevice();
   }

   static {
FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Legit", "Silent"};
      modeDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Auto Mode", null, strs, ((kotlin.jvm.functions.Function0) SimonSaysDeviceFeature::shouldSaysDeviceSafe), ((kotlin.jvm.functions.Function1) number -> SimonSaysDeviceFeature.handleSaysDeviceAlt(KotlinReflectBridge.unboxInt(number))), 4, null
      );
      Iterable intRange = new IntRange(120, 123);
      Collection list = new ArrayList();
      Iterator it = intRange.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         int index = idx;
         Iterable intRange2 = new IntRange(92, 95);
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange2, 10));
         Iterator it2 = intRange2.iterator();

         while (it2.hasNext()) {
            int offset = ((IntIterator)it2).nextInt();
            list2.add(new BlockPos(110, index, offset));
         }

         Iterable iterable = (List)list2;
         CollectionsKt.addAll(list, iterable);
      }

      ITEMS = (List)list;
      TRACKED_SET = new LinkedHashSet();
      ACTIVE_ITEMS = new ArrayList();
      simonSaysButtonTracker = new SimonSaysDeviceFeature.SimonSaysButtonTracker();
      active = true;
      cooldownTimer = new CooldownTimer(DurationKt.toDuration(200, DurationUnit.MILLISECONDS));
      activeCooldownTimer = new CooldownTimer(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
      currentCooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
      primaryCooldownTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
   }

   public static final boolean shouldSaysDeviceLocal() {
      return !INSTANCE.getEnabled();
   }

   private boolean hasBlockPos(BlockPos pos) {
      return DungeonDeviceDetector.INSTANCE.computeBlockHitResult(pos, 0, this.getReach().doubleValue()) != null;
   }

   public static final boolean shouldSaysDeviceHelper() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   private BlockHitResult resolveBlockHitResult(BlockPos pos) {
      if (this.getMode() != 0) {
         return DungeonDeviceDetector.INSTANCE.computeBlockHitResult(pos, 0, this.getReach().doubleValue());
      } else {
         Rotation rotation = Rotation.Companion.applyWithDefaults(
            Rotation.COMPANION, pos, this.getReach().doubleValue(), null, false, false, false, false, false, true, false, null, 1788, null
         );
         if (rotation == null) {
            this.updateSaysDeviceSafe();
            return null;
         } else {
            Rotation rotation2 = rotation;
            if (!this.canBlockPos(pos, rotation2)) {
               return null;
            } else {
               BlockHitResult blockHitResult = DungeonDeviceDetector.INSTANCE.computeBlockHitResult(pos, 1, this.getReach().doubleValue());
               if (blockHitResult == null) {
                  this.updateSaysDeviceSafe();
               }

               return blockHitResult;
            }
         }
      }
   }

   private int getMode() {
      return ((Number)modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   public static final void handleSimonSaysDeviceFeature(SimonSaysDeviceFeature simonSaysDeviceFeature, BlockPos pos, BlockState blockState) {
      simonSaysDeviceFeature.handleBlockPos(pos, blockState);
   }

   private Number getReach() {
      return (Number)reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private boolean canBlockPos(BlockPos pos, Rotation rotation) {
      if (!Objects.equals(targetPos, pos)) {
         this.updateSaysDeviceSafe();
         targetPos = pos;
      }

      if (cachedActive) {
         return true;
      } else if (RotationController.INSTANCE.isRunning() && !nextActive) {
         return false;
      } else {
         int idx = activeCounter;
         nextActive = true;
         RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ExactAim(rotation),
            new AimSettings(this.getRotationSpeed().doubleValue() * 0.3, false, ((Runnable) () -> SimonSaysDeviceFeature.handleSaysDeviceNowAlt(idx)), ((Runnable) () -> SimonSaysDeviceFeature.handleSaysDeviceSafe(idx))),
            false,
            4,
            null
         );
         return false;
      }
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      if (this.shouldSaysDeviceFast()) {
         Packet packet = post.getPacket();
         switch ((Object) (packet)) {
            case ClientboundBlockUpdatePacket _ -> {
      this.handleBlockPos(((ClientboundBlockUpdatePacket)packet).getPos(), ((ClientboundBlockUpdatePacket)packet).getBlockState());
            }
            case ClientboundSectionBlocksUpdatePacket _ -> {
      ((ClientboundSectionBlocksUpdatePacket)packet).runUpdates(((java.util.function.BiConsumer) (pos, blockState) -> SimonSaysDeviceFeature.handleSimonSaysDeviceFeature(this, (BlockPos) pos, (BlockState) blockState)));
            }
            case null, default -> {}
         }

         this.updateSaysDeviceNow();
      }
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private void updateSaysDeviceDirect() {
      this.resetSaysDevice();
      active = true;
      primaryActive = false;
      secondaryActive = false;
      counter = 0;
      TRACKED_SET.clear();
      cooldownTimer.reset();
      activeCooldownTimer.reset();
      currentCooldownTimer.reset();
   }

   private Color getFirstColor() {
      return (Color)firstColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public static final boolean shouldSaysDeviceStep() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   public static final boolean shouldSaysDevicePass() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto() || !INSTANCE.getAutoStart();
   }


   public static final void handleSaysDeviceSafe(int idx) {
      if (idx == activeCounter) {
         cachedActive = true;
         nextActive = false;
      }
   }

   public final static class SimonSaysSequenceUtil {
      public static final List collectItems(List list, boolean flag) {
         if (!flag) {
            return CollectionsKt.toList(list);
         } else {
            int count = list.size();
            int idx = count == 0
               ? 0
               : (count == 1 ? 1 : (((2 <= count) && (count < 4)) ? 2 : (((4 <= count) && (count < 7)) ? 3 : (((7 <= count) && (count < 10)) ? 4 : 5))));
            return CollectionsKt.takeLast(list, idx);
         }
      }
   }

   public final static class SimonSaysButtonTracker {
      public List items = CollectionsKt.emptyList();
      public final Set trackedSet = new LinkedHashSet();
      public final List activeItems = new ArrayList();
      public int counter;
      public int activeCounter;

      public final int getCounter() {
         return this.counter;
      }

      public final int getActiveCounter() {
         return this.activeCounter;
      }

      public final void recordSaysButton(Object obj, boolean flag) {
         if (flag) {
            if (this.trackedSet.add(obj)) {
               this.activeItems.add(obj);
            }
         } else {
            this.trackedSet.remove(obj);
         }

         this.updateSaysButtonNow();
      }

      public final void updateSaysButton() {
         this.counter = this.activeCounter;
      }

      public final boolean canSaysButton(Object obj) {
         if (!Objects.equals(this.getSaysButton(), obj)) {
            return false;
         } else {
            int idx = this.counter++;
            return true;
         }
      }

      public final List getItems() {
         return CollectionsKt.drop(this.items, this.counter);
      }

      public final void resetSaysButton() {
         this.items = CollectionsKt.emptyList();
         this.trackedSet.clear();
         this.activeItems.clear();
         this.counter = 0;
         this.activeCounter = 0;
      }

      private void updateSaysButtonNow() {
         if (!this.items.isEmpty()) {
            for (Object item : this.activeItems) {
               Iterable iterable = RangesKt.until(this.activeCounter, this.items.size());
               Iterator it = iterable.iterator();

               Object obj;
               obj = null;
               while (it.hasNext()) {

                  Object item2 = it.next();
                  int idx = ((Number)item2).intValue();
                  if (Objects.equals(this.items.get(idx), item)) {
                     obj = (Integer)item2;
                     break;
                  }
               }

               if (obj != null) {
                  int index = ((Number)(obj)).intValue();
                  this.activeCounter = index + 1;
                  this.counter = Math.max(this.counter, this.activeCounter);
               }
            }

            this.activeItems.clear();
         }
      }

      public final Object getSaysButton() {
         return CollectionsKt.getOrNull(this.items, this.counter);
      }

      public final void setItems(List list) {
         this.items = CollectionsKt.toList(list);
         this.counter = 0;
         this.activeCounter = 0;
         this.updateSaysButtonNow();
      }
   }
}
