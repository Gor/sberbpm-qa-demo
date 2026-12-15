import { Link } from 'react-router';
import { Menu, Tag } from 'antd';
import styles from './AppHeader.module.css';

// Разделы продукта: видны, но пока недоступны.
const menuItems = [
  { key: 'registry', label: 'Реестр КП и процессов', disabled: true },
  { key: 'insights', label: 'Инсайты', disabled: true },
  { key: 'redesigns', label: 'Redesignы', disabled: true },
];

export function AppHeader() {
  return (
    <header className={styles.header}>
      <div className={styles.inner}>
        <Link to="/" className={styles.brand}>
          SberBPM
        </Link>
        <Tag color="blue" variant="filled" className={styles.badge}>
          демо-стенд
        </Tag>
        <Menu mode="horizontal" items={menuItems} selectedKeys={[]} className={styles.menu} />
      </div>
    </header>
  );
}
