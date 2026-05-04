import React, { useState, useEffect } from 'react'
import {
  Card,
  Table,
  Button,
  Modal,
  Form,
  Input,
  Select,
  Tag,
  Space,
  Tabs,
  Row,
  Col,
  Statistic,
  DatePicker,
  Checkbox,
  InputNumber,
  message,
  Popconfirm,
  Descriptions,
  Divider,
  Badge,
  Empty,
  List,
  Timeline,
} from 'antd'
import {
  SettingOutlined,
  PlusOutlined,
  EditOutlined,
  DeleteOutlined,
  BarChartOutlined,
  ExportOutlined,
  EnvironmentOutlined,
  TeamOutlined,
  ClockCircleOutlined,
  CalendarOutlined,
  WarningOutlined,
  EyeOutlined,
} from '@ant-design/icons'
import dayjs from 'dayjs'
import type { Dayjs } from 'dayjs'
import type { RoomVO, RoomUsageStatsVO, RoomUsage, BookingBlackout } from '../types'
import { RoomStatus, EquipmentType, EquipmentStatus } from '../types'

const { TabPane } = Tabs
const { RangePicker } = DatePicker
const { TextArea } = Input

const equipmentLabels: Record<string, string> = {
  [EquipmentType.PROJECTOR]: '投影仪',
  [EquipmentType.WHITEBOARD]: '白板',
  [EquipmentType.VIDEO_CONF]: '视频会议',
  [EquipmentType.SPEAKER]: '音响',
}

const equipmentOptions = Object.keys(equipmentLabels).map((key) => ({
  label: equipmentLabels[key],
  value: key,
}))

const buildingOptions = [
  { label: 'A座', value: 'A座' },
  { label: 'B座', value: 'B座' },
  { label: 'C座', value: 'C座' },
]

const statusOptions = [
  { label: '可用', value: RoomStatus.AVAILABLE },
  { label: '维护中', value: RoomStatus.MAINTENANCE },
  { label: '禁用', value: RoomStatus.DISABLED },
]

const statusText: Record<string, string> = {
  [RoomStatus.AVAILABLE]: '可用',
  [RoomStatus.MAINTENANCE]: '维护中',
  [RoomStatus.DISABLED]: '禁用',
}

const statusColors: Record<string, string> = {
  [RoomStatus.AVAILABLE]: 'success',
  [RoomStatus.MAINTENANCE]: 'warning',
  [RoomStatus.DISABLED]: 'error',
}

const mockRooms: RoomVO[] = [
  {
    id: 1,
    name: '会议室A-101',
    building: 'A座',
    floor: 1,
    capacity: 10,
    equipment: ['PROJECTOR', 'WHITEBOARD', 'VIDEO_CONF'],
    images: [],
    status: 'AVAILABLE' as any,
    statusText: '可用',
  },
  {
    id: 2,
    name: '会议室B-201',
    building: 'B座',
    floor: 2,
    capacity: 20,
    equipment: ['PROJECTOR', 'WHITEBOARD', 'VIDEO_CONF', 'SPEAKER'],
    images: [],
    status: 'AVAILABLE' as any,
    statusText: '可用',
  },
  {
    id: 3,
    name: '培训室C-301',
    building: 'C座',
    floor: 3,
    capacity: 50,
    equipment: ['PROJECTOR', 'WHITEBOARD', 'SPEAKER'],
    images: [],
    status: 'AVAILABLE' as any,
    statusText: '可用',
  },
  {
    id: 4,
    name: '面试室A-401',
    building: 'A座',
    floor: 4,
    capacity: 4,
    equipment: ['VIDEO_CONF'],
    images: [],
    status: 'MAINTENANCE' as any,
    statusText: '维护中',
  },
]

const mockBlackouts: BookingBlackout[] = [
  {
    id: 1,
    roomId: 2,
    startTime: dayjs().add(1, 'day').hour(9).minute(0).toISOString(),
    endTime: dayjs().add(1, 'day').hour(12).minute(0).toISOString(),
    reason: '设备维护',
  },
  {
    id: 2,
    roomId: 1,
    startTime: dayjs().add(2, 'day').hour(14).minute(0).toISOString(),
    endTime: dayjs().add(2, 'day').hour(18).minute(0).toISOString(),
    reason: '高层会议专用',
  },
]

const mockUsageStats: RoomUsageStatsVO = {
  roomUsages: [
    { roomId: 1, roomName: '会议室A-101', bookedMinutes: 2400, totalMinutes: 4200, usageRate: 57.1 },
    { roomId: 2, roomName: '会议室B-201', bookedMinutes: 3600, totalMinutes: 4200, usageRate: 85.7 },
    { roomId: 3, roomName: '培训室C-301', bookedMinutes: 1200, totalMinutes: 4200, usageRate: 28.6 },
    { roomId: 4, roomName: '面试室A-401', bookedMinutes: 0, totalMinutes: 4200, usageRate: 0 },
  ],
  peakHours: {
    9: 5,
    10: 12,
    11: 8,
    14: 15,
    15: 18,
    16: 10,
    17: 6,
  },
  departmentRankings: [
    { department: '技术部', meetingCount: 45 },
    { department: '产品部', meetingCount: 32 },
    { department: '市场部', meetingCount: 18 },
    { department: '人事部', meetingCount: 12 },
  ],
  avgMeetingDuration: 75,
}

const AdminPage: React.FC = () => {
  const [activeTab, setActiveTab] = useState('rooms')
  const [rooms, setRooms] = useState<RoomVO[]>(mockRooms)
  const [blackouts, setBlackouts] = useState<BookingBlackout[]>(mockBlackouts)
  const [loading, setLoading] = useState(false)
  const [roomForm] = Form.useForm()
  const [blackoutForm] = Form.useForm()

  const [roomModalVisible, setRoomModalVisible] = useState(false)
  const [blackoutModalVisible, setBlackoutModalVisible] = useState(false)
  const [editingRoom, setEditingRoom] = useState<RoomVO | null>(null)
  const [selectedRoomId, setSelectedRoomId] = useState<number | null>(null)

  const [dateRange, setDateRange] = useState<[Dayjs, Dayjs] | null>([
    dayjs().startOf('month'),
    dayjs().endOf('month'),
  ])
  const [stats, setStats] = useState<RoomUsageStatsVO>(mockUsageStats)

  const handleAddRoom = () => {
    setEditingRoom(null)
    roomForm.resetFields()
    roomForm.setFieldsValue({
      building: 'A座',
      floor: 1,
      capacity: 10,
      status: RoomStatus.AVAILABLE,
    })
    setRoomModalVisible(true)
  }

  const handleEditRoom = (room: RoomVO) => {
    setEditingRoom(room)
    roomForm.setFieldsValue({
      ...room,
    })
    setRoomModalVisible(true)
  }

  const handleSaveRoom = async () => {
    try {
      const values = await roomForm.validateFields()
      setLoading(true)

      setTimeout(() => {
        if (editingRoom) {
          setRooms((prev) =>
            prev.map((r) => (r.id === editingRoom.id ? { ...r, ...values, statusText: statusText[values.status] } : r))
          )
          message.success('会议室更新成功')
        } else {
          const newRoom: RoomVO = {
            id: Math.max(...rooms.map((r) => r.id)) + 1,
            ...values,
            images: [],
            statusText: statusText[values.status],
          }
          setRooms((prev) => [...prev, newRoom])
          message.success('会议室创建成功')
        }
        setRoomModalVisible(false)
        setLoading(false)
      }, 500)
    } catch (error) {
      console.error('Validation failed:', error)
    }
  }

  const handleDeleteRoom = (roomId: number) => {
    setLoading(true)
    setTimeout(() => {
      setRooms((prev) => prev.filter((r) => r.id !== roomId))
      message.success('会议室已删除')
      setLoading(false)
    }, 500)
  }

  const handleAddBlackout = (roomId: number) => {
    setSelectedRoomId(roomId)
    blackoutForm.resetFields()
    setBlackoutModalVisible(true)
  }

  const handleSaveBlackout = async () => {
    try {
      const values = await blackoutForm.validateFields()
      setLoading(true)

      setTimeout(() => {
        const newBlackout: BookingBlackout = {
          id: Math.max(...blackouts.map((b) => b.id), 0) + 1,
          roomId: selectedRoomId!,
          startTime: values.time[0].toISOString(),
          endTime: values.time[1].toISOString(),
          reason: values.reason,
        }
        setBlackouts((prev) => [...prev, newBlackout])
        message.success('不可预约时段设置成功')
        setBlackoutModalVisible(false)
        setLoading(false)
      }, 500)
    } catch (error) {
      console.error('Validation failed:', error)
    }
  }

  const handleDeleteBlackout = (blackoutId: number) => {
    setBlackouts((prev) => prev.filter((b) => b.id !== blackoutId))
    message.success('已取消该不可预约时段')
  }

  const handleExportStats = () => {
    setLoading(true)
    setTimeout(() => {
      message.success('数据导出中，请稍后...')
      setLoading(false)
    }, 1000)
  }

  const renderRoomTable = () => {
    const columns = [
      {
        title: '会议室名称',
        dataIndex: 'name',
        key: 'name',
        render: (name: string, record: RoomVO) => (
          <Space>
            <EnvironmentOutlined />
            <strong>{name}</strong>
            <Tag color={statusColors[record.status]}>{statusText[record.status]}</Tag>
          </Space>
        ),
      },
      {
        title: '位置',
        key: 'location',
        render: (_: any, record: RoomVO) => (
          <Space>
            <Tag>{record.building}</Tag>
            <Tag>{record.floor}F</Tag>
          </Space>
        ),
      },
      {
        title: '容量',
        dataIndex: 'capacity',
        key: 'capacity',
        render: (capacity: number) => (
          <Space>
            <TeamOutlined />
            {capacity} 人
          </Space>
        ),
      },
      {
        title: '设备',
        dataIndex: 'equipment',
        key: 'equipment',
        render: (equipment: string[]) => (
          <Space wrap>
            {equipment.map((eq) => (
              <Tag key={eq} size="small">
                {equipmentLabels[eq] || eq}
              </Tag>
            ))}
          </Space>
        ),
      },
      {
        title: '操作',
        key: 'actions',
        render: (_: any, record: RoomVO) => (
          <Space>
            <Button type="link" size="small" icon={<EditOutlined />} onClick={() => handleEditRoom(record)}>
              编辑
            </Button>
            <Button type="link" size="small" icon={<CalendarOutlined />} onClick={() => handleAddBlackout(record.id)}>
              不可预约时段
            </Button>
            <Popconfirm
              title="确定要删除这个会议室吗？"
              description="删除后将无法恢复"
              onConfirm={() => handleDeleteRoom(record.id)}
              okText="确定"
              cancelText="取消"
            >
              <Button type="link" danger size="small" icon={<DeleteOutlined />}>
                删除
              </Button>
            </Popconfirm>
          </Space>
        ),
      },
    ]

    return (
      <Card
        title="会议室管理"
        extra={
          <Button type="primary" icon={<PlusOutlined />} onClick={handleAddRoom}>
            添加会议室
          </Button>
        }
      >
        <Table columns={columns} dataSource={rooms} rowKey="id" loading={loading} />
      </Card>
    )
  }

  const renderBlackoutList = () => {
    const columns = [
      {
        title: '会议室',
        dataIndex: 'roomId',
        key: 'roomId',
        render: (roomId: number) => {
          const room = rooms.find((r) => r.id === roomId)
          return room ? room.name : `会议室 #${roomId}`
        },
      },
      {
        title: '开始时间',
        dataIndex: 'startTime',
        key: 'startTime',
        render: (time: string) => dayjs(time).format('YYYY-MM-DD HH:mm'),
      },
      {
        title: '结束时间',
        dataIndex: 'endTime',
        key: 'endTime',
        render: (time: string) => dayjs(time).format('YYYY-MM-DD HH:mm'),
      },
      {
        title: '原因',
        dataIndex: 'reason',
        key: 'reason',
        render: (reason: string) => (
          <Tag color="orange">
            <WarningOutlined /> {reason}
          </Tag>
        ),
      },
      {
        title: '操作',
        key: 'actions',
        render: (_: any, record: BookingBlackout) => (
          <Popconfirm
            title="确定要取消这个不可预约时段吗？"
            onConfirm={() => handleDeleteBlackout(record.id)}
            okText="确定"
            cancelText="取消"
          >
            <Button type="link" danger size="small">
              取消
            </Button>
          </Popconfirm>
        ),
      },
    ]

    return (
      <Card title="不可预约时段设置">
        <Table
          columns={columns}
          dataSource={blackouts}
          rowKey="id"
          locale={{ emptyText: '暂无不可预约时段' }}
        />
      </Card>
    )
  }

  const renderUsageStats = () => {
    const usageColumns = [
      {
        title: '会议室',
        dataIndex: 'roomName',
        key: 'roomName',
        render: (name: string, record: RoomUsage) => (
          <Space>
            <EnvironmentOutlined />
            {name}
          </Space>
        ),
      },
      {
        title: '已预约时长',
        dataIndex: 'bookedMinutes',
        key: 'bookedMinutes',
        render: (minutes: number) => `${Math.floor(minutes / 60)} 小时`,
      },
      {
        title: '可预约时长',
        dataIndex: 'totalMinutes',
        key: 'totalMinutes',
        render: (minutes: number) => `${Math.floor(minutes / 60)} 小时`,
      },
      {
        title: '使用率',
        dataIndex: 'usageRate',
        key: 'usageRate',
        render: (rate: number) => {
          const color = rate >= 80 ? '#cf1322' : rate >= 50 ? '#faad14' : '#3f8600'
          return (
            <Space>
              <div
                style={{
                  width: 100,
                  height: 8,
                  backgroundColor: '#f0f0f0',
                  borderRadius: 4,
                  overflow: 'hidden',
                }}
              >
                <div
                  style={{
                    width: `${rate}%`,
                    height: '100%',
                    backgroundColor: color,
                  }}
                />
              </div>
              <span style={{ color, fontWeight: 'bold' }}>{rate.toFixed(1)}%</span>
            </Space>
          )
        },
      },
    ]

    const peakHourChart = () => {
      const maxCount = Math.max(...Object.values(stats.peakHours), 1)
      const hours = Object.keys(stats.peakHours)
        .map(Number)
        .sort((a, b) => a - b)

      return (
        <div style={{ display: 'flex', alignItems: 'flex-end', height: 200, gap: 8 }}>
          {hours.map((hour) => {
            const count = stats.peakHours[hour]
            const height = (count / maxCount) * 150
            return (
              <div key={hour} style={{ flex: 1, textAlign: 'center' }}>
                <div
                  style={{
                    height: height,
                    backgroundColor: '#1890ff',
                    borderRadius: '4px 4px 0 0',
                    margin: '0 4px',
                    display: 'flex',
                    alignItems: 'flex-end',
                    justifyContent: 'center',
                    minHeight: 20,
                  }}
                >
                  {count > 0 && <span style={{ color: '#fff', fontSize: 12 }}>{count}</span>}
                </div>
                <div style={{ marginTop: 8, fontSize: 12, color: '#666' }}>{hour}:00</div>
              </div>
            )
          })}
        </div>
      )
    }

    return (
      <div>
        <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
          <Col xs={12} sm={6}>
            <Card>
              <Statistic
                title="会议室数量"
                value={rooms.length}
                prefix={<EnvironmentOutlined />}
                valueStyle={{ color: '#1890ff' }}
              />
            </Card>
          </Col>
          <Col xs={12} sm={6}>
            <Card>
              <Statistic
                title="平均使用率"
                value={
                  stats.roomUsages.reduce((sum, r) => sum + r.usageRate, 0) /
                  Math.max(stats.roomUsages.length, 1)
                }
                suffix="%"
                precision={1}
                prefix={<BarChartOutlined />}
                valueStyle={{ color: '#3f8600' }}
              />
            </Card>
          </Col>
          <Col xs={12} sm={6}>
            <Card>
              <Statistic
                title="平均会议时长"
                value={stats.avgMeetingDuration}
                suffix="分钟"
                prefix={<ClockCircleOutlined />}
              />
            </Card>
          </Col>
          <Col xs={12} sm={6}>
            <Card>
              <Statistic
                title="会议总数"
                value={stats.departmentRankings.reduce((sum, d) => sum + d.meetingCount, 0)}
                prefix={<CalendarOutlined />}
                valueStyle={{ color: '#722ed1' }}
              />
            </Card>
          </Col>
        </Row>

        <Row gutter={[16, 16]}>
          <Col xs={24} lg={16}>
            <Card
              title={
                <Space>
                  <BarChartOutlined />
                  各会议室使用率
                </Space>
              }
              extra={
                <Space>
                  <RangePicker
                    value={dateRange}
                    onChange={(dates) => setDateRange(dates as [Dayjs, Dayjs] | null)}
                  />
                  <Button type="primary" icon={<ExportOutlined />} onClick={handleExportStats} loading={loading}>
                    导出 Excel
                  </Button>
                </Space>
              }
            >
              <Table
                columns={usageColumns}
                dataSource={stats.roomUsages}
                rowKey="roomId"
                pagination={false}
              />
            </Card>
          </Col>
          <Col xs={24} lg={8}>
            <Card
              title={
                <Space>
                  <TeamOutlined />
                  部门会议量排名
                </Space>
              }
            >
              <List
                dataSource={stats.departmentRankings}
                renderItem={(dept, index) => (
                  <List.Item>
                    <List.Item.Meta
                      avatar={
                        <Badge
                          count={index + 1}
                          style={{
                            backgroundColor: index === 0 ? '#faad14' : index === 1 ? '#bfbfbf' : '#d9d9d9',
                          }}
                        />
                      }
                      title={dept.department}
                      description={`${dept.meetingCount} 次会议`}
                    />
                  </List.Item>
                )}
              />
            </Card>
          </Col>
        </Row>

        <Row gutter={[16, 16]} style={{ marginTop: 16 }}>
          <Col xs={24}>
            <Card
              title={
                <Space>
                  <ClockCircleOutlined />
                  高峰时段分布
                </Space>
              }
            >
              {peakHourChart()}
            </Card>
          </Col>
        </Row>
      </div>
    )
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">管理后台</h1>
        <p style={{ color: '#666', marginTop: 8 }}>会议室管理、不可预约时段设置和预约统计</p>
      </div>

      <Tabs
        activeKey={activeTab}
        onChange={setActiveTab}
        items={[
          {
            key: 'rooms',
            label: (
              <Space>
                <EnvironmentOutlined />
                会议室管理
              </Space>
            ),
            children: (
              <Space direction="vertical" size="large" style={{ width: '100%' }}>
                {renderRoomTable()}
                {renderBlackoutList()}
              </Space>
            ),
          },
          {
            key: 'stats',
            label: (
              <Space>
                <BarChartOutlined />
                预约统计
              </Space>
            ),
            children: renderUsageStats(),
          },
        ]}
      />

      <Modal
        title={
          <Space>
            <PlusOutlined />
            {editingRoom ? '编辑会议室' : '添加会议室'}
          </Space>
        }
        open={roomModalVisible}
        onCancel={() => setRoomModalVisible(false)}
        width={600}
        footer={[
          <Button key="cancel" onClick={() => setRoomModalVisible(false)}>
            取消
          </Button>,
          <Button key="save" type="primary" onClick={handleSaveRoom} loading={loading}>
            保存
          </Button>,
        ]}
      >
        <Form form={roomForm} layout="vertical">
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="name"
                label="会议室名称"
                rules={[{ required: true, message: '请输入会议室名称' }]}
              >
                <Input placeholder="例如：会议室A-101" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="building" label="楼宇" rules={[{ required: true, message: '请选择楼宇' }]}>
                <Select options={buildingOptions} />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item name="floor" label="楼层" rules={[{ required: true, message: '请输入楼层' }]}>
                <InputNumber min={1} max={50} style={{ width: '100%' }} placeholder="例如：1" />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="capacity" label="容量（人）" rules={[{ required: true, message: '请输入容量' }]}>
                <InputNumber min={1} max={200} style={{ width: '100%' }} placeholder="例如：10" />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item name="equipment" label="设备配置">
            <Checkbox.Group options={equipmentOptions} />
          </Form.Item>

          <Form.Item name="status" label="状态" rules={[{ required: true, message: '请选择状态' }]}>
            <Select options={statusOptions} />
          </Form.Item>
        </Form>
      </Modal>

      <Modal
        title={
          <Space>
            <WarningOutlined />
            设置不可预约时段
          </Space>
        }
        open={blackoutModalVisible}
        onCancel={() => setBlackoutModalVisible(false)}
        width={500}
        footer={[
          <Button key="cancel" onClick={() => setBlackoutModalVisible(false)}>
            取消
          </Button>,
          <Button key="save" type="primary" onClick={handleSaveBlackout} loading={loading}>
            确认设置
          </Button>,
        ]}
      >
        <Form form={blackoutForm} layout="vertical">
          <Form.Item
            name="time"
            label="不可预约时段"
            rules={[{ required: true, message: '请选择时间段' }]}
          >
            <RangePicker
              showTime={{ format: 'HH:mm' }}
              format="YYYY-MM-DD HH:mm"
              style={{ width: '100%' }}
            />
          </Form.Item>

          <Form.Item
            name="reason"
            label="原因"
            rules={[{ required: true, message: '请输入原因' }]}
          >
            <TextArea rows={3} placeholder="例如：设备维护、高层会议专用等" />
          </Form.Item>

          <Card size="small" type="inner" title="说明">
            <ul style={{ margin: 0, paddingLeft: 20 }}>
              <li>设置后，该时段将无法被预约</li>
              <li>已存在的预约不受影响</li>
              <li>设备维护完成后请及时取消设置</li>
            </ul>
          </Card>
        </Form>
      </Modal>
    </div>
  )
}

export default AdminPage
