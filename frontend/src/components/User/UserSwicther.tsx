import { useEffect } from 'react';
import { Select, Space, Tag } from 'antd';
import { UserOutlined } from '@ant-design/icons';
import { useUsersQuery } from '../../api/query/useFaults';
import { useCurrentUser, useUserStore } from '../../store/userUserStore';

export function UserSwitcher() {
  const { data: users = [], isLoading } = useUsersQuery();
  const currentUser  = useCurrentUser();
  const setCurrentUser = useUserStore((state) => state.setCurrentUser);

  useEffect(() => {
    if (!currentUser && users.length > 0) {
      setCurrentUser(users[0]);
    }
  }, [currentUser, users, setCurrentUser]);

  return (
    <Space>
      <UserOutlined style={{ color: '#fff' }} />
      <Select
        style={{ width: 260 }}
        loading={isLoading}
        value={currentUser?.id}
        placeholder="Select user"
        onChange={(id) => {
          const found = users.find((u) => u.id === id);
          if (found) setCurrentUser(found);
        }}
        options={users.map((u) => ({
          value: u.id,
          label: (
            <Space size={6}>
              <span>{u.name}</span>
              <Tag color={u.role === 'ENGINEER' ? 'blue' : 'green'} style={{ margin: 0 }}>
                {u.role}
              </Tag>
            </Space>
          ),
        }))}
      />
    </Space>
  );
}