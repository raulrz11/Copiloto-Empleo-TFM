import { Component, input, inject, signal, output } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import type { PerfilRequest, PerfilResponse } from '../perfil.models';
import { PerfilService } from '../perfil.service';
import { mensajeErrorCampo } from '../../../shared/formularios/errores-campos';
import { mensajeErrorGeneral } from '../../../core/http/errores-http';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-datos',
  styleUrl: './datos.scss',
  templateUrl: './datos.html',
})
export class Datos {

  private readonly perfilService = inject(PerfilService);
  private readonly fb = inject(FormBuilder);

  // Asi se comunica un componenete con su padre
  // input: datos que recibe del padre
  // se usa como atributo en el template del componente padre [perfil]="valor"
  readonly perfil = input.required<PerfilResponse>();
  // output: eventos que emite al padre
  // se usa como atributo en el template del componente padre (guardado)="accion()"
  readonly guardado = output<void>();

  readonly editando = signal(false);
  readonly loading = signal(false);
  readonly errorGeneral = signal<string | null>(null);

  readonly formulario = this.fb.nonNullable.group({
    titulo: ['' , Validators.maxLength(150)],
    resumen: ['', Validators.maxLength(5000)]
  });

  private readonly mensajesErroresCampo: Record<string, Record<string, string>> = {
    titulo: {
      maxlength: 'El título no puede tener más de 150 caracteres'
    },
    resumen: {
      maxlength: 'El resumen no puede tener más de 5000 caracteres'
    }
  };

  editar(): void {
    const datos = this.perfil();
    // reset: rellena el formulario con los datos actuales y lo deja "sin tocar" (sin errores de una edición anterior)
    this.formulario.reset({
      titulo: datos.titulo ?? '',
      resumen: datos.resumen ?? ''
    });
    this.errorGeneral.set(null);
    this.editando.set(true);
  }

  cancelar(): void {
    this.editando.set(false);
  }

  actualizar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.errorGeneral.set(null);

    this.perfilService.actualizarPerfil(this.toPeticion()).subscribe({
      next: () => {
        this.editando.set(false);
        this.loading.set(false);
        this.guardado.emit(); // avisa a la pagina para que recargue
      },
      error: (err) => {
        this.errorGeneral.set(err.status === 400 ? 'Revisa los datos ingresados' : mensajeErrorGeneral(err));
        this.loading.set(false);
      }
    });
  }

  protected errorDe(campo: string): string | null {
    return mensajeErrorCampo(this.formulario.get(campo), this.mensajesErroresCampo[campo] ?? {});
  }

  // Por si al actualizar lo deja vacion o con espacios en blanco
  private toPeticion(): PerfilRequest {
    const rawValue = this.formulario.getRawValue();
    return {
      titulo: rawValue.titulo.trim() || null,
      resumen: rawValue.resumen.trim() || null
    };
  }
}
