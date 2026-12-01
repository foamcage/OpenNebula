package zip.nebula.client.identity;

import zip.nebula.client.model.Role;

public final class UserProfile {
   public final Role role;
   public final String label;
   public final String activeLabel;
   public final String currentLabel;
   public final String primaryLabel;

   public UserProfile(Role role, String label, String activeLabel, String currentLabel, String primaryLabel) {
      this.role = role;
      this.label = label;
      this.activeLabel = activeLabel;
      this.currentLabel = currentLabel;
      this.primaryLabel = primaryLabel;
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
