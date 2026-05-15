# Prueba2FullStack
Prueba 2 de Desarrollo FullStack 1

Requisitos para ejecutar
Java 17 instalado
MySQL corriendo en localhost:3306
Maven instalado

Pasos para ejecutar

clonar el repositorio crear las bases de datos en MySQL (se crean automáticamente con createDatabaseIfNotExist=true en el application.properties de cada servicio)

levantar los servicios en este orden recomendado: catalog-service primero porfavor (otros dependen de él), luego cart-service, order-service, payment-service, y el resto en cualquier orden

Endpoints principales
catalog-service (/api/v1/catalog/products)
POST / crear producto
GET / listar todos
GET /{id} obtener por id
cart-service (/api/v1/cart)
GET /{userId} ver carrito
POST /{userId}/items agregar ítem
DELETE /{userId} vaciar carrito
order-service (/api/v1/orders)
POST / crear orden
GET /user/{userId} órdenes por usuario
payment-service (/api/v1/payments)
POST /process procesar pago
GET / listar pagos
identity-service (/api/v1/identity)
POST /register registrar usuario
POST /login iniciar sesión
GET /user/{email} buscar usuario
shipping-service (/api/v1/shipping)
POST /dispatch crear envío
GET /track/{trackingNumber} rastrear envío
support-service (/api/v1/support/tickets)
POST / crear ticket
GET /customer/{email} tickets por cliente
review-service (/api/v1/reviews)
POST / agregar reseña
GET /product/{productId} reseñas por producto
inventory-service (/api/v1/inventory)
POST /add agregar inventario
GET / listar inventario
recommendation-service (/api/v1/recommendations)
POST /generate generar recomendación
GET /customer/{email} recomendaciones por cliente