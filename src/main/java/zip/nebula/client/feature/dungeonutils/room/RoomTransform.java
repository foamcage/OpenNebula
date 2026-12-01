package zip.nebula.client.feature.dungeonutils.room;
import java.util.Objects;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
public final class RoomTransform {
   public final BlockPos origin;
   public final int rotation;
   public final Rotation forwardRotation;
   public final Rotation inverseRotation;

   public final zip.nebula.client.util.rotation.core.Rotation worldToLocalRotation(zip.nebula.client.util.rotation.core.Rotation rotation2) {
      return zip.nebula.client.util.rotation.core.Rotation.copyWithDefaults(rotation2, zip.nebula.client.util.rotation.core.Rotation.COMPANION.resolveFactorAlt(rotation2.getYaw() - (float)this.rotation), 0.0F, 2, null);
   }

   public final BlockState localToWorldBlockState(BlockState blockState) {
      return blockState.rotate(this.forwardRotation);
   }

   public final BlockPos localToWorldPos(BlockPos pos) {
      return pos.rotate(this.forwardRotation).offset(this.origin.getX(), 0, this.origin.getZ());
   }

   public final zip.nebula.client.util.rotation.core.Rotation localToWorldRotation(zip.nebula.client.util.rotation.core.Rotation rotation2) {
      return zip.nebula.client.util.rotation.core.Rotation.copyWithDefaults(rotation2, zip.nebula.client.util.rotation.core.Rotation.COMPANION.resolveFactorAlt(rotation2.getYaw() + (float)this.rotation), 0.0F, 2, null);
   }

   public final BlockState worldToLocalBlockState(BlockState blockState) {
      return blockState.rotate(this.inverseRotation);
   }

   public final BlockPos worldToLocalPos(BlockPos pos) {
      return pos.offset(-this.origin.getX(), 0, -this.origin.getZ()).rotate(this.inverseRotation);
   }

   public final BlockPos getOrigin() {
      return this.origin;
   }

   public RoomTransform(BlockPos origin2, int rotation2) {
      this.origin = origin2;
      this.rotation = rotation2;

      this.forwardRotation = switch (Math.floorMod(this.rotation, 360)) {
         case 0 -> Rotation.NONE;
         case 90 -> Rotation.CLOCKWISE_90;
         case 180 -> Rotation.CLOCKWISE_180;
         case 270 -> Rotation.COUNTERCLOCKWISE_90;
         default -> throw new IllegalStateException("Room rotation must be a multiple of 90 degrees".toString());
      };

      this.inverseRotation = switch (this.forwardRotation) {
         case CLOCKWISE_90 -> Rotation.COUNTERCLOCKWISE_90;
         case COUNTERCLOCKWISE_90 -> Rotation.CLOCKWISE_90;
         default -> this.forwardRotation;
      };
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof RoomTransform)) {
         return false;
      } else {
         RoomTransform roomTransform = (RoomTransform)other;
         return (Objects.equals(this.origin, roomTransform.origin)) && (this.rotation == roomTransform.rotation);
      }
   }

   @Override
   public String toString() {
      return "RoomTransform(origin=" + this.origin + ", rotation=" + this.rotation + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.origin.hashCode();
      return idx * 31 + Integer.hashCode(this.rotation);
   }

   public final int getRotation() {
      return this.rotation;
   }

   
}
