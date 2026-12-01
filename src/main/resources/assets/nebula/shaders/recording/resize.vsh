#version 330

out vec2 texCoord;

void main() {
    vec2 corner = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
    gl_Position = vec4(corner * 2.0 - 1.0, 0.0, 1.0);
    // Both Minecraft backends store render textures bottom-up; Cinewire consumes top-down RGBA.
    texCoord = vec2(corner.x, 1.0 - corner.y);
}
