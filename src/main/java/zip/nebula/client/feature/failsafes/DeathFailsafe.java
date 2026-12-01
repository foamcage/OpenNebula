package zip.nebula.client.feature.failsafes;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.config.EventBinding;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.FailsafeEvents.PlayerDeathFailsafeEvent;
import zip.nebula.client.network.telemetry.RemoteEventRegistry;
import zip.nebula.client.network.telemetry.RemoteEventType;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
import zip.nebula.client.feature.failsafes.detector.FailsafeWarpDetector;
import zip.nebula.client.feature.failsafes.detector.WebhookEventBuilder;
public final class DeathFailsafe implements FailsafeDetector {
   public static final DeathFailsafe INSTANCE = new DeathFailsafe();
   public static final String DEATH_LABEL = "Death";
   public static final boolean enabled = true;
   public static Instant instant = Instant.Companion.getDISTANT_PAST();
   public static DeathFailsafe.DeathData entry;

   @Override
   public String getFailsafeName() {
      return DEATH_LABEL;
   }

   private BlockPos resolveBlockPos() {
      BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();

      while (pos.getY() > 0 && MinecraftAccessor.getLevel().getBlockState(pos.below()).isAir()) {
         pos = pos.below();
      }

      return pos;
   }


   @Override
   public void triggerFailsafe(Object obj) {
      FailsafeGeneralFeature.applyWithDefaults(FailsafeGeneralFeature.INSTANCE, this, 0, null, 4, null);
   }

   @Override
   public void resetDetector() {
   }

   @Override
   public boolean getEnabled() {
      return enabled;
   }

   private void updateDeathFailsafe() {
      Instant instant2 = System.INSTANCE.now();
      if (MinecraftAccessor.getPlayer().getY() < 0.0) {
         instant = instant2;
      }

      Instant instant3;
      label21: {
         if (entry != null) {
            instant3 = entry.getTime();
            if (instant3 != null) {
               break label21;
            }
         }

         instant3 = Instant.Companion.getDISTANT_PAST();
      }

      if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant2, instant3), DurationKt.toDuration(5, DurationUnit.SECONDS))
         >= 0) {
         entry = new DeathFailsafe.DeathData(instant2, this.resolveBlockPos(), SkyBlockProfileTracker.INSTANCE.getEntry(), SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT());
      }
   }


   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(receive.getMessage().getString()).toString();
      if (str.startsWith("\u2620 You ")) {
         this.updateDeathFailsafe();
         DeathFailsafe.RemoteEventDispatcher.INSTANCE.updateAccountName(DeathFailsafe.FailsafeEventDefinitions.INSTANCE.getSecondaryAccountName(), ((kotlin.jvm.functions.Function1) map -> DeathFailsafe.registerDeathMessage(str, (java.util.Map) map)));
         TeleportFailsafeFeature.INSTANCE.resetDetector();
         RotationFailsafeFeature.INSTANCE.resetDetector();
         InputController.INSTANCE.releaseAllInputs();
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         FailsafeWarpDetector.INSTANCE.setCooldownTimer(500L);
         if (new PlayerDeathFailsafeEvent().postEvent()) {
            return;
         }

         Map map2 = new LinkedHashMap();
         if (entry != null) {
            BlockPos position = entry.getPosition();
            if (position != null) {
               BlockPos pos = position;
               map2.put("position", pos.toString());
            }
         }

         if (entry != null) {
            SkyBlockProfileTracker.Stage location = entry.getLocation();
            if (location != null) {
               String secondaryText = location.getSecondaryText();
               if (secondaryText != null) {
                  String text = secondaryText;
                  map2.put("location", text);
               }
            }
         }

         if (entry != null) {
            String area = entry.getArea();
            if (area != null) {
               String text2 = area;
               map2.put("area", text2);
            }
         }

         this.triggerFailsafe(map2);
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            MacroBase macroBase = activeMacro;
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.ERROR);
         }
      }
   }

   public static final Unit registerDeathMessage(String str, Map map) {
      String text;
      label20: {
         map.put("deathMessage", str);
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            text = activeMacro.getMacroName();
            if (text != null) {
               break label20;
            }
         }

         text = "None";
      }

      map.put("macro", text);
      if (entry != null) {
         DeathFailsafe.DeathData deathData = entry;
         map.put("location", deathData.getLocation().getSecondaryText());
         map.put("area", deathData.getArea());
         map.put("position", deathData.getPosition().toShortString());
      }

      return Unit.INSTANCE;
   }

   public static final class DeathData {
      public final Instant time;
      public final BlockPos position;
      public final SkyBlockProfileTracker.Stage location;
      public final String area;

      public DeathData(Instant time2, BlockPos position2, SkyBlockProfileTracker.Stage location2, String area2) {
         this.time = time2;
         this.position = position2;
         this.location = location2;
         this.area = area2;
      }

      public final Instant getTime() {
         return this.time;
      }

      public final BlockPos getPosition() {
         return this.position;
      }

      public final SkyBlockProfileTracker.Stage getLocation() {
         return this.location;
      }

      public final String getArea() {
         return this.area;
      }

      @Override
      public String toString() {
         String area2 = this.area;
         SkyBlockProfileTracker.Stage location2 = this.location;
         BlockPos position2 = this.position;
         Instant time2 = this.time;
         return "DeathData(time=" + time2 + ", position=" + position2 + ", location=" + location2 + ", area=" + area2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.time.hashCode();
         idx = idx * 31 + this.position.hashCode();
         idx = idx * 31 + this.location.hashCode();
         return idx * 31 + this.area.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DeathFailsafe.DeathData)) {
            return false;
         } else {
            DeathFailsafe.DeathData deathData = (DeathFailsafe.DeathData)other;
            if (!Objects.equals(this.time, deathData.time)) {
               return false;
            } else if (!Objects.equals(this.position, deathData.position)) {
               return false;
            } else {
               return !(this.location != deathData.location) && (Objects.equals(this.area, deathData.area));
            }
         }
      }
   }

   public final static class RemoteEventDispatcher {
      public static final DeathFailsafe.RemoteEventDispatcher INSTANCE = new DeathFailsafe.RemoteEventDispatcher();

      public final void updateAccountName(RemoteEventType remoteEventType, Function1 callback) {
         String id = remoteEventType.getId();
         Map mapBuilder = MapsKt.createMapBuilder();
         callback.invoke(mapBuilder);
         this.dispatchNamedEvent(id, MapsKt.build(mapBuilder));
      }

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfa9240} ({@code Java_zip_nebula_client_IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII__00024obliqa})
       * Original Class: {@code zip/nebula/client/IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII}
       * @jniSymbol {@code IIllIlIIlIlIlIllIlIlIIllIlllIlIIIIIlIlIIllIIlIllIIIllllIlIlllIII}
       */
      public final native void dispatchNamedEvent(String str, Map map);

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfa9240} ({@code Java_zip_nebula_client_IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII__00024obliqa})
       * Original Class: {@code zip/nebula/client/IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII}
       * @jniSymbol {@code llllIllIlIlllIIlIllllIIlIIlIllIlIIIIIIIllIllIIIlllIIIlIIlllIIlll}
       */
      public final native void dispatchJsonEvent(String str, JsonObject jsonObj);

      private Map resolveAccountName(String str, Map map) {
         Map mapBuilder = MapsKt.createMapBuilder();
         String text = "accountName";

         Object obj;
         try {
            obj = KotlinResultUtils.of(MinecraftAccessor.getInstance().getUser().getName());
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         String text2 = "Unknown";
         mapBuilder.put(text, KotlinResultUtils.isFailure(obj) ? text2 : obj);
         mapBuilder.put("eventType", RemoteEventRegistry.INSTANCE.getDisplayName(str));
         mapBuilder.putAll(map);
         return MapsKt.build(mapBuilder);
      }

      private Map resolveEntries(JsonObject jsonObj) {
         Iterable entries = jsonObj.entrySet();
         int idx = RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(entries, 10)), 16);
         Map map = new LinkedHashMap(idx);

         for (Object item : entries) {
            Entry entry2 = (Entry)item;
            String key = (String)entry2.getKey();
            JsonElement value = (JsonElement)entry2.getValue();
            Pair pair = TuplesKt.to(key, value instanceof JsonPrimitive ? ((JsonPrimitive)value).getContent() : value.toString());
            map.put(pair.getFirst(), pair.getSecond());
         }

         return map;
      }

      static {
         ObliqaBootstrapGuard.ensureBootstrapped();
         $obliqa();
      }

      /**
       * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * RVA: {@code 0xfa9240}
       * JNI Export: {@code Java_zip_nebula_client_IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII__00024obliqa}
       * Original Class: {@code zip/nebula/client/IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII}
       */
      private static native void $obliqa();
   }

   public final static class FailsafeEventDefinitions {
      public static final DeathFailsafe.FailsafeEventDefinitions INSTANCE = new DeathFailsafe.FailsafeEventDefinitions();
      public static final RemoteEventType accountName = WebhookEventFactory.resolveAccountName(
         "FAILSAFE_TRIGERRED", "Failsafe Triggered", ((kotlin.jvm.functions.Function1) webhookEventBuilder -> DeathFailsafe.FailsafeEventDefinitions.resolveFailsafe((WebhookEventBuilder) webhookEventBuilder))
      );
      public static final RemoteEventType secondaryAccountName = WebhookEventFactory.resolveAccountName("PLAYER_DEATH", "Player Death", ((kotlin.jvm.functions.Function1) webhookEventBuilder -> DeathFailsafe.FailsafeEventDefinitions.resolveDeathMessage((WebhookEventBuilder) webhookEventBuilder)));
      public static final RemoteEventType altAccountName = WebhookEventFactory.resolveAccountName(
         "MACRO_REOCCURRING_STATS", "Macro Stats Report", ((kotlin.jvm.functions.Function1) webhookEventBuilder -> DeathFailsafe.FailsafeEventDefinitions.resolveMacro((WebhookEventBuilder) webhookEventBuilder))
      );
      public static final RemoteEventType fallbackAccountName = WebhookEventFactory.resolveAccountName(
         "DIANA_MOB_SPAWN", "Diana Mob Spawn", ((kotlin.jvm.functions.Function1) webhookEventBuilder -> DeathFailsafe.FailsafeEventDefinitions.resolveSelectedMob((WebhookEventBuilder) webhookEventBuilder))
      );
      public static final RemoteEventType extraAccountName = WebhookEventFactory.resolveAccountName(
         "FISHING_MOB_SPAWN", "Fishing Mob Spawn", ((kotlin.jvm.functions.Function1) webhookEventBuilder -> DeathFailsafe.FailsafeEventDefinitions.resolveEntityName((WebhookEventBuilder) webhookEventBuilder))
      );
      public static final RemoteEventType auxAccountName = WebhookEventFactory.applyWithDefaults("COMM_MACRO_NO_COMMS", "Commission Macro: No Commissions", null, 4, null);
      public static final RemoteEventType extendedAccountName = WebhookEventFactory.resolveAccountName(
         "PELT_MACRO_FAILURE", "Pelt Macro Failure", ((kotlin.jvm.functions.Function1) webhookEventBuilder -> DeathFailsafe.FailsafeEventDefinitions.resolveReason((WebhookEventBuilder) webhookEventBuilder))
      );
      public static final RemoteEventType deferredAccountName = WebhookEventFactory.resolveAccountName(
         "SLAYER_MACRO_FAILURE", "Slayer Macro Failure", ((kotlin.jvm.functions.Function1) webhookEventBuilder -> DeathFailsafe.FailsafeEventDefinitions.resolveReasonSecondary((WebhookEventBuilder) webhookEventBuilder))
      );
      public static final RemoteEventType pendingAccountName = WebhookEventFactory.applyWithDefaults("MINESHAFT_SPAWN", "Mineshaft Spawn", null, 4, null);
      public static final RemoteEventType cachedAccountName = WebhookEventFactory.applyWithDefaults("MINESHAFT_VANGUARD", "Vanguard Mineshaft", null, 4, null);
      public static final RemoteEventType latestAccountName = WebhookEventFactory.resolveAccountName(
         "PATHFINDER_TIMEOUT", "Pathfinder Timeout", ((kotlin.jvm.functions.Function1) webhookEventBuilder -> DeathFailsafe.FailsafeEventDefinitions.resolveLocation((WebhookEventBuilder) webhookEventBuilder))
      );
      public static final RemoteEventType previousAccountName = WebhookEventFactory.resolveAccountName(
         "ANTISTUCK_TRIGGERS", "Anti-Stuck Triggered", ((kotlin.jvm.functions.Function1) webhookEventBuilder -> DeathFailsafe.FailsafeEventDefinitions.resolveLocationSecondary((WebhookEventBuilder) webhookEventBuilder))
      );
      public static final RemoteEventType nextAccountName = WebhookEventFactory.resolveAccountName(
         "PELT_ELUSIVE_KILL", "Pelt Elusive Kill", ((kotlin.jvm.functions.Function1) webhookEventBuilder -> DeathFailsafe.FailsafeEventDefinitions.resolvePeltsEarned((WebhookEventBuilder) webhookEventBuilder))
      );

      public static final Unit resolvePeltsEarned(WebhookEventBuilder webhookEventBuilder) {
         webhookEventBuilder.recordItems("peltsEarned", "Pelts earned from this kill", "5");
         webhookEventBuilder.recordItems("totalPeltsEarned", "Total pelts earned this session", "120");
         return Unit.INSTANCE;
      }

      public static final Unit resolveMacro(WebhookEventBuilder webhookEventBuilder) {
         webhookEventBuilder.recordItems("macro", "The macro the stats are for", "Diana");
         webhookEventBuilder.recordItems("stats", "Formatted recurring stats block", "**Coins**: `1.2M` (3.4M/hr)");
         return Unit.INSTANCE;
      }

      public static final Unit resolveFailsafe(WebhookEventBuilder webhookEventBuilder) {
         webhookEventBuilder.recordItems("failsafe", "Name of the failsafe that fired", "ROTATION");
         webhookEventBuilder.recordItems("heat", "Current heat after this failsafe", "37");
         webhookEventBuilder.recordItems("extraData", "Extra context attached to the failsafe", "rotated 42\u00b0");
         webhookEventBuilder.recordItems("playerPosition", "Player look angle at trigger time", "(12.3, 64.0, -8.1)");
         webhookEventBuilder.recordItems("playerRotation", "Player rotation at trigger time", "yaw=180.0 pitch=12.5");
         return Unit.INSTANCE;
      }

      public static final Unit resolveSelectedMob(WebhookEventBuilder webhookEventBuilder) {
         webhookEventBuilder.recordItems("selectedMob", "The mob option being hunted", "Minos Inquisitor");
         webhookEventBuilder.recordItems("mobName", "Name of the spawned mob", "Minos Inquisitor");
         webhookEventBuilder.recordItems("level", "Mob level", "1");
         webhookEventBuilder.recordItems("maxHealth", "Mob max health", "2000000");
         webhookEventBuilder.recordItems("mobTypes", "Comma-separated mob types", "INQUISITOR");
         webhookEventBuilder.recordItems("entityId", "Entity id of the mob", "12345");
         webhookEventBuilder.recordItems("entityType", "Minecraft entity type", "minecraft:zombie");
         webhookEventBuilder.recordItems("position", "Spawn position", "12.00, 64.00, -8.00");
         return Unit.INSTANCE;
      }

      public final RemoteEventType getSecondaryAccountName() {
         return secondaryAccountName;
      }

      public static final Unit resolveLocation(WebhookEventBuilder webhookEventBuilder) {
         webhookEventBuilder.recordItems("location", "Current Skyblock location", "Crystal Hollows");
         webhookEventBuilder.recordItems("position", "Player position", "12.00, 64.00, -8.00");
         webhookEventBuilder.recordItems("goal", "Pathfinding goal", "(123, 64, -45)");
         return Unit.INSTANCE;
      }

      public static final Unit resolveReason(WebhookEventBuilder webhookEventBuilder) {
         webhookEventBuilder.recordItems("reason", "Why the pelt macro failed", "Could not find trapper");
         return Unit.INSTANCE;
      }

      public static final Unit resolveLocationSecondary(WebhookEventBuilder webhookEventBuilder) {
         webhookEventBuilder.recordItems("location", "Current Skyblock location", "Dwarven Mines");
         webhookEventBuilder.recordItems("position", "Player position", "12.00, 64.00, -8.00");
         webhookEventBuilder.recordItems("goal", "Pathfinding goal", "(123, 64, -45)");
         return Unit.INSTANCE;
      }

      public static final Unit resolveReasonSecondary(WebhookEventBuilder webhookEventBuilder) {
         webhookEventBuilder.recordItems("reason", "Why the slayer macro failed", "Boss not found");
         return Unit.INSTANCE;
      }

      public static final Unit resolveEntityName(WebhookEventBuilder webhookEventBuilder) {
         webhookEventBuilder.recordItems("entityName", "Name of the spawned sea creature", "Plhlegblast");
         return Unit.INSTANCE;
      }

      public static final Unit resolveDeathMessage(WebhookEventBuilder webhookEventBuilder) {
         webhookEventBuilder.recordItems("deathMessage", "The death message from chat", "\u2620 You were killed by Riftstalker Bloodfiend.");
         webhookEventBuilder.recordItems("macro", "The macro that was running", "Mining Macro");
         webhookEventBuilder.recordItems("location", "Skyblock location at death", "Dwarven Mines");
         webhookEventBuilder.recordItems("area", "Area at death", "Cliffside Veins");
         webhookEventBuilder.recordItems("position", "Where the player died", "12, 64, -8");
         return Unit.INSTANCE;
      }
   }

    public static final class WebhookEventFactory {
       public static final RemoteEventType resolveAccountName(String str, String str2, Function1 callback) {
          WebhookEventBuilder webhookEventBuilder = new WebhookEventBuilder(str, str2);
          callback.invoke(webhookEventBuilder);
          return RemoteEventRegistry.INSTANCE.register(webhookEventBuilder.getText());
       }

       public static RemoteEventType applyWithDefaults(String str, String str2, Function1 callback, int idx, Object obj) {
          if ((idx & 4) != 0) {
             callback = ((kotlin.jvm.functions.Function1) webhookEventBuilder -> WebhookEventFactory.resolveWebhookEvent((WebhookEventBuilder) webhookEventBuilder));
          }

          return resolveAccountName(str, str2, callback);
       }

       public static final Unit resolveWebhookEvent(WebhookEventBuilder webhookEventBuilder) {
          return Unit.INSTANCE;
       }
    }
}
