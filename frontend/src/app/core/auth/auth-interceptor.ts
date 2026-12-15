import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError } from 'rxjs/operators';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { TokenService } from './token.service';
import { throwError } from 'rxjs';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const tokenService = inject(TokenService);
  const router = inject(Router);

  // Solo nuestra API (el token no debe salir hacia webs externas) y nunca login/registro:
  // si llevan un token caducado, Spring responde 401 aunque el endpoint sea público
  const esApiProtegida = req.url.startsWith('/api/') && !req.url.startsWith('/api/auth/');
  const token = tokenService.getToken();

  // Las peticiones son inmutables: clone crea una copia con la cabecera añadida (como un record de Java)
  // Solo se añade si la ruta es protegida, hay token y no ha caducado; si no, va la petición original
  console.log('interceptor', req.url, esApiProtegida, token, tokenService.isCurrent());
  const authReq = esApiProtegida && token && tokenService.isCurrent()
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  // next envía la petición (o la pasa al siguiente interceptor) y devuelve el Observable de la respuesta
  return next(authReq).pipe(
    // catchError: el "catch" de los Observables, se ejecuta si la respuesta es un error
    catchError((err: unknown) => {
      // 401 en una ruta protegida = el token ya no vale → se borra la sesión y se manda al login
      // (el 401 de login/registro no cuenta: ahí significa credenciales incorrectas)
      if (err instanceof HttpErrorResponse && err.status === 401 && esApiProtegida) {
        tokenService.deleteToken();
        router.navigate(['/login']);
      }
      // Se relanza el error para que el componente también lo reciba; si no, creería que todo fue bien
      return throwError(() => err);
    }),
  );
};
