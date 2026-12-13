import { S } from '@/core/db/store';

/* --- barang baru --- */
export const newFor = () =>
  S.me ? S.items.filter((i) => !i.hidden && i.ts && i.ow != S.me && i.ts > ((S.hs || {})[S.me] || 0)) : [];
