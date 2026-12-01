package zip.nebula.client.event;

import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Reflection;
import me.kbrewster.eventbus.EventBus;
import me.kbrewster.eventbus.invokers.LMFInvoker;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class ClientEventBus {
   public static final ClientEventBus INSTANCE = new ClientEventBus();
   public static final EventBus eventBus = KotlinReflectBridge.newSynthetic(EventBus.class, "(Lme/kbrewster/eventbus/invokers/InvokerType;Lme/kbrewster/eventbus/exception/ExceptionHandler;ZILkotlin/jvm/internal/DefaultConstructorMarker;)V", new LMFInvoker(), ((me.kbrewster.eventbus.exception.ExceptionHandler) ClientEventBus::processWhileHandling), false, 4, null);

   @JvmStatic
   public static final boolean postEvent(ClientEvent clientEvent) {
      eventBus.post(clientEvent);
      return (clientEvent instanceof CancellableEvent) && ((clientEvent instanceof CancellableEvent ? (CancellableEvent)clientEvent : null).isCancelled());
   }

   @JvmStatic
   public static final void processPayload(Object obj) {
      eventBus.unregister(obj);
   }

   @JvmStatic
   public static final void processPayloadPrimary(Object obj) {
      eventBus.register(obj);
   }

   public static final void processWhileHandling(Object obj, Exception ex) {
      if (obj instanceof DispatchableEvent) {
         NebulaRuntime.resetText("Error while handling " + Reflection.getOrCreateKotlinClass(obj.getClass()).getSimpleName() + " event", ex);
      } else {
         throw KotlinResultUtils.sneakyThrow(ex);
      }
   }
}
