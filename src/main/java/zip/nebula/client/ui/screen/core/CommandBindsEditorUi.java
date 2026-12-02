package zip.nebula.client.ui.screen.core;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import zip.nebula.client.command.CommandKeybind;
import zip.nebula.client.command.CommandKeybindManager;
import zip.nebula.client.config.CommandBindsManager;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindContext;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.input.KeybindCaptureWidget;
import zip.nebula.client.ui.widget.input.KeybindConflictBanner;
import zip.nebula.client.ui.widget.input.NebulaDropdownMenu;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class CommandBindsEditorUi {

    public static final Map lookupMap;

    private static final boolean isUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final Unit resolveTarget(CommandBindsEditorUi.MacroCommandListState macroCommandListState) {
        macroCommandListState.addDefaultEntry();
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(KeybindContext keybindContext, Function1 callback, int idx, Composer composer, int changed) {
        renderSection(keybindContext, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(List list, CommandBindsEditorUi.MacroCommandListState macroCommandListState, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Iterable iterable = list;
            int index = 0;
            for (Object item : iterable) {
                int index2 = index++;
                if (index2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                Pair pair = (Pair) item;
                int index3 = ((Number) pair.component1()).intValue();
                CommandKeybind commandKeybind = (CommandKeybind) pair.component2();
                composer.startMovableGroup(-1016676700, index3);
                if (index2 > 0) {
                    composer.startReplaceGroup(-1016675436);
                    byte sizeDp = 16;
                    float dpSize = ComposeUnits.dp((float) sizeDp);
                    sizeDp = 16;
                    NebulaUiPrimitives.renderSectionAlt(dpSize, ComposeUnits.dp((float) sizeDp), composer, 54, 0);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-1452120353);
                    composer.endReplaceGroup();
                }
                int index4 = index3;
                CommandKeybind commandKeybind2 = commandKeybind;
                List entries = macroCommandListState.getEntries();
                boolean matched = composer.changed(macroCommandListState) | composer.changed(index3) | composer.changedInstance(commandKeybind);
                Object obj = composer.rememberedValue();
                Object item2;
                if (!matched && obj != Composer.Companion.getEmpty()) {
                    item2 = obj;
                } else {
                    List list2 = entries;
                    Function1 callback = keybind -> CommandBindsEditorUi.resolveTargetAlt(macroCommandListState, index3, commandKeybind, (Keybind) keybind);
                    index4 = index3;
                    commandKeybind2 = commandKeybind;
                    entries = list2;
                    composer.updateRememberedValue(callback);
                    item2 = callback;
                }
                item2 = (Function1) item2;
                matched = composer.changed(macroCommandListState) | composer.changed(index3) | composer.changedInstance(commandKeybind);
                Object remembered = ComposeStateUtils.remember(composer, matched, () -> (Function1) (str -> CommandBindsEditorUi.resolveTargetExtra(macroCommandListState, index3, commandKeybind, (java.lang.String) str)));
                remembered = (Function1) remembered;
                matched = composer.changed(macroCommandListState) | composer.changed(index3) | composer.changedInstance(commandKeybind);
                Object remembered2 = ComposeStateUtils.remember(composer, matched, () -> (Function1) (keybindContext -> CommandBindsEditorUi.resolveTarget(macroCommandListState, index3, commandKeybind, (KeybindContext) keybindContext)));
                remembered2 = (Function1) remembered2;
                matched = composer.changed(macroCommandListState) | composer.changed(index3);
                Object remembered3 = ComposeStateUtils.remember(composer, matched, () -> (Function0) (() -> CommandBindsEditorUi.resolveTarget(macroCommandListState, index3)));
                renderSection(index4, commandKeybind2, entries, (Function1) item2, (Function1) remembered, (Function1) remembered2, (Function0) remembered3, composer, CommandKeybind.count << 3);
                composer.endMovableGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiState(MutableState state) {
        resetUiState(state, !isUiState(state));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallback(Function1 callback, KeybindContext keybindContext, MutableState state) {
        callback.invoke(keybindContext);
        resetUiState(state, false);
        return Unit.INSTANCE;
    }

    private static final float getFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final String resolveText(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (String) state2.getValue();
    }

    public static final Unit renderContent(int idx, CommandKeybind commandKeybind, List list, Function1 callback, Function1 callback2, Function1 callback3, Function0 action, int index, Composer composer, int changed) {
        renderSection(idx, commandKeybind, list, callback, callback2, callback3, action, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetPrimary(CommandBindsEditorUi.MacroCommandListState macroCommandListState) {
        macroCommandListState.addDefaultEntry();
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(KeybindContext keybindContext, KeybindContext keybindContext2, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String str = (String) lookupMap.get(keybindContext);
            if (str == null) {
                str = keybindContext.name();
            }
            String text = str;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val;
            if (keybindContext == keybindContext2) {
                composer.startReplaceGroup(523287062);
                long color = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
                val = color;
            } else {
                composer.startReplaceGroup(523288052);
                long color2 = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, val2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final void renderSection(int idx, CommandKeybind commandKeybind, List list, Function1 callback, Function1 callback2, Function1 callback3, Function0 action, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(-2009577042);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= ((changed & 64) == 0 ? composer2.changed(commandKeybind) : composer2.changedInstance(commandKeybind)) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= ((changed & 512) == 0 ? composer2.changed(list) : composer2.changedInstance(list)) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            index |= composer2.changedInstance(callback2) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            index |= composer2.changedInstance(callback3) ? 131072 : 65536;
        }
        if ((changed & 1572864) == 0) {
            index |= composer2.changedInstance(action) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            Object obj = composer2.rememberedValue();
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
            boolean matched = (index & 14) == 4 | ((index & 896) == 256 || (index & 512) != 0 && composer2.changed(list));
            Object cachedValue = composer2.rememberedValue();
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                ConflictInfo conflictInfo = CommandBindsManager.INSTANCE.resolveCount(idx, commandKeybind.getEntry());
                composer2.updateRememberedValue(conflictInfo);
                item = conflictInfo;
            }
            ConflictInfo conflictInfo2 = (ConflictInfo) item;
            long val;
            if (isStateHolder(state)) {
                composer2.startReplaceGroup(1531769441);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.04F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1531770425);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            obj = ComposeInteraction.hoverable(ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), resolveTimestamp(state2), null, 2), mutableInteractionSource2, false, 2);
            byte sizeDp = 0;
            Vertical top = Arrangement.INSTANCE.getTop();
            cachedValue = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, (Horizontal) cachedValue, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 16;
            byte sizeDp3 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 12;
            sizeDp3 = 0;
            Modifier modifier2 = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp2));
            sizeDp3 = 8;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 438;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier2);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            KeybindCaptureWidget.renderSection(commandKeybind.getEntry(), callback, null, conflictInfo2, null, null, composer2, Keybind.STABILITY_FLAGS | 112 & index >> 6 | ConflictInfo.COMPOSE_STABILITY << 9, 52);
            renderSection(commandKeybind.getCommand(), callback2, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 112 & index >> 9, 0);
            renderSection(commandKeybind.getMode(), callback3, composer2, 112 & index >> 12);
            NebulaUiPrimitives.renderSectionAlt("trash-2", "Delete bind", action, null, false, true, false, 0.0F, 0.0F, composer2, 196662 | 896 & index >> 12, 472);
            composer2.endNode();
            if (conflictInfo2 == null) {
                composer2.startReplaceGroup(-415503197);
                composer2.endReplaceGroup();
                item = null;
            } else {
                composer2.startReplaceGroup(-415503196);
                byte sizeDp4 = 16;
                KeybindConflictBanner.renderConflictBanner(conflictInfo2, ComposeUnits.dp((float) sizeDp4), composer2, 48 | ConflictInfo.COMPOSE_STABILITY, 0);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CommandBindsEditorUi.renderContent(idx, commandKeybind, list, callback, callback2, callback3, action, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final void renderSection(KeybindContext keybindContext, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-651055379);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(keybindContext.ordinal()) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Object obj = composer2.rememberedValue();
            short mask = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableState state = ComposeStateUtils.mutableStateOf(false);
                composer2.updateRememberedValue(state);
                item = state;
            } else {
                item = obj;
            }
            MutableState state2 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state3 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (!isUiState(state2) && !isStateHolderPrimary(state3)) {
                composer2.startReplaceGroup(1401019648);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1401018239);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state4 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, "ModeBg", null, composer2, 384, 10);
            obj = AnimateAsStateKt.animateFloatAsState(isUiState(state2) ? 180.0F : 0.0F, null, 0.0F, "ModeChevron", null, composer2, 3072, 22);
            item = Modifier.Companion;
            mask = 140;
            Modifier modifier = ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) mask));
            byte sizeDp = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            item = ComposeInteraction.pointerHoverIcon(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getFACTOR()), NebulaUiPrimitives.getCORNER_SHAPE()), resolveTimestampPrimary(state4), null, 2), PointerIcon.Companion.getHand(), false, 2);
            Object mutableInteractionSource3 = mutableInteractionSource2;
            Object item2 = null;
            boolean matched2 = false;
            Object item3 = null;
            Object item4 = null;
            Object cachedValue = composer2.rememberedValue();
            short mask2 = 0;
            Object item5;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item6 = null;
                Object item7 = null;
                boolean matched3 = false;
                Object item8 = null;
                Modifier modifier3 = (Modifier) item;
                Function0 action = () -> CommandBindsEditorUi.resolveUiState(state2);
                item = modifier3;
                mutableInteractionSource3 = mutableInteractionSource2;
                item2 = item8;
                matched2 = matched3;
                item3 = item7;
                item4 = item6;
                composer2.updateRememberedValue(action);
                item5 = action;
            } else {
                item5 = cachedValue;
            }
            item = ComposeInteraction.clickable((Modifier) item, ((MutableInteractionSource) mutableInteractionSource3), (Indication) item2, matched2, (String) item3, (Role) item4, (Function0) item5, 28);
            short mask3 = 10;
            Modifier modifier4 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) mask3), 0.0F, 2);
            androidx.compose.foundation.layout.Arrangement.Horizontal spaceBetween = Arrangement.INSTANCE.getSpaceBetween();
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            mask2 = 432;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(spaceBetween, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier4);
            item = (String) lookupMap.get(keybindContext);
            if (item == null) {
                item = "Unknown";
            }
            String str = (String) item;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color3, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_style, composer2, 24576, 24576, 114666);
            item = Modifier.Companion;
            byte sizeDp2 = 4;
            SpacerKt.Spacer(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) sizeDp2)), composer2, 6);
            Painter painter = ComposeImageResources.rememberIconPainter("chevron-down", composer2, 6);
            long color4 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            item = Modifier.Companion;
            byte sizeDp3 = 10;
            boolean matched4 = false;
            item = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp3));
            matched4 = composer2.changed(obj);
            Object cachedValue2 = composer2.rememberedValue();
            if (!matched4 && cachedValue2 != Composer.Companion.getEmpty()) {
                mutableInteractionSource3 = cachedValue2;
            } else {
                Modifier modifier6 = (Modifier) item;
                final androidx.compose.runtime.State captured1 = (androidx.compose.runtime.State) obj;
                Function1 callback2 = graphicsLayerScope -> CommandBindsEditorUi.resolveStateHolder(captured1, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                item = modifier6;
                Object callback3 = callback2;
                composer2.updateRememberedValue(callback3);
                mutableInteractionSource3 = ((callback3));
            }
            Modifier modifier7 = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) mutableInteractionSource3);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, "Mode", modifier7, color4, composer2, 48 | Painter.$stable, 0);
            composer2.endNode();
            boolean isUiState = isUiState(state2);
            cachedValue = composer2.rememberedValue();
            if (cachedValue == Composer.Companion.getEmpty()) {
                boolean matched5 = isUiState;
                Object action2 = (kotlin.jvm.functions.Function0) (() -> CommandBindsEditorUi.resolveUiStatePrimary(state2));
                isUiState = matched5;
                composer2.updateRememberedValue(action2);
                mutableInteractionSource3 = ((action2));
            } else {
                mutableInteractionSource3 = cachedValue;
            }
            Function0 action3 = (Function0) mutableInteractionSource3;
            mask3 = 140;
            NebulaDropdownMenu.renderSection(isUiState, action3, ComposeUnits.dp((float) mask3), 0.0F, 0L, null, null, ComposableLambdaKt.rememberComposableLambda(-846365178, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> CommandBindsEditorUi.renderContent(keybindContext, callback, state2, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 12583344, 120);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CommandBindsEditorUi.renderContent(keybindContext, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final void resetUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final Unit resolveStateHolder(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setRotationZ(getFactor(state));
        return Unit.INSTANCE;
    }

    public static final Map getLookupMap() {
        return lookupMap;
    }

    private static final void resetUiStateAlt(MutableState state, String str) {
        state.setValue(str);
    }

    public static final Unit renderContent(KeybindContext keybindContext, Function1 callback, MutableState state, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            Iterable entries = KeybindContext.getEntries();
            for (Object item : entries) {
                KeybindContext keybindContext2 = (KeybindContext) item;
                boolean flag = keybindContext2 == keybindContext;
                byte sizeDp = 10;
                boolean matched = false;
                float dpSize = ComposeUnits.dp((float) sizeDp);
                sizeDp = 6;
                matched = false;
                PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_YgX7TsA(dpSize, ComposeUnits.dp((float) sizeDp));
                matched = composer2.changed(callback) | composer2.changed(keybindContext2.ordinal());
                Object remembered = ComposeStateUtils.remember(composer2, matched, () -> (Function0) (() -> CommandBindsEditorUi.resolveTransformCallback(callback, keybindContext2, state)));
                NebulaDropdownMenu.renderSection((Function0) remembered, null, flag, paddingValues, ComposableLambdaKt.rememberComposableLambda(-2015095703, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> CommandBindsEditorUi.renderContentExtra(keybindContext2, keybindContext, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 27648, 2);
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderContent(String str, Function1 callback, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(str, callback, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(CommandBindsEditorUi.MacroCommandListState macroCommandListState, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            String str = "Add bind";
            boolean flag = composer.changed(macroCommandListState);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text = "Add bind";
                item = ((kotlin.jvm.functions.Function0) () -> CommandBindsEditorUi.resolveTargetPrimary(macroCommandListState));
                str = text;
                Function0 action = (Function0) item;
                composer.updateRememberedValue(action);
                item = action;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, null, "plus", Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(CommandBindsEditorUi.MacroCommandListState macroCommandListState, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            String str = "Add bind";
            boolean flag = composer.changed(macroCommandListState);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text = "Add bind";
                item = ((kotlin.jvm.functions.Function0) () -> CommandBindsEditorUi.resolveTarget(macroCommandListState));
                str = text;
                Function0 action = (Function0) item;
                composer.updateRememberedValue(action);
                item = action;
            }
            NebulaUiPrimitives.renderSection(str, (Function0) item, null, "plus", Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    private static final void renderSection(String str2, Function1 callback, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-882995209);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str2) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            boolean flag = (index & 14) == 4;
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, flag, () -> ComposeStateUtils.mutableStateOf(str2));
            MutableState state2 = (MutableState) remembered;
            remembered = resolveText(state2);
            matched = composer2.changed(state2) | (index & 112) == 32;
            Object remembered2 = ComposeStateUtils.remember(composer2, matched, () -> ((kotlin.jvm.functions.Function1) str -> CommandBindsEditorUi.resolveTransformCallbackAlt(callback, state2, (java.lang.String) str)));
            NebulaUiPrimitives.renderSection((String) remembered, (Function1) remembered2, modifier, "/command", null, false, false, null, 0, null, null, null, null, null, composer2, 3072 | 896 & index, 0, 16368);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CommandBindsEditorUi.renderContent(str2, callback, captured2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static {
        Pair[] pairs = new Pair[] { TuplesKt.to(KeybindContext.OUTSIDE_GUI, "Outside GUI"), TuplesKt.to(KeybindContext.INSIDE_GUI, "Inside GUI"), TuplesKt.to(KeybindContext.EVERYWHERE, "Everywhere") };
        lookupMap = MapsKt.mapOf(pairs);
    }

    private static final CommandBindsEditorUi.MacroCommandListState rememberUiValue(Composer composer, int idx) {
        Object remembered = ComposeStateUtils.remember(composer, () -> new CommandBindsEditorUi.MacroCommandListState());
        return (CommandBindsEditorUi.MacroCommandListState) remembered;
    }

    public static final Unit resolveTarget(CommandBindsEditorUi.MacroCommandListState macroCommandListState, int idx) {
        macroCommandListState.removeEntryAt(idx);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStatePrimary(MutableState state) {
        resetUiState(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallbackAlt(Function1 callback, MutableState state, String str) {
        String text = StringsKt.take(str, 256);
        resetUiStateAlt(state, text);
        callback.invoke(text);
        return Unit.INSTANCE;
    }

    public static final void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(249810521);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            CommandBindsEditorUi.MacroCommandListState macroCommandListState = rememberUiValue(composer2, 0);
            CompositionLocal local_search_query = GuiNavigationLocals.getLOCAL_SEARCH_QUERY();
            boolean flag = false;
            Object obj = composer2.consume(local_search_query);
            String str = (String) obj;
            List entries = macroCommandListState.getEntries();
            flag = composer2.changed(entries) | composer2.changed(str);
            Object cachedValue = composer2.rememberedValue();
            Object item4;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item4 = cachedValue;
            } else {
                if (str.length() == 0) {
                    Iterable entries2 = macroCommandListState.getEntries();
                    Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries2, 10));
                    int index = 0;
                    for (Object item : entries2) {
                        int index2 = index++;
                        if (index2 < 0) {
                            CollectionsKt.throwIndexOverflow();
                        }
                        CommandKeybind commandKeybind = (CommandKeybind) item;
                        list.add(TuplesKt.to(index2, commandKeybind));
                    }
                    item4 = (List) list;
                } else {
                    Iterable entries3 = macroCommandListState.getEntries();
                    Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries3, 10));
                    int index3 = 0;
                    for (Object item2 : entries3) {
                        int index4 = index3++;
                        if (index4 < 0) {
                            CollectionsKt.throwIndexOverflow();
                        }
                        CommandKeybind commandKeybind2 = (CommandKeybind) item2;
                        list2.add(TuplesKt.to(index4, commandKeybind2));
                    }
                    entries3 = (List) list2;
                    list2 = new ArrayList();
                    for (Object item3 : entries3) {
                        Pair pair = (Pair) item3;
                        CommandKeybind commandKeybind3 = (CommandKeybind) pair.component2();
                        if (StringsKt.contains(commandKeybind3.getCommand(), str, true)) {
                            list2.add(item3);
                        }
                    }
                    item4 = (List) list2;
                }
                List list3 = (List) item4;
                composer2.updateRememberedValue(list3);
                item4 = list3;
            }
            List list4 = (List) item4;
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            byte sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            if (macroCommandListState.getEntries().isEmpty()) {
                composer2.startReplaceGroup(-826745843);
                NebulaUiPrimitives.renderSectionAlt("keyboard", "No command binds", "Bind a key to send a command in-game.", null, ComposableLambdaKt.rememberComposableLambda(1012539587, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> CommandBindsEditorUi.renderContentPrimary(macroCommandListState, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 25014, 8);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-826327684);
                Modifier modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                byte sizeDp2 = 6;
                Vertical top = Arrangement.INSTANCE.getTop();
                Horizontal start = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
                ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;
                NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(-895240204, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> CommandBindsEditorUi.renderCommandBind(list4, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(-1012876973, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> CommandBindsEditorUi.renderContent(macroCommandListState, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 432, 1);
                Modifier modifier5 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope2, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
                byte sizeDp3 = 0;
                Alignment topStart2 = Alignment.Companion.getTopStart();
                boolean matched = false;
                MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
                int index5 = 6 | 112 & sizeDp3 >> 6;
                BoxScope boxScope = BoxScopeInstance.INSTANCE;
                if (list4.isEmpty()) {
                    composer2.startReplaceGroup(-1112680246);
                    NebulaUiPrimitives.renderSectionAlt("search", "No command binds match \"" + str + "\"", "Try part of the command.", null, null, composer2, 390, 24);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-1112346314);
                    ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
                    item4 = ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14);
                    byte sizeDp4 = 24;
                    Modifier modifier7 = ComposeLayout.paddingAll((Modifier) item4, ComposeUnits.dp((float) sizeDp4));
                    byte sizeDp5 = 0;
                    Vertical top2 = Arrangement.INSTANCE.getTop();
                    Horizontal start2 = Alignment.Companion.getStart();
                    MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(top2, start2, composer2, 14 & sizeDp5 >> 3 | 112 & sizeDp5 >> 3);
                    ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier7);
                    NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(-509491200, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> CommandBindsEditorUi.renderContentAlt(list4, macroCommandListState, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48, 1);
                    composer2.endNode();
                    ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer2, 14 & index5, 30);
                    composer2.endReplaceGroup();
                }
                composer2.endNode();
                composer2.endNode();
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> CommandBindsEditorUi.renderContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget(CommandBindsEditorUi.MacroCommandListState macroCommandListState, int idx, CommandKeybind commandKeybind, KeybindContext keybindContext) {
        macroCommandListState.updateEntryAt(idx, CommandKeybind.copyWithDefaults(commandKeybind, null, 0, null, keybindContext, 0, 23, null));
        return Unit.INSTANCE;
    }

    public static final Unit renderCommandBind(List list, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            NebulaUiPrimitives.renderSectionAlt(list.size(), "command bind", null, composer, 48, 4);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetAlt(CommandBindsEditorUi.MacroCommandListState macroCommandListState, int idx, CommandKeybind commandKeybind, Keybind keybind) {
        macroCommandListState.updateEntryAt(idx, commandKeybind.resolveCommandKeybind(keybind));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTargetExtra(CommandBindsEditorUi.MacroCommandListState macroCommandListState, int idx, CommandKeybind commandKeybind, String str) {
        macroCommandListState.updateEntryAt(idx, CommandKeybind.copyWithDefaults(commandKeybind, null, 0, str, null, 0, 27, null));
        return Unit.INSTANCE;
    }

   public final static class MacroCommandListState {
      public final MutableState entriesState = ComposeStateUtils.mutableStateOf(CollectionsKt.toList(CommandKeybindManager.INSTANCE.getKeybinds()));

      public final List getEntries() {
         androidx.compose.runtime.State entriesState2 = this.entriesState;
         return (List)entriesState2.getValue();
      }

      public final void removeEntryAt(int idx) {
         CommandKeybindManager.INSTANCE.removeKeybindAt(idx);
         this.syncEntries();
      }

      public final void addDefaultEntry() {
         CommandKeybindManager.addKeybindDefault(CommandKeybindManager.INSTANCE, null, 1, null);
         this.syncEntries();
      }

      public final void syncEntries() {
         this.setEntries(CollectionsKt.toList(CommandKeybindManager.INSTANCE.getKeybinds()));
      }

      private void setEntries(List list) {
         MutableState entriesState2 = this.entriesState;
         entriesState2.setValue(list);
      }

      public final void updateEntryAt(int idx, CommandKeybind commandKeybind) {
         CommandKeybindManager.INSTANCE.updateKeybindAt(idx, commandKeybind);
         this.syncEntries();
      }
   }
}
