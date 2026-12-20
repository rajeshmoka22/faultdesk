import { Button, Select, Space } from 'antd';
import { PlusOutlined, ReloadOutlined } from '@ant-design/icons';
import type { FaultFilters as FaultFilterValues } from '../../types/api';
import { useStationsQuery } from '../../api/query/useFaults';

interface FaultFiltersProps {
  filters: FaultFilterValues;
  isFetching: boolean;
  onFilterChange: (patch: Partial<FaultFilterValues>) => void;
  onRefresh: () => void;
}

const STATUS_OPTIONS = ['OPEN', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'].map((v) => ({
  value: v,
  label: v,
}));

const SEVERITY_OPTIONS = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'].map((v) => ({
  value: v,
  label: v,
}));

export function FaultFilters({
  filters,
  isFetching,
  onFilterChange,
  onRefresh,
}: FaultFiltersProps) {
  const { data: stations = [] } = useStationsQuery();

  return (
    <Space wrap style={{ width: '100%', justifyContent: 'space-between' }}>
      <Space wrap>
        <Select
          allowClear
          placeholder="Status"
          style={{ width: 150 }}
          value={filters.status || undefined}
          onChange={(v) => onFilterChange({ status: v })}
          options={STATUS_OPTIONS}
        />
        <Select
          allowClear
          placeholder="Severity"
          style={{ width: 140 }}
          value={filters.severity || undefined}
          onChange={(v) => onFilterChange({ severity: v })}
          options={SEVERITY_OPTIONS}
        />
        <Select
          allowClear
          showSearch
          optionFilterProp="label"
          placeholder="Station"
          style={{ width: 220 }}
          value={filters.stationId}
          onChange={(v) => onFilterChange({ stationId: v })}
          options={stations.map((s) => ({
            value: s.id,
            label: `${s.code} - ${s.name}`,
          }))}
        />
      </Space>

      <Space>
        <Button icon={<ReloadOutlined />} onClick={onRefresh} loading={isFetching}>
          Refresh
        </Button>
        <Button type="primary" icon={<PlusOutlined />} onClick={() => {}}>
          Report Fault
        </Button>
      </Space>
    </Space>
  );
}