package zip.nebula.client.util.player;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.coroutines.Continuation;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.BehaviorTaskNode;
import zip.nebula.client.core.BehaviorTaskRunner;
import zip.nebula.client.core.BehaviorTreeBlackboard;
import zip.nebula.client.core.BehaviorTreeStatus;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetProvider;
import zip.nebula.client.skyblock.npc.SimpleNpcTarget;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
public final class InteractWithAction extends BehaviorTaskNode {
   public final CombatTargetProvider target;
   public final ClickAction clickType;
   public final AimSettings aimSettings;
   public final double reachDistance;
   public final boolean clickOnce;
   public final String clickHandlerKey;
   public static final int STABLE_MASK = BehaviorTaskNode.COMPOSE_STABILITY | AimSettings.COMPOSE_STABILITY;

   public final boolean isClickOnce() {
      return this.clickOnce;
   }

   @Override
   public BehaviorTaskRunner createExecutor(BehaviorTreeBlackboard behaviorTreeBlackboard) {
      return new InteractWithAction.Runner(this, behaviorTreeBlackboard);
   }

   public final CombatTargetProvider getTarget() {
      return this.target;
   }

   public final ClickAction getClickType() {
      return this.clickType;
   }

   public final String getClickHandlerKey() {
      return this.clickHandlerKey;
   }

   public InteractWithAction(CombatTargetProvider target2, ClickAction clickType2, AimSettings aimSettings2, double reachDistance2, boolean clickOnce2, String clickHandlerKey2) {
      this.target = target2;
      this.clickType = clickType2;
      this.aimSettings = aimSettings2;
      this.reachDistance = reachDistance2;
      this.clickOnce = clickOnce2;
      this.clickHandlerKey = clickHandlerKey2;
   }

   public InteractWithAction(
      CombatTargetProvider combatTargetProvider, ClickAction clickAction, AimSettings aimSettings2, double doubleVal, boolean flag, String str, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 2) != 0) {
         clickAction = ClickAction.PRIMARY;
      }

      if ((idx & 4) != 0) {
         aimSettings2 = new AimSettings(false);
      }

      if ((idx & 8) != 0) {
         doubleVal = 3.0;
      }

      if ((idx & 16) != 0) {
         flag = true;
      }

      if ((idx & 32) != 0) {
         str = "clickHandler";
      }

      this(combatTargetProvider, clickAction, aimSettings2, doubleVal, flag, str);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof InteractWithAction)) {
         return false;
      } else {
         InteractWithAction interactWithAction = (InteractWithAction)other;
         if (!Objects.equals(this.target, interactWithAction.target)) {
            return false;
         } else if (this.clickType != interactWithAction.clickType) {
            return false;
         } else if (!Objects.equals(this.aimSettings, interactWithAction.aimSettings)) {
            return false;
         } else if (Double.compare(this.reachDistance, interactWithAction.reachDistance) != 0) {
            return false;
         } else {
            return !(this.clickOnce != interactWithAction.clickOnce) && (Objects.equals(this.clickHandlerKey, interactWithAction.clickHandlerKey));
         }
      }
   }

   @Override
   public String toString() {
      String clickHandlerKey2 = this.clickHandlerKey;
      boolean clickOnce2 = this.clickOnce;
      double reachDistance2 = this.reachDistance;
      AimSettings aimSettings2 = this.aimSettings;
      ClickAction clickType2 = this.clickType;
      CombatTargetProvider target2 = this.target;
      return "InteractWith(target="
         + target2
         + ", clickType="
         + clickType2
         + ", aimSettings="
         + aimSettings2
         + ", reachDistance="
         + reachDistance2
         + ", clickOnce="
         + clickOnce2
         + ", clickHandlerKey="
         + clickHandlerKey2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.target.hashCode();
      idx = idx * 31 + this.clickType.hashCode();
      idx = idx * 31 + this.aimSettings.hashCode();
      idx = idx * 31 + Double.hashCode(this.reachDistance);
      idx = idx * 31 + Boolean.hashCode(this.clickOnce);
      return idx * 31 + this.clickHandlerKey.hashCode();
   }

   public final AimSettings getAimSettings() {
      return this.aimSettings;
   }

   public final double getReachDistance() {
      return this.reachDistance;
   }

   public final static class Runner extends BehaviorTaskRunner {
      public boolean clicked;
      public boolean rotationFailed;
      public final AimSettings rotationConfig;

      public Runner(InteractWithAction interactWithAction, BehaviorTreeBlackboard behaviorTreeBlackboard) {
         super(interactWithAction, behaviorTreeBlackboard);
         AimSettings aimSettings2 = interactWithAction.getAimSettings();
         this.rotationConfig = AimSettings.copyWithDefaults(aimSettings2, 0.0, false, false, null, ((Runnable) () -> InteractWithAction.Runner.onRotationFailure(this, aimSettings2)), null, 47, null);
      }

      @Override
      public Object executeNode(Continuation continuation) {
         if (this.rotationFailed) {
            return BehaviorTreeStatus.FAILURE;
         } else {
            LivingEntity targetEntity = ((InteractWithAction)this.getRouteNode()).getTarget().getTargetEntity();
            if (targetEntity == null) {
               return BehaviorTreeStatus.FAILURE;
            } else {
               LivingEntity livingEntity = targetEntity;
               CombatTarget combatTarget = ((InteractWithAction)this.getRouteNode()).getTarget().getCombatTarget();
               if (combatTarget == null) {
                  return BehaviorTreeStatus.FAILURE;
               } else {
                  CombatTarget combatTarget2 = combatTarget;
                  if (!livingEntity.isAlive()) {
                     return BehaviorTreeStatus.FAILURE;
                  } else {
                     LocalPlayer player = MinecraftAccessor.getPlayer();
                     if (player != null) {
                        Vec3 vec = player.position();
                        if (vec != null) {
                           double distance = vec.distanceTo(livingEntity.position());
                           if (distance > ((InteractWithAction)this.getRouteNode()).getReachDistance()) {
                              return BehaviorTreeStatus.FAILURE;
                           }

                           if (combatTarget2.matchesEntity(MinecraftAccessor.getInstance().crosshairPickEntity)) {
                              if (this.clicked && ((InteractWithAction)this.getRouteNode()).isClickOnce()) {
                                 return BehaviorTreeStatus.RUNNING;
                              }

                              BehaviorTreeBlackboard routeContext = this.getRouteContext();
                              String clickHandlerKey2 = ((InteractWithAction)this.getRouteNode()).getClickHandlerKey();
                              targetEntity = (LivingEntity)routeContext.get(clickHandlerKey2);
                              InputController.CpsClicker cpsClicker;
                              if (targetEntity == null) {
                                 cpsClicker = null;
                              } else {
                                 Object obj = targetEntity;
                                 cpsClicker = !(obj instanceof InputController.CpsClicker) ? null : (InputController.CpsClicker)obj;
                              }

                              if (cpsClicker == null) {
                                 return BehaviorTreeStatus.FAILURE;
                              }

                              InputController.CpsClicker cpsClicker2 = cpsClicker;

                              boolean flag = switch (((InteractWithAction)this.getRouteNode()).getClickType()) {
                                 case PRIMARY -> cpsClicker2.tickLeftClick();
                                 case SECONDARY -> cpsClicker2.tickRightClick();
                                 default -> throw new NoWhenBranchMatchedException();
                              };
                              this.clicked = flag;
                              return BehaviorTreeStatus.RUNNING;
                           }

                           double value = ((InteractWithAction)this.getRouteNode()).getTarget() instanceof CombatTargetProvider.FromNpcTarget ? 0.85 : 0.6;
                           RotationController.invokeWithDefaults(
                              RotationController.INSTANCE,
                              new EntityAim(livingEntity, Double.valueOf(value), MinecraftAccessor.getPlayer().entityInteractionRange()),
                              this.rotationConfig,
                              false,
                              4,
                              null
                           );
                           return BehaviorTreeStatus.RUNNING;
                        }
                     }

                     return BehaviorTreeStatus.FAILURE;
                  }
               }
            }
         }
      }

      public static final void onRotationFailure(InteractWithAction.Runner runner, AimSettings aimSettings2) {
         runner.rotationFailed = true;
         Runnable onFailed = aimSettings2.getOnFailed();
         if (onFailed != null) {
            onFailed.run();
         }
      }

      
   }

   public InteractWithAction(CombatTargetProvider combatTargetProvider, ClickAction clickAction, AimSettings aimSettings2, double doubleVal, boolean flag) {
      this(combatTargetProvider, clickAction, aimSettings2, doubleVal, flag, (String) null, 32, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
