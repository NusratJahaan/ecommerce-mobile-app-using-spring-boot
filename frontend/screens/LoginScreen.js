/*import { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
  Alert
} from 'react-native';
import axios from 'axios';

const API_URL = 'http://localhost:8082';

export default function LoginScreen({ onLoginSuccess, onGoRegister }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const handleLogin = async () => {
    if (!email || !password) {
      Alert.alert('Error', 'Please fill all fields');
      return;
    }

    try {
      setLoading(true);

      const res = await axios.post(`${API_URL}/api/auth/login`, {
        email,
        password
      });

       // Get the user ID from response
    const userId = res.data.user.id; // This is the MongoDB _id
      onLoginSuccess(userId);
       // go to Home
    } catch (err) {
      Alert.alert(
        'Login Failed',
        err.response?.data?.message || 'Invalid credentials'
      );
    } finally {
      setLoading(false);
    }
  };*//*
  import { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
  Alert
} from 'react-native';
import api from '../api';
//import axios from 'axios';
import AsyncStorage from '@react-native-async-storage/async-storage'; // ADD THIS

const API_URL = 'http://localhost:8082';

export default function LoginScreen({ onLoginSuccess, onGoRegister }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const handleLogin = async () => {
    if (!email || !password) {
      Alert.alert('Error', 'Please fill all fields');
      return;
    }

    try {
      setLoading(true);

      const res = await api.post('/api/auth/login', {
  email,
  password
});

      // Get data from response
      const userId = res.data.user.id;
      const token = res.data.token; // GET THE TOKEN
      
      // Store token for future authenticated requests
      await AsyncStorage.setItem('authToken', token);
      
      // Also store user data if needed
      await AsyncStorage.setItem('userData', JSON.stringify(res.data.user));
      
      onLoginSuccess(userId);
      
    } catch (err) {
      Alert.alert(
        'Login Failed',
        err.response?.data?.message || 'Invalid credentials'
      );
    } finally {
      setLoading(false);
    }
  };

  // Rest of the code remains the same...
      */
     import { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
  Alert
} from 'react-native';
import api from '../api';
import storage from '../storage'; // Import storage utility

export default function LoginScreen({ onLoginSuccess, onGoRegister }) {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);

  const handleLogin = async () => {
    if (!email || !password) {
      Alert.alert('Error', 'Please fill all fields');
      return;
    }

    try {
      setLoading(true);

      const res = await api.post('/api/auth/login', {
        email,
        password
      });

      const userId = res.data.user.id;
      
      // Store token using unified storage
      await storage.setItem('authToken', res.data.token);
      await storage.setItem('userData', JSON.stringify(res.data.user));
      
      onLoginSuccess(userId);
      
    } catch (err) {
      Alert.alert(
        'Login Failed',
        err.response?.data?.message || err.response?.data?.error || 'Invalid credentials'
      );
    } finally {
      setLoading(false);
    }
  };

  // Rest of the component...


  return (
    <View style={styles.container}>
      <Text style={styles.logo}>GreenLeaf 🌿</Text>

      <TextInput
        style={styles.input}
        placeholder="Email"
        value={email}
        onChangeText={setEmail}
      />

      <TextInput
        style={styles.input}
        placeholder="Password"
        secureTextEntry
        value={password}
        onChangeText={setPassword}
      />

      <TouchableOpacity style={styles.loginBtn} onPress={handleLogin}>
        <Text style={styles.loginText}>
          {loading ? 'Logging in...' : 'Login'}
        </Text>
      </TouchableOpacity>

      <TouchableOpacity onPress={onGoRegister}>
        <Text style={styles.link}>Don't have an account? Register</Text>
      </TouchableOpacity>
    </View>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#0f4c3a',
    justifyContent: 'center',
    padding: 24
  },
  logo: {
    fontSize: 36,
    fontWeight: 'bold',
    color: 'white',
    textAlign: 'center',
    marginBottom: 40
  },
  input: {
    backgroundColor: '#f5f5f5',
    padding: 14,
    borderRadius: 10,
    marginBottom: 14
  },
  loginBtn: {
    backgroundColor: '#1b7f5c',
    padding: 16,
    borderRadius: 10,
    alignItems: 'center',
    marginTop: 10
  },
  loginText: { color: 'white', fontSize: 18, fontWeight: 'bold' },
  link: {
    color: '#a8e6cf',
    textAlign: 'center',
    marginTop: 20
  }
});
