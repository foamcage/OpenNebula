package zip.nebula.client.feature.economy.auction;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CancellationException;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import kotlinx.coroutines.CoroutineScope;
import kotlinx.coroutines.Job;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SubTaskBase;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SignInputHelper;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;

public final class FetchNovaTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final List items;
      public final int count;
      public final Function1 handler;
      public final List secondaryItems;

      public FetchNovaTask(List items2, int count2, Function1 handler2, List secondaryItems2, Continuation continuation) {
         super(2, continuation);
         this.items = items2;
         this.count = count2;
         this.handler = handler2;
         this.secondaryItems = secondaryItems2;
      }

      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      @Override
      public final Object invokeSuspend(Object obj) {
         Object cancellationException;
         label55: {
            label42: {
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);

                     try {
                        List items2 = this.items;
                        Continuation continuation = this;
                        this.label = 1;
                        cancellationException = BazaarPriceService.INSTANCE.executeAsync(items2, continuation);
                     } catch (CancellationException ex) {
                        cancellationException = ex;
                        break label55;
                     } catch (Exception ex2) {
                        cancellationException = ((ex2));
                        break label42;
                     }

                     if (cancellationException == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     try {
                        ResultKt.throwOnFailure(obj);
                        cancellationException = obj;
                        break;
                     } catch (CancellationException ex3) {
                        cancellationException = ex3;
                        break label55;
                     } catch (Exception ex4) {
                        cancellationException = ((ex4));
                        break label42;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               try {
                  List list = (List)cancellationException;
                  NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> FetchNovaTask.updateCount(this.count, this.items, list, this.handler, this.secondaryItems)));
                  return Unit.INSTANCE;
               } catch (CancellationException ex5) {
                  cancellationException = ex5;
                  break label55;
               } catch (Exception ex6) {
                  cancellationException = ((ex6));
               }
            }

            Exception ex7 = ((CancellationException) cancellationException);
            NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> FetchNovaTask.updateCount(this.count, ex7)));
            return Unit.INSTANCE;
         }

         CancellationException cancellationException2 = ((CancellationException) cancellationException);
         throw cancellationException2;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new FetchNovaTask(this.items, this.count, this.handler, this.secondaryItems, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((FetchNovaTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void updateCount(int idx, List list, List list2, Function1 callback, List list3) {
         if (AuctionListingManager.INSTANCE.isRunning() && AuctionListingManager.getSecondaryCount() == idx) {
            AuctionListingManager.setActiveJob(null);
            AuctionListingManager.setSecondaryTimestamp(System.currentTimeMillis());
            Iterable iterable = CollectionsKt.zip(list, list2);

            for (Object item : iterable) {
               Pair pair = (Pair)item;
               ItemStack stack = (ItemStack)pair.component1();
               BazaarPriceService.SecondaryStateSnapshot secondaryStateSnapshot = (BazaarPriceService.SecondaryStateSnapshot)pair.component2();
               AuctionListingManager.getAltEntriesList().add(new AuctionListingManager.ItemEntry(stack, secondaryStateSnapshot, AuctionListingManager.getSecondaryTimestamp()));
            }

            iterable = list3;
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item2 : iterable) {
               ItemStack stack2 = (ItemStack)item2;
               AuctionListingManager.ItemEntry itemEntry = AuctionListingManager.resolveEntryAlt(AuctionListingManager.INSTANCE, stack2);
               list4.add(itemEntry != null ? itemEntry.getEntry() : null);
            }

            callback.invoke((List)list4);
         }
      }

      public static final void updateCount(int idx, Exception ex) {
         if (AuctionListingManager.INSTANCE.isRunning() && AuctionListingManager.getSecondaryCount() == idx) {
            AuctionListingManager.updateAuctionListing(AuctionListingManager.INSTANCE, "Could not fetch Nova prices: " + ex.getMessage());
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }
   }
