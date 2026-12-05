#version 150

uniform sampler2D Sampler0;
uniform vec2 TexelSize;
uniform float Radius;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec2 h = TexelSize * 0.5 * Radius;
    vec3 sum = texture(Sampler0, texCoord + vec2(-h.x * 2.0, 0.0)).rgb;
    sum += texture(Sampler0, texCoord + vec2(-h.x, h.y)).rgb * 2.0;
    sum += texture(Sampler0, texCoord + vec2(0.0, h.y * 2.0)).rgb;
    sum += texture(Sampler0, texCoord + vec2(h.x, h.y)).rgb * 2.0;
    sum += texture(Sampler0, texCoord + vec2(h.x * 2.0, 0.0)).rgb;
    sum += texture(Sampler0, texCoord + vec2(h.x, -h.y)).rgb * 2.0;
    sum += texture(Sampler0, texCoord + vec2(0.0, -h.y * 2.0)).rgb;
    sum += texture(Sampler0, texCoord + vec2(-h.x, -h.y)).rgb * 2.0;
    fragColor = vec4(sum / 12.0, 1.0);
}
