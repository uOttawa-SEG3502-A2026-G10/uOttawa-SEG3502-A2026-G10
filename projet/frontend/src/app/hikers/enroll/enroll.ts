import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { AuthenticationService } from '../../authentication-service';
import { RequestMessages } from '../../request-messages/request-messages';
import { RequestState } from '../../request-messages/request-state';
import { Enrollment, ProfileFields } from '../model/hiker';
import { ProfileInputs } from '../profile-inputs/profile-inputs';
import { HikersService } from '../service/hikers-service';

@Component({
  selector: 'app-enroll',
  imports: [FormsModule, ProfileInputs, RequestMessages],
  templateUrl: './enroll.html'
})
export class Enroll {
  private readonly service = inject(HikersService);
  private readonly authentication = inject(AuthenticationService);
  private readonly router = inject(Router);
  readonly request = new RequestState();
  enrollment: Enrollment = {
    invitationCode: '', email: '', password: '', waiverAccepted: false, guardianName: '', guardianWaiverAccepted: false
  };
  enrollmentProfile: ProfileFields = {
    names: '', phoneNumber: '', homeAddress: '', dateOfBirth: '', emergencyContactName: '',
    emergencyContactPhone: '', skillLevel: 'beginner'
  };

  enroll() {
    void this.request.run(async () => {
      await this.authentication.load();
      const hiker = await firstValueFrom(this.service.enroll({ ...this.enrollment, ...this.enrollmentProfile }));
      await this.router.navigate(['/login'], {
        state: { email: hiker.email, notice: 'Compte créé. Vous pouvez vous connecter.' }
      });
    });
  }
}
