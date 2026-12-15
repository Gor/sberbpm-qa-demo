import { ArrowLeftOutlined } from '@ant-design/icons';
import { useQuery } from '@tanstack/react-query';
import { Alert, Descriptions, Skeleton } from 'antd';
import type { DescriptionsProps } from 'antd';
import { Link, useParams } from 'react-router';
import { getObject } from '../api/client';
import type { ObjectCardFull } from '../api/schemas';
import { Rating } from '../components/Rating';
import { StatusTag } from '../components/StatusTag';
import { formatDateTime } from '../format';
import styles from './ObjectPage.module.css';

function describe(object: ObjectCardFull): DescriptionsProps['items'] {
  return [
    { key: 'source', label: 'Источник', children: object.source.name },
    { key: 'process', label: 'Процесс', children: `${object.process.code} ${object.process.name}` },
    { key: 'cj', label: 'Клиентский путь', children: object.customerJourney?.name ?? '—' },
    { key: 'owner', label: 'Владелец', children: object.ownerEmployee?.fullName ?? '—' },
    { key: 'creator', label: 'Автор', children: object.creatorEmployee.fullName },
    { key: 'createdAt', label: 'Создан', children: formatDateTime(object.createdAt) },
    { key: 'rating', label: 'Рейтинг', children: <Rating total={object.ratingTotal} my={object.ratingMy} /> },
  ];
}

const texts = [
  { key: 'problem', title: 'Проблема / наблюдение' },
  { key: 'rootCause', title: 'Корневые причины' },
  { key: 'solution', title: 'Предложение / решение' },
  { key: 'effect', title: 'Эффект' },
] as const;

export function ObjectPage() {
  const id = Number(useParams().id);

  const { data: object, isError } = useQuery({
    queryKey: ['object', id],
    queryFn: () => getObject(id),
    enabled: Number.isInteger(id),
  });

  return (
    <>
      <Link to="/" className={styles.back}>
        <ArrowLeftOutlined /> К реестру
      </Link>

      {(isError || !Number.isInteger(id)) && <Alert type="error" showIcon title="Не удалось загрузить данные" />}
      {!object && !isError && Number.isInteger(id) && <Skeleton active paragraph={{ rows: 8 }} />}

      {object && (
        <>
          <div className={styles.heading}>
            <span className={styles.code}>{object.code}</span>
            <h1 className={styles.title}>{object.name}</h1>
            <StatusTag status={object.status} statusDescription={object.statusDescription} />
          </div>

          <section className={styles.panel}>
            <Descriptions size="small" column={4} layout="vertical" items={describe(object)} />
          </section>

          <div className={styles.texts}>
            {texts.map(({ key, title }) => (
              <section key={key} className={styles.panel}>
                <h2 className={styles.textTitle}>{title}</h2>
                <p className={styles.text}>{object[key] || '—'}</p>
              </section>
            ))}
          </div>
        </>
      )}
    </>
  );
}
