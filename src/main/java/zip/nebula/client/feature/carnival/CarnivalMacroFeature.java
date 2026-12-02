package zip.nebula.client.feature.carnival;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.Custom;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.routes.engine.RunRouteAction;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.module.general.CarnivalModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class CarnivalMacroFeature extends SkyblockMacroBase implements FeatureBase {
    public static final CarnivalMacroFeature INSTANCE = new CarnivalMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(CarnivalMacroFeature.class, "minigame", "getMinigame()I", 0),
        new PropertyReference1Impl(CarnivalMacroFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(CarnivalMacroFeature.class, "preFire", "getPreFire()Z", 0),
        new PropertyReference1Impl(CarnivalMacroFeature.class, "preAim", "getPreAim()Z", 0)
    };
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null
    );
    public static final KeybindSetting toggleCarnivalMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Carnival Macro",
        null,
        (Function1) boolVal -> CarnivalMacroFeature.onToggleKeyPressed((Boolean) boolVal),
        null,
        null,
        52,
        null
    );
    public static final List MINIGAMES;
    public static final DropdownSetting minigameDelegate;
    public static final SliderSetting rotationSpeedDelegate;
    public static final ToggleSetting preFireDelegate;
    public static final ToggleSetting preAimDelegate;
    public static final MacroStatsTracker.NamedEntry GAMES_STAT_COUNTER;
    public static final MacroStatsTracker.NamedEntry POINTS_STAT_COUNTER;
    public static int lastRoundScore;
    public static final AreaRequirement OVERLAY_HUD;
    public static final Regex SCORE_REGEX;
    public static CarnivalMinigame activeMinigame;
    public static MacroPhase currentPhase;
    public static Player targetNpcPlayer;
    public static RotationHandle activeRotation;
    public static boolean hasClickedNpc;
    public static ClickEvent pendingOptionClick;
    public static boolean awaitingScoreLine;
    public static final CooldownTimer NPC_TALK_COOLDOWN;
    public static final CooldownTimer WALK_RETRY_COOLDOWN;
    public static final CooldownTimer OPTION_CLICK_COOLDOWN;
    public static final CooldownTimer GAME_START_TIMEOUT;

    static {
        CarnivalMinigame[] carnivalMinigames = new CarnivalMinigame[]{
            ZombieShootoutGame.INSTANCE,
            CatchAFishGame.INSTANCE,
            FruitDiggingGame.INSTANCE
        };
        MINIGAMES = CollectionsKt.listOf(carnivalMinigames);
        List<String> gameNames = new ArrayList<>(MINIGAMES.size());
        for (Object item : MINIGAMES) {
            gameNames.add(((CarnivalMinigame) item).getGameName());
        }
        minigameDelegate = FeatureBase.selectorSettingWithDefaults(
            INSTANCE, 0, "Minigame", null, gameNames.toArray(new String[0]), null, null, 52, null
        );
        rotationSpeedDelegate = FeatureBase.numberSettingWithDefaults(
            INSTANCE, 0.5, "Rotation Speed", null, 0.0, 2.0, 1, null, null, null, 452, null
        );
        preFireDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE,
            false,
            "Pre Fire",
            "Moves on to the next zombie right after a shot instead of waiting for it to die. A zombie that survives its shot is shot again.",
            (Function0) CarnivalMacroFeature::isNotZombieShootout,
            null,
            16,
            null
        );
        preAimDelegate = FeatureBase.booleanSettingWithDefaults(
            INSTANCE,
            true,
            "Pre Aim",
            "Turns to the next fish while the hooked one is still being reeled in, so the next cast goes out the moment it is caught.",
            (Function0) CarnivalMacroFeature::isNotCatchAFish,
            null,
            16,
            null
        );
        GAMES_STAT_COUNTER = INSTANCE.getSessionStats().getText("Games");
        POINTS_STAT_COUNTER = INSTANCE.getSessionStats().getText("Carnival Tokens");
        OVERLAY_HUD = new AreaRequirement("the Carnival", (Function0) CarnivalMacroFeature::isInCarnivalZone);
        SCORE_REGEX = new Regex("^You earned (\\d+) Carnival Tokens!$");
        activeMinigame = ZombieShootoutGame.INSTANCE;
        currentPhase = MacroPhase.WALKING;
        NPC_TALK_COOLDOWN = new CooldownTimer(
            DurationKt.toDuration(1, DurationUnit.SECONDS),
            DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
            DurationKt.toDuration(1, DurationUnit.SECONDS),
            null
        );
        WALK_RETRY_COOLDOWN = new CooldownTimer(DurationKt.toDuration(6, DurationUnit.SECONDS));
        OPTION_CLICK_COOLDOWN = new CooldownTimer(
            DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
            DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
            DurationKt.toDuration(600, DurationUnit.MILLISECONDS),
            null
        );
        GAME_START_TIMEOUT = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
    }

    public CarnivalMacroFeature() {
        super("Carnival Macro", CarnivalModule.INSTANCE, null, 0L, 12, null);
    }

    private int getMinigame() {
        return ((Number) minigameDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    public final Number getRotationSpeed() {
        return (Number) rotationSpeedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public final boolean getPreFire() {
        return (Boolean) preFireDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public final boolean getPreAim() {
        return (Boolean) preAimDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        if (this.isStartingOrPlaying()) {
            activeMinigame.onBlockUpdate(changed);
        }
    }

    @Subscribe
    public final void onPre(PacketProcessEvent.Pre pre) {
        if (this.isStartingOrPlaying()) {
            activeMinigame.onPacketReceive(pre);
        }
    }

    @Subscribe
    public final void onRender3DEvent(Render3DEvent render3DEvent) {
        if (currentPhase == MacroPhase.PLAYING) {
            activeMinigame.onRenderWorld(render3DEvent);
        }
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.resetTransientState();
    }

    @Subscribe
    public final void onSend(PacketEvent.Send send) {
        if (this.isStartingOrPlaying()) {
            activeMinigame.onClientTick(send);
        }
    }

    @Subscribe
    public final void onEntityTrackEvent(EntityTrackEvent entityTrackEvent) {
        if (this.isStartingOrPlaying()) {
            activeMinigame.onContainerClick(entityTrackEvent);
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (this.isStartingOrPlaying()) {
            activeMinigame.onChatMessage(receive);
        }

        String trimmed = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (currentPhase == MacroPhase.TALKING && trimmed.startsWith("Select an option:")) {
            pendingOptionClick = this.findAcceptOptionClickEvent(receive.getMessage());
            OPTION_CLICK_COOLDOWN.reset();
            return;
        }
        this.processScoreChatLine(trimmed);
    }

    private ClickEvent findAcceptOptionClickEvent(Component message) {
        String acceptTrigger = activeMinigame.getEndChatTrigger();
        for (Component sibling : message.getSiblings()) {
            if (sibling.getString().contains(acceptTrigger)) {
                Style style = sibling.getStyle();
                return style != null ? style.getClickEvent() : null;
            }
        }
        return null;
    }

    private void processScoreChatLine(String text) {
        if (awaitingScoreLine) {
            awaitingScoreLine = false;
            Integer parsedScore = StringsKt.toIntOrNull(text.replace(",", ""));
            if (parsedScore != null) {
                lastRoundScore = parsedScore;
            }
        }
        if (Objects.equals(text, "Your Score")) {
            awaitingScoreLine = true;
        }
        MatchResult match = KotlinStringUtils.regexFind(SCORE_REGEX, text);
        if (match != null) {
            String tokensText = match.getGroupValues().get(1);
            GAMES_STAT_COUNTER.applyDistance(1.0);
            POINTS_STAT_COUNTER.applyDistance(Double.parseDouble(tokensText));
            NebulaChatLogger.logText(
                INSTANCE.getMacroName(),
                activeMinigame.getGameName() + " over: score " + lastRoundScore + ", " + tokensText + " tokens"
            );
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        Integer minigameSlot = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{activeMinigame.getStartChatTrigger()});
        if (minigameSlot != null) {
            this.enterPlayingPhase(minigameSlot);
            return;
        }
        if (currentPhase == MacroPhase.PLAYING) {
            this.resetToWalkingPhase();
            return;
        }

        switch (currentPhase) {
            case WALKING -> this.tickTalkingPhase();
            case TALKING -> this.interactWithGameNpc();
            case STARTING -> {
                if (CooldownTimer.hasElapsedWithDefaults(GAME_START_TIMEOUT, false, 1, null)) {
                    NebulaChatLogger.logText(
                        this.getMacroName(),
                        "The game didn't start, talking to the " + activeMinigame.getNpcName() + " again"
                    );
                    currentPhase = MacroPhase.WALKING;
                }
            }
            case PLAYING -> {
            }
            default -> throw new NoWhenBranchMatchedException();
        }
    }

    @Override
    public void onFullPause() {
        this.resetTransientState();
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    @Override
    public void resetTransientState() {
        activeMinigame.onGameStop();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (activeRotation != null) {
            activeRotation.processTarget();
        }
        activeRotation = null;
        targetNpcPlayer = null;
        hasClickedNpc = false;
        pendingOptionClick = null;
        awaitingScoreLine = false;
        currentPhase = MacroPhase.WALKING;
    }

    @Override
    public MacroTravelTask createReturnRoute() {
        CarnivalMinigame selected = (CarnivalMinigame) MINIGAMES.get(this.getMinigame());
        return new CarnivalTravelTask(selected.getStartPosition());
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return OVERLAY_HUD;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleCarnivalMacroSetting;
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public boolean onEnable() {
        CarnivalMinigame selected = (CarnivalMinigame) MINIGAMES.get(this.getMinigame());
        boolean hasItem = SkyBlockMenuHelper.INSTANCE.resolveCount(new String[]{selected.getStartChatTrigger()}) != null;
        if (!hasItem && this.getCarnivalTicketCount() < 5) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You need at least 5 Carnival Tickets.");
            return false;
        }
        activeMinigame = selected;
        this.resetTransientState();
        return true;
    }

    private boolean isStartingOrPlaying() {
        return currentPhase == MacroPhase.STARTING || currentPhase == MacroPhase.PLAYING;
    }

    private boolean isHotbarFull() {
        for (int slot = 0; slot <= 8; slot++) {
            if (MinecraftAccessor.getPlayer().getInventory().getItem(slot).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private void interactWithGameNpc() {
        Player npc = targetNpcPlayer != null && targetNpcPlayer.isAlive() ? targetNpcPlayer : null;
        if (npc == null || CooldownTimer.hasElapsedWithDefaults(WALK_RETRY_COOLDOWN, false, 1, null)) {
            NebulaChatLogger.logText(this.getMacroName(), "The " + activeMinigame.getNpcName() + " didn't answer, trying again");
            if (activeRotation != null) {
                activeRotation.processTarget();
                activeRotation = null;
            }
            currentPhase = MacroPhase.WALKING;
            return;
        }

        ClickEvent clickEvent = pendingOptionClick;
        if (clickEvent != null) {
            if (CooldownTimer.hasElapsedWithDefaults(OPTION_CLICK_COOLDOWN, false, 1, null)) {
                this.executeOptionClickEvent(clickEvent);
                pendingOptionClick = null;
                GAME_START_TIMEOUT.reset();
                currentPhase = MacroPhase.STARTING;
            }
            return;
        }

        if (!hasClickedNpc) {
            this.aimAndClickNpc(npc);
        }
    }

    private void aimAndClickNpc(Player npc) {
        activeRotation = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new EntityAim(npc, MinecraftAccessor.getPlayer().entityInteractionRange()),
            new AimSettings(this.getRotationSpeed().doubleValue()),
            false,
            4,
            null
        );
        if (!activeRotation.isStatePrimary()) {
            return;
        }
        Vec3 center = npc.getBoundingBox().getCenter();
        Optional<Vec3> clipped = npc.getBoundingBox().clip(MinecraftAccessor.getPlayer().getEyePosition(), center);
        Vec3 hitPos = clipped.orElse(center);
        PlayerInteractionUtil.interactEntityDefault(new EntityHitResult(npc, hitPos), null, 2, null);
        activeRotation.processTarget();
        activeRotation = null;
        hasClickedNpc = true;
    }

    private void executeOptionClickEvent(ClickEvent clickEvent) {
        switch (clickEvent) {
            case RunCommand runCommand -> NebulaChatLogger.processTextAlt(runCommand.command(), true);
            case Custom customClick -> MinecraftAccessor.getPlayer().connection.send(
                new ServerboundCustomClickActionPacket(customClick.id(), customClick.payload())
            );
            case null, default -> {
            }
        }
    }

    private void resetToWalkingPhase() {
        activeMinigame.onGameStop();
        NPC_TALK_COOLDOWN.reset();
        currentPhase = MacroPhase.WALKING;
    }

    private void tickTalkingPhase() {
        if (!CooldownTimer.hasElapsedWithDefaults(NPC_TALK_COOLDOWN, false, 1, null)) {
            return;
        }
        if (this.getCarnivalTicketCount() < 5) {
            this.stopWithError("Out of Carnival Tickets.");
            return;
        }
        if (this.isHotbarFull()) {
            this.stopWithError("Free a hotbar slot for the " + activeMinigame.getGameName() + " item.");
            return;
        }

        Player npc = this.findGameNpcEntity();
        if (npc != null && MinecraftAccessor.getPlayer().isWithinEntityInteractionRange(npc, -0.5)) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            targetNpcPlayer = npc;
            hasClickedNpc = false;
            pendingOptionClick = null;
            WALK_RETRY_COOLDOWN.reset();
            currentPhase = MacroPhase.TALKING;
        } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE,
                SpatialTargetFactory.fromVec3(activeMinigame.getStartPosition()),
                null,
                new PathfindingEngine.Settings((Function1) str -> CarnivalMacroFeature.onWalkToNpcFailed((String) str), 2.0),
                null,
                10,
                null
            );
        }
    }

    private void enterPlayingPhase(int slot) {
        if (currentPhase != MacroPhase.PLAYING) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            currentPhase = MacroPhase.PLAYING;
        }
        if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != slot) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, slot, false, null, 6, null);
        } else {
            activeMinigame.onGameStart();
        }
    }

    private Player findGameNpcEntity() {
        ArmorStand npcStand = this.findNearestNpcNametagStand();
        if (npcStand == null) {
            return null;
        }
        Sequence players = SequencesKt.filter(MobHeadTextureUtil.getSequence(), MinigameEntityPredicate.INSTANCE);
        Iterator iterator = players.iterator();
        while (iterator.hasNext()) {
            Player candidate = (Player) iterator.next();
            if (candidate != MinecraftAccessor.getPlayer() && candidate.position().distanceTo(npcStand.position()) < 0.5) {
                return candidate;
            }
        }
        return null;
    }

    private ArmorStand findNearestNpcNametagStand() {
        Sequence stands = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.getSequence(), NpcEntityPredicate.INSTANCE),
            (Function1) stand -> CarnivalMacroFeature.matchesNpcNametag((ArmorStand) stand)
        );
        Iterator iterator = stands.iterator();
        if (!iterator.hasNext()) {
            return null;
        }
        Vec3 startPos = activeMinigame.getStartPosition();
        ArmorStand closest = (ArmorStand) iterator.next();
        double closestDist = closest.position().distanceTo(startPos);
        while (iterator.hasNext()) {
            ArmorStand candidate = (ArmorStand) iterator.next();
            double dist = candidate.position().distanceTo(startPos);
            if (Double.compare(closestDist, dist) > 0) {
                closest = candidate;
                closestDist = dist;
            }
        }
        return closest;
    }

    private void stopWithError(String message) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), message);
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
    }

    private int getCarnivalTicketCount() {
        return SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "CARNIVAL_TICKET", false, 2, null);
    }

    public static final Unit onToggleKeyPressed(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean isNotZombieShootout() {
        return !Objects.equals(MINIGAMES.get(INSTANCE.getMinigame()), ZombieShootoutGame.INSTANCE);
    }

    public static final boolean isNotCatchAFish() {
        return !Objects.equals(MINIGAMES.get(INSTANCE.getMinigame()), CatchAFishGame.INSTANCE);
    }

    public static final boolean isInCarnivalZone() {
        return Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Carnival");
    }

    public static final Unit onWalkToNpcFailed(String str) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Can't find a way to the " + activeMinigame.getNpcName() + ".");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    public static final boolean matchesNpcNametag(ArmorStand armorStand) {
        Component customName = armorStand.getCustomName();
        String parsed = customName != null ? NebulaRuntime.parseTextSecondary(customName.getString()) : null;
        return Objects.equals(parsed, activeMinigame.getNpcName());
    }

    public enum MacroPhase {
        WALKING,
        TALKING,
        STARTING,
        PLAYING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());
    }

    public static final class NpcEntityPredicate implements Function1 {
        public static final NpcEntityPredicate INSTANCE = new NpcEntityPredicate();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }

    public static final class MinigameEntityPredicate implements Function1 {
        public static final MinigameEntityPredicate INSTANCE = new MinigameEntityPredicate();

        public final Boolean isPlayerEntity(Object obj) {
            return obj instanceof Player;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isPlayerEntity(obj);
        }
    }

    public static final class CarnivalTravelTask implements MacroTravelTask {
        public final Vec3 destinationPos;
        public final RunRouteAction routeTask;
        public boolean cancelled;

        public CarnivalTravelTask(Vec3 destinationPos) {
            this.destinationPos = destinationPos;
            this.routeTask = new RunRouteAction(
                new WarpRoute("Carnival", "carnival", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.emptyList())
            );
        }

        @Override
        public void start(Function0 action, Function1 callback) {
            this.routeTask.start((Function0) () -> CarnivalTravelTask.onRouteSucceeded(this, action, callback), callback);
        }

        @Override
        public void cancel() {
            this.cancelled = true;
            this.routeTask.cancel();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }

        public static final void onDestinationReached(CarnivalTravelTask travelTask, Function0 action) {
            if (!travelTask.cancelled) {
                action.invoke();
            }
        }

        public static final Unit onRouteFailed(CarnivalTravelTask travelTask, Function1 callback, String str) {
            if (!travelTask.cancelled) {
                callback.invoke("No way into the Carnival");
            }
            return Unit.INSTANCE;
        }

        public static final Unit onRouteSucceeded(CarnivalTravelTask travelTask, Function0 action, Function1 callback) {
            if (travelTask.cancelled) {
                return Unit.INSTANCE;
            }
            SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(travelTask.destinationPos);
            Runnable onReached = () -> CarnivalTravelTask.onDestinationReached(travelTask, action);
            PathfindingEngine.handlePathfindingEngineAlt(
                PathfindingEngine.INSTANCE,
                spatialTarget,
                null,
                new PathfindingEngine.Settings(
                    onReached,
                    (Function1) str -> CarnivalTravelTask.onRouteFailed(travelTask, callback, (String) str),
                    2.0
                ),
                null,
                10,
                null
            );
            return Unit.INSTANCE;
        }
    }
}
