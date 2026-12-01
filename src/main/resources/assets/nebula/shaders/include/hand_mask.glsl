int maskRow(sampler2D depth, ivec2 start, int width, ivec2 last) {
    int row = 0;
    for (int x = 0; x < width; ++x) {
        row |= int(texelFetch(depth, clamp(start + ivec2(x, 0), ivec2(0), last), 0).r > 0.0) << x;
    }
    return row;
}

int runs3(int row) {
    return row & (row >> 1) & (row >> 2);
}

int maskEdges(int r0, int r1, int r2, int r3, int r4) {
    int h1 = runs3(r1);
    int h2 = runs3(r2);
    int h3 = runs3(r3);
    int blocks = (runs3(r0) & h1 & h2) | (h1 & h2 & h3) | (h2 & h3 & runs3(r4));
    int solid = blocks | (blocks << 1) | (blocks << 2);
    int interior = (r2 << 1) & (r2 >> 1) & r1 & r3;
    return (solid & ~interior) >> 2;
}
