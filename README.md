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
