import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators, AbstractControl, ValidationErrors } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { HttpErrorResponse } from '@angular/common/http';

// Validator del grupo, para comprobar que las contraseñas coinciden
// Va fuera porque no usa nada del componente (this), y ademas puede ser reutilizado
function passwordsMatch(form: AbstractControl): ValidationErrors | null {
    const password = form.get('password')?.value;
    const confirmPassword = form.get('confirmPassword')?.value;
    return password === confirmPassword ? null : { passwordsMismatch: true };
  }

@Component({
  imports: [ ReactiveFormsModule, RouterLink ],
  selector: 'app-registro',
  styleUrl: './registro.scss',
  templateUrl: './registro.html',
})
export class Registro {

  private readonly fb = inject(FormBuilder);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly loading = signal(false);
  readonly errorGeneral = signal<string | null>(null);

  readonly formulario = this.fb.nonNullable.group({
    nombre: ['', [
      Validators.required, 
      Validators.maxLength(100),
      Validators.pattern(/\S/)]],
    email: ['', [
      Validators.required, 
      Validators.email, 
      Validators.pattern(/^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/)]],
    password: ['', [
      Validators.required, 
      Validators.minLength(8), 
      Validators.maxLength(72), 
      Validators.pattern(/^(?=.*[A-Z])(?=.*[a-z])(?=.*\d).+$/)]],
    confirmPassword: ['', 
      Validators.required]
  }, {
    // Para validar dos campos relacionados, lo correcto es que la validacion este en el grupo que contiene esos campos
    validators: passwordsMatch
  });


  //-- Mensajes de error por campo --//

  // Record<string, string> es lo mismo que { [key: string]: string } -> (clave: mensaje del error)
  // Es como un Map de java, por ejemplo: { email: 'Ya existe una cuenta con ese email' }
  private readonly mensajesErroresCampo: Record<string, Record<string, string>> = {
    nombre: {
      required: 'El nombre es obligatorio',
      maxlength: 'El nombre no puede tener más de 100 caracteres',
      pattern: 'El nombre no puede estar vacío'
    },
    email: {
      required: 'El email es obligatorio',
      email: 'El email no es válido (Ej: usuario@dominio.extension)',
      pattern: 'El email no es válido (Ej: usuario@dominio.extension)',
      emailExists: 'Ya existe una cuenta con ese email'
    },
    password: {
      required: 'La contraseña es obligatoria',
      minlength: 'La contraseña debe tener al menos 8 caracteres',
      maxlength: 'La contraseña no puede tener más de 72 caracteres',
      pattern: 'Debe contener al menos una mayúscula, una minúscula y un número'
    },
    confirmPassword: {
      required: 'La confirmación de la contraseña es obligatoria'
    }
  };
  
  enviar(): void {
    if (this.formulario.invalid) {
      this.formulario.markAllAsTouched();
      return;
    }

    this.loading.set(true);
    this.errorGeneral.set(null);

    // Sacamos solo lo que espera el backend, la confirmación de contraseña no se envía
    const { nombre, email, password } = this.formulario.getRawValue();

    this.authService.registro({ nombre, email, password }).subscribe({
        next: () => this.router.navigate(['/perfil']),
        error: (err: HttpErrorResponse) => {
          // Primero comprobamos y mostramos si el email ya existe
          // Podriamos comprobar si existe el email en el backend con existsByEmail(), pero con el UNIQUE en la base de datos ya es suficiente
          // Va dentro del metodo enviar para poder mostrarlo debajo del campo del email y no como error general
          // Tambien podria sacarse a un metodo privado del componente para no inyectarlo directamente aqui
          if (err.status === 409) {
            const email = this.formulario.get('email');
            // Siempre que pongamos setErrors,...
            email?.setErrors({ emailExists: true });
            // ...debemos marcar el campo como tocado para que se muestre el error
            email?.markAsTouched();
          } else {
            this.errorGeneral.set(this.mensajeErrorGeneral(err));
          }
          this.loading.set(false);
        }
    });
  }

  
  // AMBOS ESTAN SACADOS EN FUNCIONES EXTERNAS, PERO LOS MANTENGO EN ESTE COMPONENTE PARA ENTENDER DE DONDE VIENEN LOS MENSAJES DE ERROR

  //-- Errores de campo --//

  // Mensaje del primer error de un campo (validadores del frontend o errores puestos a mano, como emailExists)
  // El error del grupo (passwordsMismatch) no está en ningún campo, por eso se comprueba en la plantilla
  protected getMensajeErrorCampo(campo: string): string | null {
    // Buscamos el campo
    const control = this.formulario.get(campo);

    if (control?.touched && control?.errors) {
      // Cogemos el primer error
      const primerError = Object.keys(control?.errors)[0];
      // Devolvemos el mensaje correspondiente al primer error encontrado
      return this.mensajesErroresCampo[campo]?.[primerError] ?? "Campo inválido";
    }

    return null;
  }

  //-- Errores generales --//

  private mensajeErrorGeneral(err: HttpErrorResponse): string {
    if (err.status === 400) {
      return 'Revisa los datos ingresados';
    }
    if ([0, 502, 503, 504].includes(err.status)) {
      return 'No se ha podido conectar con el servidor';
    }
    return 'Ha ocurrido un error. Inténtalo de nuevo mas tarde.';
  }
}
