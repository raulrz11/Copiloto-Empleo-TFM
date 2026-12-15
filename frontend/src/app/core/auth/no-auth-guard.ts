import { CanActivateFn } from '@angular/router';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { TokenService } from './token.service';

export const noAuthGuard: CanActivateFn = (route, state) => {
  const tokenService = inject(TokenService);
  const router = inject(Router);

  if (!tokenService.isCurrent()) {
    return true;
  }else{
    // Redirige automáticamente al usuario y cancela la navegación actual
    // No usamos router.navigate() porque iniciaria una navegacion manual y no cancelaria la actual
    return router.createUrlTree(['/perfil']);
  }
  
};
