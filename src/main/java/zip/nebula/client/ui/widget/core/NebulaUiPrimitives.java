package zip.nebula.client.ui.widget.core;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.Animatable;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.AnimationSpec;
import androidx.compose.animation.core.EasingKt;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.interaction.FocusInteractionKt;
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
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.foundation.text.KeyboardOptions;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.focus.FocusRequester;
import androidx.compose.ui.focus.FocusRequesterModifierKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.input.key.Key;
import androidx.compose.ui.input.key.KeyEvent;
import androidx.compose.ui.input.key.KeyEventType;
import androidx.compose.ui.input.key.KeyInputModifierKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.input.TextFieldValue;
import androidx.compose.ui.text.input.VisualTransformation;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Locale;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function6;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeKeys;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class NebulaUiPrimitives {

    public static final RoundedCornerShape CORNER_SHAPE;

    public static final RoundedCornerShape PRIMARY_CORNER_SHAPE;

    public static final float FACTOR;

    public static final void renderSection(boolean flag, Function1 callback, Modifier modifier, boolean flag2, boolean flag3, Composer composer2, int idx, int defaultFlags) {
        NebulaUiPrimitivesSections.renderSection(flag, callback, modifier, flag2, flag3, composer2, idx, defaultFlags);
    }

    public static final Unit renderContent(int idx, String str, String str2, int index, int offset, Composer composer, int changed) {
        renderSectionAlt(idx, str, str2, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), offset);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(TextFieldValue textFieldValue, Function1 callback, Modifier modifier, String str, String str2, boolean flag, boolean flag2, TextStyle textStyle, int idx, KeyboardOptions keyboardOptions, VisualTransformation visualTransformation, FocusRequester focusRequester, Function2 block, Function0 action, int index, int offset, int step, Composer composer, int changed) {
        renderSectionAlt(textFieldValue, callback, modifier, str, str2, flag, flag2, textStyle, idx, keyboardOptions, visualTransformation, focusRequester, block, action, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), RecomposeScopeImplKt.updateChangedFlags(offset), step);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(Modifier modifier, Function3 content, Function3 content2, int idx, int index, Composer composer, int changed) {
        renderSectionExtra(modifier, content, content2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final void renderSection(String str, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-2122297044);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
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
            String text = str.toUpperCase(Locale.ROOT);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
            long sp = TextUnitKt.getSp(11);
            long sp2 = TextUnitKt.getSp(14);
            FontWeight bold = FontWeight.Companion.getBold();
            long sp3 = TextUnitKt.getSp(1);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, modifier, color, null, sp, null, bold, null, sp3, null, null, sp2, 0, false, 0, 0, null, body_style, composer2, 102260736 | 112 & index, 48, 128680);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured5 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContentSecondary(str, captured5, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final void renderSection(Modifier modifier, boolean flag, String str, String str2, boolean flag2, boolean flag3, TextStyle textStyle, int idx, Function2 block2, Function6 function6, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(357941678);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= composer2.changed(str) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= composer2.changed(str2) ? 2048 : 1024;
        }
        if ((changed & 24576) == 0) {
            index |= composer2.changed(flag2) ? 16384 : 8192;
        }
        if ((changed & 196608) == 0) {
            index |= composer2.changed(flag3) ? 131072 : 65536;
        }
        if ((changed & 1572864) == 0) {
            index |= composer2.changed(textStyle) ? 1048576 : 524288;
        }
        if ((changed & 12582912) == 0) {
            index |= composer2.changed(idx) ? 8388608 : 4194304;
        }
        if ((changed & 100663296) == 0) {
            index |= composer2.changedInstance(block2) ? 67108864 : 33554432;
        }
        if ((changed & 805306368) == 0) {
            index |= composer2.changedInstance(function6) ? 536870912 : 268435456;
        }
        if (composer2.shouldExecute((index & 306783379) != 306783378, index & 1)) {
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
            androidx.compose.runtime.State state = FocusInteractionKt.collectIsFocusedAsState(mutableInteractionSource2, composer2, 6);
            androidx.compose.runtime.State state2 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (flag3) {
                composer2.startReplaceGroup(384590656);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer2, 6), 0.7F);
                composer2.endReplaceGroup();
                val = color;
            } else if (isStateHolder(state)) {
                composer2.startReplaceGroup(384592443);
                long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            } else if (isStateHolderFallback(state2) && flag2) {
                composer2.startReplaceGroup(384594880);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val = color3;
            } else {
                composer2.startReplaceGroup(384596501);
                long color4 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val = color4;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            long val2;
            if (flag2) {
                composer2.startReplaceGroup(384599609);
                long color5 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color5;
            } else {
                composer2.startReplaceGroup(384600539);
                long color6 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color6;
            }
            long val3 = val2;
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(16);
            obj = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(textStyle, val3, sp, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, idx, 0, sp2, null, null, null, 0, 0, null, 16613372, null);
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(modifier, FACTOR), CORNER_SHAPE), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), null, 2);
            byte sizeDp = 1;
            item = ComposeInteraction.hoverable(ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp), resolveTimestampPrimary(state3), CORNER_SHAPE), mutableInteractionSource2, false, 2);
            sizeDp = 10;
            Modifier modifier2 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp2 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            int index2 = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            if (str2 != null) {
                composer2.startReplaceGroup(-1884369635);
                Painter painter = ComposeImageResources.rememberIconPainter(str2, composer2, 14 & index >> 9);
                long val4;
                if (isStateHolder(state)) {
                    composer2.startReplaceGroup(-1861896681);
                    long color7 = ThemeColors.INSTANCE.primary(composer2, 6);
                    composer2.endReplaceGroup();
                    val4 = color7;
                } else {
                    composer2.startReplaceGroup(-1861895236);
                    long color8 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                    composer2.endReplaceGroup();
                    val4 = color8;
                }
                long val5 = val4;
                item = Modifier.Companion;
                byte sizeDp3 = 13;
                Modifier modifier4 = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp3));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier4, val5, composer2, 432 | Painter.$stable, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1884087752);
                composer2.endReplaceGroup();
            }
            final androidx.compose.ui.text.TextStyle captured6 = (TextStyle) obj;
            function6.invoke(rowScope, obj, mutableInteractionSource2, ComposableLambdaKt.rememberComposableLambda(-1461277769, true, ((kotlin.jvm.functions.Function3) (block, composer, number) -> NebulaUiPrimitives.renderContent(flag, str, captured6, (kotlin.jvm.functions.Function2) block, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 3456 | 14 & index2 | 57344 & index >> 15);
            if (block2 == null) {
                composer2.startReplaceGroup(-1883533969);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1861874478);
                block2.invoke(composer2, 14 & index >> 24);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContentAlt(modifier, flag, str, str2, flag2, flag3, textStyle, idx, block2, function6, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final boolean isStateHolder(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContent(FocusRequester focusRequester, Function0 action, String str, Function1 callback, boolean flag, KeyboardOptions keyboardOptions, VisualTransformation visualTransformation, RowScope rowScope, TextStyle textStyle, MutableInteractionSource mutableInteractionSource, Function3 content, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer.changed(textStyle) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer.changed(mutableInteractionSource) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer.changedInstance(content) ? 2048 : 1024;
        }
        if (composer.shouldExecute((index & 9363) != 9362, index & 1)) {
            SolidColor solidColor = KotlinReflectBridge.newSynthetic(SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer, 6), null);
            Modifier modifier = resolveModifier(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), focusRequester, action);
            BasicTextFieldKt.BasicTextField(str, callback, modifier, flag, false, textStyle, keyboardOptions, null, true, 0, 0, visualTransformation, null, mutableInteractionSource, solidColor, content, composer, 100663296 | 458752 & index << 12, 7168 & index << 3 | 458752 & index << 6, 5776);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final boolean isStateHolderPrimary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final boolean isStateHolderSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final long resolveTimestampPrimary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit resolveTransformCallback(Function1 callback, boolean flag) {
        callback.invoke(!flag);
        return Unit.INSTANCE;
    }

    static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContent(String str, Function0 action, Modifier modifier, String str2, float floatVal, boolean flag, Function3 content, Function3 content2, int idx, int index, Composer composer, int changed) {
        renderSection(str, action, modifier, str2, floatVal, flag, content, content2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    static final long resolveTimestampAlternate(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    static final long resolveTimestampFallback(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit getAnimatable(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(KotlinReflectBridge.unboxFloat(animatable.getValue()));
        return Unit.INSTANCE;
    }

    public static final Unit resolveTarget() {
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(String str, Function1 callback, Modifier modifier, String str2, String str3, boolean flag, boolean flag2, TextStyle textStyle, int idx, KeyboardOptions keyboardOptions, VisualTransformation visualTransformation, FocusRequester focusRequester, Function2 block, Function0 action, int index, int offset, int step, Composer composer, int changed) {
        renderSection(str, callback, modifier, str2, str3, flag, flag2, textStyle, idx, keyboardOptions, visualTransformation, focusRequester, block, action, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1), RecomposeScopeImplKt.updateChangedFlags(offset), step);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(boolean flag, String str, TextStyle textStyle, Function2 block, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changedInstance(block) ? 4 : 2);
        }
        if (composer.shouldExecute((index & 19) != 18, index & 1)) {
            Alignment centerStart = Alignment.Companion.getCenterStart();
            byte sizeDp = 48;
            Modifier Companion = Modifier.Companion;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(centerStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            if (flag && str.length() > 0) {
                composer.startReplaceGroup(1695607163);
                TextStyle textStyle2 = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(textStyle, ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.5F), 0L, null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777214, null);
                Modifier modifier2 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, modifier2, 0L, null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 1, 0, null, textStyle2, composer, 48, 24576, 114684);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1695880645);
                composer.endReplaceGroup();
            }
            block.invoke(composer, 14 & index);
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final boolean isStateHolderAlternate(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final void renderSection(String str, Function1 callback, Modifier modifier, String str2, String str3, boolean flag, boolean flag2, TextStyle textStyle2, int idx, KeyboardOptions keyboardOptions, VisualTransformation visualTransformation, FocusRequester focusRequester, Function2 block, Function0 action, Composer composer2, int offset, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1125388881);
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
            index |= composer2.changed(str2) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((offset & 24576) == 0) {
            index |= composer2.changed(str3) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((offset & 196608) == 0) {
            index |= composer2.changed(flag) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((offset & 1572864) == 0) {
            index |= composer2.changed(flag2) ? 1048576 : 524288;
        }
        if ((offset & 12582912) == 0) {
            index |= (defaultFlags & 128) == 0 && composer2.changed(textStyle2) ? 8388608 : 4194304;
        }
        if ((offset & 100663296) == 0) {
            index |= (defaultFlags & 256) == 0 && composer2.changed(idx) ? 67108864 : 33554432;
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
            index2 |= composer2.changedInstance(block) ? 256 : 128;
        }
        if ((defaultFlags & 8192) != 0) {
            index2 |= 3072;
        } else if ((changed & 3072) == 0) {
            index2 |= composer2.changedInstance(action) ? 2048 : 1024;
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
                    str2 = "";
                }
                if ((defaultFlags & 16) != 0) {
                    str3 = null;
                }
                if ((defaultFlags & 32) != 0) {
                    flag = true;
                }
                if ((defaultFlags & 64) != 0) {
                    flag2 = false;
                }
                if ((defaultFlags & 128) != 0) {
                    textStyle2 = NebulaTypography.INSTANCE.getBODY_STYLE();
                    index &= -29360129;
                }
                if ((defaultFlags & 256) != 0) {
                    idx = ComposeGraphics.textAlignStart();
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
                    block = null;
                }
                if ((defaultFlags & 8192) != 0) {
                    action = null;
                }
            }
            composer2.endDefaults();
            final androidx.compose.ui.focus.FocusRequester captured7 = focusRequester;
            final kotlin.jvm.functions.Function0 captured8 = action;
            final boolean captured9 = flag;
            final androidx.compose.foundation.text.KeyboardOptions captured10 = keyboardOptions;
            final androidx.compose.ui.text.input.VisualTransformation captured11 = visualTransformation;
            renderSection(modifier, str.length() == 0, str2, str3, flag, flag2, textStyle2, idx, block, ComposableLambdaKt.rememberComposableLambda(1407027712, true, ((kotlin.jvm.functions.Function6) (rowScope, textStyle, mutableInteractionSource, content, composer, number) -> NebulaUiPrimitives.renderContent(captured7, captured8, str, callback, captured9, captured10, captured11, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.ui.text.TextStyle) textStyle, (androidx.compose.foundation.interaction.MutableInteractionSource) mutableInteractionSource, (kotlin.jvm.functions.Function3) content, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 805306368 | 14 & index >> 6 | 896 & index >> 3 | 7168 & index >> 3 | 57344 & index >> 3 | 458752 & index >> 3 | 3670016 & index >> 3 | 29360128 & index >> 3 | 234881024 & index2 << 18);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured12 = modifier;
            final java.lang.String captured13 = str2;
            final java.lang.String captured14 = str3;
            final boolean captured15 = flag;
            final boolean captured16 = flag2;
            final androidx.compose.ui.text.TextStyle captured17 = textStyle2;
            final int captured18 = idx;
            final androidx.compose.foundation.text.KeyboardOptions captured19 = keyboardOptions;
            final androidx.compose.ui.text.input.VisualTransformation captured20 = visualTransformation;
            final androidx.compose.ui.focus.FocusRequester captured21 = focusRequester;
            final kotlin.jvm.functions.Function2 captured22 = block;
            final kotlin.jvm.functions.Function0 captured23 = action;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContentAlt(str, callback, captured12, captured13, captured14, captured15, captured16, captured17, captured18, captured19, captured20, captured21, captured22, captured23, offset, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(boolean flag, Function1 callback, Modifier modifier, boolean flag2, int idx, int index, Composer composer, int changed) {
        renderSection(flag, callback, modifier, flag2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    static final Modifier resolveModifier(Modifier modifier, FocusRequester focusRequester, Function0 action) {
        return KeyInputModifierKt.onPreviewKeyEvent(modifier.then(focusRequester != null ? FocusRequesterModifierKt.focusRequester(Modifier.Companion, focusRequester) : Modifier.Companion), new NebulaUiPrimitives.ActionEntry(action));
    }

    public static final Unit resolveEnabled(boolean flag, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(flag ? 1.0F : 0.5F);
        return Unit.INSTANCE;
    }

    public static final void renderSectionAlt(String str, String str2, String str3, Modifier modifier, Function3 content, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1360163759);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(str3) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changedInstance(content) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 16) != 0) {
                content = null;
            }
            Modifier modifier2 = ComposeLayout.fillMaxSize(modifier, 0.0F, 1);
            byte sizeDp = 24;
            Modifier modifier3 = ComposeLayout.paddingAll(modifier2, ComposeUnits.dp((float) sizeDp));
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            androidx.compose.ui.Alignment.Horizontal centerHorizontally = Alignment.Companion.getCenterHorizontally();
            byte sizeDp3 = 12;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, centerHorizontally, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, Companion);
            Painter painter = ComposeImageResources.rememberIconPainter(str, composer2, 14 & index);
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F);
            modifier2 = Modifier.Companion;
            byte sizeDp4 = 40;
            int index2 = 0;
            Modifier modifier6 = ComposeLayout.size(modifier2, ComposeUnits.dp((float) sizeDp4));
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier6, color, composer2, 432 | Painter.$stable, 0);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(15);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index >> 3, 0, 131050);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            sp = TextUnitKt.getSp(13);
            index2 = ComposeGraphics.textAlignCenter();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str3, null, color, null, sp, null, null, null, 0L, null, ComposeGraphics.textAlignBox(index2), 0L, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index >> 6, 0, 130026);
            if (content != null) {
                composer2.startReplaceGroup(1381220560);
                modifier2 = Modifier.Companion;
                byte sizeDp5 = 4;
                byte sizeDp6 = 0;
                Modifier modifier7 = ComposeLayout.paddingLTRB(modifier2, 0.0F, ComposeUnits.dp((float) sizeDp5), 0.0F, 0.0F, 13);
                sizeDp6 = 8;
                Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
                Vertical centerVertically = Alignment.Companion.getCenterVertically();
                index2 = 438 | 7168 & index >> 3;
                MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier7);
                content.invoke(RowScopeInstance.INSTANCE, composer2, 6 | 112 & index2 >> 6);
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1381502133);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured24 = modifier;
            final kotlin.jvm.functions.Function3 captured25 = content;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContentAlt(str, str2, str3, captured24, captured25, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContentAlt(Modifier modifier, Function3 content, int idx, int index, Composer composer, int changed) {
        renderSectionExtra(modifier, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    static final long resolveTimestampExtended(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContentExtra(float floatVal, float floatVal2, int idx, int index, Composer composer, int changed) {
        renderSectionAlt(floatVal, floatVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(String str, long longVal, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(str, longVal, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit resolveTransformCallbackPrimary(Function1 callback, boolean flag) {
        callback.invoke(!flag);
        return Unit.INSTANCE;
    }

    public static final void renderSection(String str, long longVal, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1543005488);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(longVal) ? 32 : 16;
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
            byte sizeDp = 4;
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(longVal, 0.12F), null, 2);
            sizeDp = 6;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            sizeDp = 2;
            Modifier modifier3 = ComposeLayout.paddingHV(modifier2, dpSize, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long sp = TextUnitKt.getSp(11);
            long sp2 = TextUnitKt.getSp(14);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, longVal, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 1, 0, null, body_medium_style, composer2, 24576 | 14 & index | 896 & index << 3, 24624, 112618);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured26 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContentExtra(str, longVal, captured26, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(Modifier modifier, boolean flag, String str, String str2, boolean flag2, boolean flag3, TextStyle textStyle, int idx, Function2 block, Function6 function6, int index, Composer composer, int changed) {
        renderSection(modifier, flag, str, str2, flag2, flag3, textStyle, idx, block, function6, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(boolean flag, Function1 callback, Modifier modifier, boolean flag2, boolean flag3, int idx, int index, Composer composer, int changed) {
        renderSection(flag, callback, modifier, flag2, flag3, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    static {
        byte byteVal = 6;
        CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        byteVal = 12;
        PRIMARY_CORNER_SHAPE = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) byteVal));
        byteVal = 32;
        FACTOR = ComposeUnits.dp((float) byteVal);
    }

    static final long resolveTimestampInternal(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final void renderSection(boolean flag, Function1 callback, Modifier modifier, boolean flag2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(162761320);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(flag) ? 4 : 2);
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
            index |= composer2.changed(flag2) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                flag2 = true;
            }
            Object obj = composer2.rememberedValue();
            boolean matched = false;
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
                composer2.startReplaceGroup(1794817909);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(1794819162);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color2;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, ComposeInteraction.tween(200, 0, null, 6), null, null, composer2, 48, 12);
            androidx.compose.runtime.State state3 = AnimateAsStateKt.animateFloatAsState(flag ? 1.0F : -1.0F, ComposeInteraction.tween(200, 0, null, 6), 0.0F, null, null, composer2, 48, 28);
            byte sizeDp = 42;
            matched = false;
            item = ComposeLayout.width(modifier, ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 22;
            matched = false;
            item = ComposeLayout.height((Modifier) item, ComposeUnits.dp((float) sizeDp2));
            matched = (index & 7168) == 2048;
            boolean matched2 = false;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp3 = 0;
            Object item2;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier2 = (Modifier) item;
                final boolean captured27 = flag2;
                item2 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> NebulaUiPrimitives.resolveEnabled(captured27, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                item = modifier2;
                Function1 callback2 = (Function1) item2;
                composer2.updateRememberedValue(callback2);
                item2 = callback2;
            }
            item = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) item2);
            byte sizeDp4 = 11;
            matched = false;
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.hoverable(ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp4))), resolveTimestamp(state2), null, 2), mutableInteractionSource2, false, 2), flag2 ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
            item2 = mutableInteractionSource2;
            Object item3 = null;
            boolean matched3 = flag2;
            Object item4 = null;
            Object item5 = null;
            matched = (index & 112) == 32 | (index & 14) == 4;
            matched2 = false;
            cachedValue = composer2.rememberedValue();
            sizeDp3 = 0;
            Object item6;
            if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                item6 = cachedValue;
            } else {
                Object item7 = null;
                Object item8 = null;
                Object item9 = null;
                Modifier modifier3 = (Modifier) item;
                Function0 action = () -> NebulaUiPrimitives.resolveTransformCallbackPrimary(callback, flag);
                item = modifier3;
                item2 = mutableInteractionSource2;
                item3 = item9;
                matched3 = flag2;
                item4 = item8;
                item5 = item7;
                composer2.updateRememberedValue(action);
                item6 = action;
            }
            item = ComposeInteraction.clickable((Modifier) item, (MutableInteractionSource) item2, (Indication) item3, matched3, (String) item4, (Role) item5, (Function0) item6, 24);
            byte sizeDp5 = 3;
            matched = false;
            obj = ComposeLayout.paddingAll((Modifier) item, ComposeUnits.dp((float) sizeDp5));
            Alignment center = Alignment.Companion.getCenter();
            sizeDp3 = 48;
            matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            Modifier modifier5 = ComposeUiReflectBridge.SizeKt_wrapContentWidth$default(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), Alignment.Companion.getCenterHorizontally(), false, 2, null);
            byte sizeDp6 = 6;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched4 = false;
            MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched4);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            item = boxScope.align(Modifier.Companion, Alignment.Companion.getCenter());
            byte sizeDp7 = 10;
            float dpSize = ComposeUnits.dp((float) sizeDp7);
            float factor = getFactor(state3);
            item = ComposeUiReflectBridge.OffsetKt_offset_VpY3zN4$default((Modifier) item, ComposeUnits.dp(dpSize * factor + 0.0F), 0.0F, 2, null);
            sizeDp7 = 16;
            item = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp7));
            long val2;
            if (flag) {
                composer2.startReplaceGroup(-656420888);
                long color3 = ThemeColors.INSTANCE.onPrimary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            } else {
                composer2.startReplaceGroup(-656419926);
                long color4 = ThemeColors.INSTANCE.surface(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color4;
            }
            item = ComposeGraphics.background((Modifier) item, val2, RoundedCornerShapeKt.getCircleShape());
            long val3;
            if (isStateHolderSecondary(state) && flag2) {
                composer2.startReplaceGroup(-656415506);
                long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.2F);
                composer2.endReplaceGroup();
                val3 = color5;
            } else {
                composer2.startReplaceGroup(-656414553);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorTransparent();
            }
            BoxKt.Box(ComposeGraphics.background((Modifier) item, val3, RoundedCornerShapeKt.getCircleShape()), composer2, 0);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured28 = modifier;
            final boolean captured29 = flag2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContent(flag, callback, captured28, captured29, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final void renderSection(Modifier modifier, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-277312248);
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
            Modifier modifier2 = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            byte sizeDp = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier2, ComposeUnits.dp((float) sizeDp)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured30 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContent(captured30, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final long resolveTimestampDirect(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContentAlt(String str, String str2, String str3, Modifier modifier, Function3 content, int idx, int index, Composer composer, int changed) {
        renderSectionAlt(str, str2, str3, modifier, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit getAnimatablePrimary(Animatable animatable, GraphicsLayerScope graphicsLayerScope) {
        float amount = 0.96F + 0.04F * KotlinReflectBridge.unboxFloat(animatable.getValue());
        graphicsLayerScope.setScaleX(amount);
        graphicsLayerScope.setScaleY(amount);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(String str, String str2, Function0 action, Modifier modifier, boolean flag, boolean flag2, boolean flag3, float floatVal, float floatVal2, int idx, int index, Composer composer, int changed) {
        renderSectionAlt(str, str2, action, modifier, flag, flag2, flag3, floatVal, floatVal2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final void renderSection(String str, Function0 action, Modifier modifier, String str2, float floatVal, boolean flag, Function3 content, Function3 content2, Composer composer2, int idx, int defaultFlags) {
        NebulaUiPrimitivesSections.renderSection(str, action, modifier, str2, floatVal, flag, content, content2, composer2, idx, defaultFlags);
    }

    static final float getFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final RoundedCornerShape getPRIMARY_CORNER_SHAPE() {
        return PRIMARY_CORNER_SHAPE;
    }

    static final boolean isStateHolderFallback(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final void renderSectionAlt(int idx, String str, String str2, Composer composer2, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(1512304176);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changed(str) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            index |= (defaultFlags & 4) == 0 && composer2.changed(str2) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            composer2.startDefaults();
            if ((changed & 1) != 0 && !composer2.getDefaultsInvalid()) {
                composer2.skipToGroupEnd();
                if ((defaultFlags & 4) != 0) {
                    index &= -897;
                }
            } else if ((defaultFlags & 4) != 0) {
                str2 = str + "s";
                index &= -897;
            }
            composer2.endDefaults();
            String text = idx + " " + (idx == 1 ? str : str2);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576, 0, 131050);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final java.lang.String captured36 = str2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContent(idx, str, captured36, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContentSecondary(FocusRequester focusRequester, Function0 action, TextFieldValue textFieldValue, Function1 callback, boolean flag, KeyboardOptions keyboardOptions, VisualTransformation visualTransformation, RowScope rowScope, TextStyle textStyle, MutableInteractionSource mutableInteractionSource, Function3 content, Composer composer, int idx) {
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer.changed(rowScope) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer.changed(textStyle) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer.changed(mutableInteractionSource) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer.changedInstance(content) ? 2048 : 1024;
        }
        if (composer.shouldExecute((index & 9363) != 9362, index & 1)) {
            SolidColor solidColor = KotlinReflectBridge.newSynthetic(SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer, 6), null);
            Modifier modifier = resolveModifier(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), focusRequester, action);
            BasicTextFieldKt.BasicTextField(textFieldValue, callback, modifier, flag, false, textStyle, keyboardOptions, null, true, 0, 0, visualTransformation, null, mutableInteractionSource, solidColor, content, composer, 100663296 | 458752 & index << 12, 7168 & index << 3 | 458752 & index << 6, 5776);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final boolean isStateHolderExtended(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit resolveEnabledPrimary(boolean flag, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(flag ? 1.0F : 0.6F);
        return Unit.INSTANCE;
    }

    public static final void renderSectionAlt(float floatVal, float floatVal2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1901908344);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(floatVal) ? 4 : 2);
        }
        if ((defaultFlags & 2) != 0) {
            index |= 48;
        } else if ((idx & 48) == 0) {
            index |= composer2.changed(floatVal2) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                byte sizeDp = 20;
                floatVal = ComposeUnits.dp((float) sizeDp);
            }
            if ((defaultFlags & 2) != 0) {
                byte sizeDp2 = 20;
                floatVal2 = ComposeUnits.dp((float) sizeDp2);
            }
            Modifier modifier = ComposeLayout.fillMaxWidth(ComposeLayout.paddingLTRB(Modifier.Companion, floatVal, 0.0F, floatVal2, 0.0F, 10), 0.0F, 1);
            byte sizeDp3 = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier, ComposeUnits.dp((float) sizeDp3)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final float captured37 = floatVal;
            final float captured38 = floatVal2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContentExtra(captured37, captured38, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContentSecondary(String str, Modifier modifier, int idx, int index, Composer composer, int changed) {
        renderSection(str, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final void renderSection(String str, Function0 action, Modifier modifier, String str2, ButtonStyleVariant buttonStyleVariant, boolean flag, Composer composer2, int idx, int defaultFlags) {
        NebulaUiPrimitivesSections.renderSection(str, action, modifier, str2, buttonStyleVariant, flag, composer2, idx, defaultFlags);
    }

    public static final Unit resolveEnabledSecondary(boolean flag, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(flag ? 1.0F : 0.4F);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(String str, Function0 action, Modifier modifier, String str2, ButtonStyleVariant buttonStyleVariant, boolean flag, int idx, int index, Composer composer, int changed) {
        renderSection(str, action, modifier, str2, buttonStyleVariant, flag, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final RoundedCornerShape getCORNER_SHAPE() {
        return CORNER_SHAPE;
    }

    static final long resolveTimestampCached(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final float getFACTOR() {
        return FACTOR;
    }

    public static final void renderSectionExtra(Modifier modifier, Function3 content, Function3 content2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-921167333);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(content) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changedInstance(content2) ? 256 : 128;
        }
        if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 4) != 0) {
                content2 = NebulaUiPrimitives.EmptyRowContent.INSTANCE.getEmptyRowLambda();
            }
            Modifier modifier2 = ComposeLayout.fillMaxWidth(modifier, 0.0F, 1);
            byte sizeDp = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            Modifier modifier4 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 56;
            modifier4 = ComposeLayout.heightIn(modifier4, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            sizeDp2 = 24;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp2 = 12;
            Modifier modifier5 = ComposeLayout.paddingHV(modifier4, dpSize, ComposeUnits.dp((float) sizeDp2));
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp3 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp3));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            int index2 = 6 | 112 & mask >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier7 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
            byte sizeDp4 = 8;
            HorizontalOrVertical horizontalOrVertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            Horizontal horizontal2 = horizontalOrVertical2;
            int index3 = 432 | 7168 & index << 6;
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer2, 14 & index3 >> 3 | 112 & index3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier7);
            content.invoke(RowScopeInstance.INSTANCE, composer2, 6 | 112 & index3 >> 6);
            composer2.endNode();
            content2.invoke(rowScope, composer2, 14 & index2 | 112 & index >> 3);
            composer2.endNode();
            renderSection(null, composer2, 0, 1);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured44 = modifier;
            final kotlin.jvm.functions.Function3 captured45 = content2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContentAlt(captured44, content, captured45, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final void renderSectionAlt(String str, String str2, Function0 action, Modifier modifier, boolean flag, boolean flag2, boolean flag3, float floatVal, float floatVal2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-265661558);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(modifier) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(flag) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(flag2) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changed(flag3) ? 1048576 : 524288;
        }
        if ((defaultFlags & 128) != 0) {
            index |= 12582912;
        } else if ((idx & 12582912) == 0) {
            index |= composer2.changed(floatVal) ? 8388608 : 4194304;
        }
        if ((defaultFlags & 256) != 0) {
            index |= 100663296;
        } else if ((idx & 100663296) == 0) {
            index |= composer2.changed(floatVal2) ? 67108864 : 33554432;
        }
        if (composer2.shouldExecute((index & 38347923) != 38347922, index & 1)) {
            if ((defaultFlags & 8) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 16) != 0) {
                flag = true;
            }
            if ((defaultFlags & 32) != 0) {
                flag2 = false;
            }
            if ((defaultFlags & 64) != 0) {
                flag3 = false;
            }
            if ((defaultFlags & 128) != 0) {
                floatVal = FACTOR;
            }
            if ((defaultFlags & 256) != 0) {
                byte sizeDp = 15;
                floatVal2 = ComposeUnits.dp((float) sizeDp);
            }
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            matched = isStateHolderExtended(state) && flag;
            long val;
            if (flag2) {
                composer2.startReplaceGroup(-1897670864);
                long color = ThemeColors.INSTANCE.error(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-1897670089);
                long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            long val3;
            if (flag3) {
                composer2.startReplaceGroup(-1897666659);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorWithAlpha(val2, 0.14F);
            } else if (matched && flag2) {
                composer2.startReplaceGroup(-1897664739);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorWithAlpha(val2, 0.12F);
            } else if (matched) {
                composer2.startReplaceGroup(-1897662723);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                composer2.endReplaceGroup();
                val3 = color3;
            } else {
                composer2.startReplaceGroup(-1897661259);
                composer2.endReplaceGroup();
                val3 = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, null, null, null, composer2, 0, 14);
            long val4;
            if (!flag) {
                composer2.startReplaceGroup(-1897657092);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.3F);
                composer2.endReplaceGroup();
                val4 = color4;
            } else if (flag3) {
                composer2.startReplaceGroup(-1897655792);
                composer2.endReplaceGroup();
                val4 = val2;
            } else if (matched && flag2) {
                composer2.startReplaceGroup(-1897654512);
                composer2.endReplaceGroup();
                val4 = val2;
            } else if (matched) {
                composer2.startReplaceGroup(-1897653163);
                long color5 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color5;
            } else {
                composer2.startReplaceGroup(-1897651753);
                long color6 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color6;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val4, null, null, null, composer2, 0, 14);
            Modifier modifier2 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(modifier, floatVal), CORNER_SHAPE), resolveTimestampCached(state2), null, 2), mutableInteractionSource2, null, flag, null, null, action, 24), flag ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
            Alignment center = Alignment.Companion.getCenter();
            byte sizeDp2 = 48;
            boolean matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            Painter painter = ComposeImageResources.rememberIconPainter(str, composer2, 14 & index);
            long val5 = resolveTimestampInternal(state3);
            Modifier modifier4 = ComposeLayout.size(Modifier.Companion, floatVal2);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, str2, modifier4, val5, composer2, Painter.$stable | 112 & index, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured46 = modifier;
            final boolean captured47 = flag;
            final boolean captured48 = flag2;
            final boolean captured49 = flag3;
            final float captured50 = floatVal;
            final float captured51 = floatVal2;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContentExtra(str, str2, action, captured46, captured47, captured48, captured49, captured50, captured51, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final void renderSectionAlt(TextFieldValue textFieldValue, Function1 callback, Modifier modifier, String str, String str2, boolean flag, boolean flag2, TextStyle textStyle2, int idx, KeyboardOptions keyboardOptions, VisualTransformation visualTransformation, FocusRequester focusRequester, Function2 block, Function0 action, Composer composer2, int offset, int changed, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-146444030);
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
            index |= composer2.changed(str) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((offset & 24576) == 0) {
            index |= composer2.changed(str2) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((offset & 196608) == 0) {
            index |= composer2.changed(flag) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((offset & 1572864) == 0) {
            index |= composer2.changed(flag2) ? 1048576 : 524288;
        }
        if ((offset & 12582912) == 0) {
            index |= (defaultFlags & 128) == 0 && composer2.changed(textStyle2) ? 8388608 : 4194304;
        }
        if ((offset & 100663296) == 0) {
            index |= (defaultFlags & 256) == 0 && composer2.changed(idx) ? 67108864 : 33554432;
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
            index2 |= composer2.changedInstance(block) ? 256 : 128;
        }
        if ((defaultFlags & 8192) != 0) {
            index2 |= 3072;
        } else if ((changed & 3072) == 0) {
            index2 |= composer2.changedInstance(action) ? 2048 : 1024;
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
                    str = "";
                }
                if ((defaultFlags & 16) != 0) {
                    str2 = null;
                }
                if ((defaultFlags & 32) != 0) {
                    flag = true;
                }
                if ((defaultFlags & 64) != 0) {
                    flag2 = false;
                }
                if ((defaultFlags & 128) != 0) {
                    textStyle2 = NebulaTypography.INSTANCE.getBODY_STYLE();
                    index &= -29360129;
                }
                if ((defaultFlags & 256) != 0) {
                    idx = ComposeGraphics.textAlignStart();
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
                    block = null;
                }
                if ((defaultFlags & 8192) != 0) {
                    action = null;
                }
            }
            composer2.endDefaults();
            final androidx.compose.ui.focus.FocusRequester captured52 = focusRequester;
            final kotlin.jvm.functions.Function0 captured53 = action;
            final boolean captured54 = flag;
            final androidx.compose.foundation.text.KeyboardOptions captured55 = keyboardOptions;
            final androidx.compose.ui.text.input.VisualTransformation captured56 = visualTransformation;
            renderSection(modifier, textFieldValue.getText().length() == 0, str, str2, flag, flag2, textStyle2, idx, block, ComposableLambdaKt.rememberComposableLambda(-1434309549, true, ((kotlin.jvm.functions.Function6) (rowScope, textStyle, mutableInteractionSource, content, composer, number) -> NebulaUiPrimitives.renderContentSecondary(captured52, captured53, textFieldValue, callback, captured54, captured55, captured56, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.ui.text.TextStyle) textStyle, (androidx.compose.foundation.interaction.MutableInteractionSource) mutableInteractionSource, (kotlin.jvm.functions.Function3) content, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 805306368 | 14 & index >> 6 | 896 & index >> 3 | 7168 & index >> 3 | 57344 & index >> 3 | 458752 & index >> 3 | 3670016 & index >> 3 | 29360128 & index >> 3 | 234881024 & index2 << 18);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured57 = modifier;
            final java.lang.String captured58 = str;
            final java.lang.String captured59 = str2;
            final boolean captured60 = flag;
            final boolean captured61 = flag2;
            final androidx.compose.ui.text.TextStyle captured62 = textStyle2;
            final int captured63 = idx;
            final androidx.compose.foundation.text.KeyboardOptions captured64 = keyboardOptions;
            final androidx.compose.ui.text.input.VisualTransformation captured65 = visualTransformation;
            final androidx.compose.ui.focus.FocusRequester captured66 = focusRequester;
            final kotlin.jvm.functions.Function2 captured67 = block;
            final kotlin.jvm.functions.Function0 captured68 = action;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContent(textFieldValue, callback, captured57, captured58, captured59, captured60, captured61, captured62, captured63, captured64, captured65, captured66, captured67, captured68, offset, changed, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final void renderSectionExtra(Modifier modifier, Function3 content, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(63965743);
        int index = idx;
        if ((defaultFlags & 1) != 0) {
            index = idx | 6;
        } else if ((idx & 6) == 0) {
            index = idx | (composer2.changed(modifier) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(content) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            if ((defaultFlags & 1) != 0) {
                modifier = Modifier.Companion;
            }
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), PRIMARY_CORNER_SHAPE), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F), null, 2);
            byte sizeDp = 1;
            Modifier modifier3 = ComposeGraphics.border(modifier2, ComposeUnits.dp((float) sizeDp), ThemeColors.INSTANCE.divider(composer2, 6), PRIMARY_CORNER_SHAPE);
            int index2 = 7168 & index << 6;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            content.invoke(ColumnScopeInstance.INSTANCE, composer2, 6 | 112 & index2 >> 6);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured69 = modifier;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContentAlt(captured69, content, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final Animatable animatable;

        public AsyncTask(Animatable animatable2, Continuation continuation) {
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
                    AnimationSpec animationSpec = ComposeInteraction.tween(160, 0, EasingKt.getFastOutSlowInEasing(), 2);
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
            return new NebulaUiPrimitives.AsyncTask(this.animatable, continuation);
        }

        public final Object invokeSuspendBody(CoroutineScope scope, Continuation continuation) {
            return ((NebulaUiPrimitives.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeSuspendBody((CoroutineScope) obj, (Continuation) obj2);
        }
    }

    public static final class ActionEntry implements Function1 {

        public final Function0 actionCallback;

        public final Boolean resolveActive(Object obj) {
            if (this.actionCallback == null) {
                return false;
            } else {
                Function0 actionCallback2 = this.actionCallback;
                boolean flag;
                if (!ComposeUiReflectBridge.KeyEventType_equals_impl0(ComposeUiReflectBridge.KeyEvent_desktopKt_getType_ZmokQxo(obj), ComposeUiReflectBridge.KeyEventType$Companion_getKeyDown_CS__XNY(KeyEventType.Companion)) || !ComposeInteraction.keyEquals(ComposeInteraction.keyEventKey(obj), ComposeKeys.Enter) && !ComposeInteraction.keyEquals(ComposeInteraction.keyEventKey(obj), ComposeKeys.NumPadEnter)) {
                    flag = false;
                } else {
                    actionCallback2.invoke();
                    flag = true;
                }
                return flag;
            }
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveActive(ComposeUiReflectBridge.KeyEvent_unbox_impl((KeyEvent) obj));
        }

        public ActionEntry(Function0 actionCallback2) {
            this.actionCallback = actionCallback2;
        }
    }

   public final static class EmptyRowContent {
      public static final NebulaUiPrimitives.EmptyRowContent INSTANCE = new NebulaUiPrimitives.EmptyRowContent();
      public static Function3 emptyRowLambda = ComposableLambdaKt.composableLambdaInstance(1954248052, false, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> NebulaUiPrimitives.EmptyRowContent.renderEmptyRow((androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function3 getEmptyRowLambda() {
         return emptyRowLambda;
      }

      @Composable
      public static final Unit renderEmptyRow(RowScope rowScope, Composer composer, int idx) {
         if (!composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
