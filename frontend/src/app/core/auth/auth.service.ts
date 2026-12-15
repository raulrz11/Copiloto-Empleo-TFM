import { inject, Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap, map } from 'rxjs';
import { TokenService } from './token.service';
import { Router } from '@angular/router';
import { LoginRequest, RegistroRequest, TokenResponse, UsuarioResponse } from './auth.models';

// Es como el @Service de Spring en Angular, se utiliza para marcar una clase como un servicio inyectable.
@Injectable({
  providedIn: 'root'
})
export class AuthService {

    // inject() es la forma moderna, la inyeccion por constructor tambien es valida
    private readonly http = inject(HttpClient);
    private readonly tokenService = inject(TokenService);
    private readonly router = inject(Router);

    // Signal con el estado de la sesión: avisa a quien lo lee cuando cambia y Angular actualiza esa parte de la pantalla
    // Valor inicial: true si ya hay un token guardado y vigente (la app arranca con sesión), si no, false
    // Privado y modificable: solo este servicio decide si hay sesión ("_" = versión privada)
    private readonly _autenticado = signal(this.tokenService.isCurrent());

    // Vista pública y de solo lectura del mismo signal: el resto de la app la lee con autenticado(), pero no puede cambiarla
    // No detecta sola la caducidad del token: el interceptor llama a logout() cuando el backend responde 401
    readonly autenticado = this._autenticado.asReadonly();

    login(loginData: LoginRequest): Observable<void> {
        return this.http.post<TokenResponse>('/api/auth/login', loginData).pipe(
            // tap se usa para ejecutar efectos secundarios sinmodificar la respuesta, en este caso guardar el token
            // Guardamos el token aqui y no en el componente, para centralizar la logica de autenticacion
            tap(response => {
                this.tokenService.setToken(response.token, response.expiration);
                this._autenticado.set(true);
            }),
            // map se usa para transformar la respuesta, en este caso la descarta para no exponer el token fuera del servicio
            // El componente no necesita el token ya porque tap se ha encargado de guardarlo, por eso se descarta
            // El Observable es void porque descartamos el token, si no seria Observable<TokenResponse>
            map(() => undefined)
        );
    }

    registro(registroData: RegistroRequest): Observable<void> {
        return this.http.post<TokenResponse>('/api/auth/registro', registroData).pipe(
            tap(response => {
                this.tokenService.setToken(response.token, response.expiration);
                this._autenticado.set(true);
            }),
            map(() => undefined)
        );
    }

    yo(): Observable<UsuarioResponse> {
        return this.http.get<UsuarioResponse>('/api/usuarios/yo');
    }

    logout() {
        this.tokenService.deleteToken();
        this._autenticado.set(false);
        this.router.navigate(['/login']);
    }
}