package zip.nebula.client.feature.fishing.mechanics;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import kotlin.comparisons.ComparisonsKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.world.WorldUtils;
public final class SeaCreatureNameParser {
   public static final Regex MOB_NAMETAG_REGEX = new Regex("\\[Lv\\d+] (.+?) (.+?) [\\d,.]+[kMB]?/[\\d,.]+[kMB]?\u2764");
   public static final Regex JERRY_NAMETAG_REGEX = new Regex("\\[Lv\\d+] .+ (Green|Blue|Purple|Golden) Jerry \\d+ Hits");

   public static final boolean canLivingEntity(LivingEntity livingEntity) {
      return livingEntity instanceof ArmorStand
         && (
            SkyBlockItemUtils.resolveText(livingEntity.getItemBySlot(EquipmentSlot.HEAD)).endsWith("_SC")
               || SkyBlockItemUtils.resolveText(livingEntity.getItemBySlot(EquipmentSlot.MAINHAND)).endsWith("_SC")
         );
   }

   public static final String matchesText(LivingEntity livingEntity) {
      Sequence sequence = SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForEntity(livingEntity), ((kotlin.jvm.functions.Function1) armorStand -> SeaCreatureNameParser.canLivingEntity(livingEntity, (ArmorStand) armorStand)));
      Iterator it = SequencesKt.sortedWith(sequence, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         ArmorStand cmpArmorStand = (ArmorStand)_cmpA1;
         Comparable cmpId = cmpArmorStand.getId();
         cmpArmorStand = (ArmorStand)_cmpB1;
         Comparable cmpComparable = cmpId;
         return ComparisonsKt.compareValues(cmpComparable, cmpArmorStand.getId());
      })).iterator();

      String str;
      while (true) {
         if (!it.hasNext()) {
            str = null;
            break;
         }

         label44: {
            ArmorStand armorStand2 = (ArmorStand)it.next();
            Component customName = armorStand2.getCustomName();
            if (customName != null) {
               str = customName.getString();
               if (str != null) {
                  String text = str;
                  MatchResult match = KotlinStringUtils.regexFind(MOB_NAMETAG_REGEX, text);
                  if (match != null) {
                     List groups = match.getGroupValues();
                     if (groups != null) {
                        str = (String)groups.get(2);
                        if (str != null) {
                           str = StringsKt.trim(str).toString();
                           if (str != null) {
                              break label44;
                           }
                        }
                     }
                  }

                  MatchResult match2 = KotlinStringUtils.regexFind(JERRY_NAMETAG_REGEX, text);
                  if (match2 != null) {
                     MatchResult match3 = match2;
                     str = match3.getGroupValues().get(1) + " Jerry";
                  } else {
                     str = null;
                  }
                  break label44;
               }
            }

            str = null;
         }

         String text2 = str;
         if (text2 != null) {
            str = text2;
            break;
         }
      }

      return str;
   }

   public static final boolean canLivingEntity(LivingEntity livingEntity, ArmorStand armorStand) {
      int idx = livingEntity.getId() + 1;
      int index = livingEntity.getId() + 16;
      int id = armorStand.getId();
      return ((idx <= id) && (id <= index))
         && WorldUtils.horizontalDistance(armorStand.position(), livingEntity.position()) <= 0.1
         && armorStand.getY() >= livingEntity.getY()
         && armorStand.getY() - livingEntity.getY() <= 4.0;
   }

}
