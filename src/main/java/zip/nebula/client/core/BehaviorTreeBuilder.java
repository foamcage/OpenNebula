package zip.nebula.client.core;

import java.util.ArrayList;
import java.util.List;

public abstract class BehaviorTreeBuilder {
   public final List items = new ArrayList();
   public static final int STABILITY_FLAGS = 0;

   public final void addChildNode(BehaviorTaskNode behaviorTaskNode) {
      this.items.add(behaviorTaskNode);
   }

   public final void appendChildNode(BehaviorTaskNode behaviorTaskNode) {
      this.addChildNode(behaviorTaskNode);
   }

   public final List getChildNodes() {
      return this.items;
   }
}
