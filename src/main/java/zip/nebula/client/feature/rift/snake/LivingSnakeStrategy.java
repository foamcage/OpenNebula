package zip.nebula.client.feature.rift.snake;


public interface LivingSnakeStrategy {
   LivingMetalSnakeTracker getActiveSnake();

   default boolean hasActiveSnake() {
      return this.getActiveSnake() != null;
   }

   boolean isEngaged();

   String getStatusText();

   void tick();

   default void onBlockBroken() {
   }

   default void onMetalHeartCollected() {
   }

   void reset();
}
