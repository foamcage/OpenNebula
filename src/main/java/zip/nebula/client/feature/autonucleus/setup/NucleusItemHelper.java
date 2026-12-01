package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.ranges.IntRange;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.SpawnEggItem;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ShortbowEtherwarpSolver;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.miningqol.metaldetector.DivanScavengedTools;
import zip.nebula.client.feature.miningqol.metaldetector.ScavengedToolSpec;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.feature.autonucleus.crystal.CrystalPedestalType;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.temple.JungleTempleController;
import zip.nebula.client.feature.autonucleus.temple.TempleSkipController;
public final class NucleusItemHelper {
   public static final NucleusItemHelper INSTANCE = new NucleusItemHelper();
   public static final Map entries;
   public static final IntRange intRange;
   public static final List items;

   public final boolean matchesItems(ItemStack stack) {
      return items.contains(SkyBlockItemUtils.resolveText(stack));
   }

   private boolean matchesItemStack(ItemStack stack) {
      String str = SkyBlockItemUtils.resolveText(stack);
      if (!Objects.equals(str, "DWARVEN_METAL_DETECTOR") && !str.contains("WITHER_CLOAK")) {
         Iterable entries2 = NucleusItemHelper.EggKind.getEntries();
         boolean flag;
         if (entries2 instanceof Collection && ((Collection)entries2).isEmpty()) {
            flag = false;
         } else {
            Iterator it = entries2.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               NucleusItemHelper.EggKind eggKind = (NucleusItemHelper.EggKind)obj;
               if (str.contains(eggKind.getText())) {
                  flag = true;
                  break;
               }
            }
         }

         if (!flag) {
            return false || TempleSkipController.INSTANCE.matchesItemStackExtra(stack);
         }
      }

      return true || TempleSkipController.INSTANCE.matchesItemStackExtra(stack);
   }

   public final Integer resolveCount(Function1 callback) {
      Object obj = null;
      Object item3 = null;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Inventory inventory = player.getInventory();
         if (inventory != null) {
            Inventory inventory2 = inventory;
            Iterable iterable = intRange;
            Collection list = new ArrayList();

            for (Object item : iterable) {
               int idx = ((Number)item).intValue();
               ItemStack itemStack = inventory2.getItem(idx);
               if (!INSTANCE.matchesItems(itemStack) && !ShortbowEtherwarpSolver.COMPANION.isShortbow(itemStack) && !(Boolean)callback.invoke(itemStack)) {
                  list.add(item);
               }
            }

            List list2 = (List)list;
            Iterable iterable2 = list2;
            Iterator it = iterable2.iterator();

            obj = null;
            while (it.hasNext()) {
                  Object item4 = it.next();
                  int index = ((Number)item4).intValue();
                  if (!inventory2.getItem(index).isEmpty()) {
                     continue;
                  }

                  obj = item4;
                  break;
               }

            Integer intVal = (Integer)obj;
            if ((Integer)obj == null) {
               Iterable iterable3 = list2;

               label54: {
                  for (Object item2 : iterable3) {
                     int index2 = ((Number)item2).intValue();
                     if (!INSTANCE.matchesItemStack(inventory2.getItem(index2))) {
                        item3 = item2;
                        break label54;
                     }
                  }

                  item3 = null;
               }

               intVal = (Integer)item3;
               if ((Integer)item3 == null) {
                  intVal = (Integer)CollectionsKt.firstOrNull(list2);
               }
            }

            return intVal;
         }
      }

      return null;
   }

   public final boolean matchesItemStackSecondary(ItemStack stack) {
      Item itemStack = stack.getItem();
      return itemStack instanceof FishingRodItem
         || itemStack instanceof ProjectileItem
         || itemStack instanceof SpawnEggItem
         || SkyBlockItemUtils.resolveText(stack).contains(NucleusItemHelper.EggKind.EGG.getText());
   }

   public final Integer getCount() {
      Object obj = null;
      Object item2 = null;
      boolean flag = false;
      Object item3 = null;
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Inventory inventory = player.getInventory();
         if (inventory != null) {
            Inventory inventory2 = inventory;
            Iterable iterable = intRange;
            Iterator it = iterable.iterator();

            obj = null;
            while (it.hasNext()) {
                  Object item4 = it.next();
                  int idx = ((Number)item4).intValue();
                  if (!inventory2.getItem(idx).isEmpty()) {
                     continue;
                  }

                  obj = item4;
                  break;
               }

            Integer intVal = (Integer)obj;
            if ((Integer)obj == null) {
               Iterable iterable2 = intRange;
               Iterator it2 = iterable2.iterator();

               item2 = null;
               while (it2.hasNext()) {

                  Object item5;
                  label85: {
                     item5 = it2.next();
                     int index = ((Number)item5).intValue();
                     ItemStack itemStack = inventory2.getItem(index);
                     if (!INSTANCE.matchesItemStackSecondary(itemStack) && !ShortbowEtherwarpSolver.COMPANION.isShortbow(itemStack)) {
                        Iterable iterable3 = SkyBlockItemUtils.resolveItems(itemStack);
                        boolean matched;
                        if (iterable3 instanceof Collection && ((Collection)iterable3).isEmpty()) {
                           matched = true;
                        } else {
                           Iterator it3 = iterable3.iterator();

                           matched = true;
                           while (it3.hasNext()) {

                              Object item6 = it3.next();
                              String str = (String)item6;
                              if (NebulaRuntime.parseTextSecondary(str).contains("RIGHT CLICK")) {
                                 matched = false;
                                 break;
                              }
                           }
                        }

                        if (matched) {
                           flag = true;
                           break label85;
                        }
                     }

                     flag = false;
                  }

                  if (flag) {
                     item2 = item5;
                     break;
                  }
               }

               intVal = (Integer)item2;
               if ((Integer)item2 == null) {
                  Iterable iterable4 = intRange;

                  label64: {
                     for (Object item : iterable4) {
                        int index2 = ((Number)item).intValue();
                        if (!INSTANCE.matchesItemStackSecondary(inventory2.getItem(index2))) {
                           item3 = item;
                           break label64;
                        }
                     }

                     item3 = null;
                  }

                  Object item7 = item3;
                  Integer intVal2 = (Integer)item7;
                  intVal = (Integer)(INSTANCE.matchesItemStackSecondary(inventory2.getSelectedItem()) ? item7 : null);
               }
            }

            return intVal;
         }
      }

      return null;
   }

   public final List resolveItems(Collection collection) {
      Iterable entries2 = NucleusItemHelper.EggKind.getEntries();
      Collection list = new ArrayList();

      for (Object item : entries2) {
         boolean flag;
         label43: {
            NucleusItemHelper.EggKind eggKind = (NucleusItemHelper.EggKind)item;
            if (collection.contains(eggKind.getKingyolkar())) {
               if (switch (eggKind) {
                  case EGG -> !JungleTempleController.INSTANCE.checkTimestamp();
                  case KEY -> !JungleTempleController.INSTANCE.getActiveComponent();
                  case APPARATUS -> !JungleTempleController.INSTANCE.isSecondaryActive();
                  default -> throw new NoWhenBranchMatchedException();
               }) {
                  flag = true;
                  break label43;
               }
            }

            flag = false;
         }

         if (flag) {
            list.add(item);
         }
      }

      return (List)list;
   }

   public final List getItems() {
      List itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
      Map map = entries;
      Map map2 = new LinkedHashMap();

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
         boolean matched;
         label51: {
            CrystalPedestalType key = (CrystalPedestalType)entry.getKey();
            ScavengedToolSpec value = (ScavengedToolSpec)entry.getValue();
            if (!JungleTempleController.INSTANCE.getTrackedSet().contains(key.getText())) {
               Iterable iterable = itemsFallback;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  matched = true;
               } else {
                  Iterator it = iterable.iterator();

                  matched = true;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     ItemStack stack = (ItemStack)obj;
                     if (value.canItemStack(stack)) {
                        matched = false;
                        break;
                     }
                  }
               }

               if (matched) {
                  matched = true;
                  break label51;
               }
            }

            matched = false;
         }

         if (matched) {
            map2.put(entry.getKey(), entry.getValue());
         }
      }

      Collection list = new ArrayList(map2.size());

      for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map2.entrySet()))) {
         list.add(((ScavengedToolSpec)entry2.getValue()).getActiveLabel());
      }

      return (List)list;
   }

   public final List resolveItems(Collection collection, boolean flag) {
      List listBuilder = CollectionsKt.createListBuilder();
      List list = listBuilder;

      for (NucleusItemHelper.EggKind eggKind : ((Iterable<NucleusItemHelper.EggKind>)(INSTANCE.resolveItems(collection)))) {
         list.add(new NucleusItemHelper.StateSnapshot(eggKind.getSecondaryText(), ((kotlin.jvm.functions.Function0) () -> NucleusItemHelper.canHandleEntry(eggKind)), ((kotlin.jvm.functions.Function1) stack -> NucleusItemHelper.canHandleEntry(eggKind, (ItemStack) stack))));
      }

      if (collection.contains(NucleusCrystalStage.MINES_OF_DIVAN)) {
         for (Entry entry : ((Iterable<java.util.Map.Entry>)(entries.entrySet()))) {
            CrystalPedestalType key = (CrystalPedestalType)entry.getKey();
            ScavengedToolSpec value = (ScavengedToolSpec)entry.getValue();
            list.add(new NucleusItemHelper.StateSnapshot(value.getActiveLabel(), ((kotlin.jvm.functions.Function0) () -> NucleusItemHelper.matchesCrystalPedestal(key, value)), ((kotlin.jvm.functions.Function1) (_a0) -> ((ScavengedToolSpec)(value)).canItemStack(((ItemStack) _a0)))));
         }

         if (flag) {
            list.add(new NucleusItemHelper.StateSnapshot("Metal Detector", ((kotlin.jvm.functions.Function0) NucleusItemHelper::shouldItemReady), ((kotlin.jvm.functions.Function1) stack -> NucleusItemHelper.shouldDwarvenMetal((ItemStack) stack))));
         }
      }

      return CollectionsKt.build(listBuilder);
   }

   public final List resolveItems(Collection collection, boolean flag, boolean flag2, boolean flag3) {
      List listBuilder = CollectionsKt.createListBuilder();
      List list = listBuilder;
      Iterable iterable = INSTANCE.resolveItems(collection, true);
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         NucleusItemHelper.StateSnapshot stateSnapshot = (NucleusItemHelper.StateSnapshot)item;
         if ((Boolean)stateSnapshot.getCallback().invoke() && (!flag3 || StoragePresetsFeature.INSTANCE.resolvePageKeyForFunction(stateSnapshot.getHandler()) == null)) {
            list2.add(item);
         }
      }

      iterable = (List)list2;
      list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item2 : iterable) {
         NucleusItemHelper.StateSnapshot stateSnapshot2 = (NucleusItemHelper.StateSnapshot)item2;
         list2.add(stateSnapshot2.getText());
      }

      List list3 = (List)list2;
      if (!flag) {
         for (NucleusItemHelper.EggKind eggKind : ((Iterable<NucleusItemHelper.EggKind>)(INSTANCE.resolveItems(collection)))) {
            if (list3.contains(eggKind.getSecondaryText())) {
               list.add("a " + eggKind.getSecondaryText());
            }
         }
      }

      if (collection.contains(NucleusCrystalStage.MINES_OF_DIVAN)) {
         Iterable values = entries.values();
         Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));

         for (Object item3 : values) {
            ScavengedToolSpec scavengedToolSpec = (ScavengedToolSpec)item3;
            list4.add(scavengedToolSpec.getActiveLabel());
         }

         Iterable iterable2 = (List)list4;
         Collection list5 = new ArrayList();

         for (Object item4 : iterable2) {
            String str = (String)item4;
            if (list3.contains(str)) {
               list5.add(item4);
            }
         }

         List list6 = (List)list5;
         if (!flag2) {
            Iterable iterable3 = list6;

            for (Object item5 : iterable3) {
               String text2 = (String)item5;
               list.add("a " + text2);
            }
         } else if (!list6.isEmpty() && list3.contains("Metal Detector")) {
            list.add("a Metal Detector (any keeper gives one)");
         }
      }

      if (collection.contains(NucleusCrystalStage.KHAZAD_DUM)) {
         iterable = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
         boolean matched;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            matched = true;
         } else {
            Iterator it = iterable.iterator();

            matched = true;
            while (it.hasNext()) {

               Object obj = it.next();
               ItemStack stack = (ItemStack)obj;
               if (ShortbowEtherwarpSolver.COMPANION.isShortbow(stack)) {
                  matched = false;
                  break;
               }
            }
         }

         if (matched) {
            list.add("a shortbow");
         }
      }

      return CollectionsKt.build(listBuilder);
   }

   public static final boolean canHandleEntry(NucleusItemHelper.EggKind eggKind) {
      return SkyBlockMenuHelper.INSTANCE.resolveCount(eggKind.getText(), true) == 0;
   }

   public static final boolean canHandleEntry(NucleusItemHelper.EggKind eggKind, ItemStack stack) {
      return SkyBlockItemUtils.resolveText(stack).contains(eggKind.getText());
   }

   public static final boolean matchesCrystalPedestal(CrystalPedestalType crystalPedestalType, ScavengedToolSpec scavengedToolSpec) {
      if (!JungleTempleController.INSTANCE.getTrackedSet().contains(crystalPedestalType.getText())) {
         Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
         boolean flag;
         if (itemsFallback instanceof Collection && ((Collection)itemsFallback).isEmpty()) {
            flag = true;
         } else {
            Iterator it = itemsFallback.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               ItemStack stack = (ItemStack)obj;
               if (scavengedToolSpec.canItemStack(stack)) {
                  flag = false;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final boolean shouldItemReady() {
      return !INSTANCE.getItems().isEmpty() && SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "DWARVEN_METAL_DETECTOR", false, 2, null) == 0;
   }

   public static final boolean shouldDwarvenMetal(ItemStack stack) {
      return Objects.equals(SkyBlockItemUtils.resolveText(stack), "DWARVEN_METAL_DETECTOR");
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to(CrystalPedestalType.EMERALD, "Emerald Hammer"),
         TuplesKt.to(CrystalPedestalType.DIAMOND, "Diamond Axe"),
         TuplesKt.to(CrystalPedestalType.LAPIS, "Lapis Sword"),
         TuplesKt.to(CrystalPedestalType.GOLD, "Golden Hammer")
      };
      Map map = MapsKt.mapOf(pairs);
      Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
      Iterable entries2 = map.entrySet();
      Map map3 = map2;

      label24:
      for (Object item : entries2) {
         Entry entry = (Entry)item;
         Object key = entry.getKey();
         Entry entry2 = (Entry)item;
         Object obj = key;
         String value = (String)entry2.getValue();
         Iterable items2 = DivanScavengedTools.getITEMS();

         for (Object item2 : items2) {
            ScavengedToolSpec scavengedToolSpec = (ScavengedToolSpec)item2;
            if (Objects.equals(scavengedToolSpec.getLabel(), value)) {
               ScavengedToolSpec scavengedToolSpec2 = (ScavengedToolSpec)item2;
               map3.put(obj, scavengedToolSpec2);
               continue label24;
            }
         }

         throw new NoSuchElementException("Collection contains no element matching the predicate.");
      }

      entries = map3;
      intRange = new IntRange(0, 7);
      String[] strs = new String[]{"ASPECT_OF_THE_VOID", "ASPECT_OF_THE_END"};
      items = CollectionsKt.listOf(strs);
   }

   public static enum EggKind {
      EGG("GOBLIN_EGG", "Goblin Egg", NucleusCrystalStage.KING_YOLKAR, "GOBLIN_EGG_GREEN", "Green Goblin Egg"),
      KEY("JUNGLE_KEY", "Jungle Key", NucleusCrystalStage.JUNGLE_TEMPLE, null, null, 24, null),
      APPARATUS("PRECURSOR_APPARATUS", "Precursor Apparatus", NucleusCrystalStage.LOST_PRECURSOR_CITY, null, null, 24, null);

      public final String text;
      public final String secondaryText;
      public final NucleusCrystalStage kingyolkar;
      public final String altText;
      public final String fallbackText;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      private EggKind(String text2, String secondaryText2, NucleusCrystalStage kingyolkar2, String altText2, String fallbackText2) {
         this.text = text2;
         this.secondaryText = secondaryText2;
         this.kingyolkar = kingyolkar2;
         this.altText = altText2;
         this.fallbackText = fallbackText2;
      }

      EggKind(String str, String str2, NucleusCrystalStage nucleusCrystalStage, String str3, String str4, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 8) != 0) {
            str3 = str;
         }

         if ((idx & 16) != 0) {
            str4 = str2;
         }

         this(str, str2, nucleusCrystalStage, str3, str4);
      }

      public final String getText() {
         return this.text;
      }

      public final String getSecondaryText() {
         return this.secondaryText;
      }

      public final NucleusCrystalStage getKingyolkar() {
         return this.kingyolkar;
      }

      public final String getAltText() {
         return this.altText;
      }

      public final String getFallbackText() {
         return this.fallbackText;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

   }

   public static final class StateSnapshot {
      public final String text;
      public final Function0 callback;
      public final Function1 handler;

      public StateSnapshot(String text2, Function0 callback2, Function1 handler2) {
         this.text = text2;
         this.callback = callback2;
         this.handler = handler2;
      }

      public final String getText() {
         return this.text;
      }

      public final Function0 getCallback() {
         return this.callback;
      }

      public final Function1 getHandler() {
         return this.handler;
      }
   }

   

}
