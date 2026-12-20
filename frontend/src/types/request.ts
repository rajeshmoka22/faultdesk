import type { FaultStatus, Severity } from "./api";

export interface AssignFaultRequest {
    id: number;
    assigneeId: string;
    note?: string;
    version: number;
}

export interface CreateFaultRequest {
    assetId: string;
    severity: Severity;
    description: string;
}

export interface UpdateFaultRequest {
    id: number;
    status: FaultStatus;
    note?: string;
    version: number;
}