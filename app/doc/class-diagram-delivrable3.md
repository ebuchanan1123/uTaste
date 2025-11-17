# uTaste - Class Diagram (Deliverable 3)

## Overview

This conceptual class diagram represents the updated model of the uTaste application, which introduces nutritional information features.

**Key Components**:
- User hierarchy (Administrator, Chef, Waiter)
- Domain entities (Recipe, Ingredient, RecipeIngredient, Sale)
- Validatable interface implementation
- Relationships between recipes, ingredients, and sales
- Chef role functionalities: Create, edit, delete recipes and manage ingredients (add, modify, remove)
- Nutritional data per ingredient 
- Automatic calculation of total nutrition facts


## PlantUML Code
```plantuml.
@startuml uTaste_Class_Diagram_Livrable3

title uTaste - Conceptual Class Diagram (Deliverable 3)

' Validatable interface
interface Validatable {
  + validate() : boolean
}

' Abstract base class
abstract class User {
  - id : int
  - firstName : String
  - lastName : String
  - email : String
  - password : String
  - createdAt : DateTime
  - updatedAt : DateTime
  + changePassword(newPwd : String) : void
}

' Specialized roles
class Administrator {
  + createWaiter(email : String, pwd : String)
  + resetPassword(user : User)
  + resetDatabase()
  + updateProfile(user : User)
}
class Chef {
+ createRecipe(name : String, description : String) : Recipe
+ manageIngredients(recipe : Recipe) : void
+ calculateNutrition(recipe : Recipe) : NutritionInfo
+ viewNutritionDetails(recipe : Recipe) : NutritionInfo
}
class Waiter {
  + viewRecipes() : List<Recipe>
  + recordSale(recipe : Recipe, rating : int, comment : String)
  + viewSalesReport() : Report
}

' Enum
enum Role {
  ADMIN
  CHEF
  WAITER
}

' Domain classes
class Recipe {
  - id : int
  - name : String
  - description : String
  + getIngredients() : List<RecipeIngredient>
  + getNutritionSummary() : NutritionInfo
}

class Ingredient {
  - id : int
  - name : String
  - barCode : String
  - nutritionInfo : NutritionInfo
  - carbohydratesPer100g : float
  - proteinsPer100g : float
  - fatsPer100g : float
  - fibersPer100g : float
  - caloriesPer100g : float
}

class RecipeIngredient {
  - recipeId : int
  - ingredientId : int
  - quantityPercent : float
}

class NutritionInfo {
  - carbohydrates : float
  - proteins : float
  - fats : float
  - fibers : float
  - calories : float
}

class Sale {
  - id : int
  - date : DateTime
  - rating : int
  - comment : String
}



' Inheritance
User <|-- Administrator
User <|-- Chef
User <|-- Waiter

' Implementations of Validatable
Recipe ..|> Validatable
Ingredient ..|> Validatable
RecipeIngredient ..|> Validatable
Sale ..|> Validatable
User ..|> Validatable

' Associations
User "1" --> "1" Role : has

Recipe "1" *-- "*" RecipeIngredient : contains
RecipeIngredient "*" --> "1" Ingredient : uses
Ingredient "1" *-- "1" NutritionInfo : has

Chef "1" --> "*" Recipe : creates
Waiter "1" o-- "*" Sale : records
Sale "*" --> "1  " Recipe : references

Administrator "1" --> "*" Waiter : manages





' Notes
note bottom of User
  <b>Password validation rules:</b>
  • Minimum 6 characters
  • Must match confirmation
  • Different from current
  • Current password verified
end note

note bottom of NutritionInfo
  <b>Auto-calculated:</b>
  Formula: Total = Σ(ingredientPer100g × quantity%)
end note


@enduml
```