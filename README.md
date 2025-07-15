# Scribble Dash

This repository contains the requirements and specifications for **Scribble Dash** Milestones 1 and 2.

---

## Milestone 1: Pure Creativity

**Goal:** No app variants – just pure, unfiltered creativity!

> Unleash your inner artist! 🎨 Draw freely on a canvas, with undo/redo like a true digital Picasso.

### Icons

* Use Material Design icons or the provided SVGs (from mockups).

### Technical Requirements

#### Home Screen

* **App title** at top‑left.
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

* **Close icon** at top‑right (tap: return to HomeScreen)
* **Content** centered (slightly top‑offset):

  * **Title:** “Start drawing!”
  * **Subtitle:** “Choose a difficulty setting”
* **Options row** (tap any to proceed):

  * **Beginner**
  * **Challenging**
  * **Master**

#### Draw Screen

* **Close icon** top‑right (tap: return to HomeScreen)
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


## Milestone 2: Skill and Precision

**Goal:** No app variants – just pure skill and precision!

> Time to level up! 🔥 Build full flow for **One Round Wonder**: load reference images, implement accuracy algorithm.

### Setup

* On launch, load all SVG drawing resources into path lists.
* Cache loaded resources (skip reload if already done).

### Path Comparison Algorithm

1. **Stroke‑width adjustment**

   * Multiply reference stroke by difficulty factor:

     * Beginner → 15× user
     * Challenging → 7×
     * Master → 4×
2. **Normalize both drawings**:

   * Compute bounding boxes
   * Inset by half stroke‑width (plus extra inset for user)
   * Offset to (0, 0)
   * Scale to canvas size (preserve aspect ratio)
3. **Bitmap render**:

   * Draw normalized paths to transparent bitmaps
4. **Pixel comparison**:

   * Ignore transparent pixels in both
   * Count visible user pixels
   * Count matched pixels (non‑transparent in both)
5. **Coverage %** = matched / visible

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

* Beginner → 15× default
* Challenging → 7×
* Master → 4×

### Scoring Formula

* **Coverage** = matched / visible × 100
* **Length penalty**:

  * If userLength < 70% exampleLength:
    `penalty = 100 - (userLength/exampleLength*100)`
  * Else 0
* **Final Score** = clamp( coverage - penalty, 0, 100 )

| Example | Coverage | Penalty | Final |
| :-----: | :------: | :-----: | :---: |
| Perfect |   100%   |   40%   |  60%  |
|  Short  |   100%   |    0%   |  100% |
|  Under  |    85%   |   35%   |  50%  |
|   Over  |    65%   |    0%   |  65%  |

### Results Screen

* **Close icon** → Home
* Show user vs example drawings (rotated)
* Display **accuracy %** and **rating**
* **Try Again** → restart at Difficulty Selection
* Back navigation: as specified in flow

### Ratings & Feedback

|  Rating | Score Range |
| :-----: | :---------: |
|   Oops  |   0 – 39%   |
|   Meh   |   40 – 69%  |
|   Good  |   70 – 79%  |
|  Great  |   80 – 89%  |
| Woohoo! |  90 – 100%  |


### Hints & Resources

* Parsing SVGs: use **XMLPullParser** & **PathParser**
* Matrices for transform: `Path.transform(matrix)`
---

*Generated from Milestone 1 and 2 requirement documents.*

# ScribbleDash

A Compose-based Android drawing game demonstrating clean architecture, MVVM with StateFlow, Hilt DI, and a custom drawing comparison pipeline.

---
## App Design Principles and Architecture
## Features

1. **MVVM with StateFlow**  
   - ViewModels manage UI state with `MutableStateFlow` and expose a public `StateFlow` for Composables to observe (e.g., `HomeViewModel`).  
   - UI events are modeled as sealed interfaces (e.g., `DrawingActionUiEvent`) for explicit action handling.

2. **Jetpack Compose UI**  
   - Declarative screens: `HomeScreen`, `DifficultySelectionScreen`, `DrawScreen`.  
   - Screens consume state flows, dispatch events to ViewModels, and leverage Material3 components.  
   - Example: `DrawScreen` uses `Scaffold`, `TopAppBar`, and bottom action components to drive the drawing flow.

3. **Hilt Dependency Injection**  
   - Annotated with `@HiltAndroidApp` and configured via Hilt modules.  
   - Provides singletons like `AssetDrawingsRepository` and `DrawingComparer` in `AppModule`.

4. **Clean Separation of Layers**  
   - **Presentation Layer**  
     - Composables and ViewModels live under `features/<screen>/presentation` and `features/<screen>/viewmodel`.  
   - **Domain Layer**  
     - Drawing comparison logic in `Comparator` and utilities (e.g., `PathNormalizer`).  
   - **Data Layer**  
     - `DrawingsRepositoryInterface` abstracts SVG asset access; implemented by `AssetDrawingsRepository`.

5. **Navigation**  
   - Centralized in `NavigationRoot` with a `NavHost`.  
   - Manages routes for Home, Difficulty, and Draw screens.  
   - `Draw` screen accepts a `difficulty` argument to configure comparison logic.

6. **Drawing Comparison Pipeline**  
   - Normalizes user strokes and example paths.  
   - Renders both to bitmaps, computes pixel coverage, and returns an accuracy percentage.  
   - Keeps scoring logic independent of UI.

7. **Theming and Reusable Components**  
   - Core theme in `core/theme`: color schemes, typography, and `ScribbleDashTheme`.  
   - Shared Composables (e.g., `CustomTopAppBar`, `GradientBackground`) for consistent styling.

8. **Single-Module Gradle Setup**  
   - One `:app` module using Kotlin DSL (`build.gradle.kts`).  
   - Enables Compose, Hilt, and other libraries; declares dependencies and SDK versions.

9. **Extendibility**  
   - Organized package structure:  
     ```
     features/
       └── <screen>/
           ├── components/
           ├── presentation/
           ├── state/
           └── viewmodel/
     ```  
   - Domain utilities under `difficultyscreen/domain/drawing/utils` for easy testing and reuse.


