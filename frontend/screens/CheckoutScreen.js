import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  TextInput,
  TouchableOpacity,
  ScrollView,
  Alert,
  ActivityIndicator,
  KeyboardAvoidingView,
  Platform,
  SafeAreaView
} from 'react-native';
import api from '../api';
import FooterNav from '../components/FooterNav';

export default function CheckoutScreen({ userId, goHome, goCart }) {
  const [cart, setCart] = useState([]);
  const [loading, setLoading] = useState(true);
  const [placingOrder, setPlacingOrder] = useState(false);
  const [cartItemCount, setCartItemCount] = useState(0);
  
  // Form fields
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [address, setAddress] = useState('');
  const [city, setCity] = useState('');
  const [zipCode, setZipCode] = useState('');
  const [phone, setPhone] = useState('');
  const [paymentMethod, setPaymentMethod] = useState('cod');

  // Check if form is valid for the button state
  const isFormValid = name && email && address && city && zipCode && phone;

  useEffect(() => {
    console.log('Checkout mounted, userId:', userId);
    if (userId) {
      fetchCart();
    }
  }, [userId]);

  const fetchCart = async () => {
    try {
      console.log('Fetching cart for user:', userId);
      const res = await api.get(`/api/cart/${userId}`);
      console.log('Cart response:', res.data);
      
      const items = res.data.items || [];
      setCart(items);
      setCartItemCount(items.reduce((sum, item) => sum + item.quantity, 0));
    } catch (err) {
      console.log('Error fetching cart:', err);
      setCart([]);
      setCartItemCount(0);
    } finally {
      setLoading(false);
    }
  };

  const calculateSubtotal = () => {
    return cart.reduce((sum, item) => sum + (item.price * item.quantity), 0);
  };
  
  const calculateShipping = () => 5.00;
  const calculateTotal = () => calculateSubtotal() + calculateShipping();

  const handlePlaceOrder = () => {
    console.log('Place order clicked');
    console.log('Form valid:', isFormValid);
    console.log('Cart items:', cart.length);
    
    if (!isFormValid) {
      const msg = 'Please fill all required fields';
      if (Platform.OS === 'web') {
        window.alert(msg);
      } else {
        Alert.alert('Error', msg);
      }
      return;
    }

    if (cart.length === 0) {
      const msg = 'Your cart is empty';
      if (Platform.OS === 'web') {
        window.alert(msg);
      } else {
        Alert.alert('Error', msg);
      }
      return;
    }

    const totalStr = calculateTotal().toFixed(2);
    
    if (Platform.OS === 'web') {
      if (window.confirm(`Confirm Order\n\nPlace order for $${totalStr}?`)) {
        processOrder();
      }
    } else {
      Alert.alert(
        'Confirm Order',
        `Place order for $${totalStr}?`,
        [
          { text: 'Cancel', style: 'cancel' },
          { text: 'Place Order', onPress: processOrder }
        ]
      );
    }
  };

  const processOrder = async () => {
    console.log('Processing order...');
    
    try {
      setPlacingOrder(true);
      
      // Prepare order data
      const orderData = {
        userId: userId,
        items: cart.map(item => ({
          plantId: item.plantId || item._id,
          name: item.name,
          price: item.price,
          quantity: item.quantity,
          imageUrl: item.imageUrl || 'https://via.placeholder.com/150'
        })),
        shippingInfo: {
          name: name,
          email: email,
          phone: phone,
          address: address,
          city: city,
          zipCode: zipCode,
          country: 'Bangladesh'
        },
        paymentMethod: paymentMethod,
        subtotal: calculateSubtotal(),
        shippingFee: calculateShipping(),
        totalAmount: calculateTotal(),
        status: 'pending'
      };

      console.log('Sending order data:', orderData);
      
      // 1. Create the order
      const orderResponse = await api.post('/api/orders', orderData);
      console.log('Order created:', orderResponse.data);
      
      // 2. Clear the cart (this should be the same endpoint as your working cart)
      await api.delete(`/api/cart/clear/${userId}`);
      console.log('Cart cleared');
      
      // Update local state
      setCart([]);
      setCartItemCount(0);
      
      // Show success message
      const successMsg = `Order placed successfully! Your order #${orderResponse.data.orderNumber || orderResponse.data._id?.substring(18, 24).toUpperCase() || 'ORD' + Date.now().toString().substring(7)} has been confirmed. Your items will be delivered to ${address}.`;
      
      if (Platform.OS === 'web') {
        window.alert(successMsg);
        goHome();
      } else {
        Alert.alert(
          'Success! 🎉', 
          successMsg, 
          [{ text: 'Continue Shopping', onPress: goHome }]
        );
      }
      
    } catch (error) {
      console.error('Order error:', error);
      
      let errorMessage = 'Failed to place order. Please try again.';
      if (error.response) {
        errorMessage = error.response.data?.message || error.message;
      }
      
      if (Platform.OS === 'web') {
        window.alert(errorMessage);
      } else {
        Alert.alert('Error', errorMessage);
      }
    } finally {
      setPlacingOrder(false);
    }
  };

  if (loading) {
    return (
      <View style={[styles.container, styles.center]}>
        <ActivityIndicator size="large" color="#1B3A13" />
        <Text style={{marginTop: 10}}>Loading cart...</Text>
      </View>
    );
  }

  return (
    <SafeAreaView style={styles.container}>
      <KeyboardAvoidingView 
        style={{flex: 1}}
        behavior={Platform.OS === 'ios' ? 'padding' : null}
      >
        <ScrollView contentContainerStyle={styles.scrollContent} showsVerticalScrollIndicator={false}>
          <Text style={styles.title}>Checkout</Text>
          
          {/* Debug info - you can remove this later */}
          <View style={styles.debugInfo}>
            <Text style={styles.debugText}>User ID: {userId?.substring(0, 8)}...</Text>
            <Text style={styles.debugText}>Items: {cart.length}</Text>
          </View>
          
          {cart.length === 0 ? (
            <View style={styles.emptyContainer}>
              <Text style={styles.emptyText}>Your cart is empty</Text>
              <TouchableOpacity style={styles.shopButton} onPress={goHome}>
                <Text style={styles.shopButtonText}>Start Shopping</Text>
              </TouchableOpacity>
            </View>
          ) : (
            <>
              {/* Order Summary Card */}
              <View style={styles.section}>
                <Text style={styles.sectionTitle}>Order Summary</Text>
                {cart.map((item, index) => (
                  <View key={index} style={styles.orderItem}>
                    <Text style={styles.itemName}>{item.name}</Text>
                    <View style={styles.itemDetails}>
                      <Text style={styles.itemQuantity}>×{item.quantity}</Text>
                      <Text style={styles.itemTotal}>${(item.price * item.quantity).toFixed(2)}</Text>
                    </View>
                  </View>
                ))}
                <View style={styles.divider} />
                <View style={styles.totalRow}>
                  <Text style={styles.totalLabel}>Subtotal</Text>
                  <Text style={styles.totalValue}>${calculateSubtotal().toFixed(2)}</Text>
                </View>
                <View style={styles.totalRow}>
                  <Text style={styles.totalLabel}>Shipping</Text>
                  <Text style={styles.totalValue}>$5.00</Text>
                </View>
                <View style={styles.totalRow}>
                  <Text style={styles.grandTotalLabel}>Total Amount</Text>
                  <Text style={styles.grandTotalValue}>${calculateTotal().toFixed(2)}</Text>
                </View>
              </View>

              {/* Shipping Form */}
              <View style={styles.section}>
                <Text style={styles.sectionTitle}>Shipping Details</Text>
                <TextInput 
                  style={styles.input} 
                  placeholder="Full Name *" 
                  value={name} 
                  onChangeText={setName} 
                />
                <TextInput 
                  style={styles.input} 
                  placeholder="Email Address *" 
                  value={email} 
                  onChangeText={setEmail} 
                  keyboardType="email-address" 
                />
                <TextInput 
                  style={styles.input} 
                  placeholder="Phone Number *" 
                  value={phone} 
                  onChangeText={setPhone} 
                  keyboardType="phone-pad" 
                />
                <TextInput 
                  style={[styles.input, styles.textArea]} 
                  placeholder="Delivery Address *" 
                  value={address} 
                  onChangeText={setAddress} 
                  multiline 
                />
                <View style={styles.row}>
                  <TextInput 
                    style={[styles.input, styles.halfInput]} 
                    placeholder="City *" 
                    value={city} 
                    onChangeText={setCity} 
                  />
                  <TextInput 
                    style={[styles.input, styles.halfInput]} 
                    placeholder="Zip Code *" 
                    value={zipCode} 
                    onChangeText={setZipCode} 
                    keyboardType="numeric" 
                  />
                </View>
              </View>

              {/* Payment Option */}
              <View style={styles.section}>
                <Text style={styles.sectionTitle}>Payment Method</Text>
                <TouchableOpacity 
                  style={[styles.paymentOption, styles.selectedPayment]}
                  onPress={() => setPaymentMethod('cod')}
                >
                  <View style={styles.radio}>
                    {paymentMethod === 'cod' && <View style={styles.radioSelected} />}
                  </View>
                  <Text style={styles.paymentText}>Cash on Delivery</Text>
                </TouchableOpacity>
              </View>
              {/* Action Button */}
              <TouchableOpacity
                style={[styles.placeOrderButton, (!isFormValid || placingOrder) && styles.disabledButton]}
                onPress={handlePlaceOrder}
                disabled={!isFormValid || placingOrder}
              >
                {placingOrder ? (
                  <ActivityIndicator color="#FFF" />
                ) : (
                  <Text style={styles.placeOrderText}>Place Order • ${calculateTotal().toFixed(2)}</Text>
                )}
              </TouchableOpacity>
            </>
          )}
        </ScrollView>
        <FooterNav 
          activeScreen="checkout" 
          onHomePress={goHome} 
          onCartPress={goCart} 
          onCheckoutPress={() => {}} 
          cartItemCount={cartItemCount} 
        />
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: { 
    flex: 1, 
    backgroundColor: '#FFFFFF' 
  },
  center: { 
    justifyContent: 'center', 
    alignItems: 'center' 
  },
  scrollContent: { 
    padding: 20, 
    paddingBottom: 100 
  },
  title: { 
    fontSize: 32, 
    fontWeight: '800', 
    color: '#1B3A13', 
    marginBottom: 10 
  },
  section: { 
    backgroundColor: '#F9FBF9', 
    borderRadius: 20, 
    padding: 20, 
    marginBottom: 20,
    borderWidth: 1, 
    borderColor: '#EAF2E9' 
  },
  sectionTitle: { 
    fontSize: 18, 
    fontWeight: '700', 
    color: '#1B3A13', 
    marginBottom: 15 
  },
  orderItem: { 
    flexDirection: 'row', 
    justifyContent: 'space-between', 
    alignItems: 'center',
    marginBottom: 10,
    paddingBottom: 10,
    borderBottomWidth: 1,
    borderBottomColor: '#F0F0F0'
  },
  itemName: { 
    color: '#444', 
    fontSize: 15,
    fontWeight: '600',
    flex: 1
  },
  itemDetails: {
    flexDirection: 'row',
    alignItems: 'center',
  },
  itemQuantity: {
    fontSize: 14,
    color: '#666',
    marginRight: 15,
  },
  itemTotal: { 
    fontWeight: '700', 
    color: '#1B3A13',
    fontSize: 15
  },
  divider: { 
    height: 1, 
    backgroundColor: '#E0E0E0', 
    marginVertical: 15 
  },
  totalRow: { 
    flexDirection: 'row', 
    justifyContent: 'space-between', 
    alignItems: 'center', 
    marginBottom: 10 
  },
  totalLabel: { 
    color: '#777',
    fontSize: 15
  },
  totalValue: { 
    fontWeight: '600',
    fontSize: 15
  },
  grandTotalLabel: { 
    fontSize: 18, 
    fontWeight: '800', 
    color: '#1B3A13' 
  },
  grandTotalValue: { 
    fontSize: 20, 
    fontWeight: '800', 
    color: '#2D5A27' 
  },
  input: { 
    backgroundColor: '#FFF', 
    padding: 15, 
    borderRadius: 12, 
    borderWidth: 1, 
    borderColor: '#DDD', 
    marginBottom: 12, 
    fontSize: 16 
  },
  textArea: { 
    height: 80, 
    textAlignVertical: 'top' 
  },
  row: { 
    flexDirection: 'row', 
    justifyContent: 'space-between' 
  },
  halfInput: { 
    width: '48%' 
  },
  paymentOption: { 
    flexDirection: 'row', 
    alignItems: 'center', 
    padding: 15, 
    backgroundColor: '#F1F8F1', 
    borderRadius: 12, 
    borderWidth: 1, 
    borderColor: '#1B3A13' 
  },
  selectedPayment: {
    backgroundColor: '#E8F5E8',
  },
  radio: { 
    width: 20, 
    height: 20, 
    borderRadius: 10, 
    borderWidth: 2, 
    borderColor: '#1B3A13', 
    marginRight: 10, 
    justifyContent: 'center', 
    alignItems: 'center' 
  },
  radioSelected: { 
    width: 10, 
    height: 10, 
    borderRadius: 5, 
    backgroundColor: '#1B3A13' 
  },
  paymentText: { 
    fontWeight: '600', 
    color: '#1B3A13' 
  },
  placeOrderButton: { 
    backgroundColor: '#1B3A13', 
    padding: 20, 
    borderRadius: 15, 
    alignItems: 'center', 
    marginTop: 10, 
    marginBottom: 30 
  },
  disabledButton: { 
    backgroundColor: '#A0B0A0' 
  },
  placeOrderText: { 
    color: '#FFF', 
    fontSize: 18, 
    fontWeight: '700' 
  },
  emptyContainer: { 
    alignItems: 'center', 
    marginTop: 50 
  },
  emptyText: { 
    fontSize: 18, 
    color: '#999', 
    marginBottom: 20 
  },
  shopButton: { 
    backgroundColor: '#1B3A13', 
    paddingHorizontal: 30,
    paddingVertical: 12, 
    borderRadius: 25 
  },
  shopButtonText: { 
    color: '#FFF', 
    fontWeight: 'bold',
    fontSize: 16
  },
});