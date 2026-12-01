package zip.nebula.client.feature.inventoryqol.custom;

import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;

public final class OverlayActionCallbacks {
   public final Function2 function;
   public final Function1 functionPrimary;
   public final Function0 functionSecondary;

   public OverlayActionCallbacks(Function2 function2, Function1 functionPrimary2, Function0 functionSecondary2) {
      this.function = function2;
      this.functionPrimary = functionPrimary2;
      this.functionSecondary = functionSecondary2;
   }

   public final Function2 getFunction() {
      return this.function;
   }

   public final Function1 getFunctionPrimary() {
      return this.functionPrimary;
   }

   public final Function0 getFunctionSecondary() {
      return this.functionSecondary;
   }
}
