#version 330

#moj_import <nebula:custom_sky_params.glsl>
#moj_import <nebula:noise.glsl>
#moj_import <nebula:custom_sky.glsl>

uniform sampler2D BackgroundSampler;

in vec3 viewRay;

out vec4 fragColor;

float starLayer(vec3 d, float scale, float density, float seed, float t) {
    vec3 p = d * scale;
    vec3 cell = floor(p);
    float h = hash13(cell + seed);
    if (h > density) return 0.0;
    vec3 position = 0.3 + 0.4 * hash33(cell + seed + 7.1);
    vec3 offset = p - cell - position;
    float brightness = hash13(cell + seed + 3.7);
    float radius = PIXEL_ANGLE * (0.55 + 1.1 * brightness * brightness);
    float twinkle = 0.75 + 0.25 * sin(t * (1.0 + 3.0 * h) + brightness * 50.0);
    return exp(-dot(offset, offset) / (scale * scale * radius * radius)) * (0.2 + 0.9 * brightness * brightness * brightness) * twinkle;
}

float stars(vec3 c, float t) {
    return starLayer(c, 70.0, STARS * 0.14, 0.0, t)
        + starLayer(c, 42.0, STARS * 0.07, 17.0, t) * 1.4
        + starLayer(c, 105.0, STARS * 0.2, 31.0, t) * 0.55;
}

#if PRESET == 3
vec3 comet(vec3 c, float t, float tailLength) {
    vec3 head = normalize(vec3(-0.45, -0.8, 0.3));
    float maxLength = 0.25 + tailLength * 0.5;
    if (dot(c, head) < cos(maxLength * 1.1 + 0.05)) return vec3(0.0);
    vec3 tangent = normalize(cross(head, vec3(0.0, 0.0, 1.0)));
    vec3 axis = normalize(tangent * 0.8 + head * 0.6);
    vec3 side = normalize(cross(axis, head));
    vec3 light = vec3(0.0);
    for (int k = 1; k <= 40; ++k) {
        float u = float(k) / 40.0;
        float a = maxLength * u * u;
        float da = maxLength * 2.0 * u / 40.0;
        vec3 ion = head + axis * a;
        vec3 ionOffset = ion - c * dot(ion, c);
        float ionWidth = 0.0025 + a * 0.035;
        float ionFactor = dot(ionOffset, ionOffset) / (ionWidth * ionWidth);
        if (ionFactor < 12.0) {
            float streak = 0.45 + 0.55 * valueNoise2(vec2(a * 14.0 - t * 0.5, dot(ionOffset, side) / ionWidth * 1.7));
            light += ACCENT_B * exp(-ionFactor - a / maxLength * 2.2) * streak * da / ionWidth * 0.05;
        }
        vec3 dust = head + axis * a * 0.9 + side * a * a * 1.4;
        vec3 dustOffset = dust - c * dot(dust, c);
        float dustWidth = 0.004 + a * 0.11;
        float dustFactor = dot(dustOffset, dustOffset) / (dustWidth * dustWidth);
        if (dustFactor < 12.0) {
            float bands = 0.65 + 0.35 * sin(a * 55.0 - t * 0.2 + dot(dustOffset, axis) * 160.0);
            light += ACCENT_A * exp(-dustFactor - a / maxLength * 1.6) * bands * da / dustWidth * 0.045;
        }
    }
    vec3 headOffset = head - c * dot(head, c);
    float headDistance = dot(headOffset, headOffset);
    if (headDistance < 0.004) {
        vec3 tailOnSky = normalize(axis - head * dot(axis, head));
        float hood = 0.6 + 0.4 * dot(normalize(headOffset + 1e-6), -tailOnSky);
        light += mix(ACCENT_A, vec3(1.0), 0.55) * (exp(-headDistance / 4e-6) * 1.1 + exp(-headDistance / 6e-5) * 0.35 * hood + exp(-headDistance / 6e-4) * 0.07);
    }
    return light;
}
#endif

#if PRESET < 10
vec3 liveDetails(vec3 dir, vec3 color, float starVisibility) {
    float t = TIME;
    float night = 1.0 - DAY;
    float dark = night * night;
    float above = smoothstep(-0.02, 0.12, dir.y);
    vec3 c = celestial(dir);
    float visibleStars = dark * starVisibility;
    if (visibleStars > 0.0) {
        color += vec3(0.92, 0.94, 1.0) * stars(c, t) * visibleStars;
#if PRESET == 1
        vec3 normal = normalize(vec3(0.25, 0.45, 0.86));
        float h = dot(c, normal);
        color += vec3(0.92, 0.94, 1.0) * starLayer(c, 90.0, exp(-h * h / 0.03) * 0.5 * STARS, 51.0, t) * 0.6 * visibleStars;
#endif
    }
#if PRESET == 3
    color += comet(c, t, EFFECT) * FEATURE * 2.2 * (0.1 + 0.9 * dark) * above * (1.0 - RAIN);
#endif

    if (SUN_MOON_MODE > 0.5 && SUN_MOON_MODE < 1.5 && above > 0.0) {
        float sunDot = dot(dir, SUN_DIR);
        float disc = smoothstep(cos(0.034), cos(0.03), sunDot);
        vec3 sunColor = mix(vec3(1.0, 0.96, 0.88), DUSK * 1.3 + 0.2, TWILIGHT * 0.6);
        float sunlight = disc * 1.2 + pow(max(sunDot, 0.0), 400.0) * 0.45 + pow(max(sunDot, 0.0), 10.0) * 0.12 * (0.4 + 0.6 * TWILIGHT);
        color += sunColor * sunlight * above * (1.0 - RAIN * 0.8);
        float moonDot = dot(dir, MOON_DIR);
        float moonDisc = smoothstep(cos(0.028), cos(0.025), moonDot);
        if (moonDisc > 0.0) {
            float craters = 0.78 + 0.22 * valueNoise3(dir * 260.0);
            color = mix(color, vec3(0.84, 0.86, 0.92) * craters, moonDisc * (0.35 + 0.6 * night) * above * (1.0 - RAIN * 0.8));
        }
        color += vec3(0.6, 0.65, 0.8) * pow(max(moonDot, 0.0), 600.0) * 0.25 * night * above * (1.0 - RAIN);
    }
    return color;
}
#elif PRESET < 20
#if PRESET == 12
vec2 voronoiEdge(vec3 p, out vec3 cellId) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    float f1 = 8.0;
    float f2 = 8.0;
    cellId = i;
    for (int z = -1; z <= 1; ++z) {
        for (int y = -1; y <= 1; ++y) {
            for (int x = -1; x <= 1; ++x) {
                vec3 g = vec3(x, y, z);
                vec3 r = g + hash33(i + g) - f;
                float d = dot(r, r);
                if (d < f1) {
                    f2 = f1;
                    f1 = d;
                    cellId = i + g;
                } else if (d < f2) {
                    f2 = d;
                }
            }
        }
    }
    return vec2(sqrt(f1), sqrt(f2));
}
#endif

vec3 liveDetails(vec3 dir, vec3 color, float cached) {
    float t = TIME;
    vec3 slow = slowTurn(dir);
#if PRESET == 12
    float starVisibility = smoothstep(-0.06, 0.1, dir.y);
#else
    float starVisibility = cached;
#endif
    if (starVisibility > 0.0) color += vec3(0.9, 0.9, 1.0) * stars(slow, t) * starVisibility * 0.8;
#if PRESET == 12
    if (cached > 0.0) {
        vec3 cellId;
        float scale = 3.2;
        vec2 v = voronoiEdge(slow * scale, cellId);
        float edge = v.y - v.x;
        float width = PIXEL_ANGLE * scale * (1.2 + EFFECT * 2.5);
        float crack = (exp(-edge / width) + exp(-edge / (width * 9.0)) * 0.35) * cached;
        float pulse = 0.75 + 0.25 * sin(t * 1.3 + hash13(cellId) * 20.0);
        color += mix(ACCENT_A, vec3(1.0), 0.25) * crack * pulse * 0.8 * FEATURE;
    }
#elif PRESET == 13
    vec3 drift = normalize(dir + vec3(0.0, -t * 0.004, 0.0));
    float motes = starLayer(drift, 34.0, EFFECT * 0.25 + 0.05, 61.0, t * 2.0) * smoothstep(-0.1, 0.3, dir.y);
    color += ACCENT_A * motes * 0.9 * FEATURE;
#endif
    float flash = Flash.w * FLASH;
    if (flash > 0.0) color += DUSK * flash * (pow(max(dot(dir, Flash.xyz), 0.0), 6.0) * 0.55 + 0.05);
    return color;
}
#else
vec3 liveDetails(vec3 dir, vec3 color, float starVisibility) {
#if PRESET == 20
    float t = TIME;
    vec3 rise = normalize(dir + vec3(0.0, -t * 0.006, 0.0));
    float embers = starLayer(rise, 30.0, 0.12 + CLOUDS * 0.3, 81.0, t * 3.0) + starLayer(rise, 55.0, 0.1 + CLOUDS * 0.25, 93.0, t * 3.0) * 0.6;
    color += mix(DUSK, vec3(1.0, 0.8, 0.5), 0.4) * embers * 1.2 * smoothstep(-0.05, 0.2, dir.y);
#elif PRESET == 21
    if (starVisibility > 0.0) color += vec3(1.0, 0.85, 0.8) * stars(slowTurn(dir), TIME) * starVisibility * 0.5;
#elif PRESET == 23
    vec3 sun = normalize(vec3(-0.82, 0.48, -0.3));
    float sunward = dot(dir, sun);
    if (sunward > 0.0) {
        float t = TIME;
        float radius = 0.06 + EFFECT * 0.06;
        vec3 sx = normalize(cross(sun, vec3(0.0, 1.0, 0.0)));
        vec3 sy = cross(sx, sun);
        vec2 q = vec2(dot(dir, sx), dot(dir, sy)) / radius;
        float r = length(q);
        if (r >= 1.0 && r < 8.0) {
            float outside = r - 1.0;
            float corona = exp(-outside * 0.7) * 0.12;
            if (outside < 5.0) {
                float a = atan(q.y, q.x);
                vec2 around = vec2(cos(a), sin(a));
                float shape = fbm2(around * 2.6 + vec2(t * 0.02, 3.0), 11.7);
                float streaks = fbm2(vec2(a * 9.0, r * 1.4 - t * 0.04), 11.7);
                corona += exp(-outside * (2.4 - shape * 1.3)) * (0.55 + 0.75 * streaks);
                if (outside < 0.4) {
                    float prominence = smoothstep(0.62, 0.85, fbm2(around * 5.0 + vec2(0.0, t * 0.03), 11.7)) * exp(-outside / 0.05);
                    color += mix(DUSK, vec3(1.0, 0.5, 0.35), 0.5) * prominence * 0.9 * FEATURE;
                }
            }
            color += mix(DUSK, ACCENT_A, exp(-outside * 5.0)) * corona * 0.55 * FEATURE;
        }
        float ring = (r - 1.015) / 0.018;
        if (abs(ring) < 5.0) color += ACCENT_A * exp(-ring * ring) * 0.85 * FEATURE;
        if (r < 1.0) color = mix(color, NIGHT_ZENITH * 0.5, 1.0 - smoothstep(0.99, 1.0, r));
        vec2 bead = q - vec2(0.7, 0.72);
        float beadDistance = dot(bead, bead);
        if (beadDistance < 0.25) color += vec3(1.0, 0.9, 0.8) * (exp(-beadDistance * 400.0) * 1.1 + exp(-beadDistance * 40.0) * 0.18) * FEATURE;
    }
#endif
    return color;
}
#endif

void main() {
    vec3 dir = normalize(viewRay);
    vec4 background = texture(BackgroundSampler, octEncode(dir));
    vec3 color = grade(liveDetails(dir, background.rgb, background.a));
    color += (hash12(gl_FragCoord.xy) - 0.5) / 255.0;
    fragColor = vec4(max(color, vec3(0.0)), 1.0);
}
