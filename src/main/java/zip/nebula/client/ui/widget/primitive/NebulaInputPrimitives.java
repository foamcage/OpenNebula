package zip.nebula.client.ui.widget.primitive;

import androidx.compose.foundation.interaction.FocusInteractionKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusRequesterModifierKt;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.TextFieldValue;
import androidx.compose.ui.text.input.VisualTransformation;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function6;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NebulaInputPrimitives {

    private NebulaInputPrimitives() {
    }

    public static Modifier resolveModifier(Modifier modifier, FocusRequester focusRequester, Function0 action) {
        Modifier focusMod = focusRequester != null
            ? FocusRequesterModifierKt.focusRequester(Modifier.Companion, focusRequester)
            : Modifier.Companion;
        return KeyInputModifierKt.onPreviewKeyEvent(modifier.then(focusMod), new NebulaUiPrimitives.ActionEntry(action));
    }

    public static void renderInputShell(
        Modifier modifier,
        boolean isEmpty,
        String placeholder,
        String iconName,
        boolean enabled,
        boolean isError,
        TextStyle textStyle,
        int textAlign,
        Function2 trailingContent,
        Function6 fieldContent,
        Composer composer,
        int changed
    ) {
        Composer composer2 = composer.startRestartGroup(357941678);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(isEmpty) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(placeholder) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changed(iconName) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            index |= composer2.changed(enabled) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            index |= composer2.changed(isError) ? 131072 : 65536;
        }
        if ((changed & 1572864) == 0) {
            index |= composer2.changed(textStyle) ? 1048576 : 524288;
        }
        if ((changed & 12582912) == 0) {
            index |= composer2.changed(textAlign) ? 8388608 : 4194304;
        }
        if ((changed & 100663296) == 0) {
            index |= composer2.changedInstance(trailingContent) ? 67108864 : 33554432;
        }
        if ((changed & 805306368) == 0) {
            index |= composer2.changedInstance(fieldContent) ? 536870912 : 268435456;
        }
        if (composer2.shouldExecute((index & 306783379) != 306783378, index & 1)) {
            Object remembered = composer2.rememberedValue();
            if (remembered == Composer.Companion.getEmpty()) {
                remembered = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(remembered);
            }
            MutableInteractionSource interactionSource = (MutableInteractionSource) remembered;
            State focusedState = FocusInteractionKt.collectIsFocusedAsState(interactionSource, composer2, 6);
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long targetBorderColor;
            if (isError) {
                composer2.startReplaceGroup(384590656);
                targetBorderColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer2, 6), 0.7F);
                composer2.endReplaceGroup();
            } else if (NebulaUiPrimitives.isStateHolder(focusedState)) {
                composer2.startReplaceGroup(384592443);
                targetBorderColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if (NebulaUiPrimitives.isStateHolderFallback(hoveredState) && enabled) {
                composer2.startReplaceGroup(384594880);
                targetBorderColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(384596501);
                targetBorderColor = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State borderColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetBorderColor, null, null, null, composer2, 0, 14
            );
            long textColor;
            if (enabled) {
                composer2.startReplaceGroup(384599609);
                textColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(384600539);
                textColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            TextStyle resolvedStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                textStyle, textColor, TextUnitKt.getSp(13), null, null, null, null, null, 0L, null, null,
                null, 0L, null, null, null, textAlign, 0, TextUnitKt.getSp(16), null, null, null,
                0, 0, null, 16613372, null
            );
            Modifier bgMod = ComposeGraphics.backgroundDefault(
                ClipKt.clip(ComposeLayout.height(modifier, NebulaUiPrimitives.FACTOR), NebulaUiPrimitives.CORNER_SHAPE),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F),
                null,
                2
            );
            Modifier borderMod = ComposeInteraction.hoverable(
                ComposeGraphics.border(
                    bgMod,
                    ComposeUnits.dp(1.0F),
                    NebulaUiPrimitives.resolveTimestampPrimary(borderColorState),
                    NebulaUiPrimitives.CORNER_SHAPE
                ),
                interactionSource,
                false,
                2
            );
            Modifier rowMod = ComposeLayout.paddingHVDefault(borderMod, ComposeUnits.dp(10.0F), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            HorizontalOrVertical spaced = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
            Horizontal horizontal = spaced;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(
                horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, rowMod);
            int rowScopeFlags = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (iconName != null) {
                composer2.startReplaceGroup(-1884369635);
                Painter painter = ComposeImageResources.rememberIconPainter(iconName, composer2, 14 & index >> 9);
                long iconTint;
                if (NebulaUiPrimitives.isStateHolder(focusedState)) {
                    composer2.startReplaceGroup(-1861896681);
                    iconTint = ThemeColors.INSTANCE.primary(composer2, 6);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-1861895236);
                    iconTint = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                    composer2.endReplaceGroup();
                }
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    painter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F)),
                    iconTint, composer2, 432 | Painter.$stable, 0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1884087752);
                composer2.endReplaceGroup();
            }
            final TextStyle capturedStyle = resolvedStyle;
            fieldContent.invoke(
                rowScope,
                resolvedStyle,
                interactionSource,
                ComposableLambdaKt.rememberComposableLambda(
                    -1461277769,
                    true,
                    (Function3) (innerField, innerComposer, innerChanged) -> NebulaUiPrimitives.renderContent(
                        isEmpty,
                        placeholder,
                        capturedStyle,
                        (Function2) innerField,
                        (Composer) innerComposer,
                        ((Number) innerChanged).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                3456 | 14 & rowScopeFlags | 57344 & index >> 15
            );
            if (trailingContent == null) {
                composer2.startReplaceGroup(-1883533969);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1861874478);
                trailingContent.invoke(composer2, 14 & index >> 24);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContentAlt(
                modifier, isEmpty, placeholder, iconName, enabled, isError, textStyle, textAlign,
                trailingContent, fieldContent, changed, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    public static Unit renderPlaceholderDecorator(
        boolean isEmpty,
        String placeholder,
        TextStyle textStyle,
        Function2 innerTextField,
        Composer composer,
        int idx
    ) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changedInstance(innerTextField) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenterStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Modifier.Companion);
            if (isEmpty && !placeholder.isEmpty()) {
                composer.startReplaceGroup(1695607163);
                TextStyle placeholderStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                    textStyle,
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.5F),
                    0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null,
                    0, 0, 0L, null, null, null, 0, 0, null, 16777214, null
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    placeholder, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    0L, null, 0L, null, null, null, 0L, null, null, 0L,
                    0, false, 1, 0, null, placeholderStyle, composer, 48, 24576, 114684
                );
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1695880645);
                composer.endReplaceGroup();
            }
            innerTextField.invoke(composer, 14 & index);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderStringBasicField(
        FocusRequester focusRequester,
        Function0 onEnterAction,
        String value,
        Function1 onValueChange,
        boolean enabled,
        KeyboardOptions keyboardOptions,
        VisualTransformation visualTransformation,
        RowScope rowScope,
        TextStyle textStyle,
        MutableInteractionSource interactionSource,
        Function3 decorationBox,
        Composer composer,
        int idx
    ) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer.changed(textStyle) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer.changed(interactionSource) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer.changedInstance(decorationBox) ? 2048 : 1024;
        }
        if (composer.shouldExecute((index & 9363) != 9362, index & 1)) {
            SolidColor cursorBrush = KotlinReflectBridge.newSynthetic(
                SolidColor.class,
                "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ThemeColors.INSTANCE.primary(composer, 6),
                null
            );
            Modifier fieldMod = resolveModifier(
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                focusRequester,
                onEnterAction
            );
            BasicTextFieldKt.BasicTextField(
                value, onValueChange, fieldMod, enabled, false, textStyle, keyboardOptions, null,
                true, 0, 0, visualTransformation, null, interactionSource, cursorBrush, decorationBox,
                composer, 100663296 | 458752 & index << 12, 7168 & index << 3 | 458752 & index << 6, 5776
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderValueBasicField(
        FocusRequester focusRequester,
        Function0 onEnterAction,
        TextFieldValue textFieldValue,
        Function1 onValueChange,
        boolean enabled,
        KeyboardOptions keyboardOptions,
        VisualTransformation visualTransformation,
        RowScope rowScope,
        TextStyle textStyle,
        MutableInteractionSource interactionSource,
        Function3 decorationBox,
        Composer composer,
        int idx
    ) {
        return NebulaTextValuePrimitives.renderValueBasicField(
            focusRequester, onEnterAction, textFieldValue, onValueChange, enabled,
            keyboardOptions, visualTransformation, rowScope, textStyle, interactionSource,
            decorationBox, composer, idx
        );
    }

    public static void renderValueTextField(
        TextFieldValue textFieldValue,
        Function1 callback,
        Modifier modifier,
        String placeholder,
        String iconName,
        boolean enabled,
        boolean isError,
        TextStyle textStyle2,
        int textAlign,
        KeyboardOptions keyboardOptions,
        VisualTransformation visualTransformation,
        FocusRequester focusRequester,
        Function2 trailingContent,
        Function0 onEnterAction,
        Composer composer,
        int offset,
        int changed,
        int defaultFlags
    ) {
        NebulaTextValuePrimitives.renderValueTextField(
            textFieldValue, callback, modifier, placeholder, iconName, enabled, isError,
            textStyle2, textAlign, keyboardOptions, visualTransformation, focusRequester,
            trailingContent, onEnterAction, composer, offset, changed, defaultFlags
        );
    }

    public static void renderStringTextField(
        String str,
        Function1 callback,
        Modifier modifier,
        String placeholder,
        String iconName,
        boolean enabled,
        boolean isError,
        TextStyle textStyle2,
        int textAlign,
        KeyboardOptions keyboardOptions,
        VisualTransformation visualTransformation,
        FocusRequester focusRequester,
        Function2 trailingContent,
        Function0 onEnterAction,
        Composer composer,
        int offset,
        int changed,
        int defaultFlags
    ) {
        Composer composer2 = composer.startRestartGroup(-1125388881);
        int index = offset;
        int index2 = changed;
        if ((offset & 6) == 0) {
            index = offset | (composer2.changed(str) ? 4 : 2);
        }
        if ((offset & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((offset & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((offset & 3072) == 0) {
            index |= composer2.changed(placeholder) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((offset & 24576) == 0) {
            index |= composer2.changed(iconName) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((offset & 196608) == 0) {
            index |= composer2.changed(enabled) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((offset & 1572864) == 0) {
            index |= composer2.changed(isError) ? 1048576 : 524288;
        }
        if ((offset & 12582912) == 0) {
            index |= (defaultFlags & 128) == 0 && composer2.changed(textStyle2) ? 8388608 : 4194304;
        }
        if ((offset & 100663296) == 0) {
            index |= (defaultFlags & 256) == 0 && composer2.changed(textAlign) ? 67108864 : 33554432;
        }
        if ((defaultFlags & 512) != 0) {
            index |= 805306368;
        } else if ((offset & 805306368) == 0) {
            index |= composer2.changed(keyboardOptions) ? 536870912 : 268435456;
        }
        if ((defaultFlags & 1024) != 0) {
            index2 = changed | 6;
        } else if ((changed & 6) == 0) {
            index2 = changed | (composer2.changed(visualTransformation) ? 4 : 2);
        }
        if ((defaultFlags & 2048) != 0) {
            index2 |= 48;
        } else if ((changed & 48) == 0) {
            index2 |= composer2.changed(focusRequester) ? 32 : 16;
        }
        if ((defaultFlags & 4096) != 0) {
            index2 |= 384;
        } else if ((changed & 384) == 0) {
            index2 |= composer2.changedInstance(trailingContent) ? 256 : 128;
        }
        if ((defaultFlags & 8192) != 0) {
            index2 |= 3072;
        } else if ((changed & 3072) == 0) {
            index2 |= composer2.changedInstance(onEnterAction) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 306783379) != 306783378 || (index2 & 1171) != 1170, index & 1)) {
            composer2.startDefaults();
            if ((offset & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 128) != 0) {
                    index &= -29360129;
                }
                if ((defaultFlags & 256) != 0) {
                    index &= -234881025;
                }
            } else {
                if ((defaultFlags & 4) != 0) {
                    modifier = Modifier.Companion;
                }
                if ((defaultFlags & 8) != 0) {
                    placeholder = "";
                }
                if ((defaultFlags & 16) != 0) {
                    iconName = null;
                }
                if ((defaultFlags & 32) != 0) {
                    enabled = true;
                }
                if ((defaultFlags & 64) != 0) {
                    isError = false;
                }
                if ((defaultFlags & 128) != 0) {
                    textStyle2 = NebulaTypography.INSTANCE.getBODY_STYLE();
                    index &= -29360129;
                }
                if ((defaultFlags & 256) != 0) {
                    textAlign = ComposeGraphics.textAlignStart();
                    index &= -234881025;
                }
                if ((defaultFlags & 512) != 0) {
                    keyboardOptions = KeyboardOptions.Companion.getDefault();
                }
                if ((defaultFlags & 1024) != 0) {
                    visualTransformation = VisualTransformation.Companion.getNone();
                }
                if ((defaultFlags & 2048) != 0) {
                    focusRequester = null;
                }
                if ((defaultFlags & 4096) != 0) {
                    trailingContent = null;
                }
                if ((defaultFlags & 8192) != 0) {
                    onEnterAction = null;
                }
            }
            composer2.endDefaults();
            final FocusRequester capturedFocus = focusRequester;
            final Function0 capturedAction = onEnterAction;
            final boolean capturedEnabled = enabled;
            final KeyboardOptions capturedKeyboard = keyboardOptions;
            final VisualTransformation capturedVisual = visualTransformation;
            renderInputShell(
                modifier,
                str.isEmpty(),
                placeholder,
                iconName,
                enabled,
                isError,
                textStyle2,
                textAlign,
                trailingContent,
                ComposableLambdaKt.rememberComposableLambda(
                    1407027712,
                    true,
                    (Function6) (rowScope, textStyle, interactionSource, content, innerComposer, innerChanged) ->
                        NebulaUiPrimitives.renderContent(
                            capturedFocus, capturedAction, str, callback, capturedEnabled,
                            capturedKeyboard, capturedVisual,
                            (RowScope) rowScope, (TextStyle) textStyle,
                            (MutableInteractionSource) interactionSource, (Function3) content,
                            (Composer) innerComposer, ((Number) innerChanged).intValue()
                        ),
                    composer2,
                    54
                ),
                composer2,
                805306368 | 14 & index >> 6 | 896 & index >> 3 | 7168 & index >> 3
                    | 57344 & index >> 3 | 458752 & index >> 3 | 3670016 & index >> 3
                    | 29360128 & index >> 3 | 234881024 & index2 << 18
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            final String capPlaceholder = placeholder;
            final String capIcon = iconName;
            final boolean capEnabled = enabled;
            final boolean capError = isError;
            final TextStyle capStyle = textStyle2;
            final int capAlign = textAlign;
            final KeyboardOptions capKeyboard = keyboardOptions;
            final VisualTransformation capVisual = visualTransformation;
            final FocusRequester capFocus = focusRequester;
            final Function2 capTrailing = trailingContent;
            final Function0 capAction = onEnterAction;
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContentAlt(
                str, callback, capMod, capPlaceholder, capIcon, capEnabled, capError, capStyle, capAlign,
                capKeyboard, capVisual, capFocus, capTrailing, capAction, offset, changed, defaultFlags,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }
}
