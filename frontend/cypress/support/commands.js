// Custom Cypress commands

// Custom command to login (if authentication is implemented)
Cypress.Commands.add('login', (username, password) => {
  cy.visit('/login');
  cy.get('[data-cy=username]').type(username);
  cy.get('[data-cy=password]').type(password);
  cy.get('[data-cy=login-button]').click();
});

// Custom command to create a brand via API
Cypress.Commands.add('createBrand', (brandData) => {
  cy.request({
    method: 'POST',
    url: 'http://localhost:8080/api/brands',
    body: brandData,
    headers: {
      'Content-Type': 'application/json',
    },
  }).then((response) => {
    expect(response.status).to.eq(201);
    return response.body;
  });
});

// Custom command to create a category via API
Cypress.Commands.add('createCategory', (categoryData) => {
  cy.request({
    method: 'POST',
    url: 'http://localhost:8080/api/categories',
    body: categoryData,
    headers: {
      'Content-Type': 'application/json',
    },
  }).then((response) => {
    expect(response.status).to.eq(201);
    return response.body;
  });
});

// Custom command to create an accessory via API
Cypress.Commands.add('createAccessory', (accessoryData) => {
  cy.request({
    method: 'POST',
    url: 'http://localhost:8080/api/accessories',
    body: accessoryData,
    headers: {
      'Content-Type': 'application/json',
    },
  }).then((response) => {
    expect(response.status).to.eq(201);
    return response.body;
  });
});

// Custom command to setup test data
Cypress.Commands.add('setupTestData', () => {
  // Create test brand
  cy.createBrand({
    name: 'Test Brand',
    description: 'Test brand for E2E testing',
    websiteUrl: 'https://testbrand.com',
    contactEmail: 'test@testbrand.com',
  }).then((brand) => {
    Cypress.env('testBrand', brand);
  });

  // Create test category
  cy.createCategory({
    name: 'Test Category',
    description: 'Test category for E2E testing',
  }).then((category) => {
    Cypress.env('testCategory', category);
  });
});

// Custom command to cleanup test data
Cypress.Commands.add('cleanupTestData', () => {
  const testBrand = Cypress.env('testBrand');
  const testCategory = Cypress.env('testCategory');

  if (testBrand) {
    cy.request({
      method: 'DELETE',
      url: `http://localhost:8080/api/brands/${testBrand.id}`,
      failOnStatusCode: false,
    });
  }

  if (testCategory) {
    cy.request({
      method: 'DELETE',
      url: `http://localhost:8080/api/categories/${testCategory.id}`,
      failOnStatusCode: false,
    });
  }
});

// Custom command to wait for API response
Cypress.Commands.add('waitForApi', (timeout = 5000) => {
  cy.wait(timeout, { log: false });
});

// Custom command to check if element is visible and contains text
Cypress.Commands.add('shouldBeVisibleAndContain', (selector, text) => {
  cy.get(selector).should('be.visible').and('contain', text);
});

// Custom command to check if element is visible and has exact text
Cypress.Commands.add('shouldBeVisibleAndHaveText', (selector, text) => {
  cy.get(selector).should('be.visible').and('have.text', text);
});

// Custom command to check if element exists
Cypress.Commands.add('shouldExist', (selector) => {
  cy.get(selector).should('exist');
});

// Custom command to check if element does not exist
Cypress.Commands.add('shouldNotExist', (selector) => {
  cy.get(selector).should('not.exist');
});

// Custom command to click element with force
Cypress.Commands.add('forceClick', (selector) => {
  cy.get(selector).click({ force: true });
});

// Custom command to type with clear
Cypress.Commands.add('typeAndClear', (selector, text) => {
  cy.get(selector).clear().type(text);
});

// Custom command to check loading state
Cypress.Commands.add('shouldBeLoading', (selector) => {
  cy.get(selector).should('be.visible').and('have.attr', 'disabled');
});

// Custom command to check loaded state
Cypress.Commands.add('shouldBeLoaded', (selector) => {
  cy.get(selector).should('not.have.attr', 'disabled');
});
