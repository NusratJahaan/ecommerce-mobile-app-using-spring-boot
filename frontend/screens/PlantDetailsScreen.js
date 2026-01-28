// frontend/screens/PlantDetailsScreen.js
import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  Image,
  ScrollView,
  TouchableOpacity,
  ActivityIndicator,
  Dimensions,
  Alert,
  Platform
} from 'react-native';
import api from '../api';
import FooterNav from '../components/FooterNav';

export default function PlantDetailsScreen({ plantId, userId, goHome, goCart,goCheckout }) {
  const [plant, setPlant] = useState(null);
  const [loading, setLoading] = useState(true);
  const [cartItemCount, setCartItemCount] = useState(0);
  const [quantity, setQuantity] = useState(1);
  const [isAdding, setIsAdding] = useState(false);

  useEffect(() => {
    fetchPlantDetails();
    if (userId) fetchCartCount();
  }, [plantId, userId]);

  const fetchPlantDetails = async () => {
    try {
      // Get the specific plant by ID
      const response = await api.get(`/api/plants/${plantId}`);
      setPlant(response.data);
    } catch (error) {
      console.error('Error fetching plant details:', error);
      const errorMsg = error.response?.data?.message || 'Failed to load plant details';
      Platform.OS === 'web' ? window.alert(errorMsg) : Alert.alert('Error', errorMsg);
    } finally {
      setLoading(false);
    }
  };

  const fetchCartCount = async () => {
    if (!userId) return;
    
    try {
      const res = await api.get(`/api/cart/${userId}`);
      const items = res.data.items || [];
      setCartItemCount(items.reduce((sum, item) => sum + item.quantity, 0));
    } catch (err) {
      console.log('Cart count error:', err);
      // Don't show error for cart count to avoid annoying users
    }
  };

  const addToCart = async () => {
    if (!userId) {
      const loginMsg = 'Please login to add items to cart';
      Platform.OS === 'web' ? window.alert(loginMsg) : Alert.alert('Login Required', loginMsg);
      return;
    }

    if (!plant) {
      Alert.alert('Error', 'Plant information not loaded');
      return;
    }

    try {
      setIsAdding(true);
      
      // Send single request with quantity
      await api.post('/api/cart/add', { 
        userId: userId,
        plantId: plant._id || plant.id,
        quantity: quantity,
        plantName: plant.name,
        plantPrice: plant.price
      });

      // Success Alert showing the specific quantity
      const successMsg = `${quantity} ${plant.name}${quantity > 1 ? 's' : ''} added to cart! 🌿`;
      
      if (Platform.OS === 'web') {
        window.alert(successMsg);
      } else {
        Alert.alert('Success', successMsg);
      }

      // Update cart count
      await fetchCartCount();
      setQuantity(1); // Reset quantity after adding
    } catch (error) {
      console.error('Add to cart error:', error);
      const failMsg = error.response?.data?.message || 'Failed to add to cart. Please try again.';
      Platform.OS === 'web' ? window.alert(failMsg) : Alert.alert('Error', failMsg);
    } finally {
      setIsAdding(false);
    }
  };

  if (loading) {
    return (
      <View style={[styles.container, styles.center]}>
        <ActivityIndicator size="large" color="#1B3A13" />
      </View>
    );
  }

  if (!plant) {
    return (
      <View style={[styles.container, styles.center]}>
        <Text style={{ color: '#666', fontSize: 16 }}>Plant not found</Text>
        <TouchableOpacity style={styles.backButton} onPress={goHome}>
          <Text style={styles.backButtonText}>Go Back</Text>
        </TouchableOpacity>
      </View>
    );
  }

  return (
    <View style={styles.container}>
      <ScrollView showsVerticalScrollIndicator={false}>
        <View style={styles.imageWrapper}>
          <Image 
            source={{ uri: plant.imageUrl || plant.image || 'https://via.placeholder.com/400' }} 
            style={styles.plantImage}
            resizeMode="cover"
          />
        </View>

        <View style={styles.contentCard}>
          <View style={styles.headerRow}>
            <View style={styles.titleContainer}>
              <Text style={styles.plantName}>{plant.name}</Text>
              <Text style={styles.categoryTag}>{plant.category || plant.type || 'Indoor Plant'}</Text>
            </View>
            <Text style={styles.plantPrice}>${plant.price.toFixed(2)}</Text>
          </View>

          <View style={styles.divider} />

          <Text style={styles.sectionLabel}>About this plant</Text>
          <Text style={styles.descriptionText}>
            {plant.description || plant.details || "A beautiful addition to your home environment. This plant is known for its air-purifying qualities and vibrant foliage."}
          </Text>

          <View style={styles.quantitySection}>
            <Text style={styles.sectionLabel}>Quantity</Text>
            <View style={styles.quantityPicker}>
              <TouchableOpacity 
                style={styles.qtyBtn} 
                onPress={() => quantity > 1 && setQuantity(prev => prev - 1)}
                disabled={quantity <= 1}
              >
                <Text style={[styles.qtyBtnText, quantity <= 1 && styles.disabledQtyText]}>−</Text>
              </TouchableOpacity>
              <Text style={styles.qtyNumber}>{quantity}</Text>
              <TouchableOpacity 
                style={styles.qtyBtn} 
                onPress={() => setQuantity(prev => prev + 1)}
              >
                <Text style={styles.qtyBtnText}>+</Text>
              </TouchableOpacity>
            </View>
          </View>
          
          {/* Additional plant details if available */}
          {(plant.lightRequirements || plant.waterNeeds || plant.difficulty) && (
            <>
              <View style={styles.divider} />
              <Text style={styles.sectionLabel}>Care Instructions</Text>
              
              {plant.lightRequirements && (
                <View style={styles.detailRow}>
                  <Text style={styles.detailLabel}>Light: </Text>
                  <Text style={styles.detailValue}>{plant.lightRequirements}</Text>
                </View>
              )}
              
              {plant.waterNeeds && (
                <View style={styles.detailRow}>
                  <Text style={styles.detailLabel}>Water: </Text>
                  <Text style={styles.detailValue}>{plant.waterNeeds}</Text>
                </View>
              )}
              
              {plant.difficulty && (
                <View style={styles.detailRow}>
                  <Text style={styles.detailLabel}>Care Level: </Text>
                  <Text style={styles.detailValue}>{plant.difficulty}</Text>
                </View>
              )}
            </>
          )}
          
          <View style={{ height: 120 }} />
        </View>
      </ScrollView>

      {/* Action Bar sits above FooterNav */}
      <View style={styles.bottomAction}>
        <TouchableOpacity 
          style={[styles.mainButton, isAdding && styles.disabledButton]} 
          onPress={addToCart}
          disabled={isAdding}
        >
          {isAdding ? (
            <ActivityIndicator color="#FFF" />
          ) : (
            <Text style={styles.mainButtonText}>
              Add {quantity} to Cart • ${(plant.price * quantity).toFixed(2)}
            </Text>
          )}
        </TouchableOpacity>
      </View>

      <FooterNav
        activeScreen="details"
        onHomePress={goHome}
        onCartPress={goCart}
        onCheckoutPress={goCheckout}
        cartItemCount={cartItemCount}
      />
    </View>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#FFF' },
  center: { justifyContent: 'center', alignItems: 'center' },
  imageWrapper: { height: 380, width: '100%' },
  plantImage: { width: '100%', height: '100%' },
  contentCard: {
    marginTop: -30,
    backgroundColor: '#FFF',
    borderTopLeftRadius: 30,
    borderTopRightRadius: 30,
    padding: 25,
    minHeight: 400,
  },
  headerRow: { flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' },
  titleContainer: { flex: 1 },
  plantName: { fontSize: 26, fontWeight: '800', color: '#1B3A13' },
  categoryTag: { fontSize: 14, color: '#666', marginTop: 4 },
  plantPrice: { fontSize: 24, fontWeight: '700', color: '#1B3A13' },
  divider: { height: 1, backgroundColor: '#EEE', marginVertical: 20 },
  sectionLabel: { fontSize: 16, fontWeight: '700', color: '#1B3A13', marginBottom: 8 },
  descriptionText: { fontSize: 15, color: '#555', lineHeight: 22, marginBottom: 25 },
  quantitySection: { marginBottom: 20 },
  quantityPicker: { 
    flexDirection: 'row', 
    alignItems: 'center', 
    backgroundColor: '#F5F7F5', 
    alignSelf: 'flex-start',
    borderRadius: 12,
    padding: 4
  },
  qtyBtn: { 
    width: 40, 
    height: 40, 
    backgroundColor: '#FFF', 
    borderRadius: 10, 
    justifyContent: 'center', 
    alignItems: 'center', 
    elevation: 1 
  },
  qtyBtnText: { fontSize: 18, fontWeight: 'bold', color: '#1B3A13' },
  disabledQtyText: { color: '#CCC' },
  qtyNumber: { paddingHorizontal: 15, fontSize: 16, fontWeight: '700', color: '#1B3A13' },
  bottomAction: {
    position: 'absolute',
    bottom: 90,
    left: 20,
    right: 20,
  },
  mainButton: {
    backgroundColor: '#1B3A13',
    paddingVertical: 18,
    borderRadius: 15,
    alignItems: 'center',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 4 },
    shadowOpacity: 0.2,
    shadowRadius: 4,
    elevation: 5
  },
  disabledButton: { backgroundColor: '#8FAF89' },
  mainButtonText: { color: '#FFF', fontSize: 16, fontWeight: '700' },
  backButton: {
    backgroundColor: '#1B3A13',
    paddingVertical: 12,
    paddingHorizontal: 24,
    borderRadius: 8,
    marginTop: 20
  },
  backButtonText: {
    color: '#FFF',
    fontWeight: '600'
  },
  detailRow: {
    flexDirection: 'row',
    marginBottom: 8
  },
  detailLabel: {
    fontSize: 14,
    fontWeight: '600',
    color: '#1B3A13',
    width: 90
  },
  detailValue: {
    fontSize: 14,
    color: '#555',
    flex: 1
  }
});