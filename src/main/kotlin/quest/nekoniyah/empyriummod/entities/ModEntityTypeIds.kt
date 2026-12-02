package quest.nekoniyah.empyriummod.entities

import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.entity.EntityType
import quest.nekoniyah.empyriummod.EmpyriumMod


object ModEntityTypeIds {
    var GOBLIN: ResourceKey<EntityType<*>> = create("goblin")

    private fun create(name: String): ResourceKey<EntityType<*>> {
        return ResourceKey.create(Registries.ENTITY_TYPE, EmpyriumMod.id(name))
    }
}