#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:sample_lightmap.glsl>
#moj_import <nebula:weather.glsl>

uniform sampler2D Sampler2;
uniform sampler2D SurfaceSampler;

out vec2 local;
out vec4 tint;
#ifdef SPLASH
flat out int kind;
#endif

const float SPLASH_LIFE = 0.32;
const float SPLASH_RADIUS = 18.0;

void cull() {
    gl_Position = vec4(2.0, 2.0, 2.0, 1.0);
    local = vec2(0.0);
    tint = vec4(0.0);
#ifdef SPLASH
    kind = 0;
#endif
}

void finish(vec3 relative, vec4 surface, vec3 base, float alpha) {
    float fog = total_fog_value(fog_spherical_distance(relative), fog_cylindrical_distance(relative), FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd) * FogColor.a;
    tint = vec4(mix(base * sample_lightmap(Sampler2, surfaceLight(surface)).rgb, FogColor.rgb, fog), alpha * (1.0 - 0.5 * fog));
}

#ifdef SPLASH
float pixelsPerBlock(float w) {
    return Screen.y * 0.5 * ProjMat[1][1] / w;
}

void main() {
    int vertex = gl_VertexID;
    int slot = vertex / 20;
    int part = (vertex / 4) % 5;
    vec2 corner = quadCorner(vertex & 3) * 2.0 - 1.0;
    uint slotSeed = uint(slot) * 747796405u + 3u;
    float offset = random01(slotSeed);
    float period = 0.55 + 0.25 * random01(slotSeed);
    float cycleTime = Screen.z / period + offset;
    float life = fract(cycleTime) * period;
    uint seed = (uint(slot) * 2246822519u) ^ (uint(int(mod(floor(cycleTime), 65536.0))) * 3266489917u);
    vec2 spread = vec2(random01(seed), random01(seed)) * 2.0 - 1.0;
    if (life > SPLASH_LIFE || dot(spread, spread) > 1.0) {
        cull();
        return;
    }

    ivec2 column = ivec2(CameraBlock.xz) + ivec2(floor(spread * SPLASH_RADIUS));
    vec4 surface = surfaceAt(SurfaceSampler, column);
    vec2 inside = vec2(random01(seed), random01(seed));
    vec3 ground = vec3(
        float(column.x - int(CameraBlock.x)) + inside.x - CameraFrac.x,
        surface.x - CameraBlock.y - CameraFrac.y,
        float(column.y - int(CameraBlock.z)) + inside.y - CameraFrac.z
    );
    if (!isKnown(surface) || abs(ground.y) > 24.0) {
        cull();
        return;
    }

    float age = life / SPLASH_LIFE;
    float fade = 1.0 - smoothstep(SPLASH_RADIUS * 0.6, SPLASH_RADIUS, length(ground.xz));
    bool fluid = (surfaceFlags(surface) & FLAG_FLUID) != 0;
    vec3 base = mix(vec3(0.72, 0.77, 0.86), FogColor.rgb, 0.3) + 0.1;

    if (part == 0) {
        float size = (0.04 + 0.09 * sqrt(age)) * (fluid ? 1.4 : 1.0) * (0.8 + 0.4 * inside.x);
        vec3 position = ground + vec3(corner.x * size, 0.015, corner.y * size);
        gl_Position = ProjMat * ModelViewMat * vec4(position, 1.0);
        local = corner;
        kind = 2;
        finish(position, surface, base, (1.0 - age) * (1.0 - age) * 0.22 * fade);
        return;
    }

    uint partSeed = seed + uint(part) * 977u;
    float angle = (float(part) + random01(partSeed)) * 1.5707963;
    float outward = 0.5 + 0.5 * random01(partSeed);
    float upward = 1.3 + 0.8 * random01(partSeed);
    vec3 position = ground + vec3(cos(angle) * outward * life, upward * life - 7.0 * life * life + 0.01, sin(angle) * outward * life);
    vec4 view = ModelViewMat * vec4(position, 1.0);
    vec4 clip = ProjMat * view;
    if (position.y < ground.y || clip.w < 0.05) {
        cull();
        return;
    }
    float sizePixels = 0.012 * pixelsPerBlock(clip.w);
    float drawSize = 0.012 * max(1.0, 0.8 / sizePixels);
    float coverage = min(sizePixels / 0.8, 1.0);
    view.xy += corner * drawSize;
    gl_Position = ProjMat * view;
    local = corner;
    kind = 3;
    finish(position, surface, base, 0.45 * (1.0 - age) * coverage * coverage * fade);
}
#else
int layerOf(int id) {
    return id < int(LayerBox[1].w) ? 0 : (id < int(LayerBox[2].w) ? 1 : 2);
}

vec3 boxPosition(int layer, inout uint seed) {
    vec3 box = LayerBox[layer].xyz;
    vec3 start = vec3(random01(seed), random01(seed), random01(seed)) * box;
    return mod(start - LayerPhase[layer].xyz, box) - box * 0.5;
}

float boxFade(vec3 relative, int layer) {
    vec3 halfBox = LayerBox[layer].xyz * 0.5;
    float edge = max(abs(relative.x) / halfBox.x, abs(relative.z) / halfBox.z);
    float fade = (1.0 - smoothstep(0.7, 1.0, edge)) * (1.0 - smoothstep(0.7, 1.0, abs(relative.y) / halfBox.y));
    if (layer > 0) {
        vec3 inner = LayerBox[layer - 1].xyz * 0.5;
        float inside = max(max(abs(relative.x) / inner.x, abs(relative.z) / inner.z), abs(relative.y) / inner.y);
        fade *= smoothstep(0.5, 0.9, inside);
    }
    return fade;
}

float pixelsPerBlock(float w) {
    return Screen.y * 0.5 * ProjMat[1][1] / w;
}

#ifdef RAIN
void main() {
    int id = gl_VertexID / 4;
    vec2 corner = quadCorner(gl_VertexID & 3) * 2.0 - 1.0;
    int layer = layerOf(id);
    uint seed = uint(id) * 2654435761u + 7u;
    vec3 head = boxPosition(layer, seed);
    float variation = random01(seed);
    float windFactor = 1.0 - 0.15 * float(layer);
    vec3 velocity = vec3(Misc.x * windFactor, -LayerPhase[layer].w, Misc.y * windFactor);
    vec3 tail = head - velocity * (0.055 + 0.03 * variation) * (1.0 + 0.35 * float(layer));

    vec4 surface = surfaceAt(SurfaceSampler, worldColumn(head));
    float headY = worldY(head);
    float tailY = headY + tail.y - head.y;
    if (isKnown(surface)) {
        if (tailY <= surface.x) {
            cull();
            return;
        }
        if (headY < surface.x) head = mix(head, tail, (surface.x - headY) / (tailY - headY));
    }

    float fade = boxFade(head, layer) * smoothstep(0.8, 2.5, length(head));
    vec4 clipHead = ProjMat * ModelViewMat * vec4(head, 1.0);
    vec4 clipTail = ProjMat * ModelViewMat * vec4(tail, 1.0);
    if (fade <= 0.001 || clipHead.w < 0.05 || clipTail.w < 0.05) {
        cull();
        return;
    }

    vec2 halfScreen = Screen.xy * 0.5;
    vec2 axis = clipTail.xy / clipTail.w * halfScreen - clipHead.xy / clipHead.w * halfScreen;
    float axisLength = length(axis);
    vec2 along = axisLength > 0.001 ? axis / axisLength : vec2(0.0, 1.0);
    vec2 across = vec2(-along.y, along.x);
    float widthPixels = (0.006 + 0.004 * float(layer)) * (1.0 + 0.5 * variation) * pixelsPerBlock(clipHead.w);
    float drawPixels = max(widthPixels, 0.85);
    bool atTail = corner.y > 0.0;
    vec4 clip = atTail ? clipTail : clipHead;
    clip.xy += (across * corner.x * drawPixels + along * (atTail ? drawPixels : -drawPixels)) / halfScreen * clip.w;
    gl_Position = clip;
    local = vec2(corner.x, atTail ? 1.0 : 0.0);

    vec3 base = mix(vec3(0.70, 0.75, 0.84), FogColor.rgb, 0.35) + 0.08;
    float alpha = Rain.x * (0.36 + 0.24 * variation) * (widthPixels / drawPixels) * fade * (1.0 - 0.25 * float(layer));
    finish(head, surface, base, alpha);
}
#else
void main() {
    int id = gl_VertexID / 4;
    vec2 corner = quadCorner(gl_VertexID & 3) * 2.0 - 1.0;
    int layer = layerOf(id);
    uint seed = uint(id) * 2654435761u + 13u;
    vec3 position = boxPosition(layer, seed);
    float variation = random01(seed);
    float phase = random01(seed) * 6.2831853;
    float phase2 = random01(seed) * 6.2831853;
    float frequency = 0.8 + random01(seed) * 1.4;
    float amplitude = 0.12 + random01(seed) * 0.3;
    float t = Screen.z;
    position += vec3(sin(t * frequency + phase), sin(t * frequency * 1.3 + phase2) * 0.25, cos(t * frequency * 0.83 + phase2)) * amplitude;

    vec4 surface = surfaceAt(SurfaceSampler, worldColumn(position));
    float fade = boxFade(position, layer) * smoothstep(0.25, 0.8, length(position));
    vec4 view = ModelViewMat * vec4(position, 1.0);
    vec4 clip = ProjMat * view;
    if ((isKnown(surface) && worldY(position) < surface.x + 0.02) || fade <= 0.001 || clip.w < 0.05) {
        cull();
        return;
    }

    float size = Snow.x * (0.034 + 0.026 * variation) * (1.0 + 0.3 * float(layer));
    float sizePixels = size * pixelsPerBlock(clip.w);
    float drawSize = size * max(1.0, 1.1 / sizePixels);
    float coverage = min(sizePixels / 1.1, 1.0);
    view.xy += corner * drawSize;
    gl_Position = ProjMat * view;
    local = corner;

    float alpha = (0.75 + 0.25 * variation) * coverage * coverage * fade * (1.0 - 0.2 * float(layer));
    finish(position, surface, vec3(0.93, 0.95, 1.0), alpha);
}
#endif
#endif
