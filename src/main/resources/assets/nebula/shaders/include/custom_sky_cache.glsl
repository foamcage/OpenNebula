vec4 nebulaVolume(vec3 c, float t, float warp, vec3 nearColor, vec3 farColor, vec3 coreColor) {
    vec3 w = vec3(fbm3(c * 1.6 + 3.1, 3), fbm3(c * 1.6 + 7.7, 3), fbm3(c * 1.6 + 1.3, 3)) - 0.5;
    vec3 light = normalize(vec3(0.35, 0.75, -0.4));
    vec3 sum = vec3(0.0);
    float transmit = 1.0;
    int steps = VOLUME_STEPS;
    float stepSize = 1.2 / float(steps);
    for (int i = 0; i < steps; ++i) {
        float f = (float(i) + 0.5) / float(steps);
        vec3 p = c * (1.0 + f * 1.2) * 1.7 + w * 2.4 * warp + vec3(0.0, t * 0.01, 0.0);
        float density = smoothstep(0.5, 0.8, fbm3(p, 4));
        float dust = smoothstep(0.57, 0.78, fbm3(p * 2.3 + 9.1, 3)) * (1.0 - f * 0.6);
        if (density + dust >= 0.002) {
            float lit = exp(-smoothstep(0.5, 0.8, fbm3(p + light * 0.3, 3)) * 2.6);
            vec3 emit = mix(nearColor, farColor, f) * (0.18 + 1.15 * lit) + coreColor * density * density * density * lit * 0.9;
            float a = density * stepSize * 2.3;
            sum += transmit * emit * a;
            transmit *= exp(-(a * 1.1 + dust * stepSize * 2.8));
            if (transmit < 0.004) break;
        }
    }
    return vec4(sum, transmit);
}

#if PRESET == 1 || PRESET == 3
vec4 galaxyVolume(vec3 c, float width) {
    vec3 normal = normalize(vec3(0.25, 0.45, 0.86));
    vec3 core = normalize(cross(normal, vec3(0.0, 0.0, 1.0)));
    float angle = acos(clamp(dot(c, core), -1.0, 1.0)) / 0.6;
    float bulge = exp(-angle * angle);
    float w = width * (1.0 + 1.3 * bulge);
    float h = dot(c, normal);
    float body = exp(-h * h / (w * w));
    if (body < 0.01) return vec4(0.0, 0.0, 0.0, 1.0);
    vec3 sum = vec3(0.0);
    float transmit = 1.0;
    float laneShape = exp(-h * h / (w * w * 0.1));
    int steps = VOLUME_STEPS;
    float perStep = 1.0 / float(steps);
    for (int i = 0; i < steps; ++i) {
        float f = (float(i) + 0.5) * perStep;
        vec3 p = c * (1.0 + f * 1.1);
        float clouds = fbm3(p * 4.5, 4);
        float grain = 0.6 + 0.8 * valueNoise3(p * 75.0);
        float emit = body * (0.3 + 0.95 * clouds) * grain * (0.45 + 1.3 * bulge);
        float lane = laneShape * smoothstep(0.47, 0.7, fbm3(p * 7.0 + 2.0, 4)) * (1.0 - f * 0.5);
        sum += transmit * mix(ACCENT_B, ACCENT_A, clamp(bulge * 0.9 + clouds * 0.25, 0.0, 1.0)) * emit * perStep;
        transmit *= exp(-lane * 5.6 * perStep);
    }
    return vec4(sum, transmit);
}
#endif

#ifdef CLOUD_LAYER
float henyeyGreenstein(float mu, float g) {
    float g2 = g * g;
    return (1.0 - g2) / pow(1.0 + g2 - 2.0 * g * mu, 1.5);
}

float cloudShape(vec3 p, float cover, int octaves) {
    float h = (p.y - 1.0) / 0.9;
    if (h < 0.0 || h > 1.0) return 0.0;
    float profile = smoothstep(0.0, 0.22, h) * (1.0 - smoothstep(0.4, 1.0, h));
    float base = fbm3(p * vec3(0.35, 0.7, 0.35), octaves);
    return clamp((base - (1.0 - cover * 0.62) + 0.1) * profile * 3.2, 0.0, 1.0);
}

vec4 cloudVolume(vec3 dir, float t, float jitter, vec3 lightDir, vec3 lightColor, vec3 ambientTop, vec3 ambientBottom, float cover, float thickness) {
    if (dir.y < 0.012) return vec4(0.0, 0.0, 0.0, 1.0);
    float start = 1.0 / dir.y;
    float span = min(0.9 / dir.y, 5.0);
    float dt = span / 14.0;
    vec3 wind = vec3(t * 0.03, 0.0, t * 0.012);
    float mu = dot(dir, lightDir);
    float phase = min(0.6 * henyeyGreenstein(mu, 0.6) + 0.4 * henyeyGreenstein(mu, -0.15), 2.2);
    vec3 sum = vec3(0.0);
    float transmit = 1.0;
    for (int i = 0; i < 14; ++i) {
        vec3 p = dir * (start + (float(i) + jitter) * dt) + wind;
        float density = cloudShape(p, cover, 4);
        if (density < 0.003) continue;
        float shade = cloudShape(p + lightDir * 0.13, cover, 2) + cloudShape(p + lightDir * 0.26, cover, 2) + cloudShape(p + lightDir * 0.39, cover, 2);
        float beer = exp(-shade * 0.75 * thickness);
        float powder = 1.0 - exp(-density * 5.0);
        float h = clamp((p.y - 1.0) / 0.9, 0.0, 1.0);
        vec3 scatter = lightColor * beer * powder * phase * 0.85 + mix(ambientBottom, ambientTop, h);
        float a = density * dt * 3.5 * thickness;
        float extinction = exp(-a);
        sum += transmit * scatter * (1.0 - extinction);
        transmit *= extinction;
        if (transmit < 0.02) break;
    }
    float fade = smoothstep(0.012, 0.14, dir.y);
    return vec4(sum * fade, mix(1.0, transmit, fade));
}
#endif

#if PRESET == 12
vec3 voronoiCell(vec3 p) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    float f1 = 8.0;
    vec3 cellId = i;
    for (int z = -1; z <= 1; ++z) {
        for (int y = -1; y <= 1; ++y) {
            for (int x = -1; x <= 1; ++x) {
                vec3 g = vec3(x, y, z);
                vec3 r = g + hash33(i + g) - f;
                float d = dot(r, r);
                if (d < f1) {
                    f1 = d;
                    cellId = i + g;
                }
            }
        }
    }
    return cellId;
}
#endif

#if PRESET < 10
vec4 skyBackground(vec3 dir) {
    float t = TIME;
    float e = dir.y;
    float toward = towardSun(dir);
    vec3 horizon = overworldHorizon(toward);
    if (e <= -0.02) return vec4(applyRain(mix(horizon * 0.55, horizon, smoothstep(-0.35, 0.0, e))), 0.0);

    float night = 1.0 - DAY;
    float dark = night * night;
    float ep = max(e, 0.0);
    vec3 c = celestial(dir);

    vec3 color = mix(mix(NIGHT_HORIZON, NIGHT_ZENITH, pow(ep, 0.4)), mix(DAY_HORIZON, DAY_ZENITH, pow(ep, 0.45)), DAY);
    float duskAmount = TWILIGHT * (0.3 + 0.7 * toward * toward) * 0.85;
    float duskFalloff = 1.0 - min(abs(e), 1.0);
    color = mix(color, DUSK, clamp(duskAmount * duskFalloff * duskFalloff * duskFalloff * sqrt(duskFalloff), 0.0, 1.0));

    float above = smoothstep(-0.02, 0.12, e);
    float space = (0.1 + 0.9 * dark) * above * (1.0 - RAIN);
#if PRESET == 0
    vec4 nebula = nebulaVolume(c, t, EFFECT, ACCENT_B, ACCENT_A, mix(ACCENT_A, vec3(1.0), 0.4));
    color = mix(color, color * nebula.a, 0.55 * dark) + nebula.rgb * FEATURE * 0.85 * space;
    float starVisibility = nebula.a;
#elif PRESET == 1
    vec4 galaxy = galaxyVolume(c, 0.1 + EFFECT * 0.18);
    color = mix(color, color * galaxy.a, 0.5 * dark) + galaxy.rgb * FEATURE * 1.05 * space;
    float starVisibility = galaxy.a;
#elif PRESET == 2
    vec4 nebula = nebulaVolume(c, t, 0.55, ACCENT_B, ACCENT_A, mix(ACCENT_A, vec3(1.0), 0.4));
    color += nebula.rgb * 0.45 * FEATURE * space;
    float starVisibility = nebula.a;
#else
    vec4 galaxy = galaxyVolume(c, 0.17);
    color += galaxy.rgb * 0.35 * space;
    float starVisibility = galaxy.a;
#endif

#if PRESET != 2
    if (e > 0.0 && CLOUDS * DAY > 0.0) {
        vec2 uv = dir.xz / (e + 0.12) * 0.5 + vec2(t * 0.003, 0.0);
        float wisps = smoothstep(0.55, 0.85, fbm2(vec2(uv.x * 0.7, uv.y * 1.6), 11.7)) * smoothstep(0.0, 0.15, e);
        color = mix(color, DAY_HORIZON * 1.08, wisps * CLOUDS * 0.45 * DAY);
    }
#endif
    float hazeFalloff = 1.0 - ep;
    hazeFalloff *= hazeFalloff;
    color = mix(color, horizon, hazeFalloff * hazeFalloff * hazeFalloff * hazeFalloff * hazeFalloff * HAZE);
    if (e < 0.0) color = mix(horizon * 0.55, horizon, smoothstep(-0.35, 0.0, e));
    return vec4(applyRain(color), starVisibility * above * (1.0 - RAIN));
}

#ifdef CLOUD_LAYER
vec4 skyClouds(vec3 dir, float jitter) {
    vec3 sunDir = SUN_DIR;
    vec3 moonDir = MOON_DIR;
    float sunUp = smoothstep(-0.06, 0.06, sunDir.y);
    float moonUp = smoothstep(-0.06, 0.06, moonDir.y);
    vec3 sunLight = mix(vec3(1.0, 0.97, 0.92), DUSK * 1.25, clamp(TWILIGHT * 1.1, 0.0, 0.9));
    vec3 lightDir = sunUp >= moonUp ? sunDir : moonDir;
    vec3 lightColor = (sunUp >= moonUp ? sunLight * sunUp : vec3(0.32, 0.36, 0.5) * moonUp) * (1.0 - RAIN * 0.6);
    vec3 ambientTop = mix(NIGHT_ZENITH * 1.8 + ACCENT_A * 0.22, DAY_ZENITH * 0.95, DAY);
    vec3 ambientBottom = mix(mix(NIGHT_HORIZON * 0.8, DAY_HORIZON * 0.72, DAY), DUSK * 0.75, TWILIGHT * 0.5);
    vec4 clouds = cloudVolume(dir, TIME, jitter, lightDir, lightColor, ambientTop, ambientBottom, clamp(CLOUDS + RAIN * 0.35, 0.0, 1.0), 0.5 + EFFECT);
    vec3 horizon = overworldHorizon(towardSun(dir));
    float haze = pow(1.0 - max(dir.y, 0.0), 10.0) * HAZE;
    clouds.rgb = mix(clouds.rgb, horizon * (1.0 - clouds.a), haze);
    return vec4(applyRain(clouds.rgb), clouds.a);
}
#endif
#elif PRESET < 20
vec4 skyBackground(vec3 dir) {
    float t = TIME;
    float e = dir.y;
    float ep = max(e, 0.0);
    vec3 color = mix(DAY_HORIZON, DAY_ZENITH, pow(ep, 0.5));
    if (e < 0.0) color = mix(NIGHT_ZENITH, DAY_HORIZON, smoothstep(-0.25, 0.0, e));
    vec3 slow = slowTurn(dir);
    float above = smoothstep(-0.06, 0.1, e);
#if PRESET == 10
    vec4 nebula = nebulaVolume(slow, t, EFFECT, ACCENT_B, ACCENT_A, DUSK);
    color = mix(color, color * nebula.a, 0.5) + nebula.rgb * FEATURE * 1.1 * above;
    float alpha = nebula.a * above;
#elif PRESET == 12
    color += mix(ACCENT_B, ACCENT_A, fbm3(slow * 2.0 + 1.0, 3)) * smoothstep(0.5, 0.85, fbm3(slow * 1.8, 4)) * 0.12 * FEATURE;
    float alpha = smoothstep(0.42, 0.62, fbm3(slow * 1.3 + 2.0, 3));
    if (alpha > 0.0) {
        vec3 cellId = voronoiCell(slow * 3.2);
        float shard = step(0.62, hash13(cellId + 4.0)) * alpha;
        if (shard > 0.0) {
            vec3 beyond = mix(ACCENT_B, DUSK, fbm3(slow * 5.0 + cellId, 3));
            color = mix(color, beyond * 0.45 + color * 0.4, shard * 0.55 * FEATURE);
        }
    }
#else
    vec3 sea = vec3(0.0);
    for (int i = 0; i < 4; ++i) {
        float fi = float(i);
        vec3 q = slow * (1.1 + fi * 0.55) + vec3(fi * 3.1, 0.0, fi * 1.7);
        float warp = fbm3(q * 1.4 + vec3(0.0, t * 0.015 * (fi + 1.0), 0.0), 3) * 4.0;
        float wave = 1.0 - abs(sin(q.y * (5.0 + EFFECT * 6.0) + q.x * 2.0 + warp + t * 0.08 * (fi + 1.0)));
        float wave3 = wave * wave * wave;
        float ribbon = wave3 * wave3 * wave3 * wave + wave3 * 0.15;
        float depth = 1.0 - fi / 4.0;
        sea += mix(ACCENT_B, ACCENT_A, depth) * ribbon * (0.25 + 0.75 * depth) * smoothstep(0.3, 0.7, fbm3(q * 0.9 + 5.0, 3));
    }
    color += sea * 0.3 * FEATURE * above;
    float alpha = above;
#endif
    color = mix(color, DAY_HORIZON, pow(1.0 - ep, 12.0) * HAZE * 0.6);
    return vec4(color, alpha);
}
#else
vec4 skyBackground(vec3 dir) {
    float t = TIME;
    float e = dir.y;
    float ep = max(e, 0.0);
    vec3 color = mix(DAY_HORIZON, DAY_ZENITH, pow(ep, 0.55));
    if (e < 0.0) color = mix(NIGHT_ZENITH, DAY_HORIZON, smoothstep(-0.3, 0.0, e));
    color += DUSK * pow(1.0 - min(abs(e), 1.0), 7.0) * 0.3;
    float above = smoothstep(-0.06, 0.1, e);
    float alpha = 0.0;
#if PRESET == 20
    vec4 smoke = nebulaVolume(slowTurn(dir) * 0.8, t * 2.0, EFFECT, ACCENT_B, ACCENT_A, DUSK);
    color = mix(color, color * smoke.a, 0.4) + smoke.rgb * FEATURE * 0.7 * above;
#elif PRESET == 21
    vec4 nebula = nebulaVolume(slowTurn(dir), t, EFFECT, ACCENT_B, ACCENT_A, mix(DUSK, vec3(1.0, 0.85, 0.7), 0.3));
    color = mix(color, color * nebula.a, 0.5) + nebula.rgb * FEATURE * 0.9 * above;
    alpha = nebula.a * above;
#elif PRESET == 23
    color += mix(ACCENT_B, ACCENT_A, 0.3) * smoothstep(0.5, 0.85, fbm3(slowTurn(dir) * 1.5, 4)) * 0.15 * above;
#endif
    color = mix(color, DAY_HORIZON, pow(1.0 - ep, 10.0) * HAZE * 0.7);
    return vec4(color, alpha);
}

#ifdef CLOUD_LAYER
vec4 skyClouds(vec3 dir, float jitter) {
    vec4 clouds = cloudVolume(dir, TIME * 1.5, jitter, vec3(0.0, -1.0, 0.0), DUSK * 1.05, ACCENT_B * 0.5, mix(ACCENT_B, DUSK, 0.45) * 0.8, CLOUDS, 0.5 + EFFECT);
    clouds.rgb *= FEATURE;
    float haze = pow(1.0 - max(dir.y, 0.0), 10.0) * HAZE * 0.7;
    clouds.rgb = mix(clouds.rgb, DAY_HORIZON * (1.0 - clouds.a), haze);
    return clouds;
}
#endif
#endif
