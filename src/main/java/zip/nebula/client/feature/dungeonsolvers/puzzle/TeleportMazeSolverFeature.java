package zip.nebula.client.feature.dungeonsolvers.puzzle;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.comparisons.ComparisonsKt;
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
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
public final class TeleportMazeSolverFeature implements FeatureBase {
   public static final TeleportMazeSolverFeature INSTANCE = new TeleportMazeSolverFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory teleportMazeSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Teleport Maze Solver", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Teleport Maze Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> TeleportMazeSolverFeature.handleMazeSolverNow(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final ToggleSetting autoDelegate = INSTANCE.toggleSetting(
      false, "Auto Teleport Maze", "Starts after you take the first pad.", ((kotlin.jvm.functions.Function0) TeleportMazeSolverFeature::shouldMazeSolverSafe), ((kotlin.jvm.functions.Function1) boolVal -> TeleportMazeSolverFeature.handleMazeSolver(((java.lang.Boolean) boolVal).booleanValue()))
   );
   public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, ((kotlin.jvm.functions.Function0) TeleportMazeSolverFeature::shouldMazeSolverDirect), null, 324, null
   );
   public static final ColorSetting bestPadColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.GREEN, "Best Pad Color", null, ((kotlin.jvm.functions.Function0) TeleportMazeSolverFeature::shouldMazeSolverNow), null, 20, null
   );
   public static final ColorSetting visitedPadColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.RED, "Visited Pad Color", null, ((kotlin.jvm.functions.Function0) TeleportMazeSolverFeature::shouldMazeSolver), null, 20, null
   );
   public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Render Through Walls", null, ((kotlin.jvm.functions.Function0) TeleportMazeSolverFeature::shouldMazeSolverFast), null, 20, null
   );
   public static DungeonRoom aimState;
   public static TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver;
   public static TeleportMazeSolverFeature.Teleport teleport;
   public static boolean active;
   public static TeleportMazeSolverFeature.TeleportPad teleportPad;
   public static TeleportMazeSolverFeature.TeleportPad activeTeleportPad;
   public static Vec3 targetPosition;
   public static boolean currentActive;
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(4, DurationUnit.SECONDS));
   public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
   public static boolean primaryActive;
   public static boolean secondaryActive;
   public static Rotation rotation;
   public static boolean cachedActive;
   public static int counter;
   public static int activeCounter;
   public static int currentCounter;

   public static final Unit handleMazeSolver(boolean flag) {
      INSTANCE.updateMazeSolverCached();
      return Unit.INSTANCE;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver2 = this.resolveTeleportMazeSolver();
      if (teleportMazeSolver2 != null) {
         TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver3 = teleportMazeSolver2;
         this.handleTeleportMazeSolver(teleportMazeSolver3);
      }
   }

   public static final boolean shouldMazeSolver() {
      return !INSTANCE.getEnabled();
   }

   private void updateMazeSolver() {
      activeCounter = 0;
      currentCounter = 0;
   }

   private void updateMazeSolverNow() {
      this.updateMazeSolver();

      try {
         this.updateMazeSolverDirect();
      } finally {
         if (primaryActive) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            primaryActive = false;
         }
      }
   }

   public static boolean canClientLevel(ClientLevel level, LocalPlayer player, AABB bounds, Vec3 vec, Vec3 vec2, int idx, Object obj) {
      if ((idx & 16) != 0) {
         vec2 = Vec3.ZERO;
      }

      return canClientLevelNow(level, player, bounds, vec, vec2);
   }

   private void updateMazeSolverSafe() {
      this.updateMazeSolverCached();
      teleport = null;
      aimState = null;
      teleportMazeSolver = null;
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   public static final Unit handleMazeSolverNow(boolean flag) {
      if (!flag) {
         INSTANCE.updateMazeSolverSafe();
      }

      return Unit.INSTANCE;
   }

   private double computeBlockPos(BlockPos pos) {
      return Math.hypot(
         MinecraftAccessor.getPlayer().getX() - ((double)pos.getX() + 0.5), MinecraftAccessor.getPlayer().getZ() - ((double)pos.getZ() + 0.5)
      );
   }




   private TeleportMazeSolverFeature.TeleportMazeSolver resolveTeleportMazeSolver(DungeonRoom dungeonRoom) {
      List list = new ArrayList();

      for (int i = -16; i < 16; i++) {
         for (int j = -16; j < 16; j++) {
            BlockPos pos = new BlockPos(dungeonRoom.getGridX() + i, 69, dungeonRoom.getGridZ() + j);
            if (Objects.equals(WorldUtils.getLoadedBlockState(pos).getBlock(), Blocks.END_PORTAL_FRAME)) {
               list.add(new TeleportMazeSolverFeature.TeleportPad(pos));
            }
         }
      }

      if (list.isEmpty()) {
         return null;
      } else {
         Iterator it = list.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            TeleportMazeSolverFeature.TeleportPad teleportPad2 = (TeleportMazeSolverFeature.TeleportPad)it.next();
            int idx = 0;
            int x = teleportPad2.getTargetPos().getX();

            while (it.hasNext()) {
               TeleportMazeSolverFeature.TeleportPad teleportPad3 = (TeleportMazeSolverFeature.TeleportPad)it.next();
               idx = teleportPad3.getTargetPos().getX();
               if (x > idx) {
                  x = idx;
               }
            }

            int index = x;
            Iterator it2 = list.iterator();
            if (!it2.hasNext()) {
               throw new NoSuchElementException();
            } else {
               TeleportMazeSolverFeature.TeleportPad teleportPad4 = (TeleportMazeSolverFeature.TeleportPad)it2.next();
               int index2 = 0;
               idx = teleportPad4.getTargetPos().getZ();

               while (it2.hasNext()) {
                  TeleportMazeSolverFeature.TeleportPad teleportPad5 = (TeleportMazeSolverFeature.TeleportPad)it2.next();
                  index2 = teleportPad5.getTargetPos().getZ();
                  if (idx > index2) {
                     idx = index2;
                  }
               }

               int index3 = idx;
               byte sizeDp = 9;
               ArrayList list2 = new ArrayList(sizeDp);

               for (int k = 0; k < sizeDp; k++) {
                  list2.add(new ArrayList());
               }

               List list3 = list2;

               for (TeleportMazeSolverFeature.TeleportPad teleportPad6 : ((Iterable<TeleportMazeSolverFeature.TeleportPad>)(list))) {
                  index2 = (teleportPad6.getTargetPos().getX() - index) / 8;
                  int index4 = (teleportPad6.getTargetPos().getZ() - index3) / 8;
                  if ((!(0 <= index2) || (index2 >= 3)) || (!(0 <= index4) || (index4 >= 3))) {
                     return null;
                  }

                  ((List)list3.get(index2 * 3 + index4)).add(teleportPad6);
               }

               return new TeleportMazeSolverFeature.TeleportMazeSolver(index, index3, list3);
            }
         }
      }
   }

   private boolean getThroughWalls() {
      return (Boolean)throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateMazeSolverSafe();
   }

   private void handleAutoTeleport(String str) {
      this.updateMazeSolverCached();
      NebulaChatLogger.processTextSecondary("Auto Teleport Maze", str + ". Step on a pad to resume.");
   }

   private TeleportMazeSolverFeature.TeleportMazeSolver resolveTeleportMazeSolver() {
      DungeonRoom dungeonRoom = this.resolveAimState();
      if (dungeonRoom == null) {
         this.updateMazeSolverSafe();
         return null;
      } else {
         DungeonRoom dungeonRoom2 = dungeonRoom;
         if (aimState != dungeonRoom2) {
            this.updateMazeSolverSafe();
            aimState = dungeonRoom2;
         }

         if (!this.canDungeonRoom(dungeonRoom2)) {
            this.updateMazeSolverCached();
            teleport = null;
            teleportMazeSolver = null;
            return null;
         } else {
            TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver2 = teleportMazeSolver;
            if (teleportMazeSolver == null) {
               TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver3 = this.resolveTeleportMazeSolver(dungeonRoom2);
               if (teleportMazeSolver3 != null) {
                  TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver4 = teleportMazeSolver3;
                  teleportMazeSolver = teleportMazeSolver4;
                  teleportMazeSolver2 = teleportMazeSolver4;
               } else {
                  teleportMazeSolver2 = null;
               }
            }

            return teleportMazeSolver2;
         }
      }
   }

   public static final boolean shouldMazeSolverNow() {
      return !INSTANCE.getEnabled();
   }

   private Color getVisitedPadColor() {
      return (Color)visitedPadColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final boolean canClientLevel(ClientLevel level, LocalPlayer player, AABB bounds, Vec3 vec, Vec3 vec2) {
      return canClientLevelNow(level, player, bounds, vec, vec2);
   }

   @Subscribe
   private void onPost(PacketProcessEvent.Post post) {
      if (teleport != null) {
         TeleportMazeSolverFeature.Teleport teleport2 = teleport;
         TeleportMazeSolverFeature.Teleport teleport3 = teleport2.getPacket() == post.getPacket() ? teleport2 : null;
         if (teleport3 != null) {
            TeleportMazeSolverFeature.Teleport teleport4 = teleport3;
            teleport = null;
            if (teleportMazeSolver != teleport4.getMaze()) {
               return;
            }

            PositionMoveRotation positionMoveRotation = teleport4.getPacket().change();
            teleport4.getMaze().handleTeleportPad(teleport4.getOldPad(), teleport4.getNewPad(), positionMoveRotation.position(), new Rotation(positionMoveRotation.yRot(), 0.0F).getPosition());
            this.updateMazeSolverCached();
            if (this.getAuto() && !teleport4.getMaze().canTeleportPad(teleport4.getNewPad())) {
               teleportPad = teleport4.getNewPad();
               active = true;
               return;
            }

            return;
         }
      }
   }

   private static final boolean canClientLevelNow(ClientLevel level, LocalPlayer player, AABB bounds, Vec3 vec, Vec3 vec2) {
      return level.noCollision(player, bounds.move(vec2).expandTowards(vec));
   }


   private boolean getAuto() {
      return (Boolean)autoDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final int getActiveCounter() {
      return activeCounter;
   }

   private Color getBestPadColor() {
      return (Color)bestPadColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return teleportMazeSolverCategory;
   }





   public static final boolean shouldMazeSolverSafe() {
      return !INSTANCE.getEnabled();
   }







   public static final boolean shouldMazeSolverDirect() {
      return !INSTANCE.getEnabled() || !INSTANCE.getAuto();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(TeleportMazeSolverFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(TeleportMazeSolverFeature.class, "auto", "getAuto()Z", 0),
         new PropertyReference1Impl(TeleportMazeSolverFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TeleportMazeSolverFeature.class, "bestPadColor", "getBestPadColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(TeleportMazeSolverFeature.class, "visitedPadColor", "getVisitedPadColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(TeleportMazeSolverFeature.class, "throughWalls", "getThroughWalls()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final boolean shouldMazeSolverFast() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (aimState != null) {
         DungeonRoom dungeonRoom = aimState;
         if (this.resolveAimState() == dungeonRoom && this.canDungeonRoom(dungeonRoom)) {
            if (teleportMazeSolver != null) {
               TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver2 = teleportMazeSolver;

               for (List list : ((Iterable<java.util.List>)(teleportMazeSolver2.getItems()))) {
                  for (TeleportMazeSolverFeature.TeleportPad teleportPad2 : ((Iterable<TeleportMazeSolverFeature.TeleportPad>)(list))) {
                     Color color;
                     if (teleportPad2 == teleportMazeSolver2.getTeleportPad()) {
                        color = this.getBestPadColor();
                     } else {
                        if (!teleportPad2.isActive()) {
                           continue;
                        }

                        color = this.getVisitedPadColor();
                     }

                     Color color2 = color;
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        new AABB(teleportPad2.getTargetPos()),
                        ColorUtil.withAlpha(color2, color2.getAlpha() * 80 / 255),
                        color2,
                        0.0,
                        !this.getThroughWalls(),
                        !this.getThroughWalls(),
                        8,
                        null
                     );
                  }
               }
            }
         }
      }
   }

   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      Packet packet = pre.getPacket();
      if (packet instanceof ClientboundPlayerPositionPacket) {
         ClientboundPlayerPositionPacket clientboundPlayerPositionPacket = (packet instanceof ClientboundPlayerPositionPacket ? (ClientboundPlayerPositionPacket)packet : null);
         teleport = null;
         if (!pre.isCancelled() && clientboundPlayerPositionPacket.relatives().isEmpty()) {
            Vec3 vec = clientboundPlayerPositionPacket.change().position();
            float amount = clientboundPlayerPositionPacket.change().yRot();
            if (vec.x % 0.5 == 0.0 && vec.y == 69.5 && vec.z % 0.5 == 0.0 && Math.abs(amount) <= Float.MAX_VALUE) {
               TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver2 = this.resolveTeleportMazeSolver();
               if (teleportMazeSolver2 != null) {
                  TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver3 = teleportMazeSolver2;
                  TeleportMazeSolverFeature.TeleportPad teleportPad2 = teleportMazeSolver3.resolveTeleportPadNow(MinecraftAccessor.getPlayer().getX(), MinecraftAccessor.getPlayer().getZ());
                  if (teleportPad2 != null) {
                     TeleportMazeSolverFeature.TeleportPad teleportPad3 = teleportPad2;
                     TeleportMazeSolverFeature.TeleportPad teleportPad4 = teleportMazeSolver3.resolveTeleportPadNow(vec.x, vec.z);
                     if (teleportPad4 != null) {
                        TeleportMazeSolverFeature.TeleportPad teleportPad5 = teleportPad4;
                        if (teleportMazeSolver3.collectItems(MinecraftAccessor.getPlayer().getX(), MinecraftAccessor.getPlayer().getZ())
                           != teleportMazeSolver3.collectItems(vec.x, vec.z)) {
                           teleport = new TeleportMazeSolverFeature.Teleport(clientboundPlayerPositionPacket, teleportMazeSolver3, teleportPad3, teleportPad5);
                           if (active) {
                              this.updateMazeSolverFast();
                              this.updateMazeSolverDirect();
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void updateMazeSolverDirect() {
      if (secondaryActive) {
         RotationController.INSTANCE.stopTask();
      }

      secondaryActive = false;
   }

   private void updateMazeSolverFast() {
      primaryActive = true;
      MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
   }

   private boolean canDungeonRoom(DungeonRoom dungeonRoom) {
      int idx = dungeonRoom.getGridX() - 16 >> 4;
      int index = dungeonRoom.getGridX() + 15 >> 4;
      for (; idx <= index; idx++) {
            int index2 = dungeonRoom.getGridZ() - 16 >> 4;
            int index3 = dungeonRoom.getGridZ() + 15 >> 4;
            for (; index2 <= index3; index2++) {
                  if (!DungeonRoomCatalog.INSTANCE.canHandleCount(idx << 4, index2 << 4)) {
                     return false;
                  }

            }

      }

      return true;
   }

   public static final void handleMazeSolverAlt(int idx) {
      if (idx == counter) {
         cachedActive = true;
         secondaryActive = false;
      }
   }

   private Number getRotationDurationMultiplier() {
      return (Number)rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private void updateMazeSolverCached() {
      this.updateMazeSolverNow();
      active = false;
      teleportPad = null;
      activeTeleportPad = null;
      targetPosition = null;
      currentActive = false;
      rotation = null;
      cachedActive = false;
      int idx = counter++;
   }

   private void handleTeleportMazeSolver(TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver2) {
      if (this.getAuto() && active) {
         if (MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = player;
               List list = teleportMazeSolver2.collectItems(player2.getX(), player2.getZ());
               if (list != null && CollectionsKt.contains(list, teleportPad) && !(Math.abs(player2.getY() - 69.5) > 1.5)) {
                  if (activeTeleportPad == null) {
                     TeleportMazeSolverFeature.TeleportPad teleportPad2 = teleportMazeSolver2.resolveTeleportPadAlt(player2.getX(), player2.getZ());
                     if (teleportPad2 == null) {
                        this.handleAutoTeleport("No possible winning pad left");
                        return;
                     }

                     activeTeleportPad = teleportPad2;
                     if (activeTeleportPad == teleportPad && this.computeBlockPos(activeTeleportPad.getTargetPos()) < 1.5) {
                        Iterable iterable = list;
                        Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

                        for (Object item : iterable) {
                           TeleportMazeSolverFeature.TeleportPad teleportPad3 = (TeleportMazeSolverFeature.TeleportPad)item;
                           list2.add((double)teleportPad3.getTargetPos().getX() + 0.5);
                        }

                        double value = CollectionsKt.averageOfDouble((List)list2);
                        iterable = list;
                        double value2 = 69.5;
                        double value3 = value;
                        list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

                        for (Object item2 : iterable) {
                           TeleportMazeSolverFeature.TeleportPad teleportPad4 = (TeleportMazeSolverFeature.TeleportPad)item2;
                           list2.add((double)teleportPad4.getTargetPos().getZ() + 0.5);
                        }

                        List list3 = (List)list2;
                        double value4 = CollectionsKt.averageOfDouble(list3);
                        targetPosition = new Vec3(value3, value2, value4);
                     }

                     timeoutTimer.reset();
                  }

                  this.updateMazeSolverFast();
                  Vec3 vec = targetPosition;
                  if (targetPosition == null) {
                     vec = WorldUtils.centerOf(activeTeleportPad.getTargetPos());
                  }

                  Vec3 vec2 = vec;
                  double value5 = Math.hypot(player2.getX() - vec2.x, player2.getZ() - vec2.z);
                  if (value5 <= 0.35) {
                     this.updateMazeSolver();
                     this.updateMazeSolverDirect();
                     if (targetPosition != null) {
                        targetPosition = null;
                        rotation = null;
                        cachedActive = false;
                        int idx = counter++;
                        timeoutTimer.reset();
                        return;
                     }

                     if (!currentActive) {
                        currentActive = true;
                        activeTimeoutTimer.reset();
                     }
                  }

                  if (currentActive && CooldownTimer.hasElapsedWithDefaults(activeTimeoutTimer, false, 1, null)) {
                     this.handleAutoTeleport("The pad did not teleport you");
                  } else if (!currentActive && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                     this.handleAutoTeleport("Could not reach the next pad");
                  } else if (!(value5 <= 0.35)) {
                     float yaw = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec2, null, 2, null).getYaw();
                     if (!cachedActive) {
                        if (RotationController.INSTANCE.isRunning() && !secondaryActive) {
                           return;
                        }

                        if (!RotationController.INSTANCE.isRunning()) {
                           Rotation rotation2 = rotation;
                           if (rotation == null) {
                              Rotation rotation3 = Rotation.Companion.invokeWithDefaultsSecondary(
                                 Rotation.COMPANION, vec2.add(0.0, 1.0, 0.0), null, 2, null
                              );
                              rotation = rotation3;
                              rotation2 = rotation3;
                           }

                           Rotation rotation4 = rotation2;
                           int index = counter;
                           secondaryActive = true;
                           RotationController.invokeWithDefaults(
                              RotationController.INSTANCE,
                              new ViewAim(rotation4),
                              new AimSettings(
                                 this.getRotationDurationMultiplier().doubleValue() * 0.3, false, false, null, null, ((Runnable) () -> TeleportMazeSolverFeature.handleMazeSolverAlt(index)), 26, null
                              ),
                              false,
                              4,
                              null
                           );
                           if (!RotationController.INSTANCE.isRunning() && !cachedActive) {
                              return;
                           }
                        }

                        if (Math.abs(Rotation.COMPANION.resolveFactorAlt(yaw - player2.getYRot())) > 30.0F) {
                           return;
                        }

                        cachedActive = true;
                     }

                     MovementController.moveAlongYawDefault(MovementController.INSTANCE, yaw, player2.getYRot(), false, false, value5 > 2.0, 12, null);
                     this.handlePosition(vec2);
                  }
               } else {
                  this.updateMazeSolverCached();
               }
            }
         } else {
            this.updateMazeSolverNow();
            timeoutTimer.reset();
            activeTimeoutTimer.reset();
         }
      }
   }

   private void handlePosition(Vec3 vec) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level != null) {
            ClientLevel level2 = level;
            Vec3 position = new Rotation(player2.getYRot(), 0.0F).getPosition();
            Vec3 position2 = new Rotation(player2.getYRot() - 90.0F, 0.0F).getPosition();
            Vec3 vec2 = position.scale((Objects.equals(MovementController.OverrideClientInput.Overrides.INSTANCE.isForward(), true) ? 1.0 : 0.0) - (Objects.equals(MovementController.OverrideClientInput.Overrides.INSTANCE.isBackward(), true) ? 1.0 : 0.0))
               .add(position2.scale((Objects.equals(MovementController.OverrideClientInput.Overrides.INSTANCE.isLeft(), true) ? 1.0 : 0.0) - (Objects.equals(MovementController.OverrideClientInput.Overrides.INSTANCE.isRight(), true) ? 1.0 : 0.0)))
               .normalize()
               .scale(0.45);
            AABB bounds = player2.getBoundingBox().deflate(0.001);
            AABB bounds2 = new AABB(bounds.minX, bounds.minY + (double)player2.maxUpStep(), bounds.minZ, bounds.maxX, bounds.maxY, bounds.maxZ);
            if (canClientLevel(level2, player2, bounds2, vec2, null, 16, null)) {
               this.updateMazeSolver();
            } else {
               Integer[] intVals = new Integer[]{-1, 1};
               Iterable iterable = CollectionsKt.listOf(intVals);
               Collection list = new ArrayList();

               for (Object item : iterable) {
                  int idx = ((Number)item).intValue();
                  if (canClientLevel(level2, player2, bounds2, position2.scale((double)(-idx) * 0.45), null, 16, null)) {
                     list.add(item);
                  }
               }

               List list2 = (List)list;
               if (currentCounter == 0 || !list2.contains(activeCounter)) {
                  Iterable iterable2 = list2;
                  Comparator activeEntryComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         int cmpIdx = ((Number)_cmpA1).intValue();
         Comparable cmpComparable = TeleportMazeSolverFeature.canClientLevel(
               (level2), (player2), (bounds2), (vec2), (position2).scale((double)(-cmpIdx) * 0.45)
            )
            ? 0
            : 1;
         cmpIdx = ((Number)_cmpB1).intValue();
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(
            cmpComparable2,
            TeleportMazeSolverFeature.canClientLevel((level2), (player2), (bounds2), (vec2), (position2).scale((double)(-cmpIdx) * 0.45)) ? 0 : 1
         );
      });
                  Comparator entryComparator = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         int cmpIdx2 = (activeEntryComparator).compare(_cmpA2, _cmpB2);
         int cmpIdx22;
         if (cmpIdx2 != 0) {
            cmpIdx22 = cmpIdx2;
         } else {
            int cmpIdx3 = ((Number)_cmpA2).intValue();
            Comparable cmpComparable3 = cmpIdx3 == TeleportMazeSolverFeature.getActiveCounter() ? 0 : 1;
            cmpIdx3 = ((Number)_cmpB2).intValue();
            Comparable cmpComparable22 = cmpComparable3;
            cmpIdx22 = ComparisonsKt.compareValues(cmpComparable22, cmpIdx3 == TeleportMazeSolverFeature.getActiveCounter() ? 0 : 1);
         }

         return cmpIdx22;
      });
                  Integer intVal = (Integer)CollectionsKt.minWithOrNull(iterable2, ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         int cmpIdx4 = (entryComparator).compare(_cmpA3, _cmpB3);
         int cmpIdx23;
         if (cmpIdx4 != 0) {
            cmpIdx23 = cmpIdx4;
         } else {
            int cmpIdx32 = ((Number)_cmpA3).intValue();
            Comparable cmpComparable4 = (player2).position().add((position2).scale((double)(-cmpIdx32) * 0.45)).distanceToSqr((vec));
            cmpIdx32 = ((Number)_cmpB3).intValue();
            Comparable cmpComparable23 = cmpComparable4;
            cmpIdx23 = ComparisonsKt.compareValues(cmpComparable23, (player2).position().add((position2).scale((double)(-cmpIdx32) * 0.45)).distanceToSqr((vec)));
         }

         return cmpIdx23;
      }));
                  activeCounter = intVal != null ? intVal : 0;
                  currentCounter = 4;
               }

               MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
               MovementController.OverrideClientInput.setOverridesDefault(
                  MovementController.OverrideClientInput.INSTANCE, null, null, activeCounter == -1, activeCounter == 1, null, null, null, 115, null
               );
               int index = currentCounter;
               currentCounter = index + -1;
            }
         }
      }
   }

   private DungeonRoom resolveAimState() {
      if (this.getEnabled()
         && DungeonBossPhaseTracker.INSTANCE.isActive()
         && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()
         && MinecraftAccessor.getLevel() != null
         && MinecraftAccessor.getPlayer() != null) {
         if (Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.TELEPORT_MAZE), true)) {
            return null;
         } else {
            DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
            if (dungeonRoom == null) {
               return null;
            } else {
               DungeonRoom dungeonRoom2 = dungeonRoom;
               if (!Objects.equals(dungeonRoom2.getData().getName(), DungeonPuzzleType.TELEPORT_MAZE.getLabel())) {
                  return null;
               } else {
                  return dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.GREEN && dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.CLEARED && dungeonRoom2.getCheckmark() != DungeonRoomCheckmark.FAILED
                     ? dungeonRoom2
                     : null;
               }
            }
         }
      } else {
         return null;
      }
   }



   public static final class Teleport {
      public final ClientboundPlayerPositionPacket packet;
      public final TeleportMazeSolverFeature.TeleportMazeSolver maze;
      public final TeleportMazeSolverFeature.TeleportPad oldPad;
      public final TeleportMazeSolverFeature.TeleportPad newPad;

      public Teleport(ClientboundPlayerPositionPacket packet2, TeleportMazeSolverFeature.TeleportMazeSolver maze2, TeleportMazeSolverFeature.TeleportPad oldPad2, TeleportMazeSolverFeature.TeleportPad newPad2) {
         this.packet = packet2;
         this.maze = maze2;
         this.oldPad = oldPad2;
         this.newPad = newPad2;
      }

      public final ClientboundPlayerPositionPacket getPacket() {
         return this.packet;
      }

      public final TeleportMazeSolverFeature.TeleportMazeSolver getMaze() {
         return this.maze;
      }

      public final TeleportMazeSolverFeature.TeleportPad getOldPad() {
         return this.oldPad;
      }

      public final TeleportMazeSolverFeature.TeleportPad getNewPad() {
         return this.newPad;
      }

      @Override
      public String toString() {
         TeleportMazeSolverFeature.TeleportPad newPad2 = this.newPad;
         TeleportMazeSolverFeature.TeleportPad oldPad2 = this.oldPad;
         TeleportMazeSolverFeature.TeleportMazeSolver maze2 = this.maze;
         ClientboundPlayerPositionPacket packet2 = this.packet;
         return "Teleport(packet=" + packet2 + ", maze=" + maze2 + ", oldPad=" + oldPad2 + ", newPad=" + newPad2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.packet.hashCode();
         idx = idx * 31 + this.maze.hashCode();
         idx = idx * 31 + this.oldPad.hashCode();
         return idx * 31 + this.newPad.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TeleportMazeSolverFeature.Teleport)) {
            return false;
         } else {
            TeleportMazeSolverFeature.Teleport teleport2 = (TeleportMazeSolverFeature.Teleport)other;
            if (!Objects.equals(this.packet, teleport2.packet)) {
               return false;
            } else if (!Objects.equals(this.maze, teleport2.maze)) {
               return false;
            } else {
               return (Objects.equals(this.oldPad, teleport2.oldPad)) && (Objects.equals(this.newPad, teleport2.newPad));
            }
         }
      }
   }



   public static final class TeleportMazeSolver {
      public final int counter;
      public final int activeCounter;
      public final List items;
      public TeleportMazeSolverFeature.TeleportPad teleportPad;

      public final List collectItems(double doubleVal, double doubleVal2) {
         int idx = (int)Math.floor(doubleVal) - this.counter;
         int index = (int)Math.floor(doubleVal2) - this.activeCounter;
         return ((0 <= idx) && (idx < 24)) && ((0 <= index) && (index < 24)) ? (List)this.items.get(idx / 8 * 3 + index / 8) : null;
      }

      private int resolveTeleportPad(TeleportMazeSolverFeature.TeleportPad teleportPad2, TeleportMazeSolverFeature.TeleportPad teleportPad3) {
         byte sizeDp = 24;
         int idx = Math.abs(teleportPad2.getTargetPos().getX() - teleportPad3.getTargetPos().getX());
         int index = Math.abs(teleportPad2.getTargetPos().getZ() - teleportPad3.getTargetPos().getZ());
         int index2 = Math.min(idx, sizeDp - idx);
         int index3 = Math.min(index, sizeDp - index);
         return index2 * index2 + index3 * index3;
      }

      public static final boolean canTeleportMazeSolver(TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver2, IndexedValue indexed) {
         int idx = indexed.component1();
         List list = (List)indexed.component2();
         return teleportMazeSolver2.isItems(idx, list);
      }

      public static final double resolveTeleportMazeSolver(TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver2, TeleportMazeSolverFeature.TeleportPad teleportPad2, double doubleVal, double doubleVal2) {
         return teleportMazeSolver2.resolveTeleportPad(teleportPad2, doubleVal, doubleVal2);
      }

      private boolean isItems(int idx, List list) {
         return idx == 4 || list.size() == 1;
      }

      private double resolveTeleportPad(TeleportMazeSolverFeature.TeleportPad teleportPad2, double doubleVal, double doubleVal2) {
         return Math.abs(doubleVal - ((double)teleportPad2.getTargetPos().getX() + 0.5)) + Math.abs(doubleVal2 - ((double)teleportPad2.getTargetPos().getZ() + 0.5));
      }

      public final TeleportMazeSolverFeature.TeleportPad resolveTeleportPadAlt(double doubleVal, double doubleVal2) {
         Object list = this.collectItems(doubleVal, doubleVal2);
         if (list != null) {
            List list2 = ((List) list);
            Iterable iterable = list2;
            boolean matched;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               matched = false;
            } else {
               Iterator it = iterable.iterator();

               matched = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  TeleportMazeSolverFeature.TeleportPad teleportPad2 = (TeleportMazeSolverFeature.TeleportPad)obj;
                  if (this.canTeleportPad(teleportPad2)) {
                     matched = true;
                     break;
                  }
               }
            }

            list = !matched ? list2 : null;
            if ((!matched ? list2 : null) != null) {
               List list3 = ((List) list);
               Object teleportPad3 = this.teleportPad;
               if (this.teleportPad == null) {
                  Sequence sequence = SequencesKt.filterNot(
                     SequencesKt.flatMapIterable(
                        SequencesKt.filterNot(SequencesKt.withIndex(CollectionsKt.asSequence(this.items)), ((kotlin.jvm.functions.Function1) indexed -> TeleportMazeSolverFeature.TeleportMazeSolver.canTeleportMazeSolver(this, (kotlin.collections.IndexedValue) indexed))),
                        ((kotlin.jvm.functions.Function1) indexed -> TeleportMazeSolverFeature.TeleportMazeSolver.resolveIterable((kotlin.collections.IndexedValue) indexed))
                     ),
                     ((kotlin.jvm.functions.Function1) teleportPad -> TeleportMazeSolverFeature.TeleportMazeSolver.canTeleportPadNow((TeleportMazeSolverFeature.TeleportPad) teleportPad))
                  );
                  Iterator it2 = sequence.iterator();
                  if (!it2.hasNext()) {
                     list = null;
                  } else {
                     Object item2 = it2.next();
                     if (!it2.hasNext()) {
                        list = item2;
                     } else {
                        TeleportMazeSolverFeature.TeleportPad teleportPad4 = (TeleportMazeSolverFeature.TeleportPad)item2;
                        double threshold = teleportPad4.getThreshold();

                        do {
                           Object item3 = it2.next();
                           TeleportMazeSolverFeature.TeleportPad teleportPad5 = (TeleportMazeSolverFeature.TeleportPad)item3;
                           double threshold2 = teleportPad5.getThreshold();
                           if (Double.compare(threshold, threshold2) > 0) {
                              item2 = item3;
                              threshold = threshold2;
                           }
                        } while (it2.hasNext());

                        list = item2;
                     }
                  }

                  teleportPad3 = (list);
                  if ((TeleportMazeSolverFeature.TeleportPad)(list) == null) {
                     return null;
                  }
               }

               TeleportMazeSolverFeature.TeleportPad teleportPad6 = ((TeleportMazeSolverFeature.TeleportPad) teleportPad3);
               Iterable iterable2 = list3;
               Collection list4 = new ArrayList();

               for (Object item : iterable2) {
                  TeleportMazeSolverFeature.TeleportPad teleportPad7 = (TeleportMazeSolverFeature.TeleportPad)item;
                  if (!teleportPad7.isActive()) {
                     list4.add(item);
                  }
               }

               Object collection = (List)list4;
               if (((Collection) collection).isEmpty()) {
                  list = list3;
               } else {
                  list = ((collection));
               }

               List list5 = ((List) list);
               Iterable iterable3 = list5;
               Comparator activeEntryComparator = ((java.util.Comparator) (first, second) -> TeleportMazeSolver.compareActiveEntryEntries(this, teleportPad6, first, second));
               return (TeleportMazeSolverFeature.TeleportPad)CollectionsKt.minWithOrNull(iterable3, ((java.util.Comparator) (first, second) -> TeleportMazeSolver.compareEntryEntries(activeEntryComparator, this, doubleVal, doubleVal2, first, second)));
            }
         }

         return null;
      }

      public static final Iterable resolveIterable(IndexedValue indexed) {
         return (Iterable)indexed.getValue();
      }

      public final TeleportMazeSolverFeature.TeleportPad resolveTeleportPadNow(double doubleVal, double doubleVal2) {
         List list = this.collectItems(doubleVal, doubleVal2);
         if (list != null) {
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
                  TeleportMazeSolverFeature.TeleportPad teleportPad2 = (TeleportMazeSolverFeature.TeleportPad)item;
                  double value = this.resolveTeleportPad(teleportPad2, doubleVal, doubleVal2);

                  do {
                     Object item2 = it.next();
                     teleportPad2 = (TeleportMazeSolverFeature.TeleportPad)item2;
                     double value2 = this.resolveTeleportPad(teleportPad2, doubleVal, doubleVal2);
                     if (Double.compare(value, value2) > 0) {
                        item = item2;
                        value = value2;
                     }
                  } while (it.hasNext());

                  obj = item;
               }
            }

            TeleportMazeSolverFeature.TeleportPad teleportPad3 = (TeleportMazeSolverFeature.TeleportPad)obj;
            if (teleportPad3 != null) {
               return this.resolveTeleportPad(teleportPad3, doubleVal, doubleVal2) <= 3.0 ? teleportPad3 : null;
            }
         }

         return null;
      }

      public TeleportMazeSolver(int counter2, int activeCounter2, List items2) {
         this.counter = counter2;
         this.activeCounter = activeCounter2;
         this.items = items2;
      }

      public final TeleportMazeSolverFeature.TeleportPad getTeleportPad() {
         return this.teleportPad;
      }

      public final void handleTeleportPad(TeleportMazeSolverFeature.TeleportPad teleportPad2, TeleportMazeSolverFeature.TeleportPad teleportPad3, Vec3 vec, Vec3 vec2) {
         if (!this.canTeleportPad(teleportPad3)) {
            teleportPad2.setActive(true);
            teleportPad3.setActive(true);
            List list = new ArrayList();
            Iterator it = this.items.iterator();
            int idx = 0;

            while (it.hasNext()) {
               int index = idx++;
               List list2 = (List)it.next();
               if (!this.isItems(index, list2)) {
                  for (TeleportMazeSolverFeature.TeleportPad teleportPad4 : ((Iterable<TeleportMazeSolverFeature.TeleportPad>)(list2))) {
                     if (!teleportPad4.isActive()) {
                        Vec3 vec3 = new Vec3((double)teleportPad4.getTargetPos().getX() + 0.5 - vec.x, 0.0, (double)teleportPad4.getTargetPos().getZ() + 0.5 - vec.z);
                        teleportPad4.setThreshold(teleportPad4.getThreshold() + Math.toDegrees(Math.acos(RangesKt.coerceIn(vec2.dot(vec3.normalize()), -1.0, 1.0))));
                        list.add(teleportPad4);
                     }
                  }
               }
            }

            if (list.size() > 1) {
               CollectionsKt.sortWith(list, ((java.util.Comparator) (_cmpA4, _cmpB4) -> {
         TeleportMazeSolverFeature.TeleportPad cmpTeleportPad2 = (TeleportMazeSolverFeature.TeleportPad)_cmpA4;
         Comparable cmpThreshold = cmpTeleportPad2.getThreshold();
         cmpTeleportPad2 = (TeleportMazeSolverFeature.TeleportPad)_cmpB4;
         Comparable cmpComparable = cmpThreshold;
         return ComparisonsKt.compareValues(cmpComparable, cmpTeleportPad2.getThreshold());
      }));
            }

            TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver2 = this;
            TeleportMazeSolverFeature.TeleportPad teleportPad5 = (TeleportMazeSolverFeature.TeleportPad)CollectionsKt.firstOrNull(list);
            if (teleportPad5 != null) {
               TeleportMazeSolverFeature.TeleportPad teleportPad6 = teleportPad5;
               boolean flag = list.size() == 1 || teleportPad6.getThreshold() != ((TeleportMazeSolverFeature.TeleportPad)list.get(1)).getThreshold();
               teleportMazeSolver2 = this;
               teleportPad5 = flag ? teleportPad6 : null;
            } else {
               teleportPad5 = null;
            }

            teleportMazeSolver2.teleportPad = teleportPad5;
         }
      }

      public final boolean canTeleportPad(TeleportMazeSolverFeature.TeleportPad teleportPad2) {
         Iterable iterable = CollectionsKt.withIndex(this.items);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               IndexedValue indexed = (IndexedValue)obj;
               int idx = indexed.component1();
               List list = (List)indexed.component2();
               if (this.isItems(idx, list) && list.contains(teleportPad2)) {
                  flag = true;
                  break;
               }
            }
         }

         return flag;
      }

      public static final int resolveTeleportMazeSolver(TeleportMazeSolverFeature.TeleportMazeSolver teleportMazeSolver2, TeleportMazeSolverFeature.TeleportPad teleportPad2, TeleportMazeSolverFeature.TeleportPad teleportPad3) {
         return teleportMazeSolver2.resolveTeleportPad(teleportPad2, teleportPad3);
      }

      public static final boolean canTeleportPadNow(TeleportMazeSolverFeature.TeleportPad teleportPad2) {
         return teleportPad2.isActive();
      }

      public final List getItems() {
         return this.items;
      }

   public static int compareEntryEntries(Comparator capTarget, TeleportMazeSolverFeature.TeleportMazeSolver capExtra, double capArgC, double capArgD, Object obj, Object obj2) {
      int idx = capTarget.compare(obj, obj2);
            int index;
            if (idx != 0) {
               index = idx;
            } else {
               TeleportMazeSolverFeature.TeleportPad teleportPad2 = (TeleportMazeSolverFeature.TeleportPad)obj;
               Comparable comparable = TeleportMazeSolverFeature.TeleportMazeSolver.resolveTeleportMazeSolver(capExtra, teleportPad2, capArgC, capArgD);
               teleportPad2 = (TeleportMazeSolverFeature.TeleportPad)obj2;
               Comparable comparable2 = comparable;
               index = ComparisonsKt.compareValues(comparable2, TeleportMazeSolverFeature.TeleportMazeSolver.resolveTeleportMazeSolver(capExtra, teleportPad2, capArgC, capArgD));
            }

            return index;
   }

   public static int compareActiveEntryEntries(TeleportMazeSolverFeature.TeleportMazeSolver capTarget, TeleportMazeSolverFeature.TeleportPad capExtra, Object obj, Object obj2) {
      TeleportMazeSolverFeature.TeleportPad teleportPad2 = (TeleportMazeSolverFeature.TeleportPad)obj;
            Comparable comparable = TeleportMazeSolverFeature.TeleportMazeSolver.resolveTeleportMazeSolver(capTarget, teleportPad2, capExtra);
            teleportPad2 = (TeleportMazeSolverFeature.TeleportPad)obj2;
            Comparable comparable2 = comparable;
            return ComparisonsKt.compareValues(comparable2, TeleportMazeSolverFeature.TeleportMazeSolver.resolveTeleportMazeSolver(capTarget, teleportPad2, capExtra));
   }
   }

   public static final class TeleportPad {
      public final BlockPos targetPos;
      public double threshold;
      public boolean active;

      public TeleportPad(BlockPos targetPos2) {
         this.targetPos = targetPos2;
      }

      public final BlockPos getTargetPos() {
         return this.targetPos;
      }

      public final double getThreshold() {
         return this.threshold;
      }

      public final void setThreshold(double threshold2) {
         this.threshold = threshold2;
      }

      public final boolean isActive() {
         return this.active;
      }

      public final void setActive(boolean active2) {
         this.active = active2;
      }
   }

}
