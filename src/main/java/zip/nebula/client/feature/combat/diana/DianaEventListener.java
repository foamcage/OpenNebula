package zip.nebula.client.feature.combat.diana;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.combat.DianaBurrowParticleTracker;
import zip.nebula.client.feature.combat.DianaMacroFeature;
import zip.nebula.client.feature.combat.core.MinosHunterCaptureHandler;
public final class DianaEventListener {
   public static final DianaEventListener INSTANCE = new DianaEventListener();
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(3, DurationUnit.SECONDS));
   public static final Regex FRACTION_REGEX = new Regex("\\((\\d+)/(\\d+)\\)");
   public static final List ITEMS;
   public static final List ACTIVE_ITEMS;
   public static final Map ENTRIES_BY_KEY;
   public static String label;

   private void handleText(String str) {
      DianaBurrowParticleTracker.INSTANCE.updateBurrowParticle();
      DianaMacroFeature.INSTANCE.getBurrowsStat().applyDistance(1.0);
      this.parseText(str);
      if (MinosHunterCaptureHandler.INSTANCE.shouldHunterCapture()) {
         NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Finished background Minos Hunter capture");
      } else {
         InputController.INSTANCE.releaseAllInputs();
         DianaMacroFeature.INSTANCE.updateDianaMacroSafe();
         NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Finished burrow");
         DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
      }
   }

   private void sendCommandEventListener() {
      NebulaChatLogger.valueWithDefaults("/warp hub", false, 2, null);
      NebulaChatLogger.processTextSecondary(DianaMacroFeature.INSTANCE.getMacroName(), "You don't have a Griffin Pet equipped!");
      DesktopNotificationService.INSTANCE.processText(DianaMacroFeature.INSTANCE.getMacroName(), "You don't have a Griffin Pet equipped!");
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(DianaMacroFeature.INSTANCE, MacroLifecycleManager.Mode.ERROR);
   }

   private void sendCommandEventListenerNow() {
      NebulaChatLogger.valueWithDefaults("/warp hub", false, 2, null);
      DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.START_PREDICTION);
   }

   static {
      String[] strs = new String[]{"RARE DROP! You dug out a Griffin Feather!", "Wow! You dug out"};
      ITEMS = CollectionsKt.listOf(strs);
      strs = new String[]{"You dug out a Griffin Burrow!", "You finished the Griffin burrow chain!"};
      ACTIVE_ITEMS = CollectionsKt.listOf(strs);
      Pair[] pairs = new Pair[]{
         TuplesKt.to("How do you obtain the Dark Purple Dye?", "Dark Auction"),
         TuplesKt.to("How many floors are there in The Catacombs?", "7"),
         TuplesKt.to("What does Junker Joel collect?", "Junk"),
         TuplesKt.to("What is the first type of slayer Maddox offers?", "Zombie"),
         TuplesKt.to("What item do you use to kill Pests?", "Vacuum"),
         TuplesKt.to("What type of mob is exclusive to the Fishing Festival?", "Shark"),
         TuplesKt.to("Where is the Titanoboa found?", "Backwater Bayou"),
         TuplesKt.to("Where is Trevor the Trapper found?", "Mushroom Desert"),
         TuplesKt.to("Which item rarity comes after Mythic?", "Divine"),
         TuplesKt.to("Which of these is NOT a pet?", "Slime"),
         TuplesKt.to("Which of these is NOT a type of Gemstone?", "Prismite"),
         TuplesKt.to("Which type of Gemstone has the lowest Breaking Power?", "Ruby"),
         TuplesKt.to("Who helps you apply Rod Parts?", "Roddy"),
         TuplesKt.to("Who owns the Gold Essence Shop?", "Marigold"),
         TuplesKt.to("Who runs the Chocolate Factory?", "Hoppity")
      };
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
   }

   private void updateEventListener() {
      InputController.INSTANCE.releaseAllInputs();
      NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Dug out a reward");
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), DianaMacroFeature.INSTANCE) && !MacroLifecycleManager.INSTANCE.getActiveMacro().isPaused()) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         if (!str.contains(":")) {
            if (str.startsWith("The mythological ritual isn't active!")) {
               MacroLifecycleManager.INSTANCE.scheduleMacroTransition(DianaMacroFeature.INSTANCE, MacroLifecycleManager.Mode.ERROR);
            } else if (str.startsWith("You need to equip")
               && str.contains("griffin pet to fight this!")
               && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
               this.sendCommandEventListener();
            } else if (str.startsWith("You haven't unlocked this fast travel destination!")) {
               DianaMacroFeature.INSTANCE.updateDianaMacroPass();
            } else if (str.startsWith("Defeat all the burrow defenders in order to dig it!")) {
               this.updateEventListenerNow();
            } else if (str.startsWith("Couldn't find an appropriate burrow, try again!")) {
               DianaMacroFeature.INSTANCE.updateDianaMacroFast();
            } else if (str.startsWith("A mystical force in this room prevents you from using that ability!")) {
               this.sendCommandEventListenerNow();
            } else if (str.startsWith("is currently Hunting this monster")) {
               DianaMacroFeature.INSTANCE.updateDianaMacro();
            } else if (str.startsWith("Autopet equipped your")) {
               timeoutTimer.reset();
            } else {
               Iterable iterable = ITEMS;
               boolean matched;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  matched = false;
               } else {
                  Iterator it = iterable.iterator();

                  matched = false;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     String text = (String)obj;
                     if (str.startsWith(text)) {
                        matched = true;
                        break;
                     }
                  }
               }

               if (matched) {
                  this.updateEventListener();
               } else {
                  iterable = ACTIVE_ITEMS;
                  if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                     matched = false;
                  } else {
                     Iterator it2 = iterable.iterator();

                     matched = false;
                     while (it2.hasNext()) {

                        Object item = it2.next();
                        String text2 = (String)item;
                        if (str.startsWith(text2)) {
                           matched = true;
                           break;
                        }
                     }
                  }

                  if (matched) {
                     this.handleText(str);
                  } else {
                     this.handleTextNow(str);
                  }
               }
            }

            DianaPowerOrbManager.INSTANCE.setYouDug(str);
            DianaFlareManager.INSTANCE.setYouDug(str);
         }
      }
   }

   private void handleTextNow(String str) {
      Iterable entries = ENTRIES_BY_KEY.entrySet();
      Iterator it = entries.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            Entry entry = (Entry)item;
            if (!str.contains((CharSequence)entry.getKey())) {
               continue;
            }

            obj = item;
            break;
         }

      Entry entry2 = (Entry)obj;
      String text = StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString();
      if (entry2 != null) {
         label = (String)entry2.getValue();
         NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Sphinx question detected! Looking for answer: " + entry2.getValue());
      } else if (label != null) {
         CharSequence text2 = text;
         if (new Regex("^[ABC]\\).*").matches(text2)) {
            String text3 = StringsKt.trim(KotlinStdlib.substringAfter(text, ")", null, 2)).toString();
            if (StringsKt.equals(text3, label, true)) {
               int idx = text.startsWith("A)")
                  ? 0
                  : (
                     text.startsWith("B)")
                        ? 1
                        : (text.startsWith("C)") ? 2 : -1)
                  );
               NebulaChatLogger.logText(DianaMacroFeature.INSTANCE.getMacroName(), "Option detected: " + text3 + " with index " + idx);
               if ((0 <= idx) && (idx < 3)) {
                  NebulaChatLogger.valueWithDefaults("/sphinxanswer " + idx, false, 2, null);
                  NebulaChatLogger.processTextAlternate(DianaMacroFeature.INSTANCE.getMacroName(), "Answered Sphinx question: " + label);
                  label = null;
               }
            }
         }
      }
   }

   private void parseText(String str) {
      MatchResult match = KotlinStringUtils.regexFind(FRACTION_REGEX, str);
      DianaMacroFeature.INSTANCE
         .setDianaMacro(
            match != null
               ? RangesKt.coerceIn(
                  Float.parseFloat((String)match.getGroupValues().get(1)) / RangesKt.coerceAtLeast(Float.parseFloat((String)match.getGroupValues().get(2)), 4.0F),
                  0.0F,
                  1.0F
               )
               : 1.0F
         );
   }

   private void updateEventListenerNow() {
      DianaMacroFeature.INSTANCE.updateDianaMacroHelper();
      Iterable items = DianaMacroFeature.INSTANCE.getItems();
      CopyOnWriteArrayList entries = DianaMacroFeature.INSTANCE.getEntries();

      for (Object item : items) {
         LivingEntity livingEntity = (LivingEntity)item;
         entries.addIfAbsent(livingEntity);
      }

      InputController.INSTANCE.releaseAllInputs();
      DianaMacroFeature.INSTANCE.setMacroState(DianaMacroFeature.MacroState.COMBAT);
   }
}
