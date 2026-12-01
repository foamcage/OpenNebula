#version 330

uniform sampler2D FieldSampler;

layout(std140) uniform FloodStep {
    ivec4 Step;
};

out vec4 fragColor;

void main() {
    ivec2 last = textureSize(FieldSampler, 0) - 1;
    ivec2 pixel = ivec2(gl_FragCoord.xy);
    vec2 best = vec2(30000.0);
    float bestLength = 1e20;

    for (int y = -1; y <= 1; ++y) {
        for (int x = -1; x <= 1; ++x) {
            ivec2 neighbor = clamp(pixel + ivec2(x, y) * Step.x, ivec2(0), last);
            vec2 candidate = vec2(neighbor - pixel) * SPACING + texelFetch(FieldSampler, neighbor, 0).rg;
            float candidateLength = dot(candidate, candidate);
            if (candidateLength < bestLength) {
                bestLength = candidateLength;
                best = candidate;
            }
        }
    }

    fragColor = vec4(best, 0.0, 1.0);
}
