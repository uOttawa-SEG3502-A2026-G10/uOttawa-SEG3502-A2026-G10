import { Routes } from '@angular/router';
import { Admin } from './admin/admin';
import { requireRole } from './logged-in.guard';
import { Hikes } from './hikes/hikes';
import { CreateHike } from './hikes/create-hike/create-hike';
import { ManageHikes } from './hikes/manage-hikes/manage-hikes';
import { Registrations } from './hikes/registrations/registrations';
import { Profile } from './hikers/profile/profile';
import { Enroll } from './hikers/enroll/enroll';
import { Login } from './login/login';

export const routes: Routes = [
  { path: 'hikes', component: Hikes },
  { path: 'login', component: Login },
  { path: 'enroll', component: Enroll },
  { path: 'create-hike', component: CreateHike, canActivate: [requireRole(session => session.organizer)] },
  { path: 'manage-hikes', component: ManageHikes, canActivate: [requireRole(session => session.admin || session.organizer)] },
  { path: 'registrations', component: Registrations, canActivate: [requireRole(session => !session.admin)] },
  { path: 'profile', component: Profile, canActivate: [requireRole(session => !session.admin)] },
  { path: 'admin', component: Admin, canActivate: [requireRole(session => session.admin)] },
  { path: '', redirectTo: 'hikes', pathMatch: 'full' },
  { path: '**', redirectTo: 'hikes' }
];
