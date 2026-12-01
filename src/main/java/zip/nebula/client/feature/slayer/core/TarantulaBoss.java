package zip.nebula.client.feature.slayer.core;

import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Caffeine;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import kotlin.text.Regex;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
public final class TarantulaBoss extends SlayerBossMatcher {
   public static final TarantulaBoss INSTANCE = new TarantulaBoss();
   public static final List items;
   public static final com.github.benmanes.caffeine.cache.Cache entryCache = Caffeine.newBuilder().expireAfterWrite(Duration.ofSeconds(30L)).build();

   public final boolean canHandleLivingEntity(LivingEntity livingEntity) {
      if (SlayerQuestTracker.INSTANCE.getCount() == 5 && livingEntity instanceof Spider) {
         Component customName = ((Spider)livingEntity).getCustomName();
         if (Objects.equals(customName != null ? customName.getString() : null, "Dinnerbone")) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean isBossEntity(LivingEntity livingEntity) {
      if (!(livingEntity instanceof Spider)) {
         return false;
      } else {
         double value = MobHeadTextureUtil.resolveDistanceForEntity(livingEntity);

         return switch (SlayerQuestTracker.INSTANCE.getCount()) {
            case 1 -> value == 2500.0;
            case 2 -> value == 50000.0;
            case 3 -> value == 1000000.0;
            case 4 -> value == 2500000.0;
            case 5 -> value == 1.0E7 || value == 2.0E7 || this.canHandleLivingEntity(livingEntity);
            default -> false;
         };
      }
   }

   @Override
   public boolean isMinibossEntity(LivingEntity livingEntity) {
      if (livingEntity instanceof Spider) {
         if (items.contains(MobHeadTextureUtil.resolveDistanceForEntity(livingEntity)) || items.contains(MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity))) {
            return true;
         } else {
            return !(MobHeadTextureUtil.resolveDistanceForEntity(livingEntity) != 500000.0 && MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) != 500000.0) && (this.shouldEntryCache((Spider)livingEntity));
         }
      } else {
         return (livingEntity instanceof Skeleton) && (MobHeadTextureUtil.resolveDistanceForEntity(livingEntity) == 1750000.0 || MobHeadTextureUtil.resolveDistanceForEntityPrimary(livingEntity) == 1750000.0);
      }
   }

   private boolean shouldEntryCache(Spider spider) {
      Boolean ifPresent = (Boolean)entryCache.getIfPresent(spider.getId());
      if (ifPresent != null) {
         boolean flag = ifPresent;
         return flag;
      } else {
         String mobName = HypixelMobTracker.INSTANCE.getMobName(spider);
         if (mobName == null) {
            return false;
         } else {
            String str = mobName;
            boolean matched = str.contains("Tarantula Beast");
            entryCache.put(spider.getId(), matched);
            return matched;
         }
      }
   }

   @Override
   public boolean isBossNametag(ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            CharSequence str = text;
            return new Regex("[0-9]{1,2}:[0-9]{1,2}").containsMatchIn(str);
         }
      }

      return false;
   }

   static {
      Double[] doubleVals = new Double[]{100000.0, 750000.0, 3000000.0};
      items = CollectionsKt.listOf(doubleVals);
   }
}
