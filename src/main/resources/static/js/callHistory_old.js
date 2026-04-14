let size = 25;
let currentPage = 0;
let maxPage = 0;
let templatesArray = [];
const allFields = [
  { value: "callerName", label: "Caller Name" },
  { value: "startTime", label: "Start Time" },
  { value: "contactName", label: "Contact Name" },
  { value: "contactPhoneNumber", label: "Contact Phone Number" },
  { value: "callType", label: "Call Type" },
  { value: "callDuration", label: "Call Duration" },
  { value: "feedback", label: "Feedback" },
  { value: "notes", label: "Notes" },
  { value: "callerPhoneNo", label: "Caller Phone No" },
  { value: "endTime", label: "End Time" },
  { value: "lead", label: "Lead" },
  { value: "answered", label: "Answered" },
  { value: "unanswered", label: "Unanswered" },
  { value: "size", label: "Size" },
  // { value: "callRecordFile", label: "Recording" },
];
document.addEventListener("DOMContentLoaded", async function () {
  addEventsToBasicFields();
  populateTemplateDropdown();
});

function addEventsToBasicFields() {
  const basicForm = document.getElementById("basicForm");
  if (!basicForm) {
    console.error("Basic form not found in the DOM");
    return;
  }

  const inputs = basicForm.querySelectorAll("input, textarea");
  inputs.forEach((inputElement) => {
    if (inputElement.type !== "number" && inputElement.type !== "date" && inputElement.type !== "dateTime" && inputElement.type !== "select") {
      inputElement.addEventListener("input", debounce((event) => {
        const inputValue = event.target.value;
        if (inputValue.trim() !== "") {
          fetch(`/api/fieldSearch/CallRecordDataEntity/${inputElement.name}/${inputValue}`)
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
              dropdown.style.top = `${inputElement.offsetTop + inputElement.offsetHeight}px`;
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
                if (!dropdown.contains(event.target) && event.target !== inputElement) {
                dropdown.remove();
                }
              });
              // Remove any existing dropdown and append the new one
              const existingDropdown = inputElement.parentNode.querySelector(".search-results-dropdown");
              if (existingDropdown) {
                existingDropdown.remove();
              }
              inputElement.parentNode.appendChild(dropdown);
            })
            .catch((error) => console.error("Error fetching field search:", error));
        }
      }, 3000)); // Adjust debounce delay as needed
    }

    // Debounce function
    function debounce(func, delay) {
      let timeout;
      return function (...args) {
        clearTimeout(timeout);
        timeout = setTimeout(() => func.apply(this, args), delay);
      };
    }
  });
}

function populateTemplateDropdown() {
  const templateDropdown = document.getElementById("templateDropdown");
  if (!templateDropdown) {
    console.error("Template dropdown not found in the DOM");
    return;
  }

  fetch("/api/template/all?pageId=call_history")
    .then((response) => {
      if (!response.ok) {
        throw new Error("Network response was not ok");
      }
      return response.json();
    })
    .then(({ templates }) => {
      templatesArray = templates;
      templateDropdown.innerHTML = ""; // Clear existing options
      const storedTemplate = localStorage.getItem("callHistorySelectedTemplate");
      templates.forEach((template) => {
        const option = document.createElement("option");
        option.value = template.templateId;
        option.textContent = template.name;
        templateDropdown.appendChild(option);
        if (storedTemplate) {
          const parsedTemplate = JSON.parse(storedTemplate);
          if (template.templateId === parsedTemplate.templateId) {
            templateDropdown.value = parsedTemplate.templateId;
            const deleteButton = document.getElementById(
              "deleteTemplateButton"
            );
            if (deleteButton) {
              deleteButton.style.display = "block";
            }
          }
        }
      });
      if (!storedTemplate && templates[0].deleteable) {
        const deleteButton = document.getElementById("deleteTemplateButton");
        if (deleteButton) {
          deleteButton.style.display = "block";
        }
      }
      fetchRecords();
    })
    .catch((error) => {
      console.error("There was a problem fetching templates:", error);
    });
}

function checkRecordings() {
  const templateDropdown = document.getElementById("templateDropdown");
  const selectedTemplateId = templateDropdown ? templateDropdown.value : "";
  const selectedTemplate = templatesArray.find(
    (template) => template.templateId === parseInt(selectedTemplateId)
  );
  return JSON.parse(selectedTemplate?.webFields).find(
    (field) => field.fieldId === "callRecordFile"
  )
    ? true
    : false;
}

function fetchRecords() {
  // Fetch call records from the API

  const recordsPerPage = document.getElementById("recordsPerPage");
  let pageSize = parseInt(recordsPerPage ? recordsPerPage.value : 50);

  const requestBody = {
    criteriaList: [],
    operations: [],
  };
  const fetchRecordings = checkRecordings();
  let url = `/api/call-records/advanced-search?page=${currentPage}&size=${pageSize}`;
  if (fetchRecordings) {
    url += `&fetchRecordings=${fetchRecordings}`;
  }
  fetch(url, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(requestBody),
  })
    .then((response) => response.json())
    .then((data) => populateTable(data, fetchRecordings))
    .catch((error) => console.error("Error in advanced lead search:", error));
}

// Populate the table with data
function populateTable(data, fetchRecordings) {
  const tableBody = document.querySelector("#callHistoryTable tbody");
  if (!tableBody) {
    console.error("Table body not found in the DOM");
    return;
  }

  tableBody.innerHTML = ""; // Clear existing rows
  maxPage = data.totalPages;
  const records = data.content;

  const templateDropdown = document.getElementById("templateDropdown");
  const selectedTemplateId = templateDropdown.value;
  const applicableFields = templatesArray.find(
    (template) => template.templateId === parseInt(selectedTemplateId)
  );

  const fieldsToRender = JSON.parse(applicableFields.webFields); // Change to mobileFields if rendering for mobile app
  const headers =
    `<th>
              <input
                type="checkbox"
                onclick="document.querySelectorAll('.record-checkbox').forEach(cb => cb.checked = this.checked);"
              />
            </th>` +
    fieldsToRender.map((field) => `<th>${field.fieldName}</th>`).join("");

  // Add headers dynamically if needed
  const tableHead = document.querySelector("#callHistoryTable thead");
  if (tableHead) {
    tableHead.innerHTML = `<tr>${headers}</tr>`;
  }

  records.forEach((record) => {
    const row = document.createElement("tr");
    const sanitize = (value) =>
      value === undefined || value === null || value === "" ? "" : value;

    const values =
      `<td><input type="checkbox" class="record-checkbox" data-record-id=${record.id}></td>` +
      fieldsToRender
        .map((field) => {
          if (field.fieldId === "callType") {
            return `<td class="dataValueCell ${
              record[field.fieldId] === "OUTGOING"
                ? "call-type-outgoing"
                : "call-type-incoming"
            }">${sanitize(record[field.fieldId])}</td>`;
          }
          if (field.fieldId === "callRecordFile" && fetchRecordings) {
            const audioFile = record?.callRecordFile?.audioFile;
            if (audioFile) {
              return `<td class="dataValueCell">
                        <audio controls>
                          <source src="data:audio/mpeg;base64,${audioFile}" type="audio/mpeg">
                          Your browser does not support the audio element.
                        </audio>
                      </td>`;
            } else {
              return `<td class="dataValueCell">No Audio File</td>`;
            }
          }
          return `<td class="dataValueCell">${sanitize(
            record[field.fieldId]
          )}</td>`;
        })
        .join("");

    row.innerHTML += values;

    tableBody.appendChild(row);
  });

  updatePagination(data);
}

function updateRecordsPerPage(value) {
  size = parseInt(value);
  currentPage = 0;
  const searchForm = document.getElementById("mainSearchForm");
  if (searchForm.style.display !== "" && searchForm.style.display !== "none") {
    if (document.querySelector(".activeTab").id === "basicBtn") {
      basicRecordSearch();
    } else if (document.querySelector(".activeTab").id === "advancedBtn") {
      advancedRecordSearch();
    }
  } else fetchRecords();
}

function updateCurrentPage(direction) {
  if (direction === "next" && currentPage < maxPage - 1) {
    currentPage++;
  } else if (direction === "prev" && currentPage > 0) {
    currentPage--;
  }
  const searchForm = document.getElementById("mainSearchForm");
  if (searchForm.style.display !== "" && searchForm.style.display !== "none") {
    if (document.querySelector(".activeTab").id === "basicBtn") {
      basicRecordSearch();
    } else if (document.querySelector(".activeTab").id === "advancedBtn") {
      advancedRecordSearch();
    }
  } else fetchRecords();
}

function refreshRecords() {
  const recordsPerPage = document.getElementById("recordsPerPage");
  recordsPerPage.value = 25;
  currentPage = 0;
  const searchForm = document.getElementById("mainSearchForm");
  if (searchForm.style.display !== "" && searchForm.style.display !== "none") {
    if (document.querySelector(".activeTab").id === "basicBtn") {
      basicRecordSearch();
    } else if (document.querySelector(".activeTab").id === "advancedBtn") {
      advancedRecordSearch();
    }
  } else fetchRecords();
}

function updatePagination(data) {
  const totalRecords = data.totalElements;
  const paginationInfo = document.querySelector("#pagination-info");
  const startIndex = data.pageable.pageNumber * data.pageable.pageSize + 1;
  const endIndex = startIndex + data.numberOfElements - 1;
  paginationInfo.innerHTML = `${startIndex} - ${endIndex}/${totalRecords}`;
}

function toggleSearch() {
  const searchForm = document.getElementById("mainSearchForm");
  // Toggle visibility of the search form on button click
  closeTemplateDialog();
  if (searchForm.style.display === "" || searchForm.style.display === "none") {
    searchForm.style.display = "block";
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
  }
}

function searchRecords(event) {
  event.preventDefault();
  const activeForm = document.querySelector(".activeTab").id;
  if (activeForm === "basicBtn") {
    basicRecordSearch(event);
  } else if (activeForm === "advancedBtn") {
    advancedRecordSearch(event);
  }
}

function basicRecordSearch() {
  const basicForm = document.getElementById("basicForm");
  const inputs = basicForm.querySelectorAll("input, select, textarea");
  const queryParams = new URLSearchParams();
  const recordsPerPage = document.getElementById("recordsPerPage");
  let pageSize = parseInt(recordsPerPage ? recordsPerPage.value : 50);

  inputs.forEach((input) => {
    if (input.name && input.value.trim() !== "") {
      queryParams.append(input.name, input.value.trim());
    }
  });
  const fetchRecordings = checkRecordings();
  let url = `/api/call-records/basic-search?${queryParams.toString()}&page=${currentPage}&size=${pageSize}`;
  if (fetchRecordings) {
    url += `&fetchRecordings=${fetchRecordings}`;
  }
  fetch(url)
    .then((response) => response.json())
    .then((data) => populateTable(data, fetchRecordings))
    .catch((error) => console.error("Error in basic lead search:", error));
}

function advancedRecordSearch() {
  const advancedForm = document.getElementById("advancedForm");
  const rows = advancedForm.querySelectorAll(".mainAdvancedRow");
  const searchCriteria = [];
  const conjunctions = [];

  rows.forEach((row, index) => {
    const key = row.querySelector(".fieldType").value;
    const operation = row.querySelector(".conditionSelect").value;
    const value = row.querySelector(".valueInput").value;

    if (key && operation && value) {
      searchCriteria.push({ key, operation, value });
    }

    if (index > 0) {
      const conjunction = row.querySelector(".logic-operator-dropdown").value;
      if (conjunction) {
        conjunctions.push(conjunction);
      }
    }
  });

  const recordsPerPage = document.getElementById("recordsPerPage");
  let pageSize = parseInt(recordsPerPage ? recordsPerPage.value : 50);

  const requestBody = {
    criteriaList: searchCriteria,
    operations: conjunctions,
  };
  const fetchRecordings = checkRecordings();
  let url = `/api/call-records/advanced-search?page=${currentPage}&size=${pageSize}`;
  if (fetchRecordings) {
    url += `&fetchRecordings=${fetchRecordings}`;
  }
  fetch(url, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(requestBody),
  })
    .then((response) => response.json())
    .then((data) => populateTable(data, fetchRecordings))
    .catch((error) => console.error("Error in advanced lead search:", error));
}

function clearForm() {
  const basicForm = document.getElementById("basicForm");
  basicForm.reset(); // Reset all form fields to their default values
}

function cancelSearch() {
  const searchForm = document.getElementById("mainSearchForm");
  searchForm.style.display = "none"; // Hide the search form
  const inputs = document.querySelectorAll(
    "#basicForm input, #basicForm select, #basicForm textarea, #advancedForm input, #advancedForm select, #advancedForm textarea"
  );
  inputs.forEach((input) => {
    input.value = "";
  });
  fetchRecords(); // Reload the leads table with all data
}

function showExportDialog() {
  const exportDialog = document.getElementById("exportDialog");
  if (exportDialog) {
    exportDialog.style.display = "block";
  } else {
    console.error("Export dialog not found in the DOM");
  }
}

function closeExportDialog() {
  const exportDialog = document.getElementById("exportDialog");
  if (exportDialog) {
    exportDialog.style.display = "none";
  } else {
    console.error("Export dialog not found in the DOM");
  }
}

function addRow() {
  const mainAdvancedRow = document.getElementById("mainAdvancedRow");
  if (mainAdvancedRow) {
    const newRow = mainAdvancedRow.cloneNode(true);
    newRow.id = ""; // Clear the ID to avoid duplicates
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

function clearForm() {
  const basicForm = document.getElementById("basicForm");
  basicForm.reset(); // Reset all form fields to their default values
  const advancedForm = document.getElementById("advancedForm");
  advancedForm.reset();
  const mainAdvancedRow = document.getElementById("mainAdvancedRow");
  const rows = mainAdvancedRow.parentNode.querySelectorAll(".mainAdvancedRow");
  rows.forEach((row, index) => {
    if (index > 0) {
      row.remove();
    }
  });
  const fewerButton = document.querySelector("#fewerButton");
  if (fewerButton) {
    fewerButton.style.display = "none";
  }
}

function downloadRecordings() {
  const checkboxes = document.querySelectorAll(".record-checkbox:checked");
  if (checkboxes.length === 0) {
    alert("Please select at least one recording to download.");
    return;
  }

  const selectedIds = Array.from(checkboxes).map(
    (checkbox) => checkbox.dataset.recordId
  );
  const url = `/api/call-records/download-recordings?ids=${selectedIds.join(
    ","
  )}`;

  fetch(url)
    .then((response) => {
      if (!response.ok) {
        throw new Error("Network response was not ok");
      }
      return response.blob();
    })
    .then((blob) => {
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = url;
      a.download = "recordings.zip"; // You can set the filename here
      document.body.appendChild(a);
      a.click();
      a.remove();
    })
    .catch((error) => {
      console.error("There was a problem with the fetch operation:", error);
    });
}

function closeSearch() {
  const searchForm = document.getElementById("mainSearchForm");
  searchForm.style.display = "none"; // Hide the search form
}

function addTemplate() {
  const addTemplateDiv = document.getElementById("addTemplateDiv");
  if (addTemplateDiv) {
    closeSearch();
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
                    <td style="padding: 5px;"><input type="checkbox" value="${field.value}" /></td>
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
    const templateDropdown = document.getElementById("templateDropdown");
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
    userId: "Admin_User",
    privateTemplate: isPrivate,
    pageId: "call_history",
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

function editTemplate() {
  const addTemplateDiv = document.getElementById("addTemplateDiv");
  if (addTemplateDiv) {
    addTemplateDiv.style.display = "block";
    closeSearch();
    const templateDropdown = document.getElementById("templateDropdown");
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
  } else {
    console.error("Add Template Div not found in the DOM");
  }
}

function copyTemplate() {
  const addTemplateDiv = document.getElementById("addTemplateDiv");
  if (addTemplateDiv) {
    addTemplateDiv.style.display = "block";
    closeSearch();
    const templateDropdown = document.getElementById("templateDropdown");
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
          const templateVisibility = addTemplateDiv.querySelector(
            "#templateVisibility"
          );
          if (templateVisibility) {
            templateVisibility.checked = response.privateTemplate;
          }
          const selectedWebFields = JSON.parse(response.webFields);
          const selectedMobileFields = JSON.parse(response.mobileFields);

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
  const templateDropdown = document.getElementById("templateDropdown");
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

function changeTemplate() {
  fetchRecords();
  const templateDropdown = document.getElementById("templateDropdown");
  const selectedTemplateId = templateDropdown.value;
  const selectedTemplate = templatesArray.find(
    (template) => template.templateId === parseInt(selectedTemplateId)
  );
  localStorage.setItem("callHistorySelectedTemplate", JSON.stringify(selectedTemplate));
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

  const table = document.querySelector("#callHistoryTable");
  if (!table) {
    console.error("Table not found in the DOM");
    return;
  }

  const fromInput = document.getElementById("exportFrom");
  const toInput = document.getElementById("exportTo");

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
      table.querySelectorAll("tbody tr input.record-checkbox:checked")
    ).map((checkbox) => checkbox.closest("tr"));
    if (rowsToExport.length === 0) {
      alert("Please select at least one record to export.");
      return;
    }
  } else if (radioButton.value === "allColumns") {
    return exportAllColumnsData(from, to);
  } else if (radioButton.value === "searchRecords") {
    const activeTab = document.querySelector(".activeTab");
    if (activeTab) {
      const formId = activeTab.id === "basicBtn" ? "basicForm" : "advancedForm";
      const form = document.getElementById(formId);
      const inputs = form.querySelectorAll("input, select, textarea");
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
    const email = await getCurrentUsername(); // Should return logged-in user's email
    const screen = "Call History";
    const details = `Exported ${rowsToExport.length} records using ${exportType}`;
    const activity = "EXPORT";
    const isMobile = /android|iphone|ipad|ipod|windows phone/i.test(navigator.userAgent);
    const device = isMobile ? "Mobile" : "Web";
    const res = await fetch("https://api.ipify.org?format=json");
    const ipData = await res.json();

    const auditLog = {
      user: email,
      activity: activity,
      details: details,
      device: device,
      location: ipData.ip,
      screen: screen
    };

    await fetch("/api/audit-log", {
      method: "POST",
      headers: {
        "Content-Type": "application/json"
      },
      body: JSON.stringify(auditLog)
    });
  } catch (err) {
    console.error("Audit log failed:", err);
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
  const recordsPerPage = document.getElementById("recordsPerPage");
  const pageSize = parseInt(recordsPerPage ? recordsPerPage.value : 50);
  const currentPage = 0; // Start from the first page
  const queryParams = new URLSearchParams({
    size: pageSize,
    page: currentPage,
  });

  fetch(
    `/api/call-records/paged?${queryParams.toString()}`
  )
    .then((response) => {
      if (!response.ok) {
        throw new Error("Network response was not ok");
      }
      return response.json();
    })
    .then((data) => {
      rowsToExport = data.content;

      if (rowsToExport.length === 0) {
        alert("No data available to export.");
        return;
      }

      if (from && to && (from < 0 || to > rowsToExport.length || from >= to)) {
        alert(
          "Invalid range specified. Please check the 'from' and 'to' values."
        );
        return;
      }

      if (from && to) rowsToExport = rowsToExport.slice(from, to);

      const keys = Object.keys(rowsToExport[0]);
      const headers = Array.from(keys)
        .map((key) => {
          const field = allFields.find((field) => field.value === key);
          return field ? field.label : key;
        })
        .filter(
          (header) => header !== "" && header !== "Recording" && header !== "id"
        ); // Exclude checkbox and Recording column

      const csvContent = [
        headers.join(","), // Add headers
        ...rowsToExport.map((row) => {
          const cells = Array.from(Object.values(row)).filter((_, index) => {
            const key = keys[index];
            return key !== "callRecordFile" && key !== "id";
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
    })
    .catch((error) => {
      console.error("Error fetching all data for export:", error);
    });
}

function hideExportRange() {
  const exportRange = document.getElementById("exportRange");
  if (exportRange) {
    exportRange.style.display = "none";
  } else {
    console.error("Export range element not found in the DOM");
  }
}

function showExportRange() {
  const exportRange = document.getElementById("exportRange");
  if (exportRange) {
    exportRange.style.display = "flex";
  } else {
    console.error("Export range element not found in the DOM");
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

function toggleAllCheckboxes(checkBox, tableId) {
  const table = document.getElementById(tableId);
  if (!table) {
    console.error("Table not found in the DOM");
    return;
  }
  const checkboxes = table.querySelectorAll("input[type='checkbox']");
  checkboxes.forEach((checkbox) => {
    checkbox.checked = checkBox.checked;
  });
}
