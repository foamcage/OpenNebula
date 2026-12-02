package zip.nebula.client.ui.widget.primitive;

import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.input.TextFieldValue;
import androidx.compose.ui.text.input.VisualTransformation;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function6;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class NebulaTextValuePrimitives {

    private NebulaTextValuePrimitives() {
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
            Modifier fieldMod = NebulaInputPrimitives.resolveModifier(
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                focusRequester,
                onEnterAction
            );
            BasicTextFieldKt.BasicTextField(
                textFieldValue, onValueChange, fieldMod, enabled, false, textStyle, keyboardOptions, null,
                true, 0, 0, visualTransformation, null, interactionSource, cursorBrush, decorationBox,
                composer, 100663296 | 458752 & index << 12, 7168 & index << 3 | 458752 & index << 6, 5776
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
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
        Composer composer2 = composer.startRestartGroup(-146444030);
        int index = offset;
        int index2 = changed;
        if ((offset & 6) == 0) {
            index = offset | (composer2.changed(textFieldValue) ? 4 : 2);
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
            NebulaInputPrimitives.renderInputShell(
                modifier,
                textFieldValue.getText().isEmpty(),
                placeholder,
                iconName,
                enabled,
                isError,
                textStyle2,
                textAlign,
                trailingContent,
                ComposableLambdaKt.rememberComposableLambda(
                    -1434309549,
                    true,
                    (Function6) (rowScope, textStyle, interactionSource, content, innerComposer, innerChanged) ->
                        NebulaUiPrimitives.renderContentSecondary(
                            capturedFocus, capturedAction, textFieldValue, callback, capturedEnabled,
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
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> NebulaUiPrimitives.renderContent(
                textFieldValue, callback, capMod, capPlaceholder, capIcon, capEnabled, capError, capStyle, capAlign,
                capKeyboard, capVisual, capFocus, capTrailing, capAction, offset, changed, defaultFlags,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }
}
