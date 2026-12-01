package zip.nebula.client.util.kotlin;

import java.lang.invoke.MethodHandle;

public final class ComposeUiReflectBridge {
   private ComposeUiReflectBridge() {}

   private static final MethodHandle[] HANDLES = new MethodHandle[134];

   private static MethodHandle mh(int idx, boolean isStatic, String owner, String name, String desc) {
      MethodHandle h = HANDLES[idx];
      if (h != null) return h;
      h = isStatic ? KotlinReflectBridge.bindStatic(owner, name, desc) : KotlinReflectBridge.bindVirtual(owner, name, desc);
      HANDLES[idx] = h;
      return h;
   }

   /** Bridges {@code androidx.compose.material3.TextKt#Text-Nvy7gAk(Ljava/lang/String;Landroidx/compose/ui/Modifier;JLandroidx/compose/foundation/text/TextAutoSize;JLandroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontFamily;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/text/style/TextAlign;JIZIILkotlin/jvm/functions/Function1;Landroidx/compose/ui/text/TextStyle;Landroidx/compose/runtime/Composer;III)V}. */
   public static void TextKt_Text_Nvy7gAk(java.lang.String p0, androidx.compose.ui.Modifier p1, long p2, androidx.compose.foundation.text.TextAutoSize p3, long p4, androidx.compose.ui.text.font.FontStyle p5, androidx.compose.ui.text.font.FontWeight p6, androidx.compose.ui.text.font.FontFamily p7, long p8, androidx.compose.ui.text.style.TextDecoration p9, androidx.compose.ui.text.style.TextAlign p10, long p11, int p12, boolean p13, int p14, int p15, kotlin.jvm.functions.Function1 p16, androidx.compose.ui.text.TextStyle p17, androidx.compose.runtime.Composer p18, int p19, int p20, int p21) {
      try {
         mh(0, true, "androidx.compose.material3.TextKt", "Text-Nvy7gAk", "(Ljava/lang/String;Landroidx/compose/ui/Modifier;JLandroidx/compose/foundation/text/TextAutoSize;JLandroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontFamily;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/text/style/TextAlign;JIZIILkotlin/jvm/functions/Function1;Landroidx/compose/ui/text/TextStyle;Landroidx/compose/runtime/Composer;III)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13, p14, p15, p16, p17, p18, p19, p20, p21);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerEventType$Companion#getEnter-7fucELk()I}. */
   public static int PointerEventType$Companion_getEnter_7fucELk(androidx.compose.ui.input.pointer.PointerEventType.Companion p0) {
      try {
         return (int) mh(1, false, "androidx.compose.ui.input.pointer.PointerEventType$Companion", "getEnter-7fucELk", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerEventType$Companion#getMove-7fucELk()I}. */
   public static int PointerEventType$Companion_getMove_7fucELk(androidx.compose.ui.input.pointer.PointerEventType.Companion p0) {
      try {
         return (int) mh(2, false, "androidx.compose.ui.input.pointer.PointerEventType$Companion", "getMove-7fucELk", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerEventType$Companion#getExit-7fucELk()I}. */
   public static int PointerEventType$Companion_getExit_7fucELk(androidx.compose.ui.input.pointer.PointerEventType.Companion p0) {
      try {
         return (int) mh(3, false, "androidx.compose.ui.input.pointer.PointerEventType$Companion", "getExit-7fucELk", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerEventType$Companion#getPress-7fucELk()I}. */
   public static int PointerEventType$Companion_getPress_7fucELk(androidx.compose.ui.input.pointer.PointerEventType.Companion p0) {
      try {
         return (int) mh(4, false, "androidx.compose.ui.input.pointer.PointerEventType$Companion", "getPress-7fucELk", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerEvent#getButton-RaE_XpY()Landroidx/compose/ui/input/pointer/PointerButton;}. */
   public static androidx.compose.ui.input.pointer.PointerButton PointerEvent_getButton_RaE_XpY(androidx.compose.ui.input.pointer.PointerEvent p0) {
      try {
         return (androidx.compose.ui.input.pointer.PointerButton) mh(5, false, "androidx.compose.ui.input.pointer.PointerEvent", "getButton-RaE_XpY", "()Landroidx/compose/ui/input/pointer/PointerButton;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerButton$Companion#getSecondary-UOkNmuc()I}. */
   public static int PointerButton$Companion_getSecondary_UOkNmuc(androidx.compose.ui.input.pointer.PointerButton.Companion p0) {
      try {
         return (int) mh(6, false, "androidx.compose.ui.input.pointer.PointerButton$Companion", "getSecondary-UOkNmuc", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerButton#unbox-impl()I}. */
   public static int PointerButton_unbox_impl(androidx.compose.ui.input.pointer.PointerButton p0) {
      try {
         return (int) mh(7, false, "androidx.compose.ui.input.pointer.PointerButton", "unbox-impl", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerButton$Companion#getPrimary-UOkNmuc()I}. */
   public static int PointerButton$Companion_getPrimary_UOkNmuc(androidx.compose.ui.input.pointer.PointerButton.Companion p0) {
      try {
         return (int) mh(8, false, "androidx.compose.ui.input.pointer.PointerButton$Companion", "getPrimary-UOkNmuc", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerEventType$Companion#getRelease-7fucELk()I}. */
   public static int PointerEventType$Companion_getRelease_7fucELk(androidx.compose.ui.input.pointer.PointerEventType.Companion p0) {
      try {
         return (int) mh(9, false, "androidx.compose.ui.input.pointer.PointerEventType$Companion", "getRelease-7fucELk", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerInputScope#toPx-0680j_4(F)F}. */
   public static float PointerInputScope_toPx_0680j_4(androidx.compose.ui.input.pointer.PointerInputScope p0, float p1) {
      try {
         return (float) mh(10, false, "androidx.compose.ui.input.pointer.PointerInputScope", "toPx-0680j_4", "(F)F").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.IconKt#Icon-ww6aTOc(Landroidx/compose/ui/graphics/painter/Painter;Ljava/lang/String;Landroidx/compose/ui/Modifier;JLandroidx/compose/runtime/Composer;II)V}. */
   public static void IconKt_Icon_ww6aTOc(androidx.compose.ui.graphics.painter.Painter p0, java.lang.String p1, androidx.compose.ui.Modifier p2, long p3, androidx.compose.runtime.Composer p4, int p5, int p6) {
      try {
         mh(11, true, "androidx.compose.material3.IconKt", "Icon-ww6aTOc", "(Landroidx/compose/ui/graphics/painter/Painter;Ljava/lang/String;Landroidx/compose/ui/Modifier;JLandroidx/compose/runtime/Composer;II)V").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.AnimatedContentKt#SizeTransform$default(ZLkotlin/jvm/functions/Function2;ILjava/lang/Object;)Landroidx/compose/animation/SizeTransform;}. */
   public static androidx.compose.animation.SizeTransform AnimatedContentKt_SizeTransform$default(boolean p0, kotlin.jvm.functions.Function2 p1, int p2, java.lang.Object p3) {
      try {
         return (androidx.compose.animation.SizeTransform) mh(12, true, "androidx.compose.animation.AnimatedContentKt", "SizeTransform$default", "(ZLkotlin/jvm/functions/Function2;ILjava/lang/Object;)Landroidx/compose/animation/SizeTransform;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.layout.LayoutCoordinates#getSize-YbymL2g()J}. */
   public static long LayoutCoordinates_getSize_YbymL2g(androidx.compose.ui.layout.LayoutCoordinates p0) {
      try {
         return (long) mh(13, false, "androidx.compose.ui.layout.LayoutCoordinates", "getSize-YbymL2g", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.layout.MeasureScope#roundToPx-0680j_4(F)I}. */
   public static int MeasureScope_roundToPx_0680j_4(androidx.compose.ui.layout.MeasureScope p0, float p1) {
      try {
         return (int) mh(14, false, "androidx.compose.ui.layout.MeasureScope", "roundToPx-0680j_4", "(F)I").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.SizeKt#wrapContentSize$default(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/Alignment;ZILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier SizeKt_wrapContentSize$default(androidx.compose.ui.Modifier p0, androidx.compose.ui.Alignment p1, boolean p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.ui.Modifier) mh(15, true, "androidx.compose.foundation.layout.SizeKt", "wrapContentSize$default", "(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/Alignment;ZILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.SingleValueAnimationKt#animateColorAsState-euL9pac(JLandroidx/compose/animation/core/AnimationSpec;Ljava/lang/String;Lkotlin/jvm/functions/Function1;Landroidx/compose/runtime/Composer;II)Landroidx/compose/runtime/State;}. */
   public static androidx.compose.runtime.State SingleValueAnimationKt_animateColorAsState_euL9pac(long p0, androidx.compose.animation.core.AnimationSpec p1, java.lang.String p2, kotlin.jvm.functions.Function1 p3, androidx.compose.runtime.Composer p4, int p5, int p6) {
      try {
         return (androidx.compose.runtime.State) mh(16, true, "androidx.compose.animation.SingleValueAnimationKt", "animateColorAsState-euL9pac", "(JLandroidx/compose/animation/core/AnimationSpec;Ljava/lang/String;Lkotlin/jvm/functions/Function1;Landroidx/compose/runtime/Composer;II)Landroidx/compose/runtime/State;").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.core.AnimationSpecKt#infiniteRepeatable-9IiC70o$default(Landroidx/compose/animation/core/DurationBasedAnimationSpec;Landroidx/compose/animation/core/RepeatMode;JILjava/lang/Object;)Landroidx/compose/animation/core/InfiniteRepeatableSpec;}. */
   public static androidx.compose.animation.core.InfiniteRepeatableSpec AnimationSpecKt_infiniteRepeatable_9IiC70o$default(androidx.compose.animation.core.DurationBasedAnimationSpec p0, androidx.compose.animation.core.RepeatMode p1, long p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.animation.core.InfiniteRepeatableSpec) mh(17, true, "androidx.compose.animation.core.AnimationSpecKt", "infiniteRepeatable-9IiC70o$default", "(Landroidx/compose/animation/core/DurationBasedAnimationSpec;Landroidx/compose/animation/core/RepeatMode;JILjava/lang/Object;)Landroidx/compose/animation/core/InfiniteRepeatableSpec;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.layout.Placeable$PlacementScope#roundToPx-0680j_4(F)I}. */
   public static int Placeable$PlacementScope_roundToPx_0680j_4(androidx.compose.ui.layout.Placeable.PlacementScope p0, float p1) {
      try {
         return (int) mh(18, false, "androidx.compose.ui.layout.Placeable$PlacementScope", "roundToPx-0680j_4", "(F)I").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.PaddingKt#PaddingValues-0680j_4(F)Landroidx/compose/foundation/layout/PaddingValues;}. */
   public static androidx.compose.foundation.layout.PaddingValues PaddingKt_PaddingValues_0680j_4(float p0) {
      try {
         return (androidx.compose.foundation.layout.PaddingValues) mh(19, true, "androidx.compose.foundation.layout.PaddingKt", "PaddingValues-0680j_4", "(F)Landroidx/compose/foundation/layout/PaddingValues;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorSchemeKt#darkColorScheme-_VG5OTI$default(JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJIILjava/lang/Object;)Landroidx/compose/material3/ColorScheme;}. */
   public static androidx.compose.material3.ColorScheme ColorSchemeKt_darkColorScheme__VG5OTI$default(long p0, long p1, long p2, long p3, long p4, long p5, long p6, long p7, long p8, long p9, long p10, long p11, long p12, long p13, long p14, long p15, long p16, long p17, long p18, long p19, long p20, long p21, long p22, long p23, long p24, long p25, long p26, long p27, long p28, long p29, long p30, long p31, long p32, long p33, long p34, long p35, long p36, long p37, long p38, long p39, long p40, long p41, long p42, long p43, long p44, long p45, long p46, long p47, int p48, int p49, java.lang.Object p50) {
      try {
         return (androidx.compose.material3.ColorScheme) mh(20, true, "androidx.compose.material3.ColorSchemeKt", "darkColorScheme-_VG5OTI$default", "(JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJIILjava/lang/Object;)Landroidx/compose/material3/ColorScheme;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13, p14, p15, p16, p17, p18, p19, p20, p21, p22, p23, p24, p25, p26, p27, p28, p29, p30, p31, p32, p33, p34, p35, p36, p37, p38, p39, p40, p41, p42, p43, p44, p45, p46, p47, p48, p49, p50);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorSchemeKt#lightColorScheme-_VG5OTI$default(JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJIILjava/lang/Object;)Landroidx/compose/material3/ColorScheme;}. */
   public static androidx.compose.material3.ColorScheme ColorSchemeKt_lightColorScheme__VG5OTI$default(long p0, long p1, long p2, long p3, long p4, long p5, long p6, long p7, long p8, long p9, long p10, long p11, long p12, long p13, long p14, long p15, long p16, long p17, long p18, long p19, long p20, long p21, long p22, long p23, long p24, long p25, long p26, long p27, long p28, long p29, long p30, long p31, long p32, long p33, long p34, long p35, long p36, long p37, long p38, long p39, long p40, long p41, long p42, long p43, long p44, long p45, long p46, long p47, int p48, int p49, java.lang.Object p50) {
      try {
         return (androidx.compose.material3.ColorScheme) mh(21, true, "androidx.compose.material3.ColorSchemeKt", "lightColorScheme-_VG5OTI$default", "(JJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJJIILjava/lang/Object;)Landroidx/compose/material3/ColorScheme;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13, p14, p15, p16, p17, p18, p19, p20, p21, p22, p23, p24, p25, p26, p27, p28, p29, p30, p31, p32, p33, p34, p35, p36, p37, p38, p39, p40, p41, p42, p43, p44, p45, p46, p47, p48, p49, p50);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.gestures.DragGestureDetectorKt#detectDragGestures$default(Landroidx/compose/ui/input/pointer/PointerInputScope;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function2;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object DragGestureDetectorKt_detectDragGestures$default(androidx.compose.ui.input.pointer.PointerInputScope p0, kotlin.jvm.functions.Function1 p1, kotlin.jvm.functions.Function0 p2, kotlin.jvm.functions.Function0 p3, kotlin.jvm.functions.Function2 p4, kotlin.coroutines.Continuation p5, int p6, java.lang.Object p7) {
      try {
         return (java.lang.Object) mh(22, true, "androidx.compose.foundation.gestures.DragGestureDetectorKt", "detectDragGestures$default", "(Landroidx/compose/ui/input/pointer/PointerInputScope;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function2;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4, p5, p6, p7);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.window.Popup_skikoKt#Popup-K5zGePQ(Landroidx/compose/ui/Alignment;JLkotlin/jvm/functions/Function0;Landroidx/compose/ui/window/PopupProperties;Lkotlin/jvm/functions/Function2;Landroidx/compose/runtime/Composer;II)V}. */
   public static void Popup_skikoKt_Popup_K5zGePQ(androidx.compose.ui.Alignment p0, long p1, kotlin.jvm.functions.Function0 p2, androidx.compose.ui.window.PopupProperties p3, kotlin.jvm.functions.Function2 p4, androidx.compose.runtime.Composer p5, int p6, int p7) {
      try {
         mh(23, true, "androidx.compose.ui.window.Popup_skikoKt", "Popup-K5zGePQ", "(Landroidx/compose/ui/Alignment;JLkotlin/jvm/functions/Function0;Landroidx/compose/ui/window/PopupProperties;Lkotlin/jvm/functions/Function2;Landroidx/compose/runtime/Composer;II)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.AspectRatioKt#aspectRatio$default(Landroidx/compose/ui/Modifier;FZILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier AspectRatioKt_aspectRatio$default(androidx.compose.ui.Modifier p0, float p1, boolean p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.ui.Modifier) mh(24, true, "androidx.compose.foundation.layout.AspectRatioKt", "aspectRatio$default", "(Landroidx/compose/ui/Modifier;FZILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.EnterExitTransitionKt#expandVertically$default(Landroidx/compose/animation/core/FiniteAnimationSpec;Landroidx/compose/ui/Alignment$Vertical;ZLkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/EnterTransition;}. */
   public static androidx.compose.animation.EnterTransition EnterExitTransitionKt_expandVertically$default(androidx.compose.animation.core.FiniteAnimationSpec p0, androidx.compose.ui.Alignment.Vertical p1, boolean p2, kotlin.jvm.functions.Function1 p3, int p4, java.lang.Object p5) {
      try {
         return (androidx.compose.animation.EnterTransition) mh(25, true, "androidx.compose.animation.EnterExitTransitionKt", "expandVertically$default", "(Landroidx/compose/animation/core/FiniteAnimationSpec;Landroidx/compose/ui/Alignment$Vertical;ZLkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/EnterTransition;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.EnterExitTransitionKt#shrinkVertically$default(Landroidx/compose/animation/core/FiniteAnimationSpec;Landroidx/compose/ui/Alignment$Vertical;ZLkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/ExitTransition;}. */
   public static androidx.compose.animation.ExitTransition EnterExitTransitionKt_shrinkVertically$default(androidx.compose.animation.core.FiniteAnimationSpec p0, androidx.compose.ui.Alignment.Vertical p1, boolean p2, kotlin.jvm.functions.Function1 p3, int p4, java.lang.Object p5) {
      try {
         return (androidx.compose.animation.ExitTransition) mh(26, true, "androidx.compose.animation.EnterExitTransitionKt", "shrinkVertically$default", "(Landroidx/compose/animation/core/FiniteAnimationSpec;Landroidx/compose/ui/Alignment$Vertical;ZLkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/ExitTransition;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.PaddingKt#PaddingValues-YgX7TsA(FF)Landroidx/compose/foundation/layout/PaddingValues;}. */
   public static androidx.compose.foundation.layout.PaddingValues PaddingKt_PaddingValues_YgX7TsA(float p0, float p1) {
      try {
         return (androidx.compose.foundation.layout.PaddingValues) mh(27, true, "androidx.compose.foundation.layout.PaddingKt", "PaddingValues-YgX7TsA", "(FF)Landroidx/compose/foundation/layout/PaddingValues;").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.EnterExitTransitionKt#slideInHorizontally$default(Landroidx/compose/animation/core/FiniteAnimationSpec;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/EnterTransition;}. */
   public static androidx.compose.animation.EnterTransition EnterExitTransitionKt_slideInHorizontally$default(androidx.compose.animation.core.FiniteAnimationSpec p0, kotlin.jvm.functions.Function1 p1, int p2, java.lang.Object p3) {
      try {
         return (androidx.compose.animation.EnterTransition) mh(28, true, "androidx.compose.animation.EnterExitTransitionKt", "slideInHorizontally$default", "(Landroidx/compose/animation/core/FiniteAnimationSpec;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/EnterTransition;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.EnterExitTransitionKt#slideOutHorizontally$default(Landroidx/compose/animation/core/FiniteAnimationSpec;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/ExitTransition;}. */
   public static androidx.compose.animation.ExitTransition EnterExitTransitionKt_slideOutHorizontally$default(androidx.compose.animation.core.FiniteAnimationSpec p0, kotlin.jvm.functions.Function1 p1, int p2, java.lang.Object p3) {
      try {
         return (androidx.compose.animation.ExitTransition) mh(29, true, "androidx.compose.animation.EnterExitTransitionKt", "slideOutHorizontally$default", "(Landroidx/compose/animation/core/FiniteAnimationSpec;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/ExitTransition;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.scene.ComposeScene#sendPointerEvent-r7NapbU$default(Landroidx/compose/ui/scene/ComposeScene;IJJJILandroidx/compose/ui/input/pointer/PointerButtons;Landroidx/compose/ui/input/pointer/PointerKeyboardModifiers;Ljava/lang/Object;Landroidx/compose/ui/input/pointer/PointerButton;FJILjava/lang/Object;)I}. */
   public static int ComposeScene_sendPointerEvent_r7NapbU$default(androidx.compose.ui.scene.ComposeScene p0, int p1, long p2, long p3, long p4, int p5, androidx.compose.ui.input.pointer.PointerButtons p6, androidx.compose.ui.input.pointer.PointerKeyboardModifiers p7, java.lang.Object p8, androidx.compose.ui.input.pointer.PointerButton p9, float p10, long p11, int p12, java.lang.Object p13) {
      try {
         return (int) mh(30, true, "androidx.compose.ui.scene.ComposeScene", "sendPointerEvent-r7NapbU$default", "(Landroidx/compose/ui/scene/ComposeScene;IJJJILandroidx/compose/ui/input/pointer/PointerButtons;Landroidx/compose/ui/input/pointer/PointerKeyboardModifiers;Ljava/lang/Object;Landroidx/compose/ui/input/pointer/PointerButton;FJILjava/lang/Object;)I").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.scene.PointerEventResult#box-impl(I)Landroidx/compose/ui/scene/PointerEventResult;}. */
   public static androidx.compose.ui.scene.PointerEventResult PointerEventResult_box_impl(int p0) {
      try {
         return (androidx.compose.ui.scene.PointerEventResult) mh(31, true, "androidx.compose.ui.scene.PointerEventResult", "box-impl", "(I)Landroidx/compose/ui/scene/PointerEventResult;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerButton#constructor-impl(I)I}. */
   public static int PointerButton_constructor_impl(int p0) {
      try {
         return (int) mh(32, true, "androidx.compose.ui.input.pointer.PointerButton", "constructor-impl", "(I)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerButton#box-impl(I)Landroidx/compose/ui/input/pointer/PointerButton;}. */
   public static androidx.compose.ui.input.pointer.PointerButton PointerButton_box_impl(int p0) {
      try {
         return (androidx.compose.ui.input.pointer.PointerButton) mh(33, true, "androidx.compose.ui.input.pointer.PointerButton", "box-impl", "(I)Landroidx/compose/ui/input/pointer/PointerButton;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.key.KeyEvent_desktopKt#getType-ZmokQxo(Ljava/lang/Object;)I}. */
   public static int KeyEvent_desktopKt_getType_ZmokQxo(java.lang.Object p0) {
      try {
         return (int) mh(34, true, "androidx.compose.ui.input.key.KeyEvent_desktopKt", "getType-ZmokQxo", "(Ljava/lang/Object;)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.key.KeyEventType$Companion#getKeyDown-CS__XNY()I}. */
   public static int KeyEventType$Companion_getKeyDown_CS__XNY(androidx.compose.ui.input.key.KeyEventType.Companion p0) {
      try {
         return (int) mh(35, false, "androidx.compose.ui.input.key.KeyEventType$Companion", "getKeyDown-CS__XNY", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.key.KeyEventType#equals-impl0(II)Z}. */
   public static boolean KeyEventType_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(36, true, "androidx.compose.ui.input.key.KeyEventType", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.focus.FocusManager#clearFocus$default(Landroidx/compose/ui/focus/FocusManager;ZILjava/lang/Object;)V}. */
   public static void FocusManager_clearFocus$default(androidx.compose.ui.focus.FocusManager p0, boolean p1, int p2, java.lang.Object p3) {
      try {
         mh(37, true, "androidx.compose.ui.focus.FocusManager", "clearFocus$default", "(Landroidx/compose/ui/focus/FocusManager;ZILjava/lang/Object;)V").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.key.KeyEvent#unbox-impl()Ljava/lang/Object;}. */
   public static java.lang.Object KeyEvent_unbox_impl(androidx.compose.ui.input.key.KeyEvent p0) {
      try {
         return (java.lang.Object) mh(38, false, "androidx.compose.ui.input.key.KeyEvent", "unbox-impl", "()Ljava/lang/Object;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.SuspendingPointerInputFilter_skikoKt#onPointerEvent-88W8MhQ$default(Landroidx/compose/ui/Modifier;ILandroidx/compose/ui/input/pointer/PointerEventPass;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier SuspendingPointerInputFilter_skikoKt_onPointerEvent_88W8MhQ$default(androidx.compose.ui.Modifier p0, int p1, androidx.compose.ui.input.pointer.PointerEventPass p2, kotlin.jvm.functions.Function2 p3, int p4, java.lang.Object p5) {
      try {
         return (androidx.compose.ui.Modifier) mh(39, true, "androidx.compose.ui.input.pointer.SuspendingPointerInputFilter_skikoKt", "onPointerEvent-88W8MhQ$default", "(Landroidx/compose/ui/Modifier;ILandroidx/compose/ui/input/pointer/PointerEventPass;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerButton$Companion#getTertiary-UOkNmuc()I}. */
   public static int PointerButton$Companion_getTertiary_UOkNmuc(androidx.compose.ui.input.pointer.PointerButton.Companion p0) {
      try {
         return (int) mh(40, false, "androidx.compose.ui.input.pointer.PointerButton$Companion", "getTertiary-UOkNmuc", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerButton$Companion#getBack-UOkNmuc()I}. */
   public static int PointerButton$Companion_getBack_UOkNmuc(androidx.compose.ui.input.pointer.PointerButton.Companion p0) {
      try {
         return (int) mh(41, false, "androidx.compose.ui.input.pointer.PointerButton$Companion", "getBack-UOkNmuc", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerButton$Companion#getForward-UOkNmuc()I}. */
   public static int PointerButton$Companion_getForward_UOkNmuc(androidx.compose.ui.input.pointer.PointerButton.Companion p0) {
      try {
         return (int) mh(42, false, "androidx.compose.ui.input.pointer.PointerButton$Companion", "getForward-UOkNmuc", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.key.KeyEvent_desktopKt#KeyEvent-4Zc56iI$default(JIIZZZZLjava/lang/Object;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object KeyEvent_desktopKt_KeyEvent_4Zc56iI$default(long p0, int p1, int p2, boolean p3, boolean p4, boolean p5, boolean p6, java.lang.Object p7, int p8, java.lang.Object p9) {
      try {
         return (java.lang.Object) mh(43, true, "androidx.compose.ui.input.key.KeyEvent_desktopKt", "KeyEvent-4Zc56iI$default", "(JIIZZZZLjava/lang/Object;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.scene.ComposeScene#sendKeyEvent-ZmokQxo(Ljava/lang/Object;)Z}. */
   public static boolean ComposeScene_sendKeyEvent_ZmokQxo(androidx.compose.ui.scene.ComposeScene p0, java.lang.Object p1) {
      try {
         return (boolean) mh(44, false, "androidx.compose.ui.scene.ComposeScene", "sendKeyEvent-ZmokQxo", "(Ljava/lang/Object;)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.key.KeyEvent_desktopKt#KeyEvent-4Zc56iI(JIIZZZZLjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object KeyEvent_desktopKt_KeyEvent_4Zc56iI(long p0, int p1, int p2, boolean p3, boolean p4, boolean p5, boolean p6, java.lang.Object p7) {
      try {
         return (java.lang.Object) mh(45, true, "androidx.compose.ui.input.key.KeyEvent_desktopKt", "KeyEvent-4Zc56iI", "(JIIZZZZLjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4, p5, p6, p7);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.key.KeyEventType$Companion#getKeyUp-CS__XNY()I}. */
   public static int KeyEventType$Companion_getKeyUp_CS__XNY(androidx.compose.ui.input.key.KeyEventType.Companion p0) {
      try {
         return (int) mh(46, false, "androidx.compose.ui.input.key.KeyEventType$Companion", "getKeyUp-CS__XNY", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerEventType$Companion#getScroll-7fucELk()I}. */
   public static int PointerEventType$Companion_getScroll_7fucELk(androidx.compose.ui.input.pointer.PointerEventType.Companion p0) {
      try {
         return (int) mh(47, false, "androidx.compose.ui.input.pointer.PointerEventType$Companion", "getScroll-7fucELk", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.TextKt#Text-Z58ophY(Landroidx/compose/ui/text/AnnotatedString;Landroidx/compose/ui/Modifier;JLandroidx/compose/foundation/text/TextAutoSize;JLandroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontFamily;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/text/style/TextAlign;JIZIILjava/util/Map;Lkotlin/jvm/functions/Function1;Landroidx/compose/ui/text/TextStyle;Landroidx/compose/runtime/Composer;III)V}. */
   public static void TextKt_Text_Z58ophY(androidx.compose.ui.text.AnnotatedString p0, androidx.compose.ui.Modifier p1, long p2, androidx.compose.foundation.text.TextAutoSize p3, long p4, androidx.compose.ui.text.font.FontStyle p5, androidx.compose.ui.text.font.FontWeight p6, androidx.compose.ui.text.font.FontFamily p7, long p8, androidx.compose.ui.text.style.TextDecoration p9, androidx.compose.ui.text.style.TextAlign p10, long p11, int p12, boolean p13, int p14, int p15, java.util.Map p16, kotlin.jvm.functions.Function1 p17, androidx.compose.ui.text.TextStyle p18, androidx.compose.runtime.Composer p19, int p20, int p21, int p22) {
      try {
         mh(48, true, "androidx.compose.material3.TextKt", "Text-Z58ophY", "(Landroidx/compose/ui/text/AnnotatedString;Landroidx/compose/ui/Modifier;JLandroidx/compose/foundation/text/TextAutoSize;JLandroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontFamily;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/text/style/TextAlign;JIZIILjava/util/Map;Lkotlin/jvm/functions/Function1;Landroidx/compose/ui/text/TextStyle;Landroidx/compose/runtime/Composer;III)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13, p14, p15, p16, p17, p18, p19, p20, p21, p22);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.focus.FocusRequester#requestFocus-3ESFkO8$default(Landroidx/compose/ui/focus/FocusRequester;IILjava/lang/Object;)Z}. */
   public static boolean FocusRequester_requestFocus_3ESFkO8$default(androidx.compose.ui.focus.FocusRequester p0, int p1, int p2, java.lang.Object p3) {
      try {
         return (boolean) mh(49, true, "androidx.compose.ui.focus.FocusRequester", "requestFocus-3ESFkO8$default", "(Landroidx/compose/ui/focus/FocusRequester;IILjava/lang/Object;)Z").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.scene.ComposeScene#setSize-fhxjrPA(Landroidx/compose/ui/unit/IntSize;)V}. */
   public static void ComposeScene_setSize_fhxjrPA(androidx.compose.ui.scene.ComposeScene p0, androidx.compose.ui.unit.IntSize p1) {
      try {
         mh(50, false, "androidx.compose.ui.scene.ComposeScene", "setSize-fhxjrPA", "(Landroidx/compose/ui/unit/IntSize;)V").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.EnterExitTransitionKt#slideInVertically$default(Landroidx/compose/animation/core/FiniteAnimationSpec;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/EnterTransition;}. */
   public static androidx.compose.animation.EnterTransition EnterExitTransitionKt_slideInVertically$default(androidx.compose.animation.core.FiniteAnimationSpec p0, kotlin.jvm.functions.Function1 p1, int p2, java.lang.Object p3) {
      try {
         return (androidx.compose.animation.EnterTransition) mh(51, true, "androidx.compose.animation.EnterExitTransitionKt", "slideInVertically$default", "(Landroidx/compose/animation/core/FiniteAnimationSpec;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/EnterTransition;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.EnterExitTransitionKt#slideOutVertically$default(Landroidx/compose/animation/core/FiniteAnimationSpec;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/ExitTransition;}. */
   public static androidx.compose.animation.ExitTransition EnterExitTransitionKt_slideOutVertically$default(androidx.compose.animation.core.FiniteAnimationSpec p0, kotlin.jvm.functions.Function1 p1, int p2, java.lang.Object p3) {
      try {
         return (androidx.compose.animation.ExitTransition) mh(52, true, "androidx.compose.animation.EnterExitTransitionKt", "slideOutVertically$default", "(Landroidx/compose/animation/core/FiniteAnimationSpec;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/ExitTransition;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.PaddingKt#PaddingValues-a9UjIt4(FFFF)Landroidx/compose/foundation/layout/PaddingValues;}. */
   public static androidx.compose.foundation.layout.PaddingValues PaddingKt_PaddingValues_a9UjIt4(float p0, float p1, float p2, float p3) {
      try {
         return (androidx.compose.foundation.layout.PaddingValues) mh(53, true, "androidx.compose.foundation.layout.PaddingKt", "PaddingValues-a9UjIt4", "(FFFF)Landroidx/compose/foundation/layout/PaddingValues;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.PaddingKt#padding-qDBjuR0(Landroidx/compose/ui/Modifier;FFFF)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier PaddingKt_padding_qDBjuR0(androidx.compose.ui.Modifier p0, float p1, float p2, float p3, float p4) {
      try {
         return (androidx.compose.ui.Modifier) mh(54, true, "androidx.compose.foundation.layout.PaddingKt", "padding-qDBjuR0", "(Landroidx/compose/ui/Modifier;FFFF)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.SizeKt#requiredHeight-3ABfNKs(Landroidx/compose/ui/Modifier;F)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier SizeKt_requiredHeight_3ABfNKs(androidx.compose.ui.Modifier p0, float p1) {
      try {
         return (androidx.compose.ui.Modifier) mh(55, true, "androidx.compose.foundation.layout.SizeKt", "requiredHeight-3ABfNKs", "(Landroidx/compose/ui/Modifier;F)Landroidx/compose/ui/Modifier;").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.AnimationModifierKt#animateContentSize$default(Landroidx/compose/ui/Modifier;Landroidx/compose/animation/core/FiniteAnimationSpec;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier AnimationModifierKt_animateContentSize$default(androidx.compose.ui.Modifier p0, androidx.compose.animation.core.FiniteAnimationSpec p1, kotlin.jvm.functions.Function2 p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.ui.Modifier) mh(56, true, "androidx.compose.animation.AnimationModifierKt", "animateContentSize$default", "(Landroidx/compose/ui/Modifier;Landroidx/compose/animation/core/FiniteAnimationSpec;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.layout.MeasureScope#toPx--R2X_6o(J)F}. */
   public static float MeasureScope_toPx__R2X_6o(androidx.compose.ui.layout.MeasureScope p0, long p1) {
      try {
         return (float) mh(57, false, "androidx.compose.ui.layout.MeasureScope", "toPx--R2X_6o", "(J)F").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorScheme#getSurface-0d7_KjU()J}. */
   public static long ColorScheme_getSurface_0d7_KjU(androidx.compose.material3.ColorScheme p0) {
      try {
         return (long) mh(58, false, "androidx.compose.material3.ColorScheme", "getSurface-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.core.AnimationSpecKt#spring$default(FFLjava/lang/Object;ILjava/lang/Object;)Landroidx/compose/animation/core/SpringSpec;}. */
   public static androidx.compose.animation.core.SpringSpec AnimationSpecKt_spring$default(float p0, float p1, java.lang.Object p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.animation.core.SpringSpec) mh(59, true, "androidx.compose.animation.core.AnimationSpecKt", "spring$default", "(FFLjava/lang/Object;ILjava/lang/Object;)Landroidx/compose/animation/core/SpringSpec;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.draw.ShadowKt#shadow-s4CzXII$default(Landroidx/compose/ui/Modifier;FLandroidx/compose/ui/graphics/Shape;ZJJILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier ShadowKt_shadow_s4CzXII$default(androidx.compose.ui.Modifier p0, float p1, androidx.compose.ui.graphics.Shape p2, boolean p3, long p4, long p5, int p6, java.lang.Object p7) {
      try {
         return (androidx.compose.ui.Modifier) mh(60, true, "androidx.compose.ui.draw.ShadowKt", "shadow-s4CzXII$default", "(Landroidx/compose/ui/Modifier;FLandroidx/compose/ui/graphics/Shape;ZJJILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4, p5, p6, p7);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.lazy.LazyListState#animateScrollToItem$default(Landroidx/compose/foundation/lazy/LazyListState;IILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object LazyListState_animateScrollToItem$default(androidx.compose.foundation.lazy.LazyListState p0, int p1, int p2, kotlin.coroutines.Continuation p3, int p4, java.lang.Object p5) {
      try {
         return (java.lang.Object) mh(61, true, "androidx.compose.foundation.lazy.LazyListState", "animateScrollToItem$default", "(Landroidx/compose/foundation/lazy/LazyListState;IILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.lazy.LazyListState#requestScrollToItem$default(Landroidx/compose/foundation/lazy/LazyListState;IIILjava/lang/Object;)V}. */
   public static void LazyListState_requestScrollToItem$default(androidx.compose.foundation.lazy.LazyListState p0, int p1, int p2, int p3, java.lang.Object p4) {
      try {
         mh(62, true, "androidx.compose.foundation.lazy.LazyListState", "requestScrollToItem$default", "(Landroidx/compose/foundation/lazy/LazyListState;IIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.ScrollState#animateScrollTo$default(Landroidx/compose/foundation/ScrollState;ILandroidx/compose/animation/core/AnimationSpec;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object ScrollState_animateScrollTo$default(androidx.compose.foundation.ScrollState p0, int p1, androidx.compose.animation.core.AnimationSpec p2, kotlin.coroutines.Continuation p3, int p4, java.lang.Object p5) {
      try {
         return (java.lang.Object) mh(63, true, "androidx.compose.foundation.ScrollState", "animateScrollTo$default", "(Landroidx/compose/foundation/ScrollState;ILandroidx/compose/animation/core/AnimationSpec;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.BackgroundKt#background$default(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/graphics/Brush;Landroidx/compose/ui/graphics/Shape;FILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier BackgroundKt_background$default(androidx.compose.ui.Modifier p0, androidx.compose.ui.graphics.Brush p1, androidx.compose.ui.graphics.Shape p2, float p3, int p4, java.lang.Object p5) {
      try {
         return (androidx.compose.ui.Modifier) mh(64, true, "androidx.compose.foundation.BackgroundKt", "background$default", "(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/graphics/Brush;Landroidx/compose/ui/graphics/Shape;FILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.lazy.LazyItemScope#animateItem$default(Landroidx/compose/foundation/lazy/LazyItemScope;Landroidx/compose/ui/Modifier;Landroidx/compose/animation/core/FiniteAnimationSpec;Landroidx/compose/animation/core/FiniteAnimationSpec;Landroidx/compose/animation/core/FiniteAnimationSpec;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier LazyItemScope_animateItem$default(androidx.compose.foundation.lazy.LazyItemScope p0, androidx.compose.ui.Modifier p1, androidx.compose.animation.core.FiniteAnimationSpec p2, androidx.compose.animation.core.FiniteAnimationSpec p3, androidx.compose.animation.core.FiniteAnimationSpec p4, int p5, java.lang.Object p6) {
      try {
         return (androidx.compose.ui.Modifier) mh(65, true, "androidx.compose.foundation.lazy.LazyItemScope", "animateItem$default", "(Landroidx/compose/foundation/lazy/LazyItemScope;Landroidx/compose/ui/Modifier;Landroidx/compose/animation/core/FiniteAnimationSpec;Landroidx/compose/animation/core/FiniteAnimationSpec;Landroidx/compose/animation/core/FiniteAnimationSpec;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ProgressIndicatorKt#LinearProgressIndicator-GJbTh5U(Lkotlin/jvm/functions/Function0;Landroidx/compose/ui/Modifier;JJIFLkotlin/jvm/functions/Function1;Landroidx/compose/runtime/Composer;II)V}. */
   public static void ProgressIndicatorKt_LinearProgressIndicator_GJbTh5U(kotlin.jvm.functions.Function0 p0, androidx.compose.ui.Modifier p1, long p2, long p3, int p4, float p5, kotlin.jvm.functions.Function1 p6, androidx.compose.runtime.Composer p7, int p8, int p9) {
      try {
         mh(66, true, "androidx.compose.material3.ProgressIndicatorKt", "LinearProgressIndicator-GJbTh5U", "(Lkotlin/jvm/functions/Function0;Landroidx/compose/ui/Modifier;JJIFLkotlin/jvm/functions/Function1;Landroidx/compose/runtime/Composer;II)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.layout.Placeable$PlacementScope#placeRelative$default(Landroidx/compose/ui/layout/Placeable$PlacementScope;Landroidx/compose/ui/layout/Placeable;IIFILjava/lang/Object;)V}. */
   public static void Placeable$PlacementScope_placeRelative$default(androidx.compose.ui.layout.Placeable.PlacementScope p0, androidx.compose.ui.layout.Placeable p1, int p2, int p3, float p4, int p5, java.lang.Object p6) {
      try {
         mh(67, true, "androidx.compose.ui.layout.Placeable$PlacementScope", "placeRelative$default", "(Landroidx/compose/ui/layout/Placeable$PlacementScope;Landroidx/compose/ui/layout/Placeable;IIFILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.lazy.LazyListScope#item$default(Landroidx/compose/foundation/lazy/LazyListScope;Ljava/lang/Object;Ljava/lang/Object;Lkotlin/jvm/functions/Function3;ILjava/lang/Object;)V}. */
   public static void LazyListScope_item$default(androidx.compose.foundation.lazy.LazyListScope p0, java.lang.Object p1, java.lang.Object p2, kotlin.jvm.functions.Function3 p3, int p4, java.lang.Object p5) {
      try {
         mh(68, true, "androidx.compose.foundation.lazy.LazyListScope", "item$default", "(Landroidx/compose/foundation/lazy/LazyListScope;Ljava/lang/Object;Ljava/lang/Object;Lkotlin/jvm/functions/Function3;ILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerEvent_skikoKt#PointerKeyboardModifiers$default(ZZZZZZZZZZILjava/lang/Object;)I}. */
   public static int PointerEvent_skikoKt_PointerKeyboardModifiers$default(boolean p0, boolean p1, boolean p2, boolean p3, boolean p4, boolean p5, boolean p6, boolean p7, boolean p8, boolean p9, int p10, java.lang.Object p11) {
      try {
         return (int) mh(69, true, "androidx.compose.ui.input.pointer.PointerEvent_skikoKt", "PointerKeyboardModifiers$default", "(ZZZZZZZZZZILjava/lang/Object;)I").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.Arrangement#spacedBy-D5KLDUw(FLandroidx/compose/ui/Alignment$Vertical;)Landroidx/compose/foundation/layout/Arrangement$Vertical;}. */
   public static androidx.compose.foundation.layout.Arrangement.Vertical Arrangement_spacedBy_D5KLDUw(androidx.compose.foundation.layout.Arrangement p0, float p1, androidx.compose.ui.Alignment.Vertical p2) {
      try {
         return (androidx.compose.foundation.layout.Arrangement.Vertical) mh(70, false, "androidx.compose.foundation.layout.Arrangement", "spacedBy-D5KLDUw", "(FLandroidx/compose/ui/Alignment$Vertical;)Landroidx/compose/foundation/layout/Arrangement$Vertical;").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorScheme#getOnBackground-0d7_KjU()J}. */
   public static long ColorScheme_getOnBackground_0d7_KjU(androidx.compose.material3.ColorScheme p0) {
      try {
         return (long) mh(71, false, "androidx.compose.material3.ColorScheme", "getOnBackground-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material.TextKt#Text--4IGK_g(Ljava/lang/String;Landroidx/compose/ui/Modifier;JJLandroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontFamily;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/text/style/TextAlign;JIZIILkotlin/jvm/functions/Function1;Landroidx/compose/ui/text/TextStyle;Landroidx/compose/runtime/Composer;III)V}. */
   public static void TextKt_Text__4IGK_g(java.lang.String p0, androidx.compose.ui.Modifier p1, long p2, long p3, androidx.compose.ui.text.font.FontStyle p4, androidx.compose.ui.text.font.FontWeight p5, androidx.compose.ui.text.font.FontFamily p6, long p7, androidx.compose.ui.text.style.TextDecoration p8, androidx.compose.ui.text.style.TextAlign p9, long p10, int p11, boolean p12, int p13, int p14, kotlin.jvm.functions.Function1 p15, androidx.compose.ui.text.TextStyle p16, androidx.compose.runtime.Composer p17, int p18, int p19, int p20) {
      try {
         mh(72, true, "androidx.compose.material.TextKt", "Text--4IGK_g", "(Ljava/lang/String;Landroidx/compose/ui/Modifier;JJLandroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontFamily;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/text/style/TextAlign;JIZIILkotlin/jvm/functions/Function1;Landroidx/compose/ui/text/TextStyle;Landroidx/compose/runtime/Composer;III)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13, p14, p15, p16, p17, p18, p19, p20);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorScheme#getOnSurface-0d7_KjU()J}. */
   public static long ColorScheme_getOnSurface_0d7_KjU(androidx.compose.material3.ColorScheme p0) {
      try {
         return (long) mh(73, false, "androidx.compose.material3.ColorScheme", "getOnSurface-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.SizeKt#widthIn-VpY3zN4(Landroidx/compose/ui/Modifier;FF)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier SizeKt_widthIn_VpY3zN4(androidx.compose.ui.Modifier p0, float p1, float p2) {
      try {
         return (androidx.compose.ui.Modifier) mh(74, true, "androidx.compose.foundation.layout.SizeKt", "widthIn-VpY3zN4", "(Landroidx/compose/ui/Modifier;FF)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.PaddingKt#PaddingValues-a9UjIt4$default(FFFFILjava/lang/Object;)Landroidx/compose/foundation/layout/PaddingValues;}. */
   public static androidx.compose.foundation.layout.PaddingValues PaddingKt_PaddingValues_a9UjIt4$default(float p0, float p1, float p2, float p3, int p4, java.lang.Object p5) {
      try {
         return (androidx.compose.foundation.layout.PaddingValues) mh(75, true, "androidx.compose.foundation.layout.PaddingKt", "PaddingValues-a9UjIt4$default", "(FFFFILjava/lang/Object;)Landroidx/compose/foundation/layout/PaddingValues;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ProgressIndicatorKt#CircularProgressIndicator-4lLiAd8(Landroidx/compose/ui/Modifier;JFJIFLandroidx/compose/runtime/Composer;II)V}. */
   public static void ProgressIndicatorKt_CircularProgressIndicator_4lLiAd8(androidx.compose.ui.Modifier p0, long p1, float p2, long p3, int p4, float p5, androidx.compose.runtime.Composer p6, int p7, int p8) {
      try {
         mh(76, true, "androidx.compose.material3.ProgressIndicatorKt", "CircularProgressIndicator-4lLiAd8", "(Landroidx/compose/ui/Modifier;JFJIFLandroidx/compose/runtime/Composer;II)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.layout.LayoutCoordinates#localToWindow-MK-Hz9U(J)J}. */
   public static long LayoutCoordinates_localToWindow_MK_Hz9U(androidx.compose.ui.layout.LayoutCoordinates p0, long p1) {
      try {
         return (long) mh(77, false, "androidx.compose.ui.layout.LayoutCoordinates", "localToWindow-MK-Hz9U", "(J)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.layout.LayoutCoordinates#windowToLocal-MK-Hz9U(J)J}. */
   public static long LayoutCoordinates_windowToLocal_MK_Hz9U(androidx.compose.ui.layout.LayoutCoordinates p0, long p1) {
      try {
         return (long) mh(78, false, "androidx.compose.ui.layout.LayoutCoordinates", "windowToLocal-MK-Hz9U", "(J)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.BorderStrokeKt#BorderStroke-cXLIe8U(FJ)Landroidx/compose/foundation/BorderStroke;}. */
   public static androidx.compose.foundation.BorderStroke BorderStrokeKt_BorderStroke_cXLIe8U(float p0, long p1) {
      try {
         return (androidx.compose.foundation.BorderStroke) mh(79, true, "androidx.compose.foundation.BorderStrokeKt", "BorderStroke-cXLIe8U", "(FJ)Landroidx/compose/foundation/BorderStroke;").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.SurfaceKt#Surface-T9BRK9s(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/graphics/Shape;JJFFLandroidx/compose/foundation/BorderStroke;Lkotlin/jvm/functions/Function2;Landroidx/compose/runtime/Composer;II)V}. */
   public static void SurfaceKt_Surface_T9BRK9s(androidx.compose.ui.Modifier p0, androidx.compose.ui.graphics.Shape p1, long p2, long p3, float p4, float p5, androidx.compose.foundation.BorderStroke p6, kotlin.jvm.functions.Function2 p7, androidx.compose.runtime.Composer p8, int p9, int p10) {
      try {
         mh(80, true, "androidx.compose.material3.SurfaceKt", "Surface-T9BRK9s", "(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/graphics/Shape;JJFFLandroidx/compose/foundation/BorderStroke;Lkotlin/jvm/functions/Function2;Landroidx/compose/runtime/Composer;II)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.AwaitPointerEventScope#awaitPointerEvent$default(Landroidx/compose/ui/input/pointer/AwaitPointerEventScope;Landroidx/compose/ui/input/pointer/PointerEventPass;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object AwaitPointerEventScope_awaitPointerEvent$default(androidx.compose.ui.input.pointer.AwaitPointerEventScope p0, androidx.compose.ui.input.pointer.PointerEventPass p1, kotlin.coroutines.Continuation p2, int p3, java.lang.Object p4) {
      try {
         return (java.lang.Object) mh(81, true, "androidx.compose.ui.input.pointer.AwaitPointerEventScope", "awaitPointerEvent$default", "(Landroidx/compose/ui/input/pointer/AwaitPointerEventScope;Landroidx/compose/ui/input/pointer/PointerEventPass;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.PointerInputChange#getScrollDelta-F1C5BW0()J}. */
   public static long PointerInputChange_getScrollDelta_F1C5BW0(androidx.compose.ui.input.pointer.PointerInputChange p0) {
      try {
         return (long) mh(82, false, "androidx.compose.ui.input.pointer.PointerInputChange", "getScrollDelta-F1C5BW0", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.runtime.snapshots.Snapshot$Companion#takeMutableSnapshot$default(Landroidx/compose/runtime/snapshots/Snapshot$Companion;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/runtime/snapshots/MutableSnapshot;}. */
   public static androidx.compose.runtime.snapshots.MutableSnapshot Snapshot$Companion_takeMutableSnapshot$default(androidx.compose.runtime.snapshots.Snapshot.Companion p0, kotlin.jvm.functions.Function1 p1, kotlin.jvm.functions.Function1 p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.runtime.snapshots.MutableSnapshot) mh(83, true, "androidx.compose.runtime.snapshots.Snapshot$Companion", "takeMutableSnapshot$default", "(Landroidx/compose/runtime/snapshots/Snapshot$Companion;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/runtime/snapshots/MutableSnapshot;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.EnterExitTransitionKt#scaleIn-L8ZKh-E$default(Landroidx/compose/animation/core/FiniteAnimationSpec;FJILjava/lang/Object;)Landroidx/compose/animation/EnterTransition;}. */
   public static androidx.compose.animation.EnterTransition EnterExitTransitionKt_scaleIn_L8ZKh_E$default(androidx.compose.animation.core.FiniteAnimationSpec p0, float p1, long p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.animation.EnterTransition) mh(84, true, "androidx.compose.animation.EnterExitTransitionKt", "scaleIn-L8ZKh-E$default", "(Landroidx/compose/animation/core/FiniteAnimationSpec;FJILjava/lang/Object;)Landroidx/compose/animation/EnterTransition;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.EnterExitTransitionKt#scaleOut-L8ZKh-E$default(Landroidx/compose/animation/core/FiniteAnimationSpec;FJILjava/lang/Object;)Landroidx/compose/animation/ExitTransition;}. */
   public static androidx.compose.animation.ExitTransition EnterExitTransitionKt_scaleOut_L8ZKh_E$default(androidx.compose.animation.core.FiniteAnimationSpec p0, float p1, long p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.animation.ExitTransition) mh(85, true, "androidx.compose.animation.EnterExitTransitionKt", "scaleOut-L8ZKh-E$default", "(Landroidx/compose/animation/core/FiniteAnimationSpec;FJILjava/lang/Object;)Landroidx/compose/animation/ExitTransition;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.ScrollbarStyle#copy-XnHIR_E$default(Landroidx/compose/foundation/ScrollbarStyle;FFLandroidx/compose/ui/graphics/Shape;IJJILjava/lang/Object;)Landroidx/compose/foundation/ScrollbarStyle;}. */
   public static androidx.compose.foundation.ScrollbarStyle ScrollbarStyle_copy_XnHIR_E$default(androidx.compose.foundation.ScrollbarStyle p0, float p1, float p2, androidx.compose.ui.graphics.Shape p3, int p4, long p5, long p6, int p7, java.lang.Object p8) {
      try {
         return (androidx.compose.foundation.ScrollbarStyle) mh(86, true, "androidx.compose.foundation.ScrollbarStyle", "copy-XnHIR_E$default", "(Landroidx/compose/foundation/ScrollbarStyle;FFLandroidx/compose/ui/graphics/Shape;IJJILjava/lang/Object;)Landroidx/compose/foundation/ScrollbarStyle;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.scene.ComposeScene#setContent$default(Landroidx/compose/ui/scene/ComposeScene;Landroidx/compose/runtime/CompositionContext;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)V}. */
   public static void ComposeScene_setContent$default(androidx.compose.ui.scene.ComposeScene p0, androidx.compose.runtime.CompositionContext p1, kotlin.jvm.functions.Function2 p2, int p3, java.lang.Object p4) {
      try {
         mh(87, true, "androidx.compose.ui.scene.ComposeScene", "setContent$default", "(Landroidx/compose/ui/scene/ComposeScene;Landroidx/compose/runtime/CompositionContext;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.scene.CanvasLayersComposeScene_skikoKt#CanvasLayersComposeScene-QZifGB8$default(Landroidx/compose/ui/platform/FrameRecomposer;Landroidx/compose/ui/unit/Density;Landroidx/compose/ui/unit/LayoutDirection;Landroidx/compose/ui/unit/IntSize;Landroidx/compose/ui/platform/PlatformContext;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;ILjava/lang/Object;)Landroidx/compose/ui/scene/ComposeScene;}. */
   public static androidx.compose.ui.scene.ComposeScene CanvasLayersComposeScene_skikoKt_CanvasLayersComposeScene_QZifGB8$default(androidx.compose.ui.platform.FrameRecomposer p0, androidx.compose.ui.unit.Density p1, androidx.compose.ui.unit.LayoutDirection p2, androidx.compose.ui.unit.IntSize p3, androidx.compose.ui.platform.PlatformContext p4, kotlin.jvm.functions.Function0 p5, kotlin.jvm.functions.Function0 p6, int p7, java.lang.Object p8) {
      try {
         return (androidx.compose.ui.scene.ComposeScene) mh(88, true, "androidx.compose.ui.scene.CanvasLayersComposeScene_skikoKt", "CanvasLayersComposeScene-QZifGB8$default", "(Landroidx/compose/ui/platform/FrameRecomposer;Landroidx/compose/ui/unit/Density;Landroidx/compose/ui/unit/LayoutDirection;Landroidx/compose/ui/unit/IntSize;Landroidx/compose/ui/platform/PlatformContext;Lkotlin/jvm/functions/Function0;Lkotlin/jvm/functions/Function0;ILjava/lang/Object;)Landroidx/compose/ui/scene/ComposeScene;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.BoxWithConstraintsScope#getMaxWidth-D9Ej5fM()F}. */
   public static float BoxWithConstraintsScope_getMaxWidth_D9Ej5fM(androidx.compose.foundation.layout.BoxWithConstraintsScope p0) {
      try {
         return (float) mh(89, false, "androidx.compose.foundation.layout.BoxWithConstraintsScope", "getMaxWidth-D9Ej5fM", "()F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.layout.LayoutCoordinatesKt#boundsInWindow$default(Landroidx/compose/ui/layout/LayoutCoordinates;ZILjava/lang/Object;)Landroidx/compose/ui/geometry/Rect;}. */
   public static androidx.compose.ui.geometry.Rect LayoutCoordinatesKt_boundsInWindow$default(androidx.compose.ui.layout.LayoutCoordinates p0, boolean p1, int p2, java.lang.Object p3) {
      try {
         return (androidx.compose.ui.geometry.Rect) mh(90, true, "androidx.compose.ui.layout.LayoutCoordinatesKt", "boundsInWindow$default", "(Landroidx/compose/ui/layout/LayoutCoordinates;ZILjava/lang/Object;)Landroidx/compose/ui/geometry/Rect;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.PaddingKt#PaddingValues-YgX7TsA$default(FFILjava/lang/Object;)Landroidx/compose/foundation/layout/PaddingValues;}. */
   public static androidx.compose.foundation.layout.PaddingValues PaddingKt_PaddingValues_YgX7TsA$default(float p0, float p1, int p2, java.lang.Object p3) {
      try {
         return (androidx.compose.foundation.layout.PaddingValues) mh(91, true, "androidx.compose.foundation.layout.PaddingKt", "PaddingValues-YgX7TsA$default", "(FFILjava/lang/Object;)Landroidx/compose/foundation/layout/PaddingValues;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.lazy.LazyListLayoutInfo#getViewportSize-YbymL2g()J}. */
   public static long LazyListLayoutInfo_getViewportSize_YbymL2g(androidx.compose.foundation.lazy.LazyListLayoutInfo p0) {
      try {
         return (long) mh(92, false, "androidx.compose.foundation.lazy.LazyListLayoutInfo", "getViewportSize-YbymL2g", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.core.AnimateAsStateKt#animateDpAsState-AjpBEmI(FLandroidx/compose/animation/core/AnimationSpec;Ljava/lang/String;Lkotlin/jvm/functions/Function1;Landroidx/compose/runtime/Composer;II)Landroidx/compose/runtime/State;}. */
   public static androidx.compose.runtime.State AnimateAsStateKt_animateDpAsState_AjpBEmI(float p0, androidx.compose.animation.core.AnimationSpec p1, java.lang.String p2, kotlin.jvm.functions.Function1 p3, androidx.compose.runtime.Composer p4, int p5, int p6) {
      try {
         return (androidx.compose.runtime.State) mh(93, true, "androidx.compose.animation.core.AnimateAsStateKt", "animateDpAsState-AjpBEmI", "(FLandroidx/compose/animation/core/AnimationSpec;Ljava/lang/String;Lkotlin/jvm/functions/Function1;Landroidx/compose/runtime/Composer;II)Landroidx/compose/runtime/State;").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.OffsetKt#offset-VpY3zN4$default(Landroidx/compose/ui/Modifier;FFILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier OffsetKt_offset_VpY3zN4$default(androidx.compose.ui.Modifier p0, float p1, float p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.ui.Modifier) mh(94, true, "androidx.compose.foundation.layout.OffsetKt", "offset-VpY3zN4$default", "(Landroidx/compose/ui/Modifier;FFILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.Arrangement#spacedBy-D5KLDUw(FLandroidx/compose/ui/Alignment$Horizontal;)Landroidx/compose/foundation/layout/Arrangement$Horizontal;}. */
   public static androidx.compose.foundation.layout.Arrangement.Horizontal Arrangement_spacedBy_D5KLDUw_2(androidx.compose.foundation.layout.Arrangement p0, float p1, androidx.compose.ui.Alignment.Horizontal p2) {
      try {
         return (androidx.compose.foundation.layout.Arrangement.Horizontal) mh(95, false, "androidx.compose.foundation.layout.Arrangement", "spacedBy-D5KLDUw", "(FLandroidx/compose/ui/Alignment$Horizontal;)Landroidx/compose/foundation/layout/Arrangement$Horizontal;").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.SizeKt#wrapContentWidth$default(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/Alignment$Horizontal;ZILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier SizeKt_wrapContentWidth$default(androidx.compose.ui.Modifier p0, androidx.compose.ui.Alignment.Horizontal p1, boolean p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.ui.Modifier) mh(96, true, "androidx.compose.foundation.layout.SizeKt", "wrapContentWidth$default", "(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/Alignment$Horizontal;ZILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.SizeKt#requiredSize-VpY3zN4(Landroidx/compose/ui/Modifier;FF)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier SizeKt_requiredSize_VpY3zN4(androidx.compose.ui.Modifier p0, float p1, float p2) {
      try {
         return (androidx.compose.ui.Modifier) mh(97, true, "androidx.compose.foundation.layout.SizeKt", "requiredSize-VpY3zN4", "(Landroidx/compose/ui/Modifier;FF)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.ClickableKt#clickable-oSLSa3U$default(Landroidx/compose/ui/Modifier;ZLjava/lang/String;Landroidx/compose/ui/semantics/Role;Landroidx/compose/foundation/interaction/MutableInteractionSource;Lkotlin/jvm/functions/Function0;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier ClickableKt_clickable_oSLSa3U$default(androidx.compose.ui.Modifier p0, boolean p1, java.lang.String p2, androidx.compose.ui.semantics.Role p3, androidx.compose.foundation.interaction.MutableInteractionSource p4, kotlin.jvm.functions.Function0 p5, int p6, java.lang.Object p7) {
      try {
         return (androidx.compose.ui.Modifier) mh(98, true, "androidx.compose.foundation.ClickableKt", "clickable-oSLSa3U$default", "(Landroidx/compose/ui/Modifier;ZLjava/lang/String;Landroidx/compose/ui/semantics/Role;Landroidx/compose/foundation/interaction/MutableInteractionSource;Lkotlin/jvm/functions/Function0;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4, p5, p6, p7);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.core.SuspendAnimationKt#animate$default(FFFLandroidx/compose/animation/core/AnimationSpec;Lkotlin/jvm/functions/Function2;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object SuspendAnimationKt_animate$default(float p0, float p1, float p2, androidx.compose.animation.core.AnimationSpec p3, kotlin.jvm.functions.Function2 p4, kotlin.coroutines.Continuation p5, int p6, java.lang.Object p7) {
      try {
         return (java.lang.Object) mh(99, true, "androidx.compose.animation.core.SuspendAnimationKt", "animate$default", "(FFFLandroidx/compose/animation/core/AnimationSpec;Lkotlin/jvm/functions/Function2;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4, p5, p6, p7);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.shape.CornerSize#toPx-TmRCtEA(JLandroidx/compose/ui/unit/Density;)F}. */
   public static float CornerSize_toPx_TmRCtEA(androidx.compose.foundation.shape.CornerSize p0, long p1, androidx.compose.ui.unit.Density p2) {
      try {
         return (float) mh(100, false, "androidx.compose.foundation.shape.CornerSize", "toPx-TmRCtEA", "(JLandroidx/compose/ui/unit/Density;)F").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorScheme#getOutline-0d7_KjU()J}. */
   public static long ColorScheme_getOutline_0d7_KjU(androidx.compose.material3.ColorScheme p0) {
      try {
         return (long) mh(101, false, "androidx.compose.material3.ColorScheme", "getOutline-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorScheme#getPrimary-0d7_KjU()J}. */
   public static long ColorScheme_getPrimary_0d7_KjU(androidx.compose.material3.ColorScheme p0) {
      try {
         return (long) mh(102, false, "androidx.compose.material3.ColorScheme", "getPrimary-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorScheme#getOnPrimary-0d7_KjU()J}. */
   public static long ColorScheme_getOnPrimary_0d7_KjU(androidx.compose.material3.ColorScheme p0) {
      try {
         return (long) mh(103, false, "androidx.compose.material3.ColorScheme", "getOnPrimary-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorScheme#getSurfaceVariant-0d7_KjU()J}. */
   public static long ColorScheme_getSurfaceVariant_0d7_KjU(androidx.compose.material3.ColorScheme p0) {
      try {
         return (long) mh(104, false, "androidx.compose.material3.ColorScheme", "getSurfaceVariant-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorScheme#getError-0d7_KjU()J}. */
   public static long ColorScheme_getError_0d7_KjU(androidx.compose.material3.ColorScheme p0) {
      try {
         return (long) mh(105, false, "androidx.compose.material3.ColorScheme", "getError-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorScheme#getBackground-0d7_KjU()J}. */
   public static long ColorScheme_getBackground_0d7_KjU(androidx.compose.material3.ColorScheme p0) {
      try {
         return (long) mh(106, false, "androidx.compose.material3.ColorScheme", "getBackground-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorScheme#getSecondary-0d7_KjU()J}. */
   public static long ColorScheme_getSecondary_0d7_KjU(androidx.compose.material3.ColorScheme p0) {
      try {
         return (long) mh(107, false, "androidx.compose.material3.ColorScheme", "getSecondary-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorScheme#getScrim-0d7_KjU()J}. */
   public static long ColorScheme_getScrim_0d7_KjU(androidx.compose.material3.ColorScheme p0) {
      try {
         return (long) mh(108, false, "androidx.compose.material3.ColorScheme", "getScrim-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ColorScheme#getOnError-0d7_KjU()J}. */
   public static long ColorScheme_getOnError_0d7_KjU(androidx.compose.material3.ColorScheme p0) {
      try {
         return (long) mh(109, false, "androidx.compose.material3.ColorScheme", "getOnError-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.runtime.CompositionLocalKt#compositionLocalOf$default(Landroidx/compose/runtime/SnapshotMutationPolicy;Lkotlin/jvm/functions/Function0;ILjava/lang/Object;)Landroidx/compose/runtime/ProvidableCompositionLocal;}. */
   public static androidx.compose.runtime.ProvidableCompositionLocal CompositionLocalKt_compositionLocalOf$default(androidx.compose.runtime.SnapshotMutationPolicy p0, kotlin.jvm.functions.Function0 p1, int p2, java.lang.Object p3) {
      try {
         return (androidx.compose.runtime.ProvidableCompositionLocal) mh(110, true, "androidx.compose.runtime.CompositionLocalKt", "compositionLocalOf$default", "(Landroidx/compose/runtime/SnapshotMutationPolicy;Lkotlin/jvm/functions/Function0;ILjava/lang/Object;)Landroidx/compose/runtime/ProvidableCompositionLocal;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.SizeKt#sizeIn-qDBjuR0$default(Landroidx/compose/ui/Modifier;FFFFILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier SizeKt_sizeIn_qDBjuR0$default(androidx.compose.ui.Modifier p0, float p1, float p2, float p3, float p4, int p5, java.lang.Object p6) {
      try {
         return (androidx.compose.ui.Modifier) mh(111, true, "androidx.compose.foundation.layout.SizeKt", "sizeIn-qDBjuR0$default", "(Landroidx/compose/ui/Modifier;FFFFILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.layout.BoxWithConstraintsScope#getMaxHeight-D9Ej5fM()F}. */
   public static float BoxWithConstraintsScope_getMaxHeight_D9Ej5fM(androidx.compose.foundation.layout.BoxWithConstraintsScope p0) {
      try {
         return (float) mh(112, false, "androidx.compose.foundation.layout.BoxWithConstraintsScope", "getMaxHeight-D9Ej5fM", "()F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.semantics.SemanticsModifierKt#semantics$default(Landroidx/compose/ui/Modifier;ZLkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier SemanticsModifierKt_semantics$default(androidx.compose.ui.Modifier p0, boolean p1, kotlin.jvm.functions.Function1 p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.ui.Modifier) mh(113, true, "androidx.compose.ui.semantics.SemanticsModifierKt", "semantics$default", "(Landroidx/compose/ui/Modifier;ZLkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.layout.ContentScale#computeScaleFactor-H7hwNQA(JJ)J}. */
   public static long ContentScale_computeScaleFactor_H7hwNQA(androidx.compose.ui.layout.ContentScale p0, long p1, long p2) {
      try {
         return (long) mh(114, false, "androidx.compose.ui.layout.ContentScale", "computeScaleFactor-H7hwNQA", "(JJ)J").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.Alignment#align-KFBX0sM(JJLandroidx/compose/ui/unit/LayoutDirection;)J}. */
   public static long Alignment_align_KFBX0sM(androidx.compose.ui.Alignment p0, long p1, long p2, androidx.compose.ui.unit.LayoutDirection p3) {
      try {
         return (long) mh(115, false, "androidx.compose.ui.Alignment", "align-KFBX0sM", "(JJLandroidx/compose/ui/unit/LayoutDirection;)J").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.InputMode$Companion#getKeyboard-aOaMEAU()I}. */
   public static int InputMode$Companion_getKeyboard_aOaMEAU(androidx.compose.ui.input.InputMode.Companion p0) {
      try {
         return (int) mh(116, false, "androidx.compose.ui.input.InputMode$Companion", "getKeyboard-aOaMEAU", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.InputMode#equals-impl0(II)Z}. */
   public static boolean InputMode_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(117, true, "androidx.compose.ui.input.InputMode", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.EnterExitTransitionKt#expandHorizontally$default(Landroidx/compose/animation/core/FiniteAnimationSpec;Landroidx/compose/ui/Alignment$Horizontal;ZLkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/EnterTransition;}. */
   public static androidx.compose.animation.EnterTransition EnterExitTransitionKt_expandHorizontally$default(androidx.compose.animation.core.FiniteAnimationSpec p0, androidx.compose.ui.Alignment.Horizontal p1, boolean p2, kotlin.jvm.functions.Function1 p3, int p4, java.lang.Object p5) {
      try {
         return (androidx.compose.animation.EnterTransition) mh(118, true, "androidx.compose.animation.EnterExitTransitionKt", "expandHorizontally$default", "(Landroidx/compose/animation/core/FiniteAnimationSpec;Landroidx/compose/ui/Alignment$Horizontal;ZLkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/EnterTransition;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.EnterExitTransitionKt#shrinkHorizontally$default(Landroidx/compose/animation/core/FiniteAnimationSpec;Landroidx/compose/ui/Alignment$Horizontal;ZLkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/ExitTransition;}. */
   public static androidx.compose.animation.ExitTransition EnterExitTransitionKt_shrinkHorizontally$default(androidx.compose.animation.core.FiniteAnimationSpec p0, androidx.compose.ui.Alignment.Horizontal p1, boolean p2, kotlin.jvm.functions.Function1 p3, int p4, java.lang.Object p5) {
      try {
         return (androidx.compose.animation.ExitTransition) mh(119, true, "androidx.compose.animation.EnterExitTransitionKt", "shrinkHorizontally$default", "(Landroidx/compose/animation/core/FiniteAnimationSpec;Landroidx/compose/ui/Alignment$Horizontal;ZLkotlin/jvm/functions/Function1;ILjava/lang/Object;)Landroidx/compose/animation/ExitTransition;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.gestures.ScrollableState#scroll$default(Landroidx/compose/foundation/gestures/ScrollableState;Landroidx/compose/foundation/MutatePriority;Lkotlin/jvm/functions/Function2;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object ScrollableState_scroll$default(androidx.compose.foundation.gestures.ScrollableState p0, androidx.compose.foundation.MutatePriority p1, kotlin.jvm.functions.Function2 p2, kotlin.coroutines.Continuation p3, int p4, java.lang.Object p5) {
      try {
         return (java.lang.Object) mh(120, true, "androidx.compose.foundation.gestures.ScrollableState", "scroll$default", "(Landroidx/compose/foundation/gestures/ScrollableState;Landroidx/compose/foundation/MutatePriority;Lkotlin/jvm/functions/Function2;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.lazy.LazyListState#scrollToItem$default(Landroidx/compose/foundation/lazy/LazyListState;IILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object LazyListState_scrollToItem$default(androidx.compose.foundation.lazy.LazyListState p0, int p1, int p2, kotlin.coroutines.Continuation p3, int p4, java.lang.Object p5) {
      try {
         return (java.lang.Object) mh(121, true, "androidx.compose.foundation.lazy.LazyListState", "scrollToItem$default", "(Landroidx/compose/foundation/lazy/LazyListState;IILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.key.KeyEvent_desktopKt#getUtf16CodePoint-ZmokQxo(Ljava/lang/Object;)I}. */
   public static int KeyEvent_desktopKt_getUtf16CodePoint_ZmokQxo(java.lang.Object p0) {
      try {
         return (int) mh(122, true, "androidx.compose.ui.input.key.KeyEvent_desktopKt", "getUtf16CodePoint-ZmokQxo", "(Ljava/lang/Object;)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.gestures.ScrollExtensionsKt#animateScrollBy$default(Landroidx/compose/foundation/gestures/ScrollableState;FLandroidx/compose/animation/core/AnimationSpec;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object ScrollExtensionsKt_animateScrollBy$default(androidx.compose.foundation.gestures.ScrollableState p0, float p1, androidx.compose.animation.core.AnimationSpec p2, kotlin.coroutines.Continuation p3, int p4, java.lang.Object p5) {
      try {
         return (java.lang.Object) mh(123, true, "androidx.compose.foundation.gestures.ScrollExtensionsKt", "animateScrollBy$default", "(Landroidx/compose/foundation/gestures/ScrollableState;FLandroidx/compose/animation/core/AnimationSpec;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.material3.ProgressIndicatorKt#CircularProgressIndicator-IyT6zlY(Lkotlin/jvm/functions/Function0;Landroidx/compose/ui/Modifier;JFJIFLandroidx/compose/runtime/Composer;II)V}. */
   public static void ProgressIndicatorKt_CircularProgressIndicator_IyT6zlY(kotlin.jvm.functions.Function0 p0, androidx.compose.ui.Modifier p1, long p2, float p3, long p4, int p5, float p6, androidx.compose.runtime.Composer p7, int p8, int p9) {
      try {
         mh(124, true, "androidx.compose.material3.ProgressIndicatorKt", "CircularProgressIndicator-IyT6zlY", "(Lkotlin/jvm/functions/Function0;Landroidx/compose/ui/Modifier;JFJIFLandroidx/compose/runtime/Composer;II)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.pointer.AwaitPointerEventScope#getSize-YbymL2g()J}. */
   public static long AwaitPointerEventScope_getSize_YbymL2g(androidx.compose.ui.input.pointer.AwaitPointerEventScope p0) {
      try {
         return (long) mh(125, false, "androidx.compose.ui.input.pointer.AwaitPointerEventScope", "getSize-YbymL2g", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.draw.BlurKt#blur-F8QBwvs$default(Landroidx/compose/ui/Modifier;FLandroidx/compose/ui/draw/BlurredEdgeTreatment;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier BlurKt_blur_F8QBwvs$default(androidx.compose.ui.Modifier p0, float p1, androidx.compose.ui.draw.BlurredEdgeTreatment p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.ui.Modifier) mh(126, true, "androidx.compose.ui.draw.BlurKt", "blur-F8QBwvs$default", "(Landroidx/compose/ui/Modifier;FLandroidx/compose/ui/draw/BlurredEdgeTreatment;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.EnterExitTransitionKt#scaleIn-L8ZKh-E(Landroidx/compose/animation/core/FiniteAnimationSpec;FJ)Landroidx/compose/animation/EnterTransition;}. */
   public static androidx.compose.animation.EnterTransition EnterExitTransitionKt_scaleIn_L8ZKh_E(androidx.compose.animation.core.FiniteAnimationSpec p0, float p1, long p2) {
      try {
         return (androidx.compose.animation.EnterTransition) mh(127, true, "androidx.compose.animation.EnterExitTransitionKt", "scaleIn-L8ZKh-E", "(Landroidx/compose/animation/core/FiniteAnimationSpec;FJ)Landroidx/compose/animation/EnterTransition;").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.animation.EnterExitTransitionKt#scaleOut-L8ZKh-E(Landroidx/compose/animation/core/FiniteAnimationSpec;FJ)Landroidx/compose/animation/ExitTransition;}. */
   public static androidx.compose.animation.ExitTransition EnterExitTransitionKt_scaleOut_L8ZKh_E(androidx.compose.animation.core.FiniteAnimationSpec p0, float p1, long p2) {
      try {
         return (androidx.compose.animation.ExitTransition) mh(128, true, "androidx.compose.animation.EnterExitTransitionKt", "scaleOut-L8ZKh-E", "(Landroidx/compose/animation/core/FiniteAnimationSpec;FJ)Landroidx/compose/animation/ExitTransition;").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.semantics.Role$Companion#getButton-o7Vup1c()I}. */
   public static int Role$Companion_getButton_o7Vup1c(androidx.compose.ui.semantics.Role.Companion p0) {
      try {
         return (int) mh(129, false, "androidx.compose.ui.semantics.Role$Companion", "getButton-o7Vup1c", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.semantics.Role#box-impl(I)Landroidx/compose/ui/semantics/Role;}. */
   public static androidx.compose.ui.semantics.Role Role_box_impl(int p0) {
      try {
         return (androidx.compose.ui.semantics.Role) mh(130, true, "androidx.compose.ui.semantics.Role", "box-impl", "(I)Landroidx/compose/ui/semantics/Role;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.nestedscroll.NestedScrollModifierKt#nestedScroll$default(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/input/nestedscroll/NestedScrollConnection;Landroidx/compose/ui/input/nestedscroll/NestedScrollDispatcher;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier NestedScrollModifierKt_nestedScroll$default(androidx.compose.ui.Modifier p0, androidx.compose.ui.input.nestedscroll.NestedScrollConnection p1, androidx.compose.ui.input.nestedscroll.NestedScrollDispatcher p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.ui.Modifier) mh(131, true, "androidx.compose.ui.input.nestedscroll.NestedScrollModifierKt", "nestedScroll$default", "(Landroidx/compose/ui/Modifier;Landroidx/compose/ui/input/nestedscroll/NestedScrollConnection;Landroidx/compose/ui/input/nestedscroll/NestedScrollDispatcher;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.PointerMatcher$Companion#mouse-txVtsXU(I)Landroidx/compose/foundation/PointerMatcher;}. */
   public static androidx.compose.foundation.PointerMatcher PointerMatcher$Companion_mouse_txVtsXU(androidx.compose.foundation.PointerMatcher.Companion p0, int p1) {
      try {
         return (androidx.compose.foundation.PointerMatcher) mh(132, false, "androidx.compose.foundation.PointerMatcher$Companion", "mouse-txVtsXU", "(I)Landroidx/compose/foundation/PointerMatcher;").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.foundation.gestures.TapGesturesDetector_skikoKt#detectTapGestures$default(Landroidx/compose/ui/input/pointer/PointerInputScope;Landroidx/compose/foundation/PointerMatcher;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function3;Lkotlin/jvm/functions/Function1;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object TapGesturesDetector_skikoKt_detectTapGestures$default(androidx.compose.ui.input.pointer.PointerInputScope p0, androidx.compose.foundation.PointerMatcher p1, kotlin.jvm.functions.Function1 p2, kotlin.jvm.functions.Function1 p3, kotlin.jvm.functions.Function1 p4, kotlin.jvm.functions.Function3 p5, kotlin.jvm.functions.Function1 p6, kotlin.coroutines.Continuation p7, int p8, java.lang.Object p9) {
      try {
         return (java.lang.Object) mh(133, true, "androidx.compose.foundation.gestures.TapGesturesDetector_skikoKt", "detectTapGestures$default", "(Landroidx/compose/ui/input/pointer/PointerInputScope;Landroidx/compose/foundation/PointerMatcher;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function1;Lkotlin/jvm/functions/Function3;Lkotlin/jvm/functions/Function1;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

}
