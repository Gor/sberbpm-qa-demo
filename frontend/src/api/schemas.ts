import * as v from 'valibot';

// Схемы ответов API. Типы выводятся из схем, отдельно их не описываем.

const reference = v.object({ id: v.number(), name: v.string() });

const process = v.object({ id: v.number(), code: v.string(), name: v.string() });

const employee = v.object({ id: v.number(), fullName: v.string() });

const objectCardFields = {
  id: v.number(),
  code: v.string(),
  name: v.string(),
  status: v.picklist(['NEW', 'IN_PROGRESS', 'UNDER_REVIEW', 'APPROVED', 'IMPLEMENTED', 'REJECTED']),
  statusDescription: v.string(),
  ratingTotal: v.number(),
  ratingMy: v.number(),
  createdAt: v.string(),
  source: reference,
  creatorEmployee: employee,
  ownerEmployee: v.optional(employee),
  process: process,
  customerJourney: v.optional(reference),
};

export const objectCardSchema = v.object(objectCardFields);

export const objectCardFullSchema = v.object({
  ...objectCardFields,
  problem: v.optional(v.string()),
  rootCause: v.optional(v.string()),
  solution: v.optional(v.string()),
  effect: v.optional(v.string()),
  scenario: v.optional(reference),
});

export const objectPageSchema = v.object({
  content: v.array(objectCardSchema),
  totalElements: v.number(),
  totalPages: v.number(),
  first: v.boolean(),
  last: v.boolean(),
  // Сообщение об ошибке; в успешном ответе его нет.
  metadata: v.optional(v.object({ message: v.optional(v.string()) })),
});

export const referencesSchema = v.array(reference);
export const processesSchema = v.array(process);
export const employeesSchema = v.array(employee);

export type ObjectCard = v.InferOutput<typeof objectCardSchema>;
export type ObjectCardFull = v.InferOutput<typeof objectCardFullSchema>;
export type ObjectPage = v.InferOutput<typeof objectPageSchema>;
export type Reference = v.InferOutput<typeof reference>;
export type ProcessRef = v.InferOutput<typeof process>;
export type EmployeeRef = v.InferOutput<typeof employee>;
