# Task List — Refactorización y Evolución del Dominio

## 1. Decisiones de Modelado y Eliminación de Obsesión por Primitivos
- Se reemplazaron tipos primitivos y colecciones crudas en la API del dominio por Value Objects (`TaskId`, `ProjectName`, `TaskDescription`, `Deadline`, `CreationDate`) y entidades/agregados (`Task`, `Project`, `TaskBook`).
- Se aplicó CQS (Command-Query Separation) separando comandos (`void`) de consultas sin efectos secundarios.
- Se respetó la frontera de primitivos: los datos externos entran validados en los Value Objects y se ceden mediante callbacks/renderizadores sin exponer getters primitivos desde el dominio.

## 2. Aislamiento de la Capa de Infraestructura
- `TaskList` actúa como adaptador CLI (lectura de comandos y parseo inicial).
- `ConsolePresenter` encapsula la salida por consola y el formato de mensajes, implementando las interfaces de renderizado y notificación (`ProjectRenderer`, `TodayTaskRenderer`, `TaskFeedback`, `ViewRenderer`).
- `TodayProvider` abstrae la obtención de la fecha actual para permitir pruebas deterministas (`today` y `CreationDate`).

## 3. Funcionalidades Implementadas
- `deadline <ID> <date>`: asigna un `Deadline` a una tarea existente.
- `today`: muestra las tareas pendientes cuya fecha límite coincide con la fecha actual.
- IDs personalizables: identificadores alfanuméricos sin espacios ni caracteres especiales validados en `TaskId`.
- `delete <ID>`: elimina permanentemente la tarea identificada por `<ID>`.
- `view by project`, `view by date` y `view by deadline`: vistas extensibles mediante la estrategia `TaskViewStrategy`.