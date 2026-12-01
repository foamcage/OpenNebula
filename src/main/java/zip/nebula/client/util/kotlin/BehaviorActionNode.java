package zip.nebula.client.util.kotlin;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.coroutines.Continuation;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
import zip.nebula.client.core.BehaviorTaskNode;
import zip.nebula.client.core.BehaviorTaskRunner;
import zip.nebula.client.core.BehaviorTreeBlackboard;
public final class BehaviorActionNode extends BehaviorTaskNode {
   public final Function2 block;

   @Override
   public BehaviorTaskRunner createExecutor(BehaviorTreeBlackboard behaviorTreeBlackboard) {
      return new BehaviorActionNode.ActionTaskNode(this, behaviorTreeBlackboard);
   }

   public final Function2 getBlock() {
      return this.block;
   }

   public BehaviorActionNode(Function2 block2) {
      this.block = block2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BehaviorActionNode)) {
         return false;
      } else {
         BehaviorActionNode behaviorActionNode = (BehaviorActionNode)other;
         return Objects.equals(this.block, behaviorActionNode.block);
      }
   }

   @Override
   public String toString() {
      return "Action(block=" + this.block + ")";
   }

   @Override
   public int hashCode() {
      return this.block.hashCode();
   }

   public final static class ActionTaskNode extends BehaviorTaskRunner {

      public ActionTaskNode(BehaviorActionNode behaviorActionNode, BehaviorTreeBlackboard behaviorTreeBlackboard) {
         super(behaviorActionNode, behaviorTreeBlackboard);
      }

      @Override
      public Object executeNode(Continuation continuation) {
         return ((BehaviorActionNode)this.getRouteNode()).getBlock().invoke(this.getRouteContext(), continuation);
      }
   }
}
