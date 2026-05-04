import React, { useState, useEffect } from 'react'
import {
  Card,
  Form,
  Input,
  Button,
  Select,
  Table,
  Statistic,
  Row,
  Col,
  Tabs,
  Modal,
  message,
  Tag,
  Space,
  Divider,
  Empty,
  List,
  Badge,
} from 'antd'
import {
  QrcodeOutlined,
  ClockCircleOutlined,
  EnvironmentOutlined,
  UserOutlined,
  CheckCircleOutlined,
  CloseCircleOutlined,
  TeamOutlined,
  ReloadOutlined,
} from '@ant-design/icons'
import dayjs from 'dayjs'
import type { BookingVO, CheckInStatsVO, UserVO } from '../types'
import { BookingStatus, AttendeeStatus, CheckInMethod } from '../types'

const { TabPane } = Tabs

const mockUpcomingBookings: BookingVO[] = [
  {
    id: 1,
    roomId: 1,
    roomName: '会议室A-101',
    organizerId: 1,
    organizerName: '张三',
    title: '产品需求评审会议',
    description: '讨论新版本功能需求',
    meetingType: 'REGULAR' as any,
    startTime: dayjs().add(30, 'minute').toISOString(),
    endTime: dayjs().add(2, 'hour').toISOString(),
    attendeeCount: 5,
    status: BookingStatus.CONFIRMED as any,
    checkInCode: '123456',
    attendees: [
      { id: 1, name: '张三', department: '技术部', email: '', attendeeStatus: AttendeeStatus.CHECKED_IN as any, checkInAt: dayjs().subtract(5, 'minute').toISOString() },
      { id: 2, name: '李四', department: '产品部', email: '', attendeeStatus: AttendeeStatus.ACCEPTED as any },
      { id: 3, name: '王五', department: '技术部', email: '', attendeeStatus: AttendeeStatus.ACCEPTED as any },
      { id: 4, name: '赵六', department: '市场部', email: '', attendeeStatus: AttendeeStatus.DECLINED as any },
    ],
  },
  {
    id: 2,
    roomId: 2,
    roomName: '会议室B-201',
    organizerId: 2,
    organizerName: '李四',
    title: '技术架构讨论',
    description: '系统架构设计讨论',
    meetingType: 'REGULAR' as any,
    startTime: dayjs().add(3, 'hour').toISOString(),
    endTime: dayjs().add(5, 'hour').toISOString(),
    attendeeCount: 8,
    status: BookingStatus.CONFIRMED as any,
  },
]

const mockStats: CheckInStatsVO = {
  bookingId: 1,
  title: '产品需求评审会议',
  expectedCount: 4,
  actualCount: 1,
  absentCount: 2,
  checkedInList: [
    { id: 1, name: '张三', department: '技术部', email: '' },
  ],
  absentList: [
    { id: 2, name: '李四', department: '产品部', email: '' },
    { id: 3, name: '王五', department: '技术部', email: '' },
  ],
}

const CheckInPage: React.FC = () => {
  const [activeTab, setActiveTab] = useState('checkin')
  const [checkInForm] = Form.useForm()
  const [upcomingBookings, setUpcomingBookings] = useState<BookingVO[]>(mockUpcomingBookings)
  const [selectedBooking, setSelectedBooking] = useState<BookingVO | null>(null)
  const [stats, setStats] = useState<CheckInStatsVO | null>(null)
  const [qrModalVisible, setQrModalVisible] = useState(false)
  const [loading, setLoading] = useState(false)
  const [currentUserId] = useState(1)

  const upcomingForCheckIn = upcomingBookings.filter(
    (b) => dayjs(b.startTime).isBefore(dayjs().add(1, 'hour')) && b.status === BookingStatus.CONFIRMED
  )

  const handleManualCheckIn = async (values: { bookingId?: number; checkInCode?: string; deviceInfo?: string }) => {
    setLoading(true)
    setTimeout(() => {
      message.success('签到成功！')
      checkInForm.resetFields()
      setLoading(false)
      
      setSelectedBooking((prev) => {
        if (!prev) return prev
        return {
          ...prev,
          attendees: prev.attendees?.map((a) =>
            a.id === currentUserId
              ? { ...a, attendeeStatus: AttendeeStatus.CHECKED_IN as any, checkInAt: dayjs().toISOString() }
              : a
          ),
        }
      })
    }, 500)
  }

  const handleShowQRCode = (booking: BookingVO) => {
    setSelectedBooking(booking)
    setQrModalVisible(true)
  }

  const handleViewStats = (booking: BookingVO) => {
    setSelectedBooking(booking)
    setStats(mockStats)
  }

  const handleRefresh = () => {
    setLoading(true)
    setTimeout(() => {
      setUpcomingBookings([...mockUpcomingBookings])
      setLoading(false)
      message.info('已刷新')
    }, 500)
  }

  const renderCheckInForm = () => (
    <Card title="签到" style={{ marginBottom: 16 }}>
      <Form
        form={checkInForm}
        layout="vertical"
        onFinish={handleManualCheckIn}
      >
        <Form.Item
          name="bookingId"
          label="选择会议"
          rules={[{ required: !checkInForm.getFieldValue('checkInCode'), message: '请选择会议或输入签到码' }]}
        >
          <Select
            placeholder="请选择要签到的会议"
            allowClear
            options={upcomingForCheckIn.map((b) => ({
              value: b.id,
              label: `${b.title} (${b.roomName} - ${dayjs(b.startTime).format('HH:mm')})`,
            }))}
          />
        </Form.Item>

        <div style={{ textAlign: 'center', margin: '16px 0' }}>
          <Divider plain>或</Divider>
        </div>

        <Form.Item
          name="checkInCode"
          label="签到码"
          rules={[{ required: !checkInForm.getFieldValue('bookingId'), message: '请输入签到码或选择会议' }]}
        >
          <Input
            placeholder="请输入6位签到码"
            maxLength={6}
            prefix={<QrcodeOutlined />}
            style={{ fontSize: 20, letterSpacing: 8, textAlign: 'center' }}
          />
        </Form.Item>

        <Form.Item name="deviceInfo" label="设备信息 (可选)">
          <Input placeholder="例如：iPhone 15 / Web浏览器" />
        </Form.Item>

        <Form.Item>
          <Button type="primary" htmlType="submit" block size="large" loading={loading}>
            确认签到
          </Button>
        </Form.Item>
      </Form>
    </Card>
  )

  const renderUpcomingCheckIns = () => (
    <Card
      title={
        <Space>
          <span>即将开始的会议</span>
          <Button icon={<ReloadOutlined />} onClick={handleRefresh} loading={loading}>
            刷新
          </Button>
        </Space>
      }
    >
      {upcomingForCheckIn.length === 0 ? (
        <Empty description="暂无即将开始的会议" />
      ) : (
        <List
          dataSource={upcomingForCheckIn}
          renderItem={(booking) => {
            const startTime = dayjs(booking.startTime)
            const minutesUntilStart = startTime.diff(dayjs(), 'minute')
            const isStartingSoon = minutesUntilStart <= 15
            const canGenerateQR = booking.organizerId === currentUserId && isStartingSoon

            return (
              <List.Item
                actions={[
                  canGenerateQR && (
                    <Button
                      type="link"
                      icon={<QrcodeOutlined />}
                      onClick={() => handleShowQRCode(booking)}
                    >
                      生成签到码
                    </Button>
                  ),
                  <Button type="link" onClick={() => handleViewStats(booking)}>
                    签到统计
                  </Button>,
                ].filter(Boolean)}
              >
                <List.Item.Meta
                  avatar={
                    <Badge
                      status={isStartingSoon ? 'processing' : 'default'}
                      text={isStartingSoon ? `${minutesUntilStart}分钟后开始` : startTime.format('HH:mm')}
                    />
                  }
                  title={
                    <Space>
                      <strong>{booking.title}</strong>
                      {isStartingSoon && <Tag color="red">即将开始</Tag>}
                      {booking.checkInCode && (
                        <Tag color="blue">签到码: {booking.checkInCode}</Tag>
                      )}
                    </Space>
                  }
                  description={
                    <Space direction="vertical" size="small">
                      <Space>
                        <EnvironmentOutlined />
                        {booking.roomName}
                      </Space>
                      <Space>
                        <ClockCircleOutlined />
                        {startTime.format('HH:mm')} - {dayjs(booking.endTime).format('HH:mm')}
                      </Space>
                      <Space>
                        <TeamOutlined />
                        {booking.attendeeCount} 人参会
                      </Space>
                      {booking.attendees && (
                        <Space>
                          <CheckCircleOutlined style={{ color: '#52c41a' }} />
                          已签到: {booking.attendees.filter((a) => a.attendeeStatus === AttendeeStatus.CHECKED_IN).length} 人
                          <CloseCircleOutlined style={{ color: '#ff4d4f', marginLeft: 8 }} />
                          未签到: {booking.attendees.filter((a) => 
                            a.attendeeStatus !== AttendeeStatus.CHECKED_IN && 
                            a.attendeeStatus !== AttendeeStatus.DECLINED
                          ).length} 人
                        </Space>
                      )}
                    </Space>
                  }
                />
              </List.Item>
            )
          }}
        />
      )}
    </Card>
  )

  const renderStatsView = () => (
    <div>
      <div style={{ marginBottom: 16 }}>
        <Select
          style={{ width: 300 }}
          placeholder="选择会议查看签到统计"
          value={selectedBooking?.id || undefined}
          onChange={(id) => {
            const booking = upcomingBookings.find((b) => b.id === id)
            setSelectedBooking(booking || null)
            if (booking) {
              setStats(mockStats)
            }
          }}
          options={upcomingBookings.map((b) => ({
            value: b.id,
            label: `${b.title} - ${dayjs(b.startTime).format('YYYY-MM-DD HH:mm')}`,
          }))}
        />
      </div>

      {stats && selectedBooking && (
        <Card title="签到统计">
          <Row gutter={[16, 16]} style={{ marginBottom: 24 }}>
            <Col xs={24} sm={8}>
              <Card>
                <Statistic
                  title="应到人数"
                  value={stats.expectedCount}
                  prefix={<TeamOutlined />}
                />
              </Card>
            </Col>
            <Col xs={24} sm={8}>
              <Card>
                <Statistic
                  title="实到人数"
                  value={stats.actualCount}
                  valueStyle={{ color: '#3f8600' }}
                  prefix={<CheckCircleOutlined />}
                />
              </Card>
            </Col>
            <Col xs={24} sm={8}>
              <Card>
                <Statistic
                  title="缺勤人数"
                  value={stats.absentCount}
                  valueStyle={{ color: '#cf1322' }}
                  prefix={<CloseCircleOutlined />}
                />
              </Card>
            </Col>
          </Row>

          <Row gutter={[16, 16]}>
            <Col xs={24} md={12}>
              <Card title={<Space><CheckCircleOutlined style={{ color: '#52c41a' }} /> 已签到 ({stats.actualCount}人)</Space>}>
                {stats.checkedInList.length === 0 ? (
                  <Empty description="暂无签到记录" />
                ) : (
                  <List
                    dataSource={stats.checkedInList}
                    renderItem={(user: UserVO) => (
                      <List.Item>
                        <List.Item.Meta
                          avatar={<CheckCircleOutlined style={{ color: '#52c41a', fontSize: 24 }} />}
                          title={user.name}
                          description={user.department}
                        />
                        <Tag color="green">已签到</Tag>
                      </List.Item>
                    )}
                  />
                )}
              </Card>
            </Col>
            <Col xs={24} md={12}>
              <Card title={<Space><CloseCircleOutlined style={{ color: '#ff4d4f' }} /> 缺勤 ({stats.absentCount}人)</Space>}>
                {stats.absentList.length === 0 ? (
                  <Empty description="暂无缺勤人员" />
                ) : (
                  <List
                    dataSource={stats.absentList}
                    renderItem={(user: UserVO) => (
                      <List.Item>
                        <List.Item.Meta
                          avatar={<CloseCircleOutlined style={{ color: '#ff4d4f', fontSize: 24 }} />}
                          title={user.name}
                          description={user.department}
                        />
                        <Tag color="red">未签到</Tag>
                      </List.Item>
                    )}
                  />
                )}
              </Card>
            </Col>
          </Row>
        </Card>
      )}
    </div>
  )

  return (
    <div>
      <div className="page-header">
        <h1 className="page-title">签到管理</h1>
        <p style={{ color: '#666', marginTop: 8 }}>会议签到、二维码生成和签到统计</p>
      </div>

      <Tabs
        activeKey={activeTab}
        onChange={setActiveTab}
        items={[
          {
            key: 'checkin',
            label: '签到',
            children: (
              <Row gutter={[16, 16]}>
                <Col xs={24} md={8}>
                  {renderCheckInForm()}
                </Col>
                <Col xs={24} md={16}>
                  {renderUpcomingCheckIns()}
                </Col>
              </Row>
            ),
          },
          {
            key: 'stats',
            label: '签到统计',
            children: renderStatsView(),
          },
        ]}
      />

      <Modal
        title={
          <Space>
            <QrcodeOutlined />
            签到二维码
          </Space>
        }
        open={qrModalVisible}
        onCancel={() => setQrModalVisible(false)}
        footer={null}
        width={400}
      >
        {selectedBooking && (
          <div className="qr-code-container">
            <h3 style={{ marginBottom: 16 }}>{selectedBooking.title}</h3>
            
            <div style={{ 
              width: 200, 
              height: 200, 
              backgroundColor: '#f5f5f5',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              borderRadius: 8,
              marginBottom: 16,
              border: '2px dashed #d9d9d9'
            }}>
              <QrcodeOutlined style={{ fontSize: 80, color: '#1890ff' }} />
            </div>

            <Divider plain>或使用签到码</Divider>

            <div className="checkin-code">{selectedBooking.checkInCode || '123456'}</div>

            <Space direction="vertical" size="small" style={{ marginTop: 16 }}>
              <div>
                <EnvironmentOutlined /> {selectedBooking.roomName}
              </div>
              <div>
                <ClockCircleOutlined /> {dayjs(selectedBooking.startTime).format('YYYY-MM-DD HH:mm')}
              </div>
            </Space>

            <Divider />

            <p style={{ color: '#666', fontSize: 12 }}>
              二维码将于会议开始前15分钟生成，签到码会前15分钟有效
            </p>
          </div>
        )}
      </Modal>
    </div>
  )
}

export default CheckInPage
