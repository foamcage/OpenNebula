package zip.nebula.client.feature.slayer.inferno;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.ClosedFloatingPointRange;
import kotlin.ranges.RangesKt;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Blaze;
import zip.nebula.client.core.NebulaRuntime;

import zip.nebula.client.feature.slayer.core.HellionShieldManager;
import zip.nebula.client.feature.slayer.core.SlayerBossMatcher;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
public final class BlazeDemonTracker extends SlayerBossMatcher {
   public static final BlazeDemonTracker INSTANCE = new BlazeDemonTracker();
   public static final ClosedFloatingPointRange VALUE_RANGE = RangesKt.rangeTo(1.5, 3.5);
   public static final List items;
   public static boolean enabled;

   public static boolean isState() {
      return true;
   }

   @Override
   public boolean isBossNametag(ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            return text.contains(SlayerBossType.InfernoDemonlord.getLabel());
         }
      }

      return false;
   }

   private String resolveText(ArmorStand armorStand) {
      if (armorStand != null) {
         Component customName = armorStand.getCustomName();
         if (customName != null) {
            String text = customName.getString();
            if (text != null) {
               String str = NebulaRuntime.parseTextSecondary(text);
               if (str != null) {
                  String text2 = str;
                  return text2.contains("[Lv") ? text2 : null;
               }
            }
         }
      }

      return null;
   }

   @Override
   public boolean isBossEntity(LivingEntity livingEntity) {
      if (!(livingEntity instanceof Blaze)) {
         return false;
      } else {
         String str = this.resolveTextAlt(livingEntity);
         return (str != null) && (str.contains(SlayerBossType.InfernoDemonlord.getLabel()));
      }
   }

   static {
      setEnabled(false);
      String[] strs = new String[]{"Flare Demon", "Kindleheart Demon", "Burningsoul Demon"};
      items = CollectionsKt.listOf(strs);
   }

   public static void setEnabled(boolean flag) {
      enabled = flag;
   }

   @Override
   public boolean isMinibossEntity(LivingEntity livingEntity) {
      if (!(livingEntity instanceof Blaze)) {
         return false;
      } else {
         String str = this.resolveTextAlt(livingEntity);
         if (str == null) {
            return false;
         } else {
            String text = str;
            Iterable iterable = items;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  CharSequence text2 = (CharSequence)obj;
                  if (text.contains(text2)) {
                     flag = true;
                     break;
                  }
               }
            }

            return flag;
         }
      }
   }

   public static boolean isEnabled() {
      return enabled;
   }

   public final String resolveTextAlt(Entity entity) {
      Entity entity2 = entity.level().getEntity(entity.getId() + 1);
      String str = this.resolveText(entity2 instanceof ArmorStand ? (ArmorStand)entity2 : null);
      if (str == null) {
         Iterator it = HellionShieldManager.INSTANCE.resolveItems(entity, VALUE_RANGE).iterator();

         str = null;
         while (it.hasNext()) {

            ArmorStand armorStand = (ArmorStand)it.next();
            String text = this.resolveText(armorStand);
            if (text != null) {
               str = text;
               break;
            }
         }
      }

      return str;
   }
}
