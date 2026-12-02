package zip.nebula.client.feature.visuals.hud;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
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
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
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
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.layout.HudResizeLayout;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;

import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class InventoryHudView {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderSection(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(-1076305087);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         if (InventoryPreviewFeature.INSTANCE.isUiState()) {
            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryHudView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }

            return;
         }

         int countState = InventoryPreviewFeature.INSTANCE.getCountState();
         boolean flag = composer2.changed(countState);
         Object obj = composer2.rememberedValue();
         Object item;
         if (!flag && obj != Composer.Companion.getEmpty()) {
            item = obj;
         } else {
            int index = 0;
            int count = InventoryPreviewFeature.INSTANCE.getCount();

            ItemStack[] stacks;
            for (stacks = new ItemStack[count]; index < count; index++) {
               stacks[index] = InventoryPreviewFeature.INSTANCE.getItemStackArray()[index];
            }

            composer2.updateRememberedValue(stacks);
            item = stacks;
         }

         ItemStack[] stacks2 = (ItemStack[])item;
         HudResizeLayout.hudResizeContainer(
            null, null, ComposableLambdaKt.rememberComposableLambda(1775233193, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> InventoryHudView.composeContentPrimary(stacks2, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 384, 3
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
      if (scopeUpdateScope2 != null) {
         scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryHudView.composeContentPrimary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderSection(int idx, ItemStack stack, double doubleVal, Composer composer2, int changed) {
      composer2 = composer2.startRestartGroup(822184318);
      int index = changed;
      if ((changed & 6) == 0) {
         index = changed | (composer2.changed(idx) ? 4 : 2);
      }

      if ((changed & 48) == 0) {
         index |= composer2.changedInstance(stack) ? 32 : 16;
      }

      if ((changed & 384) == 0) {
         index |= composer2.changed(doubleVal) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         Modifier Companion = Modifier.Companion;
         boolean flag = false;
         Companion = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float)doubleVal + 0.0F));
         byte sizeDp = 18;
         Companion = ComposeLayout.size(Companion, ComposeUnits.dp((float)sizeDp));
         long color = ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.scrim(composer2, 6), 0.25F);
         sizeDp = 4;
         Modifier modifier = ComposeGraphics.background(Companion, color, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp)));
         byte sizeDp2 = 0;
         Alignment topStart = Alignment.Companion.getTopStart();
         flag = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(topStart, flag);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
         BoxScope boxScope = BoxScopeInstance.INSTANCE;
         composer2.startReplaceGroup(-726347303);
         Companion = boxScope.matchParentSize(Modifier.Companion);
         byte sizeDp3 = 18;
         boolean matched = false;
         float dpSize = ComposeUnits.dp((float)sizeDp3);
         float amount = 0.06F;
         Companion = ComposeLayout.paddingAll(Companion, ComposeUnits.dp(dpSize * amount + 0.0F));
         boolean matched2 = false;
         boolean matched3 = false;
         Object obj = null;
         matched = (index & 14) == 4;
         Object cachedValue = composer2.rememberedValue();
         Object item;
         if (!matched && cachedValue != Composer.Companion.getEmpty()) {
            item = cachedValue;
         } else {
            Object item2 = null;
            boolean matched4 = false;
            boolean matched5 = false;
            Modifier modifier3 = Companion;
            Function0 action = () -> InventoryHudView.resolveItemStackForCount(idx);
            Companion = modifier3;
            matched2 = matched5;
            matched3 = matched4;
            obj = item2;
            composer2.updateRememberedValue(action);
            item = action;
         }

         BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(Companion, matched2, matched3, (Function2)obj, (Function0)item, 7, null), composer2, 0);
         if (stack.getCount() <= 1) {
            composer2.endReplaceGroup();
         } else {
            String str = String.valueOf(stack.getCount());
            long color2 = ColorKt.Color(4282335039L);
            long sp = TextUnitKt.getSp(7);
            FontFamily fontFamily = InventoryPreviewFeature.INSTANCE.getFontFamily();
            TextStyle body_medium_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            Companion = boxScope.align(Modifier.Companion, Alignment.Companion.getBottomEnd());
            double value = -0.5;
            float dpSize2 = ComposeUnits.dp((float)value + 0.0F);
            value = 1.5;
            Modifier modifier4 = ComposeLayout.offsetDp(Companion, dpSize2, ComposeUnits.dp((float)value + 0.0F));
            ComposeUiReflectBridge.TextKt_Text__4IGK_g(
               str, modifier4, color2, sp, null, null, fontFamily, 0L, null, null, 0L, 0, false, 0, 0, null, body_medium_style, composer2, 3456, 0, 65456
            );
            color2 = ThemeColors.INSTANCE.hudTextPrimary(composer2, 6);
            sp = TextUnitKt.getSp(7);
            fontFamily = InventoryPreviewFeature.INSTANCE.getFontFamily();
            Companion = boxScope.align(Modifier.Companion, Alignment.Companion.getBottomEnd());
            byte sizeDp4 = -1;
            float dpSize3 = ComposeUnits.dp((float)sizeDp4);
            byte sizeDp5 = 1;
            Modifier modifier5 = ComposeLayout.offsetDp(Companion, dpSize3, ComposeUnits.dp((float)sizeDp5));
            ComposeUiReflectBridge.TextKt_Text__4IGK_g(
               str, modifier5, color2, sp, null, null, fontFamily, 0L, null, null, 0L, 0, false, 0, 0, null, null, composer2, 3072, 0, 130992
            );
            composer2.endReplaceGroup();
         }

         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> InventoryHudView.composeContent(idx, stack, doubleVal, changed, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final Unit composeContent(int idx, Composer composer, int changed) {
      renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final Unit onRatio(float floatVal, GraphicsLayerScope graphicsLayerScope) {
      graphicsLayerScope.setAlpha(floatVal);
      return Unit.INSTANCE;
   }

   public static final Unit onGuiGraphicsExtractor(GuiGraphicsExtractor graphics, float floatVal, float floatVal2) {
      InventoryPreviewFeature.INSTANCE.applyGuiGraphicsExtractor(graphics, floatVal, floatVal2);
      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit composeContent(ItemStack[] stacks, BoxScope boxScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Modifier modifier = IntrinsicKt.height(Modifier.Companion, IntrinsicSize.Min);
         Vertical centerVertically = Alignment.Companion.getCenterVertically();
         short mask = 390;
         Horizontal start = Arrangement.INSTANCE.getStart();
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(start, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
         double value = InventoryPreviewFeature.INSTANCE.getItemPadding().doubleValue();
         float amount = (float)InventoryPreviewFeature.INSTANCE.getItemsOpacity().doubleValue() / 100.0F;
         Modifier modifier3;
         if (!(amount < 1.0F)) {
            composer.startReplaceGroup(644809321);
            composer.endReplaceGroup();
            modifier3 = Modifier.Companion;
         } else {
            composer.startReplaceGroup(644807943);
            modifier3 = Modifier.Companion;
            boolean flag = composer.changed(amount);
            Object remembered = ComposeStateUtils.remember(composer, flag, () -> ((kotlin.jvm.functions.Function1) graphicsLayerScope -> InventoryHudView.onRatio(amount, (androidx.compose.ui.graphics.GraphicsLayerScope) graphicsLayerScope)));

            Modifier modifier5 = GraphicsLayerModifierKt.graphicsLayer(modifier3, (Function1)remembered);
            composer.endReplaceGroup();
            modifier3 = modifier5;
         }

         Modifier modifier6 = modifier3;
         modifier3 = Modifier.Companion;
         double value2 = InventoryPreviewFeature.INSTANCE.getBorderPadding().doubleValue();
         Modifier modifier7 = ComposeLayout.paddingAll(modifier3, ComposeUnits.dp((float)value2 + 0.0F));
         byte sizeDp = 0;
         androidx.compose.foundation.layout.Arrangement.Vertical top = Arrangement.INSTANCE.getTop();
         androidx.compose.ui.Alignment.Horizontal start2 = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(top, start2, composer, 14 & sizeDp >> 3 | 112 & sizeDp >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier7);
         byte sizeDp2 = 0;
         androidx.compose.foundation.layout.Arrangement.Vertical top2 = Arrangement.INSTANCE.getTop();
         androidx.compose.ui.Alignment.Horizontal start3 = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy3 = ColumnKt.columnMeasurePolicy(top2, start3, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
         int index = 112 & sizeDp2 << 3;
         int index2 = 896 & index << 6;
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier6);
         Composer composer5 = composer;
         composer.startReplaceGroup(1522281400);
         byte sizeDp3 = 3;

         for (int i = 0; i < sizeDp3; i++) {
            int index3 = i;
            byte sizeDp4 = 0;
            Modifier Companion = Modifier.Companion;
            Horizontal start4 = Arrangement.INSTANCE.getStart();
            Vertical top3 = Alignment.Companion.getTop();
            MeasurePolicy measurePolicy4 = RowKt.rowMeasurePolicy(start4, top3, composer5, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer5, measurePolicy4, Companion);
            Composer composer7 = composer5;
            composer5.startReplaceGroup(2092630499);
            byte sizeDp5 = 9;

            for (byte sizeDp6 = 0; sizeDp6 < sizeDp5; sizeDp6 += 1) {
               int index4 = index3 * 9 + sizeDp6;
               int index5 = index4;
               ItemStack stack;
               if ((0 <= index4) && (index4 < stacks.length)) {
                  stack = stacks[index4];
               } else {
                  ItemStack EMPTY = ItemStack.EMPTY;
                  index5 = index4;
                  stack = EMPTY;
               }

               renderSection(index5, stack, value, composer7, 0);
            }

            composer7.endReplaceGroup();
            composer5.endNode();
         }

         composer5.endReplaceGroup();
         composer.endNode();
         if (!InventoryPreviewFeature.INSTANCE.getShowHotbar()) {
            composer.startReplaceGroup(1870688395);
            composer.endReplaceGroup();
         } else {
            composer.startReplaceGroup(1869970528);
            modifier3 = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            modifier3 = ComposeLayout.paddingAll(modifier3, ComposeUnits.dp((float)value + 0.0F));
            byte sizeDp7 = 1;
            BoxKt.Box(
               ComposeGraphics.backgroundDefault(ComposeLayout.height(modifier3, ComposeUnits.dp((float)sizeDp7)), ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudTextPrimary(composer, 6), 0.15F), null, 2),
               composer,
               0
            );
            sizeDp2 = 0;
            Horizontal start5 = Arrangement.INSTANCE.getStart();
            Vertical top4 = Alignment.Companion.getTop();
            measurePolicy3 = RowKt.rowMeasurePolicy(start5, top4, composer, 14 & sizeDp2 >> 3 | 112 & sizeDp2 >> 3);
            index = 112 & sizeDp2 << 3;
            index2 = 896 & index << 6;
            ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy3, modifier6);
            composer5 = composer;
            composer.startReplaceGroup(1506505510);
            sizeDp3 = 9;

            for (int j = 0; j < sizeDp3; j++) {
               int index6 = 27 + j;
               int index7 = index6;
               ItemStack stack2;
               if ((0 <= index6) && (index6 < stacks.length)) {
                  stack2 = stacks[index6];
               } else {
                  ItemStack EMPTY2 = ItemStack.EMPTY;
                  index7 = index6;
                  stack2 = EMPTY2;
               }

               renderSection(index7, stack2, value, composer5, 0);
            }

            composer5.endReplaceGroup();
            composer.endNode();
            composer.endReplaceGroup();
         }

         composer.endNode();
         if (InventoryPreviewFeature.INSTANCE.getShowCharacter()) {
            composer.startReplaceGroup(-1484240741);
            modifier3 = Modifier.Companion;
            value2 = InventoryPreviewFeature.INSTANCE.getBorderPadding().doubleValue();
            modifier3 = ComposeLayout.paddingLTRB(modifier3, 0.0F, 0.0F, ComposeUnits.dp((float)value2 + 0.0F), 0.0F, 11);
            value2 = InventoryPreviewFeature.INSTANCE.getBorderPadding().doubleValue();
            modifier3 = ComposeLayout.paddingHVDefault(modifier3, 0.0F, ComposeUnits.dp((float)value2 + 0.0F), 1);
            byte sizeDp8 = 36;
            modifier3 = ComposeLayout.fillMaxHeight(ComposeLayout.width(modifier3, ComposeUnits.dp((float)sizeDp8)), 0.0F, 1);
            Object remembered2 = ComposeStateUtils.remember(composer, () -> ((kotlin.jvm.functions.Function3) (graphics, number, number2) -> InventoryHudView.onGuiGraphicsExtractor((GuiGraphicsExtractor) graphics, KotlinReflectBridge.unboxFloat(number), KotlinReflectBridge.unboxFloat(number2))));

            BoxKt.Box(ComposeGuiBridge.resolveModifierAlt(modifier3, (Function3)remembered2), composer, 0);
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
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit composeContentPrimary(ItemStack[] stacks, BoxScope boxScope2, Composer composer2, int idx) {
      if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
         byte sizeDp = 6;
         BlurContainers.frostedPanel(
            null,
            ComposeUnits.dp((float)sizeDp),
            ComposeGraphics.colorWithAlpha(ThemeColors.INSTANCE.hudBackground(composer2, 6), InventoryPreviewFeature.INSTANCE.getBackgroundOpacity().floatValue() / 100.0F),
            0.0F,
            null,
            ComposableLambdaKt.rememberComposableLambda(1426858685, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> InventoryHudView.composeContent(stacks, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            196656,
            25
         );
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit composeContentPrimary(int idx, Composer composer, int changed) {
      renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final ItemStack resolveItemStackForCount(int idx) {
      ItemStack[] itemStackArray = InventoryPreviewFeature.INSTANCE.getItemStackArray();
      ItemStack stack;
      if ((0 <= idx) && (idx < itemStackArray.length)) {
         stack = itemStackArray[idx];
      } else {
         stack = ItemStack.EMPTY;
      }

      return stack;
   }

   public static final Unit composeContent(int idx, ItemStack stack, double doubleVal, int index, Composer composer, int changed) {
      renderSection(idx, stack, doubleVal, composer, RecomposeScopeImplKt.updateChangedFlags(index | 1));
      return Unit.INSTANCE;
   }
}
