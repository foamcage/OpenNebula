package zip.nebula.client.feature.rift.bacte;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.feature.slayer.core.SlayerFootworkController;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.pathfinding.walk.WalkPathExecutor;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
public final class BacteMovementPlanner {

    public static final BacteMovementPlanner INSTANCE;

    public static final List items;

    public static final ArrayDeque pendingQueue;

    public static BacteMovementPlanner.PrimaryStateData stateValue;

    public static BacteMovementPlanner.AlternateStateData nestedState;

    public static WalkPathExecutor.Controls primaryStateValue;

    public static String lastLoggedPlanKey;

    public static final BacteMovementPlanner.Residual secondaryStateValue;


    public final WalkPathExecutor.Controls resolveTarget(BacteMoveCandidate bacteMoveCandidate) {
        long val;
        long val2;
        BacteMovementPlanner.PrimaryStateData primaryStateData;
        label72: {
            val = System.nanoTime();
            val2 = BacteTickClock.INSTANCE.getClientTickCount();
            this.processTimestamp(val2);
            this.resetState(bacteMoveCandidate, val2);
            if (stateValue != null) {
                BacteMovementPlanner.PrimaryStateData primaryStateData2 = stateValue;
                primaryStateData = INSTANCE.isState(primaryStateData2, bacteMoveCandidate) ? primaryStateData2 : null;
                if (primaryStateData != null) {
                    break label72;
                }
            }
            primaryStateData = this.resolveTarget(bacteMoveCandidate, val2, stateValue != null ? stateValue.getPrimaryTimestamp() : val2 + (long) 3 + (long) 2);
        }
        BacteMovementPlanner.PrimaryStateData primaryStateData3 = primaryStateData;
        long val3 = (val2 - primaryStateData3.getTimestamp() + 1L) * (long) 384;
        boolean flag = false;
        while (!flag && System.nanoTime() - val < 2000000L && (long) primaryStateData3.getSecondaryCount() < val3) {
            flag = this.hasState(primaryStateData3);
        }
        primaryStateData3.setSecondaryTimestamp(primaryStateData3.getSecondaryTimestamp() + (System.nanoTime() - val));
        if (flag || val2 >= primaryStateData3.getPrimaryTimestamp()) {
            this.resetState(primaryStateData3);
        }
        double value2 = (double) (System.nanoTime() - val) / 1000000.0;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        WalkPathExecutor.Controls controls = this.resolveTimestampPrimary(val2);
        WalkPathExecutor.Controls controls2 = player.onGround() && BacteMoveSimulator.INSTANCE.canControls(controls) && BacteHazardEvaluator.INSTANCE.willStepOnSlimeBlock(player.position(), player.getDeltaMovement()) ? WalkPathExecutor.Controls.copyWithDefaults(controls, 0, 0, true, false, false, false, 59, null) : controls;
        secondaryStateValue.processControls(controls2, primaryStateValue);
        primaryStateValue = controls2;
        secondaryStateValue.registerDistance(value2, val2);
        return controls2;
    }

    public final void resetState() {
        pendingQueue.clear();
        stateValue = null;
        nestedState = null;
    }

    public final void processTarget() {
        this.resetState();
        lastLoggedPlanKey = null;
        secondaryStateValue.resetState();
    }

    private BacteMovementPlanner.AlternateStateData resolveTimestamp(long longVal) {
        List list = pendingQueue;
        ListIterator listIterator = list.listIterator(list.size());
        Object obj;
        while (true) {
            if (listIterator.hasPrevious()) {
                Object item = listIterator.previous();
                BacteMovementPlanner.AlternateStateData alternateStateData = (BacteMovementPlanner.AlternateStateData) item;
                if (alternateStateData.getTimestamp() > longVal) {
                    continue;
                }
                obj = item;
                break;
            }
            obj = null;
            break;
        }
        return (BacteMovementPlanner.AlternateStateData) obj;
    }

    private void processTimestamp(long longVal) {
        Vec3 vec;
        label26: {
            BacteMovementPlanner.AlternateStateData alternateStateData = this.resolveTimestamp(longVal);
            if (alternateStateData != null) {
                BacteMoveSimulator.MoveRollout primaryNestedState = alternateStateData.getPrimaryNestedState();
                if (primaryNestedState != null) {
                    Vec3[] positionArray = primaryNestedState.getPositionArray();
                    if (positionArray != null) {
                        vec = (Vec3) ArraysKt.getOrNull(positionArray, (int) (longVal - alternateStateData.getTimestamp() - 1L));
                        break label26;
                    }
                }
            }
            vec = null;
        }
        Vec3 vec2 = vec;
        if (vec2 != null) {
            double horizDist = WorldUtils.horizontalDistance(vec2, MinecraftAccessor.getPlayer().position());
            secondaryStateValue.getEntries().add(horizDist);
        }
    }

    private void resetState(BacteMoveCandidate bacteMoveCandidate, long longVal) {
        String str = null;
        BacteMovementPlanner.AlternateStateData alternateStateData2 = this.resolveTimestamp(longVal);
        if (alternateStateData2 != null) {
            BacteMovementPlanner.AlternateStateData alternateStateData3 = alternateStateData2;
            if (alternateStateData3 != nestedState && alternateStateData3.getNestedState() == BacteMovementPlanner.Mode.CERTIFIED) {
                BacteMoveSimulator.SimulationSnapshot simulationSnapshot = new BacteMoveSimulator.SimulationSnapshot(SlayerFootworkController.COMPANION.getPosition(), longVal, CollectionsKt.emptyList(), bacteMoveCandidate.getTargetPosition());
                BacteMoveSimulator.MoveRollout moveRollout = BacteMoveSimulator.resolveMoveRollout(BacteMoveSimulator.INSTANCE, simulationSnapshot, alternateStateData3.getStill().resolveBacteMove((int) (longVal - alternateStateData3.getTimestamp())), 7, 0.0F, 8, null);
                if (moveRollout.getLabel() != null) {
                    String text;
                    String text2;
                    String text3;
                    label28: {
                        nestedState = alternateStateData3;
                        CollectionsKt.removeAll(pendingQueue, ((kotlin.jvm.functions.Function1) alternateStateData -> BacteMovementPlanner.isTimestamp(longVal, (BacteMovementPlanner.AlternateStateData) alternateStateData)));
                        stateValue = null;
                        secondaryStateValue.getEntryMap().merge("recertify", 1, ((java.util.function.BiFunction) (arg, obj) -> BacteMovementPlanner.resolveIndex(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)));
                        str = "Bacte Planner";
                        text2 = alternateStateData3.getStill().getLabel();
                        text3 = moveRollout.getLabel();
                        BacteClearance bacteClearance = moveRollout.getBacteClearance();
                        if (bacteClearance != null) {
                            BacteClearance bacteClearance2 = bacteClearance;
                            String text4 = text3;
                            String text5 = text2;
                            String text6 = "Bacte Planner";
                            String text7 = " " + bacteClearance2.getKind() + " at +" + moveRollout.getPrimaryCounter() + "t";
                            str = text6;
                            text2 = text5;
                            text3 = text4;
                            text = text7;
                            if (text7 != null) {
                                break label28;
                            }
                        }
                        text = "";
                    }
                    String text8 = text;
                    String text9 = text3;
                    String text10 = text2;
                    NebulaChatLogger.logText(str, "Plan " + text10 + " failed its recheck (" + text9 + text8 + "), replanning");
                }
            }
        }
    }

    private boolean isState(BacteMovementPlanner.PrimaryStateData primaryStateData, BacteMoveCandidate bacteMoveCandidate) {
        String str;
        if (!Objects.equals(primaryStateData.getClientClass().getLabel(), bacteMoveCandidate.getLabel())) {
            str = "goal";
        } else {
            if (primaryStateData.getCount() == BacteHazardEvaluator.INSTANCE.getHazardVersion()) {
                return true;
            }
            str = "hazards";
        }
        String text = str;
        secondaryStateValue.getEntryMap().merge(text, 1, ((java.util.function.BiFunction) (arg, obj) -> BacteMovementPlanner.resolveIndexPrimary(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)));
        return false;
    }

    private BacteMovementPlanner.PrimaryStateData resolveTarget(BacteMoveCandidate bacteMoveCandidate, long longVal, long longVal2) {
        byte sizeDp = 3;
        ArrayList list = new ArrayList(sizeDp);
        for (int i = 0; i < sizeDp; i++) {
            list.add(INSTANCE.resolveTimestampPrimary(longVal + (long) i));
        }
        List list2 = list;
        List list3 = pendingQueue;
        ListIterator listIterator = list3.listIterator(list3.size());
        Object obj;
        while (true) {
            if (listIterator.hasPrevious()) {
                Object item4 = listIterator.previous();
                BacteMovementPlanner.AlternateStateData alternateStateData = (BacteMovementPlanner.AlternateStateData) item4;
                if (alternateStateData.getTimestamp() > longVal + (long) 3) {
                    continue;
                }
                obj = item4;
                break;
            }
            obj = null;
            break;
        }
        obj = (BacteMovementPlanner.AlternateStateData) obj;
        if ((BacteMovementPlanner.AlternateStateData) obj != null) {
            BacteMovementPlanner.AlternateStateData alternateStateData2 = (BacteMovementPlanner.AlternateStateData) obj;
            obj = alternateStateData2.getStill().resolveBacteMove((int) (longVal + (long) 3 - alternateStateData2.getTimestamp()));
        } else {
            obj = null;
        }
        BacteMove bacteMove = (BacteMove) obj;
        BacteMovementPlanner.PrimaryStateData primaryStateData = new BacteMovementPlanner.PrimaryStateData(new BacteMoveSimulator.SimulationSnapshot(SlayerFootworkController.COMPANION.getPosition(), longVal, list2, bacteMoveCandidate.getTargetPosition()), bacteMoveCandidate, BacteHazardEvaluator.INSTANCE.getHazardVersion(), longVal, longVal2, bacteMove);
        List listBuilder = CollectionsKt.createListBuilder();
        List list4 = listBuilder;
        listBuilder.add(BacteMove.COMPANION.getBacteMove());
        Iterable items2 = BacteMove.COMPANION.getItems();
        for (Object item : items2) {
            Pair pair = (Pair) item;
            int idx = ((Number) pair.component1()).intValue();
            int index = ((Number) pair.component2()).intValue();
            list4.add(new BacteMove(idx, index));
        }
        items2 = BacteMove.COMPANION.getItems();
        for (Object item2 : items2) {
            Pair pair2 = (Pair) item2;
            int index2 = ((Number) pair2.component1()).intValue();
            int index3 = ((Number) pair2.component2()).intValue();
            list4.add(new BacteMove(index2, index3, 3));
        }
        list3 = CollectionsKt.build(listBuilder);
        if (bacteMove != null) {
            primaryStateData.getPendingQueue().add(bacteMove);
        }
        obj = primaryStateData.getPendingQueue();
        Iterable iterable = list3;
        ArrayDeque arrayDeque = (ArrayDeque) obj;
        Collection list5 = new ArrayList();
        for (Object item3 : iterable) {
            BacteMove bacteMove2 = (BacteMove) item3;
            if (!Objects.equals(bacteMove2, bacteMove)) {
                list5.add(item3);
            }
        }
        arrayDeque.addAll((List) list5);
        stateValue = primaryStateData;
        return primaryStateData;
    }

    private boolean hasState(BacteMovementPlanner.PrimaryStateData primaryStateData) {
        BacteMove bacteMove = (BacteMove) primaryStateData.getPendingQueue().removeFirstOrNull();
        if (bacteMove != null) {
            BacteMoveSimulator.MoveRollout moveRollout = BacteMoveSimulator.resolveMoveRollout(BacteMoveSimulator.INSTANCE, primaryStateData.getNestedState(), bacteMove, 20, 0.0F, 8, null);
            primaryStateData.setSecondaryCount(primaryStateData.getSecondaryCount() + moveRollout.getCurrentCounter());
            if (moveRollout.getLabel() != null) {
                primaryStateData.getPrimaryEntries().add(moveRollout);
            } else {
                primaryStateData.getEntries().add(new BacteMovementPlanner.StateData(moveRollout, INSTANCE.resolveTarget(primaryStateData, moveRollout), Objects.equals(bacteMove, primaryStateData.getStill())));
            }
            return false;
        } else {
            List list = this.resolveItems(primaryStateData);
            if (primaryStateData.getStateValue() == null && primaryStateData.getPrimaryCount() < Math.min(3, list.size())) {
                int primaryCount = primaryStateData.getPrimaryCount();
                primaryStateData.setPrimaryCount(primaryCount + 1);
                BacteMovementPlanner.StateData stateData = (BacteMovementPlanner.StateData) list.get(primaryCount);
                if (this.isStateAlt(primaryStateData, stateData.getNestedState())) {
                    primaryStateData.setStateValue(stateData);
                }
                return primaryStateData.getStateValue() != null;
            } else {
                return true;
            }
        }
    }

    private List resolveItems(BacteMovementPlanner.PrimaryStateData primaryStateData) {
        List items2 = primaryStateData.getItems();
        if (items2 == null) {
            Iterable entries = primaryStateData.getEntries();
            List list = CollectionsKt.sortedWith(entries, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         BacteMovementPlanner.StateData cmpStateData = (BacteMovementPlanner.StateData)_cmpA1;
         Comparable cmpComparable = cmpStateData.getStateValue().getFallbackDistance() - (cmpStateData.isEnabled() ? Math.max(0.05, 0.1 * Math.abs(cmpStateData.getStateValue().getFallbackDistance())) : 0.0);
         cmpStateData = (BacteMovementPlanner.StateData)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(
            cmpComparable2, cmpStateData.getStateValue().getFallbackDistance() - (cmpStateData.isEnabled() ? Math.max(0.05, 0.1 * Math.abs(cmpStateData.getStateValue().getFallbackDistance())) : 0.0)
         );
      }));
            primaryStateData.setItems(list);
            items2 = list;
        }
        return items2;
    }

    private boolean isStateAlt(BacteMovementPlanner.PrimaryStateData primaryStateData, BacteMoveSimulator.MoveRollout moveRollout) {
        if (!BacteMoveSimulator.INSTANCE.hasSimulationSnapshot(primaryStateData.getNestedState(), moveRollout)) {
            return false;
        } else {
            Iterable iterable = items;
            boolean flag;
            if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                flag = true;
            } else {
                for (Object item : iterable) {
                    float amount = ((Number) item).floatValue();
                    BacteMoveSimulator.MoveRollout moveRollout2 = BacteMoveSimulator.INSTANCE.resolveMoveRollout(primaryStateData.getNestedState(), moveRollout.getBacteMove(), 7, amount);
                    primaryStateData.setSecondaryCount(primaryStateData.getSecondaryCount() + moveRollout2.getCurrentCounter());
                    if (moveRollout2.getLabel() != null) {
                        return false;
                    }
                }
                flag = true;
            }
            return flag;
        }
    }

    private BacteMovementPlanner.SecondaryStateData resolveTarget(BacteMovementPlanner.PrimaryStateData primaryStateData, BacteMoveSimulator.MoveRollout moveRollout) {
        List items2 = primaryStateData.getClientClass().getItems();
        double value2 = 1.0;
        double value3 = 0.0;
        double value4 = 0.0;
        double value5 = 0.0;
        double value6 = 0.0;
        for (int i = 0; i < 20; i++) {
            Vec3 vec = moveRollout.getPositionArray()[i];
            Vec3 vec2 = new Vec3(vec.x, moveRollout.getFactorArray()[i], vec.z);
            Iterable iterable = items2;
            double value7 = 0.0;
            for (Object item : iterable) {
                BacteSafetyScorer bacteSafetyScorer = (BacteSafetyScorer) item;
                double value8 = bacteSafetyScorer.resolveSafetyScorer(bacteSafetyScorer.resolvePosition(vec2));
                value7 += value8;
            }
            value6 = value7;
            double value9 = Math.max(0.0, 1.0 - moveRollout.getActiveFactorArray()[i]);
            value4 += value2 * value7;
            value5 += value2 * value9 * value9;
            value3 += value2;
            value2 *= 0.97;
        }
        PlayerPhysicsSimulator simPlayerStateAlt = moveRollout.getSimPlayerStateAlt();
        double value10;
        if (simPlayerStateAlt.isEnabled()) {
            value10 = simPlayerStateAlt.getDistanceAlternate();
        } else {
            Vec3 positionAlt = simPlayerStateAlt.getPositionAlt();
            value10 = positionAlt != null ? positionAlt.y : simPlayerStateAlt.getDistanceAlternate();
        }
        double value11 = value10;
        return new BacteMovementPlanner.SecondaryStateData(1.0 * (value4 + 10.0 * value6) / (value3 + 10.0), 4.0 * value5 / value3, 0.15 * moveRollout.getThreshold() / 6.050000000000001 + 0.1 * (double) moveRollout.getActiveCounter() + 0.08 * moveRollout.getActiveThreshold() / (double) 20, 1.0 * BacteFloorClearanceCache.INSTANCE.resolveClearanceCache(simPlayerStateAlt.getDistanceSecondary(), simPlayerStateAlt.getDistanceInternal(), value11));
    }

    private void resetState(BacteMovementPlanner.PrimaryStateData primaryStateData) {
        BacteMovementPlanner.Mode mode = null;
        BacteMovementPlanner.SecondaryStateData secondaryStateData = null;
        BacteSafetyScorer bacteSafetyScorer = null;
        BacteMovementPlanner.AlternateStateData alternateStateData = null;
        BacteMovementPlanner.StateData stateValue2 = primaryStateData.getStateValue();
        BacteMovementPlanner.StateData stateData = (BacteMovementPlanner.StateData) CollectionsKt.firstOrNull(this.resolveItems(primaryStateData));
        Iterable primaryEntries = primaryStateData.getPrimaryEntries();
        Collection list = new ArrayList();
        for (Object item : primaryEntries) {
            BacteMoveSimulator.MoveRollout moveRollout = (BacteMoveSimulator.MoveRollout) item;
            if (Objects.equals(moveRollout.getLabel(), "hazard")) {
                list.add(item);
            }
        }
        BacteMoveSimulator.MoveRollout moveRollout2;
        Double value2;
        PlayerPhysicsSimulator playerPhysicsSimulator;
        label80: {
            Iterable iterable = (List) list;
            Comparator jumpCostComparator = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         BacteMoveSimulator.MoveRollout cmpMoveRollout = (BacteMoveSimulator.MoveRollout)_cmpA2;
         Comparable cmpSecondaryCounter = cmpMoveRollout.getSecondaryCounter();
         cmpMoveRollout = (BacteMoveSimulator.MoveRollout)_cmpB2;
         Comparable cmpComparable = cmpSecondaryCounter;
         return ComparisonsKt.compareValues(cmpComparable, cmpMoveRollout.getSecondaryCounter());
      });
            Comparator primaryEntryComparator = ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
            int cmpIdx = (jumpCostComparator).compare(_cmpA3, _cmpB3);
            int cmpIdx2;
            if (cmpIdx != 0) {
                cmpIdx2 = cmpIdx;
            } else {
                BacteMoveSimulator.MoveRollout cmpMoveRollout2 = (BacteMoveSimulator.MoveRollout) _cmpB3;
                Comparable cmpPrimaryCounter = cmpMoveRollout2.getPrimaryCounter();
                cmpMoveRollout2 = (BacteMoveSimulator.MoveRollout) _cmpA3;
                Comparable cmpComparable2 = cmpPrimaryCounter;
                cmpIdx2 = ComparisonsKt.compareValues(cmpComparable2, cmpMoveRollout2.getPrimaryCounter());
            }
            return cmpIdx2;
        });
            Comparator entryComparator = ((java.util.Comparator) (_cmpA4, _cmpB4) -> {
            int cmpIdx3 = (primaryEntryComparator).compare(_cmpA4, _cmpB4);
            int cmpIdx22;
            if (cmpIdx3 != 0) {
                cmpIdx22 = cmpIdx3;
            } else {
                BacteMoveSimulator.MoveRollout cmpMoveRollout3 = (BacteMoveSimulator.MoveRollout) _cmpA4;
                Comparable cmpHazardPenaltyWeight = BacteHazardEvaluator.INSTANCE.getHazardPenaltyWeight(cmpMoveRollout3.getBacteClearance().getKind());
                cmpMoveRollout3 = (BacteMoveSimulator.MoveRollout) _cmpB4;
                Comparable cmpComparable3 = cmpHazardPenaltyWeight;
                cmpIdx22 = ComparisonsKt.compareValues(cmpComparable3, BacteHazardEvaluator.INSTANCE.getHazardPenaltyWeight(cmpMoveRollout3.getBacteClearance().getKind()));
            }
            return cmpIdx22;
        });
            BacteMoveSimulator.MoveRollout moveRollout3 = (BacteMoveSimulator.MoveRollout) CollectionsKt.firstOrNull(CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA5, _cmpB5) -> {
            int cmpIdx4 = (entryComparator).compare(_cmpA5, _cmpB5);
            int cmpIdx23;
            if (cmpIdx4 != 0) {
                cmpIdx23 = cmpIdx4;
            } else {
                BacteMoveSimulator.MoveRollout cmpMoveRollout4 = (BacteMoveSimulator.MoveRollout) _cmpA5;
                BacteMove cmpStill = (primaryStateData).getStill();
                boolean cmpFlag2;
                if (cmpStill == null) {
                    cmpFlag2 = false;
                } else {
                    BacteMove cmpBacteMove = cmpStill;
                    cmpFlag2 = cmpBacteMove.getForward() == cmpMoveRollout4.getBacteMove().getForward() && cmpBacteMove.getStrafe() == cmpMoveRollout4.getBacteMove().getStrafe();
                }
                Comparable cmpComparable4 = cmpFlag2 ? 0 : 1;
                cmpMoveRollout4 = (BacteMoveSimulator.MoveRollout) _cmpB5;
                Comparable cmpComparable22 = cmpComparable4;
                BacteMove cmpStill2 = (primaryStateData).getStill();
                if (cmpStill2 == null) {
                    cmpFlag2 = false;
                } else {
                    BacteMove cmpBacteMove2 = cmpStill2;
                    cmpFlag2 = cmpBacteMove2.getForward() == cmpMoveRollout4.getBacteMove().getForward() && cmpBacteMove2.getStrafe() == cmpMoveRollout4.getBacteMove().getStrafe();
                }
                cmpIdx23 = ComparisonsKt.compareValues(cmpComparable22, cmpFlag2 ? 0 : 1);
            }
            return cmpIdx23;
        })));
            Triple triple = stateValue2 != null ? new Triple(BacteMovementPlanner.Mode.CERTIFIED, stateValue2.getNestedState(), stateValue2.getStateValue()) : (stateData != null ? new Triple(BacteMovementPlanner.Mode.UNCERTIFIED, stateData.getNestedState(), stateData.getStateValue()) : (moveRollout3 != null ? new Triple(BacteMovementPlanner.Mode.EMERGENCY, moveRollout3, null) : new Triple(BacteMovementPlanner.Mode.STUCK, null, null)));
            mode = (BacteMovementPlanner.Mode) triple.component1();
            moveRollout2 = (BacteMoveSimulator.MoveRollout) triple.component2();
            secondaryStateData = (BacteMovementPlanner.SecondaryStateData) triple.component3();
            bacteSafetyScorer = (BacteSafetyScorer) CollectionsKt.firstOrNull(primaryStateData.getClientClass().getItems());
            PlayerPhysicsSimulator simPlayerState = primaryStateData.getNestedState().getSimPlayerState();
            value2 = bacteSafetyScorer != null ? bacteSafetyScorer.resolvePosition(simPlayerState.getPosition().add(0.0, (double) simPlayerState.getFactor(), 0.0)) : null;
            if (moveRollout2 != null) {
                BacteMoveSimulator.MoveRollout moveRollout4 = moveRollout2.getLabel() == null ? moveRollout2 : null;
                if (moveRollout4 != null) {
                    playerPhysicsSimulator = moveRollout4.getSimPlayerStateAlt();
                    break label80;
                }
            }
            playerPhysicsSimulator = null;
        }
        PlayerPhysicsSimulator playerPhysicsSimulator2 = playerPhysicsSimulator;
        Double value3;
        if (playerPhysicsSimulator2 != null) {
            value3 = bacteSafetyScorer != null ? bacteSafetyScorer.resolvePosition(playerPhysicsSimulator2.getPosition().add(0.0, (double) playerPhysicsSimulator2.getFactor(), 0.0)) : null;
        } else {
            value3 = null;
        }
        Double value4;
        BacteMove bacteMove;
        label73: {
            value4 = value3;
            if (moveRollout2 != null) {
                bacteMove = moveRollout2.getBacteMove();
                if (bacteMove != null) {
                    break label73;
                }
            }
            bacteMove = BacteMove.COMPANION.getBacteMove();
        }
        alternateStateData = new BacteMovementPlanner.AlternateStateData(bacteMove, mode, primaryStateData.getTimestamp() + (long) 3, moveRollout2, secondaryStateData, value2, value4);
        BacteMovementPlanner.AlternateStateData alternateStateData2 = alternateStateData;
        pendingQueue.addLast(alternateStateData2);
        while (pendingQueue.size() > 2 && ((BacteMovementPlanner.AlternateStateData) pendingQueue.get(1)).getTimestamp() <= BacteTickClock.INSTANCE.getClientTickCount()) {
            pendingQueue.removeFirst();
        }
        stateValue = null;
        secondaryStateValue.processTarget(primaryStateData, alternateStateData2);
        this.processTarget(primaryStateData, alternateStateData2);
    }

    private WalkPathExecutor.Controls resolveTimestampPrimary(long longVal) {
        List list = pendingQueue;
        ListIterator listIterator = list.listIterator(list.size());
        Object obj;
        while (true) {
            if (listIterator.hasPrevious()) {
                Object item = listIterator.previous();
                BacteMovementPlanner.AlternateStateData alternateStateData = (BacteMovementPlanner.AlternateStateData) item;
                if (alternateStateData.getTimestamp() > longVal) {
                    continue;
                }
                obj = item;
                break;
            }
            obj = null;
            break;
        }
        obj = (BacteMovementPlanner.AlternateStateData) obj;
        if ((BacteMovementPlanner.AlternateStateData) obj == null) {
            return new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        } else {
            BacteMovementPlanner.AlternateStateData alternateStateData2 = (BacteMovementPlanner.AlternateStateData) obj;
            int idx = (int) (longVal - alternateStateData2.getTimestamp());
            return idx >= 20 ? new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null) : alternateStateData2.getStill().resolveComponent(idx);
        }
    }

    private void processTarget(BacteMovementPlanner.PrimaryStateData primaryStateData, BacteMovementPlanner.AlternateStateData alternateStateData) {
        double value2 = 0.0;
        String str = alternateStateData.getStill().getLabel() + " " + alternateStateData.getNestedState();
        if (!Objects.equals(str, lastLoggedPlanKey)) {
            BacteMoveSimulator.MoveRollout moveRollout;
            String text;
            label111: {
                lastLoggedPlanKey = str;
                moveRollout = alternateStateData.getPrimaryNestedState();
                Double value = alternateStateData.getValue();
                if (value != null) {
                    String text2;
                    label108: {
                        double value3 = value.doubleValue();
                        value2 = NebulaRuntime.computeDistance(value3, 1);
                        Double primaryValue = alternateStateData.getPrimaryValue();
                        if (primaryValue != null) {
                            double value4 = primaryValue.doubleValue();
                            double value5 = value2;
                            String text3 = " -> " + NebulaRuntime.computeDistance(value4, 1);
                            value2 = value5;
                            text2 = text3;
                            if (text3 != null) {
                                break label108;
                            }
                        }
                        text2 = "";
                    }
                    String text4 = text2;
                    double value6 = value2;
                    text = " d " + value6 + text4;
                    if (" d " + value6 + text4 != null) {
                        break label111;
                    }
                }
                text = "";
            }
            String text5;
            label101: {
                text5 = text;
                if (moveRollout != null) {
                    Double currentThreshold = moveRollout.getCurrentThreshold();
                    double value7 = currentThreshold.doubleValue();
                    Double value8 = Math.abs(value7) <= Double.MAX_VALUE ? currentThreshold : null;
                    if (value8 != null) {
                        double value9 = value8.doubleValue();
                        text = " clear " + NebulaRuntime.computeDistance(value9, 2);
                        if (text != null) {
                            break label101;
                        }
                    }
                }
                text = "";
            }
            String text6;
            label94: {
                text6 = text;
                if (moveRollout != null) {
                    BacteClearance bacteClearance = moveRollout.getBacteClearance();
                    if (bacteClearance != null) {
                        BacteClearance bacteClearance2 = alternateStateData.getNestedState() == BacteMovementPlanner.Mode.EMERGENCY || moveRollout.getPrimaryCounter() > 10 ? bacteClearance : null;
                        if (bacteClearance2 != null) {
                            BacteHazardEvaluator.HazardType kind = bacteClearance2.getKind();
                            String text7 = alternateStateData.getNestedState() == BacteMovementPlanner.Mode.EMERGENCY ? " for " + moveRollout.getSecondaryCounter() + "t" : "";
                            int primaryCounter = moveRollout.getPrimaryCounter();
                            BacteHazardEvaluator.HazardType hazardType = kind;
                            String text8 = " " + hazardType + " at +" + primaryCounter + "t" + text7;
                            if (text8 != null) {
                                text = text8;
                                break label94;
                            }
                        }
                    }
                }
                text = "";
            }
            String text9;
            label80: {
                text9 = text;
                BacteMovementPlanner.SecondaryStateData stateValue2 = alternateStateData.getStateValue();
                if (stateValue2 != null) {
                    BacteMovementPlanner.SecondaryStateData secondaryStateData = stateValue2;
                    double value10 = NebulaRuntime.computeDistance(secondaryStateData.getDistance(), 2);
                    double value11 = NebulaRuntime.computeDistance(secondaryStateData.getPrimaryDistance(), 2);
                    double value12 = NebulaRuntime.computeDistance(secondaryStateData.getAlternateDistance(), 2);
                    double value13 = NebulaRuntime.computeDistance(secondaryStateData.getSecondaryDistance(), 2);
                    double value14 = value11;
                    double value15 = value10;
                    text = " (band " + value15 + " hazard " + value14 + " effort " + value13 + " terrain " + value12 + ")";
                    if (" (band " + value15 + " hazard " + value14 + " effort " + value13 + " terrain " + value12 + ")" != null) {
                        break label80;
                    }
                }
                text = "";
            }
            String text10 = text;
            Iterable primaryEntries = primaryStateData.getPrimaryEntries();
            String formatted = KotlinStringUtils.joinToString(GroupingKt.eachCount(new BacteMovementPlanner.Holder(primaryEntries)).entrySet(), ", ", ((kotlin.jvm.functions.Function1) entry -> BacteMovementPlanner.getCharSequence((java.util.Map.Entry) entry)));
            int count = primaryStateData.getEntries().size();
            int count2 = primaryStateData.getPrimaryEntries().size();
            String text11 = formatted.length() == 0 ? "" : " (" + formatted + ")";
            int secondaryCount = primaryStateData.getSecondaryCount();
            long val = BacteTickClock.INSTANCE.getClientTickCount() - primaryStateData.getTimestamp() + 1L;
            double value16 = NebulaRuntime.computeDistance((double) primaryStateData.getSecondaryTimestamp() / 1000000.0, 1);
            long val2 = val;
            int idx = secondaryCount;
            String text12 = text11;
            int index = count2;
            int index2 = count;
            NebulaChatLogger.logText("Bacte Planner", "Plan " + str + text5 + text6 + text9 + text10 + ", " + index2 + " ok, " + index + " rejected" + text12 + ", " + idx + " sims over " + val2 + "t, " + value16 + " ms");
        }
    }

    public static final boolean isTimestamp(long longVal, BacteMovementPlanner.AlternateStateData alternateStateData) {
        return alternateStateData.getTimestamp() > longVal;
    }

    public static final Integer resolveIndex(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final Integer resolveIndexPrimary(Function2 block, Object obj, Object obj2) {
        return (Integer) block.invoke(obj, obj2);
    }

    public static final CharSequence getCharSequence(Entry entry) {
        return entry.getKey() + " " + entry.getValue();
    }

    static {
        INSTANCE = new BacteMovementPlanner();
        Float[] floatVals = new Float[] { 7.0F, -7.0F };
        items = CollectionsKt.listOf(floatVals);
        pendingQueue = new ArrayDeque();
        primaryStateValue = new WalkPathExecutor.Controls(0, 0, false, false, false, false, 63, null);
        secondaryStateValue = new BacteMovementPlanner.Residual();
    }





    public static final class StateData {

        public final BacteMoveSimulator.MoveRollout nestedState;

        public final BacteMovementPlanner.SecondaryStateData stateValue;

        public final boolean enabled;

        public StateData(BacteMoveSimulator.MoveRollout nestedState2, BacteMovementPlanner.SecondaryStateData stateValue2, boolean enabled2) {
            this.nestedState = nestedState2;
            this.stateValue = stateValue2;
            this.enabled = enabled2;
        }

        public final BacteMoveSimulator.MoveRollout getNestedState() {
            return this.nestedState;
        }

        public final BacteMovementPlanner.SecondaryStateData getStateValue() {
            return this.stateValue;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }
    }

    public static final class Residual {

        public final HashMap entryMap = new HashMap();

        public final ArrayList entries = new ArrayList();

        public int count;

        public final ArrayList primaryEntries = new ArrayList();

        public final HashMap primaryEntryMap = new HashMap();

        public final HashMap secondaryEntryMap = new HashMap();

        public long timestamp;

        public long primaryTimestamp;

        public long secondaryTimestamp = -1L;

        public final HashMap getEntryMap() {
            return this.entryMap;
        }

        public final ArrayList getEntries() {
            return this.entries;
        }

        public final void registerDistance(double doubleVal, long longVal) {
            if (this.secondaryTimestamp < 0L) {
                this.secondaryTimestamp = longVal;
            }
            this.primaryEntries.add(doubleVal);
            if (longVal - this.secondaryTimestamp >= 200L) {
                List list;
                int idx;
                String str;
                label36: {
                    list = CollectionsKt.sorted(this.primaryEntries);
                    idx = CollectionsKt.sumOfInt(this.primaryEntryMap.values());
                    List list2 = CollectionsKt.sorted(this.entries);
                    List list3 = !list2.isEmpty() ? list2 : null;
                    if (list3 != null) {
                        List list4 = list3;
                        double value2 = NebulaRuntime.computeDistance(((Number) list4.get(list4.size() / 2)).doubleValue(), 2);
                        double value3 = NebulaRuntime.computeDistance(((Number) list4.get(list4.size() * 95 / 100)).doubleValue(), 2);
                        double value4 = NebulaRuntime.computeDistance(((Number) CollectionsKt.last(list4)).doubleValue(), 2);
                        double value5 = value3;
                        double value6 = value2;
                        str = " residual p50 " + value6 + " p95 " + value5 + " max " + value4 + ",";
                        if (" residual p50 " + value6 + " p95 " + value5 + " max " + value4 + "," != null) {
                            break label36;
                        }
                    }
                    str = "";
                }
                String text = str;
                int count2 = this.primaryEntries.size();
                double value7 = NebulaRuntime.computeDistance(((Number) list.get(list.size() / 2)).doubleValue(), 2);
                double value8 = NebulaRuntime.computeDistance(((Number) list.get(list.size() * 95 / 100)).doubleValue(), 2);
                double value9 = NebulaRuntime.computeDistance(((Number) CollectionsKt.last(list)).doubleValue(), 2);
                double value10 = this.timestamp > 0L ? NebulaRuntime.computeDistance((double) this.primaryTimestamp / 1000.0 / (double) this.timestamp, 1) : 0.0;
                double value11 = NebulaRuntime.computeDistance((double) this.count * 20.0 / (double) this.primaryEntries.size(), 2);
                HashMap secondaryEntryMap2 = this.secondaryEntryMap;
                HashMap entryMap2 = this.entryMap;
                HashMap primaryEntryMap2 = this.primaryEntryMap;
                double value12 = value11;
                double value13 = value10;
                double value14 = value9;
                double value15 = value8;
                double value16 = value7;
                int index = count2;
                NebulaChatLogger.logText("Bacte Planner", "Planner summary: " + idx + " decisions over " + index + "t, cpu/tick p50 " + value16 + " p95 " + value15 + " max " + value14 + " ms, " + value13 + " us/sim," + text + " keys " + value12 + "/s, outcomes " + primaryEntryMap2 + ", restarts " + entryMap2 + ", rejects " + secondaryEntryMap2);
                this.resetState();
            }
        }

        public final void processControls(WalkPathExecutor.Controls controls, WalkPathExecutor.Controls controls2) {
            if (controls.getForward() != controls2.getForward() || controls.getStrafe() != controls2.getStrafe()) {
                int idx = this.count++;
            }
        }

        public final void processTarget(BacteMovementPlanner.PrimaryStateData primaryStateData, BacteMovementPlanner.AlternateStateData alternateStateData) {
            this.primaryEntryMap.merge(alternateStateData.getNestedState(), 1, ((java.util.function.BiFunction) (arg, obj) -> BacteMovementPlanner.Residual.resolveIndex(((kotlin.jvm.functions.Function2) (objVal, obj2Val) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2Val))), arg, obj)));
            Iterable primaryEntries2 = primaryStateData.getPrimaryEntries();
            for (Object item : primaryEntries2) {
                BacteMoveSimulator.MoveRollout moveRollout = (BacteMoveSimulator.MoveRollout) item;
                this.secondaryEntryMap.merge(moveRollout.getLabel(), 1, ((java.util.function.BiFunction) (arg, obj2) -> BacteMovementPlanner.Residual.resolveIndexPrimary(((kotlin.jvm.functions.Function2) (objVal, obj2Val) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2Val))), arg, obj2)));
            }
            this.timestamp = this.timestamp + (long) primaryStateData.getSecondaryCount();
            this.primaryTimestamp = this.primaryTimestamp + primaryStateData.getSecondaryTimestamp();
        }

        public final void resetState() {
            this.entryMap.clear();
            this.entries.clear();
            this.count = 0;
            this.primaryEntries.clear();
            this.primaryEntryMap.clear();
            this.secondaryEntryMap.clear();
            this.timestamp = 0L;
            this.primaryTimestamp = 0L;
            this.secondaryTimestamp = -1L;
        }

        public static final Integer resolveIndex(Function2 block, Object obj, Object obj2) {
            return (Integer) block.invoke(obj, obj2);
        }

        public static final Integer resolveIndexPrimary(Function2 block, Object obj, Object obj2) {
            return (Integer) block.invoke(obj, obj2);
        }


    }

    public static final class PrimaryStateData {

        public final BacteMoveSimulator.SimulationSnapshot nestedState;

        public final BacteMoveCandidate clientClass;

        public final int count;

        public final long timestamp;

        public final long primaryTimestamp;

        public final BacteMove still;

        public final ArrayDeque pendingQueue;

        public final ArrayList entries;

        public final ArrayList primaryEntries;

        public List items;

        public int primaryCount;

        public BacteMovementPlanner.StateData stateValue;

        public int secondaryCount;

        public long secondaryTimestamp;

        public PrimaryStateData(BacteMoveSimulator.SimulationSnapshot nestedState2, BacteMoveCandidate clientClass2, int count2, long timestamp2, long primaryTimestamp2, BacteMove still2) {
            this.nestedState = nestedState2;
            this.clientClass = clientClass2;
            this.count = count2;
            this.timestamp = timestamp2;
            this.primaryTimestamp = primaryTimestamp2;
            this.still = still2;
            this.pendingQueue = new ArrayDeque();
            this.entries = new ArrayList();
            this.primaryEntries = new ArrayList();
        }

        public final BacteMoveSimulator.SimulationSnapshot getNestedState() {
            return this.nestedState;
        }

        public final BacteMoveCandidate getClientClass() {
            return this.clientClass;
        }

        public final int getCount() {
            return this.count;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final long getPrimaryTimestamp() {
            return this.primaryTimestamp;
        }

        public final BacteMove getStill() {
            return this.still;
        }

        public final ArrayDeque getPendingQueue() {
            return this.pendingQueue;
        }

        public final ArrayList getEntries() {
            return this.entries;
        }

        public final ArrayList getPrimaryEntries() {
            return this.primaryEntries;
        }

        public final List getItems() {
            return this.items;
        }

        public final void setItems(List items2) {
            this.items = items2;
        }

        public final int getPrimaryCount() {
            return this.primaryCount;
        }

        public final void setPrimaryCount(int primaryCount2) {
            this.primaryCount = primaryCount2;
        }

        public final BacteMovementPlanner.StateData getStateValue() {
            return this.stateValue;
        }

        public final void setStateValue(BacteMovementPlanner.StateData stateValue2) {
            this.stateValue = stateValue2;
        }

        public final int getSecondaryCount() {
            return this.secondaryCount;
        }

        public final void setSecondaryCount(int secondaryCount2) {
            this.secondaryCount = secondaryCount2;
        }

        public final long getSecondaryTimestamp() {
            return this.secondaryTimestamp;
        }

        public final void setSecondaryTimestamp(long secondaryTimestamp2) {
            this.secondaryTimestamp = secondaryTimestamp2;
        }
    }

    public static final class SecondaryStateData {

        public final double distance;

        public final double primaryDistance;

        public final double secondaryDistance;

        public final double alternateDistance;

        public final double fallbackDistance;

        public SecondaryStateData(double distance2, double primaryDistance2, double secondaryDistance2, double alternateDistance2) {
            this.distance = distance2;
            this.primaryDistance = primaryDistance2;
            this.secondaryDistance = secondaryDistance2;
            this.alternateDistance = alternateDistance2;
            this.fallbackDistance = this.distance + this.primaryDistance + this.secondaryDistance + this.alternateDistance;
        }

        public final double getDistance() {
            return this.distance;
        }

        public final double getPrimaryDistance() {
            return this.primaryDistance;
        }

        public final double getSecondaryDistance() {
            return this.secondaryDistance;
        }

        public final double getAlternateDistance() {
            return this.alternateDistance;
        }

        public final double getFallbackDistance() {
            return this.fallbackDistance;
        }
    }


    public static final class AlternateStateData {

        public final BacteMove still;

        public final BacteMovementPlanner.Mode nestedState;

        public final long timestamp;

        public final BacteMoveSimulator.MoveRollout primaryNestedState;

        public final BacteMovementPlanner.SecondaryStateData stateValue;

        public final Double value;

        public final Double primaryValue;

        public AlternateStateData(BacteMove still2, BacteMovementPlanner.Mode nestedState2, long timestamp2, BacteMoveSimulator.MoveRollout primaryNestedState2, BacteMovementPlanner.SecondaryStateData stateValue2, Double value2, Double primaryValue2) {
            this.still = still2;
            this.nestedState = nestedState2;
            this.timestamp = timestamp2;
            this.primaryNestedState = primaryNestedState2;
            this.stateValue = stateValue2;
            this.value = value2;
            this.primaryValue = primaryValue2;
        }

        public final BacteMove getStill() {
            return this.still;
        }

        public final BacteMovementPlanner.Mode getNestedState() {
            return this.nestedState;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final BacteMoveSimulator.MoveRollout getPrimaryNestedState() {
            return this.primaryNestedState;
        }

        public final BacteMovementPlanner.SecondaryStateData getStateValue() {
            return this.stateValue;
        }

        public final Double getValue() {
            return this.value;
        }

        public final Double getPrimaryValue() {
            return this.primaryValue;
        }
    }


    public static final class Holder implements Grouping {

        public final Iterable iterable;

        public Holder(Iterable iterable2) {
            this.iterable = iterable2;
        }

        @Override
        public Iterator sourceIterator() {
            return this.iterable.iterator();
        }

        @Override
        public Object keyOf(Object obj) {
            BacteMoveSimulator.MoveRollout moveRollout = (BacteMoveSimulator.MoveRollout) obj;
            return moveRollout.getLabel();
        }
    }

    public static enum Mode {

        CERTIFIED, UNCERTIFIED, EMERGENCY, STUCK;

        public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

    }



}
