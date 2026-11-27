
# PA4 - Sistema de Pedidos

## Supervisión y revisión transaccional de pedidos

**Curso:** Desarrollo de Aplicaciones Empresariales Avanzado - ISIL
**Estudiante:** Franco Jumpa
**Rama:** feature/pa4-jumpa

## 1. Descripción del proyecto

El proyecto amplía el Sistema de Pedidos desarrollado en las sesiones anteriores, incorporando un módulo de supervisión que permite consultar pedidos pendientes, registrar observaciones y marcar pedidos como revisados.

La solución integra Spring MVC, Spring Security, Spring Data JPA, Spring JDBC y servicios REST mediante Spring RestClient.

## 2. Objetivos

- Implementar la revisión transaccional de pedidos.
- Garantizar la atomicidad de las operaciones de escritura.
- Evitar revisiones duplicadas.
- Validar identificadores y observaciones.
- Implementar una interfaz de supervisión mediante JSP.
- Exponer servicios REST de revisión y estadísticas.
- Gestionar la indisponibilidad del servicio de reportes.
- Verificar el comportamiento mediante pruebas automatizadas.

## 3. Tecnologías utilizadas

| Tecnología | Finalidad |
|---|---|
| Java 21 | Lenguaje de programación |
| Spring Boot | Framework de aplicaciones |
| Spring MVC | Controladores web |
| Spring Security | Autenticación, autorización y CSRF |
| Spring Data JPA | Persistencia de pedidos |
| Spring JDBC | Revisiones y consultas SQL |
| Spring RestClient | Comunicación HTTP |
| JSP y JSTL | Interfaz de usuario |
| MySQL | Base de datos principal |
| H2 | Base de datos para pruebas |
| JUnit 5 | Pruebas automatizadas |
| Mockito | Simulación de dependencias |
| MockMvc | Pruebas de controladores |
| Maven | Gestión de dependencias |
| Git y GitHub | Control de versiones |
| WildFly | Servidor del servicio de inventario |

## 4. Arquitectura de la solución

```mermaid
flowchart TD
    A[Navegador] --> B[Spring Security]
    B --> C[DispatcherServlet]
    C --> D[SupervisionController]
    D --> E[PedidoRevisionService]
    E --> F[PedidoRevisionJdbcRepository]
    F --> G[(MySQL pedidosdb)]
    D --> H[PedidoReporteRestClient]
    H -->|HTTP JSON| I[PedidoRevisionReporteController]
    I --> J[PedidoRevisionReporteService]
    J --> K[PedidoRevisionReporteJdbcRepository]
    K --> G
    C --> L[PedidoController]
    L --> M[PedidoService]
    M --> N[PedidoRepository JPA]
    N --> G
    M --> O[InventarioRestClient]
    O -->|HTTP| P[Inventario Service WildFly]
```

### Servicios participantes

| Servicio | Puerto | Responsabilidad |
|---|---:|---|
| sistema-pedidos-springboot | 8081 | Registro y supervisión de pedidos |
| inventario-service | 8082 | Consulta y reserva de productos |
| pedidos-reportes-service | 8083 | Consultas REST y estadísticas |

El sistema principal y el servicio de reportes utilizan la misma base de datos MySQL.

## 5. Implementación de la PA4

### 5.1. Persistencia

Se incorpora el atributo revisado a la entidad Pedido, con valor inicial false.

Se incorpora la tabla pedido_revision para almacenar:

- Identificador de la revisión.
- Identificador del pedido.
- Observación.
- Fecha de revisión.

La tabla contiene una clave foránea hacia pedido y una restricción UNIQUE sobre pedido_id para evitar revisiones duplicadas.

### 5.2. Repositorio JDBC

PedidoRevisionJdbcRepository implementa las operaciones necesarias para:

- Verificar la existencia del pedido.
- Actualizar el estado revisado.
- Registrar la observación y fecha de revisión.

Las operaciones utilizan consultas SQL parametrizadas mediante JdbcTemplate.

### 5.3. Servicio transaccional

PedidoRevisionService contiene las validaciones y reglas de negocio.

La anotación @Transactional permite ejecutar la actualización del pedido y el registro de la revisión dentro de una misma transacción.

Si ocurre una excepción durante el registro de la revisión, se revierte la actualización del pedido mediante rollback.

La transacción es local a la base de datos y no incluye llamadas HTTP a servicios externos.

### 5.4. Controlador MVC

SupervisionController gestiona:

- Consulta de pedidos.
- Registro de observaciones.
- Mensajes de éxito y error.
- Comunicación con el servicio transaccional.
- Consumo HTTP del servicio de reportes.

Se utiliza el patrón Post/Redirect/Get para evitar el reenvío accidental del formulario.

### 5.5. Vista JSP

El archivo supervision-pedidos.jsp presenta la información de los pedidos, su estado de revisión y las acciones correspondientes.

Los formularios mantienen la protección CSRF de Spring Security.

### 5.6. Servicio REST de reportes

Se incorporan los siguientes componentes:

- PedidoRevisionReporteController.
- PedidoRevisionReporteService.
- PedidoRevisionReporteJdbcRepository.
- PedidoRevisionDto.
- EstadisticasRevisionDto.

El servicio consulta la información mediante Spring JDBC y devuelve representaciones JSON.

### 5.7. Cliente HTTP

PedidoReporteRestClient consume los endpoints de revisión y estadísticas.

Se utilizan DTO de transporte independientes de las entidades JPA.

La indisponibilidad del servicio externo se gestiona mediante PedidoReporteNoDisponibleException, evitando mostrar detalles técnicos al usuario.

## 6. Requisitos de ejecución

- JDK 21.
- Maven o Maven Wrapper.
- MySQL 8.
- IntelliJ IDEA.
- Git.
- WildFly para inventario-service.
- Puertos 8081, 8082 y 8083 disponibles.

Verificar Java:

```powershell
java -version
```

## 7. Configuración de la base de datos

La base de datos utilizada es pedidosdb.

En MySQL Workbench:

```sql
CREATE DATABASE IF NOT EXISTS pedidosdb;
USE pedidosdb;
```

La tabla pedido debe existir antes de aplicar los cambios de la PA4.

Si la columna revisado todavía no existe, ejecutar una sola vez:

```sql
ALTER TABLE pedido
ADD COLUMN revisado BOOLEAN NOT NULL DEFAULT FALSE;
```

Crear la tabla de revisiones:

```sql
CREATE TABLE IF NOT EXISTS pedido_revision (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pedido_id BIGINT NOT NULL,
    observacion VARCHAR(255) NOT NULL,
    fecha_revision DATETIME NOT NULL,
    CONSTRAINT fk_pedido_revision
        FOREIGN KEY (pedido_id) REFERENCES pedido(id),
    CONSTRAINT uk_pedido_revision UNIQUE (pedido_id)
);
```

Verificar la estructura:

```sql
DESCRIBE pedido;
DESCRIBE pedido_revision;
SHOW CREATE TABLE pedido_revision;
```

## 8. Variables de entorno

Configurar las credenciales en PowerShell antes de iniciar cada aplicación Spring Boot.

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/pedidosdb?serverTimezone=America/Lima"
$env:DB_USERNAME="spedidos_app"
$env:DB_PASSWORD="<contraseña-local>"
$env:PEDIDOS_OPERADOR_PASSWORD="<clave-operador>"
$env:PEDIDOS_CONSULTA_PASSWORD="<clave-consulta>"
```

Reemplazar los valores de ejemplo por las credenciales correspondientes al entorno local.

No almacenar contraseñas reales en GitHub.

Si se utiliza IntelliJ IDEA para iniciar las aplicaciones, configurar las variables en Run/Debug Configurations.

## 9. Orden de ejecución

### Paso 1: MySQL

Iniciar MySQL y verificar la existencia de pedidosdb y sus tablas.

### Paso 2: Inventario

Abrir inventario-service, ubicado en Sesión 4.

Iniciar el servicio mediante WildFly con su configuración de base de datos correspondiente.

Puerto: 8082.

### Paso 3: Reportes

Abrir pedidos-reportes-service, ubicado en Sesión 12.

Configurar las variables de entorno y ejecutar:

```powershell
.\mvnw.cmd spring-boot:run
```

Puerto: 8083.

### Paso 4: Sistema de pedidos

Abrir sistema-pedidos-springboot, ubicado en Sesión 5.

Configurar las variables de entorno y ejecutar:

```powershell
.\mvnw.cmd spring-boot:run
```

Puerto: 8081.

Cada aplicación debe ejecutarse en una terminal o configuración independiente.

## 10. Rutas del sistema

### Aplicación web

| Método | Ruta | Función |
|---|---|---|
| GET | /pedidos | Listar pedidos |
| POST | /pedidos | Registrar pedido |
| GET | /supervision/pedidos | Consultar supervisión |
| POST | /supervision/pedidos/{id}/revisar | Registrar revisión |
| GET | /login | Autenticación |
| POST | /logout | Cierre de sesión |

URL principal:

http://localhost:8081/sistema-pedidos/pedidos

Módulo de supervisión:

http://localhost:8081/sistema-pedidos/supervision/pedidos

### API REST de reportes

| Método | Ruta | Función |
|---|---|---|
| GET | /api/v1/pedidos/revisiones?estado=PENDIENTE | Consultar pendientes |
| GET | /api/v1/pedidos/revisiones?estado=REVISADO | Consultar revisados |
| GET | /api/v1/pedidos/estadisticas/revisiones | Consultar estadísticas |

URL base:

http://localhost:8083/pedidos-reportes-service

### Ejemplo de consulta de pedidos revisados

http://localhost:8083/pedidos-reportes-service/api/v1/pedidos/revisiones?estado=REVISADO

Ejemplo ilustrativo de respuesta:

```json
[
  {
    "id": 1,
    "cliente": "Ana Torres",
    "productoNombre": "Laptop",
    "cantidad": 1,
    "total": 2500.00,
    "revisado": true,
    "observacion": "Pedido verificado correctamente",
    "fechaRevision": "2026-11-27T10:30:00"
  }
]
```

### Ejemplo de estadísticas

http://localhost:8083/pedidos-reportes-service/api/v1/pedidos/estadisticas/revisiones

Ejemplo ilustrativo:

```json
{
  "totalPedidos": 10,
  "totalRevisados": 4,
  "totalPendientes": 6,
  "porcentajeRevisado": 40.00
}
```

Los valores reales dependen de los registros almacenados en MySQL.

## 11. Seguridad

Se conservan los roles existentes de Spring Security.

| Operación | OPERADOR | CONSULTA |
|---|---|---|
| Consultar pedidos | Permitido | Permitido |
| Consultar supervisión | Permitido | Permitido |
| Registrar pedidos | Permitido | Denegado |
| Registrar revisiones | Permitido | Denegado |

Usuarios de laboratorio:

- operador: rol OPERADOR.
- consulta: rol CONSULTA.

Las contraseñas pueden configurarse mediante variables de entorno.

Se mantiene la autenticación por sesión, la autorización por roles y la protección CSRF.

## 12. Casos de verificación

| Caso | Escenario | Resultado esperado |
|---|---|---|
| 1 | Revisión válida | Pedido revisado y una revisión registrada |
| 2 | Revisión duplicada | Rechazo sin registros adicionales |
| 3 | Datos inválidos o pedido inexistente | Mensaje controlado sin modificaciones |
| 4 | Error durante el INSERT | Rollback de la actualización |
| 5 | Servicio de reportes no disponible | Manejo controlado de la indisponibilidad |

Consultas SQL de verificación:

```sql
SELECT id, cliente, revisado
FROM pedido;

SELECT *
FROM pedido_revision;

SELECT pedido_id, COUNT(*) AS cantidad
FROM pedido_revision
GROUP BY pedido_id
HAVING COUNT(*) > 1;
```

La última consulta no debe devolver registros duplicados.

## 13. Pruebas automatizadas

### Sistema de pedidos

Se implementaron pruebas en:

- PedidoRevisionServiceTest.
- PedidoReporteRestClientTest.

Las pruebas del servicio de revisión verifican:

1. Registro correcto de la revisión.
2. Rechazo de observación vacía.
3. Rechazo de revisión duplicada.
4. Rechazo de pedido inexistente.
5. Rechazo de identificador inválido.
6. Rollback ante un error de inserción.

También se incorporaron tres pruebas del cliente HTTP.

Ejecutar las pruebas específicas de la PA4:

```powershell
.\mvnw.cmd "-Dtest=PedidoRevisionServiceTest,PedidoReporteRestClientTest" test
```

Resultado obtenido:

```text
Tests run: 9
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

### Servicio de reportes

Desde pedidos-reportes-service ejecutar:

```powershell
.\mvnw.cmd clean test
```

Resultado obtenido:

```text
Tests run: 5
Failures: 0
Errors: 0
Skipped: 0
BUILD SUCCESS
```

### Resumen de resultados

| Proyecto | Pruebas ejecutadas | Fallos | Errores |
|---|---:|---:|---:|
| Sistema de pedidos - pruebas PA4 | 9 | 0 | 0 |
| Servicio de reportes | 5 | 0 | 0 |
| Total | 14 | 0 | 0 |

Las pruebas específicas de la PA4 fueron ejecutadas satisfactoriamente.

La suite completa del sistema principal presenta incompatibilidades con pruebas heredadas de sesiones anteriores. Por ello, no se afirma que la totalidad de las pruebas históricas haya sido superada.

## 14. Limitaciones

- La solución está diseñada para un entorno académico local.
- Los usuarios de laboratorio se administran en memoria.
- No se implementan transacciones distribuidas.
- El servicio de inventario permanece como aplicación externa.
- La disponibilidad de reportes depende del servicio ejecutado en el puerto 8083.
- Algunas pruebas heredadas requieren adaptación a la separación de servicios.
- Las credenciales reales deben mantenerse fuera del repositorio.

## 15. Conclusiones

La PA4 incorpora un módulo de supervisión de pedidos mediante una arquitectura por capas, integrando persistencia transaccional, Spring MVC, Spring Security y servicios REST.

El uso de Spring JDBC y @Transactional permite garantizar la consistencia de las operaciones locales de revisión.

La comunicación mediante Spring RestClient permite separar las responsabilidades de supervisión y reportes.

Las pruebas automatizadas ejecutadas permiten verificar las funcionalidades implementadas y el manejo de escenarios de error.

## 16. Referencias técnicas

- Spring Boot: https://docs.spring.io/spring-boot/
- Spring Framework: https://docs.spring.io/spring-framework/reference/
- Spring JDBC: https://docs.spring.io/spring-framework/reference/data-access/jdbc.html
- Spring Security: https://docs.spring.io/spring-security/reference/
- JUnit: https://junit.org/
- Mockito: https://site.mockito.org/
- MySQL: https://dev.mysql.com/doc/

## 17. Repositorio GitHub

https://github.com/francoj27/PA4-Sistema-Pedidos

Rama de desarrollo: feature/pa4-jumpa

Proyecto académico - ISIL - 2026-II.
