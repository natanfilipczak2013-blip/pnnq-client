package pl.pnnq.client;

import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;

/** Nakładka, która mnoży kolor każdego wierzchołka (do kolorowania tarczy). */
public record TintedConsumers(VertexConsumerProvider parent, float r, float g, float b) implements VertexConsumerProvider {
    @Override
    public VertexConsumer getBuffer(RenderLayer layer) {
        return new Tinted(parent.getBuffer(layer), r, g, b);
    }

    private record Tinted(VertexConsumer out, float r, float g, float b) implements VertexConsumer {
        @Override
        public VertexConsumer vertex(float x, float y, float z) {
            out.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            out.color((int) (red * r), (int) (green * g), (int) (blue * b), alpha);
            return this;
        }

        @Override
        public VertexConsumer texture(float u, float v) {
            out.texture(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlay(int u, int v) {
            out.overlay(u, v);
            return this;
        }

        @Override
        public VertexConsumer light(int u, int v) {
            out.light(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            out.normal(x, y, z);
            return this;
        }
    }
}
