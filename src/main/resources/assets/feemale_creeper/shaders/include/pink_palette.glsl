vec3 shiftGreenToPink(vec3 color) {
    if (color.g <= max(color.r, color.b)) {
        return color;
    }

    // Shift green hues into pink. Lift midtones and highlights while preserving dark details.
    float low = min(color.r, color.b);
    float chroma = color.g - low;
    float blue = low + clamp(0.49 * chroma + 0.65 * (color.b - color.r), 0.0, chroma);
    vec3 pink = vec3(color.g, low, blue);
    float lift = 0.30 * smoothstep(0.30, 0.76, color.g);
    return mix(pink, vec3(1.0, 0.70, 0.85), lift);
}
