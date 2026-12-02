package quest.nekoniyah.empyriummod.entities

import net.fabricmc.fabric.api.`object`.builder.v1.entity.FabricDefaultAttributeRegistry
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.MobCategory
import net.minecraft.world.entity.ai.attributes.AttributeSupplier


object ModEntityTypes {
    val GOBLIN: EntityType<GoblinEntity> = register(
        ModEntityTypeIds.GOBLIN,
        EntityType.Builder.of(::GoblinEntity, MobCategory.MONSTER),
        GoblinEntity.createThisAttributes()
    )

    private fun <T : Entity> register(
        key: ResourceKey<EntityType<*>>, builder: EntityType.Builder<T>
    ): EntityType<T> {
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key.toString()))
    }

    private fun <T : LivingEntity> register(
        key: ResourceKey<EntityType<*>>, builder: EntityType.Builder<T>, attributes: AttributeSupplier.Builder
    ): EntityType<T> {
        val type: EntityType<T> = register(key, builder)
        FabricDefaultAttributeRegistry.register(type, attributes)
        return type
    }

    fun initialize() {}
}