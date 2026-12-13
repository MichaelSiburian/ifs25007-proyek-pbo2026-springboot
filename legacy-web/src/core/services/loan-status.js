/* ---------- STATUS / ACTIVITY ---------- */
export const LC = {
    'Menunggu persetujuan': 'py',
    Disetujui: 'pb',
    'Sedang dipinjam': 'pg',
    Selesai: 'pgy',
    Ditolak: 'pr',
    Dibatalkan: 'pr',
  },
  pillL = (s) => `<span class="pill ${LC[s]}">${s}</span>`;
