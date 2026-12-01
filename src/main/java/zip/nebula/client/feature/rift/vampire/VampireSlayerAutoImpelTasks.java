package zip.nebula.client.feature.rift.vampire;

import zip.nebula.client.util.pathfinding.settings.PathRotationSettings;
import zip.nebula.client.util.pathfinding.settings.WalkSettings;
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
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.CameraType;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult.Type;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.InputEvents.PlayerInteractionEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.slayer.BloodfiendSlayerFeature;
import zip.nebula.client.feature.slayer.hud.SlayerBossEntityTracker;
import zip.nebula.client.feature.slayer.core.SlayerBossType;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.entity.SkullTextureResolver;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.grid.PathNode;
import zip.nebula.client.util.pathfinding.search.PathResult;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.player.MovementInputTracker;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.ViewAim;
import zip.nebula.client.util.world.PlayerSpatialUtil;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

/** Extracted helper routines for {@link VampireSlayerAutoImpelFeature}. */
final class VampireSlayerAutoImpelTasks {
    private VampireSlayerAutoImpelTasks() {}

    static BlockPos resolveBlockPos(VampireSlayerAutoImpelFeature self, Function1 callback) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = player;
         if (VampireSlayerAutoImpelFeature.livingEntity != null) {
            Vec3 vec = VampireSlayerAutoImpelFeature.livingEntity.position();
            if (vec != null) {
               Vec3 vec2 = vec;
               BlockPos pos2 = MobHeadTextureUtil.resolveBlockPosForEntity(player2);
               Vec3 vec3 = WorldUtils.topCenterOf(pos2);
               boolean matched = VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET.contains(pos2);
               Function1 callback2 = callback;
               long val = callback != null ? self.resolveAutoImpelNow() : KotlinStdlib.durationZero();
               double value = KotlinStdlib.durationCompare(val, KotlinStdlib.durationZero())
                     > 0
                  ? MovementInputTracker.INSTANCE.getDistance() / 1.3 * (double)KotlinStdlib.durationInWholeMillis(val) / 50.0
                  : 0.0;
               VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate2 = matched ? self.resolveManiaCandidateAlt(pos2, vec3, vec2, callback) : null;
               List list = SequencesKt.toList(
                  SequencesKt.filter(
                     SequencesKt.map(
                        SequencesKt.filter(
                           SequencesKt.filter(CollectionsKt.asSequence(VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET), ((kotlin.jvm.functions.Function1) pos -> VampireSlayerAutoImpelFeature.canBlockPos((BlockPos) pos))),
                           VampireSlayerAutoImpelFeature.CanWalkOnRef.INSTANCE
                        ),
                        ((kotlin.jvm.functions.Function1) pos -> VampireSlayerAutoImpelFeature.resolveManiaCandidate(vec3, vec2, callback, (BlockPos) pos))
                     ),
                     ((kotlin.jvm.functions.Function1) maniaCandidate -> VampireSlayerAutoImpelFeature.canManiaCandidate(matched, value, (VampireSlayerAutoImpelFeature.ManiaCandidate) maniaCandidate))
                  )
               );
               if (maniaCandidate2 != null) {
                  Iterable iterable = list;
                  Collection list2 = new ArrayList();

                  for (Object item : iterable) {
                     VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate3 = (VampireSlayerAutoImpelFeature.ManiaCandidate)item;
                     if (maniaCandidate2.getBossDistance() < 2.5
                        || maniaCandidate3.getVoidExposure() < maniaCandidate2.getVoidExposure()
                        || maniaCandidate3.getVoidExposure() == maniaCandidate2.getVoidExposure()
                           && (
                              Math.abs(maniaCandidate3.getMacroScore()) <= Double.MAX_VALUE && !(Math.abs(maniaCandidate2.getMacroScore()) <= Double.MAX_VALUE)
                                 || maniaCandidate3.getSafeCoverage() > maniaCandidate2.getSafeCoverage()
                                 || maniaCandidate3.getSafeCoverage() == maniaCandidate2.getSafeCoverage()
                                    && Math.abs(maniaCandidate3.getMacroScore()) <= Double.MAX_VALUE
                                    && maniaCandidate3.getMacroScore() < maniaCandidate2.getMacroScore()
                           )) {
                        list2.add(item);
                     }
                  }

                  list = (List)list2;
                  if (list.isEmpty()) {
                     return pos2;
                  }
               }

               Iterable iterable2 = list;
               boolean matched2 = false;
               Collection list3 = new ArrayList();
               int idx = 0;

               for (Object item2 : iterable2) {
                  VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate4 = (VampireSlayerAutoImpelFeature.ManiaCandidate)item2;
                  if (maniaCandidate4.getBossDistance() >= 2.5) {
                     list3.add(item2);
                  }
               }

               List list4 = (List)list3;
               if (!list4.isEmpty()) {
                  list = list4;
               } else if (maniaCandidate2 != null && maniaCandidate2.getBossDistance() >= 2.5) {
                  return pos2;
               }

               if (list.isEmpty()) {
                  return null;
               }

               Iterator it = list.iterator();
               if (!it.hasNext()) {
                  throw new NoSuchElementException();
               }

               VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate5 = (VampireSlayerAutoImpelFeature.ManiaCandidate)it.next();
               idx = 0;
               int voidExposure = maniaCandidate5.getVoidExposure();

               while (it.hasNext()) {
                  VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate6 = (VampireSlayerAutoImpelFeature.ManiaCandidate)it.next();
                  idx = maniaCandidate6.getVoidExposure();
                  if (voidExposure > idx) {
                     voidExposure = idx;
                  }
               }

               int index = voidExposure;
               Iterable iterable3 = list;
               Collection list5 = new ArrayList();

               for (Object item3 : iterable3) {
                  VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate7 = (VampireSlayerAutoImpelFeature.ManiaCandidate)item3;
                  if (maniaCandidate7.getVoidExposure() == index) {
                     list5.add(item3);
                  }
               }

               list = (List)list5;
               Iterable iterable4 = list;
               boolean matched3;
               if (iterable4 instanceof Collection && ((Collection)iterable4).isEmpty()) {
                  matched3 = false;
               } else {
                  label690: {
                     for (Object item4 : iterable4) {
                        VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate8 = (VampireSlayerAutoImpelFeature.ManiaCandidate)item4;
                        if (Math.abs(maniaCandidate8.getMacroScore()) <= Double.MAX_VALUE) {
                           matched3 = true;
                           break label690;
                        }
                     }

                     matched3 = false;
                  }
               }

               matched2 = matched3;
               Iterable iterable5 = list;
               Comparator entryComparator = new VampireSlayerAutoImpelFeature.EntryComparator(matched, matched2);
               Comparator activeEntryComparator = ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         int cmpIdx = (entryComparator).compare(_cmpA1, _cmpB1);
         int cmpIdx2;
         if (cmpIdx != 0) {
            cmpIdx2 = cmpIdx;
         } else {
            VampireSlayerAutoImpelFeature.ManiaCandidate cmpManiaCandidate = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpA1;
            Comparable cmpComparable = (callback) != null && !(matched) ? cmpManiaCandidate.getPlayerDistance() : cmpManiaCandidate.getPlayerDistance() + 2.0 * cmpManiaCandidate.getBossDistance();
            cmpManiaCandidate = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpB1;
            Comparable cmpComparable2 = cmpComparable;
            cmpIdx2 = ComparisonsKt.compareValues(
               cmpComparable2, (callback) != null && !(matched) ? cmpManiaCandidate.getPlayerDistance() : cmpManiaCandidate.getPlayerDistance() + 2.0 * cmpManiaCandidate.getBossDistance()
            );
         }

         return cmpIdx2;
      });
               Comparator scoreComparator = ((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         int cmpIdx3 = (activeEntryComparator).compare(_cmpA2, _cmpB2);
         int cmpIdx22;
         if (cmpIdx3 != 0) {
            cmpIdx22 = cmpIdx3;
         } else {
            VampireSlayerAutoImpelFeature.ManiaCandidate cmpManiaCandidate2 = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpA2;
            Comparable cmpBossDistance = cmpManiaCandidate2.getBossDistance();
            cmpManiaCandidate2 = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpB2;
            Comparable cmpComparable3 = cmpBossDistance;
            cmpIdx22 = ComparisonsKt.compareValues(cmpComparable3, cmpManiaCandidate2.getBossDistance());
         }

         return cmpIdx22;
      });
               Comparator currentEntryComparator = ((java.util.Comparator) (_cmpA3, _cmpB3) -> {
         int cmpIdx4 = (scoreComparator).compare(_cmpA3, _cmpB3);
         int cmpIdx23;
         if (cmpIdx4 != 0) {
            cmpIdx23 = cmpIdx4;
         } else {
            VampireSlayerAutoImpelFeature.ManiaCandidate cmpManiaCandidate3 = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpA3;
            Comparable cmpHeightDifference = cmpManiaCandidate3.getHeightDifference();
            cmpManiaCandidate3 = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpB3;
            Comparable cmpComparable4 = cmpHeightDifference;
            cmpIdx23 = ComparisonsKt.compareValues(cmpComparable4, cmpManiaCandidate3.getHeightDifference());
         }

         return cmpIdx23;
      });
               Comparator secondaryEntryComparator = ((java.util.Comparator) (_cmpA4, _cmpB4) -> {
         int cmpIdx5 = (currentEntryComparator).compare(_cmpA4, _cmpB4);
         int cmpIdx24;
         if (cmpIdx5 != 0) {
            cmpIdx24 = cmpIdx5;
         } else {
            VampireSlayerAutoImpelFeature.ManiaCandidate cmpManiaCandidate4 = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpB4;
            Comparable cmpSafeCoverage = cmpManiaCandidate4.getSafeCoverage();
            cmpManiaCandidate4 = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpA4;
            Comparable cmpComparable5 = cmpSafeCoverage;
            cmpIdx24 = ComparisonsKt.compareValues(cmpComparable5, cmpManiaCandidate4.getSafeCoverage());
         }

         return cmpIdx24;
      });
               Comparator secondaryCoordinateComparator = ((java.util.Comparator) (_cmpA5, _cmpB5) -> {
         int cmpIdx6 = (secondaryEntryComparator).compare(_cmpA5, _cmpB5);
         int cmpIdx25;
         if (cmpIdx6 != 0) {
            cmpIdx25 = cmpIdx6;
         } else {
            VampireSlayerAutoImpelFeature.ManiaCandidate cmpManiaCandidate5 = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpA5;
            Comparable cmpX = cmpManiaCandidate5.getPos().getX();
            cmpManiaCandidate5 = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpB5;
            Comparable cmpComparable6 = cmpX;
            cmpIdx25 = ComparisonsKt.compareValues(cmpComparable6, cmpManiaCandidate5.getPos().getX());
         }

         return cmpIdx25;
      });
               Comparator activeHeightComparator = ((java.util.Comparator) (_cmpA6, _cmpB6) -> {
         int cmpIdx7 = (secondaryCoordinateComparator).compare(_cmpA6, _cmpB6);
         int cmpIdx26;
         if (cmpIdx7 != 0) {
            cmpIdx26 = cmpIdx7;
         } else {
            VampireSlayerAutoImpelFeature.ManiaCandidate cmpManiaCandidate6 = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpA6;
            Comparable cmpY = cmpManiaCandidate6.getPos().getY();
            cmpManiaCandidate6 = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpB6;
            Comparable cmpComparable7 = cmpY;
            cmpIdx26 = ComparisonsKt.compareValues(cmpComparable7, cmpManiaCandidate6.getPos().getY());
         }

         return cmpIdx26;
      });
               List list6 = CollectionsKt.sortedWith(iterable5, ((java.util.Comparator) (_cmpA7, _cmpB7) -> {
         int cmpIdx8 = (activeHeightComparator).compare(_cmpA7, _cmpB7);
         int cmpIdx27;
         if (cmpIdx8 != 0) {
            cmpIdx27 = cmpIdx8;
         } else {
            VampireSlayerAutoImpelFeature.ManiaCandidate cmpManiaCandidate7 = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpA7;
            Comparable cmpZ = cmpManiaCandidate7.getPos().getZ();
            cmpManiaCandidate7 = (VampireSlayerAutoImpelFeature.ManiaCandidate)_cmpB7;
            Comparable cmpComparable8 = cmpZ;
            cmpIdx27 = ComparisonsKt.compareValues(cmpComparable8, cmpManiaCandidate7.getPos().getZ());
         }

         return cmpIdx27;
      }));
               ArrayList list7 = new ArrayList(6);
               if (!matched && matched2) {
                  for (VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate9 : ((Iterable<VampireSlayerAutoImpelFeature.ManiaCandidate>)(list6))) {
                     if (list7.size() == 3) {
                        break;
                     }

                     list7.add(maniaCandidate9);
                  }
               }

               label546:
               if (matched2) {
                  Iterable iterable6 = list6;
                  Iterator it2 = iterable6.iterator();

                  Object obj;
                  VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate10;
                  do {
                     if (!it2.hasNext()) {
                        throw new NoSuchElementException("Collection contains no element matching the predicate.");
                     }

                     obj = it2.next();
                     maniaCandidate10 = (VampireSlayerAutoImpelFeature.ManiaCandidate)obj;
                  } while (!(Math.abs(maniaCandidate10.getMacroScore()) <= Double.MAX_VALUE));

                  VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate11 = (VampireSlayerAutoImpelFeature.ManiaCandidate)obj;
                  if (!list7.contains(maniaCandidate11)) {
                     list7.add(maniaCandidate11);
                  }

                  double value2 = (double)maniaCandidate11.getPos().getX() + 0.5 - vec2.x;
                  double value3 = (double)maniaCandidate11.getPos().getZ() + 0.5 - vec2.z;
                  Iterator it3 = list6.iterator();

                  VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate12;
                  do {
                     if (!it3.hasNext()) {
                        break label546;
                     }

                     maniaCandidate12 = (VampireSlayerAutoImpelFeature.ManiaCandidate)it3.next();
                  } while (
                     !(Math.abs(maniaCandidate12.getMacroScore()) <= Double.MAX_VALUE)
                        || !(
                           ((double)maniaCandidate12.getPos().getX() + 0.5 - vec2.x) * value2 + ((double)maniaCandidate12.getPos().getZ() + 0.5 - vec2.z) * value3 < 0.0
                        )
                  );

                  if (!list7.contains(maniaCandidate12)) {
                     list7.add(maniaCandidate12);
                  }
               }

               for (VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate13 : ((Iterable<VampireSlayerAutoImpelFeature.ManiaCandidate>)(list6))) {
                  if (list7.size() == 6) {
                     break;
                  }

                  if (!list7.contains(maniaCandidate13)) {
                     list7.add(maniaCandidate13);
                  }
               }

               Vec3 snappedStartPos = PathGeometryHelper.INSTANCE.getSnappedStartPos();
               Iterable iterable7 = list7;
               Collection list8 = new ArrayList();

               for (Object item5 : iterable7) {
                  VampireSlayerAutoImpelFeature.ManiaCandidate maniaCandidate14 = (VampireSlayerAutoImpelFeature.ManiaCandidate)item5;
                  PathResult pathResult = PathfindingEngine.resolveWalkRoute(
                     PathfindingEngine.INSTANCE,
                     snappedStartPos,
                     WorldUtils.topCenterOf(maniaCandidate14.getPos()),
                     DurationKt.toDuration(25, DurationUnit.MILLISECONDS),
                     null,
                     null,
                     false,
                     false,
                     88,
                     null
                  );
                  VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute;
                  if (pathResult == null) {
                     Map map = VampireSlayerAutoImpelFeature.ENTRIES_BY_KEY;
                     BlockPos pos3 = maniaCandidate14.getPos();
                     CooldownTimer cooldownTimer2 = new CooldownTimer(DurationKt.toDuration(4, DurationUnit.SECONDS));
                     map.put(pos3, cooldownTimer2);
                     maniaRoute = null;
                  } else {
                     PathResult pathResult2 = pathResult;
                     double value4 = 0.0;
                     double value5 = 0.0;
                     double value6 = 0.0;
                     boolean matched4 = matched;
                     PathNode pathNode = (PathNode)CollectionsKt.first(pathResult2.getPath());
                     Iterator it4 = pathResult2.getPath().iterator();

                     while (true) {
                        if (!it4.hasNext()) {
                           if (matched && Math.abs(maniaCandidate14.getMacroScore()) <= Double.MAX_VALUE && value4 > value) {
                              maniaRoute = null;
                              break;
                           }

                           double value7 = RangesKt.coerceAtLeast(value4, maniaCandidate14.getPlayerDistance());
                           Iterable path = pathResult2.getPath();
                           double value8 = value7;
                           boolean matched5;
                           if (path instanceof Collection && ((Collection)path).isEmpty()) {
                              matched5 = false;
                           } else {
                              Iterator it5 = path.iterator();

                              matched5 = false;
                              while (it5.hasNext()) {

                                 Object item12 = it5.next();
                                 PathNode pathNode2 = (PathNode)item12;
                                 if (pathNode2.isClimbable()) {
                                    matched5 = true;
                                    break;
                                 }
                              }
                           }

                           boolean matched6 = matched5;
                           maniaRoute = new VampireSlayerAutoImpelFeature.ManiaRoute(maniaCandidate14, value8, value5, matched6, value6);
                           break;
                        }

                        PathNode pathNode3 = (PathNode)it4.next();
                        boolean matched7 = callback2 != null
                           && VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET.contains(
                              new BlockPos(
                                 ((Number)pathNode3.getKey().get(0)).intValue(),
                                 ((Number)pathNode3.getKey().get(1)).intValue(),
                                 ((Number)pathNode3.getKey().get(2)).intValue()
                              )
                           );
                        if (callback2 != null && matched4 && !matched7) {
                           maniaRoute = null;
                           break;
                        }

                        double value9 = pathNode3.getX() - pathNode.getX();
                        double value10 = pathNode3.getTopBound() - pathNode.getTopBound();
                        double value11 = pathNode3.getZ() - pathNode.getZ();
                        double value12 = Math.sqrt(value9 * value9 + value10 * value10 + value11 * value11);
                        value4 += value12;
                        if (!matched4) {
                           value6 += value12;
                        }

                        if (value10 > 0.1) {
                           value5 += value10;
                        }

                        if (matched7) {
                           matched4 = true;
                        }

                        pathNode = pathNode3;
                     }
                  }

                  if (maniaRoute != null) {
                     VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute2 = maniaRoute;
                     list8.add(maniaRoute2);
                  }
               }

               List list9 = (List)list8;
               Iterable iterable8 = list9;
               Collection list10 = new ArrayList();

               for (Object item6 : iterable8) {
                  VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute3 = (VampireSlayerAutoImpelFeature.ManiaRoute)item6;
                  if (maniaRoute3.isManiaRoute()) {
                     list10.add(item6);
                  }
               }

               List list11 = (List)list10;
               List list12;
               if (!list11.isEmpty()) {
                  list12 = list11;
               } else {
                  if (matched) {
                     return pos2;
                  }

                  Iterator it6 = list9.iterator();
                  Double value13;
                  if (!it6.hasNext()) {
                     value13 = null;
                  } else {
                     VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute4 = (VampireSlayerAutoImpelFeature.ManiaRoute)it6.next();
                     double ascent = maniaRoute4.getAscent();

                     while (it6.hasNext()) {
                        VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute5 = (VampireSlayerAutoImpelFeature.ManiaRoute)it6.next();
                        double ascent2 = maniaRoute5.getAscent();
                        ascent = Math.min(ascent, ascent2);
                     }

                     value13 = ascent;
                  }

                  if (value13 == null) {
                     return null;
                  }

                  double value14 = value13;
                  Iterable iterable9 = list9;
                  Collection list13 = new ArrayList();

                  for (Object item7 : iterable9) {
                     VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute6 = (VampireSlayerAutoImpelFeature.ManiaRoute)item7;
                     if (maniaRoute6.getAscent() == value14) {
                        list13.add(item7);
                     }
                  }

                  List list14 = (List)list13;
                  Iterable iterable10 = list14;
                  boolean matched8;
                  if (iterable10 instanceof Collection && ((Collection)iterable10).isEmpty()) {
                     matched8 = false;
                  } else {
                     label691: {
                        for (Object item8 : iterable10) {
                           VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute7 = (VampireSlayerAutoImpelFeature.ManiaRoute)item8;
                           if (!maniaRoute7.isClimbable()) {
                              matched8 = true;
                              break label691;
                           }
                        }

                        matched8 = false;
                     }
                  }

                  if (matched8) {
                     Iterable iterable11 = list14;
                     list13 = new ArrayList();

                     for (Object item9 : iterable11) {
                        VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute8 = (VampireSlayerAutoImpelFeature.ManiaRoute)item9;
                        if (!maniaRoute8.isClimbable()) {
                           list13.add(item9);
                        }
                     }

                     list14 = (List)list13;
                  }

                  list12 = list14;
               }

               List list15 = list12;
               List list16;
               if (!matched && callback2 != null) {
                  Iterator it7 = list15.iterator();
                  Double value15;
                  if (!it7.hasNext()) {
                     value15 = null;
                  } else {
                     VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute9 = (VampireSlayerAutoImpelFeature.ManiaRoute)it7.next();
                     double unsafeLength = maniaRoute9.getUnsafeLength();

                     while (it7.hasNext()) {
                        VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute10 = (VampireSlayerAutoImpelFeature.ManiaRoute)it7.next();
                        double unsafeLength2 = maniaRoute10.getUnsafeLength();
                        unsafeLength = Math.min(unsafeLength, unsafeLength2);
                     }

                     value15 = unsafeLength;
                  }

                  if (value15 == null) {
                     return null;
                  }

                  double value16 = value15;
                  Iterable iterable12 = list15;
                  Collection list17 = new ArrayList();

                  for (Object item10 : iterable12) {
                     VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute11 = (VampireSlayerAutoImpelFeature.ManiaRoute)item10;
                     if (maniaRoute11.getUnsafeLength() <= value16 + 1.0E-6) {
                        list17.add(item10);
                     }
                  }

                  list16 = (List)list17;
               } else {
                  list16 = list15;
               }

               List list18 = list16;
               Iterable iterable13 = list18;
               boolean matched9;
               if (iterable13 instanceof Collection && ((Collection)iterable13).isEmpty()) {
                  matched9 = false;
               } else {
                  label692: {
                     for (Object item11 : iterable13) {
                        VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute12 = (VampireSlayerAutoImpelFeature.ManiaRoute)item11;
                        if (Math.abs(maniaRoute12.getCandidate().getMacroScore()) <= Double.MAX_VALUE && maniaRoute12.getLength() <= value) {
                           matched9 = true;
                           break label692;
                        }
                     }

                     matched9 = false;
                  }
               }

               boolean matched10 = matched9;
               Sequence sequence = CollectionsKt.asSequence(list18);
               Comparator activeScoreComparator = ((java.util.Comparator) (_cmpA8, _cmpB8) -> {
         VampireSlayerAutoImpelFeature.ManiaRoute cmpManiaRoute = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpA8;
         Comparable cmpComparable9 = !(matched10) ? 0.0 : (cmpManiaRoute.getLength() <= (value) ? cmpManiaRoute.getCandidate().getMacroScore() : Double.POSITIVE_INFINITY);
         cmpManiaRoute = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpB8;
         Comparable cmpComparable22 = cmpComparable9;
         return ComparisonsKt.compareValues(
            cmpComparable22, !(matched10) ? 0.0 : (cmpManiaRoute.getLength() <= (value) ? cmpManiaRoute.getCandidate().getMacroScore() : Double.POSITIVE_INFINITY)
         );
      });
               Comparator currentCoordinateComparator = ((java.util.Comparator) (_cmpA9, _cmpB9) -> {
         int cmpIdx9 = (activeScoreComparator).compare(_cmpA9, _cmpB9);
         int cmpIdx28;
         if (cmpIdx9 != 0) {
            cmpIdx28 = cmpIdx9;
         } else {
            VampireSlayerAutoImpelFeature.ManiaRoute cmpManiaRoute2 = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpA9;
            Comparable cmpComparable10 = cmpManiaRoute2.getLength() + 2.0 * cmpManiaRoute2.getCandidate().getBossDistance();
            cmpManiaRoute2 = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpB9;
            Comparable cmpComparable23 = cmpComparable10;
            cmpIdx28 = ComparisonsKt.compareValues(cmpComparable23, cmpManiaRoute2.getLength() + 2.0 * cmpManiaRoute2.getCandidate().getBossDistance());
         }

         return cmpIdx28;
      });
               Comparator orderComparator = ((java.util.Comparator) (_cmpA10, _cmpB10) -> {
         int cmpIdx10 = (currentCoordinateComparator).compare(_cmpA10, _cmpB10);
         int cmpIdx29;
         if (cmpIdx10 != 0) {
            cmpIdx29 = cmpIdx10;
         } else {
            VampireSlayerAutoImpelFeature.ManiaRoute cmpManiaRoute3 = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpA10;
            Comparable cmpBossDistance2 = cmpManiaRoute3.getCandidate().getBossDistance();
            cmpManiaRoute3 = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpB10;
            Comparable cmpComparable11 = cmpBossDistance2;
            cmpIdx29 = ComparisonsKt.compareValues(cmpComparable11, cmpManiaRoute3.getCandidate().getBossDistance());
         }

         return cmpIdx29;
      });
               Comparator primaryEntryComparator = ((java.util.Comparator) (_cmpA11, _cmpB11) -> {
         int cmpIdx11 = (orderComparator).compare(_cmpA11, _cmpB11);
         int cmpIdx210;
         if (cmpIdx11 != 0) {
            cmpIdx210 = cmpIdx11;
         } else {
            VampireSlayerAutoImpelFeature.ManiaRoute cmpManiaRoute4 = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpB11;
            Comparable cmpSafeCoverage2 = cmpManiaRoute4.getCandidate().getSafeCoverage();
            cmpManiaRoute4 = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpA11;
            Comparable cmpComparable12 = cmpSafeCoverage2;
            cmpIdx210 = ComparisonsKt.compareValues(cmpComparable12, cmpManiaRoute4.getCandidate().getSafeCoverage());
         }

         return cmpIdx210;
      });
               Comparator activeCoordinateComparator = ((java.util.Comparator) (_cmpA12, _cmpB12) -> {
         int cmpIdx12 = (primaryEntryComparator).compare(_cmpA12, _cmpB12);
         int cmpIdx211;
         if (cmpIdx12 != 0) {
            cmpIdx211 = cmpIdx12;
         } else {
            VampireSlayerAutoImpelFeature.ManiaRoute cmpManiaRoute5 = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpA12;
            Comparable cmpX2 = cmpManiaRoute5.getCandidate().getPos().getX();
            cmpManiaRoute5 = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpB12;
            Comparable cmpComparable13 = cmpX2;
            cmpIdx211 = ComparisonsKt.compareValues(cmpComparable13, cmpManiaRoute5.getCandidate().getPos().getX());
         }

         return cmpIdx211;
      });
               Comparator heightComparator = ((java.util.Comparator) (_cmpA13, _cmpB13) -> {
         int cmpIdx13 = (activeCoordinateComparator).compare(_cmpA13, _cmpB13);
         int cmpIdx212;
         if (cmpIdx13 != 0) {
            cmpIdx212 = cmpIdx13;
         } else {
            VampireSlayerAutoImpelFeature.ManiaRoute cmpManiaRoute6 = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpA13;
            Comparable cmpY2 = cmpManiaRoute6.getCandidate().getPos().getY();
            cmpManiaRoute6 = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpB13;
            Comparable cmpComparable14 = cmpY2;
            cmpIdx212 = ComparisonsKt.compareValues(cmpComparable14, cmpManiaRoute6.getCandidate().getPos().getY());
         }

         return cmpIdx212;
      });
               VampireSlayerAutoImpelFeature.ManiaRoute maniaRoute13 = (VampireSlayerAutoImpelFeature.ManiaRoute)SequencesKt.minWithOrNull(sequence, ((java.util.Comparator) (_cmpA14, _cmpB14) -> {
         int cmpIdx14 = (heightComparator).compare(_cmpA14, _cmpB14);
         int cmpIdx213;
         if (cmpIdx14 != 0) {
            cmpIdx213 = cmpIdx14;
         } else {
            VampireSlayerAutoImpelFeature.ManiaRoute cmpManiaRoute7 = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpA14;
            Comparable cmpZ2 = cmpManiaRoute7.getCandidate().getPos().getZ();
            cmpManiaRoute7 = (VampireSlayerAutoImpelFeature.ManiaRoute)_cmpB14;
            Comparable cmpComparable15 = cmpZ2;
            cmpIdx213 = ComparisonsKt.compareValues(cmpComparable15, cmpManiaRoute7.getCandidate().getPos().getZ());
         }

         return cmpIdx213;
      }));
               if (maniaRoute13 != null) {
                  VampireSlayerAutoImpelFeature.ManiaCandidate candidate = maniaRoute13.getCandidate();
                  if (candidate != null) {
                     return candidate.getPos();
                  }
               }

               return null;
            }
         }

         return null;
      }
   }

    static void handlerCallback(VampireSlayerAutoImpelFeature self, boolean flag2, Function1 callback) {
      if (flag2 && PathfindingEngine.INSTANCE.hasPathfindingEngine() && !VampireSlayerAutoImpelFeature.secondaryActive) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      if (VampireSlayerAutoImpelFeature.lastTriggeredAt == null && !VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET.isEmpty()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (VampireSlayerAutoImpelFeature.livingEntity != null) {
               LivingEntity livingEntity2 = VampireSlayerAutoImpelFeature.livingEntity;
               boolean matched = VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET.contains(MobHeadTextureUtil.resolveBlockPosForEntity(player2));
               if (VampireSlayerAutoImpelFeature.impelAction == VampireSlayerAutoImpelFeature.ImpelAction.JUMP
                  && matched
                  && player2.onGround()
                  && WorldUtils.horizontalDistance(player2.position(), livingEntity2.position()) >= 2.5) {
                  self.updateAutoImpelCached();
               } else if (callback != null
                  && matched
                  && KotlinStdlib.durationEquals(self.resolveAutoImpelNow(), KotlinStdlib.durationZero())) {
                  self.updateAutoImpelCached();
               } else if (callback != null
                  && matched
                  && player2.onGround()
                  && WorldUtils.horizontalDistance(player2.position(), livingEntity2.position()) >= 2.5
                  && Math.abs(((Number)callback.invoke(player2.position())).doubleValue()) <= Double.MAX_VALUE) {
                  self.updateAutoImpelCached();
               } else {
                  BlockPos pos = VampireSlayerAutoImpelFeature.targetPos;
                  if (pos != null
                     && (!VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET.contains(pos) || callback == null && VampireSlayerAutoImpelFeature.ENTRIES_BY_KEY.containsKey(pos) || !PlayerSpatialUtil.isStandableBlock(pos))) {
                     self.updateAutoImpelCached();
                  }

                  BlockPos pos2 = VampireSlayerAutoImpelFeature.targetPos;
                  Double value;
                  if (pos2 != null) {
                     value = callback != null ? (Double)callback.invoke(WorldUtils.topCenterOf(pos2)) : null;
                  } else {
                     value = null;
                  }

                  Double value2 = value;
                  if (!matched || (!(value2 != null) || (Math.abs(value2) <= Double.MAX_VALUE)) || player2.tickCount % 5 == 0) {
                     boolean hasPathfindingEngine = PathfindingEngine.INSTANCE.hasPathfindingEngine();
                     if (!hasPathfindingEngine || callback != null && matched && (!(value2 != null) || (!(Math.abs(value2) <= Double.MAX_VALUE)))) {
                        BlockPos pos3;
                        if (pos2 == null) {
                           pos3 = self.resolveBlockPos(callback);
                        } else if ((value2 != null) && (!(Math.abs(value2) <= Double.MAX_VALUE))) {
                           BlockPos pos4 = self.resolveBlockPos(callback);
                           if (pos4 != null) {
                              BlockPos pos5 = pos4;
                              pos3 = Math.abs(((Number)callback.invoke(WorldUtils.topCenterOf(pos5))).doubleValue()) <= Double.MAX_VALUE
                                 ? pos5
                                 : null;
                           } else {
                              pos3 = null;
                           }
                        } else {
                           pos3 = null;
                        }

                        BlockPos pos6 = pos3;
                        BlockPos pos7 = pos6;
                        if (pos6 == null) {
                           pos7 = pos2;
                        }

                        BlockPos pos8 = pos7;
                        if (pos8 != null) {
                           if (hasPathfindingEngine) {
                              if (pos6 == null || Objects.equals(pos6, pos2)) {
                                 return;
                              }

                              self.updateAutoImpelNext();
                           }

                           VampireSlayerAutoImpelFeature.targetPos = pos8;
                           if (!player2.onGround() || !(player2.position().distanceTo(WorldUtils.topCenterOf(pos8)) <= 0.2)) {
                              HashSet set;
                              if (callback != null) {
                                 Iterable iterable = VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET;
                                 Collection set2 = new HashSet(VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET.size());

                                 for (Object item : iterable) {
                                    BlockPos pos9 = (BlockPos)item;
                                    set2.add(BlockPos.asLong(pos9.getX(), 0, pos9.getZ()));
                                 }

                                 set = (HashSet)set2;
                              } else {
                                 set = null;
                              }

                              HashSet set3 = set;
                              VampireSlayerAutoImpelFeature.secondaryActive = true;
                              int idx = VampireSlayerAutoImpelFeature.primaryCounter;
                              PathfindingEngine pathfindingEngine = PathfindingEngine.INSTANCE;
                              SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos8);
                              Object obj = null;
                              Vec3 eyePosition = livingEntity2.getEyePosition();
                              long val = (
                                    (callback != null) && (Math.abs(((Number)callback.invoke(WorldUtils.topCenterOf(pos8))).doubleValue()) <= Double.MAX_VALUE)
                                 )
                                 ? KotlinStdlib.durationUnbox((Duration)RangesKt.coerceAtLeast(
                                       KotlinStdlib.durationBox(self.resolveAutoImpelNow()),
                                       KotlinStdlib.durationBox(matched ? DurationKt.toDuration(50, DurationUnit.MILLISECONDS) : DurationKt.toDuration(1500, DurationUnit.MILLISECONDS))
                                    ))
                                 : DurationKt.toDuration(1500, DurationUnit.MILLISECONDS);
                              Function1 callback2;
                              if (set3 != null) {
                                 Object item2 = null;
                                 SpatialTarget spatialTarget2 = spatialTarget;
                                 PathfindingEngine pathfindingEngine2 = pathfindingEngine;
                                 Function1 callback3 = vec -> VampireSlayerAutoImpelFeature.matchesVisitedSet(matched, set3, player2, (Vec3) vec);
                                 pathfindingEngine = pathfindingEngine2;
                                 spatialTarget = spatialTarget2;
                                 obj = item2;
                                 callback2 = callback3;
                              } else {
                                 callback2 = null;
                              }

                              Function1 callback4 = callback2;
                              PathRotationSettings rotationSettings = new PathRotationSettings(20.0);
                              PathfindingEngine.SneakPolicy NEVER = PathfindingEngine.SneakPolicy.NEVER;
                              WalkSettings walkSettings = new WalkSettings(rotationSettings, NEVER, flag2, callback4);
                              Runnable task = () -> VampireSlayerAutoImpelFeature.handleBlockPos(idx, pos8);
                              PathfindingEngine.handlePathfindingEngineAlt(
                                 pathfindingEngine,
                                 spatialTarget,
                                 (PathTravelModes)obj,
                                 new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> VampireSlayerAutoImpelFeature.handleBlockPos(idx, pos8, callback, (java.lang.String) str)), 0.2, eyePosition, false, val, walkSettings),
                                 null,
                                 10,
                                 null
                              );
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         self.updateAutoImpelCached();
      }
   }

    static void updateAutoImpelFallback(VampireSlayerAutoImpelFeature self) {
      if (VampireSlayerAutoImpelFeature.lastTriggeredAt != null) {
         Instant instant = VampireSlayerAutoImpelFeature.lastTriggeredAt;
         if (VampireSlayerAutoImpelFeature.mania && !VampireSlayerAutoImpelFeature.queue.isEmpty()) {
            Instant instant2 = System.INSTANCE.now();
            if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant2, instant), DurationKt.toDuration(200, DurationUnit.MILLISECONDS))
               >= 0) {
               Iterable iterable = VampireSlayerAutoImpelFeature.queue;
               Iterator it = iterable.iterator();
               Object obj;
               if (!it.hasNext()) {
                  obj = null;
               } else {
                  Object item = it.next();
                  if (!it.hasNext()) {
                     obj = item;
                  } else {
                     VampireSlayerAutoImpelFeature.GreenBurst greenBurst = (VampireSlayerAutoImpelFeature.GreenBurst)item;
                     Comparable comparable = KotlinStdlib.durationBox(KotlinReflectBridge.Duration_getAbsoluteValue_UwyO8pc(KotlinStdlib.instantMinus(greenBurst.getStartedAt(), instant)));

                     do {
                        Object item2 = it.next();
                        VampireSlayerAutoImpelFeature.GreenBurst greenBurst2 = (VampireSlayerAutoImpelFeature.GreenBurst)item2;
                        Comparable comparable2 = KotlinStdlib.durationBox(KotlinReflectBridge.Duration_getAbsoluteValue_UwyO8pc(KotlinStdlib.instantMinus(greenBurst2.getStartedAt(), instant)));
                        if (comparable.compareTo(comparable2) > 0) {
                           item = item2;
                           comparable = comparable2;
                        }
                     } while (it.hasNext());

                     obj = item;
                  }
               }

               obj = (VampireSlayerAutoImpelFeature.GreenBurst)obj;
               if ((VampireSlayerAutoImpelFeature.GreenBurst)obj != null) {
                  VampireSlayerAutoImpelFeature.GreenBurst greenBurst3 = (VampireSlayerAutoImpelFeature.GreenBurst)obj;
                  if (KotlinStdlib.durationCompare(KotlinStdlib.instantMinus(instant2, greenBurst3.getLastChangeAt()), DurationKt.toDuration(50, DurationUnit.MILLISECONDS))
                     >= 0) {
                     Set blocks = greenBurst3.getBlocks();
                     obj = MinecraftAccessor.getLevel();
                     if (obj != null) {
                        ClientLevel level = (ClientLevel)obj;
                        if (VampireSlayerAutoImpelFeature.livingEntity != null) {
                           obj = VampireSlayerAutoImpelFeature.livingEntity.blockPosition();
                           if (obj != null) {
                              BlockPos pos = (BlockPos)obj;
                              Iterator it2 = blocks.iterator();
                              if (!it2.hasNext()) {
                                 throw new NoSuchElementException();
                              }

                              BlockPos pos2 = (BlockPos)it2.next();
                              int idx = 0;
                              int y = pos2.getY();

                              while (it2.hasNext()) {
                                 BlockPos pos3 = (BlockPos)it2.next();
                                 idx = pos3.getY();
                                 if (y > idx) {
                                    y = idx;
                                 }
                              }

                              int index = y - 2;
                              Iterator it3 = blocks.iterator();
                              if (!it3.hasNext()) {
                                 throw new NoSuchElementException();
                              }

                              BlockPos pos4 = (BlockPos)it3.next();
                              int index2 = 0;
                              idx = pos4.getY();

                              while (it3.hasNext()) {
                                 BlockPos pos5 = (BlockPos)it3.next();
                                 index2 = pos5.getY();
                                 if (idx < index2) {
                                    idx = index2;
                                 }
                              }

                              int index3 = idx + 2;
                              KotlinReflectBridge.ArraysKt_fill$default_2(VampireSlayerAutoImpelFeature.ORDINAL_MAP, 0, 0, 0, 6, null);
                              BlockPos pos6 = new BlockPos(pos.getX() - 12, index, pos.getZ() - 12);
                              pos2 = new BlockPos(pos.getX() + 12, index3, pos.getZ() + 12);

                              for (BlockPos pos7 : BlockPos.betweenClosed(pos6, pos2)) {
                                 int index4 = pos7.getX() - pos.getX();
                                 int index5 = pos7.getZ() - pos.getZ();
                                 int index6 = self.resolveAutoImpel(index4 * index4 + index5 * index5);
                                 if (index6 >= 0) {
                                    Block block = level.getBlockState(pos7).getBlock();
                                    boolean matched = Objects.equals(block, Blocks.DYED_TERRACOTTA.green());
                                    boolean matched2 = Objects.equals(block, Blocks.DYED_TERRACOTTA.red());
                                    boolean matched3 = blocks.contains(pos7);
                                    if (matched || matched3) {
                                       int[] idxs = VampireSlayerAutoImpelFeature.ORDINAL_MAP;
                                       int index7 = idxs[index6]++;
                                    }
                                 }
                              }

                              idx = -1;
                              index2 = 0;
                              int index8 = 0;

                              for (int i = VampireSlayerAutoImpelFeature.ORDINAL_MAP.length; index8 < i; index8++) {
                                 if (VampireSlayerAutoImpelFeature.ORDINAL_MAP[index8] > index2) {
                                    idx = index8;
                                    index2 = VampireSlayerAutoImpelFeature.ORDINAL_MAP[index8];
                                 }
                              }

                              VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET.clear();
                              if (idx >= 0) {
                                 for (BlockPos pos8 : BlockPos.betweenClosed(pos6, pos2)) {
                                    int index9 = pos8.getX() - pos.getX();
                                    int index10 = pos8.getZ() - pos.getZ();
                                    if (self.resolveAutoImpel(index9 * index9 + index10 * index10) == idx) {
                                       BlockState blockState = level.getBlockState(pos8);
                                       if (PlayerSpatialUtil.isStandableBlockState(pos8, blockState)) {
                                          VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET.add(pos8.immutable());
                                       }
                                    }
                                 }
                              }

                              VampireSlayerAutoImpelFeature.queue.clear();
                              VampireSlayerAutoImpelFeature.lastTriggeredAt = null;
                              self.updateAutoImpelCached();
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

    static void handleLivingEntity(VampireSlayerAutoImpelFeature self, LivingEntity livingEntity2) {
      String str;
      label144: {
         ArmorStand secondaryArmorStand = SlayerBossEntityTracker.INSTANCE.getSecondaryArmorStand();
         if (secondaryArmorStand != null) {
            Component customName = secondaryArmorStand.getCustomName();
            if (customName != null) {
               str = customName.getString();
               if (str != null) {
                  str = NebulaRuntime.parseTextSecondary(str);
                  if (str != null) {
                     str = StringsKt.trim(str).toString();
                     break label144;
                  }
               }
            }
         }

         str = null;
      }

      String text = str;
      if (text != null) {
         if (!self.matchesText(VampireSlayerAutoImpelFeature.label, "Stonewrath") && self.matchesText(text, "Stonewrath")) {
            VampireSlayerAutoImpelFeature.currentActive = false;
            VampireSlayerAutoImpelFeature.targetPosition = null;
         }

         if (self.matchesText(VampireSlayerAutoImpelFeature.label, "Stonewrath") && !self.matchesText(text, "Stonewrath")) {
            VampireSlayerAutoImpelFeature.currentActive = true;
            VampireSlayerAutoImpelFeature.currentTimeoutTimer.reset();
            VampireSlayerAutoImpelFeature.primaryTimeoutTimer.reset();
            VampireSlayerAutoImpelFeature.targetPosition = null;
         }

         if (self.matchesText(VampireSlayerAutoImpelFeature.label, "Spectral") && !self.matchesText(text, "Spectral")) {
            VampireSlayerAutoImpelFeature.active = true;
            VampireSlayerAutoImpelFeature.timeoutTimer.reset();
            VampireSlayerAutoImpelFeature.activeTimeoutTimer.reset();
         }

         VampireSlayerAutoImpelFeature.mania = self.matchesText(text, "Mania");
         self.handleLivingEntity(livingEntity2, self.matchesText(text, "KILLER SPRING"));
         VampireSlayerAutoImpelFeature.label = text;
      }

      if (VampireSlayerAutoImpelFeature.active
         && (
            CooldownTimer.hasElapsedWithDefaults(VampireSlayerAutoImpelFeature.activeTimeoutTimer, false, 1, null)
               || CooldownTimer.hasElapsedWithDefaults(VampireSlayerAutoImpelFeature.timeoutTimer, false, 1, null) && !livingEntity2.isPassenger()
         )) {
         VampireSlayerAutoImpelFeature.active = false;
      }

      label128:
      if (VampireSlayerAutoImpelFeature.currentActive) {
         if (!CooldownTimer.hasElapsedWithDefaults(VampireSlayerAutoImpelFeature.primaryTimeoutTimer, false, 1, null)) {
            if (!CooldownTimer.hasElapsedWithDefaults(VampireSlayerAutoImpelFeature.currentTimeoutTimer, false, 1, null)) {
               break label128;
            }

            boolean matched;
            if (VampireSlayerAutoImpelFeature.targetPosition != null) {
               Vec3 vec = VampireSlayerAutoImpelFeature.targetPosition;
               matched = Math.abs(livingEntity2.getY() - vec.y) < 3.0;
            } else {
               matched = false;
            }

            if (!matched) {
               break label128;
            }
         }

         VampireSlayerAutoImpelFeature.currentActive = false;
         VampireSlayerAutoImpelFeature.targetPosition = null;
      }

      final kotlin.jvm.functions.Function1 captured1 = remotePlayer -> VampireSlayerAutoImpelFeature.canRemotePlayer((RemotePlayer) remotePlayer);
      VampireSlayerAutoImpelFeature.TRACKED_SET.removeIf(((java.util.function.Predicate) arg -> VampireSlayerAutoImpelFeature.dispatchHandlerCallbackSafe(captured1, arg)));
      if (BloodfiendSlayerFeature.INSTANCE.isSlayerReady()) {
         int idx = VampireSlayerAutoImpelFeature.counter++;
         if (idx % 5 == 0) {
            AABB bounds = livingEntity2.getBoundingBox().inflate(12.0);
            Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);

            for (RemotePlayer remotePlayer2 : ((Iterable<RemotePlayer>)(KotlinResultUtils.iterable(SequencesKt.filter(sequence, VampireSlayerAutoImpelFeature.RemotePlayerFilter.INSTANCE))))) {
               if (MobHeadTextureUtil.matchesEntityAlt(remotePlayer2)
                  && remotePlayer2.getHealth() > 0.0F
                  && remotePlayer2.distanceToSqr(livingEntity2) <= 144.0
                  && Objects.equals(StringsKt.trim(NebulaRuntime.parseTextSecondary(remotePlayer2.getName().getString())).toString(), "Clotgoyle")) {
                  VampireSlayerAutoImpelFeature.TRACKED_SET.add(remotePlayer2);
               }
            }
         }
      }

      if (!VampireSlayerAutoImpelFeature.mania) {
         VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET.clear();
         VampireSlayerAutoImpelFeature.queue.clear();
         VampireSlayerAutoImpelFeature.activeCounter = 0;
         VampireSlayerAutoImpelFeature.lastTriggeredAt = null;
         VampireSlayerAutoImpelFeature.activeLastTriggeredAt = null;
         self.updateAutoImpelCached();
      }
   }

    static void onStartAlt(VampireSlayerAutoImpelFeature self, ClientTickEvent.Start start) {
      if (VampireSlayerAutoImpelFeature.mania
         && VampireSlayerAutoImpelFeature.secondaryActive
         && PathfindingEngine.INSTANCE.hasPathfindingEngine()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && MinecraftAccessor.getInstance().gui.overlay() == null) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (!player2.onGround()) {
               if (VampireSlayerAutoImpelFeature.targetPos != null) {
                  BlockPos pos = VampireSlayerAutoImpelFeature.targetPos;
                  BlockPos pos2 = VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET.contains(pos) ? pos : null;
                  if (pos2 != null) {
                     BlockPos pos3 = pos2;
                     Vec3 deltaMovement = player2.getDeltaMovement();
                     double attributeValue = player2.getAttributeValue(Attributes.GRAVITY);
                     double attributeValue2 = player2.getAttributeValue(Attributes.AIR_DRAG_MODIFIER);
                     double value = RangesKt.coerceIn(1.0 - 0.09 * attributeValue2, 0.0, 1.0);
                     double value2 = RangesKt.coerceIn(1.0 - 0.02 * attributeValue2, 0.0, 1.0);
                     double value3 = player2.getY() - (double)pos3.getY() - 1.0;
                     double y = deltaMovement.y;
                     double value4 = 0.0;
                     double value5 = 1.0;

                     for (int i = 0; i < 20; i++) {
                        value4 += value5;
                        value3 += y;
                        if (value3 <= 0.0) {
                           break;
                        }

                        value5 *= value;
                        y = (y - attributeValue) * value2;
                     }

                     double value6 = player2.getX() + deltaMovement.x * value4;
                     double value7 = player2.getZ() + deltaMovement.z * value4;
                     double value8 = Math.toRadians((double)player2.getYRot());
                     double value9 = Math.sin(value8);
                     double value10 = Math.cos(value8);
                     double value11 = (double)player2.getBbWidth() / 2.0 + 0.05;
                     double value12 = 0.3826834323650898;
                     double value13 = value12 * value12;
                     double value14 = RangesKt.coerceIn(value6, (double)pos3.getX() + value11, (double)pos3.getX() + 1.0 - value11) - value6;
                     double value15 = RangesKt.coerceIn(value7, (double)pos3.getZ() + value11, (double)pos3.getZ() + 1.0 - value11) - value7;
                     double value16 = value14 * value14 + value15 * value15;
                     double value17 = value15 * value10 - value14 * value9;
                     double value18 = value17 > 0.0 && value17 * value17 > value16 * value13 ? value16 / 1.69 : value16;

                     for (BlockPos pos4 : ((Iterable<BlockPos>)(VampireSlayerAutoImpelFeature.ACTIVE_TRACKED_SET))) {
                        if (value16 == 0.0) {
                           break;
                        }

                        if (!Objects.equals(pos4, pos3) && PlayerSpatialUtil.isStandableBlock(pos4)) {
                           double value19 = RangesKt.coerceIn(value6, (double)pos4.getX() + value11, (double)pos4.getX() + 1.0 - value11) - value6;
                           double value20 = RangesKt.coerceIn(value7, (double)pos4.getZ() + value11, (double)pos4.getZ() + 1.0 - value11) - value7;
                           double value21 = value19 * value19 + value20 * value20;
                           double value22 = value20 * value10 - value19 * value9;
                           double value23 = value22 > 0.0 && value22 * value22 > value21 * value13 ? value21 / 1.69 : value21;
                           if (value23 < value18) {
                              value14 = value19;
                              value15 = value20;
                              value16 = value21;
                              value17 = value22;
                              value18 = value23;
                           }
                        }
                     }

                     double value24 = Math.sqrt(value16);
                     double value25 = value14 * value10 + value15 * value9;
                     double value26 = value24 * value12;
                     boolean matched = value17 > value26;
                     MovementController.OverrideClientInput.setOverridesDefault(
                        MovementController.OverrideClientInput.INSTANCE, matched, value17 < -value26, value25 > value26, value25 < -value26, null, null, matched, 48, null
                     );
                     return;
                  }
               }
            }
         }
      }
   }

    static boolean isAutoImpel(VampireSlayerAutoImpelFeature self, boolean flag2) {
      if (VampireSlayerAutoImpelFeature.activeImpelAction == null) {
         return false;
      } else {
         VampireSlayerAutoImpelFeature.ImpelAction impelAction2 = VampireSlayerAutoImpelFeature.activeImpelAction;
         if (flag2) {
            if (!self.shouldAutoImpelNow() || VampireSlayerFeature.INSTANCE.isCurrentActive()) {
               return false;
            }

            FireVeilController.INSTANCE.stopTask();
            if (!VampireSlayerAutoImpelFeature.mania || !VampireSlayerAutoImpelFeature.secondaryActive) {
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               VampireSlayerAutoImpelFeature.secondaryActive = false;
            }

            RotationController.INSTANCE.stopIfRunning();
         } else if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && !VampireSlayerAutoImpelFeature.secondaryActive || RotationController.INSTANCE.isRunning()) {
            return false;
         }

         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         MacroBase macroBase;
         if (!flag2 && activeMacro != null && !activeMacro.isPaused()) {
            if (!activeMacro.shouldReturnBack()) {
               return false;
            }

            macroBase = activeMacro;
         } else {
            macroBase = null;
         }

         MacroBase macroBase2 = macroBase;
         if (!flag2 || !VampireSlayerAutoImpelFeature.mania) {
            self.updateAutoImpelCached();
         }
         VampireSlayerAutoImpelFeature.flag = switch (impelAction2) {
            case JUMP -> MovementController.OverrideClientInput.Overrides.INSTANCE.isJump();
            case SNEAK -> MovementController.OverrideClientInput.Overrides.INSTANCE.isSneak();
            default -> null;
         };
         if (macroBase2 != null) {
            macroBase2.pause(MacroInterruptType.VAMPIRE_IMPEL);
            VampireSlayerAutoImpelFeature.statusTracker = macroBase2;
         }

         VampireSlayerAutoImpelFeature.impelAction = impelAction2;
         VampireSlayerAutoImpelFeature.primaryActive = flag2;
         VampireSlayerAutoImpelFeature.activeImpelAction = null;
         VampireSlayerAutoImpelFeature.currentCounter = 0;
         switch (impelAction2) {
            case JUMP:
               VampireSlayerAutoImpelFeature.currentCounter = 5;
               MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, false, null, null, 111, null);
               break;
            case SNEAK:
               MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, null, true, null, 95, null);
               VampireSlayerAutoImpelFeature.currentCounter = 4;
               break;
            case CLICK_UP:
            case CLICK_DOWN:
               RotationController.invokeWithDefaults(
                  RotationController.INSTANCE,
                  new ViewAim(new Rotation(MinecraftAccessor.getPlayer().getYRot(), self.resolveAutoImpel()), 4.0F),
                  new AimSettings(flag2 ? RangesKt.coerceAtMost(self.getRotationDurationMultiplier().doubleValue(), 1.0) : self.getRotationDurationMultiplier().doubleValue(), false, ((Runnable) VampireSlayerAutoImpelFeature::updateAutoImpelHelper)),
                  false,
                  4,
                  null
               );
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }

         return true;
      }
   }

    static void updateAutoImpelPass(VampireSlayerAutoImpelFeature self) {
      if (CooldownTimer.hasElapsedWithDefaults(VampireSlayerAutoImpelFeature.secondaryTimeoutTimer, false, 1, null)) {
         self.handleAutoImpel(true);
      } else {
         switch (VampireSlayerAutoImpelFeature.impelAction) {
            case null:
               break;
            
            default:
               throw new NoWhenBranchMatchedException();
            case JUMP:
               if (VampireSlayerAutoImpelFeature.currentCounter == 0) {
                  VampireSlayerAutoImpelFeature.handleAutoImpelFeature(self, false, 1, null);
               } else {
                  if (MinecraftAccessor.getInstance().gui.screen() == null && MinecraftAccessor.getInstance().gui.overlay() == null) {
                     LocalPlayer player = MinecraftAccessor.getPlayer();
                     if ((player != null) && (player.onGround())) {
                        if (KotlinStdlib.durationCompare(VampireSlayerAutoImpelFeature.secondaryTimeoutTimer.getRemainingDuration(), DurationKt.toDuration(500, DurationUnit.MILLISECONDS))
                           <= 0) {
                           VampireSlayerAutoImpelFeature.currentCounter = 0;
                        } else if (!self.matchesAutoImpel()) {
                           VampireSlayerAutoImpelFeature.currentCounter = 5;
                        } else {
                           int idx = VampireSlayerAutoImpelFeature.currentCounter;
                           VampireSlayerAutoImpelFeature.currentCounter = idx + -1;
                        }
                        break;
                     }
                  }

                  VampireSlayerAutoImpelFeature.currentCounter = 5;
               }
               break;
            case SNEAK:
               VampireSlayerAutoImpelFeature.currentCounter += -1;
               if (VampireSlayerAutoImpelFeature.currentCounter <= 0) {
                  VampireSlayerAutoImpelFeature.handleAutoImpelFeature(self, false, 1, null);
               }
               break;
            case CLICK_UP:
            case CLICK_DOWN:
               if (VampireSlayerAutoImpelFeature.currentCounter > 0) {
                  VampireSlayerAutoImpelFeature.currentCounter += -1;
                  if (VampireSlayerAutoImpelFeature.currentCounter == 0) {
                     self.handleAutoImpel(true);
                  }
               } else if (Math.abs(Rotation.COMPANION.resolveRotation(MinecraftAccessor.getPlayer()).getPitch() - self.resolveAutoImpel())
                  <= 4.0F) {
                  self.updateAutoImpelCore();
               }
         }
      }
   }
}
