# SportSync - how to run (all 4 members)

Requirements: JDK 17, Maven.

1. cd into the `sync` folder (the one containing pom.xml).
2. Firebase key: every member needs their own copy of the service account JSON
   (share via team chat only - NEVER commit it to git). Keep it in Downloads.
3. Run:

   export SPORTSYNC_FIREBASE_CONFIG="$HOME/Downloads/firebase-service-account.json"
   mvn clean compile
   mvn javafx:run

Test login (player side): aarav@example.com / password123
