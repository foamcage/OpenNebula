package zip.nebula.client.feature.rift;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.List;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.YieldKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.world.level.block.StainedGlassBlock;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.ClientCoroutineScope;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class TinyDancerFeature extends MacroBase implements FeatureBase {
   public static final TinyDancerFeature INSTANCE = new TinyDancerFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final boolean ACTIVE = false;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting toggleTinyDancerSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Tiny Dancer", null, ((kotlin.jvm.functions.Function1) boolVal -> TinyDancerFeature.handleTinyDancer(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final SliderSetting firstPunchDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0, "First Punch Delay", "This is in ticks, 1 tick = 50ms", 0, 10, 0, null, null, null, 480, null
   );
   public static final SliderSetting secondPunchDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1, "Second Punch Delay", "This is in ticks, 1 tick = 50ms", 0, 10, 0, null, null, null, 480, null
   );
   public static final boolean CURRENT_ACTIVE = false;
   public static BlockPos targetPos;
   public static boolean active;
   public static boolean currentActive;
   public static boolean primaryActive;
   public static boolean secondaryActive;
   public static int counter;
   public static int activeCounter;
   public static boolean cachedActive;
   public static Job job;

   @Override
   public boolean shouldAllowMovementKeys() {
      return CURRENT_ACTIVE;
   }

   @Override
   public void onFullPause() {
      this.resetTransientState();
   }

   @Override
   public void resetTransientState() {
      if (job != null) {
         KotlinStdlib.cancelJob(job, null, 1);
      }

      job = null;
      targetPos = null;
      active = false;
      currentActive = false;
      primaryActive = false;
      secondaryActive = false;
      counter = 0;
      activeCounter = 0;
      cachedActive = false;
   }

   @Subscribe
   private void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
      this.handleComponent(subTitle.getText());
   }

   private Number getFirstPunchDelay() {
      return (Number)firstPunchDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private boolean canBlockPos(BlockPos pos) {
      int x = pos.getX();
      if ((-265 <= x) && (x < -261)) {
         x = pos.getZ();
         if (((-108 <= x) && (x < -104)) && pos.getY() == 32) {
            return true;
         }
      }

      return false;
   }


   public static final Number resolveAmount(TinyDancerFeature tinyDancerFeature) {
      return tinyDancerFeature.getSecondPunchDelay();
   }

   private boolean shouldTinyDancer() {
      int blockX = MinecraftAccessor.getPlayer().getBlockX();
      if ((-275 <= blockX) && (blockX < -254)) {
         blockX = MinecraftAccessor.getPlayer().getBlockZ();
         if (((-110 <= blockX) && (blockX < -103)) && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
            return true;
         }
      }

      return false;
   }

   @Subscribe
   private void onTitle(OverlayTitleEvent.Title title) {
      this.handleComponent(title.getText());
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfbecd0} ({@code Java_zip_nebula_client_lIlIllIlIllIlIlIIlllIIIlIIIlIIIlIllIIllIllIllIlIIIIIlIllIIIIlIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIlIllIlIllIlIlIIlllIIIlIIIlIIIlIllIIllIllIllIlIIIIIlIllIIIIlIIl}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   @Override
   public boolean shouldReturnBack() {
      return ACTIVE;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleTinyDancerSetting;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfbecd0} ({@code Java_zip_nebula_client_lIlIllIlIllIlIlIIlllIIIlIIIlIIIlIllIIllIllIllIlIIIIIlIllIIIIlIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIlIllIlIllIlIlIIlllIIIlIIIlIIIlIllIIllIllIllIlIIIIIlIllIIIIlIIl}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   public static final Number resolveAmountNow(TinyDancerFeature tinyDancerFeature) {
      return tinyDancerFeature.getFirstPunchDelay();
   }


   private void handleBlockPos(BlockPos pos) {
      double value = (double)pos.getX() + 0.5 - MinecraftAccessor.getPlayer().getX();
      double value2 = (double)pos.getZ() + 0.5 - MinecraftAccessor.getPlayer().getZ();
      float amount = (float)Math.toDegrees(Math.atan2(-value, value2));
      MovementController.moveAlongYawDefault(MovementController.INSTANCE, amount, MinecraftAccessor.getPlayer().getYRot(), false, false, false, 28, null);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   private Number getSecondPunchDelay() {
      return (Number)secondPunchDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public TinyDancerFeature() {
      super("Tiny Dancer", RiftModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(TinyDancerFeature.class, "firstPunchDelay", "getFirstPunchDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TinyDancerFeature.class, "secondPunchDelay", "getSecondPunchDelay()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfbecd0}
    * JNI Export: {@code Java_zip_nebula_client_lIlIllIlIllIlIlIIlllIIIlIIIlIIIlIllIIllIllIllIlIIIIIlIllIIIIlIIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIlIllIlIllIlIlIIlllIIIlIIIlIIIlIllIIllIllIllIlIIIIIlIllIIIIlIIl}
    */
   private static native void $obliqa();

   public static final Unit handleTinyDancer(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (targetPos != null && !active) {
         this.handleBlockPos(targetPos);
         double value = (double)targetPos.getX() + 0.5 - MinecraftAccessor.getPlayer().getX();
         double value2 = (double)targetPos.getZ() + 0.5 - MinecraftAccessor.getPlayer().getZ();
         if (Math.abs(value) < 0.2
            && Math.abs(value2) < 0.2
            && Math.abs(MinecraftAccessor.getPlayer().getDeltaMovement().x) < 0.1
            && Math.abs(MinecraftAccessor.getPlayer().getDeltaMovement().z) < 0.1) {
            cachedActive = false;
            active = true;
            MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
         }
      } else if (active) {
         if (currentActive) {
            counter = 20;
            currentActive = false;
            NebulaChatLogger.logText(this.getMacroName(), "Executing Sneak...");
         }

         if (primaryActive) {
            activeCounter = 5;
            primaryActive = false;
            NebulaChatLogger.logText(this.getMacroName(), "Executing Jump...");
         }

         boolean flag = false;
         boolean matched = false;
         if (counter > 0) {
            flag = true;
            int idx = counter;
            counter = idx + -1;
         }

         if (activeCounter > 0) {
            matched = true;
            int index = activeCounter;
            activeCounter = index + -1;
         }

         MovementController.OverrideClientInput.INSTANCE.stopAllMovement();
         if (flag || matched) {
            MovementController.OverrideClientInput.setOverridesDefault(MovementController.OverrideClientInput.INSTANCE, null, null, null, null, matched, flag, null, 79, null);
         }

         if (secondaryActive && !cachedActive) {
            secondaryActive = false;
            cachedActive = true;
            job = CoroutineUtils.launch(ClientCoroutineScope.getCLIENT_SCOPE(), new TinyDancerFeature.AsyncFetchCoroutine(null));
         }
      }
   }

   private void handleComponent(Component component) {
      String text = component.getString();
      if (text.contains("Sneak")) {
         currentActive = true;
      }

      if (text.contains("Jump")) {
         primaryActive = true;
      }

      if (text.contains("Punch")
         || text.contains("Fight")) {
         secondaryActive = true;
      }

      if (StringsKt.contains(text, "completed", true)) {
         NebulaChatLogger.processTextAlternate(this.getMacroName(), "Dance completed!");
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
      }
   }


   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      Packet packet = pre.getPacket();
      if (packet instanceof ClientboundBlockUpdatePacket) {
         BlockPos pos = ((ClientboundBlockUpdatePacket)packet).getPos();
         if (this.canBlockPos(pos) && ((ClientboundBlockUpdatePacket)packet).getBlockState().getBlock() instanceof StainedGlassBlock) {
            targetPos = pos;
            active = false;
            currentActive = false;
            primaryActive = false;
            secondaryActive = false;
            counter = 0;
            activeCounter = 0;
         }
      }
   }

   public static final class AsyncFetchCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int counter;
      public int activeCounter;
      public int currentCounter;
      public int label;

      public AsyncFetchCoroutine(Continuation continuation) {
         super(2, continuation);
      }

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         int idx;
         int index;
         Object item;
         label51: {
            item = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  idx = TinyDancerFeature.resolveAmountNow(TinyDancerFeature.INSTANCE).intValue();
                  index = 0;
                  break;
               case 1:
                  boolean flag = false;
                  int currentCounter2 = this.currentCounter;
                  index = this.activeCounter;
                  idx = this.counter;
                  ResultKt.throwOnFailure(obj);
                  index++;
                  break;
               case 2:
                  boolean matched = false;
                  int currentCounter3 = this.currentCounter;
                  index = this.activeCounter;
                  idx = this.counter;
                  ResultKt.throwOnFailure(obj);
                  index++;
                  break label51;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            while (index < idx) {
               this.counter = idx;
               this.activeCounter = index;
               this.currentCounter = index;
               this.label = 1;
               if (YieldKt.yield(this) == item) {
                  return item;
               }

               index++;
            }

            InputController.INSTANCE.leftClick();
            idx = TinyDancerFeature.resolveAmount(TinyDancerFeature.INSTANCE).intValue();
            index = 0;
         }

         while (index < idx) {
            this.counter = idx;
            this.activeCounter = index;
            this.currentCounter = index;
            this.label = 2;
            if (YieldKt.yield(this) == item) {
               return item;
            }

            index++;
         }

         InputController.INSTANCE.leftClick();
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new TinyDancerFeature.AsyncFetchCoroutine(continuation);
      }

      public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
         return ((TinyDancerFeature.AsyncFetchCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.resolveCoroutineScope((CoroutineScope)obj, (Continuation)obj2);
      }
   }
}
