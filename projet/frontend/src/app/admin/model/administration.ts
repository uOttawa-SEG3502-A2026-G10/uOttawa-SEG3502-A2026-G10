export interface MembershipForm {
  membershipStatus: string;
  certificateNumber: string;
  certificateIssueDate: string;
  certificateExpiryDate: string;
  organizerLevel: string;
}

export interface ReportCriteria { trailId: string; from: string; to: string }
export interface TrailUsageReport { hikeCount: number; participantCount: number; cancelledHikeCount: number }
