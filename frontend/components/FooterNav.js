// components/FooterNav.js
import React from 'react';
import { View, TouchableOpacity, StyleSheet } from 'react-native';
import Icon from 'react-native-vector-icons/MaterialIcons';

const FooterNav = ({ activeScreen, onHomePress, onCartPress, onCheckoutPress }) => {
  return (
    <View style={styles.footer}>
      {/* Home Button */}
      <TouchableOpacity 
        style={[styles.navButton, activeScreen === 'home' && styles.activeButton]}
        onPress={onHomePress}
      >
        <Icon 
          name="home" 
          size={28} 
          color={activeScreen === 'home' ? '#1B3A13' : '#666'} 
        />
      </TouchableOpacity>

      {/* Cart Button */}
      <TouchableOpacity 
        style={[styles.navButton, activeScreen === 'cart' && styles.activeButton]}
        onPress={onCartPress}
      >
        <Icon 
          name="shopping-cart" 
          size={28} 
          color={activeScreen === 'cart' ? '#1B3A13' : '#666'} 
        />
        {/* Optional: Show cart item count badge */}
      </TouchableOpacity>

      {/* Checkout Button */}
      <TouchableOpacity 
        style={[styles.navButton, activeScreen === 'checkout' && styles.activeButton]}
        onPress={onCheckoutPress}
      >
        <Icon 
          name="payment" 
          size={28} 
          color={activeScreen === 'checkout' ? '#1B3A13' : '#666'} 
        />
      </TouchableOpacity>
    </View>
  );
};

const styles = StyleSheet.create({
  footer: {
    flexDirection: 'row',
    justifyContent: 'space-around',
    alignItems: 'center',
    backgroundColor: '#FFFFFF',
    borderTopWidth: 1,
    borderTopColor: '#E0E0E0',
    paddingVertical: 15,
    paddingHorizontal: 20,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: -2 },
    shadowOpacity: 0.1,
    shadowRadius: 3,
    elevation: 5,
  },
  navButton: {
    alignItems: 'center',
    justifyContent: 'center',
    padding: 10,
    borderRadius: 10,
  },
  activeButton: {
    backgroundColor: '#F1F8F1',
  },
});

export default FooterNav;