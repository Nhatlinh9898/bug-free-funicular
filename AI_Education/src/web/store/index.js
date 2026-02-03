import { createStore, combineReducers } from 'redux';
import modelReducer from './reducers/modelReducer';
import uiReducer from './reducers/uiReducer';
import authReducer from './reducers/authReducer';

const rootReducer = combineReducers({
  model: modelReducer,
  ui: uiReducer,
  auth: authReducer,
});

const store = createStore(
  rootReducer,
  window.__REDUX_DEVTOOLS_EXTENSION__ && window.__REDUX_DEVTOOLS_EXTENSION__()
);

export default store;
