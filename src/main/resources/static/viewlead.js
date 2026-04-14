document.addEventListener("DOMContentLoaded", function () {
  initializeLeadView();
  setupButtonListeners();
  updateLastViewed();
  // Initialize call records section
  // const section = document.createElement('div');
  // section.className = 'last-call-info';
  // section.style.display = 'none';
  // document.querySelector('.lead-details-container').appendChild(section);
});

let originalLeadData = null;

function initializeLeadView() {
  const viewData = JSON.parse(sessionStorage.getItem("leadViewData"));
  if (!viewData || !viewData.leads || viewData.leads.length === 0) {
    alert("No lead data available");
    window.location.href = "leads.html";
    return;
  }

  const urlParams = new URLSearchParams(window.location.search);
  const leadId = urlParams.get("leadId");
  let currentIndex = viewData.currentIndex || 0;

  if (leadId) {
    const foundIndex = viewData.leads.findIndex(
      (lead) => lead.leadId == leadId
    );
    if (foundIndex >= 0) {
      currentIndex = foundIndex;
      viewData.currentIndex = currentIndex;
      sessionStorage.setItem("leadViewData", JSON.stringify(viewData));
    }
  }

  updateLeadView(
    viewData.leads[currentIndex],
    currentIndex,
    viewData.totalElements,
    viewData.form
  );

  // Add this to load call records for the current lead
  const currentLead = viewData.leads[currentIndex];
  if (currentLead && currentLead.leadId) {
    fetchCallRecords(currentLead.leadId);
  }
}

function setupButtonListeners() {
  // Navigation buttons
  document
    .querySelector('.nav-button[title="Previous"]')
    ?.addEventListener("click", navigateToPrevious);
  document
    .querySelector('.nav-button[title="Next"]')
    ?.addEventListener("click", navigateToNext);

  // Action buttons
  document.getElementById("Edit")?.addEventListener("click", enableEditMode);
  document
    .getElementById("Delete")
    ?.addEventListener("click", confirmDeleteLead);
  document
    .getElementById("View")
    ?.addEventListener("click", navigateToLeadList);

  // Edit mode buttons
  document
    .getElementById("Save")
    ?.addEventListener("click", () => saveLead(false));
  document
    .getElementById("SaveAndNew")
    ?.addEventListener("click", () => saveLead(true));
  document.getElementById("Cancel")?.addEventListener("click", disableEditMode);
}

function navigateTo(direction) {
  const viewData = JSON.parse(sessionStorage.getItem("leadViewData"));
  let currentIndex = viewData.currentIndex || 0;
  const newIndex = direction === "next" ? currentIndex + 1 : currentIndex - 1;

  // Validate new index
  if (newIndex < 0 || newIndex >= viewData.leads.length) return;

  // Update current index
  viewData.currentIndex = newIndex;
  sessionStorage.setItem("leadViewData", JSON.stringify(viewData));

  // Update UI immediately
  updateLeadView(
    viewData.leads[newIndex],
    newIndex,
    viewData.totalElements,
    viewData.form
  );
  updateUrlWithLeadId(viewData.leads[newIndex].leadId);

  // Fetch call records
  fetchCallRecords(viewData.leads[newIndex].leadId);
}

function navigateToPrevious() {
  navigateTo("prev");
}

function navigateToNext() {
  navigateTo("next");
}

function updateUrlWithLeadId(leadId) {
  window.history.pushState({}, "", `viewLead.html?leadId=${leadId}`);
}

function navigateToLeadList() {
  const viewData = JSON.parse(sessionStorage.getItem("leadViewData"));
  window.location.href = `leads.html?filter=${encodeURIComponent(
    viewData?.filter || ""
  )}`;
}

function enableEditMode() {
  const viewData = JSON.parse(sessionStorage.getItem("leadViewData"));
  const currentIndex = viewData.currentIndex || 0;
  originalLeadData = { ...viewData.leads[currentIndex] };

  // Hide view buttons, show edit buttons
  document.getElementById("Edit").style.display = "none";
  document.getElementById("Delete").style.display = "none";
  document.getElementById("View").style.display = "none";

  const centerSection = document.querySelector(".center-section");
  centerSection.innerHTML = `
        <button class="action-button" id="Save">💾 Save</button>
        <button class="action-button" id="SaveAndNew">➕ Save & New</button>
        <button class="action-button" id="Cancel">✖️ Cancel</button>
    `;

  makeFieldsEditable();
  setupButtonListeners();
}

function disableEditMode() {
  // Show view buttons, hide edit buttons
  const centerSection = document.querySelector(".center-section");
  centerSection.innerHTML = `
        <button class="action-button" id="Edit">✏️ Edit</button>
        <button class="action-button" id="Delete">🗑️ Delete</button>
        <button class="action-button" id="View">← Back</button>
    `;

  // const leadStageSelect = document.getElementById('edit-leadStage');
  // if (leadStageSelect) {
  // 	const selectedValue = leadStageSelect.options[leadStageSelect.selectedIndex].text;
  // 	const leadStageElement = document.getElementById('leadStage');
  // 	leadStageElement.innerHTML = selectedValue;
  // }

  const viewData = JSON.parse(sessionStorage.getItem("leadViewData"));
  const currentIndex = viewData.currentIndex || 0;
  updateLeadView(
    originalLeadData || viewData.leads[currentIndex],
    currentIndex,
    viewData.totalElements,
    viewData.form
  );

  setupButtonListeners();
}

function makeFieldsEditable() {
  const leadContent = document.querySelector(".lead-content");
  if (leadContent) {
    const editableFields = leadContent.querySelectorAll(".edit");
    const readOnlyFields = leadContent.querySelectorAll(".readOnly");

    editableFields.forEach((field) => {
      field.style.display = "block"; // Show editable fields
    });

    readOnlyFields.forEach((field) => {
      field.style.display = "none"; // Hide read-only fields
    });
  }
  const leadStageSelect = document.getElementById("leadStage");
  if (leadStageSelect && leadStageSelect.tagName === "SELECT") {
    leadStageSelect.dispatchEvent(new Event("change"));
  }
}

async function saveLead(andNew = false) {
  const viewData = JSON.parse(sessionStorage.getItem("leadViewData"));
  const currentIndex = viewData.currentIndex || 0;
  const currentLead = viewData.leads[currentIndex];
  const currentDateTime = new Date().toISOString();

  // const leadOwnerEmail = document.getElementById('leadOwnerEmail')?.value ||
  // 	currentLead.leadOwnerEmail;
  // const createdBy = currentLead.sourceInfo?.createdBy ||
  // 	document.getElementById('edit-createdBy')?.value ||
  // 	await fetchLoggedInUsername();

  // const editedLead = {
  // 	...currentLead,
  // 	leadTitle: document.getElementById('edit-leadTitle')?.value || '',
  // 	contactName: document.getElementById('edit-contactName')?.value || '',
  // 	mobileNumber: document.getElementById('edit-mobileNumber')?.value || '',
  // 	alternateNumber: document.getElementById('edit-alternateNumbber')?.value || '',
  // 	emailAddress: document.getElementById('edit-emailAddress')?.value || '',
  // 	expectedRevenue: parseFloat(document.getElementById('edit-excepctedRevenue')?.value) || 0,
  // 	expectedClosingDate: getDateInputValue('expectedClosingDate'),
  // 	nextFollowUpOn: getDateTimeInputValue('nextfollowUpOn'),
  // 	leadOwner: document.getElementById('edit-leadOwner')?.value || '',
  // 	leadOwnerEmail: leadOwnerEmail,
  // 	leadStage: document.getElementById('edit-leadStage')?.value || currentLead.leadStage,
  // 	category: document.getElementById('edit-caregory')?.value || '',
  // 	nextFollowUpNotes: document.getElementById('edit-nextFollowUpNotes')?.value || '',
  // 	description: document.getElementById('edit-description')?.value || '',
  // 	sourceInfo: {
  // 		...currentLead.sourceInfo,
  // 		leadSource: document.getElementById('edit-leadSource')?.value || '',
  // 		campaignName: document.getElementById('edit-campaignName')?.value || '',
  // 		campaignTerm: document.getElementById('edit-campaignTeam')?.value || '',
  // 		campaignContent: document.getElementById('edit-campaignContent')?.value || '',
  // 		createdBy: createdBy,
  // 	},
  // 	leadHistory: {
  // 		...(currentLead.leadHistory || {}),
  // 		modifiedTime: currentDateTime
  // 	}
  // };

  const form = document.getElementById("lead-content");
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
        .closest(".section")
        .querySelector(".section-header").dataset.groupName;
      let extnArrKey = groupName + "ExtnAttr";

      if (groupName === "leadInfo" && fieldElement.dataset.jsonKey != "true") {
        groups[key] = value;
        return;
      }

      if (groupName === "leadHistory" && key === "modifiedTime")
        groups[key] = currentDateTime;

      if (groupName !== "sourceInfo" && groupName !== "wonInfo") {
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

      if (fieldElement.dataset.jsonKey === "true") {
        groups[groupName][extnArrKey][key] = value;
      } else {
        groups[groupName][key] = value;
      }
    }
  });

  let editedLead = groups;
  editedLead.leadId = currentLead.leadId;
  try {
    const saveBtn = document.getElementById("Save");
    saveBtn.disabled = true;
    saveBtn.textContent = "Saving...";
    let response = null;
    if (!viewData.save) {
      response = await fetch(`/api/${editedLead.leadId}`, {
        method: "PUT",
        headers: {
          "Content-Type": "application/json",
        },

        body: JSON.stringify(editedLead),
      });

      if (!response.ok) {
        throw new Error(await response.text());
      }
    } else {
      response = await fetch(`/api/add`, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
        },

        body: JSON.stringify(editedLead),
      });

      if (!response.ok) {
        throw new Error(await response.text());
      }
    }

    if (andNew) {
      const newLead = createNewEmptyLead();
      viewData.leads.splice(currentIndex + 1, 0, newLead);
      viewData.currentIndex = currentIndex + 1;
      viewData.save = true;
      sessionStorage.setItem("leadViewData", JSON.stringify(viewData));
      // First update the view with the new empty lead
      updateLeadView(
        newLead,
        currentIndex + 1,
        viewData.totalElements,
        viewData.form
      );

      // Then completely rebuild the edit interface
      rebuildEditInterface();
    } else {
      if (!viewData.save) {
        const updatedLead = await response.json();
        viewData.leads[currentIndex] = updatedLead;
        sessionStorage.setItem("leadViewData", JSON.stringify(viewData));

        disableEditMode();
        updateLeadView(
          updatedLead,
          currentIndex,
          viewData.totalElements,
          viewData.form
        );
      } else {
        viewData.save = false;
        sessionStorage.setItem("leadViewData", JSON.stringify(viewData));
        location.reload();
      }
      viewData.save = false;
    }
  } catch (error) {
    console.error("Error saving lead:", error);
    alert(error.message || "Failed to save lead");
  } finally {
    const saveBtn = document.getElementById("Save");
    if (saveBtn) {
      saveBtn.disabled = false;
      saveBtn.textContent = "💾 Save";
    }
  }
}

// Add this new helper function to clear form fields
async function clearFormFields() {
  try {
    // Get current user
    const username = await fetchLoggedInUsername();

    // Wait for DOM to update
    setTimeout(() => {
      // Clear all editable fields
      const fieldsToClear = [
        "edit-leadTitle",
        "edit-contactName",
        "edit-mobileNumber",
        "edit-alternateNumbber",
        "edit-emailAddress",
        "edit-excepctedRevenue",
        "edit-expectedClosingDate",
        "edit-leadOwner",
        "edit-leadStage",
        "edit-caregory",
        "edit-nextfollowUpOn",
        "edit-nextFollowUpNotes",
        "edit-description",
        "edit-leadSource",
        "edit-campaignName",
        "edit-campaignTeam",
        "edit-campaignContent",
      ];

      fieldsToClear.forEach((fieldId) => {
        const element = document.getElementById(fieldId);
        if (element) element.value = "";
      });

      // Set current date
      document.getElementById("leadDate").value = new Date()
        .toISOString()
        .split("T")[0];

      // Set createdBy to current user (readonly)
      const createdByInput = document.getElementById("edit-createdBy");
      if (createdByInput) {
        createdByInput.value = username;
        createdByInput.readOnly = true;
      }

      // Also update the display version
      const createdByDisplay = document.getElementById("createdBy");
      if (createdByDisplay) {
        createdByDisplay.textContent = username;
      }
    }, 50);
  } catch (error) {
    console.error("Error clearing form fields:", error);
  }
}

function rebuildEditInterface() {
  // First ensure we're in edit mode structure
  const centerSection = document.querySelector(".center-section");
  if (centerSection) {
    centerSection.innerHTML = `
            <button class="action-button" id="Save">💾 Save</button>
            <button class="action-button" id="SaveAndNew">➕ Save & New</button>
            <button class="action-button" id="Cancel">✖️ Cancel</button>
        `;
  }

  // Then make fields editable
  makeFieldsEditable();

  // Finally re-setup button listeners
  setupButtonListeners();

  // Clear all form fields
  // const fieldsToClear = [
  // 	'edit-leadTitle', 'edit-contactName', 'edit-mobileNumber',
  // 	'edit-alternateNumbber', 'edit-emailAddress', 'edit-excepctedRevenue',
  // 	'edit-expectedClosingDate', 'edit-leadOwner', 'edit-leadStage',
  // 	'edit-caregory', 'edit-nextfollowUpOn', 'edit-nextFollowUpNotes',
  // 	'edit-description', 'edit-leadSource', 'edit-campaignName',
  // 	'edit-campaignTeam', 'edit-campaignContent'
  // ];

  // fieldsToClear.forEach(fieldId => {
  // 	const element = document.getElementById(fieldId);
  // 	if (element) element.value = '';
  // });

  // const leadOwnerEmail = document.getElementById('leadOwnerEmail');
  // if (leadOwnerEmail) leadOwnerEmail.value = '';
}

function getDateInputValue(fieldId) {
  const value = document.getElementById(`edit-${fieldId}`)?.value;
  return value ? `${value}T00:00:00.000Z` : ""; // Ensure full ISO format
}

function getDateTimeInputValue(fieldId) {
  const value = document.getElementById(`edit-${fieldId}`)?.value;
  return value ? `${value}:00.000Z` : ""; // Ensure full ISO format
}

async function confirmDeleteLead() {
  if (!confirm("Are you sure you want to delete this lead?")) return;

  const viewData = JSON.parse(sessionStorage.getItem("leadViewData"));
  const currentIndex = viewData.currentIndex || 0;
  const currentLead = viewData.leads[currentIndex];

  try {
    const response = await fetch(`/api/${currentLead.leadId}`, {
      method: "DELETE",
      headers: {
        "Content-Type": "application/json",
      },
    });

    if (!response.ok) {
      throw new Error("Failed to delete lead");
    }

    viewData.leads.splice(currentIndex, 1);

    if (viewData.leads.length === 0) {
      window.location.href = "leads.html";
      return;
    }

    let newIndex = currentIndex;
    if (newIndex >= viewData.leads.length) {
      newIndex = viewData.leads.length - 1;
    }

    viewData.currentIndex = newIndex;
    sessionStorage.setItem("leadViewData", JSON.stringify(viewData));

    const nextLead = viewData.leads[newIndex];
    updateLeadView(nextLead, newIndex, viewData.totalElements, viewData.form);
    updateUrlWithLeadId(nextLead.leadId);
  } catch (error) {
    console.error("Delete error:", error);
    alert("Failed to delete lead. Please try again.");
  }
}

function createNewEmptyLead() {
  return {
    leadId: "",
    leadTitle: "",
    contactName: "",
    mobileNumber: "",
    alternateNumber: "",
    emailAddress: "",
    expectedRevenue: 0,
    expectedClosingDate: "",
    leadOwner: "",
    leadOwnerEmail: "",
    leadStage: "",
    category: "",
    nextFollowUpOn: "",
    nextFollowUpNotes: "",
    description: "",
    leadInfoExtnAttr: {},
    wonInfo: {
      dealDate: "",
      dealPrice: "",
      dealNoOfCents: "",
      dealTotalValue: "",
      dealDescription: "",
      wonInfoExtnAttr: {},
    },
    sourceInfo: {
      leadSource: "",
      campaignName: "",
      campaignTerm: "",
      campaignContent: "",
      leadDate: new Date().toISOString().split("T")[0],
      createdBy: "Current User",
      sourceInfoExtnAttr: {},
    },
    leadHistory: {
      leadCreation: new Date().toISOString(),
      modifiedTime: null,
      lastViewed: null,
    },
  };
}

// Utility functions for consistent date/time handling
function getCurrentISODateTime() {
  const now = new Date();
  // Format: YYYY-MM-DDTHH:MM:SS.sssZ (ISO 8601)
  return now.toISOString();
}

function formatDateTimeForDisplay(isoString) {
  if (!isoString) return "-";
  const date = new Date(isoString);
  if (isNaN(date.getTime())) return "-";

  const options = {
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
    hour12: true,
  };
  return date.toLocaleString("en-GB", options);
}

function formatLocalDateTimeForBackend(date) {
  const pad = (n) => n.toString().padStart(2, "0");
  return (
    `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(
      date.getDate()
    )}T` +
    `${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(
      date.getSeconds()
    )}`
  );
}

function formatDateForInput(isoString) {
  if (!isoString) return "";
  const date = new Date(isoString);
  if (isNaN(date.getTime())) return "";
  return date.toISOString().split("T")[0];
}

function formatDateTimeForInput(isoString) {
  if (!isoString) return "";
  const date = new Date(isoString);
  if (isNaN(date.getTime())) return "";
  // Returns format: YYYY-MM-DDTHH:MM (for datetime-local inputs)
  return date.toISOString().slice(0, 16);
}

function updateLeadView(lead, currentIndex, totalLeads, form) {
  const counter = document.querySelector(".nav-counter");
  if (counter) counter.textContent = `${currentIndex + 1}/${totalLeads}`;

  const container = document.querySelector(".lead-content");
  container.innerHTML = ""; // Clear existing content

  form.groups.forEach((group) => {
    if (group.name === "leadHistory") return;
    const section = document.createElement("div");
    section.className = "section";
    section.id = `${group.name}Group`;

    // Add section header
    const header = document.createElement("div");
    header.className = "section-header";
    header.textContent = group.label || "Section";
    header.dataset.groupName = group.name; // Store group name for later use
    section.appendChild(header);

    // Iterate through fields
    group.fields.forEach((field) => {
      if (!field.visible) {
        return;
      }
      const fieldWrapper = document.createElement("div");
      fieldWrapper.className = "field";

      // Add field label
      const label = document.createElement("div");
      label.className = "field-label";
      label.textContent = field.label || "Field";
      fieldWrapper.appendChild(label);

      // Add field value
      const valueWrapper = document.createElement("div");
      valueWrapper.className = "field-value";
      valueWrapper.id = field.name;

      let value = "-";
      if (group.name === "leadInfo") {
        value = lead[field.name]
          ? lead[field.name]
          : lead["leadInfoExtnAttr"][field.name]
          ? lead["leadInfoExtnAttr"][field.name]
          : "-";
      } else if (lead[group.name]) {
        value = lead[group.name][field.name]
          ? lead[group.name][field.name]
          : lead[group.name][`${group.name}ExtnAttr`]
          ? lead[group.name][`${group.name}ExtnAttr`][field.name]
            ? lead[group.name][`${group.name}ExtnAttr`][field.name]
            : "-"
          : "-";
      } else {
        value = lead["leadInfoExtnAttr"][field.name]
          ? lead["leadInfoExtnAttr"][field.name]
          : "-";
      }

      if (field.type === "email") {
        valueWrapper.innerHTML =
          value !== "-"
            ? `<a href="mailto:${value}" class="email-link">${value}</a>`
            : "-";
      } else if (field.type === "phone") {
        valueWrapper.innerHTML =
          value !== "-"
            ? `
					${value}
					<button class="whatsapp-button" title="Message on WhatsApp" onclick="window.open('https://wa.me/${value}', '_blank')">
						<img src="/images/whatsapp-icon.png" alt="WhatsApp" 
							 onerror="this.src='https://cdn-icons-png.flaticon.com/512/3670/3670051.png'">
					</button>
				`
            : "-";
      } else if(field.name === "callDuration"){
        valueWrapper.innerHTML = formatTime(value);
      }
      else {
        valueWrapper.innerHTML = value;
      }

    //   if (field.editable) 
		valueWrapper.classList.add("readOnly");
      const editableField = createFieldElement(field, value);
      if (editableField) fieldWrapper.appendChild(editableField);
      fieldWrapper.appendChild(valueWrapper);
      section.appendChild(fieldWrapper);
    });

    // if (group.name === "wonInfo" || group.name === "lostInfo") {
    // 	section.style.display = "none";
    //   }

    container.appendChild(section);
  });

  // Check if lead.leadHistory exists and update created date, modified, and last viewed
  if (lead.leadHistory) {
    updateLeadHistoryUI(lead);
  }
  // At the end of the function, fetch call records
  if (lead && lead.leadId) {
    fetchCallRecords(lead.leadId);
  }
}



function formatTime(seconds) {
  if (!seconds || seconds <= 0) return "00h 00m 00s";

  let h = Math.floor(seconds / 3600).toString().padStart(2, '0');
  let m = Math.floor((seconds % 3600) / 60).toString().padStart(2, '0');
  let s = Math.floor(seconds % 60).toString().padStart(2, '0');

  return `${h}h ${m}m ${s}s`;
}

function updateLeadHistoryUI(lead) {
  const createdDateElement = document.getElementById("createdTime");
  const modifiedDateElement = document.getElementById("modifiedTime");
  const lastViewedElement = document.getElementById("lastViewed");

  if (createdDateElement) {
    createdDateElement.textContent = lead.leadHistory.leadCreation
      ? `Created Time: ${formatDateTimeForDisplay(
          lead.leadHistory.leadCreation
        )}`
      : "-";
  }

  if (modifiedDateElement) {
    modifiedDateElement.textContent = lead.leadHistory.modifiedTime
      ? `Modified Time: ${formatDateTimeForDisplay(
          lead.leadHistory.modifiedTime
        )}`
      : "-";
  }

  if (lastViewedElement) {
    lastViewedElement.textContent = lead.leadHistory.lastViewed
      ? `Last Viewed Time: ${formatDateTimeForDisplay(
          lead.leadHistory.lastViewed
        )}`
      : "-";
  }
}

function createFieldElement(field, value) {
//   if (!field.editable) {
//     return;
//   }
  let inputElement;
  value = value !== "-" ? value : "";
  switch (field.type) {
    case "text":
    case "email":
    case "phone":
    case "number":
      inputElement = document.createElement("input");
      inputElement.type = field.type;
      inputElement.value = value;
      break;
    case "textarea":
      inputElement = document.createElement("textarea");
      inputElement.value = value;
      break;
    case "select":
      inputElement = document.createElement("select");
      inputElement.classList.add("editable-select");
      if (field.name === "leadStage") {
        inputElement.onchange = function () {
          const wonInfoGroup = document.getElementById("wonInfoGroup");
          const lostInfoGroup = document.getElementById("lostInfoGroup");

          const setGroupEnabled = (group, enabled) => {
            if (group) {
              group.style.display = enabled ? "block" : "none";
              const editableFields = group.querySelectorAll(".edit");
              const readOnlyFields = group.querySelectorAll(".readOnly");

              editableFields.forEach((field) => {
                field.style.display = "block"; // Show editable fields
				field.disabled = !enabled;
              });

              readOnlyFields.forEach((field) => {
                field.style.display = "none"; // Hide read-only fields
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
        if (option == value) {
          optionElement.selected = true;
        }
        inputElement.appendChild(optionElement);
      });
      break;
    case "checkbox":
      inputElement = document.createElement("input");
      inputElement.type = "checkbox";
      inputElement.checked = value;
      break;
    case "radio":
      inputElement = document.createElement("input");
      inputElement.type = "radio";
      inputElement.checked = value;
      break;
    case "date":
      inputElement = document.createElement("input");
      inputElement.type = "date";
      inputElement.value = value;
      break;
    case "dateTime":
      inputElement = document.createElement("input");
      inputElement.type = "datetime-local";
      inputElement.value = value;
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
      inputElementChild.value = value;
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
  if (inputElement) {
    inputElement.classList.add("field-value");
    inputElement.classList.add("edit");
    inputElement.style.display = "none";
  }

  return inputElement;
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

function updateLastViewed() {
  try {
    const viewData = JSON.parse(sessionStorage.getItem("leadViewData"));
    if (!viewData?.leads?.length) return;

    const currentIndex = viewData.currentIndex || 0;
    const currentLead = viewData.leads[currentIndex];
    // Add this to load call records for the current lead
    if (currentLead && currentLead.mobileNumber) {
      fetchCallRecords(currentLead.mobileNumber);
    }

    // More robust lead validation
    if (
      !currentLead ||
      (currentLead.leadId === undefined && currentLead.id === undefined)
    ) {
      console.warn("Invalid lead data - no ID found", currentLead);
      return;
    }

    // Get the ID whichever way it's stored
    const leadId = currentLead.leadId || currentLead.id;

    // Skip if we can't determine an ID
    if (!leadId) {
      console.warn("No valid lead ID found", currentLead);
      return;
    }

    const now = new Date();
    const currentDateTime = formatLocalDateTimeForBackend(now);

    const updatedLead = {
      ...currentLead,
      leadHistory: {
        ...(currentLead.leadHistory || {}),
        lastViewed: currentDateTime,
      },
    };

    viewData.leads[currentIndex] = updatedLead;
    sessionStorage.setItem("leadViewData", JSON.stringify(viewData));

    // Skip temporary/new leads (check both possible ID formats)
    const isNewLead =
      (typeof leadId === "string" && leadId.startsWith("new-")) ||
      (typeof leadId === "number" && leadId < 0);

    if (!isNewLead) {
      fetch(`/api/${leadId}/history`, {
        method: "PATCH",
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({
          lastViewed: currentDateTime,
        }),
      }).catch((err) => console.error("Failed to update last viewed:", err));
    }
  } catch (error) {
    console.error("Error updating last viewed:", error);
  }
}

// Open User Selection Popup
// function openUserPopup() {
// 	fetch("/api/getUsers")
// 		.then(response => response.json())
// 		.then(users => {
// 			const userList = document.getElementById("userList");
// 			userList.innerHTML = "";

// 			users.forEach(user => {
// 				const row = document.createElement("tr");
// 				row.innerHTML = `
// 	                    <td>${user.username || 'N/A'}</td>
// 	                    <td>${user.email || 'N/A'}</td>
// 	                    <td>${user.mobile || 'N/A'}</td>
// 	                    <td>${user.profile || 'N/A'}</td>
// 	                    <td>${user.reportingTo || 'N/A'}</td>
// 	                `;
// 				row.addEventListener("click", function() {
// 					console.log(user);
// 					document.getElementById("edit-leadOwner").value = user.username || '';
// 					document.getElementById("leadOwnerEmail").value = user.email || '';
// 					closeUserPopup();
// 				});
// 				userList.appendChild(row);
// 			});

// 			document.getElementById("userPopup").style.display = "flex";
// 		})
// 		.catch(error => {
// 			console.error("Error fetching users:", error);
// 			alert("Failed to load users. Please try again.");
// 		});
// }

// Close User Popup
function closeUserPopup() {
  document.getElementById("userPopup").style.display = "none";
}

function fetchCallRecords(leadId) {
  const callRecordsSection = document.getElementById("call-records-section");
  const callRecordsContainer = document.getElementById("call-records-container");

  if (!leadId) {
    callRecordsSection.style.display = "none";
    return;
  }

  callRecordsContainer.innerHTML = "<p>Loading call history...</p>";
  callRecordsSection.style.display = "block";

  fetch(`/api/call-records/${leadId}`)
    .then(response => {
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      return response.json();
    })
    .then(data => {
      if (data && data.callRecordDataEntities && data.callRecordDataEntities.length > 0) {
        renderCallRecords(data.callRecordDataEntities);
      } else {
        callRecordsContainer.innerHTML = "<p>No call records found for this lead.</p>";
      }
    })
    .catch(error => {
      console.error("Error fetching call records:", error);
      callRecordsContainer.innerHTML = `<p class="call-error">Error loading call history: ${error.message}</p>`;
    });
}

function renderCallRecords(records) {
  const container = document.getElementById("call-records-container");
  container.innerHTML = ""; // Clear previous content

  records.forEach(record => {
    const card = document.createElement("div");
    card.className = "call-record-card";

    const answeredStatus = record.answered ? "Answered" : "Not Answered";
    const callTypeIcon = record.callType === 'OUTGOING' ? 'fa-arrow-up' : 'fa-arrow-down';

    card.innerHTML = `
      <div class="call-record-header">
        <span>${record.contactName || 'Unknown'}</span>
        <span><i class="fas ${callTypeIcon}"></i> ${record.callType}</span>
      </div>
      <div class="call-record-body">
        <div class="field"><div class="field-label">Start Time:</div><div class="field-value">${formatDateTimeForDisplay(record.startTime)}</div></div>
        <div class="field"><div class="field-label">Duration:</div><div class="field-value">${record.callDuration}s</div></div>
        <div class="field"><div class="field-label">Status:</div><div class="field-value">${record.callStatus} (${answeredStatus})</div></div>
        <div class="field"><div class="field-label">Phone:</div><div class="field-value">${record.contactPhoneNumber}</div></div>
        <div class="field"><div class="field-label">Notes:</div><div class="field-value">${record.notes || '-'}</div></div>
        <div class="field"><div class="field-label">Feedback:</div><div class="field-value">${record.feedback || '-'}</div></div>
      </div>
    `;
    container.appendChild(card);
  });
}

function updateLeadUI(lead) {
  // Update all the lead fields in your UI
  document.getElementById("leadTitle").textContent = lead.leadTitle || "-";
  document.getElementById("contactName").textContent = lead.contactName || "-";
  document.getElementById("mobileNumber").textContent =
    lead.mobileNumber || "-";
  document.getElementById("alternateNumber").textContent =
    lead.alternateNumber || "-";
  document.getElementById("emailAddress").textContent = lead.emailAddress
    ? `<a href="mailto:${lead.emailAddress}" class="email-link">${lead.emailAddress}</a>`
    : "-";
  document.getElementById("excepctedRevenue").textContent =
    lead.expectedRevenue || "-";
  document.getElementById("expectedClosingDate").textContent =
    lead.expectedClosingDate || "-";
  document.getElementById("leadOwner").textContent = lead.leadOwner || "-";
  document.getElementById("leadStage").textContent = lead.leadStage || "-";
  document.getElementById("caregory").textContent = lead.category || "-";
  document.getElementById("nextfollowUpOn").textContent = lead.nextFollowUpOn
    ? formatDateTime(lead.nextFollowUpOn)
    : "-";
  document.getElementById("nextFollowUpNotes").textContent =
    lead.nextFollowUpNotes || "-";
  document.getElementById("description").textContent = lead.description || "-";
  document.getElementById("leadDate").textContent = lead.leadDate || "-";
  document.getElementById("createdBy").textContent = lead.createdBy || "-";

  // Set the lead owner email in hidden field
  document.getElementById("leadOwnerEmail").value = lead.leadOwnerEmail || "";
}
