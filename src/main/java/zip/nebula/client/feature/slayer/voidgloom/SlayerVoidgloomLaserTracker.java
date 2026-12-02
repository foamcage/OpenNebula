package zip.nebula.client.feature.slayer.voidgloom;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Pair;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.ServerTickClock;
import zip.nebula.client.util.world.TerrainClearanceAnalyzer;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.slayer.VoidgloomBossTracker;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
public final class SlayerVoidgloomLaserTracker {

    public static final SlayerVoidgloomLaserTracker INSTANCE = new SlayerVoidgloomLaserTracker();

    public static final List items;

    public static final WalkPathExecutor.Controls entry = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);

    public static final List secondaryItems;

    public static final List altItems;

    public static boolean active;

    public static int count;

    public static SlayerVoidgloomLaserTracker.Stage secondaryEntry;

    public static VoidgloomLandingPlanner.Candidate altEntry;

    public static long timestamp;

    public static VoidgloomLandingPlanner.Candidate fallbackEntry;

    public static VoidgloomLandingPlanner.StateSnapshot extraEntry;

    public static long secondaryTimestamp;

    public static SlayerVoidgloomLaserTracker.Key auxEntry;

    public static List fallbackItems;

    public static VoidgloomLandingPlanner.Candidate extendedEntry;

    public static String text;

    public final boolean isActive() {
        return active;
    }

    public final int getCount() {
        return count;
    }

    private SlayerVoidgloomLaserTracker.Stage resolveEntry() {
        return VoidgloomSlayerMacroFeature.INSTANCE.getKeepCloserDistance() ? SlayerVoidgloomLaserTracker.Stage.NEAR : SlayerVoidgloomLaserTracker.Stage.FAR;
    }

    public final void setActive(boolean flag) {
        if (flag != active) {
            if (flag) {
                VoidgloomLaserTracker.PrimaryStateData primaryNestedState = VoidgloomLaserTracker.INSTANCE.getPrimaryNestedState();
                String str = primaryNestedState != null ? "own laser expected in " + NebulaRuntime.computeDistance(primaryNestedState.getCachedDistance() - (double) ServerTickClock.INSTANCE.getTimestampAlt(), 0) + "t" : "own laser up";
                NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Laser planner on (" + str + ")");
                active = true;
            } else {
                NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Laser planner off");
                this.updateActive();
            }
        }
    }

    public final WalkPathExecutor.Controls getEntry() {
        long timestampAlt = ServerTickClock.INSTANCE.getTimestampAlt();
        count = 45;
        secondaryEntry = VoidgloomSoulcryPlanner.INSTANCE.getCurrentPhase() == VoidgloomSoulcryPlanner.Phase.LASERS_CLOSE ? SlayerVoidgloomLaserTracker.Stage.CLOSE : this.resolveEntry();
        if (altEntry != null) {
            VoidgloomLandingPlanner.Candidate candidate = altEntry;
            int idx = (int) (timestampAlt - timestamp);
            if (INSTANCE.canHandleEntry(candidate, idx)) {
                count = 0;
                return candidate.resolveJump(idx);
            }
            altEntry = null;
        }
        Object vecSecondary = VoidgloomSoulcryPlanner.INSTANCE.getVecSecondary();
        if (vecSecondary == null) {
            vecSecondary = VoidgloomBossTracker.INSTANCE.getEnderMan().getBoundingBox().getCenter();
        }
        Vec3 vec = ((Vec3) vecSecondary);
        VoidgloomLaserTracker.PrimaryStateData nestedState = VoidgloomLaserTracker.INSTANCE.getNestedState();
        VoidgloomLaserTracker.PrimaryStateData primaryStateData = nestedState;
        if (nestedState == null) {
            primaryStateData = VoidgloomLaserTracker.INSTANCE.getPrimaryNestedState();
        }
        VoidgloomLaserTracker.PrimaryStateData primaryStateData2 = primaryStateData;
        List items2 = VoidgloomLaserTracker.INSTANCE.getItems();
        PlayerPhysicsSimulator position = VoidgloomLandingPlanner.INSTANCE.getPosition();
        if (fallbackEntry != null) {
            VoidgloomLandingPlanner.Candidate candidate2 = fallbackEntry;
            int index = (int) (timestampAlt - secondaryTimestamp);
            if (index < candidate2.getPulse() && INSTANCE.canHandlePosition(position, vec, items2, candidate2, index)) {
                return candidate2.resolveJump(index);
            }
            fallbackEntry = null;
        }
        if (nestedState == null) {
            return this.resolveEntry(position, vec, items2, primaryStateData2, SlayerVoidgloomLaserTracker.SecondaryStage.PRESTART);
        } else if (primaryStateData2.computeDistance(position.getDistanceSecondary(), position.getDistanceInternal()) < secondaryEntry.getSecondaryAmount()) {
            return this.resolveEntry(position, vec, items2, primaryStateData2, SlayerVoidgloomLaserTracker.SecondaryStage.EXIT);
        } else {
            VoidgloomLandingPlanner.StateSnapshot stateSnapshot = this.resolveEntry(position, vec);
            if (stateSnapshot == null) {
                return this.resolveEntry(position, vec, items2, primaryStateData2, SlayerVoidgloomLaserTracker.SecondaryStage.DODGE);
            } else {
                VoidgloomLandingPlanner.StateSnapshot stateSnapshot2 = stateSnapshot;
                SlayerVoidgloomLaserTracker.FallbackStateSnapshot fallbackStateSnapshot = this.resolveAltItems(position, vec, items2, primaryStateData2, SlayerVoidgloomLaserTracker.SecondaryStage.STATION);
                if (fallbackStateSnapshot != null && fallbackStateSnapshot.getEntry().isEnabled()) {
                    return this.resolveExtraEntry(fallbackStateSnapshot, SlayerVoidgloomLaserTracker.SecondaryStage.STATION);
                } else {
                    PlayerPhysicsSimulator position2 = stateSnapshot2.getPosition();
                    long val = timestampAlt + (long) stateSnapshot2.getItems().size();
                    Iterable iterable = items2;
                    Iterator it = iterable.iterator();
                    if (!it.hasNext()) {
                        throw new NoSuchElementException();
                    } else {
                        Object obj = it.next();
                        if (!it.hasNext()) {
                            vecSecondary = obj;
                        } else {
                            VoidgloomLaserTracker.PrimaryStateData primaryStateData3 = (VoidgloomLaserTracker.PrimaryStateData) obj;
                            double value = primaryStateData3.resolveDistance(position2.getDistanceSecondary(), position2.getDistanceInternal(), position2.getDistanceAlternate(), val);
                            do {
                                Object item = it.next();
                                VoidgloomLaserTracker.PrimaryStateData primaryStateData4 = (VoidgloomLaserTracker.PrimaryStateData) item;
                                double value2 = primaryStateData4.resolveDistance(position2.getDistanceSecondary(), position2.getDistanceInternal(), position2.getDistanceAlternate(), val);
                                if (Double.compare(value, value2) > 0) {
                                    obj = item;
                                    value = value2;
                                }
                            } while (it.hasNext());
                            vecSecondary = obj;
                        }
                        Object primaryStateData5 = (vecSecondary);
                        double value3 = ((VoidgloomLaserTracker.PrimaryStateData) primaryStateData5).resolveDistance(position2.getDistanceSecondary(), position2.getDistanceInternal(), position2.getDistanceAlternate(), val);
                        if (value3 > 45.0) {
                            return this.resolveIdle();
                        } else {
                            SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot = this.resolveEntry(stateSnapshot2, vec, items2, ((VoidgloomLaserTracker.PrimaryStateData) primaryStateData5), primaryStateData2, value3);
                            if (secondaryStateSnapshot != null && secondaryStateSnapshot.getSecondaryCount() >= 2) {
                                return this.resolveEntryAlt(secondaryStateSnapshot, stateSnapshot2);
                            } else {
                                obj = this.resolveAltItems(position, vec, items2, primaryStateData2, SlayerVoidgloomLaserTracker.SecondaryStage.DODGE);
                                return secondaryStateSnapshot == null || obj != null && ((SlayerVoidgloomLaserTracker.FallbackStateSnapshot) obj).getCount() <= 0 ? this.resolveExtraEntry((SlayerVoidgloomLaserTracker.FallbackStateSnapshot) obj, SlayerVoidgloomLaserTracker.SecondaryStage.DODGE) : this.resolveEntryAlt(secondaryStateSnapshot, stateSnapshot2);
                            }
                        }
                    }
                }
            }
        }
    }

    public final void setExtraEntry(Render3DEvent render3DEvent) {
        if (extraEntry != null) {
            List items2 = extraEntry.getItems();
            if (items2 != null) {
                List list = items2;
                WorldRender3D.INSTANCE.handleRenderDEventAlt(render3DEvent, list, ColorUtil.withAlpha(Color.GREEN, 200), 2.0, false);
                WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, WorldUtils.boxAround((Vec3) CollectionsKt.last(list), 0.3, 0.0, 0.3), ColorUtil.withAlpha(Color.GREEN, 60), ColorUtil.withAlpha(Color.GREEN, 200), 1.5, false, false);
                return;
            }
        }
    }

    public final double resolveAmount(VoidgloomLaserTracker.PrimaryStateData primaryStateData) {
        LocalPlayer player = MinecraftAccessor.getPlayer();
        return Math.max(0.0, this.resolveEntry().getSecondaryAmount() - primaryStateData.computeDistance(player.getX(), player.getZ())) / 0.45;
    }

    private boolean canHandleEntry(VoidgloomLandingPlanner.Candidate candidate, int idx) {
        boolean flag = MinecraftAccessor.getPlayer().onGround();
        if (idx == 1 && flag) {
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Lasers: hop " + candidate.getText() + " didn't leave the ground");
            return false;
        } else {
            return idx <= 44 && (idx <= candidate.getPulse() || !flag);
        }
    }

    private VoidgloomLandingPlanner.StateSnapshot resolveEntry(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec) {
        if (this.canHandlePosition(playerPhysicsSimulator)) {
            return new VoidgloomLandingPlanner.StateSnapshot(CollectionsKt.emptyList(), CollectionsKt.emptyList(), playerPhysicsSimulator, null);
        } else {
            VoidgloomLandingPlanner.StateSnapshot stateSnapshot = VoidgloomLandingPlanner.INSTANCE.resolveEntry(playerPhysicsSimulator, vec, 12, ((kotlin.jvm.functions.Function1) number -> SlayerVoidgloomLaserTracker.resolveEntry(KotlinReflectBridge.unboxInt(number))), ((kotlin.jvm.functions.Function1) (_a0) -> SlayerVoidgloomLaserTracker.canHandleVoidgloomLaser((SlayerVoidgloomLaserTracker) (this), ((zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator) _a0))));
            return stateSnapshot.getText() == null ? stateSnapshot : null;
        }
    }

    private boolean canHandlePosition(PlayerPhysicsSimulator playerPhysicsSimulator) {
        return playerPhysicsSimulator.isEnabled() && playerPhysicsSimulator.getSecondaryPosition().horizontalDistance() < 0.01;
    }

    private void updateActive() {
        active = false;
        count = 0;
        altEntry = null;
        fallbackEntry = null;
        extraEntry = null;
        auxEntry = null;
        fallbackItems = CollectionsKt.emptyList();
        extendedEntry = null;
        text = null;
    }

    private SlayerVoidgloomLaserTracker.SecondaryStateSnapshot resolveEntry(VoidgloomLandingPlanner.StateSnapshot stateSnapshot, Vec3 vec, List list, VoidgloomLaserTracker.PrimaryStateData primaryStateData, VoidgloomLaserTracker.PrimaryStateData primaryStateData2, double doubleVal) {
        long timestampAlt = ServerTickClock.INSTANCE.getTimestampAlt();
        Iterable indices = CollectionsKt.getIndices(stateSnapshot.getItems());
        boolean flag;
        if (indices instanceof Collection && ((Collection) indices).isEmpty()) {
            flag = false;
        } else {
            Iterator it = indices.iterator();
            flag = false;
            while (it.hasNext()) {
                int idx = ((IntIterator) it).nextInt();
                if (INSTANCE.canHandleItems(list, (Vec3) stateSnapshot.getItems().get(idx), timestampAlt + (long) idx)) {
                    flag = true;
                    break;
                }
            }
        }
        if (flag) {
            return null;
        } else {
            PlayerPhysicsSimulator position = stateSnapshot.getPosition();
            long val = timestampAlt + (long) stateSnapshot.getItems().size();
            int index = (int) Math.floor(doubleVal);
            Iterable iterable = this.resolveItems(position, vec, primaryStateData, primaryStateData2);
            Collection list2 = new ArrayList();
            int index2 = 0;
            for (Object item : iterable) {
                SlayerVoidgloomLaserTracker.AltStateSnapshot altStateSnapshot = (SlayerVoidgloomLaserTracker.AltStateSnapshot) item;
                SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot = INSTANCE.resolveEntryAlt(altStateSnapshot, list, primaryStateData, position, val, index);
                if (secondaryStateSnapshot != null) {
                    SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot2 = secondaryStateSnapshot;
                    list2.add(secondaryStateSnapshot2);
                }
            }
            List list3 = (List) list2;
            Iterable iterable2 = list3;
            Collection list4 = new ArrayList();
            for (Object item2 : iterable2) {
                SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot3 = (SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) item2;
                if (secondaryStateSnapshot3.getEntry().getEntry().isEnabled() && secondaryStateSnapshot3.getSecondaryCount() >= 2) {
                    list4.add(item2);
                }
            }
            Iterable iterable3 = (List) list4;
            Iterator it2 = iterable3.iterator();
            Object obj;
            if (!it2.hasNext()) {
                obj = null;
            } else {
                Object item4 = it2.next();
                if (!it2.hasNext()) {
                    obj = item4;
                } else {
                    SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot4 = (SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) item4;
                    index2 = 0;
                    double value = this.resolveExtendedEntry(secondaryStateSnapshot4);
                    do {
                        Object item5 = it2.next();
                        SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot5 = (SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) item5;
                        double value2 = this.resolveExtendedEntry(secondaryStateSnapshot5);
                        if (Double.compare(value, value2) < 0) {
                            item4 = item5;
                            value = value2;
                        }
                    } while (it2.hasNext());
                    obj = item4;
                }
            }
            SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot6 = (SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) obj;
            if ((SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) obj == null) {
                Iterable iterable4 = list3;
                Collection list5 = new ArrayList();
                index2 = 0;
                for (Object item3 : iterable4) {
                    SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot7 = (SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) item3;
                    if (!secondaryStateSnapshot7.getEntry().getEntry().isEnabled() && secondaryStateSnapshot7.getSecondaryCount() >= 2) {
                        list5.add(item3);
                    }
                }
                Iterable iterable5 = (List) list5;
                Iterator it3 = iterable5.iterator();
                Object item6;
                if (!it3.hasNext()) {
                    item6 = null;
                } else {
                    Object item7 = it3.next();
                    if (!it3.hasNext()) {
                        item6 = item7;
                    } else {
                        SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot8 = (SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) item7;
                        double value3 = this.resolveExtendedEntry(secondaryStateSnapshot8);
                        do {
                            Object item8 = it3.next();
                            SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot9 = (SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) item8;
                            double value4 = this.resolveExtendedEntry(secondaryStateSnapshot9);
                            if (Double.compare(value3, value4) < 0) {
                                item7 = item8;
                                value3 = value4;
                            }
                        } while (it3.hasNext());
                        item6 = item7;
                    }
                }
                secondaryStateSnapshot6 = (SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) item6;
                if ((SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) item6 == null) {
                    Iterable iterable6 = list3;
                    Iterator it4 = iterable6.iterator();
                    Object item9;
                    if (!it4.hasNext()) {
                        item9 = null;
                    } else {
                        Object item10 = it4.next();
                        if (!it4.hasNext()) {
                            item9 = item10;
                        } else {
                            SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot10 = (SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) item10;
                            index2 = secondaryStateSnapshot10.getSecondaryCount();
                            do {
                                Object item11 = it4.next();
                                SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot11 = (SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) item11;
                                int secondaryCount = secondaryStateSnapshot11.getSecondaryCount();
                                if (index2 < secondaryCount) {
                                    item10 = item11;
                                    index2 = secondaryCount;
                                }
                            } while (it4.hasNext());
                            item9 = item10;
                        }
                    }
                    secondaryStateSnapshot6 = (SlayerVoidgloomLaserTracker.SecondaryStateSnapshot) item9;
                }
            }
            return secondaryStateSnapshot6;
        }
    }

    private WalkPathExecutor.Controls resolveEntryAlt(SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot, VoidgloomLandingPlanner.StateSnapshot stateSnapshot) {
        return secondaryStateSnapshot.getCount() <= 0 && stateSnapshot.getItems().isEmpty() ? this.resolveExtraEntry(secondaryStateSnapshot) : this.resolveCount(secondaryStateSnapshot);
    }

    private double resolveExtendedEntry(SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot) {
        double value = Objects.equals(secondaryStateSnapshot.getEntry().getEntry(), extendedEntry) ? 1.0 : 0.0;
        return (double) secondaryStateSnapshot.getSecondaryCount() - secondaryStateSnapshot.getSecondaryEntry().resolveAmount(secondaryEntry.getAmount()) + value;
    }

    private SlayerVoidgloomLaserTracker.SecondaryStateSnapshot resolveEntryAlt(SlayerVoidgloomLaserTracker.AltStateSnapshot altStateSnapshot, List list, VoidgloomLaserTracker.PrimaryStateData primaryStateData, PlayerPhysicsSimulator playerPhysicsSimulator, long longVal, int idx) {
        boolean flag = false;
        VoidgloomLandingPlanner.StateSnapshot secondaryEntry2 = altStateSnapshot.getSecondaryEntry();
        if (secondaryEntry2 != null) {
            List items2 = secondaryEntry2.getItems();
            if (items2 != null) {
                List list2 = items2;
                SlayerVoidgloomLaserTracker.BossHiddenState altEntry2 = altStateSnapshot.getAltEntry();
                if (altEntry2 == null) {
                    return null;
                }
                SlayerVoidgloomLaserTracker.BossHiddenState bossHiddenState = altEntry2;
                Vec3 vec = (Vec3) CollectionsKt.last(list2);
                Iterable iterable = list;
                int index = 0;
                Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                for (Object item : iterable) {
                    VoidgloomLaserTracker.PrimaryStateData primaryStateData2 = (VoidgloomLaserTracker.PrimaryStateData) item;
                    list3.add(INSTANCE.resolveEntryExtra(primaryStateData2, list2));
                }
                List list4 = (List) list3;
                Integer intVal = null;
                index = 0;
                int index2 = -20;
                for (; index2 <= idx; index2++) {
                        label79: {
                            long val = longVal + (long) index2;
                            if (primaryStateData.isDistance(playerPhysicsSimulator.getDistanceSecondary(), playerPhysicsSimulator.getDistanceInternal(), val, vec.x, vec.z, val + (long) list2.size() - 1L)) {
                                Iterable indices = CollectionsKt.getIndices(list);
                                boolean matched;
                                if (indices instanceof Collection && ((Collection) indices).isEmpty()) {
                                    matched = true;
                                } else {
                                    Iterator it = indices.iterator();
                                    matched = true;
                                    while (it.hasNext()) {
                                        int index3 = ((IntIterator) it).nextInt();
                                        if (INSTANCE.hasEntry((VoidgloomLaserTracker.PrimaryStateData) list.get(index3), (SlayerVoidgloomLaserTracker.StateSnapshot) list4.get(index3), val)) {
                                            matched = false;
                                            break;
                                        }
                                    }
                                }
                                if (matched) {
                                    flag = true;
                                    break label79;
                                }
                            }
                            flag = false;
                        }
                        boolean matched2 = flag;
                        if (matched2) {
                            if (intVal == null) {
                                intVal = index2;
                            }
                            index = index2;
                        } else if (intVal != null) {
                            if (index >= 0) {
                                break;
                            }
                            intVal = null;
                        }
                                        }
                if (intVal != null) {
                    index2 = intVal;
                    int index4 = Math.max((index2 + index) / 2, 0);
                    return new SlayerVoidgloomLaserTracker.SecondaryStateSnapshot(altStateSnapshot, bossHiddenState, index4, Math.min(index4 - index2, index - index4));
                }
                return null;
            }
        }
        return null;
    }

    private SlayerVoidgloomLaserTracker.StateSnapshot resolveEntryExtra(VoidgloomLaserTracker.PrimaryStateData primaryStateData, List list) {
        double[] doubleVals = new double[list.size()];
        double[] doubleVals2 = new double[list.size()];
        boolean[] flags = new boolean[list.size()];
        int idx = 0;
        for (int i = list.size(); idx < i; idx++) {
            Vec3 vec = (Vec3) list.get(idx);
            double value = primaryStateData.computeDistance(vec.x, vec.z);
            doubleVals[idx] = primaryStateData.computeDistancePrimary(vec.x, vec.z);
            doubleVals2[idx] = primaryStateData.computeDistance(value);
            flags[idx] = primaryStateData.isDistance(value, vec.y);
        }
        return new SlayerVoidgloomLaserTracker.StateSnapshot(doubleVals, doubleVals2, flags);
    }

    private boolean hasEntry(VoidgloomLaserTracker.PrimaryStateData primaryStateData, SlayerVoidgloomLaserTracker.StateSnapshot stateSnapshot, long longVal) {
        int idx = 0;
        for (int i = stateSnapshot.getAmountArray().length; idx < i; idx++) {
            if (stateSnapshot.getEnabledArray()[idx] && VoidgloomLaserTracker.PrimaryStateData.invokeWithDefaults(primaryStateData, stateSnapshot.getAmountArray()[idx], stateSnapshot.getSecondaryAmountArray()[idx], longVal + (long) idx, 0.0, 8, null)) {
                return true;
            }
        }
        return false;
    }

    private boolean canHandleItems(List list, Vec3 vec, long longVal) {
        Iterable iterable = list;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                VoidgloomLaserTracker.PrimaryStateData primaryStateData = (VoidgloomLaserTracker.PrimaryStateData) obj;
                if (VoidgloomLaserTracker.PrimaryStateData.invokeWithDefaults(primaryStateData, vec.x, vec.z, vec.y, longVal, 0.0, 16, null)) {
                    flag = true;
                    break;
                }
            }
        }
        return flag;
    }

    private List resolveItems(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, VoidgloomLaserTracker.PrimaryStateData primaryStateData, VoidgloomLaserTracker.PrimaryStateData primaryStateData2) {
        SlayerVoidgloomLaserTracker.Key key = new SlayerVoidgloomLaserTracker.Key(MathKt.roundToLong(playerPhysicsSimulator.getDistanceSecondary() * (double) 1000), MathKt.roundToLong(playerPhysicsSimulator.getDistanceAlternate() * (double) 1000), MathKt.roundToLong(playerPhysicsSimulator.getDistanceInternal() * (double) 1000), MathKt.roundToLong(playerPhysicsSimulator.getFactorAlt() * (float) 10), MathKt.roundToLong(vec.x * (double) 100), MathKt.roundToLong(vec.z * (double) 100), MathKt.roundToLong(primaryStateData.getDistance() * (double) 100), MathKt.roundToLong(primaryStateData.getPrimaryDistance() * (double) 100), MathKt.roundToLong(primaryStateData2.getDistance() * (double) 100), MathKt.roundToLong(primaryStateData2.getPrimaryDistance() * (double) 100));
        if (Objects.equals(key, auxEntry)) {
            return fallbackItems;
        } else {
            auxEntry = key;
            Iterable iterable = this.resolveItems(playerPhysicsSimulator, primaryStateData);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                VoidgloomLandingPlanner.Candidate candidate = (VoidgloomLandingPlanner.Candidate) item;
                list.add(INSTANCE.resolveEntry(playerPhysicsSimulator, vec, candidate, primaryStateData2));
            }
            fallbackItems = (List) list;
            return fallbackItems;
        }
    }

    private List resolveItems(PlayerPhysicsSimulator playerPhysicsSimulator, VoidgloomLaserTracker.PrimaryStateData primaryStateData) {
        List items2 = VoidgloomLandingPlanner.INSTANCE.getItems();
        int idx = MathKt.roundToInt(((double) playerPhysicsSimulator.getFactorAlt() - primaryStateData.computeDistancePrimary(playerPhysicsSimulator.getDistanceSecondary(), playerPhysicsSimulator.getDistanceInternal()) - (double) 180) / (double) 45);
        int count2 = items2.size();
        int index = idx % count2;
        int index2 = index + (count2 & ((index ^ count2) & (index | -index)) >> 31);
        Pair pair = (Pair) items2.get(index2);
        count2 = ((Number) pair.component1()).intValue();
        index = ((Number) pair.component2()).intValue();
        Pair pair2 = (Pair) items2.get((index2 + 1) % items2.size());
        int index3 = ((Number) pair2.component1()).intValue();
        int index4 = ((Number) pair2.component2()).intValue();
        Pair pair3 = (Pair) items2.get((index2 + items2.size() - 1) % items2.size());
        int index5 = ((Number) pair3.component1()).intValue();
        int index6 = ((Number) pair3.component2()).intValue();
        VoidgloomLandingPlanner.Candidate[] candidates = new VoidgloomLandingPlanner.Candidate[] { new VoidgloomLandingPlanner.Candidate(count2, index, false, 8, true), new VoidgloomLandingPlanner.Candidate(count2, index, false, 14, true), new VoidgloomLandingPlanner.Candidate(index3, index4, false, 10, true), new VoidgloomLandingPlanner.Candidate(index5, index6, false, 10, true), new VoidgloomLandingPlanner.Candidate(0, 0, false, 0, true) };
        return CollectionsKt.listOf(candidates);
    }

    private SlayerVoidgloomLaserTracker.AltStateSnapshot resolveEntry(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, VoidgloomLandingPlanner.Candidate candidate, VoidgloomLaserTracker.PrimaryStateData primaryStateData) {
        VoidgloomLandingPlanner.StateSnapshot stateSnapshot = VoidgloomLandingPlanner.invokeWithDefaults(VoidgloomLandingPlanner.INSTANCE, playerPhysicsSimulator, vec, 44, ((kotlin.jvm.functions.Function1) (_a0) -> ((VoidgloomLandingPlanner.Candidate) (candidate)).resolveJump(KotlinReflectBridge.unboxInt(_a0))), null, 16, null);
        String text2 = stateSnapshot.getText();
        if (text2 != null) {
            return new SlayerVoidgloomLaserTracker.AltStateSnapshot(candidate, null, null, text2);
        } else if ((Boolean) CollectionsKt.first(stateSnapshot.getSecondaryItems())) {
            return new SlayerVoidgloomLaserTracker.AltStateSnapshot(candidate, null, null, "no takeoff");
        } else {
            Iterable iterable = RangesKt.until(1, stateSnapshot.getItems().size());
            Iterator it = iterable.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    int idx = ((Number) item).intValue();
                    if (!(Boolean) stateSnapshot.getSecondaryItems().get(idx)) {
                        continue;
                    }
                    obj = (Integer) item;
                    break;
                }
            if (obj != null) {
                int index = ((Number)(obj)).intValue();
                Vec3 vec2 = (Vec3) stateSnapshot.getItems().get(index);
                return TerrainClearanceAnalyzer.INSTANCE.getNearestDropDistance(vec2.x, vec2.z, vec2.y) < 1.0 ? new SlayerVoidgloomLaserTracker.AltStateSnapshot(candidate, null, null, "edge landing") : new SlayerVoidgloomLaserTracker.AltStateSnapshot(candidate, stateSnapshot, this.resolveEntrySecondary(vec2, primaryStateData), null);
            } else {
                return new SlayerVoidgloomLaserTracker.AltStateSnapshot(candidate, null, null, "no landing");
            }
        }
    }

    private WalkPathExecutor.Controls resolveExtraEntry(SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot) {
        VoidgloomLandingPlanner.Candidate entry2 = secondaryStateSnapshot.getEntry().getEntry();
        extraEntry = secondaryStateSnapshot.getEntry().getSecondaryEntry();
        count = 0;
        altEntry = entry2;
        timestamp = ServerTickClock.INSTANCE.getTimestampAlt();
        extendedEntry = entry2;
        String str = "hop " + timestamp;
        String text2 = entry2.getText();
        SlayerVoidgloomLaserTracker.BossHiddenState secondaryEntry2 = secondaryStateSnapshot.getSecondaryEntry();
        int secondaryCount = secondaryStateSnapshot.getSecondaryCount();
        String text3 = text2;
        this.updateText(str, "hop " + text3 + " (margin " + secondaryCount + "t, lands at " + secondaryEntry2 + ")");
        return entry2.resolveJump(0);
    }

    private WalkPathExecutor.Controls resolveCount(SlayerVoidgloomLaserTracker.SecondaryStateSnapshot secondaryStateSnapshot) {
        count = secondaryStateSnapshot.getCount();
        extendedEntry = secondaryStateSnapshot.getEntry().getEntry();
        extraEntry = secondaryStateSnapshot.getEntry().getSecondaryEntry();
        String str = "wait " + secondaryStateSnapshot.getEntry().getEntry().getText();
        int count2 = secondaryStateSnapshot.getCount();
        String text2 = secondaryStateSnapshot.getEntry().getEntry().getText();
        int secondaryCount = secondaryStateSnapshot.getSecondaryCount();
        String text3 = text2;
        int idx = count2;
        this.updateText(str, "waiting " + idx + "t to hop " + text3 + " (margin " + secondaryCount + "t)");
        return entry;
    }

    private WalkPathExecutor.Controls resolveIdle() {
        extendedEntry = null;
        extraEntry = null;
        this.updateText("idle", "standing, no wall due");
        return entry;
    }

    private WalkPathExecutor.Controls resolveEntry(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, List list, VoidgloomLaserTracker.PrimaryStateData primaryStateData, SlayerVoidgloomLaserTracker.SecondaryStage secondaryStage) {
        return this.resolveExtraEntry(this.resolveAltItems(playerPhysicsSimulator, vec, list, primaryStateData, secondaryStage), secondaryStage);
    }

    private SlayerVoidgloomLaserTracker.FallbackStateSnapshot resolveAltItems(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, List list, VoidgloomLaserTracker.PrimaryStateData primaryStateData, SlayerVoidgloomLaserTracker.SecondaryStage secondaryStage) {
        Iterable iterable = secondaryStage == SlayerVoidgloomLaserTracker.SecondaryStage.DODGE ? altItems : secondaryItems;
        Collection list2 = new ArrayList();
        for (Object item : iterable) {
            VoidgloomLandingPlanner.Candidate candidate = (VoidgloomLandingPlanner.Candidate) item;
            SlayerVoidgloomLaserTracker.FallbackStateSnapshot fallbackStateSnapshot = INSTANCE.resolveEntryExtra(playerPhysicsSimulator, vec, list, primaryStateData, candidate, secondaryStage);
            if (fallbackStateSnapshot != null) {
                SlayerVoidgloomLaserTracker.FallbackStateSnapshot fallbackStateSnapshot2 = fallbackStateSnapshot;
                list2.add(fallbackStateSnapshot2);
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
                SlayerVoidgloomLaserTracker.FallbackStateSnapshot fallbackStateSnapshot3 = (SlayerVoidgloomLaserTracker.FallbackStateSnapshot) item2;
                double amount = fallbackStateSnapshot3.getAmount();
                do {
                    Object item3 = it.next();
                    SlayerVoidgloomLaserTracker.FallbackStateSnapshot fallbackStateSnapshot4 = (SlayerVoidgloomLaserTracker.FallbackStateSnapshot) item3;
                    double amount2 = fallbackStateSnapshot4.getAmount();
                    if (Double.compare(amount, amount2) > 0) {
                        item2 = item3;
                        amount = amount2;
                    }
                } while (it.hasNext());
                obj = item2;
            }
        }
        return (SlayerVoidgloomLaserTracker.FallbackStateSnapshot) obj;
    }

    private WalkPathExecutor.Controls resolveExtraEntry(SlayerVoidgloomLaserTracker.FallbackStateSnapshot fallbackStateSnapshot, SlayerVoidgloomLaserTracker.SecondaryStage secondaryStage) {
        extraEntry = null;
        if (fallbackStateSnapshot == null) {
            return entry;
        } else {
            extendedEntry = fallbackStateSnapshot.getEntry();
            fallbackEntry = fallbackStateSnapshot.getEntry();
            secondaryTimestamp = ServerTickClock.INSTANCE.getTimestampAlt();
            String str = secondaryStage.name() + " " + fallbackStateSnapshot.getEntry().getText();
            String text3 = secondaryStage.name().toLowerCase(Locale.ROOT);
            String text2 = fallbackStateSnapshot.getEntry().getText();
            SlayerVoidgloomLaserTracker.BossHiddenState secondaryEntry2 = fallbackStateSnapshot.getSecondaryEntry();
            int count2 = fallbackStateSnapshot.getCount();
            String text4 = text2;
            this.updateText(str, text3 + " " + text4 + " (" + count2 + " touch ticks, ends at " + secondaryEntry2 + ")");
            return fallbackStateSnapshot.getEntry().resolveJump(0);
        }
    }

    private boolean canHandlePosition(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, List list, VoidgloomLandingPlanner.Candidate candidate, int idx) {
        int index = this.resolveCountAlt(candidate) - idx;
        VoidgloomLandingPlanner.StateSnapshot stateSnapshot = VoidgloomLandingPlanner.INSTANCE.resolveEntry(playerPhysicsSimulator, vec, index, ((kotlin.jvm.functions.Function1) number -> SlayerVoidgloomLaserTracker.resolveEntry(candidate, idx, KotlinReflectBridge.unboxInt(number))), ((kotlin.jvm.functions.Function1) (_a0) -> SlayerVoidgloomLaserTracker.canHandleVoidgloomLaser((SlayerVoidgloomLaserTracker) (this), ((zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator) _a0))));
        return stateSnapshot.getText() == null && this.resolveCount(list, stateSnapshot, index) == 0;
    }

    private int resolveCountAlt(VoidgloomLandingPlanner.Candidate candidate) {
        return candidate.isJump() ? 44 : candidate.getPulse() + 12;
    }

    private int resolveCount(List list, VoidgloomLandingPlanner.StateSnapshot stateSnapshot, int idx) {
        Iterable iterable = RangesKt.until(0, idx);
        int index;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            index = 0;
        } else {
            int index2 = 0;
            Iterator it = iterable.iterator();
            while (it.hasNext()) {
                int index3 = ((IntIterator) it).nextInt();
                if (INSTANCE.canHandleItems(list, (Vec3) stateSnapshot.getItems().get(Math.min(index3, CollectionsKt.getLastIndex(stateSnapshot.getItems()))), ServerTickClock.INSTANCE.getTimestampAlt() + (long) index3)) {
                    if (++index2 < 0) {
                        CollectionsKt.throwCountOverflow();
                    }
                }
            }
            index = index2;
        }
        return index;
    }

    private SlayerVoidgloomLaserTracker.FallbackStateSnapshot resolveEntryExtra(PlayerPhysicsSimulator playerPhysicsSimulator, Vec3 vec, List list, VoidgloomLaserTracker.PrimaryStateData primaryStateData, VoidgloomLandingPlanner.Candidate candidate, SlayerVoidgloomLaserTracker.SecondaryStage secondaryStage) {
        boolean flag = secondaryStage == SlayerVoidgloomLaserTracker.SecondaryStage.STATION;
        VoidgloomLandingPlanner.StateSnapshot stateSnapshot = VoidgloomLandingPlanner.INSTANCE.resolveEntry(playerPhysicsSimulator, vec, this.resolveCountAlt(candidate), ((kotlin.jvm.functions.Function1) (_a0) -> ((VoidgloomLandingPlanner.Candidate) (candidate)).resolveJump(KotlinReflectBridge.unboxInt(_a0))), ((kotlin.jvm.functions.Function1) (_a0) -> SlayerVoidgloomLaserTracker.canHandleVoidgloomLaser((SlayerVoidgloomLaserTracker) (this), ((zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator) _a0))));
        if (stateSnapshot.getText() != null) {
            return null;
        } else {
            int idx = this.resolveCount(list, stateSnapshot, flag ? stateSnapshot.getItems().size() : this.resolveCountAlt(candidate));
            Vec3 vec2 = (Vec3) CollectionsKt.last(stateSnapshot.getItems());
            long val = ServerTickClock.INSTANCE.getTimestampAlt() + (long) stateSnapshot.getItems().size() - 1L;
            Iterator it = list.iterator();
            if (!it.hasNext()) {
                throw new NoSuchElementException();
            } else {
                VoidgloomLaserTracker.PrimaryStateData primaryStateData2 = (VoidgloomLaserTracker.PrimaryStateData) it.next();
                double value = primaryStateData2.resolveDistance(vec2.x, vec2.z, vec2.y, val) - Math.max(0.0, primaryStateData2.getCachedDistance() - (double) val);
                while (it.hasNext()) {
                    VoidgloomLaserTracker.PrimaryStateData primaryStateData3 = (VoidgloomLaserTracker.PrimaryStateData) it.next();
                    double value2 = primaryStateData3.resolveDistance(vec2.x, vec2.z, vec2.y, val) - Math.max(0.0, primaryStateData3.getCachedDistance() - (double) val);
                    value = Math.min(value, value2);
                }
                double value3 = secondaryEntry == SlayerVoidgloomLaserTracker.Stage.CLOSE ? Double.MAX_VALUE : 20.0;
                if (flag && candidate.isEnabled() && value < value3) {
                    return null;
                } else {
                    SlayerVoidgloomLaserTracker.BossHiddenState bossHiddenState = this.resolveEntrySecondary(vec2, primaryStateData);
                    double value4 = primaryStateData.getSecondaryDistance() - vec2.y;
                    double value5 = 100.0 * (double) idx + 10.0 * Math.max(0.0, secondaryEntry.getSecondaryAmount() - bossHiddenState.getAmount()) + Math.max(0.0, secondaryStage.getAmount() - value) + bossHiddenState.resolveAmount(secondaryEntry.getAmount());
                    if (value4 > 0.25) {
                        value5 += 5.0 * value4;
                    }
                    if (TerrainClearanceAnalyzer.INSTANCE.getNearestDropDistance(vec2.x, vec2.z, vec2.y) < 1.0) {
                        value5 += 50.0;
                    }
                    if (Objects.equals(candidate, extendedEntry)) {
                        value5--;
                    }
                    if (flag && !candidate.isEnabled() && secondaryEntry != SlayerVoidgloomLaserTracker.Stage.CLOSE) {
                        value5 -= 2.0;
                    }
                    return new SlayerVoidgloomLaserTracker.FallbackStateSnapshot(candidate, value5, idx, bossHiddenState);
                }
            }
        }
    }

    private SlayerVoidgloomLaserTracker.BossHiddenState resolveEntrySecondary(Vec3 vec, VoidgloomLaserTracker.PrimaryStateData primaryStateData) {
        TerrainClearanceAnalyzer.RayProbeResult rayProbeResult = TerrainClearanceAnalyzer.INSTANCE.probeRay(vec.x, vec.z, vec.y, Math.toRadians(primaryStateData.computeDistancePrimary(vec.x, vec.z)) - (Math.PI / 2), 3.0);
        return new SlayerVoidgloomLaserTracker.BossHiddenState(primaryStateData.computeDistance(vec.x, vec.z), TerrainClearanceAnalyzer.INSTANCE.getFootprintHeadroom(vec.x, vec.z, vec.y, 8.0), rayProbeResult.getDistance(), TerrainClearanceAnalyzer.INSTANCE.getOpennessRatio(vec.x, vec.z, vec.y), VoidgloomLandingPlanner.INSTANCE.canHandlePosition(vec.add(0.0, 1.62, 0.0), VoidgloomBossTracker.INSTANCE.getEnderMan().position()));
    }

    private void updateText(String str, String str2) {
        if (!Objects.equals(str, text)) {
            text = str;
            NebulaChatLogger.logText(VoidgloomSlayerMacroFeature.INSTANCE.getMacroName(), "Lasers: " + str2);
        }
    }

    public static final WalkPathExecutor.Controls resolveEntry(int idx) {
        return entry;
    }

    public static final WalkPathExecutor.Controls resolveEntry(VoidgloomLandingPlanner.Candidate candidate, int idx, int index) {
        return candidate.resolveJump(index + idx);
    }

    public static final boolean canHandleVoidgloomLaser(SlayerVoidgloomLaserTracker slayerVoidgloomLaserTracker, PlayerPhysicsSimulator playerPhysicsSimulator) {
        return slayerVoidgloomLaserTracker.canHandlePosition(playerPhysicsSimulator);
    }

    static {
        Integer[] intVals = new Integer[] { 6, 12 };
        items = CollectionsKt.listOf(intVals);
        Collection collection = CollectionsKt.listOf(new VoidgloomLandingPlanner.Candidate(0, 0, false, 0));
        Iterable items2 = VoidgloomLandingPlanner.INSTANCE.getItems();
        Collection collection2 = collection;
        Collection list = new ArrayList();
        for (Object item : items2) {
            Pair pair = (Pair) item;
            int idx = ((Number) pair.component1()).intValue();
            int index = ((Number) pair.component2()).intValue();
            Iterable iterable = items;
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item2 : iterable) {
                int offset = ((Number) item2).intValue();
                list2.add(new VoidgloomLandingPlanner.Candidate(idx, index, false, offset));
            }
            Iterable iterable2 = (List) list2;
            CollectionsKt.addAll(list, iterable2);
        }
        secondaryItems = CollectionsKt.plus(collection2, (List) list);
        collection = CollectionsKt.listOf(new VoidgloomLandingPlanner.Candidate(0, 0, false, 0));
        Iterable items3 = VoidgloomLandingPlanner.INSTANCE.getItems();
        collection2 = collection;
        list = new ArrayList();
        for (Object item3 : items3) {
            Pair pair2 = (Pair) item3;
            int step = ((Number) pair2.component1()).intValue();
            int cursor = ((Number) pair2.component2()).intValue();
            Iterable iterable3 = items;
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));
            for (Object item4 : iterable3) {
                int limit = ((Number) item4).intValue();
                list3.add(new VoidgloomLandingPlanner.Candidate(step, cursor, false, limit));
            }
            Iterable iterable4 = CollectionsKt.plus((List) list3, new VoidgloomLandingPlanner.Candidate(step, cursor, false, ((Number) CollectionsKt.last(items)).intValue(), true));
            CollectionsKt.addAll(list, iterable4);
        }
        altItems = CollectionsKt.plus(CollectionsKt.plus(collection2, (List) list), new VoidgloomLandingPlanner.Candidate(0, 0, false, 0, true));
        secondaryEntry = SlayerVoidgloomLaserTracker.Stage.FAR;
        fallbackItems = CollectionsKt.emptyList();
    }



    public static final class Key {

        public final long x;

        public final long y;

        public final long z;

        public final long yaw;

        public final long gazeX;

        public final long gazeZ;

        public final long laserX;

        public final long laserZ;

        public final long centreX;

        public final long centreZ;

        public Key(long x2, long y2, long z2, long yaw2, long gazeX2, long gazeZ2, long laserX2, long laserZ2, long centreX2, long centreZ2) {
            this.x = x2;
            this.y = y2;
            this.z = z2;
            this.yaw = yaw2;
            this.gazeX = gazeX2;
            this.gazeZ = gazeZ2;
            this.laserX = laserX2;
            this.laserZ = laserZ2;
            this.centreX = centreX2;
            this.centreZ = centreZ2;
        }

        @Override
        public String toString() {
            long centreZ2 = this.centreZ;
            long centreX2 = this.centreX;
            long laserZ2 = this.laserZ;
            long laserX2 = this.laserX;
            long gazeZ2 = this.gazeZ;
            long gazeX2 = this.gazeX;
            long yaw2 = this.yaw;
            long z2 = this.z;
            long y2 = this.y;
            long x2 = this.x;
            return "Key(x=" + x2 + ", y=" + y2 + ", z=" + z2 + ", yaw=" + yaw2 + ", gazeX=" + gazeX2 + ", gazeZ=" + gazeZ2 + ", laserX=" + laserX2 + ", laserZ=" + laserZ2 + ", centreX=" + centreX2 + ", centreZ=" + centreZ2 + ")";
        }

        @Override
        public int hashCode() {
            int idx = Long.hashCode(this.x);
            idx = idx * 31 + Long.hashCode(this.y);
            idx = idx * 31 + Long.hashCode(this.z);
            idx = idx * 31 + Long.hashCode(this.yaw);
            idx = idx * 31 + Long.hashCode(this.gazeX);
            idx = idx * 31 + Long.hashCode(this.gazeZ);
            idx = idx * 31 + Long.hashCode(this.laserX);
            idx = idx * 31 + Long.hashCode(this.laserZ);
            idx = idx * 31 + Long.hashCode(this.centreX);
            return idx * 31 + Long.hashCode(this.centreZ);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            } else if (!(other instanceof SlayerVoidgloomLaserTracker.Key)) {
                return false;
            } else {
                SlayerVoidgloomLaserTracker.Key key = (SlayerVoidgloomLaserTracker.Key) other;
                if (this.x != key.x) {
                    return false;
                } else if (this.y != key.y) {
                    return false;
                } else if (this.z != key.z) {
                    return false;
                } else if (this.yaw != key.yaw) {
                    return false;
                } else if (this.gazeX != key.gazeX) {
                    return false;
                } else if (this.gazeZ != key.gazeZ) {
                    return false;
                } else if (this.laserX != key.laserX) {
                    return false;
                } else if (this.laserZ != key.laserZ) {
                    return false;
                } else {
                    return !(this.centreX != key.centreX) && (this.centreZ == key.centreZ);
                }
            }
        }
    }

    public static enum Stage {

        FAR(9.0, 4.5), NEAR(6.0, 3.5), CLOSE(3.0, 0.0);

        public final double amount;

        public final double secondaryAmount;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        private Stage(double amount2, double secondaryAmount2) {
            this.amount = amount2;
            this.secondaryAmount = secondaryAmount2;
        }

        public final double getAmount() {
            return this.amount;
        }

        public final double getSecondaryAmount() {
            return this.secondaryAmount;
        }

    }


    public static enum SecondaryStage {

        PRESTART(30.0), EXIT(20.0), STATION(0.0), DODGE(20.0);

        public final double amount;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

        private SecondaryStage(double amount2) {
            this.amount = amount2;
        }

        public final double getAmount() {
            return this.amount;
        }

    }

    public static final class StateSnapshot {

        public final double[] amountArray;

        public final double[] secondaryAmountArray;

        public final boolean[] enabledArray;

        public StateSnapshot(double[] amountArray2, double[] secondaryAmountArray2, boolean[] enabledArray2) {
            this.amountArray = amountArray2;
            this.secondaryAmountArray = secondaryAmountArray2;
            this.enabledArray = enabledArray2;
        }

        public final double[] getAmountArray() {
            return this.amountArray;
        }

        public final double[] getSecondaryAmountArray() {
            return this.secondaryAmountArray;
        }

        public final boolean[] getEnabledArray() {
            return this.enabledArray;
        }
    }

    public static final class BossHiddenState {

        public final double amount;

        public final double secondaryAmount;

        public final double altAmount;

        public final double fallbackAmount;

        public final boolean enabled;

        public final double extraAmount;

        public BossHiddenState(double amount2, double secondaryAmount2, double altAmount2, double fallbackAmount2, boolean enabled2) {
            this.amount = amount2;
            this.secondaryAmount = secondaryAmount2;
            this.altAmount = altAmount2;
            this.fallbackAmount = fallbackAmount2;
            this.enabled = enabled2;
            this.extraAmount = 3.0 * Math.max(0.0, 8.0 - this.secondaryAmount) + 1.5 * Math.max(0.0, 3.0 - this.altAmount) + 6.0 * (1.0 - this.fallbackAmount);
        }

        public final double getAmount() {
            return this.amount;
        }

        public final double resolveAmount(double doubleVal) {
            return Math.abs(this.amount - doubleVal) + this.extraAmount + (this.enabled ? 0.0 : 30.0);
        }

        @Override
        public String toString() {
            double value = NebulaRuntime.computeDistance(this.amount, 1);
            double value2 = NebulaRuntime.computeDistance(this.secondaryAmount, 1);
            double value3 = NebulaRuntime.computeDistance(this.altAmount, 1);
            double value4 = NebulaRuntime.computeDistance(this.fallbackAmount, 2);
            String str = this.enabled ? "" : ", boss hidden";
            double value5 = value4;
            double value6 = value3;
            double value7 = value2;
            double value8 = value;
            return "r " + value8 + ", ceiling " + value7 + ", lane " + value6 + ", open " + value5 + str;
        }
    }

    public static final class SecondaryStateSnapshot {

        public final SlayerVoidgloomLaserTracker.AltStateSnapshot entry;

        public final SlayerVoidgloomLaserTracker.BossHiddenState secondaryEntry;

        public final int count;

        public final int secondaryCount;

        public SecondaryStateSnapshot(SlayerVoidgloomLaserTracker.AltStateSnapshot entry2, SlayerVoidgloomLaserTracker.BossHiddenState secondaryEntry2, int count2, int secondaryCount2) {
            this.entry = entry2;
            this.secondaryEntry = secondaryEntry2;
            this.count = count2;
            this.secondaryCount = secondaryCount2;
        }

        public final SlayerVoidgloomLaserTracker.AltStateSnapshot getEntry() {
            return this.entry;
        }

        public final SlayerVoidgloomLaserTracker.BossHiddenState getSecondaryEntry() {
            return this.secondaryEntry;
        }

        public final int getCount() {
            return this.count;
        }

        public final int getSecondaryCount() {
            return this.secondaryCount;
        }
    }



    public static final class AltStateSnapshot {

        public final VoidgloomLandingPlanner.Candidate entry;

        public final VoidgloomLandingPlanner.StateSnapshot secondaryEntry;

        public final SlayerVoidgloomLaserTracker.BossHiddenState altEntry;

        public final String text;

        public AltStateSnapshot(VoidgloomLandingPlanner.Candidate entry2, VoidgloomLandingPlanner.StateSnapshot secondaryEntry2, SlayerVoidgloomLaserTracker.BossHiddenState altEntry2, String text2) {
            this.entry = entry2;
            this.secondaryEntry = secondaryEntry2;
            this.altEntry = altEntry2;
            this.text = text2;
        }

        public final VoidgloomLandingPlanner.Candidate getEntry() {
            return this.entry;
        }

        public final VoidgloomLandingPlanner.StateSnapshot getSecondaryEntry() {
            return this.secondaryEntry;
        }

        public final SlayerVoidgloomLaserTracker.BossHiddenState getAltEntry() {
            return this.altEntry;
        }
    }

    public static final class FallbackStateSnapshot {

        public final VoidgloomLandingPlanner.Candidate entry;

        public final double amount;

        public final int count;

        public final SlayerVoidgloomLaserTracker.BossHiddenState secondaryEntry;

        public FallbackStateSnapshot(VoidgloomLandingPlanner.Candidate entry2, double amount2, int count2, SlayerVoidgloomLaserTracker.BossHiddenState secondaryEntry2) {
            this.entry = entry2;
            this.amount = amount2;
            this.count = count2;
            this.secondaryEntry = secondaryEntry2;
        }

        public final VoidgloomLandingPlanner.Candidate getEntry() {
            return this.entry;
        }

        public final double getAmount() {
            return this.amount;
        }

        public final int getCount() {
            return this.count;
        }

        public final SlayerVoidgloomLaserTracker.BossHiddenState getSecondaryEntry() {
            return this.secondaryEntry;
        }
    }
}
