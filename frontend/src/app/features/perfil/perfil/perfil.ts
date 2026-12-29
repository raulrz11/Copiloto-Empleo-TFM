import { Component, inject, signal } from '@angular/core';
import { AuthService } from '../../../core/auth/auth.service';
import { toSignal } from '@angular/core/rxjs-interop';
import { PerfilService } from '../perfil.service';
import type { PerfilResponse, ExperienciaResponse, HabilidadResponse } from '../perfil.models';
import { Experiencias } from '../experiencias/experiencias';
import { Habilidades } from '../habilidades/habilidades';
import { Datos } from '../datos/datos';
import { mensajeErrorGeneral } from '../../../core/http/errores-http';
import { Cv } from '../cv/cv';

@Component({
  imports: [Datos, Experiencias, Habilidades, Cv],
  selector: 'app-perfil',
  styleUrl: './perfil.scss',
  templateUrl: './perfil.html',
})
export class Perfil {
  private readonly authService = inject(AuthService);
  private readonly perfilService = inject(PerfilService);

  // toSignal() convierte un Observable en un Signal,
  // se suscribe a la peticion y guarda la respuesta en un signal
  // Es la forma moderna de "cargar datos al abrir la pantalla"; antes se hacía con ngOnInit + subscribe
  readonly usuario = toSignal(this.authService.yo());

  // El perfil puede ser null porque al cargar la pantalla aún no se ha obtenido el perfil del usuario
  readonly perfil = signal<PerfilResponse | null>(null);
  readonly experiencias = signal<ExperienciaResponse[]>([]);
  readonly habilidades = signal<HabilidadResponse[]>([]);

  readonly loading = signal(true);
  readonly errorGeneral = signal<string | null>(null);

  constructor() {
    // Carga inicial al crear la página (equivale a ngOnInit; este solo hace falta si se usan input(), que aún no existen en el constructor)
    this.cargar();
  }

  cargar() {
    // "loading" no se vuelve a poner a true: el @if quitaría las secciones y se perdería su estado (p. ej. la propuesta de la IA)
    this.errorGeneral.set(null);

    this.perfilService.obtenerPerfil().subscribe({
      next: (perfil) => {
        this.perfil.set(perfil);
        this.experiencias.set(perfil.experiencias);
        this.habilidades.set(perfil.habilidades);
        this.loading.set(false);
      },
      error: (err) => {
        this.loading.set(false);
        this.errorGeneral.set(mensajeErrorGeneral(err));
      }
    });
  }

  cerrarSesion() {
    this.authService.logout();
  }
}
