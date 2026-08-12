import axios from 'axios';
import { TOKEN_KEY } from '../context/AuthContext';

const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';
const API_KEY = import.meta.env.VITE_API_KEY || '';
const CHANNEL_ID = import.meta.env.VITE_CHANNEL_ID || 'WAPP';

function generateRequestId() {
  return 'WEB-' + Date.now() + '-' + Math.floor(Math.random() * 1000);
}

const httpClient = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

httpClient.interceptors.request.use((config) => {
  // Attach JWT if available, otherwise fall back to static API key
  const token = sessionStorage.getItem(TOKEN_KEY);
  config.headers['authorization'] = token ? `Bearer ${token}` : `Bearer ${API_KEY}`;

  config.params = {
    requestId: generateRequestId(),
    channelId: CHANNEL_ID,
    ...config.params,
  };
  return config;
});

httpClient.interceptors.response.use(
  (response) => response.data,
  (error) => {
    const envelope = error.response?.data;
    const message =
      envelope?.responseHeader?.responseMessage || error.message || 'Request failed';
    const wrapped = new Error(message);
    wrapped.responseHeader = envelope?.responseHeader;
    wrapped.status = error.response?.status;
    return Promise.reject(wrapped);
  }
);

export default httpClient;
