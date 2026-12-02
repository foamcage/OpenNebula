package zip.nebula.client.feature.economy;

import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.text.TextStyle;
import androidx.compose.ui.text.font.FontWeight;
import androidx.compose.ui.text.style.TextOverflow;
import androidx.compose.ui.unit.TextUnitKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.assets.IconSource;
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
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.MuseumModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import zip.nebula.client.ui.theme.ThemeColors;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.economy.auction.AuctionBuyerTask;
import zip.nebula.client.feature.economy.auction.AuctionListingSummary;
import zip.nebula.client.feature.economy.auction.AuctionSettings;
import zip.nebula.client.feature.economy.auction.AuctionValidatorTask;
import zip.nebula.client.feature.economy.tracker.MuseumDonationEntry;
import zip.nebula.client.feature.economy.tracker.MuseumProgressSnapshot;
public final class MuseumMacroFeature extends SkyblockMacroBase implements FeatureBase {

    public static final MuseumMacroFeature INSTANCE = new MuseumMacroFeature();

    public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[] { new PropertyReference1Impl(MuseumMacroFeature.class, "donateMax", "getDonateMax()Z", 0), new PropertyReference1Impl(MuseumMacroFeature.class, "maxPrice", "getMaxPrice()Ljava/lang/Number;", 0), new PropertyReference1Impl(MuseumMacroFeature.class, "overpayAmount", "getOverpayAmount()Ljava/lang/Number;", 0), new PropertyReference1Impl(MuseumMacroFeature.class, "maxSpend", "getMaxSpend()Ljava/lang/Number;", 0), new PropertyReference1Impl(MuseumMacroFeature.class, "showHud", "getShowHud()Z", 0), new PropertyReference1Impl(MuseumMacroFeature.class, "selectedCategories", "getSelectedCategories()[I", 0) };

    public static final SettingCategory museumMacroCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Museum Macro", null, 2, null);

    public static final MacroTravelSettings macroTravel = new MacroTravelSettings(INSTANCE);

    public static final NamedSettingOption defaultValue = new IslandRoute("Default", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.emptyList());

    public static final AreaRequirement context = AreaRequirement.COMPANION.ofIsland(SkyBlockProfileTracker.Stage.HUB);

    public static final KeybindSetting toggleMuseumMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Museum Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> MuseumMacroFeature.onEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final ToggleSetting donateMaxSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Donate Highest Tier", "Only donate the highest tier item.", null, null, 24, null);

    public static final SliderSetting maxPriceSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 10000000, "Max Price", "The maximum price to buy items.", 1000000, 1000000000, -6, null, null, null, 448, null);

    public static final SliderSetting overpayAmountSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 1000000, "Overpay Amount", "The amount that can be overpaid compared to lbin.", 0, 100000000, -6, null, null, null, 448, null);

    public static final SliderSetting maxSpendSetting = FeatureBase.numberSettingWithDefaults(INSTANCE, 100000000, "Max Total Spend", "Stops once this much has been spent on items this session.", 1000000, 2000000000, -6, null, null, null, 448, null);

    public static final ToggleSetting showHudSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), true, "Show Stats HUD", null, null, null, 28, null);

    public static final List museumStats = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Museum Stats", null, ((kotlin.jvm.functions.Function0) MuseumMacroFeature::isReady), null, MuseumMacroFeature.MuseumHudComposables.INSTANCE.getFunction(), 10, null));

    public static final Regex MUSEUM_PATTERN = new Regex("^(?:\\((\\d+)/(\\d+)\\) )?Museum \u279c ");

    public static final Regex MATCH_PATTERN = new Regex("^You purchased .+? for ([0-9,]+) coins!?$");

    public static final Regex MATCH_PATTERN_PRIMARY = new Regex("^You donated .+ Museum! \\+([0-9,]+) SkyBlock XP");

    public static final Regex SKYBLOCK_PATTERN = new Regex("^- (.+) \\+[0-9,]+ SkyBlock XP$");

    public static final MacroStatsTracker.NamedEntry coinsSpent = INSTANCE.getSessionStats().getText("Coins Spent");

    public static final MacroStatsTracker.NamedEntry xPGained = INSTANCE.getSessionStats().getText("XP Gained");

    public static final MacroStatsTracker.NamedEntry itemsDonated = INSTANCE.getSessionStats().getText("Items Donated");

    public static final Vec3 VEC = new Vec3(32.0, 72.0, 11.0);

    public static final Vec3 VEC_PRIMARY = new Vec3(34.5, 74.0, 11.5);

    public static CooldownTimer contextPrimary = new CooldownTimer(DurationKt.toDuration(723, DurationUnit.MILLISECONDS));

    public static MuseumMacroFeature.OpeningMuseumOption currentOpeningMuseumOption = MuseumMacroFeature.OpeningMuseumOption.OPENING_MUSEUM;

    public static final String[] labelArray;

    public static final OrderableMultiSelectSetting selectedCategoriesDelegate;

    public static int tickCounter = -1;

    public static final Set itemSet = new LinkedHashSet();

    public static final List items = new ArrayList();

    public static MuseumDonationEntry museumDonationEntry;

    public static int tickCounterPrimary = -1;

    public static String label;

    public static final Set itemSetPrimary = new LinkedHashSet();

    public static boolean enabled;

    public static int tickCounterSecondary;

    public final void updateState() {
        String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (textAlt == null) {
            NebulaChatLogger.processTextPrimary("Not in a container?");
        } else {
            String str = textAlt;
            if (StringsKt.equals(str, "Your Museum", true)) {
                this.updateStateExtra();
            } else if (MUSEUM_PATTERN.containsMatchIn(str)) {
                this.updateStateFallback();
            }
        }
    }

    private void updateStatePrimary() {
        if (WorldUtils.distanceFromCorner(MinecraftAccessor.getPlayer().blockPosition(), VEC) > 3.0) {
            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                NebulaChatLogger.logText(this.getMacroName(), "Moving to Eleanor NPC");
                PathfindingEngine.handlePathfindingEngineExtra(PathfindingEngine.INSTANCE, SpatialTargetFactory.fromVec3(VEC), this.getTravelConfig(), new PathfindingEngine.Settings(new Vec3(34.0, 73.0, 11.0)), null, 8, null);
            }
        } else {
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            if (!RotationController.INSTANCE.isRunning()) {
                RemotePlayer remotePlayer = this.getRemotePlayer();
                RotationTarget rotationTarget;
                if (remotePlayer != null) {
                    rotationTarget = new EntityAim(remotePlayer, 0.85);
                } else {
                    rotationTarget = new PositionAim(VEC_PRIMARY);
                }
                RotationTarget rotationTarget2 = rotationTarget;
                RotationController.invokeWithDefaults(RotationController.INSTANCE, rotationTarget2, new AimSettings(0.0, true, false, null, null, ((Runnable) () -> MuseumMacroFeature.processRemotePlayer(remotePlayer)), 25, null), false, 4, null);
                contextPrimary.reset();
            }
        }
    }

    public final int getCount() {
        return itemSet.size();
    }

    private Number getMaxPrice() {
        return (Number) maxPriceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    public static final AuctionSettings computeAuctionSettings(Function1 callback) {
        return new AuctionSettings(INSTANCE.getMaxPrice().doubleValue(), 0L, callback, ((kotlin.jvm.functions.Function1) str -> MuseumMacroFeature.resolveServerRestart((java.lang.String) str)));
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return context;
    }

    public final MacroStatsTracker.NamedEntry getItemsDonated() {
        return itemsDonated;
    }

    public final int getCountPrimary() {
        return items.size() + (museumDonationEntry != null ? 1 : 0);
    }


    // $VF: Could not properly define all variable types!
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public final String getLabel() {
        return switch(currentOpeningMuseumOption) {
            case OPENING_MUSEUM ->
                "Opening Museum";
            case SWEEPING ->
                {
                    if (tickCounter >= 0) {
                        String orNull = (String) ArraysKt.getOrNull(labelArray, tickCounter);
                        if (orNull == null) {
                            orNull = "...";
                        }
                        yield "Sweeping " + orNull;
                    } else {
                        yield "Sweeping";
                    }
                }
            case CALCULATING ->
                "Calculating Prices";
            case BUYING ->
                {
                    if (museumDonationEntry != null) {
                        MuseumDonationEntry museumDonationEntry2 = museumDonationEntry;
                        yield "Buying " + museumDonationEntry2.getLabel();
                    }
                    yield "Buying";
                }
            case DONATING ->
                "Donating";
            default ->
                throw new NoWhenBranchMatchedException();
        };
    }

    public static final Unit onMuseumProgressSnapshot(MuseumProgressSnapshot museumProgressSnapshot) {
        if (currentOpeningMuseumOption != MuseumMacroFeature.OpeningMuseumOption.CALCULATING || INSTANCE.isPaused()) {
            return Unit.INSTANCE;
        } else if (museumProgressSnapshot == null) {
            NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to load museum data! Restart the client and try again.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
            return Unit.INSTANCE;
        } else if (museumProgressSnapshot.getItems().isEmpty()) {
            NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Nothing left to donate within your limits.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
            return Unit.INSTANCE;
        } else {
            Iterable items2 = museumProgressSnapshot.getItems();
            int idx = 0;
            for (Object item : items2) {
                MuseumDonationEntry museumDonationEntry2 = (MuseumDonationEntry) item;
                int count = museumDonationEntry2.getItemsPrimary().size();
                idx += count;
            }
            String macroName2 = INSTANCE.getMacroName();
            String str = "Donating " + museumProgressSnapshot.getItems().size() + " items for %,d coins (+%,d SkyBlock XP)";
            Object[] objs = new Object[2];
            Iterable items3 = museumProgressSnapshot.getItems();
            byte sizeDp = 0;
            String text = macroName2;
            long val = 0L;
            for (Object item2 : items3) {
                MuseumDonationEntry museumDonationEntry3 = (MuseumDonationEntry) item2;
                long timestamp = museumDonationEntry3.getTimestamp();
                val += timestamp;
            }
            objs[sizeDp] = val;
            items3 = museumProgressSnapshot.getItems();
            sizeDp = 1;
            int index = 0;
            for (Object item3 : items3) {
                MuseumDonationEntry museumDonationEntry4 = (MuseumDonationEntry) item3;
                int count2 = museumDonationEntry4.getCount();
                index += count2;
            }
            objs[sizeDp] = index;
            NebulaChatLogger.processTextAlternate(text, String.format(str, objs) + (idx > 0 ? ", crediting " + idx + " more along the way." : "."));
            if (!museumProgressSnapshot.getLookupMap().isEmpty()) {
                NebulaChatLogger.processTextPrimary(INSTANCE.getMacroName(), "Skipped: " + KotlinStdlib.joinToString(museumProgressSnapshot.getLookupMap().entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> MuseumMacroFeature.resolveTextForEntry((java.util.Map.Entry) entry)), 31));
            }
            items.clear();
            items.addAll(museumProgressSnapshot.getItems());
            contextPrimary.reset();
            INSTANCE.applyOpeningMuseumOption(MuseumMacroFeature.OpeningMuseumOption.BUYING);
            INSTANCE.runNativeAction();
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            return Unit.INSTANCE;
        }
    }


    @Override
    public void onDisable() {
        this.resetState();
    }



    public final void applyOpeningMuseumOption(MuseumMacroFeature.OpeningMuseumOption openingMuseumOption) {
        NebulaChatLogger.logText(this.getMacroName(), currentOpeningMuseumOption + " -> " + openingMuseumOption);
        currentOpeningMuseumOption = openingMuseumOption;
    }

    private boolean getDonateMax() {
        return (Boolean) donateMaxSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public final MacroStatsTracker.NamedEntry getCoinsSpent() {
        return coinsSpent;
    }

    private RemotePlayer getRemotePlayer() {
        ClientLevel level = MinecraftAccessor.getLevel();
        if (level != null) {
            List list = level.players();
            if (list != null) {
                Iterable iterable = list;
                Collection list2 = new ArrayList();
                for (Object item : iterable) {
                    if (item instanceof RemotePlayer) {
                        list2.add(item);
                    }
                }
                Iterable iterable2 = (List) list2;
                Collection list3 = new ArrayList();
                for (Object item2 : iterable2) {
                    RemotePlayer remotePlayer = (RemotePlayer) item2;
                    if (MobHeadTextureUtil.matchesPlayerSecondary(remotePlayer) && remotePlayer.getEyePosition().distanceTo(VEC_PRIMARY) < 1.5) {
                        list3.add(item2);
                    }
                }
                Iterable iterable3 = (List) list3;
                Iterator it = iterable3.iterator();
                Object obj;
                if (!it.hasNext()) {
                    obj = null;
                } else {
                    Object item3 = it.next();
                    if (!it.hasNext()) {
                        obj = item3;
                    } else {
                        RemotePlayer remotePlayer2 = (RemotePlayer) item3;
                        double distance = remotePlayer2.getEyePosition().distanceTo(VEC_PRIMARY);
                        do {
                            Object item4 = it.next();
                            RemotePlayer remotePlayer3 = (RemotePlayer) item4;
                            double distance2 = remotePlayer3.getEyePosition().distanceTo(VEC_PRIMARY);
                            if (Double.compare(distance, distance2) > 0) {
                                item3 = item4;
                                distance = distance2;
                            }
                        } while (it.hasNext());
                        obj = item3;
                    }
                }
                return (RemotePlayer) obj;
            }
        }
        return null;
    }

    public static final Unit onLabel(String str) {
        int idx = tickCounterPrimary;
        tickCounterPrimary = idx + 1;
        if (str.length() > 0) {
            label = str;
        }
        String label2 = AuctionBuyerTask.INSTANCE.getLabel();
        String text = label2.length() > 0 ? label2 : null;
        if (text != null) {
            label2 = text;
            Set set = itemSetPrimary;
            set.add(label2);
        }
        return Unit.INSTANCE;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return toggleMuseumMacroSetting;
    }

    @Override
    public boolean onEnable() {
        if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            NebulaChatLogger.processTextPrimary("Booster Cookie is required!");
            return false;
        } else {
            NebulaChatLogger.processTextPrimary(this.getMacroName(), "Museum Macro is experimental and may not work as expected.");
            return true;
        }
    }

    public final int getTickCounterPrimary() {
        return tickCounterPrimary;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return defaultValue;
    }


    private Number getOverpayAmount() {
        return (Number) overpayAmountSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Override
    public void onSchedulerBreakStart() {
        NebulaChatLogger.processTextSecondary("Why do you need a break from museum macro?!");
    }

    public final void updateStateSecondary() {
        if (MinecraftAccessor.getInstance().gui.screen() != null) {
            String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            if (KotlinReflectBridge.StringsKt_equals$default(textAlt != null ? NebulaRuntime.parseTextSecondary(textAlt) : null, "Your Museum", false, 2, null)) {
                NebulaChatLogger.logText("Moving to sweep.");
                this.applyOpeningMuseumOption(MuseumMacroFeature.OpeningMuseumOption.SWEEPING);
                return;
            }
        }
        this.updateStatePrimary();
    }

    @Override
    public SettingCategory getSettingCategory() {
        return museumMacroCategory;
    }




    public static final boolean matchesLabel(String str, MuseumDonationEntry museumDonationEntry2) {
        return StringsKt.equals(museumDonationEntry2.getLabel(), str, true);
    }




    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
            switch(currentOpeningMuseumOption) {
                case OPENING_MUSEUM:
                    this.updateStateSecondary();
                    break;
                case SWEEPING:
                    this.updateState();
                    break;
                case CALCULATING:
                    this.updateStateAlt();
                    break;
                case BUYING:
                    this.updateStateActive();
                    break;
                case DONATING:
                    this.updateStateNext();
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }





    @Override
    public List getFeatureSettings() {
        return museumStats;
    }

    public final void updateStateFallback() {
        boolean flag = false;
        List items2 = SkyBlockMenuHelper.INSTANCE.getItems();
        if (items2 != null) {
            List list = items2;
            Iterable iterable = list;
            int idx = 0;
            Collection list2 = new ArrayList();
            for (Object item : iterable) {
                ItemStack stack = (ItemStack) item;
                if (stack.getItem() instanceof DyeItem && SkyBlockItemUtils.resolveDyeColor(stack) == DyeColor.GRAY) {
                    list2.add(item);
                }
            }
            List list3 = (List) list2;
            NebulaChatLogger.logText("Found " + list3.size() + " items locked.");
            iterable = list3;
            Set set = itemSet;
            idx = 0;
            list2 = new ArrayList();
            for (Object item2 : iterable) {
                label79: {
                    ItemStack stack2 = (ItemStack) item2;
                    if (INSTANCE.getDonateMax()) {
                        Iterable iterable2 = SkyBlockItemUtils.resolveItems(stack2);
                        boolean matched;
                        if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                            matched = true;
                        } else {
                            Iterator it = iterable2.iterator();
                            matched = true;
                            while (it.hasNext()) {
                                Object obj = it.next();
                                String str = (String) obj;
                                if (StringsKt.startsWith(StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString(), "Donating", true)) {
                                    matched = false;
                                    break;
                                }
                            }
                        }
                        if (!matched) {
                            flag = false;
                            break label79;
                        }
                    }
                    flag = true;
                }
                if (flag) {
                    list2.add(item2);
                }
            }
            iterable = (List) list2;
            idx = 0;
            list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item3 : iterable) {
                ItemStack stack3 = (ItemStack) item3;
                list2.add(NebulaRuntime.parseTextSecondary(stack3.getHoverName().getString()));
            }
            set.addAll((List) list2);
            String[] strs = new String[] { "Next Page" };
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
            if (intVal != null) {
                SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, intVal, 0, null, 4, null);
            } else {
                String[] strs2 = new String[] { "Go Back" };
                Integer intVal2 = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs2);
                if (intVal2 == null) {
                    NebulaChatLogger.processTextPrimary("Can't find Go Back?");
                    return;
                }
                idx = intVal2;
                SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, 0, null, 4, null);
            }
            contextPrimary.reset();
        }
    }

    private Number getMaxSpend() {
        return (Number) maxSpendSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
    }

    public final void resetState() {
        this.applyOpeningMuseumOption(MuseumMacroFeature.OpeningMuseumOption.OPENING_MUSEUM);
        tickCounter = -1;
        itemSet.clear();
        items.clear();
        museumDonationEntry = null;
        tickCounterPrimary = -1;
        label = null;
        itemSetPrimary.clear();
        enabled = false;
        tickCounterSecondary = 0;
    }

    public MuseumMacroFeature() {
        super("Museum Macro", MuseumModule.INSTANCE, null, 0L, 12, null);
    }

    static {
String[] strs = new String[] { "Combat", "Farming", "Mining", "Fishing", "Foraging", "Dungeoneering", "Hunting" };
        labelArray = strs;
        FeatureBase featureBase = INSTANCE;
        int[] idxs = new int[] { 0, 1, 2, 3, 4, 5, 6 };
        selectedCategoriesDelegate = FeatureBase.multiSelectorSettingWithDefaults(featureBase, idxs, "Categories", "Select which museum categories to sweep", labelArray, CollectionsKt.listOf(new IconSource("skills")), null, null, 96, null);
    }

@Override
    public MacroTravelSettings getTravelConfig() {
        return macroTravel;
    }

    public static final Unit onLabelPrimary(String str) {
        NebulaChatLogger.logText("Validated items are purchasable, starting purchase.");
        enabled = false;
        contextPrimary.reset();
        return Unit.INSTANCE;
    }

    public final MuseumDonationEntry getMuseumDonationEntry() {
        return museumDonationEntry;
    }

    private int[] getSelectedCategories() {
        return (int[]) selectedCategoriesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }

    public static final void processRemotePlayer(RemotePlayer remotePlayer) {
        if (remotePlayer != null || RaycastUtil.raycastEntityByRotationDefault(RaycastUtil.INSTANCE, MinecraftAccessor.getPlayer().getEyePosition(), Rotation.COMPANION.getRotationSecondary(), 4.0, null, 8, null) != null) {
            InputController.INSTANCE.rightClick();
            NebulaChatLogger.logText("Opened inventory via rotations");
        }
    }

    public final void updateStateExtra() {
        String[] strs = labelArray;
        Collection list = new ArrayList();
        String[] strs2 = strs;
        int idx = 0;
        int index = 0;
        for (int i = strs.length; index < i; index++) {
            String str = strs2[index];
            int index2 = idx++;
            if (ArraysKt.contains(INSTANCE.getSelectedCategories(), index2)) {
                list.add(str);
            }
        }
        List list2 = (List) list;
        if (tickCounter == list2.size() - 1) {
            tickCounter = -1;
            this.applyOpeningMuseumOption(MuseumMacroFeature.OpeningMuseumOption.CALCULATING);
            NebulaChatLogger.processTextAlternate(this.getMacroName(), "Finished sweeping, calculating prices.");
            System.out.println("Found " + itemSet.size() + " items: " + itemSet);
        } else {
            int index3 = tickCounter++;
            String[] strs3 = new String[] { (String) list2.get(tickCounter) };
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs3);
            if (intVal != null) {
                int index4 = intVal.intValue();
                SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, index4, 0, null, 4, null);
            }
            NebulaChatLogger.processTextAlternate(this.getMacroName(), "Now sweeping " + list2.get(tickCounter));
        }
        contextPrimary.reset();
    }

    public final void runNativeAction() {
        MuseumDonationEntry nextEntry = (MuseumDonationEntry) CollectionsKt.firstOrNull(items);
        if (nextEntry == null) {
            museumDonationEntry = null;
            tickCounterPrimary = -1;
            NebulaChatLogger.processTextAlternate(this.getMacroName(), "No donation items left to process.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        } else {
            enabled = true;
            museumDonationEntry = nextEntry;
            tickCounterPrimary = -1;
            label = null;
            itemSetPrimary.clear();
            tickCounterSecondary = 0;
            items.remove(nextEntry);
            NebulaChatLogger.processTextAlternate(
                this.getMacroName(),
                "Best item to donate: " + nextEntry.getLabel() + " for " + nextEntry.getTimestamp() + " coins."
            );
            double purse = SkyBlockProfileTracker.INSTANCE.getAmount();
            long entryCost = nextEntry.getTimestamp();
            if (purse < (double) entryCost) {
                NebulaChatLogger.logText("Purse: " + purse + ", item price: " + entryCost);
                NebulaChatLogger.processTextPrimary(this.getMacroName(), "Not enough coins to buy cheapest item.");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
                return;
            }
            long totalListingCost = 0L;
            for (Object item : nextEntry.getItems()) {
                AuctionListingSummary listing = (AuctionListingSummary) item;
                totalListingCost += listing.getTimestamp();
            }
            if ((double) totalListingCost + coinsSpent.getDistance() > this.getMaxSpend().doubleValue()) {
                NebulaChatLogger.processTextPrimary(this.getMacroName(), "Reached the Max Total Spend.");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
                return;
            }
            if (SkyBlockMenuHelper.INSTANCE.getCountSecondary() < nextEntry.getItems().size()) {
                NebulaChatLogger.processTextPrimary(this.getMacroName(), "Not enough inventory space for " + nextEntry.getLabel() + ".");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            }
        }
    }

    private void updateStateAux() {
        if (this.getPauseReason() != MacroInterruptType.LOBBY_SWAP) {
            AuctionBuyerTask.INSTANCE.stopIfRunning();
            AuctionValidatorTask.INSTANCE.stopIfRunning();
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            tickCounterSecondary++;
            if (tickCounterSecondary > 3) {
                NebulaChatLogger.processTextSecondary(this.getMacroName(), "The Auction House can't be used right now.");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            } else {
                SkyblockMacroBase.swapLobbyWithDefaults(this, null, null, null, 7, null);
            }
        }
    }

    public final void updateStateNext() {
        if (museumDonationEntry != null) {
            if (MinecraftAccessor.getInstance().gui.screen() == null) {
                NebulaChatLogger.logText("Opening museum for donation");
                this.updateStatePrimary();
            } else {
                Object textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                if (textAlt != null) {
                    String str = ((String) textAlt);
                    if (StringsKt.equals(str, "Your Museum", true)) {
                        Iterable itemsAlt = SkyBlockMenuHelper.INSTANCE.getItemsAlt();
                        label75: {
                            for (Object item : itemsAlt) {
                                IndexedValue indexed = (IndexedValue) item;
                                if (SkyBlockItemUtils.resolveTextSecondary((ItemStack) indexed.getValue()).length() > 0 && itemSetPrimary.contains(SkyBlockItemUtils.resolveTextSecondary((ItemStack) indexed.getValue()))) {
                                    textAlt = item;
                                    break label75;
                                }
                            }
                            textAlt = null;
                        }
                        Object indexed2 = (textAlt);
                        if ((kotlin.collections.IndexedValue)(textAlt) == null) {
                            Iterator it = itemsAlt.iterator();
                            textAlt = null;
                            while (it.hasNext()) {
                                    Object obj = it.next();
                                    IndexedValue indexed3 = (IndexedValue) obj;
                                    if (!Objects.equals(NebulaRuntime.parseTextSecondary(StringsKt.trim(((ItemStack) indexed3.getValue()).getHoverName().getString()).toString()), label)) {
                                        continue;
                                    }
                                    textAlt = obj;
                                    break;
                                }
                            indexed2 = (textAlt);
                            if ((kotlin.collections.IndexedValue)(textAlt) == null) {
                                NebulaChatLogger.processTextPrimary("Couldn't find purchased item in inventory.");
                                return;
                            }
                        }
                        IndexedValue indexed4 = ((IndexedValue) indexed2);
                        SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, indexed4.getIndex(), 0, null, 4, null);
                        contextPrimary.reset();
                    } else {
                        if (!StringsKt.equals(str, "Confirm Donation", true)) {
                            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                            contextPrimary.reset();
                            return;
                        }
                        String[] strs = new String[] { "Confirm Donation" };
                        Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(strs);
                        if (intVal == null) {
                            return;
                        }
                        int idx = intVal;
                        SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, 0, null, 4, null);
                        NebulaChatLogger.processTextAlternate(this.getMacroName(), "Successfully donated " + label + ", moving onto next item!");
                        this.applyOpeningMuseumOption(MuseumMacroFeature.OpeningMuseumOption.BUYING);
                        this.runNativeAction();
                        contextPrimary.reset();
                    }
                }
            }
        }
    }

    public final void updateStateAlt() {
        if (!MuseumAuctionCatalog.INSTANCE.isENABLED()) {
            if (itemSet.isEmpty()) {
                NebulaChatLogger.processTextPrimary(this.getMacroName(), "No locked museum items found.");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            } else {
                MuseumAuctionCatalog.INSTANCE.executeNativeItemSet(itemSet, this.getMaxPrice().longValue(), this.getOverpayAmount().longValue(), this.getMaxSpend().longValue(), ((kotlin.jvm.functions.Function1) museumProgressSnapshot -> MuseumMacroFeature.onMuseumProgressSnapshot((MuseumProgressSnapshot) museumProgressSnapshot)));
                contextPrimary.reset();
            }
        }
    }

    public static final Unit onEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final Unit resolveServerRestart(String str) {
        if (Objects.equals(str, "Server restart")) {
            INSTANCE.updateStateAux();
        } else {
            NebulaChatLogger.processTextPrimary("Error: " + str + ", aborting item and moving to next item.");
            INSTANCE.runNativeAction();
            contextPrimary.reset();
        }
        return Unit.INSTANCE;
    }

    public static final boolean isReady() {
        return INSTANCE.getShowHud();
    }


    public final void updateStateActive() {
        if (museumDonationEntry == null) {
            NebulaChatLogger.logText("Current item is null");
        } else {
            MuseumDonationEntry museumDonationEntry2 = museumDonationEntry;
            if (tickCounterPrimary == -1) {
                int idx = tickCounterPrimary++;
            }
            if (tickCounterPrimary > museumDonationEntry2.getItems().size() - 1) {
                NebulaChatLogger.logText("Purchased all items for donation, donating now");
                tickCounterPrimary = -1;
                this.applyOpeningMuseumOption(MuseumMacroFeature.OpeningMuseumOption.DONATING);
                contextPrimary.reset();
            } else {
                Function1 callback2 = callback -> MuseumMacroFeature.computeAuctionSettings((kotlin.jvm.functions.Function1) callback);
                if (enabled) {
                    Iterable items2 = museumDonationEntry2.getItems();
                    Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));
                    for (Object item : items2) {
                        AuctionListingSummary auctionListingSummary = (AuctionListingSummary) item;
                        list.add(MuseumAuctionCatalog.INSTANCE.computeSkyblockItem(auctionListingSummary));
                    }
                    AuctionValidatorTask.INSTANCE.applyItems((List) list, (AuctionSettings) callback2.invoke(((kotlin.jvm.functions.Function1) str -> MuseumMacroFeature.onLabelPrimary((java.lang.String) str))));
                } else {
                    AuctionBuyerTask.INSTANCE.applyNoneOption(MuseumAuctionCatalog.INSTANCE.computeSkyblockItem((AuctionListingSummary) museumDonationEntry2.getItems().get(tickCounterPrimary)), (AuctionSettings) callback2.invoke(((kotlin.jvm.functions.Function1) str -> MuseumMacroFeature.onLabel((java.lang.String) str))));
                }
            }
        }
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        String str = NebulaRuntime.parseTextSecondary(StringsKt.trim(receive.getMessage().getString()).toString());
        if (StringsKt.startsWith(str, "You have already donated that item.", true)) {
            NebulaChatLogger.logText("Not sure how I got here?");
            this.applyOpeningMuseumOption(MuseumMacroFeature.OpeningMuseumOption.BUYING);
            this.runNativeAction();
            contextPrimary.reset();
        } else if (StringsKt.startsWith(str, "This server is too laggy to use the Auction House, sorry!", true)) {
            NebulaChatLogger.logText("Server is too laggy");
            this.updateStateAux();
        }
        MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
        if (match != null) {
            MatchResult match2 = match;
            coinsSpent.applyDistance(Double.parseDouble(((String) match2.getGroupValues().get(1)).replace(",", "")));
        }
        match = KotlinStringUtils.regexFind(MATCH_PATTERN_PRIMARY, str);
        if (match != null) {
            MatchResult match3 = match;
            xPGained.applyDistance(Double.parseDouble(((String) match3.getGroupValues().get(1)).replace(",", "")));
            itemsDonated.applyDistance(1.0);
        }
        match = KotlinStringUtils.regexFind(SKYBLOCK_PATTERN, str);
        if (match != null) {
            MatchResult match4 = match;
            String text = StringsKt.trim((String) match4.getGroupValues().get(1)).toString();
            if (CollectionsKt.removeAll(items, ((kotlin.jvm.functions.Function1) museumDonationEntry -> MuseumMacroFeature.matchesLabel(text, (MuseumDonationEntry) museumDonationEntry)))) {
                NebulaChatLogger.logText(INSTANCE.getMacroName(), text + " is already credited, no longer buying it");
            }
            if (enabled && StringsKt.equals(museumDonationEntry != null ? museumDonationEntry.getLabel() : null, text, true)) {
                AuctionValidatorTask.INSTANCE.stopIfRunning();
                INSTANCE.runNativeAction();
            }
        }
    }

    public final MacroStatsTracker.NamedEntry getXPGained() {
        return xPGained;
    }

    public static final CharSequence resolveTextForEntry(Entry entry) {
        return entry.getValue() + " " + entry.getKey();
    }

    

    public static enum OpeningMuseumOption {

        OPENING_MUSEUM, SWEEPING, CALCULATING, BUYING, DONATING;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

   public final static class MuseumHudComposables {
      public static final MuseumMacroFeature.MuseumHudComposables INSTANCE = new MuseumMacroFeature.MuseumHudComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(407498570, false, ((kotlin.jvm.functions.Function2) (composer, number) -> MuseumMacroFeature.MuseumHudComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            MuseumMacroFeature.MuseumHudComposables.MuseumMacroHudView.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getFunction() {
         return function;
      }

      public final static class MuseumMacroHudView {
         @Composable
         @ComposableTarget(
            applier = "androidx.compose.ui.UiComposable"
         )
         public static final void renderSection(Composer composer2, int idx) {
            composer2 = composer2.startRestartGroup(-1938379327);
            if (composer2.shouldExecute(idx != 0, idx & 1)) {
               HudLayoutRegistry.INSTANCE.getTimestamp();
               MuseumDonationEntry museumDonationEntry2 = MuseumMacroFeature.INSTANCE.getMuseumDonationEntry();
               MacroHudComponents.renderSection(
                  "Museum Macro",
                  "diamond_sword.png",
                  null,
                  MuseumMacroFeature.INSTANCE.getLabel(),
                  0L,
                  null,
                  null,
                  0.0F,
                  false,
                  false,
                  ComposableLambdaKt.rememberComposableLambda(1266874144, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> MuseumMacroFeature.MuseumHudComposables.MuseumMacroHudView.composeContentPrimary(museumDonationEntry2, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  54,
                  6,
                  1012
               );
            } else {
               composer2.skipToGroupEnd();
            }

            ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
            if (scopeUpdateScope != null) {
               scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> MuseumMacroFeature.MuseumHudComposables.MuseumMacroHudView.composeContent(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
            }
         }

         @Composable
         @ComposableTarget(
            applier = "androidx.compose.ui.UiComposable"
         )
         public static final Unit composeContent(MuseumDonationEntry museumDonationEntry2, ColumnScope columnScope, Composer composer, int idx) {
            if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
               String label2 = museumDonationEntry2.getLabel();
               TextStyle title_style = NebulaTypography.INSTANCE.getTITLE_STYLE();
               long sp = TextUnitKt.getSp(16);
               FontWeight semiBold = FontWeight.Companion.getSemiBold();
               long color = ThemeColors.INSTANCE.hudTextPrimary(composer, 6);
               int index = ComposeGraphics.textOverflowEllipsis();
               ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                  label2, null, color, null, sp, null, semiBold, null, 0L, null, null, 0L, index, false, 1, 0, null, title_style, composer, 1597440, 24960, 110506
               );
               String str = "%,d coins";
               Object[] objs = new Object[]{museumDonationEntry2.getTimestamp()};
               label2 = String.format(str, objs);
               title_style = NebulaTypography.INSTANCE.getBODY_MEDIUM_STYLE();
               sp = TextUnitKt.getSp(13);
               CompositionLocal composition_local = MacroHudComponents.getCOMPOSITION_LOCAL();
               Object obj = composer.consume(composition_local);
               long val = ComposeGraphics.colorUnbox((androidx.compose.ui.graphics.Color)obj);
               ComposeUiReflectBridge.TextKt_Text_Nvy7gAk(
                  label2, null, val, null, sp, null, null, null, 0L, null, null, 0L, 0, false, 0, 0, null, title_style, composer, 24576, 0, 131050
               );
               int count = museumDonationEntry2.getItems().size();
               if (count > 1) {
                  composer.startReplaceGroup(872053602);
                  int index2 = RangesKt.coerceAtLeast(MuseumMacroFeature.INSTANCE.getTickCounterPrimary(), 0);
                  MacroHudComponents.renderSection((float)index2 / (float)count, index2 + "/" + count, composer, 0, 0);
                  composer.endReplaceGroup();
               } else {
                  composer.startReplaceGroup(872231387);
                  composer.endReplaceGroup();
               }
            } else {
               composer.skipToGroupEnd();
            }

            return Unit.INSTANCE;
         }

         @Composable
         @ComposableTarget(
            applier = "androidx.compose.ui.UiComposable"
         )
         public static final Unit composeContentPrimary(MuseumDonationEntry museumDonationEntry2, ColumnScope columnScope2, Composer composer2, int idx) {
            if (composer2.shouldExecute((idx & 17) != 16, idx & 1)) {
               if (museumDonationEntry2 != null) {
                  composer2.startReplaceGroup(1570058589);
                  MacroHudComponents.renderSectionSecondary(
                     "Current Item", ComposableLambdaKt.rememberComposableLambda(-425992985, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> MuseumMacroFeature.MuseumHudComposables.MuseumMacroHudView.composeContent(museumDonationEntry2, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54), composer2, 54
                  );
                  composer2.endReplaceGroup();
               } else {
                  composer2.startReplaceGroup(1570985954);
                  composer2.endReplaceGroup();
               }

               HudStat[] hudStats = new HudStat[]{
                  new HudStat("Items Found", String.valueOf(MuseumMacroFeature.INSTANCE.getCount())),
                  new HudStat("Remaining", String.valueOf(MuseumMacroFeature.INSTANCE.getCountPrimary())),
                  null,
                  null
               };
               String str = "%,d";
               Object[] objs = new Object[]{(long)MuseumMacroFeature.INSTANCE.getItemsDonated().getDistance()};
               hudStats[2] = new HudStat("Donated", String.format(str, objs));
               str = "%,d";
               objs = new Object[]{(long)MuseumMacroFeature.INSTANCE.getXPGained().getDistance()};
               hudStats[3] = new HudStat("XP Gained", String.format(str, objs));
               List list = CollectionsKt.listOf(hudStats);
               hudStats = new HudStat[]{MacroHudComponents.createSessionTime(MuseumMacroFeature.INSTANCE.getSessionStats()), null, null};
               str = "%,.0f";
               objs = new Object[]{SkyBlockProfileTracker.INSTANCE.getAmount()};
               hudStats[1] = new HudStat("Purse", String.format(str, objs));
               str = "%,d";
               objs = new Object[]{(long)MuseumMacroFeature.INSTANCE.getCoinsSpent().getDistance()};
               hudStats[2] = new HudStat("Spent", String.format(str, objs));
               MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats), composer2, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
            } else {
               composer2.skipToGroupEnd();
            }

            return Unit.INSTANCE;
         }

         public static final Unit composeContent(int idx, Composer composer, int changed) {
            renderSection(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
            return Unit.INSTANCE;
         }
      }
   }
}
