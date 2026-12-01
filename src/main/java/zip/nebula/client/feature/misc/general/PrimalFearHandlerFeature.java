package zip.nebula.client.feature.misc.general;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.TickScheduler;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.SkyBlockEvents.HypixelMobSpawnEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.MiscModule;
import zip.nebula.client.util.entity.HypixelMobTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.human.IdleLookHandle;
import zip.nebula.client.util.rotation.human.MouseMovementSimulator;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class PrimalFearHandlerFeature implements FeatureBase {
   public static final PrimalFearHandlerFeature INSTANCE = new PrimalFearHandlerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory primalFearHandlerCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiscModule.INSTANCE.getConfigManager(), "Primal Fear Handler", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Attack Primal Fears", null, null, null, 28, null);
   public static final DropdownSetting whenSummonedDelegate;
   public static final Set TRACKED_SET;
   public static final Set ACTIVE_TRACKED_SET;
   public static final Map ENTRIES_BY_KEY;
   public static final Map ACTIVE_ENTRIES_BY_KEY;
   public static LivingEntity waitingForPrimalFear;
   public static CooldownTimer cooldownTimer;
   public static Vec3 targetPosition;
   public static IdleLookHandle component;
   public static String label;
   public static ItemEntity itemEntity;
   public static boolean active;
   public static PrimalFearHandlerFeature.HandlerState handlerState;
   public static MacroBase statusTracker;
   public static Vec3 activeTargetPosition;
   public static final MeleeCombatStrategy combatHelper;
   public static final CooldownTimer activeCooldownTimer;
   public static final CooldownTimer currentCooldownTimer;
   public static final CooldownTimer primaryCooldownTimer;
   public static final CooldownTimer secondaryCooldownTimer;

   private void updateFearHandler() {
      Object player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = ((LocalPlayer) player);
         AABB bounds = player2.getBoundingBox().inflate(3.0);
         Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
         List list = SequencesKt.toList(SequencesKt.filter(SequencesKt.filter(sequence, PrimalFearHandlerFeature.ItemEntityFilter.INSTANCE), ((kotlin.jvm.functions.Function1) itemEntity -> PrimalFearHandlerFeature.canItemEntity((ItemEntity) itemEntity))));
         if (!list.isEmpty()) {
            Iterable iterable = list;
            Map map = new LinkedHashMap();

            for (Object item : iterable) {
               ItemEntity itemEntity2 = (ItemEntity)item;
               Item itemStack = itemEntity2.getItem().getItem();
               Object obj = map.get(itemStack);
               if (obj == null) {
                  Object list2 = new ArrayList();
                  map.put(itemStack, ((List) list2));
                  player = ((list2));
               } else {
                  player = obj;
               }

               List list3 = (List)player;
               list3.add(item);
            }

            Iterable values = map.values();
            boolean matched;
            if (values instanceof Collection && ((Collection)values).isEmpty()) {
               matched = false;
            } else {
               label116: {
                  for (Object item2 : values) {
                     List list4 = (List)item2;
                     if (list4.size() > 1) {
                        matched = true;
                        break label116;
                     }
                  }

                  matched = false;
               }
            }

            if (matched) {
               NebulaChatLogger.logText("Primal Fear Handler", "Found " + list.size() + " Vegan Crawler foods around, not guessing which are ours");
               label = null;
            } else {
               Iterable iterable2 = list;
               Iterator it = iterable2.iterator();

               player = null;
               while (it.hasNext()) {
                     Object item3 = it.next();
                     ItemEntity itemEntity3 = (ItemEntity)item3;
                     if (!Objects.equals(itemEntity3.getItem().getItem(), ACTIVE_ENTRIES_BY_KEY.get(label))) {
                        continue;
                     }

                     player = item3;
                     break;
                  }

               Object itemEntity4 = (player);
               if ((ItemEntity)(player) == null) {
                  Iterable iterable3 = list;
                  Iterator it2 = iterable3.iterator();
                  if (!it2.hasNext()) {
                     throw new NoSuchElementException();
                  }

                  Object item4 = it2.next();
                  if (!it2.hasNext()) {
                     player = item4;
                  } else {
                     ItemEntity itemEntity5 = (ItemEntity)item4;
                     float distance = itemEntity5.distanceTo(player2);

                     do {
                        Object item5 = it2.next();
                        ItemEntity itemEntity6 = (ItemEntity)item5;
                        float distance2 = itemEntity6.distanceTo(player2);
                        if (Float.compare(distance, distance2) > 0) {
                           item4 = item5;
                           distance = distance2;
                        }
                     } while (it2.hasNext());

                     player = item4;
                  }

                  itemEntity4 = (player);
               }

               ItemEntity itemEntity7 = ((ItemEntity) itemEntity4);
               NebulaChatLogger.logText("Primal Fear Handler", "Going for the " + itemEntity7.getItem().getHoverName().getString() + " as a " + label);
               itemEntity = itemEntity7;
            }
         }
      }
   }

   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      if (cooldownTimer != null && targetPosition == null) {
         Packet packet = pre.getPacket();
         if (packet instanceof ClientboundLevelParticlesPacket) {
            ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = (packet instanceof ClientboundLevelParticlesPacket ? (ClientboundLevelParticlesPacket)packet : null);
            if (Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.ENTITY_EFFECT) && clientboundLevelParticlesPacket.getCount() == 0 && clientboundLevelParticlesPacket.isOverrideLimiter()) {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null) {
                  LocalPlayer player2 = player;
                  Vec3 vec = new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ());
                  if (!(player2.position().distanceTo(vec) > 25.0)) {
                     NebulaChatLogger.logText(
                        "Primal Fear Handler",
                        "Primal Fear spawning at "
                           + NebulaRuntime.resolveTextEntry(vec)
                           + ", "
                           + NebulaRuntime.formatText(player2.position().distanceTo(vec))
                           + " blocks away"
                     );
                     targetPosition = vec;
                  }
               }
            }
         }
      }
   }

   private boolean isFearHandler() {
      return this.getWhenSummoned() == 1;
   }

   private boolean canLivingEntity(LivingEntity livingEntity) {
      return !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity) && livingEntity.isAlive();
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   @Subscribe
   private void onHypixelMobSpawnEvent(HypixelMobSpawnEvent hypixelMobSpawnEvent) {
      if (this.getEnabled() && MacroLifecycleManager.INSTANCE.hasState() && this.matchesEntity(hypixelMobSpawnEvent.getEntity())) {
         NebulaChatLogger.logText("Primal Fear Handler", "Own Primal Fear spawned: " + hypixelMobSpawnEvent.getEntity().getName().getString());
         waitingForPrimalFear = hypixelMobSpawnEvent.getEntity();
         cooldownTimer = null;
      }
   }

   @Subscribe
   private void onPreAlt(PacketProcessEvent.Pre pre) {
      if (active) {
         Packet packet = pre.getPacket();
         if (packet instanceof ClientboundSetTitleTextPacket) {
            ClientboundSetTitleTextPacket clientboundSetTitleTextPacket = (packet instanceof ClientboundSetTitleTextPacket ? (ClientboundSetTitleTextPacket)packet : null);
            if (NebulaRuntime.parseTextSecondary(clientboundSetTitleTextPacket.text().getString()).contains("STAND STILL")) {
               primaryCooldownTimer.reset();
               FireVeilController.INSTANCE.stopIfRunning();
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               InputController.INSTANCE.releaseAllInputs();
               MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
               if (handlerState == PrimalFearHandlerFeature.HandlerState.RETURNING) {
                  handlerState = PrimalFearHandlerFeature.HandlerState.WAITING;
                  currentCooldownTimer.rewindByDuration(KotlinStdlib.durationZero());
               }
            }
         }
      }
   }

   private void updateFearHandlerNow() {
      Vec3 vec = activeTargetPosition;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (vec != null && player != null && !(player.position().distanceTo(vec) <= 3.0)) {
         handlerState = PrimalFearHandlerFeature.HandlerState.RETURNING;
         PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromVec3(vec),
            null,
            new PathfindingEngine.Settings(((Runnable) PrimalFearHandlerFeature::updateFearHandlerSafe), ((kotlin.jvm.functions.Function1) str -> PrimalFearHandlerFeature.handlePrimalFearSafe((java.lang.String) str))),
            null,
            10,
            null
         );
      } else {
         this.updateFearHandlerNext();
      }
   }

   private int getWhenSummoned() {
      return ((Number)whenSummonedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }

   public final boolean matchesEntity(Entity entity) {
      return entity instanceof Player && ACTIVE_TRACKED_SET.contains(StringsKt.trim(((Player)entity).getName().getString()).toString())
         || entity instanceof LivingEntity && CollectionsKt.contains(TRACKED_SET, HypixelMobTracker.INSTANCE.getMobName((LivingEntity)entity));
   }

   public static final void updateFearHandlerSafe() {
      if (active && handlerState == PrimalFearHandlerFeature.HandlerState.RETURNING) {
         INSTANCE.updateFearHandlerNext();
      }
   }




   public final boolean shouldFearHandler() {
      return active || !CooldownTimer.hasElapsedWithDefaults(secondaryCooldownTimer, false, 1, null);
   }

   public static final Unit handlePrimalFear(String str) {
      NebulaChatLogger.logText("Primal Fear Handler", "Couldn't walk to the summon spot: " + str);
      return Unit.INSTANCE;
   }


   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      waitingForPrimalFear = null;
      cooldownTimer = null;
      label = null;
      itemEntity = null;
      if (active) {
         this.updateFearHandlerNext();
      }
   }

   public static final boolean canItemEntity(ItemEntity itemEntity2) {
      return itemEntity2.tickCount <= 10 && Objects.equals(ENTRIES_BY_KEY.get(itemEntity2.getItem().getItem()), itemEntity2.getItem().getHoverName().getString());
   }

   public final boolean shouldFearHandlerNow() {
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
                  LivingEntity livingEntity;
                  if (waitingForPrimalFear != null) {
                     LivingEntity livingEntity2 = waitingForPrimalFear;
                     livingEntity = INSTANCE.canLivingEntity(livingEntity2) ? livingEntity2 : null;
                  } else {
                     livingEntity = null;
                  }

                  LivingEntity livingEntity3 = livingEntity;
                  if (livingEntity3 != null) {
                     return (double)player2.distanceTo(livingEntity3) <= 25.0;
                  } else {
                     waitingForPrimalFear = null;
                     return this.isFearHandler() && cooldownTimer != null;
                  }
               } else {
                  return false;
               }
            }
         }
      } else {
         return false;
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return primalFearHandlerCategory;
   }





   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.getEnabled() && MacroLifecycleManager.INSTANCE.hasState() && MinecraftAccessor.getPlayer() != null) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         if (str.startsWith("FEAR. A Primal Fear has been summoned")) {
            cooldownTimer = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
            targetPosition = null;
         } else if (str.startsWith("The Vegan Crawler turned you into a ")) {
            label = StringsKt.removeSuffix(StringsKt.removePrefix(str, "The Vegan Crawler turned you into a "), "!");
            itemEntity = null;
         } else if (str.startsWith("You can't damage other player's Fears")) {
            NebulaChatLogger.logText("Primal Fear Handler", "Leaving someone else's Fear");
            FireVeilController.INSTANCE.stopIfRunning();
            waitingForPrimalFear = null;
         } else if (str.startsWith("QUICK MATHS! Solve:")) {
            this.handlePrimalFearNow(StringsKt.trim(StringsKt.removePrefix(str, "QUICK MATHS! Solve:")).toString());
         } else if (str.startsWith("Click HERE to sign the ")) {
            ClickEvent clickEvent = receive.getMessage().getStyle().getClickEvent();
            if (clickEvent instanceof RunCommand) {
               NebulaChatLogger.valueWithDefaults(((RunCommand)clickEvent).command(), false, 2, null);
            }
         } else if (str.startsWith("[FEAR] Public Speaking Demon: Say something")) {
            String[] strs = new String[]{"I love SkyBlock!", "Today is a great day!", "Hello everyone!"};
            NebulaChatLogger.valueWithDefaults("/ac " + CollectionsKt.random(CollectionsKt.listOf(strs), Random.Default), false, 2, null);
         }
      }
   }







   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (cooldownTimer != null) {
         CooldownTimer cooldownTimer2 = cooldownTimer;
         if ((CooldownTimer.hasElapsedWithDefaults(cooldownTimer2, false, 1, null) ? cooldownTimer2 : null) != null) {
            NebulaChatLogger.logText("Primal Fear Handler", "Summoned Primal Fear didn't show up");
            cooldownTimer = null;
         }
      }

      if (label != null && itemEntity == null) {
         this.updateFearHandler();
      }

      if (active) {
         MacroBase macroBase = statusTracker;
         if (macroBase == null || MacroLifecycleManager.INSTANCE.getActiveMacro() != macroBase || macroBase.getPauseReason() != MacroInterruptType.PRIMAL_FEAR) {
            this.updateFearHandlerCached();
         } else if (CooldownTimer.hasElapsedWithDefaults(activeCooldownTimer, false, 1, null)) {
            NebulaChatLogger.processTextPrimary("Primal Fear Handler", "Couldn't kill the Primal Fear in time, continuing");
            waitingForPrimalFear = null;
            this.updateFearHandlerNext();
         } else if (CooldownTimer.hasElapsedWithDefaults(primaryCooldownTimer, false, 1, null)) {
            switch (handlerState) {
               case FIGHTING:
                  this.updateFearHandlerActive();
                  break;
               case WAITING:
                  if ((waitingForPrimalFear != null) && (this.canLivingEntity(waitingForPrimalFear))) {
                     handlerState = PrimalFearHandlerFeature.HandlerState.FIGHTING;
                  } else if (this.isFearHandler() && cooldownTimer != null) {
                     this.updateFearHandlerFast();
                  } else if (CooldownTimer.hasElapsedWithDefaults(currentCooldownTimer, false, 1, null)) {
                     this.updateFearHandlerNow();
                  }
               case RETURNING:
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   public final String getFightingPrimal() {
      return active ? "Fighting Primal Fear" : null;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(PrimalFearHandlerFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(PrimalFearHandlerFeature.class, "whenSummoned", "getWhenSummoned()I", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Fight When Nearby", "Wait for It"};
      whenSummonedDelegate = FeatureBase.selectorSettingWithDefaults(
         featureBase,
         0,
         "When Summoned",
         "Fight When Nearby keeps the macro working and fights the Fear once it's near. Wait for It stops the macro until the Fear shows up.",
         strs,
         null,
         null,
         48,
         null
      );
      String[] strs2 = new String[]{"Primal Fear", "Commitment Phobia", "Darkness Shade", "Deadline", "Math Teacher", "Public Speaking Demon", "Vegan Crawler"};
      TRACKED_SET = SetsKt.setOf(strs2);
      Iterable iterable = TRACKED_SET;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         String str = (String)item;
         list.add(StringsKt.trim(StringsKt.take(str, 16)).toString());
      }

      ACTIVE_TRACKED_SET = CollectionsKt.toSet((List)list);
      Pair[] pairs = new Pair[]{TuplesKt.to(Items.WHEAT_SEEDS, "Seeds"), TuplesKt.to(Items.HAY_BLOCK, "Hay Bale"), TuplesKt.to(Items.CARROT, "Carrot")};
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
      Pair[] pairs2 = new Pair[]{TuplesKt.to("Chicken", Items.WHEAT_SEEDS), TuplesKt.to("Cow", Items.HAY_BLOCK), TuplesKt.to("Pig", Items.CARROT)};
      ACTIVE_ENTRIES_BY_KEY = MapsKt.mapOf(pairs2);
      handlerState = PrimalFearHandlerFeature.HandlerState.FIGHTING;
      combatHelper = new MeleeCombatStrategy(null, 1, null);
      activeCooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.MINUTES));
      currentCooldownTimer = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.SECONDS));
      primaryCooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
      secondaryCooldownTimer = new CooldownTimer(DurationKt.toDuration(1, DurationUnit.SECONDS));
   }

   public final void updateFearHandlerDirect() {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (activeMacro != null) {
         MacroBase macroBase = activeMacro;
         active = true;
         handlerState = waitingForPrimalFear == null ? PrimalFearHandlerFeature.HandlerState.WAITING : PrimalFearHandlerFeature.HandlerState.FIGHTING;
         statusTracker = macroBase;
         activeTargetPosition = MinecraftAccessor.getPlayer().position();
         activeCooldownTimer.reset();
         NebulaChatLogger.processText("Primal Fear Handler", waitingForPrimalFear == null ? "Waiting for Primal Fear" : "Fighting Primal Fear");
         macroBase.pause(MacroInterruptType.PRIMAL_FEAR);
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
      }
   }

   private void handlePrimalFearNow(String str) {
      NebulaChatLogger.logText("Primal Fear Handler", "Solving: " + str);
      Double expressionParser = new PrimalFearHandlerFeature.MathExpressionParser(
            KotlinStdlib.replaceChar(str.replace(" ", ""), 'x', '*', false, 4)
         )
         .getExpressionParser();
      if (expressionParser != null) {
         double value = expressionParser;
         TickScheduler.COMPANION
            .getPreTickScheduler()
            .scheduleDelayed(RangesKt.random(new IntRange(25, 45), Random.Default), ((kotlin.jvm.functions.Function0) () -> PrimalFearHandlerFeature.handleFearHandler(value)));
      }
   }

   private void updateFearHandlerFast() {
      if (targetPosition != null) {
         Vec3 vec = targetPosition;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (player2.position().distanceTo(vec) > 4.0) {
               if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                  PathfindingEngine.handlePathfindingEngineAlt(
                     PathfindingEngine.INSTANCE,
                     SpatialTargetFactory.fromVec3(vec),
                     null,
                     new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> PrimalFearHandlerFeature.handlePrimalFear((java.lang.String) str)), 3.0),
                     null,
                     10,
                     null
                  );
               }
            } else {
               if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                  boolean flag;
                  if (component != null) {
                     IdleLookHandle idleLookHandle = component;
                     flag = RotationController.INSTANCE.isState(idleLookHandle);
                  } else {
                     flag = false;
                  }

                  if (!flag) {
                     component = RotationController.invokeWithDefaults(
                        RotationController.INSTANCE,
                        8.0F,
                        0.5,
                        0.0,
                        Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, vec.add(0.0, 1.0, 0.0), null, 2, null),
                        0.0,
                        20,
                        null
                     );
                  }
               }
            }
         }
      }
   }

   public static final Unit handlePrimalFear(String str, String str2) {
      NebulaChatLogger.processTextPrimary("Primal Fear Handler", "Can't reach the " + str + ", skipping the Vegan Crawler");
      waitingForPrimalFear = null;
      return Unit.INSTANCE;
   }

   public static final Unit handlePrimalFearSafe(String str) {
      NebulaChatLogger.logText("Primal Fear Handler", "Couldn't walk back: " + str);
      if (active && handlerState == PrimalFearHandlerFeature.HandlerState.RETURNING) {
         INSTANCE.updateFearHandlerNext();
      }

      return Unit.INSTANCE;
   }

   private void updateFearHandlerCached() {
      if (active) {
         active = false;
         statusTracker = null;
         activeTargetPosition = null;
         if (component != null) {
            IdleLookHandle idleLookHandle = component;
            RotationController.INSTANCE.applyTarget(idleLookHandle);
         }

         component = null;
         FireVeilController.INSTANCE.stopIfRunning();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }
   }

   public static final Unit handleFearHandler(double doubleVal) {
      if (MacroLifecycleManager.INSTANCE.hasState()) {
         NebulaChatLogger.valueWithDefaults("/ac " + (int)doubleVal, false, 2, null);
      }

      return Unit.INSTANCE;
   }

   @Subscribe
   private void onStopped(MacroLifecycleEvent.Stopped stopped) {
      this.updateFearHandlerCached();
      waitingForPrimalFear = null;
      cooldownTimer = null;
   }

   public static final Unit handlePrimalFearDirect(String str) {
      NebulaChatLogger.logText("Primal Fear Handler", "Couldn't walk to the Primal Fear: " + str);
      return Unit.INSTANCE;
   }

   private void updateFearHandlerActive() {
      LivingEntity livingEntity = waitingForPrimalFear;
      if (livingEntity == null || !this.canLivingEntity(livingEntity)) {
         String text;
         label36: {
            FireVeilController.INSTANCE.stopIfRunning();
            waitingForPrimalFear = null;
            label = null;
            itemEntity = null;
            if (livingEntity != null) {
               Component name = livingEntity.getName();
               if (name != null) {
                  text = name.getString();
                  if (text != null) {
                     text = StringsKt.trim(text).toString();
                     break label36;
                  }
               }
            }

            text = null;
         }

         if (!Objects.equals(text, "Primal Fear")) {
            this.updateFearHandlerNow();
         } else {
            handlerState = PrimalFearHandlerFeature.HandlerState.WAITING;
            currentCooldownTimer.reset();
         }
      } else if (label != null) {
         this.updateFearHandlerFallback();
      } else {
         Runnable task = () -> PrimalFearHandlerFeature.handlePrimalFearAlt(livingEntity);
         FireVeilController.INSTANCE
            .updateFB(
               CombatTargetExtensions.asCombatTarget(livingEntity),
               new FireVeilController.CombatSettings(combatHelper, new PathfindingEngine.Settings(
                     null,
                     ((kotlin.jvm.functions.Function1) str -> PrimalFearHandlerFeature.handlePrimalFearDirect((java.lang.String) str)),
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
      }
   }

   public static final void handlePrimalFearAlt(LivingEntity livingEntity) {
      NebulaChatLogger.processTextPrimary("Primal Fear Handler", "Can't reach the " + StringsKt.trim(livingEntity.getName().getString()).toString() + ", skipping it");
      FireVeilController.INSTANCE.stopIfRunning();
      waitingForPrimalFear = null;
   }

   public final void updateFearHandlerNext() {
      MacroBase macroBase = statusTracker;
      this.updateFearHandlerCached();
      secondaryCooldownTimer.reset();
      if (macroBase != null) {
         macroBase.unpause(MacroInterruptType.PRIMAL_FEAR);
      }
   }


   @Subscribe
   private void onPauseChanged(MacroLifecycleEvent.PauseChanged pauseChanged) {
      if (pauseChanged.getPreviousReason() == MacroInterruptType.PRIMAL_FEAR) {
         this.updateFearHandlerCached();
      }
   }

   private void updateFearHandlerFallback() {
      FireVeilController.INSTANCE.stopIfRunning();
      if (itemEntity != null) {
         ItemEntity itemEntity2 = itemEntity;
         if (!itemEntity2.isAlive()) {
            label = null;
            itemEntity = null;
         } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               LocalPlayer player2 = player;
               String text = itemEntity2.getItem().getHoverName().getString();
               if ((double)player2.distanceTo(itemEntity2) > 10.0) {
                  NebulaChatLogger.processTextPrimary("Primal Fear Handler", "The " + text + " is too far away, skipping the Vegan Crawler");
                  waitingForPrimalFear = null;
               } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine() && itemEntity2.onGround() && !(player2.position().distanceTo(itemEntity2.position()) <= 1.0)) {
                  PathfindingEngine.handlePathfindingEngineAlt(
                     PathfindingEngine.INSTANCE,
                     SpatialTargetFactory.fromVec3(itemEntity2.position()),
                     null,
                     new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> PrimalFearHandlerFeature.handlePrimalFear(text, (java.lang.String) str)), 0.5),
                     null,
                     10,
                     null
                  );
               }
            }
         }
      }
   }

   public static final class ItemEntityFilter implements Function1 {
      public static final PrimalFearHandlerFeature.ItemEntityFilter INSTANCE = new PrimalFearHandlerFeature.ItemEntityFilter();

      public final Boolean canEntityFilter(Object obj) {
         return obj instanceof ItemEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canEntityFilter(obj);
      }
   }

   public static enum HandlerState {
      FIGHTING,
      WAITING,
      RETURNING;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   

   public static final class MathExpressionParser {
      public final String label;
      public int counter;

      public MathExpressionParser(String label2) {
         this.label = label2;
      }

      public final Double getExpressionParser() {

         Object obj;
         try {
            obj = this;
            Double value = ((PrimalFearHandlerFeature.MathExpressionParser)obj).resolveExpressionParser();
            double value2 = value.doubleValue();
            obj = KotlinResultUtils.of(((PrimalFearHandlerFeature.MathExpressionParser)obj).counter == ((PrimalFearHandlerFeature.MathExpressionParser)obj).label.length() ? value : null);
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         return (Double)(KotlinResultUtils.isFailure(obj) ? null : obj);
      }

      private double resolveExpressionParser() {
         double value = this.resolveExpressionParserNow();

         while (
            this.counter < this.label.length() && KotlinStdlib.containsChar("+-", this.label.charAt(this.counter), false, 2)
         ) {
            String label2 = this.label;
            int idx = this.counter++;
            value = label2.charAt(idx) == '+' ? value + this.resolveExpressionParserNow() : value - this.resolveExpressionParserNow();
         }

         return value;
      }

      private double resolveExpressionParserNow() {
         double value = this.resolveExpressionParserSafe();

         while (
            this.counter < this.label.length() && KotlinStdlib.containsChar("*/", this.label.charAt(this.counter), false, 2)
         ) {
            String label2 = this.label;
            int idx = this.counter++;
            value = label2.charAt(idx) == '*' ? value * this.resolveExpressionParserSafe() : value / this.resolveExpressionParserSafe();
         }

         return value;
      }

      private double resolveExpressionParserSafe() {
         if (this.label.charAt(this.counter) == '(') {
            int idx = this.counter++;
            double value = this.resolveExpressionParser();
            String label2 = this.label;
            int index = this.counter++;
            if (label2.charAt(index) != ')') {
               throw new IllegalStateException("Check failed.");
            } else {
               return value;
            }
         } else {
            int counter2 = this.counter;

            while (this.counter < this.label.length() && (Character.isDigit(this.label.charAt(this.counter)) || this.label.charAt(this.counter) == '.')) {
               int index2 = this.counter++;
            }

            return Double.parseDouble(this.label.substring(counter2, this.counter));
         }
      }
   }
}
