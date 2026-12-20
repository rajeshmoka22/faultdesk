import { useState } from 'react';
import { Layout } from 'antd';
import { Header } from './components/Header/Header';
import { FaultTable } from './components/Faults/FaultsTable';
// import { FaultDetailDrawer } from './components/Faults/FaultDetailDrawer';

const { Content } = Layout;

export default function App() {
  const [selectedFaultId, setSelectedFaultId] = useState<number | null>(null);
  const onSelectFault = (id: number) => {
    setSelectedFaultId(id);
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Header />
      <Content style={{ padding: 24, maxWidth: 1280, width: '100%', margin: '0 auto' }}>
        <FaultTable onSelectFault={onSelectFault} />
        {/* <FaultDetailDrawer faultId={selectedFaultId} onClose={() => setSelectedFaultId(null)} /> */}
      </Content>
    </Layout>
  );
}