#version 330

#moj_import <nebula:motion_blur.glsl>

uniform sampler2D VelocitySampler;

out vec4 fragColor;

// Longest motion across one tile, split into a horizontal (AXIS 0) and a vertical (AXIS 1) pass.
void main() {
    ivec2 cell = ivec2(gl_FragCoord.xy);
    ivec2 size = textureSize(VelocitySampler, 0);
    int tile = int(Screen.w);
#if AXIS == 0
    ivec2 start = ivec2(cell.x * tile, cell.y);
    ivec2 step = ivec2(1, 0);
    int count = min(tile, size.x - start.x);
#else
    ivec2 start = ivec2(cell.x, cell.y * tile);
    ivec2 step = ivec2(0, 1);
    int count = min(tile, size.y - start.y);
#endif

    vec2 longest = vec2(0.0);
    float longestLength = 0.0;
    for (int i = 0; i < count; ++i) {
        vec2 motion = texelFetch(VelocitySampler, start + step * i, 0).xy;
        float motionLength = dot(motion, motion);
        if (motionLength > longestLength) {
            longestLength = motionLength;
            longest = motion;
        }
    }
    fragColor = vec4(longest, 0.0, 1.0);
}
