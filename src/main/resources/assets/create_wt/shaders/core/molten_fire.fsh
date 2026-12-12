#version 150

// Fire overlay for this mod's molten metals: keeps the flame shape from the sprite's
// transparency and recolours it using only the flame's brightness, so the metal colour
// is not muddied by the orange of the vanilla fire texture.

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    vec4 tex = texture(Sampler0, texCoord0);
    if (tex.a < 0.01) {
        discard;
    }
    float brightness = clamp(dot(tex.rgb, vec3(0.299, 0.587, 0.114)) * 1.25, 0.0, 1.0);
    vec4 colour = vertexColor * ColorModulator;
    fragColor = vec4(colour.rgb * brightness, tex.a * colour.a);
}
