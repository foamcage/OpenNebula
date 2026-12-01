package zip.nebula.client.feature.inventoryqol.custom;

import kotlin.jvm.internal.DefaultConstructorMarker;

public final class PanelLayout {
   public static final PanelLayout.Companion COMPANION = new PanelLayout.Companion(null);
   public final int columns;
   public final int width;
   public final int height;
   public final boolean editor;
   public static final PanelLayout INSTANCE = new PanelLayout(1, 0, 0, false);

   public static final PanelLayout getINSTANCE() {
      return INSTANCE;
   }

   public final int getHeight() {
      return this.height;
   }

   public final boolean isEditor() {
      return this.editor;
   }

   public final int getWidth() {
      return this.width;
   }

   public PanelLayout(int columns2, int width2, int height2, boolean editor2) {
      this.columns = columns2;
      this.width = width2;
      this.height = height2;
      this.editor = editor2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof PanelLayout)) {
         return false;
      } else {
         PanelLayout panelLayout = (PanelLayout)other;
         if (this.columns != panelLayout.columns) {
            return false;
         } else if (this.width != panelLayout.width) {
            return false;
         } else {
            return !(this.height != panelLayout.height) && (this.editor == panelLayout.editor);
         }
      }
   }

   @Override
   public String toString() {
      boolean editor2 = this.editor;
      int height2 = this.height;
      int width2 = this.width;
      int columns2 = this.columns;
      return "PanelLayout(columns=" + columns2 + ", width=" + width2 + ", height=" + height2 + ", editor=" + editor2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.columns);
      idx = idx * 31 + Integer.hashCode(this.width);
      idx = idx * 31 + Integer.hashCode(this.height);
      return idx * 31 + Boolean.hashCode(this.editor);
   }

   public final int getColumns() {
      return this.columns;
   }

   public static final class Companion {
      public final PanelLayout getPanelLayout() {
         return PanelLayout.getINSTANCE();
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }
}
