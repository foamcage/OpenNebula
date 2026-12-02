package zip.nebula.client.feature.mining.hotm.ui;

import androidx.compose.foundation.CanvasKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxWithConstraintsKt;
import androidx.compose.foundation.layout.BoxWithConstraintsScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.Dp;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.mining.hotm.HotmMilestone;
import zip.nebula.client.feature.mining.hotm.HotmPerkId;
import zip.nebula.client.feature.mining.hotm.HotmPlan;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerView;
import zip.nebula.client.feature.mining.hotm.HotmTreePlannerViewComponents;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class HotmTreeCanvasUi {
    private HotmTreeCanvasUi() {
    }

    @Composable
    public static Unit composeTreeGrid(
        Set activePerkLabels,
        long primaryColor,
        long dividerColor,
        HotmPerkId selectedPerk,
        Function1 onSelectPerk,
        BoxWithConstraintsScope constraintsScope,
        Composer composer,
        int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(constraintsScope) ? 4 : 2;
        }
        if (composer.shouldExecute((dirty & 19) != 18, dirty & 1)) {
            TreeGridMetrics metrics = computeGridMetrics(constraintsScope);
            Modifier canvasModifier = constraintsScope.matchParentSize(Modifier.Companion);
            boolean drawChanged = composer.changedInstance(activePerkLabels)
                | composer.changed(metrics.originX())
                | composer.changed(metrics.stepX())
                | composer.changed(metrics.nodeWidth())
                | composer.changed(metrics.originY())
                | composer.changed(metrics.stepY())
                | composer.changed(metrics.nodeHeight())
                | composer.changed(primaryColor)
                | composer.changed(dividerColor);
            Object rememberedDraw = composer.rememberedValue();
            if (drawChanged || rememberedDraw == Composer.Companion.getEmpty()) {
                rememberedDraw = (Function1) (drawScope ->
                    HotmTreePlannerView.onItemSet(
                        activePerkLabels,
                        metrics.originX(),
                        metrics.stepX(),
                        metrics.nodeWidth(),
                        metrics.originY(),
                        metrics.stepY(),
                        metrics.nodeHeight(),
                        primaryColor,
                        dividerColor,
                        (DrawScope) drawScope
                    ));
                composer.updateRememberedValue(rememberedDraw);
            }
            CanvasKt.Canvas(canvasModifier, (Function1) rememberedDraw, composer, 0);

            composer.startReplaceGroup(-115996244);
            Iterator tierIterator = new IntRange(1, 10).iterator();
            while (tierIterator.hasNext()) {
                int tier = ((IntIterator) tierIterator).nextInt();
                float offsetY = ComposeUnits.dp(metrics.originY() + ComposeUnits.dp(metrics.stepY() * (float) (10 - tier)));
                Modifier tierModifier = ComposeLayout.height(
                    ComposeLayout.width(
                        ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default(Modifier.Companion, 0.0F, offsetY, 1, null),
                        metrics.tierGutterWidth()
                    ),
                    metrics.nodeHeight()
                );
                ComposeLayoutHelpers.beginLayoutNode(composer, BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenterStart(), false), tierModifier);
                HotmTreePlannerView.renderSectionAlt(
                    "T" + tier,
                    NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F),
                    TextUnitKt.getSp(11),
                    null,
                    null,
                    0,
                    composer,
                    3072,
                    112
                );
                composer.endNode();
            }
            composer.endReplaceGroup();

            for (Object item : HotmPerkId.getEntries()) {
                HotmPerkId perkId = (HotmPerkId) item;
                boolean isIncluded = activePerkLabels.contains(perkId.getLabel());
                boolean isSelected = perkId == selectedPerk;
                float nodeX = ComposeUnits.dp(metrics.originX() + ComposeUnits.dp(metrics.stepX() * (float) perkId.getCountPrimary()));
                float nodeY = ComposeUnits.dp(metrics.originY() + ComposeUnits.dp(metrics.stepY() * (float) (10 - perkId.getCount())));
                Modifier nodeModifier = ComposeLayout.sizeWH(
                    ComposeLayout.offsetDp(Modifier.Companion, nodeX, nodeY),
                    metrics.nodeWidth(),
                    metrics.nodeHeight()
                );
                boolean clickChanged = composer.changed(onSelectPerk) | composer.changed(perkId.ordinal());
                Object rememberedClick = composer.rememberedValue();
                if (clickChanged || rememberedClick == Composer.Companion.getEmpty()) {
                    rememberedClick = (Function0) (() -> HotmTreePlannerView.onFunctionEntry(onSelectPerk, perkId));
                    composer.updateRememberedValue(rememberedClick);
                }
                HotmTreePlannerViewComponents.renderSection(perkId, isIncluded, isSelected, nodeModifier, (Function0) rememberedClick, composer, 0);
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    public static void renderPerkNode(
        HotmPerkId perkId,
        boolean isIncluded,
        boolean isSelected,
        Modifier modifier,
        Function0 onClick,
        Composer composer,
        int idx
    ) {
        composer = composer.startRestartGroup(-1693546124);
        int dirty = computePerkNodeDirty(composer, perkId, isIncluded, isSelected, modifier, onClick, idx);
        if (composer.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            Object rememberedSource = composer.rememberedValue();
            if (rememberedSource == Composer.Companion.getEmpty()) {
                rememberedSource = InteractionSourceKt.MutableInteractionSource();
                composer.updateRememberedValue(rememberedSource);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) rememberedSource;
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
            long primaryColor = ThemeColors.INSTANCE.primary(composer, 6);
            Modifier base = ComposeGraphics.backgroundDefault(
                ClipKt.clip(modifier, NebulaUiPrimitives.getCORNER_SHAPE()),
                ThemeColors.INSTANCE.surface(composer, 6),
                null,
                2
            );
            long fillOverlay;
            if (isSelected) {
                composer.startReplaceGroup(294796198);
                composer.endReplaceGroup();
                fillOverlay = ComposeGraphics.colorWithAlpha(primaryColor, 0.2F);
            } else if (isIncluded) {
                composer.startReplaceGroup(294798151);
                composer.endReplaceGroup();
                fillOverlay = ComposeGraphics.colorWithAlpha(primaryColor, 0.07F);
            } else if (HotmTreePlannerViewComponents.bridgeIsHovered(hoveredState)) {
                composer.startReplaceGroup(294800423);
                fillOverlay = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.06F);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(294802143);
                composer.endReplaceGroup();
                fillOverlay = ComposeGraphics.colorTransparent();
            }

            float borderWidth = resolveNodeBorderWidth(isSelected, isIncluded);
            long borderColor;
            if (isIncluded || isSelected) {
                composer.startReplaceGroup(294811742);
                composer.endReplaceGroup();
                borderColor = primaryColor;
            } else if (HotmTreePlannerViewComponents.bridgeIsHovered(hoveredState)) {
                composer.startReplaceGroup(294813446);
                composer.endReplaceGroup();
                borderColor = ComposeGraphics.colorWithAlpha(primaryColor, 0.4F);
            } else {
                composer.startReplaceGroup(294815591);
                borderColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.divider(composer, 6), 0.65F);
                composer.endReplaceGroup();
            }

            Modifier clickableNode = ComposeLayout.paddingHVDefault(
                ComposeInteraction.pointerHoverIcon(
                    ComposeInteraction.clickable(
                        ComposeGraphics.border(
                            ComposeGraphics.backgroundDefault(base, fillOverlay, null, 2),
                            borderWidth,
                            borderColor,
                            NebulaUiPrimitives.getCORNER_SHAPE()
                        ),
                        interactionSource,
                        null,
                        false,
                        null,
                        null,
                        onClick,
                        28
                    ),
                    PointerIcon.Companion.getHand(),
                    false,
                    2
                ),
                ComposeUnits.dp(6.0F),
                0.0F,
                2
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, boxPolicy, clickableNode);

            long labelColor;
            if (!isSelected && !isIncluded && !HotmTreePlannerViewComponents.bridgeIsHovered(hoveredState)) {
                composer.startReplaceGroup(155344891);
                labelColor = ThemeColors.INSTANCE.onSurface(composer, 6);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(155343961);
                labelColor = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
            }
            HotmTreePlannerView.renderSectionAlt(
                perkId.getLabelPrimary(),
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                labelColor,
                TextUnitKt.getSp(12),
                null,
                ComposeGraphics.textAlignBox(ComposeGraphics.textAlignCenter()),
                2,
                composer,
                1575936,
                16
            );
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContentExtra(
                    perkId,
                    isIncluded,
                    isSelected,
                    modifier,
                    onClick,
                    idx,
                    (Composer) recomposer,
                    ((Number) changed).intValue()
                ));
        }
    }

    @Composable
    public static void renderTreeGraphBox(
        HotmPlan plan,
        HotmPerkId selectedPerk,
        Modifier modifier,
        Function1 onSelectPerk,
        Composer composer,
        int idx,
        int defaultFlags
    ) {
        composer = composer.startRestartGroup(1893550352);
        int dirty = computeTreeGraphDirty(composer, plan, selectedPerk, modifier, onSelectPerk, idx, defaultFlags);
        if (composer.shouldExecute((dirty & 1171) != 1170, dirty & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            long dividerColor = ThemeColors.INSTANCE.divider(composer, 6);
            long primaryColor = ThemeColors.INSTANCE.primary(composer, 6);
            Set activePerkLabels = collectActivePerkLabels(plan);
            Function3 contentLambda = (Function3) ComposableLambdaKt.rememberComposableLambda(
                1358536934,
                true,
                (Function3) (constraintsScope, innerComposer, innerChanged) ->
                    HotmTreePlannerView.composeContent(
                        activePerkLabels,
                        primaryColor,
                        dividerColor,
                        selectedPerk,
                        onSelectPerk,
                        (BoxWithConstraintsScope) constraintsScope,
                        (Composer) innerComposer,
                        ((Number) innerChanged).intValue()
                    ),
                composer,
                54
            );
            BoxWithConstraintsKt.BoxWithConstraints(modifier, null, false, contentLambda, composer, 3072 | (14 & (dirty >> 6)), 6);
        } else {
            composer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capturedModifier = modifier;
            scopeUpdateScope.updateScope((Function2) (recomposer, changed) ->
                HotmTreePlannerView.composeContentAlt(
                    plan,
                    selectedPerk,
                    capturedModifier,
                    onSelectPerk,
                    idx,
                    defaultFlags,
                    (Composer) recomposer,
                    ((Number) changed).intValue()
                ));
        }
    }

    private static TreeGridMetrics computeGridMetrics(BoxWithConstraintsScope scope) {
        float tierGutterWidth = ComposeUnits.dp(32.0F);
        float maxW1 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(scope);
        float usableWidthForNodes = ComposeUnits.dp(ComposeUnits.dp(maxW1 - tierGutterWidth) - ComposeUnits.dp(48.0F));
        float nodeWidth = ComposeUnits.dpUnbox((Dp) RangesKt.coerceIn(
            ComposeUnits.dpBox(ComposeUnits.dp(usableWidthForNodes / 7.0F)),
            ComposeUnits.dpBox(ComposeUnits.dp(68.0F)),
            ComposeUnits.dpBox(ComposeUnits.dp(96.0F))
        ));
        float maxH1 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(scope);
        float usableHeightForNodes = ComposeUnits.dp(maxH1 - ComposeUnits.dp(45.0F));
        float nodeHeight = ComposeUnits.dpUnbox((Dp) RangesKt.coerceIn(
            ComposeUnits.dpBox(ComposeUnits.dp(usableHeightForNodes / 10.0F)),
            ComposeUnits.dpBox(ComposeUnits.dp(32.0F)),
            ComposeUnits.dpBox(ComposeUnits.dp(46.0F))
        ));
        float maxW2 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(scope);
        float spanWidth = ComposeUnits.dp(ComposeUnits.dp(maxW2 - tierGutterWidth) - nodeWidth);
        float stepX = ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtMost(
            ComposeUnits.dpBox(ComposeUnits.dp(spanWidth / 6.0F)),
            ComposeUnits.dpBox(ComposeUnits.dp(120.0F))
        ));
        float maxH2 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(scope);
        float spanHeight = ComposeUnits.dp(maxH2 - nodeHeight);
        float stepY = ComposeUnits.dpUnbox((Dp) RangesKt.coerceAtMost(
            ComposeUnits.dpBox(ComposeUnits.dp(spanHeight / 9.0F)),
            ComposeUnits.dpBox(ComposeUnits.dp(66.0F))
        ));
        float totalGridWidth = ComposeUnits.dp(ComposeUnits.dp(stepX * 6.0F) + nodeWidth);
        float totalGridHeight = ComposeUnits.dp(ComposeUnits.dp(stepY * 9.0F) + nodeHeight);
        float maxW3 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(scope);
        float padX = ComposeUnits.dp(ComposeUnits.dp(ComposeUnits.dp(maxW3 - tierGutterWidth) - totalGridWidth) / 2.0F);
        float originX = ComposeUnits.dp(tierGutterWidth + padX);
        float maxH3 = ComposeUiReflectBridge.BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(scope);
        float originY = ComposeUnits.dp(ComposeUnits.dp(maxH3 - totalGridHeight) / 2.0F);
        return new TreeGridMetrics(tierGutterWidth, nodeWidth, nodeHeight, stepX, stepY, originX, originY);
    }

    private static float resolveNodeBorderWidth(boolean isSelected, boolean isIncluded) {
        if (isSelected) {
            return ComposeUnits.dp(2.5F);
        }
        if (isIncluded) {
            return ComposeUnits.dp(1.5F);
        }
        return ComposeUnits.dp(1.0F);
    }

    @SuppressWarnings("unchecked")
    private static Set collectActivePerkLabels(HotmPlan plan) {
        Set builder = SetsKt.createSetBuilder();
        builder.addAll(plan.getUnlocks());
        for (Object item : HotmPowderType.getEntries()) {
            HotmPowderType powderType = (HotmPowderType) item;
            Iterable milestones = plan.resolveItems(powderType);
            List<String> perkIds = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(milestones, 10));
            for (Object milestoneObj : milestones) {
                perkIds.add(((HotmMilestone) milestoneObj).getPerkId());
            }
            builder.addAll(perkIds);
        }
        return SetsKt.build(builder);
    }

    private static int computePerkNodeDirty(
        Composer composer,
        HotmPerkId perkId,
        boolean isIncluded,
        boolean isSelected,
        Modifier modifier,
        Function0 onClick,
        int idx
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty |= composer.changed(perkId.ordinal()) ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            dirty |= composer.changed(isIncluded) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer.changed(isSelected) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer.changed(modifier) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            dirty |= composer.changedInstance(onClick) ? 16384 : 8192;
        }
        return dirty;
    }

    private static int computeTreeGraphDirty(
        Composer composer,
        HotmPlan plan,
        HotmPerkId selectedPerk,
        Modifier modifier,
        Function1 onSelectPerk,
        int idx,
        int defaultFlags
    ) {
        int dirty = idx;
        if ((idx & 6) == 0) {
            boolean planChanged = (idx & 8) == 0 ? composer.changed(plan) : composer.changedInstance(plan);
            dirty |= planChanged ? 4 : 2;
        }
        if ((idx & 48) == 0) {
            int perkOrdinal = selectedPerk == null ? -1 : selectedPerk.ordinal();
            dirty |= composer.changed(perkOrdinal) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            dirty |= 384;
        } else if ((idx & 384) == 0) {
            dirty |= composer.changed(modifier) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            dirty |= composer.changedInstance(onSelectPerk) ? 2048 : 1024;
        }
        return dirty;
    }

    private record TreeGridMetrics(
        float tierGutterWidth,
        float nodeWidth,
        float nodeHeight,
        float stepX,
        float stepY,
        float originX,
        float originY
    ) {
    }
}
