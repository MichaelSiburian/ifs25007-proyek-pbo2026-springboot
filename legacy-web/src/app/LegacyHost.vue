<script setup>
/**
 * Host render untuk tampilan berbasis template-HTML (R.<rute>).
 * Satu-satunya komponen Vue yang merender isi halaman; fitur dimigrasi ke SFC native
 * secara bertahap dengan mengganti `component` pada rute fitur tersebut.
 */
import { onMounted, ref, watch } from 'vue';
import { useRoute } from 'vue-router';
import { R, PUB, cur, hooks, bindRenderer, guard, go } from '@/core/router/nav';
import { shell } from '@/app/shell';

const host = ref(null);
const route = useRoute();

function render() {
  const redirect = guard(cur.r);
  if (redirect && redirect !== cur.r) return go(redirect, {}, 1);
  const view = R[cur.r];
  if (!view) return go('landing', {}, 1);
  const html = view(cur.p || {});
  host.value.innerHTML = PUB.includes(cur.r) ? html : shell(html);
  window.scrollTo(0, 0);
  (R[cur.r + '_'] || (() => 0))(cur.p || {});
  hooks.afterRender.forEach((fn) => fn());
  requestAnimationFrame(() => hooks.afterFrame.forEach((fn) => fn()));
}

bindRenderer(render);
watch(() => route.fullPath, render, { flush: 'post' });
onMounted(render);
</script>

<template>
  <div id="app" ref="host"></div>
</template>
