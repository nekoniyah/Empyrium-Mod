package quest.nekoniyah.empyriummod.database.claim

import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.upsert
import quest.nekoniyah.empyriummod.database.EmpyriumDatabase.db

object ClaimPointTable : IntIdTable() {
    val posX = integer("pos_x")
    val posY = integer("pos_y")
    val posZ = integer("pos_z")
    val posDim = varchar("pos_dim", 255)

    val capital = reference("capitals", CapitalTable.id, onDelete = ReferenceOption.SET_NULL).nullable()
    val plot = reference("plots", PlotTable.id, onDelete = ReferenceOption.SET_NULL).nullable()

    fun addPoint(blockPos : BlockPos, level : Level)
    {
        transaction(db) {
            ClaimPointTable.insert(body = {
                it[posX] = blockPos.x
                it[posY] = blockPos.y
                it[posZ] = blockPos.z
                it[posDim] = level.dimension().location().toString()
            })
        }
    }
}