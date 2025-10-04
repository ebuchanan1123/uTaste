**App README**


## Room Database Errors and Migrations
If you see an error related to the **Room database and migrations**, you will need to delete the generated database files on your device.

This happens because when we change the database code, Room detects that the database on the device no longer matches the code. 
Without a defined migration, Room blocks startup to prevent data corruption.

### Why We Don’t Use Migrations
We intentionally do not use Room migrations during development because:
- The database schema changes frequently.
- Preserving data between versions isn’t important at this stage.
- Writing and maintaining migrations would slow down development.

Instead, we simply delete and regenerate the database when needed.

### How to Reset the Database (Emulator)
1. Make sure your emulator is **turned on** (you don’t need to run the app yet).
2. In Android Studio, open:  
   **View > Tool Windows > Device Explorer**
3. Navigate to:  
   `/data/data/com.seg2505.uTaste/databases`
4. Delete all `.db` files (`uTaste.db`, `uTaste.db-shm`, `uTaste.db-wal`)
   The next time you run the app, Room will automatically recreate a fresh database with the latest schema.