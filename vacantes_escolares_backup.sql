-- MySQL dump 10.13  Distrib 8.3.0, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: vacantes_escolares
-- ------------------------------------------------------
-- Server version	8.3.0

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `academic_offers`
--

DROP TABLE IF EXISTS `academic_offers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `academic_offers` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `grade` varchar(25) COLLATE utf8mb4_unicode_ci NOT NULL,
  `school_year` int NOT NULL,
  `campus` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `capacity` int NOT NULL,
  `active` bit(1) NOT NULL DEFAULT b'1',
  `education_level` varchar(25) COLLATE utf8mb4_unicode_ci NOT NULL,
  `available_from` datetime(6) DEFAULT NULL,
  `available_until` datetime(6) DEFAULT NULL,
  `section_label` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'General',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_offer_grade_year_campus_section` (`grade`,`school_year`,`campus`,`section_label`),
  CONSTRAINT `ck_offer_capacity` CHECK ((`capacity` >= 0))
) ENGINE=MyISAM AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `academic_offers`
--

LOCK TABLES `academic_offers` WRITE;
/*!40000 ALTER TABLE `academic_offers` DISABLE KEYS */;
INSERT INTO `academic_offers` VALUES (1,'INICIAL_4',2027,'Sede de referencia',25,_binary '','INICIAL',NULL,NULL,'General'),(2,'INICIAL_5',2027,'Sede de referencia',25,_binary '','INICIAL',NULL,NULL,'General'),(3,'PRIMARIA_1',2027,'Sede de referencia',25,_binary '','PRIMARIA',NULL,NULL,'General'),(4,'PRIMARIA_2',2027,'Sede de referencia',25,_binary '','PRIMARIA',NULL,NULL,'General'),(5,'PRIMARIA_3',2027,'Sede de referencia',25,_binary '','PRIMARIA',NULL,NULL,'General'),(6,'PRIMARIA_4',2027,'Sede de referencia',25,_binary '','PRIMARIA',NULL,NULL,'General'),(7,'PRIMARIA_5',2027,'Sede de referencia',25,_binary '','PRIMARIA',NULL,NULL,'General'),(8,'PRIMARIA_6',2027,'Sede de referencia',25,_binary '','PRIMARIA',NULL,NULL,'General'),(9,'SECUNDARIA_1',2027,'Sede de referencia',25,_binary '','SECUNDARIA',NULL,NULL,'General'),(10,'SECUNDARIA_2',2027,'Sede de referencia',25,_binary '','SECUNDARIA',NULL,NULL,'General'),(11,'SECUNDARIA_3',2027,'Sede de referencia',25,_binary '','SECUNDARIA',NULL,NULL,'General'),(12,'SECUNDARIA_4',2027,'Sede de referencia',25,_binary '','SECUNDARIA',NULL,NULL,'General'),(13,'SECUNDARIA_5',2027,'Sede de referencia',25,_binary '','SECUNDARIA',NULL,NULL,'General');
/*!40000 ALTER TABLE `academic_offers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `app_users`
--

DROP TABLE IF EXISTS `app_users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `app_users` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(190) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `full_name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `enabled` bit(1) NOT NULL DEFAULT b'1',
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`)
) ENGINE=MyISAM AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `app_users`
--

LOCK TABLES `app_users` WRITE;
/*!40000 ALTER TABLE `app_users` DISABLE KEYS */;
INSERT INTO `app_users` VALUES (1,'admin@colegio.test','$argon2id$v=19$m=16384,t=2,p=1$3nCpouiyiqfzG8HcjHiitw$zheCbbbeITfpCudVUwPGgXd1T1UPlYmUZ7FbZiaIluE','Administración del portal','900000000','ADMIN',_binary '','2026-11-03 00:07:25.998899'),(2,'admisiones@colegio.test','$argon2id$v=19$m=16384,t=2,p=1$+di4Zd90Zq2xhn6uWbhIKA$USCgoa6PTa1j0IcH/odzpGV70lCIW15/GW29hfA+qHM','Equipo de admisiones','900000000','ADMISION',_binary '','2026-11-03 00:07:26.257275'),(3,'apoderado@colegio.test','$argon2id$v=19$m=16384,t=2,p=1$ltl6wG0TsSuEjDYrf5WAJg$Qh/PYeOB0OyTxFUMDMDPpqccXVbEpLsMX5z1D7x3Dyo','María Torres Demo','900000000','APODERADO',_binary '','2026-11-03 00:07:26.300953'),(4,'otro@colegio.test','$argon2id$v=19$m=16384,t=2,p=1$3GlDqMwjIHhj3CDxgaxBXg$AWdJubuOdbWdX625I9PAtjZFT0fjdBL3SFh9aej+amg','Carlos Rojas Demo','900000000','APODERADO',_binary '\0','2026-11-03 00:07:26.340251'),(5,'slim-jr-92@hotmail.com','$argon2id$v=19$m=16384,t=2,p=1$0y8dNhKic/6T8uUXfB5poQ$TsdFrvb+r2P62XiPqHfOdWhnHbkcsJI98lDZWg0Ku9o','jimmy moron','977711959','APODERADO',_binary '','2026-12-01 04:33:05.129904');
/*!40000 ALTER TABLE `app_users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application_attachments`
--

DROP TABLE IF EXISTS `application_attachments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application_attachments` (
  `id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `application_id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `document_type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `file_name` varchar(180) COLLATE utf8mb4_unicode_ci NOT NULL,
  `content_type` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `content` longblob NOT NULL,
  `size` bigint NOT NULL,
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_attachment_application` (`application_id`)
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_attachments`
--

LOCK TABLES `application_attachments` WRITE;
/*!40000 ALTER TABLE `application_attachments` DISABLE KEYS */;
/*!40000 ALTER TABLE `application_attachments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application_events`
--

DROP TABLE IF EXISTS `application_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application_events` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `actor_id` bigint NOT NULL,
  `from_status` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `to_status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `note` varchar(1200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_event_actor` (`actor_id`),
  KEY `idx_event_application_date` (`application_id`,`created_at`)
) ENGINE=MyISAM AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_events`
--

LOCK TABLES `application_events` WRITE;
/*!40000 ALTER TABLE `application_events` DISABLE KEYS */;
INSERT INTO `application_events` VALUES (1,'d0dd1f54-e1dc-41fb-8722-a086c8e12790',3,NULL,'ENVIADA','El apoderado envió la solicitud de vacante.','2026-11-03 00:07:26.495397'),(2,'d0dd1f54-e1dc-41fb-8722-a086c8e12790',2,'ENVIADA','OBSERVADA','Revisa los apellidos del estudiante antes de reenviar la solicitud.','2026-11-03 00:07:26.523170'),(3,'ba23b87b-19ec-4d0a-89e4-e3af8ee4e3c2',3,NULL,'ENVIADA','El apoderado envió la solicitud de vacante.','2026-11-03 00:07:26.544861'),(4,'ffa3c803-5627-4a06-ba9d-96a562a289cc',4,NULL,'ENVIADA','El apoderado envió la solicitud de vacante.','2026-11-03 00:07:26.561956');
/*!40000 ALTER TABLE `application_events` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application_quotes`
--

DROP TABLE IF EXISTS `application_quotes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `application_quotes` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `application_id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `enrollment_amount` decimal(10,2) NOT NULL,
  `monthly_amount` decimal(10,2) NOT NULL,
  `monthly_installments` int NOT NULL,
  `additional_amount` decimal(10,2) NOT NULL DEFAULT '0.00',
  `notes` varchar(1200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `acceptance_deadline` date NOT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `application_id` (`application_id`),
  CONSTRAINT `ck_quote_amounts` CHECK (((`enrollment_amount` >= 0) and (`monthly_amount` >= 0) and (`additional_amount` >= 0)))
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_quotes`
--

LOCK TABLES `application_quotes` WRITE;
/*!40000 ALTER TABLE `application_quotes` DISABLE KEYS */;
/*!40000 ALTER TABLE `application_quotes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `audit_events`
--

DROP TABLE IF EXISTS `audit_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `audit_events` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `actor` varchar(190) COLLATE utf8mb4_unicode_ci NOT NULL,
  `action` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `target` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `detail` varchar(512) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `level` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'INFO',
  `origin_ip` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_audit_date` (`created_at`)
) ENGINE=MyISAM AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_events`
--

LOCK TABLES `audit_events` WRITE;
/*!40000 ALTER TABLE `audit_events` DISABLE KEYS */;
INSERT INTO `audit_events` VALUES (1,'apoderado@colegio.test','SOLICITUD_INTENTO_CREAR',NULL,'Inicio del envío de solicitud.','2026-11-03 00:07:26.445333','INFO','no_disponible'),(2,'admisiones@colegio.test','SOLICITUD_INTENTO_REVISAR','d0dd1f54-e1dc-41fb-8722-a086c8e12790','Inicio de revisión de solicitud.','2026-11-03 00:07:26.501910','INFO','no_disponible'),(3,'apoderado@colegio.test','SOLICITUD_INTENTO_CREAR',NULL,'Inicio del envío de solicitud.','2026-11-03 00:07:26.530193','INFO','no_disponible'),(4,'otro@colegio.test','SOLICITUD_INTENTO_CREAR',NULL,'Inicio del envío de solicitud.','2026-11-03 00:07:26.547867','INFO','no_disponible'),(5,'apoderado@colegio.test','SOLICITUD_CREADA','d0dd1f54-e1dc-41fb-8722-a086c8e12790','VAC-2027-794458C9: solicitud enviada.','2026-11-03 00:07:26.567548','INFO','no_disponible'),(6,'admisiones@colegio.test','SOLICITUD_REVISADA','d0dd1f54-e1dc-41fb-8722-a086c8e12790','VAC-2027-794458C9: ENVIADA → OBSERVADA.','2026-11-03 00:07:26.571662','INFO','no_disponible'),(7,'apoderado@colegio.test','SOLICITUD_CREADA','ba23b87b-19ec-4d0a-89e4-e3af8ee4e3c2','VAC-2027-611325E8: solicitud enviada.','2026-11-03 00:07:26.575175','INFO','no_disponible'),(8,'otro@colegio.test','SOLICITUD_CREADA','ffa3c803-5627-4a06-ba9d-96a562a289cc','VAC-2027-E14B5081: solicitud enviada.','2026-11-03 00:07:26.578481','INFO','no_disponible'),(9,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-11-03 00:08:01.660487','INFO','127.0.0.1'),(10,'admin@colegio.test','LOGOUT',NULL,'Se cerró una sesión.','2026-11-03 00:08:15.208962','INFO','127.0.0.1'),(11,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-11-03 00:56:17.281019','INFO','127.0.0.1'),(12,'admin@colegio.test','LOGOUT',NULL,'Se cerró una sesión.','2026-11-03 01:04:51.743009','INFO','127.0.0.1'),(13,'anonimo','LOGIN_FALLIDO',NULL,'Intento no válido de acceso.','2026-11-03 01:05:01.912092','INFO','127.0.0.1'),(14,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-11-03 01:05:06.402174','INFO','127.0.0.1'),(15,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-11-03 02:10:06.353376','INFO','127.0.0.1'),(16,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-11-09 23:43:33.728458','INFO','127.0.0.1'),(17,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-11-09 23:56:33.849738','INFO','127.0.0.1'),(18,'admin@colegio.test','PETICION_RECHAZADA','HTTP_403','La petición no pudo completarse.','2026-11-09 23:56:47.686362','WARN','127.0.0.1'),(19,'admin@colegio.test','PETICION_RECHAZADA','HTTP_403','La petición no pudo completarse.','2026-11-10 00:14:51.771732','WARN','127.0.0.1'),(20,'admin@colegio.test','PETICION_RECHAZADA','HTTP_403','La petición no pudo completarse.','2026-11-10 00:20:10.280436','WARN','127.0.0.1'),(21,'admin@colegio.test','PETICION_RECHAZADA','HTTP_403','La petición no pudo completarse.','2026-11-10 00:20:22.064669','WARN','127.0.0.1'),(22,'admin@colegio.test','CUENTA_DESACTIVADA','4','Se actualizó el estado de una cuenta de apoderado.','2026-11-10 00:20:29.428955','INFO','127.0.0.1'),(23,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-12-01 04:29:15.379182','INFO','127.0.0.1'),(24,'admin@colegio.test','LOGOUT',NULL,'Se cerró una sesión.','2026-12-01 04:31:32.586021','INFO','127.0.0.1'),(25,'slim-jr-92@hotmail.com','CUENTA_REGISTRADA','5','Se creó una cuenta de apoderado.','2026-12-01 04:33:05.136493','INFO','127.0.0.1'),(26,'slim-jr-92@hotmail.com','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-12-01 04:33:11.020222','INFO','127.0.0.1'),(27,'slim-jr-92@hotmail.com','LOGOUT',NULL,'Se cerró una sesión.','2026-12-01 04:55:04.933067','INFO','127.0.0.1'),(28,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-12-01 04:55:09.135001','INFO','127.0.0.1'),(29,'admin@colegio.test','PETICION_RECHAZADA','HTTP_403','La petición no pudo completarse.','2026-12-01 04:56:36.486240','WARN','127.0.0.1'),(30,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-12-03 15:58:37.060015','INFO','127.0.0.1'),(31,'admin@colegio.test','LOGOUT',NULL,'Se cerró una sesión.','2026-12-03 16:00:18.491328','INFO','127.0.0.1'),(32,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-12-03 16:00:21.803126','INFO','127.0.0.1'),(33,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-12-03 16:05:01.888921','INFO','127.0.0.1'),(34,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-12-03 16:15:11.111195','INFO','127.0.0.1'),(35,'admin@colegio.test','LOGIN_CORRECTO',NULL,'Se inició una sesión.','2026-12-03 16:24:24.962771','INFO','127.0.0.1'),(36,'admin@colegio.test','LOGIN_CORRECTO',NULL,'INkW5SH/9bFVCGJV:XsH42UxfXJr+21Syzi31YckZGYh86zmgL0FMkquz5RNFNRhlSDIc','2026-12-04 01:53:37.765751','INFO','127.0.0.1');
/*!40000 ALTER TABLE `audit_events` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int NOT NULL,
  `version` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `script` varchar(1000) COLLATE utf8mb4_unicode_ci NOT NULL,
  `checksum` int DEFAULT NULL,
  `installed_by` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `flyway_schema_history_s_idx` (`success`)
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `flyway_schema_history`
--

LOCK TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history` VALUES (1,'1','esquema inicial','SQL','V1__esquema_inicial.sql',1341663639,'vacantes_app','2026-11-03 00:07:22',42,1),(2,'2','auditoria nivel origen','SQL','V2__auditoria_nivel_origen.sql',816016806,'vacantes_app','2026-11-03 00:07:22',25,1),(3,'3','categoria educativa','SQL','V3__categoria_educativa.sql',1339788078,'vacantes_app','2026-12-03 15:42:36',70,1),(4,'4','periodo de ofertas','SQL','V4__periodo_de_ofertas.sql',-1400540240,'vacantes_app','2026-12-03 15:54:43',37,1),(5,'5','secciones de ofertas','SQL','V5__secciones_de_ofertas.sql',-1801688731,'vacantes_app','2026-12-03 16:10:35',357,1),(6,'6','documentos de solicitud','SQL','V6__documentos_de_solicitud.sql',695247100,'vacantes_app','2026-12-03 16:26:48',14,1),(7,'7','proteccion documento','SQL','V7__proteccion_documento.sql',-1108537365,'vacantes_app','2026-12-03 16:49:02',77,1),(8,'8','cotizacion economica','SQL','V8__cotizacion_economica.sql',1405153786,'vacantes_app','2026-12-03 17:01:05',16,1),(9,'9','cifrado detalle auditoria','SQL','V9__cifrado_detalle_auditoria.sql',401694787,'vacantes_app','2026-12-03 17:23:30',29,1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `school_applications`
--

DROP TABLE IF EXISTS `school_applications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `school_applications` (
  `id` varchar(36) COLLATE utf8mb4_unicode_ci NOT NULL,
  `version` bigint NOT NULL DEFAULT '0',
  `reference` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `guardian_id` bigint NOT NULL,
  `offer_id` bigint NOT NULL,
  `student_first_names` varchar(80) COLLATE utf8mb4_unicode_ci NOT NULL,
  `student_last_names` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `student_document` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `birth_date` date NOT NULL,
  `guardian_message` varchar(1200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `review_note` varchar(1200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `updated_at` datetime(6) NOT NULL,
  `student_document_hash` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `reference` (`reference`),
  KEY `fk_application_offer` (`offer_id`),
  KEY `idx_application_guardian` (`guardian_id`),
  KEY `idx_application_status` (`status`),
  KEY `idx_application_document_hash` (`guardian_id`,`student_document_hash`)
) ENGINE=MyISAM DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `school_applications`
--

LOCK TABLES `school_applications` WRITE;
/*!40000 ALTER TABLE `school_applications` DISABLE KEYS */;
INSERT INTO `school_applications` VALUES ('d0dd1f54-e1dc-41fb-8722-a086c8e12790',2,'VAC-2027-794458C9',3,3,'Lucía','Torres Demo','OCWFo/7ddFU21aqa:wIAoFX+fnf1O32W33J1UN4QMp5vZPLjm','2020-05-10','Solicitud de ejemplo con datos ficticios para la demostración académica.','Revisa los apellidos del estudiante antes de reenviar la solicitud.','OBSERVADA','2026-11-03 00:07:26.478521','2026-12-04 01:49:58.466834','ae5ce162888ee3ebe974976cac5ab94a3f55049f8515884883d579fb3fa378d2'),('ba23b87b-19ec-4d0a-89e4-e3af8ee4e3c2',1,'VAC-2027-611325E8',3,9,'Mateo','Torres Demo','1Tm2Vm5EI/TISL6f:/WZBEHnyhOOtvjKV1iswMkxRSZghdmrv','2014-07-12','Solicitud de ejemplo con datos ficticios para la demostración académica.',NULL,'ENVIADA','2026-11-03 00:07:26.541348','2026-12-04 01:49:58.468339','5c6bed0d94b9be8afbc5c8cac1e9d4be03f556917c2611ec56f4e6f341ef60d9'),('ffa3c803-5627-4a06-ba9d-96a562a289cc',1,'VAC-2027-E14B5081',4,3,'Sofía','Rojas Demo','9vfGCx7XPRPJZFEc:6iFDC7yt5X5+F/x9bLlJzfEPOgnzcMYy','2020-08-20','Solicitud de ejemplo con datos ficticios para la demostración académica.',NULL,'ENVIADA','2026-11-03 00:07:26.557442','2026-12-04 01:49:58.469346','50a9b9163ebb829080aecf9a7a5990715de9fd63d48e3ea3734f6bd77aa3df07');
/*!40000 ALTER TABLE `school_applications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping events for database 'vacantes_escolares'
--

--
-- Dumping routines for database 'vacantes_escolares'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-03 20:54:31
