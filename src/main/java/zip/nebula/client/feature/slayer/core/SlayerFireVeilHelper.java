package zip.nebula.client.feature.slayer.core;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import kotlin.jvm.functions.Function1;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
public final class SlayerFireVeilHelper {
   public static final SlayerFireVeilHelper INSTANCE = new SlayerFireVeilHelper();
   public static final com.github.benmanes.caffeine.cache.Cache entryCache = Caffeine.newBuilder().expireAfterWrite(3L, TimeUnit.SECONDS).build();
   public static int count;
   public static int secondaryCount;

   public final Map getEntryCache() {
      return entryCache.asMap();
   }

   @Subscribe
   public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      String str;
      label23: {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Inventory inventory = player.getInventory();
            if (inventory != null) {
               ItemStack selectedItem = inventory.getSelectedItem();
               if (selectedItem != null) {
                  str = SkyBlockItemUtils.resolveText(selectedItem);
                  break label23;
               }
            }
         }

         str = null;
      }

      if (Objects.equals(str, "FIRE_VEIL_WAND")) {
         this.updateFireVeil();
         count = 10;
         secondaryCount = 10;
      }
   }

   @Subscribe
   public final void onFallbackEntityAttack(PlayerInteractionEvent.FallbackEntityAttack fallbackEntityAttack) {
      entryCache.put(fallbackEntityAttack.getTargetEntity(), fallbackEntityAttack.getTargetEntity().position());
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (count > 0) {
         secondaryCount += -1;
         if (secondaryCount <= 0) {
            this.updateFireVeil();
            int idx = count;
            count = idx + -1;
            secondaryCount = 10;
         }
      }
   }

   @Subscribe
   public final void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
      Entity entity2;
      label50: {
         HitResult hitResult = startAttack.getHitResult();
         if (hitResult instanceof EntityHitResult) {
            entity2 = (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity();
            if (entity2 != null) {
               break label50;
            }
         }

         EntityHitResult entityHitResult = RaycastUtil.raycastEntityByRotationDefault(
            RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), Rotation.COMPANION.getRotationSecondary(), 3.5, null, 8, null
         );
         entity2 = entityHitResult != null ? entityHitResult.getEntity() : null;
         if (entity2 == null) {
            return;
         }
      }

      Entity entity3 = entity2;
      if (entity3 instanceof LivingEntity) {
         Double amount = SlayerCleaveHelper.INSTANCE.getAmount();
         if (amount == null) {
            new PlayerInteractionEvent.FallbackEntityAttack((LivingEntity)entity3).postEvent();
         } else {
            double value = amount;
            Sequence sequence = SequencesKt.filter(
               MobHeadTextureUtil.resolveSequenceForBounds(((LivingEntity)entity3).getBoundingBox().inflate(value)), ((kotlin.jvm.functions.Function1) entity -> SlayerFireVeilHelper.canHandleEntity((Entity) entity))
            );

            for (Object item : KotlinResultUtils.iterable(sequence)) {
               Entity entity4 = (Entity)item;
               new PlayerInteractionEvent.FallbackEntityAttack((LivingEntity)entity4).postEvent();
            }
         }
      }
   }

   public static final boolean canHandleEntity(Entity entity) {
      return entity instanceof LivingEntity
         && !Objects.equals(entity, MinecraftAccessor.getPlayer())
         && !(entity instanceof ArmorStand)
         && !MobHeadTextureUtil.matchesEntityPrimaryAlt((LivingEntity)entity)
         && !((LivingEntity)entity).isInvisible();
   }

   public final void updateEntryCache() {
      entryCache.invalidateAll();
   }

   public static final boolean canHandleLivingEntity(LivingEntity livingEntity) {
      return !Objects.equals(livingEntity, MinecraftAccessor.getPlayer()) && !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity) && !(livingEntity instanceof ArmorStand);
   }

   private void updateFireVeil() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Vec3 vec = player.position();
         if (vec != null) {
            Vec3 vec2 = vec;
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(WorldUtils.cubeAround(vec2, 5.0));
            sequence = SequencesKt.filter(SequencesKt.filter(sequence, SlayerFireVeilHelper.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> SlayerFireVeilHelper.canHandleLivingEntity((LivingEntity) livingEntity)));

            for (Object item : KotlinResultUtils.iterable(sequence)) {
               LivingEntity livingEntity2 = (LivingEntity)item;
               entryCache.put(livingEntity2, livingEntity2.position());
            }

            return;
         }
      }
   }

   public static final class ActionCallback implements Function1 {
      public static final SlayerFireVeilHelper.ActionCallback INSTANCE = new SlayerFireVeilHelper.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }
}
