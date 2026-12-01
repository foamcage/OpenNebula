package zip.nebula.client.feature.misc.general;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.SkyBlockEvents.HypixelMobSpawnEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.MiscModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.human.MouseMovementSimulator;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class JerryHandlerFeature implements FeatureBase {
   public static final JerryHandlerFeature INSTANCE = new JerryHandlerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory jerryHandlerCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiscModule.INSTANCE.getConfigManager(), "Jerry Handler", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Attack Jerries", null, null, null, 28, null);
   public static LivingEntity livingEntity;
   public static boolean active;
   public static boolean currentActive;
   public static MacroBase statusTracker;
   public static Vec3 targetPosition;
   public static final MeleeCombatStrategy combatHelper = new MeleeCombatStrategy(null, 1, null);
   public static final CooldownTimer sessionTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.MINUTES));
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));

   public final String getKillingJerry() {
      return active ? "Killing Jerry" : null;
   }


   public static final void updateJerryHandler() {
      if (active && currentActive) {
         INSTANCE.updateJerryHandlerCached();
      }
   }

   public final void updateJerryHandlerNow() {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         MacroBase macroBase;
         String str;
         label23: {
            macroBase = activeMacro;
            active = true;
            currentActive = false;
            statusTracker = macroBase;
            targetPosition = MinecraftAccessor.getPlayer().position();
            sessionTimer.reset();
            if (livingEntity != null) {
               Component name = livingEntity.getName();
               if (name != null) {
                  str = name.getString();
                  if (str != null) {
                     break label23;
                  }
               }
            }

            str = "Jerry";
         }

         NebulaChatLogger.processText("Jerry Handler", "Killing " + str);
         macroBase.pause(MacroInterruptType.JERRY);
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      }
   }




   public static final void updateJerryHandlerSafe() {
      NebulaChatLogger.processTextPrimary("Jerry Handler", "Can't reach the Jerry, skipping it");
      FireVeilController.INSTANCE.stopIfRunning();
      livingEntity = null;
   }

   private void updateJerryHandlerDirect() {
      if (active) {
         active = false;
         statusTracker = null;
         targetPosition = null;
         FireVeilController.INSTANCE.stopIfRunning();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }
   }

   private void updateJerryHandlerFast() {
      LivingEntity livingEntity2 = livingEntity;
      if (livingEntity2 != null && this.canLivingEntity(livingEntity2)) {
         Runnable task = JerryHandlerFeature::updateJerryHandlerSafe;
         FireVeilController.INSTANCE
            .updateFB(
               CombatTargetExtensions.asCombatTarget(livingEntity2),
               new FireVeilController.CombatSettings(combatHelper, new PathfindingEngine.Settings(
                     null,
                     ((kotlin.jvm.functions.Function1) str -> JerryHandlerFeature.handleJerryHandler((java.lang.String) str)),
                     null,
                     0.0,
                     null,
                     null,
                     0.0,
                     false,
                     0L,
                     null,
                     null,
                     null,
                     null,
                     null,
                     null,
                     null,
                     false,
                     131069,
                     null
                  ), task, task)
            );
      } else {
         FireVeilController.INSTANCE.stopIfRunning();
         livingEntity = null;
         this.updateJerryHandlerActive();
      }
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final Unit handleJerryHandler(String str) {
      NebulaChatLogger.logText("Jerry Handler", "Couldn't walk to the Jerry: " + str);
      return Unit.INSTANCE;
   }


   public static final Unit handleJerryHandlerNow(String str) {
      NebulaChatLogger.logText("Jerry Handler", "Couldn't walk back: " + str);
      if (active && currentActive) {
         INSTANCE.updateJerryHandlerCached();
      }

      return Unit.INSTANCE;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return jerryHandlerCategory;
   }


   @Subscribe
   private void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == MacroInterruptType.JERRY) {
         this.updateJerryHandlerDirect();
      }
   }



   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      livingEntity = null;
      if (active) {
         this.updateJerryHandlerCached();
      }
   }








   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(JerryHandlerFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
   }

   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      this.updateJerryHandlerDirect();
      livingEntity = null;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (active) {
         MacroBase macroBase = statusTracker;
         if (macroBase == null || MacroLifecycleManager.INSTANCE.getActiveMacro() != macroBase || macroBase.getPauseReason() != MacroInterruptType.JERRY) {
            this.updateJerryHandlerDirect();
         } else if (CooldownTimer.hasElapsedWithDefaults(sessionTimer, false, 1, null)) {
            NebulaChatLogger.processTextPrimary("Jerry Handler", "Couldn't kill the Jerry in time, continuing");
            livingEntity = null;
            this.updateJerryHandlerCached();
         } else {
            if (!currentActive) {
               this.updateJerryHandlerFast();
            }
         }
      }
   }

   private boolean canLivingEntity(LivingEntity livingEntity2) {
      return !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity2) && livingEntity2.isAlive();
   }

   @Subscribe
   private void onHypixelMobSpawnEvent(HypixelMobSpawnEvent hypixelMobSpawnEvent) {
      if (this.getEnabled()
         && MacroLifecycleManager.INSTANCE.hasState()
         && hypixelMobSpawnEvent.getMobName().endsWith(" Jerry")) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            ArmorStand nametagEntity = hypixelMobSpawnEvent.getNametagEntity();
            if (nametagEntity != null) {
               Component customName = nametagEntity.getCustomName();
               if (customName != null) {
                  String text = customName.getString();
                  if (text != null) {
                     String str = text;
                     Iterable iterable = MobHeadTextureUtil.resolveItemsForPlayer(player2);
                     boolean flag;
                     if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                        flag = true;
                     } else {
                        Iterator it = iterable.iterator();

                        flag = true;
                        while (it.hasNext()) {

                           Object obj = it.next();
                           String text2 = (String)obj;
                           if (str.contains(text2 + "'s ")) {
                              flag = false;
                              break;
                           }
                        }
                     }

                     if (flag) {
                        return;
                     }

                     NebulaChatLogger.logText("Jerry Handler", "Own " + hypixelMobSpawnEvent.getMobName() + " spawned");
                     livingEntity = hypixelMobSpawnEvent.getEntity();
                     return;
                  }
               }
            }
         }
      }
   }

   public final boolean shouldJerryHandler() {
      return active || !CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null);
   }

   public final boolean shouldJerryHandlerNow() {
      if (this.getEnabled() && !active) {
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro == null) {
            return false;
         } else {
            MacroBase macroBase = activeMacro;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player == null) {
               return false;
            } else {
               LocalPlayer player2 = player;
               if (!macroBase.isPaused() && MinecraftAccessor.getInstance().gui.screen() == null && !HotbarSwapManager.INSTANCE.isState()) {
                  if (livingEntity != null) {
                     LivingEntity livingEntity2 = livingEntity;
                     LivingEntity livingEntity3 = INSTANCE.canLivingEntity(livingEntity2) ? livingEntity2 : null;
                     if (livingEntity3 != null) {
                        LivingEntity livingEntity4 = livingEntity3;
                        return (double)player2.distanceTo(livingEntity4) <= 25.0;
                     }
                  }

                  livingEntity = null;
                  return false;
               } else {
                  return false;
               }
            }
         }
      } else {
         return false;
      }
   }

   private void updateJerryHandlerCached() {
      MacroBase macroBase = statusTracker;
      this.updateJerryHandlerDirect();
      timeoutTimer.reset();
      if (macroBase != null) {
         macroBase.unpause(MacroInterruptType.JERRY);
      }
   }

   private void updateJerryHandlerActive() {
      Vec3 vec = targetPosition;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (vec != null && player != null && !(player.position().distanceTo(vec) <= 3.0)) {
         currentActive = true;
         PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromVec3(vec),
            null,
            new PathfindingEngine.Settings(((Runnable) JerryHandlerFeature::updateJerryHandler), ((kotlin.jvm.functions.Function1) str -> JerryHandlerFeature.handleJerryHandlerNow((java.lang.String) str))),
            null,
            10,
            null
         );
      } else {
         this.updateJerryHandlerCached();
      }
   }

}
