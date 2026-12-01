import { Routes } from '@angular/router';
import { Login } from './login/login';
import { Dashboard } from './dashboard/dashboard';
import { CreateKyc } from './create-kyc/create-kyc';
import { SearchKyc } from './search-kyc/search-kyc';
import { UpdateKyc } from './update-kyc/update-kyc';
import { PageLayout } from './shared/page-layout/page-layout';
import { AllRecords } from './all-records/all-records';
import { authGuard } from './shared/auth/login-guard';

export const routes: Routes = [

  {
    path: '',
    redirectTo: 'login',
    pathMatch: 'full'
  },

  {
    path: 'login',
    component: Login
  },

  {
    path: '',
    component: PageLayout,
    canActivate: [authGuard],
    children: [

      {
        path: 'home',
        component: Dashboard
      },

      {
        path: 'create',
        component: CreateKyc
      },

      {
        path: 'search',
        component: SearchKyc
      },

      {
        path: 'update',
        component: UpdateKyc
      },

      {
        path: 'records',
        component: AllRecords
      }

    ]
  }

];
