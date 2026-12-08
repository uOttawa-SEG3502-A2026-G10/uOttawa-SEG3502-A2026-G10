import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ottawaDateTime } from '../../ottawa-date';
import { RequestMessages } from '../../request-messages/request-messages';
import { RequestState } from '../../request-messages/request-state';
import { difficultyLabel } from '../hike-labels';
import { HikeForm, MeetingPoint, Trail } from '../model/hike';
import { HikesService } from '../service/hikes-service';
import { TrailMap } from '../trail-map/trail-map';

@Component({
  selector: 'app-create-hike',
  imports: [FormsModule, TrailMap, RequestMessages],
  templateUrl: './create-hike.html'
})
export class CreateHike implements OnInit {
  private readonly service = inject(HikesService);
  private readonly router = inject(Router);
  readonly request = new RequestState();
  readonly difficulty = difficultyLabel;
  readonly today = ottawaDateTime(new Date()).slice(0, 10);
  trails: Trail[] = [];
  hikeForm: HikeForm = {
    title: '', description: '', trailId: '', date: ottawaDateTime(new Date(Date.now() + 86400000)).slice(0, 10),
    startTime: '14:00', durationMinutes: 90, registrationDeadline: ottawaDateTime(new Date(Date.now() + 3600000)),
    capacity: 10, meetingPoint: null
  };
  latitude: number | null = null;
  longitude: number | null = null;

  get selectedTrail() { return this.trails.find(trail => trail.id === this.hikeForm.trailId); }

  get point(): MeetingPoint | null {
    return this.latitude === null || this.longitude === null ? null : { latitude: this.latitude, longitude: this.longitude };
  }

  ngOnInit() {
    void this.request.run(async () => { this.trails = await firstValueFrom(this.service.trails()); });
  }

  setPoint(point: MeetingPoint) {
    this.latitude = point.latitude;
    this.longitude = point.longitude;
  }

  clearPoint() { this.latitude = this.longitude = null; }

  createHike() {
    void this.request.run(async () => {
      if ((this.latitude === null) !== (this.longitude === null)) {
        this.request.error = 'Indiquez la latitude et la longitude du point de rencontre.';
        return;
      }
      await firstValueFrom(this.service.create({ ...this.hikeForm, meetingPoint: this.point }));
      await this.router.navigate(['/manage-hikes'], { state: { notice: 'Randonnée créée.' } });
    });
  }
}
