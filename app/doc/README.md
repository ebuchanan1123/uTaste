# uTaste : Developer README
**Project:** SEG2505
**Team:** 18  
**Deliverable:** 1
**Authors(GitHub ID):** Amelie Jehanne Lanto(jehanne-lanto); Evan Buchanan(ebuchanan1123); Mathys Bertin(MrFlamesJr Voxel); Nassim Belkhir(CatMan2727)

This document gives a concise overview of the app's code, the main design decisions, where to find things in the repository, and practical steps for adding features or making changes.
uTaste is an Android app (Java) for a gastronomic restaurant. Multiple users share one device and sign in with one of three roles: Administrator, Chef, or Waiter.
This document gives a concise overview of the app's code, the main design decisions, where to find things in the repository, and practical steps for adding features or making changes.


## Build Instructions Steps

1. Download source code from tag "delivrable-1"
2. Unzip the downloaded source code
3. Open the second folder "Groupe-18-repo-delivrable-1/Groupe-18-repo-delivrable-1" in Android Studio
4. Sync Gradle 
5. Run on emulator/device

## Validation Scenario

### Test 1: Admin Login & Waiter Creation
1. Launch 
2. Login as admin (admin@utaste.com / admin_pwd)
3. Manage waiters
4. Click "Create Waiter"
5. Enter: Waiter / Wait / waiter@utaste.com
6. Verify waiter appears in list
7. Log out 
8. Login as the waiter created with the default password (waiter@utaste.com / waiter_pwd)

### Test 2: Password Change
1. Login as admin
2. Navigate to profile
3. Click "Change Password"
4. Enter old/new password
5. Logout and login with new password

### Test 3: Chef and Waiter login
1. Launch app
2. Login as chef (chef@utaste.com / chef_pwd) or waiter (waiter@utaste.com / waiter_pwd)
3. Home pages
4. Lists available features (non-active)
5. Logout


## Known Limitations

**Scope:** This deliverable focuses on user authentication and waiter management only. Recipe management (Chef), nutritional information, and sales tracking (Waiter) will be implemented in the future.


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

- **LoggedInActivity** : abstract base for all role activities. Inflates a shared 'logged-in' base layout that contains the toolbar and a content frame, wires a ``NavHostFragment``, provides a `UserViewModel` scoped to the `Activity`, and sets up the toolbar/profile UI. Concrete activities extend this and only provide their content binding.

- **AdminActivity/ChefActivity/WaiterActivity** : small concrete subclasses of `LoggedInActivity` that provide their Activity Binding (layouts each host their role-specific navigation graph with a `NavHostFragment`). Currently mainy used for organization.

### com.seg2505.uTaste.fragments
- **profile** (`ProfileFragment` + `ProfileViewModel`) : editable user profile. Uses a `ProfileViewModel` to track temporary edits and which fields have changed, exposes apply/revert behavior, and commits changes via the UserViewModel.

- **admin, chef, waiter** : each has a simple Home fragment (`AdminFragment`, `ChefFragment`, WaiterFragment) and placeholder ViewModel classes. These fragments obtain the shared Activity-scoped UserViewModel (`requireActivity()`) and bind to simple role-specific home layouts. `AdminFragment` includes controls to delete the DB.

### com.seg2505.uTaste.data
- **AppDatabase.java** : RoomDatabase singleton. Declares the database name, the entities (currently just User) and TypeConverters (Converters, which are used to automatically convert types that aren't compatible with sql). `getDatabase(context)` returns the singleton instance; `destroyInstance()` closes + clears it (used by `AdminFragment` when deleting DB).

- **User.java** : Room `@Entity` representing a user. Fields: uid (PK), firstName, lastName, email (unique index), passwordHash, salt, role (Role enum), createdAt, lastModified, pfpResId. Multiple constructors are provided (including `@Ignore` convenience constructors) and helper methods for default password / profile image selection.

        TODO: Add user atrribute validation when editting profile.

- **UserDao.java** : Room `@Dao`. Provides sql queries (getAll, getAllByRole, loadLiveDataById, loadById, findByEmail, countUsersWithRoleBlocking...)

- **Converters.java** : Room `TypeConverters` for _Date to Long_ and _Role to String_. These converters allow Room to automatically work with Role enums and Date objects.

- **UserRepository.java** : a small repository layer that exposes `LiveData` and performs writes with ExecutorService. Called by `UserViewModel` so fragments and activities don't talk directly to DAOs. (It's a pattern recommended by Android Studio documentation)

- **UserViewModel.java** : `AndroidViewModel` that exposes `LiveData<User>` userLiveData. It uses a `MutableLiveData<Integer>` userId and [Transformations.switchMap](https://developer.android.com/topic/libraries/architecture/livedata) to observe the correct `User` from the repository when the observed user id changes. `setUserIdToObserve(uid)` and `update()`/`updateUser()` to persist changes. 

### com.seg2505.uTaste.utils
- **Security.java** : password utilities: salt generation, SHA-256 hashing + Base64 encoding, and verification. Used by `AuthenticationActivity` and `User` entity constructors.
- **UserHelpers.java** : helpers for profile pictures and turning Role into profile image arrays. The UI uses this to pick default and next profile pictures. (next to be able to cycle through)
- **UserLaunchNavigationHelper.java** : centralizes `SharedPreferences` storage of logged-in user id and provides navigation helpers to launch the correct `Activity` for a Role (`AdminActivity`, `ChefActivity`, `WaiterActivity`). Also contains logout logic (clears prefs and launches `LauncherActivity` with `FLAG_ACTIVITY_CLEAR_TASK` which makes sure the new activity becomes the root of a fresh task stack).

### UI, layouts, and navigation
#### Layouts:
- **res/layout/activity_logged_in_base.xml** : the shared logged-in wrapper used by `LoggedInActivity`. Contains the `Toolbar` (profile image, tv_name) and a `FrameLayout` contentFrame where each `LoggedInActivity` injects its activity-specific binding view.
- **res/layout/activity_admin.xml / activity_chef.xml / activity_waiter.xml** : very small layouts that each host a `NavHostFragment` (`FragmentContainerView`) with app:navGraph pointing to the role-specific navigation graph.
- **res/layout/fragment_profile.xml** : full profile screen that composes multiple instances of the custom `LabeledEditText` to edit first name / last name / email / role / createdAt / lastModified and contains profile image, apply/revert buttons, and logout/change-password controls.
- **res/layout/view_labeled_edittext.xml** : small reusable view (merged layout) used by `LabeledEditText` custom component. It contains an `EditText`, a floating label `TextView` and an edit icon. The custom component wraps this and exposes convenience getters/setters for text, label and editable state.

#### Navigation graphs (res/navigation):
- `nav_admin.xml / nav_chef.xml / nav_waiter.xml` : each graph has a startDestination for the role's Home fragment and includes the shared `ProfileFragment`. A global action `action_global_profileFragment` is defined so any graph can navigate to the Profile screen from the toolbar profile button.

### Custom components and bindings
- **com.seg2505.uTaste.custom.LabeledEditText** : a LinearLayout wrapper around the view_labeled_edittext merge file. Supports custom attributes (labelText, fieldText, editable, enabledColor, disabledColor). It centralizes the UI/behavior for labeled fields and tracks an `EditText` inside. The goal of this component is to make scalable and consistent UI accross the app.

### Application flow / how it's tied together

1) App start: `LauncherActivity` is launched. It ensures default users exist and checks `SharedPreferences` for a logged user id. If found it loads the User from the DB and calls `UserLaunchNavigationHelper.navigateToRoleBasedActivity(...)`, passing the user's uid in the Intent extras.

2) Authentication: when a user authenticates in `AuthenticationActivity`, the password is verified with `Security.verifyPassword`. If successful, `UserLaunchNavigationHelper.saveLoggedInUserId(...)` stores the uid in `SharedPreferences` and `navigateToRoleBasedActivity(...)` launches the correct `LoggedInActivity` subclass for the user's role.

3) Logged in activities: `AdminActivity` / `ChefActivity` / `WaiterActivity` extend `LoggedInActivity` which:
     - inflates activity_logged_in_base (toolbar + content frame), then inflates the concrete activity layout (`ActivityAdminBinding` / `ActivityChefBinding` / `ActivityWaiterBinding`) into the contentFrame.
     - obtains a `UserViewModel` scoped to the `Activity` and calls `setUserIdToObserve(uid) `with the uid provided in the Intent / savedInstanceState.
     - sets up the `NavHostFragment` and `NavController` so each role's navigation graph controls which `Fragment` is visible.
     - the toolbar profile image uses `UserViewModel.userLiveData` to display the current user's name/pfp and the profile button navigates to the `ProfileFragment` via a global navigation action.

4) Profile editing: `ProfileFragment` and `ProfileViewModel` provide an edit surface separate from the persisted User object. `ProfileViewModel` tracks per-field changes with boolean flags and exposes a `LiveData` hasAnyChanges which the `Fragment` uses to show/hide the Apply bar. When the user applies changes, the fragment writes the updated fields back onto the User object and calls userViewModel.updateUser(user) which delegates to the repository to persist changes asynchronously (so the app feels responsive and fast).

5) Database: `AppDatabase` manages the `Room` instance and `UserDao` exposes queries. `ViewModels`/`Repositories` use `LiveData` for reads so UI components automatically react to changes. All database writes are done off the main thread.

        Notes
        - Go over TODOs
        - Users currently have a temporary default password in `User.getDefaultPassword()` (returns "1"); replace this for release.
        - Some ViewModel classes for Chef/Waiter/Admin are placeholders. Add role-specific logic there as features are implemented.
