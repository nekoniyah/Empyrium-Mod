package quest.nekoniyah.empyriummod.database.economy

import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import quest.nekoniyah.empyriummod.database.EmpyriumDatabase.db
import kotlin.time.Clock

object DailyRewardTable : IntIdTable() {
    val uuid = varchar("uuid", 255)
    val date = varchar("date", 255)

    fun checkReward(uuid: String): Boolean {
        val instant = Clock.System.now()

        return transaction(db) {
            val existing = DailyRewardTable.selectAll().where {
                DailyRewardTable.uuid eq uuid
            }.firstOrNull()


            if (existing == null) return@transaction true
            else {
                val existingDate = LocalDateTime.parse(existing[date])
                val currentDate = instant.toLocalDateTime(TimeZone.currentSystemDefault())
                return@transaction existingDate.day != currentDate.day
            }
        }
    }

    fun rewardPlayer(uuid: String, howMuch: Int = 100): Boolean {
        val instant = Clock.System.now()

        fun ins(): Boolean {
            return transaction(db) {
                val res = DailyRewardTable.insert {
                    it[this.uuid] = uuid
                    it[date] =
                        instant.toLocalDateTime(TimeZone.currentSystemDefault()).format(LocalDateTime.Formats.ISO)
                }

                return@transaction res.insertedCount > 0
            }
        }

        val canHave = checkReward(uuid)

        if (canHave) {
            val existing = transaction(db) {
                val existing = DailyRewardTable.selectAll().where {
                    DailyRewardTable.uuid eq uuid
                }.firstOrNull()

                return@transaction existing
            }

            if (existing != null) {
                val ok = transaction(db) {
                    val res = DailyRewardTable.deleteWhere {
                        this.uuid eq uuid
                    }

                    return@transaction res > 0
                }

                if (ok) {
                    val res = CurrencyBalanceTable.updatePlayerBalance(
                        uuid, CurrencyBalanceTable.getBalance(uuid) + howMuch
                    )
                    return res && ins()
                } else return false

            } else return ins()


        } else return false
    }
}