# Miniproyecto 3 — Bloques de memoria

Juego de memoria para un jugador hecho con JavaFX 17+. Permite guardar la partida en un archivo binario (serialización) y retomarla después de cerrar la aplicación.

**Autor:** Lesdny Yair Moreno (código 2536905) — trabajo individual.

## Requisitos
- JDK 17 o superior
- Maven (o el wrapper `mvnw` incluido)

## Cómo ejecutarlo
```bash
git clone https://github.com/6SOSA9/miniproyecto3-bloques-memoria.git
cd miniproyecto3-bloques-memoria
mvnw javafx:run
```
Pruebas: `mvnw clean test`

## Niveles
| Nivel | Tablero | Bloques | Parejas |
|---|---|---|---|
| Fácil | 2 × 4 | 8 | 4 |
| Intermedio | 4 × 4 | 16 | 8 |
| Avanzado | 4 × 6 | 24 | 12 |

## Estructura
- `modelo`: `Nivel`, `Juego` (lógica) y `PartidaGuardada` (objeto serializable).
- `persistencia`: `GestorArchivo` (ObjectOutputStream / ObjectInputStream con try con recursos).
- `vista`: `BloquesApp` (interfaz JavaFX construida por código).

## Guardado
Se serializa un objeto `PartidaGuardada` con el nivel, el símbolo de cada posición, las posiciones ya emparejadas y el número de intentos. El archivo es `partida.dat` en la carpeta de ejecución; cada guardado reemplaza el anterior. Al continuar, se verifica el tipo del objeto leído y se valida el estado (tamaño, símbolos por pares, intentos). Si el archivo falta o es inválido, se informa al jugador y puede iniciar una partida nueva.

## Resultado de las pruebas mínimas
| Caso | Qué se probó | Resultado esperado | Resultado obtenido |
|---|---|---|---|
| P01 | Parejas, niveles, símbolos iguales/distintos, clic repetido, tercer clic en la pausa | Todas las pruebas pasan | `mvnw clean test`: Tests run: 12, Failures: 0, Errors: 0 |
| P02 | Intermedio: 1 pareja, guardar, cerrar, reabrir, continuar y completar | Se conservan nivel, símbolos, parejas e intentos | Antes de cerrar: 3 intentos, 1 pareja. Tras continuar: 3 intentos, 1 pareja visible. Se completó con N intentos |
| P03 | Continuar sin archivo y con archivo inválido | Mensaje claro y se puede iniciar partida nueva | Sin archivo: «No hay una partida guardada». Con «hola» en partida.dat: mensaje de error y «Nueva partida» funcionó |
