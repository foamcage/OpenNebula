package zip.nebula.client.feature.routes.engine;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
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
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.RoutesModule;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypointTemplates;
public final class RouteRenderingFeature implements FeatureBase {
   public static final RouteRenderingFeature INSTANCE = new RouteRenderingFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory renderingCategory = ConfigManager.getOrCreateCategoryWithDefaults(RoutesModule.INSTANCE.getConfigManager(), "Rendering", null, 2, null);
   public static final ToggleSetting renderWaypointsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Render Waypoints", null, null, null, 28, null);
   public static final ToggleSetting renderLinesSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Render Lines", null, null, null, 28, null);
   public static final ToggleSetting renderLabelsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Render Labels", "Waypoint, anchor and tree center names.", null, null, 24, null
   );
   public static final ToggleSetting renderAnchorsSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Render Anchor Blocks", null, null, null, 28, null);
   public static final ToggleSetting renderTreeCentersSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Render Tree Centers", null, null, null, 28, null);
   public static final ColorSetting walkColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(185, 230, 185), "Walk Node Color", null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isStateSecondary), null, 20, null
   );
   public static final ColorSetting aotvColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(150, 205, 255), "AOTV Node Color", null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isStateResolved), null, 20, null
   );
   public static final ColorSetting etherwarpColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(241, 214, 255), "Etherwarp Node Color", null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isState), null, 20, null
   );
   public static final ColorSetting waitTimeColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(30, 255, 230), "Wait Time Node Color", null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isStatePrimary), null, 20, null
   );
   public static final ColorSetting waitForPositionColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 150, 0), "Wait For Position Node Color", null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isStateExtended), null, 20, null
   );
   public static final ColorSetting itemPlaceColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 80, 80), "Item Place Node Color", null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isStateNormalized), null, 20, null
   );
   public static final ColorSetting anchorColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(159, 152, 214), "Anchor Blocks Color", null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isStateDirect), null, 20, null
   );
   public static final ToggleSetting anchorSidesThroughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Anchor Blocks Render Sides Through Walls", null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isStateCached), null, 20, null
   );
   public static final ColorSetting treeCenterColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(83, 190, 120), "Tree Centers Color", null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isStateInternal), null, 20, null
   );
   public static final ToggleSetting treeCenterSidesThroughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Tree Centers Render Sides Through Walls", null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isStateAlternate), null, 20, null
   );
   public static final SliderSetting edgesWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Edges Width", null, 0.1, 5.0, 1, null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isStateChecked), null, 324, null
   );
   public static final ColorSetting lineColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(241, 204, 204, 135), "Line Color", null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isStateFiltered), null, 20, null
   );
   public static final SliderSetting lineWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Line Width", null, 0.1, 5.0, 1, null, ((kotlin.jvm.functions.Function0) RouteRenderingFeature::isStateFallback), null, 324, null
   );
   public static RouteBase routeData;

   public static final boolean isState() {
      return !INSTANCE.getRenderWaypoints();
   }

   private Color getLineColor() {
      return (Color)lineColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
   }

   public final Color getAnchorColor() {
      return (Color)anchorColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }


   private boolean getRenderTreeCenters() {
      return (Boolean)renderTreeCentersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }




   public static final boolean isStatePrimary() {
      return !INSTANCE.getRenderWaypoints();
   }

   private Number getEdgesWidth() {
      return (Number)edgesWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
   }

   public final Color resolveAccentColor(RouteBuilderCommand.Mode mode) {
      return switch (mode) {
         case Walk -> this.getWalkColor();
         case Aotv -> this.getAotvColor();
         case Etherwarp -> this.getEtherwarpColor();
         case WaitTime -> this.getWaitTimeColor();
         case WaitForPosition -> this.getWaitForPositionColor();
         case ItemPlace -> this.getItemPlaceColor();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public final void setRouteData(RouteBase routeBase) {
      routeData = routeBase;
   }

   private boolean getRenderWaypoints() {
      return (Boolean)renderWaypointsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean isStateSecondary() {
      return !INSTANCE.getRenderWaypoints();
   }

   public static final boolean isStateAlternate() {
      return !INSTANCE.getRenderTreeCenters();
   }


   public static final boolean isStateFallback() {
      return !INSTANCE.getRenderLines();
   }

   private boolean getRenderLabels() {
      return (Boolean)renderLabelsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean isStateExtended() {
      return !INSTANCE.getRenderWaypoints();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return renderingCategory;
   }











   private Color getWalkColor() {
      return (Color)walkColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(RouteRenderingFeature.class, "renderWaypoints", "getRenderWaypoints()Z", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "renderLines", "getRenderLines()Z", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "renderLabels", "getRenderLabels()Z", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "renderAnchors", "getRenderAnchors()Z", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "renderTreeCenters", "getRenderTreeCenters()Z", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "walkColor", "getWalkColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "aotvColor", "getAotvColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "etherwarpColor", "getEtherwarpColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "waitTimeColor", "getWaitTimeColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "waitForPositionColor", "getWaitForPositionColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "itemPlaceColor", "getItemPlaceColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "anchorColor", "getAnchorColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "anchorSidesThroughWalls", "getAnchorSidesThroughWalls()Z", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "treeCenterColor", "getTreeCenterColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "treeCenterSidesThroughWalls", "getTreeCenterSidesThroughWalls()Z", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "edgesWidth", "getEdgesWidth()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "lineColor", "getLineColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(RouteRenderingFeature.class, "lineWidth", "getLineWidth()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public final RouteBase getRouteData() {
      return routeData;
   }

   public static void invokeWithDefaults(RouteRenderingFeature renderWaypointsFeature, Render3DEvent render3DEvent, RouteBase routeBase, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = false;
      }

      renderWaypointsFeature.processWorldRenderer(render3DEvent, routeBase, flag);
   }

   private Color getEtherwarpColor() {
      return (Color)etherwarpColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private boolean getRenderLines() {
      return (Boolean)renderLinesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private Color getWaitTimeColor() {
      return (Color)waitTimeColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private boolean getAnchorSidesThroughWalls() {
      return (Boolean)anchorSidesThroughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   public final void processWorldRenderer(Render3DEvent render3DEvent, RouteBase routeBase, boolean flag) {
      boolean matched = flag || this.getRenderWaypoints();
      boolean matched2 = flag || this.getRenderLines();
      boolean matched3 = flag || this.getRenderLabels();
      boolean matched4 = flag || this.getRenderAnchors();
      boolean matched5 = flag || this.getRenderTreeCenters();
      Iterator it = routeBase.getWaypoints().iterator();
      int idx = 0;

      while (it.hasNext()) {
         int index = idx++;
         RouteWaypoint routeWaypoint = (RouteWaypoint)it.next();
         if (matched2 && index != routeBase.getWaypoints().size() - 1) {
            WorldRender3D.INSTANCE
               .handleRenderDEventExtra(
                  render3DEvent,
                  WorldUtils.topCenterOf(routeWaypoint.getPos()),
                  WorldUtils.topCenterOf(((RouteWaypoint)routeBase.getWaypoints().get(index + 1)).getPos()),
                  this.getLineColor(),
                  this.getLineWidth().doubleValue(),
                  false
               );
         }

         if (matched) {
            Color color = this.resolveAccentColor(RouteWaypointTemplates.resolveWaypointNode(routeWaypoint));
            WorldRender3D.INSTANCE
               .handleRenderDEvent(
                  render3DEvent, new AABB(routeWaypoint.getPos()), ColorUtil.withAlpha(color, 60), color, this.getEdgesWidth().doubleValue(), false, false
               );
            if (matched3) {
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  WorldUtils.centerOf(routeWaypoint.getPos()),
                  NebulaChatLogger.resolveLabelComponent(routeWaypoint.getTypeName() + " #" + (index + 1)),
                  null,
                  false,
                  0.0,
                  false,
                  0.0F,
                  new Color(0, 0, 0, 0),
                  116,
                  null
               );
            }
         }
      }

      if (matched4 && routeBase instanceof MiningRoute) {
         for (Entry entry : ((Iterable<java.util.Map.Entry>)(((MiningRoute)routeBase).getWaypointAnchors().entrySet()))) {
            int index2 = ((Number)entry.getKey()).intValue();
            List value = (List)entry.getValue();
            Iterator it2 = value.iterator();
            int index3 = 0;

            while (it2.hasNext()) {
               int index4 = index3++;
               BlockPos pos = (BlockPos)it2.next();
               WorldRender3D.INSTANCE
                  .handleRenderDEvent(
                     render3DEvent,
                     new AABB(pos),
                     ColorUtil.withAlpha(this.getAnchorColor(), 60),
                     this.getAnchorColor(),
                     this.getEdgesWidth().doubleValue(),
                     !this.getAnchorSidesThroughWalls(),
                     false
                  );
               if (matched3) {
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE,
                     render3DEvent,
                     WorldUtils.centerOf(pos),
                     NebulaChatLogger.resolveLabelComponent("W#" + (index2 + 1) + " A#" + (index4 + 1)),
                     null,
                     false,
                     0.0,
                     false,
                     0.0F,
                     new Color(0, 0, 0, 0),
                     116,
                     null
                  );
               }
            }
         }
      }

      if (matched5 && routeBase instanceof ForagingRoute) {
         for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(((ForagingRoute)routeBase).getTreeCenters().entrySet()))) {
            int index5 = ((Number)entry2.getKey()).intValue();
            BlockPos value2 = (BlockPos)entry2.getValue();
            WorldRender3D.INSTANCE
               .handleRenderDEvent(
                  render3DEvent,
                  new AABB(value2),
                  ColorUtil.withAlpha(this.getTreeCenterColor(), 60),
                  this.getTreeCenterColor(),
                  this.getEdgesWidth().doubleValue(),
                  !this.getTreeCenterSidesThroughWalls(),
                  false
               );
            if (matched3) {
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  WorldUtils.centerOf(value2),
                  NebulaChatLogger.resolveLabelComponent("W#" + (index5 + 1) + " Tree"),
                  null,
                  false,
                  0.0,
                  false,
                  0.0F,
                  new Color(0, 0, 0, 0),
                  116,
                  null
               );
            }
         }
      }
   }

   public static final boolean isStateInternal() {
      return !INSTANCE.getRenderTreeCenters();
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (routeData != null) {
         RouteBase routeBase = routeData;
         invokeWithDefaults(INSTANCE, render3DEvent, routeBase, false, 2, null);
      }
   }

   public static final boolean isStateDirect() {
      return !INSTANCE.getRenderAnchors();
   }

   public static final boolean isStateCached() {
      return !INSTANCE.getRenderAnchors();
   }

   private boolean getRenderAnchors() {
      return (Boolean)renderAnchorsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private Color getWaitForPositionColor() {
      return (Color)waitForPositionColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public final Color getTreeCenterColor() {
      return (Color)treeCenterColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   public static final boolean isStateResolved() {
      return !INSTANCE.getRenderWaypoints();
   }

   private Number getLineWidth() {
      return (Number)lineWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
   }

   public static final boolean isStateChecked() {
      return !INSTANCE.getRenderWaypoints() && !INSTANCE.getRenderAnchors() && !INSTANCE.getRenderTreeCenters();
   }

   public static final boolean isStateFiltered() {
      return !INSTANCE.getRenderLines();
   }

   private Color getItemPlaceColor() {
      return (Color)itemPlaceColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   private boolean getTreeCenterSidesThroughWalls() {
      return (Boolean)treeCenterSidesThroughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
   }


   public static final boolean isStateNormalized() {
      return !INSTANCE.getRenderWaypoints();
   }

   private Color getAotvColor() {
      return (Color)aotvColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   
}
