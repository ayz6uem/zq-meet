import axios from 'axios'
import type {
  MeetingRoom,
  RoomBooking,
  RoomVO,
  BookingVO,
  CheckInStatsVO,
  RoomUsageStatsVO,
  QRCodeVO,
  ConflictInfoVO,
  AvailabilitySlotVO,
  ScheduleSlotVO,
  Result,
  User,
} from '../types'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

api.interceptors.response.use(
  (response) => {
    const result = response.data as Result<any>
    if (result.code === 200) {
      return response
    }
    return Promise.reject(new Error(result.message || '请求失败'))
  },
  (error) => {
    return Promise.reject(error)
  }
)

export const roomApi = {
  getRooms: (params?: { building?: string; floor?: number; minCapacity?: number; equipment?: string[] }) =>
    api.get<Result<RoomVO[]>>('/rooms', { params }),

  getRoomById: (id: number) => api.get<Result<RoomVO>>(`/rooms/${id}`),

  getRoomSchedule: (id: number, params: { date: string; type?: 'DAY' | 'WEEK' }) =>
    api.get<Result<ScheduleSlotVO[]>>(`/rooms/${id}/schedule`, { params }),

  getRoomAvailability: (id: number, params: { date: string }) =>
    api.get<Result<AvailabilitySlotVO[]>>(`/rooms/${id}/availability`, { params }),

  createRoom: (data: {
    name: string
    building: string
    floor: number
    capacity: number
    equipment?: string[]
  }) => api.post<Result<RoomVO>>('/rooms', data),

  updateRoom: (id: number, data: Partial<{
    name: string
    building: string
    floor: number
    capacity: number
    equipment: string[]
    status: string
  }>) => api.put<Result<RoomVO>>(`/rooms/${id}`, data),

  addBlackout: (id: number, data: {
    startTime: string
    endTime: string
    reason: string
  }) => api.post<Result<void>>(`/rooms/${id}/blackout`, data),
}

export const bookingApi = {
  createBooking: (data: {
    roomId: number
    title: string
    description?: string
    meetingType: string
    startTime: string
    endTime: string
    attendeeIds?: number[]
    recurring?: boolean
    recurringRule?: {
      frequency: string
      weekDays: number[]
      endDate: string
    }
  }) => api.post<Result<BookingVO>>('/bookings', data),

  updateBooking: (id: number, data: Partial<{
    title: string
    description: string
    meetingType: string
    startTime: string
    endTime: string
    attendeeIds: number[]
  }>) => api.put<Result<BookingVO>>(`/bookings/${id}`, data),

  cancelBooking: (id: number) => api.put<Result<void>>(`/bookings/${id}/cancel`),

  getBookingById: (id: number) => api.get<Result<BookingVO>>(`/bookings/${id}`),

  getMyBookings: () => api.get<Result<BookingVO[]>>('/bookings/mine'),

  checkConflicts: (data: {
    roomId: number
    startTime: string
    endTime: string
    recurring?: boolean
    recurringRule?: {
      frequency: string
      weekDays: number[]
      endDate: string
    }
  }) => api.post<Result<ConflictInfoVO[]>>('/bookings/check-conflicts', data),

  getCheckInQRCode: (bookingId: number) => api.get<Result<QRCodeVO>>(`/bookings/${bookingId}/qrcode`),
}

export const checkInApi = {
  checkIn: (data: {
    bookingId?: number
    checkInCode?: string
    checkInMethod: string
    deviceInfo?: string
  }) => api.post<Result<void>>('/checkin', data),

  getCheckInStats: (bookingId: number) => api.get<Result<CheckInStatsVO>>(`/checkin/${bookingId}/stats`),

  hasCheckedIn: (bookingId: number, userId: number) =>
    api.get<Result<boolean>>(`/checkin/has-checked-in`, { params: { bookingId, userId } }),
}

export const attendeeApi = {
  respond: (bookingId: number, userId: number, status: string) =>
    api.put<Result<void>>(`/bookings/${bookingId}/attendees/${userId}/respond`, { status }),
}

export const statsApi = {
  getUsageStats: (params?: {
    startDate?: string
    endDate?: string
    roomId?: number
  }) => api.get<Result<RoomUsageStatsVO>>('/stats/usage', { params }),

  exportUsageStats: (params?: {
    startDate?: string
    endDate?: string
    roomId?: number
  }) =>
    api.get('/stats/usage/export', {
      params,
      responseType: 'blob',
    }),
}

export const userApi = {
  getUsers: (params?: { keyword?: string; department?: string }) =>
    api.get<Result<User[]>>('/users', { params }),

  getCurrentUser: () => api.get<Result<User>>('/users/current'),
}

export default api
