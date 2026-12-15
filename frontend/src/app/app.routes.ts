import { Routes } from '@angular/router';
import { noAuthGuard } from './core/auth/no-auth-guard';
import { authGuard } from './core/auth/auth-guard';

export const routes: Routes = [
    {
        path: '',
        // La raiz lleva al perfil, si mo hay sesion, el guard redirige al login
        redirectTo: 'perfil',
        // solo se aplica cuando la ruta es exactamente ''
        pathMatch: 'full'
    },
    {
        path: 'login',
        canActivate: [noAuthGuard],
        // Carga perezosa del componente de login, para no cargarlo hasta que se acceda a la ruta
        // component: seguiria funcionando igual, pero se cargaría de inmediato en lugar de perezosamente
        loadComponent: () => import('./features/auth/login/login').then(m => m.Login)
    },
    {
        path: 'registro',
        canActivate: [noAuthGuard],
        loadComponent: () => import('./features/auth/registro/registro').then(m => m.Registro)
    },
    {
        path: 'perfil',
        canActivate: [authGuard],
        loadComponent: () => import('./features/perfil/perfil/perfil').then(m => m.Perfil)
    },
    // Ruta comodín: cualquier otra ruta redirige a la raiz
    {
        path: '**',
        redirectTo: 'perfil'
    }
];
