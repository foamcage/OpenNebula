#version 330

#moj_import <nebula:motion_blur.glsl>

uniform sampler2D DepthSampler;

out vec4 fragColor;

vec2 toPixels(vec4 clip) {
    return (clip.xy / clip.w * 0.5 + 0.5) * Screen.xy;
}

// Screen motion of what this pixel shows over the exposure, in pixels (now minus then), plus its distance.
void main() {
    ivec2 pixel = ivec2(gl_FragCoord.xy);
    float depth = texelFetch(DepthSampler, pixel, 0).r;
    vec2 ndc = gl_FragCoord.xy / Screen.xy * 2.0 - 1.0;

    vec4 world;
    float distance;
    if (depth == 0.0) {
        // Sky: only the direction matters, so camera movement doesn't move it.
        vec4 point = InvViewProj * vec4(ndc, Screen.z > 0.5 ? 0.5 : 0.0, 1.0);
        world = vec4(point.xyz / point.w, 0.0);
        distance = SKY_DISTANCE;
    } else {
        vec4 point = InvViewProj * vec4(ndc, Screen.z > 0.5 ? depth : depth * 2.0 - 1.0, 1.0);
        world = vec4(point.xyz / point.w, 1.0);
        distance = min(length(world.xyz), SKY_DISTANCE);
    }

    vec4 now = CurrentViewProj * world;
    vec4 then = PastViewProj * (world + vec4(CameraDelta.xyz * world.w, 0.0));
    vec2 motion = vec2(0.0);
    if (now.w > 1e-5 && then.w > 1e-5) {
        motion = toPixels(now) - toPixels(then);
        float size = length(motion);
        float deadZone = Params.y;
        motion *= smoothstep(deadZone, deadZone * 2.0, size) * min(1.0, CameraDelta.w / max(size, 1e-4));
    }
    fragColor = vec4(motion, distance, 1.0);
}
