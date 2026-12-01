package zip.nebula.client.feature.slayer.core;

import androidx.compose.runtime.internal.StabilityInferred;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.feature.combat.core.ShurikenThrowTask;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.inventory.HotbarSwapGuard;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.feature.slayer.voidgloom.VoidgloomHitPhaseTracker;
public final class SlayerShurikenHandler {
   public static final SlayerShurikenHandler INSTANCE = new SlayerShurikenHandler();
   public static final HotbarSwapGuard slayershuriken = new HotbarSwapGuard("slayer-shuriken");
   public static LivingEntity entity;
   public static boolean enabled;
   public static int tickCounter;
   public static int count;
   public static Integer index;
   public static int countPrimary;
   public static Integer indexPrimary;
   public static int countSecondary;
   public static Integer indexSecondary;

   public final void applyLabel(String str, boolean flag, String str2) {
      if (!flag) {
         NebulaChatLogger.processTextPrimary(str, "Use Shuriken isn't supported for " + str2 + ". Fighting without it.");
      } else {
         if (ShurikenThrowTask.INSTANCE.getShurikenThrow() == null && !SlayerShurikenSwapper.INSTANCE.canHandleEnabled(SlayerMainFeature.INSTANCE.getAutoBuyShurikens())) {
            NebulaChatLogger.processTextPrimary(str, "Use Shuriken is on, but there's no Extremely Real Shuriken in your hotbar. Fighting without it.");
         }
      }
   }

   public final void updateState() {
      if (slayershuriken.getActiveSlot() == null && !slayershuriken.isAwaitingRelease() && slayershuriken.canAcquireSlot()) {
         Integer shurikenThrow = ShurikenThrowTask.INSTANCE.getShurikenThrow();
         if (shurikenThrow != null) {
            int idx = shurikenThrow;
            slayershuriken.pushSlot(idx);
            NebulaChatLogger.logText("Shuriken", "Holding the shuriken from slot " + idx + " for the spawn");
         }
      }
   }

   public final boolean canHandleEntity(LivingEntity livingEntity, boolean flag) {
      int tickCount = MinecraftAccessor.getPlayer().tickCount;
      if (livingEntity != entity) {
         this.applyEntity(livingEntity, tickCount);
      }

      if (slayershuriken.isAwaitingRelease()) {
         return true;
      } else {
         Integer activeSlot = slayershuriken.getActiveSlot();
         if (activeSlot != null) {
            int idx = activeSlot.intValue();
            return flag ? INSTANCE.canHandleEntity(livingEntity, idx, tickCount) : INSTANCE.isShuriken();
         } else {
            this.applyEntityPrimary(livingEntity, tickCount);
            if (enabled) {
               return false;
            } else {
               Boolean boolVal = VoidgloomHitPhaseTracker.INSTANCE.resolveActive(livingEntity, "\ue01a");
               if (boolVal != null) {
                  boolean matched = boolVal;
                  if (matched) {
                     enabled = true;
                     if (indexPrimary != null) {
                        int index2 = indexPrimary.intValue();
                        NebulaChatLogger.logText("Shuriken", "Boss marked " + (tickCount - index2) + "t after the throw");
                     }

                     indexPrimary = null;
                     return false;
                  } else if (flag && index == null && tickCount >= countSecondary) {
                     if (indexPrimary != null) {
                        int index3 = indexPrimary.intValue();
                        NebulaChatLogger.logText(
                           "Shuriken", "No mark " + (tickCount - index3) + "t after the throw" + (tickCounter >= 3 ? ", giving up" : "")
                        );
                        indexPrimary = null;
                     }

                     if (tickCounter < 3 && slayershuriken.canAcquireSlot() && !PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                        Integer shurikenThrow = ShurikenThrowTask.INSTANCE.getShurikenThrow();
                        if (shurikenThrow != null) {
                           int index4 = shurikenThrow;
                           if (this.canHandleEntity(livingEntity) && !ShurikenThrowTask.INSTANCE.canLivingEntity(livingEntity)) {
                              return false;
                           } else {
                              int index5 = tickCounter++;
                              count = tickCount;
                              slayershuriken.pushSlot(index4);
                              NebulaChatLogger.logText("Shuriken", "Taking the shuriken from slot " + index4 + " (throw " + tickCounter + "/3)");
                              return true;
                           }
                        } else {
                           return false;
                        }
                     } else {
                        return false;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            }
         }
      }
   }

   public final void updateStatePrimary() {
      this.updateStateSecondary();
      slayershuriken.forceClear();
      entity = null;
      enabled = false;
      tickCounter = 0;
      index = null;
      indexPrimary = null;
      countSecondary = 0;
   }

   private void applyEntity(LivingEntity livingEntity, int idx) {
      entity = livingEntity;
      enabled = false;
      index = null;
      indexPrimary = null;
      countSecondary = 0;
      indexSecondary = null;
      count = idx;
      tickCounter = slayershuriken.getActiveSlot() != null ? 1 : 0;
      if (slayershuriken.getActiveSlot() != null) {
         NebulaChatLogger.logText("Shuriken", "Boss here with the shuriken in hand (throw 1/3)");
      }
   }

   private boolean canHandleEntity(LivingEntity livingEntity, int idx, int offset) {
      if (index != null) {
         this.updateStateSecondary();
         return true;
      } else {
         Integer shurikenThrow = ShurikenThrowTask.INSTANCE.getShurikenThrow();
         if (shurikenThrow != null && shurikenThrow == idx) {
            indexSecondary = slayershuriken.isSlotSelected() && this.canHandleEntity(livingEntity) ? indexSecondary != null ? indexSecondary : offset : null;
            if (offset - (indexSecondary != null ? indexSecondary : offset) > 5) {
               NebulaChatLogger.logText("Shuriken", "No clear throw within 5t in reach" + (tickCounter >= 3 ? ", giving up" : ", fighting for a bit"));
               countSecondary = offset + 20;
               this.updateStateSecondary();
               return true;
            } else if (offset - count > 40) {
               NebulaChatLogger.logText("Shuriken", "No clear throw within 40t" + (tickCounter >= 3 ? ", giving up" : ", fighting for a bit"));
               countSecondary = offset + 20;
               this.updateStateSecondary();
               return true;
            } else {
               AimSettings aimSettings = new AimSettings(SlayerMainFeature.INSTANCE.getRotationDurationMultiplier().doubleValue());
               if (!ShurikenThrowTask.INSTANCE.canLivingEntityNow(livingEntity, aimSettings, "Shuriken")) {
                  return true;
               } else {
                  index = offset;
                  countPrimary = SlayerShurikenSwapper.INSTANCE.countInventoryStock();
                  return true;
               }
            }
         } else {
            NebulaChatLogger.logText("Shuriken", "The shuriken left slot " + idx);
            this.updateStateSecondary();
            return true;
         }
      }
   }

   private boolean isShuriken() {
      NebulaChatLogger.logText("Shuriken", "The boss can't be marked right now, putting the shuriken away");
      if (index == null) {
         int idx = tickCounter;
         tickCounter = idx + -1;
      }

      this.updateStateSecondary();
      return true;
   }

   private boolean canHandleEntity(LivingEntity livingEntity) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      double value = player.entityInteractionRange();
      return livingEntity.getBoundingBox().distanceToSqr(player.getEyePosition()) <= value * value;
   }

   private void applyEntityPrimary(LivingEntity livingEntity, int idx) {
      if (index != null) {
         int index2 = index;
         double value = ServerPingTracker.INSTANCE.getDistancePrimary() / 50.0;
         if (SlayerShurikenSwapper.INSTANCE.countInventoryStock() < countPrimary) {
            NebulaChatLogger.logText("Shuriken", "Shuriken used " + (idx - index2) + "t after the click");
            index = null;
            indexPrimary = index2;
            countSecondary = index2 + Math.max(20, (int)Math.ceil(value + MinecraftAccessor.getPlayer().getEyePosition().distanceTo(livingEntity.position())) + 6);
         } else if (idx - index2 > (int)Math.ceil(value) + 3) {
            NebulaChatLogger.logText("Shuriken", "No shuriken used " + (idx - index2) + "t after the click, taking it again");
            index = null;
            int index3 = tickCounter;
            tickCounter = index3 + -1;
         }
      }
   }

   private void updateStateSecondary() {
      slayershuriken.releaseSlot();
      indexSecondary = null;
      ShurikenThrowTask.INSTANCE.updateShurikenThrow();
   }
}
