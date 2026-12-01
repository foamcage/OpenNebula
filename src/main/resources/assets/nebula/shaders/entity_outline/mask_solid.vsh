#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;
#ifndef FIXED_STYLE_ID
in vec4 Color;
#endif

flat out float styleId;

void main() {
    vec3 position = Position;
    gl_Position = ProjMat * ModelViewMat * vec4(position, 1.0);
#ifdef FIXED_STYLE_ID
    styleId = float(FIXED_STYLE_ID);
#else
    styleId = floor(Color.r * 255.0 + 0.5);
#endif
}
