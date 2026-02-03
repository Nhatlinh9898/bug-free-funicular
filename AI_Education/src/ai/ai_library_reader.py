import requests
import json
from transformers import pipeline
from config.config_manager import ConfigManager

class AILibraryReader:
    def __init__(self):
        self.config = ConfigManager()
        self.summarizer = pipeline("summarization")
        self.qa_model = pipeline("question-answering")
        self.openlibrary_url = "https://openlibrary.org/api/books"

    def search_book(self, isbn):
        """Search for a book using ISBN"""
        params = {
            "bibkeys": f"ISBN:{isbn}",
            "format": "json"
        }
        response = requests.get(self.openlibrary_url, params=params)
        return response.json()

    def fetch_book_content(self, book_id):
        """Fetch book content from Open Library"""
        url = f"https://openlibrary.org/works/{book_id}.json"
        response = requests.get(url)
        return response.json()

    def summarize_content(self, text):
        """Summarize book content using AI"""
        summary = self.summarizer(text, max_length=150, min_length=30, do_sample=False)
        return summary[0]['summary_text']

    def answer_question(self, question, context):
        """Answer questions about the book content"""
        result = self.qa_model(question=question, context=context)
        return result['answer']

    def process_book(self, isbn):
        """Process a book from ISBN to AI analysis"""
        # Search for book
        book_data = self.search_book(isbn)
        if not book_data:
            return "Book not found"

        # Get book ID
        book_id = list(book_data.keys())[0]
        
        # Fetch book content
        book_content = self.fetch_book_content(book_id)
        
        # Generate summary
        summary = self.summarize_content(book_content.get('description', ''))
        
        return {
            "title": book_content.get('title', ''),
            "author": book_content.get('author_name', [''])[0],
            "summary": summary,
            "genres": book_content.get('subjects', []),
            "year": book_content.get('first_publish_year', '')
        }

if __name__ == "__main__":
    # Test with example ISBN
    isbn = "9780140328721"
    ai_reader = AILibraryReader()
    result = ai_reader.process_book(isbn)
    print(json.dumps(result, indent=2))
