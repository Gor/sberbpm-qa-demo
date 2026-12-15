import { Tag } from 'antd';
import type { ObjectCard } from '../api/schemas';

const colors: Record<ObjectCard['status'], string> = {
  NEW: 'geekblue',
  IN_PROGRESS: 'blue',
  UNDER_REVIEW: 'gold',
  APPROVED: 'cyan',
  IMPLEMENTED: 'green',
  REJECTED: 'red',
};

type Props = Pick<ObjectCard, 'status' | 'statusDescription'>;

export function StatusTag({ status, statusDescription }: Props) {
  return (
    <Tag color={colors[status]} style={{ marginInlineEnd: 0, fontSize: 14 }}>
      {statusDescription}
    </Tag>
  );
}
