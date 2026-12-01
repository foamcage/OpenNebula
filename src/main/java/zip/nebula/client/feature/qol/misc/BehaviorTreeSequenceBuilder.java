package zip.nebula.client.feature.qol.misc;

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
import zip.nebula.client.core.BehaviorTaskNode;
import zip.nebula.client.core.BehaviorTaskRunner;
import zip.nebula.client.core.BehaviorTreeBlackboard;
import zip.nebula.client.core.BehaviorTreeStatus;
import zip.nebula.client.feature.foraging.BehaviorTreeSelectorBuilder;
import zip.nebula.client.core.BehaviorTreeBuilder;


public final class BehaviorTreeSequenceBuilder extends BehaviorTreeBuilder {
   public static final int count = BehaviorTreeBuilder.STABILITY_FLAGS;

   public BehaviorSequence getBehaviorSequence() {
      return new BehaviorSequence(this.getChildNodes());
   }

    public static final class BehaviorSequence extends BehaviorTaskNode {
       public final List children;
       public static final int count = BehaviorTaskNode.COMPOSE_STABILITY;

       @Override
       public BehaviorTaskRunner createExecutor(BehaviorTreeBlackboard behaviorTreeBlackboard) {
          return new BehaviorSequence.SequenceRuntime(this, behaviorTreeBlackboard);
       }

       public BehaviorSequence(List children2) {
          this.children = children2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof BehaviorSequence)) {
             return false;
          } else {
             BehaviorSequence behaviorSequence = (BehaviorSequence)other;
             return Objects.equals(this.children, behaviorSequence.children);
          }
       }

       @Override
       public String toString() {
          return "Sequence(children=" + this.children + ")";
       }

       @Override
       public int hashCode() {
          return this.children.hashCode();
       }

       public final List getChildren() {
          return this.children;
       }

       public final static class SequenceRuntime extends BehaviorTaskRunner {
          public final List items;

          public SequenceRuntime(BehaviorSequence behaviorSequence, BehaviorTreeBlackboard behaviorTreeBlackboard) {
             super(behaviorSequence, behaviorTreeBlackboard);
             Iterable children2 = behaviorSequence.getChildren();
             Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(children2, 10));

             for (Object item : children2) {
                BehaviorTaskNode behaviorTaskNode = (BehaviorTaskNode)item;
                list.add(behaviorTaskNode.createExecutor(behaviorTreeBlackboard));
             }

             this.items = (List)list;
          }

          // $VF: Irreducible bytecode was duplicated to produce valid code
          @Override
          public Object executeNode(Continuation continuation) {
             BehaviorSequence.SequenceRuntime.AsyncContinuation asyncContinuation;
             label46: {
                if (continuation instanceof BehaviorSequence.SequenceRuntime.AsyncContinuation) {
                   asyncContinuation = (BehaviorSequence.SequenceRuntime.AsyncContinuation)continuation;
                   if ((asyncContinuation.count & -2147483648) != 0) {
                      asyncContinuation.count -= Integer.MIN_VALUE;
                      break label46;
                   }
                }

                asyncContinuation = new BehaviorSequence.SequenceRuntime.AsyncContinuation(this, continuation);
             }

             Object result = asyncContinuation.result;
             Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
             Iterator it;
             switch (asyncContinuation.count) {
                case 0:
                   ResultKt.throwOnFailure(result);
                   it = this.items.iterator();
                   break;
                case 1:
                   BehaviorTaskRunner secondaryState = (BehaviorTaskRunner)asyncContinuation.secondaryState;
                   it = (Iterator)asyncContinuation.state;
                   ResultKt.throwOnFailure(result);
                   BehaviorTreeStatus behaviorTreeStatus = (BehaviorTreeStatus)result;
                   if (behaviorTreeStatus != BehaviorTreeStatus.SUCCESS) {
                      return behaviorTreeStatus;
                   }
                   break;
                default:
                   throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
             }

             while (it.hasNext()) {
                BehaviorTaskRunner behaviorTaskRunner = (BehaviorTaskRunner)it.next();
                asyncContinuation.state = it;
                asyncContinuation.secondaryState = SpillingKt.nullOutSpilledVariable(behaviorTaskRunner);
                asyncContinuation.count = 1;
                Object obj = behaviorTaskRunner.executeNode(asyncContinuation);
                if (obj == coroutineSuspended) {
                   return coroutineSuspended;
                }

                BehaviorTreeStatus behaviorTreeStatus2 = (BehaviorTreeStatus)obj;
                if (behaviorTreeStatus2 != BehaviorTreeStatus.SUCCESS) {
                   return behaviorTreeStatus2;
                }
             }

             return BehaviorTreeStatus.SUCCESS;
          }

          public static final class AsyncContinuation extends ContinuationImpl {
             public Object state;
             public Object secondaryState;
             public Object result;
             public final BehaviorSequence.SequenceRuntime this$0;
             public int count;

             public AsyncContinuation(BehaviorSequence.SequenceRuntime this0, Continuation continuation) {
                super(continuation);
                this.this$0 = this0;
             }

             @Override
             public final Object invokeSuspend(Object result2) {
                this.result = result2;
                this.count |= Integer.MIN_VALUE;
                return this.this$0.executeNode(this);
             }
          }
       }
    }
}
