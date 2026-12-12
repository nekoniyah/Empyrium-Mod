package quest.nekoniyah.empyriummod

import io.wispforest.owo.network.OwoNetChannel
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.server.MinecraftServer
import net.minecraft.world.item.Rarity
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import quest.nekoniyah.empyriummod.commands.EmpyriumCommand
import quest.nekoniyah.empyriummod.config.RecipeCodexConfig
import quest.nekoniyah.empyriummod.config.RecipeCodexEntry
import quest.nekoniyah.empyriummod.database.EmpyriumDatabase
import quest.nekoniyah.empyriummod.database.PlayerCraftsTable
import quest.nekoniyah.empyriummod.database.economy.CurrencyBalanceTable
import quest.nekoniyah.empyriummod.difficulty.DifficultyAttachments
import quest.nekoniyah.empyriummod.difficulty.EmpyriumDifficulty
import quest.nekoniyah.empyriummod.economy.AdminShopServer
import quest.nekoniyah.empyriummod.economy.BalanceCommand
import quest.nekoniyah.empyriummod.economy.DailyCommand
import quest.nekoniyah.empyriummod.economy.PayCommand
import quest.nekoniyah.empyriummod.economy.currency.Currency
import quest.nekoniyah.empyriummod.economy.currency.EstherCurrency
import quest.nekoniyah.empyriummod.economy.shop.AdminShopCommand
import quest.nekoniyah.empyriummod.economy.shop.EditAdminShopCommand
import quest.nekoniyah.empyriummod.economy.shop.PlayerShopEvents
import quest.nekoniyah.empyriummod.economy.shop.ShopCommand
import quest.nekoniyah.empyriummod.factions.utils.EmpyriumFactions
import quest.nekoniyah.empyriummod.factions.utils.FactionAttachments
import quest.nekoniyah.empyriummod.factions.utils.PlayerFactionCommand
import quest.nekoniyah.empyriummod.items.ModItems
import quest.nekoniyah.empyriummod.network.packets.OpenScreenPacket
import quest.nekoniyah.empyriummod.network.packets.PlayerShopResponsePacket
import quest.nekoniyah.empyriummod.network.packets.RecipeCodexResponsePacket


object EmpyriumMod : ModInitializer {
    const val MOD_ID: String = "empyrium-mod"

    @JvmField
    val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)

    val difficulty = EmpyriumDifficulty(DifficultyAttachments())
    val factions = EmpyriumFactions(FactionAttachments())
    lateinit var currencies: List<Currency>

    var server: MinecraftServer? = null

    lateinit var NET_CHANNEL: OwoNetChannel

    override fun onInitialize() {
        NET_CHANNEL = OwoNetChannel.create(id("main"))

        NET_CHANNEL.registerClientboundDeferred(OpenScreenPacket::class.java)
        NET_CHANNEL.registerClientboundDeferred(PlayerShopResponsePacket::class.java)
        NET_CHANNEL.registerClientboundDeferred(RecipeCodexResponsePacket::class.java)

        currencies = listOf(EstherCurrency())

        ModItems.initializeTabs()

        factions.register()

        RecipeCodexConfig.init()

        ServerLifecycleEvents.SERVER_STARTED.register { srv ->
            server = srv

            val dbDir = srv.serverDirectory.resolve("data").resolve(MOD_ID)
            EmpyriumDatabase.init(dbDir)

            if (!RecipeCodexConfig.checkEmptiness()) return@register

            val allRecipes = srv.recipeManager.recipes

            allRecipes.map { it.value.getResultItem(srv.registryAccess()) }.filter { stack -> !stack.isEmpty }
                .distinct().forEach { itemStack ->
                    val key = BuiltInRegistries.ITEM.getKey(itemStack.item)

                    val rarity = itemStack.rarity

                    val max = when (rarity) {
                        Rarity.COMMON -> 100
                        Rarity.UNCOMMON -> 110
                        Rarity.RARE -> 115
                        Rarity.EPIC -> 120
                        else -> 110
                    }

                    val cap = when (rarity) {
                        Rarity.COMMON -> 55
                        Rarity.UNCOMMON -> 40
                        Rarity.RARE -> 25
                        Rarity.EPIC -> 15
                        else -> 40
                    }

                    RecipeCodexConfig.addOne(RecipeCodexEntry(key.toString(), max, cap))
                }
        }

        ServerLifecycleEvents.SERVER_STOPPING.register {
            server = null
            EmpyriumDatabase.close()
        }


        difficulty.register()

        AdminShopServer.register()

        CommandRegistrationCallback.EVENT.register { dispatcher, _, _ ->
            dispatcher.register(
                EmpyriumCommand(
                    listOf(
                        factions, difficulty, BalanceCommand(), EditAdminShopCommand()
                    )
                ).command()
            )
            dispatcher.register(ShopCommand().command())
            dispatcher.register(PlayerFactionCommand().command())
            dispatcher.register(AdminShopCommand().command())
            dispatcher.register(PayCommand().command())
            dispatcher.register(DailyCommand().command())
        }

        ServerPlayerEvents.JOIN.register { player ->
            player.setAttached(currencies.first().ATTACHMENT, CurrencyBalanceTable.getBalance(player.stringUUID))
            val factionName = player.getAttached(factions.attachments.FACTION) ?: return@register
            val faction = factions.getFaction(factionName) ?: return@register

            for (power in faction.abilities) {
                if (power.identifier == "recipe_codex_power") {
                    NET_CHANNEL.serverHandle(player)
                        .send(RecipeCodexResponsePacket(PlayerCraftsTable.getFullCodex(server!!, player.stringUUID)))
                    break
                }
            }
        }

        ServerPlayerEvents.COPY_FROM.register { _, player, _ ->
            player.setAttached(currencies.first().ATTACHMENT, CurrencyBalanceTable.getBalance(player.stringUUID))
        }

        ServerTickEvents.END_SERVER_TICK.register { server ->
            for (player in server.playerList.players) {
                player.setAttached(currencies.first().ATTACHMENT, CurrencyBalanceTable.getBalance(player.stringUUID))
            }
        }

        PlayerShopEvents.register()

        LOGGER.info("Hello Fabric world!")
    }


    fun id(path: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(MOD_ID, path)
}
