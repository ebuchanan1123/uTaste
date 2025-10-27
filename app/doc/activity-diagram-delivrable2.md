# uTaste - Activity Diagram (Deliverable 2)

## Overview

This activity diagram represents the main application flow for Deliverable 1, including:

1. **User and System**
    - Two swimlanes: **User** (UI interactions) and **System** (process, navigation)

2. **Launcher**
    - Initialize the application and check for existing user sessions
        - **Yes** : load user, navigate to role-specific home.
        - **No : user not found, open login screen.

3. **Authentification**
    - The **user** enters login info and taps Login.
    - The **system** validates:
        - **Valid** : save session and enter logged-in mode.
        - **Invalid : show error message and stay on the login screen.

4. **Logged In**
    - The **system** displays the shared toolbar and NavHost.
        - Load the role-specific home (Admin/Chef/Waiter).
    - The **user** sees the corresponding home page.

5. **Application usage**
    -  Main application loop for user interactions
    - Profile
    - Log out
    - Role feature

## PlantUML Code
```plantuml.
@startuml uTaste_Activity_Diagram_Livrable2_Condensed

title uTaste - Activity Diagram: Livrable 2 New Features

skinparam partitionBorderThickness 2
skinparam partitionBorderColor #C2185B
skinparam activityBackgroundColor #FFFFFF
skinparam swimlaneWidth 500
skinparam defaultFontSize 13
skinparam ArrowThickness 2

|#F0F0F0|System|

start

note right
  <b>Continuation from Livrable 1</b>
  User authenticated and on home screen
end note

:Display role-specific menu;

split
  -> <b>Admin</b>;
  
  partition "ADMIN - NEW FEATURES" #E6F3FF {
    
    :Manage Waiters (SQLite)|
    
    :<b>Actions:</b>
    • Create waiter (email + password)
    • Edit waiter profile
    • Reset waiter password;
    
    
    :Reset Database|
    
    :<b>Actions:</b>
    • Confirm deletion warning
    • Clear all SQLite tables
    • Recreate default users;
    
  }
  
split again
  -> <b>Chef</b>;
  
  partition "CHEF - NEW FEATURES" #FFE6F0 {
    
    :Manage Recipes (SQLite)|
    
    :<b>CRUD Operations:</b>
    • Create (name, description, image)
    • Read (view all recipes)
    • Update (edit recipe fields)
    • Delete (with cascade to ingredients);
    
    
    :Manage Recipe Ingredients|
    
    :<b>Actions:</b>
    • Add ingredient via QR scan
    • Update quantity (1-100%)
    • Remove ingredient from recipe;
    
    
    :Manage All Ingredients (SQLite)|
    
    :<b>CRUD Operations:</b>
    • Add via QR scan (unique check)
    • Update ingredient name
    • Delete (if not used in recipes);
    
  }
  
split again
  -> <b>Waiter</b>;
  
  partition "WAITER - NO CHANGES" #F5F5F5 {
    
    :Existing Features Only|
    
    note right
      No new features
      in Livrable 2
    end note
    
  }
  
end split

:Return to home screen;

stop

@enduml