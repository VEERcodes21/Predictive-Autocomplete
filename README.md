# Predictive Autocomplete System

A Java-based Predictive Autocomplete System that suggests words as users type. It uses a Trie data structure for efficient prefix searching, MySQL for storing dictionary words and search history, and a ranking mechanism to prioritize suggestions.

## Technologies Used

- Java
- MySQL
- JDBC
- Trie Data Structure
- VS Code

## Database Setup

1. Install MySQL Server and MySQL Workbench.
2. Open MySQL Workbench and connect to your local MySQL server.
3. Open the file `database/schema.sql`.
4. Execute the SQL script to create the `autocomplete_db` database and its tables.

## Database Configuration

1. Copy `db.properties.example` and rename the copy to `db.properties`.
2. Open `db.properties`.
3. Enter your own MySQL username and password.

**Note:** Never upload `db.properties` to GitHub because it contains private database credentials.

## Import Dictionary

After configuring the database, run the `DictionaryImporter` class once.

It reads the word list from:

`src/Dataset/words_alpha.txt`

The importer inserts unique words into the MySQL dictionary table in batches.

Wait until you see:

`Import completed!`

## Run the Application

Run the `Main.java` file to start the Predictive Autocomplete System.

Make sure MySQL Server is running before launching the application.

## Launch the GUI

1. Open the project in VS Code.
2. Make sure MySQL Server is running.
3. Ensure the database is configured and the dictionary has been imported.
4. Open `src/SearchGUI.java`.
5. Click the Run button above the `main()` method.

The Predictive Autocomplete GUI will open.

## Features

- Live autocomplete suggestions while typing.
- Prefix-based searching using a Trie data structure.
- Ranked suggestions based on search frequency.
- Search history stored in MySQL.
- Search analytics and result display.