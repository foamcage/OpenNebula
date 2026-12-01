package zip.nebula.client.feature.slayer;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.event.ClientEventBus;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
public final class BloodfiendOublietteTravel implements MacroTravelTask {
   public final Function0 callback;
   public final RiftReturnAction riftReturnEnded;
   public final MeleeCombatStrategy jump;
   public final FireVeilController.CombatSettings entry;
   public final PathfindingEngine.Settings secondaryEntry;
   public final CooldownTimer cooldownTimer;
   public Function0 secondaryCallback;
   public Function1 handler;
   public static final AABB bounds = new AABB(201.0, 80.0, 108.0, 234.0, 85.0, 133.0);
   public static final BlockPos blockPos = new BlockPos(233, 82, 120);
   public static final VecPathTarget altEntry = SpatialTargetFactory.fromVec3(new Vec3(230.5, 92.0, 116.5));
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

   public static final Unit resolveBloodfiendOubliette(BloodfiendOublietteTravel bloodfiendOublietteTravel, String str) {
      bloodfiendOublietteTravel.updateOublietteTravel();
      return Unit.INSTANCE;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xf88cc0} ({@code Java_zip_nebula_client_IIIlIlIIIIIlIIllllllIIlIIlllIIllIlllIlIlIllIllIlIllIIllIlIllllII__00024obliqa})
    * Original Class: {@code zip/nebula/client/IIIlIlIIIIIlIIllllllIIlIIlllIIllIlllIlIlIllIllIlIllIIllIlIllllII}
    * @jniSymbol {@code IIlIIIllllIlIlllIllIlllIllllIIlIlllllIIllIIIIIllIlIIlllIlIIlIllI}
    */
   @Override
   public native void start(Function0 action, Function1 callback2);

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      this.updateSecondaryCallback();
   }

   private void updateSecondaryCallback() {
      if (this.secondaryCallback != null && this.handler != null) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            ClientLevel level = MinecraftAccessor.getLevel();
            if (level != null) {
               ClientLevel level2 = level;
               if (SkyBlockProfileTracker.INSTANCE.isAltActive()) {
                  if (!CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
                     if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
                        this.cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
                        this.updateRiftReturn();
                        return;
                     }

                     if (!Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Oubliette")) {
                        this.updateOublietteTravel();
                        return;
                     }

                     this.cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
                  }

                  if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT && Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Oubliette")) {
                     if (MinecraftAccessor.getInstance().gui.screen() != null || MinecraftAccessor.getInstance().gui.overlay() != null) {
                        this.updateOublietteTravel();
                     } else if (PathfindingMapCache.INSTANCE.isActive()) {
                        CombatTarget fb = FireVeilController.INSTANCE.getFB();
                        LivingEntity livingEntity = fb != null ? fb.getTargetEntity() : null;
                        Zombie zombie = livingEntity instanceof Zombie ? (Zombie)livingEntity : null;
                        Zombie zombie2;
                        if (livingEntity instanceof Zombie) {
                           Zombie zombie3 = zombie;
                           zombie2 = FireVeilController.INSTANCE.isRunning() && this.canHandleZombie(zombie3) ? zombie3 : null;
                        } else {
                           zombie2 = null;
                        }

                        Zombie zombie4 = zombie2;
                        if (zombie4 == null) {
                           double POSITIVE_INFINITY = Double.POSITIVE_INFINITY;

                           for (Zombie zombie5 : level2.getEntitiesOfClass(Zombie.class, bounds)) {
                              if (this.canHandleZombie(zombie5)) {
                                 double distSq = player2.distanceToSqr(zombie5);
                                 if (!(distSq >= POSITIVE_INFINITY)) {
                                    zombie4 = zombie5;
                                    POSITIVE_INFINITY = distSq;
                                 }
                              }
                           }
                        }

                        if (zombie4 != null) {
                           int idx = SlayerMainFeature.INSTANCE.getKillingMobsWeaponSlot().intValue() - 1;
                           if (!(0 <= idx) || (idx >= 9)) {
                              this.updateHandler("The Slayer mob weapon slot is not configured");
                           } else {
                              if (!HotbarSlotStack.INSTANCE.isCount(idx, "slayer-bloodfiend-travel")) {
                                 HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "slayer-bloodfiend-travel", null, 4, null);
                              }

                              FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(zombie4), this.entry);
                           }
                        } else {
                           FireVeilController.INSTANCE.stopIfRunning();
                           HotbarSlotStack.INSTANCE.applyText("slayer-bloodfiend-travel");
                           if (level2.isLoaded(blockPos) && level2.getBlockState(blockPos).isAir()) {
                              PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, altEntry, null, this.secondaryEntry, null, 10, null);
                           } else {
                              PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                           }
                        }
                     }
                  } else {
                     if ((Boolean)this.callback.invoke()) {
                        this.updateSecondaryCallbackSecondary();
                     } else {
                        this.updateRiftReturn();
                     }
                  }
               }
            }
         }
      }
   }

   public static final Unit resolveBloodfiendOublietteSecondary(BloodfiendOublietteTravel bloodfiendOublietteTravel, String str) {
      bloodfiendOublietteTravel.updateOublietteTravel();
      return Unit.INSTANCE;
   }

   private void updateOublietteTravel() {
      FireVeilController.INSTANCE.stopIfRunning();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      HotbarSlotStack.INSTANCE.applyText("slayer-bloodfiend-travel");
   }

   public static final void updateBloodfiendOubliette(BloodfiendOublietteTravel bloodfiendOublietteTravel) {
      bloodfiendOublietteTravel.updateSecondaryCallbackSecondary();
   }

   @Override
   public void cancel() {
      this.secondaryCallback = null;
      this.handler = null;
      this.cooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
      ClientEventBus.processPayload(this);
      this.riftReturnEnded.cancel();
      this.updateOublietteTravel();
   }

   public BloodfiendOublietteTravel(Function0 callback2) {
      this.callback = callback2;
      this.riftReturnEnded = new RiftReturnAction(RiftWarpDestination.THE_PRINCE, "Stillgore Ch\u00e2teau mainland", this.callback);
      this.jump = new MeleeCombatStrategy(
         new MeleeCombatStrategy.MeleeWeaponSettings(2.0, ((kotlin.jvm.functions.Function0) BloodfiendOublietteTravel::isDisabledSecondary), ((kotlin.jvm.functions.Function0) BloodfiendOublietteTravel::isDisabled))
      );
      CombatStrategy jump2 = this.jump;
      WalkSettings walkSettings = new WalkSettings(null, false, PathfindingEngine.SneakPolicy.NEVER, false, false, false, null, null, false, 0.0, null, 2027, null);
      this.entry = new FireVeilController.CombatSettings(jump2, new PathfindingEngine.Settings(
            null, ((kotlin.jvm.functions.Function1) str -> BloodfiendOublietteTravel.resolveBloodfiendOublietteSecondary(this, (java.lang.String) str)), null, 0.0, null, null, 0.0, false, 0L, walkSettings, null, null, null, null, null, null, false, 65021, null
         ), ((Runnable) () -> BloodfiendOublietteTravel.updateBloodfiendOublietteSecondary(this)));
      walkSettings = new WalkSettings(null, false, null, false, false, false, null, null, false, 0.0, null, 2031, null);
      this.secondaryEntry = new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> BloodfiendOublietteTravel.resolveBloodfiendOubliette(this, (java.lang.String) str)), 1.0, walkSettings, false);
      CooldownTimer cooldownTimer2 = new CooldownTimer(TIMEOUT_DURATION);
      cooldownTimer2.rewindByDuration(KotlinStdlib.durationZero());
      this.cooldownTimer = cooldownTimer2;
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xf88cc0}
    * JNI Export: {@code Java_zip_nebula_client_IIIlIlIIIIIlIIllllllIIlIIlllIIllIlllIlIlIllIllIlIllIIllIlIllllII__00024obliqa}
    * Original Class: {@code zip/nebula/client/IIIlIlIIIIIlIIllllllIIlIIlllIIllIlllIlIlIllIllIlIllIIllIlIllllII}
    */
   private static native void $obliqa();

   public static final boolean isDisabled() {
      return false;
   }

   public final void updateCooldownTimer() {
      this.cooldownTimer.reset();
   }

   private void updateSecondaryCallbackSecondary() {
      if (this.secondaryCallback != null) {
         Function0 secondaryCallback2 = this.secondaryCallback;
         this.cancel();
         secondaryCallback2.invoke();
      }
   }

   public static final void updateBloodfiendOublietteSecondary(BloodfiendOublietteTravel bloodfiendOublietteTravel) {
      bloodfiendOublietteTravel.updateOublietteTravel();
   }

   private boolean canHandleZombie(Zombie zombie) {
      return zombie.isAlive() && !zombie.isRemoved() && !zombie.isInvisible();
   }

   private void updateRiftReturn() {
      ClientEventBus.processPayload(this);
      this.updateOublietteTravel();
      this.riftReturnEnded.start(((kotlin.jvm.functions.Function0) () -> { BloodfiendOublietteTravel.updateBloodfiendOubliette((BloodfiendOublietteTravel)(this)); return kotlin.Unit.INSTANCE; }), ((kotlin.jvm.functions.Function1) (_a0) -> { BloodfiendOublietteTravel.updateBloodfiendOubliette((BloodfiendOublietteTravel)(this), ((java.lang.String) _a0)); return kotlin.Unit.INSTANCE; }));
   }

   private void updateHandler(String str) {
      if (this.handler != null) {
         Function1 handler2 = this.handler;
         this.cancel();
         handler2.invoke(str);
      }
   }

   public static final void updateBloodfiendOubliette(BloodfiendOublietteTravel bloodfiendOublietteTravel, String str) {
      bloodfiendOublietteTravel.updateHandler(str);
   }

   public static final boolean isDisabledSecondary() {
      return false;
   }



}
