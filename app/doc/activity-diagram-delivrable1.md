# uTaste - Activity Diagram (Deliverable 1)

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
@startuml uTaste_Activity_Diagram_Livrable1

title uTaste - Activity Diagram (Deliverable 1)

skinparam partitionBorderThickness 2
skinparam partitionBorderColor #C2185B
skinparam activityBackgroundColor #FFFFFF
skinparam swimlaneWidth 400
skinparam defaultFontSize 11

|#FFF0F5|User|
|#FFF0F5|System|

start

|System|

partition "1. LAUNCHER" #FFFFFF {
  :Application starts;
  :Initialize default users;

  if (Saved session exists?) then (yes)
    :Load user data;

    if (User found?) then (yes)
      :Navigate to role-specific home (based on saved user);
      stop
    else (no)
      :Open login screen;
    endif
  else (no)
    :Open login screen;
  endif
}

partition "2. AUTHENTICATION" #FFFFFF {
  |User|
  :Enter login info;
  :Click Login;

  |System|

  if (Login info valid?) then (yes)
    :Save session;
  else (no)
    :Display error message;
    end
  endif
}

partition "3. LOGGED IN" #FFFFFF {
  |System|
  :Display shared toolbar
  and navigation host;

  :Load role-specific home;

  split
    -> Admin;
    :Admin Home;
  split again
    -> Chef;
    :Chef Home;
  split again
    -> Waiter;
    :Waiter Home;
  end split

  |User|
  :View home page;
}

partition "4. APPLICATION USAGE" #FFFFFF {

  repeat
    |User|
    :Select action;

    split
      -> Profile;

      partition "PROFILE" #FFFFFF {
        |System|
        :Display profile screen;

        |User|
        :Action;
        split
            -> Edit fields;
            :Modify information;
            :Apply changes;
            |System|
            :Validate and update;
            |User|
          split again
            : Back or Cancel;
            |System|
            :Show confirmation ;
            :Validate;
            |User|
          split again
            -> Change password;
            :Enter passwords;
            :Submit;
            |System|
            :Validate and save;
            |User|

          end split


      }

    split again
      -> Logout;

      partition "LOGOUT" #FFFFFF {
        |System|
        :Clear session;
        :Navigate to login;
        stop
      }

    split again
      -> Role Features;

      partition "ROLE ACTIONS" #FFFFFF {
        |System|
        :Display role-specific
        menu options;
        split
          -> Admin;
          :Manage waiters
          or reset database;
        split again
          -> Chef;
          :Manage recipes
          and ingredients;
        split again
          -> Waiter;
          :View menu, record sales,
          or view reports;
        end split
      }

    end split

  repeat while (Continue using app?) is (yes)
  ->no;

}

stop

@enduml
```


