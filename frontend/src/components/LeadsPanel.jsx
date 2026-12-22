import { LEAD_STATUSES } from '../constants/leads';
import { getInitials } from '../utils/leadUtils';
import Icon from './Icon';

function LeadRow({ lead, onEdit, onDelete, onStatusChange, busy }) {
  const avatarColor = (lead.name?.charCodeAt(0) ?? 0) % 5;

  return (
    <tr>
      <td><div className="lead-person"><span className={`person-avatar avatar-${avatarColor}`}>{getInitials(lead.name)}</span><span className="person-copy"><strong>{lead.name}</strong><span>{lead.email}</span></span></div></td>
      <td><span className="company-name">{lead.company || '—'}</span></td>
      <td><a className="phone-link" href={`tel:${lead.phone}`}>{lead.phone || '—'}</a></td>
      <td>
        <label className={`status-badge status-${lead.status.toLowerCase()}`}>
          <span className="badge-dot" />
          <select aria-label={`Status for ${lead.name}`} disabled={busy} value={lead.status} onChange={(event) => onStatusChange(lead.id, event.target.value)}>
            {LEAD_STATUSES.map((status) => <option key={status}>{status}</option>)}
          </select>
          <Icon name="chevron" size={13} />
        </label>
      </td>
      <td><span className="message-cell" title={lead.message}>{lead.message || '—'}</span>
        {lead.aiCategory && <details><summary>AI: {lead.aiCategory}</summary><p>{lead.aiSummary}</p><p>Next: {lead.aiNextAction}</p></details>}</td>
      <td><div className="row-actions"><button className="icon-button row-action" disabled={busy} aria-label={`Edit ${lead.name}`} onClick={() => onEdit(lead)}><Icon name="edit" size={16} /></button><button className="icon-button row-action delete-action" disabled={busy} aria-label={`Delete ${lead.name}`} onClick={() => onDelete(lead.id)}><Icon name="trash" size={16} /></button></div></td>
    </tr>
  );
}

function LeadTable({ leads, loading, onEdit, onDelete, onStatusChange, onCreate, busy }) {
  let content;
  if (loading) {
    content = <tr><td className="table-message" colSpan="6">Loading your leads...</td></tr>;
  } else if (leads.length === 0) {
    content = (
      <tr><td className="table-message" colSpan="6">
        <div className="empty-state"><span className="empty-icon"><Icon name="search" size={20} /></span><strong>No leads found</strong><span>Try adjusting your search or add a new lead.</span><button className="text-button" onClick={onCreate}>Create a lead</button></div>
      </td></tr>
    );
  } else {
    content = leads.map((lead) => <LeadRow key={lead.id} busy={busy} lead={lead} onEdit={onEdit} onDelete={onDelete} onStatusChange={onStatusChange} />);
  }

  return (
    <div className="table-scroll"><table className="leads-table">
      <thead><tr><th>LEAD</th><th>COMPANY</th><th>PHONE</th><th>STATUS</th><th>MESSAGE</th><th><span className="sr-only">Actions</span></th></tr></thead>
      <tbody>{content}</tbody>
    </table></div>
  );
}

export default function LeadsPanel({
  leads,
  loading,
  busy,
  counts,
  activeStatus,
  onStatusFilter,
  query,
  onQueryChange,
  onEdit,
  onDelete,
  onStatusChange,
  onCreate,
}) {
  return (
    <section className="leads-panel">
      <div className="panel-heading"><div><h2>All leads <span className="heading-count">{counts.all}</span></h2><p>A complete view of your customer pipeline.</p></div><button className="button button-outline" onClick={onCreate}><Icon name="plus" size={16} /> New lead</button></div>
      <div className="table-toolbar">
        <div className="status-tabs" role="tablist" aria-label="Filter by lead status">
          {['All leads', ...LEAD_STATUSES].map((status) => <button key={status} role="tab" aria-selected={activeStatus === status} className={`status-tab ${activeStatus === status ? 'status-tab-active' : ''}`} onClick={() => onStatusFilter(status)}>{status}{status === 'All leads' && <span>{counts.all}</span>}</button>)}
        </div>
        <label className="search-box"><Icon name="search" size={17} /><input aria-label="Search leads" placeholder="Search leads by email" value={query} onChange={(event) => onQueryChange(event.target.value)} /><kbd>⌘ K</kbd></label>
      </div>
      <LeadTable busy={busy} leads={leads} loading={loading} onEdit={onEdit} onDelete={onDelete} onStatusChange={onStatusChange} onCreate={onCreate} />
      <footer className="table-footer"><span>Showing <strong>{leads.length ? 1 : 0}–{leads.length}</strong> of <strong>{leads.length}</strong> leads</span><span className="footer-hint"><span className="footer-live-dot" /> Updated just now</span></footer>
    </section>
  );
}
