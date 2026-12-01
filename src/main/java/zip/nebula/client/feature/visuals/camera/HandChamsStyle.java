package zip.nebula.client.feature.visuals.camera;

import zip.nebula.client.util.render.WorldRender3D;


public final class HandChamsStyle {
   public final int preset;
   public final int patternSpace;
   public final float fillOpacity;
   public final float intensity;
   public final float speed;
   public final float scale;
   public final float starDensity;
   public final float modelDetail;
   public final float innerRim;
   public final float effect;
   public final float thickness;
   public final float outlineOpacity;
   public final float softness;
   public final float glowSize;
   public final float glowStrength;
   public final float colorFlow;
   public final int colorA;
   public final int colorB;
   public final int deepColor;
   public final int outlineColor;
   public final int outlineColorPrimary;
   public final boolean enabled;
   public final boolean enabledPrimary;

   public final float getThickness() {
      return this.thickness;
   }

   public final float getSpeed() {
      return this.speed;
   }

   public final float getOutlineOpacity() {
      return this.outlineOpacity;
   }

   public final float getSoftness() {
      return this.softness;
   }

   public final float getEffect() {
      return this.effect;
   }

   public final float getModelDetail() {
      return this.modelDetail;
   }

   public final int getPreset() {
      return this.preset;
   }

   public final int getDeepColor() {
      return this.deepColor;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final int getColorA() {
      return this.colorA;
   }

   public final int getOutlineColorPrimary() {
      return this.outlineColorPrimary;
   }

   public final float getIntensity() {
      return this.intensity;
   }

   public final boolean isEnabledPrimary() {
      return this.enabledPrimary;
   }

   public final float getColorFlow() {
      return this.colorFlow;
   }

   public final float getStarDensity() {
      return this.starDensity;
   }

   public final float getGlowStrength() {
      return this.glowStrength;
   }

   public final int getOutlineColor() {
      return this.outlineColor;
   }

   public final float getGlowSize() {
      return this.glowSize;
   }

   public final int getColorB() {
      return this.colorB;
   }

   public HandChamsStyle(
      int preset2,
      int patternSpace2,
      float fillOpacity2,
      float intensity2,
      float speed2,
      float scale2,
      float starDensity2,
      float modelDetail2,
      float innerRim2,
      float effect2,
      float thickness2,
      float outlineOpacity2,
      float softness2,
      float glowSize2,
      float glowStrength2,
      float colorFlow2,
      int colorA2,
      int colorB2,
      int deepColor2,
      int outlineColor2,
      int outlineColorPrimary2
   ) {
      this.preset = preset2;
      this.patternSpace = patternSpace2;
      this.fillOpacity = fillOpacity2;
      this.intensity = intensity2;
      this.speed = speed2;
      this.scale = scale2;
      this.starDensity = starDensity2;
      this.modelDetail = modelDetail2;
      this.innerRim = innerRim2;
      this.effect = effect2;
      this.thickness = thickness2;
      this.outlineOpacity = outlineOpacity2;
      this.softness = softness2;
      this.glowSize = glowSize2;
      this.glowStrength = glowStrength2;
      this.colorFlow = colorFlow2;
      this.colorA = colorA2;
      this.colorB = colorB2;
      this.deepColor = deepColor2;
      this.outlineColor = outlineColor2;
      this.outlineColorPrimary = outlineColorPrimary2;
      this.enabled = this.outlineOpacity > 0.0F && (this.thickness > 0.0F || this.glowSize > 0.0F && this.glowStrength > 0.0F || this.innerRim > 0.0F);
      this.enabledPrimary = this.fillOpacity > 0.0F || this.modelDetail < 1.0F || this.enabled;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HandChamsStyle)) {
         return false;
      } else {
         HandChamsStyle handChamsStyle = (HandChamsStyle)other;
         if (this.preset != handChamsStyle.preset) {
            return false;
         } else if (this.patternSpace != handChamsStyle.patternSpace) {
            return false;
         } else if (Float.compare(this.fillOpacity, handChamsStyle.fillOpacity) != 0) {
            return false;
         } else if (Float.compare(this.intensity, handChamsStyle.intensity) != 0) {
            return false;
         } else if (Float.compare(this.speed, handChamsStyle.speed) != 0) {
            return false;
         } else if (Float.compare(this.scale, handChamsStyle.scale) != 0) {
            return false;
         } else if (Float.compare(this.starDensity, handChamsStyle.starDensity) != 0) {
            return false;
         } else if (Float.compare(this.modelDetail, handChamsStyle.modelDetail) != 0) {
            return false;
         } else if (Float.compare(this.innerRim, handChamsStyle.innerRim) != 0) {
            return false;
         } else if (Float.compare(this.effect, handChamsStyle.effect) != 0) {
            return false;
         } else if (Float.compare(this.thickness, handChamsStyle.thickness) != 0) {
            return false;
         } else if (Float.compare(this.outlineOpacity, handChamsStyle.outlineOpacity) != 0) {
            return false;
         } else if (Float.compare(this.softness, handChamsStyle.softness) != 0) {
            return false;
         } else if (Float.compare(this.glowSize, handChamsStyle.glowSize) != 0) {
            return false;
         } else if (Float.compare(this.glowStrength, handChamsStyle.glowStrength) != 0) {
            return false;
         } else if (Float.compare(this.colorFlow, handChamsStyle.colorFlow) != 0) {
            return false;
         } else if (this.colorA != handChamsStyle.colorA) {
            return false;
         } else if (this.colorB != handChamsStyle.colorB) {
            return false;
         } else if (this.deepColor != handChamsStyle.deepColor) {
            return false;
         } else {
            return !(this.outlineColor != handChamsStyle.outlineColor) && (this.outlineColorPrimary == handChamsStyle.outlineColorPrimary);
         }
      }
   }

   @Override
   public String toString() {
      int outlineColorPrimary2 = this.outlineColorPrimary;
      int outlineColor2 = this.outlineColor;
      int deepColor2 = this.deepColor;
      int colorB2 = this.colorB;
      int colorA2 = this.colorA;
      float colorFlow2 = this.colorFlow;
      float glowStrength2 = this.glowStrength;
      float glowSize2 = this.glowSize;
      float softness2 = this.softness;
      float outlineOpacity2 = this.outlineOpacity;
      float thickness2 = this.thickness;
      float effect2 = this.effect;
      float innerRim2 = this.innerRim;
      float modelDetail2 = this.modelDetail;
      float starDensity2 = this.starDensity;
      float scale2 = this.scale;
      float speed2 = this.speed;
      float intensity2 = this.intensity;
      float fillOpacity2 = this.fillOpacity;
      int patternSpace2 = this.patternSpace;
      int preset2 = this.preset;
      return "HandChamsStyle(preset="
         + preset2
         + ", patternSpace="
         + patternSpace2
         + ", fillOpacity="
         + fillOpacity2
         + ", intensity="
         + intensity2
         + ", speed="
         + speed2
         + ", scale="
         + scale2
         + ", starDensity="
         + starDensity2
         + ", modelDetail="
         + modelDetail2
         + ", innerRim="
         + innerRim2
         + ", effect="
         + effect2
         + ", thickness="
         + thickness2
         + ", outlineOpacity="
         + outlineOpacity2
         + ", softness="
         + softness2
         + ", glowSize="
         + glowSize2
         + ", glowStrength="
         + glowStrength2
         + ", colorFlow="
         + colorFlow2
         + ", colorA="
         + colorA2
         + ", colorB="
         + colorB2
         + ", deepColor="
         + deepColor2
         + ", outlineColor="
         + outlineColor2
         + ", outlineColor2="
         + outlineColorPrimary2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.preset);
      idx = idx * 31 + Integer.hashCode(this.patternSpace);
      idx = idx * 31 + Float.hashCode(this.fillOpacity);
      idx = idx * 31 + Float.hashCode(this.intensity);
      idx = idx * 31 + Float.hashCode(this.speed);
      idx = idx * 31 + Float.hashCode(this.scale);
      idx = idx * 31 + Float.hashCode(this.starDensity);
      idx = idx * 31 + Float.hashCode(this.modelDetail);
      idx = idx * 31 + Float.hashCode(this.innerRim);
      idx = idx * 31 + Float.hashCode(this.effect);
      idx = idx * 31 + Float.hashCode(this.thickness);
      idx = idx * 31 + Float.hashCode(this.outlineOpacity);
      idx = idx * 31 + Float.hashCode(this.softness);
      idx = idx * 31 + Float.hashCode(this.glowSize);
      idx = idx * 31 + Float.hashCode(this.glowStrength);
      idx = idx * 31 + Float.hashCode(this.colorFlow);
      idx = idx * 31 + Integer.hashCode(this.colorA);
      idx = idx * 31 + Integer.hashCode(this.colorB);
      idx = idx * 31 + Integer.hashCode(this.deepColor);
      idx = idx * 31 + Integer.hashCode(this.outlineColor);
      return idx * 31 + Integer.hashCode(this.outlineColorPrimary);
   }

   public final float getInnerRim() {
      return this.innerRim;
   }

   public final float getFillOpacity() {
      return this.fillOpacity;
   }

   public final int getPatternSpace() {
      return this.patternSpace;
   }

   public final float getScale() {
      return this.scale;
   }
}
