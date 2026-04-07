import requests
from bs4 import BeautifulSoup
import json
import csv
import time
import random
from urllib.parse import urljoin, urlparse
from datetime import datetime
import os
from typing import List, Dict, Any


class WebScraper:
    def __init__(self):
        self.session = requests.Session()
        self.session.headers.update({
            'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36'
        })
        self.output_dir = "output"
        self.create_output_directory()
        
    def create_output_directory(self):
        """Create output directory if it doesn't exist"""
        if not os.path.exists(self.output_dir):
            os.makedirs(self.output_dir)
    
    def get_page(self, url: str, delay: float = 1.0) -> BeautifulSoup:
        """Get page content with delay and error handling"""
        try:
            time.sleep(delay)
            response = self.session.get(url, timeout=10)
            response.raise_for_status()
            return BeautifulSoup(response.content, 'html.parser')
        except requests.RequestException as e:
            print(f"Error fetching {url}: {e}")
            return None
    
    def scrape_news_articles(self):
        """Scrape news articles from a news website"""
        print("Scraping news articles...")
        
        # Example news website (using a placeholder for demonstration)
        base_url = "https://news.example.com"
        articles = []
        
        # This is a demonstration - replace with actual news site
        soup = self.get_page(base_url)
        if not soup:
            print("Failed to fetch news page")
            return
        
        # Example extraction logic (adjust based on actual website structure)
        article_elements = soup.find_all('article', class_='news-item')
        
        for article in article_elements:
            try:
                title = article.find('h2').get_text(strip=True) if article.find('h2') else "No title"
                link = article.find('a')['href'] if article.find('a') else ""
                full_link = urljoin(base_url, link)
                summary = article.find('p').get_text(strip=True) if article.find('p') else "No summary"
                
                articles.append({
                    'title': title,
                    'link': full_link,
                    'summary': summary,
                    'scraped_at': datetime.now().isoformat()
                })
                
            except Exception as e:
                print(f"Error processing article: {e}")
                continue
        
        # Save to CSV
        self.save_to_csv(articles, 'news_articles.csv', ['title', 'link', 'summary', 'scraped_at'])
        print(f"Scraped {len(articles)} news articles")
    
    def scrape_products(self):
        """Scrape product information from an e-commerce site"""
        print("Scraping products...")
        
        # Example e-commerce site
        products = []
        
        # Simulate product data for demonstration
        sample_products = [
            {
                'name': 'Laptop Pro 15"',
                'price': 1299.99,
                'rating': 4.5,
                'availability': 'In Stock',
                'description': 'High-performance laptop with 15-inch display'
            },
            {
                'name': 'Wireless Mouse',
                'price': 29.99,
                'rating': 4.2,
                'availability': 'In Stock',
                'description': 'Ergonomic wireless mouse with long battery life'
            },
            {
                'name': 'USB-C Hub',
                'price': 49.99,
                'rating': 4.7,
                'availability': 'Limited Stock',
                'description': 'Multi-port USB-C hub with HDMI and USB 3.0'
            }
        ]
        
        # In a real scenario, you would scrape actual product pages
        products = sample_products
        
        # Save to JSON
        self.save_to_json(products, 'products.json')
        print(f"Scraped {len(products)} products")
    
    def scrape_social_media(self):
        """Scrape social media posts (public content only)"""
        print("Scraping social media posts...")
        
        posts = []
        
        # Simulate social media data for demonstration
        sample_posts = [
            {
                'username': 'tech_enthusiast',
                'content': 'Just discovered this amazing Python library for web scraping! #Python #WebScraping',
                'likes': 156,
                'shares': 23,
                'timestamp': '2024-01-15T10:30:00Z'
            },
            {
                'username': 'data_scientist',
                'content': 'Working on a new machine learning project. The results are promising! 🚀',
                'likes': 89,
                'shares': 12,
                'timestamp': '2024-01-15T14:22:00Z'
            }
        ]
        
        # In a real scenario, you would use official APIs or scrape public profiles
        posts = sample_posts
        
        # Save to CSV
        self.save_to_csv(posts, 'social_posts.csv', ['username', 'content', 'likes', 'shares', 'timestamp'])
        print(f"Scraped {len(posts)} social media posts")
    
    def scrape_real_estate(self):
        """Scrape real estate listings"""
        print("Scraping real estate listings...")
        
        listings = []
        
        # Simulate real estate data for demonstration
        sample_listings = [
            {
                'title': 'Modern Apartment in City Center',
                'price': 250000,
                'bedrooms': 2,
                'bathrooms': 1,
                'area_sqm': 75,
                'location': 'City Center',
                'description': 'Beautiful modern apartment with great city views'
            },
            {
                'title': 'Spacious Family House',
                'price': 450000,
                'bedrooms': 4,
                'bathrooms': 2,
                'area_sqm': 150,
                'location': 'Suburbs',
                'description': 'Perfect family home with garden and garage'
            }
        ]
        
        # In a real scenario, you would scrape actual real estate websites
        listings = sample_listings
        
        # Save to JSON
        self.save_to_json(listings, 'listings.json')
        print(f"Scraped {len(listings)} real estate listings")
    
    def save_to_csv(self, data: List[Dict[str, Any]], filename: str, fieldnames: List[str]):
        """Save data to CSV file"""
        filepath = os.path.join(self.output_dir, filename)
        
        with open(filepath, 'w', newline='', encoding='utf-8') as csvfile:
            writer = csv.DictWriter(csvfile, fieldnames=fieldnames)
            writer.writeheader()
            writer.writerows(data)
    
    def save_to_json(self, data: List[Dict[str, Any]], filename: str):
        """Save data to JSON file"""
        filepath = os.path.join(self.output_dir, filename)
        
        with open(filepath, 'w', encoding='utf-8') as jsonfile:
            json.dump(data, jsonfile, indent=2, ensure_ascii=False)
    
    def run_all_scrapers(self):
        """Run all scraping functions"""
        print("Starting web scraping...")
        print("=" * 50)
        
        try:
            self.scrape_news_articles()
            time.sleep(2)
            
            self.scrape_products()
            time.sleep(2)
            
            self.scrape_social_media()
            time.sleep(2)
            
            self.scrape_real_estate()
            
        except KeyboardInterrupt:
            print("\nScraping interrupted by user")
        except Exception as e:
            print(f"Error during scraping: {e}")
        
        print("=" * 50)
        print("Scraping completed!")
        print(f"Check the '{self.output_dir}' directory for results.")


def main():
    """Main function to run the scraper"""
    scraper = WebScraper()
    scraper.run_all_scrapers()


if __name__ == "__main__":
    main()
