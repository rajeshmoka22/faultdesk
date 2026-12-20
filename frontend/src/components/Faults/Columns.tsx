import type { ColumnsType } from "antd/es/table"
import { Tag, Typography } from 'antd';
import { SEVERITY_COLORS, STATUS_COLORS } from "../../constants"
import type { FaultSummary, Severity, FaultStatus } from "../../types/api"

export const columns: ColumnsType<FaultSummary> = [
  { title: 'Code', dataIndex: 'code', width: 130 },
  { title: 'Description', dataIndex: 'description', ellipsis: true },
  {
    title: 'Station', width: 160,
    render: (row) => {
      console.log("Rendering station column for row:", row); // Debugging line
      return row?.asset ? <Typography.Text type="secondary">{row.asset.stationCode} - {row.asset.stationName}</Typography.Text> : null;
    }
  },
  {
    title: 'Severity',
    dataIndex: 'severity',
    width: 110,
    render: (s: Severity) => <Tag color={SEVERITY_COLORS[s]}>{s}</Tag>,
  },
  {
    title: 'Status',
    dataIndex: 'status',
    width: 130,
    render: (s: FaultStatus) => <Tag color={STATUS_COLORS[s]}>{s}</Tag>,
  },
  {
    title: 'Assignee',
    width: 150,
    render: (_, row) => row.assignee?.name ?? <Typography.Text type="secondary">Unassigned</Typography.Text>,
  },
];