import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Enrollment, HikerProfile, ProfileFields } from '../model/hiker';

@Injectable({ providedIn: 'root' })
export class HikersService {
  private readonly http = inject(HttpClient);

  profile() { return this.http.get<HikerProfile>('/api/me/profile'); }

  updateProfile(form: ProfileFields) {
    return this.http.put<void>('/api/me/profile', form);
  }

  enroll(form: Enrollment & ProfileFields) {
    return this.http.post<{ email: string }>('/api/hikers', form);
  }
}
