import { useState } from 'react';
import { keepPreviousData, useQuery } from '@tanstack/react-query';
import { Alert, Empty, Pagination, Spin } from 'antd';
import { emptyFilters, getObjects, PAGE_SIZE } from '../api/client';
import type { ObjectFilters } from '../api/client';
import { Filters } from '../components/Filters';
import { ObjectRow } from '../components/ObjectRow';
import styles from './RegistryPage.module.css';

export function RegistryPage() {
  // Фильтры и страница живут только в этом компоненте: после перехода в карточку и обратно реестр открывается с начала.
  const [filters, setFilters] = useState<ObjectFilters>(emptyFilters);
  const [page, setPage] = useState(1);

  const { data, isError, isFetching } = useQuery({
    queryKey: ['objects', filters, page],
    queryFn: () => getObjects(filters, page),
    // Пока грузится новая страница, на экране остаётся предыдущая.
    placeholderData: keepPreviousData,
  });

  const changeFilters = (next: ObjectFilters) => {
    setFilters(next);
    setPage(1);
  };

  const changePage = (next: number) => {
    setPage(next);
    window.scrollTo({ top: 0 });
  };

  return (
    <>
      <h1 className={styles.title}>
        Реестр объектов
        {data && <span className={styles.count}>{data.totalElements}</span>}
      </h1>

      <Filters value={filters} onChange={changeFilters} />

      <Spin spinning={isFetching}>
        <div className={styles.list}>
          {isError && <Alert type="error" showIcon title="Не удалось загрузить данные" />}
          {data && data.content.length === 0 && <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description="Нет данных" />}
          {data && data.content.length > 0 && (
            <ul className={styles.rows}>
              {data.content.map((object) => (
                <ObjectRow key={object.id} object={object} />
              ))}
            </ul>
          )}
        </div>
      </Spin>

      {data && data.totalElements > 0 && (
        <div className={styles.pagination}>
          <Pagination
            current={page}
            pageSize={PAGE_SIZE}
            total={data.totalElements}
            showSizeChanger={false}
            showTotal={(total) => `Всего: ${total}`}
            onChange={changePage}
          />
        </div>
      )}
    </>
  );
}
