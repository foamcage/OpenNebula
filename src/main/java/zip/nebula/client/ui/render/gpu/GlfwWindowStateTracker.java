package zip.nebula.client.ui.render.gpu;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.jvm.JvmStatic;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.bootstrap.ClientBootstrap;
import zip.nebula.client.ui.compose.bridge.GlfwCallbackRegistry;

public final class GlfwWindowStateTracker {
   public static final GlfwWindowStateTracker INSTANCE = new GlfwWindowStateTracker();
   public static final ConcurrentHashMap WINDOW_STATES = new ConcurrentHashMap();

   @JvmStatic
   public static final void registerWindow(long longVal) {
      if (!ClientBootstrap.isReadyAlt()) {
         throw new IllegalStateException("Check failed.");
      } else if (longVal != 0L) {
         int[] idxs = new int[1];
         int[] idxs2 = new int[1];
         GLFW.glfwGetWindowPos(longVal, idxs, idxs2);
         GlfwWindowStateTracker.IntPair intPair = new GlfwWindowStateTracker.IntPair(idxs[0], idxs2[0]);
         GLFW.glfwGetWindowSize(longVal, idxs, idxs2);
         GlfwWindowStateTracker.IntPair intPair2 = new GlfwWindowStateTracker.IntPair(idxs[0], idxs2[0]);
         GLFW.glfwGetFramebufferSize(longVal, idxs, idxs2);
         GlfwWindowStateTracker.IntPair intPair3 = new GlfwWindowStateTracker.IntPair(idxs[0], idxs2[0]);
         float[] floatVals = new float[1];
         float[] floatVals2 = new float[1];
         GLFW.glfwGetWindowContentScale(longVal, floatVals, floatVals2);
         double[] doubleVals = new double[1];
         double[] doubleVals2 = new double[1];
         GLFW.glfwGetCursorPos(longVal, doubleVals, doubleVals2);
         WINDOW_STATES.put(
            longVal,
            new GlfwWindowStateTracker.WindowMetrics(intPair, intPair2, intPair3, new GlfwWindowStateTracker.FloatPair(floatVals[0], floatVals2[0]), new GlfwWindowStateTracker.DoublePair(doubleVals[0], doubleVals2[0]))
         );
         GlfwCallbackRegistry.INSTANCE.applyTimestamp(longVal);
      }
   }

   @JvmStatic
   public static final void refreshCursorPos(long longVal) {
      if (WINDOW_STATES.containsKey(longVal)) {
         double[] doubleVals = new double[1];
         double[] doubleVals2 = new double[1];
         GLFW.glfwGetCursorPos(longVal, doubleVals, doubleVals2);
         INSTANCE.onCursorPosChanged(longVal, doubleVals[0], doubleVals2[0]);
      }
   }

   public final void clearAllWindows() {
      WINDOW_STATES.clear();
   }

   public final void onWindowSizeChanged(long longVal, int idx, int index) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = (GlfwWindowStateTracker.WindowMetrics)WINDOW_STATES.get(longVal);
      if (windowMetrics != null) {
         windowMetrics.setFramebufferSize(new GlfwWindowStateTracker.IntPair(idx, index));
      }
   }

   public final void onFramebufferSizeChanged(long longVal, int idx, int index) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = (GlfwWindowStateTracker.WindowMetrics)WINDOW_STATES.get(longVal);
      if (windowMetrics != null) {
         windowMetrics.setWindowSize(new GlfwWindowStateTracker.IntPair(idx, index));
      }
   }

   public final void onWindowPosChanged(long longVal, int idx, int index) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = (GlfwWindowStateTracker.WindowMetrics)WINDOW_STATES.get(longVal);
      if (windowMetrics != null) {
         windowMetrics.setWindowPos(new GlfwWindowStateTracker.IntPair(idx, index));
      }
   }

   public final void onContentScaleChanged(long longVal, float floatVal, float floatVal2) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = (GlfwWindowStateTracker.WindowMetrics)WINDOW_STATES.get(longVal);
      if (windowMetrics != null) {
         windowMetrics.setContentScale(new GlfwWindowStateTracker.FloatPair(floatVal, floatVal2));
      }
   }

   public final void unregisterWindow(long longVal) {
      WINDOW_STATES.remove(longVal);
   }

   public final void onCursorPosChanged(long longVal, double doubleVal, double doubleVal2) {
      GlfwWindowStateTracker.WindowMetrics windowMetrics = (GlfwWindowStateTracker.WindowMetrics)WINDOW_STATES.get(longVal);
      if (windowMetrics != null) {
         windowMetrics.setCursorPos(new GlfwWindowStateTracker.DoublePair(doubleVal, doubleVal2));
      }
   }

   @JvmStatic
   public static final GlfwWindowStateTracker.WindowMetrics getWindowMetrics(long longVal) {
      return ClientBootstrap.isReadyNext() ? (GlfwWindowStateTracker.WindowMetrics)WINDOW_STATES.get(longVal) : null;
   }

   public static final class FloatPair {
      public final float x;
      public final float y;

      public FloatPair(float x2, float y2) {
         this.x = x2;
         this.y = y2;
      }

      public final float getX() {
         return this.x;
      }

      public final float getY() {
         return this.y;
      }

      @Override
      public String toString() {
         return "FloatPair(x=" + this.x + ", y=" + this.y + ")";
      }

      @Override
      public int hashCode() {
         int idx = Float.hashCode(this.x);
         return idx * 31 + Float.hashCode(this.y);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof GlfwWindowStateTracker.FloatPair)) {
            return false;
         } else {
            GlfwWindowStateTracker.FloatPair floatPair = (GlfwWindowStateTracker.FloatPair)other;
            return !(Float.compare(this.x, floatPair.x) != 0) && (Float.compare(this.y, floatPair.y) == 0);
         }
      }
   }

   public static final class WindowMetrics {
      public volatile GlfwWindowStateTracker.IntPair windowSize;
      public volatile GlfwWindowStateTracker.IntPair framebufferSize;
      public volatile GlfwWindowStateTracker.IntPair windowPos;
      public volatile GlfwWindowStateTracker.FloatPair contentScale;
      public volatile GlfwWindowStateTracker.DoublePair cursorPos;

      public final GlfwWindowStateTracker.DoublePair getCursorPos() {
         return this.cursorPos;
      }

      public final GlfwWindowStateTracker.IntPair getFramebufferSize() {
         return this.framebufferSize;
      }

      public final GlfwWindowStateTracker.FloatPair getContentScale() {
         return this.contentScale;
      }

      public final GlfwWindowStateTracker.IntPair getWindowPos() {
         return this.windowPos;
      }

      public WindowMetrics(
         GlfwWindowStateTracker.IntPair windowSize2,
         GlfwWindowStateTracker.IntPair framebufferSize2,
         GlfwWindowStateTracker.IntPair windowPos2,
         GlfwWindowStateTracker.FloatPair contentScale2,
         GlfwWindowStateTracker.DoublePair cursorPos2
      ) {
         this.windowSize = windowSize2;
         this.framebufferSize = framebufferSize2;
         this.windowPos = windowPos2;
         this.contentScale = contentScale2;
         this.cursorPos = cursorPos2;
      }

      public final void setWindowSize(GlfwWindowStateTracker.IntPair windowSize2) {
         this.windowSize = windowSize2;
      }

      public final void setContentScale(GlfwWindowStateTracker.FloatPair contentScale2) {
         this.contentScale = contentScale2;
      }

      public final void setFramebufferSize(GlfwWindowStateTracker.IntPair framebufferSize2) {
         this.framebufferSize = framebufferSize2;
      }

      public final void setCursorPos(GlfwWindowStateTracker.DoublePair cursorPos2) {
         this.cursorPos = cursorPos2;
      }

      public final void setWindowPos(GlfwWindowStateTracker.IntPair windowPos2) {
         this.windowPos = windowPos2;
      }

      public final GlfwWindowStateTracker.IntPair getWindowSize() {
         return this.windowSize;
      }
   }

   public static final class IntPair {
      public final int x;
      public final int y;

      public IntPair(int x2, int y2) {
         this.x = x2;
         this.y = y2;
      }

      public final int getX() {
         return this.x;
      }

      public final int getY() {
         return this.y;
      }

      @Override
      public String toString() {
         return "IntPair(x=" + this.x + ", y=" + this.y + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.x);
         return idx * 31 + Integer.hashCode(this.y);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof GlfwWindowStateTracker.IntPair)) {
            return false;
         } else {
            GlfwWindowStateTracker.IntPair intPair = (GlfwWindowStateTracker.IntPair)other;
            return !(this.x != intPair.x) && (this.y == intPair.y);
         }
      }
   }

   public static final class DoublePair {
      public final double x;
      public final double y;

      public DoublePair(double x2, double y2) {
         this.x = x2;
         this.y = y2;
      }

      public final double getX() {
         return this.x;
      }

      public final double getY() {
         return this.y;
      }

      @Override
      public String toString() {
         double y2 = this.y;
         double x2 = this.x;
         return "DoublePair(x=" + x2 + ", y=" + y2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Double.hashCode(this.x);
         return idx * 31 + Double.hashCode(this.y);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof GlfwWindowStateTracker.DoublePair)) {
            return false;
         } else {
            GlfwWindowStateTracker.DoublePair doublePair = (GlfwWindowStateTracker.DoublePair)other;
            return !(Double.compare(this.x, doublePair.x) != 0) && (Double.compare(this.y, doublePair.y) == 0);
         }
      }
   }
}
