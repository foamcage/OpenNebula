package zip.nebula.client.feature.qol.automation;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.CancellationException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.reflect.KClass;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.CoroutineScopeKt;
import kotlinx.coroutines.Job;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.routes.engine.IslandRoute;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.QolModule;
import zip.nebula.client.skyblock.npc.SkyBlockWikiNpcLookup;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathTravelModes;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.VecPathTarget;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class NpcFinderFeature implements FeatureBase {
   public static final NpcFinderFeature INSTANCE = new NpcFinderFeature();
   public static final SettingCategory npcFinderCategory = ConfigManager.getOrCreateCategoryWithDefaults(QolModule.INSTANCE.getConfigManager(), "NPC Finder", null, 2, null);
   public static final MacroTravelSettings travelMode;
   public static final long TIMEOUT_DURATION = DurationKt.toDuration(10, DurationUnit.SECONDS);
   public static Job activeJob;
   public static boolean active;

   private String resolveWikiCoordinates(SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot, List list) {
      String str;
      if (list.isEmpty()) {
         str = "The wiki has no coordinates for "
            + stateSnapshot.getText()
            + ", only its zones: "
            + KotlinStdlib.joinToString(stateSnapshot.getSecondaryItems(), null, null, null, 0, null, null, 63)
            + ".";
      } else {
         Iterable iterable = list;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            label45: {
               for (Object item : iterable) {
                  NpcFinderFeature.Entry entry = (NpcFinderFeature.Entry)item;
                  if (entry.getSecondaryEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
                     flag = true;
                     break label45;
                  }
               }

               flag = false;
            }
         }

         str = flag
            ? stateSnapshot.getText() + " is in the Rift. Go in yourself, then run this again."
            : "There's no warp to "
               + stateSnapshot.getText()
               + ", the wiki has it in "
               + KotlinStdlib.joinToString(stateSnapshot.getSecondaryItems(), null, null, null, 0, null, null, 63)
               + ".";
      }

      return str;
   }

   private boolean shouldFinderReady() {
      PathTravelModes pathTravelModes = PathfindingEngine.INSTANCE.resolveTravelModes(travelMode.createTarget());
      return pathTravelModes.isWalk() || pathTravelModes.isEtherwarp() || pathTravelModes.isAotv();
   }

   private boolean canHandleEntry(SkyBlockProfileTracker.Stage stage) {
      return stage.getAltText().length() > 0 && stage != SkyBlockProfileTracker.Stage.THE_RIFT;
   }

   public static final Unit resolveNpcFinder(SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot, String str) {
      active = false;
      NebulaChatLogger.processTextSecondary(
         "NPC Finder", "Couldn't reach " + stateSnapshot.getText() + ": " + str + ". The pathfinder only knows the parts of an island you've been to."
      );
      return Unit.INSTANCE;
   }

   public static final void updateNpcFinder(SkyBlockProfileTracker.Stage stage) {
      active = false;
      NebulaChatLogger.processTextSecondary("NPC Finder", "Couldn't warp to " + stage.getSecondaryText() + ".");
   }

   public static final void updateNpcFinder(NpcFinderFeature npcFinderFeature, SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot, List list) {
      npcFinderFeature.updateNpcFinderAlt(stateSnapshot, list);
   }

   private void updateActive(SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot, SkyBlockWikiNpcLookup.PositionState positionState) {
      if (active && !MacroLifecycleManager.INSTANCE.hasState()) {
         String text = stateSnapshot.getText();
         String text3 = BlockPos.containing(positionState.getPosition()).toShortString();
         String text2 = positionState.getText();
         String text4 = text;
         NebulaChatLogger.processText("NPC Finder", "Heading to " + text4 + " in " + text2 + " (" + text3 + "). Stop with /nebula findnpc stop.");
         Vec3 vec = (Vec3)PathGeometryHelper.INSTANCE.snapToWalkableSurface(positionState.getPosition().add(0.0, 1.0, 0.0)).component1();
         SpatialTarget vecPathTarget = new VecPathTarget(vec);
         PathTravelModes pathTravelModes = PathfindingEngine.INSTANCE.resolveTravelModes(travelMode.createTarget());
         MacroTravelSettings macroTravelSettings = travelMode;
         Vec3 vec2 = positionState.getPosition().add(0.0, 1.62, 0.0);
         long val = TIMEOUT_DURATION;
         Runnable task = () -> NpcFinderFeature.updateNpcFinderAlt(stateSnapshot);
         PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            vecPathTarget,
            pathTravelModes,
            macroTravelSettings.resolveTarget(
               new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> NpcFinderFeature.resolveNpcFinder(stateSnapshot, (java.lang.String) str)), 2.5, vec2, val, false)
            ),
            null,
            8,
            null
         );
      }
   }

   public static final CharSequence resolveText(NpcFinderFeature.Entry entry) {
      return entry.getEntry().getText() + " (" + entry.getSecondaryEntry() + ") " + entry.getEntry().getPosition();
   }

   public static final void updateEntry(SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot, NpcFinderFeature.Entry entry) {
      NebulaRuntime.processCompletionCallbackPrimary(((Runnable) () -> NpcFinderFeature.updateEntrySecondary(stateSnapshot, entry)));
   }

   public final void setNpcFinder(String str) {
      if (MacroLifecycleManager.INSTANCE.hasState()) {
         NebulaChatLogger.processTextSecondary("NPC Finder", "Can't travel while a macro is running.");
      } else if (!this.shouldFinderReady()) {
         NebulaChatLogger.processTextSecondary("NPC Finder", "You can't use any of the Travel Modes picked in the NPC Finder settings right now.");
      } else {
         this.updateActiveJob();
         NebulaChatLogger.processText("NPC Finder", "Looking up \"" + str + "\" on the wiki...");
         activeJob = CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new NpcFinderFeature.NpcFinderTask(str, null));
      }
   }

   private void updateNpcFinder(String str, List list) {
      if (list.isEmpty()) {
         NebulaChatLogger.processTextSecondary("NPC Finder", "The wiki has no NPC called \"" + str + "\".");
      } else {
         NebulaChatLogger.processText("NPC Finder", "\"" + str + "\" fits " + list.size() + " NPCs, click one:");

         for (SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot : ((Iterable<SkyBlockWikiNpcLookup.StateSnapshot>)(CollectionsKt.take(list, 8)))) {
            ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
            chatComponentBuilder.setText(" - " + stateSnapshot.getText());
            chatComponentBuilder.setColor(Color.CYAN);
            chatComponentBuilder.setClickEvent(new RunCommand("/nebula findnpc " + stateSnapshot.getText()));
            chatComponentBuilder.setHoverEvent(new ShowText(Component.literal("Go to " + stateSnapshot.getText())));
            NebulaChatLogger.processDisplayComponentPrimary(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
         }

         if (list.size() > 8) {
            NebulaChatLogger.processTextExtended("&7 ...and " + (list.size() - 8) + " more");
         }
      }
   }

   public static final void updateEntrySecondary(SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot, NpcFinderFeature.Entry entry) {
      INSTANCE.updateActive(stateSnapshot, entry.getEntry());
   }





   public static final void updateNpcFinderAlt(NpcFinderFeature npcFinderFeature, String str, List list) {
      npcFinderFeature.updateNpcFinder(str, list);
   }

   public final void updateActiveJob() {
      if (activeJob != null) {
         KotlinStdlib.cancelJob(activeJob, null, 1);
      }

      activeJob = null;
      boolean flag = active;
      active = false;
      if (flag && !MacroLifecycleManager.INSTANCE.hasState()) {
         RouteExecutor.INSTANCE.stopIfRunning();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }
   }

   private void updateNpcFinderAlt(SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot, List list) {
      if (MacroLifecycleManager.INSTANCE.hasState()) {
         NebulaChatLogger.processTextSecondary("NPC Finder", "Can't travel while a macro is running.");
      } else {
         Object player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = ((LocalPlayer) player);
            NebulaChatLogger.logText(
               "NPC Finder",
               stateSnapshot.getText()
                  + " on "
                  + SkyBlockProfileTracker.INSTANCE.getEntry()
                  + ": "
                  + KotlinStdlib.joinToString(list, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> NpcFinderFeature.resolveText((NpcFinderFeature.Entry) entry)), 31)
            );
            Iterable iterable = list;
            Collection list2 = new ArrayList();

            for (Object item : iterable) {
               NpcFinderFeature.Entry entry2 = (NpcFinderFeature.Entry)item;
               if (entry2.getSecondaryEntry() == SkyBlockProfileTracker.INSTANCE.getEntry()) {
                  list2.add(item);
               }
            }

            iterable = (List)list2;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
               player = null;
            } else {
               Object obj = it.next();
               if (!it.hasNext()) {
                  player = obj;
               } else {
                  NpcFinderFeature.Entry entry3 = (NpcFinderFeature.Entry)obj;
                  double distance = entry3.getEntry().getPosition().distanceTo(player2.position());

                  do {
                     Object item2 = it.next();
                     NpcFinderFeature.Entry entry4 = (NpcFinderFeature.Entry)item2;
                     double distance2 = entry4.getEntry().getPosition().distanceTo(player2.position());
                     if (Double.compare(distance, distance2) > 0) {
                        obj = item2;
                        distance = distance2;
                     }
                  } while (it.hasNext());

                  player = obj;
               }
            }

            Object entry5 = (player);
            if (entry5 != null) {
               active = true;
               this.updateActive(stateSnapshot, ((NpcFinderFeature.Entry) entry5).getEntry());
            } else {
               Iterable iterable2 = list;
               Iterator it2 = iterable2.iterator();

               player = null;
               while (it2.hasNext()) {
                     Object item3 = it2.next();
                     NpcFinderFeature.Entry entry6 = (NpcFinderFeature.Entry)item3;
                     SkyBlockProfileTracker.Stage secondaryEntry = entry6.getSecondaryEntry();
                     boolean matched;
                     if (secondaryEntry != null) {
                        SkyBlockProfileTracker.Stage stage = secondaryEntry;
                        matched = INSTANCE.canHandleEntry(stage);
                     } else {
                        matched = false;
                     }

                     if (!matched) {
                        continue;
                     }

                     player = item3;
                     break;
                  }

               Object entry7 = (player);
               if (entry7 != null) {
                  SkyBlockProfileTracker.Stage secondaryEntry2 = ((NpcFinderFeature.Entry) entry7).getSecondaryEntry();
                  if (secondaryEntry2 != null) {
                     SkyBlockProfileTracker.Stage stage2 = secondaryEntry2;
                     NebulaChatLogger.processText("NPC Finder", "Warping to " + stage2.getSecondaryText() + " for " + stateSnapshot.getText() + "...");
                     active = true;
                     RouteExecutor.INSTANCE
                        .processTarget(
                           new IslandRoute("NPC Finder", stage2, CollectionsKt.emptyList()),
                           new RouteExecutor.RouteExecutorSettings(true, ((Runnable) () -> NpcFinderFeature.updateEntry(stateSnapshot, ((NpcFinderFeature.Entry) entry7))), ((Runnable) () -> NpcFinderFeature.updateNpcFinder(stage2)))
                        );
                     return;
                  }
               }

               NebulaChatLogger.processTextSecondary("NPC Finder", this.resolveWikiCoordinates(stateSnapshot, list));
            }
         }
      }
   }


   public static final void updateNpcFinderAlt(SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot) {
      active = false;
      NebulaChatLogger.processTextAlternate("NPC Finder", "Arrived at " + stateSnapshot.getText() + ".");
   }

   @Override
   public SettingCategory getSettingCategory() {
      return npcFinderCategory;
   }











   static {
      FeatureBase.decoratorSettingWithDefaults(INSTANCE, "/nebula findnpc <name> looks an NPC up on the wiki and takes you to it", null, null, null, null, null, 62, null);
      FeatureBase featureBase = INSTANCE;
      SettingCategory settingCategory = INSTANCE.getSettingCategory();
      MacroTravelSettings.Mode[] modes = new MacroTravelSettings.Mode[]{MacroTravelSettings.Mode.WALK, MacroTravelSettings.Mode.AOTV, MacroTravelSettings.Mode.ETHERWARP};
      travelMode = new MacroTravelSettings(featureBase, settingCategory, SetsKt.setOf(modes));
   }


   public static final class NpcFinderTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public Object secondaryState;
      public Object altState;
      public Object fallbackState;
      public Object extraState;
      public Object auxState;
      public Object extendedState;
      public Object deferredState;
      public Object pendingState;
      public Object cachedState;
      public Object latestState;
      public int label;
      public Object receiver;
      public final String text;

      public NpcFinderTask(String text2, Continuation continuation) {
         super(2, continuation);
         this.text = text2;
      }

      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         Object item;
         label103: {
            Object ex;
            label102: {
               label115: {
                  CoroutineScope scope;
                  Collection collection;
                  Iterator it;
                  Object item2;
                  List list;
                  SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot;
                  Iterable iterable;
                  Iterable iterable2;
                  label98: {
                     scope = (CoroutineScope)this.receiver;
                     item2 = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                     String str;
                     switch (this.label) {
                        case 0:
                           ResultKt.throwOnFailure(obj);
                           CoroutineScope scope2 = scope;
                           str = this.text;

                           try {
                              item = scope2;
                              this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                              this.state = str;
                              this.secondaryState = scope2;
                              this.label = 1;
                              ex = SkyBlockWikiNpcLookup.INSTANCE.executeAsync(str, this);
                           } catch (Throwable throwable) {
                              ex = throwable;
                              break label102;
                           }

                           if (ex == item2) {
                              return item2;
                           }
                           break;
                        case 1:
                           boolean flag = false;
                           item = (CoroutineScope)this.secondaryState;
                           str = (String)this.state;

                           try {
                              ResultKt.throwOnFailure(obj);
                              ex = obj;
                              break;
                           } catch (Throwable throwable2) {
                              ex = throwable2;
                              break label102;
                           }
                        case 2:
                           boolean matched = false;
                           boolean matched2 = false;
                           boolean matched3 = false;
                           boolean matched4 = false;
                           SkyBlockWikiNpcLookup.PositionState latestState2 = (SkyBlockWikiNpcLookup.PositionState)this.latestState;
                           Collection cachedState2 = (Collection)this.cachedState;
                           SkyBlockWikiNpcLookup.PositionState pendingState2 = (SkyBlockWikiNpcLookup.PositionState)this.pendingState;
                           Object deferredState2 = this.deferredState;
                           it = (Iterator)this.extendedState;
                           collection = (Collection)this.auxState;
                           iterable2 = (Iterable)this.extraState;
                           iterable = (Iterable)this.fallbackState;
                           stateSnapshot = (SkyBlockWikiNpcLookup.StateSnapshot)this.altState;
                           list = (List)this.secondaryState;
                           item = (CoroutineScope)this.state;

                           try {
                              ResultKt.throwOnFailure(obj);
                              ex = obj;
                           } catch (Throwable throwable3) {
                              ex = throwable3;
                              break label102;
                           }

                           try {
                              Object stage = (ex);
                              cachedState2.add(new NpcFinderFeature.Entry(latestState2, ((SkyBlockProfileTracker.Stage) stage)));
                              break label98;
                           } catch (Throwable throwable4) {
                              ex = throwable4;
                              break label102;
                           }
                        case 3:
                           boolean matched5 = false;
                           boolean matched6 = false;
                           CompletableDeferred auxState2 = (CompletableDeferred)this.auxState;
                           NpcFinderFeature.NpcFinderTask extraState2 = (NpcFinderFeature.NpcFinderTask)this.extraState;
                           stateSnapshot = (SkyBlockWikiNpcLookup.StateSnapshot)this.fallbackState;
                           List altState2 = (List)this.altState;
                           list = (List)this.secondaryState;
                           item = (CoroutineScope)this.state;

                           try {
                              ResultKt.throwOnFailure(obj);
                              break label115;
                           } catch (Throwable throwable5) {
                              ex = throwable5;
                              break label102;
                           }
                        default:
                           throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                     }

                     try {
                        list = (List)ex;
                        SkyBlockWikiNpcLookup.StateSnapshot stateSnapshot2 = (SkyBlockWikiNpcLookup.StateSnapshot)CollectionsKt.singleOrNull(list);
                        if (stateSnapshot2 == null) {
                           NpcFinderFeature.updateNpcFinderAlt(NpcFinderFeature.INSTANCE, str, list);
                           return Unit.INSTANCE;
                        }

                        stateSnapshot = stateSnapshot2;
                        iterable = stateSnapshot.getItems();
                        iterable2 = iterable;
                        collection = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
                        it = iterable.iterator();
                     } catch (Throwable throwable6) {
                        ex = throwable6;
                        break label102;
                     }
                  }

                  while (true) {
                     Collection collection2;
                     SkyBlockWikiNpcLookup.PositionState positionState;
                     try {
                        if (!it.hasNext()) {
                           break;
                        }

                        Object item3 = it.next();
                        SkyBlockWikiNpcLookup.PositionState positionState2 = (SkyBlockWikiNpcLookup.PositionState)item3;
                        collection2 = collection;
                        positionState = positionState2;
                        String text2 = positionState2.getText();
                        this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                        this.state = item;
                        this.secondaryState = SpillingKt.nullOutSpilledVariable(list);
                        this.altState = stateSnapshot;
                        this.fallbackState = SpillingKt.nullOutSpilledVariable(iterable);
                        this.extraState = SpillingKt.nullOutSpilledVariable(iterable2);
                        this.auxState = collection;
                        this.extendedState = it;
                        this.deferredState = SpillingKt.nullOutSpilledVariable(item3);
                        this.pendingState = SpillingKt.nullOutSpilledVariable(positionState2);
                        this.cachedState = collection;
                        this.latestState = positionState2;
                        this.label = 2;
                        ex = SkyBlockWikiNpcLookup.INSTANCE.executeAsyncSecondary(text2, this);
                     } catch (Throwable throwable7) {
                        ex = throwable7;
                        break label102;
                     }

                     if (ex == item2) {
                        return item2;
                     }

                     try {
                        Object stage2 = (ex);
                        collection2.add(new NpcFinderFeature.Entry(positionState, ((SkyBlockProfileTracker.Stage) stage2)));
                     } catch (Throwable throwable8) {
                        ex = throwable8;
                        break label102;
                     }
                  }

                  try {
                     List list2 = (List)collection;
                     CompletableDeferred completableDeferred = KotlinReflectBridge.CompletableDeferredKt_CompletableDeferred$default(null, 1, null);
                     NebulaRuntime.processCompletionCallbackPrimary(new NpcFinderFeature.NpcFinderTask.StateSnapshot(completableDeferred, (CoroutineScope)item, stateSnapshot, list2));
                     this.receiver = SpillingKt.nullOutSpilledVariable(scope);
                     this.state = SpillingKt.nullOutSpilledVariable(item);
                     this.secondaryState = SpillingKt.nullOutSpilledVariable(list);
                     this.altState = SpillingKt.nullOutSpilledVariable(list2);
                     this.fallbackState = SpillingKt.nullOutSpilledVariable(stateSnapshot);
                     this.extraState = SpillingKt.nullOutSpilledVariable(this);
                     this.auxState = SpillingKt.nullOutSpilledVariable(completableDeferred);
                     this.extendedState = null;
                     this.deferredState = null;
                     this.pendingState = null;
                     this.cachedState = null;
                     this.latestState = null;
                     this.label = 3;
                     ex = completableDeferred.await(this);
                  } catch (Throwable throwable9) {
                     ex = throwable9;
                     break label102;
                  }

                  if (ex == item2) {
                     return item2;
                  }
               }

               try {
                  item = KotlinResultUtils.of(Unit.INSTANCE);
                  break label103;
               } catch (Throwable throwable10) {
                  ex = throwable10;
               }
            }

            Throwable ex2 = ((Throwable) ex);
            item = KotlinResultUtils.of(ResultKt.createFailure(ex2));
         }

         Throwable ex3 = KotlinResultUtils.exceptionOrNull(item);
         if (ex3 != null) {
            Throwable ex4 = ex3;
            if (!(ex4 instanceof CancellationException)) {
               NebulaChatLogger.processTextSecondary("NPC Finder", "Couldn't read the wiki: " + ex4.getMessage());
            }
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         NpcFinderFeature.NpcFinderTask npcFinderTask = new NpcFinderFeature.NpcFinderTask(this.text, continuation);
         npcFinderTask.receiver = obj;
         return npcFinderTask;
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((NpcFinderFeature.NpcFinderTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public static final class StateSnapshot implements Runnable {
         public final CompletableDeferred deferredResult;
         public final CoroutineScope coroutineScope;
         public final SkyBlockWikiNpcLookup.StateSnapshot entry;
         public final List items;

         public StateSnapshot(CompletableDeferred deferredResult2, CoroutineScope coroutineScope2, SkyBlockWikiNpcLookup.StateSnapshot entry2, List items2) {
            this.deferredResult = deferredResult2;
            this.coroutineScope = coroutineScope2;
            this.entry = entry2;
            this.items = items2;
         }

         @Override
         public final void run() {
            CompletableDeferred deferredResult2 = this.deferredResult;
            if (CoroutineScopeKt.isActive(this.coroutineScope)) {
               NpcFinderFeature.updateNpcFinder(NpcFinderFeature.INSTANCE, this.entry, this.items);
            }

            deferredResult2.complete(Unit.INSTANCE);
         }
      }
   }

   public static final class Entry {
      public final SkyBlockWikiNpcLookup.PositionState entry;
      public final SkyBlockProfileTracker.Stage secondaryEntry;

      public final SkyBlockProfileTracker.Stage getSecondaryEntry() {
         return this.secondaryEntry;
      }

      public final SkyBlockWikiNpcLookup.PositionState getEntry() {
         return this.entry;
      }

      public Entry(SkyBlockWikiNpcLookup.PositionState entry2, SkyBlockProfileTracker.Stage secondaryEntry2) {
         this.entry = entry2;
         this.secondaryEntry = secondaryEntry2;
      }
   }
}
