const environment = process.env.NODE_ENV || 'development';

const config = {
  development: {
    api: {
      baseUrl: 'http://localhost:5000/api',
      timeout: 10000,
    },
    app: {
      theme: 'light',
      version: '1.0.0-dev',
      logLevel: 'debug',
    },
  },
  production: {
    api: {
      baseUrl: 'https://api.ai-education.com',
      timeout: 5000,
    },
    app: {
      theme: 'light',
      version: '1.0.0',
      logLevel: 'info',
    },
  },
};

export default config[environment];
