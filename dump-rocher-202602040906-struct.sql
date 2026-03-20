/*M!999999\- enable the sandbox mode */ 
-- MariaDB dump 10.19-11.7.2-MariaDB, for Win64 (AMD64)
--
-- Host: 129.146.120.161    Database: rocher
-- ------------------------------------------------------
-- Server version	10.6.22-MariaDB-0ubuntu0.22.04.1

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*M!100616 SET @OLD_NOTE_VERBOSITY=@@NOTE_VERBOSITY, NOTE_VERBOSITY=0 */;

--
-- Table structure for table `bitacora_auditoria`
--

DROP TABLE IF EXISTS `bitacora_auditoria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `bitacora_auditoria` (
  `accion` tinyint(4) DEFAULT NULL CHECK (`accion` between 0 and 3),
  `actualizado` datetime(6) DEFAULT NULL,
  `creado` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `timestamp` datetime(6) DEFAULT NULL,
  `usuario_id_afectado` bigint(20) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `usuario` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `bitacora_carga`
--

DROP TABLE IF EXISTS `bitacora_carga`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `bitacora_carga` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `uuid` varchar(36) NOT NULL,
  `porcentaje` double DEFAULT NULL,
  `total_fotos` int(11) DEFAULT NULL,
  `total_lineas` int(11) DEFAULT NULL,
  `fecha_carga_finalizada` datetime(6) DEFAULT NULL,
  `fecha_subida` datetime(6) DEFAULT NULL,
  `id_client` bigint(20) DEFAULT NULL,
  `id_proyecto` bigint(20) DEFAULT NULL,
  `tamanio_bytes` bigint(20) DEFAULT NULL,
  `tamanio_subido` bigint(20) DEFAULT NULL,
  `carpeta` varchar(255) DEFAULT NULL,
  `comentarios` varchar(255) DEFAULT NULL,
  `extension` varchar(255) DEFAULT NULL,
  `modulo_origen` varchar(255) DEFAULT NULL,
  `multipart_upload_id` varchar(255) DEFAULT NULL,
  `nombre_archivo` varchar(255) DEFAULT NULL,
  `ruta` varchar(255) DEFAULT NULL,
  `tipo_mime` varchar(255) DEFAULT NULL,
  `estatus` enum('CANCELLED','COMPLETED','FAILED','INITIATED','IN_PROGRESS','PROCESSING') DEFAULT NULL,
  `isDownloaded` tinyint(4) DEFAULT 0,
  `ia_poligon` text DEFAULT NULL,
  `ancho_carril` varchar(5) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK2ewoyl7iejy53ojjikufranhh` (`uuid`),
  KEY `FKqxn3iwok1uwjkqe6mh99b6wbh` (`id_client`),
  KEY `FKt858irq6qif02ndbm5u2gnx2n` (`id_proyecto`),
  CONSTRAINT `FKqxn3iwok1uwjkqe6mh99b6wbh` FOREIGN KEY (`id_client`) REFERENCES `clientes` (`id`),
  CONSTRAINT `FKt858irq6qif02ndbm5u2gnx2n` FOREIGN KEY (`id_proyecto`) REFERENCES `proyectos` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cat_autopista_carretera`
--

DROP TABLE IF EXISTS `cat_autopista_carretera`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `cat_autopista_carretera` (
  `acotamiento` bit(1) DEFAULT NULL,
  `concesionada` bit(1) DEFAULT NULL,
  `estatus` tinyint(4) DEFAULT NULL CHECK (`estatus` between 0 and 3),
  `longitud_km` int(11) DEFAULT NULL,
  `num_carriles` int(11) DEFAULT NULL,
  `sentido_cuerpo` tinyint(4) DEFAULT NULL CHECK (`sentido_cuerpo` between 0 and 1),
  `actualizado` datetime(6) DEFAULT NULL,
  `creado` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `clave_autopista` varchar(255) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `entidad_federativa` varchar(255) DEFAULT NULL,
  `nom_autopista` varchar(255) DEFAULT NULL,
  `observaciones` varchar(255) DEFAULT NULL,
  `responsable_mantenimiento` varchar(255) DEFAULT NULL,
  `subtramo_km_fin` varchar(255) DEFAULT NULL,
  `subtramo_km_ini` varchar(255) DEFAULT NULL,
  `tipo_autopista` varchar(255) DEFAULT NULL,
  `usr_registro` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cat_carril`
--

DROP TABLE IF EXISTS `cat_carril`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `cat_carril` (
  `acotamiento` bit(1) DEFAULT NULL,
  `ancho_acotamiento` decimal(5,2) DEFAULT NULL,
  `ancho_metros` decimal(5,2) DEFAULT NULL,
  `id_autopista` smallint(6) DEFAULT NULL,
  `id_cliente` smallint(6) DEFAULT NULL,
  `id_tramo` smallint(6) DEFAULT NULL,
  `km_fin_c` int(11) DEFAULT NULL,
  `km_inicio_c` int(11) DEFAULT NULL,
  `actualizado` datetime(6) DEFAULT NULL,
  `creado` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `clave_carril` varchar(20) DEFAULT NULL,
  `cliente` varchar(20) DEFAULT NULL,
  `estatus` varchar(20) DEFAULT NULL,
  `sentido_cuerpo` varchar(20) DEFAULT NULL,
  `tipo_carril` varchar(20) DEFAULT NULL,
  `uso_carril` varchar(20) DEFAULT NULL,
  `capa_analisis` varchar(50) DEFAULT NULL,
  `tipo_superficie` varchar(50) DEFAULT NULL,
  `usr_registro` varchar(50) DEFAULT NULL,
  `descripcion` varchar(255) DEFAULT NULL,
  `observaciones` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `cat_tipo_inspeccion`
--

DROP TABLE IF EXISTS `cat_tipo_inspeccion`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `cat_tipo_inspeccion` (
  `actualizado` datetime(6) DEFAULT NULL,
  `creado` datetime(6) DEFAULT NULL,
  `fecha_baja` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `estatus` varchar(10) DEFAULT NULL,
  `normativa` varchar(30) DEFAULT NULL,
  `tipo_inspeccion` varchar(50) DEFAULT NULL,
  `usr_registro` varchar(50) DEFAULT NULL,
  `descripción` varchar(100) DEFAULT NULL,
  `observaciones` varchar(255) DEFAULT NULL,
  `ubicación` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `clientes`
--

DROP TABLE IF EXISTS `clientes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `clientes` (
  `estatus` tinyint(4) DEFAULT NULL CHECK (`estatus` between 0 and 3),
  `actualizado` datetime(6) DEFAULT NULL,
  `creado` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ciudad` varchar(255) DEFAULT NULL,
  `clave_cliente` varchar(255) DEFAULT NULL,
  `comentarios` varchar(255) DEFAULT NULL,
  `direccion` varchar(255) DEFAULT NULL,
  `nom_cliente` varchar(255) DEFAULT NULL,
  `rfc` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `modulos`
--

DROP TABLE IF EXISTS `modulos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `modulos` (
  `actualizado` datetime(6) DEFAULT NULL,
  `creado` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(255) DEFAULT NULL,
  `nombre_modulo` varchar(255) NOT NULL,
  `ruta` varchar(255) DEFAULT NULL,
  `estado` enum('ACTIVE','BLOCKED','DELETED','INACTIVE') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK473dncuulfrvcxgn9hq9gl49o` (`nombre_modulo`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `privilegios`
--

DROP TABLE IF EXISTS `privilegios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `privilegios` (
  `actualizar` bit(1) NOT NULL,
  `crear` bit(1) NOT NULL,
  `eliminar` bit(1) NOT NULL,
  `leer` bit(1) NOT NULL,
  `actualizado` datetime(6) DEFAULT NULL,
  `creado` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `id_modulo` bigint(20) NOT NULL,
  `id_rol` bigint(20) NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK3w08ku7y9e04fct03oy0tby95` (`id_rol`,`id_modulo`),
  KEY `FK3yt8blpxblede6vludtih7vhh` (`id_modulo`),
  CONSTRAINT `FK3yt8blpxblede6vludtih7vhh` FOREIGN KEY (`id_modulo`) REFERENCES `modulos` (`id`),
  CONSTRAINT `FK7yfcord4plniwq5vpxrsl4it0` FOREIGN KEY (`id_rol`) REFERENCES `roles` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `proyectos`
--

DROP TABLE IF EXISTS `proyectos`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `proyectos` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `ancho` double DEFAULT NULL,
  `ancho_carril` double DEFAULT NULL,
  `apertura_grieta_maxima` double DEFAULT NULL,
  `km_final` int(11) DEFAULT NULL,
  `km_inicio` int(11) DEFAULT NULL,
  `actualizado` datetime(6) DEFAULT NULL,
  `client_id` bigint(20) DEFAULT NULL,
  `creado` datetime(6) DEFAULT NULL,
  `fecha_calculo` datetime(6) DEFAULT NULL,
  `acotamiento` varchar(255) DEFAULT NULL,
  `actualizado_por` varchar(255) DEFAULT NULL,
  `autopista_carretera` varchar(255) DEFAULT NULL,
  `capa_analizada` varchar(255) DEFAULT NULL,
  `contrato` varchar(255) DEFAULT NULL,
  `creado_por` varchar(255) DEFAULT NULL,
  `cuerpo_sentido` varchar(255) DEFAULT NULL,
  `ejecutora` varchar(255) DEFAULT NULL,
  `medidas_a_evaluar` varchar(255) DEFAULT NULL,
  `obra` varchar(255) DEFAULT NULL,
  `seccionamiento` varchar(255) DEFAULT NULL,
  `tipo_carril` varchar(255) DEFAULT NULL,
  `tipo_inspeccion` varchar(255) DEFAULT NULL,
  `tramo` varchar(255) DEFAULT NULL,
  `ia_analisis_completado` tinyint(4) DEFAULT 0,
  PRIMARY KEY (`id`),
  KEY `FKg8b4tiogkqseyulb71tyh052t` (`client_id`),
  CONSTRAINT `FKg8b4tiogkqseyulb71tyh052t` FOREIGN KEY (`client_id`) REFERENCES `clientes` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `reportes`
--

DROP TABLE IF EXISTS `reportes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `reportes` (
  `actualizado` bigint(20) DEFAULT NULL,
  `id_proyecto` bigint(20) DEFAULT NULL,
  `subido` bigint(20) DEFAULT NULL,
  `tamanio_bytes` bigint(20) DEFAULT NULL,
  `tamanio_subido` bigint(20) DEFAULT NULL,
  `version` bigint(20) DEFAULT NULL,
  `id` binary(16) NOT NULL,
  `carpeta` varchar(255) DEFAULT NULL,
  `extension` varchar(255) DEFAULT NULL,
  `nombre_archivo` varchar(255) DEFAULT NULL,
  `project_snapshot` text DEFAULT NULL,
  `ruta` varchar(255) DEFAULT NULL,
  `tipo_mime` varchar(255) DEFAULT NULL,
  `estatus` enum('CANCELLED','COMPLETED','FAILED','INITIATED','IN_PROGRESS','PROCESSING') DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `FKu0ojho5kj9y9o7jdf6cmsbmh` (`id_proyecto`),
  CONSTRAINT `FKu0ojho5kj9y9o7jdf6cmsbmh` FOREIGN KEY (`id_proyecto`) REFERENCES `proyectos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `roles`
--

DROP TABLE IF EXISTS `roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `roles` (
  `actualizado` datetime(6) DEFAULT NULL,
  `creado` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `descripcion` varchar(255) NOT NULL,
  `estado` enum('ACTIVE','BLOCKED','DELETED','INACTIVE') NOT NULL,
  `nombre_rol` enum('ROLE_ADMIN','ROLE_SUPERUSER','ROLE_SUPERVISOR','ROLE_USER') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK7odo9mpa3aq06bh7o6ri3v5ue` (`nombre_rol`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `usuarios`
--

DROP TABLE IF EXISTS `usuarios`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `usuarios` (
  `intentos_fallido_inicio_sesion` int(11) DEFAULT NULL,
  `actualizado` datetime(6) DEFAULT NULL,
  `creado` datetime(6) DEFAULT NULL,
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `id_rol` bigint(20) NOT NULL,
  `ultimo_intento_fallido` datetime(6) DEFAULT NULL,
  `apellido_materno` varchar(255) DEFAULT NULL,
  `apellido_paterno` varchar(255) DEFAULT NULL,
  `contraseña` varchar(255) NOT NULL,
  `correo_electronico` varchar(255) NOT NULL,
  `nombre` varchar(255) NOT NULL,
  `nombre_usuario` varchar(255) DEFAULT NULL,
  `telefono` varchar(255) DEFAULT NULL,
  `state` enum('ACTIVE','BLOCKED','DELETED','INACTIVE') NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `UKduxldumspflsqyka52vo72hse` (`correo_electronico`),
  KEY `FK3kl77pehgupicftwfreqnjkll` (`id_rol`),
  CONSTRAINT `FK3kl77pehgupicftwfreqnjkll` FOREIGN KEY (`id_rol`) REFERENCES `roles` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `wk_reporte`
--

DROP TABLE IF EXISTS `wk_reporte`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8mb4 */;
CREATE TABLE `wk_reporte` (
  `id` binary(16) NOT NULL,
  `id_proyecto` bigint(20) DEFAULT NULL,
  `abultamientos_m2` double DEFAULT NULL,
  `agrietamiento_en_bloque_m2` double DEFAULT NULL,
  `agrietamiento_por_fatiga_m2` double DEFAULT NULL,
  `asentamientos_m2` double DEFAULT NULL,
  `baches_m2` double DEFAULT NULL,
  `baches_reparados_m2` double DEFAULT NULL,
  `desnivel_entre_carril_acotamiento_m` double DEFAULT NULL,
  `desplazamiento_m2` double DEFAULT NULL,
  `desprendimiento_de_agregados_m2` double DEFAULT NULL,
  `exudacion_m2` double DEFAULT NULL,
  `grieta_de_reflexion_de_junta_losas_de_concreto_hidraulico_m` double DEFAULT NULL,
  `grietas_aisladas_m` double DEFAULT NULL,
  `grietas_de_borde_m` double DEFAULT NULL,
  `grietas_parabolicas_por_deslizamiento_m2` double DEFAULT NULL,
  `hundimiento_transversal_m2` double DEFAULT NULL,
  `intemperismo_m2` double DEFAULT NULL,
  `kilometro` int(11) DEFAULT NULL,
  `ondulacion_m2` double DEFAULT NULL,
  `pulimetro_de_agregados_m` double DEFAULT NULL,
  `roderas_m2` double DEFAULT NULL,
  `altitud` varchar(255) DEFAULT NULL,
  `latitud` varchar(255) DEFAULT NULL,
  `longitud` varchar(255) DEFAULT NULL,
  `severidad` enum('LEVE','MODERADO','NA','SEVERO','SIN_DETERIORO') DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wk_report_project_kilometer` (`id_proyecto`,`kilometro`),
  CONSTRAINT `FKngwlmjq6napqmua9qjwqht1e0` FOREIGN KEY (`id_proyecto`) REFERENCES `proyectos` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping routines for database 'rocher'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*M!100616 SET NOTE_VERBOSITY=@OLD_NOTE_VERBOSITY */;

-- Dump completed on 2026-02-04  9:07:02
