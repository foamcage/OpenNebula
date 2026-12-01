package zip.nebula.client.feature.rift.crux;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.LivingEntity;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;

public final class CruxEspFeature implements FeatureBase {
   public static final CruxEspFeature INSTANCE = new CruxEspFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory cruxEspCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Crux ESP", null, 2, null);
   public static final Set TRACKED_SET = CollectionsKt.toSet(RiftCruxMobType.getEntries());
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Crux ESP", "Highlights crux mobs through walls, each mob in its own color.", null, null, 24, null
   );
   public static final ToggleSetting tracersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Crux Tracers", null, ((kotlin.jvm.functions.Function0) CruxEspFeature::shouldCruxEspCached), null, 20, null
   );
   public static final ColorSetting shyColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.GRAY, "Shy Color", null, ((kotlin.jvm.functions.Function0) CruxEspFeature::shouldCruxEspDirect), null, 20, null
   );
   public static final ColorSetting shadowColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.BLACK, "Shadow Color", null, ((kotlin.jvm.functions.Function0) CruxEspFeature::shouldCruxEspNext), null, 20, null
   );
   public static final ColorSetting voltColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.YELLOW, "Volt Color", null, ((kotlin.jvm.functions.Function0) CruxEspFeature::shouldCruxEspFast), null, 20, null
   );
   public static final ColorSetting scribeColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.ORANGE, "Scribe Color", null, ((kotlin.jvm.functions.Function0) CruxEspFeature::shouldCruxEspActive), null, 20, null
   );
   public static final ColorSetting frozilleColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.BLUE, "Frozille Color", null, ((kotlin.jvm.functions.Function0) CruxEspFeature::shouldCruxEsp), null, 20, null
   );
   public static final ColorSetting splatterColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.RED, "Splatter Color", null, ((kotlin.jvm.functions.Function0) CruxEspFeature::shouldCruxEspNow), null, 20, null
   );
   public static final ColorSetting puffColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.CYAN, "Puff Color", null, ((kotlin.jvm.functions.Function0) CruxEspFeature::shouldCruxEspSafe), null, 20, null
   );
   public static List items = CollectionsKt.emptyList();

   private Color getShadowColor() {
      return (Color)shadowColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final boolean shouldCruxEsp() {
      return !INSTANCE.getEnabled();
   }

   private AABB collectBounds(LivingEntity livingEntity, float floatVal) {
      if (!(livingEntity instanceof ArmorStand)) {
         Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(livingEntity, floatVal).add(0.0, (double)livingEntity.getEyeHeight(), 0.0);
         return AABB.ofSize(vec, 0.65, 0.65, 0.65);
      } else {
         boolean isSmall = ((ArmorStand)livingEntity).isSmall();
         Vec3 vec2 = MobHeadTextureUtil.resolveVecForEntity(livingEntity, floatVal).add(0.0, isSmall ? 0.93 : 1.74, 0.0);
         double value = isSmall ? 0.5 : 0.65;
         return AABB.ofSize(vec2, value, value, value);
      }
   }

   private Color getPuffColor() {
      return (Color)puffColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }



   public static final boolean shouldCruxEspNow() {
      return !INSTANCE.getEnabled();
   }



   private Color getSplatterColor() {
      return (Color)splatterColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled()) {
         Iterable iterable = items;

         for (Object item : iterable) {
            Pair pair = (Pair)item;
            LivingEntity livingEntity = (LivingEntity)pair.component1();
            RiftCruxMobType riftCruxMobType = (RiftCruxMobType)pair.component2();
            if (livingEntity.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity)) {
               Color color = INSTANCE.resolveColor(riftCruxMobType);
               AABB bounds = INSTANCE.collectBounds(livingEntity, render3DEvent.getTickDelta());
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE, render3DEvent, bounds, ColorUtil.withAlpha(color, color.getAlpha() / 2), color, 0.0, false, false, 8, null
               );
               if (INSTANCE.getTracers()) {
                  WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds.getCenter(), color, 0.0, false, 12, null);
               }
            }
         }
      }
   }


   private Color getVoltColor() {
      return (Color)voltColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return cruxEspCategory;
   }











   private boolean getTracers() {
      return (Boolean)tracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean shouldCruxEspSafe() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldCruxEspDirect() {
      return !INSTANCE.getEnabled();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CruxEspFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(CruxEspFeature.class, "tracers", "getTracers()Z", 0),
         new PropertyReference1Impl(CruxEspFeature.class, "shyColor", "getShyColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CruxEspFeature.class, "shadowColor", "getShadowColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CruxEspFeature.class, "voltColor", "getVoltColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CruxEspFeature.class, "scribeColor", "getScribeColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CruxEspFeature.class, "frozilleColor", "getFrozilleColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CruxEspFeature.class, "splatterColor", "getSplatterColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CruxEspFeature.class, "puffColor", "getPuffColor()Ljava/awt/Color;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      items = CollectionsKt.emptyList();
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      items = this.getEnabled() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT
         ? CruxMobScanner.INSTANCE.scanNearbyCruxMobs(128.0, TRACKED_SET)
         : CollectionsKt.emptyList();
   }

   private Color getScribeColor() {
      return (Color)scribeColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private Color getFrozilleColor() {
      return (Color)frozilleColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public static final boolean shouldCruxEspFast() {
      return !INSTANCE.getEnabled();
   }

   private Color getShyColor() {
      return (Color)shyColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean shouldCruxEspCached() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldCruxEspActive() {
      return !INSTANCE.getEnabled();
   }

   private Color resolveColor(RiftCruxMobType riftCruxMobType) {
      return switch (riftCruxMobType) {
         case SHY -> this.getShyColor();
         case SHADOW -> this.getShadowColor();
         case VOLT -> this.getVoltColor();
         case SCRIBE -> this.getScribeColor();
         case FROZILLE -> this.getFrozilleColor();
         case SPLATTER -> this.getSplatterColor();
         case PUFF -> this.getPuffColor();
         default -> throw new NoWhenBranchMatchedException();
      };
   }


   public static final boolean shouldCruxEspNext() {
      return !INSTANCE.getEnabled();
   }

   
}
