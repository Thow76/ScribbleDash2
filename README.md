# Scribble Dash

This repository contains the requirements and specifications for **Scribble Dash** Milestones 1 and 2, plus an **App Architecture & Design Guide** to help maintain code quality, consistency, and extensibility.

---

## Milestone 1: Pure Creativity

**Goal:** No app variants – just pure, unfiltered creativity!

> Unleash your inner artist! 🎨 Draw freely on a canvas, with undo/redo like a true digital Picasso.

### Icons

* Use Material Design icons or the provided SVGs (from mockups).

### Technical Requirements

#### Home Screen

* **App title** at top-left.
* **Main content** centered (with top offset):

    * **Title:** “Start drawing!”
    * **Subtitle:** “Select game mode”
    * **Game Mode UI component**:

        * Mode name (left), image (right)
        * Thick green border
        * Tap: navigate to **DrawScreen**
* **Bottom navigation bar**:

    * Home (right)
    * Secondary (left) – unlocked in next milestone

#### One Round Wonder Flow

##### Difficulty Selection Screen

* **Close icon** at top-right (tap: return to HomeScreen)
* **Content** centered (slightly top-offset):

    * **Title:** “Start drawing!”
    * **Subtitle:** “Choose a difficulty setting”
* **Options row** (tap any to proceed):

    * **Beginner**
    * **Challenging**
    * **Master**

##### Draw Screen

* **Close icon** top-right (tap: return to HomeScreen)
* **Canvas**:

    * 1:1 aspect ratio, rounded corners
    * White background, 3×3 grid lines
* **Controls row**:

    * **Undo**

        * Remove last path (max 5; FIFO)
        * Disabled if no paths
    * **Redo**

        * Restore last undone path (max 5)
        * Clears redo stack on new draw
        * Disabled if redo stack empty
    * **Clear Canvas**

        * Remove all paths & redo history
        * Disabled if no paths

### Video Suggestions

* Philipp’s drawing-paths tutorial: [https://youtu.be/Eq1ZgoI\_QPQ?si=Da2vdhbXDjUz3Z3w](https://youtu.be/Eq1ZgoI_QPQ?si=Da2vdhbXDjUz3Z3w)

---

## Milestone 2: Skill and Precision

**Goal:** No app variants – just pure skill and precision!

> Time to level up! 🔥 Build full flow for **One Round Wonder**: load reference images, implement accuracy algorithm.

### Setup

* On launch, load all SVG drawing resources into path lists.
* Cache loaded resources (skip reload if already done).

### Path Comparison Algorithm

1. **Stroke-width adjustment**

    * Multiply reference stroke by difficulty factor:

        * Beginner → 15× user
        * Challenging → 7×
        * Master → 4×
2. **Normalize both drawings**:

    * Compute bounding boxes
    * Inset by half stroke-width (plus extra inset for user)
    * Offset to (0, 0)
    * Scale to canvas size (preserve aspect ratio)
3. **Bitmap render**:

    * Draw normalized paths to transparent bitmaps
4. **Pixel comparison**:

    * Ignore transparent pixels in both
    * Count visible user pixels
    * Count matched pixels (non-transparent in both)
5. **Coverage %** = matched / visible

### Statistics Screen (static)

* **Title:** “Statistics”
* Custom components: number, percentage (max 4 digits), icon + label

### Home Screen (updated)

* Add **Statistics** destination to bottom bar

### One Round Wonder Flow (updated)

#### Preview State

* **Close icon** (tap → Home)
* Show random example SVG (centered, padding)
* **Title:** “Ready, set…”
* **Caption:** “Example”
* Countdown text:

    * “3 seconds left”
    * “2 seconds left”
    * “1 second left”

#### Draw State

* Enable drawing
* Replace **Clear** with **Done** (disabled if no paths)
* Tap **Done** → ResultsScreen

##### Brush sizes for algorithm

* Beginner → 15× default
* Challenging → 7×
* Master → 4×

### Scoring Formula

* **Coverage** = matched / visible × 100
* **Length penalty**:

    * If userLength < 70% exampleLength:
      `penalty = 100 - (userLength/exampleLength*100)`
    * Else 0
* **Final Score** = clamp( coverage - penalty, 0, 100 )

| Example | Coverage | Penalty | Final |
| :-----: | :------: | :-----: | :---: |
| Perfect |   100%   |   40%   |  60%  |
|  Short  |   100%   |    0%   |  100% |
|  Under  |    85%   |   35%   |  50%  |
|   Over  |    65%   |    0%   |  65%  |

### Results Screen

* **Close icon** → Home
* Show user vs example drawings (rotated)
* Display **accuracy %** and **rating**
* **Try Again** → restart at Difficulty Selection
* Back navigation: as specified in flow

### Ratings & Feedback

|  Rating | Score Range |
| :-----: | :---------: |
|   Oops  |   0 – 39%   |
|   Meh   |   40 – 69%  |
|   Good  |   70 – 79%  |
|  Great  |   80 – 89%  |
| Woohoo! |  90 – 100%  |

Full feedback messages are provided in the resources XML.

### Hints & Resources

* Parsing SVGs: use **XMLPullParser** & **PathParser**
* Matrices for transform: `Path.transform(matrix)`
* Bottom-bar navigation guide: [https://www.youtube.com/watch?v=c8XP\_Ee7iqY](https://www.youtube.com/watch?v=c8XP_Ee7iqY)
* Feedback messages XML: located in `res/values/` directory

---

## App Architecture & Design Guide

### 📂 Folder Structure

Organize by feature with clear layer separation, plus a `core/` package for shared concerns:

```
.
├── app/
│   └── build.gradle.kts
├── core/
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Typography.kt
│   │   └── ScribbleDashTheme.kt
│   ├── di/
│   │   ├── NetworkModule.kt
│   │   └── RepositoryModule.kt
│   ├── navigation/
│   │   └── NavigationRoot.kt
│   └── utils/
│       └── Logging.kt
└── features/
    ├── draw/
    │   ├── data/
    │   ├── domain/
    │   ├── presentation/
    │   ├── components/
    │   └── utils/
    ├── preview/
    └── statistics/
```

### 🛠️ MVVM + StateFlow

* **ViewModels** named `XxxViewModel` expose a `StateFlow<UiState>` from a private `MutableStateFlow`.
* **UI state** data classes named `XxxUiState`.
* **UI events** modeled as sealed interfaces:

  ```kotlin
  sealed interface DrawEvent {
    object ClearCanvas : DrawEvent
    data class Submit(val paths: List<Path>) : DrawEvent
  }
  ```
* **Coroutines**: use `viewModelScope`, `catch { … }` and `retryWhen { … }` for error handling.
* **Unit testing** example:

  ```kotlin
  @Test fun `emits loading then data`() = runTest {
    val repo = FakeDrawRepository()
    val vm = DrawViewModel(repo)
    vm.uiState.test {
      assertEquals(initialState.copy(isLoading = true), awaitItem())
      assertEquals(initialState.copy(data = repo.sample()), awaitItem())
      cancelAndIgnoreRemainingEvents()
    }
  }
  ```

### 🔌 Hilt Dependency Injection

* **Modules** in `core/di/`:

  ```kotlin
  @Module
  @InstallIn(SingletonComponent::class)
  object NetworkModule {
    @Provides fun provideRetrofit(): Retrofit = …
  }
  ```
* **Scopes & qualifiers**: use `@Singleton`, custom `@IoDispatcher` qualifiers for coroutine dispatchers.
* **Constructor injection** in ViewModels via Hilt’s Compose integration:

  ```kotlin
  @HiltViewModel
  class DrawViewModel @Inject constructor(
    private val repo: DrawRepository
  ) : ViewModel() { … }
  ```

### 🔄 Clean Separation of Layers

* **Data**: repositories, mappers, DTOs
* **Domain**: use-cases/interactors, business logic
* **Presentation**: ViewModels, Composables (keep each Composable in its own file unless a group truly shares context)
* **Core**: theming, navigation, DI, utilities

### ↔️ Unidirectional Data Flow & SOLID Principles Unidirectional Data Flow & SOLID Principles

* **Unidirectional data flow:** Events flow one-way—UI events are sent to the ViewModel, ViewModel updates `StateFlow`, Composables observe StateFlow and render UI, then generate new events.
* **SOLID principles:**

    * **Single Responsibility:** each class/module has one reason to change.
    * **Open/Closed:** code is open for extension, closed for modification.
    * **Liskov Substitution:** interfaces and implementations are replaceable.
    * **Interface Segregation:** clients depend only on needed methods.
    * **Dependency Inversion:** high-level modules define abstractions, low-level modules implement.

### 🚀 Navigation

* **Centralized** in `NavigationRoot.kt`, hosting a single `NavHost`.
* **Screen definitions** as a sealed class:

  ```kotlin
  sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Draw : Screen("draw/{difficulty}") {
      fun createRoute(diff: String) = "draw/$diff"
    }
    // …
  }
  ```
* **Arguments & deep-links**:

  ```kotlin
  composable(
    route = Screen.Draw.route,
    arguments = listOf(navArgument("difficulty") { type = NavType.StringType })
  ) { backStackEntry → … }
  ```
* **Testing** with `createComposeRule` + `TestNavHostController`.

### 🎨 Theming & Reusable Components

* **Design tokens** in `core/theme/Color.kt` and `Typography.kt`:

  ```kotlin
  val Primary = Color(0xFF1B5E20)
  val OnPrimary = Color.White
  ```
* **Dark mode** support using `isSystemInDarkTheme()`.
* **Shared Composables**:

    * `CustomTopAppBar(title: String, onBack: () → Unit)`
    * `GradientBackground { content() }`
* **Component gallery**: link to Compose Previews in `README.md` or Storybook.

### ⚙️ Gradle & Build Setup

* **Single `:app` module** with Kotlin DSL (`build.gradle.kts`).
* **Version catalog** (`libs.versions.toml`) for dependency management.
* **Build variants** (e.g. `dev`, `prod`) configured via `buildTypes`.
* **CI integration**: run `ktlint`, `detekt`, unit/UI tests on PRs.

### 🧪 Testing Strategy

* **Unit tests** for ViewModels & domain use-cases.
* **Compose UI tests** with `createComposeRule`.
* **Fakes & Mocks**: place in `test/` mirrors of `src/main`.

### 🛡️ Error Handling & Logging

* **Exception flows** bubble up to ViewModel and exposed in `UiState.error`.
* **Logging** via a centralized `Logger.log()` wrapper over Timber/Crashlytics.

### ♿ Accessibility & i18n

* **Content descriptions** on all interactive elements.
* **Strings** in `strings.xml` with comments for translators.
* **Font scaling** tested via `LocalConfiguration`.

### ⚡ Performance Guidelines

* **Lazy lists** (`LazyColumn`/`LazyRow`) for long content.
* **Avoid unnecessary recomposition**: use `remember`, `derivedStateOf`.
* **Bitmap caching** for reference images.

### 🏷️ Release Process

* **Versioning**: follow Semantic Versioning (`MAJOR.MINOR.PATCH`).
* **Changelog**: maintain `CHANGELOG.md` with date-stamped entries.
* **Play Store** pipeline: Git tag → build → staging → production rollout.
