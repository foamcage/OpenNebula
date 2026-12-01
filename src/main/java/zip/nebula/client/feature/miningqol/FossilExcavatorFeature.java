package zip.nebula.client.feature.miningqol;

import androidx.compose.foundation.layout.ColumnScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.RecomposeScopeImplKt;
import androidx.compose.runtime.ScopeUpdateScope;
import androidx.compose.ui.graphics.painter.Painter;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import zip.nebula.client.feature.mining.hotm.HotmPowderType;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudStat;
import zip.nebula.client.ui.hud.core.MacroHudComponents;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchGroup;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.event.RenderEvents.RenderScreenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.tracker.LootValueTracker;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.miningqol.fossil.FossilShape;
import zip.nebula.client.feature.miningqol.fossil.FossilTile;
import zip.nebula.client.feature.miningqol.fossil.FossilTransform;
public final class FossilExcavatorFeature extends SkyblockMacroBase implements FeatureBase {

    public static final FossilExcavatorFeature INSTANCE = new FossilExcavatorFeature();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final SettingCategory fossilExcavatorCategory = ConfigManager.getOrCreateCategoryWithDefaults(MiningQolModule.INSTANCE.getConfigManager(), "Fossil Excavator", null, 2, null);

    public static final KeybindSetting excavatorMacroSetting = FeatureBase.keybindSettingWithDefaults(INSTANCE, InputConstants.UNKNOWN, "Excavator Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> FossilExcavatorFeature.handleFossilExcavator(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null);

    public static final AreaRequirement reachOfTheFossilExcavator = new AreaRequirement("Reach of the Fossil Excavator", ((kotlin.jvm.functions.Function0) FossilExcavatorFeature::hasFossilExcavator));

    public static final BlockPos ANCHOR_POS = new BlockPos(19, 119, 228);

    public static final ToggleSetting focusFossilsSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), false, "Focus Fossils", "Solves for the fossil and digs it out. When off, the macro digs around the fossil without completing it.", null, null, 24, null);

    public static final ToggleSetting noDelaySetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), false, "No Delay", "Digs a tile every tick without waiting for the server to show the last dig.", null, null, 24, null);

    public static final ToggleSetting showHudSetting = SettingCategory.invokeWithDefaults(INSTANCE.getSettingCategory(), true, "Show Stats HUD", null, null, null, 28, null);

    public static final List FOSSIL_EXCAVATOR_STATS = CollectionsKt.listOf(HudComposeLocals.createFeatureHudElementDefault(INSTANCE, "Fossil Excavator Stats", null, ((kotlin.jvm.functions.Function0) FossilExcavatorFeature::shouldFossilExcavator), null, FossilExcavatorFeature.FossilExcavatorHudSingletons.INSTANCE.getComposableContent(), 10, null));

    public static final MacroStatsTracker.NamedEntry excavationsStat = INSTANCE.getSessionStats().getText("Excavations");

    public static final MacroStatsTracker.NamedEntry scrapsUsedStat = INSTANCE.getSessionStats().getText("Scraps Used");

    public static final Regex DURATION_SECONDS_REGEX = new Regex("Chisel Charges Remaining: (?<charges>\\d+)");

    public static final Regex ACTIVE_DURATION_SECONDS_REGEX = new Regex("Fossil Excavation Progress: (?<progress>[\\d.]+%)");

    public static final Regex MATCH_REGEX = new Regex("\\s*EXCAVATION COMPLETE\\s*");

    public static final Regex ACTIVE_MATCH_REGEX = new Regex("\\s*\u25ac{20,}\\s*");

    public static final Regex CURRENT_DURATION_SECONDS_REGEX = new Regex(" {4}(?<item>\\S.*?)(?: x(?<amount>\\d[\\d,]*))?\\s*");

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(1000, DurationUnit.MILLISECONDS));

    public static CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS), DurationKt.toDuration(100, DurationUnit.MILLISECONDS), DurationKt.toDuration(350, DurationUnit.MILLISECONDS), null);

    public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(DurationKt.toDuration(100, DurationUnit.MILLISECONDS), KotlinStdlib.durationZero(), DurationKt.toDuration(200, DurationUnit.MILLISECONDS), null);

    public static final long TIMEOUT_DURATION = DurationKt.toDuration(1000, DurationUnit.MILLISECONDS);

    public static ArmorStand armorStand;

    public static int charges = -1;

    public static int selectedIndex = -1;

    public static String progress;

    public static boolean active;

    public static boolean currentActive;

    public static final Map ENTRIES_BY_KEY = new LinkedHashMap();

    public static boolean primaryActive;

    public static boolean secondaryActive;

    public static final Set TRACKED_SET;

    public static final Set ACTIVE_TRACKED_SET;

    @Subscribe
    private void onRenderScreenEvent(RenderScreenEvent renderScreenEvent) {
        renderScreenEvent.getDrawContext().centeredText(MinecraftAccessor.getInstance().font, this.formatText(), renderScreenEvent.getScreen().width / 2, renderScreenEvent.getTopPos() - MinecraftAccessor.getInstance().font.lineHeight - 25, -16711936);
        if (charges != -1 && selectedIndex != -1) {
            renderScreenEvent.getDrawContext().centeredText(MinecraftAccessor.getInstance().font, "Charges: " + charges + " / " + selectedIndex, renderScreenEvent.getScreen().width / 2, renderScreenEvent.getTopPos() - MinecraftAccessor.getInstance().font.lineHeight - 10, -1);
        }
    }

    public static final boolean hasLocalPlayer(LocalPlayer player, double doubleVal, ArmorStand armorStand2) {
        Component customName = armorStand2.getCustomName();
        if (customName != null) {
            String text = customName.getString();
            if (text != null) {
                return text.contains("FOSSIL EXCAVATOR") && armorStand2.getBoundingBox().distanceToSqr(player.getEyePosition()) <= doubleVal * doubleVal;
            }
        }
        return false && armorStand2.getBoundingBox().distanceToSqr(player.getEyePosition()) <= doubleVal * doubleVal;
    }

    private void updateFossilExcavator() {
        charges = -1;
        selectedIndex = -1;
        active = false;
        currentActive = false;
        progress = null;
        ENTRIES_BY_KEY.clear();
    }

    public static final void updateFossilExcavatorNow() {
        INSTANCE.returnOrStop("The Excavator machine is out of reach.");
    }

    private boolean canFossilShape(FossilShape fossilShape, Set set, Set set2) {
        Iterable tiles = fossilShape.getTiles();
        boolean flag;
        if (tiles instanceof Collection && ((Collection) tiles).isEmpty()) {
            flag = false;
        } else {
            label52: {
                for (Object item : tiles) {
                    FossilTile fossilTile = (FossilTile) item;
                    if (!INSTANCE.matchesFossilTile(fossilTile, set)) {
                        flag = true;
                        break label52;
                    }
                }
                flag = false;
            }
        }
        if (flag) {
            return false;
        } else {
            for (FossilTile fossilTile2 : ((Iterable<FossilTile>)(set2))) {
                if (!fossilShape.getTiles().contains(fossilTile2)) {
                    return false;
                }
            }
            return true;
        }
    }

    @Override
    public boolean onFailsafeResume() {
        this.resetTransientState();
        return true;
    }

    @Override
    public void resetTransientState() {
        String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if ((textAlt != null) && (textAlt.contains("Fossil Excavator"))) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
        armorStand = null;
        primaryActive = false;
        this.updateFossilExcavator();
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return reachOfTheFossilExcavator;
    }

    private ArmorStand resolveArmorStand() {
        Object player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return null;
        } else {
            LocalPlayer player2 = ((LocalPlayer) player);
            if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
                return null;
            } else {
                double value = player2.entityInteractionRange();
                Vec3 vec = player2.position();
                double value2 = value + 3.0;
                AABB bounds = new AABB(vec.x - value2 - (double) 1, vec.y - value2 - (double) 1, vec.z - value2 - (double) 1, vec.x + value2 + (double) 1, vec.y + value2 + (double) 1, vec.z + value2 + (double) 1);
                Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
                Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(SequencesKt.filter(sequence, FossilExcavatorFeature.ArmorStandFilter.INSTANCE), new FossilExcavatorFeature.ConditionPredicate(vec, value2)), ((kotlin.jvm.functions.Function1) armorStand -> FossilExcavatorFeature.hasLocalPlayer(player2, value, (ArmorStand) armorStand)));
                Iterator it = sequence2.iterator();
                if (!it.hasNext()) {
                    player = null;
                } else {
                    Object obj = it.next();
                    if (!it.hasNext()) {
                        player = obj;
                    } else {
                        ArmorStand armorStand2 = (ArmorStand) obj;
                        float distance = armorStand2.distanceTo(player2);
                        do {
                            Object item = it.next();
                            ArmorStand armorStand3 = (ArmorStand) item;
                            float distance2 = armorStand3.distanceTo(player2);
                            if (Float.compare(distance, distance2) > 0) {
                                obj = item;
                                distance = distance2;
                            }
                        } while (it.hasNext());
                        player = obj;
                    }
                }
                return (ArmorStand)(player);
            }
        }
    }

    public final float getFossilExcavator() {
        return selectedIndex > 0 && charges >= 0 ? 1.0F - (float) charges / (float) selectedIndex : 0.0F;
    }

    public static final Integer dispatchComposeContent(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }


    public static final boolean canTimeMark(TimeMark timeMark) {
        return KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(timeMark), TIMEOUT_DURATION) > 0;
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if ((textAlt != null) && (textAlt.contains("Fossil Excavator"))) {
            String[] strs = new String[] { "Start Excavator" };
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(strs);
            if (intVal != null) {
                this.updateFossilExcavatorSafe();
            } else {
                this.updateFossilExcavatorDirect();
            }
        } else if (timeoutTimer.hasElapsed(true)) {
            ArmorStand armorStand2 = this.resolveArmorStand();
            if (armorStand2 == null) {
                this.returnOrStop("The Excavator machine is out of reach.");
            } else {
                armorStand = armorStand2;
                RotationController.invokeWithDefaults(RotationController.INSTANCE, new EntityAim(armorStand, 0.2, MinecraftAccessor.getPlayer().entityInteractionRange()), new AimSettings(true, false, ((Runnable) FossilExcavatorFeature::updateFossilExcavatorNow), ((Runnable) FossilExcavatorFeature::updateFossilExcavatorFast)), false, 4, null);
            }
        }
    }


    public static final Unit handleFossilExcavator(boolean flag) {
        if (flag) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf98450} ({@code Java_zip_nebula_client_IlIIIIIlIIIIlIIIIlllIIIIIIllIIIlIlllIlIlIlIIIlllIIIllIIlIlIIllll__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIIIIlIIIIlIIIIlllIIIIIIllIIIlIlllIlIlIlIIIlllIIIllIIlIlIIllll}
     * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
    @Override
    public native void onDisable();



    public static final boolean hasFossilExcavator() {
        return INSTANCE.resolveArmorStand() != null;
    }

    private boolean getFocusFossils() {
        return (Boolean) focusFossilsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    public static final boolean dispatchHandlerCallbackNow(Function1 callback, Object obj) {
        return (Boolean) callback.invoke(obj);
    }

    private Integer resolveTrackedSet(Set set, Set set2, Set set3, String str) {
        Object obj = null;
        Set set4 = this.collectTrackedSet(set, set2);
        Iterable iterable = set;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            int idx = ((Number) item).intValue();
            list.add(new FossilTile(idx));
        }
        Set set5;
        boolean flag;
        label121: {
            set5 = CollectionsKt.toSet((List) list);
            if (set5.isEmpty()) {
                Iterable iterable2 = set4;
                if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                    flag = true;
                } else {
                    Iterator it = iterable2.iterator();
                    flag = true;
                    while (it.hasNext()) {
                        Object item2 = it.next();
                        FossilTile fossilTile = (FossilTile) item2;
                        if (!INSTANCE.canFossilTile(fossilTile)) {
                            flag = false;
                            break;
                        }
                    }
                }
                if (flag) {
                    flag = true;
                    break label121;
                }
            }
            flag = false;
        }
        boolean matched = flag;
        if (matched) {
            if (set4.size() >= this.collectTrackedSet().size()) {
                active = true;
                return null;
            }
            Iterable iterable3 = this.collectTrackedSet();
            Iterator it2 = iterable3.iterator();
            obj = null;
            while (it2.hasNext()) {
                Object item3 = it2.next();
                FossilTile fossilTile2 = (FossilTile) item3;
                if (!set4.contains(fossilTile2) && !set3.contains(fossilTile2)) {
                    obj = item3;
                    break;
                }
            }
            FossilTile fossilTile3 = (FossilTile) obj;
            if (fossilTile3 != null) {
                return fossilTile3.getFossilTile();
            }
        }
        FossilExcavatorFeature.ExcavatorBoardState excavatorBoardState = this.resolveExcavatorBoardState(set4, set5, set3, str);
        Iterable entries = excavatorBoardState.getEntriesByKey().entrySet();
        Iterator it3 = entries.iterator();
        Object item4;
        if (!it3.hasNext()) {
            item4 = null;
        } else {
            Object item5 = it3.next();
            if (!it3.hasNext()) {
                item4 = item5;
            } else {
                Entry entry = (Entry) item5;
                int index = ((Number) entry.getValue()).intValue();
                do {
                    Object item6 = it3.next();
                    Entry entry2 = (Entry) item6;
                    int index2 = ((Number) entry2.getValue()).intValue();
                    if (index < index2) {
                        item5 = item6;
                        index = index2;
                    }
                } while (it3.hasNext());
                item4 = item5;
            }
        }
        Entry entry3 = (Entry) item4;
        if ((Entry) item4 == null) {
            if (!set3.isEmpty()) {
                return null;
            } else if (!set.isEmpty()) {
                currentActive = true;
                return null;
            } else {
                active = true;
                return null;
            }
        } else {
            Entry entry4 = entry3;
            FossilTile key = (FossilTile) entry4.getKey();
            return key.getFossilTile();
        }
    }

    private boolean getNoDelay() {
        return (Boolean) noDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private void updateFossilExcavatorSafe() {
        List items = SkyBlockMenuHelper.INSTANCE.getItems();
        ItemStack stack = (ItemStack) items.get(31);
        if (Objects.equals(stack.getItem(), Items.DYED_TERRACOTTA.green()) && activeTimeoutTimer.hasElapsed(true)) {
            Iterable itemsAlt = SkyBlockMenuHelper.INSTANCE.getItemsAlt();
            Iterator it = itemsAlt.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                Object item = it.next();
                IndexedValue indexed = (IndexedValue) item;
                if (!((ItemStack) indexed.getValue()).isEmpty() && Objects.equals(SkyBlockItemUtils.resolveText((ItemStack) indexed.getValue()), "SUSPICIOUS_SCRAP")) {
                    obj = item;
                    break;
                }
            }
            if ((IndexedValue) obj == null) {
                NebulaChatLogger.processTextSecondary(this.getMacroName(), "You've got no more scraps!");
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            } else {
                SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 31, ClickAction.PRIMARY, null, 4, null);
                scrapsUsedStat.applyDistance(1.0);
                LootValueTracker.INSTANCE.applyLabel("SUSPICIOUS_SCRAP", 1, "excavation scrap");
                ENTRIES_BY_KEY.clear();
                primaryActive = false;
                currentTimeoutTimer.reset();
            }
        }
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return excavatorMacroSetting;
    }

    /**
     * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * Bootstrap RVA: {@code 0xf98450} ({@code Java_zip_nebula_client_IlIIIIIlIIIIlIIIIlllIIIIIIllIIIlIlllIlIlIlIIIlllIIIllIIlIlIIllll__00024obliqa})
     * Original Class: {@code zip/nebula/client/IlIIIIIlIIIIlIIIIlllIIIIIIllIIIlIlllIlIlIlIIIlllIIIllIIlIlIIllll}
     * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
    @Override
    public native boolean onEnable();

    private boolean matchesFossilTile(FossilTile fossilTile, Set set) {
        return !set.contains(fossilTile) && fossilTile.getX() >= 0 && fossilTile.getY() >= 0 && fossilTile.getX() < 9 && fossilTile.getY() < 6;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return this.getFossilResearch();
    }


    public final MacroStatsTracker.NamedEntry getExcavationsStat() {
        return excavationsStat;
    }

    @Override
    public void onSchedulerBreakStart() {
        this.resetTransientState();
    }

    public static final boolean matchesTrackedSet(Set set, Integer intVal) {
        return !set.contains(intVal);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return fossilExcavatorCategory;
    }











    @Override
    public List getFeatureSettings() {
        return FOSSIL_EXCAVATOR_STATS;
    }

    private Integer resolveTrackedSet(Set set, Set set2, Set set3, Set set4, String str) {
        Iterable iterable = set;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            int idx = ((Number) item).intValue();
            list.add(new FossilTile(idx));
        }
        Set set5 = CollectionsKt.toSet((List) list);
        FossilExcavatorFeature.ExcavatorBoardState excavatorBoardState = this.resolveExcavatorBoardState(this.collectTrackedSet(set, set2), set5, set4, str);
        if (excavatorBoardState.getCounter() == 0 && set5.isEmpty()) {
            active = true;
        }
        Iterable iterable2 = set2;
        Collection list2 = new ArrayList();
        int index = 0;
        for (Object item2 : iterable2) {
            int index2 = ((Number) item2).intValue();
            if (!set4.contains(new FossilTile(index2)) && !excavatorBoardState.getTrackedSet().contains(new FossilTile(index2))) {
                list2.add(item2);
            }
        }
        Iterable iterable3 = CollectionsKt.shuffled((List) list2);
        Iterator it = iterable3.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item3 = it.next();
            if (!it.hasNext()) {
                obj = (Integer) item3;
            } else {
                index = ((Number) item3).intValue();
                obj = (Integer) excavatorBoardState.getEntriesByKey().get(new FossilTile(index));
                index = ((Number)((obj != null ? obj : 0))).intValue() * 2 + (set3.contains(index) ? 0 : 1);
                do {
                    Object item4 = it.next();
                    int index3 = ((Number) item4).intValue();
                    obj = (Integer) excavatorBoardState.getEntriesByKey().get(new FossilTile(index3));
                    index3 = ((Number)((obj != null ? obj : 0))).intValue() * 2 + (set3.contains(index3) ? 0 : 1);
                    if (index > index3) {
                        item3 = item4;
                        index = index3;
                    }
                } while (it.hasNext());
                obj = (Integer) item3;
            }
        }
        return ((java.lang.Integer)(obj));
    }

    private Set collectTrackedSet() {
        return selectedIndex < 18 ? TRACKED_SET : ACTIVE_TRACKED_SET;
    }

    public FossilExcavatorFeature() {
        super("Fossil Excavator", MiningQolModule.INSTANCE, null, 0L, 12, null);
    }

    static {
        ObliqaBootstrapGuard.ensureBootstrapped();
        $obliqa();
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(FossilExcavatorFeature.class, "focusFossils", "getFocusFossils()Z", 0), new PropertyReference1Impl(FossilExcavatorFeature.class, "noDelay", "getNoDelay()Z", 0), new PropertyReference1Impl(FossilExcavatorFeature.class, "showHud", "getShowHud()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
        FossilTile[] fossilTiles = new FossilTile[] { new FossilTile(4, 2), new FossilTile(5, 3), new FossilTile(3, 2), new FossilTile(7, 2), new FossilTile(1, 3), new FossilTile(3, 4), new FossilTile(5, 1), new FossilTile(4, 3) };
        TRACKED_SET = SetsKt.setOf(fossilTiles);
        FossilTile[] fossilTiles2 = new FossilTile[] { new FossilTile(4, 2), new FossilTile(5, 4), new FossilTile(3, 3), new FossilTile(5, 2), new FossilTile(3, 1), new FossilTile(7, 3), new FossilTile(1, 2), new FossilTile(3, 4) };
        ACTIVE_TRACKED_SET = SetsKt.setOf(fossilTiles2);
    }

    /**
     * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
     * DLL: {@code candidate.native.dll}
     * RVA: {@code 0xf98450}
     * JNI Export: {@code Java_zip_nebula_client_IlIIIIIlIIIIlIIIIlllIIIIIIllIIIlIlllIlIlIlIIIlllIIIllIIlIlIIllll__00024obliqa}
     * Original Class: {@code zip/nebula/client/IlIIIIIlIIIIlIIIIlllIIIIIIllIIIlIlllIlIlIlIIIlllIIIllIIlIlIIllll}
     */
    private static native void $obliqa();

    private void updateFossilExcavatorDirect() {
        List items = SkyBlockMenuHelper.INSTANCE.getItems();
        if (items != null) {
            List list = items;
            Set set = new LinkedHashSet();
            Set set2 = new LinkedHashSet();
            Set set3 = new LinkedHashSet();
            boolean flag = false;
            Iterator it = list.iterator();
            int idx = 0;
            while (it.hasNext()) {
                int index = idx++;
                ItemStack stack = (ItemStack) it.next();
                if (Objects.equals(stack.getItem(), Items.STAINED_GLASS_PANE.yellow())) {
                    SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                    return;
                }
                boolean matched = Objects.equals(stack.getHoverName().getString(), "Fossil");
                boolean matched2 = Objects.equals(stack.getHoverName().getString(), "Dirt");
                if (matched2) {
                    if (Objects.equals(stack.getItem(), Items.STAINED_GLASS_PANE.lime())) {
                        set3.add(index);
                    }
                    set2.add(index);
                } else {
                    if (!matched) {
                        continue;
                    }
                    set.add(index);
                }
                for (String str : ((Iterable<java.lang.String>)(SkyBlockItemUtils.resolveItems(stack)))) {
                    if (!flag) {
                        MatchResult match = KotlinStringUtils.regexFind(DURATION_SECONDS_REGEX, NebulaRuntime.parseTextSecondary(str));
                        if (match != null) {
                            MatchResult match2 = match;
                            charges = Integer.parseInt(RegexExtensionsJDK8Kt.get(match2.getGroups(), "charges").getValue());
                            if (selectedIndex == -1 || selectedIndex < charges) {
                                selectedIndex = charges;
                            }
                            flag = true;
                        }
                    }
                    if (matched && progress == null) {
                        MatchResult match3 = KotlinStringUtils.regexFind(ACTIVE_DURATION_SECONDS_REGEX, NebulaRuntime.parseTextSecondary(str));
                        if (match3 != null) {
                            MatchResult match4 = match3;
                            progress = RegexExtensionsJDK8Kt.get(match4.getGroups(), "progress").getValue();
                        }
                    }
                }
            }
            final kotlin.jvm.functions.Function1 captured1 = intVal -> FossilExcavatorFeature.matchesTrackedSet(set2, (java.lang.Integer) intVal);
            ENTRIES_BY_KEY.keySet().removeIf(((java.util.function.Predicate) arg -> FossilExcavatorFeature.dispatchHandlerCallbackNow(captured1, arg)));
            final kotlin.jvm.functions.Function1 captured2 = timeMark -> FossilExcavatorFeature.canTimeMark((kotlin.time.TimeMark) timeMark);
            ENTRIES_BY_KEY.values().removeIf(((java.util.function.Predicate) arg -> FossilExcavatorFeature.dispatchHandlerCallback(captured2, arg)));
            if (this.getNoDelay() || ENTRIES_BY_KEY.isEmpty() && CooldownTimer.hasElapsedWithDefaults(currentTimeoutTimer, false, 1, null)) {
                if (charges > 0) {
                    Iterable keys = ENTRIES_BY_KEY.keySet();
                    Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(keys, 10));
                    for (Object item : keys) {
                        int index2 = ((Number) item).intValue();
                        list2.add(new FossilTile(index2));
                    }
                    Set set4 = CollectionsKt.toSet((List) list2);
                    Iterable iterable = set2;
                    Collection list3 = new ArrayList();
                    for (Object item2 : iterable) {
                        int index3 = ((Number) item2).intValue();
                        if (!ENTRIES_BY_KEY.containsKey(index3)) {
                            list3.add(item2);
                        }
                    }
                    List list4 = (List) list3;
                    Integer intVal2;
                    if (this.getFocusFossils()) {
                        Iterable iterable2 = set3;
                        Collection list5 = new ArrayList();
                        for (Object item3 : iterable2) {
                            int index4 = ((Number) item3).intValue();
                            if (!ENTRIES_BY_KEY.containsKey(index4)) {
                                list5.add(item3);
                            }
                        }
                        intVal2 = (Integer) CollectionsKt.randomOrNull((List) list5, Random.Default);
                        if (intVal2 == null) {
                            intVal2 = this.resolveTrackedSet(set, set2, set4, progress);
                            if (intVal2 == null) {
                                intVal2 = !active && !currentActive ? null : (Integer) CollectionsKt.randomOrNull(list4, Random.Default);
                            }
                        }
                    } else {
                        intVal2 = this.resolveTrackedSet(set, set2, set3, set4, progress);
                    }
                    Integer intVal3 = intVal2;
                    if (intVal3 == null) {
                        if (!this.getFocusFossils() && ENTRIES_BY_KEY.isEmpty() && !set2.isEmpty()) {
                            this.updateFossilExcavatorCached();
                        }
                    } else {
                        SkyBlockMenuHelper.INSTANCE.updateCountAlt(intVal3, ClickAction.PRIMARY, ContainerInput.THROW);
                        ENTRIES_BY_KEY.put(intVal3, KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
                        currentTimeoutTimer.reset();
                        NebulaChatLogger.logText("Clicked slot: " + intVal3);
                    }
                }
            }
        }
    }

    private FossilExcavatorFeature.ExcavatorBoardState resolveExcavatorBoardState(Set set, Set set2, Set set3, String str) {
        int idx = 0;
        Map map = new LinkedHashMap();
        Set set4 = new LinkedHashSet();
        List list = str == null ? FossilPattern.getEntries() : FossilPattern.Companion.collectItems(str);
        for (int i = 0; i < 9; i++) {
            for (int j = 0; j < 6; j++) {
                for (FossilPattern fossilPattern : ((Iterable<FossilPattern>)(list))) {
                    for (FossilTransform fossilTransform : ((Iterable<FossilTransform>)(fossilPattern.getItems()))) {
                        FossilShape fossilShape = ((FossilShape) fossilTransform.getHandlerCallback().invoke(fossilPattern.getFossilShape())).resolveFossilShape(i, j);
                        if (this.canFossilShape(fossilShape, set, set2)) {
                            idx++;
                            Iterable tiles = fossilShape.getTiles();
                            Collection list2 = new ArrayList();
                            for (Object item : tiles) {
                                FossilTile fossilTile = (FossilTile) item;
                                if (!set2.contains(fossilTile) && !set3.contains(fossilTile)) {
                                    list2.add(item);
                                }
                            }
                            List list3 = (List) list2;
                            for (FossilTile fossilTile2 : ((Iterable<FossilTile>)(list3))) {
                                map.merge(fossilTile2, 1, ((java.util.function.BiFunction) (arg, obj) -> FossilExcavatorFeature.dispatchComposeContent(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (((Number) objVal).intValue()) + (((Number) obj2).intValue())), arg, obj)));
                            }
                            FossilTile fossilTile3 = (FossilTile) CollectionsKt.singleOrNull(list3);
                            if (fossilTile3 != null) {
                                FossilTile fossilTile4 = fossilTile3;
                                set4.add(fossilTile4);
                            }
                        }
                    }
                }
            }
        }
        return new FossilExcavatorFeature.ExcavatorBoardState(idx, map, set4);
    }

    public final String getIdle() {
        String str;
        if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), this)) {
            str = "Idle";
        } else if (this.isTravelling()) {
            str = "Travelling to the excavator";
        } else {
            str = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            str = (!(str != null) || (!str.contains("Fossil Excavator"))) ? "Opening the excavator" : (charges == -1 ? "Starting an excavation" : this.formatText());
        }
        return str;
    }

    public RouteBase getFossilResearch() {
        return SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT().contains("Fossil Research Center") ? new SimpleRoute("Fossil Excavator Travel", CollectionsKt.listOf(new WalkWaypoint(ANCHOR_POS))) : new WarpRoute("Fossil Excavator Travel", "camp", SkyBlockProfileTracker.Stage.DWARVEN_MINES, CollectionsKt.listOf(new WalkWaypoint(ANCHOR_POS)));
    }

    public static final void updateFossilExcavatorFast() {
        activeTimeoutTimer.reset();
        INSTANCE.updateFossilExcavator();
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        Entity entity = hitResult instanceof EntityHitResult ? (hitResult instanceof EntityHitResult ? (EntityHitResult) hitResult : null).getEntity() : null;
        if (!(entity instanceof RemotePlayer) || (!MobHeadTextureUtil.matchesPlayerPrimary(entity instanceof RemotePlayer ? (RemotePlayer) entity : null))) {
            InputController.INSTANCE.leftClick();
        }
    }

    private void updateFossilExcavatorCached() {
        if (primaryActive) {
            NebulaChatLogger.processTextSecondary(this.getMacroName(), "Every tile left would complete the fossil, and closing the excavator didn't end the excavation.");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
        } else {
            NebulaChatLogger.logText("Every tile left would complete the fossil, closing the excavator.");
            primaryActive = true;
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
    }

    public static final boolean shouldFossilExcavator() {
        return INSTANCE.getShowHud();
    }

    public final MacroStatsTracker.NamedEntry getScrapsUsedStat() {
        return scrapsUsedStat;
    }

    private void handleText(String str) {
        int idx = 0;
        if (Objects.equals(StringsKt.trim(str).toString(), "You didn't find anything. Maybe next time!")) {
            excavationsStat.applyDistance(1.0);
        } else if (MATCH_REGEX.matches(str)) {
            excavationsStat.applyDistance(1.0);
            secondaryActive = true;
        } else if (secondaryActive) {
            if (ACTIVE_MATCH_REGEX.matches(str)) {
                secondaryActive = false;
            } else {
                MatchResult match = CURRENT_DURATION_SECONDS_REGEX.matchEntire(str);
                if (match != null) {
                    MatchResult match2 = match;
                    String value = RegexExtensionsJDK8Kt.get(match2.getGroups(), "item").getValue();
                    if (!Objects.equals(value, "Glacite Powder") && !Objects.equals(value, "REWARDS")) {
                        label42: {
                            MatchGroup matchGroup = RegexExtensionsJDK8Kt.get(match2.getGroups(), "amount");
                            if (matchGroup != null) {
                                String value2 = matchGroup.getValue();
                                if (value2 != null) {
                                    String text = value2.replace(",", "");
                                    if (text != null) {
                                        Integer parsedInt = StringsKt.toIntOrNull(text);
                                        if (parsedInt != null) {
                                            idx = parsedInt;
                                            break label42;
                                        }
                                    }
                                }
                            }
                            idx = 1;
                        }
                        int index = idx;
                        LootValueTracker.INSTANCE.applyLabelPrimary(value, index, "excavation rewards");
                    }
                }
            }
        }
    }

    private Set collectTrackedSet(Set set, Set set2) {
        Iterable intRange = new IntRange(0, 53);
        Collection list = new ArrayList();
        for (Object item : intRange) {
            int idx = ((Number) item).intValue();
            if (!set.contains(idx) && !set2.contains(idx)) {
                list.add(item);
            }
        }
        intRange = (List) list;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
        for (Object item2 : intRange) {
            int index = ((Number) item2).intValue();
            list.add(new FossilTile(index));
        }
        return CollectionsKt.toSet((List) list);
    }

    private String formatText() {
        return currentActive ? "Fossil Completed!" : (active ? "No fossil here :(" : (this.getFocusFossils() ? "Solving..." : "Digging around the fossil..."));
    }


    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        for (String line : StringsKt.lines(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()))) {
            this.handleText(line);
        }
    }

    private boolean canFossilTile(FossilTile fossilTile) {
        Iterable iterable = this.collectTrackedSet();
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                FossilTile fossilTile2 = (FossilTile) obj;
                if (Objects.equals(fossilTile2, fossilTile)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    public static final class ArmorStandFilter implements Function1 {

        public static final FossilExcavatorFeature.ArmorStandFilter INSTANCE = new FossilExcavatorFeature.ArmorStandFilter();

        public final Boolean canStandFilter(Object obj) {
            return obj instanceof ArmorStand;
        }

        @Override
        public Object invoke(Object obj) {
            return this.canStandFilter(obj);
        }
    }

    public static final class ExcavatorBoardState {

        public final int counter;

        public final Map entriesByKey;

        public final Set trackedSet;

        public ExcavatorBoardState(int counter2, Map entriesByKey2, Set trackedSet2) {
            this.counter = counter2;
            this.entriesByKey = entriesByKey2;
            this.trackedSet = trackedSet2;
        }

        public final int getCounter() {
            return this.counter;
        }

        public final Map getEntriesByKey() {
            return this.entriesByKey;
        }

        public final Set getTrackedSet() {
            return this.trackedSet;
        }
    }

    public static final class ConditionPredicate implements Function1 {

        public final Vec3 targetPosition;

        public final double threshold;

        public ConditionPredicate(Vec3 targetPosition2, double threshold2) {
            this.targetPosition = targetPosition2;
            this.threshold = threshold2;
        }

        public final Boolean computeEntity(Entity entity) {
            return entity.position().distanceTo(this.targetPosition) < this.threshold;
        }

        @Override
        public Object invoke(Object obj) {
            return this.computeEntity((Entity) obj);
        }
    }


   public final static class FossilExcavatorHudSingletons {
      public static final FossilExcavatorFeature.FossilExcavatorHudSingletons INSTANCE = new FossilExcavatorFeature.FossilExcavatorHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1658360116, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FossilExcavatorFeature.FossilExcavatorHudSingletons.renderExcavatorHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderExcavatorHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            FossilExcavatorHudOverlay.renderFossilExcavatorNow(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }

    public static final class FossilExcavatorHudOverlay {
       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       private static final void renderFossilExcavator(Composer composer2, int idx) {
          composer2 = composer2.startRestartGroup(1069690061);
          if (composer2.shouldExecute(idx != 0, idx & 1)) {
             HudLayoutRegistry.INSTANCE.getTimestamp();
             String str = "Fossil Excavator";
             String text = "packed_ice.png";
             Object obj = null;
             String idle = FossilExcavatorFeature.INSTANCE.getIdle();
             long val = 0L;
             Object cachedValue = composer2.rememberedValue();
             Object item;
             if (cachedValue == Composer.Companion.getEmpty()) {
                long val2 = 0L;
                String text2 = idle;
                Object item2 = null;
                String text3 = "packed_ice.png";
                String text4 = "Fossil Excavator";
                Function0 action = () -> FossilExcavatorHudOverlay.resolveFossilExcavatorFeature(FossilExcavatorFeature.INSTANCE);
                str = text4;
                text = text3;
                obj = item2;
                idle = text2;
                val = val2;
                composer2.updateRememberedValue(action);
                item = action;
             } else {
                item = cachedValue;
             }

             MacroHudComponents.renderSection(
                str,
                text,
                (Painter)obj,
                idle,
                val,
                (Function0)item,
                null,
                0.0F,
                false,
                false,
                ComposableLambdaKt.rememberComposableLambda(-705879124, true, ((kotlin.jvm.functions.Function3) (columnScope, composer, number) -> FossilExcavatorHudOverlay.renderFossilExcavator(FossilExcavatorFeature.INSTANCE, (androidx.compose.foundation.layout.ColumnScope) columnScope, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                composer2,
                196662,
                6,
                980
             );
          } else {
             composer2.skipToGroupEnd();
          }

          ScopeUpdateScope scopeUpdateScope = composer2.endRestartGroup();
          if (scopeUpdateScope != null) {
             scopeUpdateScope.updateScope(((kotlin.jvm.functions.Function2) (composer, number) -> FossilExcavatorHudOverlay.renderFossilExcavator(idx, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
          }
       }

       public static final float resolveFossilExcavatorFeature(FossilExcavatorFeature fossilExcavatorFeature) {
          return fossilExcavatorFeature.getFossilExcavator();
       }

       @Composable
       @ComposableTarget(
          applier = "androidx.compose.ui.UiComposable"
       )
       public static final Unit renderFossilExcavator(FossilExcavatorFeature fossilExcavatorFeature, ColumnScope columnScope, Composer composer, int idx) {
          if (composer.shouldExecute((idx & 17) != 16, idx & 1)) {
             MacroHudComponents.renderSection(fossilExcavatorFeature.getSessionStats(), HotmPowderType.GLACITE, composer, 48 | MacroStatsTracker.COUNT);
             HudStat[] hudStats = new HudStat[]{
                MacroHudComponents.rememberUiValue(fossilExcavatorFeature.getSessionStats(), HotmPowderType.GLACITE, composer, 48 | MacroStatsTracker.COUNT, 0),
                MacroHudComponents.createText("Excavations", fossilExcavatorFeature.getExcavationsStat()),
                MacroHudComponents.createSessionTime(fossilExcavatorFeature.getSessionStats())
             };
             List list = CollectionsKt.listOf(hudStats);
             hudStats = new HudStat[]{
                MacroHudComponents.rememberUiValuePrimary(fossilExcavatorFeature.getSessionStats(), composer, MacroStatsTracker.COUNT),
                MacroHudComponents.createText("Scraps Used", fossilExcavatorFeature.getScrapsUsedStat()),
                MacroHudComponents.resolveTarget()
             };
             MacroHudComponents.renderSectionExtra(list, CollectionsKt.listOf(hudStats), composer, HudStat.COMPOSE_STABILITY | HudStat.COMPOSE_STABILITY << 3);
          } else {
             composer.skipToGroupEnd();
          }

          return Unit.INSTANCE;
       }

       public static final Unit renderFossilExcavator(int idx, Composer composer, int changed) {
          renderFossilExcavator(composer, RecomposeScopeImplKt.updateChangedFlags(idx | 1));
          return Unit.INSTANCE;
       }

       public static final void renderFossilExcavatorNow(Composer composer, int idx) {
          renderFossilExcavator(composer, idx);
       }
    }

    public static enum FossilPattern {
       TUSK("Tusk", 8, "12.5%", new FossilShape(CollectionsKt.listOf(new FossilTile[]{ new FossilTile(0, 2), new FossilTile(0, 3), new FossilTile(0, 4), new FossilTile(1, 1), new FossilTile(2, 0), new FossilTile(3, 1), new FossilTile(3, 3), new FossilTile(4, 2) })), FossilTransform.getEntries()),
       WEBBED("Webbed", 10, "10%", new FossilShape(CollectionsKt.listOf(new FossilTile[]{ new FossilTile(0, 2), new FossilTile(1, 1), new FossilTile(2, 0), new FossilTile(3, 0), new FossilTile(3, 1), new FossilTile(3, 2), new FossilTile(3, 3), new FossilTile(4, 0), new FossilTile(5, 1), new FossilTile(6, 2) })), CollectionsKt.listOf(new FossilTransform[]{FossilTransform.ROTATE_0, FossilTransform.FLIP_ROTATE_0})),
       CLUB("Club", 11, "9.1%", new FossilShape(CollectionsKt.listOf(new FossilTile[]{ new FossilTile(0, 2), new FossilTile(0, 3), new FossilTile(1, 2), new FossilTile(1, 3), new FossilTile(2, 1), new FossilTile(3, 0), new FossilTile(4, 0), new FossilTile(5, 0), new FossilTile(6, 0), new FossilTile(6, 2), new FossilTile(7, 1) })), CollectionsKt.listOf(new FossilTransform[]{FossilTransform.ROTATE_0, FossilTransform.ROTATE_180, FossilTransform.FLIP_ROTATE_0, FossilTransform.FLIP_ROTATE_180})),
       SPINE("Spine", 12, "8.3%", new FossilShape(CollectionsKt.listOf(new FossilTile[]{ new FossilTile(0, 2), new FossilTile(1, 1), new FossilTile(1, 2), new FossilTile(2, 0), new FossilTile(2, 1), new FossilTile(2, 2), new FossilTile(3, 0), new FossilTile(3, 1), new FossilTile(3, 2), new FossilTile(4, 1), new FossilTile(4, 2), new FossilTile(5, 2) })), FossilTransform.Companion.getItems()),
       CLAW("Claw", 13, "7.7%", new FossilShape(CollectionsKt.listOf(new FossilTile[]{ new FossilTile(0, 3), new FossilTile(1, 2), new FossilTile(1, 4), new FossilTile(2, 1), new FossilTile(2, 3), new FossilTile(3, 1), new FossilTile(3, 2), new FossilTile(3, 4), new FossilTile(4, 0), new FossilTile(4, 1), new FossilTile(4, 2), new FossilTile(4, 3), new FossilTile(5, 1) })), FossilTransform.getEntries()),
       FOOTPRINT("Footprint", 13, "7.7%", new FossilShape(CollectionsKt.listOf(new FossilTile[]{ new FossilTile(0, 2), new FossilTile(1, 1), new FossilTile(1, 2), new FossilTile(1, 3), new FossilTile(2, 1), new FossilTile(2, 2), new FossilTile(2, 3), new FossilTile(3, 0), new FossilTile(3, 2), new FossilTile(3, 4), new FossilTile(4, 0), new FossilTile(4, 2), new FossilTile(4, 4) })), FossilTransform.Companion.getItems()),
       HELIX("Helix", 14, "7.1%", new FossilShape(CollectionsKt.listOf(new FossilTile[]{ new FossilTile(0, 0), new FossilTile(0, 1), new FossilTile(0, 2), new FossilTile(0, 4), new FossilTile(1, 0), new FossilTile(1, 2), new FossilTile(1, 4), new FossilTile(2, 0), new FossilTile(2, 4), new FossilTile(3, 0), new FossilTile(3, 1), new FossilTile(3, 2), new FossilTile(3, 3), new FossilTile(3, 4) })), FossilTransform.getEntries()),
       UGLY("Ugly", 16, "6.2%", new FossilShape(CollectionsKt.listOf(new FossilTile[]{ new FossilTile(0, 1), new FossilTile(1, 0), new FossilTile(1, 1), new FossilTile(1, 2), new FossilTile(2, 0), new FossilTile(2, 1), new FossilTile(2, 2), new FossilTile(2, 3), new FossilTile(3, 0), new FossilTile(3, 1), new FossilTile(3, 2), new FossilTile(3, 3), new FossilTile(4, 0), new FossilTile(4, 1), new FossilTile(4, 2), new FossilTile(5, 1) })), FossilTransform.Companion.getItems());

       public static final FossilPattern.CompanionHandler Companion = new FossilPattern.CompanionHandler(null);
       public final String label;
       public final int counter;
       public final String activeLabel;
       public final FossilShape fossilShape;
       public final List items;
       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

       private FossilPattern(String label2, int counter2, String activeLabel2, FossilShape fossilShape2, List items2) {
          this.label = label2;
          this.counter = counter2;
          this.activeLabel = activeLabel2;
          this.fossilShape = fossilShape2;
          this.items = items2;
       }

       public final String getActiveLabel() {
          return this.activeLabel;
       }

       public final FossilShape getFossilShape() {
          return this.fossilShape;
       }

       public final List getItems() {
          return this.items;
       }

       public static EnumEntries getEntries() {
          return ENTRIES;
       }



       public static final class CompanionHandler {
          public CompanionHandler() {
          }

          public final List collectItems(String str) {
             Iterable entries = FossilPattern.getEntries();
             Collection list = new ArrayList();

             for (Object item : entries) {
                FossilPattern fossilPattern = (FossilPattern)item;
                if (Objects.equals(fossilPattern.getActiveLabel(), str)) {
                   list.add(item);
                }
             }

             return (List)list;
          }

          public CompanionHandler(DefaultConstructorMarker defaultMarker) {
             this();
          }
       }
    }
}
