import { Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthenticationService } from '../authentication-service';
import { RequestMessages } from '../request-messages/request-messages';
import { RequestState } from '../request-messages/request-state';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule, RequestMessages],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {
  private readonly authentication = inject(AuthenticationService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  readonly request = new RequestState();
  readonly form = new FormGroup({
    email: new FormControl<string>(this.router.currentNavigation()?.extras.state?.['email'] ?? '', {
      nonNullable: true,
      validators: [Validators.required, Validators.email]
    }),
    password: new FormControl('', { nonNullable: true, validators: Validators.required })
  });

  login() {
    if (this.form.invalid) return;
    const { email, password } = this.form.getRawValue();
    void this.request.run(async () => {
      await this.authentication.login(email, password);
      this.form.controls.password.reset();
      const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
      const destination = returnUrl?.startsWith('/') && !returnUrl.startsWith('//') ? returnUrl : '/hikes';
      await this.router.navigateByUrl(destination, { state: { notice: 'Connexion réussie.' }, replaceUrl: true });
    }, { loginError: 'Adresse courriel ou mot de passe incorrect.' });
  }
}
