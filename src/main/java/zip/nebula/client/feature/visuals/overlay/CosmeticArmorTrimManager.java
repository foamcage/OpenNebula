package zip.nebula.client.feature.visuals.overlay;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.trim.ArmorTrim;
import zip.nebula.client.network.dto.feature.CosmeticDTO;
import zip.nebula.client.network.dto.feature.CosmeticDataDTO;
import zip.nebula.client.network.dto.telemetry.SlotTrim;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class CosmeticArmorTrimManager {
   public static final CosmeticArmorTrimManager INSTANCE = new CosmeticArmorTrimManager();
   public static final ConcurrentHashMap cosmeticsByPlayer = new ConcurrentHashMap();
   public static final ConcurrentHashMap resolvedTrimCache = new ConcurrentHashMap();
   public static final EquipmentSlot[] ARMOR_SLOTS;

   public final void removePlayerCosmetic(java.util.UUID uuid) {
      cosmeticsByPlayer.remove(uuid);
      EquipmentSlot[] equipmentSlots = ARMOR_SLOTS;
      int idx = 0;

      for (int i = equipmentSlots.length; idx < i; idx++) {
         EquipmentSlot equipmentSlot = equipmentSlots[idx];
         resolvedTrimCache.remove(new CosmeticArmorTrimManager.SlotKey(uuid, equipmentSlot));
      }
   }

   public final void syncPlayerCosmetics(List list) {
      Iterable iterable = list;
      Collection set = new HashSet();

      for (Object item : iterable) {
         CosmeticDTO cosmeticDTO = (CosmeticDTO)item;
         set.add(cosmeticDTO.getUuid());
      }

      HashSet set2 = (HashSet)set;
      iterable = cosmeticsByPlayer.keySet();
      Collection list2 = new ArrayList();

      for (Object item2 : iterable) {
         java.util.UUID uuid = (java.util.UUID)item2;
         if (!set2.contains(uuid)) {
            list2.add(item2);
         }
      }

      iterable = (List)list2;

      for (Object item3 : iterable) {
         java.util.UUID uuid2 = (java.util.UUID)item3;
         this.removePlayerCosmetic(uuid2);
      }

      iterable = list;

      for (Object item4 : iterable) {
         CosmeticDTO cosmeticDTO2 = (CosmeticDTO)item4;
         this.updatePlayerCosmetic(cosmeticDTO2);
      }
   }

   public final ItemStack applyArmorTrim(java.util.UUID uuid, EquipmentSlot equipmentSlot, ItemStack stack) {
      if (stack.isEmpty()) {
         return null;
      } else {
         ArmorTrim armorTrim = this.resolveArmorTrim(uuid, equipmentSlot);
         if (armorTrim == null) {
            return null;
         } else {
            ArmorTrim armorTrim2 = armorTrim;
            ItemStack stack2 = stack.copy();
            stack2.set(DataComponents.TRIM, armorTrim2);
            return stack2;
         }
      }
   }

   public final ArmorTrim resolveArmorTrim(java.util.UUID uuid, EquipmentSlot equipmentSlot) {
      CosmeticArmorTrimManager.SlotKey slotKey = new CosmeticArmorTrimManager.SlotKey(uuid, equipmentSlot);
      ArmorTrim armorTrim = (ArmorTrim)resolvedTrimCache.get(slotKey);
      if (armorTrim != null) {
         ArmorTrim armorTrim2 = armorTrim;
         return armorTrim2;
      } else {
         CosmeticDTO cosmeticDTO = (CosmeticDTO)cosmeticsByPlayer.get(uuid);
         if (cosmeticDTO == null) {
            return null;
         } else {
            CosmeticDTO cosmeticDTO2 = cosmeticDTO;
            SlotTrim slotTrim = this.getSlotTrim(cosmeticDTO2, equipmentSlot);
            if (slotTrim == null) {
               return null;
            } else {
               SlotTrim slotTrim2 = slotTrim;
               ClientLevel level = MinecraftAccessor.getInstance().level;
               if (level == null) {
                  return null;
               } else {
                  ClientLevel level2 = level;
                  Identifier identifier = Identifier.parse(slotTrim2.getMaterial());
                  Identifier identifier2 = Identifier.parse(slotTrim2.getPattern());
                  Registry registry = level2.registryAccess().lookupOrThrow(Registries.TRIM_MATERIAL);
                  Registry registry2 = level2.registryAccess().lookupOrThrow(Registries.TRIM_PATTERN);
                  Reference reference = (Reference)registry.get(identifier).orElse(null);
                  if (reference == null) {
                     return null;
                  } else {
                     Holder holder = reference;
                     Reference reference2 = (Reference)registry2.get(identifier2).orElse(null);
                     if (reference2 == null) {
                        return null;
                     } else {
                        Holder holder2 = reference2;
                        ArmorTrim armorTrim3 = new ArmorTrim(holder, holder2);
                        resolvedTrimCache.put(slotKey, armorTrim3);
                        return armorTrim3;
                     }
                  }
               }
            }
         }
      }
   }

   public final void updatePlayerCosmetic(CosmeticDTO cosmeticDTO) {
      if (cosmeticDTO.getData() instanceof CosmeticDataDTO.TrimData) {
         CosmeticDTO cosmeticDTO2 = (CosmeticDTO)cosmeticsByPlayer.get(cosmeticDTO.getUuid());
         cosmeticsByPlayer.put(cosmeticDTO.getUuid(), cosmeticDTO);
         if (cosmeticDTO2 != null) {
            EquipmentSlot[] equipmentSlots = ARMOR_SLOTS;
            int idx = 0;

            for (int i = equipmentSlots.length; idx < i; idx++) {
               EquipmentSlot equipmentSlot = equipmentSlots[idx];
               if (!Objects.equals(this.getSlotTrim(cosmeticDTO2, equipmentSlot), this.getSlotTrim(cosmeticDTO, equipmentSlot))) {
                  resolvedTrimCache.remove(new CosmeticArmorTrimManager.SlotKey(cosmeticDTO.getUuid(), equipmentSlot));
               }
            }
         }
      }
   }

   static {
      EquipmentSlot[] equipmentSlots = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
      ARMOR_SLOTS = equipmentSlots;
   }

   private SlotTrim getSlotTrim(CosmeticDTO cosmeticDTO, EquipmentSlot equipmentSlot) {
      CosmeticDataDTO data = cosmeticDTO.getData();
      if (!(data instanceof CosmeticDataDTO.TrimData)) {
         return null;
      } else {
         CosmeticDataDTO.TrimData trimData = (data instanceof CosmeticDataDTO.TrimData ? (CosmeticDataDTO.TrimData)data : null);

         return switch (equipmentSlot) {
            case HEAD -> trimData.getHelmet();
            case CHEST -> trimData.getChestplate();
            case LEGS -> trimData.getLeggings();
            case FEET -> trimData.getBoots();
            default -> null;
         };
      }
   }

   

   public final static class SlotKey {
      public final java.util.UUID uuid;
      public final EquipmentSlot slot;

      public SlotKey(java.util.UUID uuid2, EquipmentSlot slot2) {
         this.uuid = uuid2;
         this.slot = slot2;
      }

      @Override
      public String toString() {
         return "SlotKey(uuid=" + this.uuid + ", slot=" + this.slot + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.uuid.hashCode();
         return idx * 31 + this.slot.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CosmeticArmorTrimManager.SlotKey)) {
            return false;
         } else {
            CosmeticArmorTrimManager.SlotKey slotKey = (CosmeticArmorTrimManager.SlotKey)other;
            return (Objects.equals(this.uuid, slotKey.uuid)) && (this.slot == slotKey.slot);
         }
      }
   }
}
