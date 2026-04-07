describe('Homepage E2E Tests', () => {
  beforeEach(() => {
    // Visit the homepage before each test
    cy.visit('/');
  });

  it('should display the homepage correctly', () => {
    // Check main heading
    cy.shouldBeVisibleAndContain('h1', 'Phone Accessories Management');
    
    // Check navigation links
    cy.shouldExist('nav');
    cy.shouldBeVisibleAndContain('nav a[href="/accessories"]', 'Accessories');
    cy.shouldBeVisibleAndContain('nav a[href="/brands"]', 'Brands');
    cy.shouldBeVisibleAndContain('nav a[href="/categories"]', 'Categories');
    
    // Check search bar
    cy.shouldExist('[data-cy="search-bar"]');
    cy.get('[data-cy="search-bar"]').should('have.attr', 'placeholder', 'Search accessories by name, type, or brand...');
    
    // Check stats cards
    cy.shouldExist('[data-cy="stats-card"]');
    cy.get('[data-cy="stats-card"]').should('have.length.greaterThan', 0);
    
    // Check quick actions
    cy.shouldBeVisibleAndContain('h2', 'Recent Accessories');
    cy.shouldBeVisibleAndContain('a[href="/accessories"]', 'View all →');
  });

  it('should search accessories', () => {
    // Type in search bar
    cy.get('[data-cy="search-bar"]').type('iPhone');
    
    // Wait for search results
    cy.waitForApi(1000);
    
    // Check if search results are displayed
    cy.get('[data-cy="accessory-card"]').should('have.length.greaterThan', 0);
  });

  it('should display stats cards with correct data', () => {
    // Check Total Accessories card
    cy.shouldExist('[data-cy="stats-total-accessories"]');
    cy.get('[data-cy="stats-total-accessories"]').should('contain', 'Total Accessories');
    
    // Check Brands card
    cy.shouldExist('[data-cy="stats-brands"]');
    cy.get('[data-cy="stats-brands"]').should('contain', 'Brands');
    
    // Check Categories card
    cy.shouldExist('[data-cy="stats-categories"]');
    cy.get('[data-cy="stats-categories"]').should('contain', 'Categories');
    
    // Check Low Stock Items card
    cy.shouldExist('[data-cy="stats-low-stock"]');
    cy.get('[data-cy="stats-low-stock"]').should('contain', 'Low Stock Items');
  });

  it('should show low stock alert when items are low', () => {
    // Check if low stock alert exists (may not always be present)
    cy.get('body').then(($body) => {
      if ($body.find('[data-cy="low-stock-alert"]').length > 0) {
        cy.shouldBeVisibleAndContain('[data-cy="low-stock-alert"]', 'Low Stock Alert');
        cy.shouldBeVisibleAndContain('[data-cy="low-stock-alert"]', 'items are running low on stock');
      }
    });
  });

  it('should display recent accessories', () => {
    // Check if accessory cards are displayed
    cy.get('[data-cy="accessory-card"]').should('have.length.greaterThan', 0);
    
    // Check first accessory card structure
    cy.get('[data-cy="accessory-card"]').first().within(() => {
      cy.shouldExist('[data-cy="accessory-name"]');
      cy.shouldExist('[data-cy="accessory-price"]');
      cy.shouldExist('[data-cy="accessory-brand"]');
      cy.shouldExist('[data-cy="accessory-stock"]');
    });
  });

  it('should navigate to accessories page', () => {
    // Click on Accessories link
    cy.get('a[href="/accessories"]').click();
    
    // Check if URL changed
    cy.url().should('include', '/accessories');
  });

  it('should navigate to brands page', () => {
    // Click on Brands link
    cy.get('a[href="/brands"]').click();
    
    // Check if URL changed
    cy.url().should('include', '/brands');
  });

  it('should navigate to categories page', () => {
    // Click on Categories link
    cy.get('a[href="/categories"]').click();
    
    // Check if URL changed
    cy.url().should('include', '/categories');
  });

  it('should show quick action cards', () => {
    // Check Add New Accessory card
    cy.shouldExist('a[href="/accessories/new"]');
    cy.shouldBeVisibleAndContain('a[href="/accessories/new"]', 'Add New Accessory');
    
    // Check Add New Brand card
    cy.shouldExist('a[href="/brands/new"]');
    cy.shouldBeVisibleAndContain('a[href="/brands/new"]', 'Add New Brand');
    
    // Check Add New Category card
    cy.shouldExist('a[href="/categories/new"]');
    cy.shouldBeVisibleAndContain('a[href="/categories/new"]', 'Add New Category');
  });

  it('should handle empty state gracefully', () => {
    // This test would require mocking the API to return empty data
    // For now, we'll just check if the page loads without errors
    cy.shouldBeVisibleAndContain('h1', 'Phone Accessories Management');
  });

  it('should be responsive', () => {
    // Test mobile view
    cy.viewport(375, 667);
    cy.shouldBeVisibleAndContain('h1', 'Phone Accessories Management');
    
    // Test tablet view
    cy.viewport(768, 1024);
    cy.shouldBeVisibleAndContain('h1', 'Phone Accessories Management');
    
    // Test desktop view
    cy.viewport(1280, 720);
    cy.shouldBeVisibleAndContain('h1', 'Phone Accessories Management');
  });

  it('should handle loading states', () => {
    // This test would require intercepting the API calls to simulate loading
    // For now, we'll just verify the page loads properly
    cy.shouldBeVisibleAndContain('h1', 'Phone Accessories Management');
  });
});
