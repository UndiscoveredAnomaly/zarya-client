#version 150

uniform sampler2D Sampler0;
uniform float Gain;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    fragColor = vec4(texture(Sampler0, texCoord).rgb * Gain, 1.0);
}
