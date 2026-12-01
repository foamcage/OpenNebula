package zip.nebula.client.feature.combat.healing;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.PriorityOrdered;
import zip.nebula.client.core.ActionLockRegistry;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.slayer.core.HotbarHeal;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.core.HotbarShield;
import zip.nebula.client.feature.combat.core.WitherImpactController;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
public final class HealingManager {

    public static final HealingManager INSTANCE = new HealingManager();

    public static final Map entriesMap = new LinkedHashMap();

    public static final ArrayDeque pendingQueue = new ArrayDeque();

    public static boolean active;

    public static long timestamp;

    public static Integer count;

    public static Integer secondaryCount;

    public static HealingManager.StateSnapshot entry;

    public static boolean secondaryActive;

    public static HealDecision secondaryEntry;

    public static long secondaryTimestamp;

    public static RotationHandle altEntry;

    public static boolean altActive;

    public static long altTimestamp;

    public static long fallbackTimestamp;

    public static boolean fallbackActive;

    private String resolveText(HealState healState) {
        int idx = (int) (healState.getHealth() * (double) 100);
        int maxHealth = healState.getMaxHealth();
        Object vitality = healState.getVitality();
        if (vitality == null) {
            vitality = "?";
        }
        String str = KotlinStdlib.joinToString(healState.getHeals(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) hotbarHeal -> HealingManager.resolveVarGet((HotbarHeal) hotbarHeal)), 31);
        boolean isHealing = healState.isHealing();
        Object obj = vitality;
        int index = maxHealth;
        int index2 = idx;
        return "hp " + index2 + "% of " + index + ", vit " + obj + ", healing=" + isHealing + ", heals=" + str;
    }

    @Subscribe
    public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
        this.clearState();
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (count != null) {
            int idx = count.intValue();
            HotbarSlotStack.INSTANCE.processCount(idx, "healing");
        }
        this.clearState();
        entry = null;
        entriesMap.clear();
        secondaryEntry = null;
        secondaryTimestamp = System.currentTimeMillis() + 2000L;
        altTimestamp = 0L;
        fallbackTimestamp = 0L;
        fallbackActive = false;
    }

    public static final Unit resolveEntry(PriorityOrdered priorityOrdered) {
        INSTANCE.updateHand(priorityOrdered);
        return Unit.INSTANCE;
    }

    public static final boolean shouldAltEntry() {
        return altEntry != null;
    }

    private boolean shouldHealingReady() {
        if (FireVeilController.INSTANCE.isRunning()) {
            FireVeilController.CombatSettings entry2 = FireVeilController.INSTANCE.getEntry();
            if (!((entry2 != null ? entry2.getWeapon() : null) instanceof WitherImpactController) && MinecraftAccessor.getPlayer().onGround() && System.currentTimeMillis() >= altTimestamp && !fallbackActive && !PathfindingEngine.INSTANCE.shouldPathfindingEngineActive() && !RotationController.INSTANCE.isStateSecondary()) {
                return true;
            }
        }
        return false;
    }

    private void updateHealer(String str) {
        NebulaChatLogger.logText("Healer", this.resolveTextAlt((PriorityOrdered) pendingQueue.first()) + " aborted: " + str);
        secondaryTimestamp = System.currentTimeMillis() + 500L;
        pendingQueue.clear();
        active = false;
        secondaryActive = false;
        this.updateEntry();
    }

    private void clearState() {
        this.updateAltEntry();
        pendingQueue.clear();
        active = false;
        secondaryActive = false;
        count = null;
        secondaryCount = null;
        Collection collection = entry != null ? entry.getItems() : null;
        if (collection == null || collection.isEmpty()) {
            entry = null;
        }
    }

    private boolean checkSecondaryTimestamp() {
        return System.currentTimeMillis() >= secondaryTimestamp && SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT && MinecraftAccessor.getPlayer().isAlive() && !MinecraftAccessor.getPlayer().isHandsBusy() && !MinecraftAccessor.getInstance().gameMode.isDestroying() && MinecraftAccessor.getInstance().gui.screen() == null && !HotbarSlotStack.INSTANCE.isENABLED() && HotbarSlotStack.INSTANCE.getTaskQueue().size() <= 1 && HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty() && !HotbarSwapManager.INSTANCE.isState() && !PathfindingEngine.INSTANCE.shouldPathfindingEngineFast() && !JumpTrajectorySimulator.INSTANCE.isStatePrimary();
    }

    private void updateFallbackActive() {
        boolean flag = fallbackActive;
        fallbackActive = MinecraftAccessor.getPlayer().getAbsorptionAmount() > 0.0F;
        if (fallbackActive && !flag && System.currentTimeMillis() - fallbackTimestamp <= 1000L) {
            altTimestamp = System.currentTimeMillis() + 5000L;
            NebulaChatLogger.logText("Healer", "Wither Shield up");
        }
    }

    private PositionAim resolveEntry() {
        Vec3 vec = null;
        Vec3 vec2 = MinecraftAccessor.getPlayer().position();
        BlockPos pos = (BlockPos) MinecraftAccessor.getPlayer().mainSupportingBlockPos.orElse(null);
        if (pos == null) {
            return new PositionAim(vec2, 0.1);
        } else {
            BlockPos pos2;
            double value;
            label38: {
                pos2 = pos;
                value = (double) pos2.getY() + MinecraftAccessor.getLevel().getBlockState(pos2).getCollisionShape(MinecraftAccessor.getLevel(), pos2).max(Axis.Y);
                CombatTarget fb = FireVeilController.INSTANCE.getFB();
                if (fb != null) {
                    LivingEntity targetEntity = fb.getTargetEntity();
                    if (targetEntity != null) {
                        Vec3 vec3 = targetEntity.position();
                        if (vec3 != null) {
                            Vec3 vec4 = vec3.subtract(vec2);
                            if (vec4 != null) {
                                Vec3 vec5 = vec4.horizontal();
                                if (vec5 != null) {
                                    Vec3 vec6 = vec5.normalize();
                                    if (vec6 != null) {
                                        vec = vec6.scale(0.3);
                                        if (vec != null) {
                                            break label38;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                vec = Vec3.ZERO;
            }
            Vec3 vec7 = vec;
            double value2 = RangesKt.coerceIn(vec2.x + vec7.x, (double) pos2.getX() + 0.2, (double) (pos2.getX() + 1) - 0.2);
            double value3 = RangesKt.coerceIn(vec2.z + vec7.z, (double) pos2.getZ() + 0.2, (double) (pos2.getZ() + 1) - 0.2);
            return new PositionAim(new Vec3(value2, value, value3), 0.1);
        }
    }

    private void updateEntry(HealingManager.StateSnapshot stateSnapshot) {
        Integer count2 = stateSnapshot.getCount();
        Iterable items = stateSnapshot.getItems();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));
        for (Object item : items) {
            HotbarHeal hotbarHeal = (HotbarHeal) item;
            list.add(hotbarHeal.getItem());
        }
        List list2 = (List) list;
        if (ActionBarStatsParser.INSTANCE.getFallbackTimestamp() >= stateSnapshot.getTimestamp()) {
            this.updateHealerSecondary(list2 + " ran out of vitality");
        } else if (ActionBarStatsParser.INSTANCE.getAlternateTimestamp() <= stateSnapshot.getSecondaryTimestamp() || count2 != null && ActionBarStatsParser.INSTANCE.getInternalCount() >= count2) {
            if (System.currentTimeMillis() - stateSnapshot.getSecondaryTimestamp() > 2000L) {
                items = stateSnapshot.getItems();
                for (Object item2 : items) {
                    HotbarHeal hotbarHeal2 = (HotbarHeal) item2;
                    entriesMap.put(hotbarHeal2.getItem(), System.currentTimeMillis() + 2000L);
                }
                this.updateHealerSecondary(list2 + " failed: no vitality spent");
            }
        } else {
            Object obj = count2;
            if (count2 == null) {
                obj = "?";
            }
            this.updateHealerSecondary(list2 + " confirmed: vitality " + obj + " -> " + ActionBarStatsParser.INSTANCE.getInternalCount());
        }
    }

    public static final boolean shouldCount() {
        return count != null;
    }

    private void updateSecondaryEntry(HealDecision healDecision, HealState healState) {
        if (!Objects.equals(healDecision, secondaryEntry)) {
            secondaryEntry = healDecision;
            NebulaChatLogger.logText("Healer", "skip: " + healDecision.getReason() + " | " + this.resolveText(healState));
        }
    }

    private String resolveTextAlt(PriorityOrdered priorityOrdered) {
        return switch ((Object) (priorityOrdered)) {
         case zip.nebula.client.feature.slayer.core.HotbarHeal _ -> ((HotbarHeal) priorityOrdered).getItem().name();
         case zip.nebula.client.feature.combat.core.HotbarShield _ -> "WITHER_SHIELD";
         case null, default -> throw new NoWhenBranchMatchedException();
      };
    }

    private void updateHealerSecondary(String str) {
        NebulaChatLogger.logText("Healer", str);
        entry = null;
    }

    private void updateAltEntry() {
        if (altEntry != null) {
            RotationHandle rotationHandle = altEntry;
            rotationHandle.processTarget();
            altEntry = null;
            if (altActive) {
                altActive = false;
                PathfindingEngine.INSTANCE.setPathfindingEngineNow(KotlinStdlib.durationZero());
                MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
                if (!(activeMacro != null) || (!activeMacro.isPaused())) {
                    MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
                }
            }
        }
    }

    private void updateItems(List list) {
        Integer selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        int idx = selectedSlot.intValue();
        secondaryCount = HotbarSlotStack.INSTANCE.getTaskQueue().isEmpty() ? selectedSlot : null;
        entry = new HealingManager.StateSnapshot(ActionBarStatsParser.INSTANCE.getIndex());
        pendingQueue.addAll(list);
        this.updateActive();
    }

    static {
        ActionLockRegistry.INSTANCE.register("healing", ((kotlin.jvm.functions.Function0) HealingManager::shouldCount), ((kotlin.jvm.functions.Function0) HealingManager::shouldAltEntry));
    }

    @Subscribe
    public final void onPost(HandleKeybindsEvent.Post post) {
        if (secondaryActive) {
            secondaryActive = false;
            this.updateHealer("click not processed");
        }
    }

    private void updateHand(PriorityOrdered priorityOrdered) {
        if (pendingQueue.firstOrNull() == priorityOrdered) {
            if (!this.canHandleEntry(priorityOrdered)) {
                this.updateHealer("not in hand");
            } else if (JumpTrajectorySimulator.INSTANCE.isStatePrimary()) {
                this.updateHealer("power orb under the crosshair");
            } else {
                secondaryActive = true;
                InputController.INSTANCE.rightClick();
            }
        }
    }

    private HealState computeEntry() {
        long nowMs = System.currentTimeMillis();
        double value = (double) MinecraftAccessor.getPlayer().getHealth() / (double) MinecraftAccessor.getPlayer().getMaxHealth();
        int primaryCount = ActionBarStatsParser.INSTANCE.getPrimaryCount();
        Integer index = ActionBarStatsParser.INSTANCE.getIndex();
        boolean flag = ActionBarStatsParser.INSTANCE.getSecondaryCount() > 0 && nowMs - ActionBarStatsParser.INSTANCE.getTimestamp() <= 1500L;
        Iterable iterable = HealingItemParser.resolveItems();
        boolean matched = flag;
        Integer intVal = index;
        int idx = primaryCount;
        double value2 = value;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            HotbarHeal hotbarHeal = (HotbarHeal) item;
            Long val = (Long) entriesMap.get(hotbarHeal.getItem());
            if (nowMs >= (val != null ? val : 0L)) {
                list.add(item);
            }
        }
        List list2 = (List) list;
        return new HealState(value2, idx, intVal, matched, list2);
    }

    private void updatePendingQueue() {
        PriorityOrdered priorityOrdered = (PriorityOrdered) pendingQueue.first();
        count = priorityOrdered.getPriority();
        active = true;
        timestamp = System.currentTimeMillis();
        if (!(priorityOrdered instanceof HotbarShield)) {
            HotbarSlotStack.INSTANCE.processCount(priorityOrdered.getPriority(), "healing", ((kotlin.jvm.functions.Function0) () -> HealingManager.resolveEntry(priorityOrdered)));
        } else {
            altTimestamp = timestamp + 2000L;
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, ((HotbarShield) priorityOrdered).getPriority(), "healing", null, 4, null);
            FireVeilController.CombatSettings entry2 = FireVeilController.INSTANCE.getEntry();
            altActive = ((entry2 != null) && (!entry2.isNoWalking()));
            if (altActive) {
                PathfindingEngine.INSTANCE.setPathfindingEngineNow(DurationKt.toDuration(1000L, DurationUnit.MILLISECONDS));
                MovementController.OverrideClientInput.INSTANCE.stopNonSneakMovement();
            }
            altEntry = RotationController.invokeWithDefaults(RotationController.INSTANCE, this.resolveEntry(), new AimSettings(0.6), false, 4, null);
        }
    }

    private String resolveTextExtra(Rotation rotation) {
        BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), rotation, 2.0, true, false, false, false, null, 240, null);
        return blockHitResult.getType() != HitResult.Type.BLOCK ? "no block within 2.0 at pitch " + (int) rotation.getPitch() : (!Objects.equals(blockHitResult.getBlockPos(), MinecraftAccessor.getPlayer().mainSupportingBlockPos.orElse(null)) ? "it would land on the next block at pitch " + (int) rotation.getPitch() : null);
    }

    @Subscribe
    public final void onSend(PacketEvent.Send send) {
        boolean flag = false;
        Packet packet = send.getPacket();
        if (packet instanceof ServerboundUseItemPacket) {
            ServerboundUseItemPacket serverboundUseItemPacket = (packet instanceof ServerboundUseItemPacket ? (ServerboundUseItemPacket) packet : null);
            if (serverboundUseItemPacket.getHand() == InteractionHand.MAIN_HAND) {
                label33: {
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    if (player != null) {
                        ItemStack mainHandItem = player.getMainHandItem();
                        if (mainHandItem != null) {
                            flag = HealingItemParser.matchesItemStack(mainHandItem);
                            break label33;
                        }
                    }
                    flag = false;
                }
                if (flag) {
                    fallbackTimestamp = System.currentTimeMillis();
                }
            }
        }
    }

    private boolean canHandleEntry(PriorityOrdered priorityOrdered) {
        return switch ((Object) (priorityOrdered)) {
         case zip.nebula.client.feature.slayer.core.HotbarHeal _ -> HealingItemType.Companion.computeHealingItemType(SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem())) == ((HotbarHeal) priorityOrdered).getItem();
         case zip.nebula.client.feature.combat.core.HotbarShield _ -> HealingItemParser.matchesItemStack(MinecraftAccessor.getPlayer().getInventory().getSelectedItem());
         case null, default -> throw new NoWhenBranchMatchedException();
      };
    }

    private void updateActive() {
        long nowMs = System.currentTimeMillis();
        if (active) {
            Object obj = pendingQueue.first();
            HotbarShield hotbarShield = obj instanceof HotbarShield ? (HotbarShield) obj : null;
            if (nowMs - timestamp > 1000L) {
                String str;
                if (hotbarShield != null) {
                    str = INSTANCE.resolveScreenOpen(hotbarShield);
                } else {
                    str = null;
                }
                obj = str;
                this.updateHealer(obj == null ? "not clicked in time" : "not clicked in time (" + obj + ")");
            } else if (hotbarShield != null) {
                if (FireVeilController.INSTANCE.isRunning()) {
                    AutoHealPolicy autoHealPolicy;
                    label74: {
                        HealingPolicy healingPolicy = this.resolveHealingPolicy();
                        if (healingPolicy != null) {
                            autoHealPolicy = healingPolicy.getWitherShield();
                            if (autoHealPolicy != null) {
                                break label74;
                            }
                        }
                        autoHealPolicy = AutoHealPolicy.OFF;
                    }
                    if (autoHealPolicy != AutoHealPolicy.OFF) {
                        if (altEntry != null) {
                            RotationHandle.invokeWithDefaults(altEntry, this.resolveEntry(), null, false, 6, null);
                        }
                        if (this.resolveScreenOpen(hotbarShield) == null) {
                            this.updateHand(hotbarShield);
                        }
                        return;
                    }
                }
                this.updateHealer("the fight moved on");
            }
        } else if (count == null || ((PriorityOrdered) pendingQueue.first()).getPriority() != count || nowMs - (entry != null ? entry.getSecondaryTimestamp() : 0L) >= 200L) {
            this.updatePendingQueue();
        }
    }

    private HealingPolicy resolveHealingPolicy() {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        if (activeMacro == null) {
            return AutoHealFeature.INSTANCE.getHealingSettings().getHealingPolicy();
        } else {
            MacroBase macroBase = activeMacro;
            HealingPolicy activeRoute = macroBase.getActiveRoute();
            return !macroBase.isPaused() ? activeRoute : null;
        }
    }

    private void updateEntry() {
        this.updateAltEntry();
        Collection collection = entry != null ? entry.getItems() : null;
        if (collection == null || collection.isEmpty()) {
            entry = null;
        }
        if (count != null) {
            int idx = count;
            HotbarSlotStack.INSTANCE.processCount(idx, "healing");
            if (secondaryCount != null) {
                int index = secondaryCount.intValue();
                HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, index, false, null, 6, null);
            }
            count = null;
            secondaryCount = null;
        }
    }

    public static final CharSequence resolveVarGet(HotbarHeal hotbarHeal) {
        return hotbarHeal.getItem() + ":" + hotbarHeal.getTotal() + "/" + hotbarHeal.getCost();
    }

    private String resolveScreenOpen(HotbarShield hotbarShield) {
        return MinecraftAccessor.getInstance().gui.screen() != null ? "screen open" : (HotbarSlotStack.INSTANCE.isCount(hotbarShield.getPriority(), "healing") && !HotbarSwapManager.INSTANCE.isState() && this.canHandleEntry(hotbarShield) ? (!MinecraftAccessor.getPlayer().onGround() ? "in the air" : this.resolveTextExtra(Rotation.COMPANION.getRotationSecondary())) : "not in hand");
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        Object obj = null;
        HotbarShield hotbarShield = null;
        this.updateFallbackActive();
        if (!pendingQueue.isEmpty()) {
            this.updateActive();
        } else {
            if (entry != null) {
                HealingManager.StateSnapshot stateSnapshot = entry;
                INSTANCE.updateEntry(stateSnapshot);
            }
            if (entry == null) {
                HealingPolicy healingPolicy = this.resolveHealingPolicy();
                if (healingPolicy != null) {
                    HealingPolicy healingPolicy2 = healingPolicy;
                    if (this.checkSecondaryTimestamp()) {
                        HealState healState = this.computeEntry();
                        List list = AutoHealDecisionEngine.INSTANCE.resolveItems(healState, healingPolicy2);
                        Iterable iterable = list;
                        Collection list2 = new ArrayList();
                        for (Object item : iterable) {
                            HealDecision healDecision = (HealDecision) item;
                            HotbarHeal heal = healDecision.getHeal();
                            if (heal != null) {
                                HotbarHeal hotbarHeal = heal;
                                list2.add(hotbarHeal);
                            }
                        }
                        List list3;
                        label90: {
                            list3 = (List) list2;
                            obj = this.shouldHealingReady() ? AutoHealDecisionEngine.INSTANCE.resolveText(healState, list3, healingPolicy2) : null;
                            if (obj != null) {
                                HotbarShield hotbarShield2 = HealingItemParser.resolveEntry();
                                if (hotbarShield2 != null) {
                                    HotbarShield hotbarShield3 = hotbarShield2;
                                    hotbarShield = !ActionBarStatsParser.INSTANCE.isCount(hotbarShield3.getManaCost()) ? hotbarShield3 : null;
                                    break label90;
                                }
                            }
                            hotbarShield = null;
                        }
                        HotbarShield hotbarShield4 = hotbarShield;
                        if (list3.isEmpty() && hotbarShield4 == null) {
                            this.updateSecondaryEntry(AutoHealDecisionEngine.INSTANCE.resolveFullHealth(healState, healingPolicy2), healState);
                        } else {
                            secondaryEntry = null;
                            Iterable iterable2 = list;
                            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
                            for (Object item2 : iterable2) {
                                HealDecision healDecision2 = (HealDecision) item2;
                                HotbarHeal heal2 = healDecision2.getHeal();
                                list4.add((heal2 != null ? heal2.getItem() : null) + " (" + healDecision2.getReason() + ")");
                            }
                            Collection collection = (List) list4;
                            String str;
                            if (hotbarShield4 != null) {
                                Collection collection2 = collection;
                                str = "WITHER_SHIELD (" + obj + ")";
                                collection = collection2;
                            } else {
                                str = null;
                            }
                            List list5 = CollectionsKt.plus(collection, CollectionsKt.listOfNotNull(str));
                            NebulaChatLogger.logText("Healer", "cast " + KotlinStringUtils.joinToString(list5, " -> ") + " | " + this.resolveText(healState));
                            this.updateItems(CollectionsKt.plus(list3, CollectionsKt.listOfNotNull(hotbarShield4)));
                        }
                    }
                }
            }
        }
    }

    @Subscribe(priority = Integer.MAX_VALUE)
    public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
        if (count != null) {
            if (!secondaryActive) {
                startUseItem.cancel();
            } else {
                secondaryActive = false;
                active = false;
                Object obj = pendingQueue.removeFirst();
                if (obj instanceof HotbarHeal) {
                    HotbarHeal hotbarHeal = (obj instanceof HotbarHeal ? (HotbarHeal) obj : null);
                    if (entry != null) {
                        entry.updateSecondaryTimestamp(hotbarHeal);
                    }
                }
                if (pendingQueue.isEmpty()) {
                    this.updateEntry();
                }
            }
        }
    }

    public static final class StateSnapshot {

        public final Integer count;

        public final List items;

        public long timestamp;

        public long secondaryTimestamp;

        public final void updateSecondaryTimestamp(HotbarHeal hotbarHeal) {
            this.secondaryTimestamp = System.currentTimeMillis();
            if (this.items.isEmpty()) {
                this.timestamp = this.secondaryTimestamp;
            }
            this.items.add(hotbarHeal);
        }

        public final Integer getCount() {
            return this.count;
        }

        public StateSnapshot(Integer count2) {
            this.count = count2;
            this.items = new ArrayList();
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final long getSecondaryTimestamp() {
            return this.secondaryTimestamp;
        }

        public final List getItems() {
            return this.items;
        }
    }
}
