## Game API

### Base path: `/api/games`

---

### **GET `/api/games/{gameId}`**

Returns the full game definition.

**Response**

```json
{
  "id": "f3c2c8a1-9c0e-4da1-8b54-3b1f3a1d9123",
  "name": "Blokus",
  "description": "Tile-placement strategy game.",
  "minPlayers": 2,
  "maxPlayers": 4,
  "imageUrl": "https://cdn.example.com/blokus.png",
  "url": "https://example.com/games/blokus",
  "isActive": true
}
```

---

### **GET `/api/games/active`**

Returns lightweight previews of all active games.

**Response**

```json
[
  {
    "id": "f3c2c8a1-9c0e-4da1-8b54-3b1f3a1d9123",
    "name": "Blokus",
    "description": "Tile-placement strategy game.",
    "minPlayers": 2,
    "maxPlayers": 4,
    "imageUrl": "https://cdn.example.com/blokus.png"
  }
]
```

---

### **POST `/api/games/register`**

//TODO

Registers a game. Tells the platform it's available to play.

**Request**

```json
{
  "name": "Blokus",
  "description": "Tile-placement strategy game.",
  "minPlayers": 2,
  "maxPlayers": 4,
  "imageUrl": "https://cdn.example.com/blokus.png",
  "url": "https://example.com/blokus"
}
```

**Response**

```json
{}
```

---

## Lobby API

### Base path: `/api/lobby`

---

### **GET `/api/lobby/{lobbyId}`**

Returns complete lobby state.

**Response**

```json
{
  "id": "7c8a2f13-dbb3-45b9-9d89-99fbd3e1e123",
  "startedAt": "2025-01-15T19:21:04Z",
  "endedAt": null,
  "status": "CREATED",
  "isMatchmakingOpen": true,
  "game": {
    "id": "f3c2c8a1-9c0e-4da1-8b54-3b1f3a1d9123",
    "name": "Blokus",
    "description": "Tile-placement strategy game.",
    "minPlayers": 2,
    "maxPlayers": 4,
    "imageUrl": "https://cdn.example.com/blokus.png",
    "url": "https://example.com/games/blokus",
    "isActive": true
  },
  "players": [
    {
      "playerId": "e231e7db-6ef3-4c21-9f4c-47ebcd9ce111",
      "username": "alice",
      "joinedAt": "2025-01-15T19:21:04Z"
    }
  ],
  "sessions": []
}
```

---

### **GET `/api/lobby/get-open?gameId={gameId}`**

Returns joinable lobbies for a game.

**Response**

```json
[
  {
    "id": "7c8a2f13-dbb3-45b9-9d89-99fbd3e1e123",
    "startedAt": "2025-01-15T19:21:04Z",
    "status": "CREATED",
    "hostUsername": "alice",
    "playersInLobby": 1,
    "maxPlayers": 4
  }
]
```

---

### **POST `/api/lobby/create`**

Creates a lobby for a game.

**Request**

```json
{
  "gameId": "f3c2c8a1-9c0e-4da1-8b54-3b1f3a1d9123"
}
```

**Response**

```json
{
  "id": "7c8a2f13-dbb3-45b9-9d89-99fbd3e1e123",
  "startedAt": "2025-01-15T19:21:04Z",
  "endedAt": null,
  "status": "CREATED",
  "isMatchmakingOpen": false,
  "game": {
    "id": "f3c2c8a1-9c0e-4da1-8b54-3b1f3a1d9123",
    "name": "Blokus",
    "description": "Tile-placement strategy game.",
    "minPlayers": 2,
    "maxPlayers": 4,
    "imageUrl": "https://cdn.example.com/blokus.png",
    "url": "https://example.com/games/blokus",
    "isActive": true
  },
  "players": [
    {
      "playerId": "e231e7db-6ef3-4c21-9f4c-47ebcd9ce111",
      "username": "alice",
      "joinedAt": "2025-01-15T19:21:04Z"
    }
  ],
  "sessions": []
}
```

---

### **POST `/api/lobby/{lobbyId}/join`**

Joins the lobby as the authenticated user.

**Response**

```json
{
  "id": "7c8a2f13-dbb3-45b9-9d89-99fbd3e1e123",
  "startedAt": "2025-01-15T19:21:04Z",
  "endedAt": null,
  "status": "CREATED",
  "isMatchmakingOpen": true,
  "game": {
    "id": "f3c2c8a1-9c0e-4da1-8b54-3b1f3a1d9123",
    "name": "Blokus",
    "description": "Tile-placement strategy game.",
    "minPlayers": 2,
    "maxPlayers": 4,
    "imageUrl": "https://cdn.example.com/blokus.png",
    "url": "https://example.com/games/blokus",
    "isActive": true
  },
  "players": [
    {
      "playerId": "e231e7db-6ef3-4c21-9f4c-47ebcd9ce111",
      "username": "alice",
      "joinedAt": "2025-01-15T19:21:04Z"
    },
    {
      "playerId": "ab12cd34-56ef-7890-ab12-cd34ef567890",
      "username": "bob",
      "joinedAt": "2025-01-15T19:22:10Z"
    }
  ],
  "sessions": []
}
```

---

### **POST `/api/lobby/{lobbyId}/leave`**

Leaves the lobby.

**Response**

```json
{
  "id": "7c8a2f13-dbb3-45b9-9d89-99fbd3e1e123",
  "startedAt": "2025-01-15T19:21:04Z",
  "endedAt": null,
  "status": "CREATED",
  "isMatchmakingOpen": true,
  "game": { ... },
  "players": [
    {
      "playerId": "e231e7db-6ef3-4c21-9f4c-47ebcd9ce111",
      "username": "alice",
      "joinedAt": "2025-01-15T19:21:04Z"
    }
  ],
  "sessions": []
}
```

---

### **POST `/api/lobby/{lobbyId}/start`**

Starts a game session from the lobby.

**Response**

```json
{
  "id": "7c8a2f13-dbb3-45b9-9d89-99fbd3e1e123",
  "startedAt": "2025-01-15T19:21:04Z",
  "endedAt": null,
  "status": "IN_SESSION",
  "isMatchmakingOpen": false,
  "game": { ... },
  "players": [ ... ],
  "sessions": [
    {
      "id": "c88356b3-fd32-4f8a-a545-0a0eb2f6a123",
      "startedAt": "2025-01-15T19:25:00Z",
      "endedAt": null,
      "playerIds": [
        "e231e7db-6ef3-4c21-9f4c-47ebcd9ce111",
        "ab12cd34-56ef-7890-ab12-cd34ef567890"
      ]
    }
  ]
}
```

---

### **PATCH `/api/lobby/{lobbyId}/open-matchmaking`**

**Response**

```json
{
  "id": "7c8a2f13-dbb3-45b9-9d89-99fbd3e1e123",
  "isMatchmakingOpen": true,
  "status": "CREATED",
  "startedAt": "2025-01-15T19:21:04Z",
  "endedAt": null,
  "game": { ... },
  "players": [ ... ],
  "sessions": []
}
```

---

### **PATCH `/api/lobby/{lobbyId}/close-matchmaking`**

**Response**

```json
{
  "id": "7c8a2f13-dbb3-45b9-9d89-99fbd3e1e123",
  "isMatchmakingOpen": false,
  "status": "CREATED",
  "startedAt": "2025-01-15T19:21:04Z",
  "endedAt": null,
  "game": { ... },
  "players": [ ... ],
  "sessions": []
}
```

---