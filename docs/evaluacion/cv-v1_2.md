## Prueba 2 · prompt v1 + num-ctx 8192
- Tiempo: 52.5 s
- Resultado idéntico a la prueba 1 (temperatura 0).
- `ollama ps` confirma el contexto de 8192.
- Conclusión: el CV (~1.000–1.300 tokens) ya cabía en el contexto por defecto.
  Los fallos se deben al modelo o al prompt, no a que se recortara el texto.