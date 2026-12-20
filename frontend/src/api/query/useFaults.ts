import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { FaultFilters, FaultsResponse, ProblemDetail } from "../../types/api";
import { assignFault, createFault, fetchAssets, fetchFaultDetail, fetchFaults, fetchStations, fetchUsers, updateFaultStatus } from "./faults";
import { QueryKeys } from "./queryKeys";
import { useCurrentUser } from "../../store/userUserStore";

export const useUsersQuery = () =>
    useQuery({
        queryKey: QueryKeys.users,
        queryFn: fetchUsers,
        // staleTime: Infinity,
    });

export const useStationsQuery = () =>
    useQuery({
        queryKey: QueryKeys.stations,
        queryFn: fetchStations,
        staleTime: Infinity,
    });

export const useAssetsQuery = (stationId?: string) =>
    useQuery({
        queryKey: QueryKeys.assets(stationId),
        queryFn: () => fetchAssets(stationId),
        staleTime: Infinity,
    });

export const useFaultsQuery = (filters: FaultFilters) => {
    const userId = useCurrentUser()?.id ?? '';
    const queryKey = QueryKeys.list(userId, filters);
    return useQuery<FaultsResponse, ProblemDetail>({
        queryKey,
        queryFn: () => fetchFaults(filters),
        enabled: Boolean(userId),
        placeholderData: keepPreviousData,
    });
}

export const useFaultDetailQuery = (faultId: number | null) => {
    const userId = useCurrentUser()?.id ?? '';
    return useQuery({
        queryKey: QueryKeys.detail(userId, faultId ?? -1),
        queryFn: () => fetchFaultDetail(faultId!),
        enabled: Boolean(userId) && faultId !== null,
    });
};
export const useCreateFaultMutation = () => {
    const qc = useQueryClient();
    const userId = useCurrentUser()?.id ?? '';
    return useMutation({
        mutationFn: createFault,
        onSuccess: () => {
            qc.invalidateQueries({ queryKey: QueryKeys.lists(userId) });
        },
    });
};

export const useAssignFaultMutation = () => {
    const qc = useQueryClient();
    const userId = useCurrentUser()?.id ?? '';
    return useMutation({
        mutationFn: assignFault,
        onSuccess: (_, vars) => {
            qc.invalidateQueries({ queryKey: QueryKeys.lists(userId) });
            qc.invalidateQueries({ queryKey: QueryKeys.detail(userId, vars.id) });
        },
    });
};

export const useUpdateFaultStatusMutation = () => {
    const qc = useQueryClient();
    const userId = useCurrentUser()?.id ?? '';
    return useMutation({
        mutationFn: updateFaultStatus,
        onSuccess: (_, vars) => {
            qc.invalidateQueries({ queryKey: QueryKeys.lists(userId) });
            qc.invalidateQueries({ queryKey: QueryKeys.detail(userId, vars.id) });
        },
    });
};
