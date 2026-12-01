package zip.nebula.client.feature.economy.tracker;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.ChocolateFactoryModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
public final class ChocolateEggsEspFeature implements FeatureBase {
   public static final ChocolateEggsEspFeature INSTANCE = new ChocolateEggsEspFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory eggsCategory = ConfigManager.getOrCreateCategoryWithDefaults(ChocolateFactoryModule.INSTANCE.getConfigManager(), "Eggs", null, 2, null);
   public static final ToggleSetting eggsEspSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Eggs ESP", null, null, null, 28, null);
   public static final HashMap entriesMap = new HashMap();
   public static final HashSet trackedSet = new HashSet();





   private boolean getEggsEsp() {
      return (Boolean)eggsEspSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      entriesMap.clear();
      trackedSet.clear();
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEggsEsp() && !entriesMap.isEmpty()) {
         Map map = entriesMap;
         Map map2 = new LinkedHashMap();

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            if (!((ChocolateEggsEspFeature.EggConfig)entry.getValue()).isClicked()) {
               map2.put(entry.getKey(), entry.getValue());
            }
         }

         for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
            BlockPos key = (BlockPos)entry2.getKey();
            ChocolateEggsEspFeature.EggConfig value = (ChocolateEggsEspFeature.EggConfig)entry2.getValue();
            String name = value.getName();
            Color color = value.getColor();
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE, render3DEvent, new AABB(key), ColorUtil.withAlpha(color, 85), color, 0.0, false, false, 8, null
            );
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               WorldUtils.centerOf(key.above()),
               NebulaChatLogger.resolveLabelComponent(name),
               color,
               false,
               1.0,
               false,
               0.0F,
               null,
               224,
               null
            );
         }
      }
   }


   public static final boolean canHandleHandler(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return eggsCategory;
   }











   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEggsEsp() && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
         SkyBlockProfileTracker.Stage entry2 = SkyBlockProfileTracker.INSTANCE.getEntry();
         SkyBlockProfileTracker.Stage[] stages = new SkyBlockProfileTracker.Stage[]{SkyBlockProfileTracker.Stage.PRIVATE_ISLAND, SkyBlockProfileTracker.Stage.DUNGEON, SkyBlockProfileTracker.Stage.GLACITE_MINESHAFT, SkyBlockProfileTracker.Stage.UNKNOWN};
         if (!NebulaRuntime.isPayloadAlt(entry2, stages)) {
            final kotlin.jvm.functions.Function1 captured1 = armorStand2 -> ChocolateEggsEspFeature.canHandleArmorStand((ArmorStand) armorStand2);
            trackedSet.removeIf(((java.util.function.Predicate) arg -> ChocolateEggsEspFeature.canHandleHandler(captured1, arg)));
            final kotlin.jvm.functions.Function1 captured2 = entry -> ChocolateEggsEspFeature.canHandleEntry((java.util.Map.Entry) entry);
            entriesMap.entrySet().removeIf(((java.util.function.Predicate) arg -> ChocolateEggsEspFeature.canHandleHandlerSecondary(captured2, arg)));
            Sequence sequence = MobHeadTextureUtil.getSequence();
            Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, ChocolateEggsEspFeature.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> ChocolateEggsEspFeature.matchesTrackedSet((ArmorStand) armorStand)));

            for (Object item : KotlinResultUtils.iterable(sequence2)) {
               ArmorStand armorStand3 = (ArmorStand)item;
               BlockPos pos = armorStand3.blockPosition().above(2);
               if (!entriesMap.containsKey(pos)) {
                  String str = MobHeadTextureUtil.resolveLabelForEntity(armorStand3, null, 1, null);
                  if (str != null) {
                     ChocolateEggsEspFeature.EggConfig eggConfig;
                     switch (str.hashCode()) {
                        case -955998654:
                           if (!str.equals(
                              "ewogICJ0aW1lc3RhbXAiIDogMTcxMTQ2MjY0OTcwMSwKICAicHJvZmlsZUlkIiA6ICI3NGEwMzQxNWY1OTI0ZTA4YjMyMGM2MmU1NGE3ZjJhYiIsCiAgInByb2ZpbGVOYW1lIiA6ICJNZXp6aXIiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTVlMzYxNjU4MTlmZDI4NTBmOTg1NTJlZGNkNzYzZmY5ODYzMTMxMTkyODNjMTI2YWNlMGM0Y2M0OTVlNzZhOCIKICAgIH0KICB9Cn0"
                           )) {
                              continue;
                           }

                           eggConfig = new ChocolateEggsEspFeature.EggConfig("Dinner", Color.green, armorStand3);
                           break;
                        case -955976124:
                           if (!str.equals(
                              "ewogICJ0aW1lc3RhbXAiIDogMTcxMTQ2MjU2ODExMiwKICAicHJvZmlsZUlkIiA6ICI3NzUwYzFhNTM5M2Q0ZWQ0Yjc2NmQ4ZGUwOWY4MjU0NiIsCiAgInByb2ZpbGVOYW1lIiA6ICJSZWVkcmVsIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzdhZTZkMmQzMWQ4MTY3YmNhZjk1MjkzYjY4YTRhY2Q4NzJkNjZlNzUxZGI1YTM0ZjJjYmM2NzY2YTAzNTZkMGEiCiAgICB9CiAgfQp9"
                           )) {
                              continue;
                           }

                           eggConfig = new ChocolateEggsEspFeature.EggConfig("Lunch", Color.blue, armorStand3);
                           break;
                        case 2083978041:
                           if (str.equals(
                              "ewogICJ0aW1lc3RhbXAiIDogMTcxMTQ2MjY3MzE0OSwKICAicHJvZmlsZUlkIiA6ICJiN2I4ZTlhZjEwZGE0NjFmOTY2YTQxM2RmOWJiM2U4OCIsCiAgInByb2ZpbGVOYW1lIiA6ICJBbmFiYW5hbmFZZzciLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTQ5MzMzZDg1YjhhMzE1ZDAzMzZlYjJkZjM3ZDhhNzE0Y2EyNGM1MWI4YzYwNzRmMWI1YjkyN2RlYjUxNmMyNCIKICAgIH0KICB9Cn0"
                           )) {
                              eggConfig = new ChocolateEggsEspFeature.EggConfig("Breakfast", Color.orange, armorStand3);
                              break;
                           }
                        default:
                           continue;
                     }

                     ChocolateEggsEspFeature.EggConfig eggConfig2 = eggConfig;
                     entriesMap.put(pos, eggConfig2);
                  }
               }
            }

            return;
         }
      }
   }

   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(ChocolateEggsEspFeature.class, "eggsEsp", "getEggsEsp()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final boolean matchesTrackedSet(ArmorStand armorStand) {
      return !trackedSet.contains(armorStand);
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.getEggsEsp() && !entriesMap.isEmpty()) {
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (str.startsWith("HOPPITY'S HUNT You found")
            || str.startsWith("You have already collected this")) {
            BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
            Iterable entries = entriesMap.entrySet();
            Iterator it = entries.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {
                  Object item = it.next();
                  Entry entry = (Entry)item;
                  if (!(WorldUtils.blockDistance((BlockPos)entry.getKey(), pos) < 6.0)) {
                     continue;
                  }

                  obj = item;
                  break;
               }

            Entry entry2 = (Entry)obj;
            if (entry2 != null) {
               ChocolateEggsEspFeature.EggConfig value = (ChocolateEggsEspFeature.EggConfig)entry2.getValue();
               if (value != null) {
                  value.setClicked(true);
               }
            }
         }
      }
   }

   public static final boolean canHandleArmorStand(ArmorStand armorStand) {
      return !MobHeadTextureUtil.matchesEntityAlt(armorStand);
   }

   public static final boolean canHandleHandlerSecondary(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean canHandleEntry(Entry entry) {
      ChocolateEggsEspFeature.EggConfig value = (ChocolateEggsEspFeature.EggConfig)entry.getValue();
      return !MobHeadTextureUtil.matchesEntityAlt(value.getEntity());
   }


   public static final class EggConfig {
      public final String name;
      public final Color color;
      public final ArmorStand entity;
      public boolean clicked;

      public EggConfig(String name2, Color color2, ArmorStand entity2, boolean clicked2) {
         super();
         this.name = name2;
         this.color = color2;
         this.entity = entity2;
         this.clicked = clicked2;
      }

      public EggConfig(String str, Color color2, ArmorStand armorStand, boolean flag, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 8) != 0) {
            flag = false;
         }

         this(str, color2, armorStand, flag);
      }

      public final ArmorStand getEntity() {
         return this.entity;
      }

      public final boolean isClicked() {
         return this.clicked;
      }

      public final void setClicked(boolean clicked2) {
         this.clicked = clicked2;
      }

      public final String getName() {
         return this.name;
      }

      public final Color getColor() {
         return this.color;
      }

      @Override
      public String toString() {
         boolean clicked2 = this.clicked;
         ArmorStand entity2 = this.entity;
         Color color2 = this.color;
         String name2 = this.name;
         return "EggConfig(name=" + name2 + ", color=" + color2 + ", entity=" + entity2 + ", clicked=" + clicked2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.name.hashCode();
         idx = idx * 31 + this.color.hashCode();
         idx = idx * 31 + this.entity.hashCode();
         return idx * 31 + Boolean.hashCode(this.clicked);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof ChocolateEggsEspFeature.EggConfig)) {
            return false;
         } else {
            ChocolateEggsEspFeature.EggConfig eggConfig = (ChocolateEggsEspFeature.EggConfig)other;
            if (!Objects.equals(this.name, eggConfig.name)) {
               return false;
            } else if (!Objects.equals(this.color, eggConfig.color)) {
               return false;
            } else {
               return (Objects.equals(this.entity, eggConfig.entity)) && (this.clicked == eggConfig.clicked);
            }
         }
      }
   
      public EggConfig(String str, java.awt.Color color2, ArmorStand armorStand) {
         this(str, color2, armorStand, false, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   public static final class ActionCallback implements Function1 {
      public static final ChocolateEggsEspFeature.ActionCallback INSTANCE;
      public static String text;

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }

      static {
         if (getText() == null) {
            setText("HrGGJ");
         }

         INSTANCE = new ChocolateEggsEspFeature.ActionCallback();
      }

      public static void setText(String str) {
         text = str;
      }

      public static String getText() {
         return text;
      }
   }
}
