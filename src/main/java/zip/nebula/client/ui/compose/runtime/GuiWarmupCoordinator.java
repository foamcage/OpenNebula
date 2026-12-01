package zip.nebula.client.ui.compose.runtime;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeUiReflectBridge;
import androidx.compose.animation.core.MutableTransitionState;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.CompositionLocalKt;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.ProvidedValue;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.scene.ComposeScene;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import net.minecraft.client.gui.screens.Screen;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.module.ModuleRegistry;
import zip.nebula.client.ui.render.world.BatchRenderAccumulator;
import zip.nebula.client.ui.render.world.ComposeBlurCommand;
import zip.nebula.client.ui.render.gpu.ComposeGpuResources;
import zip.nebula.client.ui.render.gpu.TextureBindingContent;
import zip.nebula.client.ui.screen.AltMainMenuScreen;
import zip.nebula.client.ui.screen.core.ClientNavigationShell;
import zip.nebula.client.ui.screen.core.ComposeScreen;
import zip.nebula.client.ui.screen.core.LocalNavController;
import zip.nebula.client.ui.screen.settings.ModuleNavigationState;
import zip.nebula.client.ui.theme.NebulaTheme;
import zip.nebula.client.ui.widget.core.SettingWarmupColumn;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.compose.bridge.ComposeSceneManager;
import zip.nebula.client.ui.compose.input.ScrollHostCompositionLocal;
public final class GuiWarmupCoordinator {
   public static final GuiWarmupCoordinator INSTANCE = new GuiWarmupCoordinator();
   public static GuiWarmupCoordinator.StateData nestedState;
   public static boolean ENABLED;

   public static final Unit renderContent(
      MutableState state, MutableTransitionState mutableTransitionState, NavController navController, ModuleNavigationState moduleNavigationState, Composer composer2, int idx
   ) {
      if (composer2.shouldExecute((idx & 3) != 2, idx & 1)) {
         switch (((GuiWarmupCoordinator.Mode)state.getValue())) {
            case Shell:
               composer2.startReplaceGroup(10823262);
               ClientNavigationShell.renderSection(
                  mutableTransitionState, navController, moduleNavigationState, composer2, MutableTransitionState.$stable | NavController.STABLE_MASK << 3 | ModuleNavigationState.COMPOSE_STABILITY << 6, 0
               );
               composer2.endReplaceGroup();
               break;
            case SettingComponents:
               composer2.startReplaceGroup(10833591);
               NebulaTheme.provideTheme(
                  null,
                  null,
                  null,
                  ComposableLambdaKt.rememberComposableLambda(-1002197086, true, ((kotlin.jvm.functions.Function2) (composer, number) -> GuiWarmupCoordinator.renderContent(navController, moduleNavigationState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())), composer2, 54),
                  composer2,
                  3072,
                  7
               );
               composer2.endReplaceGroup();
               break;
            default:
               composer2.startReplaceGroup(10822166);
               composer2.endReplaceGroup();
               throw new NoWhenBranchMatchedException();
         }
      } else {
         composer2.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   private void processTarget() {
      GuiWarmupCoordinator.StateData stateData = nestedState;
      if (nestedState == null) {
         stateData = this.resolveTarget();
         if (stateData == null) {
            return;
         }
      }

      GuiWarmupCoordinator.StateData stateData2 = stateData;
      Function0 action = (Function0)stateData2.getPendingQueue().removeFirstOrNull();
      if (action == null) {
         this.processTargetSecondary();
      } else {
         action.invoke();
         stateData2.setTimestamp(stateData2.getTimestamp() + 2000000000L);
         NebulaComposeCanvas nebulaComposeCanvas = new NebulaComposeCanvas(new GuiWarmupCoordinator.NoOpComposeSink(ComposeGpuResources.INSTANCE.getVertexBatch()), MinecraftAccessor.getInstance().getWindow().getWidth(), MinecraftAccessor.getInstance().getWindow().getHeight());
         ComposeSceneManager.renderScene(stateData2.getComposeScene(), nebulaComposeCanvas, stateData2.getTimestamp());
         nebulaComposeCanvas.flushAndRestoreAll();
      }
   }

   private static final void registerPendingQueue(ArrayDeque arrayDeque, Function0 action) {
      arrayDeque.add(action);
      arrayDeque.add(((kotlin.jvm.functions.Function0) GuiWarmupCoordinator::resolveTargetPrimary));
   }

   public static final Unit renderContent(NavController navController, ModuleNavigationState moduleNavigationState, Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         ProvidedValue[] providedValues = new ProvidedValue[]{
            LocalNavController.getCOMPOSITION_LOCAL().provides(navController), ScrollHostCompositionLocal.getLOCAL_SCROLL_HOST().provides(moduleNavigationState)
         };
         CompositionLocalKt.CompositionLocalProvider(providedValues, GuiWarmupCoordinator.WarmupScreenComposable.INSTANCE.getComposableLambda(), composer, 48);
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   public final void processTargetPrimary() {
      if (!ENABLED && NebulaClient.INSTANCE.isDevMode()) {
         if (MinecraftAccessor.getInstance().level != null) {
            this.processTargetSecondary();
         } else {
            Screen screen = MinecraftAccessor.getInstance().gui.screen();
            if (!(screen instanceof ComposeScreen) || screen instanceof AltMainMenuScreen) {
               try {
                  this.processTarget();
               } catch (Throwable throwable) {
                  NebulaClient.INSTANCE.getLOGGER().warn("GUI warm-up failed, skipping the rest of it", throwable);
                  this.processTargetSecondary();
               }
            }
         }
      }
   }

   public static final Unit resolveModules(NavController navController) {
      navController.replaceRoot("modules");
      return Unit.INSTANCE;
   }

   private GuiWarmupCoordinator.StateData resolveTarget() {
      int width = MinecraftAccessor.getInstance().getWindow().getWidth();
      int height = MinecraftAccessor.getInstance().getWindow().getHeight();
      if (width > 0 && height > 0) {
         MutableState state = ComposeStateUtils.mutableStateOf(GuiWarmupCoordinator.Mode.Shell);
         MutableTransitionState mutableTransitionState = new MutableTransitionState(true);
         NavController navController = new NavController((String)CollectionsKt.first(ClientNavigationShell.getSecondaryItems()));
         ModuleNavigationState moduleNavigationState = new ModuleNavigationState();
         ComposeScene composeScene = ComposeSceneManager.createSceneWithDefaults(null, 1, null);
         composeScene.setDensity(ComposeTextUnitReflectBridge.DensityKt_Density$default(MinecraftAccessor.getWindowContentScale(), 0.0F, 2, null));
         ComposeUiReflectBridge.ComposeScene_setSize_fhxjrPA(
            composeScene, ComposeUnits.intSizeBox(ComposeUnits.intSize((long)width << 32 | (long)height & 4294967295L))
         );
         ComposeSceneManager.setSceneContent(
            composeScene, ComposableLambdaKt.composableLambdaInstance(406714719, true, ((kotlin.jvm.functions.Function2) (composer, number) -> GuiWarmupCoordinator.renderContent(state, mutableTransitionState, navController, moduleNavigationState, (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())))
         );
         ArrayDeque arrayDeque = new ArrayDeque();
         Iterable secondaryItems = ClientNavigationShell.getSecondaryItems();

         for (Object item : secondaryItems) {
            String str = (String)item;
            registerPendingQueue(arrayDeque, ((kotlin.jvm.functions.Function0) () -> GuiWarmupCoordinator.resolveTargetExtra(navController, str)));
         }

         registerPendingQueue(arrayDeque, ((kotlin.jvm.functions.Function0) () -> GuiWarmupCoordinator.resolveModules(navController)));
         secondaryItems = ModuleRegistry.INSTANCE.getREGISTERED_MODULES();
         Collection list = new ArrayList();

         for (Object item2 : secondaryItems) {
            ModuleBase moduleBase = (ModuleBase)item2;
            if (moduleBase.isAccessible()) {
               list.add(item2);
            }
         }

         secondaryItems = (List)list;
         secondaryItems = CollectionsKt.take(CollectionsKt.sortedWith(secondaryItems, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         ModuleBase cmpModuleBase = (ModuleBase)_cmpB1;
         Iterable cmpCategories = cmpModuleBase.getConfigManager().getCategories();
         int cmpIdx = 0;

         for (Object cmpItem : cmpCategories) {
            SettingCategory cmpSettingCategory = (SettingCategory)cmpItem;
            int cmpCount = cmpSettingCategory.getSettings().size();
            cmpIdx += cmpCount;
         }

         Comparable cmpComparable = cmpIdx;
         cmpModuleBase = (ModuleBase)_cmpA1;
         Comparable cmpComparable2 = cmpComparable;
         cmpCategories = cmpModuleBase.getConfigManager().getCategories();
         cmpIdx = 0;

         for (Object cmpItem2 : cmpCategories) {
            SettingCategory cmpSettingCategory2 = (SettingCategory)cmpItem2;
            int cmpCount2 = cmpSettingCategory2.getSettings().size();
            cmpIdx += cmpCount2;
         }

         return ComparisonsKt.compareValues(cmpComparable2, cmpIdx);
      })), 2);

         for (Object item3 : secondaryItems) {
            ModuleBase moduleBase2 = (ModuleBase)item3;
            registerPendingQueue(arrayDeque, ((kotlin.jvm.functions.Function0) () -> GuiWarmupCoordinator.resolveTargetAlt(moduleNavigationState, moduleBase2)));
         }

         registerPendingQueue(arrayDeque, ((kotlin.jvm.functions.Function0) () -> GuiWarmupCoordinator.resolveTarget(moduleNavigationState, state)));
         GuiWarmupCoordinator.StateData stateData = new GuiWarmupCoordinator.StateData(composeScene, arrayDeque);
         nestedState = stateData;
         return stateData;
      } else {
         return null;
      }
   }

   public static final Unit resolveTarget(ModuleNavigationState moduleNavigationState, MutableState state) {
      moduleNavigationState.closeModule();
      state.setValue(GuiWarmupCoordinator.Mode.SettingComponents);
      return Unit.INSTANCE;
   }

   public static final Unit resolveTargetAlt(ModuleNavigationState moduleNavigationState, ModuleBase moduleBase) {
      ModuleNavigationState.openModuleDefault(moduleNavigationState, moduleBase, null, 2, null);
      return Unit.INSTANCE;
   }

   public static final Unit resolveTargetPrimary() {
      return Unit.INSTANCE;
   }

   public static final Unit resolveTargetExtra(NavController navController, String str) {
      navController.replaceRoot(str);
      return Unit.INSTANCE;
   }

   private void processTargetSecondary() {
      ENABLED = true;
      if (nestedState != null) {
         GuiWarmupCoordinator.StateData stateData = nestedState;
         nestedState = null;
         ComposeSceneManager.closeScene(stateData.getComposeScene());
      }
   }

   public static enum Mode {
      Shell,
      SettingComponents;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   

   public static final class StateData {
      public final ComposeScene composeScene;
      public final ArrayDeque pendingQueue;
      public long timestamp;

      public final ComposeScene getComposeScene() {
         return this.composeScene;
      }

      public final ArrayDeque getPendingQueue() {
         return this.pendingQueue;
      }

      public final void setTimestamp(long timestamp2) {
         this.timestamp = timestamp2;
      }

      public StateData(ComposeScene composeScene2, ArrayDeque pendingQueue2) {
         this.composeScene = composeScene2;
         this.pendingQueue = pendingQueue2;
         this.timestamp = System.nanoTime();
      }

      public final long getTimestamp() {
         return this.timestamp;
      }
   }

   public final static class WarmupScreenComposable {
      public static final GuiWarmupCoordinator.WarmupScreenComposable INSTANCE = new GuiWarmupCoordinator.WarmupScreenComposable();
      public static Function2 composableLambda = ComposableLambdaKt.composableLambdaInstance(-762452894, false, ((kotlin.jvm.functions.Function2) (composer, number) -> GuiWarmupCoordinator.WarmupScreenComposable.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            SettingWarmupColumn.renderWarmupColumnBridge(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableLambda() {
         return composableLambda;
      }
   }

   public final static class NoOpComposeSink extends BatchRenderAccumulator {
      public final float factor = 1.0F;

      @Override
      public void submitDrawBatch(RenderPipeline renderPipeline, TextureBindingContent textureBindingContent, GpuTextureView gpuTextureView, int idx, int index, float floatVal, float floatVal2, float floatVal3, float floatVal4) {
      }

      @Override
      public void renderTextRun(ComposeBlurCommand composeBlurCommand) {
      }

      public NoOpComposeSink(QuadBatchBuffer quadBatchBuffer) {
         super(quadBatchBuffer);
      }

      @Override
      public float getScaleFactor() {
         return this.factor;
      }
   }

}
