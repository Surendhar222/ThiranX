# ThiranX - Task Management System

ThiranX is a console-based task management and tracking application designed for organizational workflow efficiency. It allows managers to create and assign jobs, while providing employees with a platform to track their tasks and update their progress.

## Features

- **Staff Authentication**: Secure login and registration system for employees and managers.
- **Job Management**: Complete lifecycle tracking of tasks (Jobs), including creation, allocation, and status updates.
- **Role-Based Access**: Specialized dashboards for Managers (administrative tools) and Employees (task execution tools).
- **State Tracking**: Detailed history logs for every job status change.
- **System Alerts**: Real-time notifications for task assignments and status updates.
- **Staff Directory**: View and manage the organizational hierarchy and reporting structures.

## Architecture

The project follows a modular **Model-View** architectural pattern:
- **Models**: Handle data validation, business logic, and repository interaction.
- **Views**: Manage console-based user interface, menu navigation, and input prompts.
- **Data Layer**: A centralized in-memory repository (`ThiranXDB`) manages the lifecycle of all domain objects (Staff, Jobs, Alerts).

## Technical Details

- **Language**: Java
- **Logic Style**: Traditional imperative programming (utilizing index-based loops and standard conditionals).
- **Data Store**: Singleton-based in-memory storage (non-persistent).

## Getting Started

### Prerequisites
- Java Development Kit (JDK) 8 or higher.

### Compilation
To compile the project, run the following command from the root directory:
```bash
javac -d out/production/ThiranX -sourcepath src src/Main.java
```

### Running the Application
After compilation, execute the main application:
```bash
java -cp out/production/ThiranX Main
```

## Usage Flow
1. **Launch**: Start the application to see the landing menu.
2. **Registration**: The first user to sign up is automatically granted Manager privileges.
3. **Dashboard**: Access different features based on your assigned access level.
4. **Task Lifecycle**: Managers create jobs -> Assign to staff -> Staff updates status -> History is logged and alerts are sent.
