#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:sample_lightmap.glsl>
#moj_import <nebula:weather.glsl>

uniform sampler2D Sampler2;
uniform sampler2D SurfaceSampler;
uniform sampler2D ColumnSampler;

out vec3 relative;
out vec3 world;
out vec3 normal;
out vec3 light;
out float thickness;
out float sphericalDistance;
out float cylindricalDistance;

const float BEVEL = 0.06;
const float STEP = 0.3;
const int LAYERS = 3;
const int QUADS_PER_LAYER = 21;
const float gridLines[4] = float[](0.0, BEVEL, 1.0 - BEVEL, 1.0);
const ivec2 directions[4] = ivec2[](ivec2(1, 0), ivec2(-1, 0), ivec2(0, 1), ivec2(0, -1));

struct Column {
    vec4 main;
    vec4 extra;
};

ivec2 columnId;
vec2 columnXZ;
vec2 offsetXZ;

Column columnOf(ivec2 column) {
    Column result;
    result.main = surfaceAt(SurfaceSampler, column);
    result.extra = extraAt(SurfaceSampler, column);
    return result;
}

#ifdef PARTIAL
const float CELL = 0.5;
const float halfLines[4] = float[](0.0, BEVEL, 0.5 - BEVEL, 0.5);
Column cells[16];

Column cellAt(ivec2 offset) {
    ivec2 index = clamp(offset, ivec2(-1), ivec2(2)) + 1;
    return cells[index.x + index.y * 4];
}
#else
const float CELL = 1.0;

Column cellAt(ivec2 offset) {
    return columnOf(columnId + clamp(offset, ivec2(-1), ivec2(1)));
}
#endif

void cull() {
    gl_Position = vec4(2.0, 2.0, 2.0, 1.0);
    relative = vec3(0.0);
    world = vec3(0.0);
    normal = vec3(0.0, 1.0, 0.0);
    light = vec3(0.0);
    thickness = 0.0;
    sphericalDistance = 0.0;
    cylindricalDistance = 0.0;
}

float surfaceTop(Column column, int layer) {
    return layer == 0 ? column.main.x : (layer == 1 ? column.main.w : column.extra.y);
}

float surfaceBase(Column column, int layer) {
    return layer == 0 ? column.main.z : (layer == 1 ? column.extra.x : column.extra.z);
}

bool surfaceHolds(Column column, int layer) {
    if (!isKnown(column.main) || surfaceTop(column, layer) <= UNKNOWN_HEIGHT) return false;
    if (layer == 0) return holdsSnow(column.main);
    return (surfaceFlags(column.main) & (layer == 1 ? FLAG_LOWER_SNOW : FLAG_LOWER2_SNOW)) != 0;
}

ivec2 surfaceLightOf(Column column, int layer) {
    return layer == 0 ? surfaceLight(column.main) : (layer == 1 ? lowerLight(column.main) : lightUv(int(column.extra.w + 0.5)));
}

int meetingSurface(Column other, float level) {
    if (!isKnown(other.main)) return -2;
    for (int layer = 0; layer < LAYERS; layer++) {
        float top = surfaceTop(other, layer);
        if (top <= UNKNOWN_HEIGHT) return -2;
        if (top <= level + 0.01) return layer;
        if (surfaceBase(other, layer) <= level + 0.01) return -1;
    }
    return -2;
}

bool rimAgainst(Column other, float level) {
    int layer = meetingSurface(other, level);
    if (layer == -1) return false;
    if (layer == -2) return true;
    return !(surfaceHolds(other, layer) && surfaceTop(other, layer) > level - STEP);
}

float layerDepth(vec2 point) {
    vec2 relativeXZ = offsetXZ + point - CameraFrac.xz;
    return snowDepth(columnXZ + point) * (1.0 - smoothstep(Map.z - 6.0, Map.z - 1.0, length(relativeXZ)));
}

float vertexHeight(ivec2 owner, int layer, vec2 point, out float depth, out vec2 outward, out float open) {
    float level = surfaceTop(cellAt(owner), layer);
    vec2 local = point / CELL - vec2(owner);
    bool onX = local.x < 0.001 || local.x > 0.999;
    bool onZ = local.y < 0.001 || local.y > 0.999;
    ivec2 stepX = ivec2(local.x > 0.5 ? 1 : -1, 0);
    ivec2 stepZ = ivec2(0, local.y > 0.5 ? 1 : -1);
    outward = vec2(0.0);
    if (onX && rimAgainst(cellAt(owner + stepX), level)) outward += vec2(stepX);
    if (onZ && rimAgainst(cellAt(owner + stepZ), level)) outward += vec2(stepZ);
    if (onX && onZ && outward == vec2(0.0) && rimAgainst(cellAt(owner + stepX + stepZ), level)) outward = vec2(stepX + stepZ);
    open = layer > 0 ? exposure(SurfaceSampler, offsetXZ + point, level) : 1.0;
    depth = layerDepth(point) * open;
    return level + depth - (outward != vec2(0.0) ? min(BEVEL, depth * 0.45) : 0.0);
}

#ifdef PARTIAL
Column columnCells[9];

Column columnAt(ivec2 offset) {
    ivec2 index = clamp(offset, ivec2(-1), ivec2(1)) + 1;
    return columnCells[index.x + index.y * 3];
}

ivec2 quarterOf(ivec2 column, vec2 local) {
    return column * 2 + ivec2(clamp(floor(local * 2.0), vec2(0.0), vec2(1.0)));
}

float surfaceHeight(ivec2 owner, int layer, vec2 point, out float depth, out vec2 outward, out float open) {
    ivec2 ownerColumn = ivec2(floor(vec2(owner) * 0.5));
    vec2 local = point - vec2(ownerColumn);
    bool onX = local.x < 0.001 || local.x > 0.999;
    bool onZ = local.y < 0.001 || local.y > 0.999;
    if (onX != onZ) {
        float t = onX ? local.y : local.x;
        ivec2 across = ownerColumn + (onX ? ivec2(local.x > 0.5 ? 1 : -1, 0) : ivec2(0, local.y > 0.5 ? 1 : -1));
        if (t > BEVEL + 0.001 && t < 1.0 - BEVEL - 0.001 && !layeredPartial(columnAt(ownerColumn).main) && !layeredPartial(columnAt(across).main)) {
            vec2 a = onX ? vec2(local.x, BEVEL) : vec2(BEVEL, local.y);
            vec2 b = onX ? vec2(local.x, 1.0 - BEVEL) : vec2(1.0 - BEVEL, local.y);
            float depthA;
            float depthB;
            float openA;
            float openB;
            vec2 outwardB;
            float heightA = vertexHeight(quarterOf(ownerColumn, a), layer, vec2(ownerColumn) + a, depthA, outward, openA);
            float heightB = vertexHeight(quarterOf(ownerColumn, b), layer, vec2(ownerColumn) + b, depthB, outwardB, openB);
            float f = (t - BEVEL) / (1.0 - 2.0 * BEVEL);
            depth = mix(depthA, depthB, f);
            open = mix(openA, openB, f);
            return mix(heightA, heightB, f);
        }
    }
    return vertexHeight(owner, layer, point, depth, outward, open);
}

#define HEIGHT_AT surfaceHeight
#else
#define HEIGHT_AT vertexHeight
#endif

float neighborSnowTop(ivec2 owner, float level, vec2 point, out bool found) {
    float depth;
    vec2 outward;
    float open;
    int layer = meetingSurface(cellAt(owner), level);
    found = layer >= 0 && surfaceHolds(cellAt(owner), layer);
    if (!found) return level;
    return HEIGHT_AT(owner, layer, point, depth, outward, open);
}

bool continuesInto(Column other, float level) {
    int layer = meetingSurface(other, level);
    return layer >= 0 && surfaceHolds(other, layer) && abs(surfaceTop(other, layer) - level) < 0.01;
}

vec3 place(vec2 point, float y) {
    vec2 relativeXZ = offsetXZ + point - CameraFrac.xz;
    return vec3(relativeXZ.x, y - CameraBlock.y - CameraFrac.y, relativeXZ.y);
}

void finish(vec3 position, ivec2 lightCoords, float depth) {
    relative = position;
    world = worldPosition(position);
    light = sample_lightmap(Sampler2, lightCoords).rgb;
    thickness = depth;
    sphericalDistance = fog_spherical_distance(position);
    cylindricalDistance = fog_cylindrical_distance(position);
    gl_Position = ProjMat * ModelViewMat * vec4(position, 1.0);
}

vec2 edgePoint(int edge, float t, float side) {
    return edge == 0 ? vec2(side, t) : (edge == 1 ? vec2(0.0, t) : (edge == 2 ? vec2(t, side) : vec2(t, 0.0)));
}

#ifdef PARTIAL
Column halfCellOf(Column column, vec4 quarters, int quarter) {
    if (!layeredPartial(column.main)) return column;
    int encoded = int(column.main.y + 0.5);
    int flags = encoded / 65536;
    int lights = encoded - flags * 65536;
    Column result = column;
    float level = quarters[quarter];
    if (level <= UNKNOWN_HEIGHT) {
        result.main.x = floor(column.main.x - 0.01);
        return result;
    }
    result.main.x = level;
    result.main.y = float(lights + (flags & ~FLAG_PARTIAL) * 65536);
    return result;
}

void main() {
    int entry = gl_VertexID / (4 * QUADS_PER_LAYER * 4);
    int quad = (gl_VertexID / 4) % (4 * QUADS_PER_LAYER);
    vec2 uv = quadCorner(gl_VertexID & 3);
    int quarter = quad / QUADS_PER_LAYER;
    int part = quad % QUADS_PER_LAYER;
    ivec2 offset = ivec2(texelFetch(ColumnSampler, ivec2(entry & 255, entry >> 8), 0).rg);
    ivec2 column = ivec2(CameraBlock.xz) + offset;
    columnXZ = vec2(column);
    offsetXZ = vec2(offset);

    vec4 quarterSets[9];
    for (int dz = -1; dz <= 1; dz++) {
        for (int dx = -1; dx <= 1; dx++) {
            Column neighbor = columnOf(column + ivec2(dx, dz));
            columnCells[(dx + 1) + (dz + 1) * 3] = neighbor;
            quarterSets[(dx + 1) + (dz + 1) * 3] = layeredPartial(neighbor.main) ? quartersAt(SurfaceSampler, column + ivec2(dx, dz)) : vec4(0.0);
        }
    }
    for (int hz = -1; hz <= 2; hz++) {
        for (int hx = -1; hx <= 2; hx++) {
            ivec2 halfCell = ivec2(hx, hz);
            ivec2 owner = ivec2(floor(vec2(halfCell) * 0.5));
            ivec2 inner = halfCell - owner * 2;
            int index = (owner.x + 1) + (owner.y + 1) * 3;
            cells[(hx + 1) + (hz + 1) * 4] = halfCellOf(columnCells[index], quarterSets[index], inner.x + inner.y * 2);
        }
    }

    ivec2 own = ivec2(quarter % 2, quarter / 2);
    Column me = cellAt(own);
    if (!surfaceHolds(me, 0)) {
        cull();
        return;
    }
    float level = me.main.x;
    vec2 origin = vec2(own) * 0.5;
    float depth;
    float open;
    vec2 outward;
    vec3 position;

    if (part < 9) {
        vec2 point = origin + vec2(halfLines[part % 3 + int(uv.x)], halfLines[part / 3 + int(uv.y)]);
        position = place(point, surfaceHeight(own, 0, point, depth, outward, open));
        normal = normalize(vec3(outward.x * 1.2, 1.0, outward.y * 1.2));
    } else {
        int edge = (part - 9) / 3;
        ivec2 direction = directions[edge];
        Column neighbor = cellAt(own + direction);
        bool rim = rimAgainst(neighbor, level);
        bool found;
        vec2 point = origin + edgePoint(edge, halfLines[(part - 9) % 3 + int(uv.x)], 0.5);
        float neighborTop = neighborSnowTop(own + direction, level, point, found);
        if ((!rim && !found) || (!rim && continuesInto(neighbor, level))) {
            cull();
            return;
        }
        float top = surfaceHeight(own, 0, point, depth, outward, open);
        float bottom = max(level, found ? neighborTop : level);
        position = place(point, mix(min(bottom, top), top, uv.y));
        normal = rim ? vec3(float(direction.x), 0.0, float(direction.y)) : normalize(vec3(float(direction.x) * 0.5, 1.0, float(direction.y) * 0.5));
    }
    finish(position, surfaceLight(columnCells[4].main), depth);
}
#else
void main() {
    int entry = gl_VertexID / (QUADS_PER_LAYER * 4);
    int part = (gl_VertexID / 4) % QUADS_PER_LAYER;
    vec2 uv = quadCorner(gl_VertexID & 3);
    vec2 listed = texelFetch(ColumnSampler, ivec2(entry & 255, entry >> 8), 0).rg;
    int encoded = int(listed.x);
    int layer = (encoded + 512) >> 10;
    ivec2 offset = ivec2(encoded - (layer << 10), int(listed.y));
    columnId = ivec2(CameraBlock.xz) + offset;
    columnXZ = vec2(columnId);
    offsetXZ = vec2(offset);
    Column center = cellAt(ivec2(0));
    float level = surfaceTop(center, layer);
    float depth;
    float open;
    vec2 outward;
    vec3 position;

    if (part < 9) {
        vec2 point = vec2(gridLines[part % 3 + int(uv.x)], gridLines[part / 3 + int(uv.y)]);
        position = place(point, vertexHeight(ivec2(0), layer, point, depth, outward, open));
        normal = normalize(vec3(outward.x * 1.2, 1.0, outward.y * 1.2));
    } else {
        int edge = (part - 9) / 3;
        ivec2 direction = directions[edge];
        Column neighbor = cellAt(direction);
        bool rim = rimAgainst(neighbor, level);
        bool found;
        vec2 point = edgePoint(edge, gridLines[(part - 9) % 3 + int(uv.x)], 1.0);
        float neighborTop = neighborSnowTop(direction, level, point, found);
        if ((!rim && !found) || (!rim && continuesInto(neighbor, level))) {
            cull();
            return;
        }
        float top = vertexHeight(ivec2(0), layer, point, depth, outward, open);
        float bottom = max(level, found ? neighborTop : level);
        position = place(point, mix(min(bottom, top), top, uv.y));
        normal = rim ? vec3(float(direction.x), 0.0, float(direction.y)) : normalize(vec3(float(direction.x) * 0.5, 1.0, float(direction.y) * 0.5));
    }
    finish(position, surfaceLightOf(center, layer), depth);
    if (layer > 0) light = mix(light, sample_lightmap(Sampler2, surfaceLight(center.main)).rgb, open);
}
#endif
