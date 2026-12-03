package quest.nekoniyah.empyriummod.database

import org.jetbrains.exposed.v1.core.dao.id.IntIdTable

object PlayerBackupTable : IntIdTable() {
    val name = varchar("name", 255)
    val uuid = varchar("uuid", 255)
    val chestX = integer("chest_x")
    val chestY = integer("chest_y")
    val chestZ = integer("chest_z")
    val placeable = bool("placeable").default(false)
}