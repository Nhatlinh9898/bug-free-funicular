const initialState = {
  models: [],
  selectedModel: null,
  loading: false,
  error: null,
  metrics: {},
  trainingHistory: [],
};

export const modelReducer = (state = initialState, action) => {
  switch (action.type) {
    case 'MODEL/FETCH_REQUEST':
      return {
        ...state,
        loading: true,
        error: null,
      };

    case 'MODEL/FETCH_SUCCESS':
      return {
        ...state,
        loading: false,
        models: action.payload,
      };

    case 'MODEL/FETCH_FAILURE':
      return {
        ...state,
        loading: false,
        error: action.payload,
      };

    case 'MODEL/SELECT':
      return {
        ...state,
        selectedModel: action.payload,
      };

    case 'MODEL/METRICS_UPDATE':
      return {
        ...state,
        metrics: action.payload,
      };

    case 'MODEL/TRAINING_HISTORY_UPDATE':
      return {
        ...state,
        trainingHistory: action.payload,
      };

    default:
      return state;
  }
};
