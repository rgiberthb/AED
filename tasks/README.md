# Task List: de la obsesión por los primitivos a un modelo de dominio

Aplicación de consola para gestionar listas de tareas, refactorizada de forma incremental
para eliminar la *Primitive Obsession* y ampliada con plazos, tareas del día, IDs
personalizables, borrado y vistas.

## Uso

```bash
./run                 # compila, empaqueta y arranca la consola
mvn test              # ejecuta la suite completa
```

Requiere Java 17 o superior y Maven.

| Comando | Descripción |
|---|---|
| `add project <nombre>` | Crea un proyecto (el nombre no puede repetirse) |
| `add task <proyecto> <descripción>` | Crea una tarea con el siguiente ID numérico libre |
| `add task <proyecto> --id <ID> <descripción>` | Crea una tarea con un ID propio (solo letras y dígitos) |
| `check <ID>` / `uncheck <ID>` | Marca o desmarca una tarea |
| `deadline <ID> <yyyy-mm-dd>` | Asigna una fecha límite |
| `today` | Tareas pendientes que vencen hoy, por proyecto |
| `delete <ID>` | Elimina la tarea definitivamente |
| `view by project` | Tareas por proyecto (sustituye al antiguo `show`) |
| `view by date` | Tareas agrupadas por fecha de creación, de la más antigua a la más reciente |
| `view by deadline` | Tareas agrupadas por fecha límite; las que no tienen plazo, al final |
| `help` / `quit` | Ayuda / salir |

## Proceso seguido

El historial de commits refleja el ciclo **pruebas → refactorización → funcionalidad**:

1. Pruebas de sistema por consola que fijan el comportamiento original.
2. Refactorización del modelo (objetos de valor, entidades, agregado) y luego de la consola
   (comandos, parser, presentador), sin cambiar el comportamiento.
3. Cada funcionalidad se añade solo después de refactorizar la parte del código que toca.
   Por ejemplo, `Calendar` se introduce antes de `today` y `CreatedAt` antes de `view by date`.

## Arquitectura

```
com.codurance.training.tasks
├── TaskList                      raíz de composición y bucle de consola
├── domain                        modelo de negocio, sin E/S
│   └── report                    registros (DTO) de salida: Report, Section, TaskLine
├── application                   casos de uso: un Command por acción y el puerto ReportPresenter
└── infrastructure
    ├── console                   CommandParser, Arguments, ConsoleReportPresenter, Help
    └── time                      SystemCalendar
```

Las dependencias apuntan hacia el dominio: `infrastructure → application → domain`.
El dominio no conoce la consola ni el reloj del sistema.

### Aislamiento de la infraestructura

- **Entrada.** `CommandParser` es el único sitio que trabaja con texto. Divide la línea,
  convierte cada fragmento en su objeto de valor (`new TaskId("abc")`, una fecha
  `yyyy-mm-dd` en `Deadline`, etc.) y devuelve un `Command` ya expresado en el lenguaje del
  dominio. El formato de fecha es un detalle de serialización y por eso se interpreta aquí,
  no en `Deadline`.
- **Salida.** Las consultas del dominio devuelven un `Report`: registros inmutables sin
  comportamiento que llevan los datos ya serializados. `ConsoleReportPresenter`, que
  implementa el puerto `ReportPresenter`, los convierte en texto.
- **Tiempo.** El dominio pide la fecha a su propia abstracción `Calendar`. En producción se
  usa `SystemCalendar` y en las pruebas un calendario fijo (`() -> fecha`).
- **Errores.** Las reglas de negocio lanzan `DomainException` (`ProjectNotFound`,
  `TaskNotFound`, `DuplicateProject`, `DuplicateTaskId`, valores inválidos). Los errores de sintaxis se
  convierten en `UsageError`. El bucle de `TaskList` muestra el mensaje y sigue funcionando.

## Modelo de dominio

### Objetos de valor

Son inmutables, se validan al construirse y se comparan por valor.

| Objeto | Responsabilidad |
|---|---|
| `TaskId` | Solo letras y dígitos ASCII, sin espacios ni caracteres especiales |
| `Description` | Texto de la tarea, que no puede estar vacío |
| `ProjectName` | Nombre de proyecto, que no puede estar vacío |
| `Deadline` | Fecha límite opcional (Null Object `Deadline.none()`). Sabe si cae en un día (`falls`) y se ordena con las tareas sin plazo al final |
| `CreatedAt` | Fecha de creación, ordenable cronológicamente |

Siguiendo la idea de atraer comportamiento, la lógica que depende de cada dato vive en su
objeto de valor: el formato del ID en `TaskId` y la comprobación de si una fecha es la de
hoy en `Deadline`.

### Entidades y agregado

- **`Task`** es una entidad con identidad (`TaskId`). No tiene getters públicos. Su estado se
  modifica con comandos (`check`, `uncheck`, `assignDeadline`) y solo sale del dominio
  convertido en el registro `TaskLine`.
- **`Project`** es una entidad que agrupa tareas bajo un `ProjectName`.
- **`Projects`** es una colección de primera clase que envuelve el `Map` y mantiene el
  orden de creación.
- **`TaskBoard`** es la raíz del agregado y la única puerta de entrada al modelo. Sus
  comandos (`addProject`, `addTask`, `check`, `uncheck`, `assignDeadline`, `delete`) no
  devuelven nada. Su única consulta, `view(TaskView)`, no modifica el estado (CQS).
- **`TaskIdGenerator`** es la política de IDs automáticos. `SequentialTaskIdGenerator`
  genera 1, 2, 3… y `TaskBoard` salta los IDs ya ocupados por IDs personalizados.

### Objetos frente a estructuras de datos

Las clases con comportamiento (`Task`, `Project`, `TaskBoard` y los objetos de valor) ocultan
su estado. Los registros de `domain.report` (`Report`, `Section`, `TaskLine`) son lo
contrario: solo tienen métodos de lectura y ninguna lógica. Son el único medio para pasar
datos a la infraestructura y nunca se mezclan ambos papeles en una misma clase.

### Extensibilidad (abierto/cerrado)

- **Vistas.** `TaskView` es el eje de extensión. Las implementaciones actuales son
  `ByProjectView`, `DueTodayView`, `ByCreationDateView` y `ByDeadlineView`; las dos últimas
  comparten `GroupedView`, que agrupa por cualquier clave `Comparable`. Cada vista decide
  sus títulos; por ejemplo, «No deadline» lo pone `ByDeadlineView`, no el objeto de valor. Añadir una vista no
  modifica `TaskBoard`, y registrarla en la consola es una línea en la tabla de vistas del parser.
- **Comandos.** `CommandParser` asocia palabras clave con fábricas de `Command` en una tabla
  en lugar de usar un `switch`. Cada comando de aplicación tiene una única responsabilidad.

### Cómo se interpreta la frontera de los primitivos

- Los primitivos y las colecciones estándar solo aparecen en constructores, variables locales
  y campos privados del dominio, y libremente en `infrastructure`.
- Las API públicas del dominio reciben y devuelven objetos de dominio. Los predicados
  booleanos necesarios (`isPendingAndDueOn`, `falls`, `contain`…) son de paquete y no forman
  parte de la API pública.
- Hay tres excepciones deliberadas, todas impuestas por contratos estándar de Java:
  - `toString()` de los objetos de valor, que es su forma textual canónica y se usa para
    rellenar los DTO.
  - `compareTo()`, que devuelve `int` por el contrato de `Comparable`.
  - Los accesores de los registros DTO, que es justo para lo que existen.

## Pruebas

- **Sistema** (`ApplicationTest`): ejecutan `TaskList` con entrada y salida en memoria y un
  calendario fijo, y comprueban la salida exacta de la consola en cada comando, incluidos los
  errores.
- **Unitarias** (`domain/*Test`): cubren los objetos de valor (validación, igualdad y orden),
  la entidad `Task`, el generador de IDs y `TaskBoard` con sus vistas, comparando objetos `Report` sin pasar por
  la consola.
