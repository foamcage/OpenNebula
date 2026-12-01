package zip.nebula.client.feature.hunting;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.entity.animal.panda.Panda;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.entity.animal.dolphin.Dolphin;
import net.minecraft.world.entity.animal.fish.Cod;
import net.minecraft.world.entity.animal.fish.Pufferfish;
import net.minecraft.world.entity.animal.fish.Salmon;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.animal.squid.GlowSquid;
import net.minecraft.world.entity.animal.turtle.Turtle;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Phantom;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.monster.hoglin.Hoglin;
public final class MoongladeMarshTracersFeature implements FeatureBase {
   public static final MoongladeMarshTracersFeature INSTANCE = new MoongladeMarshTracersFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory helpersCategory = ConfigManager.getOrCreateCategoryWithDefaults(HuntingModule.INSTANCE.getConfigManager(), "Helpers", null, 2, null);
   public static final String[] TEXT_ARRAY;
   public static final OrderableMultiSelectSetting selectedEntitiesDelegate;
   public static final ToggleSetting showTracersSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Moonglade Marsh Tracers", null, null, null, 28, null);
   public static List items = CollectionsKt.emptyList();
   public static final Map ENTRIES_BY_KEY;

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!this.shouldSelectedEntities()) {
         this.updateSelectedEntities();
      } else {
         int[] selectedEntities = this.getSelectedEntities();
         Collection set = new HashSet();
         int idx = 0;

         for (int i = selectedEntities.length; idx < i; idx++) {
            int index = selectedEntities[idx];
            set.add(TEXT_ARRAY[index]);
         }

         HashSet set2 = (HashSet)set;
         items = SequencesKt.toList(SequencesKt.mapNotNull(MobHeadTextureUtil.getSequence(), ((kotlin.jvm.functions.Function1) entity -> MoongladeMarshTracersFeature.resolvePairValue(set2, (Entity) entity))));
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateSelectedEntities();
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.shouldSelectedEntities()) {
         Iterable iterable = items;

         for (Object item : iterable) {
            Pair pair = (Pair)item;
            Entity entity = (Entity)pair.component1();
            Color color = (Color)pair.component2();
            AABB bounds;
            if (!entity.getBoundingBox().hasNaN() && !(entity.getBoundingBox().getSize() < 0.25)) {
               bounds = MobHeadTextureUtil.resolveBoundsForEntity(entity, render3DEvent.getTickDelta());
            } else {
               Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(entity, render3DEvent.getTickDelta());
               bounds = new AABB(vec, vec).inflate(0.25);
            }

            AABB bounds2 = bounds;
            Color color2 = ColorUtil.withAlpha(color, 50);
            Color color3 = ColorUtil.withAlpha(color, 120);
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds2, color2, color3, 0.0, false, false, 8, null);
            if (INSTANCE.getShowTracers()) {
               WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds2.getCenter(), color, 0.0, false, 12, null);
            }
         }
      }
   }

   public final String formatText(Entity entity) {
      if (!entity.isAlive()) {
         return null;
      } else {
         return switch ((Object) (entity)) {
         case TropicalFish _ -> {
               switch (((TropicalFish)entity).getPatternColor()) {
                  case LIGHT_BLUE:
                     yield "Azure";
                  case GREEN:
                     yield "Verdant";
                  default:
                     yield null;
               }
            }
         case Cod _ -> "Cod";
         case Salmon _ -> "Salmon";
         case Axolotl _ -> "Coralot";
         case Dolphin _ -> "Joydive";
         case GlowSquid _ -> "Lumisquid";
         case Turtle _ -> "Shellwise";
         case Pufferfish _ -> "Spike";
         case Phantom _ -> {
               String str = "Phanpyre / Phanflare / Dreadwing";
               yield Intrinsics.areEqual(MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity)entity), (Double)MapsKt.getValue(ENTRIES_BY_KEY, "Phanpyre")) ? str : null;
            }
         case ArmorStand _ -> this.canArmorStand((ArmorStand)entity) ? "Invisibug" : null;
         case Shulker _ -> "Hideonleaf";
         case Frog _ -> {
               String text = "Mossybit";
               yield Intrinsics.areEqual(MobHeadTextureUtil.resolveDistanceForEntity((LivingEntity)entity), (Double)MapsKt.getValue(ENTRIES_BY_KEY, "Mossybit")) ? text : null;
            }
         case Panda _ -> ((Panda)entity).isBrown() ? "Mochibear" : "Bambuleaf";
         case Endermite _ -> "Honeymite";
         case Hoglin _ -> "Honeyhog";
         case Sniffer _ -> {
               String text2 = "Hewver";
               yield ((Sniffer)entity).isBaby() ? text2 : null;
            }
         case Bat _ -> "Murkbat";
         case null, default -> null;
      };
      }
   }

   private void updateSelectedEntities() {
      if (!items.isEmpty()) {
         items = CollectionsKt.emptyList();
      }
   }


   private boolean shouldSelectedEntities() {
      return this.getSelectedEntities().length != 0 && !MacroLifecycleManager.INSTANCE.hasState() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA;
   }




   private int[] getSelectedEntities() {
      return (int[])selectedEntitiesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return helpersCategory;
   }


   private Color resolveColor(String str) {
      switch (str.hashCode()) {
         case -2136731031:
            if (str.equals("Hewver")) {
               return Color.YELLOW;
            }
            break;
         case -1825840498:
            if (str.equals("Salmon")) {
               return new Color(84, 115, 90);
            }
            break;
         case -1675648586:
            if (str.equals("Coralot")) {
               return new Color(251, 193, 227);
            }
            break;
         case -1218483596:
            if (str.equals("Murkbat")) {
               return new Color(91, 64, 89);
            }
            break;
         case -1154554465:
            if (str.equals("Hideonleaf")) {
               return new Color(60, 75, 29);
            }
            break;
         case -1107805363:
            if (str.equals("Lumisquid")) {
               return new Color(49, 159, 159);
            }
            break;
         case -908319841:
            if (str.equals("Bambuleaf")) {
               return Color.BLACK;
            }
            break;
         case -810649002:
            if (str.equals("Mochibear")) {
               return new Color(227, 227, 227);
            }
            break;
         case -487287116:
            if (str.equals("Shellwise")) {
               return new Color(48, 114, 63);
            }
            break;
         case -444171091:
            if (str.equals("Phanpyre / Phanflare / Dreadwing")) {
               return new Color(80, 97, 164);
            }
            break;
         case -391823547:
            if (str.equals("Honeyhog")) {
               return new Color(170, 85, 85);
            }
            break;
         case -111637354:
            if (str.equals("Mossybit")) {
               return new Color(100, 145, 46);
            }
            break;
         case 67928:
            if (str.equals("Cod")) {
               return new Color(214, 197, 173);
            }
            break;
         case 63779439:
            if (str.equals("Azure")) {
               return new Color(57, 176, 215);
            }
            break;
         case 80093158:
            if (str.equals("Spike")) {
               return new Color(252, 229, 188);
            }
            break;
         case 102162598:
            if (str.equals("Invisibug")) {
               return Color.WHITE;
            }
            break;
         case 248461224:
            if (str.equals("Joydive")) {
               return new Color(174, 194, 214);
            }
            break;
         case 738515624:
            if (str.equals("Honeymite")) {
               return new Color(56, 40, 73);
            }
            break;
         case 2015806726:
            if (str.equals("Verdant")) {
               return new Color(87, 115, 20);
            }
      }

      return Color.CYAN;
   }










   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(MoongladeMarshTracersFeature.class, "selectedEntities", "getSelectedEntities()[I", 0),
         new PropertyReference1Impl(MoongladeMarshTracersFeature.class, "showTracers", "getShowTracers()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{
         "Azure",
         "Verdant",
         "Cod",
         "Salmon",
         "Coralot",
         "Joydive",
         "Lumisquid",
         "Shellwise",
         "Spike",
         "Phanpyre / Phanflare / Dreadwing",
         "Invisibug",
         "Hideonleaf",
         "Mossybit",
         "Bambuleaf",
         "Mochibear",
         "Honeymite",
         "Honeyhog",
         "Hewver",
         "Murkbat"
      };
      TEXT_ARRAY = strs;
      selectedEntitiesDelegate = FeatureBase.multiSelectorSettingWithDefaults(
         INSTANCE,
         new int[0],
         "Moonglade Marsh ESP",
         "Select critters to highlight",
         TEXT_ARRAY,
         CollectionsKt.listOf(new IconSource("moonglade_marsh")),
         null,
         null,
         96,
         null
      );
      Pair[] pairs = new Pair[]{
         TuplesKt.to("Azure", null),
         TuplesKt.to("Verdant", null),
         TuplesKt.to("Cod", null),
         TuplesKt.to("Salmon", 3.0),
         TuplesKt.to("Coralot", null),
         TuplesKt.to("Joydive", 200.0),
         TuplesKt.to("Lumisquid", 400.0),
         TuplesKt.to("Shellwise", null),
         TuplesKt.to("Spike", 150.0),
         TuplesKt.to("Phanpyre", 200.0),
         TuplesKt.to("Phanflare", 200.0),
         TuplesKt.to("Dreadwing", 200.0),
         TuplesKt.to("Invisibug", 300.0),
         TuplesKt.to("Hideonleaf", null),
         TuplesKt.to("Mossybit", 250.0),
         TuplesKt.to("Bambuleaf", null),
         TuplesKt.to("Mochibear", null),
         TuplesKt.to("Honeymite", 20000.0),
         TuplesKt.to("Honeyhog", 2500.0),
         TuplesKt.to("Hewver", 50000.0),
         TuplesKt.to("Woodlouse", 1000.0),
         TuplesKt.to("Stag Beetle", 5000.0),
         TuplesKt.to("Murkbat", 25000.0)
      };
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
   }

   private boolean getShowTracers() {
      return (Boolean)showTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final boolean canArmorStand(ArmorStand armorStand) {
      if (armorStand.isAlive()
         && armorStand.tickCount > 5
         && !armorStand.isRemoved()
         && armorStand.isInvisible()
         && armorStand.isSilent()
         && armorStand.isMarker()
         && Intrinsics.areEqual(MobHeadTextureUtil.resolveDistanceForEntity(armorStand), (Double)MapsKt.getValue(ENTRIES_BY_KEY, "Invisibug"))) {
         Iterable ENUM_ENTRIES = MoongladeMarshTracersFeature.EntityEntriesCache.ENUM_ENTRIES;
         boolean flag;
         if (ENUM_ENTRIES instanceof Collection && ((Collection)ENUM_ENTRIES).isEmpty()) {
            flag = true;
         } else {
            Iterator it = ENUM_ENTRIES.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               EquipmentSlot equipmentSlot = (EquipmentSlot)obj;
               if (!armorStand.getItemBySlot(equipmentSlot).isEmpty()) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag
            && Objects.equals(armorStand.getName().getString(), "Armor Stand")
            && Objects.equals(armorStand.getDisplayName().getString(), "Armor Stand")
            && armorStand.getCustomName() == null
            && !armorStand.isCustomNameVisible()
            && !armorStand.isInLiquid()) {
            return true;
         }
      }

      return false;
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

   public static final class EntityEntriesCache {
      public static final EnumEntries ENUM_ENTRIES = EnumEntriesKt.enumEntries(EquipmentSlot.values());
   }

   
}
