# Silver Circle

Silver Circle is an Android application developed as part of the SC2006 Software Engineering course project. It allows users to create accounts, manage their profiles, discover events, join activities, and connect with other users.

The application uses an authentication system to manage user access and a database backend to store user profiles, interests, events, and other application data.

## Why we built it

Finding activities and meeting people with similar interests can be difficult when information is spread across different platforms.

Silver Circle brings user profiles, interests, social connections, and event discovery into one mobile application.

The project demonstrates the application of software engineering practices, including requirements analysis, system design, database integration, authentication, version control, testing, and team collaboration.

## What it does

- Supports user registration and login.
- Allows users to reset forgotten passwords.
- Maintains authenticated user sessions.
- Allows users to create and manage profiles.
- Stores user information and application data in a database.
- Allows users to select and update their interests.
- Displays available events and event details.
- Allows users to create, join, and manage events.
- Supports friend requests and social connections.
- Provides navigation between the main application features.

## Application workflow

1. A new user creates an account.
2. The authentication service validates and registers the user.
3. A corresponding user profile is created in the database.
4. The authenticated user can update their profile and interests.
5. The user can browse, create, or join events.
6. Application data is retrieved from and updated in the database.
7. Protected features remain accessible only to authenticated users.

## My contribution

My main contribution was setting up and connecting the database backend to the Android application and implementing the user authentication system.

This included:

- Configuring the database connection.
- Connecting application screens to stored data.
- Implementing user registration and login.
- Implementing password-reset functionality.
- Managing authenticated user sessions.
- Linking authenticated accounts to user records in the database.
- Testing and troubleshooting the database and authentication flows.

## Tech stack

- Java
- Android Studio
- Gradle
- [Firebase Firestore / Firebase Realtime Database / database used]
- [Firebase Authentication / authentication service used]
- Git and GitHub

## Project structure

```text
silver-circle-software-engineering-project/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/            # Application logic and Android activities
│       │   ├── res/
│       │   │   ├── layout/      # User-interface layouts
│       │   │   ├── drawable/    # Images and interface resources
│       │   │   └── values/      # Strings, colours, and themes
│       │   └── AndroidManifest.xml
│       └── test/                 # Application tests
├── gradle/                       # Gradle wrapper files
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
