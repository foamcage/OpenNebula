package zip.nebula.client.feature.qol;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.Objects;
import java.util.function.Consumer;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.YieldKt;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.core.BehaviorTaskNode;
import zip.nebula.client.core.BehaviorTreeBlackboard;
import zip.nebula.client.core.BehaviorTreeBuilder;
import zip.nebula.client.core.BehaviorTreeStatus;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.foraging.BehaviorTreeConditionDsl;
import zip.nebula.client.feature.foraging.BehaviorTreeSelectorBuilder;
import zip.nebula.client.feature.qol.misc.BehaviorTreeQuestActions;
import zip.nebula.client.feature.qol.misc.BehaviorTreeSequenceBuilder;
import zip.nebula.client.feature.qol.misc.BehaviorTreeWarpActions;
import zip.nebula.client.feature.qol.misc.ForagingTutorialRunner;
import zip.nebula.client.feature.qol.misc.PhysicalTree;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.RouteActionBinder;
import zip.nebula.client.module.skills.ForagingModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.kotlin.ClientCoroutineScope;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class GalateaUnlockerFeature extends MacroBase implements FeatureBase {
    private static final int MIN_CPS = 4;
    private static final int MAX_CPS = 6;
    private static final int CLAIM_REWARD_SLOT = 22;
    private static final int DEFAULT_PRE_CLICK_DELAY_MS = 100;
    private static final int DEFAULT_POST_CLICK_DELAY_MS = 200;

    public static final GalateaUnlockerFeature INSTANCE = new GalateaUnlockerFeature();
    public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        INSTANCE.getParentModule().getConfigManager(),
        INSTANCE.getMacroName(),
        null,
        2,
        null
    );
    public static final KeybindSetting toggleGalateaUnlockerSetting;
    public static final IslandRoute islandRoute = new IslandRoute(
        "Galatea Unlocker Travel",
        SkyBlockProfileTracker.Stage.HUB,
        CollectionsKt.emptyList()
    );
    public static final AreaRequirement entry;
    public static final BehaviorTreeBlackboard ypakoc = new BehaviorTreeBlackboard();
    public static Job activeJob;
    public static final LogicalTree logicalTree;

    static {
        Key unboundKey = InputController.INSTANCE.getKeyFromCode(-1);
        toggleGalateaUnlockerSetting = FeatureBase.keybindSettingWithDefaults(
            INSTANCE,
            unboundKey,
            "Toggle Galatea Unlocker",
            null,
            (Function1) boolVal -> GalateaUnlockerFeature.resolveEnabled((Boolean) boolVal),
            (Function0) GalateaUnlockerFeature::shouldUnlockerReady,
            null,
            36,
            null
        );
        SkyBlockProfileTracker.Stage[] validStages = new SkyBlockProfileTracker.Stage[] {
            SkyBlockProfileTracker.Stage.HUB,
            SkyBlockProfileTracker.Stage.THE_PARK
        };
        entry = AreaRequirement.COMPANION.anyOf(validStages);
        logicalTree = buildUnlockLogicalTree(validStages);
    }

    public GalateaUnlockerFeature() {
        super("Galatea Unlocker", ForagingModule.INSTANCE, null, 0L, 12, null);
    }

    private static LogicalTree buildUnlockLogicalTree(SkyBlockProfileTracker.Stage[] validStages) {
        BehaviorTreeSequenceBuilder sequence = new BehaviorTreeSequenceBuilder();

        BehaviorTreeSelectorBuilder warpSelector = new BehaviorTreeSelectorBuilder();
        BehaviorTreeWarpActions.updateEntryExtra(warpSelector, validStages);
        BehaviorTreeWarpActions.applyWithDefaults(warpSelector, SkyBlockProfileTracker.Stage.HUB, 0L, 0L, 6, null);
        sequence.appendChildNode(warpSelector.buildSelector());

        BehaviorTreeQuestActions.applyWithDefaults(sequence, 0L, 1, null);

        BehaviorTreeSelectorBuilder claimRewardSelector = new BehaviorTreeSelectorBuilder();
        MenuClickActionBuilder.applyWithDefaults(
            claimRewardSelector,
            "Claim Reward",
            CLAIM_REWARD_SLOT,
            null,
            true,
            0L,
            0L,
            52,
            null
        );
        BehaviorTreeConditionDsl.addCondition(claimRewardSelector, new AsyncTask(null));
        sequence.appendChildNode(claimRewardSelector.buildSelector());

        appendTutorialQuestSelector(sequence, "Foraging Tutorial", 3, ForagingTutorialRunner.INSTANCE::setEntry);
        appendTutorialQuestSelector(sequence, "Into the Woods", 6, ForagingTutorialRunner.INSTANCE::setEntryExtended);
        appendTutorialQuestSelector(sequence, "A Helping Hand", 4, ForagingTutorialRunner.INSTANCE::setEntryAlt);
        appendTutorialQuestSelector(sequence, "The Campfire Cult", 7, ForagingTutorialRunner.INSTANCE::setEntryExtra);
        appendTutorialQuestSelector(sequence, "The Rebuild", 5, ForagingTutorialRunner.INSTANCE::setEntrySecondary);
        ForagingTutorialRunner.INSTANCE.setEntryAuxiliary(sequence);
        return TreeFactory.resolveLogicalTree(sequence.getBehaviorSequence());
    }

    private static void appendTutorialQuestSelector(
        BehaviorTreeSequenceBuilder sequence,
        String questTitle,
        int questStage,
        Consumer<BehaviorTreeSelectorBuilder> runnerRegistrar
    ) {
        BehaviorTreeSelectorBuilder selector = new BehaviorTreeSelectorBuilder();
        BehaviorTreeQuestActions.updateEntry(selector, questTitle, questStage);
        runnerRegistrar.accept(selector);
        sequence.appendChildNode(selector.buildSelector());
    }

    private void updateLogicalTree() {
        PhysicalTree physicalTree = logicalTree.resolvePhysicalTree(ypakoc);
        NebulaChatLogger.processText(this.getMacroName(), "Starting Galatea Unlocker...");
        activeJob = CoroutineUtils.launch(
            ClientCoroutineScope.getCLIENT_SCOPE(),
            new SuccessfullyUnlockedTask(physicalTree, null)
        );
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return entry;
    }

    public static final Unit resolveEnabled(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    @Override
    public void onDisable() {
        if (activeJob != null) {
            activeJob.cancel(null);
        }
        activeJob = null;
        ypakoc.clear();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleGalateaUnlockerSetting;
    }

    @Override
    public boolean onEnable() {
        ypakoc.put("clickHandler", new InputController.CpsClicker(MIN_CPS, MAX_CPS));
        this.updateLogicalTree();
        return true;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return this.getIslandRoute();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return mainCategory;
    }

    public static final boolean shouldUnlockerReady() {
        return !NebulaClient.INSTANCE.isDevUser();
    }

    public IslandRoute getIslandRoute() {
        return islandRoute;
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;

        public AsyncTask(Continuation continuation) {
            super(2, continuation);
        }

        public final Object invokeCoroutine(BehaviorTreeBlackboard blackboard, Continuation continuation) {
            return ((AsyncTask) this.create(blackboard, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            if (this.label != 0) {
                throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            ResultKt.throwOnFailure(obj);
            return Boolean.TRUE;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((BehaviorTreeBlackboard) obj, (Continuation) obj2);
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new AsyncTask(continuation);
        }
    }

    public static final class SuccessfullyUnlockedTask extends SuspendLambda implements Function2<Object, Object, Object> {
        public int label;
        public final PhysicalTree physicalTree;

        public SuccessfullyUnlockedTask(PhysicalTree physicalTree, Continuation continuation) {
            super(2, continuation);
            this.physicalTree = physicalTree;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0, 2, 3 -> ResultKt.throwOnFailure(obj);
                case 1 -> {
                    ResultKt.throwOnFailure(obj);
                    BehaviorTreeStatus resumedStatus = (BehaviorTreeStatus) obj;
                    if (resumedStatus == BehaviorTreeStatus.SUCCESS) {
                        return finishUnlock();
                    }
                    this.label = resumedStatus == BehaviorTreeStatus.FAILURE ? 2 : 3;
                    if (YieldKt.yield(this) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                }
                default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            while (true) {
                this.label = 1;
                Object stepResult = this.physicalTree.executeAsync(this);
                if (stepResult == coroutineSuspended) {
                    return coroutineSuspended;
                }
                switch ((BehaviorTreeStatus) stepResult) {
                    case SUCCESS -> {
                        return finishUnlock();
                    }
                    case FAILURE -> {
                        this.label = 2;
                        if (YieldKt.yield(this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    case RUNNING -> {
                        this.label = 3;
                        if (YieldKt.yield(this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    default -> throw new NoWhenBranchMatchedException();
                }
            }
        }

        private static Unit finishUnlock() {
            NebulaChatLogger.processText(GalateaUnlockerFeature.INSTANCE.getMacroName(), "Successfully unlocked Galatea!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(
                GalateaUnlockerFeature.INSTANCE,
                MacroLifecycleManager.Mode.AUTOMATION
            );
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new SuccessfullyUnlockedTask(this.physicalTree, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((SuccessfullyUnlockedTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class TreeFactory {
        private TreeFactory() {
        }

        public static final LogicalTree resolveLogicalTree(BehaviorTaskNode rootNode) {
            return new LogicalTree(rootNode);
        }
    }

    public static final class MenuClickActionBuilder {
        private MenuClickActionBuilder() {
        }

        public static final void updateEntry(
            BehaviorTreeBuilder builder,
            String expectedTitle,
            MenuSlotSelector slotSelector,
            ContainerInput containerInput,
            boolean keepOpen,
            long preClickDelay,
            long postClickDelay
        ) {
            RouteActionBinder.bindAction(
                builder,
                new MenuClickActionBuilder.AsyncTask(
                    expectedTitle,
                    slotSelector,
                    preClickDelay,
                    containerInput,
                    keepOpen,
                    postClickDelay,
                    null
                )
            );
        }

        public static void applyWithDefaults(
            BehaviorTreeBuilder builder,
            String expectedTitle,
            int slotIndex,
            ContainerInput containerInput,
            boolean keepOpen,
            long preClickDelay,
            long postClickDelay,
            int mask,
            Object superCallMarker
        ) {
            ContainerInput resolvedInput = (mask & 4) != 0 ? ContainerInput.PICKUP : containerInput;
            boolean resolvedKeepOpen = (mask & 8) == 0 && keepOpen;
            long resolvedPreDelay = (mask & 16) != 0
                ? DurationKt.toDuration(DEFAULT_PRE_CLICK_DELAY_MS, DurationUnit.MILLISECONDS)
                : preClickDelay;
            long resolvedPostDelay = (mask & 32) != 0
                ? DurationKt.toDuration(DEFAULT_POST_CLICK_DELAY_MS, DurationUnit.MILLISECONDS)
                : postClickDelay;
            updateEntryAlt(builder, expectedTitle, slotIndex, resolvedInput, resolvedKeepOpen, resolvedPreDelay, resolvedPostDelay);
        }

        public static final void updateEntryAlt(
            BehaviorTreeBuilder builder,
            String expectedTitle,
            int slotIndex,
            ContainerInput containerInput,
            boolean keepOpen,
            long preClickDelay,
            long postClickDelay
        ) {
            updateEntry(
                builder,
                expectedTitle,
                new MenuSlotSelector.ByIndex(slotIndex),
                containerInput,
                keepOpen,
                preClickDelay,
                postClickDelay
            );
        }

        public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
            public Object state;
            public Object secondaryState;
            public Object altState;
            public int count;
            public int label;
            public final String text;
            public final MenuSlotSelector menuSlotSelector;
            public final long timestamp;
            public final ContainerInput containerInput;
            public final boolean enabled;
            public final long secondaryTimestamp;

            public AsyncTask(
                String text,
                MenuSlotSelector menuSlotSelector,
                long timestamp,
                ContainerInput containerInput,
                boolean enabled,
                long secondaryTimestamp,
                Continuation continuation
            ) {
                super(2, continuation);
                this.text = text;
                this.menuSlotSelector = menuSlotSelector;
                this.timestamp = timestamp;
                this.containerInput = containerInput;
                this.enabled = enabled;
                this.secondaryTimestamp = secondaryTimestamp;
            }

            public final Object invokeCoroutine(BehaviorTreeBlackboard blackboard, Continuation continuation) {
                return ((MenuClickActionBuilder.AsyncTask) this.create(blackboard, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public final Object invokeSuspend(Object obj) {
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Screen screen;
                AbstractContainerMenu containerMenu;
                String title;
                int slotIndex;
                switch (this.label) {
                    case 0 -> {
                        ResultKt.throwOnFailure(obj);
                        screen = MinecraftAccessor.getInstance().gui.screen();
                        if (!(screen instanceof ContainerScreen containerScreen)) {
                            return BehaviorTreeStatus.FAILURE;
                        }
                        containerMenu = MinecraftAccessor.getPlayer().containerMenu;
                        title = StringsKt.trim(
                            NebulaRuntime.parseTextSecondary(containerScreen.getTitle().getString())
                        ).toString();
                        if (!Objects.equals(title, this.text)) {
                            return BehaviorTreeStatus.FAILURE;
                        }
                        Integer resolvedSlot = this.menuSlotSelector.resolveSlotIndex(containerMenu);
                        if (resolvedSlot == null) {
                            return BehaviorTreeStatus.FAILURE;
                        }
                        slotIndex = resolvedSlot;
                        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                        this.state = SpillingKt.nullOutSpilledVariable(screen);
                        this.secondaryState = containerMenu;
                        this.altState = SpillingKt.nullOutSpilledVariable(title);
                        this.count = slotIndex;
                        this.label = 1;
                        if (KotlinStdlib.delayDuration(this.timestamp, this) == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                    }
                    case 1 -> {
                        slotIndex = this.count;
                        title = (String) this.altState;
                        containerMenu = (AbstractContainerMenu) this.secondaryState;
                        screen = (Screen) this.state;
                        ResultKt.throwOnFailure(obj);
                    }
                    case 2 -> {
                        ResultKt.throwOnFailure(obj);
                        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                        return BehaviorTreeStatus.SUCCESS;
                    }
                    default -> throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }

                MinecraftAccessor.getInstance().gameMode.handleContainerInput(
                    containerMenu.containerId,
                    slotIndex,
                    0,
                    this.containerInput,
                    MinecraftAccessor.getPlayer()
                );
                if (this.enabled) {
                    return BehaviorTreeStatus.SUCCESS;
                }
                this.state = SpillingKt.nullOutSpilledVariable(screen);
                this.secondaryState = SpillingKt.nullOutSpilledVariable(containerMenu);
                this.altState = SpillingKt.nullOutSpilledVariable(title);
                this.count = slotIndex;
                this.label = 2;
                if (KotlinStdlib.delayDuration(this.secondaryTimestamp, this) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                return BehaviorTreeStatus.SUCCESS;
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeCoroutine((BehaviorTreeBlackboard) obj, (Continuation) obj2);
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                return new MenuClickActionBuilder.AsyncTask(
                    this.text,
                    this.menuSlotSelector,
                    this.timestamp,
                    this.containerInput,
                    this.enabled,
                    this.secondaryTimestamp,
                    continuation
                );
            }
        }
    }

    public record LogicalTree(BehaviorTaskNode rootNode) {
        public static final int count = BehaviorTaskNode.COMPOSE_STABILITY;

        public PhysicalTree resolvePhysicalTree(BehaviorTreeBlackboard blackboard) {
            return new PhysicalTree(this.rootNode.createExecutor(blackboard));
        }
    }

    public interface MenuSlotSelector {
        Integer resolveSlotIndex(AbstractContainerMenu containerMenu);

        record ByIndex(int index) implements MenuSlotSelector {
            @Override
            public Integer resolveSlotIndex(AbstractContainerMenu containerMenu) {
                return this.index;
            }
        }
    }
}
