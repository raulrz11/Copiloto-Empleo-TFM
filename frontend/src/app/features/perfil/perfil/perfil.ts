import { Component, inject } from '@angular/core';
import { AuthService } from '../../../core/auth/auth.service';
import { toSignal } from '@angular/core/rxjs-interop';

@Component({
  imports: [],
  selector: 'app-perfil',
  styleUrl: './perfil.scss',
  templateUrl: './perfil.html',
})
export class Perfil {
  private readonly authService = inject(AuthService);

  // toSignal() convierte un Observable en un Signal,
  // se suscribe a la peticion y guarda la respuesta en un signal
  // Es la forma moderna de "cargar datos al abrir la pantalla"; antes se hacía con ngOnInit + subscribe
  readonly usuario = toSignal(this.authService.yo());

  cerrarSesion() {
    this.authService.logout();
  }
}
