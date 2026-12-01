package zip.nebula.client.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.jvm.JvmField;
import zip.nebula.client.feature.foraging.BehaviorTreeSelectorBuilder;
public final class BehaviorSelectorNode extends BehaviorTaskNode {
   public final List children;

   @Override
   public BehaviorTaskRunner createExecutor(BehaviorTreeBlackboard behaviorTreeBlackboard) {
      return new BehaviorSelectorNode.SelectorTaskRunner(this, behaviorTreeBlackboard);
   }

   public final List getChildren() {
      return this.children;
   }

   public BehaviorSelectorNode(List children2) {
      this.children = children2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof BehaviorSelectorNode)) {
         return false;
      } else {
         BehaviorSelectorNode behaviorSelectorNode = (BehaviorSelectorNode)other;
         return Objects.equals(this.children, behaviorSelectorNode.children);
      }
   }

   @Override
   public String toString() {
      return "Selector(children=" + this.children + ")";
   }

   @Override
   public int hashCode() {
      return this.children.hashCode();
   }

   public final static class SelectorTaskRunner extends BehaviorTaskRunner {
      public final List childRunners;

      public SelectorTaskRunner(BehaviorSelectorNode behaviorSelectorNode, BehaviorTreeBlackboard behaviorTreeBlackboard) {
         super(behaviorSelectorNode, behaviorTreeBlackboard);
         Iterable children2 = behaviorSelectorNode.getChildren();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(children2, 10));

         for (Object item : children2) {
            BehaviorTaskNode behaviorTaskNode = (BehaviorTaskNode)item;
            list.add(behaviorTaskNode.createExecutor(behaviorTreeBlackboard));
         }

         this.childRunners = (List)list;
      }

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public Object executeNode(Continuation continuation) {
         BehaviorSelectorNode.SelectorTaskRunner.ExecuteContinuation executeContinuation;
         label46: {
            if (continuation instanceof BehaviorSelectorNode.SelectorTaskRunner.ExecuteContinuation) {
               executeContinuation = (BehaviorSelectorNode.SelectorTaskRunner.ExecuteContinuation)continuation;
               if ((executeContinuation.label & -2147483648) != 0) {
                  executeContinuation.label -= Integer.MIN_VALUE;
                  break label46;
               }
            }

            executeContinuation = new BehaviorSelectorNode.SelectorTaskRunner.ExecuteContinuation(this, continuation);
         }

         Object result = executeContinuation.result;
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Iterator it;
         switch (executeContinuation.label) {
            case 0:
               ResultKt.throwOnFailure(result);
               it = this.childRunners.iterator();
               break;
            case 1:
               BehaviorTaskRunner currentChild = (BehaviorTaskRunner)executeContinuation.currentChild;
               it = (Iterator)executeContinuation.iteratorState;
               ResultKt.throwOnFailure(result);
               BehaviorTreeStatus behaviorTreeStatus = (BehaviorTreeStatus)result;
               if (behaviorTreeStatus != BehaviorTreeStatus.FAILURE) {
                  return behaviorTreeStatus;
               }
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         while (it.hasNext()) {
            BehaviorTaskRunner behaviorTaskRunner = (BehaviorTaskRunner)it.next();
            executeContinuation.iteratorState = it;
            executeContinuation.currentChild = SpillingKt.nullOutSpilledVariable(behaviorTaskRunner);
            executeContinuation.label = 1;
            Object obj = behaviorTaskRunner.executeNode(executeContinuation);
            if (obj == coroutineSuspended) {
               return coroutineSuspended;
            }

            BehaviorTreeStatus behaviorTreeStatus2 = (BehaviorTreeStatus)obj;
            if (behaviorTreeStatus2 != BehaviorTreeStatus.FAILURE) {
               return behaviorTreeStatus2;
            }
         }

         return BehaviorTreeStatus.FAILURE;
      }

      public static final class ExecuteContinuation extends ContinuationImpl {
         public Object iteratorState;
         public Object currentChild;
         public Object result;
         public final BehaviorSelectorNode.SelectorTaskRunner this$0;
         public int label;

         public ExecuteContinuation(BehaviorSelectorNode.SelectorTaskRunner this0, Continuation continuation) {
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
