let leadsData;
let templates = [];
const leadsSummaryById = {};
let removeRows = [];
// Add these at the top of your dashboard.js
const loadingContainer = document.getElementById("loading-container");
const contentContainer = document.getElementById("content-container");

function showLoading() {
  loadingContainer.style.display = "flex";
  contentContainer.style.display = "none";
}

function hideLoading() {
  loadingContainer.style.display = "none";
  contentContainer.style.display = "block";
}

// Modify your window.onload
window.onload = async function () {
  showLoading();
  try {
    await fetchLeadsSummary();
    await Promise.all([
      fetchTemplates(),
      fetchCountByLeadStage(),
      fetchCountByLeadOwner(),
      fetchCountByLeadSource(),
      fetchCountByLeadStageOnlyClosedWon(),
      fetchCountByLeadStageOnlyClosedLost()
    ]);
  } catch (error) {
    console.error("Error in window.onload:", error);
    // Optional: Show error message to user
    alert("Failed to load dashboard data. Please try again.");
  } finally {
    hideLoading();
  }
};

function fetchTemplates() {
  fetch("/api/template/all?pageId=leads")
    .then((response) => response.json())
    .then((data) => {
      templates = data.templates; // Store templates in global variable
    })
    .catch((error) => console.error("Error fetching templates:", error));
}

async function fetchLeadsSummary() {
  try {
    const response = await fetch("/api/leadsSummary/getAll");

    if (!response.ok) {
      throw new Error(`HTTP error! Status: ${response.status}`);
    }

    const data = await response.json();

    await fetchCountOrExepectevenue(data);

    console.log("Leads Summary by ID:", leadsSummaryById);
  } catch (error) {
    console.error("Error fetching leads summary:", error);
  }
}

function fetchCountByLeadStage() {
  fetch(
    "/api/dashboard/getCountByField?fieldName=leadStage&excludeStage=CLOSED WON,CLOSED LOST"
  )
    .then((response) => {
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }
      return response.json();
    })
    .then((data) => {
      const stages = data.map((item) => item[0]);
      const counts = data.map((item) => item[1]);

      createBarChart("leadsByStageChart", stages, counts, "Leads by Stage");
    })
    .catch((error) =>
      console.error("Error fetching count by lead stage:", error)
    );
}

function fetchCountByLeadStageOnlyClosedWon() {
  fetch(
    "/api/dashboard/getCountByField?fieldName=leadOwner&excludeStage=&&allowedStages=DEAL CLOSED"
  )
    .then((response) => {
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }
      return response.json();
    })
    .then((data) => {
      const chartData = data.reduce((acc, item) => {
        const key = item[0];
        const value = item[1];
        acc[key] = value;
        return acc;
      }, {});
      createPieChart("closedWonChart", chartData);
    })
    .catch((error) =>
      console.error("Error fetching count by lead stage:", error)
    );
}

function fetchCountByLeadStageOnlyClosedLost() {
  fetch(
    "/api/dashboard/getCountByField?fieldName=leadOwner&excludeStage=&allowedStages=CANCEL DEAL"
  )
    .then((response) => {
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }
      return response.json();
    })
    .then((data) => {
      const chartData = data.reduce((acc, item) => {
        const key = item[0];
        const value = item[1];
        acc[key] = value;
        return acc;
      }, {});
      // createBarChart("leadsByStageChart", stages, counts, "Leads by Stage");
      createPieChart("closedLostByOwnerChart", chartData);

    })
    .catch((error) =>
      console.error("Error fetching count by lead stage:", error)
    );
}

function fetchCountByLeadOwner() {
  fetch(
    "/api/dashboard/getCountByField?fieldName=leadOwner&excludeStage=DEAL CLOSED,CANCEL DEAL"
  )
    .then((response) => {
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }
      return response.json();
    })
    .then((data) => {
      const sortedData = data.sort((a, b) => b[1] - a[1]).slice(0, 7); // Sort by count and take top 7
      const stages = sortedData.map((item) => item[0]);
      const counts = sortedData.map((item) => item[1]);

      createBarChart("leadsByOwnerChart", stages, counts, "Leads by Owner");
    })
    .catch((error) =>
      console.error("Error fetching count by lead owner:", error)
    );
}

function fetchCountByLeadSource() {
  fetch(
    "/api/dashboard/getCountByField?fieldName=sourceInfo.leadSource&excludeStage=DEAL CLOSED,CANCEL DEAL"
  )
    .then((response) => {
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }
      return response.json();
    })
    .then((data) => {
      const stages = data.map((item) => item[0]);
      const counts = data.map((item) => item[1]);

      createBarChart("leadsBySourceChart", stages, counts, "Leads by Source");
    })
    .catch((error) =>
      console.error("Error fetching count by lead owner:", error)
    );
}

async function fetchCountOrExepectevenue(data) {
  const chunkSize = 4; // Number of data items to process at once
  for (let i = 0; i < data.length; i += chunkSize) {
    const chunk = data.slice(i, i + chunkSize);

    const fetchPromises = chunk.map(async (summary) => {
      if (summary.templateId && summary.summaryBy) {
        try {
          const response = await fetch(
            `/api/dashboard/advancedSummary?templateId=${summary.templateId}&summaryBy=${summary.summaryBy}`
          );

          if (!response.ok) {
            throw new Error(`HTTP error! Status: ${response.status}`);
          }

          const advancedSummaryData = await response.json();
          summary.recordCount = advancedSummaryData.recordCount;
          summary.expectedRevenue = advancedSummaryData.expectedRevenue;
        } catch (error) {
          console.error(
            `Error fetching advanced summary for templateId=${summary.templateId} and summaryBy=${summary.summaryBy}:`,
            error
          );
        }
      }
    });

    await Promise.all(fetchPromises); // Wait for all fetches in the chunk to complete
  }
  const profile = await getProfile();
  data.forEach((summary) => {
    if (summary.summaryId) {
      if (!leadsSummaryById[summary.summaryId]) {
        leadsSummaryById[summary.summaryId] = [summary];
      } else {
        leadsSummaryById[summary.summaryId].push(summary);
      }
    }
  });

  populateSummaryData(profile);
}

async function getProfile() {
  try {
    const response = await fetch("/api/getProfile");

    if (!response.ok) {
      throw new Error(`HTTP error! Status: ${response.status}`);
    }
    return await response.text();
  } catch (error) {
    console.error("Error fetching leads:", error);
  }
  return null;
}

function populateSummaryData(profile) {
  const keys = Object.keys(leadsSummaryById);
  const summaryContainer = document.getElementById("summaryContainer");

  keys.forEach((key) => {
    if(key==="users" && profile === "EMPLOYEE"){
      return;
    }
    const header = document.createElement("div");
    header.className = "header";

    const headerTitle = document.createElement("h2");
    headerTitle.className = "header-names";
    headerTitle.textContent = `${leadsSummaryById[key][0].summaryName}`;
        
    header.appendChild(headerTitle);

    if (profile === "ADMIN") {
      const editButton = document.createElement("button");
      editButton.id = "editButton";
      editButton.className = "editButton";
      editButton.textContent = "Edit";
      editButton.onclick = () =>
      openEditModal(key, leadsSummaryById[key][0].summaryName);

      header.appendChild(editButton);
    }
    
    summaryContainer.appendChild(header);

    const dashboardSummary = document.createElement("div");
    dashboardSummary.className = "dashboard-summary";

    leadsSummaryById[key].forEach((summary) => {
      const summaryBox = document.createElement("div");
      summaryBox.onclick = () => {
        localStorage.setItem("selectedTemplateId", summary.templateId);
        window.location.href = "leads.html";
      };
      summaryBox.className = "summary-box";
      summaryBox.style.background = summary.summaryTemplateBgColor;
      summaryBox.style.color = "white";

      const title = document.createElement("h3");
      title.textContent = summary.summaryTemplateName.toUpperCase();

      const revenue = document.createElement("div");
      if (summary.summaryBy === "expectedRevenue") {
        const revenueValue = summary[summary.summaryBy] || 0;
        revenue.innerHTML = `<h2>${(revenueValue / 100000).toFixed(2)}L</h2>`;
      } else {
        revenue.innerHTML = `<h2>${summary[summary.summaryBy] || 0}</h2>`;
      }
      const records = document.createElement("div");
      records.className = "value";
      records.textContent = `${summary.recordCount || 0} Records`;

      summaryBox.appendChild(title);
      summaryBox.appendChild(revenue);
      summaryBox.appendChild(records);

      dashboardSummary.appendChild(summaryBox);
    });

    summaryContainer.appendChild(dashboardSummary);
    summaryContainer.appendChild(document.createElement("br"));
  });
}

async function fetchLeadsOfCurrentUser() {
  try {
    const response = await fetch("/api/leadsUser");

    if (!response.ok) {
      throw new Error(`HTTP error! Status: ${response.status}`);
    }

    const data = await response.json();

    let allActiveMyRec = 0;
    let newRecords = 0;

    let estimatedRevNewLeads = 0;
    let estimatedRevAllMyRec = 0;

    for (let i = 0; i < data.length; i++) {
      const lead = data[i];
      if (lead.leadStage == "Interested") {
        allActiveMyRec++;
        estimatedRevAllMyRec += lead.expectedRevenue;
      } else if (lead.leadStage == "New") {
        newRecords++;
        estimatedRevNewLeads += data[i].expectedRevenue;
        allActiveMyRec++;
        estimatedRevAllMyRec += lead.expectedRevenue;
      } else if (lead.leadStage == "Contacted") {
        allActiveMyRec++;
        estimatedRevAllMyRec += lead.expectedRevenue;
      } else if (lead.leadStage == "follow up") {
        allActiveMyRec++;
        estimatedRevAllMyRec += lead.expectedRevenue;
      } else if (lead.leadStage == "not interested") {
        allActiveMyRec++;
        estimatedRevAllMyRec += lead.expectedRevenue;
      }
    }

    document.getElementById(
      "allActiveMyRec"
    ).innerHTML = `<span class="number">${allActiveMyRec}</span><span class="text">RECORDS</span>`;

    document.getElementById(
      "newRecodsMyRec"
    ).innerHTML = `<span class="number">${newRecords}</span><span class="text">RECORDS</span>`;

    document.getElementById("estimatedpriceAllActiveMy").textContent =
      (estimatedRevAllMyRec / 100000).toFixed(2) + " L";
    document.getElementById("estimatedpriceAllActiveMyNew").textContent =
      (estimatedRevNewLeads / 100000).toFixed(2) + " L";
  } catch (error) {
    console.error("Error fetching leads:", error);
  }
}

function formatDate(date) {
  return (
    date.getFullYear() +
    "-" +
    String(date.getMonth() + 1).padStart(2, "0") +
    "-" +
    String(date.getDate()).padStart(2, "0")
  );
}

function renderCharts(data) {
  createBarChart(
    "leadsByOwnerChart",
    data.leadsByOwner.map((item) => item.owner),
    data.leadsByOwner.map((item) => item.count),
    "Leads by Owner"
  );
  createFunnelChart("leadsByStageChart", data.leadsByStage);
  createHorizontalBarChart(
    "leadsBySourceChart",
    data.leadsBySource.map((item) => item.source),
    data.leadsBySource.map((item) => item.count),
    "Leads by Source"
  );
  createPieChart("closedWonChart", { Won: data.closedWon.count });

  const closedLostElement = document.getElementById("closedLostChart");
  if (closedLostElement)
    closedLostElement.innerText = data.closedLost || "No data found";

  createSalesForecastByStageChart("salesForecastByStageChart", data.leads);
  createClosedLostByOwnerChart("closedLostByOwnerChart", data.leads);
}

// Chart Creation Functions (same as your previous implementation)

// Chart Creation Functions
function createBarChart(chartId, labels, values, label) {
  const ctx = document.getElementById(chartId)?.getContext("2d");
  if (!ctx) return;

  // Step 1: Dynamically adjust chart height based on the number of labels
  const minHeight = 250; // Minimum height for the chart
  const maxHeight = 500; // Maximum height for the chart
  const heightPerBar = 30; // Height per bar in pixels
  const chartHeight = Math.min(
    maxHeight,
    Math.max(minHeight, labels.length * heightPerBar)
  );

  // Set the canvas height dynamically
  const canvas = document.getElementById(chartId);
  if (canvas) {
    canvas.style.height = `${chartHeight}px`;
  }

  // Step 2: Adjust bar thickness and spacing based on the number of labels
  const minBarThickness = 20; // Minimum bar thickness to ensure hover works
  const barThickness = Math.max(minBarThickness, 30 - labels.length * 0.5); // Adjust bar thickness dynamically
  const backgroundColors = labels.map((_, index) => `hsl(${(index * 360) / labels.length}, 70%, 50%)`);
  const hoverBackgroundColors = backgroundColors.map((color) => shadeColor(color, -20));
  new Chart(ctx, {
    type: "bar",
    data: {
      labels,
      datasets: [
        {
          label,
          data: values,
          backgroundColor: backgroundColors,
          borderColor: "rgba(75, 192, 192, 1)",
          borderWidth: 1,
          hoverBackgroundColor: hoverBackgroundColors,
          hoverBorderColor: "rgba(255, 99, 132, 1)",
          hoverBorderWidth: 2,
          barThickness: barThickness,
          categoryPercentage: 0.8, // Adjust the space between bars
          barPercentage: 0.9,
        },
      ],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false, // Allow the chart to adjust its aspect ratio
      scales: {
        x: {
          grid: {
            drawBorder: false,
            drawTicks: false,
            display: false,
          },
          ticks: {
            autoSkip: false, // Ensure all labels are displayed
            maxRotation: 45, // Rotate labels if they are too long
            minRotation: 0,
            font: {
              size: 12, // Adjust font size for better readability
            },
          },
        },
        y: {
          beginAtZero: true,
          grid: {
            drawBorder: false,
            drawTicks: false,
            display: true,
          },
          ticks: {
            font: {
              size: 12, // Adjust font size for better readability
            },
          },
        },
      },
      plugins: {
        tooltip: {
          enabled: true,
          backgroundColor: "rgba(0,0,0,0.7)",
          intersect: true, // Only show tooltip when hovering directly over a bar
          mode: "index", // Ensure tooltip is triggered for the exact bar being hovered
        },
      },
      hover: {
        mode: "index", // Hover mode set to index for precise hover behavior
        intersect: true, // Only trigger hover when directly over a bar
        animationDuration: 300,
      },
      layout: {
        padding: {
          left: 10,
          right: 10,
          top: 10,
          bottom: 10,
        },
      },
      // Ensure bars are always large enough to interact with
      interaction: {
        mode: "index",
        intersect: true,
      },
    },
  });
}
function createHorizontalBarChart(chartId, labels, values, label) {
  const ctx = document.getElementById(chartId)?.getContext("2d");
  if (!ctx) return;

  const barThickness = Math.max(10, 16 - labels.length * 0.2); // Adjust bar thickness based on the number of labels

  new Chart(ctx, {
    type: "bar",
    data: {
      labels,
      datasets: [
        {
          label,
          data: values,
          backgroundColor: "rgba(255, 99, 132, 0.5)",
          borderColor: "rgba(255, 99, 132, 1)",
          borderWidth: 1,
          hoverBackgroundColor: "rgba(54, 162, 235, 0.8)",
          hoverBorderColor: "rgba(54, 162, 235, 1)",
          hoverBorderWidth: 1,
          barThickness: barThickness,
          categoryPercentage: 0.8, // Adjust the space between bars
          barPercentage: 0.9,
        },
      ],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      indexAxis: "y",
      scales: {
        y: {
          grid: {
            drawBorder: false,
            drawTicks: false,
            display: false,
          },
          ticks: {
            autoSkip: true,
            maxRotation: 0,
            minRotation: 0,
          },
        },
        x: {
          beginAtZero: true,
          grid: {
            drawBorder: false,
            drawTicks: false,
            display: true,
          },
        },
      },
      plugins: {
        tooltip: {
          enabled: true,
          backgroundColor: "rgba(0,0,0,0.7)",
          intersect: true, // Only show tooltip when hovering directly over a bar
          mode: "index", // Ensure tooltip is triggered for the exact bar being hovered
        },
      },
      hover: {
        mode: "index", // Hover mode set to index for precise hover behavior
        intersect: true, // Only trigger hover when directly over a bar
        animationDuration: 300,
      },
      layout: {
        padding: {
          left: 10,
          right: 10,
          top: 10,
          bottom: 10,
        },
      },
    },
  });
}
function createFunnelChart(chartId, data) {
  const ctx = document.getElementById(chartId)?.getContext("2d");
  if (!ctx) return;

  // Step 1: Normalize the data (convert all leadStage values to lowercase)
  const normalizedData = data.map((item) => ({
    stage: item.stage.toLowerCase(), // Convert stage to lowercase
    count: item.count,
  }));

  // Step 2: Group stages and sum their counts
  const groupedData = normalizedData.reduce((acc, item) => {
    if (acc[item.stage]) {
      acc[item.stage] += item.count; // If stage already exists, add to its count
    } else {
      acc[item.stage] = item.count; // Otherwise, create a new entry
    }
    return acc;
  }, {});

  // Step 3: Convert the grouped data back into an array of { stage, count } objects
  const processedData = Object.entries(groupedData).map(([stage, count]) => ({
    stage,
    count,
  }));

  // Step 4: Generate unique colors for each stage
  const colors = generateUniqueColors(processedData.length);

  // Step 5: Create the chart
  new Chart(ctx, {
    type: "doughnut",
    data: {
      labels: processedData.map((item) => item.stage),
      datasets: [
        {
          data: processedData.map((item) => item.count),
          backgroundColor: colors, // Use dynamically generated colors
          hoverBackgroundColor: colors.map((color) => shadeColor(color, -20)), // Darken colors on hover
          hoverBorderColor: "rgba(255, 255, 255, 1)", // White border on hover
          hoverBorderWidth: 2, // Border width on hover
        },
      ],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        tooltip: {
          enabled: true,
          backgroundColor: "rgba(0,0,0,0.7)",
        },
      },
      hover: {
        mode: "nearest",
        animationDuration: 300,
      },
    },
  });
}

// Function to generate unique colors
function generateUniqueColors(count) {
  const colors = [];
  const hueStep = 360 / count; // Distribute hues evenly

  for (let i = 0; i < count; i++) {
    const hue = i * hueStep; // Calculate hue
    const color = `hsl(${hue}, 70%, 50%)`; // Generate HSL color
    colors.push(color);
  }

  return colors;
}

// Function to darken a color (for hover effects)
function shadeColor(color, percent) {
  let R = parseInt(color.substring(1, 3), 16);
  let G = parseInt(color.substring(3, 5), 16);
  let B = parseInt(color.substring(5, 7), 16);

  R = parseInt((R * (100 + percent)) / 100);
  G = parseInt((G * (100 + percent)) / 100);
  B = parseInt((B * (100 + percent)) / 100);

  R = R < 255 ? R : 255;
  G = G < 255 ? G : 255;
  B = B < 255 ? B : 255;

  const RR = R.toString(16).length == 1 ? "0" + R.toString(16) : R.toString(16);
  const GG = G.toString(16).length == 1 ? "0" + G.toString(16) : G.toString(16);
  const BB = B.toString(16).length == 1 ? "0" + B.toString(16) : B.toString(16);

  return `#${RR}${GG}${BB}`;
}
function createPieChart(chartId, data) {
  const ctx = document.getElementById(chartId)?.getContext("2d");
  if (!ctx) return;

  const colors = generateUniqueColors(Object.keys(data).length); // Generate unique colors based on the number of data points

  new Chart(ctx, {
    type: "pie",
    data: {
      labels: Object.keys(data),
      datasets: [
        {
          data: Object.values(data),
          backgroundColor: colors, // Use dynamically generated colors
          hoverBackgroundColor: colors.map((color) => shadeColor(color, -20)), // Darken colors on hover
          hoverBorderColor: "rgba(255, 255, 255, 1)", // White border on hover
          hoverBorderWidth: 2, // Border width on hover
        },
      ],
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        tooltip: {
          enabled: true,
          backgroundColor: "rgba(0,0,0,0.7)",
        },
      },
      hover: {
        mode: "nearest",
        animationDuration: 300,
      },
    },
  });

  // Helper function to generate unique colors
  function generateUniqueColors(count) {
    const colors = [];
    const hueStep = 360 / count; // Distribute hues evenly

    for (let i = 0; i < count; i++) {
      const hue = i * hueStep; // Calculate hue
      const color = `hsl(${hue}, 70%, 50%)`; // Generate HSL color
      colors.push(color);
    }

    return colors;
  }

  // Helper function to darken a color (for hover effects)
  function shadeColor(color, percent) {
    const f = parseInt(color.slice(1), 16),
      t = percent < 0 ? 0 : 255,
      p = percent < 0 ? percent * -1 : percent,
      R = f >> 16,
      G = (f >> 8) & 0x00ff,
      B = f & 0x0000ff;
    return (
      "#" +
      (
        0x1000000 +
        (Math.round((t - R) * p) + R) * 0x10000 +
        (Math.round((t - G) * p) + G) * 0x100 +
        (Math.round((t - B) * p) + B)
      )
        .toString(16)
        .slice(1)
    );
  }
}

function createClosedLostByOwnerChart(chartId, leads) {
  const ctx = document.getElementById(chartId)?.getContext("2d");
  if (!ctx) return;

  // Ensure the leads array is available
  if (!Array.isArray(leads)) {
    console.error("Expected 'leads' to be an array, but got:", leads);
    return;
  }

  // Get the current date and the date 30 days ago
  const today = new Date();
  const thirtyDaysAgo = new Date(today);
  thirtyDaysAgo.setDate(today.getDate() - 30);

  // Filter the leads based on conditions:
  // 1. siteVisited should be 'visited'
  // 2. leadStage should be 'cancel lead'
  // 3. Date should be within the last 30 days
  const filteredLeads = leads.filter((lead) => {
    const leadDate = new Date(lead.nextFollowUpOn); // Assuming 'sourceInfo.leadDate' exists

    return (
      lead.siteVisited === "visited" && // Check if siteVisited is 'visited'
      lead.leadStage === "cancel lead" && // Check if leadStage is 'cancel lead'
      leadDate >= thirtyDaysAgo &&
      leadDate <= today // Check if leadDate is within the last 30 days
    );
  });

  // Calculate the total count of "closed lost" leads
  const totalClosedLostLeads = filteredLeads.length;

  // If no closed lost leads were found, log a message and return
  if (totalClosedLostLeads === 0) {
    console.log(
      "No Closed Lost leads matching the criteria were found in the last 30 days."
    );
    return;
  }

  // Prepare the chart data
  const chartData = {
    labels: ["Closed Lost Leads"], // Single label for the total count
    datasets: [
      {
        label: "Total Closed Lost Leads (Last 30 Days)",
        data: [totalClosedLostLeads], // Use the total count
        backgroundColor: "#00b1b0", // Color for the segment

        hoverBackgroundColor: ["#ff8370"], // Colors on hover
        hoverBorderColor: "rgba(255, 255, 255, 1)", // White border on hover
        hoverBorderWidth: 2,
      },
    ],
  };

  // Create the pie chart (single segment for the count)
  new Chart(ctx, {
    type: "pie", // Use pie chart
    data: chartData,
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        tooltip: {
          enabled: true,
          backgroundColor: "#fb6b90",
        },
      },
      hover: {
        mode: "nearest",
        animationDuration: 300,
      },
    },
  });
}

function createSalesForecastByStageChart(chartId, data) {
  const ctx = document.getElementById(chartId)?.getContext("2d");
  if (!ctx) return;

  // Step 1: Check if 'data' is an array and not empty
  if (!Array.isArray(data)) {
    console.error("Expected 'data' to be an array, but got:", data);
    return; // Exit if data is not an array
  }

  // Step 2: Calculate total expected revenue for each stage
  const revenueByStage = {};

  data.forEach((lead) => {
    const stage = lead.leadStage;
    const revenue = lead.expectedRevenue || 0; // Ensure revenue is not undefined

    // If the stage already exists in revenueByStage, add the revenue to it
    if (revenueByStage[stage]) {
      revenueByStage[stage] += revenue;
    } else {
      // Otherwise, create a new entry for that stage
      revenueByStage[stage] = revenue;
    }
  });

  // Step 3: Prepare chart data
  const stages = Object.keys(revenueByStage); // Get all the stages
  const expectedRevenue = Object.values(revenueByStage); // Get the total expected revenue for each stage

  // Step 4: Dynamically adjust chart height based on the number of data points
  const minHeight = 250; // Minimum height for the chart
  const maxHeight = 500; // Maximum height for the chart
  const heightPerBar = 30; // Height per bar in pixels
  const chartHeight = Math.min(
    maxHeight,
    Math.max(minHeight, stages.length * heightPerBar)
  );

  // Set the canvas height dynamically
  const canvas = document.getElementById(chartId);
  if (canvas) {
    canvas.style.height = `${chartHeight}px`;
  }

  // Step 5: Prepare the chart data
  const chartData = {
    labels: stages, // Use lead stages as labels
    datasets: [
      {
        label: "Expected Revenue by Stage",
        data: expectedRevenue,
        type: "bar", // Use bar chart for expected revenue
        backgroundColor: "#7A73D1", // Color for the bars
        borderColor: "#57B4BA",
        borderWidth: 0.5,
        hoverBackgroundColor: "#FFB433", // Color on hover
        hoverBorderColor: "rgba(54, 162, 235, 1)", // Border color on hover
        hoverBorderWidth: 0.5, // Border width on hover
        barThickness: "flex", // Let Chart.js automatically adjust bar thickness
        categoryPercentage: 0.8, // Adjust the space between bars
        barPercentage: 0.9,
      },
    ],
  };

  // Step 6: Create the chart
  new Chart(ctx, {
    type: "bar", // Bar chart type
    data: chartData,
    options: {
      responsive: true,
      maintainAspectRatio: false, // Allow the chart to adjust its aspect ratio
      plugins: {
        tooltip: {
          // Customizing tooltips
          enabled: true,
          callbacks: {
            // Modify the tooltip title to show the stage name
            title: function (tooltipItem) {
              return tooltipItem[0].label; // Display the stage name
            },
            // Modify the tooltip label to show expected revenue in rupees
            label: function (tooltipItem) {
              const revenue = tooltipItem.raw; // Get the raw data value (expected revenue)
              return "Expected Revenue: ₹" + revenue.toLocaleString(); // Format the number with a rupee sign
            },
          },
        },
      },
      scales: {
        x: {
          beginAtZero: true,
          grid: {
            drawBorder: false,
            drawTicks: false,
            display: false,
          },
          ticks: {
            autoSkip: false, // Ensure all labels are displayed
            maxRotation: 45, // Rotate labels if they are too long
            minRotation: 0,
          },
        },
        y: {
          beginAtZero: true,
          grid: {
            drawBorder: false,
            drawTicks: false,
            display: true,
          },
          ticks: {
            callback: function (value) {
              // Format y-axis values with rupee sign
              return "₹" + value.toLocaleString();
            },
          },
        },
      },
      layout: {
        padding: {
          left: 10,
          right: 10,
          top: 10,
          bottom: 10,
        },
      },
    },
  });
}

function addRow() {
  const row = document.querySelector(".row");
  const newRow = row.cloneNode(true);
  newRow.querySelectorAll("input").forEach((input) => {
    input.value = "";
  });
  newRow.querySelectorAll("select").forEach((select) => {
    select.selectedIndex = 0;
  });
  const tbody = document.getElementById("templateDetailsBody");
  tbody.appendChild(newRow);
}

function removeRow() {
  const tbody = document.getElementById("templateDetailsBody");
  const rows = tbody.querySelectorAll(".row");
  if (rows.length > 1) {
    rows[rows.length - 1].querySelectorAll("input").forEach((input) => {
      if (input.type === "hidden" && input.value) {
        removeRows.push(input.value);
      }
    });
    tbody.removeChild(rows[rows.length - 1]);
  } else {
    alert("At least one row must remain.");
  }
}

function openEditModal(key, summaryName) {
  removeRows = [];
  const modal = document.getElementById("editModal");
  const summaryNameInput = document.getElementById("summaryName");
  summaryNameInput.value = summaryName;
  const modalTitle = document.getElementById("modalTitle");
  modalTitle.textContent = `${summaryName}`;
  const summarys = leadsSummaryById[key];
  const tbody = document.getElementById("templateDetailsBody");
  tbody.innerHTML = ""; // Clear existing rows
  const savebutton = document.getElementById("saveButton");
  savebutton.dataset.summaryId = key;
  savebutton.dataset.summaryName = summaryName;
  summarys.forEach((summary) => {
    const row = document.createElement("tr");
    row.className = "row";

    row.innerHTML = `
			<td style="display: none;">
				<input
					type="hidden"
					value="${summary.id || ""}"
				/>
			</td>
			<td>
				<input
					type="text"
					placeholder="Provide a Name"
					value="${summary.summaryTemplateName || ""}"
				/>
			</td>
			<td style="display: flex; align-items: center;">
				<input
					type="text"
					placeholder="Background Color"
					value="${summary.summaryTemplateBgColor.toUpperCase() || ""}"
					style="margin-right: 10px;"
				/>
				<div style="width: 20px; height: 20px; background-color: ${
          summary.summaryTemplateBgColor || "#ffffff"
        }; border: 1px solid #ccc;"></div>
			</td>
			<td>
				<select>
					${templates
            .map(
              (template) => `
								<option value="${template.templateId}" ${
                summary.templateId === template.templateId ? "selected" : ""
              }>${template.name}</option>
							`
            )
            .join("")}
				</select>
			</td>
			<td>
				<select>
					<option value="expectedRevenue" ${
            summary.summaryBy === "expectedRevenue" ? "selected" : ""
          }>Expected Revenue</option>
					<option value="recordCount" ${
            summary.summaryBy === "recordCount" ? "selected" : ""
          }>Record Count</option>
				</select>
			</td>
		`;

    tbody.appendChild(row);
  });

  modal.style.display = "block";
}

function closeEditModal() {
  editModal.style.display = "none";
}

function saveLeadsSummary() {
  const tbody = document.getElementById("templateDetailsBody");
  const rows = tbody.querySelectorAll(".row");

  const updatedSummarys = Array.from(rows).map((row) => {
    const inputs = row.querySelectorAll("input, select");
    const saveButton = document.getElementById("saveButton");
    const summaryNameInput = document.getElementById("summaryName");
    if (inputs[0].value === "") {
      return {
        summaryId: saveButton.dataset.summaryId,
        summaryName: summaryNameInput.value,
        summaryTemplateName: inputs[1].value,
        summaryTemplateBgColor: inputs[2].value,
        templateId: inputs[3].value,
        summaryBy: inputs[4].value,
      };
    }
    return {
      summaryId: saveButton.dataset.summaryId,
      summaryName: summaryNameInput.value,
      id: inputs[0].value,
      summaryTemplateName: inputs[1].value,
      summaryTemplateBgColor: inputs[2].value,
      templateId: inputs[3].value,
      summaryBy: inputs[4].value,
    };
  });

  console.log(updatedSummarys);
  fetch("/api/leadsSummary/createMultiple", {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    body: JSON.stringify(updatedSummarys),
  })
    .then((response) => {
      if (!response.ok) {
        throw new Error(`HTTP error! Status: ${response.status}`);
      }
      return response.json();
    })
    .then((data) => {
      console.log("Leads summary updated successfully:", data);
      alert("Leads summary updated successfully!");
      // Optionally, refresh the data or UI here
      window.location.reload();
    })
    .catch((error) => {
      console.error("Error updating leads summary:", error);
      alert("Failed to update leads summary. Please try again.");
    });

  if (removeRows.length > 0) {
    fetch("/api/leadsSummary/delete", {
      method: "DELETE",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify(removeRows),
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error(`HTTP error! Status: ${response.status}`);
        }
        return "";
      })
      .catch((error) => {});
  }
  closeEditModal();
}
