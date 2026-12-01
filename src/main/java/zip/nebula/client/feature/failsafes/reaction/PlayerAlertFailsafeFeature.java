package zip.nebula.client.feature.failsafes.reaction;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.detector.FailsafeDetector;
public final class PlayerAlertFailsafeFeature implements FailsafeDetector, FeatureBase {

    public static final PlayerAlertFailsafeFeature INSTANCE = new PlayerAlertFailsafeFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final String PLAYER_ALERT_LABEL = "Player Alert";

    public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null);

    public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enabled", null, null, null, 28, null);

    public static final StringListSetting playersSetting = FeatureBase.listSettingWithDefaults(INSTANCE, CollectionsKt.emptyList(), "Players", "IGNs that trigger the failsafe when they are in your lobby", 0, 16, ((kotlin.jvm.functions.Function0) PlayerAlertFailsafeFeature::shouldFailsafeReadySecondary), null, 72, null);

    public static final DropdownSetting actionDelegate;

    public static final Regex MATCH_PATTERN = new Regex("^\\[\\d+\\] (?:\\[[^\\]]*\\] )?([A-Za-z0-9_]{1,16})(?![A-Za-z0-9_])");

    public static final Set trackedSet = new LinkedHashSet();

    private List getPlayers() {
        return (List) playersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    @Subscribe
    private void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
        String str = null;
        if (tabListUpdateEvent.isState() && MacroLifecycleManager.INSTANCE.getActiveMacro() != null && !MacroLifecycleManager.INSTANCE.getActiveMacro().isPausedOrTravelling() && this.getEnabled()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                Iterable players = this.getPlayers();
                Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(players, 10));
                for (Object item : players) {
                    String text = (String) item;
                    list.add(StringsKt.trim(text).toString().toLowerCase(Locale.ROOT));
                }
                players = (List) list;
                list = new ArrayList();
                for (Object item2 : players) {
                    String text2 = (String) item2;
                    if (text2.length() > 0) {
                        list.add(item2);
                    }
                }
                Set set = CollectionsKt.toSet((List) list);
                if (!set.isEmpty()) {
                    Iterable strippedLines = TabListManager.INSTANCE.getStrippedLines();
                    Collection list2 = new ArrayList();
                    for (Object item3 : strippedLines) {
                        label114: {
                            String text3 = (String) item3;
                            MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, StringsKt.trim(text3).toString());
                            if (match != null) {
                                List groups = match.getGroupValues();
                                if (groups != null) {
                                    str = (String) groups.get(1);
                                    break label114;
                                }
                            }
                            str = null;
                        }
                        if (str != null) {
                            String text4 = str;
                            list2.add(text4);
                        }
                    }
                    Iterable iterable = (List) list2;
                    Collection list3 = new ArrayList();
                    for (Object item4 : iterable) {
                        String text5 = (String) item4;
                        if (set.contains(text5.toLowerCase(Locale.ROOT)) && !trackedSet.contains(text5.toLowerCase(Locale.ROOT)) && !MobHeadTextureUtil.matchesPlayerPrimary(player2, text5)) {
                            list3.add(item4);
                        }
                    }
                    Iterable iterable2 = (List) list3;
                    HashSet set2 = new HashSet();
                    ArrayList list4 = new ArrayList();
                    for (Object item5 : iterable2) {
                        String text6 = (String) item5;
                        String text7 = text6.toLowerCase(Locale.ROOT);
                        if (set2.add(text7)) {
                            list4.add(item5);
                        }
                    }
                    List list5 = list4;
                    if (!list5.isEmpty()) {
                        Collection collection = trackedSet;
                        Iterable iterable3 = list5;
                        Collection list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));
                        for (Object item6 : iterable3) {
                            String text8 = (String) item6;
                            list6.add(text8.toLowerCase(Locale.ROOT));
                        }
                        Iterable iterable4 = (List) list6;
                        CollectionsKt.addAll(collection, iterable4);
                        NebulaChatLogger.processTextPrimary(this.getFailsafeName(), KotlinStringUtils.joinToString(list5, ", ") + " in your lobby!");
                        this.triggerFailsafe(MapsKt.mapOf(TuplesKt.to("players", list5)));
                    }
                }
            }
        }
    }

    @Override
    public String getFailsafeName() {
        return PLAYER_ALERT_LABEL;
    }




    @Override
    public void triggerFailsafe(Object obj) {
        FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 0, obj);
        if (this.getAction() == 1) {
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            SkyblockMacroBase skyblockMacroBase = activeMacro instanceof SkyblockMacroBase ? (SkyblockMacroBase) activeMacro : null;
            if (skyblockMacroBase != null && skyblockMacroBase.canReturnBack()) {
                SkyblockMacroBase.swapLobbyWithDefaults(skyblockMacroBase, null, null, null, 7, null);
            } else {
                NebulaChatLogger.processTextPrimary(this.getFailsafeName(), "This macro can't swap lobby, only notifying.");
            }
        }
    }



    @Override
    public void resetDetector() {
        trackedSet.clear();
    }

    @Override
    public boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final boolean shouldFailsafeReady() {
        return !INSTANCE.getEnabled();
    }


    @Override
    public SettingCategory getSettingCategory() {
        return failsafeSetting;
    }











    public static final boolean shouldFailsafeReadySecondary() {
        return !INSTANCE.getEnabled();
    }


    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(PlayerAlertFailsafeFeature.class, "enabled", "getEnabled()Z", 0), new PropertyReference1Impl(PlayerAlertFailsafeFeature.class, "players", "getPlayers()Ljava/util/List;", 0), new PropertyReference1Impl(PlayerAlertFailsafeFeature.class, "action", "getAction()I", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        FeatureBase featureBase = INSTANCE;
        String[] strs = new String[] { "Notify", "Swap Lobby" };
        actionDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Action", "What to do when one of the players is in your lobby", strs, ((kotlin.jvm.functions.Function0) PlayerAlertFailsafeFeature::shouldFailsafeReady), null, 32, null);
    }

    private int getAction() {
        return ((Number) actionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        trackedSet.clear();
    }

}
