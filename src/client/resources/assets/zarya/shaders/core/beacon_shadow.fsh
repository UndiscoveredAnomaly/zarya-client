#version 150

uniform sampler2D Sampler0;
uniform vec3 BlockMin;
uniform vec3 BlockMax;
uniform float AlphaTest;

in vec2 texCoord0;
in vec3 lightLocal;

out vec4 fragColor;

void main() {
    if (all(greaterThanEqual(lightLocal, BlockMin)) && all(lessThanEqual(lightLocal, BlockMax))) discard;
    if (AlphaTest > 0.5 && texture(Sampler0, texCoord0).a < 0.5) discard;
    fragColor = vec4(1.0);
}
