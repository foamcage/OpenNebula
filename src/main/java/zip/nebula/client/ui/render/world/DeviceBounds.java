package zip.nebula.client.ui.render.world;

public final class DeviceBounds {
   public final float left;
   public final float top;
   public final float right;
   public final float bottom;

   public final float getTop() {
      return this.top;
   }

   public final float getRight() {
      return this.right;
   }

   public final float getLeft() {
      return this.left;
   }

   public final float getBottom() {
      return this.bottom;
   }

   public DeviceBounds(float left2, float top2, float right2, float bottom2) {
      this.left = left2;
      this.top = top2;
      this.right = right2;
      this.bottom = bottom2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof DeviceBounds)) {
         return false;
      } else {
         DeviceBounds deviceBounds = (DeviceBounds)other;
         if (Float.compare(this.left, deviceBounds.left) != 0) {
            return false;
         } else if (Float.compare(this.top, deviceBounds.top) != 0) {
            return false;
         } else {
            return !(Float.compare(this.right, deviceBounds.right) != 0) && (Float.compare(this.bottom, deviceBounds.bottom) == 0);
         }
      }
   }

   @Override
   public String toString() {
      float bottom2 = this.bottom;
      float right2 = this.right;
      float top2 = this.top;
      float left2 = this.left;
      return "DeviceBounds(left=" + left2 + ", top=" + top2 + ", right=" + right2 + ", bottom=" + bottom2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Float.hashCode(this.left);
      idx = idx * 31 + Float.hashCode(this.top);
      idx = idx * 31 + Float.hashCode(this.right);
      return idx * 31 + Float.hashCode(this.bottom);
   }
}
