package zip.nebula.client.feature.slayer.voidgloom;

import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.ServerTickClock;
import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function2;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.weapons.BowWeaponHandler;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
import zip.nebula.client.feature.slayer.VoidgloomSummonController;
public final class VoidgloomBeamController extends CombatStrategy {
   public static final VoidgloomBeamController INSTANCE = new VoidgloomBeamController();
   public static final BowWeaponHandler.BowWeaponSettings entry = new BowWeaponHandler.BowWeaponSettings(12.0, ((kotlin.jvm.functions.Function0) VoidgloomBeamController::shouldBeamReady), ((kotlin.jvm.functions.Function0) VoidgloomBeamController::shouldBeamReadySecondary), true);
   public static final BowWeaponHandler secondaryEntry = new BowWeaponHandler(entry);
   public static final BowWeaponHandler altEntry = new BowWeaponHandler(
      BowWeaponHandler.BowWeaponSettings.copyWithDefaults(entry, 0.0, 0.0, null, false, null, null, false, true, true, false, null, false, 3711, null)
   );
   public static final BowWeaponHandler fallbackEntry = new BowWeaponHandler(
      new BowWeaponHandler.BowWeaponSettings(0.0, 0.0, null, false, null, null, true, false, false, false, null, false, 4031, null)
   );
   public static final MeleeCombatStrategy jump = new MeleeCombatStrategy(null, 1, null);
   public static final InputController.CpsClicker extraEntry = new InputController.CpsClicker(9, 12);
   public static VoidgloomBeamController.ShieldBowKind auxEntry = VoidgloomBeamController.ShieldBowKind.DAMAGE_MELEE;
   public static Integer count;
   public static String text;

   public final void setAuxEntry(VoidgloomBeamController.ShieldBowKind shieldBowKind) {
      auxEntry = shieldBowKind;
   }

   public final void setCount(Integer intVal) {
      count = intVal;
   }

   @Override
   public void beginEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      VoidgloomViewTracker.INSTANCE.updateSecondaryEntry(combatTarget.getTargetEntity(), auxEntry, combatSettings);
   }

   @Override
   public boolean tickEngagement(CombatTarget combatTarget, FireVeilController.CombatSettings combatSettings) {
      String str = this.resolveBeams();
      if (!Objects.equals(str, text)) {
         text = str;
         if (str != null) {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Clicks paused: " + str);
         }
      }

      return (str != null) || (this.resolveAuxEntry().tickEngagement(combatTarget, combatSettings));
   }

   @Override
   public void resetStrategy() {
      VoidgloomViewTracker.INSTANCE.updateEntry();
      extraEntry.reset();
      text = null;
   }

   public final void updateEntry() {
      if ((Boolean)entry.getUseRightClick().invoke()) {
         extraEntry.tickRightClick();
      }

      if ((Boolean)entry.getUseLeftClick().invoke()) {
         extraEntry.tickLeftClick();
      }
   }

   private String resolveBeams() {
      String str;
      if (auxEntry == VoidgloomBeamController.ShieldBowKind.BEAMS) {
         str = "beams";
      } else if (auxEntry == VoidgloomBeamController.ShieldBowKind.KEEP) {
         str = VoidgloomSoulcryPlanner.INSTANCE.getCurrentPhase() == VoidgloomSoulcryPlanner.Phase.CLOAKED ? "cloaked" : "keep distance";
      } else if (VoidgloomSummonController.INSTANCE.isSummonReady()) {
         str = "hand action";
      } else {
         Integer intVal = count;
         str = intVal == null || !VoidgloomSummonController.invokeWithDefaults(VoidgloomSummonController.INSTANCE, intVal, null, 2, null) ? "weapon slot not held" : null;
      }

      return str;
   }

   public final Function2 resolveBiHandler(VoidgloomBeamController.ShieldBowKind shieldBowKind) {
      if (shieldBowKind != null) {
         int idx = 0;
         BowWeaponHandler bowWeaponHandler = this.resolveEntry(shieldBowKind);
         if (bowWeaponHandler != null) {
            BowWeaponHandler bowWeaponHandler2 = bowWeaponHandler;
            Integer intVal = shieldBowKind == auxEntry ? count : VoidgloomSummonController.INSTANCE.getCount();
            String str;
            if (intVal != null) {
               idx = intVal.intValue();
               str = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
            } else {
               str = null;
            }

            if (str == null) {
               str = "";
            }

            String text2 = str;
            return ((kotlin.jvm.functions.Function2) (vec, bounds) -> VoidgloomBeamController.canHandleEntry(shieldBowKind, bowWeaponHandler2, text2, (Vec3) vec, (AABB) bounds));
         }
      }

      return null;
   }

   private BowWeaponHandler resolveEntry(VoidgloomBeamController.ShieldBowKind shieldBowKind) {
      return switch (shieldBowKind) {
         case SHIELD_BOW -> secondaryEntry;
         case SHIELD_EXPLOSIVE -> altEntry;
         case DAMAGE_BOW -> fallbackEntry;
         case SHIELD_MELEE, KEEP, DAMAGE_MELEE, BEAMS -> null;
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private CombatStrategy resolveAuxEntry() {
      BowWeaponHandler bowWeaponHandler = this.resolveEntry(auxEntry);
      return bowWeaponHandler != null ? bowWeaponHandler : jump;
   }

   public static final boolean shouldBeamReady() {
      return VoidgloomSlayerMacroFeature.INSTANCE.getTerminatorClicks() != 0;
   }

   public static final boolean shouldBeamReadySecondary() {
      return VoidgloomSlayerMacroFeature.INSTANCE.getTerminatorClicks() != 1;
   }

   public static final boolean canHandleEntry(VoidgloomBeamController.ShieldBowKind shieldBowKind, BowWeaponHandler bowWeaponHandler, String str, Vec3 vec, AABB bounds) {
      Vec3 vec2 = VoidgloomViewTracker.INSTANCE.resolveIntRange(bounds, shieldBowKind);
      boolean flag;
      if (vec2 != null) {
         Vec3 vec3 = vec2;
         flag = bowWeaponHandler.hasClearShotToBox(vec, Rotation.COMPANION.resolveRotationSecondary(vec3, vec), bounds, str);
      } else {
         flag = false;
      }

      return flag;
   }

   public static enum ShieldBowKind {
      SHIELD_BOW(true),
      SHIELD_EXPLOSIVE(true),
      KEEP(true),
      SHIELD_MELEE(false),
      DAMAGE_MELEE(false),
      DAMAGE_BOW(true),
      BEAMS(false);

      public final boolean enabled;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private ShieldBowKind(boolean enabled2) {
         this.enabled = enabled2;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

   }

    public static final class VoidgloomViewTracker {
       public static final VoidgloomViewTracker INSTANCE = new VoidgloomViewTracker();
       public static final IntRange intRange = new IntRange(2, 4);
       public static RotationHandle entry;
       public static VoidgloomBeamController.ShieldBowKind secondaryEntry;
       public static int count;
       public static int secondaryCount;
       public static int altCount;
       public static Long timestamp;
       public static Vec3 position;
       public static int fallbackCount;
       public static int extraCount;
       public static boolean active;
       public static Float factor;
       public static final Runnable task = VoidgloomViewTracker::updateVoidgloomView;

       public final void updateSecondaryEntry(LivingEntity livingEntity, VoidgloomBeamController.ShieldBowKind shieldBowKind, FireVeilController.CombatSettings combatSettings) {
          if (shieldBowKind != secondaryEntry) {
             secondaryEntry = shieldBowKind;
             NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "View aims for " + shieldBowKind);
          }

          if (VoidgloomBossTracker.INSTANCE.getTickCounter() != count) {
             count = VoidgloomBossTracker.INSTANCE.getTickCounter();
             timestamp = ServerTickClock.INSTANCE.getTimestampAlt() + (long)RangesKt.random(intRange, Random.Default);
          }

          Long val = timestamp;
          boolean flag = false;
          boolean matched = val != null && ServerTickClock.INSTANCE.getTimestampAlt() < val;
          boolean matched2 = !matched && timestamp != null;
          if (matched2) {
             timestamp = null;
             NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "View reacquiring the boss after its teleport");
          }

          boolean matched3 = VoidgloomBossTracker.INSTANCE.getTickCounterPrimary() != secondaryCount && shieldBowKind.isEnabled() && !matched;
          secondaryCount = VoidgloomBossTracker.INSTANCE.getTickCounterPrimary();
          flag = matched2 || matched3 || VoidgloomSoulcryPlanner.INSTANCE.getTickCounter() != altCount;
          altCount = VoidgloomSoulcryPlanner.INSTANCE.getTickCounter();
          Vec3 vecSecondary = VoidgloomSoulcryPlanner.INSTANCE.getVecSecondary();
          if (vecSecondary == null) {
             vecSecondary = matched ? position : null;
             if ((matched ? position : null) == null) {
                vecSecondary = this.resolvePosition(livingEntity, shieldBowKind);
             }
          }

          Vec3 vec = vecSecondary;
          AimSettings aimSettings = AimSettings.copyWithDefaults(
             FireVeilController.CombatSettings.invokeWithDefaults(combatSettings, 0.0, 1, null), 0.0, false, false, null, task, null, 47, null
          );
          PositionAim positionAim = new PositionAim(vec, 0.25, this.resolveFactor(vec));
          if (flag && entry != null) {
             RotationHandle rotationHandle = entry;
             RotationHandle rotationHandle2 = rotationHandle.isStateSecondary() ? rotationHandle : null;
             if (rotationHandle2 != null) {
                rotationHandle2.processTarget(positionAim, aimSettings, true);
             }
          }

          position = vec;
          entry = FireVeilController.invokeWithDefaults(FireVeilController.INSTANCE, positionAim, aimSettings, false, 4, null);
       }

       public final void updateEntry() {
          entry = null;
          secondaryEntry = null;
          count = VoidgloomBossTracker.INSTANCE.getTickCounter();
          secondaryCount = VoidgloomBossTracker.INSTANCE.getTickCounterPrimary();
          altCount = VoidgloomSoulcryPlanner.INSTANCE.getTickCounter();
          timestamp = null;
          position = null;
          fallbackCount = 0;
          extraCount = 0;
          active = false;
          factor = null;
       }

       public final Vec3 resolveIntRange(AABB bounds, VoidgloomBeamController.ShieldBowKind shieldBowKind) {
          Vec3 center = bounds.getCenter();

          return switch (shieldBowKind) {
             case SHIELD_EXPLOSIVE -> new Vec3(center.x, bounds.minY + 0.2, center.z);
             case SHIELD_BOW, DAMAGE_BOW -> new Vec3(center.x, bounds.minY + bounds.getYsize() * 0.35, center.z);
             case SHIELD_MELEE, DAMAGE_MELEE, KEEP, BEAMS -> null;
             default -> throw new NoWhenBranchMatchedException();
          };
       }

       private Vec3 resolvePosition(LivingEntity livingEntity, VoidgloomBeamController.ShieldBowKind shieldBowKind) {
          AABB boundingBox = livingEntity.getBoundingBox();
          Vec3 center = boundingBox.getCenter();
          Vec3 vec = this.resolveIntRange(boundingBox, shieldBowKind);
          if (vec != null) {
             Vec3 vec2 = vec;
             return INSTANCE.resolvePosition(vec2);
          } else {
             return switch (shieldBowKind) {
                case SHIELD_EXPLOSIVE, SHIELD_BOW, DAMAGE_BOW, KEEP, BEAMS -> center;
                case SHIELD_MELEE, DAMAGE_MELEE -> this.resolvePositionAlt(livingEntity, center);
                default -> throw new NoWhenBranchMatchedException();
             };
          }
       }

       private Float resolveFactor(Vec3 vec) {
          if (MinecraftAccessor.getPlayer().onGround()) {
             factor = Rotation.COMPANION.getRotationSecondary().getPitch();
             return null;
          } else if (VoidgloomSoulcryPlanner.INSTANCE.getVecSecondary() == null && VoidgloomSoulcryPlanner.INSTANCE.isLasers()) {
             float amount;
             if (factor != null) {
                amount = factor;
             } else {
                float pitch = Rotation.COMPANION.getRotationSecondary().getPitch();
                factor = pitch;
                amount = pitch;
             }

             float amount2 = amount;
             return amount2 + 0.3F * (Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec, null, 2, null).getPitch() - amount2);
          } else {
             return null;
          }
       }

       private Vec3 resolvePosition(Vec3 vec) {
          if (VoidgloomBossTracker.INSTANCE.isReadySecondary()) {
             return vec;
          } else {
             double value = RangesKt.coerceAtMost(MinecraftAccessor.getPlayer().getEyePosition().distanceTo(vec) / 3.0, 4.0);
             Vec3 vec2 = VoidgloomBossTracker.INSTANCE.getVecPrimary().scale(value * 0.8);
             double horizDist = vec2.horizontalDistance();
             return vec.add(horizDist > 1.5 ? vec2.scale(1.5 / horizDist) : vec2);
          }
       }

       private Vec3 resolvePositionAlt(LivingEntity livingEntity, Vec3 vec) {
          AABB boundingBox = livingEntity.getBoundingBox();
          Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
          double value = SkyBlockItemUtils.resolveEntries(MinecraftAccessor.getPlayer().getInventory().getSelectedItem());
          Vec3 vec2 = AimPointSampler.findBestVisiblePointDefault(boundingBox, eyePosition, value, Rotation.COMPANION.getRotationSecondary().getPosition(), livingEntity, null, 32, null);
          boolean flag = vec2 == null
             ? RaycastUtil.INSTANCE
                .isMiss(RaycastUtil.raycastBlockDefault(RaycastUtil.INSTANCE, eyePosition, vec, false, false, false, false, null, 124, null))
             : AimPointSampler.canReachAimPointDefault(eyePosition, boundingBox, vec, value, livingEntity, null, null, 96, null);
          if (flag) {
             fallbackCount = 0;
             int idx = extraCount++;
          } else {
             extraCount = 0;
             int index = fallbackCount++;
          }

          if (!active && fallbackCount >= 2) {
             active = true;
             String str = vec2 == null ? "hidden, aiming at a visible spot" : "can't be hit, aiming at a spot in reach";
             String macroName = VoidgloomSlayerMacroFeature.INSTANCE.getMacroName();
             double value2 = NebulaRuntime.computeDistance(eyePosition.distanceTo(vec), 1);
             NebulaChatLogger.logText(macroName, "View centre of the boss " + str + " (" + value2 + " away)");
          }

          if (active && extraCount >= 3) {
             active = false;
          }

          Vec3 vec3;
          if (active) {
             vec3 = vec2;
             if (vec2 == null) {
                vec3 = JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, livingEntity, eyePosition, 6.0, null, 4, null);
             }
          } else {
             vec3 = vec;
          }

          return vec3;
       }

       public static final void updateVoidgloomView() {
          NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "View could not settle on the boss");
       }


    }
}
