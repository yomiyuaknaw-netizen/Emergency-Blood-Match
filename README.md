# Emergency Blood Match
1. Install JDK 17 or newer and Apache Maven.
2. Open a terminal in this folder and run: mvn jetty:run   (internet needed the first time)
3. Open http://localhost:8080
4. Register two users in the same city (use a private window for the second one).

The database (H2) is created automatically from src/main/resources/database.sql.
For Tomcat 10.1: run "mvn package" and copy target/blood-donor-1.0.war into webapps.
