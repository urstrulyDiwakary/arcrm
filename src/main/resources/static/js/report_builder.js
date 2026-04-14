let allFields = [];
let dateFields = [];
let dateTimeFields = [];
let timeFields = [];
const allCallHistoryFields = [
  {
    name: "id",
    label: "Calls",
    type: "text",
    searchId: "id",
  },
  {
    name: "callerName",
    label: "Caller Name",
    type: "user",
    searchId: "callerName",
  },
  {
    name: "startTime",
    label: "Start Time",
    type: "dateTime",
    searchId: "startTime",
  },
  {
    name: "contactName",
    label: "Contact Name",
    type: "text",
    searchId: "contactName",
  },
  {
    name: "contactPhoneNumber",
    label: "Contact Phone Number",
    type: "phone",
    searchId: "contactPhoneNumber",
  },
  { name: "callType", label: "Call Type", type: "text", searchId: "callType" },
  {
    name: "callDuration",
    label: "Call Duration",
    type: "number",
    searchId: "callDuration",
  },
  {
    name: "feedback",
    label: "Feedback",
    type: "textarea",
    searchId: "feedback",
  },
  { name: "notes", label: "Notes", type: "textarea", searchId: "notes" },
  {
    name: "callerPhoneNo",
    label: "Caller Phone No",
    type: "phone",
    searchId: "callerPhoneNo",
  },
  { name: "endTime", label: "End Time", type: "dateTime", searchId: "endTime" },
  { name: "lead", label: "Lead", type: "text", searchId: "lead" },
  { name: "answered", label: "Answered", type: "text", searchId: "answered" },
  {
    name: "unanswered",
    label: "Unanswered",
    type: "text",
    searchId: "unanswered",
  },
  { name: "size", label: "Size", type: "text", searchId: "size" },
  {
    name: "callRecordFile",
    label: "Recording",
    type: "file",
    searchId: "callRecordFile",
  },
];
const allTaskFields = [
  { name: "taskId", label: "Task ID", type: "number", searchId: "taskId" },
  { name: "taskName", label: "Task Name", type: "text", searchId: "taskName" },
  {
    name: "description",
    label: "Description",
    type: "textarea",
    searchId: "description",
  },
  { name: "status", label: "Status", type: "enum", searchId: "status" },
  { name: "dueDate", label: "Due Date", type: "dateTime", searchId: "dueDate" },
  {
    name: "assignedTo",
    label: "Assigned To",
    type: "text",
    searchId: "assignedTo",
  },
  {
    name: "lead.contactName",
    label: "Lead",
    type: "text",
    searchId: "lead.contactName",
  },
  {
    name: "comments",
    label: "Comments",
    type: "textarea",
    searchId: "comments",
  },
  {
    name: "createdTime",
    label: "Created Time",
    type: "dateTime",
    searchId: "createdTime",
  },
  {
    name: "modifiedTime",
    label: "Modified Time",
    type: "dateTime",
    searchId: "modifiedTime",
  },
  {
    name: "lastViewed",
    label: "Last Viewed",
    type: "dateTime",
    searchId: "lastViewed",
  },
  {
    name: "oppurtunity",
    label: "Opportunity",
    type: "text",
    searchId: "oppurtunity",
  },
  {
    name: "referenceLink",
    label: "Reference Link",
    type: "text",
    searchId: "referenceLink",
  },
  { name: "car", label: "Car", type: "text", searchId: "car" },
];
const allUsersFields = [
  { name: "email", label: "Email", type: "text", searchId: "user.email" },
  {
    name: "username",
    label: "Username",
    type: "text",
    searchId: "user.username",
  },
  { name: "profile", label: "Profile", type: "enum", searchId: "user.profile" },
  { name: "role", label: "Role", type: "text", searchId: "user.role" },
  { name: "mobile", label: "Mobile", type: "text", searchId: "user.mobile" },
  {
    name: "reportingTo",
    label: "Reporting To",
    type: "text",
    searchId: "user.reportingTo",
  },
  {
    name: "userStatus",
    label: "User Status",
    type: "text",
    searchId: "user.userStatus",
  },
  {
    name: "loginAllowed",
    label: "Login Allowed",
    type: "text",
    searchId: "user.loginAllowed",
  },
  { name: "screen", label: "Screen", type: "text", searchId: "audit.screen" },
  {
    name: "activity",
    label: "Activity",
    type: "text",
    searchId: "audit.activity",
  },
  {
    name: "details",
    label: "Details",
    type: "text",
    searchId: "audit.details",
  },
  { name: "device", label: "Device", type: "text", searchId: "audit.device" },
  { name: "time", label: "Time", type: "dateTime", searchId: "audit.time" },
];
document.addEventListener("DOMContentLoaded", () => {
  // Fetch report data if reportId is present in URL
  const urlParams = new URLSearchParams(window.location.search);
  const reportId = urlParams.get("reportId");
  const reportEntity = urlParams.get("reportEntity");
  // Fetch all fields data
  if (reportEntity === "lead") {
    fetch("/api/forms/leads")
      .then((response) => response.json())
      .then((data) => {
        form = JSON.parse(JSON.stringify(data)); // Store form data in global variable
        data.groups.forEach((group) => {
          group.fields.forEach((field) => {
            if (group.name === "wonInfo") {
              field.searchId = `wonInfo.${
                field.jsonKey ? "wonInfoExtnAttr." : ""
              }${field.name}`;
            } else if (group.name === "sourceInfo") {
              field.searchId = `sourceInfo.${
                field.jsonKey ? "sourceInfoExtnAttr." : ""
              }${field.name}`;
            } else if (group.name === "leadHistory") {
              field.searchId = `leadHistory.${field.name}`;
            } else if (group.name === "lastCallInfo") {
              field.searchId = `lastCallInfo.${field.name}`;
            } else {
              field.searchId = `${field.jsonKey ? "leadInfoExtnAttr." : ""}${
                field.name
              }`;
            }
            if (field.type === "date") {
              dateFields.push(field.searchId); // Store date fields in global variable
            }
            if (field.type === "dateTime") {
              dateTimeFields.push(field.searchId); // Store datetime fields in global variable
            }
          });
        });
        allFields = data.groups.flatMap((group) => group.fields); // Extract all fields from groups
        allFields = allFields.filter((field) => field.visible === true); // Filter out fields that are not visible
        fetchReportData();
      })
      .catch((error) => console.error("Error fetching fields:", error));
  } else if (reportEntity === "callHistory") {
    allFields = allCallHistoryFields;
    allFields.forEach((field) => {
      if (field.type === "date") {
        dateFields.push(field.searchId); // Store date fields in global variable
      }
      if (field.type === "dateTime") {
        dateTimeFields.push(field.searchId); // Store datetime fields in global variable
      }
      if (field.type === "time") {
        timeFields.push(field.searchId); // Store datetime fields in global variable
      }
    });
    fetchReportData();
  } else if (reportEntity === "task") {
    allFields = allTaskFields;
    allFields.forEach((field) => {
      if (field.type === "date") {
        dateFields.push(field.searchId); // Store date fields in global variable
      }
      if (field.type === "dateTime") {
        dateTimeFields.push(field.searchId); // Store datetime fields in global variable
      }
      if (field.type === "time") {
        timeFields.push(field.searchId); // Store datetime fields in global variable
      }
    });
    fetchReportData();
  } else if (reportEntity === "user") {
    allFields = allUsersFields;
    allFields.forEach((field) => {
      if (field.type === "date") {
        dateFields.push(field.searchId); // Store date fields in global variable
      }
      if (field.type === "dateTime") {
        dateTimeFields.push(field.searchId); // Store datetime fields in global variable
      }
      if (field.type === "time") {
        timeFields.push(field.searchId); // Store datetime fields in global variable
      }
    });
    fetchReportData();
  }

  function fetchReportData() {
    populateAvailableFields(reportEntity);

    if (reportId) {
      fetch(`/api/reports/${reportId}`)
        .then((response) => response.json())
        .then((data) => {
          if (data) {
            // Populate the UI with the fetched report data
            // document.querySelector('#report-name').value = data.reportName || '';
            // document.querySelector('#report-description').value = data.reportDescription || '';

            // Parse and populate field selections
            if (data.reportType === "normal") {
              document.querySelector("#field-selections-normal").style.display =
                "block";
              document.querySelector("#field-selections-pivot").style.display =
                "none";
            } else {
              document.querySelector("#field-selections-normal").style.display =
                "none";
              document.querySelector("#field-selections-pivot").style.display =
                "block";
            }

            const fieldSelection = JSON.parse(data.fieldSelection || "{}");
            populateSelectedFields(fieldSelection, data.reportType);
            // Parse and populate prefilter conditions
            const filterCriteria = JSON.parse(data.filterCriteria || "{}");
            populatePrefilterConditions(filterCriteria);

            // Parse and populate report screen filters
            const filters = JSON.parse(data.filters || "[]");
            populateReportScreenFilters(filters);

            if (data.reportType === "normal") {
              const groupSelection = JSON.parse(data.groupSelection || "{}");
              const groupSelect = document.querySelector("#group-selection");
              groupSelect.style.display = "block";
              populateGroupSelection(groupSelection);
            }
          }
        })
        .catch((error) => console.error("Error fetching report data:", error));
    }
  }
  //   function populateSelectedFields(fieldSelection, reportType) {
  //     const fieldSelectionsSection = document.querySelector(
  //       reportType === "normal"
  //         ? "#field-selections-normal"
  //         : "#field-selections-pivot"
  //     );
  //     const selectionBoxes =
  //       fieldSelectionsSection.querySelectorAll(".selection-box");
  //     if(reportType === "normal") {
  //       selectionBoxes.forEach((selectionBox) => {

  //       });
  //     }
  //     else{
  //     selectionBoxes.forEach((selectionBox) => {
  //       const boxType = selectionBox
  //         .querySelector(".box-header")
  //         .textContent.trim()
  //         .toLowerCase();
  //       const selectedList = selectionBox.querySelector(".selected-fields");
  //       selectedList.innerHTML = ""; // Clear existing fields

  //       if (fieldSelection[boxType]) {
  //         fieldSelection[boxType].forEach((field) => {
  //           const listItem = document.createElement("li");
  //           listItem.id = field.fieldId;
  //           listItem.setAttribute("data-type", field.type);
  //           const checkbox = document.createElement("input");
  //           checkbox.type = "checkbox";
  //           checkbox.id = field.fieldId;

  //           const label = document.createElement("label");
  //           label.htmlFor = field.fieldId;
  //           label.textContent = field.fieldName;

  //           listItem.appendChild(checkbox);
  //           listItem.appendChild(label);

  //           if (boxType === "data" && field.aggregationType) {
  //             const select = document.createElement("select");
  //             const dataOptions = ["Count", "Sum", "Average"];
  //             dataOptions.forEach((optText) => {
  //               const opt = document.createElement("option");
  //               opt.value = optText;
  //               opt.textContent = optText;
  //               if (optText === field.aggregationType) {
  //                 opt.selected = true;
  //               }
  //               select.appendChild(opt);
  //             });
  //             listItem.appendChild(select);
  //           } else {
  //             const span = document.createElement("span"); // Empty span for other boxes
  //             listItem.appendChild(span);
  //           }

  //           selectedList.appendChild(listItem);
  //         });
  //       }
  //     });
  // }
  //   }

  function populateSelectedFields(fieldSelection, reportType) {
    const fieldSelectionsSection = document.querySelector(
      reportType === "normal"
        ? "#field-selections-normal"
        : "#field-selections-pivot"
    );
    const selectionBoxes =
      fieldSelectionsSection.querySelectorAll(".selection-box");

    if (reportType === "normal") {
      selectionBoxes.forEach((selectionBox) => {
        const selectedList = selectionBox.querySelector(".selected-fields");
        // selectedList.innerHTML = ""; // Clear existing fields
        // selectedList.style.gridTemplateColumns = 'auto auto auto auto auto auto auto auto auto';
        fieldSelection.row.forEach((field) => {
          const listItem = document.createElement("li");
          listItem.id = field.fieldId;
          listItem.setAttribute("data-type", field.type);

          const checkbox = document.createElement("input");
          checkbox.type = "checkbox";
          checkbox.id = field.fieldId;
          listItem.appendChild(checkbox);

          const label = document.createElement("label");
          label.htmlFor = field.fieldId;
          label.textContent = field.fieldName;
          label.style.width = "10px";
          listItem.appendChild(label);

          // Order By (select dropdown)
          const orderBySelect = document.createElement("select");
          orderBySelect.classList.add("order-by-select");
          ["Asc", "Desc"].forEach((optText) => {
            const opt = document.createElement("option");
            opt.value = optText;
            opt.textContent = optText;
            if (optText === field.orderBy) {
              opt.selected = true;
            }
            orderBySelect.appendChild(opt);
          });
          orderBySelect.style.width = "10px";
          listItem.appendChild(orderBySelect);

          if (field.type === "number") {
            // Sum Func (checkbox)
            const sumFuncCheckbox = document.createElement("input");
            sumFuncCheckbox.type = "checkbox";
            sumFuncCheckbox.classList.add("sum-func-checkbox");
            sumFuncCheckbox.checked = field.sumFunc || false;
            sumFuncCheckbox.style.width = "10px"; // Default to checked
            listItem.appendChild(sumFuncCheckbox);

            // Avg Func (checkbox)
            const avgFuncCheckbox = document.createElement("input");
            avgFuncCheckbox.type = "checkbox";
            avgFuncCheckbox.classList.add("avg-func-checkbox");
            avgFuncCheckbox.checked = field.avgFunc || false;
            avgFuncCheckbox.style.width = "10px";
            listItem.appendChild(avgFuncCheckbox);

            // Min Func (checkbox)
            const minFuncCheckbox = document.createElement("input");
            minFuncCheckbox.type = "checkbox";
            minFuncCheckbox.classList.add("min-func-checkbox");
            minFuncCheckbox.checked = field.minFunc || false;
            minFuncCheckbox.style.width = "10px";
            listItem.appendChild(minFuncCheckbox);

            // Max Func (checkbox)
            const maxFuncCheckbox = document.createElement("input");
            maxFuncCheckbox.type = "checkbox";
            maxFuncCheckbox.classList.add("max-func-checkbox");
            maxFuncCheckbox.checked = field.maxFunc || false;
            maxFuncCheckbox.style.width = "10px";
            listItem.appendChild(maxFuncCheckbox);
          }
          selectedList.appendChild(listItem);

          // Adjust grid-template-columns for 'normal' report type based on the image
          listItem.style.gridTemplateColumns =
            "auto auto auto auto auto auto auto";
        });
      });
    } else {
      // Existing logic for pivot reports
      selectionBoxes.forEach((selectionBox) => {
        const boxType = selectionBox
          .querySelector(".box-header")
          .textContent.trim()
          .toLowerCase();
        const selectedList = selectionBox.querySelector(".selected-fields");
        selectedList.innerHTML = ""; // Clear existing fields
        // Ensure pivot list items have default grid template columns
        selectedList.style.gridTemplateColumns = "auto 1fr auto";

        if (fieldSelection[boxType]) {
          fieldSelection[boxType].forEach((field) => {
            const listItem = document.createElement("li");
            listItem.id = field.fieldId;
            listItem.setAttribute("data-type", field.type);
            const checkbox = document.createElement("input");
            checkbox.type = "checkbox";
            checkbox.id = field.fieldId;

            const label = document.createElement("label");
            label.htmlFor = field.fieldId;
            label.textContent = field.fieldName;

            listItem.appendChild(checkbox);
            listItem.appendChild(label);

            if (boxType === "data" && field.aggregationType) {
              const select = document.createElement("select");
              const dataOptions = ["Count", "Sum", "Average"];
              dataOptions.forEach((optText) => {
                const opt = document.createElement("option");
                opt.value = optText;
                opt.textContent = optText;
                if (optText === field.aggregationType) {
                  opt.selected = true;
                }
                select.appendChild(opt);
              });
              listItem.appendChild(select);
            } else {
              const span = document.createElement("span"); // Empty span for other boxes
              listItem.appendChild(span);
            }

            selectedList.appendChild(listItem);
          });
        }
      });
    }
  }

  function populatePrefilterConditions(filterCriteria) {
    const prefilterConditionsList = document.querySelector(
      "#prefilter-conditions-list"
    );
    prefilterConditionsList.innerHTML = ""; // Clear existing conditions

    filterCriteria.criteriaList.forEach((condition, index) => {
      const conditionRow = document.createElement("div");
      conditionRow.classList.add("condition-row");
      conditionRow.id = condition.fieldId;

      const conditionConnector = document.createElement("div");
      conditionConnector.classList.add("condition-connector");

      const logicSelect = document.createElement("select");
      logicSelect.classList.add("condition-logic");
      ["AND", "OR"].forEach((logic) => {
        const option = document.createElement("option");
        option.textContent = logic;
        if (index>0 && logic === filterCriteria.operations[index-1]) {
          option.selected = true;
        }
        logicSelect.appendChild(option);
      });

      conditionConnector.appendChild(logicSelect);
      conditionRow.appendChild(conditionConnector);
      if (index == 0) {
        conditionConnector.style.visibility = "hidden";
      }

      const checkbox = document.createElement("input");
      checkbox.type = "checkbox";
      checkbox.setAttribute("data-type", condition.type);
      conditionRow.appendChild(checkbox);

      const fieldSelect = document.createElement("select");
      fieldSelect.classList.add("condition-field");
      allFields.forEach((field) => {
        const optionElement = document.createElement("option");
        optionElement.value = field.searchId;
        optionElement.textContent =
          reportEntity.toUpperCase() + ": " + field.label;
        if (field.searchId === condition.fieldId) {
          optionElement.selected = true;
        }
        fieldSelect.appendChild(optionElement);
      });
      conditionRow.appendChild(fieldSelect);

      const operatorSelect = document.createElement("select");
      operatorSelect.classList.add("condition-operator");
      [
        { label: "is", value: "equals" },
        { label: "is not", value: "notEquals" },
        { label: "begins with", value: "beginsWith" },
        { label: "ends with", value: "endsWith" },
        { label: "contains", value: "contains" },
        { label: "not contains", value: "noContains" },
        { label: "is empty", value: "isEmpty" },
        { label: "is not empty", value: "isNotEmpty" },
      ].forEach((operator) => {
        const operatorOption = document.createElement("option");
        operatorOption.value = operator.value;
        operatorOption.textContent = operator.label;
        if (operator.value === condition.operator) {
          operatorOption.selected = true;
        }
        operatorSelect.appendChild(operatorOption);
      });
      conditionRow.appendChild(operatorSelect);

      const valueInput = document.createElement("input");
      valueInput.type = "text";
      valueInput.classList.add("condition-value");
      valueInput.value = condition.value || "";
      conditionRow.appendChild(valueInput);
      fieldSelect.addEventListener("change", function () {
        handleDateFieldChange(conditionRow);
      });
      handleDateFieldChange(conditionRow, condition.value);
      prefilterConditionsList.appendChild(conditionRow);
    });
  }

  function populateReportScreenFilters(filters) {
    const reportScreen = document.querySelector("#report-screen-filters");
    const selectionBoxes = reportScreen.querySelectorAll(".selection-box");

    selectionBoxes.forEach((selectionBox) => {
      const selectedList = selectionBox.querySelector(".selected-fields");

      filters.forEach((filter) => {
        const listItem = document.createElement("li");
        listItem.id = filter.fieldId;
        listItem.setAttribute("data-type", filter.type);
        listItem.setAttribute("data-select-options", filter.options);
        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.id = filter.fieldId;

        const label = document.createElement("label");
        label.htmlFor = filter.fieldId;
        label.textContent = filter.fieldName;

        listItem.appendChild(checkbox);
        listItem.appendChild(label);

        selectedList.appendChild(listItem);
      });
    });
  }

  function populateGroupSelection(groupSelection) {
    const groupSelect = document.querySelector("#group-selection");

    const selectionBoxes = groupSelect.querySelectorAll(".selection-box");

    selectionBoxes.forEach((selectionBox) => {
      const selectedList = selectionBox.querySelector(".selected-fields");

      groupSelection.forEach((field) => {
        const listItem = document.createElement("li");
        listItem.id = field.fieldId;
        listItem.setAttribute("data-type", field.type);

        const checkbox = document.createElement("input");
        checkbox.type = "checkbox";
        checkbox.id = field.fieldId;
        listItem.appendChild(checkbox);

        const label = document.createElement("label");
        label.htmlFor = field.fieldId;
        label.textContent = field.fieldName;
        label.style.width = "10px";
        listItem.appendChild(label);

        // Order By (select dropdown)
        const orderBySelect = document.createElement("select");
        orderBySelect.classList.add("order-by-select");
        ["Asc", "Desc"].forEach((optText) => {
          const opt = document.createElement("option");
          opt.value = optText;
          opt.textContent = optText;
          if (optText === field.orderBy) {
            opt.selected = true;
          }
          orderBySelect.appendChild(opt);
        });
        orderBySelect.style.width = "10px";
        listItem.style.gridTemplateColumns =
          "auto auto auto auto auto auto auto";
        listItem.appendChild(orderBySelect);
        selectedList.appendChild(listItem);
      });
    });
  }
});

function populateAvailableFields(reportEntity) {
  const availableFieldsSelectList = document.querySelectorAll(
    ".available-fields select"
  );
  availableFieldsSelectList.forEach((availableFieldsSelect) => {
    availableFieldsSelect.innerHTML = ""; // Clear existing options

    allFields.forEach((field) => {
      const option = document.createElement("option");
      option.value = field.searchId;
      option.textContent = reportEntity.toUpperCase() + ": " + field.label;
      option.setAttribute("data-type", field.type);
      if (field.type === "select") {
        option.setAttribute("data-select-options", field.options);
      }
      availableFieldsSelect.appendChild(option);
    });
  });

  // Setup highlighting for the available fields list
}
function moveReportFields(direction, buttonElement) {
  const availableFieldsSelect = buttonElement
    .closest(".main-content")
    .querySelector(".available-fields select");

  // Find the specific ul.selected-fields list associated with the button clicked
  const listContainerDiv = buttonElement.parentElement.nextElementSibling;
  if (
    !listContainerDiv ||
    !listContainerDiv.querySelector("ul.selected-fields")
  ) {
    console.error("Could not find the target list for selected fields.");
    return;
  }
  const actualTargetList = listContainerDiv.querySelector("ul.selected-fields");
  // Identify the type of box (Row, Column, Data) for context-specific actions
  const selectionBox = buttonElement.closest(".selection-box");
  const boxHeaderElement = selectionBox.querySelector(".box-header");
  const boxType = boxHeaderElement
    ? boxHeaderElement.textContent.trim()
    : "Unknown";
  // Determine the current report type based on visible section
  if (direction === "right") {
    // Move from 'Available Fields' to the target Row/Column/Data box
    const selectedOptions = Array.from(availableFieldsSelect.selectedOptions);

    if (selectedOptions.length === 0) {
      alert(
        "Please select at least one field from 'Available Fields' to move."
      );
      return;
    }

    selectedOptions.forEach((option) => {
      // Check if the field is already in the target list
      // This check should use the unique fieldId (option.value) rather than textContent which can be duplicated with custom labels
      const existingFieldIds = Array.from(
        actualTargetList.querySelectorAll("li")
      ).map((li) => li.id);
      if (existingFieldIds.includes(option.value)) {
        alert(`The field "${option.textContent}" is already added exists.`);
        return;
      }
      const fieldName = option.textContent;

      // Create the new list item and its contents
      const listItem = document.createElement("li");
      listItem.setAttribute("data-type", option.getAttribute("data-type"));
      listItem.setAttribute(
        "data-select-options",
        option.getAttribute("data-select-options")
      );
      listItem.id = option.value; // Set the ID to the field's searchId

      const checkbox = document.createElement("input");
      checkbox.type = "checkbox";
      checkbox.id = `checkbox-${option.value}`; // Use a unique ID for the checkbox if needed
      listItem.appendChild(checkbox);

      const label = document.createElement("label");
      label.htmlFor = `checkbox-${option.value}`;
      label.textContent = fieldName;
      listItem.appendChild(label);

      const span = document.createElement("span"); // Empty span for the third column
      listItem.appendChild(span);
      // Set grid template for pivot report list items
      actualTargetList.style.gridTemplateColumns = "auto 1fr auto";

      actualTargetList.appendChild(listItem);
    });
  } else if (direction === "left") {
    // Remove selected fields from the target Row/Column/Data box
    const itemsToRemove = [];
    const listItems = actualTargetList.querySelectorAll("li");

    listItems.forEach((item) => {
      const checkbox = item.querySelector('input[type="checkbox"]');
      if (checkbox && checkbox.checked) {
        itemsToRemove.push(item);
      }
    });

    if (itemsToRemove.length === 0) {
      alert(
        `Please check at least one field in the '${boxType}' box to remove.`
      );
      return;
    }

    itemsToRemove.forEach((item) => {
      actualTargetList.removeChild(item);
    });
  }
}

function moveFields(direction, buttonElement) {
  const availableFieldsSelect = buttonElement
    .closest(".main-content")
    .querySelector(".available-fields select");

  // Find the specific ul.selected-fields list associated with the button clicked
  const listContainerDiv = buttonElement.parentElement.nextElementSibling;
  if (
    !listContainerDiv ||
    !listContainerDiv.querySelector("ul.selected-fields")
  ) {
    console.error("Could not find the target list for selected fields.");
    return;
  }
  const actualTargetList = listContainerDiv.querySelector("ul.selected-fields");

  // Identify the type of box (Row, Column, Data) for context-specific actions
  const selectionBox = buttonElement.closest(".selection-box");
  const boxHeaderElement = selectionBox.querySelector(".box-header");
  const boxType = boxHeaderElement
    ? boxHeaderElement.textContent.trim()
    : "Unknown";

  // Determine the current report type based on visible section
  const isNormalReport =
    document.querySelector("#field-selections-normal").style.display !== "none";

  if (direction === "right") {
    // Move from 'Available Fields' to the target Row/Column/Data box
    const selectedOptions = Array.from(availableFieldsSelect.selectedOptions);

    if (selectedOptions.length === 0) {
      alert(
        "Please select at least one field from 'Available Fields' to move."
      );
      return;
    }

    selectedOptions.forEach((option) => {
      // Check if the field is already in the target list
      // This check should use the unique fieldId (option.value) rather than textContent which can be duplicated with custom labels
      const existingFieldIds = Array.from(
        actualTargetList.querySelectorAll("li")
      ).map((li) => li.id);
      if (existingFieldIds.includes(option.value)) {
        alert(`The field "${option.textContent}" is already added exists.`);
        return;
      }
      const fieldName = option.textContent;

      // Create the new list item and its contents
      const listItem = document.createElement("li");
      listItem.setAttribute("data-type", option.getAttribute("data-type"));
      listItem.id = option.value; // Set the ID to the field's searchId

      const checkbox = document.createElement("input");
      checkbox.type = "checkbox";
      checkbox.id = `checkbox-${option.value}`; // Use a unique ID for the checkbox if needed
      listItem.appendChild(checkbox);

      const label = document.createElement("label");
      label.htmlFor = `checkbox-${option.value}`;
      label.textContent = fieldName;
      label.style.width = "10px";
      listItem.appendChild(label);

      if (isNormalReport) {
        // Order By (select dropdown)
        const orderBySelect = document.createElement("select");
        orderBySelect.classList.add("order-by-select");
        ["Asc", "Desc"].forEach((optText) => {
          const opt = document.createElement("option");
          opt.value = optText;
          opt.textContent = optText;
          orderBySelect.appendChild(opt);
        });
        orderBySelect.style.width = "10px";
        listItem.appendChild(orderBySelect);

        if (option.getAttribute("data-type") === "number") {
          // Sum Func (checkbox)
          const sumFuncCheckbox = document.createElement("input");
          sumFuncCheckbox.type = "checkbox";
          sumFuncCheckbox.classList.add("sum-func-checkbox");
          sumFuncCheckbox.style.width = "10px"; // Default to checked
          listItem.appendChild(sumFuncCheckbox);

          // Avg Func (checkbox)
          const avgFuncCheckbox = document.createElement("input");
          avgFuncCheckbox.type = "checkbox";
          avgFuncCheckbox.classList.add("avg-func-checkbox");
          avgFuncCheckbox.style.width = "10px";
          listItem.appendChild(avgFuncCheckbox);

          // Min Func (checkbox)
          const minFuncCheckbox = document.createElement("input");
          minFuncCheckbox.type = "checkbox";
          minFuncCheckbox.classList.add("min-func-checkbox");
          minFuncCheckbox.style.width = "10px";
          listItem.appendChild(minFuncCheckbox);

          // Max Func (checkbox)
          const maxFuncCheckbox = document.createElement("input");
          maxFuncCheckbox.type = "checkbox";
          maxFuncCheckbox.classList.add("max-func-checkbox");
          maxFuncCheckbox.style.width = "10px";
          listItem.appendChild(maxFuncCheckbox);
        }
        listItem.style.gridTemplateColumns =
          "auto auto auto auto auto auto auto";

        // Set grid template for normal report list items
        //   actualTargetList.style.gridTemplateColumns = 'auto auto auto auto auto auto auto auto auto';
      } else {
        // Pivot report specific fields or general behavior
        if (boxType === "Data") {
          const select = document.createElement("select");
          const dataOptions = ["Count", "Sum", "Average"];
          dataOptions.forEach((optText) => {
            const opt = document.createElement("option");
            opt.value = optText;
            opt.textContent = optText;
            select.appendChild(opt);
          });
          if (dataOptions.length > 0) {
            select.value = dataOptions[0]; // Default to the first option
          }
          listItem.appendChild(select);
        } else {
          const span = document.createElement("span"); // Empty span for the third column
          listItem.appendChild(span);
        }
        // Set grid template for pivot report list items
        actualTargetList.style.gridTemplateColumns = "auto 1fr auto";
      }

      actualTargetList.appendChild(listItem);
    });
  } else if (direction === "left") {
    // Remove selected fields from the target Row/Column/Data box
    const itemsToRemove = [];
    const listItems = actualTargetList.querySelectorAll("li");

    listItems.forEach((item) => {
      const checkbox = item.querySelector('input[type="checkbox"]');
      if (checkbox && checkbox.checked) {
        itemsToRemove.push(item);
      }
    });

    if (itemsToRemove.length === 0) {
      alert(
        `Please check at least one field in the '${boxType}' box to remove.`
      );
      return;
    }

    itemsToRemove.forEach((item) => {
      actualTargetList.removeChild(item);
    });
  }
}

function movePrefilterFields(direction, buttonElement) {
  const availableFieldsSelect = buttonElement
    .closest(".main-content")
    .querySelector(".available-fields select");

  // Find the specific 'prefilter-conditions-list' associated with the button clicked
  const prefilterConditionsList = document.querySelector(
    "#prefilter-conditions-list"
  );
  if (!prefilterConditionsList) {
    console.error("Could not find the 'prefilter-conditions-list'.");
    return;
  }

  if (direction === "right") {
    // Move from 'Available Fields' to the 'prefilter-conditions-list'
    const selectedOptions = Array.from(availableFieldsSelect.selectedOptions);

    if (selectedOptions.length === 0) {
      alert("Please select at least one field from 'Available Fields' to add.");
      return;
    }

    selectedOptions.forEach((option) => {
      // Check if the field is already in the prefilter list
      const existingFields = Array.from(
        prefilterConditionsList.querySelectorAll(".condition-field")
      ).map((span) => span.textContent);
      if (existingFields.includes(option.textContent)) {
        alert(`The field "${option.textContent}" is already added.`);
        return;
      }

      // Create a new condition row
      const conditionRow = document.createElement("div");
      conditionRow.classList.add("condition-row");
      conditionRow.id = option.value; // Set the ID to the field's searchId
      const conditionConnector = document.createElement("div");
      conditionConnector.classList.add("condition-connector");

      const logicSelect = document.createElement("select");
      logicSelect.classList.add("condition-logic");
      ["AND", "OR"].forEach((logic) => {
        const option = document.createElement("option");
        option.textContent = logic;
        logicSelect.appendChild(option);
      });

      conditionConnector.appendChild(logicSelect);
      conditionRow.appendChild(conditionConnector);
      // Add the condition connector (AND/OR) only if there are existing conditions
      if (prefilterConditionsList.children.length === 0) {
        conditionConnector.style.visibility = "hidden"; // Hide the logic select if it's the first condition
      }

      // Add the checkbox
      const checkbox = document.createElement("input");
      checkbox.type = "checkbox";
      checkbox.checked = true;
      checkbox.setAttribute("data-type", option.getAttribute("data-type"));
      conditionRow.appendChild(checkbox);

      // Add the field name
      const fieldSelect = document.createElement("select");
      fieldSelect.classList.add("condition-field");

      // Populate the dropdown with all available fields
      allFields.forEach((field) => {
        const optionElement = document.createElement("option");
        optionElement.value = field.searchId;
        optionElement.textContent = "LEADS:" + field.label;
        if (field.searchId === option.value) {
          optionElement.selected = true; // Mark the current field as selected
        }
        fieldSelect.appendChild(optionElement);
      });

      conditionRow.appendChild(fieldSelect);

      // Add the operator select
      const operatorSelect = document.createElement("select");
      operatorSelect.classList.add("condition-operator");
      [
        { label: "is", value: "equals" },
        { label: "is not", value: "notEquals" },
        { label: "begins with", value: "beginsWith" },
        { label: "ends with", value: "endsWith" },
        { label: "contains", value: "contains" },
        { label: "not contains", value: "noContains" },
        { label: "is empty", value: "isEmpty" },
        { label: "is not empty", value: "isNotEmpty" },
      ].forEach((operator) => {
        const operatorOption = document.createElement("option");
        operatorOption.value = operator.value;
        operatorOption.textContent = operator.label;
        operatorSelect.appendChild(operatorOption);
      });
      conditionRow.appendChild(operatorSelect);

      // Add the value input
      const valueInput = document.createElement("input");
      valueInput.type = "text";
      valueInput.classList.add("condition-value");
      conditionRow.appendChild(valueInput);
      fieldSelect.addEventListener("change", function () {
        handleDateFieldChange(conditionRow);
      });
      handleDateFieldChange(conditionRow); // Call it initially to set the correct state
      // Append the new condition row to the prefilter conditions list
      prefilterConditionsList.appendChild(conditionRow);
    });
  } else if (direction === "left") {
    // Remove selected fields from the 'prefilter-conditions-list'
    const itemsToRemove = [];
    const conditionRows =
      prefilterConditionsList.querySelectorAll(".condition-row");

    conditionRows.forEach((row) => {
      const checkbox = row.querySelector('input[type="checkbox"]');
      if (checkbox && checkbox.checked) {
        itemsToRemove.push(row);
      }
    });

    if (itemsToRemove.length === 0) {
      alert("Please check at least one condition to remove.");
      return;
    }

    itemsToRemove.forEach((row) => {
      prefilterConditionsList.removeChild(row);
    });
  }
}

function handleDateFieldChange(conditionRow, value) {
  const fieldSelect = conditionRow.querySelector(".condition-field");
  const selectedField = fieldSelect.options[fieldSelect.selectedIndex].value;
  const operatorSelect = conditionRow.querySelector(".condition-operator");
  const operator = operatorSelect.options[operatorSelect.selectedIndex].value;

  // Check if the selected field is a date or datetime field
  if (
    dateFields.includes(selectedField) ||
    dateTimeFields.includes(selectedField)
  ) {
    operatorSelect.style.display = "none"; // Hide the operator select
    conditionRow.querySelector(".condition-value").style.display = "none"; // Hide the value input
    // Replace the value input with a select element
    const valueSelect = document.createElement("select");
    valueSelect.classList.add("condition-value-select");
    valueSelect.classList.add("condition-value");
    const options = [
      "Custom",
      "Today",
      "Yesterday",
      "Tomorrow",
      "Last_Week",
      "Current_Week",
      "Next_Week",
      "Last_Month",
      "Current_Month",
      "Next_Month",
      "Last_7_Days",
      "Next_7_Days",
      "Last_30_Days",
      "Next_30_Days",
      "Last_60_Days",
      "Next_60_Days",
      "Last_90_Days",
      "Next_90_Days",
      "1_Quarter",
      "2_Quarter",
      "3_Quarter",
      "4_Quarter",
      "Last_Quarter",
      "Current_Quarter",
      "Next_Quarter",
      "Last_6_Months",
      "Next_6_Months",
      "Current_Year",
      "Next_Year",
      "Last_Year",
      "QTD",
      "MTD",
      "YTD",
      "Date_is_not_empty",
      "Date_is_empty",
    ];

    valueSelect.innerHTML = options
      .map((option) => {
        const label = option
          .replace(/_/g, " ")
          .replace("QTD", "QTD(Quarter Start Till Date)")
          .replace("MTD", "MTD(Month start to till date)")
          .replace("YTD", "YTD(Start of year to till date)")
          .replace("Date is not empty", "Date is not empty")
          .replace("Date is empty", "Date is empty");

        let selectedAttr = "";
        if (value) {
          selectedAttr = value === option ? " selected" : "";
        } else {
          selectedAttr = option === "Today" ? " selected" : "";
        }
        return `<option value="${option}"${selectedAttr}>${label}</option>`;
      })
      .join("");

    // Add change event listener to handle custom date inputs
    valueSelect.addEventListener("change", function (e) {
      handleConditionChange(e, conditionRow, selectedField);
    });
    handleConditionChange({ target: valueSelect }, conditionRow, selectedField); // Call it initially to set the correct state
    // // Replace the existing value input with the new select element
    const existingValueInput = conditionRow.querySelector(
      ".condition-value-select"
    );
    if (existingValueInput) {
      conditionRow.replaceChild(valueSelect, existingValueInput);
    } else {
      
      conditionRow.appendChild(valueSelect);
    }
  } else {
    operatorSelect.style.display = "block"; // Show the operator select
    conditionRow
      .querySelectorAll(".condition-value")
      .forEach((conditionValueInput) => {
        if (conditionValueInput?.style?.display === "none")
          conditionValueInput.style.display = "block"; // Show the value input
      });
    if (conditionRow.querySelector(".condition-value-select")) {
      conditionRow.querySelector(".condition-value-select").style.display =
        "none";
    }
    const customDateInputs = conditionRow.querySelector("#customDateInputs");
    if (customDateInputs) customDateInputs.remove();
  }
}

function handleConditionChange(e, conditionRow, selectedField) {
  const selectedCondition = e.target.value;
  if (selectedCondition === "Custom") {
    const customDateInputs = document.createElement("div");
    customDateInputs.id = "customDateInputs";
    customDateInputs.classList.add("custom-date-inputs");
    customDateInputs.innerHTML = `
                    <label for="${
                      selectedField + "startDate"
                    }" class="custom-date-input">Start Date:</label>
                    <input type="${
                      dateTimeFields.includes(selectedField)
                        ? "datetime-local"
                        : "date"
                    }" class="custom-date-input" placeholder="Start Date" id="${
      selectedField + "startDate"
    }" />
                    <label for="${
                      selectedField + "endDate"
                    }" class="custom-date-input">End Date:</label>
                    <input type="${
                      dateTimeFields.includes(selectedField)
                        ? "datetime-local"
                        : "date"
                    }" class="custom-date-input" placeholder="End Date" id="${
      selectedField + "endDate"
    }" />
                `;
    conditionRow.appendChild(customDateInputs);
  } else {
    // Remove custom date inputs if they exist
    const customDateInputs = conditionRow.querySelector("#customDateInputs");
    if (customDateInputs) customDateInputs.remove();
  }
}

function selectAllFields(checkbox) {
  const selectionBox = checkbox.closest(".selection-box");
  const selectedList = selectionBox.querySelector(".selected-fields");
  const checkboxes = selectedList.querySelectorAll('input[type="checkbox"]');

  checkboxes.forEach((cb) => {
    cb.checked = checkbox.checked; // Set each checkbox to the state of the master checkbox
  });
}
function moveFieldsUpDown(dir, button) {
  const selectionBox = button.closest(".selection-box");
  const selectedList = selectionBox.querySelector(".selected-fields");
  const highlightedItems = Array.from(
    selectedList.querySelectorAll('input[type="checkbox"]:checked')
  );

  if (highlightedItems.length === 0) {
    console.log("No items selected.");
    // Optionally provide user feedback here (e.g., flash the list red)
    return;
  }

  const isMoveUp = dir === "Up"; // Check if the button is the "Up" arrow

  highlightedItems.forEach((highlightedItemCheckBox) => {
    const highlightedItem = highlightedItemCheckBox.closest("li");
    if (isMoveUp) {
      const previousSibling = highlightedItem.previousElementSibling;
      if (previousSibling) {
        selectedList.insertBefore(highlightedItem, previousSibling);
      } else {
        console.log("Item is already at the top.");
      }
    } else {
      // Move Down
      const nextSibling = highlightedItem.nextElementSibling;
      if (nextSibling) {
        selectedList.insertBefore(nextSibling, highlightedItem); // Insert the next item before the current one, effectively swapping them
      } else {
        console.log("Item is already at the bottom.");
      }
    }
  });
}
// function getSelectedFields() {
//   const fieldSelectionsSection = document.querySelector("#field-selections");
//   const selectedFields = { row: [], column: [], data: [] }; // Initialize an object to store selected fields by type
//   const selectionBoxes =
//     fieldSelectionsSection.querySelectorAll(".selection-box");

//   selectionBoxes.forEach((selectionBox) => {
//     const selectedList = selectionBox.querySelector(".selected-fields");
//     const listItems = selectedList.querySelectorAll("li");
//     const boxType = selectionBox
//       .querySelector(".box-header")
//       .textContent.trim()
//       .toLowerCase();

//     listItems.forEach((item) => {
//       const checkbox = item.querySelector('input[type="checkbox"]');
//       if (checkbox) {
//         const fieldName = item.querySelector("label").textContent;
//         const fieldId = item.id; // Get the ID of the field
//         const select = item.querySelector("select");
//         const aggregationType = select ? select.value : null; // Get the aggregation type if available
//         if (boxType === "data") {
//           selectedFields.data.push({ fieldName, fieldId, aggregationType });
//         } else if (boxType === "row") {
//           selectedFields.row.push({ fieldName, fieldId });
//         } else if (boxType === "column") {
//           selectedFields.column.push({ fieldName, fieldId });
//         }
//       }
//     });
//   });

//   return selectedFields;
// }

function getSelectedFields() {
  // Determine the current report type based on visible section
  const isNormalReport =
    document.querySelector("#field-selections-normal").style.display !== "none";

  const fieldSelectionsSection = document.querySelector(
    isNormalReport ? "#field-selections-normal" : "#field-selections-pivot"
  );

  const selectedFields = { row: [], column: [], data: [] }; // Initialize an object to store selected fields by type
  const selectionBoxes =
    fieldSelectionsSection.querySelectorAll(".selection-box");

  selectionBoxes.forEach((selectionBox) => {
    const selectedList = selectionBox.querySelector(".selected-fields");
    const listItems = selectedList.querySelectorAll("li");
    const boxType = selectionBox
      .querySelector(".box-header")
      ?.textContent?.trim()
      .toLowerCase();

    listItems.forEach((item) => {
      // Common properties for all fields
      const fieldName = item.querySelector("label").textContent;
      const fieldId = item.id; // Get the ID of the field
      const fieldType = item.getAttribute("data-type"); // Get the data type of the field

      if (isNormalReport) {
        // Normal report specific properties
        const orderBySelect = item.querySelector(".order-by-select");
        const sumFuncCheckbox = item.querySelector(".sum-func-checkbox");
        const avgFuncCheckbox = item.querySelector(".avg-func-checkbox");
        const minFuncCheckbox = item.querySelector(".min-func-checkbox");
        const maxFuncCheckbox = item.querySelector(".max-func-checkbox");

        const fieldData = {
          fieldName,
          fieldId,
          type: fieldType, // Include type for saving
          orderBy: orderBySelect ? orderBySelect.value : "None",
          sumFunc: sumFuncCheckbox ? sumFuncCheckbox.checked : false,
          avgFunc: avgFuncCheckbox ? avgFuncCheckbox.checked : false,
          minFunc: minFuncCheckbox ? minFuncCheckbox.checked : false,
          maxFunc: maxFuncCheckbox ? maxFuncCheckbox.checked : false,
        };

        selectedFields.row.push(fieldData);
      } else {
        // Pivot report specific properties (original logic)
        const select = item.querySelector("select"); // This is for aggregation type in 'Data' box
        const aggregationType = select ? select.value : null;

        const fieldData = {
          fieldName,
          fieldId,
          type: fieldType, // Include type for saving
        };

        if (boxType === "data") {
          selectedFields.data.push({ ...fieldData, aggregationType });
        } else if (boxType === "row") {
          selectedFields.row.push(fieldData);
        } else if (boxType === "column") {
          selectedFields.column.push(fieldData);
        }
      }
    });
  });

  return selectedFields;
}

function getPrefilterConditions() {
  const prefilterConditions = {criteriaList:[],operations:[]};
  const prefilterConditionsList = document.querySelector(
    "#prefilter-conditions-list"
  );
  const conditionRows =
    prefilterConditionsList.querySelectorAll(".condition-row");

  conditionRows.forEach((row,index) => {
    const checkbox = row.querySelector('input[type="checkbox"]');
    if (checkbox) {
      const fieldName = row.querySelector(".condition-field").value;
      const fieldId = row.id; // Get the ID of the field
      const operatorSelect = row.querySelector(".condition-operator");
      const fieldType = checkbox.getAttribute("data-type");
      let operator = operatorSelect ? operatorSelect.value : null; // Get the operator
      if (dateFields.includes(fieldId) || dateTimeFields.includes(fieldId)) {
        operator = "date";
      }

      let valueInput = null;
      row.querySelectorAll(".condition-value").forEach((input) => {
        if(input.style.display !== "none") {
          valueInput = input; // Get the first visible value input
        }
      });
      let value = valueInput ? valueInput.value : null; // Get the value
      if (value === "Custom") {
        const startDate = row.querySelector("#" + fieldId + "startDate");
        const endDate = row.querySelector("#" + fieldId + "endDate");
        value = JSON.stringify({
          startDate: startDate ? startDate.value : null,
          endDate: endDate ? endDate.value : null,
        });
      }
      prefilterConditions.criteriaList.push({ fieldName, fieldId, operator, value });
      if(index>0){
        const operation = row.querySelector(".condition-logic").value;
        prefilterConditions.operations.push(operation);
      }
    }
  });

  return prefilterConditions;
}

function reportScreenFilter() {
  const reportScreen = document.querySelector("#report-screen-filters");
  const selectedFields = [];
  const selectionBoxes = reportScreen.querySelectorAll(".selection-box");

  selectionBoxes.forEach((selectionBox) => {
    const selectedList = selectionBox.querySelector(".selected-fields");
    const listItems = selectedList.querySelectorAll("li");

    listItems.forEach((item) => {
      const checkbox = item.querySelector('input[type="checkbox"]');
      if (checkbox) {
        const fieldName = item.querySelector("label").textContent;
        const fieldId = item.id; // Get the ID of the field
        const type = item.getAttribute("data-type");
        const options = item.getAttribute("data-select-options");
        selectedFields.push({ fieldName, fieldId, type, options });
      }
    });
  });
  return selectedFields;
}

function getGroupSelection() {
  const groupSelection = document.querySelector("#group-selection");
  const selectedGroups = [];
  const groupListItems = groupSelection.querySelectorAll("li");

  groupListItems.forEach((item) => {
    const checkbox = item.querySelector('input[type="checkbox"]');
    if (checkbox) {
      const fieldName = item.querySelector("label").textContent;
      const fieldId = item.id; // Get the ID of the field
      const orderBySelect = item.querySelector(".order-by-select");
      selectedGroups.push({
        fieldName,
        fieldId,
        orderBySelect: orderBySelect?.value,
      });
    }
  });
  return selectedGroups;
}
function saveReport() {
  const urlParams = new URLSearchParams(window.location.search);
  const reportId = urlParams.get("reportId");
  const selectedFields = getSelectedFields();
  const prefilterConditions = getPrefilterConditions();
  const reportScreenFilters = reportScreenFilter();
  const url = reportId ? `/api/reports/${reportId}` : "/api/reports";
  const method = reportId ? "PUT" : "POST";
  const reportData = {
    fieldSelection: JSON.stringify(selectedFields),
    filterCriteria: JSON.stringify(prefilterConditions),
    filters: JSON.stringify(reportScreenFilters),
    groupSelection: JSON.stringify(getGroupSelection()),
  };

  // Send the report data to the server
  fetch(url, {
    method: method,
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(reportData),
  })
    .then((response) => response.json())
    .then((data) => {
      if (data) {
        alert("Report saved successfully!");
        // Optionally redirect or refresh the page
      } else {
        alert("Error saving report: " + data.message);
      }
    })
    .catch((error) => console.error("Error saving report:", error));
}
