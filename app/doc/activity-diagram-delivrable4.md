# uTaste - Activity Diagram (Deliverable 4)

## Overview

This activity diagram represents the main application flow for Deliverable 4, including:

New Features:
- Waiter - View Menu: Browse recipes with details and nutrition facts (read-only)
- Waiter - Record Sale: Select recipe, rate (1-5 stars), add optional comment
- Waiter - Sales Report: View sales count and average rating per recipe, view all reviews

This activity diagram is an extension of the previous Activity Diagrams.
It shows the new Waiter features added in Deliverable 4.

## PlantUML Code
```plantuml
@startuml uTaste_Activity_Diagram_Livrable4

title uTaste - Activity Diagram: Livrable 4 Waiter Features

skinparam partitionBorderThickness 2
skinparam partitionBorderColor #C2185B
skinparam activityBackgroundColor #FFFFFF
skinparam defaultFontSize 13
skinparam ArrowThickness 2

|#F0F0F0|System|

start

note right
  <b>EXTENDS FROM: Deliverable 1</b>
  WAITER - NEW FEATURES
  "View menu, record sales, or view reports"
end note

:Waiter selects action;

split

  partition "VIEW MENU" #f7d7fcff {

    :Display recipe list|

    :Select recipe|

    :Show recipe details|

    note left
      • Name
      • Description
      • Image
      • Nutrition Facts
    end note

  }

split again

  partition "RECORD SALE" #FFE6F0 {

    :Display available recipes|

    :Select recipe|

    :Enter rating (1-5 stars)|

    :Add comment (optional)|

    :Confirm sale|


  }

split again

  partition "SALES REPORT" #f3c4e9ff {

    :Display all recipes|

    note right
      • Sales count
      • Average rating
    end note

    :Select recipe|

    :Show reviews details|

    note right
      • Rating
      • Comment
      • Waiter name
      • Date
    end note

  }

end split

stop

@enduml
```