import { U, first, it } from '@/core/db/selectors';
import { S } from '@/core/db/store';
import { dd } from '@/core/services/loan-time';
import { nb } from '@/core/services/notify';
import { today } from '@/core/utils';

export function reminders() {
  if (!S.me) return;
  S.loans.forEach((l) => {
    if (l.st != 'Sedang dipinjam' || !l.end) return;
    const d = dd(l.end, today()),
      i = it(l.itemId);
    if (!i) return;
    if (d == 1 && !l.r1) {
      l.r1 = 1;
      nb(l.borrower, 'Pengingat pengembalian', i.name + ' harus dikembalikan besok.', '📅');
    }
    if (d == 0 && !l.r0) {
      l.r0 = 1;
      nb(l.borrower, 'Batas kembali hari ini', i.name + ' harus dikembalikan hari ini.', '📅');
      nb(
        l.owner,
        'Batas kembali hari ini',
        i.name + ' dijadwalkan kembali hari ini dari ' + first(U(l.borrower).name) + '.',
        '📅',
      );
    }
    if (d < 0 && !l.rl) {
      l.rl = 1;
      nb(
        l.borrower,
        'Peminjaman terlambat',
        i.name + ' sudah melewati batas kembali. Segera kembalikan.',
        '⚠️',
      );
      nb(
        l.owner,
        'Peminjaman terlambat',
        first(U(l.borrower).name) + ' belum mengembalikan ' + i.name + '.',
        '⚠️',
      );
    }
  });
}
