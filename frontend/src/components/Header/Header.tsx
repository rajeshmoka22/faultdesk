import { Layout, Space } from 'antd';
import { UserSwitcher } from '../User/UserSwicther';
import { Typography } from 'antd';
import { CreateFaultButton } from '../CreateFault/CreateFaultButton';

const { Header: AntdHeader } = Layout;
export const Header = () => {
    return <AntdHeader style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
        <Typography.Title level={4} style={{ color: '#fff', margin: 0 }}>
            LTA Fault Desk
        </Typography.Title>
        <Space size="middle">
            <CreateFaultButton />
            <UserSwitcher />
        </Space>
    </AntdHeader>
}