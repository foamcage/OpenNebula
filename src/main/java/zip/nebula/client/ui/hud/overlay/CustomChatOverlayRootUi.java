package zip.nebula.client.ui.hud.overlay;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.ranges.RangesKt;
import zip.nebula.client.feature.visuals.hud.ChatLook;
import zip.nebula.client.feature.visuals.hud.ChatMessageEntry;
import zip.nebula.client.feature.visuals.hud.ChatTextLayoutCache;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;

final class CustomChatOverlayRootUi {

    private CustomChatOverlayRootUi() {
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderChatOverlayRoot(Composer composer, int changed) {
        Composer primaryComposer = composer.startRestartGroup(-115410782);
        if (primaryComposer.shouldExecute(changed != 0, changed & 1)) {
            ChatLook uiState = CustomChatFeature.INSTANCE.getUiState();
            List uiStatePrimary = CustomChatFeature.INSTANCE.getUiStatePrimary();
            List visibleList = uiStatePrimary.subList(
                0, RangesKt.coerceAtMost(CustomChatFeature.INSTANCE.getCountState(), uiStatePrimary.size())
            );
            List uiStateAux = CustomChatFeature.INSTANCE.getUiStateAux();
            float progressState = CustomChatFeature.INSTANCE.getProgressState();
            float dpSize = ComposeUnits.dp(2.0F * progressState);
            Modifier fillMod = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getBottomStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, boxPolicy, fillMod);
            Modifier widthMod = ComposeLayout.width(
                Modifier.Companion, ComposeUnits.dp(CustomChatFeature.INSTANCE.getProgressStateExtra())
            );
            Function1 onGraphicsLayer = ComposeStateUtils.remember(
                primaryComposer,
                () -> (Function1) scope ->
                    CustomChatOverlayUi.resolveCustomChatFeature(CustomChatFeature.INSTANCE, (GraphicsLayerScope) scope)
            );
            Modifier chatCardMod = ClipKt.clip(
                CustomChatOverlayUi.rememberUiValue(
                    GraphicsLayerModifierKt.graphicsLayer(widthMod, onGraphicsLayer),
                    uiState, primaryComposer, ChatLook.COUNT << 3
                ),
                CustomChatOverlayUi.CORNER_SHAPE
            );
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), primaryComposer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, colPolicy, chatCardMod);
            if (visibleList.isEmpty() && uiStateAux.isEmpty() && !CustomChatFeature.INSTANCE.isUiStateExtra()) {
                primaryComposer.startReplaceGroup(-720963268);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-721337097);
                Modifier innerCardMod = ClipKt.clip(
                    CustomChatOverlayUi.rememberUiValueAlt(
                        ComposeLayout.paddingLTRB(
                            ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                            dpSize, dpSize, dpSize, 0.0F, 8
                        ),
                        progressState, primaryComposer, 0
                    ),
                    CustomChatOverlayUi.PRIMARY_CORNER_SHAPE
                );
                MeasurePolicy innerColPolicy = ColumnKt.columnMeasurePolicy(
                    Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), primaryComposer, 0
                );
                ComposeLayoutHelpers.beginLayoutNode(primaryComposer, innerColPolicy, innerCardMod);
                if (!visibleList.isEmpty()) {
                    primaryComposer.startReplaceGroup(830657857);
                    CustomChatOverlayUi.renderSection(
                        uiState, visibleList, progressState, dpSize, primaryComposer, ChatLook.COUNT
                    );
                    primaryComposer.endReplaceGroup();
                } else if (CustomChatFeature.INSTANCE.isUiStateExtra()) {
                    primaryComposer.startReplaceGroup(830660678);
                    CustomChatOverlayUi.renderSection(dpSize, primaryComposer, 0);
                    primaryComposer.endReplaceGroup();
                } else {
                    primaryComposer.startReplaceGroup(-19306419);
                    primaryComposer.endReplaceGroup();
                }
                primaryComposer.startReplaceGroup(830661928);
                for (ChatMessageEntry auxEntry : (Iterable<ChatMessageEntry>) uiStateAux) {
                    CustomChatOverlayUi.renderSection(
                        auxEntry, uiState, dpSize, primaryComposer,
                        ChatMessageEntry.COUNT | ChatLook.COUNT << 3
                    );
                }
                primaryComposer.endReplaceGroup();
                primaryComposer.endNode();
                primaryComposer.endReplaceGroup();
            }
            if (CustomChatFeature.INSTANCE.isUiStateExtra()) {
                primaryComposer.startReplaceGroup(1777859494);
                CustomChatOverlayUi.renderSectionAlt(uiState, progressState, dpSize, primaryComposer, ChatLook.COUNT);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-720899780);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
            if (CustomChatFeature.INSTANCE.isUiStateFallback()) {
                primaryComposer.startReplaceGroup(-145374547);
                ChatCommandSuggestionsOverlay.renderSuggestionsOverlay(uiState, primaryComposer, ChatLook.COUNT);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-211627322);
                primaryComposer.endReplaceGroup();
            }
            if (CustomChatFeature.INSTANCE.isUiStateExtra()) {
                primaryComposer.startReplaceGroup(-145373108);
                CustomChatOverlayUi.renderSectionAlt(uiState, primaryComposer, ChatLook.COUNT);
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-211583674);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, number) -> CustomChatOverlayUi.renderContent(
                changed, (Composer) recomposer, ((Number) number).intValue()
            ));
        }
    }

    static Unit populateChatItems(List list, ChatLook chatLook, LazyListScope lazyListScope) {
        Function1 keyFn = entry -> CustomChatOverlayUi.resolveTarget((ChatMessageEntry) entry);
        lazyListScope.items(
            list.size(),
            new PrimaryActionEntry(keyFn, list),
            new ActionEntry(FallbackHolder.INSTANCE, list),
            (Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new AndroidxCompose(list, chatLook))
        );
        return Unit.INSTANCE;
    }

    static final class ActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        ActionEntry(Function1 primaryTransformCallback, List primaryItems) {
            this.transformCallback = primaryTransformCallback;
            this.items = primaryItems;
        }

        @Override
        public Object invoke(Object entry) {
            return this.transformCallback.invoke(this.items.get(((Number) entry).intValue()));
        }
    }

    static final class PrimaryActionEntry implements Function1 {

        public final Function1 transformCallback;

        public final List items;

        PrimaryActionEntry(Function1 primaryTransformCallback, List primaryItems) {
            this.transformCallback = primaryTransformCallback;
            this.items = primaryItems;
        }

        @Override
        public Object invoke(Object entry) {
            return this.transformCallback.invoke(this.items.get(((Number) entry).intValue()));
        }
    }

    static final class PrimaryHolder implements DisposableEffectResult {

        public final ChatTextLayoutCache clientClass;

        PrimaryHolder(ChatTextLayoutCache chatTextLayoutCache) {
            this.clientClass = chatTextLayoutCache;
        }

        @Override
        public void dispose() {
            this.clientClass.resetState();
        }
    }

    static final class SecondaryHolder implements DisposableEffectResult {

        public final ChatMessageEntry clientClass;

        SecondaryHolder(ChatMessageEntry chatEntry) {
            this.clientClass = chatEntry;
        }

        @Override
        public void dispose() {
            this.clientClass.setLayoutCoords(null);
        }
    }

    static final class FallbackHolder implements Function1 {

        static final FallbackHolder INSTANCE = new FallbackHolder();

        @Override
        public Object invoke(Object entry) {
            return null;
        }
    }

    static final class AndroidxCompose implements Function4 {

        public final List items;

        public final ChatLook clientClass;

        AndroidxCompose(List primaryItems, ChatLook chatLook) {
            this.items = primaryItems;
            this.clientClass = chatLook;
        }

        @Composable
        public void renderSection(LazyItemScope lazyItemScope, int itemIndex, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(itemIndex) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(
                        802480018, index, -1,
                        "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)"
                    );
                }
                int count = 14 & index;
                ChatMessageEntry chatMessageEntry = (ChatMessageEntry) this.items.get(itemIndex);
                composer.startReplaceGroup(-469692545);
                CustomChatOverlayUi.renderSectionPrimary(
                    chatMessageEntry, this.clientClass, composer,
                    ChatMessageEntry.COUNT | 14 & count >> 3 | ChatLook.COUNT << 3
                );
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }

        @Override
        public Object invoke(Object entry, Object primaryEntry, Object secondaryEntry, Object activeEntry) {
            this.renderSection(
                (LazyItemScope) entry,
                ((Number) primaryEntry).intValue(),
                (Composer) secondaryEntry,
                ((Number) activeEntry).intValue()
            );
            return Unit.INSTANCE;
        }
    }
}
