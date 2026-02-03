import { apiCache } from '../../utils/cache';

export const apiMiddleware = (store) => (next) => (action) => {
  if (action.type === 'API/CALL') {
    const { endpoint, method, data, successType, failureType, cacheKey } = action.meta;
    
    // Check cache first
    if (cacheKey && apiCache.has(cacheKey)) {
      const cachedData = apiCache.get(cacheKey);
      store.dispatch({
        type: successType,
        payload: cachedData,
      });
      return;
    }

    // Make API call
    fetch(endpoint, {
      method,
      headers: {
        'Content-Type': 'application/json',
      },
      body: data ? JSON.stringify(data) : undefined,
    })
      .then((response) => {
        if (!response.ok) {
          throw new Error(response.statusText);
        }
        return response.json();
      })
      .then((data) => {
        // Cache the response if needed
        if (cacheKey) {
          apiCache.set(cacheKey, data);
        }
        
        store.dispatch({
          type: successType,
          payload: data,
        });
      })
      .catch((error) => {
        store.dispatch({
          type: failureType,
          payload: error.message,
        });
      });
  }

  return next(action);
};
