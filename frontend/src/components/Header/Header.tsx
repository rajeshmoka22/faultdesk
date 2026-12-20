import { Button, Layout, Space } from 'antd';
import { UserSwitcher } from '../User/UserSwicther';
import { Typography } from 'antd';
import { PlusOutlined } from '@ant-design/icons';
import { useState } from 'react';

const { Header: AntdHeader } = Layout;
export const Header = () => {
    const [createOpen, setCreateOpen] = useState(false);
    return <AntdHeader style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <Typography.Title level={4} style={{ color: '#fff', margin: 0 }}>
            LTA Fault Desk
        </Typography.Title>
        <Space size="middle">
            <Button type="primary" icon={<PlusOutlined />} onClick={() => setCreateOpen(true)}>
                Report Fault
            </Button>
            <UserSwitcher />
        </Space>
    </AntdHeader>
}