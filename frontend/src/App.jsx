import { useMemo, useState } from 'react';
import LeadModal from './components/LeadModal';
import LeadStats from './components/LeadStats';
import LeadsPanel from './components/LeadsPanel';
import PageHeader, { Topbar } from './components/PageHeader';
import useLeads from './hooks/useLeads';
import { filterLeads } from './utils/leadUtils';
import './App.css';

export default function App() {
  const { leads, loading, counts, saveLead, updateLeadStatus, deleteLead, notice, setNotice, busy, loadError } = useLeads();
  const [query, setQuery] = useState('');
  const [activeStatus, setActiveStatus] = useState('All leads');
  const [modalLead, setModalLead] = useState(null);
  const [isCreating, setIsCreating] = useState(false);

  const visibleLeads = useMemo(
    () => filterLeads(leads, query, activeStatus),
    [leads, query, activeStatus],
  );

  function openCreate() {
    if (busy || loadError) return;
    setNotice(null);
    setModalLead(null);
    setIsCreating(true);
  }

  function closeModal() {
    setModalLead(null);
    setIsCreating(false);
  }

  async function handleSave(form) {
    if (await saveLead(form, modalLead?.id)) closeModal();
  }

  return (
    <div className="app-shell">
      <main className="main-content" id="dashboard">
        <Topbar />
        <div className="page-content">
          <PageHeader onCreate={openCreate} />
          {notice && <div role={notice.error ? 'alert' : 'status'} style={{padding:12, margin:'12px 0', border:'1px solid currentColor', color:notice.error?'#b42318':'#16794a', borderRadius:8}}>
            {notice.text} <button onClick={() => setNotice(null)} aria-label="Dismiss message">×</button>
          </div>}
          <LeadStats counts={counts} />
          <LeadsPanel
            leads={visibleLeads}
            loading={loading} busy={busy || loadError}
            counts={counts}
            activeStatus={activeStatus}
            onStatusFilter={setActiveStatus}
            query={query}
            onQueryChange={setQuery}
            onEdit={(lead) => { setNotice(null); setModalLead(lead); }}
            onDelete={deleteLead}
            onStatusChange={updateLeadStatus}
            onCreate={openCreate}
          />
          <footer className="page-footer">Made for meaningful connections <span>✦</span></footer>
        </div>
      </main>
      {(isCreating || modalLead) && <LeadModal key={modalLead?.id ?? 'new'} lead={modalLead} onClose={closeModal} onSave={handleSave} busy={busy} notice={notice} />}
    </div>
  );
}
