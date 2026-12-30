import { Component, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { AuthService } from '../../core/auth.service';
import { ApiErrorResponse } from '../../core/models';

@Component({
  selector: 'app-auth-page',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './auth-page.component.html',
  styleUrl: './auth-page.component.scss',
})
export class AuthPageComponent {
  private readonly auth = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly mode = this.route.snapshot.data['mode'] === 'register' ? 'register' : 'login';
  fullName = '';
  email = '';
  password = '';
  confirmPassword = '';
  loading = false;
  errorMessage = '';

  async submit(form: NgForm): Promise<void> {
    this.errorMessage = '';
    if (form.invalid) {
      if (form.controls['email']?.invalid) {
        this.errorMessage = 'Enter a valid email address.';
      } else if (this.mode === 'register' && !this.fullName.trim()) {
        this.errorMessage = 'Enter your full name to create an account.';
      } else if (form.controls['password']?.invalid) {
        this.errorMessage = this.mode === 'register'
          ? 'Your password must be at least 12 characters.'
          : 'Enter your password.';
      }
      return;
    }
    if (this.mode === 'register' && this.password !== this.confirmPassword) {
      this.errorMessage = 'Those passwords do not match.';
      return;
    }

    this.loading = true;
    try {
      if (this.mode === 'register') {
        await firstValueFrom(this.auth.register(this.fullName.trim(), this.email.trim(), this.password));
      }
      await firstValueFrom(this.auth.login(this.email.trim(), this.password));
      const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
      const destination = returnUrl?.startsWith('/portal') ? returnUrl : '/portal/dashboard';
      await this.router.navigateByUrl(destination);
    } catch (error) {
      const apiError = error as { error?: ApiErrorResponse };
      this.errorMessage = apiError.error?.message ?? 'We could not connect right now. Please try again.';
    } finally {
      this.loading = false;
    }
  }
}
