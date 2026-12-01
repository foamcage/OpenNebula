package zip.nebula.client.ui.hud.layout;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.runtime.LongState;
import androidx.compose.runtime.MutableLongState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotLongStateKt;
import androidx.compose.runtime.SnapshotStateKt;
import androidx.compose.runtime.snapshots.SnapshotStateList;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.unit.IntSize;
import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function1;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlinx.serialization.json.Json;
import me.kbrewster.eventbus.Subscribe;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.feature.debug.DebugHudRegistry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
public final class HudLayoutRegistry {
   public static final HudLayoutRegistry INSTANCE = new HudLayoutRegistry();
   public static final SnapshotStateList observableList = SnapshotStateKt.mutableStateListOf();
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(false);
   public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(ComposeUnits.intSizeBox(ComposeUnits.intSizeZero()));
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) HudLayoutRegistry::resolveHudsJson));
   public static final Map lookupMap = new LinkedHashMap();
   public static final Set itemSet = new LinkedHashSet();
   public static final Set primaryItemSet = new LinkedHashSet();
   public static final MutableLongState mutableLongState = SnapshotLongStateKt.mutableLongStateOf(0L);
   public static final MutableLongState primaryMutableLongState = SnapshotLongStateKt.mutableLongStateOf(System.currentTimeMillis() / 1000L);
   public static final Comparator ENTRY_COMPARATOR;
   public static int count;

   @Subscribe
   public final void onPre(MinecraftTickEvent.Pre pre) {
      long timestamp = this.getTimestamp();
      this.processTimestampPrimary(timestamp + 1L);
      this.processTimestamp(System.currentTimeMillis() / 1000L);

      for (HudPanelEntry hudPanelEntry : ((Iterable<HudPanelEntry>)(observableList))) {
         hudPanelEntry.processTarget();
      }
   }

   public final Comparator getENTRY_COMPARATOR() {
      return ENTRY_COMPARATOR;
   }

   public final void applyHudPanel(HudPanelEntry hudPanelEntry) {
      if (hudPanelEntry.getCount() != count || count == 0) {
         count++;
         hudPanelEntry.applyCount(count);
      }
   }

   public static final Comparable resolveComparable(HudPanelEntry hudPanelEntry) {
      return hudPanelEntry.getPrimaryCount();
   }

   public static void invokeWithDefaults(HudLayoutRegistry hudLayoutRegistry, String str, int idx, List list, Color color, int index, Object obj) {
      if ((index & 8) != 0) {
         color = null;
      }

      hudLayoutRegistry.processText(str, idx, list, color);
   }

   public final float getFactor() {
      long timestampPrimary = this.getTimestampPrimary();
      return RangesKt.coerceAtLeast((float)((int)(timestampPrimary & 4294967295L)) / 1080.0F, 0.5F);
   }

   public final void processHudPanel(HudPanelEntry hudPanelEntry, long longVal) {
      hudPanelEntry.applyTimestamp(longVal);
      if (!ComposeTextUnitReflectBridge.IntSize_equals_impl0(longVal, ComposeUnits.intSizeZero())
         && !ComposeTextUnitReflectBridge.IntSize_equals_impl0(this.getTimestampPrimary(), ComposeUnits.intSizeZero())) {
         HudLayout state = hudPanelEntry.getState();
         if (state == null) {
            this.processHudPanel(hudPanelEntry);
         } else if (primaryItemSet.remove(hudPanelEntry.getText())) {
            hudPanelEntry.updateState(this.resolveTimestamp(this.resolveTimestamp(state, longVal), longVal, state));
         }
      }
   }

   public final void processHudPanelAlt(HudPanelEntry hudPanelEntry, HudPanelEntry hudPanelEntry2) {
      this.processText(hudPanelEntry.getSecondaryText(), hudPanelEntry.getCountAlt(), CollectionsKt.listOf(hudPanelEntry2), hudPanelEntry.getAccentColor());
      hudPanelEntry2.setPrimaryCount(hudPanelEntry.getPrimaryCount());
   }

   public final Rect resolveBoundsRect(HudPanelEntry hudPanelEntry) {
      HudLayout state = hudPanelEntry.getState();
      if (state == null) {
         return null;
      } else {
         HudLayout hudLayout = state;
         long timestamp = hudPanelEntry.getTimestamp();
         if (ComposeTextUnitReflectBridge.IntSize_equals_impl0(timestamp, ComposeUnits.intSizeZero())) {
            return null;
         } else {
            long val = this.resolveTimestamp(hudLayout, timestamp);
            float amount = (float)((int)(timestamp >> 32));
            float amount2 = (float)((int)(timestamp & 4294967295L));
            long val2 = (long)Float.floatToRawIntBits(amount);
            long val3 = (long)Float.floatToRawIntBits(amount2);
            return ComposeTextUnitReflectBridge.RectKt_Rect_tz77jQw(val, ComposeUnits.sizeRaw(val2 << 32 | val3 & 4294967295L));
         }
      }
   }

   public final long getTimestamp() {
      LongState longState = mutableLongState;
      return longState.getLongValue();
   }

   public final long getTimestampPrimary() {
      androidx.compose.runtime.State state = primaryUiState;
      return ComposeUnits.intSizeUnbox((IntSize)state.getValue());
   }

   public final void processTarget() {
      try {
         Iterable iterable = observableList;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            HudPanelEntry hudPanelEntry = (HudPanelEntry)item;
            list.add(hudPanelEntry.getText());
         }

         Set set = CollectionsKt.toSet((List)list);
         Map map = lookupMap;
         LinkedHashMap map2 = new LinkedHashMap();

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
            String key = (String)entry.getKey();
            if (!set.contains(key)) {
               map2.put(entry.getKey(), entry.getValue());
            }
         }

         Map map3 = map2;
         Iterable iterable2 = observableList;
         Map map4 = map3;
         Collection list2 = new ArrayList();

         for (Object item2 : iterable2) {
            HudPanelEntry hudPanelEntry2 = (HudPanelEntry)item2;
            HudLayout state = hudPanelEntry2.getState();
            Pair pair;
            if (state != null) {
               HudLayout hudLayout = state;
               pair = TuplesKt.to(hudPanelEntry2.getText(), hudLayout);
            } else {
               pair = null;
            }

            if (pair != null) {
               Pair pair2 = pair;
               list2.add(pair2);
            }
         }

         Map map5 = MapsKt.plus(map4, (List)list2);
         Iterable iterable3 = itemSet;
         Collection list3 = new ArrayList();

         for (Object item3 : iterable3) {
            String str = (String)item3;
            if (!set.contains(str)) {
               list3.add(item3);
            }
         }

         Collection collection = (List)list3;
         Iterable iterable4 = observableList;
         Collection collection2 = collection;
         Collection list4 = new ArrayList();

         for (Object item4 : iterable4) {
            HudPanelEntry hudPanelEntry3 = (HudPanelEntry)item4;
            if (hudPanelEntry3.isStatePrimary()) {
               list4.add(item4);
            }
         }

         Iterable iterable5 = (List)list4;
         Collection list5 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable5, 10));

         for (Object item5 : iterable5) {
            HudPanelEntry hudPanelEntry4 = (HudPanelEntry)item5;
            list5.add(hudPanelEntry4.getText());
         }

         List list6 = CollectionsKt.plus(collection2, (List)list5);
         File parentFile = this.getTargetFile().getParentFile();
         if (parentFile != null) {
            parentFile.mkdirs();
         }

         File targetFile = this.getTargetFile();
         Json json = NebulaRuntime.getJSON();
         HudSaveData hudSaveData = new HudSaveData(map5, CollectionsKt.toSet(list6));
         json.getSerializersModule();
         KotlinStdlib.writeText(targetFile, json.encodeToString(HudSaveData.COMPANION.createSerializer(), hudSaveData), null, 2);
      } catch (Throwable throwable) {
         NebulaClient.INSTANCE.getLOGGER().error("Failed to save HUD layouts", throwable);
      }
   }

   public final void processText(String str, int idx, List list, Color color) {
      Iterator it = list.iterator();
      int index = 0;

      while (it.hasNext()) {
         int index2 = index++;
         HudPanelEntry hudPanelEntry = (HudPanelEntry)it.next();
         Iterable iterable = observableList;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it2 = iterable.iterator();

            flag = false;
            while (it2.hasNext()) {

               Object obj = it2.next();
               HudPanelEntry hudPanelEntry2 = (HudPanelEntry)obj;
               if (Objects.equals(hudPanelEntry2.getText(), hudPanelEntry.getText())) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            NebulaClient.INSTANCE.getLOGGER().error("HUD '" + hudPanelEntry.getText() + "' is registered twice, ignoring the second one");
         } else {
            hudPanelEntry.setSecondaryText(str);
            hudPanelEntry.setCount(idx);
            hudPanelEntry.setPrimaryCount(index2);
            hudPanelEntry.setAccentColor(color);
            HudLayout hudLayout = (HudLayout)lookupMap.get(hudPanelEntry.getText());
            hudPanelEntry.updateState(
               hudLayout != null
                  ? HudLayout.copyWithDefaults(hudLayout, 0.0F, 0.0F, 0.0F, 0.0F, this.resolveFactor(hudLayout.getScale()), 0.0F, 0.0F, 111, null)
                  : null
            );
            hudPanelEntry.applyEnabled(hudLayout == null || itemSet.contains(hudPanelEntry.getText()));
            observableList.add(hudPanelEntry);
         }
      }
   }

   private void processTimestamp(long longVal) {
      MutableLongState mutableLongState2 = primaryMutableLongState;
      mutableLongState2.setLongValue(longVal);
   }

   public final float resolveFactor(float floatVal) {
      return RangesKt.coerceIn((float)MathKt.roundToInt(floatVal * 100.0F) / 100.0F, 0.2F, 10.0F);
   }

   private void processTimestampPrimary(long longVal) {
      MutableLongState mutableLongState2 = mutableLongState;
      mutableLongState2.setLongValue(longVal);
   }

   public final boolean isState() {
      androidx.compose.runtime.State state = uiState;
      return (Boolean)state.getValue();
   }

   static {
      INSTANCE.processTargetPrimary();
      invokeWithDefaults(INSTANCE, "Debug", Integer.MAX_VALUE, DebugHudRegistry.resolveItems(), null, 8, null);
      ShutdownHookManager.INSTANCE.registerCloseHook(new HudLayoutRegistry.CoroutineTask(null));
      Function1[] callbacks = new Function1[]{((kotlin.jvm.functions.Function1) hudPanelEntry -> HudLayoutRegistry.resolveComparablePrimary((HudPanelEntry) hudPanelEntry)), ((kotlin.jvm.functions.Function1) hudPanelEntry -> HudLayoutRegistry.resolveComparable((HudPanelEntry) hudPanelEntry))};
      ENTRY_COMPARATOR = ComparisonsKt.compareBy(callbacks);
   }

   public final HudLayout resolveTimestamp(long longVal, long longVal2, HudLayout hudLayout) {
      long timestampPrimary = this.getTimestampPrimary();
      float amount = RangesKt.coerceAtLeast((float)((int)(timestampPrimary >> 32)), 1.0F);
      long timestampPrimary2 = this.getTimestampPrimary();
      float amount2 = RangesKt.coerceAtLeast((float)((int)(timestampPrimary2 & 4294967295L)), 1.0F);
      int idx = (int)(longVal >> 32);
      int index = 0;
      float amount3 = Float.intBitsToFloat(idx);
      float amount4 = RangesKt.coerceIn(amount3, 0.0F, RangesKt.coerceAtLeast(amount - (float)((int)(longVal2 >> 32)), 0.0F));
      index = (int)(longVal & 4294967295L);
      amount3 = Float.intBitsToFloat(index);
      float amount5 = RangesKt.coerceIn(amount3, 0.0F, RangesKt.coerceAtLeast(amount2 - (float)((int)(longVal2 & 4294967295L)), 0.0F));
      float amount6 = this.resolveFactor(amount4 + (float)((int)(longVal2 >> 32)) / 2.0F, amount);
      float amount7 = this.resolveFactor(amount5 + (float)((int)(longVal2 & 4294967295L)) / 2.0F, amount2);
      float amount8 = (amount4 + amount6 * (float)((int)(longVal2 >> 32))) / amount;
      float amount9 = (amount5 + amount7 * (float)((int)(longVal2 & 4294967295L))) / amount2;
      HudLayout hudLayout2 = hudLayout;
      if (hudLayout == null) {
         hudLayout2 = new HudLayout(0.0F, 0.0F);
      }

      return HudLayout.copyWithDefaults(hudLayout2, amount8, amount9, amount6, amount7, 0.0F, 0.0F, 0.0F, 112, null);
   }

   private File getTargetFile() {
      Lazy lazy = lazyValue;
      return (File)lazy.getValue();
   }

   private void processHudPanel(HudPanelEntry hudPanelEntry) {
      HudLayout clientClass = hudPanelEntry.getClientClass();
      if (clientClass == null) {
         float amount = 50.0F;
         float amount2 = 50.0F;
         long val = (long)Float.floatToRawIntBits(amount);
         long val2 = (long)Float.floatToRawIntBits(amount2);
         clientClass = this.resolveTimestamp(
            ComposeTextUnitReflectBridge.Offset_times_tuRUvjQ(ComposeUnits.offset(val << 32 | val2 & 4294967295L), this.getFactor()),
            hudPanelEntry.getTimestamp(),
            null
         );
      }

      hudPanelEntry.updateState(clientClass);
      hudPanelEntry.applyEnabled(false);
   }

   private float resolveFactor(float floatVal, float floatVal2) {
      return floatVal < floatVal2 / 3.0F ? 0.0F : (floatVal > floatVal2 * 2.0F / 3.0F ? 1.0F : 0.5F);
   }

   public static final Comparable resolveComparablePrimary(HudPanelEntry hudPanelEntry) {
      return hudPanelEntry.getCountAlt();
   }

   public final void applyEnabled(boolean flag) {
      MutableState state = uiState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final SnapshotStateList getObservableList() {
      return observableList;
   }

   private void processTargetPrimary() {
      if (this.getTargetFile().exists()) {
         try {
            Json json = NebulaRuntime.getJSON();
            String str = KotlinStdlib.readText(this.getTargetFile(), null, 1);
            json.getSerializersModule();
            HudSaveData hudSaveData = (HudSaveData)json.decodeFromString(HudSaveData.COMPANION.createSerializer(), str);
            lookupMap.putAll(hudSaveData.getLayouts());
            CollectionsKt.addAll(itemSet, hudSaveData.getHiddenInEditor());

            for (LegacyHudState legacyHudState : ((Iterable<LegacyHudState>)(hudSaveData.getModules()))) {
               if (!lookupMap.containsKey(legacyHudState.getId())) {
                  lookupMap.put(
                     legacyHudState.getId(),
                     new HudLayout(legacyHudState.getNormalizedX(), legacyHudState.getNormalizedY(), this.resolveFactor(legacyHudState.getScale()), legacyHudState.getWidthOffset() / legacyHudState.getScale(), legacyHudState.getHeightOffset() / legacyHudState.getScale())
                  );
                  primaryItemSet.add(legacyHudState.getId());
               }
            }
         } catch (Throwable throwable) {
            NebulaClient.INSTANCE.getLOGGER().error("Failed to load HUD layouts", throwable);
         }
      }
   }

   public final long getTimestampSecondary() {
      LongState longState = primaryMutableLongState;
      return longState.getLongValue();
   }

   public final void applyTimestamp(long longVal) {
      MutableState state = primaryUiState;
      IntSize intSize = ComposeUnits.intSizeBox(longVal);
      state.setValue(intSize);
   }

   public final float resolveFactorAlt(HudPanelEntry hudPanelEntry) {
      float factor = this.getFactor();
      HudLayout state = hudPanelEntry.getState();
      return factor * (state != null ? state.getScale() : 1.0F);
   }

   public final long resolveTimestamp(HudLayout hudLayout, long longVal) {
      long timestampPrimary = this.getTimestampPrimary();
      float amount = (float)((int)(timestampPrimary >> 32));
      long timestampPrimary2 = this.getTimestampPrimary();
      float amount2 = (float)((int)(timestampPrimary2 & 4294967295L));
      float amount3 = hudLayout.getX() * amount;
      float anchorX = hudLayout.getAnchorX();
      float amount4 = amount3 - anchorX * (float)((int)(longVal >> 32));
      amount3 = hudLayout.getY() * amount2;
      anchorX = hudLayout.getAnchorY();
      float amount5 = amount3 - anchorX * (float)((int)(longVal & 4294967295L));
      float amount6 = RangesKt.coerceIn(amount4, 0.0F, RangesKt.coerceAtLeast(amount - (float)((int)(longVal >> 32)), 0.0F));
      float amount7 = RangesKt.coerceIn(amount5, 0.0F, RangesKt.coerceAtLeast(amount2 - (float)((int)(longVal & 4294967295L)), 0.0F));
      long val = (long)Float.floatToRawIntBits(amount6);
      long val2 = (long)Float.floatToRawIntBits(amount7);
      return ComposeUnits.offset(val << 32 | val2 & 4294967295L);
   }

   public static final File resolveHudsJson() {
      return FilesKt.resolve(NebulaClient.INSTANCE.getConfigDir(), "huds.json");
   }

   public final boolean isHudPanel(HudPanelEntry hudPanelEntry) {
      return this.isState() ? hudPanelEntry.isState() && !hudPanelEntry.isStatePrimary() : hudPanelEntry.isStateAlternate();
   }

   public static final class CoroutineTask extends SuspendLambda implements Function1<Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               HudLayoutRegistry.INSTANCE.processTarget();
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      public final Object invokeSuspendBody(Continuation continuation) {
         return ((HudLayoutRegistry.CoroutineTask)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj) {
         return this.invokeSuspendBody((Continuation)obj);
      }

      public CoroutineTask(Continuation continuation) {
         super(1, continuation);
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new HudLayoutRegistry.CoroutineTask(continuation);
      }
   }
}
