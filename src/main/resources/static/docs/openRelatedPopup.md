Purpose
The openRelatedPopup method is responsible for opening a popup that displays a list of leads in an embedded iframe. Users can select a lead from the list, and the selected lead's details (e.g., lead ID and owner) are populated into the appropriate form fields in the task creation or editing forms.

Code Explanation
Check if Popup is Already Open

The method first checks if the iframe (#leads-site-visit) is already present in the relatedListContainer.
If the iframe exists, it simply makes the container visible and exits the function.
Create and Configure the Iframe

If the iframe does not exist, a new iframe is created.
The iframe's src is set to leads_site_visited.html, which loads the leads list.
The iframe is styled to take up the full width and height of the container, with no border.
The editingTaskId is passed as an attribute to the iframe for context.
Handle Iframe Load Event

Once the iframe is loaded, its document is accessed to interact with the content inside.
The method selects the table body (#leads-table-body) and retrieves all rows (tr) from the leads table.
Add Click Event to Each Row

For each row in the table, a click event listener is added.
When a row is clicked, the lead ID (data-lead-id) and lead owner (text content of .dataValueCell) are extracted.
Populate Selected Lead Details

If the New Task Form is open (taskFormContainer is visible):
The relatedTo field is updated with the selected lead's ID and owner.
An input event is dispatched to trigger any associated event listeners.
If the Edit Task Form is open (editingTaskId is set):
The editRelatedTo field is updated similarly.
Close the Popup

After selecting a lead, the popup is hidden.
Append the Iframe and Show the Popup

The iframe is appended to the relatedListContainer.
The container is made visible.
UI Flow
Trigger

The method is triggered when the user clicks the "Related To" button in the task creation or editing forms.
Popup Display

If the popup is already open, it is simply displayed.
If not, an iframe is created and loaded with the leads list.
Iframe Content

The iframe loads the leads_site_visited.html page, which contains a table of leads.
Lead Selection

The user clicks on a row in the table to select a lead.
The lead's ID and owner are extracted and populated into the appropriate form fields:
New Task Form: Updates the relatedTo field.
Edit Task Form: Updates the editRelatedTo field.
Popup Close

After selecting a lead, the popup is automatically closed.
UI Elements Involved
Popup Container: #relatedListContainer
Holds the iframe displaying the leads list.
Iframe: #leads-site-visit
Displays the leads_site_visited.html page.
Task Form Fields:
#relatedTo: Field in the New Task Form.
#editRelatedTo: Field in the Edit Task Form.
Example Flow
User Action:

The user clicks the "Related To" button in the New Task Form.
Popup Opens:

The iframe loads the leads list.
Lead Selection:

The user clicks on a lead in the table.
The lead's ID and owner are populated into the relatedTo field.
Popup Closes:

The popup is hidden after the lead is selected.