package zip.nebula.client.feature.mining.commissions;

import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.core.MiningTargetController;
public final class GoldenGoblinCombatTask {
   public final String text;
   public LivingEntity targetEntity;
   public MiningTargetController goblinTarget;
   public boolean enabled;
   public int count;
   public final MeleeCombatStrategy meleeStrategy;
   public final Set itemSet;

   private boolean isEnabled(boolean flag) {
      PlayerPhysicsSimulator playerPhysicsSimulator = new PlayerPhysicsSimulator(MinecraftAccessor.getLevel(), MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.applyPlayer(MinecraftAccessor.getPlayer());
      playerPhysicsSimulator.setInternalEnabled(!flag);
      playerPhysicsSimulator.setDirectEnabled(flag);
      playerPhysicsSimulator.setExtendedEnabled(false);
      byte sizeDp = 2;

      for (int i = 0; i < sizeDp; i++) {
         playerPhysicsSimulator.setSecondaryFactor(0.3F);
         playerPhysicsSimulator.setAlternateFactor(0.0F);
         playerPhysicsSimulator.processTargetExtended();
         if (playerPhysicsSimulator.getPosition().distanceTo(playerPhysicsSimulator.getPrimaryPosition()) <= 0.01 || !playerPhysicsSimulator.isEnabled()) {
            return false;
         }
      }

      return true;
   }

   public static final boolean matchesGoldenGoblinCombatTask(GoldenGoblinCombatTask goldenGoblinCombatTask, Vec3 vec, double doubleVal, LivingEntity livingEntity) {
      return goldenGoblinCombatTask.isTargetEntity(livingEntity)
         && !goldenGoblinCombatTask.itemSet.contains(livingEntity)
         && livingEntity.getBoundingBox().distanceToSqr(vec) <= doubleVal * doubleVal
         && AimPointSampler.findBestVisiblePointDefault(livingEntity.getBoundingBox(), vec, doubleVal, MinecraftAccessor.getPlayer().getLookAngle(), null, null, 48, null)
            != null;
   }

   public final void applyText(String str) {
      if (this.targetEntity != null) {
         LivingEntity targetEntity2 = this.targetEntity;
         if (Objects.equals(str, "This goblin does not belong to you!")) {
            this.isLeavingGoblin(targetEntity2, "it belongs to another player");
         }
      }
   }

   public final boolean hasGoblinTarget(MiningTargetController miningTargetController, boolean flag, boolean flag2, double doubleVal) {
      if ((miningTargetController != null ? miningTargetController.getCurrentTarget() : null) == null) {
         this.processTarget();
         return false;
      } else {
         LivingEntity targetEntity2 = this.targetEntity;
         label109:
         if (targetEntity2 != null) {
            if (FireVeilController.INSTANCE.isRunning()) {
               CombatTarget fb = FireVeilController.INSTANCE.getFB();
               if ((fb != null ? fb.getTargetEntity() : null) == targetEntity2) {
                  break label109;
               }
            }

            this.processTarget();
         }

         Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
         double value = SkyBlockItemUtils.resolveEntries(MinecraftAccessor.getPlayer().getInventory().getSelectedItem());
         double value2 = value + (flag ? 1.0 : 0.0);
         LivingEntity targetEntity3 = this.targetEntity;
         if (this.targetEntity == null) {
            targetEntity3 = this.resolveTargetEntity(eyePosition, value2);
            if (targetEntity3 == null) {
               return false;
            }
         }

         LivingEntity livingEntity = targetEntity3;
         if (!this.isTargetEntity(livingEntity)) {
            this.processTarget();
            return false;
         } else {
            double value3 = Math.sqrt(livingEntity.getBoundingBox().distanceToSqr(eyePosition));
            if (value3 > value2) {
               return this.isLeavingGoblin(livingEntity, "it ran off");
            } else {
               this.count = AimPointSampler.findBestVisiblePointDefault(
                        livingEntity.getBoundingBox(), eyePosition, value2, MinecraftAccessor.getPlayer().getLookAngle(), null, null, 48, null
                     )
                     == null
                  ? this.count + 1
                  : 0;
               if (this.count > 20) {
                  return this.isLeavingGoblin(livingEntity, "it stayed hidden");
               } else {
                  boolean matched = Math.abs(
                        Rotation.COMPANION
                           .resolveFactorAlt(
                              MinecraftAccessor.getPlayer().getYRot()
                                 - Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.position(), null, 2, null).getYaw()
                           )
                     )
                     <= 45.0F;
                  boolean matched2 = flag && matched && value3 > value - 0.2 && this.isEnabled(flag2);
                  if (matched && !matched2 && value3 > value) {
                     return this.isLeavingGoblin(livingEntity, "can't step closer");
                  } else {
                     if (this.targetEntity == null) {
                        NebulaChatLogger.logText(this.text, "Fighting a goblin");
                        BlockMiningController.INSTANCE.updateState();
                        BlockMiningController.INSTANCE.stopTask();
                        this.targetEntity = livingEntity;
                        this.goblinTarget = miningTargetController;
                     }

                     this.enabled = flag2;
                     MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, matched2, false, null, null, null, flag2, null, 92, null);
                     FireVeilController.INSTANCE
                        .updateFB(
                           CombatTargetExtensions.asCombatTarget(livingEntity),
                           new FireVeilController.CombatSettings(this.meleeStrategy, true, new RotationSettings(doubleVal, true, false, null, null, null, null, 124, null), ((Runnable) () -> GoldenGoblinCombatTask.registerGoldenGoblinCombatTask(this, livingEntity)))
                        );
                     return true;
                  }
               }
            }
         }
      }
   }

   private LivingEntity resolveTargetEntity(Vec3 vec, double doubleVal) {
      AABB bounds = MinecraftAccessor.getPlayer().getBoundingBox().inflate(doubleVal + (double)1);
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.filter(
         SequencesKt.filter(sequence, GoldenGoblinCombatTask.Holder.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> GoldenGoblinCombatTask.matchesGoldenGoblinCombatTask(this, vec, doubleVal, (LivingEntity) livingEntity))
      );
      Iterator it = sequence2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            LivingEntity livingEntity2 = (LivingEntity)item;
            double distSq = livingEntity2.getBoundingBox().distanceToSqr(vec);

            do {
               Object item2 = it.next();
               LivingEntity livingEntity3 = (LivingEntity)item2;
               double distSq2 = livingEntity3.getBoundingBox().distanceToSqr(vec);
               if (Double.compare(distSq, distSq2) > 0) {
                  item = item2;
                  distSq = distSq2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (LivingEntity)obj;
   }

   public static final void registerGoldenGoblinCombatTask(GoldenGoblinCombatTask goldenGoblinCombatTask, LivingEntity livingEntity) {
      goldenGoblinCombatTask.itemSet.add(livingEntity);
   }

   public GoldenGoblinCombatTask(String text2) {
      this.text = text2;
      this.meleeStrategy = new MeleeCombatStrategy(null, 1, null);
      this.itemSet = Collections.newSetFromMap(new WeakHashMap());
   }

   private boolean isLeavingGoblin(LivingEntity livingEntity, String str) {
      NebulaChatLogger.logText(this.text, "Leaving the goblin alone, " + str);
      this.itemSet.add(livingEntity);
      this.processTarget();
      return false;
   }

   public final void resetState() {
      this.processTarget();
      this.itemSet.clear();
   }

   private boolean isTargetEntity(LivingEntity livingEntity) {
      return livingEntity.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity) && Objects.equals(livingEntity.getName().getString(), "Goblin ");
   }

   public final void processTarget() {
      if (this.targetEntity != null) {
         LivingEntity targetEntity2 = this.targetEntity;
         CombatTarget fb = FireVeilController.INSTANCE.getFB();
         if ((fb != null ? fb.getTargetEntity() : null) == targetEntity2) {
            FireVeilController.INSTANCE.stopTask();
         }

         this.targetEntity = null;
         this.count = 0;
         BlockMiningController.INSTANCE.applyEnabled(!this.enabled);
         if (this.goblinTarget != null) {
            MiningTargetController goblinTarget2 = this.goblinTarget;
            this.goblinTarget = null;
            MiningTargetController.Target currentTarget = goblinTarget2.getCurrentTarget();
            if (currentTarget != null) {
               MiningTargetController.Target target = currentTarget;
               if (!goblinTarget2.getBlockSelector().matchesBlockState(WorldUtils.getBlockStateOrCached(target.getPos()))) {
                  goblinTarget2.clearCurrentTarget();
               }
            }
         }
      }
   }

   public static final class Holder implements Function1 {
      public static final GoldenGoblinCombatTask.Holder INSTANCE = new GoldenGoblinCombatTask.Holder();

      public final Boolean resolveActive(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveActive(obj);
      }
   }
}
