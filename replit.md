# ALL PROCESS S.A.C. — Spring Boot + Thymeleaf

Sistema web de gestión de pedidos para ALL PROCESS S.A.C., basado en el diseño de Figma.

## Stack

- **Backend**: Java 17 (GraalVM 22.3) + Spring Boot 3.2.5
- **Vista**: Thymeleaf
- **Persistencia**: Spring Data JPA + Base H2 en memoria
- **Build**: Maven
- **Puerto**: 5000 (webview de Replit)

## Estructura del proyecto

```
pom.xml
src/main/java/com/allprocess/sac/
  AllProcessApplication.java       # punto de entrada Spring Boot
  config/DataSeeder.java           # datos iniciales (clientes, productos, pedidos, usuarios)
  controller/                      # controladores MVC
    HomeController.java            # /, /inicio (dashboard)
    PedidoController.java          # /pedidos (gestión y cambio de estado)
    CatalogoController.java        # /catalogo
    AuthController.java            # /login, /logout
  model/                           # entidades JPA
    Cliente, Producto, Pedido, DetallePedido, Usuario,
    EstadoPedido (enum), RolUsuario (enum)
  repository/                      # repositorios Spring Data JPA
  service/                         # lógica de negocio
src/main/resources/
  application.properties           # config (puerto, H2, Thymeleaf)
  templates/                       # vistas Thymeleaf
    fragments/layout.html          # head, header y footer compartidos
    inicio.html                    # dashboard de KPIs y últimos pedidos
    gestion-pedidos.html           # tabla de pedidos con filtros (vista del Figma)
    catalogo.html                  # grid de productos
    login.html                     # autenticación
    error.html
  static/
    css/styles.css                 # estilos basados en Figma (colores, tipografías)
    img/                           # imágenes (logo, avatares)
```

## Modelo de dominio

- `Cliente` (1—N) `Pedido` (1—N) `DetallePedido` (N—1) `Producto`
- `Pedido.estado`: `PENDIENTE` / `EN_CAMINO` / `ENTREGADO` / `CANCELADO`
- `Usuario.rol`: `ADMIN` / `TRABAJADOR` / `CLIENTE`

## Cómo se ejecuta

El workflow `Start application` corre `mvn spring-boot:run -q` y expone la app en el puerto 5000.

La base H2 se crea en memoria al arrancar; los datos demo se siembran con `DataSeeder`.

### Credenciales demo

- `admin` / `admin123` — Administrador
- `trabajador` / `trab123` — Trabajador
- `adrian` / `cli123` — Cliente

## Rutas principales

| Ruta | Vista |
|------|-------|
| `/inicio` | Dashboard con KPIs |
| `/pedidos` | Gestión de pedidos (Figma) |
| `/pedidos/{id}/estado` (POST) | Cambia el estado de un pedido |
| `/catalogo` | Catálogo de productos |
| `/login` / `/logout` | Autenticación |
| `/h2-console` | Consola H2 (solo dev) |
