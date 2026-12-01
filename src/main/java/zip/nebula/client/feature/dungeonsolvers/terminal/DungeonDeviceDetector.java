package zip.nebula.client.feature.dungeonsolvers.terminal;

import java.awt.Color;
import java.util.Iterator;
import java.util.Objects;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
public final class DungeonDeviceDetector {
   public static final DungeonDeviceDetector INSTANCE = new DungeonDeviceDetector();

   public final boolean shouldDeviceDetector() {
      if (this.hasDeviceDetector()) {
         Integer altUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
         byte sizeDp = 3;
         if (altUi != null && altUi == sizeDp) {
            return true;
         }
      }

      return false;
   }


   public final boolean canPosition(Vec3 vec, String str) {
      AABB bounds = AABB.ofSize(vec, 8.0, 8.0, 8.0);
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.filter(sequence, DungeonDeviceDetector.ArmorStandFilter.INSTANCE);
      Iterator it = sequence2.iterator();

      boolean matched;
      while (true) {
         if (!it.hasNext()) {
            matched = false;
            break;
         }

         label39: {
            Object obj = it.next();
            ArmorStand armorStand = (ArmorStand)obj;
            if (armorStand.isAlive() && !armorStand.isRemoved()) {
               String text = NebulaRuntime.parseTextSecondary(armorStand.getName().getString());
               if (Objects.equals(text, "Device Active") || Objects.equals(text, str)) {
                  matched = true;
                  break label39;
               }
            }

            matched = false;
         }

         if (matched) {
            matched = true;
            break;
         }
      }

      return matched;
   }

   public final void handleRenderDEvent(Render3DEvent render3DEvent, BlockPos pos, Color color, boolean flag) {
      VoxelShape shape = MinecraftAccessor.getLevel().getBlockState(pos).getShape(MinecraftAccessor.getLevel(), pos);
      AABB bounds = shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
      WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds, ColorUtil.withAlpha(color, 80), color, 0.0, flag, flag, 8, null);
   }

   public final boolean shouldDeviceDetectorNow() {
      if (this.hasDeviceDetector()
         && MinecraftAccessor.getPlayer().isAlive()
         && !MinecraftAccessor.getPlayer().isSpectator()
         && !MinecraftAccessor.getPlayer().isHandsBusy()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && MinecraftAccessor.getInstance().gui.overlay() == null) {
         MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
         if ((gameMode != null) && (!gameMode.isDestroying())) {
            return true;
         }
      }

      return false;
   }

   public final boolean hasDeviceDetector() {
      if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null && DungeonBossPhaseTracker.INSTANCE.isActive()) {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         byte sizeDp = 7;
         if (secondaryUi != null && secondaryUi == sizeDp && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
            IntRange intRange = new IntRange(1, 3);
            Integer altUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
            if (altUi != null && intRange.contains(altUi.intValue())) {
               return true;
            }
         }
      }

      return false;
   }


   public final EntityHitResult computeEntityHitResult(ItemFrame itemFrame, int idx, double doubleVal) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      if (eyePosition.distanceToSqr(itemFrame.position()) > (doubleVal + (double)1) * (doubleVal + (double)1)) {
         return null;
      } else {
         Rotation rotation = idx == 1
            ? Rotation.COMPANION.getRotationSecondary()
            : Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, itemFrame.getBoundingBox().getCenter(), null, 2, null);
         HitResult hitResult = RaycastUtil.raycastCombinedByRotationDefault(RaycastUtil.INSTANCE, eyePosition, rotation, doubleVal, doubleVal, null, false, false, null, 240, null);
         EntityHitResult entityHitResult = hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null;
         EntityHitResult entityHitResult2;
         if (entityHitResult != null) {
            entityHitResult2 = entityHitResult.getEntity() == itemFrame ? entityHitResult : null;
         } else {
            entityHitResult2 = null;
         }

         return entityHitResult2;
      }
   }

   public static boolean canDungeonDeviceDetector(DungeonDeviceDetector dungeonDeviceDetector, Vec3 vec, String str, int idx, Object obj) {
      if ((idx & 2) != 0) {
         str = null;
      }

      return dungeonDeviceDetector.canPosition(vec, str);
   }

   static {
   }

   public final BlockHitResult computeBlockHitResult(BlockPos pos, int idx, double doubleVal) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      if (eyePosition.distanceToSqr(Vec3.atCenterOf(pos)) > (doubleVal + (double)1) * (doubleVal + (double)1)) {
         return null;
      } else {
         Rotation rotation;
         if (idx == 1) {
            rotation = Rotation.COMPANION.getRotationSecondary();
         } else {
            rotation = Rotation.Companion.applyWithDefaults(
               Rotation.COMPANION, pos, doubleVal, null, true, false, false, false, false, false, false, null, 2036, null
            );
            if (rotation == null) {
               return null;
            }
         }

         Rotation rotation2 = rotation;
         BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, eyePosition, rotation2, doubleVal, false, false, false, false, null, 248, null);
         return blockHitResult.getType() == HitResult.Type.BLOCK
               && Objects.equals(blockHitResult.getBlockPos(), pos)
               && eyePosition.distanceTo(blockHitResult.getLocation()) <= doubleVal
            ? blockHitResult
            : null;
      }
   }

   public static final class ArmorStandFilter implements Function1 {
      public static final DungeonDeviceDetector.ArmorStandFilter INSTANCE = new DungeonDeviceDetector.ArmorStandFilter();

      public final Boolean canStandFilter(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStandFilter(obj);
      }
   }
}
