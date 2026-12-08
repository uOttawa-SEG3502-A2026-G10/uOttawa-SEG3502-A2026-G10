import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Browse, Hike, HikeFilters, HikeForm, Registration, SignupResult, Trail } from '../model/hike';

@Injectable({ providedIn: 'root' })
export class HikesService {
  private readonly http = inject(HttpClient);

  browse(filters: HikeFilters) {
    const params = Object.fromEntries(Object.entries(filters).filter(([, value]) => value.trim()));
    return this.http.get<Browse>('/api/hikes', { params });
  }

  fullHikes() { return this.http.get<Hike[]>('/api/hikes/full'); }
  managedHikes() { return this.http.get<Hike[]>('/api/managed-hikes'); }
  trails() { return this.http.get<Trail[]>('/api/trails'); }
  registrations() { return this.http.get<Registration[]>('/api/me/registrations'); }

  create(form: HikeForm) {
    return this.http.post<{ id: string }>('/api/hikes', form);
  }

  signUp(id: string) {
    return this.http.post<SignupResult>(`/api/hikes/${encodeURIComponent(id)}/registrations`, null);
  }

  withdraw(id: string) {
    return this.http.delete<void>(`/api/hikes/${encodeURIComponent(id)}/registrations`);
  }

  cancel(id: string, reason: string) {
    return this.http.post<void>(`/api/hikes/${encodeURIComponent(id)}/cancellation`, { reason });
  }
}
