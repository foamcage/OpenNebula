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
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import zip.nebula.client.network.telemetry.RemoteEventRegistry;
import zip.nebula.client.network.telemetry.RemoteEventType;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.screen.settings.WebhookEditorPanel;
import zip.nebula.client.ui.screen.settings.WebhookEditorState;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.ButtonStyleVariant;
import zip.nebula.client.ui.widget.core.NebulaUiPrimitives;
import zip.nebula.client.ui.widget.core.ThemedScrollbars;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;

public final class WebhookEditorFormUi {
    private WebhookEditorFormUi() {
    }

    public static void renderEditorDrawer(WebhookEditorState webhookEditorState, Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(1258403588);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changedInstance(webhookEditorState) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            ScrollState scrollState = ScrollKt.rememberScrollState(0, composer2, 0, 1);
            RemoteEventType remoteEventType = RemoteEventRegistry.INSTANCE.findById(webhookEditorState.getEventType());
            Modifier drawerModifier = ComposeGraphics.backgroundDefault(
                ComposeLayout.fillMaxHeight(ComposeLayout.width(Modifier.Companion, ComposeUnits.dp(620.0F)), 0.0F, 1),
                ThemeColors.INSTANCE.background(composer2, 6),
                null,
                2
            );
            MeasurePolicy outerBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, outerBoxPolicy, drawerModifier);

            Modifier columnModifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            MeasurePolicy columnPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(),
                Alignment.Companion.getStart(),
                composer2,
                0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, columnPolicy, columnModifier);
            ColumnScope columnScope2 = ColumnScopeInstance.INSTANCE;

            Modifier headerModifier = ComposeLayout.paddingHVDefault(
                ComposeLayout.height(ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(64.0F)),
                ComposeUnits.dp(20.0F),
                0.0F,
                2
            );
            MeasurePolicy headerPolicy = RowKt.rowMeasurePolicy(
                Arrangement.INSTANCE.getSpaceBetween(),
                Alignment.Companion.getCenterVertically(),
                composer2,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, headerPolicy, headerModifier);
            String headerTitle = webhookEditorState.isCreatingNew() ? "New Webhook" : "Edit Webhook";
            TextStyle titleStyle = NebulaTypography.INSTANCE.getTITLE_STYLE();
            long titleColor = ThemeColors.INSTANCE.onBackground(composer2, 6);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                headerTitle, null, titleColor, null, TextUnitKt.getSp(18),
                null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                titleStyle, composer2, 24576, 0, 131050
            );

            boolean stateChanged = composer2.changedInstance(webhookEditorState);
            Object cancelCached = composer2.rememberedValue();
            Function0 cancelHeaderAction;
            if (!stateChanged && cancelCached != Composer.Companion.getEmpty()) {
                cancelHeaderAction = (Function0) cancelCached;
            } else {
                cancelHeaderAction = () -> WebhookEditorPanel.resolveAccountNameAlt(webhookEditorState);
                composer2.updateRememberedValue(cancelHeaderAction);
            }
            NebulaUiPrimitives.renderSectionAlt("x", "Cancel", cancelHeaderAction, null, false, false, false, 0.0F, 0.0F, composer2, 54, 504);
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

            Modifier scrollBoxModifier = ComposeLayout.fillMaxWidth(
                ComposeLayout.columnWeight(columnScope2, Modifier.Companion, 1.0F, false, 2),
                0.0F,
                1
            );
            MeasurePolicy scrollBoxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer2, scrollBoxPolicy, scrollBoxModifier);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            Modifier scrollColumnModifier = ComposeLayout.paddingAll(
                ComposeLayout.verticalScroll(ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1), scrollState, false, null, false, 14),
                ComposeUnits.dp(20.0F)
            );
            Vertical spaced16 = ComposeLayout.spacedBy(ComposeUnits.dp(16.0F));
            MeasurePolicy scrollColumnPolicy = ColumnKt.columnMeasurePolicy(spaced16, Alignment.Companion.getStart(), composer2, 6);
            ComposeLayoutHelpers.beginLayoutNode(composer2, scrollColumnPolicy, scrollColumnModifier);

            WebhookEditorPanel.renderPanelExtra(
                "Event",
                ComposableLambdaKt.rememberComposableLambda(
                    -160182548,
                    true,
                    (Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderEventType(
                        webhookEditorState, (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                54
            );
            WebhookEditorPanel.renderPanelExtra(
                "Destination",
                ComposableLambdaKt.rememberComposableLambda(
                    -1763608925,
                    true,
                    (Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderWebhookUrl(
                        webhookEditorState, (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                54
            );
            WebhookEditorPanel.renderPanelExtra(
                "Message",
                ComposableLambdaKt.rememberComposableLambda(
                    325716004,
                    true,
                    (Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContentAbove(
                        webhookEditorState, (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                54
            );
            WebhookEditorPanel.renderPanelExtra(
                "Embed",
                ComposableLambdaKt.rememberComposableLambda(
                    -1879926363,
                    true,
                    (Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderTitle(
                        webhookEditorState, (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                54
            );
            WebhookEditorPanel.renderPanel(webhookEditorState, composer2, 14 & index);

            boolean placeholderStateChanged = composer2.changedInstance(webhookEditorState);
            Object placeholderCached = composer2.rememberedValue();
            Function1 placeholderCallback;
            if (!placeholderStateChanged && placeholderCached != Composer.Companion.getEmpty()) {
                placeholderCallback = (Function1) placeholderCached;
            } else {
                placeholderCallback = str -> WebhookEditorPanel.resolveAccountNameNext(webhookEditorState, (String) str);
                composer2.updateRememberedValue(placeholderCallback);
            }
            WebhookEditorPanel.renderPanel(remoteEventType, placeholderCallback, composer2, RemoteEventType.COMPOSE_STABILITY);

            WebhookEditorPanel.renderPanelExtra(
                "Live Preview",
                ComposableLambdaKt.rememberComposableLambda(
                    209398566,
                    true,
                    (Function3) (columnScope, composer, number) -> WebhookEditorPanel.renderContentSecondary(
                        webhookEditorState, (ColumnScope) columnScope, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                54
            );

            String validationError = webhookEditorState.getValidationError();
            if (validationError == null) {
                composer2.startReplaceGroup(-571019273);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-571019272);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    validationError,
                    null,
                    ThemeColors.INSTANCE.error(composer2, 6),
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
            }
            composer2.endNode();

            ThemedScrollbars.renderVerticalScrollStateBar(boxScope, scrollState, null, null, 0.0F, 0.0F, composer2, 6, 30);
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

            Modifier footerModifier = ComposeLayout.paddingHV(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                ComposeUnits.dp(20.0F),
                ComposeUnits.dp(12.0F)
            );
            MeasurePolicy footerPolicy = RowKt.rowMeasurePolicy(
                ComposeLayout.spacedBy(ComposeUnits.dp(8.0F)),
                Alignment.Companion.getCenterVertically(),
                composer2,
                54
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, footerPolicy, footerModifier);
            RowScope rowScope = RowScopeInstance.INSTANCE;

            boolean sendChanged = composer2.changedInstance(webhookEditorState);
            Object sendCached = composer2.rememberedValue();
            Function0 sendAction;
            if (!sendChanged && sendCached != Composer.Companion.getEmpty()) {
                sendAction = (Function0) sendCached;
            } else {
                sendAction = () -> WebhookEditorPanel.resolveAccountNameExtended(webhookEditorState);
                composer2.updateRememberedValue(sendAction);
            }
            NebulaUiPrimitives.renderSection("Send test", sendAction, null, "arrow-up", null, false, composer2, 3078, 52);

            SpacerKt.Spacer(ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2), composer2, 0);

            boolean cancelBtnChanged = composer2.changedInstance(webhookEditorState);
            Object cancelBtnCached = composer2.rememberedValue();
            Function0 cancelBtnAction;
            if (!cancelBtnChanged && cancelBtnCached != Composer.Companion.getEmpty()) {
                cancelBtnAction = (Function0) cancelBtnCached;
            } else {
                cancelBtnAction = () -> WebhookEditorPanel.resolveAccountNamePending(webhookEditorState);
                composer2.updateRememberedValue(cancelBtnAction);
            }
            NebulaUiPrimitives.renderSection("Cancel", cancelBtnAction, null, null, ButtonStyleVariant.Ghost, false, composer2, 24582, 44);

            boolean saveChanged = composer2.changedInstance(webhookEditorState);
            Object saveCached = composer2.rememberedValue();
            Function0 saveAction;
            if (!saveChanged && saveCached != Composer.Companion.getEmpty()) {
                saveAction = (Function0) saveCached;
            } else {
                saveAction = () -> WebhookEditorPanel.resolveAccountNameNext(webhookEditorState);
                composer2.updateRememberedValue(saveAction);
            }
            NebulaUiPrimitives.renderSection("Save", saveAction, null, "check", ButtonStyleVariant.Primary, false, composer2, 27654, 36);

            composer2.endNode();
            composer2.endNode();
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (composer, number) -> WebhookEditorPanel.renderPanelSecondaryAlt(
                    webhookEditorState, idx, (Composer) composer, ((Number) number).intValue()
                )
            );
        }
    }

    public static Unit renderEmbedFieldsSection(WebhookEditorState webhookEditorState, ColumnScope columnScope, Composer composer2, int idx) {
        if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
            String embedTitle = webhookEditorState.getEmbedTitle();
            boolean changedTitle = composer2.changedInstance(webhookEditorState);
            Object cachedTitleCb = composer2.rememberedValue();
            Function1 titleCallback;
            if (!changedTitle && cachedTitleCb != Composer.Companion.getEmpty()) {
                titleCallback = (Function1) cachedTitleCb;
            } else {
                titleCallback = str -> WebhookEditorPanel.resolveAccountNameAuxiliary(webhookEditorState, (String) str);
                composer2.updateRememberedValue(titleCallback);
            }
            boolean changedTitleFocus = composer2.changedInstance(webhookEditorState);
            Object cachedTitleFocus = composer2.rememberedValue();
            Function0 titleFocusAction;
            if (!changedTitleFocus && cachedTitleFocus != Composer.Companion.getEmpty()) {
                titleFocusAction = (Function0) cachedTitleFocus;
            } else {
                titleFocusAction = () -> WebhookEditorPanel.resolveAccountNameLatest(webhookEditorState);
                composer2.updateRememberedValue(titleFocusAction);
            }
            WebhookEditorPanel.renderPanelAlt("Title", embedTitle, titleCallback, "Optional", false, false, titleFocusAction, composer2, 3078, 48);

            String embedDescription = webhookEditorState.getEmbedDescription();
            boolean changedDesc = composer2.changedInstance(webhookEditorState);
            Object cachedDescCb = composer2.rememberedValue();
            Function1 descCallback;
            if (!changedDesc && cachedDescCb != Composer.Companion.getEmpty()) {
                descCallback = (Function1) cachedDescCb;
            } else {
                descCallback = str -> WebhookEditorPanel.resolveAccountNameExtended(webhookEditorState, (String) str);
                composer2.updateRememberedValue(descCallback);
            }
            boolean changedDescFocus = composer2.changedInstance(webhookEditorState);
            Object cachedDescFocus = composer2.rememberedValue();
            Function0 descFocusAction;
            if (!changedDescFocus && cachedDescFocus != Composer.Companion.getEmpty()) {
                descFocusAction = (Function0) cachedDescFocus;
            } else {
                descFocusAction = () -> WebhookEditorPanel.resolveAccountNameExtra(webhookEditorState);
                composer2.updateRememberedValue(descFocusAction);
            }
            WebhookEditorPanel.renderPanelAlt("Description", embedDescription, descCallback, "Supports {placeholders}", false, false, descFocusAction, composer2, 27654, 32);

            WebhookEditorPanel.renderPanelEntry(
                "Color",
                ComposableLambdaKt.rememberComposableLambda(
                    -797411280,
                    true,
                    (Function2) (composer, number) -> WebhookEditorPanel.renderContentFallback(
                        webhookEditorState, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                54
            );
            WebhookEditorPanel.renderPanelEntry(
                "Timestamp",
                ComposableLambdaKt.rememberComposableLambda(
                    -1144932071,
                    true,
                    (Function2) (composer, number) -> WebhookEditorPanel.renderContent(
                        webhookEditorState, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                54
            );

            String embedAuthor = webhookEditorState.getEmbedAuthorName();
            boolean changedAuthor = composer2.changedInstance(webhookEditorState);
            Object cachedAuthorCb = composer2.rememberedValue();
            Function1 authorCallback;
            if (!changedAuthor && cachedAuthorCb != Composer.Companion.getEmpty()) {
                authorCallback = (Function1) cachedAuthorCb;
            } else {
                authorCallback = str -> WebhookEditorPanel.resolveAccountNameLatest(webhookEditorState, (String) str);
                composer2.updateRememberedValue(authorCallback);
            }
            boolean changedAuthorFocus = composer2.changedInstance(webhookEditorState);
            Object cachedAuthorFocus = composer2.rememberedValue();
            Function0 authorFocusAction;
            if (!changedAuthorFocus && cachedAuthorFocus != Composer.Companion.getEmpty()) {
                authorFocusAction = (Function0) cachedAuthorFocus;
            } else {
                authorFocusAction = () -> WebhookEditorPanel.resolveAccountNameFallback(webhookEditorState);
                composer2.updateRememberedValue(authorFocusAction);
            }
            WebhookEditorPanel.renderPanelAlt("Author Name", embedAuthor, authorCallback, "Optional", false, false, authorFocusAction, composer2, 3078, 48);

            String embedFooter = webhookEditorState.getEmbedFooterText();
            boolean changedFooter = composer2.changedInstance(webhookEditorState);
            Object cachedFooterCb = composer2.rememberedValue();
            Function1 footerCallback;
            if (!changedFooter && cachedFooterCb != Composer.Companion.getEmpty()) {
                footerCallback = (Function1) cachedFooterCb;
            } else {
                footerCallback = str -> WebhookEditorPanel.resolveAccountNameAlt(webhookEditorState, (String) str);
                composer2.updateRememberedValue(footerCallback);
            }
            boolean changedFooterFocus = composer2.changedInstance(webhookEditorState);
            Object cachedFooterFocus = composer2.rememberedValue();
            Function0 footerFocusAction;
            if (!changedFooterFocus && cachedFooterFocus != Composer.Companion.getEmpty()) {
                footerFocusAction = (Function0) cachedFooterFocus;
            } else {
                footerFocusAction = () -> WebhookEditorPanel.resolveAccountNamePrevious(webhookEditorState);
                composer2.updateRememberedValue(footerFocusAction);
            }
            WebhookEditorPanel.renderPanelAlt("Footer Text", embedFooter, footerCallback, "Optional", false, false, footerFocusAction, composer2, 3078, 48);

            String embedImage = webhookEditorState.getEmbedImageUrl();
            boolean changedImage = composer2.changedInstance(webhookEditorState);
            Object cachedImageCb = composer2.rememberedValue();
            Function1 imageCallback;
            if (!changedImage && cachedImageCb != Composer.Companion.getEmpty()) {
                imageCallback = (Function1) cachedImageCb;
            } else {
                imageCallback = str -> WebhookEditorPanel.resolveAccountNameExtra(webhookEditorState, (String) str);
                composer2.updateRememberedValue(imageCallback);
            }
            WebhookEditorPanel.renderPanelAlt("Image URL", embedImage, imageCallback, "Optional", false, false, null, composer2, 3078, 112);

            String embedThumb = webhookEditorState.getEmbedThumbnailUrl();
            boolean changedThumb = composer2.changedInstance(webhookEditorState);
            Object cachedThumbCb = composer2.rememberedValue();
            Function1 thumbCallback;
            if (!changedThumb && cachedThumbCb != Composer.Companion.getEmpty()) {
                thumbCallback = (Function1) cachedThumbCb;
            } else {
                thumbCallback = str -> WebhookEditorPanel.resolveAccountNameFallback(webhookEditorState, (String) str);
                composer2.updateRememberedValue(thumbCallback);
            }
            WebhookEditorPanel.renderPanelAlt("Thumbnail URL", embedThumb, thumbCallback, "Optional", false, false, null, composer2, 3078, 112);

            WebhookEditorPanel.renderPanelEntry(
                "Attach Screenshot",
                ComposableLambdaKt.rememberComposableLambda(
                    -128711944,
                    true,
                    (Function2) (composer, number) -> WebhookEditorPanel.renderContentSecondary(
                        webhookEditorState, (Composer) composer, ((Number) number).intValue()
                    ),
                    composer2,
                    54
                ),
                composer2,
                54
            );
            if (webhookEditorState.isEmbedShowScreenshot()) {
                composer2.startReplaceGroup(1488999894);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                    "Captures the current frame on send and uses it as the embed image (overrides Image URL).",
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
}
