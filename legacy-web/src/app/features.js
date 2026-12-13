/**
 * Daftar fitur aplikasi. Untuk menambah fitur baru: buat folder di src/features/<nama>/
 * dengan index.js yang mengekspor `routes`, lalu daftarkan di sini.
 * Menghapus satu baris = fitur tersebut lepas dari aplikasi.
 */
import * as landing from '@/features/landing';
import * as auth from '@/features/auth';
import * as catalog from '@/features/catalog';
import * as loans from '@/features/loans';
import * as chat from '@/features/chat';
import * as aiSearch from '@/features/ai-search';
import * as reports from '@/features/reports';
import * as impact from '@/features/impact';
import * as notifications from '@/features/notifications';
import * as profile from '@/features/profile';
import * as admin from '@/features/admin';
import '@/features/game'; // mini-game dipasang di halaman landing

export const featureRoutes = [
  landing,
  auth,
  catalog,
  loans,
  chat,
  aiSearch,
  reports,
  impact,
  notifications,
  profile,
  admin,
].flatMap((f) => f.routes);
