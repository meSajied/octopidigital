import Icon from './Icon';

export default function Sidebar({ leadCount }) {
  return (
    <aside className="sidebar">
      <a className="brand" href="#dashboard" aria-label="Orbit home">
        <span className="brand-mark"><Icon name="spark" size={20} /></span>
        <span>orbit<span className="brand-dot">.</span></span>
      </a>
      <div className="workspace-label">WORKSPACE</div>
      <nav className="side-nav" aria-label="Main navigation">
        <a className="nav-item nav-item-active" href="#dashboard"><span className="nav-icon"><Icon name="users" /></span>Leads<span className="nav-count">{leadCount}</span></a>
      </nav>
      <div className="sidebar-bottom">
        <div className="help-card"><span className="help-spark"><Icon name="spark" size={16} /></span><strong>Need a hand?</strong><p>Make the most of your pipeline.</p><a href="mailto:support@example.com">Visit help center <span>↗</span></a></div>
        <button className="profile-button" type="button"><span className="profile-avatar">JD</span><span className="profile-copy"><strong>Jordan Davis</strong><small>Workspace admin</small></span><Icon name="chevron" size={16} /></button>
      </div>
    </aside>
  );
}
