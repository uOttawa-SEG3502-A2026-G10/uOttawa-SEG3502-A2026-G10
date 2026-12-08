import { Component, input } from '@angular/core';
import { RequestState } from './request-state';

@Component({
  selector: 'app-request-messages',
  templateUrl: './request-messages.html'
})
export class RequestMessages {
  readonly request = input.required<RequestState>();
}
