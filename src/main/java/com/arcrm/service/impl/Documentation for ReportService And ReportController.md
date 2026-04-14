Documentation for ReportService.java and ReportController.java
Overview
The provided files implement a reporting system in a Spring Boot application. The ReportService class contains the business logic for generating reports, while the ReportController class exposes RESTful endpoints for interacting with the reporting functionality.

ReportService.java
Purpose
The ReportService class handles the core logic for creating, updating, retrieving, and generating reports. It interacts with the database using JPA repositories and provides methods for advanced filtering, grouping, and aggregation.

Key Dependencies
Spring Framework: For dependency injection and service annotations.
JPA: For database interaction.
Jackson: For JSON parsing.
Lombok: For logging (@Slf4j).
EntityManager: For dynamic query generation.
Methods
Basic CRUD Operations
getAllReports()

Retrieves all reports from the database.
Returns: List<Report>
getReportById(Long reportId)

Fetches a report by its ID.
Returns: Report or null if not found.
createReport(Report report)

Saves a new report to the database.
Returns: The saved Report.
updateReport(Long reportId, Report report)

Updates an existing report's fields if they are not empty.
Returns: The updated Report or null if the report does not exist.
Report Retrieval
getReportsByUserId(String userId)
Retrieves all reports created by a specific user.
Returns: List<Report>
Report Generation
generateReport(Long reportId, String entityName, List<Map<String, String>> params)

Generates a report based on filters and field selections.
Parameters:
reportId: ID of the report.
entityName: Entity type (lead, callHistory, task).
params: List of filter criteria.
Returns: ResponseEntity<?> containing the generated report data.
generateReportNormal(Long reportId, String entityName, List<Map<String, String>> params, Integer page, Integer size, Integer groupSize)

Generates a paginated report with grouping.
Parameters:
page: Current page number.
size: Number of records per group.
groupSize: Number of groups per page.
Returns: ResponseEntity<?> containing grouped report data.
generateReportUsage(Long reportId, List<Map<String, String>> params, String entityName)

Generates a usage report grouped by time categories (e.g., Today, Yesterday).
Returns: ResponseEntity<?> containing grouped usage data.
Helper Methods
getAuthorityPredicate(Root<?> root, CriteriaBuilder criteriaBuilder, String entityName)

Generates predicates based on user roles (e.g., EMPLOYEE, MANAGER).
getOtherPredicate(CriteriaBuilder criteriaBuilder, Path<?> path, String operation, String value, String jsonField)

Handles non-date filter operations (e.g., equals, like, beginsWith).
getDatePredicate(CriteriaBuilder criteriaBuilder, Path<?> path, String value, DateTimeFormatter formatter, String jsonField)

Handles date-based filter operations (e.g., Today, Last_7_Days).
getPath(Root<?> root, String key)

Resolves a field path for dynamic queries.
getCurrentUsername()

Retrieves the username of the currently authenticated user.
getCurrentUserAuthority()

Retrieves the authority/role of the currently authenticated user.
ReportController.java
Purpose
The ReportController class provides RESTful endpoints for interacting with the reporting system. It delegates the business logic to the ReportService.

Key Dependencies
Spring Framework: For REST API annotations (@RestController, @RequestMapping, etc.).
ReportService: For business logic.
Endpoints
Basic CRUD Operations
GET /api/reports

Retrieves all reports.
Returns: List<Report>
GET /api/reports/{reportId}

Fetches a report by its ID.
Returns: Report
POST /api/reports

Creates a new report.
Request Body: Report
Returns: The created Report.
PUT /api/reports/{reportId}

Updates an existing report.
Request Body: Report
Returns: The updated Report.
Report Retrieval
GET /api/reports/user/{userId}
Retrieves all reports created by a specific user.
Returns: List<Report>
Report Generation
POST /api/reports/generate/{reportId}/{entityName}

Generates a report based on filters and field selections.
Request Body: List<Map<String, String>>
Returns: ResponseEntity<?> containing the generated report data.
POST /api/reports/generateNormalReport/{reportId}/{entityName}

Generates a paginated report with grouping.
Query Parameters:
page: Current page number.
size: Number of records per group.
groupSize: Number of groups per page.
Request Body: List<Map<String, String>>
Returns: ResponseEntity<?> containing grouped report data.
GET /api/reports/generateUsageReport/{reportId}/{entityName}

Generates a usage report grouped by time categories.
Returns: ResponseEntity<?> containing grouped usage data.
Notes
Security: The ReportService uses Spring Security to determine the current user's role and authority.
Dynamic Queries: The service leverages JPA's CriteriaBuilder for constructing dynamic queries based on user input.
Error Handling: Exceptions during report generation are logged and returned as HTTP 500 responses.
Pagination: The generateReportNormal method supports pagination and grouping for large datasets.
