package zip.nebula.client.feature.farming;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.FloatSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonBuilder;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.network.packet.BinaryPacketCodec;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.io.BinaryCodec;
import zip.nebula.client.util.kotlin.JsonUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.macro.FarmingToolCatalog;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
import zip.nebula.client.feature.farming.route.FarmEditorFeature;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmSetup;
import zip.nebula.client.feature.farming.route.FarmingNode;
import zip.nebula.client.feature.farming.route.FarmingPosition;
import zip.nebula.client.feature.farming.route.FarmingRouteLane;
import zip.nebula.client.feature.farming.route.FarmingRouteSnapshot;
public final class FarmingRouteStore {
   public static final FarmingRouteStore INSTANCE = new FarmingRouteStore();
   public static final Json json = JsonUtils.json(((kotlin.jvm.functions.Function1) jsonBuilder -> FarmingRouteStore.onJsonBuilder((kotlinx.serialization.json.JsonBuilder) jsonBuilder)));
   public static final long TIMESTAMP = DurationKt.toDuration(2, DurationUnit.SECONDS);
   public static final long TIMESTAMP_PRIMARY = DurationKt.toDuration(1, DurationUnit.MINUTES);
   public static final long TIMESTAMP_SECONDARY = DurationKt.toDuration(30, DurationUnit.SECONDS);
   public static final long TIMESTAMP_FALLBACK = DurationKt.toDuration(2, DurationUnit.MINUTES);
   public static FarmingRouteStore.FarmingSetupsData farmingSetupsData = new FarmingRouteStore.FarmingSetupsData(null, null, null, null, null, 31, null);
   public static String label;
   public static long timestamp;
   public static boolean ENABLED;
   public static TimeMark timeMark;
   public static TimeMark timeMarkPrimary;
   public static TimeMark timeMarkSecondary;
   public static final Map lookupMap = new LinkedHashMap();
   public static final Color TINT_COLOR = new Color(16733695);
   public static final Color TINT_COLOR_PRIMARY = new Color(10980346);
   public static final Color TINT_COLOR_SECONDARY = new Color(12616956);
   public static final Color TINT_COLOR_FALLBACK = new Color(10552515);
   public static final Color TINT_COLOR_EXTRA = new Color(9133302);
   public static final Color TINT_COLOR_AUX = new Color(15050059);
   public static final Color TINT_COLOR_NEXT = new Color(15324671);
   public static final Color TINT_COLOR_ALT = new Color(16733525);

   public final Float getFactor() {
      return farmingSetupsData.getGardenSpawnYaw();
   }

   public final FarmSetup resolveFarmSetupForLabel(String str, SkyblockCropType skyblockCropType) {
      FarmingRouteStore farmingRouteStore = this;
      CharSequence text = FarmRouteUtils.slugifyName(str);
      Object obj;
      if (StringsKt.isBlank(text)) {
         obj = "farm";
         farmingRouteStore = this;
      } else {
         obj = text;
      }

      String text2 = farmingRouteStore.transformLabel((String)obj);
      FarmSetup farmSetup = new FarmSetup(text2, skyblockCropType);
      this.applyFarmingSetupsData(FarmingRouteStore.FarmingSetupsData.copyWithDefaults(farmingSetupsData, text2, null, null, CollectionsKt.plus(this.getItems(), farmSetup), null, 22, null));
      return farmSetup;
   }

   public final Object resolvePayloadForLabel(String str) {

      Object farmingRouteStore;
      try {
         farmingRouteStore = this;
         FarmSetup farmSetup = ((FarmingRouteStore) farmingRouteStore).resolveFarmSetupForLabel(str);
         ((FarmingRouteStore) farmingRouteStore).applyFarmingSetupsData(FarmingRouteStore.FarmingSetupsData.copyWithDefaults(farmingSetupsData, farmSetup.getName(), null, null, null, null, 30, null));
         farmingRouteStore = KotlinResultUtils.of(farmSetup);
      } catch (Throwable throwable) {
         farmingRouteStore = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      return farmingRouteStore;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfcb330} ({@code Java_zip_nebula_client_llIlIIIlIllIIIllllIIIlIIIIllIIllIIIlllIlIllIlIIllIIlIIIIIlIIlIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIlIIIlIllIIIllllIIIlIIIIllIIllIIIlllIlIllIlIIllIIlIIIIIlIIlIIl}
    * @jniSymbol {@code lIIllIlIlllllllIIIIIllIIllIlIIlIIIIlllIllllllIIIlIIIlIIlIIlIIIlI}
    */
   private final native void executeNativeLabel(String str, byte byteVal, byte[] byteVals);

   public final boolean isReady() {
      return Objects.equals(label, SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT());
   }

   public static final Comparable resolveComparableForRatio(float floatVal, Triple triple) {
      return Math.abs(Rotation.COMPANION.resolveFactorAlt(((FarmingRouteLane)triple.getSecond()).getFrom().getRotation().getYaw() - floatVal));
   }

   public final FarmSetup transformFarmSetup(FarmSetup farmSetup) {
      FarmingRouteStore.FarmingSetupsData farmingSetupsData2 = farmingSetupsData;
      Iterable items = this.getItems();
      Object obj = null;
      Object item2 = null;
      Object item3 = null;
      FarmingRouteStore.FarmingSetupsData farmingSetupsData3 = farmingSetupsData2;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));

      for (Object item : items) {
         FarmSetup farmSetup2 = (FarmSetup)item;
         list.add(Objects.equals(farmSetup2.getName(), farmSetup.getName()) ? farmSetup : farmSetup2);
      }

      List list2 = (List)list;
      this.applyFarmingSetupsData(FarmingRouteStore.FarmingSetupsData.copyWithDefaults(farmingSetupsData3, (String)item3, (FarmingPosition)item2, (Float)obj, list2, null, 23, null));
      return farmSetup;
   }

   public final Object resolvePayloadForLabelPrimary(String str) {

      Object farmingRouteStore;
      try {
         farmingRouteStore = this;
         ((FarmingRouteStore) farmingRouteStore).resolveFarmSetupForLabel(str);
         Iterable items = ((FarmingRouteStore) farmingRouteStore).getItems();
         Collection list = new ArrayList();

         for (Object item : items) {
            FarmSetup farmSetup = (FarmSetup)item;
            if (!Objects.equals(farmSetup.getName(), str)) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         FarmingRouteStore.FarmingSetupsData farmingSetupsData2 = farmingSetupsData;
         String selectedSetupName = farmingSetupsData.getSelectedSetupName();
         FarmingRouteStore.FarmingSetupsData farmingSetupsData3 = farmingSetupsData2;
         boolean flag = Objects.equals(selectedSetupName, str);
         String text = !flag ? selectedSetupName : null;
         if ((!flag ? selectedSetupName : null) == null) {
            FarmSetup farmSetup2 = (FarmSetup)CollectionsKt.firstOrNull(list2);
            text = farmSetup2 != null ? farmSetup2.getName() : null;
         }

         ((FarmingRouteStore) farmingRouteStore).applyFarmingSetupsData(FarmingRouteStore.FarmingSetupsData.copyWithDefaults(farmingSetupsData3, text, null, null, list2, null, 22, null));
         farmingRouteStore = KotlinResultUtils.of(Unit.INSTANCE);
      } catch (Throwable throwable) {
         farmingRouteStore = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      return farmingRouteStore;
   }

   public final void applyCount(int idx) {
      if (farmingSetupsData.getPestTraps().containsKey(idx)) {
         this.applyFarmingSetupsData(
            FarmingRouteStore.FarmingSetupsData.copyWithDefaults(farmingSetupsData, null, null, null, null, MapsKt.minus(farmingSetupsData.getPestTraps(), Integer.valueOf(idx)), 15, null)
         );
      }
   }

   public final List getItems() {
      return farmingSetupsData.getSetups();
   }

   public final Map getLookupMap() {
      return farmingSetupsData.getPestTraps();
   }

   public final Object computePayload(FarmingPosition farmingPosition) {
      return this.resolvePayloadForFunction(((kotlin.jvm.functions.Function1) farmSetup -> FarmingRouteStore.computeFarmSetup(farmingPosition, (FarmSetup) farmSetup)));
   }

   public static final Comparable computeComparable(SkyblockCropType skyblockCropType, Triple triple) {
      return skyblockCropType == null || ((FarmSetup)triple.getFirst()).getFarmType() != skyblockCropType;
   }

   public final Color getTINT_COLOR_SECONDARY() {
      return TINT_COLOR_SECONDARY;
   }

   public final void applyCount(int idx, FarmingPosition farmingPosition) {
      if (!Objects.equals(farmingSetupsData.getPestTraps().get(idx), farmingPosition)) {
         this.applyFarmingSetupsData(
            FarmingRouteStore.FarmingSetupsData.copyWithDefaults(farmingSetupsData, null, null, null, null, MapsKt.plus(farmingSetupsData.getPestTraps(), TuplesKt.to(idx, farmingPosition)), 15, null)
         );
      }
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN
         && receive.getMessage().getString().startsWith("Your spawn location has been set!")) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            this.applyFarmingPosition(FarmRouteUtils.toRoutePos(MobHeadTextureUtil.resolveBlockPosForEntity(player2)), player2.getYRot());
         }
      }
   }

   public final FarmingRouteSnapshot computeFarmingRouteSnapshot(FarmSetup farmSetup) {
      FarmingRouteSnapshot farmingRouteSnapshot = (FarmingRouteSnapshot)lookupMap.get(farmSetup.getName());
      if (farmingRouteSnapshot != null) {
         FarmingRouteSnapshot farmingRouteSnapshot2 = farmingRouteSnapshot;
         farmingRouteSnapshot = Objects.equals(farmingRouteSnapshot2.getSetup(), farmSetup) ? farmingRouteSnapshot2 : null;
         if (farmingRouteSnapshot != null) {
            return farmingRouteSnapshot;
         }
      }

      FarmingRouteSnapshot farmingRouteSnapshot3 = FarmRouteValidator.INSTANCE.computeFarmingRouteSnapshot(farmSetup);
      lookupMap.put(farmSetup.getName(), farmingRouteSnapshot3);
      return farmingRouteSnapshot3;
   }

   private void resetState() {
      farmingSetupsData = new FarmingRouteStore.FarmingSetupsData(null, null, null, null, null, 31, null);
      lookupMap.clear();
      label = null;
      timestamp = 0L;
      timeMarkSecondary = null;
   }

   public final Object resolvePayloadForCount(int idx) {
      return this.resolvePayloadForFunction(((kotlin.jvm.functions.Function1) farmSetup -> FarmingRouteStore.resolveFarmSetupForCount(idx, (FarmSetup) farmSetup)));
   }

   public final FarmSetup getFarmSetup() {
      Object gardenSpawn = farmingSetupsData.getGardenSpawn();
      Object farmSetup;
      if (gardenSpawn != null) {
         FarmingPosition farmingPosition = ((FarmingPosition) gardenSpawn);
         Iterable items = INSTANCE.getItems();
         Iterator it = items.iterator();

         gardenSpawn = null;
         while (it.hasNext()) {

            Object obj = it.next();
            FarmSetup farmSetup2 = (FarmSetup)obj;
            if (Objects.equals(farmSetup2.getFarmingPosition(), farmingPosition)) {
               gardenSpawn = obj;
               break;
            }
         }

         farmSetup = (gardenSpawn);
      } else {
         farmSetup = null;
      }

      return ((FarmSetup) farmSetup);
   }

   private void applyItems(List list) {
      if (!list.isEmpty()) {
         Object obj = CollectionsKt.first(list);
         throw new IllegalArgumentException(obj.toString());
      }
   }

   public final boolean isReadyPrimary() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(player);
         if (pos != null) {
            BlockPos pos2 = pos;
            return Objects.equals(pos2, INSTANCE.getBlockPosPrimary());
         }
      }

      return false;
   }

   public static final FarmSetup computeFarmSetup(FarmingNode farmingNode, Integer intVal, FarmSetup farmSetup) {
      INSTANCE.applyItems(FarmRouteValidator.INSTANCE.resolveItemsForFarmSetup(farmSetup, farmingNode, intVal));
      List list = CollectionsKt.toMutableList(farmSetup.getNodes());
      Object obj = null;
      Object item = null;
      list.add((intVal != null ? intVal : list.size() + 1) - 1, farmingNode);
      return FarmSetup.copyWithDefaults(farmSetup, (String)item, (SkyblockCropType)obj, list, null, false, 27, null);
   }

   public final Object resolvePayloadForLabel(String str, String str2) {

      Object farmingRouteStore;
      try {
         farmingRouteStore = this;
         String text = FarmRouteUtils.slugifyName(str2);
         if (StringsKt.isBlank(text)) {
            String text2 = "Farm names need letters or numbers!";
            throw new IllegalArgumentException(text2.toString());
         }

         Iterable items = ((FarmingRouteStore) farmingRouteStore).getItems();
         boolean matched;
         if (items instanceof Collection && ((Collection)items).isEmpty()) {
            matched = true;
         } else {
            Iterator it = items.iterator();

            matched = true;
            while (it.hasNext()) {

               Object obj = it.next();
               FarmSetup farmSetup = (FarmSetup)obj;
               if (Objects.equals(farmSetup.getName(), text) && !Objects.equals(farmSetup.getName(), str)) {
                  matched = false;
                  break;
               }
            }
         }

         if (!matched) {
            String text3 = "A farm named '" + text + "' already exists!";
            throw new IllegalArgumentException(text3.toString());
         }

         FarmSetup farmSetup2 = FarmSetup.copyWithDefaults(((FarmingRouteStore) farmingRouteStore).resolveFarmSetupForLabel(str), text, null, null, null, false, 30, null);
         FarmingRouteStore.FarmingSetupsData farmingSetupsData2 = farmingSetupsData;
         String text4 = Objects.equals(farmingSetupsData.getSelectedSetupName(), str) ? text : farmingSetupsData.getSelectedSetupName();
         Iterable items2 = ((FarmingRouteStore) farmingRouteStore).getItems();
         Object item2 = null;
         Object item3 = null;
         String text5 = text4;
         FarmingRouteStore.FarmingSetupsData farmingSetupsData3 = farmingSetupsData2;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items2, 10));

         for (Object item : items2) {
            FarmSetup farmSetup3 = (FarmSetup)item;
            list.add(Objects.equals(farmSetup3.getName(), str) ? farmSetup2 : farmSetup3);
         }

         List list2 = (List)list;
         ((FarmingRouteStore) farmingRouteStore).applyFarmingSetupsData(FarmingRouteStore.FarmingSetupsData.copyWithDefaults(farmingSetupsData3, text5, (FarmingPosition)item3, (Float)item2, list2, null, 22, null));
         farmingRouteStore = KotlinResultUtils.of(farmSetup2);
      } catch (Throwable throwable) {
         farmingRouteStore = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      return farmingRouteStore;
   }

   private static final Unit onLabel(String str, byte byteVal, byte[] byteVals) {
      if (Objects.equals(SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT(), str)) {
         INSTANCE.executeNativeLabel(str, byteVal, byteVals);
      }

      return Unit.INSTANCE;
   }

   public static final Unit onJsonBuilder(JsonBuilder jsonBuilder) {
      jsonBuilder.setIgnoreUnknownKeys(true);
      return Unit.INSTANCE;
   }

   public final FarmSetup resolveFarmSetupForVec(Vec3 vec) {
      Double value = null;
      SkyblockCropType skyblockCropType = null;
      Iterable items = this.getItems();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));

      for (Object item : items) {
         FarmSetup farmSetup = (FarmSetup)item;
         list.add(this.computeFarmingRouteSnapshot(farmSetup));
      }

      items = (List)list;
      list = new ArrayList();

      for (Object item2 : items) {
         FarmingRouteSnapshot farmingRouteSnapshot = (FarmingRouteSnapshot)item2;
         if (farmingRouteSnapshot.isState()) {
            list.add(item2);
         }
      }

      items = (List)list;
      list = new ArrayList();

      for (Object item3 : items) {
         FarmingRouteSnapshot farmingRouteSnapshot2 = (FarmingRouteSnapshot)item3;
         FarmingRouteLane farmingRouteLane = FarmRouteValidator.INSTANCE.computeFarmingRouteLane(farmingRouteSnapshot2, vec);
         Triple triple2;
         if (farmingRouteLane != null) {
            FarmingRouteLane farmingRouteLane2 = farmingRouteLane;
            triple2 = new Triple(farmingRouteSnapshot2.getSetup(), farmingRouteLane2, farmingRouteLane2.resolveDistanceForVecSecondary(vec));
         } else {
            triple2 = null;
         }

         if (triple2 != null) {
            Triple triple3 = triple2;
            list.add(triple3);
         }
      }

      List list2 = (List)list;
      Iterator it = list2.iterator();
      Double value2;
      if (!it.hasNext()) {
         value2 = null;
      } else {
         Triple triple4 = (Triple)it.next();
         double value3 = ((Number)triple4.getThird()).doubleValue();

         while (it.hasNext()) {
            Triple triple5 = (Triple)it.next();
            double value4 = ((Number)triple5.getThird()).doubleValue();
            value3 = Math.min(value3, value4);
         }

         value2 = value3;
      }

      if (value2 == null) {
         return null;
      } else {
         label77: {
            value = value2;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               ItemStack mainHandItem = player.getMainHandItem();
               if (mainHandItem != null) {
                  ItemStack stack = mainHandItem;
                  skyblockCropType = FarmingToolCatalog.INSTANCE.resolveWheat(stack);
                  break label77;
               }
            }

            skyblockCropType = null;
         }

         SkyblockCropType skyblockCropType2 = skyblockCropType;
         LocalPlayer player2 = MinecraftAccessor.getPlayer();
         float amount = player2 != null ? player2.getYRot() : 0.0F;
         Iterable iterable = list2;
         Collection list3 = new ArrayList();

         for (Object item4 : iterable) {
            Triple triple6 = (Triple)item4;
            if (((Number)triple6.getThird()).doubleValue() <= value + 0.5) {
               list3.add(item4);
            }
         }

         Iterable iterable2 = (List)list3;
         Function1[] callbacks = new Function1[]{((kotlin.jvm.functions.Function1) triple -> FarmingRouteStore.computeComparable(skyblockCropType2, (kotlin.Triple) triple)), ((kotlin.jvm.functions.Function1) triple -> FarmingRouteStore.resolveComparableForRatio(amount, (kotlin.Triple) triple))};
         Triple triple7 = (Triple)CollectionsKt.minWithOrNull(iterable2, ComparisonsKt.compareBy(callbacks));
         return triple7 != null ? (FarmSetup)triple7.getFirst() : null;
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfcb330} ({@code Java_zip_nebula_client_llIlIIIlIllIIIllllIIIlIIIIllIIllIIIlllIlIllIlIIllIIlIIIIIlIIlIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIlIIIlIllIIIllllIIIlIIIIllIIllIIIlllIlIllIlIIllIIlIIIIIlIIlIIl}
    * @jniSymbol {@code lIIlIllIlllIlIIIIlIIIlIIllIlIllIlllIIllllIlIIIlllIlIlIlIlIllIllI}
    */
   private final native void executeNativeLabel(String str);

   public static final String transformLabel(String str, int idx) {
      return idx == 1 ? str : str + "-" + idx;
   }

   public final void applyRenderDEvent(Render3DEvent render3DEvent, FarmSetup farmSetup, boolean flag, Set set) {
      boolean isUiState = FarmEditorFeature.INSTANCE.isUiState();
      boolean matched = !flag && this.computeFarmingRouteSnapshot(farmSetup).isState();
      FarmingPosition rewarp = farmSetup.getRewarp();
      if (rewarp != null) {
         FarmingPosition farmingPosition = rewarp;
         processRenderDEvent(render3DEvent, farmingPosition, flag ? TINT_COLOR_NEXT : TINT_COLOR_EXTRA);
      }

      Iterable nodes = farmSetup.getNodes();
      int idx = 0;

      for (Object item : nodes) {
         int index = idx++;
         if (index < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         FarmingNode farmingNode = (FarmingNode)item;
         processRenderDEvent(
            render3DEvent,
            farmingNode.getPos(),
            set.contains(index) ? TINT_COLOR_ALT : (flag ? TINT_COLOR_NEXT : (index == 0 ? TINT_COLOR : (matched ? TINT_COLOR_PRIMARY : TINT_COLOR_AUX)))
         );
      }

      if (!flag) {
         nodes = FarmRouteUtils.findDropdownTransitions(farmSetup);

         for (Object item2 : nodes) {
            Pair pair = (Pair)item2;
            FarmingNode farmingNode2 = (FarmingNode)pair.component1();
            FarmingNode farmingNode3 = (FarmingNode)pair.component2();
            processRenderDEvent(render3DEvent, farmingNode2.getPos(), TINT_COLOR_FALLBACK);
            processRenderDEvent(render3DEvent, farmingNode3.getPos(), TINT_COLOR_FALLBACK);
         }
      }

      Color color = flag ? TINT_COLOR_NEXT : (isUiState ? TINT_COLOR_SECONDARY : (matched ? TINT_COLOR_PRIMARY : TINT_COLOR_AUX));
      Iterable nodes2 = farmSetup.getNodes();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(nodes2, 10));

      for (Object item3 : nodes2) {
         FarmingNode farmingNode4 = (FarmingNode)item3;
         list.add(farmingNode4.getPos());
      }

      Collection collection = (List)list;
      FarmingPosition rewarp2 = farmSetup.getRewarp();
      if (rewarp2 != null) {
         FarmingPosition farmingPosition2 = rewarp2;
         Collection collection2 = collection;
         FarmingNode farmingNode5 = (FarmingNode)CollectionsKt.lastOrNull(farmSetup.getNodes());
         boolean matched2 = Objects.equals(farmingPosition2, farmingNode5 != null ? farmingNode5.getPos() : null);
         collection = collection2;
         rewarp2 = !matched2 ? farmingPosition2 : null;
      } else {
         rewarp2 = null;
      }

      List list2 = CollectionsKt.plus(collection, CollectionsKt.listOfNotNull(rewarp2));
      Iterable iterable = list2;
      Iterator it = iterable.iterator();
      if (!it.hasNext()) {
         CollectionsKt.emptyList();
      } else {
         List list3 = new ArrayList();
         Object obj = it.next();

         while (it.hasNext()) {
            Object item5 = it.next();
            FarmingPosition farmingPosition3 = (FarmingPosition)item5;
            FarmingPosition farmingPosition4 = (FarmingPosition)obj;
            Iterable iterable2 = CollectionsKt.zipWithNext(
               FarmRouteUtils.expandStepPolyline(
                  WorldUtils.topCenterOf(farmingPosition4.getBlockPos()), WorldUtils.topCenterOf(farmingPosition3.getBlockPos())
               )
            );

            for (Object item4 : iterable2) {
               Pair pair2 = (Pair)item4;
               Vec3 vec = (Vec3)pair2.component1();
               Vec3 vec2 = (Vec3)pair2.component2();
               WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, vec, vec2, ColorUtil.withAlpha(color, isUiState ? 230 : 190), isUiState ? 5.0 : 4.0, false);
            }

            list3.add(Unit.INSTANCE);
            obj = item5;
         }
      }
   }

   public final FarmingPosition getFarmingPosition() {
      return farmingSetupsData.getGardenSpawn();
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if ((FarmingMacroFeature.INSTANCE.getRenderFarmingNodes() || FarmEditorFeature.INSTANCE.isUiState())
         && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN
         && !SkyBlockProfileTracker.INSTANCE.isProfileReady()
         && MinecraftAccessor.getPlayer() != null) {
         FarmSetup farmSetupPrimary = this.getFarmSetupPrimary();
         if (farmSetupPrimary != null) {
            processFarmingRouteStore(this, render3DEvent, farmSetupPrimary, false, null, 12, null);
         }
      }
   }

   public final Object resolvePayloadForCount(int idx, FarmingNode farmingNode) {
      return this.resolvePayloadForFunction(((kotlin.jvm.functions.Function1) farmSetup -> FarmingRouteStore.resolveFarmSetupForCount(idx, farmingNode, (FarmSetup) farmSetup)));
   }

   public final boolean isReadySecondary() {
      return this.isReady()
         && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN
         && TabListStateTracker.INSTANCE.getNestedState() != null
         && !SkyBlockProfileTracker.INSTANCE.isProfileReady();
   }

   private FarmSetup resolveFarmSetupForLabel(String str) {
      Iterable items = this.getItems();
      Iterator it = items.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {
            Object item = it.next();
            FarmSetup farmSetup = (FarmSetup)item;
            if (!Objects.equals(farmSetup.getName(), str)) {
               continue;
            }

            obj = item;
            break;
         }

      if (obj == null) {
         String text = "Farm '" + str + "' does not exist!";
         throw new IllegalArgumentException(text.toString());
      } else {
         return (FarmSetup)obj;
      }
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
   }

   public static final FarmSetup resolveFarmSetupForCount(int idx, FarmingNode farmingNode, FarmSetup farmSetup) {
      INSTANCE.applyItems(FarmRouteValidator.INSTANCE.resolveItemsForFarmSetupAlt(farmSetup, idx, farmingNode));
      List list = CollectionsKt.toMutableList(farmSetup.getNodes());
      Object obj = null;
      Object item = null;
      list.set(idx, farmingNode);
      return FarmSetup.copyWithDefaults(farmSetup, (String)item, (SkyblockCropType)obj, list, null, false, 27, null);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfcb330}
    * JNI Export: {@code Java_zip_nebula_client_llIlIIIlIllIIIllllIIIlIIIIllIIllIIIlllIlIllIlIIllIIlIIIIIlIIlIIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/llIlIIIlIllIIIllllIIIlIIIIllIIllIIIlllIlIllIlIIllIIlIIIIIlIIlIIl}
    */
   private static native void $obliqa();

   private static final void processRenderDEvent(Render3DEvent render3DEvent, FarmingPosition farmingPosition, Color color) {
      WorldRender3D.handleWorldRender(
         WorldRender3D.INSTANCE, render3DEvent, new AABB(farmingPosition.getBlockPos()), ColorUtil.withAlpha(color, 70), color, 0.0, false, false, 8, null
      );
   }

   public final Color getTINT_COLOR_EXTRA() {
      return TINT_COLOR_EXTRA;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfcb330} ({@code Java_zip_nebula_client_llIlIIIlIllIIIllllIIIlIIIIllIIllIIIlllIlIllIlIIllIIlIIIIIlIIlIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIlIIIlIllIIIllllIIIlIIIIllIIllIIIlllIlIllIlIIllIIlIIIIIlIIlIIl}
    * @jniSymbol {@code IIIIIllllIIIIlllIlIlIIlIIIIIllllllIIIllIlllllIIIIIIIlIIlIlIIlIll}
    */
   private final native void runNativeAction();

   private void applyTimestamp(long longVal) {
      timeMark = KotlinStdlib.valueTimeMarkBox(KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(KotlinStdlib.monotonicMarkNow(), longVal));
   }

   private Object resolvePayloadForFunction(Function1 callback) {

      Object farmingRouteStore;
      try {
         farmingRouteStore = this;
         FarmSetup farmSetupPrimary = ((FarmingRouteStore) farmingRouteStore).getFarmSetupPrimary();
         if (farmSetupPrimary == null) {
            String str = "No farm selected!";
            throw new IllegalStateException(str.toString());
         }

         farmingRouteStore = KotlinResultUtils.of(((FarmingRouteStore) farmingRouteStore).transformFarmSetup((FarmSetup)callback.invoke(farmSetupPrimary)));
      } catch (Throwable throwable) {
         farmingRouteStore = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      return farmingRouteStore;
   }

   public final boolean isReadyFallback() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(player);
         if (pos != null) {
            BlockPos pos2 = pos;
            return Objects.equals(pos2, INSTANCE.getBlockPos());
         }
      }

      return false;
   }

   public final void applyFarmingPosition(FarmingPosition farmingPosition, float floatVal) {
      this.applyFarmingSetupsData(FarmingRouteStore.FarmingSetupsData.copyWithDefaults(farmingSetupsData, null, farmingPosition, FarmRouteUtils.normalizeRoundedYaw(floatVal), null, null, 25, null));
   }

   public static final FarmSetup computeFarmSetup(FarmingPosition farmingPosition, FarmSetup farmSetup) {
      if (farmingPosition != null) {
         INSTANCE.applyItems(FarmRouteValidator.INSTANCE.resolveItemsForFarmSetup(farmSetup, farmingPosition));
      }

      return FarmSetup.copyWithDefaults(farmSetup, null, null, null, farmingPosition, false, 23, null);
   }

   public final FarmSetup getFarmSetupPrimary() {
      Object selectedSetupName = farmingSetupsData.getSelectedSetupName();
      if (selectedSetupName != null) {
         String str = ((String) selectedSetupName);
         Iterable setups = farmingSetupsData.getSetups();
         Iterator it = setups.iterator();

         selectedSetupName = null;
         while (it.hasNext()) {

            Object obj = it.next();
            FarmSetup farmSetup = (FarmSetup)obj;
            if (Objects.equals(farmSetup.getName(), str)) {
               selectedSetupName = obj;
               break;
            }
         }

         Object farmSetup2 = (selectedSetupName);
         if ((FarmSetup)(selectedSetupName) != null) {
            return ((FarmSetup) farmSetup2);
         }
      }

      return (FarmSetup)CollectionsKt.firstOrNull(farmingSetupsData.getSetups());
   }

   public static void processFarmingRouteStore(FarmingRouteStore farmingRouteStore, Render3DEvent render3DEvent, FarmSetup farmSetup, boolean flag, Set set, int idx, Object obj) {
      if ((idx & 4) != 0) {
         flag = false;
      }

      if ((idx & 8) != 0) {
         set = SetsKt.emptySet();
      }

      farmingRouteStore.applyRenderDEvent(render3DEvent, farmSetup, flag, set);
   }

   public final BlockPos getBlockPos() {
      FarmSetup farmSetupPrimary = this.getFarmSetupPrimary();
      if (farmSetupPrimary != null) {
         FarmingPosition farmingPosition = farmSetupPrimary.getFarmingPosition();
         if (farmingPosition != null) {
            return farmingPosition.getBlockPos();
         }
      }

      return null;
   }

   public final Object resolvePayloadForFarmingNode(FarmingNode farmingNode, Integer intVal) {
      return this.resolvePayloadForFunction(((kotlin.jvm.functions.Function1) farmSetup -> FarmingRouteStore.computeFarmSetup(farmingNode, intVal, (FarmSetup) farmSetup)));
   }

   private boolean canHandleFarmTimestampedId(FarmingRouteStore.FarmTimestampedId farmTimestampedId) {

      Object obj;
      try {
         obj = this;
         Json json2 = json;
         String label2 = farmTimestampedId.getLabel();
         json2.getSerializersModule();
         obj = KotlinResultUtils.of((FarmingRouteStore.FarmingSetupsData)json2.decodeFromString(FarmingRouteStore.FarmingSetupsData.COMPANION.getKSerializer(), label2));
      } catch (Throwable throwable) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }

      if (KotlinResultUtils.exceptionOrNull(obj) == null) {
         farmingSetupsData = (FarmingRouteStore.FarmingSetupsData)obj;
         timestamp = farmTimestampedId.getTimestamp();
         return true;
      } else {
         NebulaClient.INSTANCE.getLOGGER().error("Failed to read synced farming setups.");
         return false;
      }
   }

   @Subscribe
   private void onPre(MinecraftTickEvent.Pre pre) {
      if (((timeMark != null) && (timeMark.hasPassedNow())) && !ENABLED) {
         this.runNativeAction();
      }

      String extended_text = SkyBlockProfileTracker.INSTANCE.getEXTENDED_TEXT();
      boolean flag = extended_text.length() > 0
         && (
            Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FarmingMacroFeature.INSTANCE)
               || FarmEditorFeature.INSTANCE.isUiState()
               || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN && !SkyBlockProfileTracker.INSTANCE.isProfileReady()
         );
      if (timeMark == null && !ENABLED) {
         if (flag) {
            timeMarkSecondary = null;
            if (Objects.equals(extended_text, label)) {
               return;
            }

            this.resetState();
            if (!(timeMarkPrimary != null) || (timeMarkPrimary.hasPassedNow())) {
               this.executeNativeLabel(extended_text);
            }
         } else if (label != null) {
            TimeMark timeMark2 = timeMarkSecondary;
            if (timeMarkSecondary == null) {
               ValueTimeMark valueTimeMark = KotlinStdlib.valueTimeMarkBox(KotlinReflectBridge.TimeSource$Monotonic$ValueTimeMark_plus_LRDsOJo(
                     KotlinStdlib.monotonicMarkNow(), TIMESTAMP_FALLBACK
                  ));
               long val = KotlinStdlib.valueTimeMarkUnbox(valueTimeMark);
               timeMarkSecondary = KotlinStdlib.valueTimeMarkBox(val);
               timeMark2 = valueTimeMark;
            }

            TimeMark timeMark3 = timeMark2;
            if (timeMark3.hasPassedNow()) {
               this.resetState();
            }
         }
      }
   }

   public static Object computePayload(FarmingRouteStore farmingRouteStore, FarmingNode farmingNode, Integer intVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         intVal = null;
      }

      return farmingRouteStore.resolvePayloadForFarmingNode(farmingNode, intVal);
   }

   public static final Integer resolveIndexForCount(int idx) {
      return idx + 1;
   }

   private static final Unit onCode(byte byteVal, byte[] byteVals) {
      ENABLED = false;
      INSTANCE.executeNativeCode(byteVal, byteVals);
      return Unit.INSTANCE;
   }

   public static final FarmSetup resolveFarmSetupForCount(int idx, FarmSetup farmSetup) {
      Iterable nodes = farmSetup.getNodes();
      Object obj = null;
      Object item2 = null;
      Collection list = new ArrayList();
      int index = 0;

      for (Object item : nodes) {
         int index2 = index++;
         if (index2 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         if (index2 != idx) {
            list.add(item);
         }
      }

      List list2 = (List)list;
      return FarmSetup.copyWithDefaults(farmSetup, (String)item2, (SkyblockCropType)obj, list2, null, false, 27, null);
   }

   public final BlockPos getBlockPosPrimary() {
      FarmSetup farmSetupPrimary = this.getFarmSetupPrimary();
      if (farmSetupPrimary != null) {
         FarmingPosition rewarp = farmSetupPrimary.getRewarp();
         if (rewarp != null) {
            return rewarp.getBlockPos();
         }
      }

      return null;
   }

   public final String transformLabel(String str) {
      Sequence sequence = SequencesKt.map(
         SequencesKt.generateSequence(Integer.valueOf(1), ((kotlin.jvm.functions.Function1) number -> FarmingRouteStore.resolveIndexForCount(((java.lang.Number) number).intValue()))), ((kotlin.jvm.functions.Function1) number -> FarmingRouteStore.transformLabel(str, ((java.lang.Number) number).intValue()))
      );

      for (Object item : KotlinResultUtils.iterable(sequence)) {
         String text = (String)item;
         Iterable items = INSTANCE.getItems();
         boolean flag;
         if (items instanceof Collection && ((Collection)items).isEmpty()) {
            flag = true;
         } else {
            Iterator it = items.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               FarmSetup farmSetup = (FarmSetup)obj;
               if (Objects.equals(farmSetup.getName(), text)) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            return (String)item;
         }
      }

      throw new NoSuchElementException("Sequence contains no element matching the predicate.");
   }

   private void applyFarmingSetupsData(FarmingRouteStore.FarmingSetupsData farmingSetupsData2) {
      if (this.isReady() && !Objects.equals(farmingSetupsData2, farmingSetupsData) && !SkyBlockProfileTracker.INSTANCE.isProfileReady()) {
         farmingSetupsData = farmingSetupsData2;
         this.applyTimestamp(TIMESTAMP);
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfcb330} ({@code Java_zip_nebula_client_llIlIIIlIllIIIllllIIIlIIIIllIIllIIIlllIlIllIlIIllIIlIIIIIlIIlIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIlIIIlIllIIIllllIIIlIIIIllIIllIIIlllIlIllIlIIllIIlIIIIIlIIlIIl}
    * @jniSymbol {@code IlIlllIIlIIIlIIllllIllllIllIIIIIlllIIIIlIllIIIIllIlIIIlIlIllIlII}
    */
   private final native void executeNativeCode(byte byteVal, byte[] byteVals);

   @Serializable
   public static final class FarmingSetupsData {
      public static final FarmingRouteStore.FarmingSetupsData.Companion COMPANION = new FarmingRouteStore.FarmingSetupsData.Companion(null);
      public final String selectedSetupName;
      public final FarmingPosition gardenSpawn;
      public final Float gardenSpawnYaw;
      public final List setups;
      public final Map pestTraps;
      public static final Lazy[] lazyValueArray;

      public final Map getPestTraps() {
         return this.pestTraps;
      }

      public static final KSerializer encodePayload() {
         return new LinkedHashMapSerializer(IntSerializer.INSTANCE, FarmingPosition.Serializer.INSTANCE);
      }

      public final FarmingPosition getGardenSpawn() {
         return this.gardenSpawn;
      }

      public static final KSerializer encodePayloadPrimary() {
         return new ArrayListSerializer(FarmSetup.Serializer.INSTANCE);
      }

      @JvmStatic
      public static final void writeSelf(FarmingRouteStore.FarmingSetupsData farmingSetupsData2, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = lazyValueArray;
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (farmingSetupsData2.selectedSetupName != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, farmingSetupsData2.selectedSetupName);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (farmingSetupsData2.gardenSpawn != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, FarmingPosition.Serializer.INSTANCE, farmingSetupsData2.gardenSpawn);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (farmingSetupsData2.gardenSpawnYaw != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 2, FloatSerializer.INSTANCE, farmingSetupsData2.gardenSpawnYaw);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (!Objects.equals(farmingSetupsData2.setups, CollectionsKt.emptyList()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), farmingSetupsData2.setups);
         }

         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (!Objects.equals(farmingSetupsData2.pestTraps, MapsKt.emptyMap()))) {
            compositeEncoder.encodeSerializableElement(serialDescriptor, 4, (SerializationStrategy)lazys[4].getValue(), farmingSetupsData2.pestTraps);
         }
      }

      public final FarmingRouteStore.FarmingSetupsData computeFarmingSetupsData(String str, FarmingPosition farmingPosition, Float floatVal, List list, Map map) {
         return new FarmingRouteStore.FarmingSetupsData(str, farmingPosition, floatVal, list, map);
      }

      public static FarmingRouteStore.FarmingSetupsData copyWithDefaults(
         FarmingRouteStore.FarmingSetupsData farmingSetupsData2, String str, FarmingPosition farmingPosition, Float floatVal, List list, Map map, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            str = farmingSetupsData2.selectedSetupName;
         }

         if ((idx & 2) != 0) {
            farmingPosition = farmingSetupsData2.gardenSpawn;
         }

         if ((idx & 4) != 0) {
            floatVal = farmingSetupsData2.gardenSpawnYaw;
         }

         if ((idx & 8) != 0) {
            list = farmingSetupsData2.setups;
         }

         if ((idx & 16) != 0) {
            map = farmingSetupsData2.pestTraps;
         }

         return farmingSetupsData2.computeFarmingSetupsData(str, farmingPosition, floatVal, list, map);
      }

      public static final Lazy[] getLazyValueArray() {
         return lazyValueArray;
      }

      public FarmingSetupsData(int idx, String str, FarmingPosition farmingPosition, Float floatVal, List list, Map map, SerializationConstructorMarker serializationMarker) {
         if ((0 & idx) != 0) {
            PluginExceptionsKt.throwMissingFieldException(idx, 0, FarmingRouteStore.FarmingSetupsData.Serializer.INSTANCE.getDescriptor());
         }

         super();
         if ((idx & 1) == 0) {
            this.selectedSetupName = null;
         } else {
            this.selectedSetupName = str;
         }

         if ((idx & 2) == 0) {
            this.gardenSpawn = null;
         } else {
            this.gardenSpawn = farmingPosition;
         }

         if ((idx & 4) == 0) {
            this.gardenSpawnYaw = null;
         } else {
            this.gardenSpawnYaw = floatVal;
         }

         if ((idx & 8) == 0) {
            this.setups = CollectionsKt.emptyList();
         } else {
            this.setups = list;
         }

         if ((idx & 16) == 0) {
            this.pestTraps = MapsKt.emptyMap();
         } else {
            this.pestTraps = map;
         }
      }

      public FarmingSetupsData(String selectedSetupName2, FarmingPosition gardenSpawn2, Float gardenSpawnYaw2, List setups2, Map pestTraps2) {
         super();
         this.selectedSetupName = selectedSetupName2;
         this.gardenSpawn = gardenSpawn2;
         this.gardenSpawnYaw = gardenSpawnYaw2;
         this.setups = setups2;
         this.pestTraps = pestTraps2;
      }

      public FarmingSetupsData() {
         this(null, null, null, null, null, 31, null);
      }

      public FarmingSetupsData(String str, FarmingPosition farmingPosition, Float floatVal, List list, Map map, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            str = null;
         }

         if ((idx & 2) != 0) {
            farmingPosition = null;
         }

         if ((idx & 4) != 0) {
            floatVal = null;
         }

         if ((idx & 8) != 0) {
            list = CollectionsKt.emptyList();
         }

         if ((idx & 16) != 0) {
            map = MapsKt.emptyMap();
         }

         this(str, farmingPosition, floatVal, list, map);
      }

      static {
         Lazy[] lazys = new Lazy[]{
            null,
            null,
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) FarmingRouteStore.FarmingSetupsData::encodePayloadPrimary)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) FarmingRouteStore.FarmingSetupsData::encodePayload))
         };
         lazyValueArray = lazys;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarmingRouteStore.FarmingSetupsData)) {
            return false;
         } else {
            FarmingRouteStore.FarmingSetupsData farmingSetupsData2 = (FarmingRouteStore.FarmingSetupsData)other;
            if (!Objects.equals(this.selectedSetupName, farmingSetupsData2.selectedSetupName)) {
               return false;
            } else if (!Objects.equals(this.gardenSpawn, farmingSetupsData2.gardenSpawn)) {
               return false;
            } else if (!Intrinsics.areEqual(this.gardenSpawnYaw, farmingSetupsData2.gardenSpawnYaw)) {
               return false;
            } else {
               return (Objects.equals(this.setups, farmingSetupsData2.setups)) && (Objects.equals(this.pestTraps, farmingSetupsData2.pestTraps));
            }
         }
      }

      @Override
      public String toString() {
         Map pestTraps2 = this.pestTraps;
         List setups2 = this.setups;
         Float gardenSpawnYaw2 = this.gardenSpawnYaw;
         FarmingPosition gardenSpawn2 = this.gardenSpawn;
         String selectedSetupName2 = this.selectedSetupName;
         return "FarmingSetupsData(selectedSetupName="
            + selectedSetupName2
            + ", gardenSpawn="
            + gardenSpawn2
            + ", gardenSpawnYaw="
            + gardenSpawnYaw2
            + ", setups="
            + setups2
            + ", pestTraps="
            + pestTraps2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.selectedSetupName == null ? 0 : this.selectedSetupName.hashCode();
         idx = idx * 31 + (this.gardenSpawn == null ? 0 : this.gardenSpawn.hashCode());
         idx = idx * 31 + (this.gardenSpawnYaw == null ? 0 : this.gardenSpawnYaw.hashCode());
         idx = idx * 31 + this.setups.hashCode();
         return idx * 31 + this.pestTraps.hashCode();
      }

      public final List getSetups() {
         return this.setups;
      }

      public final String getSelectedSetupName() {
         return this.selectedSetupName;
      }

      public final Float getGardenSpawnYaw() {
         return this.gardenSpawnYaw;
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final FarmingRouteStore.FarmingSetupsData.Serializer INSTANCE = new FarmingRouteStore.FarmingSetupsData.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, FarmingRouteStore.FarmingSetupsData farmingSetupsData2) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            FarmingRouteStore.FarmingSetupsData.writeSelf(farmingSetupsData2, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final FarmingRouteStore.FarmingSetupsData deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            String str = null;
            FarmingPosition farmingPosition = null;
            Float amount = null;
            List list = null;
            Map map = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] lazyValueArray2 = FarmingRouteStore.FarmingSetupsData.getLazyValueArray();
            if (compositeDecoder.decodeSequentially()) {
               str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, str);
               idx |= 1;
               farmingPosition = (FarmingPosition)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, FarmingPosition.Serializer.INSTANCE, farmingPosition);
               idx |= 2;
               amount = (Float)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, FloatSerializer.INSTANCE, amount);
               idx |= 4;
               list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)lazyValueArray2[3].getValue(), list);
               idx |= 8;
               map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)lazyValueArray2[4].getValue(), map);
               idx |= 16;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        str = (String)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 0, StringSerializer.INSTANCE, str);
                        idx |= 1;
                        break;
                     case 1:
                        farmingPosition = (FarmingPosition)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, FarmingPosition.Serializer.INSTANCE, farmingPosition);
                        idx |= 2;
                        break;
                     case 2:
                        amount = (Float)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 2, FloatSerializer.INSTANCE, amount);
                        idx |= 4;
                        break;
                     case 3:
                        list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)lazyValueArray2[3].getValue(), list);
                        idx |= 8;
                        break;
                     case 4:
                        map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 4, (DeserializationStrategy)lazyValueArray2[4].getValue(), map);
                        idx |= 16;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new FarmingRouteStore.FarmingSetupsData(idx, str, farmingPosition, amount, list, map, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] lazyValueArray2 = FarmingRouteStore.FarmingSetupsData.getLazyValueArray();
            return new KSerializer[]{
               BuiltinSerializersKt.getNullable(StringSerializer.INSTANCE),
               BuiltinSerializersKt.getNullable(FarmingPosition.Serializer.INSTANCE),
               BuiltinSerializersKt.getNullable(FloatSerializer.INSTANCE),
               (KSerializer)lazyValueArray2[3].getValue(),
               (KSerializer)lazyValueArray2[4].getValue()
            };
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (FarmingRouteStore.FarmingSetupsData)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.farming.utils.PositionsHandler.FarmingSetupsData", INSTANCE, 5
            );
            pluginGeneratedSerialDescriptor.addElement("selectedSetupName", true);
            pluginGeneratedSerialDescriptor.addElement("gardenSpawn", true);
            pluginGeneratedSerialDescriptor.addElement("gardenSpawnYaw", true);
            pluginGeneratedSerialDescriptor.addElement("setups", true);
            pluginGeneratedSerialDescriptor.addElement("pestTraps", true);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

      public static final class Companion {
         public Companion() {
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }

         public final KSerializer getKSerializer() {
            return FarmingRouteStore.FarmingSetupsData.Serializer.INSTANCE;
         }
      }
   }

   public final static class FarmTimestampedId {
      public static final FarmingRouteStore.FarmTimestampedId.Companion COMPANION = new FarmingRouteStore.FarmTimestampedId.Companion(null);
      public final long timestamp;
      public final String label;

      public FarmTimestampedId(long timestamp2, String label2) {
         this.timestamp = timestamp2;
         this.label = label2;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final String getLabel() {
         return this.label;
      }

      public static final class Companion {
         public Companion() {
         }

         public final FarmingRouteStore.FarmTimestampedId computeFarmTimestampedId(byte[] byteVals) {
            ByteBuffer byteBuffer = BinaryPacketCodec.resolveByteBuffer(byteVals);
            return new FarmingRouteStore.FarmTimestampedId(BinaryCodec.readLong(byteBuffer), BinaryPacketCodec.createText(byteBuffer));
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }
   }
}
