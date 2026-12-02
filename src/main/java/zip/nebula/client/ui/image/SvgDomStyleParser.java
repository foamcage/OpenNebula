package zip.nebula.client.ui.image;

import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.graphics.StrokeJoin;
import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javax.xml.parsers.DocumentBuilderFactory;
import kotlin.collections.CollectionsKt;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.ui.render.canvas.NebulaPath;
import zip.nebula.client.util.kotlin.ComposeGraphicsReflectBridge;
import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;

public final class SvgDomStyleParser {
    public static final SvgDomStyleParser INSTANCE = new SvgDomStyleParser();

    private static final int RGB_MASK = 0x00FFFFFF;
    private static final int OPAQUE_ALPHA_MASK = 0xFF000000;
    private static final long LOWER_32_BIT_MASK = 0xFFFFFFFFL;

    private SvgDomStyleParser() {
    }

    public SvgDocument parseDocument(byte[] svgBytes) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://javax.xml.XMLConstants/feature/secure-processing", true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setNamespaceAware(false);

            Element root = factory.newDocumentBuilder().parse(new ByteArrayInputStream(svgBytes)).getDocumentElement();
            float width = this.parseLength(root.getAttribute("width"));
            float height = this.parseLength(root.getAttribute("height"));
            float[] viewBox = this.resolveViewBox(root, width, height);

            List<SvgDocument.ShapeLayer> layers = new ArrayList<>();
            this.collectElementLayers(root, SvgStyle.defaultRootStyle(), layers);
            return new SvgDocument(width, height, viewBox, layers, null);
        } catch (Throwable ex) {
            throw KotlinResultUtils.sneakyThrow(ex);
        }
    }

    private float[] resolveViewBox(Element root, float width, float height) {
        String rawViewBox = root.getAttribute("viewBox");
        if (!StringsKt.isBlank(rawViewBox)) {
            float[] parsed = SvgPathDataParser.INSTANCE.parseFloatList(rawViewBox);
            if (parsed.length == 4 && parsed[2] > 0.0F && parsed[3] > 0.0F) {
                return parsed;
            }
        }
        float fallbackWidth = width > 0.0F ? width : 1.0F;
        float fallbackHeight = height > 0.0F ? height : 1.0F;
        return new float[] {0.0F, 0.0F, fallbackWidth, fallbackHeight};
    }

    private void collectElementLayers(Element element, SvgStyle parentStyle, List<SvgDocument.ShapeLayer> layers) {
        SvgStyle resolvedStyle = this.resolveElementStyle(element, parentStyle);
        String tagName = KotlinStringUtils.substringAfter(element.getTagName(), ':');
        if ("g".equals(tagName) || "svg".equals(tagName)) {
            this.collectChildLayers(element, resolvedStyle, layers);
            return;
        }

        NebulaPath path = this.buildShapePath(element, tagName);
        if (path == null) {
            return;
        }

        Integer fillColor = this.resolvePaintColor(
            resolvedStyle.fill(),
            resolvedStyle.color(),
            resolvedStyle.fillOpacity() * resolvedStyle.opacity()
        );
        Integer strokeColor = this.resolvePaintColor(
            resolvedStyle.stroke(),
            resolvedStyle.color(),
            resolvedStyle.strokeOpacity() * resolvedStyle.opacity()
        );
        if (fillColor == null && strokeColor == null) {
            return;
        }

        layers.add(new SvgDocument.ShapeLayer(
            path,
            fillColor,
            Objects.equals(resolvedStyle.fillRule(), "evenodd"),
            strokeColor,
            resolvedStyle.strokeWidth(),
            resolvedStyle.cap(),
            resolvedStyle.join(),
            resolvedStyle.miter()
        ));
    }

    private void collectChildLayers(Element element, SvgStyle style, List<SvgDocument.ShapeLayer> layers) {
        NodeList children = element.getChildNodes();
        int count = children.getLength();
        for (int i = 0; i < count; i++) {
            Node child = children.item(i);
            if (child instanceof Element childElement) {
                this.collectElementLayers(childElement, style, layers);
            }
        }
    }

    private NebulaPath buildShapePath(Element element, String tagName) {
        return switch (tagName) {
            case "ellipse" -> this.parseEllipseElement(element);
            case "circle" -> this.parseCircleElement(element);
            case "line" -> this.parseLineElement(element);
            case "path" -> SvgPathDataParser.INSTANCE.parsePathData(element.getAttribute("d"));
            case "rect" -> this.parseRectElement(element);
            case "polygon" -> this.parsePolyPointsElement(element, true);
            case "polyline" -> this.parsePolyPointsElement(element, false);
            default -> null;
        };
    }

    private NebulaPath parseEllipseElement(Element element) {
        float rx = this.parseAttributeLength(element, "rx");
        float ry = this.parseAttributeLength(element, "ry");
        if (rx <= 0.0F || ry <= 0.0F) {
            return null;
        }
        float cx = this.parseAttributeLength(element, "cx");
        float cy = this.parseAttributeLength(element, "cy");
        NebulaPath path = new NebulaPath();
        path.addOval(new Rect(cx - rx, cy - ry, cx + rx, cy + ry));
        return path;
    }

    private NebulaPath parseCircleElement(Element element) {
        float radius = this.parseAttributeLength(element, "r");
        if (radius <= 0.0F) {
            return null;
        }
        float cx = this.parseAttributeLength(element, "cx");
        float cy = this.parseAttributeLength(element, "cy");
        NebulaPath path = new NebulaPath();
        path.addOval(new Rect(cx - radius, cy - radius, cx + radius, cy + radius));
        return path;
    }

    private NebulaPath parseLineElement(Element element) {
        NebulaPath path = new NebulaPath();
        path.moveTo(this.parseAttributeLength(element, "x1"), this.parseAttributeLength(element, "y1"));
        path.lineTo(this.parseAttributeLength(element, "x2"), this.parseAttributeLength(element, "y2"));
        return path;
    }

    private NebulaPath parsePolyPointsElement(Element element, boolean closePath) {
        float[] points = SvgPathDataParser.INSTANCE.parseFloatList(element.getAttribute("points"));
        if (points.length < 4) {
            return null;
        }
        NebulaPath path = new NebulaPath();
        path.moveTo(points[0], points[1]);
        int pairCount = points.length / 2;
        for (int i = 1; i < pairCount; i++) {
            path.lineTo(points[i * 2], points[i * 2 + 1]);
        }
        if (closePath) {
            path.close();
        }
        return path;
    }

    private NebulaPath parseRectElement(Element element) {
        float x = this.parseAttributeLength(element, "x");
        float y = this.parseAttributeLength(element, "y");
        float width = this.parseAttributeLength(element, "width");
        float height = this.parseAttributeLength(element, "height");
        if (width <= 0.0F || height <= 0.0F) {
            return null;
        }

        Float rxAttr = this.parseOptionalAttributeLength(element, "rx");
        Float ryAttr = this.parseOptionalAttributeLength(element, "ry");
        float rx = Math.min(resolveCornerRadiusAxis(rxAttr, ryAttr), width / 2.0F);
        float ry = Math.min(resolveCornerRadiusAxis(ryAttr, rxAttr), height / 2.0F);

        NebulaPath path = new NebulaPath();
        if (rx > 0.0F && ry > 0.0F) {
            long rxBits = (long) Float.floatToRawIntBits(rx);
            long ryBits = (long) Float.floatToRawIntBits(ry);
            long packedRadius = ComposeUnits.cornerRadius((rxBits << 32) | (ryBits & LOWER_32_BIT_MASK));
            path.addRoundRect(ComposeTextUnitReflectBridge.RoundRectKt_RoundRect_gG7oq9Y(x, y, x + width, y + height, packedRadius));
        } else {
            path.addRect(new Rect(x, y, x + width, y + height));
        }
        return path;
    }

    private static float resolveCornerRadiusAxis(Float primary, Float fallback) {
        if (primary != null) {
            return primary;
        }
        if (fallback != null) {
            return fallback;
        }
        return 0.0F;
    }

    private SvgStyle resolveElementStyle(Element element, SvgStyle parentStyle) {
        Map<String, String> attributes = this.extractStyleAttributeMap(element);
        String fill = attributes.getOrDefault("fill", parentStyle.fill());
        float fillOpacity = parseFloatOrDefault(attributes.get("fill-opacity"), parentStyle.fillOpacity());
        String fillRule = attributes.getOrDefault("fill-rule", parentStyle.fillRule());
        String stroke = attributes.getOrDefault("stroke", parentStyle.stroke());
        float strokeOpacity = parseFloatOrDefault(attributes.get("stroke-opacity"), parentStyle.strokeOpacity());
        float strokeWidth = attributes.containsKey("stroke-width")
            ? this.parseLength(attributes.get("stroke-width"))
            : parentStyle.strokeWidth();
        int cap = attributes.containsKey("stroke-linecap")
            ? parseStrokeCap(attributes.get("stroke-linecap"))
            : parentStyle.cap();
        int join = attributes.containsKey("stroke-linejoin")
            ? parseStrokeJoin(attributes.get("stroke-linejoin"))
            : parentStyle.join();
        float miter = parseFloatOrDefault(attributes.get("stroke-miterlimit"), parentStyle.miter());
        String color = attributes.getOrDefault("color", parentStyle.color());
        float localOpacity = parseFloatOrDefault(attributes.get("opacity"), 1.0F);
        return new SvgStyle(
            fill,
            fillOpacity,
            fillRule,
            stroke,
            strokeOpacity,
            strokeWidth,
            cap,
            join,
            miter,
            color,
            parentStyle.opacity() * localOpacity
        );
    }

    private Map<String, String> extractStyleAttributeMap(Element element) {
        Map<String, String> map = new HashMap<>();
        NamedNodeMap domAttributes = element.getAttributes();
        int attrCount = domAttributes.getLength();
        for (int i = 0; i < attrCount; i++) {
            Node attrNode = domAttributes.item(i);
            map.put(attrNode.getNodeName(), StringsKt.trim(attrNode.getNodeValue()).toString());
        }

        CharSequence inlineStyle = element.getAttribute("style");
        Iterable<?> declarations = KotlinReflectBridge.StringsKt_split$default_2(inlineStyle, new char[] {';'}, false, 0, 6, null);
        for (Object item : declarations) {
            String declaration = (String) item;
            String key = StringsKt.trim(StringsKt.substringBefore(declaration, ':', "")).toString();
            if (!key.isEmpty()) {
                map.put(key, StringsKt.trim(KotlinStringUtils.substringAfter(declaration, ':')).toString());
            }
        }
        return map;
    }

    private static float parseFloatOrDefault(String rawValue, float defaultValue) {
        if (rawValue == null) {
            return defaultValue;
        }
        Float parsed = StringsKt.toFloatOrNull(rawValue);
        return parsed != null ? parsed : defaultValue;
    }

    private static int parseStrokeCap(String value) {
        if (Objects.equals(value, "round")) {
            return ComposeGraphics.strokeCapRound();
        }
        if (Objects.equals(value, "square")) {
            return ComposeGraphics.strokeCapSquare();
        }
        return ComposeGraphics.strokeCapButt();
    }

    private static int parseStrokeJoin(String value) {
        if (Objects.equals(value, "round")) {
            return ComposeGraphics.strokeJoinRound();
        }
        if (Objects.equals(value, "bevel")) {
            return ComposeGraphicsReflectBridge.StrokeJoin$Companion_getBevel_LxFBmk8(StrokeJoin.Companion);
        }
        return ComposeGraphicsReflectBridge.StrokeJoin$Companion_getMiter_LxFBmk8(StrokeJoin.Companion);
    }

    private Integer resolvePaintColor(String paint, String currentColor, float opacity) {
        String effectiveColor = Objects.equals(paint, "currentColor") ? currentColor : paint;
        Integer baseArgb = this.parseColor(effectiveColor);
        if (baseArgb == null) {
            return null;
        }
        int baseAlpha = (baseArgb >>> 24) & 0xFF;
        int scaledAlpha = (int) ((float) baseAlpha * RangesKt.coerceIn(opacity, 0.0F, 1.0F) + 0.5F);
        return scaledAlpha == 0 ? null : (scaledAlpha << 24) | (baseArgb & RGB_MASK);
    }

    private Integer parseColor(String rawColor) {
        String normalized = StringsKt.trim(rawColor).toString().toLowerCase(Locale.ROOT);
        if (Objects.equals(normalized, "none") || normalized.isEmpty() || normalized.startsWith("url(")) {
            return null;
        }
        if (normalized.startsWith("#")) {
            return parseHexColor(normalized.substring(1));
        }
        if (normalized.startsWith("rgb")) {
            return parseRgbFunctionColor(normalized);
        }
        return parseNamedColor(normalized);
    }

    private static Integer parseHexColor(String hexDigits) {
        String expandedHex;
        if (hexDigits.length() == 3) {
            StringBuilder builder = new StringBuilder(6);
            for (int i = 0; i < 3; i++) {
                char ch = hexDigits.charAt(i);
                builder.append(ch).append(ch);
            }
            expandedHex = builder.toString();
        } else if (hexDigits.length() == 6) {
            expandedHex = hexDigits;
        } else {
            return null;
        }
        Integer rgb = StringsKt.toIntOrNull(expandedHex, 16);
        return rgb != null ? (OPAQUE_ALPHA_MASK | rgb) : null;
    }

    private static Integer parseRgbFunctionColor(String rgbFunction) {
        CharSequence argsText = KotlinReflectBridge.StringsKt_substringBefore$default_2(
            KotlinStringUtils.substringAfter(rgbFunction, '('), ')', null, 2, null
        );
        Iterable<?> splitTokens = KotlinReflectBridge.StringsKt_split$default_2(argsText, new char[] {','}, false, 0, 6, null);
        List<String> channels = new ArrayList<>();
        for (Object item : splitTokens) {
            channels.add(StringsKt.trim((String) item).toString());
        }
        if (channels.size() < 3) {
            return null;
        }

        int alpha = 255;
        String alphaToken = CollectionsKt.getOrNull(channels, 3);
        if (alphaToken != null) {
            Float parsedAlpha = StringsKt.toFloatOrNull(alphaToken);
            if (parsedAlpha != null) {
                alpha = (int) (parsedAlpha * 255.0F + 0.5F);
            }
        }

        int clampedAlpha = RangesKt.coerceIn(alpha, 0, 255);
        int red = RangesKt.coerceIn(parseRgbChannel(channels.get(0)), 0, 255);
        int green = RangesKt.coerceIn(parseRgbChannel(channels.get(1)), 0, 255);
        int blue = RangesKt.coerceIn(parseRgbChannel(channels.get(2)), 0, 255);
        return (clampedAlpha << 24) | (red << 16) | (green << 8) | blue;
    }

    private static Integer parseNamedColor(String name) {
        return switch (name) {
            case "transparent" -> 0x00000000;
            case "red" -> 0xFFFF0000;
            case "blue" -> 0xFF0000FF;
            case "gray", "grey" -> 0xFF808080;
            case "black" -> 0xFF000000;
            case "green" -> 0xFF008000;
            case "white" -> 0xFFFFFFFF;
            default -> null;
        };
    }

    private static int parseRgbChannel(String token) {
        if (token.endsWith("%")) {
            return (int) (Float.parseFloat(StringsKt.dropLast(token, 1)) * 2.55F);
        }
        return (int) Float.parseFloat(token);
    }

    public float parseLength(String rawLength) {
        Float parsed = StringsKt.toFloatOrNull(StringsKt.removeSuffix(StringsKt.trim(rawLength).toString(), "px"));
        return parsed != null ? parsed : 0.0F;
    }

    private float parseAttributeLength(Element element, String attributeName) {
        return this.parseLength(element.getAttribute(attributeName));
    }

    private Float parseOptionalAttributeLength(Element element, String attributeName) {
        String raw = element.getAttribute(attributeName);
        if (StringsKt.isBlank(raw)) {
            return null;
        }
        return this.parseLength(raw);
    }

    public record SvgStyle(
        String fill,
        float fillOpacity,
        String fillRule,
        String stroke,
        float strokeOpacity,
        float strokeWidth,
        int cap,
        int join,
        float miter,
        String color,
        float opacity
    ) {
        public static SvgStyle defaultRootStyle() {
            return new SvgStyle(
                "black",
                1.0F,
                "nonzero",
                "none",
                1.0F,
                1.0F,
                ComposeGraphics.strokeCapButt(),
                ComposeGraphicsReflectBridge.StrokeJoin$Companion_getMiter_LxFBmk8(StrokeJoin.Companion),
                4.0F,
                "black",
                1.0F
            );
        }
    }
}
