package zip.nebula.client.feature.dungeonsolvers.terminal;

import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.unit.Density;
import com.mojang.blaze3d.platform.Window;
import java.util.ArrayList;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class TerminalOverlayState {
    public static final TerminalOverlayState INSTANCE = new TerminalOverlayState();
    public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(null);
    public static long lastTimestamp = -1L;
    public static List items = CollectionsKt.emptyList();

    public final void handleTerminalSession(TerminalStateTracker terminalStateTracker, int mouseX, int mouseY) {
        TerminalSolution terminalSolution = TerminalSolverFeature.INSTANCE.resolveTerminalSolution(terminalStateTracker);
        if (!terminalSolution.isValid()) {
            this.updateOverlayState();
            return;
        }

        TerminalLayoutCalculator.Layout layout = TerminalLayoutCalculator.INSTANCE.resolveLayout(terminalStateTracker, terminalSolution);
        Integer hoveredSlot = findHoveredSlot(layout, mouseX, mouseY);
        items = TerminalSolverFeature.INSTANCE.getItems();
        lastTimestamp = terminalStateTracker.getOpenedAtMs();

        String title = formatOverlayTitle(terminalStateTracker);
        List<TerminalCompactCell> cells = buildCompactCells(layout, terminalStateTracker, terminalSolution);
        this.handleTerminalCompactView(new TerminalCompactView(layout, title, cells, hoveredSlot));
    }

    private static Integer findHoveredSlot(TerminalLayoutCalculator.Layout layout, int mouseX, int mouseY) {
        double localX = layout.getTransform().toLocalX(mouseX);
        double localY = layout.getTransform().toLocalY(mouseY);
        for (Object item : layout.getCells()) {
            TerminalRect rect = (TerminalRect) item;
            if (rect.isDistance(localX, localY)) {
                return rect.getSlot();
            }
        }
        return null;
    }

    private static String formatOverlayTitle(TerminalStateTracker tracker) {
        String rawTitle = tracker.getServerBoard().getTitle();
        return switch (tracker.getTerminalType()) {
            case STARTS_WITH -> "Starts with " + StringsKt.removeSuffix(KotlinStdlib.substringAfter(rawTitle, ": ", null, 2), "?");
            case COLORS -> StringsKt.removeSuffix(StringsKt.removePrefix(rawTitle, "Select all the "), " items!");
            default -> tracker.getTerminalType().getLabel();
        };
    }

    private static List<TerminalCompactCell> buildCompactCells(
        TerminalLayoutCalculator.Layout layout,
        TerminalStateTracker tracker,
        TerminalSolution solution
    ) {
        Iterable rawCells = layout.getCells();
        List<TerminalCompactCell> result = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(rawCells, 10));
        boolean hideItems = TerminalSolverFeature.INSTANCE.getHideItems();
        boolean hideCompleted = TerminalSolverFeature.INSTANCE.getHideCompleted();
        boolean isMelody = tracker.getTerminalType() == FloorSevenTerminalType.MELODY;

        for (Object item : rawCells) {
            TerminalRect rect = (TerminalRect) item;
            int slot = rect.getSlot();
            boolean showItem = !hideItems && (!hideCompleted || solution.getClicks().containsKey(slot) || isMelody);
            result.add(
                new TerminalCompactCell(
                    rect,
                    TerminalRenderHelper.INSTANCE.resolveTerminalSessionAlt(tracker, solution, slot),
                    TerminalRenderHelper.INSTANCE.formatText(tracker, solution, slot),
                    showItem
                )
            );
        }
        return result;
    }

    public static final TerminalCompactView resolveTerminalCompactView(TerminalOverlayState terminalOverlayState) {
        return terminalOverlayState.resolveTerminalCompactView();
    }

    private void handleTerminalCompactView(TerminalCompactView terminalCompactView) {
        mutableState.setValue(terminalCompactView);
    }

    public final boolean hasOverlayState() {
        if (this.resolveTerminalCompactView() == null || TerminalSolverFeature.INSTANCE.getDisplay() != 1) {
            return false;
        }
        TerminalStateTracker terminalSession = TerminalSolverFeature.INSTANCE.getTerminalSession();
        return terminalSession != null && terminalSession.getOpenedAtMs() == lastTimestamp;
    }

    public final void handleGuiGraphicsExtractor(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        TerminalCompactView compactView = this.resolveTerminalCompactView();
        if (compactView == null || !INSTANCE.hasOverlayState()) {
            return;
        }

        Window window = MinecraftAccessor.getInstance().getWindow();
        Density density = ComposeTextUnitReflectBridge.DensityKt_Density$default(
            (float) window.getGuiScale() * compactView.getLayout().getTransform().getScale(),
            0.0F,
            2,
            null
        );
        ComposeGuiBridge.valueWithDefaults(
            graphics,
            INSTANCE,
            0.0F,
            0.0F,
            (float) window.getGuiScaledWidth(),
            (float) window.getGuiScaledHeight(),
            density,
            false,
            TerminalCompactSlotContent.INSTANCE.getCurrentComposableContent(),
            64,
            null
        );

        ItemStack hoveredStack = findHoveredItemStack(compactView);
        if (!TerminalSolverFeature.INSTANCE.getHideTooltips() && hoveredStack != null && !hoveredStack.isEmpty()) {
            graphics.setTooltipForNextFrame(MinecraftAccessor.getInstance().font, hoveredStack, mouseX, mouseY);
        }
        graphics.extractDeferredElements(mouseX, mouseY, delta);
    }

    private static ItemStack findHoveredItemStack(TerminalCompactView compactView) {
        Integer hoveredSlot = compactView.getHoveredSlot();
        if (hoveredSlot == null) {
            return null;
        }
        for (Object obj : compactView.getCells()) {
            TerminalCompactCell cell = (TerminalCompactCell) obj;
            if (cell.getRect().getSlot() == hoveredSlot && cell.isShowItem()) {
                return (ItemStack) CollectionsKt.getOrNull(items, cell.getRect().getSlot());
            }
        }
        return null;
    }

    private TerminalCompactView resolveTerminalCompactView() {
        State state = mutableState;
        return (TerminalCompactView) state.getValue();
    }

    public final void updateOverlayState() {
        this.handleTerminalCompactView(null);
        items = CollectionsKt.emptyList();
        lastTimestamp = -1L;
    }

    public static final List getItems() {
        return items;
    }

    public static final class TerminalCompactSlotContent {
        public static final TerminalCompactSlotContent INSTANCE = new TerminalCompactSlotContent();
        public static Function4 composableContent = ComposableLambdaKt.composableLambdaInstance(
            -1310472073,
            false,
            (Function4) (number, modifier, composer, number2) -> TerminalCompactSlotContent.renderSlotContent(
                ((Number) number).intValue(),
                (Modifier) modifier,
                (Composer) composer,
                KotlinReflectBridge.unboxInt(number2)
            )
        );
        public static Function2 activeComposableContent = ComposableLambdaKt.composableLambdaInstance(
            -291463371,
            false,
            (Function2) (composer, number) -> TerminalCompactSlotContent.renderSlotContent(
                (Composer) composer,
                ((Number) number).intValue()
            )
        );
        public static Function2 currentComposableContent = ComposableLambdaKt.composableLambdaInstance(
            1353606713,
            false,
            (Function2) (composer, number) -> TerminalCompactSlotContent.renderSlotContentNow(
                (Composer) composer,
                ((Number) number).intValue()
            )
        );

        public final Function2 getCurrentComposableContent() {
            return currentComposableContent;
        }

        public static final ItemStack resolveItemStack(int idx) {
            ItemStack stack = (ItemStack) CollectionsKt.getOrNull(TerminalOverlayState.getItems(), idx);
            return stack != null ? stack : ItemStack.EMPTY;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderSlotContent(int idx, Modifier modifier, Composer composer, int changed) {
            int dirty = changed;
            if ((changed & 6) == 0) {
                dirty = changed | (composer.changed(idx) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                dirty |= composer.changed(modifier) ? 32 : 16;
            }

            if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
                boolean slotChanged = (dirty & 14) == 4;
                Object remembered = composer.rememberedValue();
                Function0 itemProvider;
                if (!slotChanged && remembered != Composer.Companion.getEmpty()) {
                    itemProvider = (Function0) remembered;
                } else {
                    Function0 action = () -> TerminalCompactSlotContent.resolveItemStack(idx);
                    composer.updateRememberedValue(action);
                    itemProvider = action;
                }
                BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(modifier, false, false, null, itemProvider, 7, null), composer, 0);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderSlotContent(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                TerminalCompactView compactView = TerminalOverlayState.resolveTerminalCompactView(TerminalOverlayState.INSTANCE);
                if (compactView == null) {
                    composer.startReplaceGroup(1438617804);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1438617805);
                    TerminalCompactOverlayUi.renderCompactOverlay(
                        compactView,
                        composableContent,
                        composer,
                        48 | TerminalCompactView.COUNTER
                    );
                    composer.endReplaceGroup();
                }
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit renderSlotContentNow(Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                NebulaTheme.provideTheme(null, null, null, activeComposableContent, composer, 3072, 7);
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }
}
