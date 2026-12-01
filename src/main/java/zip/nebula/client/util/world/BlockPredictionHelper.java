package zip.nebula.client.util.world;

import kotlin.Unit;
import kotlin.jdk7.AutoCloseableKt;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import net.minecraft.network.protocol.Packet;
import zip.nebula.client.mixins.accessor.ClientLevelAccessor;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class BlockPredictionHelper {
   public static final void sendPredictedAction(ClientLevel level, PredictiveAction predictiveAction) {
      AutoCloseable autoCloseable = ((ClientLevelAccessor)level).nebulaClient$getBlockStatePredictionHandler().startPredicting();
      Throwable ex = null;

      try {
         BlockStatePredictionHandler blockStatePredictionHandler = (BlockStatePredictionHandler)autoCloseable;
         int idx = blockStatePredictionHandler.currentSequence();
         Packet packet = predictiveAction.predict(idx);
         MinecraftAccessor.getInstance().getConnection().send(packet);
      } catch (Throwable throwable) {
         ex = throwable;
         throw throwable;
      } finally {
         AutoCloseableKt.closeFinally(autoCloseable, ex);
      }
   }
}
