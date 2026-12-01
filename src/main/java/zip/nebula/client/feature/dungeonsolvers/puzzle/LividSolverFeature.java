package zip.nebula.client.feature.dungeonsolvers.puzzle;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Blocks;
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
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.ui.hud.overlay.ScreenTitleManager;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
public final class LividSolverFeature implements FeatureBase {
   public static final LividSolverFeature INSTANCE = new LividSolverFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory lividSolverCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Livid Solver", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Enable Livid Solver",
      "Finds and highlights the real Livid during the F5 and M5 boss fight.",
      null,
      ((kotlin.jvm.functions.Function1) boolVal -> LividSolverFeature.handleLividSolver(((java.lang.Boolean) boolVal).booleanValue())),
      8,
      null
   );
   public static final DropdownSetting renderTypeDelegate;
   public static final ColorSetting highlightColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(180, 120, 255), "Highlight Color", null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverFast), null, 20, null
   );
   public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Render Through Walls", null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverLocal), null, 20, null
   );
   public static final ToggleSetting showTracersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Show Tracers", null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverInternal), null, 20, null
   );
   public static final SliderSetting edgesWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Edges Width", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverCore), null, 324, null
   );
   public static final SliderSetting outlineThicknessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2.0, "Outline Thickness", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverSafe), null, 324, null
   );
   public static final SliderSetting outlineInnerThicknessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Outline Inner Thickness", null, 0.0, 5.0, 1, null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverPass), null, 324, null
   );
   public static final SliderSetting glowRadiusSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 16, "Glow Radius", null, 1, 16, 0, null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverHelper), null, 356, null
   );
   public static final SliderSetting glowIntensitySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Glow Intensity", null, 0.1, 4.0, 1, null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolver), null, 324, null
   );
   public static final SliderSetting glowFalloffSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2.0, "Glow Falloff", null, 0.1, 8.0, 1, null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverStep), null, 324, null
   );
   public static final ToggleSetting showHpSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Show HP", null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverDirect), null, 20, null
   );
   public static final ToggleSetting hideWrongSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Hide Wrong Livids", null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverNext), null, 20, null
   );
   public static final ToggleSetting invulnerabilityTimerSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Invulnerability Timer", null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverFallback), ((kotlin.jvm.functions.Function1) boolVal -> LividSolverFeature.handleLividSolverNow(((java.lang.Boolean) boolVal).booleanValue())), 4, null
   );
   public static final ToggleSetting iceSprayNotificationSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Ice Spray Notification", null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverNow), null, 20, null
   );
   public static final SliderSetting textSizeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Title Text Size", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverActive), null, 324, null
   );
   public static final Object value = new Object();
   public static final BlockPos ANCHOR_POS = new BlockPos(5, 108, 40);
   public static final Map ENTRIES_BY_KEY;
   public static final Set TRACKED_SET;
   public static AbstractClientPlayer abstractClientPlayer;
   public static String label;
   public static Long timestamp;

   private boolean getShowTracers() {
      return (Boolean)showTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private Number getGlowRadius() {
      return (Number)glowRadiusSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private String formatText(double doubleVal) {
      return doubleVal >= 0.8 ? "\u00a7a" : (doubleVal >= 0.6 ? "\u00a7e" : (doubleVal >= 0.4 ? "\u00a76" : "\u00a7c"));
   }

   public static final boolean shouldLividSolver() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }

   private boolean getInvulnerabilityTimer() {
      return (Boolean)invulnerabilityTimerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      this.updateLivid();
      if (!this.shouldLividSolverCached()) {
         this.updateLividSolver();
      } else {
         Object str = ENTRIES_BY_KEY.get(WorldUtils.getLoadedBlockState(ANCHOR_POS).getBlock());
         if (str == null) {
            this.updateLividSolver();
         } else {
            String text = ((String) str);
            AbstractClientPlayer abstractClientPlayer2 = abstractClientPlayer;
            if (Objects.equals(label, text)) {
               label61: {
                  if (abstractClientPlayer2 != null) {
                     GameProfile gameProfile = abstractClientPlayer2.getGameProfile();
                     if (gameProfile != null) {
                        str = gameProfile.name();
                        break label61;
                     }
                  }

                  str = null;
               }

               if (Objects.equals(str, text) && abstractClientPlayer2.isAlive() && !abstractClientPlayer2.isRemoved()) {
                  return;
               }
            }

            label = text;
            Sequence sequence = MobHeadTextureUtil.getSequence();
            sequence = SequencesKt.filter(sequence, LividSolverFeature.AbstractClientPlayerFilter.INSTANCE);
            Iterator it = sequence.iterator();

            str = null;
            while (it.hasNext()) {

               Object obj = it.next();
               AbstractClientPlayer abstractClientPlayer3 = (AbstractClientPlayer)obj;
               if (Objects.equals(abstractClientPlayer3.getGameProfile().name(), text) && abstractClientPlayer3.isAlive() && !abstractClientPlayer3.isRemoved()) {
                  str = obj;
                  break;
               }
            }

            abstractClientPlayer = (AbstractClientPlayer)(str);
         }
      }
   }

   private Number getEdgesWidth() {
      return (Number)edgesWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private boolean matchesEntity(Entity entity, String str) {
      return switch ((Object) (entity)) {
         case AbstractClientPlayer _ -> TRACKED_SET.contains(((AbstractClientPlayer)entity).getGameProfile().name())
         && !Objects.equals(((AbstractClientPlayer)entity).getGameProfile().name(), str);
         case ArmorStand _ -> {
            Component customName = ((ArmorStand)entity).getCustomName();
            if (customName != null) {
               String text = customName.getString();
               if (text != null) {
                  String text2 = NebulaRuntime.parseTextSecondary(text);
                  if (text2 != null) {
                     String text3 = text2;
                     yield text3.contains("Livid")
                        && !text3.contains(str);
                  }
               }
            }

            yield false;
         }
         case null, default -> false;
      };
   }

   private boolean getIceSprayNotification() {
      return (Boolean)iceSprayNotificationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
   }

   public static final boolean shouldLividSolverNow() {
      return !INSTANCE.getEnabled() || !INSTANCE.getInvulnerabilityTimer();
   }

   private void updateLivid() {
      if (timestamp != null && this.resolveLividSolver() <= 0L) {
         NebulaChatLogger.logText("Livid", "Invulnerability over tick=" + ServerTickTracker.INSTANCE.getTotalServerTicks());
         if (this.getIceSprayNotification()) {
            ScreenTitleManager.showTitleDefault(
               ScreenTitleManager.INSTANCE,
               value,
               "\u00a7bIce Spray Livid!",
               ScreenTitleManager.TitlePosition.ABOVE,
               40,
               this.getTextSize().floatValue(),
               0,
               false,
               null,
               224,
               null
            );
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               player.playSound((SoundEvent)SoundEvents.NOTE_BLOCK_PLING.value(), 1.0F, 1.0F);
            }
         }

         timestamp = null;
      }
   }


   public static final boolean shouldLividSolverSafe() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 1;
   }

   public static final boolean shouldLividSolverDirect() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.getEnabled() && this.getInvulnerabilityTimer()) {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         byte sizeDp = 5;
         if (secondaryUi != null && secondaryUi == sizeDp) {
            if (!Objects.equals(
               NebulaRuntime.parseTextSecondary(receive.getMessage().getString()),
               "[BOSS] Livid: Welcome, you've arrived right on time. I am Livid, the Master of Shadows."
            )) {
               return;
            }

            timestamp = ServerTickTracker.INSTANCE.getTotalServerTicks() + (long)340;
            long totalServerTicks = ServerTickTracker.INSTANCE.getTotalServerTicks();
            Long val = timestamp;
            long val2 = totalServerTicks;
            NebulaChatLogger.logText("Livid", "Invulnerability timer started tick=" + val2 + " vulnerable=" + val);
            return;
         }
      }
   }

   public static final boolean shouldLividSolverFast() {
      return !INSTANCE.getEnabled();
   }

   private Number getGlowFalloff() {
      return (Number)glowFalloffSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }




   private Number getOutlineThickness() {
      return (Number)outlineThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private boolean shouldLividSolverCached() {
      if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive()) {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         byte sizeDp = 5;
         if (secondaryUi != null && secondaryUi == sizeDp && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
            return true;
         }
      }

      return false;
   }

   @Subscribe
   private void onRender2DEvent(Render2DEvent render2DEvent) {
      if (!this.getEnabled() || !this.getInvulnerabilityTimer() || !this.getIceSprayNotification()) {
         ScreenTitleManager.INSTANCE.removeTitle(value);
      }

      if (this.getEnabled() && this.getInvulnerabilityTimer() && this.resolveLividSolver() > 0L) {
         double value2 = (double)((long)340 - this.resolveLividSolver()) / (double)340;
         Locale US = Locale.US;
         String str = "\u00a75Livid Invulnerability: %s%.1fs";
         Object[] objs = new Object[]{this.formatText(value2), (double)this.resolveLividSolver() / 20.0};
         String formatted = String.format(US, str, objs);
         ScreenTitleManager.showTitleDefault(
            ScreenTitleManager.INSTANCE,
            this,
            formatted,
            ScreenTitleManager.TitlePosition.ABOVE,
            null,
            this.getTextSize().floatValue(),
            Color.WHITE.getRGB(),
            false,
            null,
            200,
            null
         );
      } else {
         ScreenTitleManager.INSTANCE.removeTitle(this);
      }
   }

   public static final boolean shouldLividSolverActive() {
      return !INSTANCE.getEnabled() || !INSTANCE.getInvulnerabilityTimer();
   }

   public static final boolean shouldLividSolverNext() {
      return !INSTANCE.getEnabled();
   }

   private void updateLividSolver() {
      abstractClientPlayer = null;
      label = null;
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final Unit handleLividSolver(boolean flag) {
      if (!flag) {
         INSTANCE.updateLividSolverNow();
      }

      return Unit.INSTANCE;
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateLividSolverNow();
   }


   @Override
   public SettingCategory getSettingCategory() {
      return lividSolverCategory;
   }


   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.shouldLividSolverCached()) {
         if (abstractClientPlayer != null) {
            AbstractClientPlayer abstractClientPlayer2 = abstractClientPlayer;
            AbstractClientPlayer abstractClientPlayer3 = abstractClientPlayer2.isAlive() && !abstractClientPlayer2.isRemoved() ? abstractClientPlayer2 : null;
            if (abstractClientPlayer3 != null) {
               AbstractClientPlayer abstractClientPlayer4 = abstractClientPlayer3;
               AABB bounds = MobHeadTextureUtil.resolveBoundsForEntity(abstractClientPlayer4, render3DEvent.getTickDelta());
               if (this.getShowTracers()) {
                  WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds.getCenter(), this.getHighlightColor(), 0.0, !this.getThroughWalls(), 4, null);
               }

               if (this.getRenderType() == 0) {
                  WorldRender3D.INSTANCE
                     .handleRenderDEvent(
                        render3DEvent,
                        bounds,
                        ColorUtil.withAlpha(this.getHighlightColor(), this.getHighlightColor().getAlpha() / 4),
                        this.getHighlightColor(),
                        this.getEdgesWidth().doubleValue(),
                        !this.getThroughWalls(),
                        !this.getThroughWalls()
                     );
               }

               if (this.getShowHp()) {
                  double value2 = RangesKt.coerceAtLeast((double)abstractClientPlayer4.getMaxHealth(), 1.0);
                  double value3 = RangesKt.coerceAtLeast((double)abstractClientPlayer4.getHealth(), 0.0);
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE,
                     render3DEvent,
                     new Vec3(bounds.getCenter().x, bounds.maxY + 1.2, bounds.getCenter().z),
                     NebulaChatLogger.resolveLabelComponent(this.formatText(value3 / value2) + NebulaRuntime.computeText(value3)),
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

               return;
            }
         }
      }
   }










   private void updateLividSolverNow() {
      ScreenTitleManager.INSTANCE.removeTitle(this);
      ScreenTitleManager.INSTANCE.removeTitle(value);
      this.updateLividSolver();
      timestamp = null;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(LividSolverFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "renderType", "getRenderType()I", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "highlightColor", "getHighlightColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "throughWalls", "getThroughWalls()Z", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "showTracers", "getShowTracers()Z", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "edgesWidth", "getEdgesWidth()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "outlineThickness", "getOutlineThickness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "outlineInnerThickness", "getOutlineInnerThickness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "glowRadius", "getGlowRadius()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "glowIntensity", "getGlowIntensity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "glowFalloff", "getGlowFalloff()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "showHp", "getShowHp()Z", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "hideWrong", "getHideWrong()Z", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "invulnerabilityTimer", "getInvulnerabilityTimer()Z", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "iceSprayNotification", "getIceSprayNotification()Z", 0),
         new PropertyReference1Impl(LividSolverFeature.class, "textSize", "getTextSize()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Bounding Box", "Outline", "Glow"};
      renderTypeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Render Type", null, strs, ((kotlin.jvm.functions.Function0) LividSolverFeature::shouldLividSolverDetail), null, 36, null);
      Pair[] pairs = new Pair[]{
         TuplesKt.to(Blocks.WOOL.green(), "Frog Livid"),
         TuplesKt.to(Blocks.WOOL.purple(), "Purple Livid"),
         TuplesKt.to(Blocks.WOOL.gray(), "Doctor Livid"),
         TuplesKt.to(Blocks.WOOL.blue(), "Scream Livid"),
         TuplesKt.to(Blocks.WOOL.lime(), "Smile Livid"),
         TuplesKt.to(Blocks.WOOL.red(), "Hockey Livid"),
         TuplesKt.to(Blocks.WOOL.magenta(), "Crossed Livid"),
         TuplesKt.to(Blocks.WOOL.yellow(), "Arcade Livid"),
         TuplesKt.to(Blocks.WOOL.white(), "Vendetta Livid")
      };
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
      TRACKED_SET = CollectionsKt.toSet(ENTRIES_BY_KEY.values());
   }

   public static final boolean shouldLividSolverFallback() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldLividSolverInternal() {
      return !INSTANCE.getEnabled();
   }

   private Number getOutlineInnerThickness() {
      return (Number)outlineInnerThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private Number getGlowIntensity() {
      return (Number)glowIntensitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public static final boolean shouldLividSolverLocal() {
      return !INSTANCE.getEnabled();
   }

   private Number getTextSize() {
      return (Number)textSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
   }

   public static final boolean shouldLividSolverHelper() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }

   public static final boolean shouldLividSolverStep() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }

   private void handleComponent(EntityRenderStateEvent entityRenderStateEvent) {
      EntityOutlineEffect entityOutlineEffect;
      switch (this.getRenderType()) {
         case 1:
            entityOutlineEffect = new EntityOutlineEffect.Stroke(this.getOutlineThickness().floatValue(), this.getOutlineInnerThickness().floatValue());
            break;
         case 2:
            entityOutlineEffect = new EntityOutlineEffect.Glow(this.getGlowRadius().floatValue(), this.getGlowIntensity().floatValue(), this.getGlowFalloff().floatValue());
            break;
         default:
            return;
      }

      EntityOutlineEffect entityOutlineEffect2 = entityOutlineEffect;
      EntityOutlineRenderer.processEntityRenderState(entityRenderStateEvent.getRenderState(), new EntityOutlineStyle(this.getHighlightColor().getRGB(), entityOutlineEffect2, this.getThroughWalls()));
   }

   public static final Unit handleLividSolverNow(boolean flag) {
      if (!flag) {
         timestamp = null;
      }

      return Unit.INSTANCE;
   }

   private int getRenderType() {
      return ((Number)renderTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }

   private boolean getHideWrong() {
      return (Boolean)hideWrongSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   public static final boolean shouldLividSolverPass() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 1;
   }

   private boolean getShowHp() {
      return (Boolean)showHpSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   private boolean getThroughWalls() {
      return (Boolean)throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private long resolveLividSolver() {
      long val;
      if (timestamp != null) {
         long val2 = timestamp.longValue();
         val = val2 - ServerTickTracker.INSTANCE.getTotalServerTicks();
      } else {
         val = -1L;
      }

      return val;
   }


   public static final boolean shouldLividSolverDetail() {
      return !INSTANCE.getEnabled();
   }

   private Color getHighlightColor() {
      return (Color)highlightColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   @Subscribe
   private void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
      if (this.shouldLividSolverCached()) {
         if (abstractClientPlayer != null) {
            AbstractClientPlayer abstractClientPlayer2 = abstractClientPlayer;
            AbstractClientPlayer abstractClientPlayer3 = abstractClientPlayer2.isAlive() && !abstractClientPlayer2.isRemoved() ? abstractClientPlayer2 : null;
            if (abstractClientPlayer3 != null) {
               AbstractClientPlayer abstractClientPlayer4 = abstractClientPlayer3;
               if (entityRenderStateEvent.getEntity() == abstractClientPlayer4) {
                  this.handleComponent(entityRenderStateEvent);
                  return;
               }

               if (this.getHideWrong() && !abstractClientPlayer4.isSleeping() && this.matchesEntity(entityRenderStateEvent.getEntity(), abstractClientPlayer4.getGameProfile().name())) {
                  entityRenderStateEvent.getRenderState().isInvisible = true;
                  entityRenderStateEvent.getRenderState().nameTag = null;
                  entityRenderStateEvent.getRenderState().scoreText = null;
                  entityRenderStateEvent.getRenderState().displayFireAnimation = false;
                  entityRenderStateEvent.getRenderState().shadowRadius = 0.0F;
                  EntityRenderState renderState = entityRenderStateEvent.getRenderState();
                  LivingEntityRenderState livingEntityRenderState = renderState instanceof LivingEntityRenderState ? (LivingEntityRenderState)renderState : null;
                  if (renderState instanceof LivingEntityRenderState) {
                     livingEntityRenderState.isInvisibleToPlayer = true;
                  }

                  return;
               }

               return;
            }
         }
      }
   }

   public static final boolean shouldLividSolverCore() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 0;
   }

   public static final class AbstractClientPlayerFilter implements Function1 {
      public static final LividSolverFeature.AbstractClientPlayerFilter INSTANCE = new LividSolverFeature.AbstractClientPlayerFilter();

      public final Boolean canPlayerFilter(Object obj) {
         return obj instanceof AbstractClientPlayer;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canPlayerFilter(obj);
      }
   }
}
