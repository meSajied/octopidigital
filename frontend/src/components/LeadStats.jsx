import Icon from './Icon';

export default function LeadStats({ counts }) {
  return (
    <section className="stats-grid" aria-label="Lead overview">
      <article className="stat-card"><div className="stat-top"><span>Total leads</span><span className="stat-icon stat-purple"><Icon name="users" /></span></div><strong className="stat-value">{counts.all}</strong><div className="stat-foot"><span className="trend-up"><Icon name="trend" size={14} /> Active pipeline</span><span>across all stages</span></div></article>
      <article className="stat-card"><div className="stat-top"><span>New leads</span><span className="stat-icon stat-blue"><span className="tiny-dot" /></span></div><strong className="stat-value">{counts.new}</strong><div className="stat-foot"><span className="stat-note">Ready for a first touch</span></div></article>
      <article className="stat-card"><div className="stat-top"><span>Contacted</span><span className="stat-icon stat-amber"><Icon name="mail" size={17} /></span></div><strong className="stat-value">{counts.contacted}</strong><div className="stat-foot"><span className="stat-note">Conversations in progress</span></div></article>
      <article className="stat-card"><div className="stat-top"><span>Qualified</span><span className="stat-icon stat-green"><Icon name="trend" size={17} /></span></div><strong className="stat-value">{counts.qualified}</strong><div className="stat-foot"><span className="stat-note">Moving toward a close</span></div></article>
    </section>
  );
}
