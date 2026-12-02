package zip.nebula.client.feature.visuals.hud;

import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.IntrinsicKt;
import androidx.compose.foundation.layout.IntrinsicSize;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.ColorKt;
import androidx.compose.ui.graphics.GraphicsLayerModifierKt;
import androidx.compose.ui.graphics.GraphicsLayerScope;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontFamily;
import androidx.compose.ui.unit.TextUnitKt;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function3;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

public final class InventoryHudView {
    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer composer, int idx) {
        composer = composer.startRestartGroup(-1076305087);
        if (composer.shouldExecute(idx != 0, idx & 1)) {
            if (InventoryPreviewFeature.INSTANCE.isUiState()) {
                ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(
                        (Function2) (c, n) -> InventoryHudView.composeContent(idx, (Composer) c, ((Number) n).intValue())
                    );
                }
                return;
            }

            int countState = InventoryPreviewFeature.INSTANCE.getCountState();
            boolean hasChanged = composer.changed(countState);
            Object cached = composer.rememberedValue();
            Object snapshotObj;
            if (!hasChanged && cached != Composer.Companion.getEmpty()) {
                snapshotObj = cached;
            } else {
                int count = InventoryPreviewFeature.INSTANCE.getCount();
                ItemStack[] sourceStacks = InventoryPreviewFeature.INSTANCE.getItemStackArray();
                ItemStack[] copiedStacks = new ItemStack[count];
                for (int i = 0; i < count; i++) {
                    copiedStacks[i] = sourceStacks[i];
                }
                composer.updateRememberedValue(copiedStacks);
                snapshotObj = copiedStacks;
            }

            ItemStack[] stacks = (ItemStack[]) snapshotObj;
            HudResizeLayout.hudResizeContainer(
                null,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    1775233193,
                    true,
                    (Function3) (boxScope, c, n) -> InventoryHudView.composeContentPrimary(
                        stacks, (BoxScope) boxScope, (Composer) c, ((Number) n).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                384,
                3
            );
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (c, n) -> InventoryHudView.composeContentPrimary(idx, (Composer) c, ((Number) n).intValue())
            );
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(int idx, ItemStack stack, double itemPadding, Composer composer, int changed) {
        composer = composer.startRestartGroup(822184318);
        int dirty = changed;
        if ((changed & 6) == 0) {
            dirty = changed | (composer.changed(idx) ? 4 : 2);
        }
        if ((changed & 48) == 0) {
            dirty |= composer.changedInstance(stack) ? 32 : 16;
        }
        if ((changed & 384) == 0) {
            dirty |= composer.changed(itemPadding) ? 256 : 128;
        }

        if (composer.shouldExecute((dirty & 147) != 146, dirty & 1)) {
            Modifier slotModifier = ComposeLayout.paddingAll(Modifier.Companion, ComposeUnits.dp((float) itemPadding));
            slotModifier = ComposeLayout.size(slotModifier, ComposeUnits.dp(18.0F));
            long scrimColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer, 6), 0.25F);
            slotModifier = ComposeGraphics.background(slotModifier, scrimColor, ComposeGraphics.roundedCornerShape(ComposeUnits.dp(4.0F)));

            MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(Alignment.Companion.getTopStart(), false);
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, slotModifier);
            BoxScope boxScope = BoxScopeInstance.INSTANCE;

            composer.startReplaceGroup(-726347303);
            Modifier iconModifier = boxScope.matchParentSize(Modifier.Companion);
            iconModifier = ComposeLayout.paddingAll(iconModifier, ComposeUnits.dp(ComposeUnits.dp(18.0F) * 0.06F));
            boolean slotChanged = (dirty & 14) == 4;
            Object cachedAction = composer.rememberedValue();
            Function0 stackProvider;
            if (!slotChanged && cachedAction != Composer.Companion.getEmpty()) {
                stackProvider = (Function0) cachedAction;
            } else {
                stackProvider = () -> InventoryHudView.resolveItemStackForCount(idx);
                composer.updateRememberedValue(stackProvider);
            }

            BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(iconModifier, false, false, null, stackProvider, 7, null), composer, 0);
            if (stack.getCount() <= 1) {
                composer.endReplaceGroup();
            } else {
                String countText = String.valueOf(stack.getCount());
                FontFamily fontFamily = InventoryPreviewFeature.INSTANCE.getFontFamily();
                TextStyle mediumStyle = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
                Modifier shadowOffset = ComposeLayout.offsetDp(
                    boxScope.align(Modifier.Companion, Alignment.Companion.getBottomEnd()),
                    ComposeUnits.dp(-0.5F),
                    ComposeUnits.dp(1.5F)
                );
                ComposeUiReflectBridge.TextKt_Text__4IGK_g(
                    countText, shadowOffset, ColorKt.Color(4282335039L), TextUnitKt.getSp(7), null, null,
                    fontFamily, 0L, null, null, 0L, 0, false, 0, 0, null, mediumStyle, composer, 3456, 0, 65456
                );

                long primaryColor = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
                Modifier textOffset = ComposeLayout.offsetDp(
                    boxScope.align(Modifier.Companion, Alignment.Companion.getBottomEnd()),
                    ComposeUnits.dp(-1.0F),
                    ComposeUnits.dp(1.0F)
                );
                ComposeUiReflectBridge.TextKt_Text__4IGK_g(
                    countText, textOffset, primaryColor, TextUnitKt.getSp(7), null, null,
                    fontFamily, 0L, null, null, 0L, 0, false, 0, 0, null, null, composer, 3072, 0, 130992
                );
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }

        ScopeUpdateScope scopeUpdateScope = composer.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(
                (Function2) (c, n) -> InventoryHudView.composeContent(idx, stack, itemPadding, changed, (Composer) c, ((Number) n).intValue())
            );
        }
    }

    public static final Unit composeContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit onRatio(float alpha, GraphicsLayerScope graphicsLayerScope) {
        graphicsLayerScope.setAlpha(alpha);
        return Unit.INSTANCE;
    }

    public static final Unit onGuiGraphicsExtractor(GuiGraphicsExtractor graphics, float width, float height) {
        InventoryPreviewFeature.INSTANCE.applyGuiGraphicsExtractor(graphics, width, height);
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContent(ItemStack[] stacks, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            Modifier rootModifier = IntrinsicKt.height(Modifier.Companion, IntrinsicSize.Min);
            Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
            Arrangement.Horizontal start = Arrangement.INSTANCE.getStart();
            MeasurePolicy rootPolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer, 48);
            ComposeLayoutHelpers.beginLayoutNode(composer, rootPolicy, rootModifier);

            double itemPadding = InventoryPreviewFeature.INSTANCE.getItemPadding().doubleValue();
            float itemsAlpha = (float) InventoryPreviewFeature.INSTANCE.getItemsOpacity().doubleValue() / 100.0F;
            Modifier itemsModifier;
            if (!(itemsAlpha < 1.0F)) {
                composer.startReplaceGroup(644809321);
                composer.endReplaceGroup();
                itemsModifier = Modifier.Companion;
            } else {
                composer.startReplaceGroup(644807943);
                boolean alphaChanged = composer.changed(itemsAlpha);
                Object layerCallback = ComposeStateUtils.remember(
                    composer,
                    alphaChanged,
                    () -> (Function1) scope -> InventoryHudView.onRatio(itemsAlpha, (GraphicsLayerScope) scope)
                );
                itemsModifier = GraphicsLayerModifierKt.graphicsLayer(Modifier.Companion, (Function1) layerCallback);
                composer.endReplaceGroup();
            }

            float borderDp = ComposeUnits.dp((float) InventoryPreviewFeature.INSTANCE.getBorderPadding().doubleValue());
            Modifier outerColumnMod = ComposeLayout.paddingAll(Modifier.Companion, borderDp);
            MeasurePolicy outerColumnPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, outerColumnPolicy, outerColumnMod);

            MeasurePolicy gridColumnPolicy = ColumnKt.columnMeasurePolicy(
                Arrangement.INSTANCE.getTop(), Alignment.Companion.getStart(), composer, 0
            );
            ComposeLayoutHelpers.beginLayoutNode(composer, gridColumnPolicy, itemsModifier);
            composer.startReplaceGroup(1522281400);
            for (int row = 0; row < 3; row++) {
                MeasurePolicy rowPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer, 0
                );
                ComposeLayoutHelpers.beginLayoutNode(composer, rowPolicy, Modifier.Companion);
                composer.startReplaceGroup(2092630499);
                for (int col = 0; col < 9; col++) {
                    int slotIdx = row * 9 + col;
                    ItemStack stack = (slotIdx >= 0 && slotIdx < stacks.length) ? stacks[slotIdx] : ItemStack.EMPTY;
                    renderSection(slotIdx, stack, itemPadding, composer, 0);
                }
                composer.endReplaceGroup();
                composer.endNode();
            }
            composer.endReplaceGroup();
            composer.endNode();

            if (!InventoryPreviewFeature.INSTANCE.getShowHotbar()) {
                composer.startReplaceGroup(1870688395);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(1869970528);
                Modifier dividerMod = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
                dividerMod = ComposeLayout.paddingAll(dividerMod, ComposeUnits.dp((float) itemPadding));
                long dividerColor = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudTextPrimary(composer, 6), 0.15F);
                BoxKt.Box(
                    ComposeGraphics.backgroundDefault(ComposeLayout.height(dividerMod, ComposeUnits.dp(1.0F)), dividerColor, null, 2),
                    composer,
                    0
                );

                MeasurePolicy hotbarPolicy = RowKt.rowMeasurePolicy(
                    Arrangement.INSTANCE.getStart(), Alignment.Companion.getTop(), composer, 0
                );
                ComposeLayoutHelpers.beginLayoutNode(composer, hotbarPolicy, itemsModifier);
                composer.startReplaceGroup(1506505510);
                for (int col = 0; col < 9; col++) {
                    int slotIdx = 27 + col;
                    ItemStack stack = (slotIdx >= 0 && slotIdx < stacks.length) ? stacks[slotIdx] : ItemStack.EMPTY;
                    renderSection(slotIdx, stack, itemPadding, composer, 0);
                }
                composer.endReplaceGroup();
                composer.endNode();
                composer.endReplaceGroup();
            }
            composer.endNode();

            if (InventoryPreviewFeature.INSTANCE.getShowCharacter()) {
                composer.startReplaceGroup(-1484240741);
                float charPad = ComposeUnits.dp((float) InventoryPreviewFeature.INSTANCE.getBorderPadding().doubleValue());
                Modifier charMod = ComposeLayout.paddingLTRB(Modifier.Companion, 0.0F, 0.0F, charPad, 0.0F, 11);
                charMod = ComposeLayout.paddingHVDefault(charMod, 0.0F, charPad, 1);
                charMod = ComposeLayout.fillMaxHeight(ComposeLayout.width(charMod, ComposeUnits.dp(36.0F)), 0.0F, 1);
                Object drawCharacter = ComposeStateUtils.remember(
                    composer,
                    () -> (Function3) (graphics, w, h) -> InventoryHudView.onGuiGraphicsExtractor(
                        (GuiGraphicsExtractor) graphics, KotlinReflectBridge.unboxFloat(w), KotlinReflectBridge.unboxFloat(h)
                    )
                );
                BoxKt.Box(ComposeGuiBridge.resolveModifierAlt(charMod, (Function3) drawCharacter), composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(-1483742943);
                composer.endReplaceGroup();
            }
            composer.endNode();
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit composeContentPrimary(ItemStack[] stacks, BoxScope boxScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            float bgAlpha = InventoryPreviewFeature.INSTANCE.getBackgroundOpacity().floatValue() / 100.0F;
            BlurContainers.frostedPanel(
                null,
                ComposeUnits.dp(6.0F),
                ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudBackground(composer, 6), bgAlpha),
                0.0F,
                null,
                ComposableLambdaKt.rememberComposableLambda(
                    1426858685,
                    true,
                    (Function3) (scope, c, n) -> InventoryHudView.composeContent(
                        stacks, (BoxScope) scope, (Composer) c, ((Number) n).intValue()
                    ),
                    composer,
                    54
                ),
                composer,
                196656,
                25
            );
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit composeContentPrimary(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final ItemStack resolveItemStackForCount(int idx) {
        ItemStack[] itemStackArray = InventoryPreviewFeature.INSTANCE.getItemStackArray();
        if (idx >= 0 && idx < itemStackArray.length) {
            return itemStackArray[idx];
        }
        return ItemStack.EMPTY;
    }

    public static final Unit composeContent(int idx, ItemStack stack, double itemPadding, int changedFlags, Composer composer, int changed) {
        renderSection(idx, stack, itemPadding, composer, RecomposeScopeImplKt.updateChangedFlags(changedFlags | 1));
        return Unit.INSTANCE;
    }
}
