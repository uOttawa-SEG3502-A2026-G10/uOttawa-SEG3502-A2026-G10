import { HttpClient, HttpParams } from '@angular/common/http';
import { inject, Injectable, signal } from '@angular/core';
import { firstValueFrom } from 'rxjs';

export interface Session {
  email: string | null;
  admin: boolean;
  organizer: boolean;
  demo: boolean;
  mailUrl: string | null;
}

@Injectable({ providedIn: 'root' })
export class AuthenticationService {
  private readonly http = inject(HttpClient);
  private readonly currentSession = signal<Session | null>(null);
  private loading?: Promise<Session>;
  readonly session = this.currentSession.asReadonly();

  load(): Promise<Session> {
    const session = this.session();
    return session ? Promise.resolve(session) : this.refresh();
  }

  async login(email: string, password: string) {
    await this.load();
    const credentials = new HttpParams().set('email', email).set('password', password);
    await firstValueFrom(this.http.post<void>('/api/login', credentials));
    this.currentSession.set(null);
    await this.refresh();
  }

  async logout() {
    await firstValueFrom(this.http.post<void>('/api/logout', null));
    this.currentSession.set(null);
    await this.refresh();
  }

  refresh(): Promise<Session> {
    this.loading ??= firstValueFrom(this.http.get<Session>('/api/session'))
      .then(session => {
        this.currentSession.set(session);
        return session;
      })
      .finally(() => { this.loading = undefined; });
    return this.loading;
  }

  clear() { this.currentSession.set(null); }
}
