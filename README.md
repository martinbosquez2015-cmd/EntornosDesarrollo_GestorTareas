# Task List — Refactorización Orientada al Dominio

Evolución de una aplicación de consola para la gestión de tareas aplicando **Diseño Guiado por el Dominio (DDD táctico)**, **SOLID**, **Separación Comando-Consulta (CQS)** y eliminación progresiva de la **Obsesión por los Tipos Primitivos (*Primitive Obsession*)**.

---

## 1. Diagnóstico Inicial y Problemática

El código base original concentraba toda la responsabilidad en `TaskList` y `Task`, presentando varios problemas estructurales:

* **Obsesión por primitivos**: Uso generalizado de `long`, `String`, `boolean` y colecciones genéricas (`Map<String, List<Task>>`) para representar conceptos del negocio como identificadores, nombres de proyecto, descripciones y estados.
* **Acoplamiento con infraestructura**: La lógica de negocio estaba mezclada directamente con `BufferedReader`, `PrintWriter` y el parseo de cadenas de entrada/salida.
* **Ruptura de encapsulamiento**: `Task` exponía getters primitivos y mutadores directos (`setDone`), obligando a `TaskList` a operar sobre los datos internos de las entidades.

---

## 2. Arquitectura y Frontera de Tipos Primitivos

Para garantizar un modelo expresivo y desacoplado, se dividió la aplicación en dos capas bien definidas:

### 2.1. Capa de Dominio (`com.codurance.training.tasks.domain`)
Libre de dependencias de entrada/salida y de tipos primitivos en sus firmas públicas:
* **Objetos de Valor (*Value Objects*)**:
  * `TaskId`: Encapsula la identidad de una tarea, validando en su construcción que sea alfanumérica (`[A-Za-z0-9]+`) sin espacios ni caracteres especiales. Soporta tanto generación secuencial (`TaskId.sequential`) como identificadores personalizados (`TaskId.from`).
  * `ProjectName`: Representa el nombre válido de un proyecto, garantizando que no sea nulo ni vacío.
  * `TaskDescription`: Encapsula el texto descriptivo de una tarea y su invariante de no vacío.
  * `Deadline`: Modela una fecha límite opcional en formato ISO (`yyyy-MM-dd`) y concentra la lógica de comparación temporal (`isOn`, `isBefore`).
  * `CreationDate`: Registra de forma inmutable la fecha de asignación/creación de cada tarea para permitir ordenación y agrupación cronológica.
* **Entidades y Agregados**:
  * `Task`: Oculta su estado interno (`id`, `description`, `done`, `deadline`, `createdAt`) y expone operaciones del negocio (`markAsDone`, `markAsPending`, `assignDeadline`, `hasId`, `isPendingDueOn`).
  * `Project`: Agrupa las tareas pertenecientes a un proyecto y encapsula operaciones sobre su colección interna (`addTask`, `markTaskAsDone`, `markTaskAsPending`, `assignDeadline`, `deleteTask`, `hasTask`).
  * `TaskBook`: Actúa como raíz de agregado de la aplicación, coordinando proyectos, unicidad de identificadores y ejecución de consultas/comandos.
* **Abstracciones y Polimorfismo**:
  * `TodayProvider`: Desacopla la obtención de la fecha actual (`LocalDate.now()`), permitiendo pruebas deterministas sin depender del reloj del sistema.
  * `TaskViewStrategy`: Interfaz extensible (*Open/Closed Principle*) con implementaciones específicas para cada modo de visualización (`ViewByProject`, `ViewByCreationDate`, `ViewByDeadline`).

### 2.2. Capa de Infraestructura / CLI (`com.codurance.training.tasks` y `...infrastructure`)
Actúa como frontera técnica encargada de serializar y deserializar datos desde y hacia la consola:
* `TaskList`: Adaptador de línea de comandos que lee la entrada estándar, traduce las cadenas de texto a *Value Objects* y delega las acciones en `TaskBook`.
* `ConsolePresenter`: Implementa las interfaces de renderizado y notificación del dominio (`ProjectRenderer`, `TodayTaskRenderer`, `TaskFeedback`, `ViewRenderer`), aislando por completo el formato de impresión por consola.

---

## 3. Principios de Ingeniería Aplicados

* **Separación Comando-Consulta (CQS)**: Los comandos que modifican el estado del sistema (`addProject`, `addTask`, `check`, `uncheck`, `assignDeadline`, `delete`) tienen retorno `void` y comunican incidencias de negocio mediante el puerto `TaskFeedback`. Las consultas (`showAll`, `showToday`, `view`) no producen efectos secundarios.
* **Ocultación de estado y salida controlada**: En lugar de exponer getters que devuelvan `String` o `long` crudos, los *Value Objects* y entidades proyectan sus datos hacia interfaces de renderizado (`writeTo`, `renderTo`) únicamente en la frontera con la capa de presentación.
* **Abierto/Cerrado (OCP)**: Incorporar nuevas agrupaciones o criterios de listado solo requiere añadir una nueva implementación de `TaskViewStrategy` sin modificar `TaskBook` ni las entidades existentes.

---

## 4. Comandos Disponibles

| Comando | Descripción |
| :--- | :--- |
| `add project <project name>` | Crea un nuevo proyecto. |
| `add task <project name> <description>` | Añade una tarea con identificador secuencial automático. |
| `add task <project name> id:<ID> <description>` | Añade una tarea con identificador alfanumérico personalizado (sin espacios ni símbolos). |
| `check <task ID>` | Marca una tarea como completada. |
| `uncheck <task ID>` | Marca una tarea como pendiente. |
| `deadline <task ID> <yyyy-MM-dd>` | Asigna una fecha límite a una tarea existente. |
| `today` | Lista las tareas pendientes cuya fecha límite coincide con el día actual. |
| `delete <task ID>` | Elimina permanentemente la tarea asociada al `<task ID>`. |
| `view by project` | Muestra las tareas agrupadas por proyecto. |
| `view by date` | Muestra las tareas agrupadas por fecha de creación/asignación. |
| `view by deadline` | Muestra las tareas agrupadas por fecha límite. |
| `show` | Alias de visualización por proyecto. |
| `help` | Muestra la lista de comandos disponibles. |
| `quit` | Finaliza la ejecución de la aplicación. |

---

## 5. Estrategia de Pruebas y Ejecución

La evolución del sistema se respaldó mediante dos niveles de pruebas automatizadas con **JUnit 4** y **Hamcrest**:
1. **Pruebas de sistema (`ApplicationTest`)**: Validan el flujo completo de entrada/salida por consola (`stdin`/`stdout`), garantizando que las refactorizaciones no alteran el comportamiento observable.
2. **Pruebas unitarias de dominio (`domain/*Test`)**: Verifican de forma rápida y aislada las reglas de validación de los *Value Objects* (`TaskIdTest`, `ProjectNameTest`, `TaskDescriptionTest`, `DeadlineTest`) y las reglas de negocio de `TaskBook` (`TaskBookTest`, `TaskBookTodayTest`, `CustomTaskIdTest`).

### Ejecutar la suite de pruebas
```bash
mvn test
```

![alt text](image.png)
