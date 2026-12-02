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
public final class WebhookEditorPanel {

    public static final Regex MATCH_PATTERN = new Regex("^https://(?:\\w+\\.)?discord(?:app)?\\.com/api/(?:v\\d+/)?webhooks/\\d+/[\\w-]+$");

    public static final long timestamp = ColorKt.Color(4283389020L);

    public static final List items;

    static final void renderPanel(String str, Function1 callback, String str2, Modifier modifier, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx, int defaultFlags) {
        WebhookEditorPanelSections.renderPanel(str, callback, str2, modifier, flag, flag2, action, composer2, idx, defaultFlags);
    }

    public static final Unit renderPanel(String str, Function3 content, int idx, Composer composer, int changed) {
        renderPanelExtra(str, content, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Integer resolveCount(String str) {
        return resolveCountSecondary(str);
    }

    static final void renderPanel(RemoteEventType remoteEventType, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(693926889);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (((idx & 8) == 0 ? composer2.changed(remoteEventType) : composer2.changedInstance(remoteEventType)) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            List list;
            label43: {
                if (remoteEventType != null) {
                    list = remoteEventType.getAllPlaceholders();
                    if (list != null) {
                        break label43;
                    }
                }
                list = RemoteEventRegistry.INSTANCE.getCOMMON_PLACEHOLDERS();
            }
            List list2 = list;
            renderPanelExtra("Placeholders", ComposableLambdaKt.rememberComposableLambda(1180827984, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContent(list2, callback, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanelExtra(remoteEventType, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit renderContent(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer, int idx) {
        return WebhookEditorPanelComponents.renderContent(webhookEditorState, columnScope, composer, idx);
    }

    static final Integer resolveCountSecondary(String str) {
        String trimmed = StringsKt.removePrefix(StringsKt.trim(str).toString(), "#");
        return trimmed.length() != 6 ? null : StringsKt.toIntOrNull(trimmed, 16);
    }

    public static final Unit resolveUiState(MutableState state) {
        updateUiStateSecondary(state, true);
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountName(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEventType(str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountName(WebhookEditorState webhookEditorState) {
        webhookEditorState.startCreatingWebhook();
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(int idx, Function0 action, int index, Composer composer, int changed) {
        renderPanelData(idx, action, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
        return Unit.INSTANCE;
    }

    public static final int resolveCountAlt(int idx) {
        return idx;
    }

    public static final Unit resolveAccountNameSecondary(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedColorHex(str);
        return Unit.INSTANCE;
    }

    static final void renderPanelAlt(EventBinding eventBinding, WebhookEditorState webhookEditorState, Composer composer2, int idx) {
        WebhookEditorPanelSections.renderPanelAlt(eventBinding, webhookEditorState, composer2, idx);
    }

    static final void renderPanelExtra(String str, Function3 content, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1326275863);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(content) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier modifier = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F), null, 2);
            byte sizeDp = 1;
            byte sizeDp2 = 0;
            modifier = ComposeGraphics.border(modifier, ComposeUnits.dp((float) sizeDp), ThemeColors.INSTANCE.divider(composer2, 6), NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE());
            sizeDp = 16;
            sizeDp2 = 0;
            Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float) sizeDp));
            sizeDp2 = 10;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
            byte sizeDp3 = 48;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp3 >> 3 | 112 & sizeDp3 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
            int index2 = 6 | 112 & sizeDp3 >> 6;
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;
            NebulaUiPrimitives.renderSection(str, null, composer2, 14 & index, 2);
            content.invoke(columnScope, composer2, 14 & index2 | 112 & index);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanel(str, content, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveCallback(Function0 action, FocusState focusState) {
        if (focusState.isFocused()) {
            action.invoke();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountName(WebhookEditorState webhookEditorState, int idx, WebhookField webhookField, boolean flag) {
        List list = CollectionsKt.toMutableList(webhookEditorState.getEmbedFields());
        list.set(idx, WebhookField.copyWithDefaults(webhookField, null, null, flag, 3, null));
        webhookEditorState.setEmbedFields(list);
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(List list, Function1 callback, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F);
            long sp = TextUnitKt.getSp(11);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk("Click to insert into the focused field (defaults to Description).", null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24582, 0, 131050);
            Iterable iterable = list;
            for (Object item : iterable) {
                WebhookPlaceholder webhookPlaceholder = (WebhookPlaceholder) item;
                byte sizeDp = 0;
                Object obj = composer.rememberedValue();
                byte sizeDp2 = 0;
                Object item2;
                if (obj == Composer.Companion.getEmpty()) {
                    MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                    composer.updateRememberedValue(mutableInteractionSource);
                    item2 = mutableInteractionSource;
                } else {
                    item2 = obj;
                }
                MutableInteractionSource mutableInteractionSource2 = (MutableInteractionSource) item2;
                androidx.compose.runtime.State state = HoverInteractionKt.collectIsHoveredAsState(mutableInteractionSource2, composer, 6);
                item2 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                sizeDp = 8;
                item2 = ClipKt.clip((Modifier) item2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp)));
                long val;
                if (canHandleSnakeMessageSecondary(state)) {
                    composer.startReplaceGroup(1656531327);
                    long color2 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.06F);
                    composer.endReplaceGroup();
                    val = color2;
                } else {
                    composer.startReplaceGroup(1656532767);
                    long color3 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.03F);
                    composer.endReplaceGroup();
                    val = color3;
                }
                item2 = ComposeGraphics.backgroundDefault((Modifier) item2, val, null, 2);
                MutableInteractionSource mutableInteractionSource3 = mutableInteractionSource2;
                Object item3 = null;
                boolean flag = false;
                Object item4 = null;
                Object item5 = null;
                boolean matched = composer.changed(callback) | composer.changedInstance(webhookPlaceholder);
                sizeDp2 = 0;
                Object cachedValue = composer.rememberedValue();
                Object item6;
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    item6 = cachedValue;
                } else {
                    Object item7 = null;
                    Object item8 = null;
                    boolean matched2 = false;
                    Object item9 = null;
                    Modifier modifier = (Modifier) item2;
                    Function0 action = () -> WebhookEditorPanel.resolveHandler(callback, webhookPlaceholder);
                    item2 = modifier;
                    mutableInteractionSource3 = mutableInteractionSource2;
                    item3 = item9;
                    flag = matched2;
                    item4 = item8;
                    item5 = item7;
                    composer.updateRememberedValue(action);
                    item6 = action;
                }
                item2 = ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable((Modifier) item2, mutableInteractionSource3, (Indication) item3, flag, (String) item4, (Role) item5, (Function0) item6, 28), PointerIcon.Companion.getHand(), false, 2);
                sizeDp = 10;
                float dpSize = ComposeUnits.dp((float) sizeDp);
                sizeDp = 8;
                Modifier modifier2 = ComposeLayout.paddingHV((Modifier) item2, dpSize, ComposeUnits.dp((float) sizeDp));
                androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
                sizeDp2 = 8;
                obj = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp2));
                cachedValue = (androidx.compose.foundation.layout.Arrangement.Horizontal) obj;
                short mask = 432;
                MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy((androidx.compose.foundation.layout.Arrangement.Horizontal) cachedValue, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier2);
                item2 = Modifier.Companion;
                byte sizeDp3 = 4;
                item2 = ComposeGraphics.backgroundDefault(ClipKt.clip((Modifier) item2, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float) sizeDp3))), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.15F), null, 2);
                sizeDp3 = 6;
                float dpSize2 = ComposeUnits.dp((float) sizeDp3);
                sizeDp3 = 2;
                Modifier modifier4 = ComposeLayout.paddingHV((Modifier) item2, dpSize2, ComposeUnits.dp((float) sizeDp3));
                byte sizeDp4 = 0;
                Alignment topStart = Alignment.Companion.getTopStart();
                boolean matched3 = false;
                MeasurePolicy measurePolicy2 = BoxKt.maybeCachedBoxMeasurePolicy(topStart, matched3);
                ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier4);
                String str = "{" + webhookPlaceholder.getKey() + "}";
                TextStyle mono_style = NebulaTypography.INSTANCE.getMONO_STYLE();
                long color4 = ThemeColors.INSTANCE.primary(composer, 6);
                long sp2 = TextUnitKt.getSp(11);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color4, null, sp2, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, mono_style, composer, 24576, 0, 131050);
                composer.endNode();
                String description = webhookPlaceholder.getDescription();
                TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
                long color5 = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.8F);
                long sp3 = TextUnitKt.getSp(12);
                int index = ComposeGraphics.textOverflowEllipsis();
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(description, null, color5, null, sp3, null, null, null, 0L, null, null, 0L, index, false, 1, 0, null, body_style2, composer, 24576, 24960, 110570);
                composer.endNode();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandler(Function1 callback, WebhookPlaceholder webhookPlaceholder) {
        callback.invoke(webhookPlaceholder.getKey());
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(Function0 action, Function0 action2, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ButtonStyleVariant Ghost = ButtonStyleVariant.Ghost;
            NebulaUiPrimitives.renderSection("Cancel", action, null, null, Ghost, false, composer, 24582, 44);
            Ghost = ButtonStyleVariant.Danger;
            NebulaUiPrimitives.renderSection("Delete", action2, null, "trash-2", Ghost, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean isEmbedTimestampEnabled = webhookEditorState.isEmbedTimestampEnabled();
            boolean flag = composer.changedInstance(webhookEditorState);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> (Function1) (boolVal -> WebhookEditorPanel.resolveAccountNameItem(webhookEditorState, ((java.lang.Boolean) boolVal).booleanValue())));
            NebulaUiPrimitives.renderSection(isEmbedTimestampEnabled, (Function1) remembered, null, false, composer, 0, 12);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final void renderPanelSecondary(String str, Function1 callback, Composer composer2, int idx) {
        WebhookEditorPanelComponents.renderPanelSecondary(str, callback, composer2, idx);
    }

    public static final Unit resolveAccountName(WebhookEditorState webhookEditorState, EventBinding eventBinding, MutableState state) {
        webhookEditorState.deleteWebhook(eventBinding);
        updateUiStateSecondary(state, false);
        return Unit.INSTANCE;
    }

    static final void renderPanelEntry(String str, Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1407438502);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(block) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            byte sizeDp = 12;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index, 0, 131048);
            block.invoke(composer2, 14 & index >> 3);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanelItem(str, block, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final float resolveFactor(androidx.compose.runtime.State state) {
        return KotlinReflectBridge.unboxFloat(state.getValue());
    }

    public static final Unit renderPanelExtra(RemoteEventType remoteEventType, Function1 callback, int idx, Composer composer, int changed) {
        renderPanel(remoteEventType, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final boolean canHandleUiState(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final Unit renderPanel(String str, Function1 callback, String str2, Modifier modifier, boolean flag, boolean flag2, Function0 action, int idx, int index, Composer composer, int changed) {
        renderPanel(str, callback, str2, modifier, flag, flag2, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    static final void renderPanel(WebhookEditorState webhookEditorState, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1104307980);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(webhookEditorState) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            renderPanelExtra("Fields (" + webhookEditorState.getEmbedFields().size() + "/25)", ComposableLambdaKt.rememberComposableLambda(-579522253, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContent(webhookEditorState, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 48);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanelItem(webhookEditorState, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveAccountNameAlt(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedFooterText(str);
        return Unit.INSTANCE;
    }

    static final void updateUiState(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final Unit renderContentExtra(RemoteEventType remoteEventType, boolean flag, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String displayName = remoteEventType.getDisplayName();
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long val;
            if (flag) {
                composer.startReplaceGroup(1201792072);
                long color = ThemeColors.INSTANCE.primary(composer, 6);
                composer.endReplaceGroup();
                val = color;
            } else {
                composer.startReplaceGroup(1201793062);
                long color2 = ThemeColors.INSTANCE.onBackground(composer, 6);
                composer.endReplaceGroup();
                val = color2;
            }
            long val2 = val;
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(displayName, null, val2, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final int resolveCountSecondaryAlt(int idx) {
        return idx;
    }

    public static final Unit renderContentAbove(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String text = "Content (above embed)";
            String content = webhookEditorState.getContent();
            boolean flag = composer.changedInstance(webhookEditorState);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text2 = content;
                String text3 = "Content (above embed)";
                Function1 callback = str -> WebhookEditorPanel.resolveAccountNameCached(webhookEditorState, (java.lang.String) str);
                text = text3;
                content = text2;
                composer.updateRememberedValue(callback);
                item = callback;
            }
            item = (Function1) item;
            String text4 = "Optional plain message";
            boolean matched = false;
            boolean matched2 = false;
            flag = composer.changedInstance(webhookEditorState);
            obj = composer.rememberedValue();
            Object item2;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item2 = obj;
            } else {
                boolean matched3 = false;
                boolean matched4 = false;
                String text5 = "Optional plain message";
                Function1 callback2 = (Function1) item;
                String text6 = content;
                String text7 = text;
                Function0 action = () -> WebhookEditorPanel.resolveAccountNameAuxiliary(webhookEditorState);
                text = text7;
                content = text6;
                item = callback2;
                text4 = text5;
                matched = matched4;
                matched2 = matched3;
                composer.updateRememberedValue(action);
                item2 = action;
            }
            renderPanelAlt(text, content, (Function1) item, text4, matched, matched2, (Function0) item2, composer, 27654, 32);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final boolean canHandleSnakeMessage(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit resolveAccountNameFallback(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedThumbnailUrl(str);
        return Unit.INSTANCE;
    }

    static final boolean canHandleSnakeMessageSecondary(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderPanelItem(WebhookEditorState webhookEditorState, int idx, Composer composer, int changed) {
        renderPanel(webhookEditorState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameExtra(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedImageUrl(str);
        return Unit.INSTANCE;
    }

    public static final boolean matchesText(String str) {
        return matchesMatchPattern(str);
    }

    static final void renderPanelAlt(String str, String str2, Function1 callback, String str3, boolean flag, boolean flag2, Function0 action, Composer composer2, int idx, int defaultFlags) {
        composer2 = composer2.startRestartGroup(2074470130);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(str2) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changedInstance(callback) ? 256 : 128;
        }
        if ((defaultFlags & 8) != 0) {
            index |= 3072;
        } else if ((idx & 3072) == 0) {
            index |= composer2.changed(str3) ? 2048 : 1024;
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
            if ((defaultFlags & 8) != 0) {
                str3 = "";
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
            byte sizeDp = 4;
            Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            byte sizeDp2 = 48;
            Modifier Companion = Modifier.Companion;
            Horizontal start = Alignment.Companion.getStart();
            MeasurePolicy measurePolicy = ColumnKt.columnMeasurePolicy(vertical, start, composer2, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer2, 6);
            long sp = TextUnitKt.getSp(12);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer2, 24576 | 14 & index, 0, 131050);
            renderPanel(str2, callback, str3, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), flag, flag2, action, composer2, 3072 | 14 & index >> 3 | 112 & index >> 3 | 896 & index >> 3 | 57344 & index | 458752 & index | 3670016 & index, 0);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final java.lang.String captured7 = str3;
            final boolean captured8 = flag;
            final boolean captured9 = flag2;
            final kotlin.jvm.functions.Function0 captured10 = action;
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanelAlt(str, str2, callback, captured7, captured8, captured9, captured10, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    static final boolean canHandleSnakeMessageAlt(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    static final boolean canHandleSnakeMessageFallback(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit renderContentAlt(EventBinding eventBinding, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderPanelState(eventBinding.getMessage(), resolveEntries(eventBinding.getEventType()), composer, WebhookMessage.COMPOSE_STABILITY);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondary(EventBinding eventBinding, WebhookEditorState webhookEditorState, int idx, Composer composer, int changed) {
        renderPanelAlt(eventBinding, webhookEditorState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondaryAlt(WebhookEditorState webhookEditorState, int idx, Composer composer, int changed) {
        renderPanelSecondary(webhookEditorState, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameEntry(WebhookEditorState webhookEditorState, EventBinding eventBinding) {
        webhookEditorState.startEditingWebhook(eventBinding);
        return Unit.INSTANCE;
    }

    static final void renderPanelSecondaryExtra(String str, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-228419398);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 6;
            androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            short mask = 432;
            Modifier Companion = Modifier.Companion;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, Companion);
            Composer composer4 = composer2;
            composer2.startReplaceGroup(454505866);
            Iterable iterable = items;
            for (Object item : iterable) {
                int index2 = ((Number) item).intValue();
                Integer intVal = resolveCountSecondary(str);
                boolean matched = intVal != null && intVal == index2;
                Modifier Companion2 = Modifier.Companion;
                byte sizeDp2 = 20;
                boolean matched2 = false;
                Modifier modifier2 = ComposeGraphics.backgroundDefault(ClipKt.clip(ComposeLayout.size(Companion2, ComposeUnits.dp((float) sizeDp2)), RoundedCornerShapeKt.getCircleShape()), ColorKt.Color(index2 | 0xFF000000), null, 2);
                sizeDp2 = 2;
                matched2 = false;
                float dpSize = ComposeUnits.dp((float) sizeDp2);
                long val;
                if (matched) {
                    composer4.startReplaceGroup(1516787145);
                    long color = ThemeColors.INSTANCE.onBackground(composer4, 6);
                    composer4.endReplaceGroup();
                    val = color;
                } else {
                    composer4.startReplaceGroup(1516787881);
                    composer4.endReplaceGroup();
                    val = ComposeGraphics.colorTransparent();
                }
                Modifier modifier3 = ComposeGraphics.border(modifier2, dpSize, val, RoundedCornerShapeKt.getCircleShape());
                matched2 = false;
                Object obj = composer4.rememberedValue();
                Object item2;
                if (obj == Composer.Companion.getEmpty()) {
                    Modifier modifier4 = modifier3;
                    MutableInteractionSource mutableInteractionSource = InteractionSourceKt.MutableInteractionSource();
                    modifier3 = modifier4;
                    MutableInteractionSource mutableInteractionSource2 = mutableInteractionSource;
                    composer4.updateRememberedValue(mutableInteractionSource2);
                    item2 = mutableInteractionSource2;
                } else {
                    item2 = obj;
                }
                MutableInteractionSource mutableInteractionSource3 = (MutableInteractionSource) item2;
                Object item3 = null;
                boolean matched3 = false;
                Object item4 = null;
                Object item5 = null;
                matched2 = (index & 112) == 32 | composer2.changed(index2);
                obj = composer4.rememberedValue();
                Object item6;
                if (!matched2 && obj != Composer.Companion.getEmpty()) {
                    item6 = obj;
                } else {
                    Object item7 = null;
                    Object item8 = null;
                    boolean matched4 = false;
                    Object item9 = null;
                    MutableInteractionSource mutableInteractionSource4 = mutableInteractionSource3;
                    Modifier modifier5 = modifier3;
                    Function0 action = () -> WebhookEditorPanel.resolveHandlerAlt(callback, index2);
                    modifier3 = modifier5;
                    mutableInteractionSource3 = mutableInteractionSource4;
                    item3 = item9;
                    matched3 = matched4;
                    item4 = item8;
                    item5 = item7;
                    composer4.updateRememberedValue(action);
                    item6 = action;
                }
                BoxKt.Box(ComposeInteraction.pointerHoverIcon(ComposeInteraction.clickable(modifier3, mutableInteractionSource3, (Indication) item3, matched3, (String) item4, (Role) item5, (Function0) item6, 28), PointerIcon.Companion.getHand(), false, 2), composer4, 0);
            }
            composer4.endReplaceGroup();
            Modifier Companion3 = Modifier.Companion;
            byte sizeDp3 = 96;
            renderPanel(str, callback, "#5865F2", ComposeLayout.width(Companion3, ComposeUnits.dp((float) sizeDp3)), false, false, null, composer4, 3456 | 14 & index | 112 & index, 112);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanelSecondaryAlt(str, callback, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final List getItems() {
        return items;
    }

    public static final Unit resolveAccountNameSecondary(WebhookEditorState webhookEditorState) {
        webhookEditorState.startCreatingWebhook();
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameAlt(WebhookEditorState webhookEditorState) {
        webhookEditorState.cancelEditing();
        return Unit.INSTANCE;
    }

    static final void renderPanel(String str, String str2, Function0 action, Function0 action2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1714224819);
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
        if ((idx & 3072) == 0) {
            index |= composer2.changedInstance(action2) ? 2048 : 1024;
        }
        if (composer2.shouldExecute((index & 1171) != 1170, index & 1)) {
            short mask = 380;
            NebulaUiPrimitives.renderSection(str, action, null, null, ComposeUnits.dp((float) mask), false, ComposableLambdaKt.rememberComposableLambda(672433263, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> WebhookEditorPanel.renderContentAlt(action, action2, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(-1583001576, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContentItem(str2, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 14180352 | 14 & index | 112 & index >> 3, 44);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanelAlt(str, str2, action, action2, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveAccountNameAuxiliary(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedTitle(str);
        return Unit.INSTANCE;
    }

    public static final void renderPanelAlt(EventBinding eventBinding, boolean flag, Function0 action, Function0 action2, Composer composer, int idx) {
        renderPanelSecondary(eventBinding, flag, action, action2, composer, idx);
    }

    public static final Unit renderPanelEntry(String str, Function1 callback, int idx, Composer composer, int changed) {
        renderPanelSecondary(str, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(Function0 action, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            NebulaUiPrimitives.renderSection("New webhook", action, null, "plus", Primary, false, composer, 27654, 36);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Object resolveEventBinding(EventBinding eventBinding) {
        return eventBinding.getId();
    }

    public static final Unit resolveAccountNameAlt(WebhookEditorState webhookEditorState, int idx, WebhookField webhookField, String str) {
        List list = CollectionsKt.toMutableList(webhookEditorState.getEmbedFields());
        list.set(idx, WebhookField.copyWithDefaults(webhookField, str, null, false, 6, null));
        webhookEditorState.setEmbedFields(list);
        return Unit.INSTANCE;
    }

    public static final void renderContent(Composer composer2, int idx) {
        WebhookEditorPanelSections.renderContent(composer2, idx);
    }

    public static final Unit resolveAccountNameExtended(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedDescription(str);
        return Unit.INSTANCE;
    }

    public static final Unit removeAccountName(WebhookEditorState webhookEditorState, int idx) {
        List list = CollectionsKt.toMutableList(webhookEditorState.getEmbedFields());
        list.remove(idx);
        webhookEditorState.setEmbedFields(list);
        return Unit.INSTANCE;
    }

    public static final Unit renderWebhookUrl(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String text = "Webhook URL";
            String webhookUrl = webhookEditorState.getWebhookUrl();
            boolean flag = composer.changedInstance(webhookEditorState);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text2 = webhookUrl;
                String text3 = "Webhook URL";
                Function1 callback = str -> WebhookEditorPanel.resolveAccountNamePending(webhookEditorState, (java.lang.String) str);
                text = text3;
                webhookUrl = text2;
                composer.updateRememberedValue(callback);
                item = callback;
            }
            renderPanelAlt(text, webhookUrl, (Function1) item, "https://discord.com/api/webhooks/...", false, !StringsKt.isBlank(webhookEditorState.getWebhookUrl()) && !matchesMatchPattern(webhookEditorState.getWebhookUrl()), null, composer, 3078, 80);
            text = "Override Username";
            webhookUrl = webhookEditorState.getAvatarUrl();
            flag = composer.changedInstance(webhookEditorState);
            obj = composer.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text4 = webhookUrl;
                String text5 = "Override Username";
                Function1 callback2 = str -> WebhookEditorPanel.resolveAccountNamePrevious(webhookEditorState, (java.lang.String) str);
                text = text5;
                webhookUrl = text4;
                composer.updateRememberedValue(callback2);
                item = callback2;
            }
            renderPanelAlt(text, webhookUrl, (Function1) item, "Optional", false, false, null, composer, 3078, 112);
            text = "Override Avatar URL";
            webhookUrl = webhookEditorState.getUsername();
            flag = composer.changedInstance(webhookEditorState);
            obj = composer.rememberedValue();
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text6 = webhookUrl;
                String text7 = "Override Avatar URL";
                Function1 callback3 = str -> WebhookEditorPanel.resolveAccountNameDeferred(webhookEditorState, (java.lang.String) str);
                text = text7;
                webhookUrl = text6;
                composer.updateRememberedValue(callback3);
                item = callback3;
            }
            renderPanelAlt(text, webhookUrl, (Function1) item, "Optional", false, false, null, composer, 3078, 112);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondary(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderPanelState(webhookEditorState.buildWebhookMessage(), resolveEntries(webhookEditorState.getEventType()), composer, WebhookMessage.COMPOSE_STABILITY);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveItems(List list, WebhookEditorState webhookEditorState, LazyListScope lazyListScope) {
        Function1 callback = eventBinding -> WebhookEditorPanel.resolveEventBinding((EventBinding) eventBinding);
        Function1 callback2 = WebhookEditorPanel.ExtraActionCallback.INSTANCE;
        lazyListScope.items(list.size(), callback != null ? new WebhookEditorPanel.FallbackActionCallback(callback, list) : null, new WebhookEditorPanel.SecondaryActionCallback(callback2, list), (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new WebhookEditorPanel.ActionCallback(list, webhookEditorState)))));
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameFallback(WebhookEditorState webhookEditorState) {
        webhookEditorState.setFocusedPlaceholderTarget(WebhookFieldSection.AUTHOR);
        return Unit.INSTANCE;
    }

    static final long resolveTimestamp(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final Unit renderContentEntry(WebhookEditorState webhookEditorState, RowScope rowScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ButtonStyleVariant Primary = ButtonStyleVariant.Primary;
            String str = "New webhook";
            boolean flag = composer.changedInstance(webhookEditorState);
            Object obj = composer.rememberedValue();
            Object item;
            if (!flag && obj != Composer.Companion.getEmpty()) {
                item = obj;
            } else {
                String text = "New webhook";
                item = ((kotlin.jvm.functions.Function0) () -> WebhookEditorPanel.resolveAccountNameSecondary(webhookEditorState));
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

    public static final Unit renderPanelAlt(String str, String str2, Function1 callback, String str3, boolean flag, boolean flag2, Function0 action, int idx, int index, Composer composer, int changed) {
        renderPanelAlt(str, str2, callback, str3, flag, flag2, action, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
        return Unit.INSTANCE;
    }

    public static final Unit renderEventType(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            renderPanelEntry("Event Type", ComposableLambdaKt.rememberComposableLambda(-1419389897, true, ((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderContentExtra(webhookEditorState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
            renderPanelEntry("Enabled", ComposableLambdaKt.rememberComposableLambda(1319910240, true, ((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderContentAlt(webhookEditorState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameDeferred(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setUsername(str);
        return Unit.INSTANCE;
    }

    static final void renderPanelData(int idx, Function0 action, Composer composer2, int changed) {
        composer2 = composer2.startRestartGroup(774335195);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (composer2.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            index |= composer2.changedInstance(action) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            NebulaUiPrimitives.renderSectionExtra(null, ComposableLambdaKt.rememberComposableLambda(-1222512490, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> WebhookEditorPanel.renderWebhook(idx, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), ComposableLambdaKt.rememberComposableLambda(1262551221, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> WebhookEditorPanel.renderContentExtra(action, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 432, 1);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> WebhookEditorPanel.renderPanelAlt(idx, action, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final Unit resolveAccountNameExtra(WebhookEditorState webhookEditorState) {
        webhookEditorState.setFocusedPlaceholderTarget(WebhookFieldSection.DESCRIPTION);
        return Unit.INSTANCE;
    }

    static final void renderPanelSecondary(WebhookEditorState webhookEditorState, Composer composer2, int idx) {
        WebhookEditorPanelSections.renderPanelSecondary(webhookEditorState, composer2, idx);
    }

    public static final Unit resolveAccountNamePending(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setWebhookUrl(str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameCached(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setContent(str);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentItem(String str, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            long sp = TextUnitKt.getSp(13);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, body_style, composer, 24576, 0, 131050);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContent(List list, String str, Function1 callback, MutableState state, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            Iterable iterable = list;
            for (Object item : iterable) {
                RemoteEventType remoteEventType = (RemoteEventType) item;
                boolean flag = Objects.equals(remoteEventType.getId(), str);
                boolean matched = composer2.changed(callback) | composer2.changedInstance(remoteEventType);
                Object remembered = ComposeStateUtils.remember(composer2, matched, () -> (Function0) (() -> WebhookEditorPanel.resolveHandler(callback, remoteEventType, state)));
                NebulaDropdownMenu.renderSection((Function0) remembered, null, flag, null, ComposableLambdaKt.rememberComposableLambda(-61319205, true, ((kotlin.jvm.functions.Function3) (rowScope, composer, number) -> WebhookEditorPanel.renderContentExtra(remoteEventType, flag, (androidx.compose.foundation.layout.RowScope) rowScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 24576, 10);
            }
        } else {
            composer2.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandlerAlt(Function1 callback, int idx) {
        callback.invoke(resolveTextSecondary(idx));
        return Unit.INSTANCE;
    }

    static final void renderPanelState(WebhookMessage webhookMessage, Map map, Composer composer2, int idx) {
        WebhookEditorPanelSections.renderPanelState(webhookMessage, map, composer2, idx);
    }

    static {
        Integer[] intVals = new Integer[] { 5793266, 5763719, 16705372, 15418782, 15548997, 15429383, 10181046, 1752220 };
        items = CollectionsKt.listOf(intVals);
    }

    public static final Unit resolveAccountNameItem(WebhookEditorState webhookEditorState, boolean flag) {
        webhookEditorState.setEmbedTimestampEnabled(flag);
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameAuxiliary(WebhookEditorState webhookEditorState) {
        webhookEditorState.setFocusedPlaceholderTarget(WebhookFieldSection.CONTENT);
        return Unit.INSTANCE;
    }

    public static final String resolveText(Integer intVal) {
        return resolveTextSecondary(intVal);
    }

    public static final Unit resolveUiStateSecondary(MutableState state) {
        updateUiStateSecondary(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameExtended(WebhookEditorState webhookEditorState) {
        webhookEditorState.sendTestWebhook();
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameDeferred(WebhookEditorState webhookEditorState) {
        webhookEditorState.setEmbedFields(CollectionsKt.plus(webhookEditorState.getEmbedFields(), new WebhookField(null, null, false, 7, null)));
        return Unit.INSTANCE;
    }

    static final WebhookEditorState renderPanel(Composer composer, int idx) {
        boolean flag = false;
        Object remembered = ComposeStateUtils.remember(composer, () -> new WebhookEditorState());
        WebhookEditorState webhookEditorState2 = (WebhookEditorState) remembered;
        remembered = Unit.INSTANCE;
        flag = composer.changedInstance(webhookEditorState2);
        Object remembered2 = ComposeStateUtils.remember(composer, flag, () -> new WebhookEditorPanel.AsyncTask(webhookEditorState2, null));
        EffectsKt.LaunchedEffect(remembered, (Function2) remembered2, composer, 6);
        return webhookEditorState2;
    }

    public static final Unit renderContentSecondary(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean isEmbedShowScreenshot = webhookEditorState.isEmbedShowScreenshot();
            boolean flag = composer.changedInstance(webhookEditorState);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> (Function1) (boolVal -> WebhookEditorPanel.resolveAccountNameAltAlt(webhookEditorState, ((java.lang.Boolean) boolVal).booleanValue())));
            NebulaUiPrimitives.renderSection(isEmbedShowScreenshot, (Function1) remembered, null, false, composer, 0, 12);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameLatest(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setEmbedAuthorName(str);
        return Unit.INSTANCE;
    }

    public static final Unit resolveHandler(Function1 callback, RemoteEventType remoteEventType, MutableState state) {
        callback.invoke(remoteEventType.getId());
        updateUiState(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelItem(String str, Function2 block, int idx, Composer composer, int changed) {
        renderPanelEntry(str, block, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            boolean isEnabled = webhookEditorState.isEnabled();
            boolean flag = composer.changedInstance(webhookEditorState);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> (Function1) (boolVal -> WebhookEditorPanel.resolveAccountNameSecondaryAlt(webhookEditorState, ((java.lang.Boolean) boolVal).booleanValue())));
            NebulaUiPrimitives.renderSection(isEnabled, (Function1) remembered, null, false, composer, 0, 12);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelSecondaryAlt(String str, Function1 callback, int idx, Composer composer, int changed) {
        renderPanelSecondaryExtra(str, callback, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNamePending(WebhookEditorState webhookEditorState) {
        webhookEditorState.cancelEditing();
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameSecondary(WebhookEditorState webhookEditorState, int idx, WebhookField webhookField, String str) {
        List list = CollectionsKt.toMutableList(webhookEditorState.getEmbedFields());
        list.set(idx, WebhookField.copyWithDefaults(webhookField, null, str, false, 5, null));
        webhookEditorState.setEmbedFields(list);
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameCached(WebhookEditorState webhookEditorState) {
        webhookEditorState.setSelectedWebhookId(null);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanel(EventBinding eventBinding, boolean flag, Function0 action, Function0 action2, int idx, Composer composer, int changed) {
        renderPanelSecondary(eventBinding, flag, action, action2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameSecondaryAlt(WebhookEditorState webhookEditorState, boolean flag) {
        webhookEditorState.setEnabled(flag);
        return Unit.INSTANCE;
    }

    static final boolean canHandleUiStateSecondary(MutableState state) {
        androidx.compose.runtime.State state2 = state;
        return (Boolean) state2.getValue();
    }

    public static final Unit resolveAccountNameLatest(WebhookEditorState webhookEditorState) {
        webhookEditorState.setFocusedPlaceholderTarget(WebhookFieldSection.TITLE);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateAlt(MutableState state) {
        updateUiState(state, !canHandleUiState(state));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentFallback(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String embedColorHex = webhookEditorState.getEmbedColorHex();
            boolean flag = composer.changedInstance(webhookEditorState);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> ((kotlin.jvm.functions.Function1) str -> WebhookEditorPanel.resolveAccountNameSecondary(webhookEditorState, (java.lang.String) str)));
            renderPanelSecondaryExtra(embedColorHex, (Function1) remembered, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNamePrevious(WebhookEditorState webhookEditorState) {
        webhookEditorState.setFocusedPlaceholderTarget(WebhookFieldSection.FOOTER);
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(String str, String str2, Function0 action, Function0 action2, int idx, Composer composer, int changed) {
        renderPanel(str, str2, action, action2, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static final boolean matchesMatchPattern(String str) {
        return MATCH_PATTERN.matches(StringsKt.trim(str).toString());
    }

    public static final Unit resolveAccountNamePrevious(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.setAvatarUrl(str);
        return Unit.INSTANCE;
    }

    static final boolean canHandleSnakeMessageExtra(androidx.compose.runtime.State state) {
        return (Boolean) state.getValue();
    }

    public static final Unit resolveCallbackAlt(Function0 action, boolean flag) {
        action.invoke();
        return Unit.INSTANCE;
    }

    public static final Unit renderContentSecondaryAlt(EventBinding eventBinding, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            CharSequence webhookUrl = eventBinding.getWebhookUrl();
            Object obj;
            if (StringsKt.isBlank(webhookUrl)) {
                obj = "(none)";
            } else {
                obj = webhookUrl;
            }
            String str = (String) obj;
            TextStyle mono_style = NebulaTypography.INSTANCE.getMONO_STYLE();
            long color = ThemeColors.INSTANCE.onSurface(composer, 6);
            long sp = TextUnitKt.getSp(11);
            int index = ComposeGraphics.textOverflowEllipsis();
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(str, null, color, null, sp, null, null, null, 0L, null, null, 0L, index, false, 2, 0, null, mono_style, composer, 24576, 24960, 110570);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final void updateUiStateSecondary(MutableState state, boolean flag) {
        Boolean boolVal = flag;
        state.setValue(boolVal);
    }

    public static final Unit renderContentData(WebhookEditorState webhookEditorState, AnimatedVisibilityScope animatedVisibilityScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            byte sizeDp = 0;
            Modifier Companion = Modifier.Companion;
            androidx.compose.foundation.layout.Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            androidx.compose.ui.Alignment.Vertical top = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, top, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, Companion);
            Modifier modifier2 = ComposeLayout.fillMaxHeight(Modifier.Companion, 0.0F, 1);
            byte sizeDp2 = 1;
            BoxKt.Box(ComposeGraphics.backgroundDefault(ComposeLayout.width(modifier2, ComposeUnits.dp((float) sizeDp2)), ThemeColors.INSTANCE.divider(composer, 6), null, 2), composer, 0);
            if (webhookEditorState.isEditing()) {
                composer.startReplaceGroup(-2063653325);
                renderPanelSecondary(webhookEditorState, composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-2063534223);
                EventBinding selectedWebhook = webhookEditorState.getSelectedWebhook();
                if (selectedWebhook == null) {
                    composer.startReplaceGroup(-2063534224);
                    composer.endReplaceGroup();
                    modifier2 = null;
                } else {
                    composer.startReplaceGroup(-2063534223);
                    renderPanelAlt(selectedWebhook, webhookEditorState, composer, EventBinding.count);
                    composer.endReplaceGroup();
                }
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveSnakeMessage(androidx.compose.runtime.State state, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setRotationZ(resolveFactor(state));
        return Unit.INSTANCE;
    }

    static final String resolveText() {
        Object obj;
        try {
            obj = KotlinResultUtils.of(MinecraftAccessor.getInstance().getUser().getName());
        } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
        }
        String str = "Player";
        return (String) (KotlinResultUtils.isFailure(obj) ? str : obj);
    }

    static final Map resolveEntries(String str) {
        RemoteEventType remoteEventType = RemoteEventRegistry.INSTANCE.findById(str);
        if (remoteEventType != null) {
            Map map = remoteEventType.buildSamplePayload(resolveText());
            if (map != null) {
                return map;
            }
        }
        Pair[] pairs = new Pair[] { TuplesKt.to("accountName", resolveText()), TuplesKt.to("eventType", RemoteEventRegistry.INSTANCE.getDisplayName(str)) };
        return MapsKt.mapOf(pairs);
    }

    public static final Unit renderPanelData(WebhookMessage webhookMessage, Map map, int idx, Composer composer, int changed) {
        renderPanelState(webhookMessage, map, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderTitle(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer2, int idx) {
        return WebhookEditorPanelSections.renderTitle(webhookEditorState, columnScope, composer2, idx);
    }

    public static final Unit resolveAccountNameNext(WebhookEditorState webhookEditorState) {
        webhookEditorState.saveWebhook();
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameAltAlt(WebhookEditorState webhookEditorState, boolean flag) {
        webhookEditorState.setEmbedShowScreenshot(flag);
        return Unit.INSTANCE;
    }

    public static final Unit resolveUiStateFallback(MutableState state) {
        updateUiState(state, false);
        return Unit.INSTANCE;
    }

    public static final Unit renderContentExtra(WebhookEditorState webhookEditorState, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            String eventType = webhookEditorState.getEventType();
            boolean flag = composer.changedInstance(webhookEditorState);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> ((kotlin.jvm.functions.Function1) str -> WebhookEditorPanel.resolveAccountName(webhookEditorState, (java.lang.String) str)));
            renderPanelSecondary(eventType, (Function1) remembered, composer, 0);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderPanelAlt(int idx, Composer composer, int changed) {
        renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit resolveAccountNameSecondaryExtra(WebhookEditorState webhookEditorState, EventBinding eventBinding) {
        webhookEditorState.duplicateWebhook(eventBinding);
        return Unit.INSTANCE;
    }

    static final String resolveTextSecondary(Integer intVal) {
        if (intVal != null) {
            int idx = intVal.intValue();
            String str = "#%06X";
            Object[] objs = new Object[] { idx & 16777215 };
            String formatted = String.format(str, objs);
            if (formatted != null) {
                return formatted;
            }
        }
        return "";
    }

    public static final Unit renderWebhook(int idx, RowScope rowScope, Composer composer, int changed) {
        if (composer.shouldExecute((changed & 17) != 16, changed & 1)) {
            NebulaUiPrimitives.renderSectionAlt(idx, "webhook", null, composer, 48, 4);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    static final long resolveTimestampSecondary(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final String resolveTextSecondary() {
        return resolveText();
    }

    public static final Unit resolveAccountNameNext(WebhookEditorState webhookEditorState, String str) {
        webhookEditorState.insertPlaceholder(str);
        return Unit.INSTANCE;
    }

    static final void renderPanelSecondary(EventBinding eventBinding, boolean flag, Function0 action, Function0 action2, Composer composer2, int idx) {
        WebhookEditorPanelSections.renderPanelSecondary(eventBinding, flag, action, action2, composer2, idx);
    }

    static final long resolveTimestampAlt(androidx.compose.runtime.State state) {
        return ComposeGraphics.colorUnbox((Color) state.getValue());
    }

    public static final class ActionCallback implements Function4 {

        public final List items;

        public final WebhookEditorState accountName;

        public ActionCallback(List items2, WebhookEditorState accountName2) {
            this.items = items2;
            this.accountName = accountName2;
        }

        @Composable
        public final void renderCnLazy(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(802480018, index, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
                }
                Object obj = this.items.get(idx);
                int index2 = 14 & index;
                EventBinding eventBinding = (EventBinding) obj;
                composer.startReplaceGroup(831930122);
                EventBinding eventBinding2 = eventBinding;
                boolean flag = Objects.equals(this.accountName.getSelectedWebhookId(), eventBinding.getId());
                boolean matched = composer.changedInstance(this.accountName) | ((index2 & 112 ^ 48) > 32 && composer.changedInstance(eventBinding) || (index2 & 48) == 32);
                Object cachedValue = composer.rememberedValue();
                Object item;
                if (!matched && cachedValue != Composer.Companion.getEmpty()) {
                    item = cachedValue;
                } else {
                    boolean matched2 = flag;
                    Function0 auxiliaryActionCallback = new WebhookEditorPanel.AuxiliaryActionCallback(this.accountName, eventBinding);
                    eventBinding2 = eventBinding;
                    flag = matched2;
                    composer.updateRememberedValue(auxiliaryActionCallback);
                    item = auxiliaryActionCallback;
                }
                item = (Function0) item;
                matched = composer.changedInstance(this.accountName) | ((index2 & 112 ^ 48) > 32 && composer.changedInstance(eventBinding) || (index2 & 48) == 32);
                Object remembered = ComposeStateUtils.remember(composer, matched, () -> new WebhookEditorPanel.AltActionCallback(this.accountName, eventBinding));
                WebhookEditorPanel.renderPanelAlt(eventBinding2, flag, (Function0) item, (Function0) remembered, composer, EventBinding.count | 14 & index2 >> 3);
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            this.renderCnLazy((LazyItemScope) obj, ((Number) obj2).intValue(), (Composer) obj3, ((Number) obj4).intValue());
            return Unit.INSTANCE;
        }
    }

    public static final class SecondaryActionCallback implements Function1 {

        public final Function1 handler;

        public final List items;

        public SecondaryActionCallback(Function1 handler2, List items2) {
            this.handler = handler2;
            this.items = items2;
        }

        public final Object resolveHandler(int idx) {
            return this.handler.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveHandler(((Number) obj).intValue());
        }
    }

    public static final class AltActionCallback implements Function0 {

        public final WebhookEditorState accountName;

        public final EventBinding eventBinding;

        public AltActionCallback(WebhookEditorState accountName2, EventBinding eventBinding2) {
            this.accountName = accountName2;
            this.eventBinding = eventBinding2;
        }

        public final void updateAccountName() {
            this.accountName.toggleWebhookEnabled(this.eventBinding);
        }

        @Override
        public Object invoke() {
            this.updateAccountName();
            return Unit.INSTANCE;
        }
    }

    public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {

        public int label;

        public final WebhookEditorState accountName;

        // $VF: Irreducible bytecode was duplicated to produce valid code
        @Override
        public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch(this.label) {
                case 0:
                    ResultKt.throwOnFailure(obj);
                    break;
                case 1:
                    ResultKt.throwOnFailure(obj);
                    if (!this.accountName.isEditing()) {
                        this.accountName.refreshWebhooks();
                    }
                    break;
                default:
                    throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
            while (true) {
                Continuation continuation = this;
                this.label = 1;
                if (DelayKt.delay(500L, continuation) == coroutineSuspended) {
                    return coroutineSuspended;
                }
                if (!this.accountName.isEditing()) {
                    this.accountName.refreshWebhooks();
                }
            }
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((CoroutineScope) obj, (Continuation) obj2);
        }

        public AsyncTask(WebhookEditorState accountName2, Continuation continuation) {
            super(2, continuation);
            this.accountName = accountName2;
        }

        @Override
        public final Continuation create(Object obj, Continuation continuation) {
            return new WebhookEditorPanel.AsyncTask(this.accountName, continuation);
        }

        public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((WebhookEditorPanel.AsyncTask) this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
        }
    }

    public static final class FallbackActionCallback implements Function1 {

        public final Function1 handler;

        public final List items;

        public FallbackActionCallback(Function1 handler2, List items2) {
            this.handler = handler2;
            this.items = items2;
        }

        public final Object resolveHandler(int idx) {
            return this.handler.invoke(this.items.get(idx));
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveHandler(((Number) obj).intValue());
        }
    }

    public static final class ExtraActionCallback implements Function1 {

        public static final WebhookEditorPanel.ExtraActionCallback INSTANCE = new WebhookEditorPanel.ExtraActionCallback();

        public final Void resolveEmpty(Object obj) {
            return null;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveEmpty(obj);
        }
    }

    public static final class AuxiliaryActionCallback implements Function0 {

        public final WebhookEditorState accountName;

        public final EventBinding eventBinding;

        public AuxiliaryActionCallback(WebhookEditorState accountName2, EventBinding eventBinding2) {
            this.accountName = accountName2;
            this.eventBinding = eventBinding2;
        }

        public final void updateAccountName() {
            this.accountName.setSelectedWebhookId(this.eventBinding.getId());
        }

        @Override
        public Object invoke() {
            this.updateAccountName();
            return Unit.INSTANCE;
        }
    }
}
