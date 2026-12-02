package zip.nebula.client.ui.hud.overlay;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.AnimatedVisibilityKt;
import androidx.compose.animation.AnimatedVisibilityScope;
import androidx.compose.animation.EnterExitTransitionKt;
import androidx.compose.animation.EnterTransition;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.foundation.OverscrollEffect;
import androidx.compose.foundation.gestures.FlingBehavior;
import androidx.compose.foundation.layout.Arrangement;
import androidx.compose.foundation.layout.Arrangement.Vertical;
import androidx.compose.foundation.layout.BoxKt;
import androidx.compose.foundation.layout.BoxScope;
import androidx.compose.foundation.layout.BoxScopeInstance;
import androidx.compose.foundation.layout.ColumnKt;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.foundation.layout.ColumnScopeInstance;
import androidx.compose.foundation.layout.PaddingValues;
import androidx.compose.foundation.layout.RowKt;
import androidx.compose.foundation.layout.RowScope;
import androidx.compose.foundation.layout.RowScopeInstance;
import androidx.compose.foundation.lazy.LazyDslKt;
import androidx.compose.foundation.lazy.LazyItemScope;
import androidx.compose.foundation.lazy.LazyListScope;
import androidx.compose.foundation.lazy.LazyListState;
import androidx.compose.foundation.lazy.layout.LazyLayoutCacheWindow;
import androidx.compose.material3.MaterialTheme;
import androidx.compose.runtime.Applier;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocalMap;
import androidx.compose.runtime.EffectsKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.Alignment;
import androidx.compose.ui.Alignment.Horizontal;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.layout.MeasurePolicy;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.unit.TextUnitKt;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function4;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.ui.widget.core.BlurContainers;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.runtime.ComposeLayoutHelpers;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeLayout;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NotificationOverlayKt {
   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final void renderNotificationOverlay(Composer composer2, int idx) {
      composer2 = composer2.startRestartGroup(1083332027);
      if (composer2.shouldExecute(idx != 0, idx & 1)) {
         Modifier modifier = ComposeLayout.fillMaxSize(Modifier.Companion, 0.0F, 1);
         byte sizeDp = 16;
         Modifier modifier2 = ComposeLayout.paddingAll(modifier, ComposeUnits.dp((float)sizeDp));
         Alignment bottomEnd = Alignment.Companion.getBottomEnd();
         byte sizeDp2 = 54;
         boolean flag = false;
         MeasurePolicy measurePolicy = BoxKt.maybeCachedBoxMeasurePolicy(bottomEnd, flag);
         ComposeLayoutHelpers.beginLayoutNode(composer2, measurePolicy, modifier2);
         Modifier modifier4 = ComposeLayout.fillMaxHeight(Modifier.Companion, 0.0F, 1);
         Horizontal end = Alignment.Companion.getEnd();
         byte sizeDp3 = 8;
         Vertical vertical = ComposeUiReflectBridge.Arrangement_spacedBy_D5KLDUw(
            Arrangement.INSTANCE, ComposeUnits.dp((float)sizeDp3), Alignment.Companion.getBottom()
         );
         modifier = modifier4;
         Object obj = null;
         Object item = null;
         boolean matched = false;
         Vertical vertical2 = vertical;
         Horizontal horizontal = end;
         Object item2 = null;
         boolean matched2 = false;
         Object item3 = null;
         Object item4 = null;
         Object cachedValue = composer2.rememberedValue();
         Object item5;
         if (cachedValue == Composer.Companion.getEmpty()) {
            Object item6 = null;
            Object item7 = null;
            boolean matched3 = false;
            Object item8 = null;
            boolean matched4 = false;
            Object item9 = null;
            Object item10 = null;
            Function1 callback = lazyListScope -> NotificationOverlayKt.populateNotificationItems((androidx.compose.foundation.lazy.LazyListScope) lazyListScope);
            modifier = modifier4;
            obj = item10;
            item = item9;
            matched = matched4;
            vertical2 = vertical;
            horizontal = end;
            item2 = item8;
            matched2 = matched3;
            item3 = item7;
            item4 = item6;
            composer2.updateRememberedValue(callback);
            item5 = callback;
         } else {
            item5 = cachedValue;
         }

         LazyDslKt.LazyColumn(
            modifier,
            (LazyListState)obj,
            (PaddingValues)item,
            matched,
            vertical2,
            horizontal,
            (FlingBehavior)item2,
            matched2,
            (OverscrollEffect)item3,
            (LazyLayoutCacheWindow)item4,
            (Function1)item5,
            composer2,
            221190,
            6,
            974
         );
         composer2.endNode();
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NotificationOverlayKt.recomposeNotificationOverlay(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   private static final void renderNotificationToast(ToastNotification toastNotification, Function0 action, Modifier modifier, Composer composer2, int idx, int defaultFlags) {
      composer2 = composer2.startRestartGroup(825361948);
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (((idx & 8) == 0 ? composer2.changed(toastNotification) : composer2.changedInstance(toastNotification)) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= composer2.changedInstance(action) ? 32 : 16;
      }

      if ((defaultFlags & 4) != 0) {
         index |= 384;
      } else if ((idx & 384) == 0) {
         index |= composer2.changed(modifier) ? 256 : 128;
      }

      if (composer2.shouldExecute((index & 147) != 146, index & 1)) {
         if ((defaultFlags & 4) != 0) {
            modifier = Modifier.Companion;
         }

         byte sizeDp = 0;
         boolean flag = false;
         Object remembered = ComposeStateUtils.remember(composer2, () -> ComposeStateUtils.mutableStateOf(false));

         MutableState state2 = (MutableState)remembered;
         sizeDp = 6;
         flag = false;
         float dpSize = ComposeUnits.dp((float)sizeDp);
         remembered = toastNotification.getId();
         flag = ((index & 14) == 4 || (index & 8) != 0 && composer2.changedInstance(toastNotification)) | (index & 112) == 32;
         Object remembered2 = ComposeStateUtils.remember(composer2, flag, () -> new NotificationOverlayKt.NotificationAutoDismissCoroutine(toastNotification, action, state2, null));

         EffectsKt.LaunchedEffect(remembered, (Function2)remembered2, composer2, 0);
         boolean isToastVisible = isToastVisible(state2);
         remembered2 = modifier;
         FiniteAnimationSpec finiteAnimationSpec = ComposeUiReflectBridge.AnimationSpecKt_spring$default(1.0F, 200.0F, null, 4, null);
         Object cachedValue = composer2.rememberedValue();
         Object item;
         if (cachedValue == Composer.Companion.getEmpty()) {
            FiniteAnimationSpec finiteAnimationSpec2 = finiteAnimationSpec;
            boolean matched = isToastVisible;
            Function1 callback = number -> NotificationOverlayKt.slideInInitialOffset(KotlinReflectBridge.unboxInt(number));
            isToastVisible = matched;
            remembered2 = modifier;
            finiteAnimationSpec = finiteAnimationSpec2;
            composer2.updateRememberedValue(callback);
            item = callback;
         } else {
            item = cachedValue;
         }

         EnterTransition enterTransition = EnterExitTransitionKt.slideInHorizontally(finiteAnimationSpec, (Function1)item);
         item = ComposeInteraction.tween(200, 0, null, 6);
         Object remembered3 = ComposeStateUtils.remember(composer2, () -> (Function1) (number -> NotificationOverlayKt.slideOutTargetOffset(KotlinReflectBridge.unboxInt(number))));

         AnimatedVisibilityKt.AnimatedVisibility(
            isToastVisible,
            (Modifier)remembered2,
            enterTransition,
            EnterExitTransitionKt.slideOutHorizontally((FiniteAnimationSpec)item, (Function1)remembered3),
            null,
            ((kotlin.jvm.functions.Function3)(ComposableLambdaKt.rememberComposableLambda(-666784524, true, ((kotlin.jvm.functions.Function3) (animatedVisibilityScope, composer, number) -> NotificationOverlayKt.renderAnimatedToastCard(dpSize, toastNotification, (androidx.compose.animation.AnimatedVisibilityScope) animatedVisibilityScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54))),
            composer2,
            196608 | 112 & index >> 3,
            16
         );
      } else {
         composer2.skipToGroupEnd();
      }

      ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
      if (scopeUpdateScope != null) {
         final androidx.compose.ui.Modifier captured1 = modifier;
         scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> NotificationOverlayKt.recomposeNotificationToast(toastNotification, action, captured1, idx, defaultFlags, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }
   }

   private static final boolean isToastVisible(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (Boolean)state2.getValue();
   }

   private static final void setToastVisible(MutableState state, boolean flag) {
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public static final Object getNotificationIdKey(ToastNotification toastNotification) {
      return toastNotification.getId();
   }

   public static final Unit populateNotificationItems(LazyListScope lazyListScope) {
      List activeToasts = ToastNotificationManager.INSTANCE.getActiveToasts();
      Function1 callback = toastNotification -> NotificationOverlayKt.getNotificationIdKey((ToastNotification) toastNotification);
      Function1 callback2 = NotificationOverlayKt.NullContentTypeLambda.INSTANCE;
      lazyListScope.items(
         activeToasts.size(),
         callback != null ? new NotificationOverlayKt.NotificationContentTypeLambda(callback, activeToasts) : null,
         new NotificationOverlayKt.NotificationItemKeyLambda(callback2, activeToasts),
         (((kotlin.jvm.functions.Function4) ComposableLambdaKt.composableLambdaInstance(802480018, true, new NotificationOverlayKt.NotificationItemContentLambda(activeToasts))))
      );
      return Unit.INSTANCE;
   }

   public static final Unit recomposeNotificationOverlay(int idx, Composer composer, int changed) {
      renderNotificationOverlay(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
      return Unit.INSTANCE;
   }

   public static final int slideInInitialOffset(int idx) {
      return idx;
   }

   public static final int slideOutTargetOffset(int idx) {
      return idx;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderToastBody(ToastNotification toastNotification, BoxScope boxScope, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
         Modifier Companion = Modifier.Companion;
         byte sizeDp = 14;
         byte sizeDp2 = 0;
         Modifier modifier = ComposeLayout.paddingAll(Companion, ComposeUnits.dp((float)sizeDp));
         sizeDp2 = 12;
         androidx.compose.foundation.layout.Arrangement.Horizontal horizontal = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp2));
         androidx.compose.ui.Alignment.Vertical centerVertically = Alignment.Companion.getCenterVertically();
         short mask = 438;
         MeasurePolicy measurePolicy = RowKt.rowMeasurePolicy(horizontal, centerVertically, composer, 14 & mask >> 3 | 112 & mask >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy, modifier);
         RowScope rowScope = RowScopeInstance.INSTANCE;
         Modifier modifier3 = ComposeLayout.rowWeight(rowScope, Modifier.Companion, 1.0F, false, 2);
         byte sizeDp3 = 4;
         Vertical vertical = ComposeLayout.spacedBy(ComposeUnits.dp((float)sizeDp3));
         byte sizeDp4 = 48;
         Horizontal start = Alignment.Companion.getStart();
         MeasurePolicy measurePolicy2 = ColumnKt.columnMeasurePolicy(vertical, start, composer, 14 & sizeDp4 >> 3 | 112 & sizeDp4 >> 3);
         ComposeLayoutHelpers.beginLayoutNode(composer, measurePolicy2, modifier3);
         ComposeUiReflectBridge.TextKt_Text__4IGK_g(
            toastNotification.getTitle(),
            null,
            ComposeUiReflectBridge.ColorScheme_getOnBackground_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6)),
            TextUnitKt.getSp(15),
            null,
            FontWeight.Companion.getSemiBold(),
            null,
            0L,
            null,
            null,
            0L,
            0,
            false,
            0,
            0,
            null,
            null,
            composer,
            199680,
            0,
            131026
         );
         ComposeUiReflectBridge.TextKt_Text__4IGK_g(
            toastNotification.getMessage(),
            null,
            ComposeGraphics.colorWithAlpha(ComposeUiReflectBridge.ColorScheme_getOnSurface_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer, 6)), 0.9F),
            TextUnitKt.getSp(13),
            null,
            FontWeight.Companion.getNormal(),
            null,
            0L,
            null,
            null,
            0L,
            0,
            false,
            0,
            0,
            null,
            null,
            composer,
            199680,
            0,
            131026
         );
         composer.endNode();
         Companion = Modifier.Companion;
         byte sizeDp5 = 4;
         Companion = ComposeLayout.width(Companion, ComposeUnits.dp((float)sizeDp5));
         byte sizeDp6 = 48;
         Companion = ComposeLayout.height(Companion, ComposeUnits.dp((float)sizeDp6));
         Color tintColor = toastNotification.getType().getTintColor();
         long val;
         if (tintColor == null) {
            composer.startReplaceGroup(-1439804215);
            long color = ThemeColors.INSTANCE.primary(composer, 6);
            composer.endReplaceGroup();
            val = color;
         } else {
            composer.startReplaceGroup(-1439805424);
            composer.endReplaceGroup();
            val = ComposeGraphics.colorUnbox(tintColor);
         }

         byte sizeDp7 = 2;
         BoxKt.Box(
            ComposeGraphics.background(Companion, val, ComposeGraphics.roundedCornerShape(ComposeUnits.dp((float)sizeDp7))),
            composer,
            0
         );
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
   public static final Unit renderAnimatedToastCard(float floatVal, ToastNotification toastNotification, AnimatedVisibilityScope animatedVisibilityScope, Composer composer2, int idx) {
      if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
         Modifier Companion = Modifier.Companion;
         short mask = 200;
         float dpSize = ComposeUnits.dp((float)mask);
         mask = 350;
         Companion = ComposeUiReflectBridge.SizeKt_widthIn_VpY3zN4(Companion, dpSize, ComposeUnits.dp((float)mask));
         byte sizeDp = 8;
         Companion = ComposeUiReflectBridge.ShadowKt_shadow_s4CzXII$default(
            Companion,
            ComposeUnits.dp((float)sizeDp),
            ComposeGraphics.roundedCornerShape(floatVal),
            false,
            0L,
            0L,
            28,
            null
         );
         sizeDp = 1;
         BlurContainers.frostedPanel(
            ComposeGraphics.border(Companion, ComposeUnits.dp((float)sizeDp), ComposeGraphics.colorWithAlpha(ComposeUiReflectBridge.ColorScheme_getOnSurface_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer2, 6)), 0.35F), ComposeGraphics.roundedCornerShape(floatVal)),
            floatVal,
            ComposeGraphics.colorWithAlpha(ComposeUiReflectBridge.ColorScheme_getSurface_0d7_KjU(MaterialTheme.INSTANCE.getColorScheme(composer2, 6)), 0.5F),
            0.0F,
            null,
            ComposableLambdaKt.rememberComposableLambda(-1922454176, true, ((kotlin.jvm.functions.Function3) (boxScope, composer, number) -> NotificationOverlayKt.renderToastBody(toastNotification, (androidx.compose.foundation.layout.BoxScope) boxScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
            composer2,
            196656,
            24
         );
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public static final Unit recomposeNotificationToast(ToastNotification toastNotification, Function0 action, Modifier modifier, int idx, int index, Composer composer, int changed) {
      renderNotificationToast(toastNotification, action, modifier, composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1), index);
      return Unit.INSTANCE;
   }

   public static final void accessSetToastVisible(MutableState state, boolean flag) {
      setToastVisible(state, flag);
   }

   public static final void accessRenderNotificationToast(ToastNotification toastNotification, Function0 action, Modifier modifier, Composer composer, int idx, int defaultFlags) {
      renderNotificationToast(toastNotification, action, modifier, composer, idx, defaultFlags);
   }

   public static final class NotificationItemKeyLambda implements Function1 {
      public final Function1 keySelector;
      public final List items;

      public NotificationItemKeyLambda(Function1 keySelector2, List items2) {
         this.keySelector = keySelector2;
         this.items = items2;
      }

      public final Object invokeKeyAt(int idx) {
         return this.keySelector.invoke(this.items.get(idx));
      }

      @Override
      public Object invoke(Object obj) {
         return this.invokeKeyAt(((Number)obj).intValue());
      }
   }

   public static final class NullContentTypeLambda implements Function1 {
      public static final NotificationOverlayKt.NullContentTypeLambda INSTANCE = new NotificationOverlayKt.NullContentTypeLambda();

      public final Void invokeNullType(Object obj) {
         return null;
      }

      @Override
      public Object invoke(Object obj) {
         return this.invokeNullType(obj);
      }
   }

   public static final class DismissNotificationCallback implements Function0 {
      public final ToastNotification notification;

      public DismissNotificationCallback(ToastNotification notification2) {
         this.notification = notification2;
      }

      public final void dismissNotification() {
         ToastNotificationManager.INSTANCE.dismissToast(this.notification.getId());
      }

      @Override
      public Object invoke() {
         this.dismissNotification();
         return Unit.INSTANCE;
      }
   }

   public static final class NotificationContentTypeLambda implements Function1 {
      public final Function1 contentTypeSelector;
      public final List items;

      public NotificationContentTypeLambda(Function1 contentTypeSelector2, List items2) {
         this.contentTypeSelector = contentTypeSelector2;
         this.items = items2;
      }

      public final Object invokeContentTypeAt(int idx) {
         return this.contentTypeSelector.invoke(this.items.get(idx));
      }

      @Override
      public Object invoke(Object obj) {
         return this.invokeContentTypeAt(((Number)obj).intValue());
      }
   }

   public static final class NotificationItemContentLambda implements Function4 {
      public final List items;

      public NotificationItemContentLambda(List items2) {
         this.items = items2;
      }

      @Composable
      public final void renderItemAt(LazyItemScope lazyItemScope, int idx, Composer composer, int changed) {
         int index = changed;
         if ((changed & 6) == 0) {
            index = changed | (composer.changed(lazyItemScope) ? 4 : 2);
         }

         if ((changed & 48) == 0) {
            index |= composer.changed(idx) ? 32 : 16;
         }

         if (composer.shouldExecute((index & 147) != 146, index & 1)) {
            if (ComposerKt.isTraceInProgress()) {
               ComposerKt.traceEventStart(802480018, index, -1, "androidx.compose.foundation.lazy.items.<anonymous> (LazyDsl.kt:179)");
            }

            Object obj = this.items.get(idx);
            int index2 = 14 & index;
            ToastNotification toastNotification = (ToastNotification)obj;
            composer.startReplaceGroup(1600157902);
            ToastNotification toastNotification2 = toastNotification;
            boolean flag = (index2 & 112 ^ 48) > 32 && composer.changedInstance(toastNotification) || (index2 & 48) == 32;
            Object cachedValue = composer.rememberedValue();
            if (!flag && cachedValue != Composer.Companion.getEmpty()) {
               obj = cachedValue;
            } else {
               obj = new NotificationOverlayKt.DismissNotificationCallback(toastNotification);
               toastNotification2 = toastNotification;
               Function0 action = (Function0)obj;
               composer.updateRememberedValue(action);
               obj = action;
            }

            NotificationOverlayKt.accessRenderNotificationToast(
               toastNotification2,
               (Function0)obj,
               ComposeUiReflectBridge.LazyItemScope_animateItem$default(lazyItemScope, Modifier.Companion, null, null, null, 7, null),
               composer,
               ToastNotification.STABILITY_FLAGS | 14 & index2 >> 3,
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

      @Override
      public Object invoke(Object obj, Object obj2, Object obj3, Object obj4) {
         this.renderItemAt((LazyItemScope)obj, ((Number)obj2).intValue(), (Composer)obj3, ((Number)obj4).intValue());
         return Unit.INSTANCE;
      }
   }

   public static final class NotificationAutoDismissCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final ToastNotification notification;
      public final Function0 onDismiss;
      public final MutableState visibleState;

      public NotificationAutoDismissCoroutine(ToastNotification notification2, Function0 onDismiss2, MutableState visibleState2, Continuation continuation) {
         super(2, continuation);
         this.notification = notification2;
         this.onDismiss = onDismiss2;
         this.visibleState = visibleState2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         label17: {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  NotificationOverlayKt.accessSetToastVisible(this.visibleState, true);
                  long val = DurationKt.toDuration(this.notification.getDuration(), DurationUnit.MILLISECONDS);
                  Continuation continuation = this;
                  this.label = 1;
                  if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  break;
               case 1:
                  ResultKt.throwOnFailure(obj);
                  break;
               case 2:
                  ResultKt.throwOnFailure(obj);
                  break label17;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            NotificationOverlayKt.accessSetToastVisible(this.visibleState, false);
            long val2 = DurationKt.toDuration(300, DurationUnit.MILLISECONDS);
            Continuation continuation2 = this;
            this.label = 2;
            if (KotlinStdlib.delayDuration(val2, continuation2) == coroutineSuspended) {
               return coroutineSuspended;
            }
         }

         this.onDismiss.invoke();
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new NotificationOverlayKt.NotificationAutoDismissCoroutine(this.notification, this.onDismiss, this.visibleState, continuation);
      }

      public final Object launchAutoDismiss(CoroutineScope scope, Continuation continuation) {
         return ((NotificationOverlayKt.NotificationAutoDismissCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchAutoDismiss((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
