// Registri gambar bersama (logo, foto barang, avatar). Kunci = nama file tanpa ekstensi.
const files = import.meta.glob('./img/*.{png,jpg,jpeg,svg}', {
  eager: true,
  query: '?url',
  import: 'default',
});

export const A = Object.fromEntries(
  Object.entries(files).map(([path, url]) => [path.match(/\/([^/]+)\.\w+$/)[1], url]),
);
