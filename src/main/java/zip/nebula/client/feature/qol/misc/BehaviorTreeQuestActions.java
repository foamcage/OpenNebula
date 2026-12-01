package zip.nebula.client.feature.qol.misc;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import kotlin.collections.CollectionsKt;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.network.chat.HoverEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.BehaviorTreeBlackboard;
import zip.nebula.client.core.BehaviorTreeBuilder;
import zip.nebula.client.core.BehaviorTreeStatus;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.foraging.BehaviorTreeConditionDsl;
import zip.nebula.client.feature.foraging.BehaviorTreeSelectorBuilder;
import zip.nebula.client.feature.routes.engine.RouteActionBinder;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BehaviorTreeQuestActions {
   public static final void updateEntry(BehaviorTreeBuilder behaviorTreeBuilder) {
      BehaviorTreeConditionDsl.addCondition(behaviorTreeBuilder, new BehaviorTreeQuestActions.AsyncTask(null));
   }

   public static void applyWithDefaults(BehaviorTreeBuilder behaviorTreeBuilder, long longVal, long longVal2, long longVal3, int idx, Object obj) {
      if ((idx & 1) != 0) {
         longVal = DurationKt.toDuration(5, DurationUnit.SECONDS);
      }

      if ((idx & 2) != 0) {
         longVal2 = DurationKt.toDuration(200, DurationUnit.MILLISECONDS);
      }

      if ((idx & 4) != 0) {
         longVal3 = DurationKt.toDuration(100, DurationUnit.MILLISECONDS);
      }

      updateEntry(behaviorTreeBuilder, longVal, longVal2, longVal3);
   }

   public static final void updateEntry(BehaviorTreeBuilder behaviorTreeBuilder, long longVal, long longVal2, long longVal3) {
      RouteActionBinder.bindAction(behaviorTreeBuilder, new BehaviorTreeQuestActions.QuestlogTask(longVal, longVal3, longVal2, null));
   }

   public static final void updateEntry(BehaviorTreeBuilder behaviorTreeBuilder, long longVal) {
      BehaviorTreeSelectorBuilder behaviorTreeSelectorBuilder = new BehaviorTreeSelectorBuilder();
      updateEntry(behaviorTreeSelectorBuilder);
      applyWithDefaults(behaviorTreeSelectorBuilder, longVal, 0L, 0L, 6, null);
      behaviorTreeBuilder.appendChildNode(behaviorTreeSelectorBuilder.buildSelector());
   }

   public static void applyWithDefaults(BehaviorTreeBuilder behaviorTreeBuilder, long longVal, int idx, Object obj) {
      if ((idx & 1) != 0) {
         longVal = DurationKt.toDuration(5, DurationUnit.SECONDS);
      }

      updateEntry(behaviorTreeBuilder, longVal);
   }

   public static final void updateEntry(BehaviorTreeBuilder behaviorTreeBuilder, String str, int idx) {
      BehaviorTreeConditionDsl.addCondition(behaviorTreeBuilder, new BehaviorTreeQuestActions.SecondaryAsyncTask(str, idx, null));
   }

   public static final class QuestlogTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public Object secondaryState;
      public Object altState;
      public Object fallbackState;
      public int label;
      public final long timestamp;
      public final long secondaryTimestamp;
      public final long altTimestamp;

      // $VF: Irreducible bytecode was duplicated to produce valid code
      @Override
      public final Object invokeSuspend(Object obj) {
         label95: {
            Object item;
            Instant instant;
            ItemStack stack;
            String str;
            Instant instant2;
            label89: {
               label96: {
                  item = IntrinsicsKt.getCOROUTINE_SUSPENDED();
                  switch (this.label) {
                     case 0:
                        ResultKt.throwOnFailure(obj);
                        NebulaChatLogger.valueWithDefaults("/questlog", false, 2, null);
                        instant = KotlinStdlib.instantPlus(System.INSTANCE.now(), this.timestamp);
                        break;
                     case 1:
                        instant = (Instant)this.state;
                        ResultKt.throwOnFailure(obj);
                        break;
                     case 2:
                        instant = (Instant)this.state;
                        ResultKt.throwOnFailure(obj);
                        break label96;
                     case 3:
                        instant2 = (Instant)this.fallbackState;
                        str = (String)this.altState;
                        stack = (ItemStack)this.secondaryState;
                        instant = (Instant)this.state;
                        ResultKt.throwOnFailure(obj);
                        break label89;
                     case 4:
                        instant2 = (Instant)this.fallbackState;
                        str = (String)this.altState;
                        stack = (ItemStack)this.secondaryState;
                        instant = (Instant)this.state;
                        ResultKt.throwOnFailure(obj);
                        break label95;
                     default:
                        throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
                  }

                  while (!GalateaObjectiveTracker.INSTANCE.isActive()) {
                     if (System.INSTANCE.now().compareTo(instant) > 0) {
                        return BehaviorTreeStatus.FAILURE;
                     }

                     long secondaryTimestamp2 = this.secondaryTimestamp;
                     Continuation continuation = this;
                     this.state = instant;
                     this.label = 1;
                     if (KotlinStdlib.delayDuration(secondaryTimestamp2, continuation) == item) {
                        return item;
                     }
                  }

                  long altTimestamp2 = this.altTimestamp;
                  Continuation continuation2 = this;
                  this.state = SpillingKt.nullOutSpilledVariable(instant);
                  this.label = 2;
                  if (KotlinStdlib.delayDuration(altTimestamp2, continuation2) == item) {
                     return item;
                  }
               }

               stack = MinecraftAccessor.getPlayer().containerMenu.getSlot(50).getItem();
               str = StringsKt.trim(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())).toString();
               if (!Objects.equals(str, "Completed Quests")) {
                  GalateaObjectiveTracker.INSTANCE.setSecondaryActive(true);
                  break label95;
               }

               MinecraftAccessor.getInstance()
                  .gameMode
                  .handleContainerInput(
                     MinecraftAccessor.getPlayer().containerMenu.containerId, 50, 0, ContainerInput.PICKUP, MinecraftAccessor.getPlayer()
                  );
               instant2 = KotlinStdlib.instantPlus(System.INSTANCE.now(), this.timestamp);
            }

            while (!GalateaObjectiveTracker.INSTANCE.isSecondaryActive()) {
               if (System.INSTANCE.now().compareTo(instant2) > 0) {
                  return BehaviorTreeStatus.FAILURE;
               }

               long secondaryTimestamp3 = this.secondaryTimestamp;
               Continuation continuation3 = this;
               this.state = SpillingKt.nullOutSpilledVariable(instant);
               this.secondaryState = SpillingKt.nullOutSpilledVariable(stack);
               this.altState = SpillingKt.nullOutSpilledVariable(str);
               this.fallbackState = instant2;
               this.label = 3;
               if (KotlinStdlib.delayDuration(secondaryTimestamp3, continuation3) == item) {
                  return item;
               }
            }

            long altTimestamp3 = this.altTimestamp;
            Continuation continuation4 = this;
            this.state = SpillingKt.nullOutSpilledVariable(instant);
            this.secondaryState = SpillingKt.nullOutSpilledVariable(stack);
            this.altState = SpillingKt.nullOutSpilledVariable(str);
            this.fallbackState = SpillingKt.nullOutSpilledVariable(instant2);
            this.label = 4;
            if (KotlinStdlib.delayDuration(altTimestamp3, continuation4) == item) {
               return item;
            }
         }

         SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
         return BehaviorTreeStatus.SUCCESS;
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((BehaviorTreeBlackboard)obj, (Continuation)obj2);
      }

      public QuestlogTask(long timestamp2, long secondaryTimestamp2, long altTimestamp2, Continuation continuation) {
         super(2, continuation);
         this.timestamp = timestamp2;
         this.secondaryTimestamp = secondaryTimestamp2;
         this.altTimestamp = altTimestamp2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new BehaviorTreeQuestActions.QuestlogTask(this.timestamp, this.secondaryTimestamp, this.altTimestamp, continuation);
      }

      public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
         return ((BehaviorTreeQuestActions.QuestlogTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
      }
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               return Boolean.valueOf(GalateaObjectiveTracker.INSTANCE.isActive());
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
         return new BehaviorTreeQuestActions.AsyncTask(continuation);
      }

      public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
         return ((BehaviorTreeQuestActions.AsyncTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
      }
   }

   public static final class SecondaryAsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final String text;
      public final int count;

      public final Object invokeCoroutine(BehaviorTreeBlackboard behaviorTreeBlackboard, Continuation continuation) {
         return ((BehaviorTreeQuestActions.SecondaryAsyncTask)this.create(behaviorTreeBlackboard, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               Integer intVal = GalateaObjectiveTracker.INSTANCE.resolveEntriesMap(this.text);
               return Boolean.valueOf(intVal != null && intVal >= this.count || GalateaObjectiveTracker.INSTANCE.matchesTrackedSet(this.text));
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((BehaviorTreeBlackboard)obj, (Continuation)obj2);
      }

      public SecondaryAsyncTask(String text2, int count2, Continuation continuation) {
         super(2, continuation);
         this.text = text2;
         this.count = count2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new BehaviorTreeQuestActions.SecondaryAsyncTask(this.text, this.count, continuation);
      }
   }

    public static final class GalateaObjectiveTracker {
       public static final GalateaObjectiveTracker INSTANCE = new GalateaObjectiveTracker();
       public static boolean active;
       public static boolean secondaryActive;
       public static final HashMap entriesMap = new HashMap();
       public static final HashSet trackedSet = new HashSet();

       @Subscribe
       public final void onReceive(ChatEvent.Receive receive) {
          String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
          CharSequence text2 = str;
          String[] strs = new String[]{"OBJECTIVE COMPLETE", "QUEST COMPLETE", "NEW OBJECTIVE"};
          if (NebulaRuntime.valueWithDefaults(text2, strs, false, 2, null)) {
             Iterable siblings = receive.getMessage().getSiblings();
             Collection list = new ArrayList();

             for (Object item : siblings) {
                Component component = (Component)item;
                HoverEvent hoverEvent = component.getStyle().getHoverEvent();
                if (hoverEvent != null) {
                   HoverEvent hoverEvent2 = hoverEvent;
                   list.add(hoverEvent2);
                }
             }

             Iterable iterable = (List)list;
             list = new ArrayList();

             for (Object item2 : iterable) {
                if (item2 instanceof ShowText) {
                   list.add(item2);
                }
             }

             Iterable iterable2 = (List)list;

             for (Object item3 : iterable2) {
                ShowText showText = (ShowText)item3;
                String text3 = NebulaRuntime.parseTextSecondary(showText.value().getString());
                String text4 = StringsKt.trim(
                      KotlinStringUtils.substringBefore(KotlinStdlib.substringAfter(text3, "Quest: ", null, 2), "\n")
                   )
                   .toString();
                CharSequence text5 = text3;
                int idx = 0;

                for (int i = 0; i < text5.length(); i++) {
                   char ch = text5.charAt(i);
                   if (ch == 10004) {
                      idx++;
                   }
                }

                entriesMap.put(text4, idx);
                NebulaChatLogger.logText("Set Quest: " + text4 + " to level " + idx);
                if (!KotlinStdlib.containsChar(text3, '\u2716', false, 2)) {
                   trackedSet.add(text4);
                   NebulaChatLogger.logText("Set Quest: " + text4 + " as completed");
                }
             }
          }
       }

       public final Integer resolveEntriesMap(String str) {
          return (Integer)entriesMap.get(str);
       }

       public final void setSecondaryActive(boolean flag) {
          secondaryActive = flag;
       }

       public final boolean isSecondaryActive() {
          return secondaryActive;
       }

       public final boolean matchesTrackedSet(String str) {
          return trackedSet.contains(str);
       }

       @Subscribe
       public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
          if (inventoryOpened.getInventory().getText().startsWith("Quest Log")) {
             String text = inventoryOpened.getInventory().getText();
             if (Objects.equals(text, "Quest Log")) {
                active = true;
                Map lookupMap = inventoryOpened.getInventory().getLookupMap();
                Map map = new LinkedHashMap();

                for (Entry entry : ((Iterable<java.util.Map.Entry>)(lookupMap.entrySet()))) {
                   int idx = ((Number)entry.getKey()).intValue();
                   ItemStack value = (ItemStack)entry.getValue();
                   if (idx >= 10 && idx <= 45 && !value.isEmpty()) {
                      map.put(entry.getKey(), entry.getValue());
                   }
                }

                Collection values = map.values();
                Iterable iterable = values;

                for (Object item : iterable) {
                   ItemStack stack = (ItemStack)item;
                   String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString())).toString();
                   Iterable iterable2 = SkyBlockItemUtils.resolveItems(stack);
                   int index;
                   if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                      index = 0;
                   } else {
                      int index2 = 0;

                      for (Object item2 : iterable2) {
                         String text2 = (String)item2;
                         if (text2.contains("\u2714")) {
                            if (++index2 < 0) {
                               CollectionsKt.throwCountOverflow();
                            }
                         }
                      }

                      index = index2;
                   }

                   int index3 = index;
                   entriesMap.put(str, index3);
                }
             } else if (Objects.equals(text, "Quest Log (Completed)")) {
                secondaryActive = true;
                Map lookupMap2 = inventoryOpened.getInventory().getLookupMap();
                Map map2 = new LinkedHashMap();

                for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(lookupMap2.entrySet()))) {
                   int index4 = ((Number)entry2.getKey()).intValue();
                   ItemStack value2 = (ItemStack)entry2.getValue();
                   if (index4 >= 10 && index4 <= 45 && !value2.isEmpty()) {
                      map2.put(entry2.getKey(), entry2.getValue());
                   }
                }

                Collection values2 = map2.values();
                Iterable iterable3 = values2;

                for (Object item3 : iterable3) {
                   ItemStack stack2 = (ItemStack)item3;
                   trackedSet.add(StringsKt.trim(NebulaRuntime.parseTextSecondary(stack2.getHoverName().getString())).toString());
                }
             }
          }
       }

       public final boolean isActive() {
          return active;
       }
    }
}
