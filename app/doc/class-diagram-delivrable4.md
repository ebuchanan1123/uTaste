# uTaste - Class Diagram (Deliverable 4)

## Overview

This conceptual class diagram represents the updated model of the uTaste application, which introduces the Review system and Waiter functionalities.

**Key Components**:
- User hierarchy (Administrator, Chef, Waiter)
- Domain entities (Recipe, Ingredient, RecipeIngredient, Review)
- Validatable interface implementation
- Review system with ratings and comments
- Waiter role functionalities: View Menu, Record Sale, Sales Report

## PlantUML Code
```plantuml
@startuml uTaste_Class_Diagram_Livrable4

title uTaste - Conceptual Class Diagram (Deliverable 4)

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
+ viewIngredientNutrition(ingredient : Ingredient) : void
+ viewRecipeNutrition(recipe : Recipe) : void
}
class Waiter {
  + viewMenu() : List<Recipe>
  + viewRecipeDetails(recipe : Recipe) : void
  + recordSale(recipe : Recipe, rating : int, comment : String) : Review
  + viewSalesReport() : List<Recipe>
  + viewReviews(recipe : Recipe) : List<Review>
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
  - imagePath : String
  + getIngredients() : List<RecipeIngredient>
  + getAverageRating() : float
  + getSalesCount() : int
}

class Ingredient {
  - id : int
  - barcodeId : String
  - name : String
  - carbohydrates : Double
  - fat : Double
  - fibers : Double
  - proteins : Double
  - sugar : Double
  - energyKcal : Double
}

class RecipeIngredient {
  - recipeId : int
  - ingredientId : int
  - quantity : float
}

class Review {
  - id : int
  - recipeId : int
  - soldBy : int
  - rating : int
  - comment : String
  - createdAt : DateTime
}

class NutritionalCalculator {
  + {static} calculateTotals(ingredients : List) : NutritionalInfo
}

class OpenFoodFactsAPI {
  + getProduct(barcode : String) : ProductData
}


' Inheritance
User <|-- Administrator
User <|-- Chef
User <|-- Waiter

' Implementations of Validatable
Recipe ..|> Validatable
Ingredient ..|> Validatable
Review ..|> Validatable
User ..|> Validatable

' Associations
User "1" --> "1" Role : has

Recipe "1" *-- "*" RecipeIngredient : contains
RecipeIngredient "*" --> "1" Ingredient : uses

Chef "1" --> "*" Recipe : creates
Waiter "1" --> "*" Review : records
Review "*" --> "1" Recipe : rates
Review "*" --> "1" User : recordedBy

Administrator "1" --> "*" Waiter : manages

Chef ..> OpenFoodFactsAPI : fetches data from
Recipe ..> NutritionalCalculator : uses


' Notes
note bottom of Review
  <b>Review constraints:</b>
  • Rating: 1-5 stars
  • Comment: optional
  • Tracks which waiter recorded it
end note

note top of NutritionalCalculator
  <b>Auto-calculated:</b>
  Formula: Total = Σ(ingredientPer100g × quantity)/100
end note

note bottom of OpenFoodFactsAPI
  <b>External API:</b>
  Provides nutritional data
  for products via barcode
end note
@enduml
```
