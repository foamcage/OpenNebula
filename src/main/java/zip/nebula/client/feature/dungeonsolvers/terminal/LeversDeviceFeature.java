package zip.nebula.client.feature.dungeonsolvers.terminal;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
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
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.world.BlockQueryUtil;
import net.minecraft.world.InteractionResult;
public final class LeversDeviceFeature implements FeatureBase {
   public static final LeversDeviceFeature INSTANCE = new LeversDeviceFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(LeversDeviceFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(LeversDeviceFeature.class, "auto", "getAuto()Z", 0),
         new PropertyReference1Impl(LeversDeviceFeature.class, "mode", "getMode()I", 0),
         new PropertyReference1Impl(LeversDeviceFeature.class, "reach", "getReach()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(LeversDeviceFeature.class, "delay", "getDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(LeversDeviceFeature.class, "color", "getColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(LeversDeviceFeature.class, "throughWalls", "getThroughWalls()Z", 0)
      };
   public static final SettingCategory leversDeviceCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Levers Device", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Levers Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> LeversDeviceFeature.handleLeversDeviceNow(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto Levers", null, ((kotlin.jvm.functions.Function0) LeversDeviceFeature::shouldLeversDeviceActive), ((kotlin.jvm.functions.Function1) boolVal -> LeversDeviceFeature.handleLeversDevice(((java.lang.Boolean) boolVal).booleanValue())), 4, null
   );
   public static final DropdownSetting modeDelegate;
   public static final SliderSetting reachSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 4.5, "Reach", null, 2.0, 6.0, 1, null, ((kotlin.jvm.functions.Function0) LeversDeviceFeature::shouldLeversDeviceNow), null, 324, null
   );
   public static final SliderSetting delaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 150, "Click Delay", null, 50, 1000, 0, null, ((kotlin.jvm.functions.Function0) LeversDeviceFeature::shouldLeversDeviceSafe), null, 356, null
   );
   public static final ColorSetting colorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.GREEN, "Lever Color", null, ((kotlin.jvm.functions.Function0) LeversDeviceFeature::shouldLeversDeviceCached), null, 20, null
   );
   public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Render Through Walls", null, ((kotlin.jvm.functions.Function0) LeversDeviceFeature::shouldLeversDevice), null, 20, null
   );
   public static final List ITEMS;
   public static final Set TRACKED_SET = SequencesKt.toSet(BlockQueryUtil.boxPositions(new BlockPos(62, 136, 142), new BlockPos(58, 133, 142)));
   public static final Vec3 TARGET_POSITION = new Vec3(60.5, 134.5, 142.5);
   public static final Map ENTRIES_BY_KEY = new LinkedHashMap();
   public static final Map ACTIVE_ENTRIES_BY_KEY = new LinkedHashMap();
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
   public static boolean active;

   public static final Unit handleLeversDevice(boolean flag) {
      INSTANCE.resetLeversDevice();
      return Unit.INSTANCE;
   }

   public static final Unit handleLeversDeviceNow(boolean flag) {
      INSTANCE.resetLeversDevice();
      return Unit.INSTANCE;
   }

   public static final boolean shouldLeversDevice() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   public final void onSend(PacketEvent.Send send) {
      if (!send.isCancelled() && MinecraftAccessor.getInstance().isSameThread() && this.shouldLeversDeviceFast() && !active) {
         Packet packet = send.getPacket();
         if (packet instanceof ServerboundUseItemOnPacket) {
            BlockHitResult hitResult = (packet instanceof ServerboundUseItemOnPacket ? (ServerboundUseItemOnPacket)packet : null).getHitResult();
            if (hitResult != null) {
               BlockPos blockPos = hitResult.getBlockPos();
               if (blockPos != null) {
                  BlockPos pos = blockPos;
                  if (!TRACKED_SET.contains(pos)) {
                     return;
                  }

                  BlockState blockState = MinecraftAccessor.getLevel().getBlockState(pos);
                  if (!Objects.equals(blockState.getBlock(), Blocks.LEVER)) {
                     return;
                  }

                  Boolean boolVal = this.canBlockPos(pos);
                  boolean flag = boolVal != null ? boolVal : (Boolean)blockState.getValue(LeverBlock.POWERED);
                  ACTIVE_ENTRIES_BY_KEY.put(pos.immutable(), new LeversDeviceFeature.PendingClick(!flag));
                  timeoutTimer.reset();
                  return;
               }
            }
         }
      }
   }

   @Subscribe
   public final void onPost(PacketProcessEvent.Post post) {
      if (this.shouldLeversDeviceFast()) {
         Packet packet = post.getPacket();
         switch ((Object) (packet)) {
            case ClientboundBlockUpdatePacket _ -> {
      this.matchesBlockPos(((ClientboundBlockUpdatePacket)packet).getPos(), ((ClientboundBlockUpdatePacket)packet).getBlockState());
            }
            case ClientboundSectionBlocksUpdatePacket _ -> {
      ((ClientboundSectionBlocksUpdatePacket)packet).runUpdates(((java.util.function.BiConsumer) (pos, blockState) -> LeversDeviceFeature.handleLeversDeviceFeature(this, (BlockPos) pos, (BlockState) blockState)));
            }
            case null, default -> {}
         }
      }
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.shouldLeversDeviceFast() && !active) {
         Iterable iterable = this.collectItems();

         for (Object item : iterable) {
            BlockPos pos = (BlockPos)item;
            DungeonDeviceDetector.INSTANCE.handleRenderDEvent(render3DEvent, pos, INSTANCE.getColor(), !INSTANCE.getThroughWalls());
         }

         iterable = TRACKED_SET;

         for (Object item2 : iterable) {
            BlockPos pos2 = (BlockPos)item2;
            if (Objects.equals(INSTANCE.canBlockPos(pos2), true) && !ITEMS.contains(pos2)) {
               DungeonDeviceDetector.INSTANCE.handleRenderDEvent(render3DEvent, pos2, Color.RED, !INSTANCE.getThroughWalls());
            }
         }
      }
   }

   private Number getReach() {
      return (Number)reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }



   private void matchesBlockPos(BlockPos pos, BlockState blockState) {
      if (TRACKED_SET.contains(pos)) {
         if (!Objects.equals(blockState.getBlock(), Blocks.LEVER)) {
            ENTRIES_BY_KEY.remove(pos);
            ACTIVE_ENTRIES_BY_KEY.remove(pos);
         } else {
            boolean value = (Boolean)blockState.getValue(LeverBlock.POWERED);
            ENTRIES_BY_KEY.put(pos.immutable(), value);
            LeversDeviceFeature.PendingClick pendingClick = (LeversDeviceFeature.PendingClick)ACTIVE_ENTRIES_BY_KEY.get(pos);
            if ((pendingClick != null) && (pendingClick.isPowered() == value)) {
               ACTIVE_ENTRIES_BY_KEY.remove(pos);
            }
         }
      }
   }



   public static final boolean shouldLeversDeviceNow() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   public static final boolean shouldLeversDeviceSafe() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   private Boolean canBlockPos(BlockPos pos) {
      LeversDeviceFeature.PendingClick pendingClick = (LeversDeviceFeature.PendingClick)ACTIVE_ENTRIES_BY_KEY.get(pos);
      return pendingClick != null ? pendingClick.isPowered() : (Boolean)ENTRIES_BY_KEY.get(pos);
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private Number getDelay() {
      return (Number)delaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private Color getColor() {
      return (Color)colorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private List collectItems() {
      Iterable iterable = ITEMS;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         BlockPos pos = (BlockPos)item;
         if (Objects.equals(INSTANCE.canBlockPos(pos), false)) {
            list.add(item);
         }
      }

      return (List)list;
   }


   @Override
   public SettingCategory getSettingCategory() {
      return leversDeviceCategory;
   }


   private boolean getAuto() {
      return (Boolean)autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }










   public static final boolean shouldLeversDeviceDirect() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   public final void resetLeversDevice() {
      ENTRIES_BY_KEY.clear();
      ACTIVE_ENTRIES_BY_KEY.clear();
      active = false;
      timeoutTimer.reset();
   }

   static {
FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Aura", "Triggerbot"};
      modeDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Auto Mode", null, strs, ((kotlin.jvm.functions.Function0) LeversDeviceFeature::shouldLeversDeviceDirect), ((kotlin.jvm.functions.Function1) number -> LeversDeviceFeature.handleLeversDeviceAlt(KotlinReflectBridge.unboxInt(number))), 4, null
      );
      BlockPos[] posArr = new BlockPos[]{
         new BlockPos(58, 133, 142),
         new BlockPos(58, 136, 142),
         new BlockPos(62, 136, 142),
         new BlockPos(60, 135, 142),
         new BlockPos(60, 134, 142),
         new BlockPos(62, 133, 142)
      };
      ITEMS = CollectionsKt.listOf(posArr);
   }

   private boolean getThroughWalls() {
      return (Boolean)throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public static final void handleLeversDeviceFeature(LeversDeviceFeature leversDeviceFeature, BlockPos pos, BlockState blockState) {
      leversDeviceFeature.matchesBlockPos(pos, blockState);
   }

   private boolean shouldLeversDeviceFast() {
      return this.getEnabled() && DungeonDeviceDetector.INSTANCE.hasDeviceDetector();
   }

   public static final boolean shouldLeversDeviceCached() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.resetLeversDevice();
   }

   public static final Unit handleLeversDeviceAlt(int idx) {
      INSTANCE.resetLeversDevice();
      return Unit.INSTANCE;
   }

   public static final boolean shouldLeversDeviceActive() {
      return !INSTANCE.getEnabled();
   }

   private int getMode() {
      return ((Number)modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }


   public static final boolean canEntry(Entry entry) {
      return CooldownTimer.hasElapsedWithDefaults(((LeversDeviceFeature.PendingClick)entry.getValue()).getTimer(), false, 1, null);
   }

   @Subscribe
   public final void onPre(HandleKeybindsEvent.Pre pre) {
      if (this.shouldLeversDeviceFast() && this.getAuto() && !active && DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow()) {
         timeoutTimer.setBaseDuration(DurationKt.toDuration(this.getDelay().longValue(), DurationUnit.MILLISECONDS));
         if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
            List list = this.collectItems();
            if (DungeonDeviceDetector.INSTANCE.shouldDeviceDetector() || list.size() > 1) {
               for (BlockPos pos : ((Iterable<BlockPos>)(list))) {
                  if (!ACTIVE_ENTRIES_BY_KEY.containsKey(pos)) {
                     BlockHitResult blockHitResult = DungeonDeviceDetector.INSTANCE.computeBlockHitResult(pos, this.getMode(), this.getReach().doubleValue());
                     if (blockHitResult != null) {
                        BlockHitResult blockHitResult2 = blockHitResult;
                        if (PlayerInteractionUtil.interactBlockDefault(blockHitResult2, null, 2, null) instanceof Success) {
                           timeoutTimer.reset();
                        }

                        return;
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (!this.shouldLeversDeviceFast()) {
         this.resetLeversDevice();
      } else if (MinecraftAccessor.getLevel()
         .getChunkSource()
         .hasChunk(((BlockPos)CollectionsKt.first(ITEMS)).getX() >> 4, ((BlockPos)CollectionsKt.first(ITEMS)).getZ() >> 4)) {
         if (DungeonDeviceDetector.canDungeonDeviceDetector(DungeonDeviceDetector.INSTANCE, TARGET_POSITION, null, 2, null)) {
            active = true;
         }

         final kotlin.jvm.functions.Function1 captured1 = entry -> LeversDeviceFeature.canEntry((java.util.Map.Entry) entry);
         ACTIVE_ENTRIES_BY_KEY.entrySet().removeIf(((java.util.function.Predicate) arg -> LeversDeviceFeature.dispatchHandlerCallback(captured1, arg)));

         for (BlockPos pos : ((Iterable<BlockPos>)(TRACKED_SET))) {
            if (!ENTRIES_BY_KEY.containsKey(pos)) {
               this.matchesBlockPos(pos, MinecraftAccessor.getLevel().getBlockState(pos));
            }
         }
      }
   }

   public static final class PendingClick {
      public final boolean powered;
      public final CooldownTimer timer;

      public PendingClick(boolean powered2, CooldownTimer timer2) {
         this.powered = powered2;
         this.timer = timer2;
      }

      public PendingClick(boolean flag, CooldownTimer cooldownTimer, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            cooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
         }

         this(flag, cooldownTimer);
      }

      public final boolean isPowered() {
         return this.powered;
      }

      public final CooldownTimer getTimer() {
         return this.timer;
      }

      @Override
      public String toString() {
         return "PendingClick(powered=" + this.powered + ", timer=" + this.timer + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.powered);
         return idx * 31 + this.timer.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof LeversDeviceFeature.PendingClick)) {
            return false;
         } else {
            LeversDeviceFeature.PendingClick pendingClick = (LeversDeviceFeature.PendingClick)other;
            return !(this.powered != pendingClick.powered) && (Objects.equals(this.timer, pendingClick.timer));
         }
      }
   
      public PendingClick(boolean flag) {
         this(flag, (CooldownTimer) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
}
