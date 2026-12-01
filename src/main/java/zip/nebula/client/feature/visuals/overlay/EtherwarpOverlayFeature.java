package zip.nebula.client.feature.visuals.overlay;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.HashSet;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Dispatchers;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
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
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.WorldEvents.ChunkEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.route.DungeonRouteEditorManager;
import zip.nebula.client.feature.dungeonutils.route.RoutesFeature;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class EtherwarpOverlayFeature implements FeatureBase {
   public static final EtherwarpOverlayFeature INSTANCE = new EtherwarpOverlayFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory etherwarpOverlayCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Etherwarp Overlay", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable Etherwarp Overlay", "Highlights reachable etherwarp blocks in the camera view.", null, null, 24, null
   );
   public static final ToggleSetting onlySneakingSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Only Render While Sneaking", null, ((kotlin.jvm.functions.Function0) EtherwarpOverlayFeature::isInactiveExtra), null, 20, null
   );
   public static final ColorSetting colorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(0, 255, 30, 85), "Color", null, ((kotlin.jvm.functions.Function0) EtherwarpOverlayFeature::isInactive), null, 20, null
   );
   public static final SliderSetting edgesWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.5, "Edges Width", null, 0.0, 5.0, 1, null, ((kotlin.jvm.functions.Function0) EtherwarpOverlayFeature::isInactivePrimary), null, 324, null
   );
   public static final ToggleSetting sidesThroughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Render Sides Through Walls", null, ((kotlin.jvm.functions.Function0) EtherwarpOverlayFeature::isInactiveSecondary), null, 20, null
   );
   public static final ToggleSetting edgesThroughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Render Edges Through Walls", null, ((kotlin.jvm.functions.Function0) EtherwarpOverlayFeature::isInactiveFallback), null, 20, null
   );
   public static ClientLevel clientLevel;
   public static final HashSet seenSet = new HashSet();
   public static AABB bounds;
   public static long timestamp;
   public static long TIMESTAMP;
   public static Job activeJob;
   public static EtherwarpTargetSolver etherwarpTargetSolver = new EtherwarpTargetSolver();
   public static Frustum frustum;
   public static List items = CollectionsKt.emptyList();

   public static final boolean isInactive() {
      return !INSTANCE.getEnabled();
   }


   private void updateState() {
      long val = TIMESTAMP;
      TIMESTAMP = val + 1L;
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      activeJob = null;
      etherwarpTargetSolver = new EtherwarpTargetSolver();
      clientLevel = null;
      seenSet.clear();
      bounds = null;
      items = CollectionsKt.emptyList();
      frustum = null;
      timestamp = 0L;
   }


   public static final boolean isInactivePrimary() {
      return !INSTANCE.getEnabled();
   }



   private boolean getEdgesThroughWalls() {
      return (Boolean)edgesThroughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   private boolean getOnlySneaking() {
      return (Boolean)onlySneakingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private Number getEdgesWidth() {
      return (Number)edgesWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled()) {
         frustum = new Frustum(render3DEvent.getFrustum());
         if (!this.getOnlySneaking() || MovementController.INSTANCE.isMovementLocked()) {
            for (AABB bounds2 : ((Iterable<AABB>)(items))) {
               WorldRender3D.INSTANCE
                  .handleRenderDEvent(render3DEvent, bounds2, this.getColor(), this.getColor(), this.getEdgesWidth().doubleValue(), !this.getSidesThroughWalls(), !this.getEdgesThroughWalls());
            }
         }
      }
   }

   @Subscribe
   private void onChanged(BlockUpdateEvent.Changed changed) {
      if (changed.getLevel() == clientLevel && ((bounds != null) && (bounds.intersects(new AABB(changed.getPos()))))) {
         seenSet.add(new BlockPos(changed.getPos().getX() >> 4, changed.getPos().getY() >> 4, changed.getPos().getZ() >> 4));
         int idx = ((int)(timestamp++));
      }
   }

   @Subscribe
   private void onUnload(ChunkEvent.Unload unload) {
      this.applyContext(unload);
   }

   private void applyContext(ChunkEvent chunkEvent) {
      if (chunkEvent.getLevel() == clientLevel) {
         if (bounds != null) {
            AABB bounds2 = bounds;
            int idx = chunkEvent.getChunk().getPos().x() << 4;
            int index = chunkEvent.getChunk().getPos().z() << 4;
            if (!(bounds2.maxX < (double)idx) && !(bounds2.minX > (double)(idx + 16)) && !(bounds2.maxZ < (double)index) && !(bounds2.minZ > (double)(index + 16))) {
               int index2 = chunkEvent.getLevel().getMinY() >> 4;
               int index3 = chunkEvent.getLevel().getMaxY() >> 4;
               for (; index2 <= index3; index2++) {
                     seenSet.add(new BlockPos(idx >> 4, index2, index >> 4));
                                    }

               index2 = ((int)(timestamp++));
            }
         }
      }
   }

   @Subscribe
   private void onLoad(ChunkEvent.Load load) {
      this.applyContext(load);
   }

   private boolean getSidesThroughWalls() {
      return (Boolean)sidesThroughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateState();
   }

   public static final long getTIMESTAMP() {
      return TIMESTAMP;
   }

   public static final void setItems(List list) {
      items = list;
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean matchesEtherwarpOverlayFeature(EtherwarpOverlayFeature etherwarpOverlayFeature) {
      return etherwarpOverlayFeature.getEnabled();
   }


   private Color getColor() {
      return (Color)colorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final ClientLevel getClientLevel() {
      return clientLevel;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return etherwarpOverlayCategory;
   }











   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean isInactiveExtra() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      ClientLevel level = MinecraftAccessor.getLevel();
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (this.getEnabled() && level != null && player != null) {
         if (clientLevel != level) {
            this.updateState();
            clientLevel = level;
         }

         Double etherwarpRange = RaycastUtil.INSTANCE.getEtherwarpRange();
         if (etherwarpRange == null) {
            if (activeJob != null) {
               this.updateState();
            }
         } else if (frustum != null) {
            Frustum frustum2 = frustum;
            Vec3 pendingQueueSecondary = ZeroPingEtherwarpFeature.INSTANCE.getPendingQueueSecondary();
            if (pendingQueueSecondary == null) {
               pendingQueueSecondary = player.position();
            }

            Vec3 vec = pendingQueueSecondary;
            double value = RoutesFeature.INSTANCE.getZpew() && DungeonRouteEditorManager.INSTANCE.isSecondaryActive() ? 0.05 : 0.0;
            Vec3 vec2 = vec.add(0.0, MobHeadTextureUtil.resolveDistanceForPlayer(player, vec) + value, 0.0);
            bounds = new AABB(vec2, vec2).inflate(etherwarpRange + 3.0);
            if (!(activeJob != null) || (activeJob.isCompleted())) {
               EtherwarpTargetSolver.VecHolder vecHolder = new EtherwarpTargetSolver.VecHolder(
                  vec2, etherwarpRange, new Frustum(frustum2), level, timestamp, CollectionsKt.toSet(seenSet)
               );
               seenSet.clear();
               EtherwarpTargetSolver etherwarpTargetSolver2 = etherwarpTargetSolver;
               long val = TIMESTAMP;
               activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), Dispatchers.getDefault(), new EtherwarpOverlayFeature.EtherwarpTargetSolverTask(etherwarpTargetSolver2, vecHolder, val, level, null));
            }
         }
      } else {
         if (clientLevel != null) {
            this.updateState();
         }
      }
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(EtherwarpOverlayFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(EtherwarpOverlayFeature.class, "onlySneaking", "getOnlySneaking()Z", 0),
         new PropertyReference1Impl(EtherwarpOverlayFeature.class, "color", "getColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(EtherwarpOverlayFeature.class, "edgesWidth", "getEdgesWidth()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EtherwarpOverlayFeature.class, "sidesThroughWalls", "getSidesThroughWalls()Z", 0),
         new PropertyReference1Impl(EtherwarpOverlayFeature.class, "edgesThroughWalls", "getEdgesThroughWalls()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }


   public static final class EtherwarpTargetSolverTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final EtherwarpTargetSolver etherwarpTargetSolver;
      public final EtherwarpTargetSolver.VecHolder context;
      public final long timestamp;
      public final ClientLevel clientLevel;

      public EtherwarpTargetSolverTask(EtherwarpTargetSolver etherwarpTargetSolver2, EtherwarpTargetSolver.VecHolder context2, long timestamp2, ClientLevel clientLevel2, Continuation continuation) {
         super(2, continuation);
         this.etherwarpTargetSolver = etherwarpTargetSolver2;
         this.context = context2;
         this.timestamp = timestamp2;
         this.clientLevel = clientLevel2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               EtherwarpTargetSolver etherwarpTargetSolver2 = this.etherwarpTargetSolver;
               EtherwarpTargetSolver.VecHolder context2 = this.context;
               Function1 callback = list -> EtherwarpOverlayFeature.EtherwarpTargetSolverTask.onTimestamp(this.timestamp, this.clientLevel, (java.util.List) list);
               Continuation continuation = this;
               this.label = 1;
               if (etherwarpTargetSolver2.executeAsync(context2, callback, continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new EtherwarpOverlayFeature.EtherwarpTargetSolverTask(this.etherwarpTargetSolver, this.context, this.timestamp, this.clientLevel, continuation);
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((EtherwarpOverlayFeature.EtherwarpTargetSolverTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void processTimestamp(long longVal, ClientLevel level, List list) {
         if (EtherwarpOverlayFeature.getTIMESTAMP() == longVal
            && EtherwarpOverlayFeature.matchesEtherwarpOverlayFeature(EtherwarpOverlayFeature.INSTANCE)
            && EtherwarpOverlayFeature.getClientLevel() == level) {
            EtherwarpOverlayFeature.setItems(list);
         }
      }

      public static final Unit onTimestamp(long longVal, ClientLevel level, List list) {
         NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> EtherwarpOverlayFeature.EtherwarpTargetSolverTask.processTimestamp(longVal, level, list)));
         return Unit.INSTANCE;
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
