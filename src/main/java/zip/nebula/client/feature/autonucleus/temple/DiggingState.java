package zip.nebula.client.feature.autonucleus.temple;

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
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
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
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Vec3i;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.StainedGlassPaneBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.failsafes.reaction.BlocksNotBreakingFailsafeFeature;
import zip.nebula.client.feature.mining.BlockMiningController;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.powder.PowderMacroLogger;
import zip.nebula.client.feature.routes.engine.ObstacleRenderingFeature;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.grid.BlockStateTableSerializer;
import zip.nebula.client.util.pathfinding.etherwarp.EtherwarpExecutorTask;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SurfaceInfo;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.setup.LobbySetupFeature;
import zip.nebula.client.feature.autonucleus.setup.NucleusItemHelper;
import zip.nebula.client.feature.autonucleus.setup.NucleusNpcTalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusPathWalkStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusRetrieveItemStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteValidator;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskQueue;
import zip.nebula.client.feature.autonucleus.setup.NucleusTaskStep;
import zip.nebula.client.feature.autonucleus.setup.NucleusTravelFallback;
import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointRole;

public final class DiggingState extends NucleusTaskStep {
      public static final DiggingState.Companion COMPANION = new DiggingState.Companion(null);
      public final String text;
      public final Function0 callback;
      public final MacroTravelSettings travelMode;
      public final Function0 secondaryCallback;
      public final boolean enabled;
      public final Function0 altCallback;
      public final boolean secondaryEnabled;
      public final Function0 fallbackCallback;
      public final Function0 extraCallback;
      public List items;
      public int count;
      public Set entries;
      public Vec3 position;
      public BlockPos blockPos;
      public Vec3 secondaryPosition;
      public int secondaryCount;
      public Set secondaryEntries;
      public boolean altEnabled;
      public int altCount;
      public int fallbackCount;
      public int extraCount;
      public final HashMap lookupMap;
      public final HashSet trackedSet;
      public BlockPos secondaryBlockPos;
      public BlockPos altBlockPos;
      public final HashMap secondaryLookupMap;
      public final NucleusTravelFallback nucleusTravelFallback;
      public boolean fallbackEnabled;
      public final HashSet secondaryTrackedSet;
      public Vec3 altPosition;
      public final CooldownTimer cooldownTimer;
      public int auxCount;
      public boolean extraEnabled;
      public BlockPos fallbackBlockPos;
      public final CooldownTimer secondaryCooldownTimer;
      public final CooldownTimer altCooldownTimer;
      public boolean auxEnabled;
      public BlockPos extraBlockPos;
      public final CooldownTimer fallbackCooldownTimer;
      public final HashMap altLookupMap;
      public final CooldownTimer extraCooldownTimer;
      public RotationHandle entry;
      public boolean extendedEnabled;
      public String secondaryText;
      public final CooldownTimer auxCooldownTimer;
      public int extendedCount;
      public static final long TIMEOUT_DURATION = DurationKt.toDuration(4, DurationUnit.SECONDS);
      public static final List secondaryItems;
      public static final long timestamp;
      public static final long secondaryTimestamp;
      public static final long altTimestamp;
      public static final long fallbackTimestamp;
      public static final long extraTimestamp;
      public static final long auxTimestamp;
      public static final List altItems;
      public static final List fallbackItems;
      public static final List extraItems;

      public DiggingState(String text2, Function0 callback2, MacroTravelSettings travelMode2, Function0 secondaryCallback2, boolean enabled2, Function0 altCallback2, boolean secondaryEnabled2, Function0 fallbackCallback2, Function0 extraCallback2) {
         super("Digging to " + text2);
         this.text = text2;
         this.callback = callback2;
         this.travelMode = travelMode2;
         this.secondaryCallback = secondaryCallback2;
         this.enabled = enabled2;
         this.altCallback = altCallback2;
         this.secondaryEnabled = secondaryEnabled2;
         this.fallbackCallback = fallbackCallback2;
         this.extraCallback = extraCallback2;
         this.items = CollectionsKt.emptyList();
         this.entries = SetsKt.emptySet();
         this.secondaryEntries = SetsKt.emptySet();
         this.lookupMap = new HashMap();
         this.trackedSet = new HashSet();
         this.secondaryLookupMap = new HashMap();
         this.nucleusTravelFallback = new NucleusTravelFallback(((kotlin.jvm.functions.Function1) str -> DiggingState.resolveWalk(this, (java.lang.String) str)));
         this.secondaryTrackedSet = new HashSet();
         this.cooldownTimer = new CooldownTimer(TIMEOUT_DURATION);
         this.secondaryCooldownTimer = new CooldownTimer(KotlinStdlib.durationZero());
         this.altCooldownTimer = new CooldownTimer(timestamp);
         this.fallbackCooldownTimer = new CooldownTimer(secondaryTimestamp);
         this.altLookupMap = new HashMap();
         this.extraCooldownTimer = new CooldownTimer(altTimestamp);
         this.auxCooldownTimer = new CooldownTimer(fallbackTimestamp);
      }

      public DiggingState(
         String str,
         Function0 action,
         MacroTravelSettings macroTravelSettings,
         Function0 action2,
         boolean flag,
         Function0 action3,
         boolean flag2,
         Function0 action4,
         Function0 action5,
         int idx,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((idx & 16) != 0) {
            flag = false;
         }

         if ((idx & 32) != 0) {
            action3 = null;
         }

         if ((idx & 64) != 0) {
            flag2 = false;
         }

         if ((idx & 128) != 0) {
            action4 = null;
         }

         if ((idx & 256) != 0) {
            action5 = null;
         }

         this(str, action, macroTravelSettings, action2, flag, action3, flag2, action4, action5);
      }

      @Override
      public void onStepStart() {
      Object obj = null;
      Object item7 = null;
      Vec3 vec = null;
      Object item8 = null;
         TempleSkipController.updateTempleSkip(TempleSkipController.INSTANCE, (BlockPos)this.secondaryCallback.invoke());
         LocalPlayer player = MinecraftAccessor.getPlayer();
         BlockPos pos2 = (BlockPos)this.callback.invoke();
         BlockPos pos3 = pos2 != null ? pos2.below() : null;
         Double etherwarpRange = RaycastUtil.INSTANCE.getEtherwarpRange();
         if (this.altCallback != null && player != null && pos3 != null && etherwarpRange != null && ((this.travelMode != null) && (this.travelMode.isState()))) {
            BlockPos pos4 = player.blockPosition();
            Vec3 vec2 = Vec3.atCenterOf(pos3);
            pos2 = (BlockPos)this.altCallback.invoke();
            if (pos2 == null) {
               pos2 = pos4;
            }

            Vec3 vec3 = Vec3.atBottomCenterOf(pos2).add(0.0, 1.27, 0.0);
            double value = vec3.distanceTo(vec2) - etherwarpRange + 3.0;
            Vec3 vec4 = value <= 0.0 ? vec3 : vec3.add(new Vec3(vec2.x - vec3.x, 0.0, vec2.z - vec3.z).normalize().scale(value));
            Vec3 vec5 = player.position().add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player, null, 1, null), 0.0);
            BlockPos pos5 = BlockPos.containing(vec4).below();
            Iterable iterable = BlockPos.betweenClosed(pos5.offset(-3, -1, -3), pos5.offset(3, 1, 3));
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            int idx = 0;

            for (Object item : iterable) {
               BlockPos pos6 = (BlockPos)item;
               list.add(pos6.immutable());
            }

            iterable = (List)list;
            list = new ArrayList();
            idx = 0;

            for (Object item2 : iterable) {
               BlockPos pos7 = (BlockPos)item2;
               if (COMPANION.matchesBlockPosSecondary(pos7.below()) && COMPANION.matchesBlockPos(pos7) && COMPANION.matchesBlockPos(pos7.above())) {
                  list.add(item2);
               }
            }

            iterable = (List)list;
            List list2 = CollectionsKt.sortedWith(iterable, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
            BlockPos cmpPos = (BlockPos)_cmpA1;
            Comparable cmpComparable = cmpPos.distSqr((pos5));
            cmpPos = (BlockPos)_cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            return ComparisonsKt.compareValues(cmpComparable2, cmpPos.distSqr((pos5)));
         }));
            Function1 callback2 = pos -> DiggingState.matchesBlockPos(pos4, player, (BlockPos) pos);
            Vec3 vec6;
            if (vec5.distanceTo(vec2) < etherwarpRange - 1.0
               && Rotation.Companion.applyWithDefaults(Rotation.COMPANION, pos3, vec5, false, 0.0, 0.0F, 28, null) != null) {
               vec6 = player.position();
            } else {
               Iterable iterable2 = list2;
               idx = 0;
               Iterator it = iterable2.iterator();

               obj = null;
               while (it.hasNext()) {

                  Object item9 = it.next();
                  BlockPos pos8 = (BlockPos)item9;
                  Iterable iterable3 = fallbackItems;
                  boolean matched;
                  if (iterable3 instanceof Collection && ((Collection)iterable3).isEmpty()) {
                     matched = true;
                  } else {
                     Iterator it2 = iterable3.iterator();

                     matched = true;
                     while (it2.hasNext()) {

                        Object item10 = it2.next();
                        Vec3 vec7 = (Vec3)item10;
                        Vec3 vec8 = Vec3.atBottomCenterOf(pos8).add(vec7).add(0.0, 1.27, 0.0);
                        if (!(vec8.distanceTo(vec2) < etherwarpRange - 1.0)
                           || !RaycastUtil.canEtherwarpToBlockDefault(
                              RaycastUtil.INSTANCE, Rotation.COMPANION.resolveRotationSecondary(vec2, vec8), pos3, vec8, 0.0F, 8, null
                           )) {
                           matched = false;
                           break;
                        }
                     }
                  }

                  if (matched && (Boolean)callback2.invoke(pos8)) {
                     obj = item9;
                     break;
                  }
               }

               BlockPos pos9 = (BlockPos)obj;
               if (pos9 != null) {
                  Vec3i vec3i = pos9;
                  vec6 = Vec3.atBottomCenterOf(vec3i);
               } else {
                  vec6 = null;
               }
            }

            Vec3 vec9 = vec6;
            Vec3 vec10;
            if (value <= 0.0) {
               vec10 = null;
            } else {
               Iterable iterable4 = CollectionsKt.take(list2, 6);
               Iterator it3 = iterable4.iterator();

               item7 = null;
               while (it3.hasNext()) {
                     Object item11 = it3.next();
                     if (!(Boolean)callback2.invoke(item11)) {
                        continue;
                     }

                     item7 = item11;
                     break;
                  }

               pos2 = (BlockPos)item7;
               if ((BlockPos)item7 != null) {
                  Vec3i vec3i2 = pos2;
                  vec10 = Vec3.atBottomCenterOf(vec3i2);
               } else {
                  vec10 = null;
               }
            }

            Vec3 vec11 = vec10;
            Vec3 vec12 = vec9;
            if (vec9 == null) {
               vec12 = vec11;
            }

            label233: {
               if (vec12 != null) {
                  vec = vec12.add(0.0, 1.27, 0.0);
                  if (vec != null) {
                     break label233;
                  }
               }

               vec = vec4;
            }

            Vec3 vec13 = vec;
            this.position = vec13;
            this.blockPos = pos3;
            this.secondaryPosition = vec9;
            idx = (int)Math.ceil(vec13.distanceTo(vec2) / 0.2);
            Iterable iterable5 = secondaryItems;
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable5, 10));

            for (Object item3 : iterable5) {
               Vec3 vec14 = (Vec3)item3;
               list3.add(TuplesKt.to(vec13.add(vec14), vec2.add(vec14)));
            }

            Collection collection = (List)list3;
            iterable5 = fallbackItems;
            Collection collection2 = collection;
            list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable5, 10));

            for (Object item4 : iterable5) {
               Vec3 vec15 = (Vec3)item4;
               list3.add(TuplesKt.to(vec13.add(vec15), vec2));
            }

            List list4 = CollectionsKt.plus(collection2, (List)list3);
            iterable5 = list4;
            Collection set = new HashSet();

            for (Object item5 : iterable5) {
               Pair pair = (Pair)item5;
               Vec3 vec16 = (Vec3)pair.component1();
               Vec3 vec17 = (Vec3)pair.component2();
               Iterable intRange = new IntRange(0, idx);
               Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
               Iterator it4 = intRange.iterator();

               while (it4.hasNext()) {
                  int index = ((IntIterator)it4).nextInt();
                  list5.add(BlockPos.containing(vec16.lerp(vec17, (double)index / (double)idx)));
               }

               Iterable iterable6 = (List)list5;
               CollectionsKt.addAll(set, iterable6);
            }

            boolean matched2;
            label204: {
               Set set2 = (Set)set;
               BlockPos[] posArr = new BlockPos[]{pos3, BlockPos.containing(vec13).below(2)};
               this.secondaryEntries = SetsKt.minus(set2, SetsKt.setOf(posArr));
               item8 = this;
               if (vec9 == null) {
                  iterable5 = this.secondaryEntries;
                  DiggingState.Companion companion = COMPANION;
                  boolean matched3;
                  if (iterable5 instanceof Collection && ((Collection)iterable5).isEmpty()) {
                     matched3 = false;
                  } else {
                     Iterator it5 = iterable5.iterator();

                     matched3 = false;
                     while (it5.hasNext()) {

                        Object item12 = it5.next();
                        BlockPos pos10 = (BlockPos)item12;
                        if (companion.matchesBlockPosAlt(pos10)) {
                           matched3 = true;
                           break;
                        }
                     }
                  }

                  boolean matched4 = matched3;
                  item8 = this;
                  if (matched4) {
                     matched2 = true;
                     break label204;
                  }
               }

               matched2 = false;
            }

            ((DiggingState) item8).altEnabled = matched2;
            String stepName2 = this.getStepName();
            String str = PowderMacroLogger.INSTANCE.resolveVarGetY(pos3);
            String text2 = PowderMacroLogger.INSTANCE.resolveText(vec13);
            String text3 = vec9 == null ? "not in view" : "in view from " + PowderMacroLogger.INSTANCE.resolveText(vec9);
            iterable5 = this.secondaryEntries;
            DiggingState.Companion companion2 = COMPANION;
            String text4 = text3;
            String text5 = text2;
            String text6 = str;
            String text7 = stepName2;
            int index2;
            if (iterable5 instanceof Collection && ((Collection)iterable5).isEmpty()) {
               index2 = 0;
            } else {
               int index3 = 0;

               for (Object item6 : iterable5) {
                  BlockPos pos11 = (BlockPos)item6;
                  if (companion2.matchesBlockPosAlt(pos11)) {
                     if (++index3 < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               index2 = index3;
            }

            int index4 = index2;
            int count2 = this.secondaryEntries.size();
            NebulaChatLogger.logText(
               text7, "Etherwarp onto " + text6 + " from " + text5 + ", " + text4 + ", " + index4 + " blocks of " + count2 + " in its way to mine"
            );
         }

         if (this.secondaryPosition == null) {
            this.shouldStateReady();
         }
      }

      boolean shouldStateReady() {
        return DiggingStateTasks.shouldStateReady(this);
    }

      List resolveCount() {
         LinkedHashMap map = new LinkedHashMap();
         int idx = this.count + 1;
         int lastIndex = CollectionsKt.getLastIndex(this.items);
         for (; idx <= lastIndex; idx++) {
               BlockPos pos = (BlockPos)this.items.get(idx - 1);
               Iterable iterable = COMPANION.resolveItems(pos, (BlockPos)this.items.get(idx));
               DiggingState.Companion companion = COMPANION;
               Collection list = new ArrayList();

               for (Object item : iterable) {
                  BlockPos pos2 = (BlockPos)item;
                  if (companion.matchesBlockPosAlt(pos2)) {
                     list.add(item);
                  }
               }

               iterable = (List)list;

               for (Object item2 : iterable) {
                  BlockPos pos3 = (BlockPos)item2;
                  map.putIfAbsent(pos3, new DiggingState.SecondaryPositionState(pos3, pos, false));
               }

               BlockPos pos4 = ((BlockPos)this.items.get(idx)).below();
               DiggingState.Companion companion2 = COMPANION;
               BlockPos pos5 = companion2.matchesBlockPos(pos4) ? pos4 : null;
               if (pos5 != null) {
                  BlockPos pos6 = pos5;
                  if (((BlockPos)this.items.get(idx)).getY() > pos.getY() && COMPANION.matchesBlockPosExtra(pos6)) {
                     BlockPos pos7 = pos6.below();
                     DiggingState.Companion companion3 = COMPANION;
                     pos5 = companion3.matchesBlockPos(pos7) ? pos7 : null;
                     if (pos5 != null) {
                        BlockPos pos8 = pos5;
                        DiggingState.SecondaryPositionState secondaryPositionState = (DiggingState.SecondaryPositionState)map.putIfAbsent(
                           pos8, new DiggingState.SecondaryPositionState(pos8, pos, true)
                        );
                     }
                  }

                  DiggingState.SecondaryPositionState secondaryPositionState2 = (DiggingState.SecondaryPositionState)map.putIfAbsent(
                     pos6, new DiggingState.SecondaryPositionState(pos6, pos, true)
                  );
               }

         }

         BlockPos pos9 = (BlockPos)CollectionsKt.last(this.items);
         if (this.fallbackCallback != null) {
            BlockPos pos10 = (BlockPos)this.fallbackCallback.invoke();
            if (pos10 != null) {
               BlockPos pos11 = pos10;
               pos10 = !COMPANION.matchesBlockPos(pos11)
                     && !TempleSkipController.getTrackedSet().contains(pos11)
                     && COMPANION.matchesBlock(COMPANION.resolveBlockState(pos11).getBlock())
                  ? pos11
                  : null;
               if (pos10 != null) {
                  BlockPos pos12 = pos10;
                  DiggingState.SecondaryPositionState secondaryPositionState3 = (DiggingState.SecondaryPositionState)map.putIfAbsent(
                     pos12, new DiggingState.SecondaryPositionState(pos12, pos9, false)
                  );
               }
            }
         }

         if (this.extraCallback != null) {
            List list2 = (List)this.extraCallback.invoke();
            if (list2 != null) {
               Iterable iterable2 = list2;
               Collection list3 = new ArrayList();

               for (Object item3 : iterable2) {
                  TempleSkipController.PositionState positionState = (TempleSkipController.PositionState)item3;
                  if (COMPANION.matchesBlockPos(positionState.getBlockPos()) && !this.trackedSet.contains(positionState.getBlockPos())) {
                     list3.add(item3);
                  }
               }

               iterable2 = (List)list3;

               for (Object item4 : iterable2) {
                  TempleSkipController.PositionState positionState2 = (TempleSkipController.PositionState)item4;
                  map.putIfAbsent(positionState2.getBlockPos(), new DiggingState.SecondaryPositionState(positionState2.getBlockPos(), pos9, true, !positionState2.isEnabled()));
               }
            }
         }

         Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
         Iterable secondaryEntries2 = this.secondaryEntries;
         Collection list4 = new ArrayList();

         for (Object item5 : secondaryEntries2) {
            BlockPos pos13 = (BlockPos)item5;
            if (!map.containsKey(pos13) && COMPANION.matchesBlockPosAlt(pos13) && Vec3.atCenterOf(pos13).closerThan(eyePosition, 4.5)) {
               list4.add(item5);
            }
         }

         secondaryEntries2 = (List)list4;
         list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(secondaryEntries2, 10));

         for (Object item6 : secondaryEntries2) {
            BlockPos pos14 = (BlockPos)item6;
            list4.add(new DiggingState.SecondaryPositionState(pos14, (BlockPos)this.items.get(this.count), false, false, false, 16, null));
         }

         List list5 = (List)list4;
         return CollectionsKt.plus(list5, map.values());
      }

      @Override
      public void onChatMessage(String str) {
         if (str.startsWith("A magical force surrounding this area prevents you from breaking blocks!")
            && this.extraBlockPos != null) {
            this.extendedEnabled = true;
         }
      }

      void recordSecondaryText(BlockPos pos, String str, boolean flag) {
         TempleSkipController.getTrackedSet().add(pos);
         this.secondaryText = str + " " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos);
         if (flag) {
            TempleSkipController.getEntriesMap()
               .merge(
                  BlockPos.asLong(pos.getX(), 0, pos.getZ()),
                  pos.getY(),
                  ((java.util.function.BiFunction) (arg, obj) -> DiggingState.resolveCount(((kotlin.jvm.functions.Function2) (objVal, obj2) -> Math.max((KotlinReflectBridge.unboxInt(objVal)), (KotlinReflectBridge.unboxInt(obj2)))), arg, obj))
               );
            BlocksNotBreakingFailsafeFeature.INSTANCE.resetDetector();
            if (this.altEnabled && this.secondaryEntries.contains(pos)) {
               this.fallbackCount++;
               if (this.fallbackCount >= 3) {
                  NebulaChatLogger.logText(
                     this.getStepName(), "Hypixel refused " + this.fallbackCount + " blocks in the etherwarp's view, on to " + this.text + " without it"
                  );
                  this.altEnabled = false;
               }
            }
         }
      }

      public static void invokeWithDefaults(DiggingState diggingState, BlockPos pos, String str, boolean flag, int idx, Object obj) {
         if ((idx & 4) != 0) {
            flag = false;
         }

         diggingState.recordSecondaryText(pos, str, flag);
      }

      @Override
      public void tickStep() {
        DiggingStateTasks.tickStep(this);
    }

      void updateNucleusTravel(DiggingState.SecondaryPositionState secondaryPositionState, int idx) {
         this.nucleusTravelFallback.updateBlockPos();
         this.fallbackBlockPos = null;
         this.altCooldownTimer.reset();
         this.extraCount = 0;
         this.updateEntry();
         if (!Objects.equals(this.extraBlockPos, secondaryPositionState.getBlockPos())) {
            if (KotlinReflectBridge.unboxInt(this.altLookupMap.merge(secondaryPositionState.getBlockPos(), 1, ((java.util.function.BiFunction) (arg, obj) -> DiggingState.resolveCountAlt(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj)))) > 6) {
               invokeWithDefaults(this, secondaryPositionState.getBlockPos(), "kept starting over on", false, 4, null);
               return;
            }

            String stepName2 = this.getStepName();
            String str = PowderMacroLogger.INSTANCE.resolveVarGetY(secondaryPositionState.getBlockPos());
            String text2 = WorldUtils.getBlockStateOrCached(secondaryPositionState.getBlockPos()).getBlock().getName().getString();
            String text3 = str;
            NebulaChatLogger.logText(stepName2, "Mining " + text3 + " (" + text2 + "), " + idx + " left");
            this.fallbackCooldownTimer.reset();
         }

         this.extraBlockPos = secondaryPositionState.getBlockPos();
         Integer index = MiningMacroFeature.INSTANCE.getIndex();
         if (index != null) {
            int index2 = index;
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, index2, "Auto Nucleus Dig", null, 4, null);
            if (HotbarSlotStack.INSTANCE.isState()) {
               BlockMiningController.INSTANCE
                  .applyBlockPos(
                     secondaryPositionState.getBlockPos(),
                     new BlockMiningController.MiningSettings(4.5, 0.4)
                  );
            }
         } else {
            this.updateText("pickaxe or drill", ((kotlin.jvm.functions.Function1) (_a0) -> TempleSkipController.canHandleTempleSkipAlt((TempleSkipController)(TempleSkipController.INSTANCE), ((ItemStack) _a0))));
         }
      }

      void updateNucleusTravelAlt(DiggingState.SecondaryPositionState secondaryPositionState, DiggingState.PositionState positionState) {
         this.nucleusTravelFallback.updateBlockPos();
         this.fallbackBlockPos = null;
         this.altCooldownTimer.reset();
         this.updateExtraBlock();
         if (this.secondaryBlockPos != null) {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, false, null, null, null, null, true, null, 94, null);
         }

         Iterable intRange = new IntRange(0, 8);
         int idx = 0;
         Iterator it = intRange.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               int index = ((Number)item).intValue();
               if (!TempleSkipController.canHandleTempleSkipAltAlt(TempleSkipController.INSTANCE, MinecraftAccessor.getPlayer().getInventory().getItem(index))) {
                  continue;
               }

               obj = item;
               break;
            }

         Integer intVal = (Integer)obj;
         if (intVal != null) {
            HotbarSlotStack.invokeWithDefaults(HotbarSlotStack.INSTANCE, intVal, "Auto Nucleus Dig", null, 4, null);
            this.entry = RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               new BlockAim(positionState.getBlockPos(), positionState.getPosition(), 4.5),
               TempleSkipController.getEntry(),
               false,
               4,
               null
            );
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            obj = hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null;
            if (hitResult instanceof BlockHitResult) {
               BlockHitResult blockHitResult = (BlockHitResult)obj;
               if (Objects.equals(blockHitResult.getBlockPos(), positionState.getBlockPos())
                  && blockHitResult.getDirection() == positionState.getDirection()
                  && HotbarSlotStack.INSTANCE.isState()
                  && this.extraCooldownTimer.hasElapsed(true)) {
                  idx = ((Number)this.lookupMap.merge(secondaryPositionState.getBlockPos(), 1, ((java.util.function.BiFunction) (arg, obj3) -> DiggingState.resolveCountFallback(((kotlin.jvm.functions.Function2) (objVal, obj2) -> (KotlinReflectBridge.unboxInt(objVal)) + (KotlinReflectBridge.unboxInt(obj2))), arg, obj3))))
                     .intValue();
                  if (idx > 3) {
                     if (secondaryPositionState.isAltEnabled()) {
                        this.trackedSet.add(secondaryPositionState.getBlockPos());
                     } else {
                        invokeWithDefaults(this, secondaryPositionState.getBlockPos(), "Hypixel took back the block placed at", false, 4, null);
                     }
                  } else {
                     obj = this.getStepName();
                     String str = PowderMacroLogger.INSTANCE.resolveVarGetY(secondaryPositionState.getBlockPos());
                     String text2 = positionState.getDirection().name().toLowerCase(Locale.ROOT);
                     String text3 = PowderMacroLogger.INSTANCE.resolveVarGetY(positionState.getBlockPos());
                     String text4 = text2;
                     String text5 = str;
                     NebulaChatLogger.logText((String)obj, "Placing " + text5 + " on the " + text4 + " of " + text3 + ", click " + idx);
                     PlayerInteractionUtil.interactBlockDefault(blockHitResult, null, 2, null);
                  }
               }
            }
         } else {
            intRange = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
            boolean flag;
            if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
               flag = false;
            } else {
               Iterator it2 = intRange.iterator();

               flag = false;
               while (it2.hasNext()) {

                  Object item2 = it2.next();
                  ItemStack stack = (ItemStack)item2;
                  if (TempleSkipController.canHandleTempleSkipAltAlt(TempleSkipController.INSTANCE, stack)) {
                     flag = true;
                     break;
                  }
               }
            }

            if (flag) {
               this.updateText("cobblestone", ((kotlin.jvm.functions.Function1) (_a0) -> TempleSkipController.canHandleTempleSkipAltAlt((TempleSkipController)(TempleSkipController.INSTANCE), ((ItemStack) _a0))));
            } else {
               this.secondaryText = "out of cobblestone";
            }
         }
      }

      void updateText(String str, Function1 callback2) {
         Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
         boolean flag;
         if (itemsFallback instanceof Collection && ((Collection)itemsFallback).isEmpty()) {
            flag = true;
         } else {
            Iterator it = itemsFallback.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               if ((Boolean)callback2.invoke(obj)) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            this.abortStepWithReset("The temple skip takes a " + str + ", there's none in your inventory.");
         } else {
            Integer intVal = NucleusItemHelper.INSTANCE.resolveCount(((kotlin.jvm.functions.Function1) (_a0) -> ((TempleSkipController)(TempleSkipController.INSTANCE)).matchesItemStackExtra(((ItemStack) _a0))));
            if (intVal != null) {
               int idx = intVal;
               NebulaChatLogger.logText(this.getStepName(), "Moving the " + str + " to hotbar slot " + (idx + 1));
               this.updateDiggingState();
               this.nucleusTravelFallback.updateBlockPos();
               this.auxEnabled = true;
               InventoryTaskManager.invokeWithDefaults(
                  InventoryTaskManager.INSTANCE,
                  new InventoryTaskManager.Contract.ActionEntry(callback2),
                  idx,
                  0,
                  false,
                  ((kotlin.jvm.functions.Function1) boolVal -> DiggingState.resolveAuxEnabled(this, str, ((java.lang.Boolean) boolVal).booleanValue())),
                  12,
                  null
               );
            } else {
               this.abortStepWithReset("No hotbar slot for the " + str + ", every one holds something the run needs.");
            }
         }
      }

      DiggingState.PositionState resolveEntry(BlockPos pos) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player.getBoundingBox().intersects(new AABB(pos))) {
            return null;
         } else {
            Vec3 eyePosition = player.getEyePosition();

            for (Direction direction : ((Iterable<Direction>)(DiggingState.Entry.enumEntries))) {
               BlockPos pos2 = pos.relative(direction.getOpposite());
               if (COMPANION.matchesBlockPosSecondary(pos2)) {
                  Vec3 vec = Vec3.atCenterOf(pos2).add((double)direction.getStepX() * 0.5, (double)direction.getStepY() * 0.5, (double)direction.getStepZ() * 0.5);

                  for (Pair pair : ((Iterable<kotlin.Pair>)(extraItems))) {
                     double value = ((Number)pair.component1()).doubleValue();
                     double value2 = ((Number)pair.component2()).doubleValue();

                     Vec3 vec2 = switch (direction.getAxis()) {
                        case X -> vec.add(0.0, value, value2);
                        case Y -> vec.add(value, 0.0, value2);
                        case Z -> vec.add(value, value2, 0.0);
                        default -> throw new NoWhenBranchMatchedException();
                     };
                     if (!(eyePosition.distanceTo(vec2) > 4.0)) {
                        BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
                           RaycastUtil.INSTANCE,
                           eyePosition,
                           Rotation.COMPANION.resolveRotationSecondary(vec2, eyePosition),
                           4.5,
                           false,
                           false,
                           false,
                           false,
                           null,
                           248,
                           null
                        );
                        if (blockHitResult.getType() == HitResult.Type.BLOCK
                           && Objects.equals(blockHitResult.getBlockPos(), pos2)
                           && blockHitResult.getDirection() == direction) {
                           return new DiggingState.PositionState(pos2, direction, vec2);
                        }
                     }
                  }
               }
            }

            return null;
         }
      }

      List resolveItems(BlockPos pos2, BlockPos pos3, boolean flag) {
        return DiggingStateTasks.resolveItems(this, pos2, pos3, flag);
    }

      void updateExtraBlock() {
         if (this.extraBlockPos != null) {
            this.extraBlockPos = null;
            BlockMiningController.INSTANCE.updateState();
            BlockMiningController.INSTANCE.stopIfRunning();
         }
      }

      void updateEntry() {
         if (this.entry != null) {
            this.entry.processTarget();
         }

         this.entry = null;
         if (this.secondaryBlockPos != null || this.altBlockPos != null) {
            MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         }

         this.secondaryBlockPos = null;
         this.altBlockPos = null;
      }

      void updateDiggingState() {
         this.updateExtraBlock();
         this.updateEntry();
      }

      @Override
      public String describeProgress() {
         List list = this.items.isEmpty() ? CollectionsKt.emptyList() : this.resolveCount();
         int extendedCount2 = this.extendedCount;
         String str = this.altEnabled ? " opening the etherwarp's view" : "";
         int count2 = this.count;
         int count3 = this.items.size();
         BlockPos pos = (BlockPos)CollectionsKt.lastOrNull(this.items);
         String text2 = pos != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(pos) : null;
         Iterable iterable = list;
         String text3 = text2;
         int idx = count3;
         int index = count2;
         String text4 = str;
         int index2 = extendedCount2;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            extendedCount2 = 0;
         } else {
            int index3 = 0;

            for (Object item : iterable) {
               DiggingState.SecondaryPositionState secondaryPositionState = (DiggingState.SecondaryPositionState)item;
               if (!secondaryPositionState.isEnabled()) {
                  if (++index3 < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            extendedCount2 = index3;
         }

         int index4 = extendedCount2;
         iterable = list;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            extendedCount2 = 0;
         } else {
            int index5 = 0;

            for (Object item2 : iterable) {
               DiggingState.SecondaryPositionState secondaryPositionState2 = (DiggingState.SecondaryPositionState)item2;
               if (secondaryPositionState2.isEnabled()) {
                  if (++index5 < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            extendedCount2 = index5;
         }

         int index6 = extendedCount2;
         String text5 = this.extraBlockPos != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(this.extraBlockPos) : null;
         BlockPos blockPos2 = this.nucleusTravelFallback.getBlockPos();
         String text6 = blockPos2 != null ? PowderMacroLogger.INSTANCE.resolveVarGetY(blockPos2) : null;
         String text7 = this.secondaryPosition != null ? PowderMacroLogger.INSTANCE.resolveText(this.secondaryPosition) : null;
         String secondaryText2 = this.secondaryText;
         String text8 = text7;
         String text9 = text6;
         String text10 = text5;
         return "plan "
            + index2
            + text4
            + ", step "
            + index
            + " of "
            + idx
            + " to "
            + text3
            + ", "
            + index4
            + " to mine and "
            + index6
            + " to place, mining "
            + text10
            + ", walking to "
            + text9
            + ", etherwarp from "
            + text8
            + ", planning again: "
            + secondaryText2;
      }

      @Override
      public void onStepStop() {
         this.updateDiggingState();
         this.nucleusTravelFallback.updateBlockPos();
         if (this.extraEnabled) {
            EtherwarpExecutorTask.INSTANCE.stopIfRunning();
         }

         if (this.auxEnabled) {
            this.auxEnabled = false;
            InventoryTaskManager.INSTANCE.stopIfRunning();
         }

         HotbarSlotStack.INSTANCE.applyText("Auto Nucleus Dig");
      }

      public static final Unit resolveWalk(DiggingState diggingState, String str) {
         if (diggingState.secondaryPosition != null) {
            NebulaChatLogger.logText(
               diggingState.getStepName(),
               "No walk to "
                  + (diggingState.secondaryPosition != null ? PowderMacroLogger.INSTANCE.resolveText(diggingState.secondaryPosition) : null)
                  + " for the etherwarp ("
                  + str
                  + "), taking the way"
            );
            diggingState.secondaryPosition = null;
            return Unit.INSTANCE;
         } else {
            diggingState.fallbackEnabled = true;
            diggingState.secondaryText = "the walk failed (" + str + ")";
            return Unit.INSTANCE;
         }
      }

      public static final boolean matchesBlockPos(BlockPos pos, LocalPlayer player, BlockPos pos2) {
         return Objects.equals(pos2, pos)
            || PathfindingEngine.canPathfindingEngine(PathfindingEngine.INSTANCE, player.position(), Vec3.atBottomCenterOf(pos2), 0, 0.0F, false, 28, null);
      }

      public static final CharSequence resolveText(BlockPos pos) {
         return COMPANION.resolveBlockState(pos).getBlock().getName().getString();
      }

      public static final Integer resolveCount(Function2 block, Object obj, Object obj2) {
         return (Integer)block.invoke(obj, obj2);
      }

      public static final void updateExtraEnabled(DiggingState diggingState) {
         diggingState.extraEnabled = false;
         diggingState.secondaryPosition = null;
      }

      public static final void updateEtherwarpOnto(DiggingState diggingState, BlockPos pos) {
         NebulaChatLogger.logText(diggingState.getStepName(), "The etherwarp onto " + PowderMacroLogger.INSTANCE.resolveVarGetY(pos) + " didn't land, taking the way");
         diggingState.extraEnabled = false;
         diggingState.secondaryPosition = null;
      }

      public static final CharSequence resolveTextSecondary(BlockPos pos) {
         return COMPANION.resolveBlockState(pos).getBlock().getName().getString();
      }

      public static final Integer resolveCountSecondary(Function2 block, Object obj, Object obj2) {
         return (Integer)block.invoke(obj, obj2);
      }

      public static final Integer resolveCountAlt(Function2 block, Object obj, Object obj2) {
         return (Integer)block.invoke(obj, obj2);
      }

      public static final Integer resolveCountFallback(Function2 block, Object obj, Object obj2) {
         return (Integer)block.invoke(obj, obj2);
      }

      public static final Unit resolveAuxEnabled(DiggingState diggingState, String str, boolean flag) {
         if (!diggingState.auxEnabled) {
            return Unit.INSTANCE;
         } else {
            diggingState.auxEnabled = false;
            if (!flag) {
               diggingState.failStep("Couldn't move the " + str + " to the hotbar.");
            }

            return Unit.INSTANCE;
         }
      }

      public static final int resolveCount(List list, BlockPos pos) {
         Iterator it = list.iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            BlockPos pos2 = (BlockPos)it.next();
            int idx = 0;
            int index = pos2.distManhattan(pos);

            while (it.hasNext()) {
               BlockPos pos3 = (BlockPos)it.next();
               idx = pos3.distManhattan(pos);
               if (index > idx) {
                  index = idx;
               }
            }

            return index;
         }
      }

      public static final double resolveAmount(Function1 callback2, BlockPos pos, BlockPos pos2) {
         return (double)RangesKt.coerceAtLeast(((Number)callback2.invoke(pos2)).intValue() - (pos == null ? 2 : 0), 0) * 1.5;
      }

      public static final Long resolveTimestamp(HashMap map, long longVal) {
         return (Long)map.get(longVal);
      }

      public static final List getAltItems() {
         return altItems;
      }

      public static final DiggingState.Companion getCOMPANION() {
         return COMPANION;
      }

      static {
         Collection collection = CollectionsKt.listOf(Vec3.ZERO);
         Iterable enumEntries = DiggingState.Entry.enumEntries;
         Collection collection2 = collection;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(enumEntries, 10));

         for (Object item : enumEntries) {
            Direction direction = (Direction)item;
            list.add(new Vec3((double)direction.getStepX() * 0.35, (double)direction.getStepY() * 0.35, (double)direction.getStepZ() * 0.35));
         }

         secondaryItems = CollectionsKt.plus(collection2, (List)list);
         timestamp = DurationKt.toDuration(4, DurationUnit.SECONDS);
         secondaryTimestamp = DurationKt.toDuration(8, DurationUnit.SECONDS);
         altTimestamp = DurationKt.toDuration(300, DurationUnit.MILLISECONDS);
         fallbackTimestamp = DurationKt.toDuration(300, DurationUnit.MILLISECONDS);
         extraTimestamp = DurationKt.toDuration(3, DurationUnit.SECONDS);
         auxTimestamp = DurationKt.toDuration(500, DurationUnit.MILLISECONDS);
         Vec3i[] vec3is = new Vec3i[]{new Vec3i(1, 0, 0), new Vec3i(-1, 0, 0), new Vec3i(0, 0, 1), new Vec3i(0, 0, -1)};
         altItems = CollectionsKt.listOf(vec3is);
         collection = CollectionsKt.listOf(Vec3.ZERO);
         enumEntries = altItems;
         collection2 = collection;
         list = new ArrayList(CollectionsKt.collectionSizeOrDefault(enumEntries, 10));

         for (Object item2 : enumEntries) {
            Vec3i vec3i = (Vec3i)item2;
            list.add(new Vec3((double)vec3i.getX() * 0.4, 0.0, (double)vec3i.getZ() * 0.4));
         }

         fallbackItems = CollectionsKt.plus(collection2, (List)list);
         Pair[] pairs = new Pair[]{
            TuplesKt.to(0.0, 0.0), TuplesKt.to(0.25, 0.25), TuplesKt.to(-0.25, 0.25), TuplesKt.to(0.25, -0.25), TuplesKt.to(-0.25, -0.25)
         };
         extraItems = CollectionsKt.listOf(pairs);
      }

      

      public static final class PositionState {
         public final BlockPos blockPos;
         public final Direction direction;
         public final Vec3 position;

         public PositionState(BlockPos blockPos2, Direction direction2, Vec3 position2) {
            this.blockPos = blockPos2;
            this.direction = direction2;
            this.position = position2;
         }

         public final BlockPos getBlockPos() {
            return this.blockPos;
         }

         public final Direction getDirection() {
            return this.direction;
         }

         public final Vec3 getPosition() {
            return this.position;
         }
      }





      public static final class SecondaryPositionState {
         public final BlockPos blockPos;
         public final BlockPos secondaryBlockPos;
         public final boolean enabled;
         public final boolean secondaryEnabled;
         public final boolean altEnabled;

         public SecondaryPositionState(BlockPos blockPos2, BlockPos secondaryBlockPos2, boolean enabled2, boolean secondaryEnabled2, boolean altEnabled2) {
            this.blockPos = blockPos2;
            this.secondaryBlockPos = secondaryBlockPos2;
            this.enabled = enabled2;
            this.secondaryEnabled = secondaryEnabled2;
            this.altEnabled = altEnabled2;
         }

         public SecondaryPositionState(
            BlockPos pos,
            BlockPos pos2,
            boolean flag,
            boolean flag2,
            boolean flag3,
            int idx,
            DefaultConstructorMarker defaultMarker
         ) {
            if ((idx & 8) != 0) {
               flag2 = true;
            }

            if ((idx & 16) != 0) {
               flag3 = false;
            }

            this(pos, pos2, flag, flag2, flag3);
         }

         public final BlockPos getBlockPos() {
            return this.blockPos;
         }

         public final BlockPos getSecondaryBlockPos() {
            return this.secondaryBlockPos;
         }

         public final boolean isEnabled() {
            return this.enabled;
         }

         public final boolean isSecondaryEnabled() {
            return this.secondaryEnabled;
         }

         public final boolean isAltEnabled() {
            return this.altEnabled;
         }
      
         public SecondaryPositionState(BlockPos pos, BlockPos pos2, boolean flag) {
            this(pos, pos2, flag, false, false, 24, (kotlin.jvm.internal.DefaultConstructorMarker) null);
         }

         public SecondaryPositionState(BlockPos pos, BlockPos pos2, boolean flag, boolean flag2) {
            this(pos, pos2, flag, false, flag2, 8, (kotlin.jvm.internal.DefaultConstructorMarker) null);
         }
}




      public static final class OfRef extends FunctionReferenceImpl implements Function1 {
         public static final DiggingState.OfRef INSTANCE = new DiggingState.OfRef();

         public OfRef() {
            super(1, BlockPos.class, "of", "of(J)Lnet/minecraft/core/BlockPos;", 0);
         }

         public final BlockPos resolveBlockPos(long longVal) {
            return BlockPos.of(longVal);
         }

         @Override
         public Object invoke(Object obj) {
            return this.resolveBlockPos(((Number)obj).longValue());
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public final List getItems() {
            return DiggingState.getAltItems();
         }

         public final BlockState resolveBlockState(BlockPos pos) {
            return MinecraftAccessor.getLevel().getBlockState(pos);
         }

         public final boolean matchesBlockPos(BlockPos pos) {
            BlockState blockState = this.resolveBlockState(pos);
            return blockState.getCollisionShape(MinecraftAccessor.getLevel(), pos).isEmpty() && blockState.getFluidState().isEmpty();
         }

         public final boolean matchesBlockPosSecondary(BlockPos pos) {
            return this.resolveBlockState(pos).isCollisionShapeFullBlock(MinecraftAccessor.getLevel(), pos);
         }

         public final boolean matchesBlockPosAlt(BlockPos pos) {
            return this.matchesBlock(this.resolveBlockState(pos).getBlock())
               && !TempleSkipController.getTrackedSet().contains(pos)
               && !TempleSkipController.getSecondaryEntries().contains(pos)
               && !TempleSkipController.canHandleTempleSkip(TempleSkipController.INSTANCE, pos);
         }

         public final boolean matchesBlock(Block block) {
            return ObstacleRenderingFeature.INSTANCE.getItemSet().contains(block)
               || TempleSkipController.getEntries().contains(block) && !TempleSkipController.getSecondaryTrackedSet().contains(block)
               || block instanceof StainedGlassBlock
               || block instanceof StainedGlassPaneBlock;
         }

         public final List resolveItems(BlockPos pos) {
            BlockPos[] posArr = new BlockPos[]{pos, pos.above(), pos.above(2)};
            Collection collection = CollectionsKt.listOf(posArr);
            Iterable items2 = this.getItems();
            Collection collection2 = collection;
            Collection list = new ArrayList();

            for (Object item : items2) {
               Vec3i vec3i = (Vec3i)item;
               BlockPos[] posArr2 = new BlockPos[]{pos.offset(vec3i), pos.above().offset(vec3i)};
               Iterable iterable = CollectionsKt.listOf(posArr2);
               CollectionsKt.addAll(list, iterable);
            }

            return CollectionsKt.plus(collection2, (List)list);
         }

         public final boolean matchesBlockPosFallback(BlockPos pos) {
            return this.matchesBlockPos(pos) && !TempleSkipController.getTrackedSet().contains(pos) && !TempleSkipController.canHandleTempleSkip(TempleSkipController.INSTANCE, pos);
         }

         public final boolean matchesBlockPosExtra(BlockPos pos) {
            Iterable enumEntries = DiggingState.Companion.Entry.enumEntries;
            boolean flag;
            if (enumEntries instanceof Collection && ((Collection)enumEntries).isEmpty()) {
               flag = true;
            } else {
               Iterator it = enumEntries.iterator();

               flag = true;
               while (it.hasNext()) {

                  Object obj = it.next();
                  Direction direction = (Direction)obj;
                  if (direction != Direction.UP && DiggingState.getCOMPANION().matchesBlockPosSecondary(pos.relative(direction))) {
                     flag = false;
                     break;
                  }
               }
            }

            return flag;
         }

         public final List resolveItems(BlockPos pos, BlockPos pos2) {
            List list;
            if (pos2.getY() > pos.getY()) {
               BlockPos[] posArr = new BlockPos[]{pos.above(2), pos2, pos2.above()};
               list = CollectionsKt.listOf(posArr);
            } else if (pos2.getY() < pos.getY()) {
               Iterable intRange = new IntRange(pos2.getY(), pos.getY() + 1);
               Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
               Iterator it = intRange.iterator();

               while (it.hasNext()) {
                  int idx = ((IntIterator)it).nextInt();
                  list2.add(new BlockPos(pos2.getX(), idx, pos2.getZ()));
               }

               list = (List)list2;
            } else {
               BlockPos[] posArr2 = new BlockPos[]{pos2, pos2.above()};
               list = CollectionsKt.listOf(posArr2);
            }

            return list;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }

         public static final class Entry {
            public static final EnumEntries enumEntries = EnumEntriesKt.enumEntries(Direction.values());
         }
      }

      public static final class PlusRef3 extends FunctionReferenceImpl implements Function2 {
         public static final DiggingState.PlusRef3 INSTANCE = new DiggingState.PlusRef3();

         public PlusRef3() {
            super(2, int.class, "plus", "plus(I)I", 0);
         }

         public final Integer resolveCount(int idx, int index) {
            return idx + index;
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.resolveCount(((Number)obj).intValue(), ((Number)obj2).intValue());
         }
      }


      public static final class Entry {
         public static final EnumEntries enumEntries = EnumEntriesKt.enumEntries(Direction.values());
      }
   
      public DiggingState(String str, kotlin.jvm.functions.Function0 action, MacroTravelSettings macroTravelSettings, kotlin.jvm.functions.Function0 action2, boolean flag, kotlin.jvm.functions.Function0 action3) {
         this(str, action, macroTravelSettings, action2, flag, action3, false, (kotlin.jvm.functions.Function0) null, (kotlin.jvm.functions.Function0) null, 448, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public DiggingState(String str, kotlin.jvm.functions.Function0 action, MacroTravelSettings macroTravelSettings, kotlin.jvm.functions.Function0 action2, boolean flag, kotlin.jvm.functions.Function0 action3, kotlin.jvm.functions.Function0 action4) {
         this(str, action, macroTravelSettings, action2, false, (kotlin.jvm.functions.Function0) null, flag, action3, action4, 48, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
