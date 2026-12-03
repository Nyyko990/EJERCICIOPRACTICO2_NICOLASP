# Cine Luciérnaga
Caso Práctico 2 
## Requisitos
- Java 21 o superior
- Maven 3.9 o superior
- MySQL 8.0 o superior
- Spring Boot 4.1.1, Java 21, Maven, Thymeleaf, Spring Data JPA, Spring Security, MySQL 8, Bootstrap 5.

## Crear la base de datos

1. Abrir `cine.sql` (raíz del proyecto) en MySQL Workbench.
2. Ejecutarlo completo. Crea las tablas y los datos de prueba (roles, usuarios, películas y funciones).
3. Las funciones de prueba quedan con fechas a 7, 8 y 9 días desde el día en que se importa el script.

Las credenciales no están en el repositorio. Crear el archivo
`src/main/resources/application-local.properties` (ignorado por git) con:

```properties
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_CLAVE
```

## EJECUTAR EN NETBEANS
## Cuentas de prueba

| Rol     | Correo                 | Contraseña  | Después del login |
|---------|------------------------|-------------|-------------------|
| ADMIN   | admin@cine.example     | `Cine2026!` | Panel `/admin`    |
| USUARIO | usuario@cine.example   | `Cine2026!` | Cartelera         |

Cualquier persona puede crear una cuenta en **Crear cuenta**; el registro público siempre asigna el rol USUARIO.

## Qué puede hacer cada rol

- **Visitante:** inicio con tráiler, cartelera con filtros (rango de fechas, género y parte del título), contacto, registro e inicio de sesión.
- **USUARIO:** reservar entradas desde la cartelera, ver **Mis reservas**, ver la confirmación de cada reserva y cancelarla antes de que empiece la función.
- **ADMIN:** panel con totales y mantenimiento de películas, funciones y usuarios (listar, consultar, crear, editar y desactivar).
