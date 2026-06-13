import React, { useState, useEffect } from 'react';
import { 
  Package, 
  ShoppingCart, 
  Factory, 
  AlertTriangle,
  TrendingUp,
  Loader2
} from 'lucide-react';
import { 
  AreaChart, 
  Area, 
  XAxis, 
  YAxis, 
  CartesianGrid, 
  Tooltip, 
  ResponsiveContainer 
} from 'recharts';
import { getDashboard } from '../services/api';
import API from '../services/api';
import { useToast } from '../context/ToastContext';

const StatCard = ({ title, value, icon: Icon, color, bgColor }) => (
  <div className="glass-card p-6 rounded-2xl hover:shadow-lg transition-shadow duration-300">
    <div className="flex justify-between items-start">
      <div>
        <p className="text-sm font-medium text-slate-500 mb-1">{title}</p>
        <h3 className="text-3xl font-bold text-slate-900">{value}</h3>
      </div>
      <div className={`p-3 rounded-xl ${bgColor}`}>
        <Icon size={24} className={color} />
      </div>
    </div>
  </div>
);

const Dashboard = () => {
  const toast = useToast();
  const [stats, setStats] = useState({
    totalProducts: 0,
    totalSalesOrders: 0,
    totalPurchaseOrders: 0,
    totalManufacturingOrders: 0,
    lowStockCount: 0,
    lowStockProducts: [],
  });
  const [chartData, setChartData] = useState([]);
  const [chartLoading, setChartLoading] = useState(true);

  useEffect(() => {
    getDashboard()
      .then(res => setStats(res.data))
      .catch(() => toast.error('Failed to load dashboard stats.'));

    API.get('/dashboard/sales-trend')
      .then(res => setChartData(res.data))
      .catch(() => toast.error('Failed to load sales trend data.'))
      .finally(() => setChartLoading(false));
  }, []);

  return (
    <div className="space-y-8 animate-fade-in">
      <div>
        <h1 className="text-3xl font-bold text-slate-900">Dashboard</h1>
        <p className="text-slate-500">Welcome back! Here's what's happening today.</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
        <StatCard title="Total Products" value={stats.totalProducts} icon={Package} color="text-blue-600" bgColor="bg-blue-50" />
        <StatCard title="Sales Orders" value={stats.totalSalesOrders} icon={ShoppingCart} color="text-green-600" bgColor="bg-green-50" />
        <StatCard title="Manufacturing Orders" value={stats.totalManufacturingOrders} icon={Factory} color="text-orange-600" bgColor="bg-orange-50" />
        <StatCard title="Low Stock Items" value={stats.lowStockCount} icon={AlertTriangle} color="text-red-600" bgColor="bg-red-50" />
      </div>

      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        <div className="glass-card p-6 rounded-2xl h-[400px] flex flex-col">
          <div className="flex justify-between items-center mb-6">
            <h3 className="font-bold text-lg text-slate-900">Sales Trend (Last 6 Months)</h3>
            <div className="flex items-center gap-2 text-sm text-green-600">
              <TrendingUp size={16} />
              <span className="font-semibold">Orders / Month</span>
            </div>
          </div>
          <div className="flex-1">
            {chartLoading ? (
              <div className="flex items-center justify-center h-full text-slate-400">
                <Loader2 size={32} className="animate-spin" />
              </div>
            ) : (
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={chartData}>
                  <defs>
                    <linearGradient id="colorSales" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#0ea5e9" stopOpacity={0.15}/>
                      <stop offset="95%" stopColor="#0ea5e9" stopOpacity={0}/>
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#f1f5f9" />
                  <XAxis dataKey="name" axisLine={false} tickLine={false} tick={{fill: '#94a3b8', fontSize: 12}} dy={10} />
                  <YAxis axisLine={false} tickLine={false} tick={{fill: '#94a3b8', fontSize: 12}} allowDecimals={false} />
                  <Tooltip contentStyle={{borderRadius: '12px', border: 'none', boxShadow: '0 10px 15px -3px rgb(0 0 0 / 0.1)'}} />
                  <Area type="monotone" dataKey="sales" name="Sales Orders" stroke="#0ea5e9" strokeWidth={3} fillOpacity={1} fill="url(#colorSales)" />
                </AreaChart>
              </ResponsiveContainer>
            )}
          </div>
        </div>

        <div className="glass-card p-6 rounded-2xl h-[400px] flex flex-col">
          <h3 className="font-bold text-lg text-slate-900 mb-6">Low Stock Alerts</h3>
          <div className="space-y-4 flex-1 overflow-auto">
            {stats.lowStockProducts && stats.lowStockProducts.length > 0 ? (
              stats.lowStockProducts.map((p, i) => (
                <div key={i} className="flex items-center justify-between p-4 bg-red-50/50 rounded-xl border border-red-100">
                  <div className="flex items-center gap-3">
                    <div className="w-2 h-2 bg-red-500 rounded-full animate-pulse"></div>
                    <span className="text-sm font-semibold text-slate-800">{p.name}</span>
                  </div>
                  <span className="text-sm font-bold text-red-600">{p.freeToUse} left</span>
                </div>
              ))
            ) : (
              <div className="flex-1 flex items-center justify-center text-slate-400">
                <p>All stock levels are healthy 🎉</p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default Dashboard;
