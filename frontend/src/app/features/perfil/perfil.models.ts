export type TipoExperiencia = 'LABORAL' | 'FORMACION' | 'PROYECTO' | 'OTRO';

export interface PerfilRequest {
  titulo: string | null;
  resumen: string | null;
}

export interface PerfilResponse {
  titulo: string | null;
  resumen: string | null;
  tieneCv: boolean;
  experiencias: ExperienciaResponse[];
  habilidades: HabilidadResponse[];
}

export interface ExperienciaRequest {
  tipo: TipoExperiencia;
  titulo: string;
  organizacion: string | null;
  url: string | null;
  fechaInicio: string | null;
  fechaFin: string | null;
  descripcion: string | null;
  habilidades: string[];
}

export interface ExperienciaResponse {
  id: number;
  tipo: TipoExperiencia;
  titulo: string;
  organizacion: string | null;
  url: string | null;
  fechaInicio: string | null;
  fechaFin: string | null;
  descripcion: string | null;
  habilidades: string[];
}

export interface HabilidadRequest {
  nombre: string;
}

export interface HabilidadResponse {
  id: number;
  nombre: string;
}

export interface PerfilPropuesto {
  titulo: string | null;
  resumen: string | null;
  experiencias: ExperienciaRequest[];
  habilidades: string[];
}