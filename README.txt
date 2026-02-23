================================================================================
                    BAHIR DAR KENEMA FC - OFFICIAL WEBSITE
================================================================================

PROJECT INFORMATION
-------------------
Project Title   : Bahir Dar Kenema FC Official Website
Submission Date : January 2, 2026

DEVELOPERS name             ID
--------------
1. Yonas Abiyu--------------1602839
2. Yibeltal Yitayih.........1602768
3. Yeshibir Tazebew.........1602755
4. Zemenay Tsegaye...........1501358

INSTRUCTOR
----------
Mr. Adane Kassie

================================================================================

PROJECT OVERVIEW
----------------
This is a complete web application for Bahir Dar Kenema Football Club, an 
Ethiopian Premier League team. The website serves both fans (public pages) 
and club administrators (admin dashboard).

TECHNOLOGIES USED
-----------------
- Java EE 7 (Enterprise Edition)
- JSF 2.2 (JavaServer Faces)
- PrimeFaces 5.0 (UI Component Library)
- JPA 2.1 (Java Persistence API)
- EJB 3.2 (Enterprise JavaBeans)
- MySQL Database
- GlassFish 4.1.1 Application Server
- NetBeans 8.2 IDE
- JDK 1.8

PROJECT STRUCTURE
-----------------
BahirDarKenemaFC/
├── src/main/java/
│   ├── controller/     - JSF Managed Beans (handle user interactions)
│   ├── entity/         - JPA Entity classes (database tables)
│   └── facade/         - EJB Data Access Objects (database operations)
├── src/main/webapp/
│   ├── admin/          - Admin dashboard pages
│   ├── resources/      - CSS, images, JavaScript
│   └── *.xhtml         - Public website pages
└── database/
    └── bahirdarkenema_db.sql - Database schema and sample data

FEATURES
--------

PUBLIC WEBSITE:
1. Home Page - Club overview, latest news, upcoming matches
2. News - Club news articles with images
3. Squad - Player profiles with photos and statistics
4. Match Center - Upcoming matches and match results
5. League Standings - Ethiopian Premier League table
6. Tickets - Online ticket purchasing system
7. Transfer News - Player transfer updates
8. Club History - Historical information and achievements
9. About - Club information
10. Contact - Contact form for fan messages
11. User Registration/Login - Fan accounts

ADMIN DASHBOARD:
1. Dashboard - Overview statistics
2. Players Management - Add, edit, delete players
3. News Management - Create and manage news articles
4. Matches Management - Schedule upcoming matches, record results
5. League Standings - Update league table
6. Tickets Management - Manage ticket categories and orders
7. Transfer News - Manage transfer announcements
8. Messages - View contact form submissions
9. Achievements - Manage club achievements

DATABASE TABLES
---------------
- admin_user        : Admin login credentials
- site_user         : Registered fan accounts
- player            : Player information
- news              : News articles
- upcoming_match    : Scheduled matches
- match_result      : Completed match scores
- league_standing   : League table data
- ticket_category   : Ticket types and prices
- ticket_order      : Ticket purchases
- transfer_news     : Transfer announcements
- club_history      : Club historical events
- club_achievement  : Trophies and awards
- contact_message   : Fan contact submissions

SETUP INSTRUCTIONS
------------------

1. DATABASE SETUP:
   - Open MySQL Workbench or phpMyAdmin
   - Create database: CREATE DATABASE bahirdarkenema_db;
   - Import: database/bahirdarkenema_db.sql

2. GLASSFISH SETUP:

   Option A: Using GlassFish Admin Console (http://localhost:4848)
   
   Step 1: Create JDBC Connection Pool
   - Go to: Resources -> JDBC -> JDBC Connection Pools -> New
   - Pool Name: mysql_bahirdarkenema_db_rootPool
   - Resource Type: javax.sql.DataSource
   - Database Driver Vendor: MySQL
   - Click Next
   - Datasource Classname: com.mysql.jdbc.jdbc2.optional.MysqlDataSource
   - Add these properties:
     * serverName = localhost
     * portNumber = 3306
     * databaseName = bahirdarkenema_db
     * User = root
     * Password = (leave empty or your MySQL password)
     * URL = jdbc:mysql://localhost:3306/bahirdarkenema_db?zeroDateTimeBehavior=convertToNull
     * driverClass = com.mysql.jdbc.Driver
   - Pool Settings:
     * Max Pool Size: 32
     * Steady Pool Size: 8
     * Max Wait Time: 60000 ms
     * Idle Timeout: 300 seconds
   - Click Finish
   - Click Ping to test connection

   Step 2: Create JDBC Resource
   - Go to: Resources -> JDBC -> JDBC Resources -> New
   - JNDI Name: java:app/jdbc/bahirdarkenema
   - Pool Name: mysql_bahirdarkenema_db_rootPool
   - Click OK

   Option B: Using glassfish-resources.xml (Automatic)
   - The project includes glassfish-resources.xml file
   - NetBeans will automatically configure GlassFish when you deploy
   - File location: Webpage/WEB-INF/glassfish-resources.xml

3. DEPLOY APPLICATION:
   - Open project in NetBeans 8.2
   - Right-click project -> Clean and Build
   - Right-click project -> Deploy

4. ACCESS APPLICATION:
   - Public Website: http://localhost:8080/BahirDarKenemaFC/
   - Admin Dashboard: http://localhost:8080/BahirDarKenemaFC/admin/dashboard.xhtml
   - Admin Login: username: jonas@2127, password: 18566908Ab@&$

ARCHITECTURE PATTERN
--------------------
This project follows the MVC (Model-View-Controller) pattern:

- MODEL: Entity classes (JPA) represent database tables
- VIEW: XHTML pages with JSF/PrimeFaces components
- CONTROLLER: Managed Beans handle business logic

Data flow: View -> Controller -> Facade -> Database

DESIGN PATTERNS USED
--------------------
1. Facade Pattern - EJB facades abstract database operations
2. MVC Pattern - Separation of concerns
3. Singleton Pattern - Application-scoped beans
4. DAO Pattern - Data Access Objects for persistence

KEY FILES
---------
- persistence.xml     : JPA database configuration
- web.xml            : Web application configuration
- faces-config.xml   : JSF navigation rules

ADMIN CREDENTIALS
-----------------
Username: jonas@2127
Password: 18566908Ab@&$

CONTACT
-------
Project: Bahir Dar Kenema FC Official Website
Course: Advanced programming
================================================================================

