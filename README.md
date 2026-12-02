# Backend Proveedores – CostoStock

Microservicio Spring Boot (Java 17, Maven) que maneja **proveedores** (registro, login, perfil) y sus **ofertas** (crear, listar, editar, eliminar), más el catálogo público que consulta el comprador. Base de datos: **MySQL en AWS RDS**.

Es un proyecto independiente de la app Android: va en su **propio repositorio de GitHub**.

## Endpoints

| Método | Ruta | Sesión | Descripción |
|---|---|---|---|
| POST | `/api/proveedores/registro` | No | Registra un proveedor → 201 |
| POST | `/api/proveedores/login` | No | Devuelve `token` + datos del proveedor |
| GET / PUT | `/api/proveedores/{rut}` | Sí | Ver / actualizar perfil |
| GET | `/api/proveedores/{rut}/ofertas` | Sí | Mis ofertas |
| POST | `/api/proveedores/{rut}/ofertas` | Sí | Publicar oferta → 201 |
| PUT | `/api/proveedores/{rut}/ofertas/{id}` | Sí | Editar oferta |
| DELETE | `/api/proveedores/{rut}/ofertas/{id}` | Sí | Eliminar oferta → 204 |
| GET | `/api/ofertas` | No | Catálogo vigente. Filtros opcionales: `categoria`, `comuna`, `lat`, `lng`, `radioKm` |

"Sesión: Sí" significa enviar `Authorization: Bearer <token>` (el token sale del login). Un proveedor solo puede tocar lo suyo (otro RUT → 403; oferta ajena → 404).

Los errores siempre vienen como `{"error": "mensaje"}`.

### Probar con curl

```bash
BASE=http://IP_DEL_EC2:8082

curl -X POST $BASE/api/proveedores/registro -H "Content-Type: application/json" -d '{
  "rut":"12.345.678-5","password":"Clave123","razonSocial":"Panadería Don Pepe",
  "giro":"Panadería","comuna":"Valparaíso","telefono":"+56 9 1234 5678"}'

curl -X POST $BASE/api/proveedores/login -H "Content-Type: application/json" \
  -d '{"rut":"12345678-5","password":"Clave123"}'
# -> copia el "token"

curl -X POST $BASE/api/proveedores/123456785/ofertas \
  -H "Authorization: Bearer TOKEN" -H "Content-Type: application/json" -d '{
  "titulo":"Pan integral x6","descripcion":"Excedente del día","categoria":"Panadería",
  "precioOriginal":4000,"precioOferta":1500,"stockActual":10,"finVigencia":1893456000000,
  "comercio":"Panadería Don Pepe","direccion":"Av. Brasil 100","comuna":"Valparaíso",
  "latitud":-33.0458,"longitud":-71.6197,"pesoKg":1.2,"imagenUrl":""}'

curl "$BASE/api/ofertas?lat=-33.04&lng=-71.62&radioKm=5"
```

## Variables de entorno

Nada secreto va en el código. Ver `.env.example`.

| Variable | Para qué |
|---|---|
| `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` | Conexión a RDS |
| `APP_TOKEN_SECRET` | Clave para firmar tokens (mínimo 32 caracteres; sin ella no arranca) |
| `APP_TOKEN_HORAS` | Duración de la sesión (24 por defecto) |

## Despliegue en AWS

### 1. RDS (MySQL)
1. RDS → *Create database* → **MySQL**, plantilla *Free tier*. Anota usuario y contraseña.
2. **Public access: No.** La base solo debe ser accesible desde tu EC2.
3. Crea la base: conéctate desde el EC2 (paso 3) y ejecuta `CREATE DATABASE costostock CHARACTER SET utf8mb4;`
   (o define "Initial database name" = `costostock` al crear la instancia).
4. En el **Security Group de RDS**, regla de entrada: MySQL/Aurora (3306) con origen = **el Security Group del EC2** (no `0.0.0.0/0`).

### 2. Security Group del EC2
Entrada: SSH (22) solo desde tu IP, y TCP **8082** desde `0.0.0.0/0` (la app móvil lo necesita). Asigna una **Elastic IP** para que la IP no cambie al reiniciar; esa IP va en la app.

### 3. Instalar y correr en el EC2 (Amazon Linux 2023)
```bash
sudo dnf install -y docker git mariadb105
sudo systemctl enable --now docker
sudo usermod -aG docker ec2-user   # cierra y abre la sesión SSH

git clone https://github.com/TU_USUARIO/backend-proveedores.git
cd backend-proveedores
cp .env.example .env && nano .env      # completa los valores reales

docker build -t backend-proveedores .
docker run -d --name proveedores --restart unless-stopped \
  --env-file .env -p 8082:8082 backend-proveedores

docker logs -f proveedores              # debe terminar en "Started ProveedoresApplication"
```

Para actualizar: `git pull && docker build -t backend-proveedores . && docker rm -f proveedores` y volver a correr el `docker run`.

### Notas
- La app usa HTTP simple a la IP del EC2 (el manifiesto ya tiene `usesCleartextTraffic`). Para una entrega más sólida, poner un dominio con HTTPS (ALB o Nginx + Let's Encrypt).
- `spring.jpa.hibernate.ddl-auto=update` crea las tablas `proveedores` y `ofertas` solas al primer arranque.
- Las imágenes se guardan como URL (texto). Subir archivos de foto al servidor (por ejemplo a S3) queda fuera de este alcance.

## Pruebas

```bash
mvn test
```
Cubren validación de RUT y teléfono, y emisión/validación/vencimiento/manipulación de tokens. No necesitan RDS.
