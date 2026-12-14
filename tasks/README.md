# Task List

Aplicación de consola para gestionar tareas. Partía de un código con mucha obsesión por los
tipos primitivos (todo eran `String`, `long` y `Map`), así que lo he ido refactorizando poco a
poco hacia un modelo de dominio y, sobre eso, he añadido las funcionalidades nuevas.

## Cómo ejecutarlo

```bash
./run        # compila y arranca la consola
mvn test     # pasa las pruebas
```

Hace falta Java 17 o superior y Maven.

## Comandos

- `add project <nombre>`
- `add task <proyecto> <descripción>`: el ID se asigna solo (1, 2, 3…)
- `add task <proyecto> --id <ID> <descripción>`: con un ID propio, solo letras y números
- `check <ID>` / `uncheck <ID>`
- `deadline <ID> <yyyy-mm-dd>`
- `today`: tareas pendientes que vencen hoy
- `delete <ID>`
- `view by project`: sustituye al antiguo `show`
- `view by date`: agrupadas por fecha de creación
- `view by deadline`: agrupadas por fecha límite, con las que no tienen plazo al final
- `help`, `quit`

## Cómo lo he hecho

Primero escribí pruebas de sistema para fijar el comportamiento original. Después refactoricé
y, solo entonces, añadí las funcionalidades. Antes de cada funcionalidad refactorizaba
únicamente la parte del código que iba a tocar. Por ejemplo, introduje `Calendar` justo antes de
`today` y `CreatedAt` justo antes de `view by date`. Se puede seguir en el historial de commits.

## Estructura

```
TaskList          arranca la aplicación y lee los comandos
domain            el modelo, sin nada de consola
  report          los datos que salen hacia la consola
application       un comando por cada acción del usuario
infrastructure    consola (parser, impresión, ayuda) y reloj del sistema
```

## Objetos de valor y entidades

Objetos de valor (inmutables, se validan al crearse):

- `TaskId`: solo letras y números.
- `Description` y `ProjectName`: no pueden estar vacíos.
- `Deadline`: la fecha límite. Si no hay, se usa `Deadline.none()`. Sabe si cae en un día
  concreto.
- `CreatedAt`: la fecha de creación de la tarea.

He puesto las validaciones y la lógica de cada dato en su propio objeto. Por ejemplo, el formato
del ID se comprueba en `TaskId`, y si una fecha es la de hoy, en `Deadline`.

Entidades:

- `Task`: no tiene getters públicos. Se cambia con `check`, `uncheck` y `assignDeadline`.
- `Project`: un nombre y sus tareas.
- `TaskBoard`: el punto de entrada al modelo. Sus métodos o cambian el estado y no devuelven
  nada, o consultan sin cambiar nada (CQS). La única consulta es `view(...)`.

## Separar el dominio de la consola

- La consola es la única parte que trabaja con texto. `CommandParser` lee la línea, crea los
  objetos de valor y devuelve un `Command`. El formato de la fecha también se interpreta ahí.
- Para mostrar algo, el dominio devuelve un `Report`, que es solo un conjunto de records sin
  lógica (`Report`, `Section`, `TaskLine`), y `ConsoleReportPresenter` lo imprime. Así hay
  objetos con comportamiento por un lado y registros de datos por otro, sin mezclarlos.
- La fecha de hoy la pido a la interfaz `Calendar`. En la aplicación uso el reloj del sistema
  y en las pruebas una fecha fija.
- Los errores de negocio los he modelado como excepciones del dominio (`TaskNotFound`,
  `DuplicateTaskId`…) y la consola solo muestra su mensaje.

## Extensibilidad

He hecho que cada forma de ver las tareas implemente `TaskView` (`ByProjectView`, `DueTodayView`,
`ByCreationDateView` y `ByDeadlineView`), así que añadir una vista nueva no obliga a cambiar
`TaskBoard`. Los comandos los registro en una tabla del parser en vez de usar un `switch`.

## Sobre los primitivos

En el dominio he dejado los primitivos solo en constructores, variables locales y campos
privados. Hay algunas excepciones que vienen de Java y que he aceptado:

- `toString()` de los objetos de valor, que se usa para pasar los datos a los records.
- `compareTo()`, que devuelve un `int`.
- Algunos métodos internos que devuelven `boolean`, que son de paquete y no forman parte de la
  API pública.

## Pruebas

- `ApplicationTest`: pruebas de sistema que meten comandos por la consola y comprueban la
  salida.
- `domain/*Test`: pruebas unitarias de los objetos de valor, de `Task` y de `TaskBoard` con
  sus vistas.
