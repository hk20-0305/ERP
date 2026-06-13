import React, { useState, useEffect } from 'react';
import DataTable from '../components/DataTable';
import { Package, Plus, Search, Filter, X, Loader2 } from 'lucide-react';
import { getProducts, createProduct, deleteProduct } from '../services/api';
import { useToast } from '../context/ToastContext';

const Products = () => {
  const toast = useToast();
  const [showModal, setShowModal] = useState(false);
  const [products, setProducts] = useState([]);
  const [loading, setLoading] = useState(false);
  const [search, setSearch] = useState('');
  const [form, setForm] = useState({
    name: '', description: '', salesPrice: '', costPrice: '',
    procurementStrategy: 'MTS', procurementType: 'PURCHASE'
  });

  const load = () => {
    setLoading(true);
    getProducts()
      .then(r => {
        // Handle pagination response (Page object has 'content')
        setProducts(r.data.content || r.data);
      })
      .catch(() => toast.error('Failed to load products.'))
      .finally(() => setLoading(false));
  };

  useEffect(() => { load(); }, []);

  const handleSave = async () => {
    if (!form.name) return toast.error('Product name is required');
    
    try {
      await createProduct({
        ...form,
        salesPrice: parseFloat(form.salesPrice) || 0,
        costPrice: parseFloat(form.costPrice) || 0,
        onHandQuantity: 0,
        reservedQuantity: 0,
      });
      setShowModal(false);
      setForm({ name: '', description: '', salesPrice: '', costPrice: '', procurementStrategy: 'MTS', procurementType: 'PURCHASE' });
      toast.success('Product created successfully');
      load();
    } catch (err) {
      toast.error('Failed to create product');
    }
  };

  const handleDelete = async (row) => {
    if (window.confirm(`Delete ${row.name}?`)) {
      try {
        await deleteProduct(row.id);
        toast.success('Product deleted');
        load();
      } catch (err) {
        toast.error('Failed to delete product. It might be referenced in orders.');
      }
    }
  };

  const filtered = products.filter(p =>
    p.name.toLowerCase().includes(search.toLowerCase())
  );

  const columns = [
    { header: 'Product Name', accessor: 'name', render: (row) => (
      <div className="flex items-center gap-3">
        <div className="w-8 h-8 bg-slate-100 rounded-lg flex items-center justify-center text-slate-500"><Package size={16} /></div>
        <span className="font-semibold text-slate-900">{row.name}</span>
      </div>
    )},
    { header: 'Strategy', accessor: 'procurementStrategy', render: (row) => (
      <span className={`px-2 py-1 rounded-md text-xs font-bold ${row.procurementStrategy === 'MTO' ? 'bg-orange-100 text-orange-600' : 'bg-blue-100 text-blue-600'}`}>
        {row.procurementStrategy}
      </span>
    )},
    { header: 'On Hand', accessor: 'onHandQuantity', render: (row) => (
      <span className={`font-medium ${row.onHandQuantity < 10 ? 'text-red-500' : 'text-slate-600'}`}>{row.onHandQuantity}</span>
    )},
    { header: 'Reserved', accessor: 'reservedQuantity' },
    { header: 'Free To Use', render: (row) => (
      <span className="font-bold text-slate-900">{row.freeToUseQuantity != null ? row.freeToUseQuantity : row.onHandQuantity - row.reservedQuantity}</span>
    )},
    { header: 'Price', render: (row) => `₹${row.salesPrice || 0}` },
  ];

  return (
    <div className="space-y-8 animate-fade-in">
      <div className="flex justify-between items-end">
        <div>
          <h1 className="text-3xl font-bold text-slate-900">Products</h1>
          <p className="text-slate-500">Manage your items, stock strategies and BoMs.</p>
        </div>
        <button onClick={() => setShowModal(true)} className="btn-primary"><Plus size={20} />Add New Product</button>
      </div>

      <div className="flex gap-4">
        <div className="relative flex-1">
          <span className="absolute inset-y-0 left-0 pl-3 flex items-center text-slate-400"><Search size={18} /></span>
          <input type="text" placeholder="Search products..." value={search} onChange={e => setSearch(e.target.value)}
            className="block w-full pl-10 pr-3 py-2 border border-slate-200 rounded-xl focus:ring-2 focus:ring-primary-500/20 focus:border-primary-500 transition-all text-sm" />
        </div>
      </div>

      <DataTable columns={columns} data={filtered} onAction={(row) => handleDelete(row)} actionLabel="Delete" />

      {showModal && (
        <div className="fixed inset-0 bg-slate-900/40 backdrop-blur-sm z-50 flex items-center justify-center p-4">
          <div className="bg-white rounded-3xl shadow-2xl w-full max-w-lg overflow-hidden animate-slide-up">
            <div className="p-8">
              <div className="flex justify-between items-center mb-6">
                <h2 className="text-2xl font-bold text-slate-900">New Product</h2>
                <button onClick={() => setShowModal(false)} className="text-slate-400 hover:text-slate-600"><X size={20} /></button>
              </div>
              <div className="space-y-4">
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Product Name</label>
                  <input type="text" value={form.name} onChange={e => setForm({...form, name: e.target.value})}
                    className="w-full px-4 py-2 border border-slate-200 rounded-xl focus:ring-2 focus:ring-primary-500/20 focus:border-primary-500 outline-none" placeholder="e.g. Modern Table" />
                </div>
                <div>
                  <label className="block text-sm font-medium text-slate-700 mb-1">Description</label>
                  <input type="text" value={form.description} onChange={e => setForm({...form, description: e.target.value})}
                    className="w-full px-4 py-2 border border-slate-200 rounded-xl outline-none" placeholder="Short description" />
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm font-medium text-slate-700 mb-1">Sales Price (₹)</label>
                    <input type="number" value={form.salesPrice} onChange={e => setForm({...form, salesPrice: e.target.value})}
                      className="w-full px-4 py-2 border border-slate-200 rounded-xl outline-none" placeholder="0" />
                  </div>
                  <div>
                    <label className="block text-sm font-medium text-slate-700 mb-1">Cost Price (₹)</label>
                    <input type="number" value={form.costPrice} onChange={e => setForm({...form, costPrice: e.target.value})}
                      className="w-full px-4 py-2 border border-slate-200 rounded-xl outline-none" placeholder="0" />
                  </div>
                </div>
                <div className="grid grid-cols-2 gap-4">
                  <div>
                    <label className="block text-sm font-medium text-slate-700 mb-1">Strategy</label>
                    <select value={form.procurementStrategy} onChange={e => setForm({...form, procurementStrategy: e.target.value})}
                      className="w-full px-4 py-2 border border-slate-200 rounded-xl outline-none bg-white">
                      <option value="MTS">Make to Stock</option>
                      <option value="MTO">Make to Order</option>
                    </select>
                  </div>
                  <div>
                    <label className="block text-sm font-medium text-slate-700 mb-1">Type</label>
                    <select value={form.procurementType} onChange={e => setForm({...form, procurementType: e.target.value})}
                      className="w-full px-4 py-2 border border-slate-200 rounded-xl outline-none bg-white">
                      <option value="PURCHASE">Purchase</option>
                      <option value="MANUFACTURING">Manufacturing</option>
                    </select>
                  </div>
                </div>
              </div>
            </div>
            <div className="p-6 bg-slate-50 flex justify-end gap-3">
              <button onClick={() => setShowModal(false)} className="px-6 py-2 text-sm font-semibold text-slate-600">Cancel</button>
              <button onClick={handleSave} className="btn-primary px-8">Save Product</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};

export default Products;
