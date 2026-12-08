import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { HikerProfile } from '../../hikers/model/hiker';
import { MembershipForm, ReportCriteria, TrailUsageReport } from '../model/administration';

@Injectable({ providedIn: 'root' })
export class AdminService {
  private readonly http = inject(HttpClient);

  hiker(email: string) {
    return this.http.get<HikerProfile>(`/api/admin/hikers/${encodeURIComponent(email)}`);
  }

  updateMembership(email: string, form: Partial<MembershipForm>) {
    const changes = Object.fromEntries(Object.entries(form).filter(([, value]) => value.trim()));
    return this.http.patch<void>(`/api/admin/hikers/${encodeURIComponent(email)}`, changes);
  }

  report(criteria: ReportCriteria) {
    return this.http.get<TrailUsageReport>('/api/admin/trail-usage', { params: { ...criteria } });
  }

  closeDue() { return this.http.post<{ processed: number }>('/api/admin/jobs/close', null); }

  reminders(hikeId: string) {
    return this.http.post<void>('/api/admin/jobs/reminders', null, { params: hikeId ? { hikeId } : {} });
  }
}
