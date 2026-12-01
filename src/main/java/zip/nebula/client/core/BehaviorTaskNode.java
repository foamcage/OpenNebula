package zip.nebula.client.core;

public abstract class BehaviorTaskNode {
   public static final int COMPOSE_STABILITY;
   public static String[] flowGuardTokens;

   public static String[] getFlowGuardTokens() {
      return flowGuardTokens;
   }

   public abstract BehaviorTaskRunner createExecutor(BehaviorTreeBlackboard behaviorTreeBlackboard);

   static {
      if (getFlowGuardTokens() == null) {
         setFlowGuardTokens(new String[5]);
      }

      COMPOSE_STABILITY = 8;
   }

   public static void setFlowGuardTokens(String[] strs) {
      flowGuardTokens = strs;
   }
}
