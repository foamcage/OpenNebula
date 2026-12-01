package zip.nebula.client.ui.hud.core;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Horizontal;
import androidx.compose.foundation.layout.Arrangement.HorizontalOrVertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Vertical;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.style.TextAlign;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.economy.tracker.LootValueTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemIconResolver;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.theme.ThemeColors;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class TopProfitItemsWidget {

    public static final List items;

    public static final List primaryItems;

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final void renderSection(Composer composer2, int idx) {
        composer2 = composer2.startRestartGroup(-1230253402);
        if (composer2.shouldExecute(idx != 0, idx & 1)) {
            CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
            Object obj = composer2.consume(local_hud_edit_mode);
            boolean flag = (Boolean) obj;
            List list;
            if (flag) {
                composer2.startReplaceGroup(-1157509872);
                composer2.endReplaceGroup();
                list = primaryItems;
            } else {
                composer2.startReplaceGroup(-1523010312);
                Iterable iterable = LootValueTracker.INSTANCE.resolveItemsForCount(Integer.MAX_VALUE);
                Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    LootValueTracker.TrackedItem trackedItem = (LootValueTracker.TrackedItem) item;
                    String label = trackedItem.getLabel();
                    Double amount = trackedItem.getAmount();
                    double value2 = amount.doubleValue();
                    String str = label;
                    Boolean boolVal = !Objects.equals(trackedItem.getKey(), "COINS");
                    String text = str;
                    Double value3 = boolVal ? amount : null;
                    double value = trackedItem.getValue();
                    boolean changed = composer2.changedInstance(trackedItem);
                    Object cachedValue = composer2.rememberedValue();
                    Object item2;
                    if (!changed && cachedValue != Composer.Companion.getEmpty()) {
                        item2 = cachedValue;
                    } else {
                        double value4 = value;
                        Double value5 = value3;
                        Function0 action = () -> TopProfitItemsWidget.resolveItemStack(trackedItem);
                        text = str;
                        value3 = value5;
                        value = value4;
                        composer2.updateRememberedValue(action);
                        item2 = action;
                    }
                    Function0 action2 = (Function0) item2;
                    double value6 = value;
                    Double value7 = value3;
                    String text2 = text;
                    list2.add(new TopProfitItemsWidget.ProfitBreakdownRow(text2, value7, value6, action2));
                }
                List list3 = (List) list2;
                composer2.endReplaceGroup();
                list = list3;
            }
            List list4 = list;
            if (list4.isEmpty()) {
                ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
                if (scopeUpdateScope != null) {
                    scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> TopProfitItemsWidget.renderContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
                }
                return;
            }
            MacroHudComponents.renderSectionSecondary("Top Items", ComposableLambdaKt.rememberComposableLambda(687693992, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> TopProfitItemsWidget.renderContent(list4, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54);
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
        if (scopeUpdateScope2 != null) {
            scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> TopProfitItemsWidget.renderContentPrimary(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    private static final void renderSection(TopProfitItemsWidget.ProfitBreakdownRow profitBreakdownRow, Composer composer2, int idx) {
        String str = null;
        composer2 = composer2.startRestartGroup(944588798);
        int index = idx;
        if ((idx & 6) == 0) {
            index = idx | (composer2.changed(profitBreakdownRow) ? 4 : 2);
        }
        if (composer2.shouldExecute((index & 3) != 2, index & 1)) {
            Modifier modifier = ComposeLayout.fillMaxWidth(Modifier.Companion, 0.0F, 1);
            Vertical centerVertically = Alignment.Companion.getCenterVertically();
            byte sizeDp = 6;
            HorizontalOrVertical horizontalOrVertical = ComposeLayout.spacedBy(ComposeUnits.dp((float) sizeDp));
            Horizontal horizontal = horizontalOrVertical;
            short mask = 438;
            MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer2, 14 & mask >> 3 | 112 & mask >> 3);
            ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier);
            RowScope rowScope;
            Modifier modifier3;
            label44: {
                rowScope = RowScopeInstance.INSTANCE;
                modifier3 = Modifier.Companion;
                byte sizeDp2 = 14;
                Modifier modifier4 = ComposeLayout.size(modifier3, ComposeUnits.dp((float) sizeDp2));
                Function0 iconProvider = profitBreakdownRow.getIconProvider();
                if (iconProvider != null) {
                    Function0 action = iconProvider;
                    modifier3 = ComposeGuiBridge.invokeWithDefaultsAlt(modifier4, false, false, null, action, 7, null);
                    if (modifier3 != null) {
                        break label44;
                    }
                }
                modifier3 = modifier4;
            }
            label39: {
                BoxKt.Box(modifier3, composer2, 0);
                String itemName = profitBreakdownRow.getItemName();
                TextStyle body_style = NebulaTypography.INSTANCE.getBODY_STYLE();
                long sp = TextUnitKt.getSp(11);
                long color = ThemeColors.INSTANCE.hudTextSecondary(composer2, 6);
                int index2 = ComposeGraphics.textOverflowEllipsis();
                Modifier modifier5 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
                ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(itemName, modifier5, color, null, sp, null, null, null, 0L, null, null, 0L, index2, false, 1, 0, null, body_style, composer2, 24576, 24960, 110568);
                Double quantity = profitBreakdownRow.getQuantity();
                if (quantity != null) {
                    double value = quantity.doubleValue();
                    str = "x" + NebulaRuntime.computeText(Math.rint(value));
                    if (str != null) {
                        break label39;
                    }
                }
                str = "";
            }
            String text = str;
            TextStyle body_style2 = NebulaTypography.INSTANCE.getBODY_STYLE();
            long sp2 = TextUnitKt.getSp(11);
            long color2 = ThemeColors.INSTANCE.hudTextMuted(composer2, 6);
            int index3 = ComposeGraphics.textAlignEnd();
            modifier3 = Modifier.Companion;
            byte sizeDp3 = 40;
            Modifier modifier6 = ComposeLayout.widthIn(modifier3, ComposeUnits.dp((float) sizeDp3), 0.0F, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, modifier6, color2, null, sp2, null, null, null, 0L, null, ComposeGraphics.textAlignBox(index3), 0L, 0, false, 1, 0, null, body_style2, composer2, 24624, 24576, 113640);
            text = NebulaRuntime.computeText(Math.rint(profitBreakdownRow.getCoinValue()));
            body_style2 = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
            sp2 = TextUnitKt.getSp(11);
            CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
            byte sizeDp4 = 0;
            Object obj = composer2.consume(composition_local);
            color2 = ComposeGraphics.colorUnbox((Color) obj);
            index3 = ComposeGraphics.textAlignEnd();
            modifier3 = Modifier.Companion;
            sizeDp4 = 44;
            modifier6 = ComposeLayout.widthIn(modifier3, ComposeUnits.dp((float) sizeDp4), 0.0F, 2);
            ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(text, modifier6, color2, null, sp2, null, null, null, 0L, null, ComposeGraphics.textAlignBox(index3), 0L, 0, false, 1, 0, null, body_style2, composer2, 24624, 24576, 113640);
            composer2.endNode();
        } else {
            composer2.skipToGroupEnd();
        }
        ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
        if (scopeUpdateScope != null) {
            scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> TopProfitItemsWidget.renderContentAlt(profitBreakdownRow, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
        }
    }

    public static final ItemStack getItemStack() {
        return (ItemStack) items.get(0);
    }

    public static final ItemStack getItemStackPrimary() {
        return (ItemStack) items.get(1);
    }

    public static final ItemStack getItemStackSecondary() {
        return (ItemStack) items.get(2);
    }

    public static final ItemStack resolveItemStack(LootValueTracker.TrackedItem trackedItem) {
        return SkyBlockItemIconResolver.INSTANCE.getItemStack(trackedItem.getKey());
    }

    public static final Unit renderContent(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    @Composable
    @ComposableTarget(applier = "androidx.compose.ui.UiComposable")
    public static final Unit renderContent(List list, ColumnScope columnScope, Composer composer, int idx) {
        if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
            composer.startReplaceGroup(-551036253);
            Iterable iterable = CollectionsKt.take(list, 7);
            for (Object item : iterable) {
                TopProfitItemsWidget.ProfitBreakdownRow profitBreakdownRow = (TopProfitItemsWidget.ProfitBreakdownRow) item;
                renderSection(profitBreakdownRow, composer, 0);
            }
            composer.endReplaceGroup();
            List list2 = CollectionsKt.drop(list, 7);
            if (!list2.isEmpty()) {
                composer.startReplaceGroup(-551032884);
                Iterable iterable2 = list2;
                String str = "Other items";
                double value = 0.0;
                for (Object item2 : iterable2) {
                    TopProfitItemsWidget.ProfitBreakdownRow profitBreakdownRow2 = (TopProfitItemsWidget.ProfitBreakdownRow) item2;
                    Double quantity = profitBreakdownRow2.getQuantity();
                    double value2 = quantity != null ? quantity : 0.0;
                    value += value2;
                }
                Double value3 = value;
                Iterable iterable3 = list2;
                Double value4 = value3;
                value = 0.0;
                for (Object item3 : iterable3) {
                    TopProfitItemsWidget.ProfitBreakdownRow profitBreakdownRow3 = (TopProfitItemsWidget.ProfitBreakdownRow) item3;
                    double coinValue = profitBreakdownRow3.getCoinValue();
                    value += coinValue;
                }
                Object obj = null;
                byte sizeDp = 8;
                Object item4 = null;
                renderSection(new TopProfitItemsWidget.ProfitBreakdownRow(str, value4, value, (Function0) item4, sizeDp, (DefaultConstructorMarker) obj), composer, 0);
                composer.endReplaceGroup();
            } else {
                composer.startReplaceGroup(97945882);
                composer.endReplaceGroup();
            }
        } else {
            composer.skipToGroupEnd();
        }
        return Unit.INSTANCE;
    }

    public static final Unit renderContentPrimary(int idx, Composer composer, int changed) {
        renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    public static final Unit renderContentAlt(TopProfitItemsWidget.ProfitBreakdownRow profitBreakdownRow, int idx, Composer composer, int changed) {
        renderSection(profitBreakdownRow, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
        return Unit.INSTANCE;
    }

    static {
        ItemStack[] stacks = new ItemStack[] { new ItemStack(Items.DIAMOND), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.GOLD_NUGGET) };
        items = CollectionsKt.listOf(stacks);
        TopProfitItemsWidget.ProfitBreakdownRow[] profitBreakdownRows = new TopProfitItemsWidget.ProfitBreakdownRow[] { new TopProfitItemsWidget.ProfitBreakdownRow("Enchanted Diamond", 42.0, 7350000.0, ((kotlin.jvm.functions.Function0) TopProfitItemsWidget::getItemStack)), new TopProfitItemsWidget.ProfitBreakdownRow("Enchanted Gold", 310.0, 1240000.0, ((kotlin.jvm.functions.Function0) TopProfitItemsWidget::getItemStackPrimary)), new TopProfitItemsWidget.ProfitBreakdownRow("Coins", null, 860000.0, ((kotlin.jvm.functions.Function0) TopProfitItemsWidget::getItemStackSecondary)) };
        primaryItems = CollectionsKt.listOf(profitBreakdownRows);
    }

   public final static class ProfitBreakdownRow {
      public final String itemName;
      public final Double quantity;
      public final double coinValue;
      public final Function0 iconProvider;

      public ProfitBreakdownRow(String itemName2, Double quantity2, double coinValue2, Function0 iconProvider2) {
         this.itemName = itemName2;
         this.quantity = quantity2;
         this.coinValue = coinValue2;
         this.iconProvider = iconProvider2;
      }

      public ProfitBreakdownRow(String str, Double doubleVal, double doubleVal2, Function0 action, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 8) != 0) {
            action = null;
         }

         this(str, doubleVal, doubleVal2, action);
      }

      public final String getItemName() {
         return this.itemName;
      }

      public final Double getQuantity() {
         return this.quantity;
      }

      public final double getCoinValue() {
         return this.coinValue;
      }

      public final Function0 getIconProvider() {
         return this.iconProvider;
      }
   }
}
