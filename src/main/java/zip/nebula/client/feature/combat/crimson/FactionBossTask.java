package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import java.util.Locale;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Regex;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
public final class FactionBossTask implements CrimsonQuestTask {


    public final CrimsonMinibossType crimsonBoss;

    public final CombatStrategy combatNavigator;

    public final int counter;

    public final BlockPos targetPos;

    public final String label;

    public final boolean active;

    public boolean currentActive;

    public final String activeLabel;

    public FactionBossTask.BossPhase fighting;

    public final StateLogger factionBoss;

    public LivingEntity livingEntity;

    public final FactionBossHazardEvader activeFactionBoss;

    public boolean primaryActive;

    public boolean secondaryActive;

    public boolean cachedActive;

    public boolean nextActive;

    public boolean pendingActive;

    public final CooldownTimer cooldownTimer;

    public final CooldownTimer activeCooldownTimer;

    public final CooldownTimer currentCooldownTimer;

    public final CooldownTimer primaryCooldownTimer;


    public static final Regex REPUTATION_REGEX = new Regex("You gained \\d+ Reputation for killing the miniboss!");

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(4, DurationUnit.SECONDS);

    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);

    public static final long SESSION_DURATION = DurationKt.toDuration(3, DurationUnit.MINUTES);

    public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(2, DurationUnit.SECONDS);

    public FactionBossTask(CrimsonMinibossType crimsonBoss2, CombatStrategy combatNavigator2, int counter2) {
        this.crimsonBoss = crimsonBoss2;
        this.combatNavigator = combatNavigator2;
        this.counter = counter2;
        this.targetPos = this.crimsonBoss.getBlockPos();
        this.label = this.crimsonBoss.getLabel();
        this.active = true;
        this.activeLabel = this.crimsonBoss.getLabel().toUpperCase(Locale.ROOT) + " DOWN!";
        this.fighting = FactionBossTask.BossPhase.LOOK;
        this.factionBoss = new StateLogger("Faction Boss");
        this.activeFactionBoss = this.crimsonBoss == CrimsonMinibossType.MAGE_OUTLAW ? new FactionBossHazardEvader("Faction Boss") : null;
        this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
        this.activeCooldownTimer = new CooldownTimer(ACTIVE_TIMEOUT_DURATION);
        this.currentCooldownTimer = new CooldownTimer(SESSION_DURATION);
        this.primaryCooldownTimer = new CooldownTimer(CURRENT_TIMEOUT_DURATION);
    }

    public final CrimsonMinibossType getCrimsonBoss() {
        return this.crimsonBoss;
    }

    @Override
    public String getStatusText() {
        return this.fighting == FactionBossTask.BossPhase.FIGHT ? "Fighting " + this.crimsonBoss.getLabel() : "Looking for " + this.crimsonBoss.getLabel();
    }

    @Override
    public BlockPos getTargetPos() {
        return this.targetPos;
    }

    @Override
    public String getSubStatus() {
        return this.label;
    }

    @Override
    public boolean isCombatActive() {
        return this.fighting == FactionBossTask.BossPhase.LOOK;
    }

    @Override
    public boolean requiresWeaponSwap() {
        return this.active;
    }

    public final boolean isCurrentActive() {
        return this.currentActive;
    }

    private void handleFactionBoss(FactionBossTask.BossPhase fighting2) {
        if (this.fighting != fighting2) {
            NebulaChatLogger.logText("Faction Boss", this.crimsonBoss.getLabel() + ": " + this.fighting + " -> " + fighting2);
        }
        this.fighting = fighting2;
    }

    public final boolean isPendingActive() {
        return this.pendingActive;
    }

    @Override
    public void startQuest() {
        String label2 = this.crimsonBoss.getLabel();
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        int idx = this.counter + 1;
        String str = noPlayer;
        String text = label2;
        NebulaChatLogger.logText("Faction Boss", "Looking for " + text + " from " + str + ", weapon in hotbar slot " + idx);
        HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, this.counter, "faction-boss", null, 4, null);
        this.cooldownTimer.reset();
    }

    @Override
    public TaskStepResult tickQuest() {
        if (this.pendingActive) {
            return new TaskStepResult.Failed("Killed fighting " + this.crimsonBoss.getLabel());
        } else if (this.primaryActive) {
            return this.resolveStepResultDirect();
        } else {
            return this.fighting == FactionBossTask.BossPhase.LOOK ? this.resolveStepResult() : this.resolveStepResultSafe();
        }
    }

    private TaskStepResult resolveStepResult() {
        if (CooldownTimer.hasElapsedWithDefaults(this.cooldownTimer, false, 1, null)) {
            return this.resolveStepResultNow();
        } else if (!CooldownTimer.hasElapsedWithDefaults(this.activeCooldownTimer, false, 1, null)) {
            return TaskStepResult.Running.INSTANCE;
        } else {
            this.activeCooldownTimer.reset();
            LivingEntity livingEntity2 = this.resolveLivingEntity();
            if (livingEntity2 == null) {
                return TaskStepResult.Running.INSTANCE;
            } else {
                LivingEntity livingEntity3 = livingEntity2;
                String label2 = this.crimsonBoss.getLabel();
                Vec3 vec = livingEntity3.position();
                String str = KotlinStdlib.durationToString(this.cooldownTimer.getElapsedDuration());
                String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
                String text = NebulaRuntime.parseTextSecondary(MinecraftAccessor.getPlayer().getMainHandItem().getHoverName().getString());
                String text2 = noPlayer;
                String text3 = str;
                Vec3 vec2 = vec;
                String text4 = label2;
                NebulaChatLogger.logText("Faction Boss", "Fighting " + text4 + " at " + vec2 + ", found " + text3 + " into the look, from " + text2 + ", holding " + text);
                this.livingEntity = livingEntity3;
                this.handleFactionBoss(FactionBossTask.BossPhase.FIGHT);
                this.currentCooldownTimer.reset();
                if (this.crimsonBoss.isEnabled()) {
                    CrimsonReputationMacroFeature.INSTANCE.pause(MacroInterruptType.ARENA);
                }
                this.cachedActive = true;
                return TaskStepResult.Running.INSTANCE;
            }
        }
    }

    private TaskStepResult resolveStepResultNow() {
        String label2 = this.crimsonBoss.getLabel();
        boolean primaryActive2 = this.primaryActive;
        boolean nextActive2 = this.nextActive;
        boolean cachedActive2 = this.cachedActive;
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        boolean flag = cachedActive2;
        boolean matched = nextActive2;
        boolean matched2 = primaryActive2;
        NebulaChatLogger.logText("Faction Boss", label2 + " is away: down " + matched2 + ", credited " + matched + ", fought " + flag + ", at " + noPlayer);
        this.currentActive = true;
        this.cleanup();
        return TaskStepResult.Done.INSTANCE;
    }

    private LivingEntity resolveLivingEntity() {
        Object obj = null;
        boolean flag = false;
        Object item = null;
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            Vec3 vec = player2.position();
            double value = 48.0;
            Object bounds = new AABB(vec.x - value - (double) 1, vec.y - value - (double) 1, vec.z - value - (double) 1, vec.x + value + (double) 1, vec.y + value + (double) 1, vec.z + value + (double) 1);
            Object sequence = MobHeadTextureUtil.resolveSequenceForBounds(((AABB) bounds));
            Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(((Sequence) sequence), FactionBossTask.ArmorStandFilter.INSTANCE), new FactionBossTask.LivingEntityFilter(vec, value));
            Iterator it = sequence2.iterator();
            player = null;
            while (it.hasNext()) {
                label93: {
                    obj = it.next();
                    ArmorStand armorStand = (ArmorStand) obj;
                    Component customName = armorStand.getCustomName();
                    if (customName != null) {
                        String text = customName.getString();
                        if (text != null) {
                            String str = NebulaRuntime.parseTextSecondary(text);
                            if (str != null) {
                                String text2 = str;
                                flag = text2.contains(this.crimsonBoss.getLabel()) && KotlinStdlib.containsChar(text2, '/', false, 2);
                                break label93;
                            }
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    player = obj;
                    break;
                }
            }
            Object armorStand2 = (player);
            if ((ArmorStand)(player) == null) {
                Object item2 = null;
                this.factionBoss.log("No name tag of " + this.crimsonBoss.getLabel() + " within 48.0 blocks");
                return (LivingEntity) item2;
            } else {
                ArmorStand armorStand3 = ((ArmorStand) armorStand2);
                AABB bounds2 = new AABB(armorStand3.getX() - 1.5, armorStand3.getY() - 8.0, armorStand3.getZ() - 1.5, armorStand3.getX() + 1.5, armorStand3.getY() + 1.0, armorStand3.getZ() + 1.5);
                Sequence sequence3 = MobHeadTextureUtil.resolveSequenceForBounds(bounds2);
                Sequence sequence4 = SequencesKt.filter(SequencesKt.filter(sequence3, FactionBossTask.CurrentLivingEntityFilter.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> FactionBossTask.canFactionBossTask(this, player2, (LivingEntity) livingEntity)));
                Iterator it2 = sequence4.iterator();
                if (!it2.hasNext()) {
                    player = null;
                } else {
                    bounds = it2.next();
                    if (!it2.hasNext()) {
                        player = ((bounds));
                    } else {
                        Object livingEntity2 = (bounds);
                        double value2 = Math.hypot(((LivingEntity) livingEntity2).getX() - armorStand3.getX(), ((LivingEntity) livingEntity2).getZ() - armorStand3.getZ());
                        do {
                            sequence = it2.next();
                            LivingEntity livingEntity3 = (LivingEntity) sequence;
                            double value3 = Math.hypot(livingEntity3.getX() - armorStand3.getX(), livingEntity3.getZ() - armorStand3.getZ());
                            if (Double.compare(value2, value3) > 0) {
                                bounds = ((sequence));
                                value2 = value3;
                            }
                        } while (it2.hasNext());
                        player = ((bounds));
                    }
                }
                LivingEntity livingEntity4 = ((LocalPlayer) player);
                if (livingEntity4 == null) {
                    String text3;
                    label66: {
                        item = this.factionBoss;
                        Component customName2 = armorStand3.getCustomName();
                        if (customName2 != null) {
                            text3 = customName2.getString();
                            if (text3 != null) {
                                text3 = NebulaRuntime.parseTextSecondary(text3);
                                break label66;
                            }
                        }
                        text3 = null;
                    }
                    String simpleName = this.crimsonBoss.getClassValue().getSimpleName();
                    Sequence sequence5 = MobHeadTextureUtil.resolveSequenceForBounds(bounds2);
                    Sequence sequence6 = SequencesKt.map(SequencesKt.filter(sequence5, FactionBossTask.ActiveLivingEntityFilter.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> FactionBossTask.formatText((LivingEntity) livingEntity)));
                    String text4 = simpleName;
                    String text5 = text3;
                    ((StateLogger)(item)).log("The name tag '" + text5 + "' has no " + text4 + " under it, only " + sequence6);
                }
                return livingEntity4;
            }
        }
    }

    private TaskStepResult resolveStepResultSafe() {
        if (CooldownTimer.hasElapsedWithDefaults(this.currentCooldownTimer, false, 1, null)) {
            return new TaskStepResult.Failed("The fight with " + this.crimsonBoss.getLabel() + " took too long");
        } else {
            if (this.livingEntity != null) {
                LivingEntity livingEntity2 = this.livingEntity;
                LivingEntity livingEntity3 = livingEntity2.isAlive() ? livingEntity2 : null;
                if (livingEntity3 != null) {
                    LivingEntity livingEntity4 = livingEntity3;
                    boolean flag = this.crimsonBoss.canHandleEntity(livingEntity4);
                    if (!flag && (!(this.activeFactionBoss != null) || (!this.activeFactionBoss.shouldHazardEvader()))) {
                        this.factionBoss.log("Free to attack");
                        if (this.activeFactionBoss != null) {
                            this.activeFactionBoss.updateHazardEvaderNow();
                        }
                        if (!FireVeilController.INSTANCE.isRunning() && CooldownTimer.hasElapsedWithDefaults(this.activeCooldownTimer, false, 1, null)) {
                            this.activeCooldownTimer.reset();
                            this.handleLivingEntity(livingEntity4);
                        }
                        return TaskStepResult.Running.INSTANCE;
                    }
                    this.factionBoss.log("Holding off: shielded " + flag + ", dodging " + (this.activeFactionBoss != null ? this.activeFactionBoss.shouldHazardEvader() : null));
                    FireVeilController.INSTANCE.stopIfRunning();
                    if (this.activeFactionBoss != null) {
                        this.activeFactionBoss.setLivingEntity(livingEntity4);
                    }
                    return TaskStepResult.Running.INSTANCE;
                }
            }
            return this.resolveFactionBoss();
        }
    }

    private void handleLivingEntity(LivingEntity livingEntity2) {
        String label2 = this.crimsonBoss.getLabel();
        Vec3 vec = livingEntity2.position();
        int health = (int) livingEntity2.getHealth();
        int maxHealth = (int) livingEntity2.getMaxHealth();
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        String str = KotlinStdlib.durationToString(this.currentCooldownTimer.getElapsedDuration());
        String text = noPlayer;
        int idx = maxHealth;
        int index = health;
        Vec3 vec2 = vec;
        String text2 = label2;
        NebulaChatLogger.logText("Faction Boss", "Attacking " + text2 + " at " + vec2 + ", health " + index + "/" + idx + ", from " + text + ", " + str + " into the fight");
        FireVeilController.INSTANCE.executeFireVeilCycle(CombatTargetExtensions.asCombatTarget(livingEntity2), new FireVeilController.CombatSettings(this.combatNavigator, ((Runnable) () -> FactionBossTask.handleFactionBossTask(this, livingEntity2))));
    }

    private TaskStepResult resolveFactionBoss() {
        String str;
        String text;
        String text2;
        label13: {
            str = "Faction Boss";
            text = this.crimsonBoss.getLabel();
            if (this.livingEntity != null) {
                LivingEntity livingEntity2 = this.livingEntity;
                String text3 = text;
                String text4 = "Faction Boss";
                boolean isAlive = livingEntity2.isAlive();
                Vec3 vec = livingEntity2.position();
                boolean isRemoved = livingEntity2.isRemoved();
                boolean flag = isAlive;
                String text5 = "alive " + flag + ", removed " + isRemoved + ", at " + vec;
                str = text4;
                text = text3;
                text2 = text5;
                if (text5 != null) {
                    break label13;
                }
            }
            text2 = "no target";
        }
        String text6 = KotlinStdlib.durationToString(this.currentCooldownTimer.getElapsedDuration());
        String text7 = text2;
        String text8 = text;
        NebulaChatLogger.logText(str, "Lost " + text8 + ": " + text7 + ", " + text6 + " into the fight");
        this.livingEntity = null;
        this.handleFactionBoss(FactionBossTask.BossPhase.LOOK);
        this.cooldownTimer.reset();
        return TaskStepResult.Running.INSTANCE;
    }

    private TaskStepResult resolveStepResultDirect() {
        this.factionBoss.log(this.crimsonBoss.getLabel() + " is down: credited " + this.nextActive + ", fought " + this.cachedActive);
        FireVeilController.INSTANCE.stopIfRunning();
        if (!this.nextActive && !this.cachedActive) {
            if (!this.secondaryActive) {
                this.secondaryActive = true;
                this.primaryCooldownTimer.reset();
            }
            return CooldownTimer.hasElapsedWithDefaults(this.primaryCooldownTimer, false, 1, null) ? this.resolveStepResultNow() : TaskStepResult.Running.INSTANCE;
        } else {
            this.cleanup();
            return TaskStepResult.Done.INSTANCE;
        }
    }

    @Override
    public void onChatReceived(String str, Component component) {
        if (Objects.equals(str, this.activeLabel)) {
            boolean cachedActive2 = this.cachedActive;
            FactionBossTask.BossPhase fighting2 = this.fighting;
            NebulaChatLogger.logText("Faction Boss", "Heard '" + str + "' in " + fighting2 + ", fought " + cachedActive2);
            this.primaryActive = true;
        } else if (REPUTATION_REGEX.matches(str) || str.startsWith("You completed your Miniboss quest!")) {
            NebulaChatLogger.logText("Faction Boss", "Credited by '" + str + "' in " + this.fighting);
            this.nextActive = true;
        } else if (str.startsWith("\u2620 You were killed by") || str.startsWith("\u2620 You died")) {
            FactionBossTask.BossPhase fighting3 = this.fighting;
            String text = KotlinStdlib.durationToString(this.currentCooldownTimer.getElapsedDuration());
            String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
            String text2 = text;
            FactionBossTask.BossPhase bossPhase = fighting3;
            NebulaChatLogger.logText("Faction Boss", "Died in " + bossPhase + ", " + text2 + " into the fight, at " + noPlayer);
            this.pendingActive = true;
        }
    }

    @Override
    public void onBlockChanged(BlockUpdateEvent.Changed changed) {
        if (this.activeFactionBoss != null) {
            this.activeFactionBoss.handleBlockPos(changed.getPos(), changed.getOldState(), changed.getNewState());
        }
    }

    @Override
    public void cleanup() {
        FireVeilController.INSTANCE.stopIfRunning();
        if (this.activeFactionBoss != null) {
            this.activeFactionBoss.resetHazardEvader();
        }
        HotbarSlotStack.INSTANCE.applyText("faction-boss");
        CrimsonReputationMacroFeature.INSTANCE.unpause(MacroInterruptType.ARENA);
    }

    public static final boolean canFactionBossTask(FactionBossTask factionBossTask, LocalPlayer player, LivingEntity livingEntity2) {
        return factionBossTask.crimsonBoss.getClassValue().isInstance(livingEntity2) && !Objects.equals(livingEntity2, player) && (!(livingEntity2 instanceof Player) || (!MobHeadTextureUtil.matchesPlayerPrimary(livingEntity2 instanceof Player ? (Player) livingEntity2 : null)));
    }

    public static final String formatText(LivingEntity livingEntity2) {
        return livingEntity2.getType().getDescription().getString();
    }

    public static final void handleFactionBossTask(FactionBossTask factionBossTask, LivingEntity livingEntity2) {
        String label2 = factionBossTask.crimsonBoss.getLabel();
        Vec3 vec = livingEntity2.position();
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        Vec3 vec2 = vec;
        String str = label2;
        NebulaChatLogger.logText("Faction Boss", "No path to " + str + " at " + vec2 + " from " + noPlayer);
        FireVeilController.INSTANCE.stopIfRunning();
    }

    public static final class ArmorStandFilter implements Function1 {

        public static final FactionBossTask.ArmorStandFilter INSTANCE = new FactionBossTask.ArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }

    public static final class LivingEntityFilter implements Function1 {

        public final Vec3 targetPosition;

        public final double threshold;

        public LivingEntityFilter(Vec3 targetPosition2, double threshold2) {
            this.targetPosition = targetPosition2;
            this.threshold = threshold2;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }

    public static final class ActiveLivingEntityFilter implements Function1 {

        public static final FactionBossTask.ActiveLivingEntityFilter INSTANCE = new FactionBossTask.ActiveLivingEntityFilter();

        public final Boolean canEntityFilter(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canEntityFilter(obj);
        }
    }

    public static final class CurrentLivingEntityFilter implements Function1 {

        public static final FactionBossTask.CurrentLivingEntityFilter INSTANCE = new FactionBossTask.CurrentLivingEntityFilter();

        public final Boolean canEntityFilter(Object obj) {
            return obj instanceof LivingEntity;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canEntityFilter(obj);
        }
    }


    public static enum BossPhase {

        LOOK, FIGHT;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }
}
