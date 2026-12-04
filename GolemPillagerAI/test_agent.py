
from agent import GolemLearningAgent

# Crear un Golem de prueba
golem = GolemLearningAgent("golem_prueba_001")

# Estado inicial: jugador cerca, con escudo
observation = {
    "distance": 2.0,
    "has_shield": True,
    "uses_ranged": False,
    "elevated": False
}

# Simular 20 decisiones y aprendizajes
for episode in range(20):

    action = golem.choose_action(observation)

    # Recompensar SHIELD_COUNTER contra un jugador con escudo
    if action == "SHIELD_COUNTER":
        reward = 10
    else:
        reward = -2

    # El siguiente estado se mantiene igual para esta prueba
    next_observation = observation

    golem.learn(
        observation,
        action,
        reward,
        next_observation
    )

    print(
        f"Combate {episode + 1}: "
        f"Estrategia={action}, "
        f"Recompensa={reward}"
    )

print("\nValores aprendidos:")
print(golem.q_table)

print("\nMemoria guardada correctamente.")
