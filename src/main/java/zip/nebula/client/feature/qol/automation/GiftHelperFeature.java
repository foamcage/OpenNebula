package zip.nebula.client.feature.qol.automation;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.npc.SkyBlockWikiNpcLookup;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.world.phys.HitResult;
public final class GiftHelperFeature implements FeatureBase {
   public static final GiftHelperFeature INSTANCE = new GiftHelperFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory giftHelperCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Gift Helper", null, 2, null);
   public static final ToggleSetting giftEspSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Gift ESP", null, null, null, 28, null);
   public static final ToggleSetting renderPersonalGiftsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Render Personal Gifts", null, ((kotlin.jvm.functions.Function0) GiftHelperFeature::shouldGiftReady), null, 20, null
   );
   public static final ToggleSetting showTracersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Show Tracers", null, ((kotlin.jvm.functions.Function0) GiftHelperFeature::shouldGiftReadyAlt), null, 20, null
   );
   public static final ColorSetting normalGiftColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(230, 230, 230, 100), "Normal Gift Color", null, ((kotlin.jvm.functions.Function0) GiftHelperFeature::shouldGiftReadySecondary), null, 20, null
   );
   public static final ColorSetting personalGiftColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 64, 255, 100), "Personal Gift Color", null, ((kotlin.jvm.functions.Function0) GiftHelperFeature::shouldGiftReadyFallback), null, 20, null
   );
   public static final ToggleSetting giftAuraSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Gift Aura", null, null, null, 28, null);
   public static final LinkedList pendingQueue = new LinkedList();
   public static final HashSet trackedSet = new HashSet();
   public static final Cache entryCache = Caffeine.newBuilder().expireAfterAccess(500L, TimeUnit.MILLISECONDS).build();
   public static ArmorStand armorStand;
   public static RotationHandle entry;
   public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));

   public static final boolean shouldEntryCache(Pair pair) {
      return pair.getSecond() == GiftHelperFeature.Priority.Personal && entryCache.getIfPresent(pair.getFirst()) == null;
   }

   private void updateGift() {
      if (MinecraftAccessor.getInstance().gui.screen() != null) {
         this.updateEntry();
      } else {
         ArmorStand armorStand2;
         label70: {
            Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
            if (armorStand != null) {
               ArmorStand armorStand3 = armorStand;
               armorStand2 = INSTANCE.resolvePosition(armorStand3).distanceTo(eyePosition) <= 4.5 ? armorStand3 : null;
               if (armorStand2 != null) {
                  break label70;
               }
            }

            Sequence sequence = SequencesKt.filter(
               SequencesKt.map(
                  SequencesKt.filter(CollectionsKt.asSequence(pendingQueue), ((kotlin.jvm.functions.Function1) pair -> GiftHelperFeature.shouldEntryCache((kotlin.Pair) pair))), ((kotlin.jvm.functions.Function1) pair -> GiftHelperFeature.resolveArmorStand((kotlin.Pair) pair))
               ),
               ((kotlin.jvm.functions.Function1) armorStand -> GiftHelperFeature.computeDistance(eyePosition, (ArmorStand) armorStand))
            );
            Iterator it = sequence.iterator();
            if (!it.hasNext()) {
               armorStand2 = null;
            } else {
               Object obj = it.next();
               if (!it.hasNext()) {
                  armorStand2 = (ArmorStand)obj;
               } else {
                  ArmorStand armorStand4 = (ArmorStand)obj;
                  double distance = INSTANCE.resolvePosition(armorStand4).distanceTo(eyePosition);

                  do {
                     Object item = it.next();
                     ArmorStand armorStand5 = (ArmorStand)item;
                     double distance2 = INSTANCE.resolvePosition(armorStand5).distanceTo(eyePosition);
                     if (Double.compare(distance, distance2) > 0) {
                        obj = item;
                        distance = distance2;
                     }
                  } while (it.hasNext());

                  armorStand2 = (ArmorStand)obj;
               }
            }

            if (armorStand2 == null) {
               this.updateEntry();
               return;
            }
         }

         ArmorStand armorStand6 = armorStand2;
         armorStand = armorStand6;
         Vec3 vec = this.resolvePosition(armorStand6);
         double value = armorStand6.getBbHeight() > 0.0F ? RangesKt.coerceIn((vec.y - armorStand6.getY()) / (double)armorStand6.getBbHeight(), 0.0, 1.0) : 0.6;
         entry = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new EntityAim(armorStand6, value, 4.5),
            new AimSettings(0.5, false, ((Runnable) () -> GiftHelperFeature.updateArmorStand(armorStand6)), ((Runnable) GiftHelperFeature::updateTimeoutDuration)),
            false,
            4,
            null
         );
      }
   }

   @Subscribe
   private void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
      this.updateEntry(startAttack);
   }

   private boolean getRenderPersonalGifts() {
      return (Boolean)renderPersonalGiftsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final void updateTimeoutDuration() {
      if (TIMEOUT_DURATION.hasElapsed(true)) {
         InputController.INSTANCE.rightClick();
         armorStand = null;
      }
   }

   public static final boolean canHandleArmorStand(ArmorStand armorStand2) {
      return INSTANCE.canHandleArmorStandAlt(armorStand2);
   }

   public static final void updateArmorStand(ArmorStand armorStand2) {
      if (armorStand == armorStand2) {
         armorStand = null;
      }
   }

   @Subscribe
   private void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      this.updateEntry(startUseItem);
   }

   private boolean canHandleArmorStandSecondary(ArmorStand armorStand2) {
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForEntity(armorStand2);
      Iterator it = sequence.iterator();

      boolean flag;
      flag = false;
      while (it.hasNext()) {

         Object obj = it.next();
         ArmorStand armorStand3 = (ArmorStand)obj;
         if (armorStand3.hasCustomName()
            && NebulaRuntime.parseTextSecondary(armorStand3.getCustomName().getString()).contains("CLICK TO OPEN")) {
            flag = true;
            break;
         }
      }

      return flag;
   }

   private boolean getGiftAura() {
      return (Boolean)giftAuraSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private Vec3 resolvePosition(ArmorStand armorStand2) {
      return WorldUtils.centerOf(armorStand2.blockPosition().above(2));
   }

   public static final boolean shouldGiftReady() {
      return !INSTANCE.getGiftEsp();
   }

   private void updateEntry() {
      if (entry != null) {
         entry.processTarget();
      }

      entry = null;
      armorStand = null;
   }

   private boolean canHandleArmorStandAlt(ArmorStand armorStand2) {
      if (Math.abs(armorStand2.yo - armorStand2.getY()) > 0.01) {
         return false;
      } else {
         ItemStack itemBySlot = armorStand2.getItemBySlot(EquipmentSlot.HEAD);
         return !itemBySlot.isEmpty() && SkyBlockItemUtils.resolveText(itemBySlot).endsWith("_GIFT");
      }
   }

   private boolean getShowTracers() {
      return (Boolean)showTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final ArmorStand resolveArmorStand(Pair pair) {
      return (ArmorStand)pair.getFirst();
   }


   public static final boolean computeDistance(Vec3 vec, ArmorStand armorStand2) {
      return INSTANCE.resolvePosition(armorStand2).distanceTo(vec) <= 4.5;
   }

   public static final boolean shouldGiftReadySecondary() {
      return !INSTANCE.getGiftEsp();
   }


   private boolean canHandleArmorStandFallback(ArmorStand armorStand2) {
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForEntity(armorStand2);
      Iterator it = sequence.iterator();

      boolean flag;
      flag = true;
      while (it.hasNext()) {

         Object obj = it.next();
         ArmorStand armorStand3 = (ArmorStand)obj;
         if (armorStand3.hasCustomName()
            && NebulaRuntime.parseTextSecondary(armorStand3.getCustomName().getString()).contains("From: ")) {
            flag = false;
            break;
         }
      }

      return flag;
   }



   public static final Pair resolvePair(ArmorStand armorStand2) {
      return new Pair(
         armorStand2,
         INSTANCE.canHandleArmorStandFallback(armorStand2)
            ? GiftHelperFeature.Priority.Normal
            : (INSTANCE.canHandleArmorStandSecondary(armorStand2) ? GiftHelperFeature.Priority.Personal : GiftHelperFeature.Priority.OtherPersonal)
      );
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getGiftEsp()) {
         for (Pair pair : ((Iterable<kotlin.Pair>)(pendingQueue))) {
            ArmorStand armorStand2 = (ArmorStand)pair.component1();
            GiftHelperFeature.Priority priority = (GiftHelperFeature.Priority)pair.component2();
            if (priority != GiftHelperFeature.Priority.OtherPersonal && !trackedSet.contains(armorStand2)) {
               Color normalGiftColor = this.getNormalGiftColor();
               if (priority == GiftHelperFeature.Priority.Personal) {
                  if (!this.getRenderPersonalGifts() || entryCache.getIfPresent(armorStand2) != null) {
                     continue;
                  }

                  normalGiftColor = this.getPersonalGiftColor();
               }

               BlockPos pos = armorStand2.blockPosition().above(2);
               WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos), normalGiftColor, normalGiftColor, 0.0, false, false, 8, null);
               if (this.getShowTracers()) {
                  WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, WorldUtils.centerOf(pos), normalGiftColor, 0.0, false, 12, null);
               }
            }
         }
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      pendingQueue.clear();
      trackedSet.clear();
      entryCache.invalidateAll();
      entryCache.cleanUp();
      armorStand = null;
      entry = null;
   }

   public static final boolean shouldGiftReadyAlt() {
      return !INSTANCE.getGiftEsp();
   }

   private Color getNormalGiftColor() {
      return (Color)normalGiftColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final boolean shouldGiftReadyFallback() {
      return !INSTANCE.getGiftEsp();
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getGiftEsp() || this.getGiftAura()) {
         Sequence sequence = MobHeadTextureUtil.getSequence();
         Sequence sequence2 = SequencesKt.map(
            SequencesKt.filter(SequencesKt.filter(sequence, GiftHelperFeature.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> GiftHelperFeature.canHandleArmorStand((ArmorStand) armorStand))),
            ((kotlin.jvm.functions.Function1) armorStand -> GiftHelperFeature.resolvePair((ArmorStand) armorStand))
         );
         pendingQueue.clear();
         CollectionsKt.addAll(pendingQueue, sequence2);
         if (this.getGiftAura()) {
            this.updateGift();
         }
      }
   }


   private Color getPersonalGiftColor() {
      return (Color)personalGiftColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private void updateEntry(ClickInteractionEvent clickInteractionEvent) {
      if (clickInteractionEvent.getHitResult().getType() == Type.ENTITY) {
         Entity entity = ((EntityHitResult)clickInteractionEvent.getHitResult()).getEntity();
         if (entity instanceof ArmorStand && this.canHandleArmorStandAlt((ArmorStand)entity)) {
            if (this.canHandleArmorStandFallback((ArmorStand)entity)) {
               trackedSet.add(entity);
            } else if (this.canHandleArmorStandSecondary((ArmorStand)entity)) {
               entryCache.put(entity, Unit.INSTANCE);
            }
         }
      }
   }

   private boolean getGiftEsp() {
      return (Boolean)giftEspSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return giftHelperCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(GiftHelperFeature.class, "giftEsp", "getGiftEsp()Z", 0),
         new PropertyReference1Impl(GiftHelperFeature.class, "renderPersonalGifts", "getRenderPersonalGifts()Z", 0),
         new PropertyReference1Impl(GiftHelperFeature.class, "showTracers", "getShowTracers()Z", 0),
         new PropertyReference1Impl(GiftHelperFeature.class, "normalGiftColor", "getNormalGiftColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(GiftHelperFeature.class, "personalGiftColor", "getPersonalGiftColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(GiftHelperFeature.class, "giftAura", "getGiftAura()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }


   public static final class ActionCallback implements Function1 {
      public static final GiftHelperFeature.ActionCallback INSTANCE = new GiftHelperFeature.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }

   public static enum Priority {
      Normal,
      Personal,
      OtherPersonal;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
