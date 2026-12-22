import Icon from './Icon';

export function Topbar() {
  return (
    <header className="topbar">
      <div className="breadcrumb">Workspace <span>/</span> <strong>Leads</strong></div>
      <div className="topbar-right"><span className="online-dot" /> Changes reset on refresh</div>
    </header>
  );
}

export default function PageHeader({ onCreate }) {
  return (
    <section className="welcome-row">
      <div><div className="eyebrow">YOUR PIPELINE</div><h1>Lead management</h1><p className="page-subtitle">Keep every conversation moving forward.</p></div>
      <button className="button button-primary add-lead-button" onClick={onCreate}><Icon name="plus" size={17} /> Add lead</button>
    </section>
  );
}
