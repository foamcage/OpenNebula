package zip.nebula.client.feature.dungeonutils.m7;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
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
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.M7DragonCoordinates;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.feature.dungeonutils.room.DungeonListener;
public final class M7SpawnTimersFeature implements FeatureBase {
   public static final M7SpawnTimersFeature INSTANCE = new M7SpawnTimersFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory m7SpawnTimersCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "M7 Spawn Timers", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Spawn Timers", null, null, null, 28, null);
   public static final ToggleSetting hudSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Dragon Timer HUD", null, ((kotlin.jvm.functions.Function0) M7SpawnTimersFeature::shouldTimersReadyAlt), null, 20, null
   );
   public static final ToggleSetting worldSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "World Timers", null, ((kotlin.jvm.functions.Function0) M7SpawnTimersFeature::shouldTimersReady), null, 20, null
   );
   public static final DropdownSetting unitsDelegate;

   public final boolean getHud() {
      return (Boolean)hudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }



   private int getUnits() {
      return ((Number)unitsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
   }



   public static final boolean shouldTimersReady() {
      return !INSTANCE.getEnabled();
   }

   private boolean getWorld() {
      return (Boolean)worldSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }


   public final String resolveText(long longVal) {
      return switch (this.getUnits()) {
         case 1 -> longVal * (long)50 + "ms";
         case 2 -> longVal + "t";
         default -> {
            String str = "%.2fs";
            Object[] objs = new Object[]{(double)longVal / 20.0};
            yield String.format(str, objs);
         }
      };
   }

   @Override
   public SettingCategory getSettingCategory() {
      return m7SpawnTimersCategory;
   }











   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled() && this.getWorld() && DungeonListener.INSTANCE.isHealth()) {
         Iterable values = DungeonListener.INSTANCE.getHealth().getOrderedMap().values();
         Collection list = new ArrayList();

         for (Object item : values) {
            M7DragonAttempt m7DragonAttempt = (M7DragonAttempt)item;
            if (m7DragonAttempt.getState() == M7DragonLifecycleState.SPAWNING) {
               list.add(item);
            }
         }

         values = (List)list;

         for (Object item2 : values) {
            M7DragonAttempt m7DragonAttempt2 = (M7DragonAttempt)item2;
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               M7DragonCoordinates.createPosition(m7DragonAttempt2.getColor()).add(0.0, m7DragonAttempt2.isHighSpawn() ? 11.0 : 3.0, 0.0),
               NebulaChatLogger.resolveLabelComponent(
                  m7DragonAttempt2.getColor().getLabelSecondary()
                     + INSTANCE.resolveText(m7DragonAttempt2.getTicksUntilSpawn(DungeonListener.INSTANCE.getTimestampSecondary()))
                     + (m7DragonAttempt2.isHighSpawn() ? " HIGH" : "")
               ),
               null,
               false,
               1.5,
               false,
               0.0F,
               null,
               228,
               null
            );
         }
      }
   }

   public static final boolean shouldTimersReadySecondary() {
      return !INSTANCE.getEnabled();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(M7SpawnTimersFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(M7SpawnTimersFeature.class, "hud", "getHud()Z", 0),
         new PropertyReference1Impl(M7SpawnTimersFeature.class, "world", "getWorld()Z", 0),
         new PropertyReference1Impl(M7SpawnTimersFeature.class, "units", "getUnits()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Seconds", "Milliseconds", "Ticks"};
      unitsDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Timer Units", null, strs, ((kotlin.jvm.functions.Function0) M7SpawnTimersFeature::shouldTimersReadySecondary), null, 36, null);
   }

   public static final boolean shouldTimersReadyAlt() {
      return !INSTANCE.getEnabled();
   }

}
