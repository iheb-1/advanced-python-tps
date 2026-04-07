# TP2: Web Scraping

A comprehensive web scraping project that demonstrates various scraping techniques and data extraction methods.

## Features

- Multiple scraping libraries (BeautifulSoup, Scrapy, Selenium)
- Data extraction and processing
- CSV/JSON output formats
- Rate limiting and ethical scraping
- Error handling and retry mechanisms

## Setup

1. Create a virtual environment:
```bash
python -m venv venv
source venv/bin/activate  # On Windows: venv\Scripts\activate
```

2. Install dependencies:
```bash
pip install -r requirements.txt
```

3. Run the scraper:
```bash
python scraper.py
```

## Scraping Targets

The scraper is configured to extract data from:
- News websites
- E-commerce product pages
- Social media profiles
- Real estate listings

## Output

Scraped data is saved in the `output/` directory:
- `news_articles.csv` - News articles data
- `products.json` - Product information
- `social_posts.csv` - Social media posts
- `listings.json` - Real estate listings

## Configuration

You can modify the scraping targets and settings in `scraper.py`:
- Change URLs to scrape
- Adjust delay between requests
- Modify data extraction rules
- Set output formats

## Ethical Considerations

- Always check robots.txt before scraping
- Implement proper delays between requests
- Respect website terms of service
- Don't overload servers with too many requests
