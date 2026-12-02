package zip.nebula.client.ui.widget.core;

import androidx.compose.animation.core.Animatable;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.ShadowKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.Shape;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.graphics.shadow.Shadow;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.primitive.NebulaButtonPrimitives;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

/** Extracted helper routines for {@link NebulaUiPrimitives}. */
final class NebulaUiPrimitivesSections {

    private NebulaUiPrimitivesSections() {
    }

    static void renderSection(
        String str,
        Function0 action,
        Modifier modifier,
        String str2,
        float floatVal,
        boolean flag,
        Function3 content,
        Function3 content2,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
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
                floatVal = ComposeUnits.dp(440.0F);
            }
            if ((defaultFlags & 32) != 0) {
                flag = true;
            }
            if ((defaultFlags & 64) != 0) {
                content = null;
            }
            Object obj = composer2.rememberedValue();
            if (obj == Composer.Companion.getEmpty()) {
                obj = ComposeInteraction.animatable(0.0F, 0.0F, 2);
                composer2.updateRememberedValue(obj);
            }
            Animatable animatable2 = (Animatable) obj;
            boolean animChanged = composer2.changedInstance(animatable2);
            Object cachedTask = composer2.rememberedValue();
            Function2 asyncTask;
            if (!animChanged && cachedTask != Composer.Companion.getEmpty()) {
                asyncTask = (Function2) cachedTask;
            } else {
                asyncTask = new NebulaUiPrimitives.AsyncTask(animatable2, null);
                composer2.updateRememberedValue(asyncTask);
            }
            EffectsKt.LaunchedEffect(Unit.INSTANCE, asyncTask, composer2, 6);
            Modifier scrimFill = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            boolean scrimChanged = composer2.changedInstance(animatable2);
            Object cachedScrimLayer = composer2.rememberedValue();
            Function1 scrimCallback;
            if (!scrimChanged && cachedScrimLayer != Composer.Companion.getEmpty()) {
                scrimCallback = (Function1) cachedScrimLayer;
            } else {
                scrimCallback = graphicsLayerScope ->
                    NebulaUiPrimitives.getAnimatable(animatable2, (GraphicsLayerScope) graphicsLayerScope);
                composer2.updateRememberedValue(scrimCallback);
            }
            Modifier scrimBg = ComposeGraphics.backgroundDefault(
                GraphicsLayerModifierKt.graphicsLayer(scrimFill, scrimCallback),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.4F),
                null,
                2
            );
            Object cachedScrimSource = composer2.rememberedValue();
            if (cachedScrimSource == Composer.Companion.getEmpty()) {
                cachedScrimSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(cachedScrimSource);
            }
            Modifier scrimClickable = ComposeInteraction.clickable(
                scrimBg, (MutableInteractionSource) cachedScrimSource, null, false, null, null, action, 28
            );
            MeasurePolicy centerPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getCenter(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, centerPolicy, scrimClickable);
            Modifier dialogWidth = ComposeLayout.width(modifier, floatVal);
            boolean dialogAnimChanged = composer2.changedInstance(animatable2);
            Object cachedScaleLayer = composer2.rememberedValue();
            Function1 scaleCallback;
            if (!dialogAnimChanged && cachedScaleLayer != Composer.Companion.getEmpty()) {
                scaleCallback = (Function1) cachedScaleLayer;
            } else {
                scaleCallback = graphicsLayerScope ->
                    NebulaUiPrimitives.getAnimatablePrimary(animatable2, (GraphicsLayerScope) graphicsLayerScope);
                composer2.updateRememberedValue(scaleCallback);
            }
            Modifier scaledMod = GraphicsLayerModifierKt.graphicsLayer(dialogWidth, scaleCallback);
            Shape cornerShape = NebulaUiPrimitives.PRIMARY_CORNER_SHAPE;
            float shadowRadius = ComposeUnits.dp(23.0F);
            float shadowSpread = ComposeUnits.dp(6.0F);
            long scrimColor = ThemeColors.INSTANCE.scrim(composer2, 6);
            long zeroX = (long) Float.floatToRawIntBits(ComposeUnits.dp(0.0F));
            long zeroY = (long) Float.floatToRawIntBits(ComposeUnits.dp(0.0F));
            long shadowOffset = ComposeTextUnitReflectBridge.DpOffset_constructor_impl(zeroX << 32 | zeroY & 0xFFFFFFFFL);
            Shadow dropShadowSpec = KotlinReflectBridge.newSynthetic(
                Shadow.class,
                "(FLandroidx/compose/ui/graphics/Brush;FJFIILkotlin/jvm/internal/DefaultConstructorMarker;)V",
                shadowRadius, scrimColor, shadowSpread, shadowOffset, 0.35F, 0, 32, null
            );
            Modifier dialogCardMod = ComposeGraphics.border(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ShadowKt.dropShadow(scaledMod, cornerShape, dropShadowSpec), NebulaUiPrimitives.PRIMARY_CORNER_SHAPE),
                    ThemeColors.INSTANCE.background(composer2, 6),
                    null,
                    2
                ),
                ComposeUnits.dp(1.0F),
                ThemeColors.INSTANCE.divider(composer2, 6),
                NebulaUiPrimitives.PRIMARY_CORNER_SHAPE
            );
            Object cachedCardSource = composer2.rememberedValue();
            if (cachedCardSource == Composer.Companion.getEmpty()) {
                cachedCardSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(cachedCardSource);
            }
            MutableInteractionSource cardSource = (MutableInteractionSource) cachedCardSource;
            Object cachedNoop = composer2.rememberedValue();
            Function0 noopAction;
            if (cachedNoop == Composer.Companion.getEmpty()) {
                noopAction = NebulaUiPrimitives::resolveTarget;
                composer2.updateRememberedValue(noopAction);
            } else {
                noopAction = (Function0) cachedNoop;
            }
            Modifier clickableCard = ComposeInteraction.clickable(
                dialogCardMod, cardSource, (Indication) null, false, (String) null, (Role) null, noopAction, 28
            );
            MeasurePolicy cardColPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, cardColPolicy, clickableCard);
            Modifier headerPad = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                ComposeUnits.dp(20.0F),
                ComposeUnits.dp(16.0F),
                ComposeUnits.dp(12.0F),
                ComposeUnits.dp(12.0F)
            );
            short headerRowMask = 384;
            MeasurePolicy headerRowPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getStart(),
                Alignment.Companion.getTop(),
                composer2,
                14 & headerRowMask >> 3 | 112 & headerRowMask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, headerRowPolicy, headerPad);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier titleColMod = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            byte titleMask = 48;
            MeasurePolicy titleColPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(3.0F)),
                Alignment.Companion.getStart(),
                composer2,
                14 & titleMask >> 3 | 112 & titleMask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, titleColPolicy, titleColMod);
            TextStyle titleStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long titleColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str, null, titleColor, null, TextUnitKt.getSp(16), null, null, null, 0L, null, null,
                TextUnitKt.getSp(21), 0, false, 0, 0, null, titleStyle, composer2, 24576 | 14 & index, 48, 129002
            );
            if (str2 != null) {
                composer2.startReplaceGroup(-1527682472);
                TextStyle subtitleStyle = NebulaTypography.INSTANCE.getBODY_STYLE();
                long subtitleColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str2, null, subtitleColor, null, TextUnitKt.getSp(12), null, null, null, 0L, null, null,
                    TextUnitKt.getSp(16), 0, false, 0, 0, null, subtitleStyle, composer2,
                    24576 | 14 & index >> 9, 48, 129002
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1527379075);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            if (flag) {
                composer2.startReplaceGroup(1495724188);
                NebulaUiPrimitives.renderSectionAlt(
                    "x", "Close", action, null, false, false, false,
                    ComposeUnits.dp(28.0F), ComposeUnits.dp(13.0F),
                    composer2, 113246262 | 896 & index << 3, 120
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1495869299);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            float bottomPad = content == null ? ComposeUnits.dp(20.0F) : ComposeUnits.dp(0.0F);
            Modifier bodyMod = ComposeLayout.paddingLTRB(
                ComposeLayout.paddingHVDefault(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(20.0F),
                    0.0F,
                    2
                ),
                0.0F, 0.0F, 0.0F, bottomPad, 7
            );
            int bodyFlags = 48 | 7168 & index >> 12;
            MeasurePolicy bodyColPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)),
                Alignment.Companion.getStart(),
                composer2,
                14 & bodyFlags >> 3 | 112 & bodyFlags >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, bodyColPolicy, bodyMod);
            content2.invoke(ColumnScopeInstance.INSTANCE, composer2, 6 | 112 & bodyFlags >> 6);
            composer2.endNode();
            if (content != null) {
                composer2.startReplaceGroup(-275378489);
                Modifier footerMod = ComposeLayout.paddingAll(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                    ComposeUnits.dp(20.0F)
                );
                Horizontal footerHorizontal = ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw_2(
                    Arrangement.INSTANCE, ComposeUnits.dp(8.0F), Alignment.Companion.getEnd()
                );
                int footerFlags = 438 | 7168 & index >> 9;
                MeasurePolicy footerRowPolicy = RowKt.rowMeasurePolicy(
                    footerHorizontal,
                    Alignment.Companion.getCenterVertically(),
                    composer2,
                    14 & footerFlags >> 3 | 112 & footerFlags >> 3
                );
                ComposeLayoutHelpers.beginLayoutNode(composer2, footerRowPolicy, footerMod);
                content.invoke(RowScopeInstance.INSTANCE, composer2, 6 | 112 & footerFlags >> 6);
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
            final Modifier captured31 = modifier;
            final String captured32 = str2;
            final float captured33 = floatVal;
            final boolean captured34 = flag;
            final Function3 captured35 = content;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> NebulaUiPrimitives.renderContent(
                str, action, captured31, captured32, captured33, captured34, captured35, content2,
                idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSection(
        String str,
        Function0 action,
        Modifier modifier,
        String str2,
        ButtonStyleVariant buttonStyleVariant,
        boolean flag,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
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
            int variantOrdinal = buttonStyleVariant == null ? -1 : buttonStyleVariant.ordinal();
            index |= composer2.changed(variantOrdinal) ? 16384 : 8192;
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
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) ComposeStateUtils.remember(
                composer2, InteractionSourceKt::MutableInteractionSource
            );
            State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            boolean matched = NebulaUiPrimitives.isStateHolderPrimary(state) && flag;
            long color = ThemeColors.INSTANCE.primary(composer2, 6);
            long color2 = ThemeColors.INSTANCE.error(composer2, 6);
            long bgTargetColor = switch (buttonStyleVariant) {
                case Primary -> {
                    composer2.startReplaceGroup(-508812844);
                    composer2.endReplaceGroup();
                    yield ComposeGraphics.colorWithAlpha(color, matched ? 0.22F : 0.14F);
                }
                case Secondary -> {
                    composer2.startReplaceGroup(-508809421);
                    long color3 = ComposeGraphics.colorWithAlpha(
                        ThemeColors.INSTANCE.overlay(composer2, 6), matched ? 0.1F : 0.05F
                    );
                    composer2.endReplaceGroup();
                    yield color3;
                }
                case Ghost -> {
                    composer2.startReplaceGroup(-508806764);
                    long ghostColor;
                    if (matched) {
                        composer2.startReplaceGroup(-508805764);
                        ghostColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.08F);
                        composer2.endReplaceGroup();
                    } else {
                        composer2.startReplaceGroup(-508804780);
                        composer2.endReplaceGroup();
                        ghostColor = ComposeGraphics.colorTransparent();
                    }
                    composer2.endReplaceGroup();
                    yield ghostColor;
                }
                case Danger -> {
                    composer2.startReplaceGroup(-508802862);
                    composer2.endReplaceGroup();
                    yield ComposeGraphics.colorWithAlpha(color2, matched ? 0.2F : 0.1F);
                }
                default -> {
                    composer2.startReplaceGroup(-508814477);
                    composer2.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
            };
            State state2 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                bgTargetColor, null, null, null, composer2, 0, 14
            );
            long val3;
            if (buttonStyleVariant == ButtonStyleVariant.Secondary) {
                if (matched) {
                    composer2.startReplaceGroup(-508796869);
                    composer2.endReplaceGroup();
                    val3 = ComposeGraphics.colorWithAlpha(color, 0.4F);
                } else {
                    composer2.startReplaceGroup(-508795728);
                    val3 = ThemeColors.INSTANCE.divider(composer2, 6);
                    composer2.endReplaceGroup();
                }
            } else {
                val3 = ComposeGraphics.colorTransparent();
            }
            State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                val3, null, null, null, composer2, 0, 14
            );
            long val4;
            if (!flag) {
                composer2.startReplaceGroup(-508790213);
                val4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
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
                val4 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-508783466);
                val4 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            State state4 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                val4, null, null, null, composer2, 0, 14
            );
            Modifier heightMod = ComposeLayout.height(modifier, NebulaUiPrimitives.FACTOR);
            boolean matched2 = (index & 458752) == 131072;
            Object cachedValue = composer2.rememberedValue();
            Function1 alphaLayer;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                alphaLayer = (Function1) cachedValue;
            } else {
                final boolean captured39 = flag;
                alphaLayer = graphicsLayerScope ->
                    NebulaUiPrimitives.resolveEnabledPrimary(captured39, (GraphicsLayerScope) graphicsLayerScope);
                composer2.updateRememberedValue(alphaLayer);
            }
            Modifier btnBgMod = ComposeGraphics.backgroundDefault(
                ClipKt.clip(GraphicsLayerModifierKt.graphicsLayer(heightMod, alphaLayer), NebulaUiPrimitives.CORNER_SHAPE),
                NebulaUiPrimitives.resolveTimestampAlternate(state2),
                null,
                2
            );
            Modifier btnClickable = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(
                    ComposeGraphics.border(
                        btnBgMod,
                        ComposeUnits.dp(1.0F),
                        NebulaUiPrimitives.resolveTimestampExtended(state3),
                        NebulaUiPrimitives.CORNER_SHAPE
                    ),
                    mutableInteractionSource2,
                    null,
                    flag,
                    null,
                    null,
                    action,
                    24
                ),
                flag ? PointerIcon.Companion.getHand() : PointerIcon.Companion.getDefault(),
                false,
                2
            );
            Modifier modifier3 = ComposeLayout.paddingHVDefault(btnClickable, ComposeUnits.dp(12.0F), 0.0F, 2);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            Horizontal horizontal = ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw_2(
                Arrangement.INSTANCE, ComposeUnits.dp(7.0F), Alignment.Companion.getCenterHorizontally()
            );
            short mask = 432;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(
                horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            if (str2 != null) {
                composer2.startReplaceGroup(-1769862729);
                Painter painter = ComposeImageResources.rememberIconPainter(str2, composer2, 14 & index >> 9);
                long val5 = NebulaUiPrimitives.resolveTimestampFallback(state4);
                Modifier modifier5 = ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(13.0F));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                    painter, null, modifier5, val5, composer2, 432 | Painter.$stable, 0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1769662531);
                composer2.endReplaceGroup();
            }
            TextStyle bodyMediumStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val6 = NebulaUiPrimitives.resolveTimestampFallback(state4);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str, null, val6, null, TextUnitKt.getSp(13), null, null, null, 0L, null, null,
                TextUnitKt.getSp(16), 0, false, 1, 0, null, bodyMediumStyle,
                composer2, 24576 | 14 & index, 27696, 104426
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier captured40 = modifier;
            final String captured41 = str2;
            final ButtonStyleVariant captured42 = buttonStyleVariant;
            final boolean captured43 = flag;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> NebulaUiPrimitives.renderContent(
                str, action, captured40, captured41, captured42, captured43, idx, defaultFlags,
                (Composer) composer, ((Number) number).intValue()
            ));
        }
    }

    static void renderSection(
        boolean flag,
        Function1 callback,
        Modifier modifier,
        boolean flag2,
        boolean flag3,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        NebulaButtonPrimitives.renderCheckbox(flag, callback, modifier, flag2, flag3, composer2, idx, defaultFlags);
    }
}
