package quest.nekoniyah.empyriummod.items

import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.Item
import quest.nekoniyah.empyriummod.EmpyriumMod


object ModItemIds {
    fun create(name: String): ResourceKey<Item> {
        // Create the item key.
        return ResourceKey.create(Registries.ITEM, EmpyriumMod.id(name))
    }
}