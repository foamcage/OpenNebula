package zip.nebula.client.feature.dungeonutils.route;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.join.Join;
import dev.rollczi.litecommands.annotations.quoted.Quoted;
import dev.rollczi.litecommands.annotations.shortcut.Shortcut;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.dungeonutils.qol.WalkDirection;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
@Command(name = "nebula dungeonUtils routes")
public final class DungeonRoutesCommand {

    public static final DungeonRoutesCommand INSTANCE = new DungeonRoutesCommand();


    @dev.rollczi.litecommands.annotations.execute.Execute(name = "save")
    @Shortcut({ "ndr save" })
    public final void executeSave() {
        DungeonRouteStorage.INSTANCE.updateActiveSecondary();
        NebulaChatLogger.processTextAlternate("Dungeon Routes", "Saved");
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "start")
    @Shortcut({ "ndr start" })
    public final void executeStart(@Arg("start") boolean flag) {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        Object routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
        if (routesContext != null) {
            RoutesFeature.RoutesContext routesContext2 = ((RoutesFeature.RoutesContext) routesContext);
            BlockPos pos2 = routesContext2.resolveTransform(pos);
            Iterable nodesList = routesContext2.getNodesList();
            Iterator it = nodesList.iterator();
            routesContext = null;
            while (it.hasNext()) {
                    Object obj = it.next();
                    DungeonNode dungeonNode = (DungeonNode) obj;
                    if (!Objects.equals(dungeonNode.getPos(), pos2)) {
                        continue;
                    }
                    routesContext = obj;
                    break;
                }
            Object dungeonNode2 = (routesContext);
            if ((DungeonNode)(routesContext) == null) {
                Iterable nodesList2 = routesContext2.getNodesList();
                label45: {
                    for (Object item : nodesList2) {
                        DungeonNode dungeonNode3 = (DungeonNode) item;
                        if (WorldUtils.blockDistance(dungeonNode3.getPos(), pos2) <= 2.0) {
                            routesContext = item;
                            break label45;
                        }
                    }
                    routesContext = null;
                }
                dungeonNode2 = (routesContext);
                if ((DungeonNode)(routesContext) == null) {
                    NebulaChatLogger.processTextSecondary("Dungeon Routes", "No route node at current position");
                    return;
                }
            }
            DungeonNode dungeonNode4 = ((DungeonNode) dungeonNode2);
            dungeonNode4.setStart(flag);
            if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
                RoutesFeature.INSTANCE.clearState();
            }
            NebulaChatLogger.processTextAlternate("Dungeon Routes", "Start flag " + (flag ? "enabled" : "disabled") + " for node at " + dungeonNode4.getPos());
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "dungeonBreaker")
    @Shortcut({ "ndr db" })
    public final void executeDungeonbreaker() {
        if (DungeonRouteEditorManager.INSTANCE.isAltActive()) {
            DungeonRouteEditorManager.INSTANCE.updateDungeonNode();
        } else {
            NebulaChatLogger.processText("Dungeon Routes", "Start recording from the node editor, or run this command with the Dungeon Breaker arguments.");
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "etherwarp")
    @Shortcut({ "ndr ewarp" })
    public final void executeEtherwarp(@Arg("awaitLOS") boolean flag, @Arg("secretCounter") int idx, @Arg("awaitBat") boolean flag2, @Arg("nextDelay") int index, @Arg("manual") boolean flag3, @Arg("chain") boolean flag4) {
        DungeonRouteEditorManager.INSTANCE.updateSecondaryActiveSecondary();
        DungeonRouteEditorManager.INSTANCE.setSecondaryActive(true);
        DungeonRouteEditorManager.INSTANCE.setFallbackActive(flag);
        DungeonRouteEditorManager.INSTANCE.setCount(idx);
        DungeonRouteEditorManager.INSTANCE.setAuxActive(flag2);
        DungeonRouteEditorManager.INSTANCE.setSecondaryCount(index);
        DungeonRouteEditorManager.INSTANCE.setExtendedActive(flag3);
        DungeonRouteEditorManager.INSTANCE.setDeferredActive(flag4);
        NebulaChatLogger.processText("Dungeon Routes", "Etherwarp to the target block to record the node");
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "cancel")
    @Shortcut({ "ndr cancel" })
    public final void executeCancel() {
        DungeonRouteEditorManager.INSTANCE.updateDungeonNodeSecondary();
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "rotateRoom")
    @Shortcut({ "ndr rotroom" })
    public final void executeRotateroom(@Arg("degrees") int idx) {
        if (!DungeonBossPhaseTracker.INSTANCE.isActive()) {
            NebulaChatLogger.processTextSecondary("Dungeon Routes", "You must be in a dungeon");
        } else if (idx % 90 != 0) {
            NebulaChatLogger.processTextSecondary("Dungeon Routes", "Degrees must be a multiple of 90");
        } else {
            BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
            RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
            if (routesContext != null) {
                RoutesFeature.RoutesContext routesContext2 = routesContext;
                RoomTransform roomTransform = new RoomTransform(BlockPos.ZERO, idx);
                Iterable nodesList = routesContext2.getNodesList();
                Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(nodesList, 10));
                for (Object item : nodesList) {
                    DungeonNode dungeonNode = (DungeonNode) item;
                    list.add(DungeonNodeTransformer.resolveDungeonNode(dungeonNode, ((kotlin.jvm.functions.Function1) (_a0) -> ((RoomTransform) (roomTransform)).localToWorldPos(((BlockPos) _a0))), ((kotlin.jvm.functions.Function1) (_a0) -> ((RoomTransform) (roomTransform)).localToWorldRotation(((zip.nebula.client.util.rotation.core.Rotation) _a0)))));
                }
                List list2 = (List) list;
                routesContext2.getNodesList().clear();
                routesContext2.getNodesList().addAll(list2);
                DungeonRouteStorage.INSTANCE.updateActiveSecondary();
                RoutesFeature.INSTANCE.clearState();
                NebulaChatLogger.processTextAlternate("Dungeon Routes", "Rotated all nodes by " + idx + "\u00b0 in " + routesContext2.getName());
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "walk")
    @Shortcut({ "ndr walk" })
    public final void executeWalk(@Arg("direction") WalkDirection walkDirection, @Arg("distance") double doubleVal, @Arg("secretCounter") int idx, @Arg("awaitBat") boolean flag, @Arg("nextDelay") int index, @Arg("manual") boolean flag2, @Arg("chain") boolean flag3) {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
        if (routesContext != null) {
            RoutesFeature.RoutesContext routesContext2 = routesContext;
            WalkDungeonNode walkDungeonNode = new WalkDungeonNode(walkDirection, doubleVal, routesContext2.resolveTransform(pos), idx, flag, index, flag2, flag3);
            routesContext2.getNodesList().add(walkDungeonNode);
            if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
                RoutesFeature.INSTANCE.clearState();
            }
            NebulaChatLogger.processTextAlternate("Dungeon Routes", "Added new Walk node");
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "dungeonBreaker")
    @Shortcut({ "ndr db" })
    public final void executeDungeonbreaker(@Arg("tunnel") boolean flag, @Arg("secretCounter") int idx, @Arg("awaitBat") boolean flag2, @Arg("nextDelay") int index, @Arg("manual") boolean flag3, @Arg("chain") boolean flag4) {
        if (DungeonRouteEditorManager.INSTANCE.isAltActive()) {
            DungeonRouteEditorManager.INSTANCE.updateDungeonNode();
        } else {
            DungeonRouteEditorManager.INSTANCE.updateSecondaryActiveSecondary();
            DungeonRouteEditorManager.INSTANCE.setAltActive(true);
            DungeonRouteEditorManager.INSTANCE.setExtraActive(flag);
            DungeonRouteEditorManager.INSTANCE.setCount(idx);
            DungeonRouteEditorManager.INSTANCE.setAuxActive(flag2);
            DungeonRouteEditorManager.INSTANCE.setSecondaryCount(index);
            DungeonRouteEditorManager.INSTANCE.setExtendedActive(flag3);
            DungeonRouteEditorManager.INSTANCE.setDeferredActive(flag4);
            NebulaChatLogger.processText("Dungeon Routes", "Left click blocks to add them, right click to remove them");
            if (flag) {
                NebulaChatLogger.processText("Dungeon Routes", "Tunnel blocks must form a straight line at feet or head height in front of where you finish");
            }
            NebulaChatLogger.processText("Dungeon Routes", "Run /ndr db to confirm");
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "rightClick")
    @Shortcut({ "ndr rc" })
    public final void executeRightclick(@Arg("itemName") @Quoted String str, @Arg("awaitSecret") boolean flag, @Arg("secretCounter") int idx, @Arg("awaitBat") boolean flag2, @Arg("nextDelay") int index, @Arg("manual") boolean flag3, @Arg("chain") boolean flag4) {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
        if (routesContext != null) {
            RoutesFeature.RoutesContext routesContext2 = routesContext;
            RightClickItemDungeonNode rightClickItemDungeonNode = new RightClickItemDungeonNode(str, flag, routesContext2.resolveTransform(pos), idx, flag2, index, flag3, flag4);
            routesContext2.getNodesList().add(rightClickItemDungeonNode);
            if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
                RoutesFeature.INSTANCE.clearState();
            }
            NebulaChatLogger.processTextAlternate("Dungeon Routes", "Added new Right Click node");
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "leftClick")
    @Shortcut({ "ndr lc" })
    public final void executeLeftclick(@Arg("itemName") @Quoted String str, @Arg("secretCounter") int idx, @Arg("awaitBat") boolean flag, @Arg("nextDelay") int index, @Arg("manual") boolean flag2, @Arg("chain") boolean flag3) {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
        if (routesContext != null) {
            RoutesFeature.RoutesContext routesContext2 = routesContext;
            LeftClickItemDungeonNode leftClickItemDungeonNode = new LeftClickItemDungeonNode(str, routesContext2.resolveTransform(pos), idx, flag, index, flag2, flag3);
            routesContext2.getNodesList().add(leftClickItemDungeonNode);
            if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
                RoutesFeature.INSTANCE.clearState();
            }
            NebulaChatLogger.processTextAlternate("Dungeon Routes", "Added new Left Click node");
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "load")
    @Shortcut({ "ndr load" })
    public final void executeLoad() {
        DungeonRouteStorage.INSTANCE.updateActive();
        if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
            RoutesFeature.INSTANCE.clearState();
        }
        NebulaChatLogger.processTextAlternate("Dungeon Routes", "Loaded");
    }

    @dev.rollczi.litecommands.annotations.execute.Execute
    @Shortcut({ "ndr" })
    public final void updateRoutesCommand() {
        DungeonRouteStorage.INSTANCE.updateActiveSecondary();
        if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
            RoutesFeature.INSTANCE.clearState();
        }
        DungeonRouteEditorManager.INSTANCE.setActive(!DungeonRouteEditorManager.INSTANCE.isActive());
        DungeonRouteEditorManager.INSTANCE.updateSecondaryActiveSecondary();
        if (DungeonRouteEditorManager.INSTANCE.isActive()) {
            NebulaChatLogger.processTextAlternate("Dungeon Routes", "Enabled edit mode");
        } else {
            NebulaChatLogger.processTextSecondary("Dungeon Routes", "Disabled edit mode");
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "clear")
    @Shortcut({ "ndr clear" })
    public final void executeClear() {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
        if (routesContext != null) {
            RoutesFeature.RoutesContext routesContext2 = routesContext;
            routesContext2.getNodesList().clear();
            if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
                RoutesFeature.INSTANCE.clearState();
            }
            NebulaChatLogger.processTextAlternate("Dungeon Routes", "Cleared all nodes at " + routesContext2.getName());
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "rotate")
    @Shortcut({ "ndr rot" })
    public final void executeRotate(@Arg("rotationType") DungeonRoutesCommand.RotationKind rotationKind, @Arg("secretCounter") int idx, @Arg("awaitBat") boolean flag, @Arg("nextDelay") int index, @Arg("manual") boolean flag2, @Arg("chain") boolean flag3) {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
        if (routesContext != null) {
            label41: {
                RoutesFeature.RoutesContext routesContext2 = routesContext;
                RotateDungeonNode rotateDungeonNode;
                switch(rotationKind) {
                    case Rotation:
                        rotateDungeonNode = new RotateDungeonNode(routesContext2.resolveTransformAlt(Rotation.COMPANION.getRotationSecondary()), null, routesContext2.resolveTransform(pos), idx, flag, index, flag2, flag3);
                        break;
                    case Block:
                        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                        BlockHitResult blockHitResult = hitResult instanceof BlockHitResult ? (BlockHitResult) hitResult : null;
                        if (!(hitResult instanceof BlockHitResult)) {
                            break label41;
                        }
                        BlockPos blockPos = blockHitResult.getBlockPos();
                        if (blockPos == null) {
                            break label41;
                        }
                        BlockPos pos2 = blockPos;
                        rotateDungeonNode = new RotateDungeonNode(null, routesContext2.resolveTransform(pos2), routesContext2.resolveTransform(pos), idx, flag, index, flag2, flag3);
                        break;
                    default:
                        throw new NoWhenBranchMatchedException();
                }
                RotateDungeonNode rotateDungeonNode2 = rotateDungeonNode;
                routesContext2.getNodesList().add(rotateDungeonNode2);
                if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
                    RoutesFeature.INSTANCE.clearState();
                }
                NebulaChatLogger.processTextAlternate("Dungeon Routes", "Added new Rotate node");
                return;
            }
            NebulaChatLogger.processTextSecondary("Dungeon Routes", "Look at the target block, or use the Rotation type");
        }
    }

    static {
    }


    @dev.rollczi.litecommands.annotations.execute.Execute(name = "editor")
    @Shortcut({ "ndr editor" })
    public final void executeEditor(@Arg("id") String str) {
        DungeonRouteEditorManager.INSTANCE.setSecondaryActiveAlt(str);
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "chat")
    @Shortcut({ "ndr chat" })
    public final void executeChat(@Arg("secretCounter") int idx, @Arg("awaitBat") boolean flag, @Arg("nextDelay") int index, @Arg("manual") boolean flag2, @Arg("chain") boolean flag3, @Join("message") String str) {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
        if (routesContext != null) {
            RoutesFeature.RoutesContext routesContext2 = routesContext;
            ChatDungeonNode chatDungeonNode = new ChatDungeonNode(str, routesContext2.resolveTransform(pos), idx, flag, index, flag2, flag3);
            routesContext2.getNodesList().add(chatDungeonNode);
            if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
                RoutesFeature.INSTANCE.clearState();
            }
            NebulaChatLogger.processTextAlternate("Dungeon Routes", "Added new Chat node");
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "remove")
    @Shortcut({ "ndr remove" })
    public final void executeRemove() {
        int idx = 0;
        int index = 0;
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
        if (routesContext != null) {
            RoutesFeature.RoutesContext routesContext2 = routesContext;
            BlockPos pos2 = routesContext2.resolveTransform(pos);
            List nodesList = routesContext2.getNodesList();
            ListIterator listIterator = nodesList.listIterator(nodesList.size());
            while (true) {
                if (listIterator.hasPrevious()) {
                    DungeonNode dungeonNode = (DungeonNode) listIterator.previous();
                    if (!Objects.equals(dungeonNode.getPos(), pos2)) {
                        continue;
                    }
                    idx = listIterator.nextIndex();
                    break;
                }
                idx = -1;
                break;
            }
            int index2 = idx;
            if (index2 == -1) {
                nodesList = routesContext2.getNodesList();
                listIterator = nodesList.listIterator(nodesList.size());
                label45: {
                    while (listIterator.hasPrevious()) {
                        DungeonNode dungeonNode2 = (DungeonNode) listIterator.previous();
                        if (WorldUtils.blockDistance(dungeonNode2.getPos(), pos2) <= 2.0) {
                            index = listIterator.nextIndex();
                            break label45;
                        }
                    }
                    index = -1;
                }
                index2 = index;
            }
            if (index2 != -1) {
                routesContext2.getNodesList().remove(index2);
                if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
                    RoutesFeature.INSTANCE.clearState();
                }
                NebulaChatLogger.processTextAlternate("Dungeon Routes", "Removed 1 node at current position");
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "end")
    @Shortcut({ "ndr end" })
    public final void executeEnd(@Arg("end") boolean flag) {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        Object routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
        if (routesContext != null) {
            RoutesFeature.RoutesContext routesContext2 = ((RoutesFeature.RoutesContext) routesContext);
            BlockPos pos2 = routesContext2.resolveTransform(pos);
            Iterable nodesList = routesContext2.getNodesList();
            Iterator it = nodesList.iterator();
            routesContext = null;
            while (it.hasNext()) {
                    Object obj = it.next();
                    DungeonNode dungeonNode = (DungeonNode) obj;
                    if (!Objects.equals(dungeonNode.getPos(), pos2)) {
                        continue;
                    }
                    routesContext = obj;
                    break;
                }
            Object dungeonNode2 = (routesContext);
            if ((DungeonNode)(routesContext) == null) {
                Iterable nodesList2 = routesContext2.getNodesList();
                label45: {
                    for (Object item : nodesList2) {
                        DungeonNode dungeonNode3 = (DungeonNode) item;
                        if (WorldUtils.blockDistance(dungeonNode3.getPos(), pos2) <= 2.0) {
                            routesContext = item;
                            break label45;
                        }
                    }
                    routesContext = null;
                }
                dungeonNode2 = (routesContext);
                if ((DungeonNode)(routesContext) == null) {
                    NebulaChatLogger.processTextSecondary("Dungeon Routes", "No route node at current position");
                    return;
                }
            }
            DungeonNode dungeonNode4 = ((DungeonNode) dungeonNode2);
            dungeonNode4.setEnd(flag);
            if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
                RoutesFeature.INSTANCE.clearState();
            }
            NebulaChatLogger.processTextAlternate("Dungeon Routes", "End flag " + (flag ? "enabled" : "disabled") + " for node at " + dungeonNode4.getPos());
        }
    }


    @dev.rollczi.litecommands.annotations.execute.Execute(name = "swapItem")
    @Shortcut({ "ndr swap" })
    public final void executeSwapitem(@Arg("itemName") @Quoted String str, @Arg("secretCounter") int idx, @Arg("awaitBat") boolean flag, @Arg("nextDelay") int index, @Arg("manual") boolean flag2, @Arg("chain") boolean flag3) {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        RoutesFeature.RoutesContext routesContext = RoutesFeature.INSTANCE.resolveEntry(pos);
        if (routesContext != null) {
            RoutesFeature.RoutesContext routesContext2 = routesContext;
            SwapItemDungeonNode swapItemDungeonNode = new SwapItemDungeonNode(str, routesContext2.resolveTransform(pos), idx, flag, index, flag2, flag3);
            routesContext2.getNodesList().add(swapItemDungeonNode);
            if (DungeonBossPhaseTracker.INSTANCE.isActive()) {
                RoutesFeature.INSTANCE.clearState();
            }
            NebulaChatLogger.processTextAlternate("Dungeon Routes", "Added new Swap Item node");
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "movementRecorder")
    @Shortcut({ "ndr movement" })
    public final void executeMovementrecorder(@Arg("recordRotation") boolean flag, @Arg("secretCounter") int idx, @Arg("awaitBat") boolean flag2, @Arg("nextDelay") int index, @Arg("manual") boolean flag3, @Arg("chain") boolean flag4) {
        BlockPos pos = MinecraftAccessor.getPlayer().blockPosition();
        if (RoutesFeature.INSTANCE.resolveEntry(pos) != null) {
            DungeonRouteEditorManager.INSTANCE.updateSecondaryActiveSecondary();
            DungeonRouteEditorManager.INSTANCE.setCount(idx);
            DungeonRouteEditorManager.INSTANCE.setAuxActive(flag2);
            DungeonRouteEditorManager.INSTANCE.setSecondaryCount(index);
            DungeonRouteEditorManager.INSTANCE.setExtendedActive(flag3);
            DungeonRouteEditorManager.INSTANCE.setDeferredActive(flag4);
            DungeonRouteRecorder.INSTANCE.updateBlockPos(pos, flag);
            NebulaChatLogger.processText("Dungeon Routes", "Recording movement from this position. Press [TAB] to save, or run /ndr cancel to discard it.");
        }
    }

    

    public static enum RotationKind {

        Rotation, Block;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }


}
