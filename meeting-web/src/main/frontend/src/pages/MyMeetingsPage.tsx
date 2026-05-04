import React, { useState, useEffect } from 'react'
import {
  Card,
  List,
  Tag,
  Button,
  Modal,
  Tabs,
  Badge,
  Timeline,
  Empty,
  message,
  Space,
  Popconfirm,
  Descriptions,
  Divider,
} from 'antd'
import {
  CalendarOutlined,
  ClockCircleOutlined,
  EnvironmentOutlined,
  UserOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  DeleteOutlined,
  InfoCircleOutlined,
  TeamOutlined,
} from '@ant-design/icons'
import dayjs from 'dayjs'
import type { BookingVO, UserVO } from '../types'
import { BookingStatus, AttendeeStatus } from '../types'

const { TabPane } = Tabs

const statusColors: Record<string, string> = {
  [BookingStatus.CONFIRMED]: 'blue',
  [BookingStatus.PENDING]: 'orange',
  [BookingStatus.CANCELLED]: 'red',
  [BookingStatus.COMPLETED]: 'green',
  [BookingStatus.NO_SHOW]: 'red',
}

const statusText: Record<string, string> = {
  [BookingStatus.CONFIRMED]: '已确认',
  [BookingStatus.PENDING]: '待确认',
  [BookingStatus.CANCELLED]: '已取消',
  [BookingStatus.COMPLETED]: '已完成',
  [BookingStatus.NO_SHOW]: '未出席',
}

const attendeeStatusColors: Record<string, string> = {
  [AttendeeStatus.PENDING]: 'orange',
  [AttendeeStatus.ACCEPTED]: 'green',
  [AttendeeStatus.DECLINED]: 'red',
  [AttendeeStatus.CHECKED_IN]: 'blue',
}

const attendeeStatusText: Record<string, string> = {
  [AttendeeStatus.PENDING]: '待回复',
  [AttendeeStatus.ACCEPTED]: '已接受',
  [AttendeeStatus.DECLINED]: '已拒绝',
  [AttendeeStatus.CHECKED_IN]: '已签到',
}

const mockBookings: BookingVO[] = [
  {
    id: 1,
    roomId: 1,
    roomName: '会议室A-101',
    organizerId: 1,
    organizerName: '张三',
    title: '产品需求评审会议',
    description: '讨论新版本功能需求和技术实现方案',
    meetingType: 'REGULAR' as any,
    startTime: dayjs().add(2, 'hour').toISOString(),
    endTime: dayjs().add(4, 'hour').toISOString(),
    attendeeCount: 5,
    status: BookingStatus.CONFIRMED as any,
    checkInCode: '123456',
    isRecurring: false,
    attendees: [
      { id: 1, name: '张三', department: '技术部', email: '', attendeeStatus: AttendeeStatus.ACCEPTED as any },
      { id: 2, name: '李四', department: '产品部', email: '', attendeeStatus: AttendeeStatus.PENDING as any },
      { id: 3, name: '王五', department: '技术部', email: '', attendeeStatus: AttendeeStatus.ACCEPTED as any },
    ],
  },
  {
    id: 2,
    roomId: 2,
    roomName: '会议室B-201',
    organizerId: 1,
    organizerName: '张三',
    title: '技术架构周例会',
    description: '每周项目进度汇报和技术问题讨论',
    meetingType: 'REGULAR' as any,
    startTime: dayjs().add(1, 'day').add(10, 'hour').toISOString(),
    endTime: dayjs().add(1, 'day').add(12, 'hour').toISOString(),
    attendeeCount: 8,
    status: BookingStatus.CONFIRMED as any,
    isRecurring: true,
    attendees: [
      { id: 1, name: '张三', department: '技术部', email: '', attendeeStatus: AttendeeStatus.ACCEPTED as any },
      { id: 4, name: '赵六', department: '市场部', email: '', attendeeStatus: AttendeeStatus.DECLINED as any },
      { id: 5, name: '钱七', department: '人事部', email: '', attendeeStatus: AttendeeStatus.PENDING as any },
    ],
  },
  {
    id: 3,
    roomId: 1,
    roomName: '会议室A-101',
    organizerId: 2,
    organizerName: '李四',
    title: '项目复盘会议',
    description: '项目完成后的经验总结和改进措施',
    meetingType: 'REGULAR' as any,
    startTime: dayjs().subtract(1, 'day').add(14, 'hour').toISOString(),
    endTime: dayjs().subtract(1, 'day').add(16, 'hour').toISOString(),
    attendeeCount: 6,
    status: BookingStatus.COMPLETED as any,
    isRecurring: false,
  },
]

const MyMeetingsPage: React.FC = () => {
  const [bookings, setBookings] = useState<BookingVO[]>(mockBookings)
  const [activeTab, setActiveTab] = useState('all')
  const [detailModalVisible, setDetailModalVisible] = useState(false)
  const [selectedBooking, setSelectedBooking] = useState<BookingVO | null>(null)
  const [loading, setLoading] = useState(false)

  useEffect(() => {
    setBookings(mockBookings)
  }, [])

  const filteredBookings = bookings.filter((b) => {
    switch (activeTab) {
      case 'today':
        return dayjs(b.startTime).isToday()
      case 'upcoming':
        return dayjs(b.startTime).isAfter(dayjs()) && b.status === BookingStatus.CONFIRMED
      case 'past':
        return dayjs(b.startTime).isBefore(dayjs())
      case 'all':
      default:
        return true
    }
  })

  const handleViewDetail = (booking: BookingVO) => {
    setSelectedBooking(booking)
    setDetailModalVisible(true)
  }

  const handleCancelBooking = (bookingId: number) => {
    setLoading(true)
    setTimeout(() => {
      setBookings((prev) =>
        prev.map((b) =>
          b.id === bookingId ? { ...b, status: BookingStatus.CANCELLED as any } : b
        )
      )
      message.success('预约已取消')
      setLoading(false)
      setDetailModalVisible(false)
    }, 500)
  }

  const handleRespond = (bookingId: number, userId: number, accept: boolean) => {
    setBookings((prev) =>
      prev.map((booking) => {
        if (booking.id === bookingId && booking.attendees) {
          return {
            ...booking,
            attendees: booking.attendees.map((attendee) =>
              attendee.id === userId
                ? {
                    ...attendee,
                    attendeeStatus: accept
                      ? (AttendeeStatus.ACCEPTED as any)
                      : (AttendeeStatus.DECLINED as any),
                  }
                : attendee
            ),
          }
        }
        return booking
      })
    )
    message.success(accept ? '已接受邀请' : '已拒绝邀请')
  }

  const renderMeetingItem = (booking: BookingVO) => {
    const startTime = dayjs(booking.startTime)
    const endTime = dayjs(booking.endTime)
    const isToday = startTime.isToday()
    const isUpcoming = startTime.isAfter(dayjs())
    const canCancel = isUpcoming && booking.status === BookingStatus.CONFIRMED

    return (
      <List.Item
        key={booking.id}
        actions={[
          <Button type="link" onClick={() => handleViewDetail(booking)}>
            详情
          </Button>,
          canCancel && (
            <Popconfirm
              title="确定要取消这个预约吗？"
              description="会议开始前1小时可取消"
              onConfirm={() => handleCancelBooking(booking.id)}
              okText="确定"
              cancelText="取消"
            >
              <Button type="link" danger>
                取消
              </Button>
            </Popconfirm>
          ),
        ].filter(Boolean)}
      >
        <List.Item.Meta
          avatar={
            <Badge
              status={
                booking.status === BookingStatus.CONFIRMED
                  ? 'processing'
                  : booking.status === BookingStatus.COMPLETED
                  ? 'success'
                  : 'default'
              }
            />
          }
          title={
            <Space>
              <span style={{ fontSize: 16, fontWeight: 500 }}>{booking.title}</span>
              {booking.isRecurring && <Tag color="purple">周期性</Tag>}
              {isToday && <Tag color="green">今日</Tag>}
              <Tag color={statusColors[booking.status]}>{statusText[booking.status]}</Tag>
            </Space>
          }
          description={
            <Space direction="vertical" size="small" style={{ width: '100%' }}>
              <Space>
                <EnvironmentOutlined />
                {booking.roomName}
              </Space>
              <Space>
                <CalendarOutlined />
                {startTime.format('YYYY-MM-DD')}
              </Space>
              <Space>
                <ClockCircleOutlined />
                {startTime.format('HH:mm')} - {endTime.format('HH:mm')}
              </Space>
              <Space>
                <UserOutlined />
                组织者: {booking.organizerName}
              </Space>
              <Space>
                <TeamOutlined />
                {booking.attendeeCount} 人参会
              </Space>
            </Space>
          }
        />
      </List.Item>
    )
  }

  const renderTodayTimeline = () => {
    const todayBookings = bookings.filter((b) => dayjs(b.startTime).isToday())
    
    if (todayBookings.length === 0) {
      return <Empty description="今日暂无会议" />
    }

    return (
      <Timeline>
        {todayBookings
          .sort((a, b) => dayjs(a.startTime).valueOf() - dayjs(b.startTime).valueOf())
          .map((booking) => {
            const startTime = dayjs(booking.startTime)
            const isActive = startTime.isBefore(dayjs()) && dayjs(booking.endTime).isAfter(dayjs())
            const isPast = dayjs(booking.endTime).isBefore(dayjs())

            return (
              <Timeline.Item
                key={booking.id}
                color={isActive ? 'blue' : isPast ? 'green' : 'gray'}
                dot={isActive ? <ClockCircleOutlined style={{ fontSize: 16 }} /> : undefined}
              >
                <Space direction="vertical" size="small">
                  <Space>
                    <strong>{booking.title}</strong>
                    <Tag color={statusColors[booking.status]}>{statusText[booking.status]}</Tag>
                    {booking.checkInCode && (
                      <Tag color="blue">签到码: {booking.checkInCode}</Tag>
                    )}
                  </Space>
                  <Space>
                    <ClockCircleOutlined />
                    {startTime.format('HH:mm')} - {dayjs(booking.endTime).format('HH:mm')}
                  </Space>
                  <Space>
                    <EnvironmentOutlined />
                    {booking.roomName}
                  </Space>
                </Space>
              </Timeline.Item>
            )
          })}
      </Timeline>
    )
  }

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">我的会议</h1>
        <p style={{ color: '#666', marginTop: 8 }}>查看和管理您的所有会议预约</p>
      </div>

      <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
        <Col xs={12} sm={6}>
          <Card>
            <div className="stats-card">
              <div className="stats-value">
                {bookings.filter((b) => dayjs(b.startTime).isToday()).length}
              </div>
              <div className="stats-label">今日会议</div>
            </div>
          </Card>
        </Col>
        <Col xs={12} sm={6}>
          <Card>
            <div className="stats-card">
              <div className="stats-value">
                {
                  bookings.filter(
                    (b) => dayjs(b.startTime).isAfter(dayjs()) && b.status === BookingStatus.CONFIRMED
                  ).length
                }
              </div>
              <div className="stats-label">即将到来</div>
            </div>
          </Card>
        </Col>
        <Col xs={12} sm={6}>
          <Card>
            <div className="stats-card">
              <div className="stats-value">
                {
                  bookings.filter(
                    (b) => b.attendees?.some((a) => a.attendeeStatus === AttendeeStatus.PENDING)
                  ).length
                }
              </div>
              <div className="stats-label">待回复</div>
            </div>
          </Card>
        </Col>
        <Col xs={12} sm={6}>
          <Card>
            <div className="stats-card">
              <div className="stats-value">
                {bookings.filter((b) => b.status === BookingStatus.COMPLETED).length}
              </div>
              <div className="stats-label">已完成</div>
            </div>
          </Card>
        </Col>
      </Row>

      <Card>
        <Tabs
          activeKey={activeTab}
          onChange={setActiveTab}
          items={[
            {
              key: 'today',
              label: '今日会议',
              children: renderTodayTimeline(),
            },
            {
              key: 'upcoming',
              label: '即将到来',
              children: (
                <List
                  dataSource={filteredBookings}
                  renderItem={renderMeetingItem}
                  locale={{ emptyText: '暂无即将到来的会议' }}
                />
              ),
            },
            {
              key: 'all',
              label: '全部',
              children: (
                <List
                  dataSource={filteredBookings}
                  renderItem={renderMeetingItem}
                  locale={{ emptyText: '暂无会议' }}
                />
              ),
            },
            {
              key: 'past',
              label: '历史',
              children: (
                <List
                  dataSource={filteredBookings}
                  renderItem={renderMeetingItem}
                  locale={{ emptyText: '暂无历史会议' }}
                />
              ),
            },
          ]}
        />
      </Card>

      <Modal
        title={
          <Space>
            <InfoCircleOutlined />
            会议详情
          </Space>
        }
        open={detailModalVisible}
        onCancel={() => setDetailModalVisible(false)}
        width={700}
        footer={[
          <Button key="close" onClick={() => setDetailModalVisible(false)}>
            关闭
          </Button>,
        ]}
      >
        {selectedBooking && (
          <div>
            <Descriptions bordered column={2}>
              <Descriptions.Item label="会议标题" span={2}>
                <Space>
                  <strong style={{ fontSize: 18 }}>{selectedBooking.title}</strong>
                  {selectedBooking.isRecurring && <Tag color="purple">周期性会议</Tag>}
                  <Tag color={statusColors[selectedBooking.status]}>
                    {statusText[selectedBooking.status]}
                  </Tag>
                </Space>
              </Descriptions.Item>
              <Descriptions.Item label="会议室">{selectedBooking.roomName}</Descriptions.Item>
              <Descriptions.Item label="组织者">{selectedBooking.organizerName}</Descriptions.Item>
              <Descriptions.Item label="日期">
                {dayjs(selectedBooking.startTime).format('YYYY-MM-DD')}
              </Descriptions.Item>
              <Descriptions.Item label="时间">
                {dayjs(selectedBooking.startTime).format('HH:mm')} -{' '}
                {dayjs(selectedBooking.endTime).format('HH:mm')}
              </Descriptions.Item>
              {selectedBooking.checkInCode && (
                <Descriptions.Item label="签到码" span={2}>
                  <div className="checkin-code">{selectedBooking.checkInCode}</div>
                </Descriptions.Item>
              )}
              <Descriptions.Item label="会议描述" span={2}>
                {selectedBooking.description || '无'}
              </Descriptions.Item>
            </Descriptions>

            {selectedBooking.attendees && selectedBooking.attendees.length > 0 && (
              <>
                <Divider />
                <h3 style={{ marginBottom: 16 }}>
                  <TeamOutlined /> 参会人员 ({selectedBooking.attendees.length} 人)
                </h3>
                <List
                  dataSource={selectedBooking.attendees}
                  renderItem={(attendee: UserVO) => (
                    <List.Item
                      actions={
                        attendee.attendeeStatus === AttendeeStatus.PENDING
                          ? [
                              <Button
                                type="link"
                                onClick={() =>
                                  handleRespond(selectedBooking.id, attendee.id, true)
                                }
                              >
                                接受
                              </Button>,
                              <Button
                                type="link"
                                danger
                                onClick={() =>
                                  handleRespond(selectedBooking.id, attendee.id, false)
                                }
                              >
                                拒绝
                              </Button>,
                            ]
                          : []
                      }
                    >
                      <List.Item.Meta
                        avatar={<Badge count={attendee.attendeeStatus === AttendeeStatus.CHECKED_IN ? 1 : 0} />}
                        title={
                          <Space>
                            <UserOutlined />
                            {attendee.name}
                            <Tag color={attendeeStatusColors[attendee.attendeeStatus!]}>
                              {attendeeStatusText[attendee.attendeeStatus!]}
                            </Tag>
                            {attendee.checkInAt && (
                              <Tag color="blue">
                                签到时间: {dayjs(attendee.checkInAt).format('HH:mm')}
                              </Tag>
                            )}
                          </Space>
                        }
                        description={attendee.department}
                      />
                    </List.Item>
                  )}
                />
              </>
            )}
          </div>
        )}
      </Modal>
    </div>
  )
}

export default MyMeetingsPage
