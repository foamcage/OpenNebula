package zip.nebula.client.feature.dungeonutils.leap;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.text.StringsKt;
import net.minecraft.world.entity.player.PlayerSkin;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class SpiritLeapCardGrid {

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderPanel(SpiritLeapView spiritLeapView, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(475856484);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(spiritLeapView) : composer2.changedInstance(spiritLeapView)) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            RoundedCornerShape primary_corner_shape = NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE();
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.38F), null, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp = 48;
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Modifier Companion = Modifier.Companion;
            short mask = 408;
            float dpSize = ComposeUnits.dp((float) mask);
            mask = 208;
            Companion = ComposeLayout.sizeWH(Companion, dpSize, ComposeUnits.dp((float) mask));
            byte sizeDp2 = 10;
            Companion = ComposeGraphics.background(ComposeUiReflectBridge.ShadowKt_shadow_s4CzXII$default(Companion, ComposeUnits.dp((float) sizeDp2), primary_corner_shape, false, 0L, 0L, 28, null), ThemeColors.INSTANCE.background(composer2, 6), primary_corner_shape);
            double value = 0.75;
            boolean matched = false;
            Modifier modifier3 = ComposeGraphics.border(Companion, ComposeUnits.dp((float) value + 0.0F), ThemeColors.INSTANCE.divider(composer2, 6), primary_corner_shape);
            byte sizeDp3 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            Composer composer5 = composer2;
            composer2.startReplaceGroup(-664057404);
            Iterable cards = spiritLeapView.getCards();
            int index2 = 0;
            for (Object item : cards) {
                int index3 = index2++;
                if (index3 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                SpiritLeapCard spiritLeapCard = (SpiritLeapCard) item;
                composer5.startMovableGroup(-1778690696, composer5.joinKey(index3, spiritLeapCard != null ? spiritLeapCard.getName() : null));
                boolean matched2 = spiritLeapView.getHovered() == index3;
                boolean matched3 = Objects.equals(spiritLeapView.getPendingName(), spiritLeapCard != null ? spiritLeapCard.getName() : null) && spiritLeapCard != null;
                Modifier Companion2 = Modifier.Companion;
                int index4 = 12 + index3 % 2 * 198;
                float dpSize2 = ComposeUnits.dp((float) index4);
                index4 = 12 + index3 / 2 * 98;
                Companion2 = ComposeLayout.absoluteOffsetDp(Companion2, dpSize2, ComposeUnits.dp((float) index4));
                short mask2 = 186;
                dpSize2 = ComposeUnits.dp((float) mask2);
                byte sizeDp4 = 86;
                renderPanel(spiritLeapCard, matched2, matched3, ComposeLayout.sizeWH(Companion2, dpSize2, ComposeUnits.dp((float) sizeDp4)), composer5, 0);
                composer5.endMovableGroup();
            }
            composer5.endReplaceGroup();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SpiritLeapCardGrid.renderPanel(spiritLeapView, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderPanel(SpiritLeapCard spiritLeapCard, boolean flag, boolean flag2, Modifier modifier, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1778773573);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(spiritLeapCard) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(flag2) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            RoundedCornerShape corner_shape = NebulaUiPrimitives.getCORNER_SHAPE();
            boolean matched = spiritLeapCard != null && !spiritLeapCard.isDead() && spiritLeapCard.isAvailable();
            boolean matched2 = flag2 || flag && matched;
            long val;
            if (spiritLeapCard == null) {
                composer2.startReplaceGroup(-4410398);
                long color = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-4409972);
                composer2.endReplaceGroup();
                val = ColorKt.Color(spiritLeapCard.getColor());
            }
            long val2 = val;
            if (flag2) {
                composer2.startReplaceGroup(-4407090);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.12F);
                composer2.endReplaceGroup();
                val = color2;
            } else if (flag && matched) {
                composer2.startReplaceGroup(-4404722);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.06F);
                composer2.endReplaceGroup();
                val = color3;
            } else {
                composer2.startReplaceGroup(-4403386);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            long val3 = val;
            Modifier modifier2 = ComposeGraphics.background(ComposeGraphics.background(modifier, ThemeColors.INSTANCE.surfaceVariant(composer2, 6), corner_shape), val3, corner_shape);
            float amount;
            if (matched2) {
                byte sizeDp = 1;
                amount = ComposeUnits.dp((float) sizeDp);
            } else {
                double value = 0.5;
                amount = ComposeUnits.dp((float) value + 0.0F);
            }
            long val4;
            if (matched2) {
                composer2.startReplaceGroup(-4397496);
                long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color4;
            } else {
                composer2.startReplaceGroup(-4396510);
                long color5 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color5;
            }
            Modifier modifier3 = ComposeGraphics.border(modifier2, amount, val4, corner_shape);
            byte sizeDp2 = 10;
            Modifier modifier4 = ComposeLayout.paddingAll(modifier3, ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier4);
            composer2.startReplaceGroup(-1768214101);
            if (spiritLeapCard == null) {
                composer2.startReplaceGroup(-1768276815);
                Modifier modifier6 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                Alignment center = Alignment.Companion.getCenter();
                byte sizeDp4 = 54;
                boolean matched3 = false;
                MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(center, matched3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Empty position", null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(11), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(14), null, null, null, 0, 0, null, 16646141, null), composer2, 6, 0, 131066);
                composer2.endNode();
                composer2.endReplaceGroup();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1767988515);
                composer2.endReplaceGroup();
                Modifier modifier8 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                byte sizeDp5 = 40;
                Modifier modifier9 = ComposeLayout.height(modifier8, ComposeUnits.dp((float) sizeDp5));
                androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
                byte sizeDp6 = 8;
                short mask = 0;
                HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
                androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
                short mask2 = 438;
                MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier9);
                RowScope rowScope = RowScopeInstance.INSTANCE;
                byte sizeDp7 = 4;
                byte sizeDp8 = 0;
                RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp7));
                Modifier Companion = Modifier.Companion;
                sizeDp7 = 38;
                sizeDp8 = 0;
                Modifier modifier11 = ComposeGraphics.backgroundDefault(ComposeGraphicsReflectBridge.GraphicsLayerModifierKt_graphicsLayer_56HxDYs$default(ComposeLayout.size(Companion, ComposeUnits.dp((float) sizeDp7)), 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0L, roundedCornerShape, true, null, 0L, 0L, ComposeGraphicsReflectBridge.CompositingStrategy$Companion_getOffscreen__NrFUSI(androidx.compose.ui.graphics.CompositingStrategy.Companion), 0, null, null, 976895, null), ComposeGraphics.colorWithAlpha(val2, 0.12F), null, 2);
                double value2 = 0.75;
                boolean matched4 = false;
                Modifier modifier12 = ComposeGraphics.border(modifier11, ComposeUnits.dp((float) value2 + 0.0F), ComposeGraphics.colorWithAlpha(val2, 0.5F), roundedCornerShape);
                Alignment center2 = Alignment.Companion.getCenter();
                byte sizeDp9 = 48;
                matched4 = false;
                MeasurePolicy measurePolicy4 = BoxKt.maybeCachedBoxMeasurePolicy(center2, matched4);
                int index2 = 112 & sizeDp9 << 3;
                int index3 = 896 & index2 << 6;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier12);
                if (spiritLeapCard.getSkin() != null) {
                    composer2.startReplaceGroup(508957942);
                    Modifier modifier14 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                    boolean changed = composer2.changedInstance(spiritLeapCard);
                    Object obj = composer2.rememberedValue();
                    Object item;
                    if (!changed && obj != Composer.Companion.getEmpty()) {
                        item = obj;
                    } else {
                        Modifier modifier15 = modifier14;
                        Function0 action = () -> SpiritLeapCardGrid.resolvePlayerSkin(spiritLeapCard);
                        modifier14 = modifier15;
                        Function0 action2 = action;
                        composer2.updateRememberedValue(action2);
                        item = action2;
                    }
                    BoxKt.Box(ComposeGuiBridge.resolveModifier(modifier14, (Function0) item), composer2, 0);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(508960594);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(StringsKt.take(spiritLeapCard.getClassName(), 1), null, val2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(18), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(22), null, null, null, 0, 0, null, 16646141, null), composer2, 0, 0, 131066);
                    composer2.endReplaceGroup();
                }
                if (spiritLeapCard.isDead()) {
                    composer2.startReplaceGroup(508965383);
                    BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.6F), null, 2), composer2, 0);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-1401869273);
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                Modifier modifier16 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                sizeDp8 = 2;
                matched4 = false;
                Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp8));
                sizeDp9 = 48;
                Horizontal start2 = Alignment.Companion.getStart();
                measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp9 >> 3 | 112 & sizeDp9 >> 3);
                index2 = 112 & sizeDp9 << 3;
                index3 = 896 & index2 << 6;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier16);
                String name = spiritLeapCard.getName();
                if (spiritLeapCard.isDead()) {
                    composer2.startReplaceGroup(-1754461736);
                    long color6 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                    composer2.endReplaceGroup();
                    val = color6;
                } else {
                    composer2.startReplaceGroup(-1754460746);
                    long color7 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                    composer2.endReplaceGroup();
                    val = color7;
                }
                long val5 = val;
                TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), 0L, TextUnitKt.getSp(12), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(16), null, null, null, 0, 0, null, 16646141, null);
                int index4 = ComposeGraphics.textOverflowEllipsis();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, val5, null, 0L, null, null, null, 0L, null, null, 0L, index4, false, 1, 0, null, textStyle, composer2, 0, 24960, 110586);
                name = spiritLeapCard.getClassName();
                TextStyle textStyle2 = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(10), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(13), null, null, null, 0, 0, null, 16646141, null);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, val2, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer2, 0, 24576, 114682);
                composer2.endNode();
                composer2.endNode();
                Modifier Companion2 = Modifier.Companion;
                byte sizeDp10 = 8;
                SpacerKt.Spacer(ComposeLayout.height(Companion2, ComposeUnits.dp((float) sizeDp10)), composer2, 6);
                modifier9 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                androidx.compose.ui.Alignment.Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
                mask = 390;
                androidx.compose.foundation.layout.Arrangement.Horizontal start3 = Arrangement.INSTANCE.getStart();
                MeasurePolicy measurePolicy5 = RowKt.rowMeasurePolicy(start3, centerVertically2, composer2, 14 & mask >> 3 | 112 & mask >> 3);
                int index5 = 112 & mask << 3;
                int index6 = 896 & index5 << 6;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, modifier9);
                RowScope rowScope2 = RowScopeInstance.INSTANCE;
                String str = spiritLeapCard.isDead() ? "DEAD" : (flag2 ? "SELECTED" : (!spiritLeapCard.isAvailable() ? "WAITING FOR MENU" : (spiritLeapCard.isDoorOpener() ? "LAST DOOR OPENER" : "READY")));
                Modifier modifier18 = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
                if (spiritLeapCard.isDead()) {
                    composer2.startReplaceGroup(1043146416);
                    long color8 = ThemeColors.INSTANCE.error(composer2, 6);
                    composer2.endReplaceGroup();
                    val = color8;
                } else if (!spiritLeapCard.isDoorOpener() && !flag2) {
                    composer2.startReplaceGroup(1043149207);
                    long color9 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                    composer2.endReplaceGroup();
                    val = color9;
                } else {
                    composer2.startReplaceGroup(1043148215);
                    long color10 = ThemeColors.INSTANCE.primary(composer2, 6);
                    composer2.endReplaceGroup();
                    val = color10;
                }
                long val6 = val;
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long sp = TextUnitKt.getSp(7);
                long sp2 = TextUnitKt.getSp(10);
                long sp3 = TextUnitKt.getSp(0.2);
                TextStyle textStyle3 = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(body_medium_style, 0L, sp, null, null, null, null, null, sp3, null, null, null, 0L, null, null, null, 0, 0, sp2, null, null, null, 0, 0, null, 16646013, null);
                int index7 = ComposeGraphics.textOverflowEllipsis();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier18, val6, null, 0L, null, null, null, 0L, null, null, 0L, index7, false, 1, 0, null, textStyle3, composer2, 0, 24960, 110584);
                if (spiritLeapCard.getKey().length() > 0) {
                    composer2.startReplaceGroup(-2021889005);
                    String key = spiritLeapCard.getKey();
                    Modifier Companion3 = Modifier.Companion;
                    byte sizeDp11 = 68;
                    Modifier modifier19 = ComposeLayout.widthIn(Companion3, 0.0F, ComposeUnits.dp((float) sizeDp11), 1);
                    long color11 = ThemeColors.INSTANCE.background(composer2, 6);
                    sizeDp11 = 4;
                    Modifier modifier20 = ComposeGraphics.background(modifier19, color11, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp11)));
                    sizeDp11 = 4;
                    amount = ComposeUnits.dp((float) sizeDp11);
                    sizeDp11 = 1;
                    Modifier modifier21 = ComposeLayout.paddingHV(modifier20, amount, ComposeUnits.dp((float) sizeDp11));
                    long color12 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                    body_medium_style = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getMONO_STYLE(), 0L, TextUnitKt.getSp(8), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, TextUnitKt.getSp(10), null, null, null, 0, 0, null, 16646141, null);
                    int ellipsis = ComposeGraphics.textOverflowEllipsis();
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(key, modifier21, color12, null, 0L, null, null, null, 0L, null, null, 0L, ellipsis, false, 1, 0, null, body_medium_style, composer2, 0, 24960, 110584);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-2021576680);
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> SpiritLeapCardGrid.renderPanel(spiritLeapCard, flag, flag2, modifier, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderPanel(SpiritLeapView spiritLeapView, int idx, Composer composer, int changed) {
        renderPanel(spiritLeapView, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final PlayerSkin resolvePlayerSkin(SpiritLeapCard spiritLeapCard) {
        return spiritLeapCard.getSkin();
    }

    public static final Unit renderPanel(SpiritLeapCard spiritLeapCard, boolean flag, boolean flag2, Modifier modifier, int idx, Composer composer, int changed) {
        renderPanel(spiritLeapCard, flag, flag2, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }
}
