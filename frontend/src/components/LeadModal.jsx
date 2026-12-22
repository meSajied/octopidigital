import { useState } from 'react';
import { LEAD_STATUSES } from '../constants/leads';
import Icon from './Icon';

const EMPTY_LEAD = {
  name: '',
  email: '',
  phone: '',
  company: '',
  status: 'New',
  message: '',
};

export default function LeadModal({ lead, onClose, onSave, busy, notice }) {
  const [form, setForm] = useState(lead ?? EMPTY_LEAD);
  const isEditing = Boolean(lead);

  function updateField(event) {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
  }

  function submit(event) {
    event.preventDefault();
    onSave({ ...form, name: form.name.trim(), email: form.email.trim() });
  }

  return (
    <div className="modal-backdrop" onMouseDown={(event) => !busy && event.target === event.currentTarget && onClose()}>
      <section className="lead-modal" role="dialog" aria-modal="true" aria-labelledby="modal-title">
        <div className="modal-heading">
          <div>
            <span className="eyebrow">LEAD DETAILS</span>
            <h2 id="modal-title">{isEditing ? 'Edit lead' : 'Add a new lead'}</h2>
            <p>{isEditing ? 'Make changes to this contact.' : 'Add a contact to your pipeline.'}</p>
          </div>
          <button type="button" disabled={busy} className="icon-button" onClick={onClose} aria-label="Close dialog"><Icon name="close" /></button>
        </div>
        <form onSubmit={submit}>
          {notice?.error && <p role="alert" style={{color:'#b42318'}}>{notice.text}</p>}
          <div className="form-grid">
            <label className="field-label">Full name<input autoFocus required maxLength={120} name="name" value={form.name} onChange={updateField} placeholder="e.g. Jamie Parker" /></label>
            <label className="field-label">Company<input maxLength={180} name="company" value={form.company} onChange={updateField} placeholder="Company name" /></label>
            <label className="field-label">Email address<input required type="email" maxLength={180} name="email" value={form.email} onChange={updateField} placeholder="name@company.com" /></label>
            <label className="field-label">Phone number<input type="tel" maxLength={40} name="phone" value={form.phone} onChange={updateField} placeholder="+1 (555) 000-0000" /></label>
            <label className="field-label">Status<select name="status" value={form.status} onChange={updateField}>{LEAD_STATUSES.map((status) => <option key={status}>{status}</option>)}</select></label>
            <label className="field-label field-full">Message<textarea rows="3" maxLength={4000} name="message" value={form.message} onChange={updateField} placeholder="Add a note about this lead..." /></label>
          </div>
          <div className="modal-actions">
            <button type="button" disabled={busy} className="button button-secondary" onClick={onClose}>Cancel</button>
            <button type="submit" disabled={busy} className="button button-primary">{busy ? 'Saving…' : isEditing ? 'Save changes' : 'Create lead'}</button>
          </div>
        </form>
      </section>
    </div>
  );
}
