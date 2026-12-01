package zip.nebula.client.feature.routes.engine;

import kotlin.jvm.functions.Function2;
import zip.nebula.client.core.BehaviorTreeBuilder;
import zip.nebula.client.util.kotlin.BehaviorActionNode;

public final class RouteActionBinder {
   public static final void bindAction(BehaviorTreeBuilder behaviorTreeBuilder, Function2 block) {
      behaviorTreeBuilder.appendChildNode(new BehaviorActionNode(block));
   }
}
