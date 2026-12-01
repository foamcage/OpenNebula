package zip.nebula.client.module.combat;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.slayer.AbstractSlayerMacro;
import zip.nebula.client.feature.slayer.BloodfiendSlayerFeature;
import zip.nebula.client.feature.slayer.InfernoBossController;
import zip.nebula.client.feature.slayer.InfernoPillarTracker;
import zip.nebula.client.feature.slayer.InfernoSlayerFeature;
import zip.nebula.client.feature.slayer.inferno.InfernoVanquisherWatcher;
import zip.nebula.client.feature.slayer.RevenantSlayerSettingsFeature;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.core.SlayerCocoonWatcher;
import zip.nebula.client.feature.slayer.core.SlayerCommand;
import zip.nebula.client.feature.slayer.core.SlayerFireVeilHelper;
import zip.nebula.client.feature.slayer.SlayerMaddoxNavigator;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.hud.SlayerMinibossTracker;
import zip.nebula.client.feature.slayer.core.SlayerQuestStage;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.feature.slayer.SlayerSpawnSoundWatcher;
import zip.nebula.client.feature.slayer.SvenSlayerSettingsFeature;
import zip.nebula.client.feature.slayer.TarantulaSlayerFeature;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class SlayerModule extends FeatureModule {
   public static final SlayerModule INSTANCE = new SlayerModule();
   public static final String SKULL_LABEL = "skull";
   public static final long timestamp = ColorKt.Color(4294923605L);
   public static final Role requiredRole = Role.Premium;
   public static List items;
   public static List ITEMS;
   public long getTimestamp() {
      return timestamp;
   }

   @Override
   public Role getRequiredRole() {
      return requiredRole;
   }

   @Override
   public String getIconName() {
      return SKULL_LABEL;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return items;
   }

   @Override
   public Color getAccentColor() {
      return ComposeGraphics.colorBox(this.getTimestamp());
   }

   @Override
   public List getMacros() {
      AbstractSlayerMacro[] abstractSlayerMacros = new AbstractSlayerMacro[]{RevenantSlayerSettingsFeature.INSTANCE, SvenSlayerSettingsFeature.INSTANCE, null, null, null, null};
      abstractSlayerMacros[2] = TarantulaSlayerFeature.INSTANCE;
      abstractSlayerMacros[3] = VoidgloomSlayerMacroFeature.INSTANCE;
      abstractSlayerMacros[4] = BloodfiendSlayerFeature.INSTANCE;
      abstractSlayerMacros[5] = InfernoSlayerFeature.INSTANCE;
      return CollectionsKt.listOf(abstractSlayerMacros);
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return ITEMS;
   }

   public SlayerModule() {
      super("Combat", "Slayer", "Revenant, Tarantula, Sven and Voidgloom slayer macro for melee, bow and Hyperion setups.");
   }


   public final static class InfernoPillarRenderer {
      public static final SlayerModule.InfernoPillarRenderer INSTANCE = new SlayerModule.InfernoPillarRenderer();
      public static final java.awt.Color color = new java.awt.Color(187, 134, 252);
      public static final java.awt.Color secondaryColor = new java.awt.Color(255, 85, 85);
      public static final java.awt.Color altColor = new java.awt.Color(85, 255, 85);
      public static final java.awt.Color fallbackColor = ColorUtil.withAlpha(altColor, 60);
      public static final java.awt.Color extraColor = new java.awt.Color(136, 136, 136);
      public static final java.awt.Color auxColor = new java.awt.Color(255, 170, 0);

      @Subscribe
      public final void onRender3DEvent(Render3DEvent render3DEvent) {
         LivingEntity livingEntity;
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         label127:
         if (activeMacro instanceof AbstractSlayerMacro
            && !((AbstractSlayerMacro)activeMacro).isPaused()
            && !((AbstractSlayerMacro)activeMacro).isTravelling()
            && SlayerQuestTracker.INSTANCE.getUiState() == SlayerQuestStage.Started
            && FireVeilController.INSTANCE.isRunning()) {
            CombatTarget fb = FireVeilController.INSTANCE.getFB();
            if (fb != null) {
               livingEntity = fb.getTargetEntity();
               if (livingEntity != null) {
                  LivingEntity livingEntity2 = livingEntity;
                  livingEntity = !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity2) && livingEntity2 != SlayerBossEntityTracker.INSTANCE.getLivingEntity() ? livingEntity2 : null;
                  break label127;
               }
            }

            livingEntity = null;
         } else {
            livingEntity = null;
         }

         LivingEntity livingEntity3 = livingEntity;
         Vec3 position = SlayerBossEntityTracker.INSTANCE.getPosition();
         if (position != null) {
            Vec3 vec = position;
            AABB bounds = new AABB(vec.x - 0.25, vec.y - 0.25, vec.z - 0.25, vec.x + 0.25, vec.y + 0.25, vec.z + 0.25);
            WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, bounds, ColorUtil.withAlpha(color, 80), color, 1.0, false, false);
         }

         livingEntity = SlayerBossEntityTracker.INSTANCE.getLivingEntity();
         if (livingEntity != null) {
            LivingEntity livingEntity4 = livingEntity;
            if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity4) && !InfernoBossController.INSTANCE.isEntry()) {
               WorldRender3D.INSTANCE
                  .handleRenderDEvent(
                     render3DEvent,
                     MobHeadTextureUtil.resolveBoundsForEntity(livingEntity4, render3DEvent.getTickDelta()),
                     ColorUtil.withAlpha(color, 60),
                     color,
                     1.0,
                     false,
                     false
                  );
            }
         }

         Iterable values = InfernoBossController.INSTANCE.getEntries().values();

         for (Object item : values) {
            LivingEntity livingEntity5 = (LivingEntity)item;
            java.awt.Color color2 = Objects.equals(livingEntity5, InfernoBossController.INSTANCE.getLivingEntity()) ? color : extraColor;
            if (!MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity5)) {
               WorldRender3D.INSTANCE
                  .handleRenderDEvent(
                     render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(livingEntity5, render3DEvent.getTickDelta()), ColorUtil.withAlpha(color2, 60), color2, 1.0, false, false
                  );
            }
         }

         if (livingEntity3 != null) {
            WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(livingEntity3, render3DEvent.getTickDelta()), fallbackColor, altColor, 1.0, false, false);
         }

         values = SlayerMinibossTracker.INSTANCE.getEntriesList();

         for (Object item2 : values) {
            LivingEntity livingEntity6 = (LivingEntity)item2;
            if (livingEntity6 != livingEntity3 && !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity6)) {
               WorldRender3D.INSTANCE
                  .handleRenderDEvent(
                     render3DEvent,
                     MobHeadTextureUtil.resolveBoundsForEntity(livingEntity6, render3DEvent.getTickDelta()),
                     ColorUtil.withAlpha(secondaryColor, 60),
                     secondaryColor,
                     1.0,
                     false,
                     false
                  );
            }
         }

         values = InfernoPillarTracker.INSTANCE.getItems();

         for (Object item3 : values) {
            InfernoPillarTracker.EntitySnapshot entitySnapshot = (InfernoPillarTracker.EntitySnapshot)item3;
            java.awt.Color color3 = entitySnapshot.isEnabled() ? auxColor : extraColor;
            WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, entitySnapshot.getBounds(), ColorUtil.withAlpha(color3, 60), color3, 2.0, false, false);
            if (entitySnapshot.isEnabled()) {
               WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, entitySnapshot.getBounds().getCenter(), color3, 2.0, false, 8, null);
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  new Vec3(entitySnapshot.getBounds().getCenter().x, entitySnapshot.getBounds().maxY + 1.2, entitySnapshot.getBounds().getCenter().z),
                  NebulaChatLogger.resolveLabelComponent(entitySnapshot.getCount() + "s " + entitySnapshot.getSecondaryCount() + " hits"),
                  color3,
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

         Vec3 entriesList = InfernoPillarTracker.INSTANCE.getEntriesList();
         if (entriesList != null) {
            Vec3 vec2 = entriesList;
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               vec2,
               NebulaChatLogger.resolveLabelComponent("Pillar incoming"),
               auxColor,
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

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         ITEMS = CollectionsKt.listOf(SlayerCommand.INSTANCE);
         Object[] objs = new Object[]{
            SlayerQuestTracker.INSTANCE,
            SlayerBossEntityTracker.INSTANCE,
            SlayerSpawnSoundWatcher.INSTANCE,
            SlayerFireVeilHelper.INSTANCE,
            SlayerMinibossTracker.INSTANCE,
            InfernoVanquisherWatcher.INSTANCE,
            SlayerCocoonWatcher.INSTANCE,
            SlayerModule.InfernoPillarRenderer.INSTANCE,
            SlayerMaddoxNavigator.INSTANCE,
            InfernoBossController.INSTANCE,
            InfernoPillarTracker.INSTANCE,
            SlayerMainFeature.INSTANCE
         };
         items = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
