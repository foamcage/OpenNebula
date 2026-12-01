#version 330

// One pass of a Gaussian blur over an offscreen target (Sampler0), drawn as a Compose primitive
// covering the pass's output. See zip.nebula.client.renderer.compose.gpu.GpuBlur.
//
// Color: mode (0 Gaussian, 1 shrink), edge mode (0: edge pixels repeat, 1: transparent outside the
//        source, 2: edge pixels repeat and the source's alpha reads as 1), source width and height
//        in pixels.
// GeomA: source position = output pixel center * xy + zw, in source pixels.
// GeomB: step direction in source pixels (xy), sigma (the shrink factor when shrinking), tap radius.

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};

uniform sampler2D Sampler0;

in vec4 vPosition;
flat in ivec4 vHeader;
flat in vec4 vColor;
flat in vec4 vGeomA;
flat in vec4 vGeomB;
flat in vec4 vRect;
flat in vec4 vExtra;
flat in vec4 vClipRect;
flat in vec4 vClipRRect;
flat in vec4 vClipRadiiX;
flat in vec4 vClipRadiiY;
flat in vec4 vClipMask;

out vec4 fragColor;

// Samples the source at a position in source pixels. Offscreen content is GL oriented, its top row
// is the texture's top row (v = 1).
vec4 source(vec2 position) {
    vec2 size = vColor.zw;
    if (vColor.y > 0.5 && vColor.y < 1.5) {
        if (position.x < 0.0 || position.y < 0.0 || position.x > size.x || position.y > size.y) {
            return vec4(0.0);
        }
    } else {
        position = clamp(position, vec2(0.5), size - 0.5);
    }
    vec2 textureSize = vec2(textureSize(Sampler0, 0));
    vec4 sampled = texture(Sampler0, vec2(position.x / textureSize.x, 1.0 - position.y / textureSize.y));
    if (vColor.y > 1.5) sampled.a = 1.0;
    return sampled;
}

void main() {
    vec2 center = vPosition.zw * vGeomA.xy + vGeomA.zw;
    if (vColor.x > 0.5) {
        // Shrinking by a power of two: each bilinear tap between four source pixels averages them,
        // so (factor / 2)^2 taps average the whole block.
        float factor = vGeomB.z;
        int taps = max(int(factor * 0.5), 1);
        vec4 sum = vec4(0.0);
        for (int i = 0; i < taps; i++) {
            for (int j = 0; j < taps; j++) {
                sum += source(center + vec2(2.0 * float(i), 2.0 * float(j)) + (1.0 - factor * 0.5));
            }
        }
        fragColor = sum / float(taps * taps);
        return;
    }
    float sigma = vGeomB.z;
    int radius = int(vGeomB.w);
    vec2 direction = vGeomB.xy;
    vec4 sum = source(center);
    float total = 1.0;
    for (int i = 1; i <= radius; i++) {
        float weight = exp(-float(i * i) / (2.0 * sigma * sigma));
        sum += (source(center + direction * float(i)) + source(center - direction * float(i))) * weight;
        total += 2.0 * weight;
    }
    fragColor = sum / total;
}
