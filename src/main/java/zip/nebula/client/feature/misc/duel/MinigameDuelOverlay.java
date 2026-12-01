package zip.nebula.client.feature.misc.duel;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.input.pointer.PointerEventType;
import androidx.compose.ui.scene.ComposeScene;
import java.util.LinkedHashSet;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KFunction;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.event.RenderEvents.HudRenderEvent;
import zip.nebula.client.ui.compose.bridge.ComposeGuiBridge;
import zip.nebula.client.ui.compose.bridge.ComposeSceneCache;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.util.player.MinecraftAccessor;

import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class MinigameDuelOverlay {
   public static final MinigameDuelOverlay INSTANCE = new MinigameDuelOverlay();
   public static Rect overlayBounds = Rect.Companion.getZero();
   public static final Set PRESSED_BUTTONS = new LinkedHashSet();

   public final boolean isCursorInsideOverlay() {
      return ComposeUnits.rectContains(overlayBounds, this.getScaledMouseOffset());
   }

   private void renderDuelBoard(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1021724879);
      if (composer2.shouldExecute((idx & 1) != 0, idx & 1)) {
         DuelSessionManager.View state = DuelSessionManager.INSTANCE.getState();
         if (state == null) {
            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MinigameDuelOverlay.recomposeDuelBoard(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }

            return;
         }

         DuelSessionManager.View view = state;
         state = view;
         DuelSessionManager duelSessionManager = DuelSessionManager.INSTANCE;
         Object obj = composer2.rememberedValue();
         Object item;
         if (obj == Composer.Companion.getEmpty()) {
            Function0 fn = () -> { DuelSessionManager.INSTANCE.processTarget(); return kotlin.Unit.INSTANCE; };
            state = view;
            composer2.updateRememberedValue(fn);
            item = fn;
         } else {
            item = obj;
         }

         item = (Function0)item;
         duelSessionManager = DuelSessionManager.INSTANCE;
         obj = composer2.rememberedValue();
         Object item2;
         if (obj == Composer.Companion.getEmpty()) {
            Function0 action = (Function0)item;
            DuelSessionManager.View view2 = state;
            KFunction moveRef = new MinigameDuelOverlay.MoveRef(duelSessionManager);
            state = view2;
            item = action;
            composer2.updateRememberedValue(moveRef);
            item2 = moveRef;
         } else {
            item2 = obj;
         }

         item2 = (Function1)item2;
         Object remembered = ComposeStateUtils.remember(composer2, () -> (Function1) (rect -> MinigameDuelOverlay.updateOverlayBounds((androidx.compose.ui.geometry.Rect) rect)));

         DuelBoardUi.renderSection(state, (Function0)item, (Function1)item2, (Function1)remembered, composer2, 3072 | DuelSessionManager.View.STABILITY_FLAGS);
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope2 = composer2.endRestartGroup();
      if (scopeUpdateScope2 != null) {
         scopeUpdateScope2.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MinigameDuelOverlay.recomposeEmptyDuelBoard(this, idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   public static final void accessRenderDuelBoard(MinigameDuelOverlay minigameDuelOverlay, Composer composer, int idx) {
      minigameDuelOverlay.renderDuelBoard(composer, idx);
   }

   public static final Unit updateOverlayBounds(Rect rect) {
      overlayBounds = rect;
      return Unit.INSTANCE;
   }

   private ComposeScene getOverlayScene() {
      return ComposeSceneCache.INSTANCE.findScene(INSTANCE);
   }

   public final boolean isOverlayActive() {
      return DuelSessionManager.INSTANCE.getState() != null;
   }

   public static final Unit recomposeEmptyDuelBoard(MinigameDuelOverlay minigameDuelOverlay, int idx, Composer composer, int changed) {
      minigameDuelOverlay.renderDuelBoard(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   @Subscribe
   public final void onHudRenderEvent(HudRenderEvent hudRenderEvent) {
      if (this.isOverlayActive()) {
         ComposeGuiBridge.valueWithDefaults(
            hudRenderEvent.getGraphics(),
            INSTANCE,
            ComposeTextUnitReflectBridge.DensityKt_Density$default(RangesKt.coerceAtLeast(MinecraftAccessor.getWindowContentScale(), 0.5F), 0.0F, 2, null),
            false,
            MinigameDuelOverlay.DuelScreenComposables.INSTANCE.getPrimaryComposableLambda(),
            4,
            null
         );
      }
   }

   public final void releaseAllButtonsAndReset() {
      Iterable iterable = CollectionsKt.toList(PRESSED_BUTTONS);

      for (Object item : iterable) {
         int idx = ((Number)item).intValue();
         INSTANCE.dispatchMouseButton(idx, false);
      }

      overlayBounds = Rect.Companion.getZero();
   }

   public static final Unit recomposeDuelBoard(MinigameDuelOverlay minigameDuelOverlay, int idx, Composer composer, int changed) {
      minigameDuelOverlay.renderDuelBoard(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public final void dispatchPointerMove() {
      ComposeScene overlayScene = this.getOverlayScene();
      if (overlayScene != null) {
         ComposeUiReflectBridge.PointerEventResult_box_impl(
            ComposeUiReflectBridge.ComposeScene_sendPointerEvent_r7NapbU$default(
               overlayScene,
               ComposeUiReflectBridge.PointerEventType$Companion_getMove_7fucELk(PointerEventType.Companion),
               this.getScaledMouseOffset(),
               0L,
               0L,
               0,
               null,
               null,
               null,
               null,
               0.0F,
               0L,
               2044,
               null
            )
         );
      }
   }

   public final void dispatchMouseButton(int idx, boolean flag) {
      if (flag) {
         PRESSED_BUTTONS.add(idx);
      } else if (!PRESSED_BUTTONS.remove(idx)) {
         return;
      }

      ComposeScene overlayScene = this.getOverlayScene();
      if (overlayScene != null) {
         ComposeUiReflectBridge.PointerEventResult_box_impl(
            ComposeUiReflectBridge.ComposeScene_sendPointerEvent_r7NapbU$default(
               overlayScene,
               flag
                  ? ComposeUiReflectBridge.PointerEventType$Companion_getPress_7fucELk(PointerEventType.Companion)
                  : ComposeUiReflectBridge.PointerEventType$Companion_getRelease_7fucELk(PointerEventType.Companion),
               this.getScaledMouseOffset(),
               0L,
               0L,
               0,
               null,
               null,
               null,
               ComposeUiReflectBridge.PointerButton_box_impl(ComposeUiReflectBridge.PointerButton_constructor_impl(idx)),
               0.0F,
               0L,
               1788,
               null
            )
         );
      }
   }

   private long getScaledMouseOffset() {
      float amount = (float)(
         MinecraftAccessor.getInstance().mouseHandler.xpos()
            * (double)MinecraftAccessor.getInstance().getWindow().getWidth()
            / (double)MinecraftAccessor.getInstance().getWindow().getScreenWidth()
      );
      float amount2 = (float)(
         MinecraftAccessor.getInstance().mouseHandler.ypos()
            * (double)MinecraftAccessor.getInstance().getWindow().getHeight()
            / (double)MinecraftAccessor.getInstance().getWindow().getScreenHeight()
      );
      long val = (long)Float.floatToRawIntBits(amount);
      long val2 = (long)Float.floatToRawIntBits(amount2);
      return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
   }

   public static final class MoveRef extends FunctionReferenceImpl implements Function1 {
      public MoveRef(Object obj) {
         super(1, obj, DuelSessionManager.class, "move", "move(I)V", 0);
      }

      public final void makeMove(int idx) {
         ((DuelSessionManager)this.receiver).applyCount(idx);
      }

      @Override
      public Object invoke(Object obj) {
         this.makeMove(((Number)obj).intValue());
         return Unit.INSTANCE;
      }
   }


   public final static class DuelScreenComposables {
      public static final MinigameDuelOverlay.DuelScreenComposables INSTANCE = new MinigameDuelOverlay.DuelScreenComposables();
      public static Function2 composableLambda = ComposableLambdaKt.composableLambdaInstance(-1839352303, false, ((kotlin.jvm.functions.Function2) (composer, number) -> MinigameDuelOverlay.DuelScreenComposables.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      public static Function2 primaryComposableLambda = ComposableLambdaKt.composableLambdaInstance(-740492403, false, ((kotlin.jvm.functions.Function2) (composer, number) -> MinigameDuelOverlay.DuelScreenComposables.renderContentPrimary((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getPrimaryComposableLambda() {
         return primaryComposableLambda;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MinigameDuelOverlay.accessRenderDuelBoard(MinigameDuelOverlay.INSTANCE, composer, 6);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      @Composable
      @ComposableTarget(
         applier = "androidx.compose.ui.UiComposable"
      )
      public static final Unit renderContentPrimary(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            NebulaTheme.provideTheme(null, null, null, composableLambda, composer, 3072, 7);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
