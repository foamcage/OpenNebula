#version 330

uniform sampler2D LabelSampler;

layout(std140) uniform OutlineStyles {
    vec4 Globals;
    vec4 StyleColors[256];
    vec4 StyleParameters[256];
};

in vec2 texCoord;

out vec4 fragColor;

int sampleStyleId(vec2 uv) {
    return int(floor(texture(LabelSampler, uv).r * 255.0 + 0.5));
}

void main() {
    vec2 texelSize = Globals.xy;
    int radius = int(ceil(max(Globals.z, Globals.w)));
    int outerStyleId = 0;
    float outerReach = 0.0;
    float backgroundDistance = 255.0;

    for (int x = -radius; x <= radius; ++x) {
        float distance = abs(float(x));
        int styleId = sampleStyleId(texCoord + vec2(float(x) * texelSize.x, 0.0));
        if (styleId == 0) {
            backgroundDistance = min(backgroundDistance, distance);
            continue;
        }

        float outwardRadius = StyleParameters[styleId].y;
        float reach = outwardRadius > 0.0
            ? max(outwardRadius + 1.0 - distance, 0.0)
            : 0.0;
        if (reach > outerReach || reach == outerReach && styleId < outerStyleId) {
            outerStyleId = styleId;
            outerReach = reach;
        }
    }

    fragColor = vec4(
        float(outerStyleId) / 255.0,
        outerReach / (Globals.z + 1.0),
        backgroundDistance / 255.0,
        1.0
    );
}
