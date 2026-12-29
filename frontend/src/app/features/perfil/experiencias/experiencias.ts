import { Component, inject, input, output, signal } from '@angular/core';
import { PerfilService } from '../perfil.service';
import { ReactiveFormsModule, FormBuilder, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import type { ExperienciaRequest, ExperienciaResponse, TipoExperiencia } from '../perfil.models';
import { mensajeErrorGeneral } from '../../../core/http/errores-http';
import { mensajeErrorCampo } from '../../../shared/formularios/errores-campos';
import { DatePipe } from '@angular/common';

const MAX_HABILIDADES = 30;
const MAX_LONGITUD_HABILIDAD = 100;

function fechasValidas(form: AbstractControl): ValidationErrors | null {
  const fechaInicio = form.get('fechaInicio')?.value;
  const fechaFin = form.get('fechaFin')?.value;
  // Las fechas 'yyyy-mm-dd' se pueden comparar directamente como strings
  return fechaInicio && fechaFin && fechaFin < fechaInicio 
  ? { fechasInvalidas: true } 
  : null;
}

function habilidadesToLista(texto: string): string[] {
  return texto
        .split(',') // "Java, Spring" -> ["Java", " Spring"]
        .map((h) => h.trim()) // -> ["Java", "Spring"]
        .filter(h => h.length > 0) // quita los vacios (ej: ", , Java" -> ["Java"])
}

function habilidadesValidas(control: AbstractControl): ValidationErrors | null {
  // usamos control.value en vez de control.get('habilidades')?.value porque el validador se aplica directamente al control de habilidades,
  // no al formulario completo como en fechasValidas
  const habilidades = habilidadesToLista(control.value ?? '');
  if (habilidades.length > MAX_HABILIDADES) {
    return { demasiadasHabilidades: true };
  }
  if (habilidades.some(h => h.length > MAX_LONGITUD_HABILIDAD)) {
    return { demasiadoLargo: true };
  }
  return null;
}

@Component({
  imports: [ReactiveFormsModule, DatePipe],
  selector: 'app-experiencias',
  styleUrl: './experiencias.scss',
  templateUrl: './experiencias.html',
})
export class Experiencias {

  private readonly perfilService = inject(PerfilService);
  private readonly fb = inject(FormBuilder);

  readonly experiencias = input.required<ExperienciaResponse[]>();
  readonly cambio = output<void>();

  readonly formularioAbierto = signal(false);
  readonly id = signal<number | null>(null);

  readonly loading = signal(false);
  readonly errorGeneralGuardar = signal<string | null>(null);
  readonly errorGeneralEliminar = signal<string | null>(null);

  readonly formulario = this.fb.nonNullable.group({
    tipo: ['LABORAL' as TipoExperiencia],
    titulo: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(200)]],
    organizacion: ['', Validators.maxLength(200)],
    url: ['', [Validators.pattern(/^https?:\/\/\S+$/), Validators.maxLength(500)]],
    fechaInicio: [''],
    fechaFin: [''],
    descripcion: ['', Validators.maxLength(5000)],
    habilidades: ['', habilidadesValidas] // texto separado por comas, se convertirá en un array al guardar
  }, { validators: fechasValidas });

  private readonly mensajesErrorCampo: Record<string, Record<string, string>> = {
    titulo: {
      required: 'El título es obligatorio',
      // No permitimos que el título este solo con espacios en blanco
      pattern: 'El título no puede estar vacío',
      maxlength: 'El título no puede superar los 200 caracteres'
    },
    organizacion: {
      maxlength: 'La organización no puede superar los 200 caracteres'
    },
    url: {
      pattern: 'La URL debe ser válida',
      maxlength: 'La URL no puede superar los 500 caracteres'
    },
    descripcion: {
      maxlength: 'La descripción no puede superar los 5000 caracteres'
    },
    habilidades: {
      demasiadasHabilidades: `No puedes tener más de ${MAX_HABILIDADES} habilidades`,
      demasiadoLargo: `Cada habilidad no puede superar los ${MAX_LONGITUD_HABILIDAD} caracteres`
    }
  }
  
  crear() {
    this.formulario.reset();
    this.id.set(null);
    this.formularioAbierto.set(true);
    this.errorGeneralGuardar.set(null);
  }

  editar(experiencia: ExperienciaResponse) {
    this.formulario.reset({
      tipo: experiencia.tipo,
      titulo: experiencia.titulo,
      organizacion: experiencia.organizacion ?? '',
      url: experiencia.url ?? '',
      fechaInicio: experiencia.fechaInicio ?? '',
      fechaFin: experiencia.fechaFin ?? '',
      descripcion: experiencia.descripcion ?? '',
      // Convertimos el array de habilidades en una cadena separada por comas para mostrarlo en el formulario.
      habilidades: experiencia.habilidades.join(', ') // de lista a texto
    });

    this.id.set(experiencia.id);
    this.formularioAbierto.set(true);
    this.errorGeneralGuardar.set(null);
  }

  guardar() {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.errorGeneralGuardar.set(null);

    const formularioConvertido = this.toPeticion();
    // Guardamos el valor del signal en una variable para que TypeScript pueda estrechar el tipo y descartar null al comprobarlo
    const id = this.id();

    const peticion = id === null
    ? this.perfilService.crearExperiencia(formularioConvertido) 
    : this.perfilService.actualizarExperiencia(id, formularioConvertido);

    peticion.subscribe({
      next: () => {
        this.formularioAbierto.set(false);
        this.loading.set(false);
        this.cambio.emit();
      },
      error: (err) => {
        this.errorGeneralGuardar.set(err.status === 400 ? 'Revisa los datos ingresados' : mensajeErrorGeneral(err));
        this.loading.set(false);
      }
    });
  }

  eliminar(experiencia: ExperienciaResponse) {
    if (!confirm('¿Estás seguro de que deseas eliminar esta experiencia?')) {
      return;
    }

    this.errorGeneralEliminar.set(null);

    this.perfilService.eliminarExperiencia(experiencia.id).subscribe({
      next: () => {
        this.cambio.emit();
      },
      error: (err) => {
        this.errorGeneralEliminar.set(mensajeErrorGeneral(err));
      }
    });
  }

  cancelar() {
    this.formularioAbierto.set(false);
  }

  protected errorDe(campo: string): string | null {
    return mensajeErrorCampo(this.formulario.get(campo), this.mensajesErrorCampo[campo] ?? {});
  }

  // Separamos el modelo del formulario del modelo de la API,
  // transformando los datos para adaptarlos al contrato del backend
  private toPeticion(): ExperienciaRequest {
    const rawValue = this.formulario.getRawValue();
    return {
      tipo: rawValue.tipo,
      titulo: rawValue.titulo.trim(),
      organizacion: rawValue.organizacion.trim() || null,
      url: rawValue.url.trim() || null,
      fechaInicio: rawValue.fechaInicio || null,
      fechaFin: rawValue.fechaFin || null,
      descripcion: rawValue.descripcion.trim() || null,
      habilidades: habilidadesToLista(rawValue.habilidades) // de texto a lista
    };
  }
}
