#version 330

#moj_import <nebula:custom_sky_params.glsl>
#moj_import <nebula:noise.glsl>

out vec3 viewRay;
#if PRESET == 22
flat out vec4 bolt;
#endif

void main() {
    vec2 uv = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
    vec2 ndc = uv * 2.0 - 1.0;
    gl_Position = vec4(ndc, 0.0, 1.0);

    vec4 point = InvViewProj * vec4(ndc, 0.0, 1.0);
    vec4 depth = InvViewProj[2];
    viewRay = (depth.xyz * point.w - point.xyz * depth.w) * Moon.w;

#if PRESET == 22
    float period = 7.0;
    float index = floor(REAL_TIME / period);
    float phaseIn = REAL_TIME / period - index;
    float pulse = exp(-pow((phaseIn - 0.1) * 25.0, 2.0)) + exp(-pow((phaseIn - 0.16) * 30.0, 2.0)) * 0.6;
    bolt = vec4(normalize(hash33(vec3(index, 3.0, 4.0)) - 0.5 + vec3(0.0, 0.6, 0.0)), pulse);
#endif
}
