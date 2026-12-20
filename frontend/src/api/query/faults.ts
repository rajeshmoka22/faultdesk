import type { Asset, FaultDetailResponse, FaultFilters, FaultsResponse, FaultSummary, Severity, Station, User } from "../../types/api";
import type { AssignFaultRequest, CreateFaultRequest, UpdateFaultRequest } from "../../types/request";
import { apiFetch } from "../client";

export const fetchUsers = () => apiFetch<User[]>('/api/v1/lookup/users');
export const fetchStations = () => apiFetch<Station[]>('/api/v1/lookup/stations');
export const fetchAssets = (stationId?: string) => {
    const queryString = stationId ? `?stationId=${encodeURIComponent(stationId)}` : '';
    return apiFetch<Asset[]>(`/api/v1/lookup/assets${queryString}`);
};

export const fetchFaults = (filters: FaultFilters) => {
    const queryParams = new URLSearchParams({
        page: filters.page.toString(),
        size: filters.size.toString(),
    });

    if (filters.status) queryParams.append('status', filters.status);
    if (filters.severity) queryParams.append('severity', filters.severity);
    if (filters.stationId) queryParams.append('stationId', filters.stationId);

    return apiFetch<FaultsResponse>(`/api/v1/faults?${queryParams.toString()}`);
}

export const fetchFaultDetail = (id: number) => apiFetch<FaultDetailResponse>(`/api/v1/faults/${id}`);

export const createFault = (request: CreateFaultRequest) =>
    apiFetch<FaultSummary>('/api/v1/faults', {
        method: 'POST',
        body: JSON.stringify(request),
    });

export const assignFault = ({
    id,
    ...request
}: AssignFaultRequest) => {
    return apiFetch<FaultSummary>(`/api/v1/faults/${id}/assign`, {
        method: 'PATCH',
        body: JSON.stringify(request),
    });
}

export const updateFaultStatus = ({
    id,
    ...body
}: UpdateFaultRequest) =>
    apiFetch<FaultSummary>(`/api/v1/faults/${id}/status`, {
        method: 'PATCH',
        body: JSON.stringify(body),
    });