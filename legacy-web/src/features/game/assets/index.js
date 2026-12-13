// Potret karakter Taman Berbagi. Kunci = id karakter.
const files = import.meta.glob('./*.jpg', { eager: true, query: '?url', import: 'default' });

export const PORT = Object.fromEntries(
  Object.entries(files).map(([path, url]) => [path.match(/\/([^/]+)\.\w+$/)[1], url]),
);
