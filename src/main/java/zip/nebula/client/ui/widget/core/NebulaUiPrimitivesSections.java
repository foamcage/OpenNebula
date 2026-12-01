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

/** Extracted helper routines for {@link NebulaUiPrimitives}. */
final class NebulaUiPrimitivesSections {
    private NebulaUiPrimitivesSections() {}

    static void renderSection(String str, Function0 action, Modifier modifier, String str2, float floatVal, boolean flag, Function3 content, Function3 content2, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-66921105);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(str2) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(floatVal) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(flag) ? 131072 : 65536;
        }
        if ((defaultFlags & 64) != 0) {
            index |= 1572864;
        } else if ((idx & 1572864) == 0) {
            index |= composer2.changedInstance(content) ? 1048576 : 524288;
        }
        if ((idx & 12582912) == 0) {
            index |= composer2.changedInstance(content2) ? 8388608 : 4194304;
        }
        if (composer2.shouldExecute((index & 4793491) != 4793490, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                str2 = null;
            }
            if ((defaultFlags & 16) != 0) {
                short mask = 440;
                floatVal = ComposeUnits.dp((float) mask);
            }
            if ((defaultFlags & 32) != 0) {
                flag = true;
            }
            if ((defaultFlags & 64) != 0) {
                content = null;
            }
            boolean matched = false;
            boolean matched2 = false;
            Object obj = composer2.rememberedValue();
            byte sizeDp = 0;
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                Animatable animatable = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(animatable);
                item = animatable;
            } else {
                item = obj;
            }
            Animatable animatable2 = (Animatable) item;
            item = Unit.INSTANCE;
            matched = composer2.changedInstance(animatable2);
            matched2 = false;
            obj = composer2.rememberedValue();
            sizeDp = 0;
            Object item2;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                Unit unit = (Unit) item;
                Function2 asyncTask = new NebulaUiPrimitives.AsyncTask(animatable2, null);
                item = unit;
                composer2.updateRememberedValue(asyncTask);
                item2 = asyncTask;
            }
            EffectsKt.LaunchedEffect(item, (Function2) item2, composer2, 6);
            item = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            matched = composer2.changedInstance(animatable2);
            matched2 = false;
            obj = composer2.rememberedValue();
            sizeDp = 0;
            if (!matched && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                Modifier modifier2 = (Modifier) item;
                Function1 callback = graphicsLayerScope -> NebulaUiPrimitives.getAnimatable(animatable2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                item = modifier2;
                composer2.updateRememberedValue(callback);
                item2 = callback;
            }
            item = ComposeGraphics.backgroundDefault(GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) item2), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.4F), null, 2);
            matched = false;
            matched2 = false;
            obj = composer2.rememberedValue();
            sizeDp = 0;
            if (obj == Composer.Companion.getEmpty()) {
                Modifier modifier3 = (Modifier) item;
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                item = modifier3;
                composer2.updateRememberedValue(mutableInteractionSource);
                item2 = mutableInteractionSource;
            } else {
                item2 = obj;
            }
            Modifier modifier4 = ComposeInteraction.clickable((Modifier) item, (MutableInteractionSource) item2, null, false, null, null, action, 28);
            Alignment center = Alignment.Companion.getCenter();
            sizeDp = 48;
            matched2 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier4);
            item = ComposeLayout.width(modifier, floatVal);
            byte sizeDp2 = ((composer2.changedInstance(animatable2)) ? (byte) 1 : (byte) 0);
            byte sizeDp3 = 0;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp4 = 0;
            if (((sizeDp2) == 0) && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier6 = (Modifier) item;
                item2 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> NebulaUiPrimitives.getAnimatablePrimary(animatable2, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                item = modifier6;
                Function1 callback2 = (Function1) item2;
                composer2.updateRememberedValue(callback2);
                item2 = callback2;
            }
            item = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) item2);
            item2 = NebulaUiPrimitives.PRIMARY_CORNER_SHAPE;
            sizeDp2 = 23;
            sizeDp3 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp2);
            sizeDp3 = 6;
            float dpSize2 = ComposeUnits.dp((float) sizeDp3);
            long color = ThemeColors.INSTANCE.scrim(composer2, 6);
            byte sizeDp5 = 0;
            byte sizeDp6 = 0;
            float dpSize3 = ComposeUnits.dp((float) sizeDp5);
            sizeDp6 = 0;
            float dpSize4 = ComposeUnits.dp((float) sizeDp6);
            long val = (long) Float.floatToRawIntBits(dpSize3);
            long val2 = (long) Float.floatToRawIntBits(dpSize4);
            long val3 = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(val << 32 | val2 & 4294967295L);
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ShadowKt.dropShadow((Modifier) item, (Shape) item2, KotlinReflectBridge.newSynthetic(Shadow.class, "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V", dpSize, color, dpSize2, val3, 0.35F, 0, 32, null)), NebulaUiPrimitives.PRIMARY_CORNER_SHAPE), ThemeColors.INSTANCE.background(composer2, 6), null, 2);
            byte sizeDp7 = 1;
            item = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp7), ThemeColors.INSTANCE.divider(composer2, 6), NebulaUiPrimitives.PRIMARY_CORNER_SHAPE);
            cachedValue = composer2.rememberedValue();
            sizeDp4 = 0;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Modifier modifier7 = (Modifier) item;
                item2 = InteractionSourceKt.MutableInteractionSource();
                item = modifier7;
                MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item2;
                composer2.updateRememberedValue(mutableInteractionSource2);
                item2 = mutableInteractionSource2;
            } else {
                item2 = cachedValue;
            }
            item2 = (MutableInteractionSource) item2;
            Object item3 = null;
            boolean matched3 = false;
            Object item4 = null;
            Object item5 = null;
            cachedValue = composer2.rememberedValue();
            sizeDp4 = 0;
            Object item6;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item7 = null;
                Object item8 = null;
                boolean matched4 = false;
                Object item9 = null;
                MutableInteractionSource mutableInteractionSource3 = (MutableInteractionSource) item2;
                Modifier modifier8 = (Modifier) item;
                Function0 action2 = NebulaUiPrimitives::resolveTarget;
                item = modifier8;
                item2 = mutableInteractionSource3;
                item3 = item9;
                matched3 = matched4;
                item4 = item8;
                item5 = item7;
                composer2.updateRememberedValue(action2);
                item6 = action2;
            } else {
                item6 = cachedValue;
            }
            Modifier modifier9 = ComposeInteraction.clickable((Modifier) item, (MutableInteractionSource) item2, (Indication) item3, matched3, (String) item4, (Role) item5, (Function0) item6, 28);
            sizeDp4 = 0;
            androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
            androidx.compose.ui.Alignment.Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier9);
            Modifier modifier11 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp8 = 20;
            byte sizeDp9 = 0;
            float dpSize5 = ComposeUnits.dp((float) sizeDp8);
            sizeDp9 = 12;
            int index2 = 0;
            float dpSize6 = ComposeUnits.dp((float) sizeDp9);
            index2 = (byte) 16;
            byte sizeDp10 = 0;
            float dpSize7 = ComposeUnits.dp((float) index2);
            sizeDp10 = 12;
            float dpSize8 = ComposeUnits.dp((float) sizeDp10);
            modifier11 = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(modifier11, dpSize5, dpSize7, dpSize6, dpSize8);
            Vertical top2 = Alignment.Companion.getTop();
            index2 = (short) 384;
            int index3 = 0;
            Horizontal start2 = Arrangement.INSTANCE.getStart();
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(start2, top2, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            int index4 = 112 & index2 << 3;
            int index5 = 0;
            int index6 = 896 & index4 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier11);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier modifier13 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte sizeDp11 = 3;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp11));
            byte sizeDp12 = 48;
            androidx.compose.ui.Alignment.Horizontal start3 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical, start3, composer2, 14 & sizeDp12 >> 3 | 112 & sizeDp12 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier13);
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(16);
            long sp2 = TextUnitKt.getSp(21);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color2, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 0, 0, null, body_medium_style, composer2, 24576 | 14 & index, 48, 129002);
            if (str2 != null) {
                composer2.startReplaceGroup(-1527682472);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color3 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                long sp3 = TextUnitKt.getSp(12);
                long sp4 = TextUnitKt.getSp(16);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color3, null, sp3, null, null, null, 0L, null, null, sp4, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index >> 9, 48, 129002);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1527379075);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            if (flag) {
                composer2.startReplaceGroup(1495724188);
                byte sizeDp13 = 28;
                float dpSize9 = ComposeUnits.dp((float) sizeDp13);
                byte sizeDp14 = 13;
                NebulaUiPrimitives.renderSectionAlt("x", "Close", action, null, false, false, false, dpSize9, ComposeUnits.dp((float) sizeDp14), composer2, 113246262 | 896 & index << 3, 120);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1495869299);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp15 = 20;
            item = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp15), 0.0F, 2);
            float amount;
            if (content == null) {
                byte sizeDp16 = 20;
                amount = ComposeUnits.dp((float) sizeDp16);
            } else {
                byte sizeDp17 = 0;
                amount = ComposeUnits.dp((float) sizeDp17);
            }
            modifier11 = ComposeLayout.paddingLTRB((Modifier) item, 0.0F, 0.0F, 0.0F, amount, 7);
            byte sizeDp18 = 12;
            androidx.compose.foundation.layout.Arrangement.Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp18));
            index2 = 48 | 7168 & index >> 12;
            index3 = 0;
            androidx.compose.ui.Alignment.Horizontal start4 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy5 = ColumnKt.columnMeasurePolicy(vertical2, start4, composer2, 14 & index2 >> 3 | 112 & index2 >> 3);
            index4 = 112 & index2 << 3;
            index5 = 0;
            index6 = 896 & index4 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, modifier11);
            content2.invoke(ColumnScopeInstance.INSTANCE, composer2, 6 | 112 & index2 >> 6);
            composer2.endNode();
            if (content != null) {
                composer2.startReplaceGroup(-275378489);
                item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                byte sizeDp19 = 20;
                modifier11 = ComposeLayout.paddingAll((Modifier) item, ComposeUnits.dp((float) sizeDp19));
                byte sizeDp20 = 8;
                Horizontal horizontal = ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw_2(Arrangement.INSTANCE, ComposeUnits.dp((float) sizeDp20), Alignment.Companion.getEnd());
                Vertical centerVertically = Alignment.Companion.getCenterVertically();
                index3 = 438 | 7168 & index >> 9;
                MeasurePolicy measurePolicy6 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & index3 >> 3 | 112 & index3 >> 3);
                index5 = 112 & index3 << 3;
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy6, modifier11);
                content.invoke(RowScopeInstance.INSTANCE, composer2, 6 | 112 & index3 >> 6);
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-275024841);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured31 = modifier;
            final java.lang.String captured32 = str2;
            final float captured33 = floatVal;
            final boolean captured34 = flag;
            final kotlin.jvm.functions.Function3 captured35 = content;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContent(str, action, captured31, captured32, captured33, captured34, captured35, content2, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(String str, Function0 action, Modifier modifier, String str2, ButtonStyleVariant buttonStyleVariant, boolean flag, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-492149047);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(modifier) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(str2) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(buttonStyleVariant == null ? -1 : buttonStyleVariant.ordinal()) ? 16384 : 8192;
        }
        if ((defaultFlags & 32) != 0) {
            index |= 196608;
        } else if ((idx & 196608) == 0) {
            index |= composer2.changed(flag) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                str2 = null;
            }
            if ((defaultFlags & 16) != 0) {
                buttonStyleVariant = ButtonStyleVariant.Secondary;
            }
            if ((defaultFlags & 32) != 0) {
                flag = true;
            }
            boolean matched = false;
            Object remembered = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) remembered;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            matched = NebulaUiPrimitives.isStateHolderPrimary(state) && flag;
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            long color2 = ThemeColors.INSTANCE.error(composer2, 6);
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(switch(buttonStyleVariant) {
                case Primary ->
                    {
                        composer2.startReplaceGroup(-508812844);
                        composer2.endReplaceGroup();
                        yield ComposeGraphics.colorWithAlpha(color, matched ? 0.22F : 0.14F);
                    }
                case Secondary ->
                    {
                        composer2.startReplaceGroup(-508809421);
                        long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), matched ? 0.1F : 0.05F);
                        composer2.endReplaceGroup();
                        yield color3;
                    }
                case Ghost ->
                    {
                        composer2.startReplaceGroup(-508806764);
                        long val;
                        if (matched) {
                            composer2.startReplaceGroup(-508805764);
                            long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                            composer2.endReplaceGroup();
                            val = color4;
                        } else {
                            composer2.startReplaceGroup(-508804780);
                            composer2.endReplaceGroup();
                            val = ComposeGraphics.colorTransparent();
                        }
                        long val2 = val;
                        composer2.endReplaceGroup();
                        yield val2;
                    }
                case Danger ->
                    {
                        composer2.startReplaceGroup(-508802862);
                        composer2.endReplaceGroup();
                        yield ComposeGraphics.colorWithAlpha(color2, matched ? 0.2F : 0.1F);
                    }
                default ->
                    {
                        composer2.startReplaceGroup(-508814477);
                        composer2.endReplaceGroup();
                        throw new NoWhenBranchMatchedException();
                    }
            }, null, null, null, composer2, 0, 14);
            long val3;
            if (buttonStyleVariant == ButtonStyleVariant.Secondary) {
                if (matched) {
                    composer2.startReplaceGroup(-508796869);
                    composer2.endReplaceGroup();
                    val3 = ComposeGraphics.colorWithAlpha(color, 0.4F);
                } else {
                    composer2.startReplaceGroup(-508795728);
                    long color5 = ThemeColors.INSTANCE.divider(composer2, 6);
                    composer2.endReplaceGroup();
                    val3 = color5;
                }
            } else {
                val3 = ComposeGraphics.colorTransparent();
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, null, null, null, composer2, 0, 14);
            long val4;
            if (!flag) {
                composer2.startReplaceGroup(-508790213);
                long color6 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val4 = color6;
            } else if (buttonStyleVariant == ButtonStyleVariant.Primary) {
                composer2.startReplaceGroup(-508788017);
                composer2.endReplaceGroup();
                val4 = color;
            } else if (buttonStyleVariant == ButtonStyleVariant.Danger) {
                composer2.startReplaceGroup(-508786225);
                composer2.endReplaceGroup();
                val4 = color2;
            } else if (matched) {
                composer2.startReplaceGroup(-508784876);
                long color7 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color7;
            } else {
                composer2.startReplaceGroup(-508783466);
                long color8 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val4 = color8;
            }
            androidx.compose.runtime.State state4 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val4, null, null, null, composer2, 0, 14);
            remembered = ComposeLayout.height(modifier, NebulaUiPrimitives.FACTOR);
            boolean matched2 = (index & 458752) == 131072;
            byte sizeDp = 0;
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                Modifier modifier2 = (Modifier) remembered;
                final boolean captured39 = flag;
                item = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> NebulaUiPrimitives.resolveEnabledPrimary(captured39, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                remembered = modifier2;
                Function1 callback = (Function1) item;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            remembered = ComposeGraphics.backgroundDefault(ClipKt.clip(GraphicsLayerModifierKt.graphicsLayer((Modifier) remembered, (Function1) item), NebulaUiPrimitives.CORNER_SHAPE), NebulaUiPrimitives.resolveTimestampAlternate(state2), null, 2);
            byte sizeDp2 = 1;
            matched2 = false;
            remembered = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border((Modifier) remembered, ComposeUnits.dp((float) sizeDp2), NebulaUiPrimitives.resolveTimestampExtended(state3), NebulaUiPrimitives.CORNER_SHAPE), mutableInteractionSource2, null, flag, null, null, action, 24), flag ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
            sizeDp2 = 12;
            matched2 = false;
            Modifier modifier3 = ComposeLayout.paddingHVDefault((Modifier) remembered, ComposeUnits.dp((float) sizeDp2), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp = 7;
            Horizontal horizontal = ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw_2(Arrangement.INSTANCE, ComposeUnits.dp((float) sizeDp), Alignment.Companion.getCenterHorizontally());
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            if (str2 != null) {
                composer2.startReplaceGroup(-1769862729);
                Painter painter = ComposeImageResources.rememberIconPainter(str2, composer2, 14 & index >> 9);
                long val5 = NebulaUiPrimitives.resolveTimestampFallback(state4);
                remembered = Modifier.Companion;
                byte sizeDp3 = 13;
                Modifier modifier5 = ComposeLayout.size((Modifier) remembered, ComposeUnits.dp((float) sizeDp3));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier5, val5, composer2, 432 | Painter.$stable, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1769662531);
                composer2.endReplaceGroup();
            }
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val6 = NebulaUiPrimitives.resolveTimestampFallback(state4);
            long sp = TextUnitKt.getSp(13);
            long sp2 = TextUnitKt.getSp(16);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, val6, null, sp, null, null, null, 0L, null, null, sp2, 0, false, 1, 0, null, body_medium_style, composer2, 24576 | 14 & index, 27696, 104426);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured40 = modifier;
            final java.lang.String captured41 = str2;
            final ButtonStyleVariant captured42 = buttonStyleVariant;
            final boolean captured43 = flag;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContent(str, action, captured40, captured41, captured42, captured43, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderSection(boolean flag, Function1 callback, Modifier modifier, boolean flag2, boolean flag3, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(2001668635);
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
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(flag3) ? 16384 : 8192;
        }
        if (composer2.shouldExecute((index & 9363) != 9362, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                modifier = Modifier.Companion;
            }
            if ((defaultFlags & 8) != 0) {
                flag2 = true;
            }
            if ((defaultFlags & 16) != 0) {
                flag3 = false;
            }
            boolean matched = false;
            Object obj = composer2.rememberedValue();
            Object item;
            if (obj == Composer.Companion.getEmpty()) {
                MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(mutableInteractionSource);
                item = mutableInteractionSource;
            } else {
                item = (Modifier) obj;
            }
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            matched = flag || flag3;
            byte sizeDp = 5;
            RoundedCornerShape roundedCornerShape = ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp));
            long val;
            if (matched) {
                composer2.startReplaceGroup(-541774392);
                long color = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-541773138);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color2;
            }
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, ComposeInteraction.tween(150, 0, null, 6), null, null, composer2, 48, 12);
            long val2;
            if (matched) {
                composer2.startReplaceGroup(-541767736);
                long color3 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val2 = color3;
            } else if (NebulaUiPrimitives.isStateHolderAlternate(state) && flag2) {
                composer2.startReplaceGroup(-541765299);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.5F);
                composer2.endReplaceGroup();
                val2 = color4;
            } else {
                composer2.startReplaceGroup(-541763218);
                long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.35F);
                composer2.endReplaceGroup();
                val2 = color5;
            }
            androidx.compose.runtime.State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val2, ComposeInteraction.tween(150, 0, null, 6), null, null, composer2, 48, 12);
            byte sizeDp2 = 18;
            boolean matched2 = false;
            item = ComposeLayout.size(modifier, ComposeUnits.dp((float) sizeDp2));
            matched2 = (index & 7168) == 2048;
            boolean matched3 = false;
            Object cachedValue = composer2.rememberedValue();
            byte sizeDp3 = 0;
            Object item2;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Modifier modifier2 = (Modifier) item;
                final boolean captured1 = flag2;
                item2 = ((kotlin.jvm.functions.Function1) graphicsLayerScope -> NebulaUiPrimitives.resolveEnabledSecondary(captured1, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope));
                item = modifier2;
                Function1 callback2 = (Function1) item2;
                composer2.updateRememberedValue(callback2);
                item2 = callback2;
            }
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) item2), roundedCornerShape), NebulaUiPrimitives.resolveTimestampSecondary((androidx.compose.runtime.State) obj), null, 2);
            sizeDp2 = 1;
            matched2 = false;
            item = ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp2), NebulaUiPrimitives.resolveTimestampDirect(state2), roundedCornerShape);
            if (callback != null) {
                composer2.startReplaceGroup(385595378);
                item2 = Modifier.Companion;
                MutableInteractionSource mutableInteractionSource3 = mutableInteractionSource2;
                Object item3 = null;
                boolean matched4 = flag2;
                Object item4 = null;
                Object item5 = null;
                matched3 = (index & 112) == 32 | (index & 14) == 4;
                Object cachedValue2 = composer2.rememberedValue();
                Object item6;
                if (!matched3 && cachedValue2 != Composer.Companion.getEmpty()) {
                    item6 = cachedValue2;
                } else {
                    Object item7 = null;
                    Object item8 = null;
                    Object item9 = null;
                    Modifier modifier3 = (Modifier) item2;
                    Modifier modifier4 = ((androidx.compose.ui.Modifier)(item));
                    Function0 action = () -> NebulaUiPrimitives.resolveTransformCallback(callback, flag);
                    item = modifier4;
                    item2 = modifier3;
                    mutableInteractionSource3 = mutableInteractionSource2;
                    item3 = item9;
                    matched4 = flag2;
                    item4 = item8;
                    item5 = item7;
                    composer2.updateRememberedValue(action);
                    item6 = action;
                }
                Modifier modifier5 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable((Modifier) item2, mutableInteractionSource3, (Indication) item3, matched4, (String) item4, (Role) item5, (Function0) item6, 24), flag2 ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(), false, 2);
                composer2.endReplaceGroup();
                item2 = modifier5;
            } else {
                composer2.startReplaceGroup(386022775);
                composer2.endReplaceGroup();
                item2 = Modifier.Companion;
            }
            Modifier modifier6 = ((Modifier) item).then((Modifier) item2);
            Alignment center = Alignment.Companion.getCenter();
            sizeDp3 = 48;
            matched3 = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(center, matched3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier6);
            if (matched) {
                composer2.startReplaceGroup(-597532232);
                Painter painter = ComposeImageResources.rememberIconPainter(flag3 ? "minus" : "check", composer2, 0);
                long color6 = ThemeColors.INSTANCE.onPrimary(composer2, 6);
                item = Modifier.Companion;
                byte sizeDp4 = 13;
                Modifier modifier8 = ComposeLayout.size(((androidx.compose.ui.Modifier)(item)), ComposeUnits.dp((float) sizeDp4));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier8, color6, composer2, 432 | Painter.$stable, 0);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-597286867);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final androidx.compose.ui.Modifier captured2 = modifier;
            final boolean captured3 = flag2;
            final boolean captured4 = flag3;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NebulaUiPrimitives.renderContent(flag, callback, captured2, captured3, captured4, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
