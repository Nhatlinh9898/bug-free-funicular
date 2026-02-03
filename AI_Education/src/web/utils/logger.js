const levels = {
  debug: 0,
  info: 1,
  warn: 2,
  error: 3,
};

const colors = {
  debug: '#8e44ad',
  info: '#3498db',
  warn: '#f1c40f',
  error: '#e74c3c',
};

const logStyles = {
  debug: `color: ${colors.debug}; font-weight: bold;`,
  info: `color: ${colors.info}; font-weight: bold;`,
  warn: `color: ${colors.warn}; font-weight: bold;`,
  error: `color: ${colors.error}; font-weight: bold;`,
};

const Logger = (config) => {
  const { logLevel = 'info' } = config;
  const currentLevel = levels[logLevel];

  const shouldLog = (level) => levels[level] >= currentLevel;

  return {
    debug: (...args) => {
      if (shouldLog('debug')) {
        console.log(`%c[DEBUG]`, logStyles.debug, ...args);
      }
    },
    info: (...args) => {
      if (shouldLog('info')) {
        console.log(`%c[INFO]`, logStyles.info, ...args);
      }
    },
    warn: (...args) => {
      if (shouldLog('warn')) {
        console.warn(`%c[WARN]`, logStyles.warn, ...args);
      }
    },
    error: (...args) => {
      if (shouldLog('error')) {
        console.error(`%c[ERROR]`, logStyles.error, ...args);
      }
    },
  };
};

const logger = Logger({
  logLevel: process.env.NODE_ENV === 'production' ? 'info' : 'debug',
});

export default logger;
