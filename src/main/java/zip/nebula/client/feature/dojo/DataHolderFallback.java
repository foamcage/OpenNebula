package zip.nebula.client.feature.dojo;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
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

public final class DataHolderFallback {

        public final int count;

        public final StaminaChallengeFeature.Option option;

        public int countPrimary;

        public long timestamp;

        public int countSecondary;

        public int countFallback;

        public boolean enabled;

        public boolean enabledPrimary;

        public String label;

        public String labelPrimary;

        public double distance;

        public double distancePrimary;

        public boolean enabledSecondary;

        public int countExtra;

        public Map lookupMap;

        public final ArrayDeque queue;

        public final boolean isEnabledSecondary() {
            return this.enabledSecondary;
        }

        public final StaminaChallengeFeature.Option getOption() {
            return this.option;
        }

        public final void setEnabledSecondary(boolean enabledSecondary2) {
            this.enabledSecondary = enabledSecondary2;
        }

        public final Double getScore() {
            if (this.queue.size() < 2) {
                return null;
            } else {
                Pair pair = (Pair) this.queue.first();
                long val = ((Number) pair.component1()).longValue();
                int idx = ((Number) pair.component2()).intValue();
                Pair pair2 = (Pair) this.queue.last();
                long val2 = ((Number) pair2.component1()).longValue();
                int index = ((Number) pair2.component2()).intValue();
                return (double) (val2 - val) / (double) Math.abs(index - idx);
            }
        }

        public final void setDistance(double distance2) {
            this.distance = distance2;
        }

        public final void setDistancePrimary(double distancePrimary2) {
            this.distancePrimary = distancePrimary2;
        }

        public final int getCountPrimary() {
            return this.countPrimary;
        }

        public final ArrayDeque getQueue() {
            return this.queue;
        }

        public final Map getLookupMap() {
            return this.lookupMap;
        }

        public final long getTimestamp() {
            return this.timestamp;
        }

        public final void setCountSecondary(int countSecondary2) {
            this.countSecondary = countSecondary2;
        }

        public final int getCountSecondary() {
            return this.countSecondary;
        }

        public final boolean isEnabledPrimary() {
            return this.enabledPrimary;
        }

        public final int getCountExtra() {
            return this.countExtra;
        }

        public final boolean isEnabled() {
            return this.enabled;
        }

        public final void setLookupMap(Map lookupMap2) {
            this.lookupMap = lookupMap2;
        }

        public final void setLabelPrimary(String labelPrimary2) {
            this.labelPrimary = labelPrimary2;
        }

        public final double getDistance() {
            return this.distance;
        }

        public final String getLabel() {
            return this.label;
        }

        public final void setTimestamp(long timestamp2) {
            this.timestamp = timestamp2;
        }

        public final void setCountExtra(int countExtra2) {
            this.countExtra = countExtra2;
        }

        public DataHolderFallback(int count2, StaminaChallengeFeature.Option option2, int countPrimary2, long timestamp2) {
            this.count = count2;
            this.option = option2;
            this.countPrimary = countPrimary2;
            this.timestamp = timestamp2;
            this.distance = Double.MAX_VALUE;
            this.distancePrimary = -Double.MAX_VALUE;
            this.queue = new ArrayDeque();
        }

        public final int getCountFallback() {
            return this.countFallback;
        }

        public final void setEnabled(boolean enabled2) {
            this.enabled = enabled2;
        }

        public final void setLabel(String label2) {
            this.label = label2;
        }

        public final void setCountPrimary(int countPrimary2) {
            this.countPrimary = countPrimary2;
        }

        public final void setCountFallback(int countFallback2) {
            this.countFallback = countFallback2;
        }

        public final double getDistancePrimary() {
            return this.distancePrimary;
        }

        public final void setEnabledPrimary(boolean enabledPrimary2) {
            this.enabledPrimary = enabledPrimary2;
        }

        public final String getLabelPrimary() {
            return this.labelPrimary;
        }

        public final int getCount() {
            return this.count;
        }
    }
