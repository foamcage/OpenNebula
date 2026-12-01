#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;
in vec2 UV0;
#ifndef FIXED_STYLE_ID
in vec4 Color;
#endif

out vec2 texCoord;
flat out float styleId;

void main() {
    vec3 position = Position;
    gl_Position = ProjMat * ModelViewMat * vec4(position, 1.0);
    texCoord = UV0;
#ifdef FIXED_STYLE_ID
    styleId = float(FIXED_STYLE_ID);
#else
    styleId = floor(Color.r * 255.0 + 0.5);
#endif
}
