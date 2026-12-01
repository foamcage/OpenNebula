package zip.nebula.client.feature.visuals.overlay;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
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
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class CustomEspFeature implements FeatureBase {
   public static final CustomEspFeature INSTANCE = new CustomEspFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory customEspCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Custom ESP", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Custom ESP", null, null, null, 28, null);
   public static final ToggleSetting highlightPlayersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Highlight Players", null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveFinal), null, 20, null
   );
   public static final DropdownSetting matchModeDelegate;
   public static final StringListSetting nametagPatternsSetting = FeatureBase.listSettingWithDefaults(
      INSTANCE,
      CollectionsKt.emptyList(),
      "Nametag Patterns",
      "Supports partial matches (e.g. \"glacite\" \"walkers\"...",
      32,
      64,
      ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveLocal),
      null,
      64,
      null
   );
   public static final StringListSetting entityTypePatternsSetting = FeatureBase.listSettingWithDefaults(
      INSTANCE,
      CollectionsKt.emptyList(),
      "Entity Type Patterns",
      "Minecraft entity type IDs (e.g. zombie, skeleton, spider)",
      32,
      64,
      ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactive),
      null,
      64,
      null
   );
   public static final DropdownSetting renderTypeDelegate;
   public static final ColorSetting colorSidesSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(0, 255, 100, 60), "Sides Color", null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveShared), null, 20, null
   );
   public static final ColorSetting colorEdgesSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(0, 255, 100, 200), "Edges Color", null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactivePrimary), null, 20, null
   );
   public static final SliderSetting edgesWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Edges Width", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveDerived), null, 324, null
   );
   public static final ColorSetting outlineColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(0, 255, 100, 255), "Outline Color", null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveDeferred), null, 20, null
   );
   public static final SliderSetting outlineThicknessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2.0, "Outline Thickness", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveNext), null, 324, null
   );
   public static final SliderSetting outlineInnerThicknessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Outline Inner Thickness", null, 0.0, 5.0, 1, null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactivePending), null, 324, null
   );
   public static final ColorSetting glowColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(0, 255, 100, 255), "Glow Color", null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveCurrent), null, 20, null
   );
   public static final SliderSetting glowRadiusSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 16, "Glow Radius", null, 1, 32, 0, null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveSecondary), null, 356, null
   );
   public static final SliderSetting glowIntensitySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Glow Intensity", null, 0.1, 4.0, 1, null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveAux), null, 324, null
   );
   public static final SliderSetting glowFalloffSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2.0, "Glow Falloff", null, 0.1, 8.0, 1, null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveExtra), null, 324, null
   );
   public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Render Through Walls", null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveScoped), null, 20, null
   );
   public static final ToggleSetting showTracersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Show Tracers", null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveFallback), null, 20, null
   );
   public static final ToggleSetting labelsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Labels", null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveCached), null, 20, null
   );
   public static final SliderSetting labelScaleSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Label Scale", null, 0.3, 3.0, 1, null, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveAlt), null, 324, null
   );
   public static final Map lookupMap = new LinkedHashMap();

   private List getEntityTypePatterns() {
      return (List)entityTypePatternsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private Number getLabelScale() {
      return (Number)labelScaleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
   }


   public static final boolean isInactive() {
      return !INSTANCE.getEnabled() || INSTANCE.getMatchMode() == 0;
   }

   private boolean getShowTracers() {
      return (Boolean)showTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
   }

   public static final boolean matchesEntity(LivingEntity livingEntity) {
      return !(livingEntity instanceof Player) || (!MobHeadTextureUtil.matchesPlayerPrimary(livingEntity instanceof Player ? (Player)livingEntity : null));
   }

   private Number getGlowFalloff() {
      return (Number)glowFalloffSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
   }

   private Number getOutlineThickness() {
      return (Number)outlineThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 0;
   }



   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }


   public static final boolean isInactiveFallback() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveExtra() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }

   private Number getEdgesWidth() {
      return (Number)edgesWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private Color getOutlineColor() {
      return (Color)outlineColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   private Number getGlowIntensity() {
      return (Number)glowIntensitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
   }

   private boolean getThroughWalls() {
      return (Boolean)throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
   }

   private Color getGlowColor() {
      return (Color)glowColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   private void updateState() {
      Iterable nametagPatterns = this.getNametagPatterns();
      Collection list = new ArrayList();

      for (Object item : nametagPatterns) {
         String str = (String)item;
         if (!StringsKt.isBlank(str)) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      if (!list2.isEmpty()) {
         Sequence sequence = MobHeadTextureUtil.getSequence();
         Sequence sequence2 = SequencesKt.filter(
            SequencesKt.filter(SequencesKt.filter(sequence, CustomEspFeature.ConsumerCallbackPrimary.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> CustomEspFeature.matchesEntityPrimary((LivingEntity) livingEntity))),
            ((kotlin.jvm.functions.Function1) livingEntity -> CustomEspFeature.matchesEntity((LivingEntity) livingEntity))
         );

         for (Object item2 : KotlinResultUtils.iterable(sequence2)) {
            LivingEntity livingEntity2 = (LivingEntity)item2;

            for (ArmorStand armorStand : ((Iterable<ArmorStand>)(KotlinResultUtils.iterable(MobHeadTextureUtil.resolveSequenceForEntity(livingEntity2))))) {
               Component customName = armorStand.getCustomName();
               if (customName != null) {
                  String text = customName.getString();
                  if (text != null) {
                     String text2 = NebulaRuntime.parseTextSecondary(text);
                     if (text2 != null) {
                        String text3 = text2;
                        if (NebulaRuntime.isCharSequenceAlt(text3, list2, true)) {
                           lookupMap.put(livingEntity2.getId(), new CustomEspFeature.ESPTarget(livingEntity2, text3));
                           break;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private Number getGlowRadius() {
      return (Number)glowRadiusSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   private void updateStatePrimary() {
      Iterable entityTypePatterns = this.getEntityTypePatterns();
      Collection list = new ArrayList();

      for (Object item : entityTypePatterns) {
         String str = (String)item;
         if (!StringsKt.isBlank(str)) {
            list.add(item);
         }
      }

      entityTypePatterns = (List)list;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entityTypePatterns, 10));

      for (Object item2 : entityTypePatterns) {
         String text = (String)item2;
         list.add(text.toLowerCase(Locale.ROOT));
      }

      List list2 = (List)list;
      if (!list2.isEmpty()) {
         Sequence sequence = SequencesKt.filter(
            SequencesKt.filter(SequencesKt.filter(MobHeadTextureUtil.getSequence(), ((kotlin.jvm.functions.Function1) entity -> CustomEspFeature.matchesEntityPrimaryAlt((Entity) entity))), ((kotlin.jvm.functions.Function1) entity -> CustomEspFeature.matchesEntityAlt((Entity) entity))),
            ((kotlin.jvm.functions.Function1) entity -> CustomEspFeature.matchesEntitySecondary((Entity) entity))
         );

         for (Object item3 : KotlinResultUtils.iterable(sequence)) {
            Entity entity2 = (Entity)item3;
            String path = BuiltInRegistries.ENTITY_TYPE.getKey(entity2.getType()).getPath();
            Iterable iterable = list2;
            boolean matched;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               matched = false;
            } else {
               Iterator it = iterable.iterator();

               matched = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  String text2 = (String)obj;
                  if (path.contains(text2)) {
                     matched = true;
                     break;
                  }
               }
            }

            if (matched) {
               lookupMap.put(entity2.getId(), new CustomEspFeature.ESPTarget(entity2, path));
            }
         }
      }
   }

   private Number getOutlineInnerThickness() {
      return (Number)outlineInnerThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   public static final boolean matchesPlayer(Player player) {
      return player != MinecraftAccessor.getPlayer() && player.isAlive() && MobHeadTextureUtil.matchesEntityAlt(player) && MobHeadTextureUtil.matchesPlayerPrimary(player);
   }

   private List getNametagPatterns() {
      return (List)nametagPatternsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private Color getColorSides() {
      return (Color)colorSidesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   @Subscribe
   private void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
      if (this.getEnabled() && this.getRenderType() != 0) {
         CustomEspFeature.ESPTarget espTarget = (CustomEspFeature.ESPTarget)lookupMap.get(entityRenderStateEvent.getEntity().getId());
         if (espTarget != null) {
            CustomEspFeature.ESPTarget espTarget2 = espTarget;
            if (espTarget2.getEntity() == entityRenderStateEvent.getEntity() && entityRenderStateEvent.getEntity().isAlive()) {
               EntityOutlineStyle entityOutlineStyle;
               switch (this.getRenderType()) {
                  case 1:
                     entityOutlineStyle = new EntityOutlineStyle(this.getOutlineColor().getRGB(), new EntityOutlineEffect.Stroke(this.getOutlineThickness().floatValue(), this.getOutlineInnerThickness().floatValue()), this.getThroughWalls());
                     break;
                  case 2:
                     entityOutlineStyle = new EntityOutlineStyle(this.getGlowColor().getRGB(), new EntityOutlineEffect.Glow(this.getGlowRadius().floatValue(), this.getGlowIntensity().floatValue(), this.getGlowFalloff().floatValue()), this.getThroughWalls());
                     break;
                  default:
                     return;
               }

               EntityOutlineStyle entityOutlineStyle2 = entityOutlineStyle;
               EntityOutlineRenderer.processEntityRenderState(entityRenderStateEvent.getRenderState(), entityOutlineStyle2);
            }
         }
      }
   }

   public static final boolean isInactiveAux() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }

   public static final boolean isInactiveNext() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 1;
   }

   public static final boolean isInactiveAlt() {
      return !INSTANCE.getEnabled() || !INSTANCE.getLabels();
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      lookupMap.clear();
   }

   public static final boolean matchesEntityPrimary(LivingEntity livingEntity) {
      return !(livingEntity instanceof ArmorStand) && livingEntity.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity);
   }

   public static final boolean isInactiveActive() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean matchesEntityAlt(Entity entity) {
      return !lookupMap.containsKey(entity.getId());
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled() && !lookupMap.isEmpty()) {
         if (MinecraftAccessor.getPlayer() != null) {
            for (CustomEspFeature.ESPTarget espTarget : ((Iterable<CustomEspFeature.ESPTarget>)(lookupMap.values()))) {
               Entity entity = espTarget.component2();
               String label = espTarget.getLabel();
               if (entity.isAlive()) {
                  AABB bounds = MobHeadTextureUtil.resolveBoundsForEntity(entity, render3DEvent.getTickDelta());

                  Color color = switch (this.getRenderType()) {
                     case 1 -> this.getOutlineColor();
                     case 2 -> this.getGlowColor();
                     default -> this.getColorEdges();
                  };
                  if (this.getShowTracers()) {
                     WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds.getCenter(), color, 0.0, !this.getThroughWalls(), 4, null);
                  }

                  if (this.getRenderType() == 0) {
                     WorldRender3D.INSTANCE
                        .handleRenderDEvent(
                           render3DEvent, bounds, this.getColorSides(), this.getColorEdges(), this.getEdgesWidth().doubleValue(), !this.getThroughWalls(), !this.getThroughWalls()
                        );
                  }

                  if (this.getLabels()) {
                     Vec3 vec = new Vec3((bounds.minX + bounds.maxX) / 2.0, bounds.maxY + 0.5, (bounds.minZ + bounds.maxZ) / 2.0);
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        vec,
                        NebulaChatLogger.resolveLabelComponent(label),
                        color,
                        !this.getThroughWalls(),
                        this.getLabelScale().doubleValue(),
                        false,
                        0.0F,
                        null,
                        224,
                        null
                     );
                  }
               }
            }
         }
      }
   }

   public static final boolean matchesEntityPrimaryAlt(Entity entity) {
      return entity.isAlive() && MobHeadTextureUtil.matchesEntityAlt(entity) && !(entity instanceof ArmorStand);
   }

   public static final boolean isInactiveCached() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactivePending() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 1;
   }

   public static final boolean isInactiveCurrent() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }

   public static final boolean isInactiveInitial() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveFinal() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveLocal() {
      return !INSTANCE.getEnabled() || INSTANCE.getMatchMode() == 1;
   }

   public static final boolean isInactiveShared() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 0;
   }

   private void updateStateSecondary() {
      Sequence sequence = MobHeadTextureUtil.getSequence();
      sequence = SequencesKt.filter(SequencesKt.filter(sequence, CustomEspFeature.ConsumerCallback.INSTANCE), ((kotlin.jvm.functions.Function1) player -> CustomEspFeature.matchesPlayer((Player) player)));

      for (Object item : KotlinResultUtils.iterable(sequence)) {
         Player player2 = (Player)item;
         Map map = lookupMap;
         Integer id = player2.getId();
         CustomEspFeature.ESPTarget espTarget = new CustomEspFeature.ESPTarget(player2, NebulaRuntime.parseTextSecondary(player2.getName().getString()));
         map.put(id, espTarget);
      }
   }

   public static final boolean isInactiveScoped() {
      return !INSTANCE.getEnabled();
   }


   public static final boolean isInactiveDeferred() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 1;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled()) {
         if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getLevel() != null) {
            lookupMap.clear();
            if (this.getHighlightPlayers()) {
               this.updateStateSecondary();
            }

            if (this.getMatchMode() != 1) {
               this.updateState();
            }

            if (this.getMatchMode() != 0) {
               this.updateStatePrimary();
            }
         }
      }
   }

   private int getMatchMode() {
      return ((Number)matchModeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   private int getRenderType() {
      return ((Number)renderTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5])).intValue();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return customEspCategory;
   }


   public static final boolean isInactiveDerived() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 0;
   }

   public static final boolean matchesEntitySecondary(Entity entity) {
      return !(entity instanceof Player) || (!MobHeadTextureUtil.matchesPlayerPrimary(entity instanceof Player ? (Player)entity : null));
   }

   private boolean getLabels() {
      return (Boolean)labelsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
   }










   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CustomEspFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "highlightPlayers", "getHighlightPlayers()Z", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "matchMode", "getMatchMode()I", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "nametagPatterns", "getNametagPatterns()Ljava/util/List;", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "entityTypePatterns", "getEntityTypePatterns()Ljava/util/List;", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "renderType", "getRenderType()I", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "colorSides", "getColorSides()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "colorEdges", "getColorEdges()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "edgesWidth", "getEdgesWidth()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "outlineColor", "getOutlineColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "outlineThickness", "getOutlineThickness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "outlineInnerThickness", "getOutlineInnerThickness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "glowColor", "getGlowColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "glowRadius", "getGlowRadius()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "glowIntensity", "getGlowIntensity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "glowFalloff", "getGlowFalloff()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "throughWalls", "getThroughWalls()Z", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "showTracers", "getShowTracers()Z", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "labels", "getLabels()Z", 0),
         new PropertyReference1Impl(CustomEspFeature.class, "labelScale", "getLabelScale()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Nametag", "Entity Type", "Both"};
      matchModeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Match Mode", null, strs, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveActive), null, 36, null);
      featureBase = INSTANCE;
      String[] strs2 = new String[]{"Bounding Box", "Outline", "Glow"};
      renderTypeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Render Type", null, strs2, ((kotlin.jvm.functions.Function0) CustomEspFeature::isInactiveInitial), null, 36, null);
   }

   private boolean getHighlightPlayers() {
      return (Boolean)highlightPlayersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private Color getColorEdges() {
      return (Color)colorEdgesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }


   public static final class ConsumerCallback implements Function1 {
      public static final CustomEspFeature.ConsumerCallback INSTANCE = new CustomEspFeature.ConsumerCallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof Player;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class ConsumerCallbackPrimary implements Function1 {
      public static final CustomEspFeature.ConsumerCallbackPrimary INSTANCE = new CustomEspFeature.ConsumerCallbackPrimary();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class ESPTarget {
      public final Entity entity;
      public final String label;

      public ESPTarget(Entity entity2, String label2) {
         this.entity = entity2;
         this.label = label2;
      }

      public final Entity getEntity() {
         return this.entity;
      }

      public final Entity component2() {
         return this.entity;
      }

      public final String getLabel() {
         return this.label;
      }

      @Override
      public String toString() {
         return "ESPTarget(entity=" + this.entity + ", label=" + this.label + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.entity.hashCode();
         return idx * 31 + this.label.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof CustomEspFeature.ESPTarget)) {
            return false;
         } else {
            CustomEspFeature.ESPTarget espTarget = (CustomEspFeature.ESPTarget)other;
            return (Objects.equals(this.entity, espTarget.entity)) && (Objects.equals(this.label, espTarget.label));
         }
      }
   }
}
