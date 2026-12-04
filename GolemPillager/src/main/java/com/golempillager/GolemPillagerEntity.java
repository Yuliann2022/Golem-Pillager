
package com.golempillager;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;


public class GolemPillagerEntity extends IronGolem {
    private boolean healerSpawned = false;
    private int shieldUses = 0;
    private boolean playerWasBlocking = false;
    private int meleeCount = 0;
    private int rangedCount = 0;
    private int shieldCounterCooldown = 0;
    private int rangedAttackCooldown = 0;
    private boolean isBeingHealed = false;
    private int healingTimer = 0;
    private int healingCooldown = 0;
    private Evoker healingEvoker = null;
    // Estado registrado para el aprendizaje Q-Learning
    private String pendingAction = null;
    private double pendingDistance;
    private boolean pendingHasShield;
    private boolean pendingUsesRanged;
    private boolean pendingElevated;


    public void recordMeleeAttack() {
        meleeCount++;
    }

    public void recordRangedAttack() {
        rangedCount++;

    }

    public void recordShieldBlock() {
        shieldUses++;
    }

    private CombatStrategy currentStrategy = CombatStrategy.BALANCED;
    // Comunicación con el sistema de Machine Learning
    private volatile String aiSelectedAction = null;
    private volatile boolean aiRequestPending = false;
    private int aiDecisionCooldown = 0;

    private enum CombatStrategy {
        BALANCED,
        MELEE,
        RANGED,
        SHIELD_COUNTER
    }

    public GolemPillagerEntity(

            EntityType<? extends GolemPillagerEntity> entityType,
            Level level
    ) {
        super(entityType, level);

        // Aumentar distancia de detección
        var followRange = this.getAttribute(Attributes.FOLLOW_RANGE);

        if (followRange != null) {
            followRange.setBaseValue(40.0);
        }

// Reducir velocidad de movimiento
        var movementSpeed = this.getAttribute(Attributes.MOVEMENT_SPEED);

        if (movementSpeed != null) {
            movementSpeed.setBaseValue(0.20);
        }

        this.targetSelector.addGoal(
                2,
                new NearestAttackableTargetGoal<>(this, Player.class, true)
        );
    }

    @Override
    public boolean canAttack(LivingEntity target) {
        if (target instanceof EvokerHealerEntity) {
            return false;
        }

        return super.canAttack(target);
    }



    @Override
    public boolean doHurtTarget(Entity target) {
        boolean success = super.doHurtTarget(target);

        if (success && target instanceof Player player) {
            recordMeleeAttack();

            if (pendingAction != null) {
                double nextDistance = this.distanceTo(player);
                boolean nextHasShield = player.isBlocking();
                boolean nextUsesRanged = isPlayerUsingRangedWeapon(player);
                boolean nextElevated = player.getY() > this.getY() + 2.5;

                GolemAIClient.learn(
                        this.getUUID().toString(),
                        pendingDistance,
                        pendingHasShield,
                        pendingUsesRanged,
                        pendingElevated,
                        pendingAction,
                        5.0,
                        nextDistance,
                        nextHasShield,
                        nextUsesRanged,
                        nextElevated
                );

                pendingAction = null;
            }
        }

        return success;
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);

        if (!this.level().isClientSide) {
            GolemAIClient.deleteMemory(this.getUUID().toString());
        }
    }


    @Override
    public void tick() {
        super.tick();



        if (!this.level().isClientSide && !healerSpawned) {

            EvokerHealerEntity healer = this.level()
                    .getEntitiesOfClass(
                            EvokerHealerEntity.class,
                            this.getBoundingBox().inflate(32.0)
                    )
                    .stream()
                    .filter(EvokerHealerEntity::isAlive)
                    .findFirst()
                    .orElse(null);

            if (healer == null) {
                healer = ModEntities.EVOKER_HEALER.get().create(this.level());

                if (healer != null) {
                    healer.setPos(this.getX() + 1.5, this.getY(), this.getZ());
                    this.level().addFreshEntity(healer);
                }
            }

            if (healer != null) {
                healer.setHealingTarget(this);
                healerSpawned = true;
            }
        }

        if (healingCooldown > 0) {
            healingCooldown--;
        }
        // Detectar si el Golem necesita curación
        if (!isBeingHealed
                && healingCooldown <= 0
                && this.getHealth() <= this.getMaxHealth() * 0.30F) {

            Evoker nearbyEvoker = findNearbyEvoker();

            if (nearbyEvoker != null) {
                healingEvoker = nearbyEvoker;
                isBeingHealed = true;
                healingTimer = 60;
            }
        }

// Hacer que el Evocador se acerque
        if (isBeingHealed && healingEvoker != null) {

            if (!healingEvoker.isAlive()) {
                isBeingHealed = false;
                healingEvoker = null;
                healingTimer = 0;
            } else {
                healingEvoker.getNavigation().moveTo(this, 1.0);
            }
        }

        // Curación realizada por el Evocador
        if (isBeingHealed && healingEvoker != null
                && healingEvoker.isAlive()) {

            if (this.distanceToSqr(healingEvoker) <= 9.0) {

                if (healingTimer > 0) {
                    healingTimer--;
                }

                if (healingTimer <= 0) {

                    // Recuperar el 25 % de la salud máxima
                    this.heal(this.getMaxHealth() * 0.25F);

                    // Enfriamiento de 10 segundos
                    healingCooldown = 200;

                    isBeingHealed = false;
                    healingEvoker.getNavigation().stop();
                    healingEvoker = null;
                }

            } else {
                healingTimer = 60;
            }
        }

        if (rangedAttackCooldown > 0) {
            rangedAttackCooldown--;
        }

        if (shieldCounterCooldown > 0) {
            shieldCounterCooldown--;
        }

        if (!isBeingHealed && this.getTarget() instanceof Player player) {

            // Mantener la mirada sobre el jugador
            this.getLookControl().setLookAt(player, 30.0F, 30.0F);

            // Solicitar una decisión al modelo de Machine Learning
            if (!this.level().isClientSide) {
                if (aiDecisionCooldown > 0) {
                    aiDecisionCooldown--;
                }

                if (aiDecisionCooldown <= 0 && !aiRequestPending) {
                    aiRequestPending = true;
                    aiDecisionCooldown = 20;

                    double requestedDistance = this.distanceTo(player);
                    boolean requestedHasShield = player.isBlocking();
                    boolean requestedUsesRanged = isPlayerUsingRangedWeapon(player);
                    boolean requestedElevated = player.getY() > this.getY() + 2.5;
                    GolemAIClient.decide(
                            this.getUUID().toString(),
                            requestedDistance,
                            requestedHasShield,
                            requestedUsesRanged,
                            requestedElevated

                    ).whenComplete((String action, Throwable error) -> {
                        if (error == null) {
                            aiSelectedAction = action;

                            pendingAction = action;
                            pendingDistance = requestedDistance;
                            pendingHasShield = requestedHasShield;
                            pendingUsesRanged = requestedUsesRanged;
                            pendingElevated = requestedElevated;
                        }

                        aiRequestPending = false;
                    });

                }
            }

// Utilizar la decisión de Python o las reglas actuales como respaldo
            if (aiSelectedAction != null) {
                try {
                    currentStrategy = CombatStrategy.valueOf(aiSelectedAction);
                } catch (IllegalArgumentException e) {
                    currentStrategy = evaluateStrategy(player);
                }
            } else {
                currentStrategy = evaluateStrategy(player);
            }

            var movementSpeed = this.getAttribute(Attributes.MOVEMENT_SPEED);

            if (movementSpeed != null) {
                if (currentStrategy == CombatStrategy.MELEE) {
                    movementSpeed.setBaseValue(0.28);
                } else {
                    movementSpeed.setBaseValue(0.20);
                }
            }
            // Ataque a distancia cuando el jugador está a más de 8 bloques
            if (!this.level().isClientSide
                    && currentStrategy == CombatStrategy.RANGED
                    && rangedAttackCooldown <= 0) {

                shootArrowAt(player);
                rangedAttackCooldown = 40; }

                // shootArrowAt(player);
                //rangedAttackCooldown = 40;
            //}

            // Contraataque cuando detecta uso frecuente del escudo
            if (currentStrategy == CombatStrategy.SHIELD_COUNTER
                    && player.isBlocking()
                    && shieldCounterCooldown <= 0
                    && this.distanceToSqr(player) <= 9.0) {

                player.disableShield();

                GolemAIClient.learn(
                        this.getUUID().toString(),

                        // Estado antes del contraataque
                        this.distanceTo(player),
                        true,
                        isPlayerUsingRangedWeapon(player),
                        player.getY() > this.getY() + 2.5,

                        "SHIELD_COUNTER",
                        10.0,

                        // Estado después de desactivar el escudo
                        this.distanceTo(player),
                        player.isBlocking(),
                        isPlayerUsingRangedWeapon(player),
                        player.getY() > this.getY() + 2.5
                );

                shieldCounterCooldown = 100;
            }

        } else {
            playerWasBlocking = false;
        }

        // Ajuste del daño según la estrategia seleccionada
        var attackDamage = this.getAttribute(Attributes.ATTACK_DAMAGE);

        if (attackDamage != null) {
            if (currentStrategy == CombatStrategy.MELEE) {
                attackDamage.setBaseValue(10.0);

            } else if (currentStrategy == CombatStrategy.SHIELD_COUNTER) {
                attackDamage.setBaseValue(12.0);

            } else {
                attackDamage.setBaseValue(8.0);
            }
        }
    }
    private void shootArrowAt(Player player) {
        Arrow arrow = EntityType.ARROW.create(this.level());

        if (arrow == null) {
            return;
        }

        arrow.setOwner(this);

        arrow.getPersistentData().putDouble(
                "golem_distance",
                this.distanceTo(player)
        );

        arrow.getPersistentData().putBoolean(
                "golem_has_shield",
                player.isBlocking()
        );

        arrow.getPersistentData().putBoolean(
                "golem_uses_ranged",
                isPlayerUsingRangedWeapon(player)
        );

        arrow.getPersistentData().putBoolean(
                "golem_elevated",
                player.getY() > this.getY() + 2.5
        );

        arrow.setPos(this.getX(), this.getEyeY() - 0.2, this.getZ());

        // Apuntar hacia el centro del jugador
        Vec3 target = player.position().add(0, player.getBbHeight() * 0.6, 0);

        Vec3 direction = target.subtract(arrow.position());

        // Compensar la caída de la flecha
        double horizontalDistance = Math.sqrt(
                direction.x * direction.x +
                        direction.z * direction.z
        );

        double flightTime = horizontalDistance / 3.0D;
        double verticalCompensation = 0.5 * 0.05 * flightTime * flightTime;

        arrow.shoot(
                direction.x,
                direction.y + verticalCompensation,
                direction.z,
                3.0F,
                0.1F
        );

        this.level().addFreshEntity(arrow);
    }

    private CombatStrategy evaluateStrategy(Player player) {


        // Contraataque después de detectar 3 bloqueos
        if (shieldUses >= 3
                && shieldUses > meleeCount
                && shieldUses > rangedCount
                && player.isBlocking()
                && this.distanceToSqr(player) <= 9.0) {

            return CombatStrategy.SHIELD_COUNTER;


        }

        if (isPlayerUsingRangedWeapon(player)) {
            return CombatStrategy.RANGED;
        }

        // Si el jugador está a más de 8 bloques
        if (this.distanceToSqr(player) > 64.0) {
            return CombatStrategy.RANGED;
        }

        // Si el jugador está cerca
        return CombatStrategy.MELEE;
    }

    private boolean isPlayerUsingRangedWeapon(Player player) {
        ItemStack item = player.getMainHandItem();

        return item.getItem() instanceof BowItem
                || item.getItem() instanceof CrossbowItem;
    }

    private Evoker findNearbyEvoker() {
        return this.level().getEntitiesOfClass(
                        Evoker.class,
                        this.getBoundingBox().inflate(32.0)
                ).stream()
                .filter(evoker -> evoker.isAlive())
                .findFirst()
                .orElse(null);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);

        tag.putInt("MeleeCount", meleeCount);
        tag.putInt("RangedCount", rangedCount);
        tag.putInt("ShieldUses", shieldUses);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);

        meleeCount = tag.getInt("MeleeCount");
        rangedCount = tag.getInt("RangedCount");
        shieldUses = tag.getInt("ShieldUses");
    }

}
