#version 330

uniform sampler2D LabelSampler;
uniform sampler2D HorizontalSampler;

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
    int centerStyleId = sampleStyleId(texCoord);
    int outerRadius = int(ceil(Globals.z));
    int outerStyleId = 0;
    float outerCoverage = 0.0;

    if (centerStyleId == 0) {
        for (int y = -outerRadius; y <= outerRadius; ++y) {
            vec4 horizontal = texture(HorizontalSampler, texCoord + vec2(0.0, float(y) * texelSize.y));
            int candidateStyleId = int(floor(horizontal.r * 255.0 + 0.5));
            if (candidateStyleId == 0) continue;

            float horizontalReach = horizontal.g * (Globals.z + 1.0);
            float remainingReach = horizontalReach - abs(float(y));
            vec4 parameters = StyleParameters[candidateStyleId];
            float coverage;
            if (parameters.x < 0.5) {
                coverage = clamp(remainingReach, 0.0, 1.0);
            } else {
                float normalizedReach = clamp(remainingReach / (parameters.y + 1.0), 0.0, 1.0);
                coverage = clamp(pow(normalizedReach, parameters.w) * parameters.z, 0.0, 1.0);
            }
            if (coverage > outerCoverage || coverage == outerCoverage && candidateStyleId < outerStyleId) {
                outerStyleId = candidateStyleId;
                outerCoverage = coverage;
            }
        }
    }

    float innerCoverage = 0.0;
    if (centerStyleId != 0 && StyleParameters[centerStyleId].x < 0.5) {
        float innerThickness = StyleParameters[centerStyleId].z;
        int innerRadius = int(ceil(innerThickness));
        float backgroundDistance = 255.0;
        for (int y = -innerRadius; y <= innerRadius; ++y) {
            vec4 horizontal = texture(HorizontalSampler, texCoord + vec2(0.0, float(y) * texelSize.y));
            float horizontalDistance = floor(horizontal.b * 255.0 + 0.5);
            backgroundDistance = min(backgroundDistance, abs(float(y)) + horizontalDistance);
        }
        if (backgroundDistance < 255.0) {
            innerCoverage = clamp(innerThickness + 1.0 - backgroundDistance, 0.0, 1.0);
        }
    }

    int resultStyleId = centerStyleId != 0 ? centerStyleId : outerStyleId;
    float coverage = centerStyleId != 0 ? innerCoverage : outerCoverage;
    vec4 color = StyleColors[resultStyleId];
    fragColor = vec4(color.rgb, color.a * coverage);
}
