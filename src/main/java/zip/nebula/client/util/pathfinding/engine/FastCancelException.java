package zip.nebula.client.util.pathfinding.engine;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.JvmField;

public final class FastCancelException extends Exception {

   @Override
   public Throwable fillInStackTrace() {
      return this;
   }
}
