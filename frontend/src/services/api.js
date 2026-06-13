import axios from 'axios';

const API = axios.create({ baseURL: '/api' });

// Attach JWT to every request
API.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Auth
export const login = (data) => API.post('/auth/login', data);

// Products
export const getProducts = (page = 0, size = 50) => API.get(`/products?page=${page}&size=${size}`);
export const createProduct = (data) => API.post('/products', data);
export const updateProduct = (id, data) => API.put(`/products/${id}`, data);
export const deleteProduct = (id) => API.delete(`/products/${id}`);

// Sales Orders
export const getSalesOrders = (page = 0, size = 50) => API.get(`/sales-orders?page=${page}&size=${size}`);
export const createSalesOrder = (data) => API.post('/sales-orders', data);
export const confirmSalesOrder = (id) => API.post(`/sales-orders/${id}/confirm`);
export const deliverSalesOrder = (id) => API.post(`/sales-orders/${id}/deliver`);

// Purchase Orders
export const getPurchaseOrders = (page = 0, size = 50) => API.get(`/purchase-orders?page=${page}&size=${size}`);
export const createPurchaseOrder = (data) => API.post('/purchase-orders', data);
export const confirmPurchaseOrder = (id) => API.post(`/purchase-orders/${id}/confirm`);
export const receivePurchaseOrder = (id) => API.post(`/purchase-orders/${id}/receive`);

// Manufacturing Orders
export const getManufacturingOrders = (page = 0, size = 50) => API.get(`/manufacturing-orders?page=${page}&size=${size}`);
export const createManufacturingOrder = (data) => API.post('/manufacturing-orders', data);
export const confirmManufacturingOrder = (id) => API.post(`/manufacturing-orders/${id}/confirm`);
export const startManufacturingOrder = (id) => API.post(`/manufacturing-orders/${id}/start`);
export const completeManufacturingOrder = (id) => API.post(`/manufacturing-orders/${id}/complete`);

// BoM
export const getBoMs = () => API.get('/boms');
export const getBoMByProduct = (productId) => API.get(`/boms/product/${productId}`);
export const createBoM = (data) => API.post('/boms', data);

// Inventory
export const getInventoryLedger = () => API.get('/inventory');

// Audit
export const getAuditLogs = () => API.get('/audit-logs');

// Dashboard
export const getDashboard = () => API.get('/dashboard');

export default API;
