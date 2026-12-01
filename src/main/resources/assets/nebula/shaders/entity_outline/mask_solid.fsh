#version 330

flat in float styleId;

out vec4 fragColor;

void main() {
    fragColor = vec4(styleId / 255.0, 0.0, 0.0, 1.0);
}
