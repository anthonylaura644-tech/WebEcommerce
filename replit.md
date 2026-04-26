# ALL PROCESS S.A.C. — Spring Boot + Thymeleaf

Sistema web de gestión de pedidos para ALL PROCESS S.A.C., basado en el diseño de Figma.

## Stack
- Java 19 (GraalVM 22.3)
- Maven
- Spring Boot 3.2.5 (web, thymeleaf, data-jpa, validation, devtools)
- H2 in-memory database
- Servidor en puerto **5000**, address `0.0.0.0`

## Workflow
- `Start application` → `mvn spring-boot:run -q`
- Acceso: `http://localhost:5000`

## Roles y credenciales demo
| Rol         | Usuario     | Password   | Home redirect           |
|-------------|-------------|------------|-------------------------|
| ADMIN       | admin       | admin123   | `/admin/dashboard`      |
| TRABAJADOR  | trabajador  | trab123    | `/trabajador/dashboard` |
| CLIENTE     | adrian      | cli123     | `/cliente/inicio`       |

El interceptor `SecurityInterceptor` enforza el acceso por prefijo de URL:
- `/admin/**` → solo ADMIN
- `/trabajador/**` → solo TRABAJADOR
- `/cliente/**` → solo CLIENTE
Si alguien sin sesión visita una ruta protegida → redirect a `/login`. Si tiene rol distinto → redirect a su propio home.

## Arquitectura
```
src/main/java/com/allprocess/sac/
├── AllProcessApplication.java
├── config/
│   ├── DataSeeder.java          (datos demo: usuarios, clientes, productos, pedidos)
│   ├── SecurityInterceptor.java (control acceso por rol)
│   └── WebMvcConfig.java        (interceptor + injecta usuarioActual/rolActual/carritoCount)
├── controller/
│   ├── AuthController.java       (/login, /logout, helper homePorRol)
│   ├── HomeController.java       (/, /inicio → redirect por rol)
│   ├── cliente/ClienteController.java       (/cliente/*)
│   ├── trabajador/TrabajadorController.java (/trabajador/*)
│   └── admin/AdminController.java           (/admin/*)
├── model/   Usuario, RolUsuario, Cliente, Producto, Pedido, DetallePedido, EstadoPedido, CarritoItem
├── repository/   ClienteRepository, ProductoRepository, PedidoRepository, DetallePedidoRepository, UsuarioRepository
└── service/      ClienteService, ProductoService, PedidoService, UsuarioService, CarritoService (@SessionScope)
```

## Vistas por rol
**Cliente** (`/cliente/*`): inicio, catálogo, productos, carrito (con add/quitar/checkout), pedidos (mis pedidos), perfil.
**Trabajador** (`/trabajador/*`): dashboard, pedidos (gestión + nuevo), clientes (lista), stock, reportes, perfil.
**Admin** (`/admin/*`): todo lo de trabajador + CRUD completo de productos, clientes y usuarios.

Templates Thymeleaf bajo `src/main/resources/templates/{cliente,trabajador,admin}/`. Layout compartido en `templates/fragments/layout.html` con nav role-aware (switch por `${rolActual}`).

## Carrito de compras
- `CarritoService` es `@SessionScope` — cada cliente tiene su carrito en sesión.
- `POST /cliente/carrito/agregar` → agrega producto.
- `POST /cliente/carrito/checkout` → crea `Pedido` con estado PENDIENTE y vacía el carrito.

## Modelo de datos
- `Usuario.clienteId` enlaza un usuario CLIENTE a un registro `Cliente` (necesario para que sus pedidos y perfil resuelvan).
- `Pedido` tiene `numeroOrden` único generado por `PedidoService.generarNumeroOrden()` (`ORD-2026-001`...).

## Reglas de Thymeleaf 3.1
- Evitar `--` dentro de expresiones EL.
- Para clases condicionales complejas usar `th:if`/`th:unless` en vez de ternarios anidados en `${}`.
- Los redirects (`return "redirect:..."`) NO deben recibir atributos del modelo en `postHandle` (los añade como query string). El `WebMvcConfig` excluye explícitamente views que empiezan con `redirect:`.

## Datos seed (DataSeeder)
3 usuarios (admin/trabajador/adrian), 3 clientes (Adrian, Maria, Carlos), 6 productos (PRD-001…PRD-006), 5 pedidos demo (ORD-2026-001…005).

## Forbidden
- No tocar `pom.xml` salvo que sea estrictamente necesario.
- No introducir Spring Security (auth manual con sesión).
