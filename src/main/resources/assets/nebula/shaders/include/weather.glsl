#version 330

#moj_import <nebula:noise.glsl>

layout(std140) uniform Weather {
    vec4 Screen;
    vec4 CameraBlock;
    vec4 CameraFrac;
    vec4 Map;
    vec4 Rain;
    vec4 Snow;
    vec4 Misc;
    vec4 SkyColor;
    vec4 LayerPhase[3];
    vec4 LayerBox[3];
    mat4 ViewProj;
    mat4 InvViewProj;
};

const int MAP_SIZE = 256;
const float UNKNOWN_HEIGHT = -90000.0;
const int FLAG_FLUID = 1;
const int FLAG_PARTIAL = 2;
const int FLAG_LOWER_SNOW = 4;
const int FLAG_LOWER2_SNOW = 8;
const float TRANSITION = 0.85;

uint pcg(uint value) {
    uint state = value * 747796405u + 2891336453u;
    uint word = ((state >> ((state >> 28u) + 4u)) ^ state) * 277803737u;
    return (word >> 22u) ^ word;
}

float random01(inout uint state) {
    state = pcg(state);
    return float(state >> 8u) / 16777216.0;
}

float fbm(vec2 p) {
    float value = 0.0;
    float amplitude = 0.5;
    for (int i = 0; i < 4; i++) {
        value += valueNoise2(p) * amplitude;
        p = mat2(1.6, 1.2, -1.2, 1.6) * p + vec2(17.3, 9.1);
        amplitude *= 0.5;
    }
    return value / 0.9375;
}

vec2 quadCorner(int vertex) {
    return vec2((vertex ^ (vertex >> 1)) & 1, (vertex >> 1) & 1);
}

ivec2 worldColumn(vec3 relative) {
    return ivec2(floor(CameraFrac.xz + relative.xz)) + ivec2(CameraBlock.xz);
}

float worldY(vec3 relative) {
    return CameraBlock.y + CameraFrac.y + relative.y;
}

vec3 worldPosition(vec3 relative) {
    return CameraBlock.xyz + (CameraFrac.xyz + relative);
}

bool insideMap(ivec2 column) {
    return all(lessThan(uvec2(column - ivec2(Map.xy)), uvec2(MAP_SIZE)));
}

vec4 surfaceAt(sampler2D map, ivec2 column) {
    if (!insideMap(column)) return vec4(UNKNOWN_HEIGHT * 2.0, 0.0, UNKNOWN_HEIGHT * 2.0, UNKNOWN_HEIGHT * 2.0);
    ivec2 texel = column & (MAP_SIZE - 1);
    return texelFetch(map, ivec2(texel.x * 3, texel.y), 0);
}

vec4 quartersAt(sampler2D map, ivec2 column) {
    ivec2 texel = column & (MAP_SIZE - 1);
    return texelFetch(map, ivec2(texel.x * 3 + 1, texel.y), 0);
}

vec4 extraAt(sampler2D map, ivec2 column) {
    if (!insideMap(column)) return vec4(UNKNOWN_HEIGHT * 2.0, UNKNOWN_HEIGHT * 2.0, UNKNOWN_HEIGHT * 2.0, 0.0);
    ivec2 texel = column & (MAP_SIZE - 1);
    return texelFetch(map, ivec2(texel.x * 3 + 2, texel.y), 0);
}

bool isKnown(vec4 surface) {
    return surface.x > UNKNOWN_HEIGHT;
}

int surfaceFlags(vec4 surface) {
    return int(surface.y + 0.5) / 65536;
}

ivec2 lightUv(int light) {
    return ivec2((light % 16) * 16, (light / 16) * 16);
}

ivec2 surfaceLight(vec4 surface) {
    if (!isKnown(surface)) return ivec2(0, 240);
    return lightUv(int(surface.y + 0.5) % 256);
}

ivec2 lowerLight(vec4 surface) {
    return lightUv((int(surface.y + 0.5) / 256) % 256);
}

bool holdsSnow(vec4 surface) {
    return isKnown(surface) && (surfaceFlags(surface) & (FLAG_FLUID | FLAG_PARTIAL)) == 0;
}

bool layeredPartial(vec4 surface) {
    return isKnown(surface) && (surfaceFlags(surface) & (FLAG_FLUID | FLAG_PARTIAL)) == FLAG_PARTIAL;
}

bool lowerHoldsSnow(vec4 surface) {
    return isKnown(surface) && (surfaceFlags(surface) & FLAG_LOWER_SNOW) != 0 && surface.w > UNKNOWN_HEIGHT;
}

float exposure(sampler2D map, vec2 point, float y) {
    ivec2 cell = ivec2(floor(point));
    ivec2 camera = ivec2(CameraBlock.xz);
    vec4 own = surfaceAt(map, cell + camera);
    if (!isKnown(own) || y >= own.z - 0.05) return 1.0;
    float best = 0.0;
    for (int dz = -1; dz <= 1; dz++) {
        for (int dx = -1; dx <= 1; dx++) {
            ivec2 local = cell + ivec2(dx, dz);
            vec4 surface = surfaceAt(map, local + camera);
            if (isKnown(surface) && y < surface.z - 0.05) continue;
            vec2 corner = vec2(local);
            vec2 gap = max(vec2(0.0), max(corner - point, point - corner - 1.0));
            best = max(best, 1.0 - smoothstep(0.0, TRANSITION, length(gap)));
        }
    }
    return best;
}

float snowCoverage(vec2 xz) {
    if (Snow.y <= 0.0) return 0.0;
    float shape = fbm(xz * 0.07) * 0.75 + valueNoise2(xz * 0.6) * 0.25;
    float threshold = 1.0 - Snow.y * 1.2;
    return smoothstep(threshold - 0.08, threshold + 0.08, shape);
}

float snowDepth(vec2 xz) {
    return Snow.z * (0.75 + 0.5 * valueNoise2(xz * 0.35 + 3.7)) * snowCoverage(xz);
}

vec4 snowSparkle(vec3 world, vec3 relative, vec3 normal, float footprint) {
    float distance = length(relative);
    if (Snow.w <= 0.0 || distance >= 28.0) return vec4(0.0);
    vec3 grid = world * 10.0;
    bool top = abs(normal.y) > 0.5;
    bool facingX = abs(normal.x) > abs(normal.z);
    vec2 plane = top ? grid.xz : (facingX ? grid.zy : grid.xy);
    float layer = top ? 0.0 : (facingX ? 1.0 : 2.0);
    vec2 cell = floor(plane);
    if (hash12(cell + layer * 7.31) < 1.0 - (0.02 + 0.06 * Snow.w)) return vec4(0.0);
    vec3 view = relative / distance;
    if (hash12(cell * 1.37 + floor(view.xz * 30.0 + view.y * 13.0) + layer) < 0.45) return vec4(0.0);
    vec2 center = vec2(hash12(cell + 3.1), hash12(cell.yx + 5.7)) * 0.5 + 0.25;
    float radius = max(0.2, footprint * 10.0 * 1.1);
    float energy = min(1.0, 0.2 / radius * 1.6);
    float point = 1.0 - smoothstep(radius * 0.3, radius, length(plane - cell - center));
    float fade = 1.0 - smoothstep(10.0, 28.0, distance);
    float hue = hash12(cell + 9.2);
    vec3 tint = hue < 0.6 ? vec3(1.0) : (hue < 0.8 ? vec3(0.6, 0.9, 1.0) : (hue < 0.9 ? vec3(1.0, 0.88, 0.55) : vec3(0.9, 0.72, 1.0)));
    return vec4(tint, clamp(point * energy * fade * (0.7 + 0.6 * Snow.w), 0.0, 1.0));
}
