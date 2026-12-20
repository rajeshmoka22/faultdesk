export type UserRole = 'REPORTER' | 'ENGINEER';
export type FaultStatus = 'OPEN' | 'ASSIGNED' | 'IN_PROGRESS' | 'RESOLVED' | 'CLOSED';
export type Severity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export interface User {
  id: string;
  name: string;
  role: UserRole;
}

export interface Station {
  id: string;
  code: string;
  name: string;
  lineCode: string;
  lineName: string;
}

export interface Asset {
  id: string;
  assetType: string;
  description: string;
  stationId: string;
  stationName: string;
}

export interface FaultSummary {
  faultId: number;
  code: string;
  description: string;
  status: FaultStatus;
  severity: Severity;
  version: number;
  stationName: string;
  asset: Asset;
  reporter: User;
  assignee: User | null;
  createdAt: string;
  updatedAt: string;
}

export interface FaultHistoryItem {
  id: number;
  fromStatus: FaultStatus | null;
  toStatus: FaultStatus;
  changedBy: User;
  note: string | null;
  createdAt: string;
}

export interface Pagination {
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}
export interface FaultsResponse {
  faults: FaultSummary[];
  pagination: Pagination;
}

export interface FaultDetailResponse {
  fault: FaultSummary;
  history: FaultHistoryItem[];
}

export interface ProblemDetail {
  type?: string;
  title?: string;
  status: number;
  detail?: string;
  instance?: string;
}

export interface FaultFilters {
  status?: FaultStatus | '';
  severity?: Severity | '';
  stationId?: string;
  page: number;
  size: number;
}