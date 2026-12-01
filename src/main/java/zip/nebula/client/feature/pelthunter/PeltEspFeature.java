package zip.nebula.client.feature.pelthunter;

import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonObjectBuilder;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.wolf.Wolf;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.combat.PeltHunterModule;
import zip.nebula.client.network.telemetry.NebulaTelemetryClient;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class PeltEspFeature implements FeatureBase {
   public static final PeltEspFeature INSTANCE = new PeltEspFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory peltEspCategory = ConfigManager.getOrCreateCategoryWithDefaults(PeltHunterModule.INSTANCE.getConfigManager(), "Pelt ESP", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Pelt ESP", null, null, null, 28, null);
   public static final ToggleSetting showTracesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Show Traces", "Shows lines from the middle of the screen to the pelts.", null, null, 24, null
   );
   public static final ToggleSetting autoAcceptSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Auto Accept", "Automatically accepts Trevor quest.", null, null, 24, null
   );
   public static final DropdownSetting afterHuntActionDelegate;
   public static PeltRarity peltRarity;
   public static Animal animal;
   public static Vec3 targetPosition;
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
   public static CooldownTimer cooldownTimer;

   private boolean getShowTraces() {
      return (Boolean)showTracesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private boolean getAutoAccept() {
      return (Boolean)autoAcceptSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   private int getAfterHuntAction() {
      return ((Number)afterHuntActionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
   }

   public final PeltRarity getPeltRarity() {
      return peltRarity;
   }




   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() != null) {
         cooldownTimer = null;
      }

      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND
         && MinecraftAccessor.getPlayer() != null
         && ((cooldownTimer != null) && (cooldownTimer.hasElapsed(true)))) {
         String[] strs = new String[]{"ABIPHONE"};
         if (SkyBlockMenuHelper.INSTANCE.resolveCount(strs) == null) {
            cooldownTimer = null;
            NebulaChatLogger.processTextPrimary("Pelt Hunter", "No Abiphone in the hotbar, cannot call Trevor.");
         } else {
            NebulaChatLogger.processTextAlt("/call trevor", true);
         }
      }

      if (this.getEnabled() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND) {
         PeltRarity peltRarity2 = peltRarity;
         if (peltRarity2 != null) {
            animal = PeltEspFeature.PeltAnimalMatcher.INSTANCE.resolveAnimal(peltRarity2);
         } else if (timeoutTimer.hasElapsed(true)) {
            for (PeltRarity peltRarity3 : ((Iterable<PeltRarity>)(PeltRarity.getEntries()))) {
               Animal animal2 = PeltEspFeature.PeltAnimalMatcher.INSTANCE.resolveAnimal(peltRarity3);
               if (animal2 != null) {
                  animal = animal2;
                  peltRarity = peltRarity3;
                  NebulaChatLogger.processText("Pelt Hunter", "Found " + peltRarity3.name() + " animal");
                  break;
               }
            }
         }

         if (animal != null) {
            targetPosition = animal.position();
         }
      }
   }

   public static final Unit handlePeltEsp(int idx) {
      cooldownTimer = null;
      return Unit.INSTANCE;
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND) {
         Animal animal2 = animal;
         if (peltRarity != null) {
            Color color = peltRarity.getColor();
            if (color != null) {
               Color color2 = color;
               if (animal2 != null && animal2.isAlive()) {
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE,
                     render3DEvent,
                     MobHeadTextureUtil.resolveBoundsForEntity(animal2, render3DEvent.getTickDelta()),
                     ColorUtil.withAlpha(color2, 80),
                     ColorUtil.withAlpha(color2, 150),
                     0.0,
                     false,
                     false,
                     8,
                     null
                  );
                  if (this.getShowTraces()) {
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE, render3DEvent, MobHeadTextureUtil.resolveVecForEntity(animal2, render3DEvent.getTickDelta()), color2, 3.0, false, 8, null
                     );
                  }
               } else if (targetPosition != null && this.getShowTraces()) {
                  WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, targetPosition, Color.GRAY, 0.0, false, 12, null);
               }

               return;
            }
         }
      }
   }

   public final void updatePeltEsp() {
      cooldownTimer = null;
      peltRarity = null;
      animal = null;
      targetPosition = null;
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      try {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         if (MacroLifecycleManager.INSTANCE.getActiveMacro() != null) {
            cooldownTimer = null;
         }

         if (cooldownTimer != null) {
            if (Objects.equals(str, "Unknown Abiphone Contact!") || Objects.equals(str, "You have not added this Contact to your Abiphone!")) {
               cooldownTimer = null;
               NebulaChatLogger.processTextPrimary("Pelt Hunter", "Trevor is not an available Abiphone contact.");
            } else if (str.startsWith("[NPC] Trevor: You already have a mob spawned")) {
               cooldownTimer = null;
            } else if (str.startsWith("[NPC] Trevor: Try coming back in")) {
               if (cooldownTimer != null) {
                  CooldownTimer cooldownTimer2 = cooldownTimer;
                  CharSequence text = str;
                  Appendable sb = new StringBuilder();
                  int idx = 0;

                  for (int i = text.length(); idx < i; idx++) {
                     char ch = text.charAt(idx);
                     if (Character.isDigit(ch)) {
                        sb.append(ch);
                     }
                  }

                  String text2 = ((StringBuilder)sb).toString();
                  CooldownTimer cooldownTimer3 = cooldownTimer2;
                  Integer parsedInt = StringsKt.toIntOrNull(text2);
                  long val;
                  if (parsedInt != null) {
                     int index = parsedInt.intValue();
                     long val2 = DurationKt.toDuration(RangesKt.coerceAtLeast(index - 2, 0), DurationUnit.SECONDS);
                     cooldownTimer3 = cooldownTimer2;
                     val = val2;
                  } else {
                     val = DurationKt.toDuration(10, DurationUnit.SECONDS);
                  }

                  cooldownTimer3.rewindByDuration(val);
               }
            } else if (str.startsWith("\u2706 RING...")
               || str.startsWith("[NPC] Trevor:")) {
               if (cooldownTimer != null) {
                  cooldownTimer.rewindByDuration(DurationKt.toDuration(10, DurationUnit.SECONDS));
               }
            }
         }

         if (str.startsWith("Accept the trapper")) {
            cooldownTimer = null;
            if (this.getAutoAccept()) {
               Iterable siblings = receive.getMessage().getSiblings();
               Iterator it = siblings.iterator();

               Object obj;
               obj = null;
               while (it.hasNext()) {
                     Object item = it.next();
                     Component component = (Component)item;
                     ClickEvent clickEvent = component.getStyle().getClickEvent();
                     if ((clickEvent != null ? clickEvent.action() : null) != Action.RUN_COMMAND
                        || !(((RunCommand)clickEvent).command()).endsWith("YES")) {
                        continue;
                     }

                     obj = item;
                     break;
                  }

               Component component2 = (Component)obj;
               if (component2 != null) {
                  String text3 = ((RunCommand)component2.getStyle().getClickEvent()).command();
                  NebulaChatLogger.processTextAlt(text3, true);
               }
            }
         } else if (!str.startsWith("[NPC] Trevor: You can find your")) {
            if (str.startsWith("Killing the animal rewarded you")
               || str.startsWith("Your mob died randomly")) {
               Integer parsedInt2 = StringsKt.toIntOrNull(
                  KotlinStringUtils.substringAfterLast(KotlinReflectBridge.StringsKt_substringBefore$default(str, " pelts.", null, 2, null), " ")
               );
               int index2 = parsedInt2 != null ? parsedInt2 : 0;
               if (index2 > 0 && Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), PeltHunterFeature.INSTANCE)) {
                  RotationController.INSTANCE.stopTask();
                  PeltHunterFeature.INSTANCE.getPeltsStat().applyDistance((double)index2);
                  PeltHunterFeature.INSTANCE.getKilledStat().applyDistance(1.0);
                  if (peltRarity == PeltRarity.ELUSIVE) {
                     JsonObjectBuilder jsonObjectBuilder = new JsonObjectBuilder();
                     String text4 = "PELT_ELUSIVE_KILL";
                     JsonElementBuildersKt.put(jsonObjectBuilder, "peltsEarned", index2);
                     JsonElementBuildersKt.put(jsonObjectBuilder, "totalPeltsEarned", PeltHunterFeature.INSTANCE.getPeltsStat().toString());
                     NebulaTelemetryClient.INSTANCE.sendTelemetryPayload(text4, jsonObjectBuilder.build());
                  }
               }

               this.updatePeltEsp();
            } else if (str.startsWith("Return to the Trapper soon to get a new animal to hunt!")
               || str.startsWith("You ran out of time and the animal disappeared!")
               || str.startsWith("The animal saw you and disappeared!")) {
               if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), PeltHunterFeature.INSTANCE)) {
                  PeltHunterFeature.INSTANCE.executePeltHunterNativeSafe();
               }

               this.updatePeltEsp();
               if (MacroLifecycleManager.INSTANCE.getActiveMacro() == null) {
                  switch (this.getAfterHuntAction()) {
                     case 1:
                        NebulaChatLogger.processTextAlt("/warp trapper", true);
                        break;
                     case 2:
                        CooldownTimer cooldownTimer4 = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
                        boolean matched = false;
                        cooldownTimer4.rewindByDuration(DurationKt.toDuration(0, DurationUnit.SECONDS));
                        cooldownTimer = cooldownTimer4;
                  }
               }
            } else if (str.startsWith("You may now Fast Travel to Mushroom Desert - Trapper's Den!")) {
               NebulaChatLogger.processText("Pelt Hunter", "Fast Travel to Trapper's Den unlocked!");
            }
         } else {
            cooldownTimer = null;
            String text5 = str.toLowerCase(Locale.ROOT);
            Iterable entries = PeltRarity.getEntries();
            Iterator it2 = entries.iterator();

            Object item2;
            item2 = null;
            while (it2.hasNext()) {
                  Object item3 = it2.next();
                  PeltRarity peltRarity2 = (PeltRarity)item3;
                  CharSequence text6 = text5;
                  if (!new Regex("\\b" + peltRarity2.name().toLowerCase(Locale.ROOT) + "\\b").containsMatchIn(text6)) {
                     continue;
                  }

                  item2 = item3;
                  break;
               }

            peltRarity = (PeltRarity)item2;
            animal = null;
            targetPosition = null;
         }
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }


   @Override
   public SettingCategory getSettingCategory() {
      return peltEspCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(PeltEspFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(PeltEspFeature.class, "showTraces", "getShowTraces()Z", 0),
         new PropertyReference1Impl(PeltEspFeature.class, "autoAccept", "getAutoAccept()Z", 0),
         new PropertyReference1Impl(PeltEspFeature.class, "afterHuntAction", "getAfterHuntAction()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"None", "Warp to Trapper", "Call Trapper"};
      afterHuntActionDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "After Hunt Action", null, strs, null, ((kotlin.jvm.functions.Function1) number -> PeltEspFeature.handlePeltEsp(((java.lang.Number) number).intValue())), 20, null);
   }

   public final Animal getAnimal() {
      return animal;
   }

   @Subscribe
   private void onResumed(MacroLifecycleEvent.Resumed resumed) {
      cooldownTimer = null;
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updatePeltEsp();
   }


   public final static class PeltAnimalMatcher {
      public static final PeltEspFeature.PeltAnimalMatcher INSTANCE = new PeltEspFeature.PeltAnimalMatcher();

      public final boolean canAnimal(Animal animal2, PeltRarity peltRarity2) {
         double value = MobHeadTextureUtil.resolveDistanceForEntity(animal2);
         if (animal2 instanceof Horse && ((30000.0 <= value) && (value <= 60000.0))) {
            return peltRarity2 == PeltRarity.ELUSIVE;
         } else {
            double value2 = animal2 instanceof Horse ? value / 2.0 : value;
            return (int)value2 == peltRarity2.getCounter();
         }
      }

      public final Animal resolveAnimal(PeltRarity peltRarity2) {
         Sequence sequence = MobHeadTextureUtil.getSequence();
         sequence = SequencesKt.filter(sequence, PeltEspFeature.PeltAnimalMatcher.AnimalFilter.INSTANCE);
         Iterator it = sequence.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item = it.next();
            Animal animal2 = (Animal)item;
            if (!(animal2 instanceof Wolf) && animal2.tickCount > 30 && INSTANCE.canAnimal(animal2, peltRarity2)) {
               obj = item;
               break;
            }
         }

         return (Animal)obj;
      }

      public static final class AnimalFilter implements Function1 {
         public static final PeltEspFeature.PeltAnimalMatcher.AnimalFilter INSTANCE = new PeltEspFeature.PeltAnimalMatcher.AnimalFilter();

         public final Boolean canAnimalFilter(Object obj) {
            return obj instanceof Animal;
         }

         @Override
         public Object invoke(Object obj) {
            return this.canAnimalFilter(obj);
         }
      }
   }
}
