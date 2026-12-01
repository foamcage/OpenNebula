package zip.nebula.client.network.dto.feature;
import java.util.Objects;
import zip.nebula.client.assets.AssetRepository;
public final class ProfileChangelog {
   public final String id;
   public final String version;
   public final String title;
   public final String description;
   public final String content;
   public final String publishedAt;

   public final String getContent() {
      return this.content;
   }

   public final String getId() {
      return this.id;
   }

   public final String getTitle() {
      return this.title;
   }

   public ProfileChangelog(String id2, String version2, String title2, String description2, String content2, String publishedAt2) {
      this.id = id2;
      this.version = version2;
      this.title = title2;
      this.description = description2;
      this.content = content2;
      this.publishedAt = publishedAt2;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProfileChangelog)) {
         return false;
      } else {
         ProfileChangelog profileChangelog = (ProfileChangelog)other;
         if (!Objects.equals(this.id, profileChangelog.id)) {
            return false;
         } else if (!Objects.equals(this.version, profileChangelog.version)) {
            return false;
         } else if (!Objects.equals(this.title, profileChangelog.title)) {
            return false;
         } else if (!Objects.equals(this.description, profileChangelog.description)) {
            return false;
         } else {
            return (Objects.equals(this.content, profileChangelog.content)) && (Objects.equals(this.publishedAt, profileChangelog.publishedAt));
         }
      }
   }

   @Override
   public String toString() {
      String publishedAt2 = this.publishedAt;
      String content2 = this.content;
      String description2 = this.description;
      String title2 = this.title;
      String version2 = this.version;
      String id2 = this.id;
      return "ProfileChangelog(id="
         + id2
         + ", version="
         + version2
         + ", title="
         + title2
         + ", description="
         + description2
         + ", content="
         + content2
         + ", publishedAt="
         + publishedAt2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.id.hashCode();
      idx = idx * 31 + this.version.hashCode();
      idx = idx * 31 + this.title.hashCode();
      idx = idx * 31 + (this.description == null ? 0 : this.description.hashCode());
      idx = idx * 31 + this.content.hashCode();
      return idx * 31 + this.publishedAt.hashCode();
   }

   public final String getVersion() {
      return this.version;
   }

   public final String getDescription() {
      return this.description;
   }
}
