import { AbstractControl } from "@angular/forms";

export function mensajeErrorCampo(control: AbstractControl | null, mensaje: Record<string, string>): string | null {
    if (control?.touched && control?.errors) {
      // Cogemos el primer error
      const primerError = Object.keys(control?.errors)[0];
      // Devolvemos el mensaje correspondiente al primer error encontrado
      return mensaje[primerError] ?? "Campo inválido";
    }

    return null;
}