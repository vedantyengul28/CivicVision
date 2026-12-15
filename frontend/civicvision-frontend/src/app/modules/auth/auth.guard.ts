// src/app/modules/auth/auth.guard.ts
import { Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, CanActivate, Router } from '@angular/router';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class AuthGuard implements CanActivate {
  constructor(private authService: AuthService, private router: Router) {}

  canActivate(route: ActivatedRouteSnapshot): boolean {
    if (this.authService.isLoggedIn()) {
      const userRole = this.authService.getRole();
      const allowedRoles = route.data['roles'] as string[] | undefined;
      if (allowedRoles && userRole && !allowedRoles.includes(userRole)) {
        this.router.navigate([this.getDashboardPath(userRole)]);
        return false;
      }
      return true;
    } else {
      this.router.navigate(['/auth/login']);
      return false;
    }
  }

  private getDashboardPath(role: string): string {
    switch (role) {
      case 'ADMIN': return '/admin/dashboard';
      case 'OFFICER': return '/officer/dashboard';
      default: return '/citizen/dashboard';
    }
  }
}
