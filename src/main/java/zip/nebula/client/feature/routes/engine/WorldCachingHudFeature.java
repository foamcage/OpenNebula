package zip.nebula.client.feature.routes.engine;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.awt.Color;
import java.util.List;
import java.util.Map;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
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
import zip.nebula.client.event.PacketEvents.LocationPacketEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.PathfindingModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.NativePathfinderBridge;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.PathfindingHudOverlay;
import zip.nebula.client.util.pathfinding.engine.PathfindingMapCache;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class WorldCachingHudFeature implements FeatureBase, SettingsOwner {
   public static final WorldCachingHudFeature INSTANCE = new WorldCachingHudFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory hUDsCategory = ConfigManager.getOrCreateCategoryWithDefaults(PathfindingModule.INSTANCE.getConfigManager(), "HUDs", null, 2, null);
   public static final List ITEMS = CollectionsKt.listOf(
      new HudPanelEntry("WorldCaching", "World Caching", ((kotlin.jvm.functions.Function0) WorldCachingHudFeature::shouldShowHudNow), ((kotlin.jvm.functions.Function0) WorldCachingHudFeature::shouldShowHudSafe), 450L, WorldCachingHudFeature.PathfindingHudSingletons.INSTANCE.getComposableContent())
   );
   public static final Map ENTRIES_BY_KEY;
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "World Caching HUD", "Show a progress bar for chunk caching on the current island", null, null, 24, null
   );
   public static final ToggleSetting highlightUncachedSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Highlight Uncached Chunks", "While the island isn't fully cached, mark the chunks still missing in the world", null, null, 24, null
   );
   public static final Color CRIMSON_COLOR = new Color(255, 70, 70, 30);
   public static final Color ACTIVE_CRIMSON_COLOR = new Color(255, 70, 70, 170);
   public static final MutableState mutableState = ComposeStateUtils.mutableStateOf(0.0F);
   public static final MutableState activeMutableState = ComposeStateUtils.mutableStateOf(false);
   public static final MutableState currentMutableState = ComposeStateUtils.mutableStateOf("");
   public static final MutableState primaryMutableState = ComposeStateUtils.mutableStateOf(null);
   public static boolean active;
   public static int counter;
   public static Job job;
   public static int activeCounter;
   public static boolean currentActive;
   public static long[] timestampArray = new long[0];

   public final NativePathfinderBridge.WalkIndexStatus getComponent() {
      State state = primaryMutableState;
      return (NativePathfinderBridge.WalkIndexStatus)state.getValue();
   }

   public final Map getENTRIES_BY_KEY() {
      return ENTRIES_BY_KEY;
   }

   public final boolean getHighlightUncached() {
      return (Boolean)highlightUncachedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private long[] resolveTimestampArray(WorldCachingHudFeature.ChunkBounds chunkBounds) {
      LongOpenHashSet longOpenHashSet = PathfindingMapCache.INSTANCE.resolveLongOpenHashSet(chunkBounds);
      LongArrayList longArrayList = new LongArrayList();
      int minChunkX = chunkBounds.getMinChunkX();
      int maxChunkX = chunkBounds.getMaxChunkX();
      for (; minChunkX <= maxChunkX; minChunkX++) {
            int minChunkZ = chunkBounds.getMinChunkZ();
            int maxChunkZ = chunkBounds.getMaxChunkZ();
            for (; minChunkZ <= maxChunkZ; minChunkZ++) {
                  long val = ChunkPos.pack(minChunkX, minChunkZ);
                  if (!longOpenHashSet.contains(val)) {
                     longArrayList.add(val);
                  }

            }

      }

      return longArrayList.toLongArray();
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateShowHud();
      active = false;
      this.setNativePathfinder(null);
      timestampArray = new long[0];
      this.setShowHudAlt(0.0F);
      this.setShowHud(false);
      counter = 0;
      this.cancelShowHud();
   }

   public final boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final boolean shouldShowHud() {
      State state = activeMutableState;
      return (Boolean)state.getValue();
   }

   public final void setNativePathfinder(NativePathfinderBridge.WalkIndexStatus walkIndexStatus) {
      MutableState state = primaryMutableState;
      state.setValue(walkIndexStatus);
   }





   public final String getText() {
      State state = currentMutableState;
      return (String)state.getValue();
   }

   public static final void setActive(boolean flag) {
      active = flag;
   }

   public static final boolean shouldShowHudNow() {
      return INSTANCE.getShowHud();
   }

   public static final long[] resolveTimestampArray(WorldCachingHudFeature showHudFeature, WorldCachingHudFeature.ChunkBounds chunkBounds) {
      return showHudFeature.resolveTimestampArray(chunkBounds);
   }

   public final void setShowHud(boolean flag) {
      MutableState state = activeMutableState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   private void cancelShowHud() {
      if (job != null) {
         KotlinStdlib.cancelJob(job, null, 1);
      }

      job = null;
   }

   public static final void handleShowHudFeature(WorldCachingHudFeature showHudFeature, int idx, WorldCachingHudFeature.ChunkBounds chunkBounds) {
      showHudFeature.handleChunkBounds(idx, chunkBounds);
   }


   public static final void setTimestampArray(long[] longVals) {
      timestampArray = longVals;
   }

   public final void setText(String str) {
      MutableState state = currentMutableState;
      state.setValue(str);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return hUDsCategory;
   }









   private void handleChunkBounds(int idx, WorldCachingHudFeature.ChunkBounds chunkBounds) {
      int counter2 = chunkBounds.getCounter();
      float amount = RangesKt.coerceIn((float)idx / (float)counter2, 0.0F, 1.0F);
      this.setShowHudAlt(amount);
      if (amount >= 1.0F && (active || this.getComponent() == null)) {
         if ((job != null) && (job.isActive())) {
            return;
         }

         job = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new WorldCachingHudFeature.DelayedTaskCoroutine(null));
      } else {
         this.cancelShowHud();
         this.setShowHud(true);
      }
   }



   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!this.shouldShowHud()) {
         counter = 0;
      } else {
         counter++;
         if (counter % 20 == 0) {
            SkyBlockProfileTracker.Stage entry = SkyBlockProfileTracker.INSTANCE.getEntry();
            WorldCachingHudFeature.ChunkBounds chunkBounds = (WorldCachingHudFeature.ChunkBounds)ENTRIES_BY_KEY.get(entry);
            if (chunkBounds == null) {
               return;
            }

            WorldCachingHudFeature.ChunkBounds chunkBounds2 = chunkBounds;
            this.handleChunkBounds(chunkBounds2);
         }
      }
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(WorldCachingHudFeature.class, "showHud", "getShowHud()Z", 0),
         new PropertyReference1Impl(WorldCachingHudFeature.class, "highlightUncached", "getHighlightUncached()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      Pair[] pairs = new Pair[]{
         TuplesKt.to(SkyBlockProfileTracker.Stage.HUB, new WorldCachingHudFeature.ChunkBounds(-18, -14, 11, 13)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.GARDEN, new WorldCachingHudFeature.ChunkBounds(-15, -15, 14, 14)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.THE_FARMING_ISLAND, new WorldCachingHudFeature.ChunkBounds(5, -40, 24, -20)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.THE_PARK, new WorldCachingHudFeature.ChunkBounds(-31, -8, -17, 5)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.GALATEA, new WorldCachingHudFeature.ChunkBounds(-48, -7, -33, 6)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.SPIDERS_DEN, new WorldCachingHudFeature.ChunkBounds(-25, -23, -9, -9)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.THE_END, new WorldCachingHudFeature.ChunkBounds(-49, -26, -29, -9)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.CRIMSON_ISLE, new WorldCachingHudFeature.ChunkBounds(-46, -68, 2, -26)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.GOLD_MINE, new WorldCachingHudFeature.ChunkBounds(-6, -25, 2, -17)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.DEEP_CAVERNS, new WorldCachingHudFeature.ChunkBounds(-6, -4, 4, 5)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.DWARVEN_MINES, new WorldCachingHudFeature.ChunkBounds(-8, -11, 12, 29)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.BACKWATER_BAYOU, new WorldCachingHudFeature.ChunkBounds(-2, -3, 4, 2)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.LOTUS_ATOLL, new WorldCachingHudFeature.ChunkBounds(-2, -5, 6, 3)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.WINTER_ISLAND, new WorldCachingHudFeature.ChunkBounds(0, 0, 0, 0)),
         TuplesKt.to(SkyBlockProfileTracker.Stage.TORRHUS_CANYON, new WorldCachingHudFeature.ChunkBounds(-49, 7, -32, 20))
      };
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
   }

   public final float getShowHudNow() {
      State state = mutableState;
      return ((Number)state.getValue()).floatValue();
   }

   public static final void setCurrentActive(boolean flag) {
      currentActive = flag;
   }

   public static final boolean shouldShowHudSafe() {
      return INSTANCE.shouldShowHud();
   }

   public static final int getActiveCounter() {
      return activeCounter;
   }

   public final void setShowHudAlt(float floatVal) {
      MutableState state = mutableState;
      Float amount = floatVal;
      state.setValue(amount);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getShowHud() && this.getHighlightUncached() && this.shouldShowHud()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(player, render3DEvent.getTickDelta());
            if (vec != null) {
               double y = vec.y;
               double value = y - 4.0;
               double value2 = y + 12.0;
               long[] longVals = timestampArray;
               int idx = 0;

               for (int i = longVals.length; idx < i; idx++) {
                  long val = longVals[idx];
                  double value3 = (double)ChunkPos.getX(val) * 16.0;
                  double value4 = (double)ChunkPos.getZ(val) * 16.0;
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE,
                     render3DEvent,
                     new AABB(value3, value, value4, value3 + 16.0, value2, value4 + 16.0),
                     CRIMSON_COLOR,
                     ACTIVE_CRIMSON_COLOR,
                     1.5,
                     false,
                     false,
                     16,
                     null
                  );
               }

               return;
            }
         }
      }
   }

   @Subscribe
   private void onLocationPacketEvent(LocationPacketEvent locationPacketEvent) {
      this.updateShowHud();
      active = false;
      SkyBlockProfileTracker.Stage stage = SkyBlockProfileTracker.Stage.Companion.findEntry((String)locationPacketEvent.getPacket().mode().orElse(""));
      WorldCachingHudFeature.ChunkBounds chunkBounds = (WorldCachingHudFeature.ChunkBounds)ENTRIES_BY_KEY.get(stage);
      if (chunkBounds != null && chunkBounds.getCounter() > 0) {
         this.setText(stage.getSecondaryText());
         this.cancelShowHud();
         this.setShowHud(true);
         this.handleChunkBounds(chunkBounds);
      } else {
         this.setShowHud(false);
      }
   }


   private void handleChunkBounds(WorldCachingHudFeature.ChunkBounds chunkBounds) {
      if (!currentActive) {
         currentActive = true;
         int idx = activeCounter;
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new WorldCachingHudFeature.AsyncFetchCoroutine(chunkBounds, idx, null));
      }
   }

   private void updateShowHud() {
      int idx = activeCounter++;
      currentActive = false;
   }

   public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public Object receiver;
      public final WorldCachingHudFeature.ChunkBounds chunkBounds;
      public final int counter;

      public AsyncFetchCoroutine(WorldCachingHudFeature.ChunkBounds chunkBounds2, int counter2, Continuation continuation) {
         super(2, continuation);
         this.chunkBounds = chunkBounds2;
         this.counter = counter2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         CoroutineScope receiver2 = (CoroutineScope)this.receiver;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               WorldCachingHudFeature.ChunkBounds chunkBounds2 = this.chunkBounds;

               Object item;
               try {
                  item = KotlinResultUtils.of(WorldCachingHudFeature.resolveTimestampArray(WorldCachingHudFeature.INSTANCE, chunkBounds2));
               } catch (Throwable throwable) {
                  item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
               }

               Throwable ex = KotlinResultUtils.exceptionOrNull(item);
               if (ex != null) {
                  Throwable ex2 = ex;
                  NebulaClient.INSTANCE.getLOGGER().error("Failed to count cached chunks", ex2);
               }

               long[] longVals = (long[])(KotlinResultUtils.isFailure(item) ? null : item);

               try {
                  item = KotlinResultUtils.of(NativePathfinderBridge.INSTANCE.getWalkIndexStatus());
               } catch (Throwable throwable2) {
                  item = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
               }

               NativePathfinderBridge.WalkIndexStatus walkIndexStatus = (NativePathfinderBridge.WalkIndexStatus)(KotlinResultUtils.isFailure(item) ? null : item);
               NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> WorldCachingHudFeature.AsyncFetchCoroutine.handleNativePathfinder(this.counter, walkIndexStatus, longVals, this.chunkBounds)));
               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         WorldCachingHudFeature.AsyncFetchCoroutine asyncFetchCoroutine = new WorldCachingHudFeature.AsyncFetchCoroutine(this.chunkBounds, this.counter, continuation);
         asyncFetchCoroutine.receiver = obj;
         return asyncFetchCoroutine;
      }

      public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
         return ((WorldCachingHudFeature.AsyncFetchCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void handleNativePathfinder(int idx, NativePathfinderBridge.WalkIndexStatus walkIndexStatus, long[] longVals, WorldCachingHudFeature.ChunkBounds chunkBounds2) {
         if (idx == WorldCachingHudFeature.getActiveCounter()) {
            WorldCachingHudFeature.setCurrentActive(false);
            WorldCachingHudFeature.INSTANCE.setNativePathfinder(walkIndexStatus);
            if ((walkIndexStatus != null) && (walkIndexStatus.isWalkIndexReady())) {
               WorldCachingHudFeature.setActive(true);
            }

            if (longVals != null) {
               WorldCachingHudFeature.setTimestampArray(longVals);
               WorldCachingHudFeature.handleShowHudFeature(WorldCachingHudFeature.INSTANCE, chunkBounds2.getCounter() - longVals.length, chunkBounds2);
            }
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.resolveCoroutineScope((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public static final class ChunkBounds {
      public final int minChunkX;
      public final int minChunkZ;
      public final int maxChunkX;
      public final int maxChunkZ;
      public final int counter;

      public final boolean canChunkBounds(int idx, int index) {
         int minChunkX2 = this.minChunkX;
         if ((idx <= this.maxChunkX) && (minChunkX2 <= idx)) {
            minChunkX2 = this.minChunkZ;
            if ((index <= this.maxChunkZ) && (minChunkX2 <= index)) {
               return true;
            }
         }

         return false;
      }

      public final int getMinChunkZ() {
         return this.minChunkZ;
      }

      public final int getMinChunkX() {
         return this.minChunkX;
      }

      public final int getMaxChunkX() {
         return this.maxChunkX;
      }

      public final boolean canBlockPos(BlockPos pos) {
         return this.canChunkBounds(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
      }

      public ChunkBounds(int minChunkX2, int minChunkZ2, int maxChunkX2, int maxChunkZ2) {
         this.minChunkX = minChunkX2;
         this.minChunkZ = minChunkZ2;
         this.maxChunkX = maxChunkX2;
         this.maxChunkZ = maxChunkZ2;
         this.counter = (this.maxChunkX - this.minChunkX + 1) * (this.maxChunkZ - this.minChunkZ + 1);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WorldCachingHudFeature.ChunkBounds)) {
            return false;
         } else {
            WorldCachingHudFeature.ChunkBounds chunkBounds = (WorldCachingHudFeature.ChunkBounds)other;
            if (this.minChunkX != chunkBounds.minChunkX) {
               return false;
            } else if (this.minChunkZ != chunkBounds.minChunkZ) {
               return false;
            } else {
               return !(this.maxChunkX != chunkBounds.maxChunkX) && (this.maxChunkZ == chunkBounds.maxChunkZ);
            }
         }
      }

      @Override
      public String toString() {
         int maxChunkZ2 = this.maxChunkZ;
         int maxChunkX2 = this.maxChunkX;
         int minChunkZ2 = this.minChunkZ;
         int minChunkX2 = this.minChunkX;
         return "ChunkBounds(minChunkX=" + minChunkX2 + ", minChunkZ=" + minChunkZ2 + ", maxChunkX=" + maxChunkX2 + ", maxChunkZ=" + maxChunkZ2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Integer.hashCode(this.minChunkX);
         idx = idx * 31 + Integer.hashCode(this.minChunkZ);
         idx = idx * 31 + Integer.hashCode(this.maxChunkX);
         return idx * 31 + Integer.hashCode(this.maxChunkZ);
      }

      public final int getMaxChunkZ() {
         return this.maxChunkZ;
      }

      public final int getCounter() {
         return this.counter;
      }
   }

   public static final class DelayedTaskCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;

      public DelayedTaskCoroutine(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               long val = DurationKt.toDuration(2, DurationUnit.SECONDS);
               Continuation continuation = this;
               this.label = 1;
               if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         WorldCachingHudFeature.INSTANCE.setShowHud(false);
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new WorldCachingHudFeature.DelayedTaskCoroutine(continuation);
      }

      public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
         return ((WorldCachingHudFeature.DelayedTaskCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.resolveCoroutineScope((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public final static class PathfindingHudSingletons {
      public static final WorldCachingHudFeature.PathfindingHudSingletons INSTANCE = new WorldCachingHudFeature.PathfindingHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(-1426331149, false, ((kotlin.jvm.functions.Function2) (composer, number) -> WorldCachingHudFeature.PathfindingHudSingletons.renderPathfindingHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableContent() {
         return composableContent;
      }

      public static final Unit renderPathfindingHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            PathfindingHudOverlay.renderPathfinding(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }
}
