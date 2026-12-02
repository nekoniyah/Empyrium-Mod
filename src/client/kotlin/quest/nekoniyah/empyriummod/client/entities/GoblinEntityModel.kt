package quest.nekoniyah.empyriummod.client.entities

import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.VertexConsumer
import net.minecraft.client.model.EntityModel
import net.minecraft.client.model.geom.ModelLayerLocation
import net.minecraft.client.model.geom.ModelPart
import net.minecraft.client.model.geom.PartPose
import net.minecraft.client.model.geom.builders.*
import net.minecraft.world.entity.Entity
import quest.nekoniyah.empyriummod.client.EmpyriumModClient

class GoblinEntityModel<T : Entity>(root: ModelPart) : EntityModel<T>() {
    private val body: ModelPart = root.getChild("body")
    private val head: ModelPart = this.body.getChild("head")
    private val nose: ModelPart? = this.head.getChild("nose")
    private val ears: ModelPart = this.head.getChild("ears")
    private val right_ear: ModelPart = this.ears.getChild("right_ear")
    private val left_ear: ModelPart = this.ears.getChild("left_ear")
    private val left_arm: ModelPart = this.body.getChild("left_arm")
    private val right_arm: ModelPart = this.body.getChild("right_arm")
    private val loincloth: ModelPart = this.body.getChild("loincloth")
    private val right_leg: ModelPart = this.body.getChild("right_leg")
    private val left_leg: ModelPart = this.body.getChild("left_leg")

    override fun setupAnim(entity: T, f: Float, g: Float, h: Float, i: Float, j: Float) {

    }

    override fun renderToBuffer(
        poseStack: PoseStack,
        vertexConsumer: VertexConsumer,
        packedOverlay: Int,
        j: Int,
        k: Int
    ) {
        body.render(poseStack, vertexConsumer, packedOverlay, j, k)
    }

    companion object {
        // This layer location should be baked with EntityRendererProvider.Context in the entity renderer and passed into this model's constructor
        val LAYER_LOCATION: ModelLayerLocation = ModelLayerLocation(EmpyriumModClient.id("goblin"), "main")
        fun createBodyLayer(): LayerDefinition {
            val meshdefinition = MeshDefinition()
            val partdefinition: PartDefinition = meshdefinition.root

            val body: PartDefinition = partdefinition.addOrReplaceChild(
                "body",
                CubeListBuilder.create().texOffs(0, 16)
                    .addBox(-5.5f, -18.0f, -1.0f, 6.0f, 9.0f, 4.0f, CubeDeformation(0.0f)),
                PartPose.offset(2.5f, 25.0f, -1.0f)
            )

            val head: PartDefinition = body.addOrReplaceChild(
                "head",
                CubeListBuilder.create().texOffs(0, 0)
                    .addBox(-4.5f, -8.0f, -4.0f, 9.0f, 8.0f, 8.0f, CubeDeformation(0.0f)),
                PartPose.offset(-2.5f, -18.0f, 1.0f)
            )

            val nose: PartDefinition = head.addOrReplaceChild(
                "nose",
                CubeListBuilder.create().texOffs(26, 34)
                    .addBox(-4.0f, -5.0f, 5.0f, 3.0f, 2.0f, 2.0f, CubeDeformation(0.0f)),
                PartPose.offset(2.5f, 1.0f, -11.0f)
            )

            val ears: PartDefinition =
                head.addOrReplaceChild("ears", CubeListBuilder.create(), PartPose.offset(-4.0f, -4.0f, 0.0f))

            val right_ear: PartDefinition =
                ears.addOrReplaceChild("right_ear", CubeListBuilder.create(), PartPose.offset(0.0f, 0.0f, 0.0f))

            val right_ear_r1: PartDefinition = right_ear.addOrReplaceChild(
                "right_ear_r1",
                CubeListBuilder.create().texOffs(20, 26).mirror()
                    .addBox(-9.5f, -4.0f, 0.0f, 10.0f, 8.0f, 0.0f, CubeDeformation(0.0f)).mirror(false),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.054f, 0.3892f, 0.1415f)
            )

            val left_ear: PartDefinition =
                ears.addOrReplaceChild("left_ear", CubeListBuilder.create(), PartPose.offset(8.0f, 0.0f, 0.0f))

            val left_ear_r1: PartDefinition = left_ear.addOrReplaceChild(
                "left_ear_r1",
                CubeListBuilder.create().texOffs(20, 26)
                    .addBox(-0.5f, -4.0f, 0.0f, 10.0f, 8.0f, 0.0f, CubeDeformation(0.0f)),
                PartPose.offsetAndRotation(0.0f, 0.0f, 0.0f, 0.054f, -0.3892f, -0.1415f)
            )

            val left_arm: PartDefinition = body.addOrReplaceChild(
                "left_arm",
                CubeListBuilder.create().texOffs(44, 0)
                    .addBox(0.0f, -1.0f, -1.5f, 2.0f, 10.0f, 3.0f, CubeDeformation(0.25f))
                    .texOffs(34, 0).addBox(0.0f, -1.0f, -1.5f, 2.0f, 10.0f, 3.0f, CubeDeformation(0.0f)),
                PartPose.offset(0.5f, -16.75f, 1.0f)
            )

            val right_arm: PartDefinition = body.addOrReplaceChild(
                "right_arm",
                CubeListBuilder.create().texOffs(34, 0).mirror()
                    .addBox(-2.0f, -1.0f, -1.5f, 2.0f, 10.0f, 3.0f, CubeDeformation(0.0f)).mirror(false)
                    .texOffs(44, 0).mirror().addBox(-2.0f, -1.0f, -1.5f, 2.0f, 10.0f, 3.0f, CubeDeformation(0.25f))
                    .mirror(false),
                PartPose.offset(-5.5f, -16.75f, 1.0f)
            )

            val loincloth: PartDefinition = body.addOrReplaceChild(
                "loincloth",
                CubeListBuilder.create().texOffs(20, 16)
                    .addBox(-3.5f, -0.25f, -1.975f, 7.0f, 6.0f, 4.0f, CubeDeformation(0.0f)),
                PartPose.offset(-2.5f, -9.5f, 1.0f)
            )

            val right_leg: PartDefinition = body.addOrReplaceChild(
                "right_leg",
                CubeListBuilder.create().texOffs(14, 34).mirror()
                    .addBox(-1.5f, 0.0f, -1.5f, 3.0f, 8.0f, 3.0f, CubeDeformation(0.0f)).mirror(false),
                PartPose.offset(-4.0f, -9.0f, 1.0f)
            )

            val left_leg: PartDefinition = body.addOrReplaceChild(
                "left_leg",
                CubeListBuilder.create().texOffs(14, 34)
                    .addBox(-1.5f, 0.0f, -1.5f, 3.0f, 8.0f, 3.0f, CubeDeformation(0.0f)),
                PartPose.offset(-1.0f, -9.0f, 1.0f)
            )

            return LayerDefinition.create(meshdefinition, 64, 64)
        }
    }
}