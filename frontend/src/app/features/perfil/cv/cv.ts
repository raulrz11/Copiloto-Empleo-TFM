import { Component, inject, input, output, signal } from '@angular/core';
import type { HttpErrorResponse } from '@angular/common/http';
import type { PerfilPropuesto } from '../perfil.models';
import { PerfilService } from '../perfil.service';
import { mensajeErrorGeneral } from '../../../core/http/errores-http';

const TAMAÑO_MAXIMO_ARCHIVO = 10 * 1024 * 1024; // 10MB

@Component({
  imports: [],
  selector: 'app-cv',
  styleUrl: './cv.scss',
  templateUrl: './cv.html',
})
export class Cv {
  private readonly perfilService = inject(PerfilService);

  readonly tieneCv = input.required<boolean>();
  readonly cambio = output<void>();

  readonly propuesta = signal<PerfilPropuesto | null>(null);
  readonly archivo = signal<File | null>(null);

  readonly subiendo = signal(false);
  readonly generando = signal(false);
  readonly guardando = signal(false);
  readonly errorGeneral = signal<string | null>(null);

  seleccionarArchivo(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0] || null;
    this.errorGeneral.set(null);

    if (file && file.type !== 'application/pdf') {
      this.errorGeneral.set('El archivo debe ser un PDF.');
      input.value = '';
      this.archivo.set(null);
      return;
    }

    if (file && file.size > TAMAÑO_MAXIMO_ARCHIVO) {
      this.errorGeneral.set('El archivo supera el tamaño máximo de 10MB.');
      input.value = '';
      this.archivo.set(null);
      return;
    }

    this.archivo.set(file);
  }

  subir(selector: HTMLInputElement) {
    const file = this.archivo();
    if (!file) {
      return;
    }

    this.subiendo.set(true);
    this.errorGeneral.set(null);

    this.perfilService.subirCv(file).subscribe({
      next: () => {
        this.archivo.set(null); // vaciamos el archivo tras subirlo
        selector.value = ''; // vaciamos el selector para poder subir el mismo archivo de nuevo y (change) se dispare
        this.cambio.emit();
        this.subiendo.set(false);
      },
      error: (err) => {
        if (err.status === 400) {
          this.errorGeneral.set('No se ha podido leer el PDF. Comprueba que es un CV válido.');
        } else if (err.status === 413) {
          this.errorGeneral.set('El archivo no puede superar los 10MB.');
        } else {
          this.errorGeneral.set(mensajeErrorGeneral(err));
        }
        this.subiendo.set(false);
      }
    });
  }

  generar() {
    this.generando.set(true);
    this.errorGeneral.set(null);

    this.perfilService.generarPropuesta().subscribe({
      next: (propuesta) => {
        this.propuesta.set(propuesta); // guardamos la propuesta generada
        this.generando.set(false);
      },
      error: (err) => {
        this.errorGeneral.set(this.mensajeErrorIa(err));
        this.generando.set(false);
      }
    });
  }

  guardar() {
    const propuesta = this.propuesta();
    if (!propuesta) {
      return;
    }

    this.guardando.set(true);
    this.errorGeneral.set(null);

    this.perfilService.guardarPropuesta(propuesta).subscribe({
      next: () => {
        this.propuesta.set(null); // vaciamos la propuesta tras guardarla
        this.cambio.emit();
        this.guardando.set(false);
      },
      error: (err) => {
        this.errorGeneral.set(err.status === 400 ? 'La propuesta tiene datos inválidos. Genera otra o edita tu perfil a mano.' : mensajeErrorGeneral(err));
        this.guardando.set(false);
      }
    });
  }

  descartar() {
    this.propuesta.set(null);
  }

  private mensajeErrorIa(err: HttpErrorResponse): string {
    // Si la respuesta trae un ProblemDetail, la ha enviado nuestro backend (no el proxy)
    const respondioBackend = typeof err.error?.status === 'number';

    if (err.status === 409) {
      return "Primero tienes que subir tu CV";
    }
    // 503 del backend: Ollama (o el proveedor de IA) no responde; sin respondioBackend sería un fallo de conexión
    if (respondioBackend && err.error?.status === 503) {
      return "El servicio de IA no está disponible en este momento. Inténtalo más tarde.";
    }
    // 502 del backend: la IA ha respondido, pero con algo que no se puede convertir en una propuesta
    // (un 502 sin ProblemDetail lo da el proxy cuando el backend está apagado)
    if (respondioBackend && err.error?.status === 502) {
      return "La IA ha devuelto una respuesta invalida. Vuelve a intentarlo.";
    }

    return mensajeErrorGeneral(err);
  }
}
