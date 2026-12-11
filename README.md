# AI-Assisted Career and Skills Recommendation System

This is a Java desktop application that helps university students explore career 
paths based on their skills, interests, qualifications and preferences. 
Career Advisers have the ability to manage career profiles, 
skills and learning resources, and review recommendations for students.

## 1. Requirements & 1 Optional

| Software                  | Version      | Notes                                                                                                                                                                                                                           
|---------------------------|--------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Java (JDK)                | 20 Recommend | At a minimum this program requires Java 15 but we have not tested this application on that version. A few contributers have got this program working on Java 17, however the latest working build of this program uses Java 20. |
| MySQL Community Server    | 8.0.46       | This program must be running in the background otherwise this application will not work.                                                                                                                                        |
| MySQL Connector/J         | 9.5.0        | Required libarary for this application to connect to the MySQL database.                                                                                                                                                        
| JavaFX                    | 21.0.5       | Required for the GUI of this application to work.                                                                                                                                                                               |
| Optional: MySQL Workbench | 26.10.0.1    | Good program to see if your database is running and has the correct username & password.                                                                                                                                        

## 2. Start the database
This program will not run unless a MySQL instance of the correct version is running, use MySQL workspace if unsure.

## 3. Configure 'db.properties' (Very important!)
In the root directory of this project there is a file named "db.properties" that contains: 
host, port, name, user and password.

For this project you will mostly need to configure the port, user and password as if you are running this application
locally, the host set as 'localhost' should work correctly.

Example of the db.properties file:
```
# Jimmy Gall. Student ID: 2408313

db.host=localhost
db.port=3306
db.name=career_system
db.user=
db.password=
```

| Key           | Default if missing | Meaning                                                         |
|---------------|--------------------|-----------------------------------------------------------------|
| `db.host`     | `localhost`        | Address of the MySQL server                                     |
| `db.port`     | `3306`             | Port the MySQL server listens on.                               |
| `db.name`     | `career_system`    | Database name. It is created automatically if it doesn't exist. |
| `db.user`     | none               | **Required that it is not empty!**                              |
| `db.password` | none               | **Required that is it not empty!**                              |

### Creating a database user (optional)

If you don't want to use the `root` account, create a user in MySQL:

```sql
CREATE USER 'career_app'@'localhost' IDENTIFIED BY 'change_me';
GRANT ALL PRIVILEGES ON *.* TO 'career_app'@'localhost';
FLUSH PRIVILEGES;
```

Use `ALL PRIVILEGES ON *.*` only on your own computer for coursework. On a shared or live system, grant only the rights the application needs.

## 4. How to run
The program starts from the `Launcher.class` class in the **java/careersystem/GUI/** folder. 

Ensure the MySQL Community Database is fully running, all the correct libraries are installed and run the program from `Launcher.class`

## Authors
This whole project was a collaboration effort of:
+ Jimmy Gall 2408313
+ Ashley Hare 2507030
+ Tyler Constable 2506776
+ Yunus Joof 2509986 

