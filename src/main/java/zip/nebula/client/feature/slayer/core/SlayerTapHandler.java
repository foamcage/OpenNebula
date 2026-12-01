package zip.nebula.client.feature.slayer.core;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.ranges.IntRange;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.misc.general.AutoSellFeature;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapGuard;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.voidgloom.VoidgloomHitPhaseTracker;
public final class SlayerTapHandler {
   public static final SlayerTapHandler INSTANCE = new SlayerTapHandler();
   public static final Set itemSet;
   public static final HotbarSwapGuard slayertap = new HotbarSwapGuard("slayer-tap");
   public static final BowWeaponHandler context = new BowWeaponHandler(null, 1, null);
   public static final BowWeaponHandler contextPrimary = new BowWeaponHandler(
      new BowWeaponHandler.BowWeaponSettings(true)
   );
   public static LivingEntity entity;
   public static BowWeaponHandler.TargetMotionTracker contextSecondary;
   public static Integer index;
   public static int count;
   public static int tickCounter;
   public static int tickCounterPrimary;
   public static SlayerTapHandler.UseOption useOption;
   public static int countPrimary;
   public static Integer indexPrimary;
   public static int countSecondary;
   public static int countFallback;
   public static boolean enabled;
   public static boolean enabledPrimary;
   public static String label;
   public static RotationHandle contextFallback;

   private boolean isReady() {
      return SlayerMainFeature.INSTANCE.getExplosiveTap();
   }

   private boolean isReadyPrimary() {
      return this.isReady() && PathfindingEngine.INSTANCE.hasPathfindingEngine();
   }

   public final void applyLabel(String str, boolean flag, String str2) {
      if (!flag) {
         NebulaChatLogger.processTextPrimary(str, "Auto TAP isn't supported for " + str2 + ". Fighting without it.");
      } else if (this.getIndex() == null) {
         NebulaChatLogger.processTextPrimary(str, "Auto TAP is on, but there's no shortbow in your hotbar. Fighting without it.");
      } else {
         int idx = TwilightArrowPoisonManager.INSTANCE.countInventoryStock();
         if (idx > 1) {
            NebulaChatLogger.processTextPrimary(
               str,
               "You have "
                  + idx
                  + " Twilight Arrow Poison in your inventory, and every arrow you shoot uses one. Put them in your Slayer Sack so Auto TAP takes them one at a time."
            );
         }

         if (AutoSellFeature.INSTANCE.matchesAutoSell()) {
            NebulaChatLogger.processTextPrimary(str, "Auto Sell's Bazaar Sacks sell type sells everything in your sacks, your Twilight Arrow Poison too.");
         }
      }
   }

   public final void updateState() {
      if (this.getIndex() != null && TwilightArrowPoisonManager.INSTANCE.countInventoryStock() <= 0) {
         TwilightArrowPoisonManager.INSTANCE.requestFromSacks(SlayerMainFeature.INSTANCE.getAutoBuyTap());
      }
   }

   public final void updateStatePrimary() {
      int tickCount = MinecraftAccessor.getPlayer().tickCount;
      if (entity != null) {
         this.updateStateSecondary();
         index = tickCount;
      }

      this.updateState();
      if (!slayertap.isAwaitingRelease()) {
         Integer intVal = index;
         if (slayertap.getActiveSlot() != null) {
            if (intVal != null && tickCount - intVal > 40) {
               this.handleTap("No boss within 40t");
            }
         } else {
            Integer index2 = this.getIndex();
            if (index2 != null) {
               int idx = index2;
               if (intVal == null && !SlayerMainFeature.INSTANCE.getTapAfterFirstHit() && TwilightArrowPoisonManager.INSTANCE.countInventoryStock() != 0 && slayertap.canAcquireSlot()) {
                  index = tickCount;
                  slayertap.pushSlot(idx);
                  NebulaChatLogger.logText("TAP", "Taking the shortbow from slot " + idx + " for the opening shot");
               }
            }
         }
      }
   }

   public final void applyEntity(LivingEntity livingEntity, boolean flag) {
      int tickCount = MinecraftAccessor.getPlayer().tickCount;
      if (livingEntity != entity) {
         this.applyEntity(livingEntity);
      }

      if (contextSecondary != null) {
         contextSecondary.update(tickCount);
      }

      int idx = TwilightArrowPoisonManager.INSTANCE.countInventoryStock();
      if (idx < countFallback) {
         this.applyEntityAlt(livingEntity, tickCount);
      }

      countFallback = idx;
      if (!slayertap.isAwaitingRelease()) {
         Integer activeSlot = slayertap.getActiveSlot();
         if (activeSlot != null) {
            int index3 = activeSlot.intValue();
            if (flag) {
               INSTANCE.applyEntity(livingEntity, index3, tickCount);
            } else {
               INSTANCE.handleTap("The boss can't be poisoned right now");
            }
         } else {
            Boolean boolVal = VoidgloomHitPhaseTracker.INSTANCE.resolveActive(livingEntity, "\u16e4");
            if (boolVal != null) {
               boolean matched = boolVal;
               if (matched) {
                  this.handleTapAlt(tickCount);
               } else {
                  if (indexPrimary != null) {
                     int index4 = indexPrimary.intValue();
                     NebulaChatLogger.logText("TAP", "\u16e4 wore off after " + (tickCount - index4) + "t");
                     indexPrimary = null;
                  }

                  this.applyEntityPrimary(livingEntity, tickCount);
                  if (!enabled || this.isReadySecondary()) {
                     if (flag && useOption == null && tickCount >= countSecondary && tickCounterPrimary < 3) {
                        if (!SlayerMainFeature.INSTANCE.getTapAfterFirstHit() || FireVeilController.INSTANCE.getCount() < tickCount - count) {
                           Integer index2 = this.getIndex();
                           if (index2 != null) {
                              int index5 = index2;
                              if (idx == 0) {
                                 TwilightArrowPoisonManager.INSTANCE.requestFromSacks(SlayerMainFeature.INSTANCE.getAutoBuyTap());
                              } else if (!this.canHandleEntity(livingEntity) && this.canHandleEntity(livingEntity, index5)) {
                                 tickCounter = 0;
                                 slayertap.pushSlot(index5);
                                 NebulaChatLogger.logText("TAP", "Taking the shortbow from slot " + index5 + " (try " + (tickCounterPrimary + 1) + "/3)");
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public final void updateStateSecondary() {
      this.updateStateFallback();
      slayertap.forceClear();
      this.resetState();
   }

   private void resetState() {
      entity = null;
      contextSecondary = null;
      index = null;
      tickCounter = 0;
      tickCounterPrimary = 0;
      useOption = null;
      indexPrimary = null;
      countSecondary = 0;
      enabled = false;
      enabledPrimary = false;
      label = null;
   }

   private Integer getIndex() {
      Iterable intRange = new IntRange(0, 8);
      Iterator it = intRange.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            int idx = ((Number)item).intValue();
            if (!INSTANCE.canHandleItemStack(MinecraftAccessor.getPlayer().getInventory().getItem(idx))) {
               continue;
            }

            obj = item;
            break;
         }

      return (Integer)obj;
   }

   private void applyEntity(LivingEntity livingEntity) {
      if (entity != null) {
         this.updateStateFallback();
      }

      this.resetState();
      entity = livingEntity;
      count = MinecraftAccessor.getPlayer().tickCount;
      contextSecondary = new BowWeaponHandler.TargetMotionTracker(livingEntity);
      countFallback = TwilightArrowPoisonManager.INSTANCE.countInventoryStock();
   }

   private void applyEntity(LivingEntity livingEntity, int idx, int offset) {
      if (useOption != null) {
         this.updateStateFallback();
      } else {
         ItemStack itemStack = MinecraftAccessor.getPlayer().getInventory().getItem(idx);
         if (!this.canHandleItemStack(itemStack)) {
            this.handleTap("The shortbow left slot " + idx);
         } else if (TwilightArrowPoisonManager.INSTANCE.countInventoryStock() == 0) {
            this.handleTap("No poison left in the inventory to shoot");
         } else {
            if (FireVeilController.INSTANCE.isRunning()) {
               CombatTarget fb = FireVeilController.INSTANCE.getFB();
               if ((fb != null ? fb.getTargetEntity() : null) == livingEntity) {
                  tickCounter++;
                  if (tickCounter > 20) {
                     this.handleTap(offset, "No shot while the fight stood by for 20t");
                     this.updateStateFallback();
                     return;
                  }
               }
            }

            String str = !this.canHandleEntitySecondary(livingEntity) ? "Another mob is in the way of the shot" : (this.isReadyPrimary() ? "A path has the view" : null);
            if (str != null) {
               countSecondary = offset + 20;
               this.handleTap(str);
            } else {
               if (this.isReady()) {
                  contextFallback = RotationController.invokeWithDefaults(
                     RotationController.INSTANCE,
                     new PositionAim(MobHeadTextureUtil.transformVec(livingEntity.position()), 0.5),
                     new AimSettings(0.6),
                     false,
                     4,
                     null
                  );
               }

               if (slayertap.isSlotSelected()
                  && FireVeilController.INSTANCE.getCount() >= 9
                  && this.canHandleEntityPrimary(livingEntity)
                  && this.canHandleRotation(Rotation.COMPANION.resolveRotationAlt(MinecraftAccessor.getPlayer()), SkyBlockItemUtils.resolveText(itemStack))) {
                  InputController.INSTANCE.rightClick();
                  this.updateStateExtra();
                  NebulaChatLogger.logText("TAP", "Shot after the fight stood by for " + tickCounter + "t");
                  this.applyUseOption(SlayerTapHandler.UseOption.USE, offset);
               }
            }
         }
      }
   }

   private void handleTap(String str) {
      NebulaChatLogger.logText("TAP", str + ", putting the shortbow away");
      this.updateStateFallback();
   }

   private void updateStateFallback() {
      slayertap.releaseSlot();
      this.updateStateExtra();
   }

   private void updateStateExtra() {
      if (contextFallback != null) {
         contextFallback.processTarget();
      }

      contextFallback = null;
   }

   private void applyEntityAlt(LivingEntity livingEntity, int idx) {
      if (tickCounterPrimary < 3 && useOption != SlayerTapHandler.UseOption.MARK && (useOption == SlayerTapHandler.UseOption.USE || this.canHandleEntity(livingEntity))) {
         if (useOption == SlayerTapHandler.UseOption.USE) {
            NebulaChatLogger.logText("TAP", "Poison used " + (idx - countPrimary) + "t after the shot");
         }

         this.applyUseOption(SlayerTapHandler.UseOption.MARK, idx);
      }
   }

   private void handleTapAlt(int idx) {
      if (indexPrimary == null) {
         indexPrimary = idx;
         NebulaChatLogger.logText(
            "TAP", "Boss poisoned" + (useOption == SlayerTapHandler.UseOption.MARK ? " " + (idx - countPrimary) + "t after the poison was used" : "")
         );
      }

      enabled = true;
      tickCounterPrimary = 0;
      useOption = null;
   }

   private boolean isReadySecondary() {
      double livingEntityAlt = SlayerBossEntityTracker.INSTANCE.getLivingEntityAlt();
      if (livingEntityAlt > SlayerMainFeature.INSTANCE.getReapplyTapAbove().doubleValue()) {
         return true;
      } else {
         if (!enabledPrimary) {
            NebulaChatLogger.logText("TAP", "Not poisoning the boss again at " + NebulaRuntime.computeDistance(livingEntityAlt, 1) + "% health");
         }

         enabledPrimary = true;
         return false;
      }
   }

   private void applyEntityPrimary(LivingEntity livingEntity, int idx) {
      int index2 = idx - countPrimary;
      double value = ServerPingTracker.INSTANCE.getDistancePrimary() / 50.0;
      switch (useOption) {
         case null:
            break;
         
         default:
            throw new NoWhenBranchMatchedException();
         case USE:
            if (index2 > (int)Math.ceil(value) + 4) {
               useOption = null;
               this.handleTap(idx, "No poison used " + index2 + "t after the shot");
            }
            break;
         case MARK:
            if (index2 > (int)Math.ceil(value + MinecraftAccessor.getPlayer().getEyePosition().distanceTo(livingEntity.position()) / 3.0) + 6) {
               useOption = null;
               this.handleTap(idx, "No \u16e4 " + index2 + "t after the poison was used");
            }
      }
   }

   private void applyUseOption(SlayerTapHandler.UseOption useOption2, int idx) {
      useOption = useOption2;
      countPrimary = idx;
   }

   private void handleTap(int idx, String str) {
      int index2 = tickCounterPrimary++;
      countSecondary = idx + 20;
      NebulaChatLogger.logText("TAP", str + " (try " + tickCounterPrimary + "/3)" + (tickCounterPrimary >= 3 ? ", giving up on this boss" : ""));
   }

   private boolean canHandleEntity(LivingEntity livingEntity) {
      if (FireVeilController.INSTANCE.isRunning()) {
         CombatTarget fb = FireVeilController.INSTANCE.getFB();
         if ((fb != null ? fb.getTargetEntity() : null) == livingEntity && this.canHandleItemStack(MinecraftAccessor.getPlayer().getMainHandItem())) {
            return true;
         }
      }

      return false;
   }

   private boolean canHandleEntity(LivingEntity livingEntity, int idx) {
      String str = !slayertap.canAcquireSlot()
         ? "the hand is busy"
         : (
            this.isReadyPrimary()
               ? "a path has the view"
               : (
                  !this.canHandleEntitySecondary(livingEntity)
                     ? "another mob is in the way"
                     : (
                        !this.canHandleEntityPrimary(livingEntity)
                           ? "the boss is in the air"
                           : (
                              !this.canHandleRotation(
                                    this.resolveRotationForEntity(livingEntity), SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx))
                                 )
                                 ? "no arrow reaches the boss"
                                 : null
                           )
                     )
               )
         );
      if (str != null && !Objects.equals(str, label)) {
         NebulaChatLogger.logText("TAP", "Waiting to take the shortbow: " + str);
      }

      label = str;
      return str == null;
   }

   private boolean canHandleEntityPrimary(LivingEntity livingEntity) {
      return this.isReady() || livingEntity.getY() - MobHeadTextureUtil.transformVec(livingEntity.position()).y <= 0.1;
   }

   private Rotation resolveRotationForEntity(LivingEntity livingEntity) {
      return this.isReady()
         ? Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, MobHeadTextureUtil.transformVec(livingEntity.position()), null, 2, null)
         : Rotation.COMPANION.resolveRotationAlt(MinecraftAccessor.getPlayer());
   }

   private boolean canHandleRotation(Rotation rotation, String str) {
      boolean flag;
      if (contextSecondary != null) {
         BowWeaponHandler.TargetMotionTracker targetMotionTracker = contextSecondary;
         flag = (INSTANCE.isReady() ? contextPrimary : context).isShotClear(rotation, targetMotionTracker, str);
      } else {
         flag = false;
      }

      return flag;
   }

   private boolean canHandleEntitySecondary(LivingEntity livingEntity) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      return RaycastUtil.INSTANCE.raycastEntity(player.getEyePosition(), livingEntity.getBoundingBox().getCenter(), ((java.util.function.Predicate) entity -> SlayerTapHandler.matchesEntity(livingEntity, player, (Entity) entity)))
         == null;
   }

   private boolean canHandleItemStack(ItemStack stack) {
      if (!stack.isEmpty()) {
         if (itemSet.contains(SkyBlockItemUtils.resolveText(stack))) {
            return true;
         }

         Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String str = (String)obj;
               if (NebulaRuntime.parseTextSecondary(str).contains("Shortbow")) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final boolean isReadyFallback() {
      return slayertap.isHoldingOrReleasing();
   }

   public static final boolean hasContextFallback() {
      return contextFallback != null;
   }

   public static final boolean matchesEntity(LivingEntity livingEntity, LocalPlayer player, Entity entity2) {
      return entity2 instanceof LivingEntity
         && !(entity2 instanceof ArmorStand)
         && entity2 != livingEntity
         && entity2 != player
         && !MobHeadTextureUtil.matchesEntityPrimaryAlt((LivingEntity)entity2)
         && (!(entity2 instanceof RemotePlayer) || !MobHeadTextureUtil.matchesPlayerPrimary((Player)entity2))
         && !((LivingEntity)entity2).getBoundingBox().intersects(livingEntity.getBoundingBox());
   }

   static {
      String[] strs = new String[]{"TERMINATOR", "JUJU_SHORTBOW"};
      itemSet = SetsKt.setOf(strs);
      ActionLockRegistry.INSTANCE.register("poisoning", ((kotlin.jvm.functions.Function0) SlayerTapHandler::isReadyFallback), ((kotlin.jvm.functions.Function0) SlayerTapHandler::hasContextFallback));
   }

   

   public static enum UseOption {
      USE,
      MARK;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
