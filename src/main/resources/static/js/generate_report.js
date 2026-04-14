document.addEventListener('DOMContentLoaded', async () => {
    const showFilterButton = document.getElementById('showFilterButton');
    const filterOptions = document.getElementById('filterOptions');
    const filterIcon = document.getElementById('filterIcon');
    const leadsTableBody = document.getElementById('leadsTableBody');
    const loadingIndicator = document.getElementById('loadingIndicator');
    const leadsTableHead = document.querySelector('#leadsTable thead');


    let reportStructure = null;
    let allReportData = []; // Store all data for filtering

    // Function to show/hide loading indicator
    const toggleLoading = (show) => {
      if (show) {
        loadingIndicator.classList.remove('hidden');
      } else {
        loadingIndicator.classList.add('hidden');
      }
    };

    // Function to get reportId from URL parameters
    const getParamsFromUrl = (key) => {
      const urlParams = new URLSearchParams(window.location.search);
      return urlParams.get(key);
    };

    // Function to fetch report structure
    const fetchReportStructure = async (reportId) => {
      toggleLoading(true);
      try {
        // Simulate API call
        // Changed simulated response to include multiple column fields for demonstration
        const response = await fetch(`/api/reports/${reportId}`);

        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }
        const data = await response.json();
        reportStructure = {
          ...data,
          fieldSelection: JSON.parse(data.fieldSelection) // Parse the stringified JSON
        };
        console.log('Report Structure:', reportStructure);
      } catch (error) {
        console.error('Error fetching report structure:', error);
        // Display error message to user if needed
      } finally {
        toggleLoading(false);
      }
    };

    // Function to fetch report data
    const fetchReportData = async (reportId, reportEntity, filter = {}) => {
      toggleLoading(true);
      try {
        // Simulate API call with filtering
        const response = await fetch(`/api/reports/generate/${reportId}/${reportEntity}`, {
          method: 'GET',
          headers: {
            'Content-Type': 'application/json'
          },
        });
        if (!response.ok) {
          throw new Error(`HTTP error! status: ${response.status}`);
        }
        const data = await response.json();
        allReportData = data; // Store the full data
        console.log('Report Data:', allReportData);
        return data;
      } catch (error) {
        console.error('Error fetching report data:', error);
        // Display error message to user if needed
        return [];
      } finally {
        toggleLoading(false);
      }
    };

    // Helper to generate all combinations of arrays
    function getCombinations(arrays) {
      if (arrays.length === 0) {
        return [[]];
      }
      const firstArray = arrays[0];
      const remainingArrays = arrays.slice(1);

      const remainingCombinations = getCombinations(remainingArrays);
      const result = [];

      firstArray.forEach(item => {
        remainingCombinations.forEach(combo => {
          result.push([item, ...combo]);
        });
      });
      return result;
    }

    // Function to render the table
    const renderTable = (dataToRender) => {
      if (!reportStructure) {
        console.error('Report structure not loaded.');
        return;
      }

      const { row, column, data: dataFields } = reportStructure.fieldSelection;
      const rowFieldName = row[0].fieldName; // e.g., "LEADS:Lead Owner"

      // Clear existing table content
      leadsTableHead.innerHTML = '';
      leadsTableBody.innerHTML = '';

      // 1. Collect unique values for each column field
      const uniqueColumnValuesPerLevel = column.map(colObj =>
        [...new Set(dataToRender.map(item => item[colObj.fieldName]))].sort()
      );

      // 2. Initialize header rows (column.length for column levels + 1 for data fields)
      const headerRows = [];
      for (let i = 0; i <= column.length; i++) {
        headerRows.push(document.createElement('tr'));
      }

      // 3. Lead Owner header (spans all header rows)
      const ownerHeader = document.createElement('th');
      ownerHeader.setAttribute('rowspan', column.length + 1);
      ownerHeader.className = 'px-6 py-3 text-left text-xs font-medium text-white uppercase tracking-wider border-r border-gray-200';
      ownerHeader.textContent = rowFieldName.split(':')[1];
      headerRows[0].appendChild(ownerHeader);

      // 4. Populate column headers (levels 0 to column.length - 1)
      for (let level = 0; level < column.length; level++) {
        // Add an empty th for alignment in subsequent rows if needed (for rowspan)
        if (level > 0) {
          const emptyTh = document.createElement('th');
          emptyTh.className = "hidden"; // Hidden as it's covered by rowspan
          headerRows[level].appendChild(emptyTh);
        }

        // Get all combinations of unique values up to the current level
        const currentLevelCombinations = getCombinations(uniqueColumnValuesPerLevel.slice(0, level + 1));

        currentLevelCombinations.forEach((combination, comboIndex) => {
          const th = document.createElement('th');
          // Calculate colspan: product of lengths of unique values for subsequent levels * dataFields.length
          let colspan = dataFields.length;
          for (let i = level + 1; i < column.length; i++) {
            colspan *= uniqueColumnValuesPerLevel[i].length;
          }
          th.setAttribute('colspan', colspan);
          th.className = `px-6 py-3 text-left text-xs font-medium text-white uppercase tracking-wider ${
            comboIndex < currentLevelCombinations.length - 1 ? 'border-r border-gray-200' : ''
          }`;
          th.textContent = combination[level]; // Display only the current level's value
          headerRows[level].appendChild(th);
        });
      }

      // 5. Populate data field headers (last row)
      const lastHeaderRowIndex = column.length;
      const emptyThForLastRow = document.createElement('th');
      emptyThForLastRow.className = "hidden"; // Hidden as it's covered by rowspan
      headerRows[lastHeaderRowIndex].appendChild(emptyThForLastRow);

      // Get all combinations of unique values for all column levels
      const allColumnCombinations = getCombinations(uniqueColumnValuesPerLevel);

      allColumnCombinations.forEach((combo, comboIndex) => {
        dataFields.forEach((dataField, dataIndex) => {
          const th = document.createElement('th');
          th.className = `px-6 py-3 text-left text-xs font-medium text-white uppercase tracking-wider ${
            dataIndex < dataFields.length - 1 || comboIndex < allColumnCombinations.length - 1 ? 'border-r border-gray-200' : ''
          }`;
          th.textContent = dataField.fieldName.split(':')[1];
          headerRows[lastHeaderRowIndex].appendChild(th);
        });
      });

      // Append all header rows to the thead
      headerRows.forEach(row => leadsTableHead.appendChild(row));


      // --- Prepare Aggregated Data ---
      // Map<Owner, Map<Col1Value, Map<Col2Value, ... Map<ColNValue, Map<DataFieldId, AggregatedValue>>>>>
      const aggregatedData = new Map();

      dataToRender.forEach(item => {
        const owner = item[rowFieldName];
        let currentLevelMap = aggregatedData;

        // Ensure the owner level exists
        if (!currentLevelMap.has(owner)) {
          currentLevelMap.set(owner, new Map());
        }
        currentLevelMap = currentLevelMap.get(owner);

        // Traverse through column levels
        column.forEach(colObj => {
          const colValue = item[colObj.fieldName] || 'N/A';
          if (!currentLevelMap.has(colValue)) {
            currentLevelMap.set(colValue, new Map());
          }
          currentLevelMap = currentLevelMap.get(colValue);
        });

        // At the deepest column level, populate data fields
        dataFields.forEach(dataField => {
          const dataFieldId = dataField.fieldId;
          const rawValue = item[dataField.fieldName];

        currentLevelMap.set(dataFieldId, rawValue);
          
          // Add other aggregation types as needed
        });
      });

      // --- Populate Table Body ---
      const allLeafColumnKeys = getCombinations(uniqueColumnValuesPerLevel);

      // Collect unique owners for rendering rows
      const uniqueOwners = [...new Set(dataToRender.map(item => item[rowFieldName]))].sort();

      uniqueOwners.forEach(owner => {
        const tr = document.createElement('tr');

        // Owner cell
        const ownerTd = document.createElement('td');
        ownerTd.className = "px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900 border-r border-gray-200";
        ownerTd.textContent = owner;
        ownerTd.dataset.owner = owner; // Store owner name for click event
        ownerTd.style.cursor = 'pointer'; // Indicate clickable
        tr.appendChild(ownerTd);

        // Add click listener for "Show All"
        ownerTd.addEventListener('click', (event) => {
          // Remove any existing "Show All" links
          document.querySelectorAll('.show-all-link').forEach(link => link.remove());

          const clickedOwner = event.target.dataset.owner;
          const showAllLink = document.createElement('a');
          showAllLink.href = '#';
          showAllLink.className = 'show-all-link ml-2 text-blue-600 hover:underline text-xs';
          showAllLink.textContent = 'Show All';
          showAllLink.addEventListener('click', async (e) => {
            e.preventDefault();
            // Re-render table with filtered data
            await fetchAndRenderData({ owner: clickedOwner });
            showAllLink.remove(); // Remove link after click
          });
          event.target.appendChild(showAllLink);
        });

        // Data cells for each column combination and its corresponding data fields
        allLeafColumnKeys.forEach(combination => {
          dataFields.forEach(dataField => {
            const dataFieldId = dataField.fieldId;
            // Access the aggregated data using the combination path
            let valueContainer = aggregatedData.get(owner);
            for (const key of combination) {
              if (valueContainer) {
                valueContainer = valueContainer.get(key);
              } else {
                break; // Path doesn't exist
              }
            }
            const value = valueContainer?.get(dataFieldId) || 0; // Get the final aggregated value

            const td = document.createElement('td');
            td.className = "px-6 py-4 whitespace-nowrap text-sm text-gray-500 border-r border-gray-200";
            td.textContent = value;
            tr.appendChild(td);
          });
        });
        leadsTableBody.appendChild(tr);
      });
    };

    // Main function to fetch and render data
    const fetchAndRenderData = async (filter = {}) => {
      const reportId = getParamsFromUrl('reportId');
      const reportEntity = getParamsFromUrl('reportEntity');
      if (!reportId) {
        console.error('Report ID not found in URL parameters.');
        // Display a user-friendly message
        leadsTableBody.innerHTML = '<tr><td colspan="10" class="text-center py-4 text-gray-500">Report ID not found. Please provide a reportId in the URL (e.g., ?reportId=2).</td></tr>';
        return;
      }

      if (!reportStructure) {
        await fetchReportStructure(reportId);
        if (!reportStructure) { // If fetching structure failed
          leadsTableBody.innerHTML = '<tr><td colspan="10" class="text-center py-4 text-red-500">Failed to load report structure.</td></tr>';
          return;
        }
      }

      const data = await fetchReportData(reportId, reportEntity, filter);
      renderTable(data);
    };

    // Initial data load
    await fetchAndRenderData();

    // Toggle filter options visibility
    showFilterButton.addEventListener('click', () => {
      filterOptions.classList.toggle('hidden');
      const isHidden = filterOptions.classList.contains('hidden');
      filterIcon.innerHTML = isHidden
        ? `<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-chevron-down"><path d="m6 9 6 6 6-6"/></svg>`
        : `<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" class="lucide lucide-chevron-up"><path d="m18 15-6-6-6 6"/></svg>`;
    });
  });