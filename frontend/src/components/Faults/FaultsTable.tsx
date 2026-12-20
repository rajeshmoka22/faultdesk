import { useState } from 'react';
import { Alert, Table } from 'antd';
import { useFaultsQuery } from '../../api/query/useFaults';
import { FaultFilters } from './FaultFilters';
import type { FaultFilters as FaultFilterValues } from '../../types/api';
import type { FaultSummary } from '../../types/api';
import { columns } from './Columns';

interface FaultTableProps {
    onSelectFault: (id: number) => void;
}

export function FaultTable({ onSelectFault }: FaultTableProps) {
    const [filters, setFilters] = useState<FaultFilterValues>({ page: 0, size: 20 });
    const { data, isLoading, isFetching, error, refetch } = useFaultsQuery(filters);

    const handleFilterChange = (patch: Partial<FaultFilterValues>) =>
        setFilters((prev) => ({ ...prev, ...patch, page: 0 }));

    return (
        <>
            {error && (
                <Alert
                    type="error"
                    showIcon
                    message={error.detail || 'Something went wrong while fetching faults, please try again.'}
                    style={{ marginBottom: 16 }}
                />
            )}

            <Table<FaultSummary>
                rowKey="id"
                bordered
                columns={columns}
                dataSource={data?.faults ?? []}
                loading={isLoading || isFetching}
                title={() => (
                    <FaultFilters
                        filters={filters}
                        isFetching={isFetching}
                        onFilterChange={handleFilterChange}
                        onRefresh={() => refetch()}
                    />
                )}
                onRow={(record) => ({
                    onClick: () => onSelectFault(record.faultId),
                    style: { cursor: 'pointer' },
                })}
                pagination={{
                    current: filters.page + 1,
                    pageSize: filters.size,
                    total: data?.pagination.totalElements ?? 0,
                    onChange: (page, pageSize) =>
                        setFilters((prev) => ({ ...prev, page: page - 1, size: pageSize })),
                }}
            />
        </>
    );
}