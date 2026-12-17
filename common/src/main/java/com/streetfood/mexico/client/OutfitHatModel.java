package com.streetfood.mexico.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.streetfood.mexico.MexicoOutfits;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.FaceInfo;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import org.joml.Vector3f;

public final class OutfitHatModel extends Model {
    public static final List<Hat> HATS = List.of(
        // The brim deck covers the crown and band bottoms. Each top is
        // seated entirely on a wider, opaque cuboid.
        new Hat("charro_sombrero", "charro_hat", 1.5F, Set.of("crown", "band", "top")),
        new Hat("vendor_cap", "vendor_hat", 1.5F, Set.of("top"))
    );

    // The wooden post ends at -7 in the same pivot as the armor head. Seat the
    // authored underside (-8) an extra eighth of a pixel into it to avoid coplanarity.
    private static final float STAND_DROP = 1.125F;

    private final List<Quad> quads;
    private final float playerDrop;
    private final ModelPart head = new ModelPart(List.of(), Map.of());
    private boolean young;
    private float attachmentDrop;

    private OutfitHatModel(List<Quad> quads, float playerDrop) {
        super(RenderType::armorCutoutNoCull);
        this.quads = quads;
        this.playerDrop = playerDrop;
    }

    public OutfitHatModel posedLike(LivingEntity entity, HumanoidModel<?> original) {
        head.copyFrom(original.head);
        head.visible = original.head.visible;
        young = original.young;
        attachmentDrop = entity instanceof ArmorStand ? STAND_DROP : entity instanceof Player ? playerDrop : 0.0F;
        return this;
    }

    @Override
    public void renderToBuffer(PoseStack poses, VertexConsumer buffer, int light, int overlay, int color) {
        if (!head.visible) {
            return;
        }
        poses.pushPose();
        if (young) {
            // The head pass of the native HumanoidModel for young entities.
            poses.scale(0.75F, 0.75F, 0.75F);
            poses.translate(0.0F, 1.0F, 0.0F);
        }
        head.translateAndRotate(poses);
        poses.translate(0.0F, attachmentDrop / 16.0F, 0.0F);
        PoseStack.Pose pose = poses.last();
        Vector3f normal = new Vector3f();
        Vector3f position = new Vector3f();
        for (Quad quad : quads) {
            pose.transformNormal(quad.normalX(), quad.normalY(), quad.normalZ(), normal);
            for (Vertex vertex : quad.vertices()) {
                pose.pose().transformPosition(vertex.x(), vertex.y(), vertex.z(), position);
                buffer.addVertex(position.x(), position.y(), position.z(), color, vertex.u(), vertex.v(),
                    overlay, light, normal.x(), normal.y(), normal.z());
            }
        }
        poses.popPose();
    }

    public record Hat(String item, String geometry, float playerDrop, Set<String> hiddenUndersides) {
        public ResourceLocation texture() {
            return MexicoOutfits.id("textures/models/armor/" + geometry + "_layer_1.png");
        }

        public OutfitHatModel bake() {
            String path = "/assets/streetfood_mexico/outfits/" + geometry + "_geometry.json";
            var stream = Objects.requireNonNull(OutfitHatModel.class.getResourceAsStream(path), path);
            try (var reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                JsonObject model = JsonParser.parseReader(reader).getAsJsonObject();
                JsonArray size = model.getAsJsonArray("texture_size");
                float width = component(size, 0);
                float height = component(size, 1);
                if (width <= 0.0F || height <= 0.0F) {
                    throw new IllegalArgumentException("Expected positive hat atlas dimensions");
                }
                return new OutfitHatModel(bakeQuads(model, width, height, hiddenUndersides), playerDrop);
            } catch (java.io.IOException exception) {
                throw new java.io.UncheckedIOException(path, exception);
            }
        }
    }

    private static List<Quad> bakeQuads(JsonObject model, float width, float height, Set<String> hiddenUndersides) {
        List<Quad> quads = new ArrayList<>();
        JsonArray mesh = model.getAsJsonArray("mesh_quads");
        for (var entry : model.getAsJsonArray("elements")) {
            JsonObject element = entry.getAsJsonObject();
            String name = element.get("name").getAsString();
            JsonArray from = element.getAsJsonArray("from");
            JsonArray to = element.getAsJsonArray("to");
            JsonObject faces = element.getAsJsonObject("faces");
            for (Direction face : Direction.values()) {
                JsonObject authoredFace = faces.getAsJsonObject(face.getName());
                if (authoredFace == null || (face == Direction.DOWN && hiddenUndersides.contains(name))) {
                    continue;
                }
                JsonArray uv = authoredFace.getAsJsonArray("uv");
                var mapping = new BlockFaceUV(new float[] {
                    uv.get(0).getAsFloat(), uv.get(1).getAsFloat(),
                    uv.get(2).getAsFloat(), uv.get(3).getAsFloat()
                }, authoredFace.has("rotation") ? authoredFace.get("rotation").getAsInt() : 0);
                List<Vertex> vertices = new ArrayList<>(4);
                // Reflecting model Y reverses winding. Keep every UV tied to its source corner.
                for (int i = 3; i >= 0; i--) {
                    FaceInfo.VertexInfo corner = FaceInfo.fromFacing(face).getVertexInfo(i);
                    float x = coordinate(from, to, 0, corner.xFace == FaceInfo.Constants.MAX_X);
                    float y = coordinate(from, to, 1, corner.yFace == FaceInfo.Constants.MAX_Y);
                    float z = coordinate(from, to, 2, corner.zFace == FaceInfo.Constants.MAX_Z);
                    vertices.add(vertex(x, y, z, mapping.getU(i) / width, mapping.getV(i) / height));
                }
                quads.add(new Quad(face.getStepX(), -face.getStepY(), face.getStepZ(), List.copyOf(vertices)));
            }
        }
        if (mesh != null) {
            if (!model.has("schema_version") || model.get("schema_version").getAsInt() != 2) {
                throw new IllegalArgumentException("Expected hat mesh schema version 2");
            }
            for (var entry : mesh) {
                quads.add(bakeMeshQuad(entry.getAsJsonObject(), width, height));
            }
        }
        return List.copyOf(quads);
    }

    private static Quad bakeMeshQuad(JsonObject face, float width, float height) {
        JsonArray points = face.getAsJsonArray("vertices");
        JsonArray uvs = face.getAsJsonArray("uv");
        JsonArray authoredNormal = face.getAsJsonArray("normal");
        if (points.size() != 4 || uvs.size() != 4 || authoredNormal.size() != 3) {
            throw new IllegalArgumentException("Expected a V2 hat quad with four UV corners and one normal");
        }
        Vector3f normal = new Vector3f(component(authoredNormal, 0), -component(authoredNormal, 1),
            component(authoredNormal, 2));
        if (Math.abs(normal.lengthSquared() - 1.0F) > 0.001F) {
            throw new IllegalArgumentException("Expected a unit hat mesh normal");
        }
        List<Vertex> corners = new ArrayList<>(4);
        for (int i = 0; i < 4; i++) {
            JsonArray point = points.get(i).getAsJsonArray();
            JsonArray uv = uvs.get(i).getAsJsonArray();
            if (point.size() != 3 || uv.size() != 2) {
                throw new IllegalArgumentException("Expected three position and two UV components");
            }
            float u = component(uv, 0) / width;
            float v = component(uv, 1) / height;
            if (!(u >= 0.0F && u <= 1.0F && v >= 0.0F && v <= 1.0F)) {
                throw new IllegalArgumentException("Hat mesh UV is outside the atlas");
            }
            corners.add(vertex(component(point, 0), component(point, 1), component(point, 2), u, v));
        }

        // Test the reflected geometry against the reflected authored normal.
        // Reverse whole corners so the original UV stays with its vertex.
        if (alignment(corners.get(0), corners.get(1), corners.get(2), normal) < 0.0F) {
            java.util.Collections.swap(corners, 1, 3);
        }
        if (!(alignment(corners.get(0), corners.get(1), corners.get(2), normal) > 0.999F
            && alignment(corners.get(0), corners.get(2), corners.get(3), normal) > 0.999F)) {
            throw new IllegalArgumentException("Hat mesh quad is degenerate or disagrees with its normal");
        }
        return new Quad(normal.x, normal.y, normal.z, List.copyOf(corners));
    }

    private static float alignment(Vertex origin, Vertex a, Vertex b, Vector3f normal) {
        return new Vector3f(a.x() - origin.x(), a.y() - origin.y(), a.z() - origin.z())
            .cross(b.x() - origin.x(), b.y() - origin.y(), b.z() - origin.z()).normalize().dot(normal);
    }

    private static float component(JsonArray values, int index) {
        float value = values.get(index).getAsFloat();
        if (!Float.isFinite(value)) {
            throw new IllegalArgumentException("Hat mesh component must be finite");
        }
        return value;
    }

    private static Vertex vertex(float x, float y, float z, float u, float v) {
        return new Vertex((x - 8) / 16, -y / 16, (z - 8) / 16, u, v);
    }

    private static float coordinate(JsonArray from, JsonArray to, int axis, boolean max) {
        return (max ? to : from).get(axis).getAsFloat();
    }

    private record Quad(float normalX, float normalY, float normalZ, List<Vertex> vertices) {}
    private record Vertex(float x, float y, float z, float u, float v) {}
}
