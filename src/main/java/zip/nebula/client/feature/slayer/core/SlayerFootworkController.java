package zip.nebula.client.feature.slayer.core;

import java.util.List;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.util.Mth;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class SlayerFootworkController {
   public static final SlayerFootworkController.Companion COMPANION = new SlayerFootworkController.Companion(null);
   public final String text;
   public WalkPathExecutor.Controls stateValue;
   public boolean enabled;
   public boolean primaryEnabled;
   public static final List items;

   @Subscribe(
      priority = -40
   )
   public final void onStart(ClientTickEvent.Start start) {
      WalkPathExecutor.Controls stateValue2 = this.stateValue;
      if (stateValue2 != null != this.primaryEnabled) {
         NebulaChatLogger.logText(this.text, stateValue2 != null ? "Footwork took the keys" : "Footwork released the keys");
      }

      this.primaryEnabled = stateValue2 != null;
      if (stateValue2 != null) {
         stateValue2.processTarget();
         this.enabled = true;
      }
   }

   @Subscribe(
      priority = 4096
   )
   public final void onStartAlt(ClientTickEvent.Start start) {
      this.stateValue = null;
      if (this.enabled) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         this.enabled = false;
      }
   }

   public static final List getItems() {
      return items;
   }

   @Subscribe(
      priority = -40
   )
   public final void onPost(HandleKeybindsEvent.Post post) {
      if (this.enabled) {
         if (this.stateValue != null) {
            this.stateValue.processTarget();
         }
      }
   }

   public final void setStateValue(WalkPathExecutor.Controls stateValue2) {
      this.stateValue = stateValue2;
   }

   public SlayerFootworkController(String text2) {
      this.text = text2;
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(1, 0),
         TuplesKt.to(1, 1),
         TuplesKt.to(0, 1),
         TuplesKt.to(-1, 1),
         TuplesKt.to(-1, 0),
         TuplesKt.to(-1, -1),
         TuplesKt.to(0, -1),
         TuplesKt.to(1, -1)
      };
      items = CollectionsKt.listOf(pairs);
   }

   public final void processTarget() {
      if (this.enabled) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      }

      if (this.primaryEnabled) {
         NebulaChatLogger.logText(this.text, "Footwork released the keys (reset)");
      }

      this.enabled = false;
      this.primaryEnabled = false;
      this.stateValue = null;
   }

   public static final class Companion {
      public final PlayerPhysicsSimulator getPosition() {
         PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
         playerPhysicsSimulator.applyPlayer(MinecraftAccessor.getPlayer());
         playerPhysicsSimulator.setCachedEnabled(true);
         return playerPhysicsSimulator;
      }

      public final List getItems() {
         return SlayerFootworkController.getItems();
      }

      public final Pair computePair(float floatVal, double doubleVal, double doubleVal2, double doubleVal3) {
         double value = this.computeDistance(floatVal, doubleVal, doubleVal2);
         int idx = (int)Math.floor(value / 45.0);
         double value2 = doubleVal3 + Math.sin(Math.toRadians((double)idx * 45.0 - value));
         double value3 = doubleVal3 + Math.sin(Math.toRadians((double)(idx + 1) * 45.0 - value));
         return Math.abs(value3) < Math.abs(value2)
            ? TuplesKt.to(this.getItems().get(Math.floorMod(idx + 1, this.getItems().size())), value3)
            : TuplesKt.to(this.getItems().get(Math.floorMod(idx, this.getItems().size())), value2);
      }

      private double computeDistance(float floatVal, double doubleVal, double doubleVal2) {
         double value = Math.toRadians((double)floatVal);
         return Math.toDegrees(Math.atan2(Math.cos(value) * doubleVal + Math.sin(value) * doubleVal2, -Math.sin(value) * doubleVal + Math.cos(value) * doubleVal2));
      }

      public final Pair resolvePair(float floatVal, double doubleVal, double doubleVal2, WalkPathExecutor.Controls controls) {
         double value = this.computeDistance(floatVal, doubleVal, doubleVal2);
         int idx = this.getItems().indexOf(TuplesKt.to(controls.getForward(), controls.getStrafe()));
         int index = idx >= 0 && Math.abs(Mth.wrapDegrees(value - (double)idx * 45.0)) < 45.0
            ? idx
            : Math.floorMod(MathKt.roundToInt(value / 45.0), this.getItems().size());
         return (Pair)this.getItems().get(index);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public Companion() {
      }
   }
}
