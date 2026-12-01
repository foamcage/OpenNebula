// GradientFlow by hahnzhu (https://www.shadertoy.com/view/wdyczG), noise by Inigo Quilez.
// License Creative Commons Attribution-NonCommercial-ShareAlike 3.0 Unported.
// a: light color and time in seconds, b: dark color.

mat2 flowRotation(float angle) {
    float s = sin(angle);
    float c = cos(angle);
    return mat2(c, -s, s, c);
}

vec2 flowHash(vec2 p) {
    p = vec2(dot(p, vec2(2127.1, 81.17)), dot(p, vec2(1269.5, 283.37)));
    return fract(sin(p) * 43758.5453);
}

float flowNoise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    float n = mix(
        mix(dot(-1.0 + 2.0 * flowHash(i + vec2(0.0, 0.0)), f - vec2(0.0, 0.0)),
            dot(-1.0 + 2.0 * flowHash(i + vec2(1.0, 0.0)), f - vec2(1.0, 0.0)), u.x),
        mix(dot(-1.0 + 2.0 * flowHash(i + vec2(0.0, 1.0)), f - vec2(0.0, 1.0)),
            dot(-1.0 + 2.0 * flowHash(i + vec2(1.0, 1.0)), f - vec2(1.0, 1.0)), u.x),
        u.y);
    return 0.5 + 0.5 * n;
}

vec4 customPaint(vec2 position, vec2 size, vec4 a, vec4 b, vec4 c, vec4 d) {
    vec2 uv = position / size;
    float ratio = size.x / size.y;
    float time = a.w;

    vec2 tuv = uv - 0.5;
    float degree = flowNoise(vec2(time * 0.1, tuv.x * tuv.y));
    tuv.y *= 1.0 / ratio;
    tuv *= flowRotation(radians((degree - 0.5) * 720.0 + 180.0));
    tuv.y *= ratio;

    float frequency = 5.0;
    float amplitude = 30.0;
    float speed = time * 2.0;
    tuv.x += sin(tuv.y * frequency + speed) / amplitude;
    tuv.y += sin(tuv.x * frequency * 1.5 + speed) / (amplitude * 0.5);

    vec3 layer = mix(a.rgb, b.rgb, smoothstep(-0.3, 0.2, (tuv * flowRotation(radians(-5.0))).x));
    return vec4(layer, 1.0);
}
