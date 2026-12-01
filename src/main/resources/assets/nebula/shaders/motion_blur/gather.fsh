#version 330

#moj_import <nebula:motion_blur.glsl>

uniform sampler2D SceneSampler;
uniform sampler2D VelocitySampler;
uniform sampler2D NeighborSampler;

out vec4 fragColor;

float gradientNoise(vec2 fragment) {
    return fract(52.9829189 * fract(dot(fragment, vec2(0.06711056, 0.00583715))));
}

// How much nearer the sample is than this pixel, 0 when it is behind or level with it.
float foregroundOf(float sampleDistance, float ownDistance) {
    return clamp((ownDistance - sampleDistance) * 20.0 / max(ownDistance, 1e-3), 0.0, 1.0);
}

// Trailing shutter: something moving by v over the exposure covered this pixel if it is now at pixel + v * t for
// some t in [0, 1], so samples only go forward along the motion and the blur only trails behind what moves.
//
// The trail itself follows this pixel's own motion, which changes smoothly across the screen. The tile's longest
// motion (McGuire et al. 2012) is only searched for nearer things whose trails cross this pixel. Sampling the trail
// along the tile's motion made every tile blur a little differently, which showed as blocks.
void main() {
    vec2 fragment = gl_FragCoord.xy;
    ivec2 pixel = ivec2(fragment);
    vec4 center = texelFetch(SceneSampler, pixel, 0);
    vec2 longest = texelFetch(NeighborSampler, pixel / int(Screen.w), 0).xy;
    float longestLength = length(longest);
    if (longestLength < 1.0) {
        fragColor = center;
        return;
    }

    vec3 own = texelFetch(VelocitySampler, pixel, 0).xyz;
    float ownLength = length(own.xy);
    float ownReach = max(ownLength, 0.5);
    float jitter = gradientNoise(fragment) - 0.5;
    vec2 last = Screen.xy - 1.0;
    vec4 total = vec4(0.0);

    // Own trail. Samples nearer than this pixel only count if their own motion reaches back to it.
    float count = clamp(ceil(ownLength), 2.0, Params.x);
    for (int i = 0; i < int(count); ++i) {
        float t = clamp((float(i) + 0.5 + jitter) / count, 0.0, 1.0);
        vec2 position = fragment + own.xy * t;
        vec3 sampled = texelFetch(VelocitySampler, ivec2(clamp(position, vec2(0.0), last)), 0).xyz;
        float reach = max(mix(ownReach, length(sampled.xy), foregroundOf(sampled.z, own.z)), 0.5);
        float weight = clamp(reach - ownLength * t, 0.0, 1.0) / reach * (1.2 - t);
        total += vec4(textureLod(SceneSampler, position / Screen.xy, 0.0).rgb, 1.0) * weight;
    }

    // Nearer things moving across this pixel along another direction, such as a block edge sweeping over the sky.
    if (length(longest - own.xy) > 2.0) {
        float searchCount = clamp(ceil(longestLength * 0.5), 2.0, max(Params.x * 0.5, 4.0));
        for (int i = 0; i < int(searchCount); ++i) {
            float t = clamp((float(i) + 0.5 + jitter) / searchCount, 0.0, 1.0);
            vec2 offset = longest * t;
            vec2 position = fragment + offset;
            vec3 sampled = texelFetch(VelocitySampler, ivec2(clamp(position, vec2(0.0), last)), 0).xyz;
            float foreground = foregroundOf(sampled.z, own.z);
            float sampledLength = length(sampled.xy);
            if (foreground <= 0.0 || sampledLength < 1.0) continue;
            float distance = longestLength * t;
            // Its trail runs back along its own motion, so it only covers this pixel if it points back at us.
            float miss = abs(sampled.x * offset.y - sampled.y * offset.x) / sampledLength;
            float aligned = clamp(1.0 + distance * 0.05 - miss, 0.0, 1.0);
            float weight = foreground * aligned * clamp(sampledLength - distance, 0.0, 1.0) / sampledLength * (1.2 - t);
            total += vec4(textureLod(SceneSampler, position / Screen.xy, 0.0).rgb, 1.0) * weight;
        }
    }

    total += vec4(center.rgb, 1.0) * (1.2 / (ownReach * count));
    fragColor = vec4(total.rgb / total.a, center.a);
}
