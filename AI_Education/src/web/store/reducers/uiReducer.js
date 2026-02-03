const initialState = {
  theme: 'light',
  notifications: [],
  modal: {
    isOpen: false,
    content: null,
  },
  sidebar: {
    isOpen: true,
    width: 250,
  },
  loading: false,
};

export const uiReducer = (state = initialState, action) => {
  switch (action.type) {
    case 'UI/TOGGLE_THEME':
      return {
        ...state,
        theme: action.payload,
      };

    case 'UI/ADD_NOTIFICATION':
      return {
        ...state,
        notifications: [
          ...state.notifications,
          {
            id: Date.now(),
            message: action.payload.message,
            type: action.payload.type || 'info',
            duration: action.payload.duration || 3000,
          },
        ],
      };

    case 'UI/REMOVE_NOTIFICATION':
      return {
        ...state,
        notifications: state.notifications.filter(
          (notification) => notification.id !== action.payload
        ),
      };

    case 'UI/TOGGLE_MODAL':
      return {
        ...state,
        modal: {
          isOpen: action.payload.isOpen,
          content: action.payload.content,
        },
      };

    case 'UI/TOGGLE_SIDEBAR':
      return {
        ...state,
        sidebar: {
          ...state.sidebar,
          isOpen: action.payload,
        },
      };

    case 'UI/SET_LOADING':
      return {
        ...state,
        loading: action.payload,
      };

    default:
      return state;
  }
};
