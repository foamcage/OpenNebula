package zip.nebula.client.feature.autonucleus.setup;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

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
import kotlin.jvm.internal.Reflection;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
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
import zip.nebula.client.feature.combat.bal.BalBossFightTask;
import zip.nebula.client.feature.combat.BalMacroFeature;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.DropsPickerTask;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.entity.player.Player;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalChamberDetector;
import zip.nebula.client.feature.autonucleus.crystal.CrystalHollowsRegion;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPlacementTracker;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStatus;
import zip.nebula.client.feature.autonucleus.temple.JungleTempleController;
public final class NucleusSlotQueue {

    public static final NucleusSlotQueue INSTANCE = new NucleusSlotQueue();

    public static final List items;

    public static final HashMap entriesMap = new HashMap();

    public static int count;

    public static Vec3 position;

    private String resolveText() {
        CharSequence str = KotlinStdlib.joinToString(HotbarSlotStack.INSTANCE.getTaskQueue(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) slotSwap -> NucleusSlotQueue.resolveSlotAlt((HotbarSlotStack.SlotSwap) slotSwap)), 31);
        Object obj;
        if (str.length() == 0) {
            obj = "none";
        } else {
            obj = str;
        }
        return obj + (HotbarSlotStack.INSTANCE.getPrimaryTaskQueue().isEmpty() ? "" : ", queued " + KotlinStdlib.joinToString(HotbarSlotStack.INSTANCE.getPrimaryTaskQueue(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) pair -> NucleusSlotQueue.resolveSlot((kotlin.Pair) pair)), 31));
    }

    public static final CharSequence resolveSlot(Pair pair) {
        return ((HotbarSlotStack.SlotSwap) pair.getFirst()).getOwner() + " slot " + (((HotbarSlotStack.SlotSwap) pair.getFirst()).getSlot() + 1);
    }

    public static final CharSequence resolveText(LocalPlayer player, Entity entity) {
        return INSTANCE.resolveTextExtra(entity) + " " + PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, (double) entity.distanceTo(player), 0, 1, null) + " away";
    }

    public final void setText(String str) {
        String text = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            String text2;
            label24: {
                LocalPlayer player2 = player;
                Sequence sequence = SequencesKt.filter(MobHeadTextureUtil.resolveSequenceForBounds(WorldUtils.cubeAround(player2.position(), 16.0)), ((kotlin.jvm.functions.Function1) entity -> NucleusSlotQueue.canHandleLocalPlayer(player2, (Entity) entity)));
                List list = SequencesKt.toList(SequencesKt.sortedWith(sequence, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            Entity cmpEntity = (Entity) _cmpA1;
            Comparable cmpComparable = cmpEntity.distanceTo((player2));
            cmpEntity = (Entity) _cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, cmpEntity.distanceTo((player2)));
        })));
                String formatted = KotlinStringUtils.joinToString(CollectionsKt.take(list, 40), " | ", ((kotlin.jvm.functions.Function1) entity -> NucleusSlotQueue.resolveText(player2, (Entity) entity)));
                String text3 = list.size() > 40 ? " | " + (list.size() - 40) + " more" : "";
                NebulaChatLogger.logText("Auto Nucleus", "Around (" + str + "): " + formatted + text3);
                CrystalChamberDetector.ChamberBox chamberBox = CrystalChamberDetector.INSTANCE.findNearestChamber(player2.blockPosition(), 16);
                text = "Auto Nucleus";
                if (chamberBox != null) {
                    String text4 = "Auto Nucleus";
                    String text5 = PowderMacroLogger.INSTANCE.resolveVarGetY(chamberBox.getCrystal());
                    text2 = PowderMacroLogger.INSTANCE.resolveVarGetY(chamberBox.getRoofCenter());
                    int top = chamberBox.getTop();
                    String text6 = text2;
                    String text7 = text5;
                    text2 = "crystal " + text7 + ", stand " + text6 + ", top y " + top;
                    text = text4;
                    if (text2 != null) {
                        break label24;
                    }
                }
                text2 = "none within 16";
            }
            NebulaChatLogger.logText(text, "Nearest pedestal: " + text2);
        }
    }

    public final String resolveEmpty(ItemStack stack) {
        String str;
        if (stack.isEmpty()) {
            str = "empty";
        } else {
            str = NebulaRuntime.parseTextSecondary(stack.getHoverName().getString());
            int count2 = stack.getCount();
            CharSequence text = SkyBlockItemUtils.resolveText(stack);
            Object obj;
            if (text.length() == 0) {
                int idx = count2;
                String text2 = str;
                String text3 = "no id";
                str = text2;
                count2 = idx;
                obj = text3;
            } else {
                obj = text;
            }
            str = str + " x" + count2 + " (" + obj + ")";
        }
        return str;
    }

    public static final CharSequence resolveText(String str) {
        return str + " " + CrystalPlacementTracker.INSTANCE.computeSecondaryEntries(str);
    }

    public final ItemStack resolveItems(ArmorStand armorStand) {
        Iterable iterable = items;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            EquipmentSlot equipmentSlot = (EquipmentSlot) item;
            list.add(armorStand.getItemBySlot(equipmentSlot));
        }
        iterable = (List) list;
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
                Object item2 = it.next();
                ItemStack stack = (ItemStack) item2;
                if (stack.isEmpty()) {
                    continue;
                }
                obj = item2;
                break;
            }
        return (ItemStack) obj;
    }

    public final String getText() {
        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
        return switch ((Object) (hitResult)) {
         case EntityHitResult _ -> this.resolveTextExtra(((EntityHitResult) hitResult).getEntity());
         case BlockHitResult _ -> ((BlockHitResult) hitResult).getType() == HitResult.Type.MISS ? "nothing" : PowderMacroLogger.INSTANCE.resolveTextEntry(((BlockHitResult) hitResult).getBlockPos());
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
        String text2 = null;
        String text3 = null;
        List list = null;
        Object obj = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player == null) {
            return "snapshot | no player";
        } else {
            LocalPlayer player2;
            MacroBase macroBase;
            List list2;
            Collection collection;
            label151: {
                player2 = player;
                macroBase = MacroLifecycleManager.INSTANCE.getActiveMacro();
                list2 = new ArrayList();
                collection = list2;
                if (macroBase != null) {
                    text2 = macroBase.getMacroName();
                    if (text2 != null) {
                        break label151;
                    }
                }
                text2 = "no macro";
            }
            String text4;
            label155: {
                if (macroBase != null) {
                    MacroInterruptType pauseReason = macroBase.getPauseReason();
                    if (pauseReason != null) {
                        MacroInterruptType macroInterruptType = pauseReason;
                        String text5 = text2;
                        text4 = "paused " + macroInterruptType.name();
                        text2 = text5;
                        if (text4 != null) {
                            break label155;
                        }
                    }
                }
                text4 = ((macroBase != null) && (macroBase.isTravelling())) ? "travelling" : "running";
            }
            collection.add(text2 + " " + text4);
            if (Objects.equals(macroBase, AutoNucleusFeature.INSTANCE)) {
                list2.add("run " + AutoNucleusFeature.INSTANCE.getIdle());
            }
            if (BalBossFightTask.INSTANCE.isRunning() && !Objects.equals(macroBase, AutoNucleusFeature.INSTANCE)) {
                list2.add("bal " + BalBossFightTask.INSTANCE.getText());
            }
            collection = list2;
            String text6 = PowderMacroLogger.INSTANCE.resolveText(player2.position());
            text4 = PowderMacroLogger.INSTANCE.resolveTextExtra(player2.getYRot());
            String text7 = PowderMacroLogger.INSTANCE.resolveTextExtra(player2.getXRot());
            String text8 = PowderMacroLogger.invokeWithDefaultsAlt(PowderMacroLogger.INSTANCE, player2.getHealth(), 0, 1, null);
            boolean flag = player2.onGround();
            String text9 = text7;
            String text10 = text4;
            String text11 = text6;
            collection.add("pos " + text11 + " yaw " + text10 + " pitch " + text9 + ", ground " + flag + ", health " + text8);
            collection = list2;
            String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
            boolean matched = CrystalHollowsRegion.CompanionHandler.matchesContext(CrystalHollowsRegion.Companion, player2.position(), 0.0, 2, null);
            String text = SkyBlockProfileTracker.INSTANCE.getTEXT();
            boolean matched2 = matched;
            String text12 = deferred_text;
            collection.add("area \"" + text12 + "\", in nucleus " + matched2 + ", server \"" + text + "\"");
            Collection collection2 = list2;
            text4 = this.resolvePlayer();
            text7 = this.resolveText();
            boolean isState = HotbarSlotStack.INSTANCE.isState();
            String text13 = text7;
            String text14 = text4;
            collection2.add("hand " + text14 + ", holder " + text13 + " (settled " + isState + ")");
            collection = list2;
            String text15;
            if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                label135: {
                    Vec3 position2 = PathfindingEngine.INSTANCE.getPosition();
                    if (position2 != null) {
                        text3 = PowderMacroLogger.INSTANCE.resolveText(position2);
                        if (text3 != null) {
                            break label135;
                        }
                    }
                    text3 = "-";
                }
                String text16 = PathfindingEngine.INSTANCE.shouldPathfindingEngineFast() ? " teleporting" : "";
                String text17 = text3;
                text15 = "running, next " + text17 + text16;
            } else {
                text15 = "idle";
            }
            label130: {
                RotationHandle rotationHandle = RotationController.INSTANCE.getRotationHandle();
                if (rotationHandle != null) {
                    RotationHandle rotationHandle2 = rotationHandle;
                    String text18 = text15;
                    text4 = Reflection.getOrCreateKotlinClass(rotationHandle2.getClientInterface().getClass()).getSimpleName() + " on target " + rotationHandle2.isStatePrimary();
                    text15 = text18;
                    if (text4 != null) {
                        break label130;
                    }
                }
                text4 = "none";
            }
            String text19;
            String text20;
            boolean matched3;
            boolean matched4;
            label124: {
                text7 = RotationController.INSTANCE.isStateSecondary() ? " (locked)" : "";
                text20 = RouteExecutor.INSTANCE.isRunning() ? KotlinStringUtils.substringAfterLast(RouteExecutor.INSTANCE.getRouteData().getDisplayName(), '/') + " at " + (RouteExecutor.INSTANCE.getCount() + 1) + "/" + RouteExecutor.INSTANCE.getRouteData().getWaypoints().size() : "idle";
                matched3 = DropsPickerTask.INSTANCE.isRunning();
                matched4 = LoadoutSwapperTask.INSTANCE.isRunning();
                CombatTarget fb = FireVeilController.INSTANCE.getFB();
                if (fb != null) {
                    LivingEntity targetEntity = fb.getTargetEntity();
                    if (targetEntity != null) {
                        LivingEntity livingEntity = targetEntity;
                        boolean matched5 = matched4;
                        boolean matched6 = matched3;
                        String text21 = text20;
                        String text22 = text7;
                        String text23 = text4;
                        String text24 = text15;
                        boolean isRunning = FireVeilController.INSTANCE.isRunning();
                        text15 = text24;
                        text4 = text23;
                        text7 = text22;
                        text20 = text21;
                        matched3 = matched6;
                        matched4 = matched5;
                        LivingEntity livingEntity2 = isRunning ? livingEntity : null;
                        if ((isRunning ? livingEntity : null) != null) {
                            Entity entity = livingEntity2;
                            String text25 = this.resolveTextExtra(entity);
                            text15 = text24;
                            text4 = text23;
                            text7 = text22;
                            text20 = text21;
                            matched3 = matched6;
                            matched4 = matched5;
                            text19 = text25;
                            if (text25 != null) {
                                break label124;
                            }
                        }
                    }
                }
                text19 = "idle";
            }
            String text26 = text19;
            boolean matched7 = matched4;
            boolean matched8 = matched3;
            String text27 = text20;
            String text28 = text7;
            String text29 = text4;
            String text30 = text15;
            String text31 = "path " + text30 + ", aim " + text29 + text28 + ", route " + text27 + ", drops " + matched8 + ", loadout " + matched7 + ", combat " + text26;
            collection.add(text31);
            list2.add("crosshair " + this.getText());
            list2.add("crystals " + KotlinStdlib.joinToString(CrystalPlacementTracker.INSTANCE.getItems(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) str -> NucleusSlotQueue.resolveText((java.lang.String) str)), 31));
            String text32 = JungleTempleController.INSTANCE.checkTimestamp() ? (1200000L - (System.currentTimeMillis() - JungleTempleController.INSTANCE.getTimestamp())) / (long) 1000 + "s left" : "none";
            Collection collection3 = list2;
            String text33 = text32;
            Collection trackedSet = JungleTempleController.INSTANCE.getTrackedSet();
            Collection collection4;
            if (trackedSet.isEmpty()) {
                collection4 = CollectionsKt.listOf("none");
                text33 = text32;
            } else {
                collection4 = trackedSet;
            }
            label115: {
                text4 = KotlinStdlib.joinToString(collection4, null, null, null, 0, null, null, 63);
                boolean isSecondaryActive = JungleTempleController.INSTANCE.isSecondaryActive();
                boolean activeComponent = JungleTempleController.INSTANCE.getActiveComponent();
                String text34 = text4;
                String text35 = text33;
                collection3.add("scent " + text35 + ", keepers done " + text34 + ", temple opened " + activeComponent + ", robot opened " + isSecondaryActive);
                list = list2;
                obj = SkyBlockMenuHelper.INSTANCE.getCountSecondary();
                Screen screen = MinecraftAccessor.getInstance().gui.screen();
                if (screen != null) {
                    Component title = screen.getTitle();
                    if (title != null) {
                        text4 = title.getString();
                        if (text4 != null) {
                            text4 = NebulaRuntime.parseTextSecondary(text4);
                            if (text4 != null) {
                                break label115;
                            }
                        }
                    }
                }
                text4 = "none";
            }
            list.add("free slots " + obj + ", screen " + text4);
            return "snapshot | " + KotlinStringUtils.joinToString(list2, " | ");
        }
    }

    public final void setAutoNucleus(String str) {
        NebulaChatLogger.logText("Auto Nucleus", "Dump: " + str);
        NucleusRouteValidator uiState = LobbySetupFeature.INSTANCE.getUiState();
        if (uiState == null) {
            NebulaChatLogger.logText("Auto Nucleus", "Setup: none");
        } else {
            String text2;
            String text3;
            String text4;
            String text5;
            boolean flag;
            label65: {
                text3 = "Auto Nucleus";
                text4 = uiState.getLabel();
                text5 = SkyBlockProfileTracker.INSTANCE.getTEXT();
                flag = uiState.isReadyPrimary();
                text2 = uiState.getLabelAlt();
                if (text2 != null) {
                    String text6 = text2;
                    boolean matched = flag;
                    String text7 = text5;
                    String text8 = text4;
                    String text9 = "Auto Nucleus";
                    String text10 = ", " + text6;
                    text3 = text9;
                    text4 = text8;
                    text5 = text7;
                    flag = matched;
                    text2 = text10;
                    if (text10 != null) {
                        break label65;
                    }
                }
                text2 = "";
            }
            String text11 = text2;
            boolean matched2 = flag;
            String text12 = text5;
            String text13 = text4;
            NebulaChatLogger.logText(text3, "Setup: lobby \"" + text13 + "\" (now \"" + text12 + "\"), can start " + matched2 + text11);
            Iterable stateList = uiState.getStateList();
            int idx = 0;
            for (Object item : stateList) {
                int index = idx++;
                if (index < 0) {
                    CollectionsKt.throwIndexOverflow();
                }
                CrystalZoneState crystalZoneState = (CrystalZoneState) item;
                String formatted = KotlinStdlib.joinToString(crystalZoneState.getSpots().entrySet(), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> NucleusSlotQueue.resolveTextAlt((java.util.Map.Entry) entry)), 31);
                int index2 = index + 1;
                text5 = crystalZoneState.getZone().getLabel();
                NucleusCrystalStatus readinessStatus = crystalZoneState.getReadinessStatus();
                String text = crystalZoneState.getProgress().getText();
                boolean isVisited = crystalZoneState.isVisited();
                NucleusCrystalStatus nucleusCrystalStatus = readinessStatus;
                String text14 = text5;
                int index3 = index2;
                NebulaChatLogger.logText("Auto Nucleus", "Setup " + index3 + ". " + text14 + ": " + nucleusCrystalStatus + ", pedestal found " + isVisited + ", leg " + text + " | " + formatted);
            }
            NebulaChatLogger.logText("Auto Nucleus", "Setup back: " + uiState.getUiState().getText());
        }
        NebulaChatLogger.logText("Auto Nucleus", "Crystals widget (seen " + CrystalPlacementTracker.INSTANCE.isSecondaryActive() + "): " + KotlinStringUtils.joinToString(CrystalPlacementTracker.INSTANCE.getEntriesList(), " | "));
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            LocalPlayer player2 = player;
            Iterable iterable = RangesKt.until(0, 36);
            Collection list = new ArrayList();
            Iterator it = iterable.iterator();
            while (it.hasNext()) {
                int index4 = ((IntIterator) it).nextInt();
                ItemStack itemStack = player2.getInventory().getItem(index4);
                ItemStack stack = !itemStack.isEmpty() ? itemStack : null;
                String text15;
                if (stack != null) {
                    ItemStack stack2 = stack;
                    text15 = index4 + 1 + ": " + INSTANCE.resolveEmpty(stack2);
                } else {
                    text15 = null;
                }
                if (text15 != null) {
                    String text16 = text15;
                    list.add(text16);
                }
            }
            List list2 = (List) list;
            NebulaChatLogger.logText("Auto Nucleus", "Inventory (" + SkyBlockMenuHelper.INSTANCE.getCountSecondary() + " free): " + KotlinStringUtils.joinToString(list2, " | "));
            NebulaChatLogger.logText("Auto Nucleus", "Armor: " + KotlinStringUtils.joinToString(RangesKt.until(36, 40), " | ", ((kotlin.jvm.functions.Function1) number -> NucleusSlotQueue.resolveTextAlt(player2, KotlinReflectBridge.unboxInt(number)))));
            NebulaChatLogger.logText("Auto Nucleus", this.resolveTextSecondary());
            this.setText(str);
        }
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

    static {
        EquipmentSlot[] equipmentSlots = new EquipmentSlot[] { EquipmentSlot.HEAD, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND };
        items = CollectionsKt.listOf(equipmentSlots);
    }

    public static final CharSequence resolveTextAlt(LocalPlayer player, int idx) {
        return INSTANCE.resolveEmpty(player.getInventory().getItem(idx));
    }

    public static final CharSequence resolveSlotAlt(HotbarSlotStack.SlotSwap slotSwap) {
        return slotSwap.getOwner() + " slot " + (slotSwap.getSlot() + 1);
    }

    public static final String resolveScreenOpened(Screen screen) {
        if (screen != null) {
            String str = "Screen opened: " + Reflection.getOrCreateKotlinClass(screen.getClass()).getSimpleName() + " \"" + NebulaRuntime.parseTextSecondary(screen.getTitle().getString()) + "\"";
            if (str != null) {
                return str;
            }
        }
        return "Screen closed";
    }

    public static final CharSequence resolveTextAlt(Entry entry) {
        NucleusWaypointRole key = (NucleusWaypointRole) entry.getKey();
        ZoneSpot value = (ZoneSpot) entry.getValue();
        return key.getLabel() + " " + PowderMacroLogger.INSTANCE.resolveVarGetY(value.getPos()) + " " + value.getSource();
    }

    public final String resolveTextExtra(Entity entity) {
        String str = null;
        String text = null;
        Component customName = entity.getCustomName();
        if (customName == null) {
            customName = entity.getName();
        }
        String text2;
        label40: {
            text2 = StringsKt.trim(NebulaRuntime.parseTextSecondary(customName.getString())).toString();
            LivingEntity livingEntity = entity instanceof LivingEntity ? (LivingEntity) entity : null;
            if (entity instanceof LivingEntity) {
                LivingEntity livingEntity2 = livingEntity;
                str = " " + PowderMacroLogger.invokeWithDefaultsAlt(PowderMacroLogger.INSTANCE, livingEntity2.getHealth(), 0, 1, null) + "hp";
                if (str != null) {
                    break label40;
                }
            }
            str = "";
        }
        String text3 = str;
        String text4 = switch ((Object) (entity)) {
         case ArmorStand _ -> {
                    label33: {
                        ItemStack stack = this.resolveItems((ArmorStand) entity);
                        if (stack != null) {
                            ItemStack stack2 = stack;
                            text = " holding " + INSTANCE.resolveEmpty(stack2);
                            if (text != null) {
                                break label33;
                            }
                        }
                        text = "";
                    }
                    yield "stand" + text;
                }
         case Player _ -> "player";
         case ItemEntity _ -> "item " + this.resolveEmpty(((ItemEntity) entity).getItem());
         case null, default -> entity.getType().toShortString();
      };
        String text5 = PowderMacroLogger.INSTANCE.resolveText(entity.position());
        int id = entity.getId();
        return "\"" + text2 + "\" " + text4 + " #" + id + " at " + text5 + text3;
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
        } else {
            LocalPlayer player2 = player;
            return "slot " + (player2.getInventory().getSelectedSlot() + 1) + " " + this.resolveEmpty(player2.getInventory().getItem(player2.getInventory().getSelectedSlot()));
        }
    }

    public static final String resolveNameInstance() {
        return "Area: \"" + SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT() + "\"";
    }

    public final String resolveWalk(MacroTravelSettings macroTravelSettings) {
        String[] strs = new String[4];
        String str = "walk";
        byte sizeDp = 0;
        boolean isStateExtended = macroTravelSettings.isStateExtended();
        strs[sizeDp] = isStateExtended ? str : null;
        str = "fly";
        sizeDp = 1;
        isStateExtended = macroTravelSettings.isStatePrimary();
        strs[sizeDp] = isStateExtended ? str : null;
        str = "aotv";
        sizeDp = 2;
        isStateExtended = macroTravelSettings.isStateInternal();
        strs[sizeDp] = isStateExtended ? str : null;
        str = "etherwarp";
        sizeDp = 3;
        isStateExtended = macroTravelSettings.isState();
        strs[sizeDp] = isStateExtended ? str : null;
        CharSequence formatted = KotlinStringUtils.joinToString(CollectionsKt.listOfNotNull(strs), "+");
        Object obj;
        if (formatted.length() == 0) {
            obj = "nothing picked";
        } else {
            obj = formatted;
        }
        return (String) obj;
    }

    public static final boolean canHandleLocalPlayer(LocalPlayer player, Entity entity) {
        return entity != player && (entity instanceof LivingEntity || entity instanceof ItemEntity || entity instanceof Display) && (!(entity instanceof ArmorStand) || entity.hasCustomName() || INSTANCE.resolveItems((ArmorStand) entity) != null);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (!this.shouldQueueReady()) {
            entriesMap.clear();
            position = null;
        } else {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                Vec3 vec = player2.position();
                if (position != null) {
                    Vec3 vec2 = position;
                    double distance = vec2.distanceTo(vec);
                    if (distance > 5.0) {
                        String str = PowderMacroLogger.invokeWithDefaults(PowderMacroLogger.INSTANCE, distance, 0, 1, null);
                        String text = PowderMacroLogger.INSTANCE.resolveText(vec2);
                        String text2 = PowderMacroLogger.INSTANCE.resolveText(vec);
                        String text3 = text;
                        String text4 = str;
                        NebulaChatLogger.logText("Auto Nucleus", "Jumped " + text4 + " blocks in one tick, " + text3 + " to " + text2);
                    }
                }
                position = vec;
                Screen screen = MinecraftAccessor.getInstance().gui.screen();
                NucleusSlotQueue nucleusSlotQueue = this;
                String text5 = "screen";
                String text6;
                if (screen != null) {
                    String text7 = "screen";
                    String text8 = Reflection.getOrCreateKotlinClass(screen.getClass()).getSimpleName() + " " + screen.getTitle().getString();
                    nucleusSlotQueue = this;
                    text5 = text7;
                    text6 = text8;
                } else {
                    text6 = null;
                }
                nucleusSlotQueue.updateText(text5, text6, ((kotlin.jvm.functions.Function0) () -> NucleusSlotQueue.resolveScreenOpened(screen)));
                this.updateText("area", SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), ((kotlin.jvm.functions.Function0) NucleusSlotQueue::resolveNameInstance));
                this.updateText("hand", this.resolvePlayer(), ((kotlin.jvm.functions.Function0) NucleusSlotQueue::resolveHand));
                this.updateText("holder", this.resolveText(), ((kotlin.jvm.functions.Function0) NucleusSlotQueue::resolveItemHolder));
                if (BalBossFightTask.INSTANCE.isRunning()) {
                    this.updateText("bal", BalBossFightTask.INSTANCE.getFightPhase(), ((kotlin.jvm.functions.Function0) NucleusSlotQueue::resolveBalState));
                }
                count++;
                if (count % 20 == 0) {
                    NebulaChatLogger.logText("Auto Nucleus", this.resolveTextSecondary());
                }
            }
        }
    }

    public static final String resolveBalState() {
        return "Bal state: " + BalBossFightTask.INSTANCE.getFightPhase();
    }

}
