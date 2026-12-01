package zip.nebula.client.event;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.Objects;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Consolidated InputEvents family. */
public final class InputEvents {
    private InputEvents() {}

    public static abstract class HandleKeybindsEvent extends ClientEvent implements DispatchableEvent {

       public static final class Pre extends HandleKeybindsEvent {
       }

       public static final class Post extends HandleKeybindsEvent {
       }
    }

    public static final class KeyPressedEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate cancellableDelegate = new CancellableDelegate();
       public final Key key;

       @Override
       public boolean isCancelled() {
          return this.cancellableDelegate.isCancelled();
       }

       public final Key getKey() {
          return this.key;
       }

       public KeyPressedEvent(Key key2) {
          this.key = key2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof KeyPressedEvent)) {
             return false;
          } else {
             KeyPressedEvent keyPressedEvent = (KeyPressedEvent)other;
             return Objects.equals(this.key, keyPressedEvent.key);
          }
       }

       @Override
       public String toString() {
          return "KeyPressedEvent(key=" + this.key + ")";
       }

       @Override
       public int hashCode() {
          return this.key.hashCode();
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

    public static final class KeyStateEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate cancellable = new CancellableDelegate();
       public final Key key;
       public final boolean state;

       public final boolean isState() {
          return this.state;
       }

       @Override
       public boolean isCancelled() {
          return this.cancellable.isCancelled();
       }

       public KeyStateEvent(Key key2, boolean state2) {
          this.key = key2;
          this.state = state2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof KeyStateEvent)) {
             return false;
          } else {
             KeyStateEvent keyStateEvent = (KeyStateEvent)other;
             return (Objects.equals(this.key, keyStateEvent.key)) && (this.state == keyStateEvent.state);
          }
       }

       @Override
       public String toString() {
          return "KeyStateEvent(key=" + this.key + ", state=" + this.state + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.key.hashCode();
          return idx * 31 + Boolean.hashCode(this.state);
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellable.setCancelled(flag);
       }

       @Override
       public void cancel() {
          this.cancellable.cancel();
       }

       public final Key getKey() {
          return this.key;
       }
    }

    public static final class RawKeyEvent extends ClientEvent implements DispatchableEvent {
       public final Key key;
       public final int action;
       public static final int STABILITY = 8;

       public final int getAction() {
          return this.action;
       }

       public final Key getKey() {
          return this.key;
       }

       public RawKeyEvent(Key key2, int action2) {
          this.key = key2;
          this.action = action2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof RawKeyEvent)) {
             return false;
          } else {
             RawKeyEvent rawKeyEvent = (RawKeyEvent)other;
             return (Objects.equals(this.key, rawKeyEvent.key)) && (this.action == rawKeyEvent.action);
          }
       }

       @Override
       public String toString() {
          return "RawKeyEvent(key=" + this.key + ", action=" + this.action + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.key.hashCode();
          return idx * 31 + Integer.hashCode(this.action);
       }
    }

    public static abstract class ClickInteractionEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate cancellableDelegate = new CancellableDelegate();
       public final HitResult hitResult;
       public static final int COMPOSE_STABILITY;
       public static int guardToken;

       public static void setGuardToken(int idx) {
          guardToken = idx;
       }

       public final HitResult getHitResult() {
          return this.hitResult;
       }

       @Override
       public boolean isCancelled() {
          return this.cancellableDelegate.isCancelled();
       }

       public static int getGuardToken() {
          return guardToken;
       }

       public ClickInteractionEvent(HitResult hitResult2) {
          this.hitResult = hitResult2;
       }

       static {
          if (getGuardSeed() == 0) {
             setGuardToken(93);
          }

          COMPOSE_STABILITY = 8;
       }

       @Override
       public void setCancelled(boolean flag) {
          this.cancellableDelegate.setCancelled(flag);
       }

       public static int getGuardSeed() {
          return 65;
       }

       @Override
       public void cancel() {
          this.cancellableDelegate.cancel();
       }

       public static final class PickBlock extends ClickInteractionEvent {

          public PickBlock(HitResult hitResult2) {
             super(hitResult2);
          }
       }

       public static final class ContinueAttack extends ClickInteractionEvent {

          public ContinueAttack(HitResult hitResult2) {
             super(hitResult2);
          }
       }

       public static final class StartAttack extends ClickInteractionEvent {

          public StartAttack(HitResult hitResult2) {
             super(hitResult2);
          }
       }

       public static final class StartUseItem extends ClickInteractionEvent {

          public StartUseItem(HitResult hitResult2) {
             super(hitResult2);
          }
       }
    }

    public static class PlayerInteractionEvent extends ClientEvent implements DispatchableEvent {
       public static final int COUNT;



       static {

          COUNT = ClientEvent.COUNT;
       }

       public static final class EntityAttack extends PlayerInteractionEvent implements CancellableEvent {
          public final CancellableDelegate cancellable = new CancellableDelegate();
          public final Vec3 position;
          public final LivingEntity targetEntity;

          @Override
          public boolean isCancelled() {
             return this.cancellable.isCancelled();
          }

          public EntityAttack() {
             this(null, null, 3, null);
          }

          public EntityAttack(Vec3 position2, LivingEntity targetEntity2) {
             this.position = position2;
             this.targetEntity = targetEntity2;
          }

          public EntityAttack(Vec3 vec, LivingEntity livingEntity, int idx, DefaultConstructorMarker defaultMarker) {
             if ((idx & 1) != 0) {
                vec = null;
             }

             if ((idx & 2) != 0) {
                livingEntity = null;
             }

             this(vec, livingEntity);
          }

          @Override
          public void setCancelled(boolean flag) {
             this.cancellable.setCancelled(flag);
          }

          @Override
          public void cancel() {
             this.cancellable.cancel();
          }
       }

       public static final class Variant extends PlayerInteractionEvent {
          public final Vec3 position;

          public Variant(Vec3 position2) {
             this.position = position2;
          }

          public final Vec3 getPosition() {
             return this.position;
          }
       }

       public static final class PrimaryEntityAttack extends PlayerInteractionEvent {
          public final Vec3 position;
          public final LivingEntity targetEntity;

          public PrimaryEntityAttack(Vec3 position2, LivingEntity targetEntity2) {
             this.position = position2;
             this.targetEntity = targetEntity2;
          }

          public final LivingEntity getTargetEntity() {
             return this.targetEntity;
          }
       }

       public static final class PrimaryVariant extends PlayerInteractionEvent {
       }

       public static final class SecondaryVariant extends PlayerInteractionEvent {
       }

       public static final class AlternateVariant extends PlayerInteractionEvent {
       }

       public static final class FallbackVariant extends PlayerInteractionEvent {
       }

       public static final class ExtendedVariant extends PlayerInteractionEvent {
       }

       public static final class InternalVariant extends PlayerInteractionEvent {
       }

       public static final class SecondaryEntityAttack extends PlayerInteractionEvent implements CancellableEvent {
          public final CancellableDelegate cancellable = new CancellableDelegate();
          public final Vec3 position;
          public final LivingEntity targetEntity;

          public SecondaryEntityAttack(Vec3 position2, LivingEntity targetEntity2) {
             this.position = position2;
             this.targetEntity = targetEntity2;
          }

          public SecondaryEntityAttack(Vec3 vec, LivingEntity livingEntity, int idx, DefaultConstructorMarker defaultMarker) {
             if ((idx & 1) != 0) {
                vec = null;
             }

             if ((idx & 2) != 0) {
                livingEntity = null;
             }

             this(vec, livingEntity);
          }

          public final LivingEntity getTargetEntity() {
             return this.targetEntity;
          }

          @Override
          public boolean isCancelled() {
             return this.cancellable.isCancelled();
          }

          @Override
          public void setCancelled(boolean flag) {
             this.cancellable.setCancelled(flag);
          }

          @Override
          public void cancel() {
             this.cancellable.cancel();
          }

          public SecondaryEntityAttack() {
             this(null, null, 3, null);
          }
       }

       public static final class DirectVariant extends PlayerInteractionEvent {
          public final boolean enabled;
          public final boolean primaryEnabled;

          public final boolean isEnabled() {
             return this.enabled;
          }

          public final boolean isPrimaryEnabled() {
             return this.primaryEnabled;
          }

          public DirectVariant() {
             this(false, false, 3, null);
          }

          public DirectVariant(boolean enabled2, boolean primaryEnabled2) {
             this.enabled = enabled2;
             this.primaryEnabled = primaryEnabled2;
          }

          public DirectVariant(boolean flag, boolean primaryEnabled, int idx, DefaultConstructorMarker defaultMarker) {
             if ((idx & 1) != 0) {
                flag = false;
             }

             if ((idx & 2) != 0) {
                primaryEnabled = false;
             }

             this(flag, primaryEnabled);
          }
       }

       public static final class AlternateEntityAttack extends PlayerInteractionEvent {
          public final Entity entity;

          public AlternateEntityAttack(Entity entity2) {
             this.entity = entity2;
          }

          public final Entity getEntity() {
             return this.entity;
          }
       }

       public static final class FallbackEntityAttack extends PlayerInteractionEvent {
          public final LivingEntity targetEntity;

          public final LivingEntity getTargetEntity() {
             return this.targetEntity;
          }

          public FallbackEntityAttack(LivingEntity targetEntity2) {
             this.targetEntity = targetEntity2;
          }
       }
    }

    public static final class ScreenMouseClickedEvent extends ClientEvent implements DispatchableEvent, CancellableEvent {
       public final CancellableDelegate cancellableDelegate = new CancellableDelegate();
       public final Screen screen;
       public final MouseButtonEvent click;
       public final boolean doubled;

       public final MouseButtonEvent getClick() {
          return this.click;
       }

       public final Screen getScreen() {
          return this.screen;
       }

       @Override
       public boolean isCancelled() {
          return this.cancellableDelegate.isCancelled();
       }

       public ScreenMouseClickedEvent(Screen screen2, MouseButtonEvent click2, boolean doubled2) {
          this.screen = screen2;
          this.click = click2;
          this.doubled = doubled2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof ScreenMouseClickedEvent)) {
             return false;
          } else {
             ScreenMouseClickedEvent screenMouseClickedEvent = (ScreenMouseClickedEvent)other;
             if (!Objects.equals(this.screen, screenMouseClickedEvent.screen)) {
                return false;
             } else {
                return (Objects.equals(this.click, screenMouseClickedEvent.click)) && (this.doubled == screenMouseClickedEvent.doubled);
             }
          }
       }

       @Override
       public String toString() {
          boolean doubled2 = this.doubled;
          MouseButtonEvent click2 = this.click;
          Screen screen2 = this.screen;
          return "ScreenMouseClickedEvent(screen=" + screen2 + ", click=" + click2 + ", doubled=" + doubled2 + ")";
       }

       @Override
       public int hashCode() {
          int idx = this.screen.hashCode();
          idx = idx * 31 + this.click.hashCode();
          return idx * 31 + Boolean.hashCode(this.doubled);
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
