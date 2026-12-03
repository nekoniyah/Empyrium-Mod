package quest.nekoniyah.empyriummod.items

import io.wispforest.owo.registration.reflect.ItemRegistryContainer
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents
import net.minecraft.core.Registry
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Item
import quest.nekoniyah.empyriummod.EmpyriumMod
import quest.nekoniyah.empyriummod.items.claim.ClaimSelectorItem


object ModItems : ItemRegistryContainer {

    val CLAIM_SELECTOR = ClaimSelectorItem(Item.Properties().stacksTo(1))
    val registeredItems = listOf(register(CLAIM_SELECTOR, CLAIM_SELECTOR.identifier))

    val itemTab: HashMap<ResourceKey<CreativeModeTab>, List<EmpyriumItem>> = hashMapOf()

    fun addToTab(item: EmpyriumItem, tab: ResourceKey<CreativeModeTab>) {
        if (itemTab[tab] == null) {
            itemTab[tab] = listOf(item)
        } else itemTab[tab] = itemTab[tab]!!.plus(item)
    }


    fun listenItemGroupEvents() {
        for ((tab, items) in itemTab) {
            ItemGroupEvents.modifyEntriesEvent(tab).register { e ->
                for (item in items) {
                    e.accept(item)
                }
            }
        }
    }

    fun initializeTabs() {
//
//        for (regItem in registeredItems) {
//
//        }

        addToTab(CLAIM_SELECTOR, CreativeModeTabs.OP_BLOCKS)
        listenItemGroupEvents()
    }


    fun register(item: Item, id: String): Item {
        // Create the identifier for the item.
        val itemID = EmpyriumMod.id(id)

        // Register the item.
        val registeredItem: Item = Registry.register<Item, Item>(BuiltInRegistries.ITEM, itemID, item)

        // Return the registered item!
        return registeredItem
    }


}