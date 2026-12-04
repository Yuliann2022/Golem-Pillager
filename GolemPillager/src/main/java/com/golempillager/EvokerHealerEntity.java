package com.golempillager;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.monster.Evoker;




public class EvokerHealerEntity extends Evoker {
    private GolemPillagerEntity healingTarget;
    private int healingTimer = 60;

    public EvokerHealerEntity(EntityType<? extends Evoker> entityType, Level level) {
        super(entityType, level);
    }
    public void setHealingTarget(GolemPillagerEntity golem) {
        this.healingTarget = golem;
    }
    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new RandomLookAroundGoal(this));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 8.0F));
    }
    @Override
    public void tick() {
        super.tick();

        if (healingTarget == null || !healingTarget.isAlive()) {
            return;
        }

        // Acercarse al Golem
        if (this.distanceToSqr(healingTarget) > 9.0) {
            this.getNavigation().moveTo(healingTarget, 1.0);
            healingTimer = 60;
            return;
        }

        // Detenerse cuando esté cerca
        this.getNavigation().stop();

        // Esperar 3 segundos para curar
        if (healingTimer > 0) {
            healingTimer--;
        }

        if (healingTimer <= 0) {
            healingTarget.heal(healingTarget.getMaxHealth() * 0.25F);
            healingTarget = null;
            healingTimer = 60;
        }
    }
}
