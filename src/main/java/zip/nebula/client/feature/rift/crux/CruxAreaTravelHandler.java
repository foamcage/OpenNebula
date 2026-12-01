package zip.nebula.client.feature.rift.crux;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.internal.StabilityInferred;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.BooleanRef;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.core.TickSchedulerUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

import zip.nebula.client.feature.rift.CruxMacroFeature;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
public final class CruxAreaTravelHandler implements MacroTravelTask {
   public final RiftCruxMobType cruxMob;
   public final String label;
   public final RiftReturnAction riftTravelHelper;
   public boolean active;

   public CruxAreaTravelHandler(RiftCruxMobType cruxMob2) {
      this.cruxMob = cruxMob2;
      this.label = this.cruxMob.getRiftZone().getLabel();
      this.riftTravelHelper = new RiftReturnAction(
         this.cruxMob.getRiftWarpDestination(), this.label, this.cruxMob.isEnabled(), ((kotlin.jvm.functions.Function0) () -> CruxAreaTravelHandler.canCruxAreaTravelHandler(this))
      );
   }

   @Override
   public void start(Function0 action, Function1 callback) {
      if (this.cruxMob.isReadyPrimary()) {
         action.invoke();
      } else {
         Function0 action2;
         Function1 callback2;
         boolean flag;
         label33: {
            this.active = true;
            action2 = ((kotlin.jvm.functions.Function0) () -> CruxAreaTravelHandler.dispatchCruxAreaTravelHandler(this, action));
            callback2 = ((kotlin.jvm.functions.Function1) str -> CruxAreaTravelHandler.dispatchCruxAreaTravelHandler(this, callback, (java.lang.String) str));
            this.handleActionCallback(action2);
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               Vec3 vec = player.position();
               if (vec != null) {
                  Vec3 vec2 = vec;
                  flag = vec2.distanceTo(WorldUtils.centerOf(this.cruxMob.getBlockPos())) <= 64.0;
                  break label33;
               }
            }

            flag = false;
         }

         boolean matched = flag;
         if (!matched) {
            this.handleActionCallback(action2, callback2);
         } else {
            final kotlin.jvm.functions.Function0 captured1 = action2;
            final kotlin.jvm.functions.Function1 captured2 = callback2;
            this.dispatchActionCallback(action2, ((kotlin.jvm.functions.Function1) str -> CruxAreaTravelHandler.handleCruxAreaTravelHandler(this, captured1, captured2, (java.lang.String) str)));
         }
      }
   }

   @Override
   public void cancel() {
      this.active = false;
      this.riftTravelHelper.cancel();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
   }

   private void handleActionCallback(Function0 action) {
      BooleanRef booleanRef = new BooleanRef();
      TickSchedulerUtils.repeatWhile(
         TickScheduler.COMPANION.getPreTickScheduler(), ((kotlin.jvm.functions.Function0) () -> CruxAreaTravelHandler.canCruxAreaTravelHandlerNow(this)), ((kotlin.jvm.functions.Function0) () -> CruxAreaTravelHandler.handleCruxAreaTravelHandler(this, booleanRef, action))
      );
   }

   private void handleActionCallback(Function0 action, Function1 callback) {
      this.riftTravelHelper.start(((kotlin.jvm.functions.Function0) () -> CruxAreaTravelHandler.handleCruxAreaTravelHandlerAlt(this, action, callback)), callback);
   }

   private void dispatchActionCallback(Function0 action, Function1 callback) {
      if (this.cruxMob.isReadyPrimary()) {
         action.invoke();
      } else {
         SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(this.cruxMob.getBlockPos());
         WalkSettings walkSettings = new WalkSettings(
            null, false, null, false, this.cruxMob.isEnabled(), false, null, null, false, 0.0, null, 2031, null
         );
         Runnable task = () -> CruxAreaTravelHandler.dispatchTheWalk(this, action, callback);
         PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            spatialTarget,
            null,
            new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> CruxAreaTravelHandler.dispatchHandlerCallback(callback, this, (java.lang.String) str)), walkSettings),
            null,
            10,
            null
         );
      }
   }

   public static final boolean canCruxAreaTravelHandler(CruxAreaTravelHandler cruxAreaTravelHandler) {
      return cruxAreaTravelHandler.cruxMob.isReadyPrimary() || cruxAreaTravelHandler.cruxMob.isReady();
   }

   public static final Unit dispatchCruxAreaTravelHandler(CruxAreaTravelHandler cruxAreaTravelHandler, Function0 action) {
      cruxAreaTravelHandler.active = false;
      action.invoke();
      return Unit.INSTANCE;
   }

   public static final Unit dispatchCruxAreaTravelHandler(CruxAreaTravelHandler cruxAreaTravelHandler, Function1 callback, String str) {
      cruxAreaTravelHandler.active = false;
      callback.invoke(str);
      return Unit.INSTANCE;
   }

   public static final Unit handleCruxAreaTravelHandler(CruxAreaTravelHandler cruxAreaTravelHandler, Function0 action, Function1 callback, String str) {
      String macroName = CruxMacroFeature.INSTANCE.getMacroName();
      String label2 = cruxAreaTravelHandler.label;
      String label3 = cruxAreaTravelHandler.cruxMob.getRiftWarpDestination().getLabel();
      String text = label2;
      NebulaChatLogger.logText(macroName, "Couldn't walk back into " + text + " (" + str + "), going through " + label3);
      cruxAreaTravelHandler.handleActionCallback(action, callback);
      return Unit.INSTANCE;
   }

   public static final boolean canCruxAreaTravelHandlerNow(CruxAreaTravelHandler cruxAreaTravelHandler) {
      return cruxAreaTravelHandler.active;
   }

   public static final Unit handleCruxAreaTravelHandler(CruxAreaTravelHandler cruxAreaTravelHandler, BooleanRef booleanRef, Function0 action) {
      if (!cruxAreaTravelHandler.cruxMob.isReadyPrimary()) {
         return Unit.INSTANCE;
      } else if (PathfindingEngine.INSTANCE.shouldPathfindingEngineDirect()) {
         if (!booleanRef.element) {
            NebulaChatLogger.logText(
               CruxMacroFeature.INSTANCE.getMacroName(), "The scoreboard shows " + cruxAreaTravelHandler.label + ", stopping the travel once the jump lands"
            );
         }

         booleanRef.element = true;
         return Unit.INSTANCE;
      } else {
         NebulaChatLogger.logText(CruxMacroFeature.INSTANCE.getMacroName(), "The scoreboard shows " + cruxAreaTravelHandler.label + ", stopping the travel");
         cruxAreaTravelHandler.cancel();
         action.invoke();
         return Unit.INSTANCE;
      }
   }

   public static final Unit handleCruxAreaTravelHandlerAlt(CruxAreaTravelHandler cruxAreaTravelHandler, Function0 action, Function1 callback) {
      cruxAreaTravelHandler.dispatchActionCallback(action, callback);
      return Unit.INSTANCE;
   }

   public static final void dispatchTheWalk(CruxAreaTravelHandler cruxAreaTravelHandler, Function0 action, Function1 callback) {
      if (cruxAreaTravelHandler.cruxMob.isReadyPrimary()) {
         action.invoke();
      } else {
         callback.invoke("The walk to " + cruxAreaTravelHandler.label + " ended outside of it.");
      }
   }

   public static final Unit dispatchHandlerCallback(Function1 callback, CruxAreaTravelHandler cruxAreaTravelHandler, String str) {
      callback.invoke("Couldn't walk to " + cruxAreaTravelHandler.label + ": " + str);
      return Unit.INSTANCE;
   }

}
