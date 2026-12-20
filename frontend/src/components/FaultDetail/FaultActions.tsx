import { useEffect, useState } from "react";
import { App as AntdApp, Button, Collapse, Input, Select, Space } from "antd";
import type { FaultStatus, FaultSummary } from "../../types/api";
import { ALLOWED_TRANSITIONS } from "../../constants";
import {
    useAssignFaultMutation,
    useUpdateFaultStatusMutation,
    useUsersQuery,
} from "../../api/query/useFaults";
import { useCurrentUser } from "../../store/userUserStore";

interface FaultActionsProps {
    fault: FaultSummary;
    onConflict: (message: string) => void;
}

export const FaultActions = ({ fault, onConflict }: FaultActionsProps) => {
    const { message } = AntdApp.useApp();
    const currentUser = useCurrentUser();
    const { data: users = [] } = useUsersQuery();
    const engineers = users.filter((user) => user.role === "ENGINEER");
    const assignMutation = useAssignFaultMutation();
    const statusMutation = useUpdateFaultStatusMutation();

    const [assigneeId, setAssigneeId] = useState<string | undefined>(
        fault.assignee?.id
    );
    const [nextStatus, setNextStatus] = useState<FaultStatus>();
    const [note, setNote] = useState("");

    useEffect(() => {
        setAssigneeId(fault.assignee?.id);
        setNextStatus(undefined);
        setNote("");
    }, [fault.faultId, fault.version, fault.assignee?.id]);

    const handleMutationError = (error: any) => {
        if (error?.status === 409) {
            onConflict(
                error.message ||
                "This fault was updated by someone else. Refresh to load the latest version."
            );
            return;
        }

        message.error(error?.message || "Action failed");
    };

    const handleAssign = () => {
        if (!assigneeId) return;

        assignMutation.mutate(
            {
                id: fault.faultId,
                assigneeId,
                note: note.trim() || undefined,
                version: fault.version,
            },
            {
                onSuccess: () => {
                    message.success("Fault assigned");
                    setNote("");
                },
                onError: handleMutationError,
            }
        );
    };

    const handleStatusUpdate = () => {
        if (!nextStatus) return;

        if (fault.status === "OPEN" && nextStatus === "CLOSED" && !note.trim()) {
            message.error("A note is required when closing an open fault");
            return;
        }

        statusMutation.mutate(
            {
                id: fault.faultId,
                status: nextStatus,
                note: note.trim() || undefined,
                version: fault.version,
            },
            {
                onSuccess: () => {
                    message.success(`Status updated to ${nextStatus}`);
                    setNextStatus(undefined);
                    setNote("");
                },
                onError: handleMutationError,
            }
        );
    };

    if (currentUser?.role !== "ENGINEER" || fault.status === "CLOSED") {
        return null;
    }

    const allowedNext = ALLOWED_TRANSITIONS[fault.status];
    const isDirectClose =
        fault.status === "OPEN" && nextStatus === "CLOSED";

    return (
        <Collapse defaultActiveKey={["1"]}>
            <Collapse.Panel header="Actions" key="1">
                <Space direction="vertical" style={{ width: "100%" }} size="middle">
                    <Space direction="vertical" className="w-full">
                        <label htmlFor="fault-action-note" className="font-medium text-gray-600">
                            Note {isDirectClose ? <span className="text-red-500">*</span> : "(optional)"}
                        </label>
                        <Input.TextArea
                            id="fault-action-note"
                            rows={2}
                            placeholder={isDirectClose
                                ? "A note is required when closing an open fault..."
                                : "Optional note for history log..."
                            }
                            value={note}
                            onChange={(event) => setNote(event.target.value)}
                            status={isDirectClose && !note.trim() ? "error" : ""}
                            aria-required={isDirectClose}
                        />
                    </Space>

                    <Space wrap>
                        <Select
                            style={{ width: 220 }}
                            placeholder="Select engineer"
                            value={assigneeId}
                            onChange={setAssigneeId}
                            options={engineers.map((engineer) => ({
                                value: engineer.id,
                                label: engineer.name,
                            }))}
                        />
                        <Button
                            onClick={handleAssign}
                            loading={assignMutation.isPending}
                            disabled={!assigneeId || assigneeId === fault.assignee?.id}
                        >
                            Assign
                        </Button>
                    </Space>

                    {allowedNext.length > 0 && (
                        <Space wrap>
                            <Select
                                style={{ width: 220 }}
                                placeholder="Move Status to"
                                value={nextStatus}
                                onChange={setNextStatus}
                                options={allowedNext.map((status) => ({
                                    value: status,
                                    label: status,
                                }))}
                            />
                            <Button
                                type="primary"
                                onClick={handleStatusUpdate}
                                loading={statusMutation.isPending}
                                disabled={!nextStatus || (isDirectClose && !note.trim())}
                            >
                                Update Status
                            </Button>
                        </Space>
                    )}
                </Space>
            </Collapse.Panel>
        </Collapse>
    );
};
