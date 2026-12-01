package zip.nebula.client.skyblock.pet;
import java.util.Objects;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.skyblock.item.ItemRarity;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class SkyBlockPet {
   public final String uniqueId;
   public final String name;
   public final int level;
   public final String tier;
   public final String category;
   public final String heldItem;
   public final boolean favorite;
   public final boolean active;
   public final ItemStack itemStack;
   public final Integer nameColor;
   public final ItemRarity rarity;
   public static final int STABILITY;

   public final String getUniqueId() {
      return this.uniqueId;
   }

   public final ItemStack getItemStack() {
      return this.itemStack;
   }

   public final boolean isActive() {
      return this.active;
   }

   public final String getName() {
      return this.name;
   }


   public final String getHeldItem() {
      return this.heldItem;
   }


   public final ItemRarity getRarity() {
      return this.rarity;
   }

   public final boolean matchesItemHeader(ItemStack stack) {
      ParsedPetName parsedPetName = PetMenuParser.INSTANCE.parsePetHeader(stack);
      if (parsedPetName == null) {
         return false;
      } else {
         ParsedPetName parsedPetName2 = parsedPetName;
         return Objects.equals(parsedPetName2.getName(), this.name)
            && parsedPetName2.getLevel() == this.level
            && Objects.equals(PetMenuParser.INSTANCE.extractItemPetColor(stack), this.nameColor);
      }
   }

   public final boolean hasSameStateAs(SkyBlockPet skyBlockPet) {
      return this.active == skyBlockPet.active && ItemStack.matches(this.itemStack, skyBlockPet.itemStack);
   }

   public final Integer getNameColor() {
      return this.nameColor;
   }

   public final int getLevel() {
      return this.level;
   }

   public SkyBlockPet(String uniqueId2, String name2, int level2, String tier2, String category2, String heldItem2, boolean favorite2, boolean active2, ItemStack itemStack2) {
      this.uniqueId = uniqueId2;
      this.name = name2;
      this.level = level2;
      this.tier = tier2;
      this.category = category2;
      this.heldItem = heldItem2;
      this.favorite = favorite2;
      this.active = active2;
      this.itemStack = itemStack2;
      this.nameColor = PetMenuParser.INSTANCE.extractItemPetColor(this.itemStack);
      this.rarity = ItemRarity.Companion.resolveItemRarityForLabel(KotlinStdlib.replaceChar(this.tier, '_', ' ', false, 4));
   }

   static {

      STABILITY = 8;
   }

   public final String getCategory() {
      return this.category;
   }

   public final String getTier() {
      return this.tier;
   }

   public final boolean isFavorite() {
      return this.favorite;
   }
}
