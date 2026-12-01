package zip.nebula.client.feature.inventoryqol.custom;

import kotlin.jvm.internal.DefaultConstructorMarker;

public final class PanelFrame {
   public static final PanelFrame.Companion COMPANION = new PanelFrame.Companion(null);
   public final float width;
   public final int height;
   public final float editor;
   public static final PanelFrame INSTANCE = new PanelFrame(0.0F, 0, 0.0F);

   public static final PanelFrame getINSTANCE() {
      return INSTANCE;
   }

   public final float getWidth() {
      return this.width;
   }

   public final float getEditor() {
      return this.editor;
   }

   public final int getHeight() {
      return this.height;
   }

   public PanelFrame(float width2, int height2, float editor2) {
      this.width = width2;
      this.height = height2;
      this.editor = editor2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PanelFrame)) {
         return false;
      } else {
         PanelFrame panelFrame = (PanelFrame)other;
         if (Float.compare(this.width, panelFrame.width) != 0) {
            return false;
         } else {
            return !(this.height != panelFrame.height) && (Float.compare(this.editor, panelFrame.editor) == 0);
         }
      }
   }

   @Override
   public String toString() {
      float editor2 = this.editor;
      int height2 = this.height;
      float width2 = this.width;
      return "PanelFrame(width=" + width2 + ", height=" + height2 + ", editor=" + editor2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Float.hashCode(this.width);
      idx = idx * 31 + Integer.hashCode(this.height);
      return idx * 31 + Float.hashCode(this.editor);
   }

   public static final class Companion {
      public final PanelFrame getPanelFrame() {
         return PanelFrame.getINSTANCE();
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
