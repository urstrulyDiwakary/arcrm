function toggleDropdown(event) {
  let dropdown = event.target.closest(".icon-container").previousElementSibling;
  dropdown.focus();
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

function editUser() {
  document.querySelector('input[name="name"]').disabled = false;
  document.querySelector('input[name="email"]').disabled = false;
  document.querySelector('input[name="mobile"]').disabled = false;
  document.querySelector('select[name="userStatus"]').disabled = false;
  document.querySelector('select[name="profile"]').disabled = false;
  document.querySelector('select[name="loginAllowed"]').disabled = false;
  document.querySelector('input[name="reportingTo"]').disabled = false;
  document.querySelector('input[name="password"]').disabled = false;
  document.querySelector('select[name="gender"]').disabled = false;
}
// Function to save user data
async function adduser(event) {
  // event.preventDefault(); // Prevent default form submission
  const name = document.querySelector('input[name="name"]').value.trim();
  const mobile = document.querySelector('input[name="mobile"]').value.trim();
  const selectedUser = JSON.parse(localStorage.getItem("selectedUser"));
  // Generate userId using name and mobile
  const userId = selectedUser
    ? selectedUser.userid
    : `${name.replace(/\s+/g, "").toLowerCase()}_${mobile}`;
  const form = document.getElementById("userForm");
  const jsonData = {
    username: name,
    email: document.querySelector('input[name="email"]').value,
    mobile: mobile,
    userStatus: document.querySelector('select[name="userStatus"]').value,
    profile: document.querySelector('select[name="profile"]').value,
    loginAllowed: document.querySelector('select[name="loginAllowed"]').value,
    reportingTo: document.querySelector('input[name="reportingTo"]').value,
    password: document.querySelector('input[name="password"]').value,
    userid: userId,
    isLocked: false,
    gender: document.querySelector('select[name="gender"]').value,
  };

  try {
    const response = await fetch("/api/adduser", {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(jsonData),
    });

    if (response.ok) {
      document.getElementsByClassName("message-popup-div")[0].style.display =
        "block"; // Hide the form after submission
      form.reset(); // Clear the form
    } else {
      const messagePopupDiv =
        document.getElementsByClassName("message-popup-div")[0];
      messagePopupDiv.style.display = "block"; // Hide the form after submission
      messagePopupDiv.querySelector(".title").innerText = "ERROR";
      messagePopupDiv.querySelector(".message").innerText =
        "User was not saved, please try again later.";
      messagePopupDiv.querySelector(".icon").innerHTML =
        '<i class="fas fa-times" style="color: red; font-size: 24px;"></i>'; // Display error icon
    }
  } catch (error) {
    const messagePopupDiv =
      document.getElementsByClassName("message-popup-div")[0];
    messagePopupDiv.style.display = "block"; // Hide the form after submission
    messagePopupDiv.querySelector(".title").innerText = "ERROR";
    messagePopupDiv.querySelector(".message").innerText =
      "User was not saved, please try again later.";
    messagePopupDiv.querySelector(".icon").innerHTML =
      '<i class="fas fa-times" style="color: red; font-size: 24px;"></i>'; // Display error icon
  }
  localStorage.removeItem("selectedUser"); // Clear selectedUser from localStorage
}

function closePopup() {
  document.getElementsByClassName("message-popup-div")[0].style.display =
    "none";
}

function togglePasswordVisibility() {
  const passwordInput = document.getElementById("passwordInput");
  const togglePasswordIcon = document.getElementById("togglePasswordIcon");
  if (passwordInput.type === "password") {
    passwordInput.type = "text";
    togglePasswordIcon.classList.remove("fa-eye");
    togglePasswordIcon.classList.add("fa-eye-slash");
  } else {
    passwordInput.type = "password";
    togglePasswordIcon.classList.remove("fa-eye-slash");
    togglePasswordIcon.classList.add("fa-eye");
  }
}
// Check if selectedUser is present in localStorage and render it on the UI
document.addEventListener("DOMContentLoaded", function () {
  const selectedUser = localStorage.getItem("selectedUser");
  if (selectedUser) {
    const user = JSON.parse(selectedUser);
    document.querySelector("#edit-button").style.display = "";
    document.querySelector('input[name="name"]').value = user.username || "";
    document.querySelector('input[name="name"]').disabled = true; // Disable the name field
    document.querySelector('input[name="email"]').value = user.email || "";
    document.querySelector('input[name="email"]').disabled = true; // Disable the email field
    document.querySelector('input[name="mobile"]').value = user.mobile || "";
    document.querySelector('input[name="mobile"]').disabled = true; // Disable the mobile field
    document.querySelector('select[name="userStatus"]').value =
      user.userStatus || "";
    document.querySelector('select[name="userStatus"]').disabled = true; // Disable the userStatus field
    document.querySelector('select[name="profile"]').value = user.profile || "";
    document.querySelector('select[name="profile"]').disabled = true; // Disable the profile field
    document.querySelector('select[name="loginAllowed"]').value =
      user.loginAllowed || "";
    document.querySelector('select[name="loginAllowed"]').disabled = true; // Disable the loginAllowed field
    document.querySelector('input[name="reportingTo"]').value =
      user.reportingTo || "";
    document.querySelector('input[name="reportingTo"]').disabled = true; // Disable the reportingTo field
    document.querySelector('input[name="password"]').disabled = true; // Disable the password field
    document.querySelector('select[name="gender"]').value = user.gender || ""; // Clear the password field
    document.querySelector('select[name="gender"]').disabled = true; // Disable the gender field
  }
});
// document.addEventListener("DOMContentLoaded", function () {
//             console.log("JavaScript Loaded Successfully!");

//             document.getElementById("userForm").addEventListener("submit", function (event) {
//                 event.preventDefault(); // Prevent page reload

//                 console.log("Save button clicked!");

//                 let userData = {
//                     userid: document.getElementById("userId").value,
//                     email: document.getElementById("email").value,
//                     username: document.getElementById("name").value,
//                     mobile: document.getElementById("mobile").value,
//                     password: document.getElementById("password").value,
//                     userStatus: document.getElementById("user_status").value,
//                     profile: document.getElementById("profile").value,
//                     loginAllowed: document.getElementById("login_allowed").value,
//                     reportingTo: document.getElementById("reporting_to").value
//                 };

//                 let apiUrl = "/api/saveUser";

//                 // Show alert before sending the request
//                 alert("User Data: " + JSON.stringify(userData));
//                 alert("API URL: " + apiUrl);

//                 console.log("Sending Data to Server:", userData);
//                 console.log("API URL: ", apiUrl);

//                 fetch(apiUrl, {
//                     method: "POST",
//                     headers: {
//                         "Content-Type": "application/json"
//                     },
//                     body: JSON.stringify(userData)
//                 })
//                 .then(response => {
//                     if (!response.ok) {
//                         throw new Error("Failed to save user. Server returned " + response.status);
//                     }
//                     return response.text();
//                 })
//                 .then(data => {
//                     console.log("User saved successfully:", data);

//                     alert("User saved successfully!");

//                     // Show success popup message
//                     let popup = document.getElementById("popup");
//                     popup.style.display = "block";

//                     // Hide popup after 3 seconds
//                     setTimeout(() => {
//                         popup.style.display = "none";
//                     }, 3000);

//                     // Reset form fields
//                     document.getElementById("userForm").reset();
//                 })
//                 .catch(error => {
//                     console.error("Error saving user:", error);
//                     alert("Error: " + error.message);

//                     // Show error popup message
//                     let errorPopup = document.getElementById("errorPopup");
//                     errorPopup.innerText = "❌ " + error.message;
//                     errorPopup.style.display = "block";

//                     // Hide error popup after 3 seconds
//                     setTimeout(() => {
//                         errorPopup.style.display = "none";
//                     }, 3000);
//                 });
//             });
//         });

function cancelAddUser() {
  parent.document.getElementById("usersContent").style.display = "block";
  parent.document.getElementById("accountContentFrame").src = "";
  parent.document.getElementById("accountContentFrame").style.display = "none";
  localStorage.removeItem("selectedUser"); // Clear selectedUser from localStorage
}

// Add these helper functions
function showLoading() {
  document.getElementById("loadingContainer").style.display = "flex";
}

function hideLoading() {
  document.getElementById("loadingContainer").style.display = "none";
}

function sendVerificationMail() {
  const emailId = document.querySelector('input[name="email"]').value.trim();

  if (!emailId) {
    alert("Email ID is required to send the verification mail.");
    return;
  }

  const jsonData = {
    assigneeEmail: emailId,
  };

  showLoading();
  fetch(`/api/auth/send-verification?email=${emailId}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    // body: JSON.stringify(jsonData),
  })
    .then((response) => {
      if (response.ok) {
        alert("Verification mail sent successfully!");
      } else {
        alert("Failed to send verification mail. Please try again.");
      }
    })
    .catch((error) => {
      console.error("Error sending verification mail:", error);
      alert("An error occurred while sending the verification mail.");
    })
    .finally(() => {
      hideLoading();
    });
}
