package quest.nekoniyah.empyriummod.backup

import com.mojang.brigadier.context.CommandContext
import net.minecraft.commands.CommandSourceStack
import quest.nekoniyah.empyriummod.commands.EmpyriumCommand
import quest.nekoniyah.empyriummod.commands.SubcommandHolder

class BackupCommand : EmpyriumCommand(identifier = "backup") {
    override val subcommands: List<SubcommandHolder> = listOf()

    object WandSubcommand : SubcommandHolder("wand") {
        override fun execute(ctx: CommandContext<CommandSourceStack>): Int {
        }
    }
}