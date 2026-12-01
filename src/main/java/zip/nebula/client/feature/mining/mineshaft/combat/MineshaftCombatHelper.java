package zip.nebula.client.feature.mining.mineshaft.combat;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.feature.miningqol.core.MineshaftStateTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathPoint;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.walk.WalkPath;
import zip.nebula.client.util.player.InteractionChecks;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.human.AimPointSampler;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.mining.core.MiningPositionHelper;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftNavigationHelper;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftVectorUtil;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftLeapPlanner;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
public final class MineshaftCombatHelper {
   public static final MineshaftCombatHelper.Companion COMPANION = new MineshaftCombatHelper.Companion(null);
   public final MineshaftRunState context;
   public final String label;
   public double distance;
   public int count;
   public final Function0 function;
   public final MeleeCombatStrategy jump;
   public final FireVeilController.CombatSettings contextPrimary;
   public FireVeilController.CombatSettings contextSecondary;
   public final MineshaftNavigationHelper mineshaftNavigationHelper;
   public Vec3 vec;
   public boolean enabled;
   public Integer index;
   public MineshaftCombatHelper.ApproachOption approachOption;
   public MineshaftMobType mineshaftMobType;
   public long timestamp;
   public Long elapsedMs;
   public String labelPrimary;
   public long timestampPrimary;
   public long timestampSecondary;
   public int tickCounter;
   public int countPrimary;
   public int tickCounterPrimary;
   public float ratio;
   public String labelSecondary;
   public Double score;
   public Vec3 vecPrimary;
   public Vec3 vecSecondary;
   public long timestampFallback;
   public String labelFallback;
   public int tickCounterSecondary;
   public final HashSet seenSet;
   public int tickCounterFallback;
   public int tickCounterExtra;
   public boolean enabledPrimary;

   public MineshaftCombatHelper(MineshaftRunState context2, String label2, double distance2, int count2, MineshaftLeapPlanner mineshaftLeapPlanner, boolean flag, Function0 function2) {
      this.context = context2;
      this.label = label2;
      this.distance = distance2;
      this.count = count2;
      this.function = function2;
      this.jump = new MeleeCombatStrategy(
         new MeleeCombatStrategy.MeleeWeaponSettings(((kotlin.jvm.functions.Function0) () -> MineshaftCombatHelper.matchesEnabled(flag)), ((kotlin.jvm.functions.Function1) entity -> MineshaftCombatHelper.matchesEntity((Entity) entity)), flag)
      );
      this.contextPrimary = new FireVeilController.CombatSettings(this.jump, new RotationSettings(MineshaftVectorUtil.getRotationSpeedModifier(), true, false, null, null, null, null, 124, null), ((Runnable) () -> MineshaftCombatHelper.processMineshaftCombatHelper(this)), ((Runnable) () -> MineshaftCombatHelper.processMineshaftCombatHelperPrimary(this)));
      this.contextSecondary = this.contextPrimary;
      this.mineshaftNavigationHelper = new MineshaftNavigationHelper(mineshaftLeapPlanner);
      this.approachOption = MineshaftCombatHelper.ApproachOption.APPROACH;
      this.mineshaftMobType = MineshaftMobType.UNKNOWN;
      this.labelPrimary = "none";
      this.labelFallback = "";
      this.seenSet = new HashSet();
   }

   public MineshaftCombatHelper(
      MineshaftRunState mineshaftRunState, String str, double doubleVal, int idx, MineshaftLeapPlanner mineshaftLeapPlanner, boolean flag, Function0 action, int offset, DefaultConstructorMarker defaultMarker
   ) {
      if ((offset & 16) != 0) {
         mineshaftLeapPlanner = null;
      }

      if ((offset & 32) != 0) {
         flag = false;
      }

      if ((offset & 64) != 0) {
         action = ((kotlin.jvm.functions.Function0) MineshaftCombatHelper::isReadySecondary);
      }

      this(mineshaftRunState, str, doubleVal, idx, mineshaftLeapPlanner, flag, action);
   }

   public final void setDistance(double distance2) {
      this.distance = distance2;
   }

   public final void setCount(int count2) {
      this.count = count2;
   }

   public final boolean isReady() {
      return this.mineshaftNavigationHelper.isReady() && this.mineshaftNavigationHelper.resolveNoLeaps() == null;
   }

   public final Integer getIndex() {
      return this.index;
   }

   public final MineshaftCombatHelper.ApproachOption getApproachOption() {
      return this.approachOption;
   }

   public final boolean isReadyPrimary() {
      if (FireVeilController.INSTANCE.isRunning()) {
         FireVeilController.CombatSettings entry = FireVeilController.INSTANCE.getEntry();
         if ((entry != null ? entry.getWeapon() : null) == this.jump) {
            return true;
         }
      }

      return false;
   }

   public final Boolean resolveFlagForHitResult(HitResult hitResult) {
      return this.isReadyPrimary()
         ? MineshaftEntityPredicates.canHandleEntity(
            hitResult instanceof EntityHitResult
               ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
               : null
         )
         : null;
   }

   public final MineshaftCombatContext resolveContextForMobFact(MineshaftMobFact mineshaftMobFact, LivingEntity livingEntity, long longVal) {
      if (this.index == null || mineshaftMobFact.getId() != this.index) {
         this.handleLetGo(mineshaftMobFact, longVal);
      }

      if (mineshaftMobFact.isKilled()) {
         return this.transformContext(MineshaftCombatContext.KilledSpec.INSTANCE);
      } else if (livingEntity != null && mineshaftMobFact.isTracked()) {
         String labelSecondary2 = this.labelSecondary;
         if (labelSecondary2 != null) {
            this.labelSecondary = null;
            return this.resolveContextForMobFact(mineshaftMobFact, labelSecondary2);
         } else {
            MineshaftCombatContext context2 = this.getContext();
            if (context2 != null) {
               return context2;
            } else {
               if (this.enabledPrimary) {
                  this.enabledPrimary = false;
                  if (this.context.getShortcutRecoveryRetries() >= 2) {
                     return this.transformContext(MineshaftCombatContext.WrongToolSpec.INSTANCE);
                  }
               }

               if (this.approachOption == MineshaftCombatHelper.ApproachOption.STRIKE) {
                  return this.resolveContextForMobFactPrimary(mineshaftMobFact, livingEntity, longVal);
               } else {
                  boolean flag = mineshaftMobFact.getReach() <= 3.0
                     && mineshaftMobFact.isClearLine()
                     && MineshaftEntityPredicates.canHandleEntity(livingEntity, MinecraftAccessor.getPlayer().getEyePosition())
                     && MiningPositionHelper.canReachTargetDefault(livingEntity.getBoundingBox(), MinecraftAccessor.getPlayer().position(), 0.0, 0.0, false, 28, null);
                  if (!flag
                     || this.mineshaftNavigationHelper.isReadyPrimary()
                     || this.vecPrimary != null && this.seenSet.contains(MinecraftAccessor.getPlayer().blockPosition())) {
                     return this.resolveContextForMobFact(mineshaftMobFact, livingEntity, longVal, flag);
                  } else {
                     this.applyMobFact(mineshaftMobFact, livingEntity, longVal, "in reach");
                     return this.resolveContextForMobFactPrimary(mineshaftMobFact, livingEntity, longVal);
                  }
               }
            }
         }
      } else {
         return this.transformContext(new MineshaftCombatContext.Failed("untracked"));
      }
   }

   public final void applyLabel(String str) {
      if (this.index != null && MineshaftStateTracker.INSTANCE.canHandleLabelSecondary(str)) {
         this.enabledPrimary = true;
         Integer indexAlt = this.getIndexAlt();
         int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
         if (indexAlt != null && indexAlt == selectedSlot) {
            MineshaftRunState context2 = this.context;
            int shortcutRecoveryRetries = context2.getShortcutRecoveryRetries();
            context2.setShortcutRecoveryRetries(shortcutRecoveryRetries + 1);
         }
      }
   }

   public final void handleLetGo() {
      if (this.index != null) {
         this.applyLabelPrimary("let go");
      }

      this.updateState();
      this.mineshaftNavigationHelper.updateStatePrimary();
      this.vec = null;
      this.index = null;
   }

   public final void handleMineshaftFight() {
      this.handleLetGo();
      HotbarSlotStack.INSTANCE.applyText("MineshaftFight");
      this.tickCounterExtra = 0;
      this.enabledPrimary = false;
      this.labelSecondary = null;
   }

   private void handleLetGo(MineshaftMobFact mineshaftMobFact, long timestamp2) {
      if (this.index != null) {
         this.applyLabelPrimary("let go");
      }

      this.updateState();
      this.mineshaftNavigationHelper.updateStatePrimary();
      this.vec = null;
      this.enabled = false;
      this.index = mineshaftMobFact.getId();
      this.mineshaftMobType = mineshaftMobFact.getKind();
      this.timestamp = timestamp2;
      this.elapsedMs = null;
      this.labelPrimary = "none";
      this.timestampSecondary = 0L;
      this.tickCounter = 0;
      this.labelSecondary = null;
      this.score = null;
      this.vecPrimary = null;
      this.vecSecondary = null;
      this.tickCounterSecondary = 0;
      this.seenSet.clear();
      this.tickCounterExtra = 0;
      this.tickCounterFallback = 0;
      this.tickCounterPrimary = 0;
      this.enabledPrimary = false;
   }

   private MineshaftCombatContext transformContext(MineshaftCombatContext mineshaftCombatContext) {
      this.updateState();
      this.mineshaftNavigationHelper.updateStatePrimary();
      this.vec = null;
      if (this.index != null) {
         this.applyLabelPrimary(this.resolveLabelForContext(mineshaftCombatContext));
      }

      this.index = null;
      return mineshaftCombatContext;
   }

   private void applyLabelPrimary(String str) {
      long tick = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick();
      MineshaftRunState context2 = this.context;
      String label2 = this.label;
      MineshaftMobType mineshaftMobType2 = this.mineshaftMobType;
      String text = str;
      Long val;
      if (this.elapsedMs != null) {
         long val2 = this.elapsedMs.longValue();
         MineshaftMobType mineshaftMobType3 = mineshaftMobType2;
         String text2 = label2;
         MineshaftRunState mineshaftRunState = context2;
         Long val3 = val2 - this.timestamp;
         context2 = mineshaftRunState;
         label2 = text2;
         mineshaftMobType2 = mineshaftMobType3;
         text = str;
         val = val3;
      } else {
         val = null;
      }

      Double score2 = this.score;
      String labelPrimary2 = this.labelPrimary;
      Long val4;
      if (this.elapsedMs != null) {
         long val5 = this.elapsedMs.longValue();
         String text3 = labelPrimary2;
         Double value = score2;
         Long val6 = val;
         String text4 = text;
         MineshaftMobType mineshaftMobType4 = mineshaftMobType2;
         String text5 = label2;
         MineshaftRunState mineshaftRunState2 = context2;
         Long val7 = tick - val5;
         context2 = mineshaftRunState2;
         label2 = text5;
         mineshaftMobType2 = mineshaftMobType4;
         text = text4;
         val = val6;
         score2 = value;
         labelPrimary2 = text3;
         val4 = val7;
      } else {
         val4 = null;
      }

      Long val8 = val4;
      String text6 = labelPrimary2;
      Double value2 = score2;
      Long val9 = val;
      String text7 = text;
      MineshaftMobType mineshaftMobType5 = mineshaftMobType2;
      String text8 = label2;
      context2.recordMobEngagement(new MineshaftMobSnapshot(text8, mineshaftMobType5, text7, val9, value2, text6, val8));
   }

   private void applyLabelSecondary(String str) {
      if (this.labelSecondary == null && this.approachOption == MineshaftCombatHelper.ApproachOption.STRIKE) {
         this.labelSecondary = str;
      }
   }

   private void applyMobFact(MineshaftMobFact mineshaftMobFact, LivingEntity livingEntity, long timestampPrimary2, String str) {
      this.mineshaftNavigationHelper.updateStatePrimary();
      this.vecPrimary = null;
      this.approachOption = MineshaftCombatHelper.ApproachOption.STRIKE;
      this.timestampPrimary = timestampPrimary2;
      this.contextSecondary = this.resolveContextForBlockPos(BlockPos.containing(MinecraftAccessor.getPlayer().position()));
      if (this.elapsedMs == null) {
         this.elapsedMs = timestampPrimary2;
         this.labelPrimary = Objects.equals(str, "in reach") ? "ours" : "weapon";
      }

      this.countPrimary = 0;
      this.ratio = livingEntity.getHealth();
      String label2 = this.label;
      double value = NebulaRuntime.computeDistance(mineshaftMobFact.getReach(), 1);
      String text = mineshaftMobFact.getText();
      NebulaChatLogger.logText("Mineshaft", label2 + ": " + text + " at " + value + ", striking, the weapon takes it (" + str + ")");
      FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(livingEntity), this.contextSecondary);
   }

   private FireVeilController.CombatSettings resolveContextForBlockPos(BlockPos pos) {
      FireVeilController.CombatSettings contextPrimary2 = this.contextPrimary;
      List list = CollectionsKt.listOf(resolveContextForBlockPos(pos, 4));
      PathfindingEngine.Settings settings = PathfindingEngine.Settings.copyWithDefaults(
         this.contextPrimary.getPathfindingSettings(),
         null,
         null,
         null,
         0.0,
         null,
         null,
         0.0,
         false,
         0L,
         null,
         null,
         null,
         null,
         null,
         null,
         CollectionsKt.listOf(resolveContextForBlockPos(pos, 3)),
         false,
         98303,
         null
      );
      return FireVeilController.CombatSettings.copyWithDefaults(
         contextPrimary2, null, false, false, false, false, false, false, null, settings, list, null, null, null, null, null, null, null, 130303, null
      );
   }

   private void updateState() {
      if (this.isReadyPrimary()) {
         FireVeilController.INSTANCE.stopTask();
      }

      if (this.approachOption == MineshaftCombatHelper.ApproachOption.STRIKE) {
         this.approachOption = MineshaftCombatHelper.ApproachOption.APPROACH;
         this.vecPrimary = null;
         if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         }
      }
   }

   private MineshaftCombatContext resolveContextForMobFact(MineshaftMobFact mineshaftMobFact, String str) {
      this.updateState();
      this.tickCounterPrimary = 0;
      this.tickCounter++;
      if (this.tickCounter > 3) {
         return this.transformContext(new MineshaftCombatContext.AwayFail("the weapon lost it 3 times, " + str, false));
      } else {
         String label2 = this.label;
         double value = NebulaRuntime.computeDistance(mineshaftMobFact.getReach(), 1);
         String text = mineshaftMobFact.getText();
         NebulaChatLogger.logText("Mineshaft", label2 + ": " + text + " at " + value + ", " + str + ", my own walk takes it again");
         return MineshaftCombatContext.RunningSpec.INSTANCE;
      }
   }

   private String resolveLabelForContext(MineshaftCombatContext mineshaftCombatContext) {
      String str;
      if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.RunningSpec.INSTANCE)) {
         str = "running";
      } else if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.KilledSpec.INSTANCE)) {
         str = "killed";
      } else if (mineshaftCombatContext instanceof MineshaftCombatContext.AwayFail) {
         str = "away: " + ((MineshaftCombatContext.AwayFail)mineshaftCombatContext).getReason();
      } else if (mineshaftCombatContext instanceof MineshaftCombatContext.Failed) {
         str = "failed: " + ((MineshaftCombatContext.Failed)mineshaftCombatContext).getReason();
      } else if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.WrongToolSpec.INSTANCE)) {
         str = "wrong tool";
      } else {
         if (!(mineshaftCombatContext instanceof MineshaftCombatContext.NoDrill)) {
            throw new NoWhenBranchMatchedException();
         }

         str = ((MineshaftCombatContext.NoDrill)mineshaftCombatContext).getWhy();
      }

      return str;
   }

   private Integer getIndexAlt() {
      Integer intVal;
      if (EnterMineshaftsFeature.INSTANCE.getGauntletKills()) {
         String[] strs = new String[]{"GEMSTONE_GAUNTLET"};
         intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
      } else {
         intVal = null;
      }

      if (intVal == null) {
         intVal = this.context.getPreferredMineSlot();
      }

      return intVal;
   }

   private MineshaftCombatContext getContext() {
      if (this.mineshaftNavigationHelper.isReadyPrimary()) {
         return null;
      } else {
         Integer indexAlt = this.getIndexAlt();
         if (indexAlt != null) {
            int idx = indexAlt;
            if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() == idx) {
               this.tickCounterExtra = 0;
               return null;
            } else if (ActionLockRegistry.INSTANCE.isAnyLockActive()) {
               return MineshaftCombatContext.RunningSpec.INSTANCE;
            } else {
               HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "MineshaftFight", null, 4, null);
               this.updateState();
               if (InteractionChecks.isNoScreenOpen()) {
                  this.tickCounterExtra++;
                  if (this.tickCounterExtra > 20) {
                     String str = "the drill didn't come to hand";
                     MineshaftRunState context2 = this.context;
                     context2.setPathFallbackRetries(context2.getPathFallbackRetries() + 1);
                     return this.transformContext(context2.getPathFallbackRetries() < 2 ? new MineshaftCombatContext.Failed(str) : new MineshaftCombatContext.NoDrill(str));
                  }
               }

               return MineshaftCombatContext.RunningSpec.INSTANCE;
            }
         } else {
            return this.transformContext(new MineshaftCombatContext.NoDrill("no drill on the hotbar"));
         }
      }
   }

   private MineshaftCombatContext resolveContextForMobFactPrimary(MineshaftMobFact mineshaftMobFact, LivingEntity livingEntity, long longVal) {
      this.mineshaftNavigationHelper.updateStatePrimary();
      FireVeilController.INSTANCE.updateFB(CombatTargetExtensions.asCombatTarget(livingEntity), this.contextSecondary);
      this.countPrimary = mineshaftMobFact.getReach() > 8.5 ? this.countPrimary + 1 : 0;
      if (longVal - this.timestampPrimary >= 20L && this.countPrimary >= 20) {
         return this.resolveContextForMobFact(mineshaftMobFact, "it got " + NebulaRuntime.computeDistance(mineshaftMobFact.getReach(), 1) + " away from the weapon");
      } else {
         if (livingEntity.getHealth() < this.ratio || (Boolean)this.function.invoke()) {
            this.tickCounterPrimary = 0;
         } else if (!ActionLockRegistry.INSTANCE.isAnyLockActive()) {
            this.tickCounterPrimary++;
            if (this.tickCounterPrimary >= 240) {
               return this.transformContext(new MineshaftCombatContext.AwayFail("no damage in 12 s", false));
            }
         }

         this.ratio = livingEntity.getHealth();
         return MineshaftCombatContext.RunningSpec.INSTANCE;
      }
   }

   private MineshaftCombatContext resolveContextForMobFact(MineshaftMobFact mineshaftMobFact, LivingEntity livingEntity, long longVal, boolean flag) {
      this.approachOption = MineshaftCombatHelper.ApproachOption.APPROACH;
      if (this.isReadyPrimary()) {
         FireVeilController.INSTANCE.stopTask();
      }

      this.tickCounterFallback++;
      if (this.tickCounterFallback > this.count) {
         return this.transformContext(new MineshaftCombatContext.AwayFail("the approach took too long", false));
      } else {
         AABB boundingBox = livingEntity.getBoundingBox();
         Vec3 vec2 = livingEntity.position();
         Vec3 vec3 = this.vec;
         if (vec3 != null) {
            return this.resolveContextForVec(vec3, longVal);
         } else {
            boolean matched;
            if (this.vecSecondary != null) {
               Vec3 vecSecondary2 = this.vecSecondary;
               matched = vecSecondary2.distanceTo(vec2) > Math.max(1.5, 0.25 * MinecraftAccessor.getPlayer().position().distanceTo(vec2));
            } else {
               matched = false;
            }

            boolean matched2 = matched;
            if (this.vecPrimary == null || matched2 && longVal - this.timestampFallback >= 10L && !this.mineshaftNavigationHelper.isReadyPrimary()) {
               Pair pair = MineshaftCombatHelper.Companion.resolvePairForContext(COMPANION, boundingBox, this.distance, this.seenSet, 0, 8, null);
               Pair pair2 = (Pair)pair.component1();
               String str = (String)pair.component2();
               if (pair2 == null) {
                  this.labelFallback = str;
               }

               if (pair2 == null && flag) {
                  this.vecPrimary = null;
                  return MineshaftCombatContext.RunningSpec.INSTANCE;
               }

               if (pair2 == null && this.isReady() && !this.enabled) {
                  this.enabled = true;
                  this.vec = vec2;
                  return this.resolveContextForVec(vec2, longVal);
               }

               if (pair2 == null) {
                  return this.transformContext(new MineshaftCombatContext.AwayFail(this.labelFallback, true));
               }

               Vec3 vec4 = (Vec3)pair2.component1();
               double value = ((Number)pair2.component2()).doubleValue();
               this.vecPrimary = vec4;
               this.vecSecondary = vec2;
               this.timestampFallback = longVal;
               if (this.score == null) {
                  this.score = value;
               }
            }

            Vec3 vecPrimary2 = this.vecPrimary;
            BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
            boolean matched3 = !this.seenSet.contains(pos) && BlockPos.containing(vecPrimary2).getY() >= pos.getY() - 2;
            if (matched3 && !this.mineshaftNavigationHelper.isReadyPrimary() && longVal - this.timestampSecondary >= 10L && mineshaftMobFact.getReach() <= 6.5 && this.canHandleEntity(livingEntity)) {
               this.timestampSecondary = longVal;
               Double value2 = MineshaftCombatHelper.Companion.resolveScoreForContext(COMPANION, vecPrimary2, 0, 2, null);
               if (value2 != null && value2 <= 6.0) {
                  this.applyMobFact(mineshaftMobFact, livingEntity, longVal, NebulaRuntime.computeDistance(value2, 1) + " blocks of walk");
                  return MineshaftCombatContext.RunningSpec.INSTANCE;
               }
            }

            switch (this.mineshaftNavigationHelper.resolvePhaseForVec(vecPrimary2, 0.4, boundingBox.getCenter(), longVal)) {
               case WALKING:
                  this.mineshaftNavigationHelper.setVecPrimary(boundingBox.getCenter());
                  break;
               case FAILED:
                  return this.transformContext(new MineshaftCombatContext.AwayFail("walk failed: " + this.mineshaftNavigationHelper.getLabel(), false));
               case ARRIVED:
                  this.tickCounterSecondary++;
                  if (this.tickCounterSecondary > 3) {
                     return this.transformContext(new MineshaftCombatContext.AwayFail("no cell brought it in reach", true));
                  }

                  this.seenSet.add(BlockPos.containing(vecPrimary2));
                  this.vecPrimary = null;
                  this.mineshaftNavigationHelper.updateStatePrimary();
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }

            return MineshaftCombatContext.RunningSpec.INSTANCE;
         }
      }
   }

   private MineshaftCombatContext resolveContextForVec(Vec3 vec2, long longVal) {
      return switch (this.mineshaftNavigationHelper.resolveNoLeaps(vec2, 3.0, longVal)) {
         case WALKING -> (MineshaftCombatContext)MineshaftCombatContext.RunningSpec.INSTANCE;
         case FAILED -> this.transformContext(
         this.mineshaftNavigationHelper.isEnabledNext()
            ? new MineshaftCombatContext.Failed(this.labelFallback + ", no leap now: " + this.mineshaftNavigationHelper.getLabel())
            : new MineshaftCombatContext.AwayFail(this.labelFallback + ", " + this.mineshaftNavigationHelper.getLabel(), true)
      );
         case ARRIVED -> {
            this.vec = null;
            this.vecPrimary = null;
            this.mineshaftNavigationHelper.updateStatePrimary();
            yield MineshaftCombatContext.RunningSpec.INSTANCE;
         }
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private boolean canHandleEntity(LivingEntity livingEntity) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      AABB boundingBox = livingEntity.getBoundingBox();
      return AimPointSampler.findBestVisiblePointDefault(boundingBox, eyePosition, 8.5, boundingBox.getCenter().subtract(eyePosition).normalize(), null, null, 48, null) != null;
   }

   private static final SpatialRegion resolveContextForBlockPos(BlockPos pos, int idx) {
      return SpatialRegion.FACTORY.boxBetweenBlocks(pos.offset(-64, -64, -64), pos.offset(64, -idx, 64));
   }

   public static final boolean isReadySecondary() {
      return false;
   }

   public static final boolean matchesEnabled(boolean flag) {
      return flag;
   }

   public static final boolean matchesEntity(Entity entity) {
      return MineshaftEntityPredicates.canHandleEntity(entity);
   }

   public static final void processMineshaftCombatHelper(MineshaftCombatHelper mineshaftCombatHelper) {
      mineshaftCombatHelper.applyLabelSecondary("the weapon found no spot to hit it from");
   }

   public static final void processMineshaftCombatHelperPrimary(MineshaftCombatHelper mineshaftCombatHelper) {
      mineshaftCombatHelper.applyLabelSecondary("the weapon's walk failed");
   }

   public static final class Companion {
      public Companion() {
      }

      public final Pair resolveNoCell(AABB bounds, double doubleVal, Set set, int idx) {
         Object obj = null;
         obj = "no cell";
         byte sizeDp = 3;

         for (int i = 0; i < sizeDp; i++) {
            Vec3 vec2 = MiningPositionHelper.findBestStandPosition(bounds, true, set);
            if (vec2 == null) {
               return TuplesKt.to(null, obj);
            }

            Vec3 vec3 = vec2;
            boolean flag = MiningPositionHelper.canReachTargetDefault(bounds, vec3, 0.4, 0.0, false, 24, null);
            Double value = flag ? MineshaftCombatHelper.COMPANION.resolveScoreForVec(vec3, idx) : null;
            if (value != null && value <= doubleVal) {
               WalkPath walkPath = resolveWalkPathForContext(
                  MineshaftCombatHelper.COMPANION,
                  (Vec3)PathGeometryHelper.INSTANCE.snapToWalkableSurface(vec3).getFirst(),
                  CollectionsKt.listOf(PathGeometryHelper.INSTANCE.getSnappedStartPos()),
                  0.0F,
                  idx,
                  4,
                  null
               );
               if ((walkPath != null) && (walkPath.isEnabled())) {
                  return TuplesKt.to(TuplesKt.to(vec3, value), "");
               }
            }

            set.add(BlockPos.containing(vec3));
            obj = !flag
               ? "no cell the server takes a hit from"
               : (
                  value == null
                     ? "no walk to a cell in reach"
                     : (value > doubleVal ? "no walk within " + (int)doubleVal + " blocks" : "no walk out of the cells in reach")
               );
         }

         return TuplesKt.to(null, obj);
      }

      public static Pair resolvePairForContext(MineshaftCombatHelper.Companion companion, AABB bounds, double doubleVal, Set set, int idx, int offset, Object obj) {
         if ((offset & 8) != 0) {
            idx = 64000;
         }

         return companion.resolveNoCell(bounds, doubleVal, set, idx);
      }

      public final Double resolveScoreForVec(Vec3 vec2, int idx) {
         WalkPath walkPath = this.resolveWalkPathForItems(CollectionsKt.listOf(PathGeometryHelper.INSTANCE.snapToWalkableSurface(vec2).getFirst()), 0.0F, idx);
         if (walkPath == null) {
            return null;
         } else {
            WalkPath walkPath2 = walkPath;
            return walkPath2.isEnabled() ? this.resolveDistanceForItems(walkPath2.getNodes()) : null;
         }
      }

      public static Double resolveScoreForContext(MineshaftCombatHelper.Companion companion, Vec3 vec2, int idx, int offset, Object obj) {
         if ((offset & 2) != 0) {
            idx = 64000;
         }

         return companion.resolveScoreForVec(vec2, idx);
      }

      public final WalkPath resolveWalkPathForItems(List list, float floatVal, int idx) {
         return this.resolveWalkPathForVec(PathGeometryHelper.INSTANCE.getSnappedStartPos(), list, floatVal, idx);
      }

      public static WalkPath resolveWalkPathForContext(MineshaftCombatHelper.Companion companion, List list, float floatVal, int idx, int offset, Object obj) {
         if ((offset & 4) != 0) {
            idx = 64000;
         }

         return companion.resolveWalkPathForItems(list, floatVal, idx);
      }

      public final WalkPath resolveWalkPathForVec(Vec3 vec2, List list, float floatVal, int idx) {

         Object obj;
         try {
            obj = this;
            obj = KotlinResultUtils.of(PathfindingEngine.resolveWalkPath(PathfindingEngine.INSTANCE, vec2, list, floatVal, idx, false, false, 48, null));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         return (WalkPath)(KotlinResultUtils.isFailure(obj) ? null : obj);
      }

      public static WalkPath resolveWalkPathForContext(MineshaftCombatHelper.Companion companion, Vec3 vec2, List list, float floatVal, int idx, int offset, Object obj) {
         if ((offset & 4) != 0) {
            floatVal = 0.0F;
         }

         if ((offset & 8) != 0) {
            idx = 64000;
         }

         return companion.resolveWalkPathForVec(vec2, list, floatVal, idx);
      }

      public final double resolveDistanceForItems(List list) {
         Iterable iterable = list;
         Iterator it = iterable.iterator();
         List list2;
         if (!it.hasNext()) {
            list2 = CollectionsKt.emptyList();
         } else {
            List list3 = new ArrayList();
            Object obj = it.next();

            while (it.hasNext()) {
               Object item = it.next();
               PathPoint pathPoint = (PathPoint)item;
               PathPoint pathPoint2 = (PathPoint)obj;
               list3.add(pathPoint2.getFeet().distanceTo(pathPoint.getFeet()));
               obj = item;
            }

            list2 = list3;
         }

         return CollectionsKt.sumOfDouble(list2);
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public static enum ApproachOption {
      APPROACH,
      STRIKE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   

   public MineshaftCombatHelper(MineshaftRunState mineshaftRunState, String str, double doubleVal, int idx) {
      this(mineshaftRunState, str, doubleVal, idx, (MineshaftLeapPlanner) null, false, (kotlin.jvm.functions.Function0) null, 112, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public MineshaftCombatHelper(MineshaftRunState mineshaftRunState, String str, double doubleVal, int idx, MineshaftLeapPlanner mineshaftLeapPlanner) {
      this(mineshaftRunState, str, doubleVal, idx, mineshaftLeapPlanner, false, (kotlin.jvm.functions.Function0) null, 96, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
