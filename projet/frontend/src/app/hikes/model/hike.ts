export interface MeetingPoint { latitude: number; longitude: number }

export interface Trail {
  id: string;
  name: string;
  difficulty: string;
  departurePoint: string;
  geometry: string;
}

export interface Hike {
  id: string;
  title: string;
  description: string;
  date: string;
  startsAt: string;
  durationMinutes: number;
  registrationDeadline: string;
  status: string;
  trailName: string;
  difficulty: string;
  departurePoint: string;
  geometry: string;
  meetingPoint: MeetingPoint | null;
  organizerName: string;
  remainingPlaces: number;
}

export interface Browse { hikes: Hike[]; recommendedHikeIds: string[] }
export interface Registration { hike: Hike; status: string; waitlistPosition: number | null }
export interface SignupResult { status: string; waitlistPosition: number | null }
export interface HikeFilters { trailName: string; date: string; difficulty: string }

export interface HikeForm {
  title: string;
  description: string;
  trailId: string;
  date: string;
  startTime: string;
  durationMinutes: number;
  registrationDeadline: string;
  capacity: number;
  meetingPoint: MeetingPoint | null;
}
