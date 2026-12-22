import { useMemo, useState } from 'react';
import LeadModal from './components/LeadModal';
import LeadStats from './components/LeadStats';
import LeadsPanel from './components/LeadsPanel';
import PageHeader, { Topbar } from './components/PageHeader';
import Sidebar from './components/Sidebar';
import useLeads from './hooks/useLeads';
import { filterLeads } from './utils/leadUtils';
import './App.css';

export default function App() {
  const { leads, loading, counts, saveLead, updateLeadStatus, deleteLead } = useLeads();
  const [query, setQuery] = useState('');
  const [activeStatus, setActiveStatus] = useState('All leads');
  const [modalLead, setModalLead] = useState(null);
  const [isCreating, setIsCreating] = useState(false);

  const visibleLeads = useMemo(
    () => filterLeads(leads, query, activeStatus),
    [leads, query, activeStatus],
  );

  function openCreate() {
    setModalLead(null);
    setIsCreating(true);
  }

  function closeModal() {
    setModalLead(null);
    setIsCreating(false);
  }

  function handleSave(form) {
    saveLead(form, modalLead?.id);
    closeModal();
  }

  return (
    <div className="app-shell">
      <Sidebar leadCount={counts.all} />
      <main className="main-content" id="dashboard">
        <Topbar />
        <div className="page-content">
          <PageHeader onCreate={openCreate} />
          <LeadStats counts={counts} />
          <LeadsPanel
            leads={visibleLeads}
            loading={loading}
            counts={counts}
            activeStatus={activeStatus}
            onStatusFilter={setActiveStatus}
            query={query}
            onQueryChange={setQuery}
            onEdit={setModalLead}
            onDelete={deleteLead}
            onStatusChange={updateLeadStatus}
            onCreate={openCreate}
          />
          <footer className="page-footer">Made for meaningful connections <span>✦</span></footer>
        </div>
      </main>
      {(isCreating || modalLead) && <LeadModal key={modalLead?.id ?? 'new'} lead={modalLead} onClose={closeModal} onSave={handleSave} />}
    </div>
  );
}
