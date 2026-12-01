#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:sample_lightmap.glsl>
#moj_import <nebula:weather.glsl>

uniform sampler2D SceneSampler;
uniform sampler2D DepthSampler;
uniform sampler2D TerrainDepthSampler;
uniform sampler2D SurfaceSampler;
#ifdef SNOW
uniform sampler2D Sampler2;
#endif

in vec2 texCoord;

out vec4 fragColor;

vec4 clipPoint(vec2 fragment, float depth) {
    return vec4(fragment / Screen.xy * 2.0 - 1.0, Screen.w > 0.5 ? depth : depth * 2.0 - 1.0, 1.0);
}

vec3 positionAt(vec2 fragment, float depth) {
    vec4 point = InvViewProj * clipPoint(fragment, depth);
    return point.xyz / point.w;
}

float viewDepth(vec2 fragment, float depth) {
    return 1.0 / dot(vec4(InvViewProj[0].w, InvViewProj[1].w, InvViewProj[2].w, InvViewProj[3].w), clipPoint(fragment, depth));
}

float depthAt(ivec2 pixel) {
    return texelFetch(DepthSampler, clamp(pixel, ivec2(0), ivec2(Screen.xy) - 1), 0).r;
}

vec3 pixelPosition(ivec2 pixel) {
    return positionAt(vec2(pixel) + 0.5, depthAt(pixel));
}

vec3 axisDelta(ivec2 pixel, ivec2 axis, vec3 center, float centerDistance) {
    vec3 forward = pixelPosition(pixel + axis);
    vec3 backward = pixelPosition(pixel - axis);
    return abs(length(forward) - centerDistance) < abs(centerDistance - length(backward)) ? forward - center : center - backward;
}

vec3 surfaceNormal(ivec2 pixel, vec3 center, out bool aligned) {
    float centerDistance = length(center);
    vec3 normal = normalize(cross(axisDelta(pixel, ivec2(1, 0), center, centerDistance), axisDelta(pixel, ivec2(0, 1), center, centerDistance)));
    if (dot(normal, center) > 0.0) normal = -normal;
    vec3 axis = abs(normal);
    aligned = true;
    if (axis.y > 0.94) return vec3(0.0, sign(normal.y), 0.0);
    if (axis.x > 0.94) return vec3(sign(normal.x), 0.0, 0.0);
    if (axis.z > 0.94) return vec3(0.0, 0.0, sign(normal.z));
    aligned = false;
    return normal;
}

#ifdef RAIN
float edgeFade(vec2 uv) {
    vec2 edge = min(uv, 1.0 - uv);
    return smoothstep(0.0, 0.08, min(edge.x, edge.y));
}

bool onScreen(vec2 uv) {
    return uv.x > 0.0 && uv.y > 0.0 && uv.x < 1.0 && uv.y < 1.0;
}

float behindScene(vec3 position, vec4 clip, out vec2 uv) {
    uv = vec2(0.0);
    if (clip.w <= 0.05) return -2000.0;
    uv = clip.xy / clip.w * 0.5 + 0.5;
    if (!onScreen(uv)) return -2000.0;
    ivec2 pixel = ivec2(uv * Screen.xy);
    float depth = texelFetch(DepthSampler, pixel, 0).r;
    if (depth == 0.0) return -1000.0;
    return length(position) * (1.0 - viewDepth(vec2(pixel) + 0.5, depth) / clip.w);
}

vec3 skyReflection(vec3 direction, vec4 clip) {
    vec3 sky = mix(FogColor.rgb, SkyColor.rgb * 0.85, sqrt(clamp(direction.y, 0.0, 1.0)));
    if (clip.w <= 0.0) return sky;
    vec2 uv = clip.xy / clip.w * 0.5 + 0.5;
    if (!onScreen(uv) || texelFetch(DepthSampler, ivec2(uv * Screen.xy), 0).r != 0.0) return sky;
    return mix(sky, texture(SceneSampler, uv).rgb, edgeFade(uv));
}

vec3 traceReflection(vec3 origin, vec3 direction) {
    vec4 clipStep = ViewProj * vec4(direction, 0.0);
    vec4 clipOrigin = ViewProj * vec4(origin, 1.0);
    int steps = int(Misc.z);
    float stepLength = 0.08 + length(origin) * 0.015;
    float previous = 0.0;
    float t = stepLength;
    for (int i = 0; i < steps; i++) {
        vec2 uv;
        float behind = behindScene(origin + direction * t, clipOrigin + clipStep * t, uv);
        if (behind < -1500.0) break;
        if (behind > 0.0) {
            if (behind > stepLength * 2.0 + 0.25) break;
            float front = previous;
            float back = t;
            for (int j = 0; j < 5; j++) {
                float middle = (front + back) * 0.5;
                vec2 middleUv;
                if (behindScene(origin + direction * middle, clipOrigin + clipStep * middle, middleUv) > 0.0) back = middle;
                else front = middle;
            }
            vec2 hitUv;
            behindScene(origin + direction * back, clipOrigin + clipStep * back, hitUv);
            float fade = edgeFade(hitUv);
            vec3 hit = texture(SceneSampler, hitUv).rgb;
            return fade >= 1.0 ? hit : mix(skyReflection(direction, clipStep), hit, fade);
        }
        previous = t;
        t += stepLength;
        stepLength *= 1.18;
    }
    return skyReflection(direction, clipStep);
}

vec3 groundColor(vec3 base, vec3 position, vec3 normal, bool aligned, vec3 world, vec4 inside, float exposed) {
    float wet = exposed * Rain.y;
    float luma = luminance(base);
    vec3 color = max(mix(vec3(luma), base, 1.0 + 0.3 * wet), 0.0) * (1.0 - 0.4 * wet);
    if (abs(normal.y) < 0.5) color *= 1.0 - 0.12 * wet * valueNoise2(vec2((world.x + world.z) * 6.0, world.y * 0.7));

    float puddle = 0.0;
    if (normal.y > 0.9 && Rain.z > 0.0) {
        float shape = fbm(world.xz * 0.09) * 0.7 + valueNoise2(world.xz * 0.45) * 0.3;
        float threshold = mix(0.95, 0.3, Rain.z);
        puddle = smoothstep(threshold, threshold + 0.06, shape) * smoothstep(0.3, 1.0, exposed) * Rain.y;
    }
    color = mix(color, color * 0.55, puddle);
    if (!aligned) return color;

    vec3 view = normalize(position);
    float grazing = 1.0 - max(dot(-view, normal), 0.0);
    float grazing2 = grazing * grazing;
    float fresnelTerm = grazing2 * grazing2 * grazing;
    float fresnel = 0.02 + 0.98 * fresnelTerm;
    float puddleFresnel = 0.06 + 0.94 * fresnelTerm;
    float weight = fresnel * wet * (normal.y > 0.5 ? 0.55 : 0.25);
    weight = max(weight, puddle * min(1.0, puddleFresnel * 1.6 + 0.12)) * Rain.w;
    if (weight > 0.01) {
        vec3 reflection = traceReflection(position + normal * 0.02, reflect(view, normal));
        color = mix(color, reflection, min(weight, 0.95));
    }
    return color;
}
#else
vec3 groundColor(vec3 base, vec3 position, vec3 normal, bool aligned, vec3 world, vec4 inside, float exposed) {
    float amount = 0.0;
    if (normal.y > 0.5) {
        amount = exposed * snowCoverage(world.xz);
    } else if (abs(normal.y) < 0.5 && isKnown(inside)) {
        float below = inside.x - world.y;
        if (below >= 0.0) {
            float edge = 0.07 + 0.06 * valueNoise2(vec2((world.x + world.z) * 6.0, 0.5));
            amount = exposed * (1.0 - smoothstep(edge - 0.02, edge + 0.01, below)) * snowCoverage(world.xz);
        }
    }
    if (Misc.w > 0.5) {
        bool onTopBlock = world.y >= inside.z - 0.01;
        bool layered = (layeredPartial(inside) && onTopBlock) || (normal.y > 0.5 ? holdsSnow(inside) && abs(world.y - inside.x) < 0.03 : holdsSnow(inside) && onTopBlock);
        if (layered) amount *= smoothstep(Map.z - 6.0, Map.z - 1.0, length(position.xz));
    }
    if (amount <= 0.001) return base;

    bool underneath = lowerHoldsSnow(inside) && abs(world.y - inside.w) < 0.03;
    vec3 light = sample_lightmap(Sampler2, surfaceLight(inside)).rgb;
    if (underneath) light = mix(sample_lightmap(Sampler2, lowerLight(inside)).rgb, light, exposed);
    float shade = normal.y > 0.5 ? 1.0 : (abs(normal.z) > abs(normal.x) ? 0.8 : 0.6);
    float grain = 0.94 + 0.06 * valueNoise2(world.xz * 9.0 + world.y);
    vec3 snow = vec3(0.88, 0.91, 0.96) * light * shade * grain;
    snow *= mix(vec3(0.92, 0.95, 1.05), vec3(1.0), shade);
    vec4 sparkle = snowSparkle(world, position, normal, length(fwidth(world)));
    snow = mix(snow, sparkle.rgb * max(light, vec3(0.25)), sparkle.a);
    return mix(base, snow, amount);
}
#endif

void main() {
    ivec2 pixel = ivec2(gl_FragCoord.xy);
    float depth = texelFetch(DepthSampler, pixel, 0).r;
    if (depth == 0.0 || depth != texelFetch(TerrainDepthSampler, pixel, 0).r) discard;

    vec3 position = positionAt(gl_FragCoord.xy, depth);
    float fog = total_fog_value(length(position), fog_cylindrical_distance(position), FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd) * FogColor.a;
    if (fog > 0.97) discard;

    bool aligned;
    vec3 normal = surfaceNormal(pixel, position, aligned);
    if (normal.y < -0.5) discard;
    vec3 world = worldPosition(position);
    vec3 probe = normal.y > 0.5 ? position : position + vec3(normal.x, 0.0, normal.z) * 0.25;
    float exposed = exposure(SurfaceSampler, CameraFrac.xz + probe.xz, world.y);
    if (exposed <= 0.0) discard;

    vec4 inside = surfaceAt(SurfaceSampler, worldColumn(position - normal * 0.02));
    vec3 scene = texelFetch(SceneSampler, pixel, 0).rgb;
    vec3 base = (scene - FogColor.rgb * fog) / (1.0 - fog);
    fragColor = vec4(mix(groundColor(base, position, normal, aligned, world, inside, exposed), FogColor.rgb, fog), 1.0);
}
