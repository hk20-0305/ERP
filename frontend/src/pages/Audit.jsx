import React, { useState, useEffect } from 'react';
import DataTable from '../components/DataTable';
import { History, User, Activity, Loader2 } from 'lucide-react';
import { getAuditLogs } from '../services/api';
import { useToast } from '../context/ToastContext';

const Audit = () => {
  const toast = useToast();
  const [logs, setLogs] = useState([]);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    setLoading(true);
    getAuditLogs()
      .then(res => setLogs(res.data))
      .catch(() => toast.error('Failed to load audit logs'))
      .finally(() => setLoading(false));
  }, []);

  const columns = [
    { header: 'Timestamp', accessor: 'timestamp', render: (row) => row.timestamp?.replace('T', ' ').substring(0, 19) },
    { header: 'User', accessor: 'username', render: (row) => (
      <div className="flex items-center gap-2">
        <div className="w-6 h-6 bg-slate-100 rounded-full flex items-center justify-center text-slate-500">
          <User size={12} />
        </div>
        <span className="font-medium text-slate-700">{row.username}</span>
      </div>
    )},
    { header: 'Module', accessor: 'module', render: (row) => (
      <span className="text-xs font-bold uppercase tracking-wider text-slate-400">{row.module}</span>
    )},
    { header: 'Action', accessor: 'action', render: (row) => (
      <div className="flex items-center gap-2">
        <Activity size={14} className="text-primary-500" />
        <span className="text-slate-800">{row.action}</span>
      </div>
    )},
  ];

  return (
    <div className="space-y-8 animate-fade-in">
      <div>
        <h1 className="text-3xl font-bold text-slate-900">Audit Logs</h1>
        <p className="text-slate-500">Maintain full traceability of every system action.</p>
      </div>

      {loading ? (
        <div className="flex justify-center p-12"><Loader2 className="animate-spin text-primary-500" size={40} /></div>
      ) : (
        <DataTable 
          columns={columns} 
          data={logs} 
          onAction={(row) => console.log('Log details', row)}
        />
      )}
    </div>
  );
};

export default Audit;

