package zip.nebula.client.ui.screen.settings;

import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.ExitTransition;
import androidx.compose.foundation.interaction.FocusInteractionKt;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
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
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.LazyListStateKt;
import androidx.compose.foundation.text.BasicTextFieldKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.focus.FocusChangedModifierKt;
import androidx.compose.ui.focus.FocusState;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.SolidColor;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.config.EventBinding;
import zip.nebula.client.network.dto.feature.WebhookEmbed;
import zip.nebula.client.network.dto.feature.WebhookMessage;
import zip.nebula.client.network.telemetry.RemoteEventRegistry;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.runtime.GuiNavigationLocals;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.webhook.WebhookEditorFormUi;
import zip.nebula.client.ui.screen.settings.webhook.WebhookPreviewUi;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

/** Extracted helper routines for {@link WebhookEditorPanel}. */
final class WebhookEditorPanelSections {
    private WebhookEditorPanelSections() {
    }

    private static int dirtyBit(Composer composer, int idx, int unstableMask, Object value, int trueBit, int falseBit) {
        boolean changed = (idx & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    private static Color resolveEmbedColorOrNull(EventBinding eventBinding) {
        WebhookEmbed embed = eventBinding.getMessage().getEmbed();
        if (embed == null) {
            return null;
        }
        Integer color = embed.getColor();
        if (color == null) {
            return null;
        }
        return ComposeGraphics.colorBox(ColorKt.Color(color.intValue() | 0xFF000000));
    }

    private static String resolveBindingSummary(EventBinding eventBinding) {
        WebhookEmbed embed = eventBinding.getMessage().getEmbed();
        if (embed != null) {
            String title = embed.getTitle();
            if (title != null && !StringsKt.isBlank(title)) {
                return title;
            }
        }
        String content = eventBinding.getMessage().getContent();
        if (!StringsKt.isBlank(content)) {
            return content;
        }
        return "(empty message)";
    }

    static void renderPanelAlt(EventBinding eventBinding, WebhookEditorState webhookEditorState, Composer composer2, int idx) {
        WebhookPreviewUi.renderInspectorDrawer(eventBinding, webhookEditorState, composer2, idx);
    }

    static Unit renderTitle(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer2, int idx) {
        return WebhookEditorFormUi.renderEmbedFieldsSection(webhookEditorState, columnScope, composer2, idx);
    }

    static void renderPanelState(WebhookMessage webhookMessage, Map map, Composer composer2, int idx) {
        WebhookPreviewUi.renderMessagePreview(webhookMessage, map, composer2, idx);
    }

    static void renderPanelSecondary(WebhookEditorState webhookEditorState, Composer composer2, int idx) {
        WebhookEditorFormUi.renderEditorDrawer(webhookEditorState, composer2, idx);
    }

    static void renderPanelSecondary(EventBinding eventBinding, boolean flag, Function0 action, Function0 action2, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1299844215);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, eventBinding, 4, 2);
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
            Object rememberedSource = composer2.rememberedValue();
            MutableInteractionSource interactionSource;
            if (rememberedSource == Composer.Companion.getEmpty()) {
                interactionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(interactionSource);
            } else {
                interactionSource = (MutableInteractionSource) rememberedSource;
            }
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            Color embedColorObj = resolveEmbedColorOrNull(eventBinding);
            long accentColor;
            if (embedColorObj == null) {
                composer2.startReplaceGroup(-685181500);
                accentColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-685184135);
                composer2.endReplaceGroup();
                accentColor = ComposeGraphics.colorUnbox(embedColorObj);
            }

            long targetBorderColor;
            if (flag) {
                composer2.startReplaceGroup(-685177916);
                targetBorderColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if (WebhookEditorPanel.canHandleSnakeMessageAlt(hoveredState)) {
                composer2.startReplaceGroup(-685175895);
                targetBorderColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-685174274);
                targetBorderColor = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State animatedBorderState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                targetBorderColor, ComposeInteraction.tween(200, 0, null, 6), null, null, composer2, 48, 12
            );

            Modifier cardModifier = ComposeInteraction.pointerHoverIcon(
                ComposeInteraction.clickable(
                    ComposeGraphics.border(
                        ComposeGraphics.backgroundDefault(
                            ClipKt.clip(
                                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                ComposeGraphics.roundedCornerShape(ComposeUnits.dp(12.0F))
                            ),
                            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.background(composer2, 6), 0.5F),
                            null,
                            2
                        ),
                        ComposeUnits.dp(1.0F),
                        WebhookEditorPanel.resolveTimestampAlt(animatedBorderState),
                        ComposeGraphics.roundedCornerShape(ComposeUnits.dp(12.0F))
                    ),
                    interactionSource,
                    null,
                    false,
                    null,
                    null,
                    action,
                    28
                ),
                PointerIcon.Companion.getHand(),
                false,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                cardModifier
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer2, 0),
                IntrinsicKt.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), IntrinsicSize.Min)
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;

            Modifier barModifier = ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), 0.0F, 1);
            long barColor;
            if (eventBinding.isEnabled()) {
                composer2.startReplaceGroup(1718600563);
                composer2.endReplaceGroup();
                barColor = accentColor;
            } else {
                composer2.startReplaceGroup(1718601791);
                barColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.3F);
                composer2.endReplaceGroup();
            }
            BoxKt.Box(ComposeGraphics.backgroundDefault(barModifier, barColor, null, 2), composer2, 0);

            Modifier contentColModifier = ComposeLayout.paddingAll(
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                ComposeUnits.dp(16.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getStart(), composer2, 6),
                contentColModifier
            );

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                Modifier.Companion
            );
            RowScope topRowScope = RowScopeInstance.INSTANCE;
            String displayName = RemoteEventRegistry.INSTANCE.getDisplayName(eventBinding.getEventType());
            long titleColor;
            if (eventBinding.isEnabled()) {
                composer2.startReplaceGroup(-661601474);
                titleColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-661600544);
                titleColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                displayName,
                ComposeLayout.rowWeight(topRowScope, Modifier.Companion, 1.0F, false, 2),
                titleColor,
                null,
                TextUnitKt.getSp(15),
                null, null, null, 0L, null, null, 0L,
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(),
                composer2,
                24576,
                24960,
                110568
            );
            boolean toggleChanged = (index & 7168) == 2048;
            Function1 toggleCb = (Function1) ComposeStateUtils.remember(
                composer2,
                toggleChanged,
                () -> (Function1) (boolVal -> WebhookEditorPanel.resolveCallbackAlt(action2, ((Boolean) boolVal).booleanValue()))
            );
            NebulaUiPrimitives.renderSection(eventBinding.isEnabled(), toggleCb, null, false, composer2, 0, 12);
            composer2.endNode();

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                Modifier.Companion
            );
            Painter earthIcon = ComposeImageResources.rememberIconPainter("earth", composer2, 6);
            ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                earthIcon,
                null,
                ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(12.0F)),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F),
                composer2,
                432 | Painter.$stable,
                0
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                resolveBindingSummary(eventBinding),
                null,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.7F),
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null, 0L,
                ComposeGraphics.textOverflowEllipsis(),
                false, 1, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2,
                24576,
                24960,
                110570
            );
            composer2.endNode();

            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanel(
                    eventBinding, flag, action, action2, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    static void renderContent(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(2131289833);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            WebhookEditorState webhookEditorState = WebhookEditorPanel.renderPanel(composer2, 0);
            String searchQuery = (String) composer2.consume(GuiNavigationLocals.getLOCAL_SEARCH_QUERY());
            List webhooks = webhookEditorState.getWebhooks();
            boolean filterChanged = composer2.changed(webhooks) | composer2.changed(searchQuery);
            Object cachedFiltered = composer2.rememberedValue();
            List filteredList;
            if (!filterChanged && cachedFiltered != Composer.Companion.getEmpty()) {
                filteredList = (List) cachedFiltered;
            } else {
                List result = new ArrayList();
                for (Object item : webhookEditorState.getWebhooks()) {
                    EventBinding eventBinding = (EventBinding) item;
                    String displayName = RemoteEventRegistry.INSTANCE.getDisplayName(eventBinding.getEventType());
                    if (searchQuery.length() == 0 || StringsKt.contains(displayName, searchQuery, true)) {
                        result.add(item);
                    }
                }
                composer2.updateRememberedValue(result);
                filteredList = result;
            }

            Modifier rootModifier = ComposeGraphics.backgroundDefault(
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                ThemeColors.INSTANCE.surface(composer2, 6),
                null,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                rootModifier
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer2, 0),
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
            );
            RowScope rowScope2 = RowScopeInstance.INSTANCE;

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                ComposeLayout.fillMaxHeight(ComposeLayout.rowWeight(rowScope2, Modifier.Companion, 1.0F, false, 2), 0.0F, 1)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0),
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
            );
            ColumnScope columnScope = ColumnScopeInstance.INSTANCE;

            int count = filteredList.size();
            boolean createChanged = composer2.changedInstance(webhookEditorState);
            Object cachedCreate = composer2.rememberedValue();
            Function0 createAction;
            if (!createChanged && cachedCreate != Composer.Companion.getEmpty()) {
                createAction = (Function0) cachedCreate;
            } else {
                createAction = () -> WebhookEditorPanel.resolveAccountName(webhookEditorState);
                composer2.updateRememberedValue(createAction);
            }
            WebhookEditorPanel.renderPanelData(count, createAction, composer2, 0);

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                ComposeLayout.fillMaxWidth(ComposeLayout.columnWeight(columnScope, Modifier.Companion, 1.0F, false, 2), 0.0F, 1)
            );
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            if (webhookEditorState.getWebhooks().isEmpty()) {
                composer2.startReplaceGroup(1874362087);
                NebulaUiPrimitives.renderSectionAlt(
                    "earth",
                    "No webhooks yet",
                    "Create one to send events straight to Discord.",
                    null,
                    ComposableLambdaKt.rememberComposableLambda(
                        -701438663,
                        true,
                        (Function3) (rowScope, composer, number) -> WebhookEditorPanel.renderContentEntry(
                            webhookEditorState, (RowScope) rowScope, (Composer) composer, ((Number) number).intValue()
                        ),
                        composer2,
                        54
                    ),
                    composer2,
                    25014,
                    8
                );
                composer2.endReplaceGroup();
            } else if (filteredList.isEmpty()) {
                composer2.startReplaceGroup(1874868162);
                NebulaUiPrimitives.renderSectionAlt(
                    "search",
                    "No webhooks match \"" + searchQuery + "\"",
                    "Try another event name.",
                    null,
                    null,
                    composer2,
                    390,
                    24
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(1875193631);
                LazyListState lazyListState = LazyListStateKt.rememberLazyListState(0, 0, composer2, 0, 3);
                PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_0680j_4(ComposeUnits.dp(24.0F));
                Arrangement.HorizontalOrVertical itemSpacing = ComposeLayout.spacedBy(ComposeUnits.dp(8.0F));
                boolean listChanged = composer2.changedInstance(filteredList) | composer2.changedInstance(webhookEditorState);
                Object cachedItemsCb = composer2.rememberedValue();
                Function1 itemsCallback;
                if (!listChanged && cachedItemsCb != Composer.Companion.getEmpty()) {
                    itemsCallback = (Function1) cachedItemsCb;
                } else {
                    itemsCallback = lazyListScope -> WebhookEditorPanel.resolveItems(
                        filteredList, webhookEditorState, (LazyListScope) lazyListScope
                    );
                    composer2.updateRememberedValue(itemsCallback);
                }
                LazyDslKt.LazyColumn(
                    ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1),
                    lazyListState,
                    paddingValues,
                    false,
                    itemSpacing,
                    null,
                    null,
                    false,
                    null,
                    null,
                    itemsCallback,
                    composer2,
                    24966,
                    0,
                    1000
                );
                ThemedScrollbars.renderVerticalLazyListScrollbar(boxScope, lazyListState, null, null, 0.0F, 0.0F, null, composer2, 6, 62);
                composer2.endReplaceGroup();
            }
            composer2.endNode();
            composer2.endNode();
            composer2.endNode();

            boolean drawerOpen = webhookEditorState.isEditing() || webhookEditorState.getSelectedWebhook() != null;
            Object cachedSlideIn = composer2.rememberedValue();
            Function1 slideInOffset;
            if (cachedSlideIn == Composer.Companion.getEmpty()) {
                slideInOffset = number -> WebhookEditorPanel.resolveCountAlt(KotlinReflectBridge.unboxInt(number));
                composer2.updateRememberedValue(slideInOffset);
            } else {
                slideInOffset = (Function1) cachedSlideIn;
            }
            EnterTransition enterTransition = ComposeUiReflectBridge.EnterExitTransitionKt_slideInHorizontally$default(null, slideInOffset, 1, null)
                .plus(ComposeInteraction.fadeIn(null, 0.0F, 3));

            Object cachedSlideOut = composer2.rememberedValue();
            Function1 slideOutOffset;
            if (cachedSlideOut == Composer.Companion.getEmpty()) {
                slideOutOffset = number -> WebhookEditorPanel.resolveCountSecondaryAlt(KotlinReflectBridge.unboxInt(number));
                composer2.updateRememberedValue(slideOutOffset);
            } else {
                slideOutOffset = (Function1) cachedSlideOut;
            }
            ExitTransition exitTransition = ComposeUiReflectBridge.EnterExitTransitionKt_slideOutHorizontally$default(null, slideOutOffset, 1, null)
                .plus(ComposeInteraction.fadeOut(null, 0.0F, 3));

            AnimatedVisibilityKt.AnimatedVisibility(
                rowScope2,
                drawerOpen,
                null,
                enterTransition,
                exitTransition,
                null,
                (Function3) ComposableLambdaKt.rememberComposableLambda(
                    310070443,
                    true,
                    (Function3) (animatedVisibilityScope, composer, number) -> WebhookEditorPanel.renderContentData(
                        webhookEditorState, (AnimatedVisibilityScope) animatedVisibilityScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                1600518,
                18
            );
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanelAlt(idx, (Composer) composer, ((Number) number).intValue())
            );
        }
    }

    static void renderPanel(
        String str,
        Function1 callback,
        String str2,
        Modifier modifier,
        boolean flag,
        boolean flag2,
        Function0 action,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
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
            Object rememberedSource = composer2.rememberedValue();
            MutableInteractionSource interactionSource;
            if (rememberedSource == Composer.Companion.getEmpty()) {
                interactionSource = InteractionSourceKt.MutableInteractionSource();
                composer2.updateRememberedValue(interactionSource);
            } else {
                interactionSource = (MutableInteractionSource) rememberedSource;
            }
            State focusedState = FocusInteractionKt.collectIsFocusedAsState(interactionSource, composer2, 6);
            State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer2, 6);
            long borderColor;
            if (flag2) {
                composer2.startReplaceGroup(-1377485875);
                borderColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.error(composer2, 6), 0.7F);
                composer2.endReplaceGroup();
            } else if (WebhookEditorPanel.canHandleSnakeMessage(focusedState)) {
                composer2.startReplaceGroup(-1377484152);
                borderColor = ThemeColors.INSTANCE.primary(composer2, 6);
                composer2.endReplaceGroup();
            } else if (WebhookEditorPanel.canHandleSnakeMessageFallback(hoveredState)) {
                composer2.startReplaceGroup(-1377482131);
                borderColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.4F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1377480510);
                borderColor = ThemeColors.INSTANCE.divider(composer2, 6);
                composer2.endReplaceGroup();
            }
            State animatedBorderState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                borderColor, null, null, null, composer2, 0, 14
            );
            Modifier sizeModifier = flag
                ? ComposeLayout.height(Modifier.Companion, NebulaUiPrimitives.getFACTOR())
                : ComposeLayout.heightIn(Modifier.Companion, ComposeUnits.dp(56.0F), 0.0F, 2);
            Modifier boxModifier = ComposeLayout.paddingHV(
                ComposeInteraction.hoverable(
                    ComposeGraphics.border(
                        ComposeGraphics.backgroundDefault(
                            ClipKt.clip(modifier.then(sizeModifier), NebulaUiPrimitives.getCORNER_SHAPE()),
                            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.05F),
                            null,
                            2
                        ),
                        ComposeUnits.dp(1.0F),
                        WebhookEditorPanel.resolveTimestampSecondary(animatedBorderState),
                        NebulaUiPrimitives.getCORNER_SHAPE()
                    ),
                    interactionSource,
                    false,
                    2
                ),
                ComposeUnits.dp(10.0F),
                ComposeUnits.dp(7.0F)
            );
            Alignment alignment = flag ? Alignment.Companion.getCenterStart() : Alignment.Companion.getTopStart();
            ComposeLayoutHelpers.beginLayoutNode(composer2, BoxKt.maybeCachedBoxMeasurePolicy(alignment, false), boxModifier);

            if (str.length() == 0) {
                composer2.startReplaceGroup(219342003);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    str2,
                    null,
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F),
                    null,
                    TextUnitKt.getSp(13),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer2,
                    24576 | (14 & (index >> 6)),
                    0,
                    131050
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(219469165);
                composer2.endReplaceGroup();
            }

            TextStyle textStyle = ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                TextUnitKt.getSp(13),
                null, null, null, null, null, 0L, null, null, null, 0L, null, null, null, 0, 0, 0L,
                null, null, null, 0, 0, null, 16777212, null
            );
            SolidColor cursorBrush = KotlinReflectBridge.newSynthetic(
                SolidColor.class,
                "(JLkotlin/jvm/internal/DefaultConstructorMarker;)V",
                ThemeColors.INSTANCE.primary(composer2, 6),
                null
            );
            Modifier baseFieldModifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Modifier focusModifier;
            if (action != null) {
                composer2.startReplaceGroup(-1516926619);
                boolean focusMatched = (index & 3670016) == 1048576;
                Object cachedFocus = composer2.rememberedValue();
                Function1 focusCallback;
                if (!focusMatched && cachedFocus != Composer.Companion.getEmpty()) {
                    focusCallback = (Function1) cachedFocus;
                } else {
                    final Function0 capturedAction = action;
                    focusCallback = focusState -> WebhookEditorPanel.resolveCallback(capturedAction, (FocusState) focusState);
                    composer2.updateRememberedValue(focusCallback);
                }
                focusModifier = FocusChangedModifierKt.onFocusChanged(Modifier.Companion, focusCallback);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1516924931);
                composer2.endReplaceGroup();
                focusModifier = Modifier.Companion;
            }
            BasicTextFieldKt.BasicTextField(
                str,
                callback,
                baseFieldModifier.then(focusModifier),
                false,
                false,
                textStyle,
                null,
                null,
                flag,
                0,
                0,
                null,
                null,
                interactionSource,
                cursorBrush,
                null,
                composer2,
                (14 & index) | (112 & index) | (234881024 & (index << 12)),
                3072,
                40664
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final String capturedHint = str2;
            final Modifier capturedMod = modifier;
            final boolean capturedSingle = flag;
            final boolean capturedErr = flag2;
            final Function0 capturedFocus = action;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanel(
                    str, callback, capturedHint, capturedMod, capturedSingle, capturedErr, capturedFocus,
                    idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }
}
