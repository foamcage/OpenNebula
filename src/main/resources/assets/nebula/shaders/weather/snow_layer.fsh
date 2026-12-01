#version 330

#moj_import <minecraft:fog.glsl>
#moj_import <nebula:weather.glsl>

in vec3 relative;
in vec3 world;
in vec3 normal;
in vec3 light;
in float thickness;
in float sphericalDistance;
in float cylindricalDistance;

out vec4 fragColor;

void main() {
    if (thickness < 0.01 + hash12(floor(world.xz * 16.0)) * 0.008) discard;
    vec3 n = normalize(normal);
    float shade = n.x * n.x * 0.6 + n.z * n.z * 0.8 + n.y * n.y * (n.y > 0.0 ? 1.0 : 0.5);
    float grain = 0.95 + 0.05 * valueNoise2(world.xz * 10.0 + world.y * 3.0);
    vec3 color = vec3(0.88, 0.91, 0.96) * light * shade * grain;
    color *= mix(vec3(0.92, 0.95, 1.05), vec3(1.0), shade);
    vec4 sparkle = snowSparkle(world, relative, n, length(fwidth(world)));
    color = mix(color, sparkle.rgb * max(light, vec3(0.25)), sparkle.a);
    fragColor = apply_fog(vec4(color, 1.0), sphericalDistance, cylindricalDistance, FogEnvironmentalStart, FogEnvironmentalEnd, FogRenderDistanceStart, FogRenderDistanceEnd, FogColor);
}
