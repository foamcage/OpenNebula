package zip.nebula.client.feature.inventoryqol.wardrobe;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.Offset;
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
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.Density;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Collection;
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
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.RangesKt;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.runtime.InventoryPanelModifiers;
import zip.nebula.client.ui.font.MinecraftTextRenderer;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.text.TextRun;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
public final class InventorySkinOverlayView {

    public static final InventorySkinOverlayView INSTANCE = new InventorySkinOverlayView();

    public static final float RATIO;

    public static final float RATIO_PRIMARY;

    public static final float RATIO_SECONDARY;

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final float RATIO_FALLBACK;

    public static final RoundedCornerShape CORNER_SHAPE_PRIMARY;

    public static final TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(7), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(9), null, null, null, 0, 0, null, 16646141, null);

    public static final Map lookupMap;

    public final void applyTimestampHolder(CustomInventoryFeature.InventoryOption inventoryOption, int idx) {
        SnapshotStateList stateList = ((InventorySkinOverlayView.UiStateHolder) MapsKt.getValue(lookupMap, inventoryOption)).getStateList();
        if (stateList.size() >= 48) {
            stateList.remove(0);
        }
        stateList.add(new InventorySkinOverlayView.TimestampHolder(idx, System.nanoTime()));
    }

    public final void applyGuiGraphicsExtractor(GuiGraphicsExtractor graphics, CustomInventoryFeature.InventoryOption inventoryOption, int idx, int index, SkinLayout skinLayout, int offset, Set set) {
        InventorySkinOverlayView.UiStateHolder value = (InventorySkinOverlayView.UiStateHolder) MapsKt.getValue(lookupMap, inventoryOption);
        long nowNanos = System.nanoTime();
        Iterable stateList = value.getStateList();
        boolean flag;
        if (stateList instanceof Collection && ((Collection) stateList).isEmpty()) {
            flag = false;
        } else {
            label52: {
                for (Object item : stateList) {
                    InventorySkinOverlayView.TimestampHolder timestampHolder2 = (InventorySkinOverlayView.TimestampHolder) item;
                    if (nowNanos - timestampHolder2.getTimestamp() > 300000000L) {
                        flag = true;
                        break label52;
                    }
                }
                flag = false;
            }
        }
        if (flag) {
            CollectionsKt.removeAll(value.getStateList(), ((kotlin.jvm.functions.Function1) timestampHolder -> InventorySkinOverlayView.matchesTimestamp(nowNanos, (InventorySkinOverlayView.TimestampHolder) timestampHolder)));
        }
        if (!Objects.equals(value.getUiState(), skinLayout)) {
            value.setUiState(skinLayout);
        }
        value.setCountState(offset);
        if (!Objects.equals(value.getUiStatePrimary(), set)) {
            value.setUiStatePrimary(set);
        }
        Snapshot.Companion.sendApplyNotifications();
        ComposeGuiBridge.valueWithDefaults(graphics, value, (float) (idx - 10), (float) (index - 10), (float) (skinLayout.getWidth() + 20), (float) (skinLayout.getHeight() + 20), ComposeGuiBridge.resolveDensityPrimary(), false, value.getFunction(), 64, null);
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(SkinLayout skinLayout, int idx, Set set, List list, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(70520335);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (((changed & 8) == 0 ? composer2.changed(skinLayout) : composer2.changedInstance(skinLayout)) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= ((changed & 512) == 0 ? composer2.changed(set) : composer2.changedInstance(set)) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= ((changed & 4096) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            index |= composer2.changed(this) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            Object Companion = Modifier.Companion;
            int index2 = 10;
            float dpSize = ComposeUnits.dp((float) index2);
            index2 = (byte) 10;
            Companion = ComposeLayout.offsetDp(((Modifier) Companion), dpSize, ComposeUnits.dp((float) index2));
            index2 = skinLayout.getWidth();
            dpSize = ComposeUnits.dp((float) index2);
            index2 = skinLayout.getHeight();
            Companion = ComposeLayout.sizeWH(((Modifier) Companion), dpSize, ComposeUnits.dp((float) index2));
            byte sizeDp = 6;
            Companion = InventoryPanelModifiers.inventoryPanelBackground(((Modifier) Companion), ComposeUnits.dp((float) sizeDp), composer2, 48);
            double value = 0.5;
            boolean matched = false;
            Modifier modifier = ComposeGraphics.border(((Modifier) Companion), ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), CORNER_SHAPE);
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Composer composer4 = composer2;
            if (skinLayout.isInventory()) {
                composer2.startReplaceGroup(1622077977);
                INSTANCE.renderSection(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1255174887);
                composer2.endReplaceGroup();
            }
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
            composer2.startReplaceGroup(1622081105);
            Iterator it = skinLayout.getCells().iterator();
            int index3 = 0;
            while (it.hasNext()) {
                int index4 = index3++;
                SkinCell skinCell = (SkinCell) it.next();
                Companion = Modifier.Companion;
                int xValue = skinCell.getXValue();
                dpSize = ComposeUnits.dp((float) xValue);
                xValue = skinCell.getYValue();
                Companion = ComposeLayout.offsetDp(((Modifier) Companion), dpSize, ComposeUnits.dp((float) xValue));
                byte sizeDp3 = 18;
                BoxKt.Box(ComposeGraphics.background(ComposeLayout.size(((Modifier) Companion), ComposeUnits.dp((float) sizeDp3)), color, (Shape) skinLayout.getItems().get(index4)), composer4, 0);
            }
            composer4.endReplaceGroup();
            composer4.startReplaceGroup(1622086864);
            for (SkinCell skinCell2 : ((Iterable<SkinCell>)(skinLayout.getCells()))) {
                composer4.startMovableGroup(1622088245, skinCell2.getIndex());
                INSTANCE.renderSection(skinCell2, skinCell2.getIndex() == idx, set.contains(skinCell2.getIndex()), composer4, 3072);
                composer4.endMovableGroup();
            }
            composer4.endReplaceGroup();
            if (list.isEmpty()) {
                composer4.startReplaceGroup(-1254472551);
                composer4.endReplaceGroup();
            } else {
                composer4.startReplaceGroup(-1254738748);
                boolean matched2 = (index & 14) == 4 || (index & 8) != 0 && composer2.changed(skinLayout);
                Object obj = composer4.rememberedValue();
                if (!matched2 && obj != Composer.Companion.getEmpty()) {
                    Companion = obj;
                } else {
                    Iterable cells = skinLayout.getCells();
                    int index5 = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(cells, 10)), 16);
                    Object map = new LinkedHashMap(index5);
                    for (Object item : cells) {
                        SkinCell skinCell3 = (SkinCell) item;
                        ((Map) map).put(skinCell3.getIndex(), item);
                    }
                    composer4.updateRememberedValue(map);
                    Companion = ((map));
                }
                Map map2 = (Map) Companion;
                for (InventorySkinOverlayView.TimestampHolder timestampHolder : ((Iterable<InventorySkinOverlayView.TimestampHolder>)(list))) {
                    composer4.startReplaceGroup(-1254615213);
                    SkinCell skinCell4 = (SkinCell) map2.get(timestampHolder.getCount());
                    if (skinCell4 == null) {
                        composer4.endReplaceGroup();
                    } else {
                        SkinCell skinCell5 = skinCell4;
                        composer4.startMovableGroup(1622099175, timestampHolder);
                        INSTANCE.renderSection(skinCell5, composer4, 48);
                        composer4.endMovableGroup();
                        composer4.endReplaceGroup();
                    }
                }
                composer4.endReplaceGroup();
            }
            composer4.startReplaceGroup(1622101600);
            for (SkinLabel skinLabel : ((Iterable<SkinLabel>)(skinLayout.getLabels()))) {
                INSTANCE.renderSection(skinLabel, skinLayout.getWidth(), composer4, 384);
            }
            composer4.endReplaceGroup();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventorySkinOverlayView.composeContent(this, skinLayout, idx, set, list, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1945164485);
        if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
            Modifier Companion = Modifier.Companion;
            short mask = 27;
            float dpSize = ComposeUnits.dp((float) mask);
            mask = (byte) 7;
            Companion = ComposeLayout.offsetDp(Companion, dpSize, ComposeUnits.dp((float) mask));
            mask = (byte) 47;
            dpSize = ComposeUnits.dp((float) mask);
            mask = (byte) 72;
            Companion = ComposeLayout.sizeWH(Companion, dpSize, ComposeUnits.dp((float) mask));
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.3F);
            mask = (byte) 4;
            BoxKt.Box(ComposeGraphics.background(Companion, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) mask))), composer2, 0);
            Painter painter = ComposeImageResources.rememberIconPainter("chevron-right", composer2, 6);
            Modifier Companion2 = Modifier.Companion;
            mask = 138;
            float dpSize2 = ComposeUnits.dp((float) mask);
            byte sizeDp = 31;
            Companion2 = ComposeLayout.offsetDp(Companion2, dpSize2, ComposeUnits.dp((float) sizeDp));
            sizeDp = 10;
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, ComposeLayout.size(Companion2, ComposeUnits.dp((float) sizeDp)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F), composer2, 432 | Painter.$stable, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventorySkinOverlayView.composeContent(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(SkinCell skinCell, boolean flag, boolean flag2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1592971874);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(skinCell) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag2) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            androidx.compose.runtime.State state = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(flag2 ? ComposeGraphics.colorWithAlpha(color, 0.3F) : (flag ? ComposeGraphics.colorWithAlpha(color, 0.16F) : ComposeGraphics.colorWithAlpha(color, 0.0F)), ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(!flag && !flag2 ? ComposeGraphics.colorTransparent() : ComposeGraphics.colorWithAlpha(color, 0.7F), ComposeInteraction.tween(120, 0, null, 6), null, null, composer2, 48, 12);
            Modifier Companion = Modifier.Companion;
            int xValue = skinCell.getXValue();
            float dpSize = ComposeUnits.dp((float) xValue);
            xValue = skinCell.getYValue();
            Companion = ComposeLayout.offsetDp(Companion, dpSize, ComposeUnits.dp((float) xValue));
            byte sizeDp = 18;
            Modifier modifier = ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            if (skinCell.getTint() != 0) {
                composer2.startReplaceGroup(569836253);
                Companion = boxScope.matchParentSize(Modifier.Companion);
                byte sizeDp3 = 1;
                BoxKt.Box(ComposeGraphics.background(ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float) sizeDp3)), CustomInventoryFeature.INSTANCE.resolveTimestampForCount(skinCell.getTint()), CustomInventoryFeature.INSTANCE.getShape()), composer2, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(485170942);
                composer2.endReplaceGroup();
            }
            Companion = ComposeGraphics.background(boxScope.matchParentSize(Modifier.Companion), computeTimestamp(state), CORNER_SHAPE_PRIMARY);
            byte sizeDp4 = 1;
            BoxKt.Box(ComposeGraphics.border(Companion, ComposeUnits.dp((float) sizeDp4), computeTimestampPrimary(state2), CORNER_SHAPE_PRIMARY), composer2, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventorySkinOverlayView.composeContent(this, skinCell, flag, flag2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(SkinCell skinCell, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1131274395);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(skinCell) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            boolean flag = false;
            int index2 = 0;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeInteraction.animatable(0.0F, 0.0F, 2));
            Animatable animatable2 = (Animatable) remembered;
            remembered = Unit.INSTANCE;
            flag = composer2.changedInstance(animatable2);
            index2 = 0;
            Object remembered2 = ComposeStateUtils.remember(composer2, flag, () -> new InventorySkinOverlayView.AnimatableTask(animatable2, null));
            EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer2, 6);
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            remembered = Modifier.Companion;
            index2 = skinCell.getXValue();
            float dpSize = ComposeUnits.dp((float) index2);
            index2 = skinCell.getYValue();
            remembered = ComposeLayout.offsetDp((Modifier) remembered, dpSize, ComposeUnits.dp((float) index2));
            byte sizeDp = 18;
            remembered = ComposeLayout.size((Modifier) remembered, ComposeUnits.dp((float) sizeDp));
            boolean matched = composer2.changedInstance(animatable2) | composer2.changed(color);
            remembered2 = ComposeStateUtils.remember(composer2, matched, () -> ((kotlin.jvm.functions.Function1) drawScope -> InventorySkinOverlayView.onAnimatable(animatable2, color, (androidx.compose.ui.graphics.drawscope.DrawScope) drawScope)));
            BoxKt.Box(DrawModifierKt.drawBehind((Modifier) remembered, (Function1) remembered2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventorySkinOverlayView.composeContent(this, skinCell, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public final void applyDrawScope(DrawScope drawScope, float floatVal, long longVal, long longVal2, long longVal3) {
        float amount = 0.7F * (1.0F - floatVal);
        if (!(amount <= 0.0F)) {
            float amount2 = ComposeGraphics.drawScopeToPx(drawScope, RATIO) * EasingKt.getLinearOutSlowInEasing().transform(floatVal);
            float amount3 = ComposeGraphics.drawScopeToPx(drawScope, RATIO_PRIMARY) + (ComposeGraphics.drawScopeToPx(drawScope, RATIO_SECONDARY) - ComposeGraphics.drawScopeToPx(drawScope, RATIO_PRIMARY)) * floatVal;
            float amount4 = amount2 - amount3 / 2.0F;
            long color = ComposeGraphics.colorWithAlpha(longVal3, amount);
            long val = (long) Float.floatToRawIntBits(amount4);
            long val2 = (long) Float.floatToRawIntBits(amount4);
            long val3 = ComposeUnits.offsetMinus(longVal, ComposeUnits.offset(val << 32 | val2 & 4294967295L));
            int idx = (int) (longVal2 >> 32);
            int index = 0;
            float amount5 = Float.intBitsToFloat(idx) + amount4 * 2.0F;
            index = (int) (longVal2 & 4294967295L);
            float amount6 = Float.intBitsToFloat(index) + amount4 * 2.0F;
            val = (long) Float.floatToRawIntBits(amount5);
            val2 = (long) Float.floatToRawIntBits(amount6);
            long val4 = ComposeUnits.sizeRaw(val << 32 | val2 & 4294967295L);
            amount5 = RangesKt.coerceAtLeast(ComposeGraphics.drawScopeToPx(drawScope, RATIO_FALLBACK) + amount4, 0.0F);
            val = (long) Float.floatToRawIntBits(amount5);
            val2 = (long) Float.floatToRawIntBits(amount5);
            ComposeGraphics.drawRoundRect(drawScope, color, val3, val4, ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L), KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", amount3, 0.0F, 0, 0, null, 30, null), 0.0F, null, 0, 224);
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private void renderSection(SkinLabel skinLabel, int idx, Composer composer2, int primaryChanged) {
        composer2 = composer2.startRestartGroup(1059892295);
        int index = primaryChanged;
        if ((primaryChanged & 6) == 0) {
            index = primaryChanged | (((primaryChanged & 8) == 0 ? composer2.changed(skinLabel) : composer2.changedInstance(skinLabel)) ? 4 : 2);
        }
        if ((primaryChanged & 48) == 0) {
            index |= composer2.changed(idx) ? 32 : 16;
        }
        if ((primaryChanged & 384) == 0) {
            index |= composer2.changed(this) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
            boolean flag = false;
            Object obj = composer2.consume(localDensity);
            Density density = (Density) obj;
            flag = composer2.changed(color);
            obj = composer2.rememberedValue();
            int index2 = 0;
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Function1 consumerCallback = new InventorySkinOverlayView.ConsumerCallback(color);
                composer2.updateRememberedValue(consumerCallback);
                item = consumerCallback;
            }
            Function1 callback = (Function1) item;
            List runs = skinLabel.getRuns();
            boolean matched = composer2.changed(runs) | composer2.changed(color) | composer2.changed(density);
            index2 = 0;
            Object cachedValue = composer2.rememberedValue();
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                float amount = RangesKt.coerceAtLeast((float) Math.rint((double) (0.7777778F * density.getDensity())), 1.0F) / density.getDensity();
                float dpSize = ComposeUnits.dp(amount + 0.0F);
                MinecraftTextRenderer minecraftTextRenderer = new MinecraftTextRenderer(skinLabel.getRuns(), dpSize, density, false, ((kotlin.jvm.functions.Function1) textRun -> InventorySkinOverlayView.resolveCountForFunction(callback, (TextRun) textRun)), null);
                composer2.updateRememberedValue(minecraftTextRenderer);
                item = minecraftTextRenderer;
            }
            MinecraftTextRenderer minecraftTextRenderer2 = (MinecraftTextRenderer) item;
            boolean changed = composer2.changed(minecraftTextRenderer2);
            index2 = 0;
            cachedValue = composer2.rememberedValue();
            if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                AnnotatedString annotatedString = zip.nebula.client.ui.compose.runtime.MinecraftTextRenderer.toAnnotatedStringDefault(skinLabel.getRuns(), null, ((kotlin.jvm.functions.Function2) (_a0, _a1) -> ((MinecraftTextRenderer) (minecraftTextRenderer2)).resolveLabelForTextRun(((zip.nebula.client.util.text.TextRun) _a0), KotlinReflectBridge.unboxInt(_a1))), callback, 1, null);
                composer2.updateRememberedValue(annotatedString);
                item = annotatedString;
            }
            AnnotatedString annotatedString2 = (AnnotatedString) item;
            item = Modifier.Companion;
            int xValue = skinLabel.getXValue();
            index2 = 0;
            float dpSize2 = ComposeUnits.dp((float) xValue);
            int index3 = skinLabel.getYValue() - 1;
            index2 = 0;
            item = ComposeLayout.offsetDp((Modifier) item, dpSize2, ComposeUnits.dp((float) index3));
            int index4 = RangesKt.coerceAtLeast(idx - skinLabel.getXValue() - 4, 0);
            index2 = 0;
            Modifier modifier = ComposeLayout.widthIn((Modifier) item, 0.0F, ComposeUnits.dp((float) index4), 1);
            obj = textStyle;
            index2 = ComposeGraphics.textOverflowEllipsis();
            cachedValue = minecraftTextRenderer2.getLookupMap();
            ComposeUiReflectBridge.TextKt_Text_Z58ophY(annotatedString2, modifier, 0L, null, 0L, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, (Map) cachedValue, null, (TextStyle) obj, composer2, 0, 28032, 167932);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventorySkinOverlayView.composeContent(this, skinLabel, idx, primaryChanged, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final long computeTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final long computeTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final boolean matchesTimestamp(long longVal, InventorySkinOverlayView.TimestampHolder timestampHolder) {
        return longVal - timestampHolder.getTimestamp() > 300000000L;
    }

    public static final Unit composeContent(InventorySkinOverlayView inventorySkinOverlayView, SkinLayout skinLayout, int idx, Set set, List list, int index, Composer composer, int changed) {
        inventorySkinOverlayView.renderSection(skinLayout, idx, set, list, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(InventorySkinOverlayView inventorySkinOverlayView, int idx, Composer composer, int changed) {
        inventorySkinOverlayView.renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(InventorySkinOverlayView inventorySkinOverlayView, SkinCell skinCell, boolean flag, boolean flag2, int idx, Composer composer, int changed) {
        inventorySkinOverlayView.renderSection(skinCell, flag, flag2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onAnimatable(Animatable animatable, long longVal, DrawScope drawScope) {
        INSTANCE.applyDrawScope(drawScope, ((Number) animatable.getValue()).floatValue(), ComposeUnits.offsetZero(), ComposeGraphics.drawScopeSize(drawScope), longVal);
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(InventorySkinOverlayView inventorySkinOverlayView, SkinCell skinCell, int idx, Composer composer, int changed) {
        inventorySkinOverlayView.renderSection(skinCell, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCountForFunction(Function1 callback, TextRun textRun) {
        return ComposeGraphicsReflectBridge.ColorKt_toArgb_8_81llA(ComposeGraphics.colorUnbox((Color) callback.invoke(textRun))) & 16777215;
    }

    public static final Unit composeContent(InventorySkinOverlayView inventorySkinOverlayView, SkinLabel skinLabel, int idx, int index, Composer composer, int changed) {
        inventorySkinOverlayView.renderSection(skinLabel, idx, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final void processInventorySkinOverlayView(InventorySkinOverlayView inventorySkinOverlayView, SkinLayout skinLayout, int idx, Set set, List list, Composer composer, int changed) {
        inventorySkinOverlayView.renderSection(skinLayout, idx, set, list, composer, changed);
    }

    static {
        byte byteVal = 4;
        RATIO = ComposeUnits.dp((float) byteVal);
        double doubleVal = 1.5;
        RATIO_PRIMARY = ComposeUnits.dp((float) doubleVal + 0.0F);
        double doubleVal2 = 0.5;
        RATIO_SECONDARY = ComposeUnits.dp((float) doubleVal2 + 0.0F);
        byteVal = 6;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        byteVal = 3;
        RATIO_FALLBACK = ComposeUnits.dp((float) byteVal);
        CORNER_SHAPE_PRIMARY = ComposeGraphics.roundedCornerShape(RATIO_FALLBACK);
        Iterable entries = CustomInventoryFeature.InventoryOption.getEntries();
        LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries, 10)), 16));
        Map map2 = map;
        for (Object item : entries) {
            CustomInventoryFeature.InventoryOption inventoryOption = (CustomInventoryFeature.InventoryOption) item;
            InventorySkinOverlayView.UiStateHolder uiStateHolder = new InventorySkinOverlayView.UiStateHolder();
            map2.put(item, uiStateHolder);
        }
        lookupMap = map2;
    }

    public static final class TimestampHolder {

        public final int count;

        public final long timestamp;

        public TimestampHolder(int count2, long timestamp2) {
            this.count = count2;
            this.timestamp = timestamp2;
        }

        public final int getCount() {
            return this.count;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }
    }

    public static final class AnimatableTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Animatable animatable;

        public AnimatableTask(Animatable animatable2, Continuation continuation) {
            super(2, continuation);
            this.animatable = animatable2;
        }

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    Animatable animatable2 = this.animatable;
                    Float amount = Float.valueOf(1.0F);
                    AnimationSpec animationSpec = ComposeInteraction.tween(300, 0, EasingKt.getLinearEasing(), 2);
                    Continuation continuation = this;
                    this.label = 1;
                    if (ComposeInteraction.animateTo(animatable2, amount, animationSpec, null, null, 12, continuation) == coroutineSuspended) {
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

        public final Function2 function = ComposableLambdaKt.composableLambdaInstance(670937348, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventorySkinOverlayView.UiStateHolder.composeContentPrimary(this, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

        public final SkinLayout getUiState() {
            androidx.compose.runtime.State uiState2 = this.uiState;
            return (SkinLayout) uiState2.getValue();
        }

        public final void setUiState(SkinLayout skinLayout) {
            MutableState uiState2 = this.uiState;
            uiState2.setValue(skinLayout);
        }

        public final int getCountState() {
            IntState countState2 = this.countState;
            return countState2.getIntValue();
        }

        public final void setCountState(int idx) {
            MutableIntState countState2 = this.countState;
            countState2.setIntValue(idx);
        }

        public final Set getUiStatePrimary() {
            androidx.compose.runtime.State uiStatePrimary2 = this.uiStatePrimary;
            return (Set) uiStatePrimary2.getValue();
        }

        public final void setUiStatePrimary(Set set) {
            MutableState uiStatePrimary2 = this.uiStatePrimary;
            uiStatePrimary2.setValue(set);
        }

        public final SnapshotStateList getStateList() {
            return this.stateList;
        }

        public final Function2 getFunction() {
            return this.function;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit composeContent(InventorySkinOverlayView.UiStateHolder uiStateHolder, Composer composer, int idx) {
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                SkinLayout uiState2 = uiStateHolder.getUiState();
                if (uiState2 == null) {
                    composer.startReplaceGroup(-1360427441);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1360427440);
                    InventorySkinOverlayView.processInventorySkinOverlayView(InventorySkinOverlayView.INSTANCE, uiState2, uiStateHolder.getCountState(), uiStateHolder.getUiStatePrimary(), uiStateHolder.stateList, composer, 24576);
                    composer.endReplaceGroup();
                }
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }

        @Composable
        @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
        public static final Unit composeContentPrimary(InventorySkinOverlayView.UiStateHolder uiStateHolder, Composer composer2, int idx) {
            if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
                NebulaTheme.provideTheme(null, null, null, ComposableLambdaKt.rememberComposableLambda(-1807648632, true, ((kotlin.jvm.functions.Function2) (composer, number) -> InventorySkinOverlayView.UiStateHolder.composeContent(uiStateHolder, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3072, 7);
            } else {
                composer2.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }


    public static final class ConsumerCallback implements Function1 {

        public final long timestamp;

        public ConsumerCallback(long timestamp2) {
            this.timestamp = timestamp2;
        }

        public final long resolveTimestampForTextRun(TextRun textRun) {
            Integer color = textRun.getColor();
            long val;
            if (color != null) {
                int idx = color.intValue();
                val = ColorKt.Color(0xFF000000 | idx);
            } else {
                val = this.timestamp;
            }
            return val;
        }

        @Override
        public Object invoke(Object obj) {
            return ComposeGraphics.colorBox(this.resolveTimestampForTextRun((TextRun) obj));
        }
    }
}
