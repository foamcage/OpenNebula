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
final class WebhookEditorPanelSections {
    private WebhookEditorPanelSections() {}

    static void renderPanelAlt(EventBinding eventBinding, WebhookEditorState webhookEditorState, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(187327874);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(eventBinding) : composer2.changedInstance(eventBinding)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(webhookEditorState) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            short mask = 0;
            Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            MutableState state2 = (MutableState) remembered;
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            remembered = Modifier.Companion;
            mask = 520;
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxHeight(ComposeLayout.width((Modifier) remembered, ComposeUnits.dp((float) mask)), 0.0F, 1), ThemeColors.INSTANCE.background(composer2, 6), null, 2);
            byte sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Modifier modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 6;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;
            remembered = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp3 = 64;
            byte sizeDp4 = 0;
            remembered = ComposeLayout.height((Modifier) remembered, ComposeUnits.dp((float) sizeDp3));
            sizeDp3 = 20;
            sizeDp4 = 0;
            Modifier modifier5 = ComposeLayout.paddingHVDefault((Modifier) remembered, ComposeUnits.dp((float) sizeDp3), 0.0F, 2);
            androidx.compose.foundation.layout.Arrangement.Horizontal spaceBetween = Arrangement.INSTANCE.getSpaceBetween();
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask2 = 438;
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(spaceBetween, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            int index2 = 112 & mask2 << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
            int index4 = 6 | 112 & mask2 >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            byte sizeDp5 = 2;
            byte sizeDp6 = 0;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            byte sizeDp7 = 48;
            byte sizeDp8 = 0;
            Modifier Companion = Modifier.Companion;
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            int index5 = 112 & sizeDp7 << 3;
            int index6 = 896 & index5 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, Companion);
            ColumnScope columnScope3 = ColumnScopeInstance.INSTANCE;
            String displayName = RemoteEventRegistry.INSTANCE.getDisplayName(eventBinding.getEventType());
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(18);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(displayName, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, title_style, composer2, 24576, 0, 131050);
            remembered = eventBinding.isEnabled() ? "Enabled" : "Disabled";
            long val;
            if (eventBinding.isEnabled()) {
                composer2.startReplaceGroup(-580618307);
                composer2.endReplaceGroup();
                val = ColorKt.Color(4283953799L);
            } else {
                composer2.startReplaceGroup(-580617191);
                long color2 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            }
            NebulaUiPrimitives.renderSection((String) remembered, val, null, composer2, 0, 4);
            composer2.endNode();
            remembered = "x";
            String str = "Close";
            byte sizeDp9 = ((composer2.changedInstance(webhookEditorState)) ? (byte) 1 : (byte) 0);
            sizeDp6 = 0;
            Object cachedValue = composer2.rememberedValue();
            Object item;
            if (((sizeDp9) == 0) && cachedValue != Composer.Companion.getEmpty()) {
                item = cachedValue;
            } else {
                String text = "Close";
                String text2 = "x";
                sizeDp8 = 0;
                Function0 action = () -> WebhookEditorPanel.resolveAccountNameCached(webhookEditorState);
                remembered = text2;
                str = text;
                composer2.updateRememberedValue(action);
                item = action;
            }
            NebulaUiPrimitives.renderSectionAlt((String) remembered, str, (Function0) item, null, false, false, false, 0.0F, 0.0F, composer2, 54, 504);
            composer2.endNode();
            remembered = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp3 = 1;
            sizeDp4 = 0;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height((Modifier) remembered, ComposeUnits.dp((float) sizeDp3)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
            remembered = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp3 = 20;
            sizeDp4 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            sizeDp3 = 12;
            sizeDp4 = 0;
            Modifier modifier8 = ComposeLayout.paddingHV((Modifier) remembered, dpSize, ComposeUnits.dp((float) sizeDp3));
            sizeDp4 = 8;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            byte sizeDp10 = 54;
            centerVertically = Alignment.Companion.getTop();
            measurePolicy3 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & sizeDp10 >> 3 | 112 & sizeDp10 >> 3);
            index2 = 112 & sizeDp10 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier8);
            index4 = 6 | 112 & sizeDp10 >> 6;
            rowScope = RowScopeInstance.INSTANCE;
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            remembered = "Edit";
            boolean matched2 = composer2.changedInstance(webhookEditorState) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(eventBinding));
            Object cachedValue2 = composer2.rememberedValue();
            Object item2;
            if (!matched2 && cachedValue2 != Composer.Companion.getEmpty()) {
                item2 = cachedValue2;
            } else {
                String text3 = "Edit";
                Function0 action2 = () -> WebhookEditorPanel.resolveAccountNameEntry(webhookEditorState, eventBinding);
                remembered = text3;
                Function0 action3 = action2;
                composer2.updateRememberedValue(action3);
                item2 = action3;
            }
            NebulaUiPrimitives.renderSection((String) remembered, (Function0) item2, null, "pencil", Primary, false, composer2, 27654, 36);
            remembered = "Clone";
            sizeDp6 = ((composer2.changedInstance(webhookEditorState) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(eventBinding))) ? (byte) 1 : (byte) 0);
            Object cachedValue3 = composer2.rememberedValue();
            sizeDp8 = 0;
            Object item3;
            if (((sizeDp6) == 0) && cachedValue3 != Composer.Companion.getEmpty()) {
                item3 = cachedValue3;
            } else {
                String text4 = "Clone";
                Function0 action4 = () -> WebhookEditorPanel.resolveAccountNameSecondaryExtra(webhookEditorState, eventBinding);
                remembered = text4;
                Function0 action5 = action4;
                composer2.updateRememberedValue(action5);
                item3 = action5;
            }
            NebulaUiPrimitives.renderSection((String) remembered, (Function0) item3, null, "copy", null, false, composer2, 3078, 52);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            ButtonStyleVariant Danger = ButtonStyleVariant.Danger;
            remembered = "Delete";
            Object cachedValue4 = composer2.rememberedValue();
            Object item4;
            if (cachedValue4 == Composer.Companion.getEmpty()) {
                String text5 = "Delete";
                Function0 action6 = () -> WebhookEditorPanel.resolveUiState(state2);
                remembered = text5;
                Function0 action7 = action6;
                composer2.updateRememberedValue(action7);
                item4 = action7;
            } else {
                item4 = cachedValue4;
            }
            NebulaUiPrimitives.renderSection((String) remembered, (Function0) item4, null, "trash-2", Danger, false, composer2, 27702, 36);
            composer2.endNode();
            remembered = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp3 = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height((Modifier) remembered, ComposeUnits.dp((float) sizeDp3)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
            Modifier modifier9 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope2, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            sizeDp10 = 0;
            Alignment topStart2 = Alignment.Companion.getTopStart();
            boolean matched3 = false;
            measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched3);
            index2 = 112 & sizeDp10 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier9);
            index4 = 6 | 112 & sizeDp10 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            remembered = ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14);
            sizeDp9 = 20;
            sizeDp6 = 0;
            Modifier modifier10 = ComposeLayout.paddingAll((Modifier) remembered, ComposeUnits.dp((float) sizeDp9));
            sizeDp6 = 16;
            Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
            sizeDp8 = 48;
            cachedValue = Alignment.Companion.getStart();
            measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical2, (Horizontal) cachedValue, composer2, 14 & sizeDp8 >> 3 | 112 & sizeDp8 >> 3);
            index5 = 112 & sizeDp8 << 3;
            index6 = 896 & index5 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier10);
            columnScope3 = ColumnScopeInstance.INSTANCE;
            WebhookEditorPanel.renderPanelExtra("Preview", ComposableLambdaKt.rememberComposableLambda(-184723335, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContentAlt(eventBinding, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            WebhookEditorPanel.renderPanelExtra("Webhook URL", ComposableLambdaKt.rememberComposableLambda(871525346, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContentSecondaryAlt(eventBinding, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            composer2.endNode();
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer2, 14 & index4, 30);
            composer2.endNode();
            composer2.endNode();
            if (WebhookEditorPanel.canHandleUiStateSecondary(state2)) {
                composer2.startReplaceGroup(-1518053225);
                remembered = "Delete webhook?";
                String text6 = "This removes the \"" + RemoteEventRegistry.INSTANCE.getDisplayName(eventBinding.getEventType()) + "\" webhook binding.";
                Object cachedValue5 = composer2.rememberedValue();
                if (cachedValue5 == Composer.Companion.getEmpty()) {
                    String text7 = text6;
                    String text8 = "Delete webhook?";
                    Function0 action8 = () -> WebhookEditorPanel.resolveUiStateSecondary(state2);
                    remembered = text8;
                    text6 = text7;
                    composer2.updateRememberedValue(action8);
                    item = action8;
                } else {
                    item = cachedValue5;
                }
                item = (Function0) item;
                boolean matched4 = composer2.changedInstance(webhookEditorState) | ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(eventBinding));
                Object remembered2 = ComposeStateUtils.remember(composer2, matched4, () -> (Function0) (() -> WebhookEditorPanel.resolveAccountName(webhookEditorState, eventBinding, state2)));
                WebhookEditorPanel.renderPanel((String) remembered, text6, (Function0) item, (Function0) remembered2, composer2, 390);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1517669786);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanelSecondary(eventBinding, webhookEditorState, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static Unit renderTitle(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            String text = "Title";
            String embedTitle = webhookEditorState.getEmbedTitle();
            boolean flag = composer2.changedInstance(webhookEditorState);
            Object obj = composer2.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text2 = embedTitle;
                String text3 = "Title";
                Function1 callback = str -> WebhookEditorPanel.resolveAccountNameAuxiliary(webhookEditorState, (java.lang.String) str);
                text = text3;
                embedTitle = text2;
                composer2.updateRememberedValue(callback);
                item = callback;
            }
            item = (Function1) item;
            String text4 = "Optional";
            boolean matched = false;
            boolean matched2 = false;
            flag = composer2.changedInstance(webhookEditorState);
            obj = composer2.rememberedValue();
            Object item2;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                boolean matched3 = false;
                boolean matched4 = false;
                String text5 = "Optional";
                Function1 callback2 = (Function1) item;
                String text6 = embedTitle;
                String text7 = text;
                Function0 action = () -> WebhookEditorPanel.resolveAccountNameLatest(webhookEditorState);
                text = text7;
                embedTitle = text6;
                item = callback2;
                text4 = text5;
                matched = matched4;
                matched2 = matched3;
                composer2.updateRememberedValue(action);
                item2 = action;
            }
            WebhookEditorPanel.renderPanelAlt(text, embedTitle, (Function1) item, text4, matched, matched2, (Function0) item2, composer2, 3078, 48);
            text = "Description";
            embedTitle = webhookEditorState.getEmbedDescription();
            flag = composer2.changedInstance(webhookEditorState);
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text8 = embedTitle;
                String text9 = "Description";
                Function1 callback3 = str -> WebhookEditorPanel.resolveAccountNameExtended(webhookEditorState, (java.lang.String) str);
                text = text9;
                embedTitle = text8;
                composer2.updateRememberedValue(callback3);
                item = callback3;
            }
            item = (Function1) item;
            text4 = "Supports {placeholders}";
            matched = false;
            matched2 = false;
            flag = composer2.changedInstance(webhookEditorState);
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                boolean matched5 = false;
                boolean matched6 = false;
                String text10 = "Supports {placeholders}";
                Function1 callback4 = (Function1) item;
                String text11 = embedTitle;
                String text12 = text;
                Function0 action2 = () -> WebhookEditorPanel.resolveAccountNameExtra(webhookEditorState);
                text = text12;
                embedTitle = text11;
                item = callback4;
                text4 = text10;
                matched = matched6;
                matched2 = matched5;
                composer2.updateRememberedValue(action2);
                item2 = action2;
            }
            WebhookEditorPanel.renderPanelAlt(text, embedTitle, (Function1) item, text4, matched, matched2, (Function0) item2, composer2, 27654, 32);
            WebhookEditorPanel.renderPanelEntry("Color", ComposableLambdaKt.rememberComposableLambda(-797411280, true, ((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderContentFallback(webhookEditorState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            WebhookEditorPanel.renderPanelEntry("Timestamp", ComposableLambdaKt.rememberComposableLambda(-1144932071, true, ((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderContent(webhookEditorState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            text = "Author Name";
            embedTitle = webhookEditorState.getEmbedAuthorName();
            flag = composer2.changedInstance(webhookEditorState);
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text13 = embedTitle;
                String text14 = "Author Name";
                Function1 callback5 = str -> WebhookEditorPanel.resolveAccountNameLatest(webhookEditorState, (java.lang.String) str);
                text = text14;
                embedTitle = text13;
                composer2.updateRememberedValue(callback5);
                item = callback5;
            }
            item = (Function1) item;
            text4 = "Optional";
            matched = false;
            matched2 = false;
            flag = composer2.changedInstance(webhookEditorState);
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                boolean matched7 = false;
                boolean matched8 = false;
                String text15 = "Optional";
                Function1 callback6 = (Function1) item;
                String text16 = embedTitle;
                String text17 = text;
                Function0 action3 = () -> WebhookEditorPanel.resolveAccountNameFallback(webhookEditorState);
                text = text17;
                embedTitle = text16;
                item = callback6;
                text4 = text15;
                matched = matched8;
                matched2 = matched7;
                composer2.updateRememberedValue(action3);
                item2 = action3;
            }
            WebhookEditorPanel.renderPanelAlt(text, embedTitle, (Function1) item, text4, matched, matched2, (Function0) item2, composer2, 3078, 48);
            text = "Footer Text";
            embedTitle = webhookEditorState.getEmbedFooterText();
            flag = composer2.changedInstance(webhookEditorState);
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text18 = embedTitle;
                String text19 = "Footer Text";
                Function1 callback7 = str -> WebhookEditorPanel.resolveAccountNameAlt(webhookEditorState, (java.lang.String) str);
                text = text19;
                embedTitle = text18;
                composer2.updateRememberedValue(callback7);
                item = callback7;
            }
            item = (Function1) item;
            text4 = "Optional";
            matched = false;
            matched2 = false;
            flag = composer2.changedInstance(webhookEditorState);
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                boolean matched9 = false;
                boolean matched10 = false;
                String text20 = "Optional";
                Function1 callback8 = (Function1) item;
                String text21 = embedTitle;
                String text22 = text;
                Function0 action4 = () -> WebhookEditorPanel.resolveAccountNamePrevious(webhookEditorState);
                text = text22;
                embedTitle = text21;
                item = callback8;
                text4 = text20;
                matched = matched10;
                matched2 = matched9;
                composer2.updateRememberedValue(action4);
                item2 = action4;
            }
            WebhookEditorPanel.renderPanelAlt(text, embedTitle, (Function1) item, text4, matched, matched2, (Function0) item2, composer2, 3078, 48);
            text = "Image URL";
            embedTitle = webhookEditorState.getEmbedImageUrl();
            flag = composer2.changedInstance(webhookEditorState);
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text23 = embedTitle;
                String text24 = "Image URL";
                Function1 callback9 = str -> WebhookEditorPanel.resolveAccountNameExtra(webhookEditorState, (java.lang.String) str);
                text = text24;
                embedTitle = text23;
                composer2.updateRememberedValue(callback9);
                item = callback9;
            }
            WebhookEditorPanel.renderPanelAlt(text, embedTitle, (Function1) item, "Optional", false, false, null, composer2, 3078, 112);
            text = "Thumbnail URL";
            embedTitle = webhookEditorState.getEmbedThumbnailUrl();
            flag = composer2.changedInstance(webhookEditorState);
            obj = composer2.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text25 = embedTitle;
                String text26 = "Thumbnail URL";
                Function1 callback10 = str -> WebhookEditorPanel.resolveAccountNameFallback(webhookEditorState, (java.lang.String) str);
                text = text26;
                embedTitle = text25;
                composer2.updateRememberedValue(callback10);
                item = callback10;
            }
            WebhookEditorPanel.renderPanelAlt(text, embedTitle, (Function1) item, "Optional", false, false, null, composer2, 3078, 112);
            WebhookEditorPanel.renderPanelEntry("Attach Screenshot", ComposableLambdaKt.rememberComposableLambda(-128711944, true, ((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderContentSecondary(webhookEditorState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            if (webhookEditorState.isEmbedShowScreenshot()) {
                composer2.startReplaceGroup(1488999894);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                long sp = TextUnitKt.getSp(11);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Captures the current frame on send and uses it as the embed image (overrides Image URL).", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24582, 0, 131050);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1489370685);
                composer2.endReplaceGroup();
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static void renderPanelState(WebhookMessage webhookMessage, Map map, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1838702955);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(webhookMessage) : composer2.changedInstance(webhookMessage)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= ((idx & 64) == 0 ? composer2.changed(map) : composer2.changedInstance(map)) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            WebhookEmbed embed = webhookMessage.getEmbed();
            byte sizeDp = 6;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            String str = DiscordWebhookFormatter.resolveText(webhookMessage.getContent(), map);
            if (!StringsKt.isBlank(str)) {
                composer2.startReplaceGroup(-225483914);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color2 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                long sp = TextUnitKt.getSp(13);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576, 0, 131050);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-225380777);
                composer2.endReplaceGroup();
            }
            if (embed != null && embed.isEmbedReady()) {
                composer2.startReplaceGroup(-225208603);
                Integer color = embed.getColor();
                long val;
                if (color != null) {
                    int index2 = color.intValue();
                    val = ColorKt.Color(index2 | 0xFF000000);
                } else {
                    val = WebhookEditorPanel.timestamp;
                }
                long val2 = val;
                Modifier modifier2 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                byte sizeDp3 = 6;
                Modifier modifier3 = IntrinsicKt.height(ComposeGraphics.backgroundDefault(ClipKt.clip(modifier2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp3))), ColorKt.Color(4281019697L), null, 2), IntrinsicSize.Min);
                byte sizeDp4 = 0;
                androidx.compose.foundation.layout.Arrangement.Horizontal start2 = Arrangement.INSTANCE.getStart();
                androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
                MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start2, top, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
                Modifier Companion2 = Modifier.Companion;
                byte sizeDp5 = 4;
                byte sizeDp6 = 0;
                BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxHeight(ComposeLayout.width(Companion2, ComposeUnits.dp((float) sizeDp5)), 0.0F, 1), val2, null, 2), composer2, 0);
                Modifier Companion3 = Modifier.Companion;
                sizeDp5 = 12;
                sizeDp6 = 0;
                Modifier modifier5 = ComposeLayout.paddingAll(Companion3, ComposeUnits.dp((float) sizeDp5));
                sizeDp6 = 6;
                Vertical vertical2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
                byte sizeDp7 = 54;
                Horizontal start3 = Alignment.Companion.getStart();
                MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical2, start3, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
                Composer composer6 = composer2;
                String text = DiscordWebhookFormatter.resolveText(embed.getAuthorName(), map);
                if (!StringsKt.isBlank(text)) {
                    composer2.startReplaceGroup(-447898516);
                    TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                    long color3 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                    long sp2 = TextUnitKt.getSp(12);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color3, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 24576, 0, 131050);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-447807221);
                    composer2.endReplaceGroup();
                }
                String text2 = DiscordWebhookFormatter.resolveText(embed.getTitle(), map);
                if (!StringsKt.isBlank(text2)) {
                    composer2.startReplaceGroup(-447664311);
                    TextStyle body_medium_style2 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                    long color4 = ThemeColors.INSTANCE.primary(composer2, 6);
                    long sp3 = TextUnitKt.getSp(14);
                    FontWeight semiBold = FontWeight.Companion.getSemiBold();
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text2, null, color4, null, sp3, null, semiBold, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style2, composer2, 1597440, 0, 130986);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-447539381);
                    composer2.endReplaceGroup();
                }
                String text3 = DiscordWebhookFormatter.resolveText(embed.getDescription(), map);
                if (!StringsKt.isBlank(text3)) {
                    composer2.startReplaceGroup(-447379452);
                    TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
                    long color5 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                    long sp4 = TextUnitKt.getSp(13);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text3, null, color5, null, sp4, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style2, composer2, 24576, 0, 131050);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-447280469);
                    composer2.endReplaceGroup();
                }
                composer2.startReplaceGroup(1371046595);
                Iterable fields = embed.getFields();
                byte sizeDp8 = 0;
                for (Object item : fields) {
                    WebhookField webhookField = (WebhookField) item;
                    if (StringsKt.isBlank(webhookField.getName()) && StringsKt.isBlank(webhookField.getValue())) {
                        composer6.startReplaceGroup(-1804781399);
                        composer6.endReplaceGroup();
                    } else {
                        composer6.startReplaceGroup(-1805229225);
                        byte sizeDp9 = 1;
                        Vertical vertical3 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp9));
                        byte sizeDp10 = 48;
                        Modifier Companion4 = Modifier.Companion;
                        Horizontal start4 = Alignment.Companion.getStart();
                        MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical3, start4, composer6, 14 & sizeDp10 >> 3 | 112 & sizeDp10 >> 3);
                        ComposeLayoutHelpers.beginLayoutNode(composer6, measurePolicy4, Companion4);
                        String text4 = DiscordWebhookFormatter.resolveText(webhookField.getName(), map);
                        TextStyle body_medium_style3 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                        long color6 = ThemeColors.INSTANCE.onBackground(composer6, 6);
                        long sp5 = TextUnitKt.getSp(12);
                        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text4, null, color6, null, sp5, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style3, composer6, 24576, 0, 131050);
                        text4 = DiscordWebhookFormatter.resolveText(webhookField.getValue(), map);
                        body_medium_style3 = NebulaTypography.INSTANCE.getBODY_STYLE();
                        color6 = ThemeColors.INSTANCE.onSurface(composer6, 6);
                        sp5 = TextUnitKt.getSp(12);
                        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text4, null, color6, null, sp5, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style3, composer6, 24576, 0, 131050);
                        composer6.endNode();
                        composer6.endReplaceGroup();
                    }
                }
                composer6.endReplaceGroup();
                if (embed.isShowScreenshot()) {
                    composer6.startReplaceGroup(-446552279);
                    Modifier modifier8 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                    sizeDp8 = 4;
                    Modifier modifier9 = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier8, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp8))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer6, 6), 0.25F), null, 2);
                    sizeDp8 = 1;
                    float dpSize = ComposeUnits.dp((float) sizeDp8);
                    long color7 = ThemeColors.INSTANCE.divider(composer6, 6);
                    sizeDp8 = 4;
                    Modifier modifier10 = ComposeGraphics.border(modifier9, dpSize, color7, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp8)));
                    sizeDp8 = 10;
                    dpSize = ComposeUnits.dp((float) sizeDp8);
                    sizeDp8 = 14;
                    Modifier modifier11 = ComposeLayout.paddingHV(modifier10, dpSize, ComposeUnits.dp((float) sizeDp8));
                    androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
                    byte sizeDp11 = 6;
                    HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp11));
                    androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = horizontalOrVertical;
                    short mask = 432;
                    MeasurePolicy measurePolicy5 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer6, 14 & mask >> 3 | 112 & mask >> 3);
                    ComposeLayoutHelpers.beginLayoutNode(composer6, measurePolicy5, modifier11);
                    Painter painter = ComposeImageResources.rememberIconPainter("square-dashed-top-solid", composer6, 6);
                    long color8 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer6, 6), 0.6F);
                    Modifier Companion5 = Modifier.Companion;
                    byte sizeDp12 = 14;
                    Modifier modifier13 = ComposeLayout.size(Companion5, ComposeUnits.dp((float) sizeDp12));
                    ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier13, color8, composer6, 432 | Painter.$stable, 0);
                    TextStyle body_style3 = NebulaTypography.INSTANCE.getBODY_STYLE();
                    color8 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer6, 6), 0.6F);
                    long sp6 = TextUnitKt.getSp(11);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Screenshot attached on send", null, color8, null, sp6, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style3, composer6, 24582, 0, 131050);
                    composer6.endNode();
                    composer6.endReplaceGroup();
                } else {
                    composer6.startReplaceGroup(-445329205);
                    composer6.endReplaceGroup();
                }
                String text5 = DiscordWebhookFormatter.resolveText(embed.getFooterText(), map);
                if (StringsKt.isBlank(text5) && !embed.isTimestamp()) {
                    composer6.startReplaceGroup(-444648693);
                    composer6.endReplaceGroup();
                } else {
                    composer6.startReplaceGroup(-445147173);
                    StringBuilder sb = new StringBuilder();
                    sb.append(text5);
                    if (!StringsKt.isBlank(text5) && embed.isTimestamp()) {
                        sb.append(" \u2022 ");
                    }
                    if (embed.isTimestamp()) {
                        sb.append("now");
                    }
                    String text6 = sb.toString();
                    TextStyle body_style4 = NebulaTypography.INSTANCE.getBODY_STYLE();
                    long color9 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer6, 6), 0.6F);
                    long sp7 = TextUnitKt.getSp(11);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text6, null, color9, null, sp7, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style4, composer6, 24576, 0, 131050);
                    composer6.endReplaceGroup();
                }
                composer2.endNode();
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-221408809);
                composer2.endReplaceGroup();
            }
            if (!StringsKt.isBlank(str) || embed != null && embed.isEmbedReady()) {
                composer2.startReplaceGroup(-221176681);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-221317297);
                TextStyle body_style5 = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color10 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
                long sp8 = TextUnitKt.getSp(12);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Nothing to preview yet.", null, color10, null, sp8, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style5, composer2, 24582, 0, 131050);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanelData(webhookMessage, map, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelSecondary(EventBinding eventBinding, boolean flag, Function0 action, Function0 action2, Composer composer2, int idx) {
        String str = null;
        composer2 = composer2.startRestartGroup(1299844215);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(eventBinding) : composer2.changedInstance(eventBinding)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(flag) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(action) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action2) ? 2048 : 1024;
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
                item = (WebhookEmbed) obj;
            }
            MutableInteractionSource mutableInteractionSource2;
            androidx.compose.runtime.State state;
            label177: {
                mutableInteractionSource2 = (MutableInteractionSource) item;
                state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
                item = eventBinding.getMessage().getEmbed();
                if (item != null) {
                    Integer color = ((WebhookEmbed)(item)).getColor();
                    if (color != null) {
                        int index2 = color.intValue();
                        item = ComposeGraphics.colorBox(ColorKt.Color(index2 | 0xFF000000));
                        break label177;
                    }
                }
                item = null;
            }
            obj = item;
            long val;
            if (obj == null) {
                composer2.startReplaceGroup(-685181500);
                long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            } else {
                composer2.startReplaceGroup(-685184135);
                composer2.endReplaceGroup();
                val = ComposeGraphics.colorUnbox((Color) obj);
            }
            long val2 = val;
            long val3;
            if (flag) {
                composer2.startReplaceGroup(-685177916);
                long color3 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color3;
            } else if (WebhookEditorPanel.canHandleSnakeMessageAlt(state)) {
                composer2.startReplaceGroup(-685175895);
                long color4 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val3 = color4;
            } else {
                composer2.startReplaceGroup(-685174274);
                long color5 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val3 = color5;
            }
            obj = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val3, ComposeInteraction.tween(200, 0, null, 6), null, null, composer2, 48, 12);
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp = 12;
            Modifier modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.5F), null, 2);
            sizeDp = 1;
            float dpSize = ComposeUnits.dp((float) sizeDp);
            long val4 = WebhookEditorPanel.resolveTimestampAlt((androidx.compose.runtime.State) obj);
            sizeDp = 12;
            Modifier modifier3 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(ComposeGraphics.border(modifier2, dpSize, val4, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp))), mutableInteractionSource2, null, false, null, null, action, 28), PointerIcon.Companion.getHand(), false, 2);
            byte sizeDp2 = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier3);
            Modifier modifier5 = IntrinsicKt.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), IntrinsicSize.Min);
            byte sizeDp3 = 6;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start, top, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier5);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            Modifier Companion = Modifier.Companion;
            byte sizeDp4 = 4;
            byte sizeDp5 = 0;
            Modifier modifier7 = ComposeLayout.fillMaxHeight(ComposeLayout.width(Companion, ComposeUnits.dp((float) sizeDp4)), 0.0F, 1);
            long val5;
            if (eventBinding.isEnabled()) {
                composer2.startReplaceGroup(1718600563);
                composer2.endReplaceGroup();
                val5 = val2;
            } else {
                composer2.startReplaceGroup(1718601791);
                long color6 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.3F);
                composer2.endReplaceGroup();
                val5 = color6;
            }
            BoxKt.Box(ComposeGraphics.backgroundDefault(modifier7, val5, null, 2), composer2, 0);
            Modifier modifier8 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
            sizeDp4 = 16;
            sizeDp5 = 0;
            Modifier modifier9 = ComposeLayout.paddingAll(modifier8, ComposeUnits.dp((float) sizeDp4));
            sizeDp5 = 6;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp5));
            byte sizeDp6 = 48;
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp6 >> 3 | 112 & sizeDp6 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier9);
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp7 = 8;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
            short mask = 432;
            Modifier Companion2 = Modifier.Companion;
            MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            int index3 = 112 & mask << 3;
            int index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, Companion2);
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            String displayName = RemoteEventRegistry.INSTANCE.getDisplayName(eventBinding.getEventType());
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            long val6;
            if (eventBinding.isEnabled()) {
                composer2.startReplaceGroup(-661601474);
                long color7 = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
                val6 = color7;
            } else {
                composer2.startReplaceGroup(-661600544);
                long color8 = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
                val6 = color8;
            }
            long val7 = val6;
            long sp = TextUnitKt.getSp(15);
            int index5 = ComposeGraphics.textOverflowEllipsis();
            Modifier modifier12 = ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(displayName, modifier12, val7, null, sp, null, null, null, 0L, null, null, 0L, index5, false, 1, 0, null, body_medium_style, composer2, 24576, 24960, 110568);
            boolean isEnabled = eventBinding.isEnabled();
            boolean matched2 = (index & 7168) == 2048;
            Object remembered = ComposeStateUtils.remember(composer2, matched2, () -> (Function1) (boolVal -> WebhookEditorPanel.resolveCallbackAlt(action2, ((java.lang.Boolean) boolVal).booleanValue())));
            NebulaUiPrimitives.renderSection(isEnabled, (Function1) remembered, null, false, composer2, 0, 12);
            composer2.endNode();
            centerVertically = Alignment.Companion.getCenterVertically();
            sizeDp7 = 4;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal2 = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
            mask = 432;
            Modifier Companion3 = Modifier.Companion;
            measurePolicy4 = RowKt.rowMeasurePolicy(horizontal2, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            index3 = 112 & mask << 3;
            index4 = 896 & index3 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, Companion3);
            label192: {
                rowScope2 = RowScopeInstance.INSTANCE;
                Painter painter = ComposeImageResources.rememberIconPainter("earth", composer2, 6);
                long color9 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
                Modifier Companion4 = Modifier.Companion;
                byte sizeDp8 = 12;
                Modifier modifier13 = ComposeLayout.size(Companion4, ComposeUnits.dp((float) sizeDp8));
                ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(painter, null, modifier13, color9, composer2, 432 | Painter.$stable, 0);
                item = eventBinding.getMessage().getEmbed();
                if (item != null) {
                    String title = ((WebhookEmbed)(item)).getTitle();
                    if (title != null) {
                        String text = title;
                        str = !StringsKt.isBlank(text) ? text : null;
                        if (str != null) {
                            break label192;
                        }
                    }
                }
                String content = eventBinding.getMessage().getContent();
                str = !StringsKt.isBlank(content) ? content : null;
                if (str == null) {
                    str = "(empty message)";
                }
            }
            displayName = str;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color10 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F);
            long sp2 = TextUnitKt.getSp(12);
            index5 = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(displayName, null, color10, null, sp2, null, null, null, 0L, null, null, 0L, index5, false, 1, 0, null, body_style, composer2, 24576, 24960, 110570);
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanel(eventBinding, flag, action, action2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanelSecondary(WebhookEditorState webhookEditorState, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1258403588);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(webhookEditorState) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            RemoteEventType remoteEventType = RemoteEventRegistry.INSTANCE.findById(webhookEditorState.getEventType());
            Modifier Companion = Modifier.Companion;
            short mask = 620;
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxHeight(ComposeLayout.width(Companion, ComposeUnits.dp((float) mask)), 0.0F, 1), ThemeColors.INSTANCE.background(composer2, 6), null, 2);
            byte sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            boolean flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Modifier modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 6;
            Vertical top = Arrangement.INSTANCE.getTop();
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;
            Companion = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp3 = 64;
            byte sizeDp4 = 0;
            Companion = ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp3));
            sizeDp3 = 20;
            sizeDp4 = 0;
            Modifier modifier5 = ComposeLayout.paddingHVDefault(Companion, ComposeUnits.dp((float) sizeDp3), 0.0F, 2);
            androidx.compose.foundation.layout.Arrangement.Horizontal spaceBetween = Arrangement.INSTANCE.getSpaceBetween();
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask2 = 438;
            MeasurePolicy measurePolicy3 = RowKt.rowMeasurePolicy(spaceBetween, centerVertically, composer2, 14 & mask2 >> 3 | 112 & mask2 >> 3);
            int index2 = 112 & mask2 << 3;
            int index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
            int index4 = 6 | 112 & mask2 >> 6;
            RowScope rowScope = RowScopeInstance.INSTANCE;
            String text = webhookEditorState.isCreatingNew() ? "New Webhook" : "Edit Webhook";
            TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long color = ThemeColors.INSTANCE.onBackground(composer2, 6);
            long sp = TextUnitKt.getSp(18);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, title_style, composer2, 24576, 0, 131050);
            String text2 = "x";
            Object text3 = "Cancel";
            boolean changed = composer2.changedInstance(webhookEditorState);
            Object obj = composer2.rememberedValue();
            Object item;
            if (!changed && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text4 = "Cancel";
                String text5 = "x";
                Function0 action = () -> WebhookEditorPanel.resolveAccountNameAlt(webhookEditorState);
                text2 = text5;
                text3 = text4;
                composer2.updateRememberedValue(action);
                item = action;
            }
            NebulaUiPrimitives.renderSectionAlt(text2, ((String) text3), (Function0) item, null, false, false, false, 0.0F, 0.0F, composer2, 54, 504);
            composer2.endNode();
            Companion = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp3 = 1;
            sizeDp4 = 0;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp3)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
            Modifier modifier7 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope2, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            short mask3 = 0;
            Alignment topStart2 = Alignment.Companion.getTopStart();
            boolean matched = false;
            measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched);
            index2 = 112 & mask3 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier7);
            index4 = 6 | 112 & mask3 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Companion = ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14);
            byte sizeDp5 = 20;
            Modifier modifier8 = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float) sizeDp5));
            byte sizeDp6 = 16;
            boolean matched2 = false;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp6));
            byte sizeDp7 = 48;
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(vertical, start2, composer2, 14 & sizeDp7 >> 3 | 112 & sizeDp7 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier8);
            WebhookEditorPanel.renderPanelExtra("Event", ComposableLambdaKt.rememberComposableLambda(-160182548, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderEventType(webhookEditorState, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            WebhookEditorPanel.renderPanelExtra("Destination", ComposableLambdaKt.rememberComposableLambda(-1763608925, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderWebhookUrl(webhookEditorState, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            WebhookEditorPanel.renderPanelExtra("Message", ComposableLambdaKt.rememberComposableLambda(325716004, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContentAbove(webhookEditorState, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            WebhookEditorPanel.renderPanelExtra("Embed", ComposableLambdaKt.rememberComposableLambda(-1879926363, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderTitle(webhookEditorState, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            WebhookEditorPanel.renderPanel(webhookEditorState, composer2, 14 & index);
            RemoteEventType remoteEventType2 = remoteEventType;
            boolean changed2 = composer2.changedInstance(webhookEditorState);
            Object cachedValue = composer2.rememberedValue();
            if (!changed2 && cachedValue != Composer.Companion.getEmpty()) {
                text3 = cachedValue;
            } else {
                Function1 callback = str -> WebhookEditorPanel.resolveAccountNameNext(webhookEditorState, (java.lang.String) str);
                remoteEventType2 = remoteEventType;
                Object callback2 = callback;
                composer2.updateRememberedValue(callback2);
                text3 = ((callback2));
            }
            WebhookEditorPanel.renderPanel(remoteEventType2, (kotlin.jvm.functions.Function1)(text3), composer2, RemoteEventType.COMPOSE_STABILITY);
            WebhookEditorPanel.renderPanelExtra("Live Preview", ComposableLambdaKt.rememberComposableLambda(209398566, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContentSecondary(webhookEditorState, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            String validationError = webhookEditorState.getValidationError();
            if (validationError == null) {
                composer2.startReplaceGroup(-571019273);
                composer2.endReplaceGroup();
                Companion = null;
            } else {
                composer2.startReplaceGroup(-571019272);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color2 = ThemeColors.INSTANCE.error(composer2, 6);
                long sp2 = TextUnitKt.getSp(13);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(validationError, null, color2, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576, 0, 131050);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer2, 14 & index4, 30);
            composer2.endNode();
            Companion = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp3 = 1;
            sizeDp4 = 0;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.height(Companion, ComposeUnits.dp((float) sizeDp3)), ThemeColors.INSTANCE.divider(composer2, 6), null, 2), composer2, 0);
            Companion = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            sizeDp3 = 20;
            sizeDp4 = 0;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            sizeDp3 = 12;
            sizeDp4 = 0;
            Modifier modifier10 = ComposeLayout.paddingHV(Companion, dpSize, ComposeUnits.dp((float) sizeDp3));
            sizeDp4 = 8;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp4));
            centerVertically = Alignment.Companion.getCenterVertically();
            mask3 = 438;
            measurePolicy3 = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask3 >> 3 | 112 & mask3 >> 3);
            index2 = 112 & mask3 << 3;
            index3 = 896 & index2 << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier10);
            index4 = 6 | 112 & mask3 >> 6;
            rowScope = RowScopeInstance.INSTANCE;
            String text6 = "Send test";
            boolean changed3 = composer2.changedInstance(webhookEditorState);
            matched2 = false;
            Object cachedValue2 = composer2.rememberedValue();
            if (!changed3 && cachedValue2 != Composer.Companion.getEmpty()) {
                text3 = cachedValue2;
            } else {
                String text7 = "Send test";
                Function0 action2 = () -> WebhookEditorPanel.resolveAccountNameExtended(webhookEditorState);
                text6 = text7;
                obj = action2;
                composer2.updateRememberedValue(obj);
                text3 = obj;
            }
            NebulaUiPrimitives.renderSection(text6, (kotlin.jvm.functions.Function0)(text3), null, "arrow-up", null, false, composer2, 3078, 52);
            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);
            ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
            String text8 = "Cancel";
            matched2 = composer2.changedInstance(webhookEditorState);
            Object cachedValue3 = composer2.rememberedValue();
            if (!matched2 && cachedValue3 != Composer.Companion.getEmpty()) {
                text3 = cachedValue3;
            } else {
                String text9 = "Cancel";
                Function0 action3 = () -> WebhookEditorPanel.resolveAccountNamePending(webhookEditorState);
                text8 = text9;
                Object action4 = action3;
                composer2.updateRememberedValue(action4);
                text3 = ((action4));
            }
            NebulaUiPrimitives.renderSection(text8, (kotlin.jvm.functions.Function0)(text3), null, null, Ghost, false, composer2, 24582, 44);
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            String text10 = "Save";
            matched2 = composer2.changedInstance(webhookEditorState);
            Object cachedValue4 = composer2.rememberedValue();
            if (!matched2 && cachedValue4 != Composer.Companion.getEmpty()) {
                text3 = cachedValue4;
            } else {
                String text11 = "Save";
                Function0 action5 = () -> WebhookEditorPanel.resolveAccountNameNext(webhookEditorState);
                text10 = text11;
                Object action6 = action5;
                composer2.updateRememberedValue(action6);
                text3 = ((action6));
            }
            NebulaUiPrimitives.renderSection(text10, (kotlin.jvm.functions.Function0)(text3), null, "check", Primary, false, composer2, 27654, 36);
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanelSecondaryAlt(webhookEditorState, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(2131289833);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            WebhookEditorState webhookEditorState = WebhookEditorPanel.renderPanel(composer2, 0);
            CompositionLocal local_search_query = GuiNavigationLocals.getLOCAL_SEARCH_QUERY();
            boolean flag = false;
            Object obj = composer2.consume(local_search_query);
            String str = (String) obj;
            List webhooks = webhookEditorState.getWebhooks();
            flag = composer2.changed(webhooks) | composer2.changed(str);
            Object cachedValue = composer2.rememberedValue();
            Object item2;
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
                item2 = cachedValue;
            } else {
                Iterable webhooks2 = webhookEditorState.getWebhooks();
                Collection list = new ArrayList();
                for (Object item : webhooks2) {
                    EventBinding eventBinding = (EventBinding) item;
                    if (str.length() == 0 || StringsKt.contains(RemoteEventRegistry.INSTANCE.getDisplayName(eventBinding.getEventType()), str, true)) {
                        list.add(item);
                    }
                }
                List list2 = (List) list;
                composer2.updateRememberedValue(list2);
                item2 = list2;
            }
            List list3 = (List) item2;
            Modifier modifier = ComposeGraphics.backgroundDefault(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), ThemeColors.INSTANCE.surface(composer2, 6), null, 2);
            byte sizeDp = 0;
            Alignment topStart = Alignment.Companion.getTopStart();
            flag = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            Modifier modifier3 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 6;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy2 = RowKt.rowMeasurePolicy(start, top, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy2, modifier3);
            int index = 6 | 112 & sizeDp2 >> 6;
            RowScope rowScope2 = RowScopeInstance.INSTANCE;
            Modifier modifier5 = ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            byte sizeDp3 = 0;
            Alignment topStart2 = Alignment.Companion.getTopStart();
            boolean matched = false;
            MeasurePolicy measurePolicy3 = BoxKt.maybeCachedBoxMeasurePolicy(topStart2, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy3, modifier5);
            Modifier modifier7 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            byte sizeDp4 = 6;
            Vertical top2 = Arrangement.INSTANCE.getTop();
            Horizontal start2 = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy4 = ColumnKt.columnMeasurePolicy(top2, start2, composer2, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy4, modifier7);
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            int count = list3.size();
            boolean changed = composer2.changedInstance(webhookEditorState);
            boolean matched2 = false;
            Object cachedValue2 = composer2.rememberedValue();
            byte sizeDp5 = 0;
            Object item3;
            if (!changed && cachedValue2 != Composer.Companion.getEmpty()) {
                item3 = cachedValue2;
            } else {
                int index2 = count;
                Function0 action = () -> WebhookEditorPanel.resolveAccountName(webhookEditorState);
                count = index2;
                composer2.updateRememberedValue(action);
                item3 = action;
            }
            WebhookEditorPanel.renderPanelData(count, (Function0) item3, composer2, 0);
            Modifier modifier9 = ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1);
            sizeDp5 = 0;
            Alignment topStart3 = Alignment.Companion.getTopStart();
            matched2 = false;
            MeasurePolicy measurePolicy5 = BoxKt.maybeCachedBoxMeasurePolicy(topStart3, matched2);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy5, modifier9);
            int index3 = 6 | 112 & sizeDp5 >> 6;
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            if (webhookEditorState.getWebhooks().isEmpty()) {
                composer2.startReplaceGroup(1874362087);
                NebulaUiPrimitives.renderSectionAlt("earth", "No webhooks yet", "Create one to send events straight to Discord.", null, ComposableLambdaKt.rememberComposableLambda(-701438663, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> WebhookEditorPanel.renderContentEntry(webhookEditorState, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 25014, 8);
                composer2.endReplaceGroup();
            } else if (list3.isEmpty()) {
                composer2.startReplaceGroup(1874868162);
                NebulaUiPrimitives.renderSectionAlt("search", "No webhooks match \"" + str + "\"", "Try another event name.", null, null, composer2, 390, 24);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1875193631);
                LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
                Modifier modifier11 = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
                byte sizeDp6 = 24;
                byte sizeDp7 = 0;
                PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_0680j_4(ComposeUnits.dp((float) sizeDp6));
                sizeDp7 = 8;
                boolean matched3 = false;
                HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp7));
                item2 = modifier11;
                item3 = lazyListState;
                PaddingValues paddingValues2 = paddingValues;
                boolean matched4 = false;
                Vertical vertical = horizontalOrVertical;
                Object item4 = null;
                Object item5 = null;
                boolean matched5 = false;
                Object item6 = null;
                Object item7 = null;
                matched3 = composer2.changedInstance(list3) | composer2.changedInstance(webhookEditorState);
                Object cachedValue3 = composer2.rememberedValue();
                Object item8;
                if (!matched3 && cachedValue3 != Composer.Companion.getEmpty()) {
                    item8 = cachedValue3;
                } else {
                    Object item9 = null;
                    Object item10 = null;
                    boolean matched6 = false;
                    Object item11 = null;
                    Object item12 = null;
                    Vertical vertical2 = vertical;
                    boolean matched7 = false;
                    Function1 callback = lazyListScope -> WebhookEditorPanel.resolveItems(list3, webhookEditorState, (androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
                    item2 = modifier11;
                    item3 = lazyListState;
                    paddingValues2 = paddingValues;
                    matched4 = matched7;
                    vertical = vertical2;
                    item4 = item12;
                    item5 = item11;
                    matched5 = matched6;
                    item6 = item10;
                    item7 = item9;
                    composer2.updateRememberedValue(callback);
                    item8 = callback;
                }
                LazyDslKt.LazyColumn((Modifier) item2, (LazyListState) item3, paddingValues2, matched4, vertical, (Horizontal) item4, (FlingBehavior) item5, matched5, (OverscrollEffect) item6, (LazyLayoutCacheWindow) item7, (Function1) item8, composer2, 24966, 0, 1000);
                ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope, lazyListState, null, null, 0.0F, 0.0F, null, composer2, 14 & index3, 62);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
            item2 = rowScope2;
            boolean matched8 = webhookEditorState.isEditing() || webhookEditorState.getSelectedWebhook() != null;
            Object item13 = null;
            Object item14 = null;
            matched = false;
            Object cachedValue4 = composer2.rememberedValue();
            Object item15;
            if (cachedValue4 == Composer.Companion.getEmpty()) {
                Object item16 = null;
                Object item17 = null;
                boolean matched9 = matched8;
                Function1 callback2 = number -> WebhookEditorPanel.resolveCountAlt(((java.lang.Number) number).intValue());
                item2 = rowScope2;
                matched8 = matched9;
                item13 = item17;
                item14 = item16;
                composer2.updateRememberedValue(callback2);
                item15 = callback2;
            } else {
                item15 = cachedValue4;
            }
            item14 = ComposeUiReflectBridge.EnterExitTransitionKt_slideInHorizontally$default((FiniteAnimationSpec) item14, (Function1) item15, 1, null).plus(ComposeInteraction.fadeIn(null, 0.0F, 3));
            item15 = null;
            matched = false;
            cachedValue4 = composer2.rememberedValue();
            Object item18;
            if (cachedValue4 == Composer.Companion.getEmpty()) {
                Object item19 = null;
                EnterTransition enterTransition = (EnterTransition) item14;
                Object item20 = item13;
                boolean matched10 = matched8;
                RowScope rowScope3 = (RowScope) item2;
                Function1 callback3 = number -> WebhookEditorPanel.resolveCountSecondaryAlt(((java.lang.Number) number).intValue());
                item2 = rowScope3;
                matched8 = matched10;
                item13 = item20;
                item14 = enterTransition;
                item15 = item19;
                composer2.updateRememberedValue(callback3);
                item18 = callback3;
            } else {
                item18 = cachedValue4;
            }
            AnimatedVisibilityKt.AnimatedVisibility((RowScope) item2, matched8, (Modifier) item13, (EnterTransition) item14, ComposeUiReflectBridge.EnterExitTransitionKt_slideOutHorizontally$default((FiniteAnimationSpec) item15, (Function1) item18, 1, null).plus(ComposeInteraction.fadeOut(null, 0.0F, 3)), null, ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(310070443, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> WebhookEditorPanel.renderContentData(webhookEditorState, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))), composer2, 1600512 | 14 & index, 18);
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanelAlt(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static void renderPanel(String str, Function1 callback, String str2, Modifier modifier, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(-1771263845);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if ((defaultFlags & 4) != 0) {
            index |= 384;
        } else if ((idx & 384) == 0) {
            index |= composer2.changed(str2) ? 256 : 128;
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
            index |= composer2.changedInstance(action) ? 1048576 : 524288;
        }
        if (composer2.shouldExecute((index & 599187) != 599186, index & 1)) {
            if ((defaultFlags & 4) != 0) {
                str2 = "";
            }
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
                action = null;
            }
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
            androidx.compose.runtime.State state = FocusInteractionKt.collectIsFocusedAsState(mutableInteractionSource2, composer2, 6);
            androidx.compose.runtime.State state2 = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer2, 6);
            long val;
            if (flag2) {
                composer2.startReplaceGroup(-1377485875);
                long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer2, 6), 0.7F);
                composer2.endReplaceGroup();
                val = color;
            } else if (WebhookEditorPanel.canHandleSnakeMessage(state)) {
                composer2.startReplaceGroup(-1377484152);
                long color2 = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
                val = color2;
            } else if (WebhookEditorPanel.canHandleSnakeMessageFallback(state2)) {
                composer2.startReplaceGroup(-1377482131);
                long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
                val = color3;
            } else {
                composer2.startReplaceGroup(-1377480510);
                long color4 = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
                val = color4;
            }
            androidx.compose.runtime.State state3 = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(val, null, null, null, composer2, 0, 14);
            Modifier modifier2;
            if (flag) {
                modifier2 = ComposeLayout.height(Modifier.Companion, NebulaUiPrimitives.getFACTOR());
            } else {
                modifier2 = Modifier.Companion;
                byte sizeDp = 56;
                modifier2 = ComposeLayout.heightIn(modifier2, ComposeUnits.dp((float) sizeDp), 0.0F, 2);
            }
            item = ComposeGraphics.backgroundDefault(ClipKt.clip(modifier.then(modifier2), NebulaUiPrimitives.getCORNER_SHAPE()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F), null, 2);
            byte sizeDp2 = 1;
            item = ComposeInteraction.hoverable(ComposeGraphics.border((Modifier) item, ComposeUnits.dp((float) sizeDp2), WebhookEditorPanel.resolveTimestampSecondary(state3), NebulaUiPrimitives.getCORNER_SHAPE()), mutableInteractionSource2, false, 2);
            byte sizeDp3 = 10;
            float dpSize = ComposeUnits.dp((float) sizeDp3);
            byte sizeDp4 = 7;
            obj = ComposeLayout.paddingHV((Modifier) item, dpSize, ComposeUnits.dp((float) sizeDp4));
            Alignment alignment = flag ? Alignment.Companion.getCenterStart() : Alignment.Companion.getTopStart();
            byte sizeDp5 = 0;
            boolean matched = false;
            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(alignment, matched);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, (Modifier) obj);
            if (str.length() == 0) {
                composer2.startReplaceGroup(219342003);
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F);
                long sp = TextUnitKt.getSp(13);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str2, null, color5, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index >> 6, 0, 131050);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(219469165);
                composer2.endReplaceGroup();
            }
            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(NebulaTypography.INSTANCE.getBODY_STYLE(), ThemeColors.INSTANCE.onBackground(composer2, 6), TextUnitKt.getSp(13), null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L, null, null, null, 0, 0, null, 16777212, null);
            SolidColor solidColor = KotlinReflectBridge.newSynthetic(SolidColor.class, "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V", ThemeColors.INSTANCE.primary(composer2, 6), null);
            item = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            if (action != null) {
                composer2.startReplaceGroup(-1516926619);
                modifier2 = Modifier.Companion;
                boolean matched2 = (index & 3670016) == 1048576;
                Object cachedValue = composer2.rememberedValue();
                Object item2;
                if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
                    item2 = cachedValue;
                } else {
                    Modifier modifier4 = modifier2;
                    Modifier modifier5 = ((androidx.compose.ui.Modifier)(item));
                    final kotlin.jvm.functions.Function0 captured1 = action;
                    Function1 callback2 = focusState -> WebhookEditorPanel.resolveCallback(captured1, (androidx.compose.ui.focus.FocusState) focusState);
                    item = modifier5;
                    modifier2 = modifier4;
                    composer2.updateRememberedValue(callback2);
                    item2 = callback2;
                }
                Modifier modifier6 = FocusChangedModifierKt.onFocusChanged(modifier2, (Function1) item2);
                composer2.endReplaceGroup();
                modifier2 = modifier6;
            } else {
                composer2.startReplaceGroup(-1516924931);
                composer2.endReplaceGroup();
                modifier2 = Modifier.Companion;
            }
            Modifier modifier7 = ((Modifier) item).then(modifier2);
            BasicTextFieldKt.BasicTextField(str, callback, modifier7, false, false, textStyle, null, null, flag, 0, 0, null, null, mutableInteractionSource2, solidColor, null, composer2, 14 & index | 112 & index | 234881024 & index << 12, 3072, 40664);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final java.lang.String captured2 = str2;
            final androidx.compose.ui.Modifier captured3 = modifier;
            final boolean captured4 = flag;
            final boolean captured5 = flag2;
            final kotlin.jvm.functions.Function0 captured6 = action;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanel(str, callback, captured2, captured3, captured4, captured5, captured6, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }
}
