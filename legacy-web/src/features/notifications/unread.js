import { S } from '@/core/db/store';

export const unread = () => S.notifs.filter((n) => n.to == S.me && n.un).length;
