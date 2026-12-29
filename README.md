<img width="1919" height="1032" alt="neximg" src="https://github.com/user-attachments/assets/0acae919-f5a7-4ed0-9268-260db09376f3" />


https://imgur.com/a/UyLEAh5

# RSPS Server

An open-source recreation of an Old School RuneScape-style game server.

## Requirements

- Windows
- JDK 17 (set `JAVA_HOME` to the JDK installation)
- Git
- A network connection for Gradle to download dependencies on the first build

The project includes the Gradle wrapper; a separate Gradle installation is not needed.

## Get started

1. Clone the repository and open PowerShell in the repository directory.
2. Confirm Java 17 is available:

   ```powershell
   java -version
   ```

3. Start the server:

   ```powershell
   .\gradlew.bat run
   ```

The first launch may take longer while Gradle downloads dependencies. The server creates a local `config.yaml` with defaults if one does not exist. Keep that file local; it is ignored by Git. Stop the server with `Ctrl+C`.

The default server port is TCP `43594`. A client must be configured to connect to the host running the server. Keep the port private to your machine or trusted network unless you have deliberately configured and secured a public deployment.

`Run-Server-Light.bat` is also present for this Windows setup, but it contains a machine-specific JDK path. Use the Gradle wrapper command above on other computers, or update that path locally before running the batch file.

## Optional integrations

The default server can start without the optional in-game store database, YouTube API key, PayPal credentials, or Discord bot token.

To enable the in-game store integration, copy `etc/sql/store.properties.example` to `etc/sql/store.properties` and fill in the local database URL, username, and password. The real properties file is ignored by Git.

The store expects a MySQL-compatible database with the required store tables. Without the local properties file, the store integration stays disabled. Database functionality elsewhere is also disabled by default in `Configuration.java`; enable it only after setting up the required database and local configuration files.

To enable YouTube features, copy `etc/sql/youtube.properties.example` to `etc/sql/youtube.properties` and configure its local database connection. Set `RSPS_YOUTUBE_API_KEY` in the environment used to launch the server. Without the API key, YouTube video submission is disabled.

To enable PayPal payments, set `PAYPAL_CLIENT_ID` and `PAYPAL_CLIENT_SECRET` in the environment used to launch the server. Payments default to sandbox mode; set `PAYPAL_MODE=live` only after configuring and checking a production PayPal application.

To enable Discord, create a bot in the Discord Developer Portal, rotate any previously exposed bot token, and set `DISCORD_BOT_TOKEN` in the environment used to launch the server. Do not put a real token in Java source, a committed file, a batch script, or a command saved in shell history. Without this variable, Discord initialization is skipped.

On Windows, add environment variables through **Edit the environment variables for your account**, then open a new PowerShell window. Do not use commands that put secret values in shell history or save them in scripts.

The files under `etc/sql/*.example` are templates, not active credentials. If you explicitly enable the SQL network code, copy the needed example to the corresponding `.properties` path, fill in local database values, and keep that real file untracked. `config.yaml` and the real SQL property paths are covered by `.gitignore`.

## Configuration and local data

- `config.yaml` is generated locally and ignored by Git. Review it before changing server state or adding database credentials.
- Runtime files, player saves, backups, logs, and build output are local data. Do not commit them.
- The `etc/mapdata-242/` map data is included in this repository.
- Do not put passwords, API keys, Discord tokens, or private connection details in source files or documentation.

## Troubleshooting

- **Java or Gradle version errors:** install JDK 17 and make sure `JAVA_HOME` points to it; reopen PowerShell afterward.
- **Port 43594 is already in use:** stop the other server process or choose an unused port in the server configuration.
- **Discord does not connect:** verify `DISCORD_BOT_TOKEN` is set in the process environment and that the token is current.
- **Database/store messages:** confirm the relevant database is reachable and the ignored local properties file is configured. The default local setup does not require the store database.

## Publishing and credential safety

`.gitignore` only prevents untracked local files from being added; it does not remove credentials from files already tracked or from earlier commits. Rotate any credentials that have appeared in this repository or a shared copy. Before publishing, scan the complete Git history as well as the current files; if a secret exists in history, replace or clean that history before the first public push. Never publish until exposed credentials have been revoked or rotated.
