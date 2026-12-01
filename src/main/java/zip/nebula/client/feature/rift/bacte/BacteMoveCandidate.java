package zip.nebula.client.feature.rift.bacte;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.List;
import kotlin.jvm.JvmField;
import net.minecraft.world.phys.Vec3;

public final class BacteMoveCandidate {
   public final List items;
   public final Vec3 targetPosition;
   public final String label;

   public BacteMoveCandidate(List items2, Vec3 targetPosition2, String label2) {
      this.items = items2;
      this.targetPosition = targetPosition2;
      this.label = label2;
   }

   public final List getItems() {
      return this.items;
   }

   public final Vec3 getTargetPosition() {
      return this.targetPosition;
   }

   public final String getLabel() {
      return this.label;
   }
}
