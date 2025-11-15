
VijayBaazar - Complete Project (Minimal runnable skeleton)
--------------------------------------------------------
What's included:
 - backend/ (Spring Boot Maven project skeleton with controllers, services, entities, repositories)
 - frontend/ (Bootstrap single-page frontend index.html)

Important: this is a runnable skeleton. To run locally you must:
 1. Install Java 17 and Maven.
 2. Create a MySQL database named 'vijaybaazar' and set root password in backend/src/main/resources/application.properties
 3. Build backend: cd backend && mvn clean package
 4. Run backend: java -jar target/vijaybaazar-0.0.1-SNAPSHOT.jar
 5. Open frontend/index.html in browser (or serve it from a static server) and point API requests to http://localhost:8080

Sample SQL to create DB:
 CREATE DATABASE vijaybaazar CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

Notes about keys:
 - Cashfree and Gmail credentials were added to application.properties exactly as provided.
 - These are live credentials; keep them safe and rotate if leaked.

Security:
 - This skeleton disables Spring Security restrictions for easier local testing.
 - Do NOT use in production without proper security, CORS, HTTPS, and webhook signature verification.
