#version 330

#moj_import <nebula:hand_chams.glsl>
#moj_import <nebula:hand_mask.glsl>

uniform sampler2D DepthSampler;
uniform sampler2D CoarseSampler;

out vec4 fragColor;

void main() {
    ivec2 pixel = ivec2(gl_FragCoord.xy);
    vec2 toSeed = coarseSeed(pixel / CELL, CoarseSampler) - (vec2(pixel) + 0.5);
    float reach = OutlineExtra.z + NEAR_MARGIN;
    if (dot(toSeed, toSeed) >= reach * reach) discard;

    bool edge = false;
    if (texelFetch(DepthSampler, pixel, 0).r > 0.0) {
        ivec2 last = textureSize(DepthSampler, 0) - 1;
        int rows[5];
        for (int y = 0; y < 5; ++y) {
            rows[y] = maskRow(DepthSampler, pixel + ivec2(-2, y - 2), 5, last);
        }
        edge = (maskEdges(rows[0], rows[1], rows[2], rows[3], rows[4]) & 1) != 0;
    }
    fragColor = vec4(edge ? vec2(0.0) : vec2(30000.0), 0.0, 1.0);
}
