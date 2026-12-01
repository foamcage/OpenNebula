package zip.nebula.client.ui.widget.input;

import com.mojang.blaze3d.platform.InputConstants.Key;
import kotlin.jvm.internal.DefaultConstructorMarker;

public final class VirtualKeyCap {
   public final Key key;
   public final float columnOffset;
   public final float rowOffset;
   public final float widthUnits;
   public final float heightUnits;
   public final String primaryLabel;
   public final String secondaryLabel;
   public final boolean isModifierKey;
   public final VirtualKeyShape keyShape;
   public static final int STABILITY_FLAGS = 8;

   public final VirtualKeyShape getKeyShape() {
      return this.keyShape;
   }

   public final float getHeightUnits() {
      return this.heightUnits;
   }

   public final boolean isModifierKey() {
      return this.isModifierKey;
   }

   public final Key getKey() {
      return this.key;
   }

   public final float getColumnOffset() {
      return this.columnOffset;
   }

   public final String getPrimaryLabel() {
      return this.primaryLabel;
   }

   public final float getRowOffset() {
      return this.rowOffset;
   }

   public VirtualKeyCap(Key key2, float columnOffset2, float rowOffset2, float widthUnits2, float heightUnits2, String primaryLabel2, String secondaryLabel2, boolean isModifierKey2, VirtualKeyShape keyShape2) {
      this.key = key2;
      this.columnOffset = columnOffset2;
      this.rowOffset = rowOffset2;
      this.widthUnits = widthUnits2;
      this.heightUnits = heightUnits2;
      this.primaryLabel = primaryLabel2;
      this.secondaryLabel = secondaryLabel2;
      this.isModifierKey = isModifierKey2;
      this.keyShape = keyShape2;
   }

   public VirtualKeyCap(
      Key key2, float floatVal, float floatVal2, float floatVal3, float floatVal4, String str, String str2, boolean flag, VirtualKeyShape virtualKeyShape, int idx, DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 8) != 0) {
         floatVal3 = 1.0F;
      }

      if ((idx & 16) != 0) {
         floatVal4 = 1.0F;
      }

      if ((idx & 32) != 0) {
         str = "";
      }

      if ((idx & 64) != 0) {
         str2 = null;
      }

      if ((idx & 128) != 0) {
         flag = false;
      }

      if ((idx & 256) != 0) {
         virtualKeyShape = VirtualKeyShape.Key;
      }

      this(key2, floatVal, floatVal2, floatVal3, floatVal4, str, str2, flag, virtualKeyShape);
   }

   public final String getSecondaryLabel() {
      return this.secondaryLabel;
   }

   public final float getWidthUnits() {
      return this.widthUnits;
   }

   public VirtualKeyCap(com.mojang.blaze3d.platform.InputConstants.Key key2, float floatVal, float floatVal2, String str) {
      this(key2, floatVal, floatVal2, 0.0F, 0.0F, str, (String) null, false, (VirtualKeyShape) null, 472, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public VirtualKeyCap(com.mojang.blaze3d.platform.InputConstants.Key key2, float floatVal, float floatVal2, float floatVal3, float floatVal4, String str, VirtualKeyShape virtualKeyShape) {
      this(key2, floatVal, floatVal2, floatVal3, floatVal4, str, (String) null, false, virtualKeyShape, 192, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public VirtualKeyCap(com.mojang.blaze3d.platform.InputConstants.Key key2, float floatVal, float floatVal2, float floatVal3, float floatVal4, VirtualKeyShape virtualKeyShape) {
      this(key2, floatVal, floatVal2, floatVal3, floatVal4, (String) null, (String) null, false, virtualKeyShape, 224, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public VirtualKeyCap(com.mojang.blaze3d.platform.InputConstants.Key key2, float floatVal, float floatVal2, float floatVal3, String str) {
      this(key2, floatVal, floatVal2, floatVal3, 0.0F, str, (String) null, false, (VirtualKeyShape) null, 464, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public VirtualKeyCap(com.mojang.blaze3d.platform.InputConstants.Key key2, float floatVal, float floatVal2, float floatVal3, float floatVal4, String str, String str2) {
      this(key2, floatVal, floatVal2, floatVal3, floatVal4, str, str2, false, (VirtualKeyShape) null, 384, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public VirtualKeyCap(com.mojang.blaze3d.platform.InputConstants.Key key2, float floatVal, float floatVal2, float floatVal3, String str, boolean flag) {
      this(key2, floatVal, floatVal2, floatVal3, 0.0F, str, (String) null, flag, (VirtualKeyShape) null, 336, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
