This code dynamically generates a detailed view of a task, including its metadata, description, reference link, and task transitions. It supports both view mode and edit/add mode, allowing users to view or modify task details. Additionally, it fetches and renders task transitions as a flowchart.

Key Components
1. Task Details Section
Purpose: Displays task details such as task name, assigned user, due date, status, description, and reference link.
Dynamic Behavior:
If in edit/add mode (isEditMode or isAddMode is true):
Fields are rendered as editable inputs (e.g., text inputs, dropdowns).
If in view mode:
Fields are displayed as plain text or read-only values.
Code Example:
Editable Mode: Displays an input field for the task name.
View Mode: Displays the task name as plain text.
2. Task Transitions Section
Purpose: Displays the history of task transitions (e.g., status changes, assigned users, comments) as a flowchart.
Dynamic Behavior:
This section is only added if the current view type is tasks and the user is not in add mode (!isAddMode).
Adds a placeholder for the task transitions flowchart.
3. Fetching Task Transitions
Purpose: Fetches task transition data from the backend API and renders it as a flowchart.
API Call:
;
Sends a GET request to /api/tasks/taskTransition/${record.id}.
If successful, calls renderTaskTransitions(transitions) to render the flowchart.
If an error occurs, displays an error message in the flowchart container.
4. Rendering Task Transitions
Purpose: Dynamically generates a flowchart to visualize task transitions.
Flowchart Structure:
Each transition is represented as a "node" with details such as status, assigned user, comments, and timestamps.
Arrows (➡️) are added between nodes to indicate the flow.

Node Structure:
Each node contains:
Task name
Status
Assigned user
Comments
Car (if applicable)
Created and modified timestamps
Arrow:
An arrow (➡️) is added between nodes to indicate the sequence of transitions.
UI Flow
Task Details Rendering:

The content variable is populated with task details.
If in edit/add mode, fields are rendered as editable inputs.
If in view mode, fields are displayed as plain text.
Task Transitions Section:

If the current view type is tasks and the user is not in add mode, a placeholder for the task transitions flowchart is added.
Fetching Task Transitions:

The task transitions are fetched from the backend API using the task ID.
If successful, the transitions are passed to renderTaskTransitions() for rendering.
If an error occurs, an error message is displayed.
Rendering Task Transitions:

Each transition is rendered as a node in the flowchart.
Arrows are added between nodes to indicate the flow.

Error Handling
If the task transitions fail to load:
Displays: Failed to load task transitions.
If no transitions are available:
Displays: No transitions available.
