import React, { useState } from 'react'
import { Layout, Menu, theme } from 'antd'
import {
  CalendarOutlined,
  UserOutlined,
  QrcodeOutlined,
  BarChartOutlined,
  SettingOutlined,
} from '@ant-design/icons'
import { Routes, Route, Navigate, useNavigate, useLocation } from 'react-router-dom'
import RoomBookingPage from './pages/RoomBookingPage'
import MyMeetingsPage from './pages/MyMeetingsPage'
import CheckInPage from './pages/CheckInPage'
import AdminPage from './pages/AdminPage'

const { Header, Sider, Content } = Layout

const App: React.FC = () => {
  const [collapsed, setCollapsed] = useState(false)
  const navigate = useNavigate()
  const location = useLocation()
  const {
    token: { colorBgContainer, borderRadiusLG },
  } = theme.useToken()

  const menuItems = [
    {
      key: '/rooms',
      icon: <CalendarOutlined />,
      label: '会议室预约',
    },
    {
      key: '/meetings',
      icon: <UserOutlined />,
      label: '我的会议',
    },
    {
      key: '/checkin',
      icon: <QrcodeOutlined />,
      label: '签到管理',
    },
    {
      key: '/admin',
      icon: <SettingOutlined />,
      label: '管理后台',
    },
  ]

  const handleMenuClick = (e: { key: string }) => {
    navigate(e.key)
  }

  return (
    <Layout style={{ minHeight: '100vh' }}>
      <Sider
        collapsible
        collapsed={collapsed}
        onCollapse={(value) => setCollapsed(value)}
        theme="dark"
      >
        <div
          style={{
            height: 64,
            margin: 16,
            background: 'rgba(255, 255, 255, 0.2)',
            borderRadius: 6,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            color: '#fff',
            fontSize: collapsed ? 14 : 18,
            fontWeight: 'bold',
          }}
        >
          {collapsed ? '会议' : '会议室预约系统'}
        </div>
        <Menu
          theme="dark"
          mode="inline"
          selectedKeys={[location.pathname]}
          items={menuItems}
          onClick={handleMenuClick}
        />
      </Sider>
      <Layout>
        <Header style={{ padding: 0, background: colorBgContainer }}>
          <div
            style={{
              padding: '0 24px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'flex-end',
              height: '100%',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
              <UserOutlined style={{ fontSize: 20 }} />
              <span>管理员</span>
            </div>
          </div>
        </Header>
        <Content
          style={{
            margin: '24px 16px',
            padding: 24,
            minHeight: 280,
            background: colorBgContainer,
            borderRadius: borderRadiusLG,
          }}
        >
          <Routes>
            <Route path="/rooms" element={<RoomBookingPage />} />
            <Route path="/meetings" element={<MyMeetingsPage />} />
            <Route path="/checkin" element={<CheckInPage />} />
            <Route path="/admin" element={<AdminPage />} />
            <Route path="/" element={<Navigate to="/rooms" replace />} />
          </Routes>
        </Content>
      </Layout>
    </Layout>
  )
}

export default App
