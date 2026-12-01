package zip.nebula.client.feature.dungeonsolvers.puzzle;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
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
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.phys.HitResult;
public final class BoulderSolverFeature implements FeatureBase {
   public static final BoulderSolverFeature INSTANCE = new BoulderSolverFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory boulderSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Boulder Solver", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Boulder Solver", null, null, ((kotlin.jvm.functions.Function1) boolVal -> BoulderSolverFeature.handleBoulderSolver(((java.lang.Boolean) boolVal).booleanValue())), 12, null
   );
   public static final ToggleSetting autoSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto Boulder", null, ((kotlin.jvm.functions.Function0) BoulderSolverFeature::shouldBoulderSolver), null, 20, null
   );
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
   public static DungeonRoom aimState;
   public static RoomTransform roomTransform;
   public static List items;
   public static final Map ENTRIES_BY_KEY;

   private BoulderSolverFeature.Push resolvePush(int idx, int index, int offset, int step) {
      return new BoulderSolverFeature.Push(new BlockPos(idx, 65, index), new BlockPos(offset, 65, step));
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled()
         && DungeonBossPhaseTracker.INSTANCE.isActive()
         && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()
         && !Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.BOULDER), true)) {
         DungeonRoom dungeonRoom = this.resolveAimState();
         if (dungeonRoom == null) {
            dungeonRoom = aimState;
            if (aimState == null) {
               return;
            }
         }

         DungeonRoom dungeonRoom2 = dungeonRoom;
         DungeonRoomNameUtil unknown = dungeonRoom2.getUnknown();
         if (unknown != null) {
            RoomTransform roomTransform2 = unknown.getRoomTransform();
            if (roomTransform2 != null) {
               RoomTransform roomTransform3 = roomTransform2;
               if (aimState != dungeonRoom2 || !Objects.equals(roomTransform, roomTransform3)) {
                  this.updateBoulderSolver();
                  aimState = dungeonRoom2;
                  roomTransform = roomTransform3;
               }

               if (!this.canDungeonRoom(dungeonRoom2)) {
                  return;
               }

               List list = items;
               if (items == null) {
                  List list2 = this.collectItems(roomTransform3);
                  if (list2 != null) {
                     List list3 = list2;
                     items = list3;
                     list = list3;
                  } else {
                     list = null;
                  }

                  if (list == null) {
                     return;
                  }
               }

               List list4 = list;
               CollectionsKt.removeAll(list4, ((kotlin.jvm.functions.Function1) push -> BoulderSolverFeature.canPush((BoulderSolverFeature.Push) push)));
               return;
            }
         }
      } else {
         this.updateBoulderSolver();
      }
   }

   public static final boolean shouldBoulderSolver() {
      return !INSTANCE.getEnabled();
   }


   private boolean canDungeonRoom(DungeonRoom dungeonRoom) {
      return DungeonRoomCatalog.INSTANCE.canHandleCount(dungeonRoom.getGridX() - 12, dungeonRoom.getGridZ() - 12)
         && DungeonRoomCatalog.INSTANCE.canHandleCount(dungeonRoom.getGridX() - 12, dungeonRoom.getGridZ() + 12)
         && DungeonRoomCatalog.INSTANCE.canHandleCount(dungeonRoom.getGridX() + 12, dungeonRoom.getGridZ() - 12)
         && DungeonRoomCatalog.INSTANCE.canHandleCount(dungeonRoom.getGridX() + 12, dungeonRoom.getGridZ() + 12);
   }




   public static final Unit handleBoulderSolver(boolean flag) {
      if (!flag) {
         INSTANCE.updateBoulderSolver();
      }

      return Unit.INSTANCE;
   }

   private BlockPos resolveBlockPos(BlockPos pos, RoomTransform roomTransform2) {
      return roomTransform2.localToWorldPos(new BlockPos(15 - pos.getX(), pos.getY(), 15 - pos.getZ()));
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return boulderSolverCategory;
   }











   private void updateBoulderSolver() {
      aimState = null;
      roomTransform = null;
      items = null;
      timeoutTimer.reset();
   }

   private boolean canBlockStateSerializer(BlockState blockState) {
      return blockState.getBlock() instanceof ButtonBlock || blockState.getBlock() instanceof LeverBlock || blockState.getBlock() instanceof WallSignBlock;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(BoulderSolverFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(BoulderSolverFeature.class, "auto", "getAuto()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      Pair[] pairs = new Pair[8];
      BoulderSolverFeature.Push[] pushs = new BoulderSolverFeature.Push[]{INSTANCE.resolvePush(-6, 0, -8, 0), INSTANCE.resolvePush(-3, -6, -5, -6)};
      pairs[0] = TuplesKt.to("010000010111101001010011100000101110000111", CollectionsKt.listOf(pushs));
      pushs = new BoulderSolverFeature.Push[]{
         INSTANCE.resolvePush(-6, 0, -6, 2), INSTANCE.resolvePush(0, -3, 0, -1), INSTANCE.resolvePush(0, -6, 0, -4), INSTANCE.resolvePush(3, -6, 1, -6)
      };
      pairs[1] = TuplesKt.to("100000111101111011101110001110111010000000", CollectionsKt.listOf(pushs));
      pushs = new BoulderSolverFeature.Push[]{INSTANCE.resolvePush(0, 0, 0, 2), INSTANCE.resolvePush(-3, -6, -5, -6)};
      pairs[2] = TuplesKt.to("110001110111011010001100111111100011000001", CollectionsKt.listOf(pushs));
      pairs[3] = TuplesKt.to("100100101000100010100010101000101000100010", CollectionsKt.listOf(INSTANCE.resolvePush(-6, -6, -8, -6)));
      pairs[4] = TuplesKt.to("000000011111101001010011100000101110000110", CollectionsKt.listOf(INSTANCE.resolvePush(3, 3, 1, 3)));
      pushs = new BoulderSolverFeature.Push[]{
         INSTANCE.resolvePush(-9, 3, -9, 5),
         INSTANCE.resolvePush(-9, 0, -9, 2),
         INSTANCE.resolvePush(-9, -3, -9, -1),
         INSTANCE.resolvePush(-9, -6, -9, -4),
         INSTANCE.resolvePush(-6, -6, -8, -6)
      };
      pairs[5] = TuplesKt.to("000000001111100100010010001011111110000000", CollectionsKt.listOf(pushs));
      pairs[6] = TuplesKt.to("000000010101110101010011010000010100000000", CollectionsKt.listOf(INSTANCE.resolvePush(-6, -3, -8, -3)));
      pushs = new BoulderSolverFeature.Push[]{INSTANCE.resolvePush(-6, 3, -6, 5), INSTANCE.resolvePush(-6, -6, -8, -6)};
      pairs[7] = TuplesKt.to("100101001000000010101001111101010101010101", CollectionsKt.listOf(pushs));
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
   }

   private boolean getAuto() {
      return (Boolean)autoSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private List collectItems(RoomTransform roomTransform2) {
      byte sizeDp = 42;
      StringBuilder sb = new StringBuilder(sizeDp);
      StringBuilder stringBuilder = sb;

      for (int i = 0; i < 6; i++) {
         for (int j = 0; j < 7; j++) {
            BlockPos pos = INSTANCE.resolveBlockPos(new BlockPos(-9 + j * 3, 65, -9 + i * 3), roomTransform2);
            stringBuilder.append((char)(WorldUtils.getLoadedBlockState(pos).isAir() ? '0' : '1'));
         }
      }

      String str = sb.toString();
      List list = (List)ENTRIES_BY_KEY.get(str);
      if (list == null) {
         return null;
      } else {
         Iterable iterable = list;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            BoulderSolverFeature.Push push = (BoulderSolverFeature.Push)item;
            list2.add(new BoulderSolverFeature.Push(INSTANCE.resolveBlockPos(push.getBoulder(), roomTransform2), INSTANCE.resolveBlockPos(push.getClick(), roomTransform2)));
         }

         List list3 = (List)list2;
         return CollectionsKt.toMutableList(list3);
      }
   }

   private DungeonRoom resolveAimState() {
      if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive() && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive() && MinecraftAccessor.getLevel() != null) {
         if (Objects.equals(DungeonScannerFeature.CannotRenameState.INSTANCE.getEntries().get(DungeonPuzzleType.BOULDER), true)) {
            return null;
         } else {
            DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(MinecraftAccessor.getPlayer().blockPosition());
            if (dungeonRoom == null) {
               return null;
            } else {
               DungeonRoom dungeonRoom2 = dungeonRoom;
               if (!Objects.equals(dungeonRoom2.getData().getName(), DungeonPuzzleType.BOULDER.getLabel())) {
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

   public static final boolean canPush(BoulderSolverFeature.Push push) {
      boolean flag;
      if (push.isActive()) {
         flag = WorldUtils.getLoadedBlockState(push.getTargetPos()).isAir();
      } else {
         push.setActive(!WorldUtils.getLoadedBlockState(push.getBoulder()).isAir() && !WorldUtils.getLoadedBlockState(push.getTargetPos()).isAir());
         flag = false;
      }

      return flag;
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateBoulderSolver();
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      BoulderSolverFeature.Push push = this.resolvePush();
      if (push != null) {
         BlockPos click = push.getClick();
         if (click != null) {
            BlockPos pos = click;
            BlockState loadedBlockState = WorldUtils.getLoadedBlockState(pos);
            VoxelShape shape = loadedBlockState.getShape(MinecraftAccessor.getLevel(), pos, CollisionContext.of(MinecraftAccessor.getPlayer()));
            AABB bounds = shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE, render3DEvent, bounds, ColorUtil.withAlpha(Color.GREEN, 80), Color.GREEN, 0.0, false, false, 8, null
            );
            return;
         }
      }
   }

   private BoulderSolverFeature.Push resolvePush() {
      DungeonRoom dungeonRoom = this.resolveAimState();
      if (dungeonRoom == null) {
         return null;
      } else {
         DungeonRoom dungeonRoom2 = dungeonRoom;
         if (dungeonRoom2 == aimState) {
            DungeonRoomNameUtil unknown = dungeonRoom2.getUnknown();
            if (Objects.equals(unknown != null ? unknown.getRoomTransform() : null, roomTransform) && this.canDungeonRoom(dungeonRoom2)) {
               if (items != null) {
                  BoulderSolverFeature.Push push = (BoulderSolverFeature.Push)CollectionsKt.firstOrNull(items);
                  if (push != null) {
                     BoulderSolverFeature.Push push2 = push;
                     if (push2.isActive()
                        && !WorldUtils.getLoadedBlockState(push2.getTargetPos()).isAir()
                        && this.canBlockStateSerializer(WorldUtils.getLoadedBlockState(push2.getClick()))) {
                        return push2;
                     }

                     return null;
                  }
               }

               return null;
            }
         }

         return null;
      }
   }

   @Subscribe
   private void onPre(HandleKeybindsEvent.Pre pre) {
      if (this.getAuto() && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null) && MinecraftAccessor.getInstance().gui.screen() == null
         )
       {
         BoulderSolverFeature.Push push = this.resolvePush();
         if (push != null) {
            BoulderSolverFeature.Push push2 = push;
            BlockState loadedBlockState = WorldUtils.getLoadedBlockState(push2.getClick());
            if (!loadedBlockState.hasProperty(BlockStateProperties.POWERED) || !(Boolean)loadedBlockState.getValue(BlockStateProperties.POWERED)) {
               if (!MinecraftAccessor.getInstance().gameMode.isDestroying() && !MinecraftAccessor.getPlayer().isHandsBusy()) {
                  Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
                  Rotation rotation = Rotation.Companion.applyWithDefaults(
                     Rotation.COMPANION, push2.getClick(), 4.5, null, true, false, false, false, false, false, false, null, 2036, null
                  );
                  if (rotation != null) {
                     Rotation rotation2 = rotation;
                     BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
                        RaycastUtil.INSTANCE, eyePosition, rotation2, 4.5, false, false, false, false, null, 248, null
                     );
                     if (blockHitResult.getType() == Type.BLOCK
                        && Objects.equals(blockHitResult.getBlockPos(), push2.getClick())
                        && !(eyePosition.distanceTo(blockHitResult.getLocation()) > 4.5)) {
                        PlayerInteractionUtil.interactBlockDefault(blockHitResult, null, 2, null);
                        timeoutTimer.reset();
                     }
                  }
               }
            }
         }
      }
   }


   public static final class Push {
      public final BlockPos boulder;
      public final BlockPos click;
      public final BlockPos targetPos;
      public boolean active;

      public final BlockPos getClick() {
         return this.click;
      }

      public final BlockPos getTargetPos() {
         return this.targetPos;
      }

      public final boolean isActive() {
         return this.active;
      }

      public final void setActive(boolean active2) {
         this.active = active2;
      }

      public final BlockPos getBoulder() {
         return this.boulder;
      }

      public Push(BlockPos boulder2, BlockPos click2) {
         this.boulder = boulder2;
         this.click = click2;
         this.targetPos = this.boulder.offset((this.click.getX() - this.boulder.getX()) / 2, 0, (this.click.getZ() - this.boulder.getZ()) / 2);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof BoulderSolverFeature.Push)) {
            return false;
         } else {
            BoulderSolverFeature.Push push = (BoulderSolverFeature.Push)other;
            return (Objects.equals(this.boulder, push.boulder)) && (Objects.equals(this.click, push.click));
         }
      }

      @Override
      public String toString() {
         return "Push(boulder=" + this.boulder + ", click=" + this.click + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.boulder.hashCode();
         return idx * 31 + this.click.hashCode();
      }
   }
}
