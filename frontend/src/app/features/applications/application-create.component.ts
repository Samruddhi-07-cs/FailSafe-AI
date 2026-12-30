import { Component, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { ApiService } from '../../core/api.service';
import { ApiErrorResponse, ApplicationType } from '../../core/models';

@Component({
  selector: 'app-application-create',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './application-create.component.html',
  styleUrl: './application-create.component.scss',
})
export class ApplicationCreateComponent {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);

  type: ApplicationType = 'SCHOLARSHIP';
  title = '';
  deadline = this.defaultDeadline();
  saving = signal(false);
  errorMessage = signal('');

  async submit(form: NgForm): Promise<void> {
    this.errorMessage.set('');
    if (form.invalid) return;

    this.saving.set(true);
    try {
      const application = await firstValueFrom(this.api.createApplication({
        type: this.type,
        title: this.title.trim(),
        deadline: this.deadline,
      }));
      await this.router.navigate(['/portal/applications', application.id]);
    } catch (error) {
      const apiError = error as { error?: ApiErrorResponse };
      this.errorMessage.set(apiError.error?.message ?? 'Your application could not be created. Please try again.');
    } finally {
      this.saving.set(false);
    }
  }

  private defaultDeadline(): string {
    const date = new Date();
    date.setDate(date.getDate() + 14);
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
  }
}
