package zip.nebula.client.ui.screen.settings.webhook;

import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.foundation.interaction.HoverInteractionKt;
import androidx.compose.foundation.interaction.InteractionSourceKt;
import androidx.compose.foundation.interaction.MutableInteractionSource;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.shape.RoundedCornerShapeKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.input.pointer.PointerIcon;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.config.EventBinding;
import zip.nebula.client.network.dto.feature.WebhookPlaceholder;
import zip.nebula.client.network.telemetry.RemoteEventRegistry;
import zip.nebula.client.network.telemetry.RemoteEventType;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.WebhookEditorPanel;
import zip.nebula.client.ui.screen.settings.WebhookEditorState;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class WebhookEditorWidgetsUi {
    private WebhookEditorWidgetsUi() {
    }

    private static int dirtyBit(Composer composer, int idx, int unstableMask, Object value, int trueBit, int falseBit) {
        boolean changed = (idx & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    private static List resolvePlaceholders(RemoteEventType remoteEventType) {
        if (remoteEventType != null) {
            List list = remoteEventType.getAllPlaceholders();
            if (list != null) {
                return list;
            }
        }
        return RemoteEventRegistry.INSTANCE.getCOMMON_PLACEHOLDERS();
    }

    public static void renderPlaceholderCard(RemoteEventType remoteEventType, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(693926889);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, remoteEventType, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            List placeholders = resolvePlaceholders(remoteEventType);
            WebhookEditorPanel.renderPanelExtra(
                "Placeholders",
                ComposableLambdaKt.rememberComposableLambda(
                    1180827984,
                    true,
                    (Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContent(
                        placeholders, callback, (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                54
            );
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanelExtra(
                    remoteEventType, callback, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    public static void renderSectionCard(String str, Function3 content, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1326275863);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(content) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            Modifier cardModifier = ComposeLayout.paddingAll(
                ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                            NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                        ),
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F),
                        null,
                        2
                    ),
                    ComposeUnits.dp(1.0F),
                    ThemeColors.INSTANCE.divider(composer2, 6),
                    NebulaUiPrimitives.getPRIMARY_CORNER_SHAPE()
                ),
                ComposeUnits.dp(16.0F)
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(10.0F)),
                Alignment.Companion.getStart(),
                composer2,
                6
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, cardModifier);
            NebulaUiPrimitives.renderSection(str, null, composer2, 14 & index, 2);
            content.invoke(ColumnScopeInstance.INSTANCE, composer2, 6 | (112 & index));
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanel(
                    str, content, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    public static Unit renderPlaceholdersColumn(List list, Function1 callback, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                "Click to insert into the focused field (defaults to Description).",
                null,
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.6F),
                null,
                TextUnitKt.getSp(11),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer,
                24582,
                0,
                131050
            );
            for (Object item : list) {
                WebhookPlaceholder webhookPlaceholder = (WebhookPlaceholder) item;
                Object rememberedSource = composer.rememberedValue();
                MutableInteractionSource interactionSource;
                if (rememberedSource == Composer.Companion.getEmpty()) {
                    interactionSource = InteractionSourceKt.MutableInteractionSource();
                    composer.updateRememberedValue(interactionSource);
                } else {
                    interactionSource = (MutableInteractionSource) rememberedSource;
                }
                State hoveredState = HoverInteractionKt.collectIsHoveredAsState(interactionSource, composer, 6);
                long bgColor;
                if (WebhookEditorPanel.canHandleSnakeMessageSecondary(hoveredState)) {
                    composer.startReplaceGroup(1656531327);
                    bgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.06F);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(1656532767);
                    bgColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer, 6), 0.03F);
                    composer.endReplaceGroup();
                }

                boolean clickChanged = composer.changed(callback) | composer.changedInstance(webhookPlaceholder);
                Object cachedClick = composer.rememberedValue();
                Function0 clickAction;
                if (!clickChanged && cachedClick != Composer.Companion.getEmpty()) {
                    clickAction = (Function0) cachedClick;
                } else {
                    clickAction = () -> WebhookEditorPanel.resolveHandler(callback, webhookPlaceholder);
                    composer.updateRememberedValue(clickAction);
                }

                Modifier rowModifier = ComposeLayout.paddingHV(
                    ComposeInteraction.pointerHoverIcon(
                        ComposeInteraction.clickable(
                            ComposeGraphics.backgroundDefault(
                                ClipKt.clip(
                                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(8.0F))
                                ),
                                bgColor,
                                null,
                                2
                            ),
                            interactionSource,
                            null,
                            false,
                            null,
                            null,
                            clickAction,
                            28
                        ),
                        PointerIcon.Companion.getHand(),
                        false,
                        2
                    ),
                    ComposeUnits.dp(10.0F),
                    ComposeUnits.dp(8.0F)
                );
                ComposeLayoutHelpers.beginLayoutNode(
                    composer,
                    RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getCenterVertically(), composer, 54),
                    rowModifier
                );

                Modifier chipModifier = ComposeLayout.paddingHV(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(Modifier.Companion, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F))),
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer, 6), 0.15F),
                        null,
                        2
                    ),
                    ComposeUnits.dp(6.0F),
                    ComposeUnits.dp(2.0F)
                );
                ComposeLayoutHelpers.beginLayoutNode(
                    composer,
                    BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                    chipModifier
                );
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "{" + webhookPlaceholder.getKey() + "}",
                    null,
                    ThemeColors.INSTANCE.primary(composer, 6),
                    null,
                    TextUnitKt.getSp(11),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getMONO_STYLE(),
                    composer,
                    24576,
                    0,
                    131050
                );
                composer.endNode();

                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    webhookPlaceholder.getDescription(),
                    null,
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer, 6), 0.8F),
                    null,
                    TextUnitKt.getSp(12),
                    null, null, null, 0L, null, null, 0L,
                    ComposeGraphics.textOverflowEllipsis(),
                    false, 1, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer,
                    24576,
                    24960,
                    110570
                );
                composer.endNode();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static void renderLabeledRow(String str, Function2 block, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1407438502);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(block) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(12.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1)
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str,
                ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2),
                ThemeColors.INSTANCE.onSurface(composer2, 6),
                null,
                TextUnitKt.getSp(13),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2,
                24576 | (14 & index),
                0,
                131048
            );
            block.invoke(composer2, 14 & (index >> 3));
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanelItem(
                    str, block, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    public static void renderLabeledTextField(
        String str,
        String str2,
        Function1 callback,
        String str3,
        boolean flag,
        boolean flag2,
        Function0 action,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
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
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(4.0F)), Alignment.Companion.getStart(), composer2, 6),
                Modifier.Companion
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                str,
                null,
                ThemeColors.INSTANCE.onSurface(composer2, 6),
                null,
                TextUnitKt.getSp(12),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getBODY_STYLE(),
                composer2,
                24576 | (14 & index),
                0,
                131050
            );
            int childFlags = 3072 | (14 & (index >> 3)) | (112 & (index >> 3)) | (896 & (index >> 3))
                | (57344 & index) | (458752 & index) | (3670016 & index);
            WebhookEditorPanel.renderPanel(
                str2,
                callback,
                str3,
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                flag,
                flag2,
                action,
                composer2,
                childFlags,
                0
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final String capturedHint = str3;
            final boolean capturedSingle = flag;
            final boolean capturedErr = flag2;
            final Function0 capturedFocus = action;
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanelAlt(
                    str, str2, callback, capturedHint, capturedSingle, capturedErr, capturedFocus,
                    idx, defaultFlags, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    public static void renderColorSwatches(String str, Function1 callback, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-228419398);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(str) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(callback) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                Modifier.Companion
            );
            composer2.startReplaceGroup(454505866);
            for (Object item : WebhookEditorPanel.items) {
                int colorRgb = ((Number) item).intValue();
                Integer selectedInt = WebhookEditorPanel.resolveCountSecondary(str);
                boolean selected = selectedInt != null && selectedInt.intValue() == colorRgb;
                long borderColor;
                if (selected) {
                    composer2.startReplaceGroup(1516787145);
                    borderColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(1516787881);
                    composer2.endReplaceGroup();
                    borderColor = ComposeGraphics.colorTransparent();
                }
                Modifier swatchModifier = ComposeGraphics.border(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(
                            ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(20.0F)),
                            RoundedCornerShapeKt.getCircleShape()
                        ),
                        ColorKt.Color(colorRgb | 0xFF000000),
                        null,
                        2
                    ),
                    ComposeUnits.dp(2.0F),
                    borderColor,
                    RoundedCornerShapeKt.getCircleShape()
                );
                Object rememberedSource = composer2.rememberedValue();
                MutableInteractionSource interactionSource;
                if (rememberedSource == Composer.Companion.getEmpty()) {
                    interactionSource = InteractionSourceKt.MutableInteractionSource();
                    composer2.updateRememberedValue(interactionSource);
                } else {
                    interactionSource = (MutableInteractionSource) rememberedSource;
                }
                boolean clickChanged = ((index & 112) == 32) | composer2.changed(colorRgb);
                Object cachedClick = composer2.rememberedValue();
                Function0 clickAction;
                if (!clickChanged && cachedClick != Composer.Companion.getEmpty()) {
                    clickAction = (Function0) cachedClick;
                } else {
                    clickAction = () -> WebhookEditorPanel.resolveHandlerAlt(callback, colorRgb);
                    composer2.updateRememberedValue(clickAction);
                }
                BoxKt.Box(
                    ComposeInteraction.pointerHoverIcon(
                        ComposeInteraction.clickable(swatchModifier, interactionSource, null, false, null, null, clickAction, 28),
                        PointerIcon.Companion.getHand(),
                        false,
                        2
                    ),
                    composer2,
                    0
                );
            }
            composer2.endReplaceGroup();
            WebhookEditorPanel.renderPanel(
                str,
                callback,
                "#5865F2",
                ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(96.0F)),
                false,
                false,
                null,
                composer2,
                3456 | (14 & index) | (112 & index),
                112
            );
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanelSecondaryAlt(
                    str, callback, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    public static Unit renderDestinationSection(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            String webhookUrl = webhookEditorState.getWebhookUrl();
            boolean changedUrl = composer.changedInstance(webhookEditorState);
            Object cachedUrl = composer.rememberedValue();
            Function1 urlCallback;
            if (!changedUrl && cachedUrl != Composer.Companion.getEmpty()) {
                urlCallback = (Function1) cachedUrl;
            } else {
                urlCallback = str -> WebhookEditorPanel.resolveAccountNamePending(webhookEditorState, (String) str);
                composer.updateRememberedValue(urlCallback);
            }
            boolean invalidUrl = !StringsKt.isBlank(webhookEditorState.getWebhookUrl())
                && !WebhookEditorPanel.matchesMatchPattern(webhookEditorState.getWebhookUrl());
            WebhookEditorPanel.renderPanelAlt("Webhook URL", webhookUrl, urlCallback, "https://discord.com/api/webhooks/...", false, invalidUrl, null, composer, 3078, 80);

            String avatarUrl = webhookEditorState.getAvatarUrl();
            boolean changedAvatar = composer.changedInstance(webhookEditorState);
            Object cachedAvatar = composer.rememberedValue();
            Function1 avatarCallback;
            if (!changedAvatar && cachedAvatar != Composer.Companion.getEmpty()) {
                avatarCallback = (Function1) cachedAvatar;
            } else {
                avatarCallback = str -> WebhookEditorPanel.resolveAccountNamePrevious(webhookEditorState, (String) str);
                composer.updateRememberedValue(avatarCallback);
            }
            WebhookEditorPanel.renderPanelAlt("Override Username", avatarUrl, avatarCallback, "Optional", false, false, null, composer, 3078, 112);

            String username = webhookEditorState.getUsername();
            boolean changedUser = composer.changedInstance(webhookEditorState);
            Object cachedUser = composer.rememberedValue();
            Function1 userCallback;
            if (!changedUser && cachedUser != Composer.Companion.getEmpty()) {
                userCallback = (Function1) cachedUser;
            } else {
                userCallback = str -> WebhookEditorPanel.resolveAccountNameDeferred(webhookEditorState, (String) str);
                composer.updateRememberedValue(userCallback);
            }
            WebhookEditorPanel.renderPanelAlt("Override Avatar URL", username, userCallback, "Optional", false, false, null, composer, 3078, 112);
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static Unit renderSideDrawerContainer(
        WebhookEditorState webhookEditorState,
        AnimatedVisibilityScope animatedVisibilityScope,
        Composer composer,
        int idx
    ) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            ComposeLayoutHelpers.beginLayoutNode(
                composer,
                RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer, 0),
                Modifier.Companion
            );
            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.width(ComposeLayout.fillMaxHeight(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(1.0F)),
                    ThemeColors.INSTANCE.divider(composer, 6),
                    null,
                    2
                ),
                composer,
                0
            );
            if (webhookEditorState.isEditing()) {
                composer.startReplaceGroup(-2063653325);
                WebhookEditorPanel.renderPanelSecondary(webhookEditorState, composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-2063534223);
                EventBinding selectedWebhook = webhookEditorState.getSelectedWebhook();
                if (selectedWebhook == null) {
                    composer.startReplaceGroup(-2063534224);
                    composer.endReplaceGroup();
                } else {
                    composer.startReplaceGroup(-2063534223);
                    WebhookEditorPanel.renderPanelAlt(selectedWebhook, webhookEditorState, composer, EventBinding.count);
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
}
