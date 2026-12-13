import { A } from '@/core/assets';
import { S } from '@/core/db/store';

export const U = (id) => S.users.find((u) => u.id == id) || { name: '?', id },
  me = () => (S.me ? U(S.me) : null),
  it = (id) => S.items.find((i) => i.id == id),
  ln = (id) => S.loans.find((l) => l.id == id),
  code = (i) => '#DEL-1532' + String(i.id).padStart(3, '0') + '-99EX',
  retCode = (l) => '#DS-' + String(l.id).padStart(4, '0') + '-RET';
export const src = (i) => i.photo || (i.img && A[i.img]),
  first = (n) => n.split(' ')[0];
