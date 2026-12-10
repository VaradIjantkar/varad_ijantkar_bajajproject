import { Routes } from '@angular/router';
import { authGuard } from './auth/auth.guard';
import { Accounts } from './pages/accounts/accounts';
import { Dashboard } from './pages/dashboard/dashboard';
import { Login } from './pages/login/login';
import { Profile } from './pages/profile/profile';
import { Signup } from './pages/signup/signup';

export const routes: Routes = [
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
  { path: 'login', component: Login },
  { path: 'signup', component: Signup },
  { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
  { path: 'accounts', component: Accounts, canActivate: [authGuard] },
  { path: 'profile', component: Profile, canActivate: [authGuard] },
  { path: '**', redirectTo: 'dashboard' },
];
