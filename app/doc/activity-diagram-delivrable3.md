# uTaste - Activity Diagram (Deliverable 3)

## Overview

This activity diagram represents the main application flow for Deliverable 3, including:

New Features:
- View ingredient nutrition (per 100g)
- OpenFoodFacts API integration - Auto-fetch nutrition on scan
- View recipe nutrition (auto-calculated)
- Add/edit nutritional data

This activity diagram is an extension of the previous Activity Diagram.
It shows the new nutritional features added in Deliverable 3, building upon the existing Chef ingredient management. 

## PlantUML Code
```plantuml.
@startuml uTaste_Activity_Diagram_Livrable3

title uTaste - Activity Diagram: Livrable 3 Nutritional Features

skinparam partitionBorderThickness 2
skinparam partitionBorderColor #C2185B
skinparam activityBackgroundColor #FFFFFF
skinparam defaultFontSize 13
skinparam ArrowThickness 2

|#F0F0F0|System|

start

note right
  <b>EXTENDS FROM: Deliverable 2</b>
  CHEF - NEW FEATURES
  "Manage recipes and ingredients" action
end note

:Chef manages recipes and ingredients;

split


  partition "INGREDIENT NUTRITION " #fcb4f2ff {

    :Select ingredient|

    :Display nutrition per 100g|

    note left
      • Carbohydrates
      • Proteins
      • Fats
      • Fibers
      • Sugar
    end note

  }

split again


  partition "RECIPE NUTRITION" #facbecff {

    :Open recipe details|

    :Calculate total nutrition|

    note
      <b>Formula:</b>
      Total = Σ(nutrient × quantity)/100
    end note

    :Display "Overall Nutrition Facts"|

  }

  split again


    partition "ADD INGREDIENT " #f7e5f4ff {
    :Tap "Add Ingredient";

    if (Scan or Select?)
      :Scan product barcode;

      :Fetch from OpenFoodFacts API;

      if (Product exists?) then (yes)
        :Auto-populate name;
      else (no)
        :Enter name manually;
      endif

    else
      :Choose existing ingredient;
    endif

    :Add to recipe with quantity;

    :Save the ingredient;

  }

end split

stop

@enduml
```