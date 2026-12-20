import { useEffect } from "react";
import { Alert, App as AntdApp, Form, Input, Modal, Select } from "antd";
import {
  useAssetsQuery,
  useCreateFaultMutation,
} from "../../api/query/useFaults";
import type { Severity } from "../../types/api";
import { SEVERITY_OPTIONS } from "../../constants";

interface CreateFaultModalProps {
  open: boolean;
  onClose: () => void;
}

interface CreateFaultFormValues {
  assetId: string;
  severity: Severity;
  description: string;
}

export const CreateFaultModal = ({ open, onClose }: CreateFaultModalProps) => {
  const { message } = AntdApp.useApp();
  const [form] = Form.useForm<CreateFaultFormValues>();


  const { data: assets = [], isLoading: assetsLoading } = useAssetsQuery();
  const createMutation = useCreateFaultMutation();

  const handleSubmit = async () => {
    try {
      const values = await form.validateFields();
      await createMutation.mutateAsync({
        assetId: values.assetId,
        severity: values.severity,
        description: values.description.trim(),
      });
      message.success("Fault reported successfully");
      onClose();
    } catch (err: any) {
      // Ignore AntD form validation errors (they render inline on fields)
      if (err?.errorFields) return;
      message.error(err?.message || "Failed to report fault");
    }
  };

  // Reset form & mutation state whenever the modal closes
  useEffect(() => {
    if (!open) {
      form.resetFields();
      createMutation.reset();
    }
  }, [open, form]);

  return (
    <Modal
      title="Report New Fault"
      open={open}
      onOk={handleSubmit}
      onCancel={onClose}
      okText="Submit Fault"
      confirmLoading={createMutation.isPending}
      destroyOnClose
    >
      {createMutation.isError && (
        <Alert
          type="error"
          showIcon
          message={(createMutation.error as Error)?.message || "Failed to create fault"}
          style={{ marginBottom: 16 }}
        />
      )}

      <Form
        form={form}
        layout="vertical"
        initialValues={{ severity: "MEDIUM" }}
      >

        <Form.Item
          name="assetId"
          label="Asset"
          rules={[{ required: true, message: "Please select an asset" }]}
        >
          <Select
            showSearch
            optionFilterProp="label"
            placeholder="Select an asset"
            loading={assetsLoading}
            options={assets.map((a) => ({
              value: a.id,
              label: `${a.assetType} — ${a.description}`,
            }))}
          />
        </Form.Item>

        <Form.Item
          name="severity"
          label="Severity"
          rules={[{ required: true, message: "Please select severity" }]}
        >
          <Select options={SEVERITY_OPTIONS} />
        </Form.Item>

        <Form.Item
          name="description"
          label="Description"
          rules={[
            { required: true, message: "Please describe the fault" },
            { min: 10, message: "Please provide at least 10 characters", },
            { max: 5000, message: "Description too long, should less than 5000 characters", },
          ]}
        >
          <Input.TextArea
            rows={4}
            placeholder="Describe the issue observed on site..."
            showCount
            maxLength={5000}
          />
        </Form.Item>
      </Form>
    </Modal>
  );
};