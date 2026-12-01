package zip.nebula.client.ui.image;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.StrokeCap;
import androidx.compose.ui.graphics.StrokeJoin;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.xml.parsers.DocumentBuilderFactory;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Ref.DoubleRef;
import kotlin.ranges.RangesKt;
import kotlin.text.CharsKt;
import kotlin.text.StringsKt;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.NodeList;
import zip.nebula.client.ui.render.canvas.NebulaPath;
import zip.nebula.client.ui.render.canvas.PathFlattener;
import zip.nebula.client.ui.render.canvas.PathStrokeTessellator;
import zip.nebula.client.ui.render.world.PolygonContour;
import zip.nebula.client.ui.render.world.ScanlineRasterizer;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
public final class SvgDocument {
   public static final SvgDocument.Companion COMPANION = new SvgDocument.Companion(null);
   public final float width;
   public final float height;
   public final float[] viewBox;
   public final List layers;

   private static final void compositePolygons(
      int idx, int index, int offset, float[] floatVals, float[] floatVals2, float[] floatVals3, float[] floatVals4, List list, int step, boolean flag
   ) {
      if (!list.isEmpty()) {
         byte[] byteVals = ScanlineRasterizer.INSTANCE.resolveFlagByte(list, idx, index, 0.0F, 0.0F, flag);
         float amount = (float)(step >>> 24 & 0xFF) / 255.0F;
         float amount2 = (float)(step >>> 16 & 0xFF) / 255.0F * amount;
         float amount3 = (float)(step >>> 8 & 0xFF) / 255.0F * amount;
         float amount4 = (float)(step & 0xFF) / 255.0F * amount;

         for (int i = 0; i < offset; i++) {
            float amount5 = (float)(byteVals[i] & 255) / 255.0F;
            if (amount5 != 0.0F) {
               float amount6 = 1.0F - amount * amount5;
               floatVals[i] = amount2 * amount5 + floatVals[i] * amount6;
               floatVals2[i] = amount3 * amount5 + floatVals2[i] * amount6;
               floatVals3[i] = amount4 * amount5 + floatVals3[i] * amount6;
               floatVals4[i] = amount * amount5 + floatVals4[i] * amount6;
            }
         }
      }
   }

   public final float getHeight() {
      return this.height;
   }

   public final int[] rasterizeToArgb(int idx, int index) {
      int index2 = idx * index;
      float[] floatVals = new float[index2];
      float[] floatVals2 = new float[index2];
      float[] floatVals3 = new float[index2];
      float[] floatVals4 = new float[index2];
      float amount = (float)idx / this.viewBox[2];
      float amount2 = (float)index / this.viewBox[3];
      float amount3 = Math.max(amount, amount2);
      float amount4 = 0.03F / amount3;

      for (SvgDocument.ShapeLayer shapeLayer : ((Iterable<SvgDocument.ShapeLayer>)(this.layers))) {
         List list = PathFlattener.flattenWithDefaults(PathFlattener.INSTANCE, shapeLayer.getPath(), amount4, null, 4, null);
         Integer fillColor = shapeLayer.getFillColor();
         if (fillColor != null) {
            int index3 = fillColor.intValue();
            compositePolygons(idx, index, index2, floatVals, floatVals2, floatVals3, floatVals4, transformPolygonsToViewport(this, amount, amount2, list), index3, shapeLayer.isEvenOddFill());
         }

         fillColor = shapeLayer.getStrokeColor();
         if (fillColor != null) {
            int index4 = fillColor.intValue();
            if (shapeLayer.getStrokeWidth() > 0.0F) {
               List list2 = PathStrokeTessellator.INSTANCE
                  .tessellateStroke(list, shapeLayer.getStrokeWidth(), shapeLayer.getStrokeCap(), shapeLayer.getStrokeJoin(), shapeLayer.getStrokeMiterLimit(), amount4);
               compositePolygons(idx, index, index2, floatVals, floatVals2, floatVals3, floatVals4, transformPolygonsToViewport(this, amount, amount2, list2), index4, false);
            }
         }
      }

      int index5 = 0;

      int[] idxs;
      for (idxs = new int[index2]; index5 < index2; index5++) {
         float amount5 = floatVals4[index5];
         int index6;
         if (amount5 <= 0.0F) {
            index6 = 0;
         } else {
            int index7 = RangesKt.coerceIn((int)(amount5 * 255.0F + 0.5F), 0, 255);
            int index8 = RangesKt.coerceIn((int)(floatVals[index5] / amount5 * 255.0F + 0.5F), 0, 255);
            int index9 = RangesKt.coerceIn((int)(floatVals2[index5] / amount5 * 255.0F + 0.5F), 0, 255);
            int index10 = RangesKt.coerceIn((int)(floatVals3[index5] / amount5 * 255.0F + 0.5F), 0, 255);
            index6 = index7 << 24 | index8 << 16 | index9 << 8 | index10;
         }

         idxs[index5] = index6;
      }

      return idxs;
   }

   public final float getWidth() {
      return this.width;
   }

   private static final List transformPolygonsToViewport(SvgDocument svgDocument, float floatVal, float floatVal2, List list) {
      Iterable iterable = list;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         PolygonContour polygonContour = (PolygonContour)item;
         int idx = 0;
         int count = polygonContour.getCount();

         float[] floatVals;
         for (floatVals = new float[count]; idx < count; idx++) {
            floatVals[idx] = (polygonContour.getFactorArray()[idx] - svgDocument.viewBox[0]) * floatVal;
         }

         idx = 0;
         count = polygonContour.getCount();

         for (floatVals = new float[count]; idx < count; idx++) {
            floatVals[idx] = (polygonContour.getPrimaryFactorArray()[idx] - svgDocument.viewBox[1]) * floatVal2;
         }

         boolean isEnabled = polygonContour.isEnabled();
         int count2 = polygonContour.getCount();
         list2.add(new PolygonContour(floatVals, floatVals, count2, isEnabled));
      }

      return (List)list2;
   }

   public SvgDocument(float floatVal, float floatVal2, float[] floatVals, List list, DefaultConstructorMarker defaultMarker) {
      this(floatVal, floatVal2, floatVals, list);
   }

   public SvgDocument(float width2, float height2, float[] viewBox2, List layers2) {
      this.width = width2;
      this.height = height2;
      this.viewBox = viewBox2;
      this.layers = layers2;
   }

   public static final class PathDataParser {
      public static final SvgDocument.PathDataParser INSTANCE = new SvgDocument.PathDataParser();

      private static final float transformArcPointX(double doubleVal, DoubleRef doubleRef, double doubleVal2, DoubleRef doubleRef2, double doubleVal3, double doubleVal4, double doubleVal5) {
         return (float)(doubleVal + doubleRef.element * doubleVal4 * doubleVal2 - doubleRef2.element * doubleVal5 * doubleVal3);
      }

      private double signedVectorAngle(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
         double value = doubleVal * doubleVal3 + doubleVal2 * doubleVal4;
         double value2 = Math.hypot(doubleVal, doubleVal2) * Math.hypot(doubleVal3, doubleVal4);
         double value3 = Math.acos(RangesKt.coerceIn(value / value2, -1.0, 1.0));
         if (doubleVal * doubleVal4 - doubleVal2 * doubleVal3 < 0.0) {
            value3 = -value3;
         }

         return value3;
      }

      public final NebulaPath parsePathData(String str) {
         NebulaPath nebulaPath = new NebulaPath();
         SvgDocument.PathDataParser.PathTokenizer pathTokenizer = new SvgDocument.PathDataParser.PathTokenizer(str);
         float amount = 0.0F;
         float amount2 = 0.0F;
         float amount3 = 0.0F;
         float amount4 = 0.0F;
         float amount5 = 0.0F;
         float amount6 = 0.0F;
         char ch = ' ';

         for (char ch2 = ' '; !pathTokenizer.isAtEnd(); ch = ch2) {
            Character character = pathTokenizer.readCommandOrNull();
            if (character != null) {
               ch2 = character;
            } else {
               if (ch2 == ' ') {
                  return null;
               }

               if (ch2 == 'Z' || ch2 == 'z') {
                  return nebulaPath;
               }

               if (ch2 == 'M') {
                  ch2 = 'L';
               } else if (ch2 == 'm') {
                  ch2 = 'l';
               }
            }

            boolean isLowerCase = Character.isLowerCase(ch2);
            float amount7 = isLowerCase ? amount : 0.0F;
            float amount8 = isLowerCase ? amount2 : 0.0F;
            switch (Character.toUpperCase(ch2)) {
               case 'A':
                  float amount9 = Math.abs(pathTokenizer.readFloat());
                  float amount10 = Math.abs(pathTokenizer.readFloat());
                  float amount11 = pathTokenizer.readFloat();
                  boolean flag = pathTokenizer.readArcFlag();
                  boolean matched = pathTokenizer.readArcFlag();
                  float amount12 = amount7 + pathTokenizer.readFloat();
                  float amount13 = amount8 + pathTokenizer.readFloat();
                  this.appendEllipticalArc(nebulaPath, amount, amount2, amount9, amount10, amount11, flag, matched, amount12, amount13);
                  amount = amount12;
                  amount2 = amount13;
                  break;
               case 'C':
                  float amount14 = amount7 + pathTokenizer.readFloat();
                  float amount15 = amount8 + pathTokenizer.readFloat();
                  amount5 = amount7 + pathTokenizer.readFloat();
                  amount6 = amount8 + pathTokenizer.readFloat();
                  amount = amount7 + pathTokenizer.readFloat();
                  amount2 = amount8 + pathTokenizer.readFloat();
                  nebulaPath.cubicTo(amount14, amount15, amount5, amount6, amount, amount2);
                  break;
               case 'H':
                  amount = amount7 + pathTokenizer.readFloat();
                  nebulaPath.lineTo(amount, amount2);
                  break;
               case 'L':
                  amount = amount7 + pathTokenizer.readFloat();
                  amount2 = amount8 + pathTokenizer.readFloat();
                  nebulaPath.lineTo(amount, amount2);
                  break;
               case 'M':
                  amount = amount7 + pathTokenizer.readFloat();
                  amount2 = amount8 + pathTokenizer.readFloat();
                  nebulaPath.moveTo(amount, amount2);
                  amount3 = amount;
                  amount4 = amount2;
                  break;
               case 'Q':
                  amount5 = amount7 + pathTokenizer.readFloat();
                  amount6 = amount8 + pathTokenizer.readFloat();
                  amount = amount7 + pathTokenizer.readFloat();
                  amount2 = amount8 + pathTokenizer.readFloat();
                  nebulaPath.quadraticTo(amount5, amount6, amount, amount2);
                  break;
               case 'S':
                  boolean matched2 = Character.toUpperCase(ch) == 'C' || Character.toUpperCase(ch) == 'S';
                  float amount16 = matched2 ? (float)2 * amount - amount5 : amount;
                  float amount17 = matched2 ? (float)2 * amount2 - amount6 : amount2;
                  amount5 = amount7 + pathTokenizer.readFloat();
                  amount6 = amount8 + pathTokenizer.readFloat();
                  amount = amount7 + pathTokenizer.readFloat();
                  amount2 = amount8 + pathTokenizer.readFloat();
                  nebulaPath.cubicTo(amount16, amount17, amount5, amount6, amount, amount2);
                  break;
               case 'T':
                  boolean matched3 = Character.toUpperCase(ch) == 'Q' || Character.toUpperCase(ch) == 'T';
                  amount5 = matched3 ? (float)2 * amount - amount5 : amount;
                  amount6 = matched3 ? (float)2 * amount2 - amount6 : amount2;
                  amount = amount7 + pathTokenizer.readFloat();
                  amount2 = amount8 + pathTokenizer.readFloat();
                  nebulaPath.quadraticTo(amount5, amount6, amount, amount2);
                  break;
               case 'V':
                  amount2 = amount8 + pathTokenizer.readFloat();
                  nebulaPath.lineTo(amount, amount2);
                  break;
               case 'Z':
                  nebulaPath.close();
                  amount = amount3;
                  amount2 = amount4;
                  break;
               default:
                  return nebulaPath;
            }
         }

         return nebulaPath;
      }

      private static final float transformArcPointY(double doubleVal, DoubleRef doubleRef, double doubleVal2, DoubleRef doubleRef2, double doubleVal3, double doubleVal4, double doubleVal5) {
         return (float)(doubleVal + doubleRef.element * doubleVal4 * doubleVal2 + doubleRef2.element * doubleVal5 * doubleVal3);
      }

      private void appendEllipticalArc(
         NebulaPath nebulaPath, float floatVal, float floatVal2, float floatVal3, float floatVal4, float floatVal5, boolean flag, boolean flag2, float floatVal6, float floatVal7
      ) {
         if (floatVal != floatVal6 || floatVal2 != floatVal7) {
            if (floatVal3 != 0.0F && floatVal4 != 0.0F) {
               double value = Math.toRadians((double)floatVal5);
               double value2 = Math.cos(value);
               double value3 = Math.sin(value);
               double value4 = (double)(floatVal - floatVal6) / 2.0;
               double value5 = (double)(floatVal2 - floatVal7) / 2.0;
               double value6 = value2 * value4 + value3 * value5;
               double value7 = -value3 * value4 + value2 * value5;
               DoubleRef doubleRef = new DoubleRef();
               doubleRef.element = (double)floatVal3;
               DoubleRef doubleRef2 = new DoubleRef();
               doubleRef2.element = (double)floatVal4;
               double value8 = value6 * value6 / (doubleRef.element * doubleRef.element) + value7 * value7 / (doubleRef2.element * doubleRef2.element);
               if (value8 > 1.0) {
                  doubleRef.element = doubleRef.element * Math.sqrt(value8);
                  doubleRef2.element = doubleRef2.element * Math.sqrt(value8);
               }

               double value9 = doubleRef.element * doubleRef.element * doubleRef2.element * doubleRef2.element
                  - doubleRef.element * doubleRef.element * value7 * value7
                  - doubleRef2.element * doubleRef2.element * value6 * value6;
               double value10 = doubleRef.element * doubleRef.element * value7 * value7 + doubleRef2.element * doubleRef2.element * value6 * value6;
               double value11 = Math.sqrt(Math.max(0.0, value9 / value10));
               if (flag == flag2) {
                  value11 = -value11;
               }

               double value12 = value11 * doubleRef.element * value7 / doubleRef2.element;
               double value13 = -value11 * doubleRef2.element * value6 / doubleRef.element;
               double value14 = value2 * value12 - value3 * value13 + (double)(floatVal + floatVal6) / 2.0;
               double value15 = value3 * value12 + value2 * value13 + (double)(floatVal2 + floatVal7) / 2.0;
               double value16 = (value6 - value12) / doubleRef.element;
               double value17 = (value7 - value13) / doubleRef2.element;
               double value18 = (-value6 - value12) / doubleRef.element;
               double value19 = (-value7 - value13) / doubleRef2.element;
               double value20 = this.signedVectorAngle(1.0, 0.0, value16, value17);
               double value21 = this.signedVectorAngle(value16, value17, value18, value19);
               if (!flag2 && value21 > 0.0) {
                  value21 -= Math.PI * 2;
               }

               if (flag2 && value21 < 0.0) {
                  value21 += Math.PI * 2;
               }

               int idx = RangesKt.coerceAtLeast((int)Math.ceil(Math.abs(value21) / (Math.PI / 2) - 1.0E-6), 1);
               double value22 = value21 / (double)idx;
               double value23 = 1.3333333333333333 * Math.tan(value22 / (double)4);
               double value24 = value20;

               for (int i = 0; i < idx; i++) {
                  double value25 = value24 + value22;
                  double value26 = Math.cos(value24);
                  double value27 = Math.sin(value24);
                  double value28 = Math.cos(value25);
                  double value29 = Math.sin(value25);
                  double value30 = value26 - value23 * value27;
                  double value31 = value27 + value23 * value26;
                  double value32 = value28 + value23 * value29;
                  double value33 = value29 - value23 * value28;
                  if (i == idx - 1) {
                     nebulaPath.cubicTo(
                        transformArcPointX(value14, doubleRef, value2, doubleRef2, value3, value30, value31),
                        transformArcPointY(value15, doubleRef, value3, doubleRef2, value2, value30, value31),
                        transformArcPointX(value14, doubleRef, value2, doubleRef2, value3, value32, value33),
                        transformArcPointY(value15, doubleRef, value3, doubleRef2, value2, value32, value33),
                        floatVal6,
                        floatVal7
                     );
                  } else {
                     nebulaPath.cubicTo(
                        transformArcPointX(value14, doubleRef, value2, doubleRef2, value3, value30, value31),
                        transformArcPointY(value15, doubleRef, value3, doubleRef2, value2, value30, value31),
                        transformArcPointX(value14, doubleRef, value2, doubleRef2, value3, value32, value33),
                        transformArcPointY(value15, doubleRef, value3, doubleRef2, value2, value32, value33),
                        transformArcPointX(value14, doubleRef, value2, doubleRef2, value3, value28, value29),
                        transformArcPointY(value15, doubleRef, value3, doubleRef2, value2, value28, value29)
                     );
                  }

                  value24 = value25;
               }
            } else {
               nebulaPath.lineTo(floatVal6, floatVal7);
            }
         }
      }

      public static final class PathTokenizer {
         public final String data;
         public int index;

         public final void skipSeparators() {
            while (
               this.index < this.data.length() && (CharsKt.isWhitespace(this.data.charAt(this.index)) || this.data.charAt(this.index) == ',')
            ) {
               int idx = this.index++;
            }
         }

         public final boolean isAtEnd() {
            this.skipSeparators();
            return this.index >= this.data.length();
         }

         public final float readFloat() {
            Float amount = this.readFloatOrNull();
            if (amount != null) {
               return amount;
            } else {
               throw new IllegalArgumentException("Expected a number at " + this.index + " in path data");
            }
         }

         public final boolean hasNextNumber() {
            this.skipSeparators();
            if (this.index >= this.data.length()) {
               return false;
            } else {
               char ch = this.data.charAt(this.index);
               return Character.isDigit(ch) || ch == '-' || ch == '+' || ch == '.';
            }
         }

         public final boolean readArcFlag() {
            this.skipSeparators();
            Character orNull = StringsKt.getOrNull(this.data, this.index);
            if (orNull != null) {
               char ch = orNull;
               int idx = this.index++;
               return ch == '1';
            } else {
               throw new IllegalArgumentException("Expected a flag at " + this.index + " in path data");
            }
         }

         public final Character readCommandOrNull() {
            this.skipSeparators();
            if (this.index >= this.data.length()) {
               return null;
            } else {
               char ch = this.data.charAt(this.index);
               if (Character.isLetter(ch) && ch != 'e' && ch != 'E') {
                  int idx = this.index++;
                  return ch;
               } else {
                  return null;
               }
            }
         }

         public PathTokenizer(String data2) {
            this.data = data2;
         }

         public final Float readFloatOrNull() {
            if (!this.hasNextNumber()) {
               return null;
            } else {
               int index2 = this.index;
               if (this.data.charAt(this.index) == '-' || this.data.charAt(this.index) == '+') {
                  int idx = this.index++;
               }

               boolean flag = false;

               while (this.index < this.data.length()) {
                  char ch = this.data.charAt(this.index);
                  if (Character.isDigit(ch)) {
                     int index3 = this.index++;
                  } else {
                     if (ch != '.' || flag) {
                        if ((ch == 'e' || ch == 'E')
                           && this.index + 1 < this.data.length()
                           && (
                              Character.isDigit(this.data.charAt(this.index + 1))
                                 || this.data.charAt(this.index + 1) == '-'
                                 || this.data.charAt(this.index + 1) == '+'
                           )) {
                           this.index += 2;

                           while (this.index < this.data.length() && Character.isDigit(this.data.charAt(this.index))) {
                              int index4 = this.index++;
                           }
                        }
                        break;
                     }

                     flag = true;
                     int index5 = this.index++;
                  }
               }

               return StringsKt.toFloatOrNull(this.data.substring(index2, this.index));
            }
         }
      }
   }

   public static final class Companion {
      private float parseLength(String str) {
         Float amount = StringsKt.toFloatOrNull(StringsKt.removeSuffix(StringsKt.trim(str).toString(), "px"));
         return amount != null ? amount : 0.0F;
      }

      private void collectElementLayers(Element element, SvgDocument.Style style, List list) {
         SvgDocument.Style style2;
         label113: {
            NebulaPath nebulaPath;
            label114: {
               style2 = this.resolveElementStyle(element, style);
               String trimmed = KotlinStringUtils.substringAfter(element.getTagName(), ':');
               switch (trimmed.hashCode()) {
                  case -1656480802:
                     if (!trimmed.equals("ellipse")) {
                        return;
                     }

                     float amount = this.parseAttributeLength(element, "rx");
                     float amount2 = this.parseAttributeLength(element, "ry");
                     if (amount <= 0.0F || amount2 <= 0.0F) {
                        return;
                     }

                     float amount3 = this.parseAttributeLength(element, "cx");
                     float amount4 = this.parseAttributeLength(element, "cy");
                     NebulaPath nebulaPath2 = new NebulaPath();
                     boolean flag = false;
                     nebulaPath2.addOval(new Rect(amount3 - amount, amount4 - amount2, amount3 + amount, amount4 + amount2));
                     nebulaPath = nebulaPath2;
                     break label114;
                  case -1360216880:
                     if (!trimmed.equals("circle")) {
                        return;
                     }

                     float amount5 = this.parseAttributeLength(element, "r");
                     if (amount5 <= 0.0F) {
                        return;
                     }

                     float amount6 = this.parseAttributeLength(element, "cx");
                     float amount7 = this.parseAttributeLength(element, "cy");
                     NebulaPath nebulaPath3 = new NebulaPath();
                     boolean matched = false;
                     nebulaPath3.addOval(new Rect(amount6 - amount5, amount7 - amount5, amount6 + amount5, amount7 + amount5));
                     nebulaPath = nebulaPath3;
                     break label114;
                  case -397519558:
                     if (!trimmed.equals("polygon")) {
                        return;
                     }
                     break;
                  case 103:
                     if (!trimmed.equals("g")) {
                        return;
                     }
                     break label113;
                  case 114276:
                     if (!trimmed.equals("svg")) {
                        return;
                     }
                     break label113;
                  case 3321844:
                     if (!trimmed.equals("line")) {
                        return;
                     }

                     NebulaPath nebulaPath4 = new NebulaPath();
                     boolean matched2 = false;
                     nebulaPath4.moveTo(SvgDocument.COMPANION.parseAttributeLength(element, "x1"), SvgDocument.COMPANION.parseAttributeLength(element, "y1"));
                     nebulaPath4.lineTo(SvgDocument.COMPANION.parseAttributeLength(element, "x2"), SvgDocument.COMPANION.parseAttributeLength(element, "y2"));
                     nebulaPath = nebulaPath4;
                     break label114;
                  case 3433509:
                     if (!trimmed.equals("path")) {
                        return;
                     }

                     nebulaPath = SvgDocument.PathDataParser.INSTANCE.parsePathData(element.getAttribute("d"));
                     break label114;
                  case 3496420:
                     if (!trimmed.equals("rect")) {
                        return;
                     }

                     nebulaPath = this.parseRectElement(element);
                     break label114;
                  case 561938880:
                     if (!trimmed.equals("polyline")) {
                        return;
                     }
                     break;
                  default:
                     return;
               }

               float[] floatVals = this.parseFloatList(element.getAttribute("points"));
               if (floatVals.length < 4) {
                  return;
               }

               NebulaPath nebulaPath5 = new NebulaPath();
               NebulaPath nebulaPath6 = nebulaPath5;
               nebulaPath5.moveTo(floatVals[0], floatVals[1]);
               int idx = 1;

               for (int i = floatVals.length / 2; idx < i; idx++) {
                  nebulaPath6.lineTo(floatVals[idx * 2], floatVals[idx * 2 + 1]);
               }

               if (element.getTagName().endsWith("polygon")) {
                  nebulaPath6.close();
               }

               nebulaPath = nebulaPath5;
            }

            if (nebulaPath == null) {
               return;
            }

            NebulaPath nebulaPath7 = nebulaPath;
            Integer intVal = this.resolvePaintColor(style2.getFill(), style2.getColor(), style2.getFillOpacity() * style2.getOpacity());
            Integer intVal2 = this.resolvePaintColor(style2.getStroke(), style2.getColor(), style2.getStrokeOpacity() * style2.getOpacity());
            if (intVal == null && intVal2 == null) {
               return;
            }

            list.add(
               new SvgDocument.ShapeLayer(
                  nebulaPath7,
                  intVal,
                  Objects.equals(style2.getFillRule(), "evenodd"),
                  intVal2,
                  style2.getStrokeWidth(),
                  style2.getCap(),
                  style2.getJoin(),
                  style2.getMiter(),
                  null
               )
            );
            return;
         }

         NodeList childNodes = element.getChildNodes();
         int index2 = 0;

         for (int j = childNodes.getLength(); index2 < j; index2++) {
            org.w3c.dom.Node node = childNodes.item(index2);
            Element element2 = node instanceof Element ? (Element)node : null;
            if (node instanceof Element) {
               Element element3 = element2;
               SvgDocument.COMPANION.collectElementLayers(element3, style2, list);
            }
         }
      }

      public final SvgDocument parse(byte[] byteVals) {
      try {
         Element element;
         float amount;
         float amount2;
         float[] floatVals;
         label72: {
            DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();
            documentBuilderFactory.setFeature("http://javax.xml.XMLConstants/feature/secure-processing", true);
            documentBuilderFactory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            documentBuilderFactory.setNamespaceAware(false);
            element = documentBuilderFactory.newDocumentBuilder().parse(new ByteArrayInputStream(byteVals)).getDocumentElement();
            amount = this.parseLength(element.getAttribute("width"));
            amount2 = this.parseLength(element.getAttribute("height"));
            String attribute = element.getAttribute("viewBox");
            String str = !StringsKt.isBlank(attribute) ? attribute : null;
            if (str != null) {
               String text = str;
               floatVals = SvgDocument.COMPANION.parseFloatList(text);
               if (floatVals != null) {
                  float[] floatVals2 = floatVals;
                  floatVals = floatVals2.length == 4 && floatVals2[2] > 0.0F && floatVals2[3] > 0.0F ? floatVals2 : null;
                  if ((floatVals2.length == 4 && floatVals2[2] > 0.0F && floatVals2[3] > 0.0F ? floatVals2 : null) != null) {
                     break label72;
                  }
               }
            }

            float[] floatVals3 = new float[]{0.0F, 0.0F, 0.0F, 0.0F};
            Float amount3 = amount;
            float amount4 = amount3.floatValue();
            byte sizeDp = 2;
            boolean matched = amount4 > 0.0F;
            floatVals3[sizeDp] = (matched ? amount3 : null) != null ? matched ? amount3 : null : 1.0F;
            amount3 = amount2;
            amount4 = amount3.floatValue();
            sizeDp = 3;
            matched = amount4 > 0.0F;
            floatVals3[sizeDp] = (matched ? amount3 : null) != null ? matched ? amount3 : null : 1.0F;
            floatVals = floatVals3;
         }

         float[] floatVals4 = floatVals;
         ArrayList list = new ArrayList();
         this.collectElementLayers(element, new SvgDocument.Style(null, 0.0F, null, null, 0.0F, 0.0F, 0, 0, 0.0F, null, 0.0F, 2047, null), list);
         return new SvgDocument(amount, amount2, floatVals4, list, null);
      
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

      private SvgDocument.Style resolveElementStyle(Element element, SvgDocument.Style style) {
      Float amount = null;
         HashMap map = new HashMap();
         NamedNodeMap attributes = element.getAttributes();
         int idx = 0;

         for (int i = attributes.getLength(); idx < i; idx++) {
            org.w3c.dom.Node node = attributes.item(idx);
            Map map2 = map;
            String nodeName = node.getNodeName();
            String str = StringsKt.trim(node.getNodeValue()).toString();
            map2.put(nodeName, str);
         }

         CharSequence attribute = element.getAttribute("style");
         char[] chs = new char[]{';'};
         Iterable iterable = KotlinReflectBridge.StringsKt_split$default_2(attribute, chs, false, 0, 6, null);

         for (Object item : iterable) {
            String text = (String)item;
            String text2 = StringsKt.trim(StringsKt.substringBefore(text, ':', "")).toString();
            if (text2.length() > 0) {
               map.put(text2, StringsKt.trim(KotlinStringUtils.substringAfter(text, ':')).toString());
            }
         }

         SvgDocument.Style style2 = SvgDocument.Style.copyWithDefaults(
            style, null, 0.0F, null, null, 0.0F, 0.0F, 0, 0, 0.0F, null, 1.0F, 1023, null
         );
         String text3 = (String)map.get("fill");
         if (text3 != null) {
            String text4 = text3;
            style2 = SvgDocument.Style.copyWithDefaults(style2, text4, 0.0F, null, null, 0.0F, 0.0F, 0, 0, 0.0F, null, 0.0F, 2046, null);
         }

         String text5 = (String)map.get("fill-opacity");
         if (text5 != null) {
            Float amount2 = StringsKt.toFloatOrNull(text5);
            if (amount2 != null) {
               float amount3 = amount2.floatValue();
               style2 = SvgDocument.Style.copyWithDefaults(style2, null, amount3, null, null, 0.0F, 0.0F, 0, 0, 0.0F, null, 0.0F, 2045, null);
            }
         }

         String text6 = (String)map.get("fill-rule");
         if (text6 != null) {
            String text7 = text6;
            style2 = SvgDocument.Style.copyWithDefaults(style2, null, 0.0F, text7, null, 0.0F, 0.0F, 0, 0, 0.0F, null, 0.0F, 2043, null);
         }

         String text8 = (String)map.get("stroke");
         if (text8 != null) {
            String text9 = text8;
            style2 = SvgDocument.Style.copyWithDefaults(style2, null, 0.0F, null, text9, 0.0F, 0.0F, 0, 0, 0.0F, null, 0.0F, 2039, null);
         }

         String text10 = (String)map.get("stroke-opacity");
         if (text10 != null) {
            Float amount4 = StringsKt.toFloatOrNull(text10);
            if (amount4 != null) {
               float amount5 = amount4.floatValue();
               style2 = SvgDocument.Style.copyWithDefaults(style2, null, 0.0F, null, null, amount5, 0.0F, 0, 0, 0.0F, null, 0.0F, 2031, null);
            }
         }

         String text11 = (String)map.get("stroke-width");
         if (text11 != null) {
            String text12 = text11;
            style2 = SvgDocument.Style.copyWithDefaults(
               style2, null, 0.0F, null, null, 0.0F, SvgDocument.COMPANION.parseLength(text12), 0, 0, 0.0F, null, 0.0F, 2015, null
            );
         }

         String text13 = (String)map.get("stroke-miterlimit");
         if (text13 != null) {
            Float amount6 = StringsKt.toFloatOrNull(text13);
            if (amount6 != null) {
               float amount7 = amount6.floatValue();
               style2 = SvgDocument.Style.copyWithDefaults(style2, null, 0.0F, null, null, 0.0F, 0.0F, 0, 0, amount7, null, 0.0F, 1791, null);
            }
         }

         String text14 = (String)map.get("color");
         if (text14 != null) {
            String text15 = text14;
            style2 = SvgDocument.Style.copyWithDefaults(style2, null, 0.0F, null, null, 0.0F, 0.0F, 0, 0, 0.0F, text15, 0.0F, 1535, null);
         }

         String text16 = (String)map.get("stroke-linecap");
         if (text16 != null) {
            String text17 = text16;
            style2 = SvgDocument.Style.copyWithDefaults(
               style2,
               null,
               0.0F,
               null,
               null,
               0.0F,
               0.0F,
               Objects.equals(text17, "round")
                  ? ComposeGraphics.strokeCapRound()
                  : (
                     Objects.equals(text17, "square")
                        ? ComposeGraphics.strokeCapSquare()
                        : ComposeGraphics.strokeCapButt()
                  ),
               0,
               0.0F,
               null,
               0.0F,
               1983,
               null
            );
         }

         String text18 = (String)map.get("stroke-linejoin");
         if (text18 != null) {
            String text19 = text18;
            style2 = SvgDocument.Style.copyWithDefaults(
               style2,
               null,
               0.0F,
               null,
               null,
               0.0F,
               0.0F,
               0,
               Objects.equals(text19, "round")
                  ? ComposeGraphics.strokeJoinRound()
                  : (
                     Objects.equals(text19, "bevel")
                        ? ComposeGraphicsReflectBridge.StrokeJoin$Companion_getBevel_LxFBmk8(StrokeJoin.Companion)
                        : ComposeGraphicsReflectBridge.StrokeJoin$Companion_getMiter_LxFBmk8(StrokeJoin.Companion)
                  ),
               0.0F,
               null,
               0.0F,
               1919,
               null
            );
         }

         label85: {
            String text20 = (String)map.get("opacity");
            if (text20 != null) {
               Float amount8 = StringsKt.toFloatOrNull(text20);
               if (amount8 != null) {
                  amount = amount8;
                  break label85;
               }
            }

            amount = 1.0F;
         }

         float amount9 = amount;
         return SvgDocument.Style.copyWithDefaults(style2, null, 0.0F, null, null, 0.0F, 0.0F, 0, 0, 0.0F, null, style.getOpacity() * amount9, 1023, null);
      }

      private Integer resolvePaintColor(String str, String str2, float floatVal) {
         String text = Objects.equals(str, "currentColor") ? str2 : str;
         Integer intVal = this.parseColor(text);
         if (intVal != null) {
            int idx = intVal;
            int index2 = (int)((float)(idx >>> 24 & 0xFF) * RangesKt.coerceIn(floatVal, 0.0F, 1.0F) + 0.5F);
            return index2 == 0 ? null : index2 << 24 | idx & 16777215;
         } else {
            return null;
         }
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }

      private NebulaPath parseRectElement(Element element) {
         float amount = this.parseAttributeLength(element, "x");
         float amount2 = this.parseAttributeLength(element, "y");
         float amount3 = this.parseAttributeLength(element, "width");
         float amount4 = this.parseAttributeLength(element, "height");
         if (!(amount3 <= 0.0F) && !(amount4 <= 0.0F)) {
            String attribute = element.getAttribute("rx");
            String str = !StringsKt.isBlank(attribute) ? attribute : null;
            Float amount5;
            if (str != null) {
               String text = str;
               amount5 = SvgDocument.COMPANION.parseLength(text);
            } else {
               amount5 = null;
            }

            Float amount6 = amount5;
            String attribute2 = element.getAttribute("ry");
            str = !StringsKt.isBlank(attribute2) ? attribute2 : null;
            Float amount7;
            if (str != null) {
               String text2 = str;
               amount7 = SvgDocument.COMPANION.parseLength(text2);
            } else {
               amount7 = null;
            }

            Float amount8 = amount7;
            float amount9 = Math.min(amount6 != null ? amount6 : (amount8 != null ? amount8 : 0.0F), amount3 / 2.0F);
            float amount10 = Math.min(amount8 != null ? amount8 : (amount6 != null ? amount6 : 0.0F), amount4 / 2.0F);
            NebulaPath nebulaPath = new NebulaPath();
            if (amount9 > 0.0F && amount10 > 0.0F) {
               float amount11 = amount + amount3;
               float amount12 = amount2 + amount4;
               long val = (long)Float.floatToRawIntBits(amount9);
               long val2 = (long)Float.floatToRawIntBits(amount10);
               nebulaPath.addRoundRect(
                  ComposeTextUnitReflectBridge.RoundRectKt_RoundRect_gG7oq9Y(
                     amount, amount2, amount11, amount12, ComposeUnits.cornerRadius(val << 32 | val2 & 4294967295L)
                  )
               );
            } else {
               nebulaPath.addRect(new Rect(amount, amount2, amount + amount3, amount2 + amount4));
            }

            return nebulaPath;
         } else {
            return null;
         }
      }

      private float[] parseFloatList(String str) {
         SvgDocument.PathDataParser.PathTokenizer pathTokenizer = new SvgDocument.PathDataParser.PathTokenizer(str);
         ArrayList list = new ArrayList();

         while (true) {
            Collection collection = list;
            Float amount = pathTokenizer.readFloatOrNull();
            if (amount == null) {
               return CollectionsKt.toFloatArray(list);
            }

            collection.add(amount);
         }
      }

      private Integer parseColor(String str) {
      int idx = 0;
         String text = StringsKt.trim(str).toString().toLowerCase(Locale.ROOT);
         if (Objects.equals(text, "none") || text.length() == 0 || text.startsWith("url(")) {
            return null;
         } else if (text.startsWith("#")) {
            String text2 = text.substring(1);
            String text3;
            switch (text2.length()) {
               case 3:
                  CharSequence text4 = text2;
                  boolean flag = false;
                  CharSequence text5 = text4;
                  Collection list = new ArrayList(text4.length());
                  boolean matched = false;

                  for (int i = 0; i < text5.length(); i++) {
                     char ch = text5.charAt(i);
                     list.add("" + ch + ch);
                  }

                  text3 = KotlinStringUtils.joinToString((List)list, "");
                  break;
               case 4:
               case 5:
               default:
                  return null;
               case 6:
                  text3 = text2;
            }

            String text6 = text3;
            Integer parsedInt = StringsKt.toIntOrNull(text6, 16);
            return parsedInt != null ? 0xFF000000 | parsedInt : null;
         } else if (text.startsWith("rgb")) {
            CharSequence text7 = KotlinReflectBridge.StringsKt_substringBefore$default_2(
               KotlinStringUtils.substringAfter(text, '('), ')', null, 2, null
            );
            char[] chs = new char[]{','};
            Iterable iterable = KotlinReflectBridge.StringsKt_split$default_2(text7, chs, false, 0, 6, null);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

            for (Object item : iterable) {
               String text8 = (String)item;
               list2.add(StringsKt.trim(text8).toString());
            }

            List list3 = (List)list2;
            if (list3.size() < 3) {
               return null;
            } else {
               label76: {
                  String orNull = (String)CollectionsKt.getOrNull(list3, 3);
                  if (orNull != null) {
                     Float amount = StringsKt.toFloatOrNull(orNull);
                     if (amount != null) {
                        float amount2 = amount.floatValue();
                        idx = (int)(amount2 * 255.0F + 0.5F);
                        break label76;
                     }
                  }

                  idx = 255;
               }

               int index2 = idx;
               return RangesKt.coerceIn(index2, 0, 255) << 24
                  | RangesKt.coerceIn(parseRgbChannel((String)list3.get(0)), 0, 255) << 16
                  | RangesKt.coerceIn(parseRgbChannel((String)list3.get(1)), 0, 255) << 8
                  | RangesKt.coerceIn(parseRgbChannel((String)list3.get(2)), 0, 255);
            }
         } else {
            switch (text.hashCode()) {
               case -1726194350:
                  if (text.equals("transparent")) {
                     return 0;
                  }
                  break;
               case 112785:
                  if (text.equals("red")) {
                     return -65536;
                  }
                  break;
               case 3027034:
                  if (text.equals("blue")) {
                     return -16776961;
                  }
                  break;
               case 3181155:
                  if (text.equals("gray")) {
                     return -8355712;
                  }
                  break;
               case 3181279:
                  if (text.equals("grey")) {
                     return -8355712;
                  }
                  break;
               case 93818879:
                  if (text.equals("black")) {
                     return -16777216;
                  }
                  break;
               case 98619139:
                  if (text.equals("green")) {
                     return -16744448;
                  }
                  break;
               case 113101865:
                  if (text.equals("white")) {
                     return -1;
                  }
            }

            return null;
         }
      }

      private float parseAttributeLength(Element element, String str) {
         return this.parseLength(element.getAttribute(str));
      }

      private static final int parseRgbChannel(String str) {
         return str.endsWith("%")
            ? (int)(Float.parseFloat(StringsKt.dropLast(str, 1)) * 2.55F)
            : (int)Float.parseFloat(str);
      }
   }

   public static final class ShapeLayer {
      public final NebulaPath path;
      public final Integer fillColor;
      public final boolean evenOddFill;
      public final Integer strokeColor;
      public final float strokeWidth;
      public final int strokeCap;
      public final int strokeJoin;
      public final float strokeMiterLimit;

      public final int getStrokeCap() {
         return this.strokeCap;
      }

      public final boolean isEvenOddFill() {
         return this.evenOddFill;
      }

      public final float getStrokeMiterLimit() {
         return this.strokeMiterLimit;
      }

      public final int getStrokeJoin() {
         return this.strokeJoin;
      }

      public final Integer getStrokeColor() {
         return this.strokeColor;
      }

      public ShapeLayer(NebulaPath nebulaPath, Integer intVal, boolean flag, Integer intVal2, float floatVal, int idx, int index, float floatVal2, DefaultConstructorMarker defaultMarker) {
         this(nebulaPath, intVal, flag, intVal2, floatVal, idx, index, floatVal2);
      }

      public ShapeLayer(NebulaPath path2, Integer fillColor2, boolean evenOddFill2, Integer strokeColor2, float strokeWidth2, int strokeCap2, int strokeJoin2, float strokeMiterLimit2) {
         this.path = path2;
         this.fillColor = fillColor2;
         this.evenOddFill = evenOddFill2;
         this.strokeColor = strokeColor2;
         this.strokeWidth = strokeWidth2;
         this.strokeCap = strokeCap2;
         this.strokeJoin = strokeJoin2;
         this.strokeMiterLimit = strokeMiterLimit2;
      }

      public final float getStrokeWidth() {
         return this.strokeWidth;
      }

      public final NebulaPath getPath() {
         return this.path;
      }

      public final Integer getFillColor() {
         return this.fillColor;
      }
   }

   public static final class Style {
      public final String fill;
      public final float fillOpacity;
      public final String fillRule;
      public final String stroke;
      public final float strokeOpacity;
      public final float strokeWidth;
      public final int cap;
      public final int join;
      public final float miter;
      public final String color;
      public final float opacity;

      public final int getJoin() {
         return this.join;
      }

      public final float getStrokeOpacity() {
         return this.strokeOpacity;
      }

      public final String getStroke() {
         return this.stroke;
      }

      public final SvgDocument.Style copy(
         String str, float floatVal, String str2, String str3, float floatVal2, float floatVal3, int idx, int index, float floatVal4, String str4, float floatVal5
      ) {
         return new SvgDocument.Style(str, floatVal, str2, str3, floatVal2, floatVal3, idx, index, floatVal4, str4, floatVal5, null);
      }

      public static SvgDocument.Style copyWithDefaults(
         SvgDocument.Style style,
         String str,
         float floatVal,
         String str2,
         String str3,
         float floatVal2,
         float floatVal3,
         int idx,
         int index,
         float floatVal4,
         String str4,
         float floatVal5,
         int offset,
         Object obj
      ) {
         if ((offset & 1) != 0) {
            str = style.fill;
         }

         if ((offset & 2) != 0) {
            floatVal = style.fillOpacity;
         }

         if ((offset & 4) != 0) {
            str2 = style.fillRule;
         }

         if ((offset & 8) != 0) {
            str3 = style.stroke;
         }

         if ((offset & 16) != 0) {
            floatVal2 = style.strokeOpacity;
         }

         if ((offset & 32) != 0) {
            floatVal3 = style.strokeWidth;
         }

         if ((offset & 64) != 0) {
            idx = style.cap;
         }

         if ((offset & 128) != 0) {
            index = style.join;
         }

         if ((offset & 256) != 0) {
            floatVal4 = style.miter;
         }

         if ((offset & 512) != 0) {
            str4 = style.color;
         }

         if ((offset & 1024) != 0) {
            floatVal5 = style.opacity;
         }

         return style.copy(str, floatVal, str2, str3, floatVal2, floatVal3, idx, index, floatVal4, str4, floatVal5);
      }

      public final String getFill() {
         return this.fill;
      }

      public final float getStrokeWidth() {
         return this.strokeWidth;
      }

      public final int getCap() {
         return this.cap;
      }

      public final float getMiter() {
         return this.miter;
      }

      public final String getColor() {
         return this.color;
      }

      public Style() {
         this(null, 0.0F, null, null, 0.0F, 0.0F, 0, 0, 0.0F, null, 0.0F, 2047, null);
      }

      public Style(
         String str,
         float floatVal,
         String str2,
         String str3,
         float floatVal2,
         float floatVal3,
         int idx,
         int index,
         float floatVal4,
         String str4,
         float floatVal5,
         DefaultConstructorMarker defaultMarker
      ) {
         this(str, floatVal, str2, str3, floatVal2, floatVal3, idx, index, floatVal4, str4, floatVal5);
      }

      public Style(
         String str,
         float floatVal,
         String str2,
         String str3,
         float floatVal2,
         float floatVal3,
         int idx,
         int index,
         float floatVal4,
         String str4,
         float floatVal5,
         int offset,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((offset & 1) != 0) {
            str = "black";
         }

         if ((offset & 2) != 0) {
            floatVal = 1.0F;
         }

         if ((offset & 4) != 0) {
            str2 = "nonzero";
         }

         if ((offset & 8) != 0) {
            str3 = "none";
         }

         if ((offset & 16) != 0) {
            floatVal2 = 1.0F;
         }

         if ((offset & 32) != 0) {
            floatVal3 = 1.0F;
         }

         if ((offset & 64) != 0) {
            idx = ComposeGraphics.strokeCapButt();
         }

         if ((offset & 128) != 0) {
            index = ComposeGraphicsReflectBridge.StrokeJoin$Companion_getMiter_LxFBmk8(StrokeJoin.Companion);
         }

         if ((offset & 256) != 0) {
            floatVal4 = 4.0F;
         }

         if ((offset & 512) != 0) {
            str4 = "black";
         }

         if ((offset & 1024) != 0) {
            floatVal5 = 1.0F;
         }

         this(str, floatVal, str2, str3, floatVal2, floatVal3, idx, index, floatVal4, str4, floatVal5, null);
      }

      public Style(String fill2, float fillOpacity2, String fillRule2, String stroke2, float strokeOpacity2, float strokeWidth2, int cap2, int join2, float miter2, String color2, float opacity2) {
         super();
         this.fill = fill2;
         this.fillOpacity = fillOpacity2;
         this.fillRule = fillRule2;
         this.stroke = stroke2;
         this.strokeOpacity = strokeOpacity2;
         this.strokeWidth = strokeWidth2;
         this.cap = cap2;
         this.join = join2;
         this.miter = miter2;
         this.color = color2;
         this.opacity = opacity2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof SvgDocument.Style)) {
            return false;
         } else {
            SvgDocument.Style style = (SvgDocument.Style)other;
            if (!Objects.equals(this.fill, style.fill)) {
               return false;
            } else if (Float.compare(this.fillOpacity, style.fillOpacity) != 0) {
               return false;
            } else if (!Objects.equals(this.fillRule, style.fillRule)) {
               return false;
            } else if (!Objects.equals(this.stroke, style.stroke)) {
               return false;
            } else if (Float.compare(this.strokeOpacity, style.strokeOpacity) != 0) {
               return false;
            } else if (Float.compare(this.strokeWidth, style.strokeWidth) != 0) {
               return false;
            } else if (!ComposeGraphicsReflectBridge.StrokeCap_equals_impl0(this.cap, style.cap)) {
               return false;
            } else if (!ComposeGraphicsReflectBridge.StrokeJoin_equals_impl0(this.join, style.join)) {
               return false;
            } else if (Float.compare(this.miter, style.miter) != 0) {
               return false;
            } else {
               return (Objects.equals(this.color, style.color)) && (Float.compare(this.opacity, style.opacity) == 0);
            }
         }
      }

      @Override
      public String toString() {
         String fill2 = this.fill;
         float fillOpacity2 = this.fillOpacity;
         String fillRule2 = this.fillRule;
         String stroke2 = this.stroke;
         float strokeOpacity2 = this.strokeOpacity;
         float strokeWidth2 = this.strokeWidth;
         String str = ComposeGraphicsReflectBridge.StrokeCap_toString_impl(this.cap);
         String text = ComposeGraphicsReflectBridge.StrokeJoin_toString_impl(this.join);
         float opacity2 = this.opacity;
         String color2 = this.color;
         float miter2 = this.miter;
         String text2 = text;
         String text3 = str;
         float amount = strokeWidth2;
         float amount2 = strokeOpacity2;
         String text4 = stroke2;
         String text5 = fillRule2;
         float amount3 = fillOpacity2;
         String text6 = fill2;
         return "Style(fill="
            + text6
            + ", fillOpacity="
            + amount3
            + ", fillRule="
            + text5
            + ", stroke="
            + text4
            + ", strokeOpacity="
            + amount2
            + ", strokeWidth="
            + amount
            + ", cap="
            + text3
            + ", join="
            + text2
            + ", miter="
            + miter2
            + ", color="
            + color2
            + ", opacity="
            + opacity2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.fill.hashCode();
         idx = idx * 31 + Float.hashCode(this.fillOpacity);
         idx = idx * 31 + this.fillRule.hashCode();
         idx = idx * 31 + this.stroke.hashCode();
         idx = idx * 31 + Float.hashCode(this.strokeOpacity);
         idx = idx * 31 + Float.hashCode(this.strokeWidth);
         idx = idx * 31 + ComposeGraphicsReflectBridge.StrokeCap_hashCode_impl(this.cap);
         idx = idx * 31 + ComposeGraphicsReflectBridge.StrokeJoin_hashCode_impl(this.join);
         idx = idx * 31 + Float.hashCode(this.miter);
         idx = idx * 31 + this.color.hashCode();
         return idx * 31 + Float.hashCode(this.opacity);
      }

      public final String getFillRule() {
         return this.fillRule;
      }

      public final float getFillOpacity() {
         return this.fillOpacity;
      }

      public final float getOpacity() {
         return this.opacity;
      }
   }
}
