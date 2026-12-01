package zip.nebula.client.feature.qol;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.ComposerKt;
import androidx.compose.runtime.CompositionLocal;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import java.util.Arrays;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.scoreboard.SkillXpTracker;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MinMaxValue;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.EnchantingModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.pet.PetSwapperTask;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.PositionAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.qol.automation.ExperimentDifficulty;
import zip.nebula.client.feature.qol.automation.ExperimentItemValuer;
import zip.nebula.client.feature.qol.automation.ExperimentTableSolver;
import zip.nebula.client.feature.qol.automation.ExperimentTileReward;
import zip.nebula.client.feature.qol.misc.TileKey;
public final class AutoExperimentFeature extends MacroBase implements FeatureBase {

    public static final AutoExperimentFeature INSTANCE = new AutoExperimentFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final Regex MATCH_PATTERN = new Regex("(?:Chain|Series) of (\\d+): \\+(\\d+) Clicks?");

    public static final Regex XP_LEVELS_PATTERN = new Regex("(\\d[\\d,]*) XP Levels");

    public static final Regex LEVEL_APPLIED_PATTERN = new Regex("Level When Applied: (\\d[\\d,]*)");

    public static final Regex VE_RENEWED_PATTERN = new Regex("You've renewed (\\d+)/3");

    public static final SettingCategory autoExperimentsCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), "Auto Experiments", null, 2, null);

    public static final DropdownSetting addonGoalDelegate;

    public static final DropdownSetting maxTierDelegate;

    public static final SliderSetting bonusChargesDelegate;

    public static final DropdownSetting superpairsFocusDelegate;

    public static final SliderSetting valuablePriceDelegate;

    public static final RangeSliderSetting clickDelayDelegate;

    public static final ToggleSetting equipGuardianDelegate;

    public static final KeybindSetting autoExperimentationSetting;

    public static final ToggleSetting showHudDelegate;

    public static final List items;

    public static final AreaRequirement entry;

    public static final String text;

    public static final boolean enabled = false;

    public static ExperimentTableSolver rlfc;

    public static AutoExperimentFeature.SequencerSolver sequencerSolver;

    public static final Map entries;

    public static int count;

    public static Integer secondaryCount;

    public static Integer altCount;

    public static final CooldownTimer cooldownTimer;

    public static final CooldownTimer secondaryCooldownTimer;

    public static Integer fallbackCount;

    public static Integer extraCount;

    public static final CooldownTimer altCooldownTimer;

    public static int auxCount;

    private void updateAuxCount() {
        if (auxCount >= 3) {
            this.updateTextSecondary("The Experimentation Table doesn't open.");
        } else {
            ArmorStand armorStand = this.resolveArmorStand();
            if (armorStand == null) {
                this.updateTextSecondary("Can't find your Experimentation Table within reach.");
            } else {
                ArmorStand armorStand2 = armorStand;
                int idx = auxCount++;
                RotationTarget rotationTarget = armorStand2.getBbHeight() > 0.0F ? new EntityAim(armorStand2, RangesKt.coerceAtMost(1.0 / (double) armorStand2.getBbHeight(), 1.0)) : new PositionAim(armorStand2.position().add(0.0, 1.0, 0.0));
                RotationController.invokeWithDefaults(RotationController.INSTANCE, rotationTarget, new AimSettings(0.0, false, false, null, null, ((Runnable) AutoExperimentFeature::updateAutoExperiment), 27, null), false, 4, null);
                this.updateSecondaryCooldown(DurationKt.toDuration(3, DurationUnit.SECONDS));
            }
        }
    }

    public static final Unit resolveEnabled(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    private void updateText(String str, int idx, List list) {
        ExperimentTableSolver experimentTableSolver = null;
        ExperimentDifficulty experimentDifficulty = ExperimentDifficulty.Companion.resolveExperimentDifficulty(str);
        if (experimentDifficulty != null) {
            label93: {
                ExperimentDifficulty experimentDifficulty2 = experimentDifficulty;
                if (rlfc != null) {
                    ExperimentTableSolver experimentTableSolver2 = rlfc;
                    experimentTableSolver = experimentTableSolver2.getCount() == idx ? experimentTableSolver2 : null;
                    if (experimentTableSolver != null) {
                        break label93;
                    }
                }
                ExperimentTableSolver experimentTableSolver3 = new ExperimentTableSolver(idx, experimentDifficulty2, ((kotlin.jvm.functions.Function1) tileKey -> AutoExperimentFeature.resolveExperimentTile((TileKey) tileKey)));
                rlfc = experimentTableSolver3;
                fallbackCount = null;
                extraCount = null;
                ExperimentItemValuer.INSTANCE.updateItemValuer();
                experimentTableSolver = experimentTableSolver3;
            }
            ExperimentTableSolver experimentTableSolver4 = experimentTableSolver;
            experimentTableSolver4.applyItems(list);
            if (experimentTableSolver4.getFirstOption() != ExperimentTableSolver.FirstOption.UNSTABLE) {
                boolean flag = experimentTableSolver4.getCountFallback() == 0 || experimentTableSolver4.getFirstOption() == ExperimentTableSolver.FirstOption.PROCEED;
                if (flag || experimentTableSolver4.getFirstOption() != ExperimentTableSolver.FirstOption.MISMATCH) {
                    if (extraCount == null || experimentTableSolver4.getCountSecondary() != extraCount || CooldownTimer.hasElapsedWithDefaults(altCooldownTimer, false, 1, null)) {
                        if (fallbackCount == null || experimentTableSolver4.getCountSecondary() != fallbackCount) {
                            fallbackCount = experimentTableSolver4.getCountSecondary();
                            this.updateSecondaryCooldown(this.resolveTimestamp());
                        }
                        if (CooldownTimer.hasElapsedWithDefaults(secondaryCooldownTimer, false, 1, null)) {
                            if (flag) {
                                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                            } else {
                                ExperimentTableSolver.LabelHolder labelHolder = experimentTableSolver4.resolveLabelHolderForItems(list);
                                if (labelHolder != null) {
                                    ExperimentTableSolver.LabelHolder labelHolder2 = labelHolder;
                                    String macroName2 = this.getMacroName();
                                    ExperimentTableSolver.FirstOption firstOption = experimentTableSolver4.getFirstOption();
                                    int countFallback = experimentTableSolver4.getCountFallback();
                                    String label = labelHolder2.getLabel();
                                    int count2 = labelHolder2.getCount();
                                    int index = countFallback;
                                    NebulaChatLogger.logText(macroName2, firstOption + " with " + index + " clicks: slot " + count2 + " (" + label + ")");
                                    SkyBlockMenuHelper.INSTANCE.updateCountAlt(labelHolder2.getCount(), ClickAction.PRIMARY, ContainerInput.PICKUP);
                                    extraCount = experimentTableSolver4.getCountSecondary();
                                    altCooldownTimer.reset();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private long resolveTimestamp() {
        return DurationKt.toDuration(Random.Default.nextLong((long) this.getClickDelay().getMin(), RangesKt.coerceAtLeast((long) this.getClickDelay().getMax(), (long) this.getClickDelay().getMin()) + 1L), DurationUnit.MILLISECONDS);
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (!PetSwapperTask.INSTANCE.isRunning()) {
            String str;
            label153: {
                str = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                if (str != null) {
                    str = NebulaRuntime.parseTextSecondary(str);
                    if (str != null) {
                        str = StringsKt.trim(str).toString();
                        break label153;
                    }
                }
                str = null;
            }
            String text2 = str;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            AbstractContainerMenu abstractContainerMenu = player != null ? player.containerMenu : null;
            ChestMenu chestMenu = abstractContainerMenu instanceof ChestMenu ? (ChestMenu) abstractContainerMenu : null;
            ChestMenu chestMenu2;
            if (abstractContainerMenu instanceof ChestMenu) {
                ChestMenu chestMenu3 = chestMenu;
                chestMenu2 = text2 != null ? chestMenu3 : null;
            } else {
                chestMenu2 = null;
            }
            ChestMenu chestMenu4 = chestMenu2;
            Integer intVal = chestMenu4 != null ? chestMenu4.containerId : null;
            if (!Objects.equals(intVal, secondaryCount)) {
                secondaryCount = intVal;
                this.updateSecondaryCooldown(intVal == null ? DurationKt.toDuration(1500, DurationUnit.MILLISECONDS) : this.resolveTimestamp());
                if (intVal != null) {
                    auxCount = 0;
                }
            }
            if (altCount == null || !Objects.equals(altCount, intVal) || CooldownTimer.hasElapsedWithDefaults(cooldownTimer, false, 1, null)) {
                altCount = null;
                if (chestMenu4 != null && text2 != null) {
                    Container container = chestMenu4.getContainer();
                    SimpleContainer simpleContainer = container instanceof SimpleContainer ? (SimpleContainer) container : null;
                    if (container instanceof SimpleContainer && (container instanceof SimpleContainer ? (SimpleContainer) container : null).items != null) {
                        NonNullList items2 = simpleContainer.items;
                        if (!text2.startsWith("Superpairs (")) {
                            rlfc = null;
                        }
                        if (text2.startsWith("Superpairs (")) {
                            this.updateText(text2, chestMenu4.containerId, items2);
                        } else if (ExperimentMinigameType.Companion.resolveExperimentMinigame(text2) != null) {
                            this.updateSequencerSolver(text2, chestMenu4.containerId, items2);
                        } else {
                            if (!CooldownTimer.hasElapsedWithDefaults(secondaryCooldownTimer, false, 1, null)) {
                                return;
                            }
                            if (Objects.equals(text2, "Experimentation Table")) {
                                this.updateItemsSecondary(items2);
                            } else if (text2.endsWith("Stakes")) {
                                this.updateText(text2, items2);
                            } else if (Objects.equals(text2, "Bottles of Enchanting")) {
                                this.updateItems(items2);
                            } else if (!Objects.equals(text2, "Experiment Over") && !Objects.equals(text2, "Superpairs Rewards")) {
                                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                            } else {
                                this.updateItemsAlt(items2);
                            }
                        }
                    }
                } else {
                    if (MinecraftAccessor.getInstance().gui.screen() == null && CooldownTimer.hasElapsedWithDefaults(secondaryCooldownTimer, false, 1, null)) {
                        this.updateAuxCount();
                    }
                }
            }
        }
    }

    private int getMaxTier() {
        return ((Number) maxTierDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
    }

    private void updateSequencerSolver(String str, int idx, List list) {
        AutoExperimentFeature.SequencerSolver sequencerSolver2;
        label42: {
            if (sequencerSolver != null) {
                AutoExperimentFeature.SequencerSolver sequencerSolver3 = sequencerSolver;
                sequencerSolver2 = sequencerSolver3.getCount() == idx ? sequencerSolver3 : null;
                if (sequencerSolver2 != null) {
                    break label42;
                }
            }
            sequencerSolver2 = this.resolveSequencerSolver(idx, str);
            if (sequencerSolver2 == null) {
                return;
            }
        }
        AutoExperimentFeature.SequencerSolver sequencerSolver4 = sequencerSolver2;
        if (!sequencerSolver4.isAltEnabled() || CooldownTimer.hasElapsedWithDefaults(secondaryCooldownTimer, false, 1, null)) {
            Integer intVal = sequencerSolver4.resolveEnabled(list);
            if (intVal != null) {
                this.updateCount(intVal, false);
            }
        }
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return entry;
    }

    private String resolveText(ItemStack stack) {
        return StringsKt.trim(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())).toString();
    }


    private void updateItems(List list) {
        MatchResult match = null;
        Double value = null;
        AutoExperimentFeature.StateSnapshot stateSnapshot = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            int experienceLevel = player.experienceLevel;
            if (count <= experienceLevel) {
                count = 0;
                Integer intVal = this.resolveCountAlt(list, "Go Back");
                if (intVal != null) {
                    invokeWithDefaults(this, intVal, false, 2, null);
                } else {
                    SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                }
            } else {
                Iterable indices = CollectionsKt.getIndices(list);
                Collection list2 = new ArrayList();
                Object it = indices.iterator();
                while (((Iterator) it).hasNext()) {
                    int idx = ((IntIterator) it).nextInt();
                    List list3 = SkyBlockItemUtils.resolveItems((ItemStack) list.get(idx));
                    Iterator it2 = list3.iterator();
                    match = null;
                    while (it2.hasNext()) {
                        String str = (String) it2.next();
                        MatchResult match2 = KotlinStringUtils.regexFind(LEVEL_APPLIED_PATTERN, str);
                        if (match2 != null) {
                            match = match2;
                            break;
                        }
                    }
                    label187: {
                        if (match != null) {
                            List groups = match.getGroupValues();
                            if (groups != null) {
                                String text2 = (String) groups.get(1);
                                if (text2 != null) {
                                    String text3 = text2.replace(",", "");
                                    if (text3 != null) {
                                        int index;
                                        boolean matched;
                                        label179: {
                                            index = Integer.parseInt(text3);
                                            String orNull = (String) CollectionsKt.getOrNull(list3, list3.indexOf("Cost") + 1);
                                            matched = ((orNull != null) && (orNull.contains("\u2714")));
                                            String orNull2 = (String) CollectionsKt.getOrNull(list3, list3.indexOf("Bazaar Price") + 1);
                                            if (orNull2 != null) {
                                                String trimmed = KotlinStringUtils.substringBefore(orNull2, " Coins");
                                                if (trimmed != null) {
                                                    String text4 = trimmed.replace(",", "");
                                                    if (text4 != null) {
                                                        value = StringsKt.toDoubleOrNull(text4);
                                                        break label179;
                                                    }
                                                }
                                            }
                                            value = null;
                                        }
                                        Double value2 = value;
                                        stateSnapshot = new AutoExperimentFeature.StateSnapshot(idx, index, matched ? 0.0 : (value2 != null ? value2 : Double.MAX_VALUE));
                                        break label187;
                                    }
                                }
                            }
                        }
                        stateSnapshot = null;
                    }
                    if (stateSnapshot != null) {
                        AutoExperimentFeature.StateSnapshot stateSnapshot2 = stateSnapshot;
                        list2.add(stateSnapshot2);
                    }
                }
                List list4 = (List) list2;
                if (!list4.isEmpty()) {
                    Iterable iterable = list4;
                    Collection list5 = new ArrayList();
                    for (Object item : iterable) {
                        AutoExperimentFeature.StateSnapshot stateSnapshot3 = (AutoExperimentFeature.StateSnapshot) item;
                        if (stateSnapshot3.getSecondaryCount() >= count) {
                            list5.add(item);
                        }
                    }
                    iterable = (List) list5;
                    Iterator it3 = iterable.iterator();
                    Object obj;
                    if (!it3.hasNext()) {
                        obj = null;
                    } else {
                        Object item3 = it3.next();
                        if (!it3.hasNext()) {
                            obj = item3;
                        } else {
                            AutoExperimentFeature.StateSnapshot stateSnapshot4 = (AutoExperimentFeature.StateSnapshot) item3;
                            double amount = stateSnapshot4.getAmount();
                            do {
                                it = it3.next();
                                Object stateSnapshot5 = (it);
                                double amount2 = ((AutoExperimentFeature.StateSnapshot) stateSnapshot5).getAmount();
                                if (Double.compare(amount, amount2) > 0) {
                                    item3 = it;
                                    amount = amount2;
                                }
                            } while (it3.hasNext());
                            obj = item3;
                        }
                    }
                    obj = (AutoExperimentFeature.StateSnapshot) obj;
                    if ((AutoExperimentFeature.StateSnapshot) obj == null) {
                        Iterable iterable2 = list4;
                        Collection list6 = new ArrayList();
                        for (Object item2 : iterable2) {
                            AutoExperimentFeature.StateSnapshot stateSnapshot6 = (AutoExperimentFeature.StateSnapshot) item2;
                            if (stateSnapshot6.getSecondaryCount() > experienceLevel) {
                                list6.add(item2);
                            }
                        }
                        Iterable iterable3 = (List) list6;
                        Iterator it4 = iterable3.iterator();
                        if (!it4.hasNext()) {
                            obj = null;
                        } else {
                            Object item4 = it4.next();
                            if (!it4.hasNext()) {
                                obj = item4;
                            } else {
                                AutoExperimentFeature.StateSnapshot stateSnapshot7 = (AutoExperimentFeature.StateSnapshot) item4;
                                double value3 = (double) (stateSnapshot7.getSecondaryCount() - experienceLevel) / RangesKt.coerceAtLeast(stateSnapshot7.getAmount(), 1.0);
                                do {
                                    Object item5 = it4.next();
                                    AutoExperimentFeature.StateSnapshot stateSnapshot8 = (AutoExperimentFeature.StateSnapshot) item5;
                                    double value4 = (double) (stateSnapshot8.getSecondaryCount() - experienceLevel) / RangesKt.coerceAtLeast(stateSnapshot8.getAmount(), 1.0);
                                    if (Double.compare(value3, value4) < 0) {
                                        item4 = item5;
                                        value3 = value4;
                                    }
                                } while (it4.hasNext());
                                obj = item4;
                            }
                        }
                        obj = (AutoExperimentFeature.StateSnapshot) obj;
                        if ((AutoExperimentFeature.StateSnapshot) obj == null) {
                            this.updateTextSecondary("No Experience Bottle raises your level.");
                            return;
                        }
                    }
                    AutoExperimentFeature.StateSnapshot stateSnapshot9 = (AutoExperimentFeature.StateSnapshot) obj;
                    obj = this.getMacroName();
                    int count2 = stateSnapshot9.getCount();
                    int secondaryCount2 = stateSnapshot9.getSecondaryCount();
                    int index2 = count;
                    int index3 = secondaryCount2;
                    int index4 = count2;
                    NebulaChatLogger.logText((String) obj, "Buying the bottle in slot " + index4 + ": level " + experienceLevel + " -> " + index3 + ", need " + index2);
                    invokeWithDefaults(this, stateSnapshot9.getCount(), false, 2, null);
                }
            }
        }
    }

    private int getAddonGoal() {
        return ((Number) addonGoalDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
    }

    private void updateText(String str) {
        NebulaChatLogger.processTextAlternate(this.getMacroName(), str);
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
    }


    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf90d40} ({@code Java_zip_nebula_client_IIlIlllIllIlIIIIllIlIIlIIIIIlIIlIlIIIlIlIlIlIIIlIlllIllIIllIllll__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIlIlllIllIlIIIIllIlIIlIIIIIlIIlIlIIIlIlIlIlIIIlIlllIllIIllIllll}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();



    @Override
    public String getNoReturnReason() {
        return text;
    }

    private void updateText(String str, List list) {
        String trimmed = KotlinStringUtils.substringBefore(str, " ");
        Iterable entries2 = ExperimentMinigameType.getEntries();
        Iterator it = entries2.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item3 = it.next();
                ExperimentMinigameType experimentMinigameType = (ExperimentMinigameType) item3;
                if (!Objects.equals(experimentMinigameType.name(), trimmed)) {
                    continue;
                }
                obj = (Integer) item3;
                break;
            }
        ExperimentMinigameType experimentMinigameType2 = (ExperimentMinigameType) obj;
        if (experimentMinigameType2 != null) {
            Iterable indices = CollectionsKt.getIndices(list);
            Collection list2 = new ArrayList();
            for (Object item : indices) {
                int idx = ((Number) item).intValue();
                if ((INSTANCE.resolveText((ItemStack) list.get(idx))).endsWith(" Experiment")) {
                    list2.add(item);
                }
            }
            obj = (List) list2;
        } else {
            Iterable iterable = CollectionsKt.take(ExperimentDifficulty.getEntries(), this.getMaxTier() + 1);
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item2 : iterable) {
                ExperimentDifficulty experimentDifficulty = (ExperimentDifficulty) item2;
                list3.add(experimentDifficulty.getCount());
            }
            obj = (List) list3;
        }
        List list4 = (List) obj;
        if (!list4.isEmpty()) {
            Iterable iterable2 = list4;
            boolean flag;
            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                flag = false;
            } else {
                Iterator it2 = iterable2.iterator();
                flag = false;
                while (it2.hasNext()) {
                    Object item4 = it2.next();
                    int index = ((Number) item4).intValue();
                    if (((ItemStack) list.get(index)).isEmpty()) {
                        flag = true;
                        break;
                    }
                }
            }
            if (!flag) {
                Iterator it3 = CollectionsKt.reversed(list4).iterator();
                while (it3.hasNext()) {
                    int index2 = ((Number) it3.next()).intValue();
                    List list5 = SkyBlockItemUtils.resolveItems((ItemStack) list.get(index2));
                    if (this.canHandleItems(list5, "Click to play!")) {
                        if (experimentMinigameType2 != null) {
                            Map map = entries;
                            obj = this.resolveCount(experimentMinigameType2, list5);
                            if (obj == null) {
                                this.updateTextSecondary("Can't read the click rewards of " + trimmed + ".");
                                return;
                            }
                            Integer intVal = ((java.lang.Integer)(obj));
                            map.put(experimentMinigameType2, intVal);
                        }
                        invokeWithDefaults(this, index2, false, 2, null);
                        return;
                    }
                    obj = this.findCount(list5);
                    if (obj != null) {
                        int index3 = ((Number)(obj)).intValue();
                        if (!this.canHandleItems(list5, "too low")) {
                            LocalPlayer player = MinecraftAccessor.getPlayer();
                            if ((player != null ? player.experienceLevel : 0) < index3) {
                                count = index3;
                                Integer intVal2 = this.resolveCountAlt(list, "Go Back");
                                if (intVal2 != null) {
                                    invokeWithDefaults(this, intVal2, false, 2, null);
                                    return;
                                }
                                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                                return;
                            }
                        }
                    }
                }
                this.updateTextSecondary("No " + trimmed + " stakes can be played.");
                return;
            }
        }
    }

    private void updateTextSecondary(String str) {
        NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
    }

    private void updateCount(int idx, boolean flag) {
        SkyBlockMenuHelper.INSTANCE.updateCountAlt(idx, ClickAction.PRIMARY, ContainerInput.PICKUP);
        if (flag) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            altCount = player != null && player.containerMenu != null ? player.containerMenu.containerId : null;
            cooldownTimer.reset();
        }
        this.updateSecondaryCooldown(this.resolveTimestamp());
    }

    public static final ExperimentTileReward resolveExperimentTile(TileKey tileKey) {
        return ExperimentItemValuer.INSTANCE.resolveEntriesMap(tileKey, INSTANCE.getSuperpairsFocus() == 0, INSTANCE.getValuablePrice().doubleValue());
    }

    private Integer findCount(List list) {
        Iterator it = list.iterator();
        MatchResult match;
        match = null;
        while (it.hasNext()) {
                String str = (String) it.next();
                MatchResult match2 = KotlinStringUtils.regexFind(XP_LEVELS_PATTERN, str);
                if (match2 == null) {
                    continue;
                }
                match = match2;
                break;
            }
        if (match != null) {
            List groups = match.getGroupValues();
            if (groups != null) {
                String text2 = (String) groups.get(1);
                if (text2 != null) {
                    String text3 = text2.replace(",", "");
                    if (text3 != null) {
                        return Integer.parseInt(text3);
                    }
                }
            }
        }
        return null;
    }

    private Number getBonusCharges() {
        return (Number) bonusChargesDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    @Override
    public boolean shouldReturnBack() {
        return enabled;
    }

    public static void invokeWithDefaults(AutoExperimentFeature autoExperimentFeature, int idx, boolean flag, int index, Object obj) {
        if ((index & 2) != 0) {
            flag = true;
        }
        autoExperimentFeature.updateCount(idx, flag);
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return autoExperimentationSetting;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf90d40} ({@code Java_zip_nebula_client_IIlIlllIllIlIIIIllIlIIlIIIIIlIIlIlIIIlIlIlIlIIIlIlllIllIIllIllll__00024obliqa})
     * Original Class: {@code zip/nebula/client/IIlIlllIllIlIIIIllIlIIlIIIIIlIIlIlIIIlIlIlIlIIIlIlllIllIIllIllll}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
        if (str.startsWith("\u2615 You bought a bonus charge")) {
            NebulaChatLogger.processText(this.getMacroName(), "Bought a bonus charge.");
        } else if (str.contains("You cannot afford this!")) {
            this.updateTextSecondary("Not enough coins for Experience Bottles.");
        }
    }

    public static final boolean shouldExperimentReady() {
        return INSTANCE.resolveArmorStand() != null;
    }

    private MinMaxValue getClickDelay() {
        return (MinMaxValue) clickDelayDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
    }


    private void updateSecondaryCooldown(long longVal) {
        secondaryCooldownTimer.setBaseDuration(longVal);
        secondaryCooldownTimer.reset();
    }

    private void updateRenewExperiments(List list, int idx) {
        MatchResult match = null;
        Integer intVal = this.resolveCountAlt(list, "Renew Experiments");
        if (intVal == null) {
            this.updateText("No charges left.");
        } else {
            int index = intVal;
            List list2 = SkyBlockItemUtils.resolveItems((ItemStack) list.get(index));
            Iterator it = list2.iterator();
            match = null;
            while (it.hasNext()) {
                    String str = (String) it.next();
                    MatchResult match2 = KotlinStringUtils.regexFind(VE_RENEWED_PATTERN, str);
                    if (match2 == null) {
                        continue;
                    }
                    match = match2;
                    break;
                }
            if (match != null) {
                List groups = match.getGroupValues();
                if (groups != null) {
                    String text2 = (String) groups.get(1);
                    if (text2 != null) {
                        int index2 = Integer.parseInt(text2);
                        if (index2 >= this.getBonusCharges().intValue()) {
                            this.updateText("No charges left for today.");
                            return;
                        }
                        intVal = this.findCount(list2);
                        int index3 = intVal != null ? intVal : 0;
                        if (this.canHandleItems(list2, "Click to purchase!")) {
                            invokeWithDefaults(this, index, false, 2, null);
                        } else if (idx < index3) {
                            count = index3;
                        } else {
                            this.updateText("Can't afford another bonus charge.");
                        }
                        return;
                    }
                }
            }
            this.updateTextSecondary("Can't read how many bonus charges were bought today.");
        }
    }

    private boolean getShowHud() {
        return (Boolean) showHudDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
    }

    public static final void updateAutoExperiment() {
        InputController.INSTANCE.rightClick();
    }

    private Number getValuablePrice() {
        return (Number) valuablePriceDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return autoExperimentsCategory;
    }


    public final String getSequencerSolver() {
        ExperimentMinigameType experimentMinigameType = sequencerSolver != null ? sequencerSolver.getExperimentMinigameType() : null;
        return rlfc != null ? "Playing Superpairs" : (experimentMinigameType != null ? "Playing " + experimentMinigameType.name() : (count > 0 ? "Buying XP levels" : "Opening the table"));
    }










    @Override
    public List getFeatureSettings() {
        return items;
    }

    private Integer resolveCount(ExperimentMinigameType experimentMinigameType, List list) {
        Iterable iterable = list;
        Collection list2 = new ArrayList();
        int idx = 0;
        int index = 0;
        for (Object item : iterable) {
            String str = (String) item;
            MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, str);
            if (match != null) {
                MatchResult match2 = match;
                list2.add(match2);
            }
        }
        iterable = (List) list2;
        Iterator it = iterable.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
                obj = item2;
            } else {
                MatchResult match3 = (MatchResult) item2;
                idx = Integer.parseInt((String) match3.getGroupValues().get(2));
                do {
                    Object item3 = it.next();
                    MatchResult match4 = (MatchResult) item3;
                    index = Integer.parseInt((String) match4.getGroupValues().get(2));
                    if (idx < index) {
                        item2 = item3;
                        idx = index;
                    }
                } while (it.hasNext());
                obj = item2;
            }
        }
        MatchResult match5 = (MatchResult) obj;
        if (match5 != null) {
            List groups = match5.getGroupValues();
            if (groups != null) {
                String text2 = (String) groups.get(1);
                if (text2 != null) {
                    int index2 = Integer.parseInt(text2);
                    return this.getAddonGoal() == 1 ? experimentMinigameType.getCount() : index2;
                }
            }
        }
        return null;
    }

    private Integer resolveCountAlt(List list, String str) {
        Iterable indices = CollectionsKt.getIndices(list);
        Iterator it = indices.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                int idx = ((Number) item).intValue();
                if (!Objects.equals(INSTANCE.resolveText((ItemStack) list.get(idx)), str)) {
                    continue;
                }
                obj = item;
                break;
            }
        return (Integer) obj;
    }

    public AutoExperimentFeature() {
        super("Auto Experiment", EnchantingModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(AutoExperimentFeature.class, "addonGoal", "getAddonGoal()I", 0), new PropertyReference1Impl(AutoExperimentFeature.class, "maxTier", "getMaxTier()I", 0), new PropertyReference1Impl(AutoExperimentFeature.class, "bonusCharges", "getBonusCharges()Ljava/lang/Number;", 0), new PropertyReference1Impl(AutoExperimentFeature.class, "superpairsFocus", "getSuperpairsFocus()I", 0), new PropertyReference1Impl(AutoExperimentFeature.class, "valuablePrice", "getValuablePrice()Ljava/lang/Number;", 0), new PropertyReference1Impl(AutoExperimentFeature.class, "clickDelay", "getClickDelay()Lzip/nebula/client/config/setting/MinMaxValue;", 0), new PropertyReference1Impl(AutoExperimentFeature.class, "equipGuardian", "getEquipGuardian()Z", 0), new PropertyReference1Impl(AutoExperimentFeature.class, "showHud", "getShowHud()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        FeatureBase featureBase = INSTANCE;
        String[] strs = new String[] { "Max Clicks", "Max XP" };
        addonGoalDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Add-on Goal", "Max Clicks closes each add-on once it gives the most Superpairs clicks. Max XP keeps playing for Enchanting Exp.", strs, null, null, 48, null);
        featureBase = INSTANCE;
        int idx = ExperimentDifficulty.Metaphysical.ordinal();
        Iterable entries2 = ExperimentDifficulty.getEntries();
        String str = "The highest stakes to play. Missing XP levels are bought as Experience Bottles.";
        String str2 = "Max Superpairs Tier";
        int index = idx;
        FeatureBase featureBase2 = featureBase;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries2, 10));
        for (Object item : entries2) {
            ExperimentDifficulty experimentDifficulty = (ExperimentDifficulty) item;
            list.add(experimentDifficulty.name());
        }
        List list2 = (List) list;
        Collection collection = list2;
        maxTierDelegate = FeatureBase.selectorSettingWithDefaults(featureBase2, index, str2, str, (String[]) collection.toArray(new String[0]), null, null, 48, null);
        bonusChargesDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 0, "Bonus Charges", "Bonus charges to buy each day once the free ones are used. Each one costs XP levels and bits.", 0, 3, 0, null, null, null, 448, null);
        featureBase = INSTANCE;
        String[] strs2 = new String[] { "Enchanting Exp", "Books" };
        superpairsFocusDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Superpairs Focus", "Enchanting Exp pairs up Enchanting Exp. Books ignores Enchanting Exp and spends every click looking for valuable items.", strs2, null, null, 48, null);
        valuablePriceDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 1000000, "Valuable Item Price", "Books and items worth at least this many coins on the Bazaar are paired before anything else.", 0, 50000000, 0, null, null, null, 448, null);
        clickDelayDelegate = FeatureBase.minMaxSettingWithDefaults(INSTANCE, 250, 400, "Click Delay", null, 100, 1000, 0, null, null, 456, null);
        equipGuardianDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Auto Equip Guardian Pet", "Equips your Guardian pet before playing.", null, null, 24, null);
        autoExperimentationSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Auto Experimentation", "Keybind to toggle full automatic solving.", ((kotlin.jvm.functions.Function1) boolVal -> AutoExperimentFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), null, null, 48, null);
        showHudDelegate = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
        items = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Enchanting Stats", null, ((kotlin.jvm.functions.Function0) AutoExperimentFeature::shouldExperimentReadySecondary), null, AutoExperimentFeature.HudContentHolder.INSTANCE.getComposableContent(), 10, null));
        entry = new AreaRequirement("reach of your Experimentation Table", ((kotlin.jvm.functions.Function0) AutoExperimentFeature::shouldExperimentReady));
        text = "The macro doesn't walk to the table.";
        entries = new LinkedHashMap();
        cooldownTimer = new CooldownTimer(DurationKt.toDuration(2, DurationUnit.SECONDS));
        secondaryCooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
        altCooldownTimer = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xf90d40}
     * JNI Export: {@code Java_zip_nebula_client_IIlIlllIllIlIIIIllIlIIlIIIIIlIIlIlIIIlIlIlIlIIIlIlllIllIIllIllll__00024obliqa}
     * Original Class: {@code zip/nebula/client/IIlIlllIllIlIIIIllIlIIlIIIIIlIIlIlIIIlIlIlIlIIIlIlllIllIIllIllll}
     */
    private static native void $obliqa();

    @Subscribe
    private void onPre(PacketProcessEvent.Pre pre) {
        Packet packet = pre.getPacket();
        switch ((Object) (packet)) {
           case ClientboundOpenScreenPacket _ -> {
      this.resolveSequencerSolver(((ClientboundOpenScreenPacket) packet).getContainerId(), NebulaRuntime.parseTextSecondary(((ClientboundOpenScreenPacket) packet).getTitle().getString()));
           }
           case ClientboundContainerSetSlotPacket _ -> {
      if (sequencerSolver == null) {
                    return;
                }
      AutoExperimentFeature.SequencerSolver sequencerSolver2 = sequencerSolver;
      boolean flag = false;
      AutoExperimentFeature.SequencerSolver sequencerSolver3 = sequencerSolver2.getCount() == ((ClientboundContainerSetSlotPacket) packet).getContainerId() && ((ClientboundContainerSetSlotPacket) packet).getSlot() < 54 ? sequencerSolver2 : null;
      if (sequencerSolver3 == null) {
                    return;
                }
      AutoExperimentFeature.SequencerSolver sequencerSolver4 = sequencerSolver3;
      boolean isAltEnabled = sequencerSolver4.isAltEnabled();
      boolean matched = sequencerSolver4.canHandleCount(((ClientboundContainerSetSlotPacket) packet).getSlot(), ((ClientboundContainerSetSlotPacket) packet).getItem());
      if (!isAltEnabled && sequencerSolver4.isAltEnabled()) {
                    this.updateSecondaryCooldown(this.resolveTimestamp());
                }
      if (!matched) {
                    return;
                }
      NebulaChatLogger.logText(this.getMacroName(), sequencerSolver4.getExperimentMinigameType().name() + " reached its target, closing");
      SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
           }
           case null, default -> {}
        }
    }

    private static final Unit resolveGuardianPet() {
        INSTANCE.updateTextSecondary("Guardian pet not found.");
        return Unit.INSTANCE;
    }

    private ArmorStand resolveArmorStand() {
        boolean flag = false;
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            Sequence sequence = MobHeadTextureUtil.getSequence();
            sequence = SequencesKt.filter(sequence, AutoExperimentFeature.ActionCallback.INSTANCE);
            Iterator it = sequence.iterator();
            player = null;
            while (it.hasNext()) {
                Object obj;
                ArmorStand armorStand;
                label52: {
                    obj = it.next();
                    armorStand = (ArmorStand) obj;
                    Component customName = armorStand.getCustomName();
                    if (customName != null) {
                        String text2 = customName.getString();
                        if (text2 != null) {
                            String str = NebulaRuntime.parseTextSecondary(text2);
                            if (str != null) {
                                String text3 = StringsKt.trim(str).toString();
                                if (text3 != null) {
                                    flag = text3.startsWith("EXPERIMENTATION TABLE");
                                    break label52;
                                }
                            }
                        }
                    }
                    flag = false;
                }
                if (flag && armorStand.blockPosition().closerThan(player2.blockPosition(), 3.0)) {
                    player = obj;
                    break;
                }
            }
            return (ArmorStand)(player);
        }
    }

    private int getSuperpairsFocus() {
        return ((Number) superpairsFocusDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3])).intValue();
    }

    private void clearState() {
        rlfc = null;
        sequencerSolver = null;
        entries.clear();
        count = 0;
        secondaryCount = null;
        altCount = null;
        fallbackCount = null;
        extraCount = null;
        auxCount = 0;
        this.updateSecondaryCooldown(KotlinStdlib.durationZero());
    }

    private boolean canHandleItems(List list, String str) {
        Iterable iterable = list;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                String text2 = (String) obj;
                if (text2.contains(str)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public static final boolean shouldExperimentReadySecondary() {
        return INSTANCE.getShowHud();
    }

    private boolean getEquipGuardian() {
        return (Boolean) equipGuardianDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
    }

    private void updateItemsSecondary(List list) {
        ItemStack orNull = (ItemStack) CollectionsKt.getOrNull(list, 22);
        if (orNull != null) {
            ItemStack stack = orNull;
            orNull = Objects.equals(INSTANCE.resolveText(stack), "Superpairs") ? stack : null;
            if (orNull != null) {
                List list2 = SkyBlockItemUtils.resolveItems(orNull);
                if (list2 != null) {
                    List list3 = list2;
                    LocalPlayer player = MinecraftAccessor.getPlayer();
                    if (player != null) {
                        int experienceLevel = player.experienceLevel;
                        if (count <= experienceLevel) {
                            count = 0;
                        }
                        if (count > 0) {
                            Integer intVal = this.resolveCountAlt(list, "Experience Bottles");
                            if (intVal == null) {
                                this.updateTextSecondary("Can't find the Experience Bottles button.");
                                return;
                            }
                            invokeWithDefaults(this, intVal, false, 2, null);
                        } else if (this.canHandleItems(SkyBlockItemUtils.resolveItems((ItemStack) list.get(29)), "Click to play!")) {
                            invokeWithDefaults(this, 29, false, 2, null);
                        } else if (this.canHandleItems(SkyBlockItemUtils.resolveItems((ItemStack) list.get(33)), "Click to play!")) {
                            invokeWithDefaults(this, 33, false, 2, null);
                        } else if (this.canHandleItems(list3, "Click to play!")) {
                            invokeWithDefaults(this, 22, false, 2, null);
                        } else if (this.canHandleItems(list3, "Play add-ons first!")) {
                            this.updateTextSecondary("Superpairs needs its add-ons first, but neither can be played.");
                        } else {
                            this.updateRenewExperiments(list, experienceLevel);
                        }
                        return;
                    }
                    return;
                }
            }
        }
    }

    private void updateItemsAlt(List list) {
        Iterable indices = CollectionsKt.getIndices(list);
        Iterator it = indices.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item = it.next();
                int idx = ((Number) item).intValue();
                if (!INSTANCE.canHandleItems(SkyBlockItemUtils.resolveItems((ItemStack) list.get(idx)), "Click to claim rewards!")) {
                    continue;
                }
                obj = (Integer) item;
                break;
            }
        if (obj != null) {
            int index = ((Number)(obj)).intValue();
            invokeWithDefaults(this, index, false, 2, null);
        }
    }


    private AutoExperimentFeature.SequencerSolver resolveSequencerSolver(int idx, String str) {
        ExperimentMinigameType experimentMinigameType = ExperimentMinigameType.Companion.resolveExperimentMinigame(str);
        if (experimentMinigameType == null) {
            return null;
        } else {
            ExperimentMinigameType experimentMinigameType2 = experimentMinigameType;
            Integer intVal = (Integer) entries.get(experimentMinigameType2);
            AutoExperimentFeature.SequencerSolver sequencerSolver2 = new AutoExperimentFeature.SequencerSolver(idx, experimentMinigameType2, intVal != null ? intVal : experimentMinigameType2.getCount());
            sequencerSolver = sequencerSolver2;
            return sequencerSolver2;
        }
    }

    public static final class ActionCallback implements Function1 {

        public static final AutoExperimentFeature.ActionCallback INSTANCE = new AutoExperimentFeature.ActionCallback();

        public final Boolean resolveFlag(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.resolveFlag(obj);
        }
    }

    public static final class StateSnapshot {

        public final int count;

        public final int secondaryCount;

        public final double amount;

        public StateSnapshot(int count2, int secondaryCount2, double amount2) {
            this.count = count2;
            this.secondaryCount = secondaryCount2;
            this.amount = amount2;
        }

        public final int getCount() {
            return this.count;
        }

        public final int getSecondaryCount() {
            return this.secondaryCount;
        }

        public final double getAmount() {
            return this.amount;
        }
    }

   public final static class HudContentHolder {
      public static final AutoExperimentFeature.HudContentHolder INSTANCE = new AutoExperimentFeature.HudContentHolder();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(919168127, false, ((kotlin.jvm.functions.Function2) (composer, number) -> AutoExperimentFeature.HudContentHolder.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            AutoExperimentHudRenderer.renderContent(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

   public final static class SequencerSolver {
      public final int count;
      public final ExperimentMinigameType experimentMinigameType;
      public final int secondaryCount;
      public final boolean enabled;
      public final Regex pattern;
      public final ArrayDeque deque;
      public String text;
      public boolean secondaryEnabled;
      public boolean altEnabled;

      public SequencerSolver(int count2, ExperimentMinigameType experimentMinigameType2, int secondaryCount2) {
         this.count = count2;
         this.experimentMinigameType = experimentMinigameType2;
         this.secondaryCount = secondaryCount2;
         this.enabled = this.experimentMinigameType == ExperimentMinigameType.Chronomatron;
         this.pattern = new Regex("\\d+");
         this.deque = new ArrayDeque();
         this.text = "";
      }

      public final int getCount() {
         return this.count;
      }

      public final ExperimentMinigameType getExperimentMinigameType() {
         return this.experimentMinigameType;
      }

      public final boolean isAltEnabled() {
         return this.altEnabled;
      }

      public final boolean canHandleCount(int idx, ItemStack stack) {
         if (stack.isEmpty()) {
            return false;
         } else {
            String str = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
            if (StringsKt.equals(str, "Remember the pattern!", true) && this.altEnabled) {
               this.deque.clear();
               this.text = "";
               this.altEnabled = false;
               return this.secondaryEnabled;
            } else if (str.startsWith("Timer: ") && !this.altEnabled) {
               this.secondaryEnabled = this.deque.size() >= this.secondaryCount;
               this.altEnabled = true;
               this.text = "";
               return false;
            } else {
               if (this.enabled && !this.altEnabled) {
                  if (Objects.equals(str, this.text) && !stack.hasFoil()) {
                     this.text = "";
                  } else if (this.text.length() == 0 && stack.hasFoil()) {
                     this.text = str;
                     this.deque.addLast(idx);
                  }
               }

               return false;
            }
         }
      }

      public final Integer resolveEnabled(List list) {
         if (!this.enabled && !this.altEnabled && this.deque.isEmpty()) {
            TreeMap treeMap = new TreeMap();
            Iterable iterable = list;
            int idx = 0;

            for (Object item : iterable) {
               int index = idx++;
               if (index < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               ItemStack stack = (ItemStack)item;
               String str = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
               if (!stack.isEmpty()) {
                  CharSequence text2 = str;
                  if (this.pattern.matches(text2)) {
                     treeMap.put(Integer.parseInt(str), index);
                  }
               }
            }

            this.deque.addAll(treeMap.values());
         }

         return this.altEnabled ? (Integer)this.deque.removeFirstOrNull() : null;
      }
   }

    public static final class AutoExperimentHudRenderer {
       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final void renderContent(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(-326860767);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             CompositionLocal local_hud_edit_mode = HudComposeLocals.getLOCAL_HUD_EDIT_MODE();
             Object obj = composer2.consume(local_hud_edit_mode);
             boolean flag = (Boolean)obj;
             SkillXpTracker.DataHolder dataHolder = (SkillXpTracker.DataHolder)SkillXpTracker.INSTANCE.getSnapshotStateMap().get(SkillXpTracker.CombatOption.Enchanting);
             HudLayoutRegistry.INSTANCE.getTimestamp();
             MacroHudComponents.renderSection(
                "Auto Experiment",
                null,
                null,
                flag ? "Playing Superpairs" : AutoExperimentFeature.INSTANCE.getSequencerSolver(),
                0L,
                null,
                null,
                0.0F,
                true,
                false,
                ComposableLambdaKt.rememberComposableLambda(1755118208, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> AutoExperimentHudRenderer.renderContent(flag, dataHolder, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                composer2,
                100663350,
                6,
                756
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> AutoExperimentHudRenderer.renderPanel(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderContent(boolean flag, SkillXpTracker.DataHolder dataHolder, ColumnScope columnScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             String str;
             if (flag) {
                str = "1,250,000";
             } else {
                String text2 = "%,d";
                Object[] objs = new Object[]{dataHolder != null ? dataHolder.getCount() : 0};
                str = String.format(text2, objs);
             }

             MacroHudComponents.renderSection("XP / HR", str, 0L, composer, 6, 4);
             HudStat[] hudStats = new HudStat[3];
             HudStat hudStat = null;
             String text3;
             if (flag) {
                text3 = "2,500,000";
             } else {
                String text4 = "%,d";
                Object[] objs2 = new Object[]{dataHolder != null ? (int)dataHolder.getDistance() : 0};
                text3 = String.format(text4, objs2);
             }

             hudStat = new HudStat("Total XP", text3);
             hudStats[0] = hudStat;
             hudStats[1] = MacroHudComponents.rememberUiValuePrimary(AutoExperimentFeature.INSTANCE.getSessionStats(), composer, MacroStatsTracker.COUNT);
             hudStats[2] = MacroHudComponents.resolveLevel(SkillXpTracker.CombatOption.Enchanting);
             List list = CollectionsKt.listOf(hudStats);
             hudStats = new HudStat[]{
                flag
                   ? new HudStat("Session Time", "10m 00s")
                   : MacroHudComponents.createSessionTime(AutoExperimentFeature.INSTANCE.getSessionStats()),
                MacroHudComponents.resolveTarget(),
                MacroHudComponents.getState(SkillXpTracker.CombatOption.Enchanting)
             };
             MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       public static final Unit renderPanel(int idx, Composer composer, int changed) {
          renderContent(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }
    }

    public static enum ExperimentMinigameType {
       Chronomatron(15),
       Ultrasequencer(20);

       public static final ExperimentMinigameType.CompanionHandler Companion = new ExperimentMinigameType.CompanionHandler(null);
       public final int count;
       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

       private ExperimentMinigameType(int count2) {
          this.count = count2;
       }

       public final int getCount() {
          return this.count;
       }

       public static EnumEntries getEntries() {
          return ENTRIES;
       }


       public static final class CompanionHandler {
          public CompanionHandler() {
          }

          public final ExperimentMinigameType resolveExperimentMinigame(String str) {
             Iterable entries = ExperimentMinigameType.getEntries();
             Iterator it = entries.iterator();

             Object obj;
             obj = null;
             while (it.hasNext()) {
                   Object item = it.next();
                   ExperimentMinigameType experimentMinigameType = (ExperimentMinigameType)item;
                   if (!str.startsWith(experimentMinigameType.name() + " (")) {
                      continue;
                   }

                   obj = item;
                   break;
                }

             return (ExperimentMinigameType)obj;
          }

          public CompanionHandler(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }
}
