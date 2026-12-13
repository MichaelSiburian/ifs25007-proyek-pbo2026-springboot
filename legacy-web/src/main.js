import { createApp } from 'vue';
import '@/core/styles/base.css';
import '@/core/styles/experience.css';
import '@/features/landing/landing.css';
import '@/features/auth/auth.css';
import '@/features/chat/chat.css';
import '@/features/game/game.css';
import '@/core/styles/responsive.css';
import '@/core/fx';
import App from '@/app/App.vue';
import { router } from '@/app/router';
import '@/app/boot';

const app = createApp(App).use(router);
router.isReady().then(() => app.mount('#root'));
