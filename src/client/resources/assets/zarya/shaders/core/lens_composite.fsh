#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler2;
uniform float Strength;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec3 here = texture(Sampler0, texCoord).rgb;
    vec4 traced = texture(Sampler2, texCoord);
    vec3 bent = traced.a >= 0.999 ? traced.rgb : (traced.a > 0.0 ? mix(here, traced.rgb / traced.a, traced.a) : here);
    fragColor = vec4(mix(here, bent, Strength), 1.0);
}
