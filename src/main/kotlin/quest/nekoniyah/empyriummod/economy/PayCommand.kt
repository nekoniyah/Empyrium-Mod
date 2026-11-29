package quest.nekoniyah.empyriummod.economy

import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.builder.LiteralArgumentBuilder
import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.network.chat.Component
import quest.nekoniyah.empyriummod.commands.EmpyriumCommand
import quest.nekoniyah.empyriummod.database.economy.CurrencyBalanceTable
import quest.nekoniyah.empyriummod.economy.currency.CurrencyRegistry

class PayCommand : EmpyriumCommand(identifier = "pay") {
    override fun command(): LiteralArgumentBuilder<CommandSourceStack> = Commands.literal(identifier).then(
        Commands.argument(
            "player", EntityArgument.player()
        ).then(Commands.argument("amount", IntegerArgumentType.integer(0)).executes(::executePay))
    )

    fun executePay(ctx: CommandContext<CommandSourceStack>): Int {
        val amount = IntegerArgumentType.getInteger(ctx, "amount")
        val otherPlayer = EntityArgument.getPlayer(ctx, "player")
        val thisPlayer = ctx.source.player ?: return 0

        val otherBalance = CurrencyBalanceTable.getBalance(otherPlayer.stringUUID)
        val thisBalance = CurrencyBalanceTable.getBalance(thisPlayer.stringUUID)

        val currency = CurrencyRegistry.first()

        if (thisBalance <= 0) {
            thisPlayer.sendSystemMessage(Component.literal("You can't pay another player with 0 ${currency.name}."))
            return 0
        }

        if (thisBalance < amount) {
            thisPlayer.sendSystemMessage(Component.literal("The have not enough ${currency.name} to pay $otherPlayer!"))
            return 0
        }


        if (otherPlayer.stringUUID == thisPlayer.stringUUID) {
            thisPlayer.sendSystemMessage(Component.literal("You can't pay yourself!"))
            return 0
        }

        val newOtherBalance = otherBalance + amount
        val newThisBalance = thisBalance - amount


        CurrencyBalanceTable.updatePlayerBalance(thisPlayer, newThisBalance)
        CurrencyBalanceTable.updatePlayerBalance(otherPlayer, newOtherBalance)

        thisPlayer.sendSystemMessage(Component.literal("You paid $amount ${currency.name} to $otherPlayer. You have now $newThisBalance ${currency.name}."))
        otherPlayer.sendSystemMessage(Component.literal("You received $amount ${currency.name} from $thisPlayer. You have now $newOtherBalance ${currency.name}."))

        
        return 1
    }

}