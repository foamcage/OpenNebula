package zip.nebula.client.ui.widget.input;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusRequesterModifierKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.input.pointer.AwaitPointerEventScope;
import androidx.compose.ui.input.pointer.PointerEvent;
import androidx.compose.ui.input.pointer.PointerEventPass;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.input.pointer.PointerInputChange;
import androidx.compose.ui.input.pointer.PointerInputEventHandler;
import androidx.compose.ui.input.pointer.PointerInputScope;
import androidx.compose.ui.input.pointer.SuspendingPointerInputFilterKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.RestrictedSuspendLambda;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.reflect.KFunction;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.client.gui.screens.Screen;
import zip.nebula.client.config.setting.ConflictInfo;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.feature.mining.hotm.HotmValidationSeverity;
import zip.nebula.client.ui.compose.input.ComposeInputKeyMapper;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.KeybindDisplayFormatter;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
public final class KeybindCaptureWidget {

    public static final void renderSection(Keybind keybind2, Function1 callback, Modifier modifier, ConflictInfo conflictInfo, Function1 callback2, Function1 callback3, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1308346);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(keybind2) : composer2.changedInstance(keybind2)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= ((idx & 4096) == 0 ? composer2.changed(conflictInfo) : composer2.changedInstance(conflictInfo)) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(callback2) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(callback3) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                conflictInfo = null;
            }
            if ((defaultFlags & 16) != 0) {
                callback2 = null;
            }
            if ((defaultFlags & 32) != 0) {
                callback3 = null;
            }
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
            item = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState state4 = (MutableState) item;
            item = ComposeStateUtils.remember(composer2, () -> SnapshotIntStateKt.mutableIntStateOf(0));
            MutableIntState intState2 = (MutableIntState) item;
            item = ComposeStateUtils.remember(composer2, () -> new KeybindCaptureWidget.KeybindCaptureController());
            KeybindCaptureWidget.KeybindCaptureController keybindCaptureController2 = (KeybindCaptureWidget.KeybindCaptureController) item;
            Object cachedValue = composer2.rememberedValue();
            boolean matched = false;
            if (cachedValue == Composer.Companion.getEmpty()) {
                FocusRequester focusRequester = new FocusRequester();
                composer2.updateRememberedValue(focusRequester);
                item = focusRequester;
            } else {
                item = cachedValue;
            }
            obj = (FocusRequester) item;
            item = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state5 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            item = isUiStateSecondary(state2);
            matched = false;
            Object cachedValue2 = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item2;
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                Boolean boolVal = (Boolean) item;
                item2 = ((kotlin.jvm.functions.Function1) disposableEffectScope -> KeybindCaptureWidget.resolveDisposableEffectResult(state2, (androidx.compose.runtime.DisposableEffectScope) disposableEffectScope));
                item = boolVal;
                Function1 callback4 = (Function1) item2;
                composer2.updateRememberedValue(callback4);
                item2 = callback4;
            } else {
                item2 = cachedValue2;
            }
            EffectsKt.DisposableEffect(item, (Function1) item2, composer2, 48);
            matched = (index & 57344) == 16384 | composer2.changedInstance(keybindCaptureController2) | (index & 458752) == 131072 | (index & 112) == 32;
            Object cachedValue3 = composer2.rememberedValue();
            boolean matched2 = false;
            if (!matched && cachedValue3 != Composer.Companion.getEmpty()) {
                item = cachedValue3;
            } else {
                final kotlin.jvm.functions.Function1 captured1 = callback2;
                final kotlin.jvm.functions.Function1 captured2 = callback3;
                Function1 callback5 = keybind -> KeybindCaptureWidget.resolveTransformCallback(captured1, keybindCaptureController2, captured2, callback, state2, state4, (Keybind) keybind);
                composer2.updateRememberedValue(callback5);
                item = callback5;
            }
            androidx.compose.runtime.State state6 = SnapshotStateKt.rememberUpdatedState(item, composer2, 0);
            item = isUiState(state4);
            matched = false;
            Object cachedValue4 = composer2.rememberedValue();
            matched2 = false;
            if (cachedValue4 == Composer.Companion.getEmpty()) {
                Boolean boolVal2 = (Boolean) item;
                item2 = new KeybindCaptureWidget.AsyncTask(state4, null);
                item = boolVal2;
                Function2 block = (Function2) item2;
                composer2.updateRememberedValue(block);
                item2 = block;
            } else {
                item2 = cachedValue4;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item2, composer2, 0);
            long val;
            if (isUiState(state4)) {
                composer2.startReplaceGroup(1257369933);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer2, 6), 0.25F);
                composer2.endReplaceGroup();
                val = color;
            } else if (isUiStateSecondary(state2)) {
                composer2.startReplaceGroup(1257372268);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.2F);
                composer2.endReplaceGroup();
                val = color2;
            } else if (isStateHolder(state5)) {
                composer2.startReplaceGroup(1257374316);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color3;
            } else {
                composer2.startReplaceGroup(1257376205);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color4;
            }
            androidx.compose.runtime.State state7 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, "KeybindBg", null, composer2, 384, 10);
            long val2;
            if (conflictInfo != null) {
                composer2.startReplaceGroup(1257386494);
                long val3 = KeybindConflictBanner.resolveConflictColor(conflictInfo.getSeverity(), composer2, 0);
                composer2.endReplaceGroup();
                val2 = val3;
            } else if (isUiStateSecondary(state2)) {
                composer2.startReplaceGroup(1257388903);
                long color5 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color5;
            } else {
                composer2.startReplaceGroup(1257390369);
                long color6 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color6;
            }
            androidx.compose.runtime.State state8 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, null, "KeybindBorder", null, composer2, 384, 10);
            long val4;
            if (isUiStateSecondary(state2)) {
                composer2.startReplaceGroup(1257395207);
                long color7 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color7;
            } else {
                composer2.startReplaceGroup(1257396197);
                long color8 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color8;
            }
            androidx.compose.runtime.State state9 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val4, null, "KeybindText", null, composer2, 384, 10);
            sizeDp = 120;
            matched2 = false;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(ComposeLayout.widthIn(modifier, ComposeUnits.dp((float) sizeDp), 0.0F, 2), NebulaUiPrimitives.getFACTOR()), NebulaUiPrimitives.getCORNER_SHAPE()), resolveTimestampSecondary(state7), null, 2);
            sizeDp = 1;
            matched2 = false;
            item = FocusRequesterModifierKt.focusRequester(ComposeInteraction.pointerHoverIcon(ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp), resolveTimestamp(state8), NebulaUiPrimitives.getCORNER_SHAPE()), PointerIcon.Companion.getHand(), false, 2), (FocusRequester) obj);
            matched2 = false;
            boolean matched3 = false;
            Object cachedValue5 = composer2.rememberedValue();
            byte sizeDp2 = 0;
            if (cachedValue5 == Composer.Companion.getEmpty()) {
                Modifier modifier2 = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function1) focusState -> KeybindCaptureWidget.resolveUiState(state2, (androidx.compose.ui.focus.FocusState) focusState));
                item = modifier2;
                Function1 callback6 = (Function1) item2;
                composer2.updateRememberedValue(callback6);
                item2 = callback6;
            } else {
                item2 = cachedValue5;
            }
            item = FocusChangedModifierKt.onFocusChanged((Modifier) item, (Function1) item2);
            matched2 = composer2.changedInstance(keybindCaptureController2) | composer2.changed(state6);
            matched3 = false;
            cachedValue5 = composer2.rememberedValue();
            sizeDp2 = 0;
            if (!matched2 && cachedValue5 != Composer.Companion.getEmpty()) {
                item2 = cachedValue5;
            } else {
                Modifier modifier3 = (Modifier) item;
                item2 = new KeybindCaptureWidget.StateData(keybindCaptureController2, state2, intState2, state6);
                item = modifier3;
                Function1 callback7 = (Function1) item2;
                composer2.updateRememberedValue(callback7);
                item2 = callback7;
            }
            item = KeyInputModifierKt.onPreviewKeyEvent((Modifier) item, (Function1) item2);
            item2 = Unit.INSTANCE;
            matched2 = composer2.changed(state6);
            matched3 = false;
            cachedValue5 = composer2.rememberedValue();
            sizeDp2 = 0;
            Object item3;
            if (!matched2 && cachedValue5 != Composer.Companion.getEmpty()) {
                item3 = cachedValue5;
            } else {
                Unit unit = (Unit) item2;
                Modifier modifier4 = (Modifier) item;
                PointerInputEventHandler pointerInputHandler = new KeybindCaptureWidget.PointerInputHandler(state2, state6);
                item = modifier4;
                item2 = unit;
                composer2.updateRememberedValue(pointerInputHandler);
                item3 = pointerInputHandler;
            }
            item = SuspendingPointerInputFilterKt.pointerInput((Modifier) item, item2, (PointerInputEventHandler) item3);
            item2 = mutableInteractionSource2;
            item3 = null;
            boolean matched4 = false;
            Object item4 = null;
            Object item5 = null;
            matched2 = composer2.changedInstance(keybindCaptureController2);
            matched3 = false;
            cachedValue5 = composer2.rememberedValue();
            sizeDp2 = 0;
            Object item6;
            if (!matched2 && cachedValue5 != Composer.Companion.getEmpty()) {
                item6 = cachedValue5;
            } else {
                Object item7 = null;
                Object item8 = null;
                boolean matched5 = false;
                Object item9 = null;
                Modifier modifier5 = (Modifier) item;
                final androidx.compose.ui.focus.FocusRequester captured3 = (FocusRequester) obj;
                Function0 action = () -> KeybindCaptureWidget.resolveTarget(keybindCaptureController2, captured3, state2, intState2);
                item = modifier5;
                item2 = mutableInteractionSource2;
                item3 = item9;
                matched4 = matched5;
                item4 = item8;
                item5 = item7;
                composer2.updateRememberedValue(action);
                item6 = action;
            }
            item = ComposeInteraction.clickable((Modifier) item, (MutableInteractionSource) item2, (Indication) item3, matched4, (String) item4, (Role) item5, (Function0) item6, 28);
            sizeDp = 12;
            matched2 = false;
            Modifier modifier6 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Alignment center = Alignment.Companion.getCenter();
            sizeDp2 = 48;
            matched3 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier6);
            String str = isUiStateSecondary(state2) ? KeybindDisplayFormatter.INSTANCE.resolveText(resolveCount(intState2), "...") : keybind2.getText();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val5 = resolveTimestampPrimary(state9);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val5, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, body_medium_style, composer2, 24576, 24576, 114666);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured4 = modifier;
            final ConflictInfo captured5 = conflictInfo;
            final kotlin.jvm.functions.Function1 captured6 = callback2;
            final kotlin.jvm.functions.Function1 captured7 = callback3;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeybindCaptureWidget.renderContent(keybind2, callback, captured4, captured5, captured6, captured7, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveUiState(MutableState state, FocusState focusState) {
        if (!focusState.isFocused()) {
            resetUiState(state, false);
        }
        return Unit.INSTANCE;
    }

    public static final Function1 resolveTransformCallback(androidx.compose.runtime.State state) {
        return getTransformCallback(state);
    }

    private static final int resolveCount(MutableIntState intState) {
        IntState intState2 = intState;
        return intState2.getIntValue();
    }

    public static final Unit resolveTransformCallback(Function1 callback, KeybindCaptureWidget.KeybindCaptureController keybindCaptureController, Function1 callback2, Function1 callback3, MutableState state, MutableState state2, Keybind keybind) {
        ConflictInfo conflictInfo = callback != null ? (ConflictInfo) callback.invoke(keybind) : null;
        resetUiState(state, false);
        keybindCaptureController.reset();
        if ((conflictInfo != null ? conflictInfo.getSeverity() : null) == HotmValidationSeverity.BLOCKED) {
            resetUiStatePrimary(state2, true);
            if (callback2 != null) {
                callback2.invoke(conflictInfo);
            }
        } else {
            callback3.invoke(keybind);
        }
        return Unit.INSTANCE;
    }

    private static final boolean isUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContent(Keybind keybind, Function1 callback, Modifier modifier, ConflictInfo conflictInfo, Function1 callback2, Function1 callback3, int idx, int index, Composer composer, int changed) {
        renderSection(keybind, callback, modifier, conflictInfo, callback2, callback3, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(KeybindSettingState keybindSettingState, Modifier modifier, ConflictInfo conflictInfo, Function1 callback, Function1 callback2, int idx, int index, Composer composer, int changed) {
        renderSection(keybindSettingState, modifier, conflictInfo, callback, callback2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final int resolveCountPrimary(MutableIntState intState) {
        return resolveCount(intState);
    }

    public static final DisposableEffectResult resolveDisposableEffectResult(MutableState state, DisposableEffectScope disposableEffectScope) {
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        ComposeScreen composeScreen = screen instanceof ComposeScreen ? (ComposeScreen) screen : null;
        ComposeScreen composeScreen2 = isUiStateSecondary(state) ? composeScreen : null;
        if (composeScreen2 != null) {
            MutableState escBlockedState = composeScreen2.getEscBlockedState();
            if (escBlockedState != null) {
                escBlockedState.setValue(true);
            }
        }
        return new KeybindCaptureWidget.Holder(composeScreen2);
    }

    public static final void renderSection(KeybindSettingState keybindSettingState, Modifier modifier, ConflictInfo conflictInfo, Function1 callback, Function1 callback2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1435484121);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(keybindSettingState) : composer2.changedInstance(keybindSettingState)) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(modifier) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= ((idx & 512) == 0 ? composer2.changed(conflictInfo) : composer2.changedInstance(conflictInfo)) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(callback) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(callback2) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 2) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 4) != 0) {
                conflictInfo = null;
            }
            if ((defaultFlags & 8) != 0) {
                callback = null;
            }
            if ((defaultFlags & 16) != 0) {
                callback2 = null;
            }
            androidx.compose.runtime.State state = keybindSettingState.observeAsState(composer2, KeybindSettingState.COMPOSE_STABILITY | 14 & index);
            Keybind keybind = getKeybind(state);
            boolean flag = (index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(keybindSettingState);
            Object obj = composer2.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                Keybind keybind2 = keybind;
                item = ((kotlin.jvm.functions.Function1) (_a0) -> { ((KeybindSettingState) (keybindSettingState)).updateValue(((zip.nebula.client.config.setting.Keybind) _a0)); return kotlin.Unit.INSTANCE; });
                keybind = keybind2;
                Object kFunction = item;
                composer2.updateRememberedValue(kFunction);
                item = kFunction;
            }
            renderSection(keybind, (Function1) item, modifier, conflictInfo, callback, callback2, composer2, Keybind.STABILITY_FLAGS | 896 & index << 3 | ConflictInfo.COMPOSE_STABILITY << 9 | 7168 & index << 3 | 57344 & index << 3 | 458752 & index << 3, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured8 = modifier;
            final ConflictInfo captured9 = conflictInfo;
            final kotlin.jvm.functions.Function1 captured10 = callback;
            final kotlin.jvm.functions.Function1 captured11 = callback2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> KeybindCaptureWidget.renderContent(keybindSettingState, captured8, captured9, captured10, captured11, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    private static final Keybind getKeybind(androidx.compose.runtime.State state) {
        return (Keybind) state.getValue();
    }

    public static final void processCounterState(MutableIntState intState, int idx) {
        resetCounterState(intState, idx);
    }

    private static final void resetCounterState(MutableIntState intState, int idx) {
        intState.setIntValue(idx);
    }

    private static final void resetUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final boolean isUiStatePrimary(MutableState state) {
        return isUiStateSecondary(state);
    }

    public static final void processUiState(MutableState state, boolean flag) {
        resetUiStatePrimary(state, flag);
    }

    public static final Unit resolveTarget(KeybindCaptureWidget.KeybindCaptureController keybindCaptureController, FocusRequester focusRequester, MutableState state, MutableIntState intState) {
        if (!isUiStateSecondary(state)) {
            keybindCaptureController.reset();
            resetCounterState(intState, KeybindDisplayFormatter.INSTANCE.getCount());
            ComposeUiReflectBridge.FocusRequester_requestFocus_3ESFkO8$default(focusRequester, 0, 1, null);
            resetUiState(state, true);
        }
        return Unit.INSTANCE;
    }

    private static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    private static final boolean isUiStateSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    private static final void resetUiStatePrimary(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    private static final Function1 getTransformCallback(androidx.compose.runtime.State state) {
        return (Function1) state.getValue();
    }

    private static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final boolean isUiStateAlternate(MutableState state) {
        return isUiState(state);
    }

    public static final class PointerInputHandler implements PointerInputEventHandler {

        public final MutableState uiState;

        public final androidx.compose.runtime.State stateHolder;

        @Override
        public final Object invoke(PointerInputScope pointerInputScope, Continuation continuation) {
            Object obj = pointerInputScope.awaitPointerEventScope(new KeybindCaptureWidget.PointerInputHandler.PointerGestureTask(this.uiState, this.stateHolder, null), continuation);
            return obj == IntrinsicsKt.getCOROUTINE_SUSPENDED() ? obj : Unit.INSTANCE;
        }

        public PointerInputHandler(MutableState uiState2, androidx.compose.runtime.State stateHolder2) {
            this.uiState = uiState2;
            this.stateHolder = stateHolder2;
        }

        public static final class PointerGestureTask extends RestrictedSuspendLambda implements Function2<Object, Object, Object> {

            public int label;

            public Object receiver;

            public final MutableState uiState;

            public final androidx.compose.runtime.State stateHolder;

            public PointerGestureTask(MutableState uiState2, androidx.compose.runtime.State stateHolder2, Continuation continuation) {
                super(2, continuation);
                this.uiState = uiState2;
                this.stateHolder = stateHolder2;
            }

            // $VF: Irreducible bytecode was duplicated to produce valid code
            @Override
            public final Object invokeSuspend(Object obj) {
                AwaitPointerEventScope receiver2 = (AwaitPointerEventScope) this.receiver;
                Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                Object item2;
                switch(this.label) {
                    case 0:
                        ResultKt.throwOnFailure(obj);
                        PointerEventPass Initial = PointerEventPass.Initial;
                        Continuation continuation = this;
                        this.receiver = receiver2;
                        this.label = 1;
                        item2 = receiver2.awaitPointerEvent(Initial, continuation);
                        if (item2 == coroutineSuspended) {
                            return coroutineSuspended;
                        }
                        break;
                    case 1:
                        ResultKt.throwOnFailure(obj);
                        item2 = obj;
                        break;
                    default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                }
                do {
                    PointerEvent pointerEvent = (PointerEvent) item2;
                    if (KeybindCaptureWidget.isUiStatePrimary(this.uiState) && ComposeInteraction.pointerEventTypeEquals(ComposeInteraction.pointerEventType(pointerEvent), ComposeUiReflectBridge.PointerEventType$Companion_getPress_7fucELk(PointerEventType.Companion)) && ComposeUiReflectBridge.PointerEvent_getButton_RaE_XpY(pointerEvent) != null) {
                        Key orCreate = com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.getOrCreate(ComposeInputKeyMapper.pointerButtonToGlfwButton(ComposeUiReflectBridge.PointerButton_unbox_impl(ComposeUiReflectBridge.PointerEvent_getButton_RaE_XpY(pointerEvent))));
                        KeybindCaptureWidget.resolveTransformCallback(this.stateHolder).invoke(new Keybind(orCreate, KeybindDisplayFormatter.INSTANCE.getCount()));
                        Iterable changes = pointerEvent.getChanges();
                        for (Object item : changes) {
                            PointerInputChange pointerInputChange = (PointerInputChange) item;
                            pointerInputChange.consume();
                        }
                    }
                    PointerEventPass Initial2 = PointerEventPass.Initial;
                    Continuation continuation2 = this;
                    this.receiver = receiver2;
                    this.label = 1;
                    item2 = receiver2.awaitPointerEvent(Initial2, continuation2);
                } while (item2 != coroutineSuspended);
                return coroutineSuspended;
            }

            @Override
            public final Continuation create(Object obj, Continuation continuation) {
                KeybindCaptureWidget.PointerInputHandler.PointerGestureTask pointerGestureTask = new KeybindCaptureWidget.PointerInputHandler.PointerGestureTask(this.uiState, this.stateHolder, continuation);
                pointerGestureTask.receiver = obj;
                return pointerGestureTask;
            }

            public final Object invokeSuspendBody(AwaitPointerEventScope awaitPointerEventScope, Continuation continuation) {
                return ((KeybindCaptureWidget.PointerInputHandler.PointerGestureTask) this.create(awaitPointerEventScope, continuation)).invokeSuspend(Unit.INSTANCE);
            }

            @Override
            public Object invoke(Object obj, Object obj2) {
                return this.invokeSuspendBody((AwaitPointerEventScope) obj, (Continuation) obj2);
            }
        }
    }

    public static final class Holder implements DisposableEffectResult {

        public final ComposeScreen clientClass;

        public Holder(ComposeScreen clientClass2) {
            this.clientClass = clientClass2;
        }

        @Override
        public void dispose() {
            if (this.clientClass != null) {
                MutableState escBlockedState = this.clientClass.getEscBlockedState();
                if (escBlockedState != null) {
                    escBlockedState.setValue(false);
                }
            }
        }
    }


    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final MutableState uiState;

        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    if (!KeybindCaptureWidget.isUiStateAlternate(this.uiState)) {
                        return Unit.INSTANCE;
                    }
                    long val = DurationKt.toDuration(600, DurationUnit.MILLISECONDS);
                    Continuation continuation = this;
                    this.label = 1;
                    if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                    }
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            KeybindCaptureWidget.processUiState(this.uiState, false);
            return Unit.INSTANCE;
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((KeybindCaptureWidget.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(MutableState uiState2, Continuation continuation) {
            super(2, continuation);
            this.uiState = uiState2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new KeybindCaptureWidget.AsyncTask(this.uiState, continuation);
        }
    }

    public static final class StateData implements Function1 {

        public final KeybindCaptureWidget.KeybindCaptureController clientClass;

        public final MutableState uiState;

        public final MutableIntState counterState;

        public final androidx.compose.runtime.State stateHolder;

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(ComposeUiReflectBridge.KeyEvent_unbox_impl((KeyEvent) obj));
        }

        public StateData(KeybindCaptureWidget.KeybindCaptureController clientClass2, MutableState uiState2, MutableIntState counterState2, androidx.compose.runtime.State stateHolder2) {
            this.clientClass = clientClass2;
            this.uiState = uiState2;
            this.counterState = counterState2;
            this.stateHolder = stateHolder2;
        }

        public final Boolean resolveActive(Object obj) {
            if (!KeybindCaptureWidget.isUiStatePrimary(this.uiState)) {
                return false;
            } else if (ComposeInteraction.keyEquals(ComposeInteraction.keyEventKey(obj), ComposeKeys.Unknown)) {
                return true;
            } else {
                Key keyFromCode = InputController.INSTANCE.getKeyFromCode(ComposeInputKeyMapper.composeKeyToGlfwKey(ComposeInteraction.keyEventKey(obj)));
                KeybindCaptureWidget.processCounterState(this.counterState, KeybindDisplayFormatter.INSTANCE.getCount());
                Keybind keybind = this.clientClass.onKeyEvent(keyFromCode, ComposeUiReflectBridge.KeyEventType_equals_impl0(ComposeUiReflectBridge.KeyEvent_desktopKt_getType_ZmokQxo(obj), ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion)), KeybindCaptureWidget.resolveCountPrimary(this.counterState));
                if (keybind != null) {
                    Keybind keybind2 = keybind;
                    KeybindCaptureWidget.resolveTransformCallback(this.stateHolder).invoke(keybind2);
                }
                return true;
            }
        }
    }

   public final static class KeybindCaptureController {
      public final Set heldModifierKeys = new LinkedHashSet();

      public final Keybind onKeyEvent(Key key, boolean flag, int idx) {
         if (Objects.equals(key, InputConstants.UNKNOWN)) {
            return null;
         } else if (flag && key.getType() == com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM && key.getValue() == 256) {
            return new Keybind(InputConstants.UNKNOWN);
         } else {
            int index = KeybindDisplayFormatter.INSTANCE.resolveCount(key);
            if (index != 0) {
               if (flag) {
                  this.heldModifierKeys.add(key);
               } else if (this.heldModifierKeys.remove(key)) {
                  return new Keybind(key, idx & ~index);
               }

               return null;
            } else {
               return flag ? new Keybind(key, idx) : null;
            }
         }
      }

      public final void reset() {
         this.heldModifierKeys.clear();
      }
   }
}
