package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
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
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.render.WorldRender3D;
import net.minecraft.world.InteractionResult;
public final class ArrowAlignDeviceFeature implements FeatureBase {
   public static final ArrowAlignDeviceFeature INSTANCE = new ArrowAlignDeviceFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory arrowAlignDeviceCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Arrow Align Device", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Arrow Align Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> ArrowAlignDeviceFeature.handleAlignDeviceNow(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final ToggleSetting blockWrongClicksSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Block Wrong Clicks", "Sneak to bypass.", ((kotlin.jvm.functions.Function0) ArrowAlignDeviceFeature::shouldAlignDeviceSafe), null, 16, null
   );
   public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto Arrow Align", null, ((kotlin.jvm.functions.Function0) ArrowAlignDeviceFeature::shouldAlignDeviceFast), ((kotlin.jvm.functions.Function1) boolVal -> ArrowAlignDeviceFeature.handleAlignDeviceAlt(((java.lang.Boolean) boolVal).booleanValue())), 4, null
   );
   public static final DropdownSetting modeDelegate;
   public static final SliderSetting reachSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 4.5, "Reach", null, 2.0, 6.0, 1, null, ((kotlin.jvm.functions.Function0) ArrowAlignDeviceFeature::shouldAlignDeviceCached), null, 324, null
   );
   public static final SliderSetting delaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 150, "Click Delay", null, 50, 1000, 0, null, ((kotlin.jvm.functions.Function0) ArrowAlignDeviceFeature::shouldAlignDevice), null, 356, null
   );
   public static final ToggleSetting depthSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Depth Check", null, ((kotlin.jvm.functions.Function0) ArrowAlignDeviceFeature::shouldAlignDeviceDirect), null, 20, null
   );
   public static final ArrowAlignDeviceFeature.TrackedFrame[] trackedFrameArray = new ArrowAlignDeviceFeature.TrackedFrame[25];
   public static final AABB REGION_BOUNDS = new AABB(-2.1, 120.0, 75.0, -0.9, 125.0, 80.0);
   public static final Vec3 TARGET_POSITION = new Vec3(0.5, 122.0, 77.5);
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
   public static List items;
   public static boolean active;

   @Subscribe
   private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      if (!startUseItem.isCancelled() && this.shouldAlignDeviceNow() && this.shouldAlignDeviceActive()) {
         HitResult hitResult = startUseItem.getHitResult();
         Entity entity = hitResult instanceof EntityHitResult
            ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
            : null;
         if (entity instanceof ItemFrame) {
            ItemFrame itemFrame = (entity instanceof ItemFrame ? (ItemFrame)entity : null);
            if (itemFrame.isAlive() && !itemFrame.isRemoved() && Objects.equals(itemFrame.getItem().getItem(), Items.ARROW)) {
               Integer intVal = this.resolveBlockPos(itemFrame.blockPosition());
               if (intVal != null) {
                  int idx = intVal;
                  ArrowAlignDeviceFeature.TrackedFrame trackedFrame = trackedFrameArray[idx];
                  if (trackedFrameArray[idx] != null) {
                     ArrowAlignDeviceFeature.TrackedFrame trackedFrame2 = trackedFrame;
                     ArrowAlignDeviceFeature.TrackedFrame trackedFrame3 = trackedFrame2.getItemFrame() == itemFrame ? trackedFrame2 : null;
                     if (trackedFrame3 != null) {
                        ArrowAlignDeviceFeature.TrackedFrame trackedFrame4 = trackedFrame3;
                        if (items != null) {
                           int index = ((Number)items.get(idx)).intValue();
                           if (index < 0) {
                              return;
                           }

                           trackedFrame4.updateTrackedFrame();
                           if (ArrowAlignDeviceFeature.ArrowAlignSolver.INSTANCE.resolveArrowAlign(trackedFrame4.getTrackedFrame(), index) == 0) {
                              startUseItem.cancel();
                           }

                           return;
                        }

                        return;
                     }
                  }
               }
            }
         }
      }
   }

   public static final Unit handleAlignDevice(int idx) {
      INSTANCE.updateAlignDeviceNow();
      return Unit.INSTANCE;
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   private void onSend(PacketEvent.Send send) {
      if (!send.isCancelled() && MinecraftAccessor.getInstance().isSameThread() && this.shouldAlignDeviceNow()) {
         Packet packet = send.getPacket();
         if (packet instanceof ServerboundInteractPacket) {
            ServerboundInteractPacket serverboundInteractPacket = (packet instanceof ServerboundInteractPacket ? (ServerboundInteractPacket)packet : null);
            Entity entity = MinecraftAccessor.getLevel().getEntity(serverboundInteractPacket.entityId());
            ItemFrame itemFrame = entity instanceof ItemFrame ? (ItemFrame)entity : null;
            if (entity instanceof ItemFrame) {
               ItemFrame itemFrame2 = itemFrame;
               if (itemFrame2.isAlive() && !itemFrame2.isRemoved() && Objects.equals(itemFrame2.getItem().getItem(), Items.ARROW)) {
                  Integer intVal = this.resolveBlockPos(itemFrame2.blockPosition());
                  if (intVal != null) {
                     int idx = intVal;
                     ArrowAlignDeviceFeature.TrackedFrame trackedFrame = trackedFrameArray[idx];
                     if (trackedFrameArray[idx] != null) {
                        ArrowAlignDeviceFeature.TrackedFrame trackedFrame2 = trackedFrame;
                        ArrowAlignDeviceFeature.TrackedFrame trackedFrame3 = trackedFrame2.getItemFrame() == itemFrame2 ? trackedFrame2 : null;
                        if (trackedFrame3 != null) {
                           ArrowAlignDeviceFeature.TrackedFrame trackedFrame4 = trackedFrame3;
                           if (items != null) {
                              int index = ((Number)items.get(idx)).intValue();
                              if (index < 0) {
                                 return;
                              }

                              trackedFrame4.updateTrackedFrame();
                              trackedFrame4.getArrowAlignCellState().updateCellState();
                              trackedFrame4.setCooldownTimer(new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS)));
                              return;
                           }

                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static final boolean shouldAlignDevice() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   private Integer resolveBlockPos(BlockPos pos) {
      if (pos.getX() == -2) {
         int y = pos.getY();
         if ((120 <= y) && (y < 125)) {
            y = pos.getZ();
            if ((75 <= y) && (y < 80)) {
               return pos.getY() - 120 + (pos.getZ() - 75) * 5;
            }
         }
      }

      return null;
   }

   private boolean shouldAlignDeviceNow() {
      return this.getEnabled() && DungeonDeviceDetector.INSTANCE.hasDeviceDetector();
   }

   public static final boolean shouldAlignDeviceSafe() {
      return !INSTANCE.getEnabled();
   }



   public static final Unit handleAlignDeviceAlt(boolean flag) {
      INSTANCE.updateAlignDeviceNow();
      return Unit.INSTANCE;
   }



   public static final boolean shouldAlignDeviceDirect() {
      return !INSTANCE.getEnabled();
   }

   public static final Unit handleAlignDeviceNow(boolean flag) {
      INSTANCE.updateAlignDeviceNow();
      return Unit.INSTANCE;
   }

   private void updateAlignDevice() {
      KotlinReflectBridge.ArraysKt_fill$default(trackedFrameArray, null, 0, 0, 6, null);
      items = null;
   }

   public static final boolean shouldAlignDeviceFast() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldAlignDeviceCached() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   private boolean getBlockWrongClicks() {
      return (Boolean)blockWrongClicksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.shouldAlignDeviceNow() && !active) {
         if (items != null) {
            List list = items;
            ArrowAlignDeviceFeature.TrackedFrame[] trackedFrames = trackedFrameArray;
            int idx = 0;
            int index = 0;

            for (int i = trackedFrames.length; index < i; index++) {
               ArrowAlignDeviceFeature.TrackedFrame trackedFrame = trackedFrames[index];
               int index2 = idx++;
               if (trackedFrame != null) {
                  int index3 = ArrowAlignDeviceFeature.ArrowAlignSolver.INSTANCE.resolveArrowAlign(trackedFrame.getTrackedFrame(), ((Number)list.get(index2)).intValue());
                  if (index3 != 0) {
                     Color color = switch (index3) {
                        case 1, 2 -> Color.GREEN;
                        case 3, 4 -> Color.YELLOW;
                        default -> Color.RED;
                     };
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        trackedFrame.getItemFrame().position().add(0.15, 0.0, 0.0),
                        Component.literal(String.valueOf(index3)),
                        color,
                        INSTANCE.getDepth(),
                        0.0,
                        false,
                        0.0F,
                        null,
                        240,
                        null
                     );
                  }
               }
            }
         }
      }
   }

   private Number getDelay() {
      return (Number)delaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private boolean getAuto() {
      return (Boolean)autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }


   private boolean shouldAlignDeviceActive() {
      if (this.getBlockWrongClicks() && !MinecraftAccessor.getInstance().options.keyShift.isDown()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (!(player != null) || (!player.isShiftKeyDown())) {
            return true;
         }
      }

      return false;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return arrowAlignDeviceCategory;
   }











   private Number getReach() {
      return (Number)reachSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final boolean shouldAlignDeviceNext() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "blockWrongClicks", "getBlockWrongClicks()Z", 0),
         new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "auto", "getAuto()Z", 0),
         new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "mode", "getMode()I", 0),
         new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "reach", "getReach()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "delay", "getDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ArrowAlignDeviceFeature.class, "depth", "getDepth()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Aura", "Triggerbot"};
      modeDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase, 0, "Auto Mode", null, strs, ((kotlin.jvm.functions.Function0) ArrowAlignDeviceFeature::shouldAlignDeviceNext), ((kotlin.jvm.functions.Function1) number -> ArrowAlignDeviceFeature.handleAlignDevice(((java.lang.Number) number).intValue())), 4, null
      );
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!this.shouldAlignDeviceNow()) {
         this.updateAlignDeviceNow();
      } else if (MinecraftAccessor.getPlayer().position().distanceToSqr(TARGET_POSITION) > 1600.0) {
         this.updateAlignDevice();
      } else {
         if (DungeonDeviceDetector.canDungeonDeviceDetector(DungeonDeviceDetector.INSTANCE, TARGET_POSITION, null, 2, null)) {
            active = true;
         }

         ItemFrame[] itemFrames = new ItemFrame[25];
         AABB bounds = REGION_BOUNDS;
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         Sequence sequence2 = SequencesKt.filter(sequence, ArrowAlignDeviceFeature.ItemFrameFilter.INSTANCE);

         for (Object item : KotlinResultUtils.iterable(sequence2)) {
            ItemFrame itemFrame = (ItemFrame)item;
            if (itemFrame.isAlive() && !itemFrame.isRemoved() && Objects.equals(itemFrame.getItem().getItem(), Items.ARROW)) {
               Integer intVal = INSTANCE.resolveBlockPos(itemFrame.blockPosition());
               if (intVal != null) {
                  int idx = intVal;
                  itemFrames[idx] = itemFrame;
               }
            }
         }

         int index = 0;

         for (int i = trackedFrameArray.length; index < i; index++) {
            ItemFrame itemFrame2 = itemFrames[index];
            if (itemFrame2 == null) {
               trackedFrameArray[index] = null;
            } else if ((trackedFrameArray[index] != null ? trackedFrameArray[index].getItemFrame() : null) != itemFrame2) {
               trackedFrameArray[index] = new ArrowAlignDeviceFeature.TrackedFrame(itemFrame2);
            } else {
               trackedFrameArray[index].updateTrackedFrame();
            }
         }

         ArrowAlignDeviceFeature.TrackedFrame[] trackedFrames = trackedFrameArray;
         ArrowAlignDeviceFeature.TrackedFrame[] trackedFrames2 = trackedFrames;
         Collection list = new ArrayList(trackedFrames.length);
         int index2 = 0;

         for (int j = trackedFrames.length; index2 < j; index2++) {
            ArrowAlignDeviceFeature.TrackedFrame trackedFrame = trackedFrames2[index2];
            list.add(trackedFrame != null ? trackedFrame.getTrackedFrame() : -1);
         }

         items = ArrowAlignDeviceFeature.ArrowAlignSolver.INSTANCE.collectItems((List)list);
      }
   }

   @Subscribe
   private void onPre(HandleKeybindsEvent.Pre pre) {
      if (this.shouldAlignDeviceNow() && this.getAuto() && !active && DungeonDeviceDetector.INSTANCE.shouldDeviceDetectorNow()) {
         if (items != null) {
            List list = items;
            ArrowAlignDeviceFeature.TrackedFrame[] trackedFrames = trackedFrameArray;
            int idx = 0;
            int index = 0;

            for (int i = trackedFrames.length; index < i; index++) {
               ArrowAlignDeviceFeature.TrackedFrame trackedFrame = trackedFrames[index];
               if (trackedFrame != null) {
                  trackedFrame.updateTrackedFrame();
               }
            }

            timeoutTimer.setBaseDuration(DurationKt.toDuration(this.getDelay().longValue(), DurationUnit.MILLISECONDS));
            if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
               Iterable indices = ArraysKt.getIndices(trackedFrameArray);
               index = 0;
               Iterator it = indices.iterator();

               while (it.hasNext()) {
                  int index2 = ((IntIterator)it).nextInt();
                  int index3 = ArrowAlignDeviceFeature.ArrowAlignSolver.INSTANCE
                     .resolveArrowAlign(trackedFrameArray[index2] != null ? trackedFrameArray[index2].getTrackedFrame() : -1, ((Number)list.get(index2)).intValue());
                  index += index3;
               }

               idx = index - (DungeonDeviceDetector.INSTANCE.shouldDeviceDetector() ? 0 : 1);
               if (idx > 0) {
                  index = 0;

                  for (int j = trackedFrameArray.length; index < j; index++) {
                     if (trackedFrameArray[index] != null) {
                        ArrowAlignDeviceFeature.TrackedFrame trackedFrame2 = (trackedFrameArray[index]);
                        if (MobHeadTextureUtil.matchesEntityAlt(trackedFrame2.getItemFrame())) {
                           int index4 = RangesKt.coerceAtMost(
                              ArrowAlignDeviceFeature.ArrowAlignSolver.INSTANCE.resolveArrowAlign(trackedFrame2.getTrackedFrame(), ((Number)list.get(index)).intValue()), idx
                           );
                           if (index4 != 0) {
                              EntityHitResult entityHitResult = DungeonDeviceDetector.INSTANCE
                                 .computeEntityHitResult(trackedFrame2.getItemFrame(), this.getMode(), this.getReach().doubleValue());
                              if (entityHitResult != null) {
                                 EntityHitResult entityHitResult2 = entityHitResult;
                                 int index5 = this.getMode() == 0 ? index4 : 1;

                                 for (int k = 0; k < index5; k++) {
                                    if (!(PlayerInteractionUtil.interactEntityDefault(entityHitResult2, null, 2, null) instanceof Success)) {
                                       return;
                                    }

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
         }
      }
   }

   public final void updateAlignDeviceNow() {
      this.updateAlignDevice();
      timeoutTimer.reset();
      active = false;
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private int getMode() {
      return ((Number)modeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateAlignDeviceNow();
   }

   private boolean getDepth() {
      return (Boolean)depthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }


   public static final class TrackedFrame {
      public final ItemFrame itemFrame;
      public final ArrowAlignDeviceFeature.ArrowAlignCellState arrowAlignCellState;
      public CooldownTimer cooldownTimer;

      public final ItemFrame getItemFrame() {
         return this.itemFrame;
      }

      public final int getTrackedFrame() {
         return this.arrowAlignCellState.getCellState();
      }

      public final ArrowAlignDeviceFeature.ArrowAlignCellState getArrowAlignCellState() {
         return this.arrowAlignCellState;
      }

      public TrackedFrame(ItemFrame itemFrame2) {
         this.itemFrame = itemFrame2;
         this.arrowAlignCellState = new ArrowAlignDeviceFeature.ArrowAlignCellState(this.itemFrame.getRotation());
      }

      public final void setCooldownTimer(CooldownTimer cooldownTimer2) {
         this.cooldownTimer = cooldownTimer2;
      }

      public final void updateTrackedFrame() {
         this.arrowAlignCellState.setCellState(this.itemFrame.getRotation());
         if ((this.cooldownTimer != null) && (CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null))) {
            this.arrowAlignCellState.setCellStateNow(this.itemFrame.getRotation());
         }

         if (this.arrowAlignCellState.getActiveCounter() == 0) {
            this.cooldownTimer = null;
         }
      }
   }

   public static final class ItemFrameFilter implements Function1 {
      public static final ArrowAlignDeviceFeature.ItemFrameFilter INSTANCE = new ArrowAlignDeviceFeature.ItemFrameFilter();

      public final Boolean canFrameFilter(Object obj) {
         return obj instanceof ItemFrame;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canFrameFilter(obj);
      }
   }

   public final static class ArrowAlignCellState {
      public int counter;
      public int activeCounter;

      public ArrowAlignCellState(int idx) {
         this.counter = idx & 7;
      }

      public final int getActiveCounter() {
         return this.activeCounter;
      }

      public final int getCellState() {
         return this.counter + this.activeCounter & 7;
      }

      public final void updateCellState() {
         int idx = this.activeCounter++;
      }

      public final void setCellState(int idx) {
         int index = idx & 7;
         int index2 = index - this.counter & 7;
         this.counter = index;
         this.activeCounter = RangesKt.coerceAtLeast(this.activeCounter - index2, 0);
      }

      public final void setCellStateNow(int idx) {
         this.counter = idx & 7;
         this.activeCounter = 0;
      }
   }

   public final static class ArrowAlignSolver {

       public static final ArrowAlignDeviceFeature.ArrowAlignSolver INSTANCE = new ArrowAlignDeviceFeature.ArrowAlignSolver();

       public static final List ITEMS;

       public final List collectItems(List list) {
           boolean flag = false;
           Iterable iterable = ITEMS;
           Object obj = null;
           boolean matched = false;
           Iterator it = iterable.iterator();
           Object item;
           while (true) {
               if (!it.hasNext()) {
                   item = !matched ? null : obj;
                   break;
               }
               Object item2;
               label73: {
                   item2 = it.next();
                   List list2 = (List) item2;
                   if (list.size() == 25) {
                       Iterable indices = CollectionsKt.getIndices(list2);
                       boolean matched2;
                       if (indices instanceof Collection && ((Collection) indices).isEmpty()) {
                           matched2 = true;
                       } else {
                           label88: {
                               Iterator it2 = indices.iterator();
                               while (it2.hasNext()) {
                                   int idx = ((IntIterator) it2).nextInt();
                                   if (((Number) list2.get(idx)).intValue() == -1 != (((Number) list.get(idx)).intValue() == -1)) {
                                       matched2 = false;
                                       break label88;
                                   }
                               }
                               matched2 = true;
                           }
                       }
                       if (matched2) {
                           flag = true;
                           break label73;
                       }
                   }
                   flag = false;
               }
               if (flag) {
                   if (matched) {
                       item = null;
                       break;
                   }
                   obj = item2;
                   matched = true;
               }
           }
           return (List) item;
       }

       public final int resolveArrowAlign(int idx, int index) {
           return idx >= 0 && index >= 0 ? index - idx & 7 : 0;
       }

       static {
           List[] lists = new List[9];
           Integer[] intVals = new Integer[] { 7, 7, -1, -1, -1, 1, -1, -1, -1, -1, 1, 3, 3, 3, 3, -1, -1, -1, -1, 1, -1, -1, -1, 7, 1 };
           lists[0] = CollectionsKt.listOf(intVals);
           intVals = new Integer[] { -1, -1, 7, 7, 5, -1, 7, 1, -1, 5, -1, -1, -1, -1, -1, -1, 7, 5, -1, 1, -1, -1, 7, 7, 1 };
           lists[1] = CollectionsKt.listOf(intVals);
           intVals = new Integer[] { 7, 7, -1, -1, -1, 1, -1, -1, -1, -1, 1, 3, -1, 7, 5, -1, -1, -1, -1, 5, -1, -1, -1, 3, 3 };
           lists[2] = CollectionsKt.listOf(intVals);
           intVals = new Integer[] { 5, 3, 3, 3, -1, 5, -1, -1, -1, -1, 7, 7, -1, -1, -1, 1, -1, -1, -1, -1, 1, 3, 3, 3, -1 };
           lists[3] = CollectionsKt.listOf(intVals);
           intVals = new Integer[] { 5, 3, 3, 3, 3, 5, -1, -1, -1, 1, 7, 7, -1, -1, 1, -1, -1, -1, -1, 1, -1, 7, 7, 7, 1 };
           lists[4] = CollectionsKt.listOf(intVals);
           intVals = new Integer[] { 7, 7, 7, 7, -1, 1, -1, -1, -1, -1, 1, 3, 3, 3, 3, -1, -1, -1, -1, 1, -1, 7, 7, 7, 1 };
           lists[5] = CollectionsKt.listOf(intVals);
           intVals = new Integer[] { -1, -1, -1, -1, -1, 1, -1, 1, -1, 1, 1, -1, 1, -1, 1, 1, -1, 1, -1, 1, -1, -1, -1, -1, -1 };
           lists[6] = CollectionsKt.listOf(intVals);
           intVals = new Integer[] { -1, -1, -1, -1, -1, 1, 3, 3, 3, 3, -1, -1, -1, -1, 1, 7, 7, 7, 7, 1, -1, -1, -1, -1, -1 };
           lists[7] = CollectionsKt.listOf(intVals);
           intVals = new Integer[] { -1, -1, -1, -1, -1, -1, 1, -1, 1, -1, 7, 1, 7, 1, 3, 1, -1, 1, -1, 1, -1, -1, -1, -1, -1 };
           lists[8] = CollectionsKt.listOf(intVals);
           ITEMS = CollectionsKt.listOf(lists);
       }
   }
}
