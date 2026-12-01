package zip.nebula.client.core;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.coroutines.Continuation;
import kotlin.jvm.JvmField;

public abstract class BehaviorTaskRunner {
   public final BehaviorTaskNode node;
   public final BehaviorTreeBlackboard blackboard;

   public BehaviorTaskRunner(BehaviorTaskNode node2, BehaviorTreeBlackboard blackboard2) {
      super();
      this.node = node2;
      this.blackboard = blackboard2;
   }

   public final BehaviorTaskNode getRouteNode() {
      return this.node;
   }

   public final BehaviorTreeBlackboard getRouteContext() {
      return this.blackboard;
   }

   public abstract Object executeNode(Continuation continuation);

   static {
   }


}
