package zip.nebula.client.ui.widget.input;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.config.setting.ConflictEntry;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class KeybindConflictBanner {

    public static final long WARNING_AMBER_COLOR = ColorKt.Color(4294286859L);

    public static final long resolveConflictColor(HotmValidationSeverity hotmValidationSeverity, Composer composer, int idx) {
        return switch(hotmValidationSeverity) {
            case BLOCKED ->
                {
                    composer.startReplaceGroup(2096867977);
                    long color = ThemeColors.INSTANCE.error(composer, 6);
                    composer.endReplaceGroup();
                    yield color;
                }
            case WARNING ->
                {
                    composer.startReplaceGroup(2096869231);
                    composer.endReplaceGroup();
                    yield WARNING_AMBER_COLOR;
                }
            default ->
                {
                    composer.startReplaceGroup(2096866102);
                    composer.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
        };
    }

    public static final void renderConflictBanner(ConflictInfo conflictInfo, float floatVal, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(443954496);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(conflictInfo) : composer2.changedInstance(conflictInfo)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(floatVal) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                byte sizeDp = 20;
                floatVal = ComposeUnits.dp((float) sizeDp);
            }
            long val = resolveConflictColor(conflictInfo.getSeverity(), composer2, 0);
            String str = switch(conflictInfo.getSeverity()) {
                case BLOCKED ->
                    "circle-x";
                case WARNING ->
                    "alert-triangle";
                default ->
                    throw new NoWhenBranchMatchedException();
            };
            Iterable entries = conflictInfo.getEntries();
            CharSequence text = ", ";
            byte sizeDp2 = 0;
            byte sizeDp3 = 0;
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item2 = null;
                byte sizeDp4 = 0;
                Object item3 = null;
                Object item4 = null;
                CharSequence text2 = text;
                Iterable iterable = entries;
                Function1 callback = conflictEntry -> KeybindConflictBanner.formatConflictTarget((ConflictEntry) conflictEntry);
                entries = iterable;
                text = text2;
                composer2.updateRememberedValue(callback);
                item = callback;
            } else {
                item = cachedValue;
            }
            String formatted = KotlinStringUtils.joinToString(entries, text, (Function1) item);
            String text3 = switch(conflictInfo.getSeverity()) {
                case BLOCKED ->
                    "Macro keybind conflict with " + formatted;
                case WARNING ->
                    "Keybind conflict with " + formatted;
                default ->
                    throw new NoWhenBranchMatchedException();
            };
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp2 = 12;
            sizeDp3 = 0;
            Modifier modifier2 = ComposeLayout.paddingLTRB(modifier, floatVal, 0.0F, floatVal, ComposeUnits.dp((float) sizeDp2), 2);
            sizeDp3 = 6;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            cachedValue = Alignment.Companion.getTop();
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, (Vertical) cachedValue, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            Painter painter = ComposeImageResources.rememberIconPainter(str, composer2, 0);
            Modifier Companion = Modifier.Companion;
            byte sizeDp5 = 2;
            Modifier modifier4 = ComposeLayout.paddingLTRB(Companion, 0.0F, ComposeUnits.dp((float) sizeDp5), 0.0F, 0.0F, 13);
            sizeDp5 = 13;
            Modifier modifier5 = ComposeLayout.size(modifier4, ComposeUnits.dp((float) sizeDp5));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier5, val, composer2, 432 | Painter.$stable, 0);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp = TextUnitKt.getSp(12);
            long sp2 = TextUnitKt.getSp(16);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text3, null, val, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 24576, 48, 129002);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final float captured1 = floatVal;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeybindConflictBanner.recomposeConflictBanner(conflictInfo, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final CharSequence formatConflictTarget(ConflictEntry conflictEntry) {
        return conflictEntry.getSettingName() + " (" + conflictEntry.getModuleName() + ")";
    }

    public static final Unit recomposeConflictBanner(ConflictInfo conflictInfo, float floatVal, int idx, int index, Composer composer, int changed) {
        renderConflictBanner(conflictInfo, floatVal, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    
}
