/*
// frontend/screens/Cart.js
import { useEffect, useState } from 'react';
import { View, Text, FlatList, StyleSheet, SafeAreaView, TouchableOpacity, StatusBar, Alert } from 'react-native';
import axios from 'axios';
import FooterNav from '../components/FooterNav';

const API_URL = 'http://localhost:5000';

export default function Cart({ userId, goHome, goCheckout }) {
  const [cart, setCart] = useState([]);
  const [total, setTotal] = useState(0);
  const [cartItemCount, setCartItemCount] = useState(0);

  useEffect(() => {
    if (userId) fetchCart();
  }, [userId]);

  const fetchCart = async () => {
    try {
      const res = await axios.get(`${API_URL}/api/cart/${userId}`);
      const items = res.data.items || [];
      setCart(items);
      calculateTotal(items);
      setCartItemCount(items.reduce((sum, item) => sum + item.quantity, 0));
    } catch (err) {
      console.log('Error fetching cart:', err);
    }
  };

  const calculateTotal = (items) => {
    const sum = items.reduce((acc, item) => acc + (item.price * item.quantity), 0);
    setTotal(sum.toFixed(2));
  };

  // ─── NEW HANDLERS ─── 
  const handleIncrease = async (plantId, name, price) => {
    try {
      await axios.post(`${API_URL}/api/cart/add`, { userId, plant: { _id: plantId, name, price } });
      fetchCart();
    } catch (err) { console.log(err); }
  };

  const handleDecrease = async (plantId) => {
    try {
      await axios.post(`${API_URL}/api/cart/remove-one`, { userId, plantId });
      fetchCart();
    } catch (err) { console.log(err); }
  };

  const handleRemoveCompletely = async (plantId) => {
    try {
      await axios.post(`${API_URL}/api/cart/remove`, { userId, plantId });
      fetchCart();
    } catch (err) { console.log(err); }
  };

  return (
    <SafeAreaView style={styles.container}>
      <StatusBar barStyle="dark-content" />
      <View style={styles.header}>
        <Text style={styles.title}>My Cart</Text>
        <Text style={styles.subtitle}>{cartItemCount} plants selected</Text>
      </View>

      {!userId || cart.length === 0 ? (
        <View style={styles.center}>
          <Text style={{fontSize: 40, marginBottom: 10}}>🌿</Text>
          <Text style={styles.emptyText}>Your garden is empty</Text>
          <TouchableOpacity style={styles.shopBtn} onPress={goHome}>
            <Text style={styles.shopBtnText}>Start Shopping</Text>
          </TouchableOpacity>
        </View>
      ) : (
        <>
          <FlatList
            data={cart}
            keyExtractor={(item, index) => `${item.plantId}-${index}`}
            contentContainerStyle={styles.listContainer}
            renderItem={({ item }) => (
              <View style={styles.card}>
                <View style={{ flex: 1 }}>
                  <View style={styles.cardHeader}>
                    <Text style={styles.itemName}>{item.name}</Text>
                    <Text style={styles.itemTotal}>${(item.price * item.quantity).toFixed(2)}</Text>
                  </View>
                  
                  <View style={styles.cardDetails}>
                    <Text style={styles.detailLabel}>Unit: ${item.price}</Text>
                    
                    //QUANTITY CONTROLS
                    <View style={styles.controls}>
                      <TouchableOpacity onPress={() => handleDecrease(item.plantId)} style={styles.actionIcon}>
                        <Text style={styles.iconText}>−</Text>
                      </TouchableOpacity>
                      
                      <Text style={styles.qtyText}>{item.quantity}</Text>
                      
                      <TouchableOpacity onPress={() => handleIncrease(item.plantId, item.name, item.price)} style={styles.actionIcon}>
                        <Text style={styles.iconText}>+</Text>
                      </TouchableOpacity>

                      <TouchableOpacity onPress={() => handleRemoveCompletely(item.plantId)} style={[styles.actionIcon, {marginLeft: 15}]}>
                        <Text style={{fontSize: 16}}>🗑️</Text>
                      </TouchableOpacity>
                    </View>
                  </View>
                </View>
              </View>
            )}
          />

          <View style={styles.footerPanel}>
            <View style={styles.row}>
              <Text style={styles.label}>Subtotal</Text>
              <Text style={styles.value}>${total}</Text>
            </View>
            <View style={styles.row}>
              <Text style={styles.label}>Shipping Fee</Text>
              <Text style={styles.value}>$5.00</Text>
            </View>
            <View style={[styles.row, styles.totalRow]}>
              <Text style={styles.totalLabel}>Total</Text>
              <Text style={styles.totalValue}>${(parseFloat(total) + 5).toFixed(2)}</Text>
            </View>
          </View>
        </>
      )}

      <FooterNav
        activeScreen="cart"
        onHomePress={goHome}
        onCartPress={() => {}}
        onCheckoutPress={goCheckout}
        cartItemCount={cartItemCount}
      />
    </SafeAreaView>
  );
}*/
import { useEffect, useState } from 'react';
import { 
  View, Text, FlatList, StyleSheet, SafeAreaView, 
  TouchableOpacity, StatusBar, Alert, ActivityIndicator 
} from 'react-native';
import api from '../api'; 
import FooterNav from '../components/FooterNav';

export default function Cart({ userId, goHome, goCheckout }) {
  const [cart, setCart] = useState([]);
  const [total, setTotal] = useState(0);
  const [cartItemCount, setCartItemCount] = useState(0);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (userId) {
      fetchCart();
    } else {
      setLoading(false);
    }
  }, [userId]);

  const fetchCart = async () => {
    try {
      setLoading(true);
      const res = await api.get(`/api/cart/${userId}`);
      setCart(res.data.items || []);
      calculateTotal(res.data.items || []);
      setCartItemCount(res.data.totalItems || 0);
    } catch (err) {
      console.log('Error fetching cart:', err);
      Alert.alert('Error', 'Failed to load cart');
    } finally {
      setLoading(false);
    }
  };

  const calculateTotal = (items) => {
    if (!items || items.length === 0) {
      setTotal(0);
      return;
    }
    const sum = items.reduce((acc, item) => {
      const itemTotal = item.itemTotal || (item.price * item.quantity);
      return acc + parseFloat(itemTotal);
    }, 0);
    setTotal(sum.toFixed(2));
  };

  const handleIncrease = async (plantId, name, price) => {
    try {
      await api.post('/api/cart/add', { 
        userId, 
        plantId,
        quantity: 1,
        plantName: name,
        plantPrice: price
      });
      fetchCart();
    } catch (err) { 
      console.log(err);
      Alert.alert('Error', 'Failed to add item');
    }
  };

  const handleDecrease = async (plantId) => {
    try {
      await api.post('/api/cart/remove-one?userId=' + userId + '&plantId=' + plantId);
      fetchCart();
    } catch (err) { 
      console.log(err);
      Alert.alert('Error', 'Failed to remove item');
    }
  };

  const handleRemoveCompletely = async (plantId) => {
    try {
      await api.post('/api/cart/remove?userId=' + userId + '&plantId=' + plantId);
      fetchCart();
    } catch (err) { 
      console.log(err);
      Alert.alert('Error', 'Failed to remove item');
    }
  };

  const handleCheckout = async () => {
    try {
      // Validate cart before checkout
      await api.get(`/api/cart/validate/${userId}`);
      goCheckout();
    } catch (error) {
      Alert.alert('Checkout Error', error.response?.data || 'Cart validation failed');
    }
  };

  if (loading) {
    return (
      <View style={[styles.container, styles.center]}>
        <ActivityIndicator size="large" color="#1B3A13" />
      </View>
    );
  }

  return (
    <SafeAreaView style={styles.container}>
      <StatusBar barStyle="dark-content" />
      <View style={styles.header}>
        <Text style={styles.title}>My Cart</Text>
        <Text style={styles.subtitle}>{cartItemCount} plants selected</Text>
      </View>

      {!userId || cart.length === 0 ? (
        <View style={styles.center}>
          <Text style={{fontSize: 40, marginBottom: 10}}>🌿</Text>
          <Text style={styles.emptyText}>Your garden is empty</Text>
          <TouchableOpacity style={styles.shopBtn} onPress={goHome}>
            <Text style={styles.shopBtnText}>Start Shopping</Text>
          </TouchableOpacity>
        </View>
      ) : (
        <>
          <FlatList
            data={cart}
            keyExtractor={(item, index) => `${item.plantId}-${index}`}
            contentContainerStyle={styles.listContainer}
            renderItem={({ item }) => (
              <View style={styles.card}>
                <View style={{ flex: 1 }}>
                  <View style={styles.cardHeader}>
                    <Text style={styles.itemName}>{item.name}</Text>
                    <Text style={styles.itemTotal}>
                      ${(item.itemTotal || (item.price * item.quantity)).toFixed(2)}
                    </Text>
                  </View>
                  
                  <View style={styles.cardDetails}>
                    <Text style={styles.detailLabel}>Unit: ${item.price}</Text>
                    
                    {/* QUANTITY CONTROLS */}
                    <View style={styles.controls}>
                      <TouchableOpacity 
                        onPress={() => handleDecrease(item.plantId)} 
                        style={styles.actionIcon}
                      >
                        <Text style={styles.iconText}>−</Text>
                      </TouchableOpacity>
                      
                      <Text style={styles.qtyText}>{item.quantity}</Text>
                      
                      <TouchableOpacity 
                        onPress={() => handleIncrease(item.plantId, item.name, item.price)} 
                        style={styles.actionIcon}
                      >
                        <Text style={styles.iconText}>+</Text>
                      </TouchableOpacity>

                      <TouchableOpacity 
                        onPress={() => handleRemoveCompletely(item.plantId)} 
                        style={[styles.actionIcon, {marginLeft: 15}]}
                      >
                        <Text style={{fontSize: 16}}>🗑️</Text>
                      </TouchableOpacity>
                    </View>
                  </View>
                </View>
              </View>
            )}
          />

          <View style={styles.footerPanel}>
            <View style={styles.row}>
              <Text style={styles.label}>Subtotal</Text>
              <Text style={styles.value}>${total}</Text>
            </View>
            <View style={styles.row}>
              <Text style={styles.label}>Shipping Fee</Text>
              <Text style={styles.value}>$5.00</Text>
            </View>
            <View style={[styles.row, styles.totalRow]}>
              <Text style={styles.totalLabel}>Total</Text>
              <Text style={styles.totalValue}>${(parseFloat(total) + 5).toFixed(2)}</Text>
            </View>
            
            <TouchableOpacity 
              style={styles.checkoutButton}
              onPress={handleCheckout}
            >
              <Text style={styles.checkoutButtonText}>Proceed to Checkout</Text>
            </TouchableOpacity>
          </View>
        </>
      )}

      <FooterNav
        activeScreen="cart"
        onHomePress={goHome}
        onCartPress={() => {}}
        onCheckoutPress={handleCheckout}
        cartItemCount={cartItemCount}
      />
    </SafeAreaView>
  );
}

// Styles remain mostly the same, just add checkoutButton styles:
const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#FFFFFF' },
  header: { paddingHorizontal: 25, paddingTop: 20, paddingBottom: 15 },
  title: { fontSize: 30, fontWeight: '800', color: '#1B3A13' },
  subtitle: { fontSize: 14, color: '#8BA889', fontWeight: '500' },
  center: { flex: 1, justifyContent: 'center', alignItems: 'center' },
  emptyText: { fontSize: 16, color: '#999', marginBottom: 20 },
  shopBtn: { backgroundColor: '#1B3A13', paddingVertical: 12, paddingHorizontal: 30, borderRadius: 25 },
  shopBtnText: { color: 'white', fontWeight: '700' },
  listContainer: { paddingHorizontal: 20, paddingBottom: 220 }, // Increased to avoid footer overlap
  card: {
    backgroundColor: '#F9FBF9',
    borderRadius: 16,
    padding: 16,
    marginBottom: 12,
    borderLeftWidth: 5,
    borderLeftColor: '#1B3A13',
    flexDirection: 'row',
    elevation: 2
  },
  cardHeader: { flexDirection: 'row', justifyContent: 'space-between', marginBottom: 10 },
  itemName: { fontSize: 18, fontWeight: '700', color: '#1B3A13' },
  itemTotal: { fontSize: 18, fontWeight: '800', color: '#1B3A13' },
  cardDetails: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  detailLabel: { fontSize: 14, color: '#666' },
  
  /* NEW STYLES FOR BUTTONS */
  controls: { flexDirection: 'row', alignItems: 'center' },
  actionIcon: { 
    width: 30, 
    height: 30, 
    backgroundColor: '#EAF2E9', 
    borderRadius: 8, 
    justifyContent: 'center', 
    alignItems: 'center',
    marginHorizontal: 5
  },
  iconText: { fontSize: 18, fontWeight: 'bold', color: '#1B3A13' },
  qtyText: { fontSize: 15, fontWeight: '700', marginHorizontal: 5 },

  footerPanel: {
    position: 'absolute',
    bottom: 70, left: 0, right: 0,
    backgroundColor: '#FFFFFF',
    padding: 25,
    borderTopLeftRadius: 30, borderTopRightRadius: 30,
    shadowColor: '#000', shadowOpacity: 0.1, shadowRadius: 20, elevation: 20
  },
  row: { flexDirection: 'row', justifyContent: 'space-between', marginBottom: 10 },
  label: { fontSize: 15, color: '#777' },
  value: { fontSize: 15, fontWeight: '600', color: '#1B3A13' },
  totalRow: { marginTop: 10, paddingTop: 15, borderTopWidth: 1, borderTopColor: '#F0F0F0' },
  totalLabel: { fontSize: 20, fontWeight: '900', color: '#1B3A13' },
  totalValue: { fontSize: 22, fontWeight: '900', color: '#2D5A27' },
  checkoutButton: {
    backgroundColor: '#1B3A13',
    paddingVertical: 16,
    borderRadius: 12,
    alignItems: 'center',
    marginTop: 20,
  },
  checkoutButtonText: {
    color: 'white',
    fontSize: 18,
    fontWeight: 'bold',
  },
});