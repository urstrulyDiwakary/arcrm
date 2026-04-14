let size = 25;
let currentPage = 1;
let maxPage = 0;
let templatesArray = [];
let usersPerPage = 25; // Adjust as needed
let allUsers = []; // To store all fetched users
let originalUsersContent = ""; // ✅ Store the original content of usersContent
let totalPages = 0; // To keep track of total pages
const allFields = [
  {
    value: "email",
    label: "Email",
    name: "email",
    type: "email",
    searchId: "email",
    searchMode: "all",
  },
  {
    value: "username",
    label: "UserName",
    name: "username",
    type: "text",
    searchId: "username",
    searchMode: "all",
  },
  {
    value: "profile",
    label: "Profile",
    name: "profile",
    type: "select",
    options: "ADMIN | EMPLOYEE | MANAGER",
    searchId: "profile",
    searchMode: "all",
  },
  {
    value: "mobile",
    label: "Mobile",
    name: "mobile",
    type: "text",
    searchId: "mobile",
    searchMode: "all",
  },
  {
    value: "userStatus",
    label: "User Status",
    name: "userStatus",
    type: "select",
    options: "Active | Inactive",
    searchId: "userStatus",
    searchMode: "all",
  },
  {
    value: "reportingTo",
    label: "Reporting To",
    name: "reportingTo",
    type: "text",
    searchId: "reportingTo",
    searchMode: "all",
  },
  {
    value: "loginAllowed",
    label: "Login Allowed",
    name: "loginAllowed",
    type: "select",
    options: "All | Web | Mobile",
    searchId: "loginAllowed",
    searchMode: "all",
  },
  {
    value: "gender",
    label: "Gender",
    name: "gender",
    type: "select",
    options: "Female | Male",
    searchId: "gender",
    searchMode: "all",
  }
];

const dateFields = [];
const dateTimeFields = [];

// Add these helper functions
function showLoading() {
  document.getElementById("loadingContainer").style.display = "flex";
}

function hideLoading() {
  document.getElementById("loadingContainer").style.display = "none";
}

document.addEventListener("DOMContentLoaded", async function () {
  populateTemplateDropdown();
  populateBasicFormFields();
  populateAdvancedFormFields();
});

// Debounce function
function debounce(func, delay) {
  let timeout;
  return function (...args) {
    clearTimeout(timeout);
    timeout = setTimeout(() => func.apply(this, args), delay);
  };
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
      case "date":
        inputElement = document.createElement("input");
        inputElement.type = field.type;
        break;

      case "textarea":
        inputElement = document.createElement("textarea");
        break;

      case "select":
        inputElement = document.createElement("select");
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
        field.type !== "checkbox"
      ) {
        inputElement.addEventListener(
          "input",
          debounce((event) => {
            const inputValue = event.target.value;
            if (inputValue.trim() !== "") {
              fetch(`/api/fieldSearch/User/${field.searchId}/${inputValue}`)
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
              `/api/fieldSearch/User/${fieldTypeDropdown.value}/${inputValue}`
            )
              .then((response) => response.json())
              .then((data) => {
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
// // ✅ Save the original content of usersContent when the page loads
// window.onload = function () {
//   originalUsersContent = document.getElementById("usersContent").innerHTML;
//   fetchUsers();
// };

// ✅ Function to fetch users from the backend
function fetchUsers(searchCriteriaList) {
  const recordsPerPage = usersPerPage || 25; // Default to 25 if not set
  showLoading();
  fetch(
    `/api/fieldSearch/advancedSearch/User?size=${recordsPerPage}&page=${currentPage}&sortBy=profile&sortDirection=asc`,
    {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(
        searchCriteriaList || { criteriaList: [], operations: [] }
      ),
    }
  )
    .then((response) => {
      if (!response.ok) {
        throw new Error("Network response was not ok");
      }
      return response.json();
    })
    .then((result) => {
      allUsers = result.data; // Store the fetched users
      updatePagination(result);
      displayUsers(JSON.parse(JSON.stringify(allUsers))); // Display the users for the current page
      originalUsersContent = document.getElementById("usersContent").innerHTML;
      hideLoading();
    })
    .catch((error) => {
      console.error("Error fetching users:", error);
      hideLoading();
      alert("Failed to load users. Please try again.");
    });
}

// ✅ Function to display users in the table based on the current page
function displayUsers(users) {
  const tbody = document.getElementById("userTableBody");
  //             if (!tbody) {
  //                 loadPage('users');
  //                 return;
  //             }
  tbody.innerHTML = ""; // Clear existing rows

  // Update pagination info

  const selectedTemplateId = document.getElementById("templateDropdown").value;
  const selectedTemplate = templatesArray.find(
    (template) => template.templateId === parseInt(selectedTemplateId)
  );

  if (selectedTemplate) {
    const selectedWebFields = JSON.parse(selectedTemplate.webFields);

    // Clear existing table headers and rows
    const tableHeader = document.getElementById("userTableHeader");
    tableHeader.innerHTML = "";
    tbody.innerHTML = "";

    // Add headers based on the selected template
    const headerRow = document.createElement("tr");
    selectedWebFields.forEach((field) => {
      const th = document.createElement("th");
      th.textContent = field.fieldName;
      headerRow.appendChild(th);
    });
    tableHeader.appendChild(headerRow);

    // Add rows based on the selected template
    users.forEach((user) => {
      const row = document.createElement("tr");

      row.addEventListener("click", function () {
        selectUser(user);
      });

      selectedWebFields.forEach((field) => {
        const td = document.createElement("td");
        td.textContent = user[field.fieldId] || "";
        row.appendChild(td);
      });

      tbody.appendChild(row);
    });
  } else {
    console.error("No template selected or template not found.");
  }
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
    basicForm.classList.add("visibleForm");
    basicBtn.classList.add("activeTab");
    advancedForm.classList.remove("visibleForm");
    advancedBtn.classList.remove("activeTab");
  } else if (formName === "advanced") {
    basicForm.classList.remove("visibleForm");
    basicBtn.classList.remove("activeTab");
    advancedForm.classList.add("visibleForm");
    advancedBtn.classList.add("activeTab");
  }
}

function refreshUsers() {
  document.getElementById("usersPerPage").value = 25;
  usersPerPage = 25;
  currentPage = 1; // Reset to the first page
  const storedTemplate = localStorage.getItem("usersSelectedTemplate");
  fetchUsers(JSON.parse(JSON.parse(storedTemplate)?.searchCriteriaList));
}
function updatePagination(result) {
  const totalUsers = result.totalRecords;
  totalPages = result.totalPages;
  currentPage = result.currentPage;
  const paginationInfo = document.querySelector("#pagination-info");
  const startIndex = (currentPage - 1) * usersPerPage + 1;
  const endIndex = Math.min(startIndex + usersPerPage - 1, totalUsers);
  paginationInfo.innerHTML = `${startIndex} - ${endIndex}/${totalUsers}`;
  // return data.slice(startIndex - 1, endIndex + 1);
}

// ✅ Pagination functions
function previousPage() {
  if (currentPage > 1) {
    currentPage--;
const storedTemplate = localStorage.getItem("usersSelectedTemplate");
  fetchUsers(JSON.parse(JSON.parse(storedTemplate)?.searchCriteriaList));
  }
}

function nextPage() {
  if (currentPage < totalPages) {
    currentPage++;
const storedTemplate = localStorage.getItem("usersSelectedTemplate");
  fetchUsers(JSON.parse(JSON.parse(storedTemplate)?.searchCriteriaList));
  }
}

function updateUsersPerPage(value) {
  usersPerPage = parseInt(value);
  currentPage = 1; // Reset to the first page
const storedTemplate = localStorage.getItem("usersSelectedTemplate");
  fetchUsers(JSON.parse(JSON.parse(storedTemplate)?.searchCriteriaList));
}

handleDateFieldChange = function (selectElem) {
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
        selectElem.value === "leadOwner"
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
};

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

function loadPage(page) {
  const userTab = document.querySelector(".tabs div:first-child");
  const orgTab = document.querySelector(".tabs div:last-child");

  if (page === "users") {
    //                 userTab.classList.add('active');
    //                 orgTab.classList.remove('active');
    //                 document.getElementById('usersContent').style.display = 'block';
    //                 document.getElementById('contentFrame').style.display = 'none';
    //                 fetchUsers(); // ✅ Fetch users when the "Users" tab is clicked

    userTab.classList.add("active");
    orgTab.classList.remove("active");
    const usersContent = document.getElementById("usersContent");
    usersContent.style.display = "block";
    usersContent.innerHTML = originalUsersContent; // Restore the original content
    document.getElementById("accountContentFrame").style.display = "none";
    fetchUsers();
  } else {
    userTab.classList.remove("active");
    orgTab.classList.add("active");
    document.getElementById("usersContent").style.display = "none";
    document.getElementById("accountContentFrame").src = page;
    document.getElementById("accountContentFrame").style.display = "block";
  }
}

function selectUser(user) {
  localStorage.setItem("selectedUser", JSON.stringify(user));
  loadAddUserPage();
}

// ✅ New function to load adduser.html
function loadAddUserPage() {
  document.getElementById("usersContent").style.display = "none";
  document.getElementById("accountContentFrame").src = "adduser.html";
  document.getElementById("accountContentFrame").style.display = "block";
  // fetch("/adduser.html")
  //     .then((response) => {
  //         if (!response.ok) {
  //             throw new Error("Failed to load adduser.html");
  //         }
  //         return response.text();
  //     })
  //     .then((html) => {
  //         const usersContent = document.getElementById("usersContent");
  //         usersContent.innerHTML = html; // Replace content with addusers.html
  //         // document.getElementById("userTable").style.display = "none"; // Hide table
  //         // document.getElementById("pagination").style.display = "none"; // Hide pagination

  //         // // Dynamically load the adduser.js script
  //         const script = document.createElement("script");
  //         script.src = "/adduser.js";
  //         script.onload = () => console.log("adduser.js loaded successfully");
  //         script.onerror = () => console.error("Failed to load adduser.js");
  //         document.body.appendChild(script);
  //     })
  //     .catch((error) => {
  //         console.error("Error loading adduser.html:", error);
  //         alert("Failed to load the add user page. Please try again.");
  //     });
}

function openUserPopup() {
  document.getElementById("userPopup").style.display = "flex";
}

function closeUserPopup() {
  document.getElementById("userPopup").style.display = "none";
}

// Listen for messages from users.html
window.addEventListener(
  "message",
  function (event) {
    if (event.data.selectedUser) {
      document.getElementById("reportingToInput").value =
        event.data.selectedUser;
      closeUserPopup(); // Close popup after selection
    }
  },
  false
);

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
  fetchUsers(); // Reload the leads table with all data
}

function populateTemplateDropdown() {
  const templateDropdown = document.getElementById("templateDropdown");
  if (!templateDropdown) {
    console.error("Template dropdown not found in the DOM");
    return;
  }

  fetch("/api/template/all?pageId=users")
    .then((response) => {
      if (!response.ok) {
        throw new Error("Network response was not ok");
      }
      return response.json();
    })
    .then(({ templates }) => {
      templatesArray = templates;
      templateDropdown.innerHTML = ""; // Clear existing options
      const storedTemplate = localStorage.getItem("usersSelectedTemplate");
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
        } else {
          changeTemplate();
        }
      });
      if (!storedTemplate && templates[0].deleteable) {
        const deleteButton = document.getElementById("deleteTemplateButton");
        if (deleteButton) {
          deleteButton.style.display = "block";
        }
      }
      fetchUsers(JSON.parse(JSON.parse(storedTemplate)?.searchCriteriaList));
    })
    .catch((error) => {
      console.error("There was a problem fetching templates:", error);
    });
}

function closeSearch() {
  const searchForm = document.getElementById("mainSearchForm");
  searchForm.style.display = "none"; // Hide the search form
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


function populateAdvancedFormRows(searchCriteriaList, disabled) {
  const mainAdvancedRow = document.getElementById("mainAdvancedRow");
  const parentNode = mainAdvancedRow.parentNode;
  document.querySelectorAll("#mainAdvancedRow").forEach((row)=>row.remove());
  
  searchCriteriaList.criteriaList.forEach((criteria, index) => {
    const newRow = mainAdvancedRow.cloneNode(true);
    newRow.id = ""; // Avoid duplicate IDs

    // Find field details for display

    // Configure and disable field type selector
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
          return; // Skip rendering if the field is not visible
        }
        const option = document.createElement("option");
        option.value = field.searchId;
        option.textContent = field.label;
        fieldTypeSelect.appendChild(option);
      });
    }
    fieldTypeSelect.value = criteria.key;

    // Configure and disable condition and value inputs
    const conditionSelect = newRow.querySelector(".conditionSelect");
    const valueInput = newRow.querySelector(".valueInput");

    if (
      dateFields.includes(criteria.key) ||
      dateTimeFields.includes(criteria.key)
    ) {
      let displayValue = "";
      let conditionValue = criteria.value;

      if (criteria.value && criteria.value.startsWith("{")) {
        try {
          const dateRange = JSON.parse(criteria.value);
          const startDate = dateRange.startDate.split("T")[0];
          const endDate = dateRange.endDate.split("T")[0];
          displayValue = `${startDate} to ${endDate}`;
          conditionValue = "Custom";
        } catch (e) {
          // Not a JSON, treat as a preset.
        }
      }

      conditionSelect.innerHTML = `<option value="${conditionValue}">${conditionValue}</option>`;

      if (displayValue) {
        valueInput.value = displayValue;
        valueInput.style.display = "block";
      } else {
        valueInput.style.display = "none";
      }
    } else {
      conditionSelect.value = criteria.operation;
      valueInput.value = criteria.value;
      if (
        criteria.operation === "isEmpty" ||
        criteria.operation === "isNotEmpty" ||
        criteria.operation === "isCurrentUser" ||
        criteria.operation === "isNotCurrentUser"
      ) {
        valueInput.style.display = "none";
      } else {
        valueInput.style.display = "block";
      }
    }
    valueInput.disabled = disabled;
    conditionSelect.disabled = disabled;
    fieldTypeSelect.disabled = disabled;
    // Configure and disable logic operator
    const hiddenOp = newRow.querySelector(".logic-operator-dropdown-hidden");
    if (index>0 && hiddenOp) hiddenOp.remove();

    if (index > 0) {
      const logicOperatorDropdown = document.createElement("select");
      logicOperatorDropdown.classList.add("logic-operator-dropdown");
      const op = searchCriteriaList.operations[index - 1] || "AND";
      logicOperatorDropdown.innerHTML = `<option value="${op}">${op}</option>`;
      logicOperatorDropdown.disabled = disabled;
      newRow.insertBefore(logicOperatorDropdown, newRow.firstChild);
      const fewerButton = document.querySelector("#fewerButton");
      if (fewerButton) {
        fewerButton.style.display = "block";
      }
    }
    newRow.id = "mainAdvancedRow";
    newRow.style = "margin-bottom: 10px";
    parentNode.appendChild(newRow)
  });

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

function addTemplate() {
  const addTemplateDiv = document.getElementById("addTemplateDiv");
  if (addTemplateDiv) {
    showAdvancedSearch();
    // closeSearch();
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
    searchCriteriaList: JSON.stringify(getAdvancedSearchFormRows()),
    pageId: "users",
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
          const searchCriteriaList = JSON.parse(response.searchCriteriaList);
          showAdvancedSearch(searchCriteriaList);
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
  const templateDropdown = document.getElementById("templateDropdown");
  const selectedTemplateId = templateDropdown.value;
  const selectedTemplate = templatesArray.find(
    (template) => template.templateId === parseInt(selectedTemplateId)
  );
  localStorage.setItem("usersSelectedTemplate", JSON.stringify(selectedTemplate));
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
  fetchUsers(JSON.parse(selectedTemplate.searchCriteriaList)); // Reload the users table with the selected template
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

function searchUsers(event) {
  event.preventDefault();
  const isBasicSearchActive = document
    .getElementById("basicForm")
    .classList.contains("visibleForm");
  currentPage = 1; 
  if (isBasicSearchActive) {
    // Perform basic search
    basicSearch();
  } else {
    // Perform advanced search
     advancedSearch();
  }
}

  function basicSearch() {
    const inputs = document.querySelectorAll("#basicForm input, #basicForm select, #basicForm textarea");
    const searchCriteriaList = { criteriaList: [], operations: [] };

    Array.from(inputs).forEach((input, index) => {
      const fieldName = input.name;
      const fieldValue = input.type === "checkbox" ? input.checked : input.value.trim();
      if(!fieldValue) return; // Skip empty fields
      searchCriteriaList.criteriaList.push({
        key: fieldName,
        value: fieldValue,
        operation: "equals",
      });
      if (index > 0) {
        searchCriteriaList.operations.push("AND");
      }
    });
    fetchUsers(searchCriteriaList);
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
      if(dateCondition === "Custom") {
      value = JSON.stringify({
        startDate: row.querySelector('#customDateInputs').querySelector(`#${key}startDate`).value+(dateFields.includes(key)?"T00:00":""),
        endDate: row.querySelector('#customDateInputs').querySelector(`#${key}endDate`).value+(dateFields.includes(key)?"T23:59":""),
      });
    }
      else {
        value = dateCondition
      }
      operation = dateFields.includes(key)?"date":"dateTime";
    }

    if (key && operation && value) {
      searchCriteria.push({ key, operation, value });
    } else if ((operation==="isEmpty" || operation==="isNotEmpty" 
      || operation === "isCurrentUser" || operation === "isNotCurrentUser") && key && operation) {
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

  function advancedSearch() {
  const searchCriteriaList = getAdvancedSearchFormRows();
  if (searchCriteriaList.criteriaList.length === 0) {
    alert("Please enter at least one search criteria.");
    return;
   }
  fetchUsers(searchCriteriaList);
}

