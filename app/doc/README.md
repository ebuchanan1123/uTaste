# uTaste : Developer README
**Project:** SEG2505  
**Team:** 18  
**Deliverable:** 1  
**Authors(GitHub ID):** Amelie Jehanne Lanto(jehanne-lanto); Evan Buchanan(ebuchanan1123); Mathys Bertin(MrFlamesJr Voxel); Nassim Belkhir(CatMan2727)

This document gives a concise overview of the app's code, the main design decisions, where to find things in the repository, and practical steps for adding features or making changes.  
uTaste is an Android app (Java) for a gastronomic restaurant. Multiple users share one device and sign in with one of three roles: Administrator, Chef, or Waiter.

## Build Instructions Steps

1. Download source code from tag "delivrable-1"  
2. Unzip the downloaded source code  
3. Open the second folder "Groupe-18-repo-delivrable-1/Groupe-18-repo-delivrable-1" in Android Studio  
4. Sync Gradle  
5. Run on emulator/device
6. If errors occur, see `app\README.md`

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
2. On Admin Home, tap “Reset Admin Password” → confirm dialog → success toast  
3. Tap “Reset Chef Password” → confirm dialog → success toast  
4. Verify both accounts accept their default passwords after reset

### Test 5: Delete Database (Admin Home)
1. Login as admin  
2. Tap “Delete Database” → confirmation dialog → confirm  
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
- **BaseActivity.java** : Lowest level `AppCompatActivity` subclass. Implements common behavior used by all activities (currently: edge-to-edge support, global touch dispatch that hides the keyboard when clicking outside `EditTexts`).
- **AuthenticationActivity.java** : login screen. Reads credentials, verifies password using Security utils, and routes successful logins via `UserLaunchNavigationHelper`. Uses DataBinding and the authentication layout.
- **LauncherActivity.java** : headless app entry point. Ensures default users exist (admin/chef and waiter for testing), checks SharedPreferences for an already-logged user, and routes to the appropriate role based activity.
- **LoggedInActivity** : abstract base for all role activities. Inflates a shared 'logged-in' base layout that contains the the toolbar and a content frame, wires a `NavHostFragment`, provides a `UserViewModel` scoped to the `Activity`, and sets up the toolbar/profile UI. Concrete activities extend this and only provide their content binding.
- **AdminActivity/ChefActivity/WaiterActivity** : small concrete subclasses of `LoggedInActivity` that provide their Activity Binding (layouts each host their role-specific navigation graph with a `NavHostFragment`). Currently mainly used for organization.

### com.seg2505.uTaste.fragments
- **profile** (`ProfileFragment` + `ProfileViewModel`) : editable user profile. Uses a `ProfileViewModel` to track temporary edits and which fields have changed, exposes apply/revert behavior, and commits changes via the `UserViewModel`.
- **admin** : `AdminFragment` (Admin Home) with cards to manage waiters, reset Admin/Chef passwords (confirmation dialogs), and delete the database (confirmation dialog).  
  **waiters**: `AdminWaitersFragment` lists waiters (sorted by last name, then first name), supports create/edit/delete and “reset waiter password to default”.
- **chef, waiter** : simple Home fragments and placeholder ViewModel classes. These fragments obtain the shared Activity-scoped `UserViewModel` (`requireActivity()`) and bind to simple role-specific home layouts.

### com.seg2505.uTaste.data
- **AppDatabase.java** : RoomDatabase singleton. Declares the database name, the entities (currently just `User`) and TypeConverters (`Converters`, which are used to automatically convert types that aren't compatible with SQL). `getDatabase(context)` returns the singleton instance; `destroyInstance()` closes + clears it (used by `AdminFragment` when deleting DB).
- **User.java** : Room `@Entity` representing a user. Fields: `uid` (PK), `firstName`, `lastName`, `email` (unique index), `passwordHash`, `salt`, `role` (`Role` enum), `createdAt`, `lastModified`, `pfpResId`. Multiple constructors are provided (including `@Ignore` convenience constructors) and helper methods for default password / profile image selection. Includes `resetPwd()` to set a new salt and hash the role’s default password.
- **UserDao.java** : Room `@Dao`. Provides SQL queries (`getAll`, `loadLiveDataByRole`, `loadLiveDataById`, `loadOneByRole`, `loadById`, `findByEmail`, `countUsersWithRoleBlocking`, delete/insert/update).
- **Converters.java** : Room `TypeConverters` for Date↔Long and Role↔String. These converters allow Room to automatically work with `Role` enums and `Date` objects.
- **UserRepository.java** : repository layer that exposes `LiveData` and performs writes on a background executor. Adds helpers:
  - `resetPasswordToDefault(User, cb)` which calls `user.resetPwd()` and persists the change (updates `lastModified`).
  - `getOneByRole(Role, cb)` to fetch Admin/Chef for reset from Admin Home.
- **UserViewModel.java** : `AndroidViewModel` that exposes `LiveData<User> userLiveData`. It uses a `MutableLiveData<Integer>` userId and `Transformations.switchMap` to observe the correct `User` when the observed user id changes. Provides `setUserIdToObserve(uid)` and `update()`/`updateUser()` to persist changes.
- **AdminWaitersViewModel.java** : exposes `LiveData<List<User>>` for waiters, create/update/delete operations, email existence check, and `resetWaiterPassword(User)` which delegates to the repository.

### com.seg2505.uTaste.utils
- **Security.java** : password utilities: salt generation, SHA-256 hashing + Base64 encoding, and verification. Used by `AuthenticationActivity` and `User` entity logic.
- **UserHelpers.java** : helpers for profile pictures and turning `Role` into profile image arrays; provides default passwords per role.
- **UserLaunchNavigationHelper.java** : centralizes `SharedPreferences` storage of logged-in user id and provides navigation helpers to launch the correct `Activity` for a `Role` (`AdminActivity`, `ChefActivity`, `WaiterActivity`). Also contains logout logic (clears prefs and launches `LauncherActivity` with `FLAG_ACTIVITY_CLEAR_TASK`).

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
