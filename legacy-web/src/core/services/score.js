import { U } from '@/core/db/selectors';
import { S } from '@/core/db/store';
import { dAgo } from '@/core/utils';

export const score = (uid) => {
  const u = U(uid),
    L = S.log.filter((e) => e.owner == uid),
    b = u.base || { m: { pts: 0, k: 0, p: 0 }, s: { pts: 0, k: 0, p: 0 } },
    kn = u.known || [],
    f = (a, x) => ({
      pts: x.pts + a.reduce((s, e) => s + e.p, 0),
      k: x.k + a.length,
      p: x.p + new Set(a.map((e) => e.to).filter((n) => !kn.includes(n))).size,
    });
  return {
    m: f(
      L.filter((e) => dAgo(e.iso) <= 30),
      b.m,
    ),
    s: f(L, b.s),
    L,
  };
};
