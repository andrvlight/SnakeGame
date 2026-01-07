# Snake Game (Java & MySQL)

## Overview
A full-featured desktop game developed in Java that demonstrates full-stack capabilities by integrating a **MySQL** database for persistent data storage. Unlike simple arcade clones, this project focuses on the interaction between a Java application and a relational database.

## Technical Implementation
* **MySQL Database Integration:** Designed and deployed a relational database schema to store player statistics and historical high scores.
* **JDBC Connectivity:** Implemented a Data Access Object (DAO) pattern using **JDBC** to handle secure and efficient database transactions.
* **SQL Logic:** Utilized complex SQL queries (`INSERT`, `SELECT`, `ORDER BY`, `LIMIT`) to manage the leaderboard dynamically.
* **Game Architecture:** Clean separation of concerns: Game Logic (Model), Swing UI (View), and Database Handler (Controller).

## Key Features
* **Persistent Leaderboard:** High scores are saved to a local/remote MySQL server and persist across application restarts.
* **Real-time Rendering:** Smooth graphical performance using Java Swing/AWT.
* **Robust Error Handling:** Managed database connection timeouts and SQL exceptions gracefully.

## Technologies Used
* **Language:** Java SE
* **Database:** MySQL
* **Connectivity:** JDBC API
* **GUI:** Java Swing
