## Android Kotlin (XML Views) build prompt — DropATrack clone

Copy/paste this entire prompt into your AI coding tool. It instructs the AI to build a **native Android app in Kotlin using XML layouts (no Jetpack Compose)** that replicates DropATrack’s flow and realtime behavior.

---

### Prompt

You are a senior Android engineer and architect. Build a **native Android app in Kotlin** that replicates the existing web app **DropATrack** (collaborative music rooms powered by YouTube) deployed at `https://dropatrack.vercel.app/`.

The goal is to preserve the **same flow and realtime behavior** as the website, while avoiding mobile-browser background playback issues by using a native Android architecture.

#### Non-negotiable UI constraint
- **Do NOT use Jetpack Compose.**
- Build UI with **XML layouts + Fragments/Activities**, using:
  - ViewBinding (preferred) or DataBinding
  - RecyclerView for lists (queue, rooms, search results, users)
  - Material Components (MDC) for modern UI

---

## What you are building (product scope)

### Core flow
- **Home screen**
  - Create room (slug + optional name)
  - List public rooms (active + public)
  - Join by slug/link
- **Room screen**
  - Now playing (title, thumbnail, time/progress)
  - Player controls (prev/play-pause/next, seek bar, volume)
  - Queue list (add/reorder/delete, active item highlight)
  - Tabs (or segmented control):
    - YouTube search (query → results → add)
    - Users list (presence/roles + speaker toggle)
  - **Speaker vs Remote (Listener)** mode must exist and match the web concept:
    - Remote sees realtime state but does not play audio locally
    - Speaker plays audio locally and can control playback state

### Realtime behavior
Everyone in the same room must see, in realtime:
- the same queue ordering and items
- the same current track index
- play/pause state
- playback time / seek changes
- volume changes
- user presence list (at minimum: who is in the room + who is speaker)

---

## Backend + data requirements (must match existing system)

### Use existing deployed API endpoints when possible
Base URL: `https://dropatrack.vercel.app/`

Prefer:
- `GET /api/youtube/search` for YouTube search + duration
- `POST /api/queue/add-external` if it fits the add flow
- `POST /api/queue/shuffle` if shuffle exists in UI

If any endpoint is unsuitable for mobile (CORS isn’t relevant for Android, but auth/limits may be), fall back to direct Supabase operations.

### Supabase is the source of truth (same schema)
Use the existing Supabase project and schema.

**Table `rooms`**
- `id` UUID (PK)
- `slug` TEXT (unique)
- `name` TEXT
- `created_by` TEXT
- `current_song_index` INTEGER
- `current_playback_time` FLOAT (seconds)
- `volume` INTEGER (0-100)
- `is_playing` BOOLEAN
- `is_public` BOOLEAN
- `last_active_at` TIMESTAMPTZ

**Table `queue_items`**
- `id` UUID (PK)
- `room_id` UUID (FK → rooms, cascade delete)
- `youtube_id` TEXT
- `title` TEXT
- `thumbnail_url` TEXT
- `duration_seconds` INTEGER (NOT NULL)
- `added_by` TEXT
- `position` INTEGER
- `played` BOOLEAN

Realtime subscriptions must be enabled for both tables.

### Heartbeat / stale-room compatibility
While inside a room, the app must update `rooms.last_active_at` every **60 seconds**, and also update it on key actions (play/pause/seek/next/add/reorder).

### Identity (no login initially)
Implement anonymous identity:
- Generate a friendly username (Indonesian animal style is fine)
- Store in **DataStore** with a **12-hour expiry**
- Use this name for `created_by` / `added_by` and user list

---

## Android architecture requirements (must compile and run)

### Language / stack
- Kotlin
- Coroutines + Flow
- Hilt for DI
- Retrofit or Ktor (pick one and stay consistent)
- Supabase Kotlin client (DB + Realtime)
- DataStore (Preferences) for identity + app config

### Recommended project structure
- `data/`
  - `remote/` (Supabase + REST API)
  - `dto/`
  - `repository/`
- `domain/`
  - models
  - use cases
- `realtime/`
  - subscriptions
  - sync engine (loop prevention + conflict rules)
- `playback/`
  - foreground service
  - MediaSession integration
  - player controller
- `ui/`
  - activities/fragments
  - viewmodels
  - adapters (RecyclerView)
  - xml layouts

### UI approach (XML)
- `MainActivity` hosts navigation (NavHostFragment recommended)
- Fragments:
  - `HomeFragment`
  - `RoomFragment`
- Room UI can use ViewPager2 + TabLayout for “YouTube / Users” tabs

---

## Playback + background requirement (critical)

### Background-safe playback architecture
Implement playback via:
- **Foreground Service** with a persistent notification
- **MediaSession** + media style notification controls
- Audio focus handling
- Proper lifecycle management (stop service when leaving room or switching remote mode)

Use **AndroidX Media3** for the playback stack and session integration.

### YouTube constraint (must be handled safely)
You must not implement any approach that violates YouTube ToS.
- If official/allowed YouTube playback cannot provide reliable background audio, the app must still:
  - keep realtime state syncing
  - recover/resync when returning to foreground
  - allow “Remote” mode to work flawlessly (UI sync without local audio)
Document limitations and recovery behavior clearly in `README.md`.

### Speaker vs Remote behavior
- **Speaker**
  - plays audio locally (as allowed by source constraints)
  - is the only role allowed to write playback control updates to `rooms`
  - writes: `is_playing`, `current_playback_time`, `current_song_index`, `volume`, `last_active_at`
- **Remote (Listener)**
  - does not play audio locally
  - subscribes to `rooms` and `queue_items` changes and updates UI
  - can become speaker via explicit toggle

---

## Realtime sync engine (must avoid loops/conflicts)

Implement a synchronization layer that:
- Subscribes to:
  - room updates (`rooms` row for the current room)
  - queue changes (`queue_items` for the room)
- Updates UI state from realtime events immediately
- Prevents feedback loops:
  - don’t re-apply/rewind the player if the update originated locally and is already applied
- Conflict strategy:
  - default: **only the local device in speaker mode** can publish playback control writes
  - if simultaneous writes happen, use deterministic “last write wins” behavior and resync to server truth

---

## Features to implement

### Room creation / join
- Create a room with a slug and name
- Join room by slug

### Public rooms list
- Query Supabase for public + active rooms
- Update list in realtime (optional) or periodic refresh

### YouTube search (via deployed API)
- Call `GET https://dropatrack.vercel.app/api/youtube/search?q=<query>`
- Display results (title, thumbnail, duration)
- Add to queue (via Supabase insert or existing API if appropriate)

### Queue management
- Add item to queue with correct `position` ordering
- Delete item
- Reorder via drag-and-drop (ItemTouchHelper)
- Persist new positions to Supabase

### Users list / presence
Implement a simple presence system:
- Track “currently in room” users and who is speaker
- Use Supabase Realtime presence if available; otherwise implement a lightweight approach:
  - broadcast join/leave events over a Realtime channel, with periodic refresh
  - keep a local in-memory list that times out after N seconds without heartbeat

---

## Configuration and secrets (do not hardcode)
- Supabase URL and anon key must be provided via:
  - `local.properties` + Gradle BuildConfig fields, or
  - an untracked `app/src/main/assets/config.json`
- API base URL configurable (default `https://dropatrack.vercel.app/`)
- Do not commit secrets

---

## Deliverables
Produce:
- A complete Android Studio project that builds and runs
- `README.md` explaining:
  - setup steps (Supabase keys)
  - how to run the app
  - speaker vs remote rules
  - background playback behavior and YouTube limitations
  - how realtime sync is implemented
- Minimal tests (unit tests) for:
  - YouTube ID extraction (if implemented)
  - duration formatting
  - sync conflict helper logic

Start by scaffolding the project and implementing the data/realtime layer first, then UI screens, then playback service, then polish and edge cases.

---

## Sequence diagrams (use these to guide implementation)

### Join room + realtime subscriptions + heartbeat

```mermaid
sequenceDiagram
  autonumber
  actor U as User
  participant A as Android App
  participant DS as DataStore
  participant SB as Supabase (DB+Realtime)

  U->>A: Open app
  A->>DS: Load/generate username (12h expiry)
  DS-->>A: username

  U->>A: Join room (slug)
  A->>SB: Select room by slug
  SB-->>A: room row + queue snapshot

  par Subscribe realtime
    A->>SB: Subscribe rooms changes (room_id)
    A->>SB: Subscribe queue_items changes (room_id)
  end

  A->>SB: Start heartbeat (update last_active_at every 60s)
  A-->>U: Render room UI
```

### Speaker play/pause/seek and remote syncing

```mermaid
sequenceDiagram
  autonumber
  actor S as Speaker device
  actor R as Remote device
  participant SP as Speaker App
  participant RP as Remote App
  participant PS as Playback Service (Foreground + MediaSession)
  participant SB as Supabase Realtime

  S->>SP: Tap Play
  SP->>PS: play()
  SP->>SB: Update rooms(is_playing=true, current_playback_time=t, last_active_at=now)
  SB-->>RP: rooms update
  RP->>RP: Update UI (playing=true, time=t)

  S->>SP: Seek to t2
  SP->>PS: seekTo(t2)
  SP->>SB: Update rooms(current_playback_time=t2, last_active_at=now)
  SB-->>RP: rooms update
  RP->>RP: UI seek to t2
```

### Next track + queue coordination

```mermaid
sequenceDiagram
  autonumber
  actor S as Speaker
  participant A as Speaker App
  participant SB as Supabase
  participant C as Other Clients

  S->>A: Tap Next
  A->>SB: Update rooms.current_song_index += 1
  A->>SB: Update rooms.current_playback_time=0, rooms.is_playing=true, last_active_at=now
  SB-->>C: Realtime rooms update (new index)
  C->>C: Update UI now playing
```

---

### Notes for the AI
- Do not use Compose at all.
- Prefer Fragments + ViewModels + XML.
- Keep the web flow as close as possible while respecting Android + YouTube constraints.

