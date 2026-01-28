// storage.js - Unified storage for browser and mobile

let storage;

if (typeof window !== 'undefined' && window.localStorage) {
  // Browser environment
  storage = {
    getItem: (key) => {
      return new Promise((resolve) => {
        resolve(localStorage.getItem(key));
      });
    },
    setItem: (key, value) => {
      return new Promise((resolve) => {
        localStorage.setItem(key, value);
        resolve();
      });
    },
    removeItem: (key) => {
      return new Promise((resolve) => {
        localStorage.removeItem(key);
        resolve();
      });
    },
    clear: () => {
      return new Promise((resolve) => {
        localStorage.clear();
        resolve();
      });
    },
  };
} else {
  // Mobile environment - dynamically import AsyncStorage
  storage = {
    getItem: async (key) => {
      const AsyncStorage = require('@react-native-async-storage/async-storage').default;
      return await AsyncStorage.getItem(key);
    },
    setItem: async (key, value) => {
      const AsyncStorage = require('@react-native-async-storage/async-storage').default;
      return await AsyncStorage.setItem(key, value);
    },
    removeItem: async (key) => {
      const AsyncStorage = require('@react-native-async-storage/async-storage').default;
      return await AsyncStorage.removeItem(key);
    },
    clear: async () => {
      const AsyncStorage = require('@react-native-async-storage/async-storage').default;
      return await AsyncStorage.clear();
    },
  };
}

export default storage;