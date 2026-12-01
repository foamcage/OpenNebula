#version 330

uniform sampler2D DepthTestedLabelSampler;
uniform sampler2D DepthTestedDepthSampler;
uniform sampler2D ThroughWallsLabelSampler;
uniform sampler2D ThroughWallsDepthSampler;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    float depthTestedId = texture(DepthTestedLabelSampler, texCoord).r;
    float throughWallsId = texture(ThroughWallsLabelSampler, texCoord).r;
    float resultId = depthTestedId;

    if (throughWallsId > 0.0) {
        if (depthTestedId == 0.0) {
            resultId = throughWallsId;
        } else {
            float depthTestedDepth = texture(DepthTestedDepthSampler, texCoord).r;
            float throughWallsDepth = texture(ThroughWallsDepthSampler, texCoord).r;
            if (throughWallsDepth > depthTestedDepth) {
                resultId = throughWallsId;
            }
        }
    }

    fragColor = vec4(resultId, 0.0, 0.0, 1.0);
}
