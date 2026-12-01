layout(std140) uniform MotionBlur {
    // width, height, 1 when clip depth is zero to one, tile size in pixels
    vec4 Screen;
    // Camera-relative clip space of the rendered frame (with bobbing) back to world offsets
    mat4 InvViewProj;
    // Camera without bobbing now, and one shutter time ago
    mat4 CurrentViewProj;
    mat4 PastViewProj;
    // xyz: camera position now minus one shutter time ago, w: longest blur in pixels
    vec4 CameraDelta;
    // x: most samples per pixel, y: dead zone in pixels
    vec4 Params;
};

const float SKY_DISTANCE = 30000.0;
