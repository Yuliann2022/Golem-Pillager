
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from agent import GolemLearningAgent

app = FastAPI(title="Golem Pillager AI")

# Agentes independientes por Golem
agents = {}


def get_agent(golem_id: str):
    if golem_id not in agents:
        agents[golem_id] = GolemLearningAgent(golem_id)

    return agents[golem_id]


class Observation(BaseModel):
    distance: float
    has_shield: bool
    uses_ranged: bool
    elevated: bool


class DecisionRequest(BaseModel):
    golem_id: str
    observation: Observation


class LearningRequest(BaseModel):
    golem_id: str
    observation: Observation
    action: str
    reward: float
    next_observation: Observation


@app.get("/")
def home():
    return {
        "status": "online",
        "message": "Golem Pillager AI funcionando"
    }


@app.post("/decide")
def decide(data: DecisionRequest):
    agent = get_agent(data.golem_id)

    action = agent.choose_action(
        data.observation.model_dump()
    )

    return {
        "golem_id": data.golem_id,
        "action": action
    }


@app.post("/learn")
def learn(data: LearningRequest):
    if data.action not in GolemLearningAgent.ACTIONS:
        raise HTTPException(
            status_code=400,
            detail="Estrategia no válida"
        )

    agent = get_agent(data.golem_id)

    agent.learn(
        data.observation.model_dump(),
        data.action,
        data.reward,
        data.next_observation.model_dump()
    )

    return {
        "status": "learned",
        "golem_id": data.golem_id,
        "reward": data.reward
    }


@app.delete("/memory/{golem_id}")
def delete_memory(golem_id: str):
    agent = agents.pop(golem_id, None)

    if agent is not None:
        agent.q_table.clear()

    import os

    memory_file = f"memory/{golem_id}.json"

    if os.path.exists(memory_file):
        os.remove(memory_file)

    return {
        "status": "memory_deleted",
        "golem_id": golem_id
    }
