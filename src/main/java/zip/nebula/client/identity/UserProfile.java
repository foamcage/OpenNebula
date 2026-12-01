package zip.nebula.client.identity;

import zip.nebula.client.model.Role;

public final class UserProfile {
   public final Role role;
   public final String label;
   public final String activeLabel;
   public final String currentLabel;
   public final String primaryLabel;

   public UserProfile(Role role2, String label2, String activeLabel2, String currentLabel2, String primaryLabel2) {
      this.role = role2;
      this.label = label2;
      this.activeLabel = activeLabel2;
      this.currentLabel = currentLabel2;
      this.primaryLabel = primaryLabel2;
   }

   public final String getPrimaryLabel() {
      return this.primaryLabel;
   }

   public final String getActiveLabel() {
      return this.activeLabel;
   }

   public final Role getRole() {
      return this.role;
   }

   public final String getLabel() {
      return this.label;
   }

   public final String getCurrentLabel() {
      return this.currentLabel;
   }
}
