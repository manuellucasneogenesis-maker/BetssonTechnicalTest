# Betsson Live Odds – Android Technical Assignment

An Android application that calculates and displays real-time odds and sell-in times for sporting event bets. This project refactors the legacy codebase into a clean, testable, and maintainable architecture while fulfilling all functional and UI requirements of the technical assignment.

---

## What Was Fixed & Implemented

1. **List Item Sizing (`app/src/main/res/layout/list_item.xml`)**
   - Fixed the issue where each item occupied the full screen height (`match_parent`) by converting the root container to a `MaterialCardView` with `android:layout_height="wrap_content"`, proper margins, and elevation.

2. **Full Bet Information & Remote Image Loading (`ItemAdapter.kt`, `list_item.xml`, `AndroidManifest.xml`)**
   - Displayed **Name (`type`)**, **Sell-In (`sellIn`)**, **Odds (`odds`)**, and **Image (`image`)** in each list item.
   - Added `android.permission.INTERNET` to `AndroidManifest.xml`.
   - Integrated **Coil** (`io.coil-kt:coil`) to asynchronously load, cache, and display remote images with rounded corners and fallback placeholders.

3. **Sorted by `sellIn` (`MainViewModel.kt`)**
   - Bets are automatically sorted in ascending order by `sellIn` (`sortedBy { it.sellIn }`) both on initial load and after every odds update.

4. **Interactive "Update Odds" Button (`activity_main.xml`, `MainActivity.kt`)**
   - Added a bottom-anchored **"Update Odds"** `MaterialButton` in `activity_main.xml` that triggers `updateOdds()`, recalculates all bets, re-sorts them by `sellIn`, and updates the `RecyclerView` via `ListAdapter` and `DiffUtil`.

5. **Clean Code & Architectural Refactoring**
   - **Strategy Pattern for Odds Calculation (`domain/OddsCalculator.kt`):** Replaced the deeply nested legacy `calculateOdds()` conditionals (Gilded Rose specification) with dedicated, single-responsibility strategies implementing `OddsUpdateStrategy`:
     - `StandardBetStrategy`: Decreases `sellIn` by `1`; decreases `odds` by `1` before expiration and by `2` once expired (`sellIn < 0`), floored at `0`.
     - `TotalScoreBetStrategy`: Decreases `sellIn` by `1`; increases `odds` by `1` before expiration and by `2` once expired (`sellIn < 0`), capped at `50`.
     - `NumberOfFoulsBetStrategy`: Decreases `sellIn` by `1`; increases `odds` by `1` (`sellIn >= 11`), by `2` (`sellIn in 6..10`), or by `3` (`sellIn in 0..5`), capped at `50`, and drops to `0` once expired (`sellIn < 0`).
     - `FirstGoalScorerBetStrategy`: Fixed/immutable `sellIn` and `odds`.
   - **MVVM & Repository Pattern (`ui/MainViewModel.kt`, `data/BetRepository.kt`):**
     - Decoupled data retrieval into `BetRepository` (`NetworkBetRepository`).
     - Managed UI state reactively via `StateFlow<List<Bet>>` in `MainViewModel`, collected in `MainActivity` using `repeatOnLifecycle(Lifecycle.State.STARTED)`.
     - Upgraded `ItemAdapter` to `ListAdapter<Bet, ItemAdapter.ViewHolder>` with `DiffUtil.ItemCallback<Bet>` and **ViewBinding**.

---

## Project Structure

```text
app/src/main/java/com/betsson/interviewtest/
├── Bet.kt                     # Immutable-friendly data class representing a Bet
├── ItemAdapter.kt             # ListAdapter with DiffUtil, ViewBinding, and Coil image loading
├── MainActivity.kt            # View layer observing MainViewModel StateFlow
├── data/
│   └── BetRepository.kt       # Data source abstraction and NetworkBetRepository implementation
├── domain/
│   └── OddsCalculator.kt      # Strategy pattern implementation for odds & sell-in rules
└── ui/
    └── MainViewModel.kt       # Lifecycle-aware state holder managing bets and sorting
```

---

## Tech Stack

- **Language:** Kotlin 1.8
- **Architecture:** MVVM + Repository + Strategy Pattern (Clean Architecture layers)
- **Concurrency & Reactive State:** Kotlin Coroutines & `StateFlow`
- **UI:** XML with `ViewBinding`, `ConstraintLayout`, `RecyclerView` (`ListAdapter` + `DiffUtil`), Material Components
- **Image Loading:** [Coil](https://coil-kt.github.io/coil/) 2.2.2
- **Testing:** JUnit 4 (`ExampleUnitTest.kt` covering all strategy rules, 30-cycle legacy parity, and ViewModel sorting)

---

## Build & Run Instructions

### Prerequisites
- **JDK 17** (Gradle 7.5 / Android Gradle Plugin 7.4.2 compatible)
- **Android SDK** (API 33)

### Command Line
Run the debug build and unit test suite using the Gradle wrapper:

```bash
./gradlew assembleDebug testDebugUnitTest
```

### Android Studio
1. Open the root directory in Android Studio.
2. Ensure **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK** is set to **JDK 17**.
3. Sync Project with Gradle Files and run the **`app`** configuration on an emulator or physical device (API 24+).
