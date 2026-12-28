// Redux store is the central maintainer of application state
import { createStore } from 'redux';

// First step: Initialize the state
const initialState = { count: 0 };

// Second step: Create reducer function that determines how application state changes
// Based on dispatch action
const counterReducer = (state = initialState, action) => {
  switch (action.type) {
    case 'INCREMENT':
      console.log('Incrementing');
      return { count: state.count + 1 };
    case 'DECREMENT':
      console.log('Decrementing');
      return { count: state.count - 1 };
    case 'RESET':
      console.log('Resetting');
      return initialState;
    default:
      return state;
  }
};

// Third step: Create store
const store = createStore(counterReducer);

export default store;