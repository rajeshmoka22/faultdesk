import type { FaultFilters } from "../../types/api";

export const QueryKeys = {
  users: ['lookup', 'users'] as const,
  stations: ['lookup', 'stations'] as const,
  assets: (stationId?: string) => ['lookup', 'assets', stationId ?? 'all'] as const,
  lists: (userId: string) => ['faults', userId, 'list'] as const,
  list: (userId: string, filters: FaultFilters) =>
    ['faults', userId, 'list', filters] as const,
  detail: (userId: string, faultId: number) =>
    ['faults', userId, 'detail', faultId] as const,
};