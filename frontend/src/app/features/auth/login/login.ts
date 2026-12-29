import { Component, inject, signal } from '@angular/core';
import { FormBuilder, Validators, ReactiveFormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { RouterLink } from '@angular/router';
import { AuthService } from '../../../core/auth/auth.service';
import { Router } from '@angular/router';

@Component({
  imports: [ ReactiveFormsModule, RouterLink ],
  selector: 'app-login',
  styleUrl: './login.scss',
  templateUrl: './login.html',
})
export class Login {
  
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  readonly formulario = this.fb.nonNullable.group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required]]
  });

  // Usamos un signal en este caso porque el error puede cambiar dinámicamente y queremos que la UI se actualice automáticamente cuando esto ocurra.
  // Angular solo repinta cuando algo le avisa de un cambio, y por ejemplo, asignar un valor a una variable no es un cambio, por eso usamos signal
  readonly error = signal<string | null>(null);

  readonly loading = signal(false);

  enviar(): void {
    if (this.formulario.invalid) {
      // Marcar todos los campos como tocados para mostrar los errores
      // El estado tocado se da cuando el usuario ha entrado y salido del campo
      this.formulario.markAllAsTouched();
      return;
    }

    this.error.set(null);
    this.loading.set(true);

    // getRawValue obtiene los valores actuales del formulario, incluyendo los campos deshabilitados
    this.authService.login(this.formulario.getRawValue()).subscribe({
        next: () => this.router.navigate(['/perfil']),
        error: (err: HttpErrorResponse) => {
          this.error.set(this.mensajeError(err));
          this.loading.set(false);
        }
    });
  }

  // Para el login basta con estos mensajes porque cubren los unicos casos posibles: credenciales incorrectas, servidor inaccesible y errores generales
  // No hacen falta los errores del backend, esos son necesarios en el registro
  // Queremos mensajes mas generales para no dar pistas de mas
  private mensajeError(err: HttpErrorResponse): string {
    if (err.status === 401) {
      return 'Email o contraseña incorrectos';
    }
    // Misma lógica que mensajeErrorGeneral (core/http/errores-http.ts); se repite aquí a propósito para ver todos los casos del login
    if ([0, 502, 503, 504].includes(err.status)) {
      return 'No se ha podido conectar con el servidor';
    }
    return 'Ha ocurrido un error, intentalo de nuevo mas tarde';
  }
  
}
