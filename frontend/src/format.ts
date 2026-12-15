import dayjs from 'dayjs';
import 'dayjs/locale/ru';

dayjs.locale('ru');

export const formatDateTime = (value: string) => dayjs(value).format('DD.MM.YYYY HH:mm');
