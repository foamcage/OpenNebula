package zip.nebula.client.feature.farming;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.ContinuationImpl;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.jvm.functions.Function2;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlinx.coroutines.CancellableContinuation;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.ChatEvents.TabListUpdateEvent;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.visitor.VisitorOfferRequirements;
import zip.nebula.client.feature.farming.visitor.VisitorOfferState;
import zip.nebula.client.feature.farming.visitor.VisitorRarityTier;
import zip.nebula.client.feature.farming.visitor.VisitorRewardModel;
public final class VisitorMenuParser {
   public static final VisitorMenuParser INSTANCE = new VisitorMenuParser();
   public static final Regex MATCH_PATTERN = new Regex("^(?<name>[A-Za-z'`\\s]+) x(?<amount>[0-9,.]+)$");
   public static final Regex MATCH_PATTERN_PRIMARY = new Regex("^(?:\\+(?<amount>[0-9,.]+k?) )?(?<name>.+?)(?: x(?<count>[0-9,]+))?$");
   public static final Map lookupMap = new LinkedHashMap();
   public static boolean enabled = true;
   public static boolean enabledPrimary = true;
   public static VisitorRewardModel visitorRewardModel;
   public static boolean enabledSecondary;
   public static String label;

   private void applyVisitorRewardModel(VisitorRewardModel visitorRewardModel2, ItemStack stack) {
      Map map = new LinkedHashMap();
      Map map2 = new LinkedHashMap();
      List list = SkyBlockItemUtils.resolveItems(stack);
      if (!list.isEmpty()) {
         boolean flag = false;
         boolean matched = false;

         for (String str : ((Iterable<java.lang.String>)(list))) {
            String text = StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString();
            if (!text.contains("Items Required")
               && !text.contains("Rewards")) {
               if (matched) {
                  if (text.contains("Click to give!")) {
                     visitorRewardModel2.setEnabled(true);
                     visitorRewardModel2.setNEWItemEnum(VisitorOfferState.HAS_ITEMS);
                     break;
                  }
               } else if (!flag && text.length() == 0) {
                  flag = true;
               } else if (flag && text.length() == 0) {
                  matched = true;
               } else if (flag) {
                  Pair pair = this.parseText(text);
                  if (pair != null) {
                     Pair pair2 = pair;
                     String text2 = (String)pair2.component1();
                     float amount = ((Number)pair2.component2()).floatValue();
                     Float amount2 = (Float)map.get(text2);
                     Float amount3 = (amount2 != null ? amount2 : 0.0F) + amount;
                     map.put(text2, amount3);
                  }
               } else if (!text.contains("x") && text.length() > 0) {
                  VisitorRewardModel.Item item;
                  label101: {
                     item = (VisitorRewardModel.Item)visitorRewardModel2.getPrice().get(text);
                     if (item != null) {
                        item = VisitorRewardModel.Item.copyWithDefaults(item, null, null, 0.0, 1, 7, null);
                        if (item != null) {
                           break label101;
                        }
                     }

                     item = new VisitorRewardModel.Item(text, "", Double.POSITIVE_INFINITY, 1);
                  }

                  VisitorRewardModel.Item item2 = item;
                  map2.put(text, item2);
               } else {
                  MatchResult match = KotlinStringUtils.regexFind(MATCH_PATTERN, text);
                  if (match != null) {
                     String text3;
                     VisitorRewardModel.Item item3;
                     label108: {
                        text3 = (String)match.getGroupValues().get(1);
                        int idx = Integer.parseInt(
                           ((String)match.getGroupValues().get(2)).replace(",", "")
                        );
                        item3 = (VisitorRewardModel.Item)visitorRewardModel2.getPrice().get(text3);
                        if (item3 != null) {
                           item3 = VisitorRewardModel.Item.copyWithDefaults(item3, null, null, 0.0, idx, 7, null);
                           if (item3 != null) {
                              break label108;
                           }
                        }

                        item3 = new VisitorRewardModel.Item(text3, "", Double.POSITIVE_INFINITY, idx);
                     }

                     VisitorRewardModel.Item item4 = item3;
                     map2.put(text3, item4);
                  }
               }
            }
         }

         visitorRewardModel2.setPrice(map2);
         visitorRewardModel2.setAmount(map);
      }
   }


   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
      if (!lookupMap.isEmpty() && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN) {
         Iterator it = lookupMap.entrySet().iterator();

         while (it.hasNext()) {
            VisitorRewardModel value = (VisitorRewardModel)((Entry)it.next()).getValue();
            LivingEntity entity = value.getEntity();
            if (entity != null) {
               LivingEntity livingEntity = entity;
               if (MinecraftAccessor.getLevel().getEntity(livingEntity.getId()) != null) {
                  Color color = switch (value.getNEWItemEnum()) {
                     case NEW -> Color.YELLOW;
                     case HAS_ITEMS -> Color.BLUE;
                     case ACCEPTED -> Color.GREEN;
                     case REFUSED -> Color.RED;
                     case IGNORED -> Color.GRAY;
                     default -> throw new NoWhenBranchMatchedException();
                  };
                  Color color2 = ColorUtil.withAlpha(color, 160);
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE,
                     render3DEvent,
                     MobHeadTextureUtil.resolveBoundsForEntity(livingEntity, render3DEvent.getTickDelta()),
                     ColorUtil.withAlpha(color2, 80),
                     color2,
                     0.0,
                     false,
                     false,
                     56,
                     null
                  );
                  double distanceAlt = value.getDistanceAlt();
                  if (!Double.isNaN(distanceAlt) && !Double.isInfinite(distanceAlt) && !(distanceAlt <= 0.0) && !(distanceAlt >= Double.MAX_VALUE)) {
                     WorldRender3D.handleWorldRender(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        MobHeadTextureUtil.resolveVecForEntity(livingEntity, render3DEvent.getTickDelta()).add(0.0, (double)livingEntity.getBbHeight() + 1.75, 0.0),
                        NebulaChatLogger.resolveLabelComponent("Cost: " + distanceAlt),
                        color2,
                        false,
                        0.0,
                        false,
                        0.0F,
                        null,
                        248,
                        null
                     );
                  }
               }
            }
         }
      }
   }

   public static void setLabel(String str) {
      label = str;
   }

   public final void setVisitorRewardModel(VisitorRewardModel visitorRewardModel2) {
      visitorRewardModel = visitorRewardModel2;
      enabledSecondary = false;
   }

   public final Map getLookupMap() {
      return lookupMap;
   }

   private final Object computeNativeItems(List list, List list2, Continuation continuation) {
      kotlinx.coroutines.CancellableContinuationImpl cancellable = new kotlinx.coroutines.CancellableContinuationImpl(IntrinsicsKt.intercepted(continuation), 1);
      cancellable.initCancellability();
      byte[] payload = new zip.nebula.client.network.packet.TelemetryPackets.StringListsPayload(list, list2).getFlagByte();
      zip.nebula.client.network.ws.BackendRpcClient.INSTANCE.sendRpcRequest((short)10, payload, new VisitorMenuParser.ComposeBlock(cancellable));
      Object result = cancellable.getResult();
      if (result == IntrinsicsKt.getCOROUTINE_SUSPENDED()) {
         kotlin.coroutines.jvm.internal.DebugProbesKt.probeCoroutineSuspended(continuation);
      }

      return result;
   }

   private void updateState() {
      boolean flag = false;
      int idx = 0;
      int index = 0;
      int index2 = 0;
      Map map = new LinkedHashMap();
      List currentDisplayComponents = TabListManager.INSTANCE.getCurrentDisplayComponents();
      Iterator it = currentDisplayComponents.iterator();
      int index3 = 0;

      while (it.hasNext()) {
         int index4 = index3++;
         Component component = (Component)it.next();
         String str = StringsKt.trim(component.getString()).toString();
         if (str.startsWith("Visitors:")) {
            int index5;
            label101: {
               flag = true;
               index2 = index4;
               MatchResult match = KotlinStringUtils.regexFind(new Regex("\\((\\d+)\\)"), str);
               if (match != null) {
                  List groups = match.getGroupValues();
                  if (groups != null) {
                     String text = (String)groups.get(1);
                     if (text != null) {
                        Integer parsedInt = StringsKt.toIntOrNull(text);
                        if (parsedInt != null) {
                           index5 = parsedInt;
                           break label101;
                        }
                     }
                  }
               }

               index5 = 0;
            }

            idx = index5;
         } else if (flag) {
            if (str.contains("Next Visitor") || str.length() == 0 || index >= idx) {
               break;
            }

            TextColor color = component.getStyle().getColor();
            Integer intVal = color != null ? color.getValue() : null;
            if (intVal == null && !component.getSiblings().isEmpty()) {
               for (Component getSibling : component.getSiblings()) {
                  color = getSibling.getStyle().getColor();
                  Integer intVal2 = color != null ? color.getValue() : null;
                  if (intVal2 != null) {
                     intVal = intVal2;
                     break;
                  }
               }
            }

            VisitorRarityTier visitorRarityTier = VisitorRarityTier.Companion.computeVisitorRarityTier(intVal);
            if (visitorRarityTier != null && str.length() > 0) {
               String text2 = StringsKt.removeSuffix(StringsKt.trim(str).toString(), " NEW!");
               map.put(text2, lookupMap.getOrDefault(text2, new VisitorRewardModel(text2, visitorRarityTier)));
               index++;
            }
         }
      }

      int count = currentDisplayComponents.size();
      enabled = index2 + idx + 1 <= count;
      Set set = SetsKt.minus(lookupMap.keySet(), map.keySet());
      if (!set.isEmpty()) {
         lookupMap.keySet().removeAll(set);
      }

      lookupMap.putAll(map);
   }

   public final boolean isEnabled() {
      return enabled;
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (lookupMap.keySet().contains(inventoryOpened.getInventory().getText())) {
         ItemStack stack = (ItemStack)inventoryOpened.getInventory().getLookupMap().get(29);
         if (stack != null) {
            ItemStack stack2 = stack;
            if (stack2.getHoverName().getString().contains("Accept Offer")) {
               stack = (ItemStack)inventoryOpened.getInventory().getLookupMap().get(33);
               if (stack != null) {
                  ItemStack stack3 = stack;
                  if (stack3.getHoverName().getString().contains("Refuse Offer")) {
                     VisitorRewardModel visitorRewardModel2 = (VisitorRewardModel)lookupMap.get(inventoryOpened.getInventory().getText());
                     if (visitorRewardModel2 != null) {
                        VisitorRewardModel visitorRewardModel3 = visitorRewardModel2;
                        this.applyVisitorRewardModel(visitorRewardModel3, stack2);
                     }
                  }
               }
            }
         }
      }
   }

   private void updateStatePrimary() {
      if (!lookupMap.isEmpty() && MinecraftAccessor.getLevel() != null) {
         Iterator it = lookupMap.entrySet().iterator();

         while (it.hasNext()) {
            VisitorRewardModel value = (VisitorRewardModel)((Entry)it.next()).getValue();
            if (value.getEntity() == null) {
               Iterable iterable = MinecraftAccessor.getLevel().entitiesForRendering();
               Collection list = new ArrayList();

               for (Object item : iterable) {
                  if (item instanceof ArmorStand) {
                     list.add(item);
                  }
               }

               iterable = (List)list;
               list = new ArrayList();

               for (Object item2 : iterable) {
                  boolean matched;
                  label156: {
                     ArmorStand armorStand = (ArmorStand)item2;
                     if (armorStand.hasCustomName()) {
                        Component customName = armorStand.getCustomName();
                        if (Objects.equals(customName != null ? customName.getString() : null, value.getName())) {
                           Component customName2 = armorStand.getCustomName();
                           if (customName2 == null) {
                              matched = false;
                              break label156;
                           }

                           Component component = customName2;
                           TextColor color = component.getStyle().getColor();
                           Integer intVal = color != null ? color.getValue() : null;
                           if (intVal == null && !component.getSiblings().isEmpty()) {
                              for (Component getSibling : component.getSiblings()) {
                                 TextColor color2 = getSibling.getStyle().getColor();
                                 Integer intVal2 = color2 != null ? color2.getValue() : null;
                                 if (intVal2 != null) {
                                    intVal = intVal2;
                                    break;
                                 }
                              }
                           }

                           matched = VisitorRarityTier.Companion.computeVisitorRarityTier(intVal) != null;
                           break label156;
                        }
                     }

                     matched = false;
                  }

                  if (matched) {
                     list.add(item2);
                  }
               }

               List list2 = (List)list;
               if (list2.isEmpty()) {
                  continue;
               }

               ArmorStand armorStand2 = (ArmorStand)CollectionsKt.first(list2);
               Iterable iterable2 = MinecraftAccessor.getLevel().entitiesForRendering();
               Collection list3 = new ArrayList();

               for (Object item3 : iterable2) {
                  if (item3 instanceof LivingEntity) {
                     list3.add(item3);
                  }
               }

               Iterable iterable3 = (List)list3;
               list3 = new ArrayList();

               for (Object item4 : iterable3) {
                  LivingEntity livingEntity = (LivingEntity)item4;
                  if (!(livingEntity instanceof ArmorStand) && WorldUtils.horizontalDistance(livingEntity.position(), armorStand2.position()) < 0.4) {
                     list3.add(item4);
                  }
               }

               Iterable iterable4 = (List)list3;
               Iterator it2 = iterable4.iterator();
               Object obj;
               if (!it2.hasNext()) {
                  obj = null;
               } else {
                  Object item5 = it2.next();
                  if (!it2.hasNext()) {
                     obj = item5;
                  } else {
                     LivingEntity livingEntity2 = (LivingEntity)item5;
                     double horizDist = WorldUtils.horizontalDistance(livingEntity2.position(), armorStand2.position());

                     do {
                        Object item6 = it2.next();
                        LivingEntity livingEntity3 = (LivingEntity)item6;
                        double horizDist2 = WorldUtils.horizontalDistance(livingEntity3.position(), armorStand2.position());
                        if (Double.compare(horizDist, horizDist2) > 0) {
                           item5 = item6;
                           horizDist = horizDist2;
                        }
                     } while (it2.hasNext());

                     obj = item5;
                  }
               }

               obj = obj;
               if ((LivingEntity)obj == null) {
                  continue;
               }

               LivingEntity livingEntity4 = (LivingEntity)obj;
               value.setEntity(livingEntity4);
            }

            if (MinecraftAccessor.getLevel().getEntity(value.getEntity().getId()) == null) {
               value.setEntity(null);
            }
         }
      }
   }

   static {
      setLabel(null);
   }

   public final Object computeNativeVisitorRewardModel(VisitorRewardModel visitorRewardModel2, Continuation continuation) {
      VisitorMenuParser.DistanceTask task;
      if (continuation instanceof VisitorMenuParser.DistanceTask distanceTask
         && (distanceTask.coroutineLabel & Integer.MIN_VALUE) != 0) {
         distanceTask.coroutineLabel -= Integer.MIN_VALUE;
         task = distanceTask;
      } else {
         task = new VisitorMenuParser.DistanceTask(this, continuation);
      }

      Object result = task.result;
      Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
      Map lookupMapAlt;
      List requiredItems;
      List rewardLookupKeys;
      double copperAmount;
      switch (task.coroutineLabel) {
         case 0:
            ResultKt.throwOnFailure(result);
            visitorRewardModel2.setDistance(Double.NaN);
            visitorRewardModel2.setLookupMap(MapsKt.emptyMap());
            lookupMapAlt = visitorRewardModel2.getLookupMapAlt();
            Float copper = (Float)visitorRewardModel2.getAmount().get("Copper");
            copperAmount = copper != null ? (double)copper.floatValue() : 0.0;
            if (visitorRewardModel2.getPrice().isEmpty() && lookupMapAlt.isEmpty() && !(copperAmount > 0.0)) {
               Float coinsOnly = (Float)visitorRewardModel2.getAmount().get("Coins");
               visitorRewardModel2.setDistance(coinsOnly != null ? (double)coinsOnly.floatValue() : 0.0);
               return kotlin.coroutines.jvm.internal.Boxing.boxBoolean(true);
            }

            requiredItems = CollectionsKt.toList(visitorRewardModel2.getPrice().values());
            List baseRewardKeys = CollectionsKt.toList(lookupMapAlt.keySet());
            rewardLookupKeys = copperAmount > 0.0 ? CollectionsKt.plus(baseRewardKeys, "Copper") : baseRewardKeys;
            List requiredNames = new ArrayList(CollectionsKt.collectionSizeOrDefault(requiredItems, 10));
            for (Object itemObj : requiredItems) {
               requiredNames.add(((VisitorRewardModel.Item)itemObj).getName());
            }

            task.coroutineSlot = visitorRewardModel2;
            task.coroutineSlotPrimary = lookupMapAlt;
            task.coroutineSlotSecondary = requiredItems;
            task.coroutineSlotFallback = rewardLookupKeys;
            task.distance = copperAmount;
            task.coroutineLabel = 1;
            result = this.computeNativeItems(requiredNames, rewardLookupKeys, task);
            if (result == coroutineSuspended) {
               return coroutineSuspended;
            }
            break;
         case 1:
            copperAmount = task.distance;
            rewardLookupKeys = (List)task.coroutineSlotFallback;
            requiredItems = (List)task.coroutineSlotSecondary;
            lookupMapAlt = (Map)task.coroutineSlotPrimary;
            visitorRewardModel2 = (VisitorRewardModel)task.coroutineSlot;
            ResultKt.throwOnFailure(result);
            break;
         default:
            throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
      }

      VisitorOfferRequirements offerReqs = (VisitorOfferRequirements)result;
      if (offerReqs == null) {
         return kotlin.coroutines.jvm.internal.Boxing.boxBoolean(requiredItems.isEmpty());
      }

      for (Object pairObj : CollectionsKt.zip(requiredItems, offerReqs.getItems())) {
         Pair pair = (Pair)pairObj;
         VisitorRewardModel.Item item = (VisitorRewardModel.Item)pair.component1();
         VisitorOfferRequirements.VisitorRequiredItem reqItem = (VisitorOfferRequirements.VisitorRequiredItem)pair.component2();
         if (reqItem.getLabel().length() > 0) {
            item.setPrice(reqItem.getDistance());
            item.setHypixelId(reqItem.getLabel());
         }
      }

      Map rewardPrices = MapsKt.toMap(CollectionsKt.zip(rewardLookupKeys, offerReqs.getItemsPrimary()));
      Set rewardKeySet = lookupMapAlt.keySet();
      Map resolvedLookup = new LinkedHashMap(kotlin.ranges.RangesKt.coerceAtLeast(MapsKt.mapCapacity(CollectionsKt.collectionSizeOrDefault(rewardKeySet, 10)), 16));
      for (Object keyObj : rewardKeySet) {
         String key = (String)keyObj;
         Double p = (Double)rewardPrices.get(key);
         double validPrice = p != null && Double.isFinite(p) && p >= 0.0 ? p : Double.NaN;
         resolvedLookup.put(key, kotlin.coroutines.jvm.internal.Boxing.boxDouble(validPrice));
      }

      visitorRewardModel2.setLookupMap(resolvedLookup);
      Float coins = (Float)visitorRewardModel2.getAmount().get("Coins");
      double totalReward = coins != null ? (double)coins.floatValue() : 0.0;
      for (Object entryObj : lookupMapAlt.entrySet()) {
         Entry entry = (Entry)entryObj;
         String key = (String)entry.getKey();
         float qty = ((Number)entry.getValue()).floatValue();
         double unitPrice = ((Number)MapsKt.getValue(visitorRewardModel2.getLookupMap(), key)).doubleValue();
         if (!Double.isFinite(unitPrice)) {
            totalReward = Double.NaN;
            break;
         }

         totalReward += (double)qty * unitPrice;
      }

      if (Double.isFinite(totalReward) && copperAmount > 0.0) {
         Double copperPrice = (Double)rewardPrices.get("Copper");
         if (copperPrice != null && Double.isFinite(copperPrice) && copperPrice >= 0.0) {
            totalReward += copperAmount * copperPrice;
         } else {
            totalReward = Double.NaN;
         }
      }

      visitorRewardModel2.setDistance(totalReward);
      return kotlin.coroutines.jvm.internal.Boxing.boxBoolean(true);
   }

   @Subscribe
   public final void onEnd(ClientTickEvent.End end) {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GARDEN) {
         if (enabledPrimary) {
            enabledPrimary = false;
            this.updateState();
         }

         this.updateStatePrimary();
      }
   }

   @Subscribe
   public final void onTabListUpdateEvent(TabListUpdateEvent tabListUpdateEvent) {
      if (tabListUpdateEvent.isState()) {
         enabledPrimary = true;
      }
   }

   public final Pair parseText(String str) {
      Object match = KotlinStringUtils.regexFind(MATCH_PATTERN_PRIMARY, StringsKt.trim(NebulaRuntime.parseTextSecondary(str)).toString());
      if (match == null) {
         return null;
      } else {
         MatchResult match2 = ((MatchResult) match);
         Object text = match2.getGroupValues().get(1);
         if (((CharSequence) text).length() == 0) {
            Object text2 = match2.getGroupValues().get(3);
            if (((CharSequence) text2).length() == 0) {
               match = (("1"));
            } else {
               match = ((text2));
            }

            match = (((match)));
         } else {
            match = ((text));
         }

         Object text3 = (match);
         int idx = ((String) text3).contains("k") ? 1000 : 1;
         Float amount = StringsKt.toFloatOrNull(
            (KotlinStdlib.replaceString(((String) text3), "k", "", false, 4)).replace(",", "")
         );
         if (amount != null) {
            float amount2 = amount * (float)idx;
            return Math.abs(amount2) <= Float.MAX_VALUE && !(amount2 <= 0.0F) ? TuplesKt.to(match2.getGroupValues().get(2), amount2) : null;
         } else {
            return null;
         }
      }
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      if (visitorRewardModel != null) {
         VisitorRewardModel visitorRewardModel2 = visitorRewardModel;
         String str = NebulaRuntime.parseTextSecondary(receive.getMessage().getString());
         if (str.startsWith("OFFER ACCEPTED with " + visitorRewardModel2.getName() + " (")) {
            visitorRewardModel2.setAmount(MapsKt.emptyMap());
            enabledSecondary = true;
            MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
            if (activeMacro != null) {
               MacroStatsTracker sessionStats = activeMacro.getSessionStats();
               if (sessionStats != null) {
                  MacroStatsTracker.NamedEntry text = sessionStats.getText("Visitors Served");
                  if (text != null) {
                     text.applyDistance(1.0);
                  }
               }
            }
         } else if (enabledSecondary) {
            if (str.startsWith("    ") && !StringsKt.isBlank(str)) {
               Pair pair = this.parseText(str);
               if (pair != null) {
                  Pair pair2 = pair;
                  String text2 = (String)pair2.component1();
                  float amount = ((Number)pair2.component2()).floatValue();
                  Float amount2 = (Float)visitorRewardModel2.getAmount().get(text2);
                  visitorRewardModel2.setAmount(MapsKt.plus(visitorRewardModel2.getAmount(), TuplesKt.to(text2, (amount2 != null ? amount2 : 0.0F) + amount)));
               }
            } else if (StringsKt.isBlank(str) && !visitorRewardModel2.getAmount().isEmpty()) {
               visitorRewardModel = null;
               enabledSecondary = false;
               MacroBase activeMacro2 = MacroLifecycleManager.INSTANCE.getActiveMacro();
               if (activeMacro2 != null) {
                  MacroStatsTracker sessionStats2 = activeMacro2.getSessionStats();
                  if (sessionStats2 != null) {
                     MacroStatsTracker macroStatsTracker = sessionStats2;
                     Map lookupMapAlt = visitorRewardModel2.getLookupMapAlt();

                     for (Entry entry : ((Iterable<java.util.Map.Entry>)(lookupMapAlt.entrySet()))) {
                        String key = (String)entry.getKey();
                        float amount3 = ((Number)entry.getValue()).floatValue();
                        macroStatsTracker.getText("Visitor Item: " + key).applyDistance((double)amount3);
                     }

                     NebulaChatLogger.logText(
                        VisitorsMacroFeature.INSTANCE.getMacroName(), "Received rewards from " + visitorRewardModel2.getName() + ": " + visitorRewardModel2.getAmount()
                     );
                     CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new VisitorMenuParser.RewardPricingTask(visitorRewardModel2, macroStatsTracker, null));
                     return;
                  }
               }
            }
         }
      }
   }

   public static final class DistanceTask extends ContinuationImpl {
      public Object coroutineSlot;
      public Object coroutineSlotPrimary;
      public Object coroutineSlotSecondary;
      public Object coroutineSlotFallback;
      public double distance;
      public Object result;
      public final VisitorMenuParser this$0;
      public int coroutineLabel;

      public DistanceTask(VisitorMenuParser this0, Continuation continuation) {
         super(continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object result2) {
         this.result = result2;
         this.coroutineLabel |= Integer.MIN_VALUE;
         return this.this$0.computeNativeVisitorRewardModel(null, this);
      }
   }

   

   public static final class RewardPricingTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object coroutineSlot;
      public int label;
      public Object receiver;
      public final VisitorRewardModel visitorRewardModel;
      public final MacroStatsTracker mACROREOCCURRINGSTATS;

      public RewardPricingTask(VisitorRewardModel visitorRewardModel2, MacroStatsTracker mACROREOCCURRINGSTATS2, Continuation continuation) {
         super(2, continuation);
         this.visitorRewardModel = visitorRewardModel2;
         this.mACROREOCCURRINGSTATS = mACROREOCCURRINGSTATS2;
      }

      // $VF: Handled exception range with multiple entry points by splitting it
      // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
      @Override
      public final Object invokeSuspend(Object obj) {
         Object item;
         label42: {
            Object ex;
            label41: {
               CoroutineScope receiver2 = (CoroutineScope)this.receiver;
               Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
               switch (this.label) {
                  case 0:
                     ResultKt.throwOnFailure(obj);
                     CoroutineScope scope = receiver2;
                     VisitorRewardModel visitorRewardModel2 = this.visitorRewardModel;

                     try {
                        long val = DurationKt.toDuration(10, DurationUnit.SECONDS);
                        Function2 visitorRewardModelTask = new VisitorMenuParser.RewardPricingTask.VisitorRewardModelTask(visitorRewardModel2, null);
                        this.receiver = SpillingKt.nullOutSpilledVariable(receiver2);
                        this.coroutineSlot = SpillingKt.nullOutSpilledVariable(scope);
                        this.label = 1;
                        ex = KotlinReflectBridge.TimeoutKt_withTimeout_KLykuaI(val, visitorRewardModelTask, this);
                     } catch (Throwable throwable) {
                        ex = throwable;
                        break label41;
                     }

                     if (ex == coroutineSuspended) {
                        return coroutineSuspended;
                     }
                     break;
                  case 1:
                     boolean flag = false;
                     item = this.coroutineSlot;

                     try {
                        ResultKt.throwOnFailure(obj);
                        ex = obj;
                        break;
                     } catch (Throwable throwable2) {
                        ex = throwable2;
                        break label41;
                     }
                  default:
                     throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
               }

               try {
                  item = KotlinResultUtils.of(Boolean.valueOf((java.lang.Boolean)(ex)));
                  break label42;
               } catch (Throwable throwable3) {
                  ex = throwable3;
               }
            }

            Throwable ex2 = ((Throwable) ex);
            item = KotlinResultUtils.of(ResultKt.createFailure(ex2));
         }

         VisitorRewardModel visitorRewardModel3 = this.visitorRewardModel;
         Throwable ex3 = KotlinResultUtils.exceptionOrNull(item);
         if (ex3 != null) {
            item = ex3;
            visitorRewardModel3.setDistance(Double.NaN);
            visitorRewardModel3.setLookupMap(MapsKt.emptyMap());
            NebulaChatLogger.logText(
               VisitorsMacroFeature.INSTANCE.getMacroName(), "Reward pricing failed for " + visitorRewardModel3.getName() + ": " + ((Throwable) item).getMessage()
            );
         }

         NebulaRuntime.processCompletionCallbackSecondary(((Runnable) () -> VisitorMenuParser.RewardPricingTask.processVisitorRewardModel(this.visitorRewardModel, this.mACROREOCCURRINGSTATS)));
         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         VisitorMenuParser.RewardPricingTask rewardPricingTask = new VisitorMenuParser.RewardPricingTask(this.visitorRewardModel, this.mACROREOCCURRINGSTATS, continuation);
         rewardPricingTask.receiver = obj;
         return rewardPricingTask;
      }

      public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((VisitorMenuParser.RewardPricingTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      public static final void processVisitorRewardModel(VisitorRewardModel visitorRewardModel2, MacroStatsTracker macroStatsTracker) {
         Map lookupMapAlt = visitorRewardModel2.getLookupMapAlt();

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(lookupMapAlt.entrySet()))) {
            String key = (String)entry.getKey();
            float amount = ((Number)entry.getValue()).floatValue();
            Double value = (Double)visitorRewardModel2.getLookupMap().get(key);
            if (value != null) {
               Double value2 = value;
               double value3 = value2.doubleValue();
               value = Math.abs(value3) <= Double.MAX_VALUE ? value2 : null;
               if (value != null) {
                  value3 = value.doubleValue();
                  macroStatsTracker.getText("Visitor Item Value: " + key).applyDistance(value3 * (double)amount);
               }
            }
         }

         if (Math.abs(visitorRewardModel2.getDistance()) <= Double.MAX_VALUE && Math.abs(visitorRewardModel2.getDistanceAlt()) <= Double.MAX_VALUE) {
            macroStatsTracker.getText("Visitor Profit").applyDistance(visitorRewardModel2.getDistance() - visitorRewardModel2.getDistanceAlt());
         } else {
            macroStatsTracker.getText("Unpriced Visitor Offers").applyDistance(1.0);
            String macroName = VisitorsMacroFeature.INSTANCE.getMacroName();
            String name = visitorRewardModel2.getName();
            double distance = visitorRewardModel2.getDistance();
            double distanceAlt = visitorRewardModel2.getDistanceAlt();
            String str = name;
            NebulaChatLogger.logText(macroName, "Unpriced offer from " + str + ": item cost=" + distanceAlt + ", reward value=" + distance);
         }
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public static final class VisitorRewardModelTask extends SuspendLambda implements Function2<Object, Object, Object> {
         public int label;
         public final VisitorRewardModel visitorRewardModel;

         public VisitorRewardModelTask(VisitorRewardModel visitorRewardModel2, Continuation continuation) {
            super(2, continuation);
            this.visitorRewardModel = visitorRewardModel2;
         }

         @Override
         public final Object invokeSuspend(Object obj) {
            Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
            Object item;
            switch (this.label) {
               case 0:
                  ResultKt.throwOnFailure(obj);
                  item = VisitorMenuParser.INSTANCE;
                  VisitorRewardModel visitorRewardModel2 = this.visitorRewardModel;
                  Continuation continuation = this;
                  this.label = 1;
                  item = ((VisitorMenuParser)(item)).computeNativeVisitorRewardModel(visitorRewardModel2, continuation);
                  if (item == coroutineSuspended) {
                     return coroutineSuspended;
                  }
                  break;
               case 1:
                  ResultKt.throwOnFailure(obj);
                  item = obj;
                  break;
               default:
                  throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
            }

            return item;
         }

         @Override
         public final Continuation create(Object obj, Continuation continuation) {
            return new VisitorMenuParser.RewardPricingTask.VisitorRewardModelTask(this.visitorRewardModel, continuation);
         }

         public final Object launchCoroutine(CoroutineScope scope, Continuation continuation) {
            return ((VisitorMenuParser.RewardPricingTask.VisitorRewardModelTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
         }

         @Override
         public Object invoke(Object obj, Object obj2) {
            return this.launchCoroutine((CoroutineScope)obj, (Continuation)obj2);
         }
      }
   }

   public static final class ComposeBlock implements Function2 {
      public final CancellableContinuation cancellableContinuation;

      public ComposeBlock(CancellableContinuation cancellableContinuation2) {
         this.cancellableContinuation = cancellableContinuation2;
      }

      public final void applyCode(byte byteVal, byte[] byteVals) {
         Continuation cancellableContinuation2 = this.cancellableContinuation;
         VisitorOfferRequirements visitorOfferRequirements;
         if (byteVal == 0) {

            Object obj;
            try {
               obj = KotlinResultUtils.of(VisitorOfferRequirements.COMPANION.computeVisitorOfferRequirements(byteVals));
            } catch (Throwable throwable) {
               obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
            }

            visitorOfferRequirements = (VisitorOfferRequirements)(KotlinResultUtils.isFailure(obj) ? null : obj);
         } else {
            visitorOfferRequirements = null;
         }

         VisitorOfferRequirements visitorOfferRequirements2 = visitorOfferRequirements;
         cancellableContinuation2.resumeWith(KotlinResultUtils.of(visitorOfferRequirements2));
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         this.applyCode(((Number)obj).byteValue(), (byte[])obj2);
         return Unit.INSTANCE;
      }
   }
}
