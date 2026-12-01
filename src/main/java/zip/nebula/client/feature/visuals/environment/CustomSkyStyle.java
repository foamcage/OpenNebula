package zip.nebula.client.feature.visuals.environment;

import java.util.List;
import java.util.Objects;
import net.minecraft.world.level.dimension.DimensionType.Skybox;
import net.minecraft.world.level.dimension.DimensionType;
public final class CustomSkyStyle {
   public final Skybox skybox;
   public final int preset;
   public final boolean hasCloudLayer;
   public final int sunAndMoon;
   public final int quality;
   public final float brightness;
   public final float saturation;
   public final float motionSpeed;
   public final float stars;
   public final float feature;
   public final float effect;
   public final float clouds;
   public final float haze;
   public final float flash;
   public final List colors;
   public static final int COUNT = 8;

   public final float getFeature() {
      return this.feature;
   }

   public final float getHaze() {
      return this.haze;
   }

   public final float getBrightness() {
      return this.brightness;
   }

   public final float getStars() {
      return this.stars;
   }

   public final float getFlash() {
      return this.flash;
   }

   public final int getSunAndMoon() {
      return this.sunAndMoon;
   }

   public final float getEffect() {
      return this.effect;
   }

   public CustomSkyStyle(
      Skybox skybox2,
      int preset2,
      boolean hasCloudLayer2,
      int sunAndMoon2,
      int quality2,
      float brightness2,
      float saturation2,
      float motionSpeed2,
      float stars2,
      float feature2,
      float effect2,
      float clouds2,
      float haze2,
      float flash2,
      List colors2
   ) {
      this.skybox = skybox2;
      this.preset = preset2;
      this.hasCloudLayer = hasCloudLayer2;
      this.sunAndMoon = sunAndMoon2;
      this.quality = quality2;
      this.brightness = brightness2;
      this.saturation = saturation2;
      this.motionSpeed = motionSpeed2;
      this.stars = stars2;
      this.feature = feature2;
      this.effect = effect2;
      this.clouds = clouds2;
      this.haze = haze2;
      this.flash = flash2;
      this.colors = colors2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof CustomSkyStyle)) {
         return false;
      } else {
         CustomSkyStyle customSkyStyle = (CustomSkyStyle)other;
         if (this.skybox != customSkyStyle.skybox) {
            return false;
         } else if (this.preset != customSkyStyle.preset) {
            return false;
         } else if (this.hasCloudLayer != customSkyStyle.hasCloudLayer) {
            return false;
         } else if (this.sunAndMoon != customSkyStyle.sunAndMoon) {
            return false;
         } else if (this.quality != customSkyStyle.quality) {
            return false;
         } else if (Float.compare(this.brightness, customSkyStyle.brightness) != 0) {
            return false;
         } else if (Float.compare(this.saturation, customSkyStyle.saturation) != 0) {
            return false;
         } else if (Float.compare(this.motionSpeed, customSkyStyle.motionSpeed) != 0) {
            return false;
         } else if (Float.compare(this.stars, customSkyStyle.stars) != 0) {
            return false;
         } else if (Float.compare(this.feature, customSkyStyle.feature) != 0) {
            return false;
         } else if (Float.compare(this.effect, customSkyStyle.effect) != 0) {
            return false;
         } else if (Float.compare(this.clouds, customSkyStyle.clouds) != 0) {
            return false;
         } else if (Float.compare(this.haze, customSkyStyle.haze) != 0) {
            return false;
         } else {
            return !(Float.compare(this.flash, customSkyStyle.flash) != 0) && (Objects.equals(this.colors, customSkyStyle.colors));
         }
      }
   }

   @Override
   public String toString() {
      List colors2 = this.colors;
      float flash2 = this.flash;
      float haze2 = this.haze;
      float clouds2 = this.clouds;
      float effect2 = this.effect;
      float feature2 = this.feature;
      float stars2 = this.stars;
      float motionSpeed2 = this.motionSpeed;
      float saturation2 = this.saturation;
      float brightness2 = this.brightness;
      int quality2 = this.quality;
      int sunAndMoon2 = this.sunAndMoon;
      boolean hasCloudLayer2 = this.hasCloudLayer;
      int preset2 = this.preset;
      Skybox skybox2 = this.skybox;
      return "CustomSkyStyle(skybox="
         + skybox2
         + ", preset="
         + preset2
         + ", hasCloudLayer="
         + hasCloudLayer2
         + ", sunAndMoon="
         + sunAndMoon2
         + ", quality="
         + quality2
         + ", brightness="
         + brightness2
         + ", saturation="
         + saturation2
         + ", motionSpeed="
         + motionSpeed2
         + ", stars="
         + stars2
         + ", feature="
         + feature2
         + ", effect="
         + effect2
         + ", clouds="
         + clouds2
         + ", haze="
         + haze2
         + ", flash="
         + flash2
         + ", colors="
         + colors2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.skybox.hashCode();
      idx = idx * 31 + Integer.hashCode(this.preset);
      idx = idx * 31 + Boolean.hashCode(this.hasCloudLayer);
      idx = idx * 31 + Integer.hashCode(this.sunAndMoon);
      idx = idx * 31 + Integer.hashCode(this.quality);
      idx = idx * 31 + Float.hashCode(this.brightness);
      idx = idx * 31 + Float.hashCode(this.saturation);
      idx = idx * 31 + Float.hashCode(this.motionSpeed);
      idx = idx * 31 + Float.hashCode(this.stars);
      idx = idx * 31 + Float.hashCode(this.feature);
      idx = idx * 31 + Float.hashCode(this.effect);
      idx = idx * 31 + Float.hashCode(this.clouds);
      idx = idx * 31 + Float.hashCode(this.haze);
      idx = idx * 31 + Float.hashCode(this.flash);
      return idx * 31 + this.colors.hashCode();
   }

   public final Skybox getSkybox() {
      return this.skybox;
   }

   public final float getSaturation() {
      return this.saturation;
   }

   public final float getClouds() {
      return this.clouds;
   }

   public final int getQuality() {
      return this.quality;
   }

   public final List getColors() {
      return this.colors;
   }

   public final boolean hasCloudLayer() {
      return this.hasCloudLayer;
   }

   public final int getPreset() {
      return this.preset;
   }

   public final float getMotionSpeed() {
      return this.motionSpeed;
   }
}
