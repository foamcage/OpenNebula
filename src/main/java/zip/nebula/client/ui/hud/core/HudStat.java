package zip.nebula.client.ui.hud.core;

import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.graphics.Color;
import java.util.Objects;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class HudStat {
   public final String label;
   public final String value;
   public final Color color;
   public final boolean warning;
   public final String badge;
   @JvmField
   public static final int COMPOSE_STABILITY = 0;

   public HudStat(String label2, String value2, Color color2, boolean warning2, String badge2) {
      this.label = label2;
      this.value = value2;
      this.color = color2;
      this.warning = warning2;
      this.badge = badge2;
   }

   public HudStat(String str, String str2, Color color2, boolean flag, String str3, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 4) != 0) {
         color2 = null;
      }

      if ((idx & 8) != 0) {
         flag = false;
      }

      if ((idx & 16) != 0) {
         str3 = null;
      }

      this(str, str2, color2, flag, str3, null);
   }

   public final String getLabel() {
      return this.label;
   }

   public final String getValue() {
      return this.value;
   }

   public final Color getColor() {
      return this.color;
   }

   public final boolean isWarning() {
      return this.warning;
   }

   public final String getBadge() {
      return this.badge;
   }

   @Override
   public String toString() {
      String badge2 = this.badge;
      boolean warning2 = this.warning;
      Color color2 = this.color;
      String value2 = this.value;
      String label2 = this.label;
      return "HudStat(label=" + label2 + ", value=" + value2 + ", color=" + color2 + ", warning=" + warning2 + ", badge=" + badge2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.label.hashCode();
      idx = idx * 31 + this.value.hashCode();
      idx = idx * 31 + (this.color == null ? 0 : ComposeGraphics.colorHashCode(ComposeGraphics.colorUnbox(this.color)));
      idx = idx * 31 + Boolean.hashCode(this.warning);
      return idx * 31 + (this.badge == null ? 0 : this.badge.hashCode());
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HudStat)) {
         return false;
      } else {
         HudStat hudStat = (HudStat)other;
         if (!Objects.equals(this.label, hudStat.label)) {
            return false;
         } else if (!Objects.equals(this.value, hudStat.value)) {
            return false;
         } else if (!Objects.equals(this.color, hudStat.color)) {
            return false;
         } else {
            return !(this.warning != hudStat.warning) && (Objects.equals(this.badge, hudStat.badge));
         }
      }
   }

   public HudStat(String str, String str2, Color color2, boolean flag, String str3, DefaultConstructorMarker defaultMarker) {
      this(str, str2, color2, flag, str3);
   }

   public HudStat(String str, String str2) {
      this(str, str2, (androidx.compose.ui.graphics.Color) null, false, (String) null, 28, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HudStat(String str, String str2, boolean flag) {
      this(str, str2, (androidx.compose.ui.graphics.Color) null, flag, (String) null, 20, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
