package zip.nebula.client.feature.fishing.tasks;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationException;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.ClassSerialDescriptorBuilder;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.descriptors.SerialDescriptorsKt;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import zip.nebula.client.NebulaClient;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Items;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
public final class FishingTrashManager {
   public static final FishingTrashManager INSTANCE = new FishingTrashManager();
   public static final Map ENTRIES_BY_KEY = new LinkedHashMap();
   public static final File file = new File(NebulaClient.INSTANCE.getConfigDir(), "fishing/trashLocations.json");

   public final List collectItems(String str) {
      List list = (List)ENTRIES_BY_KEY.get(str);
      if (list != null) {
         list = CollectionsKt.toList(list);
         if (list != null) {
            return list;
         }
      }

      return CollectionsKt.emptyList();
   }

   public final Pair getPairValue() {
      Object player = MinecraftAccessor.getPlayer();
      if (player == null) {
         return null;
      } else {
         LocalPlayer player2 = ((LocalPlayer) player);
         List list = collectItems(this, null, 1, null);
         if (list.isEmpty()) {
            return null;
         } else {
            Iterable iterable = list;
            Iterator it = iterable.iterator();
            if (!it.hasNext()) {
               player = null;
            } else {
               Object obj = it.next();
               if (!it.hasNext()) {
                  player = obj;
               } else {
                  Pair pair = (Pair)obj;
                  double value = WorldUtils.distanceFromCorner((BlockPos)pair.getFirst(), player2.position());

                  do {
                     Object item = it.next();
                     Pair pair2 = (Pair)item;
                     double value2 = WorldUtils.distanceFromCorner((BlockPos)pair2.getFirst(), player2.position());
                     if (Double.compare(value, value2) > 0) {
                        obj = item;
                        value = value2;
                     }
                  } while (it.hasNext());

                  player = obj;
               }
            }

            return (kotlin.Pair)(player);
         }
      }
   }

   public final int getFishingTrash() {
      Iterable values = ENTRIES_BY_KEY.values();
      int idx = 0;

      for (Object item : values) {
         List list = (List)item;
         int count = list.size();
         idx += count;
      }

      return idx;
   }

   public static final boolean canEntry(Entry entry) {
      return ((List)entry.getValue()).isEmpty();
   }

   public final boolean hasItemStack(ItemStack stack) {
      if (stack != null && !stack.isEmpty()) {
         String str = NebulaRuntime.parseTextSecondary(StringsKt.trim(stack.getHoverName().getString()).toString());
         Iterable customTrashItems = FishingMacroFeature.INSTANCE.getCustomTrashItems();
         boolean flag;
         if (customTrashItems instanceof Collection && ((Collection)customTrashItems).isEmpty()) {
            flag = false;
         } else {
            Iterator it = customTrashItems.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String text = (String)obj;
               if (StringsKt.equals(str, text, true)) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         } else {
            List list = SkyBlockItemUtils.resolveItems(stack);
            if (Objects.equals(stack.getItem(), Items.ENCHANTED_BOOK)) {
               Iterable iterable = list;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  flag = false;
               } else {
                  Iterator it2 = iterable.iterator();

                  flag = false;
                  while (it2.hasNext()) {

                     Object item = it2.next();
                     String text2 = (String)item;
                     if (NebulaRuntime.valueWithDefaultsAlt(text2, FishingMacroFeature.INSTANCE.getDropTrashEnchantedBooks(), false, 2, null)) {
                        flag = true;
                        break;
                     }
                  }
               }

               if (flag) {
                  Iterable iterable2 = list;
                  if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
                     flag = true;
                  } else {
                     Iterator it3 = iterable2.iterator();

                     flag = true;
                     while (it3.hasNext()) {

                        Object item2 = it3.next();
                        String text3 = (String)item2;
                        if (text3.contains("TROPHY FISH")) {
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
            } else {
               Iterable iterable3 = list;
               if (iterable3 instanceof Collection && ((Collection)iterable3).isEmpty()) {
                  flag = false;
               } else {
                  Iterator it4 = iterable3.iterator();

                  flag = false;
                  while (it4.hasNext()) {

                     Object item3 = it4.next();
                     String text4 = (String)item3;
                     if (NebulaRuntime.parseTextSecondary(text4).contains("Caught with Corrupted Bait")) {
                        flag = true;
                        break;
                     }
                  }
               }

               return flag;
            }
         }
      } else {
         return false;
      }
   }

   public final void updateFishingTrash() {
      if (!file.exists()) {
         File parentFile = file.getParentFile();
         if (parentFile != null) {
            parentFile.mkdirs();
         }

         KotlinStdlib.writeText(file, "[]", null, 2);
      } else {
         try {
            List list = (List)NebulaRuntime.getJSON()
               .decodeFromString(
                  BuiltinSerializersKt.ListSerializer(FishingTrashManager.TrashLocation.COMPANION.getSerializer()),
                  KotlinStdlib.readText(file, null, 1)
               );
            ENTRIES_BY_KEY.clear();
            Iterable iterable = list;

            for (Object item : iterable) {
               FishingTrashManager.TrashLocation trashLocation = (FishingTrashManager.TrashLocation)item;
               Map map = ENTRIES_BY_KEY;
               String island = trashLocation.getIsland();
               Object obj = map.get(island);
               Object item2;
               if (obj == null) {
                  List list2 = new ArrayList();
                  map.put(island, list2);
                  item2 = list2;
               } else {
                  item2 = obj;
               }

               ((List)item2).add(new Pair(trashLocation.getPosition(), trashLocation.getRotation()));
            }
         } catch (Exception ex) {
            NebulaChatLogger.processTextSecondary(FishingMacroFeature.INSTANCE.getMacroName(), "Failed to load trash locations from file.");
         }
      }
   }

   public final List getItems() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         Inventory inventory = player.getInventory();
         if (inventory != null) {
            Inventory inventory2 = inventory;
            Iterable intRange = new IntRange(9, 43);
            Collection list = new ArrayList();

            for (Object item : intRange) {
               int idx = ((Number)item).intValue();
               if (INSTANCE.hasItemStack(inventory2.getItem(idx))) {
                  list.add(item);
               }
            }

            return (List)list;
         }
      }

      return CollectionsKt.emptyList();
   }

   public static final boolean dispatchHandlerCallback(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public final void setFishingTrash(int idx) {
      List list = CollectionsKt.flatten(ENTRIES_BY_KEY.values());
      if ((0 <= idx) && (idx < list.size())) {
         Pair pair = (Pair)list.get(idx);
         Iterable values = ENTRIES_BY_KEY.values();

         for (Object item : values) {
            List list2 = (List)item;
            list2.remove(pair);
         }

         final kotlin.jvm.functions.Function1 captured1 = entry -> FishingTrashManager.canEntry((java.util.Map.Entry) entry);
         ENTRIES_BY_KEY.entrySet().removeIf(((java.util.function.Predicate) arg -> FishingTrashManager.dispatchHandlerCallback(captured1, arg)));
      }
   }

   public final boolean shouldFishingTrash() {
      return SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary() && !this.getItems().isEmpty();
   }

   public final Map getEntriesByKey() {
      Map map = ENTRIES_BY_KEY;
      Map map2 = new LinkedHashMap(MapsKt.mapCapacity(map.size()));
      Iterable entries = map.entrySet();
      Map map3 = map2;

      for (Object item : entries) {
         Entry entry = (Entry)item;
         Object key = entry.getKey();
         Entry entry2 = (Entry)item;
         Object obj = key;
         List list = CollectionsKt.toList((Iterable)entry2.getValue());
         map3.put(obj, list);
      }

      return map3;
   }

   public final void updateFishingTrashNow() {
      File parentFile = file.getParentFile();
      if (parentFile != null) {
         parentFile.mkdirs();
      }

      Map map = ENTRIES_BY_KEY;
      Collection list = new ArrayList();

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
         String key = (String)entry.getKey();
         List value = (List)entry.getValue();
         Iterable iterable = value;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            Pair pair = (Pair)item;
            list2.add(new FishingTrashManager.TrashLocation((BlockPos)pair.getFirst(), (Rotation)pair.getSecond(), key));
         }

         Iterable iterable2 = (List)list2;
         CollectionsKt.addAll(list, iterable2);
      }

      List list3 = (List)list;
      KotlinStdlib.writeText(file, NebulaRuntime.getJSON().encodeToString(BuiltinSerializersKt.ListSerializer(FishingTrashManager.TrashLocation.COMPANION.getSerializer()), list3), null, 2);
   }

   public final void handleBlockPos(BlockPos pos, Rotation rotation, String str) {
      Map map = ENTRIES_BY_KEY;
      Object obj = map.get(str);
      Object item;
      if (obj == null) {
         List list = new ArrayList();
         map.put(str, list);
         item = list;
      } else {
         item = obj;
      }

      List list2 = (List)item;
      Pair pair = new Pair(pos, rotation);
      if (!list2.contains(pair)) {
         list2.add(pair);
      }
   }

   public final void resetFishingTrash() {
      ENTRIES_BY_KEY.clear();
   }

   public static List collectItems(FishingTrashManager fishingTrashManager, String str, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = SkyBlockProfileTracker.INSTANCE.getEntry().name();
      }

      return fishingTrashManager.collectItems(str);
   }

   public static final class BlockPosSerializer implements KSerializer {
      public static final FishingTrashManager.BlockPosSerializer INSTANCE = new FishingTrashManager.BlockPosSerializer();
      public static final SerialDescriptor ACTIVE_DESCRIPTOR = SerialDescriptorsKt.buildClassSerialDescriptor(
         "BlockPos", new SerialDescriptor[0], ((kotlin.jvm.functions.Function1) classSerialDescriptorBuilder -> FishingTrashManager.BlockPosSerializer.handleClassSerialDescriptorBuilder((kotlinx.serialization.descriptors.ClassSerialDescriptorBuilder) classSerialDescriptorBuilder))
      );

      @Override
      public SerialDescriptor getDescriptor() {
         return ACTIVE_DESCRIPTOR;
      }

      public void handleEncoder(Encoder encoder, BlockPos pos) {
         SerialDescriptor descriptor = this.getDescriptor();
         CompositeEncoder compositeEncoder = encoder.beginStructure(descriptor);
         compositeEncoder.encodeIntElement(INSTANCE.getDescriptor(), 0, pos.getX());
         compositeEncoder.encodeIntElement(INSTANCE.getDescriptor(), 1, pos.getY());
         compositeEncoder.encodeIntElement(INSTANCE.getDescriptor(), 2, pos.getZ());
         compositeEncoder.endStructure(descriptor);
      }

      public BlockPos resolveBlockPos(Decoder decoder) {
         SerialDescriptor descriptor = this.getDescriptor();
         CompositeDecoder compositeDecoder = decoder.beginStructure(descriptor);
         CompositeDecoder compositeDecoder2 = compositeDecoder;
         Integer intVal = null;
         Integer intVal2 = null;
         Integer intVal3 = null;

         while (true) {
            int idx = compositeDecoder2.decodeElementIndex(INSTANCE.getDescriptor());
            switch (idx) {
               case -1:
                  BlockPos pos = new BlockPos(intVal, intVal2, intVal3);
                  compositeDecoder.endStructure(descriptor);
                  return pos;
               case 0:
                  intVal = compositeDecoder2.decodeIntElement(INSTANCE.getDescriptor(), 0);
                  break;
               case 1:
                  intVal2 = compositeDecoder2.decodeIntElement(INSTANCE.getDescriptor(), 1);
                  break;
               case 2:
                  intVal3 = compositeDecoder2.decodeIntElement(INSTANCE.getDescriptor(), 2);
                  break;
               default:
                  throw new SerializationException("Unexpected index " + idx);
            }
         }
      }

      public static final Unit handleClassSerialDescriptorBuilder(ClassSerialDescriptorBuilder classSerialDescriptorBuilder) {
         String str = "x";
         List list = CollectionsKt.emptyList();
         boolean flag = false;
         SerialDescriptor descriptor = IntSerializer.INSTANCE.getDescriptor();
         classSerialDescriptorBuilder.element(str, descriptor, list, flag);
         str = "y";
         list = CollectionsKt.emptyList();
         flag = false;
         descriptor = IntSerializer.INSTANCE.getDescriptor();
         classSerialDescriptorBuilder.element(str, descriptor, list, flag);
         str = "z";
         list = CollectionsKt.emptyList();
         flag = false;
         descriptor = IntSerializer.INSTANCE.getDescriptor();
         classSerialDescriptorBuilder.element(str, descriptor, list, flag);
         return Unit.INSTANCE;
      }

      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.handleEncoder(encoder, (BlockPos)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.resolveBlockPos(decoder);
      }
   }

   @Serializable
   public static final class TrashLocation {
      public static final FishingTrashManager.TrashLocation.Companion COMPANION = new FishingTrashManager.TrashLocation.Companion(null);
      public final BlockPos position;
      public final Rotation rotation;
      public final String island;

      public final Rotation getRotation() {
         return this.rotation;
      }

      public TrashLocation(int idx, BlockPos position2, Rotation rotation2, String island2, SerializationConstructorMarker serializationMarker) {
         if (7 != (7 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 7, FishingTrashManager.TrashLocation.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.position = position2;
         this.rotation = rotation2;
         this.island = island2;
      }

      public TrashLocation(BlockPos position2, Rotation rotation2, String island2) {
         super();
         this.position = position2;
         this.rotation = rotation2;
         this.island = island2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FishingTrashManager.TrashLocation)) {
            return false;
         } else {
            FishingTrashManager.TrashLocation trashLocation = (FishingTrashManager.TrashLocation)other;
            if (!Objects.equals(this.position, trashLocation.position)) {
               return false;
            } else {
               return (Objects.equals(this.rotation, trashLocation.rotation)) && (Objects.equals(this.island, trashLocation.island));
            }
         }
      }

      @Override
      public String toString() {
         String island2 = this.island;
         Rotation rotation2 = this.rotation;
         BlockPos position2 = this.position;
         return "TrashLocation(position=" + position2 + ", rotation=" + rotation2 + ", island=" + island2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.position.hashCode();
         idx = idx * 31 + this.rotation.hashCode();
         return idx * 31 + this.island.hashCode();
      }

      public final BlockPos getPosition() {
         return this.position;
      }

      @JvmStatic
      public static final void writeSelf(FishingTrashManager.TrashLocation trashLocation, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, FishingTrashManager.BlockPosSerializer.INSTANCE, trashLocation.position);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, Rotation.Serializer.INSTANCE, trashLocation.rotation);
         compositeEncoder.encodeStringElement(serialDescriptor, 2, trashLocation.island);
      }

      public final String getIsland() {
         return this.island;
      }

      public static final class Companion {
         public final KSerializer getSerializer() {
            return FishingTrashManager.TrashLocation.Serializer.INSTANCE;
         }

         public Companion() {
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final FishingTrashManager.TrashLocation.Serializer INSTANCE = new FishingTrashManager.TrashLocation.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, FishingTrashManager.TrashLocation trashLocation) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            FishingTrashManager.TrashLocation.writeSelf(trashLocation, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final FishingTrashManager.TrashLocation deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            BlockPos pos = null;
            Rotation rotation2 = null;
            String str = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            if (compositeDecoder.decodeSequentially()) {
               pos = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, FishingTrashManager.BlockPosSerializer.INSTANCE, pos);
               idx |= 1;
               rotation2 = (Rotation)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, Rotation.Serializer.INSTANCE, rotation2);
               idx |= 2;
               str = compositeDecoder.decodeStringElement(serialDescriptor, 2);
               idx |= 4;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        pos = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, FishingTrashManager.BlockPosSerializer.INSTANCE, pos);
                        idx |= 1;
                        break;
                     case 1:
                        rotation2 = (Rotation)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, Rotation.Serializer.INSTANCE, rotation2);
                        idx |= 2;
                        break;
                     case 2:
                        str = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                        idx |= 4;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new FishingTrashManager.TrashLocation(idx, pos, rotation2, str, null);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.fishing.features.TrashRemovalConfig.TrashLocation", INSTANCE, 3
            );
            pluginGeneratedSerialDescriptor.addElement("position", false);
            pluginGeneratedSerialDescriptor.addElement("rotation", false);
            pluginGeneratedSerialDescriptor.addElement("island", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (FishingTrashManager.TrashLocation)obj);
         }


         @Override
         public final KSerializer[] childSerializers() {
            return new KSerializer[]{FishingTrashManager.BlockPosSerializer.INSTANCE, Rotation.Serializer.INSTANCE, StringSerializer.INSTANCE};
         }
      }
   }
}
