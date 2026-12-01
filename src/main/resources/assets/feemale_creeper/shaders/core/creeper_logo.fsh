#version 150

#moj_import <feemale_creeper:pink_palette.glsl>

uniform sampler2D Sampler0;
in vec2 texCoord0;
out vec4 fragColor;

void main() {
    vec4 texel = texture(Sampler0, texCoord0);
    fragColor = vec4(shiftGreenToPink(texel.rgb), texel.a);
}
