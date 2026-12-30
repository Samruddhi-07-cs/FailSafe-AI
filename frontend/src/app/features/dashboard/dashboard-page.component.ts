import { Component, computed, inject, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { firstValueFrom } from 'rxjs';

import { ApiService } from '../../core/api.service';
import { AuthService } from '../../core/auth.service';
import { ApplicationItem, TaskItem } from '../../core/models';

@Component({
  selector: 'app-dashboard-page',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './dashboard-page.component.html',
  styleUrl: './dashboard-page.component.scss',
})
export class DashboardPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);

  readonly user = this.auth.user;
  readonly applications = signal<ApplicationItem[]>([]);
  readonly tasks = signal<TaskItem[]>([]);
  readonly loading = signal(true);
  readonly errorMessage = signal('');
  readonly firstName = computed(() => this.user()?.fullName.split(' ')[0] ?? 'there');
  readonly openTasks = computed(() => this.tasks().filter((task) => task.status !== 'COMPLETED').length);
  readonly upcomingDeadlines = computed(() => this.applications().filter((application) => {
    const days = this.daysRemaining(application.deadline);
    return days >= 0 && days <= 14;
  }).length);
  readonly nextTask = computed(() => this.tasks()
    .filter((task) => task.status !== 'COMPLETED')
    .sort((a, b) => (a.dueDate ?? '9999-12-31').localeCompare(b.dueDate ?? '9999-12-31'))[0] ?? null);

  ngOnInit(): void {
    void this.load();
  }

  async load(): Promise<void> {
    this.loading.set(true);
    this.errorMessage.set('');
    try {
      const applications = await firstValueFrom(this.api.applications());
      this.applications.set(applications);
      const taskLists = await Promise.all(applications.map((application) =>
        firstValueFrom(this.api.tasks(application.id))));
      this.tasks.set(taskLists.flat());
    } catch {
      this.errorMessage.set('Your workspace could not be loaded. Check your connection and try again.');
    } finally {
      this.loading.set(false);
    }
  }

  daysRemaining(date: string): number {
    const deadline = new Date(`${date}T00:00:00`).getTime();
    return Math.ceil((deadline - new Date().setHours(0, 0, 0, 0)) / 86_400_000);
  }

  deadlineLabel(date: string): string {
    const days = this.daysRemaining(date);
    if (days === 0) return 'Due today';
    if (days === 1) return '1 day left';
    if (days < 0) return 'Past deadline';
    return `${days} days left`;
  }

  statusClass(status: string): string {
    return `status--${status.toLowerCase().replaceAll('_', '-')}`;
  }

  formatDate(date: string): string {
    return new Intl.DateTimeFormat('en', { month: 'short', day: 'numeric', year: 'numeric' })
      .format(new Date(`${date}T00:00:00`));
  }
}
