document.addEventListener("DOMContentLoaded", function () {
  const newTaskBtn = document.querySelector(".new-task-btn");
  const taskFormContainer = document.getElementById("taskFormContainer");
  const editTaskFormContainer = document.getElementById(
    "editTaskFormContainer"
  );
  const saveTaskBtn = document.getElementById("saveTask");
  const updateTaskBtn = document.getElementById("updateTask");
  const cancelEditBtn = document.getElementById("cancelEdit");
  const cancelNewTaskBtn = document.getElementById("cancelNewTask");
  const openRelatedPopupBtn = document.getElementById("openRelatedPopup");
  const editRelatedPopupBtn = document.getElementById("editRelatedPopup");
  const relatedPopup = document.getElementById("relatedPopup");
  const completionPopup = document.getElementById("completionPopup");
  const closeCompletionBtn = document.querySelector(".completion-close-popup");
  const followOnTaskForm = document.getElementById("followOnTaskForm");
  const editUserPopup = document.getElementById("editUserPopup");
  const fieldExecutiveUserPopup = document.getElementById("fieldExecutiveUserPopup");
  const editFieldExecutiveUserPopup = document.getElementById("editFieldExecutiveUserPopup");
  const editAssignedToField = document.getElementById("editAssignedTo");
  const followAssignedTo = document.getElementById("followAssignedTo");
  const searchBar = document.getElementById("searchBar");
  const searchButton = document.getElementById("searchButton");
  const clearButton = document.querySelector(".clear-btn");
  const refreshButton = document.querySelector(".refresh-btn");

  const lastUserPopUp = document.getElementById("lastUserPopUp");
  const carOptions = document.getElementById("car");
  let editingTaskId = null;
  let allTasks = [];
  let currentPage = 1;
  let size = 100;
  let totalPages = 1;
  function fetchAllCars(){
    fetch("/api/cars")
    .then((response) => response.json())
    .then((cars) => {
      carOptions.innerHTML = "";
      let defaultOption = document.createElement("option");
      defaultOption.value = "";
      defaultOption.textContent = "Select a Car";
      carOptions.appendChild(defaultOption);
      cars.forEach((car) => {
        let option = document.createElement("option");
        option.value = car.carName;
        option.textContent = car.carName;
        carOptions.appendChild(option);
      });
    })
    .catch((error) => console.error("Error fetching cars:", error));
  }

  fetchAllCars();
  // ✅ Click event for Refresh Button (Now Respects Filters)
  if (refreshButton) {
    refreshButton.addEventListener("click", function () {
      currentPage = 1;
      searchBar.value = ""; // ✅ Clear search bar
      fetchTasks(applyFilters()); // ✅ Pass `true` to apply filters after fetching
    });
  }

  const sidebar = document.querySelector(".sidebar");
  const mainContent = document.querySelector(".main-content");
  const toggleButton = document.querySelector(".sidebar-toggle");

  toggleButton.addEventListener("click", function () {
    if (sidebar.classList.contains("collapsed")) {
      // Expand Sidebar
      sidebar.classList.remove("collapsed");
      mainContent.style.marginLeft = "300px";
      mainContent.style.width = "calc(100% - 300px)";
      toggleButton.innerHTML = "❮❮"; // Left arrow when expanded
    } else {
      // Collapse Sidebar
      sidebar.classList.add("collapsed");
      mainContent.style.marginLeft = "50px";
      mainContent.style.width = "calc(100% - 80px)";
      toggleButton.innerHTML = "❯"; // Right arrow when collapsed
    }
  });

  // ✅ Click event for Clear Button
  if (clearButton && searchBar) {
    clearButton.addEventListener("click", function () {
      currentPage = 1;
      searchBar.value = ""; // ✅ Clear the search input
      fetchTasks(applyFilters()); // ✅ Show all tasks based on filters
    });
  }

  if (searchButton && searchBar) {
    searchButton.addEventListener("click", function () {
      const searchTerm = searchBar.value.trim();
      if (searchTerm === "") {
        applyFilters(); // ✅ Show tasks based on filters if search is empty
      } else {
        applySearchFilter(searchTerm);
      }
    });
  } else {
    console.error("❌ searchBar or searchButton element not found!");
  }

  if (editUserPopup) {
    editUserPopup.addEventListener("click", function () {
      openUserPopup(); // ✅ Call openUserPopup function
    });
  } else {
    console.error("❌ editUserPopup element not found!");
  }

  if (lastUserPopUp) {
    lastUserPopUp.addEventListener("click", function () {
      openUserPopup(); // ✅ Call openUserPopup function
    });
  } else {
    console.error("❌ lastUserPopUp element not found!");
  }

  if (fieldExecutiveUserPopup) {
    fieldExecutiveUserPopup.addEventListener("click", function (e) {
      openUserPopup(e,true); // ✅ Call openUserPopup function
    });
  } else {
    console.error("❌ fieldExecutiveUserPopup element not found!");
  }

  if (editFieldExecutiveUserPopup) {
    editFieldExecutiveUserPopup.addEventListener("click", function (e) {
      openUserPopup(e,true); // ✅ Call openUserPopup function
    });
  } else {
    console.error("❌ editFieldExecutiveUserPopup element not found!");
  }

  // ✅ Open New Task Form
  newTaskBtn.addEventListener("click", function () {
    resetNewTaskForm();
    taskFormContainer.style.display = "block";
    editTaskFormContainer.style.display = "none";

    // ✅ Ensure "relatedTo" field is re-enabled and clickable
    document.getElementById("relatedTo").removeAttribute("disabled");
  });

  // ✅ Reset New Task Form
  function resetNewTaskForm() {
    document.getElementById("taskName").value = "";
    document.getElementById("assignedTo").value = "";
    document.getElementById("dueDate").value = "";
    document.getElementById("dueTime").value = "";
    document.getElementById("relatedTo").value = "";
    document
      .getElementById("relatedTo")
      .setAttribute("placeholder", "Select Related Lead");
  }

  // ✅ Close Forms
  cancelNewTaskBtn.addEventListener(
    "click",
    () => (taskFormContainer.style.display = "none")
  );
  cancelEditBtn.addEventListener(
    "click",
    () => (editTaskFormContainer.style.display = "none")
  );

  // ✅ Open Related Popup (Fetch Leads)
  function openRelatedPopup() {
    const relatedListContainer = document.getElementById(
      "relatedListContainer"
    );
    if (relatedListContainer.querySelector("#leads-site-visit")) {
      relatedListContainer.style.display = "block";
      return; // ✅ If already open, do nothing
    }
    const iframe = document.createElement("iframe");
    iframe.src = "/leads_site_visited.html";
    iframe.style.width = "100%";
    iframe.style.height = "100%";
    iframe.style.border = "none";
    iframe.setAttribute("editingTaskId", editingTaskId);
    iframe.id = "leads-site-visit";
    iframe.onload = function () {
      const iframeDocument =
        iframe.contentDocument || iframe.contentWindow.document;
      const tbody = iframeDocument.querySelector("#leads-table-body");
      const rows = tbody.querySelectorAll("tr");

      rows.forEach((row) => {
        row.addEventListener("click", function () {
          const selectedLead = row
            .querySelector(".lead-checkbox")
            .getAttribute("data-lead-id");
          const leadOwner = row
            .querySelector(".dataValueCell")
            .innerText.trim();
          if (
            document.getElementById("taskFormContainer").style.display ===
            "block"
          ) {
            document.getElementById("relatedTo").dataset["data-lead-id"] =
              selectedLead;
            document.getElementById("relatedTo").value = leadOwner;
            document
              .getElementById("relatedTo")
              .dispatchEvent(new Event("input"));
          } else if (editingTaskId) {
            document.getElementById("editRelatedTo").value = leadOwner;
            document.getElementById("editRelatedTo").dataset["data-lead-id"] =
              selectedLead;
            document
              .getElementById("editRelatedTo")
              .dispatchEvent(new Event("input"));
          }

          relatedPopup.style.display = "none";
        });
      });
    };

    // relatedListContainer.innerHTML = ""; // Clear any existing content
    relatedListContainer.appendChild(iframe);
    relatedListContainer.style.display = "block";
  }

  openRelatedPopupBtn.addEventListener("click", openRelatedPopup);
  editRelatedPopupBtn.addEventListener("click", openRelatedPopup);
  document
    .querySelector(".close-popup")
    .addEventListener("click", () => (relatedPopup.style.display = "none"));

  // ✅ Open User Selection Popup
  function openUserPopup(e,checkFieldExecutive = false) {
    fetch("/api/getUsers")
      .then((response) => response.json())
      .then((users) => {
        const userList = document.getElementById("userList");
        userList.innerHTML = "";
        users.forEach((user) => {
          let row = document.createElement("tr");
          row.innerHTML = `
                    <td>${user.username}</td>
                    <td>${user.email}</td>
                    <td>${user.mobile}</td>
                    <td>${user.profile}</td>
                    <td>${user.reportingTo}</td>
                `;
          row.addEventListener("click", function () {
            const selectedUser = user.username;
            const selectedUserEmail = user.email
            if (
              document.getElementById("followOnTaskForm").style.display ===
              "block"
            ) {
              document.getElementById("followAssignedTo").value = selectedUser;
              document
                .getElementById("followAssignedTo")
                .dispatchEvent(new Event("input"));
            } else if (
              document.getElementById("taskFormContainer").style.display ===
              "block"
            ) {
              if(checkFieldExecutive){
                  document.getElementById("fieldExecutive").value = selectedUser;
              document.getElementById("fieldExecutive").dataset["userEmail"] =
                selectedUserEmail; // Store email in dataset
              document
                .getElementById("fieldExecutive")
                .dispatchEvent(new Event("input"));
              } else{
              document.getElementById("assignedTo").value = selectedUser;
              document.getElementById("assignedTo").dataset["userEmail"] =
                selectedUserEmail; // Store email in dataset
              document
                .getElementById("assignedTo")
                .dispatchEvent(new Event("input"));
                }
            } else if (editingTaskId) {
              if(checkFieldExecutive){
                  document.getElementById("editFieldExecutive").value = selectedUser;
              document.getElementById("editFieldExecutive").dataset["userEmail"] =
                selectedUserEmail; // Store email in dataset
              document
                .getElementById("editFieldExecutive")
                .dispatchEvent(new Event("input"));
              } else{
              document.getElementById("editAssignedTo").value = selectedUser;
              document.getElementById("editAssignedTo").dataset["userEmail"] = 
                selectedUserEmail; // Store email in dataset
                document.getElementById("editAssignedTo")
                .dispatchEvent(new Event("input"));
              }
            }

            document.getElementById("userPopup").style.display = "none";
          });
          userList.appendChild(row);
        });
        document.getElementById("userPopup").style.display = "flex";
      })
      .catch((error) => console.error("Error fetching users:", error));
  }

  // Attach event listeners to buttons
  const openUserPopupBtn = document.getElementById("openUserPopup");
  if (openUserPopupBtn) {
    openUserPopupBtn.addEventListener("click", openUserPopup);
  }

  // Close popup function
  function closeUserPopup() {
    document.getElementById("userPopup").style.display = "none";
  }

  // Attach event listener for closing popup
  const closeUserPopupBtn = document.getElementById("close-popup");
  if (closeUserPopupBtn) {
    closeUserPopupBtn.addEventListener("click", closeUserPopup);
  }

  // ✅ Flatpickr Initialization
  flatpickr("#dueDate, #editDueDate", { dateFormat: "Y-m-d" });
  flatpickr("#dueTime, #editDueTime", {
    enableTime: true,
    noCalendar: true,
    dateFormat: "H:i", // ✅ 24-hour format (HH:MM)
    time_24hr: true, // ✅ Forces 24-hour format, removes AM/PM
  });

  flatpickr("#followDueTime", {
    enableTime: true,
    noCalendar: true,
    dateFormat: "H:i", // ✅ 24-hour format (HH:MM)
    time_24hr: true, // ✅ Forces 24-hour format, removes AM/PM
  });

  // ✅ Fetch Tasks from API
  function fetchTasks(advancedSearchRequest = {criteriaList:[], operations:[]}) {
    fetch(`/api/fieldSearch/advancedSearch/Task?page=${currentPage}&size=${size}`,{
      method:"POST",
      body: JSON.stringify(advancedSearchRequest),
      headers:{
        "Content-Type":"application/json"
      }
    })
      .then((response) => response.json())
      .then((data) => {
        allTasks = data.data || [];
        totalPages = data.totalPages || 1; // Get total pages from API
        currentPage = data.currentPage || 1; // Get current page from API
        renderTasks(allTasks);
        updatePaginationUI();
      })
      .catch((error) => console.error("Error fetching tasks:", error));
  }

  document.getElementById("applyFilter").addEventListener("click", function () {
    currentPage = 1;
    fetchTasks(applyFilters()); // ✅ Apply both Status and User filters
  });

  document.getElementById("searchBar").addEventListener("input", function () {
    applySearchFilter();
  });

  function applySearchFilter(searchTerm) {
    if (!searchTerm) {
      applyFilters(); // ✅ If empty, fallback to applied filters
      return;
    }

    const advancedSearchRequest = {
      criteriaList:[],
      operations:[]
    }

    // Build criteriaList for advancedSearchRequest based on searchTerm
    if (searchTerm && searchTerm.trim() !== "") {
      advancedSearchRequest.criteriaList = [
      {
        key: "taskName",
        value: searchTerm,
        operation: "contains"
      },
      {
        key: "status",
        value: searchTerm,
        operation: "contains"
      },
      {
        key: "assignedTo",
        value: searchTerm,
        operation: "contains"
      },
      {
        key: "lead.contactName",
        value: searchTerm,
        operation: "contains"
      }
      ];
      // Use OR operation between criteria
      advancedSearchRequest.operations = ["OR", "OR", "OR"];
    }
    // Fetch tasks using the advancedSearchRequest
    fetchTasks(advancedSearchRequest);
  }

  function applyFilters() {

    const advancedSearchRequest = {
      criteriaList:[],
      operations:[]
    }
    const showOpen = document.getElementById("statusOpen").checked;
    const showOverdue = document.getElementById("statusOverdue").checked;
    const showClosed = document.getElementById("statusClosed").checked;
    
    if(showOpen || showOverdue || showClosed){
    advancedSearchRequest.criteriaList.push({
      key: "status",
      value: showOpen ? "OPEN" : showOverdue ? "OVERDUE" : showClosed ? "CLOSED" : "",
      operation: "equals"
    });
    advancedSearchRequest.operations.push("AND");
  }
    // ✅ Get selected users
    const selectedCheckboxes = document.querySelectorAll(
      ".user-checkbox:checked"
    );
    const selectedUsers = Array.from(selectedCheckboxes).map((checkbox) =>
      checkbox.value.trim()
    );
    if(selectedUsers.length > 0){
      advancedSearchRequest.criteriaList.push({
      key: "assignedTo",
      value: selectedUsers.join(","),
      operation: "equals"
    });
    advancedSearchRequest.operations.push("AND");
    }
    // ✅ Get selected date range
    const dateFilter = document.getElementById("dateFilter").value;
    const startDate = document.getElementById("startDate").value;
    const endDate = document.getElementById("endDate").value;

    if(dateFilter && dateFilter !== "all"){
      let value = dateFilter;
      if(dateFilter === "Custom" && startDate && endDate){
        value = JSON.stringify({
          startDate,
          endDate
        });
      }
      advancedSearchRequest.criteriaList.push({
      key: "createdTime",
      value: value,
      operation: "date"
    });
    advancedSearchRequest.operations.push("AND");
    }
    // console.log(
    //   "Selected Filters -> Status:",
    //   { showOpen, showOverdue, showClosed },
    //   "Users:",
    //   selectedUsers,
    //   "Date Filter:",
    //   dateFilter,
    //   "Start:",
    //   startDate,
    //   "End:",
    //   endDate
    // );

    // const today = moment().format("YYYY-MM-DD");
    // const yesterday = moment().subtract(1, "days").format("YYYY-MM-DD");
    // const sevenDaysAgo = moment().subtract(7, "days").format("YYYY-MM-DD");
    // const sevenDaysLater = moment().add(7, "days").format("YYYY-MM-DD");

    // const filteredTasks = allTasks.filter((task) => {
    //   let assignedUser = task.assignedTo
    //     ? task.assignedTo.toString().trim()
    //     : "";
    //   let taskDueDate = task.dueDate
    //     ? moment(task.dueDate).format("YYYY-MM-DD")
    //     : null;

    //   console.log(
    //     `Checking Task ${task.taskId} -> Due Date: '${taskDueDate}', Assigned To: '${assignedUser}'`
    //   );

    //   // ✅ Match Status
    //   const statusMatch =
    //     (task.status.toLowerCase() === "open" && showOpen) ||
    //     (task.status.toLowerCase() === "overdue" && showOverdue) ||
    //     (task.status.toLowerCase() === "closed" && showClosed);

    //   // ✅ Match User
    //   const userMatch =
    //     selectedUsers.length === 0 || selectedUsers.includes(assignedUser);

    //   // ✅ Match Date
    //   let dateMatch = true;
    //   if (dateFilter === "today") {
    //     dateMatch = taskDueDate === today;
    //   } else if (dateFilter === "yesterday") {
    //     dateMatch = taskDueDate === yesterday;
    //   } else if (dateFilter === "last7days") {
    //     dateMatch = taskDueDate >= sevenDaysAgo && taskDueDate <= today;
    //   } else if (dateFilter === "next7days") {
    //     dateMatch = taskDueDate >= today && taskDueDate <= sevenDaysLater;
    //   } else if (dateFilter === "custom" && startDate && endDate) {
    //     dateMatch = taskDueDate >= startDate && taskDueDate <= endDate;
    //   }

    //   console.log(
    //     `Task ${task.taskId} -> Status Match: ${statusMatch}, User Match: ${userMatch}, Date Match: ${dateMatch}`
    //   );

    //   return statusMatch && userMatch && dateMatch;
    // });

    // console.log("Filtered Tasks After Apply:", filteredTasks);
    // renderTasks(filteredTasks);
    return advancedSearchRequest;
  }

  document.getElementById("dateFilter").addEventListener("change", function () {
    if (this.value === "custom") {
      document.getElementById("dateRange").style.display = "block";
    } else {
      document.getElementById("dateRange").style.display = "none";
    }
  });

  // ✅ Function to Open Edit Task Form
  function openEditTaskForm(task) {
    editingTaskId = task.taskId;
    document.getElementById("editTaskName").value = task.taskName;
    document.getElementById("editAssignedTo").value = task.assignedTo;
    document.getElementById("editRelatedTo").value = task.lead.leadOwner;
    document.getElementById("editFieldExecutive").value = task.fieldExecutive || ""; 
    document
      .getElementById("editRelatedTo")
      .setAttribute("data-lead-id", task.lead.leadId);
    document.getElementById("changeStatus").value = task.status;
    document.getElementById("editComment").value = task.comments || "";
    document.getElementById("car").value = task.car || "";
    // ✅ Extract Date and Time separately
    if (task.dueDate) {
      let [datePart, timePart] = task.dueDate.split("T"); // Splitting at "T"
      document.getElementById("editDueDate").value = datePart; // ✅ Store date
      document.getElementById("editDueTime").value = timePart
        ? timePart.slice(0, 5)
        : ""; // ✅ Store time as HH:MM
    } else {
      document.getElementById("editDueDate").value = "";
      document.getElementById("editDueTime").value = "";
    }

    editTaskFormContainer.style.display = "block";
  }

  // ✅ Attach Edit Button Event
  document.addEventListener("click", function (event) {
    if (event.target.classList.contains("edit-task")) {
      event.preventDefault();
      const taskId = event.target.getAttribute("data-task-id");
      fetch(`/api/tasks/${taskId}`, {
        headers: {
          "Content-Type": "application/json",
        },
      })
        .then((response) => response.json())
        .then(openEditTaskForm)
        .catch((error) => console.error("Error fetching task data:", error));
    }
  });

  document
    .getElementById("updateTask")
    .addEventListener("click", async function () {
      if (!editingTaskId) {
        console.error("❌ No task ID found for editing!");
        return;
      }

      // ✅ Get values from input fields
      const taskName = document.getElementById("editTaskName").value.trim();
      const assignedTo = document.getElementById("editAssignedTo").value.trim();
      const assignedToEmail = document.getElementById("editAssignedTo").dataset["userEmail"];
      const fieldExecutive = document.getElementById("editFieldExecutive").value.trim();
      const fieldExecutiveEmail = document.getElementById("editFieldExecutive").dataset["userEmail"];
      const dueDate = formatDateTimeForBackend();
      const dueTime = document.getElementById("editDueTime").value.trim();
      const leadId = document
        .getElementById("editRelatedTo")
        .getAttribute("data-lead-id")
        .trim();
      const status = document.getElementById("changeStatus").value.trim();
      const comment = document.getElementById("editComment").value.trim();
      const car = document.getElementById("car").value.trim();
      let image = null;
      if (status === "SITEVISITCLOSED") {
        const imageInput = document.getElementById("uploadImage");
        if (imageInput && imageInput.files.length > 0) {
          const file = imageInput.files[0];
          image = Array.from(new Uint8Array(await file.arrayBuffer())); // Convert file to byte array
          // const reader = new FileReader();
          // reader.onloadend = function () {
          // 	try {

          //   image = Array.from(new Uint8Array(reader.result)); // Convert to byte array
          //   console.log("Image converted to base64:", image);
          // 	} catch (error) {
          // 		console.error("Error converting image to base64:", error);
          // 	}
          // };
          // reader.readAsDataURL(file); // Read file as Data URL
        }
      }
      // ✅ Validate required fields
      if (!taskName || !assignedTo) {
        alert("Task Name and Assigned User are required!");
        return;
      }

      // ✅ First fetch lead details
      fetch(`/api/leads/${leadId}`)
        .then((response) => {
          if (!response.ok) {
            throw new Error(`Lead not found for ID: ${leadId}`);
          }
          return response.json();
        })
        .then((lead) => {
          console.log("🔹 Fetched Lead:", lead);

          // ✅ Create updated task object with full lead details
          const updatedTask = {
            taskId: editingTaskId,
            taskName: taskName,
            assignedTo: assignedTo,
            assignedToEmail: assignedToEmail, // ✅ Include email
            dueDate: dueDate,
            lead: lead, // ✅ Set the full lead object
            status: status || "OPEN",
            comments: comment,
            car: car,
            siteVisitImage: image,
            fieldExecutive: fieldExecutive,
            fieldExecutiveEmail: fieldExecutiveEmail
          };

          console.log("📤 Sending Updated Task:", updatedTask);

          // ✅ Send PUT request to update the task
          return fetch(`/api/tasks/${editingTaskId}`, {
            method: "PUT",
            headers: {
              "Content-Type": "application/json",
            },
            body: JSON.stringify(updatedTask),
          });
        })
        .then((response) => {
          if (!response.ok) {
            return response.text().then((err) => {
              throw new Error("Backend Error: " + err);
            });
          }
          return response.json();
        })
        .then((data) => {
          console.log("✅ Task Updated Successfully:", data);
          alert("Task updated successfully!");
          closeEditTaskForm();
          fetchTasks(); // Refresh the task list
        })
        .catch((error) => {
          // console.error("❌ Error Updating Task:", error);
          alert("Failed to update task: " + error.message);
          closeEditTaskForm();
        });
    });

  function closeEditTaskForm() {
    const editTaskFormContainer = document.getElementById(
      "editTaskFormContainer"
    );
    if (editTaskFormContainer) {
      editTaskFormContainer.style.display = "none";
    } else {
      console.error("❌ Edit Task Form container not found!");
    }
  }

  // Make sure this function is globally accessible
  window.closeEditTaskForm = closeEditTaskForm;

  // ✅ Helper function to format date and time for the backend
  function formatDateTimeForBackend() {
    const dueDate = document.getElementById("editDueDate").value.trim();
    const dueTime =
      document.getElementById("editDueTime").value.trim() || "00:00";

    if (!dueDate) return null;

    return `${dueDate}T${dueTime}:00`; // ✅ Format: YYYY-MM-DDTHH:mm:00
  }

  document.getElementById("saveTask").addEventListener("click", function () {
    // ✅ Get v alues from input fields
    const taskName = document.getElementById("taskName").value.trim();
    const assignedTo = document.getElementById("assignedTo").value.trim();
    const assignedToEmail = document.getElementById("assignedTo").dataset["userEmail"];
    const fieldExecutive = document.getElementById("fieldExecutive").value.trim();
    const fieldExecutiveEmail = document.getElementById("fieldExecutive").dataset["userEmail"];
    const dueDate = document.getElementById("dueDate").value.trim();
    const dueTime = document.getElementById("dueTime").value.trim();
    const leadId = document
      .getElementById("relatedTo")
      .getAttribute("data-lead-id")
      .trim(); // relatedTo contains leadId
    console.log(leadId);

    // ✅ Validate required fields
    if (!taskName || !assignedTo) {
      alert("Task Name and Assigned User are required!");
      return;
    }

    // ✅ Format due date & time properly (if both exist)
    let dueDateTime = null;
    if (dueDate) {
      dueDateTime = dueTime
        ? `${dueDate}T${dueTime}:00`
        : `${dueDate}T00:00:00`;
    }

    // ✅ Fetch lead details first
    fetch(`/api/leads/${leadId}`)
      .then((response) => {
        if (!response.ok) {
          throw new Error(`Lead not found for ID: ${leadId}`);
        }
        return response.json();
      })
      .then((lead) => {
        console.log("🔹 Fetched Lead:", lead);

        // ✅ Create task object with full lead details
        const newTask = {
          taskName: taskName,
          assignedTo: assignedTo,
          dueDate: dueDateTime,
          assignedToEmail,
          lead: lead, // ✅ Set the full lead object
          status: "OPEN", // Default status for new tasks
          comments: "", // Empty comments field initially
          description: "",
          fieldExecutive: fieldExecutive,
          fieldExecutiveEmail: fieldExecutiveEmail
        };

        console.log("📤 Sending New Task:", newTask);

        // ✅ Send data to backend
        return fetch("/api/tasks", {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify(newTask),
        });
      })
      .then((response) => {
        if (!response.ok) {
          return response.json().then((err) => {
            console.error("❌ Backend Response Error:", err);
            throw new Error("Backend Error: " + JSON.stringify(err));
          });
        }
        return response.json();
      })
      .then((data) => {
        console.log("✅ Task Created Successfully:", data);
        alert("Task successfully created!");

        // ✅ Close the form and refresh tasks
        document.getElementById("taskFormContainer").style.display = "none";
        fetchTasks(); // Refresh the task list
      })
      .catch((error) => {
        console.error("❌ Error Creating Task:", error);
        alert("Failed to create task.");
      });
  });

  // ✅ Custom Date Picker for Sidebar
  const dateFilter = document.getElementById("dateFilter");
  const dateRange = document.getElementById("dateRange");
  const startDate = document.getElementById("startDate");
  const endDate = document.getElementById("endDate");

  dateFilter.addEventListener("change", function () {
    if (this.value === "custom") {
      dateRange.style.display = "block";
    } else {
      dateRange.style.display = "none";
    }
  });

  document.getElementById("task-list").addEventListener("click", function(event) {
    // Check if the clicked element is a delete button
    if (event.target.classList.contains("delete-task-btn")) {
        const taskId = event.target.getAttribute("data-task-id");
        
        // Use a confirmation dialog to prevent accidental deletion
        if (confirm("Are you sure you want to delete this site visit? This action cannot be undone.")) {
            // Call the DELETE API endpoint
            fetch(`/api/tasks/${taskId}`, { // Note: Corrected API path from 'tasls' to 'tasks'
                method: "DELETE",
            })
            .then(response => {
                if (response.ok) {
                    alert("Site visit deleted successfully.");
                    fetchTasks(); // Refresh the list to show the change
                } else {
                    // Attempt to read and throw an error message from the server
                    return response.text().then(text => { 
                        throw new Error(text || "Failed to delete the site visit."); 
                    });
                }
            })
            .catch(error => {
                console.error("Error deleting task:", error);
                alert(`An error occurred: ${error.message}`);
            });
        }
    }
  });

  flatpickr("#startDate", { dateFormat: "Y-m-d" });
  flatpickr("#endDate", { dateFormat: "Y-m-d" });
  flatpickr("#followDueTime", {
    enableTime: true,
    noCalendar: true,
    dateFormat: "H:i", // ✅ 24-hour format (HH:MM)
    time_24hr: true, // ✅ Enforce 24-hour format
  });

  // ✅ Render Task List
  // ✅ Modify renderTasks to Disable Closed Tasks
  function renderTasks(tasks) {
    const taskList = document.getElementById("task-list");
    taskList.innerHTML = "";
    if(tasks.length === 0){
      taskList.innerHTML = "<p>No tasks found.</p>";
      return;
    }
    tasks.forEach((task) => {
      let taskElement = document.createElement("div");
      taskElement.classList.add("task-item");
      taskElement.setAttribute("data-task-id", task.taskId);

      let isClosed =
        task.status.toLowerCase() === "closed" ||
        task.status.toLowerCase() === "rejected"; // ✅ Check if task is closed

    
      taskElement.innerHTML = `
			<div class="task-wrapper">
				<input type="checkbox" class="task-checkbox" data-task-id="${task.taskId}" ${
        isClosed ? "disabled" : ""
      }>
				<div class="task-content">
					<div class="task-title">${task.taskName}</div>
					<div class="task-lead">Leads: <a href="#">${
            task.lead?.contactName || "N/A"
          }</a></div>
					<div class="task-meta">
						Due On: ${task.dueDate ? moment(task.dueDate).format("YYYY-MM-DD") : "N/A"} | 
						Comments: ${task.comments ? task.comments : "None"} | 
						Status: ${task.status || "Unknown"} |
            Created By: ${task.createdBy || "Unknown"} |
            FieldExecutive: ${task.fieldExecutive || "N/A"}
					</div>
				</div>
				<div class="task-actions vertical-align">
					<div class="action-row" title="${!isClosed ? "Edit" : ""}">
						${
              !isClosed
                ? `<a href="#" class="edit-task" data-task-id="${task.taskId}">Edit</a>`
                : ""
            }
					</div>
					<div class="action-row" title="View Map">
						<button class="view-map-btn" data-task-id="${task.taskId}">View Map</button>
					</div>
                    <div class="action-row" title="${!isClosed ? 'Delete' : ''}">
                        ${!isClosed ? `<button class="delete-task-btn" data-task-id="${task.taskId}">🗑️</button>` : ''}
                    </div>
					<div class="action-row" title="${task.assignedTo || "No Owner"}">
						<span class="lead-owner">${task.assignedTo || "No Owner"}</span>
					</div>
				</div>
			</div>
		`;
        

      // Add event listener for the "View Map" button
      const viewMapBtn = taskElement.querySelector(".view-map-btn");
      viewMapBtn.addEventListener("click", function () {
        openTaskTransitionPopup(task.taskId);
      });

      taskList.appendChild(taskElement);

      if (!isClosed) {
        let checkbox = taskElement.querySelector(".task-checkbox");
        checkbox.addEventListener("change", function () {
          if (this.checked) {
            openCompletionPopup(task.taskId, taskElement);
          }
        });
      }
    });
  }

  // ✅ Fetch Users and Populate Sidebar
  function fetchUsers() {
    fetch("/api/getUsers")
      .then((response) => response.json())
      .then((users) => {
        const userListContainer = document.querySelector(".user-list");
        userListContainer.innerHTML = ""; // ✅ Clear previous list

        users.forEach((user) => {
          let userLabel = document.createElement("label");

          // ✅ Ensure correct value
          userLabel.innerHTML = `<input type="checkbox" class="user-checkbox" value="${user.username.trim()}"> ${
            user.username
          }`;
          userListContainer.appendChild(userLabel);
        });

        console.log(
          "User Checkboxes Added:",
          document.querySelectorAll(".user-checkbox")
        );

        setupUserSelection();
      })
      .catch((error) => console.error("Error fetching users:", error));
  }

  // ✅ Setup "Select All / Deselect All" Functionality
  function setupUserSelection() {
    const selectAllCheckbox = document.getElementById("selectAllUsers");
    const userCheckboxes = document.querySelectorAll(".user-checkbox");

    console.log("User Checkboxes Found in setupUserSelection:", userCheckboxes);

    if (userCheckboxes.length === 0) {
      console.warn(
        "❌ No user checkboxes found. setupUserSelection() is running too early!"
      );
      return;
    }

    selectAllCheckbox.addEventListener("change", function () {
      userCheckboxes.forEach((checkbox) => (checkbox.checked = this.checked));
      selectAllCheckbox.nextSibling.textContent = this.checked
        ? "Deselect All"
        : "Select All";
    });

    userCheckboxes.forEach((checkbox) => {
      checkbox.addEventListener("change", function () {
        let allChecked = [...userCheckboxes].every((cb) => cb.checked);
        selectAllCheckbox.checked = allChecked;
        selectAllCheckbox.nextSibling.textContent = allChecked
          ? "Deselect All"
          : "Select All";
      });
    });
  }
  // ✅ Call fetchUsers() when the page loads
  fetchUsers();

  // ✅ Open Completion Popup
  function openCompletionPopup(taskId, taskElement) {
    const popup = document.getElementById("completionPopup");
    const rect = taskElement.getBoundingClientRect();

    if (sidebar.classList.contains("collapsed")) {
      popup.style.top = `250px`;
      popup.style.left = `500px`;
      popup.style.display = "flex";
    } else {
      popup.style.top = `250px`;
      popup.style.left = `700px`;
      popup.style.display = "flex";
    }

    document
      .querySelector(".completion-complete-btn")
      .setAttribute("data-task-id", taskId);
    document
      .querySelector(".completion-followup-btn")
      .setAttribute("data-task-id", taskId);
  }

  // ✅ Function to mark task as CLOSED with remarks
  function completeTask() {
    const taskId = document
      .querySelector(".completion-complete-btn")
      .getAttribute("data-task-id");

    if (!taskId) {
      console.error("❌ Task ID is missing!");
      return;
    }

    // ✅ Get remarks from the textarea field
    const remarksField = document.getElementById("remarks");
    const remarks = remarksField ? remarksField.value.trim() : "";

    // Fetch the existing task to preserve other fields
    fetch(`/api/tasks/${taskId}`)
      .then((response) => {
        if (!response.ok) throw new Error("Failed to fetch task details.");
        return response.json();
      })
      .then((existingTask) => {
        console.log("🔹 Existing Task Data:", existingTask);

        const updatedTask = {
          ...existingTask, // ✅ Keep other fields unchanged
          status: "CLOSED", // ✅ Update status to CLOSED
          comments: remarks || existingTask.comments, // ✅ Update comments if provided
        };

        // ✅ Send updated task to backend
        return fetch(`/api/tasks/${taskId}`, {
          method: "PUT",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify(updatedTask),
        });
      })
      .then((response) => {
        if (!response.ok) {
          return response.json().then((err) => {
            console.error("❌ Backend Response Error:", err);
            throw new Error("Backend Error: " + JSON.stringify(err));
          });
        }
        return response.json();
      })
      .then((data) => {
        console.log("✅ Task Marked as CLOSED with Remarks:", data);
        alert("Task successfully marked as CLOSED!");
        closeCompletionPopup();
        fetchTasks(); // ✅ Refresh task list
      })
      .catch((error) => {
        console.error("❌ Error Closing Task:", error);
        alert("Failed to close the task.");
      });
  }

  // ✅ Attach event listener when DOM is fully loaded
  // ✅ Attach event listener when DOM is fully loaded
  document.addEventListener("click", function (event) {
    if (event.target.classList.contains("completion-complete-btn")) {
      console.log("✅ Complete button clicked!");
      completeTask();
    }
  });

  function closeCompletionPopup() {
    completionPopup.style.display = "none";

    // ✅ Uncheck the checkbox
    let checkedCheckbox = document.querySelector(".task-checkbox:checked");
    if (checkedCheckbox) {
      checkedCheckbox.checked = false;
    }
  }
  closeCompletionBtn.addEventListener("click", closeCompletionPopup);

  function openFollowOnTaskForm(taskElement) {
    closeCompletionPopup();

    if (!taskElement) {
      console.error("❌ Task item not found!");
      return;
    }

    followOnTaskForm.style.display = "block";
    const rect = taskElement.getBoundingClientRect();

    if (sidebar.classList.contains("collapsed")) {
      followOnTaskForm.style.top = `150px`;
      followOnTaskForm.style.left = `500px`;
    } else {
      followOnTaskForm.style.top = `200px`;
      followOnTaskForm.style.left = `700px`;
    }

    // ✅ Store Task ID inside the form
    const taskId = taskElement.getAttribute("data-task-id");
    document
      .getElementById("followOnTaskForm")
      .setAttribute("data-task-id", taskId);

    // ✅ Extract assigned user correctly
    const assignedUserElement = taskElement.querySelector(".lead-owner");
    const taskNameElement = taskElement.querySelector(".task-title");
    const taskMetaElement = taskElement.querySelector(".task-meta");
    console.log(assignedUserElement.innerText.trim());

    setTimeout(() => {
      document.getElementById("followAssignedTo").value = assignedUserElement
        ? assignedUserElement.innerText.trim()
        : "N/A";
      document.getElementById("followTaskName").value = taskNameElement
        ? taskNameElement.innerText.trim()
        : "";

      const dueDateField = document.getElementById("followDueDate");
      const dueTimeField = document.getElementById("followDueTime");

      let dueDateText = "";
      let dueTimeText = "00:00"; // Default to midnight (HH:mm)

      if (taskMetaElement.innerText.includes("Due On: ")) {
        let dueDateTimeRaw = taskMetaElement.innerText
          .split("Due On: ")[1]
          ?.split(" |")[0];

        if (dueDateTimeRaw.includes("T")) {
          let [datePart, timePart] = dueDateTimeRaw.split("T");
          dueDateText = datePart.trim();

          if (timePart) {
            let [hour, minute] = timePart.trim().split(":").slice(0, 2); // Extract HH:mm only
            hour = hour.padStart(2, "0"); // Ensure 2-digit hour
            minute = minute.padStart(2, "0"); // Ensure 2-digit minute
            dueTimeText = `${hour}:${minute}`;
          }
        } else {
          dueDateText = dueDateTimeRaw.trim();
        }
      }

      dueDateField.value = dueDateText;
      dueTimeField.value = dueTimeText; // Ensure format HH:mm in 24-hour

      // ✅ Reinitialize Flatpickr to apply changes
      flatpickr("#followDueTime", {
        enableTime: true,
        noCalendar: true,
        dateFormat: "H:i", // ✅ 24-hour format
        time_24hr: true, // ✅ Removes AM/PM
      });
      flatpickr("#followDueDate", { dateFormat: "Y-m-d" }); // Enforces YYYY-MM-DD format
    }, 300);
  }

  function saveFollowOnTask() {
    const assignedTo = document.getElementById("followAssignedTo").value.trim();
    console.log(assignedTo);
    const taskName = document.getElementById("followTaskName").value.trim();
    const dueDate = document.getElementById("followDueDate").value.trim();
    const dueTime = document.getElementById("followDueTime").value.trim();
    const taskId = document
      .getElementById("followOnTaskForm")
      .getAttribute("data-task-id");

    if (!taskId) {
      console.error("❌ Task ID is missing for the follow-on task!");
      return;
    }

    if (!taskName || !assignedTo) {
      alert("Task Name and Assigned User are required!");
      return;
    }

    // ✅ Ensure correct time format
    let dueDateTime = null;
    if (dueDate) {
      if (dueTime && dueTime !== "N/A") {
        // ✅ Convert dueTime to correct format
        let parsedTime = moment(dueTime, ["HH:mm"]).format("HH:mm:ss");
        dueDateTime = `${moment(dueDate, "YYYY-MM-DD").format(
          "YYYY-MM-DD"
        )}T${parsedTime}`;
      } else {
        dueDateTime = `${moment(dueDate, "YYYY-MM-DD").format(
          "YYYY-MM-DD"
        )}T00:00:00`; // Default midnight
      }
    }

    // ✅ Fetch Existing Task to Preserve Lead ID
    fetch(`/api/tasks/${taskId}`)
      .then((response) => response.json())
      .then((existingTask) => {
        console.log("Fetched Existing Task:", existingTask);

        const followOnTask = {
          taskId: existingTask.taskId,
          taskName: taskName,
          description: existingTask.description, // ✅ Keep original description
          status: "OVERDUE",
          dueDate: dueDateTime,
          assignedTo: assignedTo,
          lead: existingTask.lead ? { leadId: existingTask.lead.leadId } : null, // ✅ Preserve Lead ID
          comments: "Follow-up task",
        };

        console.log("Updating Follow-On Task:", followOnTask);

        // ✅ Send PUT Request to Backend
        return fetch(`/api/tasks/${taskId}	`, {
          method: "PUT",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify(followOnTask),
        });
      })
      .then((response) => {
        if (!response.ok) {
          return response.json().then((err) => {
            console.error("❌ Backend Response Error:", err);
            throw new Error("Backend Error: " + JSON.stringify(err));
          });
        }
        return response.json();
      })
      .then((data) => {
        console.log("Task Updated Successfully:", data);
        alert("Follow-On Task Updated Successfully!");
        closeFollowOnTaskForm();
        fetchTasks();
      })
      .catch((error) => {
        console.error("❌ Error Updating Task:", error);
        alert("Failed to update Follow-On Task.");
      });
  }

  // ✅ Attach function to window (Fixes the "not defined" error)
  window.saveFollowOnTask = saveFollowOnTask;

  // ✅ Attach Event Listener for "Create Follow-Up"
  document.addEventListener("click", function (event) {
    if (event.target.classList.contains("completion-followup-btn")) {
      const taskId = event.target.getAttribute("data-task-id");
      const taskElement = document.querySelector(
        `.task-item[data-task-id="${taskId}"]`
      );

      if (taskElement) {
        openFollowOnTaskForm(taskElement);
      } else {
        console.error("Task item not found!");
      }
    }
  });
  // ✅ Function to Close the Follow-On Task Form
  function closeFollowOnTaskForm() {
    followOnTaskForm.style.display = "none";
  }
  // ✅ Attach function to `window` to make it accessible in HTML
  window.closeFollowOnTaskForm = closeFollowOnTaskForm;

  function closeRelatedPopup() {
    const relatedPopup = document.getElementById("relatedPopup");
    if (relatedPopup) {
      relatedPopup.style.display = "none";
    } else {
      console.error("❌ relatedPopup element not found!");
    }
  }

  // Make sure this function is accessible globally
  window.closeRelatedPopup = closeRelatedPopup;

  // ✅ Attach Flatpickr to Follow-On Task Form
  flatpickr("#followDueDate", { dateFormat: "d-M-Y" });
  flatpickr("#followDueTime", {
    enableTime: true,
    noCalendar: true,
    dateFormat: "h:i K",
  });

  // ... your existing code for follow-on tasks etc. ...

  // ✅ Function to update the pagination controls UI
  function updatePaginationUI() {
    const pageInfo = document.getElementById("page-info");
    const prevBtn = document.getElementById("prev-page-btn");
    const nextBtn = document.getElementById("next-page-btn");

    if (pageInfo && prevBtn && nextBtn) {
        pageInfo.textContent = `Page ${currentPage} of ${totalPages}`;
        prevBtn.disabled = currentPage <= 1;
        nextBtn.disabled = currentPage >= totalPages;
    }
  }

  // ✅ Event Listeners for Pagination Controls
  document.getElementById("prev-page-btn").addEventListener("click", () => {
    if (currentPage > 1) {
        currentPage--;
        fetchTasks(applyFilters()); // Re-fetch data for the new page
    }
  });

  document.getElementById("next-page-btn").addEventListener("click", () => {
    if (currentPage < totalPages) {
        currentPage++;
        fetchTasks(applyFilters()); // Re-fetch data for the new page
    }
  });

  document.getElementById("pageSizeSelector").addEventListener("change", (e) => {
    size = parseInt(e.target.value, 10);
    currentPage = 1; // Reset to the first page when size changes
    fetchTasks(applyFilters());
  });

  fetchTasks(); // This should be the last line in the DOMContentLoaded listener
});

// Function to open the Task Transition Popup
function openTaskTransitionPopup(taskId) {
  fetch(`/api/tasks/taskTransition/${taskId}`)
    .then((response) => response.json())
    .then((data) => {
      const flowContainer = document.getElementById("taskTransitionFlow");
      flowContainer.innerHTML = ""; // Clear previous content

      // Generate the flow chart
      data.forEach((transition, index) => {
        const transitionDiv = document.createElement("div");
        transitionDiv.style.display = "flex";
        transitionDiv.style.alignItems = "center";
        transitionDiv.style.marginBottom = "10px";

        // Add transition details
        transitionDiv.innerHTML = `
      <div style="flex: 1; padding: 10px; border: 1px solid #ddd; border-radius: 5px; background: #f9f9f9;">
        <strong>Name:</strong> ${transition.taskName}<br>
        <strong>Status:</strong> ${transition.status}<br>
        <strong>Assigned To:</strong> ${transition.assignedTo}<br>
        <strong>Car :</strong> ${transition.car ? transition.car : "NA"}<br>
        <strong>Comments :</strong> ${
          transition.comments ? transition.comments : "NA"
        }<br>
        <strong>Modified Time:</strong> ${new Date(
          transition.modifiedTime
        ).toLocaleString()}<br>
        <strong>Site Visit Image:</strong> ${
          transition.siteVisitImage
            ? `<div>
                 <img src="data:image/png;base64,${transition.siteVisitImage}" alt="Site Visit Image" style="max-width: 100%; height: auto; margin-top: 10px; border: 1px solid #ccc; border-radius: 5px;">
                 <br>
                 <a href="data:image/png;base64,${transition.siteVisitImage}" download="site-visit-image-${transition.taskName}.png" style="display: inline-block; margin-top: 10px; color: #007bff; text-decoration: none;">Download Image</a>
               </div>`
            : "NA"
        }
        <strong>Field Executive:</strong> ${transition.fieldExecutive || " NA"}<br>
      </div>
    `;

        // Add arrow between transitions
        if (index < data.length - 1) {
          const arrowDiv = document.createElement("div");
          arrowDiv.style.margin = "0 10px";
          arrowDiv.innerHTML = "➡️";
          transitionDiv.appendChild(arrowDiv);
        }

        flowContainer.appendChild(transitionDiv);
      });

      document.getElementById("taskTransitionPopup").style.display = "flex";
    })
    .catch((error) => {
      console.error("Error fetching task transition data:", error);
    });
}

// Function to close the Task Transition Popup
function closeTaskTransitionPopup() {
  document.getElementById("taskTransitionPopup").style.display = "none";
}

function changeStatus(changeStatus) {
  const imageUploadGroup = document.getElementById("imageUploadGroup");
  const uploadImage = document.getElementById("uploadImage");

  if (changeStatus.value === "SITEVISITCLOSED") {
    imageUploadGroup.style.display = "block";
    uploadImage.setAttribute("required", "required");
  } else {
    imageUploadGroup.style.display = "none";
    uploadImage.removeAttribute("required");
  }
}

function closeRelatedListContainer() {
  const relatedListContainer = document.getElementById("relatedListContainer");
  relatedListContainer.style.display = "none";
  const iframe = relatedListContainer.querySelector("#leads-site-visit");
  if (iframe) {
    iframe.remove(); // Remove the iframe when closing
  }
}

// Listen for messages from users.html
window.addEventListener(
  "message",
  function (event) {
    if (event.data.leadOwner)
      if (
        document.getElementById("taskFormContainer").style.display === "block"
      ) {
        document
          .getElementById("relatedTo")
          .setAttribute("data-lead-id", event.data.leadId);
        document.getElementById("relatedTo").value = event.data.leadOwner;
        document.getElementById("relatedTo").dispatchEvent(new Event("input"));
      } else if (
        document
          .getElementById("leads-site-visit")
          .getAttribute("editingTaskId")
      ) {
        document.getElementById("editRelatedTo").value = event.data.leadOwner;
        document
          .getElementById("editRelatedTo")
          .setAttribute("data-lead-id", event.data.leadId);
        document
          .getElementById("editRelatedTo")
          .dispatchEvent(new Event("input"));
      }
    document.getElementById("relatedListContainer").style.display = "none";
  },
  false
);
