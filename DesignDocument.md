# Conference Management System

Programming Patterns — Deliverable 2

Mathieu Bernardin, Manal Fayyaz and Mohammad Al Mousa

## 1. System Architecture

Our project is a JavaFX application that allows administrators to manage conferences and participants to register for them. We used Maven to manage the project and SQLite to store the data.

We separated our code into MVC layers, with services for the application logic and DAOs for database access.

```mermaid
flowchart TD
    V[View - FXML] -->|Button click| C[Controller]
    C --> S[Service]
    S --> D[DAO]
    D -->|JDBC| DB[(SQLite)]
    DB -->|Results| D
    D --> S
    S --> C
    C -->|Update screen| V
    C -.->|Some direct queries| D
    M[Model] --- C
    M --- S
```

| Layer | Role in our project |
| --- | --- |
| Model | Stores information in classes such as User, Conference and Subscription. |
| View | Contains the FXML files for the interface. |
| Controller | Handles button clicks, reads input fields and updates the interface. |
| Service | Handles rules such as validation, registration and waiting-list processing. |
| DAO | Reads and updates the SQLite database using JDBC. |

### Views and controllers

The view folder contains seven application screens and two supporting FXML files. The table shows the controller intended for each application screen.

| FXML file | Controller | Purpose |
| --- | --- | --- |
| login.fxml | LoginController | Log in as an administrator or participant. |
| signup.fxml | SignupController | Create a participant account. |
| adminPanel.fxml | AdminPanelController | Display and manage conferences. |
| createEditConference.fxml | CreateEditConferenceController | Enter or update conference details. |
| participatePanel.fxml | ParticipantController | Browse conferences, register and join waiting lists. |
| myProfile.fxml | MyProfileController | View and update personal information. |
| mySubscription.fxml | MySubscriptionsController | Display the participant's subscriptions. |

### How a request travels through the application

For example, when an administrator creates a conference:

1. The administrator enters the conference details in the FXML view.
2. CreateEditConferenceController receives the request, checks the input and calls ConferenceService.
3. ConferenceService validates and processes the data.
4. ConferenceDatabaseAccessObject saves the conference in SQLite.
5. The result returns to the controller, which displays a success or error message.

```mermaid
flowchart TD
    V[FXML View] --> C[Controller]
    C --> S[Service]
    S --> D[DAO]
    D --> DB[(SQLite Database)]
```

## 2. ER Diagram

```mermaid
erDiagram
    User ||--o{ Subscription : submits
    Subscription }o--|| Conference : has
    User o|--o{ Credentials : has

    Credentials {
        INTEGER credential_id PK
        INTEGER user_id FK
        TEXT password_hash
    }
    User {
        INTEGER user_id PK
        TEXT full_name
        TEXT email UK
        INTEGER age
        TEXT usertype
    }
    Subscription {
        INTEGER subscription_id PK
        INTEGER user_id FK
        INTEGER conference_id FK
        TEXT waitinglist_status
        DATE waitinglist_position
    }
    Conference {
        INTEGER conference_id PK
        TEXT title
        INTEGER capacity
        DATE start_date
        DATE end_date
        TEXT location
    }
```

We separated the password information from the user profile in the Credentials table. The Subscription table connects users to conferences and stores the waiting-list status and position.

Each table has a primary key. Foreign keys connect related records. We also use constraints to prevent duplicate emails, negative or zero capacity and age, and invalid conference dates. The service checks for duplicate registrations before inserting a subscription. The schema does not declare a unique constraint on the user/conference pair. The database requires the end date to be strictly after the start date. The diagram is based on our schema.sql file.

## 3. Design Patterns

### Singleton

We used Singleton in Session.java because different controllers need access to the same logged-in user. Instead of creating a new session every time we open a screen, we can access the shared instance using Session.getInstance().

```java
private static final Session INSTANCE = new Session();

private Session() {}

public static Session getInstance() {
    return INSTANCE;
}
```

```mermaid
%%{init: {"theme": "base", "themeVariables": {"primaryColor": "#ffffff", "primaryTextColor": "#222222", "primaryBorderColor": "#555555", "secondaryColor": "#ffffff", "tertiaryColor": "#ffffff"}}}%%
classDiagram
    class Session {
        -Session INSTANCE$
        -User currentUser$
        -Locale locale$
        -Session()
        +getInstance() Session$
        +getCurrentUser() User$
        +getCurrentUserId() int$
        +setCurrentUser(User user)$
        +clear()$
        +getLocale() Locale$
    }
    LoginController ..> Session
    ParticipantController ..> Session
    CreateEditConferenceController ..> Session
    AdminPanelController ..> Session
    MyProfileController ..> Session
    MySubscriptionsController ..> Session
    SignupController ..> Session
    UserService ..> Session
    I18n ..> Session
```

The private constructor prevents other classes from creating Session objects. All seven controllers, UserService and I18n use the session. The login, participant and create/edit controllers obtain the singleton through getInstance(). Other classes use its static methods directly. In the current implementation the user and locale are stored in static fields. Logging out clears the current user without deleting the account.

### Simple Factory approach — administrative reports

In the creating-admin-reports branch, ReportBuilder uses buildReport(ReportTypes type) to create a report table based on the selected type. Its switch statement constructs OverviewReportRow or SubscriberReportRow objects and adds them to the table. This centralizes report construction instead of repeating it in the interface.

```mermaid
flowchart LR
    T[ReportTypes] --> B[ReportBuilder: buildReport]
    B --> O[OverviewReportRow]
    B --> S[SubscriberReportRow]
    O --> R[TableView of ReportRow]
    S --> R
```

This is a factory-style implementation in the separate reports branch; the overview and subscribers cases are present in the supplied code.

## 4. Data Structures and Stream Operations

### Data structures

| Data structure | Where it is used | Why we used it |
| --- | --- | --- |
| Set / HashSet | Conference, user and subscription DAOs; InvalidFormatException | Collect database query results and keep unique invalid-field names for signup errors. Object equality determines duplicate handling. |
| List / ArrayList | DatabaseAccessObject.readFile() | Store SQL statements in script order before execution. |
| Map / HashMap | SceneManager | Find active stages and controllers by their names. |
| Queue / LinkedList | ParticipantService.fillAvailableSeat() | Process waiting-list entries in FIFO order using poll(). |
| ObservableList | AdminPanelController, MySubscriptionsController, ParticipantController | Hold ConferenceRow, SubscriptionRow or Conference records for JavaFX tables and support updates to displayed data. |

### Streams, lambdas and method references

| Method or location | Operation | Purpose |
| --- | --- | --- |
| ParticipantService.countRegistered() | filter(), count() | Count confirmed registrations for a selected conference. |
| ParticipantService.canSubscribe() | noneMatch() | Check whether the participant already has a subscription to that conference. |
| ParticipantService.fillAvailableSeat() | filter(), sorted(), collect() | Build an ordered queue of waiting-list entries. |
| ParticipantController | Cell-value factory lambdas | Calculate registered and available seats and display subscription status. |
| AdminPanelController.loadTable() | forEach(t -> confs.add(new ConferenceRow(t))) | Convert conference records into rows for the administrator table. |

For the waiting list, we filter the subscriptions for the selected conference, sort them by subscription ID and collect them into a queue. We use poll() to check the next participant. If that participant has a scheduling conflict, we check the next one instead. This lets us process the waiting list in registration ID order.

## 5. Testing Approach

We used JUnit and Maven to test our project. Each member wrote tests for their assigned features. Our tests cover validation, service methods and database operations.

LoginServiceTest, ConferenceServiceTest and ParticipantServiceTest.

<img width="252" height="122" alt="Screenshot 2026-11-05 at 7 12 14 PM" src="https://github.com/user-attachments/assets/2df0ed20-b835-4223-864e-ca8b8abd51db" />

All 18 service tests passed in this individual test run. This screenshot does not represent the full integrated test suite. Subscription DAO tests are also part of Manal's assigned database testing work.

## 6. Team Responsibilities

| Member | Assigned work and contributions |
| --- | --- |
| Mathieu Bernardin | Signup, administrator panel, administrative reports, database access, password hashing, logging, scene management, password DAO tests and README. |
| Manal Fayyaz | Login, create/edit conference, participant panel, registration and waiting-list logic, interface mockups, subscription DAO and three service test classes, and design document. |
| Mohammad Al Mousa | My Profile, My Subscriptions, styling, English/French localization, conference and user DAO tests. |
