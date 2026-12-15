import { CanActivateFn, Router } from '@angular/router';
import { TokenService } from './token.service';
import { inject } from '@angular/core';

export const authGuard: CanActivateFn = (route, state) => {
  const tokenService = inject(TokenService);
  const router = inject(Router);

  if (tokenService.isCurrent()) {
    return true;
  }else{
    tokenService.deleteToken(); 
    // Redirige automáticamente al usuario y cancela la navegación actual
    // No usamos router.navigate() porque iniciaria una navegacion manual y no cancelaria la actual
    return router.createUrlTree(['/login']);
  }

};
