package zip.nebula.client.ui.render.world;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class EntityOutlineStyle {
   public final int color;
   public final EntityOutlineEffect effect;
   public final boolean ignoreDepth;
   public final boolean outlineInvisibleModel;

   public EntityOutlineStyle(int color2, EntityOutlineEffect effect2, boolean ignoreDepth2, boolean outlineInvisibleModel2) {
      this.color = color2;
      this.effect = effect2;
      this.ignoreDepth = ignoreDepth2;
      this.outlineInvisibleModel = outlineInvisibleModel2;
   }

   public EntityOutlineStyle(int idx, EntityOutlineEffect entityOutlineEffect, boolean flag, boolean flag2, int index, DefaultConstructorMarker defaultMarker) {
      if ((index & 4) != 0) {
         flag = false;
      }

      if ((index & 8) != 0) {
         flag2 = true;
      }

      this(idx, entityOutlineEffect, flag, flag2);
   }

   public final int getColor() {
      return this.color;
   }

   public final EntityOutlineEffect getEffect() {
      return this.effect;
   }

   public final boolean isIgnoreDepth() {
      return this.ignoreDepth;
   }

   public final boolean isOutlineInvisibleModel() {
      return this.outlineInvisibleModel;
   }

   public final EntityOutlineStyle copy(int idx, EntityOutlineEffect entityOutlineEffect, boolean flag, boolean flag2) {
      return new EntityOutlineStyle(idx, entityOutlineEffect, flag, flag2);
   }

   public static EntityOutlineStyle copyWithDefaults(
      EntityOutlineStyle entityOutlineStyle, int idx, EntityOutlineEffect entityOutlineEffect, boolean flag, boolean flag2, int index, Object obj
   ) {
      if ((index & 1) != 0) {
         idx = entityOutlineStyle.color;
      }

      if ((index & 2) != 0) {
         entityOutlineEffect = entityOutlineStyle.effect;
      }

      if ((index & 4) != 0) {
         flag = entityOutlineStyle.ignoreDepth;
      }

      if ((index & 8) != 0) {
         flag2 = entityOutlineStyle.outlineInvisibleModel;
      }

      return entityOutlineStyle.copy(idx, entityOutlineEffect, flag, flag2);
   }

   @Override
   public String toString() {
      boolean outlineInvisibleModel2 = this.outlineInvisibleModel;
      boolean ignoreDepth2 = this.ignoreDepth;
      EntityOutlineEffect effect2 = this.effect;
      int color2 = this.color;
      return "EntityOutlineStyle(color=" + color2 + ", effect=" + effect2 + ", ignoreDepth=" + ignoreDepth2 + ", outlineInvisibleModel=" + outlineInvisibleModel2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = Integer.hashCode(this.color);
      idx = idx * 31 + this.effect.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.ignoreDepth);
      return idx * 31 + Boolean.hashCode(this.outlineInvisibleModel);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof EntityOutlineStyle)) {
         return false;
      } else {
         EntityOutlineStyle entityOutlineStyle = (EntityOutlineStyle)other;
         if (this.color != entityOutlineStyle.color) {
            return false;
         } else if (!Objects.equals(this.effect, entityOutlineStyle.effect)) {
            return false;
         } else {
            return !(this.ignoreDepth != entityOutlineStyle.ignoreDepth) && (this.outlineInvisibleModel == entityOutlineStyle.outlineInvisibleModel);
         }
      }
   }

   public EntityOutlineStyle(int idx, EntityOutlineEffect entityOutlineEffect, boolean flag) {
      this(idx, entityOutlineEffect, flag, false, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
