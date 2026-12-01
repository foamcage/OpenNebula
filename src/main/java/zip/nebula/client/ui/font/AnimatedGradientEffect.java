package zip.nebula.client.ui.font;

import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import zip.nebula.client.ui.text.DynamicTextContext;
import zip.nebula.client.ui.text.DynamicTextEffect;
import zip.nebula.client.util.text.DynamicTextStyleHelper;
public final class AnimatedGradientEffect implements DynamicTextEffect {
   public final List colors;
   public final int charIndex;
   public final int charCount;
   public final long periodMs;
   public final boolean animateShadow;
   public final int baseColorRgb;

   private float computeBasePosition() {
      return this.colors.size() > 1 && this.charCount > 1 ? (float)this.charIndex / (float)(this.charCount - 1) * (float)(this.colors.size() - 1) : 0.0F;
   }

   @Override
   public int getFallbackColor() {
      return this.baseColorRgb;
   }

   public AnimatedGradientEffect(List colors2, int charIndex2, int charCount2, long periodMs2, boolean animateShadow2) {
      this.colors = colors2;
      this.charIndex = charIndex2;
      this.charCount = charCount2;
      this.periodMs = periodMs2;
      this.animateShadow = animateShadow2;
      this.baseColorRgb = this.sampleGradientColor(this.computeBasePosition());
   }

   public AnimatedGradientEffect(List list, int idx, int index, long longVal, boolean flag, int offset, DefaultConstructorMarker defaultMarker) {
      if ((offset & 8) != 0) {
         longVal = 3000L;
      }

      if ((offset & 16) != 0) {
         flag = false;
      }

      this(list, idx, index, longVal, flag);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AnimatedGradientEffect)) {
         return false;
      } else {
         AnimatedGradientEffect animatedGradientEffect = (AnimatedGradientEffect)other;
         if (!Objects.equals(this.colors, animatedGradientEffect.colors)) {
            return false;
         } else if (this.charIndex != animatedGradientEffect.charIndex) {
            return false;
         } else if (this.charCount != animatedGradientEffect.charCount) {
            return false;
         } else {
            return !(this.periodMs != animatedGradientEffect.periodMs) && (this.animateShadow == animatedGradientEffect.animateShadow);
         }
      }
   }

   @Override
   public String toString() {
      boolean animateShadow2 = this.animateShadow;
      long periodMs2 = this.periodMs;
      int charCount2 = this.charCount;
      int charIndex2 = this.charIndex;
      List colors2 = this.colors;
      return "AnimatedGradientEffect(colors=" + colors2 + ", charIndex=" + charIndex2 + ", charCount=" + charCount2 + ", periodMs=" + periodMs2 + ", animateShadow=" + animateShadow2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.colors.hashCode();
      idx = idx * 31 + Integer.hashCode(this.charIndex);
      idx = idx * 31 + Integer.hashCode(this.charCount);
      idx = idx * 31 + Long.hashCode(this.periodMs);
      return idx * 31 + Boolean.hashCode(this.animateShadow);
   }

   @Override
   public Integer resolveDynamicColor(DynamicTextContext dynamicTextContext) {
      return this.animateShadow ? DynamicTextStyleHelper.accessDarkenForShadow(this.computeColorArgb(dynamicTextContext)) : null;
   }

   @Override
   public int computeColorArgb(DynamicTextContext dynamicTextContext) {
      long val = RangesKt.coerceAtLeast(this.periodMs, 1L);
      float amount = (float)DynamicTextStyleHelper.accessPositiveModLong(dynamicTextContext.getTimeMillis(), val) / (float)val * this.getPingPongSpan();
      return this.sampleGradientColor(this.computeBasePosition() - amount);
   }

   private float getPingPongSpan() {
      return (float)RangesKt.coerceAtLeast(this.colors.size() - 1, 1) * 2.0F;
   }

   private int sampleGradientColor(float floatVal) {
      if (this.colors.isEmpty()) {
         return 16777215;
      } else if (this.colors.size() == 1) {
         return ((Number)this.colors.get(0)).intValue() & 16777215;
      } else {
         float amount = (float)(this.colors.size() - 1);
         float amount2 = DynamicTextStyleHelper.accessPositiveModFloat(floatVal, this.getPingPongSpan());
         float amount3 = amount2 <= amount ? amount2 : this.getPingPongSpan() - amount2;
         int idx = RangesKt.coerceIn((int)((float)Math.floor((double)amount3)), 0, CollectionsKt.getLastIndex(this.colors));
         int index = RangesKt.coerceAtMost(idx + 1, CollectionsKt.getLastIndex(this.colors));
         float amount4 = amount3 - (float)idx;
         return DynamicTextStyleHelper.accessLerpRgb(((Number)this.colors.get(idx)).intValue(), ((Number)this.colors.get(index)).intValue(), amount4);
      }
   }

   public AnimatedGradientEffect(java.util.List list, int idx, int index) {
      this(list, idx, index, 0L, false, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
