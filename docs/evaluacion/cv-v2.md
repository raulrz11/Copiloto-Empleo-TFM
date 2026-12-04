## Prueba 3 · prompt v2 + num-ctx 8192
- Modelo: Llama 3.2 3B (Q4_K_M), temperatura 0
- Tiempo: 1 min 3 s

### Mejoras respecto a la v1
- Fechas del proyecto: ahora vacías (en la v1 se inventaba la fecha de inicio).
- Organización del proyecto: tomada del CV ("Proyecto de Fin de Grado (DAW)") en lugar
  de repetir el título.
- Habilidades de la experiencia de FontVenta: ahora incluye .NET, Visual Basic y SQL Server.

### Empeoramientos
- Habilidades por experiencia: copia casi toda la lista general en cada experiencia
  (Viewnext pasa de 1 habilidad inventada a 13, ninguna mencionada en su texto).

### Sin cambios
- Formación: sigue sin extraer ninguna titulación.
- Certificado de idiomas (B2): no aparece.
- Resumen: copiado literalmente del CV, en primera persona.
- Descripciones: solo recogen el primer punto de cada experiencia.
- Fechas de fin: último día del mes en vez del día 01.
- Habilidades generales: siguen faltando .NET, Visual Basic, SQL Server e idiomas.

### Conclusión
El prompt más detallado corrige algunas alucinaciones concretas (fechas, organización),
pero el modelo de 3B ignora varias de las instrucciones más importantes y una regla
nueva sobre habilidades provoca el efecto contrario al buscado. Con un modelo pequeño,
añadir más reglas no resuelve el problema.

Siguiente prueba: mismo prompt (v2) con un modelo mayor (Qwen 2.5 7B).