import { useState } from "react";
import { Button } from "antd";
import { PlusOutlined } from "@ant-design/icons";
import { CreateFaultModal } from "./CreateFaultModal";

export const CreateFaultButton = () => {
  const [open, setOpen] = useState(false);

  return (
    <>
      <Button type="primary" icon={<PlusOutlined />} onClick={() => setOpen(true)}>
        Report Fault
      </Button>
      <CreateFaultModal open={open} onClose={() => setOpen(false)} />
    </>
  );
};