# HomePlate

> Cook with what you have. A recipe app that matches recipes to the ingredients already in your kitchen.

HomePlate is an Android app built in Kotlin that helps home cooks discover what they can make right now based on their pantry. Users can browse curated recipes, track their ingredients, follow a focused step-by-step cook mode, and share their own recipes with the community.

---

## Features

| Feature | Description |
|---|---|
| **Pantry tracking** | Add ingredients you have at home, organized by category (vegetables, dairy, spices, etc.) |
| **Match score** | Every recipe shows how well it matches your pantry. Home feed is sorted by match percentage |
| **Recipe details** | Hero image, ingredients list, step-by-step instructions, time and servings info |
| **Cook Mode** | Focus mode with one step at a time, segmented progress dots, next-step preview, and screen-stay-awake while cooking |
| **Community** | Share your own recipes with optional photo. Recipes uploaded by other users appear in the Community tab |
| **Favorites** | Save recipes you love to your profile |
| **Firebase Auth** | Email/password signup and login |

---

## Screenshots

Add screenshots here once you've taken them. Suggested:
- Home page (hero band with serif title + recipe cards)
- Recipe detail (with sticky Cook Mode button)
- Cook Mode (segmented dots + step number)
- Pantry
- Community

---

## Tech Stack

| Layer | Choice |
|---|---|
| **Language** | Kotlin |
| **Min SDK** | 26 (Android 8.0 Oreo) |
| **Target SDK** | 36 |
| **Architecture** | MVVM (ViewModel + LiveData) |
| **UI** | ConstraintLayout, View Binding, Material Components |
| **Lists** | RecyclerView + ListAdapter + DiffUtil |
| **Navigation** | Navigation Component (single-Activity, nav graph) |
| **Image loading** | Coil |
| **Backend** | Firebase Authentication, Cloud Firestore, Cloud Storage |
| **Build** | Gradle Kotlin DSL + version catalog |

---

## Architecture

HomePlate follows the **MVVM** pattern:

```
┌─────────────────┐      ┌──────────────────┐      ┌──────────────────┐
│    Fragment     │ ───▶ │    ViewModel     │ ───▶ │    Repository    │
│  (UI + events)  │ ◀─── │ (state, LiveData)│ ◀─── │   (Firestore)    │
└─────────────────┘      └──────────────────┘      └──────────────────┘
```

- **Fragments** are dumb — they observe LiveData and forward user events
- **ViewModels** hold UI state and survive configuration changes (rotation, theme switch)
- **Repository** (`RecipeRepository`) wraps Firestore calls and seeds initial data
- **LiveData** observers auto-unsubscribe via `viewLifecycleOwner` — no memory leaks

---

## Project Structure

```
app/src/main/java/com/homeplate/app/
├── MainActivity.kt              # Hosts NavController + bottom navigation
├── data/
│   ├── model/                   # Recipe, PantryItem (data classes)
│   └── repository/              # RecipeRepository (Firestore wrapper + seed data)
└── ui/
    ├── auth/                    # LoginFragment + AuthViewModel
    ├── home/                    # HomeFragment, HomeViewModel, RecipeAdapter
    ├── pantry/                  # PantryFragment, PantryViewModel, PantryAdapter
    ├── recipe/                  # RecipeDetailFragment, CookModeFragment
    ├── community/               # CommunityFragment, UploadRecipeFragment
    └── profile/                 # ProfileFragment

app/src/main/res/
├── layout/                      # Fragment + item layouts
├── drawable/                    # Vector icons, gradients, custom shapes
├── navigation/                  # nav_graph.xml
├── values/                      # colors, strings, themes
└── menu/                        # bottom_nav_menu.xml
```

---

## Backend (Firebase)

### Cloud Firestore — collections

| Path | Purpose |
|---|---|
| `recipes/{id}` | All recipes (curated + community uploads) |
| `users/{uid}` | Basic user profile (display name, email) |
| `users/{uid}/pantry/{itemId}` | Each user's pantry items |
| `users/{uid}/favorites/{recipeId}` | Each user's favorited recipes |

### Security rules

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    match /recipes/{recipeId} {
      allow read, write: if request.auth != null;
    }
  }
}
```

Pantry and favorites are locked to the owning user. Recipes are readable by any signed-in user; writes are permissive to support community uploads + automatic seeding on first launch.

### Cloud Storage

User-uploaded recipe images are stored at `recipe_images/{timestamp}.jpg`. The download URL is saved in the recipe's Firestore document.

---

## Setup

1. **Clone the repo**
   ```bash
   git clone https://github.com/your-username/homeplate.git
   ```
2. **Open in Android Studio** (Hedgehog or newer recommended)
3. **Connect your own Firebase project**:
   - Create a project at https://console.firebase.google.com
   - Enable Authentication (Email/Password), Firestore, and Storage
   - Download `google-services.json` and place it in `app/`
   - Paste the security rules above into the Firestore Rules tab
4. **Run** on an emulator or device running Android 8.0+

---

## How the pantry match works

Each recipe carries a list of ingredient names. When loading the home page, the app fetches the user's pantry and runs:

```kotlin
fun getMatchPercentage(pantryItems: List<String>): Int {
    val matched = ingredients.count { ingredient ->
        pantryItems.any { pantryItem ->
            pantryItem.contains(ingredient) || ingredient.contains(pantryItem)
        }
    }
    return (matched * 100) / ingredients.size
}
```

Substring matching catches things like "garlic" matching "garlic powder". The match percentage drives the home feed sort order.

---

## Challenges Hit During Development

A few notable bugs worth mentioning:

1. **Firestore `PERMISSION_DENIED` everywhere.** Test-mode security rules expired after 30 days, causing all queries to fail silently. Logcat surfaced the error once I added proper failure handlers. Fix: wrote proper auth-based rules.

2. **Kotlin's `is` prefix bug with Firestore.** A Kotlin property `isCommunity: Boolean` is serialized by Firestore as just `community` (the `is` prefix is stripped). The query `whereEqualTo("isCommunity", true)` was returning 0 results. Fix: query using the actual stored field name (`"community"`).

3. **Race condition in seeding.** `seedRecipesIfNeeded()` and `getRecipes()` ran in parallel on first launch — so the very first user could briefly see an empty list. Acknowledged limitation.

---

## Known Limitations

- **Substring ingredient matching** has false positives (e.g. "salt" matches "salted butter")
- **Recipe writes are permissive** — any signed-in user can create or modify any recipe. Acceptable for a community feature; needs hardening for production
- **No offline-first design** — relies on Firestore's default offline cache
- **English only** — `strings.xml` is set up, but no other locales are added yet
- **No custom splash screen** — uses the Material default
- **No animations** — UI is static (Lottie or ObjectAnimator could be added)

---

## Future Improvements

- Pantry-aware ingredient checklist on the recipe detail screen (green check if you have it)
- Local Room cache for offline-first recipes
- Custom splash screen + Lottie animations
- Dark mode palette
- Hebrew/English internationalization
- Cooking timers integrated with cook mode steps
- Push notifications when followed users upload new recipes

---

## Demo Video

Add link here once recorded.

---

## License

This project was built as a final-year Android course project. Code is for educational reference.
