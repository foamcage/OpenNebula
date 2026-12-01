#version 330

#moj_import <nebula:noise.glsl>
#moj_import <nebula:hand_chams.glsl>

uniform sampler2D SceneSampler;
uniform sampler2D HandSampler;
uniform sampler2D DepthSampler;
uniform sampler2D FieldSampler;
uniform sampler2D CoarseSampler;

out vec4 fragColor;

float fbm(vec2 p) {
    return fbm2(p, 17.1);
}

float coarseDistance(ivec2 pixel) {
    ivec2 last = textureSize(CoarseSampler, 0) - 1;
    ivec2 parent = pixel / CELL;
    vec2 center = vec2(pixel) + 0.5;
    float bestLength = 1e20;
    for (int y = -1; y <= 1; ++y) {
        for (int x = -1; x <= 1; ++x) {
            vec2 candidate = coarseSeed(clamp(parent + ivec2(x, y), ivec2(0), last), CoarseSampler) - center;
            bestLength = min(bestLength, dot(candidate, candidate));
        }
    }
    return sqrt(bestLength);
}

float starLayer(vec2 p, float density, float t, float seed, float sizeScale) {
    vec2 cell = floor(p);
    vec2 local = fract(p);
    float sum = 0.0;
    for (int y = -1; y <= 1; ++y) {
        for (int x = -1; x <= 1; ++x) {
            vec2 offset = vec2(x, y);
            vec2 id = cell + offset + seed;
            float h = hash12(id);
            if (h > density) continue;
            vec2 position = offset + 0.15 + 0.7 * hash22(id) - local;
            float brightness = hash12(id + 13.7);
            float size = (0.05 + 0.1 * brightness * brightness) * sizeScale;
            float squared = dot(position, position);
            if (squared > 36.0 * size * size) continue;
            float twinkle = 0.55 + 0.45 * sin(t * (1.2 + 3.0 * h) + brightness * 40.0);
            float core = 1.0 - smoothstep(0.0, size, sqrt(squared));
            float halo = exp(-squared / (size * size * 5.0)) * 0.35;
            float spike = 0.0;
            if (brightness > 0.75) {
                spike = (
                    max(0.0, 1.0 - abs(position.x) / (size * 0.18)) * max(0.0, 1.0 - abs(position.y) / (size * 4.0)) +
                    max(0.0, 1.0 - abs(position.y) / (size * 0.18)) * max(0.0, 1.0 - abs(position.x) / (size * 4.0))
                ) * 0.6;
            }
            sum += (core + halo + spike) * twinkle;
        }
    }
    return sum;
}

float stars(vec2 p, float t) {
    return starLayer(p * 28.0, Fill.w * 0.55, t, 0.0, 1.0) + starLayer(p * 11.0, Fill.w * 0.35, t, 41.0, 1.2);
}

#if PRESET == 0
vec3 pattern(vec2 p, float t) {
    float warp = FillExtra.z;
    vec2 base = p * 1.4;
    vec2 q = vec2(fbm(base + vec2(0.0, t * 0.06)), fbm(base + vec2(5.2, 1.3) - t * 0.05));
    vec2 warped = base + warp * 4.0 * q;
    vec2 r = vec2(fbm(warped + vec2(1.7, 9.2) + t * 0.04), fbm(warped + vec2(8.3, 2.8) - t * 0.03));
    float n = smoothstep(0.35, 0.8, fbm(base + warp * 4.0 * r));
    vec3 color = mix(DeepColor.rgb, ColorA.rgb * 0.85, n);
    color = mix(color, ColorB.rgb, smoothstep(0.45, 0.9, r.x) * n * 0.85 + smoothstep(0.55, 0.9, r.y) * 0.25);
    color += mix(ColorA.rgb, vec3(1.0), 0.3) * pow(n, 6.0) * 0.7;
    color *= 0.45 + 0.85 * smoothstep(0.25, 0.75, q.y);
    return color + vec3(0.9, 0.92, 1.0) * stars(p, t);
}
#elif PRESET == 1
vec3 pattern(vec2 p, float t) {
    t *= 0.6;
    vec3 color = DeepColor.rgb;
    float wisps = fbm(p * 1.1 + vec2(t * 0.02, 0.0));
    color += mix(ColorA.rgb, ColorB.rgb, fbm(p * 0.8 + 3.0)) * smoothstep(0.45, 0.8, wisps) * 0.55;
    vec2 travel = vec2(t * 0.03, t * 0.01) * FillExtra.z;
    float sky = starLayer((p + travel * 0.4) * 40.0, Fill.w * 0.6, t, 3.0, 0.8) * 0.6
        + starLayer((p + travel) * 20.0, Fill.w * 0.45, t, 9.0, 1.0)
        + starLayer((p + travel * 2.0) * 9.0, Fill.w * 0.25, t, 21.0, 1.3);
    return color + vec3(0.85, 0.9, 1.0) * sky;
}
#else
vec3 pattern(vec2 p, float time) {
    float t = time * 0.8;
    float hue = (p.x + p.y) * 0.7 + fbm(p * 2.0 + t * 0.05) * 1.6 * FillExtra.z + t * 0.12;
    float f = fract(hue);
    vec3 color = f < 1.0 / 3.0
        ? mix(ColorA.rgb, ColorB.rgb, f * 3.0)
        : f < 2.0 / 3.0
            ? mix(ColorB.rgb, OutlineColor2.rgb, f * 3.0 - 1.0)
            : mix(OutlineColor2.rgb, ColorA.rgb, f * 3.0 - 2.0);
    color = mix(DeepColor.rgb, color, 0.8);
    float sweep = pow(max(0.0, 1.0 - abs(fract((p.x - p.y) * 0.35 - t * 0.18) - 0.5) * 9.0), 3.0);
    return color + vec3(sweep * 0.7) + vec3(0.72, 0.736, 0.8) * stars(p, time);
}
#endif

void main() {
    ivec2 pixel = ivec2(gl_FragCoord.xy);
    bool covered = texelFetch(DepthSampler, pixel, 0).r > 0.0;
    float sd = -1e4;
    if (OutlineExtra.w > 0.5) {
        vec2 offset = texelFetch(FieldSampler, pixel, 0).rg;
        float edgeDistance;
        if (offset.x < FIELD_FAR) {
            edgeDistance = length(offset);
        } else {
            vec2 toSeed = coarseSeed(pixel / CELL, CoarseSampler) - (vec2(pixel) + 0.5);
            float reach = FillExtra.w + float(CELL) * 2.0;
            if (!covered && dot(toSeed, toSeed) > reach * reach) discard;
            edgeDistance = coarseDistance(pixel);
        }
        sd = covered ? -(edgeDistance + 0.5) : edgeDistance - 0.5;
        if (!covered && sd > FillExtra.w) discard;
    } else if (!covered) {
        discard;
    }
    vec3 hand = texelFetch(HandSampler, pixel, 0).rgb;

    float scale = Anchor.w;
    vec2 fragment = gl_FragCoord.xy;

    float thickness = Outline.x * scale;
    float glowSize = Outline.w * scale;
#if PRESET == 2
    float gradient = clamp(sd / max(thickness, 1.0), 0.0, 1.0);
    vec3 glowColor = mix(OutlineColor.rgb, OutlineColor2.rgb, gradient);
    vec3 outlineColor = mix(OutlineColor.rgb, OutlineColor2.rgb, smoothstep(0.25, 0.45, gradient));
#else
    float gradient = 0.5 + 0.5 * sin((fragment.x + fragment.y) / Screen.y * 3.0 - OutlineExtra.y * 2.0);
    vec3 glowColor = mix(OutlineColor.rgb, OutlineColor2.rgb, gradient);
    vec3 outlineColor = glowColor;
#endif

    vec3 color;
    if (covered) {
        vec3 base = FillExtra.x < 1.0 ? mix(texelFetch(SceneSampler, pixel, 0).rgb, hand, FillExtra.x) : hand;
        color = base;
        if (Fill.x > 0.0) {
            vec2 origin = Screen.w > 0.5 ? Anchor.xy : Screen.xy * 0.5;
            vec2 p = (fragment - origin) / Screen.y * Fill.z + Screen.xy * 0.5 / Screen.y;
            vec3 fill = clamp(pattern(p, Screen.z) * Fill.y, 0.0, 1.0);
            fill = mix(fill, 1.0 - (1.0 - base) * (1.0 - fill), FillExtra.x);
            color = mix(base, fill, Fill.x);
        }
        color += outlineColor * FillExtra.y * exp(sd / (4.0 * scale)) * Outline.y;
    } else {
        color = hand;
        if (glowSize > 0.0) color += glowColor * exp(-max(sd, 0.0) / glowSize) * OutlineExtra.x * Outline.y;
        float softness = max(Outline.z * scale, 0.5);
        float band = 1.0 - smoothstep(thickness - softness, thickness + softness, sd);
        color = mix(color, outlineColor, band * Outline.y);
    }
    fragColor = vec4(clamp(color, 0.0, 1.0), 1.0);
}
