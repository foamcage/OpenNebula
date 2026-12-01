package zip.nebula.client.feature.dungeonutils.brush;

import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.SerializationException;
import kotlinx.serialization.descriptors.PrimitiveKind.STRING;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.descriptors.SerialDescriptorsKt;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonArrayBuilder;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonObjectBuilder;
import kotlinx.serialization.json.JsonPrimitive;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.Property.Value;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
public final class BlockStateSerializer implements KSerializer {
   public static final BlockStateSerializer INSTANCE = new BlockStateSerializer();
   public static final SerialDescriptor DESCRIPTOR = SerialDescriptorsKt.PrimitiveSerialDescriptor("BlockState", STRING.INSTANCE);
   public static final Method method;

   public void parseEncoder(Encoder encoder, BlockState blockState) {
      JsonObjectBuilder jsonObjectBuilder = new JsonObjectBuilder();
      JsonElementBuildersKt.put(jsonObjectBuilder, "block", BuiltInRegistries.BLOCK.getKey(blockState.getBlock()).getPath());
      JsonElementBuildersKt.putJsonArray(jsonObjectBuilder, "properties", ((kotlin.jvm.functions.Function1) jsonArrayBuilder -> BlockStateSerializer.findBlockState(blockState, (kotlinx.serialization.json.JsonArrayBuilder) jsonArrayBuilder)));
      encoder.encodeString(jsonObjectBuilder.build().toString());
   }

   private int resolveCount(BlockState blockState, Property property) {
      final kotlin.jvm.functions.Function1 captured1 = value -> BlockStateSerializer.canHandleProperty(property, (Property.Value) value);
      final kotlin.jvm.functions.Function1 captured2 = value -> BlockStateSerializer.resolveCountExtra(property, (Property.Value) value);
      return ((Number)blockState.getValues()
            .filter(((java.util.function.Predicate) arg -> BlockStateSerializer.canHandleHandler(captured1, arg)))
            .findFirst()
            .map(((java.util.function.Function) arg -> BlockStateSerializer.resolveCountAlt(captured2, arg)))
            .orElse(0))
         .intValue();
   }

   public BlockState resolveBlockState(Decoder decoder) {
      String str = decoder.decodeString();
      Json json = NebulaRuntime.getJSON();
      json.getSerializersModule();
      JsonObject jsonObj = (JsonObject)json.decodeFromString(JsonObject.Companion.serializer(), str);
      ResourceKey resourceKey = ResourceKey.create(
         Registries.BLOCK,
         Identifier.withDefaultNamespace(JsonElementKt.getJsonPrimitive((JsonElement)KotlinStdlib.jsonObjectGet(jsonObj, "block")).getContent())
      );
      Block value = (Block)BuiltInRegistries.BLOCK.getValue(resourceKey);
      BlockState blockState = value.defaultBlockState();
      Iterable jsonArray = JsonElementKt.getJsonArray((JsonElement)KotlinStdlib.jsonObjectGet(jsonObj, "properties"));

      for (Object item : jsonArray) {
         JsonElement jsonElem = (JsonElement)item;
         String content = JsonElementKt.getJsonPrimitive((JsonElement)KotlinStdlib.jsonObjectGet(JsonElementKt.getJsonObject(jsonElem), "name")).getContent();
         JsonPrimitive jsonPrimitive = JsonElementKt.getJsonPrimitive((JsonElement)KotlinStdlib.jsonObjectGet(JsonElementKt.getJsonObject(jsonElem), "value"));
         Iterable properties = blockState.getProperties();
         Iterator it = properties.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {

            Object item2 = it.next();
            Property property = (Property)item2;
            if (Objects.equals(property.getName(), content)) {
               obj = item2;
               break;
            }
         }

         Property property2 = (Property)obj;

         blockState = switch ((Object) (property2)) {
         case BooleanProperty _ -> (BlockState)blockState.setValue(property2, JsonElementKt.getBoolean(jsonPrimitive));
         case EnumProperty _ -> {
               Object orNull = CollectionsKt.getOrNull(((EnumProperty)property2).getPossibleValues(), JsonElementKt.getInt(jsonPrimitive));
               Comparable comparable = orNull instanceof Comparable ? (Comparable)orNull : null;
               yield comparable != null ? INSTANCE.resolveMethod(blockState, property2, comparable) : blockState;
            }
         case IntegerProperty _ -> (BlockState)blockState.setValue(property2, JsonElementKt.getInt(jsonPrimitive));
         case null, default -> throw new SerializationException("Unexpected property type " + property2);
      };
      }

      return blockState;
   }

   public static final Unit parseName(Property property, BlockState blockState, JsonObjectBuilder jsonObjectBuilder) {
      JsonElementBuildersKt.put(jsonObjectBuilder, "name", property.getName());
      switch ((Object) (property)) {
         case BooleanProperty _ -> {
      JsonElementBuildersKt.put(jsonObjectBuilder, "value", (Boolean)blockState.getValue(property));
         }
         case EnumProperty _ -> {
      JsonElementBuildersKt.put(jsonObjectBuilder, "value", INSTANCE.resolveCount(blockState, property));
         }
         case IntegerProperty _ -> {
      JsonElementBuildersKt.put(jsonObjectBuilder, "value", (Number)blockState.getValue(property));
         }
         case null, default -> {
      throw new SerializationException("Unexpected property type " + property);
         }
      }

      return Unit.INSTANCE;
   }

   public static final Integer resolveCountAlt(Function1 callback, Object obj) {
      return (Integer)callback.invoke(obj);
   }

   static {
      Object[] methods = BlockState.class.getMethods();
      int idx = 0;
      Method found = null;

      for (int i = methods.length; idx < i; idx++) {
         Object obj = methods[idx];
         Method method2 = (Method)obj;
         if (Objects.equals(method2.getName(), "setValue") && method2.getParameterTypes().length == 2) {
            found = (Method)obj;
            break;
         }
      }

      if (found == null) {
         throw new NoSuchElementException("Array contains no element matching the predicate.");
      }
      method = found;
   }

   @Override
   public SerialDescriptor getDescriptor() {
      return DESCRIPTOR;
   }

   @Override
   public Object deserialize(Decoder decoder) {
      return this.resolveBlockState(decoder);
   }

   @Override
   public void serialize(Encoder encoder, Object obj) {
      this.parseEncoder(encoder, (BlockState)obj);
   }

   public static final Integer resolveCountExtra(Property property, Value value) {
      return CollectionsKt.indexOf(property.getPossibleValues(), value.value());
   }

   private BlockState resolveMethod(
      BlockState blockState, Property property, Comparable comparable
   ) {
      try {
      Method method2 = method;
      Object[] objs = new Object[]{property, comparable};
      return (BlockState)method2.invoke(blockState, objs);
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public static final Unit findBlockState(BlockState blockState, JsonArrayBuilder jsonArrayBuilder) {
      Iterable properties = blockState.getProperties();

      for (Object item : properties) {
         Property property = (Property)item;
         JsonElementBuildersKt.addJsonObject(jsonArrayBuilder, ((kotlin.jvm.functions.Function1) jsonObjectBuilder -> BlockStateSerializer.parseName(property, blockState, (kotlinx.serialization.json.JsonObjectBuilder) jsonObjectBuilder)));
      }

      return Unit.INSTANCE;
   }

   public static final boolean canHandleProperty(Property property, Value value) {
      return Objects.equals(value.property(), property);
   }

   public static final boolean canHandleHandler(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }
}
