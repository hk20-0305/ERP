import React, { useState, useEffect } from 'react';
import DataTable from '../components/DataTable';
import { Truck, Plus, CheckCircle, PackageSearch, Clock, X, Loader2 } from 'lucide-react';
import { getPurchaseOrders, createPurchaseOrder, confirmPurchaseOrder, receivePurchaseOrder, getProducts } from '../services/api';
import { useToast } from '../context/ToastContext';

const Purchases = () => {
  const toast = useToast();
  const [showModal, setShowModal] = useState(false);
  const [orders, setOrders] = useState([]);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [vendor, setVendor] = useState('');
  const [lines, setLines] = useState([{ productId: '', quantity: '' }]);

  const load = () => {
    setLoading(true);
    getPurchaseOrders()
      .then(r => setOrders(r.data.content || r.data))
      .catch(() => toast.error('Failed to load purchase orders'))
      .finally(() => setLoading(false));
    
    getProducts()
      .then(r => setProducts(r.data.content || r.data))
      .catch(() => {});
  };

  useEffect(() => { load(); }, []);

  const handleSave = async () => {
    if (!vendor) return toast.error('Vendor name is required');
    if (lines.some(l => !l.productId || !l.quantity)) return toast.error('Please fill all item lines');

    try {
      await createPurchaseOrder({
        vendorName: vendor,
        lines: lines.filter(l => l.productId && l.quantity).map(l => ({
          product: { id: parseInt(l.productId) },
          quantity: parseInt(l.quantity),
        })),
      });
      setShowModal(false);
      setVendor('');
      setLines([{ productId: '', quantity: '' }]);
      toast.success('Purchase Order created');
      load();
    } catch (err) {
      toast.error('Failed to create purchase order');
    }
  };

  const handleConfirm = async (row) => {
    try {
      await confirmPurchaseOrder(row.id);
      toast.success('PO confirmed');
      load();
    } catch (err) {
      toast.error('Failed to confirm PO');
    }
  };

  const handleReceive = async (row) => {
    try {
      await receivePurchaseOrder(row.id);
      toast.success('Items received and added to stock');
      load();
    } catch (err) {
      toast.error('Failed to receive PO');
    }
  };

  const columns = [
    { header: 'PO #', accessor: 'orderNumber', render: (row) => <span className="font-bold text-slate-900">{row.orderNumber}</span> },
    { header: 'Vendor', accessor: 'vendorName' },
    { header: 'Date', accessor: 'orderDate', render: (row) => row.orderDate ? row.orderDate.substring(0, 10) : '' },
    { header: 'Status', accessor: 'status', render: (row) => {
      const cfg = {
        DRAFT: { icon: <Clock size={14} />, cls: 'bg-slate-100 text-slate-600' },
        CONFIRMED: { icon: <CheckCircle size={14} />, cls: 'bg-blue-100 text-blue-600' },
        RECEIVED: { icon: <Truck size={14} />, cls: 'bg-green-100 text-green-600' },
      };
      const c = cfg[row.status] || cfg.DRAFT;
      return <span className={`flex items-center gap-1.5 w-fit px-2 py-1 rounded-md text-xs font-bold ${c.cls}`}>{c.icon}{row.status}</span>;
    }},
    { header: 'Items', render: (row) => row.lines ? row.lines.length : 0 },
  ];

  return (
    <div className="space-y-8 animate-fade-in">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-3xl font-bold text-slate-900">Purchase Orders</h1>
          <p className="text-slate-500">Replenish your stock and manage vendors.</p>
        </div>
        <button onClick={() => setShowModal(true)} className="btn-primary"><Plus size={20} />Create PO</button>
      </div>

      {loading ? (
        <div className="flex justify-center p-12"><Loader2 className="animate-spin text-primary-500" size={40} /></div>
      ) : (
        <DataTable 
          columns={columns} 
          data={orders} 
          onAction={(row) => {
            if (row.status === 'DRAFT') handleConfirm(row);
            else if (row.status === 'CONFIRMED') handleReceive(row);
          }} 
          actionLabel={(row) => row.status === 'DRAFT' ? 'Confirm' : row.status === 'CONFIRMED' ? 'Receive' : 'View'} 
        />
      )}

      {showModal && (
        <div className="fixed inset-0 bg-slate-900/40 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl shadow-2xl w-full max-w-2xl overflow-hidden animate-slide-up">
            <div className="p-8">
              <div className="flex justify-between items-center mb-6">
                <h2 className="text-2xl font-bold text-slate-900 flex items-center gap-2"><PackageSearch className="text-primary-600" />New Purchase Order</h2>
                <button onClick={() => setShowModal(false)} className="text-slate-400 hover:text-slate-600"><X size={20} /></button>
              </div>
              <div className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Vendor Name</label>
                  <input type="text" value={vendor} onChange={e => setVendor(e.target.value)}
                    className="w-full px-4 py-2 border border-slate-200 rounded-xl outline-none" placeholder="e.g. Wood Supplies Ltd" />
                </div>
                <h3 className="font-bold text-slate-900 text-sm uppercase tracking-wider pt-2">Order Items</h3>
                {lines.map((line, i) => (
                  <div key={i} className="p-4 bg-slate-50 rounded-2xl flex items-center gap-4">
                    <select className="flex-1 bg-transparent outline-none text-sm font-medium" value={line.productId}
                      onChange={e => { const nl = [...lines]; nl[i].productId = e.target.value; setLines(nl); }}>
                      <option value="">Select Product</option>
                      {products.map(p => <option key={p.id} value={p.id}>{p.name}</option>)}
                    </select>
                    <input type="number" className="w-24 bg-transparent outline-none text-sm font-medium border-b border-slate-200"
                      placeholder="Qty" value={line.quantity}
                      onChange={e => { const nl = [...lines]; nl[i].quantity = e.target.value; setLines(nl); }} />
                    {lines.length > 1 && (
                      <button onClick={() => setLines(lines.filter((_, j) => j !== i))} className="text-red-500 text-sm font-bold">Remove</button>
                    )}
                  </div>
                ))}
                <button onClick={() => setLines([...lines, { productId: '', quantity: '' }])} className="text-primary-600 text-sm font-bold flex items-center gap-1">
                  <Plus size={16} />Add Another Item
                </button>
              </div>
            </div>
            <div className="p-6 bg-slate-50 flex justify-end gap-3">
              <button onClick={() => setShowModal(false)} className="px-6 py-2 text-sm font-semibold text-slate-600">Cancel</button>
              <button onClick={handleSave} className="btn-primary px-8">Save PO</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default Purchases;
