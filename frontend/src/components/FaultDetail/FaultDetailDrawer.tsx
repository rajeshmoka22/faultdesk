import { useEffect, useState } from "react";
import { Alert, Button, Drawer } from "antd";
import { ReloadOutlined } from "@ant-design/icons";
import { useFaultDetailQuery } from "../../api/query/useFaults";
import { FaultActions } from "./FaultActions";
import { FaultDetails } from "./FaultDetails";
import { FaultTimeline } from "./FaultTimeline";

interface FaultDetailDrawerProps {
  faultId: number | null;
  onClose: () => void;
}

export const FaultDetailDrawer = ({ faultId, onClose }: FaultDetailDrawerProps) => {
  const {
    data: { fault, history } = { fault: null, history: [] },
    isLoading,
    error,
    refetch,
  } = useFaultDetailQuery(faultId);

  const [conflictMsg, setConflictMsg] = useState<string | null>(null);

  // Sync local controls whenever a new fault loads or its version bumps
  useEffect(() => {
    setConflictMsg(null);
  }, [faultId, fault?.version]);

  return (
    <Drawer
      title={fault ? `${fault.code} — Fault Details` : "Fault Details"}
      placement="right"
      onClose={onClose}
      open={faultId !== null}
      loading={isLoading}
      width={620}
      destroyOnClose
    >
      {error && (
        <Alert
          type="error"
          showIcon
          message={error.message}
          style={{ marginBottom: 16 }}
        />
      )}

      {conflictMsg && (
        <Alert
          type="warning"
          showIcon
          message="Version Conflict (409)"
          description={conflictMsg}
          style={{ marginBottom: 16 }}
          action={
            <Button
              size="small"
              icon={<ReloadOutlined />}
              onClick={() => {
                setConflictMsg(null);
                refetch();
              }}
            >
              Refresh
            </Button>
          }
        />
      )}

      {fault && (
        <>
          <FaultActions
            fault={fault}
            onConflict={setConflictMsg}
          />
          <FaultDetails fault={fault} />
          <FaultTimeline history={history} />
        </>
      )}
    </Drawer>
  );
};