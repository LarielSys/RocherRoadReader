import { Injectable } from "@angular/core";
import { CanActivate, Router, ActivatedRouteSnapshot } from "@angular/router";
import { AuthService } from "../services/auth.service";

@Injectable({ providedIn: 'root' })
export class PrivilegesGuard implements CanActivate {
  constructor(private authService: AuthService, private router: Router) {}

  canActivate(route: ActivatedRouteSnapshot): boolean {
    const module = route.data['module'] as string;
    const requiredAccess = route.data['access'] as 'read' | 'create' ?? 'read';
    const privileges = this.authService.userPrivileges;

    const found = privileges.find(p => p.module === module);

    const hasAccess = found &&
      ((requiredAccess === 'read' && found.isReadable) ||
      (requiredAccess === 'create' && found.isCreatable));

    if (hasAccess) return true;

    this.router.navigate(['/not-found']);
    return false;
  }


}
