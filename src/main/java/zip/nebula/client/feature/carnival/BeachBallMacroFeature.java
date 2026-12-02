package zip.nebula.client.feature.carnival;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.module.general.CarnivalModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class BeachBallMacroFeature extends MacroBase implements FeatureBase {
    private static final String BEACH_BALL_TEXTURE =
        "ewogICJ0aW1lc3RhbXAiIDogMTczNjQyNzQ4ODAwNCwKICAicHJvZmlsZUlkIiA6ICIzN2JhNjRkYzkxOTg0OGI4YjZhNDdiYTg0ZDgwNDM3MCIsCiAgInByb2ZpbGVOYW1lIiA6ICJTb3lLb3NhIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzJhZGY5ZDcxMzY3Y2Q2ZTUwNWZiNDhjYWFhNWFjZGNkZmYyYTA5ZjY2YzQ4OGRhZjA0ZDA0NWVlMGJmNTI4ZTEiLAogICAgICAibWV0YWRhdGEiIDogewogICAgICAgICJtb2RlbCIgOiAic2xpbSIKICAgICAgfQogICAgfQogIH0KfQ==";

    public static final BeachBallMacroFeature INSTANCE = new BeachBallMacroFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(BeachBallMacroFeature.class, "reuse", "getReuse()Z", 0)
    };
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null
    );
    public static final MacroTravelSettings TRAVEL_CONFIG = new MacroTravelSettings(INSTANCE);
    public static final KeybindSetting toggleBeachBallMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputController.INSTANCE.getKeyFromCode(-1),
        "Toggle Beach Ball Macro",
        null,
        (Function1) boolVal -> BeachBallMacroFeature.onToggleKeyPressed((Boolean) boolVal),
        null,
        null,
        52,
        null
    );
    public static final ToggleSetting reuseSetting = FeatureBase.booleanSettingWithDefaults(
        INSTANCE,
        false,
        "Reuse Ball",
        "Walk back to starting position and re-place the ball when it disappears",
        null,
        null,
        24,
        null
    );
    public static final List EVENT_LISTENERS;
    public static final Regex BOUNCES_REGEX = new Regex("Bounces:\\s*(\\d+)", RegexOption.IGNORE_CASE);
    public static ArmorStand activeBallStand;
    public static Vec3 startPosition = Vec3.ZERO;
    public static boolean needsThrowBall = true;
    public static boolean awaitingFirstBounce = true;
    public static Double lastBallY;
    public static boolean isDescending;
    public static Vec3 lastBallPos;
    public static final CooldownTimer THROW_COOLDOWN = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
    public static final CooldownTimer PLACE_RETRY_COOLDOWN = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
    public static final CooldownTimer BALL_TIMEOUT_COOLDOWN = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));

    static {
        EVENT_LISTENERS = CollectionsKt.listOf(new String[]{"BOUNCY_BEACH_BALL", "GIANT_BOUNCY_BEACH_BALL"});
    }

    public BeachBallMacroFeature() {
        super("Beach Ball Macro", CarnivalModule.INSTANCE, null, 0L, 12, null);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (InventoryTaskManager.INSTANCE.isRunning()) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            THROW_COOLDOWN.reset();
            return;
        }
        if (!CooldownTimer.hasElapsedWithDefaults(THROW_COOLDOWN, false, 1, null)) {
            return;
        }
        if (needsThrowBall) {
            this.placeBeachBall();
            return;
        }

        ArmorStand ballStand = this.findActiveBeachBall();
        activeBallStand = ballStand;
        if (awaitingFirstBounce && ballStand == null) {
            if (PLACE_RETRY_COOLDOWN.hasElapsed(true) && this.isHoldingBeachBall()) {
                this.aimAtThrowSpot();
            }
            return;
        }

        awaitingFirstBounce = false;
        if (ballStand == null) {
            this.placeBeachBall();
        } else {
            this.trackBallPosition(ballStand);
        }
    }

    private void trackBallPosition(ArmorStand ballStand) {
        Vec3 ballPos = ballStand.position();
        int playerBlockY = MobHeadTextureUtil.resolveBlockPosForEntity(MinecraftAccessor.getPlayer()).getY();
        if (!this.isLandingAreaClear(BlockPos.containing(ballPos.x, playerBlockY, ballPos.z))) {
            MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
            return;
        }

        this.updateBallVerticalMotion(ballPos.y);
        Vec3 targetPos = this.resolvePredictedBallTarget(ballPos);
        if (WorldUtils.horizontalDistance(MobHeadTextureUtil.resolveVecForEntity(MinecraftAccessor.getPlayer()), targetPos) <= 0.2) {
            MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
            return;
        }

        float targetYaw = (float) Math.toDegrees(
            Math.atan2(-(targetPos.x - MinecraftAccessor.getPlayer().getX()), targetPos.z - MinecraftAccessor.getPlayer().getZ())
        );
        float playerYaw = MinecraftAccessor.getPlayer().getYRot();
        boolean shouldJump = MinecraftAccessor.getPlayer().getSpeed() >= 0.2
            && JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, targetYaw, 0.0, false, 0, 0.0, 0, null, 126, null);
        MovementController.moveAlongYawDefault(MovementController.INSTANCE, targetYaw, playerYaw, false, shouldJump, false, 4, null);
    }

    private Vec3 resolvePredictedBallTarget(Vec3 ballPos) {
        if (lastBallPos == null) {
            return ballPos;
        }
        Vec3 offset = Rotation.COMPANION.resolveRotationSecondary(ballPos, lastBallPos).getPosition().scale(0.3);
        Vec3 adjusted = ballPos.add(offset);
        return adjusted != null ? adjusted : ballPos;
    }

    public static final Unit onReturnPathFailed(String str) {
        NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to find path to starting position!");
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        return Unit.INSTANCE;
    }

    @Override
    public void onFullPause() {
        this.resetTransientState();
        RotationController.INSTANCE.stopIfRunning();
    }

    @Override
    public void resetTransientState() {
        activeBallStand = null;
        needsThrowBall = true;
        awaitingFirstBounce = true;
        lastBallY = null;
        isDescending = false;
        lastBallPos = null;
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (needsThrowBall) {
            return;
        }
        String text = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
        if (text.contains(":")) {
            return;
        }
        if ((text.contains("You kept the") && text.contains("Beach Ball in the air for"))
                || text.contains("Beach Ball hit the wall after")) {
            this.resetTransientState();
        }
    }

    private boolean isHoldingBeachBall() {
        String heldId = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getInventory().getSelectedItem());
        if (NebulaRuntime.valueWithDefaultsAlt(heldId, EVENT_LISTENERS, false, 2, null)) {
            return true;
        }

        Integer hotbarSlot = SkyBlockMenuHelper.INSTANCE.findCount(EVENT_LISTENERS);
        if (hotbarSlot != null) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, hotbarSlot, false, null, 6, null);
            THROW_COOLDOWN.reset();
            return false;
        }

        if (!this.hasBeachBallInInventory()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You ran out of Bouncy Beach Balls!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return false;
        }

        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
        InventoryTaskManager.Contract contract = new InventoryTaskManager.Contract.ById(EVENT_LISTENERS);
        int selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        int targetHotbarSlot = !SkyBlockMenuHelper.INSTANCE.canHandleCount(selectedSlot) ? selectedSlot : 7;
        InventoryTaskManager.invokeWithDefaults(
            InventoryTaskManager.INSTANCE,
            contract,
            targetHotbarSlot,
            0,
            false,
            (Function1) boolVal -> BeachBallMacroFeature.onWalkToStartComplete((Boolean) boolVal),
            12,
            null
        );
        THROW_COOLDOWN.reset();
        return false;
    }

    private boolean hasBeachBallInInventory() {
        Iterable items = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
        if (items instanceof Collection && ((Collection) items).isEmpty()) {
            return false;
        }
        for (Object itemObj : items) {
            ItemStack stack = (ItemStack) itemObj;
            if (NebulaRuntime.valueWithDefaultsAlt(SkyBlockItemUtils.resolveText(stack), EVENT_LISTENERS, false, 2, null)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean shouldReturnBack() {
        return activeBallStand == null;
    }

    private void placeBeachBall() {
        if (!this.isHoldingBeachBall()) {
            return;
        }
        if (!this.getReuse()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Bouncy Ball disappeared!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        if (!needsThrowBall) {
            needsThrowBall = true;
            return;
        }
        if (WorldUtils.horizontalDistance(MinecraftAccessor.getPlayer().position(), startPosition) <= 1.0) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
            if (this.findActiveBeachBall() == null) {
                awaitingFirstBounce = true;
                activeBallStand = null;
                needsThrowBall = false;
                this.aimAtThrowSpot();
                THROW_COOLDOWN.reset();
            }
        } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.handlePathfindingEngineExtra(
                PathfindingEngine.INSTANCE,
                SpatialTargetFactory.fromVec3(startPosition),
                this.getTravelConfig(),
                new PathfindingEngine.Settings((Function1) str -> BeachBallMacroFeature.onReturnPathFailed((String) str)),
                null,
                8,
                null
            );
        }
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleBeachBallMacroSetting;
    }

    @Override
    public boolean onEnable() {
        Integer ballSlot = SkyBlockMenuHelper.INSTANCE.findCount(EVENT_LISTENERS);
        if (ballSlot == null) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You need a Bouncy Beach Ball in your hotbar!");
            return false;
        }
        if (!MinecraftAccessor.getPlayer().onGround()) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "You must be on the ground to start!");
            return false;
        }

        HotbarSwapManager.invokeWithDefaults(
            HotbarSwapManager.INSTANCE,
            ballSlot,
            false,
            (Function0) BeachBallMacroFeature::invokeAimAtThrowSpot,
            2,
            null
        );
        startPosition = MinecraftAccessor.getPlayer().position();
        needsThrowBall = false;
        awaitingFirstBounce = true;
        THROW_COOLDOWN.reset();
        PLACE_RETRY_COOLDOWN.reset();
        return true;
    }

    private void updateBallVerticalMotion(double currentY) {
        Double previousY = lastBallY;
        lastBallY = currentY;
        if (previousY == null) {
            return;
        }
        double deltaY = currentY - previousY;
        if (isDescending && deltaY > 0.05) {
            lastBallPos = MinecraftAccessor.getPlayer().position();
            isDescending = false;
        } else if (deltaY < -0.05) {
            isDescending = true;
        }
    }

    @Subscribe
    public final void onActionBarTitle(OverlayTitleEvent.ActionBarTitle actionBarTitle) {
        if (needsThrowBall || !CooldownTimer.hasElapsedWithDefaults(BALL_TIMEOUT_COOLDOWN, false, 1, null)) {
            return;
        }
        String text = NebulaRuntime.parseTextSecondary(actionBarTitle.getText().getString());
        MatchResult match = KotlinStringUtils.regexFind(BOUNCES_REGEX, text);
        if (match == null) {
            return;
        }
        List<String> groups = match.getGroupValues();
        if (groups == null || groups.size() <= 1) {
            return;
        }
        String countText = groups.get(1);
        Integer bounceCount = countText != null ? StringsKt.toIntOrNull(countText) : null;
        if (bounceCount != null && bounceCount >= 40) {
            BALL_TIMEOUT_COOLDOWN.reset();
            this.resetTransientState();
        }
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    @Override
    public MacroTravelSettings getTravelConfig() {
        return TRAVEL_CONFIG;
    }

    public static final Unit onToggleKeyPressed(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    private boolean isLandingAreaClear(BlockPos centerPos) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (!PlayerSpatialUtil.isStandableBlock(centerPos.offset(dx, 0, dz))) {
                    return false;
                }
            }
        }
        return true;
    }

    private void aimAtThrowSpot() {
        Rotation aimRotation = new Rotation(
            Rotation.COMPANION.resolveFactorSecondary(MinecraftAccessor.getPlayer().getYRot()),
            89.0F
        );
        RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new ViewAim(aimRotation, 3.0F),
            new AimSettings(0.75, false),
            false,
            4,
            null
        );
        InputController.INSTANCE.rightClick();
    }

    private boolean getReuse() {
        return (Boolean) reuseSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final Unit onWalkToStartComplete(boolean succeeded) {
        if (!succeeded) {
            NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to move a Bouncy Beach Ball into the hotbar!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        }
        return Unit.INSTANCE;
    }

    public static final boolean matchesBeachBallTexture(ArmorStand armorStand) {
        String textureLabel = MobHeadTextureUtil.resolveLabelForEntity(armorStand, null, 1, null);
        return textureLabel != null && textureLabel.contains(BEACH_BALL_TEXTURE);
    }

    private static final Unit invokeAimAtThrowSpot() {
        INSTANCE.aimAtThrowSpot();
        return Unit.INSTANCE;
    }

    private ArmorStand findActiveBeachBall() {
        Sequence filtered = SequencesKt.filter(
            SequencesKt.filter(MobHeadTextureUtil.getSequence(), ArmorStandEntityPredicate.INSTANCE),
            (Function1) stand -> BeachBallMacroFeature.matchesBeachBallTexture((ArmorStand) stand)
        );
        Iterator iterator = filtered.iterator();
        if (!iterator.hasNext()) {
            return null;
        }

        Vec3 playerPos = MinecraftAccessor.getPlayer().position();
        ArmorStand closest = (ArmorStand) iterator.next();
        double closestDist = WorldUtils.horizontalDistance(closest.position(), playerPos);
        while (iterator.hasNext()) {
            ArmorStand candidate = (ArmorStand) iterator.next();
            double dist = WorldUtils.horizontalDistance(candidate.position(), playerPos);
            if (Double.compare(closestDist, dist) > 0) {
                closest = candidate;
                closestDist = dist;
            }
        }
        return closest;
    }

    public static final class ArmorStandEntityPredicate implements Function1 {
        public static final ArmorStandEntityPredicate INSTANCE = new ArmorStandEntityPredicate();

        public final Boolean isArmorStand(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isArmorStand(obj);
        }
    }
}
