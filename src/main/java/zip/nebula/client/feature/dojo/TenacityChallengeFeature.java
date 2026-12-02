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
public final class TenacityChallengeFeature implements FeatureBase {
   public static final TenacityChallengeFeature INSTANCE = new TenacityChallengeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(TenacityChallengeFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(TenacityChallengeFeature.class, "showPlan", "getShowPlan()Z", 0)
      };
   public static final SettingCategory tenacityChallengeCategory = ConfigManager.getOrCreateCategoryWithDefaults(DojoModule.INSTANCE.getConfigManager(), "Tenacity Challenge", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Fireball Dodge",
      "Keeps out of the ghasts' fireballs and off the holes they leave in the Tenacity challenge's platform.",
      null,
      null,
      24,
      null
   );
   public static final ToggleSetting showPlanSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Show Plan",
      "Marks each fireball's path and where it may come down, and the block the player heads for, with or without Fireball Dodge.",
      null,
      null,
      24,
      null
   );
   public static final List items;
   public static final List itemsPrimary;
   public static final int[] countArray;
   public static final Set itemSet;
   public static final Regex PATTERN;
   public static final Color TINT_COLOR;
   public static final Color TINT_COLOR_PRIMARY;
   public static final Color TINT_COLOR_SECONDARY;
   public static final Color TINT_COLOR_FALLBACK;
   public static boolean enabled;
   public static boolean enabledPrimary;
   public static long timestamp;
   public static BlockPos blockPos;
   public static int count;
   public static final HashSet seenSet;
   public static final HashSet seenSetPrimary;
   public static final HashMap cacheMap;
   public static final HashSet seenSetSecondary;
   public static int countPrimary;
   public static List itemsSecondary;
   public static final HashMap cacheMapPrimary;
   public static int countSecondary;
   public static Long elapsedMs;
   public static List itemsFallback;
   public static boolean enabledSecondary;
   public static boolean enabledFallback;
   public static Float factor;
   public static Long elapsedMsPrimary;
   public static int countFallback;
   public static Double score;
   public static final ArrayDeque queue;
   public static long timestampPrimary;
   public static double distance;
   public static float ratio;
   public static boolean enabledExtra;
   public static int tickCounter;
   public static int tickCounterPrimary;
   public static int tickCounterSecondary;
   public static final ArrayDeque queuePrimary;
   public static final MutableBlockPos mutableBlockPos;
   public static final List itemsExtra;
   public static final List itemsAux;

   boolean canHandleCount(int idx, int index, int offset) {
      BlockState blockState = MinecraftAccessor.getLevel().getBlockState(mutableBlockPos.set(idx, index, offset));
      return !blockState.isAir() && blockState.getFluidState().isEmpty();
   }

   String resolveLabelForDistance(double doubleVal) {
      Locale ROOT = Locale.ROOT;
      String str = "%.2f";
      Object[] objs = new Object[]{doubleVal};
      return String.format(ROOT, str, objs);
   }

   int resolveCountForTimestamp(long longVal) {
      return (int)longVal;
   }

   public static final List getItemsPrimary() {
      return itemsPrimary;
   }

   void updateState() {
      Vec3 vec = this.getVec();
      double value = 64.0;
      AABB bounds = new AABB(
         vec.x - value - (double)1,
         vec.y - value - (double)1,
         vec.z - value - (double)1,
         vec.x + value + (double)1,
         vec.y + value + (double)1,
         vec.z + value + (double)1
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      List list = SequencesKt.toList(
         SequencesKt.filter(SequencesKt.filter(sequence, TenacityChallengeFeature.ConsumerCallback.INSTANCE), new TenacityChallengeFeature.ConsumerCallbackPrimary(vec, value))
      );
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         Ghast ghast2 = (Ghast)item;
         list2.add(ghast2.position());
      }

      itemsSecondary = (List)list2;
      Object keys = cacheMapPrimary.keySet();
      Iterable iterable2 = list;
      Set set = ((Set) keys);
      Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

      for (Object item2 : iterable2) {
         Ghast ghast3 = (Ghast)item2;
         list3.add(ghast3.getId());
      }

      set.retainAll(CollectionsKt.toSet((List)list3));

      for (Ghast ghast4 : ((Iterable<Ghast>)(list))) {
         Map map = cacheMapPrimary;
         Integer id = ghast4.getId();
         Object obj = map.get(id);
         if (obj == null) {
            Object vecHolder = new TenacityChallengeFeature.VecHolder(ghast4.getId(), ghast4.position());
            map.put(id, ((TenacityChallengeFeature.VecHolder) vecHolder));
            keys = ((vecHolder));
         } else {
            keys = obj;
         }

         ((TenacityChallengeFeature.VecHolder)(keys)).setVec(ghast4.position());
      }

      if (list.size() != countPrimary) {
         countPrimary = list.size();
         int idx = countPrimary;
         long val = timestamp;
         String str = KotlinStringUtils.joinToString(list, " | ", ((kotlin.jvm.functions.Function1) ghast -> TenacityChallengeFeature.resolveTextForGhast((Ghast) ghast)));
         long val2 = val;
         NebulaChatLogger.logText("Dojo Tenacity", idx + " ghasts on tick " + val2 + ": " + str);
      }
   }

   final boolean checkNativePlayer(LocalPlayer player) {
      if (!player.onGround()) {
         return false;
      }
      BlockPos pos = player.blockPosition();
      int floorY = pos.getY() - 1;
      int startX = pos.getX();
      int startZ = pos.getZ();
      if (!this.canHandleCount(startX, floorY, startZ)) {
         return false;
      }
      HashSet visited = new HashSet();
      ArrayDeque frontier = new ArrayDeque();
      long startKey = this.resolveTimestampForCount(startX, startZ);
      visited.add(startKey);
      frontier.add(startKey);
      while (!frontier.isEmpty() && visited.size() < 400) {
         long cur = ((Number) frontier.removeFirst()).longValue();
         int cx = this.resolveCountForTimestampPrimary(cur);
         int cz = this.resolveCountForTimestamp(cur);
         for (Object offsetObj : itemsExtra) {
            Pair offset = (Pair) offsetObj;
            int nx = cx + ((Number) offset.component1()).intValue();
            int nz = cz + ((Number) offset.component2()).intValue();
            long nKey = this.resolveTimestampForCount(nx, nz);
            if (!visited.contains(nKey) && this.canHandleCount(nx, floorY, nz)) {
               visited.add(nKey);
               frontier.add(nKey);
            }
         }
      }
      if (visited.size() < 25) {
         NebulaChatLogger.logText("Dojo Tenacity", "Only " + visited.size() + " blocks under the player at " + pos + ", not an arena");
         this.applyLabelPrimary("no platform under the player");
         return false;
      }
      count = floorY;
      CollectionsKt.addAll(seenSet, visited);
      CollectionsKt.addAll(seenSetPrimary, visited);
      List<Integer> xs = new ArrayList<>(visited.size());
      List<Integer> zs = new ArrayList<>(visited.size());
      for (Object kObj : visited) {
         long k = ((Number) kObj).longValue();
         xs.add(this.resolveCountForTimestampPrimary(k));
         zs.add(this.resolveCountForTimestamp(k));
      }
      int minX = CollectionsKt.minOrThrow(xs);
      int maxX = CollectionsKt.maxOrThrow(xs);
      int minZ = CollectionsKt.minOrThrow(zs);
      int maxZ = CollectionsKt.maxOrThrow(zs);
      blockPos = new BlockPos((minX + maxX) / 2, floorY + 1, (minZ + maxZ) / 2);
      String blockName = BuiltInRegistries.BLOCK.getKey(
         MinecraftAccessor.getLevel().getBlockState(mutableBlockPos.set(startX, floorY, startZ)).getBlock()
      ).getPath();
      NebulaChatLogger.logText(
         "Dojo Tenacity",
         "Platform of " + visited.size() + " " + blockName + " blocks at y " + floorY + ", x " + minX + ".." + maxX + ", z " + minZ + ".." + maxZ + ", middle " + blockPos
      );
      return true;
   }

   public static final String resolveLabelForVec(Vec3 vec, Vec3 vec2) {
      if (vec2 != null) {
         String str = INSTANCE.resolveLabelForDistance(Math.hypot(vec2.x - vec.x, vec2.z - vec.z));
         if (str != null) {
            return str;
         }
      }

      return "-";
   }

   int resolveCountForDistance(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
      double value = doubleVal - doubleVal2;
      if (Math.abs(value) <= doubleVal4) {
         return 0;
      } else {
         double value2 = doubleVal3 * value > 0.0 ? Math.abs(doubleVal3) / 0.45399999999999996 : 0.0;
         return value2 >= Math.abs(value) - doubleVal4 / (double)2 ? 0 : (int)Math.signum(value);
      }
   }

   void applyVec(Vec3 vec) {
      Iterable values = cacheMap.values();
      Collection list = new ArrayList();

      for (Object item : values) {
         TenacityChallengeFeature.TimestampHolder timestampHolder = (TenacityChallengeFeature.TimestampHolder)item;
         if (!timestampHolder.getQueue().isEmpty()) {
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
            double distance2 = ((Vec3)timestampHolder2.getQueue().last()).distanceTo(vec);

            do {
               Object item3 = it.next();
               TenacityChallengeFeature.TimestampHolder timestampHolder3 = (TenacityChallengeFeature.TimestampHolder)item3;
               double distance3 = ((Vec3)timestampHolder3.getQueue().last()).distanceTo(vec);
               if (Double.compare(distance2, distance3) > 0) {
                  item2 = item3;
                  distance2 = distance3;
               }
            } while (it.hasNext());

            obj = item2;
         }
      }

      obj = obj;
      if ((TenacityChallengeFeature.TimestampHolder)obj != null) {
         TenacityChallengeFeature.TimestampHolder timestampHolder4 = (TenacityChallengeFeature.TimestampHolder)obj;
         Vec3 vec2 = vec.subtract((Vec3)timestampHolder4.getQueue().last());
         if (vec2.length() <= 3.5) {
            timestampHolder4.setVecSecondary(vec2);
         }
      }
   }

   void applyPlayer(LocalPlayer player) {
        TenacityChallengeTasks.applyPlayer(this, player);
    }

   public static final CharSequence resolveTextForPlayer(LocalPlayer player, TenacityChallengeFeature.TimestampHolder timestampHolder) {
      int count2 = timestampHolder.getCount();
      String str = INSTANCE.resolveLabelForVec(timestampHolder.getVec());
      String text = INSTANCE.resolveLabelForDistance(timestampHolder.getVec().distanceTo(player.position()));
      String text2 = str;
      int idx = count2;
      return "fireball " + idx + " at " + text2 + " (" + text + ")";
   }

   public static final double resolveDistanceForVec(Vec3 vec) {
      return vec.x;
   }

   Vec3 getVec() {
      if (blockPos != null) {
         BlockPos pos = blockPos;
         Vec3 vec = Vec3.atCenterOf(pos);
         if (vec != null) {
            return vec;
         }
      }

      return MinecraftAccessor.getPlayer().position();
   }

   Long resolveElapsedMsForVecHolder(TenacityChallengeFeature.VecHolder vecHolder) {
      Long elapsedMs2 = vecHolder.getElapsedMs();
      if (elapsedMs2 == null) {
         return null;
      } else {
         long val = elapsedMs2;
         elapsedMs2 = vecHolder.getElapsedMsPrimary();
         long val2 = elapsedMs2 != null ? elapsedMs2 : (long)countArray[RangesKt.coerceIn(cacheMapPrimary.size() - 1, 0, countArray.length - 1)];
         long val3 = val + val2;

         while (val3 < timestamp - (long)5) {
            val3 += val2;
         }

         return val3;
      }
   }

   void applyPlayer(LocalPlayer player, String str) {
      Iterable values = cacheMap.values();
      Collection list = new ArrayList();

      for (Object item : values) {
         TenacityChallengeFeature.TimestampHolder timestampHolder2 = (TenacityChallengeFeature.TimestampHolder)item;
         if (timestampHolder2.hasVecHolderPrimary()) {
            list.add(item);
         }
      }

      values = (List)list;
      List list2 = CollectionsKt.take(CollectionsKt.sortedWith(values, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         TenacityChallengeFeature.TimestampHolder cmpTimestampHolder = (TenacityChallengeFeature.TimestampHolder)_cmpA1;
         Comparable cmpComparable = cmpTimestampHolder.getVec().distanceTo((player).position());
         cmpTimestampHolder = (TenacityChallengeFeature.TimestampHolder)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         return ComparisonsKt.compareValues(cmpComparable2, cmpTimestampHolder.getVec().distanceTo((player).position()));
      })), 2);
      String text = "Dojo Tenacity";
      String text2 = str;
      long val = timestamp;
      String text3 = this.resolveLabelForDistance(player.getX());
      String text4 = this.resolveLabelForDistance(player.getZ());
      String text5;
      if (elapsedMs != null) {
         long val2 = elapsedMs.longValue();
         String text6 = text4;
         String text7 = text3;
         long val3 = val;
         String text8 = "Dojo Tenacity";
         String text9 = INSTANCE.resolveCountForTimestampPrimary(val2) + "," + INSTANCE.resolveCountForTimestamp(val2);
         text = text8;
         text2 = str;
         val = val3;
         text3 = text7;
         text4 = text6;
         text5 = text9;
      } else {
         text5 = null;
      }

      String formatted = KotlinStdlib.joinToString(list2, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) timestampHolder -> TenacityChallengeFeature.resolveTextForPlayer(player, (TenacityChallengeFeature.TimestampHolder) timestampHolder)), 31);
      String text10 = text5;
      String text11 = text4;
      String text12 = text3;
      long val4 = val;
      String text13 = text2;
      NebulaChatLogger.logText(
         text, "Hit for " + text13 + " on tick " + val4 + " at " + text12 + "," + text11 + ", heading for " + text10 + ", nearest " + formatted
      );
   }

   List resolveItemsForTimestamp(long longVal, Map map) {
      ArrayList list = new ArrayList();
      Long val = longVal;

      while (val != null) {
         list.add(val);
         val = (Long)map.get(val);
      }

      return CollectionsKt.asReversedMutable(list);
   }

   void updateStatePrimary() {
      if (enabledFallback) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         enabledFallback = false;
      }
   }


   int resolveCountForVec(Vec3 vec) {
      int idx = Mth.floor(vec.x);
      int index = Mth.floor(vec.z);
      int index2 = 0;
      byte sizeDp = 3;
      int index3 = -sizeDp;
      for (; index3 <= sizeDp; index3++) {
            int index4 = -sizeDp;
            for (; index4 <= sizeDp; index4++) {
                  if (Math.hypot((double)index3, (double)index4) <= 3.0 && !seenSetPrimary.contains(this.resolveTimestampForCount(idx + index3, index + index4))) {
                     index2++;
                  }

                              }

                  }

      return index2;
   }

   Vec3 resolveVecForPlayer(LocalPlayer player) {
      BlockPos pos = blockPos;
      double value = (double)pos.getX() + 0.5;
      double value2 = (double)pos.getZ() + 0.5;
      boolean flag = Math.hypot(player.getX() - value, player.getZ() - value2) >= 2.5;
      double value3 = flag ? Math.atan2(player.getZ() - value2, player.getX() - value) : (score != null ? score : 0.0);
      Double value4 = score;
      if (flag && value4 != null) {
         queue.addLast(Mth.wrapDegrees(Math.toDegrees(value3 - value4)) * (double)countFallback);
         if (queue.size() > 100) {
            queue.removeFirst();
         }
      }

      score = value3;
      if (queue.size() >= 100 && CollectionsKt.sumOfDouble(queue) < 20.0) {
         countFallback = -countFallback;
         queue.clear();
         long val = timestamp;
         String str = this.resolveLabelForDistance(player.getZ());
         String text = this.resolveLabelForDistance(player.getX());
         long val2 = val;
         NebulaChatLogger.logText("Dojo Tenacity", "Turning round on tick " + val2 + " at " + text + "," + str + ", the lap got stuck");
      }

      double value5 = 5.0 + 1.0 * Math.sin((double)(timestamp * (long)2) * Math.PI / (double)400);
      double value6 = value3 + (double)countFallback * Math.toRadians(40.0);
      return new Vec3(value + value5 * Math.cos(value6), 0.0, value2 + value5 * Math.sin(value6));
   }

   public static final void processVec(Vec3 vec) {
      INSTANCE.applyVec(vec);
   }

   String resolveLabelForDistancePrimary(double doubleVal) {
      Locale ROOT = Locale.ROOT;
      String str = "%.1f";
      Object[] objs = new Object[]{doubleVal};
      return String.format(ROOT, str, objs);
   }


   public static final double resolveDistanceForVecPrimary(Vec3 vec) {
      return vec.z;
   }

   boolean getShowPlan() {
      return (Boolean)showPlanSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   void applyPlayerPrimary(LocalPlayer player) {
        TenacityChallengeTasks.applyPlayerPrimary(this, player);
    }



   public static void processTenacityChallengeFeature(TenacityChallengeFeature tenacityChallengeFeature, LocalPlayer player, double doubleVal, double doubleVal2, double doubleVal3, boolean flag, int idx, Object obj) {
      if ((idx & 16) != 0) {
         flag = false;
      }

      tenacityChallengeFeature.applyPlayer(player, doubleVal, doubleVal2, doubleVal3, flag);
   }

   boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   void applyVecHolder(TenacityChallengeFeature.VecHolder vecHolder) {
      String str = null;
      Long elapsedMs2 = vecHolder.getElapsedMs();
      if (elapsedMs2 != null) {
         long val = elapsedMs2.longValue();
         elapsedMs2 = timestamp - val;
      } else {
         elapsedMs2 = null;
      }

      Long val2 = elapsedMs2;
      if (val2 != null) {
         long val3 = val2;
         if ((55L <= val3) && (val3 < 96L)) {
            vecHolder.setElapsedMsPrimary(val2);
         }
      }

      int idx;
      long val4;
      String text;
      label38: {
         vecHolder.setElapsedMs(timestamp);
         str = "Dojo Tenacity";
         idx = vecHolder.getCount();
         val4 = timestamp;
         if (val2 != null) {
            long val5 = val2.longValue();
            long val6 = val4;
            int index = idx;
            String text2 = "Dojo Tenacity";
            String text3 = val5 + "t after its last";
            str = text2;
            idx = index;
            val4 = val6;
            text = text3;
            if (text3 != null) {
               break label38;
            }
         }

         text = "its first";
      }

      Long val7 = this.resolveElapsedMsForVecHolder(vecHolder);
      String text4 = text;
      long val8 = val4;
      int index2 = idx;
      NebulaChatLogger.logText(str, "Ghast " + index2 + " fired on tick " + val8 + ", " + text4 + ", next on tick " + val7);
   }

   void applyPlayer(LocalPlayer player, double doubleVal, double doubleVal2, double doubleVal3, boolean flag) {
      enabledFallback = true;
      this.applyPlayer(
         player, this.resolveCountForDistance(doubleVal, player.getX(), player.getDeltaMovement().x, doubleVal3), this.resolveCountForDistance(doubleVal2, player.getZ(), player.getDeltaMovement().z, doubleVal3), flag
      );
   }

   Vec3[] resolveVecArrayForItems(List list) {
      Function1 callback = this.resolveFunctionForItems(list);
      int idx = 0;

      Vec3[] vecs;
      for (vecs = new Vec3[81]; idx < 81; idx++) {
         vecs[idx] = (Vec3)callback.invoke(idx);
      }

      return vecs;
   }

   public static final CharSequence resolveTextForGhast(Ghast ghast) {
      return INSTANCE.resolveLabelForDistance(ghast.getX()) + "," + INSTANCE.resolveLabelForDistance(ghast.getZ());
   }

   Pair resolvePairForTimestamp(long longVal) {
      HashMap map = new HashMap();
      HashMap map2 = new HashMap();
      PriorityQueue priorityQueue = new PriorityQueue(((java.util.Comparator) (_cmpA2, _cmpB2) -> {
         Pair cmpPair = (Pair)_cmpA2;
         Comparable cmpFirst = (Comparable)cmpPair.getFirst();
         cmpPair = (Pair)_cmpB2;
         Comparable cmpComparable = cmpFirst;
         return ComparisonsKt.compareValues(cmpComparable, (Comparable)cmpPair.getFirst());
      }));
      map.put(longVal, 0.0);
      priorityQueue.add(TuplesKt.to(0.0, longVal));

      while (!priorityQueue.isEmpty()) {
         Pair pair = (Pair)priorityQueue.poll();
         double value = ((Number)pair.component1()).doubleValue();
         long val = ((Number)pair.component2()).longValue();
         if (!(value > ((Number)map.get(val)).doubleValue())) {
            int idx = this.resolveCountForTimestampPrimary(val);
            int index = this.resolveCountForTimestamp(val);

            for (Pair pair2 : ((Iterable<kotlin.Pair>)(itemsAux))) {
               int index2 = ((Number)pair2.component1()).intValue();
               int index3 = ((Number)pair2.component2()).intValue();
               long val2 = this.resolveTimestampForCount(idx + index2, index + index3);
               if ((
                     index2 == 0
                        || index3 == 0
                        || seenSetPrimary.contains(this.resolveTimestampForCount(idx + index2, index)) && seenSetPrimary.contains(this.resolveTimestampForCount(idx, index + index3))
                  )
                  && seenSetPrimary.contains(val2)) {
                  processCacheMap(map, map2, priorityQueue, val2, val, value + (double)1);
               }
            }

            for (Pair pair3 : ((Iterable<kotlin.Pair>)(itemsExtra))) {
               int index4 = ((Number)pair3.component1()).intValue();
               int index5 = ((Number)pair3.component2()).intValue();

               for (int i = 1; i < 3; i++) {
                  long val3 = this.resolveTimestampForCount(idx + index4 * i, index + index5 * i);
                  if (!seenSet.contains(val3) || seenSetPrimary.contains(val3)) {
                     break;
                  }

                  long val4 = this.resolveTimestampForCount(idx + index4 * (i + 1), index + index5 * (i + 1));
                  if (seenSetPrimary.contains(val4)) {
                     processCacheMap(map, map2, priorityQueue, val4, val, value + (double)i + (double)1 + 1.5);
                  }
               }
            }
         }
      }

      return TuplesKt.to(map, map2);
   }

   void applyPlayer(LocalPlayer player, double doubleVal, double doubleVal2) {
      float amount = (float)Math.toDegrees(Math.atan2(-(doubleVal - player.getX()), doubleVal2 - player.getZ()));
      Float amount2 = factor;
      if (amount2 == null || !(Math.abs(Mth.wrapDegrees(amount2 - amount)) <= 20.0F) || timestamp - timestampPrimary >= 5L) {
         if (!(Math.abs(Mth.wrapDegrees(player.getYRot() - amount)) <= 10.0F) || !(Math.abs(player.getXRot() - 20.0F) <= 10.0F)) {
            factor = amount;
            timestampPrimary = timestamp;
            RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               new ExactAim(new Rotation(amount, 20.0F)),
               new AimSettings(false),
               false,
               4,
               null
            );
         }
      }
   }

   double transformDistance(double doubleVal) {
      return RangesKt.coerceIn((3.3 - doubleVal) / 1.2999999999999998, 0.0, 1.0);
   }

   String resolveLabelForVec(Vec3 vec) {
      return this.resolveLabelForDistancePrimary(vec.x) + "," + this.resolveLabelForDistancePrimary(vec.y - (double)count - (double)1) + "," + this.resolveLabelForDistancePrimary(vec.z);
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null && DojoArenaState.INSTANCE.isEnabled() && DojoArenaState.INSTANCE.getDojoChallengeType() == DojoChallengeType.Tenacity) {
         if (!enabledPrimary) {
            if (!enabled) {
               this.updateStateSecondary();
            }

            int idx = ((int)(timestamp++));
            if (blockPos != null || this.checkNativePlayer(player)) {
               BlockPos pos = blockPos;
               if (Math.hypot(player.getX() - (double)pos.getX() - 0.5, player.getZ() - (double)pos.getZ() - 0.5) > 26.0) {
                  this.applyLabelPrimary("left the arena");
               } else if (player.getY() < (double)count - 1.0) {
                  this.applyLabelPrimary("fell off the platform at " + this.resolveLabelForDistance(player.getX()) + "," + this.resolveLabelForDistance(player.getZ()));
               } else {
                  ArrayDeque arrayDeque = queuePrimary;
                  long val = timestamp;
                  String str = this.resolveLabelForDistance(player.getX());
                  String text = this.resolveLabelForDistance(player.getY() - (double)count - (double)1);
                  String text2 = this.resolveLabelForDistance(player.getZ());
                  String text3 = player.onGround() ? "" : " air";
                  String text4 = player.isOnFire() ? " fire" : "";
                  String text5 = this.resolveLabelForDistancePrimary((double)player.getHealth());
                  String text6 = text4;
                  String text7 = text3;
                  String text8 = text2;
                  String text9 = text;
                  String text10 = str;
                  arrayDeque.addLast(val + " " + text10 + "," + text9 + "," + text8 + text7 + text6 + " hp " + text5);
                  this.applyPlayerPrimary(player);
                  if (queuePrimary.size() > 20) {
                     queuePrimary.removeFirst();
                  }

                  this.updateStateExtra();
                  this.updateState();
                  this.updateStateFallback();
                  this.applyPlayerAux(player);
                  this.applyPlayer(player);
                  if (!this.getEnabled() && !this.getShowPlan()) {
                     this.updateStatePrimary();
                  } else {
                     if (player.onGround()) {
                        this.applyPlayerExtra(player);
                        elapsedMs = this.resolveElapsedMsForPlayer(player);
                     }

                     if (!this.getEnabled() || MinecraftAccessor.getInstance().gui.screen() != null) {
                        this.updateStatePrimary();
                     } else if (player.onGround()) {
                        this.applyPlayerSecondary(player);
                     } else if (elapsedMsPrimary != null) {
                        this.applyPlayerFallback(player);
                     } else {
                        this.updateStatePrimary();
                     }
                  }
               }
            }
         }
      } else {
         if (enabled) {
            this.applyLabel("the scoreboard dropped the test");
         }

         enabledPrimary = false;
      }
   }

   Function1 resolveFunctionForItems(List list) {
      double[] doubleVals = new double[list.size()];
      int idx = 1;

      for (int i = list.size(); idx < i; idx++) {
         doubleVals[idx] = doubleVals[idx - 1]
            + Math.hypot(((Vec3)list.get(idx)).x - ((Vec3)list.get(idx - 1)).x, ((Vec3)list.get(idx)).z - ((Vec3)list.get(idx - 1)).z);
      }

      return ((kotlin.jvm.functions.Function1) number -> TenacityChallengeFeature.resolveVecForItems(list, doubleVals, KotlinReflectBridge.unboxInt(number)));
   }

   void applyPlayer(LocalPlayer player, int idx, int index, boolean flag) {
      double value = Math.toRadians((double)player.getYRot());
      double value2 = (double)(-idx) * Math.sin(value) + (double)index * Math.cos(value);
      double value3 = (double)idx * Math.cos(value) + (double)index * Math.sin(value);
      MovementController.OverrideClientInput.INSTANCE.setOverrides(value2 > 0.5, value2 < -0.5, value3 > 0.5, value3 < -0.5, false, false, flag && value2 > 0.5);
   }

   int resolveCountForTimestampPrimary(long longVal) {
      return (int)(longVal >> 32);
   }


   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
        TenacityChallengeTasks.onRender3DEvent(this, render3DEvent);
    }

   void applyPlayerSecondary(LocalPlayer player) {
      Object obj = null;
      if (elapsedMs == null) {
         this.updateStatePrimary();
      } else {
         long val = elapsedMs;
         long val2 = this.resolveTimestampForCount(Mth.floor(player.getX()), Mth.floor(player.getZ()));
         if (!enabledSecondary || val2 != val && seenSetPrimary.contains(val2)) {
            int idx = itemsFallback.indexOf(val2);
            long val3;
            if (idx >= 0 && idx + 1 < itemsFallback.size()) {
               val3 = ((Number)itemsFallback.get(idx + 1)).longValue();
            } else {
               Iterable iterable = itemsFallback;

               label70: {
                  for (Object item : iterable) {
                     long val4 = ((Number)item).longValue();
                     if (val4 != val2) {
                        obj = item;
                        break label70;
                     }
                  }

                  obj = null;
               }

               val3 = (Long)obj != null ? (Long)obj : val;
            }

            long val5 = val3;
            if (idx >= 0 && this.canHandleTimestamp(val2, val5)) {
               this.applyPlayerAlt(player, val2, val5);
            } else {
               boolean flag = Math.hypot((double)this.resolveCountForTimestampPrimary(val) + 0.5 - player.getX(), (double)this.resolveCountForTimestamp(val) + 0.5 - player.getZ()) > 1.2;
               if (flag) {
                  Long orNull = (Long)CollectionsKt.getOrNull(itemsFallback, Math.min(Math.max(idx, 0) + 2, itemsFallback.size() - 1));
                  long val6 = orNull != null ? orNull : val5;
                  this.applyPlayer(player, (double)this.resolveCountForTimestampPrimary(val6) + 0.5, (double)this.resolveCountForTimestamp(val6) + 0.5);
               }

               this.applyPlayer(player, (double)this.resolveCountForTimestampPrimary(val5) + 0.5, (double)this.resolveCountForTimestamp(val5) + 0.5, 0.25, flag);
            }
         } else {
            this.applyPlayerAlt(player, val);
         }
      }
   }

   void updateStateSecondary() {
      enabled = true;
      timestamp = 0L;
      int idx = MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistancePrimary());
      int index2 = MathKt.roundToInt(ServerPingTracker.INSTANCE.getDistance());
      Object index = DojoArenaState.INSTANCE.getIndex();
      if (index == null) {
         index = "never";
      }

      Object obj = index;
      int index3 = index2;
      int index4 = idx;
      NebulaChatLogger.logText("Dojo Tenacity", "Tenacity started, ping " + index4 + " ms \u00b1 " + index3 + ", end at " + obj);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return tenacityChallengeCategory;
   }


   void applyPlayerFallback(LocalPlayer player) {
      if (elapsedMsPrimary != null) {
         long val = elapsedMsPrimary;
         double x = player.getX();
         double y = player.getY();
         double z = player.getZ();
         double x2 = player.getDeltaMovement().x;
         double y2 = player.getDeltaMovement().y;
         double z2 = player.getDeltaMovement().z;

         for (int i = 0; i < 40 && (!(y2 < 0.0) || !(y <= (double)count + 1.0)); i++) {
            x += x2;
            y += y2;
            z += z2;
            x2 *= 0.91;
            z2 *= 0.91;
            y2 = (y2 - 0.08) * 0.98;
         }

         double value = (double)this.resolveCountForTimestampPrimary(val) + 0.5 - x;
         double value2 = (double)this.resolveCountForTimestamp(val) + 0.5 - z;
         enabledFallback = true;
         this.applyPlayer(player, Math.abs(value) > 0.25 ? (int)Math.signum(value) : 0, Math.abs(value2) > 0.25 ? (int)Math.signum(value2) : 0, false);
      }
   }








   static final Pair resolvePairForQueue(ArrayDeque arrayDeque, double doubleVal, double doubleVal2, Function1 callback) {
      Iterable iterable = arrayDeque;
      double value = 0.0;

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         double value2 = ((Number)callback.invoke(pair.getSecond())).doubleValue();
         value += value2;
      }

      double value3 = value / (double)arrayDeque.size();
      Iterable iterable2 = arrayDeque;
      double value4 = 0.0;

      for (Object item2 : iterable2) {
         Pair pair2 = (Pair)item2;
         double value5 = (((Number)pair2.getFirst()).doubleValue() - doubleVal2) * (((Number)callback.invoke(pair2.getSecond())).doubleValue() - value3);
         value4 += value5;
      }

      double value6 = value4 / doubleVal;
      return TuplesKt.to(value3 + value6 * ((double)timestamp - doubleVal2), value6);
   }



   static {
TenacityChallengeFeature tenacityChallengeFeature = INSTANCE;
      Iterable intRange = new IntRange(-9, 4);
      TenacityChallengeFeature tenacityChallengeFeature2 = tenacityChallengeFeature;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange, 10));
      Iterator it = intRange.iterator();

      while (it.hasNext()) {
         int idx = ((IntIterator)it).nextInt();
         list.add((double)idx);
      }

      items = tenacityChallengeFeature2.transformItems((List)list, -2.3, 3.6);
      tenacityChallengeFeature = INSTANCE;
      Iterable intRange2 = new IntRange(-4, 4);
      tenacityChallengeFeature2 = tenacityChallengeFeature;
      list = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange2, 10));
      it = intRange2.iterator();

      while (it.hasNext()) {
         int index = ((IntIterator)it).nextInt();
         list.add((double)index / 2.0);
      }

      itemsPrimary = tenacityChallengeFeature2.transformItems((List)list, 0.0, 1.0);
      int[] idxs = new int[]{82, 77, 71, 66};
      countArray = idxs;
      String[] strs = new String[]{"CHALLENGE COMPLETED", "CHALLENGE FAILED"};
      itemSet = SetsKt.setOf(strs);
      PATTERN = new Regex("Points: (\\d+)");
      TINT_COLOR = new Color(255, 70, 40);
      TINT_COLOR_PRIMARY = new Color(255, 70, 40, 70);
      TINT_COLOR_SECONDARY = new Color(0, 200, 255, 90);
      TINT_COLOR_FALLBACK = new Color(0, 200, 255);
      seenSet = new HashSet();
      seenSetPrimary = new HashSet();
      cacheMap = new HashMap();
      seenSetSecondary = new HashSet();
      itemsSecondary = CollectionsKt.emptyList();
      cacheMapPrimary = new HashMap();
      itemsFallback = CollectionsKt.emptyList();
      countFallback = 1;
      queue = new ArrayDeque();
      timestampPrimary = Long.MIN_VALUE;
      ratio = -1.0F;
      queuePrimary = new ArrayDeque();
      mutableBlockPos = new MutableBlockPos();
      Pair[] pairs = new Pair[]{TuplesKt.to(1, 0), TuplesKt.to(-1, 0), TuplesKt.to(0, 1), TuplesKt.to(0, -1)};
      itemsExtra = CollectionsKt.listOf(pairs);
      Collection collection = itemsExtra;
      Pair[] pairs2 = new Pair[]{TuplesKt.to(1, 1), TuplesKt.to(1, -1), TuplesKt.to(-1, 1), TuplesKt.to(-1, -1)};
      itemsAux = CollectionsKt.plus(collection, CollectionsKt.listOf(pairs2));
   }

public static final Vec3 resolveVecForItems(List list, double[] doubleVals, int idx) {
      double value = RangesKt.coerceAtLeast((double)idx / (double)2 - (double)3, 0.0) * 0.26;
      int index = 1;

      while (index < list.size() && doubleVals[index] < value) {
         index++;
      }

      Vec3 vec;
      if (index >= list.size()) {
         vec = (Vec3)CollectionsKt.last(list);
      } else {
         double value2 = doubleVals[index] - doubleVals[index - 1];
         double value3 = value2 > 0.0 ? (value - doubleVals[index - 1]) / value2 : 1.0;
         Vec3 vec2 = ((Vec3)list.get(index - 1)).add(((Vec3)list.get(index)).subtract((Vec3)list.get(index - 1)).scale(value3));
         vec = vec2;
      }

      return vec;
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (Objects.equals(str, "Test of Tenacity OBJECTIVES")) {
         enabledPrimary = false;
      }

      if (enabled) {
         if (itemSet.contains(str)) {
            this.applyLabelPrimary(str.toLowerCase(Locale.ROOT));
         } else {
            if (str.toLowerCase(Locale.ROOT).contains("ghast")
               || str.startsWith("Your Rank")) {
               long val = timestamp;
               NebulaChatLogger.logText("Dojo Tenacity", "Chat on tick " + val + ": " + str);
            }
         }
      }
   }

   static final void processCacheMap(HashMap map, HashMap map2, PriorityQueue priorityQueue, long longVal, long longVal2, double doubleVal) {
      Double value = (Double)map.get(longVal);
      if (!(doubleVal >= (value != null ? value : Double.MAX_VALUE))) {
         map.put(longVal, doubleVal);
         map2.put(longVal, longVal2);
         priorityQueue.add(TuplesKt.to(doubleVal, longVal));
      }
   }

   double resolveDistanceForTimestamp(long longVal) {
      double value = 0.0;
      int idx = this.resolveCountForTimestampPrimary(longVal);
      int index = this.resolveCountForTimestamp(longVal);

      for (int i = -3; i < 4; i++) {
         for (int j = -3; j < 4; j++) {
            if ((i != 0 || j != 0) && !seenSetPrimary.contains(this.resolveTimestampForCount(idx + i, index + j))) {
               value += switch (Math.max(Math.abs(i), Math.abs(j))) {
                  case 1 -> 4.0;
                  case 2 -> 2.0;
                  default -> 1.0;
               };
            }
         }
      }

      return value;
   }

   void updateStateFallback() {
        TenacityChallengeTasks.updateStateFallback(this);
    }

   Long resolveElapsedMsForPlayer(LocalPlayer player) {
        return TenacityChallengeTasks.resolveElapsedMsForPlayer(this, player);
    }

   void applyLabel(String str) {
        TenacityChallengeTasks.applyLabel(this, str);
    }

   @Subscribe
   public final void onReceiveAlt(PacketEvent.Receive receive) {
      if (enabled) {
         Packet packet = receive.getPacket();
         if (packet instanceof ClientboundLevelParticlesPacket) {
            ClientboundLevelParticlesPacket clientboundLevelParticlesPacket = (packet instanceof ClientboundLevelParticlesPacket ? (ClientboundLevelParticlesPacket)packet : null);
            if (Objects.equals(clientboundLevelParticlesPacket.getParticle().getType(), ParticleTypes.FLAME)) {
               Vec3 vec = new Vec3(clientboundLevelParticlesPacket.getX(), clientboundLevelParticlesPacket.getY(), clientboundLevelParticlesPacket.getZ());
               NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> TenacityChallengeFeature.processVec(vec)));
            }
         }
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (enabled) {
         this.applyLabelPrimary("the world changed");
      }
   }

   VecHolderPrimary computeVecHolderPrimary(TenacityChallengeFeature.TimestampHolder timestampHolder) {
        return TenacityChallengeTasks.computeVecHolderPrimary(this, timestampHolder);
    }

   public static final double resolveDistanceForVecSecondary(Vec3 vec) {
      return vec.y;
   }

   TenacityChallengeFeature.DistanceHolder computeDistanceHolder(Vec3[] vecs, List list) {
        return TenacityChallengeTasks.computeDistanceHolder(this, vecs, list);
    }

   void applyEnabled(boolean flag) {
      enabledFallback = true;
      MovementController.OverrideClientInput.INSTANCE.setOverrides(true, false, false, false, flag, false, true);
   }

   List transformItems(List list, double doubleVal, double doubleVal2) {
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         double value = ((Number)item).doubleValue();
         list2.add(Math.exp(-(value - doubleVal) * (value - doubleVal) / ((double)2 * doubleVal2 * doubleVal2)));
      }

      List list3 = (List)list2;
      double value2 = CollectionsKt.sumOfDouble(list3);
      Iterable iterable2 = list;
      Iterable iterable3 = list3;
      Iterable iterable4 = iterable2;
      Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable3, 10));

      for (Object item2 : iterable3) {
         double value3 = ((Number)item2).doubleValue();
         list4.add(value3 / value2);
      }

      return CollectionsKt.zip(iterable4, (List)list4);
   }

   Long resolveElapsedMsForLookupMap(Map map, Map map2) {
        return TenacityChallengeTasks.resolveElapsedMsForLookupMap(this, map, map2);
    }

   boolean canHandleTimestamp(long longVal, long longVal2) {
      return Math.abs(this.resolveCountForTimestampPrimary(longVal2) - this.resolveCountForTimestampPrimary(longVal)) > 1 || Math.abs(this.resolveCountForTimestamp(longVal2) - this.resolveCountForTimestamp(longVal)) > 1;
   }

   void applyPlayerAlt(LocalPlayer player, long longVal, long longVal2) {
      double value = (double)this.resolveCountForTimestampPrimary(longVal2) + 0.5;
      double value2 = (double)this.resolveCountForTimestamp(longVal2) + 0.5;
      this.applyPlayer(player, value, value2);
      float amount = (float)Math.toDegrees(Math.atan2(-(value - player.getX()), value2 - player.getZ()));
      double value3 = (double)this.resolveCountForTimestampPrimary(longVal) + 0.5;
      double value4 = (double)this.resolveCountForTimestamp(longVal) + 0.5;
      if (Math.abs(Mth.wrapDegrees(player.getYRot() - amount)) > 25.0F) {
         processTenacityChallengeFeature(this, player, value3, value4, 0.25, false, 16, null);
      } else {
         double sign = (double)MathKt.getSign(this.resolveCountForTimestampPrimary(longVal2) - this.resolveCountForTimestampPrimary(longVal));
         double sign2 = (double)MathKt.getSign(this.resolveCountForTimestamp(longVal2) - this.resolveCountForTimestamp(longVal));
         boolean flag = (player.getX() - value3) * sign + (player.getZ() - value4) * sign2 >= 0.25;
         if (flag && (elapsedMsPrimary == null || elapsedMsPrimary != longVal2)) {
            elapsedMsPrimary = longVal2;
            double value5 = player.getDeltaMovement().x * sign + player.getDeltaMovement().z * sign2;
            long val = timestamp;
            int idx = this.resolveCountForTimestampPrimary(longVal);
            int index = this.resolveCountForTimestamp(longVal);
            int index2 = this.resolveCountForTimestampPrimary(longVal2);
            int index3 = this.resolveCountForTimestamp(longVal2);
            String str = this.resolveLabelForDistance(player.getX());
            String text = this.resolveLabelForDistance(player.getZ());
            String text2 = this.resolveLabelForDistance(value5);
            String text3 = text;
            String text4 = str;
            int index4 = index3;
            int index5 = index2;
            int index6 = index;
            int index7 = idx;
            long val2 = val;
            NebulaChatLogger.logText(
               "Dojo Tenacity",
               "Jumping on tick "
                  + val2
                  + " from "
                  + index7
                  + ","
                  + index6
                  + " to "
                  + index5
                  + ","
                  + index4
                  + " at "
                  + text4
                  + ","
                  + text3
                  + ", "
                  + text2
                  + " a tick"
            );
         }

         this.applyEnabled(flag);
      }
   }

   public static final List getItems() {
      return items;
   }

   long resolveTimestampForCount(int idx, int index) {
      return (long)idx << 32 | (long)index & 4294967295L;
   }

   void applyPlayerExtra(LocalPlayer player) {
      if (elapsedMsPrimary != null) {
         long val = elapsedMsPrimary;
         elapsedMsPrimary = null;
         long val2 = this.resolveTimestampForCount(Mth.floor(player.getX()), Mth.floor(player.getZ()));
         long val3 = timestamp;
         String str = this.resolveLabelForDistance(player.getX());
         String text = this.resolveLabelForDistance(player.getZ());
         String text2 = val2 == val ? "on" : "off";
         String text3 = text;
         String text4 = str;
         long val4 = val3;
         NebulaChatLogger.logText("Dojo Tenacity", "Landed on tick " + val4 + " at " + text4 + "," + text3 + ", " + text2 + " the block jumped to");
      }
   }

   void updateStateExtra() {
      Iterator it = TabListStateTracker.INSTANCE.getSecondaryItems().iterator();

      MatchResult match;
      match = null;
      while (it.hasNext()) {
            String str = (String)it.next();
            MatchResult match2 = KotlinStringUtils.regexFind(PATTERN, str);
            if (match2 == null) {
               continue;
            }

            match = match2;
            break;
         }

      if (match != null) {
         List groups = match.getGroupValues();
         if (groups != null) {
            String text = (String)groups.get(1);
            if (text != null) {
               Integer parsedInt = StringsKt.toIntOrNull(text);
               if (parsedInt != null) {
                  int idx = parsedInt;
                  if (idx == countSecondary) {
                     return;
                  }

                  if (idx / 100 != countSecondary / 100) {
                     NebulaChatLogger.logText("Dojo Tenacity", idx + " points on tick " + timestamp);
                  }

                  countSecondary = idx;
                  Integer index = DojoArenaState.INSTANCE.getIndex();
                  if (index != null) {
                     int index2 = index;
                     if (!enabledSecondary && idx >= index2) {
                        enabledSecondary = true;
                        NebulaChatLogger.logText("Dojo Tenacity", idx + " points reach " + index2 + ", stepping into the lava to end the test");
                        return;
                     }

                     return;
                  }

                  return;
               }
            }
         }
      }
   }

   void applyPlayerAlt(LocalPlayer player, long longVal) {
      int idx = this.resolveCountForTimestampPrimary(longVal);
      int index = this.resolveCountForTimestamp(longVal);
      Iterable iterable = itemsExtra;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         Pair pair = (Pair)item;
         int index2 = ((Number)pair.component1()).intValue();
         int index3 = ((Number)pair.component2()).intValue();
         if (!seenSet.contains(INSTANCE.resolveTimestampForCount(idx + index2, index + index3))) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      Iterable iterable2 = list2;
      int index4 = 0;

      for (Object item2 : iterable2) {
         Pair pair2 = (Pair)item2;
         int index5 = ((Number)pair2.getFirst()).intValue();
         index4 += index5;
      }

      double value = (double)index4;
      Iterable iterable3 = list2;
      double value2 = 0.0;
      double value3 = value;
      index4 = 0;

      for (Object item3 : iterable3) {
         Pair pair3 = (Pair)item3;
         int index6 = ((Number)pair3.getSecond()).intValue();
         index4 += index6;
      }

      double value4 = (double)index4;
      Vec3 vec = new Vec3(value3, value2, value4);
      BlockPos pos = blockPos;
      Vec3 vec2 = (vec.lengthSqr() > 0.0
            ? vec
            : (
               !list2.isEmpty()
                  ? new Vec3((double)((Number)((Pair)list2.get(0)).getFirst()).intValue(), 0.0, (double)((Number)((Pair)list2.get(0)).getSecond()).intValue())
                  : new Vec3((double)(idx - pos.getX()), 0.0, (double)(index - pos.getZ()))
            ))
         .normalize();
      processTenacityChallengeFeature(this, player, (double)idx + 0.5 + vec2.x * 1.5, (double)index + 0.5 + vec2.z * 1.5, 0.0, false, 16, null);
   }

   double resolveDistanceForVecArray(Vec3[] vecs) {
      double value = 0.0;

      for (TenacityChallengeFeature.VecHolder vecHolder : ((Iterable<TenacityChallengeFeature.VecHolder>)(cacheMapPrimary.values()))) {
         Long val = this.resolveElapsedMsForVecHolder(vecHolder);
         if (val == null) {
            Vec3 vec = (Vec3)ArraysKt.last(vecs);
            value += Math.max(0.0, 13.0 - Math.hypot(vec.x - vecHolder.getVec().x, vec.z - vecHolder.getVec().z)) * 2.0 / (double)2;
         } else {
            long val2 = val - timestamp;
            if (val2 <= 45L) {
               double MAX_VALUE = Double.MAX_VALUE;
               long val3 = val2 - (long)5;
               long val4 = val2 + (long)5;
               for (; val3 <= val4; val3++) {
                     Vec3 vec2 = vecs[RangesKt.coerceIn((int)(val3 * (long)2), 0, vecs.length - 1)];
                     MAX_VALUE = Math.min(MAX_VALUE, Math.hypot(vec2.x - vecHolder.getVec().x, vec2.z - vecHolder.getVec().z));
               }

               value += Math.max(0.0, 13.0 - MAX_VALUE) * 2.0;
            }
         }
      }

      return value;
   }

   Long resolveElapsedMsForPlayerPrimary(LocalPlayer player) {
        return TenacityChallengeTasks.resolveElapsedMsForPlayerPrimary(this, player);
    }


   void applyPlayerAux(LocalPlayer player) {
      double value = Math.hypot(player.getDeltaMovement().x, player.getDeltaMovement().z);
      if (value - distance > 0.3) {
         int idx = tickCounterPrimary++;
         Vec3 deltaMovement = player.getDeltaMovement();
         long val = timestamp;
         String str = this.resolveLabelForDistance(player.getX());
         String text = this.resolveLabelForDistance(player.getZ());
         String text2 = this.resolveLabelForDistance(deltaMovement.x);
         String text3 = this.resolveLabelForDistance(deltaMovement.y);
         String text4 = this.resolveLabelForDistance(deltaMovement.z);
         String text5 = text3;
         String text6 = text2;
         String text7 = text;
         String text8 = str;
         long val2 = val;
         NebulaChatLogger.logText("Dojo Tenacity", "Pushed on tick " + val2 + " at " + text8 + "," + text7 + ": " + text6 + "," + text5 + "," + text4);
      }

      distance = value;
   }

   double resolveDistanceForPlayer(LocalPlayer player) {
      return Math.floor(((double)player.getHealth() - 0.01) / 1.9);
   }

   TenacityChallengeFeature.TimestampHolder computeTimestampHolder(LocalPlayer player, ArmorStand armorStand) {
        return TenacityChallengeTasks.computeTimestampHolder(this, player, armorStand);
    }

   void applyLabelPrimary(String str) {
      this.applyLabel(str);
      enabledPrimary = true;
   }

   public static final class TimestampHolder {
      public final int count;
      public final long timestamp;
      public final Vec3 vec;
      public final Vec3 vecPrimary;
      public final ArrayDeque queue;
      public Vec3 vecSecondary;
      public final ArrayDeque queuePrimary;
      public VecHolderPrimary vecHolderPrimary;
      public boolean enabled;
      public Vec3 vecFallback;
      public final ArrayList entries;

      public final Vec3 getVecFallback() {
         return this.vecFallback;
      }

      public final ArrayDeque getQueuePrimary() {
         return this.queuePrimary;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final boolean hasVecHolderPrimary() {
         return this.vecHolderPrimary != null;
      }

      public final void setVecSecondary(Vec3 vecSecondary2) {
         this.vecSecondary = vecSecondary2;
      }

      public final ArrayDeque getQueue() {
         return this.queue;
      }

      public final void setVecHolderPrimary(VecHolderPrimary vecHolderPrimary2) {
         this.vecHolderPrimary = vecHolderPrimary2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public TimestampHolder(int count2, long timestamp2, Vec3 vec2, Vec3 vecPrimary2) {
         super();
         this.count = count2;
         this.timestamp = timestamp2;
         this.vec = vec2;
         this.vecPrimary = vecPrimary2;
         this.queue = new ArrayDeque();
         this.vecSecondary = Vec3.ZERO;
         this.queuePrimary = new ArrayDeque();
         this.entries = new ArrayList();
      }

      public final Vec3 getVecPrimary() {
         return this.vecPrimary;
      }

      public final VecHolderPrimary getVecHolderPrimary() {
         return this.vecHolderPrimary;
      }

      public final Vec3 getVec() {
         return ((Vec3)this.queue.last()).add(this.vecSecondary);
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public final int getCount() {
         return this.count;
      }

      public final Vec3 getVecAlt() {
         return this.vec;
      }

      public final ArrayList getEntries() {
         return this.entries;
      }

      public final void setVecFallback(Vec3 vecFallback2) {
         this.vecFallback = vecFallback2;
      }
   }

   public static final class DistanceHolder {
      public final double distance;
      public final double distancePrimary;
      public final int count;
      public final int countPrimary;

      public final int getCountPrimary() {
         return this.countPrimary;
      }

      public final int getCount() {
         return this.count;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final double getDistancePrimary() {
         return this.distancePrimary;
      }

      public DistanceHolder(double distance2, double distancePrimary2, int count2, int countPrimary2) {
         this.distance = distance2;
         this.distancePrimary = distancePrimary2;
         this.count = count2;
         this.countPrimary = countPrimary2;
      }
   }


   public static final class ConsumerCallback implements Function1 {
      public static final TenacityChallengeFeature.ConsumerCallback INSTANCE = new TenacityChallengeFeature.ConsumerCallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof Ghast;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class ConsumerCallbackPrimary implements Function1 {
      public final Vec3 vec;
      public final double distance;



      public final Boolean resolveFlagForEntity(Entity entity) {
         return entity.position().distanceTo(this.vec) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForEntity((Entity)obj);
      }

      public ConsumerCallbackPrimary(Vec3 vec2, double distance2) {
         this.vec = vec2;
         this.distance = distance2;
      }

}

   public static final class ConsumerCallbackSecondary implements Function1 {
      public final Vec3 vec;
      public final double distance;

      public ConsumerCallbackSecondary(Vec3 vec2, double distance2) {
         this.vec = vec2;
         this.distance = distance2;
      }

      public final Boolean resolveFlagForEntity(Entity entity) {
         return entity.position().distanceTo(this.vec) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForEntity((Entity)obj);
      }
   }

   public static final class VecHolder {
      public final int count;
      public Vec3 vec;
      public Long elapsedMs;
      public Long elapsedMsPrimary;

      public final Vec3 getVec() {
         return this.vec;
      }

      public final Long getElapsedMsPrimary() {
         return this.elapsedMsPrimary;
      }

      public final void setVec(Vec3 vec2) {
         this.vec = vec2;
      }

      public final int getCount() {
         return this.count;
      }

      public final void setElapsedMs(Long elapsedMs2) {
         this.elapsedMs = elapsedMs2;
      }

      public VecHolder(int count2, Vec3 vec2) {
         this.count = count2;
         this.vec = vec2;
      }

      public final void setElapsedMsPrimary(Long elapsedMsPrimary2) {
         this.elapsedMsPrimary = elapsedMsPrimary2;
      }

      public final Long getElapsedMs() {
         return this.elapsedMs;
      }
   }

   public static final class DistanceHolderPrimary {
      public final double distance;
      public final double distancePrimary;
      public final double distanceSecondary;
      public final double distanceFallback;

      public DistanceHolderPrimary(double distance2, double distancePrimary2, double distanceSecondary2, double distanceFallback2) {
         this.distance = distance2;
         this.distancePrimary = distancePrimary2;
         this.distanceSecondary = distanceSecondary2;
         this.distanceFallback = distanceFallback2;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final double getDistancePrimary() {
         return this.distancePrimary;
      }

      public final double getDistanceSecondary() {
         return this.distanceSecondary;
      }

      public final double getDistanceFallback() {
         return this.distanceFallback;
      }
   }


   public static final class ConsumerCallbackFallback implements Function1 {
      public static final TenacityChallengeFeature.ConsumerCallbackFallback INSTANCE = new TenacityChallengeFeature.ConsumerCallbackFallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

}
