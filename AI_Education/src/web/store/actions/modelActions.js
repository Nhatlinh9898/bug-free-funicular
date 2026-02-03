export const fetchModels = () => ({
  type: 'MODEL/FETCH_REQUEST',
  meta: {
    endpoint: '/api/models',
    method: 'GET',
    successType: 'MODEL/FETCH_SUCCESS',
    failureType: 'MODEL/FETCH_FAILURE',
    cacheKey: 'models_list',
  },
});

export const selectModel = (modelId) => ({
  type: 'MODEL/SELECT',
  payload: modelId,
});

export const updateMetrics = (metrics) => ({
  type: 'MODEL/METRICS_UPDATE',
  payload: metrics,
});

export const updateTrainingHistory = (history) => ({
  type: 'MODEL/TRAINING_HISTORY_UPDATE',
  payload: history,
});

export const trainModel = (modelId, config) => ({
  type: 'API/CALL',
  meta: {
    endpoint: `/api/models/${modelId}/train`,
    method: 'POST',
    data: config,
    successType: 'MODEL/TRAIN_SUCCESS',
    failureType: 'MODEL/TRAIN_FAILURE',
  },
});

export const evaluateModel = (modelId, data) => ({
  type: 'API/CALL',
  meta: {
    endpoint: `/api/models/${modelId}/evaluate`,
    method: 'POST',
    data,
    successType: 'MODEL/EVALUATE_SUCCESS',
    failureType: 'MODEL/EVALUATE_FAILURE',
  },
});
