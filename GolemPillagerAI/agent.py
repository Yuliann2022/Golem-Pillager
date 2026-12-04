
import json
import os
import random


class GolemLearningAgent:

    ACTIONS = [
        "MELEE",
        "RANGED",
        "SHIELD_COUNTER",
        "BALANCED"
    ]

    def __init__(self, golem_id):
        self.golem_id = golem_id

        os.makedirs("memory", exist_ok=True)

        self.memory_file = f"memory/{golem_id}.json"

        self.learning_rate = 0.1
        self.discount_factor = 0.9
        self.exploration_rate = 0.2

        self.q_table = {}
        self.load_memory()

    def load_memory(self):
        if os.path.exists(self.memory_file):
            with open(self.memory_file, "r") as file:
                self.q_table = json.load(file)

    def save_memory(self):
        with open(self.memory_file, "w") as file:
            json.dump(self.q_table, file, indent=4)

    def get_state(self, observation):
        distance = observation["distance"]
        has_shield = observation["has_shield"]
        uses_ranged = observation["uses_ranged"]
        elevated = observation["elevated"]

        distance_state = "FAR" if distance > 8 else "NEAR"

        return (
            f"{distance_state}_"
            f"{int(has_shield)}_"
            f"{int(uses_ranged)}_"
            f"{int(elevated)}"
        )

    def choose_action(self, observation):
        state = self.get_state(observation)

        if state not in self.q_table:
            self.q_table[state] = {
                action: 0.0 for action in self.ACTIONS
            }

            # Estrategia inicial según lo que observa
            if observation["elevated"]:
                return "RANGED"

            if observation["has_shield"]:
                return "SHIELD_COUNTER"

            if observation["uses_ranged"]:
                return "RANGED"

            if observation["distance"] > 8:
                return "RANGED"

            return "MELEE"

        if random.random() < self.exploration_rate:
            return random.choice(self.ACTIONS)

        return max(
            self.q_table[state],
            key=self.q_table[state].get
        )

    def learn(self, observation, action, reward, next_observation):
        state = self.get_state(observation)
        next_state = self.get_state(next_observation)

        if state not in self.q_table:
            self.q_table[state] = {
                a: 0.0 for a in self.ACTIONS
            }

        if next_state not in self.q_table:
            self.q_table[next_state] = {
                a: 0.0 for a in self.ACTIONS
            }

        old_value = self.q_table[state][action]
        future_value = max(self.q_table[next_state].values())

        new_value = old_value + self.learning_rate * (
            reward
            + self.discount_factor * future_value
            - old_value
        )

        self.q_table[state][action] = new_value
        self.save_memory()
