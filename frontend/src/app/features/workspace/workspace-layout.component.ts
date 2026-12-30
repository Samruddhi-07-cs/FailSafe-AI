import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { AuthService } from '../../core/auth.service';

@Component({
  selector: 'app-workspace-layout',
  standalone: true,
  imports: [RouterLink, RouterLinkActive, RouterOutlet],
  templateUrl: './workspace-layout.component.html',
  styleUrl: './workspace-layout.component.scss',
})
export class WorkspaceLayoutComponent {
  private readonly router = inject(Router);
  private readonly auth = inject(AuthService);

  readonly user = this.auth.user;
  readonly firstName = computed(() => this.user()?.fullName.split(' ')[0] ?? 'Student');
  readonly initials = computed(() => this.user()?.fullName.split(/\s+/).slice(0, 2).map((part) => part[0]).join('').toUpperCase() ?? 'S');

  signOut(): void {
    this.auth.logout();
  }
}
