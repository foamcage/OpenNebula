package zip.nebula.client.feature.dungeonsolvers.puzzle;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.jvm.internal.Ref.IntRef;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCheckmark;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonSwapQueue;
import zip.nebula.client.feature.dungeonutils.room.RoomTransform;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.world.MixinMultiPlayerGameMode;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.ActionBarStatsParser;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockPredictionHelper;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.client.multiplayer.prediction.PredictiveAction;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

public final class IceStepHistory {
      public final ArrayDeque index = new ArrayDeque();
      public int sentAt;
      public Integer mana;

      public final int getSentAt() {
         return this.sentAt;
      }

      public final Integer findBestStepHistory() {
         IceStepHistory.Hop hop = (IceStepHistory.Hop)this.index.firstOrNull();
         return hop != null ? hop.getIndex() : null;
      }

      public final int getStepHistory() {
         Iterable index2 = this.index;
         int idx = 0;

         for (Object item : index2) {
            IceStepHistory.Hop hop = (IceStepHistory.Hop)item;
            int mana2 = hop.getMana();
            idx += mana2;
         }

         return idx;
      }

      public final boolean hasStepHistory(int idx, int offset, boolean flag, int step) {
         if (this.sentAt < idx) {
            boolean matched;
            if (this.mana != null) {
               int index2 = this.mana.intValue();
               matched = offset - index2 >= (flag ? 1 : RangesKt.coerceAtLeast(step, 1));
            } else {
               matched = true;
            }

            if (matched && (!flag || this.index.isEmpty())) {
               return true;
            }
         }

         return false;
      }

      public final void handleStepHistory(int mana2, long longVal, int idx) {
         ArrayDeque index2 = this.index;
         this.sentAt++;
         index2.addLast(new IceStepHistory.Hop(this.sentAt, longVal, idx));
         this.mana = mana2;
      }

      public final void updateStepHistory() {
         this.index.removeFirst();
      }

      public final boolean findBestStepHistory(long longVal) {
         IceStepHistory.Hop hop = (IceStepHistory.Hop)this.index.firstOrNull();
         boolean flag;
         if (hop != null) {
            IceStepHistory.Hop hop2 = hop;
            flag = longVal - hop2.getSentAt() > 3000000000L;
         } else {
            flag = false;
         }

         return flag;
      }

      public final void resetStepHistory() {
         this.index.clear();
         this.sentAt = 0;
         this.mana = null;
      }

      public static final class Hop {
         public final int index;
         public final long sentAt;
         public final int mana;

         public Hop(int index2, long sentAt2, int mana2) {
            this.index = index2;
            this.sentAt = sentAt2;
            this.mana = mana2;
         }

         public final int getIndex() {
            return this.index;
         }

         public final long getSentAt() {
            return this.sentAt;
         }

         public final int getMana() {
            return this.mana;
         }

         @Override
         public String toString() {
            int mana2 = this.mana;
            long sentAt2 = this.sentAt;
            int index2 = this.index;
            return "Hop(index=" + index2 + ", sentAt=" + sentAt2 + ", mana=" + mana2 + ")";
         }

         @Override
         public int hashCode() {
            int idx = Integer.hashCode(this.index);
            idx = idx * 31 + Long.hashCode(this.sentAt);
            return idx * 31 + Integer.hashCode(this.mana);
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof IceStepHistory.Hop)) {
               return false;
            } else {
               IceStepHistory.Hop hop = (IceStepHistory.Hop)other;
               if (this.index != hop.index) {
                  return false;
               } else {
                  return !(this.sentAt != hop.sentAt) && (this.mana == hop.mana);
               }
            }
         }
      }
   }
