import * as v from 'valibot';
import {
  employeesSchema,
  objectCardFullSchema,
  objectPageSchema,
  processesSchema,
  referencesSchema,
} from './schemas';

export const PAGE_SIZE = 20;

/** Значения фильтров реестра: id выбранных элементов справочников. */
export type ObjectFilters = {
  sourcesIds: number[];
  processesIds: number[];
  cjIds: number[];
  ownerIds: number[];
  creatorIds: number[];
};

export const emptyFilters: ObjectFilters = {
  sourcesIds: [],
  processesIds: [],
  cjIds: [],
  ownerIds: [],
  creatorIds: [],
};

async function get<T extends v.GenericSchema>(path: string, schema: T, params?: URLSearchParams): Promise<v.InferOutput<T>> {
  const query = params?.size ? `?${params}` : '';
  const response = await fetch(`${path}${query}`);
  if (!response.ok) {
    throw new Error(`Запрос ${path} завершился ошибкой ${response.status}`);
  }
  return v.parse(schema, await response.json());
}

/** Страница реестра. Номер страницы в UI с единицы, в API — с нуля. */
export async function getObjects(filters: ObjectFilters, page: number) {
  const params = new URLSearchParams();
  for (const [name, ids] of Object.entries(filters)) {
    for (const id of ids) params.append(name, String(id));
  }
  params.set('pageNumber', String(page - 1));
  params.set('pageSize', String(PAGE_SIZE));

  const result = await get('/v1/object', objectPageSchema, params);
  if (result.metadata?.message) {
    throw new Error(result.metadata.message);
  }
  return result;
}

export const getObject = (id: number) => get(`/v1/object/${id}`, objectCardFullSchema);

export const getSources = () => get('/v1/source', referencesSchema);
export const getProcesses = () => get('/v1/process', processesSchema);
export const getCustomerJourneys = () => get('/v1/customer-journey', referencesSchema);
export const getEmployees = () => get('/v1/employee', employeesSchema);
