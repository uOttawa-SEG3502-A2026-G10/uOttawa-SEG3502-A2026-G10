import { Component, inject, OnInit } from '@angular/core';
import { firstValueFrom } from 'rxjs';
import { hikeDateTimeLabel, inFuture } from '../../ottawa-date';
import { RequestMessages } from '../../request-messages/request-messages';
import { RequestState } from '../../request-messages/request-state';
import { HikeDetails } from '../hike-details/hike-details';
import { statusLabel } from '../hike-labels';
import { Hike, Registration } from '../model/hike';
import { HikesService } from '../service/hikes-service';

@Component({
  selector: 'app-registrations',
  imports: [HikeDetails, RequestMessages],
  templateUrl: './registrations.html'
})
export class Registrations implements OnInit {
  private readonly service = inject(HikesService);
  readonly request = new RequestState();
  readonly status = statusLabel;
  readonly when = hikeDateTimeLabel;
  readonly inFuture = inFuture;
  registrations: Registration[] = [];
  selected: Hike | null = null;

  ngOnInit() { void this.request.run(() => this.load(), { preserveNotice: true }); }

  withdraw(registration: Registration) {
    if (!window.confirm(`Annuler votre inscription à « ${registration.hike.title} » ?`)) return;
    void this.request.run(async () => {
      await firstValueFrom(this.service.withdraw(registration.hike.id));
      await this.load();
      this.request.notice = 'Inscription annulée.';
    });
  }

  private async load() {
    this.selected = null;
    this.registrations = await firstValueFrom(this.service.registrations());
  }
}
