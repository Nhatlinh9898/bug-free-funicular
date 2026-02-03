import os
import json
from typing import Dict, Any, Optional
from datetime import datetime, timedelta
from config import PROCESSING_CONFIG

class CacheManager:
    def __init__(self, cache_dir: str = None):
        self.cache_dir = cache_dir or PROCESSING_CONFIG['cache']['directory']
        if not os.path.exists(self.cache_dir):
            os.makedirs(self.cache_dir)

    def _get_cache_path(self, key: str) -> str:
        """Get full path for cache file"""
        return os.path.join(self.cache_dir, f'{key}.json')

    def _is_cache_valid(self, cache_path: str, max_age: int) -> bool:
        """Check if cache is still valid"""
        if not os.path.exists(cache_path):
            return False
        
        modified_time = os.path.getmtime(cache_path)
        current_time = datetime.now().timestamp()
        age = current_time - modified_time
        return age <= max_age

    def get(self, key: str, max_age: int = None) -> Optional[Dict[str, Any]]:
        """Get cached data"""
        cache_path = self._get_cache_path(key)
        
        if not max_age or self._is_cache_valid(cache_path, max_age):
            try:
                with open(cache_path, 'r') as f:
                    return json.load(f)
            except (FileNotFoundError, json.JSONDecodeError):
                pass
        return None

    def set(self, key: str, data: Dict[str, Any], max_age: int = None) -> None:
        """Set data in cache"""
        cache_path = self._get_cache_path(key)
        with open(cache_path, 'w') as f:
            json.dump(data, f, indent=4, default=str)

    def delete(self, key: str) -> None:
        """Delete cached data"""
        cache_path = self._get_cache_path(key)
        try:
            os.remove(cache_path)
        except FileNotFoundError:
            pass

    def clear(self) -> None:
        """Clear all cached data"""
        for file in os.listdir(self.cache_dir):
            if file.endswith('.json'):
                os.remove(os.path.join(self.cache_dir, file))

    def get_cache_size(self) -> int:
        """Get total size of cache in bytes"""
        total_size = 0
        for file in os.listdir(self.cache_dir):
            if file.endswith('.json'):
                total_size += os.path.getsize(os.path.join(self.cache_dir, file))
        return total_size

    def list_cached_items(self) -> List[str]:
        """List all cached items"""
        return [f.replace('.json', '') for f in os.listdir(self.cache_dir) if f.endswith('.json')]

    def cache_stats(self) -> Dict[str, Any]:
        """Get cache statistics"""
        return {
            'total_items': len(self.list_cached_items()),
            'total_size_bytes': self.get_cache_size(),
            'cache_directory': self.cache_dir,
            'max_cache_size': PROCESSING_CONFIG['cache']['max_size'],
            'default_cache_ttl': PROCESSING_CONFIG['cache']['default_ttl']
        }

    def cache_decorator(self, max_age: int = None):
        """Decorator for caching function results"""
        def decorator(func):
            def wrapper(*args, **kwargs):
                # Create cache key based on function name and arguments
                key = f"{func.__name__}_{str(args)}_{str(kwargs)}"
                
                # Try to get from cache
                cached_result = self.get(key, max_age)
                if cached_result is not None:
                    return cached_result
                
                # If not in cache, compute and cache result
                result = func(*args, **kwargs)
                self.set(key, result, max_age)
                return result
            return wrapper
        return decorator
