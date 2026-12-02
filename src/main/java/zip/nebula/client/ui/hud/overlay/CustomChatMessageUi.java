package zip.nebula.client.ui.hud.overlay;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.SpacerKt;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.DisposableEffectScope;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.layout.LayoutCoordinates;
import androidx.compose.ui.layout.LayoutModifierKt;
import androidx.compose.ui.layout.Measurable;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.layout.MeasureScope;
import androidx.compose.ui.layout.OnPlacedModifierKt;
import androidx.compose.ui.layout.OnRemeasuredModifierKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.unit.Constraints;
import androidx.compose.ui.unit.IntSize;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.Iterator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix3x2fStack;
import zip.nebula.client.feature.visuals.hud.ChatChannelTab;
import zip.nebula.client.feature.visuals.hud.ChatLook;
import zip.nebula.client.feature.visuals.hud.ChatMessageEntry;
import zip.nebula.client.feature.visuals.hud.ChatTextLayoutCache;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.player.MinecraftAccessor;

final class CustomChatMessageUi {

    private CustomChatMessageUi() {
    }

    private static int dirtyFlag(Composer composer, int flags, int stabilityMask, Object value, int trueBit, int falseBit) {
        boolean changed = (flags & stabilityMask) == 0 ? composer.changed(value) : composer.changedInstance(value);
        return changed ? trueBit : falseBit;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderMessageListSection(
        ChatLook chatLook, List list, float dimension, float primaryDimension, Composer composer, int changed
    ) {
        Composer primaryComposer = composer.startRestartGroup(1402885726);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | dirtyFlag(primaryComposer, changed, 8, chatLook, 4, 2);
        }
        if ((changed & 48) == 0) {
            index |= dirtyFlag(primaryComposer, changed, 64, list, 32, 16);
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(dimension) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changed(primaryDimension) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            Function1 onPlaced = ComposeStateUtils.remember(
                primaryComposer,
                () -> (Function1) coords ->
                    CustomChatOverlayUi.resolveCustomChatFeatureAlt(CustomChatFeature.INSTANCE, (LayoutCoordinates) coords)
            );
            Function1 onGraphicsLayer = ComposeStateUtils.remember(
                primaryComposer,
                () -> (Function1) scope ->
                    CustomChatOverlayUi.resolveCustomChatFeaturePrimary(CustomChatFeature.INSTANCE, (GraphicsLayerScope) scope)
            );
            Modifier containerMod = ComposeLayout.heightIn(
                CustomChatOverlayUi.resolveModifier(
                    GraphicsLayerModifierKt.graphicsLayer(
                        OnPlacedModifierKt.onPlaced(Modifier.Companion, onPlaced), onGraphicsLayer
                    )
                ),
                0.0F,
                ComposeUnits.dp(CustomChatFeature.INSTANCE.getProgressStateAux()),
                1
            );
            MeasurePolicy boxPolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, boxPolicy, containerMod);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;
            Modifier listMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            LazyListState chatListState = CustomChatFeature.INSTANCE.getLazyListState();
            float startPad = ComposeUnits.dp(ComposeUnits.dp(5.0F) - primaryDimension);
            float topPad = ComposeUnits.dp(CustomChatFeature.INSTANCE.getProgressStateNext());
            float endPad = ComposeUnits.dp(ComposeUnits.dp(9.0F) - primaryDimension);
            float bottomPad = ComposeUnits.dp(CustomChatFeature.INSTANCE.getProgressStateNext());
            PaddingValues paddingValues = ComposeUiReflectBridge.PaddingKt_PaddingValues_a9UjIt4(
                startPad, topPad, endPad, bottomPad
            );
            boolean listDirty = ((index & 112) == 32 || ((index & 64) != 0 && primaryComposer.changedInstance(list)))
                | ((index & 14) == 4 || ((index & 8) != 0 && primaryComposer.changedInstance(chatLook)));
            Function1 listContent = ComposeStateUtils.remember(
                primaryComposer, listDirty,
                () -> (Function1) scope -> CustomChatOverlayUi.resolveItems(list, chatLook, (LazyListScope) scope)
            );
            LazyDslKt.LazyColumn(
                listMod, chatListState, paddingValues, true,
                null, null, null, false, null, null, listContent, primaryComposer, 12585990, 0, 880
            );
            if (CustomChatFeature.INSTANCE.isUiStateExtra()) {
                primaryComposer.startReplaceGroup(127257952);
                Modifier matchParent = boxScope.matchParentSize(Modifier.Companion);
                Function1 scrollbarLayer = ComposeStateUtils.remember(
                    primaryComposer, (index & 896) == 256,
                    () -> (Function1) scope -> CustomChatOverlayUi.resolveFactor(dimension, (GraphicsLayerScope) scope)
                );
                CustomChatPopupUi.renderChatScrollbar(
                    GraphicsLayerModifierKt.graphicsLayer(matchParent, scrollbarLayer), primaryComposer, 0
                );
                primaryComposer.endReplaceGroup();
            } else {
                primaryComposer.startReplaceGroup(-349901590);
                primaryComposer.endReplaceGroup();
            }
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> CustomChatOverlayUi.renderContent(
                chatLook, list, dimension, primaryDimension, changed,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderEmptyChannelHint(float dimension, Composer composer, int changed) {
        Composer primaryComposer = composer.startRestartGroup(166911729);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | (primaryComposer.changed(dimension) ? 4 : 2);
        }
        if (primaryComposer.shouldExecute((index & 3) != 2, index & 1)) {
            ChatChannelTab currentTab = CustomChatFeature.INSTANCE.getUiStateSecondary();
            androidx.compose.runtime.State progressState = (androidx.compose.runtime.State) ComposeStateUtils.remember(
                primaryComposer, () -> SnapshotStateKt.derivedStateOf((Function0) CustomChatOverlayUi::resolveFactor)
            );
            String emptyLabel = currentTab == ChatChannelTab.All
                ? "No messages"
                : "Nothing in " + currentTab.getLabel();
            Function1 alphaLayer = (Function1) ComposeStateUtils.remember(
                primaryComposer,
                () -> (Function1) scope ->
                    CustomChatOverlayUi.resolveGraphicsLayerScope((GraphicsLayerScope) scope)
            );
            Modifier clippedMod = CustomChatOverlayUi.resolveModifierExtra(
                GraphicsLayerModifierKt.graphicsLayer(
                    ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), alphaLayer
                ),
                progressState
            );
            float startPad = ComposeUnits.dp(ComposeUnits.dp(5.0F) - dimension);
            float endPad = ComposeUnits.dp(ComposeUnits.dp(9.0F) - dimension);
            Modifier paddedMod = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(
                clippedMod, startPad, ComposeUnits.dp(2.0F), endPad, ComposeUnits.dp(2.0F)
            );
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                emptyLabel,
                CustomChatOverlayUi.valueWithDefaults(
                    ComposeLayout.height(paddedMod, ComposeUnits.dp(12.0F)), 0L, 1, null
                ),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.onSurface(primaryComposer, 6), 0.6F),
                null, 0L, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null,
                CustomChatOverlayUi.labelTextStyle, primaryComposer, 0, 12582912, 131064
            );
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> CustomChatOverlayUi.renderContent(
                dimension, changed, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderLazyMessageRow(ChatMessageEntry entry, ChatLook chatLook, Composer composer, int changed) {
        Composer primaryComposer = composer.startRestartGroup(1124446992);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | dirtyFlag(primaryComposer, changed, 8, entry, 4, 2);
        }
        if ((changed & 48) == 0) {
            index |= dirtyFlag(primaryComposer, changed, 64, chatLook, 32, 16);
        }
        if (primaryComposer.shouldExecute((index & 19) != 18, index & 1)) {
            boolean entryValDirty = (index & 14) == 4 || ((index & 8) != 0 && primaryComposer.changed(entry));
            androidx.compose.runtime.State heightRatioState = (androidx.compose.runtime.State) ComposeStateUtils.remember(
                primaryComposer, entryValDirty,
                () -> SnapshotStateKt.derivedStateOf(
                    (Function0) () -> CustomChatOverlayUi.resolveFactorAlt(entry, CustomChatFeature.INSTANCE)
                )
            );
            androidx.compose.runtime.State opacityState = (androidx.compose.runtime.State) ComposeStateUtils.remember(
                primaryComposer, entryValDirty,
                () -> SnapshotStateKt.derivedStateOf(
                    (Function0) () -> CustomChatOverlayUi.resolveFactorPrimary(entry, CustomChatFeature.INSTANCE)
                )
            );
            Modifier clippedMod = CustomChatOverlayUi.resolveModifierExtra(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), heightRatioState
            );
            boolean entryInstDirty = (index & 14) == 4 || ((index & 8) != 0 && primaryComposer.changedInstance(entry));
            Function1 sizeCallback = (Function1) ComposeStateUtils.remember(
                primaryComposer, entryInstDirty,
                () -> (Function1) intSize -> CustomChatOverlayUi.resolveTarget(entry, (IntSize) intSize)
            );
            Modifier sizedMod = OnRemeasuredModifierKt.onSizeChanged(clippedMod, sizeCallback);
            renderMessageByFont(
                entry, chatLook, opacityState, sizedMod, primaryComposer,
                ChatMessageEntry.COUNT | 14 & index | ChatLook.COUNT << 3 | 112 & index
            );
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> CustomChatOverlayUi.renderContentExtra(
                entry, chatLook, changed, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderPinnedMessageRow(
        ChatMessageEntry entry, ChatLook chatLook, float dimension, Composer composer, int changed
    ) {
        Composer primaryComposer = composer.startRestartGroup(-2100912603);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | dirtyFlag(primaryComposer, changed, 8, entry, 4, 2);
        }
        if ((changed & 48) == 0) {
            index |= dirtyFlag(primaryComposer, changed, 64, chatLook, 32, 16);
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(dimension) ? 256 : 128;
        }
        if (primaryComposer.shouldExecute((index & 147) != 146, index & 1)) {
            androidx.compose.runtime.State opacityState = (androidx.compose.runtime.State) ComposeStateUtils.remember(
                primaryComposer, () -> SnapshotStateKt.derivedStateOf((Function0) CustomChatOverlayUi::resolveFactorPrimary)
            );
            float startPad = ComposeUnits.dp(ComposeUnits.dp(5.0F) - dimension);
            float endPad = ComposeUnits.dp(ComposeUnits.dp(9.0F) - dimension);
            Modifier paddedMod = ComposeUiReflectBridge.PaddingKt_padding_qDBjuR0(
                ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1),
                startPad, ComposeUnits.dp(2.0F), endPad, ComposeUnits.dp(2.0F)
            );
            renderMessageByFont(
                entry, chatLook, opacityState, paddedMod, primaryComposer,
                384 | ChatMessageEntry.COUNT | 14 & index | ChatLook.COUNT << 3 | 112 & index
            );
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> CustomChatOverlayUi.renderContent(
                entry, chatLook, dimension, changed, (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderMessageByFont(
        ChatMessageEntry entry,
        ChatLook chatLook,
        androidx.compose.runtime.State opacityState,
        Modifier modifier,
        Composer composer,
        int changed
    ) {
        Composer primaryComposer = composer.startRestartGroup(-1930557141);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | dirtyFlag(primaryComposer, changed, 8, entry, 4, 2);
        }
        if ((changed & 48) == 0) {
            index |= dirtyFlag(primaryComposer, changed, 64, chatLook, 32, 16);
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(opacityState) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changed(modifier) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            int subFlags = ChatMessageEntry.COUNT | 14 & index | ChatLook.COUNT << 3 | 112 & index | 896 & index | 7168 & index;
            switch (chatLook.getFont()) {
                case Nebula -> {
                    primaryComposer.startReplaceGroup(160463990);
                    renderNebulaMessage(entry, chatLook, opacityState, modifier, primaryComposer, subFlags);
                    primaryComposer.endReplaceGroup();
                }
                case Minecraft -> {
                    primaryComposer.startReplaceGroup(160466361);
                    renderMinecraftMessage(entry, chatLook, opacityState, modifier, primaryComposer, subFlags);
                    primaryComposer.endReplaceGroup();
                }
                default -> {
                    primaryComposer.startReplaceGroup(160462647);
                    primaryComposer.endReplaceGroup();
                    throw new NoWhenBranchMatchedException();
                }
            }
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> CustomChatOverlayUi.renderContentAlt(
                entry, chatLook, opacityState, modifier, changed,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderNebulaMessage(
        ChatMessageEntry entry,
        ChatLook chatLook,
        androidx.compose.runtime.State opacityState,
        Modifier modifier,
        Composer composer,
        int changed
    ) {
        Composer primaryComposer = composer.startRestartGroup(-1226178145);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | dirtyFlag(primaryComposer, changed, 8, entry, 4, 2);
        }
        if ((changed & 48) == 0) {
            index |= dirtyFlag(primaryComposer, changed, 64, chatLook, 32, 16);
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(opacityState) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changed(modifier) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            int lineHeight = chatLook.getLineHeight();
            TextStyle textStyle = (TextStyle) ComposeStateUtils.remember(
                primaryComposer,
                primaryComposer.changed(lineHeight),
                () -> ComposeTextUnitReflectBridge.TextStyle_copy_p1EtxEg$default(
                    NebulaTypography.INSTANCE.getBODY_STYLE(), 0L, TextUnitKt.getSp(9), null, null, null, null,
                    null, 0L, null, null, null, 0L, null, null, null, 0, 0,
                    TextUnitKt.getSp(chatLook.getLineHeight()), null, null, null, 0, 0, null, 16646141, null
                )
            );
            Function1 onGraphicsLayer = ComposeStateUtils.remember(
                primaryComposer, (index & 896) == 256,
                () -> (Function1) scope ->
                    CustomChatOverlayUi.getStateHolder(opacityState, (GraphicsLayerScope) scope)
            );
            Modifier layerMod = GraphicsLayerModifierKt.graphicsLayer(modifier, onGraphicsLayer);
            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), primaryComposer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(primaryComposer, colPolicy, layerMod);
            primaryComposer.startReplaceGroup(1242420472);
            for (ChatTextLayoutCache layoutCache : (Iterable<ChatTextLayoutCache>) entry.getItemsAlt()) {
                primaryComposer.startMovableGroup(1242421278, layoutCache);
                CustomChatOverlayUiSections.renderSectionSecondary(
                    layoutCache, textStyle, primaryComposer, ChatTextLayoutCache.COMPOSE_STABILITY
                );
                primaryComposer.endMovableGroup();
            }
            primaryComposer.endReplaceGroup();
            primaryComposer.endNode();
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> CustomChatOverlayUi.renderContentPrimary(
                entry, chatLook, opacityState, modifier, changed,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    static void renderMinecraftMessage(
        ChatMessageEntry entry,
        ChatLook chatLook,
        androidx.compose.runtime.State opacityState,
        Modifier modifier,
        Composer composer,
        int changed
    ) {
        Composer primaryComposer = composer.startRestartGroup(147454605);
        int index = changed;
        if ((changed & 6) == 0) {
            index = changed | dirtyFlag(primaryComposer, changed, 8, entry, 4, 2);
        }
        if ((changed & 48) == 0) {
            index |= dirtyFlag(primaryComposer, changed, 64, chatLook, 32, 16);
        }
        if ((changed & 384) == 0) {
            index |= primaryComposer.changed(opacityState) ? 256 : 128;
        }
        if ((changed & 3072) == 0) {
            index |= primaryComposer.changed(modifier) ? 2048 : 1024;
        }
        if (primaryComposer.shouldExecute((index & 1171) != 1170, index & 1)) {
            boolean entryDirty = (index & 14) == 4 || ((index & 8) != 0 && primaryComposer.changedInstance(entry));
            boolean lookDirty = (index & 112) == 32 || ((index & 64) != 0 && primaryComposer.changedInstance(chatLook));
            Function1 disposeEffect = ComposeStateUtils.remember(
                primaryComposer, entryDirty,
                () -> (Function1) scope ->
                    CustomChatOverlayUi.createDisposableEffectResultAlt(entry, (DisposableEffectScope) scope)
            );
            EffectsKt.DisposableEffect(entry, disposeEffect, primaryComposer, ChatMessageEntry.COUNT | 14 & index);
            Function3 layoutMeasure = ComposeStateUtils.remember(
                primaryComposer, entryDirty | lookDirty,
                () -> (Function3) (measureScope, measurable, constraints) -> CustomChatOverlayUi.resolveMeasureResult(
                    entry, chatLook, (MeasureScope) measureScope, (Measurable) measurable, (Constraints) constraints
                )
            );
            Function1 onPlaced = (Function1) ComposeStateUtils.remember(
                primaryComposer, entryDirty,
                () -> (Function1) coords ->
                    CustomChatOverlayUi.resolveTargetSecondary(entry, (LayoutCoordinates) coords)
            );
            Modifier placedMod = OnPlacedModifierKt.onPlaced(LayoutModifierKt.layout(modifier, layoutMeasure), onPlaced);
            boolean drawDirty = ((index & 896) == 256) | lookDirty | entryDirty;
            Function3 guiDraw = (Function3) ComposeStateUtils.remember(
                primaryComposer, drawDirty,
                () -> (Function3) (graphics, w, h) -> CustomChatOverlayUi.getStateHolder(
                    opacityState, chatLook, entry, (GuiGraphicsExtractor) graphics,
                    KotlinReflectBridge.unboxFloat(w), KotlinReflectBridge.unboxFloat(h)
                )
            );
            SpacerKt.Spacer(ComposeGuiBridge.resolveModifierAlt(placedMod, guiDraw), primaryComposer, 0);
        } else {
            primaryComposer.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = primaryComposer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope((Function2) (recomposer, rechanged) -> CustomChatOverlayUi.renderContentSecondary(
                entry, chatLook, opacityState, modifier, changed,
                (Composer) recomposer, ((Number) rechanged).intValue()
            ));
        }
    }

    static Unit drawMinecraftMessageLines(
        androidx.compose.runtime.State opacityState,
        ChatLook chatLook,
        ChatMessageEntry entry,
        GuiGraphicsExtractor graphics
    ) {
        int argbWhite = ARGB.white(KotlinReflectBridge.unboxFloat(opacityState.getValue()));
        if (ARGB.alpha(argbWhite) < 4) {
            return Unit.INSTANCE;
        }
        Matrix3x2fStack matrixStack = graphics.pose();
        matrixStack.pushMatrix();
        matrixStack.scale(chatLook.getScale());
        Iterator it = entry.getItems().iterator();
        int lineIdx = 0;
        while (it.hasNext()) {
            int row = lineIdx++;
            FormattedCharSequence line = (FormattedCharSequence) it.next();
            graphics.text(
                MinecraftAccessor.getInstance().font,
                line,
                0,
                row * chatLook.getLineHeight() + chatLook.getTextTop(),
                argbWhite,
                true
            );
        }
        matrixStack.popMatrix();
        return Unit.INSTANCE;
    }
}
