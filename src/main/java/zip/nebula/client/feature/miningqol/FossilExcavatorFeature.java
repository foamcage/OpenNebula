package zip.nebula.client.feature.miningqol;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchGroup;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.text.jdk8.RegexExtensionsJDK8Kt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.Font;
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
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.RenderScreenEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.tracker.LootValueTracker;
import zip.nebula.client.feature.miningqol.fossil.FossilTile;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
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

public final class FossilExcavatorFeature extends SkyblockMacroBase implements FeatureBase {

    public static final FossilExcavatorFeature INSTANCE = new FossilExcavatorFeature();

    public static final KProperty<?>[] DELEGATED_PROPERTIES = new KProperty<?>[] {
        new PropertyReference1Impl(FossilExcavatorFeature.class, "focusFossils", "getFocusFossils()Z", 0),
        new PropertyReference1Impl(FossilExcavatorFeature.class, "noDelay", "getNoDelay()Z", 0),
        new PropertyReference1Impl(FossilExcavatorFeature.class, "showHud", "getShowHud()Z", 0)
    };

    public static final SettingCategory fossilExcavatorCategory = ConfigManager.getOrCreateCategoryWithDefaults(
        MiningQolModule.INSTANCE.getConfigManager(),
        "Fossil Excavator",
        null,
        2,
        null
    );

    public static final KeybindSetting excavatorMacroSetting = FeatureBase.keybindSettingWithDefaults(
        INSTANCE,
        InputConstants.UNKNOWN,
        "Excavator Macro",
        null,
        boolVal -> handleFossilExcavator((Boolean) boolVal),
        null,
        null,
        52,
        null
    );

    public static final AreaRequirement reachOfTheFossilExcavator = new AreaRequirement(
        "Reach of the Fossil Excavator",
        FossilExcavatorFeature::hasFossilExcavator
    );

    public static final BlockPos ANCHOR_POS = new BlockPos(19, 119, 228);

    public static final ToggleSetting focusFossilsSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "Focus Fossils",
        "Solves for the fossil and digs it out. When off, the macro digs around the fossil without completing it.",
        null,
        null,
        24,
        null
    );

    public static final ToggleSetting noDelaySetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        false,
        "No Delay",
        "Digs a tile every tick without waiting for the server to show the last dig.",
        null,
        null,
        24,
        null
    );

    public static final ToggleSetting showHudSetting = SettingCategory.invokeWithDefaults(
        INSTANCE.getSettingCategory(),
        true,
        "Show Stats HUD",
        null,
        null,
        null,
        28,
        null
    );

    public static final List<?> FOSSIL_EXCAVATOR_STATS = CollectionsKt.listOf(
        HudComposeLocals.createFeatureHudElementDefault(
            INSTANCE,
            "Fossil Excavator Stats",
            null,
            FossilExcavatorFeature::shouldFossilExcavator,
            null,
            FossilExcavatorHudOverlay.COMPOSABLE_CONTENT,
            10,
            null
        )
    );

    public static final MacroStatsTracker.NamedEntry excavationsStat = INSTANCE.getSessionStats().getText("Excavations");
    public static final MacroStatsTracker.NamedEntry scrapsUsedStat = INSTANCE.getSessionStats().getText("Scraps Used");

    public static final Regex DURATION_SECONDS_REGEX = new Regex("Chisel Charges Remaining: (?<charges>\\d+)");
    public static final Regex ACTIVE_DURATION_SECONDS_REGEX = new Regex("Fossil Excavation Progress: (?<progress>[\\d.]+%)");
    public static final Regex MATCH_REGEX = new Regex("\\s*EXCAVATION COMPLETE\\s*");
    public static final Regex ACTIVE_MATCH_REGEX = new Regex("\\s*\u25ac{20,}\\s*");
    public static final Regex CURRENT_DURATION_SECONDS_REGEX = new Regex(" {4}(?<item>\\S.*?)(?: x(?<amount>\\d[\\d,]*))?\\s*");

    public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(1000, DurationUnit.MILLISECONDS));
    public static CooldownTimer activeTimeoutTimer = new CooldownTimer(
        DurationKt.toDuration(500, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
        DurationKt.toDuration(350, DurationUnit.MILLISECONDS),
        null
    );
    public static final CooldownTimer currentTimeoutTimer = new CooldownTimer(
        DurationKt.toDuration(100, DurationUnit.MILLISECONDS),
        KotlinStdlib.durationZero(),
        DurationKt.toDuration(200, DurationUnit.MILLISECONDS),
        null
    );
    public static final long TIMEOUT_DURATION = DurationKt.toDuration(1000, DurationUnit.MILLISECONDS);

    public static ArmorStand armorStand;
    public static int charges = -1;
    public static int selectedIndex = -1;
    public static String progress;
    public static boolean active;
    public static boolean currentActive;
    public static final Map<Integer, TimeMark> ENTRIES_BY_KEY = new LinkedHashMap<>();
    public static boolean primaryActive;
    public static boolean secondaryActive;

    public FossilExcavatorFeature() {
        super("Fossil Excavator", MiningQolModule.INSTANCE, null, 0L, 12, null);
    }

    @Override
    public SettingCategory getSettingCategory() {
        return fossilExcavatorCategory;
    }

    @Override
    public KeybindSetting getToggleKeybind() {
        return excavatorMacroSetting;
    }

    @Override
    public AreaRequirement getOverlayHud() {
        return reachOfTheFossilExcavator;
    }

    @Override
    public NamedSettingOption getTargetLocation() {
        return getFossilResearch();
    }

    @Override
    @SuppressWarnings("rawtypes")
    public List getFeatureSettings() {
        return FOSSIL_EXCAVATOR_STATS;
    }

    public final MacroStatsTracker.NamedEntry getExcavationsStat() {
        return excavationsStat;
    }

    public final MacroStatsTracker.NamedEntry getScrapsUsedStat() {
        return scrapsUsedStat;
    }

    public final float getFossilExcavator() {
        if (selectedIndex > 0 && charges >= 0) {
            return 1.0F - (float) charges / (float) selectedIndex;
        }
        return 0.0F;
    }

    public final String getIdle() {
        if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), this)) {
            return "Idle";
        }
        if (isTravelling()) {
            return "Travelling to the excavator";
        }
        String openTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (openTitle == null || !openTitle.contains("Fossil Excavator")) {
            return "Opening the excavator";
        }
        if (charges == -1) {
            return "Starting an excavation";
        }
        return formatExcavationStatus();
    }

    public RouteBase getFossilResearch() {
        if (SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT().contains("Fossil Research Center")) {
            return new SimpleRoute("Fossil Excavator Travel", CollectionsKt.listOf(new WalkWaypoint(ANCHOR_POS)));
        }
        return new WarpRoute(
            "Fossil Excavator Travel",
            "camp",
            SkyBlockProfileTracker.Stage.DWARVEN_MINES,
            CollectionsKt.listOf(new WalkWaypoint(ANCHOR_POS))
        );
    }

    boolean isFocusFossilsEnabled() {
        return (Boolean) focusFossilsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private boolean getNoDelay() {
        return (Boolean) noDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
    }

    private boolean getShowHud() {
        return (Boolean) showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
    }

    public static final boolean shouldFossilExcavator() {
        return INSTANCE.getShowHud();
    }

    public static final boolean hasFossilExcavator() {
        return INSTANCE.resolveExcavatorArmorStand() != null;
    }

    public static final Unit handleFossilExcavator(boolean pressed) {
        if (pressed) {
            MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
        }
        return Unit.INSTANCE;
    }

    public static final void updateFossilExcavatorNow() {
        INSTANCE.returnOrStop("The Excavator machine is out of reach.");
    }

    public static final void updateFossilExcavatorFast() {
        activeTimeoutTimer.reset();
        INSTANCE.clearBoardState();
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        Entity hitEntity = hitResult instanceof EntityHitResult entityHit ? entityHit.getEntity() : null;
        if (!(hitEntity instanceof RemotePlayer remotePlayer) || !MobHeadTextureUtil.matchesPlayerPrimary(remotePlayer)) {
            InputController.INSTANCE.leftClick();
        }
    }

    @Override
    public boolean onEnable() {
        if (SkyBlockMenuHelper.INSTANCE.resolveCount("SUSPICIOUS_SCRAP", true) == 0) {
            NebulaChatLogger.processTextSecondary(getMacroName(), "You need Suspicious Scrap in your inventory!");
            return false;
        }
        if (SkyBlockMenuHelper.INSTANCE.resolveCount("CHISEL", true) == 0) {
            NebulaChatLogger.processTextSecondary(getMacroName(), "You need any kind of Chisel in your inventory!");
            return false;
        }
        clearBoardState();
        armorStand = resolveExcavatorArmorStand();
        if (armorStand == null) {
            NebulaChatLogger.processTextSecondary(getMacroName(), "The Excavator machine is out of reach!");
            return false;
        }
        return true;
    }

    @Override
    public void onDisable() {
        armorStand = null;
        primaryActive = false;
        secondaryActive = false;
        clearBoardState();
    }

    @Override
    public boolean onFailsafeResume() {
        resetTransientState();
        return true;
    }

    @Override
    public void onSchedulerBreakStart() {
        resetTransientState();
    }

    @Override
    public void resetTransientState() {
        String openTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (openTitle != null && openTitle.contains("Fossil Excavator")) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
        armorStand = null;
        primaryActive = false;
        clearBoardState();
    }

    private void clearBoardState() {
        charges = -1;
        selectedIndex = -1;
        active = false;
        currentActive = false;
        progress = null;
        ENTRIES_BY_KEY.clear();
    }

    @Subscribe
    public final void onRenderScreenEvent(RenderScreenEvent renderScreenEvent) {
        Font font = MinecraftAccessor.getInstance().font;
        int centerX = renderScreenEvent.getScreen().width / 2;
        int statusY = renderScreenEvent.getTopPos() - font.lineHeight - 25;
        renderScreenEvent.getDrawContext().centeredText(font, formatExcavationStatus(), centerX, statusY, -16711936);
        if (charges != -1 && selectedIndex != -1) {
            int chargesY = renderScreenEvent.getTopPos() - font.lineHeight - 10;
            renderScreenEvent.getDrawContext().centeredText(
                font,
                "Charges: " + charges + " / " + selectedIndex,
                centerX,
                chargesY,
                -1
            );
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        String openTitle = SkyBlockMenuHelper.INSTANCE.getTextAlt();
        if (openTitle != null && openTitle.contains("Fossil Excavator")) {
            Integer startButtonSlot = SkyBlockMenuHelper.INSTANCE.resolveCountFallback(new String[] { "Start Excavator" });
            if (startButtonSlot != null) {
                tryStartNewExcavation();
            } else {
                tickActiveExcavationBoard();
            }
            return;
        }
        if (!timeoutTimer.hasElapsed(true)) {
            return;
        }
        ArmorStand machineStand = resolveExcavatorArmorStand();
        if (machineStand == null) {
            returnOrStop("The Excavator machine is out of reach.");
            return;
        }
        armorStand = machineStand;
        RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            new EntityAim(armorStand, 0.2, MinecraftAccessor.getPlayer().entityInteractionRange()),
            new AimSettings(true, false, FossilExcavatorFeature::updateFossilExcavatorNow, FossilExcavatorFeature::updateFossilExcavatorFast),
            false,
            4,
            null
        );
    }

    private void tryStartNewExcavation() {
        List<?> menuItems = SkyBlockMenuHelper.INSTANCE.getItems();
        ItemStack startStack = (ItemStack) menuItems.get(31);
        if (!Objects.equals(startStack.getItem(), Items.DYED_TERRACOTTA.green()) || !activeTimeoutTimer.hasElapsed(true)) {
            return;
        }
        if (!hasSuspiciousScrapInPlayerInventory()) {
            NebulaChatLogger.processTextSecondary(getMacroName(), "You've got no more scraps!");
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 31, ClickAction.PRIMARY, null, 4, null);
        scrapsUsedStat.applyDistance(1.0);
        LootValueTracker.INSTANCE.applyLabel("SUSPICIOUS_SCRAP", 1, "excavation scrap");
        ENTRIES_BY_KEY.clear();
        primaryActive = false;
        currentTimeoutTimer.reset();
    }

    private static boolean hasSuspiciousScrapInPlayerInventory() {
        for (Object rawIndexed : SkyBlockMenuHelper.INSTANCE.getItemsAlt()) {
            IndexedValue<?> indexed = (IndexedValue<?>) rawIndexed;
            ItemStack stack = (ItemStack) indexed.getValue();
            if (!stack.isEmpty() && Objects.equals(SkyBlockItemUtils.resolveText(stack), "SUSPICIOUS_SCRAP")) {
                return true;
            }
        }
        return false;
    }

    private void tickActiveExcavationBoard() {
        List<?> menuItems = SkyBlockMenuHelper.INSTANCE.getItems();
        if (menuItems == null) {
            return;
        }
        Set<Integer> fossilSlots = new LinkedHashSet<>();
        Set<Integer> dirtSlots = new LinkedHashSet<>();
        Set<Integer> highlightDirtSlots = new LinkedHashSet<>();
        if (!scanExcavationGrid(menuItems, fossilSlots, dirtSlots, highlightDirtSlots)) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            return;
        }
        ENTRIES_BY_KEY.keySet().removeIf(slot -> !dirtSlots.contains(slot));
        ENTRIES_BY_KEY.values().removeIf(mark -> KotlinStdlib.durationCompare(KotlinStdlib.timeMarkElapsedNow(mark), TIMEOUT_DURATION) > 0);
        boolean readyToClick = getNoDelay()
            || (ENTRIES_BY_KEY.isEmpty() && CooldownTimer.hasElapsedWithDefaults(currentTimeoutTimer, false, 1, null));
        if (!readyToClick || charges <= 0) {
            return;
        }
        Set<FossilTile> pendingTiles = FossilExcavatorSolver.toFossilTiles(ENTRIES_BY_KEY.keySet());
        Integer nextSlot = FossilExcavatorSolver.selectNextDigSlot(
            this,
            fossilSlots,
            dirtSlots,
            highlightDirtSlots,
            pendingTiles,
            progress
        );
        if (nextSlot == null) {
            if (!isFocusFossilsEnabled() && ENTRIES_BY_KEY.isEmpty() && !dirtSlots.isEmpty()) {
                closeBoardToAvoidCompletion();
            }
            return;
        }
        SkyBlockMenuHelper.INSTANCE.updateCountAlt(nextSlot, ClickAction.PRIMARY, ContainerInput.THROW);
        ENTRIES_BY_KEY.put(nextSlot, KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow()));
        currentTimeoutTimer.reset();
        NebulaChatLogger.logText("Clicked slot: " + nextSlot);
    }

    private static boolean scanExcavationGrid(
        List<?> menuItems,
        Set<Integer> fossilSlots,
        Set<Integer> dirtSlots,
        Set<Integer> highlightDirtSlots
    ) {
        boolean chargesParsed = false;
        for (int index = 0; index < menuItems.size(); index++) {
            ItemStack stack = (ItemStack) menuItems.get(index);
            if (Objects.equals(stack.getItem(), Items.STAINED_GLASS_PANE.yellow())) {
                return false;
            }
            String hoverName = stack.getHoverName().getString();
            boolean isFossil = Objects.equals(hoverName, "Fossil");
            boolean isDirt = Objects.equals(hoverName, "Dirt");
            if (isDirt) {
                if (Objects.equals(stack.getItem(), Items.STAINED_GLASS_PANE.lime())) {
                    highlightDirtSlots.add(index);
                }
                dirtSlots.add(index);
            } else if (isFossil) {
                fossilSlots.add(index);
            } else {
                continue;
            }
            chargesParsed = parseTileLore(stack, isFossil, chargesParsed);
        }
        return true;
    }

    private static boolean parseTileLore(ItemStack stack, boolean isFossil, boolean chargesAlreadyParsed) {
        boolean chargesFound = chargesAlreadyParsed;
        for (Object rawLore : SkyBlockItemUtils.resolveItems(stack)) {
            String stripped = NebulaRuntime.parseTextSecondary((String) rawLore);
            if (!chargesFound) {
                MatchResult chargeMatch = KotlinStringUtils.regexFind(DURATION_SECONDS_REGEX, stripped);
                if (chargeMatch != null) {
                    charges = Integer.parseInt(RegexExtensionsJDK8Kt.get(chargeMatch.getGroups(), "charges").getValue());
                    if (selectedIndex == -1 || selectedIndex < charges) {
                        selectedIndex = charges;
                    }
                    chargesFound = true;
                }
            }
            if (isFossil && progress == null) {
                MatchResult progressMatch = KotlinStringUtils.regexFind(ACTIVE_DURATION_SECONDS_REGEX, stripped);
                if (progressMatch != null) {
                    progress = RegexExtensionsJDK8Kt.get(progressMatch.getGroups(), "progress").getValue();
                }
            }
        }
        return chargesFound;
    }

    private void closeBoardToAvoidCompletion() {
        if (primaryActive) {
            NebulaChatLogger.processTextSecondary(
                getMacroName(),
                "Every tile left would complete the fossil, and closing the excavator didn't end the excavation."
            );
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
            return;
        }
        NebulaChatLogger.logText("Every tile left would complete the fossil, closing the excavator.");
        primaryActive = true;
        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
    }

    private ArmorStand resolveExcavatorArmorStand() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null || SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
            return null;
        }
        double reach = player.entityInteractionRange();
        double searchRadius = reach + 3.0;
        Vec3 pos = player.position();
        double boxRadius = searchRadius + 1.0;
        AABB bounds = new AABB(
            pos.x - boxRadius,
            pos.y - boxRadius,
            pos.z - boxRadius,
            pos.x + boxRadius,
            pos.y + boxRadius,
            pos.z + boxRadius
        );
        Sequence<?> stands = SequencesKt.filter(
            MobHeadTextureUtil.resolveSequenceForBounds(bounds),
            obj -> obj instanceof ArmorStand stand
                && stand.position().distanceTo(pos) < searchRadius
                && isExcavatorStandWithinReach(player, reach, stand)
        );
        ArmorStand closest = null;
        float bestDistance = Float.MAX_VALUE;
        Iterator<?> it = stands.iterator();
        while (it.hasNext()) {
            ArmorStand stand = (ArmorStand) it.next();
            float dist = stand.distanceTo(player);
            if (dist < bestDistance) {
                bestDistance = dist;
                closest = stand;
            }
        }
        return closest;
    }

    private static boolean isExcavatorStandWithinReach(LocalPlayer player, double reach, ArmorStand stand) {
        Component customName = stand.getCustomName();
        if (customName == null) {
            return false;
        }
        String nameText = customName.getString();
        return nameText != null
            && nameText.contains("FOSSIL EXCAVATOR")
            && stand.getBoundingBox().distanceToSqr(player.getEyePosition()) <= reach * reach;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        for (String line : StringsKt.lines(NebulaRuntime.parseTextSecondary(receive.getMessage().getString()))) {
            processChatLine(line);
        }
    }

    private void processChatLine(String line) {
        if (Objects.equals(StringsKt.trim(line).toString(), "You didn't find anything. Maybe next time!")) {
            excavationsStat.applyDistance(1.0);
            return;
        }
        if (MATCH_REGEX.matches(line)) {
            excavationsStat.applyDistance(1.0);
            secondaryActive = true;
            return;
        }
        if (!secondaryActive) {
            return;
        }
        if (ACTIVE_MATCH_REGEX.matches(line)) {
            secondaryActive = false;
            return;
        }
        MatchResult rewardMatch = CURRENT_DURATION_SECONDS_REGEX.matchEntire(line);
        if (rewardMatch == null) {
            return;
        }
        String itemName = RegexExtensionsJDK8Kt.get(rewardMatch.getGroups(), "item").getValue();
        if (Objects.equals(itemName, "Glacite Powder") || Objects.equals(itemName, "REWARDS")) {
            return;
        }
        int amount = parseRewardAmount(RegexExtensionsJDK8Kt.get(rewardMatch.getGroups(), "amount"));
        LootValueTracker.INSTANCE.applyLabelPrimary(itemName, amount, "excavation rewards");
    }

    private static int parseRewardAmount(MatchGroup amountGroup) {
        if (amountGroup == null || amountGroup.getValue() == null) {
            return 1;
        }
        Integer parsed = StringsKt.toIntOrNull(amountGroup.getValue().replace(",", ""));
        return parsed != null ? parsed : 1;
    }

    private String formatExcavationStatus() {
        if (currentActive) {
            return "Fossil Completed!";
        }
        if (active) {
            return "No fossil here :(";
        }
        return isFocusFossilsEnabled() ? "Solving..." : "Digging around the fossil...";
    }

    public record ExcavatorBoardState(int counter, Map<FossilTile, Integer> entriesByKey, Set<FossilTile> trackedSet) {

        public int getCounter() {
            return this.counter;
        }

        public Map<FossilTile, Integer> getEntriesByKey() {
            return this.entriesByKey;
        }

        public Set<FossilTile> getTrackedSet() {
            return this.trackedSet;
        }
    }
}
