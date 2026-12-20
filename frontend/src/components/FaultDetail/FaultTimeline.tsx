import { Divider, Space, Tag, Timeline, Typography } from "antd";
import type { FaultHistoryItem } from "../../types/api";
import { STATUS_COLORS } from "../../constants";

interface FaultTimelineProps {
  history: FaultHistoryItem[];
}

export const FaultTimeline = ({ history }: FaultTimelineProps) => (
  <>
    <Divider>Audit History</Divider>
    <Timeline
      items={[...history]
        .sort((a, b) => new Date(a.createdAt).getTime() > new Date(b.createdAt).getTime() ? -1 : 1)
        .map((item) => ({
          color: STATUS_COLORS[item.toStatus],
          children: (
            <div>
              <Space size={6}>
                {item.fromStatus && <Tag>{item.fromStatus}</Tag>}
                {item.fromStatus && <span>→</span>}
                <Tag color={STATUS_COLORS[item.toStatus]}>{item.toStatus}</Tag>
                <Typography.Text type="secondary" style={{ fontSize: 12 }}>
                  by {item.changedBy.name} · {new Date(item.createdAt).toLocaleString()}
                </Typography.Text>
              </Space>
              {item.note && (
                <Typography.Paragraph style={{ margin: "4px 0 0" }}>
                  {item.note}
                </Typography.Paragraph>
              )}
            </div>
          ),
        }))}
    />
  </>
);
