import { Component, input, inject, output, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import type { HabilidadResponse } from '../perfil.models';
import { PerfilService } from '../perfil.service';
import { FormBuilder, Validators } from '@angular/forms';
import { mensajeErrorGeneral } from '../../../core/http/errores-http';
import { mensajeErrorCampo } from '../../../shared/formularios/errores-campos';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-habilidades',
  styleUrl: './habilidades.scss',
  templateUrl: './habilidades.html',
})
export class Habilidades {

  private readonly perfilService = inject(PerfilService);
  private readonly fb = inject(FormBuilder);

  readonly habilidades = input.required<HabilidadResponse[]>();
  readonly cambio = output<void>();

  readonly loading = signal(false);
  readonly errorGeneral = signal<string | null>(null);
  
  readonly formulario = this.fb.nonNullable.group({
    nombre: ['' , [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]]
  });

  private readonly mensajesErroresCampo: Record<string, Record<string, string>> = {
    nombre: {
      required: 'El nombre es obligatorio',
      pattern: 'El nombre no puede estar vacío',
      maxlength: 'El nombre no puede tener más de 100 caracteres',
      duplicada: 'Ya existe una habilidad con ese nombre'
    }
  };

  agregar() {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.errorGeneral.set(null);

    this.perfilService.crearHabilidad(this.formulario.getRawValue()).subscribe({
      next: () => {
        this.formulario.reset(); // vacia el campo para la siguiente entrada
        this.loading.set(false);
        this.cambio.emit();
      },
      error: (err) => {
        if (err.status === 409) {
          const nombre = this.formulario.get('nombre');
          nombre?.setErrors({ duplicada: true });
          nombre?.markAsTouched();
        } else {
          this.errorGeneral.set(err.status === 400 ? 'Revisa los datos introducidos' : mensajeErrorGeneral(err));
        }
        this.loading.set(false);
      }
    });
  }

  eliminar(habilidad: HabilidadResponse) {
    this.errorGeneral.set(null);

    this.perfilService.eliminarHabilidad(habilidad.id).subscribe({
      next: () => {
        this.cambio.emit();
      },
      error: (err) => {
        this.errorGeneral.set(mensajeErrorGeneral(err));
      }
    });
  }

  protected errorNombre(): string | null {
    return mensajeErrorCampo(this.formulario.controls.nombre, this.mensajesErroresCampo['nombre'] ?? {});
  }
}
