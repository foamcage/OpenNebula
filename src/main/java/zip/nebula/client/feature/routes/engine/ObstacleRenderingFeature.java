package zip.nebula.client.feature.routes.engine;

import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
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
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.RoutesModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.NebulaRenderTypes;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
public final class ObstacleRenderingFeature implements FeatureBase {
   public static final ObstacleRenderingFeature INSTANCE = new ObstacleRenderingFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory obstacleRenderingCategory = ConfigManager.getOrCreateCategoryWithDefaults(RoutesModule.INSTANCE.getConfigManager(), "Obstacle Rendering", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enable Obstacle Rendering", null, null, null, 28, null);
   public static final ToggleSetting onlyCurrentSegmentSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Only Current Segment", null, null, null, 28, null);
   public static final ColorSetting fillColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 50, 50, 40), "Fill Color", null, null, null, 28, null
   );
   public static final ColorSetting outlineColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 50, 50, 180), "Outline Color", null, null, null, 28, null
   );
   public static final SliderSetting edgeWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.5, "Edge Width", null, 0.1, 5.0, 1, null, null, null, 452, null
   );
   public static final SliderSetting tunnelWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 3.0, "Tunnel Width", null, 1.0, 9.0, 0, null, null, null, 452, null
   );
   public static final Set itemSet;
   public static List items = CollectionsKt.emptyList();
   public static List primaryItems = CollectionsKt.emptyList();
   public static AABB boundingBox;
   public static AABB primaryBoundingBox;
   public static boolean enabled = true;
   public static int count;
   public static int primaryCount = -1;
   public static int secondaryCount;
   public static final Set primaryItemSet = new LinkedHashSet();

   private void processTarget() {
      items = CollectionsKt.emptyList();
      primaryItems = CollectionsKt.emptyList();
      boundingBox = null;
      primaryBoundingBox = null;
      enabled = true;
      primaryCount = -1;
      primaryItemSet.clear();
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getEnabled()) {
         MiningRoute miningRoute = this.resolveTarget();
         if (miningRoute != null && miningRoute.getWaypoints().size() >= 2) {
            if (!primaryItemSet.isEmpty()) {
               Set set = CollectionsKt.toSet(primaryItemSet);
               primaryItemSet.clear();
               Iterable iterable = items;
               Collection list = new ArrayList();

               for (Object item : iterable) {
                  BlockPos pos = (BlockPos)item;
                  if (!set.contains(pos)) {
                     list.add(item);
                  }
               }

               items = (List)list;
               iterable = primaryItems;
               list = new ArrayList();

               for (Object item2 : iterable) {
                  BlockPos pos2 = (BlockPos)item2;
                  if (!set.contains(pos2)) {
                     list.add(item2);
                  }
               }

               primaryItems = (List)list;
               enabled = true;
            }

            int idx = count++;
            idx = miningRoute.getWaypoints().hashCode();
            if (count >= 10 || idx != secondaryCount) {
               count = 0;
               secondaryCount = idx;
               this.processTarget(miningRoute);
            }

            this.processTargetPrimary(miningRoute);
         } else {
            if (!items.isEmpty()) {
               this.processTarget();
            }
         }
      }
   }


   private Number getTunnelWidth() {
      return (Number)tunnelWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private Set resolveItemSet(BlockPos pos, BlockPos pos2) {
      Vec3 vec = WorldUtils.offsetFromCorner(pos, 0.5, 2.0, 0.5);
      Vec3 vec2 = WorldUtils.offsetFromCorner(pos2, 0.5, 0.0, 0.5);
      Vec3 vec3 = Rotation.COMPANION.resolveRotationSecondary(vec2, vec).getPosition().scale(0.1);
      double value = this.getTunnelWidth().doubleValue() / 9.0;
      double value2 = ((double)1 - Math.abs(vec3.x)) * value;
      double value3 = ((double)1 - Math.abs(vec3.y)) * value;
      double value4 = ((double)1 - Math.abs(vec3.z)) * value;
      double value5 = this.getTunnelWidth().doubleValue() * this.getTunnelWidth().doubleValue();
      HashSet set = new HashSet(128);

      while (vec.distanceTo(vec2) > 0.5) {
         vec = vec.add(vec3);
         BlockPos pos3 = new BlockPos((int)Math.floor(vec.x), (int)Math.floor(vec.y), (int)Math.floor(vec.z));
         if (!set.contains(pos3)
            && MinecraftAccessor.getLevel().isLoaded(pos3)
            && itemSet.contains(MinecraftAccessor.getLevel().getBlockState(pos3).getBlock())) {
            set.add(pos3);
         }

         int idx = (int)Math.floor(vec.x - value2);
         int index = (int)Math.floor(vec.x + value2);
         int index2 = (int)Math.floor(vec.y - value3);
         int index3 = (int)Math.floor(vec.y + value3);
         int index4 = (int)Math.floor(vec.z - value4);
         int index5 = (int)Math.floor(vec.z + value4);
         for (int index6 = idx; index6 <= index; index6++) {
               for (int index7 = index2; index7 <= index3; index7++) {
                     for (int index8 = index4; index8 <= index5; index8++) {
                           double value6 = (double)index6 + 0.5 - vec.x;
                           double value7 = (double)index7 + 0.5 - vec.y;
                           double value8 = (double)index8 + 0.5 - vec.z;
                           if (!(value6 * value6 + value7 * value7 + value8 * value8 > value5)) {
                              BlockPos pos4 = new BlockPos(index6, index7, index8);
                              if (!set.contains(pos4)
                                 && MinecraftAccessor.getLevel().isLoaded(pos4)
                                 && itemSet.contains(MinecraftAccessor.getLevel().getBlockState(pos4).getBlock())) {
                                 set.add(pos4);
                              }
                           }

                     }

               }

         }
      }

      return set;
   }

   private Color getOutlineColor() {
      return (Color)outlineColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }




   public final List getPrimaryItems() {
      return primaryItems;
   }

   @Subscribe
   private void onChanged(BlockUpdateEvent.Changed changed) {
      if (changed.getNewState().isAir()) {
         primaryItemSet.add(changed.getPos().immutable());
      }
   }

   private Number getEdgeWidth() {
      return (Number)edgeWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private void processTarget(MiningRoute miningRoute) {
      HashSet set = new HashSet(256);
      List waypoints = miningRoute.getWaypoints();
      int idx = 0;

      for (int i = waypoints.size() - 1; idx < i; idx++) {
         set.addAll(this.resolveItemSet(((RouteWaypoint)waypoints.get(idx)).getPos(), ((RouteWaypoint)waypoints.get(idx + 1)).getPos()));
      }

      items = CollectionsKt.toList(set);
      enabled = true;
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled()) {
         List list = this.getOnlyCurrentSegment() ? primaryItems : items;
         if (!list.isEmpty()) {
            if (enabled) {
               boundingBox = this.resolveBoundingBox(items);
               primaryBoundingBox = this.resolveBoundingBox(primaryItems);
               enabled = false;
            }

            AABB bounds = this.getOnlyCurrentSegment() ? primaryBoundingBox : boundingBox;
            if (bounds != null) {
               AABB bounds2 = bounds;
               if (render3DEvent.getFrustum().isVisible(bounds2)) {
                  render3DEvent.getMatrices().pushPose();
                  Vec3 vec = render3DEvent.getCamera().position().reverse();
                  render3DEvent.getMatrices().translate(vec.x, vec.y, vec.z);
                  Pose pose = render3DEvent.getMatrices().last();
                  Matrix4f matrix4f = pose.pose();
                  if (this.getFillColor().getAlpha() > 0) {
                     VertexConsumer vertexConsumer = render3DEvent.getGeometry().resolveCannotAppend(NebulaRenderTypes.INSTANCE.resolveRenderType(true));
                     float amount = (float)this.getFillColor().getRed() / 255.0F;
                     float amount2 = (float)this.getFillColor().getGreen() / 255.0F;
                     float amount3 = (float)this.getFillColor().getBlue() / 255.0F;
                     float amount4 = (float)this.getFillColor().getAlpha() / 255.0F;

                     for (BlockPos pos : ((Iterable<BlockPos>)(list))) {
                        WorldRender3D.INSTANCE
                           .handleVertexConsumer(
                              vertexConsumer,
                              matrix4f,
                              (float)pos.getX(),
                              (float)pos.getY(),
                              (float)pos.getZ(),
                              (float)pos.getX() + 1.0F,
                              (float)pos.getY() + 1.0F,
                              (float)pos.getZ() + 1.0F,
                              amount,
                              amount2,
                              amount3,
                              amount4
                           );
                     }
                  }

                  if (this.getOutlineColor().getAlpha() > 0) {
                     VertexConsumer vertexConsumer2 = render3DEvent.getGeometry().resolveCannotAppend(NebulaRenderTypes.INSTANCE.resolveRenderTypePrimary(true));
                     int red = this.getOutlineColor().getRed();
                     int green = this.getOutlineColor().getGreen();
                     int blue = this.getOutlineColor().getBlue();
                     int alpha = this.getOutlineColor().getAlpha();

                     for (BlockPos pos2 : ((Iterable<BlockPos>)(list))) {
                        WorldRender3D.INSTANCE
                           .handleVertexConsumer(
                              vertexConsumer2,
                              matrix4f,
                              pose,
                              (float)pos2.getX(),
                              (float)pos2.getY(),
                              (float)pos2.getZ(),
                              (float)pos2.getX() + 1.0F,
                              (float)pos2.getY() + 1.0F,
                              (float)pos2.getZ() + 1.0F,
                              this.getEdgeWidth().floatValue(),
                              red,
                              green,
                              blue,
                              alpha
                           );
                     }
                  }

                  render3DEvent.getMatrices().popPose();
               }
            }
         }
      }
   }

   private void processTargetPrimary(MiningRoute miningRoute) {
      List waypoints = miningRoute.getWaypoints();
      BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntityPrimary(MinecraftAccessor.getPlayer());
      Iterator it = waypoints.iterator();
      int idx = 0;

      while (it.hasNext()) {
         int index = idx++;
         RouteWaypoint routeWaypoint = (RouteWaypoint)it.next();
         if (Objects.equals(routeWaypoint.getPos(), pos)) {
            primaryCount = index;
            break;
         }
      }

      if (primaryCount >= 0 && waypoints.size() >= 2) {
         int index2 = RangesKt.coerceIn(primaryCount, 0, waypoints.size() - 1);
         idx = (index2 + 1) % waypoints.size();
         primaryItems = CollectionsKt.toList(
            this.resolveItemSet(((RouteWaypoint)waypoints.get(index2)).getPos(), ((RouteWaypoint)waypoints.get(idx)).getPos())
         );
         enabled = true;
      } else {
         primaryItems = CollectionsKt.emptyList();
         enabled = true;
      }
   }


   @Override
   public SettingCategory getSettingCategory() {
      return obstacleRenderingCategory;
   }











   private AABB resolveBoundingBox(List list) {
      if (list.isEmpty()) {
         return null;
      } else {
         int MAX_VALUE = Integer.MAX_VALUE;
         int MAX_VALUE2 = Integer.MAX_VALUE;
         int MAX_VALUE3 = Integer.MAX_VALUE;
         int MIN_VALUE = Integer.MIN_VALUE;
         int MIN_VALUE2 = Integer.MIN_VALUE;
         int MIN_VALUE3 = Integer.MIN_VALUE;

         for (BlockPos pos : ((Iterable<BlockPos>)(list))) {
            if (pos.getX() < MAX_VALUE) {
               MAX_VALUE = pos.getX();
            }

            if (pos.getY() < MAX_VALUE2) {
               MAX_VALUE2 = pos.getY();
            }

            if (pos.getZ() < MAX_VALUE3) {
               MAX_VALUE3 = pos.getZ();
            }

            if (pos.getX() + 1 > MIN_VALUE) {
               MIN_VALUE = pos.getX() + 1;
            }

            if (pos.getY() + 1 > MIN_VALUE2) {
               MIN_VALUE2 = pos.getY() + 1;
            }

            if (pos.getZ() + 1 > MIN_VALUE3) {
               MIN_VALUE3 = pos.getZ() + 1;
            }
         }

         return new AABB((double)MAX_VALUE, (double)MAX_VALUE2, (double)MAX_VALUE3, (double)MIN_VALUE, (double)MIN_VALUE2, (double)MIN_VALUE3);
      }
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(ObstacleRenderingFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(ObstacleRenderingFeature.class, "onlyCurrentSegment", "getOnlyCurrentSegment()Z", 0),
         new PropertyReference1Impl(ObstacleRenderingFeature.class, "fillColor", "getFillColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(ObstacleRenderingFeature.class, "outlineColor", "getOutlineColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(ObstacleRenderingFeature.class, "edgeWidth", "getEdgeWidth()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(ObstacleRenderingFeature.class, "tunnelWidth", "getTunnelWidth()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      Block[] blocks = new Block[]{
         Blocks.STONE,
         Blocks.EMERALD_ORE,
         Blocks.LAPIS_ORE,
         Blocks.REDSTONE_ORE,
         Blocks.IRON_ORE,
         Blocks.GOLD_ORE,
         Blocks.COAL_ORE,
         Blocks.DIAMOND_ORE,
         Blocks.GOLD_BLOCK
      };
      itemSet = SetsKt.setOf(blocks);
   }

   private boolean getOnlyCurrentSegment() {
      return (Boolean)onlyCurrentSegmentSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private Color getFillColor() {
      return (Color)fillColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final List getItems() {
      return items;
   }

   private MiningRoute resolveTarget() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
         return null;
      } else {
         RouteBase routeData = RouteRenderingFeature.INSTANCE.getRouteData();
         return routeData instanceof MiningRoute ? (MiningRoute)routeData : null;
      }
   }

   public final Set getItemSet() {
      return itemSet;
   }

}
