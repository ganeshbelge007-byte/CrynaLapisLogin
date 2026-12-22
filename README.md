# LapisAuth

A lightweight, nLogin-style authentication plugin for Minecraft servers with **MiniMessage** formatting, **Title/Subtitle** prompts, BCrypt password hashing, and automatic session resume.

## Features

- **Commands:** `/register`, `/login`, `/changepassword`, and `/authreload`
- **MiniMessage Support:** Full gradient, color, and styling support in `messages.yml`
- **Title & Subtitle Prompts:** Customizable join titles/subtitles until authenticated
- **Session Resume:** Automatically logs players back in from the same IP within the configured timeout
- **Security:** BCrypt password hashing, max login attempt kick, and movement/chat/command freeze before login
- **Folia Supported:** Marked as `folia-supported: true` in `plugin.yml`

## Requirements

- **Server Software:** Paper / Folia (or compatible forks)
- **Minecraft Version:** 1.21+ to 26.4
- **Java:** Java 21 or newer

## Commands & Permissions

| Command | Description | Permission |
| :--- | :--- | :--- |
| `/register <password> <confirmPassword>` | Register a new account | Everyone |
| `/login <password>` | Log in to your account | Everyone |
| `/changepassword <oldPassword> <newPassword>` | Change your account password | Everyone |
| `/authreload` | Reload `config.yml` and `messages.yml` | `lapisauth.admin` |

## Configuration

- `plugins/LapisAuth/config.yml` — Configure session timeout, minimum password length, max login attempts, and title timings.
- `plugins/LapisAuth/messages.yml` — Customize all chat messages, prefix, titles, and subtitles using MiniMessage tags.
- `plugins/LapisAuth/users.yml` — Stores hashed passwords, last IP, and last login timestamp automatically.

## Building from Source

### Option 1: GitHub Actions (Recommended)
1. Upload all source files (`pom.xml`, `src/`, and `.github/workflows/build.yml`) to your GitHub repository.
2. Open the **Actions** tab and run **LapisAuth Build**.
3. Download **`LapisAuth-JAR`** from the **Artifacts** section and extract `LapisAuth-1.0.0.jar`.

### Option 2: Local Maven Build
```bash
mvn clean package