import axios from 'axios';

const API_URL = 'http://10.0.2.2:5000/api/auth'; 
// use your PC IP for real phone

export const loginUser = async (email, password) => {
  const res = await axios.post(`${API_URL}/login`, {
    email,
    password
  });
  return res.data;
};
