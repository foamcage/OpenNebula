package zip.nebula.client.feature.visuals.hud;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Matrix3x2fStack;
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
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class CrosshairIndicatorFeature implements FeatureBase {
   public static final CrosshairIndicatorFeature INSTANCE = new CrosshairIndicatorFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory crosshairIndicatorCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Crosshair Indicator", null, 2, null);
   public static final ToggleSetting targetEntityIndicatorSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Target Entity Indicator", null, null, null, 28, null);
   public static final ToggleSetting onlyHittableEntitiesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Only Hittable Entities", null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactive), null, 20, null
   );
   public static final ColorSetting targetEntityIndicatorColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 0, 0, 180), "Target Entity Indicator Color", null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactivePrimary), null, 20, null
   );
   public static final ToggleSetting revealTransparentTargetSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Reveal Transparent Target", null, null, null, 28, null
   );
   public static final ToggleSetting targetEntityOutlineSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Target Entity Outline", null, null, null, 28, null);
   public static final ColorSetting targetEntityOutlineColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.RED, "Target Entity Outline Color", null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactiveExtra), null, 20, null
   );
   public static final SliderSetting targetEntityOutlineThicknessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2.0, "Target Entity Outline Thickness", null, 1.0, 5.0, 1, null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactiveCurrent), null, 324, null
   );
   public static final SliderSetting targetEntityOutlineInnerThicknessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Target Entity Outline Inner Thickness", null, 0.0, 5.0, 1, null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactivePending), null, 324, null
   );
   public static final ToggleSetting targetEntityOutlineThroughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Target Entity Outline Render Through Walls", null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactiveFinal), null, 20, null
   );
   public static final ToggleSetting targetBlockIndicatorSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Target Block Indicator", null, null, null, 28, null);
   public static final ToggleSetting onlyHittableBlocksSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Only Hittable Blocks", null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactiveSecondary), null, 20, null
   );
   public static final ColorSetting targetBlockIndicatorColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(0, 120, 255, 180), "Target Block Indicator Color", null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactiveInitial), null, 20, null
   );
   public static final ToggleSetting entityHitIndicatorSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Entity Hit Indicator", null, null, null, 28, null);
   public static final ColorSetting hitIndicatorColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.RED, "Hit Indicator Color", null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactiveNext), null, 20, null
   );
   public static final SliderSetting hitIndicatorSizeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 12, "Hit Indicator Size", null, 4, 30, 0, null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactiveCached), null, 356, null
   );
   public static final SliderSetting hitIndicatorGapSizeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 4, "Hit Indicator Gap Size", null, 0, 20, 0, null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactiveFallback), null, 356, null
   );
   public static final SliderSetting hitIndicatorThicknessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2, "Hit Indicator Thickness", null, 1, 6, 0, null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactiveAux), null, 356, null
   );
   public static final SliderSetting hitIndicatorDurationSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      250,
      "Hit Indicator Duration",
      "How long the marker remains visible, in milliseconds.",
      50,
      1000,
      0,
      null,
      ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactiveActive),
      null,
      352,
      null
   );
   public static final ToggleSetting hitIndicatorFadeOutSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Hit Indicator Fade Out", null, ((kotlin.jvm.functions.Function0) CrosshairIndicatorFeature::isInactiveAlt), null, 20, null
   );
   public static long lastTimestampMs;




   private Color getTargetBlockIndicatorColor() {
      return (Color)targetBlockIndicatorColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }


   private Number getHitIndicatorGapSize() {
      return (Number)hitIndicatorGapSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
   }

   @JvmStatic
   public static final Integer getIndex() {
      HitResult hitResult = MinecraftAccessor.getInstance().hitResult;

      return switch ((Object) (hitResult)) {
         case EntityHitResult _ -> {
            Integer rgb = INSTANCE.getTargetEntityIndicatorColor().getRGB();
            int idx = rgb.intValue();
            yield INSTANCE.getTargetEntityIndicator() && (!INSTANCE.getOnlyHittableEntities() || INSTANCE.canHandleEntityHitResult((EntityHitResult)hitResult)) ? rgb : null;
         }
         case BlockHitResult _ -> {
            Integer rgb2 = INSTANCE.getTargetBlockIndicatorColor().getRGB();
            int index = rgb2.intValue();
            yield INSTANCE.getTargetBlockIndicator() && (!INSTANCE.getOnlyHittableBlocks() || INSTANCE.canHandleBlockHitResult((BlockHitResult)hitResult)) ? rgb2 : null;
         }
         case null, default -> null;
      };
   }

   private Number getHitIndicatorSize() {
      return (Number)hitIndicatorSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
   }

   private Color getTargetEntityIndicatorColor() {
      return (Color)targetEntityIndicatorColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private boolean canHandleEntityHitResult(EntityHitResult entityHitResult) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            return false;
         } else {
            ClientLevel level2 = level;
            MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
            if (gameMode == null) {
               return false;
            } else {
               MultiPlayerGameMode multiPlayerGameMode = gameMode;
               if (!multiPlayerGameMode.isSpectator() && entityHitResult.getEntity().isAlive() && entityHitResult.getEntity().isAttackable()) {
                  ItemStack mainHandItem = player2.getMainHandItem();
                  if (!mainHandItem.isItemEnabled(level2.enabledFeatures())) {
                     return false;
                  } else if (player2.cannotAttackWithItem(mainHandItem, 0)) {
                     return false;
                  } else {
                     AttackRange attackRange = (AttackRange)mainHandItem.get(DataComponents.ATTACK_RANGE);
                     return attackRange == null || attackRange.isInRange(player2, entityHitResult.getLocation());
                  }
               } else {
                  return false;
               }
            }
         }
      }
   }

   private float resolveRatioForCount(int idx) {
      return (float)((idx - 15) / 2) + 7.5F;
   }

   private void applyGuiGraphicsExtractor(GuiGraphicsExtractor graphics, float floatVal, float floatVal2, int idx, int offset, int step, int cursor) {
      int index = (RangesKt.coerceAtLeast(idx, 2) + 1) / 2;
      int index2 = RangesKt.coerceAtMost((RangesKt.coerceAtLeast(offset, 0) + 1) / 2, index);
      int index3 = RangesKt.coerceAtLeast(step, 1) / 2;
      int index4 = RangesKt.coerceAtLeast(step, 1) - index3;
      Matrix3x2fStack matrix3x2fStack = graphics.pose();
      matrix3x2fStack.pushMatrix();

      try {
         matrix3x2fStack.translate(floatVal, floatVal2);
         matrix3x2fStack.rotate((float) (Math.PI / 4));
         graphics.fill(-index, -index3, -index2, index4, cursor);
         graphics.fill(index2, -index3, index, index4, cursor);
         graphics.fill(-index3, -index, index4, -index2, cursor);
         graphics.fill(-index3, index2, index4, index, cursor);
      } finally {
         matrix3x2fStack.popMatrix();
      }
   }

   public static final boolean isInactive() {
      return !INSTANCE.getTargetEntityIndicator();
   }

   private boolean getTargetEntityOutline() {
      return (Boolean)targetEntityOutlineSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private Number getTargetEntityOutlineThickness() {
      return (Number)targetEntityOutlineThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private Number getHitIndicatorDuration() {
      return (Number)hitIndicatorDurationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
   }

   private boolean getEntityHitIndicator() {
      return (Boolean)entityHitIndicatorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   private boolean getTargetEntityOutlineThroughWalls() {
      return (Boolean)targetEntityOutlineThroughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private Color getHitIndicatorColor() {
      return (Color)hitIndicatorColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   private Number getHitIndicatorThickness() {
      return (Number)hitIndicatorThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
   }

   @Subscribe
   private void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
      HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
      if ((
            hitResult instanceof EntityHitResult
               ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
               : null
         )
         == entityRenderStateEvent.getEntity()) {
         EntityRenderState renderState = entityRenderStateEvent.getRenderState();
         LivingEntityRenderState livingEntityRenderState = renderState instanceof LivingEntityRenderState ? (LivingEntityRenderState)renderState : null;
         if (this.getRevealTransparentTarget() && ((livingEntityRenderState != null) && (livingEntityRenderState.isInvisible))) {
            livingEntityRenderState.isInvisibleToPlayer = false;
         }

         if (this.getTargetEntityOutline()) {
            EntityOutlineRenderer.processEntityRenderState(
               entityRenderStateEvent.getRenderState(),
               new EntityOutlineStyle(this.getTargetEntityOutlineColor().getRGB(), new EntityOutlineEffect.Stroke(this.getTargetEntityOutlineThickness().floatValue(), this.getTargetEntityOutlineInnerThickness().floatValue()), this.getTargetEntityOutlineThroughWalls())
            );
         }
      }
   }

   @Subscribe
   private void onRender2DEvent(Render2DEvent render2DEvent) {
      if (this.getEntityHitIndicator() && lastTimestampMs != 0L && this.isReady()) {
         long val = this.getHitIndicatorDuration().longValue() * 1000000L;
         long val2 = System.nanoTime() - lastTimestampMs;
         if (!(0L <= val2) || (val2 > val)) {
            lastTimestampMs = 0L;
         } else {
            double value = 1.0 - (double)val2 / (double)val;
            int idx = this.getHitIndicatorFadeOut()
               ? RangesKt.coerceIn(MathKt.roundToInt((double)this.getHitIndicatorColor().getAlpha() * value), 0, 255)
               : this.getHitIndicatorColor().getAlpha();
            if (idx != 0) {
               int rgb = new Color(this.getHitIndicatorColor().getRed(), this.getHitIndicatorColor().getGreen(), this.getHitIndicatorColor().getBlue(), idx).getRGB();
               this.applyGuiGraphicsExtractor(
                  render2DEvent.getDrawContext(),
                  this.resolveRatioForCount(render2DEvent.getScreenWidth()),
                  this.resolveRatioForCount(render2DEvent.getScreenHeight()),
                  this.getHitIndicatorSize().intValue(),
                  this.getHitIndicatorGapSize().intValue(),
                  this.getHitIndicatorThickness().intValue(),
                  rgb
               );
            }
         }
      }
   }

   private Number getTargetEntityOutlineInnerThickness() {
      return (Number)targetEntityOutlineInnerThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private boolean canHandleBlockHitResult(BlockHitResult blockHitResult) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return false;
      } else {
         LocalPlayer player2 = player;
         ClientLevel level = MinecraftAccessor.getLevel();
         if (level == null) {
            return false;
         } else {
            ClientLevel level2 = level;
            MultiPlayerGameMode gameMode = MinecraftAccessor.getInstance().gameMode;
            if (gameMode == null) {
               return false;
            } else {
               MultiPlayerGameMode multiPlayerGameMode = gameMode;
               BlockState blockState = level2.getBlockState(blockHitResult.getBlockPos());
               if (!blockState.isAir() && !multiPlayerGameMode.isSpectator()) {
                  if (!level2.getWorldBorder().isWithinBounds(blockHitResult.getBlockPos())) {
                     return false;
                  } else if (player2.blockActionRestricted(level2, blockHitResult.getBlockPos(), multiPlayerGameMode.getPlayerMode())) {
                     return false;
                  } else {
                     ItemStack mainHandItem = player2.getMainHandItem();
                     return mainHandItem.isItemEnabled(level2.enabledFeatures()) && !player2.cannotAttackWithItem(mainHandItem, 0);
                  }
               } else {
                  return false;
               }
            }
         }
      }
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getTargetEntityIndicator();
   }

   private boolean getTargetEntityIndicator() {
      return (Boolean)targetEntityIndicatorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private boolean getTargetBlockIndicator() {
      return (Boolean)targetBlockIndicatorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   private Color getTargetEntityOutlineColor() {
      return (Color)targetEntityOutlineColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getTargetBlockIndicator();
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getEntityHitIndicator();
   }

   public static final boolean isInactiveExtra() {
      return !INSTANCE.getTargetEntityOutline();
   }

   public static final boolean isInactiveAux() {
      return !INSTANCE.getEntityHitIndicator();
   }

   public static final boolean isInactiveNext() {
      return !INSTANCE.getEntityHitIndicator();
   }

   public static final boolean isInactiveAlt() {
      return !INSTANCE.getEntityHitIndicator();
   }

   public static final boolean isInactiveActive() {
      return !INSTANCE.getEntityHitIndicator();
   }

   public static final boolean isInactiveCached() {
      return !INSTANCE.getEntityHitIndicator();
   }

   public static final boolean isInactivePending() {
      return !INSTANCE.getTargetEntityOutline();
   }

   private boolean getOnlyHittableEntities() {
      return (Boolean)onlyHittableEntitiesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }


   @JvmStatic
   public static final void processEntity(Entity entity) {
      if (INSTANCE.getEntityHitIndicator() && entity.isAlive() && entity.isAttackable()) {
         lastTimestampMs = System.nanoTime();
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return crosshairIndicatorCategory;
   }









   public static final boolean isInactiveCurrent() {
      return !INSTANCE.getTargetEntityOutline();
   }



   private boolean getOnlyHittableBlocks() {
      return (Boolean)onlyHittableBlocksSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   public static final boolean isInactiveInitial() {
      return !INSTANCE.getTargetBlockIndicator();
   }

   private boolean isReady() {
      return MinecraftAccessor.getPlayer() != null
         && MinecraftAccessor.getLevel() != null
         && !MinecraftAccessor.getInstance().gui.hud.isHidden()
         && MinecraftAccessor.getInstance().options.getCameraType().isFirstPerson()
         && !MinecraftAccessor.getInstance().debugEntries.isCurrentlyEnabled(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "targetEntityIndicator", "getTargetEntityIndicator()Z", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "onlyHittableEntities", "getOnlyHittableEntities()Z", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "targetEntityIndicatorColor", "getTargetEntityIndicatorColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "revealTransparentTarget", "getRevealTransparentTarget()Z", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "targetEntityOutline", "getTargetEntityOutline()Z", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "targetEntityOutlineColor", "getTargetEntityOutlineColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(
            CrosshairIndicatorFeature.class, "targetEntityOutlineThickness", "getTargetEntityOutlineThickness()Ljava/lang/Number;", 0
         ),
         new PropertyReference1Impl(
            CrosshairIndicatorFeature.class, "targetEntityOutlineInnerThickness", "getTargetEntityOutlineInnerThickness()Ljava/lang/Number;", 0
         ),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "targetEntityOutlineThroughWalls", "getTargetEntityOutlineThroughWalls()Z", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "targetBlockIndicator", "getTargetBlockIndicator()Z", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "onlyHittableBlocks", "getOnlyHittableBlocks()Z", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "targetBlockIndicatorColor", "getTargetBlockIndicatorColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "entityHitIndicator", "getEntityHitIndicator()Z", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "hitIndicatorColor", "getHitIndicatorColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "hitIndicatorSize", "getHitIndicatorSize()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "hitIndicatorGapSize", "getHitIndicatorGapSize()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "hitIndicatorThickness", "getHitIndicatorThickness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "hitIndicatorDuration", "getHitIndicatorDuration()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CrosshairIndicatorFeature.class, "hitIndicatorFadeOut", "getHitIndicatorFadeOut()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getRevealTransparentTarget() {
      return (Boolean)revealTransparentTargetSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public static final boolean isInactiveFinal() {
      return !INSTANCE.getTargetEntityOutline();
   }

   private boolean getHitIndicatorFadeOut() {
      return (Boolean)hitIndicatorFadeOutSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
   }

}
