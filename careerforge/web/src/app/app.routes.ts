import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/guards';

export const routes: Routes = [
  { path: 'login', canActivate: [guestGuard], loadComponent: () => import('./features/login/login').then(m => m.LoginPage), title: 'Sign in · CareerForge' },
  {
    path: '',
    canActivate: [authGuard],
    loadComponent: () => import('./features/shell/shell').then(m => m.Shell),
    children: [
      { path: '', loadComponent: () => import('./features/dashboard/dashboard').then(m => m.DashboardPage), title: 'Dashboard · CareerForge' },
      { path: 'profile', loadComponent: () => import('./features/profile/profile-page').then(m => m.ProfilePage), title: 'Profile · CareerForge' },
      { path: 'import', loadComponent: () => import('./features/imports/import-page').then(m => m.ImportPage), title: 'Import résumé · CareerForge' },
      { path: 'import/:id', loadComponent: () => import('./features/imports/import-page').then(m => m.ImportPage), title: 'Review import · CareerForge' },
      { path: 'resumes', loadComponent: () => import('./features/resumes/resume-list').then(m => m.ResumeListPage), title: 'Résumés · CareerForge' },
      { path: 'resumes/:id', loadComponent: () => import('./features/resumes/studio').then(m => m.StudioPage), title: 'Résumé Studio · CareerForge' },
      { path: 'settings', loadComponent: () => import('./features/settings/settings-page').then(m => m.SettingsPage), title: 'Settings · CareerForge' },
    ],
  },
  { path: '**', redirectTo: '' },
];
