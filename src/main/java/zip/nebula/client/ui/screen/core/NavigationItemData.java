package zip.nebula.client.ui.screen.core;

import java.util.Objects;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.DefaultConstructorMarker;
public final class NavigationItemData {
   public final String id;
   public final String icon;
   public final String title;
   public final String subtitle;
   public final String category;
   public final Function0 onAction;

   public final String getTitle() {
      return this.title;
   }

   public final String getCategory() {
      return this.category;
   }

   public NavigationItemData(String id2, String icon2, String title2, String subtitle2, String category2, Function0 onAction2) {
      this.id = id2;
      this.icon = icon2;
      this.title = title2;
      this.subtitle = subtitle2;
      this.category = category2;
      this.onAction = onAction2;
   }

   public NavigationItemData(String str, String str2, String str3, String str4, String str5, Function0 action, int idx, DefaultConstructorMarker defaultMarker) {
      if ((idx & 8) != 0) {
         str4 = "";
      }

      if ((idx & 16) != 0) {
         str5 = "General";
      }

      if ((idx & 32) != 0) {
         action = null;
      }

      this(str, str2, str3, str4, str5, action);
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof NavigationItemData)) {
         return false;
      } else {
         NavigationItemData navigationItemData = (NavigationItemData)other;
         if (!Objects.equals(this.id, navigationItemData.id)) {
            return false;
         } else if (!Objects.equals(this.icon, navigationItemData.icon)) {
            return false;
         } else if (!Objects.equals(this.title, navigationItemData.title)) {
            return false;
         } else if (!Objects.equals(this.subtitle, navigationItemData.subtitle)) {
            return false;
         } else {
            return (Objects.equals(this.category, navigationItemData.category)) && (Objects.equals(this.onAction, navigationItemData.onAction));
         }
      }
   }

   @Override
   public String toString() {
      Function0 onAction2 = this.onAction;
      String category2 = this.category;
      String subtitle2 = this.subtitle;
      String title2 = this.title;
      String icon2 = this.icon;
      String id2 = this.id;
      return "NavigationItemData(id=" + id2 + ", icon=" + icon2 + ", title=" + title2 + ", subtitle=" + subtitle2 + ", category=" + category2 + ", onAction=" + onAction2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + this.icon.hashCode();
      idx = idx * 31 + this.title.hashCode();
      idx = idx * 31 + this.subtitle.hashCode();
      idx = idx * 31 + this.category.hashCode();
      return idx * 31 + (this.onAction == null ? 0 : this.onAction.hashCode());
   }

   public final String getSubtitle() {
      return this.subtitle;
   }

   public final Function0 getOnAction() {
      return this.onAction;
   }

   public final String getIcon() {
      return this.icon;
   }

   public final String getId() {
      return this.id;
   }

   public NavigationItemData(String str, String str2, String str3, String str4, String str5) {
      this(str, str2, str3, str4, str5, (kotlin.jvm.functions.Function0) null, 32, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
