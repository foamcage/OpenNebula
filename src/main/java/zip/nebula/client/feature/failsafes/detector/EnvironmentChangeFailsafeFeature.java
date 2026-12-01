package zip.nebula.client.feature.failsafes.detector;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.FailsafesModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
public final class EnvironmentChangeFailsafeFeature implements FailsafeDetector, FeatureBase {
   public static final EnvironmentChangeFailsafeFeature INSTANCE = new EnvironmentChangeFailsafeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final String ENVIRONMENT_CHANGE_LABEL = "Environment Change";
   public static final SettingCategory failsafeSetting = ConfigManager.getOrCreateCategoryWithDefaults(
      FailsafesModule.INSTANCE.getConfigManager(), INSTANCE.getFailsafeName() + " Failsafe", null, 2, null
   );
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Enabled", null, null, null, 28, null);
   public static final ConcurrentLinkedQueue concurrentLinkedQueue = new ConcurrentLinkedQueue();
   public static final Map entriesMap = new LinkedHashMap();
   public static volatile Job activeJob;
   public static final Set entries;

   // $VF: Could not create synchronized statement, marking monitor enters and exits
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   @Subscribe
   private void onReceive(PacketEvent.Receive receive) {
      synchronized (MacroLifecycleManager.INSTANCE){} // $VF: monitorenter 

      try {
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (((activeMacro != null) && (!activeMacro.isPausedOrTravelling())) && activeJob == null) {
            Packet packet = receive.getPacket();
            switch ((Object) (packet)) {
               case ClientboundBlockUpdatePacket _ -> {
      concurrentLinkedQueue.add(
                     TuplesKt.to(((ClientboundBlockUpdatePacket)packet).getPos(), ((ClientboundBlockUpdatePacket)packet).getBlockState().getBlock())
                  );
               }
               case ClientboundSectionBlocksUpdatePacket _ -> {
      ((ClientboundSectionBlocksUpdatePacket)packet).runUpdates(((java.util.function.BiConsumer) (pos, blockState) -> EnvironmentChangeFailsafeFeature.recordConcurrentLinked((BlockPos) pos, (BlockState) blockState)));
               }
               case null, default -> {}
            }

            return;
         }
      } finally {
         // $VF: monitorexit
      }
   }

   @Override
   public String getFailsafeName() {
      return ENVIRONMENT_CHANGE_LABEL;
   }




   @Override
   public void triggerFailsafe(Object obj) {
      FailsafeGeneralFeature.INSTANCE.triggerFailsafeAction(this, 100, obj);
   }



   @Override
   public void resetDetector() {
      concurrentLinkedQueue.clear();
      entriesMap.clear();
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      activeJob = null;
   }

   public static final Job getActiveJob() {
      return activeJob;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!concurrentLinkedQueue.isEmpty()) {
         for (Pair pair = (Pair)concurrentLinkedQueue.poll(); pair != null; pair = (Pair)concurrentLinkedQueue.poll()) {
            this.updateActiveJob((BlockPos)pair.getFirst(), (Block)pair.getSecond());
         }
      }
   }

   @Override
   public boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   private void updateActiveJob(BlockPos pos, Block block) {
      if (activeJob == null) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (Objects.equals(block, Blocks.BEDROCK)) {
               if (!(WorldUtils.distanceFromCorner(pos, player2.position()) > 8.0)) {
                  if (!PickobulusDetector.INSTANCE.isTimeoutDuration()) {
                     if (!((double)pos.getY() >= player2.getY() + (double)7) || !entries.contains(SkyBlockProfileTracker.INSTANCE.getEntry())) {
                        long nowMs = System.currentTimeMillis();
                        CollectionsKt.removeAll(entriesMap.entrySet(), ((kotlin.jvm.functions.Function1) entry -> EnvironmentChangeFailsafeFeature.canHandleTimestamp(nowMs, (java.util.Map.Entry) entry)));
                        entriesMap.put(pos, nowMs);
                        int count = entriesMap.size();
                        if (count > 60) {
                           NebulaChatLogger.processTextAlternate("&7Mass bedrock change detected: &c" + count + " blocks");
                           entriesMap.clear();
                           activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new EnvironmentChangeFailsafeFeature.BedrockCountTask(count, player2, null));
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static final boolean canHandleTimestamp(long longVal, Entry entry) {
      return longVal - ((Number)entry.getValue()).longValue() > 300L;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return failsafeSetting;
   }












   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(EnvironmentChangeFailsafeFeature.class, "enabled", "getEnabled()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
      SkyBlockProfileTracker.Stage[] stages = new SkyBlockProfileTracker.Stage[]{SkyBlockProfileTracker.Stage.DWARVEN_MINES, SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS};
      entries = SetsKt.setOf(stages);
   }

   public static final void recordConcurrentLinked(BlockPos pos, BlockState blockState) {
      concurrentLinkedQueue.add(TuplesKt.to(pos, blockState.getBlock()));
   }


   public static final class BedrockCountTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final int count;
      public final LocalPlayer localPlayer;

      public BedrockCountTask(int count2, LocalPlayer localPlayer2, Continuation continuation) {
         super(2, continuation);
         this.count = count2;
         this.localPlayer = localPlayer2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               long val = DurationKt.toDuration(333, DurationUnit.MILLISECONDS);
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

         Job activeJob2 = EnvironmentChangeFailsafeFeature.getActiveJob();
         if ((activeJob2 != null) && (!activeJob2.isCancelled())) {
            Pair[] pairs = new Pair[]{
               TuplesKt.to("bedrockCount", Integer.valueOf(this.count)), TuplesKt.to("position", NebulaRuntime.resolveTextEntry(this.localPlayer.position()))
            };
            EnvironmentChangeFailsafeFeature.INSTANCE.triggerFailsafe(MapsKt.mapOf(pairs));
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new EnvironmentChangeFailsafeFeature.BedrockCountTask(this.count, this.localPlayer, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((EnvironmentChangeFailsafeFeature.BedrockCountTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
