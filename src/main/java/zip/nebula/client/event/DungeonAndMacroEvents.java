package zip.nebula.client.event;

import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.feature.dungeonutils.secret.DungeonSecretKind;
import zip.nebula.client.model.MacroInterruptType;

/** Consolidated DungeonAndMacroEvents family. */
public final class DungeonAndMacroEvents {
    private DungeonAndMacroEvents() {}

    public static final class DungeonBatDetectedEvent extends ClientEvent {
       public final Vec3 pos;

       public DungeonBatDetectedEvent(Vec3 pos2) {
          this.pos = pos2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof DungeonBatDetectedEvent)) {
             return false;
          } else {
             DungeonBatDetectedEvent dungeonBatDetectedEvent = (DungeonBatDetectedEvent)other;
             return Objects.equals(this.pos, dungeonBatDetectedEvent.pos);
          }
       }

       @Override
       public String toString() {
          return "DungeonBatDetectedEvent(pos=" + this.pos + ")";
       }

       @Override
       public int hashCode() {
          return this.pos.hashCode();
       }
    }

    public static final class DungeonSectionCompletionEvent extends ClientEvent {
       public final String name;
       public final String type;
       public static final int count = ClientEvent.COUNT;

       public final String getType() {
          return this.type;
       }

       public final String getName() {
          return this.name;
       }

       public DungeonSectionCompletionEvent(String name2, String type2) {
          this.name = name2;
          this.type = type2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof DungeonSectionCompletionEvent)) {
             return false;
          } else {
             DungeonSectionCompletionEvent dungeonSectionCompletionEvent = (DungeonSectionCompletionEvent)other;
             return (Objects.equals(this.name, dungeonSectionCompletionEvent.name)) && (Objects.equals(this.type, dungeonSectionCompletionEvent.type));
          }
       }

       @Override
       public String toString() {
          return "DungeonSectionCompletionEvent(name=" + this.name + ", type=" + this.type + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.name.hashCode();
          return idx * 31 + this.type.hashCode();
       }
    }

    public static final class SecretClickedEvent extends ClientEvent {
       public final BlockPos pos;

       public SecretClickedEvent(BlockPos pos2) {
          this.pos = pos2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof SecretClickedEvent)) {
             return false;
          } else {
             SecretClickedEvent secretClickedEvent = (SecretClickedEvent)other;
             return Objects.equals(this.pos, secretClickedEvent.pos);
          }
       }

       @Override
       public String toString() {
          return "SecretClickedEvent(pos=" + this.pos + ")";
       }

       @Override
       public int hashCode() {
          return this.pos.hashCode();
       }
    }

    public static final class SecretCollectedEvent extends ClientEvent {
       public final DungeonSecretKind type;
       public final Vec3 pos;
       public final Integer collectorId;

       public final Integer getCollectorId() {
          return this.collectorId;
       }

       public final DungeonSecretKind getType() {
          return this.type;
       }

       public SecretCollectedEvent(DungeonSecretKind dungeonSecretKind, Vec3 vec, Integer intVal, int idx, DefaultConstructorMarker defaultMarker) {
          if ((idx & 4) != 0) {
             intVal = null;
          }

          this(dungeonSecretKind, vec, intVal);
       }

       public SecretCollectedEvent(DungeonSecretKind type2, Vec3 pos2, Integer collectorId2) {
          super();
          this.type = type2;
          this.pos = pos2;
          this.collectorId = collectorId2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof SecretCollectedEvent)) {
             return false;
          } else {
             SecretCollectedEvent secretCollectedEvent = (SecretCollectedEvent)other;
             if (this.type != secretCollectedEvent.type) {
                return false;
             } else {
                return (Objects.equals(this.pos, secretCollectedEvent.pos)) && (Objects.equals(this.collectorId, secretCollectedEvent.collectorId));
             }
          }
       }

       @Override
       public String toString() {
          Integer collectorId2 = this.collectorId;
          Vec3 pos2 = this.pos;
          DungeonSecretKind type2 = this.type;
          return "SecretCollectedEvent(type=" + type2 + ", pos=" + pos2 + ", collectorId=" + collectorId2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.type.hashCode();
          idx = idx * 31 + this.pos.hashCode();
          return idx * 31 + (this.collectorId == null ? 0 : this.collectorId.hashCode());
       }

       public final Vec3 getPos() {
          return this.pos;
       }

       public SecretCollectedEvent(DungeonSecretKind dungeonSecretKind, Vec3 vec) {
          this(dungeonSecretKind, vec, (Integer) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null);
       }
    }

    public static abstract class MacroLifecycleEvent extends ClientEvent implements DispatchableEvent {
       public final MacroBase macro;
       public final MacroBase getMacro() {
          return this.macro;
       }



       public MacroLifecycleEvent(MacroBase macro2) {
          this.macro = macro2;
       }



       public static final class PauseChanged extends MacroLifecycleEvent {
          public final MacroInterruptType previousReason;
          public final MacroInterruptType newReason;

          public final MacroInterruptType getNewReason() {
             return this.newReason;
          }

          public final MacroInterruptType getPreviousReason() {
             return this.previousReason;
          }

          public PauseChanged(MacroBase macroBase, MacroInterruptType previousReason2, MacroInterruptType newReason2) {
             super(macroBase);
             this.previousReason = previousReason2;
             this.newReason = newReason2;
          }
       }

       public static final class Started extends MacroLifecycleEvent {

          public Started(MacroBase macroBase) {
             super(macroBase);
          }
       }

       public static final class Starting extends MacroLifecycleEvent implements CancellableEvent {
          public final CancellableDelegate cancellationDelegate = new CancellableDelegate();

          @Override
          public boolean isCancelled() {
             return this.cancellationDelegate.isCancelled();
          }

          public Starting(MacroBase macroBase) {
             super(macroBase);
          }

          @Override
          public void setCancelled(boolean flag) {
             this.cancellationDelegate.setCancelled(flag);
          }

          @Override
          public void cancel() {
             this.cancellationDelegate.cancel();
          }
       }

       public static final class Stopped extends MacroLifecycleEvent {
          public final MacroLifecycleManager.Mode stopReason;

          public final MacroLifecycleManager.Mode getStopReason() {
             return this.stopReason;
          }

          public Stopped(MacroBase macroBase, MacroLifecycleManager.Mode stopReason2) {
             super(macroBase);
             this.stopReason = stopReason2;
          }
       }

       public static final class Resumed extends MacroLifecycleEvent {

          public Resumed(MacroBase macroBase) {
             super(macroBase);
          }
       }
    }

    public static final class RouteCompleteEvent extends ClientEvent implements DispatchableEvent {
    }

    public static abstract class SchedulerBreakEvent extends ClientEvent implements DispatchableEvent {
       @JvmField
       public static final int COUNTER = ClientEvent.COUNT;

       public static final class BreakStarted extends SchedulerBreakEvent {
          @JvmField
          public static final int COUNTER = ClientEvent.COUNT;
       }

       public static final class BreakEnded extends SchedulerBreakEvent {
          @JvmField
          public static final int COUNTER = ClientEvent.COUNT;
       }
    }
}
