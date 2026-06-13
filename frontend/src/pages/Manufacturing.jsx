import React, { useState, useEffect } from 'react';
import DataTable from '../components/DataTable';
import { Factory, Play, CheckCircle2, AlertCircle, Plus, X, Loader2 } from 'lucide-react';
import { getManufacturingOrders, createManufacturingOrder, confirmManufacturingOrder, startManufacturingOrder, completeManufacturingOrder, getProducts } from '../services/api';
import { useToast } from '../context/ToastContext';

const Manufacturing = () => {
  const toast = useToast();
  const [showModal, setShowModal] = useState(false);
  const [orders, setOrders] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [form, setForm] = useState({ productId: '', quantity: '' });

  const load = () => {
    setLoading(true);
    getManufacturingOrders()
      .then(r => setOrders(r.data.content || r.data))
      .catch(() => toast.error('Failed to load manufacturing orders'))
      .finally(() => setLoading(false));
    
    getProducts()
      .then(r => setProducts(r.data.content || r.data))
      .catch(() => {});
  };

  useEffect(() => { load(); }, []);

  const handleSave = async () => {
    if (!form.productId || !form.quantity) return toast.error('Please select a product and quantity');

    try {
      await createManufacturingOrder({
        product: { id: parseInt(form.productId) },
        quantity: parseInt(form.quantity),
      });
      setShowModal(false);
      setForm({ productId: '', quantity: '' });
      toast.success('Manufacturing Order (MO) created');
      load();
    } catch (err) {
      toast.error('Failed to create MO');
    }
  };

  const handleConfirm = async (row) => {
    try {
      await confirmManufacturingOrder(row.id);
      toast.success('MO confirmed. Ensure BoM components are available.');
      load();
    } catch (err) {
      toast.error('Failed to confirm MO');
    }
  };

  const handleStart = async (row) => {
    try {
      await startManufacturingOrder(row.id);
      toast.success('Production started');
      load();
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to start. Check component stock.');
    }
  };

  const handleComplete = async (row) => {
    try {
      await completeManufacturingOrder(row.id);
      toast.success('Production completed. Finished goods added to stock.');
      load();
    } catch (err) {
      toast.error('Failed to complete MO');
    }
  };

  const columns = [
    { header: 'MO #', accessor: 'orderNumber', render: (row) => <span className="font-bold text-slate-900">{row.orderNumber}</span> },
    { header: 'Product', accessor: 'product', render: (row) => row.product?.name },
    { header: 'Qty', accessor: 'quantity' },
    { header: 'Status', accessor: 'status', render: (row) => {
      const Styles = {
        DRAFT: 'bg-slate-100 text-slate-600',
        CONFIRMED: 'bg-blue-100 text-blue-600',
        IN_PROGRESS: 'bg-orange-100 text-orange-600',
        COMPLETED: 'bg-green-100 text-green-600',
      };
      return <span className={`px-2 py-1 rounded-md text-xs font-bold ${Styles[row.status]}`}>{row.status}</span>;
    }},
    { header: 'Created', accessor: 'createdAt', render: (row) => row.createdAt?.substring(0, 10) },
  ];

  // Derive stats from real data
  const inProduction = orders.filter(o => o.status === 'IN_PROGRESS').length;
  const completedToday = orders.filter(o => o.status === 'COMPLETED').length; // Simplification

  return (
    <div className="space-y-8 animate-fade-in">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-3xl font-bold text-slate-900">Manufacturing</h1>
          <p className="text-slate-500">Scale your production and monitor work orders.</p>
        </div>
        <button onClick={() => setShowModal(true)} className="btn-primary"><Plus size={20} />New MO</button>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-6">
        <div className="glass-card p-6 rounded-2xl flex items-center gap-4">
          <div className="p-4 bg-blue-50 text-blue-600 rounded-2xl"><Play size={24} /></div>
          <div><p className="text-sm text-slate-500 font-medium">In Production</p><h4 className="text-2xl font-bold text-slate-900">{inProduction} Orders</h4></div>
        </div>
        <div className="glass-card p-6 rounded-2xl flex items-center gap-4">
          <div className="p-4 bg-green-50 text-green-600 rounded-2xl"><CheckCircle2 size={24} /></div>
          <div><p className="text-sm text-slate-500 font-medium">Completed</p><h4 className="text-2xl font-bold text-slate-900">{completedToday} Orders</h4></div>
        </div>
        <div className="glass-card p-6 rounded-2xl flex items-center gap-4">
          <div className="p-4 bg-red-50 text-red-600 rounded-2xl"><AlertCircle size={24} /></div>
          <div><p className="text-sm text-slate-500 font-medium">Pending Drafts</p><h4 className="text-2xl font-bold text-slate-900">{orders.filter(o => o.status === 'DRAFT').length} MOs</h4></div>
        </div>
      </div>

      {loading ? (
        <div className="flex justify-center p-12"><Loader2 className="animate-spin text-primary-500" size={40} /></div>
      ) : (
        <DataTable 
          columns={columns} 
          data={orders} 
          onAction={(row) => {
            if (row.status === 'DRAFT') handleConfirm(row);
            else if (row.status === 'CONFIRMED') handleStart(row);
            else if (row.status === 'IN_PROGRESS') handleComplete(row);
          }}
          actionLabel={(row) => {
            if (row.status === 'DRAFT') return 'Confirm';
            if (row.status === 'CONFIRMED') return 'Start';
            if (row.status === 'IN_PROGRESS') return 'Complete';
            return 'View';
          }}
        />
      )}

      {showModal && (
        <div className="fixed inset-0 bg-slate-900/40 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl shadow-2xl w-full max-w-lg overflow-hidden animate-slide-up">
            <div className="p-8">
              <div className="flex justify-between items-center mb-6">
                <h2 className="text-2xl font-bold text-slate-900 flex items-center gap-2"><Factory className="text-primary-600" />New Manufacturing Order</h2>
                <button onClick={() => setShowModal(false)} className="text-slate-400 hover:text-slate-600"><X size={20} /></button>
              </div>
              <div className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Product to Produce</label>
                  <select className="w-full px-4 py-2 border border-slate-200 rounded-xl outline-none" 
                    value={form.productId} onChange={e => setForm({...form, productId: e.target.value})}>
                    <option value="">Select Product</option>
                    {products.filter(p => p.procurementType === 'MANUFACTURING').map(p => (
                      <option key={p.id} value={p.id}>{p.name}</option>
                    ))}
                  </select>
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Target Quantity</label>
                  <input type="number" value={form.quantity} onChange={e => setForm({...form, quantity: e.target.value})}
                    className="w-full px-4 py-2 border border-slate-200 rounded-xl outline-none" placeholder="0" />
                </div>
              </div>
            </div>
            <div className="p-6 bg-slate-50 flex justify-end gap-3">
              <button onClick={() => setShowModal(false)} className="px-6 py-2 text-sm font-semibold text-slate-600">Cancel</button>
              <button onClick={handleSave} className="btn-primary px-8">Create MO</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default Manufacturing;
