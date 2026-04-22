# Hermes Phone App — Implementation Plan

**Goal:** Build a native Android APK (Kotlin + Jetpack Compose) for Pixel 10 Pro Fold that serves as a physical, analog-feeling command center for Hermes bridges.

**Architecture:** FastAPI backend (Hermes Phone API on :5050) → Kotlin frontend (APK). All state read from existing Hermes files. No separate database.

**Tech Stack:** Kotlin 1.9, Jetpack Compose, Material You (overridden), Retrofit/OkHttp, Kotlinx Serialization, Room (cache only), DSEG7, JetBrains Mono, IBM Plex Sans Condensed.

**Aesthetic:** Cassette-futurism / Teenage Engineering. Hard shadows, mechanical buttons, 3D card flips, 8-bit audio clicks, haptic thuds, LED status dots. NO ripples. NO gradients. `steps()` animations only.

---

## Directory Structure

```
~/projects/hermes-phone/
├── PLAN.md                    (this file)
├── api/                       # FastAPI backend
│   ├── hermes_phone_api.py
│   ├── requirements.txt
│   └── run.sh
└── android/                   # Android Studio project
    ├── build.gradle.kts
    ├── settings.gradle.kts
    └── app/
        ├── build.gradle.kts
        └── src/main/
            ├── AndroidManifest.xml
            ├── java/com/hermes/phone/
            │   ├── MainActivity.kt
            │   ├── HermesPhoneApp.kt
            │   ├── data/
            │   │   ├── api/
            │   │   │   ├── HermesApiService.kt
            │   │   │   └── RetrofitClient.kt
            │   │   ├── model/
            │   │   │   ├── Agent.kt
            │   │   │   ├── Session.kt
            │   │   │   ├── Task.kt
            │   │   │   ├── Skill.kt
            │   │   │   ├── MemoryFile.kt
            │   │   │   ├── CronJob.kt
            │   │   │   ├── CostReport.kt
            │   │   │   ├── ActivityEvent.kt
            │   │   │   ├── BridgeStatus.kt
            │   │   │   └── SystemStatus.kt
            │   │   └── local/
            │   │       ├── AppDatabase.kt
            │   │       └── CacheDao.kt
            │   ├── ui/
            │   │   ├── theme/
            │   │   │   ├── Color.kt
            │   │   │   ├── Type.kt
            │   │   │   ├── Shape.kt
            │   │   │   └── Theme.kt
            │   │   ├── components/
            │   │   │   ├── BrutalButton.kt
            │   │   │   ├── BrutalCard.kt
            │   │   │   ├── BrutalPanel.kt
            │   │   │   ├── StatusLed.kt
            │   │   │   ├── FlipCard.kt
            │   │   │   ├── DockButton.kt
            │   │   │   ├── AudioClickHelper.kt
            │   │   │   ├── HapticHelper.kt
            │   │   │   ├── SilkscreenLabel.kt
            │   │   │   ├── SevenSegmentDisplay.kt
            │   │   │   └── CrtSubPanel.kt
            │   │   ├── navigation/
            │   │   │   ├── HermesNavHost.kt
            │   │   │   └── PaneDestination.kt
            │   │   └── panes/
            │   │       ├── NexusPane.kt
            │   │       ├── CrewPane.kt
            │   │       ├── CommPane.kt
            │   │       ├── DeckPane.kt
            │   │       ├── ShellPane.kt
            │   │       ├── OpsPane.kt
            │   │       ├── ModsPane.kt
            │   │       ├── MindPane.kt
            │   │       ├── ClockPane.kt
            │   │       ├── FuelPane.kt
            │   │       ├── SignalPane.kt
            │   │       └── GridPane.kt
            │   └── viewmodel/
            │       ├── NexusViewModel.kt
            │       ├── CrewViewModel.kt
            │       ├── CommViewModel.kt
            │       ├── DeckViewModel.kt
            │       ├── ShellViewModel.kt
            │       ├── OpsViewModel.kt
            │       ├── ModsViewModel.kt
            │       ├── MindViewModel.kt
            │       ├── ClockViewModel.kt
            │       ├── FuelViewModel.kt
            │       ├── SignalViewModel.kt
            │       └── GridViewModel.kt
            └── res/
                ├── raw/
                │   └── click_sound.wav    # 8-bit 800Hz square wave, 30ms
                ├── values/
                │   └── strings.xml
                └── xml/
                    └── network_security_config.xml
```

---

## PHASE 0: Hermes Phone API (FastAPI Backend)

This is the FOUNDATION. The Android app cannot function without this.

### Task 0.1: Scaffold FastAPI project

**Files:**
- Create: `~/projects/hermes-rack/phone-api/requirements.txt`
- Create: `~/projects/hermes-rack/phone-api/hermes_phone_api.py`
- Create: `~/projects/hermes-rack/phone-api/run.sh`

**requirements.txt:**
```
fastapi>=0.104.0
uvicorn[standard]>=0.24.0
pydantic>=2.5.0
python-multipart>=0.0.6
```

**Step 1: Create requirements file**
**Step 2: Install deps** → `python3 -m pip install -r requirements.txt`
**Step 3: Create minimal hermes_phone_api.py**
**Step 4: Run** → `uvicorn hermes_phone_api:app --host 0.0.0.0 --port 5050 --reload`
**Step 5: Test** → `curl http://localhost:5050/health` → expect `{"status":"ok"}`
**Step 6: Test** → `curl http://localhost:5050/api/status` → expect bridge status JSON

### Task 0.2: Implement /api/agents endpoint

**Reads:** `~/.hermes/skills/` directory listing, `~/.hermes/memory/`
**Returns:** JSON array of agent objects with name, role, status, model, lastHeartbeat

### Task 0.3: Implement /api/sessions endpoint

**Reads:** Hermes sessions.db or in-memory Hermes state
**Returns:** Active sessions with token usage, model, cost

### Task 0.4: Implement /api/tasks endpoint

**Reads:** Hermes todo system or local JSON file synced with Hermes
**Returns:** Kanban columns with tasks (id, title, status, assignee, priority, source)
**POST:** Create/update task

### Task 0.5: Implement /api/skills endpoint

**Reads:** `~/.hermes/skills/` directory
**Returns:** Installed skills with metadata (name, version, category, description)

### Task 0.6: Implement /api/memory endpoint

**Reads:** `~/.hermes/memory/` directory tree
**Returns:** File tree with paths, sizes, modified times
**GET /api/memory/{path}:** Returns file content

### Task 0.7: Implement /api/cron endpoint

**Reads:** Hermes cronjob system
**Returns:** Scheduled jobs with next run time, last run, status
**POST /api/cron/{id}/trigger:** Manual trigger

### Task 0.8: Implement /api/bridge/browser/screenshot endpoint

**Proxies to:** Perplexity bridge @ :4050
**Returns:** Base64 JPEG or PNG of current browser viewport
**POST:** Send click coordinates, key input, or navigation URL

### Task 0.9: Implement /api/bridge/cli/tmux endpoint

**Proxies to:** CLI bridge @ :4040
**Returns:** Latest tmux pane output (text)
**POST:** Send command to execute

### Task 0.10: Implement SSE /api/events endpoint

**Streams:** Real-time events from all bridges (task completion, agent heartbeat, cost accumulation)
**Format:** `data: {"event":"agent_completed","agent":"codex-main","duration":123}`
**Keepalive:** Every 3 seconds

---

## PHASE 1: Android Project Scaffold

### Task 1.1: Initialize Android project with Gradle

**Because:** Android Studio IDE is NOT available in WSL CLI, we create the project structure manually.

**Files:**
- Create: `~/projects/hermes-phone/android/settings.gradle.kts`
- Create: `~/projects/hermes-phone/android/build.gradle.kts`
- Create: `~/projects/hermes-phone/android/app/build.gradle.kts`
- Create: `~/projects/hermes-phone/android/app/src/main/AndroidManifest.xml`

**Step 1: Create directory tree**
**Step 2: Write gradle files** (Kotlin DSL, Compose dependencies, Retrofit, Room)
**Step 3: Write AndroidManifest** (permissions: INTERNET, ACCESS_NETWORK_STATE, RECORD_AUDIO)
**Step 4: Verify** `gradle wrapper` downloads (if gradle available)

### Task 1.2: Implement Cassette-Futurism Theme

**Files:**
- Create: `android/app/src/main/java/com/hermes/phone/ui/theme/Color.kt`
- Create: `android/app/src/main/java/com/hermes/phone/ui/theme/Type.kt`
- Create: `android/app/src/main/java/com/hermes/phone/ui/theme/Shape.kt`
- Create: `android/app/src/main/java/com/hermes/phone/ui/theme/Theme.kt`

**Colors (locked):**
- `--bone`:       `#E8DFC8`
- `--paper`:      `#F1E8D0`
- `--paper-dim`:  `#DCD2B4`
- `--graphite`:   `#2B2A28`
- `--slate`:      `#6B6A66`
- `--line`:       `#C8BFA6`
- `--line-dim`:   `#B8AF93`
- `--signal`:     `#E8572C` (TE signal-orange)
- `--signal-dim`: `#B8431F`
- `--amber`:      `#D89B2A`
- `--teal`:       `#5B8A8A`
- `--phosphor`:   `#5FA860`
- `--crt-bg`:     `#0E1A12`

**Typography:**
- JetBrains Mono (code, data, hero numbers)
- IBM Plex Sans Condensed (labels, buttons, titles)

**Step 1: Define color constants**
**Step 2: Define typography (type-safe Compose)**
**Step 3: Create MaterialTheme override (dark/light both disabled, custom theme)**
**Step 4: Write test verifying theme colors** → run `./gradlew test`
**Step 5: Commit**

### Task 1.3: Implement Core UI Components (Library)

Each component follows TDD: write Compose Preview test first, run and see failure, then implement.

**Task 1.3.1: BrutalButton**
- Hard offset shadow (4dp black behind)
- On press: translate(2dp, 2dp), shadow collapses to 0dp
- No ripple (indication = null)
- **TEST:** Press and verify offset change

**Task 1.3.2: StatusLed**
- 8dp circle, colored fill
- Pulsing animation: infinite `steps(6)` opacity/scale
- Off state: recessed dark dot with inset shadow
- **TEST:** Verify pulse animation runs and color changes

**Task 1.3.3: BrutalPanel**
- Shadow layer behind at offset
- Content box with bone fill, 2dp solid black border
- **TEST:** Measure offset equals shadow size

**Task 1.3.4: BrutalCard**
- Like BrutalPanel but smaller shadow, hover offset lift
- Content padding
- **TEST:** Verify shadow size and border thickness

**Task 1.3.5: FlipCard**
- `rotationY` animation (0 → 180 degrees)
- `cameraDistance` for 3D perspective
- Front/back content swap at 90 degrees
- **TEST:** Verify rotation completes and content swaps

**Task 1.3.6: DockButton**
- 48x48dp square (not rounded)
- Icon in JetBrains Mono
- LED status dot below (pulsing if active)
- Selected state: shadow gone, button inset
- **TEST:** Verify selected presses in

**Task 1.3.7: AudioClickHelper**
- SoundPool with raw click_sound.wav (8-bit 800Hz square wave, 30ms)
- `play()` function callable from any composable
- **TEST:** Verify play() does not crash

**Task 1.3.8: HapticHelper**
- `performClickHaptic()` — `HapticFeedbackConstants.CONFIRM`
- **TEST:** Verify haptic occurs

**Task 1.3.9: SevenSegmentDisplay**
- Custom draw using Canvas
- DSEG7-style digit rendering
- `steps(4)` transition between digits
- **TEST:** Verify digit draws correctly

---

## PHASE 2: Main Shell + Navigation

### Task 2.1: HermesNavHost + MainActivity

**Files:**
- Create: `MainActivity.kt`
- Create: `HermesPhoneApp.kt` (root composable)
- Create: `HermesNavHost.kt`

**Features:**
- Bottom dock with 12 pane buttons (see full spec)
- Status bar at top: Hermes name, bridge health LEDs, LAN indicator
- Central content area switches between panes
- Universal input bar at bottom
- **TEST:** Verify all 12 panes are reachable from dock

### Task 2.2: Foldable WindowManager Integration

**Features:**
- Jetpack WindowManager `WindowInfoTracker`
- Folded → single pane
- Unfolded → two-pane split (configurable pairings)
- Half-folded → tent mode (bottom = input, top = viewport)
- **TEST:** Verify layout changes with window size

---

## PHASE 3: NEXUS (Dashboard) Pane

### Task 3.1: Dashboard Overview

**Features:**
- Active agents count (hero number in DSEG7)
- Token burn today
- Cost today
- Bridge health mini-gauges (CLI 4040, Perplexity 4050, API 5050)
- Activity sparkline (last 24h)
- Recent events list (last 5)
- **TEST:** Verify all data fields populate from API

### Task 3.2: Pull System Status from API

**ViewModel:**
- `NexusViewModel` collects status via Retrofit
- Updates every 5 seconds
- Error state: amber LED + retry button
- **TEST:** Mock API response, verify ViewModel state updates

---

## PHASE 4: CREW (Agent Hub) Pane

### Task 4.1: Agent Roster

**Features:**
- Scrollable vertical list of agents
- Each row: voxel avatar placeholder, name, role, model badge, status LED
- Tap → detail sheet with session history + token usage
- **TEST:** Verify agent list renders with correct count

### Task 4.2: Agent Detail Sheet

**Features:**
- Bottom sheet with agent metadata
- Session history list
- Token usage sparkline
- Memory files shortcut
- **TEST:** Verify tap opens detail

---

## PHASE 5: COMM (Chat) Pane

### Task 5.1: Chat Interface

**Features:**
- Message bubbles (user right/Hermes left)
- Model switcher dropdown in header
- Voice input (hold 🎙 to record)
- File attach button
- Streaming response indicator (Braille spinner using `steps()`)
- **TEST:** Verify message input triggers API call

### Task 5.2: Multi-Model Switcher

**Features:**
- Dropdown of available models
- Switch mid-conversation without losing context (API handles)
- **TEST:** Verify switch sends correct model param

---

## PHASE 6: DECK (Browser) Pane

### Task 6.1: Live Browser Viewport

**Features:**
- Image display from `/api/bridge/browser/screenshot` (poll every 2s)
- URL bar
- Forward/back
- Tap screenshot → send click coordinates via API
- **TEST:** Verify image loads and refreshes

---

## PHASE 7: SHELL (Terminal) Pane

### Task 7.1: Terminal Feed

**Features:**
- Scrollable text output (last 500 lines)
- ANSI color code rendering (parse escape sequences)
- Command input bar at bottom
- History (up arrow)
- **TEST:** Verify command sends to API and response displays

---

## PHASE 8: OPS (Tasks/Kanban) Pane

### Task 8.1: Kanban Board

**Features:**
- 5 columns: Backlog, In Progress, Review, Done, Icebox
- Drag cards between columns (Compose Draggable)
- Tap card → detail panel
- Floating `+` button → new task
- **TEST:** Verify drag updates task status via API

### Task 8.2: Task Detail Panel

**Features:**
- Title, description, assignee
- Duration tracking
- Source tag (CLI/Perplexity/Hermes)
- Resources/deliverables list
- Comments thread
- **TEST:** Verify detail loads from task ID

### Task 8.3: Auto-Populate from Bridge Webhooks

**Features:**
- When CLI bridge starts a task, auto-create card in "In Progress"
- When task completes, move to "Done" with duration
- Error → "Review" column
- **TEST:** Verify webhook handler creates task

---

## PHASE 9: MIND, MODS, CLOCK, FUEL, SIGNAL, GRID Panes

### Task 9.1: MIND (Memory Browser)
- File tree navigator
- Full-text search (room FTS local copy)
- Markdown/code preview
- Edit + save

### Task 9.2: MODS (Skills Hub)
- Grid of installed skills
- Available skills list
- Install/uninstall (POST to API)

### Task 9.3: CLOCK (Cron Manager)
- Visual timeline horizontal scroll
- Run history
- Manual trigger
- Natural language input

### Task 9.4: FUEL (Costs)
- Donut chart (per-model split)
- Line chart (7-day trend)
- Agent leaderboard
- Monthly projection

### Task 9.5: SIGNAL (Activity Feed)
- Reverse-chronological event list
- Filter: all/agents/tasks/errors/completions
- Search
- Tap event → jump to related pane

### Task 9.6: GRID (3D Deck) — **V2 ONLY**
- Compose Canvas pseudo-3D isometric
- Voxel avatars at desks
- Pulsing green for active agents
- Tap avatar → jump to agent detail

---

## PHASE 10: Build + Install APK

### Task 10.1: Gradle Release Build
**Command:** `./gradlew assembleRelease`
**Output:** `app/build/outputs/apk/release/app-release.apk`

### Task 10.2: Sign APK with Debug Keystore (or user-provided)
**Command:** `jarsigner -verbose -sigalg SHA1withRSA -digestalg SHA1 -keystore ~/.android/debug.keystore app-release.apk androiddebugkey`

### Task 10.3: ADB Install to Pixel 10 Pro Fold
**Command:** `adb install -r app-release.apk`
**Requires:** USB debugging enabled, ADB authorized

---

## Testing Strategy (TDD on Every Task)

Every task above follows this pattern:

1. **RED:** Write failing test (Compose test via `createComposeRule()`)
2. **VERIFY RED:** Run test → observe failure
3. **GREEN:** Write minimal implementation
4. **VERIFY GREEN:** Run test → observe pass
5. **REFACTOR:** Clean up, run full suite → all pass
6. **COMMIT:** `git commit -m "feat|test|refactor: [task name]"`

---

## Commit Convention

```
feat: [pane/task] — [description]
test: [pane/task] — [test description]
refactor: [pane/task] — [description]
docs: [description]
```
