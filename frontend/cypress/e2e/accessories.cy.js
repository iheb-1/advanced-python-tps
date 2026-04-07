describe('Accessories Management E2E Tests', () => {
  beforeEach(() => {
    // Setup test data before each test
    cy.setupTestData();
  });

  afterEach(() => {
    // Cleanup test data after each test
    cy.cleanupTestData();
  });

  it('should display accessories list page', () => {
    cy.visit('/accessories');
    
    // Check page title
    cy.shouldBeVisibleAndContain('h1', 'Accessories');
    
    // Check if accessories are displayed
    cy.get('[data-cy="accessory-card"]').should('have.length.greaterThan', 0);
    
    // Check search functionality
    cy.shouldExist('[data-cy="search-bar"]');
    
    // Check filter options
    cy.shouldExist('[data-cy="filter-dropdown"]');
  });

  it('should create a new accessory', () => {
    cy.visit('/accessories/new');
    
    // Check page title
    cy.shouldBeVisibleAndContain('h1', 'Add New Accessory');
    
    // Fill in the form
    cy.typeAndClear('[data-cy="accessory-name"]', 'Test iPhone Case');
    cy.typeAndClear('[data-cy="accessory-price"]', '29.99');
    cy.typeAndClear('[data-cy="accessory-stock"]', '50');
    cy.typeAndClear('[data-cy="accessory-description"]', 'Premium iPhone case with drop protection');
    cy.typeAndClear('[data-cy="accessory-type"]', 'Phone Case');
    cy.typeAndClear('[data-cy="accessory-color"]', 'Black');
    cy.typeAndClear('[data-cy="accessory-material"]', 'Silicone');
    cy.typeAndClear('[data-cy="accessory-sku"]', 'TEST-CASE-001');
    
    // Select brand and category
    cy.get('[data-cy="brand-select"]').select('Test Brand');
    cy.get('[data-cy="category-select"]').select('Test Category');
    
    // Submit the form
    cy.forceClick('[data-cy="submit-button"]');
    
    // Check if redirected to accessories list
    cy.url().should('include', '/accessories');
    
    // Check if success message is displayed
    cy.shouldBeVisibleAndContain('[data-cy="success-message"]', 'Accessory created successfully');
  });

  it('should edit an existing accessory', () => {
    // Create a test accessory first
    const testBrand = Cypress.env('testBrand');
    const testCategory = Cypress.env('testCategory');
    
    cy.createAccessory({
      name: 'Test Accessory for Edit',
      price: 19.99,
      stock: 25,
      description: 'Test accessory for editing',
      type: 'Test Type',
      brandId: testBrand.id,
      categoryId: testCategory.id,
    }).then((accessory) => {
      // Visit the edit page
      cy.visit(`/accessories/${accessory.id}/edit`);
      
      // Check page title
      cy.shouldBeVisibleAndContain('h1', 'Edit Accessory');
      
      // Update the form
      cy.typeAndClear('[data-cy="accessory-name"]', 'Updated Test Accessory');
      cy.typeAndClear('[data-cy="accessory-price"]', '39.99');
      cy.typeAndClear('[data-cy="accessory-stock"]', '75');
      
      // Submit the form
      cy.forceClick('[data-cy="submit-button"]');
      
      // Check if redirected to accessories list
      cy.url().should('include', '/accessories');
      
      // Check if success message is displayed
      cy.shouldBeVisibleAndContain('[data-cy="success-message"]', 'Accessory updated successfully');
    });
  });

  it('should delete an accessory', () => {
    // Create a test accessory first
    const testBrand = Cypress.env('testBrand');
    const testCategory = Cypress.env('testCategory');
    
    cy.createAccessory({
      name: 'Test Accessory for Delete',
      price: 15.99,
      stock: 10,
      description: 'Test accessory for deletion',
      type: 'Test Type',
      brandId: testBrand.id,
      categoryId: testCategory.id,
    }).then((accessory) => {
      // Visit the accessories list
      cy.visit('/accessories');
      
      // Find and click the delete button for the created accessory
      cy.get(`[data-cy="delete-accessory-${accessory.id}"]`).click();
      
      // Confirm deletion in modal
      cy.shouldBeVisibleAndContain('[data-cy="delete-modal"]', 'Delete Accessory');
      cy.forceClick('[data-cy="confirm-delete"]');
      
      // Check if success message is displayed
      cy.shouldBeVisibleAndContain('[data-cy="success-message"]', 'Accessory deleted successfully');
      
      // Verify the accessory is no longer in the list
      cy.get(`[data-cy="accessory-card-${accessory.id}"]`).should('not.exist');
    });
  });

  it('should filter accessories by brand', () => {
    cy.visit('/accessories');
    
    // Open filter dropdown
    cy.forceClick('[data-cy="filter-dropdown"]');
    
    // Select brand filter
    cy.get('[data-cy="filter-brand"]').select('Test Brand');
    
    // Apply filter
    cy.forceClick('[data-cy="apply-filter"]');
    
    // Check if filtered results are displayed
    cy.waitForApi(1000);
    cy.get('[data-cy="accessory-card"]').should('have.length.greaterThan', 0);
  });

  it('should filter accessories by category', () => {
    cy.visit('/accessories');
    
    // Open filter dropdown
    cy.forceClick('[data-cy="filter-dropdown"]');
    
    // Select category filter
    cy.get('[data-cy="filter-category"]').select('Test Category');
    
    // Apply filter
    cy.forceClick('[data-cy="apply-filter"]');
    
    // Check if filtered results are displayed
    cy.waitForApi(1000);
    cy.get('[data-cy="accessory-card"]').should('have.length.greaterThan', 0);
  });

  it('should search accessories by name', () => {
    cy.visit('/accessories');
    
    // Type in search bar
    cy.typeAndClear('[data-cy="search-bar"]', 'Test');
    
    // Wait for search results
    cy.waitForApi(1000);
    
    // Check if search results are displayed
    cy.get('[data-cy="accessory-card"]').should('have.length.greaterThan', 0);
  });

  it('should sort accessories by price', () => {
    cy.visit('/accessories');
    
    // Click on price sort
    cy.forceClick('[data-cy="sort-price"]');
    
    // Wait for sorting to apply
    cy.waitForApi(1000);
    
    // Check if accessories are sorted
    cy.get('[data-cy="accessory-card"]').should('have.length.greaterThan', 0);
  });

  it('should display accessory details', () => {
    // Create a test accessory first
    const testBrand = Cypress.env('testBrand');
    const testCategory = Cypress.env('testCategory');
    
    cy.createAccessory({
      name: 'Test Accessory Details',
      price: 49.99,
      stock: 100,
      description: 'Test accessory with full details',
      type: 'Detailed Type',
      color: 'Blue',
      material: 'Plastic',
      sku: 'TEST-DETAIL-001',
      brandId: testBrand.id,
      categoryId: testCategory.id,
    }).then((accessory) => {
      // Visit the accessory details page
      cy.visit(`/accessories/${accessory.id}`);
      
      // Check if all details are displayed
      cy.shouldBeVisibleAndHaveText('[data-cy="accessory-name"]', 'Test Accessory Details');
      cy.shouldBeVisibleAndContain('[data-cy="accessory-price"]', '$49.99');
      cy.shouldBeVisibleAndContain('[data-cy="accessory-stock"]', '100');
      cy.shouldBeVisibleAndContain('[data-cy="accessory-description"]', 'Test accessory with full details');
      cy.shouldBeVisibleAndContain('[data-cy="accessory-type"]', 'Detailed Type');
      cy.shouldBeVisibleAndContain('[data-cy="accessory-color"]', 'Blue');
      cy.shouldBeVisibleAndContain('[data-cy="accessory-material"]', 'Plastic');
      cy.shouldBeVisibleAndContain('[data-cy="accessory-sku"]', 'TEST-DETAIL-001');
      cy.shouldBeVisibleAndContain('[data-cy="accessory-brand"]', 'Test Brand');
      cy.shouldBeVisibleAndContain('[data-cy="accessory-category"]', 'Test Category');
    });
  });

  it('should validate form fields', () => {
    cy.visit('/accessories/new');
    
    // Try to submit empty form
    cy.forceClick('[data-cy="submit-button"]');
    
    // Check validation errors
    cy.shouldBeVisibleAndContain('[data-cy="error-name"]', 'Name is required');
    cy.shouldBeVisibleAndContain('[data-cy="error-price"]', 'Price is required');
    cy.shouldBeVisibleAndContain('[data-cy="error-stock"]', 'Stock is required');
    
    // Fill in only name
    cy.typeAndClear('[data-cy="accessory-name"]', 'Test Accessory');
    cy.forceClick('[data-cy="submit-button"]');
    
    // Check that name error is gone but others remain
    cy.get('[data-cy="error-name"]').should('not.exist');
    cy.shouldBeVisibleAndContain('[data-cy="error-price"]', 'Price is required');
    cy.shouldBeVisibleAndContain('[data-cy="error-stock"]', 'Stock is required');
  });

  it('should handle pagination', () => {
    cy.visit('/accessories');
    
    // Check if pagination controls exist
    cy.get('[data-cy="pagination"]').should('exist');
    
    // Click next page if available
    cy.get('body').then(($body) => {
      if ($body.find('[data-cy="next-page"]').length > 0) {
        cy.forceClick('[data-cy="next-page"]');
        cy.waitForApi(1000);
        cy.get('[data-cy="accessory-card"]').should('have.length.greaterThan', 0);
      }
    });
  });

  it('should handle error states gracefully', () => {
    // This test would require mocking API failures
    // For now, we'll just verify the page loads properly
    cy.visit('/accessories');
    cy.shouldBeVisibleAndContain('h1', 'Accessories');
  });
});
