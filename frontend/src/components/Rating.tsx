import { LikeFilled, LikeOutlined } from '@ant-design/icons';
import { Tooltip } from 'antd';
import styles from './Rating.module.css';

type Props = {
  total: number;
  my: number;
};

/** Сколько сотрудников поддержали предложение; синий значок — среди них вы. */
export function Rating({ total, my }: Props) {
  const supported = my > 0;
  return (
    <Tooltip title={supported ? 'Вы поддержали это предложение' : 'Поддержали сотрудники'}>
      <span className={supported ? styles.mine : styles.rating}>
        {supported ? <LikeFilled /> : <LikeOutlined />}
        {total}
      </span>
    </Tooltip>
  );
}
