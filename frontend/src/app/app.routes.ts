import { Routes } from '@angular/router';
import { authGuard } from './core/auth.guard';
import { ApplicationCreateComponent } from './features/applications/application-create.component';
import { ApplicationDetailComponent } from './features/applications/application-detail.component';
import { AuthPageComponent } from './features/auth/auth-page.component';
import { DashboardPageComponent } from './features/dashboard/dashboard-page.component';
import { LandingPageComponent } from './features/public/landing-page.component';
import { WorkspaceLayoutComponent } from './features/workspace/workspace-layout.component';

export const routes: Routes = [
	{ path: '', component: LandingPageComponent },
	{ path: 'login', component: AuthPageComponent, data: { mode: 'login' } },
	{ path: 'register', component: AuthPageComponent, data: { mode: 'register' } },
	{
		path: 'portal',
		component: WorkspaceLayoutComponent,
		canActivate: [authGuard],
		children: [
			{ path: '', pathMatch: 'full', redirectTo: 'dashboard' },
			{ path: 'dashboard', component: DashboardPageComponent },
			{ path: 'applications/new', component: ApplicationCreateComponent },
			{ path: 'applications/:id', component: ApplicationDetailComponent },
		],
	},
	{ path: '**', redirectTo: '' },
];
