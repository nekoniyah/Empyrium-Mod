package quest.nekoniyah.empyriummod.items.claim

import net.minecraft.world.InteractionResult
import net.minecraft.world.item.context.UseOnContext
import quest.nekoniyah.empyriummod.EmpyriumMod
import quest.nekoniyah.empyriummod.items.EmpyriumItem

class ClaimSelectorItem(properties: Properties) : EmpyriumItem(properties, "claim_selector") {

    override fun useOn(context: UseOnContext): InteractionResult {

        val level = context.level
        if (!level.isClientSide) {
            val pos = context.clickedPos
            EmpyriumMod.LOGGER.info("Clic droit sur le bloc en $pos !")
        }

        return InteractionResult.SUCCESS


        //return super.useOn(useOnContext)
    }
}