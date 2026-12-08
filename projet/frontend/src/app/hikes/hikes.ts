import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthenticationService } from '../authentication-service';
import { RequestMessages } from '../request-messages/request-messages';
import { RequestState } from '../request-messages/request-state';
import { HikeCard } from './hike-card/hike-card';
import { HikeDetails } from './hike-details/hike-details';
import { difficultyOptions } from './hike-labels';
import { Hike, HikeFilters } from './model/hike';
import { HikesService } from './service/hikes-service';

@Component({
  selector: 'app-hikes',
  imports: [FormsModule, RouterLink, HikeCard, HikeDetails, RequestMessages],
  templateUrl: './hikes.html',
  styleUrl: './hikes.css'
})
export class Hikes implements OnInit {
  private readonly service = inject(HikesService);
  private readonly authentication = inject(AuthenticationService);
  private readonly router = inject(Router);
  readonly request = new RequestState();
  readonly difficulties = difficultyOptions;
  filters: HikeFilters = { trailName: '', date: '', difficulty: '' };
  hikes: Hike[] = [];
  full: Hike[] = [];
  recommended = new Set<string>();
  selected: Hike | null = null;

  get isHiker() {
    const session = this.authentication.session();
    return !!session?.email && !session.admin;
  }

  get isSignedIn() { return !!this.authentication.session()?.email; }

  ngOnInit() {
    void this.request.run(async () => {
      await this.authentication.load();
      await this.refreshHikes();
    }, { preserveNotice: true });
  }

  search() { void this.request.run(() => this.refreshHikes()); }

  resetSearch() {
    this.filters = { trailName: '', date: '', difficulty: '' };
    this.search();
  }

  signUp(hike: Hike) {
    void this.request.run(async () => {
      const result = await firstValueFrom(this.service.signUp(hike.id));
      const notice = result.waitlistPosition
        ? `Inscription en attente. Position : ${result.waitlistPosition}.`
        : 'Inscription confirmée.';
      await this.router.navigate(['/registrations'], { state: { notice } });
    });
  }

  private async refreshHikes() {
    this.selected = null;
    const { date, difficulty, trailName } = this.filters;
    const [result, full] = await Promise.all([
      firstValueFrom(this.service.browse(this.filters)),
      this.isHiker ? firstValueFrom(this.service.fullHikes()) : Promise.resolve([])
    ]);
    this.hikes = result.hikes;
    this.full = full.filter(hike =>
      (!date || hike.date === date) && (!difficulty || hike.difficulty === difficulty) &&
      hike.trailName.toLocaleLowerCase().includes(trailName.trim().toLocaleLowerCase()));
    this.recommended = new Set(result.recommendedHikeIds);
  }
}
