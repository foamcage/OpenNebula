package zip.nebula.client.feature.dungeonsolvers.terminal;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.unit.Density;
import com.mojang.blaze3d.platform.Window;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.text.StringsKt;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class TerminalOverlayState {
   public static final TerminalOverlayState INSTANCE = new TerminalOverlayState();
   public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(null);
   public static long lastTimestamp = -1L;
   public static List items = CollectionsKt.emptyList();

   public final void handleTerminalSession(TerminalStateTracker terminalStateTracker, int idx, int index) {
      TerminalSolution terminalSolution = TerminalSolverFeature.INSTANCE.resolveTerminalSolution(terminalStateTracker);
      if (!terminalSolution.isValid()) {
         this.updateOverlayState();
      } else {
         TerminalLayoutCalculator.Layout layout = TerminalLayoutCalculator.INSTANCE.resolveLayout(terminalStateTracker, terminalSolution);
         Iterable cells = layout.getCells();
         Iterator it = cells.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item2 = it.next();
               TerminalRect terminalRect = (TerminalRect)item2;
               if (!terminalRect.isDistance(layout.getTransform().toLocalX((double)idx), layout.getTransform().toLocalY((double)index))) {
                  continue;
               }

               obj = item2;
               break;
            }

         Integer intVal = (TerminalRect)obj != null ? ((TerminalRect)obj).getSlot() : null;
         items = TerminalSolverFeature.INSTANCE.getItems();
         lastTimestamp = terminalStateTracker.getOpenedAtMs();

         String str = switch (terminalStateTracker.getTerminalType()) {
            case STARTS_WITH -> "Starts with "
            + StringsKt.removeSuffix(KotlinStdlib.substringAfter(terminalStateTracker.getServerBoard().getTitle(), ": ", null, 2), "?");
            case COLORS -> StringsKt.removeSuffix(StringsKt.removePrefix(terminalStateTracker.getServerBoard().getTitle(), "Select all the "), " items!");
            default -> terminalStateTracker.getTerminalType().getLabel();
         };
         Iterable cells2 = layout.getCells();
         String text = str;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(cells2, 10));

         for (Object item : cells2) {
            TerminalRect terminalRect2 = (TerminalRect)item;
            list.add(
               new TerminalCompactCell(
                  terminalRect2,
                  TerminalRenderHelper.INSTANCE.resolveTerminalSessionAlt(terminalStateTracker, terminalSolution, terminalRect2.getSlot()),
                  TerminalRenderHelper.INSTANCE.formatText(terminalStateTracker, terminalSolution, terminalRect2.getSlot()),
                  !TerminalSolverFeature.INSTANCE.getHideItems()
                     && (
                        !TerminalSolverFeature.INSTANCE.getHideCompleted()
                           || terminalSolution.getClicks().containsKey(terminalRect2.getSlot())
                           || terminalStateTracker.getTerminalType() == FloorSevenTerminalType.MELODY
                     )
               )
            );
         }

         List list2 = (List)list;
         this.handleTerminalCompactView(new TerminalCompactView(layout, text, list2, intVal));
      }
   }

   public static final TerminalCompactView resolveTerminalCompactView(TerminalOverlayState terminalOverlayState) {
      return terminalOverlayState.resolveTerminalCompactView();
   }

   private void handleTerminalCompactView(TerminalCompactView terminalCompactView) {
      MutableState state = mutableState;
      state.setValue(terminalCompactView);
   }

   public final boolean hasOverlayState() {
      if (this.resolveTerminalCompactView() != null && TerminalSolverFeature.INSTANCE.getDisplay() == 1) {
         TerminalStateTracker terminalSession = TerminalSolverFeature.INSTANCE.getTerminalSession();
         if ((terminalSession != null) && (terminalSession.getOpenedAtMs() == lastTimestamp)) {
            return true;
         }
      }

      return false;
   }

   public final void handleGuiGraphicsExtractor(GuiGraphicsExtractor graphics, int idx, int index, float floatVal) {
      Object terminalCompactView = this.resolveTerminalCompactView();
      if (terminalCompactView != null) {
         TerminalCompactView terminalCompactView2 = ((TerminalCompactView) terminalCompactView);
         terminalCompactView = INSTANCE.hasOverlayState() ? terminalCompactView2 : null;
         if (terminalCompactView != null) {
            TerminalCompactView terminalCompactView3 = ((TerminalCompactView) terminalCompactView);
            Window window = MinecraftAccessor.getInstance().getWindow();
            Density density = ComposeTextUnitReflectBridge.DensityKt_Density$default(
               (float)window.getGuiScale() * terminalCompactView3.getLayout().getTransform().getScale(), 0.0F, 2, null
            );
            ComposeGuiBridge.valueWithDefaults(
               graphics,
               INSTANCE,
               0.0F,
               0.0F,
               (float)window.getGuiScaledWidth(),
               (float)window.getGuiScaledHeight(),
               density,
               false,
               TerminalOverlayState.TerminalCompactSlotContent.INSTANCE.getCurrentComposableContent(),
               64,
               null
            );
            Iterable cells = terminalCompactView3.getCells();
            Iterator it = cells.iterator();

            terminalCompactView = null;
            while (it.hasNext()) {

               Object obj = it.next();
               TerminalCompactCell terminalCompactCell = (TerminalCompactCell)obj;
               int slot = terminalCompactCell.getRect().getSlot();
               Integer hoveredSlot = terminalCompactView3.getHoveredSlot();
               if (hoveredSlot != null && slot == hoveredSlot && terminalCompactCell.isShowItem()) {
                  terminalCompactView = obj;
                  break;
               }
            }

            Object terminalCompactCell2 = (terminalCompactView);
            ItemStack stack;
            if (terminalCompactCell2 != null) {
               stack = (ItemStack)CollectionsKt.getOrNull(items, ((TerminalCompactCell) terminalCompactCell2).getRect().getSlot());
            } else {
               stack = null;
            }

            ItemStack stack2 = stack;
            if (!TerminalSolverFeature.INSTANCE.getHideTooltips() && stack2 != null && !stack2.isEmpty()) {
               graphics.setTooltipForNextFrame(MinecraftAccessor.getInstance().font, stack2, idx, index);
            }

            graphics.extractDeferredElements(idx, index, floatVal);
            return;
         }
      }
   }

   private TerminalCompactView resolveTerminalCompactView() {
      androidx.compose.runtime.State state = mutableState;
      return (TerminalCompactView)state.getValue();
   }

   public final void updateOverlayState() {
      this.handleTerminalCompactView(null);
      items = CollectionsKt.emptyList();
      lastTimestamp = -1L;
   }

   public static final List getItems() {
      return items;
   }

   

   public final static class TerminalCompactSlotContent {
      public static final TerminalOverlayState.TerminalCompactSlotContent INSTANCE = new TerminalOverlayState.TerminalCompactSlotContent();
      public static Function4 composableContent = ComposableLambdaKt.composableLambdaInstance(-1310472073, false, ((kotlin.jvm.functions.Function4) (number, modifier, composer, number2) -> TerminalOverlayState.TerminalCompactSlotContent.renderSlotContent(((java.lang.Number) number).intValue(), (androidx.compose.ui.Modifier) modifier, (androidx.compose.runtime.Composer) composer, KotlinReflectBridge.unboxInt(number2))));
      public static Function2 activeComposableContent = ComposableLambdaKt.composableLambdaInstance(-291463371, false, ((kotlin.jvm.functions.Function2) (composer, number) -> TerminalOverlayState.TerminalCompactSlotContent.renderSlotContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 currentComposableContent = ComposableLambdaKt.composableLambdaInstance(1353606713, false, ((kotlin.jvm.functions.Function2) (composer, number) -> TerminalOverlayState.TerminalCompactSlotContent.renderSlotContentNow((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getCurrentComposableContent() {
         return currentComposableContent;
      }

      public static final ItemStack resolveItemStack(int idx) {
         ItemStack orNull = (ItemStack)CollectionsKt.getOrNull(TerminalOverlayState.getItems(), idx);
         if (orNull == null) {
            orNull = ItemStack.EMPTY;
         }

         return orNull;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderSlotContent(int idx, Modifier modifier, Composer composer, int changed) {
         int index = changed;
         if ((changed & 6) == 0) {
            index = changed | (composer.changed(idx) ? 4 : 2);
         }

         if ((changed & 48) == 0) {
            index |= composer.changed(modifier) ? 32 : 16;
         }

         if (composer.shouldExecute((index & 147) != 146, index & 1)) {
            Modifier modifier2 = modifier;
            boolean flag = false;
            boolean matched = false;
            Object obj = null;
            boolean matched2 = (index & 14) == 4;
            Object cachedValue = composer.rememberedValue();
            Object item;
            if (!matched2 && cachedValue != Composer.Companion.getEmpty()) {
               item = cachedValue;
            } else {
               Object item2 = null;
               boolean matched3 = false;
               boolean matched4 = false;
               Function0 action = () -> TerminalOverlayState.TerminalCompactSlotContent.resolveItemStack(idx);
               modifier2 = modifier;
               flag = matched4;
               matched = matched3;
               obj = item2;
               composer.updateRememberedValue(action);
               item = action;
            }

            BoxKt.Box(ComposeGuiBridge.invokeWithDefaultsAlt(modifier2, flag, matched, (Function2)obj, (Function0)item, 7, null), composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderSlotContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            TerminalCompactView terminalCompactView = TerminalOverlayState.resolveTerminalCompactView(TerminalOverlayState.INSTANCE);
            if (terminalCompactView == null) {
               composer.startReplaceGroup(1438617804);
               composer.endReplaceGroup();
            } else {
               composer.startReplaceGroup(1438617805);
               TerminalCompactOverlayUi.renderCompactOverlay(terminalCompactView, composableContent, composer, 48 | TerminalCompactView.COUNTER);
               composer.endReplaceGroup();
            }
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderSlotContentNow(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NebulaTheme.provideTheme(null, null, null, activeComposableContent, composer, 3072, 7);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
