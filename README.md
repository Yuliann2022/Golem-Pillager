# Golem Pillager

**Mod de Minecraft Java con inteligencia artificial adaptativa mediante Q-Learning.**

Golem Pillager es un mod que introduce un jefe personalizado inspirado en los saqueadores y los gólems de Minecraft. Su objetivo es implementar un enemigo capaz de adaptar sus estrategias de combate según las acciones y el comportamiento del jugador.

## Características

- Jefe personalizado: Golem Pillager.
- Combate cuerpo a cuerpo y a distancia.
- Uso de diferentes estrategias de combate.
- Detección de escudos, armas a distancia y altura del jugador.
- Sistema de aprendizaje por refuerzo mediante Q-Learning.
- Memoria individual para cada Golem.
- Persistencia de los valores aprendidos mediante archivos JSON.
- Comunicación entre Minecraft y una API desarrollada en Python.

## Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Minecraft Java Edition | Juego base |
| Minecraft Forge | Framework para el desarrollo del mod |
| Java 21 | Desarrollo de las entidades y lógica del mod |
| Python | Implementación del agente de IA |
| FastAPI | API de comunicación |
| Uvicorn | Servidor de la API |
| Q-Learning | Algoritmo de aprendizaje por refuerzo |
| JSON | Almacenamiento de la memoria del agente |

## Arquitectura del proyecto

El proyecto está compuesto por dos partes principales:

### 1. Mod de Minecraft

Desarrollado en Java utilizando Minecraft Forge.

Se encarga de:
- Registrar y generar la entidad Golem Pillager.
- Detectar las condiciones del combate.
- Enviar observaciones a la API de inteligencia artificial.
- Ejecutar la estrategia seleccionada.
- Enviar recompensas al agente cuando se producen determinados eventos de combate.

### 2. Sistema de inteligencia artificial

Desarrollado en Python utilizando FastAPI.

El agente utiliza Q-Learning para actualizar los valores de su tabla Q y mejorar la selección de estrategias durante el combate.

La memoria de cada Golem se almacena de forma independiente mediante su identificador UUID.

## Requisitos

- Minecraft Java Edition 1.21.1
- Java JDK 21
- Minecraft Forge 52.1.20
- Python 3.12 o compatible
- Git

## Instalación y ejecución

### Ejecutar el servidor de inteligencia artificial

1. Abre una terminal en la carpeta `GolemPillagerAI`.
2. Crea un entorno virtual:

   ```bash
   python -m venv venv
   ```

3. Activa el entorno virtual en Windows:

   ```powershell
   .\venv\Scripts\Activate.ps1
   ```

4. Instala las dependencias necesarias:

   ```bash
   pip install fastapi uvicorn
   ```

5. Inicia la API:

   ```bash
   python -m uvicorn main:app --reload
   ```

La API estará disponible en:

`http://127.0.0.1:8000`

Puedes comprobar su funcionamiento abriendo esa dirección en el navegador.

### Ejecutar el mod

1. Abre el proyecto del mod en IntelliJ IDEA.
2. Asegúrate de tener configurado Java 21.
3. Ejecuta la configuración `runClient` de Gradle.
4. Mantén el servidor de inteligencia artificial activo mientras juegas.

## Aprendizaje y memoria

El agente utiliza una tabla Q para evaluar las estrategias disponibles según el estado del combate.

Entre las estrategias implementadas se encuentran:

- `MELEE`
- `RANGED`
- `SHIELD_COUNTER`
- `BALANCED`

Los valores aprendidos se guardan en archivos JSON asociados al UUID de cada Golem.

Esto permite que cada entidad conserve su propio aprendizaje y que su memoria se elimine cuando la entidad muere.

## Objetivo académico

Este proyecto fue desarrollado como una propuesta de aplicación de inteligencia artificial en videojuegos, utilizando aprendizaje por refuerzo para implementar un enemigo que adapte sus decisiones durante el combate.

El proyecto busca demostrar la integración entre un videojuego, una API y un agente de aprendizaje automático.

## Autor

**Yulian Gustavo Castillo Rodriguez Matricula:24478**
**Angel Alexis Garcia Hernandez Matricula:24780**

Repositorio: [Golem-Pillager](https://github.com/Yuliann2022/Golem-Pillager)
