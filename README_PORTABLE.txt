VACANTES ESCOLARES - PAQUETE PORTABLE
=====================================

Este paquete permite levantar la aplicación en otra PC para una demostración local.
El paquete completo incluye además el código fuente frontend y backend, el proyecto Maven y un respaldo SQL.

REQUISITOS
----------
1. Windows 10/11.
2. Java 25 o superior. Verificar con: java -version
3. WampServer con MySQL iniciado.
4. Crear la base de datos vacantes_escolares en MySQL.

CONFIGURACION DE MYSQL
----------------------
En esta PC el proyecto usa el puerto 3308 porque WampServer/MySQL fue configurado
para escuchar allí. La configuración está en:

application-local.properties

La línea importante es:

spring.datasource.url=jdbc:mysql://127.0.0.1:3308/vacantes_escolares

Si la otra PC usa el puerto estándar 3306, editar solamente 3308 por 3306 en esa
línea. También debe coincidir el puerto real de MySQL en WampServer.

En phpMyAdmin crear la base vacantes_escolares. Si se usa el usuario de aplicación,
crear el usuario vacantes_app con la contraseña indicada en application-local.properties
y otorgarle permisos sobre la base. Flyway creará y actualizará las tablas al iniciar.

Si el paquete incluye vacantes_escolares_backup.sql, puede restaurarse desde phpMyAdmin
con Importar o desde PowerShell:

mysql -h 127.0.0.1 -P 3308 -u vacantes_app -p vacantes_escolares < vacantes_escolares_backup.sql

ESTRUCTURA DEL PROYECTO
-----------------------
src/main/java       Backend Java, controladores, servicios, seguridad y modelos.
src/main/resources  Frontend Thymeleaf, CSS, JavaScript, vistas y migraciones.
src/test             Pruebas automatizadas.
pom.xml              Dependencias y construcción Maven.
target               JAR compilado para ejecución rápida.

ARRANQUE RAPIDO CON EL JAR
--------------------------
1. Abrir WampServer y confirmar que MySQL esté verde.
2. Abrir PowerShell en esta carpeta.
3. Ejecutar:

java -jar vacantes-escolares.jar --spring.config.additional-location=file:./application-local.properties

4. Abrir en el navegador:

http://127.0.0.1:8087

No cerrar la ventana de PowerShell mientras se usa la aplicación.

CUENTAS DE PRUEBA
-----------------
Administrador:
  Usuario: admin@colegio.test
  Contraseña: 1234567890

Admisiones:
  Usuario: admisiones@colegio.test
  Contraseña: 1234567890

Apoderado:
  Usuario: apoderado@colegio.test
  Contraseña: 1234567890

Segundo apoderado:
  Usuario: otro@colegio.test
  Contraseña: 1234567890

RUTAS PRINCIPALES
-----------------
/login                  Inicio de sesión
/solicitudes            Solicitudes del apoderado
/admision               Bandeja de admisiones
/admin/usuarios         Gestión de usuarios
/admin/vacantes         Categorías, secciones, cupos y periodos
/admin/auditoria        Auditoría filtrable
/admin/reportes         Reportes administrativos

IMPORTANTE SOBRE LA CONFIGURACION PRIVADA
------------------------------------------
application-local.properties contiene credenciales de MySQL y claves de CAPTCHA.
No publicarlo en GitHub ni compartirlo fuera de la PC de demostración. Si se desea
configurar otra PC de forma segura, copiar application-local.properties.example,
renombrarlo y completar sus valores.

CAMBIAR EL PUERTO DE LA APLICACION
----------------------------------
La aplicación usa el puerto HTTP 8087. Para cambiarlo, editar:

server.port=8087

El puerto de MySQL y el puerto HTTP son independientes. Cambiar MySQL de 3306 a
3308 no cambia la URL del navegador; el navegador sigue usando 8087.

PROBLEMAS FRECUENTES
--------------------
- Error de conexión MySQL: revisar que WampServer esté iniciado y que 3308 o 3306
  coincida con spring.datasource.url.
- Puerto 8087 ocupado: cerrar otra instancia o cambiar server.port y usar el nuevo
  puerto en el navegador.
- Login sin cuentas: revisar que app.seed.enabled=true y que las cuatro contraseñas
  tengan al menos 10 caracteres.
- Error de CAPTCHA: revisar las claves y los dominios localhost,127.0.0.1.

DETENER LA APLICACION
---------------------
En la ventana de PowerShell presionar Ctrl+C.

El proyecto usa Flyway: no borrar ni modificar migraciones ya aplicadas en una base
existente. Las nuevas modificaciones deben agregarse como una migración V10, V11,
etcétera.
