package zip.nebula.client.feature.qol.misc;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import net.minecraft.world.entity.LivingEntity;
import zip.nebula.client.util.pathfinding.engine.PathTargetSource;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.BehaviorTreeBlackboard;
import zip.nebula.client.core.BehaviorTreeBuilder;
import zip.nebula.client.core.BehaviorTreeStatus;
import zip.nebula.client.feature.foraging.BehaviorTreeConditionDsl;
import zip.nebula.client.feature.foraging.BehaviorTreeSelectorBuilder;
import zip.nebula.client.feature.routes.engine.ClickActionBinder;
import zip.nebula.client.feature.routes.engine.RouteActionBinder;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.npc.SkyblockNpcTarget;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.world.WorldUtils;

import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class ForagingTutorialRunner {
   public static final ForagingTutorialRunner INSTANCE = new ForagingTutorialRunner();
   public static final PathfindingEngine.Settings entry = new PathfindingEngine.Settings(
      null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null
   );
   public static final BlockPos blockPos = new BlockPos(-363, 102, -94);
   public static final BlockPos secondaryBlockPos = new BlockPos(-363, 101, -93);

   public final void setEntry(BehaviorTreeBuilder behaviorTreeBuilder) {
      BehaviorTreeSequenceBuilder behaviorTreeSequenceBuilder = new BehaviorTreeSequenceBuilder();
      BehaviorTreeWarpActions.applyWithDefaults(behaviorTreeSequenceBuilder, SkyBlockProfileTracker.Stage.HUB, 0L, 2, null);
      BehaviorTreeBuilder behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      BehaviorTreeSelectorBuilder behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "Foraging Tutorial", 1);
      ForagingTutorialRunner.NpcClickStepBuilder.applyWithDefaults(behaviorTreeSelectorBuilder, HubMerchantNpc.LUMBER_JACK, ClickAction.PRIMARY, entry, null, 0.0, 0.0, false, 120, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "Foraging Tutorial", 2);
      ForagingTutorialRunner.ItemCheckBuilder.updateEntry(behaviorTreeSelectorBuilder, "LOG", 20);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "Foraging Tutorial", 3);
      ForagingTutorialRunner.NpcClickStepBuilder.applyWithDefaults(behaviorTreeSelectorBuilder, HubMerchantNpc.LUMBER_JACK, ClickAction.PRIMARY, entry, null, 0.0, 0.0, false, 120, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder.appendChildNode(behaviorTreeSequenceBuilder.getBehaviorSequence());
   }

   public final void setEntrySecondary(BehaviorTreeBuilder behaviorTreeBuilder) {
      BehaviorTreeSequenceBuilder behaviorTreeSequenceBuilder = new BehaviorTreeSequenceBuilder();
      BehaviorTreeBuilder behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      BehaviorTreeSelectorBuilder behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeBuilder behaviorTreeBuilder3 = behaviorTreeSelectorBuilder;
      String[] strs = new String[]{"Savanna Woodland", "Melody's Plateau"};
      BehaviorTreeWarpActions.updateEntry(behaviorTreeBuilder3, CollectionsKt.listOf(strs));
      BehaviorTreeZoneActions.applyWithDefaults(behaviorTreeSelectorBuilder, HubForestZone.SAVANNA_WOODLAND, 0L, 2, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "The Rebuild", 3);
      ForagingTutorialRunner.NpcClickStepBuilder.applyWithDefaults(behaviorTreeSelectorBuilder, HubMerchantNpc.MELODY, ClickAction.PRIMARY, entry, null, 0.0, 0.0, false, 120, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "The Rebuild", 4);
      ForagingTutorialRunner.ItemCheckBuilder.updateEntry(behaviorTreeSelectorBuilder, "LOG_2", 512);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "The Rebuild", 5);
      ForagingTutorialRunner.NpcClickStepBuilder.applyWithDefaults(behaviorTreeSelectorBuilder, HubMerchantNpc.MELODY, ClickAction.PRIMARY, entry, null, 0.0, 0.0, false, 120, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder.appendChildNode(behaviorTreeSequenceBuilder.getBehaviorSequence());
   }

   public final void setEntryAlt(BehaviorTreeBuilder behaviorTreeBuilder) {
      BehaviorTreeSequenceBuilder behaviorTreeSequenceBuilder = new BehaviorTreeSequenceBuilder();
      BehaviorTreeZoneActions.applyWithDefaults(behaviorTreeSequenceBuilder, HubForestZone.SPRUCE_WOODS, 0L, 2, null);
      BehaviorTreeBuilder behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      BehaviorTreeSelectorBuilder behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "A Helping Hand", 2);
      ForagingTutorialRunner.NpcClickStepBuilder.applyWithDefaults(behaviorTreeSelectorBuilder, HubMerchantNpc.KELLY, ClickAction.PRIMARY, entry, null, 0.0, 0.0, false, 120, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "A Helping Hand", 3);
      ForagingTutorialRunner.ItemCheckBuilder.updateEntry(behaviorTreeSelectorBuilder, "LOG:1", 128);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "A Helping Hand", 4);
      ForagingTutorialRunner.NpcClickStepBuilder.applyWithDefaults(behaviorTreeSelectorBuilder, HubMerchantNpc.KELLY, ClickAction.PRIMARY, entry, null, 0.0, 0.0, false, 120, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder.appendChildNode(behaviorTreeSequenceBuilder.getBehaviorSequence());
   }

   public final void setEntryFallback(BehaviorTreeBuilder behaviorTreeBuilder) {
      BehaviorTreeSequenceBuilder behaviorTreeSequenceBuilder = new BehaviorTreeSequenceBuilder();
      BehaviorTreeWalkBuilder.applyWithDefaults(behaviorTreeSequenceBuilder, SpatialTargetFactory.fromBlockPos(secondaryBlockPos), null, entry, 0, 0L, 26, null);
      RouteActionBinder.bindAction(behaviorTreeSequenceBuilder, new ForagingTutorialRunner.AsyncTask(null));
      RouteActionBinder.bindAction(behaviorTreeSequenceBuilder, new ForagingTutorialRunner.SecondaryAsyncTask(null));
      behaviorTreeBuilder.appendChildNode(behaviorTreeSequenceBuilder.getBehaviorSequence());
   }

   public final void setEntryExtra(BehaviorTreeBuilder behaviorTreeBuilder) {
      BehaviorTreeSequenceBuilder behaviorTreeSequenceBuilder = new BehaviorTreeSequenceBuilder();
      BehaviorTreeBuilder behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      BehaviorTreeSelectorBuilder behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeBuilder behaviorTreeBuilder3 = behaviorTreeSelectorBuilder;
      String[] strs = new String[]{"Dark Thicket", "Trials of Fire"};
      BehaviorTreeWarpActions.updateEntry(behaviorTreeBuilder3, CollectionsKt.listOf(strs));
      BehaviorTreeZoneActions.applyWithDefaults(behaviorTreeSelectorBuilder, HubForestZone.DARK_THICKET, 0L, 2, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "The Campfire Cult", 2);
      ForagingTutorialRunner.NpcClickStepBuilder.applyWithDefaults(behaviorTreeSelectorBuilder, HubMerchantNpc.RYAN, ClickAction.PRIMARY, entry, null, 0.0, 0.0, false, 120, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "The Campfire Cult", 3);
      ForagingTutorialRunner.NpcClickStepBuilder.applyWithDefaults(
         behaviorTreeSelectorBuilder,
         HubMerchantNpc.RYAN,
         ClickAction.PRIMARY,
         PathfindingEngine.Settings.copyWithDefaults(
            entry,
            null,
            null,
            null,
            0.0,
            null,
            null,
            0.0,
            false,
            0L,
            WalkSettings.copyWithDefaults(
               entry.getWalk(), null, false, PathfindingEngine.SneakPolicy.ALWAYS, false, false, false, null, null, false, 0.0, null, 2043, null
            ),
            null,
            null,
            null,
            null,
            null,
            null,
            false,
            130559,
            null
         ),
         null,
         0.0,
         0.0,
         false,
         120,
         null
      );
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "The Campfire Cult", 4);
      INSTANCE.setEntryFallback(behaviorTreeSelectorBuilder);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "The Campfire Cult", 5);
      ForagingTutorialRunner.NpcClickStepBuilder.applyWithDefaults(behaviorTreeSelectorBuilder, HubMerchantNpc.RYAN, ClickAction.PRIMARY, entry, null, 0.0, 0.0, false, 120, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "The Campfire Cult", 6);
      ForagingTutorialRunner.ItemCheckBuilder.updateEntry(behaviorTreeSelectorBuilder, "LOG_2:1", 256);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "The Campfire Cult", 7);
      ForagingTutorialRunner.NpcClickStepBuilder.applyWithDefaults(behaviorTreeSelectorBuilder, HubMerchantNpc.RYAN, ClickAction.PRIMARY, entry, null, 0.0, 0.0, false, 120, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder.appendChildNode(behaviorTreeSequenceBuilder.getBehaviorSequence());
   }

   public static final BlockPos getBlockPos() {
      return blockPos;
   }

   public final void setEntryAuxiliary(BehaviorTreeBuilder behaviorTreeBuilder) {
      BehaviorTreeSequenceBuilder behaviorTreeSequenceBuilder = new BehaviorTreeSequenceBuilder();
      BehaviorTreeWarpActions.applyWithDefaults(behaviorTreeSequenceBuilder, SkyBlockProfileTracker.Stage.GALATEA, 0L, 0L, 6, null);
      behaviorTreeBuilder.appendChildNode(behaviorTreeSequenceBuilder.getBehaviorSequence());
   }

   public final void setEntryExtended(BehaviorTreeBuilder behaviorTreeBuilder) {
      BehaviorTreeSequenceBuilder behaviorTreeSequenceBuilder = new BehaviorTreeSequenceBuilder();
      BehaviorTreeZoneActions.applyWithDefaults(behaviorTreeSequenceBuilder, HubForestZone.BIRCH_PARK, 0L, 2, null);
      BehaviorTreeBuilder behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      BehaviorTreeSelectorBuilder behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "Into the Woods", 2);
      ForagingTutorialRunner.NpcClickStepBuilder.applyWithDefaults(behaviorTreeSelectorBuilder, HubMerchantNpc.CHARLIE, ClickAction.PRIMARY, entry, null, 0.0, 0.0, false, 120, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "Into the Woods", 3);
      ForagingTutorialRunner.ItemCheckBuilder.updateEntry(behaviorTreeSelectorBuilder, "LOG:2", 64);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder2 = behaviorTreeSequenceBuilder;
      behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      BehaviorTreeQuestActions.updateEntry(behaviorTreeSelectorBuilder, "Into the Woods", 6);
      ForagingTutorialRunner.NpcClickStepBuilder.applyWithDefaults(behaviorTreeSelectorBuilder, HubMerchantNpc.CHARLIE, ClickAction.PRIMARY, entry, null, 0.0, 0.0, false, 56, null);
      behaviorTreeBuilder2.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
      behaviorTreeBuilder.appendChildNode(behaviorTreeSequenceBuilder.getBehaviorSequence());
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public double amount;
      public double secondaryAmount;
      public float factor;
      public int label;

      public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
         return ((ForagingTutorialRunner.AsyncTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         Vec3 vec;
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               vec = WorldUtils.centerOf(ForagingTutorialRunner.getBlockPos());
               break;
            case 1:
               float factor2 = this.factor;
               double secondaryAmount2 = this.secondaryAmount;
               double amount2 = this.amount;
               vec = (Vec3)this.state;
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         while (MinecraftAccessor.getPlayer().position().distanceToSqr(vec) > 0.5) {
            double value = vec.x - MinecraftAccessor.getPlayer().getX();
            double value2 = vec.z - MinecraftAccessor.getPlayer().getZ();
            float amount3 = (float)Math.toDegrees(Math.atan2(-value, value2));
            MovementController.moveAlongYawDefault(MovementController.INSTANCE, amount3, MinecraftAccessor.getPlayer().getYRot(), false, false, false, 28, null);
            long val = DurationKt.toDuration(50, DurationUnit.MILLISECONDS);
            Continuation continuation = this;
            this.state = vec;
            this.amount = value;
            this.secondaryAmount = value2;
            this.factor = amount3;
            this.label = 1;
            if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
               return coroutineSuspended;
            }
         }

         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         return BehaviorTreeStatus.SUCCESS;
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
         return new ForagingTutorialRunner.AsyncTask(continuation);
      }
   }

   public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               long val = DurationKt.toDuration(11, DurationUnit.SECONDS);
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

         return BehaviorTreeStatus.SUCCESS;
      }

      public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
         return ((ForagingTutorialRunner.SecondaryAsyncTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((BehaviorTreeBlackboard)obj, (Continuation)obj2);
      }

      public SecondaryAsyncTask(Continuation continuation) {
         super(2, continuation);
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new ForagingTutorialRunner.SecondaryAsyncTask(continuation);
      }
   }

   public final static class NpcClickStepBuilder {
      public static final void updateEntry(
         BehaviorTreeBuilder behaviorTreeBuilder,
         SkyblockNpcTarget skyblockNpcTarget,
         ClickAction clickAction,
         PathfindingEngine.Settings settings,
         AimSettings aimSettings,
         double doubleVal,
         double doubleVal2,
         boolean flag
      ) {
         BehaviorTreeSequenceBuilder behaviorTreeSequenceBuilder = new BehaviorTreeSequenceBuilder();
         BehaviorTreeWalkBuilder.applyWithDefaults(
            behaviorTreeSequenceBuilder,
            skyblockNpcTarget,
            doubleVal,
            PathfindingEngine.Settings.copyWithDefaults(
               settings, null, null, null, doubleVal, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131063, null
            ),
            doubleVal2,
            0,
            0L,
            48,
            null
         );
         ClickActionBinder.enqueueClickAction(behaviorTreeSequenceBuilder, skyblockNpcTarget, clickAction, aimSettings, doubleVal, doubleVal2, flag);
         behaviorTreeBuilder.appendChildNode(behaviorTreeSequenceBuilder.getBehaviorSequence());
      }

      public static void applyWithDefaults(
         BehaviorTreeBuilder behaviorTreeBuilder,
         SkyblockNpcTarget skyblockNpcTarget,
         ClickAction clickAction,
         PathfindingEngine.Settings settings,
         AimSettings aimSettings,
         double doubleVal,
         double doubleVal2,
         boolean flag,
         int idx,
         Object obj
      ) {
         if ((idx & 2) != 0) {
            clickAction = ClickAction.PRIMARY;
         }

         if ((idx & 4) != 0) {
            settings = new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null);
         }

         if ((idx & 8) != 0) {
            aimSettings = new AimSettings(false);
         }

         if ((idx & 16) != 0) {
            doubleVal = 3.0;
         }

         if ((idx & 32) != 0) {
            doubleVal2 = 5.0;
         }

         if ((idx & 64) != 0) {
            flag = true;
         }

         updateEntry(behaviorTreeBuilder, skyblockNpcTarget, clickAction, settings, aimSettings, doubleVal, doubleVal2, flag);
      }
   }

   public final static class ItemCheckBuilder {
      public static final void updateEntry(BehaviorTreeBuilder behaviorTreeBuilder, String str, int idx) {
         BehaviorTreeConditionDsl.addCondition(behaviorTreeBuilder, new ForagingTutorialRunner.ItemCheckBuilder.AsyncTask(str, idx, null));
      }

      public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public final String text;
         public final int count;

         @Override
         public final Object invokeSuspend(Object obj) {
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  return Boolean.valueOf(SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, this.text, false, 2, null) >= this.count);
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.invokeCoroutine((BehaviorTreeBlackboard)obj, (Continuation)obj2);
         }

         public AsyncTask(String text2, int count2, Continuation continuation) {
            super(2, continuation);
            this.text = text2;
            this.count = count2;
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new ForagingTutorialRunner.ItemCheckBuilder.AsyncTask(this.text, this.count, continuation);
         }

         public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
            return ((ForagingTutorialRunner.ItemCheckBuilder.AsyncTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
         }
      }
   }

    public static final class BehaviorTreeWalkBuilder {
       public static final void updateEntry(BehaviorTreeBuilder behaviorTreeBuilder, SpatialTarget spatialTarget, Double doubleVal, PathfindingEngine.Settings settings, int idx, long longVal) {
          behaviorTreeBuilder.appendChildNode(new WalkTo(new PathTargetSource.FromPathTarget(spatialTarget), doubleVal, settings, idx, longVal, null));
       }

       public static void applyWithDefaults(
          BehaviorTreeBuilder behaviorTreeBuilder, SkyblockNpcTarget skyblockNpcTarget, Double doubleVal, PathfindingEngine.Settings settings, double doubleVal2, int idx, long longVal, int index, Object obj
       ) {
          if ((index & 2) != 0) {
             doubleVal = null;
          }

          if ((index & 4) != 0) {
             settings = new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null);
          }

          if ((index & 8) != 0) {
             doubleVal2 = 5.0;
          }

          if ((index & 16) != 0) {
             idx = 3;
          }

          if ((index & 32) != 0) {
             longVal = DurationKt.toDuration(3, DurationUnit.SECONDS);
          }

          updateEntry(behaviorTreeBuilder, skyblockNpcTarget, doubleVal, settings, doubleVal2, idx, longVal);
       }

       public static void applyWithDefaults(
          BehaviorTreeBuilder behaviorTreeBuilder, SpatialTarget spatialTarget, Double doubleVal, PathfindingEngine.Settings settings, int idx, long longVal, int index, Object obj
       ) {
          if ((index & 2) != 0) {
             doubleVal = null;
          }

          if ((index & 4) != 0) {
             settings = new PathfindingEngine.Settings(null, null, null, 0.0, null, null, 0.0, false, 0L, null, null, null, null, null, null, null, false, 131071, null);
          }

          if ((index & 8) != 0) {
             idx = 3;
          }

          if ((index & 16) != 0) {
             longVal = DurationKt.toDuration(3, DurationUnit.SECONDS);
          }

          updateEntry(behaviorTreeBuilder, spatialTarget, doubleVal, settings, idx, longVal);
       }

       public static final void updateEntry(
          BehaviorTreeBuilder behaviorTreeBuilder, SkyblockNpcTarget skyblockNpcTarget, Double doubleVal, PathfindingEngine.Settings settings, double doubleVal2, int idx, long longVal
       ) {
          behaviorTreeBuilder.appendChildNode(new WalkTo(new PathTargetSource.FromNpcTarget(skyblockNpcTarget, doubleVal2), doubleVal, settings, idx, longVal, null));
       }
    }

    public static enum HubMerchantNpc implements SkyblockNpcTarget {
       LUMBER_MERCHANT("Lumber Merchant", new BlockPos(-50, 69, -68)),
       MINE_MERCHANT("Mine Merchant", new BlockPos(-10, 67, -126)),
       FARM_MERCHANT("Farm Merchant", new BlockPos(15, 69, -72)),
       WEAPONSMITH("Weaponsmith", new BlockPos(-11, 67, -130)),
       LUMBER_JACK("Lumber Jack", new BlockPos(-113, 73, -37)),
       LIBRARIAN("Librarian", new BlockPos(-36, 68, -113)),
       ROSETTA("Rosetta", new BlockPos(-12, 67, -141)),
       BANKER("Banker", new BlockPos(-25, 70, -59)),
       FARMER("Farmer", new BlockPos(44, 71, -163)),
       MADDOX("Maddox the Slayer", new BlockPos(-74, 64, -51)),
       WOOL_WEAVER("Wool Weaver", new BlockPos(-48, 73, -31)),
       CARPENTER("Carpenter", new BlockPos(15, 71, -22)),
       BEA("Bea", new BlockPos(31, 69, -93)),
       WIZARD("Wizard", new BlockPos(48, 119, 99)),
       FARMHAND("Farmhand", new BlockPos(144, 72, -241)),
       CHARLIE("Charlie", new BlockPos(-278, 79, -18)),
       KELLY("Kelly", new BlockPos(-351, 93, 33)),
       RYAN("Ryan", new BlockPos(-365, 102, -91)),
       MELODY("Melody", new BlockPos(-412, 108, 71));

       public final String text;
       public final BlockPos blockPos;
       public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


       @Override
       public BlockPos getNpcPos() {
          return this.blockPos;
       }

       @Override
       public String getNpcName() {
          return this.text;
       }


       private HubMerchantNpc(String text2, BlockPos blockPos2) {
          this.text = text2;
          this.blockPos = blockPos2;
       }
    }
}
