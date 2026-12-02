package quest.nekoniyah.empyriummod.entities

import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.PathfinderMob
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.entity.ai.goal.MoveTowardsTargetGoal
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal
import net.minecraft.world.entity.ai.goal.RandomStrollGoal
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.Level


class GoblinEntity : PathfinderMob {
    constructor(entityType: EntityType<GoblinEntity>, world: Level) : super(entityType, world)
    constructor(world: Level) : super(ModEntityTypes.GOBLIN, world)


    companion object {

        fun createThisAttributes(): AttributeSupplier.Builder {
            return createMobAttributes()
                .add(Attributes.MAX_HEALTH, 5.0)
                .add(Attributes.FOLLOW_RANGE, 10.0)
                .add(Attributes.MOVEMENT_SPEED, 0.3)
        }
    }

    override fun registerGoals() {
        this.goalSelector.addGoal(0, RandomStrollGoal(this, 5.0, 20))
        this.goalSelector.addGoal(1, NearestAttackableTargetGoal(this, Player::class.java, true))
        this.goalSelector.addGoal(1, MoveTowardsTargetGoal(this, 5.0, 1f))
        this.goalSelector.addGoal(2, RandomLookAroundGoal(this))
    }
}