"""
Script to check if the API server is running and list available endpoints.
"""
import requests
import sys
from typing import Dict, Any, List

def check_api_health() -> bool:
    """Check if the API server is running."""
    try:
        response = requests.get("http://127.0.0.1:8000/api/health")
        if response.status_code == 200:
            return True, "API is running"
        return False, f"API returned status code: {response.status_code}"
    except requests.exceptions.ConnectionError:
        return False, "Could not connect to the API server. Is it running?"

def list_api_endpoints() -> Dict[str, Any]:
    """List all available API endpoints."""
    try:
        response = requests.get("http://127.0.0.1:8000/openapi.json")
        response.raise_for_status()
        return response.json()
    except requests.exceptions.RequestException as e:
        return {"error": f"Failed to fetch API documentation: {str(e)}"}

def print_available_endpoints(openapi_spec: Dict[str, Any]) -> None:
    """Print available API endpoints in a user-friendly format."""
    if "error" in openapi_spec:
        print(openapi_spec["error"])
        return
    
    print("\nAvailable API Endpoints:")
    print("=" * 50)
    
    paths = openapi_spec.get("paths", {})
    for path, methods in paths.items():
        for method, details in methods.items():
            if method in ["get", "post", "put", "delete", "patch"]:
                print(f"{method.upper()} {path}")
                print(f"  {details.get('summary', 'No description')}")
                print()

def main():
    """Main function to check API status and list endpoints."""
    print("Checking API status...")
    is_healthy, message = check_api_health()
    
    if is_healthy:
        print("✅", message)
        print("\nFetching API documentation...")
        openapi_spec = list_api_endpoints()
        print_available_endpoints(openapi_spec)
    else:
        print("❌", message)
        print("\nTo start the API server, run:")
        print("  uvicorn gemma.gm.content.api:app --reload")

if __name__ == "__main__":
    main()
