import { Component, inject, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { firstValueFrom } from 'rxjs';
import { RequestMessages } from '../../request-messages/request-messages';
import { RequestState } from '../../request-messages/request-state';
import { HikerProfile, ProfileFields } from '../model/hiker';
import { ProfileInputs } from '../profile-inputs/profile-inputs';
import { HikersService } from '../service/hikers-service';

const membershipLabels: Record<string, string> = {
  ACTIVE: 'Active', EXPIRED: 'Expirée', SUSPENDED: 'Suspendue'
};

@Component({
  selector: 'app-profile',
  imports: [FormsModule, ProfileInputs, RequestMessages],
  templateUrl: './profile.html'
})
export class Profile implements OnInit {
  private readonly service = inject(HikersService);
  readonly request = new RequestState();
  record: HikerProfile | null = null;
  fields: ProfileFields | null = null;

  membership(value: string) { return membershipLabels[value] ?? value; }

  ngOnInit() {
    void this.request.run(async () => {
      this.record = await firstValueFrom(this.service.profile());
      const profile = this.record.profile;
      this.fields = {
        names: profile.names, phoneNumber: profile.phone, homeAddress: profile.address,
        dateOfBirth: profile.birthDate, emergencyContactName: profile.emergencyContact.name,
        emergencyContactPhone: profile.emergencyContact.phone, skillLevel: profile.skill.toLowerCase()
      };
    }, { preserveNotice: true });
  }

  saveProfile(fields: ProfileFields) {
    void this.request.run(async () => {
      await firstValueFrom(this.service.updateProfile(fields));
      this.record = await firstValueFrom(this.service.profile());
      this.request.notice = 'Profil mis à jour.';
    });
  }
}
