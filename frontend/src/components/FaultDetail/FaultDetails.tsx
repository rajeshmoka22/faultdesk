import { Tag, Typography } from "antd";
import type { FaultSummary } from "../../types/api";
import { SEVERITY_COLORS, STATUS_COLORS } from "../../constants";

interface FaultDetailsProps {
  fault: FaultSummary;
}

export const FaultDetails = ({ fault }: FaultDetailsProps) => (
  <div className="grid grid-cols-2 gap-4 mb-4 p-4 border border-gray-100 rounded-lg">
    <div>
      <p className="mb-1.5 text-gray-400 font-medium">Status</p>
      <Tag color={STATUS_COLORS[fault.status]}>{fault.status}</Tag>
    </div>

    <div>
      <p className="mb-1.5 text-gray-400 font-medium">Severity</p>
      <Tag color={SEVERITY_COLORS[fault.severity]}>{fault.severity}</Tag>
    </div>

    <div>
      <p className="mb-1.5 text-gray-400 font-medium">Asset</p>
      <p>{fault.asset.description}</p>
    </div>

    <div>
      <p className="mb-1.5 text-gray-400 font-medium">Reporter</p>
      <p>{fault.reporter.name}</p>
    </div>

    <div>
      <p className="mb-1.5 text-gray-400 font-medium">Assignee</p>
      {fault.assignee?.name ?? (
        <Typography.Text type="secondary">Unassigned</Typography.Text>
      )}
    </div>

    <div>
      <p className="mb-1.5 text-gray-400 font-medium">Version</p>
      <p>v{fault.version}</p>
    </div>

    <div>
      <p className="mb-1.5 text-gray-400 font-medium">Updated</p>
      <p>{new Date(fault.updatedAt).toLocaleString()}</p>
    </div>

    <div className="col-span-2">
      <p className="mb-1.5 text-gray-400 font-medium">Description</p>
      <p>{fault.description}</p>
    </div>
  </div>
);
