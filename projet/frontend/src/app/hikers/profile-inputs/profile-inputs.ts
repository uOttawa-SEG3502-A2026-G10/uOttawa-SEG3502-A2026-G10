import { Component, input } from '@angular/core';
import { ControlContainer, FormsModule, NgForm } from '@angular/forms';
import { levels, ProfileFields } from '../model/hiker';

@Component({
  selector: 'app-profile-inputs',
  imports: [FormsModule],
  viewProviders: [{ provide: ControlContainer, useExisting: NgForm }],
  templateUrl: './profile-inputs.html'
})
export class ProfileInputs {
  readonly fields = input.required<ProfileFields>();
  readonly levels = levels;
}
