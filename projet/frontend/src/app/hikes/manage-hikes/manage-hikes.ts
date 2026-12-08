import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { hikeDateTimeLabel, inFuture } from '../../ottawa-date';
import { RequestMessages } from '../../request-messages/request-messages';
import { RequestState } from '../../request-messages/request-state';
import { HikeDetails } from '../hike-details/hike-details';
import { statusLabel } from '../hike-labels';
import { Hike } from '../model/hike';
import { HikesService } from '../service/hikes-service';

@Component({
  selector: 'app-manage-hikes',
  imports: [FormsModule, HikeDetails, RequestMessages],
  templateUrl: './manage-hikes.html'
})
export class ManageHikes implements OnInit {
  private readonly service = inject(HikesService);
  readonly request = new RequestState();
  readonly status = statusLabel;
  readonly when = hikeDateTimeLabel;
  readonly inFuture = inFuture;
  managed: Hike[] = [];
  selected: Hike | null = null;
  cancellation: Hike | null = null;
  reason = '';

  ngOnInit() { void this.request.run(() => this.load(), { preserveNotice: true }); }

  show(hike: Hike) {
    this.selected = hike;
    this.cancellation = null;
  }

  prepareCancellation(hike: Hike) {
    this.selected = null;
    this.cancellation = hike;
    this.reason = '';
  }

  cancelHike() {
    const hike = this.cancellation;
    if (!hike) return;
    void this.request.run(async () => {
      await firstValueFrom(this.service.cancel(hike.id, this.reason));
      await this.load();
      this.request.notice = 'Randonnée annulée.';
    });
  }

  private async load() {
    this.selected = this.cancellation = null;
    this.managed = await firstValueFrom(this.service.managedHikes());
  }
}
