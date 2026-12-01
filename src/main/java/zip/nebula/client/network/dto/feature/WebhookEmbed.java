package zip.nebula.client.network.dto.feature;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.text.StringsKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.IntSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.config.EventBinding;
@Serializable
public final class WebhookEmbed {
   public final String title;
   public final String description;
   public final String url;
   public final Integer color;
   public final boolean timestamp;
   public final String authorName;
   public final String authorUrl;
   public final String authorIconUrl;
   public final String footerText;
   public final String footerIconUrl;
   public final String imageUrl;
   public final String thumbnailUrl;
   public final boolean showScreenshot;
   public final List fields;
   @JvmField
   public static final Lazy[] childSerializers;

   public WebhookEmbed(
      String title2,
      String description2,
      String url2,
      Integer color2,
      boolean timestamp2,
      String authorName2,
      String authorUrl2,
      String authorIconUrl2,
      String footerText2,
      String footerIconUrl2,
      String imageUrl2,
      String thumbnailUrl2,
      boolean showScreenshot2,
      List fields2
   ) {
      this.title = title2;
      this.description = description2;
      this.url = url2;
      this.color = color2;
      this.timestamp = timestamp2;
      this.authorName = authorName2;
      this.authorUrl = authorUrl2;
      this.authorIconUrl = authorIconUrl2;
      this.footerText = footerText2;
      this.footerIconUrl = footerIconUrl2;
      this.imageUrl = imageUrl2;
      this.thumbnailUrl = thumbnailUrl2;
      this.showScreenshot = showScreenshot2;
      this.fields = fields2;
   }

   public WebhookEmbed(
      String str,
      String str2,
      String str3,
      Integer intVal,
      boolean flag,
      String str4,
      String str5,
      String str6,
      String str7,
      String str8,
      String str9,
      String str10,
      boolean flag2,
      List list,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 1) != 0) {
         str = "";
      }

      if ((idx & 2) != 0) {
         str2 = "";
      }

      if ((idx & 4) != 0) {
         str3 = "";
      }

      if ((idx & 8) != 0) {
         intVal = null;
      }

      if ((idx & 16) != 0) {
         flag = false;
      }

      if ((idx & 32) != 0) {
         str4 = "";
      }

      if ((idx & 64) != 0) {
         str5 = "";
      }

      if ((idx & 128) != 0) {
         str6 = "";
      }

      if ((idx & 256) != 0) {
         str7 = "";
      }

      if ((idx & 512) != 0) {
         str8 = "";
      }

      if ((idx & 1024) != 0) {
         str9 = "";
      }

      if ((idx & 2048) != 0) {
         str10 = "";
      }

      if ((idx & 4096) != 0) {
         flag2 = false;
      }

      if ((idx & 8192) != 0) {
         list = CollectionsKt.emptyList();
      }

      this(str, str2, str3, intVal, flag, str4, str5, str6, str7, str8, str9, str10, flag2, list);
   }

   public final String getTitle() {
      return this.title;
   }

   public final String getDescription() {
      return this.description;
   }

   public final String getUrl() {
      return this.url;
   }

   public final Integer getColor() {
      return this.color;
   }

   public final boolean isTimestamp() {
      return this.timestamp;
   }

   public final String getAuthorName() {
      return this.authorName;
   }

   public final String getAuthorUrl() {
      return this.authorUrl;
   }

   public final String getAuthorIconUrl() {
      return this.authorIconUrl;
   }

   public final String getFooterText() {
      return this.footerText;
   }

   public final String getFooterIconUrl() {
      return this.footerIconUrl;
   }

   public final String getImageUrl() {
      return this.imageUrl;
   }

   public final String getThumbnailUrl() {
      return this.thumbnailUrl;
   }

   public final boolean isShowScreenshot() {
      return this.showScreenshot;
   }

   public final List getFields() {
      return this.fields;
   }

   public final boolean isEmbedReady() {
      if (StringsKt.isBlank(this.title)
         && StringsKt.isBlank(this.description)
         && StringsKt.isBlank(this.authorName)
         && StringsKt.isBlank(this.footerText)
         && StringsKt.isBlank(this.imageUrl)
         && StringsKt.isBlank(this.thumbnailUrl)
         && !this.showScreenshot) {
         Iterable fields2 = this.fields;
         boolean flag;
         if (fields2 instanceof Collection && ((Collection)fields2).isEmpty()) {
            flag = false;
         } else {
            label124: {
               for (Object item : fields2) {
                  WebhookField webhookField = (WebhookField)item;
                  if (!StringsKt.isBlank(webhookField.getName()) || !StringsKt.isBlank(webhookField.getValue())) {
                     flag = true;
                     break label124;
                  }
               }

               flag = false;
            }
         }

         if (!flag) {
            return false;
         }
      }

      return true;
   }

   @Override
   public String toString() {
      List fields2 = this.fields;
      boolean showScreenshot2 = this.showScreenshot;
      String thumbnailUrl2 = this.thumbnailUrl;
      String imageUrl2 = this.imageUrl;
      String footerIconUrl2 = this.footerIconUrl;
      String footerText2 = this.footerText;
      String authorIconUrl2 = this.authorIconUrl;
      String authorUrl2 = this.authorUrl;
      String authorName2 = this.authorName;
      boolean timestamp2 = this.timestamp;
      Integer color2 = this.color;
      String url2 = this.url;
      String description2 = this.description;
      String title2 = this.title;
      return "WebhookEmbed(title="
         + title2
         + ", description="
         + description2
         + ", url="
         + url2
         + ", color="
         + color2
         + ", timestamp="
         + timestamp2
         + ", authorName="
         + authorName2
         + ", authorUrl="
         + authorUrl2
         + ", authorIconUrl="
         + authorIconUrl2
         + ", footerText="
         + footerText2
         + ", footerIconUrl="
         + footerIconUrl2
         + ", imageUrl="
         + imageUrl2
         + ", thumbnailUrl="
         + thumbnailUrl2
         + ", showScreenshot="
         + showScreenshot2
         + ", fields="
         + fields2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.title.hashCode();
      idx = idx * 31 + this.description.hashCode();
      idx = idx * 31 + this.url.hashCode();
      idx = idx * 31 + (this.color == null ? 0 : this.color.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.timestamp);
      idx = idx * 31 + this.authorName.hashCode();
      idx = idx * 31 + this.authorUrl.hashCode();
      idx = idx * 31 + this.authorIconUrl.hashCode();
      idx = idx * 31 + this.footerText.hashCode();
      idx = idx * 31 + this.footerIconUrl.hashCode();
      idx = idx * 31 + this.imageUrl.hashCode();
      idx = idx * 31 + this.thumbnailUrl.hashCode();
      idx = idx * 31 + Boolean.hashCode(this.showScreenshot);
      return idx * 31 + this.fields.hashCode();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof WebhookEmbed)) {
         return false;
      } else {
         WebhookEmbed webhookEmbed = (WebhookEmbed)other;
         if (!Objects.equals(this.title, webhookEmbed.title)) {
            return false;
         } else if (!Objects.equals(this.description, webhookEmbed.description)) {
            return false;
         } else if (!Objects.equals(this.url, webhookEmbed.url)) {
            return false;
         } else if (!Objects.equals(this.color, webhookEmbed.color)) {
            return false;
         } else if (this.timestamp != webhookEmbed.timestamp) {
            return false;
         } else if (!Objects.equals(this.authorName, webhookEmbed.authorName)) {
            return false;
         } else if (!Objects.equals(this.authorUrl, webhookEmbed.authorUrl)) {
            return false;
         } else if (!Objects.equals(this.authorIconUrl, webhookEmbed.authorIconUrl)) {
            return false;
         } else if (!Objects.equals(this.footerText, webhookEmbed.footerText)) {
            return false;
         } else if (!Objects.equals(this.footerIconUrl, webhookEmbed.footerIconUrl)) {
            return false;
         } else if (!Objects.equals(this.imageUrl, webhookEmbed.imageUrl)) {
            return false;
         } else if (!Objects.equals(this.thumbnailUrl, webhookEmbed.thumbnailUrl)) {
            return false;
         } else {
            return !(this.showScreenshot != webhookEmbed.showScreenshot) && (Objects.equals(this.fields, webhookEmbed.fields));
         }
      }
   }

   @JvmStatic
   public static final void writeSelf(WebhookEmbed webhookEmbed, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
      Lazy[] lazys = childSerializers;
      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 0)) || (!Objects.equals(webhookEmbed.title, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 0, webhookEmbed.title);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (!Objects.equals(webhookEmbed.description, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 1, webhookEmbed.description);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 2)) || (!Objects.equals(webhookEmbed.url, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 2, webhookEmbed.url);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 3)) || (webhookEmbed.color != null)) {
         compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 3, IntSerializer.INSTANCE, webhookEmbed.color);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 4)) || (webhookEmbed.timestamp)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 4, webhookEmbed.timestamp);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 5)) || (!Objects.equals(webhookEmbed.authorName, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 5, webhookEmbed.authorName);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 6)) || (!Objects.equals(webhookEmbed.authorUrl, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 6, webhookEmbed.authorUrl);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 7)) || (!Objects.equals(webhookEmbed.authorIconUrl, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 7, webhookEmbed.authorIconUrl);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 8)) || (!Objects.equals(webhookEmbed.footerText, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 8, webhookEmbed.footerText);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 9)) || (!Objects.equals(webhookEmbed.footerIconUrl, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 9, webhookEmbed.footerIconUrl);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 10)) || (!Objects.equals(webhookEmbed.imageUrl, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 10, webhookEmbed.imageUrl);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 11)) || (!Objects.equals(webhookEmbed.thumbnailUrl, ""))) {
         compositeEncoder.encodeStringElement(serialDescriptor, 11, webhookEmbed.thumbnailUrl);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 12)) || (webhookEmbed.showScreenshot)) {
         compositeEncoder.encodeBooleanElement(serialDescriptor, 12, webhookEmbed.showScreenshot);
      }

      if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 13)) || (!Objects.equals(webhookEmbed.fields, CollectionsKt.emptyList()))) {
         compositeEncoder.encodeSerializableElement(serialDescriptor, 13, (SerializationStrategy)lazys[13].getValue(), webhookEmbed.fields);
      }
   }

   public WebhookEmbed(
      int idx,
      String str,
      String str2,
      String str3,
      Integer intVal,
      boolean flag,
      String str4,
      String str5,
      String str6,
      String str7,
      String str8,
      String str9,
      String str10,
      boolean flag2,
      List list,
      SerializationConstructorMarker serializationMarker
   ) {
      if ((0 & idx) != 0) {
         PluginExceptionsKt.throwMissingFieldException(idx, 0, WebhookEmbed.Serializer.INSTANCE.getDescriptor());
      }

      super();
      if ((idx & 1) == 0) {
         this.title = "";
      } else {
         this.title = str;
      }

      if ((idx & 2) == 0) {
         this.description = "";
      } else {
         this.description = str2;
      }

      if ((idx & 4) == 0) {
         this.url = "";
      } else {
         this.url = str3;
      }

      if ((idx & 8) == 0) {
         this.color = null;
      } else {
         this.color = intVal;
      }

      if ((idx & 16) == 0) {
         this.timestamp = false;
      } else {
         this.timestamp = flag;
      }

      if ((idx & 32) == 0) {
         this.authorName = "";
      } else {
         this.authorName = str4;
      }

      if ((idx & 64) == 0) {
         this.authorUrl = "";
      } else {
         this.authorUrl = str5;
      }

      if ((idx & 128) == 0) {
         this.authorIconUrl = "";
      } else {
         this.authorIconUrl = str6;
      }

      if ((idx & 256) == 0) {
         this.footerText = "";
      } else {
         this.footerText = str7;
      }

      if ((idx & 512) == 0) {
         this.footerIconUrl = "";
      } else {
         this.footerIconUrl = str8;
      }

      if ((idx & 1024) == 0) {
         this.imageUrl = "";
      } else {
         this.imageUrl = str9;
      }

      if ((idx & 2048) == 0) {
         this.thumbnailUrl = "";
      } else {
         this.thumbnailUrl = str10;
      }

      if ((idx & 4096) == 0) {
         this.showScreenshot = false;
      } else {
         this.showScreenshot = flag2;
      }

      if ((idx & 8192) == 0) {
         this.fields = CollectionsKt.emptyList();
      } else {
         this.fields = list;
      }
   }

   public WebhookEmbed() {
      this(null, null, null, null, false, null, null, null, null, null, null, null, false, null, 16383, null);
   }

   public static final KSerializer createSerializer() {
      return new ArrayListSerializer(WebhookField.Serializer.INSTANCE);
   }

   public static final Lazy[] getChildSerializers() {
      return childSerializers;
   }

   static {
      Lazy[] lazys = new Lazy[]{
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         null,
         LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) WebhookEmbed::createSerializer))
      };
      childSerializers = lazys;
   }

   @Deprecated(
      message = "This synthesized declaration should not be used directly",
      level = DeprecationLevel.HIDDEN
   )
   public static final class Serializer implements GeneratedSerializer {
      public static final WebhookEmbed.Serializer INSTANCE = new WebhookEmbed.Serializer();
      public static final SerialDescriptor DESCRIPTOR;

      public final void serializeTyped(Encoder encoder, WebhookEmbed webhookEmbed) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
         WebhookEmbed.writeSelf(webhookEmbed, compositeEncoder, serialDescriptor);
         compositeEncoder.endStructure(serialDescriptor);
      }

      public final WebhookEmbed deserializeTyped(Decoder decoder) {
         SerialDescriptor serialDescriptor = DESCRIPTOR;
         boolean flag = true;
         int idx = 0;
         String str = null;
         String text = null;
         String text2 = null;
         Integer intVal = null;
         boolean matched = false;
         String text3 = null;
         String text4 = null;
         String text5 = null;
         String text6 = null;
         String text7 = null;
         String text8 = null;
         String text9 = null;
         boolean matched2 = false;
         List list = null;
         CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
         Lazy[] childSerializers2 = WebhookEmbed.getChildSerializers();
         if (compositeDecoder.decodeSequentially()) {
            str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
            idx |= 1;
            text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
            idx |= 2;
            text2 = compositeDecoder.decodeStringElement(serialDescriptor, 2);
            idx |= 4;
            intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, IntSerializer.INSTANCE, intVal);
            idx |= 8;
            matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
            idx |= 16;
            text3 = compositeDecoder.decodeStringElement(serialDescriptor, 5);
            idx |= 32;
            text4 = compositeDecoder.decodeStringElement(serialDescriptor, 6);
            idx |= 64;
            text5 = compositeDecoder.decodeStringElement(serialDescriptor, 7);
            idx |= 128;
            text6 = compositeDecoder.decodeStringElement(serialDescriptor, 8);
            idx |= 256;
            text7 = compositeDecoder.decodeStringElement(serialDescriptor, 9);
            idx |= 512;
            text8 = compositeDecoder.decodeStringElement(serialDescriptor, 10);
            idx |= 1024;
            text9 = compositeDecoder.decodeStringElement(serialDescriptor, 11);
            idx |= 2048;
            matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 12);
            idx |= 4096;
            list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 13, (DeserializationStrategy)childSerializers2[13].getValue(), list);
            idx |= 8192;
         } else {
            while (flag) {
               int index = compositeDecoder.decodeElementIndex(serialDescriptor);
               switch (index) {
                  case -1:
                     flag = false;
                     break;
                  case 0:
                     str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                     idx |= 1;
                     break;
                  case 1:
                     text = compositeDecoder.decodeStringElement(serialDescriptor, 1);
                     idx |= 2;
                     break;
                  case 2:
                     text2 = compositeDecoder.decodeStringElement(serialDescriptor, 2);
                     idx |= 4;
                     break;
                  case 3:
                     intVal = (Integer)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 3, IntSerializer.INSTANCE, intVal);
                     idx |= 8;
                     break;
                  case 4:
                     matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 4);
                     idx |= 16;
                     break;
                  case 5:
                     text3 = compositeDecoder.decodeStringElement(serialDescriptor, 5);
                     idx |= 32;
                     break;
                  case 6:
                     text4 = compositeDecoder.decodeStringElement(serialDescriptor, 6);
                     idx |= 64;
                     break;
                  case 7:
                     text5 = compositeDecoder.decodeStringElement(serialDescriptor, 7);
                     idx |= 128;
                     break;
                  case 8:
                     text6 = compositeDecoder.decodeStringElement(serialDescriptor, 8);
                     idx |= 256;
                     break;
                  case 9:
                     text7 = compositeDecoder.decodeStringElement(serialDescriptor, 9);
                     idx |= 512;
                     break;
                  case 10:
                     text8 = compositeDecoder.decodeStringElement(serialDescriptor, 10);
                     idx |= 1024;
                     break;
                  case 11:
                     text9 = compositeDecoder.decodeStringElement(serialDescriptor, 11);
                     idx |= 2048;
                     break;
                  case 12:
                     matched2 = compositeDecoder.decodeBooleanElement(serialDescriptor, 12);
                     idx |= 4096;
                     break;
                  case 13:
                     list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 13, (DeserializationStrategy)childSerializers2[13].getValue(), list);
                     idx |= 8192;
                     break;
                  default:
                     throw new UnknownFieldException(index);
               }
            }
         }

         compositeDecoder.endStructure(serialDescriptor);
         return new WebhookEmbed(idx, str, text, text2, intVal, matched, text3, text4, text5, text6, text7, text8, text9, matched2, list, null);
      }

      @Override
      public final SerialDescriptor getDescriptor() {
         return DESCRIPTOR;
      }

      @Override
      public final KSerializer[] childSerializers() {
         Lazy[] childSerializers2 = WebhookEmbed.getChildSerializers();
         return new KSerializer[]{
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BuiltinSerializersKt.getNullable(IntSerializer.INSTANCE),
            BooleanSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            StringSerializer.INSTANCE,
            BooleanSerializer.INSTANCE,
            (KSerializer)childSerializers2[13].getValue()
         };
      }


      @Override
      public void serialize(Encoder encoder, Object obj) {
         this.serializeTyped(encoder, (WebhookEmbed)obj);
      }

      @Override
      public Object deserialize(Decoder decoder) {
         return this.deserializeTyped(decoder);
      }

      static {
         PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
            "zip.nebula.client.network.dto.WebhookEmbed", INSTANCE, 14
         );
         pluginGeneratedSerialDescriptor.addElement("title", true);
         pluginGeneratedSerialDescriptor.addElement("description", true);
         pluginGeneratedSerialDescriptor.addElement("url", true);
         pluginGeneratedSerialDescriptor.addElement("color", true);
         pluginGeneratedSerialDescriptor.addElement("timestamp", true);
         pluginGeneratedSerialDescriptor.addElement("authorName", true);
         pluginGeneratedSerialDescriptor.addElement("authorUrl", true);
         pluginGeneratedSerialDescriptor.addElement("authorIconUrl", true);
         pluginGeneratedSerialDescriptor.addElement("footerText", true);
         pluginGeneratedSerialDescriptor.addElement("footerIconUrl", true);
         pluginGeneratedSerialDescriptor.addElement("imageUrl", true);
         pluginGeneratedSerialDescriptor.addElement("thumbnailUrl", true);
         pluginGeneratedSerialDescriptor.addElement("showScreenshot", true);
         pluginGeneratedSerialDescriptor.addElement("fields", true);
         DESCRIPTOR = pluginGeneratedSerialDescriptor;
      }
   }

}
