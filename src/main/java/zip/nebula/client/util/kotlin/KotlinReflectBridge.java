package zip.nebula.client.util.kotlin;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Auto-generated MethodHandle bridge for external Kotlin/Compose inline-class methods ('-'),
 * external ACC_SYNTHETIC methods (*$default, access$*), and typed SAM lambda anchors.
 */
public final class KotlinReflectBridge {
   private static final MethodHandles.Lookup LOOKUP = MethodHandles.publicLookup();
   private static final ClassLoader LOADER = KotlinReflectBridge.class.getClassLoader();

   private KotlinReflectBridge() {}

   static MethodHandle bindStatic(String owner, String name, String desc) {
      try {
         Class<?> cls = Class.forName(owner, false, LOADER);
         MethodType mt = MethodType.fromMethodDescriptorString(desc, LOADER);
         return LOOKUP.findStatic(cls, name, mt);
      } catch (Throwable t) {
         throw new ExceptionInInitializerError(t);
      }
   }

   static MethodHandle bindVirtual(String owner, String name, String desc) {
      try {
         Class<?> cls = Class.forName(owner, false, LOADER);
         MethodType mt = MethodType.fromMethodDescriptorString(desc, LOADER);
         return LOOKUP.findVirtual(cls, name, mt);
      } catch (Throwable t) {
         throw new ExceptionInInitializerError(t);
      }
   }

   static Object invokeSpecialDynamic(String owner, String name, String desc, Object receiver, Object... args) {
      try {
         Class<?> ownerCls = Class.forName(owner, false, LOADER);
         MethodType mt = MethodType.fromMethodDescriptorString(desc, LOADER);
         Class<?> specialCaller = receiver.getClass();
         if (ownerCls.isInterface()) {
            outer:
            for (Class<?> c = receiver.getClass(); c != null; c = c.getSuperclass()) {
               for (Class<?> iface : c.getInterfaces()) {
                  if (iface == ownerCls) {
                     specialCaller = c;
                     break outer;
                  }
               }
            }
         }
         MethodHandles.Lookup priv = MethodHandles.privateLookupIn(specialCaller, MethodHandles.lookup());
         MethodHandle mh = priv.findSpecial(ownerCls, name, mt, specialCaller);
         Object[] full = new Object[args.length + 1];
         full[0] = receiver;
         System.arraycopy(args, 0, full, 1, args.length);
         return mh.invokeWithArguments(full);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   static RuntimeException rethrow(Throwable t) {
      if (t instanceof RuntimeException re) return re;
      if (t instanceof Error err) throw err;
      return new RuntimeException(t);
   }

   private static MethodHandle resolveUnboxHandle(Class<?> cls, Class<?> targetPrimitive, String fallbackName) {
      try {
         java.lang.reflect.Method m;
         try {
            m = cls.getMethod("unbox-impl");
         } catch (NoSuchMethodException e) {
            m = cls.getDeclaredMethod("unbox-impl");
            m.setAccessible(true);
         }
         MethodHandle mh = MethodHandles.lookup().unreflect(m);
         MethodType targetType = MethodType.methodType(targetPrimitive, Object.class);
         if (mh.type().returnType().isPrimitive()) {
            try {
               return mh.asType(targetType);
            } catch (java.lang.invoke.WrongMethodTypeException ignored) {
               // Narrowing primitive conversion via boxed Number fallback
            }
         }
         MethodHandle boxed = mh.asType(MethodType.methodType(Object.class, Object.class));
         MethodHandle fallback = MethodHandles.lookup().findStatic(KotlinReflectBridge.class, fallbackName, targetType);
         return MethodHandles.filterReturnValue(boxed, fallback);
      } catch (Throwable t) {
         return null;
      }
   }

   private static final ClassValue<MethodHandle> UNBOX_LONG = new ClassValue<>() {
      @Override
      protected MethodHandle computeValue(Class<?> type) {
         return resolveUnboxHandle(type, long.class, "unboxLong");
      }
   };

   private static final ClassValue<MethodHandle> UNBOX_FLOAT = new ClassValue<>() {
      @Override
      protected MethodHandle computeValue(Class<?> type) {
         return resolveUnboxHandle(type, float.class, "unboxFloat");
      }
   };

   private static final ClassValue<MethodHandle> UNBOX_INT = new ClassValue<>() {
      @Override
      protected MethodHandle computeValue(Class<?> type) {
         return resolveUnboxHandle(type, int.class, "unboxInt");
      }
   };

   private static final ClassValue<MethodHandle> UNBOX_DOUBLE = new ClassValue<>() {
      @Override
      protected MethodHandle computeValue(Class<?> type) {
         return resolveUnboxHandle(type, double.class, "unboxDouble");
      }
   };

   /** Unboxes a {@link Number} or Kotlin {@code @JvmInline value class} (via {@code unbox-impl()}) to {@code long}. */
   public static long unboxLong(Object value) {
      if (value instanceof Number n) return n.longValue();
      if (value == null) throw new NullPointerException("Cannot unbox null to long");
      MethodHandle mh = UNBOX_LONG.get(value.getClass());
      if (mh != null) {
         try {
            return (long) mh.invokeExact(value);
         } catch (Throwable t) {
            throw rethrow(t);
         }
      }
      throw new ClassCastException("Cannot unbox " + value.getClass().getName() + " to long");
   }

   /** Unboxes a {@link Number} or Kotlin {@code @JvmInline value class} (via {@code unbox-impl()}) to {@code float}. */
   public static float unboxFloat(Object value) {
      if (value instanceof Number n) return n.floatValue();
      if (value == null) throw new NullPointerException("Cannot unbox null to float");
      MethodHandle mh = UNBOX_FLOAT.get(value.getClass());
      if (mh != null) {
         try {
            return (float) mh.invokeExact(value);
         } catch (Throwable t) {
            throw rethrow(t);
         }
      }
      throw new ClassCastException("Cannot unbox " + value.getClass().getName() + " to float");
   }

   /** Unboxes a {@link Number} or Kotlin {@code @JvmInline value class} (via {@code unbox-impl()}) to {@code int}. */
   public static int unboxInt(Object value) {
      if (value instanceof Number n) return n.intValue();
      if (value == null) throw new NullPointerException("Cannot unbox null to int");
      MethodHandle mh = UNBOX_INT.get(value.getClass());
      if (mh != null) {
         try {
            return (int) mh.invokeExact(value);
         } catch (Throwable t) {
            throw rethrow(t);
         }
      }
      throw new ClassCastException("Cannot unbox " + value.getClass().getName() + " to int");
   }

   /** Unboxes a {@link Number} or Kotlin {@code @JvmInline value class} (via {@code unbox-impl()}) to {@code double}. */
   public static double unboxDouble(Object value) {
      if (value instanceof Number n) return n.doubleValue();
      if (value == null) throw new NullPointerException("Cannot unbox null to double");
      MethodHandle mh = UNBOX_DOUBLE.get(value.getClass());
      if (mh != null) {
         try {
            return (double) mh.invokeExact(value);
         } catch (Throwable t) {
            throw rethrow(t);
         }
      }
      throw new ClassCastException("Cannot unbox " + value.getClass().getName() + " to double");
   }

   @SuppressWarnings("unchecked")
   private static final java.util.concurrent.ConcurrentHashMap<String, MethodHandle> CTOR_CACHE = new java.util.concurrent.ConcurrentHashMap<>();

   @SuppressWarnings("unchecked")
   public static <T> T newSynthetic(Class<T> cls, String desc, Object... args) {
      try {
         String key = cls.getName() + desc;
         MethodHandle mh = CTOR_CACHE.computeIfAbsent(key, k -> {
            try {
               MethodType mt = MethodType.fromMethodDescriptorString(desc, LOADER);
               return LOOKUP.findConstructor(cls, mt);
            } catch (Throwable t) {
               return null;
            }
         });
         if (mh == null || !matchesArgs(mh.type(), args)) {
            mh = resolveMatchingConstructor(cls, args);
         }
         return (T) mh.invokeWithArguments(args);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   private static boolean matchesArgs(MethodType mt, Object[] args) {
      if (mt.parameterCount() != args.length) return false;
      for (int i = 0; i < args.length; i++) {
         Class<?> p = mt.parameterType(i);
         Object a = args[i];
         if (a == null) {
            if (p.isPrimitive()) return false;
         } else {
            Class<?> boxed = boxType(p);
            if (!boxed.isInstance(a)) return false;
         }
      }
      return true;
   }

   private static Class<?> boxType(Class<?> c) {
      if (!c.isPrimitive()) return c;
      if (c == int.class) return Integer.class;
      if (c == long.class) return Long.class;
      if (c == float.class) return Float.class;
      if (c == double.class) return Double.class;
      if (c == boolean.class) return Boolean.class;
      if (c == byte.class) return Byte.class;
      if (c == short.class) return Short.class;
      if (c == char.class) return Character.class;
      return c;
   }

   private static MethodHandle resolveMatchingConstructor(Class<?> cls, Object[] args) throws Throwable {
      StringBuilder sb = new StringBuilder(cls.getName()).append("#(");
      for (Object a : args) {
         sb.append(a == null ? "null" : a.getClass().getName()).append(',');
      }
      String key = sb.append(')').toString();
      MethodHandle cached = CTOR_CACHE.get(key);
      if (cached != null) return cached;
      for (java.lang.reflect.Constructor<?> ctor : cls.getDeclaredConstructors()) {
         Class<?>[] pts = ctor.getParameterTypes();
         if (pts.length != args.length) continue;
         boolean ok = true;
         for (int i = 0; i < pts.length; i++) {
            Object a = args[i];
            if (a == null) {
               if (pts[i].isPrimitive()) { ok = false; break; }
            } else if (!boxType(pts[i]).isInstance(a)) {
               ok = false; break;
            }
         }
         if (ok) {
            ctor.setAccessible(true);
            MethodHandle mh = MethodHandles.lookup().unreflectConstructor(ctor);
            CTOR_CACHE.putIfAbsent(key, mh);
            return mh;
         }
      }
      throw new NoSuchMethodException("No matching synthetic constructor on " + cls.getName() + " for " + key);
   }

   private static final MethodHandle[] HANDLES = new MethodHandle[80];

   private static MethodHandle mh(int idx, boolean isStatic, String owner, String name, String desc) {
      MethodHandle h = HANDLES[idx];
      if (h != null) return h;
      h = isStatic ? bindStatic(owner, name, desc) : bindVirtual(owner, name, desc);
      HANDLES[idx] = h;
      return h;
   }

   /** Bridges {@code kotlin.text.StringsKt#startsWith$default(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z}. */
   public static boolean StringsKt_startsWith$default(java.lang.String p0, java.lang.String p1, boolean p2, int p3, java.lang.Object p4) {
      try {
         return (boolean) mh(0, true, "kotlin.text.StringsKt", "startsWith$default", "(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code io.ktor.serialization.kotlinx.json.JsonSupportKt#json$default(Lio/ktor/serialization/Configuration;Lkotlinx/serialization/json/Json;Lio/ktor/http/ContentType;ILjava/lang/Object;)V}. */
   public static void JsonSupportKt_json$default(io.ktor.serialization.Configuration p0, kotlinx.serialization.json.Json p1, io.ktor.http.ContentType p2, int p3, java.lang.Object p4) {
      try {
         mh(1, true, "io.ktor.serialization.kotlinx.json.JsonSupportKt", "json$default", "(Lio/ktor/serialization/Configuration;Lkotlinx/serialization/json/Json;Lio/ktor/http/ContentType;ILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.StringsKt#replace$default(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Ljava/lang/String;}. */
   public static java.lang.String StringsKt_replace$default(java.lang.String p0, java.lang.String p1, java.lang.String p2, boolean p3, int p4, java.lang.Object p5) {
      try {
         return (java.lang.String) mh(2, true, "kotlin.text.StringsKt", "replace$default", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Ljava/lang/String;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#toLong-impl(JLkotlin/time/DurationUnit;)J}. */
   public static long Duration_toLong_impl(long p0, kotlin.time.DurationUnit p1) {
      try {
         return (long) mh(3, true, "kotlin.time.Duration", "toLong-impl", "(JLkotlin/time/DurationUnit;)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.collections.ArraysKt#joinToString$default([BLjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String;}. */
   public static java.lang.String ArraysKt_joinToString$default(byte[] p0, java.lang.CharSequence p1, java.lang.CharSequence p2, java.lang.CharSequence p3, int p4, java.lang.CharSequence p5, kotlin.jvm.functions.Function1 p6, int p7, java.lang.Object p8) {
      try {
         return (java.lang.String) mh(4, true, "kotlin.collections.ArraysKt", "joinToString$default", "([BLjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code io.ktor.client.HttpClientConfig#install$default(Lio/ktor/client/HttpClientConfig;Lio/ktor/client/plugins/HttpClientPlugin;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)V}. */
   public static void HttpClientConfig_install$default(io.ktor.client.HttpClientConfig p0, io.ktor.client.plugins.HttpClientPlugin p1, kotlin.jvm.functions.Function1 p2, int p3, java.lang.Object p4) {
      try {
         mh(5, true, "io.ktor.client.HttpClientConfig", "install$default", "(Lio/ktor/client/HttpClientConfig;Lio/ktor/client/plugins/HttpClientPlugin;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.HexExtensionsKt#toHexString$default(ILkotlin/text/HexFormat;ILjava/lang/Object;)Ljava/lang/String;}. */
   public static java.lang.String HexExtensionsKt_toHexString$default(int p0, kotlin.text.HexFormat p1, int p2, java.lang.Object p3) {
      try {
         return (java.lang.String) mh(6, true, "kotlin.text.HexExtensionsKt", "toHexString$default", "(ILkotlin/text/HexFormat;ILjava/lang/Object;)Ljava/lang/String;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.Result#unbox-impl()Ljava/lang/Object;}. */
   public static java.lang.Object Result_unbox_impl(kotlin.Result p0) {
      try {
         return (java.lang.Object) mh(7, false, "kotlin.Result", "unbox-impl", "()Ljava/lang/Object;").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.Result#isSuccess-impl(Ljava/lang/Object;)Z}. */
   public static boolean Result_isSuccess_impl(java.lang.Object p0) {
      try {
         return (boolean) mh(8, true, "kotlin.Result", "isSuccess-impl", "(Ljava/lang/Object;)Z").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.Result#exceptionOrNull-impl(Ljava/lang/Object;)Ljava/lang/Throwable;}. */
   public static java.lang.Throwable Result_exceptionOrNull_impl(java.lang.Object p0) {
      try {
         return (java.lang.Throwable) mh(9, true, "kotlin.Result", "exceptionOrNull-impl", "(Ljava/lang/Object;)Ljava/lang/Throwable;").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.BuildersKt#launch$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;}. */
   public static kotlinx.coroutines.Job BuildersKt_launch$default(kotlinx.coroutines.CoroutineScope p0, kotlin.coroutines.CoroutineContext p1, kotlinx.coroutines.CoroutineStart p2, kotlin.jvm.functions.Function2 p3, int p4, java.lang.Object p5) {
      try {
         return (kotlinx.coroutines.Job) mh(10, true, "kotlinx.coroutines.BuildersKt", "launch$default", "(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Job;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Instant#minus-LRDsOJo(J)Lkotlin/time/Instant;}. */
   public static kotlin.time.Instant Instant_minus_LRDsOJo(kotlin.time.Instant p0, long p1) {
      try {
         return (kotlin.time.Instant) mh(11, false, "kotlin.time.Instant", "minus-LRDsOJo", "(J)Lkotlin/time/Instant;").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.sequences.SequencesKt#joinToString$default(Lkotlin/sequences/Sequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String;}. */
   public static java.lang.String SequencesKt_joinToString$default(kotlin.sequences.Sequence p0, java.lang.CharSequence p1, java.lang.CharSequence p2, java.lang.CharSequence p3, int p4, java.lang.CharSequence p5, kotlin.jvm.functions.Function1 p6, int p7, java.lang.Object p8) {
      try {
         return (java.lang.String) mh(12, true, "kotlin.sequences.SequencesKt", "joinToString$default", "(Lkotlin/sequences/Sequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.Result#constructor-impl(Ljava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object Result_constructor_impl(java.lang.Object p0) {
      try {
         return (java.lang.Object) mh(13, true, "kotlin.Result", "constructor-impl", "(Ljava/lang/Object;)Ljava/lang/Object;").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.collections.ArraysKt#fill$default([Ljava/lang/Object;Ljava/lang/Object;IIILjava/lang/Object;)V}. */
   public static void ArraysKt_fill$default(java.lang.Object[] p0, java.lang.Object p1, int p2, int p3, int p4, java.lang.Object p5) {
      try {
         mh(14, true, "kotlin.collections.ArraysKt", "fill$default", "([Ljava/lang/Object;Ljava/lang/Object;IIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.node.PointerInputModifierNode#getTouchBoundsExpansion-RZrCHBk()J}. */
   public static long super_PointerInputModifierNode_getTouchBoundsExpansion_RZrCHBk(androidx.compose.ui.node.PointerInputModifierNode p0) {
      return (Long) invokeSpecialDynamic("androidx.compose.ui.node.PointerInputModifierNode", "getTouchBoundsExpansion-RZrCHBk", "()J", p0);
   }

   /** Bridges {@code kotlin.collections.ArraysKt#copyInto$default([I[IIIIILjava/lang/Object;)[I}. */
   public static int[] ArraysKt_copyInto$default(int[] p0, int[] p1, int p2, int p3, int p4, int p5, java.lang.Object p6) {
      try {
         return (int[]) mh(15, true, "kotlin.collections.ArraysKt", "copyInto$default", "([I[IIIIILjava/lang/Object;)[I").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.collections.ArraysKt#fill$default([IIIIILjava/lang/Object;)V}. */
   public static void ArraysKt_fill$default_2(int[] p0, int p1, int p2, int p3, int p4, java.lang.Object p5) {
      try {
         mh(16, true, "kotlin.collections.ArraysKt", "fill$default", "([IIIIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.Regex#find$default(Lkotlin/text/Regex;Ljava/lang/CharSequence;IILjava/lang/Object;)Lkotlin/text/MatchResult;}. */
   public static kotlin.text.MatchResult Regex_find$default(kotlin.text.Regex p0, java.lang.CharSequence p1, int p2, int p3, java.lang.Object p4) {
      try {
         return (kotlin.text.MatchResult) mh(17, true, "kotlin.text.Regex", "find$default", "(Lkotlin/text/Regex;Ljava/lang/CharSequence;IILjava/lang/Object;)Lkotlin/text/MatchResult;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.StringsKt#substringBefore$default(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILjava/lang/Object;)Ljava/lang/String;}. */
   public static java.lang.String StringsKt_substringBefore$default(java.lang.String p0, java.lang.String p1, java.lang.String p2, int p3, java.lang.Object p4) {
      try {
         return (java.lang.String) mh(18, true, "kotlin.text.StringsKt", "substringBefore$default", "(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ILjava/lang/Object;)Ljava/lang/String;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.StringsKt#split$default(Ljava/lang/CharSequence;[CZIILjava/lang/Object;)Ljava/util/List;}. */
   public static java.util.List StringsKt_split$default_2(java.lang.CharSequence p0, char[] p1, boolean p2, int p3, int p4, java.lang.Object p5) {
      try {
         return (java.util.List) mh(19, true, "kotlin.text.StringsKt", "split$default", "(Ljava/lang/CharSequence;[CZIILjava/lang/Object;)Ljava/util/List;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.StringsKt#substringBefore$default(Ljava/lang/String;CLjava/lang/String;ILjava/lang/Object;)Ljava/lang/String;}. */
   public static java.lang.String StringsKt_substringBefore$default_2(java.lang.String p0, char p1, java.lang.String p2, int p3, java.lang.Object p4) {
      try {
         return (java.lang.String) mh(20, true, "kotlin.text.StringsKt", "substringBefore$default", "(Ljava/lang/String;CLjava/lang/String;ILjava/lang/Object;)Ljava/lang/String;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.BuildersKt#runBlockingK$default(Lkotlin/coroutines/CoroutineContext;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object BuildersKt_runBlockingK$default(kotlin.coroutines.CoroutineContext p0, kotlin.jvm.functions.Function2 p1, int p2, java.lang.Object p3) {
      try {
         return (java.lang.Object) mh(21, true, "kotlinx.coroutines.BuildersKt", "runBlockingK$default", "(Lkotlin/coroutines/CoroutineContext;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code io.ktor.client.statement.HttpResponseKt#bodyAsText$default(Lio/ktor/client/statement/HttpResponse;Ljava/nio/charset/Charset;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object HttpResponseKt_bodyAsText$default(io.ktor.client.statement.HttpResponse p0, java.nio.charset.Charset p1, kotlin.coroutines.Continuation p2, int p3, java.lang.Object p4) {
      try {
         return (java.lang.Object) mh(22, true, "io.ktor.client.statement.HttpResponseKt", "bodyAsText$default", "(Lio/ktor/client/statement/HttpResponse;Ljava/nio/charset/Charset;Lkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.BuildersKt#async$default(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Deferred;}. */
   public static kotlinx.coroutines.Deferred BuildersKt_async$default(kotlinx.coroutines.CoroutineScope p0, kotlin.coroutines.CoroutineContext p1, kotlinx.coroutines.CoroutineStart p2, kotlin.jvm.functions.Function2 p3, int p4, java.lang.Object p5) {
      try {
         return (kotlinx.coroutines.Deferred) mh(23, true, "kotlinx.coroutines.BuildersKt", "async$default", "(Lkotlinx/coroutines/CoroutineScope;Lkotlin/coroutines/CoroutineContext;Lkotlinx/coroutines/CoroutineStart;Lkotlin/jvm/functions/Function2;ILjava/lang/Object;)Lkotlinx/coroutines/Deferred;").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.StringsKt#equals$default(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z}. */
   public static boolean StringsKt_equals$default(java.lang.String p0, java.lang.String p1, boolean p2, int p3, java.lang.Object p4) {
      try {
         return (boolean) mh(24, true, "kotlin.text.StringsKt", "equals$default", "(Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.DelayKt#delay-VtjQ1oo(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;}. */
   public static java.lang.Object DelayKt_delay_VtjQ1oo(long p0, kotlin.coroutines.Continuation p1) {
      try {
         return (java.lang.Object) mh(25, true, "kotlinx.coroutines.DelayKt", "delay-VtjQ1oo", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.io.FilesKt#readLines$default(Ljava/io/File;Ljava/nio/charset/Charset;ILjava/lang/Object;)Ljava/util/List;}. */
   public static java.util.List FilesKt_readLines$default(java.io.File p0, java.nio.charset.Charset p1, int p2, java.lang.Object p3) {
      try {
         return (java.util.List) mh(26, true, "kotlin.io.FilesKt", "readLines$default", "(Ljava/io/File;Ljava/nio/charset/Charset;ILjava/lang/Object;)Ljava/util/List;").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.serialization.json.JsonObject#get(Ljava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object JsonObject_get(kotlinx.serialization.json.JsonObject p0, java.lang.Object p1) {
      try {
         return (java.lang.Object) mh(27, false, "kotlinx.serialization.json.JsonObject", "get", "(Ljava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#unaryMinus-UwyO8pc(J)J}. */
   public static long Duration_unaryMinus_UwyO8pc(long p0) {
      try {
         return (long) mh(28, true, "kotlin.time.Duration", "unaryMinus-UwyO8pc", "(J)J").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.collections.ArraysKt#joinToString$default([Ljava/lang/Object;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String;}. */
   public static java.lang.String ArraysKt_joinToString$default_2(java.lang.Object[] p0, java.lang.CharSequence p1, java.lang.CharSequence p2, java.lang.CharSequence p3, int p4, java.lang.CharSequence p5, kotlin.jvm.functions.Function1 p6, int p7, java.lang.Object p8) {
      try {
         return (java.lang.String) mh(29, true, "kotlin.collections.ArraysKt", "joinToString$default", "([Ljava/lang/Object;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#getInWholeMinutes-impl(J)J}. */
   public static long Duration_getInWholeMinutes_impl(long p0) {
      try {
         return (long) mh(30, true, "kotlin.time.Duration", "getInWholeMinutes-impl", "(J)J").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#isPositive-impl(J)Z}. */
   public static boolean Duration_isPositive_impl(long p0) {
      try {
         return (boolean) mh(31, true, "kotlin.time.Duration", "isPositive-impl", "(J)Z").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.TimeSource$Monotonic$ValueTimeMark#plus-LRDsOJo(JJ)J}. */
   public static long TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(long p0, long p1) {
      try {
         return (long) mh(32, true, "kotlin.time.TimeSource$Monotonic$ValueTimeMark", "plus-LRDsOJo", "(JJ)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.TimeSource$Monotonic$ValueTimeMark#minus-LRDsOJo(JJ)J}. */
   public static long TimeSource$Monotonic$ValueTimeMark_minus_LRDsOJo(long p0, long p1) {
      try {
         return (long) mh(33, true, "kotlin.time.TimeSource$Monotonic$ValueTimeMark", "minus-LRDsOJo", "(JJ)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#times-UwyO8pc(JD)J}. */
   public static long Duration_times_UwyO8pc(long p0, double p1) {
      try {
         return (long) mh(34, true, "kotlin.time.Duration", "times-UwyO8pc", "(JD)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.collections.ArraysKt#fill$default([JJIIILjava/lang/Object;)V}. */
   public static void ArraysKt_fill$default_3(long[] p0, long p1, int p2, int p3, int p4, java.lang.Object p5) {
      try {
         mh(35, true, "kotlin.collections.ArraysKt", "fill$default", "([JJIIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.collections.ArraysKt#joinToString$default([ILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String;}. */
   public static java.lang.String ArraysKt_joinToString$default_3(int[] p0, java.lang.CharSequence p1, java.lang.CharSequence p2, java.lang.CharSequence p3, int p4, java.lang.CharSequence p5, kotlin.jvm.functions.Function1 p6, int p7, java.lang.Object p8) {
      try {
         return (java.lang.String) mh(36, true, "kotlin.collections.ArraysKt", "joinToString$default", "([ILjava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String;").invoke(p0, p1, p2, p3, p4, p5, p6, p7, p8);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code io.ktor.client.request.forms.FormBuilder#append$default(Lio/ktor/client/request/forms/FormBuilder;Ljava/lang/String;Ljava/lang/String;Lio/ktor/http/Headers;ILjava/lang/Object;)V}. */
   public static void FormBuilder_append$default(io.ktor.client.request.forms.FormBuilder p0, java.lang.String p1, java.lang.String p2, io.ktor.http.Headers p3, int p4, java.lang.Object p5) {
      try {
         mh(37, true, "io.ktor.client.request.forms.FormBuilder", "append$default", "(Lio/ktor/client/request/forms/FormBuilder;Ljava/lang/String;Ljava/lang/String;Lio/ktor/http/Headers;ILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#getInWholeNanoseconds-impl(J)J}. */
   public static long Duration_getInWholeNanoseconds_impl(long p0) {
      try {
         return (long) mh(38, true, "kotlin.time.Duration", "getInWholeNanoseconds-impl", "(J)J").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration$Companion#parseOrNull-FghU774(Ljava/lang/String;)Lkotlin/time/Duration;}. */
   public static kotlin.time.Duration Duration$Companion_parseOrNull_FghU774(kotlin.time.Duration.Companion p0, java.lang.String p1) {
      try {
         return (kotlin.time.Duration) mh(39, false, "kotlin.time.Duration$Companion", "parseOrNull-FghU774", "(Ljava/lang/String;)Lkotlin/time/Duration;").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.CompletableDeferredKt#CompletableDeferred$default(Lkotlinx/coroutines/Job;ILjava/lang/Object;)Lkotlinx/coroutines/CompletableDeferred;}. */
   public static kotlinx.coroutines.CompletableDeferred CompletableDeferredKt_CompletableDeferred$default(kotlinx.coroutines.Job p0, int p1, java.lang.Object p2) {
      try {
         return (kotlinx.coroutines.CompletableDeferred) mh(40, true, "kotlinx.coroutines.CompletableDeferredKt", "CompletableDeferred$default", "(Lkotlinx/coroutines/Job;ILjava/lang/Object;)Lkotlinx/coroutines/CompletableDeferred;").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.StringsKt#indexOf$default(Ljava/lang/CharSequence;CIZILjava/lang/Object;)I}. */
   public static int StringsKt_indexOf$default(java.lang.CharSequence p0, char p1, int p2, boolean p3, int p4, java.lang.Object p5) {
      try {
         return (int) mh(41, true, "kotlin.text.StringsKt", "indexOf$default", "(Ljava/lang/CharSequence;CIZILjava/lang/Object;)I").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#times-UwyO8pc(JI)J}. */
   public static long Duration_times_UwyO8pc_2(long p0, int p1) {
      try {
         return (long) mh(42, true, "kotlin.time.Duration", "times-UwyO8pc", "(JI)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.TimeoutKt#withTimeout-KLykuaI(JLkotlin/jvm/functions/Function2;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;}. */
   public static java.lang.Object TimeoutKt_withTimeout_KLykuaI(long p0, kotlin.jvm.functions.Function2 p1, kotlin.coroutines.Continuation p2) {
      try {
         return (java.lang.Object) mh(43, true, "kotlinx.coroutines.TimeoutKt", "withTimeout-KLykuaI", "(JLkotlin/jvm/functions/Function2;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.StringsKt#indexOf$default(Ljava/lang/CharSequence;Ljava/lang/String;IZILjava/lang/Object;)I}. */
   public static int StringsKt_indexOf$default_2(java.lang.CharSequence p0, java.lang.String p1, int p2, boolean p3, int p4, java.lang.Object p5) {
      try {
         return (int) mh(44, true, "kotlin.text.StringsKt", "indexOf$default", "(Ljava/lang/CharSequence;Ljava/lang/String;IZILjava/lang/Object;)I").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.platform.PlatformContext#convertLocalToScreenPosition-MK-Hz9U(J)J}. */
   public static long super_PlatformContext_convertLocalToScreenPosition_MK_Hz9U(androidx.compose.ui.platform.PlatformContext p0, long p1) {
      return (Long) invokeSpecialDynamic("androidx.compose.ui.platform.PlatformContext", "convertLocalToScreenPosition-MK-Hz9U", "(J)J", p0, p1);
   }

   /** Bridges {@code androidx.compose.ui.platform.PlatformContext#convertLocalToWindowPosition-MK-Hz9U(J)J}. */
   public static long super_PlatformContext_convertLocalToWindowPosition_MK_Hz9U(androidx.compose.ui.platform.PlatformContext p0, long p1) {
      return (Long) invokeSpecialDynamic("androidx.compose.ui.platform.PlatformContext", "convertLocalToWindowPosition-MK-Hz9U", "(J)J", p0, p1);
   }

   /** Bridges {@code androidx.compose.ui.platform.PlatformContext#convertScreenToLocalPosition-MK-Hz9U(J)J}. */
   public static long super_PlatformContext_convertScreenToLocalPosition_MK_Hz9U(androidx.compose.ui.platform.PlatformContext p0, long p1) {
      return (Long) invokeSpecialDynamic("androidx.compose.ui.platform.PlatformContext", "convertScreenToLocalPosition-MK-Hz9U", "(J)J", p0, p1);
   }

   /** Bridges {@code androidx.compose.ui.platform.PlatformContext#convertWindowToLocalPosition-MK-Hz9U(J)J}. */
   public static long super_PlatformContext_convertWindowToLocalPosition_MK_Hz9U(androidx.compose.ui.platform.PlatformContext p0, long p1) {
      return (Long) invokeSpecialDynamic("androidx.compose.ui.platform.PlatformContext", "convertWindowToLocalPosition-MK-Hz9U", "(J)J", p0, p1);
   }

   /** Bridges {@code kotlinx.coroutines.CoroutineDispatcher#limitedParallelism$default(Lkotlinx/coroutines/CoroutineDispatcher;ILjava/lang/String;ILjava/lang/Object;)Lkotlinx/coroutines/CoroutineDispatcher;}. */
   public static kotlinx.coroutines.CoroutineDispatcher CoroutineDispatcher_limitedParallelism$default(kotlinx.coroutines.CoroutineDispatcher p0, int p1, java.lang.String p2, int p3, java.lang.Object p4) {
      try {
         return (kotlinx.coroutines.CoroutineDispatcher) mh(45, true, "kotlinx.coroutines.CoroutineDispatcher", "limitedParallelism$default", "(Lkotlinx/coroutines/CoroutineDispatcher;ILjava/lang/String;ILjava/lang/Object;)Lkotlinx/coroutines/CoroutineDispatcher;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.concurrent.ThreadsKt#thread$default(ZZLjava/lang/ClassLoader;Ljava/lang/String;ILkotlin/jvm/functions/Function0;ILjava/lang/Object;)Ljava/lang/Thread;}. */
   public static java.lang.Thread ThreadsKt_thread$default(boolean p0, boolean p1, java.lang.ClassLoader p2, java.lang.String p3, int p4, kotlin.jvm.functions.Function0 p5, int p6, java.lang.Object p7) {
      try {
         return (java.lang.Thread) mh(46, true, "kotlin.concurrent.ThreadsKt", "thread$default", "(ZZLjava/lang/ClassLoader;Ljava/lang/String;ILkotlin/jvm/functions/Function0;ILjava/lang/Object;)Ljava/lang/Thread;").invoke(p0, p1, p2, p3, p4, p5, p6, p7);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.serialization.descriptors.SerialDescriptorsKt#buildClassSerialDescriptor$default(Ljava/lang/String;[Lkotlinx/serialization/descriptors/SerialDescriptor;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Lkotlinx/serialization/descriptors/SerialDescriptor;}. */
   public static kotlinx.serialization.descriptors.SerialDescriptor SerialDescriptorsKt_buildClassSerialDescriptor$default(java.lang.String p0, kotlinx.serialization.descriptors.SerialDescriptor[] p1, kotlin.jvm.functions.Function1 p2, int p3, java.lang.Object p4) {
      try {
         return (kotlinx.serialization.descriptors.SerialDescriptor) mh(47, true, "kotlinx.serialization.descriptors.SerialDescriptorsKt", "buildClassSerialDescriptor$default", "(Ljava/lang/String;[Lkotlinx/serialization/descriptors/SerialDescriptor;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Lkotlinx/serialization/descriptors/SerialDescriptor;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.StringsKt#startsWith$default(Ljava/lang/CharSequence;CZILjava/lang/Object;)Z}. */
   public static boolean StringsKt_startsWith$default_2(java.lang.CharSequence p0, char p1, boolean p2, int p3, java.lang.Object p4) {
      try {
         return (boolean) mh(48, true, "kotlin.text.StringsKt", "startsWith$default", "(Ljava/lang/CharSequence;CZILjava/lang/Object;)Z").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.Regex#findAll$default(Lkotlin/text/Regex;Ljava/lang/CharSequence;IILjava/lang/Object;)Lkotlin/sequences/Sequence;}. */
   public static kotlin.sequences.Sequence Regex_findAll$default(kotlin.text.Regex p0, java.lang.CharSequence p1, int p2, int p3, java.lang.Object p4) {
      try {
         return (kotlin.sequences.Sequence) mh(49, true, "kotlin.text.Regex", "findAll$default", "(Lkotlin/text/Regex;Ljava/lang/CharSequence;IILjava/lang/Object;)Lkotlin/sequences/Sequence;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#toString-impl(JLkotlin/time/DurationUnit;I)Ljava/lang/String;}. */
   public static java.lang.String Duration_toString_impl_2(long p0, kotlin.time.DurationUnit p1, int p2) {
      try {
         return (java.lang.String) mh(50, true, "kotlin.time.Duration", "toString-impl", "(JLkotlin/time/DurationUnit;I)Ljava/lang/String;").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.platform.WindowInfo#getContainerDpSize-MYxV2XQ()J}. */
   public static long super_WindowInfo_getContainerDpSize_MYxV2XQ(androidx.compose.ui.platform.WindowInfo p0) {
      return (Long) invokeSpecialDynamic("androidx.compose.ui.platform.WindowInfo", "getContainerDpSize-MYxV2XQ", "()J", p0);
   }

   /** Bridges {@code kotlin.text.StringsKt#substringAfterLast$default(Ljava/lang/String;CLjava/lang/String;ILjava/lang/Object;)Ljava/lang/String;}. */
   public static java.lang.String StringsKt_substringAfterLast$default_2(java.lang.String p0, char p1, java.lang.String p2, int p3, java.lang.Object p4) {
      try {
         return (java.lang.String) mh(51, true, "kotlin.text.StringsKt", "substringAfterLast$default", "(Ljava/lang/String;CLjava/lang/String;ILjava/lang/Object;)Ljava/lang/String;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#hashCode-impl(J)I}. */
   public static int Duration_hashCode_impl(long p0) {
      try {
         return (int) mh(52, true, "kotlin.time.Duration", "hashCode-impl", "(J)I").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.io.FilesKt#appendText$default(Ljava/io/File;Ljava/lang/String;Ljava/nio/charset/Charset;ILjava/lang/Object;)V}. */
   public static void FilesKt_appendText$default(java.io.File p0, java.lang.String p1, java.nio.charset.Charset p2, int p3, java.lang.Object p4) {
      try {
         mh(53, true, "kotlin.io.FilesKt", "appendText$default", "(Ljava/io/File;Ljava/lang/String;Ljava/nio/charset/Charset;ILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.collections.ArraysKt#fill$default([DDIIILjava/lang/Object;)V}. */
   public static void ArraysKt_fill$default_5(double[] p0, double p1, int p2, int p3, int p4, java.lang.Object p5) {
      try {
         mh(54, true, "kotlin.collections.ArraysKt", "fill$default", "([DDIIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.collections.ArraysKt#fill$default([ZZIIILjava/lang/Object;)V}. */
   public static void ArraysKt_fill$default_6(boolean[] p0, boolean p1, int p2, int p3, int p4, java.lang.Object p5) {
      try {
         mh(55, true, "kotlin.collections.ArraysKt", "fill$default", "([ZZIIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#div-LRDsOJo(JJ)D}. */
   public static double Duration_div_LRDsOJo(long p0, long p1) {
      try {
         return (double) mh(56, true, "kotlin.time.Duration", "div-LRDsOJo", "(JJ)D").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.collections.ArraysKt#copyInto$default([F[FIIIILjava/lang/Object;)[F}. */
   public static float[] ArraysKt_copyInto$default_2(float[] p0, float[] p1, int p2, int p3, int p4, int p5, java.lang.Object p6) {
      try {
         return (float[]) mh(57, true, "kotlin.collections.ArraysKt", "copyInto$default", "([F[FIIIILjava/lang/Object;)[F").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#getAbsoluteValue-UwyO8pc(J)J}. */
   public static long Duration_getAbsoluteValue_UwyO8pc(long p0) {
      try {
         return (long) mh(58, true, "kotlin.time.Duration", "getAbsoluteValue-UwyO8pc", "(J)J").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.graphics.Canvas#clipRect-mtrdD-E(Landroidx/compose/ui/geometry/Rect;I)V}. */
   public static void super_Canvas_clipRect_mtrdD_E(androidx.compose.ui.graphics.Canvas p0, androidx.compose.ui.geometry.Rect p1, int p2) {
      invokeSpecialDynamic("androidx.compose.ui.graphics.Canvas", "clipRect-mtrdD-E", "(Landroidx/compose/ui/geometry/Rect;I)V", p0, p1, p2);
   }

   /** Bridges {@code kotlinx.coroutines.sync.MutexKt#Mutex$default(ZILjava/lang/Object;)Lkotlinx/coroutines/sync/Mutex;}. */
   public static kotlinx.coroutines.sync.Mutex MutexKt_Mutex$default(boolean p0, int p1, java.lang.Object p2) {
      try {
         return (kotlinx.coroutines.sync.Mutex) mh(59, true, "kotlinx.coroutines.sync.MutexKt", "Mutex$default", "(ZILjava/lang/Object;)Lkotlinx/coroutines/sync/Mutex;").invoke(p0, p1, p2);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code dev.cbyrne.kdiscordipc.KDiscordIPC#connect$default(Ldev/cbyrne/kdiscordipc/KDiscordIPC;ILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object KDiscordIPC_connect$default(dev.cbyrne.kdiscordipc.KDiscordIPC p0, int p1, kotlin.coroutines.Continuation p2, int p3, java.lang.Object p4) {
      try {
         return (java.lang.Object) mh(60, true, "dev.cbyrne.kdiscordipc.KDiscordIPC", "connect$default", "(Ldev/cbyrne/kdiscordipc/KDiscordIPC;ILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.collections.ArraysKt#fill$default([FFIIILjava/lang/Object;)V}. */
   public static void ArraysKt_fill$default_7(float[] p0, float p1, int p2, int p3, int p4, java.lang.Object p5) {
      try {
         mh(61, true, "kotlin.collections.ArraysKt", "fill$default", "([FFIIILjava/lang/Object;)V").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code io.netty.util.internal.shaded.org.jctools.queues.SpscLinkedQueue#poll()Ljava/lang/Object;}. */
   public static java.lang.Object SpscLinkedQueue_poll(io.netty.util.internal.shaded.org.jctools.queues.SpscLinkedQueue p0) {
      try {
         return (java.lang.Object) mh(62, false, "io.netty.util.internal.shaded.org.jctools.queues.SpscLinkedQueue", "poll", "()Ljava/lang/Object;").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.channels.SendChannel#close$default(Lkotlinx/coroutines/channels/SendChannel;Ljava/lang/Throwable;ILjava/lang/Object;)Z}. */
   public static boolean SendChannel_close$default(kotlinx.coroutines.channels.SendChannel p0, java.lang.Throwable p1, int p2, java.lang.Object p3) {
      try {
         return (boolean) mh(63, true, "kotlinx.coroutines.channels.SendChannel", "close$default", "(Lkotlinx/coroutines/channels/SendChannel;Ljava/lang/Throwable;ILjava/lang/Object;)Z").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.channels.ChannelKt#Channel$default(ILkotlinx/coroutines/channels/BufferOverflow;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Lkotlinx/coroutines/channels/Channel;}. */
   public static kotlinx.coroutines.channels.Channel ChannelKt_Channel$default(int p0, kotlinx.coroutines.channels.BufferOverflow p1, kotlin.jvm.functions.Function1 p2, int p3, java.lang.Object p4) {
      try {
         return (kotlinx.coroutines.channels.Channel) mh(64, true, "kotlinx.coroutines.channels.ChannelKt", "Channel$default", "(ILkotlinx/coroutines/channels/BufferOverflow;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Lkotlinx/coroutines/channels/Channel;").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.channels.ReceiveChannel#cancel$default(Lkotlinx/coroutines/channels/ReceiveChannel;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V}. */
   public static void ReceiveChannel_cancel$default(kotlinx.coroutines.channels.ReceiveChannel p0, java.util.concurrent.CancellationException p1, int p2, java.lang.Object p3) {
      try {
         mh(65, true, "kotlinx.coroutines.channels.ReceiveChannel", "cancel$default", "(Lkotlinx/coroutines/channels/ReceiveChannel;Ljava/util/concurrent/CancellationException;ILjava/lang/Object;)V").invoke(p0, p1, p2, p3);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.channels.Channel#tryReceive-PtdJZtk()Ljava/lang/Object;}. */
   public static java.lang.Object Channel_tryReceive_PtdJZtk(kotlinx.coroutines.channels.Channel p0) {
      try {
         return (java.lang.Object) mh(66, false, "kotlinx.coroutines.channels.Channel", "tryReceive-PtdJZtk", "()Ljava/lang/Object;").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.channels.ChannelResult#getOrNull-impl(Ljava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object ChannelResult_getOrNull_impl(java.lang.Object p0) {
      try {
         return (java.lang.Object) mh(67, true, "kotlinx.coroutines.channels.ChannelResult", "getOrNull-impl", "(Ljava/lang/Object;)Ljava/lang/Object;").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.channels.ChannelResult#isClosed-impl(Ljava/lang/Object;)Z}. */
   public static boolean ChannelResult_isClosed_impl(java.lang.Object p0) {
      try {
         return (boolean) mh(68, true, "kotlinx.coroutines.channels.ChannelResult", "isClosed-impl", "(Ljava/lang/Object;)Z").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.channels.ChannelResult#exceptionOrNull-impl(Ljava/lang/Object;)Ljava/lang/Throwable;}. */
   public static java.lang.Throwable ChannelResult_exceptionOrNull_impl(java.lang.Object p0) {
      try {
         return (java.lang.Throwable) mh(69, true, "kotlinx.coroutines.channels.ChannelResult", "exceptionOrNull-impl", "(Ljava/lang/Object;)Ljava/lang/Throwable;").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.StringsKt#lastIndexOf$default(Ljava/lang/CharSequence;Ljava/lang/String;IZILjava/lang/Object;)I}. */
   public static int StringsKt_lastIndexOf$default(java.lang.CharSequence p0, java.lang.String p1, int p2, boolean p3, int p4, java.lang.Object p5) {
      try {
         return (int) mh(70, true, "kotlin.text.StringsKt", "lastIndexOf$default", "(Ljava/lang/CharSequence;Ljava/lang/String;IZILjava/lang/Object;)I").invoke(p0, p1, p2, p3, p4, p5);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code io.ktor.utils.io.ByteReadChannelOperationsKt#readFully$default(Lio/ktor/utils/io/ByteReadChannel;[BIILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object ByteReadChannelOperationsKt_readFully$default(io.ktor.utils.io.ByteReadChannel p0, byte[] p1, int p2, int p3, kotlin.coroutines.Continuation p4, int p5, java.lang.Object p6) {
      try {
         return (java.lang.Object) mh(71, true, "io.ktor.utils.io.ByteReadChannelOperationsKt", "readFully$default", "(Lio/ktor/utils/io/ByteReadChannel;[BIILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code io.ktor.utils.io.ByteReadChannelOperationsKt#readAvailable$default(Lio/ktor/utils/io/ByteReadChannel;[BIILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object ByteReadChannelOperationsKt_readAvailable$default(io.ktor.utils.io.ByteReadChannel p0, byte[] p1, int p2, int p3, kotlin.coroutines.Continuation p4, int p5, java.lang.Object p6) {
      try {
         return (java.lang.Object) mh(72, true, "io.ktor.utils.io.ByteReadChannelOperationsKt", "readAvailable$default", "(Lio/ktor/utils/io/ByteReadChannel;[BIILkotlin/coroutines/Continuation;ILjava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1, p2, p3, p4, p5, p6);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.TimeSource$Monotonic$ValueTimeMark#minus-6eNON_k(JJ)J}. */
   public static long TimeSource$Monotonic$ValueTimeMark_minus_6eNON_k(long p0, long p1) {
      try {
         return (long) mh(73, true, "kotlin.time.TimeSource$Monotonic$ValueTimeMark", "minus-6eNON_k", "(JJ)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.StringsKt#startsWith$default(Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZILjava/lang/Object;)Z}. */
   public static boolean StringsKt_startsWith$default_3(java.lang.CharSequence p0, java.lang.CharSequence p1, boolean p2, int p3, java.lang.Object p4) {
      try {
         return (boolean) mh(74, true, "kotlin.text.StringsKt", "startsWith$default", "(Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZILjava/lang/Object;)Z").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#div-UwyO8pc(JI)J}. */
   public static long Duration_div_UwyO8pc(long p0, int p1) {
      try {
         return (long) mh(75, true, "kotlin.time.Duration", "div-UwyO8pc", "(JI)J").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.text.StringsKt#endsWith$default(Ljava/lang/CharSequence;CZILjava/lang/Object;)Z}. */
   public static boolean StringsKt_endsWith$default_2(java.lang.CharSequence p0, char p1, boolean p2, int p3, java.lang.Object p4) {
      try {
         return (boolean) mh(76, true, "kotlin.text.StringsKt", "endsWith$default", "(Ljava/lang/CharSequence;CZILjava/lang/Object;)Z").invoke(p0, p1, p2, p3, p4);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlin.time.Duration#toInt-impl(JLkotlin/time/DurationUnit;)I}. */
   public static int Duration_toInt_impl(long p0, kotlin.time.DurationUnit p1) {
      try {
         return (int) mh(77, true, "kotlin.time.Duration", "toInt-impl", "(JLkotlin/time/DurationUnit;)I").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code androidx.compose.ui.input.nestedscroll.NestedScrollConnection#onPreScroll-OzD1aCk(JI)J}. */
   public static long super_NestedScrollConnection_onPreScroll_OzD1aCk(androidx.compose.ui.input.nestedscroll.NestedScrollConnection p0, long p1, int p2) {
      return (Long) invokeSpecialDynamic("androidx.compose.ui.input.nestedscroll.NestedScrollConnection", "onPreScroll-OzD1aCk", "(JI)J", p0, p1, p2);
   }

   /** Bridges {@code androidx.compose.ui.input.nestedscroll.NestedScrollConnection#onPreFling-QWom1Mo(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;}. */
   public static java.lang.Object super_NestedScrollConnection_onPreFling_QWom1Mo(androidx.compose.ui.input.nestedscroll.NestedScrollConnection p0, long p1, kotlin.coroutines.Continuation p2) {
      return (java.lang.Object) invokeSpecialDynamic("androidx.compose.ui.input.nestedscroll.NestedScrollConnection", "onPreFling-QWom1Mo", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", p0, p1, p2);
   }

   /** Bridges {@code kotlin.time.Duration#getNanosecondsComponent-impl(J)I}. */
   public static int Duration_getNanosecondsComponent_impl(long p0) {
      try {
         return (int) mh(78, true, "kotlin.time.Duration", "getNanosecondsComponent-impl", "(J)I").invoke(p0);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

   /** Bridges {@code kotlinx.coroutines.channels.Channel#trySend-JP2dKIU(Ljava/lang/Object;)Ljava/lang/Object;}. */
   public static java.lang.Object Channel_trySend_JP2dKIU(kotlinx.coroutines.channels.Channel p0, java.lang.Object p1) {
      try {
         return (java.lang.Object) mh(79, false, "kotlinx.coroutines.channels.Channel", "trySend-JP2dKIU", "(Ljava/lang/Object;)Ljava/lang/Object;").invoke(p0, p1);
      } catch (Throwable t) {
         throw rethrow(t);
      }
   }

}
