#version 150

uniform sampler2D Sampler0;
uniform float Time;
uniform float High;
uniform float Lid;
uniform float Grey;

in vec2 texCoord;

out vec4 fragColor;

vec3 turn(vec3 c, float a) {
    vec3 k = vec3(0.57735);
    return c * cos(a) + cross(k, c) * sin(a) + k * dot(k, c) * (1.0 - cos(a));
}

vec3 rainbow(float h) {
    return 0.5 + 0.5 * cos(6.28318 * (h + vec3(0.0, 0.33, 0.67)));
}

void main() {
    vec3 c = texture(Sampler0, texCoord).rgb;
    vec3 wash = rainbow(texCoord.x * 0.55 + texCoord.y * 0.35 + Time * 0.09);
    vec3 trip = turn(c, Time * 0.7);
    trip = mix(trip, trip * wash * 1.7 + wash * 0.07, 0.6);
    c = mix(c, trip, High);
    c = mix(c, vec3(dot(c, vec3(0.299, 0.587, 0.114))), Grey);
    float edge = min(texCoord.y, 1.0 - texCoord.y);
    c *= mix(1.0, smoothstep(Lid - 0.06, Lid + 0.06, edge), clamp(Lid * 16.0, 0.0, 1.0));
    c *= 1.0 - Lid * 0.7;
    fragColor = vec4(c, 1.0);
}
