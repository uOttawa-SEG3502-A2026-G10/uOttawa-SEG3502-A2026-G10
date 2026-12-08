import { Component, inject, OnInit } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthenticationService } from './authentication-service';
import { RequestMessages } from './request-messages/request-messages';
import { RequestState } from './request-messages/request-state';

@Component({
  selector: 'app-root',
  imports: [RouterLink, RouterLinkActive, RouterOutlet, RequestMessages],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {
  private readonly authentication = inject(AuthenticationService);
  private readonly router = inject(Router);
  readonly session = this.authentication.session;
  readonly request = new RequestState();

  ngOnInit() {
    // The initial route also loads the session when it needs authorization.
    void this.authentication.load().catch(() => undefined);
  }

  logout() {
    void this.request.run(async () => {
      await this.authentication.logout();
      await this.router.navigate(['/hikes'], { replaceUrl: true });
      this.request.notice = 'Vous êtes déconnecté.';
    });
  }

  clearNotice() {
    this.request.notice = '';
    this.request.error = '';
  }
}
