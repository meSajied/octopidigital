import { useEffect, useMemo, useState } from 'react';

export default function useLeads() {
  const [leads, setLeads] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;

    async function loadLeads() {
      try {
        const response = await fetch('/data/example.json');
        if (!response.ok) throw new Error('Could not load sample leads');
        const data = await response.json();
        if (active) setLeads(data.leads ?? []);
      } catch (error) {
        console.error('Unable to load leads:', error);
        if (active) setLeads([]);
      } finally {
        if (active) setLoading(false);
      }
    }

    loadLeads();
    return () => { active = false; };
  }, []);

  const counts = useMemo(() => ({
    all: leads.length,
    new: leads.filter((lead) => lead.status === 'New').length,
    contacted: leads.filter((lead) => lead.status === 'Contacted').length,
    qualified: leads.filter((lead) => lead.status === 'Qualified').length,
  }), [leads]);

  function saveLead(form, existingId = null) {
    if (existingId) {
      setLeads((current) => current.map((lead) => (
        lead.id === existingId ? { ...form, id: existingId } : lead
      )));
      return;
    }

    setLeads((current) => {
      const nextId = current.reduce((highest, lead) => (
        Math.max(highest, Number(lead.id?.replace(/\D/g, '')) || 1000)
      ), 1000) + 1;
      return [{ ...form, id: `L-${nextId}` }, ...current];
    });
  }

  function updateLeadStatus(id, status) {
    setLeads((current) => current.map((lead) => (
      lead.id === id ? { ...lead, status } : lead
    )));
  }

  function deleteLead(id) {
    if (window.confirm('Delete this lead? This action cannot be undone.')) {
      setLeads((current) => current.filter((lead) => lead.id !== id));
    }
  }

  return { leads, loading, counts, saveLead, updateLeadStatus, deleteLead };
}
