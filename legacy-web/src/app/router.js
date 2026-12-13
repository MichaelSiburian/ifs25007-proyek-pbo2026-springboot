import { createRouter, createWebHashHistory } from 'vue-router';
import { cur, guard, registerRoutes, bindRouter } from '@/core/router/nav';
import { featureRoutes } from '@/app/features';
import LegacyHost from '@/app/LegacyHost.vue';

registerRoutes(featureRoutes);

export const router = createRouter({
  history: createWebHashHistory(import.meta.env.BASE_URL),
  routes: [
    ...featureRoutes.map((r) => ({ ...r, component: LegacyHost })),
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
});

router.beforeEach((to) => {
  const g = guard(to.name);
  return g && g !== to.name ? { name: g, replace: true, state: { p: {} } } : true;
});

router.afterEach((to, from, failure) => {
  if (failure) return; // navigasi ke rute yang sama: cur sudah diisi oleh go()
  cur.r = to.name;
  cur.p = (window.history.state && window.history.state.p) || {};
});

bindRouter(router);
