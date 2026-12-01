package zip.nebula.client.ui.widget.surface;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.ui.compose.runtime.InfoSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
public final class NoticeBannerWidget {

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final long TIMESTAMP = ColorKt.Color(4294286859L);

    public static final void renderSection(InfoSettingState infoSettingState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(2141645684);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(infoSettingState) : composer2.changedInstance(infoSettingState)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            androidx.compose.runtime.State state = infoSettingState.observeAsState(composer2, InfoSettingState.COMPOSE_STABILITY | 14 & index);
            String displayText = infoSettingState.getDisplayText();
            boolean flag = composer2.changed(state) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(infoSettingState));
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> ((kotlin.jvm.functions.Function0) () -> NoticeBannerWidget.resolveTarget(infoSettingState, state)));
            remembered = (Function0) remembered;
            byte sizeDp = 100;
            flag = false;
            NebulaUiPrimitives.renderSection(displayText, (Function0) remembered, ComposeLayout.widthIn(modifier, ComposeUnits.dp((float) sizeDp), 0.0F, 2), null, ButtonStyleVariant.Primary, false, composer2, 24576, 40);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured1 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NoticeBannerWidget.renderContentAlt(infoSettingState, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final Function0 getActionCallback(androidx.compose.runtime.State state) {
        return (Function0) state.getValue();
    }

    public static final Unit renderContent(BannerSettingState bannerSettingState, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSectionAlt(bannerSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    static {
        byte byteVal = 8;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
    }

    public static final long rememberUiValue(BannerSetting.BannerLevel bannerLevel, Composer composer, int idx) {
        return switch(bannerLevel) {
            case INFO ->
                {
                    composer.startReplaceGroup(-615905459);
                    long color = ThemeColors.INSTANCE.primary(composer, 6);
                    composer.endReplaceGroup();
                    yield color;
                }
            case WARNING ->
                {
                    composer.startReplaceGroup(-615903700);
                    composer.endReplaceGroup();
                    yield TIMESTAMP;
                }
            case ERROR ->
                {
                    composer.startReplaceGroup(-615901658);
                    long color2 = ThemeColors.INSTANCE.error(composer, 6);
                    composer.endReplaceGroup();
                    yield color2;
                }
            default ->
                {
                    composer.startReplaceGroup(-615907325);
                    composer.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
        };
    }

    public static final Unit resolveTarget(InfoSettingState infoSettingState, androidx.compose.runtime.State state) {
        getActionCallback(state).invoke();
        infoSettingState.refresh();
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(InfoSettingState infoSettingState, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(infoSettingState, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final void renderSectionAlt(BannerSettingState bannerSettingState, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(576817108);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(bannerSettingState) : composer2.changedInstance(bannerSettingState)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            BannerSetting.BannerLevel bannerSeverity = bannerSettingState.getBannerSeverity();
            String name = bannerSettingState.getSetting().getName();
            String description = bannerSettingState.getSetting().getDescription();
            long val = rememberUiValue(bannerSeverity, composer2, 0);
            String str = switch(bannerSeverity) {
                case INFO ->
                    "info";
                case WARNING ->
                    "alert-triangle";
                case ERROR ->
                    "circle-x";
                default ->
                    throw new NoWhenBranchMatchedException();
            };
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), CORNER_SHAPE), ComposeGraphics.colorWithAlpha(val, 0.08F), null, 2);
            byte sizeDp = 1;
            byte sizeDp2 = 0;
            modifier2 = ComposeGraphics.border(modifier2, ComposeUnits.dp((float) sizeDp), ComposeGraphics.colorWithAlpha(val, 0.22F), CORNER_SHAPE);
            sizeDp = 14;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 12;
            sizeDp2 = 0;
            Modifier modifier3 = ComposeLayout.paddingHV(modifier2, dpSize, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 12;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Vertical top = Alignment.Companion.getTop();
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            int index2 = 112 & mask << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Painter painter = ComposeImageResources.rememberIconPainter(str, composer2, 0);
            modifier2 = Modifier.Companion;
            byte sizeDp3 = 1;
            modifier2 = ComposeLayout.paddingLTRB(modifier2, 0.0F, ComposeUnits.dp((float) sizeDp3), 0.0F, 0.0F, 13);
            sizeDp3 = 16;
            Modifier modifier5 = ComposeLayout.size(modifier2, ComposeUnits.dp((float) sizeDp3));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier5, val, composer2, 432 | Painter.$stable, 0);
            Modifier modifier6 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp4 = 3;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            byte sizeDp5 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            int index4 = 112 & sizeDp5 << 3;
            int index5 = 896 & index4 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier6);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(18);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, val, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 48, 129002);
            if (description != null) {
                composer2.startReplaceGroup(1073421360);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
                long sp3 = TextUnitKt.getSp(12);
                long sp4 = TextUnitKt.getSp(16);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(description, null, color, null, sp3, null, null, null, 0L, null, null, sp4, 0, false, 0, 0, null, body_style, composer2, 24576, 48, 129002);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1073673576);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NoticeBannerWidget.renderContent(bannerSettingState, captured2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    
}
