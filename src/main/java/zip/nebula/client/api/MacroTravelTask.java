package zip.nebula.client.api;

import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;

public interface MacroTravelTask {
   void start(Function0 action, Function1 callback);

   void cancel();
}
