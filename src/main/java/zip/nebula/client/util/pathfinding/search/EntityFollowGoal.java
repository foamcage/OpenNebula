package zip.nebula.client.util.pathfinding.search;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
public final class EntityFollowGoal implements SpatialTarget {
   public final Entity entity;
   public final Function1 transformCallback;
   public Vec3 position;

   public EntityFollowGoal(Entity entity2, Function1 transformCallback2) {
      this.entity = entity2;
      this.transformCallback = transformCallback2;
   }

   public EntityFollowGoal(Entity entity2, Function1 callback, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 2) != 0) {
         callback = ((kotlin.jvm.functions.Function1) entity -> EntityFollowGoal.resolvePosition((Entity) entity));
      }

      this(entity2, callback);
   }

   public final Entity getEntity() {
      return this.entity;
   }

   @Override
   public Vec3 getTargetPosition() {
      Vec3 position2 = this.position;
      if (position2 == null || !this.entity.isRemoved() && (this.entity.onGround() || this.entity.isInLiquid())) {
         Object obj = this.transformCallback.invoke(this.entity);
         Vec3 vec = (Vec3)obj;
         this.position = vec;
         return (Vec3)obj;
      } else {
         return position2;
      }
   }

   @Override
   public boolean equals(Object other) {
      return other instanceof EntityFollowGoal && Objects.equals(((EntityFollowGoal)other).entity, this.entity);
   }

   @Override
   public int hashCode() {
      return this.entity.hashCode();
   }

   public static final Vec3 resolvePosition(Entity entity2) {
      return entity2.position();
   }

   public EntityFollowGoal(Entity entity2) {
      this(entity2, (kotlin.jvm.functions.Function1) null, 2, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
