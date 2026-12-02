package zip.nebula.client.feature.foraging;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.foraging.hud.ForagingHudRenderer;
import zip.nebula.client.feature.foraging.hud.LushlilacBushNavigator;
import zip.nebula.client.feature.hunting.HuntingAntiStuck;
import zip.nebula.client.feature.routes.RemoteRouteFetcher;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.module.skills.ForagingModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class LushlilacFeature extends SkyblockMacroBase implements FeatureBase {
    private static final long LUSHLILAC_ROUTE_ID = 6273878553424477049L;

    public static final LushlilacFeature INSTANCE = new LushlilacFeature();
    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
        new PropertyReference1Impl(LushlilacFeature.class, "rotationDurationMultiplier", "getRotationDurationMultiplier()Ljava/lang/Number;", 0),
        new PropertyReference1Impl(LushlilacFeature.class, "showHud", "getShowHud()Z", 0)
    };
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
    public static final KeybindSetting context = FeatureBase.keybindSettingWithDefaults(
        INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle " + INSTANCE.getMacroName(), null,
        (Function1) boolVal -> LushlilacFeature.onEnabled(((Boolean) boolVal).booleanValue()), null, null, 52, null
    );
    public static final SliderSetting rotationDurationMultiplierSetting = FeatureBase.numberSettingWithDefaults(
        INSTANCE, 0.7, "Rotation Duration Multiplier", null, 0.0, 3.0, 1, null, null, null, 452, null
    );
    public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
    public static final List items = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE, "Lushlilac Stats", null, (Function0) LushlilacFeature::isReady, null, LushlilacHudComposables.INSTANCE.getFunction(), 10, null
        )
    );
    public static final MacroTravelSettings macroTravel = new MacroTravelSettings(INSTANCE);
    public static final MacroStatsTracker.NamedEntry lushlilacs = INSTANCE.getSessionStats().getText("Lushlilacs");
    public static final MacroStatsTracker.NamedEntry whispers = INSTANCE.getSessionStats().getText("Whispers");
    public static final AreaRequirement contextPrimary = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.GALATEA);
    public static final IslandRoute defaultValue = new IslandRoute(
        "Default",
        SkyBlockProfileTracker.Stage.GALATEA,
        CollectionsKt.listOf(new WaitForPositionWaypoint(new BlockPos(-548, 108, -23), 2.0, DurationKt.toDuration(10, DurationUnit.SECONDS)))
    );
    public static String label;
    public static Set itemSet = SetsKt.emptySet();
    public static final Cache cache = Caffeine.newBuilder().expireAfterWrite(60L, TimeUnit.SECONDS).build();
    public static BlockPos blockPos;
    public static boolean enabled;
    public static final HashSet seenSet = new HashSet();
    public static int tickCounter;
    public static int tickCounterPrimary;
    public static final InputController.CpsClicker consumerCallback = new InputController.CpsClicker(5, 10);
    public static final CooldownTimer contextSecondary = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
    public static RotationHandle contextFallback;

    public LushlilacFeature() {
        super("Lushlilac", ForagingModule.INSTANCE, null, 0L, 12, null);
    }

    public static final Unit onEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final boolean isReady() {
        return INSTANCE.getShowHud();
    }

    public static final boolean matchesRemotePlayer(RemotePlayer remotePlayer) {
        return MobHeadTextureUtil.matchesPlayerPrimary(remotePlayer);
    }

    public static final Unit onLabel(String str) {
        INSTANCE.executeNativeLabel(str);
        if (label == null) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
        }
        return Unit.INSTANCE;
    }

    public static final void processBlockPos(BlockPos pos, String reason) {
        tickCounterPrimary++;
        if (tickCounterPrimary >= 5) {
            NebulaChatLogger.logText(INSTANCE.getMacroName(), "Swapping lobby: no path to " + tickCounterPrimary + " bushes in a row");
            SkyblockMacroBase.swapLobbyWithDefaults(INSTANCE, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
            return;
        }
        if (Objects.equals(blockPos, pos)) {
            INSTANCE.skipBush(pos, "no path to it: " + reason);
        }
    }

    private static Unit onBlockPos(BlockPos pos, String reason) {
        NebulaRuntime.processCompletionCallbackSecondary(() -> LushlilacFeature.processBlockPos(pos, reason));
        return Unit.INSTANCE;
    }

    private static void resetPathFailureStreak() {
        tickCounterPrimary = 0;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        HuntingAntiStuck.INSTANCE.canHandleLabel(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()), this);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (SkyBlockMenuHelper.INSTANCE.getTextAlt() != null) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            return;
        }
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GALATEA || this.isPaused()) {
            return;
        }
        if (label == null) {
            RemoteRouteFetcher.INSTANCE.fetchRouteAsync(LUSHLILAC_ROUTE_ID, (Function1) str -> LushlilacFeature.onLabel((String) str));
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || HuntingAntiStuck.INSTANCE.isReady()) {
            return;
        }
        if (player.onGround() && player.getY() < 106.0) {
            NebulaChatLogger.logText(this.getMacroName(), "Swapping lobby: fell off the island");
            SkyblockMacroBase.swapLobbyWithDefaults(this, SkyBlockProfileTracker.Stage.HUB, null, null, 6, null);
            return;
        }
        if (blockPos == null) {
            selectNextBush();
        } else {
            tickActiveBush(player, blockPos);
        }
    }

    private void tickActiveBush(LocalPlayer player, BlockPos activeBush) {
        if (!LushlilacBushNavigator.isLoadedFloweringAzalea(activeBush)) {
            if (tickCounter > 0) {
                lushlilacs.applyDistance(1.0);
            } else {
                NebulaChatLogger.logText(this.getMacroName(), "Bush at " + activeBush + " was picked by someone else");
            }
            cache.put(activeBush, Unit.INSTANCE);
            this.clearRuntimeState();
            return;
        }
        if (tickCounter >= 5) {
            this.skipBush(activeBush, "it didn't take 5 clicks");
            return;
        }
        boolean canAimFromHere = !seenSet.contains(player.blockPosition().below())
            && ForagingAxeManager.invokeWithDefaults(ForagingAxeManager.INSTANCE, activeBush, player.getEyePosition(), 4.0, null, 8, null) != null;
        if (canAimFromHere) {
            aimAndClickBush(activeBush);
            return;
        }
        releaseAimAndClicking();
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            contextSecondary.reset();
        } else if (!enabled) {
            walkNearBush(activeBush);
        } else if (CooldownTimer.hasElapsedWithDefaults(contextSecondary, false, 1, null)) {
            this.skipBush(activeBush, "it can't be seen from where the walk ended");
        }
    }

    private void releaseAimAndClicking() {
        if (contextFallback != null) {
            contextFallback.processTarget();
            contextFallback = null;
        }
        consumerCallback.reset();
    }

    private void aimAndClickBush(BlockPos pos) {
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
        if (CooldownTimer.hasElapsedWithDefaults(contextSecondary, false, 1, null)) {
            seenSet.add(MinecraftAccessor.getPlayer().blockPosition().below());
            if (seenSet.size() >= 3) {
                this.skipBush(pos, "the crosshair couldn't get on it from " + seenSet.size() + " spots");
            } else {
                NebulaChatLogger.logText(this.getMacroName(), "The crosshair couldn't get on the bush at " + pos + ", moving");
                enabled = false;
            }
            return;
        }
        contextFallback = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new BlockAim(pos, 4.0, true),
            new AimSettings(this.getRotationDurationMultiplier().doubleValue()),
            false,
            4,
            null
        );
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        BlockHitResult blockHit = hitResult instanceof BlockHitResult bhr ? bhr : null;
        if (blockHit != null
            && blockHit.getType() == Type.BLOCK
            && Objects.equals(blockHit.getBlockPos(), pos)
            && HotbarSlotStack.INSTANCE.isState()) {
            if (consumerCallback.tickLeftClick()) {
                tickCounter++;
                contextSecondary.reset();
            }
        } else {
            consumerCallback.chargeAccumulator();
        }
    }

    private void selectNextBush() {
        BlockPos chosen = LushlilacBushNavigator.selectNearestAvailableBush(itemSet, cache);
        if (chosen == null) {
            return;
        }
        String[] teleportIds = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
        Integer slot = SkyBlockMenuHelper.INSTANCE.resolveCount(teleportIds);
        if (slot != null) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, slot.intValue(), INSTANCE.getMacroName(), null, 4, null);
        }
        NebulaChatLogger.logText(this.getMacroName(), "Picking the bush at " + chosen);
        blockPos = chosen;
        contextSecondary.reset();
    }

    private void walkNearBush(BlockPos pos) {
        BlockPos standPos = LushlilacBushNavigator.findWalkableStandSpot(pos, itemSet, seenSet);
        if (standPos == null) {
            this.skipBush(pos, "there's nowhere to stand near it that can be walked away from");
            return;
        }
        enabled = true;
        contextSecondary.reset();
        LushlilacBushNavigator.startBushWalkPath(
            standPos,
            pos,
            this.getTravelConfig(),
            LushlilacFeature::resetPathFailureStreak,
            reason -> LushlilacFeature.onBlockPos(pos, reason)
        );
    }

    private void executeNativeLabel(String payload) {
        Set<BlockPos> decodedBushes = LushlilacBushNavigator.decodeBushTable(payload);
        if (decodedBushes != null) {
            label = payload;
            itemSet = decodedBushes;
        }
    }

    private void skipBush(BlockPos pos, String reason) {
        NebulaChatLogger.logText(this.getMacroName(), "Skipping the bush at " + pos + ": " + reason);
        cache.put(pos, Unit.INSTANCE);
        this.clearRuntimeState();
    }

    @Override
    public boolean onEnable() {
        this.executeNativeLabel(RemoteRouteFetcher.INSTANCE.getCachedRoute(LUSHLILAC_ROUTE_ID));
        return true;
    }

    @Override
    public void onDisable() {
        this.resetTransientState();
        RemoteRouteFetcher.INSTANCE.cacheRoutePayload(LUSHLILAC_ROUTE_ID, label);
        label = null;
        itemSet = SetsKt.emptySet();
    }

    @Override
    public void resetTransientState() {
        HuntingAntiStuck.INSTANCE.resetState();
        this.clearRuntimeState();
        cache.invalidateAll();
        tickCounterPrimary = 0;
        HotbarSlotStack.INSTANCE.applyText(this.getMacroName());
    }

    @Override
    public void clearRuntimeState() {
        blockPos = null;
        enabled = false;
        seenSet.clear();
        tickCounter = 0;
        consumerCallback.reset();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        if (contextFallback != null) {
            contextFallback.processTarget();
            contextFallback = null;
        }
    }

    @Override
    public boolean onWarp() {
        this.resetTransientState();
        return true;
    }

    @Override
    public boolean onDisconnect() {
        this.resetTransientState();
        return true;
    }

    @Override
    public boolean onDeath() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void onReturned() { this.resetTransientState(); }

    @Override
    public void onSchedulerBreakStart() { this.resetTransientState(); }

    @Override
    public AreaRequirement getOverlayHud() { return contextPrimary; }

    @Override
    public KeybindSetting getToggleKeybind() { return context; }

    @Override
    public NamedSettingOption getTargetLocation() { return this.getDefaultValue(); }

    @Override
    public SettingCategory getSettingCategory() { return mainCategory; }

    @Override
    public List getFeatureSettings() { return items; }

    @Override
    public MacroTravelSettings getTravelConfig() { return macroTravel; }

    public IslandRoute getDefaultValue() { return defaultValue; }
    public final MacroStatsTracker.NamedEntry getLushlilacs() { return lushlilacs; }
    public final MacroStatsTracker.NamedEntry getWhispers() { return whispers; }
    private Number getRotationDurationMultiplier() { return (Number) rotationDurationMultiplierSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]); }
    private boolean getShowHud() { return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]); }

    public final String getLabel() {
        if (blockPos == null) {
            return "Waiting for bushes to regrow";
        }
        if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return "Walking to a bush";
        }
        return "Picking a bush";
    }

    public static final class ConsumerCallback implements Function1 {
        public static final ConsumerCallback INSTANCE = new ConsumerCallback();

        public final Boolean resolveFlagForPayload(Object obj) {
            return obj instanceof RemotePlayer;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlagForPayload(obj);
        }
    }

    @Serializable
    public static final class LazyValueArrayHolder {
        public static final Companion COMPANION = new Companion(null);
        public final List bushes;
        @JvmField
        public static final Lazy[] lazyValueArray;

        public final List getBushes() {
            return this.bushes;
        }

        @JvmStatic
        public static final void writeSelf(LazyValueArrayHolder holder, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
            Lazy[] lazys = lazyValueArray;
            compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy) lazys[0].getValue(), holder.bushes);
        }

        public LazyValueArrayHolder(int idx, List bushes2, SerializationConstructorMarker serializationMarker) {
            if (1 != (1 & idx)) {
                PluginExceptionsKt.throwMissingFieldException(idx, 1, Serializer.INSTANCE.getDescriptor());
            }
            super();
            this.bushes = bushes2;
        }

        public static final KSerializer encodePayload() {
            return new ArrayListSerializer(new ArrayListSerializer(IntSerializer.INSTANCE));
        }

        public static final Lazy[] getLazyValueArray() {
            return lazyValueArray;
        }

        static {
            Lazy[] lazys = new Lazy[]{LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, (Function0) LazyValueArrayHolder::encodePayload)};
            lazyValueArray = lazys;
        }

        @Deprecated(
            message = "This synthesized declaration should not be used directly",
            level = DeprecationLevel.HIDDEN
        )
        public static final class Serializer implements GeneratedSerializer {
            public static final Serializer INSTANCE = new Serializer();
            public static final SerialDescriptor DESCRIPTOR;

            public final void serializeTyped(Encoder encoder, LazyValueArrayHolder holder) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
                LazyValueArrayHolder.writeSelf(holder, compositeEncoder, serialDescriptor);
                compositeEncoder.endStructure(serialDescriptor);
            }

            public final LazyValueArrayHolder deserializeTyped(Decoder decoder) {
                SerialDescriptor serialDescriptor = DESCRIPTOR;
                boolean flag = true;
                byte sizeDp = 0;
                List list = null;
                CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
                Lazy[] lazyValueArray2 = LazyValueArrayHolder.getLazyValueArray();
                if (compositeDecoder.decodeSequentially()) {
                    list = (List) compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy) lazyValueArray2[0].getValue(), list);
                    sizeDp |= 1;
                } else {
                    while (flag) {
                        int idx = compositeDecoder.decodeElementIndex(serialDescriptor);
                        switch (idx) {
                            case -1 -> flag = false;
                            case 0 -> {
                                list = (List) compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy) lazyValueArray2[0].getValue(), list);
                                sizeDp |= 1;
                            }
                            default -> throw new UnknownFieldException(idx);
                        }
                    }
                }
                compositeDecoder.endStructure(serialDescriptor);
                return new LazyValueArrayHolder(sizeDp, list, null);
            }

            @Override
            public final SerialDescriptor getDescriptor() {
                return DESCRIPTOR;
            }

            @Override
            public final KSerializer[] childSerializers() {
                Lazy[] lazyValueArray2 = LazyValueArrayHolder.getLazyValueArray();
                return new KSerializer[]{(KSerializer) lazyValueArray2[0].getValue()};
            }

            @Override
            public void serialize(Encoder encoder, Object obj) {
                this.serializeTyped(encoder, (LazyValueArrayHolder) obj);
            }

            @Override
            public Object deserialize(Decoder decoder) {
                return this.deserializeTyped(decoder);
            }

            static {
                PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
                    "zip.nebula.client.modules.impl.foraging.macro.LushlilacMacro.Table", INSTANCE, 1
                );
                pluginGeneratedSerialDescriptor.addElement("bushes", false);
                DESCRIPTOR = pluginGeneratedSerialDescriptor;
            }
        }

        public static final class Companion {
            public Companion() {
            }

            public final KSerializer getKSerializer() {
                return Serializer.INSTANCE;
            }

            public Companion(DefaultConstructorMarker defaultMarker) {
                this();
            }
        }
    }

    public static final class LushlilacHudComposables {
        public static final LushlilacHudComposables INSTANCE = new LushlilacHudComposables();
        public static Function2 function = ComposableLambdaKt.composableLambdaInstance(
            -1049197627,
            false,
            (Function2) (composer, number) -> composeContent((Composer) composer, ((Number) number).intValue())
        );

        public final Function2 getFunction() {
            return function;
        }

        public static final Unit composeContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                LushlilacMacroHudView.renderSection(composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        public static final class LushlilacMacroHudView {
            public static final long TINT_COLOR = ForagingHudRenderer.LUSHLILAC_TINT_COLOR;

            @Composable
            @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
            public static final void renderSection(Composer composer, int idx) {
                ForagingHudRenderer.renderLushlilacSection(
                    composer,
                    idx,
                    LushlilacMacroHudView::getRatio,
                    LushlilacStatsSection.INSTANCE.getFunction(),
                    (c, changed) -> composeContent(idx, (Composer) c, ((Number) changed).intValue())
                );
            }

            public static final float getRatio() {
                return MacroHudComponents.getFactor(SkillXpTracker.CombatOption.Foraging);
            }

            public static final Unit composeContent(int idx, Composer composer, int changed) {
                renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
                return Unit.INSTANCE;
            }

            public static final class LushlilacStatsSection {
                public static final LushlilacStatsSection INSTANCE = new LushlilacStatsSection();
                public static Function3 function = ComposableLambdaKt.composableLambdaInstance(
                    960169800,
                    false,
                    (Function3) (col, composer, number) ->
                        composeContent((ColumnScope) col, (Composer) composer, ((Number) number).intValue())
                );

                public final Function3 getFunction() {
                    return function;
                }

                @Composable
                @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
                public static final Unit composeContent(ColumnScope columnScope, Composer composer, int idx) {
                    return ForagingHudRenderer.renderLushlilacStatsContent(columnScope, composer, idx);
                }
            }
        }
    }
}
