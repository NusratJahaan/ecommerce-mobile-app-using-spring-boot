import { useState, useEffect } from 'react';
import { View, Text, Button, Alert } from 'react-native';
import api from '../api';
import storage from '../storage'; // Use storage utility

export default function ConnectionTest({ onSuccess }) {
  const [status, setStatus] = useState('Testing connection...');
  const [testResults, setTestResults] = useState([]);

  useEffect(() => {
    runAllTests();
  }, []);

  const addResult = (test, success, message) => {
    setTestResults(prev => [...prev, { test, success, message }]);
  };

  const runAllTests = async () => {
    setTestResults([]);
    
    try {
      // Test 1: Simple ping
      addResult('Ping backend', 'pending', 'Checking...');
      const pingRes = await api.get('/api/test/ping');
      addResult('Ping backend', 'success', `✅ ${pingRes.data}`);
      
      // Test 2: Create test user
      addResult('Register test user', 'pending', 'Creating...');
      const testEmail = `test${Date.now()}@example.com`;
      const registerRes = await api.post('/api/auth/register', {
        name: 'Test User',
        email: testEmail,
        password: 'password123'
      });
      addResult('Register test user', 'success', `✅ User: ${testEmail}`);
      
      // Test 3: Login test user
      addResult('Login test user', 'pending', 'Logging in...');
      const loginRes = await api.post('/api/auth/login', {
        email: testEmail,
        password: 'password123'
      });
      addResult('Login test user', 'success', `✅ Token received`);
      
      // Test 4: Store token
      addResult('Store token', 'pending', 'Storing...');
      await storage.setItem('authToken', loginRes.data.token);
      addResult('Store token', 'success', '✅ Token stored');
      
      // Test 5: Test authenticated endpoint
      addResult('Authenticated request', 'pending', 'Testing...');
      const protectedRes = await api.get('/api/auth/validate');
      addResult('Authenticated request', 'success', '✅ Token valid');
      
      setStatus('✅ All tests passed!');
      Alert.alert('Success', 'All backend tests passed!');
      
    } catch (error) {
      console.error('Test failed:', error);
      addResult('Error', 'failed', `❌ ${error.message}`);
      setStatus('❌ Test failed');
      Alert.alert('Error', `Test failed: ${error.message}`);
    }
  };

  return (
    <View style={{ flex: 1, padding: 20, backgroundColor: '#f5f5f5' }}>
      <Text style={{ fontSize: 20, fontWeight: 'bold', marginBottom: 20 }}>
        Backend Connection Test
      </Text>
      
      <Text style={{ marginBottom: 20, color: '#666' }}>{status}</Text>
      
      {testResults.map((result, index) => (
        <View key={index} style={{ 
          flexDirection: 'row', 
          marginBottom: 10,
          padding: 10,
          backgroundColor: result.success === 'success' ? '#e8f5e9' : 
                         result.success === 'failed' ? '#ffebee' : '#fff3e0',
          borderRadius: 5
        }}>
          <Text style={{ fontWeight: 'bold', marginRight: 10 }}>
            {result.success === 'success' ? '✅' : 
             result.success === 'failed' ? '❌' : '⏳'}
          </Text>
          <View style={{ flex: 1 }}>
            <Text style={{ fontWeight: 'bold' }}>{result.test}</Text>
            <Text style={{ color: '#666' }}>{result.message}</Text>
          </View>
        </View>
      ))}
      
      <Button title="Run Tests Again" onPress={runAllTests} />
      <View style={{ marginTop: 10 }}>
        <Button title="Go to Login" onPress={() => onSuccess()} />
      </View>
    </View>
  );
}