import requests
import json
from typing import Dict, Any, Optional, List
from config import API_CONFIG
from cache import CacheManager

class APIConnector:
    def __init__(self, base_url: str = None, cache_manager: CacheManager = None):
        self.base_url = base_url or API_CONFIG['base_url']
        self.cache = cache_manager or CacheManager()
        self.headers = {
            'Content-Type': 'application/json',
            'Authorization': f"Bearer {API_CONFIG['api_key']}"
        }

    def _get_full_url(self, endpoint: str) -> str:
        """Get full URL for API endpoint"""
        return f"{self.base_url}/{endpoint.lstrip('/')}"

    def _handle_response(self, response: requests.Response) -> Dict[str, Any]:
        """Handle API response"""
        if response.status_code == 200:
            return response.json()
        else:
            raise Exception(f"API Error {response.status_code}: {response.text}")

    @staticmethod
    def _validate_response(response: Dict[str, Any], expected_keys: List[str]) -> None:
        """Validate API response contains expected keys"""
        missing_keys = [key for key in expected_keys if key not in response]
        if missing_keys:
            raise ValueError(f"Missing required keys: {missing_keys}")

    def get(self, endpoint: str, params: Dict[str, Any] = None, cache_key: str = None) -> Dict[str, Any]:
        """Make GET request to API"""
        # Check cache first if cache key is provided
        if cache_key:
            cached_data = self.cache.get(cache_key)
            if cached_data:
                return cached_data

        response = requests.get(
            self._get_full_url(endpoint),
            headers=self.headers,
            params=params
        )

        result = self._handle_response(response)
        
        # Cache the result if cache key is provided
        if cache_key:
            self.cache.set(cache_key, result)
        
        return result

    def post(self, endpoint: str, data: Dict[str, Any], cache_key: str = None) -> Dict[str, Any]:
        """Make POST request to API"""
        response = requests.post(
            self._get_full_url(endpoint),
            headers=self.headers,
            json=data
        )
        return self._handle_response(response)

    def put(self, endpoint: str, data: Dict[str, Any]) -> Dict[str, Any]:
        """Make PUT request to API"""
        response = requests.put(
            self._get_full_url(endpoint),
            headers=self.headers,
            json=data
        )
        return self._handle_response(response)

    def delete(self, endpoint: str) -> Dict[str, Any]:
        """Make DELETE request to API"""
        response = requests.delete(
            self._get_full_url(endpoint),
            headers=self.headers
        )
        return self._handle_response(response)

    def batch_request(self, endpoints: List[str], method: str = 'get', 
                     params: List[Dict[str, Any]] = None) -> List[Dict[str, Any]]:
        """Make batch requests to API"""
        results = []
        for i, endpoint in enumerate(endpoints):
            try:
                if method.lower() == 'get':
                    result = self.get(endpoint, params[i] if params else None)
                elif method.lower() == 'post':
                    result = self.post(endpoint, params[i])
                elif method.lower() == 'put':
                    result = self.put(endpoint, params[i])
                elif method.lower() == 'delete':
                    result = self.delete(endpoint)
                results.append(result)
            except Exception as e:
                results.append({
                    'error': str(e),
                    'endpoint': endpoint,
                    'method': method
                })
        return results

    def stream_data(self, endpoint: str, batch_size: int = 100, 
                   callback: callable = None) -> List[Dict[str, Any]]:
        """Stream data from API in batches"""
        all_data = []
        params = {'limit': batch_size}
        
        while True:
            response = self.get(endpoint, params)
            batch = response.get('data', [])
            
            if not batch:
                break
            
            if callback:
                callback(batch)
            
            all_data.extend(batch)
            
            # Get next page token if available
            next_token = response.get('next_token')
            if not next_token:
                break
            
            params['next_token'] = next_token
        
        return all_data

    def validate_api_response(self, response: Dict[str, Any], schema: Dict[str, Any]) -> bool:
        """Validate API response against schema"""
        for key, expected_type in schema.items():
            if key not in response:
                return False
            if not isinstance(response[key], expected_type):
                return False
        return True
