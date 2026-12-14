import { Routes } from '@angular/router';

export const routes: Routes = [
    {
        path: '',
        redirectTo: 'login',
        // solo se aplica cuando la ruta es exactamente ''
        pathMatch: 'full'
    },
    {
        path: 'login',
        // Carga perezosa del componente de login, para no cargarlo hasta que se acceda a la ruta
        // component: seguiria funcionando igual, pero se cargaría de inmediato en lugar de perezosamente
        loadComponent: () => import('./features/auth/login/login').then(m => m.Login)
    },
    {
        path: 'registro',
        loadComponent: () => import('./features/auth/registro/registro').then(m => m.Registro)
    }
];
