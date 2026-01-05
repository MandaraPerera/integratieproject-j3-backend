# Quick Start
Deze handleiding stelt jullie in staat om onze volledige AI-backend (AI Player, Chatbot & Recommendation System) lokaal te draaien met één commando.

Deze setup draait volledig geïsoleerd in Docker. Je hoeft zelf geen Python, PostgreSQL of Ollama te installeren.

## 1. Authenticatie (Eenmalig)
Omdat onze images in een private registry staan, moet je eerst inloggen bij GitLab via Docker.

    docker login registry.gitlab.com

Gebruik hiervoor de volgende Deploy Token credentials:

    Username: gitlab+deploy-token-IAO-All
    Password: gldt-2HhrHMXN_L2CwPERS6jA

## 2. Docker Compose Project
Maak een nieuw project (of mapje) aan en plaats daar het volgende docker-compose.yml bestand in:
```
services:
  # --- Onze Applicaties ---
  ai_player:
    image: registry.gitlab.com/kdg-ti/integratieproject-j3/teams-25-26/team2/ip2/ai-player/ai-player:latest
    ports:
      - "8000:8000"
    environment:
      - POSTGRES_HOST=ai_postgres_local
      - POSTGRES_USER=user
      - POSTGRES_PASSWORD=password
      - POSTGRES_DB=postgres
      - RECOMMENDATION_API_URL=http://recommendation:8000
      - CHATBOT_API_URL=http://chatbot:8000
      - OLLAMA_BASE_URL=http://ollama_local:11434
    depends_on:
      - ai_postgres_local
      - ollama_local

  chatbot:
    image: registry.gitlab.com/kdg-ti/integratieproject-j3/teams-25-26/team2/ip2/chatbot/chatbot:latest
    ports:
      - "8001:8000"
    environment:
      - POSTGRES_HOST=ai_postgres_local
      - OLLAMA_BASE_URL=http://ollama_local:11434
    depends_on:
      - ai_postgres_local
      - ollama_local

  recommendation:
    image: registry.gitlab.com/kdg-ti/integratieproject-j3/teams-25-26/team2/ip2/recommendationsystem/recommendationsystem:latest
    ports:
      - "8002:8000"
    environment:
      - POSTGRES_HOST=ai_postgres_local
      - OLLAMA_EMBED_MODEL=mxbai-embed-large
      - OLLAMA_BASE_URL=http://ollama_local:11434
    depends_on:
      - ai_postgres_local
      - ollama_local

  # --- Infrastructuur ---

  ai_postgres_local:
    image: pgvector/pgvector:pg17
    environment:
      POSTGRES_USER: user
      POSTGRES_PASSWORD: password
      POSTGRES_DB: postgres
    ports:
      - "5436:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  ollama_local:
    image: ollama/ollama:latest
    ports:
      - "11435:11434"
    volumes:
      - ollama_data:/root/.ollama

  # --- AUTOMATISCHE MODEL DOWNLOADER (ROBUUSTE VERSIE) ---
  ollama_init:
    image: ollama/ollama:latest
    container_name: ollama_init
    environment:
      # We vertellen de client dat de server op de andere container draait
      - OLLAMA_HOST=ollama_local:11434
    depends_on:
      - ollama_local
    entrypoint: /bin/sh
    command:
      - "-c"
      - |
        echo "Init-script gestart. Wachten op Ollama server ($OLLAMA_HOST)..."
        
        # 'until' blijft proberen totdat het commando succesvol is (exit code 0)
        until ollama list > /dev/null 2>&1; do
          echo "Server nog niet bereikbaar... we proberen het over 5 seconden opnieuw."
          sleep 5
        done

        echo "Verbinding gemaakt! Modellen worden gedownload..."
        
        echo ">>> Pulling gemma3:1b..."
        ollama pull gemma3:1b
        
        echo ">>> Pulling mxbai-embed-large..."
        ollama pull mxbai-embed-large
        
        echo "Klaar! Modellen zijn beschikbaar. Container stopt nu."

volumes:
  ollama_data:
  postgres_data:
```

## 3. Service Starten
Druk op de dubbele groene pijl om het docker-compose project te starten, of open een terminal in de map waar je het bestand hebt opgeslagen en voer uit:
   
`docker-compose up -d`

Docker downloadt nu automatisch de 3 applicaties, de database en de Ollama server.


## 4. Modellen Downloaden ('Eenmalig')
De Ollama container start standaard leeg. Om te voorkomen dat de Chatbot en Recommendation service crashen of errors geven bij de http-request, 
moet je de AI-modellen in de container downloaden.
1. Zoek de naam van de ollama container via `docker ps`.
2. Voer de volgende twee commando's uit in je eigen terminal (vervang `<container-naam>`):

 `docker exec -it <container-naam> ollama pull gemma3:1b`

 `docker exec -it <container-naam> ollama pull mxbai-embed-large`

Zolang je het Docker volume niet verwijdert, hoef je dit maar één keer te doen.

## 5. Endpoints voor Integratie
Hieronder de URL's waarop jullie onze services kunnen bereiken:

| Service        | Poort | Documentatie               |
|:---------------|:------|:---------------------------|
| AI Player      | 8000  | http://localhost:8000/docs |
| Chatbot        | 8001  | http://localhost:8001/docs |
| Recommendation | 8002  | http://localhost:8002/docs |


## 6. Updaten?
Is er een nieuwe versie van onze code beschikbaar?

**Standaard update**: 

`docker-compose pull`

`docker-compose up -d`


**Reset**:

Harde Reset (Bij problemen): Als de update errors geeft (bijv. database conflicten), 
kan het zijn dat ons datamodel is veranderd. 
Reset dan je omgeving (let op: data wordt gewist en modellen moeten opnieuw gedownload worden):

`docker compose down -v`

`docker compose up -d`

Voer hierna stap 4 (modellen downloaden) opnieuw uit.
