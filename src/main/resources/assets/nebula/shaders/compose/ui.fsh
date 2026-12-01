#version 330

// Compose primitive shader. Coverage comes from analytic distances (shapes), MSDF samples (text)
// or coverage masks (paths), color from the paint record, and everything is premultiplied.

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform sampler2D Sampler2;

in vec4 vPosition;
flat in ivec4 vHeader;
flat in vec4 vColor;
flat in vec4 vGeomA;
flat in vec4 vGeomB;
flat in vec4 vRect;
flat in vec4 vExtra;
flat in vec4 vClipRect;
flat in vec4 vClipRRect;
flat in vec4 vClipRadiiX;
flat in vec4 vClipRadiiY;
flat in vec4 vClipMask;

out vec4 fragColor;

const int DATA_WIDTH = 1024;

const int KIND_RRECT = 0;
const int KIND_ARC = 1;
const int KIND_LINE = 2;
const int KIND_IMAGE = 3;
const int KIND_SHADOW = 4;

const int FLAG_STROKE = 1;
const int FLAG_ARC_CENTER = 2;
const int FLAG_NO_EDGE_AA = 4;

const int CAP_BUTT = 0;
const int CAP_ROUND = 1;
const int CAP_SQUARE = 2;

const int CONTENT_RGBA = 0;
const int CONTENT_ALPHA = 1;
const int CONTENT_MSDF = 2;
const int CONTENT_TEXT = 3;

// Skia's text mask gamma (SkMaskGamma.cpp, SkTMaskGamma_build_correcting_lut, Copyright 2012
// Google Inc., BSD license), with the settings Skia used for our sRGB surfaces: contrast 0.5,
// sRGB gamma. It corrects glyph coverage for the text's luminance so blending in sRGB looks as if
// it happened in linear light, and boosts contrast as text gets darker.
const float TEXT_CONTRAST = 0.5;

float srgbToLinear(float v) {
    return v <= 0.04045 ? v / 12.92 : pow((v + 0.055) / 1.055, 2.4);
}

float linearToSrgb(float v) {
    return v <= 0.0031308 ? v * 12.92 : 1.055 * pow(v, 1.0 / 2.4) - 0.055;
}

// [src] is the text's luminance quantized like Skia's luminance color, [coverage] the raw mask.
float textCoverage(float coverage, float src) {
    float rawSrca = floor(coverage * 255.0 + 0.5) / 255.0;
    float linSrc = srgbToLinear(src);
    float dst = 1.0 - src;
    float linDst = srgbToLinear(dst);
    float adjustedContrast = TEXT_CONTRAST * linDst;
    float srca = rawSrca + (1.0 - rawSrca) * adjustedContrast * rawSrca;
    float result;
    if (abs(src - dst) < 1.0 / 256.0) {
        result = srca;
    } else {
        float linOut = linSrc * srca + (1.0 - srca) * linDst;
        result = (linearToSrgb(linOut) - dst) / (src - dst);
    }
    return floor(clamp(result, 0.0, 1.0) * 255.0 + 0.5) / 255.0;
}

const int PAINT_LINEAR = 1;
const int PAINT_RADIAL = 2;
const int PAINT_SWEEP = 3;
const int PAINT_IMAGE = 4;
const int PAINT_PROGRAM = 5;

const int TILE_CLAMP = 0;
const int TILE_REPEATED = 1;
const int TILE_MIRROR = 2;
const int TILE_DECAL = 3;

const int FILTER_TINT = 1;
const int FILTER_MATRIX = 2;
const int FILTER_LIGHTING = 3;

const float PI = 3.14159265358979;

vec4 fetchData(int address) {
    return texelFetch(Sampler1, ivec2(address % DATA_WIDTH, address / DATA_WIDTH), 0);
}

float median3(vec3 v) {
    return max(min(v.r, v.g), min(max(v.r, v.g), v.b));
}

// Signed distance to a rounded rectangle centered at the origin. Radii are per corner in the
// order top left, top right, bottom right, bottom left, with y pointing down.
float roundRectDistance(vec2 p, vec2 halfSize, vec4 radiiX, vec4 radiiY) {
    vec2 r;
    if (p.x < 0.0) {
        r = p.y < 0.0 ? vec2(radiiX.x, radiiY.x) : vec2(radiiX.w, radiiY.w);
    } else {
        r = p.y < 0.0 ? vec2(radiiX.y, radiiY.y) : vec2(radiiX.z, radiiY.z);
    }
    vec2 edge = abs(p) - halfSize;
    vec2 q = edge + r;
    if (r.x > 0.0 && r.y > 0.0 && q.x > 0.0 && q.y > 0.0) {
        // Distance to the corner ellipse, first order approximation.
        float k1 = length(q / r);
        float k2 = length(q / (r * r));
        return k1 * (k1 - 1.0) / max(k2, 1.0e-6);
    }
    return max(edge.x, edge.y);
}

float coverageOf(float distance, float pixel) {
    return clamp(0.5 - distance / pixel, 0.0, 1.0);
}

// Gaussian blurred rounded rectangle, after Evan Wallace's "Fast rounded rectangle shadows"
// (https://madebyevan.com/shaders/fast-rounded-rectangle-shadows/, CC0): exact along x through the
// error function, integrated along y with a few samples.
vec2 erf2(vec2 x) {
    vec2 s = sign(x);
    vec2 a = abs(x);
    x = 1.0 + (0.278393 + (0.230389 + 0.078108 * (a * a)) * a) * a;
    x *= x;
    return s - s / (x * x);
}

float gaussian(float x, float sigma) {
    return exp(-(x * x) / (2.0 * sigma * sigma)) / (sqrt(2.0 * PI) * sigma);
}

float blurredBoxRow(float x, float y, float sigma, float corner, vec2 halfSize) {
    float delta = min(halfSize.y - corner - abs(y), 0.0);
    float curved = halfSize.x - corner + sqrt(max(0.0, corner * corner - delta * delta));
    vec2 integral = 0.5 + 0.5 * erf2((x + vec2(-curved, curved)) * (sqrt(0.5) / sigma));
    return integral.y - integral.x;
}

float blurredRoundRect(vec2 p, vec2 halfSize, float corner, float sigma) {
    float low = p.y - halfSize.y;
    float high = p.y + halfSize.y;
    float start = clamp(-3.0 * sigma, low, high);
    float end = clamp(3.0 * sigma, low, high);
    float step = (end - start) / 4.0;
    float y = start + step * 0.5;
    float value = 0.0;
    for (int i = 0; i < 4; i++) {
        value += blurredBoxRow(p.x, p.y - y, sigma, corner, halfSize) * gaussian(y, sigma) * step;
        y += step;
    }
    return value;
}

// Skia's analytic shadow falloff (GrShadowGeoProc with SkGaussianColorFilter's curve): 0 at the
// ring's outer edge, close to 1 a blur width inside it, nothing past the inset.
float shadowRing(float distance, float blurWidth, float insetWidth) {
    float depth = -distance;
    if (depth < 0.0 || depth > insetWidth) {
        return 0.0;
    }
    float factor = 1.0 - clamp(depth / max(blurWidth, 1.0e-6), 0.0, 1.0);
    return max(exp(-factor * factor * 4.0) - 0.018, 0.0);
}

float arcDistance(vec2 p, float radius, float start, float sweep, float strokeHalf, int cap, bool stroke, bool center) {
    float halfSweep = min(abs(sweep) * 0.5, PI);
    float middle = start + sweep * 0.5;
    float c = cos(-middle);
    float s = sin(-middle);
    vec2 q = vec2(p.x * c - p.y * s, p.x * s + p.y * c);
    q.y = abs(q.y);
    vec2 end = vec2(cos(halfSweep), sin(halfSweep));
    vec2 outward = vec2(-end.y, end.x);
    float past = dot(q, outward);
    if (stroke) {
        float ring = abs(length(q) - radius) - strokeHalf;
        if (halfSweep >= PI || past <= 0.0) {
            return ring;
        }
        if (cap == CAP_ROUND) {
            return length(q - end * radius) - strokeHalf;
        }
        float along = abs(dot(q, end) - radius) - strokeHalf;
        float beyond = cap == CAP_SQUARE ? past - strokeHalf : past;
        return max(along, beyond);
    }
    float disk = length(q) - radius;
    if (halfSweep >= PI) {
        return disk;
    }
    if (center) {
        return max(disk, past);
    }
    return max(disk, radius * cos(halfSweep) - q.x);
}

float tile(float t, int mode) {
    if (mode == TILE_REPEATED) {
        return fract(t);
    }
    if (mode == TILE_MIRROR) {
        float m = mod(t, 2.0);
        return m > 1.0 ? 2.0 - m : m;
    }
    return clamp(t, 0.0, 1.0);
}

bool outsideDecal(float t, int mode) {
    return mode == TILE_DECAL && (t < 0.0 || t > 1.0);
}

// Gradient stops are stored unpremultiplied and interpolated that way, like Skia.
vec4 gradientColor(int address, int stopCount, float t) {
    int colors = address + 4;
    int positions = colors + stopCount;
    vec4 previousColor = fetchData(colors);
    float previousPosition = fetchData(positions).x;
    if (t <= previousPosition) {
        return previousColor;
    }
    for (int i = 1; i < stopCount; i++) {
        vec4 group = fetchData(positions + i / 4);
        int lane = i % 4;
        float position = lane == 0 ? group.x : lane == 1 ? group.y : lane == 2 ? group.z : group.w;
        vec4 color = fetchData(colors + i);
        if (t <= position) {
            float span = position - previousPosition;
            float f = span > 0.0 ? (t - previousPosition) / span : 1.0;
            return mix(previousColor, color, f);
        }
        previousColor = color;
        previousPosition = position;
    }
    return previousColor;
}

// BEGIN BRUSH PROGRAM
// Brush programs (see ShaderProgram) replace this block with their own customPaint in their
// variants of this shader: the straight color at a position in brush space, of a brush [size]
// big, from four parameter vectors. The plain pipelines never call it.
vec4 customPaint(vec2 position, vec2 size, vec4 a, vec4 b, vec4 c, vec4 d) {
    return vec4(0.0);
}
// END BRUSH PROGRAM

// Returns the unpremultiplied paint color at a canvas position.
vec4 paintColor(int address, vec2 canvasPosition) {
    vec4 header = fetchData(address);
    int type = int(header.x);
    int tileMode = int(header.y);
    int stopCount = int(header.z);
    vec4 params = fetchData(address + 1);
    vec4 row0 = fetchData(address + 2);
    vec4 row1 = fetchData(address + 3);
    vec2 p = vec2(dot(row0.xy, canvasPosition) + row0.z, dot(row1.xy, canvasPosition) + row1.z);

    if (type == PAINT_PROGRAM) {
        return customPaint(p, params.xy, fetchData(address + 4), fetchData(address + 5), fetchData(address + 6), fetchData(address + 7));
    }

    if (type == PAINT_IMAGE) {
        vec2 size = params.xy;
        int tileX = int(params.z);
        int tileY = int(params.w);
        vec2 t = p / size;
        if (outsideDecal(t.x, tileX) || outsideDecal(t.y, tileY)) {
            return vec4(0.0);
        }
        vec4 uvRect = fetchData(address + 4);
        vec2 local = vec2(tile(t.x, tileX), tile(t.y, tileY));
        vec4 texel = texture(Sampler0, mix(uvRect.xy, uvRect.zw, local));
        return texel.a > 0.0 ? vec4(texel.rgb / texel.a, texel.a) : vec4(0.0);
    }

    float t;
    if (type == PAINT_LINEAR) {
        vec2 direction = params.zw - params.xy;
        float lengthSquared = dot(direction, direction);
        t = lengthSquared > 0.0 ? dot(p - params.xy, direction) / lengthSquared : 0.0;
    } else if (type == PAINT_RADIAL) {
        t = params.z > 0.0 ? length(p - params.xy) / params.z : 0.0;
    } else {
        vec2 d = p - params.xy;
        float angle = atan(d.y, d.x);
        t = (angle < 0.0 ? angle + 2.0 * PI : angle) / (2.0 * PI);
    }
    if (outsideDecal(t, tileMode)) {
        return vec4(0.0);
    }
    return gradientColor(address, stopCount, tile(t, tileMode));
}

// Porter-Duff and separable blend modes for tint filters, on premultiplied colors.
vec4 blendColors(vec4 src, vec4 dst, int mode) {
    float sa = src.a;
    float da = dst.a;
    if (mode == 0) return vec4(0.0);
    if (mode == 1) return src;
    if (mode == 2) return dst;
    if (mode == 3) return src + dst * (1.0 - sa);
    if (mode == 4) return dst + src * (1.0 - da);
    if (mode == 5) return src * da;
    if (mode == 6) return dst * sa;
    if (mode == 7) return src * (1.0 - da);
    if (mode == 8) return dst * (1.0 - sa);
    if (mode == 9) return src * da + dst * (1.0 - sa);
    if (mode == 10) return dst * sa + src * (1.0 - da);
    if (mode == 11) return src * (1.0 - da) + dst * (1.0 - sa);
    if (mode == 12) return min(src + dst, 1.0);
    if (mode == 13) return src * dst;
    if (mode == 14) return src + dst - src * dst;
    if (mode == 24) return src * (1.0 - da) + dst * (1.0 - sa) + src * dst;
    if (mode == 16) return vec4(src.rgb + dst.rgb - max(src.rgb * da, dst.rgb * sa), sa + da - sa * da);
    if (mode == 17) return vec4(src.rgb + dst.rgb - min(src.rgb * da, dst.rgb * sa), sa + da - sa * da);
    return src + dst * (1.0 - sa);
}

// Applies a color filter to an unpremultiplied color.
vec4 applyFilter(int address, vec4 color) {
    vec4 header = fetchData(address);
    int type = int(header.x);
    if (type == FILTER_TINT) {
        vec4 tint = fetchData(address + 1);
        vec4 result = blendColors(vec4(tint.rgb * tint.a, tint.a), vec4(color.rgb * color.a, color.a), int(header.y));
        return result.a > 0.0 ? vec4(result.rgb / result.a, result.a) : vec4(0.0);
    }
    if (type == FILTER_MATRIX) {
        vec4 r = fetchData(address + 1);
        vec4 g = fetchData(address + 2);
        vec4 b = fetchData(address + 3);
        vec4 a = fetchData(address + 4);
        vec4 offset = fetchData(address + 5);
        return clamp(vec4(dot(r, color), dot(g, color), dot(b, color), dot(a, color)) + offset, 0.0, 1.0);
    }
    if (type == FILTER_LIGHTING) {
        vec4 multiply = fetchData(address + 1);
        vec4 add = fetchData(address + 2);
        return vec4(clamp(color.rgb * multiply.rgb + add.rgb, 0.0, 1.0), color.a);
    }
    return color;
}

float clipCoverage(vec2 device) {
    float coverage = clamp(device.x - vClipRect.x + 0.5, 0.0, 1.0)
        * clamp(vClipRect.z - device.x + 0.5, 0.0, 1.0)
        * clamp(device.y - vClipRect.y + 0.5, 0.0, 1.0)
        * clamp(vClipRect.w - device.y + 0.5, 0.0, 1.0);
    if (vClipMask.x > 0.5) {
        vec2 center = (vClipRRect.xy + vClipRRect.zw) * 0.5;
        vec2 halfSize = (vClipRRect.zw - vClipRRect.xy) * 0.5;
        coverage *= coverageOf(roundRectDistance(device - center, halfSize, vClipRadiiX, vClipRadiiY), 1.0);
    }
    if (vClipMask.w > 0.5) {
        // A second rounded clip crossing the first one's corners.
        vec4 rrect = fetchData(vHeader.z + 7);
        vec2 center2 = (rrect.xy + rrect.zw) * 0.5;
        vec2 halfSize2 = (rrect.zw - rrect.xy) * 0.5;
        coverage *= coverageOf(roundRectDistance(device - center2, halfSize2, fetchData(vHeader.z + 8), fetchData(vHeader.z + 9)), 1.0);
    }
    if (vClipMask.y > 0.5) {
        // A coverage mask on whole device pixels (Sampler2), nothing outside it. Inverted masks
        // keep what the mask leaves out, for difference clips.
        vec4 maskRect = fetchData(vHeader.z + 5);
        vec4 maskOrigin = fetchData(vHeader.z + 6);
        float mask = 0.0;
        if (device.x >= maskRect.x && device.y >= maskRect.y && device.x < maskRect.z && device.y < maskRect.w) {
            mask = texelFetch(Sampler2, ivec2(maskOrigin.xy + floor(device - maskRect.xy)), 0).a;
        }
        coverage *= vClipMask.z > 0.5 ? 1.0 - mask : mask;
    }
    return coverage;
}

void main() {
    int kind = vHeader.x;
    int flags = vHeader.y;
    int paintAddress = vHeader.w;
    vec2 p = vPosition.xy;
    vec2 halfSize = vRect.zw;
    vec2 fw = fwidth(p);
    float pixel = max(0.5 * (fw.x + fw.y), 1.0e-6);
    bool stroke = (flags & FLAG_STROKE) != 0;
    float strokeHalf = vExtra.z > 0.0 ? vExtra.z : 0.5 * pixel;

    float coverage = 1.0;
    vec4 content = vec4(1.0);
    bool useContent = false;

    if (kind == KIND_RRECT) {
        float d = roundRectDistance(p, halfSize, vGeomA, vGeomB);
        coverage = coverageOf(stroke ? abs(d) - strokeHalf : d, pixel);
    } else if (kind == KIND_ARC) {
        float d = arcDistance(p, vGeomA.x, vGeomA.z, vGeomA.w, strokeHalf, int(vGeomB.x), stroke, (flags & FLAG_ARC_CENTER) != 0);
        coverage = coverageOf(d, pixel);
    } else if (kind == KIND_LINE) {
        float halfLength = vGeomA.x;
        float halfWidth = vGeomA.y > 0.0 ? vGeomA.y : 0.5 * pixel;
        int cap = int(vGeomA.z);
        float d;
        if (cap == CAP_ROUND) {
            d = length(vec2(max(abs(p.x) - halfLength, 0.0), p.y)) - halfWidth;
        } else {
            float extend = cap == CAP_SQUARE ? halfWidth : 0.0;
            d = max(abs(p.x) - halfLength - extend, abs(p.y) - halfWidth);
        }
        coverage = coverageOf(d, pixel);
    } else if (kind == KIND_SHADOW) {
        if (vGeomB.x < 0.5) {
            vec4 radii = vGeomA;
            float corner = p.x < 0.0 ? (p.y < 0.0 ? radii.x : radii.w) : (p.y < 0.0 ? radii.y : radii.z);
            float sigma = max(vGeomB.y, 1.0e-3);
            corner = min(corner, min(halfSize.x, halfSize.y));
            coverage = clamp(blurredRoundRect(p, halfSize, corner, sigma), 0.0, 1.0);
        } else {
            float d = roundRectDistance(p, halfSize, vGeomA, vGeomA);
            coverage = shadowRing(d, vGeomB.y, vGeomB.z);
        }
    } else if (kind == KIND_IMAGE) {
        vec2 f = p / max(halfSize, vec2(1.0e-6)) * 0.5 + 0.5;
        vec2 uv = mix(vGeomA.xy, vGeomA.zw, f);
        vec2 texel = 0.5 / vec2(textureSize(Sampler0, 0));
        uv = clamp(uv, min(vGeomA.xy, vGeomA.zw) + texel, max(vGeomA.xy, vGeomA.zw) - texel);
        vec4 sampled = texture(Sampler0, uv);
        int mode = int(vGeomB.x);
        if (mode == CONTENT_RGBA) {
            content = sampled;
            useContent = true;
        } else if (mode == CONTENT_ALPHA) {
            coverage = sampled.a;
        } else if (mode == CONTENT_TEXT) {
            // Glyph bitmaps sit on whole device pixels, so each pixel reads exactly its texel. Not
            // depending on the sampler lets text batch with everything else on the atlas page.
            vec2 size = vec2(textureSize(Sampler0, 0));
            coverage = textCoverage(texelFetch(Sampler0, ivec2(uv * size), 0).a, vGeomB.y);
        } else {
            vec2 unitRange = vec2(vGeomB.y) / vec2(textureSize(Sampler0, 0));
            vec2 screenSize = vec2(1.0) / max(fwidth(uv), vec2(1.0e-6));
            float screenRange = max(0.5 * dot(unitRange, screenSize), 1.0);
            float signedDistance = median3(sampled.rgb) - 0.5 + vGeomB.z;
            coverage = clamp(screenRange * signedDistance + 0.5, 0.0, 1.0);
        }
        if ((flags & FLAG_NO_EDGE_AA) == 0) {
            coverage *= coverageOf(max(abs(p.x) - halfSize.x, abs(p.y) - halfSize.y), pixel);
        }
    }

    vec4 color;
    if (useContent) {
        // Premultiplied image content, modulated by the paint alpha.
        color = content * vColor.a;
        if (vExtra.y >= 0.0) {
            vec4 straight = color.a > 0.0 ? vec4(color.rgb / color.a, color.a) : vec4(0.0);
            straight = applyFilter(int(vExtra.y), straight);
            color = vec4(straight.rgb * straight.a, straight.a);
        }
    } else {
        vec4 straight;
        if (paintAddress >= 0) {
            straight = paintColor(paintAddress, vRect.xy + p);
            straight.a *= vColor.a;
        } else {
            straight = vColor.a > 0.0 ? vec4(vColor.rgb / vColor.a, vColor.a) : vec4(0.0);
        }
        if (vExtra.y >= 0.0) {
            straight = applyFilter(int(vExtra.y), straight);
        }
        color = vec4(straight.rgb * straight.a, straight.a);
    }

    // How coverage applies depends on the blend mode (Extra.w): uncovered pixels must leave the
    // destination as it is. Most modes do that when the color fades out, DstIn when the alpha goes
    // to one, Clear when the alpha is the coverage itself, Modulate when the color goes to white.
    float covered = coverage * clipCoverage(vPosition.zw);
    int coverageMode = int(vExtra.w);
    if (coverageMode == 1) {
        fragColor = vec4(0.0, 0.0, 0.0, 1.0 - covered * (1.0 - color.a));
    } else if (coverageMode == 2) {
        fragColor = vec4(0.0, 0.0, 0.0, covered);
    } else if (coverageMode == 3) {
        fragColor = mix(vec4(1.0), color, covered);
    } else {
        fragColor = color * covered * ColorModulator;
    }
}
