# uTaste : Developer README
**Project:** SEG2505  
**Team:** 18  
**Deliverable:** 4
**Authors(GitHub ID):** Amelie Jehanne Lanto(jehanne-lanto); Evan Buchanan(ebuchanan1123); Mathys Bertin(MrFlamesJr Voxel); Nassim Belkhir(CatMan2727)

This document gives a concise overview of the app's code, the main design decisions, where to find things in the repository, and practical steps for adding features or making changes.  
uTaste is an Android app (Java) for a gastronomic restaurant. Multiple users share one device and sign in with one of three roles: Administrator, Chef, or Waiter.

This final deliverable completes the uTaste restaurant management application. 
The app now provides a full workflow: Administrators manage staff, Chefs create recipes with ingredients and nutritional data, and Waiters record sales and track customer feedback.

## Build Instructions Steps

1. Download source code from tag "deliverable-3"  
2. Unzip the downloaded source code  
3. Open the second folder "Groupe-18-repo-deliverable-3/Groupe-18-repo-deliverable-3" in Android Studio  
4. Sync Gradle  
5. Run on emulator/device
6. If errors occur, see `app\README.md`

## Testing the Application

This project includes both unit tests (for business logic) and instrumented tests (for UI).

### Unit Tests (JUnit)

Unit tests validate the application's core logic without needing an Android device. They are located in `app/src/test/`. We have created a suite of tests for the `User` data model (`UserTest.java`) to validate its constructor, data validation, and behavior.

To run the unit tests:
1.  In Android Studio, open the `Project` view.
2.  Navigate to `app/src/test/java/com/seg2505/uTaste/`.
3.  Right-click on the `UserTest.java` file.
4.  Select **Run 'UserTest'**.
5.  The results will appear in the **Run** panel at the bottom.

#### Test Files
- `UserTestCases.java` - 14 tests 
- `RecipeIngredientTest.java` - 10 tests to ensure objects are created correctly
- `IngredientRepositoryTest.java` - 11 tests to ensure data is validated, stored, retrieved, and deleted correctly.
- `NutrionalInfoTest.java` - 5 tests for nutritional info


## Validation Scenario

### Test 1: Admin Login & Waiter Management
1. Launch app  
2. Login as admin (admin@utaste.com / admin_pwd)  
3. Tap “Manage waiters”  
4. Click “Create Waiter”  
5. Enter: First name, Last name, Email (no password field; default is applied automatically)  
6. Email format must be valid and must not already exist; errors keep the dialog open for correction  
7. Verify waiter appears in list (list is sorted by last name, then first name)  
8. Tap an existing waiter to edit first/last name or email; save and verify list updates  
9. Use row actions to delete a waiter (confirmation shown)  
10. Log out  
11. Login as the created waiter with the default password (waiter@utaste.com / waiter_pwd)

### Test 2: Password Change (User Profile)
1. Login as any user  
2. Navigate to Profile  
3. Click “Change Password”  
4. Enter old/new password  
5. Logout and login with new password

### Test 3: Chef and Waiter login
1. Launch app  
2. Login as chef (chef@utaste.com / chef_pwd) or waiter (waiter@utaste.com / waiter_pwd)  
3. Reach role home pages  
4. Features listed (non-active)  
5. Logout

### Test 4: Admin/Chef Password Reset (Admin Home)
1. Login as admin  
2. On Admin Home, tap “Reset Admin Password”, confirm dialog, success toast  
3. Tap “Reset Chef Password”, confirm dialog, success toast  
4. Verify both accounts accept their default passwords after reset

### Test 5: Delete Database (Admin Home)
1. Login as admin  
2. Tap “Delete Database”, confirmation dialog, confirm  
3. App logs out and restarts with a fresh database

### Test 6: Recipe Summaries (Chef)
1. Login as chef  
2. Tap “My Recipe”
3. See the list of recipes
4. Click on the items to expand them
5. Click on Open to see more details and edit

### Test 7: Create Recipe (Chef)
1. Login as chef  
2. Tap “Create Recipe”
3. Edit Title, Description, Add ingredients, Edit image from online or local (click on it)
4. Go back to see the changes in the summary list view.

### Test 8: Ingredients (Chef)
1. Login as chef  
2. Tap "Ingredients" : you will see a list of all the scanned ingredients (at first empty)
3. Add an ingredient with the floating button at the bottom right
4. Scan a product barcode
5. The product info will be fetch automatically form openfoodfacts and the name of the ingredient will be set
6. Edit that name
7. See that the ingredient in the list reflects your changes

### Test 9: Nutritional Facts (Chef)
1. Login as chef  
2. Tap "My Recipes" and go to a recipe that has ingredients (or make a new one and add ingredients with their %)
3. Click on the 'i' icon of ingredients in the list to see their nutrition facts
4. See the bottom of the page where it says Overall Nutrition Facts
5. Edit % of ingredient by clicking on it and see as the nutrition facts change

### Test 10: Delete Recipe (Chef)
1. Login as chef  
2. Tap "My Recipe"
3. Open any recipe
4. Scroll to the bottom
5. Delete it
6. See as it's removed from the list.
- It's important to note that there are 3 sample recipes that will be regenerate each time for testing purposes

### Test 11: Delete Ingredient (Chef)
1. Login as chef  
2. Go to a recipe with ingredients (or add ingredients)
3. Click on the trash can icon next to an ingredient to remove it from the recipe
4. Notice how it's removed form the recipe but still in the app's list of ingredients
5. Confirm this by navigation to the ingredients tab form chef home and seeing that the removed ingredient is still there, as it should.

## Debug Shortcuts (physical device only)
`!! This feature is only for pre-release versions and wont be shipped with the final product !!`
- Shake your device in the authentication activity to have access to a quick and automatic login into any user account.
- Shake your device in the chef activity to generate sample ingredients automatically.
- Shake your device in the admin activity to generate sample waiters.

## Test 12: View Menu (Waiter)
- Login as waiter 
- Tap "View Menu"
- See the list of recipes (need to log in to chef account and create a recipe first)
- Tap on any recipe 
- See recipe details 
- Notice that everything is read-only (no edit options)

## Test 13: Record Sale (Waiter)
- Login as waiter 
- Tap "Record Sale"
- See the list of available recipes 
- Tap on a recipe (or the "Sell" button)
- Select a rating (1-5 stars)
- Add a comment (optional)
- Tap "Submit" then "Confirm"
- See the success message

## Test 14: Sales Report (Waiter)
- Login as waiter 
- Tap "Sales Report"
- See total sales count at the top 
- See each recipe with its sales count and average rating 
- Tap on a recipe to view its reviews 
- See all reviews with: rating, comment, waiter name, and date


## Known Limitations

**Scope:** This deliverable focuses on user authentication and waiter management, Recipe management (Chef) and nutritional information. Sales tracking (Waiter) will be implemented in the future.

## Project layout

- `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties` : top-level Gradle/Kotlin DSL build files
- `app/` : Android application module
    - `app/src/main/java/...` : application source code (packages grouped by feature)
    - `app/src/main/res/` : resources (layouts, drawables, strings)
    - `app/README.md` : project overview and instructions
    - `app/src/` : contains the source code of the project
    - `app/doc/` : documentation for project, including:
                    - the file(s) containing models
                    - the final report
    - `app/test/` : contains the test scripts and test data
    - `app/third-party/` : contains imported artifacts required to build or validate the project
    - `app/demonstrations/` : contains a demonstration video for each deliverable
    - `app/schemas/` : Room/DB auto-generated schema (e.g. `com.seg2505.uTaste.data.AppDatabase/1.json`)

## Main App Structure

This section explains how the pieces of the uTaste app are tied together. It describes the packages, the main Activities and Fragments, the Room database and DAOs, ViewModels / Repositories, navigation graphs, layouts, and custom components. The goal is to help devs understand where to change things and how data and UI flow through the app.

### com.seg2505.uTaste.activities
- **ChefActivity.java** : role container for Chef; extends `LoggedInActivity`, inflates Chef layout, hosts the Chef navigation graph, and reuses the shared toolbar/profile wiring.
- **LauncherActivity.java** : app entry point; ensures default users exist, checks saved session, loads user, and routes to the proper role activity or to authentication via `UserLaunchNavigationHelper`.
- **AuthenticationActivity.java** : login controller; reads credentials, verifies with `Security.verifyPassword`, saves session on success, and launches the role-based activity.
- **LoggedInActivity.java** : abstract base for role activities; inflates the shared shell (toolbar + content frame), provides activity-scoped `UserViewModel`, attaches the role `NavHostFragment`, and wires profile button navigation.
- **BaseActivity.java** : common `AppCompatActivity` base; sets edge-to-edge, centralizes keyboard-dismiss on outside taps, and holds shared activity utilities.
- **AdminActivity.java** : Admin role container; extends `LoggedInActivity`, hosts the Admin navigation graph (Admin Home, Waiter management, etc.), and reuses the shared toolbar/profile UI.
- **WaiterActivity.java** : Waiter role container; extends `LoggedInActivity`, hosts the Waiter navigation graph, and reuses the shared toolbar/profile UI.

### com.seg2505.uTaste.fragments
**profile** 

- **ProfileFragment.java** : profile screen for viewing/editing user info; binds to activity-scoped `UserViewModel`, tracks field edits, shows apply/cancel actions, persists updates via repository, and supports logout or navigation to change-password.
- **ChangePasswordFragment.java** : password change flow; collects old/new/confirm inputs, validates length/match and verifies old password via `Security`, updates salt+hash, and reports errors/success inline.
- **ProfileViewModel.java** : ViewModel for profile editing; mirrors editable fields, tracks per-field changes, exposes `LiveData` flags (e.g., `hasChanges`), and produces the merged `User` on apply.


**admin** 

- **AdminFragment.java** : admin home screen controller; handles navigation to Manage Waiters, shows “Delete Database” confirmation, and provides “Reset Admin Password” / “Reset Chef Password” dialogs that call repository reset-to-default helpers.
- **AdminWaitersViewModel.java** : activity-scoped ViewModel for Admin waiter management; exposes `LiveData<List<User>>` (sorted by last name), create/edit/delete operations, duplicate-email check, and a `resetWaiterPassword(User)` that sets the waiter’s password back to default.
- **AdminViewModel.java** : lightweight, role-scoped ViewModel reserved for future admin features; central place to interface with `UserRepository` from admin UI components.
- **AdminWaitersFragment.java** : UI for managing waiters; hosts the RecyclerView, opens the create/edit dialog with email format + duplicate checks, inserts with default password, and wires row actions (edit/delete) to the ViewModel.
- **WaiterAdapter.java** : RecyclerView adapter for waiter rows; binds name/email and row actions (edit/delete), and sets the profile image via `holder.pfp.setImageResource(user.getPfpResId())`.

**chef**

***chef/adapters***
- **RecipeIngredientsAdapter.java** : RecyclerView adapter for a recipe’s ingredient rows; binds ingredient name and percentage, and exposes callbacks for edit (quantity) and remove actions.
- **OnlineImageAdapter.java** : RecyclerView adapter that renders images from URLs (via image loader) as selectable thumbnails and reports item clicks to the caller.
- **IngredientAdapter.java** : RecyclerView adapter for the ingredient catalog; binds ingredient name/metadata, supports filtering, and emits add/remove/select events.
- **ImageAdapter.java** : Lightweight adapter for displaying a local image gallery (URIs/drawables) with single-selection highlighting and click callbacks.


- **ChefFragment.java** : Chef home screen; presents entry points to recipes, ingredients, and scanning, delegating to the chef navigation graph.
- **ChefViewModel.java** : ViewModel for chef features; coordinates `LiveData` for recipes/ingredients and mediates repository calls.
- **IngredientsListFragment.java** : Fragment showing the ingredient catalog; supports add/edit/delete and integrates with QR scanning when available.
- **QRScannerFragment.java** : Camera/QR code scanner UI; captures a code and returns it to the requester via navigation result callbacks.
- **RecipeAdapter.java** : Adapter for recipe list items; binds title/description/thumbnail and routes item taps to details.
- **RecipeDetailsFragment.java** : Detailed recipe screen; displays fields plus a nested list of ingredients via `RecipeIngredientsAdapter`, with edit/remove actions.
- **RecipesListFragment.java** : Recipe index screen; shows all recipes, supports search/filter and “add new recipe” navigation.
- **RecipeViewModel.java** : ViewModel for recipe data; exposes `LiveData` lists, load-by-id, and CRUD methods used by recipe screens.


**waiter**

- **WaiterFragment.java** : Waiter home fragment; binds to the activity-scoped `WaiterViewModel`, renders the waiter dashboard UI, and wires navigation/actions for waiter features.
- **WaiterViewModel.java** : Activity-scoped ViewModel for the waiter area; exposes `LiveData` for the current waiter and provides helper methods to drive waiter-facing UI logic and data updates.


### com.seg2505.uTaste.data
- **AppDatabase.java** : Room database singleton; declares entities (User, Ingredient, Recipe, RecipeIngredient), type converters, version/schema, and exposes DAOs via `getDatabase(context)` with a single-thread executor.
- **Converters.java** : Room `TypeConverter`s for `Date <-> Long` and `Role <-> String` so entities can persist non-primitive fields cleanly.
- **Ingredient.java** : Room `@Entity` for an ingredient (id, name, qrCode, nutrition fields); includes basic getters/setters and validation helpers.
- **IngredientRepository.java** : Repository layer for ingredients; wraps DAO queries with background executors and exposes `LiveData` reads plus insert/update/delete methods.
- **IngredientViewModel.java** : `AndroidViewModel` exposing `LiveData<List<Ingredient>>` and simple CRUD calls that delegate to `IngredientRepository`.
- **Recipe.java** : Room `@Entity` for a recipe (id, name, description, timestamps); utility accessors for related data via repository/DAO.
- **RecipeIngredient.java** : Join `@Entity` linking recipes to ingredients with a `quantityPercent` field and composite key semantics.
- **RecipeIngredientWithIngredient.java** : POJO for Room relation result combining a `RecipeIngredient` row with its `Ingredient` details for UI/display.
- **RecipeRepository.java** : Repository for recipes and their relations; provides `LiveData` queries, creation/update flows, and helpers to load ingredients per recipe.
- **User.java** : Room `@Entity` for users (uid, first/last name, email, role, password_hash, salt, pfpResId, createdAt, lastModified); includes `resetPwd()` to set salt/hash to the role’s default password and convenience constructors.
- **IngredientDao.java** : Room DAO for `Ingredient`; provides CRUD operations and queries (e.g., getAll, getById/getByName) used by Chef features and recipe composition.
- **RecipeDao.java** : Room DAO for `Recipe`; CRUD + LiveData queries (list, byId), optional name search, and loaders to support details screens.
- **RecipeIngredientDao.java** : DAO for the `RecipeIngredient` join; insert/update/delete links and queries to fetch ingredients per recipe (and/or recipes per ingredient).
- **UserDao.java** : Room DAO for `User`; LiveData/synchronous queries by id/role/email, uniqueness checks, and standard insert/update/delete methods.
- **UserRepository.java** : Repository layer over DAOs; exposes LiveData reads and background writes (Executor), role-based loaders, duplicate-email checks, and “reset password to default” using `Security`/`UserHelpers`.
- **UserViewModel.java** : `AndroidViewModel` exposing activity-scoped `LiveData<User>`; sets observed user id, forwards updates to the repository, and provides convenience user operations for UI layers.

  

### com.seg2505.uTaste.utils
- **Security.java** : password utilities: salt generation, SHA-256 hashing + Base64 encoding, and verification. Used by `AuthenticationActivity` and `User` entity logic.
- **UserHelpers.java** : helpers for profile pictures and turning `Role` into profile image arrays; provides default passwords per role.
- **UserLaunchNavigationHelper.java** : centralizes `SharedPreferences` storage of logged-in user id and provides navigation helpers to launch the correct `Activity` for a `Role` (`AdminActivity`, `ChefActivity`, `WaiterActivity`). Also contains logout logic (clears prefs and launches `LauncherActivity` with `FLAG_ACTIVITY_CLEAR_TASK`).
- **MiscUtils.java** : small static helpers (e.g., show/hide keyboard, dp↔px, safe text checks, quick toasts, and common UI utilities) used across activities/fragments.
- **ShakeDetector.java** : accelerometer-based shake listener utility that registers/unregisters a sensor, applies threshold/debounce logic, and invokes a callback when a shake gesture is detected.


### UI, layouts, and navigation
#### Layouts:
- **res/layout/activity_logged_in_base.xml** : the shared logged-in wrapper used by `LoggedInActivity`. Contains the `Toolbar` (profile image, tv_name) and a `FrameLayout` contentFrame where each `LoggedInActivity` injects its activity-specific binding view.
- **res/layout/activity_admin.xml / activity_chef.xml / activity_waiter.xml** : very small layouts that each host a `NavHostFragment` (`FragmentContainerView`) with app:navGraph pointing to the role-specific navigation graph.
- **res/layout/fragment_admin_home.xml** : Admin Home with cards for “Manage waiters”, “Reset Admin Password”, “Reset Chef Password”, and “Delete Database” (icons aligned to the right before chevrons).
- **res/layout/fragment_admin_waiters.xml** : Admin Waiters list and actions (create/edit/delete/reset password).
- **res/layout/fragment_profile.xml** : full profile screen with `LabeledEditText` fields, profile image, apply/revert buttons, and logout/change-password controls.
- **res/layout/view_labeled_edittext.xml** : small reusable view used by `LabeledEditText`.

#### Navigation graphs (res/navigation):
- `nav_admin.xml / nav_chef.xml / nav_waiter.xml` : each graph has a `startDestination` for the role's Home fragment and includes the shared `ProfileFragment`. A global action `action_global_profileFragment` allows navigation to Profile from the toolbar profile button. Admin graph includes navigation to `AdminWaitersFragment`.

### Custom components and bindings
- **com.seg2505.uTaste.custom.LabeledEditText** : a `LinearLayout` wrapper around the `view_labeled_edittext` merge file. Supports custom attributes (labelText, fieldText, editable, enabledColor, disabledColor). Centralizes UI/behavior for labeled fields and tracks an inner `EditText`.

### Application flow / how it's tied together

1) App start: `LauncherActivity` is launched. It ensures default users exist and checks `SharedPreferences` for a logged user id. If found it loads the `User` from the DB and calls `UserLaunchNavigationHelper.navigateToRoleBasedActivity(...)`, passing the user's uid in the Intent extras.

2) Authentication: when a user authenticates in `AuthenticationActivity`, the password is verified with `Security.verifyPassword`. If successful, `UserLaunchNavigationHelper.saveLoggedInUserId(...)` stores the uid in `SharedPreferences` and `navigateToRoleBasedActivity(...)` launches the correct `LoggedInActivity` subclass for the user's role.

3) Logged in activities: `AdminActivity` / `ChefActivity` / `WaiterActivity` extend `LoggedInActivity` which:  
   - inflates `activity_logged_in_base` (toolbar + content frame), then inflates the concrete activity layout (`ActivityAdminBinding` / `ActivityChefBinding` / `ActivityWaiterBinding`) into the contentFrame.  
   - obtains a `UserViewModel` scoped to the `Activity` and calls `setUserIdToObserve(uid)` with the uid provided in the Intent / savedInstanceState.  
   - sets up the `NavHostFragment` and `NavController` so each role's navigation graph controls which `Fragment` is visible.  
   - the toolbar profile image uses `UserViewModel.userLiveData` to display the current user's name/pfp and the profile button navigates to the `ProfileFragment` via a global navigation action.  
   - Up/back navigation is wired to pop the NavController back stack from role activities.

4) Profile editing: `ProfileFragment` and `ProfileViewModel` provide an edit surface separate from the persisted `User` object. `ProfileViewModel` tracks per-field changes with boolean flags and exposes a `LiveData` `hasAnyChanges` which the `Fragment` uses to show/hide the Apply bar. When the user applies changes, the fragment writes the updated fields back onto the `User` object and calls `userViewModel.updateUser(user)` which delegates to the repository to persist changes asynchronously.

5) Database: `AppDatabase` manages the `Room` instance and `UserDao` exposes queries. `ViewModels`/`Repositories` use `LiveData` for reads so UI components automatically react to changes. All database writes are done off the main thread.

#### Notes
- Go over TODOs - Users currently have a temporary default password in User.getDefaultPassword() (returns "1"); replace this for release. - Some ViewModel classes for Chef/Waiter/Admin are placeholders. Add role-specific logic there as features are implemented.
- Users currently have default passwords defined in `UserHelpers`.  
- Email validation and duplicate checks are performed during waiter creation; the dialog remains open on error for correction.  
- Waiter list is sorted by last name, then first name.  
- Admin Home includes password reset actions for Admin and Chef with confirmation dialogs.  
- Deleting the database shows a confirmation dialog and logs out upon success.
