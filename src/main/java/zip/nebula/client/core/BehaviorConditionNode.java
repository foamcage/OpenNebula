package zip.nebula.client.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function2;
public final class BehaviorConditionNode extends BehaviorTaskNode {
   public final Function2 block;

   @Override
   public BehaviorTaskRunner createExecutor(BehaviorTreeBlackboard behaviorTreeBlackboard) {
      return new BehaviorConditionNode.ConditionTask(this, behaviorTreeBlackboard);
   }

   public BehaviorConditionNode(Function2 block2) {
      this.block = block2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BehaviorConditionNode)) {
         return false;
      } else {
         BehaviorConditionNode behaviorConditionNode = (BehaviorConditionNode)other;
         return Objects.equals(this.block, behaviorConditionNode.block);
      }
   }

   @Override
   public String toString() {
      return "Condition(block=" + this.block + ")";
   }

   @Override
   public int hashCode() {
      return this.block.hashCode();
   }

   public final Function2 getBlock() {
      return this.block;
   }

   public final static class ConditionTask extends BehaviorTaskRunner {

      public ConditionTask(BehaviorConditionNode behaviorConditionNode, BehaviorTreeBlackboard behaviorTreeBlackboard) {
         super(behaviorConditionNode, behaviorTreeBlackboard);
      }

      @Override
      public Object executeNode(Continuation continuation) {
         BehaviorConditionNode.ConditionTask.ExecuteContinuation executeContinuation;
         label32: {
            if (continuation instanceof BehaviorConditionNode.ConditionTask.ExecuteContinuation) {
               executeContinuation = (BehaviorConditionNode.ConditionTask.ExecuteContinuation)continuation;
               if ((executeContinuation.label & -2147483648) != 0) {
                  executeContinuation.label -= Integer.MIN_VALUE;
                  break label32;
               }
            }

            executeContinuation = new BehaviorConditionNode.ConditionTask.ExecuteContinuation(this, continuation);
         }

         Object result = executeContinuation.result;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Object obj;
         switch (executeContinuation.label) {
            case 0:
               ResultKt.throwOnFailure(result);
               obj = ((BehaviorConditionNode)this.getRouteNode()).getBlock();
               BehaviorTreeBlackboard routeContext = this.getRouteContext();
               executeContinuation.label = 1;
               obj = ((Function2)obj).invoke(routeContext, executeContinuation);
               if (obj == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(result);
               obj = result;
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return (Boolean)obj ? BehaviorTreeStatus.SUCCESS : BehaviorTreeStatus.FAILURE;
      }

      public static final class ExecuteContinuation extends ContinuationImpl {
         public Object result;
         public final BehaviorConditionNode.ConditionTask this$0;
         public int label;

         public ExecuteContinuation(BehaviorConditionNode.ConditionTask this0, Continuation continuation) {
            super(continuation);
            this.this$0 = this0;
         }

         @Override
         public final Object invokeSuspend(Object result2) {
            this.result = result2;
            this.label |= Integer.MIN_VALUE;
            return this.this$0.executeNode(this);
         }
      }
   }
}
