package zip.nebula.client.feature.qol.misc;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.coroutines.Continuation;
import kotlin.jvm.JvmField;
import zip.nebula.client.core.BehaviorTaskRunner;
public final class PhysicalTree {
   public final BehaviorTaskRunner rootNode;

   public PhysicalTree(BehaviorTaskRunner rootNode2) {
      this.rootNode = rootNode2;
   }

   public final Object executeAsync(Continuation continuation) {
      return this.rootNode.executeNode(continuation);
   }

   @Override
   public String toString() {
      return "PhysicalTree(rootNode=" + this.rootNode + ")";
   }

   @Override
   public int hashCode() {
      return this.rootNode.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PhysicalTree)) {
         return false;
      } else {
         PhysicalTree physicalTree = (PhysicalTree)other;
         return Objects.equals(this.rootNode, physicalTree.rootNode);
      }
   }
}
