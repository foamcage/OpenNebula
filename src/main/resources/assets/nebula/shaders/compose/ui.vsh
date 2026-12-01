#version 330

// Compose primitive shader. Every primitive is a quad whose parameters live in the frame's
// primitive data texture (Sampler1). See zip.nebula.client.renderer.compose.gpu.PrimitiveData.

layout(std140) uniform DynamicTransforms {
    mat4 ModelViewMat;
    vec4 ColorModulator;
    vec3 ModelOffset;
    mat4 TextureMat;
};
layout(std140) uniform Projection {
    mat4 ProjMat;
};

uniform sampler2D Sampler1;

in vec3 Position;
in vec2 UV0;
in ivec2 UV1;

out vec4 vPosition;
flat out ivec4 vHeader;
flat out vec4 vColor;
flat out vec4 vGeomA;
flat out vec4 vGeomB;
flat out vec4 vRect;
flat out vec4 vExtra;
flat out vec4 vClipRect;
flat out vec4 vClipRRect;
flat out vec4 vClipRadiiX;
flat out vec4 vClipRadiiY;
flat out vec4 vClipMask;

const int DATA_WIDTH = 1024;

vec4 fetchData(int address) {
    return texelFetch(Sampler1, ivec2(address % DATA_WIDTH, address / DATA_WIDTH), 0);
}

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

    int address = UV1.x + UV1.y * 32768;
    // The record refers to its clip, paint and filter records relative to itself (0 for none), so
    // a block of records can move as a whole. Resolved to addresses here.
    ivec4 header = ivec4(fetchData(address));
    vHeader = ivec4(header.x, header.y, address + header.z, header.w != 0 ? address + header.w : -1);
    vColor = fetchData(address + 1);
    vGeomA = fetchData(address + 2);
    vGeomB = fetchData(address + 3);
    vRect = fetchData(address + 4);
    vExtra = fetchData(address + 5);
    vExtra.y = vExtra.y != 0.0 ? float(address) + vExtra.y : -1.0;

    // Device pixels of this vertex, for clips. Extra.x is target pixels per vertex unit.
    vPosition = vec4(UV0, Position.xy * vExtra.x);

    int clipAddress = vHeader.z;
    if (clipAddress >= 0) {
        vClipRect = fetchData(clipAddress);
        vClipRRect = fetchData(clipAddress + 1);
        vClipRadiiX = fetchData(clipAddress + 2);
        vClipRadiiY = fetchData(clipAddress + 3);
        vClipMask = fetchData(clipAddress + 4);
    } else {
        vClipRect = vec4(-1.0e9, -1.0e9, 1.0e9, 1.0e9);
        vClipRRect = vec4(0.0);
        vClipRadiiX = vec4(0.0);
        vClipRadiiY = vec4(0.0);
        vClipMask = vec4(0.0);
    }
}
