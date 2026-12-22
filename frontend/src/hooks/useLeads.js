import { useEffect, useMemo, useState } from 'react';
const API = `${import.meta.env.VITE_API_BASE_URL}/api/leads`;
const normalize = l => ({ ...l, status: l.status[0] + l.status.slice(1).toLowerCase() });
async function request(path = '', options = {}) {
  const r = await fetch(API + path, { ...options, headers: { Accept: 'application/json', ...(options.body ? { 'Content-Type': 'application/json' } : {}) } });
  if (!r.ok) {
    let msg = '';
    try { const e = await r.json(); msg = e.fieldErrors ? Object.values(e.fieldErrors).join('; ') : e.message; } catch { /* non JSON */ }
    throw new Error(msg || `HTTP ${r.status}`);
  }
  return r.status === 204 ? null : r.json();
}
export default function useLeads() {
  const [leads,setLeads] = useState([]);
  const [loading,setLoading] = useState(true);
  const [notice,setNotice] = useState(null);
  const [busy,setBusy] = useState(false);
  const [loadError,setLoadError] = useState(false);
  useEffect(() => {
    let active = true;
    request().then(data => { if(active) setLeads(data.map(normalize)); })
      .catch(() => { if(active) { setLoadError(true); setNotice({error:true,text:'Could not load leads. Check the backend and refresh.'}); } })
      .finally(() => { if(active) setLoading(false); });
    return () => { active = false; };
  }, []);
  const counts = useMemo(() => ({ all:leads.length, new:leads.filter(l=>l.status==='New').length,
    contacted:leads.filter(l=>l.status==='Contacted').length, qualified:leads.filter(l=>l.status==='Qualified').length }),[leads]);
  async function mutate(fn,success,failure) {
    setBusy(true);
    try { await fn(); setNotice({text:success}); return true; }
    catch(e) { setNotice({error:true,text:`${failure}: ${e.message}`}); return false; }
    finally { setBusy(false); }
  }
  async function saveLead(form,id=null) {
    return mutate(async () => {
      const body = { name:form.name.trim(), email:form.email.trim(), phone:form.phone?.trim() || null,
        company:form.company?.trim() || null, message:form.message?.trim() || null, status:form.status.toUpperCase() };
      const lead = normalize(await request(id == null ? '' : `/${id}`, {method:id == null ? 'POST':'PUT',body:JSON.stringify(body)}));
      setLeads(old => id == null ? [lead,...old] : old.map(l=>l.id===id?lead:l));
    },id == null ? 'Lead created successfully.':'Lead updated successfully.',id == null ? 'Could not create lead':'Could not update lead');
  }
  async function updateLeadStatus(id,status) {
    return mutate(async () => {
      const lead = normalize(await request(`/${id}/status`,{method:'PATCH',body:JSON.stringify({status:status.toUpperCase()})}));
      setLeads(old=>old.map(l=>l.id===id?lead:l));
    },'Lead status updated successfully.','Could not update lead status');
  }
  async function deleteLead(id) {
    if(!window.confirm('Delete this lead? This action cannot be undone.')) return false;
    return mutate(async () => { await request(`/${id}`,{method:'DELETE'}); setLeads(old=>old.filter(l=>l.id!==id)); },
      'Lead deleted successfully.','Could not delete lead');
  }
  return {leads,loading,counts,saveLead,updateLeadStatus,deleteLead,notice,setNotice,busy,loadError};
}
