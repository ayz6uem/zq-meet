import React, { useState, useEffect } from 'react'
import {
  Card,
  Row,
  Col,
  Tag,
  Button,
  Modal,
  Form,
  Input,
  Select,
  DatePicker,
  TimePicker,
  Checkbox,
  Tabs,
  message,
  Space,
  Divider,
  List,
} from 'antd'
import {
  CalendarOutlined,
  UserOutlined,
  EnvironmentOutlined,
  TeamOutlined,
  VideoCameraOutlined,
  SoundOutlined,
  FileTextOutlined,
} from '@ant-design/icons'
import dayjs from 'dayjs'
import type { Dayjs } from 'dayjs'
import type { RoomVO, BookingVO, ConflictInfoVO } from '../types'
import { MeetingType } from '../types'

const { RangePicker } = DatePicker
const { TextArea } = Input
const { TabPane } = Tabs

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
    status: 'AVAILABLE' as any,
    statusText: '可用',
  },
  {
    id: 5,
    name: '会议室B-202',
    building: 'B座',
    floor: 2,
    capacity: 8,
    equipment: ['WHITEBOARD'],
    images: [],
    status: 'MAINTENANCE' as any,
    statusText: '维护中',
  },
]

const mockUsers = [
  { id: 1, name: '张三', department: '技术部' },
  { id: 2, name: '李四', department: '产品部' },
  { id: 3, name: '王五', department: '技术部' },
  { id: 4, name: '赵六', department: '市场部' },
  { id: 5, name: '钱七', department: '人事部' },
]

const equipmentLabels: Record<string, string> = {
  PROJECTOR: '投影仪',
  WHITEBOARD: '白板',
  VIDEO_CONF: '视频会议',
  SPEAKER: '音响',
}

const meetingTypeOptions = [
  { label: '日常会议', value: MeetingType.REGULAR },
  { label: '培训', value: MeetingType.TRAINING },
  { label: '面试', value: MeetingType.INTERVIEW },
  { label: '客户会议', value: MeetingType.CLIENT },
  { label: '其他', value: MeetingType.OTHER },
]

const weekDayOptions = [
  { label: '周一', value: 1 },
  { label: '周二', value: 2 },
  { label: '周三', value: 3 },
  { label: '周四', value: 4 },
  { label: '周五', value: 5 },
  { label: '周六', value: 6 },
  { label: '周日', value: 7 },
]

const RoomBookingPage: React.FC = () => {
  const [rooms] = useState<RoomVO[]>(mockRooms)
  const [isBookingModalOpen, setIsBookingModalOpen] = useState(false)
  const [selectedRoom, setSelectedRoom] = useState<RoomVO | null>(null)
  const [selectedDate, setSelectedDate] = useState<Dayjs>(dayjs())
  const [form] = Form.useForm()
  const [conflicts, setConflicts] = useState<ConflictInfoVO[]>([])
  const [isRecurring, setIsRecurring] = useState(false)
  const [activeTab, setActiveTab] = useState('list')
  const [loading, setLoading] = useState(false)
  const [todayBookings, setTodayBookings] = useState<BookingVO[]>([])

  useEffect(() => {
    const mockBookings: BookingVO[] = [
      {
        id: 1,
        roomId: 1,
        roomName: '会议室A-101',
        organizerId: 1,
        organizerName: '张三',
        title: '产品需求评审',
        description: '讨论新版本需求',
        meetingType: MeetingType.REGULAR,
        startTime: dayjs().startOf('day').add(10, 'hour').toISOString(),
        endTime: dayjs().startOf('day').add(11, 'hour').toISOString(),
        attendeeCount: 5,
        status: 'CONFIRMED' as any,
      },
      {
        id: 2,
        roomId: 2,
        roomName: '会议室B-201',
        organizerId: 2,
        organizerName: '李四',
        title: '技术架构讨论',
        description: '讨论系统架构设计',
        meetingType: MeetingType.REGULAR,
        startTime: dayjs().startOf('day').add(14, 'hour').toISOString(),
        endTime: dayjs().startOf('day').add(16, 'hour').toISOString(),
        attendeeCount: 8,
        status: 'CONFIRMED' as any,
      },
    ]
    setTodayBookings(mockBookings)
  }, [])

  const handleBookRoom = (room: RoomVO) => {
    setSelectedRoom(room)
    form.resetFields()
    setIsRecurring(false)
    setConflicts([])
    setIsBookingModalOpen(true)
  }

  const handleCheckConflict = async () => {
    const values = await form.validateFields(['roomId', 'startTime', 'endTime'])
    
    setLoading(true)
    setTimeout(() => {
      const hour = dayjs(values.startTime).hour()
      if (hour >= 10 && hour < 12) {
        setConflicts([
          {
            bookingId: 99,
            title: '项目周例会',
            startTime: dayjs().startOf('day').add(10, 'hour').toISOString(),
            endTime: dayjs().startOf('day').add(12, 'hour').toISOString(),
            organizerName: '张三',
            conflictDescription: '与会议 "项目周例会" 冲突 (10:00 - 12:00)',
          },
        ])
        message.warning('检测到时间冲突')
      } else {
        setConflicts([])
        message.success('该时间段可用')
      }
      setLoading(false)
    }, 500)
  }

  const handleSubmitBooking = async () => {
    try {
      await form.validateFields()
      setLoading(true)
      
      setTimeout(() => {
        message.success('预约成功！')
        setIsBookingModalOpen(false)
        setLoading(false)
      }, 1000)
    } catch (error) {
      console.error('Validation failed:', error)
    }
  }

  const renderEquipmentTags = (equipment: string[]) => {
    return equipment.map((eq) => (
      <Tag key={eq} size="small" className="tag-equipment">
        {equipmentLabels[eq] || eq}
      </Tag>
    ))
  }

  const renderRoomCard = (room: RoomVO) => {
    const isDisabled = room.status !== 'AVAILABLE'
    
    return (
      <Col xs={24} sm={12} lg={8} key={room.id}>
        <Card
          className="room-card"
          hoverable={!isDisabled}
          title={
            <Space>
              <EnvironmentOutlined />
              {room.name}
              {isDisabled && (
                <Tag color="orange">{room.statusText}</Tag>
              )}
            </Space>
          }
          actions={[
            <Button
              type="primary"
              disabled={isDisabled}
              onClick={() => handleBookRoom(room)}
            >
              预约
            </Button>,
            <Button onClick={() => { setActiveTab('timeline'); setSelectedRoom(room) }}>
              查看时间表
            </Button>,
          ]}
        >
          <List.Item.Meta
            description={
              <Space direction="vertical" size="small" style={{ width: '100%' }}>
                <div>
                  <TeamOutlined style={{ marginRight: 8 }} />
                  容量: {room.capacity} 人
                </div>
                <div>
                  <EnvironmentOutlined style={{ marginRight: 8 }} />
                  {room.building} / {room.floor}F
                </div>
                <div style={{ marginTop: 8 }}>
                  {renderEquipmentTags(room.equipment)}
                </div>
              </Space>
            }
          />
        </Card>
      </Col>
    )
  }

  const renderTimelineView = () => {
    const hours = Array.from({ length: 14 }, (_, i) => i + 8)

    return (
      <div className="booking-timeline">
        <div className="availability-legend">
          <div className="legend-item">
            <div className="legend-color available"></div>
            <span>可预约</span>
          </div>
          <div className="legend-item">
            <div className="legend-color booked"></div>
            <span>已预约</span>
          </div>
        </div>

        <div
          className="timeline-grid"
          style={{
            gridTemplateColumns: `120px repeat(${hours.length}, 80px)`,
          }}
        >
          <div className="timeline-room" style={{ fontWeight: 'bold' }}>
            会议室 / 时间
          </div>
          {hours.map((hour) => (
            <div key={hour} className="time-column" style={{ fontWeight: 'bold' }}>
              {hour}:00
            </div>
          ))}

          {rooms.slice(0, 4).map((room) => (
            <React.Fragment key={room.id}>
              <div className="timeline-room">{room.name}</div>
              {hours.map((hour) => {
                const isBooked =
                  (room.id === 1 && hour >= 10 && hour < 12) ||
                  (room.id === 2 && hour >= 14 && hour < 16)
                const bookingTitle =
                  room.id === 1 && hour >= 10 && hour < 12
                    ? '项目周例会'
                    : room.id === 2 && hour >= 14 && hour < 16
                    ? '技术架构讨论'
                    : ''

                return (
                  <div
                    key={hour}
                    className="timeline-cell"
                    style={{
                      cursor: isBooked ? 'not-allowed' : 'pointer',
                    }}
                    onClick={() => {
                      if (!isBooked) {
                        handleBookRoom(room)
                        form.setFieldsValue({
                          startTime: dayjs()
                            .startOf('day')
                            .add(hour, 'hour'),
                          endTime: dayjs()
                            .startOf('day')
                            .add(hour + 1, 'hour'),
                        })
                      }
                    }}
                  >
                    {isBooked && hour === (room.id === 1 ? 10 : 14) && (
                      <div
                        className="timeline-slot booked"
                        style={{
                          left: '2px',
                          right: '2px',
                        }}
                      >
                        {bookingTitle}
                      </div>
                    )}
                  </div>
                )
              })}
            </React.Fragment>
          ))}
        </div>
      </div>
    )
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">会议室预约</h1>
        <p style={{ color: '#666', marginTop: 8 }}>选择会议室并预约时间段</p>
      </div>

      <Tabs
        activeKey={activeTab}
        onChange={setActiveTab}
        items={[
          {
            key: 'list',
            label: '会议室列表',
            children: (
              <>
                <Row gutter={[16, 16]}>
                  {rooms.map(renderRoomCard)}
                </Row>
              </>
            ),
          },
          {
            key: 'timeline',
            label: '时间轴视图',
            children: (
              <>
                <Space style={{ marginBottom: 16 }}>
                  <DatePicker
                    value={selectedDate}
                    onChange={setSelectedDate}
                    allowClear={false}
                  />
                  <Select
                    style={{ width: 200 }}
                    placeholder="选择会议室"
                    defaultValue="all"
                    options={[
                      { label: '全部会议室', value: 'all' },
                      ...rooms.map((r) => ({ label: r.name, value: r.id })),
                    ]}
                  />
                </Space>
                {renderTimelineView()}
              </>
            ),
          },
        ]}
      />

      <Modal
        title={
          <Space>
            <CalendarOutlined />
            预约会议室 - {selectedRoom?.name}
          </Space>
        }
        open={isBookingModalOpen}
        onCancel={() => setIsBookingModalOpen(false)}
        width={700}
        footer={[
          <Button key="cancel" onClick={() => setIsBookingModalOpen(false)}>
            取消
          </Button>,
          <Button key="check" onClick={handleCheckConflict} loading={loading}>
            检查冲突
          </Button>,
          <Button
            key="submit"
            type="primary"
            onClick={handleSubmitBooking}
            loading={loading}
            disabled={conflicts.length > 0}
          >
            确认预约
          </Button>,
        ]}
      >
        <Form
          form={form}
          layout="vertical"
          initialValues={{
            roomId: selectedRoom?.id,
            meetingType: MeetingType.REGULAR,
            startTime: dayjs().startOf('day').add(10, 'hour'),
            endTime: dayjs().startOf('day').add(11, 'hour'),
          }}
        >
          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="title"
                label="会议标题"
                rules={[{ required: true, message: '请输入会议标题' }]}
              >
                <Input placeholder="请输入会议标题" prefix={<FileTextOutlined />} />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item name="meetingType" label="会议类型">
                <Select options={meetingTypeOptions} />
              </Form.Item>
            </Col>
          </Row>

          <Row gutter={16}>
            <Col span={12}>
              <Form.Item
                name="startTime"
                label="开始时间"
                rules={[{ required: true, message: '请选择开始时间' }]}
              >
                <DatePicker
                  showTime={{ format: 'HH:mm' }}
                  format="YYYY-MM-DD HH:mm"
                  style={{ width: '100%' }}
                  placeholder="选择开始时间"
                />
              </Form.Item>
            </Col>
            <Col span={12}>
              <Form.Item
                name="endTime"
                label="结束时间"
                rules={[{ required: true, message: '请选择结束时间' }]}
              >
                <DatePicker
                  showTime={{ format: 'HH:mm' }}
                  format="YYYY-MM-DD HH:mm"
                  style={{ width: '100%' }}
                  placeholder="选择结束时间"
                />
              </Form.Item>
            </Col>
          </Row>

          <Form.Item name="description" label="会议描述">
            <TextArea rows={3} placeholder="请输入会议描述（可选）" />
          </Form.Item>

          <Form.Item
            name="attendeeIds"
            label="参会人员"
            rules={[{ required: true, message: '请选择参会人员' }]}
          >
            <Select
              mode="multiple"
              placeholder="搜索并选择参会人员"
              optionFilterProp="children"
              filterOption={(input, option) =>
                (option?.label ?? '').toLowerCase().includes(input.toLowerCase())
              }
              options={mockUsers.map((u) => ({
                value: u.id,
                label: `${u.name} (${u.department})`,
              }))}
            />
          </Form.Item>

          <Divider />

          <Checkbox checked={isRecurring} onChange={(e) => setIsRecurring(e.target.checked)}>
            设置为周期性会议
          </Checkbox>

          {isRecurring && (
            <Card size="small" style={{ marginTop: 16 }}>
              <Row gutter={16}>
                <Col span={12}>
                  <Form.Item label="重复频率" name={['recurringRule', 'frequency']}>
                    <Select
                      options={[
                        { label: '每周', value: 'WEEKLY' },
                        { label: '每两周', value: 'BIWEEKLY' },
                      ]}
                      defaultValue="WEEKLY"
                    />
                  </Form.Item>
                </Col>
                <Col span={12}>
                  <Form.Item
                    label="结束日期"
                    name={['recurringRule', 'endDate']}
                    rules={[{ required: isRecurring, message: '请选择结束日期' }]}
                  >
                    <DatePicker style={{ width: '100%' }} placeholder="选择重复结束日期" />
                  </Form.Item>
                </Col>
              </Row>
              <Form.Item
                label="重复日期"
                name={['recurringRule', 'weekDays']}
                rules={[{ required: isRecurring, message: '请选择重复日期' }]}
              >
                <Checkbox.Group options={weekDayOptions} />
              </Form.Item>
            </Card>
          )}

          {conflicts.length > 0 && (
            <div className="conflict-indicator" style={{ marginTop: 16 }}>
              <div style={{ fontWeight: 'bold', marginBottom: 8 }}>检测到以下时间冲突：</div>
              {conflicts.map((c) => (
                <div key={c.bookingId} style={{ marginTop: 4 }}>
                  {c.conflictDescription} - {c.organizerName}
                </div>
              ))}
            </div>
          )}
        </Form>
      </Modal>
    </div>
  )
}

export default RoomBookingPage
