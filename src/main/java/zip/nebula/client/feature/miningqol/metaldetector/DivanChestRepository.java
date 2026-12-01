package zip.nebula.client.feature.miningqol.metaldetector;

import androidx.compose.runtime.internal.StabilityInferred;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class DivanChestRepository {
   public static final DivanChestRepository INSTANCE = new DivanChestRepository();
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) DivanChestRepository::collectItemsNow));
   public static final Map ENTRIES_BY_KEY;
   public static final BlockPos ANCHOR_POS = new BlockPos(5, 17, 5);
   public static final List ITEMS;
   public static BlockPos targetPos;
   public static List items = CollectionsKt.emptyList();
   public static boolean active;
   public static int counter;
   public static BlockPos activeTargetPos;
   public static int activeCounter;

   private boolean hasBlockPos(BlockPos pos) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         BlockState blockState = level.getBlockState(pos);
         if (blockState != null) {
            return Objects.equals(blockState.getBlock(), Blocks.BARRIER);
         }
      }

      return Objects.equals(null, Blocks.BARRIER);
   }

   private void updateChestRepository() {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         ClientLevel level2 = level;
         BlockPos pos = activeTargetPos;
         if (activeTargetPos == null) {
            label42: {
               LocalPlayer player = MinecraftAccessor.getPlayer();
               if (player != null) {
                  BlockPos pos2 = player.blockPosition();
                  if (pos2 != null) {
                     BlockPos pos3 = pos2;
                     activeTargetPos = pos3;
                     activeCounter = 0;
                     pos = pos3;
                     break label42;
                  }
               }

               pos = null;
            }

            if (pos == null) {
               return;
            }
         }

         BlockPos pos4 = pos;
         MutableBlockPos mutableBlockPos = new MutableBlockPos();
         int idx = Math.min(610000, activeCounter + 30000);

         while (activeCounter < idx) {
            int index = activeCounter++;
            mutableBlockPos.set(pos4.getX() + index / 6100 - 50, pos4.getY() + 30 - index / 100 % 61, pos4.getZ() + index % 100 - 50);
            if (Objects.equals(level2.getBlockState(mutableBlockPos).getBlock(), Blocks.QUARTZ_STAIRS)) {
               BlockPos pos5 = mutableBlockPos.above(13);
               if (this.hasBlockPos(pos5)) {
                  this.handleBlockPos(this.resolveBlockPosNow(pos5.immutable()), true);
                  return;
               }
            }
         }

         if (activeCounter >= 610000) {
            activeTargetPos = null;
         }
      }
   }

   public final void updateChestRepositoryNow() {
      targetPos = null;
      items = CollectionsKt.emptyList();
      active = false;
      activeTargetPos = null;
      activeCounter = 0;
      counter = 0;
   }

   private void handleBlockPos(BlockPos pos, boolean flag) {
      active = flag;
      if (!Objects.equals(targetPos, pos)) {
         targetPos = pos;
         Iterable iterable = this.collectItems();
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item : iterable) {
            BlockPos pos2 = (BlockPos)item;
            list.add(pos.subtract(pos2));
         }

         items = (List)list;
      }
   }

   private BlockPos resolveBlockPos(BlockPos pos) {

      for (int i = -2; i < 3; i++) {
         for (int j = -2; j < 3; j++) {
            for (int k = -2; k < 3; k++) {
               BlockPos pos2 = pos.offset(j, i, k);
               if (this.hasBlockPos(pos2)) {
                  BlockPos pos3 = this.resolveBlockPosNow(pos2);
                  if (pos3.distManhattan(pos) <= 3) {
                     return pos3;
                  }
               }
            }
         }
      }

      return null;
   }

   public final void updateChestRepositorySafe() {
      if (!active) {
         counter++;
         if (counter % 10 == 0) {
            this.updateChestRepositoryDirect();
         }

         if (!active && MetalDetectorSolver.INSTANCE.isMetalDetector()) {
            this.updateChestRepository();
         }
      }
   }

   public final BlockPos getTargetPos() {
      return targetPos;
   }

   public final List getItems() {
      return items;
   }

   private List collectItems() {
      Lazy lazy = lazyValue;
      return (List)lazy.getValue();
   }

   static {
      Pair[] pairs = new Pair[]{
         TuplesKt.to("diamond", new BlockPos(33, 0, 3)),
         TuplesKt.to("lapis", new BlockPos(-33, 0, -3)),
         TuplesKt.to("emerald", new BlockPos(-3, 0, 33)),
         TuplesKt.to("gold", new BlockPos(3, 0, -33))
      };
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
      BlockPos[] posArr = new BlockPos[]{
         new BlockPos(1, 0, 0), new BlockPos(0, 1, 0), new BlockPos(0, 0, 1)
      };
      ITEMS = CollectionsKt.listOf(posArr);
   }

   public final boolean isPosition(Vec3 vec) {
      if (targetPos == null) {
         return false;
      } else {
         MetalDetectorTriangulator.SearchBounds chestOffsets = this.getChestOffsets();
         double counter2 = (double)chestOffsets.getCounter();
         double value = (double)chestOffsets.getActiveCounter() + 1.0;
         double y = vec.y;
         if ((counter2 <= y) && (y <= value)) {
            counter2 = (double)chestOffsets.getCurrentCounter();
            value = (double)chestOffsets.getPrimaryCounter() + 1.0;
            y = vec.x;
            if ((counter2 <= y) && (y <= value)) {
               counter2 = (double)chestOffsets.getSecondaryCounter();
               value = (double)chestOffsets.getCachedCounter() + 1.0;
               y = vec.z;
               if ((counter2 <= y) && (y <= value)) {
                  return true;
               }
            }
         }

         return false;
      }
   }

   public static final List collectItemsNow() {
      try {
      Object obj = null;
      InputStream inputStream = ((Resource)MinecraftAccessor.getInstance()
            .getResourceManager()
            .getResource(NebulaRuntime.resolveNebula("miningqol/metaldetectorchests.json"))
            .get())
         .open();
      Charset UTF_8 = Charsets.UTF_8;
      Reader inputStreamReader = new InputStreamReader(inputStream, UTF_8);
      short mask = 8192;
      Closeable closeable = inputStreamReader instanceof BufferedReader ? (BufferedReader)inputStreamReader : new BufferedReader(inputStreamReader, mask);
      Throwable ex = null;

      try {
         BufferedReader bufferedReader = (BufferedReader)closeable;
         obj = TextStreamsKt.readText(bufferedReader);
      } catch (Throwable throwable) {
         ex = throwable;
         throw throwable;
      } finally {
         CloseableKt.closeFinally(closeable, ex);
      }

      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      Iterable locations = ((DivanChestRepository.ChestOffsets)json.decodeFromString(DivanChestRepository.ChestOffsets.COMPANION.getSerializer(), ((java.lang.String)(obj)))).getLocations();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(locations, 10));

      for (Object item : locations) {
         String str = (String)item;
         CharSequence text = str;
         String[] strs = new String[]{":"};
         Iterable iterable = KotlinStdlib.splitStrings(text, strs, false, 0, 6);
         int idx = 0;
         Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

         for (Object item2 : iterable) {
            String text2 = (String)item2;
            list2.add(Integer.parseInt(StringsKt.trim(text2).toString()));
         }

         List list3 = (List)list2;
         int index = ((Number)list3.get(0)).intValue();
         idx = ((Number)list3.get(1)).intValue();
         int index2 = ((Number)list3.get(2)).intValue();
         list.add(new BlockPos(index, idx, index2));
      }

      return (List)list;
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   private void updateChestRepositoryDirect() {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         ClientLevel level2 = level;

         for (Entity entity : ((Iterable<Entity>)(KotlinResultUtils.iterable(MobHeadTextureUtil.getSequence())))) {
            if (entity instanceof ArmorStand) {
               Component customName = ((ArmorStand)entity).getCustomName();
               if (customName != null) {
                  String text = customName.getString();
                  if (text != null) {
                     String str = NebulaRuntime.parseTextSecondary(text);
                     if (str != null) {
                        String text2 = str;
                        BlockPos pos = (BlockPos)ENTRIES_BY_KEY.get(
                           StringsKt.trim(StringsKt.substringAfter(text2, "Keeper of ", "")).toString().toLowerCase(Locale.ROOT)
                        );
                        if (pos != null) {
                           BlockPos pos2 = pos;
                           BlockPos pos3 = BlockPos.containing(
                                 ((ArmorStand)entity).getX(), ((ArmorStand)entity).getY() + 0.5, ((ArmorStand)entity).getZ()
                              )
                              .offset(pos2)
                              .offset(ANCHOR_POS);
                           BlockPos pos4 = level2.isLoaded(pos3) ? this.resolveBlockPos(pos3) : null;
                           if (pos4 != null) {
                              this.handleBlockPos(pos4, true);
                              return;
                           }

                           if (targetPos == null) {
                              this.handleBlockPos(pos3, false);
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public final MetalDetectorTriangulator.SearchBounds getChestOffsets() {
      if (targetPos == null) {
         return new MetalDetectorTriangulator.SearchBounds(60, 76, -1073741824, 1073741823, -1073741824, 1073741823);
      } else {
         BlockPos pos = targetPos;
         Iterator it = this.collectItems().iterator();
         if (!it.hasNext()) {
            throw new NoSuchElementException();
         } else {
            BlockPos pos2 = (BlockPos)it.next();
            int idx = 0;
            int index = pos.getY() - pos2.getY();

            while (it.hasNext()) {
               BlockPos pos3 = (BlockPos)it.next();
               idx = pos.getY() - pos3.getY();
               if (index > idx) {
                  index = idx;
               }
            }

            int index2 = index - 3;
            Iterable iterable = this.collectItems();
            int index3 = index2;
            it = iterable.iterator();
            if (!it.hasNext()) {
               throw new NoSuchElementException();
            } else {
               pos2 = (BlockPos)it.next();
               int index4 = 0;
               int index5 = pos.getY() - pos2.getY();

               while (it.hasNext()) {
                  BlockPos pos4 = (BlockPos)it.next();
                  index4 = pos.getY() - pos4.getY();
                  if (index5 < index4) {
                     index5 = index4;
                  }
               }

               int index6 = index5 + 3;
               iterable = this.collectItems();
               int index7 = index6;
               it = iterable.iterator();
               if (!it.hasNext()) {
                  throw new NoSuchElementException();
               } else {
                  pos2 = (BlockPos)it.next();
                  int index8 = 0;
                  int index9 = pos.getX() - pos2.getX();

                  while (it.hasNext()) {
                     BlockPos pos5 = (BlockPos)it.next();
                     index8 = pos.getX() - pos5.getX();
                     if (index9 > index8) {
                        index9 = index8;
                     }
                  }

                  int index10 = index9 - 12;
                  iterable = this.collectItems();
                  int index11 = index10;
                  it = iterable.iterator();
                  if (!it.hasNext()) {
                     throw new NoSuchElementException();
                  } else {
                     pos2 = (BlockPos)it.next();
                     int index12 = 0;
                     int index13 = pos.getX() - pos2.getX();

                     while (it.hasNext()) {
                        BlockPos pos6 = (BlockPos)it.next();
                        index12 = pos.getX() - pos6.getX();
                        if (index13 < index12) {
                           index13 = index12;
                        }
                     }

                     int index14 = index13 + 12;
                     iterable = this.collectItems();
                     int index15 = index14;
                     it = iterable.iterator();
                     if (!it.hasNext()) {
                        throw new NoSuchElementException();
                     } else {
                        pos2 = (BlockPos)it.next();
                        int index16 = 0;
                        int index17 = pos.getZ() - pos2.getZ();

                        while (it.hasNext()) {
                           BlockPos pos7 = (BlockPos)it.next();
                           index16 = pos.getZ() - pos7.getZ();
                           if (index17 > index16) {
                              index17 = index16;
                           }
                        }

                        int index18 = index17 - 12;
                        iterable = this.collectItems();
                        int index19 = index18;
                        it = iterable.iterator();
                        if (!it.hasNext()) {
                           throw new NoSuchElementException();
                        } else {
                           pos2 = (BlockPos)it.next();
                           int index20 = 0;
                           int index21 = pos.getZ() - pos2.getZ();

                           while (it.hasNext()) {
                              BlockPos pos8 = (BlockPos)it.next();
                              index20 = pos.getZ() - pos8.getZ();
                              if (index21 < index20) {
                                 index21 = index20;
                              }
                           }

                           int index22 = index21 + 12;
                           return new MetalDetectorTriangulator.SearchBounds(index3, index7, index11, index15, index19, index22);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private BlockPos resolveBlockPosNow(BlockPos pos) {
      BlockPos pos2 = pos;
      boolean flag = true;

      while (flag) {
         flag = false;

         for (BlockPos pos3 : ((Iterable<BlockPos>)(ITEMS))) {
            BlockPos pos4 = pos2.offset(pos3);
            if (this.hasBlockPos(pos4)) {
               pos2 = pos4;
               flag = true;
            }
         }
      }

      return pos2;
   }

   @Serializable
   public static final class ChestOffsets {
      public static final DivanChestRepository.ChestOffsets.Companion COMPANION = new DivanChestRepository.ChestOffsets.Companion(null);
      public final List locations;
      @JvmField
      public static final Lazy[] CHILD_SERIALIZERS;

      public final List getLocations() {
         return this.locations;
      }

      @Override
      public String toString() {
         return "ChestOffsets(locations=" + this.locations + ")";
      }

      @Override
      public int hashCode() {
         return this.locations.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DivanChestRepository.ChestOffsets)) {
            return false;
         } else {
            DivanChestRepository.ChestOffsets chestOffsets = (DivanChestRepository.ChestOffsets)other;
            return Objects.equals(this.locations, chestOffsets.locations);
         }
      }

      @JvmStatic
      public static final void writeSelf(DivanChestRepository.ChestOffsets chestOffsets, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = CHILD_SERIALIZERS;
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), chestOffsets.locations);
      }

      public ChestOffsets(int idx, List locations2, SerializationConstructorMarker serializationMarker) {
         if (1 != (1 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 1, DivanChestRepository.ChestOffsets.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.locations = locations2;
      }

      public static final KSerializer resolveSerializer() {
         return new ArrayListSerializer(StringSerializer.INSTANCE);
      }

      public static final Lazy[] getCHILD_SERIALIZERS() {
         return CHILD_SERIALIZERS;
      }

      static {
         Lazy[] lazys = new Lazy[]{LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) DivanChestRepository.ChestOffsets::resolveSerializer))};
         CHILD_SERIALIZERS = lazys;
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer getSerializer() {
            return DivanChestRepository.ChestOffsets.Serializer.INSTANCE;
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
         public static final DivanChestRepository.ChestOffsets.Serializer INSTANCE = new DivanChestRepository.ChestOffsets.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, DivanChestRepository.ChestOffsets chestOffsets) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            DivanChestRepository.ChestOffsets.writeSelf(chestOffsets, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final DivanChestRepository.ChestOffsets deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            byte sizeDp = 0;
            List list = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] child_serializers = DivanChestRepository.ChestOffsets.getCHILD_SERIALIZERS();
            if (compositeDecoder.decodeSequentially()) {
               list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)child_serializers[0].getValue(), list);
               sizeDp |= 1;
            } else {
               while (flag) {
                  int idx = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (idx) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)child_serializers[0].getValue(), list);
                        sizeDp |= 1;
                        break;
                     default:
                        throw new UnknownFieldException(idx);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new DivanChestRepository.ChestOffsets(sizeDp, list, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] child_serializers = DivanChestRepository.ChestOffsets.getCHILD_SERIALIZERS();
            return new KSerializer[]{(KSerializer)child_serializers[0].getValue()};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (DivanChestRepository.ChestOffsets)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.miningqol.features.DivanAnchor.ChestOffsets", INSTANCE, 1
            );
            pluginGeneratedSerialDescriptor.addElement("locations", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }
   }
}
