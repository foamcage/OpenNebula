package zip.nebula.client.ui.screen.settings;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.core.AnimateAsStateKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.foundation.Indication;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.interaction.FocusInteractionKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.semantics.Role;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.functions.Function4;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.DelayKt;
import zip.nebula.client.config.EventBinding;
import zip.nebula.client.network.dto.feature.WebhookEmbed;
import zip.nebula.client.network.dto.feature.WebhookField;
import zip.nebula.client.network.dto.feature.WebhookMessage;
import zip.nebula.client.network.dto.feature.WebhookPlaceholder;
import zip.nebula.client.network.http.DiscordWebhookFormatter;
import zip.nebula.client.network.telemetry.RemoteEventRegistry;
import zip.nebula.client.network.telemetry.RemoteEventType;
import zip.nebula.client.network.telemetry.WebhookFieldSection;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.input.NebulaDropdownMenu;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;

/** Extracted helper routines for {@link WebhookEditorPanel}. */
final class WebhookEditorPanelComponents {
    private WebhookEditorPanelComponents() {}

    static void renderPanelSecondary(String str, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-654315674);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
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
            item = ComposeStateUtils.remember(composer2, () -> RemoteEventRegistry.INSTANCE.getAllSorted());
            List list = (List) item;
            item = ComposeStateUtils.remember(composer2, () -> InteractionSourceKt.MutableInteractionSource());
            MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item;
            androidx.compose.runtime.State state3 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (!WebhookEditorPanel.canHandleUiState(state2) && !WebhookEditorPanel.canHandleSnakeMessageExtra(state3)) {
                composer2.startReplaceGroup(-1732123271);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F);
                composer2.endReplaceGroup();
                val = color;
            } else {
                composer2.startReplaceGroup(-1732124680);
                long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
                val = color2;
            }
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            androidx.compose.runtime.State state4 = AnimateAsStateKt.animateFloatAsState(WebhookEditorPanel.canHandleUiState(state2) ? 180.0F : 0.0F, null, 0.0F, null, null, composer2, 0, 30);
            byte sizeDp = 0;
            Modifier Companion = Modifier.Companion;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            item = Modifier.Companion;
            short mask = 240;
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.height(ComposeLayout.width((Modifier) item, ComposeUnits.dp((float) mask)), NebulaUiPrimitives.getFACTOR()), NebulaUiPrimitives.getCORNER_SHAPE()), WebhookEditorPanel.resolveTimestamp((androidx.compose.runtime.State) obj), null, 2);
            Object mutableInteractionSource3 = mutableInteractionSource2;
            Object item2 = null;
            boolean matched2 = false;
            Object item3 = null;
            Object item4 = null;
            byte sizeDp2 = 0;
            Object cachedValue = composer2.rememberedValue();
            Object item5;
            if (cachedValue == Composer.Companion.getEmpty()) {
                Object item6 = null;
                Object item7 = null;
                boolean matched3 = false;
                Object item8 = null;
                Modifier modifier2 = (Modifier) item;
                Function0 action = () -> WebhookEditorPanel.resolveUiStateAlt(state2);
                item = modifier2;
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
            item = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable((Modifier) item, ((MutableInteractionSource) mutableInteractionSource3), (Indication) item2, matched2, (String) item3, (Role) item4, (Function0) item5, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp3 = 12;
            Modifier modifier3 = ComposeLayout.paddingHVDefault((Modifier) item, ComposeUnits.dp((float) sizeDp3), 0.0F, 2);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp2 = 8;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            cachedValue = horizontalOrVertical;
            short mask2 = 432;
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Horizontal) cachedValue, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            CharSequence displayName = RemoteEventRegistry.INSTANCE.getDisplayName(str);
            if (StringsKt.isBlank(displayName)) {
                item = "Select event";
            } else {
                item = displayName;
            }
            String text = (String) item;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            int index2 = ComposeGraphics.textOverflowEllipsis();
            Object modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, ((Modifier) modifier5), color3, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_style, composer2, 24576, 24960, 110568);
            Painter painter = ComposeImageResources.rememberIconPainter("chevron-down", composer2, 6);
            long color4 = ThemeColors.INSTANCE.onSurface(composer2, 6);
            item = Modifier.Companion;
            byte sizeDp4 = 10;
            boolean matched4 = false;
            item = ComposeLayout.size((Modifier) item, ComposeUnits.dp((float) sizeDp4));
            matched4 = composer2.changed(state4);
            modifier5 = composer2.rememberedValue();
            if (!matched4 && modifier5 != Composer.Companion.getEmpty()) {
                mutableInteractionSource3 = ((modifier5));
            } else {
                Modifier modifier6 = (Modifier) item;
                Function1 callback2 = graphicsLayerScope -> WebhookEditorPanel.resolveSnakeMessage(state4, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope);
                item = modifier6;
                Object callback3 = callback2;
                composer2.updateRememberedValue(callback3);
                mutableInteractionSource3 = ((callback3));
            }
            Modifier modifier7 = GraphicsLayerModifierKt.graphicsLayer((Modifier) item, (Function1) mutableInteractionSource3);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier7, color4, composer2, 48 | Painter.$stable, 0);
            composer2.endNode();
            boolean matched5 = WebhookEditorPanel.canHandleUiState(state2);
            Object cachedValue2 = composer2.rememberedValue();
            if (cachedValue2 == Composer.Companion.getEmpty()) {
                boolean matched6 = matched5;
                Object action2 = (kotlin.jvm.functions.Function0) (() -> WebhookEditorPanel.resolveUiStateFallback(state2));
                matched5 = matched6;
                composer2.updateRememberedValue(action2);
                mutableInteractionSource3 = ((action2));
            } else {
                mutableInteractionSource3 = cachedValue2;
            }
            Function0 action3 = (Function0) mutableInteractionSource3;
            short mask3 = 240;
            NebulaDropdownMenu.renderSection(matched5, action3, ComposeUnits.dp((float) mask3), 0.0F, 0L, null, null, ComposableLambdaKt.rememberComposableLambda(-1954940307, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContent(list, str, callback, state2, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 12583344, 120);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanelEntry(str, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderContent(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            composer.startReplaceGroup(1424866379);
            Iterable embedFields = webhookEditorState.getEmbedFields();
            boolean flag = false;
            int index = 0;
            for (Object item : embedFields) {
                int index2 = index++;
                if (index2 < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                WebhookField webhookField = (WebhookField) item;
                Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                byte sizeDp = 8;
                byte sizeDp2 = 0;
                modifier = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.03F), null, 2);
                sizeDp = 10;
                sizeDp2 = 0;
                Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
                sizeDp2 = 6;
                Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
                byte sizeDp3 = 48;
                Horizontal start = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
                androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
                byte sizeDp4 = 8;
                boolean matched = false;
                androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
                short mask = 432;
                Modifier Companion = Modifier.Companion;
                MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, Companion);
                RowScope rowScope = RowScopeInstance.INSTANCE;
                String text = "#" + (index2 + 1);
                TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                long color = ThemeColors.INSTANCE.onSurface(composer, 6);
                long sp = TextUnitKt.getSp(12);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer, 24576, 0, 131050);
                SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer, 0);
                androidx.compose.ui.Alignment.Vertical centerVertically2 = Alignment.Companion.getCenterVertically();
                byte sizeDp5 = 4;
                boolean matched2 = false;
                androidx.compose.foundation.layout.Arrangement.Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
                short mask2 = 432;
                Modifier Companion2 = Modifier.Companion;
                MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(horizontal2, centerVertically2, composer, 14 & mask2 >> 3 | 112 & mask2 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, Companion2);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color2 = ThemeColors.INSTANCE.onSurface(composer, 6);
                long sp2 = TextUnitKt.getSp(11);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Inline", null, color2, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24582, 0, 131050);
                boolean isInline = webhookField.isInline();
                boolean matched3 = composer.changedInstance(webhookEditorState) | composer.changed(index2) | composer.changedInstance(webhookField);
                Object remembered = ComposeStateUtils.remember(composer, matched3, () -> (Function1) (boolVal -> WebhookEditorPanel.resolveAccountName(webhookEditorState, index2, webhookField, ((java.lang.Boolean) boolVal).booleanValue())));
                NebulaUiPrimitives.renderSection(isInline, (Function1) remembered, null, false, composer, 0, 12);
                composer.endNode();
                byte sizeDp6 = 28;
                byte sizeDp7 = 0;
                float dpSize = ComposeUnits.dp((float) sizeDp6);
                sizeDp7 = 13;
                matched2 = false;
                float dpSize2 = ComposeUnits.dp((float) sizeDp7);
                String text2 = "trash-2";
                remembered = "Remove field";
                matched2 = composer.changedInstance(webhookEditorState) | composer.changed(index2);
                Object cachedValue = composer.rememberedValue();
                Object item2;
                if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    String text3 = "Remove field";
                    String text4 = "trash-2";
                    Function0 action = () -> WebhookEditorPanel.removeAccountName(webhookEditorState, index2);
                    text2 = text4;
                    remembered = text3;
                    composer.updateRememberedValue(action);
                    item2 = action;
                }
                NebulaUiPrimitives.renderSectionAlt(text2, (String) remembered, (Function0) item2, null, false, true, false, dpSize, dpSize2, composer, 113442870, 88);
                composer.endNode();
                String name = webhookField.getName();
                boolean matched4 = composer.changedInstance(webhookEditorState) | composer.changed(index2) | composer.changedInstance(webhookField);
                remembered = ComposeStateUtils.remember(composer, matched4, () -> ((kotlin.jvm.functions.Function1) str -> WebhookEditorPanel.resolveAccountNameAlt(webhookEditorState, index2, webhookField, (java.lang.String) str)));
                WebhookEditorPanel.renderPanel(name, (Function1) remembered, "Field name", ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), false, false, null, composer, 3456, 112);
                String value = webhookField.getValue();
                Modifier modifier6 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                String text5 = value;
                matched = composer.changedInstance(webhookEditorState) | composer.changed(index2) | composer.changedInstance(webhookField);
                Object cachedValue2 = composer.rememberedValue();
                if (!matched && cachedValue2 != Composer.Companion.getEmpty()) {
                    remembered = cachedValue2;
                } else {
                    remembered = ((kotlin.jvm.functions.Function1) str -> WebhookEditorPanel.resolveAccountNameSecondary(webhookEditorState, index2, webhookField, (java.lang.String) str));
                    text5 = value;
                    Function1 callback3 = (Function1) remembered;
                    composer.updateRememberedValue(callback3);
                    remembered = callback3;
                }
                WebhookEditorPanel.renderPanel(text5, (Function1) remembered, "Field value", modifier6, false, false, null, composer, 28032, 96);
                composer.endNode();
            }
            composer.endReplaceGroup();
            if (webhookEditorState.getEmbedFields().size() < 25) {
                composer.startReplaceGroup(1223335912);
                String text6 = "Add field";
                flag = composer.changedInstance(webhookEditorState);
                Object cachedValue3 = composer.rememberedValue();
                Object item3;
                if (!flag && cachedValue3 != Composer.Companion.getEmpty()) {
                    item3 = cachedValue3;
                } else {
                    String text7 = "Add field";
                    item3 = ((kotlin.jvm.functions.Function0) () -> WebhookEditorPanel.resolveAccountNameDeferred(webhookEditorState));
                    text6 = text7;
                    Function0 action2 = (Function0) item3;
                    composer.updateRememberedValue(action2);
                    item3 = action2;
                }
                NebulaUiPrimitives.renderSection(text6, (Function0) item3, null, "plus", null, false, composer, 3078, 52);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1223496399);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }
}
