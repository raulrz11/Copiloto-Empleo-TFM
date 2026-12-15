export interface RegistroRequest {
    email: string;
    password: string;
    // el nombre es opcional al registrarse
    nombre?: string;
}

export interface LoginRequest {
    email: string;
    password: string;
}

export interface TokenResponse {
    token: string;
    // las fechas llegan del backend como texto en formato ISO ("2026-12-08T21:00:00Z"), cuando haga falta, se convierte con new Date(...)
    expiration: string;
}

export interface UsuarioResponse {
    id: number;
    email: string;
    nombre: string | null;
}