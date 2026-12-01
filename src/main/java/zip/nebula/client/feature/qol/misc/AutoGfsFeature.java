package zip.nebula.client.feature.qol.misc;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.npc.SkyBlockWikiNpcLookup;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class AutoGfsFeature implements FeatureBase {
   public static final AutoGfsFeature INSTANCE = new AutoGfsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory autoGfsCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "Auto GFS", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Auto GFS", null, null, null, 28, null);
   public static final StringListSetting itemListSetting = FeatureBase.listSettingWithDefaults(
      INSTANCE, CollectionsKt.listOf("ENDER_PEARL:16"), "List of Items to GFS", "Format: skyblock_id:quantity", 0, 0, null, null, 120, null
   );
   public static final ToggleSetting onlyInDungeonSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Only in Dungeon", null, null, null, 28, null);
   public static final ToggleSetting refillTwilightSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Refill Twilight", "Automatic M7 boss refills.", ((kotlin.jvm.functions.Function0) AutoGfsFeature::shouldGfsReadySecondary), null, 16, null
   );
   public static final ToggleSetting lightningTwilightSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Refill After Lightning",
      "Archer: withdraw once on Storm's first lightning dialogue.",
      ((kotlin.jvm.functions.Function0) AutoGfsFeature::shouldGfsReadyFallback),
      null,
      16,
      null
   );
   public static final ToggleSetting coreTwilightSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Refill in Core", "Archer and Berserk: withdraw when the core opens.", ((kotlin.jvm.functions.Function0) AutoGfsFeature::shouldGfsReady), null, 16, null
   );
   public static final ToggleSetting relicTwilightSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Refill After M7 Relics",
      "Healer, Mage and Tank: withdraw on Wither King's post-relic dialogue.",
      ((kotlin.jvm.functions.Function0) AutoGfsFeature::shouldGfsReadyExtra),
      null,
      16,
      null
   );
   public static final SliderSetting twilightAmountSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      8,
      "Twilight Amount",
      "Amount to withdraw from sacks on each enabled trigger.",
      4,
      8,
      0,
      null,
      ((kotlin.jvm.functions.Function0) AutoGfsFeature::shouldGfsReadyAlt),
      null,
      352,
      null
   );
   public static final CooldownTimer TIMEOUT_DURATION = new CooldownTimer(DurationKt.toDuration(150, DurationUnit.MILLISECONDS));
   public static final HashMap entriesMap = new HashMap();
   public static final Set trackedSet = new LinkedHashSet();
   public static final Set secondaryTrackedSet = new LinkedHashSet();
   public static final Map secondaryEntriesMap = new LinkedHashMap();
   public static final Regex SACKS_PATTERN = new Regex("^You have no (.+) in your Sacks!$");

   private List getItemList() {
      return (List)itemListSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
      long nowNanos = System.nanoTime();
      CollectionsKt.removeAll(secondaryEntriesMap.entrySet(), ((kotlin.jvm.functions.Function1) entry -> AutoGfsFeature.canHandleTimestamp(nowNanos, (java.util.Map.Entry) entry)));
      Object match = SACKS_PATTERN.matchEntire(str);
      if (match != null) {
         MatchResult match2 = ((MatchResult) match);
         String text = KotlinStdlib.replaceChar(((String)match2.getGroupValues().get(1)).toUpperCase(Locale.ROOT), ' ', '_', false, 4);
         if (secondaryEntriesMap.remove(text) != null) {
            secondaryTrackedSet.add(text);
            NebulaChatLogger.logText("AutoGFS", "Sack empty: " + text + ", suppressing refills until world change");
         }
      }

      if (this.getEnabled()
         && this.getRefillTwilight()
         && DungeonBossPhaseTracker.INSTANCE.isActive()
         && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()
         && Objects.equals(DungeonBossPhaseTracker.INSTANCE.getText(), "M7")) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            Iterable values = DungeonScannerFeature.INSTANCE.getEntriesMap().values();
            Iterator it = values.iterator();

            match = null;
            while (it.hasNext()) {
                  Object obj = it.next();
                  DungeonPlayer dungeonPlayer = (DungeonPlayer)obj;
                  if (!dungeonPlayer.isExtraEnabled()) {
                     continue;
                  }

                  match = obj;
                  break;
               }

            Object dungeonPlayer2 = (match);
            if ((DungeonPlayer)(match) != null) {
               DungeonPlayer dungeonPlayer3 = ((DungeonPlayer) dungeonPlayer2);
               if (player2.isAlive() && !dungeonPlayer3.isFallbackEnabled() && dungeonPlayer3.getEntry() != DungeonPlayer.ArcherKind.EMPTY) {
                  RelicStrikeType relicStrikeType = RelicStrikeType.Companion.resolveRelicStrike(str, dungeonPlayer3.getEntry());
                  if (relicStrikeType != null) {
                     RelicStrikeType relicStrikeType2 = relicStrikeType;

                     boolean flag = switch (relicStrikeType2) {
                        case LIGHTNING -> this.getLightningTwilight();
                        case CORE -> this.getCoreTwilight();
                        case RELICS -> this.getRelicTwilight();
                        default -> throw new NoWhenBranchMatchedException();
                     };
                     if (flag && trackedSet.add(relicStrikeType2)) {
                        this.matchesSecondaryTracked("TWILIGHT_ARROW_POISON", this.getTwilightAmount().intValue(), relicStrikeType2.name().toLowerCase(Locale.ROOT));
                     }
                  }
               }
            }
         }
      }
   }

   private boolean getRefillTwilight() {
      return (Boolean)refillTwilightSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private boolean getCoreTwilight() {
      return (Boolean)coreTwilightSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private boolean getRelicTwilight() {
      return (Boolean)relicTwilightSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public static final boolean shouldGfsReady() {
      return !INSTANCE.getEnabled() || !INSTANCE.getRefillTwilight();
   }

   public static final boolean shouldGfsReadySecondary() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      entriesMap.clear();
      trackedSet.clear();
      secondaryTrackedSet.clear();
      secondaryEntriesMap.clear();
      TIMEOUT_DURATION.reset();
   }

   private boolean matchesSecondaryTracked(String str, int idx, String str2) {
      if (idx > 0 && !secondaryTrackedSet.contains(str)) {
         if (SkyBlockMenuHelper.invokeWithDefaultsAlt(
               SkyBlockMenuHelper.INSTANCE, str, KotlinStdlib.replaceChar(str, '_', ' ', false, 4), 0, 4, null
            )
            < idx) {
            if (str2 != null) {
               NebulaChatLogger.processText("Twilight refill skipped: insufficient inventory space.");
            }

            return false;
         } else {
            NebulaChatLogger.valueWithDefaults("/gfs " + str.toLowerCase(Locale.ROOT) + " " + idx, false, 2, null);
            TIMEOUT_DURATION.reset();
            secondaryEntriesMap.put(str, System.nanoTime());
            if (str2 != null) {
               NebulaChatLogger.processTextSecondary("Twilight: requested " + idx + " from sacks (" + str2 + ").");
               NebulaChatLogger.logText("AutoGFS", "Twilight request amount=" + idx + " trigger=" + str2);
            }

            return true;
         }
      } else {
         return false;
      }
   }


   public static final boolean shouldGfsReadyAlt() {
      return !INSTANCE.getEnabled() || !INSTANCE.getRefillTwilight();
   }


   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (this.getEnabled()
            && SkyBlockProfileTracker.INSTANCE.isSecondaryActive()
            && (!this.getOnlyInDungeon() || DungeonBossPhaseTracker.INSTANCE.isActive())
            && !DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()
            && player2.isAlive()) {
            DungeonPlayer dungeonPlayer = DungeonScannerFeature.INSTANCE.getDungeonPlayer();
            if (!(dungeonPlayer != null) || (!dungeonPlayer.isFallbackEnabled())) {
               String[] strs = new String[]{"HAUNT_ABILITY"};
               if (SkyBlockMenuHelper.INSTANCE.resolveCount(strs) != null) {
                  return;
               }

               if (!CooldownTimer.hasElapsedWithDefaults(TIMEOUT_DURATION, false, 1, null)) {
                  return;
               }

               for (String str : ((Iterable<java.lang.String>)(this.getItemList()))) {
                  CharSequence text = str;
                  String[] strs2 = new String[]{":"};
                  Iterable iterable = KotlinStdlib.splitStrings(text, strs2, false, 0, 6);
                  Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                  int idx = 0;

                  for (Object item : iterable) {
                     String text2 = (String)item;
                     list.add(StringsKt.trim(text2).toString());
                  }

                  List list2 = (List)list;
                  if (list2.size() == 2) {
                     String text3 = (String)list2.get(0);
                     String text4 = (String)list2.get(1);
                     String text5 = text3.toUpperCase(Locale.ROOT);
                     Integer parsedInt = StringsKt.toIntOrNull(text4);
                     if (parsedInt != null) {
                        int index = parsedInt;
                        if (!secondaryTrackedSet.contains(text5) && index > 0) {
                           idx = SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, text5, false, 2, null);
                           if (idx >= index) {
                              entriesMap.put(text5, 0);
                           } else {
                              int index2 = ((Number)entriesMap.getOrDefault(text5, 0)).intValue();
                              if (index2 > 40) {
                                 entriesMap.put(text5, 0);
                                 if (invokeWithDefaults(this, text5, index - idx, null, 4, null)) {
                                    break;
                                 }
                              } else {
                                 entriesMap.put(text5, index2 + 1);
                              }
                           }
                        }
                     }
                  }
               }

               return;
            }
         }
      }
   }



   public static final boolean canHandleTimestamp(long longVal, Entry entry) {
      return longVal - ((Number)entry.getValue()).longValue() > 5000000000L;
   }


   public static boolean invokeWithDefaults(AutoGfsFeature autoGfsFeature, String str, int idx, String str2, int index, Object obj) {
      if ((index & 4) != 0) {
         str2 = null;
      }

      return autoGfsFeature.matchesSecondaryTracked(str, idx, str2);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return autoGfsCategory;
   }







   private Number getTwilightAmount() {
      return (Number)twilightAmountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }





   public static final boolean shouldGfsReadyFallback() {
      return !INSTANCE.getEnabled() || !INSTANCE.getRefillTwilight();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(AutoGfsFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(AutoGfsFeature.class, "itemList", "getItemList()Ljava/util/List;", 0),
         new PropertyReference1Impl(AutoGfsFeature.class, "onlyInDungeon", "getOnlyInDungeon()Z", 0),
         new PropertyReference1Impl(AutoGfsFeature.class, "refillTwilight", "getRefillTwilight()Z", 0),
         new PropertyReference1Impl(AutoGfsFeature.class, "lightningTwilight", "getLightningTwilight()Z", 0),
         new PropertyReference1Impl(AutoGfsFeature.class, "coreTwilight", "getCoreTwilight()Z", 0),
         new PropertyReference1Impl(AutoGfsFeature.class, "relicTwilight", "getRelicTwilight()Z", 0),
         new PropertyReference1Impl(AutoGfsFeature.class, "twilightAmount", "getTwilightAmount()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getLightningTwilight() {
      return (Boolean)lightningTwilightSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private boolean getOnlyInDungeon() {
      return (Boolean)onlyInDungeonSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean shouldGfsReadyExtra() {
      return !INSTANCE.getEnabled() || !INSTANCE.getRefillTwilight();
   }

    public static enum RelicStrikeType {
       LIGHTNING,
       CORE,
       RELICS;

       public static final RelicStrikeType.CompanionHandler Companion = new RelicStrikeType.CompanionHandler(null);
       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


       public static final class CompanionHandler {
          public CompanionHandler() {
          }

          public final RelicStrikeType resolveRelicStrike(String str, DungeonPlayer.ArcherKind archerKind) {
             label93: {
                switch (str.hashCode()) {
                   case -374499018:
                      if (!str.equals("[BOSS] Wither King: I no longer wish to fight, but I know that will not stop you.")) {
                         return null;
                      }
                      break;
                   case -61401371:
                      if (!str.equals("[BOSS] The Wither King: I no longer wish to fight, but I know that will not stop you.")) {
                         return null;
                      }
                      break;
                   case 1055248455:
                      if (str.equals("The Core entrance is opening!")) {
                         RelicStrikeType CORE2 = RelicStrikeType.CORE;
                         return archerKind == DungeonPlayer.ArcherKind.Archer || archerKind == DungeonPlayer.ArcherKind.Berserk ? CORE2 : null;
                      }

                      return null;
                   case 1762069141:
                      if (!str.equals("[BOSS] Storm: THUNDER LET ME BE YOUR CATALYST!")) {
                         return null;
                      }
                      break label93;
                   case 1840155999:
                      if (!str.equals("[BOSS] Storm: ENERGY HEED MY CALL!")) {
                         return null;
                      }
                      break label93;
                   default:
                      return null;
                }

                RelicStrikeType RELICS2 = RelicStrikeType.RELICS;
                return archerKind == DungeonPlayer.ArcherKind.Healer || archerKind == DungeonPlayer.ArcherKind.Mage || archerKind == DungeonPlayer.ArcherKind.Tank ? RELICS2 : null;
             }

             RelicStrikeType LIGHTNING2 = RelicStrikeType.LIGHTNING;
             return archerKind == DungeonPlayer.ArcherKind.Archer ? LIGHTNING2 : null;
          }

          public CompanionHandler(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }
}
