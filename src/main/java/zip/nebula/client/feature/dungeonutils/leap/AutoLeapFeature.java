package zip.nebula.client.feature.dungeonutils.leap;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ListIterator;
import java.util.Map;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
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
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.terminal.MelodyPlayer;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalHudFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.dungeonutils.m7.CorruptedRelicTracker;
import zip.nebula.client.feature.dungeonutils.m7.M7RelicHelperFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonListener;
public final class AutoLeapFeature implements FeatureBase {

    public static final AutoLeapFeature INSTANCE = new AutoLeapFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory autoLeapCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "Auto Leap", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Left Click Auto Leap", "Left-click a held Spirit Leap to select the configured target for your current position.", null, null, 24, null);

    public static final OrderableMultiSelectSetting contextsDelegate;

    public static final ToggleSetting autoP5Delegate;

    public static final ToggleSetting autoRelicDelegate;

    public static final Map entries;

    public static final ToggleSetting afterBloodDelegate;

    public static final ToggleSetting melodyDelegate;

    public static long timestamp;

    public static final Regex PATTERN;

    public static String text;

    public static boolean active;

    public static int count;

    public static boolean secondaryActive;

    public static boolean altActive;

    public static final boolean canHandleDungeonFloor(DungeonFloorRole dungeonFloorRole) {
        return !INSTANCE.matchesDungeonFloor(dungeonFloorRole) && !INSTANCE.canHandleDungeonFloorAlt(dungeonFloorRole);
    }

    public static final boolean canHandleDungeonFloorSecondary(DungeonFloorRole dungeonFloorRole) {
        return INSTANCE.matchesDungeonFloor(dungeonFloorRole) && INSTANCE.resolveDungeonFloor() == dungeonFloorRole && (dungeonFloorRole != DungeonFloorRole.I4 || !INSTANCE.getMelody() || DungeonSolversModule.INSTANCE.isActive());
    }


    public static final boolean shouldLeapReady() {
        return !INSTANCE.getEnabled();
    }

    private void updateDungeonFloor(DungeonFloorRole dungeonFloorRole) {
        SpiritLeapFeature.applyWithDefaults(SpiritLeapFeature.INSTANCE, (String) ((TextSetting) MapsKt.getValue(entries, dungeonFloorRole)).getValue(), "automatic: " + dungeonFloorRole.getText(), false, ((kotlin.jvm.functions.Function0) () -> AutoLeapFeature.canHandleDungeonFloorFallback(dungeonFloorRole)), 4, null);
    }

    public final String getText() {
        return text;
    }


    @Subscribe(priority = 100)
    private void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
        boolean flag = false;
        if (!startAttack.isCancelled() && this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive() && MinecraftAccessor.getInstance().gui.screen() == null) {
            String str;
            Object iterable;
            label135: {
                iterable = SpiritLeapFeature.INSTANCE.getItems();
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    ItemStack mainHandItem = player.getMainHandItem();
                    if (mainHandItem != null) {
                        str = SkyBlockItemUtils.resolveText(mainHandItem);
                        break label135;
                    }
                }
                str = null;
            }
            if (CollectionsKt.contains(((Iterable) iterable), str)) {
                startAttack.cancel();
                long val = SpiritLeapFeature.INSTANCE.computeTimestamp();
                if (timestamp == Long.MIN_VALUE || val - timestamp >= 250L) {
                    timestamp = val;
                    DungeonFloorRole dungeonFloorRole = this.resolveDungeonFloor();
                    if (dungeonFloorRole == null) {
                        this.updateLeftClick("no leap context at your current position");
                    } else {
                        DungeonFloorRole dungeonFloorRole2 = dungeonFloorRole;
                        if (!this.matchesDungeonFloor(dungeonFloorRole2)) {
                            this.updateLeftClick(dungeonFloorRole2.getText() + " is not enabled");
                        } else if (dungeonFloorRole2 == DungeonFloorRole.DOOR && this.getAfterBlood() && active) {
                            this.updateLeftClick("door-opener leaps are disabled after Blood opens");
                        } else {
                            boolean matched = dungeonFloorRole2 == DungeonFloorRole.DOOR;
                            String text2;
                            switch(dungeonFloorRole2) {
                                case DOOR:
                                    text2 = text;
                                    if (text == null) {
                                        text2 = "";
                                    }
                                    break;
                                case I4:
                                    if (this.getMelody() && !DungeonSolversModule.INSTANCE.isActive()) {
                                        this.updateLeftClick("the Melody override requires Dungeon Solvers");
                                        return;
                                    }
                                    Object melodyPlayer;
                                    if (!this.getMelody()) {
                                        melodyPlayer = null;
                                    } else {
                                        List items = TerminalHudFeature.INSTANCE.getItems();
                                        ListIterator listIterator = items.listIterator(items.size());
                                        while (true) {
                                            if (!listIterator.hasPrevious()) {
                                                iterable = null;
                                                break;
                                            }
                                            Object obj;
                                            label113: {
                                                obj = listIterator.previous();
                                                MelodyPlayer melodyPlayer2 = (MelodyPlayer) obj;
                                                if (melodyPlayer2.getExpiresAt() > val) {
                                                    String[] strs = new String[] { "3/3", "4/4", "100%" };
                                                    if (!SetsKt.setOf(strs).contains(melodyPlayer2.getProgress()) && SpiritLeapTargetSelector.INSTANCE.resolveItems(SpiritLeapFeature.INSTANCE.getItemsAlt(), melodyPlayer2.getName(), true).size() == 1) {
                                                        flag = true;
                                                        break label113;
                                                    }
                                                }
                                                flag = false;
                                            }
                                            if (flag) {
                                                iterable = obj;
                                                break;
                                            }
                                        }
                                        melodyPlayer = (iterable);
                                    }
                                    MelodyPlayer melodyPlayer3 = ((MelodyPlayer) melodyPlayer);
                                    matched = melodyPlayer3 != null;
                                    if (melodyPlayer3 != null) {
                                        text2 = melodyPlayer3.getName();
                                        if (text2 != null) {
                                            break;
                                        }
                                    }
                                    text2 = (String) ((TextSetting) MapsKt.getValue(entries, dungeonFloorRole2)).getValue();
                                    break;
                                default:
                                    text2 = (String) ((TextSetting) MapsKt.getValue(entries, dungeonFloorRole2)).getValue();
                            }
                            String text3 = text2;
                            SpiritLeapFeature.INSTANCE.matchesText(text3, "left click: " + dungeonFloorRole2.getText(), matched, ((kotlin.jvm.functions.Function0) () -> AutoLeapFeature.canHandleDungeonFloorSecondary(dungeonFloorRole2)));
                        }
                    }
                }
            }
        }
    }



    private boolean getAutoP5() {
        return (Boolean) autoP5Delegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            if (!DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
                if (Objects.equals(str, "The BLOOD DOOR has been opened!")) {
                    active = true;
                }
                MatchResult match = PATTERN.matchEntire(str);
                if (match != null) {
                    MatchResult match2 = match;
                    text = (String) match2.getGroupValues().get(1);
                    if (StringsKt.equals((String) match2.getGroupValues().get(2), "Blood", true)) {
                        active = true;
                    }
                }
            }
            if (DungeonListener.INSTANCE.isListenerReadySecondary()) {
                Integer altUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
                int idx = 4;
                if (altUi != null && altUi == idx && Objects.equals(str, "[BOSS] Necron: ARGH!")) {
                    idx = count++;
                    int index = count;
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    Double value = player != null ? player.getY() : null;
                    boolean autoP5 = this.getAutoP5();
                    Double value2 = value;
                    int index2 = index;
                    NebulaChatLogger.logText("SpiritLeap", "Necron ARGH=" + index2 + " y=" + value2 + " entryEnabled=" + autoP5);
                    if (count == 2 && this.getAutoP5() && !secondaryActive) {
                        LocalPlayer player2 = MinecraftAccessor.getPlayer();
                        boolean flag;
                        if (player2 != null) {
                            double y = player2.getY();
                            flag = CorruptedRelicTracker.INSTANCE.canHandleAmount(y);
                        } else {
                            flag = false;
                        }
                        if (flag) {
                            secondaryActive = true;
                            this.updateDungeonFloor(DungeonFloorRole.P5);
                        }
                    }
                    return;
                }
            }
        }
    }

    public final boolean matchesDungeonFloor(DungeonFloorRole dungeonFloorRole) {
        return this.getEnabled() && ArraysKt.contains(this.getContexts(), dungeonFloorRole.ordinal());
    }

    private boolean canHandleDungeonFloorAlt(DungeonFloorRole dungeonFloorRole) {
        return switch(dungeonFloorRole) {
            case P5 ->
                this.getAutoP5();
            case RELIC ->
                this.getAutoRelic();
            default ->
                false;
        };
    }

    private boolean getAutoRelic() {
        return (Boolean) autoRelicDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public static final boolean canHandleDungeonFloorFallback(DungeonFloorRole dungeonFloorRole) {
        return INSTANCE.canHandleDungeonFloorAlt(dungeonFloorRole) && DungeonListener.INSTANCE.isListenerReadySecondary() && !DungeonListener.INSTANCE.isListenerReady();
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (DungeonListener.INSTANCE.isHealth() && this.getAutoRelic() && !altActive) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                if (M7RelicHelperFeature.INSTANCE.resolveRed(player2.getInventory().getItem(8)) != null && CorruptedRelicTracker.INSTANCE.canHandleAmountSecondary(player2.getY())) {
                    altActive = true;
                    this.updateDungeonFloor(DungeonFloorRole.RELIC);
                }
            }
        }
    }

    public static final boolean shouldLeapReadySecondary() {
        return !INSTANCE.matchesDungeonFloor(DungeonFloorRole.DOOR);
    }


    private boolean getMelody() {
        return (Boolean) melodyDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public final boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.updateTimestamp();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return autoLeapCategory;
    }











    public static final boolean shouldLeapReadyAlt() {
        return !INSTANCE.matchesDungeonFloor(DungeonFloorRole.I4);
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(AutoLeapFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(AutoLeapFeature.class, "contexts", "getContexts()[I", 0), new PropertyReference1Impl(AutoLeapFeature.class, "autoP5", "getAutoP5()Z", 0), new PropertyReference1Impl(AutoLeapFeature.class, "autoRelic", "getAutoRelic()Z", 0), new PropertyReference1Impl(AutoLeapFeature.class, "afterBlood", "getAfterBlood()Z", 0), new PropertyReference1Impl(AutoLeapFeature.class, "melody", "getMelody()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        FeatureBase featureBase = INSTANCE;
        int[] idxs = new int[0];
        Iterable entries2 = DungeonFloorRole.getEntries();
        Object obj = null;
        String str = "Left Click Contexts";
        int[] idxs2 = idxs;
        FeatureBase featureBase2 = featureBase;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries2, 10));
        for (Object item : entries2) {
            DungeonFloorRole dungeonFloorRole = (DungeonFloorRole) item;
            list.add(dungeonFloorRole.getText());
        }
        List list2 = (List) list;
        Collection collection = list2;
        contextsDelegate = FeatureBase.multiSelectorSettingWithDefaults(featureBase2, idxs2, str, (String) obj, (String[]) collection.toArray(new String[0]), null, ((kotlin.jvm.functions.Function0) AutoLeapFeature::shouldLeapReady), null, 84, null);
        autoP5Delegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Automatic P5 Entry Leap", "Leap once at the M7 P5 entry cue while you are still in P4.", null, null, 24, null);
        autoRelicDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Automatic Relic Pickup Leap", "Leap once after picking up a relic in M7 P5.", null, null, 24, null);
        Iterable entries3 = DungeonFloorRole.getEntries();
        list = new ArrayList();
        for (Object item2 : entries3) {
            DungeonFloorRole dungeonFloorRole2 = (DungeonFloorRole) item2;
            if (dungeonFloorRole2 != DungeonFloorRole.DOOR) {
                list.add(item2);
            }
        }
        Iterable iterable = (List) list;
        LinkedHashMap map = new LinkedHashMap(RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(iterable, 10)), 16));
        Map map2 = map;
        for (Object item3 : iterable) {
            DungeonFloorRole dungeonFloorRole3 = (DungeonFloorRole) item3;
            String str2 = dungeonFloorRole3 != DungeonFloorRole.P5 && dungeonFloorRole3 != DungeonFloorRole.RELIC ? "" : "Healer";
            TextSetting textSetting = FeatureBase.textSettingWithDefaults(INSTANCE, str2, dungeonFloorRole3.getText() + " Target", "Exact player name or dungeon class. Shared by left-click and automatic leaps. Empty means no leap.", 0, ((kotlin.jvm.functions.Function0) () -> AutoLeapFeature.canHandleDungeonFloor(dungeonFloorRole3)), null, 40, null);
            map2.put(item3, textSetting);
        }
        entries = map2;
        afterBloodDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Disable Door Leap After Blood", null, ((kotlin.jvm.functions.Function0) AutoLeapFeature::shouldLeapReadySecondary), null, 20, null);
        melodyDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "I4 Melody Target", "Prefer the most recent living teammate reporting an unfinished Melody.", ((kotlin.jvm.functions.Function0) AutoLeapFeature::shouldLeapReadyAlt), null, 16, null);
        timestamp = Long.MIN_VALUE;
        PATTERN = new Regex("^(?:\\[[^]]+] )?(\\w{1,16}) opened a (WITHER|Blood) door!$", RegexOption.IGNORE_CASE);
    }

    private void updateTimestamp() {
        timestamp = Long.MIN_VALUE;
        text = null;
        active = false;
        count = 0;
        secondaryActive = false;
        altActive = false;
    }

    public final boolean isActive() {
        return active;
    }

    private boolean getAfterBlood() {
        return (Boolean) afterBloodDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    private DungeonFloorRole resolveDungeonFloor() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = player;
            if (!DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
                return DungeonFloorRole.DOOR;
            } else {
                Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
                byte sizeDp = 7;
                if (secondaryUi != null && secondaryUi == sizeDp) {
                    double x = player2.getX();
                    double y = player2.getY();
                    double z = player2.getZ();
                    Integer altUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
                    return AutoLeapFeature.FloorPhaseClassifier.INSTANCE.resolveDungeonFloor(x, y, z, altUi != null ? altUi : 0, Objects.equals(DungeonBossPhaseTracker.INSTANCE.getText(), "M7"), DungeonBossPhaseTracker.INSTANCE.getFallbackUi().getNumber());
                } else {
                    return null;
                }
            }
        }
    }

    private int[] getContexts() {
        return (int[]) contextsDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private void updateLeftClick(String str) {
        SpiritLeapFeature.INSTANCE.shouldSpiritLeap("left click", str);
    }

    @Subscribe
    private void onContinueAttack(ClickInteractionEvent.ContinueAttack continueAttack) {
        if (this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive()) {
            String str;
            Iterable iterable;
            label22: {
                iterable = SpiritLeapFeature.INSTANCE.getItems();
                LocalPlayer player = MinecraftAccessor.getPlayer();
                if (player != null) {
                    ItemStack mainHandItem = player.getMainHandItem();
                    if (mainHandItem != null) {
                        str = SkyBlockItemUtils.resolveText(mainHandItem);
                        break label22;
                    }
                }
                str = null;
            }
            if (CollectionsKt.contains(iterable, str)) {
                continueAttack.cancel();
            }
        }
    }


    

   public final static class FloorPhaseClassifier {
      public static final AutoLeapFeature.FloorPhaseClassifier INSTANCE = new AutoLeapFeature.FloorPhaseClassifier();

      public final int resolveCount(double doubleVal) {
         return !(Math.abs(doubleVal) <= Double.MAX_VALUE) ? 0 : (doubleVal > 210.0 ? 1 : (doubleVal > 155.0 ? 2 : (doubleVal > 100.0 ? 3 : (doubleVal > 45.0 ? 4 : 5))));
      }

      public final DungeonFloorRole resolveDungeonFloor(double doubleVal, double doubleVal2, double doubleVal3, int idx, boolean flag, int offset) {
         int index = this.resolveCount(doubleVal2);
         DungeonFloorRole dungeonFloorRole;
         if (index == 3 && ((1 <= idx) && (idx < 3))) {
            dungeonFloorRole = DungeonFloorRole.PREDEV;
         } else if (index == 5 && flag) {
            dungeonFloorRole = DungeonFloorRole.RELIC;
         } else if (index == 1) {
            dungeonFloorRole = DungeonFloorRole.P1;
         } else if (index == 2 && matchesAmount(doubleVal, doubleVal2, doubleVal3, 24.0, 170.0, 4.0, 41.0, 172.0, 21.0)) {
            dungeonFloorRole = DungeonFloorRole.GREEN;
         } else if (index == 2 && matchesAmount(doubleVal, doubleVal2, doubleVal3, 24.0, 170.0, 86.0, 41.0, 172.0, 103.0)) {
            dungeonFloorRole = DungeonFloorRole.YELLOW;
         } else if (index == 2 && matchesAmount(doubleVal, doubleVal2, doubleVal3, 95.0, 165.0, 86.0, 123.0, 172.0, 103.0)) {
            dungeonFloorRole = DungeonFloorRole.PURPLE;
         } else if (index == 2 && idx == 2 && matchesAmount(doubleVal, doubleVal2, doubleVal3, 52.0, 169.0, 63.0, 59.0, 171.0, 70.0)) {
            dungeonFloorRole = DungeonFloorRole.PY_HEALER;
         } else if (index == 2) {
            dungeonFloorRole = DungeonFloorRole.STORM;
         } else if (index == 4 && matchesAmount(doubleVal, doubleVal2, doubleVal3, 47.0, 64.0, 69.0, 62.0, 75.0, 84.0)) {
            dungeonFloorRole = flag ? DungeonFloorRole.P5 : null;
         } else if (index == 4) {
            dungeonFloorRole = DungeonFloorRole.MIDDLE;
         } else if (index == 3 && matchesAmount(doubleVal, doubleVal2, doubleVal3, 62.0, 127.0, 34.0, 65.0, 130.0, 37.0)) {
            dungeonFloorRole = DungeonFloorRole.I4;
         } else if (index == 3 && idx == 3) {
            switch (offset) {
               case 1:
                  dungeonFloorRole = DungeonFloorRole.S1;
                  break;
               case 2:
                  dungeonFloorRole = DungeonFloorRole.S2;
                  break;
               case 3:
                  dungeonFloorRole = DungeonFloorRole.S3;
                  break;
               case 4:
                  dungeonFloorRole = DungeonFloorRole.S4;
                  break;
               default:
                  dungeonFloorRole = null;
            }
         } else {
            dungeonFloorRole = null;
         }

         return dungeonFloorRole;
      }

      private static final boolean matchesAmount(
         double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4, double doubleVal5, double doubleVal6, double doubleVal7, double doubleVal8, double doubleVal9
      ) {
         return RangesKt.rangeUntil(doubleVal4, doubleVal7).contains(doubleVal)
            && RangesKt.rangeUntil(doubleVal5, doubleVal8).contains(doubleVal2)
            && RangesKt.rangeUntil(doubleVal6, doubleVal9).contains(doubleVal3);
      }
   }

    public static enum DungeonFloorRole {
       DOOR("Door Opener"),
       P1("P1"),
       PREDEV("Predev"),
       GREEN("Green Pad"),
       YELLOW("Yellow Pad"),
       PURPLE("Purple Pad"),
       PY_HEALER("PY Healer"),
       STORM("Storm Death"),
       I4("I4"),
       S1("P3 Section 1"),
       S2("P3 Section 2"),
       S3("P3 Section 3"),
       S4("P3 Section 4"),
       MIDDLE("Middle"),
       P5("P5 Entry"),
       RELIC("Relic");

       public final String text;
       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

       public static EnumEntries getEntries() {
          return ENTRIES;
       }

       private DungeonFloorRole(String text2) {
          this.text = text2;
       }

       public final String getText() {
          return this.text;
       }

    }
}
