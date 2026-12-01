package zip.nebula.client.feature.farming.pest;

import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.reflect.KProperty;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ServerTickTracker;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.visuals.hud.LagDetectorFeature;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.InteractionSpotFinder;
import zip.nebula.client.util.world.RaycastUtil;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
public final class PestExchangeTask extends SubTaskBase {

    public static final PestExchangeTask INSTANCE = new PestExchangeTask();

    public static final KProperty[] DELEGATED_PROPERTIES;

    public static final ToggleSetting enabledSetting = SettingCategory.invokeWithDefaults(FarmingMacroFeature.INSTANCE.getPestsCategory(), true, "Pest Exchange", "Empties the Vacuum Bag at Phillip after every pest cleanup while the Pesthunter Bonus is inactive", ((kotlin.jvm.functions.Function0) PestExchangeTask::isReadySecondary), null, 16, null);

    public static final List items = CollectionsKt.listOf(RotationController.INSTANCE);

    public static Function0 function;

    public static RemotePlayer remotePlayer;

    public static Instant startedAt = Instant.Companion.getDISTANT_PAST();

    public static final CooldownTimer context = new CooldownTimer(KotlinStdlib.durationZero());

    public static final CooldownTimer contextPrimary = new CooldownTimer(DurationKt.toDuration(450, DurationUnit.MILLISECONDS), DurationKt.toDuration(0, DurationUnit.MILLISECONDS), DurationKt.toDuration(250, DurationUnit.MILLISECONDS), null);

    public static PestExchangeTask.CallOption pesthunter = PestExchangeTask.CallOption.TELEPORT;

    @Override
    public void stopTask() {
        if (this.isRunning()) {
            this.setRunning(false);
            function = null;
            remotePlayer = null;
            PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            super.stopTask();
        }
    }

    private void updateState() {
        if (this.isReady()) {
            this.handlePestExchange(PestExchangeTask.CallOption.FIND_NPC);
        } else {
            this.handlePestExchange(PestExchangeTask.CallOption.TELEPORT);
            NebulaChatLogger.valueWithDefaults("/tptoplot barn", false, 2, null);
        }
    }

    @Override
    public void startTask(Object obj, Object obj2) {
        this.applyUnit((Unit) obj, (Function0) obj2);
    }

    @Override
    public List getActiveListeners() {
        return items;
    }

    @Subscribe
    private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
        this.stopIfRunning();
    }

    private void handlePestExchange(PestExchangeTask.CallOption callOption) {
        if (pesthunter != callOption) {
            NebulaChatLogger.logText("Pest Exchange", pesthunter + " -> " + callOption);
        }
        pesthunter = callOption;
        context.reset();
    }

    private boolean isReady() {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        int x = pos.getX();
        if ((-33 <= x) && (x < 36)) {
            x = pos.getZ();
            if ((-47 <= x) && (x < -4)) {
                return true;
            }
        }
        return false;
    }

    public final boolean isReadyPrimary() {
        if (!this.getEnabled()) {
            return false;
        } else {
            Boolean isBonusActive = GardenPestTracker.resolveEntry(TabListManager.INSTANCE.getStrippedLines()).isBonusActive();
            if (Objects.equals(isBonusActive, true)) {
                startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(Random.Default.nextLong(500L, 5000L), DurationUnit.MILLISECONDS));
            }
            return Objects.equals(isBonusActive, false) && System.INSTANCE.now().compareTo(startedAt) >= 0;
        }
    }

    @Subscribe
    private void onStart(ClientTickEvent.Start start) {
        if (this.isRunning()) {
            label72: {
                if (!LagDetectorFeature.INSTANCE.isUiState() && !ServerTickTracker.INSTANCE.isLaggingOverMs(200L)) {
                    float averageTps = ServerTickTracker.INSTANCE.getAverageTps();
                    if (!(2.0F <= averageTps) || (!(averageTps <= 16.0F))) {
                        break label72;
                    }
                }
                context.reset();
            }
            switch(pesthunter) {
                case CALL:
                    if (KotlinStdlib.durationCompare(context.getElapsedDuration(), DurationKt.toDuration(10, DurationUnit.SECONDS)) > 0) {
                        NebulaChatLogger.logText("Pest Exchange", "Phillip didn't pick up, going to the Barn");
                        this.updateState();
                    }
                    break;
                case TELEPORT:
                    if (KotlinStdlib.durationCompare(context.getElapsedDuration(), DurationKt.toDuration(8, DurationUnit.SECONDS)) > 0) {
                        this.handlePestExchange(PestExchangeTask.CallOption.FIND_NPC);
                    }
                    break;
                case FIND_NPC:
                    RemotePlayer remotePlayer2 = this.getRemotePlayer();
                    Vec3 vec;
                    if (remotePlayer2 != null) {
                        vec = InteractionSpotFinder.INSTANCE.findFirstSpot(remotePlayer2.position(), remotePlayer2.getEyePosition(), remotePlayer2.getYRot());
                    } else {
                        vec = null;
                    }
                    Vec3 vec2 = vec;
                    if (vec2 != null) {
                        this.applyRemotePlayer(remotePlayer2, vec2);
                    } else if (KotlinStdlib.durationCompare(context.getElapsedDuration(), DurationKt.toDuration(5, DurationUnit.SECONDS)) > 0) {
                        this.handlePestExchangeAlt(remotePlayer2 == null ? "Phillip isn't loaded yet." : "No reachable spot in front of Phillip! Please report this bug to the Nebula developers.");
                    }
                case WALK:
                    break;
                case CLICK:
                    this.updateStateSecondary();
                    break;
                case MENU:
                    this.updateStateNext();
                    break;
                case WAIT_RESULT:
                    if (KotlinStdlib.durationCompare(context.getElapsedDuration(), DurationKt.toDuration(3, DurationUnit.SECONDS)) > 0) {
                        this.updateStateFallback();
                    }
                    break;
                default:
                    throw new NoWhenBranchMatchedException();
            }
        }
    }

    private boolean getEnabled() {
        return (Boolean) enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
    }

    private void updateStatePrimary() {
        if (this.isRunning() && pesthunter == PestExchangeTask.CallOption.CLICK && contextPrimary.hasElapsed(true)) {
            InputController.INSTANCE.leftClick();
        }
    }

    @Subscribe
    private void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
        if (this.isRunning() && (pesthunter == PestExchangeTask.CallOption.CLICK || pesthunter == PestExchangeTask.CallOption.CALL) && Objects.equals(inventoryOpened.getInventory().getText(), "Pesthunter")) {
            this.handlePestExchange(PestExchangeTask.CallOption.MENU);
            contextPrimary.reset();
        }
    }

    public static final Unit onLabel(String str) {
        if (INSTANCE.isRunning()) {
            INSTANCE.handlePestExchangeAlt("Couldn't walk to Phillip!");
        }
        return Unit.INSTANCE;
    }

    public static final boolean matchesRemotePlayer(RemotePlayer remotePlayer2, Entity entity) {
        return Objects.equals(entity, remotePlayer2);
    }

    private void updateStateSecondary() {
        if (remotePlayer == null) {
            this.handlePestExchangeAlt("Unable to find Phillip NPC!");
        } else {
            RemotePlayer remotePlayer2 = remotePlayer;
            if (KotlinStdlib.durationCompare(context.getElapsedDuration(), DurationKt.toDuration(5, DurationUnit.SECONDS)) > 0) {
                this.handlePestExchangeAlt("Phillip didn't open his menu!");
            } else if (MinecraftAccessor.getInstance().gui.screen() == null || MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen) {
                if (!RotationController.INSTANCE.isRunning()) {
                    if (RaycastUtil.INSTANCE.raycastEntityByRotation(MinecraftAccessor.getPlayer().getEyePosition(), Rotation.COMPANION.getRotationSecondary(), 4.0, ((java.util.function.Predicate) entity -> PestExchangeTask.matchesRemotePlayer(remotePlayer2, (Entity) entity))) == null) {
                        RotationController.invokeWithDefaults(RotationController.INSTANCE, new EntityAim(remotePlayer2, 0.85, 4.0), new AimSettings(0.5, true, false, null, null, ((Runnable) PestExchangeTask::updateStateAux), 24, null), false, 4, null);
                    } else {
                        this.updateStatePrimary();
                    }
                }
            }
        }
    }

    @Subscribe
    private void onReceive(ChatEvent.Receive receive) {
        if (this.isRunning()) {
            String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
            if (pesthunter == PestExchangeTask.CallOption.CALL && Objects.equals(str, "You have not added this Contact to your Abiphone!")) {
                NebulaChatLogger.logText("Pest Exchange", "Phillip isn't an Abiphone contact, going to the Barn");
                this.updateState();
            }
            if (pesthunter == PestExchangeTask.CallOption.TELEPORT && str.contains("Teleported you to The Barn!")) {
                this.handlePestExchange(PestExchangeTask.CallOption.FIND_NPC);
            }
            if (pesthunter == PestExchangeTask.CallOption.WAIT_RESULT && str.contains("Phillip: Thanks for the")) {
                NebulaChatLogger.processTextAlternate("Pest Exchange", "Emptied the Vacuum Bag!");
                this.updateStateFallback();
            }
        }
    }

    public static final boolean isReadySecondary() {
        return !FarmingMacroFeature.INSTANCE.getHandlePests();
    }

    private void handlePestExchangeAlt(String str) {
        NebulaChatLogger.processTextSecondary("Pest Exchange", str);
        startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(10, DurationUnit.MINUTES));
        this.updateStateFallback();
    }

    private void updateStateFallback() {
        Function0 action = function;
        this.stopTask();
        if (action != null) {
            action.invoke();
        }
    }

    public static final void updateStateExtra() {
        if (INSTANCE.isRunning()) {
            INSTANCE.handlePestExchange(PestExchangeTask.CallOption.CLICK);
        }
    }

    static {
        KProperty[] kPropertys = new KProperty[] { new PropertyReference1Impl(PestExchangeTask.class, "enabled", "getEnabled()Z", 0) };
        DELEGATED_PROPERTIES = kPropertys;
    }

    public static final void updateStateAux() {
        INSTANCE.updateStatePrimary();
    }

    public final String getLabel() {
        return this.getEnabled() && GardenPestTracker.resolveEntry(TabListManager.INSTANCE.getStrippedLines()).isBonusActive() == null ? "Pest Exchange needs the Pests widget with its Bonus line in your tab list (/tab)." : null;
    }

    private RemotePlayer getRemotePlayer() {
        Object obj = null;
        Iterable iterable = MinecraftAccessor.getLevel().players();
        Collection list = new ArrayList();
        for (Object item : iterable) {
            if (item instanceof RemotePlayer) {
                list.add(item);
            }
        }
        iterable = (List) list;
        list = new ArrayList();
        for (Object item2 : iterable) {
            boolean matched;
            label64: {
                RemotePlayer remotePlayer2 = (RemotePlayer) item2;
                if (MobHeadTextureUtil.matchesPlayerSecondary(remotePlayer2)) {
                    label61: {
                        PropertyMap propertyMap = remotePlayer2.getGameProfile().properties();
                        if (propertyMap != null) {
                            Collection collection = propertyMap.get("textures");
                            if (collection != null) {
                                Property property = (Property) CollectionsKt.firstOrNull(collection);
                                if (property != null) {
                                    obj = property.value();
                                    break label61;
                                }
                            }
                        }
                        obj = null;
                    }
                    if (Objects.equals(obj, "ewogICJ0aW1lc3RhbXAiIDogMTY5NzU1NzA5MzQ5NSwKICAicHJvZmlsZUlkIiA6ICI4NmRlYmE5ZjBjNTI0MTA0YWFkMjUyOTdhMTAzNjFmNCIsCiAgInByb2ZpbGVOYW1lIiA6ICJFc2hlSG9yY2hhdGEiLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYmQwZjY4OWZjNDdkM2Y3NzczZGJmYzM2YWY0NmE0MWUxNGU0M2I0ODBkODkxYmY0YjliZjFlYjgwNDM4MTc0MiIKICAgIH0KICB9Cn0=")) {
                        matched = true;
                        break label64;
                    }
                }
                matched = false;
            }
            if (matched) {
                list.add(item2);
            }
        }
        iterable = (List) list;
        Iterator it = iterable.iterator();
        Object item3;
        if (!it.hasNext()) {
            item3 = null;
        } else {
            Object item4 = it.next();
            if (!it.hasNext()) {
                item3 = item4;
            } else {
                RemotePlayer remotePlayer3 = (RemotePlayer) item4;
                double distSq = remotePlayer3.distanceToSqr(MinecraftAccessor.getPlayer());
                do {
                    Object item5 = it.next();
                    RemotePlayer remotePlayer4 = (RemotePlayer) item5;
                    double distSq2 = remotePlayer4.distanceToSqr(MinecraftAccessor.getPlayer());
                    if (Double.compare(distSq, distSq2) > 0) {
                        item4 = item5;
                        distSq = distSq2;
                    }
                } while (it.hasNext());
                item3 = item4;
            }
        }
        return (RemotePlayer) item3;
    }

    private void applyRemotePlayer(RemotePlayer remotePlayer2, Vec3 vec) {
        remotePlayer = remotePlayer2;
        String text = NebulaRuntime.resolveTextEntry(remotePlayer2.position());
        String text2 = NebulaRuntime.formatTextAlt(remotePlayer2.getYRot());
        String text3 = NebulaRuntime.resolveTextEntry(vec);
        String text4 = text2;
        String text5 = text;
        NebulaChatLogger.logText("Pest Exchange", "Phillip at " + text5 + " yaw=" + text4 + ", walking to " + text3);
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player.getAbilities().flying) {
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
        }
        this.handlePestExchange(PestExchangeTask.CallOption.WALK);
        SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(vec);
        Vec3 eyePosition = remotePlayer2.getEyePosition();
        Runnable task = PestExchangeTask::updateStateExtra;
        PathfindingEngine.handlePathfindingEngineAlt(PathfindingEngine.INSTANCE, spatialTarget, null, new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> PestExchangeTask.onLabel((java.lang.String) str)), eyePosition), null, 10, null);
    }

    public void applyUnit(Unit unit, Function0 action) {
        this.stopIfRunning();
        function = action;
        this.setRunning(true);
        NebulaChatLogger.processText("Pest Exchange", "Emptying the Vacuum Bag at Phillip");
        if (this.isAbiphone()) {
            this.handlePestExchange(PestExchangeTask.CallOption.CALL);
            NebulaChatLogger.valueWithDefaults("/call phillip", false, 2, null);
        } else {
            this.updateState();
        }
    }

    private void updateStateNext() {
        if (KotlinStdlib.durationCompare(context.getElapsedDuration(), DurationKt.toDuration(5, DurationUnit.SECONDS)) > 0) {
            this.handlePestExchangeAlt("Couldn't empty the Vacuum Bag!");
        } else if (CooldownTimer.hasElapsedWithDefaults(contextPrimary, false, 1, null)) {
            String[] strs = new String[] { "Empty Vacuum Bag" };
            Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCountAuxiliary(strs);
            if (intVal != null) {
                int idx = intVal;
                ItemStack stack = SkyBlockMenuHelper.INSTANCE.resolveItemStack(idx);
                List list = stack != null ? SkyBlockItemUtils.resolveItems(stack) : null;
                if (list == null) {
                    list = CollectionsKt.emptyList();
                }
                List list2 = list;
                Iterable iterable = list2;
                boolean matched;
                if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                    matched = false;
                } else {
                    Iterator it = iterable.iterator();
                    matched = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        String str = (String) obj;
                        if (str.contains("Click to empty")) {
                            matched = true;
                            break;
                        }
                    }
                }
                if (matched) {
                    SkyBlockMenuHelper.applyWithDefaults(SkyBlockMenuHelper.INSTANCE, idx, ClickAction.PRIMARY, null, 4, null);
                    this.handlePestExchange(PestExchangeTask.CallOption.WAIT_RESULT);
                } else {
                    Iterable iterable2 = list2;
                    boolean matched2;
                    if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                        matched2 = false;
                    } else {
                        Iterator it2 = iterable2.iterator();
                        matched2 = false;
                        while (it2.hasNext()) {
                            Object item = it2.next();
                            String text = (String) item;
                            if (text.contains("exchanged enough Pests")) {
                                matched2 = true;
                                break;
                            }
                        }
                    }
                    if (matched2) {
                        NebulaChatLogger.processText("Pest Exchange", "Pests were exchanged recently, retrying later");
                        startedAt = KotlinStdlib.instantPlus(System.INSTANCE.now(), DurationKt.toDuration(10, DurationUnit.MINUTES));
                        this.updateStateFallback();
                    } else {
                        NebulaChatLogger.processText("Pest Exchange", "The Vacuum Bag has no Pests to exchange");
                        this.updateStateFallback();
                    }
                }
            }
        }
    }

    public final boolean isAbiphone() {
        return SkyBlockMenuHelper.INSTANCE.resolveCount("ABIPHONE", true) > 0;
    }

    public static enum CallOption {

        CALL,
        TELEPORT,
        FIND_NPC,
        WALK,
        CLICK,
        MENU,
        WAIT_RESULT;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }

    
}
