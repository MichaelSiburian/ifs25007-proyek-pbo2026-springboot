import { S, save } from '@/core/db/store';
import { hm, today } from '@/core/utils';

export const nb = (to, t, x, ic, a) => {
  S.notifs.unshift({ id: S.seq++, to, t, x, w: today(), h: hm(), un: 1, ic, a: a || 'act' });
  save();
};
