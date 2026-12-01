package zip.nebula.client.feature.miningqol.forge;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.economy.bazaar.BazaarFailureReason;
import zip.nebula.client.feature.economy.bazaar.BazaarInstantSeller;
import zip.nebula.client.feature.economy.bazaar.BazaarOrderSide;
import zip.nebula.client.feature.economy.bazaar.BazaarSettings;
import zip.nebula.client.feature.economy.bazaar.BazaarTarget;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.mining.core.MiningStatsFetcher;
import zip.nebula.client.feature.misc.general.AutoSellFeature;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.mining.MiningQolModule;
import zip.nebula.client.network.http.BazaarPriceService;
import zip.nebula.client.network.http.SkyBlockItemApiClient;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.item.SkyblockItemIdResolver;
import zip.nebula.client.skyblock.menu.ScreenSyncTracker;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.menu.TradesMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.skyblock.wardrobe.LoadoutSwapperTask;
import zip.nebula.client.skyblock.wardrobe.WardrobeSwapperTask;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.miningqol.core.MineshaftStateTracker;

/** Extracted helper routines for {@link AutoForgeFeature}. */
final class AutoForgeTasks {
    private AutoForgeTasks() {}

    static Pair resolvePairValue(AutoForgeFeature self, long longVal) {
        zip.nebula.client.feature.mining.commissions.ForgeState forgeState2 = ForgeStateStorage.INSTANCE.getForgeState();
        if (forgeState2 != null) {
            List slots = forgeState2.getSlots();
            if (slots != null) {
                List list = slots;
                List list2 = AutoForgeFeature.collectItems(list, ForgeSlotState.RUNNING);
                List list3 = AutoForgeFeature.collectItems(list, ForgeSlotState.FINISHED);
                Iterable iterable = AutoForgeFeature.collectItems(list, ForgeSlotState.IDLE);
                Collection list4 = new ArrayList();
                for (Object item : iterable) {
                    int idx = ((Number) item).intValue();
                    if (AutoForgeFeature.INSTANCE.resolveForgeRecipe(idx) != null) {
                        list4.add(item);
                    }
                }
                iterable = (List) list4;
                ArrayList list5 = new ArrayList();
                ArrayList list6 = new ArrayList();
                for (Object item2 : iterable) {
                    int index = ((Number) item2).intValue();
                    if (AutoForgeFeature.INSTANCE.resolveAutoForge(index) > longVal) {
                        list5.add(item2);
                    } else {
                        list6.add(item2);
                    }
                }
                Pair pair = new Pair(list5, list6);
                List list7 = (List) pair.component1();
                List list8 = (List) pair.component2();
                Set set = self.collectTrackedSet();
                Iterable iterable2 = list2;
                Collection list9 = new ArrayList();
                for (Object item3 : iterable2) {
                    int index2 = ((Number) item3).intValue();
                    if (set.contains(index2 + 1)) {
                        list9.add(item3);
                    }
                }
                List list10 = (List) list9;
                if (!list10.isEmpty()) {
                    return TuplesKt.to(0L, "tab shows " + self.formatSlot(list10) + " Ready! before the expected end");
                }
                if (!list3.isEmpty() && self.shouldAutoForge()) {
                    return TuplesKt.to(0L, "finished in " + self.formatSlot(list3));
                }
                if (!list8.isEmpty()) {
                    return TuplesKt.to(0L, self.formatSlot(list8) + " idle with an item to start");
                }
                Iterator it = list2.iterator();
                Comparable comparable;
                if (!it.hasNext()) {
                    comparable = null;
                } else {
                    int index3 = ((Number) it.next()).intValue();
                    Comparable endsAt = ((ForgeSlot) list.get(index3)).getEndsAt();
                    while (it.hasNext()) {
                        int index4 = ((Number) it.next()).intValue();
                        Comparable endsAt2 = ((ForgeSlot) list.get(index4)).getEndsAt();
                        if (endsAt.compareTo(endsAt2) > 0) {
                            endsAt = endsAt2;
                        }
                    }
                    comparable = endsAt;
                }
                long val = (Long) comparable != null ? (Long) comparable : Long.MAX_VALUE;
                iterable2 = list2;
                list9 = new ArrayList();
                for (Object item4 : iterable2) {
                    int index5 = ((Number) item4).intValue();
                    if (((ForgeSlot) list.get(index5)).getEndsAt() <= val + 30000L) {
                        list9.add(item4);
                    }
                }
                List list11 = (List) list9;
                Iterator it2 = list11.iterator();
                Comparable comparable2;
                if (!it2.hasNext()) {
                    comparable2 = null;
                } else {
                    int index6 = ((Number) it2.next()).intValue();
                    int index7 = 0;
                    Comparable endsAt3 = ((ForgeSlot) list.get(index6)).getEndsAt();
                    while (it2.hasNext()) {
                        index7 = ((Number) it2.next()).intValue();
                        Comparable endsAt4 = ((ForgeSlot) list.get(index7)).getEndsAt();
                        if (endsAt3.compareTo(endsAt4) < 0) {
                            endsAt3 = endsAt4;
                        }
                    }
                    comparable2 = endsAt3;
                }
                long val2 = (Long) comparable2 != null ? (Long) comparable2 : Long.MAX_VALUE;
                Iterator it3 = list7.iterator();
                Comparable comparable3;
                if (!it3.hasNext()) {
                    comparable3 = null;
                } else {
                    int index8 = ((Number) it3.next()).intValue();
                    int index9 = 0;
                    Comparable comparable4 = AutoForgeFeature.INSTANCE.resolveAutoForge(index8);
                    while (it3.hasNext()) {
                        index9 = ((Number) it3.next()).intValue();
                        Comparable comparable5 = AutoForgeFeature.INSTANCE.resolveAutoForge(index9);
                        if (comparable4.compareTo(comparable5) > 0) {
                            comparable4 = comparable5;
                        }
                    }
                    comparable3 = comparable4;
                }
                long val3 = (Long) comparable3 != null ? (Long) comparable3 : Long.MAX_VALUE;
                if (val3 < val2) {
                    return TuplesKt.to(val3, "retrying " + KotlinStdlib.joinToString(list7, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) number -> AutoForgeFeature.formatSlotAlt(((java.lang.Number) number).intValue())), 31));
                }
                return TuplesKt.to(val2, list11.isEmpty() ? "nothing running" : KotlinStdlib.joinToString(list11, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) number -> AutoForgeFeature.formatSlot(list, ((java.lang.Number) number).intValue())), 31) + " ending");
            }
        }
        return TuplesKt.to(0L, "forge state unknown for this profile");
    }

    static void handleRecipeCraftPlanCached(AutoForgeFeature self, AutoForgeFeature.RecipeCraftPlan recipeCraftPlan2) {
        ForgeRecipe forgeRecipe2 = recipeCraftPlan2.getForgeRecipe();
        List activeItems = recipeCraftPlan2.getActiveItems();
        Iterable iterable = activeItems;
        Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
        for (Object item : iterable) {
            AutoForgeFeature.IngredientQuote ingredientQuote2 = (AutoForgeFeature.IngredientQuote) item;
            list.add(RangesKt.coerceAtLeast(SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, ingredientQuote2.getLabel(), false, 2, null) - AutoForgeFeature.INSTANCE.resolveText(ingredientQuote2.getLabel()), 0));
        }
        List list2 = (List) list;
        int countSecondary = SkyBlockMenuHelper.INSTANCE.getCountSecondary();
        String activeLabel2 = forgeRecipe2.getActiveLabel();
        String str = KotlinStdlib.joinToString(CollectionsKt.getIndices(activeItems), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) number -> AutoForgeFeature.formatCharSequence(list2, activeItems, ((java.lang.Number) number).intValue())), 31);
        String text = NebulaRuntime.computeText(AutoForgeFeature.threshold);
        String text2 = str;
        NebulaChatLogger.logText("Auto Forge", activeLabel2 + ": have " + text2 + ", " + countSecondary + " free slots, purse " + text);
        Pair pair = null;
        for (int i = recipeCraftPlan2.getItems().size(); 0 < i; i--) {
            Iterable indices = CollectionsKt.getIndices(activeItems);
            Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(indices, 10));
            Iterator it = indices.iterator();
            while (it.hasNext()) {
                int idx = ((IntIterator) it).nextInt();
                list3.add(RangesKt.coerceAtLeast(((AutoForgeFeature.IngredientQuote) activeItems.get(idx)).getForgeIngredient().getCounter() * i - ((Number) list2.get(idx)).intValue(), 0));
            }
            List list4 = (List) list3;
            Iterable indices2 = CollectionsKt.getIndices(activeItems);
            double value = 0.0;
            it = indices2.iterator();
            while (it.hasNext()) {
                int index = ((IntIterator) it).nextInt();
                double value2 = ((Number) list4.get(index)).doubleValue() * ((AutoForgeFeature.IngredientQuote) activeItems.get(index)).getThreshold();
                value += value2;
            }
            double value3 = value + (double) (forgeRecipe2.getActiveLastTimestamp() * (long) i);
            double value4 = recipeCraftPlan2.getThreshold() * (double) i;
            Iterable indices3 = CollectionsKt.getIndices(activeItems);
            int index2 = 0;
            Iterator it2 = indices3.iterator();
            while (it2.hasNext()) {
                int index3 = ((IntIterator) it2).nextInt();
                int index4 = AutoForgeFeature.INSTANCE.resolveIngredientQuote((AutoForgeFeature.IngredientQuote) activeItems.get(index3), ((Number) list4.get(index3)).intValue());
                index2 += index4;
            }
            Pair pair2;
            if (value3 > value4) {
                activeLabel2 = NebulaRuntime.computeText(value3);
                str = NebulaRuntime.computeText(value4);
                String text3 = self.formatTextAlt(forgeRecipe2, i);
                String text4 = str;
                String text5 = activeLabel2;
                pair2 = TuplesKt.to("worth", "the missing materials cost " + text5 + ", more than the " + text4 + " " + text3);
            } else {
                pair2 = value3 > AutoForgeFeature.threshold ? TuplesKt.to("coins", "it costs " + NebulaRuntime.computeText(value3) + " and your purse has " + NebulaRuntime.computeText(AutoForgeFeature.threshold)) : (index2 > countSecondary ? TuplesKt.to("room", "it needs " + index2 + " free inventory slots and you have " + countSecondary) : null);
            }
            Pair pair3 = pair2;
            String text6 = "Auto Forge";
            activeLabel2 = forgeRecipe2.getActiveLabel();
            int index5 = i;
            String formatted = KotlinStdlib.joinToString(CollectionsKt.getIndices(activeItems), null, null, null, 0, null, ((kotlin.jvm.functions.Function1) number -> AutoForgeFeature.formatCharSequenceNow(list4, activeItems, ((java.lang.Number) number).intValue())), 31);
            String text7 = NebulaRuntime.computeText(value3);
            String text8 = NebulaRuntime.computeText(value4);
            int index6 = index2;
            String text9;
            if (pair3 != null) {
                String text10 = text8;
                String text11 = text7;
                String text12 = formatted;
                String text13 = activeLabel2;
                String text14 = "Auto Forge";
                String text15 = ", refused: " + pair3.getSecond();
                text6 = text14;
                activeLabel2 = text13;
                index5 = i;
                formatted = text12;
                text7 = text11;
                text8 = text10;
                index6 = index2;
                text9 = text15;
            } else {
                text9 = null;
            }
            if (text9 == null) {
                text9 = "";
            }
            String text16 = text9;
            int index7 = index6;
            String text17 = text8;
            String text18 = text7;
            String text19 = formatted;
            int index8 = index5;
            NebulaChatLogger.logText(text6, activeLabel2 + " for " + index8 + " slots: short " + text19 + ", costs " + text18 + " for " + text17 + ", needs " + index7 + " free slots" + text16);
            if (pair3 == null) {
                Iterable iterable2 = activeItems;
                int index9 = 0;
                for (Object item2 : iterable2) {
                    int index10 = index9++;
                    if (index10 < 0) {
                        CollectionsKt.throwIndexOverflow();
                    }
                    AutoForgeFeature.IngredientQuote ingredientQuote3 = (AutoForgeFeature.IngredientQuote) item2;
                    ingredientQuote3.setCounter(((Number) list4.get(index10)).intValue());
                }
                recipeCraftPlan2.setActiveCounter(i);
                recipeCraftPlan2.setPairValue(pair);
                recipeCraftPlan2.setCounter(0);
                self.handleForgeState(AutoForgeFeature.ForgeState.BAZAAR);
                return;
            }
            pair = pair3;
        }
        self.resolveResult(forgeRecipe2, recipeCraftPlan2.getItems(), (String) pair.getFirst(), (String) pair.getSecond());
        self.updateAutoForgeDirect();
    }

    static ForgeSlot resolveForgeSlot(AutoForgeFeature self, ItemStack stack, long longVal) {
        Object obj = null;
        if (stack != null && !stack.isEmpty()) {
            Iterable iterable = SkyBlockItemUtils.resolveItems(stack);
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
            for (Object item : iterable) {
                String str = (String) item;
                list.add(NebulaRuntime.parseTextSecondary(str));
            }
            List list2 = (List) list;
            if (stack.is(Items.FURNACE) && list2.contains("Click to select a process!")) {
                return new ForgeSlot(ForgeSlotState.IDLE);
            } else {
                Iterator it = list2.iterator();
                String text;
                text = null;
                while (it.hasNext()) {
                        String text2 = (String) it.next();
                        String trimmed = StringsKt.removePrefix(text2, "Time Remaining: ");
                        String text3 = !Objects.equals(trimmed, text2) ? trimmed : null;
                        if (text3 == null) {
                            continue;
                        }
                        text = text3;
                        break;
                    }
                String text4 = text;
                String text5 = SkyblockItemIdResolver.INSTANCE.resolveItemId(stack);
                if (text4 != null && text5 != null) {
                    if (Objects.equals(text4, "Completed!")) {
                        return new ForgeSlot(ForgeSlotState.FINISHED, text5);
                    } else {
                        Sequence sequence = KotlinReflectBridge.Regex_findAll$default(AutoForgeFeature.ACTIVE_DURATION_SECONDS_REGEX, text4, 0, 2, null);
                        long val = 0L;
                        for (Object item2 : KotlinResultUtils.iterable(sequence)) {
                            long val2;
                            label69: {
                                MatchResult match = (MatchResult) item2;
                                obj = Long.parseLong((String) match.getGroupValues().get(1));
                                String text6 = (String) match.getGroupValues().get(2);
                                switch(text6.hashCode()) {
                                    case 100:
                                        if (text6.equals("d")) {
                                            val2 = 86400L;
                                            break label69;
                                        }
                                        break;
                                    case 104:
                                        if (text6.equals("h")) {
                                            val2 = 3600L;
                                            break label69;
                                        }
                                        break;
                                    case 109:
                                        if (text6.equals("m")) {
                                            val2 = 60L;
                                            break label69;
                                        }
                                }
                                val2 = 1L;
                            }
                            long val3 = ((Number)(obj)).longValue() * val2;
                            val += val3;
                        }
                        return new ForgeSlot(ForgeSlotState.RUNNING, text5, longVal + val * (long) 1000);
                    }
                } else {
                    return new ForgeSlot(ForgeSlotState.UNAVAILABLE);
                }
            }
        } else {
            return new ForgeSlot(ForgeSlotState.UNAVAILABLE);
        }
    }

    static void handleTextAlt(AutoForgeFeature self, String str, boolean flag) {
        AutoForgeFeature.active = false;
        if (AutoForgeFeature.bazaarTarget != null) {
            self.updateAutoForge();
        }
        AutoForgeFeature.recipeCraftPlan = null;
        AutoForgeFeature.queue.clear();
        if (flag) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
        }
        NebulaChatLogger.logText("Auto Forge", "Finished after " + self.formatTextNow(KotlinStdlib.valueTimeMarkElapsedNow(AutoForgeFeature.lastTimestamp)) + ": " + str);
        if (!AutoForgeFeature.ITEMS.isEmpty()) {
            Iterable iterable = AutoForgeFeature.ITEMS;
            String text = "Auto Forge";
            Map map = new LinkedHashMap();
            for (Object item : iterable) {
                Pair pair = (Pair) item;
                ForgeRecipe second = (ForgeRecipe) pair.getSecond();
                Object obj = map.get(second);
                Object item3;
                if (obj == null) {
                    List list = new ArrayList();
                    map.put(second, list);
                    item3 = list;
                } else {
                    item3 = obj;
                }
                List list2 = (List) item3;
                Pair pair2 = (Pair) item;
                list2.add(((Number) pair2.getFirst()).intValue());
            }
            NebulaChatLogger.processText(text, "Started " + KotlinStringUtils.joinToString(map.entrySet(), " and ", ((kotlin.jvm.functions.Function1) entry -> AutoForgeFeature.formatCharSequenceAlt((java.util.Map.Entry) entry))) + ".");
        }
        Iterable iterable2 = AutoForgeFeature.ACTIVE_ITEMS;
        Map map2 = new LinkedHashMap();
        for (Object item2 : iterable2) {
            Pair pair3 = (Pair) item2;
            Pair pair4 = TuplesKt.to(((AutoForgeFeature.RecipeProfitEntry) pair3.getSecond()).getForgeRecipe(), ((AutoForgeFeature.RecipeProfitEntry) pair3.getSecond()).getLabel());
            Object item4 = map2.get(pair4);
            Object item5;
            if (item4 == null) {
                List list3 = new ArrayList();
                map2.put(pair4, list3);
                item5 = list3;
            } else {
                item5 = item4;
            }
            List list4 = (List) item5;
            Pair pair5 = (Pair) item2;
            list4.add(((Number) pair5.getFirst()).intValue());
        }
        for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
            Pair key = (Pair) entry2.getKey();
            List value = (List) entry2.getValue();
            ForgeRecipe forgeRecipe2 = (ForgeRecipe) key.component1();
            String text2 = (String) key.component2();
            String text3 = AutoForgeFeature.INSTANCE.formatSlot(value) + " " + (value.size() == 1 ? "stays" : "stay") + " empty";
            AutoForgeFeature.INSTANCE.recordAutoForge("recipe/" + forgeRecipe2.getLabel(), Objects.equals(text2, "missing materials") ? "Not enough materials for " + forgeRecipe2.getActiveLabel() + ", " + text3 + "." : forgeRecipe2.getActiveLabel() + " isn't unlocked or wasn't found in the forge, " + text3 + ".");
        }
        MacroBase macroBase = AutoForgeFeature.statusTracker;
        AutoForgeFeature.statusTracker = null;
        if (macroBase != null && MacroLifecycleManager.INSTANCE.getActiveMacro() == macroBase) {
            macroBase.unpause(MacroInterruptType.AUTO_FORGE);
        }
    }

    static AutoForgeFeature.RecipeCraftPlan resolveRecipeCraftPlan(AutoForgeFeature self, ForgeRecipe forgeRecipe2, List list) {
        if (SkyBlockItemApiClient.INSTANCE.isActive() && BazaarPriceService.INSTANCE.isEntry()) {
            Iterable items = forgeRecipe2.getItems();
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(items, 10));
            for (Object item : items) {
                ForgeIngredient forgeIngredient = (ForgeIngredient) item;
                SkyBlockItemApiClient.ApiItem apiItem = SkyBlockItemApiClient.INSTANCE.resolveSecondaryEntries(forgeIngredient.getLabel());
                if (apiItem != null) {
                    String id = apiItem.getId();
                    if (id != null) {
                        String str = id;
                        BazaarPriceService.Helper helper = BazaarPriceService.INSTANCE.resolveEntry(str);
                        if (helper != null) {
                            Double buyPrice = helper.getBuyPrice();
                            double value = buyPrice.doubleValue();
                            Double value2 = value > 0.0 ? buyPrice : null;
                            if ((value > 0.0 ? buyPrice : null) != null) {
                                double value3 = value2;
                                list2.add(new AutoForgeFeature.IngredientQuote(forgeIngredient, str, value3));
                                continue;
                            }
                        }
                        AutoForgeFeature.INSTANCE.resolveResult(forgeRecipe2, list, "no price " + forgeIngredient.getLabel(), forgeIngredient.getLabel() + " isn't sold on the Bazaar");
                        return null;
                    }
                }
                AutoForgeFeature.INSTANCE.resolveResult(forgeRecipe2, list, "unknown " + forgeIngredient.getLabel(), forgeIngredient.getLabel() + " isn't in the item list");
                return null;
            }
            List list3;
            double value4;
            label76: {
                list3 = (List) list2;
                BazaarPriceService.Helper helper2 = BazaarPriceService.INSTANCE.resolveEntry(forgeRecipe2.getLabel());
                if (helper2 != null) {
                    Double sellPrice = helper2.getSellPrice();
                    double value5 = sellPrice.doubleValue();
                    Double value6 = value5 > 0.0 ? sellPrice : null;
                    if ((value5 > 0.0 ? sellPrice : null) != null) {
                        value4 = value6;
                        break label76;
                    }
                }
                Long val = BazaarPriceService.INSTANCE.resolveSecondaryEntry(forgeRecipe2.getLabel());
                if (val == null) {
                    self.resolveResult(forgeRecipe2, list, "no worth", "can't price " + forgeRecipe2.getActiveLabel());
                    return null;
                }
                value4 = (double) val.longValue();
            }
            double value7 = value4;
            String activeLabel2 = forgeRecipe2.getActiveLabel();
            String text = self.formatSlot(list);
            String text2 = NebulaRuntime.computeText(value7);
            String formatted = KotlinStdlib.joinToString(list3, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) ingredientQuote -> AutoForgeFeature.formatCharSequenceExtra((AutoForgeFeature.IngredientQuote) ingredientQuote)), 31);
            String text3 = text2;
            String text4 = text;
            NebulaChatLogger.logText("Auto Forge", activeLabel2 + " for " + text4 + " is worth " + text3 + ", needs " + formatted + " per slot");
            return new AutoForgeFeature.RecipeCraftPlan(forgeRecipe2, list, list3, value7);
        } else {
            self.resolveResult(forgeRecipe2, list, "loading", "the item list or the Bazaar prices haven't loaded yet");
            return null;
        }
    }
}
