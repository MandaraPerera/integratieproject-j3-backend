# Platform Service Backend – API Documentation

---

## Game API

### Base path: `/api/games`

---

### **GET `/api/games/{gameId}`**

**Response**

```json
{
  "id": "f3c2c8a1-9c0e-4da1-8b54-3b1f3a1d9123",
  "name": "Blokus",
  "description": "A strategic tile-placement board game where players compete to cover the most territory.",
  "category": "STRATEGY",
  "minPlayers": 2,
  "maxPlayers": 4,
  "imageUrl": "https://cdn.example.com/games/blokus.png",
  "url": "https://example.com/games/blokus",
  "isActive": true,
  "totalPriceMinor": 1999,
  "totalPriceScale": 2,
  "currencyCode": "EUR"
}
```

---

### **GET `/api/games/active`**

**Response**

```json
[
  {
    "id": "f3c2c8a1-9c0e-4da1-8b54-3b1f3a1d9123",
    "name": "Blokus",
    "description": "A strategic tile-placement board game.",
    "minPlayers": 2,
    "maxPlayers": 4,
    "imageUrl": "https://cdn.example.com/games/blokus.png"
  }
]
```

---

### **GET `/api/games`**

**Response**

```json
[
  {
    "id": "f3c2c8a1-9c0e-4da1-8b54-3b1f3a1d9123",
    "name": "Blokus",
    "description": "A strategic tile-placement board game where players try to control the board.",
    "category": "STRATEGY",
    "minPlayers": 2,
    "maxPlayers": 4,
    "imageUrl": "https://cdn.example.com/games/blokus.png",
    "url": "https://example.com/games/blokus",
    "isActive": true,
    "totalPriceMinor": 1999,
    "totalPriceScale": 2,
    "currencyCode": "EUR"
  }
]
```

---

## Lobby API

### Base path: `/api/lobby`

---

### **GET `/api/lobby/{lobbyId}`**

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
    "description": "A strategic tile-placement board game.",
    "category": "STRATEGY",
    "minPlayers": 2,
    "maxPlayers": 4,
    "imageUrl": "https://cdn.example.com/games/blokus.png",
    "url": "https://example.com/games/blokus",
    "isActive": true,
    "totalPriceMinor": 1999,
    "totalPriceScale": 2,
    "currencyCode": "EUR"
  },
  "players": [
    {
      "id": "11111111-2222-3333-4444-555555555555",
      "playerId": "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee",
      "username": "alice",
      "isHost": true,
      "joinedAt": "2025-01-15T19:21:04Z"
    }
  ],
  "sessions": []
}
```

---

### **POST `/api/lobby/{lobbyId}/start`**

**Response**

```json
{
  "id": "7c8a2f13-dbb3-45b9-9d89-99fbd3e1e123",
  "status": "IN_SESSION",
  "sessions": [
    {
      "id": "c88356b3-fd32-4f8a-a545-0a0eb2f6a123",
      "startedAt": "2025-01-15T19:25:00Z",
      "endedAt": null,
      "gameUrl": "https://example.com/games/blokus/play",
      "winner": null,
      "players": [
        {
          "playerId": "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee",
          "username": "alice"
        },
        {
          "playerId": "bbbbbbbb-cccc-dddd-eeee-ffffffffffff",
          "username": "bob"
        }
      ]
    }
  ]
}
```

---

## Game Session API

### Base path: `/api/game-sessions`

---

### **GET `/api/game-sessions/{gameSessionId}`**

**Response**

```json
{
  "id": "c88356b3-fd32-4f8a-a545-0a0eb2f6a123",
  "startedAt": "2025-01-15T19:25:00Z",
  "endedAt": null,
  "gameUrl": "https://example.com/games/blokus/play",
  "winner": null,
  "players": [
    {
      "playerId": "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee",
      "username": "alice"
    },
    {
      "playerId": "bbbbbbbb-cccc-dddd-eeee-ffffffffffff",
      "username": "bob"
    }
  ]
}
```

---

## Purchase API

### Base path: `/api/purchases`

---

### **GET `/api/purchases/{purchaseId}`**

**Response**

```json
{
  "id": "99999999-8888-7777-6666-555555555555",
  "placedAt": "2025-01-10T14:22:00Z",
  "orderStatus": "PENDING",
  "totalPriceMinor": 1999,
  "totalPriceScale": 2,
  "currencyCode": "EUR",
  "gameId": "f3c2c8a1-9c0e-4da1-8b54-3b1f3a1d9123",
  "playerId": "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee"
}
```

---

## Friendship API

### Base path: `/api/friendships`

---

### **GET `/api/friendships/{friendshipId}`**

**Response**

```json
{
  "id": "12121212-3434-5656-7878-909090909090",
  "sender": {
    "id": "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee",
    "username": "alice"
  },
  "receiver": {
    "id": "bbbbbbbb-cccc-dddd-eeee-ffffffffffff",
    "username": "bob"
  },
  "status": "PENDING",
  "invitedAt": "2025-01-08T18:00:00Z",
  "connectedAt": null
}
```

---

## Notification API

### Base path: `/api/notifications`

---

### **GET `/api/notifications/me`**

**Response**

```json
[
  {
    "id": "abcdefab-cdef-abcd-efab-cdefabcdefab",
    "playerId": "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee",
    "type": "FRIEND_REQUEST",
    "message": "Bob sent you a friend request.",
    "read": false,
    "createdAt": "2025-01-18T10:30:00Z"
  }
]
```

---

## Player API

### Base path: `/api/players`

---

### **GET `/api/players`**

**Response**

```json
{
  "id": "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee",
  "username": "alice",
  "email": "alice@example.com",
  "firstName": "Alice",
  "lastName": "Smith",
  "birthDate": "1998-04-12",
  "country": "BE",
  "gender": "FEMALE",
  "libraryId": "dddddddd-eeee-ffff-aaaa-bbbbbbbbbbbb"
}
```

---

### **GET `/api/players/me/notifications`**

**Response**

```json
{
  "turnNotificationInGame": true,
  "friendRequestNotificationInGame": true,
  "friendRequestNotificationEmail": false
}
```

---

## Chat API

### Base path: `/api/chat`

---

### **POST `/api/chat`**

**Response**

```json
{
  "conversationId": "feedfeed-dead-beef-cafe-babecafebabe",
  "answer": "Blokus is a strategic board game where players place tiles to cover as much area as possible."
}
```

---

## Keycloak Webhook API

### Base path: `/api/keycloak`

---

### **POST `/api/keycloak/events`**

**Response**

```json
{}
```

---
