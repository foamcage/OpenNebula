package zip.nebula.client.feature.misc.general;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.ranges.IntRange;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.carnival.ShinyPigMacroFeature;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class ShinyOrbBuyer {

    public static final ShinyOrbBuyer INSTANCE;

    public static final List SHOP_APPROACH_SPOTS;

    public static final CooldownTimer ACTION_COOLDOWN;

    public static final CooldownTimer MENU_OPEN_TIMEOUT;

    public static final CooldownTimer MENU_CLICK_COOLDOWN;

    public static ShinyOrbBuyer.BuyState state;

    public static int approachSpotIndex;

    public static boolean pathingStarted;

    public static RotationHandle activeAimHandle;

    public static String guardTag;

    public static void setGuardTag(String str) {
        guardTag = str;
    }

    private int getPurchaseQuantity() {
        return 8 << ShinyPigMacroFeature.INSTANCE.getOrbAmount();
    }

    public final boolean isRunning() {
        return state != ShinyOrbBuyer.BuyState.IDLE;
    }

    private void advanceApproachSpot() {
        approachSpotIndex = (approachSpotIndex + 1) % SHOP_APPROACH_SPOTS.size();
        pathingStarted = false;
    }

    @Subscribe
    public final void onReceive(ChatEvent.Receive receive) {
        if (this.isRunning()) {
            String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
            if (str.startsWith("You bought Shiny Orb x" + this.getPurchaseQuantity())) {
                state = ShinyOrbBuyer.BuyState.MOVING_ORB;
                SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                ACTION_COOLDOWN.reset();
            } else if (Objects.equals(str, "You don't have enough Coins!")) {
                state = ShinyOrbBuyer.BuyState.IDLE;
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(ShinyPigMacroFeature.INSTANCE, MacroLifecycleManager.Mode.ERROR);
            }
        }
    }

    private void moveOrbToHotbar() {
        state = ShinyOrbBuyer.BuyState.MOVING_ORB;
        String[] strs = new String[] { "SHINY_ORB" };
        InventoryTaskManager.Contract byId = new InventoryTaskManager.Contract.ById(strs);
        Integer selectedSlot = MinecraftAccessor.getPlayer().getInventory().getSelectedSlot();
        int idx = selectedSlot.intValue();
        InventoryTaskManager.Contract contract = byId;
        boolean flag = SkyBlockMenuHelper.INSTANCE.canHandleCount(idx);
        InventoryTaskManager.invokeWithDefaults(InventoryTaskManager.INSTANCE, contract, (!flag ? selectedSlot : null) != null ? !flag ? selectedSlot : null : 7, 0, false, ((kotlin.jvm.functions.Function1) boolVal -> ShinyOrbBuyer.onOrbMoveFinished(((java.lang.Boolean) boolVal).booleanValue())), 12, null);
    }

    private void cancelActiveAim() {
        if (activeAimHandle != null) {
            activeAimHandle.processTarget();
        }
        activeAimHandle = null;
    }

    @Subscribe
    public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        if (this.isRunning()) {
            state = ShinyOrbBuyer.BuyState.WAITING_FOR_HUB;
            pathingStarted = false;
            this.cancelActiveAim();
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
        }
    }

    @Subscribe
    public final void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
        if (state == ShinyOrbBuyer.BuyState.SHOP_MENU || state == ShinyOrbBuyer.BuyState.OPTIONS_MENU) {
            state = ShinyOrbBuyer.BuyState.WALKING;
        }
    }

    public static String getGuardTag() {
        return guardTag;
    }

    public static final Unit onOrbMoveFinished(boolean flag) {
        if (!INSTANCE.isRunning()) {
            return Unit.INSTANCE;
        } else {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            if (flag) {
                state = ShinyOrbBuyer.BuyState.IDLE;
                pathingStarted = false;
            } else {
                ACTION_COOLDOWN.reset();
            }
            return Unit.INSTANCE;
        }
    }

    public static final void onAimFailed() {
        activeAimHandle = null;
        INSTANCE.advanceApproachSpot();
        ACTION_COOLDOWN.reset();
    }

    static {
        if (getGuardTag() == null) {
            setGuardTag("I4M9ec");
        }
        INSTANCE = new ShinyOrbBuyer();
        Vec3[] vecs = new Vec3[] { new Vec3(16.0, 70.0, -11.0), new Vec3(15.0, 70.0, -11.0), new Vec3(14.0, 70.0, -11.0), new Vec3(13.0, 70.0, -10.0), new Vec3(17.0, 70.0, -10.0) };
        SHOP_APPROACH_SPOTS = CollectionsKt.listOf(vecs);
        ACTION_COOLDOWN = new CooldownTimer(DurationKt.toDuration(750, DurationUnit.MILLISECONDS));
        MENU_OPEN_TIMEOUT = new CooldownTimer(DurationKt.toDuration(1500, DurationUnit.MILLISECONDS));
        MENU_CLICK_COOLDOWN = new CooldownTimer(DurationKt.toDuration(400, DurationUnit.MILLISECONDS), DurationKt.toDuration(100, DurationUnit.MILLISECONDS), DurationKt.toDuration(200, DurationUnit.MILLISECONDS), null);
        state = ShinyOrbBuyer.BuyState.IDLE;
    }

    public static final boolean isPigShopNpc(Pig pig) {
        Object obj = null;
        if (pig.isAlive() && MobHeadTextureUtil.matchesEntityAlt(pig)) {
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForEntity(pig);
            Iterator it = sequence.iterator();
            boolean flag;
            flag = false;
            while (it.hasNext()) {
                label44: {
                    Object item = it.next();
                    ArmorStand armorStand = (ArmorStand) item;
                    Component customName = armorStand.getCustomName();
                    if (customName != null) {
                        String text = customName.getString();
                        if (text != null) {
                            String str = NebulaRuntime.parseTextSecondary(text);
                            if (str != null) {
                                String text2 = StringsKt.trim(str).toString();
                                if (text2 != null) {
                                    obj = text2.toUpperCase(Locale.ROOT);
                                    break label44;
                                }
                            }
                        }
                    }
                    obj = null;
                }
                if (Objects.equals(obj, "YEAR OF THE PIG SHOP")) {
                    flag = true;
                    break;
                }
            }
            if (flag) {
                return true;
            }
        }
        return false;
    }

    @Subscribe
    public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (this.isRunning()) {
            String str = NebulaRuntime.parseTextSecondary(inventoryOpened.getInventory().getText()).toUpperCase(Locale.ROOT);
            ShinyOrbBuyer.BuyState buyState;
            if (Objects.equals(str, "YEAR OF THE PIG")) {
                buyState = ShinyOrbBuyer.BuyState.SHOP_MENU;
            } else {
                if (!Objects.equals(str, "SHOP TRADING OPTIONS")) {
                    return;
                }
                buyState = ShinyOrbBuyer.BuyState.OPTIONS_MENU;
            }
            state = buyState;
            MENU_CLICK_COOLDOWN.reset();
        }
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        boolean flag = SkyBlockProfileTracker.INSTANCE.isSecondaryActive() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.HUB;
        if (state == ShinyOrbBuyer.BuyState.WAITING_FOR_HUB && flag) {
            state = ShinyOrbBuyer.BuyState.IDLE;
            if (!this.startRestock()) {
                MacroLifecycleManager.INSTANCE.scheduleMacroTransition(ShinyPigMacroFeature.INSTANCE, MacroLifecycleManager.Mode.ERROR);
            }
        }
        if (this.isRunning()) {
            if (state == ShinyOrbBuyer.BuyState.MOVING_ORB) {
                if (!InventoryTaskManager.INSTANCE.isRunning() && CooldownTimer.hasElapsedWithDefaults(ACTION_COOLDOWN, false, 1, null) && SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "SHINY_ORB", false, 2, null) > 0) {
                    this.moveOrbToHotbar();
                }
            } else if (flag) {
                Object str;
                label159: {
                    str = SkyBlockMenuHelper.INSTANCE.getTextAlt();
                    if (str != null) {
                        str = NebulaRuntime.parseTextSecondary(((String) str));
                        if (str != null) {
                            str = ((String) str).toUpperCase(Locale.ROOT);
                            break label159;
                        }
                    }
                    str = null;
                }
                String text = ((String) str);
                if (state == ShinyOrbBuyer.BuyState.WAITING_FOR_MENU) {
                    if (Objects.equals(text, "YEAR OF THE PIG") || Objects.equals(text, "SHOP TRADING OPTIONS")) {
                        return;
                    }
                    if (!CooldownTimer.hasElapsedWithDefaults(MENU_OPEN_TIMEOUT, false, 1, null)) {
                        return;
                    }
                    state = ShinyOrbBuyer.BuyState.WALKING;
                    this.advanceApproachSpot();
                    PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                }
                if (Objects.equals(text, "YEAR OF THE PIG") && state == ShinyOrbBuyer.BuyState.SHOP_MENU) {
                    if (CooldownTimer.hasElapsedWithDefaults(MENU_CLICK_COOLDOWN, false, 1, null)) {
                        SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, 10, ClickAction.SECONDARY, null, 4, null);
                        state = ShinyOrbBuyer.BuyState.OPTIONS_MENU;
                        MENU_CLICK_COOLDOWN.reset();
                    }
                } else if (Objects.equals(text, "SHOP TRADING OPTIONS") && state == ShinyOrbBuyer.BuyState.OPTIONS_MENU) {
                    if (CooldownTimer.hasElapsedWithDefaults(MENU_CLICK_COOLDOWN, false, 1, null)) {
                        int idx = 21 + ShinyPigMacroFeature.INSTANCE.getOrbAmount();
                        MENU_CLICK_COOLDOWN.reset();
                        ItemStack stack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(idx);
                        if (Objects.equals(stack != null ? SkyBlockItemUtils.resolveText(stack) : null, "SHINY_ORB")) {
                            SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, ClickAction.PRIMARY, null, 4, null);
                            state = ShinyOrbBuyer.BuyState.WALKING;
                        }
                    }
                } else if (MinecraftAccessor.getInstance().gui.screen() == null && CooldownTimer.hasElapsedWithDefaults(ACTION_COOLDOWN, false, 1, null)) {
                    if (!pathingStarted) {
                        pathingStarted = true;
                        SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3((Vec3) SHOP_APPROACH_SPOTS.get(approachSpotIndex));
                        Pig pig = this.findNearestShopPig();
                        Vec3 vec = pig != null ? pig.getEyePosition() : null;
                        WalkSettings walkSettings = new WalkSettings(PathfindingEngine.SneakPolicy.NEVER);
                        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(0.45, vec, walkSettings), null, 10, null);
                    } else {
                        Pig pig2 = this.findNearestShopPig();
                        if (pig2 == null) {
                            ACTION_COOLDOWN.reset();
                        } else {
                            Pig pig3 = pig2;
                            if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                                if (!MinecraftAccessor.getPlayer().isWithinEntityInteractionRange(pig3, 0.0)) {
                                    this.advanceApproachSpot();
                                    ACTION_COOLDOWN.reset();
                                } else {
                                    RotationHandle rotationHandle = RotationController.invokeWithDefaults(RotationController.INSTANCE, new EntityAim(pig3, 0.85, MinecraftAccessor.getPlayer().entityInteractionRange()), new AimSettings(0.7, ((Runnable) ShinyOrbBuyer::onAimFailed)), false, 4, null);
                                    activeAimHandle = rotationHandle;
                                    if (rotationHandle.isStatePrimary()) {
                                        Optional optional = pig3.getBoundingBox().clip(MinecraftAccessor.getPlayer().getEyePosition(), pig3.getBoundingBox().getCenter());
                                        if (optional.isPresent()) {
                                            str = optional.get();
                                        } else {
                                            str = ((pig3.getBoundingBox().getCenter()));
                                        }
                                        Object vec2 = (str);
                                        InteractionResult interactionResult = PlayerInteractionUtil.interactEntityDefault(new EntityHitResult(pig3, ((Vec3) vec2)), null, 2, null);
                                        this.cancelActiveAim();
                                        ACTION_COOLDOWN.reset();
                                        if (interactionResult instanceof Success) {
                                            state = ShinyOrbBuyer.BuyState.WAITING_FOR_MENU;
                                            MENU_OPEN_TIMEOUT.reset();
                                        } else {
                                            this.advanceApproachSpot();
                                            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public final boolean startRestock() {
        if (!ShinyPigMacroFeature.INSTANCE.getBuyOrbs()) {
            return false;
        } else {
            Iterable intRange = new IntRange(0, 8);
            boolean flag;
            if (intRange instanceof Collection && ((Collection) intRange).isEmpty()) {
                flag = true;
            } else {
                Iterator it = intRange.iterator();
                flag = true;
                while (it.hasNext()) {
                    int idx = ((IntIterator) it).nextInt();
                    if (MinecraftAccessor.getPlayer().getInventory().getItem(idx).isEmpty()) {
                        flag = false;
                        break;
                    }
                }
            }
            if (flag) {
                NebulaChatLogger.processTextSecondary(ShinyPigMacroFeature.INSTANCE.getMacroName(), "No empty hotbar slot for a Shiny Orb.");
                return false;
            } else {
                approachSpotIndex = 0;
                pathingStarted = false;
                ACTION_COOLDOWN.reset();
                if (SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "SHINY_ORB", false, 2, null) > 0) {
                    this.moveOrbToHotbar();
                    return true;
                } else if (SkyBlockProfileTracker.INSTANCE.getAmount() < (double) (this.getPurchaseQuantity() * 5000)) {
                    NebulaChatLogger.processTextSecondary(ShinyPigMacroFeature.INSTANCE.getMacroName(), "Not enough Coins for Shiny Orb x" + this.getPurchaseQuantity() + ".");
                    return false;
                } else {
                    state = ShinyOrbBuyer.BuyState.WALKING;
                    return true;
                }
            }
        }
    }

    public final void stop() {
        state = ShinyOrbBuyer.BuyState.IDLE;
        pathingStarted = false;
        this.cancelActiveAim();
        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
    }

    private Pig findNearestShopPig() {
        Sequence sequence = MobHeadTextureUtil.getSequence();
        sequence = SequencesKt.filter(SequencesKt.filter(sequence, ShinyOrbBuyer.PigTypeFilter.INSTANCE), ((kotlin.jvm.functions.Function1) pig -> ShinyOrbBuyer.isPigShopNpc((Pig) pig)));
        Iterator it = sequence.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                Pig pig2 = (Pig) item;
                double distSq = MinecraftAccessor.getPlayer().distanceToSqr(pig2);
                do {
                    Object item2 = it.next();
                    Pig pig3 = (Pig) item2;
                    double distSq2 = MinecraftAccessor.getPlayer().distanceToSqr(pig3);
                    if (Double.compare(distSq, distSq2) > 0) {
                        item = item2;
                        distSq = distSq2;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        return (Pig) obj;
    }

    public static enum BuyState {

        IDLE,
        MOVING_ORB,
        WALKING,
        WAITING_FOR_MENU,
        SHOP_MENU,
        OPTIONS_MENU,
        WAITING_FOR_HUB;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    public static final class PigTypeFilter implements Function1 {

        public static final ShinyOrbBuyer.PigTypeFilter INSTANCE = new ShinyOrbBuyer.PigTypeFilter();

        public final Boolean isPig(Object obj) {
            return obj instanceof Pig;
        }

        @Override
        public Object invoke(Object obj) {
            return this.isPig(obj);
        }
    }
}
