package zip.nebula.client.feature.farming;

import androidx.compose.runtime.internal.StabilityInferred;
import dev.obliqa.ObliqaBootstrapGuard;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSellSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSeller;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.misc.general.AutoSellSource;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.PersonalCompactorManager;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.InteractionSpotFinder;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.feature.farming.macro.FarmingToolCatalog;
import zip.nebula.client.feature.farming.visitor.VisitorOfferState;
import zip.nebula.client.feature.farming.visitor.VisitorRewardModel;
public final class VisitorServiceTask extends SubTaskBase {
   public static final VisitorServiceTask INSTANCE = new VisitorServiceTask();
   public static final List items;
   public static VisitorServiceTask.VisitorSettings visitorSettings;
   public static VisitorServiceTask.Status currentStatus = VisitorServiceTask.Status.NONE;
   public static CooldownTimer context = new CooldownTimer(DurationKt.toDuration(450, DurationUnit.MILLISECONDS));
   public static VisitorRewardModel visitorRewardModel;
   public static VisitorRewardModel.Item contextPrimary;
   public static boolean ENABLED;
   public static final CooldownTimer contextSecondary = new CooldownTimer(DurationKt.toDuration(450, DurationUnit.MILLISECONDS));
   public static boolean enabled;
   public static boolean ENABLED_PRIMARY;
   public static final CooldownTimer contextFallback = new CooldownTimer(DurationKt.toDuration(5, DurationUnit.MINUTES));

   @Override
   public void stopTask() {
      if (this.isRunning()) {
         this.setRunning(false);
         visitorSettings = null;
         this.applyStatus(VisitorServiceTask.Status.NONE);
         visitorRewardModel = null;
         contextPrimary = null;
         ENABLED = false;
         enabled = false;
         ENABLED_PRIMARY = false;
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         RotationController.INSTANCE.stopTask();
         MovementController.OverrideClientInput.INSTANCE.releaseNonSneakOverrides();
         super.stopTask();
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa9e40} ({@code Java_zip_nebula_client_IllIllIIIIIIIIIlIllllIlllIIIIlllllIlIIIllIIlIllIIlIlIIIlIIlllIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIllIIIIIIIIIlIllllIlllIIIIlllllIlIIIllIIlIllIIlIlIIIlIIlllIIl}
    * @jniSymbol {@code IllIlIlIllllIIllllllIIllIIIIIlIIIlIlIIlIlllllllllllIIlIIIlIlIlII}
    */
   @Override
   public native void startTask(Object obj, Object obj2);

   @Override
   public List getActiveListeners() {
      return items;
   }

   public static final Unit onBazaarFailureReason(BazaarFailureReason bazaarFailureReason) {
      INSTANCE.applyStatus(INSTANCE.getStatusPrimary());
      return Unit.INSTANCE;
   }

   private void updateState() {
      if (contextPrimary == null) {
         BazaarAutomationManager.INSTANCE.stopTask();
         if (visitorRewardModel.isReady()) {
            if (MinecraftAccessor.getInstance().gui.screen() != null) {
               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            }

            this.applyStatus(VisitorServiceTask.Status.ACCEPT_VISITOR);
            context.reset();
            return;
         }

         contextPrimary = visitorRewardModel.getItem();
         if (contextPrimary == null) {
            this.applyStatus(VisitorServiceTask.Status.IGNORE_VISITOR);
            NebulaChatLogger.processText(
               VisitorsMacroFeature.INSTANCE.getMacroName(), "Not enough items to serve " + visitorRewardModel.getName() + ", ignoring."
            );
            return;
         }
      }

      if (!BazaarAutomationManager.INSTANCE.isRunning()) {
         BazaarAutomationManager.INSTANCE
            .startOrUpdate(
               new BazaarTarget(contextPrimary.getName(), BazaarOrderSide.BUY, contextPrimary.getAmount()),
               new BazaarSettings(contextPrimary.getPrice(), ((Runnable) VisitorServiceTask::handleSuccessfullyBought), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> VisitorServiceTask.onBazaarFailureReasonPrimary((BazaarFailureReason) bazaarFailureReason)))
            );
      }
   }

   private void updateStatePrimary() {
      if (!ENABLED_PRIMARY) {
         if (Double.isInfinite(visitorRewardModel.getDistanceAlt()) && !visitorRewardModel.isReady()) {
            NebulaChatLogger.processTextSecondary(VisitorsMacroFeature.INSTANCE.getMacroName(), "Can't find items in bazaar for " + visitorRewardModel.getName());
            this.applyStatus(VisitorServiceTask.Status.REFUSE_VISITOR);
         } else {
            this.applyStatus(switch (VisitorServiceTask.VisitorProfitEvaluator.INSTANCE.computeAcceptOption(visitorRewardModel)) {
               case ACCEPT -> {
                  if (visitorRewardModel.isReady()) {
                     yield VisitorServiceTask.Status.ACCEPT_VISITOR;
                  } else {
                     SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                     yield VisitorServiceTask.Status.BUY_ITEMS;
                  }
               }
               case REFUSE -> VisitorServiceTask.Status.REFUSE_VISITOR;
               case IGNORE -> VisitorServiceTask.Status.IGNORE_VISITOR;
               default -> throw new NoWhenBranchMatchedException();
            });
         }
      }
   }

   private boolean isReady() {
      Object obj = null;
      if (MinecraftAccessor.getInstance().gui.screen() instanceof ContainerScreen) {
         ContainerScreen containerScreen = (ContainerScreen)MinecraftAccessor.getInstance().gui.screen();
         if (Objects.equals(NebulaRuntime.parseTextSecondary(containerScreen.getTitle().getString()), NebulaRuntime.parseTextSecondary(visitorRewardModel.getName()))) {
            return true;
         } else {
            NebulaChatLogger.logText(
               VisitorsMacroFeature.INSTANCE.getMacroName(),
               "Closing unexpected container while opening " + visitorRewardModel.getName() + ": " + NebulaRuntime.parseTextSecondary(containerScreen.getTitle().getString())
            );
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            return false;
         }
      } else {
         if (MinecraftAccessor.getPlayer().getAbilities().flying) {
            MinecraftAccessor.getPlayer().getAbilities().flying = false;
            MinecraftAccessor.getPlayer().onUpdateAbilities();
         }

         FarmingToolCatalog.INSTANCE.isFarmingTool();
         LivingEntity entity2 = visitorRewardModel.getEntity();
         if (entity2 == null) {
            return false;
         } else {
            LivingEntity livingEntity = entity2;
            EntityHitResult entityHitResult = RaycastUtil.INSTANCE
               .raycastEntityByRotation(
                  MinecraftAccessor.getPlayer().getEyePosition(),
                  Rotation.COMPANION.getRotationSecondary(),
                  4.0,
                  ((java.util.function.Predicate) entity -> VisitorServiceTask.matchesEntity(livingEntity, (Entity) entity))
               );
            double distance = MinecraftAccessor.getPlayer().getEyePosition().distanceTo(livingEntity.getEyePosition());
            if (distance > 3.0) {
               if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                  String macroName = VisitorsMacroFeature.INSTANCE.getMacroName();
                  String name = visitorRewardModel.getName();
                  String str = NebulaRuntime.formatTextAlt(MinecraftAccessor.getPlayer().distanceTo(livingEntity));
                  String text = NebulaRuntime.formatText(distance);
                  String text2 = NebulaRuntime.resolveTextEntry(MinecraftAccessor.getPlayer().position());
                  String text3 = NebulaRuntime.resolveTextEntry(livingEntity.position());
                  String text4 = text2;
                  String text5 = text;
                  String text6 = str;
                  String text7 = name;
                  NebulaChatLogger.logText(
                     macroName, "Walking to " + text7 + ": centerDistance=" + text6 + ", eyeDistance=" + text5 + ", player=" + text4 + ", target=" + text3
                  );
               }

               if (!this.canHandleEntity(livingEntity)) {
                  NebulaChatLogger.logText(
                     VisitorsMacroFeature.INSTANCE.getMacroName(), "Path executor failed to start for " + visitorRewardModel.getName()
                  );
               }

               return false;
            } else {
               boolean flag = (double)MinecraftAccessor.getPlayer().distanceTo(livingEntity) < 1.3;
               if (PathfindingEngine.INSTANCE.hasPathfindingEngine() && !flag) {
                  String macroName2 = VisitorsMacroFeature.INSTANCE.getMacroName();
                  String name2 = visitorRewardModel.getName();
                  String text8 = NebulaRuntime.formatTextAlt(MinecraftAccessor.getPlayer().distanceTo(livingEntity));
                  String text9 = NebulaRuntime.formatText(distance);
                  String text10 = text8;
                  String text11 = name2;
                  NebulaChatLogger.logText(
                     macroName2, "Visitor is within reach, stopping path: visitor=" + text11 + ", centerDistance=" + text10 + ", eyeDistance=" + text9
                  );
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               }

               if (!flag || !PathfindingEngine.INSTANCE.hasPathfindingEngine() && !this.canHandleEntityPrimary(livingEntity)) {
                  Rotation rotation = Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity.getEyePosition(), null, 2, null);
                  if (RotationController.INSTANCE.isRunning()) {
                     return false;
                  } else if (!(Rotation.COMPANION.getRotationSecondary().computeDistance(rotation) > 10.0F)
                     && Objects.equals(entityHitResult != null ? entityHitResult.getEntity() : null, livingEntity)) {
                     this.applyEntity(livingEntity);
                     return false;
                  } else {
                     String text12;
                     String text13;
                     Integer intVal;
                     label102: {
                        obj = VisitorsMacroFeature.INSTANCE.getMacroName();
                        text12 = visitorRewardModel.getName();
                        text13 = NebulaRuntime.formatTextAlt(Rotation.COMPANION.getRotationSecondary().computeDistance(rotation));
                        if (entityHitResult != null) {
                           Entity entity3 = entityHitResult.getEntity();
                           if (entity3 != null) {
                              intVal = entity3.getId();
                              break label102;
                           }
                        }

                        intVal = null;
                     }

                     Integer intVal2;
                     label96: {
                        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                        if (hitResult instanceof EntityHitResult) {
                           Entity entity4 = (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity();
                           if (entity4 != null) {
                              intVal2 = entity4.getId();
                              break label96;
                           }
                        }

                        intVal2 = null;
                     }

                     String text14 = NebulaRuntime.formatText(distance);
                     Integer intVal3 = intVal2;
                     Integer intVal4 = intVal;
                     String text15 = text13;
                     String text16 = text12;
                     NebulaChatLogger.logText(
                        ((java.lang.String)(obj)),
                        "Rotating to "
                           + text16
                           + ": rotationError="
                           + text15
                           + ", raytraceTarget="
                           + intVal4
                           + ", clientTarget="
                           + intVal3
                           + ", eyeDistance="
                           + text14
                     );
                     RotationController.invokeWithDefaults(
                        RotationController.INSTANCE,
                        new EntityAim(livingEntity, 0.85, 4.0),
                        new AimSettings(0.5, true, false, null, null, ((Runnable) () -> VisitorServiceTask.processEntity(livingEntity)), 24, null),
                        false,
                        4,
                        null
                     );
                     return false;
                  }
               } else {
                  return false;
               }
            }
         }
      }
   }

   private Set getItemSet() {
      Set set = SetsKt.createSetBuilder();
      if (VisitorsMacroFeature.INSTANCE.getSellInventory()) {
         set.add(AutoSellSource.INVENTORY);
      }

      if (VisitorsMacroFeature.INSTANCE.getSellSacks()) {
         set.add(AutoSellSource.SACKS);
      }

      return SetsKt.build(set);
   }

   private boolean isReadyPrimary() {
      return visitorSettings.isSellItemsFirst() && !ENABLED && !PersonalCompactorManager.INSTANCE.resolveItems(true).isEmpty();
   }

   private void updateStateSecondary() {
      if (!ENABLED_PRIMARY) {
         ENABLED_PRIMARY = true;
         CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new VisitorServiceTask.PriceFetchTask(null));
         this.applyStatus(VisitorServiceTask.Status.WAIT_FOR_PRICES);
      }
   }

   public static void processVisitorServiceTask(VisitorServiceTask visitorServiceTask, String str, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = "Completed serving all visitors";
      }

      visitorServiceTask.applyLabel(str);
   }

   public static final void setENABLED_PRIMARY(boolean flag) {
      ENABLED_PRIMARY = flag;
   }

   public static final void handleSuccessfullyBought() {
      NebulaChatLogger.processText(VisitorsMacroFeature.INSTANCE.getMacroName(), "Successfully bought " + contextPrimary.getName());
      contextPrimary = null;
      INSTANCE.applyStatus(VisitorServiceTask.Status.BUY_ITEMS);
      context.reset();
   }

   public final VisitorRewardModel getVisitorRewardModel() {
      return visitorRewardModel;
   }

   private void applyLabel(String str) {
      NebulaChatLogger.processTextAlternate(VisitorsMacroFeature.INSTANCE.getMacroName(), str);
      if (visitorSettings != null) {
         Function0 callback = visitorSettings.getCallback();
         if (callback != null) {
            callback.invoke();
         }
      }

      this.stopTask();
   }

   public static final Unit onBazaarFailureReasonPrimary(BazaarFailureReason bazaarFailureReason) {
      NebulaChatLogger.processTextSecondary(
         VisitorsMacroFeature.INSTANCE.getMacroName(), "Failed to buy " + contextPrimary.getName() + ": " + NebulaRuntime.resolveTextAlt(bazaarFailureReason.name())
      );
      if (bazaarFailureReason == BazaarFailureReason.INSUFFICIENT_COINS) {
         contextPrimary = null;
         INSTANCE.applyStatus(VisitorServiceTask.Status.IGNORE_VISITOR);
      } else {
         INSTANCE.applyStatus(ENABLED ? VisitorServiceTask.Status.ENABLE_COMPACTORS : VisitorServiceTask.Status.COMPLETE);
      }

      return Unit.INSTANCE;
   }

   public static final VisitorServiceTask.Status getStatus() {
      return VisitorServiceTask.Status.OPEN_VISITOR;
   }

   public static final void processVisitorServiceTask(VisitorServiceTask visitorServiceTask, String str) {
      visitorServiceTask.applyLabelPrimary(str);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      SubTaskBase[] subTaskBases = new SubTaskBase[]{BazaarAutomationManager.INSTANCE, BazaarInstantSeller.INSTANCE, PersonalCompactorManager.INSTANCE};
      items = CollectionsKt.listOf(subTaskBases);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfa9e40}
    * JNI Export: {@code Java_zip_nebula_client_IllIllIIIIIIIIIlIllllIlllIIIIlllllIlIIIllIIlIllIIlIlIIIlIIlllIIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/IllIllIIIIIIIIIlIllllIlllIIIIlllllIlIIIllIIlIllIIlIlIIIlIIlllIIl}
    */
   private static native void $obliqa();

   private void updateStateFallback() {
      if (this.isReady()) {
         Screen screen = MinecraftAccessor.getInstance().gui.screen();
         if (screen instanceof ContainerScreen) {
            ContainerScreen containerScreen = (screen instanceof ContainerScreen ? (ContainerScreen)screen : null);
            Slot slot = ((ChestMenu)containerScreen.getMenu()).getSlot(29);
            if (slot.hasItem()) {
               VisitorMenuParser.INSTANCE.setVisitorRewardModel(visitorRewardModel);
               SkyBlockMenuHelper.INSTANCE.updateCountAlt(29, ClickAction.PRIMARY, ContainerInput.PICKUP);
               visitorRewardModel.setNEWItemEnum(VisitorOfferState.ACCEPTED);
               visitorRewardModel = null;
               context.reset();
               this.applyStatus(VisitorServiceTask.Status.OPEN_VISITOR);
            }
         }
      }
   }

   public static final boolean matchesEntity(LivingEntity livingEntity, Entity entity) {
      return Objects.equals(entity.asLivingEntity(), livingEntity);
   }

   private void updateStateExtra() {
      if (MinecraftAccessor.getInstance().gui.screen() != null) {
         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         context.reset();
      } else {
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            MacroStatsTracker sessionStats = activeMacro.getSessionStats();
            if (sessionStats != null) {
               MacroStatsTracker.NamedEntry text = sessionStats.getText("Visitors Ignored");
               if (text != null) {
                  text.applyDistance(1.0);
               }
            }
         }

         visitorRewardModel.setNEWItemEnum(VisitorOfferState.IGNORED);
         visitorRewardModel = null;
         context.reset();
         this.applyStatus(VisitorServiceTask.Status.OPEN_VISITOR);
      }
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      boolean flag = false;
      if (this.isRunning() && CooldownTimer.hasElapsedWithDefaults(context, false, 1, null)) {
         if (CooldownTimer.hasElapsedWithDefaults(contextFallback, false, 1, null)) {
            NebulaChatLogger.processTextSecondary(VisitorsMacroFeature.INSTANCE.getMacroName(), "Execution timeout exceeded (5 minutes), disabling macro");
            this.stopTask();
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro != null) {
               MacroBase macroBase = activeMacro;
               MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.ERROR);
            }
         } else if (!SkyBlockProfileTracker.INSTANCE.isSecondaryActive()) {
            this.applyLabelPrimary("Not on Skyblock");
         } else if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.GARDEN) {
            this.applyLabelPrimary("Not in Garden");
         } else if (!VisitorMenuParser.INSTANCE.isEnabled()) {
            this.applyLabelPrimary("Unable to parse all visitors, tablist is cut off!");
         } else if (!SkyBlockProfileTracker.INSTANCE.isExtendedActive()) {
            this.applyLabelPrimary("Cookie buff is not active");
         } else {
            if (currentStatus != VisitorServiceTask.Status.NONE && currentStatus != VisitorServiceTask.Status.ENABLE_COMPACTORS) {
               Iterable values = VisitorMenuParser.INSTANCE.getLookupMap().values();
               boolean matched;
               if (values instanceof Collection && ((Collection)values).isEmpty()) {
                  matched = true;
               } else {
                  Iterator it = values.iterator();

                  matched = true;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     VisitorRewardModel visitorRewardModel2 = (VisitorRewardModel)obj;
                     if (visitorRewardModel2.getNEWItemEnum() == VisitorOfferState.NEW || visitorRewardModel2.getNEWItemEnum() == VisitorOfferState.HAS_ITEMS) {
                        matched = false;
                        break;
                     }
                  }
               }

               if (matched) {
                  if (!ENABLED) {
                     this.applyLabel("No visitors to serve");
                     return;
                  }

                  this.applyStatus(VisitorServiceTask.Status.ENABLE_COMPACTORS);
               }
            }

            switch (currentStatus) {
               case NONE:
                  break;
               case SELL:
                  this.updateStateAlt();
                  break;
               case TELEPORT_BARN:
                  NebulaChatLogger.valueWithDefaults("/tptoplot barn", false, 2, null);
                  this.applyStatus(VisitorServiceTask.Status.WAITING_FOR_TP);
                  enabled = true;
                  break;
               case WAITING_FOR_TP:
                  Iterable values2 = VisitorMenuParser.INSTANCE.getLookupMap().values();
                  boolean matched2 = false;
                  boolean matched3;
                  if (values2 instanceof Collection && ((Collection)values2).isEmpty()) {
                     matched3 = true;
                  } else {
                     Iterator it2 = values2.iterator();

                     while (true) {
                        if (!it2.hasNext()) {
                           matched3 = true;
                           break;
                        }

                        label277: {
                           Object item = it2.next();
                           VisitorRewardModel visitorRewardModel3 = (VisitorRewardModel)item;
                           if (visitorRewardModel3.getNEWItemEnum() == VisitorOfferState.NEW || visitorRewardModel3.getNEWItemEnum() == VisitorOfferState.HAS_ITEMS) {
                              LivingEntity entity = visitorRewardModel3.getEntity();
                              if (entity != null) {
                                 LivingEntity livingEntity = entity;
                                 matched3 = MinecraftAccessor.getLevel().getEntity(livingEntity.getId()) != null;
                              } else {
                                 matched3 = false;
                              }

                              if (matched3) {
                                 matched3 = true;
                                 break label277;
                              }
                           }

                           matched3 = false;
                        }

                        if (matched3) {
                           matched3 = false;
                           break;
                        }
                     }
                  }

                  if (matched3) {
                     return;
                  }

                  enabled = false;
                  context.reset();
                  this.applyStatus(VisitorServiceTask.Status.OPEN_VISITOR);
                  break;
               case DISABLE_COMPACTORS:
                  this.applyEnabled(false, ((kotlin.jvm.functions.Function0) VisitorServiceTask::getStatus));
                  break;
               case OPEN_VISITOR:
                  if (this.isReadyPrimary()) {
                     this.applyStatus(VisitorServiceTask.Status.DISABLE_COMPACTORS);
                     return;
                  }

                  if (visitorRewardModel == null
                     || visitorRewardModel.getEntity() == null
                     || MinecraftAccessor.getLevel().getEntity(visitorRewardModel.getEntity().getId()) == null) {
                     Iterable values3 = VisitorMenuParser.INSTANCE.getLookupMap().values();
                     Iterator it3 = values3.iterator();

                     Object item2;
                     while (true) {
                        if (!it3.hasNext()) {
                           item2 = null;
                           break;
                        }

                        Object item3;
                        label279: {
                           item3 = it3.next();
                           VisitorRewardModel visitorRewardModel4 = (VisitorRewardModel)item3;
                           if (visitorRewardModel4.getNEWItemEnum() == VisitorOfferState.NEW || visitorRewardModel4.getNEWItemEnum() == VisitorOfferState.HAS_ITEMS) {
                              item2 = visitorRewardModel4.getEntity();
                              boolean matched4;
                              if (item2 != null) {
                                 LivingEntity livingEntity2 = (LivingEntity)item2;
                                 matched4 = MinecraftAccessor.getLevel().getEntity(livingEntity2.getId()) != null;
                              } else {
                                 matched4 = false;
                              }

                              if (matched4) {
                                 flag = true;
                                 break label279;
                              }
                           }

                           flag = false;
                        }

                        if (flag) {
                           item2 = item3;
                           break;
                        }
                     }

                     visitorRewardModel = (VisitorRewardModel)item2;
                     if (visitorRewardModel == null) {
                        this.applyStatus(ENABLED ? VisitorServiceTask.Status.ENABLE_COMPACTORS : VisitorServiceTask.Status.COMPLETE);
                        return;
                     }

                     NebulaChatLogger.processText(VisitorsMacroFeature.INSTANCE.getMacroName(), "Serving " + visitorRewardModel.getName());
                  }

                  if (!this.isReady()) {
                     return;
                  }

                  this.applyStatus(VisitorServiceTask.Status.WAIT_FOR_GUI);
                  break;
               case WAIT_FOR_GUI:
                  this.updateStateAux();
                  break;
               case FETCH_PRICES:
                  this.updateStateSecondary();
                  break;
               case WAIT_FOR_PRICES:
                  this.updateStatePrimary();
                  break;
               case BUY_ITEMS:
                  this.updateState();
                  break;
               case ACCEPT_VISITOR:
                  this.updateStateFallback();
                  break;
               case REFUSE_VISITOR:
                  this.updateStateActive();
                  break;
               case IGNORE_VISITOR:
                  this.updateStateExtra();
                  break;
               case ENABLE_COMPACTORS:
                  this.applyEnabled(true, ((kotlin.jvm.functions.Function0) VisitorServiceTask::getStatusSecondary));
                  break;
               case COMPLETE:
                  processVisitorServiceTask(this, null, 1, null);
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }

   private void updateStateAux() {
      if (visitorRewardModel == null) {
         this.applyStatus(ENABLED ? VisitorServiceTask.Status.ENABLE_COMPACTORS : VisitorServiceTask.Status.COMPLETE);
      } else {
         Screen screen = MinecraftAccessor.getInstance().gui.screen();
         if (screen instanceof ContainerScreen) {
            ContainerScreen containerScreen = (screen instanceof ContainerScreen ? (ContainerScreen)screen : null);
            if (Objects.equals(NebulaRuntime.parseTextSecondary(containerScreen.getTitle().getString()), NebulaRuntime.parseTextSecondary(visitorRewardModel.getName()))) {
               this.applyStatus(VisitorServiceTask.Status.FETCH_PRICES);
            }
         }
      }
   }

   public static final void processEntity(LivingEntity livingEntity) {
      INSTANCE.applyEntity(livingEntity);
   }

   private VisitorServiceTask.Status getStatusPrimary() {
      Iterable values = VisitorMenuParser.INSTANCE.getLookupMap().values();
      boolean flag;
      if (values instanceof Collection && ((Collection)values).isEmpty()) {
         flag = false;
      } else {
         Iterator it = values.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            VisitorRewardModel visitorRewardModel2 = (VisitorRewardModel)obj;
            if (visitorRewardModel2.getEntity() != null && (double)MinecraftAccessor.getPlayer().distanceTo(visitorRewardModel2.getEntity()) < 5.0) {
               flag = true;
               break;
            }
         }
      }

      return flag ? VisitorServiceTask.Status.OPEN_VISITOR : VisitorServiceTask.Status.TELEPORT_BARN;
   }

   public static final void processVisitorServiceTaskAlt(VisitorServiceTask visitorServiceTask, VisitorServiceTask.Status status) {
      visitorServiceTask.applyStatus(status);
   }

   public final String getLabel() {
      return NebulaRuntime.resolveTextAlt(currentStatus.name());
   }

   public static final VisitorServiceTask.Status getStatusSecondary() {
      return VisitorServiceTask.Status.COMPLETE;
   }

   private void applyStatus(VisitorServiceTask.Status status) {
      NebulaChatLogger.logText(VisitorsMacroFeature.INSTANCE.getMacroName(), currentStatus + " -> " + status);
      currentStatus = status;
      context.reset();
   }

   private boolean canHandleEntity(LivingEntity livingEntity) {
      SpatialTarget spatialTarget = SpatialTargetFactory.fromEntity(livingEntity);
      MacroTravelSettings travelConfig = VisitorsMacroFeature.INSTANCE.getTravelConfig();
      Vec3 eyePosition = livingEntity.getEyePosition();
      PathfindingEngine.handlePathfindingEngineExtra(
         PathfindingEngine.INSTANCE,
         spatialTarget,
         travelConfig,
         new PathfindingEngine.Settings(2.5, eyePosition),
         null,
         8,
         null
      );
      return PathfindingEngine.INSTANCE.hasPathfindingEngine();
   }

   public static final void updateStateNext() {
      INSTANCE.applyStatus(INSTANCE.getStatusPrimary());
   }

   private void updateStateAlt() {
      if (!BazaarInstantSeller.INSTANCE.isRunning()) {
         BazaarInstantSeller.INSTANCE
            .startInstantSell(this.getItemSet(), new BazaarInstantSellSettings(((Runnable) VisitorServiceTask::updateStateNext), ((kotlin.jvm.functions.Function1) bazaarFailureReason -> VisitorServiceTask.onBazaarFailureReason((BazaarFailureReason) bazaarFailureReason))));
      }
   }

   private void applyEntity(LivingEntity livingEntity) {
      if (this.isRunning()
         && (visitorRewardModel != null ? visitorRewardModel.getEntity() : null) == livingEntity
         && MinecraftAccessor.getInstance().gui.screen() == null
         && CooldownTimer.hasElapsedWithDefaults(contextSecondary, false, 1, null)
         && HotbarSlotStack.INSTANCE.isState()) {
         Integer intVal;
         String str;
         String text;
         label34: {
            str = VisitorsMacroFeature.INSTANCE.getMacroName();
            text = visitorRewardModel.getName();
            HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
            if (hitResult instanceof EntityHitResult) {
               Entity entity = (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity();
               if (entity != null) {
                  intVal = entity.getId();
                  break label34;
               }
            }

            intVal = null;
         }

         String text2 = NebulaRuntime.formatText(MinecraftAccessor.getPlayer().getEyePosition().distanceTo(livingEntity.getEyePosition()));
         String text3 = SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem());
         String text4 = text2;
         Integer intVal2 = intVal;
         String text5 = text;
         NebulaChatLogger.logText(str, "Left-clicking " + text5 + ": clientTarget=" + intVal2 + ", eyeDistance=" + text4 + ", heldItem=" + text3);
         InputController.INSTANCE.leftClick();
         contextSecondary.reset();
      }
   }

   private void applyEnabled(boolean flag, Function0 action) {
      if (!PersonalCompactorManager.INSTANCE.isRunning()) {
         PersonalCompactorManager.INSTANCE
            .processEnabled(flag, new PersonalCompactorManager.ActionEntry(((kotlin.jvm.functions.Function0) () -> VisitorServiceTask.onEnabled(flag, action)), ((kotlin.jvm.functions.Function1) (_a0) -> { VisitorServiceTask.processVisitorServiceTask((VisitorServiceTask)(this), ((java.lang.String) _a0)); return kotlin.Unit.INSTANCE; })));
      }
   }

   private void applyLabelPrimary(String str) {
      NebulaChatLogger.processTextSecondary(VisitorsMacroFeature.INSTANCE.getMacroName(), str);
      if (visitorSettings != null) {
         Function0 failCallback = visitorSettings.getFailCallback();
         if (failCallback != null) {
            failCallback.invoke();
         }
      }

      this.stopTask();
   }

   private void updateStateActive() {
      if (this.isReady()) {
         Screen screen = MinecraftAccessor.getInstance().gui.screen();
         if (screen instanceof ContainerScreen) {
            ContainerScreen containerScreen = (screen instanceof ContainerScreen ? (ContainerScreen)screen : null);
            Slot slot = ((ChestMenu)containerScreen.getMenu()).getSlot(33);
            if (slot.hasItem()) {
               SkyBlockMenuHelper.INSTANCE.updateCountAlt(33, ClickAction.PRIMARY, ContainerInput.PICKUP);
               MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
               if (activeMacro != null) {
                  MacroStatsTracker sessionStats = activeMacro.getSessionStats();
                  if (sessionStats != null) {
                     MacroStatsTracker.NamedEntry text = sessionStats.getText("Visitors Rejected");
                     if (text != null) {
                        text.applyDistance(1.0);
                     }
                  }
               }

               visitorRewardModel.setNEWItemEnum(VisitorOfferState.REFUSED);
               visitorRewardModel = null;
               context.reset();
               this.applyStatus(VisitorServiceTask.Status.OPEN_VISITOR);
            }
         }
      }
   }

   private boolean canHandleEntityPrimary(LivingEntity livingEntity) {
      Sequence sequence = SequencesKt.shuffled(InteractionSpotFinder.findCandidateSpotsDefault(InteractionSpotFinder.INSTANCE, livingEntity.position(), livingEntity.getEyePosition(), 0.0F, 4, null));
      Iterator it = sequence.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         Vec3 vec = (Vec3)item;
         if (vec.add(0.0, (double)MinecraftAccessor.getPlayer().getEyeHeight(), 0.0).distanceTo(livingEntity.getEyePosition()) < 3.0
            && PathfindingEngine.canPathfindingEngine(PathfindingEngine.INSTANCE, MinecraftAccessor.getPlayer().position(), vec, 2000, 0.0F, false, 24, null)) {
            obj = item;
            break;
         }
      }

      obj = (Vec3)obj;
      if ((Vec3)obj == null) {
         return false;
      } else {
         Vec3 vec2 = (Vec3)obj;
         obj = VisitorsMacroFeature.INSTANCE.getMacroName();
         String name = visitorRewardModel.getName();
         String str = NebulaRuntime.formatTextAlt(MinecraftAccessor.getPlayer().distanceTo(livingEntity));
         String text = NebulaRuntime.resolveTextEntry(vec2);
         String text2 = str;
         String text3 = name;
         NebulaChatLogger.logText((String)obj, "Too close to " + text3 + " (centerDistance=" + text2 + "), walking to " + text);
         PathfindingEngine.handlePathfindingEngineAlt(
            PathfindingEngine.INSTANCE,
            SpatialTargetFactory.fromVec3(vec2),
            null,
            new PathfindingEngine.Settings(livingEntity.getEyePosition(), false),
            null,
            10,
            null
         );
         return true;
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa9e40} ({@code Java_zip_nebula_client_IllIllIIIIIIIIIlIllllIlllIIIIlllllIlIIIllIIlIllIIlIlIIIlIIlllIIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIllIIIIIIIIIlIllllIlllIIIIlllllIlIIIllIIlIllIIlIlIIIlIIlllIIl}
    * @jniSymbol {@code IllIIllIIIlIIllIIIllIIIIIlIIIIllIIIIllIllllIllIIIlIIIlIIlIlIIIIl}
    */
   public native void executeNativeUnit(Unit unit, VisitorServiceTask.VisitorSettings visitorSettings2);

   public static final Unit onEnabled(boolean flag, Function0 action) {
      ENABLED = !flag;
      INSTANCE.applyStatus((VisitorServiceTask.Status)action.invoke());
      return Unit.INSTANCE;
   }



   public static enum Status {
      NONE,
      SELL,
      TELEPORT_BARN,
      WAITING_FOR_TP,
      DISABLE_COMPACTORS,
      OPEN_VISITOR,
      WAIT_FOR_GUI,
      FETCH_PRICES,
      WAIT_FOR_PRICES,
      BUY_ITEMS,
      ACCEPT_VISITOR,
      REFUSE_VISITOR,
      IGNORE_VISITOR,
      ENABLE_COMPACTORS,
      COMPLETE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class PriceFetchTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object coroutineSlot;
      public int label;
      public Object receiver;

      public PriceFetchTask(Continuation continuation) {
         super(2, continuation);
      }

      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      @Override
      public final Object invokeSuspend(Object obj) {
         Object item;
         label51: {
            Object ex;
            label50: {
               CoroutineScope receiver2 = (CoroutineScope)this.receiver;
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     CoroutineScope scope = receiver2;

                     try {
                        long val = DurationKt.toDuration(20, DurationUnit.SECONDS);
                        Function2 asyncTask = new VisitorServiceTask.PriceFetchTask.AsyncTask(null);
                        this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.coroutineSlot = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        ex = KotlinReflectBridge.TimeoutKt_withTimeout_KLykuaI(val, asyncTask, this);
                     } catch (Throwable throwable) {
                        ex = throwable;
                        break label50;
                     }

                     if (ex == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     boolean flag = false;
                     item = (CoroutineScope)this.coroutineSlot;

                     try {
                        ResultKt.throwOnFailure(obj);
                        ex = obj;
                        break;
                     } catch (Throwable throwable2) {
                        ex = throwable2;
                        break label50;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               try {
                  item = KotlinResultUtils.of(Boolean.valueOf((java.lang.Boolean)(ex)));
                  break label51;
               } catch (Throwable throwable3) {
                  ex = throwable3;
               }
            }

            Throwable ex2 = ((Throwable) ex);
            item = KotlinResultUtils.of(ResultKt.createFailure(ex2));
         }

         Object ex3 = KotlinResultUtils.exceptionOrNull(item);
         if (ex3 == null) {
            ex3 = item;
         } else {
            item = ex3;
            NebulaChatLogger.processTextSecondary(VisitorsMacroFeature.INSTANCE.getMacroName(), "Price fetch timed out or failed: " + ((Throwable) item).getMessage());
            ex3 = ((Boolean.valueOf(false)));
         }

         boolean matched = (java.lang.Boolean)(ex3);
         NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> VisitorServiceTask.PriceFetchTask.processEnabled(matched)));
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         VisitorServiceTask.PriceFetchTask priceFetchTask = new VisitorServiceTask.PriceFetchTask(continuation);
         priceFetchTask.receiver = obj;
         return priceFetchTask;
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((VisitorServiceTask.PriceFetchTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void processEnabled(boolean flag) {
         VisitorServiceTask.setENABLED_PRIMARY(false);
         if (!flag) {
            NebulaChatLogger.processTextSecondary(
               VisitorsMacroFeature.INSTANCE.getMacroName(), "Failed to fetch prices for " + VisitorServiceTask.INSTANCE.getVisitorRewardModel().getName()
            );
            VisitorServiceTask.processVisitorServiceTaskAlt(VisitorServiceTask.INSTANCE, VisitorServiceTask.Status.IGNORE_VISITOR);
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;

         public AsyncTask(Continuation continuation) {
            super(2, continuation);
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object item;
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  item = VisitorMenuParser.INSTANCE;
                  VisitorRewardModel visitorRewardModel2 = VisitorServiceTask.INSTANCE.getVisitorRewardModel();
                  Continuation continuation = this;
                  this.label = 1;
                  item = (VisitorMenuParser)((VisitorMenuParser)(item)).computeNativeVisitorRewardModel(visitorRewardModel2, continuation);
                  if (item == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  break;
               case 1:
                  ResultKt.throwOnFailure(obj);
                  item = (VisitorMenuParser)obj;
                  break;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            return item;
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new VisitorServiceTask.PriceFetchTask.AsyncTask(continuation);
         }

         public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((VisitorServiceTask.PriceFetchTask.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
         }
      }
   }

   public static final class VisitorSettings {
      public final boolean sellItemsFirst;
      public final Function0 callback;
      public final Function0 failCallback;

      public VisitorSettings(boolean sellItemsFirst2, Function0 callback2, Function0 failCallback2) {
         this.sellItemsFirst = sellItemsFirst2;
         this.callback = callback2;
         this.failCallback = failCallback2;
      }

      public VisitorSettings(boolean flag, Function0 action, Function0 action2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 1) != 0) {
            flag = true;
         }

         if ((idx & 2) != 0) {
            action = null;
         }

         if ((idx & 4) != 0) {
            action2 = null;
         }

         this(flag, action, action2);
      }

      public final boolean isSellItemsFirst() {
         return this.sellItemsFirst;
      }

      public final Function0 getCallback() {
         return this.callback;
      }

      public final Function0 getFailCallback() {
         return this.failCallback;
      }

      @Override
      public String toString() {
         Function0 failCallback2 = this.failCallback;
         Function0 callback2 = this.callback;
         boolean sellItemsFirst2 = this.sellItemsFirst;
         return "VisitorSettings(sellItemsFirst=" + sellItemsFirst2 + ", callback=" + callback2 + ", failCallback=" + failCallback2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Boolean.hashCode(this.sellItemsFirst);
         idx = idx * 31 + (this.callback == null ? 0 : this.callback.hashCode());
         return idx * 31 + (this.failCallback == null ? 0 : this.failCallback.hashCode());
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VisitorServiceTask.VisitorSettings)) {
            return false;
         } else {
            VisitorServiceTask.VisitorSettings visitorSettings2 = (VisitorServiceTask.VisitorSettings)other;
            if (this.sellItemsFirst != visitorSettings2.sellItemsFirst) {
               return false;
            } else {
               return (Objects.equals(this.callback, visitorSettings2.callback)) && (Objects.equals(this.failCallback, visitorSettings2.failCallback));
            }
         }
      }

      public VisitorSettings() {
         this(false, null, null, 7, null);
      }

      static {
      }


   }

   public final static class VisitorProfitEvaluator {
      public static final VisitorServiceTask.VisitorProfitEvaluator INSTANCE = new VisitorServiceTask.VisitorProfitEvaluator();

      public final VisitorServiceTask.VisitorProfitEvaluator.AcceptOption computeAcceptOption(VisitorRewardModel visitorRewardModel2) {
         Iterable ignoredVisitors = VisitorsMacroFeature.INSTANCE.getIgnoredVisitors();
         boolean matched;
         if (ignoredVisitors instanceof Collection && ((Collection)ignoredVisitors).isEmpty()) {
            matched = false;
         } else {
            Iterator it = ignoredVisitors.iterator();

            matched = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String str = (String)obj;
               if (visitorRewardModel2.getName().startsWith(str)) {
                  matched = true;
                  break;
               }
            }
         }

         if (matched) {
            return VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.IGNORE;
         } else {
            ignoredVisitors = VisitorsMacroFeature.INSTANCE.getRefusedVisitors();
            if (ignoredVisitors instanceof Collection && ((Collection)ignoredVisitors).isEmpty()) {
               matched = false;
            } else {
               Iterator it2 = ignoredVisitors.iterator();

               matched = false;
               while (it2.hasNext()) {

                  Object item = it2.next();
                  String text = (String)item;
                  if (visitorRewardModel2.getName().startsWith(text)) {
                     matched = true;
                     break;
                  }
               }
            }

            if (matched) {
               return VisitorServiceTask.VisitorProfitEvaluator.AcceptOption.REFUSE;
            } else {
               return switch (visitorRewardModel2.getHypixelId()) {
                  case UNCOMMON -> this.computeNativeVisitorRewardModel(visitorRewardModel2, VisitorsMacroFeature.INSTANCE.getUncommonVisitorsOption());
                  case RARE -> this.computeNativeVisitorRewardModel(visitorRewardModel2, VisitorsMacroFeature.INSTANCE.getRareVisitorsOption());
                  case LEGENDARY -> this.computeNativeVisitorRewardModel(visitorRewardModel2, VisitorsMacroFeature.INSTANCE.getLegendaryVisitorsOption());
                  case MYTHIC -> this.computeNativeVisitorRewardModel(visitorRewardModel2, VisitorsMacroFeature.INSTANCE.getMythicVisitorsOption());
                  case SPECIAL -> this.computeNativeVisitorRewardModel(visitorRewardModel2, VisitorsMacroFeature.INSTANCE.getSpecialVisitorsOption());
                  default -> throw new NoWhenBranchMatchedException();
               };
            }
         }
      }

      /**
       * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * Bootstrap RVA: {@code 0xfc66a0} ({@code Java_zip_nebula_client_lIlllllIIIlllIIlIIlIIllIIlIlIIIllIllIIllllIIIlIlIIlIlIIlIllllIlI__00024obliqa})
       * Original Class: {@code zip/nebula/client/lIlllllIIIlllIIlIIlIIllIIlIlIIIllIllIIllllIIIlIlIIlIlIIlIllllIlI}
       * @jniSymbol {@code llIllIlllllIIIllllIlIlIIIIlIIlIlllIlIIIIIIlIIIIIIIIlllIlllIIIIlI}
       */
      private final native VisitorServiceTask.VisitorProfitEvaluator.AcceptOption computeNativeVisitorRewardModel(VisitorRewardModel visitorRewardModel2, int idx);

      static {
         ObliqaBootstrapGuard.ensureBootstrapped();
         $obliqa();
      }

      /**
       * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
       * DLL: {@code candidate.native.dll}
       * RVA: {@code 0xfc66a0}
       * JNI Export: {@code Java_zip_nebula_client_lIlllllIIIlllIIlIIlIIllIIlIlIIIllIllIIllllIIIlIlIIlIlIIlIllllIlI__00024obliqa}
       * Original Class: {@code zip/nebula/client/lIlllllIIIlllIIlIIlIIllIIlIlIIIllIllIIllllIIIlIlIIlIlIIlIllllIlI}
       */
      private static native void $obliqa();

      

      public static enum AcceptOption {
         ACCEPT,
         REFUSE,
         IGNORE;

         public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      }
   }
}
