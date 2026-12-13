import { it, ln } from '@/core/db/selectors';
import { S, save } from '@/core/db/store';
import { draw } from '@/core/router/nav';
import { nb } from '@/core/services/notify';
import { closeSh, sheet, toast } from '@/core/ui/overlay';

/* Rating hanya dari peminjam/penerima yang transaksinya sudah selesai (QR terpindai). */
export const canRate = (l) => l.st == 'Selesai' && l.borrower == S.me && !l.rated;

export const rateBtn = (l) =>
  l.st != 'Selesai' || l.borrower != S.me
    ? ''
    : l.rated
      ? `<span class="pill pgy">Rating kamu: ${'★'.repeat(l.rated)}</span>`
      : `<button class="btn bb bs" onclick="event.stopPropagation();rateSheet(${l.id})">⭐ Beri rating</button>`;

export function rateBox(l) {
  if (l.st != 'Selesai' || l.borrower != S.me) return '';
  return l.rated
    ? `<div class="sm" style="margin-top:14px">Terima kasih! Rating kamu: ${'★'.repeat(l.rated)}</div>`
    : `<div style="margin-top:16px"><b>Beri rating untuk barang ini</b><div style="font-size:34px;margin-top:6px">${[1, 2, 3, 4, 5].map((n) => `<span style="cursor:pointer;color:#f5b400" onclick="rateLoan(${l.id},${n})">☆</span>`).join('')}</div></div>`;
}

export function rateSheet(id) {
  const l = ln(id);
  if (!l || !canRate(l)) return toast('Rating tidak tersedia untuk transaksi ini.');
  sheet(
    `<h3>Beri rating untuk ${it(l.itemId).name}</h3><div class="sm">Rating dihitung dari peminjam yang sudah menyelesaikan transaksi.</div><div style="font-size:44px;margin:14px 0;text-align:center">${[1, 2, 3, 4, 5].map((n) => `<span style="cursor:pointer;color:#f5b400" onclick="rateLoan(${id},${n})">☆</span>`).join('')}</div>`,
  );
}

export function rateLoan(id, stars) {
  const l = ln(id);
  if (!l || !canRate(l)) return toast('Rating tidak tersedia untuk transaksi ini.');
  l.rated = stars;
  S.ratings.push({ itemId: l.itemId, loanId: l.id, by: S.me, stars, ts: Date.now() });
  nb(l.owner, 'Rating baru', `${it(l.itemId).name} mendapat rating ${'★'.repeat(stars)}.`, '⭐');
  save();
  closeSh();
  toast('Terima kasih atas ratingmu!');
  draw();
}
