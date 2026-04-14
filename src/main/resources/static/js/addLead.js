// Fetch the form data from the API and render the form dynamically
let currentUser = "";
let currentUserEmail = "";
document.addEventListener("DOMContentLoaded", function () {
  fetch("/api/getCurrentUser")
    .then((response) => {
      if (!response.ok) {
        throw new Error("Failed to fetch current user data");
      }
      return response.json();
    })
    .then((user) => {
      currentUser = user.username || "";
      currentUserEmail = user.email || "";

      fetch("/api/forms/leads")
        .then((response) => {
          if (!response.ok) {
            throw new Error("Failed to fetch form data");
          }
          return response.json();
        })
        .then((data) => {
          renderForm(data);
        })
        .catch((error) => {
          console.error("Error:", error);
        });
    })
    .catch((error) => {
      console.error("Error fetching current user:", error);
    });
});

function renderForm(formData) {
  const formContainer = document.getElementById("addLeadForm"); // Ensure this matches the container in addLead.html
  formContainer.innerHTML = ""; // Clear any existing content
  formData.groups.forEach((group) => {
    const groupDiv = document.createElement("div");
    groupDiv.className = "form-section";
    groupDiv.id = `${group.name}Group`;

    const groupTitle = document.createElement("h3");
    groupTitle.textContent = group.label;
    groupTitle.dataset.groupName = group.name;
    groupDiv.appendChild(groupTitle);

    const groupForm = document.createElement("div");
    groupDiv.appendChild(groupForm);
    // Apply layout based on the group's layout field
    switch (group.layout) {
      case "1_Column":
        groupForm.style.display = "block";
        break;
      case "2_Columns":
        groupForm.style.display = "grid";
        groupForm.style.gridTemplateColumns = "1fr 1fr";
        groupForm.style.gap = "16px";
        break;
      case "3_Columns":
        groupForm.style.display = "grid";
        groupForm.style.gridTemplateColumns = "1fr 1fr 1fr";
        groupForm.style.gap = "16px";
        break;
      default:
        console.warn(`Unsupported layout type: ${group.layout}`);
        groupForm.style.display = "block";
    }
    group.fields.forEach((field) => {
      if (field.visible === false) {
        return; // Skip rendering if the field is not visible
      }
      const fieldElement = createFieldElement(field);
      if (fieldElement) {
        groupForm.appendChild(fieldElement);
      }
    });

    if (group.name === "wonInfo" || group.name === "lostInfo") {
      groupDiv.style.display = "none";
    }

    formContainer.appendChild(groupDiv);
  });
}

function createFieldElement(field) {
  const fieldWrapper = document.createElement("div");
  fieldWrapper.className = "form-row";

  const formGroup = document.createElement("div");
  formGroup.className = "form-group";

  if (field.name === "assignedManager") {
    fieldWrapper.id = "assignedManagerFormRow";
    fieldWrapper.style.display = "none";
  }
  fieldWrapper.appendChild(formGroup);
  const label = document.createElement("label");
  label.textContent = field.label + (field.required ? " *" : "");

  label.setAttribute("for", field.name);

  formGroup.appendChild(label);

  let inputElement;

  switch (field.type) {
    case "text":
    case "email":
    case "number":
    case "phone":
      inputElement = document.createElement("input");
      inputElement.type = field.type;
      inputElement.value =
        currentUserEmail && field.name === "leadOwnerEmail"
          ? currentUserEmail
          : "";
      break;
    case "textarea":
      inputElement = document.createElement("textarea");
      break;
    case "select":
      inputElement = document.createElement("select");
      if (field.name === "leadStage") {
        inputElement.onchange = function () {
          if (this.value === "SITE VISIT" || this.value === "SITE VISIT COMPLETED") {
            document.getElementById("assignedManagerFormRow").style.display =
              "block";
            document.getElementById("assignedManager").required = true;
            document
              .getElementById("assignedManagerFormRow")
              .querySelector("label").textContent = "Assigned Manager *";
          } else {
            document.getElementById("assignedManagerFormRow").style.display =
              "none";
            document.getElementById("assignedManager").required = false;
          }

          const wonInfoGroup = document.getElementById("wonInfoGroup");
          const lostInfoGroup = document.getElementById("lostInfoGroup");

          const setGroupEnabled = (group, enabled) => {
            if (group) {
              group.style.display = enabled ? "block" : "none";
              const fields = group.querySelectorAll("input, select, textarea");
              fields.forEach((field) => {
                field.disabled = !enabled;
              });
            }
          };

          if (this.value === "DEAL CLOSED") {
            setGroupEnabled(wonInfoGroup, true);
            setGroupEnabled(lostInfoGroup, false);
          } else if (this.value === "CANCEL DEAL") {
            setGroupEnabled(wonInfoGroup, false);
            setGroupEnabled(lostInfoGroup, true);
          } else {
            setGroupEnabled(wonInfoGroup, false);
            setGroupEnabled(lostInfoGroup, false);
          }
        };
      }
      field.options.split(" | ").forEach((option) => {
        const optionElement = document.createElement("option");
        optionElement.value = option;
        optionElement.textContent = option;
        inputElement.appendChild(optionElement);
      });
      break;
    case "checkbox":
      inputElement = document.createElement("input");
      inputElement.type = "checkbox";
      break;
    case "radio":
      inputElement = document.createElement("input");
      inputElement.type = "radio";
      break;
    case "date":
      inputElement = document.createElement("input");
      inputElement.type = "date";
      break;
    case "dateTime":
      inputElement = document.createElement("input");
      inputElement.type = "datetime-local";
      break;
    case "user":
      inputElement = document.createElement("div");
      inputElement.style.display = "flex";
      inputElement.style.alignItems = "center";

      const inputElementChild = document.createElement("input");
      inputElementChild.type = "text";
      inputElementChild.id = field.name;
      inputElementChild.name = field.name;
      inputElementChild.required = field.required || false;
      inputElementChild.readOnly = true;
      inputElementChild.placeholder = field.placeholder || "choose lead owner";
      inputElementChild.value = field.name === "leadOwner" ? currentUser : "";
      const iconElement = document.createElement("i");
      iconElement.style.paddingLeft = "15px";
      iconElement.className = "fas fa-user lead-owner-icon";
      iconElement.onclick = function () {
        openUserPopup(field.name);
      };
      iconElement.id = "editUserPopUp";

      inputElement.appendChild(inputElementChild);
      inputElement.appendChild(iconElement);
      break;
    default:
      console.warn(`Unsupported field type: ${field.type}`);
      return null;
  }

  if (field.type !== "user") {
    inputElement.id = field.name;
    inputElement.name = field.name;
  }
  if (field.editable === false) {
    inputElement.disabled = true;
  }
  if (field.jsonKey) {
    inputElement.dataset.jsonKey = field.jsonKey;
  }
  if (field.required) {
    inputElement.required = true;
  }
  formGroup.appendChild(inputElement);

  return fieldWrapper;
}

function saveLead() {
  const form = document.getElementById("addLeadForm");
  const requiredFields = form.querySelectorAll("[required]");
  let isValid = true;

  requiredFields.forEach((field) => {
    if (!field.value.trim()) {
      isValid = false;
      field.classList.add("error"); // Add an error class for styling
    } else {
      field.classList.remove("error"); // Remove error class if valid
    }
  });

  if (!isValid) {
    alert("Please fill in all required fields.");
    return; // Stop form submission
  }

  const formData = new FormData(form);
  const groups = {};

  formData.forEach((value, key) => {
    const fieldElement = document.querySelector(`[name="${key}"]`);
    if (fieldElement) {
      const groupName = fieldElement
        .closest(".form-section")
        .querySelector("h3").dataset.groupName;
      let extnArrKey = groupName + "ExtnAttr";
      if (groupName === "leadInfo" && fieldElement.dataset.jsonKey!='true') {
        groups[key] = value;
        return;
      }

      if (
        groupName !== "sourceInfo" &&
        groupName !== "wonInfo"
      ) {
        if (groups["leadInfoExtnAttr"]) groups["leadInfoExtnAttr"][key] = value;
        else {
          groups["leadInfoExtnAttr"] = {};
          groups["leadInfoExtnAttr"][key] = value;
        }
        return;
      }
      if (!groups[groupName]) {
        groups[groupName] = {};
        groups[groupName][extnArrKey] = {};
      }

      if (fieldElement.dataset.jsonKey === 'true') {
        groups[groupName][extnArrKey][key] = value;
      } else {
        groups[groupName][key] = value;
      }
    }
  });

  const jsonData = groups;

  fetch("/api/add", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(jsonData),
  })
    .then((response) => response.json())
    .then((data) => {
      cancelForm();
      alert("Lead saved successfully!");
    })
    .catch((error) => {
      console.error("Error:", error);
      alert("Failed to save lead.");
    });
}

window.addEventListener(
  "message",
  function (event) {
    if (event.data.selectedUser) {
      document.getElementById(event.data.fieldId).value =
        event.data.selectedUser;
      if (event.data.fieldId === "leadOwner") {
        document.getElementById("leadOwnerEmail").value =
          event.data.selectedemail;
      }
      closeUserPopup(); // Close popup after selection
    }
  },
  false
);

function openUserPopup(fieldId) {
  const userIframe = document.getElementById("userIframe");
  if (userIframe) {
    userIframe.contentWindow.postMessage({ fieldId: fieldId }, "*");
  }
  document.getElementById("userPopup").style.display = "flex";
  // console.log("Opening user selection popup");
  // fetch("/api/getUsers")
  //   .then(response => response.json())
  //   .then(users => {
  //     const userList = document.getElementById("userList");
  //     userList.innerHTML = "";

  //     users.forEach(user => {
  //       const row = document.createElement("tr");
  //       row.innerHTML = `
  //                   <td>${user.username || 'N/A'}</td>
  //                   <td>${user.email || 'N/A'}</td>
  //                   <td>${user.mobile || 'N/A'}</td>
  //                   <td>${user.profile || 'N/A'}</td>
  //                   <td>${user.reportingTo || 'N/A'}</td>
  //               `;
  //       row.addEventListener("click", function() {
  //         document.getElementById(fieldId).value = user.username || '';
  //         document.getElementById("leadOwnerEmail").value = user.email || '';
  //         closeUserPopup();
  //       });
  //       userList.appendChild(row);
  //     });

  //     document.getElementById("userPopup").style.display = "flex";
  //   })
  //   .catch(error => {
  //     console.error("Error fetching users:", error);
  //     alert("Failed to load users. Please try again.");
  //   });
}

// Close User Popup
function closeUserPopup() {
  document.getElementById("userPopup").style.display = "none";
}

function saveAndNew() {
  saveLead();
  location.reload();
}

function cancelForm() {
  window.location.href = "leads.html";
}
