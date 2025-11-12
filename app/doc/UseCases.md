### Use Cases

These are some use cases for the application that test its functionalities.


## Use Case 1: Chef Manages Recipes

*   **Actor:** Chef
*   **Description:** The Chef logs into their account to add, update, or delete recipes in the system. This is the primary way the recipe catalog is managed.
*   **Preconditions:** The user must have a registered "Chef" account.
*   **Workflow:**
    1.  The Chef opens the uTaste application and logs in with their credentials.
    2.  The system identifies the user as a Chef and displays the `ChefActivity` dashboard.
    3.  The Chef navigates to the recipe management section.
    4.  To **add** a new recipe, the Chef fills out a form with details like the recipe name, ingredients, instructions, and an image. The system saves the new recipe.
    5.  To **modify** an existing recipe, the Chef selects it from their list, makes the necessary changes, and saves them.
    6.  To **delete** a recipe, the Chef selects a recipe and confirms the deletion.
*   **Postconditions:** The central recipe database is updated with the changes made by the Chef.

## Use Case 2: Waiter Views a Recipe

*   **Actor:** Waiter
*   **Description:** A Waiter needs to quickly access recipe details to answer customer questions about ingredients, allergens, or preparation.
*   **Preconditions:** The user must have a registered "Waiter" account.
*   **Workflow:**
    1.  The Waiter logs into the uTaste application.
    2.  The system displays a view-only interface for recipes.
    3.  The Waiter can browse the list of available recipes or use a search function to find a specific dish.
    4.  The Waiter selects a recipe to view its complete details, including the ingredient list and preparation method.
    5.  Because Waiters have view-only permissions, no edit or delete options are visible.
*   **Postconditions:** The Waiter has the information needed to assist the customer.

## Use Case 3: Admin Manages User Accounts

*   **Actor:** Admin
*   **Description:** The Admin is responsible for managing all user accounts within the system. This includes creating new Waiter accounts, editing user details, and deleting accounts when necessary.
*   **Preconditions:** The user must have the sole "Admin" account.
*   **Workflow:**
    1.  The Admin logs into the uTaste application using their unique credentials.
    2.  The system presents the Admin dashboard with user management options.
    3.  **Create (C):** The Admin can create a new Waiter account by providing necessary details (e.g., username, temporary password).
    4.  **Read (R):** The Admin can view a list of all users (Chef, Waiters) and their details.
    5.  **Update (U):** The Admin can select any user account to modify their profile details (unless a field is constant).
    6.  **Delete (D):** The Admin can select a user account and permanently delete it from the system.
*   **Postconditions:** The user account database is modified according to the Admin's actions.
