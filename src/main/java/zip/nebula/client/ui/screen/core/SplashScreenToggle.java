package zip.nebula.client.ui.screen.core;

import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.properties.ReadOnlyProperty;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import zip.nebula.client.util.math.CooldownTimer;

public final class SplashScreenToggle {
   public static final SplashScreenToggle INSTANCE = new SplashScreenToggle();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final ReadOnlyProperty disableSplashDelegate = INSTANCE.createReadOnlyProperty("disableSplash", false);

   private ReadOnlyProperty createReadOnlyProperty(String str2, boolean flag) {
      return new SplashScreenToggle.FailedTo(str2, flag, ((kotlin.jvm.functions.Function1) str -> SplashScreenToggle.isText((java.lang.String) str)));
   }

   public final boolean getDisableSplash() {
      return (Boolean)disableSplashDelegate.getValue(this, DELEGATED_PROPERTIES[0]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(SplashScreenToggle.class, "disableSplash", "getDisableSplash()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final boolean isText(String str) {
      return StringsKt.equals(str, "true", true);
   }

   public static final class FailedTo implements ReadOnlyProperty {
      public final Object payload;
      public final Function1 transformCallback;
      public final String text;
      public final Lazy lazyValue;

      public static final Object resolveFailedTo(SplashScreenToggle.FailedTo failedTo) {
         String property = System.getProperty(failedTo.text);
         Object obj;
         if (property != null) {
            Object item;
            try {
               item = failedTo.transformCallback.invoke(property);
            } catch (Exception ex) {
               String text2 = failedTo.text;
               String message = ex.getMessage();
               String str = text2;
               throw new IllegalStateException("Failed to parse JVM argument '" + str + "' with value '" + property + "'. Cause: " + message, ex);
            }

            obj = item;
         } else {
            obj = failedTo.payload;
         }

         return obj;
      }

      public FailedTo(String str, Object payload2, Function1 transformCallback2) {
         this.payload = payload2;
         this.transformCallback = transformCallback2;
         this.text = "nebula." + str;
         this.lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) () -> SplashScreenToggle.FailedTo.resolveFailedTo(this)));
      }

      @Override
      public Object getValue(Object obj, KProperty kProperty) {
         return this.getState();
      }

      private Object getState() {
         Lazy lazyValue2 = this.lazyValue;
         return lazyValue2.getValue();
      }
   }
}
