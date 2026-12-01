package zip.nebula.client.feature.mining.mineshaft.core;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import zip.nebula.client.NebulaClient;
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
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MineshaftModule;
import zip.nebula.client.util.player.InputController;

import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPlanConfig;
import zip.nebula.client.feature.mining.mineshaft.plan.MineshaftPriorityOrderSetting;
public final class EnterMineshaftsFeature implements FeatureBase {
   public static final EnterMineshaftsFeature INSTANCE = new EnterMineshaftsFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final Role requiredRole = Role.Beta;
   public static final SettingCategory settingGroup = MineshaftModule.INSTANCE.getConfigManager().getOrCreateCategory("Running", ((kotlin.jvm.functions.Function0) EnterMineshaftsFeature::shouldMineshaftsReadyCached));
   public static final SettingCategory secondarySettingGroup = INSTANCE.getSettingCategory().resolveSettingCategory("Corpses");
   public static final SettingCategory altSettingGroup = INSTANCE.getSettingCategory().resolveSettingCategory("Mobs");
   public static final SettingCategory fallbackSettingGroup = INSTANCE.getSettingCategory().resolveSettingCategory("Gemstones");
   public static final SettingCategory extraSettingGroup = INSTANCE.getSettingCategory().resolveSettingCategory("Loadouts");
   public static final SettingCategory auxSettingGroup = INSTANCE.getSettingCategory().resolveSettingCategory("Leaving");
   public static final ToggleSetting enterMineshaftsSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(), false, "Enter Mineshafts", "The Mining Macro runs the shafts it spawns.", null, null, 24, null
   );
   public static final KeybindSetting runShaftKeySetting = SettingCategory.invokeWithDefaultsItem(
      INSTANCE.getSettingCategory(),
      InputController.INSTANCE.getKeyFromCode(-1),
      "Run Shaft Key",
      "Runs the shaft you are standing in.",
      ((kotlin.jvm.functions.Function1) boolVal -> EnterMineshaftsFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())),
      null,
      null,
      48,
      null
   );
   public static final ToggleSetting runVanguardSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(), false, "Run Vanguard Shafts", "When off, the macro stops and leaves the shaft to you.", null, null, 24, null
   );
   public static final ToggleSetting vanguardAlertSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(), true, "Vanguard Alert", "A title and a desktop notification.", null, null, 24, null
   );
   public static final ToggleSetting useLeapsSetting = SettingCategory.invokeWithDefaults(
      INSTANCE.getSettingCategory(), false, "Use Silk-Edge Leaps", "Needs a Silk-Edge Sword on your hotbar.", null, null, 24, null
   );
   public static final ToggleSetting showHudSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), true, "Show Stats HUD", null, null, null, 28, null);
   public static final ToggleSetting lootKeyCorpsesSetting = SettingCategory.invokeWithDefaults(
      secondarySettingGroup, false, "Loot Key Corpses", "With keys from your inventory or storage.", null, null, 24, null
   );
   public static final OrderableMultiSelectSetting keyCorpseShaftsDelegate;
   public static final SliderSetting rebuyKeysUpToDelegate;
   public static final ToggleSetting clearLootedShaftsDelegate;
   public static final SliderSetting killsBeforeMiningDelegate;
   public static final ToggleSetting killLittlefootDelegate;
   public static final ToggleSetting gauntletKillsDelegate;
   public static final List items;
   public static final Map entries;
   public static final ToggleSetting mineGemstonesDelegate;
   public static final MineshaftPriorityOrderSetting mineAtLapisDelegate;
   public static final ToggleSetting mineFossilsDelegate;
   public static final ToggleSetting placeDeployableDelegate;
   public static final ToggleSetting eatPotatoDelegate;
   public static final ToggleSetting drinkPotionDelegate;
   public static final SliderSetting spawningLoadoutDelegate;
   public static final SliderSetting miningLoadoutDelegate;
   public static final SliderSetting littlefootLoadoutDelegate;
   public static final SliderSetting defaultLeaveAtColdDelegate;
   public static final MineshaftPriorityOrderSetting leaveAtColdPerShaftDelegate;
   public static final ToggleSetting emergencyWarpDelegate;

   public final boolean getGauntletKills() {
      return (Boolean)gauntletKillsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, MineshaftMacroFeature.INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   public static final boolean shouldMineshaftsReady() {
      return !INSTANCE.getMineGemstones();
   }

   public final boolean getUseLeaps() {
      return (Boolean)useLeapsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final int getCount() {
      MineshaftCode code = MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getCode();
      if (code != null) {
         MineshaftCrystalType shaftType = code.getShaftType();
         if (shaftType != null) {
            MineshaftCrystalType mineshaftCrystalType = shaftType;
            Integer intVal = (Integer)INSTANCE.getLeaveAtColdPerShaft().get(mineshaftCrystalType.ordinal());
            if (intVal != null) {
               return intVal;
            }
         }
      }

      return this.getDefaultLeaveAtCold().intValue();
   }

   public final MineshaftPlanConfig getItems() {
      Map map;
      if (this.getMineGemstones()) {
         Iterable iterable = CollectionsKt.zip(items, this.getMineAtLapis());
         Collection list = new ArrayList();

         for (Object item : iterable) {
            Pair pair = (Pair)item;
            MineshaftCrystalType mineshaftCrystalType = (MineshaftCrystalType)pair.component1();
            Integer intVal = (Integer)pair.component2();
            Pair pair2;
            if (intVal != null) {
               int idx = intVal.intValue();
               pair2 = TuplesKt.to(mineshaftCrystalType, idx);
            } else {
               pair2 = null;
            }

            if (pair2 != null) {
               Pair pair3 = pair2;
               list.add(pair3);
            }
         }

         map = MapsKt.toMap((List)list);
      } else {
         map = MapsKt.emptyMap();
      }

      boolean clearLootedShafts = this.getClearLootedShafts();
      int index = this.getKillsBeforeMining().intValue();
      boolean killLittlefoot = this.getKillLittlefoot();
      Set entries2 = this.getEntries();
      int count = this.getCount();
      boolean emergencyWarp = this.getEmergencyWarp();
      boolean runVanguard = this.getRunVanguard();
      boolean mineFossils = this.getMineFossils();
      List list2;
      if (NebulaClient.INSTANCE.isDevUser()) {
         MineshaftBuffItemType[] mineshaftBuffItemTypes = new MineshaftBuffItemType[2];
         MineshaftBuffItemType POTATO = MineshaftBuffItemType.POTATO;
         byte sizeDp = 0;
         boolean flag = mineFossils;
         boolean matched = runVanguard;
         boolean matched2 = emergencyWarp;
         int index2 = count;
         Set set = entries2;
         boolean matched3 = killLittlefoot;
         int index3 = index;
         boolean matched4 = clearLootedShafts;
         Map map2 = map;
         boolean eatPotato = INSTANCE.getEatPotato();
         mineshaftBuffItemTypes[sizeDp] = eatPotato ? POTATO : null;
         POTATO = MineshaftBuffItemType.POTION;
         sizeDp = 1;
         eatPotato = INSTANCE.getDrinkPotion();
         map = map2;
         clearLootedShafts = matched4;
         index = index3;
         killLittlefoot = matched3;
         entries2 = set;
         count = index2;
         emergencyWarp = matched2;
         runVanguard = matched;
         mineFossils = flag;
         mineshaftBuffItemTypes[sizeDp] = eatPotato ? POTATO : null;
         list2 = CollectionsKt.listOfNotNull(mineshaftBuffItemTypes);
      } else {
         list2 = CollectionsKt.emptyList();
      }

      List list3 = list2;
      boolean matched5 = mineFossils;
      boolean matched6 = runVanguard;
      boolean matched7 = emergencyWarp;
      int index4 = count;
      Set set2 = entries2;
      boolean matched8 = killLittlefoot;
      int index5 = index;
      boolean matched9 = clearLootedShafts;
      Map map3 = map;
      return new MineshaftPlanConfig(map3, matched9, index5, matched8, set2, index4, matched7, matched6, matched5, list3);
   }

   public static final boolean shouldMineshaftsReadySecondary() {
      return !INSTANCE.getLootKeyCorpses();
   }

   private boolean getRunVanguard() {
      return (Boolean)runVanguardSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final boolean getPlaceDeployable() {
      return (Boolean)placeDeployableDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
   }

   public final boolean isMineshaftsReady() {
      return this.getEnterMineshafts() && !this.hasRequiredRole();
   }

   public final boolean getEmergencyWarp() {
      return (Boolean)emergencyWarpDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
   }





   private boolean getDrinkPotion() {
      return (Boolean)drinkPotionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
   }

   private boolean getKillLittlefoot() {
      return (Boolean)killLittlefootDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   private boolean getClearLootedShafts() {
      return (Boolean)clearLootedShaftsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private boolean getMineFossils() {
      return (Boolean)mineFossilsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
   }

   private boolean getEatPotato() {
      return (Boolean)eatPotatoDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
   }

   public final boolean getLootKeyCorpses() {
      return (Boolean)lootKeyCorpsesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final boolean shouldMineshaftsReadyAlt() {
      return !INSTANCE.getKillLittlefoot();
   }


   public static final boolean shouldMineshaftsReadyFallback() {
      return !INSTANCE.getMineGemstones();
   }

   public static final boolean shouldMineshaftsReadyExtra() {
      return !INSTANCE.getLootKeyCorpses();
   }

   private Number getDefaultLeaveAtCold() {
      return (Number)defaultLeaveAtColdDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[21]);
   }

   public final Number getSpawningLoadout() {
      return (Number)spawningLoadoutDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return settingGroup;
   }





   @Override
   public Role getRequiredRole() {
      return requiredRole;
   }




   public static final boolean shouldMineshaftsReadyAuxiliary() {
      return !INSTANCE.getMineGemstones() || !NebulaClient.INSTANCE.isDevUser();
   }



   private int[] getKeyCorpseShafts() {
      return (int[])keyCorpseShaftsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public final boolean getVanguardAlert() {
      return (Boolean)vanguardAlertSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public final Number getRebuyKeysUpTo() {
      return (Number)rebuyKeysUpToDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public static final boolean shouldMineshaftsReadyExtended() {
      return !INSTANCE.getMineGemstones();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "enterMineshafts", "getEnterMineshafts()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "runVanguard", "getRunVanguard()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "vanguardAlert", "getVanguardAlert()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "useLeaps", "getUseLeaps()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "showHud", "getShowHud()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "lootKeyCorpses", "getLootKeyCorpses()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "keyCorpseShafts", "getKeyCorpseShafts()[I", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "rebuyKeysUpTo", "getRebuyKeysUpTo()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "clearLootedShafts", "getClearLootedShafts()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "killsBeforeMining", "getKillsBeforeMining()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "killLittlefoot", "getKillLittlefoot()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "gauntletKills", "getGauntletKills()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "mineGemstones", "getMineGemstones()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "mineAtLapis", "getMineAtLapis()Ljava/util/List;", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "mineFossils", "getMineFossils()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "placeDeployable", "getPlaceDeployable()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "eatPotato", "getEatPotato()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "drinkPotion", "getDrinkPotion()Z", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "spawningLoadout", "getSpawningLoadout()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "miningLoadout", "getMiningLoadout()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "littlefootLoadout", "getLittlefootLoadout()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "defaultLeaveAtCold", "getDefaultLeaveAtCold()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "leaveAtColdPerShaft", "getLeaveAtColdPerShaft()Ljava/util/List;", 0),
         new PropertyReference1Impl(EnterMineshaftsFeature.class, "emergencyWarp", "getEmergencyWarp()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      SettingCategory settingCategory = secondarySettingGroup;
      int[] idxs = new int[]{MineshaftCrystalType.JASPER.ordinal()};
      Iterable entries2 = MineshaftCrystalType.getEntries();
      String str = "Vanguard takes a Skeleton Key.";
      String str2 = "Key Corpses In";
      SettingCategory settingCategory2 = settingCategory;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries2, 10));

      for (Object item : entries2) {
         MineshaftCrystalType mineshaftCrystalType = (MineshaftCrystalType)item;
         list.add(mineshaftCrystalType.getLabelPrimary());
      }

      List list2 = (List)list;
      Collection collection = list2;
      keyCorpseShaftsDelegate = SettingCategory.invokeWithDefaultsAlt(
         settingCategory2, idxs, str2, str, (String[])collection.toArray(new String[0]), null, ((kotlin.jvm.functions.Function0) EnterMineshaftsFeature::shouldMineshaftsReadyExtra), null, 80, null
      );
      rebuyKeysUpToDelegate = SettingCategory.invokeWithDefaults(
         secondarySettingGroup,
         0.0,
         "Rebuy Used Keys Up To",
         "Highest price per key, in millions. 0 is off.",
         0,
         100,
         1,
         null,
         ((kotlin.jvm.functions.Function0) EnterMineshaftsFeature::shouldMineshaftsReadySecondary),
         null,
         320,
         null
      );
      clearLootedShaftsDelegate = SettingCategory.invokeWithDefaults(
         altSettingGroup, false, "Clear Looted Shafts", "Kills every mob in shafts it does not mine.", null, null, 24, null
      );
      killsBeforeMiningDelegate = SettingCategory.invokeWithDefaults(
         altSettingGroup,
         0,
         "Kills Before Mining",
         "Mobs to kill before mining a shaft. Mobs that attack are fought either way.",
         0,
         10,
         0,
         null,
         ((kotlin.jvm.functions.Function0) EnterMineshaftsFeature::shouldMineshaftsReadyExtended),
         null,
         352,
         null
      );
      killLittlefootDelegate = SettingCategory.invokeWithDefaults(
         altSettingGroup, true, "Kill Littlefoot", "Heals with a Zombie Sword or healing wand on your hotbar.", null, null, 24, null
      );
      gauntletKillsDelegate = SettingCategory.invokeWithDefaults(altSettingGroup, false, "Kill With Gemstone Gauntlet", null, null, null, 28, null);
      Iterable entries3 = MineshaftCrystalType.getEntries();
      list = new ArrayList();

      for (Object item2 : entries3) {
         MineshaftCrystalType mineshaftCrystalType2 = (MineshaftCrystalType)item2;
         if (mineshaftCrystalType2.getLabelSecondary() != null) {
            list.add(item2);
         }
      }

      items = (List)list;
      Pair[] pairs = new Pair[]{
         TuplesKt.to(MineshaftCrystalType.JASPER, 0),
         TuplesKt.to(MineshaftCrystalType.AMBER, 2),
         TuplesKt.to(MineshaftCrystalType.AMETHYST, 2),
         TuplesKt.to(MineshaftCrystalType.JADE, 2),
         TuplesKt.to(MineshaftCrystalType.SAPPHIRE, 2),
         TuplesKt.to(MineshaftCrystalType.OPAL, 2),
         TuplesKt.to(MineshaftCrystalType.PERIDOT, 3),
         TuplesKt.to(MineshaftCrystalType.RUBY, 3),
         TuplesKt.to(MineshaftCrystalType.TOPAZ, 4)
      };
      entries = MapsKt.mapOf(pairs);
      mineGemstonesDelegate = SettingCategory.invokeWithDefaults(fallbackSettingGroup, true, "Mine Gemstones", null, null, null, 28, null);
      Iterable iterable = items;
      settingCategory2 = fallbackSettingGroup;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item3 : iterable) {
         MineshaftCrystalType mineshaftCrystalType3 = (MineshaftCrystalType)item3;
         list.add((Integer)entries.get(mineshaftCrystalType3));
      }

      List list3 = (List)list;
      Iterable iterable2 = items;
      str = null;
      str2 = "Mine When Lapis Corpses Are At Least";
      List list4 = list3;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

      for (Object item4 : iterable2) {
         MineshaftCrystalType mineshaftCrystalType4 = (MineshaftCrystalType)item4;
         list.add(mineshaftCrystalType4.getLabelPrimary());
      }

      list2 = (List)list;
      Collection collection2 = list2;
      mineAtLapisDelegate = SettingCategory.invokeWithDefaults(
         settingCategory2, list4, str2, str, (String[])collection2.toArray(new String[0]), 0, 4, 4, "Never", ((kotlin.jvm.functions.Function0) EnterMineshaftsFeature::shouldMineshaftsReadyFallback), null, 516, null
      );
      mineFossilsDelegate = SettingCategory.invokeWithDefaults(
         fallbackSettingGroup, false, "Mine Fossils", "A shaft's quartz skeleton, on the way between its corpses and mobs.", null, null, 24, null
      );
      placeDeployableDelegate = SettingCategory.invokeWithDefaults(
         fallbackSettingGroup, false, "Place Deployable", "Needs a Will-o'-wisp or Glacite Lantern on your hotbar.", null, null, 24, null
      );
      eatPotatoDelegate = SettingCategory.invokeWithDefaults(
         fallbackSettingGroup,
         false,
         "Eat Chilled Pristine Potato",
         "In mined shafts. From your inventory or storage.",
         ((kotlin.jvm.functions.Function0) EnterMineshaftsFeature::shouldMineshaftsReadyAuxiliary),
         null,
         16,
         null
      );
      drinkPotionDelegate = SettingCategory.invokeWithDefaults(
         fallbackSettingGroup,
         false,
         "Drink Cold Resistance Potion",
         "In mined shafts. From your inventory or Potion Bag.",
         ((kotlin.jvm.functions.Function0) EnterMineshaftsFeature::shouldMineshaftsReadyPending),
         null,
         16,
         null
      );
      spawningLoadoutDelegate = SettingCategory.invokeWithDefaults(
         extraSettingGroup,
         0,
         "Spawning Loadout",
         "Worn while mining in the Glacite Tunnels to spawn a shaft. 0 is off.",
         0,
         27,
         0,
         null,
         ((kotlin.jvm.functions.Function0) EnterMineshaftsFeature::shouldMineshaftsReadyDeferred),
         null,
         352,
         null
      );
      miningLoadoutDelegate = SettingCategory.invokeWithDefaults(
         extraSettingGroup,
         0,
         "Mining Loadout",
         "Worn while mining a shaft's gemstones. 0 is off.",
         0,
         27,
         0,
         null,
         ((kotlin.jvm.functions.Function0) EnterMineshaftsFeature::shouldMineshaftsReady),
         null,
         352,
         null
      );
      littlefootLoadoutDelegate = SettingCategory.invokeWithDefaults(
         extraSettingGroup,
         0,
         "Littlefoot Loadout",
         "Swapped in when the Littlefoot is close. 0 is off.",
         0,
         27,
         0,
         null,
         ((kotlin.jvm.functions.Function0) EnterMineshaftsFeature::shouldMineshaftsReadyAlt),
         null,
         352,
         null
      );
      defaultLeaveAtColdDelegate = SettingCategory.invokeWithDefaults(
         auxSettingGroup, 85, "Leave At Cold", "The Cold to be out by. It starts leaving earlier to cover the trip.", 10, 99, 0, null, null, null, 480, null
      );
      settingCategory = auxSettingGroup;
      int count = MineshaftCrystalType.getEntries().size();
      settingCategory2 = settingCategory;
      ArrayList list5 = new ArrayList(count);

      for (int i = 0; i < count; i++) {
         list5.add(null);
      }

      list3 = list5;
      Iterable entries4 = MineshaftCrystalType.getEntries();
      str = null;
      str2 = "Leave At Cold Per Shaft";
      list4 = list3;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries4, 10));

      for (Object item5 : entries4) {
         MineshaftCrystalType mineshaftCrystalType5 = (MineshaftCrystalType)item5;
         list.add(mineshaftCrystalType5.getLabelPrimary());
      }

      list2 = (List)list;
      Collection collection3 = list2;
      leaveAtColdPerShaftDelegate = SettingCategory.invokeWithDefaults(
         settingCategory2, list4, str2, str, (String[])collection3.toArray(new String[0]), 10, 99, 4, "Default", null, null, 772, null
      );
      emergencyWarpDelegate = SettingCategory.invokeWithDefaults(
         auxSettingGroup, true, "Emergency Warp", "Warps out when Cold is about to kill you. Loses the exit bonus.", null, null, 24, null
      );
   }

   private Number getKillsBeforeMining() {
      return (Number)killsBeforeMiningDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public final Set getEntries() {
      Set set;
      if (this.getLootKeyCorpses()) {
         int[] keyCorpseShafts = this.getKeyCorpseShafts();
         int[] idxs = keyCorpseShafts;
         Collection list = new ArrayList(keyCorpseShafts.length);
         int idx = 0;

         for (int i = keyCorpseShafts.length; idx < i; idx++) {
            int index = idxs[idx];
            list.add((MineshaftCrystalType)CollectionsKt.getOrNull(MineshaftCrystalType.getEntries(), index));
         }

         set = CollectionsKt.toSet(CollectionsKt.filterNotNull((List)list));
      } else {
         set = SetsKt.emptySet();
      }

      return set;
   }

   public final Number getLittlefootLoadout() {
      return (Number)littlefootLoadoutDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
   }

   public final KeybindSetting getRunShaftKey() {
      return runShaftKeySetting;
   }

   private boolean getEnterMineshafts() {
      return (Boolean)enterMineshaftsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private List getMineAtLapis() {
      return (List)mineAtLapisDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   public final boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final boolean shouldMineshaftsReadyDeferred() {
      return INSTANCE.getMiningLoadout().intValue() == 0 && INSTANCE.getLittlefootLoadout().intValue() == 0;
   }

   private boolean getMineGemstones() {
      return (Boolean)mineGemstonesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }


   private List getLeaveAtColdPerShaft() {
      return (List)leaveAtColdPerShaftDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
   }

   public static final boolean shouldMineshaftsReadyPending() {
      return !INSTANCE.getMineGemstones() || !NebulaClient.INSTANCE.isDevUser();
   }

   public static final boolean shouldMineshaftsReadyCached() {
      return INSTANCE.hasRequiredRole();
   }

   public final Number getMiningLoadout() {
      return (Number)miningLoadoutDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
   }
}
