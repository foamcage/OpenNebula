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
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Ghast;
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
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.DojoModule;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

/** Extracted helper routines for {@link TenacityChallengeFeature}. */
final class TenacityChallengeTasks {
    private TenacityChallengeTasks() {}

    static void applyPlayer(TenacityChallengeFeature self, LocalPlayer player) {
      HashSet set = new HashSet();
      Vec3 vec2 = self.getVec();
      double value = 64.0;
      int idx = 0;
      AABB bounds = new AABB(
         vec2.x - value - (double)1,
         vec2.y - value - (double)1,
         vec2.z - value - (double)1,
         vec2.x + value + (double)1,
         vec2.y + value + (double)1,
         vec2.z + value + (double)1
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);

      for (ArmorStand armorStand : ((Iterable<ArmorStand>)(KotlinResultUtils.iterable(SequencesKt.filter(SequencesKt.filter(sequence, TenacityChallengeFeature.ConsumerCallbackFallback.INSTANCE), new TenacityChallengeFeature.ConsumerCallbackSecondary(vec2, value)))))) {
         if (!TenacityChallengeFeature.seenSetSecondary.contains(armorStand.getId())) {
            set.add(armorStand.getId());
            TenacityChallengeFeature.TimestampHolder timestampHolder = (TenacityChallengeFeature.TimestampHolder)TenacityChallengeFeature.cacheMap.get(armorStand.getId());
            if (timestampHolder == null) {
               timestampHolder = self.computeTimestampHolder(player, armorStand);
               if (timestampHolder == null) {
                  TenacityChallengeFeature.seenSetSecondary.add(armorStand.getId());
                  continue;
               }

               TenacityChallengeFeature.cacheMap.put(armorStand.getId(), timestampHolder);
            }

            timestampHolder.getQueue().addLast(armorStand.position());
            if (timestampHolder.getQueue().size() > 2) {
               timestampHolder.getQueue().removeFirst();
            }

            timestampHolder.getQueuePrimary().addLast(TuplesKt.to(TenacityChallengeFeature.timestamp, timestampHolder.getVec()));
            if (timestampHolder.getQueuePrimary().size() > 10) {
               timestampHolder.getQueuePrimary().removeFirst();
            }

            if (timestampHolder.getQueue().size() >= 2
               && (!(((Vec3)timestampHolder.getQueue().last()).distanceTo((Vec3)timestampHolder.getQueue().first()) < 0.08) || timestampHolder.hasVecHolderPrimary())) {
               VecHolderPrimary vecHolderPrimary = self.computeVecHolderPrimary(timestampHolder);
               timestampHolder.setVecHolderPrimary(vecHolderPrimary);
               if (vecHolderPrimary != null) {
                  if ((TenacityChallengeFeature.timestamp - timestampHolder.getTimestamp()) % (long)2 == 0L) {
                     timestampHolder.getEntries().add(TenacityChallengeFeature.timestamp - timestampHolder.getTimestamp() + ":" + self.resolveLabelForVec(timestampHolder.getVec()));
                  }

                  if (!timestampHolder.isEnabled()) {
                     timestampHolder.setEnabled(true);
                     timestampHolder.setVecFallback(vecHolderPrimary.getVecSecondary());
                     idx = TenacityChallengeFeature.tickCounter++;
                     int count2 = timestampHolder.getCount();
                     long val = TenacityChallengeFeature.timestamp;
                     String str = self.resolveLabelForVec(timestampHolder.getVec());
                     String text = self.resolveLabelForDistance(Math.hypot(vecHolderPrimary.getVecPrimary().x, vecHolderPrimary.getVecPrimary().z));
                     String text2 = self.resolveLabelForDistance(vecHolderPrimary.getVecPrimary().y);
                     Iterable items2 = vecHolderPrimary.getItems();
                     String text3 = text2;
                     String text4 = text;
                     String text5 = str;
                     long val2 = val;
                     int index = count2;
                     String text6 = "Dojo Tenacity";
                     Iterator it = items2.iterator();
                     Object obj;
                     if (!it.hasNext()) {
                        obj = null;
                     } else {
                        Object item = it.next();
                        if (!it.hasNext()) {
                           obj = item;
                        } else {
                           TenacityChallengeFeature.DistanceHolderPrimary distanceHolderPrimary = (TenacityChallengeFeature.DistanceHolderPrimary)item;
                           double distanceFallback = distanceHolderPrimary.getDistanceFallback();

                           do {
                              Object item2 = it.next();
                              TenacityChallengeFeature.DistanceHolderPrimary distanceHolderPrimary2 = (TenacityChallengeFeature.DistanceHolderPrimary)item2;
                              double distanceFallback2 = distanceHolderPrimary2.getDistanceFallback();
                              if (Double.compare(distanceFallback, distanceFallback2) < 0) {
                                 item = item2;
                                 distanceFallback = distanceFallback2;
                              }
                           } while (it.hasNext());

                           obj = item;
                        }
                     }

                     String text7;
                     label106: {
                        Object item3 = obj;
                        if ((TenacityChallengeFeature.DistanceHolderPrimary)item3 != null) {
                           double distance2 = ((TenacityChallengeFeature.DistanceHolderPrimary)item3).getDistance();
                           text7 = self.resolveLabelForDistancePrimary(distance2);
                           if (text7 != null) {
                              break label106;
                           }
                        }

                        text7 = "?";
                     }

                     String text8;
                     label101: {
                        Vec3 vecSecondary = vecHolderPrimary.getVecSecondary();
                        if (vecSecondary != null) {
                           text8 = self.resolveLabelForVec(vecSecondary);
                           if (text8 != null) {
                              break label101;
                           }
                        }

                        text8 = "past the horizon";
                     }

                     String text9 = self.resolveLabelForDistance(player.getZ());
                     String text10 = self.resolveLabelForDistance(player.getX());
                     String text11 = text8;
                     String text12 = text7;
                     NebulaChatLogger.logText(
                        text6,
                        "Fireball "
                           + index
                           + " on tick "
                           + val2
                           + " at "
                           + text5
                           + ", "
                           + text4
                           + " across and "
                           + text3
                           + " up a tick, down likeliest in "
                           + text12
                           + "t at "
                           + text11
                           + ", player at "
                           + text10
                           + ","
                           + text9
                     );
                  }
               }
            }
         }
      }

      Iterator it2 = SetsKt.minus(TenacityChallengeFeature.cacheMap.keySet(), set).iterator();

      while (it2.hasNext()) {
         int index2 = ((Number)it2.next()).intValue();
         TenacityChallengeFeature.TimestampHolder timestampHolder2 = (TenacityChallengeFeature.TimestampHolder)TenacityChallengeFeature.cacheMap.remove(index2);
         if (timestampHolder2 != null) {
            TenacityChallengeFeature.TimestampHolder timestampHolder3 = timestampHolder2;
            if (timestampHolder3.isEnabled()) {
               Vec3 vec3 = timestampHolder3.getVec();
               Function1 callback = vec -> TenacityChallengeFeature.resolveLabelForVec(vec3, (Vec3) vec);
               long val3 = TenacityChallengeFeature.timestamp;
               long val4 = TenacityChallengeFeature.timestamp - timestampHolder3.getTimestamp();
               String text13 = self.resolveLabelForVec(vec3);
               String text14 = self.resolveLabelForDistance(vec3.distanceTo(player.position()));
               Object item4 = callback.invoke(timestampHolder3.getVecFallback());
               VecHolderPrimary vecHolderPrimary2 = timestampHolder3.getVecHolderPrimary();
               Object item5 = callback.invoke(vecHolderPrimary2 != null ? vecHolderPrimary2.getVecSecondary() : null);
               String formatted = KotlinStringUtils.joinToString(timestampHolder3.getEntries(), " ");
               Object item6 = item5;
               Object item7 = item4;
               String text15 = text14;
               String text16 = text13;
               long val5 = val4;
               long val6 = val3;
               NebulaChatLogger.logText(
                  "Dojo Tenacity",
                  "Fireball "
                     + index2
                     + " gone on tick "
                     + val6
                     + " after "
                     + val5
                     + "t at "
                     + text16
                     + ", "
                     + text15
                     + " from the player, first landing "
                     + item7
                     + " off, last "
                     + item6
                     + " off, track "
                     + formatted
               );
            }
         }
      }
   }

    static Long resolveElapsedMsForPlayer(TenacityChallengeFeature self, LocalPlayer player) {
      long val = self.resolveTimestampForCount(Mth.floor(player.getX()), Mth.floor(player.getZ()));
      if (!TenacityChallengeFeature.seenSetPrimary.contains(val)) {
         return TenacityChallengeFeature.enabledSecondary ? TenacityChallengeFeature.elapsedMs : self.resolveElapsedMsForPlayerPrimary(player);
      } else {
         Pair pair = self.resolvePairForTimestamp(val);
         Map map = (Map)pair.component1();
         Map map2 = (Map)pair.component2();
         if (TenacityChallengeFeature.enabledSecondary) {
            return self.resolveElapsedMsForLookupMap(map, map2);
         } else {
            Iterable values = TenacityChallengeFeature.cacheMap.values();
            Collection list = new ArrayList();

            for (Object item : values) {
               TenacityChallengeFeature.TimestampHolder timestampHolder = (TenacityChallengeFeature.TimestampHolder)item;
               VecHolderPrimary vecHolderPrimary = timestampHolder.getVecHolderPrimary();
               if (vecHolderPrimary != null) {
                  VecHolderPrimary vecHolderPrimary2 = vecHolderPrimary;
                  list.add(vecHolderPrimary2);
               }
            }

            List list2 = (List)list;
            Iterable iterable = list2;
            Collection list3 = new ArrayList();

            for (Object item2 : iterable) {
               VecHolderPrimary vecHolderPrimary3 = (VecHolderPrimary)item2;
               Vec3 vecSecondary = vecHolderPrimary3.getVecSecondary();
               if (vecSecondary != null) {
                  Vec3 vec = vecSecondary;
                  list3.add(vec);
               }
            }

            Iterable iterable2 = (List)list3;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

            for (Object item3 : iterable2) {
               Vec3 vec2 = (Vec3)item3;
               list4.add(TenacityChallengeFeature.INSTANCE.resolveTimestampForCount(Mth.floor(vec2.x), Mth.floor(vec2.z)));
            }

            Set set = CollectionsKt.toSet((List)list4);
            BlockPos pos = TenacityChallengeFeature.blockPos;
            Vec3 vec3 = self.resolveVecForPlayer(player);
            Vec3 vec4 = new Vec3(player.getX(), (double)TenacityChallengeFeature.count + 1.0, player.getZ());
            Long val2 = null;
            double MAX_VALUE = Double.MAX_VALUE;
            TenacityChallengeFeature.DistanceHolder distanceHolder = null;
            List list5 = CollectionsKt.emptyList();

            for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
               long val3 = ((Number)entry.getKey()).longValue();
               double value = ((Number)entry.getValue()).doubleValue();
               if (!(value > 14.0)) {
                  List list6 = self.resolveItemsForTimestamp(val3, map2);
                  Collection collection = CollectionsKt.listOf(vec4);
                  Iterable iterable3 = CollectionsKt.drop(list6, 1);
                  Collection collection2 = collection;
                  Collection list7 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));

                  for (Object item4 : iterable3) {
                     long val4 = ((Number)item4).longValue();
                     list7.add(new Vec3((double)TenacityChallengeFeature.INSTANCE.resolveCountForTimestampPrimary(val4) + 0.5, (double)TenacityChallengeFeature.count + 1.0, (double)TenacityChallengeFeature.INSTANCE.resolveCountForTimestamp(val4) + 0.5));
                  }

                  List list8 = CollectionsKt.plus(collection2, (List)list7);
                  Vec3[] vecs = self.resolveVecArrayForItems(list8);
                  TenacityChallengeFeature.DistanceHolder distanceHolder2 = self.computeDistanceHolder(vecs, list2);
                  double value2 = distanceHolder2.getDistance() * 60.0 * 10.0 / Math.max(self.resolveDistanceForPlayer(player), 0.25)
                     + distanceHolder2.getDistancePrimary() * 600.0
                     + distanceHolder2.getDistance() * (double)self.resolveCountForVec(vecs[distanceHolder2.getCount()]) * 10.0;
                  double value3 = value2
                     + self.resolveDistanceForTimestamp(val3)
                     + (set.contains(val3) ? 2.0 : 0.0)
                     + Math.max(
                           0.0,
                           Math.hypot((double)self.resolveCountForTimestampPrimary(val3) - (double)pos.getX(), (double)self.resolveCountForTimestamp(val3) - (double)pos.getZ()) - 6.5
                        )
                        * 2.0
                     + Math.hypot((double)self.resolveCountForTimestampPrimary(val3) + 0.5 - vec3.x, (double)self.resolveCountForTimestamp(val3) + 0.5 - vec3.z) * 1.0;
                  Iterable iterable4 = TenacityChallengeFeature.itemsSecondary;
                  double value4 = value3;
                  double value5 = 0.0;

                  for (Object item5 : iterable4) {
                     Vec3 vec5 = (Vec3)item5;
                     double value6 = Math.max(
                        0.0, 12.0 - Math.hypot((double)TenacityChallengeFeature.INSTANCE.resolveCountForTimestampPrimary(val3) + 0.5 - vec5.x, (double)TenacityChallengeFeature.INSTANCE.resolveCountForTimestamp(val3) + 0.5 - vec5.z)
                     );
                     value5 += value6;
                  }

                  double value7 = value4
                     + value5 * 0.75
                     + self.resolveDistanceForVecArray(vecs)
                     + value * 0.5
                     + Math.max(0.0, 4.0 - Math.hypot((double)self.resolveCountForTimestampPrimary(val3) + 0.5 - player.getX(), (double)self.resolveCountForTimestamp(val3) + 0.5 - player.getZ()))
                        * 1.0
                     - (TenacityChallengeFeature.elapsedMs != null && val3 == TenacityChallengeFeature.elapsedMs ? 1.5 : 0.0);
                  if (value7 < MAX_VALUE) {
                     MAX_VALUE = value7;
                     val2 = val3;
                     distanceHolder = distanceHolder2;
                     list5 = list6;
                  }
               }
            }

            if (val2 == null) {
               return null;
            } else {
               long val5 = val2;
               TenacityChallengeFeature.itemsFallback = list5;
               if (TenacityChallengeFeature.elapsedMs == null || val5 != TenacityChallengeFeature.elapsedMs) {
                  TenacityChallengeFeature.DistanceHolder distanceHolder3 = self.computeDistanceHolder(self.resolveVecArrayForItems(CollectionsKt.listOf(vec4)), list2);
                  String str;
                  if (distanceHolder != null && distanceHolder.getDistance() >= 0.3) {
                     int countPrimary2 = distanceHolder.getCountPrimary();
                     int idx = distanceHolder.getCount() / 2;
                     int index = MathKt.roundToInt(distanceHolder.getDistancePrimary() * (double)100);
                     int index2 = MathKt.roundToInt(distanceHolder.getDistance() * (double)100);
                     int index3 = idx;
                     int index4 = countPrimary2;
                     str = "risking fireball " + index4 + " in " + index3 + "t, " + index2 + "% hit, " + index + "% on the block";
                  } else {
                     str = val5 == val
                        ? "staying"
                        : (
                           distanceHolder3.getDistance() >= 0.3
                              ? "away from fireball " + distanceHolder3.getCountPrimary() + ", " + MathKt.roundToInt(distanceHolder3.getDistance() * (double)100) + "% hit staying"
                              : "on round"
                        );
                  }

                  String text = str;
                  long val6 = TenacityChallengeFeature.timestamp;
                  int index5 = self.resolveCountForTimestampPrimary(val5);
                  int index6 = self.resolveCountForTimestamp(val5);
                  Double value8 = (Double)map.get(val5);
                  String text2 = value8 != null ? self.resolveLabelForDistancePrimary(value8) : null;
                  int index7 = index6;
                  int index8 = index5;
                  long val7 = val6;
                  NebulaChatLogger.logText(
                     "Dojo Tenacity", "Heading on tick " + val7 + " for " + index8 + "," + index7 + " (" + text2 + " steps), " + text
                  );
               }

               return val5;
            }
         }
      }
   }

    static void applyPlayerPrimary(TenacityChallengeFeature self, LocalPlayer player) {
      float health = player.getHealth();
      boolean isOnFire = player.isOnFire();
      if (TenacityChallengeFeature.ratio > 0.0F && health < TenacityChallengeFeature.ratio - 0.5F) {
         int idx = TenacityChallengeFeature.tickCounterSecondary++;
         Iterable values = TenacityChallengeFeature.cacheMap.values();
         Collection list = new ArrayList();

         for (Object item : values) {
            TenacityChallengeFeature.TimestampHolder timestampHolder = (TenacityChallengeFeature.TimestampHolder)item;
            if (timestampHolder.hasVecHolderPrimary()) {
               list.add(item);
            }
         }

         values = (List)list;
         Iterator it = values.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item2 = it.next();
            if (!it.hasNext()) {
               obj = item2;
            } else {
               TenacityChallengeFeature.TimestampHolder timestampHolder2 = (TenacityChallengeFeature.TimestampHolder)item2;
               double distance = timestampHolder2.getVec().distanceTo(player.position());

               do {
                  Object item3 = it.next();
                  TenacityChallengeFeature.TimestampHolder timestampHolder3 = (TenacityChallengeFeature.TimestampHolder)item3;
                  double distance2 = timestampHolder3.getVec().distanceTo(player.position());
                  if (Double.compare(distance, distance2) > 0) {
                     item2 = item3;
                     distance = distance2;
                  }
               } while (it.hasNext());

               obj = item2;
            }
         }

         TenacityChallengeFeature.TimestampHolder timestampHolder4 = (TenacityChallengeFeature.TimestampHolder)obj;
         obj = "Dojo Tenacity";
         int index = TenacityChallengeFeature.tickCounterSecondary;
         long val = TenacityChallengeFeature.timestamp;
         String str = self.resolveLabelForDistance(player.getX());
         String text = self.resolveLabelForDistance(player.getZ());
         int index2 = (int)self.resolveDistanceForPlayer(player);
         String text2;
         if (timestampHolder4 != null) {
            int index3 = index2;
            String text3 = text;
            String text4 = str;
            long val2 = val;
            int index4 = index;
            String text5 = "Dojo Tenacity";
            int count2 = timestampHolder4.getCount();
            String text6 = TenacityChallengeFeature.INSTANCE.resolveLabelForVec(timestampHolder4.getVec());
            String text7 = TenacityChallengeFeature.INSTANCE.resolveLabelForDistance(timestampHolder4.getVec().distanceTo(player.position()));
            String text8 = text6;
            int index5 = count2;
            String text9 = "fireball " + index5 + " at " + text8 + " (" + text7 + ")";
            obj = text5;
            index = index4;
            val = val2;
            str = text4;
            text = text3;
            index2 = index3;
            text2 = text9;
         } else {
            text2 = null;
         }

         String text10 = text2;
         int index6 = index2;
         String text11 = text;
         String text12 = str;
         long val3 = val;
         int index7 = index;
         NebulaChatLogger.logText(
            (String)obj, "Hit " + index7 + " on tick " + val3 + " at " + text12 + "," + text11 + ", " + index6 + " more left, nearest " + text10
         );
      }

      if (health != TenacityChallengeFeature.ratio || isOnFire != TenacityChallengeFeature.enabledExtra) {
         String text13 = self.resolveLabelForDistancePrimary((double)health);
         String text14 = self.resolveLabelForDistancePrimary((double)player.getMaxHealth());
         String text15 = isOnFire ? ", on fire" : "";
         long val4 = TenacityChallengeFeature.timestamp;
         String text16 = self.resolveLabelForDistance(player.getZ());
         String text17 = self.resolveLabelForDistance(player.getX());
         long val5 = val4;
         String text18 = text15;
         String text19 = text14;
         String text20 = text13;
         NebulaChatLogger.logText("Dojo Tenacity", "Health " + text20 + " of " + text19 + text18 + " on tick " + val5 + " at " + text17 + "," + text16);
      }

      TenacityChallengeFeature.ratio = health;
      TenacityChallengeFeature.enabledExtra = isOnFire;
   }

    static void onRender3DEvent(TenacityChallengeFeature self, Render3DEvent render3DEvent) {
      if (TenacityChallengeFeature.enabled && self.getShowPlan() && TenacityChallengeFeature.blockPos != null) {
         double value = (double)TenacityChallengeFeature.count + 1.0;

         for (TenacityChallengeFeature.TimestampHolder timestampHolder : ((Iterable<TenacityChallengeFeature.TimestampHolder>)(TenacityChallengeFeature.cacheMap.values()))) {
            VecHolderPrimary vecHolderPrimary = timestampHolder.getVecHolderPrimary();
            if (vecHolderPrimary != null) {
               VecHolderPrimary vecHolderPrimary2 = vecHolderPrimary;
               double value2 = Math.min(vecHolderPrimary2.getDistanceAux(), 40.0);
               WorldRender3D.INSTANCE
                  .handleRenderDEventExtra(
                     render3DEvent,
                     vecHolderPrimary2.getVec(),
                     new Vec3(vecHolderPrimary2.transformDistance(value2), value + vecHolderPrimary2.transformDistancePrimary(value2), vecHolderPrimary2.transformDistanceSecondary(value2)),
                     TenacityChallengeFeature.TINT_COLOR,
                     2.0,
                     false
                  );
               Vec3 vecSecondary = vecHolderPrimary2.getVecSecondary();
               if (vecSecondary != null) {
                  Vec3 vec = vecSecondary;
                  BlockPos pos = BlockPos.containing(vec.x, (double)TenacityChallengeFeature.count, vec.z);
                  WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, new AABB(pos), TenacityChallengeFeature.TINT_COLOR_PRIMARY, TenacityChallengeFeature.TINT_COLOR, 1.0, false, false);
               }
            }
         }

         if (TenacityChallengeFeature.elapsedMs != null) {
            long val = TenacityChallengeFeature.elapsedMs;
            AABB bounds = new AABB(
               (double)self.resolveCountForTimestampPrimary(val),
               value,
               (double)self.resolveCountForTimestamp(val),
               (double)self.resolveCountForTimestampPrimary(val) + 1.0,
               value + 0.05,
               (double)self.resolveCountForTimestamp(val) + 1.0
            );
            WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, bounds, TenacityChallengeFeature.TINT_COLOR_SECONDARY, TenacityChallengeFeature.TINT_COLOR_FALLBACK, 2.0, false, false);
            String str;
            if (TenacityChallengeFeature.enabledSecondary) {
               str = "Ending at " + TenacityChallengeFeature.countSecondary + " points";
            } else {
               int idx = TenacityChallengeFeature.countSecondary;
               Iterable values = TenacityChallengeFeature.cacheMap.values();
               int index = idx;
               int index2;
               if (((Collection)values).isEmpty()) {
                  index2 = 0;
               } else {
                  int index3 = 0;

                  for (Object item : values) {
                     TenacityChallengeFeature.TimestampHolder timestampHolder2 = (TenacityChallengeFeature.TimestampHolder)item;
                     if (timestampHolder2.hasVecHolderPrimary()) {
                        if (++index3 < 0) {
                           CollectionsKt.throwCountOverflow();
                        }
                     }
                  }

                  index2 = index3;
               }

               int index4 = index2;
               str = index + " points, " + index4 + " fireballs";
            }

            String text = str;
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               bounds.getCenter().add(0.0, 2.0, 0.0),
               Component.literal(text),
               TenacityChallengeFeature.TINT_COLOR_FALLBACK,
               false,
               0.0,
               false,
               0.0F,
               null,
               240,
               null
            );
         }
      }
   }

    static TenacityChallengeFeature.DistanceHolder computeDistanceHolder(TenacityChallengeFeature self, Vec3[] vecs, List list) {
      double value = 0.0;
      double value2 = 0.0;
      double value3 = 0.0;
      int idx = 0;
      int index = -1;

      for (VecHolderPrimary vecHolderPrimary : ((Iterable<VecHolderPrimary>)(list))) {
         double value4 = 0.0;
         double value5 = 0.0;
         int index2 = 0;
         double value6 = 0.0;
         int index3 = 0;

         boolean[] flags;
         for (flags = new boolean[41]; index3 < 41; index3++) {
            int index4 = RangesKt.coerceAtMost(index3 * 2, vecs.length - 1);
            flags[index3] = Math.hypot(vecHolderPrimary.transformDistance((double)index3) - vecs[index4].x, vecHolderPrimary.transformDistanceSecondary((double)index3) - vecs[index4].z)
               < 1.4000000000000001 + 0.04 * (double)index3;
         }

         boolean[] flags2 = flags;
         double value7 = vecHolderPrimary.getDistance() - -0.2;

         for (TenacityChallengeFeature.DistanceHolderPrimary distanceHolderPrimary : ((Iterable<TenacityChallengeFeature.DistanceHolderPrimary>)(vecHolderPrimary.getItems()))) {
            if (!(distanceHolderPrimary.getDistance() > 42.0)) {
               double MAX_VALUE = Double.MAX_VALUE;
               int index5 = 0;

               for (int i = -2; i < 3; i++) {
                  int index6 = RangesKt.coerceIn((int)((distanceHolderPrimary.getDistance() + (double)i) * (double)2), 0, vecs.length - 1);
                  double value8 = Math.hypot(vecs[index6].x - distanceHolderPrimary.getDistancePrimary(), vecs[index6].z - distanceHolderPrimary.getDistanceSecondary());
                  if (value8 < MAX_VALUE) {
                     MAX_VALUE = value8;
                     index5 = index6;
                  }
               }

               MAX_VALUE = Math.max(0.0, MAX_VALUE - 0.3 - 0.04 * distanceHolderPrimary.getDistance());
               double value9 = self.transformDistance(MAX_VALUE);
               if (value9 < 0.8 && value7 > 0.0) {
                  int index7 = vecHolderPrimary.getDistance() <= 2.3 ? 0 : (int)Math.ceil(distanceHolderPrimary.getDistance() * (vecHolderPrimary.getDistance() - 2.3) / value7);
                  int index8 = index7;
                  int index9 = Math.min((int)distanceHolderPrimary.getDistance(), 40);
                  for (; index8 <= index9; index8++) {
                        if (flags2[index8]) {
                           value9 = 0.8;
                           break;
                        }

                                          }
               }

               value4 += distanceHolderPrimary.getDistanceFallback() * value9;
               if (MAX_VALUE < 1.2) {
                  value5 += distanceHolderPrimary.getDistanceFallback();
               }

               if (distanceHolderPrimary.getDistanceFallback() * value9 > value6) {
                  value6 = distanceHolderPrimary.getDistanceFallback() * value9;
                  index2 = index5;
               }
            }
         }

         value4 = Math.min(value4, 1.0);
         value += value4;
         value2 += value5;
         if (value4 > value3) {
            value3 = value4;
            idx = index2;
            index = vecHolderPrimary.getCount();
         }
      }

      return new TenacityChallengeFeature.DistanceHolder(value, Math.min(value2, 1.0), idx, index);
   }

    static void updateStateFallback(TenacityChallengeFeature self) {
      Iterable iterable = TenacityChallengeFeature.seenSetPrimary;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         long val = ((Number)item).longValue();
         if (!TenacityChallengeFeature.INSTANCE.canHandleCount(TenacityChallengeFeature.INSTANCE.resolveCountForTimestampPrimary(val), TenacityChallengeFeature.count, TenacityChallengeFeature.INSTANCE.resolveCountForTimestamp(val))) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      Iterator it = list2.iterator();

      while (it.hasNext()) {
         long val2 = ((Number)it.next()).longValue();
         TenacityChallengeFeature.seenSetPrimary.remove(val2);
         Vec3 vec = new Vec3((double)self.resolveCountForTimestampPrimary(val2) + 0.5, (double)TenacityChallengeFeature.count + 0.5, (double)self.resolveCountForTimestamp(val2) + 0.5);
         Iterable values = TenacityChallengeFeature.cacheMap.values();
         Collection list3 = new ArrayList();

         for (Object item2 : values) {
            TenacityChallengeFeature.TimestampHolder timestampHolder = (TenacityChallengeFeature.TimestampHolder)item2;
            if (timestampHolder.hasVecHolderPrimary()) {
               list3.add(item2);
            }
         }

         values = (List)list3;
         Iterator it2 = values.iterator();
         Object obj;
         if (!it2.hasNext()) {
            obj = null;
         } else {
            Object item3 = it2.next();
            if (!it2.hasNext()) {
               obj = item3;
            } else {
               TenacityChallengeFeature.TimestampHolder timestampHolder2 = (TenacityChallengeFeature.TimestampHolder)item3;
               double distance = timestampHolder2.getVec().distanceTo(vec);

               do {
                  Object item4 = it2.next();
                  TenacityChallengeFeature.TimestampHolder timestampHolder3 = (TenacityChallengeFeature.TimestampHolder)item4;
                  double distance2 = timestampHolder3.getVec().distanceTo(vec);
                  if (Double.compare(distance, distance2) > 0) {
                     item3 = item4;
                     distance = distance2;
                  }
               } while (it2.hasNext());

               obj = item3;
            }
         }

         label65: {
            TenacityChallengeFeature.TimestampHolder timestampHolder4 = (TenacityChallengeFeature.TimestampHolder)obj;
            if (timestampHolder4 != null) {
               obj = "fireball " + timestampHolder4.getCount() + " " + TenacityChallengeFeature.INSTANCE.resolveLabelForDistance(timestampHolder4.getVec().distanceTo(vec)) + " off";
               if (obj != null) {
                  break label65;
               }
            }

            obj = "no fireball near";
         }

         String str = (String)obj;
         int idx = self.resolveCountForTimestampPrimary(val2);
         int index = self.resolveCountForTimestamp(val2);
         long val3 = TenacityChallengeFeature.timestamp;
         int count2 = TenacityChallengeFeature.seenSetPrimary.size();
         int count3 = TenacityChallengeFeature.seenSet.size();
         int index2 = count2;
         long val4 = val3;
         int index3 = index;
         int index4 = idx;
         NebulaChatLogger.logText(
            "Dojo Tenacity", "Block " + index4 + "," + index3 + " broke on tick " + val4 + ", " + str + ", " + index2 + " of " + count3 + " left"
         );
      }
   }

    static Long resolveElapsedMsForLookupMap(TenacityChallengeFeature self, Map map, Map map2) {
      Iterable keys = map.keySet();
      Collection list = new ArrayList();

      for (Object item : keys) {
         long val = ((Number)item).longValue();
         Iterable iterable = TenacityChallengeFeature.itemsExtra;
         boolean matched;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = false;
         } else {
            label86: {
               for (Object item2 : iterable) {
                  Pair pair = (Pair)item2;
                  int idx = ((Number)pair.component1()).intValue();
                  int index = ((Number)pair.component2()).intValue();
                  if (!TenacityChallengeFeature.seenSet.contains(TenacityChallengeFeature.INSTANCE.resolveTimestampForCount(TenacityChallengeFeature.INSTANCE.resolveCountForTimestampPrimary(val) + idx, TenacityChallengeFeature.INSTANCE.resolveCountForTimestamp(val) + index))) {
                     matched = true;
                     break label86;
                  }
               }

               matched = false;
            }
         }

         if (matched) {
            list.add(item);
         }
      }

      keys = (List)list;
      Iterator it = keys.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item3 = it.next();
         if (!it.hasNext()) {
            obj = (Long)item3;
         } else {
            long val2 = ((Number)item3).longValue();
            double value = ((Number)map.get(val2)).doubleValue();

            do {
               Object item4 = it.next();
               long val3 = ((Number)item4).longValue();
               double value2 = ((Number)map.get(val3)).doubleValue();
               if (Double.compare(value, value2) > 0) {
                  item3 = item4;
                  value = value2;
               }
            } while (it.hasNext());

            obj = (Long)item3;
         }
      }

      if (obj == null) {
         return null;
      } else {
         long val4 = ((Number)(obj)).longValue();
         TenacityChallengeFeature.itemsFallback = self.resolveItemsForTimestamp(val4, map2);
         if (TenacityChallengeFeature.elapsedMs == null || val4 != TenacityChallengeFeature.elapsedMs) {
            NebulaChatLogger.logText(
               "Dojo Tenacity", "Walking to the edge at " + self.resolveCountForTimestampPrimary(val4) + "," + self.resolveCountForTimestamp(val4) + " to end the test"
            );
         }

         return val4;
      }
   }

    static Long resolveElapsedMsForPlayerPrimary(TenacityChallengeFeature self, LocalPlayer player) {
      int idx = Mth.floor(player.getX());
      int index = Mth.floor(player.getZ());
      Iterable iterable = TenacityChallengeFeature.itemsAux;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         int index2 = ((Number)pair.component1()).intValue();
         int index3 = ((Number)pair.component2()).intValue();
         list.add(TenacityChallengeFeature.INSTANCE.resolveTimestampForCount(idx + index2, index + index3));
      }

      iterable = (List)list;
      list = new ArrayList();

      for (Object item2 : iterable) {
         long val = ((Number)item2).longValue();
         if (TenacityChallengeFeature.seenSetPrimary.contains(val)) {
            list.add(item2);
         }
      }

      iterable = (List)list;
      Iterator it = iterable.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item3 = it.next();
         if (!it.hasNext()) {
            obj = (Long)item3;
         } else {
            long val2 = ((Number)item3).longValue();
            double value = Math.hypot((double)TenacityChallengeFeature.INSTANCE.resolveCountForTimestampPrimary(val2) + 0.5 - player.getX(), (double)TenacityChallengeFeature.INSTANCE.resolveCountForTimestamp(val2) + 0.5 - player.getZ());

            do {
               Object item4 = it.next();
               long val3 = ((Number)item4).longValue();
               double value2 = Math.hypot((double)TenacityChallengeFeature.INSTANCE.resolveCountForTimestampPrimary(val3) + 0.5 - player.getX(), (double)TenacityChallengeFeature.INSTANCE.resolveCountForTimestamp(val3) + 0.5 - player.getZ());
               if (Double.compare(value, value2) > 0) {
                  item3 = item4;
                  value = value2;
               }
            } while (it.hasNext());

            obj = (Long)item3;
         }
      }

      if (obj == null) {
         return TenacityChallengeFeature.elapsedMs;
      } else {
         long val4 = ((Number)(obj)).longValue();
         TenacityChallengeFeature.itemsFallback = CollectionsKt.listOf(Long.valueOf(val4));
         if (TenacityChallengeFeature.elapsedMs == null || val4 != TenacityChallengeFeature.elapsedMs) {
            long val5 = TenacityChallengeFeature.timestamp;
            String str = self.resolveLabelForDistance(player.getX());
            String text = self.resolveLabelForDistance(player.getZ());
            int index4 = self.resolveCountForTimestamp(val4);
            int index5 = self.resolveCountForTimestampPrimary(val4);
            String text2 = text;
            String text3 = str;
            long val6 = val5;
            NebulaChatLogger.logText(
               "Dojo Tenacity", "Off whole floor on tick " + val6 + " at " + text3 + "," + text2 + ", stepping onto " + index5 + "," + index4
            );
         }

         return val4;
      }
   }

    static void applyLabel(TenacityChallengeFeature self, String str) {
      String text = self.resolveLabelForDistance((double)TenacityChallengeFeature.timestamp / 20.0);
      int idx = TenacityChallengeFeature.countSecondary;
      int index = TenacityChallengeFeature.tickCounter;
      int index2 = TenacityChallengeFeature.tickCounterSecondary;
      int index3 = TenacityChallengeFeature.tickCounterPrimary;
      int index4 = TenacityChallengeFeature.seenSet.size() - TenacityChallengeFeature.seenSetPrimary.size();
      int index5 = index3;
      int index6 = index2;
      int index7 = index;
      int index8 = idx;
      String text2 = text;
      NebulaChatLogger.logText(
         "Dojo Tenacity",
         "Tenacity over after "
            + text2
            + " s, "
            + str
            + ": "
            + index8
            + " points, "
            + index7
            + " fireballs, "
            + index6
            + " hits, "
            + index5
            + " pushes, "
            + index4
            + " blocks broken"
      );
      if (!TenacityChallengeFeature.queuePrimary.isEmpty()) {
         NebulaChatLogger.logText(
            "Dojo Tenacity",
            "Last moves: " + KotlinStringUtils.joinToString(TenacityChallengeFeature.queuePrimary, " | ")
         );
      }

      TenacityChallengeFeature.queuePrimary.clear();
      self.updateStatePrimary();
      TenacityChallengeFeature.enabled = false;
      TenacityChallengeFeature.blockPos = null;
      TenacityChallengeFeature.seenSet.clear();
      TenacityChallengeFeature.seenSetPrimary.clear();
      TenacityChallengeFeature.cacheMap.clear();
      TenacityChallengeFeature.seenSetSecondary.clear();
      TenacityChallengeFeature.countPrimary = 0;
      TenacityChallengeFeature.itemsSecondary = CollectionsKt.emptyList();
      TenacityChallengeFeature.cacheMapPrimary.clear();
      TenacityChallengeFeature.countSecondary = 0;
      TenacityChallengeFeature.elapsedMs = null;
      TenacityChallengeFeature.itemsFallback = CollectionsKt.emptyList();
      TenacityChallengeFeature.enabledSecondary = false;
      TenacityChallengeFeature.distance = 0.0;
      TenacityChallengeFeature.ratio = -1.0F;
      TenacityChallengeFeature.enabledExtra = false;
      TenacityChallengeFeature.factor = null;
      TenacityChallengeFeature.elapsedMsPrimary = null;
      TenacityChallengeFeature.countFallback = 1;
      TenacityChallengeFeature.score = null;
      TenacityChallengeFeature.queue.clear();
      TenacityChallengeFeature.timestampPrimary = Long.MIN_VALUE;
      TenacityChallengeFeature.tickCounter = 0;
      TenacityChallengeFeature.tickCounterPrimary = 0;
      TenacityChallengeFeature.tickCounterSecondary = 0;
   }

    static VecHolderPrimary computeVecHolderPrimary(TenacityChallengeFeature self, TenacityChallengeFeature.TimestampHolder timestampHolder) {
      ArrayDeque queuePrimary2 = timestampHolder.getQueuePrimary();
      if (queuePrimary2.size() < 2) {
         return null;
      } else {
         Iterable iterable = queuePrimary2;
         double value = 0.0;

         for (Object item : iterable) {
            Pair pair = (Pair)item;
            double value2 = (double)((Number)pair.getFirst()).longValue();
            value += value2;
         }

         double value3 = value / (double)queuePrimary2.size();
         Iterable iterable2 = queuePrimary2;
         double value4 = 0.0;

         for (Object item2 : iterable2) {
            Pair pair2 = (Pair)item2;
            double value5 = (((Number)pair2.getFirst()).doubleValue() - value3) * (((Number)pair2.getFirst()).doubleValue() - value3);
            value4 += value5;
         }

         if (value4 <= 0.0) {
            return null;
         } else {
            Pair pair3 = TenacityChallengeFeature.resolvePairForQueue(queuePrimary2, value4, value3, ((kotlin.jvm.functions.Function1) vec -> TenacityChallengeFeature.resolveDistanceForVec((Vec3) vec)));
            double value6 = ((Number)pair3.component1()).doubleValue();
            double value7 = ((Number)pair3.component2()).doubleValue();
            Pair pair4 = TenacityChallengeFeature.resolvePairForQueue(queuePrimary2, value4, value3, ((kotlin.jvm.functions.Function1) vec -> TenacityChallengeFeature.resolveDistanceForVecSecondary((Vec3) vec)));
            double value8 = ((Number)pair4.component1()).doubleValue();
            double value9 = ((Number)pair4.component2()).doubleValue();
            Pair pair5 = TenacityChallengeFeature.resolvePairForQueue(queuePrimary2, value4, value3, ((kotlin.jvm.functions.Function1) vec -> TenacityChallengeFeature.resolveDistanceForVecPrimary((Vec3) vec)));
            double value10 = ((Number)pair5.component1()).doubleValue();
            double value11 = ((Number)pair5.component2()).doubleValue();
            if (Math.hypot(value7, Math.hypot(value9, value11)) < 0.08) {
               return null;
            } else {
               double value12 = Math.hypot(value7, value11);
               Double value13;
               if (value12 < 0.08) {
                  value13 = null;
               } else {
                  double value14 = value7 / value12;
                  double value15 = value11 / value12;
                  double value16 = (timestampHolder.getVecPrimary().x - timestampHolder.getVecAlt().x) * value14 + (timestampHolder.getVecPrimary().z - timestampHolder.getVecAlt().z) * value15;
                  double value17 = (value6 - timestampHolder.getVecAlt().x) * value14 + (value10 - timestampHolder.getVecAlt().z) * value15;
                  value13 = (value16 - value17) / value12;
               }

               Double value18 = value13;
               return new VecHolderPrimary(
                  timestampHolder.getCount(),
                  new Vec3(value6, value8, value10),
                  new Vec3(value7, value9, value11),
                  value8 - ((double)TenacityChallengeFeature.count + 1.0),
                  value18,
                  queuePrimary2.size() >= 10
               );
            }
         }
      }
   }

    static TenacityChallengeFeature.TimestampHolder computeTimestampHolder(TenacityChallengeFeature self, LocalPlayer player, ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      String str = customName != null ? customName.getString() : null;
      if (str == null) {
         str = "";
      }

      String text = str;
      if (text.length() > 0) {
         if (text.contains("\u2737") && armorStand.position().distanceTo(player.position()) < 4.0) {
            self.applyPlayer(player, text);
         }

         return null;
      } else {
         String path = BuiltInRegistries.ITEM.getKey(armorStand.getItemBySlot(EquipmentSlot.HEAD).getItem()).getPath();
         if (!Objects.equals(path, "air")) {
            int id = armorStand.getId();
            long val = TenacityChallengeFeature.timestamp;
            String text2 = self.resolveLabelForVec(armorStand.position());
            long val2 = val;
            int idx = id;
            NebulaChatLogger.logText("Dojo Tenacity", "Armor stand " + idx + " on tick " + val2 + " at " + text2 + " wears " + path);
         }

         Iterable values = TenacityChallengeFeature.cacheMapPrimary.values();
         Iterator it = values.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item = it.next();
            if (!it.hasNext()) {
               obj = item;
            } else {
               TenacityChallengeFeature.VecHolder vecHolder = (TenacityChallengeFeature.VecHolder)item;
               double value = Math.hypot(vecHolder.getVec().x - armorStand.getX(), vecHolder.getVec().z - armorStand.getZ());

               do {
                  Object item2 = it.next();
                  TenacityChallengeFeature.VecHolder vecHolder2 = (TenacityChallengeFeature.VecHolder)item2;
                  double value2 = Math.hypot(vecHolder2.getVec().x - armorStand.getX(), vecHolder2.getVec().z - armorStand.getZ());
                  if (Double.compare(value, value2) > 0) {
                     item = item2;
                     value = value2;
                  }
               } while (it.hasNext());

               obj = item;
            }
         }

         TenacityChallengeFeature.VecHolder vecHolder3 = (TenacityChallengeFeature.VecHolder)obj;
         if (vecHolder3 != null) {
            TenacityChallengeFeature.VecHolder vecHolder4 = Math.hypot(vecHolder3.getVec().x - armorStand.getX(), vecHolder3.getVec().z - armorStand.getZ()) <= 4.0 ? vecHolder3 : null;
            if (vecHolder4 != null) {
               TenacityChallengeFeature.INSTANCE.applyVecHolder(vecHolder4);
            }
         }

         return new TenacityChallengeFeature.TimestampHolder(armorStand.getId(), TenacityChallengeFeature.timestamp, armorStand.position(), player.position());
      }
   }
}
