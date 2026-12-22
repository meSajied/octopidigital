export function getInitials(name = '') {
  return name
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0])
    .join('')
    .toUpperCase();
}

export function filterLeads(leads, query, status) {
  const normalizedQuery = query.trim().toLowerCase();

  return leads.filter((lead) => {
    const matchesStatus = status === 'All leads' || lead.status === status;
    const matchesQuery = !normalizedQuery || [lead.name, lead.email, lead.company, lead.phone]
      .some((value) => value?.toLowerCase().includes(normalizedQuery));
    return matchesStatus && matchesQuery;
  });
}
