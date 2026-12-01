package zip.nebula.client.ui.hud.layout;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.geometry.Offset;
import androidx.compose.ui.geometry.Rect;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.ui.widget.core.AlignmentAnchor;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
public final class HudEditorState {

    public static final HudEditorState INSTANCE = new HudEditorState();

    public static final MutableState selectedElementState = ComposeStateUtils.mutableStateOf(null);

    public static final MutableState verticalSnapGuidesState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());

    public static final MutableState horizontalSnapGuidesState = ComposeStateUtils.mutableStateOf(CollectionsKt.emptyList());

    public static final MutableState draggingElementState = ComposeStateUtils.mutableStateOf(null);

    public static final MutableState snapEnabledState = ComposeStateUtils.mutableStateOf(true);

    public static final MutableState guidesVisibleState = ComposeStateUtils.mutableStateOf(true);

    public static Rect inspectorPanelBounds;

    public static final MutableState inspectorVisibleState = ComposeStateUtils.mutableStateOf(false);

    public static final MutableIntState layoutRevisionState = SnapshotIntStateKt.mutableIntStateOf(0);

    public static float snapThresholdPx = 6.0F;

    public static float snapSpacingPx = 2.0F;

    public static final ArrayDeque undoStack = new ArrayDeque();

    public static long lastScrollScaleTimeMs;

    public static Rect dragStartBounds = Rect.Companion.getZero();

    public static HudLayout dragStartTransform;

    public static long accumulatedDragDelta = ComposeUnits.offsetZero();

    public final HudPanelEntry getSelectedElement() {
        androidx.compose.runtime.State state = selectedElementState;
        return (HudPanelEntry) state.getValue();
    }

    private void setSelectedElementState(HudPanelEntry hudPanelEntry) {
        MutableState state = selectedElementState;
        state.setValue(hudPanelEntry);
    }

    public final List getVerticalSnapGuides() {
        androidx.compose.runtime.State state = verticalSnapGuidesState;
        return (List) state.getValue();
    }

    private void setVerticalSnapGuides(List list) {
        MutableState state = verticalSnapGuidesState;
        state.setValue(list);
    }

    public final List getHorizontalSnapGuides() {
        androidx.compose.runtime.State state = horizontalSnapGuidesState;
        return (List) state.getValue();
    }

    private void setHorizontalSnapGuides(List list) {
        MutableState state = horizontalSnapGuidesState;
        state.setValue(list);
    }

    public final HudPanelEntry getDraggingElement() {
        androidx.compose.runtime.State state = draggingElementState;
        return (HudPanelEntry) state.getValue();
    }

    private void setDraggingElement(HudPanelEntry hudPanelEntry) {
        MutableState state = draggingElementState;
        state.setValue(hudPanelEntry);
    }

    public final boolean isSnapEnabled() {
        androidx.compose.runtime.State state = snapEnabledState;
        return (Boolean) state.getValue();
    }

    public final void setSnapEnabled(boolean flag) {
        MutableState state = snapEnabledState;
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public final boolean isGuidesVisible() {
        androidx.compose.runtime.State state = guidesVisibleState;
        return (Boolean) state.getValue();
    }

    public final void setGuidesVisible(boolean flag) {
        MutableState state = guidesVisibleState;
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public final void setInspectorPanelBounds(Rect rect) {
        inspectorPanelBounds = rect;
    }

    public final boolean isOverInspectorPanel(long longVal) {
        return (inspectorPanelBounds != null) && (ComposeUnits.rectContains(inspectorPanelBounds, longVal));
    }

    public final boolean isInspectorVisible() {
        androidx.compose.runtime.State state = inspectorVisibleState;
        return (Boolean) state.getValue();
    }

    public final void setInspectorVisible(boolean flag) {
        MutableState state = inspectorVisibleState;
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public final int getLayoutRevision() {
        IntState intState = layoutRevisionState;
        return intState.getIntValue();
    }

    private void setLayoutRevision(int idx) {
        MutableIntState intState = layoutRevisionState;
        intState.setIntValue(idx);
    }

    public final void setSnapThresholdPx(float floatVal) {
        snapThresholdPx = floatVal;
    }

    public final void setSnapSpacingPx(float floatVal) {
        snapSpacingPx = floatVal;
    }

    public final void resetEditorSession() {
        this.setSelectedElementState(null);
        undoStack.clear();
        this.clearDragAndGuides();
    }

    public final void selectElement(HudPanelEntry hudPanelEntry) {
        this.setSelectedElementState(hudPanelEntry);
        if (hudPanelEntry != null) {
            hudPanelEntry.applyEnabled(false);
            HudLayoutRegistry.INSTANCE.applyHudPanel(hudPanelEntry);
        }
    }

    public final void bumpLayoutRevision() {
        int layoutRevision = this.getLayoutRevision();
        this.setLayoutRevision(layoutRevision + 1);
    }

    public final List getVisibleElementsSorted() {
        Iterable observableList = HudLayoutRegistry.INSTANCE.getObservableList();
        Collection list = new ArrayList();
        for (Object item : observableList) {
            HudPanelEntry hudPanelEntry = (HudPanelEntry) item;
            if (HudLayoutRegistry.INSTANCE.isHudPanel(hudPanelEntry)) {
                list.add(item);
            }
        }
        return CollectionsKt.sortedWith((List) list, HudLayoutRegistry.INSTANCE.getENTRY_COMPARATOR());
    }

    public final void handleElementTap(HudPanelEntry hudPanelEntry, long longVal) {
        boolean flag = false;
        if (!this.isAltKeyHeld()) {
            this.selectElement(hudPanelEntry);
        } else {
            Rect rect = HudLayoutRegistry.INSTANCE.resolveBoundsRect(hudPanelEntry);
            if (rect == null) {
                this.selectElement(hudPanelEntry);
            } else {
                Rect rect2 = rect;
                long val = ComposeUnits.offsetPlus(ComposeTextUnitReflectBridge.Rect_getTopLeft_F1C5BW0(rect2), longVal);
                Iterable observableList = HudLayoutRegistry.INSTANCE.getObservableList();
                Collection list = new ArrayList();
                for (Object item : observableList) {
                    label39: {
                        HudPanelEntry hudPanelEntry2 = (HudPanelEntry) item;
                        if (HudLayoutRegistry.INSTANCE.isHudPanel(hudPanelEntry2)) {
                            rect = HudLayoutRegistry.INSTANCE.resolveBoundsRect(hudPanelEntry2);
                            if ((rect != null) && (ComposeUnits.rectContains(rect, val))) {
                                flag = true;
                                break label39;
                            }
                        }
                        flag = false;
                    }
                    if (flag) {
                        list.add(item);
                    }
                }
                observableList = (List) list;
                List list2 = CollectionsKt.sortedWith(observableList, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         HudPanelEntry cmpHudPanelEntry = (HudPanelEntry)_cmpA1;
         Comparable cmpCount = cmpHudPanelEntry.getCount();
         cmpHudPanelEntry = (HudPanelEntry)_cmpB1;
         Comparable cmpComparable = cmpCount;
         return ComparisonsKt.compareValues(cmpComparable, cmpHudPanelEntry.getCount());
      }));
                HudPanelEntry hudPanelEntry3 = (HudPanelEntry) CollectionsKt.firstOrNull(list2);
                if (hudPanelEntry3 == null) {
                    hudPanelEntry3 = hudPanelEntry;
                }
                this.selectElement(hudPanelEntry3);
            }
        }
    }

    public final void cycleSelection(boolean flag) {
        List visibleElementsSorted = this.getVisibleElementsSorted();
        if (!visibleElementsSorted.isEmpty()) {
            int idx = CollectionsKt.indexOf(visibleElementsSorted, this.getSelectedElement());
            HudPanelEntry hudPanelEntry = idx == -1 ? (flag ? (HudPanelEntry) CollectionsKt.last(visibleElementsSorted) : (HudPanelEntry) CollectionsKt.first(visibleElementsSorted)) : (flag ? (HudPanelEntry) visibleElementsSorted.get((idx - 1 + visibleElementsSorted.size()) % visibleElementsSorted.size()) : (HudPanelEntry) visibleElementsSorted.get((idx + 1) % visibleElementsSorted.size()));
            this.selectElement(hudPanelEntry);
        }
    }

    private boolean beginTransform(HudPanelEntry hudPanelEntry) {
        Rect rect = HudLayoutRegistry.INSTANCE.resolveBoundsRect(hudPanelEntry);
        if (rect == null) {
            return false;
        } else {
            Rect rect2 = rect;
            this.selectElement(hudPanelEntry);
            this.pushUndoSnapshot(hudPanelEntry);
            this.setDraggingElement(hudPanelEntry);
            dragStartBounds = rect2;
            dragStartTransform = hudPanelEntry.getState();
            accumulatedDragDelta = ComposeUnits.offsetZero();
            return true;
        }
    }

    public final void endTransform() {
        this.clearDragAndGuides();
    }

    private void clearDragAndGuides() {
        this.setDraggingElement(null);
        this.setVerticalSnapGuides(CollectionsKt.emptyList());
        this.setHorizontalSnapGuides(CollectionsKt.emptyList());
    }

    public final void beginDrag(HudPanelEntry hudPanelEntry) {
        this.beginTransform(hudPanelEntry);
    }

    public final void updateDrag(HudPanelEntry hudPanelEntry, long longVal) {
        if (Objects.equals(this.getDraggingElement(), hudPanelEntry)) {
            accumulatedDragDelta = ComposeUnits.offsetPlus(accumulatedDragDelta, longVal);
            Rect rect = ComposeTextUnitReflectBridge.Rect_translate_k_4lQ0M(dragStartBounds, accumulatedDragDelta);
            SnapResult snapResult = computeSnapResultDefault(this, hudPanelEntry, rect, null, null, 12, null);
            long timestamp = hudPanelEntry.getTimestamp();
            hudPanelEntry.updateState(HudLayoutRegistry.INSTANCE.resolveTimestamp(ComposeUnits.offsetPlus(ComposeTextUnitReflectBridge.Rect_getTopLeft_F1C5BW0(rect), snapResult.getTimestamp()), timestamp, hudPanelEntry.getState()));
        }
    }

    public final void beginCornerScale(HudPanelEntry hudPanelEntry) {
        this.beginTransform(hudPanelEntry);
    }

    public final void updateCornerScale(HudPanelEntry hudPanelEntry, long longVal) {
        if (Objects.equals(this.getDraggingElement(), hudPanelEntry)) {
            if (dragStartTransform != null) {
                HudLayout hudLayout = dragStartTransform;
                accumulatedDragDelta = ComposeUnits.offsetPlus(accumulatedDragDelta, longVal);
                Rect rect = dragStartBounds;
                float amount = RangesKt.coerceAtLeast(rect.getRight() - rect.getLeft(), 1.0F);
                Rect rect2 = dragStartBounds;
                float amount2 = RangesKt.coerceAtLeast(rect2.getBottom() - rect2.getTop(), 1.0F);
                long val = accumulatedDragDelta;
                int idx = (int) (val >> 32);
                int index = 0;
                float amount3 = RangesKt.coerceAtLeast(amount + Float.intBitsToFloat(idx), 1.0F);
                long val2 = accumulatedDragDelta;
                index = (int) (val2 & 4294967295L);
                int index2 = 0;
                float amount4 = RangesKt.coerceAtLeast(amount2 + Float.intBitsToFloat(index), 1.0F);
                float amount5 = (float) Math.sqrt((double) (amount3 * amount3 + amount4 * amount4)) / (float) Math.sqrt((double) (amount * amount + amount2 * amount2));
                long val3 = ComposeTextUnitReflectBridge.Rect_getTopLeft_F1C5BW0(dragStartBounds);
                float amount6 = amount * amount5;
                float amount7 = amount2 * amount5;
                index2 = 0;
                long val4 = (long) Float.floatToRawIntBits(amount6);
                long val5 = (long) Float.floatToRawIntBits(amount7);
                Rect rect3 = ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(val3, ComposeUnits.sizeRaw(val4 << 32 | val5 & 4294967295L));
                SnapResult snapResult = this.computeSnapResult(hudPanelEntry, rect3, SetsKt.setOf(AlignmentAnchor.End), SetsKt.setOf(AlignmentAnchor.End));
                long timestamp = snapResult.getTimestamp();
                int index3 = (int) (timestamp >> 32);
                if (Float.intBitsToFloat(index3) != 0.0F) {
                    float amount8 = rect3.getRight() - rect3.getLeft();
                    long timestamp2 = snapResult.getTimestamp();
                    index3 = (int) (timestamp2 >> 32);
                    amount5 = (amount8 + Float.intBitsToFloat(index3)) / amount;
                } else {
                    long timestamp3 = snapResult.getTimestamp();
                    index3 = (int) (timestamp3 & 4294967295L);
                    if (Float.intBitsToFloat(index3) != 0.0F) {
                        float amount9 = rect3.getBottom() - rect3.getTop();
                        long timestamp4 = snapResult.getTimestamp();
                        index3 = (int) (timestamp4 & 4294967295L);
                        amount5 = (amount9 + Float.intBitsToFloat(index3)) / amount2;
                    }
                }
                amount7 = HudLayoutRegistry.INSTANCE.resolveFactor(hudLayout.getScale() * amount5);
                float amount10 = amount7 / hudLayout.getScale();
                index2 = MathKt.roundToInt(amount * amount10);
                int index4 = MathKt.roundToInt(amount2 * amount10);
                long val6 = ComposeUnits.intSize((long) index2 << 32 | (long) index4 & 4294967295L);
                hudPanelEntry.updateState(HudLayoutRegistry.INSTANCE.resolveTimestamp(ComposeTextUnitReflectBridge.Rect_getTopLeft_F1C5BW0(dragStartBounds), val6, HudLayout.copyWithDefaults(hudLayout, 0.0F, 0.0F, 0.0F, 0.0F, amount7, 0.0F, 0.0F, 111, null)));
            }
        }
    }

    public final void beginEdgeResize(HudPanelEntry hudPanelEntry) {
        this.beginTransform(hudPanelEntry);
    }

    public final void updateEdgeResize(HudPanelEntry hudPanelEntry, long longVal, AlignmentAnchor alignmentAnchor, AlignmentAnchor alignmentAnchor2) {
        if (Objects.equals(this.getDraggingElement(), hudPanelEntry)) {
            if (dragStartTransform != null) {
                HudLayout hudLayout = dragStartTransform;
                accumulatedDragDelta = ComposeUnits.offsetPlus(accumulatedDragDelta, longVal);
                float amount = HudLayoutRegistry.INSTANCE.resolveFactorAlt(hudPanelEntry);
                long timestampPrimary = HudLayoutRegistry.INSTANCE.getTimestampPrimary();
                float left = dragStartBounds.getLeft();
                float top = dragStartBounds.getTop();
                float right = dragStartBounds.getRight();
                float bottom = dragStartBounds.getBottom();
                switch(alignmentAnchor) {
                    case Start:
                        long val = accumulatedDragDelta;
                        boolean flag = false;
                        boolean matched = false;
                        int idx = (int) (val >> 32);
                        boolean matched2 = false;
                        left = RangesKt.coerceIn(left + Float.intBitsToFloat(idx), 0.0F, right - 24.0F);
                        break;
                    case End:
                        long val2 = accumulatedDragDelta;
                        boolean matched3 = false;
                        boolean matched4 = false;
                        int index = (int) (val2 >> 32);
                        boolean matched5 = false;
                        float amount2 = right + Float.intBitsToFloat(index);
                        float amount3 = left + 24.0F;
                        matched3 = false;
                        matched4 = false;
                        right = RangesKt.coerceIn(amount2, amount3, (float) ((int) (timestampPrimary >> 32)));
         case null, default:
            break;
                }
                switch(alignmentAnchor2) {
                    case Start:
                        long val3 = accumulatedDragDelta;
                        boolean matched6 = false;
                        boolean matched7 = false;
                        int index2 = (int) (val3 & 4294967295L);
                        boolean matched8 = false;
                        top = RangesKt.coerceIn(top + Float.intBitsToFloat(index2), 0.0F, bottom - 24.0F);
                        break;
                    case End:
                        long val4 = accumulatedDragDelta;
                        boolean matched9 = false;
                        boolean matched10 = false;
                        int index3 = (int) (val4 & 4294967295L);
                        boolean matched11 = false;
                        float amount4 = bottom + Float.intBitsToFloat(index3);
                        float amount5 = top + 24.0F;
                        matched9 = false;
                        matched10 = false;
                        bottom = RangesKt.coerceIn(amount4, amount5, (float) ((int) (timestampPrimary & 4294967295L)));
         case null, default:
            break;
                }
                SnapResult snapResult = this.computeSnapResult(hudPanelEntry, new Rect(left, top, right, bottom), SetsKt.setOfNotNull(alignmentAnchor), SetsKt.setOfNotNull(alignmentAnchor2));
                if (alignmentAnchor == AlignmentAnchor.Start) {
                    long timestamp = snapResult.getTimestamp();
                    int index4 = (int) (timestamp >> 32);
                    left += Float.intBitsToFloat(index4);
                } else {
                    long timestamp2 = snapResult.getTimestamp();
                    int index5 = (int) (timestamp2 >> 32);
                    right += Float.intBitsToFloat(index5);
                }
                if (alignmentAnchor2 == AlignmentAnchor.Start) {
                    long timestamp3 = snapResult.getTimestamp();
                    int index6 = (int) (timestamp3 & 4294967295L);
                    top += Float.intBitsToFloat(index6);
                } else {
                    long timestamp4 = snapResult.getTimestamp();
                    int index7 = (int) (timestamp4 & 4294967295L);
                    bottom += Float.intBitsToFloat(index7);
                }
                float extraWidth = hudLayout.getExtraWidth();
                float amount6 = right - left;
                Rect rect = dragStartBounds;
                extraWidth += (amount6 - (rect.getRight() - rect.getLeft())) / amount;
                amount6 = hudLayout.getExtraHeight();
                float amount7 = bottom - top;
                rect = dragStartBounds;
                HudLayout hudLayout2 = HudLayout.copyWithDefaults(hudLayout, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, extraWidth, amount6 + (amount7 - (rect.getBottom() - rect.getTop())) / amount, 31, null);
                int index8 = MathKt.roundToInt(right - left);
                int index9 = MathKt.roundToInt(bottom - top);
                long val5 = ComposeUnits.intSize((long) index8 << 32 | (long) index9 & 4294967295L);
                long val6 = (long) Float.floatToRawIntBits(left);
                long val7 = (long) Float.floatToRawIntBits(top);
                hudPanelEntry.updateState(HudLayoutRegistry.INSTANCE.resolveTimestamp(ComposeUnits.offset(val6 << 32 | val7 & 4294967295L), val5, hudLayout2));
            }
        }
    }

    private SnapResult computeSnapResult(HudPanelEntry hudPanelEntry, Rect rect, Set set, Set set2) {
        SnapResult snapResult;
        if (this.isAltKeyHeld()) {
            snapResult = SnapResult.COMPANION.getState();
        } else {
            Iterable observableList = HudLayoutRegistry.INSTANCE.getObservableList();
            Collection list = new ArrayList();
            for (Object item : observableList) {
                HudPanelEntry hudPanelEntry2 = (HudPanelEntry) item;
                if (!Objects.equals(hudPanelEntry2, hudPanelEntry) && HudLayoutRegistry.INSTANCE.isHudPanel(hudPanelEntry2)) {
                    list.add(item);
                }
            }
            List list2 = (List) list;
            observableList = list2;
            Collection list3 = new ArrayList();
            for (Object item2 : observableList) {
                HudPanelEntry hudPanelEntry3 = (HudPanelEntry) item2;
                Rect rect2 = HudLayoutRegistry.INSTANCE.resolveBoundsRect(hudPanelEntry3);
                if (rect2 != null) {
                    Rect rect3 = rect2;
                    list3.add(rect3);
                }
            }
            list2 = (List) list3;
            long timestampPrimary = HudLayoutRegistry.INSTANCE.getTimestampPrimary();
            float amount = (float) ((int) (timestampPrimary >> 32));
            long timestampPrimary2 = HudLayoutRegistry.INSTANCE.getTimestampPrimary();
            float amount2 = (float) ((int) (timestampPrimary2 & 4294967295L));
            long val = (long) Float.floatToRawIntBits(amount);
            long val2 = (long) Float.floatToRawIntBits(amount2);
            snapResult = HudSnapSolver.INSTANCE.computeSnap(rect, list2, ComposeUnits.sizeRaw(val << 32 | val2 & 4294967295L), snapThresholdPx, snapSpacingPx, set, set2);
        }
        SnapResult snapResult2 = snapResult;
        this.setVerticalSnapGuides(snapResult2.getGuidesX());
        this.setHorizontalSnapGuides(snapResult2.getGuidesY());
        return snapResult2;
    }

    public static SnapResult computeSnapResultDefault(HudEditorState hudEditorState, HudPanelEntry hudPanelEntry, Rect rect, Set set, Set set2, int idx, Object obj) {
        if ((idx & 4) != 0) {
            set = CollectionsKt.toSet(AlignmentAnchor.getEntries());
        }
        if ((idx & 8) != 0) {
            set2 = CollectionsKt.toSet(AlignmentAnchor.getEntries());
        }
        return hudEditorState.computeSnapResult(hudPanelEntry, rect, set, set2);
    }

    public final void scaleByScroll(HudPanelEntry hudPanelEntry, float floatVal) {
        HudLayout state = hudPanelEntry.getState();
        if (state != null) {
            HudLayout hudLayout = state;
            if (floatVal != 0.0F) {
                long val;
                label26: {
                    val = System.currentTimeMillis();
                    if (val - lastScrollScaleTimeMs <= 600L) {
                        Pair pair = (Pair) undoStack.lastOrNull();
                        if (Objects.equals(pair != null ? (HudPanelEntry) pair.getFirst() : null, hudPanelEntry)) {
                            break label26;
                        }
                    }
                    this.pushUndoSnapshot(hudPanelEntry);
                }
                lastScrollScaleTimeMs = val;
                this.selectElement(hudPanelEntry);
                float amount = HudLayoutRegistry.INSTANCE.resolveFactor(hudLayout.getScale() * (float) Math.pow((double) 1.1F, (double) (-floatVal)));
                hudPanelEntry.updateState(HudLayout.copyWithDefaults(hudLayout, 0.0F, 0.0F, 0.0F, 0.0F, amount, 0.0F, 0.0F, 111, null));
            }
        }
    }

    public final void nudgeSelectedElement(float floatVal, float floatVal2) {
        HudPanelEntry selectedElement = this.getSelectedElement();
        if (selectedElement != null) {
            HudPanelEntry hudPanelEntry = selectedElement;
            Rect rect = HudLayoutRegistry.INSTANCE.resolveBoundsRect(hudPanelEntry);
            if (rect != null) {
                Rect rect2 = rect;
                this.pushUndoSnapshot(hudPanelEntry);
                long val = ComposeTextUnitReflectBridge.Rect_getTopLeft_F1C5BW0(rect2);
                long val2 = (long) Float.floatToRawIntBits(floatVal);
                long val3 = (long) Float.floatToRawIntBits(floatVal2);
                hudPanelEntry.updateState(HudLayoutRegistry.INSTANCE.resolveTimestamp(ComposeUnits.offsetPlus(val, ComposeUnits.offset(val2 << 32 | val3 & 4294967295L)), hudPanelEntry.getTimestamp(), hudPanelEntry.getState()));
            }
        }
    }

    public final void resetSelectedPosition() {
        HudPanelEntry selectedElement = this.getSelectedElement();
        if (selectedElement != null) {
            HudPanelEntry hudPanelEntry = selectedElement;
            this.pushUndoSnapshot(hudPanelEntry);
            hudPanelEntry.updateState(null);
        }
    }

    public final void hideSelectedElement() {
        HudPanelEntry selectedElement = this.getSelectedElement();
        if (selectedElement != null) {
            HudPanelEntry hudPanelEntry = selectedElement;
            hudPanelEntry.applyEnabled(true);
            this.setSelectedElementState(null);
        }
    }

    public final void undoLastTransform() {
        Pair pair = (Pair) undoStack.removeLastOrNull();
        if (pair != null) {
            Pair pair2 = pair;
            HudPanelEntry hudPanelEntry = (HudPanelEntry) pair2.component1();
            HudLayout hudLayout = (HudLayout) pair2.component2();
            hudPanelEntry.updateState(hudLayout);
            this.selectElement(hudPanelEntry);
        }
    }

    private void pushUndoSnapshot(HudPanelEntry hudPanelEntry) {
        undoStack.addLast(TuplesKt.to(hudPanelEntry, hudPanelEntry.getState()));
        if (undoStack.size() > 100) {
            undoStack.removeFirst();
        }
    }

    private boolean isAltKeyHeld() {
        long val = MinecraftAccessor.getInstance().getWindow().handle();
        return GLFW.glfwGetKey(val, 342) == 1 || GLFW.glfwGetKey(val, 346) == 1;
    }

    

}
