
export const leadsStore = {
    allFields: [],
    leadsData: [],
    templates: [],
    selectedTemplate: null,
    page: 0,
    size: 50,
    totalElements: 0,

    updateAllFields(fields) {
        this.allFields = fields;
    },

    updateLeadsData(data) {
        this.leadsData = data;
    },

    updateCurrentPage(page) {
        this.page = page;
    },

    updateTotalElements(elements) {
        this.totalElements = elements;
    },

    updateTemplates(templates) {
        this.templates = templates;
    },

    updateSelectedTemplate(template) {
        this.selectedTemplate = template;
    },
};