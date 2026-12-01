package zip.nebula.client.feature.farming.macro;

import java.lang.annotation.Annotation;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerialName;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.internal.EnumsKt;

@Serializable
public enum SkyblockCropType {
   /* @SerialName("wheat") */
   WHEAT("Wheat", "wheat.png", 2.8F),
   /* @SerialName("carrot") */
   CARROT("Carrot", "carrot.png", 2.8F),
   /* @SerialName("potato") */
   POTATO("Potato", "potato.png", 2.8F),
   /* @SerialName("nether_wart") */
   NETHER_WART("Nether Wart", "nether_wart.png", 2.8F),
   /* @SerialName("sugar_cane") */
   SUGAR_CANE("Sugar Cane", "sugar_cane.png", 0.0F),
   /* @SerialName("melon") */
   MELON("Melon", "melon_slice.png", -58.5F),
   /* @SerialName("pumpkin") */
   PUMPKIN("Pumpkin", "pumpkin_side.png", -58.5F),
   /* @SerialName("cocoa_beans") */
   COCOA_BEANS("Cocoa Beans", "cocoa_beans.png", -45.0F),
   /* @SerialName("cactus") */
   CACTUS("Cactus", "cactus_side.png", 0.0F),
   /* @SerialName("mushroom") */
   MUSHROOM("Mushroom", "red_mushroom.png", 0.0F),
   /* @SerialName("sunflower") */
   SUNFLOWER("Sunflower", "sunflower_front.png", 0.0F),
   /* @SerialName("moonflower") */
   MOONFLOWER("Moonflower", "blue_orchid.png", 0.0F),
   /* @SerialName("wild_rose") */
   WILD_ROSE("Wild Rose", "rose_bush_top.png", 0.0F);

   public static final SkyblockCropType.CompanionHandler Companion = new SkyblockCropType.CompanionHandler(null);
   public final String label;
   public final String labelPrimary;
   public final float ratio;
   public static final Lazy lazyValue = LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) SkyblockCropType::resolveWheat));
   public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


   public final String getLabel() {
      return this.label;
   }

   public final String getLabelPrimary() {
      return this.labelPrimary;
   }

   public static final Lazy getLazyValue() {
      return lazyValue;
   }

   public static EnumEntries getEntries() {
      return ENTRIES;
   }

   private SkyblockCropType(String label2, String labelPrimary2, float ratio2) {
      this.label = label2;
      this.labelPrimary = labelPrimary2;
      this.ratio = ratio2;
   }

   public final float getRatio() {
      return this.ratio;
   }

   public static final KSerializer resolveWheat() {
      Enum[] values = values();
      String[] strs = new String[]{
         "wheat",
         "carrot",
         "potato",
         "nether_wart",
         "sugar_cane",
         "melon",
         "pumpkin",
         "cocoa_beans",
         "cactus",
         "mushroom",
         "sunflower",
         "moonflower",
         "wild_rose"
      };
      Annotation[][] annotationsArr = new Annotation[][]{null, null, null, null, null, null, null, null, null, null, null, null, null};
      return EnumsKt.createAnnotatedEnumSerializer(
         "zip.nebula.client.feature.farming.SkyblockCropType", values, strs, annotationsArr, null
      );
   }

   public static final class CompanionHandler {
      private KSerializer encodePayload() {
         return (KSerializer)SkyblockCropType.getLazyValue().getValue();
      }

      public CompanionHandler(DefaultConstructorMarker defaultMarker) {
         this();
      }

      public CompanionHandler() {
      }

      public final KSerializer getKSerializer() {
         return this.encodePayload();
      }
   }
}
