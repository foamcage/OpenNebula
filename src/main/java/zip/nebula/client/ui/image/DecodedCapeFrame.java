package zip.nebula.client.ui.image;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.Objects;
import kotlin.jvm.JvmField;
public final class DecodedCapeFrame {
   public final NativeImage image;
   public final int durationMillis;

   public DecodedCapeFrame(NativeImage image2, int durationMillis2) {
      this.image = image2;
      this.durationMillis = durationMillis2;
   }

   public final NativeImage getImage() {
      return this.image;
   }

   public final int getDurationMillis() {
      return this.durationMillis;
   }

   @Override
   public String toString() {
      return "DecodedCapeFrame(image=" + this.image + ", durationMillis=" + this.durationMillis + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.image.hashCode();
      return idx * 31 + Integer.hashCode(this.durationMillis);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof DecodedCapeFrame)) {
         return false;
      } else {
         DecodedCapeFrame decodedCapeFrame = (DecodedCapeFrame)other;
         return (Objects.equals(this.image, decodedCapeFrame.image)) && (this.durationMillis == decodedCapeFrame.durationMillis);
      }
   }
}
