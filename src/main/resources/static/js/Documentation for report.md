Documentation for report.js
Overview
The report.js file is responsible for managing the functionality of the reports page in the CRM application. It handles fetching, displaying, editing, cloning, and customizing reports. The file interacts with the backend API to retrieve report data and perform operations such as editing or cloning reports.

Features
Fetch and Display Reports:

Fetches all reports from the backend API (/api/reports).
Organizes reports into sections based on their reportFor attribute (e.g., Leads, Tasks, Users).
Displays reports as cards with details such as name, description, and actions.
Edit and Clone Reports:

Allows users to edit or clone reports via a modal dialog.
Updates report details such as name, description, and access type (public/private).
Sends updated or cloned report data to the backend API.
Customize Reports:

Redirects users to the report builder page (report_builder.html) for further customization.
Navigate to Report Generation:

Redirects users to the appropriate report generation page (generate_report.html, generate_report_normal.html, or generate_usage_report.html) based on the report type and entity.
Functions
1. fetchAndRenderReports()
Purpose: Fetches all reports from the backend API and renders them on the page.
API Endpoint: /api/reports
Steps:
Fetches reports data.
Groups reports by their reportFor attribute.
Creates sections for each group and populates them with report cards.
Adds click event listeners to report cards for navigation and editing.
2. openMenu(e, reportId)
Purpose: Toggles the visibility of the menu for a specific report card.
Parameters:
e: Event object.
reportId: ID of the report whose menu is being toggled.
Behavior:
Prevents default event propagation.
Toggles the display of the menu associated with the report card.
3. openEditOrCloneModal(e, link, report)
Purpose: Opens a modal dialog for editing or cloning a report.
Parameters:
e: Event object.
link: The clicked link element (Edit or Clone).
report: The report object to be edited or cloned.
Behavior:
Creates a modal dialog with input fields for report details.
Handles saving changes or cloning the report via API calls.
4. Modal Save Button Logic
Edit Report:
Sends a PUT request to /api/reports/{reportId} with updated report data.
Reloads the page upon successful edit.
Clone Report:
Sends a POST request to /api/reports with cloned report data.
Redirects to the report builder page for the new report.
5. Navigation Logic
Report Card Click:
Redirects to the appropriate report generation page based on the reportType and reportEntity attributes of the report.
Event Listeners
1. DOMContentLoaded
Purpose: Initializes the page by fetching and rendering reports.
Behavior:
Calls fetchAndRenderReports() to populate the page with report data.
API Endpoints Used
GET /api/reports:

Fetches all reports.
Returns an array of report objects.
PUT /api/reports/{reportId}:

Updates an existing report.
Requires the report ID and updated report data.
POST /api/reports:

Creates a new report (used for cloning).
Requires the cloned report data.
Dependencies
Backend API: The file interacts with the backend API to fetch, edit, and clone reports.
HTML Structure: The file relies on the structure defined in reports.html for rendering reports and modals.
Example Usage
Fetch and Display Reports
Edit Report
;
Clone Report
Notes
The file dynamically creates sections and cards based on the fetched report data.
The modal dialog for editing and cloning is created dynamically and removed after use.
The file ensures smooth navigation between different pages of the CRM application.

Documentation for All Files
1. report_builder.js
Overview
The report_builder.js file is responsible for managing the functionality of the report builder page. It allows users to select fields, define filters, and customize reports before saving them.

Features
Field Selection:

Provides options to select fields for rows, columns, and data.
Supports moving fields between available and selected lists.
Prefilter Conditions:

Allows users to define prefilter conditions for the report.
Handles date fields and condition changes dynamically.
Save Report:

Saves the customized report by sending data to the backend API.
Functions
populateAvailableFields(reportEntity):

Populates the list of available fields based on the selected report entity.
moveFields(direction, buttonElement):

Moves fields between available and selected lists.
getSelectedFields():

Retrieves the selected fields for rows, columns, and data.
saveReport():

Sends the customized report data to the backend API.
API Endpoints Used
POST /api/reports: Saves the customized report.
2. generate_report.js
Overview
The generate_report.js file handles the functionality of generating pivot-style reports. It fetches report data and renders it in a table format.

Features
Fetch Report Structure:

Retrieves the structure of the report from the backend API.
Fetch Report Data:

Fetches the data for the report based on filters.
Render Table:

Dynamically generates a table with rows, columns, and aggregated data.
Functions
fetchReportStructure(reportId):

Fetches the structure of the report.
fetchReportData(reportId, reportEntity, filter):

Fetches the data for the report.
renderTable(dataToRender):

Renders the report data in a table format.
API Endpoints Used
GET /api/reports/{reportId}: Fetches the report structure.
GET /api/reports/generate/{reportId}/{reportEntity}: Fetches the report data.
3. generate_report_normal.html
Overview
This HTML file provides the structure for generating normal (non-pivot) reports. It includes placeholders for filters, pagination controls, and a table to display the report data.

Features
Filter Options:

Allows users to apply filters to the report.
Pagination Controls:

Provides controls for navigating through paginated data.
Export Modal:

Includes a modal for exporting the report.
Key Elements
#filterOptions:

Container for filter options.
#pagination-controls:

Container for pagination controls.
#exportReportModal:

Modal for exporting the report.
4. generate_usage_report.html
Overview
This HTML file is designed for generating usage reports. It includes sections for filters, grouped tables, and export functionality.

Features
Grouped Tables:

Displays data in grouped tables.
Filter Options:

Allows users to apply filters to the report.
Export Modal:

Includes a modal for exporting the report.
Key Elements
#filterOptions:

Container for filter options.
#reportTablesContainer:

Container for grouped tables.
#exportReportModal:

Modal for exporting the report.
5. generate_report.html
Overview
This HTML file provides the structure for generating pivot-style reports. It includes placeholders for filters, drilldown paths, and a table to display the report data.

Features
Drilldown Paths:

Displays drilldown paths for navigating hierarchical data.
Filter Options:

Allows users to apply filters to the report.
Export Modal:

Includes a modal for exporting the report.
Key Elements
#filterOptions:

Container for filter options.
#drilldownPathContainer:

Container for drilldown paths.
#exportReportModal:

Modal for exporting the report.
6. report_builder.html
Overview
This HTML file provides the structure for the report builder page. It includes sections for field selection, filters, and group selection.

Features
Field Selection:

Allows users to select fields for rows, columns, and data.
Prefilter Conditions:

Provides options to define prefilter conditions.
Group Selection:

Allows users to group data for the report.
Key Elements
#field-selections-pivot:

Container for pivot-style field selection.
#field-selections-normal:

Container for normal field selection.
#prefilter-conditions:

Container for prefilter conditions.
7. reports.html
Overview
This HTML file provides the structure for the reports page. It displays all available reports grouped by their type.

Features
Report Cards:

Displays reports as cards with details such as name and description.
Sections:

Groups reports into sections based on their type.
Edit and Clone Options:

Provides options to edit or clone reports.
Key Elements
#reports-container:
Container for all report sections and cards.
8. report.js
Overview
The report.js file handles the functionality of the reports page. It fetches and displays reports, and provides options to edit, clone, or customize them.

Features
Fetch and Display Reports:

Fetches all reports and organizes them into sections.
Edit and Clone Reports:

Opens a modal dialog for editing or cloning reports.
Customize Reports:

Redirects users to the report builder page for customization.
Functions
fetchAndRenderReports():

Fetches and renders all reports.
openMenu(e, reportId):

Toggles the visibility of the menu for a report card.
openEditOrCloneModal(e, link, report):

Opens a modal dialog for editing or cloning a report.
API Endpoints Used
GET /api/reports: Fetches all reports.
PUT /api/reports/{reportId}: Updates a report.
POST /api/reports: Creates a new report (used for cloning).
Notes
Each file is designed to handle specific aspects of the CRM application's reporting functionality.
The JavaScript files interact with the backend API to fetch, update, and save data.
The HTML files provide the structure and placeholders for dynamic content rendered by the JavaScript files.