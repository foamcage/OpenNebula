package zip.nebula.client.ui.render.canvas;

public final class RoundedRectClipBounds {
   public final float left;
   public final float top;
   public final float right;
   public final float bottom;
   public final float[] cornerRadiiX;
   public final float[] cornerRadiiY;

   public final float[] getCornerRadiiY() {
      return this.cornerRadiiY;
   }

   public final float getLeft() {
      return this.left;
   }

   public final float getRight() {
      return this.right;
   }

   public final float getBottom() {
      return this.bottom;
   }

   public final float[] getCornerRadiiX() {
      return this.cornerRadiiX;
   }

   public RoundedRectClipBounds(float left2, float top2, float right2, float bottom2, float[] cornerRadiiX2, float[] cornerRadiiY2) {
      this.left = left2;
      this.top = top2;
      this.right = right2;
      this.bottom = bottom2;
      this.cornerRadiiX = cornerRadiiX2;
      this.cornerRadiiY = cornerRadiiY2;
   }

   public final boolean fullyContains(RoundedRectClipBounds roundedRectClipBounds) {
      if (!(roundedRectClipBounds.left < this.left) && !(roundedRectClipBounds.top < this.top) && !(roundedRectClipBounds.right > this.right) && !(roundedRectClipBounds.bottom > this.bottom)) {
         float amount = this.left + Math.max(this.cornerRadiiX[0], this.cornerRadiiX[3]);
         float amount2 = this.right - Math.max(this.cornerRadiiX[1], this.cornerRadiiX[2]);
         float amount3 = this.top + Math.max(this.cornerRadiiY[0], this.cornerRadiiY[1]);
         float amount4 = this.bottom - Math.max(this.cornerRadiiY[2], this.cornerRadiiY[3]);
         return roundedRectClipBounds.left >= amount && roundedRectClipBounds.right <= amount2 || roundedRectClipBounds.top >= amount3 && roundedRectClipBounds.bottom <= amount4;
      } else {
         return false;
      }
   }

   public final float getTop() {
      return this.top;
   }

   public final RoundedRectClipBounds translate(float floatVal, float floatVal2) {
      return new RoundedRectClipBounds(this.left + floatVal, this.top + floatVal2, this.right + floatVal, this.bottom + floatVal2, this.cornerRadiiX, this.cornerRadiiY);
   }
}
