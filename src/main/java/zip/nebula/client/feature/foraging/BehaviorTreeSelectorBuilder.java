package zip.nebula.client.feature.foraging;

import zip.nebula.client.core.BehaviorSelectorNode;
import zip.nebula.client.core.BehaviorTreeBuilder;


public final class BehaviorTreeSelectorBuilder extends BehaviorTreeBuilder {
   public static final int COMPOSE_STABILITY;

   public BehaviorSelectorNode buildSelector() {
      return new BehaviorSelectorNode(this.getChildNodes());
   }


   static {
      COMPOSE_STABILITY = BehaviorTreeBuilder.STABILITY_FLAGS;
   }
}
