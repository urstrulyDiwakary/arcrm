let formsData = {};

document.addEventListener("DOMContentLoaded", function () {
  const formSelect = document.getElementById("form-select");

  // Fetch forms and populate dropdown
  fetch("/api/forms")
    .then((response) => response.json())
    .then((data) => {
      formsData = data.reduce((acc, form) => {
        acc[form.name] = form;
        return acc;
      }, {});

      data.forEach((form) => {
        const option = document.createElement("option");
        option.value = form.name;
        option.label = form.label;
        option.textContent = form.name;
        formSelect.appendChild(option);
      });
      renderForm(formsData[formSelect.value]); // Render the first form by default
    })
    .catch((error) => console.error("Error fetching forms:", error));

  // Handle dropdown change
  formSelect.addEventListener("change", function () {
    const selectedFormName = formSelect.value;
    const selectedForm = formsData[selectedFormName];
    renderForm(selectedForm);
  });
});


function moveField(direction) {
    const formContainer = document.getElementById("form-container");
    const selectedFields = Array.from(
        formContainer.querySelectorAll(".field-item input:checked")
    );
    if (selectedFields.length > 0) {
        const formSelect = document.getElementById("form-select");
        const selectedForm = formsData[formSelect.value];
        const groupIndex = Array.from(
            formContainer.querySelectorAll(".section")
        ).indexOf(selectedFields[0].closest(".section"));
        const fields = selectedForm.groups[groupIndex].fields;

        const fieldDivs = Array.from(
            selectedFields[0].closest(".field-items").querySelectorAll(".field-item")
        );

        const fieldIds = [];
        if(direction === "Up") {
            selectedFields.forEach((selectedField) => {
                const fieldDiv = selectedField.closest(".field-item");
                const fieldIndex = fieldDivs.indexOf(fieldDiv);
                if (fieldIndex > 0) {
                    fieldIds.push(fields[fieldIndex].id);
                    [fields[fieldIndex], fields[fieldIndex - 1]] = [
                        fields[fieldIndex - 1],
                        fields[fieldIndex],
                    ];
                }
            });

        } else if(direction === "Down") {
            selectedFields.reverse().forEach((selectedField) => {
                const fieldDiv = selectedField.closest(".field-item");
                const fieldIndex = fieldDivs.indexOf(fieldDiv);
                if (fieldIndex < fieldDivs.length - 1) {
                    fieldIds.push(fields[fieldIndex].id);
                    [fields[fieldIndex], fields[fieldIndex + 1]] = [
                        fields[fieldIndex + 1],
                        fields[fieldIndex],
                    ];
                }
            });
        }
        // Update the displayOrder of fields
        fields.forEach((field, idx) => {
            field.displayOrder = idx + 1;
        });
        // selectedFields.forEach((selectedField) => {
        //     const fieldDiv = selectedField.closest(".field-item");
        //     const fieldIndex = fieldDivs.indexOf(fieldDiv);

        //     if (direction === "Up" && fieldIndex > 0) {
        //         [fields[fieldIndex], fields[fieldIndex - 1]] = [
        //             fields[fieldIndex - 1],
        //             fields[fieldIndex],
        //         ];
        //     } else if (direction === "Down" && fieldIndex < fieldDivs.length - 1) {
        //         [fields[fieldIndex], fields[fieldIndex + 1]] = [
        //             fields[fieldIndex + 1],
        //             fields[fieldIndex],
        //         ];
        //     }
        // });

        renderForm(selectedForm,null,fieldIds);
    } else {
        alert("Please select at least one field to move.");
    }
}

function moveGroup(direction) {
  const formContainer = document.getElementById("form-container");
  const selectedGroup = formContainer.querySelector(
    ".section-header input:checked"
  );
  if (selectedGroup) {
    const groupDiv = selectedGroup.closest(".section");
    const groups = Array.from(formContainer.querySelectorAll(".section"));
    const index = groups.indexOf(groupDiv);
    const formSelect = document.getElementById("form-select");
    const selectedForm = formsData[formSelect.value];
    const group = selectedForm.groups[index];
    if (direction === "Up" && index > 0) {
      moveGroupThroughIndex(selectedForm.groups, index, -1);
    } else if (direction === "Down" && index < groups.length - 1) {
      moveGroupThroughIndex(selectedForm.groups, index, 1);
    }
    renderForm(selectedForm, group);
  } else {
    alert("Please select a group to move.");
  }
}

function addGroup() {
    const groupName = document.getElementById("groupName").value;
    // const groupShowDefault = document.getElementById("groupShowDefault").checked;
    const groupLayout = document.getElementById("groupLayout").value;
    const formSelect = document.getElementById("form-select");
    const selectedForm = formsData[formSelect.value];
    
    if (groupName) {
        const newGroup = {
        label: groupName,
        layout: groupLayout,
        // showDefault: groupShowDefault,
        name: groupName
            .toLowerCase()
            .split(" ")
            .map((word, index) => index === 0 ? word : word.charAt(0).toUpperCase() + word.slice(1))
            .join(""),
        displayOrder: selectedForm.groups.length + 1,
        };
        const groupNameInput = document.getElementById("groupName");
        groupNameInput.value = "";
        const addGroupButton = document.getElementById("addGroupButton");
        if (addGroupButton.dataset.mode === "edit") {
        // Edit the existing group

        const groupIndex = addGroupButton.dataset.groupIndex;
        newGroup.fields = selectedForm.groups[groupIndex].fields;
        selectedForm.groups[groupIndex] = newGroup;
        addGroupButton.dataset.mode = "add";
        addGroupButton.dataset.groupIndex = "";
        addGroupButton.textContent = "Add";
        } else {
        // Add a new group
        selectedForm.groups.push(newGroup);
        }
        renderForm(selectedForm);
        closeAddGroupDialog();
    } else {
        alert("Please enter a group name.");
    }
}

function renderForm(form, selectedGroup, selectedFieldIds) {
  const formDiv = document.getElementById("formDiv");
  formDiv.innerHTML = ""; // Clear previous content
  const formContainer = document.createElement("div");
  formContainer.className = "form-container";
  formContainer.id = "form-container";
  // Clear previous content
  formContainer.innerHTML = "";

  // Create a container to hold formControls and formHeader in the same row
  const headerRow = document.createElement("div");
  headerRow.className = "header-row";

  // Add folder plus and up/down icons to form container
  const formControls = document.createElement("div");
  formControls.className = "section-controls";
  formControls.innerHTML = `
        <button class="section-control icon" id="add-group" >➕</button>
        <button class="section-control icon" id="move-group-up" >⬆️</button>
        <button class="section-control icon" id="move-group-down" >⬇️</button>
    `;

    formControls.querySelector("#add-group").addEventListener("click", () => {
        openAddGroupDialog();
  }
  );
  // Handle group move up
  formControls.querySelector("#move-group-up").addEventListener("click", () => {
    moveGroup("Up");
  });

  // // Handle group move down
  formControls
    .querySelector("#move-group-down")
    .addEventListener("click", () => {
      moveGroup("Down");
    });

  // Render form layout name
  const formHeader = document.createElement("div");
  formHeader.className = "section-header";
  formHeader.textContent = `Layout: ${form.layoutName}`;

  // Append formHeader and formControls to the headerRow
  headerRow.appendChild(formHeader);
  headerRow.appendChild(formControls);

  // Append the headerRow to the formContainer
  formDiv.appendChild(headerRow);
  // formDiv.appendChild(formHeader);
  formDiv.appendChild(formContainer);

  // Open group edit dialog
  function openGroupEditDialog(group) {
    const groupNameInput = document.getElementById("groupName");
    groupNameInput.value = group.label;
    // const groupShowDefaultInput = document.getElementById("groupShowDefault");
    // groupShowDefaultInput.checked = group.showDefault;

    const addGroupButton = document.getElementById("addGroupButton");
    addGroupButton.textContent = "Edit";
    addGroupButton.dataset.mode = "edit";
    addGroupButton.dataset.groupIndex = form.groups.indexOf(group);
    document.getElementById("addGroupModal").style.display = "block";
  }

  // Add a border around the entire form container
  form.groups.forEach((group, groupIndex) => {
    const groupDiv = document.createElement("div");
    groupDiv.className = "section";

    const groupHeader = document.createElement("div");
    groupHeader.className = "section-header";

    const sectionTitle = document.createElement("div");
    sectionTitle.className = "section-title";
    sectionTitle.innerHTML = `
        <input type="checkbox" id="group-${groupIndex}" ${
            selectedGroup && selectedGroup.name === (group.name || "") ? "checked" : ""
        } dataset.groupName="${group.name}">
        <label for="group-${groupIndex}">${group.label}</label>
        `;
    
    groupHeader.appendChild(sectionTitle);

    const sectionControls = document.createElement("div");
    sectionControls.className = "section-controls";
    sectionControls.innerHTML = `
        <span class="section-control icon" id='group-edit-btn'>✏️</span>
        <span class="section-control icon" id='move-field-up'>⬆️</span>
        <span class="section-control icon" id='move-field-down'>⬇️</span>
        <div class="show-default">
            <input type="checkbox" id="group-${groupIndex}-default" ${
      group.showDefault ? "checked" : ""
    }>
            <label for="group-${groupIndex}-default">Show Default</label>
        </div>
        `;

    sectionControls.querySelector("#group-edit-btn").addEventListener("click", () => {
        openGroupEditDialog(group);
    }); 

    sectionControls.querySelector("#move-field-up").addEventListener("click", () => {
        moveField("Up");
    }); 
    
    sectionControls.querySelector("#move-field-down").addEventListener("click", () => {
        moveField("Down");
    }); 
    
    groupHeader.appendChild(sectionControls);
    groupDiv.appendChild(groupHeader);

    const fieldsContainer = document.createElement("div");
    fieldsContainer.className = "field-items";

    group.fields?.forEach((field, fieldIndex) => {
      const fieldDiv = document.createElement("div");
      fieldDiv.className = "field-item";

      const fieldName = document.createElement("div");
      if(!field.visible) {
        fieldName.className = "field-name strikethrough";
      }
      else {
        fieldName.className = "field-name";
      }
    const isChecked = selectedFieldIds && selectedFieldIds.some(selectedFieldId => {
      return selectedFieldId === field.id;
    });

    fieldName.innerHTML = `
        <input type="checkbox" id="field-${groupIndex}-${fieldIndex}" ${isChecked ? "checked" : ""}>
        <label for="field-${groupIndex}-${fieldIndex}">${field.label}</label>
      `;
      fieldDiv.appendChild(fieldName);

      const fieldControls = document.createElement("div");
      fieldControls.className = "field-controls";
      fieldControls.innerHTML = `
            <button type="button" class="field-control" id="fieldEditBtn" >Edit</button>
            <button type="button" class="field-control" id="fieldHideBtn">${
              field.visible ? "Hide" : "Unhide"
            }</button>
        `;
      fieldDiv.appendChild(fieldControls);

      function openFieldEditPopup() {
        const formSelect = document.getElementById("form-select");
        const selectedForm = formsData[formSelect.value];
        const field = selectedForm.groups[groupIndex].fields[fieldIndex];
        const addFieldButton = document.getElementById("addFieldButton");
        addFieldButton.textContent = "Edit";
        addFieldButton.dataset.mode = "edit";
        addFieldButton.dataset.fieldIndex = fieldIndex;
        addFieldButton.dataset.groupIndex = groupIndex;
        // Populate the modal fields with the selected field's data
        document.getElementById("fieldName").value = field.label;
        document.getElementById("fieldType").value = field.type;
        document.getElementById("isMandatory").checked =
          field.required || false;
        document.getElementById("needForMassEdit").checked =
          field.needForMassEdit || false;
        document.getElementById("fieldMapping").checked =
          field.mappingNeeded || false;
        document.getElementById("searchMode").value = field.searchMode || "";
        // Show dropdown options if the field type is "select"x
        const dropdownOptions = document.getElementById("dropdownOptions");
        if (field.type === "select") {
          dropdownOptions.style.display = "block";
            const optionsDropdown = document.getElementById("optionsDropdown");
            optionsDropdown.innerHTML = ""; // Clear existing options
            if (field.options) {
            field.options.split(" | ").forEach((optionValue) => {
              const option = document.createElement("option");
              option.textContent = optionValue;
              option.value = optionValue;
              optionsDropdown.appendChild(option);
            });
            }
        } else {
          dropdownOptions.style.display = "none";
        }
        // Set the group select to the correct group
        const groupSelect = document.getElementById("group-select");
        groupSelect.innerHTML = ""; // Clear existing options
        selectedForm.groups.forEach((group, index) => {
          const option = document.createElement("option");
          option.value = index;
          option.textContent = group.label;
          groupSelect.appendChild(option);
        });
        groupSelect.value = groupIndex;

        // Show the modal
        document.getElementById("addFieldModal").style.display = "block";
      }

      function hideField() {
        field.visible = !field.visible;
        renderForm(form);
      }

      fieldDiv
        .querySelector("#fieldEditBtn")
        .addEventListener("click", openFieldEditPopup);
      fieldDiv
        .querySelector("#fieldHideBtn")
        .addEventListener("click", hideField);
      

      // Handle field hide/unhide
      fieldControls
        .querySelector(".field-control:nth-child(2)")
        .addEventListener("click", () => {
          field.hidden = !field.hidden;
          renderForm(form);
        });

      fieldsContainer.appendChild(fieldDiv);
    });

    groupDiv.appendChild(fieldsContainer);

    // Handle group edit
    sectionControls
      .querySelector(".icon:nth-child(1)")
      .addEventListener("click", () => {
        openGroupEditDialog(group);
      });

    // Handle group move up
    // sectionControls
    //   .querySelector(".icon:nth-child(2)")
    //   .addEventListener("click", () => {
    //     moveField(form.groups, groupIndex, -1);
    //     renderForm(form);
    //   });

    // // Handle group move down
    // sectionControls
    //   .querySelector(".icon:nth-child(3)")
    //   .addEventListener("click", () => {
    //     moveGroup(form.groups, groupIndex, 1);
    //     renderForm(form);
    //   });

    formContainer.appendChild(groupDiv);
  });
}

function moveGroupThroughIndex(groups, index, direction) {
  const newIndex = index + direction;
  if (newIndex >= 0 && newIndex < groups.length) {
    [groups[index], groups[newIndex]] = [groups[newIndex], groups[index]];
    // Update the displayOrder of groups
    groups.forEach((group, idx) => {
      group.displayOrder = idx + 1;
    });
  }
}

function addField() {
  document.getElementById("addFieldModal").style.display = "block";
  const formSelect = document.getElementById("form-select");
  const selectedForm = formsData[formSelect.value];

  const groupSelect = document.getElementById("group-select");
  groupSelect.innerHTML = ""; // Clear existing options

  selectedForm.groups.forEach((group, index) => {
    const option = document.createElement("option");
    option.value = index;
    option.textContent = group.label;
    groupSelect.appendChild(option);
  });
}

function closeModal() {
  document.getElementById("addFieldModal").style.display = "none";
}

function addFieldToGroup() {
  const fieldName = document.getElementById("fieldName").value;
  const fieldType = document.getElementById("fieldType").value;
  const isRequered = document.getElementById("isMandatory").checked;
  const groupSelect = document.getElementById("group-select");
  const needForMassEdit = document.getElementById("needForMassEdit").checked;
  const isMappingNeeded = document.getElementById("fieldMapping").checked;
  const searchMode = document.getElementById("searchMode").value;
  const selectedGroupIndex = parseInt(groupSelect.value);
  const options = Array.from(document.getElementById("optionsDropdown").options)
    .map(option => option.value)
    .join(" | ");
  if (fieldName && fieldType) {
    const formSelect = document.getElementById("form-select");
    const selectedForm = formsData[formSelect.value];
    const newField = {
      label: fieldName,
      name: fieldName
      .toLowerCase()
      .split(" ")
      .map((word, index) => index === 0 ? word : word.charAt(0).toUpperCase() + word.slice(1))
      .join(""),
      type: fieldType,
      visible: true,
      required: isRequered,
      needForMassEdit: needForMassEdit,
      isMappingNeeded: isMappingNeeded,
      searchMode: searchMode,
      options: options,
      jsonKey:true,
      editable: true
    };

    if (addFieldButton.dataset.mode === "edit") {
      // Edit the existing field
      const field =
        selectedForm.groups[addFieldButton.dataset.groupIndex].fields[
          addFieldButton.dataset.fieldIndex
        ];
      if (field) {
        field.type = fieldType;
        field.visible = true;
        field.required = isRequered;
        field.needForMassEdit = needForMassEdit;
        field.isMappingNeeded = isMappingNeeded;
        field.searchMode = searchMode;
        field.options = options;
        field.label = fieldName;
        field.editable = true;
      }
    } else {
      // Add a new field
      selectedForm.groups[selectedGroupIndex].fields? selectedForm.groups[selectedGroupIndex].fields.push(newField)
        : (selectedForm.groups[selectedGroupIndex].fields = [newField]);
    }
    renderForm(selectedForm);
    closeModal();
  } else {
    alert("Please fill in all fields.");
  }
}

function fieldTypeChanged(dropdown) {
  const dropdownOptions = document.getElementById("dropdownOptions");
  if (dropdown.value === "select") {
    dropdownOptions.style.display = "block";
  } else {
    dropdownOptions.style.display = "none";
  }
}

function updatedForm() {
  const formSelect = document.getElementById("form-select");
  const selectedForm = formsData[formSelect.value];
  // if (selectedForm.groups) {
  //   selectedForm.groups.forEach((group) => {
  //     if (group.fields) {
  //       group.fields.forEach((field) => {
  //         if (field.type === "select") {
  //           const optionsDropdown = document.getElementById("optionsDropdown");
  //           const options = Array.from(optionsDropdown.options).map(
  //             (option) => option.value
  //           );
  //           field.options = options.join(" | ");
  //         }
  //       });
  //     }
  //   });
  // }
  const updatedForm = {
    groups: selectedForm.groups,
  };
  return updatedForm;
}

function updateForm() {
  const formSelect = document.getElementById("form-select");
  const selectedFormName = formSelect.value;
  const updatedFormData = updatedForm();

  fetch(`/api/forms/${selectedFormName}`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(updatedFormData),
  })
    .then((response) => {
      if (response.ok) {
        alert("Form updated successfully!");
        window.location.reload();
      } else {
        alert("Failed to update the form.");
      }
    })
    .catch((error) => console.error("Error updating the form:", error));
}

function openAddGroupDialog() {
    document.getElementById("addGroupModal").style.display = "block";
}

function closeAddGroupDialog() {
  const groupNameInput = document.getElementById("groupName");
  groupNameInput.value = "";
  const addGroupButton = document.getElementById("addGroupButton");
  addGroupButton.dataset.mode = "add";
        addGroupButton.dataset.groupIndex = "";
        addGroupButton.textContent = "Add";
    document.getElementById("addGroupModal").style.display = "none";
}

function addOption() {
  const optionInput = document.getElementById('optionInput');
  const optionsDropdown = document.getElementById('optionsDropdown');
  const value = optionInput.value.trim();
  if (value) {
      const option = document.createElement('option');
      option.textContent = value;
      option.value = value;
      optionsDropdown.appendChild(option);
      optionInput.value = '';
  }
}

function removeSelectedOption() {
  const optionsDropdown = document.getElementById('optionsDropdown');
  const selectedOption = optionsDropdown.options[optionsDropdown.selectedIndex];
  if (selectedOption) {
      optionsDropdown.removeChild(selectedOption);
  }
}

function moveOptionUp(){
  const optionsDropdown = document.getElementById('optionsDropdown');
  const selectedOption = optionsDropdown.options[optionsDropdown.selectedIndex];
  if (selectedOption && selectedOption.previousElementSibling) {
      const previousOption = selectedOption.previousElementSibling;
      optionsDropdown.insertBefore(selectedOption, previousOption);
  }
}

function moveOptionDown(){
  const optionsDropdown = document.getElementById('optionsDropdown');
  const selectedOption = optionsDropdown.options[optionsDropdown.selectedIndex];
  if (selectedOption && selectedOption.nextElementSibling) {
      const nextOption = selectedOption.nextElementSibling;
      optionsDropdown.insertBefore(nextOption, selectedOption);
  }
}