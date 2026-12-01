const mat3 ROTATION3 = mat3(0.00, 0.80, 0.60, -0.80, 0.36, -0.48, -0.60, -0.48, 0.64);

float fbm3(vec3 p, int octaves) {
    float sum = 0.0;
    float amplitude = 0.5;
    float total = 0.0;
    for (int i = 0; i < octaves; ++i) {
        sum += amplitude * valueNoise3(p);
        total += amplitude;
        p = ROTATION3 * p * 2.02 + 5.3;
        amplitude *= 0.5;
    }
    return sum / total;
}

vec2 signNotZero(vec2 v) {
    return step(vec2(0.0), v) * 2.0 - 1.0;
}

vec2 octEncode(vec3 d) {
    vec3 n = d / (abs(d.x) + abs(d.y) + abs(d.z));
    vec2 e = n.xz;
    if (n.y < 0.0) e = (1.0 - abs(e.yx)) * signNotZero(e);
    return e * 0.5 + 0.5;
}

vec3 octDecode(vec2 uv) {
    vec2 e = uv * 2.0 - 1.0;
    vec3 n = vec3(e.x, 1.0 - abs(e.x) - abs(e.y), e.y);
    if (n.y < 0.0) n.xz = (1.0 - abs(n.zx)) * signNotZero(n.xz);
    return normalize(n);
}

vec3 celestial(vec3 dir) {
    return vec3(Turn.x * dir.x + Turn.y * dir.y, -Turn.y * dir.x + Turn.x * dir.y, dir.z);
}

vec3 slowTurn(vec3 dir) {
    return vec3(dir.x * Turn.z + dir.z * Turn.w, dir.y, dir.z * Turn.z - dir.x * Turn.w);
}

vec3 overworldHorizon(float toward) {
    float duskSide = 0.3 + 0.7 * toward * toward;
    return mix(mix(NIGHT_HORIZON, DAY_HORIZON, DAY), DUSK, clamp(TWILIGHT * duskSide * 0.85, 0.0, 1.0));
}

float towardSun(vec3 dir) {
    return 0.5 + 0.5 * normalize(dir.xz + vec2(1e-5, 0.0)).x * SUN_SIDE;
}

vec3 applyRain(vec3 color) {
    color = mix(color, vec3(luminance(color)) * 0.85, RAIN * 0.65);
    return color * (1.0 - RAIN * 0.35);
}

vec3 grade(vec3 color) {
    color *= BRIGHTNESS;
    return mix(vec3(luminance(color)), color, SATURATION);
}
