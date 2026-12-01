#version 330

#moj_import <nebula:hand_mask.glsl>

uniform sampler2D DepthSampler;

out vec4 fragColor;

void main() {
    ivec2 last = textureSize(DepthSampler, 0) - 1;
    ivec2 origin = ivec2(gl_FragCoord.xy) * CELL;
    int rows[CELL + 4];
    for (int y = 0; y < CELL + 4; ++y) {
        rows[y] = maskRow(DepthSampler, origin + ivec2(-2, y - 2), CELL + 4, last);
    }

    int mask = (1 << CELL) - 1;
    vec2 center = vec2(origin) + float(CELL) * 0.5;
    vec2 best = vec2(30000.0);
    float bestLength = 1e20;
    for (int y = 0; y < CELL; ++y) {
        int edges = maskEdges(rows[y], rows[y + 1], rows[y + 2], rows[y + 3], rows[y + 4]) & mask;
        if (edges == 0) continue;
        for (int x = 0; x < CELL; ++x) {
            if ((edges & (1 << x)) == 0) continue;
            ivec2 pixel = origin + ivec2(x, y);
            if (pixel.x > last.x || pixel.y > last.y) continue;
            vec2 candidate = vec2(pixel) + 0.5 - center;
            float candidateLength = dot(candidate, candidate);
            if (candidateLength < bestLength) {
                bestLength = candidateLength;
                best = candidate;
            }
        }
    }

    fragColor = vec4(best, 0.0, 1.0);
}
