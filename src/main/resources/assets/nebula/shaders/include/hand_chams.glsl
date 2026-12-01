layout(std140) uniform HandChams {
    vec4 Screen;
    vec4 Anchor;
    vec4 Fill;
    vec4 FillExtra;
    vec4 Outline;
    vec4 OutlineExtra;
    vec4 ColorA;
    vec4 ColorB;
    vec4 DeepColor;
    vec4 OutlineColor;
    vec4 OutlineColor2;
};

const float FIELD_FAR = 20000.0;

vec2 coarseSeed(ivec2 cell, sampler2D coarse) {
    return vec2(cell * CELL) + float(CELL) * 0.5 + texelFetch(coarse, cell, 0).rg;
}
