package zip.nebula.client.ui.theme;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposablesKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.ComposedModifierKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.node.ComposeUiNode;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.CharsKt;
import kotlin.text.StringsKt;
import zip.nebula.client.config.ClientGeneralSettings;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.ui.compose.runtime.BooleanSettingState;
import zip.nebula.client.ui.compose.runtime.InfoSettingState;
import zip.nebula.client.ui.compose.runtime.MultiSelectSettingState;
import zip.nebula.client.ui.compose.runtime.SelectorSettingState;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.ModuleSettingsView;
import zip.nebula.client.ui.widget.surface.BannerSettingState;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.input.ChipItem;
import zip.nebula.client.ui.widget.input.ColorPickerWidget;
import zip.nebula.client.ui.widget.input.ColorSettingDescriptor;
import zip.nebula.client.ui.widget.core.CustomScrollbarContainer;
import zip.nebula.client.ui.widget.core.DurationSettingDescriptor;
import zip.nebula.client.ui.widget.input.NebulaDropdownMenu;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.NumberRangeSettingDescriptor;
import zip.nebula.client.ui.widget.input.SearchInputField;
import zip.nebula.client.ui.widget.surface.SettingPanelRenderer;
import zip.nebula.client.ui.widget.core.SettingWidgetFactory;
import zip.nebula.client.ui.widget.core.StringListSettingState;
import zip.nebula.client.ui.widget.core.StringSettingState;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ThemeEditorView {

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final List items;

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1217601271);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(action) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                item = CustomThemeRepository.INSTANCE.getState();
                if (item == null) {
                    item = (CustomTheme) CollectionsKt.firstOrNull(CustomThemeRepository.INSTANCE.getItems());
                    if (item == null) {
                        item = CustomTheme.Companion.invokeWithDefaults(CustomTheme.COMPANION, null, 1, null);
                    }
                }
                CustomTheme customTheme = (CustomTheme) item;
                composer2.updateRememberedValue(customTheme);
                item = customTheme;
            } else {
                item = obj;
            }
            CustomTheme customTheme2 = (CustomTheme) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(customTheme2));
            MutableState state2 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(true));
            MutableState state4 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(null));
            MutableState state6 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            obj = (MutableState) item;
            final androidx.compose.runtime.MutableState captured1 = (MutableState) obj;
            NebulaTheme.provideTheme(null, null, null, ComposableLambdaKt.rememberComposableLambda(-1449927027, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ThemeEditorView.composeContent(action, state2, state6, captured1, state4, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3072, 7);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemeEditorView.composeContent(action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(CustomTheme customTheme, Function1 callback, Function0 action, Function1 callback2, Function0 action2, Function0 action3, String str2, boolean flag, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1237278410);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(customTheme) : composer2.changedInstance(customTheme)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback2) ? 2048 : 1024;
        }
        if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(action2) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(action3) ? 131072 : 65536;
        }
        if ((idx & 1572864) == 0) {
            index |= composer2.changed(str2) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index |= composer2.changed(flag) ? 8388608 : 4194304;
        }
        if (composer2.shouldExecute((index & 4793491) != 4793490, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 390;
            Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            int index2 = 0;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp = 4;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            short mask2 = 48;
            androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            int index3 = 112 & mask2 << 3;
            int index4 = 896 & index3 << 6;
            int index5 = 0;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(22);
            long sp2 = TextUnitKt.getSp(28);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Theme Editor", null, color, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, title_style, composer2, 24582, 48, 129002);
            title_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Edit colors and watch the preview update", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, title_style, composer2, 24582, 0, 131050);
            composer2.endNode();
            sizeDp = 8;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            mask2 = 432;
            modifier3 = Modifier.Companion;
            measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically2, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            index3 = 112 & mask2 << 3;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            renderSectionAlt(callback2, composer2, 14 & index >> 9);
            NebulaUiPrimitives.renderSection("New", action, null, null, null, false, composer2, 6 | 112 & index >> 3, 60);
            NebulaUiPrimitives.renderSection("Save", action2, null, null, ButtonStyleVariant.Primary, false, composer2, 24582 | 112 & index >> 9, 44);
            NebulaUiPrimitives.renderSection("Back", action3, null, null, ButtonStyleVariant.Ghost, false, composer2, 24582 | 112 & index >> 12, 44);
            composer2.endNode();
            composer2.endNode();
            modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Vertical bottom = Alignment.Companion.getBottom();
            byte sizeDp2 = 16;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Horizontal horizontal2 = horizontalOrVertical;
            short mask3 = 438;
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal2, bottom, composer2, 14 & mask3 >> 3 | 112 & mask3 >> 3);
            int index6 = 112 & mask3 << 3;
            index2 = 896 & index6 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier);
            Modifier Companion = Modifier.Companion;
            short mask4 = 510;
            byte sizeDp3 = 0;
            Modifier modifier6 = ComposeLayout.width(Companion, ComposeUnits.dp((float) mask4));
            sizeDp3 = 6;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            byte sizeDp4 = 54;
            androidx.compose.ui.Alignment.Horizontal start3 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical2, start3, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            int index7 = 112 & sizeDp4 << 3;
            index5 = 896 & index7 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier6);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp3 = TextUnitKt.getSp(12);
            long sp4 = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Theme name", null, color2, null, sp3, null, null, null, 0L, null, null, sp4, 0, false, 0, 0, null, body_medium_style, composer2, 24582, 48, 129002);
            String name = customTheme.getName();
            boolean matched = (index & 112) == 32 | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(customTheme));
            Object remembered = ComposeStateUtils.remember(composer2, matched, () -> ((kotlin.jvm.functions.Function1) str -> ThemeEditorView.onFunction(callback, customTheme, (java.lang.String) str)));
            NebulaUiPrimitives.renderSection(name, (Function1) remembered, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), null, null, false, false, null, 0, null, null, null, null, null, composer2, 384, 0, 16376);
            composer2.endNode();
            if (str2 != null) {
                composer2.startReplaceGroup(114414351);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long val;
                if (flag) {
                    composer2.startReplaceGroup(1666263189);
                    long color3 = ThemeColors.INSTANCE.error(composer2, 6);
                    composer2.endReplaceGroup();
                    val = color3;
                } else {
                    composer2.startReplaceGroup(1666263964);
                    long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
                    composer2.endReplaceGroup();
                    val = color4;
                }
                long val2 = val;
                long sp5 = TextUnitKt.getSp(12);
                Companion = Modifier.Companion;
                byte sizeDp5 = 6;
                Modifier modifier8 = ComposeLayout.paddingLTRB(Companion, 0.0F, 0.0F, 0.0F, ComposeUnits.dp((float) sizeDp5), 7);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, modifier8, val2, null, sp5, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24624 | 14 & index >> 18, 0, 131048);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(114704883);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemeEditorView.composeContent(customTheme, callback, action, callback2, action2, action3, str2, flag, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSectionAlt(Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1489967091);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(callback) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                item = state;
            } else {
                item = obj;
            }
            MutableState state2 = (MutableState) item;
            sizeDp = 0;
            Modifier Companion = Modifier.Companion;
            Alignment topStart = Alignment.Companion.getTopStart();
            flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            item = "Load Theme";
            Object cachedValue = composer2.rememberedValue();
            short mask = 0;
            Object item2;
            if (cachedValue == Composer.Companion.getEmpty()) {
                String str = "Load Theme";
                item2 = ((kotlin.jvm.functions.Function0) () -> ThemeEditorView.onUiState(state2));
                item = str;
                Function0 action = (Function0) item2;
                composer2.updateRememberedValue(action);
                item2 = action;
            } else {
                item2 = cachedValue;
            }
            NebulaUiPrimitives.renderSection((String) item, (Function0) item2, null, null, null, false, composer2, 54, 60);
            boolean matched = matchesUiStateSecondary(state2);
            byte sizeDp2 = 0;
            mask = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            mask = (byte) 4;
            float dpSize2 = ComposeUnits.dp((float) mask);
            long val = (long) Float.floatToRawIntBits(dpSize);
            long val2 = (long) Float.floatToRawIntBits(dpSize2);
            long val3 = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(val << 32 | val2 & 4294967295L);
            mask = 160;
            float dpSize3 = ComposeUnits.dp((float) mask);
            boolean matched2 = matched;
            Object cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Function0 action2 = () -> ThemeEditorView.onUiStatePrimary(state2);
                matched2 = matched;
                composer2.updateRememberedValue(action2);
                item2 = action2;
            } else {
                item2 = cachedValue2;
            }
            NebulaDropdownMenu.renderSection(matched2, (Function0) item2, dpSize3, 0.0F, val3, null, null, ComposableLambdaKt.rememberComposableLambda(-954011718, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ThemeEditorView.composeContent(state2, callback, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 12607920, 104);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemeEditorView.composeContentExtra(callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(CustomTheme customTheme, boolean flag, Function1 callback, Function2 block, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(188893803);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(customTheme) : composer2.changedInstance(customTheme)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(block) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(modifier) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            ThemePalette themePalette = flag ? customTheme.getDark() : customTheme.getLight();
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            Object modifier2 = ComposeGraphics.background(modifier, ThemeColors.INSTANCE.surface(composer2, 6), CORNER_SHAPE);
            byte sizeDp = 1;
            Modifier modifier3 = ComposeGraphics.border(((Modifier) modifier2), ComposeUnits.dp((float) sizeDp), ThemeColors.INSTANCE.divider(composer2, 6), CORNER_SHAPE);
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            int index2 = 6 | 112 & sizeDp2 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            modifier2 = ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14);
            byte sizeDp3 = 20;
            byte sizeDp4 = 0;
            Modifier modifier5 = ComposeLayout.paddingAll(((Modifier) modifier2), ComposeUnits.dp((float) sizeDp3));
            sizeDp4 = 8;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            byte sizeDp5 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            Composer composer5 = composer2;
            Modifier modifier7 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp6 = 8;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
            byte sizeDp7 = 54;
            Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier7);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String str = "Dark palette";
            boolean matched2 = flag;
            Modifier modifier9 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            boolean matched3 = (index & 896) == 256;
            Object obj = composer2.rememberedValue();
            Object item2;
            if (!matched3 && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                Modifier modifier10 = modifier9;
                String text = "Dark palette";
                Function0 action = () -> ThemeEditorView.onFunction(callback);
                str = text;
                matched2 = flag;
                modifier9 = modifier10;
                composer2.updateRememberedValue(action);
                item2 = action;
            }
            renderSection(str, matched2, modifier9, (Function0) item2, composer2, 6 | 112 & index);
            String text2 = "Light palette";
            matched2 = !flag;
            modifier9 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            matched3 = (index & 896) == 256;
            obj = composer2.rememberedValue();
            if (!matched3 && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                Modifier modifier11 = modifier9;
                boolean matched4 = matched2;
                String text3 = "Light palette";
                Function0 action2 = () -> ThemeEditorView.onFunctionPrimary(callback);
                text2 = text3;
                matched2 = matched4;
                modifier9 = modifier11;
                composer2.updateRememberedValue(action2);
                item2 = action2;
            }
            renderSection(text2, matched2, modifier9, (Function0) item2, composer2, 6);
            composer2.endNode();
            composer2.startReplaceGroup(1386364484);
            Iterable iterable = items;
            Map map = new LinkedHashMap();
            for (Object item : iterable) {
                ThemeEditorView.PaletteField paletteField = (ThemeEditorView.PaletteField) item;
                String group = paletteField.getGroup();
                Object groupList = map.get(group);
                if (groupList == null) {
                    Object list = new ArrayList();
                    map.put(group, ((List) list));
                    modifier2 = ((list));
                } else {
                    modifier2 = ((groupList));
                }
                List list2 = (List) modifier2;
                list2.add(item);
            }
            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                String key = (String) entry.getKey();
                List value = (List) entry.getValue();
                Modifier Companion = Modifier.Companion;
                byte sizeDp8 = 4;
                float dpSize = ComposeUnits.dp((float) sizeDp8);
                sizeDp8 = 12;
                float dpSize2 = ComposeUnits.dp((float) sizeDp8);
                sizeDp8 = 2;
                NebulaUiPrimitives.renderSection(key, ComposeLayout.paddingLTRB(Companion, dpSize, dpSize2, 0.0F, ComposeUnits.dp((float) sizeDp8), 4), composer5, 48, 0);
                NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(1321162921, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> ThemeEditorView.composeContentAlt(value, flag, themePalette, block, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer5, 54), composer5, 48, 1);
            }
            composer5.endReplaceGroup();
            composer2.endNode();
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer2, 14 & index2, 30);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemeEditorView.composeContent(customTheme, flag, callback, block, captured2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(String str, boolean flag, Modifier modifier, Function0 action, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-315402325);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (flag) {
                composer2.startReplaceGroup(1841053885);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color;
            } else if (matchesSnakeMessage(state)) {
                composer2.startReplaceGroup(1841055870);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(1841057790);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color3;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (flag) {
                composer2.startReplaceGroup(1841061885);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val2 = color4;
            } else {
                composer2.startReplaceGroup(1841063026);
                long color5 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color5;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, null, null, composer2, 0, 14);
            long val3;
            if (flag) {
                composer2.startReplaceGroup(1841066456);
                long color6 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color6;
            } else if (matchesSnakeMessage(state)) {
                composer2.startReplaceGroup(1841068022);
                long color7 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color7;
            } else {
                composer2.startReplaceGroup(1841069432);
                long color8 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color8;
            }
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, null, null, null, composer2, 0, 14);
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, NebulaUiPrimitives.getFACTOR()), NebulaUiPrimitives.getCORNER_SHAPE()), computeTimestamp(state2), null, 2);
            sizeDp = 1;
            Modifier modifier2 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp), computeTimestampPrimary(state3), NebulaUiPrimitives.getCORNER_SHAPE()), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val4 = computeTimestampSecondary((androidx.compose.runtime.State) obj);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val4, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index, 0, 131050);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemeEditorView.composeContentExtra(str, flag, modifier, action, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(String str2, long longVal, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(633797837);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str2) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            boolean flag = false;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                item = state;
            } else {
                item = obj;
            }
            MutableState state2 = (MutableState) item;
            flag = (index & 112) == 32;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp = 0;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                MutableState state3 = ComposeStateUtils.mutableStateOf(resolveLabelForTimestamp(longVal));
                composer2.updateRememberedValue(state3);
                item = state3;
            }
            MutableState state4 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state5 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (matchesUiStateFallback(state2)) {
                composer2.startReplaceGroup(-805620582);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else if (matchesSnakeMessagePrimary(state5)) {
                composer2.startReplaceGroup(-805618369);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(-805616748);
                long color3 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val = color3;
            }
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 48;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp));
            sizeDp = 14;
            Modifier modifier = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color4 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, modifier3, color4, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index, 0, 131048);
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Modifier.Companion, NebulaUiPrimitives.getFACTOR()), NebulaUiPrimitives.getCORNER_SHAPE()), ThemePaletteFactory.toComposeColor(longVal), null, 2);
            byte sizeDp3 = 1;
            item = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp3), computeTimestampFallback((androidx.compose.runtime.State) obj), NebulaUiPrimitives.getCORNER_SHAPE());
            Object mutableInteractionSource3 = mutableInteractionSource2;
            Object item2 = null;
            boolean matched = false;
            Object item3 = null;
            Object item4 = null;
            boolean matched2 = false;
            Object cachedValue2 = composer2.rememberedValue();
            byte sizeDp4 = 0;
            Object item5;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Object item6 = null;
                Object item7 = null;
                boolean matched3 = false;
                Object item8 = null;
                Modifier modifier4 = (Modifier) item;
                Function0 action = () -> ThemeEditorView.onUiStateFallback(state2);
                item = modifier4;
                mutableInteractionSource3 = mutableInteractionSource2;
                item2 = item8;
                matched = matched3;
                item3 = item7;
                item4 = item6;
                composer2.updateRememberedValue(action);
                item5 = action;
            } else {
                item5 = cachedValue2;
            }
            Modifier modifier5 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable((Modifier) item, ((MutableInteractionSource) mutableInteractionSource3), (Indication) item2, matched, (String) item3, (Role) item4, (Function0) item5, 28), PointerIcon.Companion.getHand(), false, 2);
            sizeDp4 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            matched2 = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            if (matchesUiStateFallback(state2)) {
                composer2.startReplaceGroup(857519660);
                item = Alignment.Companion.getTopEnd();
                long val2 = 0L;
                Object cachedValue3 = composer2.rememberedValue();
                if (cachedValue3 == Composer.Companion.getEmpty()) {
                    long val3 = 0L;
                    Alignment alignment = (Alignment) item;
                    Function0 action2 = () -> ThemeEditorView.onUiStateExtra(state2);
                    item = alignment;
                    val2 = val3;
                    composer2.updateRememberedValue(action2);
                    item2 = action2;
                } else {
                    item2 = cachedValue3;
                }
                ComposeUiReflectBridge.Popup_skikoKt_Popup_K5zGePQ((Alignment) item, val2, (Function0) item2, null, ComposableLambdaKt.rememberComposableLambda(986320203, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ThemeEditorView.composeContentSecondary(longVal, callback, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24966, 10);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(857753183);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            String text = resolveLabelForUiStatePrimary(state4);
            TextStyle mono_style = NebulaTypography.INSTANCE.getMONO_STYLE();
            matched2 = resolveElapsedMsForLabel(resolveLabelForUiStatePrimary(state4)) == null;
            item = Modifier.Companion;
            sizeDp4 = 112;
            cachedValue2 = ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp4));
            item = text;
            boolean matched4 = composer2.changed(state4) | (index & 896) == 256;
            Object cachedValue4 = composer2.rememberedValue();
            if (!matched4 && cachedValue4 != Composer.Companion.getEmpty()) {
                mutableInteractionSource3 = cachedValue4;
            } else {
                Function1 callback2 = str -> ThemeEditorView.onFunctionSecondary(callback, state4, (java.lang.String) str);
                item = text;
                Object callback3 = callback2;
                composer2.updateRememberedValue(callback3);
                mutableInteractionSource3 = ((callback3));
            }
            NebulaUiPrimitives.renderSection((String) item, (Function1) mutableInteractionSource3, (Modifier) cachedValue2, null, null, false, matched2, mono_style, 0, null, null, null, null, null, composer2, 384, 0, 16184);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemeEditorView.composeContent(str2, longVal, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        boolean flag = false;
        boolean matched = false;
        composer2 = composer2.startRestartGroup(354330555);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item2;
            if (obj == Composer.Companion.getEmpty()) {
                List list = resolveThemePreview();
                composer2.updateRememberedValue(list);
                item2 = list;
            } else {
                item2 = obj;
            }
            List list2 = (List) item2;
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            sizeDp = 0;
            Object cachedValue = composer2.rememberedValue();
            boolean matched2 = false;
            if (cachedValue == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf("");
                composer2.updateRememberedValue(state);
                item2 = state;
            } else {
                item2 = cachedValue;
            }
            MutableState state2 = (MutableState) item2;
            sizeDp = 0;
            item2 = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf("all"));
            MutableState state4 = (MutableState) item2;
            Iterable iterable = list2;
            Collection list3 = new ArrayList();
            byte sizeDp2 = 0;
            for (Object item : iterable) {
                SettingUiState settingUiState;
                label180: {
                    settingUiState = (SettingUiState) item;
                    String text = resolveLabelForUiStateFallback(state4);
                    switch(text.hashCode()) {
                        case -1715965556:
                            if (text.equals("selection")) {
                                flag = settingUiState instanceof BooleanSettingState || settingUiState instanceof SelectorSettingState || settingUiState instanceof MultiSelectSettingState || settingUiState instanceof StringListSettingState;
                                break label180;
                            }
                            break;
                        case -1183866391:
                            if (text.equals("inputs")) {
                                flag = settingUiState instanceof StringSettingState || settingUiState instanceof DurationSettingDescriptor || settingUiState instanceof NumberRangeSettingDescriptor || settingUiState instanceof ColorSettingDescriptor;
                                break label180;
                            }
                            break;
                        case -191501435:
                            if (text.equals("feedback")) {
                                flag = settingUiState instanceof InfoSettingState || settingUiState instanceof BannerSettingState;
                                break label180;
                            }
                    }
                    flag = true;
                }
                boolean matched3;
                label156: {
                    matched3 = flag;
                    if (!StringsKt.isBlank(resolveLabelForUiStateSecondary(state2)) && !StringsKt.contains(settingUiState.getSetting().getName(), resolveLabelForUiStateSecondary(state2), true)) {
                        item2 = settingUiState.getSetting().getDescription();
                        if (!(item2 != null) || (!StringsKt.contains((CharSequence) item2, resolveLabelForUiStateSecondary(state2), true))) {
                            matched = false;
                            break label156;
                        }
                    }
                    matched = true;
                }
                boolean matched4 = matched;
                if (matched3 && matched4) {
                    list3.add(item);
                }
            }
            obj = (List) list3;
            item2 = ComposeGraphics.background(modifier, ThemeColors.INSTANCE.background(composer2, 6), CORNER_SHAPE);
            sizeDp = 1;
            Modifier modifier2 = ComposeGraphics.border((Modifier) item2, ComposeUnits.dp((float) sizeDp), ThemeColors.INSTANCE.divider(composer2, 6), CORNER_SHAPE);
            sizeDp2 = 0;
            cachedValue = Alignment.Companion.getTopStart();
            matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy((Alignment) cachedValue, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            int index2 = 6 | 112 & sizeDp2 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            item2 = ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14);
            byte sizeDp3 = 24;
            byte sizeDp4 = 0;
            Modifier modifier4 = ComposeLayout.paddingAll((Modifier) item2, ComposeUnits.dp((float) sizeDp3));
            sizeDp4 = 16;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            byte sizeDp5 = 48;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            ModuleSettingsView.renderSection("Preview", false, null, null, composer2, 54, 12);
            item2 = resolveLabelForUiStateSecondary(state2);
            byte sizeDp6 = 0;
            Object cachedValue2 = composer2.rememberedValue();
            byte sizeDp7 = 0;
            Object item3;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                String text2 = (String) item2;
                item3 = ((kotlin.jvm.functions.Function1) str -> ThemeEditorView.onUiStateExtra(state2, (java.lang.String) str));
                item2 = text2;
                Function1 callback = (Function1) item3;
                composer2.updateRememberedValue(callback);
                item3 = callback;
            } else {
                item3 = cachedValue2;
            }
            SearchInputField.renderSection((String) item2, (Function1) item3, "Search preview settings...", ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), composer2, 3504, 0);
            ChipItem[] chipItems = new ChipItem[] { new ChipItem("all", "All"), new ChipItem("inputs", "Inputs"), new ChipItem("selection", "Selection"), new ChipItem("feedback", "Feedback") };
            item2 = CollectionsKt.listOf(chipItems);
            item3 = resolveLabelForUiStateFallback(state4);
            sizeDp6 = 0;
            cachedValue2 = composer2.rememberedValue();
            sizeDp7 = 0;
            Object item4;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                String text3 = (String) item3;
                List list4 = (List) item2;
                Function1 callback2 = str -> ThemeEditorView.onUiStatePrimary(state4, (java.lang.String) str);
                item2 = list4;
                item3 = text3;
                composer2.updateRememberedValue(callback2);
                item4 = callback2;
            } else {
                item4 = cachedValue2;
            }
            CustomScrollbarContainer.renderSection((List) item2, (String) item3, (Function1) item4, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), composer2, 3456 | ChipItem.STABILITY_FLAGS, 0);
            if (((java.util.Collection)(obj)).isEmpty()) {
                composer2.startReplaceGroup(-1586785661);
                NebulaUiPrimitives.renderSectionAlt("search", "No preview settings match", "Try another keyword or group.", null, null, composer2, 438, 24);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1586560942);
                SettingPanelRenderer.renderSettingColumn((List) obj, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), composer2, 48, 0);
                composer2.endReplaceGroup();
            }
            sizeDp6 = 8;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
            sizeDp7 = 48;
            Modifier Companion = Modifier.Companion;
            androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical2, start2, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, Companion);
            item3 = Modifier.Companion;
            byte sizeDp8 = 4;
            byte sizeDp9 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp8);
            sizeDp8 = 8;
            sizeDp9 = 0;
            NebulaUiPrimitives.renderSection("HUD styling", ComposeLayout.paddingLTRB((Modifier) item3, dpSize, ComposeUnits.dp((float) sizeDp8), 0.0F, 0.0F, 12), composer2, 54, 0);
            item2 = ComposeGraphics.background(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ThemeColors.INSTANCE.hudBackground(composer2, 6), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE());
            sizeDp8 = 1;
            sizeDp9 = 0;
            item2 = ComposeGraphics.border((Modifier) item2, ComposeUnits.dp((float) sizeDp8), ThemeColors.INSTANCE.hudBorder(composer2, 6), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE());
            sizeDp8 = 16;
            sizeDp9 = 0;
            Modifier modifier7 = ComposeLayout.paddingAll((Modifier) item2, ComposeUnits.dp((float) sizeDp8));
            sizeDp9 = 3;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp9));
            byte sizeDp10 = 48;
            androidx.compose.ui.Alignment.Horizontal start3 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical3, start3, composer2, 14 & sizeDp10 >> 3 | 112 & sizeDp10 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier7);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
            long sp = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("HUD Preview", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24582, 0, 131050);
            body_medium_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
            sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Goal: Customize the client", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24582, 0, 131050);
            body_medium_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color = ThemeColors.INSTANCE.hudTextMuted(composer2, 6);
            sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Muted status text \u00b7 62%", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24582, 0, 131050);
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer2, 14 & index2, 30);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured3 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> ThemeEditorView.composeContentAlt(captured3, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final List resolveThemePreview() {
        SettingCategory orCreateCategoryWithDefaults = ConfigManager.getOrCreateCategoryWithDefaults(new ConfigManager("Theme Preview"), "Components", null, 2, null);
        SettingCategory.invokeWithDefaultsEntry(orCreateCategoryWithDefaults, "Client notification", "Information!!! Warning!!! Error!!!", null, null, null, null, 60, null);
        SettingCategory.invokeWithDefaults(orCreateCategoryWithDefaults, true, "Toggle", "Called a \"Boolean\" in coding", null, null, 24, null);
        SettingCategory.invokeWithDefaults(orCreateCategoryWithDefaults, 62, "Slider", "All non-ranges use this format", 0, 100, 0, null, null, null, 480, null);
        SettingCategory.invokeWithDefaultsAlt(orCreateCategoryWithDefaults, 25, 75, "Range", "min <= x <= max", 0, 100, 0, null, null, 448, null);
        SettingCategory.invokeWithDefaults(orCreateCategoryWithDefaults, "Nebula theme", "Text Setting", "Sometimes called a \"String\"", 0, null, null, 56, null);
        String[] strs = new String[] { "Default", "Selected", "Alternative" };
        SettingCategory.invokeWithDefaultsExtra(orCreateCategoryWithDefaults, 1, "Selector", "A wonderful dropdown menu", strs, null, null, 48, null);
        int[] idxs = new int[] { 0, 2 };
        strs = new String[] { "Alpha", "Beta", "Gamma", "Delta" };
        SettingCategory.invokeWithDefaultsAlt(orCreateCategoryWithDefaults, idxs, "Multi-Selector", "For when you need to select a lot of things", strs, null, null, null, 112, null);
        strs = new String[] { "One", "Two" };
        SettingCategory.invokeWithDefaults(orCreateCategoryWithDefaults, CollectionsKt.listOf(strs), "List Setting", "Why have one option when you can have many?", 0, 0, null, null, 120, null);
        SettingCategory.invokeWithDefaultsExtra(orCreateCategoryWithDefaults, new Color(187, 134, 252), "Color Setting", "Supports hex codes too!", null, null, 24, null);
        SettingCategory.invokeWithDefaultsAlt(orCreateCategoryWithDefaults, ((kotlin.jvm.functions.Function0) ThemeEditorView::runCallback), "Button Setting", "Try it out", ((kotlin.jvm.functions.Function0) ThemeEditorView::getLabel), null, null, 48, null);
        Iterable settings = orCreateCategoryWithDefaults.getSettings();
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(settings, 10));
        for (Object item : settings) {
            Setting setting = (Setting) item;
            list.add(SettingWidgetFactory.createWidgetModel(setting));
        }
        return (List) list;
    }

    private static final String resolveLabelForTimestamp(long longVal) {
        long val = longVal >>> 24 & 255L;
        String str;
        if (val == 255L) {
            String text = "#%06X";
            Object[] objs = new Object[] { longVal & 16777215L };
            str = String.format(text, objs);
        } else {
            String text2 = "#%08X";
            Object[] objs2 = new Object[] { longVal & 4294967295L };
            str = String.format(text2, objs2);
        }
        return str;
    }

    private static final Long resolveElapsedMsForLabel(String str) {
        String trimmed = StringsKt.removePrefix(str, "#");
        Integer[] intVals = new Integer[] { 6, 8 };
        if (SetsKt.setOf(intVals).contains(trimmed.length())) {
            CharSequence text = trimmed;
            boolean flag;
            label37: {
                for (int i = 0; i < text.length(); i++) {
                    char ch = text.charAt(i);
                    if (CharsKt.digitToIntOrNull(ch, 16) == null) {
                        flag = true;
                        break label37;
                    }
                }
                flag = false;
            }
            if (!flag) {
                Long parsedLong = StringsKt.toLongOrNull(trimmed, 16);
                if (parsedLong != null) {
                    long val = parsedLong;
                    return trimmed.length() == 6 ? val | 4278190080L : val;
                }
                return null;
            }
        }
        return null;
    }

    private static final Color resolveTintColorForTimestamp(long longVal) {
        return new Color((int) (longVal >>> 16 & 255L), (int) (longVal >>> 8 & 255L), (int) (longVal & 255L), (int) (longVal >>> 24 & 255L));
    }

    private static final long resolveTimestampForTintColor(Color color) {
        return (long) color.getAlpha() << 24 | (long) color.getRed() << 16 | (long) color.getGreen() << 8 | (long) color.getBlue();
    }

    private static final CustomTheme resolveCustomThemeForUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (CustomTheme) state2.getValue();
    }

    private static final void processUiState(MutableState state, CustomTheme customTheme) {
        state.setValue(customTheme);
    }

    private static final boolean matchesUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final void processUiStateAlt(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    private static final String resolveLabelForUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    private static final void processUiStateExtra(MutableState state, String str) {
        state.setValue(str);
    }

    private static final boolean matchesUiStatePrimary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final void processUiStatePrimary(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    private static final boolean matchesUiStateSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final void processUiStateSecondary(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    private static final boolean matchesSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long computeTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((androidx.compose.ui.graphics.Color) state.getValue());
    }

    private static final long computeTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((androidx.compose.ui.graphics.Color) state.getValue());
    }

    private static final long computeTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((androidx.compose.ui.graphics.Color) state.getValue());
    }

    private static final boolean matchesUiStateFallback(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final void processUiStateFallback(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    private static final String resolveLabelForUiStatePrimary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    private static final void processUiStatePrimaryAlt(MutableState state, String str) {
        state.setValue(str);
    }

    private static final boolean matchesSnakeMessagePrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    private static final long computeTimestampFallback(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((androidx.compose.ui.graphics.Color) state.getValue());
    }

    private static final String resolveLabelForUiStateSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    private static final void processUiStateSecondaryAlt(MutableState state, String str) {
        state.setValue(str);
    }

    private static final String resolveLabelForUiStateFallback(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    private static final void processUiStateFallbackAlt(MutableState state, String str) {
        state.setValue(str);
    }

    public static final long computeTimestampAlt(ThemePalette themePalette) {
        return themePalette.getBackground();
    }

    public static final ThemePalette transformThemePalette(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777214, null);
    }

    public static final long computeTimestampPrimaryAlt(ThemePalette themePalette) {
        return themePalette.getSurface();
    }

    public static final ThemePalette transformThemePalettePrimary(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777213, null);
    }

    public static final long computeTimestampSecondaryAlt(ThemePalette themePalette) {
        return themePalette.getSurfaceVariant();
    }

    public static final ThemePalette transformThemePaletteSecondary(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777211, null);
    }

    public static final long computeTimestampFallbackAlt(ThemePalette themePalette) {
        return themePalette.getOnBackground();
    }

    public static final ThemePalette transformThemePaletteFallback(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777207, null);
    }

    public static final long computeTimestampExtra(ThemePalette themePalette) {
        return themePalette.getOnSurface();
    }

    public static final ThemePalette transformThemePaletteExtra(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777199, null);
    }

    public static final long computeTimestampAux(ThemePalette themePalette) {
        return themePalette.getOnSurfaceVariant();
    }

    public static final ThemePalette transformThemePaletteAux(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777183, null);
    }

    public static final long computeTimestampNext(ThemePalette themePalette) {
        return themePalette.getPrimary();
    }

    public static final ThemePalette transformThemePaletteNext(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777151, null);
    }

    public static final long computeTimestampAltAlt(ThemePalette themePalette) {
        return themePalette.getOnPrimary();
    }

    public static final ThemePalette transformThemePaletteAlt(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16777087, null);
    }

    public static final long computeTimestampActive(ThemePalette themePalette) {
        return themePalette.getSecondary();
    }

    public static final ThemePalette transformThemePaletteActive(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16776959, null);
    }

    public static final long computeTimestampCached(ThemePalette themePalette) {
        return themePalette.getOnSecondary();
    }

    public static final ThemePalette transformThemePaletteCached(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16776703, null);
    }

    public static final long computeTimestampPending(ThemePalette themePalette) {
        return themePalette.getTertiary();
    }

    public static final ThemePalette transformThemePalettePending(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16776191, null);
    }

    public static final long computeTimestampCurrent(ThemePalette themePalette) {
        return themePalette.getOutline();
    }

    public static final ThemePalette transformThemePaletteCurrent(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16775167, null);
    }

    public static final long computeTimestampInitial(ThemePalette themePalette) {
        return themePalette.getOutlineVariant();
    }

    public static final ThemePalette transformThemePaletteInitial(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16773119, null);
    }

    public static final long computeTimestampFinal(ThemePalette themePalette) {
        return themePalette.getDivider();
    }

    public static final ThemePalette transformThemePaletteFinal(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 16646143, null);
    }

    public static final long computeTimestampLocal(ThemePalette themePalette) {
        return themePalette.getError();
    }

    public static final ThemePalette transformThemePaletteLocal(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16769023, null);
    }

    public static final long computeTimestampShared(ThemePalette themePalette) {
        return themePalette.getOnError();
    }

    public static final ThemePalette transformThemePaletteShared(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16760831, null);
    }

    public static final long computeTimestampScoped(ThemePalette themePalette) {
        return themePalette.getProgressTrack();
    }

    public static final ThemePalette transformThemePaletteScoped(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 16515071, null);
    }

    public static final long computeTimestampDeferred(ThemePalette themePalette) {
        return themePalette.getOverlay();
    }

    public static final ThemePalette transformThemePaletteDeferred(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16711679, null);
    }

    public static final long computeTimestampDerived(ThemePalette themePalette) {
        return themePalette.getScrim();
    }

    public static final ThemePalette transformThemePaletteDerived(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 16744447, null);
    }

    public static final long computeTimestampResolved(ThemePalette themePalette) {
        return themePalette.getHudBackground();
    }

    public static final ThemePalette transformThemePaletteResolved(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 0L, 16252927, null);
    }

    public static final long computeTimestampTracked(ThemePalette themePalette) {
        return themePalette.getHudBorder();
    }

    public static final ThemePalette transformThemePaletteTracked(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 0L, 15728639, null);
    }

    public static final long computeTimestampMapped(ThemePalette themePalette) {
        return themePalette.getHudTextPrimary();
    }

    public static final ThemePalette transformThemePaletteMapped(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 0L, 14680063, null);
    }

    public static final long computeTimestampIndexed(ThemePalette themePalette) {
        return themePalette.getHudTextSecondary();
    }

    public static final ThemePalette transformThemePaletteIndexed(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 0L, 12582911, null);
    }

    public static final long computeTimestampFiltered(ThemePalette themePalette) {
        return themePalette.getHudTextMuted();
    }

    public static final ThemePalette transformThemePaletteFiltered(ThemePalette themePalette, long longVal) {
        return ThemePalette.copyWithDefaults(themePalette, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, 0L, longVal, 8388607, null);
    }

    public static final Unit onUiState(MutableState state, MutableState state2, CustomTheme customTheme) {
        processUiState(state, customTheme);
        processUiStateExtra(state2, null);
        return Unit.INSTANCE;
    }

    public static final Unit onUiState(MutableState state, MutableState state2) {
        processUiState(state, CustomTheme.Companion.invokeWithDefaults(CustomTheme.COMPANION, null, 1, null));
        processUiStateExtra(state2, null);
        return Unit.INSTANCE;
    }

    public static final Unit onUiStatePrimary(MutableState state, MutableState state2, CustomTheme customTheme) {
        processUiState(state, customTheme);
        processUiStateExtra(state2, null);
        return Unit.INSTANCE;
    }

    public static final Unit onUiStateAlt(MutableState state, MutableState state2, MutableState state3) {
        Object obj = CustomThemeRepository.INSTANCE.resolveTarget(resolveCustomThemeForUiState(state));
        if (KotlinStdlib.resultIsSuccess(obj)) {
            CustomTheme customTheme = (CustomTheme) obj;
            processUiState(state, customTheme);
            ClientGeneralSettings.INSTANCE.applyLabel(customTheme.getName());
            processUiStateExtra(state2, "Saved " + customTheme.getName() + ".json to Nebula/themes");
            processUiStatePrimary(state3, false);
        }
        Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
        if (ex != null) {
            Throwable ex2 = ex;
            String message = ex2.getMessage();
            if (message == null) {
                message = "Could not save theme";
            }
            processUiStateExtra(state2, message);
            processUiStatePrimary(state3, true);
        }
        return Unit.INSTANCE;
    }

    public static final Unit onUiStateAlt(MutableState state, boolean flag) {
        processUiStateAlt(state, flag);
        return Unit.INSTANCE;
    }

    public static final Unit onUiState(MutableState state, MutableState state2, ThemeEditorView.PaletteField paletteField, long longVal) {
        ThemePalette themePalette = matchesUiState(state) ? resolveCustomThemeForUiState(state2).getDark() : resolveCustomThemeForUiState(state2).getLight();
        ThemePalette themePalette2 = (ThemePalette) paletteField.getWrite().invoke(themePalette, longVal);
        processUiState(state2, matchesUiState(state) ? CustomTheme.copyWithDefaults(resolveCustomThemeForUiState(state2), null, themePalette2, null, 0, 13, null) : CustomTheme.copyWithDefaults(resolveCustomThemeForUiState(state2), null, null, themePalette2, 0, 11, null));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            renderSection(ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1), composer, 0, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(Function0 action, MutableState state, MutableState state2, MutableState state3, MutableState state4, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
            Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp = 54;
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Modifier Companion = Modifier.Companion;
            short mask = 24;
            byte sizeDp2 = 0;
            Companion = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float) mask));
            mask = 1500;
            sizeDp2 = 0;
            float dpSize = ComposeUnits.dp((float) mask);
            mask = 820;
            sizeDp2 = 0;
            Modifier modifier3 = ComposeLayout.sizeWH(Companion, dpSize, ComposeUnits.dp((float) mask));
            sizeDp2 = 12;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 54;
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            Companion = ComposeGraphics.background(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ThemeColors.INSTANCE.background(composer2, 6), CORNER_SHAPE);
            byte sizeDp4 = 1;
            byte sizeDp5 = 0;
            Companion = ComposeGraphics.border(Companion, ComposeUnits.dp((float) sizeDp4), ThemeColors.INSTANCE.divider(composer2, 6), CORNER_SHAPE);
            sizeDp4 = 24;
            sizeDp5 = 0;
            dpSize = ComposeUnits.dp((float) sizeDp4);
            sizeDp4 = 20;
            sizeDp5 = 0;
            Modifier modifier5 = ComposeLayout.paddingHV(Companion, dpSize, ComposeUnits.dp((float) sizeDp4));
            sizeDp5 = 16;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            byte sizeDp6 = 48;
            androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical2, start2, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            int index = 112 & sizeDp6 << 3;
            int index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
            CustomTheme customTheme2 = resolveCustomThemeForUiState(state);
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                CustomTheme customTheme3 = customTheme2;
                Function1 callback = customTheme -> ThemeEditorView.onUiState(state, state2, (CustomTheme) customTheme);
                customTheme2 = customTheme3;
                Function1 callback2 = callback;
                composer2.updateRememberedValue(callback2);
                item = callback2;
            } else {
                item = obj;
            }
            Function1 callback3 = (Function1) item;
            obj = composer2.rememberedValue();
            Object item2;
            if (obj == Composer.Companion.getEmpty()) {
                Function1 callback4 = callback3;
                CustomTheme customTheme4 = customTheme2;
                Function0 action2 = () -> ThemeEditorView.onUiState(state, state2);
                customTheme2 = customTheme4;
                callback3 = callback4;
                composer2.updateRememberedValue(action2);
                item2 = action2;
            } else {
                item2 = obj;
            }
            item2 = (Function0) item2;
            obj = composer2.rememberedValue();
            Object item3;
            if (obj == Composer.Companion.getEmpty()) {
                Function0 action3 = (Function0) item2;
                Function1 callback5 = callback3;
                CustomTheme customTheme5 = customTheme2;
                Function1 callback6 = customTheme -> ThemeEditorView.onUiStatePrimary(state, state2, (CustomTheme) customTheme);
                customTheme2 = customTheme5;
                callback3 = callback5;
                item2 = action3;
                composer2.updateRememberedValue(callback6);
                item3 = callback6;
            } else {
                item3 = obj;
            }
            item3 = (Function1) item3;
            Object remembered = ComposeStateUtils.remember(composer2, () -> (Function0) (() -> ThemeEditorView.onUiStateAlt(state, state2, state3)));
            renderSection(customTheme2, callback3, (Function0) item2, (Function1) item3, (Function0) remembered, action, resolveLabelForUiState(state2), matchesUiStatePrimary(state3), composer2, 28080 | CustomTheme.COMPOSE_STABILITY);
            composer2.endNode();
            Modifier modifier7 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            sizeDp5 = 12;
            Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            sizeDp6 = 48;
            Vertical top = Alignment.Companion.getTop();
            measurePolicy3 = RowKt.rowMeasurePolicy(horizontal, top, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            index = 112 & sizeDp6 << 3;
            index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier7);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            CustomTheme customTheme7 = resolveCustomThemeForUiState(state);
            boolean matched = matchesUiState(state4);
            item2 = ComposeStateUtils.remember(composer2, () -> (Function1) (boolVal -> ThemeEditorView.onUiStateAlt(state4, ((java.lang.Boolean) boolVal).booleanValue())));
            item2 = (Function1) item2;
            item3 = ComposeStateUtils.remember(composer2, () -> (Function2) ((paletteField, number) -> ThemeEditorView.onUiState(state4, state, (ThemeEditorView.PaletteField) paletteField, KotlinReflectBridge.unboxLong(number))));
            item3 = (Function2) item3;
            remembered = Modifier.Companion;
            short mask2 = 510;
            renderSection(customTheme7, matched, (Function1) item2, (Function2) item3, ComposeLayout.fillMaxHeight(ComposeLayout.width((Modifier) remembered, ComposeUnits.dp((float) mask2)), 0.0F, 1), composer2, 28032 | CustomTheme.COMPOSE_STABILITY, 0);
            NebulaTheme.provideTheme(matchesUiState(state4), SeasonalThemePreset.Custom, resolveCustomThemeForUiState(state), ComposableLambdaKt.rememberComposableLambda(395325161, true, ((kotlin.jvm.functions.Function2) (composer, number) -> ThemeEditorView.composeContent(rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3120 | CustomTheme.COMPOSE_STABILITY << 6, 0);
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(Function0 action, int idx, Composer composer, int changed) {
        renderSection(action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFunction(Function1 callback, CustomTheme customTheme, String str) {
        callback.invoke(CustomTheme.copyWithDefaults(customTheme, StringsKt.take(str, 48), null, null, 0, 14, null));
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(CustomTheme customTheme, Function1 callback, Function0 action, Function1 callback2, Function0 action2, Function0 action3, String str, boolean flag, int idx, Composer composer, int changed) {
        renderSection(customTheme, callback, action, callback2, action2, action3, str, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onUiState(MutableState state) {
        processUiStateSecondary(state, true);
        return Unit.INSTANCE;
    }

    public static final Unit onUiStatePrimary(MutableState state) {
        processUiStateSecondary(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit onUiStateSecondary(MutableState state) {
        processUiStateSecondary(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit onFunctionAlt(Function1 callback, CustomTheme customTheme, MutableState state) {
        callback.invoke(customTheme);
        processUiStateSecondary(state, false);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(CustomTheme customTheme, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String name = customTheme.getName();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer, 6);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(name, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(MutableState state, Function1 callback, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            if (CustomThemeRepository.INSTANCE.getItems().isEmpty()) {
                composer2.startReplaceGroup(-1164428607);
                Object remembered = ComposeStateUtils.remember(composer2, () -> (Function0) (() -> ThemeEditorView.onUiStateSecondary(state)));
                NebulaDropdownMenu.renderSection((Function0) remembered, null, false, null, ThemeEditorView.EmptyThemePlaceholder.INSTANCE.getComposableLambda(), composer2, 24582, 14);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1164187985);
                Iterable items2 = CustomThemeRepository.INSTANCE.getItems();
                for (Object item : items2) {
                    CustomTheme customTheme = (CustomTheme) item;
                    boolean flag = composer2.changed(callback) | composer2.changedInstance(customTheme);
                    Object remembered2 = ComposeStateUtils.remember(composer2, flag, () -> (Function0) (() -> ThemeEditorView.onFunctionAlt(callback, customTheme, state)));
                    NebulaDropdownMenu.renderSection((Function0) remembered2, null, false, null, ComposableLambdaKt.rememberComposableLambda(1565782970, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> ThemeEditorView.composeContentAlt(customTheme, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576, 14);
                }
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(Function1 callback, int idx, Composer composer, int changed) {
        renderSectionAlt(callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onFunction(Function1 callback) {
        callback.invoke(true);
        return Unit.INSTANCE;
    }

    public static final Unit onFunctionPrimary(Function1 callback) {
        callback.invoke(false);
        return Unit.INSTANCE;
    }

    public static final Unit onFunctionExtra(Function2 block, ThemeEditorView.PaletteField paletteField, long longVal) {
        block.invoke(paletteField, longVal);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentAlt(List list, boolean flag, ThemePalette themePalette, Function2 block, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Iterable iterable = list;
            int index = 0;
            for (Object item : iterable) {
                int index2 = index++;
                if (index2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                ThemeEditorView.PaletteField paletteField = (ThemeEditorView.PaletteField) item;
                composer.startMovableGroup(-2013427799, composer.joinKey(flag, paletteField.getName()));
                if (index2 > 0) {
                    composer.startReplaceGroup(-2013425854);
                    byte sizeDp = 14;
                    float dpSize = ComposeUnits.dp((float) sizeDp);
                    sizeDp = 14;
                    NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float) sizeDp), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(2008355057);
                    composer.endReplaceGroup();
                }
                String name = paletteField.getName();
                long val = KotlinReflectBridge.unboxLong(paletteField.getRead().invoke(themePalette));
                boolean matched = composer.changed(block) | composer.changed(paletteField);
                Object remembered = ComposeStateUtils.remember(composer, matched, () -> (Function1) (number -> ThemeEditorView.onFunctionExtra(block, paletteField, KotlinReflectBridge.unboxLong(number))));
                renderSection(name, val, (Function1) remembered, composer, 0);
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(CustomTheme customTheme, boolean flag, Function1 callback, Function2 block, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(customTheme, flag, callback, block, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentExtra(String str, boolean flag, Modifier modifier, Function0 action, int idx, Composer composer, int changed) {
        renderSection(str, flag, modifier, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onUiStateFallback(MutableState state) {
        processUiStateFallback(state, !matchesUiStateFallback(state));
        return Unit.INSTANCE;
    }

    public static final Unit onUiStateExtra(MutableState state) {
        processUiStateFallback(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit onFunction(Function1 callback, Color color) {
        callback.invoke(resolveTimestampForTintColor(color));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentSecondary(long longVal, Function1 callback, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            Color color2 = resolveTintColorForTimestamp(longVal);
            boolean flag = composer.changed(callback);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> ((kotlin.jvm.functions.Function1) color -> ThemeEditorView.onFunction(callback, (java.awt.Color) color)));
            ColorPickerWidget.renderSection(color2, (Function1) remembered, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit onFunctionSecondary(Function1 callback, MutableState state, String str) {
        processUiStatePrimaryAlt(state, StringsKt.take(str, 9));
        Long val = resolveElapsedMsForLabel(resolveLabelForUiStatePrimary(state));
        if (val != null) {
            callback.invoke(val);
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContent(String str, long longVal, Function1 callback, int idx, Composer composer, int changed) {
        renderSection(str, longVal, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onUiStateExtra(MutableState state, String str) {
        processUiStateSecondaryAlt(state, str);
        return Unit.INSTANCE;
    }

    public static final Unit onUiStatePrimary(MutableState state, String str) {
        processUiStateFallbackAlt(state, str);
        return Unit.INSTANCE;
    }

    public static final Unit composeContentAlt(Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit runCallback() {
        return Unit.INSTANCE;
    }

    public static final String getLabel() {
        return "Click Me!";
    }

    static {
        byte byteVal = 8;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        ThemeEditorView.PaletteField[] paletteFields = new ThemeEditorView.PaletteField[] { new ThemeEditorView.PaletteField("Surfaces", "Background", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampAlt((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePalette((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Surfaces", "Surface", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampPrimaryAlt((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePalettePrimary((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Surfaces", "Raised Surface", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampSecondaryAlt((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteSecondary((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Text", "Primary Text", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampFallbackAlt((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteFallback((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Text", "Secondary Text", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampExtra((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteExtra((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Text", "Variant Text", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampAux((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteAux((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Accents", "Primary Accent", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampNext((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteNext((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Accents", "Text on Primary", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampAltAlt((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteAlt((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Accents", "Secondary Accent", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampActive((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteActive((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Accents", "Text on Secondary", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampCached((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteCached((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Accents", "Tertiary Accent", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampPending((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePalettePending((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Borders", "Outline", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampCurrent((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteCurrent((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Borders", "Subtle Outline", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampInitial((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteInitial((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Borders", "Divider", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampFinal((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteFinal((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Feedback", "Error", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampLocal((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteLocal((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Feedback", "Text on Error", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampShared((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteShared((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Feedback", "Progress Track", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampScoped((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteScoped((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Effects", "Overlay", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampDeferred((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteDeferred((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("Effects", "Scrim", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampDerived((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteDerived((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("HUD", "HUD Background", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampResolved((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteResolved((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("HUD", "HUD Border", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampTracked((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteTracked((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("HUD", "HUD Primary Text", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampMapped((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteMapped((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("HUD", "HUD Secondary Text", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampIndexed((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteIndexed((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))), new ThemeEditorView.PaletteField("HUD", "HUD Muted Text", ((kotlin.jvm.functions.Function1) themePalette -> ThemeEditorView.computeTimestampFiltered((ThemePalette) themePalette)), ((kotlin.jvm.functions.Function2) (themePalette, number) -> ThemeEditorView.transformThemePaletteFiltered((ThemePalette) themePalette, KotlinReflectBridge.unboxLong(number)))) };
        items = CollectionsKt.listOf(paletteFields);
    }

   public final static class PaletteField {
      public final String group;
      public final String name;
      public final Function1 read;
      public final Function2 write;

      public PaletteField(String group2, String name2, Function1 read2, Function2 write2) {
         this.group = group2;
         this.name = name2;
         this.read = read2;
         this.write = write2;
      }

      public final String getGroup() {
         return this.group;
      }

      public final String getName() {
         return this.name;
      }

      public final Function1 getRead() {
         return this.read;
      }

      public final Function2 getWrite() {
         return this.write;
      }

      @Override
      public String toString() {
         Function2 write2 = this.write;
         Function1 read2 = this.read;
         String name2 = this.name;
         String group2 = this.group;
         return "PaletteField(group=" + group2 + ", name=" + name2 + ", read=" + read2 + ", write=" + write2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.group.hashCode();
         idx = idx * 31 + this.name.hashCode();
         idx = idx * 31 + this.read.hashCode();
         return idx * 31 + this.write.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ThemeEditorView.PaletteField)) {
            return false;
         } else {
            ThemeEditorView.PaletteField paletteField = (ThemeEditorView.PaletteField)other;
            if (!Objects.equals(this.group, paletteField.group)) {
               return false;
            } else if (!Objects.equals(this.name, paletteField.name)) {
               return false;
            } else {
               return (Objects.equals(this.read, paletteField.read)) && (Objects.equals(this.write, paletteField.write));
            }
         }
      }
   }

   public final static class EmptyThemePlaceholder {
      public static final ThemeEditorView.EmptyThemePlaceholder INSTANCE = new ThemeEditorView.EmptyThemePlaceholder();
      public static Function3 composableLambda = ComposableLambdaKt.composableLambdaInstance(-2031862716, false, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> ThemeEditorView.EmptyThemePlaceholder.renderContent((androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getComposableLambda() {
         return composableLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContent(RowScope rowScope, Composer composer, int idx) {
         if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
               "None", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24582, 0, 131050
            );
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
