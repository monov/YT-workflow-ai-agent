# Koog YouTrack Workflow Issue Analyzer AI Aganet

Analyze YouTrack issues with AI and quickly pinpoint which workflow or rule might be causing unexpected behavior in a given project.

This small Kotlin CLI app:
- Fetches projects and workflows from your YouTrack instance
- Uses an AI agent (via OpenRouter) to interpret your problem statement
- Identifies the most relevant project
- Reviews the project’s attached workflows and rules
- Produces concise, actionable suggestions


## Demo (what it looks like)
```
$ ./gradlew run --quiet --args="Cards stop moving to In Review when PR is opened"

=== YouTrack Workflow Issue Analyzer ===

Thinking...

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
PROJECT: Mobile App (MOB)
ID: 0-12

YOUR ISSUE:
Cards stop moving to In Review when PR is opened

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Mr.YouTrack Expert:

• Likely culprit: Workflow "GitHub Sync" → rule "Move to In Review on open PR". If the PR author isn’t mapped to a YouTrack user or the branch naming pattern changed, the rule will silently skip.
• Check: repository mapping, access token scopes, and rule condition for branch name prefix.
• Fix: update the regex in the rule or broaden permissions of the integration token. Re‑run sync and watch the workflow log.

━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
```


## Requirements
- Java 17+
- Kotlin (built via Gradle wrapper included)
- Network access to your YouTrack instance API
- A YouTrack Permanent Token with permission to read projects and workflows
- An OpenRouter API key


## Configuration
The app reads configuration from environment variables or a .env file in the project root (via dotenv-kotlin).

Create a .env file:
```
YOUTRACK_URL=https://youtrack.mycompany.com
YOUTRACK_TOKEN=perm:xxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxxx
OPENROUTER_API_KEY=sk-or-v1-xxxxxxxxxxxxxxxxxxxxxxxxxxxx
```
Notes:
- YOUTRACK_URL: Base URL of your YouTrack, no trailing slash
- YOUTRACK_TOKEN: A permanent token created in YouTrack (Your profile → Authentication → New token)


## Build and Run
The project includes Gradle wrapper, so you don’t need Gradle installed.

- Run interactively (you’ll be prompted to describe the issue):
```
./gradlew run
```

- Provide the issue description as command‑line args:
```
./gradlew run --args="When an issue is resolved, it reopens automatically after a minute"
```

The main class is MainKt (configured in build.gradle.kts).
