# reClaim

The application uses MySQL for persistence through JDBC. It requires JDK 17+,
Maven, and a running MySQL server.

Run with Maven:

```powershell
mvn compile exec:java
```

By default, the application connects to
`jdbc:mysql://localhost:3306/reclaim?createDatabaseIfNotExist=true` as `root`
with an empty password. Configure a different connection with `DB_URL`,
`DB_USER`, and `DB_PASSWORD` environment variables. The configured MySQL
account needs permission to create the database and application tables on the
first run.

The database and tables are initialized at startup. Existing repository and
service APIs remain in-memory; records are loaded at startup and saved when
the application exits normally.
