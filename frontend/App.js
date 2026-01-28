/*import { useState } from 'react';
import HomeScreen from './screens/HomeScreen';
import LoginScreen from './screens/LoginScreen';
import RegisterScreen from './screens/RegisterScreen';
import Cart from './screens/Cart';
import CheckoutScreen from './screens/CheckoutScreen'; // Add this import
import PlantDetailsScreen from './screens/PlantDetailsScreen';



export default function App() {
  const [screen, setScreen] = useState('login'); // current screen
  const [userId, setUserId] = useState(null);    // logged-in user ID
  const [userEmail, setUserEmail] = useState(null);
  const [currentPlantId, setCurrentPlantId] = useState(null);

  const navigateToPlantDetails = (plantId) => {
    setCurrentPlantId(plantId);
    setScreen('plantDetails');
  };

  // Renders the correct screen based on state
  switch (screen) {
    case 'login':
      return (
        <LoginScreen
          onLoginSuccess={(id) => {
            setUserId(id);
            setScreen('home');
          }}
          onGoRegister={() => setScreen('register')}
        />
      );

    case 'register':
      return (
        <RegisterScreen
          onRegisterSuccess={(id) => {
            setUserId(id);
            setScreen('home');
          }}
          onGoLogin={() => setScreen('login')}
        />
      );

      case 'plantDetails': // Add this case
      return (
        <PlantDetailsScreen
          plantId={currentPlantId}
          userId={userId}
          userEmail={userEmail}
          goHome={() => setScreen('home')}
          goCart={() => setScreen('cart')}
        />
      );


    case 'cart':
      return (
        <Cart
          userId={userId}
          goHome={() => setScreen('home')}
          goCheckout={() => setScreen('checkout')} //
        />
      );

      case 'checkout': // Add this case
      return (
        <CheckoutScreen
          userId={userId}
          goHome={() => setScreen('home')}
          goCart={() => setScreen('cart')}
        />
      );

    case 'home':
    default:
      return (
        <HomeScreen
          userId={userId}
          goCart={() => setScreen('cart')}
          navigateToPlantDetails={navigateToPlantDetails} // ✅ Make sure this is passed
        />
      );
  }
}*/
import { useState, useEffect } from 'react';
import ConnectionTest from './screens/ConnectionTest'; // Add this import
import HomeScreen from './screens/HomeScreen';
import LoginScreen from './screens/LoginScreen';
import RegisterScreen from './screens/RegisterScreen';
import Cart from './screens/Cart';
import CheckoutScreen from './screens/CheckoutScreen';
import PlantDetailsScreen from './screens/PlantDetailsScreen';

export default function App() {
  const [screen, setScreen] = useState('connectionTest'); // Start with connection test
  const [userId, setUserId] = useState(null);
  const [userEmail, setUserEmail] = useState(null);
  const [currentPlantId, setCurrentPlantId] = useState(null);

  const navigateToPlantDetails = (plantId) => {
    setCurrentPlantId(plantId);
    setScreen('plantDetails');
  };

  // Renders the correct screen based on state
  switch (screen) {
    case 'connectionTest':
      return (
        <ConnectionTest
          onSuccess={() => setScreen('login')}
        />
      );

    case 'login':
      return (
        <LoginScreen
          onLoginSuccess={(id) => {
            setUserId(id);
            setScreen('home');
          }}
          onGoRegister={() => setScreen('register')}
        />
      );

    case 'register':
      return (
        <RegisterScreen
          onRegisterSuccess={(id) => {
            setUserId(id);
            setScreen('home');
          }}
          onGoLogin={() => setScreen('login')}
        />
      );
      case 'home':
    default:
      return (
        <HomeScreen
          userId={userId}
          goCart={() => setScreen('cart')}
          goCheckout={() => setScreen('checkout')}
          navigateToPlantDetails={navigateToPlantDetails} // ✅ Make sure this is passed
        />
      );
      case 'plantDetails': // Add this case
      return (
        <PlantDetailsScreen
          plantId={currentPlantId}
          userId={userId}
          userEmail={userEmail}
          goHome={() => setScreen('home')}
          goCart={() => setScreen('cart')}
          goCheckout={() => setScreen('checkout')}
        />
      );

      case 'cart':
      return (
        <Cart
          userId={userId}
          goHome={() => setScreen('home')}
          goCheckout={() => setScreen('checkout')}
        />
      );
      case 'checkout': // Add this case
      return (
        <CheckoutScreen
          userId={userId}
          goHome={() => setScreen('home')}
          goCart={() => setScreen('cart')}
        />
      );


    // ... rest of your cases remain the same
    // ...
  }
}
