package zip.nebula.client.feature.miningqol.core;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class MineshaftPortalHiderFeature implements FeatureBase {
   public static final MineshaftPortalHiderFeature INSTANCE = new MineshaftPortalHiderFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mineshaftPortalHiderCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiningQolModule.INSTANCE.getConfigManager(), "Mineshaft Portal Hider", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Portal Hider", null, null, null, 28, null);

   public static final boolean canItems(List list, ArmorStand armorStand) {
      return armorStand.isInvisible() && !canItemsNow(list, armorStand);
   }

   public static final boolean canArmorStand(ArmorStand armorStand) {
      return armorStand.isInvisible() && armorStand.isCustomNameVisible();
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled()
         && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
         && (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.DWARVEN_MINES)) {
         Vec3 vec = MinecraftAccessor.getPlayer().position();
         double value = 12.0;
         AABB bounds = new AABB(
            vec.x - value - (double)1,
            vec.y - value - (double)1,
            vec.z - value - (double)1,
            vec.x + value + (double)1,
            vec.y + value + (double)1,
            vec.z + value + (double)1
         );
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         List list = SequencesKt.toList(
            SequencesKt.filter(
               SequencesKt.filter(
                  SequencesKt.filter(SequencesKt.filter(sequence, MineshaftPortalHiderFeature.PrimaryArmorStandFilter.INSTANCE), new MineshaftPortalHiderFeature.CurrentArmorStandFilter(vec, value)),
                  ((kotlin.jvm.functions.Function1) armorStand -> MineshaftPortalHiderFeature.canArmorStand((ArmorStand) armorStand))
               ),
               ((kotlin.jvm.functions.Function1) armorStand -> MineshaftPortalHiderFeature.hasArmorStand((ArmorStand) armorStand))
            )
         );
         List list2;
         if (EnterMineshaftsFeature.INSTANCE.isMineshaftsReady()) {
            Iterable iterable = list;
            Collection list3 = new ArrayList();

            for (Object item : iterable) {
               ArmorStand armorStand2 = (ArmorStand)item;
               if (MineshaftStateTracker.INSTANCE
                  .canHandleLabel(NebulaRuntime.parseTextSecondary(armorStand2.getCustomName().getString()), MinecraftAccessor.getPlayer().getName().getString())) {
                  list3.add(item);
               }
            }

            list2 = (List)list3;
         } else {
            list2 = CollectionsKt.emptyList();
         }

         List list4 = list2;
         Iterable iterable2 = list;
         Collection list5 = new ArrayList();

         for (Object item2 : iterable2) {
            ArmorStand armorStand3 = (ArmorStand)item2;
            if (!canItemsNow(list4, armorStand3)) {
               list5.add(item2);
            }
         }

         Iterable iterable3 = (List)list5;

         for (Object item3 : iterable3) {
            ArmorStand armorStand4 = (ArmorStand)item3;
            Vec3 vec2 = armorStand4.position();
            double value2 = 1.5;
            AABB bounds2 = new AABB(
               vec2.x - value2 - (double)1,
               vec2.y - value2 - (double)1,
               vec2.z - value2 - (double)1,
               vec2.x + value2 + (double)1,
               vec2.y + value2 + (double)1,
               vec2.z + value2 + (double)1
            );
            Sequence sequence2 = MobHeadTextureUtil.resolveSequenceForBounds(bounds2);
            Sequence sequence3 = SequencesKt.filter(
               SequencesKt.filter(SequencesKt.filter(sequence2, MineshaftPortalHiderFeature.ArmorStandFilter.INSTANCE), new MineshaftPortalHiderFeature.ActiveArmorStandFilter(vec2, value2)),
               ((kotlin.jvm.functions.Function1) armorStand -> MineshaftPortalHiderFeature.canItems(list4, (ArmorStand) armorStand))
            );

            for (Object item4 : KotlinResultUtils.iterable(sequence3)) {
               ArmorStand armorStand5 = (ArmorStand)item4;
               armorStand5.remove(RemovalReason.DISCARDED);
            }

            armorStand4.remove(RemovalReason.DISCARDED);
         }
      }
   }


   private static final boolean canItemsNow(List list, ArmorStand armorStand) {
      Iterable iterable = list;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         for (Object item : iterable) {
            ArmorStand armorStand2 = (ArmorStand)item;
            if ((double)armorStand2.distanceTo(armorStand) <= 1.5) {
               return true;
            }
         }

         flag = false;
      }

      return flag;
   }




   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   public static final boolean hasArmorStand(ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            String str = NebulaRuntime.parseTextSecondary(text);
            if (str != null) {
               String text2 = str;
               return text2.endsWith("'s Mineshaft Portal")
                  || Objects.equals(text2, "Click to enter!");
            }
         }
      }

      return false;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mineshaftPortalHiderCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(MineshaftPortalHiderFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }


   public static final class ArmorStandFilter implements Function1 {
      public static final MineshaftPortalHiderFeature.ArmorStandFilter INSTANCE = new MineshaftPortalHiderFeature.ArmorStandFilter();

      public final Boolean canStandFilter(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStandFilter(obj);
      }
   }

   public static final class ActiveArmorStandFilter implements Function1 {
      public final Vec3 targetPosition;
      public final double threshold;

      public ActiveArmorStandFilter(Vec3 targetPosition2, double threshold2) {
         this.targetPosition = targetPosition2;
         this.threshold = threshold2;
      }

      public final Boolean computeEntity(Entity entity) {
         return entity.position().distanceTo(this.targetPosition) < this.threshold;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeEntity((Entity)obj);
      }
   }

   public static final class CurrentArmorStandFilter implements Function1 {
      public final Vec3 targetPosition;
      public final double threshold;

      public CurrentArmorStandFilter(Vec3 targetPosition2, double threshold2) {
         this.targetPosition = targetPosition2;
         this.threshold = threshold2;
      }

      public final Boolean computeEntity(Entity entity) {
         return entity.position().distanceTo(this.targetPosition) < this.threshold;
      }

      @Override
      public Object invoke(Object obj) {
         return this.computeEntity((Entity)obj);
      }
   }

   public static final class PrimaryArmorStandFilter implements Function1 {
      public static final MineshaftPortalHiderFeature.PrimaryArmorStandFilter INSTANCE = new MineshaftPortalHiderFeature.PrimaryArmorStandFilter();

      public final Boolean canStandFilter(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canStandFilter(obj);
      }
   }
}
