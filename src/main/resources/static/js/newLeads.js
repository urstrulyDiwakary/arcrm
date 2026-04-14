// Global variables
let templates = [];
let size = 50;
let currentPage = 0;
let leadsData = [];
let maxPage = 0;
let allFields = [];
let totalElements = 0;
let form = null;
let dateFields = [];
let dateTimeFields = [];

// Add these helper functions
function showLoading() {
  document.getElementById("loadingContainer").style.display = "flex";
}

function hideLoading() {
  document.getElementById("loadingContainer").style.display = "none";
}

document.addEventListener("DOMContentLoaded", () => {
  // Fetch all fields data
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
      populateAdvancedFormFields();
      populateBasicFormFields();
    })
    .catch((error) => console.error("Error fetching fields:", error));
  // Fetch template data
  showLoading();
  fetch("/api/template/all?pageId=leads")
    .then((response) => response.json())
    .then((data) => {
      templates = data.templates; // Store templates in global variable
      populateLeadFilterDropdown(templates);
    })
    .then(() => {
      // Call advanced-search API
      const selectedTemplateId =
        document.getElementById("leadFilterDropdown").value;
      const selectedTemplate = templates.find(
        (template) => template.templateId === parseInt(selectedTemplateId)
      );

      if (selectedTemplate) {
        const searchCriteriaList = JSON.parse(
          selectedTemplate.searchCriteriaList
            ? selectedTemplate.searchCriteriaList
            : '{"criteriaList": [],"operations": []}'
        );

        fetchAdvancedSearch(searchCriteriaList);
      }
    })
    .catch((error) => console.error("Error fetching templates:", error))
    .finally(() => {
      hideLoading();
    });
});

function populateAdvancedFormFields() {
  const fieldTypeDropdown = document.querySelector(".fieldType");
  if (fieldTypeDropdown) {
    fieldTypeDropdown.innerHTML = ""; // Clear existing options
    allFields.forEach((field) => {
      if (
        field.visible === false ||
        field.searchMode === "basic" ||
        field.searchMode === "none" ||
        !field.searchMode
      ) {
        return; // Skip rendering if the field is not visible
      }
      const option = document.createElement("option");
      option.value = field.searchId;
      option.textContent = field.label;
      fieldTypeDropdown.appendChild(option);
    });
    handleDateFieldChange(fieldTypeDropdown);
    const valueInput = fieldTypeDropdown.nextElementSibling.nextElementSibling;
    if (valueInput && valueInput.tagName.toLowerCase() === "input") {
      valueInput.addEventListener(
        "input",
        debounce((event) => {
          const inputValue = event.target.value;
          if (inputValue.trim() !== "") {
            fetch(
              `/api/fieldSearch/Lead/${fieldTypeDropdown.value}/${inputValue}`
            )
              .then((response) => response.json())
              .then((data) => {
                console.log("Search results:", data);
                // Create a dropdown to display search results
                const dropdown = document.createElement("ul");
                dropdown.classList.add("search-results-dropdown");

                // Populate the dropdown with search results
                data.forEach((item) => {
                  const listItem = document.createElement("li");
                  listItem.textContent = item; // Adjust based on your data structure
                  listItem.addEventListener("click", () => {
                    valueInput.value = item; // Populate the input field with the selected value
                    dropdown.remove(); // Remove the dropdown after selection
                  });
                  dropdown.appendChild(listItem);
                });
                // Position the dropdown near the input field
                dropdown.style.position = "absolute";
                dropdown.style.top = `${
                  valueInput.offsetTop + valueInput.offsetHeight
                }px`;
                dropdown.style.left = `${valueInput.offsetLeft}px`;
                dropdown.style.zIndex = "1000";
                dropdown.style.backgroundColor = "#fff";
                dropdown.style.border = "1px solid #ccc";
                dropdown.style.boxShadow = "0 4px 6px rgba(0, 0, 0, 0.1)";
                dropdown.style.padding = "5px";
                dropdown.style.listStyle = "none";
                dropdown.style.maxHeight = "150px";
                dropdown.style.overflowY = "auto";
                dropdown.style.width = `${valueInput.offsetWidth}px`;

                // Close the dropdown if clicked outside
                document.addEventListener("click", (event) => {
                  if (
                    !dropdown.contains(event.target) &&
                    event.target !== valueInput
                  ) {
                    dropdown.remove();
                  }
                });
                // Remove any existing dropdown and append the new one
                const existingDropdown = valueInput.parentNode.querySelector(
                  ".search-results-dropdown"
                );
                if (existingDropdown) {
                  existingDropdown.remove();
                }
                valueInput.parentNode.appendChild(dropdown);
              })
              .catch((error) =>
                console.error("Error fetching field search:", error)
              );
          }
        }, 3000)
      );
    }
  }
}
function populateBasicFormFields() {
  const basicFormGrid = document.querySelector("#basicForm .mainFormGrid");
  if (!basicFormGrid) {
    console.error("Basic form grid not found in the DOM");
    return;
  }

  basicFormGrid.innerHTML = ""; // Clear existing fields

  allFields.forEach((field) => {
    if (
      field.visible === false ||
      field.searchMode === "advanced" ||
      field.searchMode === "none" ||
      !field.searchMode
    ) {
      return; // Skip rendering if the field is not visible or not for basic search
    }

    const fieldWrapper = document.createElement("div");
    fieldWrapper.classList.add("form-group");

    const label = document.createElement("label");
    label.textContent = field.label;
    label.setAttribute("for", field.name);
    fieldWrapper.appendChild(label);

    let inputElement;

    switch (field.type) {
      case "text":
      case "email":
      case "number":
        inputElement = document.createElement("input");
        inputElement.type = field.type;
        break;
      case "date":
      case "dateTime":
        inputElement = document.createElement("select");
        inputElement.classList.add("dateCondition");
        inputElement.innerHTML = `
        <option value="">--Select--</option>
        <option value="Today">Today</option>
        <option value="Yesterday">Yesterday</option>
        <option value="Tomorrow">Tomorrow</option>
        <option value="Last_7_Days">Last 7 Days</option>
        <option value="Next_7_Days">Next 7 Days</option>
        <option value="Custom">Custom</option>
      `;
        inputElement.addEventListener("change", function (e) {
          const selectedCondition = e.target.value;
          const customDateInputs =
            fieldWrapper.querySelector("#customDateInputs");

          if (window.customLitepicker) {
            window.customLitepicker.destroy();
            window.customLitepicker = null;
          }
          if (selectedCondition === "Custom") {
            // Create a temporary hidden input (not visible to the user)
          setTimeout(() => {
            const hiddenInput = document.createElement("input");
            hiddenInput.type = "text";
            // hiddenInput.style.position = "absolute";
            hiddenInput.style.opacity = 0;
            hiddenInput.style.pointerEvents = "none";
            inputElement.appendChild(hiddenInput);

            // Create the Litepicker and immediately open it
            const picker = new Litepicker({
              element: hiddenInput,
              singleMode: false,
              numberOfMonths: 2,
              numberOfColumns: 2,
              autoApply: true,
              format: "YYYY-MM-DD",
              setup: (picker) => {
                picker.on("selected", (startDate, endDate) => {
                  inputElement.selectedOptions[0].textContent = `${startDate.format(
                    "YYYY-MM-DD"
                  )} to ${endDate.format("YYYY-MM-DD")}`;
                  inputElement.setAttribute(
                    "startDate",
                    startDate.format("YYYY-MM-DD") + "T00:00"
                  );
                  inputElement.setAttribute(
                    "endDate",
                    endDate.format("YYYY-MM-DD") + "T23:59"
                  );
                  // Remove hidden input after selection
                  hiddenInput.remove();
                });
              },
            });

            // Store reference to cleanup later
            window.customLitepicker = picker;

            // Show the picker immediately
            picker.show();
          },0);
          } else {
            inputElement.options[6].textContent = "Custom";
          }
        });
        break;
      case "textarea":
        inputElement = document.createElement("textarea");
        break;

      case "select":
        inputElement = document.createElement("select");
        const defaultOption = document.createElement("option");
        defaultOption.value = "";
        defaultOption.textContent = "--Select--";
        inputElement.appendChild(defaultOption);
        if (field.options) {
          field.options.split(" | ").forEach((option) => {
            const optionElement = document.createElement("option");
            optionElement.value = option;
            optionElement.textContent = option;
            inputElement.appendChild(optionElement);
          });
        }
        break;

      case "checkbox":
        inputElement = document.createElement("input");
        inputElement.type = "checkbox";
        break;

      case "radio":
        inputElement = document.createElement("div");
        if (field.options && Array.isArray(field.options)) {
          field.options.forEach((option) => {
            const radioWrapper = document.createElement("div");
            const radioInput = document.createElement("input");
            radioInput.type = "radio";
            radioInput.name = field.name;
            radioInput.value = option.value;

            const radioLabel = document.createElement("label");
            radioLabel.textContent = option.label;

            radioWrapper.appendChild(radioInput);
            radioWrapper.appendChild(radioLabel);
            inputElement.appendChild(radioWrapper);
          });
        }
        break;

      default:
        inputElement = document.createElement("input");
        inputElement.type = "text"; // Default to text input if type is unknown
        break;
    }

    if (inputElement) {
      if (
        field.type !== "number" &&
        field.type !== "date" &&
        field.type !== "dateTime" &&
        field.type !== "select" &&
        field.type !== "checkbox" &&
        field.type !== "radio" &&
        field.type !== "textarea"
      ) {
        inputElement.addEventListener(
          "input",
          debounce((event) => {
            const inputValue = event.target.value;
            if (inputValue.trim() !== "") {
              fetch(`/api/fieldSearch/Lead/${field.searchId}/${inputValue}`)
                .then((response) => response.json())
                .then((data) => {
                  console.log("Search results:", data);
                  // Create a dropdown to display search results
                  const dropdown = document.createElement("ul");
                  dropdown.classList.add("search-results-dropdown");

                  // Populate the dropdown with search results
                  data.forEach((item) => {
                    const listItem = document.createElement("li");
                    listItem.textContent = item; // Adjust based on your data structure
                    listItem.addEventListener("click", () => {
                      inputElement.value = item; // Populate the input field with the selected value
                      dropdown.remove(); // Remove the dropdown after selection
                    });
                    dropdown.appendChild(listItem);
                  });
                  // Position the dropdown near the input field
                  dropdown.style.position = "absolute";
                  dropdown.style.top = `${
                    inputElement.offsetTop + inputElement.offsetHeight
                  }px`;
                  dropdown.style.left = `${inputElement.offsetLeft}px`;
                  dropdown.style.zIndex = "1000";
                  dropdown.style.backgroundColor = "#fff";
                  dropdown.style.border = "1px solid #ccc";
                  dropdown.style.boxShadow = "0 4px 6px rgba(0, 0, 0, 0.1)";
                  dropdown.style.padding = "5px";
                  dropdown.style.listStyle = "none";
                  dropdown.style.maxHeight = "150px";
                  dropdown.style.overflowY = "auto";
                  dropdown.style.width = `${inputElement.offsetWidth}px`;

                  // Close the dropdown if clicked outside
                  document.addEventListener("click", (event) => {
                    if (
                      !dropdown.contains(event.target) &&
                      event.target !== inputElement
                    ) {
                      dropdown.remove();
                    }
                  });
                  // Remove any existing dropdown and append the new one
                  const existingDropdown =
                    inputElement.parentNode.querySelector(
                      ".search-results-dropdown"
                    );
                  if (existingDropdown) {
                    existingDropdown.remove();
                  }
                  inputElement.parentNode.appendChild(dropdown);
                })
                .catch((error) =>
                  console.error("Error fetching field search:", error)
                );
            }
          }, 3000)
        ); // Adjust debounce delay as needed
      }

      inputElement.id = field.name;
      inputElement.name = field.searchId;
      fieldWrapper.appendChild(inputElement);
    }

    basicFormGrid.appendChild(fieldWrapper);
  });
}

// Debounce function
function debounce(func, delay) {
  let timeout;
  return function (...args) {
    clearTimeout(timeout);
    timeout = setTimeout(() => func.apply(this, args), delay);
  };
}

function populateLeadFilterDropdown(templates) {
  const dropdown = document.getElementById("leadFilterDropdown");
  dropdown.innerHTML = ""; // Clear existing options

  templates.forEach((template) => {
    const option = document.createElement("option");
    option.value = template.templateId;
    option.textContent = template.name;
    dropdown.appendChild(option);
  });
  const storedTemplateId = localStorage.getItem("selectedTemplateId");
  if (
    storedTemplateId &&
    templates.some(
      (template) => template.templateId === parseInt(storedTemplateId)
    )
  ) {
    dropdown.value = storedTemplateId; // Set default value from localStorage
  } else if (templates.length > 0) {
    dropdown.value = templates[0].templateId; // Set default value to the first template
    localStorage.setItem("selectedTemplateId", templates[0].templateId); // Store the first template ID in localStorage
  }
  //   dropdown.value = templates[0].id; // Set default value to the first template
}

function fetchAdvancedSearch(requestBody) {
  if (!requestBody) {
    console.error("Request body is null or undefined");
    return;
  }
  showLoading();
  fetch(`/api/advanced-search?page=${currentPage}&size=${size}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      ...requestBody,
    }),
  })
    .then((response) => response.json())
    .then((data) => {
      leadsData = JSON.parse(JSON.stringify(data.content)); // Store a deep copy of leads data in global variable
      renderLeads(data.content);
      updatePagination(data);
    })
    .catch((error) => console.error("Error fetching advanced search:", error))
    .finally(() => {
      hideLoading();
    });
}

function updateCurrentPage(direction) {
  if (direction === "next" && currentPage < maxPage - 1) {
    currentPage++;
  } else if (direction === "prev" && currentPage > 0) {
    currentPage--;
  }
  const searchForm = document.getElementById("mainSearchForm");
  if (searchForm.style.display !== "" && searchForm.style.display !== "none") {
    searchLeads();
  } else {
    fetchAdvancedSearch(getSelectedTemplateSearchCriteriaList());
  }
}

function updateRecordsPerPage(value) {
  size = parseInt(value);
  currentPage = 0;
  const searchForm = document.getElementById("mainSearchForm");
  if (searchForm.style.display !== "" && searchForm.style.display !== "none") {
    if (document.querySelector(".activeTab").id === "basicBtn") {
      basicLeadsSearch();
    } else if (document.querySelector(".activeTab").id === "advancedBtn") {
      fetchAdvancedSearch(getAdvancedSearchFormRows());
    }
  } else fetchAdvancedSearch(getSelectedTemplateSearchCriteriaList());
}

function getSelectedTemplateSearchCriteriaList() {
  const selectedTemplateId =
    document.getElementById("leadFilterDropdown").value;
  const selectedTemplate = templates.find(
    (template) => template.templateId === parseInt(selectedTemplateId)
  );
  if (selectedTemplate) {
    const searchCriteriaList = JSON.parse(
      selectedTemplate?.searchCriteriaList
        ? selectedTemplate?.searchCriteriaList
        : '{"criteriaList": [],"operations": []}'
    );
    return searchCriteriaList;
  }
}

function updatePagination(data) {
  totalElements = data.totalElements;
  const paginationInfo = document.querySelector("#pagination-info");
  const startIndex = data.pageable.pageNumber * data.pageable.pageSize + 1;
  const endIndex = startIndex + data.numberOfElements - 1;
  maxPage = data.totalPages;
  paginationInfo.innerHTML = `${startIndex} - ${endIndex}/${totalElements}`;
}

function renderLeads(leads) {
  const tableBody = document.getElementById("leads-table-body");
  if (!tableBody) return;

  if (leads.length === 0) {
    tableBody.innerHTML = "<tr><td colspan='9'>No records found.</td></tr>";
  } else {
    tableBody.innerHTML = ""; // Clear any existing rows

    const selectedTemplateId =
      document.getElementById("leadFilterDropdown").value;
    const applicableTemplate = templates.find(
      (template) => template.templateId === parseInt(selectedTemplateId)
    );

    if (applicableTemplate) {
      const fieldsToRender = JSON.parse(applicableTemplate.webFields); // Adjust to mobileFields if needed
      const headers =
        `<th>
                    <input
                        type="checkbox"
                        onclick="document.querySelectorAll('.lead-checkbox').forEach(cb => cb.checked = this.checked);"
                    />
                </th>` +
        fieldsToRender.map((field) => `<th>${field.fieldName}</th>`).join("");

      // Add headers dynamically if needed
      const tableHead = document.querySelector("#leads-table-header");
      if (tableHead) {
        tableHead.innerHTML = `<tr>${headers}</tr>`;
      }

      leads.forEach((lead, index) => {
        Object.keys(lead).forEach((key) => {
          if (typeof lead[key] === "object" && lead[key] !== null) {
            Object.keys(lead[key]).forEach((nestedKey) => {
              lead[`${nestedKey}`] = lead[key][nestedKey];
            });
            delete lead[key];
          }
        });
        const row = document.createElement("tr");
        const sanitize = (value) =>
          value === undefined || value === null || value === "" ? "" : value;

        const values =
          `<td><input type="checkbox" class="lead-checkbox" data-lead-id=${lead.leadId}></td>` +
          fieldsToRender
            .map(
              (field) =>
                `<td class="dataValueCell">${sanitize(
                  lead[field.fieldId]
                )}</td>`
            )
            .join("");

        row.innerHTML += values;
        // Add click event to open lead view
        row.addEventListener("click", function (event) {
          const isCheckboxClick =
            event.target.matches(".lead-checkbox") ||
            event.target.closest(".lead-checkbox");

          if (!isCheckboxClick) {
            openLeadView(lead.leadId, index, form);
          }
        });

        tableBody.appendChild(row);
      });
    }
    // leads.forEach((lead, index) => {
    //   const row = document.createElement("tr");
    //   row.style.cursor = "pointer";
    //   row.dataset.leadId = lead.leadId;

    //   // Add click event to open lead view
    //   row.addEventListener("click", function (event) {
    //     const isCheckboxClick =
    //       event.target.matches(".lead-checkbox") ||
    //       event.target.closest(".lead-checkbox");

    //     if (!isCheckboxClick) {
    //       openLeadView(lead.leadId, index);
    //     }
    //   });

    //   tableBody.appendChild(row);
    // });
  }
}

function handleTemplateChange() {
  const selectedTemplateId =
    document.getElementById("leadFilterDropdown").value;
  const selectedTemplate = templates.find(
    (template) => template.templateId === parseInt(selectedTemplateId)
  );
  if (selectedTemplateId) {
    localStorage.setItem("selectedTemplateId", selectedTemplateId);
  }
  if (selectedTemplate) {
    fetchAdvancedSearch(getSelectedTemplateSearchCriteriaList());
    const deleteButton = document.getElementById("deleteTemplateButton");
    if (selectedTemplate.deleteable) {
      if (deleteButton) {
        deleteButton.style.display = "block";
      }
    } else {
      if (deleteButton) {
        deleteButton.style.display = "none";
      }
    }
  }
}

function getAdvancedSearchFormRows() {
  const rows = document.querySelectorAll(".mainAdvancedRow");
  const conjunctions = [];
  const searchCriteria = [];
  rows.forEach((row, index) => {
    const key = row.querySelector(".fieldType").value;
    let operation = row.querySelector(".conditionSelect").value;
    let value = row.querySelector(".valueInput").value;

    if (dateFields.includes(key) || dateTimeFields.includes(key)) {
      const dateCondition = row.querySelector(".dateCondition").value;
      if (dateCondition === "Custom") {
        value = JSON.stringify({
          startDate:
            row
              .querySelector("#customDateInputs")
              .querySelector(`#${key}startDate`).value +
            (dateFields.includes(key) ? "T00:00" : ""),
          endDate:
            row
              .querySelector("#customDateInputs")
              .querySelector(`#${key}endDate`).value +
            (dateFields.includes(key) ? "T23:59" : ""),
        });
      } else {
        value = dateCondition;
      }
      operation = dateFields.includes(key) ? "date" : "dateTime";
    }

    if (key && operation && value) {
      searchCriteria.push({ key, operation, value });
    } else if (
      (operation === "isEmpty" ||
        operation === "isNotEmpty" ||
        operation === "isCurrentUser" ||
        operation === "isNotCurrentUser") &&
      key &&
      operation
    ) {
      searchCriteria.push({ key, operation });
    }

    if (index > 0) {
      const conjunction = row.querySelector(".logic-operator-dropdown").value;
      if (conjunction) {
        conjunctions.push(conjunction);
      }
    }
  });

  return {
    criteriaList: searchCriteria,
    operations: conjunctions,
  };
}

function addTemplate() {
  const addTemplateDiv = document.getElementById("addTemplateDiv");

  if (addTemplateDiv) {
    //closeSearch();
    showAdvancedSearch();
    // document.querySelector('#basicBtn').disabled= true;
    addTemplateDiv.style.display = "block";
    const templateNameInput = document.getElementById("templateName");
    templateNameInput.value = "";
    const webSelectedFields = document.getElementById("webSelectedFields");
    const mobileSelectedFields = document.getElementById(
      "mobileSelectedFields"
    );
    const webFields = document.getElementById("webFields");
    const mobileFields = document.getElementById("mobileFields");

    if (
      webSelectedFields &&
      mobileSelectedFields &&
      webFields &&
      mobileFields
    ) {
      // Clear selected fields
      webSelectedFields.innerHTML = "";
      mobileSelectedFields.innerHTML = "";

      // Add all fields back to the left panel
      webFields.innerHTML = "";
      mobileFields.innerHTML = "";

      allFields.forEach((field) => {
        const row = document.createElement("tr");
        row.innerHTML = `
                      <td style="padding: 5px;"><input type="checkbox" value="${field.name}" /></td>
                      <td style="padding: 5px;">${field.label}</td>
                  `;
        webFields.appendChild(row);

        const mobileRow = row.cloneNode(true);
        mobileFields.appendChild(mobileRow);
      });
    }
  } else {
    console.error("Add Template Div not found in the DOM");
  }
}

function showAdvancedSearch(searchCriteriaList) {
  removeExtraAdvancedRows();
  const basicForm = document.getElementById("basicForm");
  const advancedForm = document.getElementById("advancedForm");
  const basicBtn = document.getElementById("basicBtn");
  const advancedBtn = document.getElementById("advancedBtn");

  if (basicForm) basicForm.style.display = "none";
  if (advancedForm) advancedForm.style.display = "block";
  if (basicBtn) basicBtn.style.display = "none";
  if (advancedBtn) advancedBtn.style.display = "none";
  if (
    searchCriteriaList &&
    searchCriteriaList.criteriaList &&
    searchCriteriaList.operations
  ) {
    populateAdvancedFormRows(searchCriteriaList);
  }
  document.querySelector("#mainSearchForm").style.display = "block";
}
function removeExtraAdvancedRows() {
  const advancedForm = document.getElementById("advancedForm");
  const mainAdvancedRow = document.getElementById("mainAdvancedRow");
  const advancedFormRows = advancedForm.querySelectorAll(".mainAdvancedRow");
  advancedFormRows.forEach((row) => {
    if (row !== mainAdvancedRow) {
      row.remove();
    }
  });
  const fewerButton = document.querySelector("#fewerButton");
  if (fewerButton) {
    fewerButton.style.display = "none";
  }
}
function moveFields(moveFrom, moveTo) {
  if (
    moveFrom === "webFields" ||
    moveFrom === "mobileFields" ||
    moveFrom === "editWebFields" ||
    moveFrom === "editMobileFields"
  ) {
    const fromTbody = document.getElementById(moveFrom);
    const toTbody = document.getElementById(
      moveFrom === "webFields" ? "webSelectedFields" : "mobileSelectedFields"
    );

    if (!fromTbody || !toTbody) {
      console.error("Source or destination table not found in the DOM");
      return;
    }

    const selectedRows = Array.from(
      fromTbody.querySelectorAll("tr input[type='checkbox']:checked")
    ).map((checkbox) => checkbox.closest("tr"));

    selectedRows.forEach((row) => {
      const newRow = row.cloneNode(true);
      const sortDropdown = document.createElement("select");
      sortDropdown.classList.add("sort-dropdown");
      const ascOption = document.createElement("option");
      ascOption.value = "ASC";
      ascOption.textContent = "ASC";
      const descOption = document.createElement("option");
      descOption.value = "DESC";
      descOption.textContent = "DESC";
      //   sortDropdown.style.width = "80%";
      //   sortDropdown.style.border = "1px solid #ccc";
      //   sortDropdown.style.margin = "10px auto";
      //   sortDropdown.style.display = "block";
      //   sortDropdown.style.textAlign = "center";
      //   sortDropdown.style.appearance = "none";
      //   sortDropdown.style.background = "none";
      sortDropdown.appendChild(ascOption);
      sortDropdown.appendChild(descOption);
      const sortDropdownCell = document.createElement("td");
      sortDropdownCell.appendChild(sortDropdown);
      newRow.appendChild(sortDropdownCell);
      // newRow.appendChild(sortDropdown);
      const checkbox = newRow.querySelector("input[type='checkbox']");
      if (checkbox) {
        checkbox.checked = false;
      }
      toTbody.appendChild(newRow);
      row.remove();
    });
  } else if (
    moveFrom === "webSelectedFields" ||
    moveFrom === "mobileSelectedFields" ||
    moveFrom === "editWebSelectedFields" ||
    moveFrom === "editMobileSelectedFields"
  ) {
    const fromTbody = document.getElementById(moveFrom);
    const toTbody = document.getElementById(
      moveFrom === "webSelectedFields" ? "webFields" : "mobileFields"
    );

    if (!fromTbody || !toTbody) {
      console.error("Source or destination table not found in the DOM");
      return;
    }

    const selectedRows = Array.from(
      fromTbody.querySelectorAll("tr input[type='checkbox']:checked")
    ).map((checkbox) => checkbox.closest("tr"));

    selectedRows.forEach((row) => {
      const newRow = row.cloneNode(true);
      const sortDropdownCell = newRow.querySelector("td:last-child");
      if (sortDropdownCell) {
        sortDropdownCell.remove();
      }
      const checkbox = newRow.querySelector("input[type='checkbox']");
      if (checkbox) {
        checkbox.checked = false;
      }
      toTbody.appendChild(newRow);
      row.remove();
    });
  } else {
    console.error("Invalid moveFrom value");
  }
}

function saveTemplate() {
  let url = "/api/template/add";
  const saveButton = document.getElementById("saveTemplateButton");
  if (saveButton && saveButton.getAttribute("data-mode") === "edit") {
    const templateDropdown = document.getElementById("leadFilterDropdown");
    if (templateDropdown) {
      const templateId = templateDropdown.value;
      url = `/api/template/edit/${templateId}`;
    }
  }
  const templateName = document.getElementById("templateName").value;
  const webSelectedFields = document
    .getElementById("webSelectedFields")
    .querySelectorAll("tr");
  const mobileSelectedFields = document
    .getElementById("mobileSelectedFields")
    .querySelectorAll("tr");

  const isPrivate = document.getElementById("templateVisibility").checked;

  const webFields = Array.from(webSelectedFields).map((row) => {
    return {
      fieldName: row.querySelector("td:nth-child(2)").textContent,
      fieldId: row.querySelector("input[type='checkbox']").value,
      sortOrder: row.querySelector(".sort-dropdown").value,
    };
  });

  const mobileFields = Array.from(mobileSelectedFields).map((row) => {
    return {
      fieldName: row.querySelector("td:nth-child(2)").textContent,
      fieldId: row.querySelector("input[type='checkbox']").value,
      sortOrder: row.querySelector(".sort-dropdown").value,
    };
  });

  const templateData = {
    name: templateName,
    webFields: JSON.stringify(webFields),
    mobileFields: JSON.stringify(mobileFields),
    searchCriteriaList: JSON.stringify(getAdvancedSearchFormRows()),
    userId: "Admin_User",
    privateTemplate: isPrivate,
    pageId: "leads",
  };

  fetch(url, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(templateData),
  })
    .then((response) => response.text())
    .then((data) => {
      alert("Template saved successfully!");
      location.reload();
    })
    .catch((error) => {
      console.error("Error saving template:", error);
      alert("Error saving template. Please try again.");
    });
}

function populateAdvancedFormRows(searchCriteriaList, disabled) {
  const mainAdvancedRow = document.getElementById("mainAdvancedRow");
  const parentNode = mainAdvancedRow.parentNode;
  // Remove all existing rows except the template

  if (!searchCriteriaList || !searchCriteriaList.criteriaList || !searchCriteriaList.criteriaList.length) {
    return;
  }

  parentNode.querySelectorAll(".mainAdvancedRow").forEach((row) => {
    row.remove();
  });
  searchCriteriaList.criteriaList.forEach((criteria, index) => {
    const newRow = mainAdvancedRow.cloneNode(true);
    newRow.id = ""; // Avoid duplicate IDs
    newRow.style.display = "flex"; // Make it visible
    newRow.classList.add("mainAdvancedRow");

    const fieldTypeSelect = newRow.querySelector(".fieldType");
    if (fieldTypeSelect) {
      fieldTypeSelect.innerHTML = ""; // Clear existing options
      allFields.forEach((field) => {
        if (
          field.visible === false ||
          field.searchMode === "basic" ||
          field.searchMode === "none" ||
          !field.searchMode
        ) {
          return;
        }
        const option = document.createElement("option");
        option.value = field.searchId;
        option.textContent = field.label;
        fieldTypeSelect.appendChild(option);
      });
      fieldTypeSelect.value = criteria.key;
    }

    const conditionSelect = newRow.querySelector(".conditionSelect");
    const valueInput = newRow.querySelector(".valueInput");
    const field = allFields.find((f) => f.searchId === criteria.key);

    // Reset from previous states
    valueInput.style.display = "block";
    conditionSelect.classList.remove("dateCondition");
    const existingCustomDateInputs = newRow.querySelector("#customDateInputs");
    if (existingCustomDateInputs) {
      existingCustomDateInputs.remove();
    }

    if (
      dateFields.includes(criteria.key) ||
      dateTimeFields.includes(criteria.key)
    ) {
      valueInput.style.display = "none";
      conditionSelect.innerHTML = `
        <option value="Custom">Custom</option>
        <option value="Today" selected>Today</option>
        <option value="Yesterday">Yesterday</option>
        <option value="Tomorrow">Tomorrow</option>
        <option value="Last_Week">Last Week</option>
        <option value="Current_Week">Current week</option>
        <option value="Next_Week">Next Week</option>
        <option value="Last_Month">Last Month</option>
        <option value="Current_Month">Current Month</option>
        <option value="Next_Month">Next Month</option>
        <option value="Last_7_Days">Last 7 Days</option>
        <option value="Next_7_Days">Next 7 Days</option>
        <option value="Last_30_Days">Last 30 Days</option>
        <option value="Next_30_Days">Next 30 Days</option>
        <option value="Last_60_Days">Last 60 Days</option>
        <option value="Next_60_Days">Next 60 Days</option>
        <option value="Last_90_Days">Last 90 Days</option>
        <option value="Next_90_Days">Next 90 Days</option>
        <option value="1_Quarter">1 Quarter</option>
        <option value="2_Quarter">2 Quarter</option>
        <option value="3_Quarter">3 Quarter</option>
        <option value="4_Quarter">4 Quarter</option>
        <option value="Last_Quarter">Last Quarter</option>
        <option value="Current_Quarter">Current Quarter</option>
        <option value="Next_Quarter">Next Quarter</option>
        <option value="Current_Year">Current Year</option>
        <option value="Next_Year">Next Year</option>
        <option value="Last_Year">Last Year</option>
        <option value="QTD">QTD(Quarter Start Till Date)</option>
        <option value="MTD">MTD(Month start to till date)</option>
        <option value="YTD">YTD(Start of year to till date)</option>
        <option value="Date_is_not_empty">Date is not empty</option>
        <option value="Date_is_empty">Date is empty</option>
      `;
      conditionSelect.classList.add("dateCondition");

      let conditionValue = criteria.value;
      if (criteria.value && criteria.value.startsWith("{")) {
        conditionValue = "Custom";
      }
      conditionSelect.value = conditionValue;

      if (conditionValue === "Custom") {
        const customDateContainer = document.createElement("div");
        customDateContainer.id = "customDateInputs";
        customDateContainer.style.display = "flex";
        customDateContainer.style.gap = "10px";

        let startDate = "";
        let endDate = "";

        if (criteria.value && criteria.value.startsWith("{")) {
          try {
            const dateRange = JSON.parse(criteria.value);
            startDate = dateRange.startDate.split("T")[0];
            endDate = dateRange.endDate.split("T")[0];
          } catch (e) {}
        }

        customDateContainer.innerHTML = `
          <input type="date" id="${criteria.key}startDate" value="${startDate}" />
          <input type="date" id="${criteria.key}endDate" value="${endDate}" />
        `;
        newRow.insertBefore(customDateContainer, valueInput);
      }
    } else if (field && field.type === "user") {
      conditionSelect.innerHTML = `
        <option value="equals">is</option>
                  <option value="notEquals">is not</option>
                  <option value="beginsWith">begins with</option>
                  <option value="endsWith">ends with</option>
                  <option value="contains">contains</option>
                  <option value="noContains">not contains</option>
                  <option value="isEmpty">is empty</option>
                  <option value="isNotEmpty">is not empty</option>
        <option value="isCurrentUser">is Current User</option>
        <option value="isNotCurrentUser">is Not Current User</option>
        <option value="reportsTo">reports To</option>
      `;
      conditionSelect.value = criteria.operation;
      valueInput.value = criteria.value || "";
      if (
        ["isEmpty", "isNotEmpty", "isCurrentUser", "isNotCurrentUser"].includes(
          criteria.operation
        )
      ) {
        valueInput.style.display = "none";
      }
    } else {
      conditionSelect.innerHTML = `
        <option value="equals">is</option>
                  <option value="notEquals">is not</option>
                  <option value="beginsWith">begins with</option>
                  <option value="endsWith">ends with</option>
                  <option value="contains">contains</option>
                  <option value="noContains">not contains</option>
                  <option value="isEmpty">is empty</option>
                  <option value="isNotEmpty">is not empty</option>
      `;
      conditionSelect.value = criteria.operation;
      valueInput.value = criteria.value || "";
      if (["isEmpty", "isNotEmpty"].includes(criteria.operation)) {
        valueInput.style.display = "none";
      }
    }

    if (disabled) {
      fieldTypeSelect.disabled = true;
      conditionSelect.disabled = true;
      valueInput.disabled = true;
      newRow
        .querySelectorAll("#customDateInputs input")
        .forEach((i) => (i.disabled = true));
    }

    const hiddenOp = newRow.querySelector(".logic-operator-dropdown-hidden");
    if (index > 0 && hiddenOp) {
      hiddenOp.remove();
    }

    if (index > 0) {
      const logicOperatorDropdown = document.createElement("select");
      logicOperatorDropdown.classList.add("logic-operator-dropdown");
      const op = searchCriteriaList.operations[index - 1] || "AND";
      logicOperatorDropdown.innerHTML = `<option value="AND" ${
        op === "AND" ? "selected" : ""
      }>AND</option><option value="OR" ${
        op === "OR" ? "selected" : ""
      }>OR</option>`;
      if (disabled) logicOperatorDropdown.disabled = true;
      newRow.insertBefore(logicOperatorDropdown, newRow.firstChild);
      const fewerButton = document.querySelector("#fewerButton");
      if (fewerButton) {
        fewerButton.style.display = "block";
      }
    }
    newRow.id = "mainAdvancedRow";
    newRow.style.marginBottom = "10px";
    parentNode.appendChild(newRow);
  });
}

function editTemplate() {
  const addTemplateDiv = document.getElementById("addTemplateDiv");
  if (addTemplateDiv) {
    addTemplateDiv.style.display = "block";
    //closeSearch();
    const templateDropdown = document.getElementById("leadFilterDropdown");
    if (templateDropdown) {
      const selectedTemplateId = templateDropdown.value;
      console.log("Selected Template ID:", selectedTemplateId);

      // Fetch selected fields for editing
      fetch("/api/template/" + selectedTemplateId)
        .then((response) => {
          if (!response.ok) {
            throw new Error("Network response was not ok");
          }
          return response.json();
        })
        .then((response) => {
          const templateName = addTemplateDiv.querySelector("#templateName");
          if (templateName) {
            templateName.value = response.name;
          }
          const templateVisibility = addTemplateDiv.querySelector(
            "#templateVisibility"
          );
          if (templateVisibility) {
            templateVisibility.checked = response.privateTemplate;
          }
          const selectedWebFields = JSON.parse(response.webFields);
          const selectedMobileFields = JSON.parse(response.mobileFields);
          const searchCriteriaList = JSON.parse(response.searchCriteriaList);
          showAdvancedSearch(searchCriteriaList);
          // Filter out selected fields
          const remainingWebFields = allFields.filter(
            (field) =>
              !selectedWebFields.some(
                (selectedField) => selectedField.fieldId === field.value
              )
          );

          const remainingMobileFields = allFields.filter(
            (field) =>
              !selectedMobileFields.some(
                (selectedField) => selectedField.fieldId === field.value
              )
          );

          // Render remaining fields in webFields and mobileFields
          const webFields = document.getElementById("webFields");
          const mobileFields = document.getElementById("mobileFields");
          const saveButton = document.getElementById("saveTemplateButton");
          if (saveButton) {
            saveButton.setAttribute("data-mode", "edit");
          }
          if (webFields && mobileFields) {
            webFields.innerHTML = "";
            mobileFields.innerHTML = "";

            remainingWebFields.forEach((field) => {
              const row = document.createElement("tr");
              row.innerHTML = `
                                                          <td style="padding: 5px;"><input type="checkbox" value="${field.value}" /></td>
                                                          <td style="padding: 5px;">${field.label}</td>
                                                  `;
              webFields.appendChild(row);
            });

            remainingMobileFields.forEach((field) => {
              const row = document.createElement("tr");
              row.innerHTML = `
                                                              <td style="padding: 5px;"><input type="checkbox" value="${field.value}" /></td>
                                                              <td style="padding: 5px;">${field.label}</td>
                                                      `;
              mobileFields.appendChild(row.cloneNode(true));
            });
          }

          // Render selected fields in webSelectedFields and mobileSelectedFields
          const webSelectedFields =
            document.getElementById("webSelectedFields");
          const mobileSelectedFields = document.getElementById(
            "mobileSelectedFields"
          );

          if (webSelectedFields && mobileSelectedFields) {
            webSelectedFields.innerHTML = "";
            mobileSelectedFields.innerHTML = "";

            selectedWebFields.forEach((field) => {
              const row = document.createElement("tr");
              row.innerHTML = `
                                          <td style="padding: 5px;"><input type="checkbox" value="${
                                            field.fieldId
                                          }" /></td>
                                          <td style="padding: 5px;">${
                                            field.fieldName
                                          }</td>
                                          <td style="padding: 5px;">
                                                  <select class="sort-dropdown">
                                                          <option value="ASC" ${
                                                            field.sortOrder ===
                                                            "ASC"
                                                              ? "selected"
                                                              : ""
                                                          }>ASC</option>
                                                          <option value="DESC" ${
                                                            field.sortOrder ===
                                                            "DESC"
                                                              ? "selected"
                                                              : ""
                                                          }>DESC</option>
                                                  </select>
                                          </td>
                                  `;
              webSelectedFields.appendChild(row);
            });

            selectedMobileFields.forEach((field) => {
              const row = document.createElement("tr");
              row.innerHTML = `
                                          <td style="padding: 5px;"><input type="checkbox" value="${
                                            field.fieldId
                                          }" /></td>
                                          <td style="padding: 5px;">${
                                            field.fieldName
                                          }</td>
                                          <td style="padding: 5px;">
                                                  <select class="sort-dropdown">
                                                          <option value="ASC" ${
                                                            field.sortOrder ===
                                                            "ASC"
                                                              ? "selected"
                                                              : ""
                                                          }>ASC</option>
                                                          <option value="DESC" ${
                                                            field.sortOrder ===
                                                            "DESC"
                                                              ? "selected"
                                                              : ""
                                                          }>DESC</option>
                                                  </select>
                                          </td>
                                  `;
              mobileSelectedFields.appendChild(row);
            });
          }
        })
        .catch((error) => {
          console.error("Error fetching edit fields:", error);
        });
    } else {
      console.error("Template dropdown not found in the DOM");
    }
  } else {
    console.error("Add Template Div not found in the DOM");
  }
}

function closeTemplateDialog() {
  const addTemplateDiv = document.getElementById("addTemplateDiv");
  if (addTemplateDiv) {
    addTemplateDiv.style.display = "none";
    document.querySelector("#mainSearchForm").style.display = "none";
  } else {
    console.error("Add Template Div not found in the DOM");
  }
}

function copyTemplate() {
  const addTemplateDiv = document.getElementById("addTemplateDiv");
  if (addTemplateDiv) {
    addTemplateDiv.style.display = "block";
    //closeSearch();
    const templateDropdown = document.getElementById("leadFilterDropdown");
    if (templateDropdown) {
      const selectedTemplateId = templateDropdown.value;
      console.log("Selected Template ID:", selectedTemplateId);

      // Fetch selected fields for editing
      fetch("/api/template/" + selectedTemplateId)
        .then((response) => {
          if (!response.ok) {
            throw new Error("Network response was not ok");
          }
          return response.json();
        })
        .then((response) => {
          const templateName = addTemplateDiv.querySelector("#templateName");
          if (templateName) {
            templateName.value = "";
          }

          const templateVisibility = addTemplateDiv.querySelector(
            "#templateVisibility"
          );
          if (templateVisibility) {
            templateVisibility.checked = response.privateTemplate;
          }
          const selectedWebFields = JSON.parse(response.webFields);
          const selectedMobileFields = JSON.parse(response.mobileFields);
          const searchCriteriaList = JSON.parse(response.searchCriteriaList);
          showAdvancedSearch(searchCriteriaList);

          // Filter out selected fields
          const remainingWebFields = allFields.filter(
            (field) =>
              !selectedWebFields.some(
                (selectedField) => selectedField.fieldId === field.value
              )
          );

          const remainingMobileFields = allFields.filter(
            (field) =>
              !selectedMobileFields.some(
                (selectedField) => selectedField.fieldId === field.value
              )
          );
          const saveButton = document.getElementById("saveTemplateButton");
          if (saveButton) {
            saveButton.setAttribute("data-mode", "save");
          }
          // Render remaining fields in webFields and mobileFields
          const webFields = document.getElementById("webFields");
          const mobileFields = document.getElementById("mobileFields");

          if (webFields && mobileFields) {
            webFields.innerHTML = "";
            mobileFields.innerHTML = "";

            remainingWebFields.forEach((field) => {
              const row = document.createElement("tr");
              row.innerHTML = `
                                                          <td style="padding: 5px;"><input type="checkbox" value="${field.value}" /></td>
                                                          <td style="padding: 5px;">${field.label}</td>
                                                  `;
              webFields.appendChild(row);
            });

            remainingMobileFields.forEach((field) => {
              const row = document.createElement("tr");
              row.innerHTML = `
                                                              <td style="padding: 5px;"><input type="checkbox" value="${field.value}" /></td>
                                                              <td style="padding: 5px;">${field.label}</td>
                                                      `;
              mobileFields.appendChild(row.cloneNode(true));
            });
          }

          // Render selected fields in webSelectedFields and mobileSelectedFields
          const webSelectedFields =
            document.getElementById("webSelectedFields");
          const mobileSelectedFields = document.getElementById(
            "mobileSelectedFields"
          );

          if (webSelectedFields && mobileSelectedFields) {
            webSelectedFields.innerHTML = "";
            mobileSelectedFields.innerHTML = "";

            selectedWebFields.forEach((field) => {
              const row = document.createElement("tr");
              row.innerHTML = `
                                          <td style="padding: 5px;"><input type="checkbox" value="${
                                            field.fieldId
                                          }" /></td>
                                          <td style="padding: 5px;">${
                                            field.fieldName
                                          }</td>
                                          <td style="padding: 5px;">
                                                  <select class="sort-dropdown" style="appearance: none; -moz-appearance: none; -webkit-appearance: none;">
                                                          <option value="ASC" ${
                                                            field.sortOrder ===
                                                            "ASC"
                                                              ? "selected"
                                                              : ""
                                                          }>ASC</option>
                                                          <option value="DESC" ${
                                                            field.sortOrder ===
                                                            "DESC"
                                                              ? "selected"
                                                              : ""
                                                          }>DESC</option>
                                                  </select>
                                          </td>
                                  `;
              webSelectedFields.appendChild(row);
            });

            selectedMobileFields.forEach((field) => {
              const row = document.createElement("tr");
              row.innerHTML = `
                                          <td style="padding: 5px;"><input type="checkbox" value="${
                                            field.fieldId
                                          }" /></td>
                                          <td style="padding: 5px;">${
                                            field.fieldName
                                          }</td>
                                          <td style="padding: 5px;">
                                                  <select class="sort-dropdown" style="appearance: none; -moz-appearance: none; -webkit-appearance: none;">
                                                          <option value="ASC" ${
                                                            field.sortOrder ===
                                                            "ASC"
                                                              ? "selected"
                                                              : ""
                                                          }>ASC</option>
                                                          <option value="DESC" ${
                                                            field.sortOrder ===
                                                            "DESC"
                                                              ? "selected"
                                                              : ""
                                                          }>DESC</option>
                                                  </select>
                                          </td>
                                  `;
              mobileSelectedFields.appendChild(row);
            });
          }
        })
        .catch((error) => {
          console.error("Error fetching edit fields:", error);
        });
    } else {
      console.error("Template dropdown not found in the DOM");
    }
  } else {
    console.error("Add Template Div not found in the DOM");
  }
}

function deleteTemplate() {
  const templateDropdown = document.getElementById("leadFilterDropdown");
  if (templateDropdown) {
    const selectedTemplateId = templateDropdown.value;
    console.log("Selected Template ID:", selectedTemplateId);

    fetch(`/api/template/delete/${selectedTemplateId}`, {
      method: "DELETE",
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error("Network response was not ok");
        }
        return response.text();
      })
      .then((data) => {
        alert("Template deleted successfully!");
        location.reload();
      })
      .catch((error) => {
        console.error("Error deleting template:", error);
        alert("Error deleting template. Please try again.");
      });
  } else {
    console.error("Template dropdown not found in the DOM");
  }
}

function moveFieldUp(value) {
  const tableBody = document.getElementById(value);
  if (!tableBody) {
    console.error("Table body not found in the DOM");
    return;
  }

  const selectedRows = Array.from(
    tableBody.querySelectorAll("tr input[type='checkbox']:checked")
  ).map((checkbox) => checkbox.closest("tr"));

  selectedRows.forEach((row) => {
    const previousRow = row.previousElementSibling;
    if (previousRow) {
      tableBody.insertBefore(row, previousRow);
    }
  });
}

function moveFieldDown(value) {
  const tableBody = document.getElementById(value);
  if (!tableBody) {
    console.error("Table body not found in the DOM");
    return;
  }

  const selectedRows = Array.from(
    tableBody.querySelectorAll("tr input[type='checkbox']:checked")
  ).map((checkbox) => checkbox.closest("tr"));

  selectedRows.reverse().forEach((row) => {
    const nextRow = row.nextElementSibling;
    if (nextRow) {
      tableBody.insertBefore(nextRow, row);
    }
  });
}

function toggleSearch() {
  // Toggle visibility of the search form on button click
  closeTemplateDialog();
  const searchForm = document.getElementById("mainSearchForm");
  if (searchForm.style.display === "" || searchForm.style.display === "none") {
    searchForm.style.display = "block";
    const basicForm = document.getElementById("basicForm");
    const advancedForm = document.getElementById("advancedForm");
    const basicBtn = document.getElementById("basicBtn");
    const advancedBtn = document.getElementById("advancedBtn");

    if (basicForm) basicForm.style.display = "block";
    if (advancedForm) advancedForm.style.display = "none";
    if (basicBtn) basicBtn.style.display = "block";
    if (advancedBtn) advancedBtn.style.display = "block";
    //   document.querySelector('#basicBtn').classList.remove("hidden");
  } else {
    searchForm.style.display = "none";
  }
}

function showForm(formName) {
  const basicForm = document.getElementById("basicForm");
  const advancedForm = document.getElementById("advancedForm");
  const basicBtn = document.getElementById("basicBtn");
  const advancedBtn = document.getElementById("advancedBtn");
  if (formName === "basic") {
    basicForm.style.display = "block";
    basicBtn.classList.add("activeTab");
    advancedForm.style.display = "none";
    advancedBtn.classList.remove("activeTab");
  } else if (formName === "advanced") {
    basicForm.style.display = "none";
    basicBtn.classList.remove("activeTab");
    advancedForm.style.display = "block";
    advancedBtn.classList.add("activeTab");
    const storedTemplateId = localStorage.getItem("selectedTemplateId");
    const storedTemplate = templates.find(
      (template) => template.templateId === parseInt(storedTemplateId)
    );
    populateAdvancedFormRows(
      JSON.parse(storedTemplate?.searchCriteriaList || "{}"),
      true
    );
  }
}

function addRow() {
  const mainAdvancedRow = document.getElementById("mainAdvancedRow");
  if (mainAdvancedRow) {
    const newRow = mainAdvancedRow.cloneNode(true);
    newRow.id = ""; // Clear the ID to avoid duplicates

    // Ensure all inputs in the new row are enabled and cleared
    newRow.querySelectorAll("select, input").forEach((el) => {
      el.disabled = false;
    });
    const valueInput = newRow.querySelector(".valueInput");
    if (valueInput) {
      valueInput.value = ""; // Clear previous value
      valueInput.style.display = "block"; // Ensure it's visible
    }

    const lastDropdown = newRow.querySelector(
      ".logic-operator-dropdown-hidden"
    );
    if (lastDropdown) {
      lastDropdown.remove();
    }
    const dropdown = document.createElement("select");
    dropdown.classList.add("logic-operator-dropdown");
    const andOption = document.createElement("option");
    andOption.value = "AND";
    andOption.textContent = "AND";
    const orOption = document.createElement("option");
    orOption.value = "OR";
    orOption.textContent = "OR";

    const mainMatchOptions = document.querySelector('input[name="match"]');
    if (mainMatchOptions && mainMatchOptions.checked) {
      andOption.selected = true;
    } else {
      orOption.selected = true;
    }
    dropdown.appendChild(andOption);
    dropdown.appendChild(orOption);
    newRow.insertBefore(dropdown, newRow.firstChild);
    const fewerButton = document.querySelector("#fewerButton");
    if (fewerButton) {
      fewerButton.style.display = "block";
    }
    newRow.style["margin-top"] = "10px";
    const fieldTypeDropdown = newRow.querySelector(".fieldType");
    if (fieldTypeDropdown) {
      fieldTypeDropdown.innerHTML = ""; // Clear existing options
      allFields.forEach((field) => {
        if (
          field.visible === false ||
          field.searchMode === "basic" ||
          field.searchMode === "none" ||
          !field.searchMode
        ) {
          return; // Skip rendering if the field is not visible
        }
        const option = document.createElement("option");
        option.value = field.searchId;
        option.textContent = field.label;
        fieldTypeDropdown.appendChild(option);
      });
    }
    const eventListenerValueInput =
      fieldTypeDropdown.nextElementSibling.nextElementSibling;
    if (
      eventListenerValueInput &&
      eventListenerValueInput.tagName.toLowerCase() === "input"
    ) {
      eventListenerValueInput.addEventListener(
        "input",
        debounce((event) => {
          const inputValue = event.target.value;
          if (inputValue.trim() !== "") {
            fetch(
              `/api/fieldSearch/Lead/${fieldTypeDropdown.value}/${inputValue}`
            )
              .then((response) => response.json())
              .then((data) => {
                console.log("Search results:", data);
                // Create a dropdown to display search results
                const dropdown = document.createElement("ul");
                dropdown.classList.add("search-results-dropdown");

                // Populate the dropdown with search results
                data.forEach((item) => {
                  const listItem = document.createElement("li");
                  listItem.textContent = item; // Adjust based on your data structure
                  listItem.addEventListener("click", () => {
                    eventListenerValueInput.value = item; // Populate the input field with the selected value
                    dropdown.remove(); // Remove the dropdown after selection
                  });
                  dropdown.appendChild(listItem);
                });
                // Position the dropdown near the input field
                dropdown.style.position = "absolute";
                dropdown.style.top = `${
                  eventListenerValueInput.offsetTop +
                  eventListenerValueInput.offsetHeight
                }px`;
                dropdown.style.left = `${eventListenerValueInput.offsetLeft}px`;
                dropdown.style.zIndex = "1000";
                dropdown.style.backgroundColor = "#fff";
                dropdown.style.border = "1px solid #ccc";
                dropdown.style.boxShadow = "0 4px 6px rgba(0, 0, 0, 0.1)";
                dropdown.style.padding = "5px";
                dropdown.style.listStyle = "none";
                dropdown.style.maxHeight = "150px";
                dropdown.style.overflowY = "auto";
                dropdown.style.width = `${eventListenerValueInput.offsetWidth}px`;

                // Close the dropdown if clicked outside
                document.addEventListener("click", (event) => {
                  if (
                    !dropdown.contains(event.target) &&
                    event.target !== eventListenerValueInput
                  ) {
                    dropdown.remove();
                  }
                });
                // Remove any existing dropdown and append the new one
                const existingDropdown =
                  eventListenerValueInput.parentNode.querySelector(
                    ".search-results-dropdown"
                  );
                if (existingDropdown) {
                  existingDropdown.remove();
                }
                eventListenerValueInput.parentNode.appendChild(dropdown);
              })
              .catch((error) =>
                console.error("Error fetching field search:", error)
              );
          }
        }, 3000)
      );
    }
    handleDateFieldChange(newRow.querySelector(".fieldType"));
    mainAdvancedRow.parentNode.appendChild(newRow);
  }
}

function removeRow() {
  const mainAdvancedRow = document.getElementById("mainAdvancedRow");
  const rows = mainAdvancedRow.parentNode.querySelectorAll(".mainAdvancedRow");
  if (rows.length > 1) {
    rows[rows.length - 1].remove();
    if (rows.length == 2) {
      const fewerButton = document.querySelector("#fewerButton");
      if (fewerButton) {
        fewerButton.style.display = "none";
      }
    }
  } else {
    alert("At least one row should be present.");
  }
}

function updateOperators(value) {
  const rows = document.querySelectorAll(".mainAdvancedRow");
  rows.forEach((row) => {
    const logicOperatorDropdown = row.querySelector(".logic-operator-dropdown");
    if (logicOperatorDropdown) {
      logicOperatorDropdown.value = value;
    }
  });
}

handleMassEdit = function (e) {
  if (e) e.preventDefault();

  console.log("Mass edit clicked"); // Debug check

  const selectedLeads = getSelectedLeads();
  if (!selectedLeads || selectedLeads.length === 0) {
    alert("Please select at least one lead to edit.");
    return;
  }

  // Multiple leads selected - show mass edit popup
  showMassEditPopup(selectedLeads);
};

// New function to handle the mass edit popup display
function showMassEditPopup(selectedLeads) {
  console.log("Showing mass edit for", selectedLeads.length, "leads");
  populateSelectableFields();
  // Show the popup
  const popup = document.getElementById("massEditOverlay");
  popup.style.display = "flex";

  // Update the popup title with count
  document.querySelector(
    ".popup-header h2"
  ).textContent = `Mass Edit (${selectedLeads.length} Leads Selected)`;

  // Store selected lead IDs for form submission
  popup.dataset.selectedLeadIds = JSON.stringify(
    selectedLeads.map((lead) => lead.leadId || lead.id)
  );

  // Reset form fields and checkboxes
  const formMassEdit = popup.querySelector(".mainbuttonpanel");
  const inputs = formMassEdit.querySelectorAll("input, select");
  inputs.forEach((input) => {
    if (input.type === "checkbox") {
      input.checked = false; // Uncheck all checkboxes
    } else if (input.type !== "button" && input.type !== "submit") {
      input.value = "";
      if (input.tagName === "SELECT") {
        input.selectedIndex = 0; // Reset to first option
      }
    }
  });

  // Set default lead stage to "NEW" if available
  const leadStageSelect = formMassEdit.querySelector(
    'select[name="leadStage"]'
  );
  if (leadStageSelect) leadStageSelect.value = "NEW";
}

function populateSelectableFields() {
    const popup = document.getElementById("massEditOverlay");
    // Populate leadStage, category, and leadSource options from allFields
    const leadStageField = allFields.find(f => f.name === "leadStage");
    const categoryField = allFields.find(f => f.name === "category");
    const leadSourceField = allFields.find(f => f.name === "leadSource");

    // Helper to set options for a select element
    function setSelectOptions(selectElem, optionsString, defaultOptionText) {
      if (!selectElem || !optionsString) return;
      selectElem.innerHTML = "";
      if (defaultOptionText) {
        const defaultOpt = document.createElement("option");
        defaultOpt.value = "";
        defaultOpt.textContent = defaultOptionText;
        selectElem.appendChild(defaultOpt);
      }
      optionsString.split(" | ").forEach(opt => {
        const optionElem = document.createElement("option");
        optionElem.value = opt;
        optionElem.textContent = opt;
        selectElem.appendChild(optionElem);
      });
    }

    // Lead Stage
    if (leadStageField && leadStageField.options) {
      const leadStageSelect = popup.querySelector('select.input-field:not([name]):not([id])');
      setSelectOptions(leadStageSelect, leadStageField.options);
    }

    // Lead Source
    if (leadSourceField && leadSourceField.options) {
      // Find the second select.input-field (leadSource)
      const selects = popup.querySelectorAll('select.input-field');
      let leadSourceSelect = null;
      selects.forEach(sel => {
        // Try to match by label text
        const label = sel.closest(".form-group")?.querySelector("label");
        if (label && label.textContent.trim().toLowerCase().includes("lead source")) {
          leadSourceSelect = sel;
        }
      });
      setSelectOptions(leadSourceSelect, leadSourceField.options, "--Select--");
    }

    // Category
    if (categoryField && categoryField.options) {
      // Find the select.input-field under Category label
      const selects = popup.querySelectorAll('select.input-field');
      let categorySelect = null;
      selects.forEach(sel => {
        const label = sel.closest(".form-group")?.querySelector("label");
        if (label && label.textContent.trim().toLowerCase() === "category") {
          categorySelect = sel;
        }
      });
      setSelectOptions(categorySelect, categoryField.options);
    }
}

// Function to get selected leads
function getSelectedLeads() {
  // Fetch all checked checkboxes
  const leadCheckboxes = document.querySelectorAll(".lead-checkbox:checked");

  // Map the checked checkboxes to their corresponding lead IDs
  const leadIdsToExport = Array.from(leadCheckboxes).map(
    (checkbox) => checkbox.dataset.leadId
  );

  // Find the corresponding lead objects in `leadsData.allLeads`
  const selectedLeads = leadsData.filter((lead) =>
    leadIdsToExport.includes(String(lead.leadId))
  );

  console.log("Selected Leads:", selectedLeads); // Debugging
  return selectedLeads;
}

async function saveMassEditedLeads() {
  const popup = document.getElementById("massEditOverlay");
  const selectedLeadIds = JSON.parse(popup.dataset.selectedLeadIds || "[]");
  const selectedLeads = getSelectedLeads(); // Make sure this returns the full lead objects

  if (selectedLeads.length === 0) {
    alert("No leads selected for editing.");
    return;
  }

  // Get all checked fields and their values
  const changes = {};
  const checkboxes = document.querySelectorAll(".field-checkbox:checked");

  if (checkboxes.length === 0) {
    alert(
      "Please select at least one field to update by checking the checkboxes."
    );
    return;
  }

  checkboxes.forEach((checkbox) => {
    const fieldName = checkbox.dataset.field;
    const formGroup = checkbox.closest(".form-group");

    switch (fieldName) {
      case "leadOwner":
        if (document.getElementById("leadOwnerName").value) {
          changes.leadOwner = document.getElementById("leadOwnerName").value;
          changes.leadOwnerEmail =
            document.getElementById("leadOwnerEmail").value;
        }
        break;

      case "leadStage":
        changes.leadStage = formGroup.querySelector("select").value;
        break;

      case "expectedRevenue":
        changes.expectedRevenue =
          formGroup.querySelector('input[type="text"]').value;
        break;

      case "expectedClosingDate":
        changes.expectedClosingDate =
          formGroup.querySelector('input[type="date"]').value;
        break;

      case "leadSource":
        changes.leadSource = formGroup.querySelector("select").value;
        break;

      // 1. First fix the field name in your switch case
      case "nextFollowUp":
        const nextFollowUpFormGroup = checkbox.closest(".form-group"); // Changed variable name
        const dateInput =
          nextFollowUpFormGroup.querySelector('input[type="date"]');
        const timeContainer = nextFollowUpFormGroup.querySelector(
          ".time-input-container"
        );

        if (!timeContainer) {
          console.error("Time container not found");
          break;
        }

        // Get all time selects reliably
        const timeSelects = timeContainer.querySelectorAll("select.time-input");
        if (timeSelects.length < 3) {
          console.error("Time inputs not found");
          break;
        }

        const hoursSelect = timeSelects[0];
        const minutesSelect = timeSelects[1];
        const ampmSelect = timeSelects[2];

        if (
          dateInput?.value &&
          hoursSelect?.value &&
          minutesSelect?.value &&
          ampmSelect?.value
        ) {
          // Convert 12-hour to 24-hour format
          let hours24 = parseInt(hoursSelect.value);
          if (ampmSelect.value === "PM" && hours24 < 12) {
            hours24 += 12;
          } else if (ampmSelect.value === "AM" && hours24 === 12) {
            hours24 = 0;
          }

          // Create properly formatted datetime string
          changes.nextFollowUpOn = `${dateInput.value}T${String(
            hours24
          ).padStart(2, "0")}:${minutesSelect.value.padStart(2, "0")}`;
        }
        break;

      case "dealNoOfCents":
        changes.dealNoOfCents = formGroup.querySelector(
          'input[type="number"]'
        ).value;
        break;

      case "dealTotalValue":
        changes.dealTotalValue = formGroup.querySelector(
          'input[type="number"]'
        ).value;
        break;

      case "category":
        changes.category = formGroup.querySelector("select").value;
        break;
    }
  });

  // Filter out empty values
  Object.keys(changes).forEach((key) => {
    if (
      changes[key] === undefined ||
      changes[key] === "" ||
      changes[key] === null
    ) {
      delete changes[key];
    }
  });

  if (Object.keys(changes).length === 0) {
    alert("No valid changes detected. Please check your inputs.");
    return;
  }
  // Filter out empty values
  Object.keys(changes).forEach((key) => {
    if (
      changes[key] === undefined ||
      changes[key] === "" ||
      changes[key] === null ||
      (key === "nextFollowUpOn" && !isValidDateTime(changes[key]))
    ) {
      delete changes[key];
    }
  });

  // Helper function to validate datetime
  function isValidDateTime(dateTimeString) {
    if (!dateTimeString) return false;
    return !isNaN(Date.parse(dateTimeString));
  }
  // Create update payload - include ALL fields but only update changed ones
  const updates = selectedLeads.map((lead) => {
    const update = {
      leadId: lead.leadId,
      // Preserve all existing values
      ...lead,
      // Only override changed fields
      ...(changes.leadStage && { leadStage: changes.leadStage }),
      ...(changes.leadOwner && { leadOwner: changes.leadOwner }),
      ...(changes.leadOwnerEmail && { leadOwnerEmail: changes.leadOwnerEmail }),
      ...(changes.category && { category: changes.category }),
      ...(changes.expectedClosingDate && {
        expectedClosingDate: changes.expectedClosingDate,
      }),
      ...(changes.expectedRevenue && {
        expectedRevenue: changes.expectedRevenue,
      }),
      // CHANGED FROM nextFollowUp to nextFollowUpOn
      ...(changes.nextFollowUpOn && { nextFollowUpOn: changes.nextFollowUpOn }),
      // Add all other fields similarly...

      // Handle nested objects
      sourceInfo: {
        ...lead.sourceInfo,
        ...(changes.leadSource && { leadSource: changes.leadSource }),
      },
      wonInfo: {
        ...(lead.wonInfo || {}), // Handle case where wonInfo might be null
        ...(changes.dealNoOfCents && { dealNoOfCents: changes.dealNoOfCents }),
        ...(changes.dealTotalValue && {
          dealTotalValue: changes.dealTotalValue,
        }),
      },
    };

    return update;
  });

  console.log("Sending to backend:", updates);

  try {
    const response = await fetch("/api/bulk-update", {
      method: "PUT",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(updates),
    });

    if (!response.ok) {
      const errorData = await response.json();
      throw new Error(errorData.message || `HTTP error ${response.status}`);
      fetchLeads(); // Refresh leads after update
    }

    const result = await response.json();
    console.log("Bulk update successful:", result);
    alert(`Successfully updated ${updates.length} leads!`);
    popup.style.display = "none";
    // Implement this function to refresh your UI
  } catch (error) {
    console.error("Update failed:", error);
    alert(`Update failed: ${error.message}`);
  }
}

function refreshLeads() {
  const recordsPerPage = document.getElementById("recordsPerPage");
  recordsPerPage.value = 25;
  currentPage = 0;
  size = 25;
  const searchForm = document.getElementById("mainSearchForm");
  if (searchForm.style.display !== "" && searchForm.style.display !== "none") {
    if (document.querySelector(".activeTab").id === "basicBtn") {
      basicLeadsSearch();
    } else if (document.querySelector(".activeTab").id === "advancedBtn") {
      fetchAdvancedSearch(getAdvancedSearchFormRows());
    }
  } else fetchAdvancedSearch(getSelectedTemplateSearchCriteriaList());
}

function searchLeads(event) {
  event.preventDefault();
  const activeForm = document.querySelector(".activeTab").id;
  if (activeForm === "basicBtn") {
    basicLeadsSearch();
  } else if (activeForm === "advancedBtn") {
    fetchAdvancedSearch(getAdvancedSearchFormRows());
  }
}

function basicLeadsSearch() {
  const basicForm = document.getElementById("basicForm");
  const inputs = basicForm.querySelectorAll("input, select, textarea");
  const queryParams = new URLSearchParams();
  const recordsPerPage = document.getElementById("recordsPerPage");
  let pageSize = parseInt(recordsPerPage ? recordsPerPage.value : 50);
  const searchCriteriaList = { criteriaList: [], operations: [] };
  inputs.forEach((input, index) => {
    if (input.name && input.value.trim() !== "") {
      if (
        dateFields.includes(input.name) ||
        dateTimeFields.includes(input.name)
      ) {
        let value = input.value.trim();
        if (value === "Custom") {
          const startDate = input.getAttribute("startDate");
          const endDate = input.getAttribute("endDate");
          value = JSON.stringify({
            startDate,
            endDate,
          });
        }
        searchCriteriaList.criteriaList.push({
          key: input.name,
          value: value,
          operation: "date",
        });
      } else {
        searchCriteriaList.criteriaList.push({
          key: input.name,
          value: input.value.trim(),
          operation: "equals",
        });
      }
      if (index > 0) {
        searchCriteriaList.operations.push("AND");
      }
    }
  });
  fetchAdvancedSearch(searchCriteriaList);
  // showLoading();
  // let url = `/api/basic-search?${queryParams.toString()}&page=${currentPage}&size=${size}`;
  // fetch(url)
  //   .then((response) => response.json())
  //   .then((data) => {
  //     leadsData = JSON.parse(JSON.stringify(data.content)); // Store leads data in global variable
  //     renderLeads(data.content);
  //     updatePagination(data);
  //   })
  //   .catch((error) => console.error("Error in basic lead search:", error))
  //   .finally(() => {
  //     hideLoading();
  //   });
}

function openLeadView(leadId, leadIndex, form) {
  // Store the current leads and index in sessionStorage
  const viewData = {
    currentIndex: leadIndex,
    leads: leadsData,
    filter: document.getElementById("leadFilterDropdown").value,
    totalElements: totalElements,
    form: form,
  };

  sessionStorage.setItem("leadViewData", JSON.stringify(viewData));
  window.location.href = `viewLead.html?leadId=${leadId}`;
}

async function getCurrentUsername() {
  try {
    const response = await fetch("/api/getCurrentUser");
    if (!response.ok) {
      throw new Error(`HTTP error! Status: ${response.status}`);
    }
    const data = await response.json();
    localStorage.setItem("userDetails", JSON.stringify(data));
    return data.email;
  } catch (error) {
    console.error("Error fetching current username:", error);
    return "Guest"; // Fallback username
  }
}

async function exportData() {
  const radioButton = document.querySelector(
    'input[name="exportOption"]:checked'
  );
  if (!radioButton) {
    alert("Please select an export option.");
    return;
  }

  const table = document.querySelector("#leads-table");
  if (!table) {
    console.error("Table not found in the DOM");
    return;
  }

  const fromInput = document.getElementById("fromRecord");
  const toInput = document.getElementById("toRecord");

  const from = parseInt(fromInput ? fromInput.value - 1 : 0);
  const to = parseInt(toInput ? toInput.value : 0);

  let rowsToExport = [];
  if (radioButton.value === "currentPage") {
    rowsToExport = Array.from(table.querySelectorAll("tbody tr"));
    if (from && to && (from < 0 || to > rowsToExport.length || from >= to)) {
      alert(
        "Invalid range specified. Please check the 'from' and 'to' values."
      );
      return;
    }
    if (from && to) rowsToExport = rowsToExport.slice(from, to);
  } else if (radioButton.value === "selectedRecords") {
    rowsToExport = Array.from(
      table.querySelectorAll("tbody tr input.lead-checkbox:checked")
    ).map((checkbox) => checkbox.closest("tr"));
    if (rowsToExport.length === 0) {
      alert("Please select at least one lead to export.");
      return;
    }
  } else if (radioButton.value === "allColumnRecords") {
    return exportAllColumnsData(from, to);
  } else if (radioButton.value === "searchRecords") {
    const searchMainDiv = document.getElementById("mainSearchForm");
    if (
      searchMainDiv &&
      (searchMainDiv.style.display === "" ||
        searchMainDiv.style.display === "none")
    ) {
      alert(
        "Please perform a search using Basic Search or Advanced Search first."
      );
      return;
    }
    const activeTab = document.querySelector(".activeTab");
    if (activeTab) {
      const formId = activeTab.id === "basicBtn" ? "basicForm" : "advancedForm";
      const formSearch = document.getElementById(formId);
      const inputs = formSearch.querySelectorAll("input, select, textarea");
      const isPopulated = Array.from(inputs).some(
        (input) => input.value.trim() !== ""
      );

      if (!isPopulated) {
        alert(
          "Please perform a search using Basic Search or Advanced Search first."
        );
        return;
      }

      rowsToExport = Array.from(table.querySelectorAll("tbody tr"));
      if (from && to && (from < 0 || to > rowsToExport.length || from >= to)) {
        alert(
          "Invalid range specified. Please check the 'from' and 'to' values."
        );
        return;
      }
      if (from && to) rowsToExport = rowsToExport.slice(from, to);
    } else {
      alert(
        "Please perform a search using Basic Search or Advanced Search first."
      );
      return;
    }
  }

  if (rowsToExport.length === 0) {
    alert("No data available to export.");
    return;
  }

  try {
    const email = await getCurrentUsername();
    const screen = "Lead";
    const details = `User exported ${rowsToExport.length} records using option: ${exportType}`;
    const activity = "EXPORT";
    const isMobile = /android|iphone|ipad|ipod|windows phone/i.test(
      navigator.userAgent
    );
    const device = isMobile ? "Mobile" : "Web";

    const res = await fetch("https://api.ipify.org?format=json");
    const ipData = await res.json();

    const auditLog = {
      user: email,
      activity: activity,
      details: details,
      device: device,
      location: ipData.ip,
      screen: screen,
    };

    await fetch("/api/audit-log", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(auditLog),
    });
  } catch (e) {
    console.error("Audit logging failed:", e);
  }
  const allHeaders = Array.from(table.querySelectorAll("thead th")).map((th) =>
    th.textContent.trim()
  );
  const headers = allHeaders.filter(
    (header) => header !== "" && header !== "Recording"
  ); // Exclude checkbox and Recording column

  const csvContent = [
    headers.join(","), // Add headers
    ...rowsToExport.map((row) => {
      const cells = Array.from(row.querySelectorAll("td"))
        .filter((_, index) => {
          const header = allHeaders[index];
          return header !== "Recording" && header !== "";
        })
        .map((cell) => {
          const cellContent = cell.textContent.trim();
          return `"${cellContent.replace(/"/g, '""')}"`; // Escape double quotes
        });
      return cells.join(",");
    }),
  ].join("\n");

  const blob = new Blob([csvContent], { type: "text/csv" });
  const url = window.URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = "exported_data.csv";
  document.body.appendChild(a);
  a.click();
  a.remove();
}

function exportAllColumnsData(from, to) {
  if (from == null || to == null || from < 0 || from >= to) {
    alert("Invalid range specified. Please check the 'from' and 'to' values.");
    return;
  }

  const size = to - from; // number of records to fetch
  const page = Math.floor(from / size); // page calculation (0-based)

  showLoading();
  fetch(`/api/advanced-search?page=${page}&size=${size}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify({
      ...getSelectedTemplateSearchCriteriaList(),
    }),
  })
    .then((response) => response.json())
    .then((data) => {
      const rowsToExport = data.content;
      if (rowsToExport.length === 0) {
        alert("No data available to export.");
        return;
      }

      const keys = Object.keys(rowsToExport[0]);
      const headers = allFields
        .map((field) => {
          return field.label;
        })
        .filter((header) => header !== "" && header !== "leadId");
      rowsToExport.forEach((row) => {
          allFields.forEach((field) => {
                  Object.keys(row).forEach((key) => {
          if (typeof row[key] === "object" && row[key] !== null) {
            Object.keys(row[key]).forEach((nestedKey) => {
              if(nestedKey === field.name)
              row[`${nestedKey}`] = row[key][nestedKey];
            });
            delete row[key];
          }
        });
        });
      });
      const csvContent = [
        headers.join(","),
        ...rowsToExport.map((row) => {
          const cells = keys
            .map((key) => (key !== "leadId" ? row[key] : null))
            .filter((val) => val !== null);
          return cells.join(",");
        }),
      ].join("\n");

      const blob = new Blob([csvContent], { type: "text/csv" });
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = "exported_data.csv";
      document.body.appendChild(a);
      a.click();
      a.remove();
    })
    .catch((error) => console.error("Error fetching advanced search:", error))
    .finally(() => {
      hideLoading();
    });
}


function hideExportRange() {
  const exportRange = document.querySelector(".from-to-container");
  if (
    exportRange &&
    (exportRange.style.display === "" || exportRange.style.display === "flex")
  ) {
    exportRange.style.display = "none";
  } else {
    console.error("Export range element not found in the DOM");
  }
}

function showExportRange() {
  const exportRange = document.querySelector(".from-to-container");
  if (exportRange && exportRange.style.display === "none") {
    exportRange.style.display = "flex";
  } else {
    console.error("Export range element not found in the DOM");
  }
}

function handleDateFieldChange(selectElem) {
  const conditionDropdown = selectElem.nextElementSibling;
  const valueInput = conditionDropdown.nextElementSibling;
  const mainAdvancedRow = valueInput.closest(".mainAdvancedRow");
  // Check if the selected field is a date-related field
  if (
    dateFields.includes(selectElem.value) ||
    dateTimeFields.includes(selectElem.value)
  ) {
    // Hide the condition dropdown
    if (mainAdvancedRow.querySelector(".dateCondition")) {
      mainAdvancedRow.querySelector(".dateCondition").value = "Today";
      handleDateConditionChange({
        target: mainAdvancedRow.querySelector(".dateCondition"),
      });
      return;
    }
    conditionDropdown.style.display = "none";
    valueInput.style.display = "none";
    // Change valueInput type to select and populate it with options
    const dateCondition = document.createElement("select");
    dateCondition.classList.add("conditionSelect");
    dateCondition.id = "advancedValue";
    dateCondition.classList.add("dateCondition");
    dateCondition.innerHTML = `
        <option value="Custom">Custom</option>
        <option value="Today" selected>Today</option>
        <option value="Yesterday">Yesterday</option>
        <option value="Tomorrow">Tomorrow</option>
        <option value="Last_Week">Last Week</option>
        <option value="Current_Week">Current week</option>
        <option value="Next_Week">Next Week</option>
        <option value="Last_Month">Last Month</option>
        <option value="Current_Month">Current Month</option>
        <option value="Next_Month">Next Month</option>
        <option value="Last_7_Days">Last 7 Days</option>
        <option value="Next_7_Days">Next 7 Days</option>
        <option value="Last_30_Days">Last 30 Days</option>
        <option value="Next_30_Days">Next 30 Days</option>
        <option value="Last_60_Days">Last 60 Days</option>
        <option value="Next_60_Days">Next 60 Days</option>
        <option value="Last_90_Days">Last 90 Days</option>
        <option value="Next_90_Days">Next 90 Days</option>
        <option value="1_Quarter">1 Quarter</option>
        <option value="2_Quarter">2 Quarter</option>
        <option value="3_Quarter">3 Quarter</option>
        <option value="4_Quarter">4 Quarter</option>
        <option value="Last_Quarter">Last Quarter</option>
        <option value="Current_Quarter">Current Quarter</option>
        <option value="Next_Quarter">Next Quarter</option>
        <option value="Current_Year">Current Year</option>
        <option value="Next_Year">Next Year</option>
        <option value="Last_Year">Last Year</option>
        <option value="QTD">QTD(Quarter Start Till Date)</option>
        <option value="MTD">MTD(Month start to till date)</option>
        <option value="YTD">YTD(Start of year to till date)</option>
        <option value="Date_is_not_empty">Date is not empty</option>
        <option value="Date_is_empty">Date is empty</option>
    `;
    mainAdvancedRow.appendChild(dateCondition);
    dateCondition.addEventListener("change", function (e) {
      handleDateConditionChange(e);
    });

    function handleDateConditionChange(e) {
      const selectedCondition = e.target.value;
      if (selectedCondition === "Custom") {
        const customDateInputs = document.createElement("div");
        customDateInputs.id = "customDateInputs";
        customDateInputs.innerHTML = `
      <label for=${
        selectElem.value + "startDate"
      } class="custom-date-input">Start Date:</label>
      <input type=${
        dateTimeFields.includes(selectElem.value) ? "datetime-local" : "date"
      } class="custom-date-input" placeholder="Start Date" id=${
          selectElem.value + "startDate"
        } />
      <label for=${
        selectElem.value + "endDate"
      } class="custom-date-input">End Date:</label>
      <input type=${
        dateTimeFields.includes(selectElem.value) ? "datetime-local" : "date"
      } class="custom-date-input" placeholder="End Date" id=${
          selectElem.value + "endDate"
        } />
    `;
        if (mainAdvancedRow) {
          mainAdvancedRow.appendChild(customDateInputs);
        }
      } else {
        // Remove custom date inputs if they exist
        const customDateInputs =
          mainAdvancedRow.querySelector("#customDateInputs");
        if (customDateInputs) customDateInputs.remove();
      }
    }
  } else {
    // Restore default condition options
    conditionDropdown.style.display = "block"; // Show the condition dropdown
    valueInput.style.display = "block"; // Show the value input
    conditionDropdown.innerHTML = `
                <option value="equals">is</option>
                  <option value="notEquals">is not</option>
                  <option value="beginsWith">begins with</option>
                  <option value="endsWith">ends with</option>
                  <option value="contains">contains</option>
                  <option value="noContains">not contains</option>
                  <option value="isEmpty">is empty</option>
                  <option value="isNotEmpty">is not empty</option>
            `;
    conditionDropdown.innerHTML =
      conditionDropdown.innerHTML +
      `${
        allFields.some(
          (field) =>
            field.searchId === selectElem.value && field.type === "user"
        )
          ? `<option value="isCurrentUser">is current user</option>
      <option value="isNotCurrentUser">is not current user</option>
      <option value="reportsTo">reports to</option>`
          : ""
      }`;
    valueInput.type = "text"; // Change input type back to text
    mainAdvancedRow.querySelectorAll(".custom-date-input").forEach((input) => {
      input.remove(); // Remove custom date inputs if they exist
    });
    mainAdvancedRow.querySelectorAll(".dateCondition").forEach((select) => {
      select.remove(); // Remove date condition select if it exists
    });
    handleConditionChange(conditionDropdown);
  }

  // Call handleConditionChange to hide/show input based on current condition.
}

// NEW: Define handleConditionChange globally
function handleConditionChange(conditionSelect) {
  // Find the parent row
  const row = conditionSelect.closest(".mainAdvancedRow");

  // Ensure the row was found
  if (!row) {
    console.error("Could not find parent row for conditionSelect");
    return;
  }

  // Find the valueInput within the row
  const valueInput = row.querySelector(".valueInput");

  // Ensure the valueInput was found
  if (!valueInput) {
    console.error("Could not find valueInput in the row");
    return;
  }

  const selectedCondition = conditionSelect.value;
  console.log("14. Selected condition:", selectedCondition);

  if (
    selectedCondition === "isEmpty" ||
    selectedCondition === "isNotEmpty" ||
    selectedCondition === "isCurrentUser" ||
    selectedCondition === "isNotCurrentUser"
  ) {
    valueInput.style.display = "none"; // Hide input for these conditions
  } else {
    valueInput.style.display = "block"; // Show input for other conditions
  }
}

function deleteSelectedLeads() {
  const leadCheckboxes = document.querySelectorAll(".lead-checkbox:checked");
  const leadIdsToDelete = Array.from(leadCheckboxes).map(
    (checkbox) => checkbox.dataset.leadId
  );

  if (leadIdsToDelete.length === 0) {
    alert("Please select leads to delete.");
    return;
  }

  if (
    confirm(`Are you sure you want to delete ${leadIdsToDelete.length} leads?`)
  ) {
    fetch("/api/delete", {
      method: "DELETE",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(leadIdsToDelete), // Directly send the array of leadIds
    })
      .then((response) => response.text())
      .then((data) => {
        fetchAdvancedSearch(getSelectedTemplateSearchCriteriaList()); // Refresh leads after deletion
      })
      .catch((error) => {
        console.error("Error deleting leads:", error);
        alert("Failed to delete leads. Please try again.");
      });
  }
}

function cancelSearch() {
  const searchForm = document.getElementById("mainSearchForm");
  searchForm.style.display = "none"; // Hide the search form
  const inputs = document.querySelectorAll(
    "#basicForm input, #basicForm select, #basicForm textarea, #advancedForm input, #advancedForm select, #advancedForm textarea"
  );
  document.querySelectorAll(".activeTab").forEach((tab) => {
    tab.classList.remove("activeTab");
  });
  document.getElementById("basicBtn").classList.add("activeTab");
  inputs.forEach((input) => {
    input.value = "";
  });
  fetchAdvancedSearch(getAdvancedSearchFormRows()); // Reload the leads table with all data
}

function openUserPopup() {
  console.log("Opening user selection popup");
  fetch("/api/getUsers")
    .then((response) => response.json())
    .then((users) => {
      const userList = document.getElementById("userList");
      userList.innerHTML = "";

      users.forEach((user) => {
        const row = document.createElement("tr");
        row.innerHTML = `
                    <td>${user.username || "N/A"}</td>
                    <td>${user.email || "N/A"}</td>
                    <td>${user.mobile || "N/A"}</td>
                    <td>${user.profile || "N/A"}</td>
                    <td>${user.reportingTo || "N/A"}</td>
                `;
        row.addEventListener("click", function () {
          document.getElementById("leadOwnerName").value = user.username || "";
          document.getElementById("leadOwnerEmail").value = user.email || "";
          closeUserPopup();
        });
        userList.appendChild(row);
      });

      document.getElementById("userPopup").style.display = "flex";
    })
    .catch((error) => {
      console.error("Error fetching users:", error);
      alert("Failed to load users. Please try again.");
    });
}

// Close User Popup
function closeUserPopup() {
  document.getElementById("userPopup").style.display = "none";
}

function clearForm() {
  const basicForm = document.getElementById("basicForm");
  const advancedForm = document.getElementById("advancedForm");

  if (basicForm) {
    const basicInputs = basicForm.querySelectorAll("input, select, textarea");
    basicInputs.forEach((input) => {
      if (input.type === "checkbox" || input.type === "radio") {
        input.checked = false;
      } else {
        input.value = "";
      }
    });
  }

  if (advancedForm) {
    const advancedInputs = advancedForm.querySelectorAll(
      "input, select, textarea"
    );
    advancedInputs.forEach((input) => {
      if (input.type === "checkbox" || input.type === "radio") {
        input.checked = false;
      } else {
        input.value = "";
      }
    });

    // Remove all rows except the mainAdvancedRow
    const advancedRows = advancedForm.querySelectorAll(".mainAdvancedRow");
    advancedRows.forEach((row, index) => {
      if (index > 0) {
        row.remove();
      }
    });
  }
}

function closeMassEditOverlay() {
  const popup = document.getElementById("massEditOverlay");
  popup.style.display = "none";
  // Clear selected lead IDs
  popup.dataset.selectedLeadIds = "[]";
}
