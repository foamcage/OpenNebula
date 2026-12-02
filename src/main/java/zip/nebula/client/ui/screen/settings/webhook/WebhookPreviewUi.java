package zip.nebula.client.ui.screen.settings.webhook;

import androidx.compose.foundation.ScrollKt;
import androidx.compose.foundation.ScrollState;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.painter.Painter;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Map;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import kotlin.text.StringsKt;
import zip.nebula.client.config.EventBinding;
import zip.nebula.client.network.dto.feature.WebhookEmbed;
import zip.nebula.client.network.dto.feature.WebhookField;
import zip.nebula.client.network.dto.feature.WebhookMessage;
import zip.nebula.client.network.http.DiscordWebhookFormatter;
import zip.nebula.client.network.telemetry.RemoteEventRegistry;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.image.ComposeImageResources;
import zip.nebula.client.ui.screen.settings.WebhookEditorPanel;
import zip.nebula.client.ui.screen.settings.WebhookEditorState;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class WebhookPreviewUi {
    private WebhookPreviewUi() {
    }

    private static int dirtyBit(Composer composer, int idx, int unstableMask, Object value, int trueBit, int falseBit) {
        boolean changed = (idx & unstableMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    public static void renderInspectorDrawer(EventBinding eventBinding, WebhookEditorState webhookEditorState, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(187327874);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, eventBinding, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changedInstance(webhookEditorState) ? 32 : 16;
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            MutableState deleteDialogState = (MutableState) ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);

            Modifier drawerModifier = ComposeGraphics.backgroundDefault(
                ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(520.0F)), 0.0F, 1),
                ThemeColors.INSTANCE.background(composer2, 6),
                null,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                drawerModifier
            );

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0),
                ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1)
            );
            ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;

            Modifier headerModifier = ComposeLayout.paddingHVDefault(
                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(64.0F)),
                ComposeUnits.dp(20.0F),
                0.0F,
                2
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getSpaceBetween(), Alignment.Companion.getCenterVertically(), composer2, 54),
                headerModifier
            );

            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(2.0F)), Alignment.Companion.getStart(), composer2, 6),
                Modifier.Companion
            );
            String displayName = RemoteEventRegistry.INSTANCE.getDisplayName(eventBinding.getEventType());
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                displayName,
                null,
                ThemeColors.INSTANCE.onBackground(composer2, 6),
                null,
                TextUnitKt.getSp(18),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                NebulaTypography.INSTANCE.getTITLE_STYLE(),
                composer2,
                24576,
                0,
                131050
            );
            String statusLabel = eventBinding.isEnabled() ? "Enabled" : "Disabled";
            long statusColor;
            if (eventBinding.isEnabled()) {
                composer2.startReplaceGroup(-580618307);
                composer2.endReplaceGroup();
                statusColor = ColorKt.Color(4283953799L);
            } else {
                composer2.startReplaceGroup(-580617191);
                statusColor = ThemeColors.INSTANCE.onSurface(composer2, 6);
                composer2.endReplaceGroup();
            }
            NebulaUiPrimitives.renderSection(statusLabel, statusColor, null, composer2, 0, 4);
            composer2.endNode();

            boolean closeChanged = composer2.changedInstance(webhookEditorState);
            Object closeCached = composer2.rememberedValue();
            Function0 closeAction;
            if (!closeChanged && closeCached != Composer.Companion.getEmpty()) {
                closeAction = (Function0) closeCached;
            } else {
                closeAction = () -> WebhookEditorPanel.resolveAccountNameCached(webhookEditorState);
                composer2.updateRememberedValue(closeAction);
            }
            NebulaUiPrimitives.renderSectionAlt("x", "Close", closeAction, null, false, false, false, 0.0F, 0.0F, composer2, 54, 504);
            composer2.endNode();

            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(1.0F)),
                    ThemeColors.INSTANCE.divider(composer2, 6),
                    null,
                    2
                ),
                composer2,
                0
            );

            Modifier actionRowModifier = ComposeLayout.paddingHV(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                ComposeUnits.dp(20.0F),
                ComposeUnits.dp(12.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)), Alignment.Companion.getTop(), composer2, 6),
                actionRowModifier
            );
            RowScope rowScope = RowScopeInstance.INSTANCE;

            boolean bindingChanged = (index & 14) == 4 || ((index & 8) != 0 && composer2.changedInstance(eventBinding));
            boolean editChanged = composer2.changedInstance(webhookEditorState) | bindingChanged;
            Object editCached = composer2.rememberedValue();
            Function0 editAction;
            if (!editChanged && editCached != Composer.Companion.getEmpty()) {
                editAction = (Function0) editCached;
            } else {
                editAction = () -> WebhookEditorPanel.resolveAccountNameEntry(webhookEditorState, eventBinding);
                composer2.updateRememberedValue(editAction);
            }
            NebulaUiPrimitives.renderSection("Edit", editAction, null, "pencil", ButtonStyleVariant.Primary, false, composer2, 27654, 36);

            boolean cloneChanged = composer2.changedInstance(webhookEditorState) | ((index & 14) == 4 || ((index & 8) != 0 && composer2.changedInstance(eventBinding)));
            Object cloneCached = composer2.rememberedValue();
            Function0 cloneAction;
            if (!cloneChanged && cloneCached != Composer.Companion.getEmpty()) {
                cloneAction = (Function0) cloneCached;
            } else {
                cloneAction = () -> WebhookEditorPanel.resolveAccountNameSecondaryExtra(webhookEditorState, eventBinding);
                composer2.updateRememberedValue(cloneAction);
            }
            NebulaUiPrimitives.renderSection("Clone", cloneAction, null, "copy", null, false, composer2, 3078, 52);

            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);

            Object deleteCached = composer2.rememberedValue();
            Function0 deletePromptAction;
            if (deleteCached == Composer.Companion.getEmpty()) {
                deletePromptAction = () -> WebhookEditorPanel.resolveUiState(deleteDialogState);
                composer2.updateRememberedValue(deletePromptAction);
            } else {
                deletePromptAction = (Function0) deleteCached;
            }
            NebulaUiPrimitives.renderSection("Delete", deletePromptAction, null, "trash-2", ButtonStyleVariant.Danger, false, composer2, 27702, 36);
            composer2.endNode();

            BoxKt.Box(
                ComposeGraphics.backgroundDefault(
                    ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(1.0F)),
                    ThemeColors.INSTANCE.divider(composer2, 6),
                    null,
                    2
                ),
                composer2,
                0
            );

            Modifier bodyBoxModifier = ComposeLayout.fillMaxWidth(
                ComposeLayout.columnWeight(columnScope2, Modifier.Companion, 1.0F, false, 2),
                0.0F,
                1
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false),
                bodyBoxModifier
            );
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            Modifier scrollColModifier = ComposeLayout.paddingAll(
                ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14),
                ComposeUnits.dp(20.0F)
            );
            ComposeLayoutHelpers.beginLayoutNode(
                composer2,
                ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(16.0F)), Alignment.Companion.getStart(), composer2, 6),
                scrollColModifier
            );
            WebhookEditorPanel.renderPanelExtra(
                "Preview",
                ComposableLambdaKt.rememberComposableLambda(
                    -184723335,
                    true,
                    (Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContentAlt(
                        eventBinding, (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                54
            );
            WebhookEditorPanel.renderPanelExtra(
                "Webhook URL",
                ComposableLambdaKt.rememberComposableLambda(
                    871525346,
                    true,
                    (Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContentSecondaryAlt(
                        eventBinding, (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                54
            );
            composer2.endNode();

            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer2, 6, 30);
            composer2.endNode();
            composer2.endNode();

            if (WebhookEditorPanel.canHandleUiStateSecondary(deleteDialogState)) {
                composer2.startReplaceGroup(-1518053225);
                String confirmDesc = "This removes the \"" + RemoteEventRegistry.INSTANCE.getDisplayName(eventBinding.getEventType()) + "\" webhook binding.";
                Object dismissCached = composer2.rememberedValue();
                Function0 dismissAction;
                if (dismissCached == Composer.Companion.getEmpty()) {
                    dismissAction = () -> WebhookEditorPanel.resolveUiStateSecondary(deleteDialogState);
                    composer2.updateRememberedValue(dismissAction);
                } else {
                    dismissAction = (Function0) dismissCached;
                }
                boolean confirmChanged = composer2.changedInstance(webhookEditorState)
                    | ((index & 14) == 4 || ((index & 8) != 0 && composer2.changedInstance(eventBinding)));
                Function0 confirmAction = (Function0) ComposeStateUtils.remember(
                    composer2,
                    confirmChanged,
                    () -> (Function0) (() -> WebhookEditorPanel.resolveAccountName(webhookEditorState, eventBinding, deleteDialogState))
                );
                WebhookEditorPanel.renderPanel("Delete webhook?", confirmDesc, dismissAction, confirmAction, composer2, 390);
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
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanelSecondary(
                    eventBinding, webhookEditorState, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    public static void renderMessagePreview(WebhookMessage webhookMessage, Map map, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1838702955);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | dirtyBit(composer2, idx, 8, webhookMessage, 4, 2);
        }
        if ((idx & 48) == 0) {
            index |= dirtyBit(composer2, idx, 64, map, 32, 16);
        }
        if (composer2.shouldExecute((index & 19) != 18, index & 1)) {
            WebhookEmbed embed = webhookMessage.getEmbed();
            Vertical outerSpaced = ComposeLayout.spacedBy(ComposeUnits.dp(6.0F));
            MeasurePolicy outerColPolicy = ColumnKt.columnMeasurePolicy(outerSpaced, Alignment.Companion.getStart(), composer2, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerColPolicy, Modifier.Companion);

            String formattedContent = DiscordWebhookFormatter.resolveText(webhookMessage.getContent(), map);
            if (!StringsKt.isBlank(formattedContent)) {
                composer2.startReplaceGroup(-225483914);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    formattedContent,
                    null,
                    ThemeColors.INSTANCE.onBackground(composer2, 6),
                    null,
                    TextUnitKt.getSp(13),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer2,
                    24576,
                    0,
                    131050
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-225380777);
                composer2.endReplaceGroup();
            }

            if (embed != null && embed.isEmbedReady()) {
                composer2.startReplaceGroup(-225208603);
                Integer embedColorInt = embed.getColor();
                long barColor = embedColorInt != null ? ColorKt.Color(embedColorInt.intValue() | 0xFF000000) : WebhookEditorPanel.timestamp;

                Modifier embedRowModifier = IntrinsicKt.height(
                    ComposeGraphics.backgroundDefault(
                        ClipKt.clip(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeGraphics.roundedCornerShape(ComposeUnits.dp(6.0F))),
                        ColorKt.Color(4281019697L),
                        null,
                        2
                    ),
                    IntrinsicSize.Min
                );
                ComposeLayoutHelpers.beginLayoutNode(
                    composer2,
                    RowKt.rowMeasurePolicy(Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer2, 0),
                    embedRowModifier
                );

                BoxKt.Box(
                    ComposeGraphics.backgroundDefault(
                        ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(4.0F)), 0.0F, 1),
                        barColor,
                        null,
                        2
                    ),
                    composer2,
                    0
                );

                ComposeLayoutHelpers.beginLayoutNode(
                    composer2,
                    ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getStart(), composer2, 6),
                    ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp(12.0F))
                );

                String authorText = DiscordWebhookFormatter.resolveText(embed.getAuthorName(), map);
                if (!StringsKt.isBlank(authorText)) {
                    composer2.startReplaceGroup(-447898516);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        authorText, null, ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(12),
                        null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                        NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576, 0, 131050
                    );
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-447807221);
                    composer2.endReplaceGroup();
                }

                String titleText = DiscordWebhookFormatter.resolveText(embed.getTitle(), map);
                if (!StringsKt.isBlank(titleText)) {
                    composer2.startReplaceGroup(-447664311);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        titleText, null, ThemeColors.INSTANCE.primary(composer2, 6), null, TextUnitKt.getSp(14),
                        null, FontWeight.Companion.getSemiBold(), null, 0L, null, null, 0L, 0, false, 0, 0, null,
                        NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 1597440, 0, 130986
                    );
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-447539381);
                    composer2.endReplaceGroup();
                }

                String descriptionText = DiscordWebhookFormatter.resolveText(embed.getDescription(), map);
                if (!StringsKt.isBlank(descriptionText)) {
                    composer2.startReplaceGroup(-447379452);
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        descriptionText, null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, TextUnitKt.getSp(13),
                        null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                        NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24576, 0, 131050
                    );
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-447280469);
                    composer2.endReplaceGroup();
                }

                composer2.startReplaceGroup(1371046595);
                for (Object item : embed.getFields()) {
                    WebhookField webhookField = (WebhookField) item;
                    if (StringsKt.isBlank(webhookField.getName()) && StringsKt.isBlank(webhookField.getValue())) {
                        composer2.startReplaceGroup(-1804781399);
                        composer2.endReplaceGroup();
                    } else {
                        composer2.startReplaceGroup(-1805229225);
                        ComposeLayoutHelpers.beginLayoutNode(
                            composer2,
                            ColumnKt.columnMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(1.0F)), Alignment.Companion.getStart(), composer2, 6),
                            Modifier.Companion
                        );
                        String fieldName = DiscordWebhookFormatter.resolveText(webhookField.getName(), map);
                        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                            fieldName, null, ThemeColors.INSTANCE.onBackground(composer2, 6), null, TextUnitKt.getSp(12),
                            null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                            NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE(), composer2, 24576, 0, 131050
                        );
                        String fieldVal = DiscordWebhookFormatter.resolveText(webhookField.getValue(), map);
                        ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                            fieldVal, null, ThemeColors.INSTANCE.onSurface(composer2, 6), null, TextUnitKt.getSp(12),
                            null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                            NebulaTypography.INSTANCE.getBODY_STYLE(), composer2, 24576, 0, 131050
                        );
                        composer2.endNode();
                        composer2.endReplaceGroup();
                    }
                }
                composer2.endReplaceGroup();

                if (embed.isShowScreenshot()) {
                    composer2.startReplaceGroup(-446552279);
                    Modifier shotModifier = ComposeLayout.paddingHV(
                        ComposeGraphics.border(
                            ComposeGraphics.backgroundDefault(
                                ClipKt.clip(
                                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                                    ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F))
                                ),
                                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.25F),
                                null,
                                2
                            ),
                            ComposeUnits.dp(1.0F),
                            ThemeColors.INSTANCE.divider(composer2, 6),
                            ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F))
                        ),
                        ComposeUnits.dp(10.0F),
                        ComposeUnits.dp(14.0F)
                    );
                    ComposeLayoutHelpers.beginLayoutNode(
                        composer2,
                        RowKt.rowMeasurePolicy(ComposeLayout.spacedBy(ComposeUnits.dp(6.0F)), Alignment.Companion.getCenterVertically(), composer2, 54),
                        shotModifier
                    );
                    Painter shotPainter = ComposeImageResources.rememberIconPainter("square-dashed-top-solid", composer2, 6);
                    long shotColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F);
                    ComposeUiReflectBridge.IconKt_Icon_ww6aTOc(
                        shotPainter, null, ComposeLayout.size(Modifier.Companion, ComposeUnits.dp(14.0F)), shotColor, composer2, 432 | Painter.$stable, 0
                    );
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        "Screenshot attached on send",
                        null,
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F),
                        null,
                        TextUnitKt.getSp(11),
                        null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                        NebulaTypography.INSTANCE.getBODY_STYLE(),
                        composer2,
                        24582,
                        0,
                        131050
                    );
                    composer2.endNode();
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-445329205);
                    composer2.endReplaceGroup();
                }

                String footerText = DiscordWebhookFormatter.resolveText(embed.getFooterText(), map);
                if (StringsKt.isBlank(footerText) && !embed.isTimestamp()) {
                    composer2.startReplaceGroup(-444648693);
                    composer2.endReplaceGroup();
                } else {
                    composer2.startReplaceGroup(-445147173);
                    StringBuilder sb = new StringBuilder();
                    sb.append(footerText);
                    if (!StringsKt.isBlank(footerText) && embed.isTimestamp()) {
                        sb.append(" \u2022 ");
                    }
                    if (embed.isTimestamp()) {
                        sb.append("now");
                    }
                    ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                        sb.toString(),
                        null,
                        ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.6F),
                        null,
                        TextUnitKt.getSp(11),
                        null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                        NebulaTypography.INSTANCE.getBODY_STYLE(),
                        composer2,
                        24576,
                        0,
                        131050
                    );
                    composer2.endReplaceGroup();
                }

                composer2.endNode();
                composer2.endNode();
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-221408809);
                composer2.endReplaceGroup();
            }

            if (!StringsKt.isBlank(formattedContent) || (embed != null && embed.isEmbedReady())) {
                composer2.startReplaceGroup(-221176681);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-221317297);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Nothing to preview yet.",
                    null,
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(composer2, 6), 0.5F),
                    null,
                    TextUnitKt.getSp(12),
                    null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                    NebulaTypography.INSTANCE.getBODY_STYLE(),
                    composer2,
                    24582,
                    0,
                    131050
                );
                composer2.endReplaceGroup();
            }
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanelData(
                    webhookMessage, map, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }
}
