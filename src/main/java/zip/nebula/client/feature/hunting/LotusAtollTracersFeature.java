package zip.nebula.client.feature.hunting;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.assets.IconSource;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.render.WorldRender3D;

import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.animal.turtle.Turtle;
public final class LotusAtollTracersFeature implements FeatureBase {
   public static final LotusAtollTracersFeature INSTANCE = new LotusAtollTracersFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(LotusAtollTracersFeature.class, "selectedEntities", "getSelectedEntities()[I", 0),
         new PropertyReference1Impl(LotusAtollTracersFeature.class, "showTracers", "getShowTracers()Z", 0)
      };
   public static final SettingCategory helpersCategory = ConfigManager.getOrCreateCategoryWithDefaults(HuntingModule.INSTANCE.getConfigManager(), "Helpers", null, 2, null);
   public static final String[] TEXT_ARRAY;
   public static final OrderableMultiSelectSetting selectedEntitiesDelegate;
   public static final ToggleSetting showTracersSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Lotus Atoll Tracers", null, null, null, 28, null);
   public static Map entriesByKey = MapsKt.emptyMap();
   public static final Map ENTRIES_BY_KEY;

   private Color resolveColor(String str) {
      switch (str.hashCode()) {
         case -1793183023:
            if (str.equals("Tewtil")) {
               return new Color(71, 191, 74);
            }
            break;
         case -713963417:
            if (str.equals("Lotusfish")) {
               return new Color(187, 191, 191);
            }
            break;
         case -630092439:
            if (str.equals("Flipflopper")) {
               return new Color(174, 194, 214);
            }
            break;
         case 73609609:
            if (str.equals("Lotum")) {
               return new Color(255, 127, 127);
            }
            break;
         case 954363548:
            if (str.equals("Seashine")) {
               return new Color(49, 159, 159);
            }
      }

      return Color.CYAN;
   }



   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (!this.shouldAtollTracers()) {
         this.updateAtollTracers();
      } else {
         int[] selectedEntities = this.getSelectedEntities();
         Collection set = new HashSet();
         int idx = 0;

         for (int i = selectedEntities.length; idx < i; idx++) {
            int index = selectedEntities[idx];
            set.add(TEXT_ARRAY[index]);
         }

         HashSet set2 = (HashSet)set;
         entriesByKey = MapsKt.toMap(SequencesKt.mapNotNull(MobHeadTextureUtil.getSequence(), ((kotlin.jvm.functions.Function1) entity -> LotusAtollTracersFeature.resolvePairValue(set2, (Entity) entity))));
      }
   }



   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.shouldAtollTracers() && this.getShowTracers()) {
         Map map = entriesByKey;

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            Entity key = (Entity)entry.getKey();
            Color value = (Color)entry.getValue();
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE, render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(key, render3DEvent.getTickDelta()).getCenter(), value, 2.0, false, 8, null
            );
         }
      }
   }

   public static final Pair resolvePairValue(HashSet set, Entity entity) {
      String str = INSTANCE.formatText(entity);
      if (str != null) {
         String text = str;
         str = set.contains(text) ? text : null;
         if (str != null) {
            String text2 = str;
            return TuplesKt.to(entity, INSTANCE.resolveColor(text2));
         }
      }

      return null;
   }

   @Subscribe
   public final void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
      if (this.shouldAtollTracers()) {
         Color color = (Color)entriesByKey.get(entityRenderStateEvent.getEntity());
         if (color != null) {
            Color color2 = color;
            EntityOutlineRenderer.processEntityRenderState(
               entityRenderStateEvent.getRenderState(), new EntityOutlineStyle(color2.getRGB(), new EntityOutlineEffect.Stroke(2.0F, 0.0F, 2, null), true)
            );
         }
      }
   }


   private boolean shouldAtollTracers() {
      return this.getSelectedEntities().length != 0 && !MacroLifecycleManager.INSTANCE.hasState() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.LOTUS_ATOLL;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return helpersCategory;
   }











   private void updateAtollTracers() {
      if (!entriesByKey.isEmpty()) {
         entriesByKey = MapsKt.emptyMap();
      }
   }

   static {
String[] strs = new String[]{"Lotusfish", "Flipflopper", "Seashine", "Lotum", "Tewtil"};
      TEXT_ARRAY = strs;
      selectedEntitiesDelegate = FeatureBase.multiSelectorSettingWithDefaults(
         INSTANCE,
         new int[0],
         "Lotus Atoll ESP",
         "Select critters to highlight",
         TEXT_ARRAY,
         CollectionsKt.listOf(new IconSource("lotus_atoll")),
         null,
         null,
         96,
         null
      );
      Pair[] pairs = new Pair[]{
         TuplesKt.to("Lotusfish", 250.0),
         TuplesKt.to("Flipflopper", 500.0),
         TuplesKt.to("Seashine", 1000.0),
         TuplesKt.to("Lotum", 4.0),
         TuplesKt.to("Tewtil", 250.0)
      };
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
   }

   private int[] getSelectedEntities() {
      return (int[])selectedEntitiesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateAtollTracers();
   }

   public final String formatText(Entity entity) {
      if (!entity.isAlive()) {
         return null;
      } else {
         return switch ((Object) (entity)) {
         case TropicalFish _ -> "Lotusfish";
         case Dolphin _ -> "Flipflopper";
         case GlowSquid _ -> MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity)entity) == KotlinReflectBridge.unboxDouble(MapsKt.getValue(ENTRIES_BY_KEY, "Seashine")) ? "Seashine" : null;
         case Frog _ -> {
               String str = "Lotum";
               yield MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity)entity) == ((Number)MapsKt.getValue(ENTRIES_BY_KEY, "Lotum")).doubleValue() ? str : null;
            }
         case Turtle _ -> "Tewtil";
         case null, default -> null;
      };
      }
   }

   private boolean getShowTracers() {
      return (Boolean)showTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

}
