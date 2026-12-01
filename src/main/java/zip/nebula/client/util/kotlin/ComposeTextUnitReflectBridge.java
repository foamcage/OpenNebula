package zip.nebula.client.util.kotlin;

import java.lang.invoke.MethodHandle;

public final class ComposeTextUnitReflectBridge {
   private ComposeTextUnitReflectBridge() {}

   private static final MethodHandle[] HANDLES = new MethodHandle[135];

   private static MethodHandle mh(int idx, boolean isStatic, String owner, String name, String desc) {
      MethodHandle h = HANDLES[idx];
      if (h != null) return h;
      h = isStatic ? KotlinReflectBridge.bindStatic(owner, name, desc) : KotlinReflectBridge.bindVirtual(owner, name, desc);
      HANDLES[idx] = h;
      return h;
   }

   /** Bridges {@code androidx.compose.ui.geometry.SizeKt#toRect-uvyYCjk(J)Landroidx/compose/ui/geometry/Rect;}. */
   public static androidx.compose.ui.geometry.Rect SizeKt_toRect_uvyYCjk(long p0) {
      try {
         return (androidx.compose.ui.geometry.Rect) mh(0, true, "androidx.compose.ui.geometry.SizeKt", "toRect-uvyYCjk", "(J)Landroidx/compose/ui/geometry/Rect;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.DensityKt#Density$default(FFILjava/lang/Object;)Landroidx/compose/ui/unit/Density;}. */
   public static androidx.compose.ui.unit.Density DensityKt_Density$default(float p0, float p1, int p2, java.lang.Object p3) {
      try {
         return (androidx.compose.ui.unit.Density) mh(1, true, "androidx.compose.ui.unit.DensityKt", "Density$default", "(FFILjava/lang/Object;)Landroidx/compose/ui/unit/Density;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.ConstraintsKt#Constraints$default(IIIIILjava/lang/Object;)J}. */
   public static long ConstraintsKt_Constraints$default(int p0, int p1, int p2, int p3, int p4, java.lang.Object p5) {
      try {
         return (long) mh(2, true, "androidx.compose.ui.unit.ConstraintsKt", "Constraints$default", "(IIIIILjava/lang/Object;)J").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.Constraints$Companion#fixed-JhjzzOo(II)J}. */
   public static long Constraints$Companion_fixed_JhjzzOo(androidx.compose.ui.unit.Constraints.Companion p0, int p1, int p2) {
      try {
         return (long) mh(3, false, "androidx.compose.ui.unit.Constraints$Companion", "fixed-JhjzzOo", "(II)J").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Size#times-7Ah8Wj8(JF)J}. */
   public static long Size_times_7Ah8Wj8(long p0, float p1) {
      try {
         return (long) mh(4, true, "androidx.compose.ui.geometry.Size", "times-7Ah8Wj8", "(JF)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.Constraints#copy-Zbe2FdA$default(JIIIIILjava/lang/Object;)J}. */
   public static long Constraints_copy_Zbe2FdA$default(long p0, int p1, int p2, int p3, int p4, int p5, java.lang.Object p6) {
      try {
         return (long) mh(5, true, "androidx.compose.ui.unit.Constraints", "copy-Zbe2FdA$default", "(JIIIIILjava/lang/Object;)J").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.DpOffset#constructor-impl(J)J}. */
   public static long DpOffset_constructor_impl(long p0) {
      try {
         return (long) mh(6, true, "androidx.compose.ui.unit.DpOffset", "constructor-impl", "(J)J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.input.KeyboardType$Companion#getNumber-PjHm6EE()I}. */
   public static int KeyboardType$Companion_getNumber_PjHm6EE(androidx.compose.ui.text.input.KeyboardType.Companion p0) {
      try {
         return (int) mh(7, false, "androidx.compose.ui.text.input.KeyboardType$Companion", "getNumber-PjHm6EE", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.RoundRectKt#RoundRect-gG7oq9Y(FFFFJ)Landroidx/compose/ui/geometry/RoundRect;}. */
   public static androidx.compose.ui.geometry.RoundRect RoundRectKt_RoundRect_gG7oq9Y(float p0, float p1, float p2, float p3, long p4) {
      try {
         return (androidx.compose.ui.geometry.RoundRect) mh(8, true, "androidx.compose.ui.geometry.RoundRectKt", "RoundRect-gG7oq9Y", "(FFFFJ)Landroidx/compose/ui/geometry/RoundRect;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.RoundRect#getTopRightCornerRadius-kKHJgLs()J}. */
   public static long RoundRect_getTopRightCornerRadius_kKHJgLs(androidx.compose.ui.geometry.RoundRect p0) {
      try {
         return (long) mh(9, false, "androidx.compose.ui.geometry.RoundRect", "getTopRightCornerRadius-kKHJgLs", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.RoundRect#getBottomRightCornerRadius-kKHJgLs()J}. */
   public static long RoundRect_getBottomRightCornerRadius_kKHJgLs(androidx.compose.ui.geometry.RoundRect p0) {
      try {
         return (long) mh(10, false, "androidx.compose.ui.geometry.RoundRect", "getBottomRightCornerRadius-kKHJgLs", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.RoundRect#getBottomLeftCornerRadius-kKHJgLs()J}. */
   public static long RoundRect_getBottomLeftCornerRadius_kKHJgLs(androidx.compose.ui.geometry.RoundRect p0) {
      try {
         return (long) mh(11, false, "androidx.compose.ui.geometry.RoundRect", "getBottomLeftCornerRadius-kKHJgLs", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.IntOffset#getX-impl(J)I}. */
   public static int IntOffset_getX_impl(long p0) {
      try {
         return (int) mh(12, true, "androidx.compose.ui.unit.IntOffset", "getX-impl", "(J)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.IntOffset#getY-impl(J)I}. */
   public static int IntOffset_getY_impl(long p0) {
      try {
         return (int) mh(13, true, "androidx.compose.ui.unit.IntOffset", "getY-impl", "(J)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.IntOffset#equals-impl0(JJ)Z}. */
   public static boolean IntOffset_equals_impl0(long p0, long p1) {
      try {
         return (boolean) mh(14, true, "androidx.compose.ui.unit.IntOffset", "equals-impl0", "(JJ)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.IntSize#equals-impl0(JJ)Z}. */
   public static boolean IntSize_equals_impl0(long p0, long p1) {
      try {
         return (boolean) mh(15, true, "androidx.compose.ui.unit.IntSize", "equals-impl0", "(JJ)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.IntSizeKt#toSize-ozmzZPI(J)J}. */
   public static long IntSizeKt_toSize_ozmzZPI(long p0) {
      try {
         return (long) mh(16, true, "androidx.compose.ui.unit.IntSizeKt", "toSize-ozmzZPI", "(J)J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.Density#roundToPx-0680j_4(F)I}. */
   public static int Density_roundToPx_0680j_4(androidx.compose.ui.unit.Density p0, float p1) {
      try {
         return (int) mh(17, false, "androidx.compose.ui.unit.Density", "roundToPx-0680j_4", "(F)I").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontLoadingStrategy$Companion#getBlocking-PKNRLFQ()I}. */
   public static int FontLoadingStrategy$Companion_getBlocking_PKNRLFQ(androidx.compose.ui.text.font.FontLoadingStrategy.Companion p0) {
      try {
         return (int) mh(18, false, "androidx.compose.ui.text.font.FontLoadingStrategy$Companion", "getBlocking-PKNRLFQ", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontStyle$Companion#getNormal-_-LCdwA()I}. */
   public static int FontStyle$Companion_getNormal___LCdwA(androidx.compose.ui.text.font.FontStyle.Companion p0) {
      try {
         return (int) mh(19, false, "androidx.compose.ui.text.font.FontStyle$Companion", "getNormal-_-LCdwA", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontStyle#equals-impl0(II)Z}. */
   public static boolean FontStyle_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(20, true, "androidx.compose.ui.text.font.FontStyle", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontStyle#toString-impl(I)Ljava/lang/String;}. */
   public static java.lang.String FontStyle_toString_impl(int p0) {
      try {
         return (java.lang.String) mh(21, true, "androidx.compose.ui.text.font.FontStyle", "toString-impl", "(I)Ljava/lang/String;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontStyle#hashCode-impl(I)I}. */
   public static int FontStyle_hashCode_impl(int p0) {
      try {
         return (int) mh(22, true, "androidx.compose.ui.text.font.FontStyle", "hashCode-impl", "(I)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextStyle#copy-p1EtxEg$default(Landroidx/compose/ui/text/TextStyle;JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;IIJLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;IILandroidx/compose/ui/text/style/TextMotion;ILjava/lang/Object;)Landroidx/compose/ui/text/TextStyle;}. */
   public static androidx.compose.ui.text.TextStyle TextStyle_copy_p1EtxEg$default(androidx.compose.ui.text.TextStyle p0, long p1, long p2, androidx.compose.ui.text.font.FontWeight p3, androidx.compose.ui.text.font.FontStyle p4, androidx.compose.ui.text.font.FontSynthesis p5, androidx.compose.ui.text.font.FontFamily p6, java.lang.String p7, long p8, androidx.compose.ui.text.style.BaselineShift p9, androidx.compose.ui.text.style.TextGeometricTransform p10, androidx.compose.ui.text.intl.LocaleList p11, long p12, androidx.compose.ui.text.style.TextDecoration p13, androidx.compose.ui.graphics.Shadow p14, androidx.compose.ui.graphics.drawscope.DrawStyle p15, int p16, int p17, long p18, androidx.compose.ui.text.style.TextIndent p19, androidx.compose.ui.text.PlatformTextStyle p20, androidx.compose.ui.text.style.LineHeightStyle p21, int p22, int p23, androidx.compose.ui.text.style.TextMotion p24, int p25, java.lang.Object p26) {
      try {
         return (androidx.compose.ui.text.TextStyle) mh(23, true, "androidx.compose.ui.text.TextStyle", "copy-p1EtxEg$default", "(Landroidx/compose/ui/text/TextStyle;JJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;IIJLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;IILandroidx/compose/ui/text/style/TextMotion;ILjava/lang/Object;)Landroidx/compose/ui/text/TextStyle;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13, p14, p15, p16, p17, p18, p19, p20, p21, p22, p23, p24, p25, p26);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Offset#equals-impl(JLjava/lang/Object;)Z}. */
   public static boolean Offset_equals_impl(long p0, java.lang.Object p1) {
      try {
         return (boolean) mh(24, true, "androidx.compose.ui.geometry.Offset", "equals-impl", "(JLjava/lang/Object;)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.RectKt#Rect-tz77jQw(JJ)Landroidx/compose/ui/geometry/Rect;}. */
   public static androidx.compose.ui.geometry.Rect RectKt_Rect_tz77jQw(long p0, long p1) {
      try {
         return (androidx.compose.ui.geometry.Rect) mh(25, true, "androidx.compose.ui.geometry.RectKt", "Rect-tz77jQw", "(JJ)Landroidx/compose/ui/geometry/Rect;").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Offset#times-tuRUvjQ(JF)J}. */
   public static long Offset_times_tuRUvjQ(long p0, float p1) {
      try {
         return (long) mh(26, true, "androidx.compose.ui.geometry.Offset", "times-tuRUvjQ", "(JF)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Offset#getDistanceSquared-impl(J)F}. */
   public static float Offset_getDistanceSquared_impl(long p0) {
      try {
         return (float) mh(27, true, "androidx.compose.ui.geometry.Offset", "getDistanceSquared-impl", "(J)F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Offset#getDistance-impl(J)F}. */
   public static float Offset_getDistance_impl(long p0) {
      try {
         return (float) mh(28, true, "androidx.compose.ui.geometry.Offset", "getDistance-impl", "(J)F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.Dp#hashCode-impl(F)I}. */
   public static int Dp_hashCode_impl(float p0) {
      try {
         return (int) mh(29, true, "androidx.compose.ui.unit.Dp", "hashCode-impl", "(F)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Rect#getTopLeft-F1C5BW0()J}. */
   public static long Rect_getTopLeft_F1C5BW0(androidx.compose.ui.geometry.Rect p0) {
      try {
         return (long) mh(30, false, "androidx.compose.ui.geometry.Rect", "getTopLeft-F1C5BW0", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Rect#translate-k-4lQ0M(J)Landroidx/compose/ui/geometry/Rect;}. */
   public static androidx.compose.ui.geometry.Rect Rect_translate_k_4lQ0M(androidx.compose.ui.geometry.Rect p0, long p1) {
      try {
         return (androidx.compose.ui.geometry.Rect) mh(31, false, "androidx.compose.ui.geometry.Rect", "translate-k-4lQ0M", "(J)Landroidx/compose/ui/geometry/Rect;").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Size#getMinDimension-impl(J)F}. */
   public static float Size_getMinDimension_impl(long p0) {
      try {
         return (float) mh(32, true, "androidx.compose.ui.geometry.Size", "getMinDimension-impl", "(J)F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.Constraints#getHasBoundedHeight-impl(J)Z}. */
   public static boolean Constraints_getHasBoundedHeight_impl(long p0) {
      try {
         return (boolean) mh(33, true, "androidx.compose.ui.unit.Constraints", "getHasBoundedHeight-impl", "(J)Z").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextStyle#getFontStyle-4Lr2A7w()Landroidx/compose/ui/text/font/FontStyle;}. */
   public static androidx.compose.ui.text.font.FontStyle TextStyle_getFontStyle_4Lr2A7w(androidx.compose.ui.text.TextStyle p0) {
      try {
         return (androidx.compose.ui.text.font.FontStyle) mh(34, false, "androidx.compose.ui.text.TextStyle", "getFontStyle-4Lr2A7w", "()Landroidx/compose/ui/text/font/FontStyle;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontStyle#unbox-impl()I}. */
   public static int FontStyle_unbox_impl(androidx.compose.ui.text.font.FontStyle p0) {
      try {
         return (int) mh(35, false, "androidx.compose.ui.text.font.FontStyle", "unbox-impl", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextStyle#getFontSynthesis-ZQGJjVo()Landroidx/compose/ui/text/font/FontSynthesis;}. */
   public static androidx.compose.ui.text.font.FontSynthesis TextStyle_getFontSynthesis_ZQGJjVo(androidx.compose.ui.text.TextStyle p0) {
      try {
         return (androidx.compose.ui.text.font.FontSynthesis) mh(36, false, "androidx.compose.ui.text.TextStyle", "getFontSynthesis-ZQGJjVo", "()Landroidx/compose/ui/text/font/FontSynthesis;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontSynthesis#unbox-impl()I}. */
   public static int FontSynthesis_unbox_impl(androidx.compose.ui.text.font.FontSynthesis p0) {
      try {
         return (int) mh(37, false, "androidx.compose.ui.text.font.FontSynthesis", "unbox-impl", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontSynthesis$Companion#getAll-GVVA2EU()I}. */
   public static int FontSynthesis$Companion_getAll_GVVA2EU(androidx.compose.ui.text.font.FontSynthesis.Companion p0) {
      try {
         return (int) mh(38, false, "androidx.compose.ui.text.font.FontSynthesis$Companion", "getAll-GVVA2EU", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontFamily$Resolver#resolve-DPcqOEQ(Landroidx/compose/ui/text/font/FontFamily;Landroidx/compose/ui/text/font/FontWeight;II)Landroidx/compose/runtime/State;}. */
   public static androidx.compose.runtime.State FontFamily$Resolver_resolve_DPcqOEQ(androidx.compose.ui.text.font.FontFamily.Resolver p0, androidx.compose.ui.text.font.FontFamily p1, androidx.compose.ui.text.font.FontWeight p2, int p3, int p4) {
      try {
         return (androidx.compose.runtime.State) mh(39, false, "androidx.compose.ui.text.font.FontFamily$Resolver", "resolve-DPcqOEQ", "(Landroidx/compose/ui/text/font/FontFamily;Landroidx/compose/ui/text/font/FontWeight;II)Landroidx/compose/runtime/State;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextStyle#getFontSize-XSAIIZE()J}. */
   public static long TextStyle_getFontSize_XSAIIZE(androidx.compose.ui.text.TextStyle p0) {
      try {
         return (long) mh(40, false, "androidx.compose.ui.text.TextStyle", "getFontSize-XSAIIZE", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.TextUnit#isSp-impl(J)Z}. */
   public static boolean TextUnit_isSp_impl(long p0) {
      try {
         return (boolean) mh(41, true, "androidx.compose.ui.unit.TextUnit", "isSp-impl", "(J)Z").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.Density#toPx--R2X_6o(J)F}. */
   public static float Density_toPx__R2X_6o(androidx.compose.ui.unit.Density p0, long p1) {
      try {
         return (float) mh(42, false, "androidx.compose.ui.unit.Density", "toPx--R2X_6o", "(J)F").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextStyle#copy-Ns73l9s$default(Landroidx/compose/ui/text/TextStyle;Landroidx/compose/ui/graphics/Brush;FJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;IIJLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;IILandroidx/compose/ui/text/style/TextMotion;ILjava/lang/Object;)Landroidx/compose/ui/text/TextStyle;}. */
   public static androidx.compose.ui.text.TextStyle TextStyle_copy_Ns73l9s$default(androidx.compose.ui.text.TextStyle p0, androidx.compose.ui.graphics.Brush p1, float p2, long p3, androidx.compose.ui.text.font.FontWeight p4, androidx.compose.ui.text.font.FontStyle p5, androidx.compose.ui.text.font.FontSynthesis p6, androidx.compose.ui.text.font.FontFamily p7, java.lang.String p8, long p9, androidx.compose.ui.text.style.BaselineShift p10, androidx.compose.ui.text.style.TextGeometricTransform p11, androidx.compose.ui.text.intl.LocaleList p12, long p13, androidx.compose.ui.text.style.TextDecoration p14, androidx.compose.ui.graphics.Shadow p15, androidx.compose.ui.graphics.drawscope.DrawStyle p16, int p17, int p18, long p19, androidx.compose.ui.text.style.TextIndent p20, androidx.compose.ui.text.PlatformTextStyle p21, androidx.compose.ui.text.style.LineHeightStyle p22, int p23, int p24, androidx.compose.ui.text.style.TextMotion p25, int p26, java.lang.Object p27) {
      try {
         return (androidx.compose.ui.text.TextStyle) mh(43, true, "androidx.compose.ui.text.TextStyle", "copy-Ns73l9s$default", "(Landroidx/compose/ui/text/TextStyle;Landroidx/compose/ui/graphics/Brush;FJLandroidx/compose/ui/text/font/FontWeight;Landroidx/compose/ui/text/font/FontStyle;Landroidx/compose/ui/text/font/FontSynthesis;Landroidx/compose/ui/text/font/FontFamily;Ljava/lang/String;JLandroidx/compose/ui/text/style/BaselineShift;Landroidx/compose/ui/text/style/TextGeometricTransform;Landroidx/compose/ui/text/intl/LocaleList;JLandroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/graphics/drawscope/DrawStyle;IIJLandroidx/compose/ui/text/style/TextIndent;Landroidx/compose/ui/text/PlatformTextStyle;Landroidx/compose/ui/text/style/LineHeightStyle;IILandroidx/compose/ui/text/style/TextMotion;ILjava/lang/Object;)Landroidx/compose/ui/text/TextStyle;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13, p14, p15, p16, p17, p18, p19, p20, p21, p22, p23, p24, p25, p26, p27);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.IntRect#getCenter-nOcc-ac()J}. */
   public static long IntRect_getCenter_nOcc_ac(androidx.compose.ui.unit.IntRect p0) {
      try {
         return (long) mh(44, false, "androidx.compose.ui.unit.IntRect", "getCenter-nOcc-ac", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.DpOffset#getX-D9Ej5fM(J)F}. */
   public static float DpOffset_getX_D9Ej5fM(long p0) {
      try {
         return (float) mh(45, true, "androidx.compose.ui.unit.DpOffset", "getX-D9Ej5fM", "(J)F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.DpOffset#getY-D9Ej5fM(J)F}. */
   public static float DpOffset_getY_D9Ej5fM(long p0) {
      try {
         return (float) mh(46, true, "androidx.compose.ui.unit.DpOffset", "getY-D9Ej5fM", "(J)F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.TextUnitKt#checkArithmetic--R2X_6o(J)V}. */
   public static void TextUnitKt_checkArithmetic__R2X_6o(long p0) {
      try {
         mh(47, true, "androidx.compose.ui.unit.TextUnitKt", "checkArithmetic--R2X_6o", "(J)V").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.TextUnit#getRawType-impl(J)J}. */
   public static long TextUnit_getRawType_impl(long p0) {
      try {
         return (long) mh(48, true, "androidx.compose.ui.unit.TextUnit", "getRawType-impl", "(J)J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.TextUnit#getValue-impl(J)F}. */
   public static float TextUnit_getValue_impl(long p0) {
      try {
         return (float) mh(49, true, "androidx.compose.ui.unit.TextUnit", "getValue-impl", "(J)F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextMeasurer#measure-7kVAXEo$default(Landroidx/compose/ui/text/TextMeasurer;Ljava/lang/String;Landroidx/compose/ui/text/TextStyle;IZIJLandroidx/compose/ui/unit/LayoutDirection;Landroidx/compose/ui/unit/Density;Landroidx/compose/ui/text/font/FontFamily$Resolver;ZLandroidx/compose/ui/text/intl/LocaleList;ILjava/lang/Object;)Landroidx/compose/ui/text/TextLayoutResult;}. */
   public static androidx.compose.ui.text.TextLayoutResult TextMeasurer_measure_7kVAXEo$default(androidx.compose.ui.text.TextMeasurer p0, java.lang.String p1, androidx.compose.ui.text.TextStyle p2, int p3, boolean p4, int p5, long p6, androidx.compose.ui.unit.LayoutDirection p7, androidx.compose.ui.unit.Density p8, androidx.compose.ui.text.font.FontFamily.Resolver p9, boolean p10, androidx.compose.ui.text.intl.LocaleList p11, int p12, java.lang.Object p13) {
      try {
         return (androidx.compose.ui.text.TextLayoutResult) mh(50, true, "androidx.compose.ui.text.TextMeasurer", "measure-7kVAXEo$default", "(Landroidx/compose/ui/text/TextMeasurer;Ljava/lang/String;Landroidx/compose/ui/text/TextStyle;IZIJLandroidx/compose/ui/unit/LayoutDirection;Landroidx/compose/ui/unit/Density;Landroidx/compose/ui/text/font/FontFamily$Resolver;ZLandroidx/compose/ui/text/intl/LocaleList;ILjava/lang/Object;)Landroidx/compose/ui/text/TextLayoutResult;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextLayoutResult#getSize-YbymL2g()J}. */
   public static long TextLayoutResult_getSize_YbymL2g(androidx.compose.ui.text.TextLayoutResult p0) {
      try {
         return (long) mh(51, false, "androidx.compose.ui.text.TextLayoutResult", "getSize-YbymL2g", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.input.TextFieldValue#copy-3r_uNRQ$default(Landroidx/compose/ui/text/input/TextFieldValue;Landroidx/compose/ui/text/AnnotatedString;JLandroidx/compose/ui/text/TextRange;ILjava/lang/Object;)Landroidx/compose/ui/text/input/TextFieldValue;}. */
   public static androidx.compose.ui.text.input.TextFieldValue TextFieldValue_copy_3r_uNRQ$default(androidx.compose.ui.text.input.TextFieldValue p0, androidx.compose.ui.text.AnnotatedString p1, long p2, androidx.compose.ui.text.TextRange p3, int p4, java.lang.Object p5) {
      try {
         return (androidx.compose.ui.text.input.TextFieldValue) mh(52, true, "androidx.compose.ui.text.input.TextFieldValue", "copy-3r_uNRQ$default", "(Landroidx/compose/ui/text/input/TextFieldValue;Landroidx/compose/ui/text/AnnotatedString;JLandroidx/compose/ui/text/TextRange;ILjava/lang/Object;)Landroidx/compose/ui/text/input/TextFieldValue;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Size#equals-impl0(JJ)Z}. */
   public static boolean Size_equals_impl0(long p0, long p1) {
      try {
         return (boolean) mh(53, true, "androidx.compose.ui.geometry.Size", "equals-impl0", "(JJ)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Rect#getCenter-F1C5BW0()J}. */
   public static long Rect_getCenter_F1C5BW0(androidx.compose.ui.geometry.Rect p0) {
      try {
         return (long) mh(54, false, "androidx.compose.ui.geometry.Rect", "getCenter-F1C5BW0", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.CornerRadius#times-Bz7bX_o(JF)J}. */
   public static long CornerRadius_times_Bz7bX_o(long p0, float p1) {
      try {
         return (long) mh(55, true, "androidx.compose.ui.geometry.CornerRadius", "times-Bz7bX_o", "(JF)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.TextUnit$Companion#getUnspecified-XSAIIZE()J}. */
   public static long TextUnit$Companion_getUnspecified_XSAIIZE(androidx.compose.ui.unit.TextUnit.Companion p0) {
      try {
         return (long) mh(56, false, "androidx.compose.ui.unit.TextUnit$Companion", "getUnspecified-XSAIIZE", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.Density#toDp-GaN1DYA(J)F}. */
   public static float Density_toDp_GaN1DYA(androidx.compose.ui.unit.Density p0, long p1) {
      try {
         return (float) mh(57, false, "androidx.compose.ui.unit.Density", "toDp-GaN1DYA", "(J)F").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.Font#getStyle-_-LCdwA()I}. */
   public static int Font_getStyle___LCdwA(androidx.compose.ui.text.font.Font p0) {
      try {
         return (int) mh(58, false, "androidx.compose.ui.text.font.Font", "getStyle-_-LCdwA", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontStyle$Companion#getItalic-_-LCdwA()I}. */
   public static int FontStyle$Companion_getItalic___LCdwA(androidx.compose.ui.text.font.FontStyle.Companion p0) {
      try {
         return (int) mh(59, false, "androidx.compose.ui.text.font.FontStyle$Companion", "getItalic-_-LCdwA", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.PlaceholderVerticalAlign$Companion#getTextCenter-J6kI3mc()I}. */
   public static int PlaceholderVerticalAlign$Companion_getTextCenter_J6kI3mc(androidx.compose.ui.text.PlaceholderVerticalAlign.Companion p0) {
      try {
         return (int) mh(60, false, "androidx.compose.ui.text.PlaceholderVerticalAlign$Companion", "getTextCenter-J6kI3mc", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.Density#toSp-0xMU5do(F)J}. */
   public static long Density_toSp_0xMU5do(androidx.compose.ui.unit.Density p0, float p1) {
      try {
         return (long) mh(61, false, "androidx.compose.ui.unit.Density", "toSp-0xMU5do", "(F)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.ConstraintsKt#constrainWidth-K40F9xA(JI)I}. */
   public static int ConstraintsKt_constrainWidth_K40F9xA(long p0, int p1) {
      try {
         return (int) mh(62, true, "androidx.compose.ui.unit.ConstraintsKt", "constrainWidth-K40F9xA", "(JI)I").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.ConstraintsKt#constrainHeight-K40F9xA(JI)I}. */
   public static int ConstraintsKt_constrainHeight_K40F9xA(long p0, int p1) {
      try {
         return (int) mh(63, true, "androidx.compose.ui.unit.ConstraintsKt", "constrainHeight-K40F9xA", "(JI)I").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontStyle#box-impl(I)Landroidx/compose/ui/text/font/FontStyle;}. */
   public static androidx.compose.ui.text.font.FontStyle FontStyle_box_impl(int p0) {
      try {
         return (androidx.compose.ui.text.font.FontStyle) mh(64, true, "androidx.compose.ui.text.font.FontStyle", "box-impl", "(I)Landroidx/compose/ui/text/font/FontStyle;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.RectKt#Rect-0a9Yr6o(JJ)Landroidx/compose/ui/geometry/Rect;}. */
   public static androidx.compose.ui.geometry.Rect RectKt_Rect_0a9Yr6o(long p0, long p1) {
      try {
         return (androidx.compose.ui.geometry.Rect) mh(65, true, "androidx.compose.ui.geometry.RectKt", "Rect-0a9Yr6o", "(JJ)Landroidx/compose/ui/geometry/Rect;").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Offset#div-tuRUvjQ(JF)J}. */
   public static long Offset_div_tuRUvjQ(long p0, float p1) {
      try {
         return (long) mh(66, true, "androidx.compose.ui.geometry.Offset", "div-tuRUvjQ", "(JF)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Offset#copy-dBAh8RU$default(JFFILjava/lang/Object;)J}. */
   public static long Offset_copy_dBAh8RU$default(long p0, float p1, float p2, int p3, java.lang.Object p4) {
      try {
         return (long) mh(67, true, "androidx.compose.ui.geometry.Offset", "copy-dBAh8RU$default", "(JFFILjava/lang/Object;)J").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.CornerRadius#toString-impl(J)Ljava/lang/String;}. */
   public static java.lang.String CornerRadius_toString_impl(long p0) {
      try {
         return (java.lang.String) mh(68, true, "androidx.compose.ui.geometry.CornerRadius", "toString-impl", "(J)Ljava/lang/String;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.CornerRadius#hashCode-impl(J)I}. */
   public static int CornerRadius_hashCode_impl(long p0) {
      try {
         return (int) mh(69, true, "androidx.compose.ui.geometry.CornerRadius", "hashCode-impl", "(J)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.CornerRadius#equals-impl0(JJ)Z}. */
   public static boolean CornerRadius_equals_impl0(long p0, long p1) {
      try {
         return (boolean) mh(70, true, "androidx.compose.ui.geometry.CornerRadius", "equals-impl0", "(JJ)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextPainterKt#drawText-d8-rzKo$default(Landroidx/compose/ui/graphics/drawscope/DrawScope;Landroidx/compose/ui/text/TextLayoutResult;JJFLandroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/drawscope/DrawStyle;IILjava/lang/Object;)V}. */
   public static void TextPainterKt_drawText_d8_rzKo$default(androidx.compose.ui.graphics.drawscope.DrawScope p0, androidx.compose.ui.text.TextLayoutResult p1, long p2, long p3, float p4, androidx.compose.ui.graphics.Shadow p5, androidx.compose.ui.text.style.TextDecoration p6, androidx.compose.ui.graphics.drawscope.DrawStyle p7, int p8, int p9, java.lang.Object p10) {
      try {
         mh(71, true, "androidx.compose.ui.text.TextPainterKt", "drawText-d8-rzKo$default", "(Landroidx/compose/ui/graphics/drawscope/DrawScope;Landroidx/compose/ui/text/TextLayoutResult;JJFLandroidx/compose/ui/graphics/Shadow;Landroidx/compose/ui/text/style/TextDecoration;Landroidx/compose/ui/graphics/drawscope/DrawStyle;IILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.TextUnit#getType-UIouoOA(J)J}. */
   public static long TextUnit_getType_UIouoOA(long p0) {
      try {
         return (long) mh(72, true, "androidx.compose.ui.unit.TextUnit", "getType-UIouoOA", "(J)J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.TextUnitType$Companion#getSp-UIouoOA()J}. */
   public static long TextUnitType$Companion_getSp_UIouoOA(androidx.compose.ui.unit.TextUnitType.Companion p0) {
      try {
         return (long) mh(73, false, "androidx.compose.ui.unit.TextUnitType$Companion", "getSp-UIouoOA", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.TextUnitType#equals-impl0(JJ)Z}. */
   public static boolean TextUnitType_equals_impl0(long p0, long p1) {
      try {
         return (boolean) mh(74, true, "androidx.compose.ui.unit.TextUnitType", "equals-impl0", "(JJ)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.TextUnitType$Companion#getEm-UIouoOA()J}. */
   public static long TextUnitType$Companion_getEm_UIouoOA(androidx.compose.ui.unit.TextUnitType.Companion p0) {
      try {
         return (long) mh(75, false, "androidx.compose.ui.unit.TextUnitType$Companion", "getEm-UIouoOA", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextStyle#getTextDirection-s_7X-co()I}. */
   public static int TextStyle_getTextDirection_s_7X_co(androidx.compose.ui.text.TextStyle p0) {
      try {
         return (int) mh(76, false, "androidx.compose.ui.text.TextStyle", "getTextDirection-s_7X-co", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.SpanStyle#getColor-0d7_KjU()J}. */
   public static long SpanStyle_getColor_0d7_KjU(androidx.compose.ui.text.SpanStyle p0) {
      try {
         return (long) mh(77, false, "androidx.compose.ui.text.SpanStyle", "getColor-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.SpanStyle#getFontSize-XSAIIZE()J}. */
   public static long SpanStyle_getFontSize_XSAIIZE(androidx.compose.ui.text.SpanStyle p0) {
      try {
         return (long) mh(78, false, "androidx.compose.ui.text.SpanStyle", "getFontSize-XSAIIZE", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.SpanStyle#getLetterSpacing-XSAIIZE()J}. */
   public static long SpanStyle_getLetterSpacing_XSAIIZE(androidx.compose.ui.text.SpanStyle p0) {
      try {
         return (long) mh(79, false, "androidx.compose.ui.text.SpanStyle", "getLetterSpacing-XSAIIZE", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.SpanStyle#getBaselineShift-5SSeXJ0()Landroidx/compose/ui/text/style/BaselineShift;}. */
   public static androidx.compose.ui.text.style.BaselineShift SpanStyle_getBaselineShift_5SSeXJ0(androidx.compose.ui.text.SpanStyle p0) {
      try {
         return (androidx.compose.ui.text.style.BaselineShift) mh(80, false, "androidx.compose.ui.text.SpanStyle", "getBaselineShift-5SSeXJ0", "()Landroidx/compose/ui/text/style/BaselineShift;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.BaselineShift#unbox-impl()F}. */
   public static float BaselineShift_unbox_impl(androidx.compose.ui.text.style.BaselineShift p0) {
      try {
         return (float) mh(81, false, "androidx.compose.ui.text.style.BaselineShift", "unbox-impl", "()F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.SpanStyle#getFontStyle-4Lr2A7w()Landroidx/compose/ui/text/font/FontStyle;}. */
   public static androidx.compose.ui.text.font.FontStyle SpanStyle_getFontStyle_4Lr2A7w(androidx.compose.ui.text.SpanStyle p0) {
      try {
         return (androidx.compose.ui.text.font.FontStyle) mh(82, false, "androidx.compose.ui.text.SpanStyle", "getFontStyle-4Lr2A7w", "()Landroidx/compose/ui/text/font/FontStyle;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.SpanStyle#getFontSynthesis-ZQGJjVo()Landroidx/compose/ui/text/font/FontSynthesis;}. */
   public static androidx.compose.ui.text.font.FontSynthesis SpanStyle_getFontSynthesis_ZQGJjVo(androidx.compose.ui.text.SpanStyle p0) {
      try {
         return (androidx.compose.ui.text.font.FontSynthesis) mh(83, false, "androidx.compose.ui.text.SpanStyle", "getFontSynthesis-ZQGJjVo", "()Landroidx/compose/ui/text/font/FontSynthesis;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontSynthesis#equals-impl0(II)Z}. */
   public static boolean FontSynthesis_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(84, true, "androidx.compose.ui.text.font.FontSynthesis", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontSynthesis$Companion#getWeight-GVVA2EU()I}. */
   public static int FontSynthesis$Companion_getWeight_GVVA2EU(androidx.compose.ui.text.font.FontSynthesis.Companion p0) {
      try {
         return (int) mh(85, false, "androidx.compose.ui.text.font.FontSynthesis$Companion", "getWeight-GVVA2EU", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.font.FontSynthesis$Companion#getStyle-GVVA2EU()I}. */
   public static int FontSynthesis$Companion_getStyle_GVVA2EU(androidx.compose.ui.text.font.FontSynthesis.Companion p0) {
      try {
         return (int) mh(86, false, "androidx.compose.ui.text.font.FontSynthesis$Companion", "getStyle-GVVA2EU", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.Placeholder#getWidth-XSAIIZE()J}. */
   public static long Placeholder_getWidth_XSAIIZE(androidx.compose.ui.text.Placeholder p0) {
      try {
         return (long) mh(87, false, "androidx.compose.ui.text.Placeholder", "getWidth-XSAIIZE", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.TextDirection$Companion#getRtl-s_7X-co()I}. */
   public static int TextDirection$Companion_getRtl_s_7X_co(androidx.compose.ui.text.style.TextDirection.Companion p0) {
      try {
         return (int) mh(88, false, "androidx.compose.ui.text.style.TextDirection$Companion", "getRtl-s_7X-co", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.TextDirection#equals-impl0(II)Z}. */
   public static boolean TextDirection_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(89, true, "androidx.compose.ui.text.style.TextDirection", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.TextDirection$Companion#getContentOrRtl-s_7X-co()I}. */
   public static int TextDirection$Companion_getContentOrRtl_s_7X_co(androidx.compose.ui.text.style.TextDirection.Companion p0) {
      try {
         return (int) mh(90, false, "androidx.compose.ui.text.style.TextDirection$Companion", "getContentOrRtl-s_7X-co", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.TextDirection$Companion#getLtr-s_7X-co()I}. */
   public static int TextDirection$Companion_getLtr_s_7X_co(androidx.compose.ui.text.style.TextDirection.Companion p0) {
      try {
         return (int) mh(91, false, "androidx.compose.ui.text.style.TextDirection$Companion", "getLtr-s_7X-co", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextLayoutResult#getOffsetForPosition-k-4lQ0M(J)I}. */
   public static int TextLayoutResult_getOffsetForPosition_k_4lQ0M(androidx.compose.ui.text.TextLayoutResult p0, long p1) {
      try {
         return (int) mh(92, false, "androidx.compose.ui.text.TextLayoutResult", "getOffsetForPosition-k-4lQ0M", "(J)I").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.LineHeightStyle$Alignment$Companion#getCenter-PIaL0Z0()F}. */
   public static float LineHeightStyle$Alignment$Companion_getCenter_PIaL0Z0(androidx.compose.ui.text.style.LineHeightStyle.Alignment.Companion p0) {
      try {
         return (float) mh(93, false, "androidx.compose.ui.text.style.LineHeightStyle$Alignment$Companion", "getCenter-PIaL0Z0", "()F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.LineHeightStyle$Trim$Companion#getBoth-EVpEnUU()I}. */
   public static int LineHeightStyle$Trim$Companion_getBoth_EVpEnUU(androidx.compose.ui.text.style.LineHeightStyle.Trim.Companion p0) {
      try {
         return (int) mh(94, false, "androidx.compose.ui.text.style.LineHeightStyle$Trim$Companion", "getBoth-EVpEnUU", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.Velocity#getY-impl(J)F}. */
   public static float Velocity_getY_impl(long p0) {
      try {
         return (float) mh(95, true, "androidx.compose.ui.unit.Velocity", "getY-impl", "(J)F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.Velocity$Companion#getZero-9UxMQ8M()J}. */
   public static long Velocity$Companion_getZero_9UxMQ8M(androidx.compose.ui.unit.Velocity.Companion p0) {
      try {
         return (long) mh(96, false, "androidx.compose.ui.unit.Velocity$Companion", "getZero-9UxMQ8M", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.Velocity#box-impl(J)Landroidx/compose/ui/unit/Velocity;}. */
   public static androidx.compose.ui.unit.Velocity Velocity_box_impl(long p0) {
      try {
         return (androidx.compose.ui.unit.Velocity) mh(97, true, "androidx.compose.ui.unit.Velocity", "box-impl", "(J)Landroidx/compose/ui/unit/Velocity;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.CornerRadius$Companion#getZero-kKHJgLs()J}. */
   public static long CornerRadius$Companion_getZero_kKHJgLs(androidx.compose.ui.geometry.CornerRadius.Companion p0) {
      try {
         return (long) mh(98, false, "androidx.compose.ui.geometry.CornerRadius$Companion", "getZero-kKHJgLs", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.RoundRectKt#RoundRect-sniSvfs(Landroidx/compose/ui/geometry/Rect;J)Landroidx/compose/ui/geometry/RoundRect;}. */
   public static androidx.compose.ui.geometry.RoundRect RoundRectKt_RoundRect_sniSvfs(androidx.compose.ui.geometry.Rect p0, long p1) {
      try {
         return (androidx.compose.ui.geometry.RoundRect) mh(99, true, "androidx.compose.ui.geometry.RoundRectKt", "RoundRect-sniSvfs", "(Landroidx/compose/ui/geometry/Rect;J)Landroidx/compose/ui/geometry/RoundRect;").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Rect#getSize-NH-jbRc()J}. */
   public static long Rect_getSize_NH_jbRc(androidx.compose.ui.geometry.Rect p0) {
      try {
         return (long) mh(100, false, "androidx.compose.ui.geometry.Rect", "getSize-NH-jbRc", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Offset#toString-impl(J)Ljava/lang/String;}. */
   public static java.lang.String Offset_toString_impl(long p0) {
      try {
         return (java.lang.String) mh(101, true, "androidx.compose.ui.geometry.Offset", "toString-impl", "(J)Ljava/lang/String;").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.geometry.Offset#hashCode-impl(J)I}. */
   public static int Offset_hashCode_impl(long p0) {
      try {
         return (int) mh(102, true, "androidx.compose.ui.geometry.Offset", "hashCode-impl", "(J)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.SpanStyle#getBackground-0d7_KjU()J}. */
   public static long SpanStyle_getBackground_0d7_KjU(androidx.compose.ui.text.SpanStyle p0) {
      try {
         return (long) mh(103, false, "androidx.compose.ui.text.SpanStyle", "getBackground-0d7_KjU", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.TextIndent#getFirstLine-XSAIIZE()J}. */
   public static long TextIndent_getFirstLine_XSAIIZE(androidx.compose.ui.text.style.TextIndent p0) {
      try {
         return (long) mh(104, false, "androidx.compose.ui.text.style.TextIndent", "getFirstLine-XSAIIZE", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.TextIndent#getRestLine-XSAIIZE()J}. */
   public static long TextIndent_getRestLine_XSAIIZE(androidx.compose.ui.text.style.TextIndent p0) {
      try {
         return (long) mh(105, false, "androidx.compose.ui.text.style.TextIndent", "getRestLine-XSAIIZE", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.TextOverflow#equals-impl0(II)Z}. */
   public static boolean TextOverflow_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(106, true, "androidx.compose.ui.text.style.TextOverflow", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.Placeholder#getHeight-XSAIIZE()J}. */
   public static long Placeholder_getHeight_XSAIIZE(androidx.compose.ui.text.Placeholder p0) {
      try {
         return (long) mh(107, false, "androidx.compose.ui.text.Placeholder", "getHeight-XSAIIZE", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.Placeholder#getPlaceholderVerticalAlign-J6kI3mc()I}. */
   public static int Placeholder_getPlaceholderVerticalAlign_J6kI3mc(androidx.compose.ui.text.Placeholder p0) {
      try {
         return (int) mh(108, false, "androidx.compose.ui.text.Placeholder", "getPlaceholderVerticalAlign-J6kI3mc", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.PlaceholderVerticalAlign$Companion#getAboveBaseline-J6kI3mc()I}. */
   public static int PlaceholderVerticalAlign$Companion_getAboveBaseline_J6kI3mc(androidx.compose.ui.text.PlaceholderVerticalAlign.Companion p0) {
      try {
         return (int) mh(109, false, "androidx.compose.ui.text.PlaceholderVerticalAlign$Companion", "getAboveBaseline-J6kI3mc", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.PlaceholderVerticalAlign#equals-impl0(II)Z}. */
   public static boolean PlaceholderVerticalAlign_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(110, true, "androidx.compose.ui.text.PlaceholderVerticalAlign", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.PlaceholderVerticalAlign$Companion#getTop-J6kI3mc()I}. */
   public static int PlaceholderVerticalAlign$Companion_getTop_J6kI3mc(androidx.compose.ui.text.PlaceholderVerticalAlign.Companion p0) {
      try {
         return (int) mh(111, false, "androidx.compose.ui.text.PlaceholderVerticalAlign$Companion", "getTop-J6kI3mc", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.PlaceholderVerticalAlign$Companion#getBottom-J6kI3mc()I}. */
   public static int PlaceholderVerticalAlign$Companion_getBottom_J6kI3mc(androidx.compose.ui.text.PlaceholderVerticalAlign.Companion p0) {
      try {
         return (int) mh(112, false, "androidx.compose.ui.text.PlaceholderVerticalAlign$Companion", "getBottom-J6kI3mc", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.PlaceholderVerticalAlign$Companion#getTextTop-J6kI3mc()I}. */
   public static int PlaceholderVerticalAlign$Companion_getTextTop_J6kI3mc(androidx.compose.ui.text.PlaceholderVerticalAlign.Companion p0) {
      try {
         return (int) mh(113, false, "androidx.compose.ui.text.PlaceholderVerticalAlign$Companion", "getTextTop-J6kI3mc", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.PlaceholderVerticalAlign$Companion#getTextBottom-J6kI3mc()I}. */
   public static int PlaceholderVerticalAlign$Companion_getTextBottom_J6kI3mc(androidx.compose.ui.text.PlaceholderVerticalAlign.Companion p0) {
      try {
         return (int) mh(114, false, "androidx.compose.ui.text.PlaceholderVerticalAlign$Companion", "getTextBottom-J6kI3mc", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextRange#getMin-impl(J)I}. */
   public static int TextRange_getMin_impl(long p0) {
      try {
         return (int) mh(115, true, "androidx.compose.ui.text.TextRange", "getMin-impl", "(J)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextRange#getMax-impl(J)I}. */
   public static int TextRange_getMax_impl(long p0) {
      try {
         return (int) mh(116, true, "androidx.compose.ui.text.TextRange", "getMax-impl", "(J)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextRange$Companion#getZero-d9O1mEE()J}. */
   public static long TextRange$Companion_getZero_d9O1mEE(androidx.compose.ui.text.TextRange.Companion p0) {
      try {
         return (long) mh(117, false, "androidx.compose.ui.text.TextRange$Companion", "getZero-d9O1mEE", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextGranularity$Companion#getWord-DRrd7Zo()I}. */
   public static int TextGranularity$Companion_getWord_DRrd7Zo(androidx.compose.ui.text.TextGranularity.Companion p0) {
      try {
         return (int) mh(118, false, "androidx.compose.ui.text.TextGranularity$Companion", "getWord-DRrd7Zo", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextGranularity#equals-impl0(II)Z}. */
   public static boolean TextGranularity_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(119, true, "androidx.compose.ui.text.TextGranularity", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextRange#getStart-impl(J)I}. */
   public static int TextRange_getStart_impl(long p0) {
      try {
         return (int) mh(120, true, "androidx.compose.ui.text.TextRange", "getStart-impl", "(J)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextRange#getEnd-impl(J)I}. */
   public static int TextRange_getEnd_impl(long p0) {
      try {
         return (int) mh(121, true, "androidx.compose.ui.text.TextRange", "getEnd-impl", "(J)I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.unit.Constraints#getHasBoundedWidth-impl(J)Z}. */
   public static boolean Constraints_getHasBoundedWidth_impl(long p0) {
      try {
         return (boolean) mh(122, true, "androidx.compose.ui.unit.Constraints", "getHasBoundedWidth-impl", "(J)Z").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextStyle#getLineHeight-XSAIIZE()J}. */
   public static long TextStyle_getLineHeight_XSAIIZE(androidx.compose.ui.text.TextStyle p0) {
      try {
         return (long) mh(123, false, "androidx.compose.ui.text.TextStyle", "getLineHeight-XSAIIZE", "()J").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.LineHeightStyle#getMode-lzQqcRY()I}. */
   public static int LineHeightStyle_getMode_lzQqcRY(androidx.compose.ui.text.style.LineHeightStyle p0) {
      try {
         return (int) mh(124, false, "androidx.compose.ui.text.style.LineHeightStyle", "getMode-lzQqcRY", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.LineHeightStyle$Mode$Companion#getMinimum-lzQqcRY()I}. */
   public static int LineHeightStyle$Mode$Companion_getMinimum_lzQqcRY(androidx.compose.ui.text.style.LineHeightStyle.Mode.Companion p0) {
      try {
         return (int) mh(125, false, "androidx.compose.ui.text.style.LineHeightStyle$Mode$Companion", "getMinimum-lzQqcRY", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.LineHeightStyle$Mode#equals-impl0(II)Z}. */
   public static boolean LineHeightStyle$Mode_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(126, true, "androidx.compose.ui.text.style.LineHeightStyle$Mode", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.LineHeightStyle#getAlignment-PIaL0Z0()F}. */
   public static float LineHeightStyle_getAlignment_PIaL0Z0(androidx.compose.ui.text.style.LineHeightStyle p0) {
      try {
         return (float) mh(127, false, "androidx.compose.ui.text.style.LineHeightStyle", "getAlignment-PIaL0Z0", "()F").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.LineHeightStyle#getTrim-EVpEnUU()I}. */
   public static int LineHeightStyle_getTrim_EVpEnUU(androidx.compose.ui.text.style.LineHeightStyle p0) {
      try {
         return (int) mh(128, false, "androidx.compose.ui.text.style.LineHeightStyle", "getTrim-EVpEnUU", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.LineHeightStyle$Trim$Companion#getFirstLineTop-EVpEnUU()I}. */
   public static int LineHeightStyle$Trim$Companion_getFirstLineTop_EVpEnUU(androidx.compose.ui.text.style.LineHeightStyle.Trim.Companion p0) {
      try {
         return (int) mh(129, false, "androidx.compose.ui.text.style.LineHeightStyle$Trim$Companion", "getFirstLineTop-EVpEnUU", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.LineHeightStyle$Trim#equals-impl0(II)Z}. */
   public static boolean LineHeightStyle$Trim_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(130, true, "androidx.compose.ui.text.style.LineHeightStyle$Trim", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.LineHeightStyle$Trim$Companion#getLastLineBottom-EVpEnUU()I}. */
   public static int LineHeightStyle$Trim$Companion_getLastLineBottom_EVpEnUU(androidx.compose.ui.text.style.LineHeightStyle.Trim.Companion p0) {
      try {
         return (int) mh(131, false, "androidx.compose.ui.text.style.LineHeightStyle$Trim$Companion", "getLastLineBottom-EVpEnUU", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.TextStyle#getTextAlign-e0LSkKk()I}. */
   public static int TextStyle_getTextAlign_e0LSkKk(androidx.compose.ui.text.TextStyle p0) {
      try {
         return (int) mh(132, false, "androidx.compose.ui.text.TextStyle", "getTextAlign-e0LSkKk", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.TextAlign$Companion#getJustify-e0LSkKk()I}. */
   public static int TextAlign$Companion_getJustify_e0LSkKk(androidx.compose.ui.text.style.TextAlign.Companion p0) {
      try {
         return (int) mh(133, false, "androidx.compose.ui.text.style.TextAlign$Companion", "getJustify-e0LSkKk", "()I").invoke(p0);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.text.style.TextAlign#equals-impl0(II)Z}. */
   public static boolean TextAlign_equals_impl0(int p0, int p1) {
      try {
         return (boolean) mh(134, true, "androidx.compose.ui.text.style.TextAlign", "equals-impl0", "(II)Z").invoke(p0, p1);
      } catch (Throwable t) {
         throw KotlinReflectBridge.rethrow(t);
      }
   }

}
