import type { FaultStatus, Severity } from "../types/api";

export const STATUS_COLORS: Record<FaultStatus, string> = {
  OPEN: 'red',
  ASSIGNED: 'orange',
  IN_PROGRESS: 'blue',
  RESOLVED: 'cyan',
  CLOSED: 'default',
};

export const SEVERITY_COLORS: Record<Severity, string> = {
  LOW: 'default',
  MEDIUM: 'gold',
  HIGH: 'volcano',
  CRITICAL: 'magenta',
};

export const ALLOWED_TRANSITIONS: Record<FaultStatus, FaultStatus[]> = {
  OPEN: ["ASSIGNED", "CLOSED"],
  ASSIGNED: ["IN_PROGRESS", "RESOLVED"],
  IN_PROGRESS: ["RESOLVED"],
  RESOLVED: ["CLOSED", "IN_PROGRESS"],
  CLOSED: [],
};

export const SEVERITY_OPTIONS: { value: Severity; label: string }[] = [
  { value: "LOW", label: "LOW" },
  { value: "MEDIUM", label: "MEDIUM" },
  { value: "HIGH", label: "HIGH" },
  { value: "CRITICAL", label: "CRITICAL" },
];

export const STATUSES = ['OPEN', 'ASSIGNED', 'IN_PROGRESS', 'RESOLVED', 'CLOSED'] as const;
export const SEVERITIES = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'] as const;