Explanation of Methods and UI Flows
1. Method: loadAddUserPage()
Purpose
This method is responsible for loading the adduser.html page into an iframe (accountContentFrame) and hiding the main user list content (usersContent).

Code
Flow
Trigger:

The user clicks the "+ Add" button in the toolbar of the users.html page.
Execution:

The usersContent section (which contains the user list) is hidden by setting its display to none.
The accountContentFrame iframe is updated to load the adduser.html page.
The iframe is made visible by setting its display to block.
Result:

The adduser.html page is displayed in the iframe, allowing the user to add a new user.
2. Method: cancelAddUser()
Purpose
This method cancels the "Add User" operation and restores the main user list view.

Code
Flow
Trigger:

The user clicks the "Cancel" button in the adduser.html form.
Execution:

The usersContent section is made visible again by setting its display to block.
The accountContentFrame iframe is cleared by setting its src to an empty string.
The iframe is hidden by setting its display to none.
Result:

The user is returned to the main user list view.
3. Method: adduser(event)
Purpose
This method handles the submission of the "Add User" form, sending the user data to the backend API for saving.

Code
Flow
Trigger:

The user fills out the "Add User" form in adduser.html and clicks the "Save" button.
Execution:

The form submission is prevented using event.preventDefault().
The form data is collected and a unique userId is generated using the user's name and mobile number.
The data is sent to the /api/adduser endpoint using a POST request.
Result:

If the API call is successful, the user is notified with a success message, and the form is reset.
If the API call fails, an error message is displayed.
4. Method: openUserPopup()
Purpose
This method opens a popup to allow the user to select a reporting person.

Code
Flow
Trigger:

The user clicks the "Reporting To" icon in the "Add User" form.
Execution:

The userPopup element is made visible by setting its display to flex.
Result:

A popup containing an iframe (users.html) is displayed, allowing the user to select a reporting person.
5. Method: closeUserPopup()
Purpose
This method closes the "Reporting To" popup.

Code
Flow
Trigger:

The user clicks the "×" button in the "Reporting To" popup.
Execution:

The userPopup element is hidden by setting its display to none.
Result:

The popup is closed.
6. Method: selectUser(userName, email)
Purpose
This method handles the selection of a user from the users.html popup and updates the "Reporting To" field in the parent form.

Code
Flow
Trigger:

The user clicks on a user row in the users.html popup.
Execution:

The selected user's name and email are sent to the parent window using postMessage.
The userPopup is closed.
Result:

The "Reporting To" field in the parent form is updated with the selected user's name.
7. Method: populateTemplateDropdown()
Purpose
This method populates the template dropdown with available templates for the user list.

Code
Flow
Trigger:

Automatically called when the users.html page is loaded.
Execution:

Fetches templates from the /api/template/all?pageId=users endpoint.
Populates the templateDropdown with the fetched templates.
Result:

The dropdown is updated with the available templates.
UI Flows
1. Adding a User
The user clicks the "+ Add" button.
The adduser.html page is loaded in the iframe.
The user fills out the form and clicks "Save".
The user data is sent to the backend, and the form is reset on success.
2. Selecting a Reporting Person
The user clicks the "Reporting To" icon.
The users.html popup is displayed.
The user selects a person, and the popup is closed.
The "Reporting To" field is updated with the selected person's name.
3. Managing Templates
The template dropdown is populated when the page loads.
The user can select a template to customize the user list view.
