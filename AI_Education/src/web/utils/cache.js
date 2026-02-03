class Cache {
  constructor(maxAge = 60000) { // 1 minute default
    this.maxAge = maxAge;
    this.storage = {};
  }

  set(key, value, ttl = this.maxAge) {
    const expiresAt = Date.now() + ttl;
    this.storage[key] = {
      value,
      expiresAt,
    };
  }

  get(key) {
    const item = this.storage[key];
    if (!item) return null;

    if (Date.now() > item.expiresAt) {
      this.delete(key);
      return null;
    }

    return item.value;
  }

  delete(key) {
    delete this.storage[key];
  }

  clear() {
    this.storage = {};
  }

  has(key) {
    const item = this.storage[key];
    if (!item) return false;

    return Date.now() <= item.expiresAt;
  }

  size() {
    return Object.keys(this.storage).length;
  }

  keys() {
    return Object.keys(this.storage).filter(key => this.has(key));
  }
}

export const createCache = (maxAge) => new Cache(maxAge);

// Create default caches
export const apiCache = createCache(60000); // 1 minute
export const modelCache = createCache(300000); // 5 minutes
export const userCache = createCache(900000); // 15 minutes
