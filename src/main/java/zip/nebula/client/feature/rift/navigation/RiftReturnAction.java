package zip.nebula.client.feature.rift.navigation;

import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.api.MacroTravelTask;

import zip.nebula.client.feature.rift.RiftReturnFeature;
public final class RiftReturnAction implements MacroTravelTask {
   public final RiftWarpDestination tHEINTRUDER;
   public final String text;
   public final boolean enabled;
   public final Function0 actionCallback;

   @Override
   public void start(Function0 action, Function1 callback) {
      if ((Boolean)this.actionCallback.invoke()) {
         action.invoke();
      } else {
         RiftReturnFeature.INSTANCE
            .handleRiftReturn(
               this.tHEINTRUDER, new RiftReturnSettings(((kotlin.jvm.functions.Function1) str -> RiftReturnAction.resolveRiftReturn(this, action, callback, (java.lang.String) str)), ((kotlin.jvm.functions.Function1) str -> RiftReturnAction.resolveTransformCallback(callback, (java.lang.String) str)), this.enabled)
            );
      }
   }

   public static final Unit resolveTransformCallback(Function1 callback, String str) {
      callback.invoke(str);
      return Unit.INSTANCE;
   }

   public static final Unit resolveRiftReturn(RiftReturnAction riftReturnAction, Function0 action, Function1 callback, String str) {
      if ((Boolean)riftReturnAction.actionCallback.invoke()) {
         action.invoke();
      } else {
         callback.invoke("Rift Return ended outside of " + riftReturnAction.text);
      }

      return Unit.INSTANCE;
   }

   @Override
   public void cancel() {
      RiftReturnFeature.INSTANCE.stopIfRunning();
   }

   public RiftReturnAction(RiftWarpDestination tHEINTRUDER2, String text2, boolean enabled2, Function0 actionCallback2) {
      this.tHEINTRUDER = tHEINTRUDER2;
      this.text = text2;
      this.enabled = enabled2;
      this.actionCallback = actionCallback2;
   }

   public RiftReturnAction(RiftWarpDestination riftWarpDestination, String str, boolean flag, Function0 action, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      this(riftWarpDestination, str, flag, action);
   }

   public RiftReturnAction(RiftWarpDestination riftWarpDestination, String str, kotlin.jvm.functions.Function0 action) {
      this(riftWarpDestination, str, false, action, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
