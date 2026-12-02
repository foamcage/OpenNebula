package zip.nebula.client.feature.inventoryqol.wardrobe;

import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.text.AnnotatedString;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.font.MinecraftTextRenderer;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.text.TextRun;

public final class InventorySkinOverlayView {

    public static final InventorySkinOverlayView INSTANCE = new InventorySkinOverlayView();
    public static final float RATIO;
    public static final float RATIO_PRIMARY;
    public static final float RATIO_SECONDARY;
    public static final RoundedCornerShape CORNER_SHAPE;
    public static final float RATIO_FALLBACK;
    public static final RoundedCornerShape CORNER_SHAPE_PRIMARY;
    public static final TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
            NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
            0L, TextUnitKt.getSp(7), null, null, null, null, null, 0L, null, null, null, 0L,
            null, null, null, 0, 0, TextUnitKt.getSp(9), null, null, null, 0, 0, null, 16646141, null
    );
    public static final Map lookupMap;

    private static int dirtyBit(Composer composer, Object target, int changed, int stabilityMask, int changedBit, int unchangedBit) {
        boolean isChanged = (changed & stabilityMask) == 0 ? composer.changed(target) : composer.changedInstance(target);
        return isChanged ? changedBit : unchangedBit;
    }

    public final void applyTimestampHolder(CustomInventoryFeature.InventoryOption inventoryOption, int slotIndex) {
        SnapshotStateList stateList = ((InventorySkinOverlayView.UiStateHolder) MapsKt.getValue(lookupMap, inventoryOption)).getStateList();
        if (stateList.size() >= 48) {
            stateList.remove(0);
        }
        stateList.add(new InventorySkinOverlayView.TimestampHolder(slotIndex, System.nanoTime()));
    }

    public final void applyGuiGraphicsExtractor(
            GuiGraphicsExtractor graphics,
            CustomInventoryFeature.InventoryOption inventoryOption,
            int xPos,
            int yPos,
            SkinLayout skinLayout,
            int hoveredSlot,
            Set highlightedSlots
    ) {
        InventorySkinOverlayView.UiStateHolder holder = (InventorySkinOverlayView.UiStateHolder) MapsKt.getValue(lookupMap, inventoryOption);
        long nowNanos = System.nanoTime();
        if (hasExpiredTimestamp(holder.getStateList(), nowNanos)) {
            CollectionsKt.removeAll(
                    holder.getStateList(),
                    timestampHolder -> InventorySkinOverlayView.matchesTimestamp(nowNanos, (InventorySkinOverlayView.TimestampHolder) timestampHolder)
            );
        }
        if (!Objects.equals(holder.getUiState(), skinLayout)) {
            holder.setUiState(skinLayout);
        }
        holder.setCountState(hoveredSlot);
        if (!Objects.equals(holder.getUiStatePrimary(), highlightedSlots)) {
            holder.setUiStatePrimary(highlightedSlots);
        }
        Snapshot.Companion.sendApplyNotifications();
        ComposeGuiBridge.valueWithDefaults(
                graphics,
                holder,
                (float) (xPos - 10),
                (float) (yPos - 10),
                (float) (skinLayout.getWidth() + 20),
                (float) (skinLayout.getHeight() + 20),
                ComposeGuiBridge.resolveDensityPrimary(),
                false,
                holder.getFunction(),
                64,
                null
        );
    }

    private static boolean hasExpiredTimestamp(SnapshotStateList stateList, long nowNanos) {
        for (Object item : stateList) {
            if (matchesTimestamp(nowNanos, (InventorySkinOverlayView.TimestampHolder) item)) {
                return true;
            }
        }
        return false;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(SkinLayout skinLayout, int hoveredSlot, Set highlightedSlots, List pulseList, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(70520335);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | dirtyBit(composer2, skinLayout, changed, 8, 4, 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer2.changed(hoveredSlot) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= dirtyBit(composer2, highlightedSlots, changed, 512, 256, 128);
        }
        if ((changed & 3072) == 0) {
            dirty |= dirtyBit(composer2, pulseList, changed, 4096, 2048, 1024);
        }
        if ((changed & 24576) == 0) {
            dirty |= composer2.changed(this) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((dirty & 9363) != 9362, dirty & 1)) {
            Modifier panelMod = ComposeLayout.offsetDp(Modifier.Companion, ComposeUnits.dp(10.0F), ComposeUnits.dp(10.0F));
            panelMod = ComposeLayout.sizeWH(panelMod, ComposeUnits.dp((float) skinLayout.getWidth()), ComposeUnits.dp((float) skinLayout.getHeight()));
            panelMod = InventoryPanelModifiers.inventoryPanelBackground(panelMod, ComposeUnits.dp(6.0F), composer2, 48);
            Modifier borderedMod = ComposeGraphics.border(panelMod, ComposeUnits.dp(0.5F), ThemeColors.INSTANCE.divider(composer2, 6), CORNER_SHAPE);
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, borderedMod);
            if (skinLayout.isInventory()) {
                composer2.startReplaceGroup(1622077977);
                INSTANCE.renderSection(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1255174887);
                composer2.endReplaceGroup();
            }
            long slotBgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
            composer2.startReplaceGroup(1622081105);
            Iterator cellIter = skinLayout.getCells().iterator();
            int cellIdx = 0;
            while (cellIter.hasNext()) {
                int shapeIdx = cellIdx++;
                SkinCell skinCell = (SkinCell) cellIter.next();
                Modifier cellOffset = ComposeLayout.offsetDp(
                        Modifier.Companion,
                        ComposeUnits.dp((float) skinCell.getXValue()),
                        ComposeUnits.dp((float) skinCell.getYValue())
                );
                BoxKt.Box(
                        ComposeGraphics.background(ComposeLayout.size(cellOffset, ComposeUnits.dp(18.0F)), slotBgColor, (Shape) skinLayout.getItems().get(shapeIdx)),
                        composer2,
                        0
                );
            }
            composer2.endReplaceGroup();
            composer2.startReplaceGroup(1622086864);
            for (SkinCell skinCell : (Iterable<SkinCell>) skinLayout.getCells()) {
                composer2.startMovableGroup(1622088245, skinCell.getIndex());
                INSTANCE.renderSection(skinCell, skinCell.getIndex() == hoveredSlot, highlightedSlots.contains(skinCell.getIndex()), composer2, 3072);
                composer2.endMovableGroup();
            }
            composer2.endReplaceGroup();
            if (pulseList.isEmpty()) {
                composer2.startReplaceGroup(-1254472551);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1254738748);
                boolean layoutChanged = (dirty & 14) == 4 || ((dirty & 8) != 0 && composer2.changed(skinLayout));
                Object cachedMap = composer2.rememberedValue();
                if (layoutChanged || cachedMap == Composer.Companion.getEmpty()) {
                    cachedMap = indexCellsBySlot(skinLayout.getCells());
                    composer2.updateRememberedValue(cachedMap);
                }
                Map cellMap = (Map) cachedMap;
                for (InventorySkinOverlayView.TimestampHolder timestampHolder : (Iterable<InventorySkinOverlayView.TimestampHolder>) pulseList) {
                    composer2.startReplaceGroup(-1254615213);
                    SkinCell pulseCell = (SkinCell) cellMap.get(timestampHolder.getCount());
                    if (pulseCell != null) {
                        composer2.startMovableGroup(1622099175, timestampHolder);
                        INSTANCE.renderSection(pulseCell, composer2, 48);
                        composer2.endMovableGroup();
                    }
                    composer2.endReplaceGroup();
                }
                composer2.endReplaceGroup();
            }
            composer2.startReplaceGroup(1622101600);
            for (SkinLabel skinLabel : (Iterable<SkinLabel>) skinLayout.getLabels()) {
                INSTANCE.renderSection(skinLabel, skinLayout.getWidth(), composer2, 384);
            }
            composer2.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventorySkinOverlayView.composeContent(
                    this, skinLayout, hoveredSlot, highlightedSlots, pulseList, changed, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static Map<Integer, SkinCell> indexCellsBySlot(List cells) {
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(cells, 10)), 16);
        Map<Integer, SkinCell> map = new LinkedHashMap<>(capacity);
        for (Object item : cells) {
            SkinCell cell = (SkinCell) item;
            map.put(cell.getIndex(), cell);
        }
        return map;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1945164485);
        if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
            Modifier previewBoxMod = ComposeLayout.offsetDp(Modifier.Companion, ComposeUnits.dp(27.0F), ComposeUnits.dp(7.0F));
            previewBoxMod = ComposeLayout.sizeWH(previewBoxMod, ComposeUnits.dp(47.0F), ComposeUnits.dp(72.0F));
            long scrimColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.3F);
            BoxKt.Box(ComposeGraphics.background(previewBoxMod, scrimColor, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F))), composer2, 0);
            Painter painter = ComposeImageResources.rememberIconPainter("chevron-right", composer2, 6);
            Modifier iconMod = ComposeLayout.offsetDp(Modifier.Companion, ComposeUnits.dp(138.0F), ComposeUnits.dp(31.0F));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    painter,
                    null,
                    ComposeLayout.size(iconMod, ComposeUnits.dp(10.0F)),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F),
                    composer2,
                    432 | Painter.$stable,
                    0
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventorySkinOverlayView.composeContent(this, idx, (Composer) composer, ((Number) number).intValue()));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(SkinCell skinCell, boolean isHovered, boolean isHighlighted, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1592971874);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(skinCell) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            dirty |= composer2.changed(isHovered) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            dirty |= composer2.changed(isHighlighted) ? 256 : 128;
        }
        if (composer2.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            long primaryColor = ThemeColors.INSTANCE.primary(composer2, 6);
            long fillTarget = resolveCellFillColor(primaryColor, isHovered, isHighlighted);
            long borderTarget = !isHovered && !isHighlighted ? ComposeGraphics.colorTransparent() : ComposeGraphics.colorWithAlpha(primaryColor, 0.7F);
            State fillState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    fillTarget, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12
            );
            State borderState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                    borderTarget, ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12
            );
            Modifier offsetMod = ComposeLayout.offsetDp(
                    Modifier.Companion,
                    ComposeUnits.dp((float) skinCell.getXValue()),
                    ComposeUnits.dp((float) skinCell.getYValue())
            );
            Modifier cellMod = ComposeLayout.size(offsetMod, ComposeUnits.dp(18.0F));
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, cellMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            if (skinCell.getTint() != 0) {
                composer2.startReplaceGroup(569836253);
                Modifier matchMod = boxScope.matchParentSize(Modifier.Companion);
                BoxKt.Box(
                        ComposeGraphics.background(
                                ComposeLayout.paddingAll(matchMod, ComposeUnits.dp(1.0F)),
                                CustomInventoryFeature.INSTANCE.resolveTimestampForCount(skinCell.getTint()),
                                CustomInventoryFeature.INSTANCE.getShape()
                        ),
                        composer2,
                        0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(485170942);
                composer2.endReplaceGroup();
            }
            Modifier bgMod = ComposeGraphics.background(boxScope.matchParentSize(Modifier.Companion), computeTimestamp(fillState), CORNER_SHAPE_PRIMARY);
            BoxKt.Box(ComposeGraphics.border(bgMod, ComposeUnits.dp(1.0F), computeTimestampPrimary(borderState), CORNER_SHAPE_PRIMARY), composer2, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventorySkinOverlayView.composeContent(
                    this, skinCell, isHovered, isHighlighted, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static long resolveCellFillColor(long primaryColor, boolean isHovered, boolean isHighlighted) {
        if (isHighlighted) {
            return ComposeGraphics.colorWithAlpha(primaryColor, 0.3F);
        }
        if (isHovered) {
            return ComposeGraphics.colorWithAlpha(primaryColor, 0.16F);
        }
        return ComposeGraphics.colorWithAlpha(primaryColor, 0.0F);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(SkinCell skinCell, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1131274395);
        int dirty = idx;
        if ((idx & 6) == 0) {
            dirty = idx | (composer2.changed(skinCell) ? 4 : 2);
        }
        if (composer2.shouldExecute((dirty & 3) != 2, dirty & 1)) {
            Animatable animatable = (Animatable) ComposeStateUtils.remember(composer2, () -> ComposeInteraction.animatable(0.0F, 0.0F, 2));
            boolean animChanged = composer2.changedInstance(animatable);
            Function2 effectTask = (Function2) ComposeStateUtils.remember(composer2, animChanged, () -> new InventorySkinOverlayView.AnimatableTask(animatable, null));
            EffectsKt.LaunchedEffect(Unit.INSTANCE, effectTask, composer2, 6);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            Modifier cellMod = ComposeLayout.offsetDp(
                    Modifier.Companion,
                    ComposeUnits.dp((float) skinCell.getXValue()),
                    ComposeUnits.dp((float) skinCell.getYValue())
            );
            cellMod = ComposeLayout.size(cellMod, ComposeUnits.dp(18.0F));
            boolean drawChanged = composer2.changedInstance(animatable) | composer2.changed(color);
            Function1 drawCallback = (Function1) ComposeStateUtils.remember(
                    composer2,
                    drawChanged,
                    () -> (Function1) drawScope -> InventorySkinOverlayView.onAnimatable(animatable, color, (DrawScope) drawScope)
            );
            BoxKt.Box(DrawModifierKt.drawBehind(cellMod, drawCallback), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventorySkinOverlayView.composeContent(
                    this, skinCell, idx, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    public final void applyDrawScope(DrawScope drawScope, float progress, long topLeft, long rectSize, long baseColor) {
        float alpha = 0.7F * (1.0F - progress);
        if (alpha <= 0.0F) {
            return;
        }
        float spread = ComposeGraphics.drawScopeToPx(drawScope, RATIO) * EasingKt.getLinearOutSlowInEasing().transform(progress);
        float startStroke = ComposeGraphics.drawScopeToPx(drawScope, RATIO_PRIMARY);
        float endStroke = ComposeGraphics.drawScopeToPx(drawScope, RATIO_SECONDARY);
        float strokeWidth = startStroke + (endStroke - startStroke) * progress;
        float inset = spread - strokeWidth / 2.0F;
        long strokeColor = ComposeGraphics.colorWithAlpha(baseColor, alpha);
        long insetBits = (long) Float.floatToRawIntBits(inset);
        long adjustedTopLeft = ComposeUnits.offsetMinus(topLeft, ComposeUnits.offset((insetBits << 32) | (insetBits & 4294967295L)));
        float expandedWidth = Float.intBitsToFloat((int) (rectSize >> 32)) + inset * 2.0F;
        float expandedHeight = Float.intBitsToFloat((int) (rectSize & 4294967295L)) + inset * 2.0F;
        long widthBits = (long) Float.floatToRawIntBits(expandedWidth);
        long heightBits = (long) Float.floatToRawIntBits(expandedHeight);
        long adjustedSize = ComposeUnits.sizeRaw((widthBits << 32) | (heightBits & 4294967295L));
        float cornerPx = RangesKt.coerceAtLeast(ComposeGraphics.drawScopeToPx(drawScope, RATIO_FALLBACK) + inset, 0.0F);
        long cornerBits = (long) Float.floatToRawIntBits(cornerPx);
        Stroke stroke = KotlinReflectBridge.newSynthetic(
                Stroke.class,
                "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                strokeWidth, 0.0F, 0, 0, null, 30, null
        );
        ComposeGraphics.drawRoundRect(
                drawScope,
                strokeColor,
                adjustedTopLeft,
                adjustedSize,
                ComposeUnits.cornerRadius((cornerBits << 32) | (cornerBits & 4294967295L)),
                stroke,
                0.0F,
                null,
                0,
                224
        );
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(SkinLabel skinLabel, int maxWidth, Composer composer2, int primaryChanged) {
        composer2 = composer2.startRestartGroup(1059892295);
        int dirty = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            dirty = primaryChanged | dirtyBit(composer2, skinLabel, primaryChanged, 8, 4, 2);
        }
        if ((primaryChanged & 48) == 0) {
            dirty |= composer2.changed(maxWidth) ? 32 : 16;
        }
        if ((primaryChanged & 384) == 0) {
            dirty |= composer2.changed(this) ? 256 : 128;
        }
        if (composer2.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            long defaultColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            Density density = (Density) composer2.consume(localDensity);
            boolean colorChanged = composer2.changed(defaultColor);
            Object rememberedCallback = composer2.rememberedValue();
            if (colorChanged || rememberedCallback == Composer.Companion.getEmpty()) {
                rememberedCallback = new InventorySkinOverlayView.ConsumerCallback(defaultColor);
                composer2.updateRememberedValue(rememberedCallback);
            }
            Function1 colorCallback = (Function1) rememberedCallback;
            List runs = skinLabel.getRuns();
            boolean rendererInputsChanged = composer2.changed(runs) | composer2.changed(defaultColor) | composer2.changed(density);
            Object rememberedRenderer = composer2.rememberedValue();
            if (rendererInputsChanged || rememberedRenderer == Composer.Companion.getEmpty()) {
                float scaledUnit = RangesKt.coerceAtLeast((float) Math.rint((double) (0.7777778F * density.getDensity())), 1.0F) / density.getDensity();
                rememberedRenderer = new MinecraftTextRenderer(
                        skinLabel.getRuns(),
                        ComposeUnits.dp(scaledUnit),
                        density,
                        false,
                        textRun -> InventorySkinOverlayView.resolveCountForFunction(colorCallback, (TextRun) textRun),
                        null
                );
                composer2.updateRememberedValue(rememberedRenderer);
            }
            MinecraftTextRenderer textRenderer = (MinecraftTextRenderer) rememberedRenderer;
            boolean rendererChanged = composer2.changed(textRenderer);
            Object rememberedText = composer2.rememberedValue();
            if (rendererChanged || rememberedText == Composer.Companion.getEmpty()) {
                rememberedText = zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer.toAnnotatedStringDefault(
                        skinLabel.getRuns(),
                        null,
                        (runArg, idxArg) -> textRenderer.resolveLabelForTextRun((TextRun) runArg, KotlinReflectBridge.unboxInt(idxArg)),
                        colorCallback,
                        1,
                        null
                );
                composer2.updateRememberedValue(rememberedText);
            }
            AnnotatedString annotatedString = (AnnotatedString) rememberedText;
            Modifier labelMod = ComposeLayout.offsetDp(
                    Modifier.Companion,
                    ComposeUnits.dp((float) skinLabel.getXValue()),
                    ComposeUnits.dp((float) (skinLabel.getYValue() - 1))
            );
            int remainingWidth = RangesKt.coerceAtLeast(maxWidth - skinLabel.getXValue() - 4, 0);
            Modifier constrainedMod = ComposeLayout.widthIn(labelMod, 0.0F, ComposeUnits.dp((float) remainingWidth), 1);
            ComposeUiReflectBridge.TextKt_Text_Z58ophY(
                    annotatedString,
                    constrainedMod,
                    0L, null, 0L, null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowEllipsis(),
                    false, 1, 0,
                    textRenderer.getLookupMap(),
                    null,
                    textStyle,
                    composer2,
                    0, 28032, 167932
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((composer, number) -> InventorySkinOverlayView.composeContent(
                    this, skinLabel, maxWidth, primaryChanged, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    private static long computeTimestamp(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static long computeTimestampPrimary(State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final boolean matchesTimestamp(long nowNanos, InventorySkinOverlayView.TimestampHolder timestampHolder) {
        return nowNanos - timestampHolder.getTimestamp() > 300000000L;
    }

    public static final Unit composeContent(
            InventorySkinOverlayView view, SkinLayout skinLayout, int hoveredSlot, Set highlightedSlots, List pulseList, int index, Composer composer, int changed
    ) {
        view.renderSection(skinLayout, hoveredSlot, highlightedSlots, pulseList, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(InventorySkinOverlayView view, int idx, Composer composer, int changed) {
        view.renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(
            InventorySkinOverlayView view, SkinCell skinCell, boolean isHovered, boolean isHighlighted, int idx, Composer composer, int changed
    ) {
        view.renderSection(skinCell, isHovered, isHighlighted, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onAnimatable(Animatable animatable, long colorVal, DrawScope drawScope) {
        INSTANCE.applyDrawScope(
                drawScope,
                ((Number) animatable.getValue()).floatValue(),
                ComposeUnits.offsetZero(),
                ComposeGraphics.drawScopeSize(drawScope),
                colorVal
        );
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(InventorySkinOverlayView view, SkinCell skinCell, int idx, Composer composer, int changed) {
        view.renderSection(skinCell, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCountForFunction(Function1 callback, TextRun textRun) {
        return ComposeGraphicsReflectBridge.ColorKt_toArgb_8_81llA(ComposeGraphics.colorUnbox((Color) callback.invoke(textRun))) & 16777215;
    }

    public static final Unit composeContent(InventorySkinOverlayView view, SkinLabel skinLabel, int maxWidth, int index, Composer composer, int changed) {
        view.renderSection(skinLabel, maxWidth, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final void processInventorySkinOverlayView(
            InventorySkinOverlayView view, SkinLayout skinLayout, int hoveredSlot, Set highlightedSlots, List pulseList, Composer composer, int changed
    ) {
        view.renderSection(skinLayout, hoveredSlot, highlightedSlots, pulseList, composer, changed);
    }

    static {
        RATIO = ComposeUnits.dp(4.0F);
        RATIO_PRIMARY = ComposeUnits.dp(1.5F);
        RATIO_SECONDARY = ComposeUnits.dp(0.5F);
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F));
        RATIO_FALLBACK = ComposeUnits.dp(3.0F);
        CORNER_SHAPE_PRIMARY = ComposeGraphics.roundedCornerShape(RATIO_FALLBACK);
        Iterable entries = CustomInventoryFeature.InventoryOption.getEntries();
        int capacity = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries, 10)), 16);
        LinkedHashMap map = new LinkedHashMap(capacity);
        for (Object item : entries) {
            map.put(item, new InventorySkinOverlayView.UiStateHolder());
        }
        lookupMap = map;
    }

    public record TimestampHolder(int count, long timestamp) {
        public int getCount() {
            return this.count;
        }

        public long getTimestamp() {
            return this.timestamp;
        }
    }

    public static final class AnimatableTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;
        public final Animatable animatable;

        public AnimatableTask(Animatable animatable, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    AnimationSpec animationSpec = ComposeInteraction.tween(300, 0, EasingKt.getLinearEasing(), 2);
                    this.label = 1;
                    Object animated = ComposeInteraction.animateTo(this.animatable, Float.valueOf(1.0F), animationSpec, null, null, 12, this);
                    if (animated == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            return Unit.INSTANCE;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new InventorySkinOverlayView.AnimatableTask(this.animatable, continuation);
        }

        public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((InventorySkinOverlayView.AnimatableTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class UiStateHolder {

        public final MutableState uiState = ComposeStateUtils.mutableStateOf(null);
        public final MutableIntState countState = SnapshotIntStateKt.mutableIntStateOf(-1);
        public final MutableState uiStatePrimary = ComposeStateUtils.mutableStateOf(SetsKt.emptySet());
        public final SnapshotStateList stateList = SnapshotStateKt.mutableStateListOf();
        public final Function2 function = ComposableLambdaKt.composableLambdaInstance(
                670937348,
                true,
                (Function2) (composer, number) -> InventorySkinOverlayView.UiStateHolder.composeContentPrimary(this, (Composer) composer, ((Number) number).intValue())
        );

        public final SkinLayout getUiState() {
            return (SkinLayout) this.uiState.getValue();
        }

        public final void setUiState(SkinLayout skinLayout) {
            this.uiState.setValue(skinLayout);
        }

        public final int getCountState() {
            return this.countState.getIntValue();
        }

        public final void setCountState(int slot) {
            this.countState.setIntValue(slot);
        }

        public final Set getUiStatePrimary() {
            return (Set) this.uiStatePrimary.getValue();
        }

        public final void setUiStatePrimary(Set set) {
            this.uiStatePrimary.setValue(set);
        }

        public final SnapshotStateList getStateList() {
            return this.stateList;
        }

        public final Function2 getFunction() {
            return this.function;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit composeContent(InventorySkinOverlayView.UiStateHolder holder, Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                SkinLayout layout = holder.getUiState();
                if (layout == null) {
                    composer.startReplaceGroup(-1360427441);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1360427440);
                    InventorySkinOverlayView.processInventorySkinOverlayView(
                            InventorySkinOverlayView.INSTANCE,
                            layout,
                            holder.getCountState(),
                            holder.getUiStatePrimary(),
                            holder.stateList,
                            composer,
                            24576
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
        public static final Unit composeContentPrimary(InventorySkinOverlayView.UiStateHolder holder, Composer composer2, int idx) {
            if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
                NebulaTheme.provideTheme(
                        null,
                        null,
                        null,
                        ComposableLambdaKt.rememberComposableLambda(
                                -1807648632,
                                true,
                                (Function2) (composer, number) -> InventorySkinOverlayView.UiStateHolder.composeContent(holder, (Composer) composer, ((Number) number).intValue()),
                                composer2,
                                54
                        ),
                        composer2,
                        3072,
                        7
                );
            } else {
                composer2.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }

    public static final class ConsumerCallback implements Function1 {

        public final long timestamp;

        public ConsumerCallback(long fallbackColor) {
            this.timestamp = fallbackColor;
        }

        public final long resolveTimestampForTextRun(TextRun textRun) {
            Integer color = textRun.getColor();
            return color != null ? ColorKt.Color(0xFF000000 | color.intValue()) : this.timestamp;
        }

        @Override
        public Object invoke(Object obj) {
            return ComposeGraphics.colorBox(this.resolveTimestampForTextRun((TextRun) obj));
        }
    }
}
