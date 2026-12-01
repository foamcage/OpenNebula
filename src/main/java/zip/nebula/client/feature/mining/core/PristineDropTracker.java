package zip.nebula.client.feature.mining.core;

import java.util.Iterator;
import java.util.Objects;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.feature.economy.tracker.LootValueTracker;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.feature.mining.MiningMacroFeature;
public final class PristineDropTracker {
   public static final PristineDropTracker INSTANCE = new PristineDropTracker();
   public static final Regex MATCH_PATTERN = new Regex("PRISTINE! You found .? ?Flawed (\\w+) Gemstone x(\\d+)!");
   public static double distance;
   public static int COUNT;

   public final void updateState() {
      if (!MiningMacroFeature.INSTANCE.getForceNPC()) {
         BazaarPriceService.INSTANCE.updateEntry();
      }
   }

   private double resolveDistanceForRubyOption(PristineDropTracker.RubyOption rubyOption) {
      int gemstoneType = MiningMacroFeature.INSTANCE.getGemstoneType();
      double value = this.resolveDistanceForCount(gemstoneType) / this.resolveDistanceForCountPrimary(gemstoneType);
      if (MiningMacroFeature.INSTANCE.getForceNPC()) {
         return value;
      } else {
         BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(rubyOption.resolveLabelForCount(gemstoneType));
         if (helper != null) {
            double value2 = helper.getSellPrice() / this.resolveDistanceForCountPrimary(gemstoneType);
            return Math.max(value, value2);
         } else {
            return value;
         }
      }
   }

   public final void updateStatePrimary() {
      distance = 0.0;
      COUNT = 0;
   }

   private double resolveDistanceForCount(int idx) {
      return 3.0 * Math.pow(80.0, (double)(idx + 1));
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), MiningMacroFeature.INSTANCE)) {
         if (MiningMacroFeature.INSTANCE.getMiningTarget() == 6) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
            if (match != null) {
               MatchResult match2 = match;
               String text = (String)match2.getGroupValues().get(1);
               Integer parsedInt = StringsKt.toIntOrNull((String)match2.getGroupValues().get(2));
               if (parsedInt != null) {
                  int idx = parsedInt;
                  PristineDropTracker.RubyOption rubyOption = PristineDropTracker.RubyOption.Companion.resolveRubyOptionForLabel(text);
                  if (rubyOption != null) {
                     PristineDropTracker.RubyOption rubyOption2 = rubyOption;
                     double value = this.resolveDistanceForRubyOption(rubyOption2) * (double)idx;
                     COUNT += idx;
                     distance += value;
                     LootValueTracker.INSTANCE.handleExternalTracker(value);
                  }
               }
            }
         }
      }
   }

   private double resolveDistanceForCountPrimary(int idx) {
      return Math.pow(80.0, (double)idx);
   }

   public static enum RubyOption {
      RUBY("Ruby"),
      AMBER("Amber"),
      AMETHYST("Amethyst"),
      JADE("Jade"),
      SAPPHIRE("Sapphire"),
      TOPAZ("Topaz"),
      JASPER("Jasper"),
      OPAL("Opal"),
      AQUAMARINE("Aquamarine"),
      CITRINE("Citrine"),
      ONYX("Onyx"),
      PERIDOT("Peridot");

      public static final PristineDropTracker.RubyOption.CompanionHandler Companion = new PristineDropTracker.RubyOption.CompanionHandler(null);
      public final String label;
      public static final String[] labelArray;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public final String resolveLabelForCount(int idx) {
         String str = labelArray[RangesKt.coerceIn(idx, 0, 3)];
         return str + "_" + this.name() + "_GEM";
      }


      private RubyOption(String label2) {
         this.label = label2;
      }

      static {
         String[] strs = new String[]{"FLAWED", "FINE", "FLAWLESS", "PERFECT"};
         labelArray = strs;
      }

      public final String getLabel() {
         return this.label;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

      public static final class CompanionHandler {
         public CompanionHandler() {
         }

         public final PristineDropTracker.RubyOption resolveRubyOptionForLabel(String str) {
            Iterable entries = PristineDropTracker.RubyOption.getEntries();
            Iterator it = entries.iterator();

            Object obj;
            obj = null;
            while (it.hasNext()) {
                  Object item = it.next();
                  PristineDropTracker.RubyOption rubyOption = (PristineDropTracker.RubyOption)item;
                  if (!StringsKt.equals(rubyOption.getLabel(), str, true)) {
                     continue;
                  }

                  obj = item;
                  break;
               }

            return (PristineDropTracker.RubyOption)obj;
         }

         public CompanionHandler(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }
}
