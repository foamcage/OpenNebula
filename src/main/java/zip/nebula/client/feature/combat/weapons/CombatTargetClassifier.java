package zip.nebula.client.feature.combat.weapons;

import java.util.Locale;
import java.util.Objects;
import kotlin.text.StringsKt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.model.HypixelEntityData;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
public final class CombatTargetClassifier {
   private static final String resolveText(ItemStack stack) {
      String str = SkyBlockItemUtils.resolveText(stack);
      if (str.length() > 0) {
         return str;
      } else {
         String trimmed = StringsKt.removePrefix(stack.getItem().toString(), "minecraft:");
         return Objects.equals(trimmed, "air") ? null : trimmed.toUpperCase(Locale.ROOT);
      }
   }

   public static final boolean isTargetEntity(LivingEntity livingEntity, HypixelEntityData hypixelEntityData) {
      boolean flag = hypixelEntityData.getEntity().isInstance(livingEntity)
         || Objects.equals(hypixelEntityData.getEntity(), Horse.class) && hypixelEntityData.getHorseType() != null && livingEntity instanceof AbstractHorse;
      if (!flag) {
         return false;
      } else if (hypixelEntityData.getName() != null && !StringsKt.equals(StringsKt.trim(livingEntity.getName().getString()).toString(), hypixelEntityData.getName(), true)) {
         return false;
      } else if (hypixelEntityData.getMaxHealth() != null && MobHeadTextureUtil.resolveDistanceForEntity(livingEntity) < (double)hypixelEntityData.getMaxHealth().intValue()) {
         return false;
      } else {
         String str = resolveText(livingEntity.getItemBySlot(EquipmentSlot.HEAD));
         String text = resolveText(livingEntity.getItemBySlot(EquipmentSlot.CHEST));
         String text2 = resolveText(livingEntity.getItemBySlot(EquipmentSlot.LEGS));
         String text3 = resolveText(livingEntity.getItemBySlot(EquipmentSlot.FEET));
         String text4 = resolveText(livingEntity.getMainHandItem());
         String text5 = resolveText(livingEntity.getOffhandItem());
         if (hypixelEntityData.getHelmet() != null && !Objects.equals(hypixelEntityData.getHelmet(), str)) {
            return false;
         } else if (hypixelEntityData.getChestplate() != null && !Objects.equals(hypixelEntityData.getChestplate(), text)) {
            return false;
         } else if (hypixelEntityData.getLeggings() != null && !Objects.equals(hypixelEntityData.getLeggings(), text2)) {
            return false;
         } else if (hypixelEntityData.getFeet() != null && !Objects.equals(hypixelEntityData.getFeet(), text3)) {
            return false;
         } else if (hypixelEntityData.getHand() != null && !hypixelEntityData.getHand().contains(text4)) {
            return false;
         } else if (hypixelEntityData.getOffhand() != null && !Objects.equals(hypixelEntityData.getOffhand(), text5)) {
            return false;
         } else if (hypixelEntityData.isInvisible() != livingEntity.isInvisible()) {
            return false;
         } else if (livingEntity.isBaby() != hypixelEntityData.isBaby()) {
            return false;
         } else if (livingEntity instanceof Creeper && ((Creeper)livingEntity).isPowered() != hypixelEntityData.isCharged()) {
            return false;
         } else if (livingEntity instanceof Player && MobHeadTextureUtil.matchesPlayerPrimary((Player)livingEntity)) {
            return false;
         } else if (livingEntity instanceof AbstractHorse
            && hypixelEntityData.isHorseSaddled() != null
            && !Objects.equals(((AbstractHorse)livingEntity).isSaddled(), hypixelEntityData.isHorseSaddled())) {
            return false;
         } else {
            if (hypixelEntityData.getRiding() != null) {
               Entity vehicle = livingEntity.getVehicle();
               LivingEntity livingEntity2 = vehicle instanceof LivingEntity ? (LivingEntity)vehicle : null;
               if (!(vehicle instanceof LivingEntity)) {
                  return false;
               }

               LivingEntity livingEntity3 = livingEntity2;
               if (!isTargetEntity(livingEntity3, hypixelEntityData.getRiding())) {
                  return false;
               }
            } else if (livingEntity.getVehicle() != null) {
               return false;
            }

            return true;
         }
      }
   }
}
