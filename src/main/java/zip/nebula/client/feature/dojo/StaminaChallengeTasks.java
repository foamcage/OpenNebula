package zip.nebula.client.feature.dojo;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.DojoModule;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;

/** Extracted helper routines for {@link StaminaChallengeFeature}. */
final class StaminaChallengeTasks {
    private StaminaChallengeTasks() {}

    static void applyPlayer(StaminaChallengeFeature self, LocalPlayer player, StaminaChallengeFeature.Pass pass, Pair pair) {
        boolean flag = false;
        StaminaChallengeFeature.Launch launch2 = null;
        String str = null;
        DataHolderFallback wall = pass.getWall();
        StaminaChallengeFeature.Opening opening = pass.getOpening();
        if (opening != null) {
            StaminaChallengeFeature.Opening opening2 = opening;
            int idx = self.computeCount(wall);
            double value = self.resolveDistanceForPlayer(player, wall.getOption());
            Pair pair2 = self.resolvePairForPlayer(player, pair);
            if (StaminaChallengeFeature.enabledExtra && StaminaChallengeFeature.countPrimary != wall.getCount()) {
                StaminaChallengeFeature.enabledExtra = false;
                StaminaChallengeFeature.launch = null;
            }
            if (StaminaChallengeFeature.enabledExtra || !(Math.abs(pass.getDistance() - value) > 1.2) || !self.canHandlePlayerExtra(player, ((Number) pair2.getFirst()).doubleValue(), ((Number) pair2.getSecond()).doubleValue())) {
                if (self.canHandlePlayer(player, self.resolveRotationForPlayer(player, pass, idx, opening2))) {
                    boolean matched = Math.abs(pass.getDistance() - value) <= 0.15 && Math.abs(self.resolveDistanceForPlayerPrimary(player, wall.getOption())) <= 0.03 && !player.isCrouching();
                    StaminaChallengeFeature.DataHolder dataHolder = (matched || StaminaChallengeFeature.enabledExtra) && player.onGround() ? self.resolveDataHolderForPlayer(player, pass, opening2) : null;
                    if (StaminaChallengeFeature.countFallback != wall.getCount()) {
                        StaminaChallengeFeature.countFallback = wall.getCount();
                        StaminaChallengeFeature.countSecondary = 0;
                    }
                    Iterable iterable = StaminaChallengeFeature.entries;
                    boolean matched2;
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        matched2 = false;
                    } else {
                        Iterator it = iterable.iterator();
                        matched2 = false;
                        while (it.hasNext()) {
                            label258: {
                                Object obj = it.next();
                                DataHolderFallback dataHolderFallback = (DataHolderFallback) obj;
                                if (dataHolderFallback.getOption() == wall.getOption() && !dataHolderFallback.isEnabledPrimary() && StaminaChallengeFeature.INSTANCE.computeCount(dataHolderFallback) == -idx) {
                                    StaminaChallengeFeature.Window window = StaminaChallengeFeature.INSTANCE.resolveWindowForPlayer(player, dataHolderFallback);
                                    boolean matched3;
                                    if (window != null) {
                                        StaminaChallengeFeature.Window window2 = window;
                                        matched3 = window2.getEnter() <= pass.getWindow().getLeave() + (long) 20;
                                    } else {
                                        matched3 = false;
                                    }
                                    if (matched3) {
                                        flag = true;
                                        break label258;
                                    }
                                }
                                flag = false;
                            }
                            if (flag) {
                                matched2 = true;
                                break;
                            }
                        }
                    }
                    boolean matched4;
                    label292: {
                        matched4 = matched2;
                        boolean matched5 = dataHolder != null && (dataHolder.getCount() < StaminaChallengeFeature.countSecondary || matched4);
                        if (dataHolder != null) {
                            launch2 = dataHolder.getLaunch();
                            if (launch2 != null) {
                                break label292;
                            }
                        }
                        if (dataHolder != null) {
                            StaminaChallengeFeature.Launch launchPrimary = dataHolder.getLaunchPrimary();
                            if (launchPrimary != null) {
                                StaminaChallengeFeature.Launch launch3 = launchPrimary;
                                launch2 = matched5 || StaminaChallengeFeature.enabledExtra ? launch3 : null;
                                break label292;
                            }
                        }
                        launch2 = null;
                    }
                    StaminaChallengeFeature.Launch launch4 = launch2;
                    StaminaChallengeFeature.countSecondary = dataHolder != null ? dataHolder.getCount() : 0;
                    if (launch4 == null && !wall.isEnabledSecondary() && pass.getWindow().getEnter() - StaminaChallengeFeature.timestamp <= 15L) {
                        label218: {
                            wall.setEnabledSecondary(true);
                            if (dataHolder != null) {
                                str = dataHolder.getCount() + " passed only just, " + dataHolder.getLookupMap();
                                if (str != null) {
                                    break label218;
                                }
                            }
                            str = "not settled: " + self.resolveLabelForDistance(pass.getDistance() - value) + " off the hole, crouching " + player.isCrouching();
                        }
                        String text = str;
                        int count2 = wall.getCount();
                        long val = StaminaChallengeFeature.timestamp;
                        long val2 = pass.getWindow().getEnter() - StaminaChallengeFeature.timestamp;
                        long val3 = val;
                        int index = count2;
                        NebulaChatLogger.logText("Dojo Stamina", "No launch at wall " + index + " on tick " + val3 + ", " + val2 + " ticks before it covers the player: " + text);
                    }
                    if (launch4 != null) {
                        if (StaminaChallengeFeature.countExtra != wall.getCount()) {
                            StaminaChallengeFeature.countExtra = wall.getCount();
                            int count3 = wall.getCount();
                            long val4 = StaminaChallengeFeature.timestamp;
                            int runUp = launch4.getRunUp();
                            String text2 = launch4.isCrouch() ? " crouched" : "";
                            int ticks = launch4.getTicks();
                            String text3 = launch4 == (dataHolder != null ? dataHolder.getLaunch() : null) ? "" : ", only just";
                            String text4 = matched4 ? ", squeezed" : "";
                            int bottom = opening2.getBottom();
                            int top = opening2.getTop();
                            int index2 = MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistance());
                            int index3 = MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistancePrimary());
                            int index4 = top;
                            int index5 = bottom;
                            String text5 = text4;
                            String text6 = text3;
                            int index6 = ticks;
                            String text7 = text2;
                            int index7 = runUp;
                            long val5 = val4;
                            int index8 = count3;
                            NebulaChatLogger.logText("Dojo Stamina", "Running at wall " + index8 + " on tick " + val5 + ": " + index7 + " ticks on the ground, then the jump" + text7 + ", past in " + index6 + text6 + text5 + ", opening rows " + index5 + ".." + index4 + ", " + index3 + " ms \u00b1 " + index2);
                        }
                        StaminaChallengeFeature.launch = launch4;
                        StaminaChallengeFeature.timestampSecondary = StaminaChallengeFeature.timestamp;
                        StaminaChallengeFeature.countPrimary = wall.getCount();
                        self.applyDataHolderFallback(wall, idx, launch4.getRunUp() == 0, launch4.isCrouch());
                    } else if (StaminaChallengeFeature.enabledExtra) {
                        StaminaChallengeFeature.Launch launch5 = StaminaChallengeFeature.launch;
                        int index9 = (launch5 != null ? launch5.getRunUp() : 0) - (int) (StaminaChallengeFeature.timestamp - StaminaChallengeFeature.timestampSecondary);
                        if (index9 <= 0) {
                            int count4 = wall.getCount();
                            long val6 = StaminaChallengeFeature.timestampSecondary;
                            long val7 = StaminaChallengeFeature.timestamp;
                            int index10 = count4;
                            NebulaChatLogger.logText("Dojo Stamina", "No launch passes at wall " + index10 + " on tick " + val7 + ", jumping as planned on tick " + val6);
                        }
                        self.applyDataHolderFallback(wall, idx, index9 <= 0, ((launch5 != null) && (launch5.isCrouch())));
                    } else {
                        self.applyPlayer(player, ((Number) pair2.getFirst()).doubleValue(), ((Number) pair2.getSecond()).doubleValue(), wall.getOption() == StaminaChallengeFeature.Option.Z, wall.getOption() == StaminaChallengeFeature.Option.X);
                    }
                }
            }
        }
    }

    static void applyPlayerPrimary(StaminaChallengeFeature self, LocalPlayer player) {
        double value = player.getY() - (double) StaminaChallengeFeature.count;
        for (DataHolderFallback dataHolderFallback : ((Iterable<DataHolderFallback>)(StaminaChallengeFeature.entries))) {
            if (!dataHolderFallback.isEnabledPrimary() && self.computeCount(dataHolderFallback) != 0) {
                double value2 = self.resolveDistanceForPlayerSecondary(player, dataHolderFallback.getOption());
                boolean flag = (double) dataHolderFallback.getCountPrimary() < value2 + 0.3 && (double) (dataHolderFallback.getCountPrimary() + 1) > value2 - 0.3;
                if (flag) {
                    if (!dataHolderFallback.isEnabled()) {
                        dataHolderFallback.setEnabled(true);
                        int count2 = dataHolderFallback.getCount();
                        long val = StaminaChallengeFeature.timestamp;
                        String str = self.resolveLabelForDistance(player.getX());
                        String text = self.resolveLabelForDistance(value);
                        String text2 = self.resolveLabelForDistance(player.getZ());
                        String labelPrimary = dataHolderFallback.getOption().getLabelPrimary();
                        int idx = Mth.floor(self.resolveDistanceForPlayer(player, dataHolderFallback.getOption()));
                        String text3 = labelPrimary;
                        String text4 = text2;
                        String text5 = text;
                        String text6 = str;
                        long val2 = val;
                        int index = count2;
                        NebulaChatLogger.logText("Dojo Stamina", "Wall " + index + " covers the player on tick " + val2 + " at " + text6 + "," + text5 + " up," + text4 + ", " + text3 + " column " + idx);
                    }
                    dataHolderFallback.setDistance(Math.min(dataHolderFallback.getDistance(), value));
                    dataHolderFallback.setDistancePrimary(Math.max(dataHolderFallback.getDistancePrimary(), value));
                    if (dataHolderFallback.getLabel() == null) {
                        dataHolderFallback.setLabel(self.resolveLabelForPlayerPrimary(player, dataHolderFallback));
                    }
                    if (dataHolderFallback.getLabelPrimary() == null && Mth.floor(value2) == dataHolderFallback.getCountPrimary()) {
                        dataHolderFallback.setLabelPrimary(self.resolveLabelForPlayer(player, dataHolderFallback));
                    }
                } else if (dataHolderFallback.isEnabled()) {
                    dataHolderFallback.setEnabledPrimary(true);
                    if (dataHolderFallback.getLabel() == null) {
                        int index2 = StaminaChallengeFeature.tickCounterPrimary++;
                    } else {
                        int index3 = StaminaChallengeFeature.tickCounterSecondary++;
                    }
                    String text7;
                    String text8;
                    int index4;
                    long val3;
                    String text9;
                    String text10;
                    label67: {
                        text8 = "Dojo Stamina";
                        index4 = dataHolderFallback.getCount();
                        val3 = StaminaChallengeFeature.timestamp;
                        text9 = self.resolveLabelForDistance(dataHolderFallback.getDistance());
                        text10 = self.resolveLabelForDistance(dataHolderFallback.getDistancePrimary());
                        text7 = dataHolderFallback.getLabel();
                        if (text7 != null) {
                            String text11 = text7;
                            String text12 = text10;
                            String text13 = text9;
                            long val4 = val3;
                            int index5 = index4;
                            String text14 = "Dojo Stamina";
                            String text15 = "touched " + text11;
                            text8 = text14;
                            index4 = index5;
                            val3 = val4;
                            text9 = text13;
                            text10 = text12;
                            text7 = text15;
                            if (text15 != null) {
                                break label67;
                            }
                        }
                        text7 = "clear";
                    }
                    String text16;
                    label62: {
                        text16 = dataHolderFallback.getLabelPrimary();
                        if (text16 != null) {
                            String text17 = text16;
                            String text18 = text7;
                            String text19 = text10;
                            String text20 = text9;
                            long val5 = val3;
                            int index6 = index4;
                            String text21 = text8;
                            String text22 = "touched " + text17;
                            text8 = text21;
                            index4 = index6;
                            val3 = val5;
                            text9 = text20;
                            text10 = text19;
                            text7 = text18;
                            text16 = text22;
                            if (text22 != null) {
                                break label62;
                            }
                        }
                        text16 = "clear";
                    }
                    String text23 = text16;
                    String text24 = text7;
                    String text25 = text10;
                    String text26 = text9;
                    long val6 = val3;
                    int index7 = index4;
                    NebulaChatLogger.logText(text8, "Wall " + index7 + " went past on tick " + val6 + " with the feet " + text26 + ".." + text25 + " up: box " + text24 + ", feet blocks " + text23);
                }
            }
        }
    }

    static StaminaChallengeFeature.Trial resolveTrialForPlayer(StaminaChallengeFeature self, LocalPlayer player, StaminaChallengeFeature.Pass pass, StaminaChallengeFeature.Opening opening, int idx, boolean flag, double doubleVal, double doubleVal2) {
        DataHolderFallback wall = pass.getWall();
        int index = self.computeCount(wall);
        Double score = wall.getScore();
        double value = score != null ? score : StaminaChallengeFeature.distance;
        double distance2 = self.getDistance();
        double distancePrimary2 = self.getDistancePrimary();
        double value2 = player.getAttributeValue(Attributes.MOVEMENT_SPEED) / (player.isSprinting() ? 1.3 : 1.0);
        double value3 = Math.toRadians((double) player.getYRot());
        double value4 = (double) (-index) * (wall.getOption() == StaminaChallengeFeature.Option.X ? -Math.sin(value3) : Math.cos(value3));
        double value5 = wall.getOption() == StaminaChallengeFeature.Option.X ? Math.cos(value3) : -Math.sin(value3);
        double value6 = (double) pass.getHole().getColumns().getFirst() + 0.3;
        double value7 = (double) (pass.getHole().getColumns().getLast() + 1) - 0.3;
        double value8 = (double) (-index) * self.resolveDistanceForPlayerSecondary(player, wall.getOption());
        double value9 = self.resolveDistanceForPlayer(player, wall.getOption());
        double value10 = (double) (-index) * (wall.getOption() == StaminaChallengeFeature.Option.X ? player.getDeltaMovement().x : player.getDeltaMovement().z);
        double value11 = self.resolveDistanceForPlayerPrimary(player, wall.getOption());
        double value12 = player.getY() - (double) StaminaChallengeFeature.count;
        double y = player.getDeltaMovement().y;
        boolean matched = player.onGround();
        boolean matched2 = false;
        int index2 = 0;
        label230: while (index2 < 40) {
            double value13 = (double) (StaminaChallengeFeature.timestamp + (long) index2) - doubleVal2;
            boolean matched3 = flag && index2 > idx;
            boolean matched4 = !matched3;
            if (index2 == idx && matched) {
                y = StaminaChallengeFeature.distancePrimary;
                value10 += 0.2 * doubleVal * value4;
                value11 += 0.2 * doubleVal * value5;
            }
            boolean matched5 = matched;
            double value14 = (matched ? value2 * (matched4 ? 1.3 : 1.0) : (matched4 ? 0.026 : 0.02)) * (matched3 ? 0.3 : 1.0) * doubleVal;
            value10 += value14 * value4;
            value11 += value14 * value5;
            value8 += value10;
            value9 += value11;
            value12 += y;
            double value15 = self.computeDistance(wall, index, value13, value);
            if (value8 + 0.3 > value15 && value8 - 0.3 < value15 + (double) 1) {
                double value16 = (double) (opening.getTop() + 1) - (matched3 ? 1.5 : 1.8);
                boolean matched6 = value9 < value6 - 1.0E-6 || value9 > value7 + 1.0E-6;
                if (!matched2 && (value12 < (double) opening.getBottom() - 1.0E-6 || value12 > value16 + 1.0E-6 || matched6)) {
                    return new StaminaChallengeFeature.Trial(index2, StaminaChallengeFeature.BlockedOption.BLOCKED);
                }
                matched2 = true;
                if (matched6) {
                    value9 = RangesKt.coerceIn(value9, value6, value7);
                    value11 = 0.0;
                }
                matched = value12 <= (double) opening.getBottom();
                if (matched) {
                    value12 = (double) opening.getBottom();
                    y = 0.0;
                }
                if (value12 > value16) {
                    value12 = value16;
                    y = 0.0;
                }
            } else {
                matched2 = false;
                matched = value12 <= 0.0;
                if (matched) {
                    value12 = 0.0;
                    y = 0.0;
                }
            }
            Double[] doubleVals = new Double[] { distance2 - distancePrimary2, distance2 + distancePrimary2 };
            Iterator it = CollectionsKt.listOf(doubleVals).iterator();
            while (true) {
                if (!it.hasNext()) {
                    value10 *= matched5 ? 0.546 : 0.91;
                    value11 *= matched5 ? 0.546 : 0.91;
                    y = (y - 0.08) * 0.98;
                    double value17 = Math.max(value15, self.computeDistance(wall, index, value13 + distance2 - distancePrimary2, value)) + (double) 1;
                    if (value8 - 0.3 > value17) {
                        return new StaminaChallengeFeature.Trial(index2 + 1, self.canHandleOption(wall.getOption(), index, value8, value9) ? null : StaminaChallengeFeature.BlockedOption.OFF_PLATFORM);
                    }
                    index2++;
                    continue label230;
                }
                double value18 = ((Number) it.next()).doubleValue();
                double value19 = self.computeDistance(wall, index, value13 + value18, value);
                if (!(value8 < value19) && !(value8 >= value19 + (double) 1)) {
                    int index3 = (int) Math.floor(value12);
                    if (index3 < opening.getBottom() || index3 + 1 > opening.getTop()) {
                        break;
                    }
                    IntRange columns = pass.getHole().getColumns();
                    int first = columns.getFirst();
                    int last = columns.getLast();
                    int index4 = Mth.floor(value9);
                    if (!(first <= index4) || (index4 > last)) {
                        break;
                    }
                }
            }
            return new StaminaChallengeFeature.Trial(index2, StaminaChallengeFeature.BlockedOption.TOUCHED);
        }
        return new StaminaChallengeFeature.Trial(40, StaminaChallengeFeature.BlockedOption.NOT_PAST);
    }

    static StaminaChallengeFeature.DataHolderSecondary computeDataHolderSecondary(StaminaChallengeFeature self, LocalPlayer player) {
        boolean flag = false;
        StaminaChallengeFeature.Pass pass = self.resolvePassForPlayer(player, StaminaChallengeFeature.Option.X);
        StaminaChallengeFeature.Pass pass2 = self.resolvePassForPlayer(player, StaminaChallengeFeature.Option.Z);
        StaminaChallengeFeature.Pass[] var8Arr = new StaminaChallengeFeature.Pass[] { pass, pass2 };
        Iterable iterable = CollectionsKt.listOfNotNull(var8Arr);
        Iterator it = iterable.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
                obj = item2;
            } else {
                StaminaChallengeFeature.Pass pass3 = (StaminaChallengeFeature.Pass) item2;
                long enter = pass3.getWindow().getEnter();
                do {
                    Object item3 = it.next();
                    StaminaChallengeFeature.Pass pass4 = (StaminaChallengeFeature.Pass) item3;
                    long enter2 = pass4.getWindow().getEnter();
                    if (enter > enter2) {
                        item2 = item3;
                        enter = enter2;
                    }
                } while (it.hasNext());
                obj = item2;
            }
        }
        StaminaChallengeFeature.Pass pass5 = (StaminaChallengeFeature.Pass) obj;
        StaminaChallengeFeature.Pass[] passArr = new StaminaChallengeFeature.Pass[] { pass, pass2 };
        Iterable iterable2 = CollectionsKt.listOfNotNull(passArr);
        Collection list = new ArrayList();
        for (Object item : iterable2) {
            StaminaChallengeFeature.Pass pass6 = (StaminaChallengeFeature.Pass) item;
            if (pass6.getOpening() != null) {
                list.add(item);
            }
        }
        Iterable iterable3 = (List) list;
        Iterator it2 = iterable3.iterator();
        if (!it2.hasNext()) {
            obj = null;
        } else {
            Object item4 = it2.next();
            if (!it2.hasNext()) {
                obj = item4;
            } else {
                StaminaChallengeFeature.Pass pass7 = (StaminaChallengeFeature.Pass) item4;
                long enter3 = pass7.getWindow().getEnter();
                do {
                    Object item5 = it2.next();
                    StaminaChallengeFeature.Pass pass8 = (StaminaChallengeFeature.Pass) item5;
                    long enter4 = pass8.getWindow().getEnter();
                    if (enter3 > enter4) {
                        item4 = item5;
                        enter3 = enter4;
                    }
                } while (it2.hasNext());
                obj = item4;
            }
        }
        StaminaChallengeFeature.Pass pass9 = (StaminaChallengeFeature.Pass) obj;
        label113: {
            StaminaChallengeFeature.Pass pass10 = pass9 == pass ? pass2 : pass;
            if (pass9 != null && pass10 != null && pass10.getOpening() == null) {
                obj = self.computeWindow(pass9.getWall(), pass10.getDistance());
                boolean matched;
                if (obj != null) {
                    StaminaChallengeFeature.Window window = (StaminaChallengeFeature.Window) obj;
                    matched = window.getEnter() > pass10.getWindow().getLeave();
                } else {
                    matched = false;
                }
                if (matched) {
                    flag = true;
                    break label113;
                }
            }
            flag = false;
        }
        boolean matched2 = flag;
        if (pass9 != null && !matched2) {
            return new StaminaChallengeFeature.DataHolderSecondary(pass9, self.resolvePairForPlayer(player, pass9, self.computeCount(pass9.getWall())), pass9, pass9.getWall().getOption() == StaminaChallengeFeature.Option.Z, pass9.getWall().getOption() == StaminaChallengeFeature.Option.X);
        } else {
            BlockPos pos = StaminaChallengeFeature.blockPos;
            return new StaminaChallengeFeature.DataHolderSecondary(null, TuplesKt.to(pass2 != null ? pass2.getDistance() : (double) pos.getX() + 0.5, pass != null ? pass.getDistance() : (double) pos.getZ() + 0.5), pass5, pass2 != null, pass != null);
        }
    }

    static void applyOption(StaminaChallengeFeature self, StaminaChallengeFeature.Option option) {
        Iterable iterable = StaminaChallengeFeature.entries;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            DataHolderFallback dataHolderFallback = (DataHolderFallback) item;
            if (dataHolderFallback.getOption() == option) {
                list.add(item);
            }
        }
        iterable = (List) list;
        Map map = new LinkedHashMap();
        for (Object item2 : iterable) {
            DataHolderFallback dataHolderFallback2 = (DataHolderFallback) item2;
            Integer countPrimary2 = dataHolderFallback2.getCountPrimary();
            Object obj = map.get(countPrimary2);
            Object item4;
            if (obj == null) {
                List list2 = new ArrayList();
                map.put(countPrimary2, list2);
                item4 = list2;
            } else {
                item4 = obj;
            }
            List list3 = (List) item4;
            list3.add(item2);
        }
        for (List list4 : ((Iterable<java.util.List>)(map.values()))) {
            if (list4.size() >= 2) {
                Iterable iterable2 = list4;
                Collection list5 = new ArrayList();
                int idx = 0;
                for (Object item3 : iterable2) {
                    DataHolderFallback dataHolderFallback3 = (DataHolderFallback) item3;
                    if (dataHolderFallback3.getCountSecondary() != 0) {
                        list5.add(item3);
                    }
                }
                Iterable iterable3 = (List) list5;
                Iterator it = iterable3.iterator();
                Object item5;
                if (!it.hasNext()) {
                    item5 = null;
                } else {
                    Object item6 = it.next();
                    if (!it.hasNext()) {
                        item5 = item6;
                    } else {
                        DataHolderFallback dataHolderFallback4 = (DataHolderFallback) item6;
                        idx = dataHolderFallback4.getCount();
                        do {
                            Object item7 = it.next();
                            DataHolderFallback dataHolderFallback5 = (DataHolderFallback) item7;
                            int count2 = dataHolderFallback5.getCount();
                            if (idx > count2) {
                                item6 = item7;
                                idx = count2;
                            }
                        } while (it.hasNext());
                        item5 = item6;
                    }
                }
                item5 = (DataHolderFallback) item5;
                if ((DataHolderFallback) item5 != null) {
                    DataHolderFallback dataHolderFallback6 = (DataHolderFallback) item5;
                    for (DataHolderFallback dataHolderFallback7 : ((Iterable<DataHolderFallback>)(list4))) {
                        if (dataHolderFallback7 != dataHolderFallback6 && (dataHolderFallback7.getCountSecondary() == 0 || dataHolderFallback7.getCountSecondary() == dataHolderFallback6.getCountSecondary())) {
                            StaminaChallengeFeature.entries.remove(dataHolderFallback7);
                            final kotlin.jvm.functions.Function1 captured1 = pass -> StaminaChallengeFeature.matchesDataHolderFallback(dataHolderFallback7, (StaminaChallengeFeature.Pass) pass);
                            StaminaChallengeFeature.cacheMap.values().removeIf(((java.util.function.Predicate) arg -> StaminaChallengeFeature.matchesFunction(captured1, arg)));
                            int count3 = dataHolderFallback7.getCount();
                            int count4 = dataHolderFallback6.getCount();
                            String label = option.getLabel();
                            int countPrimary3 = dataHolderFallback6.getCountPrimary();
                            long val = StaminaChallengeFeature.timestamp;
                            int index = countPrimary3;
                            String str = label;
                            int index2 = count4;
                            int index3 = count3;
                            NebulaChatLogger.logText("Dojo Stamina", "Wall " + index3 + " merged into wall " + index2 + " at " + str + " " + index + " on tick " + val);
                        }
                    }
                }
            }
        }
    }

    static void applyDataHolderFallback(StaminaChallengeFeature self, DataHolderFallback dataHolderFallback, int idx) {
        String str = null;
        int index = idx - dataHolderFallback.getCountPrimary();
        if (dataHolderFallback.getCountSecondary() == 0) {
            dataHolderFallback.setCountSecondary(MathKt.getSign(index));
        }
        dataHolderFallback.setCountPrimary(idx);
        dataHolderFallback.setTimestamp(StaminaChallengeFeature.timestamp);
        int countFallback2 = dataHolderFallback.getCountFallback();
        dataHolderFallback.setCountFallback(countFallback2 + 1);
        dataHolderFallback.getQueue().addLast(TuplesKt.to(StaminaChallengeFeature.timestamp, idx));
        if (dataHolderFallback.getQueue().size() > 5) {
            dataHolderFallback.getQueue().removeFirst();
        }
        Double score = dataHolderFallback.getScore();
        if (score != null) {
            double value = score.doubleValue();
            StaminaChallengeFeature.distance = value;
        }
        String text;
        int index2;
        String text2;
        int index3;
        String text3;
        int index4;
        long val;
        label32: {
            str = "Dojo Stamina";
            index2 = dataHolderFallback.getCount();
            text2 = dataHolderFallback.getOption().getLabel();
            index3 = idx;
            text3 = index > 0 ? "+" : "";
            index4 = index;
            val = StaminaChallengeFeature.timestamp;
            Double score2 = dataHolderFallback.getScore();
            if (score2 != null) {
                double value2 = score2.doubleValue();
                long val2 = val;
                String text4 = text3;
                String text5 = text2;
                int index5 = index2;
                String text6 = "Dojo Stamina";
                String text7 = StaminaChallengeFeature.INSTANCE.resolveLabelForDistance(value2) + " ticks a block";
                str = text6;
                index2 = index5;
                text2 = text5;
                index3 = idx;
                text3 = text4;
                index4 = index;
                val = val2;
                text = text7;
                if (text7 != null) {
                    break label32;
                }
            }
            text = "not timed yet";
        }
        String text8 = text;
        long val3 = val;
        int index6 = index4;
        String text9 = text3;
        int index7 = index3;
        String text10 = text2;
        int index8 = index2;
        NebulaChatLogger.logText(str, "Wall " + index8 + " at " + text10 + " " + index7 + " (" + text9 + index6 + ") on tick " + val3 + ", " + text8);
    }

    static void applyOption(StaminaChallengeFeature self, StaminaChallengeFeature.Option option, Set set) {
        HashSet set2 = new HashSet();
        Iterable iterable = StaminaChallengeFeature.entries;
        int idx = 0;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            DataHolderFallback dataHolderFallback = (DataHolderFallback) item;
            if (dataHolderFallback.getOption() == option) {
                list.add(item);
            }
        }
        for (DataHolderFallback dataHolderFallback2 : ((Iterable<DataHolderFallback>)((List) list))) {
            Integer intVal = self.computeIndex(dataHolderFallback2, set);
            if (intVal == null) {
                dataHolderFallback2.setCountExtra(dataHolderFallback2.getCountExtra() + 1);
                if (dataHolderFallback2.getCountExtra() > 3) {
                    self.applyDataHolderFallback(dataHolderFallback2);
                }
            } else {
                if (dataHolderFallback2.getCountExtra() > 0) {
                    int count2 = dataHolderFallback2.getCount();
                    String label = option.getLabel();
                    long val = StaminaChallengeFeature.timestamp;
                    int countExtra2 = dataHolderFallback2.getCountExtra();
                    long val2 = val;
                    String str = label;
                    int index = count2;
                    NebulaChatLogger.logText("Dojo Stamina", "Wall " + index + " back at " + str + " " + intVal + " on tick " + val2 + " after " + countExtra2 + " ticks unseen");
                    dataHolderFallback2.setCountExtra(0);
                }
                set2.add(intVal);
                int countPrimary2 = dataHolderFallback2.getCountPrimary();
                if (intVal != countPrimary2) {
                    self.applyDataHolderFallback(dataHolderFallback2, intVal);
                }
            }
        }
        iterable = StaminaChallengeFeature.entries;
        idx = 0;
        list = new ArrayList();
        for (Object item2 : iterable) {
            DataHolderFallback dataHolderFallback3 = (DataHolderFallback) item2;
            if (dataHolderFallback3.getOption() == option && dataHolderFallback3.getCountSecondary() != 0 && StaminaChallengeFeature.timestamp - dataHolderFallback3.getTimestamp() <= 5L) {
                list.add(item2);
            }
        }
        iterable = (List) list;
        idx = 0;
        list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item3 : iterable) {
            DataHolderFallback dataHolderFallback4 = (DataHolderFallback) item3;
            list.add(dataHolderFallback4.getCountPrimary() - dataHolderFallback4.getCountSecondary());
        }
        List list2 = (List) list;
        Iterator it = SetsKt.minus(SetsKt.minus(set, set2), CollectionsKt.toSet(list2)).iterator();
        while (it.hasNext()) {
            idx = ((Number) it.next()).intValue();
            int index2 = StaminaChallengeFeature.tickCounter++;
            DataHolderFallback dataHolderFallback5 = new DataHolderFallback(index2, option, idx, StaminaChallengeFeature.timestamp);
            StaminaChallengeFeature.entries.add(dataHolderFallback5);
            self.applyDataHolderFallbackSecondary(dataHolderFallback5);
        }
        self.applyOption(option);
    }

    static void applyPlayerSecondary(StaminaChallengeFeature self, LocalPlayer player) {
        BlockPos pos = StaminaChallengeFeature.blockPos;
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        int idx = pos.getX() - 15;
        int index = pos.getX() + 15;
        for (; idx <= index; idx++) {
                int index2 = pos.getZ() - 15;
                int index3 = pos.getZ() + 15;
                for (; index2 <= index3; index2++) {
                        Iterable iterable = RangesKt.until(0, 3);
                        boolean flag;
                        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                            flag = true;
                        } else {
                            Iterator it = iterable.iterator();
                            flag = true;
                            while (it.hasNext()) {
                                int index4 = ((IntIterator) it).nextInt();
                                if (StaminaChallengeFeature.INSTANCE.canHandleCount(idx, StaminaChallengeFeature.count + index4, index2)) {
                                    flag = false;
                                    break;
                                }
                            }
                        }
                        if (!flag) {
                            map.merge(idx, 1, ((java.util.function.BiFunction) (arg, obj) -> StaminaChallengeFeature.resolveIndexForFunctionPrimary(StaminaChallengeFeature.PlusRef2.INSTANCE, arg, obj)));
                            map2.merge(index2, 1, ((java.util.function.BiFunction) (arg, obj2) -> StaminaChallengeFeature.resolveIndexForFunctionSecondary(StaminaChallengeFeature.PlusRef3.INSTANCE, arg, obj2)));
                        }
                }
        }
        Map map3 = map;
        StaminaChallengeFeature.Option X = StaminaChallengeFeature.Option.X;
        LinkedHashMap map4 = new LinkedHashMap();
        for (Entry entry : ((Iterable<java.util.Map.Entry>)(map3.entrySet()))) {
            int index5 = ((Number) entry.getValue()).intValue();
            if (index5 >= 13) {
                map4.put(entry.getKey(), entry.getValue());
            }
        }
        Map map5 = map4;
        self.applyOption(X, map5.keySet());
        Map map6 = map2;
        X = StaminaChallengeFeature.Option.Z;
        map4 = new LinkedHashMap();
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map6.entrySet()))) {
            int index6 = ((Number) entry2.getValue()).intValue();
            if (index6 >= 13) {
                map4.put(entry2.getKey(), entry2.getValue());
            }
        }
        map5 = map4;
        self.applyOption(X, map5.keySet());
        for (DataHolderFallback dataHolderFallback : ((Iterable<DataHolderFallback>)(StaminaChallengeFeature.entries))) {
            if (dataHolderFallback.getLookupMap() == null && StaminaChallengeFeature.timestamp - dataHolderFallback.getTimestamp() >= 3L) {
                self.applyDataHolderFallbackPrimary(dataHolderFallback);
            }
        }
        self.applyPlayerPrimary(player);
    }

    static Integer computeIndex(StaminaChallengeFeature self, DataHolderFallback dataHolderFallback, Set set) {
        Object score = dataHolderFallback.getScore();
        boolean flag;
        if (score != null) {
            double value = KotlinReflectBridge.unboxDouble(score);
            flag = (double) (StaminaChallengeFeature.timestamp - dataHolderFallback.getTimestamp()) >= value * 0.75;
        } else {
            flag = false;
        }
        boolean matched = flag;
        Iterable intRange2 = new IntRange(1, 3);
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange2, 10));
        Iterator it = intRange2.iterator();
        while (it.hasNext()) {
            int idx = ((IntIterator) it).nextInt();
            list.add(idx * dataHolderFallback.getCountSecondary());
        }
        List list2 = (List) list;
        List list3;
        if (dataHolderFallback.getCountSecondary() == 0) {
            Collection collection = CollectionsKt.listOf(Integer.valueOf(0));
            Iterable intRange3 = new IntRange(1, 3);
            Collection collection2 = collection;
            Collection list4 = new ArrayList();
            Iterator it2 = intRange3.iterator();
            while (it2.hasNext()) {
                int index = ((IntIterator) it2).nextInt();
                Integer[] intVals = new Integer[] { index, -index };
                Iterable iterable = CollectionsKt.listOf(intVals);
                CollectionsKt.addAll(list4, iterable);
            }
            list3 = CollectionsKt.plus(collection2, (List) list4);
        } else {
            list3 = matched ? CollectionsKt.plus(CollectionsKt.plus(CollectionsKt.take(list2, 1), Integer.valueOf(0)), CollectionsKt.drop(list2, 1)) : CollectionsKt.plus(CollectionsKt.listOf(Integer.valueOf(0)), list2);
        }
        List list5 = list3;
        Iterable iterable2 = list5;
        Collection list6 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
        for (Object item : iterable2) {
            int index2 = ((Number) item).intValue();
            list6.add(dataHolderFallback.getCountPrimary() + index2);
        }
        Iterable iterable3 = (List) list6;
        Iterator it3 = iterable3.iterator();
        score = null;
        while (it3.hasNext()) {
                Object obj = it3.next();
                int index3 = ((Number) obj).intValue();
                if (!set.contains(index3)) {
                    continue;
                }
                score = obj;
                break;
            }
        return (java.lang.Integer)(score);
    }

    static StaminaChallengeFeature.Opening computeOpening(StaminaChallengeFeature self, DataHolderFallback dataHolderFallback, int idx) {
        Object obj = null;
        List list = self.computeItems(dataHolderFallback, idx);
        Iterable iterable = list;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object item = it.next();
                IntRange intRange2 = (IntRange) item;
                if (intRange2.getFirst() == 0 && intRange2.getLast() >= 1) {
                    flag = true;
                    break;
                }
            }
        }
        if (flag) {
            return null;
        } else {
            Object value = ((CollectionsKt.maxOrNull(((Iterable<Comparable>)(StaminaChallengeFeature.itemsSecondary)))));
            double value2 = value != null ? ((Double) value) : 0.0;
            Iterable iterable2 = list;
            Iterator it2 = iterable2.iterator();
            obj = null;
            while (it2.hasNext()) {
                Object item2 = it2.next();
                IntRange intRange3 = (IntRange) item2;
                if (intRange3.getFirst() >= 1 && (double) intRange3.getFirst() <= value2 && (double) (intRange3.getLast() + 1 - intRange3.getFirst()) >= 1.5) {
                    obj = item2;
                    break;
                }
            }
            IntRange intRange4 = (IntRange) obj;
            StaminaChallengeFeature.Opening opening;
            if ((IntRange) obj != null) {
                IntRange intRange5 = intRange4;
                opening = new StaminaChallengeFeature.Opening(intRange5.getFirst(), intRange5.getLast());
            } else {
                opening = null;
            }
            return opening;
        }
    }

    static void onRender3DEvent(StaminaChallengeFeature self, Render3DEvent render3DEvent) {
        String str = null;
        if (StaminaChallengeFeature.enabled && self.getShowPlan() && StaminaChallengeFeature.blockPos != null) {
            for (Pair pair : ((Iterable<kotlin.Pair>)(StaminaChallengeFeature.itemsPrimary))) {
                AABB bounds = (AABB) pair.component1();
                boolean flag = (Boolean) pair.component2();
                if (flag) {
                    WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, bounds.inflate(0.02), StaminaChallengeFeature.TINT_COLOR, StaminaChallengeFeature.TINT_COLOR_PRIMARY, 2.0, false, false);
                } else {
                    WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, bounds.inflate(0.02), StaminaChallengeFeature.TINT_COLOR_SECONDARY, StaminaChallengeFeature.TINT_COLOR_FALLBACK, 1.0, false, false);
                }
            }
            if (StaminaChallengeFeature.dataHolderSecondary != null) {
                StaminaChallengeFeature.DataHolderSecondary dataHolderSecondary2 = StaminaChallengeFeature.dataHolderSecondary;
                Pair pair2 = dataHolderSecondary2.getPair();
                double value = ((Number) pair2.component1()).doubleValue();
                double value2 = ((Number) pair2.component2()).doubleValue();
                double value3 = (double) StaminaChallengeFeature.count;
                AABB bounds2 = new AABB(value - 0.3, value3, value2 - 0.3, value + 0.3, value3 + 0.05, value2 + 0.3);
                WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, bounds2, StaminaChallengeFeature.TINT_COLOR_EXTRA, StaminaChallengeFeature.TINT_COLOR_AUX, 2.0, false, false);
                StaminaChallengeFeature.Pass pass = dataHolderSecondary2.getPass();
                if (pass != null) {
                    StaminaChallengeFeature.Pass pass2 = pass;
                    Vec3 center = StaminaChallengeFeature.INSTANCE.computeBounds(pass2.getWall(), pass2.getHole()).getCenter();
                    WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, new Vec3(value, value3 + 1.0, value2), center, StaminaChallengeFeature.TINT_COLOR_AUX, 2.0, false);
                }
                pass = dataHolderSecondary2.getPassPrimary();
                if (pass != null) {
                    StaminaChallengeFeature.Pass pass3;
                    label41: {
                        pass3 = pass;
                        StaminaChallengeFeature.Opening opening = pass3.getOpening();
                        if (opening != null) {
                            StaminaChallengeFeature.Opening opening2 = opening;
                            str = "jump rows " + opening2.getBottom() + "-" + opening2.getTop();
                            if (str != null) {
                                break label41;
                            }
                        }
                        str = "stand";
                    }
                    String text = str;
                    Vec3 vec = new Vec3(value, value3 + 2.3, value2);
                    long val = pass3.getWindow().getEnter() - StaminaChallengeFeature.timestamp;
                    int count2 = pass3.getWall().getCount();
                    WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, vec, Component.literal("Wall " + count2 + ": " + text + " in " + val + "t"), StaminaChallengeFeature.TINT_COLOR_AUX, false, 0.0, false, 0.0F, null, 240, null);
                }
            }
        }
    }

    static double resolveDistanceForPlayer(StaminaChallengeFeature self, LocalPlayer player, StaminaChallengeFeature.Option option, double doubleVal) {
        int idx = (int) Math.signum(doubleVal - self.resolveDistanceForPlayerSecondary(player, option));
        double value = doubleVal;
        DataHolderFallback dataHolderFallback = null;
        if (idx != 0) {
            double value2 = (double) StaminaChallengeFeature.timestamp + self.getDistance() + self.getDistancePrimary();
            for (DataHolderFallback dataHolderFallback2 : ((Iterable<DataHolderFallback>)(StaminaChallengeFeature.entries))) {
                if (dataHolderFallback2.getOption() == option && !dataHolderFallback2.isEnabledPrimary() && self.computeCount(dataHolderFallback2) != 0 && self.canHandlePlayer(player, dataHolderFallback2, doubleVal)) {
                    int index = self.computeCount(dataHolderFallback2);
                    int index2;
                    if (index == idx) {
                        index2 = dataHolderFallback2.getCountPrimary();
                    } else {
                        Double score = dataHolderFallback2.getScore();
                        index2 = dataHolderFallback2.getCountPrimary() + index * self.computeCount(dataHolderFallback2, value2, score != null ? score : StaminaChallengeFeature.distance);
                    }
                    int index3 = index2;
                    double value3 = idx > 0 ? (double) index3 - 0.3 - 0.5 : (double) (index3 + 1) + 0.3 + 0.5;
                    if (idx > 0 && value3 < value || idx < 0 && value3 > value) {
                        value = value3;
                        dataHolderFallback = dataHolderFallback2;
                    }
                }
            }
        }
        if (!Objects.equals(StaminaChallengeFeature.cacheMapSecondary.get(option), dataHolderFallback != null ? dataHolderFallback.getCount() : null)) {
            if (dataHolderFallback == null) {
                StaminaChallengeFeature.cacheMapSecondary.remove(option);
            } else {
                StaminaChallengeFeature.cacheMapSecondary.put(option, dataHolderFallback.getCount());
            }
            if (dataHolderFallback != null) {
                StaminaChallengeFeature.TimestampHolder timestampHolder = self.computeTimestampHolder(player, option, doubleVal);
                Long val = timestampHolder != null ? timestampHolder.getTimestamp() : null;
                String label = option.getLabel();
                String str = self.resolveLabelForDistance(doubleVal);
                int count2 = dataHolderFallback.getCount();
                long val2 = StaminaChallengeFeature.timestamp;
                String text = self.resolveLabelForDistance(value);
                long val3 = val2;
                int index4 = count2;
                String text2 = str;
                String text3 = label;
                NebulaChatLogger.logText("Dojo Stamina", "Way to " + text3 + " " + text2 + " held up by wall " + index4 + " on tick " + val3 + ", waiting at " + text + ", clear on tick " + val);
            }
        }
        return value;
    }

    static boolean canHandleDataHolderFallback(StaminaChallengeFeature self, DataHolderFallback dataHolderFallback, int idx) {
        List list = self.computeItems(dataHolderFallback, idx);
        Iterable iterable = list;
        boolean flag;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            flag = false;
        } else {
            Iterator it = iterable.iterator();
            flag = false;
            while (it.hasNext()) {
                Object obj = it.next();
                IntRange intRange2 = (IntRange) obj;
                if (intRange2.getFirst() == 0 && intRange2.getLast() >= 1) {
                    flag = true;
                    break;
                }
            }
        }
        if (flag) {
            return true;
        } else {
            Object value = ((CollectionsKt.maxOrNull(((Iterable<Comparable>)(StaminaChallengeFeature.itemsSecondary)))));
            double value2 = value != null ? ((Double) value) : 0.0;
            Iterable iterable2 = list;
            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                flag = false;
            } else {
                Iterator it2 = iterable2.iterator();
                flag = false;
                while (it2.hasNext()) {
                    Object item = it2.next();
                    IntRange intRange3 = (IntRange) item;
                    if (intRange3.getFirst() >= 1 && (double) intRange3.getFirst() <= value2 && (double) (intRange3.getLast() + 1 - intRange3.getFirst()) >= 1.5) {
                        flag = true;
                        break;
                    }
                }
            }
            return flag;
        }
    }

    static List resolveItemsForPlayer(StaminaChallengeFeature self, LocalPlayer player) {
        Iterable iterable = StaminaChallengeFeature.entries;
        Collection list = new ArrayList();
        for (Object item : iterable) {
            DataHolderFallback dataHolderFallback = (DataHolderFallback) item;
            if (!dataHolderFallback.isEnabledPrimary() && StaminaChallengeFeature.INSTANCE.computeCount(dataHolderFallback) != 0 && StaminaChallengeFeature.INSTANCE.resolveWindowForPlayer(player, dataHolderFallback) != null) {
                list.add(item);
            }
        }
        iterable = (List) list;
        list = new ArrayList();
        for (Object item2 : iterable) {
            DataHolderFallback dataHolderFallback2 = (DataHolderFallback) item2;
            Iterable iterable2 = StaminaChallengeFeature.INSTANCE.resolveItemsForPlayer(player, dataHolderFallback2);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));
            for (Object item3 : iterable2) {
                StaminaChallengeFeature.Hole hole = (StaminaChallengeFeature.Hole) item3;
                AABB bounds = StaminaChallengeFeature.INSTANCE.computeBounds(dataHolderFallback2, hole);
                Iterable values = StaminaChallengeFeature.cacheMap.values();
                AABB bounds2 = bounds;
                boolean matched;
                if (values instanceof Collection && ((Collection) values).isEmpty()) {
                    matched = false;
                } else {
                    Iterator it = values.iterator();
                    matched = false;
                    while (it.hasNext()) {
                        Object obj = it.next();
                        StaminaChallengeFeature.Pass pass = (StaminaChallengeFeature.Pass) obj;
                        if (pass.getWall() == dataHolderFallback2 && Objects.equals(pass.getHole(), hole)) {
                            matched = true;
                            break;
                        }
                    }
                }
                boolean matched2 = matched;
                list2.add(TuplesKt.to(bounds2, matched2));
            }
            Iterable iterable3 = (List) list2;
            CollectionsKt.addAll(list, iterable3);
        }
        return (List) list;
    }

    static boolean canHandlePlayer(StaminaChallengeFeature self, LocalPlayer player, DataHolderFallback dataHolderFallback, double doubleVal) {
        double value = self.resolveDistanceForPlayerSecondary(player, dataHolderFallback.getOption());
        if (!((double) (dataHolderFallback.getCountPrimary() + 1) <= Math.min(value, doubleVal) - 0.3) && !((double) dataHolderFallback.getCountPrimary() >= Math.max(value, doubleVal) + 0.3)) {
            double value2 = self.resolveDistanceForPlayer(player, dataHolderFallback.getOption());
            Iterable intRange2 = new IntRange(Mth.floor(value2 - 0.3), Mth.floor(value2 + 0.3 - 1.0E-6));
            boolean flag;
            if (intRange2 instanceof Collection && ((Collection) intRange2).isEmpty()) {
                flag = false;
            } else {
                Iterator it = intRange2.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        flag = false;
                        break;
                    }
                    int idx = ((IntIterator) it).nextInt();
                    Iterable iterable = StaminaChallengeFeature.INSTANCE.computeItems(dataHolderFallback, idx);
                    if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
                        flag = true;
                    } else {
                        Iterator it2 = iterable.iterator();
                        flag = true;
                        while (it2.hasNext()) {
                            Object obj = it2.next();
                            IntRange intRange3 = (IntRange) obj;
                            if (intRange3.getFirst() == 0 && intRange3.getLast() >= 1) {
                                flag = false;
                                break;
                            }
                        }
                    }
                    if (flag) {
                        flag = true;
                        break;
                    }
                }
            }
            return flag;
        } else {
            return false;
        }
    }

    static void applyDataHolderFallback(StaminaChallengeFeature self, DataHolderFallback dataHolderFallback) {
        String str;
        String text;
        int idx;
        String text2;
        int index;
        int index2;
        label14: {
            StaminaChallengeFeature.entries.remove(dataHolderFallback);
            final kotlin.jvm.functions.Function1 captured2 = pass -> StaminaChallengeFeature.matchesDataHolderFallbackPrimary(dataHolderFallback, (StaminaChallengeFeature.Pass) pass);
            StaminaChallengeFeature.cacheMap.values().removeIf(((java.util.function.Predicate) arg -> StaminaChallengeFeature.matchesFunctionPrimary(captured2, arg)));
            text = "Dojo Stamina";
            idx = dataHolderFallback.getCount();
            text2 = dataHolderFallback.getOption().getLabel();
            index = dataHolderFallback.getCountPrimary();
            index2 = dataHolderFallback.getCountFallback();
            Double score = dataHolderFallback.getScore();
            if (score != null) {
                double value = score.doubleValue();
                int index3 = index2;
                int index4 = index;
                String text3 = text2;
                int index5 = idx;
                String text4 = "Dojo Stamina";
                String text5 = StaminaChallengeFeature.INSTANCE.resolveLabelForDistance(value) + " ticks a block";
                text = text4;
                idx = index5;
                text2 = text3;
                index = index4;
                index2 = index3;
                str = text5;
                if (text5 != null) {
                    break label14;
                }
            }
            str = "never timed";
        }
        String text6 = str;
        int index6 = index2;
        int index7 = index;
        String text7 = text2;
        int index8 = idx;
        NebulaChatLogger.logText(text, "Wall " + index8 + " gone at " + text7 + " " + index7 + " after " + index6 + " steps, " + text6);
    }

    static void applyDataHolderFallbackSecondary(StaminaChallengeFeature self, DataHolderFallback dataHolderFallback) {
        IntRange intRange2 = self.resolveIntRangeForOption(dataHolderFallback.getOption());
        String str = KotlinStringUtils.joinToString(RangesKt.until(0, 10), " ", ((kotlin.jvm.functions.Function1) number -> StaminaChallengeFeature.resolveTextForIntRange(intRange2, dataHolderFallback, KotlinReflectBridge.unboxInt(number))));
        Iterable iterable = intRange2;
        Collection list = new ArrayList();
        Iterator it = iterable.iterator();
        while (it.hasNext()) {
            int idx = ((IntIterator) it).nextInt();
            int index = idx;
            Iterable iterable2 = RangesKt.until(0, 10);
            Collection list2 = new ArrayList();
            Iterator it2 = iterable2.iterator();
            while (it2.hasNext()) {
                int index2 = ((IntIterator) it2).nextInt();
                String text = StaminaChallengeFeature.INSTANCE.computeLabel(dataHolderFallback, index, index2);
                if (text != null) {
                    String text2 = text;
                    list2.add(text2);
                }
            }
            Iterable iterable3 = (List) list2;
            CollectionsKt.addAll(list, iterable3);
        }
        List list3 = CollectionsKt.distinct((List) list);
        int count2 = dataHolderFallback.getCount();
        String label = dataHolderFallback.getOption().getLabel();
        int countPrimary2 = dataHolderFallback.getCountPrimary();
        long val = StaminaChallengeFeature.timestamp;
        String labelPrimary = dataHolderFallback.getOption().getLabelPrimary();
        int last = intRange2.getLast();
        int first = intRange2.getFirst();
        String text3 = labelPrimary;
        long val2 = val;
        int index3 = countPrimary2;
        String text4 = label;
        int index4 = count2;
        NebulaChatLogger.logText("Dojo Stamina", "Wall " + index4 + " seen at " + text4 + " " + index3 + " on tick " + val2 + ", " + list3 + ", " + text3 + " " + first + ".." + last + ": " + str);
    }

    static boolean canHandlePlayer(StaminaChallengeFeature self, LocalPlayer player, StaminaChallengeFeature.Pass pass, StaminaChallengeFeature.Opening opening, int idx, boolean flag) {
        Iterable iterable = StaminaChallengeFeature.items;
        boolean matched;
        if (iterable instanceof Collection && ((Collection) iterable).isEmpty()) {
            matched = false;
        } else {
            label82: {
                for (Object item : iterable) {
                    double value = ((Number) item).doubleValue();
                    if (StaminaChallengeFeature.computeTrial(StaminaChallengeFeature.INSTANCE, player, pass, opening, idx, flag, value, 0.0, 64, null).getMiss() != null) {
                        matched = true;
                        break label82;
                    }
                }
                matched = false;
            }
        }
        if (matched) {
            return false;
        } else {
            Double score = pass.getWall().getScore();
            double value2 = 1.0 * (score != null ? score : StaminaChallengeFeature.distance);
            Double[] doubleVals = new Double[] { value2, -2.0 };
            Iterable iterable2 = CollectionsKt.listOf(doubleVals);
            if (iterable2 instanceof Collection && ((Collection) iterable2).isEmpty()) {
                matched = true;
            } else {
                for (Object item2 : iterable2) {
                    double value3 = ((Number) item2).doubleValue();
                    if (StaminaChallengeFeature.INSTANCE.resolveTrialForPlayer(player, pass, opening, idx, flag, 1.0, value3).getMiss() != null) {
                        return false;
                    }
                }
                matched = true;
            }
            return matched;
        }
    }

    static void applyLabel(StaminaChallengeFeature self, String str) {
        String text = self.resolveLabelForDistance((double) StaminaChallengeFeature.timestamp / 20.0);
        int idx = StaminaChallengeFeature.tickCounterSecondary;
        int index = StaminaChallengeFeature.tickCounterPrimary;
        String text2 = text;
        NebulaChatLogger.logText("Dojo Stamina", "Stamina over after " + text2 + " s, " + str + ": " + index + " walls passed clear, " + idx + " touched");
        if (!StaminaChallengeFeature.queue.isEmpty()) {
            NebulaChatLogger.logText("Dojo Stamina", "Last moves: " + KotlinStringUtils.joinToString(StaminaChallengeFeature.queue, " | "));
        }
        StaminaChallengeFeature.queue.clear();
        self.updateState();
        StaminaChallengeFeature.enabled = false;
        StaminaChallengeFeature.blockPos = null;
        StaminaChallengeFeature.seenSet.clear();
        StaminaChallengeFeature.entries.clear();
        StaminaChallengeFeature.cacheMap.clear();
        StaminaChallengeFeature.cacheMapPrimary.clear();
        StaminaChallengeFeature.cacheMapSecondary.clear();
        StaminaChallengeFeature.dataHolderSecondary = null;
        StaminaChallengeFeature.itemsPrimary = CollectionsKt.emptyList();
        StaminaChallengeFeature.tickCounter = 1;
        StaminaChallengeFeature.distance = 10.0;
        StaminaChallengeFeature.factor = null;
        StaminaChallengeFeature.rotation = null;
        StaminaChallengeFeature.timestampPrimary = Long.MIN_VALUE;
        StaminaChallengeFeature.itemsSecondary = CollectionsKt.emptyList();
        StaminaChallengeFeature.distancePrimary = 0.0;
        StaminaChallengeFeature.dataHolderPrimary = null;
        StaminaChallengeFeature.enabledExtra = false;
        StaminaChallengeFeature.launch = null;
        StaminaChallengeFeature.countSecondary = 0;
        StaminaChallengeFeature.countFallback = -1;
        StaminaChallengeFeature.countExtra = -1;
        StaminaChallengeFeature.tickCounterPrimary = 0;
        StaminaChallengeFeature.tickCounterSecondary = 0;
        StaminaChallengeFeature.enabledSecondary = false;
    }

    static String resolveLabelForPlayer(StaminaChallengeFeature self, LocalPlayer player, DataHolderFallback dataHolderFallback) {
        int idx = Mth.floor(self.resolveDistanceForPlayer(player, dataHolderFallback.getOption()));
        int index = Mth.floor(player.getY() - (double) StaminaChallengeFeature.count);
        Integer[] intVals = new Integer[] { index, index + 1 };
        Iterable iterable = CollectionsKt.listOf(intVals);
        int index2 = 0;
        Iterator it = iterable.iterator();
        Object obj;
        obj = null;
        while (it.hasNext()) {
            Object item = it.next();
            int index3 = ((Number) item).intValue();
            if (index3 >= 0 && StaminaChallengeFeature.INSTANCE.canHandleDataHolderFallbackPrimary(dataHolderFallback, idx, index3)) {
                obj = (String) item;
                break;
            }
        }
        obj = (Integer) obj;
        if ((Integer) obj != null) {
            index2 = ((Number) obj).intValue();
            String labelPrimary = dataHolderFallback.getOption().getLabelPrimary();
            obj = "row " + index2 + " in " + labelPrimary + " column " + idx;
        } else {
            obj = null;
        }
        return ((java.lang.String)(obj));
    }

    static void applyPlayerAlt(StaminaChallengeFeature self, LocalPlayer player, StaminaChallengeFeature.DataHolderPrimary dataHolderPrimary2) {
        DataHolderFallback dataHolderFallback = dataHolderPrimary2.getDataHolderFallback();
        double value = (double) (-dataHolderPrimary2.getCount()) * self.resolveDistanceForPlayerSecondary(player, dataHolderFallback.getOption());
        boolean flag = value - 0.3 > self.resolveDistanceForCount(dataHolderFallback.getCountPrimary(), dataHolderPrimary2.getCount()) + (double) 1;
        if ((!flag || !player.onGround()) && StaminaChallengeFeature.timestamp - dataHolderPrimary2.getTimestamp() <= 40L && StaminaChallengeFeature.entries.contains(dataHolderFallback)) {
            StaminaChallengeFeature.enabledFallback = true;
            if (flag) {
                MovementController.OverrideClientInput.INSTANCE.setOverrides(false, false, false, false, false, false, false);
            } else {
                boolean matched = dataHolderPrimary2.isEnabled() && !player.onGround();
                self.applyEnabled(false, matched, !matched);
            }
        } else {
            StaminaChallengeFeature.dataHolderPrimary = null;
            int count2 = dataHolderFallback.getCount();
            long val = StaminaChallengeFeature.timestamp;
            String str = flag ? "past it" : "not past it";
            String text = self.resolveLabelForDistance(player.getX());
            String text2 = self.resolveLabelForDistance(player.getY() - (double) StaminaChallengeFeature.count);
            String text3 = self.resolveLabelForDistance(player.getZ());
            String text4 = text2;
            String text5 = text;
            String text6 = str;
            long val2 = val;
            int idx = count2;
            NebulaChatLogger.logText("Dojo Stamina", "Jump through wall " + idx + " over on tick " + val2 + ", " + text6 + ", at " + text5 + "," + text4 + " up," + text3);
            self.updateState();
        }
    }

    static void applyPlayer(StaminaChallengeFeature self, LocalPlayer player) {
        double value = player.getAttributeValue(Attributes.JUMP_STRENGTH) + (double) player.getJumpBoostPower();
        if (StaminaChallengeFeature.itemsSecondary.isEmpty() || !(Math.abs(value - StaminaChallengeFeature.distancePrimary) < 1.0E-4)) {
            StaminaChallengeFeature.distancePrimary = value;
            List listBuilder = CollectionsKt.createListBuilder();
            List list = listBuilder;
            double value2 = 0.0;
            double value3 = value;
            while (list.size() < 60) {
                value2 += value3;
                value3 = (value3 - 0.08) * 0.98;
                if (value2 <= 0.0) {
                    break;
                }
                list.add(value2);
            }
            StaminaChallengeFeature.itemsSecondary = CollectionsKt.build(listBuilder);
            String str = self.resolveLabelForDistance(value);
            long val = StaminaChallengeFeature.timestamp;
            Object value4 = ((CollectionsKt.maxOrNull(((Iterable<Comparable>)(StaminaChallengeFeature.itemsSecondary)))));
            String text = self.resolveLabelForDistance(value4 != null ? ((Double) value4) : 0.0);
            int count2 = StaminaChallengeFeature.itemsSecondary.size();
            String text2 = text;
            long val2 = val;
            String text3 = str;
            NebulaChatLogger.logText("Dojo Stamina", "Jump power " + text3 + " on tick " + val2 + ": the feet reach " + text2 + " up, " + count2 + " ticks off the floor");
        }
    }

    static StaminaChallengeFeature.TimestampHolder computeTimestampHolder(StaminaChallengeFeature self, LocalPlayer player, StaminaChallengeFeature.Option option, double doubleVal) {
        int idx = (int) Math.signum(doubleVal - self.resolveDistanceForPlayerSecondary(player, option));
        Sequence sequence = SequencesKt.mapNotNull(SequencesKt.filter(CollectionsKt.asSequence(StaminaChallengeFeature.entries), ((kotlin.jvm.functions.Function1) dataHolderFallback -> StaminaChallengeFeature.matchesOption(option, player, doubleVal, (DataHolderFallback) dataHolderFallback))), ((kotlin.jvm.functions.Function1) dataHolderFallback -> StaminaChallengeFeature.computeTimestampHolder(idx, player, doubleVal, (DataHolderFallback) dataHolderFallback)));
        Iterator it = sequence.iterator();
        Object obj;
        if (!it.hasNext()) {
            obj = null;
        } else {
            Object item = it.next();
            if (!it.hasNext()) {
                obj = item;
            } else {
                StaminaChallengeFeature.TimestampHolder timestampHolder = (StaminaChallengeFeature.TimestampHolder) item;
                long timestamp2 = timestampHolder.getTimestamp();
                do {
                    Object item2 = it.next();
                    StaminaChallengeFeature.TimestampHolder timestampHolder2 = (StaminaChallengeFeature.TimestampHolder) item2;
                    long timestamp3 = timestampHolder2.getTimestamp();
                    if (timestamp2 < timestamp3) {
                        item = item2;
                        timestamp2 = timestamp3;
                    }
                } while (it.hasNext());
                obj = item;
            }
        }
        return (StaminaChallengeFeature.TimestampHolder) obj;
    }

    static StaminaChallengeFeature.DataHolder resolveDataHolderForPlayer(StaminaChallengeFeature self, LocalPlayer player, StaminaChallengeFeature.Pass pass, StaminaChallengeFeature.Opening opening) {
        int idx = player.isSprinting() ? 0 : 1;
        StaminaChallengeFeature.Launch launch2 = null;
        StaminaChallengeFeature.Launch launch3 = null;
        int index = 0;
        HashMap map = new HashMap();
        for (int i = idx; i < 9; i++) {
            Boolean[] boolVals = new Boolean[] { false, true };
            for (boolean flag : CollectionsKt.listOf(boolVals)) {
                StaminaChallengeFeature.Trial trial = StaminaChallengeFeature.computeTrial(self, player, pass, opening, i, flag, 1.0, 0.0, 64, null);
                StaminaChallengeFeature.BlockedOption miss = trial.getMiss();
                if (miss != null) {
                    map.merge(miss, 1, ((java.util.function.BiFunction) (arg, obj) -> StaminaChallengeFeature.resolveIndexForFunction(StaminaChallengeFeature.PlusRef.INSTANCE, arg, obj)));
                } else {
                    index++;
                    StaminaChallengeFeature.Launch launch4 = new StaminaChallengeFeature.Launch(i, flag, trial.getTicks());
                    if (launch3 == null) {
                        launch3 = launch4;
                    }
                    if (launch2 == null && self.canHandlePlayer(player, pass, opening, i, flag)) {
                        launch2 = launch4;
                    }
                }
            }
        }
        return new StaminaChallengeFeature.DataHolder(launch2, launch3, index, map);
    }

    static void applyPlayer(StaminaChallengeFeature self, LocalPlayer player, StaminaChallengeFeature.DataHolderSecondary dataHolderSecondary2) {
        StaminaChallengeFeature.DataHolderPrimary dataHolderPrimary2 = StaminaChallengeFeature.dataHolderPrimary;
        if (dataHolderPrimary2 != null) {
            StaminaChallengeFeature.INSTANCE.applyPlayerAlt(player, dataHolderPrimary2);
        } else {
            StaminaChallengeFeature.Pass pass = dataHolderSecondary2.getPass();
            if (pass != null) {
                StaminaChallengeFeature.INSTANCE.applyPlayer(player, pass, dataHolderSecondary2.getPair());
            } else {
                if (StaminaChallengeFeature.enabledExtra) {
                    long val = StaminaChallengeFeature.timestamp;
                    int idx = StaminaChallengeFeature.countExtra;
                    NebulaChatLogger.logText("Dojo Stamina", "Dropped the run at wall " + idx + " on tick " + val + ", the plan changed");
                }
                StaminaChallengeFeature.enabledExtra = false;
                Pair pair = self.resolvePairForPlayer(player, dataHolderSecondary2.getPair());
                double value = ((Number) pair.component1()).doubleValue();
                double value2 = ((Number) pair.component2()).doubleValue();
                if (!self.canHandlePlayerExtra(player, value, value2)) {
                    if (self.canHandlePlayerAlt(player, (float) MathKt.roundToInt(player.getYRot() / 90.0F) * 90.0F)) {
                        self.applyPlayer(player, value, value2, dataHolderSecondary2.isEnabled(), dataHolderSecondary2.isEnabledPrimary());
                    }
                }
            }
        }
    }

    static Pair resolvePairForPlayer(StaminaChallengeFeature self, LocalPlayer player, StaminaChallengeFeature.Pass pass, int idx) {
        DataHolderFallback wall = pass.getWall();
        BlockPos pos = StaminaChallengeFeature.blockPos;
        double value = (double) StaminaChallengeFeature.timestamp + self.getDistance() + self.getDistancePrimary();
        double value2 = (double) (-idx) * self.resolveDistanceForPlayerSecondary(player, wall.getOption());
        double value3 = (double) (-idx) * ((double) (wall.getOption() == StaminaChallengeFeature.Option.X ? pos.getX() : pos.getZ()) + 0.5);
        Double score = wall.getScore();
        double value4 = score != null ? score : StaminaChallengeFeature.distance;
        double value5 = Math.abs(pass.getDistance() - self.resolveDistanceForPlayer(player, wall.getOption()));
        double value6 = value5 <= 0.15 ? 0.0 : self.resolveDistanceForPlayer(player, wall.getOption().getOption(), pass.getDistance(), 0.28) + (double) (value5 > 1.2 ? 20 : 0);
        double value7 = self.computeDistance(wall, idx, value, value4) - 0.3 - 5.0 - value6 / value4;
        double value8 = Math.min(value2, Math.min(value3, value7));
        for (DataHolderFallback dataHolderFallback : ((Iterable<DataHolderFallback>)(StaminaChallengeFeature.entries))) {
            if (dataHolderFallback.getOption() == wall.getOption() && !dataHolderFallback.isEnabledPrimary() && self.computeCount(dataHolderFallback) == -idx && self.resolveWindowForPlayer(player, dataHolderFallback) != null) {
                int index = -idx;
                Double score2 = dataHolderFallback.getScore();
                double value9 = -self.computeDistance(dataHolderFallback, index, value, score2 != null ? score2 : value4) + 0.3 + 2.0;
                value8 = Math.max(value8, value9);
            }
        }
        IntRange intRange2 = wall.getOption() == StaminaChallengeFeature.Option.X ? StaminaChallengeFeature.intRange : StaminaChallengeFeature.intRangePrimary;
        double value10 = RangesKt.coerceIn((double) (-idx) * value8, (double) intRange2.getFirst() + 1.5, (double) (intRange2.getLast() + 1) - 1.5);
        return wall.getOption() == StaminaChallengeFeature.Option.X ? TuplesKt.to(value10, pass.getDistance()) : TuplesKt.to(pass.getDistance(), value10);
    }
}
