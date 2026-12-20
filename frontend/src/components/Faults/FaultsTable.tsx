import { useEffect, useState } from 'react';
import { Alert, Table } from 'antd';
import { useFaultsQuery } from '../../api/query/useFaults';
import { FaultFilters } from './FaultFilters';
import type { FaultFilters as FaultFilterValues } from '../../types/api';
import type { FaultSummary } from '../../types/api';
import { columns } from './Columns';
import { SEVERITIES, STATUSES } from '../../constants';

interface FaultTableProps {
    onSelectFault: (id: number) => void;
}
function getFiltersFromUrl(): FaultFilterValues {
    const params = new URLSearchParams(window.location.search);
    const status = params.get('status');
    const severity = params.get('severity');

    return {
        page: 0,
        size: 10,
        status: STATUSES.includes(status as (typeof STATUSES)[number])
            ? (status as FaultFilterValues['status'])
            : '',
        severity: SEVERITIES.includes(severity as (typeof SEVERITIES)[number])
            ? (severity as FaultFilterValues['severity'])
            : '',
        stationId: params.get('stationId') || undefined,
    };
}

export function FaultTable({ onSelectFault }: FaultTableProps) {
    const [filters, setFilters] = useState<FaultFilterValues>(getFiltersFromUrl);
    const { data, isLoading, isFetching, error, refetch } = useFaultsQuery(filters);

    const handleFilterChange = (patch: Partial<FaultFilterValues>) =>
        setFilters((prev) => ({ ...prev, ...patch, page: 0 }));

    useEffect(() => {
        const params = new URLSearchParams(window.location.search);

        if (filters.status) params.set('status', filters.status);
        else params.delete('status');

        if (filters.severity) params.set('severity', filters.severity);
        else params.delete('severity');

        if (filters.stationId) params.set('stationId', filters.stationId);
        else params.delete('stationId');

        const query = params.toString();
        const nextUrl = `${window.location.pathname}${query ? `?${query}` : ''}${window.location.hash}`;
        window.history.replaceState({}, '', nextUrl);
    }, [filters.status, filters.severity, filters.stationId]);

    useEffect(() => {
        const handlePopState = () => setFilters(getFiltersFromUrl());
        window.addEventListener('popstate', handlePopState);
        return () => window.removeEventListener('popstate', handlePopState);
    }, []);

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
                rowKey="faultId"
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