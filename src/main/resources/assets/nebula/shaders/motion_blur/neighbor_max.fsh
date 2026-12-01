#version 330

uniform sampler2D TileSampler;

out vec4 fragColor;

// Longest motion of this tile and its 8 neighbours, the furthest any blur can reach into this tile.
void main() {
    ivec2 cell = ivec2(gl_FragCoord.xy);
    ivec2 last = textureSize(TileSampler, 0) - 1;
    vec2 longest = vec2(0.0);
    float longestLength = 0.0;
    for (int y = -1; y <= 1; ++y) {
        for (int x = -1; x <= 1; ++x) {
            vec2 motion = texelFetch(TileSampler, clamp(cell + ivec2(x, y), ivec2(0), last), 0).xy;
            float motionLength = dot(motion, motion);
            if (motionLength > longestLength) {
                longestLength = motionLength;
                longest = motion;
            }
        }
    }
    fragColor = vec4(longest, 0.0, 1.0);
}
