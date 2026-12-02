package zip.nebula.client.feature.autonucleus.setup;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalChamberDetector;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsRegion;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPlacementTracker;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.temple.JungleTempleController;
import zip.nebula.client.feature.combat.BalMacroFeature;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.bal.BalBossFightTask;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.DropsPickerTask;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;

public final class NucleusSlotQueue {

    public static final NucleusSlotQueue INSTANCE = new NucleusSlotQueue();

    public static final List items;

    public static final HashMap entriesMap = new HashMap();

    public static int count;

    public static Vec3 position;

    static {
        EquipmentSlot[] equipmentSlots = new EquipmentSlot[] {
            EquipmentSlot.HEAD,
            EquipmentSlot.MAINHAND,
            EquipmentSlot.OFFHAND
        };
        items = CollectionsKt.listOf(equipmentSlots);
    }

    private String resolveText() {
        CharSequence activeQueue = KotlinStdlib.joinToString(
            HotbarSlotStack.INSTANCE.getTaskQueue(),
            null,
            null,
            null,
            0,
            null,
            (Function1) slotSwap -> NucleusSlotQueue.resolveSlotAlt((HotbarSlotStack.SlotSwap) slotSwap),
            31
        );
        CharSequence activeDescription = activeQueue.length() == 0 ? "none" : activeQueue;
        if (HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty()) {
            return activeDescription.toString();
        }
        String pendingDescription = KotlinStdlib.joinToString(
            HotbarSlotStack.INSTANCE.getPrimaryTaskQueue(),
            null,
            null,
            null,
            0,
            null,
            (Function1) pair -> NucleusSlotQueue.resolveSlot((Pair) pair),
            31
        );
        return activeDescription + ", queued " + pendingDescription;
    }

    public static final CharSequence resolveSlot(Pair pair) {
        HotbarSlotStack.SlotSwap swap = (HotbarSlotStack.SlotSwap) pair.getFirst();
        return swap.getOwner() + " slot " + (swap.getSlot() + 1);
    }

    public static final CharSequence resolveText(LocalPlayer player, Entity entity) {
        String distanceText = PowderMacroLogger.invokeWithDefaults(
            PowderMacroLogger.INSTANCE,
            (double) entity.distanceTo(player),
            0,
            1,
            null
        );
        return INSTANCE.resolveTextExtra(entity) + " " + distanceText + " away";
    }

    public final void setText(String str) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        Sequence nearbySequence = SequencesKt.filter(
            MobHeadTextureUtil.resolveSequenceForBounds(WorldUtils.cubeAround(player.position(), 16.0)),
            (Function1) entity -> NucleusSlotQueue.canHandleLocalPlayer(player, (Entity) entity)
        );
        Comparator byDistance = (left, right) -> ComparisonsKt.compareValues(
            ((Entity) left).distanceTo(player),
            ((Entity) right).distanceTo(player)
        );
        List nearbyEntities = SequencesKt.toList(SequencesKt.sortedWith(nearbySequence, byDistance));
        String formattedEntities = KotlinStringUtils.joinToString(
            CollectionsKt.take(nearbyEntities, 40),
            " | ",
            (Function1) entity -> NucleusSlotQueue.resolveText(player, (Entity) entity)
        );
        String overflowSuffix = nearbyEntities.size() > 40 ? " | " + (nearbyEntities.size() - 40) + " more" : "";
        NebulaChatLogger.logText("Auto Nucleus", "Around (" + str + "): " + formattedEntities + overflowSuffix);
        NebulaChatLogger.logText("Auto Nucleus", "Nearest pedestal: " + describeNearestPedestal(player.blockPosition()));
    }

    private static String describeNearestPedestal(BlockPos origin) {
        CrystalChamberDetector.ChamberBox chamberBox = CrystalChamberDetector.INSTANCE.findNearestChamber(origin, 16);
        if (chamberBox == null) {
            return "none within 16";
        }
        String crystalPos = PowderMacroLogger.INSTANCE.resolveVarGetY(chamberBox.getCrystal());
        String roofCenter = PowderMacroLogger.INSTANCE.resolveVarGetY(chamberBox.getRoofCenter());
        return "crystal " + crystalPos + ", stand " + roofCenter + ", top y " + chamberBox.getTop();
    }

    public final String resolveEmpty(ItemStack stack) {
        if (stack.isEmpty()) {
            return "empty";
        }
        String displayName = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
        CharSequence itemId = SkyBlockItemUtils.resolveText(stack);
        CharSequence idLabel = itemId.length() == 0 ? "no id" : itemId;
        return displayName + " x" + stack.getCount() + " (" + idLabel + ")";
    }

    public static final CharSequence resolveText(String str) {
        return str + " " + CrystalPlacementTracker.INSTANCE.computeSecondaryEntries(str);
    }

    public final ItemStack resolveItems(ArmorStand armorStand) {
        for (Object item : items) {
            ItemStack stack = armorStand.getItemBySlot((EquipmentSlot) item);
            if (!stack.isEmpty()) {
                return stack;
            }
        }
        return null;
    }

    public final String getText() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        return switch (hitResult) {
            case EntityHitResult entityHit -> this.resolveTextExtra(entityHit.getEntity());
            case BlockHitResult blockHit -> blockHit.getType() == HitResult.Type.MISS
                ? "nothing"
                : PowderMacroLogger.INSTANCE.resolveTextEntry(blockHit.getBlockPos());
            case null, default -> "nothing";
        };
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (this.shouldQueueReady()) {
            NebulaChatLogger.logText("Auto Nucleus", "World changed");
        }
        position = null;
    }

    private String resolveTextSecondary() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return "snapshot | no player";
        }
        List<String> sections = new ArrayList<>();
        appendMacroSections(sections);
        sections.add(describePlayerVitals(player));
        sections.add(describeAreaStatus(player));
        sections.add(describeHandAndHolder());
        sections.add(describeMovementAndCombat());
        sections.add("crosshair " + this.getText());
        sections.add("crystals " + KotlinStdlib.joinToString(
            CrystalPlacementTracker.INSTANCE.getItems(),
            null,
            null,
            null,
            0,
            null,
            (Function1) str -> NucleusSlotQueue.resolveText((String) str),
            31
        ));
        sections.add(describeTempleStatus());
        sections.add(describeInventoryAndScreen());
        return "snapshot | " + KotlinStringUtils.joinToString(sections, " | ");
    }

    private static void appendMacroSections(List<String> sections) {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        String macroName = activeMacro != null && activeMacro.getMacroName() != null
            ? activeMacro.getMacroName()
            : "no macro";
        sections.add(macroName + " " + describeMacroStatus(activeMacro));
        if (Objects.equals(activeMacro, AutoNucleusFeature.INSTANCE)) {
            sections.add("run " + AutoNucleusFeature.INSTANCE.getIdle());
        }
        if (BalBossFightTask.INSTANCE.isRunning() && !Objects.equals(activeMacro, AutoNucleusFeature.INSTANCE)) {
            sections.add("bal " + BalBossFightTask.INSTANCE.getText());
        }
    }

    private static String describeMacroStatus(MacroBase activeMacro) {
        if (activeMacro == null) {
            return "running";
        }
        MacroInterruptType pauseReason = activeMacro.getPauseReason();
        if (pauseReason != null) {
            return "paused " + pauseReason.name();
        }
        return activeMacro.isTravelling() ? "travelling" : "running";
    }

    private static String describePlayerVitals(LocalPlayer player) {
        String posText = PowderMacroLogger.INSTANCE.resolveText(player.position());
        String yawText = PowderMacroLogger.INSTANCE.resolveTextExtra(player.getYRot());
        String pitchText = PowderMacroLogger.INSTANCE.resolveTextExtra(player.getXRot());
        String healthText = PowderMacroLogger.invokeWithDefaultsAlt(PowderMacroLogger.INSTANCE, player.getHealth(), 0, 1, null);
        return "pos " + posText + " yaw " + yawText + " pitch " + pitchText + ", ground " + player.onGround() + ", health " + healthText;
    }

    private static String describeAreaStatus(LocalPlayer player) {
        String area = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
        boolean inNucleus = CrystalHollowsRegion.CompanionHandler.matchesContext(
            CrystalHollowsRegion.Companion,
            player.position(),
            0.0,
            2,
            null
        );
        String server = SkyBlockProfileTracker.INSTANCE.getTEXT();
        return "area \"" + area + "\", in nucleus " + inNucleus + ", server \"" + server + "\"";
    }

    private String describeHandAndHolder() {
        return "hand " + this.resolvePlayer() + ", holder " + this.resolveText() + " (settled " + HotbarSlotStack.INSTANCE.isState() + ")";
    }

    private String describeMovementAndCombat() {
        String pathState = describePathfindingState();
        String aimState = describeAimState();
        String aimLockSuffix = RotationController.INSTANCE.isStateSecondary() ? " (locked)" : "";
        String routeState = describeRouteState();
        boolean dropsRunning = DropsPickerTask.INSTANCE.isRunning();
        boolean loadoutRunning = LoadoutSwapperTask.INSTANCE.isRunning();
        String combatState = this.describeCombatState();
        return "path " + pathState
            + ", aim " + aimState + aimLockSuffix
            + ", route " + routeState
            + ", drops " + dropsRunning
            + ", loadout " + loadoutRunning
            + ", combat " + combatState;
    }

    private static String describePathfindingState() {
        if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
            return "idle";
        }
        Vec3 nextPosition = PathfindingEngine.INSTANCE.getPosition();
        String nextText = nextPosition != null ? PowderMacroLogger.INSTANCE.resolveText(nextPosition) : null;
        if (nextText == null) {
            nextText = "-";
        }
        String teleportSuffix = PathfindingEngine.INSTANCE.shouldPathfindingEngineFast() ? " teleporting" : "";
        return "running, next " + nextText + teleportSuffix;
    }

    private static String describeAimState() {
        RotationHandle handle = RotationController.INSTANCE.getRotationHandle();
        if (handle == null) {
            return "none";
        }
        String simpleName = Reflection.getOrCreateKotlinClass(handle.getClientInterface().getClass()).getSimpleName();
        return simpleName + " on target " + handle.isStatePrimary();
    }

    private static String describeRouteState() {
        if (!RouteExecutor.INSTANCE.isRunning()) {
            return "idle";
        }
        String routeShortName = KotlinStringUtils.substringAfterLast(RouteExecutor.INSTANCE.getRouteData().getDisplayName(), '/');
        int currentWaypoint = RouteExecutor.INSTANCE.getCount() + 1;
        int totalWaypoints = RouteExecutor.INSTANCE.getRouteData().getWaypoints().size();
        return routeShortName + " at " + currentWaypoint + "/" + totalWaypoints;
    }

    private String describeCombatState() {
        CombatTarget combatTarget = FireVeilController.INSTANCE.getFB();
        if (combatTarget == null || !FireVeilController.INSTANCE.isRunning()) {
            return "idle";
        }
        LivingEntity targetEntity = combatTarget.getTargetEntity();
        if (targetEntity == null) {
            return "idle";
        }
        String formattedTarget = this.resolveTextExtra(targetEntity);
        return formattedTarget != null ? formattedTarget : "idle";
    }

    private static String describeTempleStatus() {
        String scentText = JungleTempleController.INSTANCE.checkTimestamp()
            ? ((1200000L - (System.currentTimeMillis() - JungleTempleController.INSTANCE.getTimestamp())) / 1000L) + "s left"
            : "none";
        Collection trackedSet = JungleTempleController.INSTANCE.getTrackedSet();
        Collection keepersCollection = trackedSet.isEmpty() ? CollectionsKt.listOf("none") : trackedSet;
        String keepersDone = KotlinStdlib.joinToString(keepersCollection, null, null, null, 0, null, null, 63);
        boolean templeOpened = JungleTempleController.INSTANCE.getActiveComponent();
        boolean robotOpened = JungleTempleController.INSTANCE.isSecondaryActive();
        return "scent " + scentText
            + ", keepers done " + keepersDone
            + ", temple opened " + templeOpened
            + ", robot opened " + robotOpened;
    }

    private static String describeInventoryAndScreen() {
        int freeSlots = SkyBlockMenuHelper.INSTANCE.getCountSecondary();
        return "free slots " + freeSlots + ", screen " + describeCurrentScreen();
    }

    private static String describeCurrentScreen() {
        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        if (screen == null || screen.getTitle() == null) {
            return "none";
        }
        String rawTitle = screen.getTitle().getString();
        if (rawTitle == null) {
            return "none";
        }
        String parsedTitle = NebulaRuntime.parseTextSecondary(rawTitle);
        return parsedTitle != null ? parsedTitle : "none";
    }

    public final void setAutoNucleus(String str) {
        NebulaChatLogger.logText("Auto Nucleus", "Dump: " + str);
        logSetupSnapshot(LobbySetupFeature.INSTANCE.getUiState());
        NebulaChatLogger.logText(
            "Auto Nucleus",
            "Crystals widget (seen " + CrystalPlacementTracker.INSTANCE.isSecondaryActive() + "): "
                + KotlinStringUtils.joinToString(CrystalPlacementTracker.INSTANCE.getEntriesList(), " | ")
        );
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            this.logPlayerInventorySnapshot(player, str);
        }
    }

    private static void logSetupSnapshot(NucleusRouteValidator uiState) {
        if (uiState == null) {
            NebulaChatLogger.logText("Auto Nucleus", "Setup: none");
            return;
        }
        String warning = uiState.getLabelAlt();
        String warningSuffix = warning != null ? ", " + warning : "";
        NebulaChatLogger.logText(
            "Auto Nucleus",
            "Setup: lobby \"" + uiState.getLabel()
                + "\" (now \"" + SkyBlockProfileTracker.INSTANCE.getTEXT()
                + "\"), can start " + uiState.isReadyPrimary() + warningSuffix
        );
        int idx = 0;
        for (Object item : uiState.getStateList()) {
            int zoneIndex = idx++;
            if (zoneIndex < 0) {
                CollectionsKt.throwIndexOverflow();
            }
            CrystalZoneState zoneState = (CrystalZoneState) item;
            String spotsFormatted = KotlinStdlib.joinToString(
                zoneState.getSpots().entrySet(),
                null,
                null,
                null,
                0,
                null,
                (Function1) entry -> NucleusSlotQueue.resolveTextAlt((Entry) entry),
                31
            );
            NebulaChatLogger.logText(
                "Auto Nucleus",
                "Setup " + (zoneIndex + 1) + ". " + zoneState.getZone().getLabel()
                    + ": " + zoneState.getReadinessStatus()
                    + ", pedestal found " + zoneState.isVisited()
                    + ", leg " + zoneState.getProgress().getText()
                    + " | " + spotsFormatted
            );
        }
        NebulaChatLogger.logText("Auto Nucleus", "Setup back: " + uiState.getUiState().getText());
    }

    private void logPlayerInventorySnapshot(LocalPlayer player, String dumpReason) {
        List<String> nonEmptySlots = new ArrayList<>();
        Iterator slotIterator = RangesKt.until(0, 36).iterator();
        while (slotIterator.hasNext()) {
            int slotIndex = ((IntIterator) slotIterator).nextInt();
            ItemStack itemStack = player.getInventory().getItem(slotIndex);
            if (!itemStack.isEmpty()) {
                nonEmptySlots.add((slotIndex + 1) + ": " + INSTANCE.resolveEmpty(itemStack));
            }
        }
        NebulaChatLogger.logText(
            "Auto Nucleus",
            "Inventory (" + SkyBlockMenuHelper.INSTANCE.getCountSecondary() + " free): "
                + KotlinStringUtils.joinToString(nonEmptySlots, " | ")
        );
        NebulaChatLogger.logText(
            "Auto Nucleus",
            "Armor: " + KotlinStringUtils.joinToString(
                RangesKt.until(36, 40),
                " | ",
                (Function1) number -> NucleusSlotQueue.resolveTextAlt(player, KotlinReflectBridge.unboxInt(number))
            )
        );
        NebulaChatLogger.logText("Auto Nucleus", this.resolveTextSecondary());
        this.setText(dumpReason);
    }

    private boolean shouldQueueReady() {
        MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
        return Objects.equals(activeMacro, AutoNucleusFeature.INSTANCE) || Objects.equals(activeMacro, BalMacroFeature.INSTANCE);
    }

    public static final String resolveItemHolder() {
        return "Item holder: " + INSTANCE.resolveText();
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (this.shouldQueueReady()) {
            NebulaChatLogger.logText("Auto Nucleus", "Chat: " + NebulaRuntime.parseTextSecondary(receive.getMessage().getString()));
        }
    }

    public static final String resolveHand() {
        return "Hand: " + INSTANCE.resolvePlayer();
    }

    public static final CharSequence resolveTextAlt(LocalPlayer player, int idx) {
        return INSTANCE.resolveEmpty(player.getInventory().getItem(idx));
    }

    public static final CharSequence resolveSlotAlt(HotbarSlotStack.SlotSwap slotSwap) {
        return slotSwap.getOwner() + " slot " + (slotSwap.getSlot() + 1);
    }

    public static final String resolveScreenOpened(Screen screen) {
        if (screen == null) {
            return "Screen closed";
        }
        String className = Reflection.getOrCreateKotlinClass(screen.getClass()).getSimpleName();
        String title = NebulaRuntime.parseTextSecondary(screen.getTitle().getString());
        return "Screen opened: " + className + " \"" + title + "\"";
    }

    public static final CharSequence resolveTextAlt(Entry entry) {
        NucleusWaypointRole role = (NucleusWaypointRole) entry.getKey();
        ZoneSpot spot = (ZoneSpot) entry.getValue();
        return role.getLabel() + " " + PowderMacroLogger.INSTANCE.resolveVarGetY(spot.getPos()) + " " + spot.getSource();
    }

    public final String resolveTextExtra(Entity entity) {
        Component customName = entity.getCustomName();
        if (customName == null) {
            customName = entity.getName();
        }
        String trimmedName = StringsKt.trim(NebulaRuntime.parseTextSecondary(customName.getString())).toString();
        String healthSuffix = entity instanceof LivingEntity living
            ? " " + PowderMacroLogger.invokeWithDefaultsAlt(PowderMacroLogger.INSTANCE, living.getHealth(), 0, 1, null) + "hp"
            : "";
        String kindLabel = switch (entity) {
            case ArmorStand armorStand -> this.describeArmorStand(armorStand);
            case Player ignored -> "player";
            case ItemEntity itemEntity -> "item " + this.resolveEmpty(itemEntity.getItem());
            case null, default -> entity.getType().toShortString();
        };
        String posText = PowderMacroLogger.INSTANCE.resolveText(entity.position());
        return "\"" + trimmedName + "\" " + kindLabel + " #" + entity.getId() + " at " + posText + healthSuffix;
    }

    private String describeArmorStand(ArmorStand armorStand) {
        ItemStack heldStack = this.resolveItems(armorStand);
        if (heldStack == null) {
            return "stand";
        }
        return "stand holding " + INSTANCE.resolveEmpty(heldStack);
    }

    private void updateText(String str, Object obj, Function0 action) {
        String text = String.valueOf(obj);
        if (!Objects.equals(entriesMap.put(str, text), text)) {
            NebulaChatLogger.logText("Auto Nucleus", (String) action.invoke());
        }
    }

    private String resolvePlayer() {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return "no player";
        }
        int selectedSlot = player.getInventory().getSelectedSlot();
        return "slot " + (selectedSlot + 1) + " " + this.resolveEmpty(player.getInventory().getItem(selectedSlot));
    }

    public static final String resolveNameInstance() {
        return "Area: \"" + SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT() + "\"";
    }

    public final String resolveWalk(MacroTravelSettings macroTravelSettings) {
        List<String> modes = new ArrayList<>(4);
        if (macroTravelSettings.isStateExtended()) {
            modes.add("walk");
        }
        if (macroTravelSettings.isStatePrimary()) {
            modes.add("fly");
        }
        if (macroTravelSettings.isStateInternal()) {
            modes.add("aotv");
        }
        if (macroTravelSettings.isState()) {
            modes.add("etherwarp");
        }
        String formatted = KotlinStringUtils.joinToString(modes, "+");
        return formatted.isEmpty() ? "nothing picked" : formatted;
    }

    public static final boolean canHandleLocalPlayer(LocalPlayer player, Entity entity) {
        if (entity == player) {
            return false;
        }
        boolean supportedType = entity instanceof LivingEntity || entity instanceof ItemEntity || entity instanceof Display;
        if (!supportedType) {
            return false;
        }
        if (entity instanceof ArmorStand armorStand) {
            return armorStand.hasCustomName() || INSTANCE.resolveItems(armorStand) != null;
        }
        return true;
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.shouldQueueReady()) {
            entriesMap.clear();
            position = null;
            return;
        }
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return;
        }
        Vec3 currentPos = player.position();
        checkPositionJump(currentPos);
        position = currentPos;

        Screen screen = MinecraftAccessor.getInstance().gui.screen();
        String screenKeyValue = screen != null
            ? Reflection.getOrCreateKotlinClass(screen.getClass()).getSimpleName() + " " + screen.getTitle().getString()
            : null;
        this.updateText("screen", screenKeyValue, (Function0) () -> NucleusSlotQueue.resolveScreenOpened(screen));
        this.updateText("area", SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), (Function0) NucleusSlotQueue::resolveNameInstance);
        this.updateText("hand", this.resolvePlayer(), (Function0) NucleusSlotQueue::resolveHand);
        this.updateText("holder", this.resolveText(), (Function0) NucleusSlotQueue::resolveItemHolder);
        if (BalBossFightTask.INSTANCE.isRunning()) {
            this.updateText("bal", BalBossFightTask.INSTANCE.getFightPhase(), (Function0) NucleusSlotQueue::resolveBalState);
        }
        count++;
        if (count % 20 == 0) {
            NebulaChatLogger.logText("Auto Nucleus", this.resolveTextSecondary());
        }
    }

    private static void checkPositionJump(Vec3 currentPos) {
        Vec3 previousPos = position;
        if (previousPos == null) {
            return;
        }
        double distance = previousPos.distanceTo(currentPos);
        if (distance <= 5.0) {
            return;
        }
        String distanceText = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, distance, 0, 1, null);
        String fromText = PowderMacroLogger.INSTANCE.resolveText(previousPos);
        String toText = PowderMacroLogger.INSTANCE.resolveText(currentPos);
        NebulaChatLogger.logText("Auto Nucleus", "Jumped " + distanceText + " blocks in one tick, " + fromText + " to " + toText);
    }

    public static final String resolveBalState() {
        return "Bal state: " + BalBossFightTask.INSTANCE.getFightPhase();
    }
}
