package zip.nebula.client.feature.visuals.overlay;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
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
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteEditorManager;
import zip.nebula.client.feature.dungeonutils.route.RoutesFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;

public final class CustomBlockHighlightFeature implements FeatureBase {
   public static final CustomBlockHighlightFeature INSTANCE = new CustomBlockHighlightFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory customBlockHighlightCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Custom Block Highlight", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Custom Block Highlight", null, null, null, 28, null
   );
   public static final ToggleSetting fullBoxSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Render Full Box", null, ((kotlin.jvm.functions.Function0) CustomBlockHighlightFeature::isInactiveAux), null, 20, null
   );
   public static final ColorSetting sidesColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(179, 77, 230, 40), "Sides Color", null, ((kotlin.jvm.functions.Function0) CustomBlockHighlightFeature::isInactiveCached), null, 20, null
   );
   public static final ToggleSetting sidesThroughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Render Sides Through Walls", null, ((kotlin.jvm.functions.Function0) CustomBlockHighlightFeature::isInactiveAlt), null, 20, null
   );
   public static final ColorSetting edgesColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(179, 77, 230, 255), "Edges Color", null, ((kotlin.jvm.functions.Function0) CustomBlockHighlightFeature::isInactiveFallback), null, 20, null
   );
   public static final SliderSetting edgesWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.5, "Edges Width", null, 0.0, 5.0, 1, null, ((kotlin.jvm.functions.Function0) CustomBlockHighlightFeature::isInactiveActive), null, 324, null
   );
   public static final ToggleSetting edgesThroughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Render Edges Through Walls", null, ((kotlin.jvm.functions.Function0) CustomBlockHighlightFeature::isInactive), null, 20, null
   );
   public static final ToggleSetting displayEtherwarpSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Display Etherwarp", null, null, null, 28, null);
   public static final ColorSetting etherwarpSuccessColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(0, 255, 30, 85), "Etherwarp Success Color", null, ((kotlin.jvm.functions.Function0) CustomBlockHighlightFeature::isInactivePrimary), null, 20, null
   );
   public static final ColorSetting etherwarpFailureColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 30, 0, 85), "Etherwarp Failure Color", null, ((kotlin.jvm.functions.Function0) CustomBlockHighlightFeature::isInactiveExtra), null, 20, null
   );
   public static final ToggleSetting sidesThroughWallsEtherwarpSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Render Sides Through Walls (Etherwarp)", null, ((kotlin.jvm.functions.Function0) CustomBlockHighlightFeature::isInactiveSecondary), null, 20, null
   );
   public static final ToggleSetting edgesThroughWallsEtherwarpSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Render Edges Through Walls (Etherwarp)", null, ((kotlin.jvm.functions.Function0) CustomBlockHighlightFeature::isInactiveNext), null, 20, null
   );


   public final boolean isReady() {
      return this.getEnabled() || this.getDisplayEtherwarp() && this.isReadyPrimary();
   }

   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }

   private boolean getFullBox() {
      return (Boolean)fullBoxSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private void applyRenderDEvent(Render3DEvent render3DEvent) {
      HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
      if (hitResult != null) {
         HitResult hitResult2 = hitResult;
         if (hitResult2.getType() == Type.BLOCK) {
            BlockPos blockPos = ((BlockHitResult)hitResult2).getBlockPos();
            BlockState blockStateOrCached = WorldUtils.getBlockStateOrCached(blockPos);
            VoxelShape shape = blockStateOrCached.getShape(MinecraftAccessor.getLevel(), blockPos, CollisionContext.of(MinecraftAccessor.getPlayer()));
            if (!shape.isEmpty()) {
               if (this.getFullBox()) {
                  WorldRender3D.INSTANCE
                     .handleRenderDEvent(
                        render3DEvent,
                        shape.bounds().move(blockPos),
                        this.getSidesColor(),
                        this.getEdgesColor(),
                        this.getEdgesWidth().doubleValue(),
                        !this.getSidesThroughWalls(),
                        !this.getEdgesThroughWalls()
                     );
               } else {
                  WorldRender3D.INSTANCE
                     .handleRenderDEvent(
                        render3DEvent,
                        shape,
                        WorldUtils.lowerCornerOf(blockPos),
                        this.getSidesColor(),
                        this.getEdgesColor(),
                        this.getEdgesWidth().doubleValue(),
                        !this.getSidesThroughWalls(),
                        !this.getEdgesThroughWalls()
                     );
               }
            }
         }
      }
   }


   private boolean isReadyPrimary() {
      if (!MovementController.INSTANCE.isMovementLocked()) {
         return false;
      } else {
         ItemStack selectedItem = MinecraftAccessor.getPlayer().getInventory().getSelectedItem();
         if (!selectedItem.isEmpty()) {
            String str = SkyBlockItemUtils.resolveText(selectedItem);
            String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
            if (NebulaRuntime.isPayloadAlt(str, strs)) {
               CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(selectedItem);
               return (compoundTag != null) && (compoundTag.getIntOr("ethermerge", 0) == 1);
            }
         }

         return false;
      }
   }

   private boolean getSidesThroughWalls() {
      return (Boolean)sidesThroughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }



   public static final boolean isInactivePrimary() {
      return !INSTANCE.getDisplayEtherwarp();
   }

   private boolean getSidesThroughWallsEtherwarp() {
      return (Boolean)sidesThroughWallsEtherwarpSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getDisplayEtherwarp();
   }

   private boolean getEdgesThroughWalls() {
      return (Boolean)edgesThroughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveExtra() {
      return !INSTANCE.getDisplayEtherwarp();
   }

   public static final boolean isInactiveAux() {
      return !INSTANCE.getEnabled();
   }

   private Number getEdgesWidth() {
      return (Number)edgesWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getDisplayEtherwarp() && this.isReadyPrimary()) {
         this.applyRenderDEventPrimary(render3DEvent);
      } else if (this.getEnabled()) {
         this.applyRenderDEvent(render3DEvent);
      }
   }

   private Color getEtherwarpSuccessColor() {
      return (Color)etherwarpSuccessColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private Color getEdgesColor() {
      return (Color)edgesColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private Color getSidesColor() {
      return (Color)sidesColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private Color getEtherwarpFailureColor() {
      return (Color)etherwarpFailureColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }


   public static final boolean isInactiveNext() {
      return !INSTANCE.getDisplayEtherwarp();
   }

   private boolean getEdgesThroughWallsEtherwarp() {
      return (Boolean)edgesThroughWallsEtherwarpSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return customBlockHighlightCategory;
   }











   private void applyRenderDEventPrimary(Render3DEvent render3DEvent) {
      Double etherwarpRange = RaycastUtil.INSTANCE.getEtherwarpRange();
      if (etherwarpRange != null) {
         double value = etherwarpRange;
         Vec3 pendingQueueSecondary = ZeroPingEtherwarpFeature.INSTANCE.getPendingQueueSecondary();
         if (pendingQueueSecondary == null) {
            pendingQueueSecondary = MinecraftAccessor.getPlayer().position();
         }

         Vec3 vec = pendingQueueSecondary;
         Vec3 vec2 = vec.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayerPrimary(MinecraftAccessor.getPlayer()), 0.0);
         if (RoutesFeature.INSTANCE.getZpew() && DungeonRouteEditorManager.INSTANCE.isSecondaryActive()) {
            vec2 = vec2.add(0.0, 0.05, 0.0);
         }

         Pair pair = RaycastUtil.traceEtherwarpTargetDefault(RaycastUtil.INSTANCE, null, value, true, vec2, 1, null);
         BlockPos pos = (BlockPos)pair.component1();
         boolean flag = (Boolean)pair.component2();
         if (flag || !WorldUtils.getBlockStateOrCached(pos).isAir()) {
            Color color = flag ? this.getEtherwarpSuccessColor() : this.getEtherwarpFailureColor();
            WorldRender3D.INSTANCE
               .handleRenderDEvent(render3DEvent, new AABB(pos), color, color, this.getEdgesWidth().doubleValue(), !this.getSidesThroughWallsEtherwarp(), !this.getEdgesThroughWallsEtherwarp());
         }
      }
   }

   public static final boolean isInactiveAlt() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean isInactiveActive() {
      return !INSTANCE.getEnabled();
   }

   private boolean getDisplayEtherwarp() {
      return (Boolean)displayEtherwarpSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CustomBlockHighlightFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(CustomBlockHighlightFeature.class, "fullBox", "getFullBox()Z", 0),
         new PropertyReference1Impl(CustomBlockHighlightFeature.class, "sidesColor", "getSidesColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomBlockHighlightFeature.class, "sidesThroughWalls", "getSidesThroughWalls()Z", 0),
         new PropertyReference1Impl(CustomBlockHighlightFeature.class, "edgesColor", "getEdgesColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomBlockHighlightFeature.class, "edgesWidth", "getEdgesWidth()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CustomBlockHighlightFeature.class, "edgesThroughWalls", "getEdgesThroughWalls()Z", 0),
         new PropertyReference1Impl(CustomBlockHighlightFeature.class, "displayEtherwarp", "getDisplayEtherwarp()Z", 0),
         new PropertyReference1Impl(CustomBlockHighlightFeature.class, "etherwarpSuccessColor", "getEtherwarpSuccessColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomBlockHighlightFeature.class, "etherwarpFailureColor", "getEtherwarpFailureColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CustomBlockHighlightFeature.class, "sidesThroughWallsEtherwarp", "getSidesThroughWallsEtherwarp()Z", 0),
         new PropertyReference1Impl(CustomBlockHighlightFeature.class, "edgesThroughWallsEtherwarp", "getEdgesThroughWallsEtherwarp()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   public static final boolean isInactiveCached() {
      return !INSTANCE.getEnabled();
   }

}
