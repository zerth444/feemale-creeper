#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;

in vec2 texCoord0;
in vec4 vertexColor;
in float vertexDistance;

out vec4 fragColor;

void main() {
    vec4 texel = texture(Sampler0, texCoord0);
    if (texel.a < 0.1) {
        discard;
    }

    vec3 pink = mix(vec3(1.0, 0.22, 0.55), vec3(1.0, 0.77, 0.89), texel.r);
    float strength = texel.b * texel.a;
    fragColor = vec4(pink * strength, texel.a) * vertexColor * ColorModulator;
    fragColor *= linear_fog_fade(vertexDistance, FogStart, FogEnd);
}
