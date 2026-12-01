package zip.nebula.client.feature.mining.core;

import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.SkyBlockEvents.PickaxeAbilityEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class PickaxeAbilityManager {
   public static final PickaxeAbilityManager INSTANCE = new PickaxeAbilityManager();
   public static final Regex MATCH_PATTERN = new Regex("You used your (?<name>.*) Pickaxe Ability!");
   public static final Regex PRIMARY_MATCH_PATTERN = new Regex("Your Pickaxe ability is on cooldown for (?<remainingCooldown>\\d+s)\\.");
   public static final Regex NAME_EXPIRED_PATTERN = new Regex("Your (?<name>.+) has expired!");
   public static final Regex NAME_ZAPATTERN = new Regex("(?<name>[a-zA-Z ]+) is now available!");
   public static final Regex SECONDARY_MATCH_PATTERN = new Regex(
      "You selected (?<ability>.*) as your Pickaxe Ability\\. This ability will apply to all of your pickaxes!"
   );
   public static final Regex ALTERNATE_MATCH_PATTERN = new Regex("^(?:\u29be )?Ability: (.+) RIGHT CLICK$");
   public static Instant lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   public static Instant primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   public static final Map lookupMap;
   public static PickaxeAbilityManager.Mode nestedState;
   public static PickaxeAbilityManager.Mode primaryNestedState;
   public static PickaxeAbilityManager.PrimaryMode secondaryNestedState = PickaxeAbilityManager.PrimaryMode.None;
   public static Integer index;
   public static int count;
   public static Runnable completionCallback;
   public static int primaryCount;

   private int resolveCount(double doubleVal, Function1 callback) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Vec3 vec = eyePosition.add(Rotation.COMPANION.resolveRotation(MinecraftAccessor.getPlayer()).getPosition().scale(doubleVal));
      BlockHitResult blockHitResult = MinecraftAccessor.getLevel()
         .clip(new ClipContext(eyePosition, vec, Block.COLLIDER, Fluid.NONE, MinecraftAccessor.getPlayer()));
      if (blockHitResult.getType() != HitResult.Type.BLOCK) {
         return 0;
      } else {
         BlockPos blockPos = blockHitResult.getBlockPos();
         int idx = 0;

         for (int i = -3; i < 4; i++) {
            for (int j = -3; j < 4; j++) {
               for (int k = -3; k < 4; k++) {
                  if ((Boolean)callback.invoke(WorldUtils.getBlockStateOrCached(blockPos.offset(i, j, k)))) {
                     idx++;
                  }
               }
            }
         }

         return idx;
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.processTarget();
      nestedState = null;
      lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
      primaryLastUpdateInstant = Instant.Companion.getDISTANT_PAST();
   }

   public static final Unit resolveTarget() {
      InputController.INSTANCE.rightClick();
      return Unit.INSTANCE;
   }

   public static final Unit resolveTargetPrimary() {
      HotbarSlotStack.INSTANCE.setENABLED(false);
      secondaryNestedState = PickaxeAbilityManager.PrimaryMode.None;
      primaryCount = 0;
      Runnable task = completionCallback;
      completionCallback = null;
      Unit unit;
      if (task != null) {
         task.run();
         unit = Unit.INSTANCE;
      } else {
         unit = null;
      }

      return unit;
   }

   public final PickaxeAbilityManager.Mode getState() {
      PickaxeAbilityManager.Mode mode = nestedState;
      if (nestedState == null) {
         mode = primaryNestedState;
      }

      return mode;
   }

   public static final Unit resolveTargetSecondary() {
      InputController.INSTANCE.rightClick();
      return Unit.INSTANCE;
   }

   private boolean isState() {
      if (Objects.equals(lastUpdateInstant, Instant.Companion.getDISTANT_FUTURE())) {
         return false;
      } else {
         PickaxeAbilityManager.Mode state = this.getState();
         if (state == null) {
            return false;
         } else {
            PickaxeAbilityManager.Mode mode = state;
            return Objects.equals(lastUpdateInstant, Instant.Companion.getDISTANT_PAST())
               || System.INSTANCE
                     .now()
                     .compareTo(
                        KotlinStdlib.instantPlus(lastUpdateInstant, KotlinStdlib.durationUnbox((Duration)lookupMap.get(mode)))
                     )
                  >= 0;
         }
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      if (secondaryNestedState != PickaxeAbilityManager.PrimaryMode.None) {
         primaryCount++;
         if (primaryCount >= 60) {
            NebulaChatLogger.processTextPrimary("PickaxeAbility", "Stuck for 60 ticks, aborting");
            this.processTarget();
         } else {
            switch (secondaryNestedState) {
               case None:
                  break;
               case SwapToRod:
                  if (HotbarSwapManager.INSTANCE.isState()) {
                     return;
                  }

                  SkyBlockMenuHelper skyBlockMenuHelper = SkyBlockMenuHelper.INSTANCE;
                  String[] strs = new String[]{"Rod"};
                  Integer intVal = skyBlockMenuHelper.resolveCountExtra(strs);
                  if (intVal == null) {
                     secondaryNestedState = PickaxeAbilityManager.PrimaryMode.Use;
                     primaryCount = 0;
                     return;
                  }

                  HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, intVal, false, ((kotlin.jvm.functions.Function0) PickaxeAbilityManager::resolveTarget), 2, null);
                  secondaryNestedState = PickaxeAbilityManager.PrimaryMode.Use;
                  primaryCount = 0;
                  break;
               case Use:
                  if (HotbarSwapManager.INSTANCE.isState()) {
                     return;
                  }

                  if (index != null) {
                     HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, index, false, ((kotlin.jvm.functions.Function0) PickaxeAbilityManager::resolveTargetAlternate), 2, null);
                  } else {
                     HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, count, false, ((kotlin.jvm.functions.Function0) PickaxeAbilityManager::resolveTargetSecondary), 2, null);
                  }

                  secondaryNestedState = PickaxeAbilityManager.PrimaryMode.SwitchBack;
                  primaryCount = 0;
                  break;
               case SwitchBack:
                  if (HotbarSwapManager.INSTANCE.isState()) {
                     return;
                  }

                  Function0 action = PickaxeAbilityManager::resolveTargetPrimary;
                  if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != count) {
                     HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, count, false, ((kotlin.jvm.functions.Function0) () -> PickaxeAbilityManager.resolveActionCallback(action)), 2, null);
                  } else {
                     Unit unit = (Unit)action.invoke();
                  }
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   public static final boolean isPickaxeAbilityManager(PickaxeAbilityManager pickaxeAbilityManager) {
      return pickaxeAbilityManager.isState();
   }

   public static void invokeWithDefaults(PickaxeAbilityManager pickaxeAbilityManager, boolean flag, Runnable task, Runnable task2, int idx, Object obj) {
      if ((idx & 1) != 0) {
         flag = false;
      }

      if ((idx & 2) != 0) {
         task = null;
      }

      if ((idx & 4) != 0) {
         task2 = null;
      }

      pickaxeAbilityManager.processEnabled(flag, task, task2);
   }

   public static final Unit resolveTargetAlternate() {
      InputController.INSTANCE.rightClick();
      return Unit.INSTANCE;
   }

   private void processEnabled(boolean flag) {
      InputController.INSTANCE.releaseKey(MinecraftAccessor.getInstance().options.keyAttack);
      Integer intVal;
      if (flag) {
         Iterable intRange = new IntRange(0, 8);

         label29: {
            for (Object item : intRange) {
               int idx = ((Number)item).intValue();
               CompoundTag compoundTag = SkyBlockItemUtils.resolveCompoundTag(MinecraftAccessor.getPlayer().getInventory().getItem(idx));
               if (Objects.equals(compoundTag != null ? compoundTag.getStringOr("drill_part_upgrade_module", "") : null, "goblin_omelette_blue_cheese")) {
                  intVal = (Integer)item;
                  break label29;
               }
            }

            intVal = null;
         }

      } else {
         intVal = null;
      }

      index = intVal;
      count = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
      HotbarSlotStack.INSTANCE.setENABLED(true);
      lastUpdateInstant = System.INSTANCE.now();
      primaryLastUpdateInstant = System.INSTANCE.now();
      primaryCount = 0;
      String[] strs = new String[]{"Rod"};
      secondaryNestedState = SkyBlockMenuHelper.INSTANCE.resolveCountExtra(strs) != null ? PickaxeAbilityManager.PrimaryMode.SwapToRod : PickaxeAbilityManager.PrimaryMode.Use;
   }

   private PickaxeAbilityManager.Mode resolveTargetFallback() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         ItemStack mainHandItem = player.getMainHandItem();
         if (mainHandItem != null) {
            ItemStack stack = mainHandItem;
            if (stack.isEmpty()) {
               return null;
            }

            for (String str : ((Iterable<java.lang.String>)(SkyBlockItemUtils.resolveItems(stack)))) {
               String text = NebulaRuntime.parseTextSecondary(str);
               if (!text.contains("SNEAK")) {
                  MatchResult match = KotlinStringUtils.regexFind(ALTERNATE_MATCH_PATTERN, text);
                  if (match != null) {
                     MatchResult match2 = match;
                     return PickaxeAbilityManager.Mode.Companion.resolveText(StringsKt.trim((String)match2.getGroupValues().get(1)).toString());
                  }
               }
            }

            return null;
         }
      }

      return null;
   }

   private long parseTimestamp(String str) {
      int idx = Integer.parseInt(StringsKt.dropLast(str, 1));
      if (StringsKt.last(str) == 's') {
         return DurationKt.toDuration(idx, DurationUnit.SECONDS);
      } else {
         throw new IllegalStateException(("Invalid pattern for time " + str).toString());
      }
   }

   public static final Unit resolveActionCallback(Function0 action) {
      action.invoke();
      return Unit.INSTANCE;
   }

   private boolean isStatePrimary() {
      PickaxeAbilityManager.Mode state = this.getState();
      if (state == null) {
         return false;
      } else {
         PickaxeAbilityManager.Mode mode = state;
         return (Boolean)mode.getActionCallback().invoke();
      }
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(PickaxeAbilityManager.Mode.MiningSpeedBoost, KotlinStdlib.durationBox(DurationKt.toDuration(120, DurationUnit.SECONDS))),
         TuplesKt.to(PickaxeAbilityManager.Mode.Pickobulus, KotlinStdlib.durationBox(DurationKt.toDuration(110, DurationUnit.SECONDS))),
         TuplesKt.to(PickaxeAbilityManager.Mode.GemstoneInfusion, KotlinStdlib.durationBox(DurationKt.toDuration(120, DurationUnit.SECONDS))),
         TuplesKt.to(PickaxeAbilityManager.Mode.SheerForce, KotlinStdlib.durationBox(DurationKt.toDuration(120, DurationUnit.SECONDS))),
         TuplesKt.to(PickaxeAbilityManager.Mode.ManiacMiner, KotlinStdlib.durationBox(DurationKt.toDuration(120, DurationUnit.SECONDS))),
         TuplesKt.to(PickaxeAbilityManager.Mode.TunnelVision, KotlinStdlib.durationBox(DurationKt.toDuration(120, DurationUnit.SECONDS)))
      };
      lookupMap = MapsKt.mapOf(pairs);
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
         if (match != null) {
            lastUpdateInstant = System.INSTANCE.now();
            PickaxeAbilityManager.Mode mode = PickaxeAbilityManager.Mode.Companion.resolveText(RegexExtensionsJDK8Kt.get(match.getGroups(), "name").getValue());
            if (mode != null) {
               nestedState = mode;
               new PickaxeAbilityEvent.CountHolder(nestedState).postEvent();
            }
         } else {
            match = KotlinStringUtils.regexFind(SECONDARY_MATCH_PATTERN, str);
            if (match != null) {
               nestedState = PickaxeAbilityManager.Mode.Companion.resolveText(RegexExtensionsJDK8Kt.get(match.getGroups(), "ability").getValue());
            } else {
               MatchResult match2 = KotlinStringUtils.regexFind(PRIMARY_MATCH_PATTERN, str);
               if (match2 != null) {
                  MatchResult match3 = match2;
                  PickaxeAbilityManager.Mode state = INSTANCE.getState();
                  if (state == null) {
                     lastUpdateInstant = Instant.Companion.getDISTANT_FUTURE();
                     return;
                  }

                  PickaxeAbilityManager.Mode mode2 = state;
                  long val = INSTANCE.parseTimestamp(RegexExtensionsJDK8Kt.get(match3.getGroups(), "remainingCooldown").getValue());
                  Duration duration = (Duration)lookupMap.get(mode2);
                  if (duration != null) {
                     long val2 = KotlinStdlib.durationUnbox(duration);
                     lastUpdateInstant = KotlinReflectBridge.Instant_minus_LRDsOJo(System.INSTANCE.now(), KotlinStdlib.durationMinus(val2, val));
                     new PickaxeAbilityEvent.CountHolderSecondary(mode2).postEvent();
                     return;
                  }
               }

               match = KotlinStringUtils.regexFind(NAME_ZAPATTERN, str);
               if (match != null) {
                  PickaxeAbilityManager.Mode mode3 = PickaxeAbilityManager.Mode.Companion.resolveText(RegexExtensionsJDK8Kt.get(match.getGroups(), "name").getValue());
                  if (mode3 != null) {
                     PickaxeAbilityManager.Mode mode4 = mode3;
                     if (Objects.equals(primaryLastUpdateInstant, Instant.Companion.getDISTANT_PAST())
                        || KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(System.INSTANCE.now(), primaryLastUpdateInstant), DurationKt.toDuration(10, DurationUnit.SECONDS))
                           >= 0) {
                        lastUpdateInstant = Instant.Companion.getDISTANT_PAST();
                        new PickaxeAbilityEvent.CountHolderFallback(mode4).postEvent();
                     }
                  }
               } else {
                  match = KotlinStringUtils.regexFind(NAME_EXPIRED_PATTERN, str);
                  if (match != null) {
                     PickaxeAbilityManager.Mode mode5 = PickaxeAbilityManager.Mode.Companion
                        .resolveText(RegexExtensionsJDK8Kt.get(match.getGroups(), "name").getValue());
                     if (mode5 != null) {
                        PickaxeAbilityManager.Mode mode6 = mode5;
                        new PickaxeAbilityEvent.CountHolderPrimary(mode6).postEvent();
                     }
                  }
               }
            }
         }
      }
   }

   public final float getFactor() {
      PickaxeAbilityManager.Mode state = this.getState();
      if (state == null) {
         return 1.0F;
      } else {
         PickaxeAbilityManager.Mode mode = state;
         Duration duration = (Duration)lookupMap.get(mode);
         if (duration != null) {
            long val = KotlinStdlib.durationUnbox(duration);
            if (Objects.equals(lastUpdateInstant, Instant.Companion.getDISTANT_PAST())) {
               return 1.0F;
            } else if (Objects.equals(lastUpdateInstant, Instant.Companion.getDISTANT_FUTURE())) {
               return 0.0F;
            } else {
               long val2 = KotlinStdlib.instantMinus(System.INSTANCE.now(), lastUpdateInstant);
               return RangesKt.coerceIn((float)KotlinReflectBridge.Duration_div_LRDsOJo(val2, val), 0.0F, 1.0F);
            }
         } else {
            return 1.0F;
         }
      }
   }

   public final void processEnabled(boolean flag, Runnable task, Runnable task2) {
      if (task != null) {
         task.run();
      }

      this.processEnabled(flag, task2);
   }

   public final void processTarget() {
      if (secondaryNestedState != PickaxeAbilityManager.PrimaryMode.None) {
         if (MinecraftAccessor.getPlayer() != null && MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != count) {
            HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, count, false, null, 6, null);
         }

         HotbarSlotStack.INSTANCE.setENABLED(false);
      }

      secondaryNestedState = PickaxeAbilityManager.PrimaryMode.None;
      primaryCount = 0;
      index = null;
      Runnable task = completionCallback;
      completionCallback = null;
      if (task != null) {
         task.run();
      }
   }

   @Subscribe
   public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
      this.processTarget();
   }

   private void processEnabled(boolean flag, Runnable task) {
      if (!this.isStatePrimary()) {
         if (task != null) {
            task.run();
         }
      } else if (secondaryNestedState != PickaxeAbilityManager.PrimaryMode.None) {
         completionCallback = task;
      } else {
         completionCallback = task;
         this.processEnabled(flag);
      }
   }

   public final boolean isStateSecondary() {
      return secondaryNestedState != PickaxeAbilityManager.PrimaryMode.None;
   }

   public static boolean invokeWithDefaults(PickaxeAbilityManager pickaxeAbilityManager, int idx, double doubleVal, double doubleVal2, Function1 callback, int offset, Object obj) {
      if ((offset & 1) != 0) {
         idx = 0;
      }

      if ((offset & 2) != 0) {
         doubleVal = 0.9;
      }

      if ((offset & 4) != 0) {
         doubleVal2 = 4.5;
      }

      if ((offset & 8) != 0) {
         callback = null;
      }

      return pickaxeAbilityManager.isCount(idx, doubleVal, doubleVal2, callback);
   }

   @Subscribe
   public final void onStartAlt(ClientTickEvent.Start start) {
      primaryNestedState = this.resolveTargetFallback();
   }

   public final boolean isCount(int idx, double doubleVal, double doubleVal2, Function1 callback) {
      if (this.isStateSecondary()) {
         return true;
      } else if (HotbarSwapManager.INSTANCE.isState()) {
         return false;
      } else if (!this.isStatePrimary()) {
         return false;
      } else {
         return !(this.getState() == PickaxeAbilityManager.Mode.ManiacMiner
               && (double)ActionBarStatsParser.INSTANCE.getFallbackCount() / (double)ActionBarStatsParser.INSTANCE.getExtendedCount() < doubleVal) && (this.getState() != PickaxeAbilityManager.Mode.Pickobulus || callback == null || this.resolveCount(doubleVal2, callback) >= idx);
      }
   }

   public static enum Mode {
      MiningSpeedBoost(null, 1, null),
      Pickobulus(((kotlin.jvm.functions.Function0) PickaxeAbilityManager.Mode::isState)),
      GemstoneInfusion(null, 1, null),
      SheerForce(null, 1, null),
      ManiacMiner(null, 1, null),
      TunnelVision(null, 1, null);

      public static final PickaxeAbilityManager.Mode.CompanionHandler Companion = new PickaxeAbilityManager.Mode.CompanionHandler(null);
      public final Function0 actionCallback;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public static final boolean isState() {
         return PickaxeAbilityManager.isPickaxeAbilityManager(PickaxeAbilityManager.INSTANCE);
      }


      public final Function0 getActionCallback() {
         return this.actionCallback;
      }

      public static final boolean isStatePrimary() {
         return PickaxeAbilityManager.isPickaxeAbilityManager(PickaxeAbilityManager.INSTANCE);
      }

      private Mode(Function0 actionCallback2) {
         this.actionCallback = actionCallback2;
      }

      Mode(Function0 action, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            action = ((kotlin.jvm.functions.Function0) PickaxeAbilityManager.Mode::isStatePrimary);
         }

         this(action);
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

      public static final class CompanionHandler {
         public CompanionHandler(DefaultConstructorMarker defaultMarker) {
            this();
         }

         public CompanionHandler() {
         }

         @Override
         public String toString() {
            return NebulaRuntime.resolveTextAlt(super.toString());
         }

         public final PickaxeAbilityManager.Mode resolveText(String str) {
            Iterable entries = PickaxeAbilityManager.Mode.getEntries();
            Iterator it = entries.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {
                  Object item = it.next();
                  PickaxeAbilityManager.Mode mode = (PickaxeAbilityManager.Mode)item;
                  if (!StringsKt.equals(mode.name(), str.replace(" ", ""), true)) {
                     continue;
                  }

                  obj = item;
                  break;
               }

            return (PickaxeAbilityManager.Mode)obj;
         }
      }
   }

   

   public static enum PrimaryMode {
      None,
      SwapToRod,
      Use,
      SwitchBack;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }
}
