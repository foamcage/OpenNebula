package zip.nebula.client.ui.widget.surface;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.shape.RoundedCornerShape;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.ClipKt;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.layout.MeasurePolicy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.jvm.internal.Reflection;
import zip.nebula.client.config.setting.Setting;
import zip.nebula.client.config.setting.SettingUiState;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class SettingPanelItemBuilder {

    private SettingPanelItemBuilder() {
    }

    public static void appendSettingItems(
        LazyListScope lazyListScope,
        String groupKey,
        List items,
        float bottomPadding,
        Setting highlightedSetting
    ) {
        Map<String, Integer> occurrences = new HashMap<>();
        List<SettingItemKey> itemKeys = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(items, 10));
        for (Object rawItem : items) {
            SettingUiState uiState = (SettingUiState) rawItem;
            String name = uiState.getSetting().getName();
            int count = occurrences.merge(name, 1, Integer::sum);
            itemKeys.add(new SettingItemKey(groupKey, name, count));
        }

        Function1 keyProvider = new SettingItemKeyLambda(itemKeys);
        Function1 contentTypeProvider = new SettingContentTypeLambda(items);
        Function4 itemRenderer = ComposableLambdaKt.composableLambdaInstance(
            2039820996,
            true,
            new SettingItemsIndexedLambda(items, items, highlightedSetting, bottomPadding)
        );
        lazyListScope.items(items.size(), keyProvider, contentTypeProvider, itemRenderer);
    }

    public static void renderSettingCardContainer(
        boolean isFirstItem,
        boolean isLastItem,
        boolean showTopDivider,
        boolean isHighlighted,
        Modifier modifier,
        Function2 content,
        Composer composer2,
        int idx,
        int defaultFlags
    ) {
        composer2 = composer2.startRestartGroup(-786332562);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(isFirstItem) ? 4 : 2);
        }
        if ((idx & 48) == 0) {
            index |= composer2.changed(isLastItem) ? 32 : 16;
        }
        if ((idx & 384) == 0) {
            index |= composer2.changed(showTopDivider) ? 256 : 128;
        }
        if ((idx & 3072) == 0) {
            index |= composer2.changed(isHighlighted) ? 2048 : 1024;
        }
        if ((defaultFlags & 16) != 0) {
            index |= 24576;
        } else if ((idx & 24576) == 0) {
            index |= composer2.changed(modifier) ? 16384 : 8192;
        }
        if ((idx & 196608) == 0) {
            index |= composer2.changedInstance(content) ? 131072 : 65536;
        }
        if (composer2.shouldExecute((index & 74899) != 74898, index & 1)) {
            if ((defaultFlags & 16) != 0) {
                modifier = Modifier.Companion;
            }
            float topCorner = isFirstItem ? SettingPanelRenderer.ROW_CORNER_RADIUS : ComposeUnits.dp(0.0F);
            float bottomCorner = isLastItem ? SettingPanelRenderer.ROW_CORNER_RADIUS : ComposeUnits.dp(0.0F);
            RoundedCornerShape cardShape = ComposeGraphics.roundedCornerShapeCorners(
                topCorner, topCorner, bottomCorner, bottomCorner
            );
            long dividerColor = ThemeColors.INSTANCE.divider(composer2, 6);

            long highlightTarget;
            if (isHighlighted) {
                composer2.startReplaceGroup(248670368);
                highlightTarget = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.primary(composer2, 6), 0.1F);
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(248671321);
                composer2.endReplaceGroup();
                highlightTarget = ComposeGraphics.colorTransparent();
            }
            State highlightColorState = ComposeUiReflectBridge.SingleValueAnimationKt_animateColorAsState_euL9pac(
                highlightTarget, ComposeInteraction.tween(300, 0, null, 6), null, null, composer2, 48, 12
            );

            Modifier bgMod = ComposeGraphics.backgroundDefault(
                ComposeGraphics.backgroundDefault(
                    ClipKt.clip(ComposeLayout.fillMaxWidth(modifier, 0.0F, 1), cardShape),
                    ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.overlay(composer2, 6), 0.03F),
                    null, 2
                ),
                ComposeGraphics.colorUnbox((Color) highlightColorState.getValue()),
                null, 2
            );
            boolean borderDepsChanged = (index & 14) == 4 | (index & 112) == 32 | composer2.changed(dividerColor);
            Object cachedDrawCb = composer2.rememberedValue();
            if (borderDepsChanged || cachedDrawCb == Composer.Companion.getEmpty()) {
                Function1 drawCb = drawScope -> drawCardSideBorders(
                    isFirstItem, isLastItem, dividerColor, (ContentDrawScope) drawScope
                );
                composer2.updateRememberedValue(drawCb);
                cachedDrawCb = drawCb;
            }
            Modifier drawnMod = DrawModifierKt.drawWithContent(bgMod, (Function1) cachedDrawCb);

            MeasurePolicy colPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer2, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer2, colPolicy, drawnMod);

            if (showTopDivider) {
                composer2.startReplaceGroup(-1082915280);
                Modifier dividerMod = ComposeLayout.paddingHVDefault(
                    ComposeLayout.height(
                        ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), ComposeUnits.dp(1.0F)
                    ),
                    ComposeUnits.dp(20.0F), 0.0F, 2
                );
                BoxKt.Box(
                    ComposeGraphics.backgroundDefault(dividerMod, ThemeColors.INSTANCE.divider(composer2, 6), null, 2),
                    composer2, 0
                );
                composer2.endReplaceGroup();
            } else {
                composer2.startReplaceGroup(-1082675030);
                composer2.endReplaceGroup();
            }

            content.invoke(composer2, 14 & index >> 15);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            final Modifier capMod = modifier;
            scopeUpdateScope.updateScope((Function2) (composer, number) -> {
                renderSettingCardContainer(
                    isFirstItem, isLastItem, showTopDivider, isHighlighted, capMod, content,
                    (Composer) composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), defaultFlags
                );
                return Unit.INSTANCE;
            });
        }
    }

    public static Unit drawCardSideBorders(
        boolean isFirstItem,
        boolean isLastItem,
        long borderColor,
        ContentDrawScope contentDrawScope
    ) {
        contentDrawScope.drawContent();
        float strokePx = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(
            contentDrawScope, ComposeUnits.dp(1.0F)
        );
        float radiusPx = ComposeGraphicsReflectBridge.ContentDrawScope_toPx_0680j_4(
            contentDrawScope, SettingPanelRenderer.ROW_CORNER_RADIUS
        );
        float topY = isFirstItem ? 0.0F : -2.0F * radiusPx;
        long canvasSize = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
        float canvasHeight = Float.intBitsToFloat((int) (canvasSize & 0xFFFFFFFFL));
        float bottomY = isLastItem ? canvasHeight : canvasHeight + 2.0F * radiusPx;

        float rectX = strokePx / 2.0F;
        float rectY = topY + strokePx / 2.0F;
        long topLeft = ComposeUnits.offset(
            ((long) Float.floatToRawIntBits(rectX)) << 32 | ((long) Float.floatToRawIntBits(rectY)) & 0xFFFFFFFFL
        );

        float rectW = Float.intBitsToFloat((int) (canvasSize >> 32)) - strokePx;
        float rectH = bottomY - topY - strokePx;
        long rectSize = ComposeUnits.sizeRaw(
            ((long) Float.floatToRawIntBits(rectW)) << 32 | ((long) Float.floatToRawIntBits(rectH)) & 0xFFFFFFFFL
        );

        long insetRadiusBits = (long) Float.floatToRawIntBits(radiusPx - strokePx / 2.0F);
        long cornerRadius = ComposeUnits.cornerRadius(insetRadiusBits << 32 | insetRadiusBits & 0xFFFFFFFFL);
        Stroke stroke = KotlinReflectBridge.newSynthetic(
            Stroke.class,
            "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V",
            strokePx, 0.0F, 0, 0, null, 30, null
        );
        ComposeGraphics.drawRoundRect(
            contentDrawScope, borderColor, topLeft, rectSize, cornerRadius, stroke, 0.0F, null, 0, 224
        );
        return Unit.INSTANCE;
    }

    public record SettingItemKey(String group, String name, int occurrence) {
    }

    public static final class SettingItemKeyLambda implements Function1 {

        private final List<SettingItemKey> keys;

        public SettingItemKeyLambda(List<SettingItemKey> keys) {
            this.keys = keys;
        }

        @Override
        public Object invoke(Object obj) {
            return this.keys.get(((Number) obj).intValue());
        }
    }

    public static final class SettingContentTypeLambda implements Function1 {

        private final List items;

        public SettingContentTypeLambda(List items) {
            this.items = items;
        }

        @Override
        public Object invoke(Object obj) {
            SettingUiState uiState = (SettingUiState) this.items.get(((Number) obj).intValue());
            return Reflection.getOrCreateKotlinClass(uiState.getClass());
        }
    }

    public static final class SettingItemSlotLambda implements Function2 {

        private final SettingUiState item;

        public SettingItemSlotLambda(SettingUiState item) {
            this.item = item;
        }

        @Override
        public Object invoke(Object obj, Object obj2) {
            Composer composer = (Composer) obj;
            int idx = ((Number) obj2).intValue();
            if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
                SettingPanelRenderer.renderSettingWidget(
                    this.item, ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1), composer, 48, 0
                );
            } else {
                composer.skipToGroupEnd();
            }
            return Unit.INSTANCE;
        }
    }

    public static final class SettingItemsIndexedLambda implements Function4 {

        private final List items;
        private final List visibleItems;
        private final Setting highlightedSetting;
        private final float bottomPadding;

        public SettingItemsIndexedLambda(
            List items,
            List visibleItems,
            Setting highlightedSetting,
            float bottomPadding
        ) {
            this.items = items;
            this.visibleItems = visibleItems;
            this.highlightedSetting = highlightedSetting;
            this.bottomPadding = bottomPadding;
        }

        @Override
        public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
            renderIndexedSettingItem(
                (LazyItemScope) obj,
                ((Number) obj2).intValue(),
                (Composer) obj3,
                ((Number) obj4).intValue()
            );
            return Unit.INSTANCE;
        }

        public void renderIndexedSettingItem(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
            int index = changed;
            if ((changed & 6) == 0) {
                index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
            }
            if ((changed & 48) == 0) {
                index |= composer.changed(idx) ? 32 : 16;
            }
            if (composer.shouldExecute((index & 147) != 146, index & 1)) {
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventStart(
                        2039820996, index, -1, "androidx.compose.foundation.lazy.itemsIndexed.<anonymous> (LazyDsl.kt:215)"
                    );
                }
                SettingUiState settingUiState = (SettingUiState) this.items.get(idx);
                composer.startReplaceGroup(-537118079);
                SettingUiState prevItem = (SettingUiState) CollectionsKt.getOrNull(this.visibleItems, idx - 1);
                boolean isLast = idx == CollectionsKt.getLastIndex(this.visibleItems);
                boolean isFirst = idx == 0;
                boolean showTopDivider = prevItem != null
                    && !(settingUiState instanceof BannerSettingState)
                    && !(prevItem instanceof BannerSettingState);
                boolean isHighlighted = settingUiState.getSetting() == this.highlightedSetting;
                Modifier animatedMod = ComposeUiReflectBridge.LazyItemScope_animateItem$default(
                    lazyItemScope, Modifier.Companion, null, null, null, 7, null
                );
                float endBottomPad = isLast ? this.bottomPadding : ComposeUnits.dp(0.0F);
                renderSettingCardContainer(
                    isFirst,
                    isLast,
                    showTopDivider,
                    isHighlighted,
                    ComposeLayout.paddingLTRB(animatedMod, 0.0F, 0.0F, 0.0F, endBottomPad, 7),
                    ComposableLambdaKt.rememberComposableLambda(
                        56360697, true, new SettingItemSlotLambda(settingUiState), composer, 54
                    ),
                    composer,
                    196608,
                    0
                );
                composer.endReplaceGroup();
                if (ComposerKt.isTraceInProgress()) {
                    ComposerKt.traceEventEnd();
                }
            } else {
                composer.skipToGroupEnd();
            }
        }
    }
}
