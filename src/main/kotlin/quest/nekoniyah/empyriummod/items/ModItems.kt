package quest.nekoniyah.empyriummod.items

import io.wispforest.owo.registration.reflect.ItemRegistryContainer
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.CreativeModeTab
import net.minecraft.world.item.CreativeModeTabs
import net.minecraft.world.item.Item
import quest.nekoniyah.empyriummod.items.claim.ClaimSelectorItem

object ModItems : ItemRegistryContainer {

    val itemTab: HashMap<ResourceKey<CreativeModeTab>, List<Item>> = hashMapOf()

    fun addToTab(item: Item, tab: ResourceKey<CreativeModeTab>) {
        if (itemTab[tab] == null) {
            itemTab[tab] = listOf(item)
        } else itemTab[tab] = itemTab[tab]!!.plus(item)
    }

    val CLAIM_SELECTOR = ClaimSelectorItem(Item.Properties().stacksTo(1))

    fun listenItemGroupEvents() {
        for ((tab, items) in itemTab) {
            ItemGroupEvents.modifyEntriesEvent(tab).register { e ->
                for (item in items) {
                    e.accept(item)
                }
            }
        }
    }

    fun initialize() {
        addToTab(CLAIM_SELECTOR, CreativeModeTabs.OP_BLOCKS)
        listenItemGroupEvents()
    }
}