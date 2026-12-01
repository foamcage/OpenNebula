package zip.nebula.client.feature.mining.mineshaft.step;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.collections.ArrayDeque;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.feature.miningqol.core.MineshaftStateTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.mining.block.ClearStandingSpaceTask;
import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootFightTracker;
import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootHitSample;
import zip.nebula.client.feature.mining.mineshaft.combat.LittlefootTrackingState;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatContext;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftCombatHelper;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftEntityMatcher;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftEntityPredicates;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobFact;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobThreatEvaluator;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftMobType;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftSafetyMonitor;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftWardrobeGuard;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftDrillHelper;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftFacts;
import zip.nebula.client.feature.mining.mineshaft.core.ShaftPoint;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftLeapPlanner;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftRunState;
public final class MineshaftLittlefootStep extends AbstractMineshaftStep {


    public MineshaftCombatHelper entry = this.resolveLittlefoot();

    public Integer count;

    public Integer secondaryCount;

    public boolean enabled;

    public final HashSet trackedSet = new HashSet();

    public boolean secondaryEnabled;

    public Long timestamp;

    public int altCount;

    public int fallbackCount;

    public boolean altEnabled;

    public final ArrayDeque pendingQueue = new ArrayDeque();

    public Long secondaryTimestamp;

    public Long altTimestamp;

    public ShaftPoint secondaryEntry;

    public Long fallbackTimestamp;

    public LittlefootFightTracker littlefootFightTracker;

    public Float factor;

    public int extraCount;

    public int auxCount;

    public int extendedCount;

    public Long extraTimestamp;

    public MineshaftMobFact altEntry;

    public Double amount;

    public String lookingLabel = "looking for it";

    public int deferredCount;

    public final MineshaftDrillHelper noDrillOn = new MineshaftDrillHelper("Littlefoot");

    public MineshaftWardrobeGuard mineshaftWardrobeGuard = new MineshaftWardrobeGuard();

    public MineshaftStepOutcome running;


    public MineshaftLittlefootStep(MineshaftRunState mineshaftRunState) {
        super(mineshaftRunState);
    }

    public final String getLookingLabel() {
        return this.lookingLabel;
    }

    public final int getDeferredCount() {
        return this.deferredCount;
    }

    @Override
    public boolean isInteractionActive() {
        return this.mineshaftWardrobeGuard.isEnabled();
    }

    @Override
    public Boolean canClickHitResult(HitResult hitResult) {
        Boolean boolVal = this.noDrillOn.resolveFlagForHitResult(hitResult);
        if (boolVal != null) {
            boolean flag = boolVal;
            return flag;
        } else if (!this.entry.isReadyPrimary()) {
            return null;
        } else {
            if (hitResult instanceof EntityHitResult) {
                Entity entity = (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity();
                if (entity != null) {
                    Entity entity2 = entity;
                    if (this.count != null && entity2.getId() == this.count && MineshaftEntityPredicates.canHandleEntitySecondary(entity2)) {
                        return true;
                    }
                    if (this.secondaryCount != null && entity2.getId() == this.secondaryCount && MineshaftEntityPredicates.canHandleEntity(entity2)) {
                        return true;
                    }
                    return !this.enabled && MineshaftEntityPredicates.canHandleEntity(entity2);
                }
            }
            return false;
        }
    }

    @Override
    public void onChatMessage(String str) {
        this.entry.applyLabel(str);
        LittlefootTrackingState fossilSearchState = this.getMineshaftContext().getFossilSearchState();
        if (Objects.equals(MineshaftStateTracker.INSTANCE.parseTextPrimary(str), MineshaftMobType.LITTLEFOOT.getLabel())) {
            int secondaryCount2 = fossilSearchState.getSecondaryCount();
            fossilSearchState.setSecondaryCount(secondaryCount2 + 1);
            this.fallbackTimestamp = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick();
        }
        Pair pair = MineshaftStateTracker.INSTANCE.parseTextNext(str);
        if (pair != null) {
            Pair pair2 = pair;
            pair = Objects.equals(pair2.getFirst(), MineshaftMobType.LITTLEFOOT.getLabel()) ? pair2 : null;
            if (pair != null) {
                Pair pair3 = pair;
                fossilSearchState.setAltCount(fossilSearchState.getAltCount() + ((Number) pair3.getSecond()).intValue());
            }
        }
    }

    private MineshaftCombatHelper resolveLittlefoot() {
        return new MineshaftCombatHelper(this.getMineshaftContext(), "Littlefoot", 200.0, 1200, new MineshaftLeapPlanner(this, "Littlefoot", ((kotlin.jvm.functions.Function0) () -> MineshaftLittlefootStep.resolveSecondaryCount(this))), true, ((kotlin.jvm.functions.Function0) () -> MineshaftLittlefootStep.canHandleMineshaftLittlefoot((MineshaftLittlefootStep) (this))));
    }

    private boolean shouldLittlefootFight() {
        if (this.littlefootFightTracker == null) {
            return false;
        } else {
            LittlefootFightTracker littlefootFightTracker2 = this.littlefootFightTracker;
            Long timestamp2 = littlefootFightTracker2.getTimestamp();
            if (timestamp2 == null) {
                return false;
            } else {
                long val = timestamp2;
                return littlefootFightTracker2.getSecondaryTimestamp() == null && MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick() - val <= 120L;
            }
        }
    }

    @Override
    public void resetTask() {
        this.entry = this.resolveLittlefoot();
        this.secondaryCount = null;
        this.enabled = false;
        this.pendingQueue.clear();
        this.altEnabled = false;
        this.secondaryTimestamp = null;
        this.getMineshaftContext().setFossilCombatEngaged(this.secondaryEnabled);
    }

    @Override
    public MineshaftStepOutcome tickTask() {
        MineshaftStepOutcome running2 = this.running;
        if (this.running == null) {
            MineshaftStepOutcome mineshaftStepOutcome = this.resolveRunning();
            running2 = mineshaftStepOutcome != MineshaftStepOutcome.RUNNING ? mineshaftStepOutcome : null;
            if ((mineshaftStepOutcome != MineshaftStepOutcome.RUNNING ? mineshaftStepOutcome : null) != null) {
                mineshaftStepOutcome = running2;
                this.running = mineshaftStepOutcome;
                running2 = mineshaftStepOutcome;
            } else {
                running2 = null;
            }
            if (running2 == null) {
                return MineshaftStepOutcome.RUNNING;
            }
        }
        MineshaftStepOutcome mineshaftStepOutcome2 = running2;
        int idx = EnterMineshaftsFeature.INSTANCE.getLittlefootLoadout().intValue();
        Integer intVal = EnterMineshaftsFeature.INSTANCE.getMiningLoadout().intValue();
        int index = intVal.intValue();
        Integer intVal2 = index > 0 && this.getMineshaftContext().getFossilTracker().getTimestamp() > 0L && this.getMineshaftContext().getFossilTracker().getText() == null ? intVal : null;
        return !this.getMineshaftContext().isLittlefootEscapeTriggered() && idx > 0 && this.getMineshaftContext().getLastObservedFossilCount() == idx && this.shouldMineshaftWardrobe(intVal2 != null ? intVal2 : EnterMineshaftsFeature.INSTANCE.getSpawningLoadout().intValue()) ? MineshaftStepOutcome.RUNNING : mineshaftStepOutcome2;
    }

    private boolean shouldMineshaftWardrobe(int idx) {
        if (idx > 0 && this.getMineshaftContext().getLastObservedFossilCount() != idx) {
            if (!this.mineshaftWardrobeGuard.isEnabled()) {
                this.entry.handleLetGo();
            }
            if (!this.mineshaftWardrobeGuard.shouldSecondaryEnabled(idx)) {
                return true;
            } else {
                this.getMineshaftContext().setLastObservedFossilCount(idx);
                this.mineshaftWardrobeGuard = new MineshaftWardrobeGuard();
                return false;
            }
        } else {
            return false;
        }
    }

    private MineshaftStepOutcome resolveRunning() {
        ShaftFacts shaftFactsAlt = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt();
        long tick = shaftFactsAlt.getTick();
        int count2 = EnterMineshaftsFeature.INSTANCE.getCount();
        LittlefootTrackingState fossilSearchState = this.getMineshaftContext().getFossilSearchState();
        long timestamp2 = fossilSearchState.getTimestamp();
        fossilSearchState.setTimestamp(timestamp2 + 1L);
        this.getMineshaftContext().setActiveFossilMobEntityId(null);
        MineshaftStepOutcome mineshaftStepOutcome = this.resolveAltTimestamp(shaftFactsAlt);
        if (mineshaftStepOutcome != null) {
            return mineshaftStepOutcome;
        } else {
            MineshaftMobFact mineshaftMobFact;
            label227: {
                if (this.count != null) {
                    int idx = this.count.intValue();
                    Iterable mobs = shaftFactsAlt.getMobs();
                    label223: {
                        for (Object item : mobs) {
                            MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact) item;
                            if (mineshaftMobFact2.getId() == idx) {
                                mineshaftMobFact = (MineshaftMobFact) item;
                                break label223;
                            }
                        }
                        mineshaftMobFact = null;
                    }
                    if (mineshaftMobFact != null) {
                        break label227;
                    }
                }
                mineshaftMobFact = MineshaftSafetyMonitor.INSTANCE.resolveEntry(shaftFactsAlt);
                if (mineshaftMobFact == null) {
                    return this.resolveLittlefootSeen();
                }
            }
            MineshaftMobFact mineshaftMobFact3 = mineshaftMobFact;
            this.count = mineshaftMobFact3.getId();
            if (mineshaftMobFact3.isKilled()) {
                return this.resolveRunning(mineshaftMobFact3, shaftFactsAlt);
            } else if (!this.secondaryEnabled && !mineshaftMobFact3.isTracked()) {
                return this.skipWithReason("its Littlefoot is out of tracking");
            } else {
                if (!this.secondaryEnabled) {
                    String str = MineshaftSafetyMonitor.INSTANCE.resolveText(shaftFactsAlt, count2);
                    if (str != null) {
                        return this.resolveRunningAlt(str, shaftFactsAlt);
                    }
                    if (shaftFactsAlt.getHealthFraction() < 0.9) {
                        return this.resolveMineshaft(shaftFactsAlt);
                    }
                    this.secondaryEnabled = true;
                    this.getMineshaftContext().setFossilCombatEngaged(true);
                    this.extraCount = 0;
                    this.auxCount = 0;
                    this.factor = null;
                    LittlefootFightTracker littlefootFightTracker2 = new LittlefootFightTracker();
                    this.getMineshaftContext().getFossilSearchState().getEntriesList().add(littlefootFightTracker2);
                    this.littlefootFightTracker = littlefootFightTracker2;
                    this.extendedCount = shaftFactsAlt.getMobHits();
                    this.extraTimestamp = null;
                    this.amount = null;
                    if (this.getMineshaftContext().getFossilSearchState().getFallbackCount() == null) {
                        this.getMineshaftContext().getFossilSearchState().setFallbackCount(shaftFactsAlt.getCold());
                    }
                    String text = mineshaftMobFact3.getText();
                    double value = NebulaRuntime.computeDistance(mineshaftMobFact3.getSpot().distanceTo(shaftFactsAlt.getPlayer()), 1);
                    int cold = shaftFactsAlt.getCold();
                    double value2 = value;
                    String text2 = text;
                    NebulaChatLogger.logText("Mineshaft", "Littlefoot: going for " + text2 + ", " + value2 + " blocks away, Cold " + cold);
                }
                this.updateLittlefootFight(mineshaftMobFact3, shaftFactsAlt);
                this.auxCount = shaftFactsAlt.getHealthFraction() < 0.5 ? this.auxCount + 1 : 0;
                MineshaftSafetyMonitor mineshaftSafetyMonitor = MineshaftSafetyMonitor.INSTANCE;
                ShaftFacts shaftFacts = shaftFactsAlt;
                int index = count2;
                long val;
                if (this.timestamp != null) {
                    long val2 = this.timestamp.longValue();
                    MineshaftSafetyMonitor mineshaftSafetyMonitor2 = mineshaftSafetyMonitor;
                    long val3 = tick - val2;
                    mineshaftSafetyMonitor = mineshaftSafetyMonitor2;
                    shaftFacts = shaftFactsAlt;
                    index = count2;
                    val = val3;
                } else {
                    val = 0L;
                }
                String text3 = mineshaftSafetyMonitor.resolveText(shaftFacts, index, val, this.auxCount);
                if (text3 != null) {
                    return this.resolveRunningAlt(text3, shaftFactsAlt);
                } else if (!mineshaftMobFact3.isTracked()) {
                    return this.resolveSecondaryTimestamp(mineshaftMobFact3, shaftFactsAlt);
                } else {
                    this.secondaryTimestamp = null;
                    boolean flag = (this.littlefootFightTracker != null ? this.littlefootFightTracker.getTimestamp() : null) == null && mineshaftMobFact3.getReach() <= 12.0 && this.entry.getApproachOption() != MineshaftCombatHelper.ApproachOption.STRIKE;
                    if ((this.mineshaftWardrobeGuard.isEnabled() || flag) && this.shouldMineshaftWardrobe(EnterMineshaftsFeature.INSTANCE.getLittlefootLoadout().intValue())) {
                        this.lookingLabel = "swapping loadout";
                        return MineshaftStepOutcome.RUNNING;
                    } else {
                        if (this.entry.getIndex() == null || this.noDrillOn.hasBlockPos()) {
                            MineshaftStepOutcome mineshaftStepOutcome2 = this.resolveNoDrill(shaftFactsAlt);
                            if (mineshaftStepOutcome2 != null) {
                                return mineshaftStepOutcome2;
                            }
                        }
                        MineshaftMobFact mineshaftMobFact4 = this.resolveSecondaryCount(shaftFactsAlt, mineshaftMobFact3);
                        if (mineshaftMobFact4 == null && this.shouldPendingQueue(mineshaftMobFact3, shaftFactsAlt)) {
                            return this.resolveFallbackCount(shaftFactsAlt);
                        } else {
                            this.altEnabled = false;
                            mineshaftMobFact = mineshaftMobFact4;
                            if (mineshaftMobFact4 == null) {
                                mineshaftMobFact = mineshaftMobFact3;
                            }
                            MineshaftMobFact mineshaftMobFact5 = mineshaftMobFact;
                            if (mineshaftMobFact5.getId() == mineshaftMobFact3.getId() && this.entry.getApproachOption() != MineshaftCombatHelper.ApproachOption.STRIKE) {
                                this.altCount++;
                                if (this.altCount > 1200) {
                                    return this.resolveRunningAlt("the approach took too long", shaftFactsAlt);
                                }
                            }
                            MineshaftCombatContext mineshaftCombatContext = this.entry.resolveContextForMobFact(mineshaftMobFact5, MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(mineshaftMobFact5.getId()), tick);
                            if (mineshaftMobFact5.getId() != mineshaftMobFact3.getId()) {
                                return this.resolveFighting(mineshaftMobFact5, mineshaftCombatContext, shaftFactsAlt);
                            } else {
                                MineshaftStepOutcome mineshaftStepOutcome3;
                                if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.RunningSpec.INSTANCE)) {
                                    boolean matched = this.entry.getApproachOption() == MineshaftCombatHelper.ApproachOption.STRIKE;
                                    if (matched) {
                                        this.getMineshaftContext().setActiveFossilMobEntityId(mineshaftMobFact3.getId());
                                        if (this.timestamp == null) {
                                            this.timestamp = tick;
                                        }
                                    }
                                    this.lookingLabel = matched ? "striking" : "walking to it";
                                    mineshaftStepOutcome3 = MineshaftStepOutcome.RUNNING;
                                } else if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.KilledSpec.INSTANCE)) {
                                    mineshaftStepOutcome3 = this.resolveRunning(mineshaftMobFact3, shaftFactsAlt);
                                } else if (mineshaftCombatContext instanceof MineshaftCombatContext.AwayFail) {
                                    if (ClearStandingSpaceTask.isReady()) {
                                        NebulaChatLogger.logText("Mineshaft", "Littlefoot: " + ((MineshaftCombatContext.AwayFail) mineshaftCombatContext).getReason() + ", but no walk starts where I stand, freeing myself first");
                                        this.entry.handleLetGo();
                                        mineshaftStepOutcome3 = MineshaftStepOutcome.RUNNING;
                                    } else {
                                        mineshaftStepOutcome3 = this.resolveRunningAlt(((MineshaftCombatContext.AwayFail) mineshaftCombatContext).getReason(), shaftFactsAlt);
                                    }
                                } else if (mineshaftCombatContext instanceof MineshaftCombatContext.Failed) {
                                    mineshaftStepOutcome3 = MineshaftStepOutcome.RUNNING;
                                } else if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.WrongToolSpec.INSTANCE)) {
                                    mineshaftStepOutcome3 = this.resolveRunningAlt("the held pickaxe can't damage it", shaftFactsAlt);
                                } else {
                                    if (!(mineshaftCombatContext instanceof MineshaftCombatContext.NoDrill)) {
                                        throw new NoWhenBranchMatchedException();
                                    }
                                    this.resolveRunningAlt(((MineshaftCombatContext.NoDrill) mineshaftCombatContext).getWhy(), shaftFactsAlt);
                                    mineshaftStepOutcome3 = this.failWithReason(((MineshaftCombatContext.NoDrill) mineshaftCombatContext).getWhy());
                                }
                                return mineshaftStepOutcome3;
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void stopTask() {
        this.mineshaftWardrobeGuard.updateSecondaryEnabled();
        this.mineshaftWardrobeGuard = new MineshaftWardrobeGuard();
        this.entry.handleMineshaftFight();
        this.noDrillOn.updateState();
        this.getMineshaftContext().setActiveFossilMobEntityId(null);
        this.getMineshaftContext().setFossilCombatEngaged(false);
    }

    private MineshaftStepOutcome resolveMineshaft(ShaftFacts shaftFacts) {
        if (this.extraCount == 0) {
            NebulaChatLogger.logText("Mineshaft", "Littlefoot: health at " + this.resolveText(shaftFacts.getHealthFraction()) + ", waiting for " + this.resolveText(0.9) + " before the fight");
        }
        this.extraCount++;
        if (this.extraCount > 400) {
            return this.resolveRunningAlt("health under " + this.resolveText(0.9) + " for 20 s", shaftFacts);
        } else {
            this.entry.handleLetGo();
            this.lookingLabel = "waiting for health";
            return MineshaftStepOutcome.RUNNING;
        }
    }

    private void updateLittlefootFight(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts) {
        boolean flag = false;
        String str = null;
        LittlefootHitSample littlefootHitSample = null;
        if (this.littlefootFightTracker != null) {
            LittlefootFightTracker littlefootFightTracker2 = this.littlefootFightTracker;
            long tick = shaftFacts.getTick();
            Object player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = ((LocalPlayer) player);
                LivingEntity livingEntity = MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(mineshaftMobFact.getId());
                if (livingEntity != null) {
                    LivingEntity livingEntity2 = livingEntity;
                    float health = livingEntity2.getHealth();
                    float amount3;
                    if (this.factor != null) {
                        amount3 = this.factor;
                    } else {
                        this.factor = health;
                        amount3 = health;
                    }
                    float amount4 = amount3;
                    if (littlefootFightTracker2.getTimestamp() == null && health < amount4) {
                        littlefootFightTracker2.setTimestamp(tick);
                    }
                    label173: {
                        Long timestamp2 = littlefootFightTracker2.getTimestamp();
                        if (timestamp2 != null && tick - timestamp2 > 20L) {
                            Double secondaryAmount = littlefootFightTracker2.getSecondaryAmount();
                            boolean matched;
                            if (secondaryAmount != null) {
                                double value = secondaryAmount.doubleValue();
                                matched = (double) health < value;
                            } else {
                                matched = false;
                            }
                            if (matched) {
                                flag = true;
                                break label173;
                            }
                        }
                        flag = false;
                    }
                    boolean matched2 = flag;
                    if (littlefootFightTracker2.getSecondaryTimestamp() == null && (mineshaftMobFact.isAngered() || matched2)) {
                        MineshaftEntityMatcher mineshaftEntityMatcher = MineshaftCorpseDetector.INSTANCE.resolveContextForCount(mineshaftMobFact.getId());
                        if (mineshaftEntityMatcher != null) {
                            mineshaftEntityMatcher.setFallbackEnabled(true);
                        }
                        String text;
                        label161: {
                            littlefootFightTracker2.setSecondaryTimestamp(tick);
                            littlefootFightTracker2.setAmount((double) health);
                            str = "Mineshaft";
                            Long timestamp3 = littlefootFightTracker2.getTimestamp();
                            if (timestamp3 != null) {
                                long val = timestamp3.longValue();
                                String text2 = "Mineshaft";
                                text = tick - val + " ticks after the first hit";
                                str = text2;
                                if (text != null) {
                                    break label161;
                                }
                            }
                            text = "before a hit landed";
                        }
                        NebulaChatLogger.logText(str, "Littlefoot: angered " + text + ", striking");
                    }
                    Double secondaryAmount2 = littlefootFightTracker2.getSecondaryAmount();
                    boolean matched3;
                    if (secondaryAmount2 != null) {
                        double value2 = secondaryAmount2.doubleValue();
                        matched3 = !((double) health < value2);
                    } else {
                        matched3 = false;
                    }
                    if (!matched3) {
                        littlefootFightTracker2.setSecondaryAmount((double) health);
                        littlefootFightTracker2.setAltTimestamp(tick);
                    }
                }
                littlefootFightTracker2.setAltAmount(Math.min(littlefootFightTracker2.getAltAmount(), shaftFacts.getHealthFraction()));
                double health2 = (double) player2.getHealth();
                if (shaftFacts.getMobHits() > this.extendedCount) {
                    this.extendedCount = shaftFacts.getMobHits();
                    this.extraTimestamp = tick;
                    Iterable mobs = shaftFacts.getMobs();
                    Iterator it = mobs.iterator();
                    player = null;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact) obj;
                        int id = mineshaftMobFact2.getId();
                        Integer lastHitMob = shaftFacts.getLastHitMob();
                        if (lastHitMob != null && id == lastHitMob) {
                            player = obj;
                            break;
                        }
                    }
                    this.altEntry = (MineshaftMobFact)(player);
                }
                Double amount2 = this.amount;
                Long extraTimestamp2 = this.extraTimestamp;
                if (extraTimestamp2 != null && amount2 != null && (health2 < amount2 || tick - extraTimestamp2 > 3L)) {
                    MineshaftMobFact mineshaftMobFact3;
                    double value3;
                    Collection collection;
                    String text3;
                    label131: {
                        mineshaftMobFact3 = this.altEntry;
                        value3 = RangesKt.coerceAtLeast(amount2 - health2, 0.0);
                        collection = littlefootFightTracker2.getEntriesList();
                        if (mineshaftMobFact3 != null) {
                            MineshaftMobType kind = mineshaftMobFact3.getKind();
                            if (kind != null) {
                                text3 = kind.getLabel();
                                if (text3 != null) {
                                    break label131;
                                }
                            }
                        }
                        text3 = "unknown";
                    }
                    littlefootHitSample = new LittlefootHitSample(text3, value3, mineshaftMobFact3 != null ? mineshaftMobFact3.getReach() : -1.0, shaftFacts.getHealthFraction());
                    collection.add(littlefootHitSample);
                    this.extraTimestamp = null;
                }
                this.amount = health2;
            }
        }
    }

    private String resolveText(double doubleVal) {
        return (int) (doubleVal * (double) 100) + "%";
    }

    private MineshaftStepOutcome resolveNoDrill(ShaftFacts shaftFacts) {
        if (!this.noDrillOn.hasBlockPos() && !ClearStandingSpaceTask.isReady()) {
            return null;
        } else {
            if (!this.noDrillOn.hasBlockPos()) {
                this.entry.handleMineshaftFight();
            }
            MineshaftDrillHelper.Stuck stuck = this.noDrillOn.getStuck();
            MineshaftStepOutcome mineshaftStepOutcome;
            if (Objects.equals(stuck, MineshaftDrillHelper.Stuck.FreeEntry.INSTANCE)) {
                mineshaftStepOutcome = null;
            } else if (Objects.equals(stuck, MineshaftDrillHelper.Stuck.WorkingEntry.INSTANCE)) {
                this.lookingLabel = "freeing myself";
                mineshaftStepOutcome = MineshaftStepOutcome.RUNNING;
            } else {
                if (!(stuck instanceof MineshaftDrillHelper.Stuck.StuckPrimary)) {
                    throw new NoWhenBranchMatchedException();
                }
                mineshaftStepOutcome = this.resolveCount(shaftFacts) != null ? this.resolveRunningAlt("wedged, " + ((MineshaftDrillHelper.Stuck.StuckPrimary) stuck).getWhy(), shaftFacts) : this.resolveLittlefootFight("wedged, " + ((MineshaftDrillHelper.Stuck.StuckPrimary) stuck).getWhy(), shaftFacts);
            }
            return mineshaftStepOutcome;
        }
    }

    private MineshaftMobFact resolveSecondaryCount(ShaftFacts shaftFacts, MineshaftMobFact mineshaftMobFact) {
        Integer secondaryCount2 = this.secondaryCount;
        if (secondaryCount2 != null) {
            int idx = secondaryCount2.intValue();
            Iterable mobs = shaftFacts.getMobs();
            Iterator it = mobs.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                Object item2 = it.next();
                MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact) item2;
                if (mineshaftMobFact2.getId() == idx && (mineshaftMobFact2.isKilled() || mineshaftMobFact2.isTracked() && mineshaftMobFact2.getReach() <= 4.0)) {
                    obj = item2;
                    break;
                }
            }
            MineshaftMobFact mineshaftMobFact3 = (MineshaftMobFact) obj;
            if (mineshaftMobFact3 != null) {
                return mineshaftMobFact3;
            }
        }
        if (this.secondaryCount != null) {
            this.entry.handleLetGo();
        }
        this.secondaryCount = null;
        this.enabled = false;
        Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
        if (this.entry.getApproachOption() == MineshaftCombatHelper.ApproachOption.STRIKE) {
            Object index = this.entry.getIndex();
            int id = mineshaftMobFact.getId();
            if (index != null && ((Integer) index) == id) {
                boolean matched = this.shouldLittlefootFight();
                Iterable mobs2 = shaftFacts.getMobs();
                Collection list = new ArrayList();
                for (Object item : mobs2) {
                    MineshaftMobFact mineshaftMobFact4 = (MineshaftMobFact) item;
                    if (MineshaftMobThreatEvaluator.INSTANCE.isDefendableMobType(mineshaftMobFact4.getKind()) && mineshaftMobFact4.isEnabled() && mineshaftMobFact4.isTracked() && !this.trackedSet.contains(mineshaftMobFact4.getId()) && mineshaftMobFact4.getReach() <= 3.0 && mineshaftMobFact4.isClearLine() && (MineshaftMobThreatEvaluator.INSTANCE.hasRecentHitOrRecordedAggro(mineshaftMobFact4, this.getMineshaftContext(), shaftFacts.getTick()) || matched && MineshaftMobThreatEvaluator.INSTANCE.isImmediateThreat(mineshaftMobFact4, shaftFacts.getTick())) && MineshaftEntityPredicates.canHandleEntity(MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(mineshaftMobFact4.getId()), eyePosition)) {
                        list.add(item);
                    }
                }
                mobs2 = (List) list;
                Iterator it2 = mobs2.iterator();
                if (!it2.hasNext()) {
                    index = null;
                } else {
                    Object item3 = it2.next();
                    if (!it2.hasNext()) {
                        index = item3;
                    } else {
                        MineshaftMobFact mineshaftMobFact5 = (MineshaftMobFact) item3;
                        double reach = mineshaftMobFact5.getReach();
                        do {
                            Object item4 = it2.next();
                            MineshaftMobFact mineshaftMobFact6 = (MineshaftMobFact) item4;
                            double reach2 = mineshaftMobFact6.getReach();
                            if (Double.compare(reach, reach2) > 0) {
                                item3 = item4;
                                reach = reach2;
                            }
                        } while (it2.hasNext());
                        index = item3;
                    }
                }
                Object mineshaftMobFact7 = (index);
                if ((MineshaftMobFact)(index) == null) {
                    return null;
                }
                MineshaftMobFact mineshaftMobFact8 = ((MineshaftMobFact) mineshaftMobFact7);
                this.secondaryCount = mineshaftMobFact8.getId();
                this.enabled = true;
                String str = MineshaftMobThreatEvaluator.INSTANCE.hasRecentHitOrRecordedAggro(mineshaftMobFact8, this.getMineshaftContext(), shaftFacts.getTick()) ? "hurt me" : "is in reach before the anger line";
                NebulaChatLogger.logText("Mineshaft", "Littlefoot: " + mineshaftMobFact8.getText() + " " + str + ", striking it before going on");
                return mineshaftMobFact8;
            }
        }
        Iterable mobs3 = shaftFacts.getMobs();
        Iterator it3 = mobs3.iterator();
        Object item5;
        item5 = null;
        while (it3.hasNext()) {
            Object item6 = it3.next();
            MineshaftMobFact mineshaftMobFact9 = (MineshaftMobFact) item6;
            if (MineshaftMobThreatEvaluator.INSTANCE.isImmediateThreat(mineshaftMobFact9, shaftFacts.getTick()) && mineshaftMobFact9.getReach() <= 3.0 && !this.trackedSet.contains(mineshaftMobFact9.getId()) && MineshaftEntityPredicates.canHandleEntity(MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(mineshaftMobFact9.getId()), eyePosition)) {
                item5 = item6;
                break;
            }
        }
        item5 = (MineshaftMobFact) item5;
        if ((MineshaftMobFact) item5 == null) {
            return null;
        } else {
            MineshaftMobFact mineshaftMobFact10 = (MineshaftMobFact) item5;
            this.secondaryCount = mineshaftMobFact10.getId();
            NebulaChatLogger.logText("Mineshaft", "Littlefoot: " + mineshaftMobFact10.getText() + " in reach, fighting it first");
            return mineshaftMobFact10;
        }
    }

    private MineshaftStepOutcome resolveFighting(MineshaftMobFact mineshaftMobFact, MineshaftCombatContext mineshaftCombatContext, ShaftFacts shaftFacts) {
        this.lookingLabel = "fighting " + mineshaftMobFact.getText();
        if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.RunningSpec.INSTANCE)) {
            return MineshaftStepOutcome.RUNNING;
        } else {
            if (!Objects.equals(mineshaftCombatContext, MineshaftCombatContext.KilledSpec.INSTANCE)) {
                if (Objects.equals(mineshaftCombatContext, MineshaftCombatContext.WrongToolSpec.INSTANCE)) {
                    return this.resolveRunningAlt("the held pickaxe can't damage Glacial mobs", shaftFacts);
                }
                if (mineshaftCombatContext instanceof MineshaftCombatContext.NoDrill) {
                    this.resolveRunningAlt(((MineshaftCombatContext.NoDrill) mineshaftCombatContext).getWhy(), shaftFacts);
                    return this.failWithReason(((MineshaftCombatContext.NoDrill) mineshaftCombatContext).getWhy());
                }
                this.trackedSet.add(mineshaftMobFact.getId());
            }
            this.secondaryCount = null;
            this.enabled = false;
            return MineshaftStepOutcome.RUNNING;
        }
    }

    private boolean shouldPendingQueue(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts) {
        this.pendingQueue.addLast(mineshaftMobFact.getSpot());
        if (this.pendingQueue.size() > 11) {
            this.pendingQueue.removeFirst();
        }
        if (this.entry.getApproachOption() == MineshaftCombatHelper.ApproachOption.STRIKE) {
            Integer index = this.entry.getIndex();
            int id = mineshaftMobFact.getId();
            if (index != null && index == id) {
                return false;
            }
        }
        if (this.pendingQueue.size() > 10) {
            ShaftPoint shaftPoint = (ShaftPoint) this.pendingQueue.first();
            return shaftPoint.distanceTo(mineshaftMobFact.getSpot()) >= 3.0 && mineshaftMobFact.getSpot().distanceTo(shaftFacts.getPlayer()) > shaftPoint.distanceTo(shaftFacts.getPlayer());
        } else {
            return false;
        }
    }

    private MineshaftStepOutcome resolveFallbackCount(ShaftFacts shaftFacts) {
        this.fallbackCount++;
        if (this.fallbackCount > 200) {
            return this.resolveRunningAlt("it kept running away for 10 s", shaftFacts);
        } else {
            if (!this.altEnabled) {
                NebulaChatLogger.logText("Mineshaft", "Littlefoot: it runs away, waiting for it to stop");
            }
            this.altEnabled = true;
            this.entry.handleLetGo();
            this.lookingLabel = "waiting while it runs";
            return MineshaftStepOutcome.RUNNING;
        }
    }

    private MineshaftStepOutcome resolveSecondaryTimestamp(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts) {
        long val;
        if (this.secondaryTimestamp != null) {
            val = this.secondaryTimestamp;
        } else {
            long tick = shaftFacts.getTick();
            this.secondaryTimestamp = tick;
            val = tick;
        }
        long val2 = val;
        this.entry.handleLetGo();
        this.lookingLabel = "lost sight of it";
        return shaftFacts.getTick() - val2 >= 100L ? this.resolveRunningAlt("it left tracking at " + mineshaftMobFact.getSpot(), shaftFacts) : MineshaftStepOutcome.RUNNING;
    }

    private MineshaftStepOutcome resolveRunning(MineshaftMobFact mineshaftMobFact, ShaftFacts shaftFacts) {
        LittlefootTrackingState littlefootTrackingState;
        String str;
        label21: {
            littlefootTrackingState = this.getMineshaftContext().getFossilSearchState();
            int count2 = littlefootTrackingState.getCount();
            littlefootTrackingState.setCount(count2 + 1);
            count2 = this.deferredCount++;
            if (this.timestamp != null) {
                long val = this.timestamp.longValue();
                str = NebulaRuntime.computeDistance((double) (shaftFacts.getTick() - val) / 20.0, 1) + " s after the first strike";
                if (str != null) {
                    break label21;
                }
            }
            str = "without a strike of its own";
        }
        String text2 = str;
        String text = mineshaftMobFact.getText();
        int count3 = littlefootTrackingState.getCount();
        int cold = shaftFacts.getCold();
        int idx = count3;
        String text3 = text;
        NebulaChatLogger.logText("Mineshaft", "Littlefoot: killed " + text3 + " " + text2 + ", kill " + idx + " this shaft, Cold " + cold);
        this.altTimestamp = shaftFacts.getTick();
        this.secondaryEntry = mineshaftMobFact.getSpot();
        if (this.littlefootFightTracker != null) {
            this.littlefootFightTracker.setText("killed " + text2);
        }
        this.littlefootFightTracker = null;
        this.count = null;
        this.timestamp = null;
        this.entry.handleLetGo();
        this.lookingLabel = "killed";
        return MineshaftStepOutcome.RUNNING;
    }

    private MineshaftStepOutcome resolveAltTimestamp(ShaftFacts shaftFacts) {
        boolean flag = false;
        if (this.altTimestamp == null) {
            return null;
        } else {
            long altTimestamp2 = this.altTimestamp;
            long tick = shaftFacts.getTick();
            Object val;
            if (this.fallbackTimestamp != null) {
                Long fallbackTimestamp2 = this.fallbackTimestamp;
                long val2 = fallbackTimestamp2.longValue();
                val = val2 >= altTimestamp2 - 10L ? fallbackTimestamp2 : null;
            } else {
                val = null;
            }
            Long val3 = ((Long) val);
            if (val3 == null) {
                return tick - altTimestamp2 < 10L ? MineshaftStepOutcome.RUNNING : this.resolveLittlefootFight("killed, no cocoon", shaftFacts);
            } else {
                ShaftPoint secondaryEntry2 = this.secondaryEntry;
                if (this.secondaryEntry == null) {
                    secondaryEntry2 = shaftFacts.getPlayer();
                }
                ShaftPoint shaftPoint = secondaryEntry2;
                Iterable mobs = shaftFacts.getMobs();
                Iterator it = mobs.iterator();
                val = null;
                while (it.hasNext()) {
                    Object obj = it.next();
                    MineshaftMobFact mineshaftMobFact = (MineshaftMobFact) obj;
                    if (mineshaftMobFact.getKind() == MineshaftMobType.LITTLEFOOT && mineshaftMobFact.isConfirmed() && mineshaftMobFact.isEnabled() && mineshaftMobFact.getSpot().distanceTo(shaftPoint) <= 12.0) {
                        val = obj;
                        break;
                    }
                }
                Object mineshaftMobFact2;
                label102: {
                    mineshaftMobFact2 = (val);
                    if (mineshaftMobFact2 != null) {
                        LivingEntity livingEntity = MineshaftCorpseDetector.INSTANCE.resolveEntityForCount(((MineshaftMobFact) mineshaftMobFact2).getId());
                        if (livingEntity != null) {
                            LivingEntity livingEntity2 = livingEntity;
                            flag = livingEntity2.onGround() && !livingEntity2.isInterpolating();
                            break label102;
                        }
                    }
                    flag = false;
                }
                boolean matched = flag;
                if (mineshaftMobFact2 == null || !matched && tick - val3 <= 200L) {
                    if (tick - val3 > 200L) {
                        return this.resolveLittlefootFight("the cocoon didn't hatch in 10 s", shaftFacts);
                    } else {
                        this.entry.handleLetGo();
                        this.lookingLabel = "waiting for the cocoon";
                        return MineshaftStepOutcome.RUNNING;
                    }
                } else {
                    double value = NebulaRuntime.computeDistance(((MineshaftMobFact) mineshaftMobFact2).getSpot().distanceTo(shaftPoint), 1);
                    String text = ((MineshaftMobFact) mineshaftMobFact2).getText();
                    NebulaChatLogger.logText("Mineshaft", "Littlefoot: " + text + " hatched, " + value + " blocks from the kill spot");
                    this.altTimestamp = null;
                    this.fallbackTimestamp = null;
                    this.count = ((MineshaftMobFact) mineshaftMobFact2).getId();
                    this.secondaryEnabled = false;
                    this.getMineshaftContext().setFossilCombatEngaged(false);
                    this.altCount = 0;
                    this.fallbackCount = 0;
                    this.pendingQueue.clear();
                    return null;
                }
            }
        }
    }

    private MineshaftStepOutcome resolveLittlefootSeen() {
        return !this.secondaryEnabled ? this.skipWithReason("no Littlefoot seen") : this.resolveRunningAlt("it's gone", MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt());
    }

    private MineshaftStepOutcome resolveLittlefootFight(String str, ShaftFacts shaftFacts) {
        if (this.littlefootFightTracker != null) {
            LittlefootFightTracker littlefootFightTracker2 = this.littlefootFightTracker;
            if (littlefootFightTracker2.getText() == null) {
                littlefootFightTracker2.setText(str);
            }
        }
        LittlefootTrackingState fossilSearchState = this.getMineshaftContext().getFossilSearchState();
        fossilSearchState.setText(str);
        fossilSearchState.setExtraCount(shaftFacts.getCold());
        int count2 = fossilSearchState.getCount();
        int altCount2 = fossilSearchState.getAltCount();
        int secondaryCount2 = fossilSearchState.getSecondaryCount();
        int idx = count2;
        this.setStatusReason(str + ", " + idx + " killed, " + secondaryCount2 + " cocoons, " + altCount2 + " shards");
        return MineshaftStepOutcome.DONE;
    }

    private MineshaftStepOutcome resolveRunningAlt(String str, ShaftFacts shaftFacts) {
        this.getMineshaftContext().getFossilSearchState().setSecondaryEnabled(true);
        if (this.resolveCount(shaftFacts) != null) {
            this.getMineshaftContext().setLittlefootEscapeTriggered(true);
        }
        return this.resolveLittlefootFight("given up, " + str, shaftFacts);
    }

    private MineshaftMobFact resolveCount(ShaftFacts shaftFacts) {
        Integer count2 = this.count;
        if (count2 != null) {
            int idx = count2.intValue();
            Iterable mobs = shaftFacts.getMobs();
            Object obj;
            label64: {
                for (Object item : mobs) {
                    MineshaftMobFact mineshaftMobFact = (MineshaftMobFact) item;
                    if (mineshaftMobFact.getId() == idx) {
                        obj = item;
                        break label64;
                    }
                }
                obj = null;
            }
            MineshaftMobFact mineshaftMobFact2 = (MineshaftMobFact) obj;
            if (mineshaftMobFact2 != null) {
                return mineshaftMobFact2.isEnabled() && (mineshaftMobFact2.isAngered() || (this.littlefootFightTracker != null ? this.littlefootFightTracker.getTimestamp() : null) != null) && mineshaftMobFact2.isTracked() && mineshaftMobFact2.getReach() <= 12.0 ? mineshaftMobFact2 : null;
            }
        }
        return null;
    }

    public static final Integer resolveSecondaryCount(MineshaftLittlefootStep mineshaftLittlefootStep) {
        Integer secondaryCount2 = mineshaftLittlefootStep.secondaryCount;
        if (mineshaftLittlefootStep.secondaryCount == null) {
            secondaryCount2 = mineshaftLittlefootStep.count;
        }
        return secondaryCount2;
    }

    public static final boolean canHandleMineshaftLittlefoot(MineshaftLittlefootStep mineshaftLittlefootStep) {
        return mineshaftLittlefootStep.shouldLittlefootFight();
    }


}
