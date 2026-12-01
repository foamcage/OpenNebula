#version 330

in vec2 local;
in vec4 tint;
#ifdef SPLASH
flat in int kind;
#endif

out vec4 fragColor;

void main() {
#if defined(RAIN)
    float across = 1.0 - local.x * local.x;
    float along = smoothstep(0.0, 0.15, local.y) * (1.0 - 0.7 * local.y) * (1.0 - smoothstep(0.85, 1.0, local.y));
    float alpha = across * across * along;
#elif defined(SNOW)
    float alpha = 1.0 - smoothstep(0.2, 1.0, length(local));
#else
    float radius = length(local);
    float alpha = kind == 2
        ? smoothstep(0.7, 0.9, radius) * (1.0 - smoothstep(0.92, 1.0, radius))
        : 1.0 - smoothstep(0.3, 1.0, radius);
#endif
    alpha *= tint.a;
    if (alpha < 0.003) discard;
    fragColor = vec4(tint.rgb, alpha);
}
