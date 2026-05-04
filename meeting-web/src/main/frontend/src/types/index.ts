export interface MeetingRoom {
  id: number
  name: string
  building: string
  floor: number
  capacity: number
  equipment: string[]
  images: string[]
  status: RoomStatus
  createdAt: string
}

export enum RoomStatus {
  AVAILABLE = 'AVAILABLE',
  MAINTENANCE = 'MAINTENANCE',
  DISABLED = 'DISABLED',
}

export interface RoomBooking {
  id: number
  roomId: number
  organizerId: number
  title: string
  description: string
  meetingType: MeetingType
  startTime: string
  endTime: string
  attendeeIds: number[]
  attendeeCount: number
  status: BookingStatus
  recurringRule?: RecurringRule
  checkInCode?: string
  parentId?: number
  createdAt: string
}

export enum MeetingType {
  REGULAR = 'REGULAR',
  TRAINING = 'TRAINING',
  INTERVIEW = 'INTERVIEW',
  CLIENT = 'CLIENT',
  OTHER = 'OTHER',
}

export enum BookingStatus {
  PENDING = 'PENDING',
  CONFIRMED = 'CONFIRMED',
  CANCELLED = 'CANCELLED',
  COMPLETED = 'COMPLETED',
  NO_SHOW = 'NO_SHOW',
}

export interface RecurringRule {
  frequency: 'WEEKLY' | 'BIWEEKLY'
  weekDays: number[]
  endDate: string
}

export interface Attendee {
  id: number
  bookingId: number
  userId: number
  status: AttendeeStatus
  respondedAt?: string
  checkInAt?: string
  checkInMethod?: CheckInMethod
}

export enum AttendeeStatus {
  PENDING = 'PENDING',
  ACCEPTED = 'ACCEPTED',
  DECLINED = 'DECLINED',
  CHECKED_IN = 'CHECKED_IN',
}

export enum CheckInMethod {
  QR_CODE = 'QR_CODE',
  MANUAL = 'MANUAL',
  CODE = 'CODE',
}

export interface User {
  id: number
  username: string
  name: string
  email: string
  phone: string
  department: string
  role: UserRole
}

export enum UserRole {
  USER = 'USER',
  ADMIN = 'ADMIN',
}

export interface RoomEquipment {
  id: number
  roomId: number
  equipmentType: EquipmentType
  brand: string
  model: string
  status: EquipmentStatus
}

export enum EquipmentType {
  PROJECTOR = 'PROJECTOR',
  WHITEBOARD = 'WHITEBOARD',
  VIDEO_CONF = 'VIDEO_CONF',
  SPEAKER = 'SPEAKER',
}

export enum EquipmentStatus {
  NORMAL = 'NORMAL',
  FAULTY = 'FAULTY',
  MAINTENANCE = 'MAINTENANCE',
}

export interface BookingBlackout {
  id: number
  roomId: number
  startTime: string
  endTime: string
  reason: string
}

export interface CheckInRecord {
  id: number
  bookingId: number
  userId: number
  checkInAt: string
  checkInMethod: CheckInMethod
  deviceInfo?: string
}

export interface Result<T> {
  code: number
  message: string
  data: T
}

export interface RoomVO {
  id: number
  name: string
  building: string
  floor: number
  capacity: number
  equipment: string[]
  images: string[]
  status: RoomStatus
  statusText: string
}

export interface BookingVO {
  id: number
  roomId: number
  roomName: string
  organizerId: number
  organizerName: string
  title: string
  description: string
  meetingType: MeetingType
  startTime: string
  endTime: string
  attendeeCount: number
  status: BookingStatus
  checkInCode?: string
  attendees?: UserVO[]
  isRecurring?: boolean
}

export interface UserVO {
  id: number
  name: string
  department: string
  email: string
  attendeeStatus?: AttendeeStatus
  checkInAt?: string
}

export interface CheckInStatsVO {
  bookingId: number
  title: string
  expectedCount: number
  actualCount: number
  absentCount: number
  checkedInList: UserVO[]
  absentList: UserVO[]
}

export interface AvailabilitySlotVO {
  startTime: string
  endTime: string
  available: boolean
  bookingId?: number
  bookingTitle?: string
}

export interface ScheduleSlotVO {
  roomId: number
  roomName: string
  startTime: string
  endTime: string
  status: 'AVAILABLE' | 'BOOKED' | 'BLACKOUT'
  bookingId?: number
  bookingTitle?: string
}

export interface RoomUsageStatsVO {
  roomUsages: RoomUsage[]
  peakHours: Record<number, number>
  departmentRankings: DepartmentStats[]
  avgMeetingDuration: number
}

export interface RoomUsage {
  roomId: number
  roomName: string
  bookedMinutes: number
  totalMinutes: number
  usageRate: number
}

export interface DepartmentStats {
  department: string
  meetingCount: number
}

export interface QRCodeVO {
  bookingId: number
  checkInCode: string
  meetingTitle: string
  roomName: string
  startTime: string
  qrContent: string
  qrImageBase64: string
}

export interface ConflictInfoVO {
  bookingId: number
  title: string
  startTime: string
  endTime: string
  organizerName: string
  conflictDescription: string
}

export interface PageResult<T> {
  list: T[]
  total: number
  pageSize: number
  pageNum: number
  pages: number
}
