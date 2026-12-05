#version 150

uniform sampler2D Sampler0;
uniform vec2 TexelSize;
uniform float Radius;

in vec2 texCoord;

out vec4 fragColor;

void main() {
    vec2 o = TexelSize * Radius;
    vec3 sum = texture(Sampler0, texCoord).rgb * 4.0;
    sum += texture(Sampler0, texCoord + vec2(-o.x, -o.y)).rgb;
    sum += texture(Sampler0, texCoord + vec2(o.x, -o.y)).rgb;
    sum += texture(Sampler0, texCoord + vec2(-o.x, o.y)).rgb;
    sum += texture(Sampler0, texCoord + vec2(o.x, o.y)).rgb;
    fragColor = vec4(sum / 8.0, 1.0);
}
