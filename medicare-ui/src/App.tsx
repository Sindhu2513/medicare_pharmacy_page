import React, { useState, useEffect } from 'react';
import { 
  ShieldAlert, ShoppingCart, User, LogOut, CheckCircle, Search, Pill, 
  Upload, Truck, Layers, FileText, Check, X, TrendingUp, AlertTriangle, 
  MapPin, ShoppingBag, Clock, ShieldCheck, Heart, Sparkles, Database, Play
} from 'lucide-react';
import axios from 'axios';

// --------------------------------------------------------
// Interfaces & Types
// --------------------------------------------------------
interface Category {
  id: number;
  name: string;
  description: string;
  imageUrl: string;
}

interface Medicine {
  id: number;
  name: string;
  brand: string;
  manufacturer: string;
  description: string;
  price: number;
  categoryId: number;
  categoryName: string;
  prescriptionRequired: boolean;
  imageUrl: string;
}

interface CartItem {
  id?: number;
  medicineId: number;
  medicineName: string;
  brand: string;
  price: number;
  quantity: number;
  imageUrl: string;
  prescriptionRequired: boolean;
}

interface OrderItem {
  id?: number;
  medicineId: number;
  quantity: number;
  price: number;
}

interface Order {
  id: number;
  customerId: number;
  prescriptionId?: number;
  totalAmount: number;
  status: 'PENDING_PRESCRIPTION' | 'PLACED' | 'APPROVED' | 'SHIPPED' | 'DELIVERED' | 'CANCELLED';
  paymentStatus: string;
  shippingAddress: string;
  deliveryPartnerId?: number;
  createdAt: string;
  items: OrderItem[];
}

interface Prescription {
  id: number;
  customerId: number;
  imageUrl: string;
  status: 'PENDING' | 'VERIFIED' | 'REJECTED';
  remarks?: string;
  uploadedAt: string;
}

// --------------------------------------------------------
// Mock Data (For Demo Mode)
// --------------------------------------------------------
const MOCK_CATEGORIES: Category[] = [
  { id: 1, name: 'Analgesics', description: 'Pain relief medications', imageUrl: 'https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=500' },
  { id: 2, name: 'Antibiotics', description: 'Bacterial infection treatments', imageUrl: 'https://images.unsplash.com/photo-1550572017-edd951b55104?w=500' },
  { id: 3, name: 'Cardiovascular', description: 'Heart and blood pressure care', imageUrl: 'https://images.unsplash.com/photo-1607619056574-7b8d304f3c6f?w=500' },
  { id: 4, name: 'Vitamins & Supplements', description: 'Daily nutritional support', imageUrl: 'https://images.unsplash.com/photo-1616679911721-eff6eec18fcd?w=500' }
];

const MOCK_MEDICINES: Medicine[] = [
  { id: 1, name: 'Paracetamol 500mg', brand: 'Crocin', manufacturer: 'GSK', description: 'Relieves mild to moderate pain and reduces fever.', price: 15.50, categoryId: 1, categoryName: 'Analgesics', prescriptionRequired: false, imageUrl: 'https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=500' },
  { id: 2, name: 'Amoxicillin 500mg', brand: 'Amoxil', manufacturer: 'Novartis', description: 'Broad-spectrum penicillin antibiotic for infections.', price: 45.00, categoryId: 2, categoryName: 'Antibiotics', prescriptionRequired: true, imageUrl: 'https://images.unsplash.com/photo-1550572017-edd951b55104?w=500' },
  { id: 3, name: 'Atorvastatin 10mg', brand: 'Lipitor', manufacturer: 'Pfizer', description: 'Statins medication used to prevent cardiovascular disease.', price: 120.00, categoryId: 3, categoryName: 'Cardiovascular', prescriptionRequired: true, imageUrl: 'https://images.unsplash.com/photo-1607619056574-7b8d304f3c6f?w=500' },
  { id: 4, name: 'Vitamin C 500mg', brand: 'Celin', manufacturer: 'Haleon', description: 'Ascorbic acid tablet for immunity support.', price: 30.00, categoryId: 4, categoryName: 'Vitamins & Supplements', prescriptionRequired: false, imageUrl: 'https://images.unsplash.com/photo-1616679911721-eff6eec18fcd?w=500' }
];

export default function App() {
  // --------------------------------------------------------
  // App Configurations & Mode Toggles
  // --------------------------------------------------------
  const [isDemoMode, setIsDemoMode] = useState<boolean>(false);
  const [activeTab, setActiveTab] = useState<string>('home');
  const [toast, setToast] = useState<{ message: string; type: 'success' | 'error' } | null>(null);

  const showToast = (message: string, type: 'success' | 'error' = 'success') => {
    setToast({ message, type });
    setTimeout(() => setToast(null), 3000);
  };
  
  // Auth state
  const [user, setUser] = useState<{ id: number; email: string; role: 'CUSTOMER' | 'ADMIN' | 'PHARMACIST' | 'DELIVERY_PARTNER' } | null>(null);
  const [loginEmail, setLoginEmail] = useState<string>('customer@medicare.com');
  const [loginPassword, setLoginPassword] = useState<string>('password123');
  const [registerForm, setRegisterForm] = useState({
    email: '', password: '', role: 'CUSTOMER', firstName: '', lastName: '', phone: '', address: ''
  });
  const [showAuthModal, setShowAuthModal] = useState<boolean>(false);
  const [isRegistering, setIsRegistering] = useState<boolean>(false);

  // Shop & Catalog state
  const [medicines, setMedicines] = useState<Medicine[]>(MOCK_MEDICINES);
  const [categories] = useState<Category[]>(MOCK_CATEGORIES);
  const [searchQuery, setSearchQuery] = useState<string>('');
  const [selectedCategory, setSelectedCategory] = useState<number | null>(null);
  const [selectedMedicine, setSelectedMedicine] = useState<Medicine | null>(null);

  // Cart & Order state
  const [cart, setCart] = useState<CartItem[]>([]);
  const [shippingAddress, setShippingAddress] = useState<string>('123 Main St, New York, NY 10001');
  const [uploadedRxId, setUploadedRxId] = useState<number | null>(null);
  const [orders, setOrders] = useState<Order[]>([]);
  const [prescriptions, setPrescriptions] = useState<Prescription[]>([]);
  
  // Admin CRUD states
  const [newMedicine, setNewMedicine] = useState({
    name: '', brand: '', manufacturer: '', description: '', price: 0, categoryId: 1, prescriptionRequired: false, imageUrl: ''
  });

  // Pharmacist & Delivery lists
  const [pendingRxList, setPendingRxList] = useState<Prescription[]>([]);
  const [pendingOrdersList, setPendingOrdersList] = useState<Order[]>([]);
  const [assignedDeliveries, setAssignedDeliveries] = useState<Order[]>([]);

  // Base API configuration
  const API_BASE = `http://${window.location.hostname}:8081/api/v1`;

  // Helper headers
  const getHeaders = () => {
    const token = localStorage.getItem('medicare_token');
    return {
      'Authorization': `Bearer ${token}`,
      'X-User-Id': user?.id || '',
      'X-User-Role': user?.role || '',
      'X-User-Email': user?.email || ''
    };
  };

  // --------------------------------------------------------
  // Initialize States
  // --------------------------------------------------------
  useEffect(() => {
    if (isDemoMode) {
      // Seed initial dummy states for catalog and actions
      setMedicines(MOCK_MEDICINES);
    } else {
      fetchLiveCatalog();
    }
  }, [isDemoMode]);

  useEffect(() => {
    if (user) {
      fetchUserData();
    } else {
      setCart([]);
      setOrders([]);
      setPrescriptions([]);
    }
  }, [user, isDemoMode]);

  // --------------------------------------------------------
  // Core API / Mock service invocations
  // --------------------------------------------------------
  const fetchLiveCatalog = async () => {
    try {
      const res = await axios.get(`${API_BASE}/medicines`);
      setMedicines(res.data);
    } catch (e: any) {
      console.error("Could not fetch live medicines catalog: " + e.message);
      // Fallback to local catalog if live fails
      setMedicines(MOCK_MEDICINES);
    }
  };

  const fetchUserData = async () => {
    if (isDemoMode) {
      // Setup default mock values
      setCart([
        { medicineId: 1, medicineName: 'Paracetamol 500mg', brand: 'Crocin', price: 15.50, quantity: 1, imageUrl: 'https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=500', prescriptionRequired: false }
      ]);
      setOrders([
        { id: 1001, customerId: user!.id, totalAmount: 60.50, status: 'APPROVED', paymentStatus: 'PAID', shippingAddress: '123 Main St, New York', createdAt: new Date().toLocaleDateString(), items: [] }
      ]);
      setPrescriptions([
        { id: 201, customerId: user!.id, imageUrl: 'https://images.unsplash.com/photo-1550572017-edd951b55104?w=500', status: 'VERIFIED', uploadedAt: new Date().toLocaleDateString() }
      ]);
      return;
    }

    try {
      // Fetch cart from cart-service
      const cartRes = await axios.get(`${API_BASE}/cart`, { headers: getHeaders() });
      setCart(cartRes.data.items || []);

      // Fetch customer orders
      if (user?.role === 'CUSTOMER') {
        const orderRes = await axios.get(`${API_BASE}/orders/customer`, { headers: getHeaders() });
        setOrders(orderRes.data);
        const rxRes = await axios.get(`${API_BASE}/prescriptions/customer`, { headers: getHeaders() });
        setPrescriptions(rxRes.data);
      }

      // Fetch dashboards based on roles
      if (user?.role === 'PHARMACIST' || user?.role === 'ADMIN') {
        const pendingRxRes = await axios.get(`${API_BASE}/prescriptions/pending`, { headers: getHeaders() });
        setPendingRxList(pendingRxRes.data);
        const pendingOrdRes = await axios.get(`${API_BASE}/orders/pending-approvals`, { headers: getHeaders() });
        setPendingOrdersList(pendingOrdRes.data);
      }

      if (user?.role === 'DELIVERY_PARTNER' || user?.role === 'ADMIN') {
        const assignedRes = await axios.get(`${API_BASE}/orders/delivery/assigned`, { headers: getHeaders() });
        setAssignedDeliveries(assignedRes.data);
      }
    } catch (e) {
      console.error("Could not sync user data from live services", e);
    }
  };

  // --------------------------------------------------------
  // Action Handlers
  // --------------------------------------------------------
  const handleLogin = async (e: React.FormEvent) => {
    e.preventDefault();
    if (isDemoMode) {
      // Mock Login
      let mockRole: 'CUSTOMER' | 'ADMIN' | 'PHARMACIST' | 'DELIVERY_PARTNER' = 'CUSTOMER';
      let mockId = 2;
      if (loginEmail.includes('admin')) { mockRole = 'ADMIN'; mockId = 1; }
      else if (loginEmail.includes('pharmacist')) { mockRole = 'PHARMACIST'; mockId = 3; }
      else if (loginEmail.includes('delivery')) { mockRole = 'DELIVERY_PARTNER'; mockId = 4; }

      setUser({ id: mockId, email: loginEmail, role: mockRole });
      setShowAuthModal(false);
      return;
    }

    try {
      const res = await axios.post(`${API_BASE}/auth/login`, { email: loginEmail, password: loginPassword });
      localStorage.setItem('medicare_token', res.data.token);
      setUser({
        id: res.data.userId,
        email: res.data.email,
        role: res.data.role
      });
      setShowAuthModal(false);
    } catch (error: any) {
      alert("Auth failed: " + (error.response?.data || error.message));
    }
  };

  const handleRegister = async (e: React.FormEvent) => {
    e.preventDefault();
    if (isDemoMode) {
      setUser({ id: Date.now(), email: registerForm.email, role: 'CUSTOMER' });
      setShowAuthModal(false);
      return;
    }

    try {
      await axios.post(`${API_BASE}/auth/register`, registerForm);
      alert("Registration successful! Please login.");
      setIsRegistering(false);
    } catch (error: any) {
      alert("Registration failed: " + (error.response?.data || error.message));
    }
  };

  const addToCart = async (med: Medicine) => {
    if (!user) {
      setShowAuthModal(true);
      return;
    }

    if (isDemoMode) {
      setCart(prev => {
        const exist = prev.find(item => item.medicineId === med.id);
        if (exist) {
          return prev.map(item => item.medicineId === med.id ? { ...item, quantity: item.quantity + 1 } : item);
        }
        return [...prev, {
          medicineId: med.id,
          medicineName: med.name,
          brand: med.brand,
          price: med.price,
          quantity: 1,
          imageUrl: med.imageUrl,
          prescriptionRequired: med.prescriptionRequired
        }];
      });
      showToast(`${med.name} added to cart!`, 'success');
      return;
    }

    try {
      const res = await axios.post(`${API_BASE}/cart/add?medicineId=${med.id}&quantity=1`, {}, { headers: getHeaders() });
      setCart(res.data.items);
      showToast(`${med.name} added to cart!`, 'success');
    } catch (e: any) {
      showToast("Add to cart failed: " + e.message, 'error');
    }
  };

  const updateCartQty = async (medId: number, qty: number) => {
    if (isDemoMode) {
      if (qty <= 0) {
        setCart(prev => prev.filter(item => item.medicineId !== medId));
      } else {
        setCart(prev => prev.map(item => item.medicineId === medId ? { ...item, quantity: qty } : item));
      }
      return;
    }

    try {
      const res = await axios.put(`${API_BASE}/cart/update?medicineId=${medId}&quantity=${qty}`, {}, { headers: getHeaders() });
      setCart(res.data.items);
    } catch (e: any) {
      alert("Update failed: " + e.message);
    }
  };

  const handleRxUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    if (isDemoMode) {
      const newRx: Prescription = {
        id: Math.floor(Math.random() * 1000),
        customerId: user!.id,
        imageUrl: 'https://images.unsplash.com/photo-1616679911721-eff6eec18fcd?w=500',
        status: 'PENDING',
        uploadedAt: new Date().toLocaleDateString()
      };
      setPrescriptions(prev => [newRx, ...prev]);
      setUploadedRxId(newRx.id);
      
      // Seed into pharmacist review bucket too
      setPendingRxList(prev => [newRx, ...prev]);
      alert("Prescription uploaded successfully (Simulation)!");
      return;
    }

    const formData = new FormData();
    formData.append("file", file);
    try {
      const res = await axios.post(`${API_BASE}/prescriptions/upload`, formData, {
        headers: { ...getHeaders(), 'Content-Type': 'multipart/form-data' }
      });
      setPrescriptions(prev => [res.data, ...prev]);
      setUploadedRxId(res.data.id);
      alert("Prescription uploaded successfully!");
    } catch (e: any) {
      alert("Rx Upload failed: " + e.message);
    }
  };

  const handleCheckout = async () => {
    const requiresRx = cart.some(item => item.prescriptionRequired);
    if (requiresRx && !uploadedRxId) {
      alert("Please upload a prescription before checking out items requiring one.");
      return;
    }

    if (isDemoMode) {
      const newOrd: Order = {
        id: Math.floor(Math.random() * 10000),
        customerId: user!.id,
        prescriptionId: uploadedRxId || undefined,
        totalAmount: cart.reduce((sum, item) => sum + (item.price * item.quantity), 0),
        status: requiresRx ? 'PENDING_PRESCRIPTION' : 'PLACED',
        paymentStatus: 'PAID',
        shippingAddress: shippingAddress,
        createdAt: new Date().toLocaleDateString(),
        items: cart.map(item => ({ medicineId: item.medicineId, quantity: item.quantity, price: item.price }))
      };
      
      setOrders(prev => [newOrd, ...prev]);
      if (newOrd.status === 'PLACED') {
        setPendingOrdersList(prev => [newOrd, ...prev]);
      }
      setCart([]);
      setUploadedRxId(null);
      alert("Order placed successfully (Simulation)!");
      return;
    }

    try {
      await axios.post(`${API_BASE}/orders/checkout`, {
        shippingAddress: shippingAddress,
        prescriptionId: uploadedRxId
      }, { headers: getHeaders() });
      setCart([]);
      setUploadedRxId(null);
      alert("Order checked out successfully!");
      fetchUserData();
    } catch (e: any) {
      alert("Checkout failed: " + e.message);
    }
  };

  const verifyPrescription = async (rxId: number, approve: boolean) => {
    const status = approve ? 'VERIFIED' : 'REJECTED';
    if (isDemoMode) {
      setPendingRxList(prev => prev.filter(r => r.id !== rxId));
      setPrescriptions(prev => prev.map(r => r.id === rxId ? { ...r, status: status } : r));
      
      // Update order status that corresponds to this prescription
      setOrders(prev => prev.map(o => o.prescriptionId === rxId ? { ...o, status: approve ? 'PLACED' : 'CANCELLED' } : o));
      
      // If approved, move to pending orders for pharmacist approval
      if (approve) {
        const targetOrder = orders.find(o => o.prescriptionId === rxId);
        if (targetOrder) {
          setPendingOrdersList(prev => [...prev, { ...targetOrder, status: 'PLACED' }]);
        }
      }
      alert(`Prescription ${status.toLowerCase()} successfully!`);
      return;
    }

    try {
      await axios.put(`${API_BASE}/prescriptions/${rxId}/verify`, {
        status: status, remarks: approve ? "Verified and approved" : "Invalid handwriting"
      }, { headers: getHeaders() });
      alert(`Rx status updated to ${status}`);
      fetchUserData();
    } catch (e: any) {
      alert("Verification failed: " + e.message);
    }
  };

  const approveOrder = async (orderId: number) => {
    if (isDemoMode) {
      setPendingOrdersList(prev => prev.filter(o => o.id !== orderId));
      setOrders(prev => prev.map(o => o.id === orderId ? { ...o, status: 'APPROVED' } : o));
      alert("Order approved!");
      return;
    }

    try {
      await axios.put(`${API_BASE}/orders/${orderId}/approve`, {}, { headers: getHeaders() });
      alert("Order approved!");
      fetchUserData();
    } catch (e: any) {
      alert("Order approval failed: " + e.message);
    }
  };

  const assignDelivery = async (orderId: number, partnerId: number) => {
    if (isDemoMode) {
      setOrders(prev => prev.map(o => o.id === orderId ? { ...o, status: 'SHIPPED', deliveryPartnerId: partnerId } : o));
      const targetOrd = orders.find(o => o.id === orderId);
      if (targetOrd) {
        setAssignedDeliveries(prev => [...prev, { ...targetOrd, status: 'SHIPPED', deliveryPartnerId: partnerId }]);
      }
      alert("Delivery partner assigned. Order is SHIPPED.");
      return;
    }

    try {
      await axios.put(`${API_BASE}/orders/${orderId}/delivery/assign?partnerId=${partnerId}`, {}, { headers: getHeaders() });
      alert("Delivery partner assigned.");
      fetchUserData();
    } catch (e: any) {
      alert("Assignment failed: " + e.message);
    }
  };

  const updateDeliveryStatus = async (orderId: number, status: string) => {
    if (isDemoMode) {
      setAssignedDeliveries(prev => prev.filter(o => o.id !== orderId));
      setOrders(prev => prev.map(o => o.id === orderId ? { ...o, status: status as any } : o));
      alert(`Delivery marked as ${status}`);
      return;
    }

    try {
      await axios.put(`${API_BASE}/orders/${orderId}/delivery/status?status=${status}`, {}, { headers: getHeaders() });
      alert(`Order status updated to ${status}`);
      fetchUserData();
    } catch (e: any) {
      alert("Status update failed: " + e.message);
    }
  };

  const handleAdminAddMed = async (e: React.FormEvent) => {
    e.preventDefault();
    if (isDemoMode) {
      const addedMed: Medicine = {
        ...newMedicine,
        id: Date.now(),
        categoryName: categories.find(c => c.id === Number(newMedicine.categoryId))?.name || 'Analgesics',
        imageUrl: newMedicine.imageUrl || 'https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?w=500'
      };
      setMedicines(prev => [...prev, addedMed]);
      alert("Medicine added successfully (Simulation)!");
      return;
    }

    try {
      const res = await axios.post(`${API_BASE}/medicines`, newMedicine, { headers: getHeaders() });
      setMedicines(prev => [...prev, res.data]);
      alert("Medicine catalog updated successfully!");
    } catch (e: any) {
      alert("Add catalog item failed: " + e.message);
    }
  };

  // --------------------------------------------------------
  // Filters & Search
  // --------------------------------------------------------
  const filteredMedicines = medicines.filter(med => {
    const matchesSearch = med.name.toLowerCase().includes(searchQuery.toLowerCase()) || 
                          med.brand.toLowerCase().includes(searchQuery.toLowerCase());
    const matchesCat = selectedCategory ? med.categoryId === selectedCategory : true;
    return matchesSearch && matchesCat;
  });

  return (
    <div className="min-height-screen bg-slate-50 flex flex-col font-sans">
      
      {/* --------------------------------------------------------
          Header & Navigation
          -------------------------------------------------------- */}
      <header className="sticky top-0 z-50 bg-white/80 backdrop-blur-md border-b border-slate-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 h-16 flex items-center justify-between">
          
          <div className="flex items-center space-x-3 cursor-pointer" onClick={() => setActiveTab('home')}>
            <div className="p-2.5 bg-gradient-to-tr from-emerald-500 to-teal-500 rounded-xl shadow-lg shadow-emerald-500/20 text-white animate-pulse">
              <Pill className="h-6 w-6" />
            </div>
            <div>
              <span className="text-xl font-bold bg-gradient-to-r from-slate-900 to-slate-700 bg-clip-text text-transparent">MediCare</span>
              <span className="text-xs block text-slate-500 -mt-1 tracking-widest font-semibold uppercase">Pharmacy</span>
            </div>
          </div>

          {/* Navigation Links */}
          <nav className="hidden md:flex space-x-1">
            <button 
              onClick={() => setActiveTab('home')}
              className={`px-4 py-2 rounded-lg font-medium text-sm transition-all duration-200 ${activeTab === 'home' ? 'bg-slate-100 text-slate-900' : 'text-slate-600 hover:text-slate-900'}`}
            >
              Catalog
            </button>
            {user?.role === 'CUSTOMER' && (
              <>
                <button 
                  onClick={() => setActiveTab('orders')}
                  className={`px-4 py-2 rounded-lg font-medium text-sm transition-all duration-200 ${activeTab === 'orders' ? 'bg-slate-100 text-slate-900' : 'text-slate-600 hover:text-slate-900'}`}
                >
                  My Orders
                </button>
              </>
            )}
            {user?.role === 'PHARMACIST' && (
              <button 
                onClick={() => setActiveTab('pharmacist')}
                className={`px-4 py-2 rounded-lg font-medium text-sm transition-all duration-200 ${activeTab === 'pharmacist' ? 'bg-emerald-50 text-emerald-800' : 'text-slate-600 hover:text-slate-900'}`}
              >
                Pharmacist Desk
              </button>
            )}
            {user?.role === 'ADMIN' && (
              <button 
                onClick={() => setActiveTab('admin')}
                className={`px-4 py-2 rounded-lg font-medium text-sm transition-all duration-200 ${activeTab === 'admin' ? 'bg-indigo-50 text-indigo-800' : 'text-slate-600 hover:text-slate-900'}`}
              >
                Admin Panel
              </button>
            )}
            {user?.role === 'DELIVERY_PARTNER' && (
              <button 
                onClick={() => setActiveTab('delivery')}
                className={`px-4 py-2 rounded-lg font-medium text-sm transition-all duration-200 ${activeTab === 'delivery' ? 'bg-teal-50 text-teal-800' : 'text-slate-600 hover:text-slate-900'}`}
              >
                Logistics Desk
              </button>
            )}
          </nav>

          {/* User Section */}
          <div className="flex items-center space-x-4">

            {user?.role === 'CUSTOMER' && (
              <button 
                onClick={() => setActiveTab('cart')}
                className="relative p-2.5 text-slate-600 hover:bg-slate-100 rounded-xl transition"
              >
                <ShoppingCart className="h-5.5 w-5.5" />
                {cart.length > 0 && (
                  <span className="absolute -top-1 -right-1 bg-rose-500 text-white text-[10px] h-5 w-5 flex items-center justify-center rounded-full font-bold ring-2 ring-white">
                    {cart.reduce((sum, item) => sum + item.quantity, 0)}
                  </span>
                )}
              </button>
            )}

            {user ? (
              <div className="flex items-center space-x-3 pl-2 border-l border-slate-200">
                <div className="hidden lg:block text-right">
                  <span className="text-xs block text-slate-400 font-semibold">{user.role}</span>
                  <span className="text-sm font-medium text-slate-800">{user.email}</span>
                </div>
                <button 
                  onClick={() => setUser(null)}
                  className="p-2.5 text-slate-500 hover:text-rose-500 hover:bg-rose-50 rounded-xl transition"
                  title="Logout"
                >
                  <LogOut className="h-5.5 w-5.5" />
                </button>
              </div>
            ) : (
              <button 
                onClick={() => setShowAuthModal(true)}
                className="flex items-center space-x-1.5 px-4 py-2 bg-gradient-to-r from-slate-900 to-slate-800 hover:from-slate-800 hover:to-slate-700 text-white rounded-xl font-medium text-sm shadow-md transition"
              >
                <User className="h-4 w-4" />
                <span>Login</span>
              </button>
            )}

          </div>
        </div>
      </header>

      {/* --------------------------------------------------------
          Main Layout & Tab Switching
          -------------------------------------------------------- */}
      <main className="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-8">
        
        {/* Banner notifying active Mode */}
        {isDemoMode && (
          <div className="mb-6 p-3 rounded-xl border border-amber-200 bg-amber-50/50 text-amber-800 flex items-center justify-between text-xs font-semibold">
            <div className="flex items-center space-x-2">
              <ShieldCheck className="h-4 w-4" />
              <span>Running in Simulation Mode (No backend connection found).</span>
            </div>
            <button 
              onClick={() => {
                setUser({ id: 1, email: 'admin@medicare.com', role: 'ADMIN' });
                setActiveTab('admin');
              }}
              className="px-2 py-1 bg-amber-100 hover:bg-amber-200 border border-amber-300 rounded text-amber-900 transition"
            >
              Auto-login Admin
            </button>
          </div>
        )}

        {/* Home Catalog View */}
        {activeTab === 'home' && (
          <div>
            {/* Hero Section */}
            <div className="relative mb-12 bg-gradient-to-r from-slate-900 to-slate-800 rounded-3xl overflow-hidden shadow-xl p-8 sm:p-12 text-white">
              <div className="absolute top-0 right-0 h-full w-1/3 opacity-10 pointer-events-none">
                <div className="h-full w-full bg-[radial-gradient(ellipse_at_top_right,_var(--tw-gradient-stops))] from-teal-400 via-emerald-600 to-slate-900"></div>
              </div>
              <div className="max-w-2xl relative z-10">
                <span className="px-3 py-1 bg-emerald-500/20 text-emerald-300 border border-emerald-500/30 rounded-full text-xs font-semibold tracking-wider uppercase">Apollo Inspired Care</span>
                <h1 className="text-4xl sm:text-5xl font-extrabold mt-4 mb-4 tracking-tight leading-tight">
                  Your Trusted Pharmacy, <br />
                  <span className="bg-gradient-to-r from-emerald-400 to-teal-300 bg-clip-text text-transparent">Delivered Instant.</span>
                </h1>
                <p className="text-slate-300 text-base sm:text-lg mb-8 font-light">
                  Order authentic medicines, upload prescriptions for quick pharmacist verification, and track packages in real-time.
                </p>
                <div className="flex flex-col sm:flex-row space-y-3 sm:space-y-0 sm:space-x-4">
                  <div className="relative flex-1">
                    <Search className="absolute left-3.5 top-3.5 h-5 w-5 text-slate-400" />
                    <input 
                      type="text" 
                      placeholder="Search drugs, brands, or manufacturers..."
                      value={searchQuery}
                      onChange={(e) => setSearchQuery(e.target.value)}
                      className="w-full pl-11 pr-4 py-3 bg-white/10 hover:bg-white/15 focus:bg-white text-slate-100 focus:text-slate-950 rounded-xl outline-none border border-white/10 focus:border-white/30 transition placeholder-slate-400"
                    />
                  </div>
                </div>
              </div>
            </div>

            {/* Catalog content */}
            <div className="grid grid-cols-1 lg:grid-cols-4 gap-8">
              
              {/* Sidebar Category Filter */}
              <div className="lg:col-span-1 space-y-6">
                <div className="bg-white p-6 rounded-2xl border border-slate-200">
                  <h3 className="text-sm font-bold text-slate-800 uppercase tracking-wider mb-4">Categories</h3>
                  <div className="flex flex-wrap lg:flex-col gap-2">
                    <button 
                      onClick={() => setSelectedCategory(null)}
                      className={`px-4 py-2.5 rounded-xl text-sm font-medium text-left transition ${selectedCategory === null ? 'bg-slate-900 text-white' : 'bg-slate-50 text-slate-600 hover:bg-slate-100'}`}
                    >
                      All Categories
                    </button>
                    {categories.map(cat => (
                      <button 
                        key={cat.id}
                        onClick={() => setSelectedCategory(cat.id)}
                        className={`px-4 py-2.5 rounded-xl text-sm font-medium text-left transition ${selectedCategory === cat.id ? 'bg-slate-900 text-white' : 'bg-slate-50 text-slate-600 hover:bg-slate-100'}`}
                      >
                        {cat.name}
                      </button>
                    ))}
                  </div>
                </div>
              </div>

              {/* Medicines Grid */}
              <div className="lg:col-span-3">
                <div className="flex items-center justify-between mb-6">
                  <h2 className="text-xl font-bold text-slate-800">Medicines ({filteredMedicines.length})</h2>
                </div>

                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
                  {filteredMedicines.map(med => (
                    <div 
                      key={med.id}
                      className="group bg-white rounded-2xl border border-slate-200 hover:border-slate-300 overflow-hidden shadow-sm hover:shadow-md transition duration-200 flex flex-col justify-between"
                    >
                      <div>
                        <div className="relative h-48 bg-slate-100 overflow-hidden">
                          <img 
                            src={med.imageUrl} 
                            alt={med.name} 
                            className="h-full w-full object-cover group-hover:scale-105 transition duration-300"
                          />
                          {med.prescriptionRequired && (
                            <span className="absolute top-3 right-3 flex items-center space-x-1 px-2.5 py-1 bg-amber-500/90 backdrop-blur text-white text-[10px] font-bold rounded-lg uppercase tracking-wider">
                              <ShieldAlert className="h-3 w-3" />
                              <span>Rx Needed</span>
                            </span>
                          )}
                        </div>

                        <div className="p-5">
                          <span className="text-[10px] font-bold text-slate-400 uppercase tracking-widest">{med.brand}</span>
                          <h4 className="font-bold text-slate-900 text-lg group-hover:text-emerald-600 transition">{med.name}</h4>
                          <p className="text-slate-500 text-xs mt-1.5 line-clamp-2">{med.description}</p>
                        </div>
                      </div>

                      <div className="p-5 pt-0 flex items-center justify-between border-t border-slate-100 mt-4">
                        <div>
                          <span className="text-slate-400 text-[10px] font-semibold block uppercase">Price</span>
                          <span className="text-xl font-extrabold text-slate-900">${med.price.toFixed(2)}</span>
                        </div>
                        <button 
                          onClick={() => addToCart(med)}
                          className="px-4 py-2.5 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-semibold transition"
                        >
                          Add to Cart
                        </button>
                      </div>
                    </div>
                  ))}
                </div>
              </div>

            </div>
          </div>
        )}

        {/* --------------------------------------------------------
            Cart View
            -------------------------------------------------------- */}
        {activeTab === 'cart' && (
          <div className="max-w-4xl mx-auto">
            <h2 className="text-2xl font-bold text-slate-800 mb-8 flex items-center space-x-2">
              <ShoppingCart className="h-6 w-6 text-slate-700" />
              <span>Your Shopping Cart</span>
            </h2>

            {cart.length === 0 ? (
              <div className="bg-white p-12 rounded-2xl border border-slate-200 text-center">
                <ShoppingBag className="h-12 w-12 text-slate-300 mx-auto mb-4" />
                <h4 className="font-bold text-slate-800 text-lg">Your cart is empty</h4>
                <p className="text-slate-500 text-sm mt-1 mb-6">Browse our catalog and add items to get started.</p>
                <button 
                  onClick={() => setActiveTab('home')}
                  className="px-6 py-2.5 bg-slate-900 hover:bg-slate-800 text-white font-semibold rounded-xl text-sm transition"
                >
                  Shop Medicines
                </button>
              </div>
            ) : (
              <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
                
                {/* Cart Items List */}
                <div className="lg:col-span-2 space-y-4">
                  {cart.map(item => (
                    <div key={item.medicineId} className="bg-white p-5 rounded-2xl border border-slate-200 flex items-center space-x-4">
                      <img src={item.imageUrl} alt={item.medicineName} className="h-16 w-16 rounded-xl object-cover" />
                      <div className="flex-1">
                        <div className="flex items-start justify-between">
                          <div>
                            <span className="text-[10px] font-bold text-slate-400 block uppercase">{item.brand}</span>
                            <h4 className="font-bold text-slate-950 text-sm">{item.medicineName}</h4>
                          </div>
                          <span className="font-bold text-slate-900 text-base">${(item.price * item.quantity).toFixed(2)}</span>
                        </div>
                        
                        <div className="flex items-center justify-between mt-4">
                          <div className="flex items-center space-x-2 bg-slate-50 border border-slate-200 rounded-lg p-1">
                            <button 
                              onClick={() => updateCartQty(item.medicineId, item.quantity - 1)}
                              className="h-7 w-7 flex items-center justify-center hover:bg-white hover:shadow-sm rounded font-bold text-slate-600 transition"
                            >
                              -
                            </button>
                            <span className="text-xs px-2.5 font-bold text-slate-800">{item.quantity}</span>
                            <button 
                              onClick={() => updateCartQty(item.medicineId, item.quantity + 1)}
                              className="h-7 w-7 flex items-center justify-center hover:bg-white hover:shadow-sm rounded font-bold text-slate-600 transition"
                            >
                              +
                            </button>
                          </div>
                          {item.prescriptionRequired && (
                            <span className="flex items-center space-x-1 text-amber-600 text-[10px] font-bold uppercase">
                              <ShieldAlert className="h-3.5 w-3.5" />
                              <span>Rx Required</span>
                            </span>
                          )}
                        </div>
                      </div>
                    </div>
                  ))}
                </div>

                {/* Checkout Panel */}
                <div className="lg:col-span-1 space-y-6">
                  
                  {/* Prescription Upload Card */}
                  {cart.some(item => item.prescriptionRequired) && (
                    <div className="bg-gradient-to-tr from-amber-50 to-amber-100/50 border border-amber-200 p-6 rounded-2xl">
                      <div className="flex items-start space-x-3">
                        <ShieldAlert className="h-5 w-5 text-amber-600 mt-0.5" />
                        <div>
                          <h4 className="font-bold text-amber-900 text-sm">Prescription Required</h4>
                          <p className="text-amber-700 text-xs mt-1">One or more items in your cart requires a valid prescription to checkout.</p>
                        </div>
                      </div>
                      
                      <div className="mt-5">
                        <label className="flex flex-col items-center justify-center bg-white border border-dashed border-amber-300 rounded-xl p-4 cursor-pointer hover:bg-amber-50/50 transition">
                          <Upload className="h-5 w-5 text-amber-500 mb-1.5" />
                          <span className="text-xs font-bold text-amber-800">Upload Rx Image</span>
                          <input type="file" onChange={handleRxUpload} className="hidden" accept="image/*" />
                        </label>
                        {uploadedRxId && (
                          <div className="mt-3 flex items-center space-x-2 text-emerald-600 text-xs font-semibold bg-emerald-50 border border-emerald-200 rounded-lg p-2">
                            <CheckCircle className="h-4 w-4" />
                            <span>Prescription uploaded (ID: #{uploadedRxId})</span>
                          </div>
                        )}
                      </div>
                    </div>
                  )}

                  {/* Delivery Address */}
                  <div className="bg-white p-6 rounded-2xl border border-slate-200">
                    <h4 className="font-bold text-slate-800 text-sm mb-3 flex items-center space-x-2">
                      <MapPin className="h-4.5 w-4.5 text-slate-500" />
                      <span>Shipping Address</span>
                    </h4>
                    <textarea 
                      value={shippingAddress}
                      onChange={(e) => setShippingAddress(e.target.value)}
                      className="w-full p-3 border border-slate-200 rounded-xl text-xs outline-none focus:border-slate-400 transition"
                      rows={3}
                    />
                  </div>

                  {/* Cart Total & Action */}
                  <div className="bg-white p-6 rounded-2xl border border-slate-200">
                    <div className="flex justify-between items-center mb-4">
                      <span className="text-slate-500 font-medium text-sm">Subtotal</span>
                      <span className="font-extrabold text-slate-900 text-2xl">
                        ${cart.reduce((sum, item) => sum + (item.price * item.quantity), 0).toFixed(2)}
                      </span>
                    </div>
                    <button 
                      onClick={handleCheckout}
                      className="w-full py-3.5 bg-gradient-to-r from-emerald-500 to-teal-500 hover:from-emerald-600 hover:to-teal-600 text-white font-bold rounded-xl text-sm shadow-lg shadow-emerald-500/20 transition duration-200"
                    >
                      Checkout Order
                    </button>
                  </div>

                </div>

              </div>
            )}
          </div>
        )}

        {/* --------------------------------------------------------
            Orders Tracker / History View
            -------------------------------------------------------- */}
        {activeTab === 'orders' && (
          <div className="max-w-4xl mx-auto">
            <h2 className="text-2xl font-bold text-slate-800 mb-8">My Orders</h2>

            {orders.length === 0 ? (
              <div className="bg-white p-8 rounded-2xl border border-slate-200 text-center text-slate-500">
                You have not placed any orders yet.
              </div>
            ) : (
              <div className="space-y-6">
                {orders.map(order => (
                  <div key={order.id} className="bg-white rounded-2xl border border-slate-200 p-6 shadow-sm">
                    <div className="flex flex-col sm:flex-row justify-between sm:items-center pb-4 border-b border-slate-100 mb-6">
                      <div>
                        <span className="text-xs font-semibold text-slate-400">ORDER ID</span>
                        <h3 className="text-lg font-bold text-slate-900">#MD-{order.id}</h3>
                      </div>
                      <div className="mt-2 sm:mt-0 text-right">
                        <span className="text-xs font-semibold text-slate-400 block">TOTAL AMOUNT</span>
                        <span className="text-lg font-bold text-slate-900">${order.totalAmount.toFixed(2)}</span>
                      </div>
                    </div>

                    {/* Timeline Tracker */}
                    <div className="mb-6">
                      <span className="text-xs font-bold text-slate-500 uppercase tracking-wider block mb-4">Tracking Status</span>
                      <div className="grid grid-cols-5 text-center">
                        {[
                          { label: 'Placed', active: ['PENDING_PRESCRIPTION', 'PLACED', 'APPROVED', 'SHIPPED', 'DELIVERED'].includes(order.status) },
                          { label: 'Rx Validated', active: ['PLACED', 'APPROVED', 'SHIPPED', 'DELIVERED'].includes(order.status) },
                          { label: 'Approved', active: ['APPROVED', 'SHIPPED', 'DELIVERED'].includes(order.status) },
                          { label: 'Shipped', active: ['SHIPPED', 'DELIVERED'].includes(order.status) },
                          { label: 'Delivered', active: ['DELIVERED'].includes(order.status) }
                        ].map((step, idx) => (
                          <div key={idx} className="flex flex-col items-center">
                            <div className={`h-8 w-8 rounded-full flex items-center justify-center border font-bold text-xs ${step.active ? 'bg-emerald-500 border-emerald-500 text-white' : 'bg-slate-50 border-slate-200 text-slate-400'}`}>
                              {idx + 1}
                            </div>
                            <span className={`text-[10px] font-semibold mt-2 ${step.active ? 'text-slate-800' : 'text-slate-400'}`}>{step.label}</span>
                          </div>
                        ))}
                      </div>
                    </div>

                    <div className="flex flex-col sm:flex-row justify-between sm:items-center bg-slate-50 p-4 rounded-xl border border-slate-100 text-xs">
                      <div>
                        <span className="font-semibold text-slate-500 block">Shipping Address:</span>
                        <span className="text-slate-700 font-medium">{order.shippingAddress}</span>
                      </div>
                      <div className="mt-2 sm:mt-0 text-right">
                        <span className="font-semibold text-slate-500 block">Status:</span>
                        <span className="px-2.5 py-1 bg-emerald-100 text-emerald-800 font-bold rounded-lg uppercase tracking-wider text-[10px]">
                          {order.status}
                        </span>
                      </div>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </div>
        )}

        {/* --------------------------------------------------------
            Admin View
            -------------------------------------------------------- */}
        {activeTab === 'admin' && (
          <div className="space-y-8">
            
            {/* Stats Dashboard */}
            <div className="grid grid-cols-1 md:grid-cols-4 gap-6">
              {[
                { title: 'Total Sales', val: '$3,450.00', icon: TrendingUp, color: 'text-emerald-500 bg-emerald-50' },
                { title: 'Total Orders', val: '42', icon: ShoppingBag, color: 'text-blue-500 bg-blue-50' },
                { title: 'Out of Stock Alert', val: '1', icon: AlertTriangle, color: 'text-rose-500 bg-rose-50' },
                { title: 'Pending Prescriptions', val: pendingRxList.length.toString(), icon: FileText, color: 'text-amber-500 bg-amber-50' }
              ].map((stat, idx) => (
                <div key={idx} className="bg-white p-6 rounded-2xl border border-slate-200 flex items-center justify-between shadow-sm">
                  <div>
                    <span className="text-slate-400 font-semibold text-xs uppercase tracking-wider block">{stat.title}</span>
                    <span className="text-2xl font-extrabold text-slate-900 block mt-1">{stat.val}</span>
                  </div>
                  <div className={`p-3 rounded-xl ${stat.color}`}>
                    <stat.icon className="h-6 w-6" />
                  </div>
                </div>
              ))}
            </div>

            {/* Medicine CRUD and Category CRUD */}
            <div className="grid grid-cols-1 lg:grid-cols-3 gap-8">
              
              {/* CRUD Add Form */}
              <div className="lg:col-span-1">
                <div className="bg-white p-6 rounded-2xl border border-slate-200">
                  <h3 className="text-base font-bold text-slate-900 mb-6">Add New Medicine</h3>
                  <form onSubmit={handleAdminAddMed} className="space-y-4">
                    <div>
                      <label className="text-xs font-semibold text-slate-500 block mb-1">Medicine Name</label>
                      <input 
                        type="text" required placeholder="e.g. Paracetamol 500mg"
                        value={newMedicine.name} onChange={(e) => setNewMedicine({...newMedicine, name: e.target.value})}
                        className="w-full p-2.5 border border-slate-200 rounded-xl text-xs outline-none"
                      />
                    </div>
                    <div>
                      <label className="text-xs font-semibold text-slate-500 block mb-1">Brand</label>
                      <input 
                        type="text" required placeholder="e.g. Crocin"
                        value={newMedicine.brand} onChange={(e) => setNewMedicine({...newMedicine, brand: e.target.value})}
                        className="w-full p-2.5 border border-slate-200 rounded-xl text-xs outline-none"
                      />
                    </div>
                    <div>
                      <label className="text-xs font-semibold text-slate-500 block mb-1">Manufacturer</label>
                      <input 
                        type="text" placeholder="e.g. Pfizer"
                        value={newMedicine.manufacturer} onChange={(e) => setNewMedicine({...newMedicine, manufacturer: e.target.value})}
                        className="w-full p-2.5 border border-slate-200 rounded-xl text-xs outline-none"
                      />
                    </div>
                    <div>
                      <label className="text-xs font-semibold text-slate-500 block mb-1">Price ($)</label>
                      <input 
                        type="number" step="0.01" required
                        value={newMedicine.price} onChange={(e) => setNewMedicine({...newMedicine, price: Number(e.target.value)})}
                        className="w-full p-2.5 border border-slate-200 rounded-xl text-xs outline-none"
                      />
                    </div>
                    <div>
                      <label className="text-xs font-semibold text-slate-500 block mb-1">Category</label>
                      <select 
                        value={newMedicine.categoryId} onChange={(e) => setNewMedicine({...newMedicine, categoryId: Number(e.target.value)})}
                        className="w-full p-2.5 border border-slate-200 rounded-xl text-xs outline-none"
                      >
                        {categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
                      </select>
                    </div>
                    <div className="flex items-center space-x-2 py-2">
                      <input 
                        type="checkbox" id="rxReq"
                        checked={newMedicine.prescriptionRequired} onChange={(e) => setNewMedicine({...newMedicine, prescriptionRequired: e.target.checked})}
                        className="rounded"
                      />
                      <label htmlFor="rxReq" className="text-xs font-semibold text-slate-700">Prescription Required</label>
                    </div>
                    <button 
                      type="submit"
                      className="w-full py-3 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-bold transition"
                    >
                      Save Medicine
                    </button>
                  </form>
                </div>
              </div>

              {/* Medicine List */}
              <div className="lg:col-span-2">
                <div className="bg-white rounded-2xl border border-slate-200 overflow-hidden shadow-sm">
                  <div className="p-6 border-b border-slate-100 flex items-center justify-between">
                    <h3 className="font-bold text-slate-900 text-sm">Medicine Inventory Catalog</h3>
                  </div>
                  <div className="overflow-x-auto">
                    <table className="w-full border-collapse text-left text-xs text-slate-600">
                      <thead className="bg-slate-50 text-slate-500 uppercase font-semibold">
                        <tr>
                          <th className="px-6 py-4">Medicine</th>
                          <th className="px-6 py-4">Brand</th>
                          <th className="px-6 py-4">Category</th>
                          <th className="px-6 py-4">Price</th>
                          <th className="px-6 py-4">Rx</th>
                        </tr>
                      </thead>
                      <tbody className="divide-y divide-slate-100">
                        {medicines.map(med => (
                          <tr key={med.id} className="hover:bg-slate-50/50">
                            <td className="px-6 py-4 font-bold text-slate-900">{med.name}</td>
                            <td className="px-6 py-4">{med.brand}</td>
                            <td className="px-6 py-4">{med.categoryName}</td>
                            <td className="px-6 py-4 font-bold text-slate-800">${med.price.toFixed(2)}</td>
                            <td className="px-6 py-4">
                              <span className={`px-2 py-0.5 rounded font-bold uppercase text-[9px] ${med.prescriptionRequired ? 'bg-amber-100 text-amber-800' : 'bg-slate-100 text-slate-600'}`}>
                                {med.prescriptionRequired ? 'Yes' : 'No'}
                              </span>
                            </td>
                          </tr>
                        ))}
                      </tbody>
                    </table>
                  </div>
                </div>
              </div>

            </div>
          </div>
        )}

        {/* --------------------------------------------------------
            Pharmacist Desk
            -------------------------------------------------------- */}
        {activeTab === 'pharmacist' && (
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
            
            {/* Pending Prescriptions List */}
            <div>
              <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
                <h3 className="text-base font-bold text-slate-900 mb-6 flex items-center space-x-2">
                  <FileText className="h-5 w-5 text-amber-500" />
                  <span>Pending Prescription Validations ({pendingRxList.length})</span>
                </h3>

                {pendingRxList.length === 0 ? (
                  <div className="text-center py-12 text-slate-400 text-sm">No prescriptions pending verification.</div>
                ) : (
                  <div className="space-y-4">
                    {pendingRxList.map(rx => (
                      <div key={rx.id} className="border border-slate-100 p-4 rounded-xl flex flex-col justify-between bg-slate-50/50">
                        <div className="flex items-start justify-between">
                          <div>
                            <span className="text-[10px] font-bold text-slate-400 uppercase tracking-wider block">Rx ID: #{rx.id}</span>
                            <span className="text-xs text-slate-600 block mt-1">Uploaded on {rx.uploadedAt}</span>
                          </div>
                          <span className="px-2 py-0.5 bg-amber-100 text-amber-800 rounded font-bold text-[9px] uppercase">{rx.status}</span>
                        </div>
                        
                        <div className="mt-4 flex items-center space-x-3">
                          <a 
                            href={rx.imageUrl} target="_blank" rel="noreferrer"
                            className="px-3 py-1.5 bg-white hover:bg-slate-100 border border-slate-200 text-slate-700 font-semibold rounded-lg text-xs transition"
                          >
                            View Image
                          </a>
                          <button 
                            onClick={() => verifyPrescription(rx.id, true)}
                            className="px-3 py-1.5 bg-emerald-600 hover:bg-emerald-700 text-white font-semibold rounded-lg text-xs transition flex items-center space-x-1"
                          >
                            <Check className="h-3.5 w-3.5" />
                            <span>Verify</span>
                          </button>
                          <button 
                            onClick={() => verifyPrescription(rx.id, false)}
                            className="px-3 py-1.5 bg-rose-600 hover:bg-rose-700 text-white font-semibold rounded-lg text-xs transition flex items-center space-x-1"
                          >
                            <X className="h-3.5 w-3.5" />
                            <span>Reject</span>
                          </button>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>

            {/* Pending Order Approvals */}
            <div>
              <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
                <h3 className="text-base font-bold text-slate-900 mb-6 flex items-center space-x-2">
                  <ShieldCheck className="h-5 w-5 text-emerald-500" />
                  <span>Pending Order Approvals ({pendingOrdersList.length})</span>
                </h3>

                {pendingOrdersList.length === 0 ? (
                  <div className="text-center py-12 text-slate-400 text-sm">No orders pending pharmacist approval.</div>
                ) : (
                  <div className="space-y-4">
                    {pendingOrdersList.map(ord => (
                      <div key={ord.id} className="border border-slate-100 p-4 rounded-xl flex flex-col justify-between bg-slate-50/50">
                        <div className="flex justify-between items-start">
                          <div>
                            <span className="text-[10px] font-bold text-slate-400 block">ORDER ID: #MD-{ord.id}</span>
                            <span className="text-sm font-extrabold text-slate-950 block mt-1">${ord.totalAmount.toFixed(2)}</span>
                          </div>
                          <span className="px-2 py-0.5 bg-blue-100 text-blue-800 rounded font-bold text-[9px] uppercase">{ord.status}</span>
                        </div>

                        <div className="mt-4 flex items-center justify-between">
                          <button 
                            onClick={() => approveOrder(ord.id)}
                            className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white font-bold rounded-xl text-xs transition"
                          >
                            Approve Order
                          </button>
                          <button 
                            onClick={() => assignDelivery(ord.id, 4)} // Mock Delivery Partner ID 4
                            className="px-4 py-2 bg-slate-900 hover:bg-slate-800 text-white font-bold rounded-xl text-xs transition"
                          >
                            Assign to Logistics
                          </button>
                        </div>
                      </div>
                    ))}
                  </div>
                )}
              </div>
            </div>

          </div>
        )}

        {/* --------------------------------------------------------
            Logistics Desk (Delivery Partner)
            -------------------------------------------------------- */}
        {activeTab === 'delivery' && (
          <div className="max-w-xl mx-auto">
            <div className="bg-white p-6 rounded-2xl border border-slate-200 shadow-sm">
              <h3 className="text-base font-bold text-slate-900 mb-6 flex items-center space-x-2">
                <Truck className="h-5 w-5 text-teal-500" />
                <span>Assigned Deliveries ({assignedDeliveries.length})</span>
              </h3>

              {assignedDeliveries.length === 0 ? (
                <div className="text-center py-12 text-slate-400 text-sm">No pending logistics orders assigned.</div>
              ) : (
                <div className="space-y-6">
                  {assignedDeliveries.map(ord => (
                    <div key={ord.id} className="border border-slate-100 p-5 rounded-xl bg-slate-50/50">
                      <div className="flex justify-between items-start mb-3">
                        <div>
                          <span className="text-[10px] font-bold text-slate-400 block">ORDER ID: #MD-{ord.id}</span>
                          <span className="text-xs font-semibold text-slate-600 block mt-1">Delivery Address:</span>
                          <span className="text-xs font-bold text-slate-900">{ord.shippingAddress}</span>
                        </div>
                      </div>

                      <div className="flex items-center space-x-3 mt-4 pt-3 border-t border-slate-200/60">
                        {ord.status === 'SHIPPED' ? (
                          <button 
                            onClick={() => updateDeliveryStatus(ord.id, 'DELIVERED')}
                            className="px-4 py-2 bg-emerald-600 hover:bg-emerald-700 text-white font-bold rounded-xl text-xs transition"
                          >
                            Mark Delivered
                          </button>
                        ) : (
                          <span className="text-emerald-700 font-bold text-xs flex items-center space-x-1 bg-emerald-50 border border-emerald-100 px-3 py-1.5 rounded-lg">
                            <CheckCircle className="h-4 w-4" />
                            <span>Successfully Delivered</span>
                          </span>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        )}

      </main>

      {/* --------------------------------------------------------
          Login & Register Modal Dialog
          -------------------------------------------------------- */}
      {showAuthModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-slate-900/60 backdrop-blur-sm">
          <div className="bg-white max-w-md w-full rounded-2xl overflow-hidden shadow-2xl border border-slate-100 p-6 relative">
            <button 
              onClick={() => setShowAuthModal(false)}
              className="absolute top-4 right-4 text-slate-400 hover:text-slate-600 transition"
            >
              <X className="h-5.5 w-5.5" />
            </button>

            {isRegistering ? (
              // Registration View
              <div>
                <h3 className="text-xl font-bold text-slate-950 mb-1">Create Account</h3>
                <p className="text-xs text-slate-500 mb-6">Register to order medicines and track prescriptions.</p>
                <form onSubmit={handleRegister} className="space-y-4">
                  <div>
                    <label className="text-xs font-semibold text-slate-500 block mb-1">Email</label>
                    <input 
                      type="email" required placeholder="e.g. user@gmail.com"
                      value={registerForm.email} onChange={(e) => setRegisterForm({...registerForm, email: e.target.value})}
                      className="w-full p-2.5 border border-slate-200 rounded-xl text-xs outline-none focus:border-slate-400 transition"
                    />
                  </div>
                  <div>
                    <label className="text-xs font-semibold text-slate-500 block mb-1">Password</label>
                    <input 
                      type="password" required
                      value={registerForm.password} onChange={(e) => setRegisterForm({...registerForm, password: e.target.value})}
                      className="w-full p-2.5 border border-slate-200 rounded-xl text-xs outline-none focus:border-slate-400 transition"
                    />
                  </div>
                  <div className="grid grid-cols-2 gap-4">
                    <div>
                      <label className="text-xs font-semibold text-slate-500 block mb-1">First Name</label>
                      <input 
                        type="text" required placeholder="e.g. John"
                        value={registerForm.firstName} onChange={(e) => setRegisterForm({...registerForm, firstName: e.target.value})}
                        className="w-full p-2.5 border border-slate-200 rounded-xl text-xs outline-none focus:border-slate-400 transition"
                      />
                    </div>
                    <div>
                      <label className="text-xs font-semibold text-slate-500 block mb-1">Last Name</label>
                      <input 
                        type="text" required placeholder="e.g. Doe"
                        value={registerForm.lastName} onChange={(e) => setRegisterForm({...registerForm, lastName: e.target.value})}
                        className="w-full p-2.5 border border-slate-200 rounded-xl text-xs outline-none focus:border-slate-400 transition"
                      />
                    </div>
                  </div>
                  <div>
                    <label className="text-xs font-semibold text-slate-500 block mb-1">Phone</label>
                    <input 
                      type="text" required placeholder="e.g. 9876543210"
                      value={registerForm.phone} onChange={(e) => setRegisterForm({...registerForm, phone: e.target.value})}
                      className="w-full p-2.5 border border-slate-200 rounded-xl text-xs outline-none focus:border-slate-400 transition"
                    />
                  </div>
                  <button 
                    type="submit"
                    className="w-full py-3 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-bold transition"
                  >
                    Register Account
                  </button>
                  <p className="text-center text-xs text-slate-500 mt-4">
                    Already have an account?{' '}
                    <button type="button" onClick={() => setIsRegistering(false)} className="text-emerald-600 font-bold hover:underline">
                      Login instead
                    </button>
                  </p>
                </form>
              </div>
            ) : (
              // Login View
              <div>
                <h3 className="text-xl font-bold text-slate-950 mb-1">Welcome Back</h3>
                <p className="text-xs text-slate-500 mb-6">Login to access your MediCare dashboard.</p>
                
                <form onSubmit={handleLogin} className="space-y-4">
                  <div>
                    <label className="text-xs font-semibold text-slate-500 block mb-1">Email</label>
                    <input 
                      type="email" required placeholder="e.g. customer@medicare.com"
                      value={loginEmail} onChange={(e) => setLoginEmail(e.target.value)}
                      className="w-full p-2.5 border border-slate-200 rounded-xl text-xs outline-none focus:border-slate-400 transition"
                    />
                  </div>
                  <div>
                    <label className="text-xs font-semibold text-slate-500 block mb-1">Password</label>
                    <input 
                      type="password" required placeholder="password123"
                      value={loginPassword} onChange={(e) => setLoginPassword(e.target.value)}
                      className="w-full p-2.5 border border-slate-200 rounded-xl text-xs outline-none focus:border-slate-400 transition"
                    />
                  </div>
                  <button 
                    type="submit"
                    className="w-full py-3 bg-slate-900 hover:bg-slate-800 text-white rounded-xl text-xs font-bold transition"
                  >
                    Sign In
                  </button>
                  <p className="text-center text-xs text-slate-500 mt-4">
                    New to MediCare?{' '}
                    <button type="button" onClick={() => setIsRegistering(true)} className="text-emerald-600 font-bold hover:underline">
                      Create an account
                    </button>
                  </p>
                </form>
              </div>
            )}
          </div>
        </div>
      )}

      {/* Footer */}
      <footer className="bg-slate-900 text-slate-400 pt-16 pb-8 border-t border-slate-800">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 grid grid-cols-1 md:grid-cols-4 gap-8 mb-12 text-left">
          <div>
            <div className="flex items-center space-x-3 mb-4">
              <div className="p-2 bg-emerald-500 rounded-lg text-white">
                <Pill className="h-5 w-5" />
              </div>
              <span className="text-lg font-bold text-white">MediCare</span>
            </div>
            <p className="text-xs text-slate-400 leading-relaxed">
              Your trusted online pharmacy network. Bridging the gap between certified pharmacists, healthcare products, and you.
            </p>
          </div>
          <div>
            <h4 className="text-white text-xs font-bold uppercase tracking-wider mb-4">Quick Links</h4>
            <ul className="space-y-2 text-xs">
              <li><button onClick={() => setActiveTab('home')} className="hover:text-white transition">Medicine Catalog</button></li>
              <li><button onClick={() => { if (user) setActiveTab('cart'); else setShowAuthModal(true); }} className="hover:text-white transition">Shopping Cart</button></li>
              <li><button onClick={() => { if (user) setActiveTab('orders'); else setShowAuthModal(true); }} className="hover:text-white transition">Track Orders</button></li>
            </ul>
          </div>
          <div>
            <h4 className="text-white text-xs font-bold uppercase tracking-wider mb-4">Our Services</h4>
            <ul className="space-y-2 text-xs">
              <li><span className="text-slate-400">Prescription Verification</span></li>
              <li><span className="text-slate-400">Express Medicine Delivery</span></li>
              <li><span className="text-slate-400">Consult Certified Pharmacists</span></li>
            </ul>
          </div>
          <div>
            <h4 className="text-white text-xs font-bold uppercase tracking-wider mb-4">Contact & Locations</h4>
            <p className="text-xs text-slate-400 leading-relaxed mb-2">
              Have questions? Contact our customer support desk.
            </p>
            <p className="text-xs text-emerald-400 font-semibold">support@medicare.com</p>
            <p className="text-xs text-slate-400 mt-1 font-medium">1800-MED-CARE (Toll Free)</p>
            <p className="text-[11px] text-slate-500 mt-2.5 leading-snug">
              Headquarters:<br />
              456 Healthcare Blvd, Sector 7,<br />
              Bangalore, KA, India - 560001
            </p>
          </div>
        </div>
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 border-t border-slate-800 pt-8 flex flex-col md:flex-row items-center justify-between text-xs text-slate-500">
          <p>&copy; {new Date().getFullYear()} MediCare Pharmacy Platform. All rights reserved. Your health, our priority.</p>
          <div className="flex space-x-4 mt-4 md:mt-0">
            <a href="#" onClick={(e) => e.preventDefault()} className="hover:text-white transition">Privacy Policy</a>
            <a href="#" onClick={(e) => e.preventDefault()} className="hover:text-white transition">Terms of Service</a>
            <a href="#" onClick={(e) => e.preventDefault()} className="hover:text-white transition">Refund Policy</a>
            <a href="#" onClick={(e) => e.preventDefault()} className="hover:text-white transition">Sitemap</a>
          </div>
        </div>
      </footer>

      {/* Floating Toast Notification */}
      {toast && (
        <div className={`fixed bottom-5 right-5 z-50 flex items-center space-x-2 px-4 py-3 rounded-xl shadow-xl text-white text-xs font-bold transition-all duration-300 transform translate-y-0 ${toast.type === 'success' ? 'bg-emerald-600' : 'bg-rose-600'}`}>
          <Check className="h-4.5 w-4.5" />
          <span>{toast.message}</span>
        </div>
      )}

    </div>
  );
}
