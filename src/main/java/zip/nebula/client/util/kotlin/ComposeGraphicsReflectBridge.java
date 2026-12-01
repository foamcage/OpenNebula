package zip.nebula.client.util.kotlin;

import java.lang.invoke.MethodHandle;

public final class ComposeGraphicsReflectBridge {
   private ComposeGraphicsReflectBridge() {}

   private static final MethodHandle[] HANDLES = new MethodHandle[131];

   private static MethodHandle mh(int idx, boolean isStatic, String owner, String name, String desc) {
      MethodHandle h = HANDLES[idx];
      if (h != null) return h;
      h = isStatic ? KotlinReflectBridge.bindStatic(owner, name, desc) : KotlinReflectBridge.bindVirtual(owner, name, desc);
      HANDLES[idx] = h;
      return h;
   }

   /** Bridges {@code androidx.compose.ui.graphics.Path#addPath-Uv8p0NA$default(Landroidx/compose/ui/graphics/Path;Landroidx/compose/ui/graphics/Path;JILjava/lang/Object;)V}. */
   public static void Path_addPath_Uv8p0NA$default(androidx.compose.ui.graphics.Path p0, androidx.compose.ui.graphics.Path p1, long p2, int p3, java.lang.Object p4) {
      try {
         mh(0, true, "androidx.compose.ui.graphics.Path", "addPath-Uv8p0NA$default", "(Landroidx/compose/ui/graphics/Path;Landroidx/compose/ui/graphics/Path;JILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Matrix#constructor-impl([F)[F}. */
   public static float[] Matrix_constructor_impl(float[] p0) {
      try {
         return (float[]) mh(1, true, "androidx.compose.ui.graphics.Matrix", "constructor-impl", "([F)[F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Matrix#constructor-impl$default([FILkotlin/jvm/internal/DefaultConstructorMarker;)[F}. */
   public static float[] Matrix_constructor_impl$default(float[] p0, int p1, kotlin.jvm.internal.DefaultConstructorMarker p2) {
      try {
         return (float[]) mh(2, true, "androidx.compose.ui.graphics.Matrix", "constructor-impl$default", "([FILkotlin/jvm/internal/DefaultConstructorMarker;)[F").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Matrix#scale-impl$default([FFFFILjava/lang/Object;)V}. */
   public static void Matrix_scale_impl$default(float[] p0, float p1, float p2, float p3, int p4, java.lang.Object p5) {
      try {
         mh(3, true, "androidx.compose.ui.graphics.Matrix", "scale-impl$default", "([FFFFILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ColorKt#lerp-jxsXWHM(JJF)J}. */
   public static long ColorKt_lerp_jxsXWHM(long p0, long p1, float p2) {
      try {
         return (long) mh(4, true, "androidx.compose.ui.graphics.ColorKt", "lerp-jxsXWHM", "(JJF)J").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.GraphicsLayerScope#setTransformOrigin-__ExYCQ(J)V}. */
   public static void GraphicsLayerScope_setTransformOrigin___ExYCQ(androidx.compose.ui.graphics.GraphicsLayerScope p0, long p1) {
      try {
         mh(5, false, "androidx.compose.ui.graphics.GraphicsLayerScope", "setTransformOrigin-__ExYCQ", "(J)V").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.DrawScope#drawImage-AZ2fEMs$default(Landroidx/compose/ui/graphics/drawscope/DrawScope;Landroidx/compose/ui/graphics/ImageBitmap;JJJJFLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IIILjava/lang/Object;)V}. */
   public static void DrawScope_drawImage_AZ2fEMs$default(androidx.compose.ui.graphics.drawscope.DrawScope p0, androidx.compose.ui.graphics.ImageBitmap p1, long p2, long p3, long p4, long p5, float p6, androidx.compose.ui.graphics.drawscope.DrawStyle p7, androidx.compose.ui.graphics.ColorFilter p8, int p9, int p10, int p11, java.lang.Object p12) {
      try {
         mh(6, true, "androidx.compose.ui.graphics.drawscope.DrawScope", "drawImage-AZ2fEMs$default", "(Landroidx/compose/ui/graphics/drawscope/DrawScope;Landroidx/compose/ui/graphics/ImageBitmap;JJJJFLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.StrokeJoin$Companion#getBevel-LxFBmk8()I}. */
   public static int StrokeJoin$Companion_getBevel_LxFBmk8(androidx.compose.ui.graphics.StrokeJoin.Companion p0) {
      try {
         return (int) mh(7, false, "androidx.compose.ui.graphics.StrokeJoin$Companion", "getBevel-LxFBmk8", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.StrokeJoin$Companion#getMiter-LxFBmk8()I}. */
   public static int StrokeJoin$Companion_getMiter_LxFBmk8(androidx.compose.ui.graphics.StrokeJoin.Companion p0) {
      try {
         return (int) mh(8, false, "androidx.compose.ui.graphics.StrokeJoin$Companion", "getMiter-LxFBmk8", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.StrokeCap#equals-impl0(II)Z}. */
   public static boolean StrokeCap_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(9, true, "androidx.compose.ui.graphics.StrokeCap", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.StrokeJoin#equals-impl0(II)Z}. */
   public static boolean StrokeJoin_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(10, true, "androidx.compose.ui.graphics.StrokeJoin", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.StrokeCap#toString-impl(I)Ljava/lang/String;}. */
   public static java.lang.String StrokeCap_toString_impl(int p0) {
      try {
         return (java.lang.String) mh(11, true, "androidx.compose.ui.graphics.StrokeCap", "toString-impl", "(I)Ljava/lang/String;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.StrokeJoin#toString-impl(I)Ljava/lang/String;}. */
   public static java.lang.String StrokeJoin_toString_impl(int p0) {
      try {
         return (java.lang.String) mh(12, true, "androidx.compose.ui.graphics.StrokeJoin", "toString-impl", "(I)Ljava/lang/String;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.StrokeCap#hashCode-impl(I)I}. */
   public static int StrokeCap_hashCode_impl(int p0) {
      try {
         return (int) mh(13, true, "androidx.compose.ui.graphics.StrokeCap", "hashCode-impl", "(I)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.StrokeJoin#hashCode-impl(I)I}. */
   public static int StrokeJoin_hashCode_impl(int p0) {
      try {
         return (int) mh(14, true, "androidx.compose.ui.graphics.StrokeJoin", "hashCode-impl", "(I)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.BlendMode#unbox-impl()I}. */
   public static int BlendMode_unbox_impl(androidx.compose.ui.graphics.BlendMode p0) {
      try {
         return (int) mh(15, false, "androidx.compose.ui.graphics.BlendMode", "unbox-impl", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.BlendMode#equals-impl0(II)Z}. */
   public static boolean BlendMode_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(16, true, "androidx.compose.ui.graphics.BlendMode", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ClipOp$Companion#getIntersect-rtfAjoo()I}. */
   public static int ClipOp$Companion_getIntersect_rtfAjoo(androidx.compose.ui.graphics.ClipOp.Companion p0) {
      try {
         return (int) mh(17, false, "androidx.compose.ui.graphics.ClipOp$Companion", "getIntersect-rtfAjoo", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.layer.CompositingStrategy#box-impl(I)Landroidx/compose/ui/graphics/layer/CompositingStrategy;}. */
   public static androidx.compose.ui.graphics.layer.CompositingStrategy CompositingStrategy_box_impl(int p0) {
      try {
         return (androidx.compose.ui.graphics.layer.CompositingStrategy) mh(18, true, "androidx.compose.ui.graphics.layer.CompositingStrategy", "box-impl", "(I)Landroidx/compose/ui/graphics/layer/CompositingStrategy;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Matrix#translate-impl$default([FFFFILjava/lang/Object;)V}. */
   public static void Matrix_translate_impl$default(float[] p0, float p1, float p2, float p3, int p4, java.lang.Object p5) {
      try {
         mh(19, true, "androidx.compose.ui.graphics.Matrix", "translate-impl$default", "([FFFFILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Matrix#timesAssign-58bKbWc([F[F)V}. */
   public static void Matrix_timesAssign_58bKbWc(float[] p0, float[] p1) {
      try {
         mh(20, true, "androidx.compose.ui.graphics.Matrix", "timesAssign-58bKbWc", "([F[F)V").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Matrix#rotateZ-impl([FF)V}. */
   public static void Matrix_rotateZ_impl(float[] p0, float p1) {
      try {
         mh(21, true, "androidx.compose.ui.graphics.Matrix", "rotateZ-impl", "([FF)V").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.TileMode$Companion#getDecal-3opZhB0()I}. */
   public static int TileMode$Companion_getDecal_3opZhB0(androidx.compose.ui.graphics.TileMode.Companion p0) {
      try {
         return (int) mh(22, false, "androidx.compose.ui.graphics.TileMode$Companion", "getDecal-3opZhB0", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.TileMode#equals-impl0(II)Z}. */
   public static boolean TileMode_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(23, true, "androidx.compose.ui.graphics.TileMode", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.layer.CompositingStrategy#unbox-impl()I}. */
   public static int CompositingStrategy_unbox_impl(androidx.compose.ui.graphics.layer.CompositingStrategy p0) {
      try {
         return (int) mh(24, false, "androidx.compose.ui.graphics.layer.CompositingStrategy", "unbox-impl", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.layer.CompositingStrategy$Companion#getAuto-ke2Ky5w()I}. */
   public static int CompositingStrategy$Companion_getAuto_ke2Ky5w(androidx.compose.ui.graphics.layer.CompositingStrategy.Companion p0) {
      try {
         return (int) mh(25, false, "androidx.compose.ui.graphics.layer.CompositingStrategy$Companion", "getAuto-ke2Ky5w", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.layer.GraphicsLayer#getSize-YbymL2g()J}. */
   public static long GraphicsLayer_getSize_YbymL2g(androidx.compose.ui.graphics.layer.GraphicsLayer p0) {
      try {
         return (long) mh(26, false, "androidx.compose.ui.graphics.layer.GraphicsLayer", "getSize-YbymL2g", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.DrawContext#getSize-NH-jbRc()J}. */
   public static long DrawContext_getSize_NH_jbRc(androidx.compose.ui.graphics.drawscope.DrawContext p0) {
      try {
         return (long) mh(27, false, "androidx.compose.ui.graphics.drawscope.DrawContext", "getSize-NH-jbRc", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.DrawContext#setSize-uvyYCjk(J)V}. */
   public static void DrawContext_setSize_uvyYCjk(androidx.compose.ui.graphics.drawscope.DrawContext p0, long p1) {
      try {
         mh(28, false, "androidx.compose.ui.graphics.drawscope.DrawContext", "setSize-uvyYCjk", "(J)V").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Matrix#rotateX-impl([FF)V}. */
   public static void Matrix_rotateX_impl(float[] p0, float p1) {
      try {
         mh(29, true, "androidx.compose.ui.graphics.Matrix", "rotateX-impl", "([FF)V").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Matrix#rotateY-impl([FF)V}. */
   public static void Matrix_rotateY_impl(float[] p0, float p1) {
      try {
         mh(30, true, "androidx.compose.ui.graphics.Matrix", "rotateY-impl", "([FF)V").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.layer.CompositingStrategy$Companion#getModulateAlpha-ke2Ky5w()I}. */
   public static int CompositingStrategy$Companion_getModulateAlpha_ke2Ky5w(androidx.compose.ui.graphics.layer.CompositingStrategy.Companion p0) {
      try {
         return (int) mh(31, false, "androidx.compose.ui.graphics.layer.CompositingStrategy$Companion", "getModulateAlpha-ke2Ky5w", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.layer.CompositingStrategy#equals-impl0(II)Z}. */
   public static boolean CompositingStrategy_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(32, true, "androidx.compose.ui.graphics.layer.CompositingStrategy", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.layer.CompositingStrategy$Companion#getOffscreen-ke2Ky5w()I}. */
   public static int CompositingStrategy$Companion_getOffscreen_ke2Ky5w(androidx.compose.ui.graphics.layer.CompositingStrategy.Companion p0) {
      try {
         return (int) mh(33, false, "androidx.compose.ui.graphics.layer.CompositingStrategy$Companion", "getOffscreen-ke2Ky5w", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.FilterQuality$Companion#getLow-f-v9h1I()I}. */
   public static int FilterQuality$Companion_getLow_f_v9h1I(androidx.compose.ui.graphics.FilterQuality.Companion p0) {
      try {
         return (int) mh(34, false, "androidx.compose.ui.graphics.FilterQuality$Companion", "getLow-f-v9h1I", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.painter.BitmapPainterKt#BitmapPainter-QZhYCtY$default(Landroidx/compose/ui/graphics/ImageBitmap;JJIILjava/lang/Object;)Landroidx/compose/ui/graphics/painter/BitmapPainter;}. */
   public static androidx.compose.ui.graphics.painter.BitmapPainter BitmapPainterKt_BitmapPainter_QZhYCtY$default(androidx.compose.ui.graphics.ImageBitmap p0, long p1, long p2, int p3, int p4, java.lang.Object p5) {
      try {
         return (androidx.compose.ui.graphics.painter.BitmapPainter) mh(35, true, "androidx.compose.ui.graphics.painter.BitmapPainterKt", "BitmapPainter-QZhYCtY$default", "(Landroidx/compose/ui/graphics/ImageBitmap;JJIILjava/lang/Object;)Landroidx/compose/ui/graphics/painter/BitmapPainter;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Brush$Companion#horizontalGradient-8A-3gB4$default(Landroidx/compose/ui/graphics/Brush$Companion;Ljava/util/List;FFIILjava/lang/Object;)Landroidx/compose/ui/graphics/Brush;}. */
   public static androidx.compose.ui.graphics.Brush Brush$Companion_horizontalGradient_8A_3gB4$default(androidx.compose.ui.graphics.Brush.Companion p0, java.util.List p1, float p2, float p3, int p4, int p5, java.lang.Object p6) {
      try {
         return (androidx.compose.ui.graphics.Brush) mh(36, true, "androidx.compose.ui.graphics.Brush$Companion", "horizontalGradient-8A-3gB4$default", "(Landroidx/compose/ui/graphics/Brush$Companion;Ljava/util/List;FFIILjava/lang/Object;)Landroidx/compose/ui/graphics/Brush;").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.DrawScope#drawRect-AsUm42w$default(Landroidx/compose/ui/graphics/drawscope/DrawScope;Landroidx/compose/ui/graphics/Brush;JJFLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IILjava/lang/Object;)V}. */
   public static void DrawScope_drawRect_AsUm42w$default(androidx.compose.ui.graphics.drawscope.DrawScope p0, androidx.compose.ui.graphics.Brush p1, long p2, long p3, float p4, androidx.compose.ui.graphics.drawscope.DrawStyle p5, androidx.compose.ui.graphics.ColorFilter p6, int p7, int p8, java.lang.Object p9) {
      try {
         mh(37, true, "androidx.compose.ui.graphics.drawscope.DrawScope", "drawRect-AsUm42w$default", "(Landroidx/compose/ui/graphics/drawscope/DrawScope;Landroidx/compose/ui/graphics/Brush;JJFLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Brush$Companion#verticalGradient-8A-3gB4$default(Landroidx/compose/ui/graphics/Brush$Companion;Ljava/util/List;FFIILjava/lang/Object;)Landroidx/compose/ui/graphics/Brush;}. */
   public static androidx.compose.ui.graphics.Brush Brush$Companion_verticalGradient_8A_3gB4$default(androidx.compose.ui.graphics.Brush.Companion p0, java.util.List p1, float p2, float p3, int p4, int p5, java.lang.Object p6) {
      try {
         return (androidx.compose.ui.graphics.Brush) mh(38, true, "androidx.compose.ui.graphics.Brush$Companion", "verticalGradient-8A-3gB4$default", "(Landroidx/compose/ui/graphics/Brush$Companion;Ljava/util/List;FFIILjava/lang/Object;)Landroidx/compose/ui/graphics/Brush;").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Color$Companion#getLightGray-0d7_KjU()J}. */
   public static long Color$Companion_getLightGray_0d7_KjU(androidx.compose.ui.graphics.Color.Companion p0) {
      try {
         return (long) mh(39, false, "androidx.compose.ui.graphics.Color$Companion", "getLightGray-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.DrawScope#drawRect-n-J9OG0$default(Landroidx/compose/ui/graphics/drawscope/DrawScope;JJJFLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IILjava/lang/Object;)V}. */
   public static void DrawScope_drawRect_n_J9OG0$default(androidx.compose.ui.graphics.drawscope.DrawScope p0, long p1, long p2, long p3, float p4, androidx.compose.ui.graphics.drawscope.DrawStyle p5, androidx.compose.ui.graphics.ColorFilter p6, int p7, int p8, java.lang.Object p9) {
      try {
         mh(40, true, "androidx.compose.ui.graphics.drawscope.DrawScope", "drawRect-n-J9OG0$default", "(Landroidx/compose/ui/graphics/drawscope/DrawScope;JJJFLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Color$Companion#getRed-0d7_KjU()J}. */
   public static long Color$Companion_getRed_0d7_KjU(androidx.compose.ui.graphics.Color.Companion p0) {
      try {
         return (long) mh(41, false, "androidx.compose.ui.graphics.Color$Companion", "getRed-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Color$Companion#getYellow-0d7_KjU()J}. */
   public static long Color$Companion_getYellow_0d7_KjU(androidx.compose.ui.graphics.Color.Companion p0) {
      try {
         return (long) mh(42, false, "androidx.compose.ui.graphics.Color$Companion", "getYellow-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Color$Companion#getGreen-0d7_KjU()J}. */
   public static long Color$Companion_getGreen_0d7_KjU(androidx.compose.ui.graphics.Color.Companion p0) {
      try {
         return (long) mh(43, false, "androidx.compose.ui.graphics.Color$Companion", "getGreen-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Color$Companion#getCyan-0d7_KjU()J}. */
   public static long Color$Companion_getCyan_0d7_KjU(androidx.compose.ui.graphics.Color.Companion p0) {
      try {
         return (long) mh(44, false, "androidx.compose.ui.graphics.Color$Companion", "getCyan-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Color$Companion#getBlue-0d7_KjU()J}. */
   public static long Color$Companion_getBlue_0d7_KjU(androidx.compose.ui.graphics.Color.Companion p0) {
      try {
         return (long) mh(45, false, "androidx.compose.ui.graphics.Color$Companion", "getBlue-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Color$Companion#getMagenta-0d7_KjU()J}. */
   public static long Color$Companion_getMagenta_0d7_KjU(androidx.compose.ui.graphics.Color.Companion p0) {
      try {
         return (long) mh(46, false, "androidx.compose.ui.graphics.Color$Companion", "getMagenta-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PaintingStyle$Companion#getFill-TiuSbCo()I}. */
   public static int PaintingStyle$Companion_getFill_TiuSbCo(androidx.compose.ui.graphics.PaintingStyle.Companion p0) {
      try {
         return (int) mh(47, false, "androidx.compose.ui.graphics.PaintingStyle$Companion", "getFill-TiuSbCo", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.FilterQuality$Companion#getMedium-f-v9h1I()I}. */
   public static int FilterQuality$Companion_getMedium_f_v9h1I(androidx.compose.ui.graphics.FilterQuality.Companion p0) {
      try {
         return (int) mh(48, false, "androidx.compose.ui.graphics.FilterQuality$Companion", "getMedium-f-v9h1I", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ColorKt#toArgb-8_81llA(J)I}. */
   public static int ColorKt_toArgb_8_81llA(long p0) {
      try {
         return (int) mh(49, true, "androidx.compose.ui.graphics.ColorKt", "toArgb-8_81llA", "(J)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Brush$Companion#radialGradient-P_Vx-Ks$default(Landroidx/compose/ui/graphics/Brush$Companion;Ljava/util/List;JFIILjava/lang/Object;)Landroidx/compose/ui/graphics/Brush;}. */
   public static androidx.compose.ui.graphics.Brush Brush$Companion_radialGradient_P_Vx_Ks$default(androidx.compose.ui.graphics.Brush.Companion p0, java.util.List p1, long p2, float p3, int p4, int p5, java.lang.Object p6) {
      try {
         return (androidx.compose.ui.graphics.Brush) mh(50, true, "androidx.compose.ui.graphics.Brush$Companion", "radialGradient-P_Vx-Ks$default", "(Landroidx/compose/ui/graphics/Brush$Companion;Ljava/util/List;JFIILjava/lang/Object;)Landroidx/compose/ui/graphics/Brush;").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.DrawScope#drawCircle-V9BoPsw$default(Landroidx/compose/ui/graphics/drawscope/DrawScope;Landroidx/compose/ui/graphics/Brush;FJFLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IILjava/lang/Object;)V}. */
   public static void DrawScope_drawCircle_V9BoPsw$default(androidx.compose.ui.graphics.drawscope.DrawScope p0, androidx.compose.ui.graphics.Brush p1, float p2, long p3, float p4, androidx.compose.ui.graphics.drawscope.DrawStyle p5, androidx.compose.ui.graphics.ColorFilter p6, int p7, int p8, java.lang.Object p9) {
      try {
         mh(51, true, "androidx.compose.ui.graphics.drawscope.DrawScope", "drawCircle-V9BoPsw$default", "(Landroidx/compose/ui/graphics/drawscope/DrawScope;Landroidx/compose/ui/graphics/Brush;FJFLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.DrawScope#drawArc-yD3GUKo$default(Landroidx/compose/ui/graphics/drawscope/DrawScope;JFFZJJFLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IILjava/lang/Object;)V}. */
   public static void DrawScope_drawArc_yD3GUKo$default(androidx.compose.ui.graphics.drawscope.DrawScope p0, long p1, float p2, float p3, boolean p4, long p5, long p6, float p7, androidx.compose.ui.graphics.drawscope.DrawStyle p8, androidx.compose.ui.graphics.ColorFilter p9, int p10, int p11, java.lang.Object p12) {
      try {
         mh(52, true, "androidx.compose.ui.graphics.drawscope.DrawScope", "drawArc-yD3GUKo$default", "(Landroidx/compose/ui/graphics/drawscope/DrawScope;JFFZJJFLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PaintingStyle$Companion#getStroke-TiuSbCo()I}. */
   public static int PaintingStyle$Companion_getStroke_TiuSbCo(androidx.compose.ui.graphics.PaintingStyle.Companion p0) {
      try {
         return (int) mh(53, false, "androidx.compose.ui.graphics.PaintingStyle$Companion", "getStroke-TiuSbCo", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PaintingStyle#equals-impl0(II)Z}. */
   public static boolean PaintingStyle_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(54, true, "androidx.compose.ui.graphics.PaintingStyle", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PathFillType$Companion#getEvenOdd-Rg-k1Os()I}. */
   public static int PathFillType$Companion_getEvenOdd_Rg_k1Os(androidx.compose.ui.graphics.PathFillType.Companion p0) {
      try {
         return (int) mh(55, false, "androidx.compose.ui.graphics.PathFillType$Companion", "getEvenOdd-Rg-k1Os", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PathFillType#equals-impl0(II)Z}. */
   public static boolean PathFillType_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(56, true, "androidx.compose.ui.graphics.PathFillType", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.CompositingStrategy$Companion#getModulateAlpha--NrFUSI()I}. */
   public static int CompositingStrategy$Companion_getModulateAlpha__NrFUSI(androidx.compose.ui.graphics.CompositingStrategy.Companion p0) {
      try {
         return (int) mh(57, false, "androidx.compose.ui.graphics.CompositingStrategy$Companion", "getModulateAlpha--NrFUSI", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.GraphicsLayerScope#setCompositingStrategy-aDBOjCE(I)V}. */
   public static void GraphicsLayerScope_setCompositingStrategy_aDBOjCE(androidx.compose.ui.graphics.GraphicsLayerScope p0, int p1) {
      try {
         mh(58, false, "androidx.compose.ui.graphics.GraphicsLayerScope", "setCompositingStrategy-aDBOjCE", "(I)V").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.CompositingStrategy$Companion#getOffscreen--NrFUSI()I}. */
   public static int CompositingStrategy$Companion_getOffscreen__NrFUSI(androidx.compose.ui.graphics.CompositingStrategy.Companion p0) {
      try {
         return (int) mh(59, false, "androidx.compose.ui.graphics.CompositingStrategy$Companion", "getOffscreen--NrFUSI", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.GraphicsLayerModifierKt#graphicsLayer-56HxDYs$default(Landroidx/compose/ui/Modifier;FFFFFFFFFFJLandroidx/compose/ui/graphics/Shape;ZLandroidx/compose/ui/graphics/RenderEffect;JJIILandroidx/compose/ui/graphics/ColorFilter;Landroidx/compose/ui/graphics/LayerOutsets;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;}. */
   public static androidx.compose.ui.Modifier GraphicsLayerModifierKt_graphicsLayer_56HxDYs$default(androidx.compose.ui.Modifier p0, float p1, float p2, float p3, float p4, float p5, float p6, float p7, float p8, float p9, float p10, long p11, androidx.compose.ui.graphics.Shape p12, boolean p13, androidx.compose.ui.graphics.RenderEffect p14, long p15, long p16, int p17, int p18, androidx.compose.ui.graphics.ColorFilter p19, androidx.compose.ui.graphics.LayerOutsets p20, int p21, java.lang.Object p22) {
      try {
         return (androidx.compose.ui.Modifier) mh(60, true, "androidx.compose.ui.graphics.GraphicsLayerModifierKt", "graphicsLayer-56HxDYs$default", "(Landroidx/compose/ui/Modifier;FFFFFFFFFFJLandroidx/compose/ui/graphics/Shape;ZLandroidx/compose/ui/graphics/RenderEffect;JJIILandroidx/compose/ui/graphics/ColorFilter;Landroidx/compose/ui/graphics/LayerOutsets;ILjava/lang/Object;)Landroidx/compose/ui/Modifier;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13, p14, p15, p16, p17, p18, p19, p20, p21, p22);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.ContentDrawScope#toPx-0680j_4(F)F}. */
   public static float ContentDrawScope_toPx_0680j_4(androidx.compose.ui.graphics.drawscope.ContentDrawScope p0, float p1) {
      try {
         return (float) mh(61, false, "androidx.compose.ui.graphics.drawscope.ContentDrawScope", "toPx-0680j_4", "(F)F").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ColorKt#luminance-8_81llA(J)F}. */
   public static float ColorKt_luminance_8_81llA(long p0) {
      try {
         return (float) mh(62, true, "androidx.compose.ui.graphics.ColorKt", "luminance-8_81llA", "(J)F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Path#addRoundRect$default(Landroidx/compose/ui/graphics/Path;Landroidx/compose/ui/geometry/RoundRect;Landroidx/compose/ui/graphics/Path$Direction;ILjava/lang/Object;)V}. */
   public static void Path_addRoundRect$default(androidx.compose.ui.graphics.Path p0, androidx.compose.ui.geometry.RoundRect p1, androidx.compose.ui.graphics.Path.Direction p2, int p3, java.lang.Object p4) {
      try {
         mh(63, true, "androidx.compose.ui.graphics.Path", "addRoundRect$default", "(Landroidx/compose/ui/graphics/Path;Landroidx/compose/ui/geometry/RoundRect;Landroidx/compose/ui/graphics/Path$Direction;ILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ClipOp$Companion#getDifference-rtfAjoo()I}. */
   public static int ClipOp$Companion_getDifference_rtfAjoo(androidx.compose.ui.graphics.ClipOp.Companion p0) {
      try {
         return (int) mh(64, false, "androidx.compose.ui.graphics.ClipOp$Companion", "getDifference-rtfAjoo", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Canvas#clipPath-mtrdD-E(Landroidx/compose/ui/graphics/Path;I)V}. */
   public static void Canvas_clipPath_mtrdD_E(androidx.compose.ui.graphics.Canvas p0, androidx.compose.ui.graphics.Path p1, int p2) {
      try {
         mh(65, false, "androidx.compose.ui.graphics.Canvas", "clipPath-mtrdD-E", "(Landroidx/compose/ui/graphics/Path;I)V").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.BlendMode#toString-impl(I)Ljava/lang/String;}. */
   public static java.lang.String BlendMode_toString_impl(int p0) {
      try {
         return (java.lang.String) mh(66, true, "androidx.compose.ui.graphics.BlendMode", "toString-impl", "(I)Ljava/lang/String;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Paint#getColor-0d7_KjU()J}. */
   public static long Paint_getColor_0d7_KjU(androidx.compose.ui.graphics.Paint p0) {
      try {
         return (long) mh(67, false, "androidx.compose.ui.graphics.Paint", "getColor-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Paint#getBlendMode-0nO6VwU()I}. */
   public static int Paint_getBlendMode_0nO6VwU(androidx.compose.ui.graphics.Paint p0) {
      try {
         return (int) mh(68, false, "androidx.compose.ui.graphics.Paint", "getBlendMode-0nO6VwU", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Paint#getStyle-TiuSbCo()I}. */
   public static int Paint_getStyle_TiuSbCo(androidx.compose.ui.graphics.Paint p0) {
      try {
         return (int) mh(69, false, "androidx.compose.ui.graphics.Paint", "getStyle-TiuSbCo", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Paint#getStrokeCap-KaPHkGw()I}. */
   public static int Paint_getStrokeCap_KaPHkGw(androidx.compose.ui.graphics.Paint p0) {
      try {
         return (int) mh(70, false, "androidx.compose.ui.graphics.Paint", "getStrokeCap-KaPHkGw", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Paint#getStrokeJoin-LxFBmk8()I}. */
   public static int Paint_getStrokeJoin_LxFBmk8(androidx.compose.ui.graphics.Paint p0) {
      try {
         return (int) mh(71, false, "androidx.compose.ui.graphics.Paint", "getStrokeJoin-LxFBmk8", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Paint#getFilterQuality-f-v9h1I()I}. */
   public static int Paint_getFilterQuality_f_v9h1I(androidx.compose.ui.graphics.Paint p0) {
      try {
         return (int) mh(72, false, "androidx.compose.ui.graphics.Paint", "getFilterQuality-f-v9h1I", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.GraphicsLayerScope#toPx-0680j_4(F)F}. */
   public static float GraphicsLayerScope_toPx_0680j_4(androidx.compose.ui.graphics.GraphicsLayerScope p0, float p1) {
      try {
         return (float) mh(73, false, "androidx.compose.ui.graphics.GraphicsLayerScope", "toPx-0680j_4", "(F)F").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PathOperation$Companion#getUnion-b3I0S0c()I}. */
   public static int PathOperation$Companion_getUnion_b3I0S0c(androidx.compose.ui.graphics.PathOperation.Companion p0) {
      try {
         return (int) mh(74, false, "androidx.compose.ui.graphics.PathOperation$Companion", "getUnion-b3I0S0c", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Path$Companion#combine-xh6zSI8(ILandroidx/compose/ui/graphics/Path;Landroidx/compose/ui/graphics/Path;)Landroidx/compose/ui/graphics/Path;}. */
   public static androidx.compose.ui.graphics.Path Path$Companion_combine_xh6zSI8(androidx.compose.ui.graphics.Path.Companion p0, int p1, androidx.compose.ui.graphics.Path p2, androidx.compose.ui.graphics.Path p3) {
      try {
         return (androidx.compose.ui.graphics.Path) mh(75, false, "androidx.compose.ui.graphics.Path$Companion", "combine-xh6zSI8", "(ILandroidx/compose/ui/graphics/Path;Landroidx/compose/ui/graphics/Path;)Landroidx/compose/ui/graphics/Path;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PathFillType$Companion#getNonZero-Rg-k1Os()I}. */
   public static int PathFillType$Companion_getNonZero_Rg_k1Os(androidx.compose.ui.graphics.PathFillType.Companion p0) {
      try {
         return (int) mh(76, false, "androidx.compose.ui.graphics.PathFillType$Companion", "getNonZero-Rg-k1Os", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Vertices#getVertexMode-c2xauaI()I}. */
   public static int Vertices_getVertexMode_c2xauaI(androidx.compose.ui.graphics.Vertices p0) {
      try {
         return (int) mh(77, false, "androidx.compose.ui.graphics.Vertices", "getVertexMode-c2xauaI", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.VertexMode$Companion#getTriangles-c2xauaI()I}. */
   public static int VertexMode$Companion_getTriangles_c2xauaI(androidx.compose.ui.graphics.VertexMode.Companion p0) {
      try {
         return (int) mh(78, false, "androidx.compose.ui.graphics.VertexMode$Companion", "getTriangles-c2xauaI", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.VertexMode#equals-impl0(II)Z}. */
   public static boolean VertexMode_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(79, true, "androidx.compose.ui.graphics.VertexMode", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ColorMatrix#constructor-impl([F)[F}. */
   public static float[] ColorMatrix_constructor_impl(float[] p0) {
      try {
         return (float[]) mh(80, true, "androidx.compose.ui.graphics.ColorMatrix", "constructor-impl", "([F)[F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ColorMatrix#constructor-impl$default([FILkotlin/jvm/internal/DefaultConstructorMarker;)[F}. */
   public static float[] ColorMatrix_constructor_impl$default(float[] p0, int p1, kotlin.jvm.internal.DefaultConstructorMarker p2) {
      try {
         return (float[]) mh(81, true, "androidx.compose.ui.graphics.ColorMatrix", "constructor-impl$default", "([FILkotlin/jvm/internal/DefaultConstructorMarker;)[F").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.TileMode$Companion#getClamp-3opZhB0()I}. */
   public static int TileMode$Companion_getClamp_3opZhB0(androidx.compose.ui.graphics.TileMode.Companion p0) {
      try {
         return (int) mh(82, false, "androidx.compose.ui.graphics.TileMode$Companion", "getClamp-3opZhB0", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.FilterQuality$Companion#getNone-f-v9h1I()I}. */
   public static int FilterQuality$Companion_getNone_f_v9h1I(androidx.compose.ui.graphics.FilterQuality.Companion p0) {
      try {
         return (int) mh(83, false, "androidx.compose.ui.graphics.FilterQuality$Companion", "getNone-f-v9h1I", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.TileMode$Companion#getRepeated-3opZhB0()I}. */
   public static int TileMode$Companion_getRepeated_3opZhB0(androidx.compose.ui.graphics.TileMode.Companion p0) {
      try {
         return (int) mh(84, false, "androidx.compose.ui.graphics.TileMode$Companion", "getRepeated-3opZhB0", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.TileMode$Companion#getMirror-3opZhB0()I}. */
   public static int TileMode$Companion_getMirror_3opZhB0(androidx.compose.ui.graphics.TileMode.Companion p0) {
      try {
         return (int) mh(85, false, "androidx.compose.ui.graphics.TileMode$Companion", "getMirror-3opZhB0", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Color#convert-vNxB06k(JLandroidx/compose/ui/graphics/colorspace/ColorSpace;)J}. */
   public static long Color_convert_vNxB06k(long p0, androidx.compose.ui.graphics.colorspace.ColorSpace p1) {
      try {
         return (long) mh(86, true, "androidx.compose.ui.graphics.Color", "convert-vNxB06k", "(JLandroidx/compose/ui/graphics/colorspace/ColorSpace;)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Color#getColorSpace-impl(J)Landroidx/compose/ui/graphics/colorspace/ColorSpace;}. */
   public static androidx.compose.ui.graphics.colorspace.ColorSpace Color_getColorSpace_impl(long p0) {
      try {
         return (androidx.compose.ui.graphics.colorspace.ColorSpace) mh(87, true, "androidx.compose.ui.graphics.Color", "getColorSpace-impl", "(J)Landroidx/compose/ui/graphics/colorspace/ColorSpace;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PathFillType#box-impl(I)Landroidx/compose/ui/graphics/PathFillType;}. */
   public static androidx.compose.ui.graphics.PathFillType PathFillType_box_impl(int p0) {
      try {
         return (androidx.compose.ui.graphics.PathFillType) mh(88, true, "androidx.compose.ui.graphics.PathFillType", "box-impl", "(I)Landroidx/compose/ui/graphics/PathFillType;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PathOperation$Companion#getIntersect-b3I0S0c()I}. */
   public static int PathOperation$Companion_getIntersect_b3I0S0c(androidx.compose.ui.graphics.PathOperation.Companion p0) {
      try {
         return (int) mh(89, false, "androidx.compose.ui.graphics.PathOperation$Companion", "getIntersect-b3I0S0c", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PathOperation#equals-impl0(II)Z}. */
   public static boolean PathOperation_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(90, true, "androidx.compose.ui.graphics.PathOperation", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PathFillType#unbox-impl()I}. */
   public static int PathFillType_unbox_impl(androidx.compose.ui.graphics.PathFillType p0) {
      try {
         return (int) mh(91, false, "androidx.compose.ui.graphics.PathFillType", "unbox-impl", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PathOperation$Companion#getXor-b3I0S0c()I}. */
   public static int PathOperation$Companion_getXor_b3I0S0c(androidx.compose.ui.graphics.PathOperation.Companion p0) {
      try {
         return (int) mh(92, false, "androidx.compose.ui.graphics.PathOperation$Companion", "getXor-b3I0S0c", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PathOperation$Companion#getDifference-b3I0S0c()I}. */
   public static int PathOperation$Companion_getDifference_b3I0S0c(androidx.compose.ui.graphics.PathOperation.Companion p0) {
      try {
         return (int) mh(93, false, "androidx.compose.ui.graphics.PathOperation$Companion", "getDifference-b3I0S0c", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PointMode$Companion#getPoints-r_lszbg()I}. */
   public static int PointMode$Companion_getPoints_r_lszbg(androidx.compose.ui.graphics.PointMode.Companion p0) {
      try {
         return (int) mh(94, false, "androidx.compose.ui.graphics.PointMode$Companion", "getPoints-r_lszbg", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PointMode#equals-impl0(II)Z}. */
   public static boolean PointMode_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(95, true, "androidx.compose.ui.graphics.PointMode", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.PointMode$Companion#getLines-r_lszbg()I}. */
   public static int PointMode$Companion_getLines_r_lszbg(androidx.compose.ui.graphics.PointMode.Companion p0) {
      try {
         return (int) mh(96, false, "androidx.compose.ui.graphics.PointMode$Companion", "getLines-r_lszbg", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.shadow.Shadow#getRadius-D9Ej5fM()F}. */
   public static float Shadow_getRadius_D9Ej5fM(androidx.compose.ui.graphics.shadow.Shadow p0) {
      try {
         return (float) mh(97, false, "androidx.compose.ui.graphics.shadow.Shadow", "getRadius-D9Ej5fM", "()F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.shadow.Shadow#getSpread-D9Ej5fM()F}. */
   public static float Shadow_getSpread_D9Ej5fM(androidx.compose.ui.graphics.shadow.Shadow p0) {
      try {
         return (float) mh(98, false, "androidx.compose.ui.graphics.shadow.Shadow", "getSpread-D9Ej5fM", "()F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.shadow.Shadow#getOffset-RKDOV3M()J}. */
   public static long Shadow_getOffset_RKDOV3M(androidx.compose.ui.graphics.shadow.Shadow p0) {
      try {
         return (long) mh(99, false, "androidx.compose.ui.graphics.shadow.Shadow", "getOffset-RKDOV3M", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Shape#createOutline-Pq9zytI(JLandroidx/compose/ui/unit/LayoutDirection;Landroidx/compose/ui/unit/Density;)Landroidx/compose/ui/graphics/Outline;}. */
   public static androidx.compose.ui.graphics.Outline Shape_createOutline_Pq9zytI(androidx.compose.ui.graphics.Shape p0, long p1, androidx.compose.ui.unit.LayoutDirection p2, androidx.compose.ui.unit.Density p3) {
      try {
         return (androidx.compose.ui.graphics.Outline) mh(100, false, "androidx.compose.ui.graphics.Shape", "createOutline-Pq9zytI", "(JLandroidx/compose/ui/unit/LayoutDirection;Landroidx/compose/ui/unit/Density;)Landroidx/compose/ui/graphics/Outline;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Brush#applyTo-Pq9zytI(JLandroidx/compose/ui/graphics/Paint;F)V}. */
   public static void Brush_applyTo_Pq9zytI(androidx.compose.ui.graphics.Brush p0, long p1, androidx.compose.ui.graphics.Paint p2, float p3) {
      try {
         mh(101, false, "androidx.compose.ui.graphics.Brush", "applyTo-Pq9zytI", "(JLandroidx/compose/ui/graphics/Paint;F)V").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.shadow.Shadow#getColor-0d7_KjU()J}. */
   public static long Shadow_getColor_0d7_KjU(androidx.compose.ui.graphics.shadow.Shadow p0) {
      try {
         return (long) mh(102, false, "androidx.compose.ui.graphics.shadow.Shadow", "getColor-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.shadow.Shadow#getBlendMode-0nO6VwU()I}. */
   public static int Shadow_getBlendMode_0nO6VwU(androidx.compose.ui.graphics.shadow.Shadow p0) {
      try {
         return (int) mh(103, false, "androidx.compose.ui.graphics.shadow.Shadow", "getBlendMode-0nO6VwU", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.DrawTransform#clipRect-N_I0leg(FFFFI)V}. */
   public static void DrawTransform_clipRect_N_I0leg(androidx.compose.ui.graphics.drawscope.DrawTransform p0, float p1, float p2, float p3, float p4, int p5) {
      try {
         mh(104, false, "androidx.compose.ui.graphics.drawscope.DrawTransform", "clipRect-N_I0leg", "(FFFFI)V").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.GraphicsLayerScope#getSize-NH-jbRc()J}. */
   public static long GraphicsLayerScope_getSize_NH_jbRc(androidx.compose.ui.graphics.GraphicsLayerScope p0) {
      try {
         return (long) mh(105, false, "androidx.compose.ui.graphics.GraphicsLayerScope", "getSize-NH-jbRc", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ColorKt#Color$default(FFFFLandroidx/compose/ui/graphics/colorspace/ColorSpace;ILjava/lang/Object;)J}. */
   public static long ColorKt_Color$default(float p0, float p1, float p2, float p3, androidx.compose.ui.graphics.colorspace.ColorSpace p4, int p5, java.lang.Object p6) {
      try {
         return (long) mh(106, true, "androidx.compose.ui.graphics.ColorKt", "Color$default", "(FFFFLandroidx/compose/ui/graphics/colorspace/ColorSpace;ILjava/lang/Object;)J").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.DrawTransform#scale-0AR0LA0(FFJ)V}. */
   public static void DrawTransform_scale_0AR0LA0(androidx.compose.ui.graphics.drawscope.DrawTransform p0, float p1, float p2, long p3) {
      try {
         mh(107, false, "androidx.compose.ui.graphics.drawscope.DrawTransform", "scale-0AR0LA0", "(FFJ)V").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Path#setFillType-oQ8Xj4U(I)V}. */
   public static void Path_setFillType_oQ8Xj4U(androidx.compose.ui.graphics.Path p0, int p1) {
      try {
         mh(108, false, "androidx.compose.ui.graphics.Path", "setFillType-oQ8Xj4U", "(I)V").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Path#addRect$default(Landroidx/compose/ui/graphics/Path;Landroidx/compose/ui/geometry/Rect;Landroidx/compose/ui/graphics/Path$Direction;ILjava/lang/Object;)V}. */
   public static void Path_addRect$default(androidx.compose.ui.graphics.Path p0, androidx.compose.ui.geometry.Rect p1, androidx.compose.ui.graphics.Path.Direction p2, int p3, java.lang.Object p4) {
      try {
         mh(109, true, "androidx.compose.ui.graphics.Path", "addRect$default", "(Landroidx/compose/ui/graphics/Path;Landroidx/compose/ui/geometry/Rect;Landroidx/compose/ui/graphics/Path$Direction;ILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Path#addOval$default(Landroidx/compose/ui/graphics/Path;Landroidx/compose/ui/geometry/Rect;Landroidx/compose/ui/graphics/Path$Direction;ILjava/lang/Object;)V}. */
   public static void Path_addOval$default(androidx.compose.ui.graphics.Path p0, androidx.compose.ui.geometry.Rect p1, androidx.compose.ui.graphics.Path.Direction p2, int p3, java.lang.Object p4) {
      try {
         mh(110, true, "androidx.compose.ui.graphics.Path", "addOval$default", "(Landroidx/compose/ui/graphics/Path;Landroidx/compose/ui/geometry/Rect;Landroidx/compose/ui/graphics/Path$Direction;ILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.DrawScope#drawPath-LG529CI$default(Landroidx/compose/ui/graphics/drawscope/DrawScope;Landroidx/compose/ui/graphics/Path;JFLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IILjava/lang/Object;)V}. */
   public static void DrawScope_drawPath_LG529CI$default(androidx.compose.ui.graphics.drawscope.DrawScope p0, androidx.compose.ui.graphics.Path p1, long p2, float p3, androidx.compose.ui.graphics.drawscope.DrawStyle p4, androidx.compose.ui.graphics.ColorFilter p5, int p6, int p7, java.lang.Object p8) {
      try {
         mh(111, true, "androidx.compose.ui.graphics.drawscope.DrawScope", "drawPath-LG529CI$default", "(Landroidx/compose/ui/graphics/drawscope/DrawScope;Landroidx/compose/ui/graphics/Path;JFLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.TransformOrigin$Companion#getCenter-SzJe1aQ()J}. */
   public static long TransformOrigin$Companion_getCenter_SzJe1aQ(androidx.compose.ui.graphics.TransformOrigin.Companion p0) {
      try {
         return (long) mh(112, false, "androidx.compose.ui.graphics.TransformOrigin$Companion", "getCenter-SzJe1aQ", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ImageBitmap#readPixels$default(Landroidx/compose/ui/graphics/ImageBitmap;[IIIIIIIILjava/lang/Object;)V}. */
   public static void ImageBitmap_readPixels$default(androidx.compose.ui.graphics.ImageBitmap p0, int[] p1, int p2, int p3, int p4, int p5, int p6, int p7, int p8, java.lang.Object p9) {
      try {
         mh(113, true, "androidx.compose.ui.graphics.ImageBitmap", "readPixels$default", "(Landroidx/compose/ui/graphics/ImageBitmap;[IIIIIIIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ImageBitmap#getConfig-_sVssgQ()I}. */
   public static int ImageBitmap_getConfig__sVssgQ(androidx.compose.ui.graphics.ImageBitmap p0) {
      try {
         return (int) mh(114, false, "androidx.compose.ui.graphics.ImageBitmap", "getConfig-_sVssgQ", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ImageBitmapConfig$Companion#getArgb8888-_sVssgQ()I}. */
   public static int ImageBitmapConfig$Companion_getArgb8888__sVssgQ(androidx.compose.ui.graphics.ImageBitmapConfig.Companion p0) {
      try {
         return (int) mh(115, false, "androidx.compose.ui.graphics.ImageBitmapConfig$Companion", "getArgb8888-_sVssgQ", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ClipOp#equals-impl0(II)Z}. */
   public static boolean ClipOp_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(116, true, "androidx.compose.ui.graphics.ClipOp", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.DrawTransform#clipPath-mtrdD-E(Landroidx/compose/ui/graphics/Path;I)V}. */
   public static void DrawTransform_clipPath_mtrdD_E(androidx.compose.ui.graphics.drawscope.DrawTransform p0, androidx.compose.ui.graphics.Path p1, int p2) {
      try {
         mh(117, false, "androidx.compose.ui.graphics.drawscope.DrawTransform", "clipPath-mtrdD-E", "(Landroidx/compose/ui/graphics/Path;I)V").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.DrawScope#drawPath-GBMwjPU$default(Landroidx/compose/ui/graphics/drawscope/DrawScope;Landroidx/compose/ui/graphics/Path;Landroidx/compose/ui/graphics/Brush;FLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IILjava/lang/Object;)V}. */
   public static void DrawScope_drawPath_GBMwjPU$default(androidx.compose.ui.graphics.drawscope.DrawScope p0, androidx.compose.ui.graphics.Path p1, androidx.compose.ui.graphics.Brush p2, float p3, androidx.compose.ui.graphics.drawscope.DrawStyle p4, androidx.compose.ui.graphics.ColorFilter p5, int p6, int p7, java.lang.Object p8) {
      try {
         mh(118, true, "androidx.compose.ui.graphics.drawscope.DrawScope", "drawPath-GBMwjPU$default", "(Landroidx/compose/ui/graphics/drawscope/DrawScope;Landroidx/compose/ui/graphics/Path;Landroidx/compose/ui/graphics/Brush;FLandroidx/compose/ui/graphics/drawscope/DrawStyle;Landroidx/compose/ui/graphics/ColorFilter;IILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.CanvasDrawScope$DrawParams#component4-NH-jbRc()J}. */
   public static long CanvasDrawScope$DrawParams_component4_NH_jbRc(androidx.compose.ui.graphics.drawscope.CanvasDrawScope.DrawParams p0) {
      try {
         return (long) mh(119, false, "androidx.compose.ui.graphics.drawscope.CanvasDrawScope$DrawParams", "component4-NH-jbRc", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.drawscope.CanvasDrawScope$DrawParams#setSize-uvyYCjk(J)V}. */
   public static void CanvasDrawScope$DrawParams_setSize_uvyYCjk(androidx.compose.ui.graphics.drawscope.CanvasDrawScope.DrawParams p0, long p1) {
      try {
         mh(120, false, "androidx.compose.ui.graphics.drawscope.CanvasDrawScope$DrawParams", "setSize-uvyYCjk", "(J)V").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.FilterQuality#equals-impl0(II)Z}. */
   public static boolean FilterQuality_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(121, true, "androidx.compose.ui.graphics.FilterQuality", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Color$Companion#getDarkGray-0d7_KjU()J}. */
   public static long Color$Companion_getDarkGray_0d7_KjU(androidx.compose.ui.graphics.Color.Companion p0) {
      try {
         return (long) mh(122, false, "androidx.compose.ui.graphics.Color$Companion", "getDarkGray-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.StampedPathEffectStyle$Companion#getTranslate-Ypspkwk()I}. */
   public static int StampedPathEffectStyle$Companion_getTranslate_Ypspkwk(androidx.compose.ui.graphics.StampedPathEffectStyle.Companion p0) {
      try {
         return (int) mh(123, false, "androidx.compose.ui.graphics.StampedPathEffectStyle$Companion", "getTranslate-Ypspkwk", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.StampedPathEffectStyle#equals-impl0(II)Z}. */
   public static boolean StampedPathEffectStyle_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(124, true, "androidx.compose.ui.graphics.StampedPathEffectStyle", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.StampedPathEffectStyle$Companion#getRotate-Ypspkwk()I}. */
   public static int StampedPathEffectStyle$Companion_getRotate_Ypspkwk(androidx.compose.ui.graphics.StampedPathEffectStyle.Companion p0) {
      try {
         return (int) mh(125, false, "androidx.compose.ui.graphics.StampedPathEffectStyle$Companion", "getRotate-Ypspkwk", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.ColorFilter$Companion#tint-xETnrds$default(Landroidx/compose/ui/graphics/ColorFilter$Companion;JIILjava/lang/Object;)Landroidx/compose/ui/graphics/ColorFilter;}. */
   public static androidx.compose.ui.graphics.ColorFilter ColorFilter$Companion_tint_xETnrds$default(androidx.compose.ui.graphics.ColorFilter.Companion p0, long p1, int p2, int p3, java.lang.Object p4) {
      try {
         return (androidx.compose.ui.graphics.ColorFilter) mh(126, true, "androidx.compose.ui.graphics.ColorFilter$Companion", "tint-xETnrds$default", "(Landroidx/compose/ui/graphics/ColorFilter$Companion;JIILjava/lang/Object;)Landroidx/compose/ui/graphics/ColorFilter;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.painter.Painter#draw-x_KDEd0$default(Landroidx/compose/ui/graphics/painter/Painter;Landroidx/compose/ui/graphics/drawscope/DrawScope;JFLandroidx/compose/ui/graphics/ColorFilter;ILjava/lang/Object;)V}. */
   public static void Painter_draw_x_KDEd0$default(androidx.compose.ui.graphics.painter.Painter p0, androidx.compose.ui.graphics.drawscope.DrawScope p1, long p2, float p3, androidx.compose.ui.graphics.ColorFilter p4, int p5, java.lang.Object p6) {
      try {
         mh(127, true, "androidx.compose.ui.graphics.painter.Painter", "draw-x_KDEd0$default", "(Landroidx/compose/ui/graphics/painter/Painter;Landroidx/compose/ui/graphics/drawscope/DrawScope;JFLandroidx/compose/ui/graphics/ColorFilter;ILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Canvas#clipRect-N_I0leg$default(Landroidx/compose/ui/graphics/Canvas;FFFFIILjava/lang/Object;)V}. */
   public static void Canvas_clipRect_N_I0leg$default(androidx.compose.ui.graphics.Canvas p0, float p1, float p2, float p3, float p4, int p5, int p6, java.lang.Object p7) {
      try {
         mh(128, true, "androidx.compose.ui.graphics.Canvas", "clipRect-N_I0leg$default", "(Landroidx/compose/ui/graphics/Canvas;FFFFIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Shadow#getColor-0d7_KjU()J}. */
   public static long Shadow_getColor_0d7_KjU_2(androidx.compose.ui.graphics.Shadow p0) {
      try {
         return (long) mh(129, false, "androidx.compose.ui.graphics.Shadow", "getColor-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Shadow#getOffset-F1C5BW0()J}. */
   public static long Shadow_getOffset_F1C5BW0(androidx.compose.ui.graphics.Shadow p0) {
      try {
         return (long) mh(130, false, "androidx.compose.ui.graphics.Shadow", "getOffset-F1C5BW0", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

}
