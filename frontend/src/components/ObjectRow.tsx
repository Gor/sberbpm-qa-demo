import { Link } from 'react-router';
import type { ObjectCard } from '../api/schemas';
import { formatDateTime } from '../format';
import { Rating } from './Rating';
import { StatusTag } from './StatusTag';
import styles from './ObjectRow.module.css';

type Props = {
  object: ObjectCard;
};

export function ObjectRow({ object }: Props) {
  return (
    <li className={styles.row}>
      <div className={styles.main}>
        <div className={styles.title}>
          <Link to={`/objects/${object.id}`} className={styles.link}>
            <span className={styles.code}>{object.code}</span>
            <span className={styles.name}>{object.name}</span>
          </Link>
        </div>
        <div className={styles.meta}>
          <span>{object.process.name}</span>
          <span>{object.source.name}</span>
          <span>{object.creatorEmployee.fullName}</span>
          <span>{formatDateTime(object.createdAt)}</span>
        </div>
      </div>
      <Rating total={object.ratingTotal} my={object.ratingMy} />
      <div className={styles.status}>
        <StatusTag status={object.status} statusDescription={object.statusDescription} />
      </div>
    </li>
  );
}
