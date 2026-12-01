package zip.nebula.client.event;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import net.minecraft.network.chat.Component;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;

/** Consolidated FailsafeEvents family. */
public final class FailsafeEvents {
    private FailsafeEvents() {}

    public static final class FailsafeAlertEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate cancellableDelegate;
       public final String reason;
       public final FailsafeAlertEvent.Severity severity;
       public final Object payload;

       public final String getReason() {
          return this.reason;
       }

       @Override
       public boolean isCancelled() {
          return this.cancellableDelegate.isCancelled();
       }

       public final FailsafeAlertEvent.Severity getSeverity() {
          return this.severity;
       }

       public FailsafeAlertEvent(String reason2, FailsafeAlertEvent.Severity severity2, Object payload2) {
          super();
          this.cancellableDelegate = new CancellableDelegate();
          this.reason = reason2;
          this.severity = severity2;
          this.payload = payload2;
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellableDelegate.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellableDelegate.cancel();
       }

       public final Object getPayload() {
          return this.payload;
       }

       public static enum Severity {
          Minor,
          Major,
          Griefing;

          public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());



       }
    }

    public static final class FailsafeDisconnectEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate entry = new CancellableDelegate();
       public final Component component;

       public FailsafeDisconnectEvent(Component component2) {
          this.component = component2;
       }

       @Override
       public boolean isCancelled() {
          return this.entry.isCancelled();
       }

       @Override
       public void setCancelled(boolean flag) {
          this.entry.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.entry.cancel();
       }
    }

    public static final class FailsafeTriggerEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate cancellationDelegate = new CancellableDelegate();
       public final FailsafeDetector detector;
       public final Object triggerContext;

       public final Object getTriggerContext() {
          return this.triggerContext;
       }

       @Override
       public boolean isCancelled() {
          return this.cancellationDelegate.isCancelled();
       }

       public FailsafeTriggerEvent(FailsafeDetector detector2, Object triggerContext2) {
          this.detector = detector2;
          this.triggerContext = triggerContext2;
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellationDelegate.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellationDelegate.cancel();
       }

       public final FailsafeDetector getDetector() {
          return this.detector;
       }
    }

    public static final class PlayerDeathFailsafeEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate cancellableDelegate = new CancellableDelegate();

       @Override
       public boolean isCancelled() {
          return this.cancellableDelegate.isCancelled();
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellableDelegate.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellableDelegate.cancel();
       }
    }

    public static final class WarpOutFailsafeEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate cancellableDelegate = new CancellableDelegate();

       @Override
       public boolean isCancelled() {
          return this.cancellableDelegate.isCancelled();
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellableDelegate.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellableDelegate.cancel();
       }
    }
}
