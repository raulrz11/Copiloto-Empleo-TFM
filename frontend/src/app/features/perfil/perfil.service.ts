import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map, Observable } from 'rxjs';
import { ExperienciaResponse, HabilidadResponse, PerfilRequest, PerfilResponse, ExperienciaRequest, HabilidadRequest, PerfilPropuesto } from './perfil.models';

@Injectable({
  providedIn: 'root'
})
export class PerfilService {
    private readonly http = inject(HttpClient);

    readonly apiUrl = '/api/perfil';

    //-- Perfil --//

    obtenerPerfil(): Observable<PerfilResponse> {
        return this.http.get<PerfilResponse>(this.apiUrl);
    }

    actualizarPerfil(data: PerfilRequest): Observable<PerfilResponse> {
        return this.http.put<PerfilResponse>(this.apiUrl, data);
    }

    //-- Experiencias --//

    listarExperiencias(): Observable<ExperienciaResponse[]> {
        return this.http.get<ExperienciaResponse[]>(`${this.apiUrl}/experiencias`);
    }

    obtenerExperiencia(id: number): Observable<ExperienciaResponse> {
        return this.http.get<ExperienciaResponse>(`${this.apiUrl}/experiencias/${id}`);
    }

    crearExperiencia(data: ExperienciaRequest): Observable<ExperienciaResponse> {
        return this.http.post<ExperienciaResponse>(`${this.apiUrl}/experiencias`, data);
    }

    actualizarExperiencia(id: number, data: ExperienciaRequest): Observable<ExperienciaResponse> {
        return this.http.put<ExperienciaResponse>(`${this.apiUrl}/experiencias/${id}`, data);
    }

    eliminarExperiencia(id: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/experiencias/${id}`);
    }

    //-- Habilidades --//

    listarHabilidades(): Observable<HabilidadResponse[]> {
        return this.http.get<HabilidadResponse[]>(`${this.apiUrl}/habilidades`);
    }

    crearHabilidad(data: HabilidadRequest): Observable<HabilidadResponse> {
        return this.http.post<HabilidadResponse>(`${this.apiUrl}/habilidades`, data);
    }

    eliminarHabilidad(id: number): Observable<void> {
        return this.http.delete<void>(`${this.apiUrl}/habilidades/${id}`);
    }

    //-- CV --//

    // No se devuelve como CvResponse, solo necesita saber que ha ido todo bien
    subirCv(file: File): Observable<void> {
        const formData = new FormData();
        formData.append('file', file); // mismo nombre que @RequestParam("file") en el backend
        return this.http.post(`${this.apiUrl}/cv`, formData).pipe(map(() => undefined));
    }

    generarPropuesta(): Observable<PerfilPropuesto> {
        return this.http.post<PerfilPropuesto>(`${this.apiUrl}/cv/propuesta`, null);
    }

    // No se devuelve como PerfilResponse, la pagina recarga todo
    guardarPropuesta(propuesta: PerfilPropuesto): Observable<void> {
        return this.http.post(`${this.apiUrl}/cv/propuesta/guardar`, propuesta).pipe(map(() => undefined));
    }
}
