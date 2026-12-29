import { HttpErrorResponse } from "@angular/common/http";

export function mensajeErrorGeneral(err: HttpErrorResponse): string {
    if ([0, 502, 503, 504].includes(err.status)) {
      return 'No se ha podido conectar con el servidor';
    }
    return 'Ha ocurrido un error. Inténtalo de nuevo mas tarde.';
  }