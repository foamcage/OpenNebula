package zip.nebula.client.feature.foraging;

import zip.nebula.client.event.RenderEvents.Render3DEvent;

public interface ForagingTreeStrategy {
   boolean needsNewTreeTarget();

   ForagingTreeCluster getActiveTreeTarget();

   String getStrategyStatusText();

   void tickTreeMovement();

   void renderTreeOverlay(Render3DEvent render3DEvent);

   void resetTreeState();

   void tickTreeChopping();

   void stopTreeStrategy();
}
