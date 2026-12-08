import { Component, input } from '@angular/core';
import { hikeDateTimeLabel } from '../../ottawa-date';
import { difficultyLabel, statusLabel } from '../hike-labels';
import { Hike } from '../model/hike';
import { TrailMap } from '../trail-map/trail-map';

@Component({
  selector: 'app-hike-details',
  imports: [TrailMap],
  templateUrl: './hike-details.html',
  styleUrl: './hike-details.css'
})
export class HikeDetails {
  readonly hike = input.required<Hike>();
  readonly difficulty = difficultyLabel;
  readonly status = statusLabel;
  readonly when = hikeDateTimeLabel;
}
