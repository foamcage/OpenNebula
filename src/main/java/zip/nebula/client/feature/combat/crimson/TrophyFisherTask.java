package zip.nebula.client.feature.combat.crimson;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.fishing.mechanics.FishingCastSimulator;
import zip.nebula.client.feature.fishing.tasks.FishingEntityHelper;
import zip.nebula.client.feature.fishing.mechanics.TrophyFishType;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerLocationFormatter;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.human.IdleLookHandle;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.text.StateLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.CombatWeaponHelper;
import zip.nebula.client.feature.combat.core.TrophyFishingSpot;
public final class TrophyFisherTask extends SubTaskBase {

    public static final TrophyFisherTask INSTANCE = new TrophyFisherTask();

    public static final Vec3 TARGET_POSITION = new Vec3(0.1, 0.6, 0.1);

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(30, DurationUnit.SECONDS);

    public static final long ACTIVE_TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);

    public static final long CURRENT_TIMEOUT_DURATION = DurationKt.toDuration(750, DurationUnit.MILLISECONDS);

    public static final long PRIMARY_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    public static final long SECONDARY_TIMEOUT_DURATION = DurationKt.toDuration(5, DurationUnit.SECONDS);

    public static final long CACHED_TIMEOUT_DURATION = DurationKt.toDuration(60, DurationUnit.SECONDS);

    public static long elapsedDuration = KotlinStdlib.durationZero();

    public static boolean active;

    public static Vec3 targetPosition;

    public static Instant lastTriggeredAt = Instant.Companion.getDISTANT_PAST();

    public static final CooldownTimer cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);

    public static Vec3 activeTargetPosition;

    public static final HashSet visitedSet = new HashSet();

    public static int counter;

    public static boolean currentActive;

    public static boolean primaryActive;

    public static TrophyFisherTask.CatchCallbackHolder catchCallbackHolder;

    public static BlockPos targetPos;

    public static BlockPos activeTargetPos;

    public static RotationHandle rotationHandle;

    public static IdleLookHandle component;

    public static int activeCounter;

    public static int currentCounter;

    public static Instant activeLastTriggeredAt = Instant.Companion.getDISTANT_PAST();

    public static int primaryCounter;

    public static int secondaryCounter;

    public static final StateLogger trophyFisher = new StateLogger("Trophy Fisher");

    public static final CooldownTimer activeCooldownTimer = new CooldownTimer(CURRENT_TIMEOUT_DURATION);

    public static final CooldownTimer currentCooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(300, DurationUnit.MILLISECONDS), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), DurationKt.toDuration(300, DurationUnit.MILLISECONDS), null);

    public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS), DurationKt.toDuration(0, DurationUnit.SECONDS), DurationKt.toDuration(11, DurationUnit.SECONDS), null);

    public static TrophyFisherTask.FisherPhase fisherPhase = TrophyFisherTask.FisherPhase.AIM;

    private void handleTrophyFisher(String str) {
        NebulaChatLogger.logText("Trophy Fisher", str + ", aim failure " + (activeCounter + 1) + " of 5");
        activeCounter++;
        if (activeCounter >= 5) {
            this.handleText(str);
        } else {
            targetPos = activeTargetPos;
            this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.AIM);
        }
    }

    @Subscribe
    public final void onReceive(PacketEvent.Receive receive) {
        if (this.isRunning() && active) {
            Packet packet = receive.getPacket();
            if (packet instanceof ClientboundLevelParticlesPacket) {
                ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = (packet instanceof ClientboundLevelParticlesPacket ? (ClientboundLevelParticlesPacket) packet : null);
                if (Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.CLOUD) && clientboundLevelParticlesPacket.getCount() == 15 && clientboundLevelParticlesPacket.getMaxSpeed() == 0.05F) {
                    Vec3 vec = new Vec3((double) clientboundLevelParticlesPacket.getXDist(), (double) clientboundLevelParticlesPacket.getYDist(), (double) clientboundLevelParticlesPacket.getZDist());
                    if (!(vec.distanceTo(TARGET_POSITION) > 0.01)) {
                        NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> TrophyFisherTask.handleClientboundLevelParticlesPacket(clientboundLevelParticlesPacket)));
                    }
                }
            }
        }
    }

    private void handlePosition(Vec3 vec) {
        activeTargetPosition = vec;
        targetPosition = null;
        this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.WAIT);
    }

    @Override
    public void stopTask() {
        if (this.isRunning()) {
            this.setRunning(false);
            catchCallbackHolder = null;
            if (fisherPhase == TrophyFisherTask.FisherPhase.GO) {
                EtherwarpExecutorTask.INSTANCE.stopIfRunning();
            }
            this.updateTrophyFisherInternal();
            HotbarSlotStack.INSTANCE.applyText("trophy-fisher");
            super.stopTask();
        }
    }

    private void handleTrophyFisherAlt(TrophyFisherTask.FisherPhase fisherPhase2) {
        if (fisherPhase != fisherPhase2) {
            NebulaChatLogger.logText("Trophy Fisher", fisherPhase + " -> " + fisherPhase2);
        }
        fisherPhase = fisherPhase2;
        currentCooldownTimer.reset();
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.handleTrophyFishType((TrophyFishType) obj, (TrophyFisherTask.CatchCallbackHolder) obj2);
    }

    public static final void updateTrophyFisher() {
        if (fisherPhase == TrophyFisherTask.FisherPhase.AIMING) {
            INSTANCE.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.CAST);
        }
    }

    private void updateTrophyFisherNow() {
        InputController.INSTANCE.rightClick();
        timeoutTimer.reset();
        this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.RECAST);
    }

    public static final void updateTrophyFisherSafe() {
        NebulaChatLogger.logText("Trophy Fisher", "No mana to warp to the geyser, waiting for the next one");
        Vec3 vec = INSTANCE.resolvePosition();
        if (vec != null) {
            Vec3 vec2 = vec;
            INSTANCE.handlePosition(vec2);
        }
    }

    private List collectItems(BlockPos pos) {
        ClientLevel level = MinecraftAccessor.getInstance().level;
        if (level == null) {
            return CollectionsKt.emptyList();
        } else {
            ClientLevel level2 = level;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
                return CollectionsKt.emptyList();
            } else {
                LocalPlayer player2 = player;
                Vec3 vec = new Vec3((double) pos.getX() + 0.5, (double) pos.getY() + 1.0, (double) pos.getZ() + 0.5);
                byte sizeDp = 9;
                ArrayList list = new ArrayList();
                int idx = -sizeDp;
                for (; idx <= sizeDp; idx++) {
                        int index = -sizeDp;
                        for (; index <= sizeDp; index++) {
                                double value = Math.sqrt((double) (idx * idx + index * index));
                                if (!(value < 3.0) && !(value > 9.0)) {
                                    for (int i = -3; i < 7; i++) {
                                        BlockPos pos2 = pos.offset(idx, i, index);
                                        if (this.canWorld(level2, pos2)) {
                                            Vec3 vec2 = new Vec3((double) pos2.getX() + 0.5, (double) pos2.getY() + 1.0 + (double) player2.getEyeHeight(), (double) pos2.getZ() + 0.5);
                                            if (level2.clip(new ClipContext(vec2, vec, Block.COLLIDER, Fluid.NONE, player2)).getType() == HitResult.Type.MISS) {
                                                list.add(pos2);
                                            }
                                        }
                                    }
                                }
                                                        }
                                        }
                Iterable iterable = list;
                return CollectionsKt.take(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            BlockPos cmpPos = (BlockPos) _cmpA1;
            Comparable cmpComparable = cmpPos.distToCenterSqr((player2).position());
            cmpPos = (BlockPos) _cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, cmpPos.distToCenterSqr((player2).position()));
        })), 12);
            }
        }
    }

    private boolean canFishingHook(FishingHook fishingHook) {
        return !fishingHook.isInLiquid() && fishingHook.onGround() && !FishingEntityHelper.INSTANCE.isMovingFasterThan(fishingHook, 0.05);
    }

    public static final void updateTrophyFisherDirect() {
        if (fisherPhase == TrophyFisherTask.FisherPhase.AIMING) {
            INSTANCE.handleTrophyFisher("The view didn't get to the lava");
        }
    }

    public final Integer getTrophyFisher() {
        Object player = MinecraftAccessor.getPlayer();
        Object intVal;
        if (player != null) {
            LocalPlayer player2 = ((LocalPlayer) player);
            Iterable intRange = new IntRange(0, 8);
            Iterator it = intRange.iterator();
            player = null;
            while (it.hasNext()) {
                Object obj = it.next();
                int idx = ((Number) obj).intValue();
                if (INSTANCE.canItemStack(player2.getInventory().getItem(idx))) {
                    player = obj;
                    break;
                }
            }
            intVal = (player);
        } else {
            intVal = null;
        }
        return ((Integer) intVal);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (this.isRunning()) {
            switch(fisherPhase) {
                case AIM:
                    this.updateTrophyFisherNext();
                    break;
                case AIMING:
                    if (KotlinStdlib.durationCompare(currentCooldownTimer.getElapsedDuration(), SECONDARY_TIMEOUT_DURATION) > 0) {
                        this.handleTrophyFisher("The view didn't get to the lava");
                    }
                    break;
                case CAST:
                    this.updateTrophyFisherFallback();
                    break;
                case FISHING:
                    this.updateTrophyFisherActive();
                    break;
                case RECAST:
                    if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                        this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.AIM);
                    }
                    break;
                case WAIT:
                    if (this.resolvePosition() != null) {
                        this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.AIM);
                    } else {
                        this.updateTrophyFisherLocal();
                    }
                    break;
                case GO:
                    if (KotlinStdlib.durationCompare(currentCooldownTimer.getElapsedDuration(), ACTIVE_TIMEOUT_DURATION) > 0) {
                        NebulaChatLogger.logText("Trophy Fisher", "The warp to the geyser took too long");
                        EtherwarpExecutorTask.INSTANCE.stopIfRunning();
                        this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.AIM);
                    }
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }

    public static final void updateTrophyFisherFast() {
        if (fisherPhase == TrophyFisherTask.FisherPhase.GO) {
            INSTANCE.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.AIM);
        }
    }

    private void updateTrophyFisherCached() {
        if (targetPosition != null) {
            Vec3 vec = targetPosition;
            String str = INSTANCE.formatText(vec);
            long val = KotlinStdlib.durationInWholeSeconds(KotlinStdlib.instantMinus(System.INSTANCE.now(), lastTriggeredAt));
            String text = str;
            NebulaChatLogger.logText("Trophy Fisher", "The geyser at " + text + " is over, it lasted " + val + " s");
        }
        targetPosition = null;
        if (fisherPhase != TrophyFisherTask.FisherPhase.WAIT) {
            NebulaChatLogger.logText("Trophy Fisher", "Waiting for a geyser");
        }
        this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.WAIT);
    }

    private boolean canFishingHookNow(FishingHook fishingHook) {
        AABB bounds = fishingHook.getBoundingBox().inflate(0.5);
        Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
        Sequence sequence2 = SequencesKt.filter(sequence, TrophyFisherTask.ArmorStandFilter.INSTANCE);
        Iterator it = sequence2.iterator();
        boolean matched;
        matched = false;
        while (it.hasNext()) {
                Object obj = it.next();
                ArmorStand armorStand = (ArmorStand) obj;
                Component customName = armorStand.getCustomName();
                if (!Objects.equals(customName != null ? customName.getString() : null, "!!!")) {
                    continue;
                }
                matched = true;
                break;
            }
        return matched;
    }

    private void resetTrophyFisher() {
        visitedSet.clear();
        counter = 0;
        currentActive = false;
    }

    private void updateTrophyFisherActive() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null)) {
                if (player2.fishing == null) {
                    this.handleTrophyFisherNow("The bobber is gone");
                } else {
                    FishingHook fishing = player2.fishing;
                    if (fishing.isInLiquid()) {
                        currentCounter = 0;
                    }
                    if (active && !this.isFishingHook(fishing)) {
                        this.updateTrophyFisherNow();
                    } else {
                        long val = KotlinStdlib.instantMinus(System.INSTANCE.now(), activeLastTriggeredAt);
                        if (KotlinStdlib.durationCompare(val, elapsedDuration) >= 0 && this.canFishingHookNow(fishing)) {
                            int idx = secondaryCounter++;
                            int index = secondaryCounter;
                            String str = KotlinStdlib.durationToString(val);
                            Vec3 vec = fishing.position();
                            String text = str;
                            int index2 = index;
                            NebulaChatLogger.logText("Trophy Fisher", "Bite " + index2 + " after " + text + ", the bobber is at " + vec);
                            this.updateTrophyFisherNow();
                        } else {
                            trophyFisher.log("The bobber is in the lava " + fishing.isInLiquid() + ", on the ground " + fishing.onGround());
                            if (!this.canFishingHook(fishing) && KotlinStdlib.durationCompare(val, KotlinStdlib.durationPlus(elapsedDuration, CACHED_TIMEOUT_DURATION)) <= 0) {
                                this.updateTrophyFisherLocal();
                            } else {
                                Vec3 vec2 = fishing.position();
                                String text2 = KotlinStdlib.durationToString(val);
                                boolean flag = fishing.onGround();
                                boolean isInLiquid = fishing.isInLiquid();
                                String text3 = text2;
                                Vec3 vec3 = vec2;
                                NebulaChatLogger.logText("Trophy Fisher", "The bobber at " + vec3 + " got no bite in " + text3 + ": in the lava " + isInLiquid + ", on the ground " + flag);
                                this.handleTrophyFisherNow("The bobber is stuck");
                                if (this.isRunning()) {
                                    this.updateTrophyFisherNow();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private BlockPos resolveBlockPos() {
        Vec3 vec = this.resolvePosition();
        if (vec == null) {
            Object obj = null;
            INSTANCE.updateTrophyFisherCached();
            return (BlockPos) obj;
        } else {
            Vec3 vec2 = vec;
            BlockPos pos = this.resolveBlockPos(vec2);
            if (pos == null) {
                Object item = null;
                NebulaChatLogger.logText("Trophy Fisher", "No lava under the geyser at " + INSTANCE.formatText(vec2));
                INSTANCE.handlePosition(vec2);
                return (BlockPos) item;
            } else {
                BlockPos pos2 = pos;
                boolean flag = WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), Vec3.atCenterOf(pos2)) > 12.0;
                if (!flag && !currentActive) {
                    targetPos = pos2;
                    return pos2;
                } else {
                    Object item2 = null;
                    INSTANCE.handleBlockPos(pos2);
                    return (BlockPos) item2;
                }
            }
        }
    }

    private boolean canItemStack(ItemStack stack) {
        return Objects.equals(stack.getItem(), Items.FISHING_ROD) && CombatWeaponHelper.INSTANCE.isWitherImpactWeapon(stack);
    }

    private Rotation resolveRotation() {
        if (targetPosition == null) {
            return null;
        } else {
            Vec3 vec = targetPosition;
            return FishingCastSimulator.INSTANCE.findRotationToHotspot(vec, 1.6F);
        }
    }

    private void handleBlockPos(BlockPos pos2) {
        currentActive = false;
        counter = 0;
        Object player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = ((LocalPlayer) player);
            if (RaycastUtil.INSTANCE.getEtherwarpRange() == null) {
                this.handleText("The Steaming-Hot Flounder needs an Aspect of the Void with Etherwarp in the hotbar");
            } else {
                visitedSet.add(player2.blockPosition().below());
                Vec3 vec = player2.position().add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player2, null, 1, null), 0.0);
                Iterable iterable = this.collectItems(pos2);
                Iterator it = iterable.iterator();
                player = null;
                while (it.hasNext()) {
                    Object obj = it.next();
                    BlockPos pos3 = (BlockPos) obj;
                    if (!visitedSet.contains(pos3) && RaycastUtil.INSTANCE.isValidEtherwarpTarget(pos3) && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos3, vec, false, 0.0, 0.0F, 28, null) != null) {
                        player = obj;
                        break;
                    }
                }
                Object pos4 = (player);
                if ((BlockPos)(player) == null) {
                    NebulaChatLogger.logText("Trophy Fisher", "No spot to warp onto for the geyser at " + pos2 + ", waiting for another one");
                    Vec3 vec2 = this.resolvePosition();
                    if (vec2 != null) {
                        Vec3 vec3 = vec2;
                        this.handlePosition(vec3);
                    }
                } else {
                    BlockPos pos5 = ((BlockPos) pos4);
                    visitedSet.add(pos5);
                    NebulaChatLogger.logText("Trophy Fisher", "Warping to " + pos5 + " to cast at the geyser at " + pos2);
                    this.updateTrophyFisherInternal();
                    this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.GO);
                    Runnable task = TrophyFisherTask::updateTrophyFisherFast;
                    EtherwarpExecutorTask.INSTANCE.handleBlockPos(pos5, new EtherwarpExecutorTask.EtherwarpSettings(task, task, ((kotlin.jvm.functions.Function1) pos -> TrophyFisherTask.handleCallback(task, (BlockPos) pos)), task, task, ((Runnable) TrophyFisherTask::updateTrophyFisherSafe)));
                }
            }
        }
    }

    private void handleTrophyFisherNow(String str) {
        NebulaChatLogger.logText("Trophy Fisher", str + ", bad cast " + (currentCounter + 1) + " of 5, " + KotlinStdlib.durationToString(KotlinStdlib.instantMinus(System.INSTANCE.now(), activeLastTriggeredAt)) + " after the cast");
        currentCounter++;
        if (currentCounter >= 5) {
            this.handleText(str);
        } else {
            targetPos = activeTargetPos;
            this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.AIM);
        }
    }

    private Vec3 resolvePosition() {
        Vec3 vec;
        if (targetPosition != null) {
            Vec3 vec2 = targetPosition;
            vec = !CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null) ? vec2 : null;
        } else {
            vec = null;
        }
        return vec;
    }

    public void handleTrophyFishType(TrophyFishType trophyFishType, TrophyFisherTask.CatchCallbackHolder catchCallbackHolder2) {
        this.stopIfRunning();
        catchCallbackHolder = catchCallbackHolder2;
        this.setRunning(true);
        elapsedDuration = DurationKt.toDuration(trophyFishType.getCount(), DurationUnit.SECONDS);
        active = trophyFishType == TrophyFishType.STEAMING_HOT_FLOUNDER;
        TrophyFishingSpot context = trophyFishType.getContext();
        activeTargetPos = context != null ? context.getActiveTargetPos() : null;
        targetPos = activeTargetPos;
        activeCounter = 0;
        currentCounter = 0;
        targetPosition = null;
        activeTargetPosition = null;
        this.resetTrophyFisher();
        primaryCounter = 0;
        secondaryCounter = 0;
        trophyFisher.reset();
        String label = trophyFishType.getLabel();
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        String str = activeTargetPos != null ? activeTargetPos.toShortString() : null;
        String text = KotlinStdlib.durationToString(elapsedDuration);
        boolean flag = active;
        Integer trophyFisher2 = this.getTrophyFisher();
        Integer intVal = trophyFisher2 != null ? trophyFisher2 + 1 : null;
        boolean matched = flag;
        String text2 = text;
        String text3 = str;
        String text4 = noPlayer;
        String text5 = label;
        NebulaChatLogger.logText("Trophy Fisher", "Fishing for the " + text5 + " at " + text4 + ": the lava at " + text3 + ", bites wait " + text2 + ", following geysers " + matched + ", the rod is in hotbar slot " + intVal);
        this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.AIM);
    }

    private void updateTrophyFisherNext() {
        boolean flag = false;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (!player2.onGround()) {
                trophyFisher.log("Waiting to be on the ground before aiming");
            } else {
                Integer trophyFisher2 = this.getTrophyFisher();
                if (trophyFisher2 == null) {
                    this.handleText("No Lava Rod in your hotbar");
                } else {
                    int idx = trophyFisher2;
                    HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, idx, "trophy-fisher", null, 4, null);
                    this.updateTrophyFisherInternal();
                    if (!RotationController.INSTANCE.isRunning() && this.canItemStack(player2.getMainHandItem())) {
                        trophyFisher.reset();
                        if (player2.fishing != null) {
                            NebulaChatLogger.logText("Trophy Fisher", "A bobber is still out before aiming, reeling it in");
                            this.updateTrophyFisherNow();
                        } else {
                            BlockPos pos;
                            if (active) {
                                pos = this.resolveBlockPos();
                                if (pos == null) {
                                    return;
                                }
                            } else {
                                label92: {
                                    if (targetPos != null) {
                                        BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(targetPos);
                                        if (blockStateOrCached != null) {
                                            FluidState fluidState = blockStateOrCached.getFluidState();
                                            if (fluidState != null) {
                                                flag = !fluidState.isEmpty();
                                                break label92;
                                            }
                                        }
                                    }
                                    flag = false;
                                }
                                if (!flag) {
                                    targetPos = activeTargetPos;
                                }
                                pos = targetPos;
                                if (targetPos == null) {
                                    this.handleText("No lava to cast at");
                                    return;
                                }
                            }
                            BlockPos pos2 = pos;
                            Rotation rotation = active ? this.resolveRotation() : FishingCastSimulator.INSTANCE.findRotationToPond(pos2);
                            if (rotation == null && active) {
                                this.handleBlockPos(pos2);
                            } else {
                                Rotation rotation2 = rotation;
                                if (rotation == null) {
                                    NebulaChatLogger.logText("Trophy Fisher", "The simulation found no cast at " + pos2 + " from " + player2.position() + ", casting straight at it");
                                    rotation2 = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, WorldUtils.topCenterOf(pos2), null, 2, null);
                                }
                                Rotation rotation3 = rotation2;
                                float amount = active ? 0.3F : 4.0F;
                                String str = pos2.toShortString();
                                String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
                                String text2 = "%.1f";
                                Object[] objs = new Object[] { rotation3.computeDistance(Rotation.COMPANION.getRotationSecondary()) };
                                String formatted = String.format(text2, objs);
                                boolean matched = rotation != null;
                                String text3 = formatted;
                                String text4 = noPlayer;
                                String text5 = str;
                                NebulaChatLogger.logText("Trophy Fisher", "Aiming at " + text5 + " from " + text4 + ": the cast's view is " + text3 + " degrees off, simulated " + matched);
                                if (rotation3.computeDistance(Rotation.COMPANION.getRotationSecondary()) < amount && !FishingCastSimulator.INSTANCE.isCastBlockedBeforeFluid(Rotation.COMPANION.getRotationSecondary())) {
                                    this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.CAST);
                                } else {
                                    this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.AIMING);
                                    RotationTarget exactAim = new ExactAim(rotation3);
                                    Runnable task = TrophyFisherTask::updateTrophyFisher;
                                    Runnable task2 = TrophyFisherTask::updateTrophyFisherDirect;
                                    rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, exactAim, new AimSettings(0.8, false, task2, task), false, 4, null);
                                }
                            }
                        }
                    } else {
                        StateLogger stateLogger = trophyFisher;
                        boolean isRunning = RotationController.INSTANCE.isRunning();
                        String text = player2.getMainHandItem().getHoverName().getString();
                        int index = idx + 1;
                        String text6 = text;
                        boolean matched2 = isRunning;
                        stateLogger.log("Waiting to aim: a rotation running " + matched2 + ", holding " + text6 + ", the rod is in hotbar slot " + index);
                    }
                }
            }
        }
    }

    private String formatText(Vec3 vec) {
        return (int) vec.x + ", " + (int) vec.y + ", " + (int) vec.z;
    }

    private void updateTrophyFisherFallback() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (!this.canItemStack(player2.getMainHandItem())) {
                if (KotlinStdlib.durationCompare(currentCooldownTimer.getElapsedDuration(), PRIMARY_TIMEOUT_DURATION) > 0) {
                    this.handleText("Couldn't hold the rod");
                }
            } else {
                InputController.INSTANCE.rightClick();
                int idx = primaryCounter++;
                int index = primaryCounter;
                String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
                int index2 = secondaryCounter;
                String str = noPlayer;
                int index3 = index;
                NebulaChatLogger.logText("Trophy Fisher", "Cast " + index3 + " from " + str + ", " + index2 + " bites reeled in so far");
                primaryActive = false;
                activeLastTriggeredAt = System.INSTANCE.now();
                activeCooldownTimer.reset();
                activeTimeoutTimer.reset();
                activeCounter = 0;
                this.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.FISHING);
            }
        }
    }

    private void updateTrophyFisherInternal() {
        if (rotationHandle != null) {
            rotationHandle.processTarget();
        }
        rotationHandle = null;
        if (component != null) {
            component.stop();
        }
        component = null;
    }

    private void handleText(String str) {
        TrophyFisherTask.FisherPhase fisherPhase2 = fisherPhase;
        String noPlayer = PlayerLocationFormatter.INSTANCE.getNoPlayer();
        int idx = secondaryCounter;
        int index = primaryCounter;
        String text = noPlayer;
        TrophyFisherTask.FisherPhase fisherPhase3 = fisherPhase2;
        NebulaChatLogger.logText("Trophy Fisher", "Failed in " + fisherPhase3 + " at " + text + ": " + str + ", " + index + " casts, " + idx + " bites");
        Function1 callback = catchCallbackHolder != null ? catchCallbackHolder.getHandlerCallback() : null;
        this.stopTask();
        if (callback != null) {
            callback.invoke(str);
        }
    }

    public static final Unit handleCallback(Runnable task, BlockPos pos) {
        task.run();
        return Unit.INSTANCE;
    }

    private void updateTrophyFisherLocal() {
        if ((!(component != null) || (!component.isActive())) && !RotationController.INSTANCE.isRunning() && CooldownTimer.hasElapsedWithDefaults(activeTimeoutTimer, false, 1, null)) {
            component = RotationController.invokeWithDefaults(RotationController.INSTANCE, 5.0F, 0.0, 0.0, null, 0.0, 30, null);
        }
    }

    private BlockPos resolveBlockPos(Vec3 vec) {
        Object level = MinecraftAccessor.getInstance().level;
        if (level == null) {
            return null;
        } else {
            ClientLevel level2 = ((ClientLevel) level);
            BlockPos pos = BlockPos.containing(vec).above();
            Iterable intRange = new IntRange(0, 5);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
            Iterator it = intRange.iterator();
            while (it.hasNext()) {
                int idx = ((IntIterator) it).nextInt();
                list.add(pos.below(idx));
            }
            intRange = (List) list;
            Iterator it2 = intRange.iterator();
            level = null;
            while (it2.hasNext()) {
                Object obj = it2.next();
                BlockPos pos2 = (BlockPos) obj;
                if (level2.getFluidState(pos2).is(FluidTags.LAVA) && !level2.getFluidState(pos2.above()).is(FluidTags.LAVA)) {
                    level = obj;
                    break;
                }
            }
            return (BlockPos)(level);
        }
    }

    public static final void handleClientboundLevelParticlesPacket(ClientboundLevelParticlesPacket clientboundLevelParticlesPacket) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            if (INSTANCE.isRunning()) {
                Vec3 vec = new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ());
                if (!(WorldUtils.horizontalDistance(player2.position(), vec) > 96.0)) {
                    boolean flag;
                    if (activeTargetPosition != null) {
                        Vec3 vec2 = activeTargetPosition;
                        flag = WorldUtils.horizontalDistance(vec2, vec) < 3.0;
                    } else {
                        flag = false;
                    }
                    if (!flag) {
                        Vec3 vec3 = INSTANCE.resolvePosition();
                        boolean matched;
                        if (vec3 != null) {
                            Vec3 vec4 = vec3;
                            matched = WorldUtils.horizontalDistance(vec4, vec) < 3.0;
                        } else {
                            matched = false;
                        }
                        boolean matched2 = matched;
                        long elapsedDuration2 = cooldownTimer.getElapsedDuration();
                        cooldownTimer.reset();
                        if (!matched2) {
                            String str = INSTANCE.formatText(vec);
                            long val = KotlinStdlib.durationInWholeSeconds(elapsedDuration2);
                            String text = str;
                            NebulaChatLogger.logText("Trophy Fisher", "Geyser at " + text + ", " + val + " s after the last burst");
                            targetPosition = vec;
                            lastTriggeredAt = System.INSTANCE.now();
                            INSTANCE.resetTrophyFisher();
                            switch(fisherPhase) {
                                case FISHING:
                                    INSTANCE.updateTrophyFisherNow();
                                case RECAST:
                                default:
                                    break;
                                case WAIT:
                                    INSTANCE.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.AIM);
                                    break;
                                case GO:
                                    EtherwarpExecutorTask.INSTANCE.stopIfRunning();
                                    INSTANCE.handleTrophyFisherAlt(TrophyFisherTask.FisherPhase.AIM);
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean isFishingHook(FishingHook fishingHook) {
        if (this.resolvePosition() == null) {
            boolean flag = false;
            NebulaChatLogger.logText("Trophy Fisher", "The geyser stopped");
            return flag;
        } else {
            Vec3 vec = targetPosition;
            if (!primaryActive && fishingHook.isInLiquid()) {
                primaryActive = true;
                double value = Math.max(Math.abs(fishingHook.getX() - vec.x), Math.abs(fishingHook.getZ() - vec.z));
                String str = "The bobber came down %.1f blocks off the geyser's centre";
                Object[] objs = new Object[] { value };
                NebulaChatLogger.logText("Trophy Fisher", String.format(str, objs));
                if (value <= 2.0) {
                    return true;
                } else {
                    counter++;
                    if (counter >= 2) {
                        currentActive = true;
                    }
                    return false;
                }
            } else {
                return true;
            }
        }
    }

    private boolean canWorld(Level level, BlockPos pos) {
        BlockPos pos2 = pos.above();
        BlockPos pos3 = pos2.above();
        return !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() && level.getBlockState(pos2).getCollisionShape(level, pos2).isEmpty() && level.getBlockState(pos3).getCollisionShape(level, pos3).isEmpty() && level.getFluidState(pos).isEmpty() && level.getFluidState(pos2).isEmpty() && level.getFluidState(pos3).isEmpty();
    }

    public static final class CatchCallbackHolder {

        public final Function1 handlerCallback;

        public CatchCallbackHolder(Function1 handlerCallback2) {
            this.handlerCallback = handlerCallback2;
        }

        public final Function1 getHandlerCallback() {
            return this.handlerCallback;
        }
    }

    public static final class ArmorStandFilter implements Function1 {

        public static final TrophyFisherTask.ArmorStandFilter INSTANCE = new TrophyFisherTask.ArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }

    public static enum FisherPhase {

        AIM,
        AIMING,
        CAST,
        FISHING,
        RECAST,
        WAIT,
        GO;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    

}
