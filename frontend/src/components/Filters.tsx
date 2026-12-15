import { useQuery } from '@tanstack/react-query';
import { Select } from 'antd';
import { getCustomerJourneys, getEmployees, getProcesses, getSources } from '../api/client';
import type { ObjectFilters } from '../api/client';
import styles from './Filters.module.css';

type Props = {
  value: ObjectFilters;
  onChange: (value: ObjectFilters) => void;
};

type Option = { value: number; label: string };

/** Справочники для фильтров меняются редко: грузим один раз. */
function useOptions<T>(key: string, load: () => Promise<T[]>, toOption: (item: T) => Option) {
  const { data = [], isLoading } = useQuery({
    queryKey: ['reference', key],
    queryFn: load,
    staleTime: Infinity,
    select: (items) => items.map(toOption),
  });
  return { options: data, loading: isLoading };
}

type FilterSelectProps = {
  placeholder: string;
  options: Option[];
  loading: boolean;
  value: number[];
  onChange: (ids: number[]) => void;
};

function FilterSelect({ placeholder, options, loading, value, onChange }: FilterSelectProps) {
  return (
    <Select
      mode="multiple"
      allowClear
      maxTagCount="responsive"
      placeholder={placeholder}
      options={options}
      loading={loading}
      value={value}
      onChange={onChange}
      className={styles.select}
    />
  );
}

export function Filters({ value, onChange }: Props) {
  const sources = useOptions('source', getSources, (s) => ({ value: s.id, label: s.name }));
  const processes = useOptions('process', getProcesses, (p) => ({ value: p.id, label: `${p.code} ${p.name}` }));
  const journeys = useOptions('customer-journey', getCustomerJourneys, (j) => ({ value: j.id, label: j.name }));
  const employees = useOptions('employee', getEmployees, (e) => ({ value: e.id, label: e.fullName }));

  const set = (patch: Partial<ObjectFilters>) => onChange({ ...value, ...patch });

  return (
    <div className={styles.filters}>
      <FilterSelect placeholder="Источник" {...sources} value={value.sourcesIds} onChange={(ids) => set({ sourcesIds: ids })} />
      <FilterSelect placeholder="Процесс" {...processes} value={value.processesIds} onChange={(ids) => set({ processesIds: ids })} />
      <FilterSelect placeholder="Клиентский путь" {...journeys} value={value.cjIds} onChange={(ids) => set({ cjIds: ids })} />
      <FilterSelect placeholder="Владелец" {...employees} value={value.ownerIds} onChange={(ids) => set({ ownerIds: ids })} />
      <FilterSelect placeholder="Автор" {...employees} value={value.creatorIds} onChange={(ids) => set({ creatorIds: ids })} />
    </div>
  );
}
