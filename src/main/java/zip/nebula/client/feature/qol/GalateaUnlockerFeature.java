package zip.nebula.client.feature.qol;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.reflect.KClass;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import kotlinx.coroutines.YieldKt;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import zip.nebula.client.NebulaClient;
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
import zip.nebula.client.core.BehaviorTaskNode;
import zip.nebula.client.core.BehaviorTreeBlackboard;
import zip.nebula.client.core.BehaviorTreeBuilder;
import zip.nebula.client.core.BehaviorTreeStatus;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.foraging.AbstractTreeChopper;
import zip.nebula.client.feature.foraging.BehaviorTreeConditionDsl;
import zip.nebula.client.feature.foraging.BehaviorTreeSelectorBuilder;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.RouteActionBinder;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.ForagingModule;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.npc.SimpleNpcTarget;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.ClientCoroutineScope;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.qol.misc.BehaviorTreeQuestActions;
import zip.nebula.client.feature.qol.misc.BehaviorTreeSequenceBuilder;
import zip.nebula.client.feature.qol.misc.BehaviorTreeWarpActions;
import zip.nebula.client.feature.qol.misc.ForagingTutorialRunner;
import zip.nebula.client.feature.qol.misc.PhysicalTree;
public final class GalateaUnlockerFeature extends MacroBase implements FeatureBase {
   public static final GalateaUnlockerFeature INSTANCE = new GalateaUnlockerFeature();
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting toggleGalateaUnlockerSetting;
   public static final IslandRoute islandRoute = new IslandRoute("Galatea Unlocker Travel", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.emptyList());
   public static final AreaRequirement entry;
   public static final BehaviorTreeBlackboard ypakoc = new BehaviorTreeBlackboard();
   public static Job activeJob;
   public static final LogicalTree logicalTree;

   private void updateLogicalTree() {
      PhysicalTree physicalTree = logicalTree.resolvePhysicalTree(ypakoc);
      NebulaChatLogger.processText(this.getMacroName(), "Starting Galatea Unlocker...");
      activeJob = CoroutineUtils.launch(ClientCoroutineScope.getCLIENT_SCOPE(), new GalateaUnlockerFeature.SuccessfullyUnlockedTask(physicalTree, null));
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return entry;
   }

   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }



   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfcfa50} ({@code Java_zip_nebula_client_llIllllIIlIllIllIIIIIllIIIIllIlllIIllllllIllllIIlIlIlIlIlIlIIIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIllllIIlIllIllIIIIIllIIIIllIlllIIllllllIllllIIlIlIlIlIlIlIIIlI}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleGalateaUnlockerSetting;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfcfa50} ({@code Java_zip_nebula_client_llIllllIIlIllIllIIIIIllIIIIllIlllIIllllllIllllIIlIlIlIlIlIlIIIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/llIllllIIlIllIllIIIIIllIIIIllIlllIIllllllIllllIIlIlIlIlIlIlIIIlI}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   @Override
   public NamedSettingOption getTargetLocation() {
      return this.getIslandRoute();
   }


   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }


   public static final boolean shouldUnlockerReady() {
      return !NebulaClient.INSTANCE.isDevUser();
   }










   public GalateaUnlockerFeature() {
      super("Galatea Unlocker", ForagingModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      Key keyFromCode = InputController.INSTANCE.getKeyFromCode(-1);
      toggleGalateaUnlockerSetting = FeatureBase.keybindSettingWithDefaults(
         INSTANCE, keyFromCode, "Toggle Galatea Unlocker", null, ((kotlin.jvm.functions.Function1) boolVal -> GalateaUnlockerFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())), ((kotlin.jvm.functions.Function0) GalateaUnlockerFeature::shouldUnlockerReady), null, 36, null
      );
      AreaRequirement.Companion COMPANION2 = AreaRequirement.COMPANION;
      SkyBlockProfileTracker.Stage[] stages = new SkyBlockProfileTracker.Stage[]{SkyBlockProfileTracker.Stage.HUB, SkyBlockProfileTracker.Stage.THE_PARK};
      entry = COMPANION2.anyOf(stages);
      BehaviorTreeSequenceBuilder behaviorTreeSequenceBuilder = new BehaviorTreeSequenceBuilder();
      BehaviorTreeBuilder behaviorTreeBuilder = behaviorTreeSequenceBuilder;
      BehaviorTreeSelectorBuilder behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeBuilder behaviorTreeBuilder2 = behaviorTreeSelectorBuilder;
      SkyBlockProfileTracker.Stage[] stages2 = new SkyBlockProfileTracker.Stage[]{SkyBlockProfileTracker.Stage.HUB, SkyBlockProfileTracker.Stage.THE_PARK};
      BehaviorTreeWarpActions.updateEntryExtra(behaviorTreeBuilder2, stages2);
      BehaviorTreeWarpActions.applyWithDefaults(behaviorTreeSelectorBuilder, SkyBlockProfileTracker.Stage.HUB, 0L, 0L, 6, null);
      behaviorTreeBuilder.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      BehaviorTreeQuestActions.applyWithDefaults(behaviorTreeSequenceBuilder, 0L, 1, null);
      behaviorTreeBuilder = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      GalateaUnlockerFeature.MenuClickActionBuilder.applyWithDefaults(behaviorTreeSelectorBuilder, "Claim Reward", 22, null, true, 0L, 0L, 52, null);
      BehaviorTreeConditionDsl.addCondition(behaviorTreeSelectorBuilder, new GalateaUnlockerFeature.AsyncTask(null));
      behaviorTreeBuilder.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "Foraging Tutorial", 3);
      ForagingTutorialRunner.INSTANCE.setEntry(behaviorTreeSelectorBuilder);
      behaviorTreeBuilder.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "Into the Woods", 6);
      ForagingTutorialRunner.INSTANCE.setEntryExtended(behaviorTreeSelectorBuilder);
      behaviorTreeBuilder.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "A Helping Hand", 4);
      ForagingTutorialRunner.INSTANCE.setEntryAlt(behaviorTreeSelectorBuilder);
      behaviorTreeBuilder.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "The Campfire Cult", 7);
      ForagingTutorialRunner.INSTANCE.setEntryExtra(behaviorTreeSelectorBuilder);
      behaviorTreeBuilder.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "The Rebuild", 5);
      ForagingTutorialRunner.INSTANCE.setEntrySecondary(behaviorTreeSelectorBuilder);
      behaviorTreeBuilder.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      ForagingTutorialRunner.INSTANCE.setEntryAuxiliary(behaviorTreeSequenceBuilder);
      logicalTree = GalateaUnlockerFeature.TreeFactory.resolveLogicalTree(behaviorTreeSequenceBuilder.getBehaviorSequence());
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfcfa50}
    * JNI Export: {@code Java_zip_nebula_client_llIllllIIlIllIllIIIIIllIIIIllIlllIIllllllIllllIIlIlIlIlIlIlIIIlI__00024obliqa}
    * Original Class: {@code zip/nebula/client/llIllllIIlIllIllIIIIIllIIIIllIlllIIllllllIllllIIlIlIlIlIlIlIIIlI}
    */
   private static native void $obliqa();

   public IslandRoute getIslandRoute() {
      return islandRoute;
   }


   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;

      public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
         return ((GalateaUnlockerFeature.AsyncTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               return Boolean.valueOf(true);
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((BehaviorTreeBlackboard)obj, (Continuation)obj2);
      }

      public AsyncTask(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new GalateaUnlockerFeature.AsyncTask(continuation);
      }
   }

   public static final class SuccessfullyUnlockedTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final PhysicalTree physicalTree;

      public SuccessfullyUnlockedTask(PhysicalTree physicalTree2, Continuation continuation) {
         super(2, continuation);
         this.physicalTree = physicalTree2;
      }

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         label62: {
            Object item;
            item = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            label60:
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  break;
               case 1:
                  ResultKt.throwOnFailure(obj);
                  switch (((BehaviorTreeStatus)obj)) {
                     case SUCCESS:
                        break label62;
                     case FAILURE:
                        Continuation continuation = this;
                        this.label = 2;
                        if (YieldKt.yield(continuation) == item) {
                           return item;
                        }
                        break label60;
                     case RUNNING:
                        Continuation continuation2 = this;
                        this.label = 3;
                        if (YieldKt.yield(continuation2) == item) {
                           return item;
                        }
                        break label60;
                     default:
                        throw new NoWhenBranchMatchedException();
                  }
               case 2:
                  ResultKt.throwOnFailure(obj);
                  break;
               case 3:
                  ResultKt.throwOnFailure(obj);
                  break;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            label58:
            while (true) {
               PhysicalTree physicalTree2 = this.physicalTree;
               Continuation continuation3 = this;
               this.label = 1;
               Object item2 = physicalTree2.executeAsync(continuation3);
               if (item2 == item) {
                  return item;
               }

               switch (((BehaviorTreeStatus)item2)) {
                  case SUCCESS:
                     break label58;
                  case FAILURE:
                     item2 = this;
                     this.label = 2;
                     if (YieldKt.yield((Continuation)item2) == item) {
                        return item;
                     }
                     break;
                  case RUNNING:
                     item2 = this;
                     this.label = 3;
                     if (YieldKt.yield((Continuation)item2) == item) {
                        return item;
                     }
                     break;
                  default:
                     throw new NoWhenBranchMatchedException();
               }
            }
         }

         NebulaChatLogger.processText(GalateaUnlockerFeature.INSTANCE.getMacroName(), "Successfully unlocked Galatea!");
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(GalateaUnlockerFeature.INSTANCE, MacroLifecycleManager.Mode.AUTOMATION);
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new GalateaUnlockerFeature.SuccessfullyUnlockedTask(this.physicalTree, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((GalateaUnlockerFeature.SuccessfullyUnlockedTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      
   }

   public final static class TreeFactory {
      public static final LogicalTree resolveLogicalTree(BehaviorTaskNode behaviorTaskNode) {
         return new LogicalTree(behaviorTaskNode);
      }
   }

   public final static class MenuClickActionBuilder {
      public static final void updateEntry(
         BehaviorTreeBuilder behaviorTreeBuilder, String str, MenuSlotSelector menuSlotSelector, ContainerInput containerInput, boolean flag, long longVal, long longVal2
      ) {
         RouteActionBinder.bindAction(behaviorTreeBuilder, new GalateaUnlockerFeature.MenuClickActionBuilder.AsyncTask(str, menuSlotSelector, longVal, containerInput, flag, longVal2, null));
      }

      public static void applyWithDefaults(
         BehaviorTreeBuilder behaviorTreeBuilder, String str, int idx, ContainerInput containerInput, boolean flag, long longVal, long longVal2, int index, Object obj
      ) {
         if ((index & 4) != 0) {
            containerInput = ContainerInput.PICKUP;
         }

         if ((index & 8) != 0) {
            flag = false;
         }

         if ((index & 16) != 0) {
            longVal = DurationKt.toDuration(100, DurationUnit.MILLISECONDS);
         }

         if ((index & 32) != 0) {
            longVal2 = DurationKt.toDuration(200, DurationUnit.MILLISECONDS);
         }

         updateEntryAlt(behaviorTreeBuilder, str, idx, containerInput, flag, longVal, longVal2);
      }

      public static final void updateEntryAlt(BehaviorTreeBuilder behaviorTreeBuilder, String str, int idx, ContainerInput containerInput, boolean flag, long longVal, long longVal2) {
         updateEntry(behaviorTreeBuilder, str, new MenuSlotSelector.ByIndex(idx), containerInput, flag, longVal, longVal2);
      }

      public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public Object state;
         public Object secondaryState;
         public Object altState;
         public int count;
         public int label;
         public final String text;
         public final MenuSlotSelector menuSlotSelector;
         public final long timestamp;
         public final ContainerInput containerInput;
         public final boolean enabled;
         public final long secondaryTimestamp;

         public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
            return ((GalateaUnlockerFeature.MenuClickActionBuilder.AsyncTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            label47: {
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               Screen screen;
               AbstractContainerMenu abstractContainerMenu;
               String str;
               int idx;
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     screen = MinecraftAccessor.getInstance().gui.screen();
                     if (!(screen instanceof ContainerScreen)) {
                        return BehaviorTreeStatus.FAILURE;
                     }

                     abstractContainerMenu = MinecraftAccessor.getPlayer().containerMenu;
                     str = StringsKt.trim(NebulaRuntime.parseTextSecondary(((ContainerScreen)screen).getTitle().getString())).toString();
                     if (!Objects.equals(str, this.text)) {
                        return BehaviorTreeStatus.FAILURE;
                     }

                     Integer intVal = this.menuSlotSelector.resolveSlotIndex(abstractContainerMenu);
                     if (intVal == null) {
                        return BehaviorTreeStatus.FAILURE;
                     }

                     idx = intVal;
                     PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                     long timestamp2 = this.timestamp;
                     Continuation continuation = this;
                     this.state = SpillingKt.nullOutSpilledVariable(screen);
                     this.secondaryState = abstractContainerMenu;
                     this.altState = SpillingKt.nullOutSpilledVariable(str);
                     this.count = idx;
                     this.label = 1;
                     if (KotlinStdlib.delayDuration(timestamp2, continuation) == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     idx = this.count;
                     str = (String)this.altState;
                     abstractContainerMenu = (AbstractContainerMenu)this.secondaryState;
                     screen = (Screen)this.state;
                     ResultKt.throwOnFailure(obj);
                     break;
                  case 2:
                     idx = this.count;
                     str = (String)this.altState;
                     abstractContainerMenu = (AbstractContainerMenu)this.secondaryState;
                     screen = (Screen)this.state;
                     ResultKt.throwOnFailure(obj);
                     break label47;
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               MinecraftAccessor.getInstance().gameMode.handleContainerInput(abstractContainerMenu.containerId, idx, 0, this.containerInput, MinecraftAccessor.getPlayer());
               if (this.enabled) {
                  return BehaviorTreeStatus.SUCCESS;
               }

               long secondaryTimestamp2 = this.secondaryTimestamp;
               Continuation continuation2 = this;
               this.state = SpillingKt.nullOutSpilledVariable(screen);
               this.secondaryState = SpillingKt.nullOutSpilledVariable(abstractContainerMenu);
               this.altState = SpillingKt.nullOutSpilledVariable(str);
               this.count = idx;
               this.label = 2;
               if (KotlinStdlib.delayDuration(secondaryTimestamp2, continuation2) == coroutineSuspended) {
                  return coroutineSuspended;
               }
            }

            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            return BehaviorTreeStatus.SUCCESS;
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((BehaviorTreeBlackboard)obj, (Continuation)obj2);
         }

         public AsyncTask(String text2, MenuSlotSelector menuSlotSelector2, long timestamp2, ContainerInput containerInput2, boolean enabled2, long secondaryTimestamp2, Continuation continuation) {
            super(2, continuation);
            this.text = text2;
            this.menuSlotSelector = menuSlotSelector2;
            this.timestamp = timestamp2;
            this.containerInput = containerInput2;
            this.enabled = enabled2;
            this.secondaryTimestamp = secondaryTimestamp2;
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new GalateaUnlockerFeature.MenuClickActionBuilder.AsyncTask(this.text, this.menuSlotSelector, this.timestamp, this.containerInput, this.enabled, this.secondaryTimestamp, continuation);
         }
      }
   }

    public static final class LogicalTree {
       public final BehaviorTaskNode rootNode;
       public static final int count = BehaviorTaskNode.COMPOSE_STABILITY;

       public final PhysicalTree resolvePhysicalTree(BehaviorTreeBlackboard behaviorTreeBlackboard) {
          return new PhysicalTree(this.rootNode.createExecutor(behaviorTreeBlackboard));
       }

       public LogicalTree(BehaviorTaskNode rootNode2) {
          this.rootNode = rootNode2;
       }

       @Override
       public boolean equals(Object other) {
          if (this == other) {
             return true;
          } else if (!(other instanceof LogicalTree)) {
             return false;
          } else {
             LogicalTree logicalTree = (LogicalTree)other;
             return Objects.equals(this.rootNode, logicalTree.rootNode);
          }
       }

       @Override
       public String toString() {
          return "LogicalTree(rootNode=" + this.rootNode + ")";
       }

       @Override
       public int hashCode() {
          return this.rootNode.hashCode();
       }
    }

    public static interface MenuSlotSelector {
       Integer resolveSlotIndex(AbstractContainerMenu abstractContainerMenu);

       public static final class ByIndex implements MenuSlotSelector {
          public final int index;

          public ByIndex(int index2) {
             this.index = index2;
          }

          @Override
          public boolean equals(Object other) {
             if (this == other) {
                return true;
             } else if (!(other instanceof MenuSlotSelector.ByIndex)) {
                return false;
             } else {
                MenuSlotSelector.ByIndex byIndex = (MenuSlotSelector.ByIndex)other;
                return this.index == byIndex.index;
             }
          }

          @Override
          public String toString() {
             return "ByIndex(index=" + this.index + ")";
          }

          @Override
          public int hashCode() {
             return Integer.hashCode(this.index);
          }

          @Override
          public Integer resolveSlotIndex(AbstractContainerMenu abstractContainerMenu) {
             return this.index;
          }
       }
    }
}
