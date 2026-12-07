package quest.nekoniyah.empyriummod.economy

import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.network.chat.Component
import quest.nekoniyah.empyriummod.commands.EmpyriumCommand
import quest.nekoniyah.empyriummod.database.economy.DailyRewardTable
import quest.nekoniyah.empyriummod.economy.currency.CurrencyRegistry

class DailyCommand : EmpyriumCommand(identifier = "daily") {

    override fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        val thisPlayer = ctx.source.player ?: return 0
        val howMuch = 100

        val ok = DailyRewardTable.rewardPlayer(thisPlayer.stringUUID, howMuch)

        if (ok) {
            thisPlayer.sendSystemMessage(Component.literal("Claimed $howMuch ${CurrencyRegistry.first().name} for your daily reward."))
            return 1
        } else {
            thisPlayer.sendSystemMessage(Component.literal("Wait tomorrow for your daily reward."))
            return 0
        }
    }
}