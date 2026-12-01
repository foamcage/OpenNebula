package zip.nebula.client.feature.foraging;

import kotlin.jvm.functions.Function2;
import zip.nebula.client.core.BehaviorConditionNode;
import zip.nebula.client.core.BehaviorTreeBuilder;

public final class BehaviorTreeConditionDsl {
   public static final void addCondition(BehaviorTreeBuilder behaviorTreeBuilder, Function2 block) {
      behaviorTreeBuilder.appendChildNode(new BehaviorConditionNode(block));
   }
}
