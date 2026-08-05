# Silver Circle

Silver Circle is an Android application developed as part of the SC2006 Software Engineering course project.

The application allows users to create accounts, log in securely, manage their profiles, browse events, join activities, and connect with other users.

## Main Features

- User registration and login
- Password reset
- User profile management
- Browse and view events
- Join and create events
- Search and filtering
- Navigation between application screens
- Database integration for storing user and event information

## Technologies Used

- Java
- Android Studio
- Gradle
- [Firebase Authentication / authentication technology used]
- [Firebase Firestore / Realtime Database / database used]
- Git and GitHub

## Application Architecture

The project follows a structured Android application architecture, separating:

- User interface components
- Application logic
- Authentication
- Database operations
- Data models
- Navigation

## Database Integration

The application is connected to a database to store and retrieve information such as:

- User account details
- User profiles
- Events
- Event participants
- Friend requests
- User interests

The database integration supports operations such as:

- Creating new records
- Retrieving application data
- Updating existing information
- Deleting records
- Linking users to events and other users

### Database Setup

To connect the application to the database:

1. Create a project in **[database platform]**.
2. Create the required database collections or tables.
3. Configure the Android application with the database project.
4. Add the required configuration file to the `app` directory.
5. Enable the required database permissions.
6. Build and run the application.

Example database structure:

```text
users
  └── userId
      ├── name
      ├── email
      ├── interests
      └── profileInformation

events
  └── eventId
      ├── title
      ├── description
      ├── date
      ├── location
      ├── organiserId
      └── participantsd
