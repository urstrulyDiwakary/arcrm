function openMenu(e,reportId) {
  e.preventDefault();
  e.stopPropagation();
  const menu = document.querySelector(`#menu-${reportId}`);
  menu.style.display = menu.style.display === "none" ? "block" : "none";
}

async function fetchAndRenderReports() {
  try {
    const response = await fetch("/api/reports");
    if (!response.ok) {
      throw new Error("Failed to fetch reports");
    }
    const reports = await response.json();
    const container = document.querySelector("#reports-container");

    const sections = {};
    reports.forEach((report) => {
      if (!sections[report.reportFor]) {
        sections[report.reportFor] = [];
      }
      sections[report.reportFor].push(report);
    });

    Object.keys(sections).forEach((sectionType) => {
      const section = document.createElement("div");
      section.className = "section";

      const sectionTitle = document.createElement("div");
      sectionTitle.className = "section-title";
      sectionTitle.textContent = sectionType;
      section.appendChild(sectionTitle);

      const reportContainer = document.createElement("div");
      reportContainer.className = "report-container";

      sections[sectionType].forEach((report) => {
        const reportCard = document.createElement("div");
        reportCard.className = "report-card";
        reportCard.addEventListener("click", () => {
            if(report.reportEntity !== "user") {
            if(report.reportType=== "pivot") {
          window.location.href = `/generate_report.html?reportId=${report.reportId}&reportEntity=${report.reportEntity}`;
            }else{
                window.location.href = `/generate_report_normal.html?reportId=${report.reportId}&reportEntity=${report.reportEntity}`;
            }} else {
                window.location.href = `/generate_usage_report.html?reportId=${report.reportId}&reportEntity=${report.reportEntity}`;
            }
        });
        reportCard.innerHTML = `
                <div class="card-header">
                <h3>${report.reportName}</h3>
                <button class="edit-button">Edit</button>
                </div>
                <p>${report.reportDescription}</p>
                <div class="menu" style="display: none;" id="menu-${report.reportId}">
                <ul>
                    <li><a href="#" class='edit-link'>Edit</a></li>
                    <li><a href="/report_builder.html?reportId=${report.reportId}&reportEntity=${report.reportEntity}">Customize</a></li>
                    <li><a href="#" class='clone-link'>Clone</a></li>
                </ul>
                </div>
            `;
        reportCard
          .querySelector(".edit-button")
          .addEventListener("click", (e) => {
            e.stopPropagation();
            openMenu(e, report.reportId);
          });
        const editLink = reportCard.querySelector(".edit-link");
        editLink.addEventListener("click", (e) =>
          openEditOrCloneModal(e, editLink, report)
        );
        const cloneLink = reportCard.querySelector(".clone-link");
        cloneLink.addEventListener("click", (e) =>
          openEditOrCloneModal(e, cloneLink, report)
        );
        reportContainer.appendChild(reportCard);
      });

      section.appendChild(reportContainer);
      container.appendChild(section);
    });
  } catch (error) {
    console.error("Error fetching reports:", error);
  }
}

document.addEventListener("DOMContentLoaded", () => {
  fetchAndRenderReports();
});

function openEditOrCloneModal(e, link, report) {
  e.preventDefault();
  e.stopPropagation();

  const modal = document.createElement("div");
  modal.className = "modal";
  modal.innerHTML = `
                <div class="modal-content">
                    <div class="modal-header">
                        <h2>${link.textContent} Report</h2>
                        <span class="close-button">&times;</span>
                    </div>
                    <div class="modal-body">
                        <label for="report-name">Name</label>
                        <input type="text" id="report-name" value="${
                          report.reportName
                        }">
                        <label for="report-description">Description</label>
                        <textarea id="report-description">${
                          report.reportDescription
                        }</textarea>
                        <label for="report-access">Access</label>
                        <select id="report-access">
                            <option value="public" ${
                              !report.privateReport ? "selected" : ""
                            }>Public</option>
                            <option value="private" ${
                              report.privateReport ? "selected" : ""
                            }>Private</option>
                        </select>
                    </div>
                    <div class="modal-footer">
                        <button id="save-button">Save</button>
                        <button id="close-button">Close</button>
                    </div>
                </div>
            `;

  document.body.appendChild(modal);
  const closeModal = () => modal.remove();
  modal.querySelector(".close-button").addEventListener("click", closeModal);
  modal.querySelector("#close-button").addEventListener("click", closeModal);

  modal.querySelector("#save-button").addEventListener("click", async () => {
    const name = modal.querySelector("#report-name").value;
    const description = modal.querySelector("#report-description").value;
    const privateReport =
      modal.querySelector("#report-access").value === "private";
    const newReport = JSON.parse(JSON.stringify(report));
    newReport.reportId = null; // Reset reportId for cloning
    newReport.reportName = name;
    newReport.reportDescription = description;
    newReport.privateReport = privateReport;
    if (link.textContent === "Clone") {
      const response = await fetch(`/api/reports`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(newReport),
      });
      if (response.ok) {
        const newReport = await response.json();
        window.location.href = `/report_builder.html?reportId=${newReport.reportId}&reportEntity=${newReport.reportEntity}`;
      } else {
        console.error("Failed to clone report");
      }
    } else if (link.textContent === "Edit") {
      report.reportName = name;
      report.reportDescription = description;
      report.privateReport = privateReport;
      const response = await fetch(`/api/reports/${report.reportId}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(report),
      });
      if (response.ok) {
        alert("Report edit successfully");
        window.location.reload();
      } else {
        console.error("Failed to edit report");
      }
    }
    closeModal();
  });
}
