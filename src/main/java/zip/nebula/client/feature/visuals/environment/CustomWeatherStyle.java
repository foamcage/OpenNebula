package zip.nebula.client.feature.visuals.environment;

public final class CustomWeatherStyle {
   public final boolean snow;
   public final int quality;
   public final float amount;
   public final float wind;
   public final float dropVisibility;
   public final float wetness;
   public final float puddles;
   public final float reflections;
   public final float splashes;
   public final float fallSpeed;
   public final float flakeSize;
   public final float cover;
   public final boolean layered;
   public final float thickness;
   public final float sparkle;

   public final float getPuddles() {
      return this.puddles;
   }

   public final boolean isLayered() {
      return this.layered;
   }

   public final float getWetness() {
      return this.wetness;
   }

   public final float getAmount() {
      return this.amount;
   }

   public final boolean isSnow() {
      return this.snow;
   }

   public final float getDropVisibility() {
      return this.dropVisibility;
   }

   public final float getReflections() {
      return this.reflections;
   }

   public final float getCover() {
      return this.cover;
   }

   public final float getThickness() {
      return this.thickness;
   }

   public final int getQuality() {
      return this.quality;
   }

   public CustomWeatherStyle(
      boolean snow2,
      int quality2,
      float amount2,
      float wind2,
      float dropVisibility2,
      float wetness2,
      float puddles2,
      float reflections2,
      float splashes2,
      float fallSpeed2,
      float flakeSize2,
      float cover2,
      boolean layered2,
      float thickness2,
      float sparkle2
   ) {
      this.snow = snow2;
      this.quality = quality2;
      this.amount = amount2;
      this.wind = wind2;
      this.dropVisibility = dropVisibility2;
      this.wetness = wetness2;
      this.puddles = puddles2;
      this.reflections = reflections2;
      this.splashes = splashes2;
      this.fallSpeed = fallSpeed2;
      this.flakeSize = flakeSize2;
      this.cover = cover2;
      this.layered = layered2;
      this.thickness = thickness2;
      this.sparkle = sparkle2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CustomWeatherStyle)) {
         return false;
      } else {
         CustomWeatherStyle customWeatherStyle = (CustomWeatherStyle)other;
         if (this.snow != customWeatherStyle.snow) {
            return false;
         } else if (this.quality != customWeatherStyle.quality) {
            return false;
         } else if (Float.compare(this.amount, customWeatherStyle.amount) != 0) {
            return false;
         } else if (Float.compare(this.wind, customWeatherStyle.wind) != 0) {
            return false;
         } else if (Float.compare(this.dropVisibility, customWeatherStyle.dropVisibility) != 0) {
            return false;
         } else if (Float.compare(this.wetness, customWeatherStyle.wetness) != 0) {
            return false;
         } else if (Float.compare(this.puddles, customWeatherStyle.puddles) != 0) {
            return false;
         } else if (Float.compare(this.reflections, customWeatherStyle.reflections) != 0) {
            return false;
         } else if (Float.compare(this.splashes, customWeatherStyle.splashes) != 0) {
            return false;
         } else if (Float.compare(this.fallSpeed, customWeatherStyle.fallSpeed) != 0) {
            return false;
         } else if (Float.compare(this.flakeSize, customWeatherStyle.flakeSize) != 0) {
            return false;
         } else if (Float.compare(this.cover, customWeatherStyle.cover) != 0) {
            return false;
         } else if (this.layered != customWeatherStyle.layered) {
            return false;
         } else {
            return !(Float.compare(this.thickness, customWeatherStyle.thickness) != 0) && (Float.compare(this.sparkle, customWeatherStyle.sparkle) == 0);
         }
      }
   }

   @Override
   public String toString() {
      float sparkle2 = this.sparkle;
      float thickness2 = this.thickness;
      boolean layered2 = this.layered;
      float cover2 = this.cover;
      float flakeSize2 = this.flakeSize;
      float fallSpeed2 = this.fallSpeed;
      float splashes2 = this.splashes;
      float reflections2 = this.reflections;
      float puddles2 = this.puddles;
      float wetness2 = this.wetness;
      float dropVisibility2 = this.dropVisibility;
      float wind2 = this.wind;
      float amount2 = this.amount;
      int quality2 = this.quality;
      boolean snow2 = this.snow;
      return "CustomWeatherStyle(snow="
         + snow2
         + ", quality="
         + quality2
         + ", amount="
         + amount2
         + ", wind="
         + wind2
         + ", dropVisibility="
         + dropVisibility2
         + ", wetness="
         + wetness2
         + ", puddles="
         + puddles2
         + ", reflections="
         + reflections2
         + ", splashes="
         + splashes2
         + ", fallSpeed="
         + fallSpeed2
         + ", flakeSize="
         + flakeSize2
         + ", cover="
         + cover2
         + ", layered="
         + layered2
         + ", thickness="
         + thickness2
         + ", sparkle="
         + sparkle2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = Boolean.hashCode(this.snow);
      idx = idx * 31 + Integer.hashCode(this.quality);
      idx = idx * 31 + Float.hashCode(this.amount);
      idx = idx * 31 + Float.hashCode(this.wind);
      idx = idx * 31 + Float.hashCode(this.dropVisibility);
      idx = idx * 31 + Float.hashCode(this.wetness);
      idx = idx * 31 + Float.hashCode(this.puddles);
      idx = idx * 31 + Float.hashCode(this.reflections);
      idx = idx * 31 + Float.hashCode(this.splashes);
      idx = idx * 31 + Float.hashCode(this.fallSpeed);
      idx = idx * 31 + Float.hashCode(this.flakeSize);
      idx = idx * 31 + Float.hashCode(this.cover);
      idx = idx * 31 + Boolean.hashCode(this.layered);
      idx = idx * 31 + Float.hashCode(this.thickness);
      return idx * 31 + Float.hashCode(this.sparkle);
   }

   public final float getFallSpeed() {
      return this.fallSpeed;
   }

   public final float getFlakeSize() {
      return this.flakeSize;
   }

   public final float getWind() {
      return this.wind;
   }

   public final float getSparkle() {
      return this.sparkle;
   }

   public final float getSplashes() {
      return this.splashes;
   }
}
