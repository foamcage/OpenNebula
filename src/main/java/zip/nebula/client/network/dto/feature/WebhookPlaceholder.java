package zip.nebula.client.network.dto.feature;

import java.util.Objects;
public final class WebhookPlaceholder {
   public final String key;
   public final String description;
   public final String example;

   public final String getKey() {
      return this.key;
   }

   public final String getDescription() {
      return this.description;
   }

   public final String getExample() {
      return this.example;
   }

   public WebhookPlaceholder(String key2, String description2, String example2) {
      this.key = key2;
      this.description = description2;
      this.example = example2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WebhookPlaceholder)) {
         return false;
      } else {
         WebhookPlaceholder webhookPlaceholder = (WebhookPlaceholder)other;
         if (!Objects.equals(this.key, webhookPlaceholder.key)) {
            return false;
         } else {
            return (Objects.equals(this.description, webhookPlaceholder.description)) && (Objects.equals(this.example, webhookPlaceholder.example));
         }
      }
   }

   @Override
   public String toString() {
      String example2 = this.example;
      String description2 = this.description;
      String key2 = this.key;
      return "Placeholder(key=" + key2 + ", description=" + description2 + ", example=" + example2 + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.key.hashCode();
      idx = idx * 31 + this.description.hashCode();
      return idx * 31 + this.example.hashCode();
   }
}
