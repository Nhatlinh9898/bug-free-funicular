from ai_library_reader import AILibraryReader
import json

def test_ai_reader():
    # Test with example ISBN
    test_isbn = "9780140328721"
    
    # Initialize AI reader
    ai_reader = AILibraryReader()
    
    # Process book
    result = ai_reader.process_book(test_isbn)
    
    # Print results
    print("\nBook Information:")
    print("-" * 50)
    print(f"Title: {result['title']}")
    print(f"Author: {result['author']}")
    print(f"\nSummary:\n{result['summary']}")
    print(f"\nGenres: {', '.join(result['genres'])}")
    print(f"Year: {result['year']}")

if __name__ == "__main__":
    test_ai_reader()
