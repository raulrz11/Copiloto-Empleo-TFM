## Prueba 4 · prompt v2 + num-ctx 8192 · Qwen 2.5 7B
- Modelo: Qwen 2.5 7B Instruct (Q4_K_M), temperatura 0
- Tiempo: 4 min 10,6 s (procesador: CPU/GPU según `ollama ps`)

### Mejoras respecto a la prueba 3 (Llama 3.2 3B)
- Formación: extrae 3 de las 4 titulaciones (DAW, DAM, ESO/Bachillerato) con su centro.
- Descripciones: recogen todos los puntos de cada experiencia.
- Habilidades por experiencia: salen del texto de cada experiencia; las del proyecto son exactas.
- Habilidades generales: incluye .NET y Visual Basic.

### Errores
- Grave: asigna al proyecto Aula Virtual la organización y las fechas del máster
  (mezcla dos elementos del CV). Dato falso pero plausible.
- El máster no aparece como formación.
- Fechas inventadas en la ESO/Bachillerato (el CV no las tiene).
- Resumen copiado literalmente, en primera persona.
- Faltan el certificado B2, los idiomas y SQL Server en las habilidades generales.
- Fechas de fin con el último día del mes.
- Menores: el sector incluido en el título de una experiencia; descripción del DAW
  tomada del resumen del CV.

### Conclusión
El modelo de 7B mejora mucho la cobertura (formación, descripciones, habilidades) y sigue
mejor el prompt, pero introduce un error de atribución más difícil de detectar y es
inviable en tiempo en este equipo (~9 veces más lento que el de 3B).

## Resumen de las pruebas

| Prueba | Modelo | Prompt | Tiempo | Formación | Habilidades por experiencia | Alucinaciones |
| --- | --- | --- |--------| --- | --- | --- |
| 1 | Llama 3.2 3B | v1 | 27,8 s | 0/4 | 1 inventada | Fecha y organización del proyecto |
| 2 | Llama 3.2 3B | v1 + contexto 8192 | 52.5 s | Idéntico a la prueba 1 | | |
| 3 | Llama 3.2 3B | v2 | 1 min 3 s | 0/4 | Copia la lista general | Corrige fechas y organización |
| 4 | Qwen 2.5 7B | v2 | 4 min 10 s | 3/4 | Correctas | Mezcla proyecto y máster; fechas de la ESO |