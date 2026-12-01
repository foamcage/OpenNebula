#version 330

#moj_import <nebula:custom_sky_params.glsl>
#moj_import <nebula:noise.glsl>
#moj_import <nebula:custom_sky.glsl>

uniform sampler2D CloudSampler;

in vec3 viewRay;
#if PRESET == 22
flat in vec4 bolt;
#endif

out vec4 fragColor;

void main() {
    vec3 dir = normalize(viewRay);
    vec4 clouds = texture(CloudSampler, octEncode(dir));
    vec3 color = clouds.rgb;
#if PRESET == 22
    color += ACCENT_A * bolt.w * FLASH * pow(max(dot(dir, bolt.xyz), 0.0), 8.0) * (1.0 - clouds.a) * 1.5;
#endif
    fragColor = vec4(max(grade(color), vec3(0.0)), clouds.a);
}
