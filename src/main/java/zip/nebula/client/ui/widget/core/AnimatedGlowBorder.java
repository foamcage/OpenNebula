package zip.nebula.client.ui.widget.core;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.animation.core.Easing;
import androidx.compose.animation.core.EasingFunctionsKt;
import androidx.compose.animation.core.FiniteAnimationSpec;
import androidx.compose.animation.core.Transition;
import androidx.compose.animation.core.Transition.Segment;
import androidx.compose.animation.core.TransitionKt;
import androidx.compose.animation.core.TransitionState;
import androidx.compose.animation.core.TweenSpec;
import androidx.compose.animation.core.TwoWayConverter;
import androidx.compose.animation.core.VectorConvertersKt;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.Snapshot;
import androidx.compose.runtime.snapshots.Snapshot.Companion;
import androidx.compose.ui.Modifier;
import androidx.compose.ui.draw.DrawModifierKt;
import androidx.compose.ui.geometry.RoundRectKt;
import androidx.compose.ui.geometry.Size;
import androidx.compose.ui.graphics.ClipOp;
import androidx.compose.ui.graphics.PaintingStyle;
import androidx.compose.ui.graphics.Path;
import androidx.compose.ui.graphics.PathMeasure;
import androidx.compose.ui.graphics.PathMeasure_nonAndroidKt;
import androidx.compose.ui.graphics.Path_nonAndroidKt;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.StrokeJoin;
import androidx.compose.ui.graphics.drawscope.ContentDrawScope;
import androidx.compose.ui.graphics.drawscope.DrawContext;
import androidx.compose.ui.graphics.drawscope.DrawScope;
import androidx.compose.ui.graphics.drawscope.DrawTransform;
import androidx.compose.ui.graphics.drawscope.Stroke;
import androidx.compose.ui.platform.CompositionLocalsKt;
import androidx.compose.ui.unit.Density;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function3;
import kotlin.jvm.internal.FloatCompanionObject;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.render.world.NebulaBlurFilter;
import zip.nebula.client.ui.render.canvas.NebulaPaint;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeInteraction;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class AnimatedGlowBorder {
   @Composable
   public static final Modifier renderGlowBorder(
      Modifier modifier,
      TransitionState transitionState,
      Function0 action,
      Function0 action2,
      float floatVal,
      float floatVal2,
      float floatVal3,
      float floatVal4,
      float floatVal5,
      int idx,
      Easing easing,
      Composer composer2,
      int offset,
      int changed,
      int defaultFlags
   ) {
      if ((defaultFlags & 4) != 0) {
         action2 = action;
      }

      if ((defaultFlags & 8) != 0) {
         byte sizeDp = 1;
         floatVal = ComposeUnits.dp((float)sizeDp);
      }

      if ((defaultFlags & 16) != 0) {
         byte sizeDp2 = 14;
         floatVal2 = ComposeUnits.dp((float)sizeDp2);
      }

      if ((defaultFlags & 32) != 0) {
         byte sizeDp3 = 6;
         floatVal3 = ComposeUnits.dp((float)sizeDp3);
      }

      if ((defaultFlags & 64) != 0) {
         floatVal4 = 0.7F;
      }

      if ((defaultFlags & 256) != 0) {
         idx = 1200;
      }

      if ((defaultFlags & 512) != 0) {
         easing = EasingFunctionsKt.getEaseInOutExpo();
      }

      Transition transition = TransitionKt.rememberTransition(transitionState, "animatedGlowBorder", composer2, 48 | TransitionState.$stable | 14 & offset >> 3, 0);
      final int captured1 = idx;
      final androidx.compose.animation.core.Easing captured2 = easing;
      Function3 content = (segment, composer, number) -> AnimatedGlowBorder.renderGlowBorder(captured1, captured2, (androidx.compose.animation.core.Transition.Segment) segment, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue());
      String str = "glowProgress";
      short mask = 384;
      Transition transition2 = transition;
      TwoWayConverter vectorConverter = VectorConvertersKt.getVectorConverter(FloatCompanionObject.INSTANCE);
      int index = 14 & mask | 896 & mask << 3 | 7168 & mask << 3 | 57344 & mask << 3;
      Object obj;
      if (!transition.isSeeking()) {
         composer2.startReplaceGroup(1666573488);
         boolean matched = (index & 14 ^ 6) > 4 && composer2.changed(transition) || (index & 6) == 4;
         Object cachedValue = composer2.rememberedValue();
         if (!matched && cachedValue != Composer.Companion.getEmpty()) {
            obj = cachedValue;
         } else {
            Companion Companion = Snapshot.Companion;
            Snapshot currentThreadSnapshot = Companion.getCurrentThreadSnapshot();
            Function1 callback = currentThreadSnapshot != null ? currentThreadSnapshot.getReadObserver() : null;
            Snapshot snapshot = Companion.makeCurrentNonObservable(currentThreadSnapshot);

            Object item;
            try {
               item = transition2.getCurrentState();
            } finally {
               Companion.restoreNonObservable(currentThreadSnapshot, snapshot, callback);
            }

            composer2.updateRememberedValue(item);
            obj = item;
         }

         Object item2 = obj;
         composer2.endReplaceGroup();
         obj = (Function3)item2;
      } else {
         composer2.startReplaceGroup(1666827533);
         composer2.endReplaceGroup();
         obj = (Function3)transition.getCurrentState();
      }

      Object item3 = obj;
      boolean matched2 = (Boolean)item3;
      composer2.startReplaceGroup(1494260765);
      float amount = matched2 ? 1.0F : 0.0F;
      composer2.endReplaceGroup();
      Float amount2 = amount;
      boolean matched3 = (index & 14 ^ 6) > 4 && composer2.changed(transition) || (index & 6) == 4;
      boolean matched4 = false;
      Object cachedValue2 = composer2.rememberedValue();
      if (!matched3 && cachedValue2 != Composer.Companion.getEmpty()) {
         obj = cachedValue2;
      } else {
         androidx.compose.runtime.State state = SnapshotStateKt.derivedStateOf(new AnimatedGlowBorder.TransformCallback(transition));
         composer2.updateRememberedValue(state);
         obj = state;
      }

      androidx.compose.runtime.State state2 = (androidx.compose.runtime.State)obj;
      obj = state2.getValue();
      matched2 = (Boolean)obj;
      composer2.startReplaceGroup(1494260765);
      amount = matched2 ? 1.0F : 0.0F;
      composer2.endReplaceGroup();
      Float amount3 = amount;
      obj = content;
      matched4 = (index & 14 ^ 6) > 4 && composer2.changed(transition) || (index & 6) == 4;
      Object cachedValue3 = composer2.rememberedValue();
      Object item4;
      if (!matched4 && cachedValue3 != Composer.Companion.getEmpty()) {
         item4 = cachedValue3;
      } else {
         item4 = SnapshotStateKt.derivedStateOf(new AnimatedGlowBorder.SegmentMapper(transition));
         obj = content;
         androidx.compose.runtime.State state3 = (androidx.compose.runtime.State)item4;
         composer2.updateRememberedValue(state3);
         item4 = state3;
      }

      androidx.compose.runtime.State state4 = (androidx.compose.runtime.State)item4;
      FiniteAnimationSpec finiteAnimationSpec = (FiniteAnimationSpec)((kotlin.jvm.functions.Function3)obj).invoke(state4.getValue(), composer2, 112 & index >> 3);
      state4 = TransitionKt.createTransitionAnimation(transition, amount2, amount3, finiteAnimationSpec, vectorConverter, str, composer2, 14 & index | 57344 & index << 9 | 458752 & index << 6);
      CompositionLocal localDensity = CompositionLocalsKt.getLocalDensity();
      Object item5 = composer2.consume(localDensity);
      Density density = (Density)item5;
      float pxValue = ComposeUnits.densityToPx(density, floatVal);
      float pxValue2 = ComposeUnits.densityToPx(density, floatVal2);
      float pxValue3 = ComposeUnits.densityToPx(density, floatVal3);
      float pxValue4 = ComposeUnits.densityToPx(density, floatVal5);
      Object cachedValue4 = composer2.rememberedValue();
      if (cachedValue4 == Composer.Companion.getEmpty()) {
         NebulaPaint nebulaPaint = new NebulaPaint();
         composer2.updateRememberedValue(nebulaPaint);
         obj = nebulaPaint;
      } else {
         obj = (Function3)cachedValue4;
      }

      NebulaPaint nebulaPaint2 = (NebulaPaint)obj;
      Object cachedValue5 = composer2.rememberedValue();
      if (cachedValue5 == Composer.Companion.getEmpty()) {
         PathMeasure pathMeasure = PathMeasure_nonAndroidKt.PathMeasure();
         composer2.updateRememberedValue(pathMeasure);
         obj = pathMeasure;
      } else {
         obj = (Function3)cachedValue5;
      }

      PathMeasure pathMeasure2 = (PathMeasure)obj;
      Object cachedValue6 = composer2.rememberedValue();
      if (cachedValue6 == Composer.Companion.getEmpty()) {
         Path path = Path_nonAndroidKt.Path();
         composer2.updateRememberedValue(path);
         obj = path;
      } else {
         obj = (Function3)cachedValue6;
      }

      Path path2 = (Path)obj;
      Object cachedValue7 = composer2.rememberedValue();
      if (cachedValue7 == Composer.Companion.getEmpty()) {
         Path path3 = Path_nonAndroidKt.Path();
         composer2.updateRememberedValue(path3);
         obj = path3;
      } else {
         obj = (Function3)cachedValue7;
      }

      Path path4 = (Path)obj;
      Object cachedValue8 = composer2.rememberedValue();
      if (cachedValue8 == Composer.Companion.getEmpty()) {
         matched3 = false;
         Path path5 = Path_nonAndroidKt.Path();
         composer2.updateRememberedValue(path5);
         obj = path5;
      } else {
         obj = (Function3)cachedValue8;
      }

      cachedValue4 = (Path)obj;
      state4 = (androidx.compose.runtime.State)composer2.rememberedValue();
      matched3 = false;
      if (state4 == Composer.Companion.getEmpty()) {
         matched4 = false;
         MutableState state5 = ComposeStateUtils.mutableStateOf(null);
         composer2.updateRememberedValue(state5);
         obj = state5;
      } else {
         obj = state4;
      }

      MutableState state6 = (MutableState)obj;
      Object cachedValue9 = composer2.rememberedValue();
      matched4 = false;
      if (cachedValue9 == Composer.Companion.getEmpty()) {
         cachedValue2 = ComposeStateUtils.mutableStateOf(ComposeUnits.sizeBox(ComposeUnits.sizeZero()));
         composer2.updateRememberedValue(cachedValue2);
         obj = (Function3)cachedValue2;
      } else {
         obj = (Function3)cachedValue9;
      }

      MutableState state7 = (MutableState)obj;
      Modifier modifier2 = modifier;
      boolean matched5 = composer2.changed(state4)
         | composer2.changed(pxValue)
         | composer2.changed(pxValue4)
         | composer2.changedInstance(pathMeasure2)
         | composer2.changedInstance(path2)
         | composer2.changedInstance(path4)
         | composer2.changedInstance(cachedValue4)
         | ((offset & 896 ^ 384) > 256 && composer2.changed(action) || (offset & 384) == 256)
         | composer2.changedInstance(nebulaPaint2)
         | ((offset & 29360128 ^ 12582912) > 8388608 && composer2.changed(floatVal4) || (offset & 12582912) == 8388608)
         | composer2.changed(pxValue3)
         | composer2.changed(pxValue2)
         | ((offset & 7168 ^ 3072) > 2048 && composer2.changed(action2) || (offset & 3072) == 2048);
      matched3 = false;
      Object cachedValue10 = composer2.rememberedValue();
      if (!matched5 && cachedValue10 != Composer.Companion.getEmpty()) {
         item4 = cachedValue10;
      } else {
         final androidx.compose.ui.graphics.Path captured3 = (Path)cachedValue4;
         final float captured4 = floatVal4;
         final kotlin.jvm.functions.Function0 captured5 = action2;
         final androidx.compose.runtime.State captured6 = state4;
         item4 = ((kotlin.jvm.functions.Function1) contentDrawScope -> AnimatedGlowBorder.drawPathMeasure(pathMeasure2, path2, path4, captured3, action, nebulaPaint2, captured4, pxValue, captured5, captured6, state7, pxValue4, state6, pxValue3, pxValue2, (androidx.compose.ui.graphics.drawscope.ContentDrawScope) contentDrawScope));
         modifier2 = modifier;
         Function1 callback2 = (Function1)item4;
         composer2.updateRememberedValue(callback2);
         item4 = callback2;
      }

      return DrawModifierKt.drawWithContent(modifier2, (Function1)item4);
   }

   private static final float resolveUiState(androidx.compose.runtime.State state) {
      return ((Number)state.getValue()).floatValue();
   }

   private static final Path resolvePath(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return (Path)state2.getValue();
   }

   private static final void handleMutableState(MutableState state, Path path) {
      state.setValue(path);
   }

   private static final long resolveMutableState(MutableState state) {
      androidx.compose.runtime.State state2 = state;
      return ComposeUnits.sizeUnbox((Size)state2.getValue());
   }

   private static final void handleMutableStateAlt(MutableState state, long longVal) {
      Size size = ComposeUnits.sizeBox(longVal);
      state.setValue(size);
   }

   @Composable
   public static final FiniteAnimationSpec renderGlowBorder(int idx, Easing easing, Segment segment, Composer composer, int changed) {
      composer.startReplaceGroup(-1138693512);
      TweenSpec tweenSpec = ComposeInteraction.tween(idx, 0, easing, 2);
      composer.endReplaceGroup();
      return tweenSpec;
   }

   public static final Unit drawPathMeasure(
      PathMeasure pathMeasure,
      Path path,
      Path path2,
      Path path3,
      Function0 action,
      NebulaPaint nebulaPaint,
      float floatVal,
      float floatVal2,
      Function0 action2,
      androidx.compose.runtime.State state,
      MutableState state2,
      float floatVal3,
      MutableState state3,
      float floatVal4,
      float floatVal5,
      ContentDrawScope contentDrawScope
   ) {
      float amount = resolveUiState(state);
      if (amount == 0.0F) {
         contentDrawScope.drawContent();
         return Unit.INSTANCE;
      } else {
         if (!ComposeTextUnitReflectBridge.Size_equals_impl0(ComposeGraphics.contentDrawScopeSize(contentDrawScope), resolveMutableState(state2))) {
            Path path4 = Path_nonAndroidKt.Path();
            float amount2 = floatVal2 / 2.0F;
            long val = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
            int idx = (int)(val >> 32);
            int index = 0;
            float amount3 = Float.intBitsToFloat(idx) - amount2 * (float)2;
            long val2 = ComposeGraphics.contentDrawScopeSize(contentDrawScope);
            index = (int)(val2 & 4294967295L);
            float amount4 = Float.intBitsToFloat(index) - amount2 * (float)2;
            float amount5 = RangesKt.coerceAtMost(floatVal3, Math.min(amount3, amount4) / 2.0F);
            ComposeGraphicsReflectBridge.Path_addRoundRect$default(path4, RoundRectKt.RoundRect(amount2, amount2, amount2 + amount3, amount2 + amount4, amount5, amount5), null, 2, null);
            handleMutableState(state3, path4);
            pathMeasure.setPath(resolvePath(state3), false);
            handleMutableStateAlt(state2, ComposeGraphics.contentDrawScopeSize(contentDrawScope));
         }

         Path path5 = resolvePath(state3);
         if (path5 == null) {
            contentDrawScope.drawContent();
            return Unit.INSTANCE;
         } else {
            float length = pathMeasure.getLength();
            if (length == 0.0F) {
               contentDrawScope.drawContent();
               return Unit.INSTANCE;
            } else {
               Path path6;
               if (amount >= 0.999F) {
                  path6 = path5;
               } else {
                  float amount6 = length / 2.0F * amount;
                  path.reset();
                  path2.reset();
                  pathMeasure.getSegment(0.0F, amount6, path, true);
                  pathMeasure.getSegment(length - amount6, length, path2, true);
                  path3.reset();
                  ComposeGraphicsReflectBridge.Path_addPath_Uv8p0NA$default(path3, path, 0L, 2, null);
                  ComposeGraphicsReflectBridge.Path_addPath_Uv8p0NA$default(path3, path2, 0L, 2, null);
                  path6 = path3;
               }

               Path path7 = path6;
               ComposeGraphicsReflectBridge.Brush_applyTo_Pq9zytI(
                  (androidx.compose.ui.graphics.Brush)action.invoke(), ComposeGraphics.contentDrawScopeSize(contentDrawScope), nebulaPaint, floatVal * amount
               );
               int index2 = 0;
               nebulaPaint.setStyle_k9PVt8s(ComposeGraphicsReflectBridge.PaintingStyle$Companion_getStroke_TiuSbCo(PaintingStyle.Companion));
               nebulaPaint.setStrokeWidth(floatVal4);
               nebulaPaint.setStrokeCap_BeK7IIE(ComposeGraphics.strokeCapRound());
               nebulaPaint.setStrokeJoin_Ww9F2mQ(ComposeGraphics.strokeJoinRound());
               nebulaPaint.setAntiAlias(true);
               nebulaPaint.setStrokeStyle(new NebulaBlurFilter(floatVal5 / 3.0F * amount));
               if (!path7.isEmpty()) {
                  contentDrawScope.getDrawContext().getCanvas().drawPath(path7, nebulaPaint);
               }

               contentDrawScope.drawContent();
               if (!path7.isEmpty()) {
                  DrawScope drawScope = contentDrawScope;
                  Path path8 = path5;
                  index2 = ComposeGraphicsReflectBridge.ClipOp$Companion_getIntersect_rtfAjoo(ClipOp.Companion);
                  DrawScope drawScope2 = drawScope;
                  DrawContext drawContext = drawScope.getDrawContext();
                  long val3 = ComposeGraphicsReflectBridge.DrawContext_getSize_NH_jbRc(drawContext);
                  drawContext.getCanvas().save();

                  try {
                     DrawTransform transform = drawContext.getTransform();
                     ComposeGraphicsReflectBridge.DrawTransform_clipPath_mtrdD_E(transform, path8, index2);
                     drawScope2.getDrawContext().getCanvas().drawPath(path7, nebulaPaint);
                  } finally {
                     drawContext.getCanvas().restore();
                     ComposeGraphicsReflectBridge.DrawContext_setSize_uvyYCjk(drawContext, val3);
                  }

                  if (floatVal2 > 0.0F) {
                     ComposeGraphicsReflectBridge.DrawScope_drawPath_GBMwjPU$default(
                        contentDrawScope,
                        path7,
                        (androidx.compose.ui.graphics.Brush)action2.invoke(),
                        amount,
                        KotlinReflectBridge.newSynthetic(Stroke.class, "(FFIILandroidx/compose/ui/graphics/PathEffect;ILkotlin/jvm/internal/DefaultConstructorMarker;)V", floatVal2, 0.0F, ComposeGraphics.strokeCapRound(), ComposeGraphics.strokeJoinRound(), null, 18, null),
                        null,
                        0,
                        48,
                        null
                     );
                  }
               }

               return Unit.INSTANCE;
            }
         }
      }
   }

   public static final class SegmentMapper implements Function0 {
      public final Transition transition;

      public SegmentMapper(Transition transition2) {
         this.transition = transition2;
      }

      public final Segment getSegment() {
         return this.transition.getSegment();
      }

      @Override
      public Object invoke() {
         return this.getSegment();
      }
   }

   public static final class TransformCallback implements Function0 {
      public final Transition transition;

      public TransformCallback(Transition transition2) {
         this.transition = transition2;
      }

      @Override
      public final Object invoke() {
         return this.transition.getTargetState();
      }
   }
}
