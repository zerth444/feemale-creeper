#version 150

#moj_import <fog.glsl>
#moj_import <feemale_creeper:pink_palette.glsl>

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform vec4 FogColor;

in vec2 texCoord0;
in vec4 vertexColor;
in vec4 overlayColor;
in vec4 lightMapColor;
in float vertexDistance;

out vec4 fragColor;

void main() {
    vec4 texel = texture(Sampler0, texCoord0);
    if (texel.a < 0.1) {
        discard;
    }

    vec4 lit = vec4(shiftGreenToPink(texel.rgb), texel.a) * vertexColor * ColorModulator;
    lit.rgb = mix(overlayColor.rgb, lit.rgb, overlayColor.a);
    lit *= lightMapColor;
    fragColor = linear_fog(lit, vertexDistance, FogStart, FogEnd, FogColor);
}
