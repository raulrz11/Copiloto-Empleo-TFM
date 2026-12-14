import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root'
})
export class TokenService {

    setToken(token: string, expiration: string): void {
        localStorage.setItem('token', token);
        localStorage.setItem('token_expiration', expiration);
    }

    getToken(): string | null {
        const token = localStorage.getItem('token');
        const expiration = localStorage.getItem('token_expiration');

        if (!token || !expiration) {
            return null;
        }

        // Comprobamos si el token ha expirado y lo eliminamos si es así
        const now = new Date();
        const expirationDate = new Date(expiration);
        if (now > expirationDate) {
            this.deleteToken();
            return null;
        }

        return token;
    }

    deleteToken(): void {
        localStorage.removeItem('token');
        localStorage.removeItem('token_expiration');
    }

    // Comprueba si el token actual es válido y no ha expirado
    isCurrent(): boolean {
        return this.getToken() !== null;
    }
}