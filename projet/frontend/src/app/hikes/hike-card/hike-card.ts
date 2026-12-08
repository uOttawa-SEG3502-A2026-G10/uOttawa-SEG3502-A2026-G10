import { Component, input, output } from '@angular/core';
import { difficultyLabel } from '../hike-labels';
import { Hike } from '../model/hike';

@Component({
  selector: 'app-hike-card',
  templateUrl: './hike-card.html',
  styleUrl: './hike-card.css'
})
export class HikeCard {
  readonly hike = input.required<Hike>();
  readonly recommended = input(false);
  readonly showDetails = output<Hike>();
  readonly difficulty = difficultyLabel;
}
