-- MariaDB dump 10.19  Distrib 10.4.32-MariaDB, for Win64 (AMD64)
--
-- Host: localhost    Database: househunta
-- ------------------------------------------------------
-- Server version	10.4.32-MariaDB

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `acquisition_agent_activity_logs`
--

DROP TABLE IF EXISTS `acquisition_agent_activity_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `acquisition_agent_activity_logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `level` varchar(20) DEFAULT 'INFO',
  `message` text DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_acq_log_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `acquisition_agent_activity_logs`
--

LOCK TABLES `acquisition_agent_activity_logs` WRITE;
/*!40000 ALTER TABLE `acquisition_agent_activity_logs` DISABLE KEYS */;
/*!40000 ALTER TABLE `acquisition_agent_activity_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `acquisition_campaigns`
--

DROP TABLE IF EXISTS `acquisition_campaigns`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `acquisition_campaigns` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(150) NOT NULL,
  `city` varchar(30) DEFAULT NULL,
  `utm_source` varchar(100) DEFAULT NULL,
  `utm_medium` varchar(100) DEFAULT NULL,
  `utm_campaign` varchar(150) DEFAULT NULL,
  `landing_page_url` varchar(500) DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=37 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `acquisition_campaigns`
--

LOCK TABLES `acquisition_campaigns` WRITE;
/*!40000 ALTER TABLE `acquisition_campaigns` DISABLE KEYS */;
INSERT INTO `acquisition_campaigns` VALUES (1,'Lagos Renters','LAGOS','tiktok','social','lagos_renters','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(2,'Abuja Renters','ABUJA','tiktok','social','abuja_renters','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(3,'Port Harcourt Renters','PORT_HARCOURT','tiktok','social','ph_renters','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(4,'Student Accommodation',NULL,'tiktok','social','student_accommodation','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(5,'Self-Contained Apartments',NULL,'tiktok','social','self_contained','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(6,'One-Bedroom Apartments',NULL,'tiktok','social','one_bedroom','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(7,'Two-Bedroom Apartments',NULL,'tiktok','social','two_bedroom','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(8,'Affordable Housing',NULL,'tiktok','social','affordable_housing','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(9,'Luxury Apartments',NULL,'tiktok','social','luxury_apartments','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(10,'Lagos Renters','LAGOS','tiktok','social','lagos_renters','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(11,'Abuja Renters','ABUJA','tiktok','social','abuja_renters','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(12,'Port Harcourt Renters','PORT_HARCOURT','tiktok','social','ph_renters','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(13,'Student Accommodation',NULL,'tiktok','social','student_accommodation','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(14,'Self-Contained Apartments',NULL,'tiktok','social','self_contained','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(15,'One-Bedroom Apartments',NULL,'tiktok','social','one_bedroom','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(16,'Two-Bedroom Apartments',NULL,'tiktok','social','two_bedroom','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(17,'Affordable Housing',NULL,'tiktok','social','affordable_housing','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(18,'Luxury Apartments',NULL,'tiktok','social','luxury_apartments','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(19,'Lagos Renters','LAGOS','tiktok','social','lagos_renters','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(20,'Abuja Renters','ABUJA','tiktok','social','abuja_renters','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(21,'Port Harcourt Renters','PORT_HARCOURT','tiktok','social','ph_renters','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(22,'Student Accommodation',NULL,'tiktok','social','student_accommodation','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(23,'Self-Contained Apartments',NULL,'tiktok','social','self_contained','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(24,'One-Bedroom Apartments',NULL,'tiktok','social','one_bedroom','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(25,'Two-Bedroom Apartments',NULL,'tiktok','social','two_bedroom','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(26,'Affordable Housing',NULL,'tiktok','social','affordable_housing','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(27,'Luxury Apartments',NULL,'tiktok','social','luxury_apartments','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(28,'Lagos Renters','LAGOS','tiktok','social','lagos_renters','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(29,'Abuja Renters','ABUJA','tiktok','social','abuja_renters','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(30,'Port Harcourt Renters','PORT_HARCOURT','tiktok','social','ph_renters','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(31,'Student Accommodation',NULL,'tiktok','social','student_accommodation','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(32,'Self-Contained Apartments',NULL,'tiktok','social','self_contained','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(33,'One-Bedroom Apartments',NULL,'tiktok','social','one_bedroom','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(34,'Two-Bedroom Apartments',NULL,'tiktok','social','two_bedroom','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(35,'Affordable Housing',NULL,'tiktok','social','affordable_housing','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(36,'Luxury Apartments',NULL,'tiktok','social','luxury_apartments','/pwa/pages/discover.html',1,'2026-12-26 13:21:47');
/*!40000 ALTER TABLE `acquisition_campaigns` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `acquisition_keywords`
--

DROP TABLE IF EXISTS `acquisition_keywords`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `acquisition_keywords` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `phrase` varchar(200) NOT NULL,
  `category` varchar(30) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_acq_keyword_phrase` (`phrase`)
) ENGINE=InnoDB AUTO_INCREMENT=69 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `acquisition_keywords`
--

LOCK TABLES `acquisition_keywords` WRITE;
/*!40000 ALTER TABLE `acquisition_keywords` DISABLE KEYS */;
INSERT INTO `acquisition_keywords` VALUES (1,'Looking for a house','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(2,'Looking for an apartment','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(3,'Looking for accommodation','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(4,'Need accommodation','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(5,'Need a room','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(6,'Looking for self contain','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(7,'Looking for a flat','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(8,'House wanted','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(9,'Apartment wanted','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(10,'Accommodation needed','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(11,'Need a place to rent','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(12,'Searching for an apartment','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(13,'Who has a house for rent','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(14,'Any available apartment','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(15,'House hunting','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(16,'Need a mini flat','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(17,'Looking for a room and parlour','RENTAL_INTENT',1,'2026-12-25 16:19:16');
/*!40000 ALTER TABLE `acquisition_keywords` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `acquisition_neighbourhoods`
--

DROP TABLE IF EXISTS `acquisition_neighbourhoods`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `acquisition_neighbourhoods` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(150) NOT NULL,
  `city` varchar(30) NOT NULL,
  `lga` varchar(120) DEFAULT NULL,
  `aliases` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`aliases`)),
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_acq_neighbourhood_name_city` (`name`,`city`)
) ENGINE=InnoDB AUTO_INCREMENT=361 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `acquisition_neighbourhoods`
--

LOCK TABLES `acquisition_neighbourhoods` WRITE;
/*!40000 ALTER TABLE `acquisition_neighbourhoods` DISABLE KEYS */;
INSERT INTO `acquisition_neighbourhoods` VALUES (70,'Gwarinpa','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(71,'Lugbe','ABUJA','Kuje',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(72,'Kubwa','ABUJA','Bwari',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(73,'Wuse','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(74,'Maitama','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(75,'Jabi','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(76,'Lokogoma','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(77,'Apo','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(78,'Life Camp','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(79,'Asokoro','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(80,'Dutse','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(81,'Kado','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(82,'GRA','PORT_HARCOURT','Port Harcourt City',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(83,'Rumuola','PORT_HARCOURT','Port Harcourt City',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(84,'Rumuokoro','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(85,'Woji','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(86,'Peter Odili Road','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(87,'Elelenwo','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(88,'Choba','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(89,'Eliozu','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(90,'Ada George','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(181,'Surulere','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(182,'Aguda','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(183,'Ijesha','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(184,'Ojuelegba','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(185,'Yaba','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(186,'Ebute Metta','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(187,'Jibowu','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(188,'Fadeyi','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(189,'Mushin','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(190,'Ilupeju','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(191,'Anthony','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(192,'Maryland','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(193,'Ikeja','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(194,'Oregun','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(195,'Ogba','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(196,'Agege','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(197,'Ogudu','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(198,'Ojota','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(199,'Ketu','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(200,'Mile 12','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(201,'Magodo','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(202,'Gbagada','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(203,'Bariga','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(204,'Somolu','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(205,'Akoka','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(206,'Onipanu','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(207,'Ifako','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(208,'Abule Egba','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(209,'Ipaja','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(210,'Ayobo','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(211,'Alimosho','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(212,'Egbeda','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(213,'Idimu','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(214,'Isolo','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(215,'Okota','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(216,'Festac','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(217,'Amuwo Odofin','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(218,'Satellite Town','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(219,'Ajao Estate','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(220,'Ejigbo','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(221,'Ikotun','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(222,'Iyana Ipaja','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(223,'Iyana Iba','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(224,'Ojo','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(225,'Victoria Island','LAGOS','Lagos Island / Eti-Osa','[\"VI\"]',1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(226,'Ikoyi','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(227,'Lekki Phase 1','LAGOS','Lagos Island / Eti-Osa','[\"Lekki 1\"]',1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(228,'Lekki Phase 2','LAGOS','Lagos Island / Eti-Osa','[\"Lekki 2\"]',1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(229,'Ajah','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(230,'Sangotedo','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(231,'Chevron','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(232,'VGC','LAGOS','Lagos Island / Eti-Osa','[\"Victoria Garden City\"]',1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(233,'Ikate','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(234,'Osapa London','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(235,'Agungi','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(236,'Orchid Road','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(237,'Jakande','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(238,'Oniru','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(239,'Eko Atlantic','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(240,'Banana Island','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(241,'Epe','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(242,'Ibeju Lekki','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(243,'Badore','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(244,'Addo Road','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(245,'Abraham Adesanya','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(246,'Ogombo','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(247,'Awoyaya','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(248,'Lakowe','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(249,'Ikota','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47');
/*!40000 ALTER TABLE `acquisition_neighbourhoods` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `agents`
--

DROP TABLE IF EXISTS `agents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `agents` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `company_name` varchar(255) DEFAULT NULL,
  `license_number` varchar(100) DEFAULT NULL,
  `bio` text DEFAULT NULL,
  `profile_image_url` varchar(500) DEFAULT NULL,
  `is_verified` tinyint(1) DEFAULT 0,
  `verification_date` timestamp NULL DEFAULT NULL,
  `max_properties` int(11) DEFAULT 10,
  `max_appointments_per_day` int(11) DEFAULT 8,
  `is_active` tinyint(1) DEFAULT 1,
  `is_deleted` tinyint(1) DEFAULT 0,
  `deleted_at` timestamp NULL DEFAULT NULL,
  `deleted_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  KEY `idx_agents_user` (`user_id`),
  KEY `idx_agents_active` (`is_active`),
  KEY `idx_agents_verified` (`is_verified`),
  KEY `idx_agents_deleted` (`is_deleted`),
  CONSTRAINT `fk_agent_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `agents`
--

LOCK TABLES `agents` WRITE;
/*!40000 ALTER TABLE `agents` DISABLE KEYS */;
/*!40000 ALTER TABLE `agents` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ai_agent_configurations`
--

DROP TABLE IF EXISTS `ai_agent_configurations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `ai_agent_configurations` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(150) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `purpose` varchar(200) DEFAULT NULL,
  `system_instructions` text DEFAULT NULL,
  `temperature` double DEFAULT 0.7,
  `max_tokens` int(11) DEFAULT 1024,
  `enabled` tinyint(1) NOT NULL DEFAULT 1,
  `primary_provider_id` bigint(20) DEFAULT NULL,
  `model_identifier` varchar(200) DEFAULT NULL,
  `fallback_provider_id` bigint(20) DEFAULT NULL,
  `fallback_model` varchar(200) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ai_agent_configurations`
--

LOCK TABLES `ai_agent_configurations` WRITE;
/*!40000 ALTER TABLE `ai_agent_configurations` DISABLE KEYS */;
/*!40000 ALTER TABLE `ai_agent_configurations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `amenity_types`
--

DROP TABLE IF EXISTS `amenity_types`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `amenity_types` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `amenity_key` varchar(100) NOT NULL,
  `amenity_name` varchar(200) NOT NULL,
  `category` varchar(50) NOT NULL,
  `icon` varchar(100) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `display_order` int(11) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `amenity_key` (`amenity_key`),
  KEY `idx_amenity_types_category` (`category`),
  KEY `idx_amenity_types_active` (`is_active`)
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `amenity_types`
--

LOCK TABLES `amenity_types` WRITE;
/*!40000 ALTER TABLE `amenity_types` DISABLE KEYS */;
INSERT INTO `amenity_types` VALUES (1,'parking','Parking Space','BUILDING','car',1,1,'2026-10-30 11:42:45'),(2,'ac','Air Conditioning','INDOOR','snowflake',1,2,'2026-10-30 11:42:45'),(3,'furnished','Furnished','INDOOR','couch',1,3,'2026-10-30 11:42:45'),(4,'pet_friendly','Pet Friendly','POLICY','paw',1,4,'2026-10-30 11:42:45'),(5,'pool','Swimming Pool','OUTDOOR','water',1,5,'2026-10-30 11:42:45'),(6,'gym','Gym/Fitness Center','BUILDING','dumbbell',1,6,'2026-10-30 11:42:45'),(7,'security','24/7 Security','SECURITY','shield',1,7,'2026-10-30 11:42:45'),(8,'elevator','Elevator','BUILDING','arrow-up',1,8,'2026-10-30 11:42:45'),(9,'laundry','Laundry Facility','BUILDING','shirt',1,9,'2026-10-30 11:42:45'),(10,'wifi','High-Speed WiFi','INDOOR','wifi',1,10,'2026-10-30 11:42:45'),(11,'balcony','Balcony','INDOOR','sun',1,11,'2026-10-30 11:42:45'),(12,'storage','Storage Space','INDOOR','box',1,12,'2026-10-30 11:42:45'),(13,'garden','Garden','OUTDOOR','leaf',1,13,'2026-10-30 11:42:45'),(14,'generator','Backup Generator','BUILDING','zap',1,14,'2026-10-30 11:42:45'),(15,'water_tank','Water Storage','BUILDING','droplet',1,15,'2026-10-30 11:42:45');
/*!40000 ALTER TABLE `amenity_types` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `application_status_history`
--

DROP TABLE IF EXISTS `application_status_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `application_status_history` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `application_id` bigint(20) NOT NULL,
  `old_status` varchar(50) DEFAULT NULL,
  `new_status` varchar(50) NOT NULL,
  `changed_by` bigint(20) DEFAULT NULL,
  `change_reason` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `fk_ash_changed_by` (`changed_by`),
  KEY `idx_ash_application` (`application_id`),
  KEY `idx_ash_created` (`created_at`),
  CONSTRAINT `fk_ash_application` FOREIGN KEY (`application_id`) REFERENCES `property_applications` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ash_changed_by` FOREIGN KEY (`changed_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `application_status_history`
--

LOCK TABLES `application_status_history` WRITE;
/*!40000 ALTER TABLE `application_status_history` DISABLE KEYS */;
/*!40000 ALTER TABLE `application_status_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `appointments`
--

DROP TABLE IF EXISTS `appointments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `appointments` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint(20) NOT NULL,
  `agent_id` bigint(20) NOT NULL,
  `property_id` bigint(20) NOT NULL,
  `match_id` bigint(20) DEFAULT NULL,
  `appointment_date` date NOT NULL,
  `start_time` time NOT NULL,
  `end_time` time NOT NULL,
  `status` varchar(50) NOT NULL DEFAULT 'PENDING',
  `tenant_notes` text DEFAULT NULL,
  `agent_notes` text DEFAULT NULL,
  `rescheduled_from` bigint(20) DEFAULT NULL,
  `rescheduled_reason` text DEFAULT NULL,
  `confirmed_at` timestamp NULL DEFAULT NULL,
  `cancelled_at` timestamp NULL DEFAULT NULL,
  `cancellation_reason` text DEFAULT NULL,
  `completed_at` timestamp NULL DEFAULT NULL,
  `no_show_at` timestamp NULL DEFAULT NULL,
  `reminder_sent_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_appointment_agent_time_slot` (`agent_id`,`appointment_date`,`start_time`),
  KEY `fk_appointment_rescheduled_from` (`rescheduled_from`),
  KEY `idx_appointments_tenant` (`tenant_id`),
  KEY `idx_appointments_agent` (`agent_id`),
  KEY `idx_appointments_property` (`property_id`),
  KEY `idx_appointments_match` (`match_id`),
  KEY `idx_appointments_status` (`status`),
  KEY `idx_appointments_date` (`appointment_date`),
  KEY `idx_appointments_agent_date` (`agent_id`,`appointment_date`),
  KEY `idx_appointments_tenant_date` (`tenant_id`,`appointment_date`),
  KEY `idx_appointments_agent_status` (`agent_id`,`status`),
  KEY `idx_appointments_tenant_status` (`tenant_id`,`status`),
  KEY `idx_appointments_agent_time_slot` (`agent_id`,`appointment_date`,`start_time`,`end_time`),
  KEY `idx_appointments_agent_date_time` (`agent_id`,`appointment_date`,`start_time`,`end_time`),
  KEY `idx_appointments_agent_date_status` (`agent_id`,`appointment_date`,`status`),
  CONSTRAINT `fk_appointment_agent` FOREIGN KEY (`agent_id`) REFERENCES `agents` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_appointment_match` FOREIGN KEY (`match_id`) REFERENCES `swipe_matches` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_appointment_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_appointment_rescheduled_from` FOREIGN KEY (`rescheduled_from`) REFERENCES `appointments` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_appointment_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `appointments`
--

LOCK TABLES `appointments` WRITE;
/*!40000 ALTER TABLE `appointments` DISABLE KEYS */;
/*!40000 ALTER TABLE `appointments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `audit_logs`
--

DROP TABLE IF EXISTS `audit_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `audit_logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `action` varchar(50) NOT NULL,
  `table_name` varchar(100) NOT NULL,
  `record_id` bigint(20) DEFAULT NULL,
  `old_value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`old_value`)),
  `new_value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`new_value`)),
  `ip_address` varchar(45) DEFAULT NULL,
  `user_agent` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_action` (`action`),
  KEY `idx_table_record` (`table_name`,`record_id`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_user_created` (`user_id`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `audit_logs`
--

LOCK TABLES `audit_logs` WRITE;
/*!40000 ALTER TABLE `audit_logs` DISABLE KEYS */;
/*!40000 ALTER TABLE `audit_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `blocked_users`
--

DROP TABLE IF EXISTS `blocked_users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `blocked_users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `blocker_id` bigint(20) NOT NULL,
  `blocked_id` bigint(20) NOT NULL,
  `reason` varchar(500) DEFAULT NULL,
  `blocked_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `is_deleted` tinyint(1) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_blocker_blocked` (`blocker_id`,`blocked_id`),
  KEY `idx_blocked_users_blocker` (`blocker_id`),
  KEY `idx_blocked_users_blocked` (`blocked_id`),
  KEY `idx_blocked_at` (`blocked_at`),
  KEY `idx_blocker_blocked_active` (`blocker_id`,`blocked_id`,`is_deleted`),
  CONSTRAINT `fk_blocked_users_blocked` FOREIGN KEY (`blocked_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_blocked_users_blocker` FOREIGN KEY (`blocker_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `blocked_users`
--

LOCK TABLES `blocked_users` WRITE;
/*!40000 ALTER TABLE `blocked_users` DISABLE KEYS */;
/*!40000 ALTER TABLE `blocked_users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `conversations`
--

DROP TABLE IF EXISTS `conversations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `conversations` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user1_id` bigint(20) NOT NULL,
  `user2_id` bigint(20) NOT NULL,
  `match_id` bigint(20) DEFAULT NULL,
  `agent_id` bigint(20) DEFAULT NULL,
  `last_message_at` datetime DEFAULT NULL,
  `last_message_preview` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_conversations_user1` (`user1_id`),
  KEY `idx_conversations_user2` (`user2_id`),
  KEY `idx_conversations_users` (`user1_id`,`user2_id`),
  KEY `idx_conversations_match` (`match_id`),
  KEY `idx_conversations_agent` (`agent_id`),
  KEY `idx_conversations_agent_users` (`agent_id`,`user1_id`,`user2_id`),
  KEY `idx_conversations_last_message` (`last_message_at`),
  KEY `idx_conversations_user_active` (`user1_id`,`user2_id`,`last_message_at`),
  CONSTRAINT `fk_conversation_agent` FOREIGN KEY (`agent_id`) REFERENCES `agents` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_conversation_match` FOREIGN KEY (`match_id`) REFERENCES `swipe_matches` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_conversation_user1` FOREIGN KEY (`user1_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_conversation_user2` FOREIGN KEY (`user2_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `chk_conversation_type` CHECK (`match_id` is not null or `user1_id` is not null and `user2_id` is not null)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `conversations`
--

LOCK TABLES `conversations` WRITE;
/*!40000 ALTER TABLE `conversations` DISABLE KEYS */;
/*!40000 ALTER TABLE `conversations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int(11) NOT NULL,
  `version` varchar(50) DEFAULT NULL,
  `description` varchar(255) DEFAULT NULL,
  `type` varchar(20) NOT NULL,
  `script` varchar(255) NOT NULL,
  `checksum` int(11) DEFAULT NULL,
  `installed_by` varchar(100) DEFAULT NULL,
  `installed_on` timestamp NOT NULL DEFAULT current_timestamp(),
  `execution_time` int(11) DEFAULT NULL,
  `success` tinyint(4) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `idx_flyway_version` (`version`),
  KEY `idx_flyway_success` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `flyway_schema_history`
--

LOCK TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history` VALUES (1,'1','base_tables','SQL','V1__base_tables.sql',NULL,'root','2026-10-30 11:58:21',0,1),(2,'2','location_based_filtering','SQL','V2__location_based_filtering.sql',NULL,'root','2026-10-30 11:58:21',0,1),(3,'3','whatsapp_notifications','SQL','V3__whatsapp_notifications.sql',NULL,'root','2026-10-30 11:58:21',0,1),(4,'4','property_applications','SQL','V4__property_applications.sql',NULL,'root','2026-10-30 11:58:21',0,1),(5,'5','composite_indexes_performance','SQL','V5__composite_indexes_performance.sql',NULL,'root','2026-10-30 11:58:21',0,1),(6,'6','soft_delete_support','SQL','V6__soft_delete_support.sql',NULL,'root','2026-10-30 11:58:21',0,1),(7,'7','critical_indexes_and_constraints','SQL','V7__critical_indexes_and_constraints.sql',NULL,'root','2026-10-30 11:58:21',0,1),(8,'8','audit_logs','SQL','V8__audit_logs.sql',NULL,'root','2026-10-30 11:58:21',0,1),(9,'9','missing_indexes_and_fixes','SQL','V9__missing_indexes_and_fixes.sql',NULL,'root','2026-10-30 11:58:21',0,1),(10,'10','critical_production_fixes','SQL','V10__critical_production_fixes.sql',NULL,'root','2026-10-30 11:58:21',0,1),(11,'11','critical_fixes','SQL','V11__critical_fixes.sql',NULL,'root','2026-10-30 11:58:21',0,1),(12,'12','blocked_users','SQL','V12__blocked_users.sql',NULL,'root','2026-10-30 11:58:21',0,1),(13,'13','critical_database_fixes','SQL','V13__critical_database_fixes.sql',NULL,'root','2026-10-30 11:58:21',0,1),(14,'14','database_layer_review_fixes','SQL','V14__database_layer_review_fixes.sql',NULL,'root','2026-10-30 11:58:21',0,1),(15,'15','tenant_profile_indexes','SQL','V15__tenant_profile_indexes.sql',NULL,'root','2026-10-30 11:58:21',0,1),(16,'16','final_gap_resolution','SQL','V16__final_gap_resolution.sql',NULL,'root','2026-10-30 11:58:21',0,1),(17,'17','add_tenant_budget_columns','SQL','V17__add_tenant_budget_columns.sql',NULL,'root','2026-10-30 11:58:21',0,1),(18,'18','composite_covering_index','SQL','V18__composite_covering_index.sql',NULL,'root','2026-10-30 11:58:21',0,1),(19,'19','create_reports_table','SQL','V19__create_reports_table.sql',NULL,'root','2026-10-30 11:58:21',0,1),(20,'20','whatsapp_opt_out','SQL','V20__whatsapp_opt_out.sql',NULL,'root','2026-10-30 11:58:21',0,1),(21,'21','tenant_response_time_tracking','SQL','V21__tenant_response_time_tracking.sql',NULL,'root','2026-10-30 11:58:21',0,1),(22,'22','agent_appointment_system','SQL','V22__agent_appointment_system.sql',NULL,'root','2026-10-30 11:58:21',0,1),(23,'23','appointment_double_booking_constraints','SQL','V23__appointment_double_booking_constraints.sql',NULL,'root','2026-10-30 11:58:21',0,1),(24,'24','subscription_swipe_tracking','SQL','V24__subscription_swipe_tracking.sql',NULL,'root','2026-10-30 11:58:21',0,1),(25,'25','social_profiles_unique_and_conversations_last_message','SQL','V25__social_profiles_unique_and_conversations_last_message.sql',NULL,'root','2026-10-30 11:58:21',0,1),(26,'26a','property_alerts','SQL','V26a__property_alerts.sql',NULL,'root','2026-10-30 11:58:21',0,1),(27,'26b','resolve_deep_gap_analysis','SQL','V26b__resolve_deep_gap_analysis.sql',NULL,'root','2026-10-30 11:58:21',0,1),(28,'27','ab_testing_tables','SQL','V27__ab_testing_tables.sql',NULL,'root','2026-10-30 11:58:21',0,1),(29,'28','consolidated_gap_resolution','SQL','V28__consolidated_gap_resolution.sql',NULL,'root','2026-10-30 11:58:21',0,1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_agent_acquisitions`
--

DROP TABLE IF EXISTS `hh_agent_acquisitions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_agent_acquisitions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `agent_id` bigint(20) DEFAULT NULL,
  `whatsapp_number_e164` varchar(20) NOT NULL,
  `username` varchar(100) DEFAULT NULL,
  `first_name` varchar(100) DEFAULT NULL,
  `last_name` varchar(100) DEFAULT NULL,
  `company_name` varchar(200) DEFAULT NULL,
  `email` varchar(255) DEFAULT NULL,
  `acquisition_source` enum('WHATSAPP','MANUAL','IMPORT') DEFAULT 'WHATSAPP',
  `first_seen_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `last_message_at` timestamp NULL DEFAULT NULL,
  `account_status` enum('PROVISIONED','PENDING_ACTIVATION','ACTIVATED','REJECTED') DEFAULT 'PROVISIONED',
  `activation_token` varchar(255) DEFAULT NULL,
  `activation_expires_at` timestamp NULL DEFAULT NULL,
  `invited_via` enum('WHATSAPP','EMAIL','ADMIN_QUEUE') DEFAULT 'ADMIN_QUEUE',
  `invitation_sent_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  UNIQUE KEY `agent_id` (`agent_id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `activation_token` (`activation_token`),
  KEY `idx_agent_acc_phone` (`whatsapp_number_e164`),
  KEY `idx_agent_acc_status` (`account_status`),
  KEY `idx_agent_acc_token` (`activation_token`),
  CONSTRAINT `fk_agent_acc_agent` FOREIGN KEY (`agent_id`) REFERENCES `agents` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_agent_acc_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_agent_acquisitions`
--

LOCK TABLES `hh_agent_acquisitions` WRITE;
/*!40000 ALTER TABLE `hh_agent_acquisitions` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_agent_acquisitions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_fallback_routes`
--

DROP TABLE IF EXISTS `hh_ai_fallback_routes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_fallback_routes` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `task_key` varchar(100) NOT NULL,
  `sequence_order` int(11) NOT NULL DEFAULT 1,
  `provider_id` bigint(20) NOT NULL,
  `model_id` bigint(20) NOT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ai_fallback_routes_task_seq` (`task_key`,`sequence_order`),
  KEY `fk_ai_fallback_routes_provider` (`provider_id`),
  KEY `fk_ai_fallback_routes_model` (`model_id`),
  KEY `idx_ai_fallback_routes_task` (`task_key`,`is_active`,`sequence_order`),
  CONSTRAINT `fk_ai_fallback_routes_model` FOREIGN KEY (`model_id`) REFERENCES `hh_ai_models` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_ai_fallback_routes_provider` FOREIGN KEY (`provider_id`) REFERENCES `hh_ai_providers` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_fallback_routes`
--

LOCK TABLES `hh_ai_fallback_routes` WRITE;
/*!40000 ALTER TABLE `hh_ai_fallback_routes` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_ai_fallback_routes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_gateway_settings`
--

DROP TABLE IF EXISTS `hh_ai_gateway_settings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_gateway_settings` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `setting_key` varchar(100) NOT NULL,
  `setting_value` text DEFAULT NULL,
  `setting_type` varchar(50) DEFAULT 'STRING',
  `description` text DEFAULT NULL,
  `is_encrypted` tinyint(1) DEFAULT 0,
  `category` varchar(50) DEFAULT 'gateway',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `setting_key` (`setting_key`),
  KEY `idx_ai_gateway_settings_category` (`category`)
) ENGINE=InnoDB AUTO_INCREMENT=45 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_gateway_settings`
--

LOCK TABLES `hh_ai_gateway_settings` WRITE;
/*!40000 ALTER TABLE `hh_ai_gateway_settings` DISABLE KEYS */;
INSERT INTO `hh_ai_gateway_settings` VALUES (1,'gateway_enabled','true','STRING','Enable/disable the HH AI Gateway',0,'gateway','2026-12-25 15:19:14','2026-12-25 15:19:14'),(2,'health_check_interval_seconds','300','STRING','Interval between model health checks',0,'monitoring','2026-12-25 15:19:14','2026-12-25 15:19:14'),(3,'health_check_timeout_seconds','15','STRING','Timeout for health check requests',0,'monitoring','2026-12-25 15:19:14','2026-12-25 15:19:14'),(4,'default_max_tokens','4000','STRING','Default max output tokens',0,'defaults','2026-12-25 15:19:14','2026-12-25 15:19:14'),(5,'default_temperature','0.3','STRING','Default temperature',0,'defaults','2026-12-25 15:19:14','2026-12-25 15:19:14'),(6,'default_timeout_seconds','60','STRING','Default request timeout seconds',0,'defaults','2026-12-25 15:19:14','2026-12-25 15:19:14'),(7,'default_max_retries','2','STRING','Default max retries',0,'defaults','2026-12-25 15:19:14','2026-12-25 15:19:14'),(8,'circuit_breaker_failure_threshold','5','STRING','Consecutive failures before circuit opens',0,'resilience','2026-12-25 15:19:14','2026-12-25 15:19:14'),(9,'circuit_breaker_reset_seconds','300','STRING','Seconds before attempting circuit reset',0,'resilience','2026-12-25 15:19:14','2026-12-25 15:19:14'),(10,'enable_cost_tracking','true','STRING','Enable estimated cost tracking',0,'cost','2026-12-25 15:19:14','2026-12-25 15:19:14'),(11,'enable_usage_alerts','true','STRING','Enable usage limit alerts',0,'cost','2026-12-25 15:19:14','2026-12-25 15:19:14');
/*!40000 ALTER TABLE `hh_ai_gateway_settings` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_model_capabilities`
--

DROP TABLE IF EXISTS `hh_ai_model_capabilities`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_model_capabilities` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `model_id` bigint(20) NOT NULL,
  `capability` varchar(100) NOT NULL,
  `enabled` tinyint(1) DEFAULT 1,
  `notes` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ai_model_capabilities` (`model_id`,`capability`),
  KEY `idx_ai_model_capabilities_capability` (`capability`,`enabled`),
  CONSTRAINT `fk_ai_model_capabilities_model` FOREIGN KEY (`model_id`) REFERENCES `hh_ai_models` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_model_capabilities`
--

LOCK TABLES `hh_ai_model_capabilities` WRITE;
/*!40000 ALTER TABLE `hh_ai_model_capabilities` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_ai_model_capabilities` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_model_health`
--

DROP TABLE IF EXISTS `hh_ai_model_health`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_model_health` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `model_id` bigint(20) NOT NULL,
  `provider_name` varchar(100) DEFAULT NULL,
  `model_identifier` varchar(200) DEFAULT NULL,
  `status` enum('HEALTHY','DEGRADED','UNAVAILABLE','UNKNOWN') DEFAULT 'UNKNOWN',
  `is_reachable` tinyint(1) DEFAULT 0,
  `average_latency_ms` int(11) DEFAULT NULL,
  `last_successful_request` timestamp NULL DEFAULT NULL,
  `last_error` timestamp NULL DEFAULT NULL,
  `recent_error_count` int(11) DEFAULT 0,
  `rate_limited` tinyint(1) DEFAULT 0,
  `rate_limit_reset` timestamp NULL DEFAULT NULL,
  `checked_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `check_source` varchar(100) DEFAULT NULL,
  `error_message` text DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_ai_model_health_status` (`status`,`checked_at`),
  KEY `idx_ai_model_health_model_id` (`model_id`),
  CONSTRAINT `fk_ai_model_health_model` FOREIGN KEY (`model_id`) REFERENCES `hh_ai_models` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_model_health`
--

LOCK TABLES `hh_ai_model_health` WRITE;
/*!40000 ALTER TABLE `hh_ai_model_health` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_ai_model_health` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_models`
--

DROP TABLE IF EXISTS `hh_ai_models`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_models` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `provider_id` bigint(20) NOT NULL,
  `name` varchar(200) NOT NULL,
  `model_identifier` varchar(200) NOT NULL,
  `api_endpoint` varchar(500) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `context_window` int(11) DEFAULT NULL,
  `max_output_tokens` int(11) DEFAULT NULL,
  `input_price_per_1m` decimal(12,6) DEFAULT NULL,
  `output_price_per_1m` decimal(12,6) DEFAULT NULL,
  `is_free` tinyint(1) DEFAULT 0,
  `supports_vision` tinyint(1) DEFAULT 0,
  `supports_reasoning` tinyint(1) DEFAULT 0,
  `supports_tools` tinyint(1) DEFAULT 0,
  `supports_structured_output` tinyint(1) DEFAULT 0,
  `supports_streaming` tinyint(1) DEFAULT 0,
  `supports_embeddings` tinyint(1) DEFAULT 0,
  `is_available` tinyint(1) DEFAULT 1,
  `is_default` tinyint(1) DEFAULT 0,
  `last_successful_test` timestamp NULL DEFAULT NULL,
  `average_response_time_ms` int(11) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ai_models_provider_identifier` (`provider_id`,`model_identifier`),
  KEY `idx_ai_models_available` (`is_available`,`is_default`),
  KEY `idx_ai_models_provider` (`provider_id`),
  CONSTRAINT `fk_ai_models_provider` FOREIGN KEY (`provider_id`) REFERENCES `hh_ai_providers` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_models`
--

LOCK TABLES `hh_ai_models` WRITE;
/*!40000 ALTER TABLE `hh_ai_models` DISABLE KEYS */;
INSERT INTO `hh_ai_models` VALUES (1,3,'GPT-OSS 120B','gpt-oss-120b','https://api.groq.com/openai/v1',NULL,NULL,NULL,NULL,NULL,0,0,0,0,0,0,0,1,1,NULL,NULL,'2026-12-25 15:19:17','2026-12-26 12:21:47');
/*!40000 ALTER TABLE `hh_ai_models` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_processing_jobs`
--

DROP TABLE IF EXISTS `hh_ai_processing_jobs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_processing_jobs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_type` varchar(100) NOT NULL,
  `incoming_message_id` bigint(20) DEFAULT NULL,
  `extraction_result_id` bigint(20) DEFAULT NULL,
  `agent_acquisition_id` bigint(20) DEFAULT NULL,
  `property_id` bigint(20) DEFAULT NULL,
  `priority` int(11) DEFAULT 10,
  `status` enum('PENDING','PROCESSING','COMPLETED','FAILED','CANCELLED') DEFAULT 'PENDING',
  `attempt_count` int(11) DEFAULT 0,
  `max_attempts` int(11) DEFAULT 3,
  `error_message` text DEFAULT NULL,
  `result_json` text DEFAULT NULL,
  `scheduled_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `started_at` timestamp NULL DEFAULT NULL,
  `completed_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_jobs_status_priority` (`status`,`priority`,`scheduled_at`),
  KEY `idx_jobs_message` (`incoming_message_id`),
  KEY `idx_jobs_type` (`job_type`),
  KEY `fk_job_extraction` (`extraction_result_id`),
  KEY `fk_job_agent_acc` (`agent_acquisition_id`),
  KEY `fk_job_property` (`property_id`),
  CONSTRAINT `fk_job_agent_acc` FOREIGN KEY (`agent_acquisition_id`) REFERENCES `hh_agent_acquisitions` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_job_extraction` FOREIGN KEY (`extraction_result_id`) REFERENCES `hh_listing_extraction_results` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_job_message` FOREIGN KEY (`incoming_message_id`) REFERENCES `hh_incoming_messages` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_job_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_processing_jobs`
--

LOCK TABLES `hh_ai_processing_jobs` WRITE;
/*!40000 ALTER TABLE `hh_ai_processing_jobs` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_ai_processing_jobs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_prompt_versions`
--

DROP TABLE IF EXISTS `hh_ai_prompt_versions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_prompt_versions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `prompt_key` varchar(100) NOT NULL,
  `worker_name` varchar(100) NOT NULL,
  `version` varchar(50) NOT NULL,
  `system_prompt` text NOT NULL,
  `user_prompt_template` text NOT NULL,
  `output_schema_json` text DEFAULT NULL,
  `variables_json` text DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 0,
  `is_draft` tinyint(1) DEFAULT 1,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `activated_at` timestamp NULL DEFAULT NULL,
  `description` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ai_prompt_versions_worker_version` (`worker_name`,`version`),
  KEY `idx_ai_prompt_versions_worker` (`worker_name`,`is_active`),
  KEY `idx_ai_prompt_versions_key` (`prompt_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_prompt_versions`
--

LOCK TABLES `hh_ai_prompt_versions` WRITE;
/*!40000 ALTER TABLE `hh_ai_prompt_versions` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_ai_prompt_versions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_prompts`
--

DROP TABLE IF EXISTS `hh_ai_prompts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_prompts` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `worker_name` varchar(100) NOT NULL,
  `version` varchar(50) NOT NULL,
  `system_prompt` text NOT NULL,
  `user_prompt_template` text NOT NULL,
  `output_schema_json` text DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ai_prompts_worker_version` (`worker_name`,`version`),
  KEY `idx_ai_prompts_active` (`is_active`,`worker_name`),
  KEY `fk_ai_prompts_created_by` (`created_by`),
  CONSTRAINT `fk_ai_prompts_created_by` FOREIGN KEY (`created_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_prompts`
--

LOCK TABLES `hh_ai_prompts` WRITE;
/*!40000 ALTER TABLE `hh_ai_prompts` DISABLE KEYS */;
INSERT INTO `hh_ai_prompts` VALUES (1,'message_classification','1.0.0','You are an AI classifier for real estate WhatsApp messages in Nigeria. Classify each message as one of: RENTAL, SALE, SHORTLET, COMMERCIAL, LAND, DEVELOPMENT, PROPERTY_MANAGEMENT, DUPLICATE, or NON_PROPERTY. Set isPropertyAd=true for any property advertisement. Return JSON only.','Classify this WhatsApp message as a property advertisement type. Return JSON with fields: messageType (enum), isPropertyAd (boolean), confidence (0-100), reason (string), flags (list of strings).\n\nMessage: {{message_text}}\nSource Group: {{source_group}}','{\"type\":\"object\",\"properties\":{\"messageType\":{\"type\":\"string\"},\"isPropertyAd\":{\"type\":\"boolean\"},\"confidence\":{\"type\":\"number\"},\"reason\":{\"type\":\"string\"},\"flags\":{\"type\":\"array\"}},\"required\":[\"messageType\",\"isPropertyAd\",\"confidence\",\"reason\"]}',1,NULL,'2026-12-25 15:19:13','2026-12-25 15:19:13'),(2,'property_extraction','1.0.0','You are a property listing extraction AI. Extract structured property data from Nigerian real estate WhatsApp ads. Parse informal terms: \"4.5m yearly\" = price 4500000, rental period yearly. \"BQ\" = boys quarter. \"250m\" likely means â‚¦250 million for sale. Handle Nigerian currency (â‚¦ or NGN). Return JSON only with the exact schema provided. Use null for unknown fields. Include a confidence score per field.','Extract property listing data from this WhatsApp advertisement. Parse Nigerian real estate terminology. The sender\'s WhatsApp number is {{sender_phone}}. Return JSON matching this schema:\n{\n  \"overallConfidence\": 85.5,\n  \"property\": {\"title\": \"string\", \"propertyType\": \"string\", \"transactionType\": \"string\", \"bedrooms\": 2, \"bathrooms\": 2.0, \"toilets\": 2, \"livingRooms\": 1, \"floors\": 1, \"furnishingStatus\": \"string\", \"parking\": true, \"propertyCondition\": \"string\", \"facilities\": [\"string\"], \"securityFeatures\": [\"string\"]},\n  \"location\": {\"state\": \"string\", \"city\": \"string\", \"localGovernmentArea\": \"string\", \"neighbourhood\": \"string\", \"estate\": \"string\", \"street\": \"string\", \"nearbyLandmarks\": \"string\", \"latitude\": null, \"longitude\": null},\n  \"financial\": {\"price\": 4500000, \"currency\": \"NGN\", \"rentalPeriod\": \"yearly\", \"agencyFee\": null, \"legalFee\": null, \"cautionFee\": null, \"serviceCharge\": null, \"paymentConditions\": \"string\", \"negotiable\": true},\n  \"agent\": {\"phone\": \"{{sender_phone}}\", \"name\": \"string\", \"company\": \"string\", \"sourceGroup\": \"{{source_group}}\"},\n  \"media\": {\"imageUrls\": [\"string\"], \"imageDescriptions\": [\"string\"]},\n  \"rawText\": \"{{message_text}}\"\n}\n\nMessage text: {{message_text}}','{\"type\":\"object\",\"properties\":{\"overallConfidence\":{\"type\":\"number\"},\"property\":{\"type\":\"object\"},\"location\":{\"type\":\"object\"},\"financial\":{\"type\":\"object\"},\"agent\":{\"type\":\"object\"},\"media\":{\"type\":\"object\"},\"rawText\":{\"type\":\"string\"}},\"required\":[\"overallConfidence\",\"property\",\"location\",\"financial\"]}',1,NULL,'2026-12-25 15:19:13','2026-12-25 15:19:13');
/*!40000 ALTER TABLE `hh_ai_prompts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_providers`
--

DROP TABLE IF EXISTS `hh_ai_providers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_providers` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `provider_type` varchar(50) NOT NULL,
  `api_endpoint` varchar(500) DEFAULT NULL,
  `api_key_encrypted` text DEFAULT NULL,
  `model_name` varchar(200) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `priority` int(11) DEFAULT 0,
  `config_json` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ai_providers_name` (`name`),
  KEY `idx_ai_providers_active` (`is_active`,`priority`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_providers`
--

LOCK TABLES `hh_ai_providers` WRITE;
/*!40000 ALTER TABLE `hh_ai_providers` DISABLE KEYS */;
INSERT INTO `hh_ai_providers` VALUES (1,'OpenAI','OPENAI','https://api.openai.com/v1/chat/completions',NULL,'gpt-4o-mini',1,1,'{}','2026-12-25 15:19:13','2026-12-25 15:19:13'),(2,'Anthropic','ANTHROPIC','https://api.anthropic.com/v1/messages',NULL,'claude-3-5-sonnet-20241022',0,2,'{}','2026-12-25 15:19:13','2026-12-25 15:19:13'),(3,'Groq','GROQ',NULL,NULL,NULL,1,0,NULL,'2026-12-25 15:19:17','2026-12-25 15:19:17');
/*!40000 ALTER TABLE `hh_ai_providers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_requests`
--

DROP TABLE IF EXISTS `hh_ai_requests`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_requests` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `request_id` varchar(100) NOT NULL,
  `task_key` varchar(100) DEFAULT NULL,
  `worker_name` varchar(100) DEFAULT NULL,
  `provider_name` varchar(100) DEFAULT NULL,
  `model_identifier` varchar(200) DEFAULT NULL,
  `system_prompt` text DEFAULT NULL,
  `user_prompt` text DEFAULT NULL,
  `response_content` text DEFAULT NULL,
  `response_format` varchar(50) DEFAULT NULL,
  `input_tokens` int(11) DEFAULT NULL,
  `output_tokens` int(11) DEFAULT NULL,
  `estimated_cost` decimal(12,6) DEFAULT NULL,
  `duration_ms` bigint(20) DEFAULT NULL,
  `status` enum('SUCCESS','FAILED','FALLBACK_USED') DEFAULT 'SUCCESS',
  `error_message` text DEFAULT NULL,
  `fallback_chain` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`fallback_chain`)),
  `request_metadata` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`request_metadata`)),
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `request_id` (`request_id`),
  KEY `idx_ai_requests_request_id` (`request_id`),
  KEY `idx_ai_requests_task` (`task_key`),
  KEY `idx_ai_requests_provider_model` (`provider_name`,`model_identifier`),
  KEY `idx_ai_requests_created` (`created_at`),
  KEY `idx_ai_requests_status` (`status`,`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_requests`
--

LOCK TABLES `hh_ai_requests` WRITE;
/*!40000 ALTER TABLE `hh_ai_requests` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_ai_requests` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_settings`
--

DROP TABLE IF EXISTS `hh_ai_settings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_settings` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `setting_key` varchar(100) NOT NULL,
  `setting_value` text DEFAULT NULL,
  `setting_type` varchar(50) DEFAULT 'STRING',
  `description` text DEFAULT NULL,
  `is_encrypted` tinyint(1) DEFAULT 0,
  `category` varchar(50) DEFAULT 'general',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `setting_key` (`setting_key`),
  KEY `idx_ai_settings_category` (`category`)
) ENGINE=InnoDB AUTO_INCREMENT=77 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_settings`
--

LOCK TABLES `hh_ai_settings` WRITE;
/*!40000 ALTER TABLE `hh_ai_settings` DISABLE KEYS */;
INSERT INTO `hh_ai_settings` VALUES (1,'publishing_mode','HYBRID','STRING','Publishing mode: AUTOMATIC, APPROVAL_REQUIRED, or HYBRID',0,'publishing','2026-12-25 15:15:49','2026-12-25 15:15:49'),(2,'confidence_threshold_auto_publish','0.85','STRING','Minimum AI confidence score for automatic publishing',0,'publishing','2026-12-25 15:15:49','2026-12-25 15:15:49'),(3,'confidence_threshold_review','0.50','STRING','Minimum AI confidence score to avoid rejection',0,'publishing','2026-12-25 15:15:49','2026-12-25 15:15:49'),(4,'social_posting_daily_limit','10','STRING','Maximum social media posts per day',0,'social','2026-12-25 15:15:49','2026-12-25 15:15:49'),(5,'social_preferred_time','{\"facebook\":\"18:00\",\"instagram\":\"12:00\",\"tiktok\":\"19:00\"}','STRING','Preferred posting times per platform',0,'social','2026-12-25 15:15:49','2026-12-25 15:15:49'),(6,'sitemap_enabled','true','STRING','Enable XML sitemap generation',0,'seo','2026-12-25 15:15:49','2026-12-25 15:15:49'),(7,'location_pages_min_properties','5','STRING','Minimum properties needed for a location landing page',0,'seo','2026-12-25 15:15:49','2026-12-25 15:15:49'),(8,'duplicate_detection_threshold','0.80','STRING','Similarity threshold for duplicate detection',0,'duplicates','2026-12-25 15:15:49','2026-12-25 15:15:49'),(9,'openai_model','gpt-4o-mini','STRING','OpenAI model for AI workers',0,'ai','2026-12-25 15:15:49','2026-12-25 15:15:49'),(10,'openai_max_tokens','4000','STRING','Max tokens for OpenAI completions',0,'ai','2026-12-25 15:15:49','2026-12-25 15:15:49'),(11,'openai_temperature','0.3','STRING','Temperature for extraction tasks',0,'ai','2026-12-25 15:15:49','2026-12-25 15:15:49'),(12,'whatsapp_webhook_secret','','STRING','Webhook secret for WhatsApp message verification',0,'whatsapp','2026-12-25 15:15:49','2026-12-25 15:15:49'),(25,'hhi_sitemap_enabled','true','STRING','Enable HHI sitemap generation',0,'seo','2026-12-25 15:19:13','2026-12-25 15:19:13'),(26,'hhi_location_pages_min_properties','5','STRING','Min properties for location landing page',0,'seo','2026-12-25 15:19:13','2026-12-25 15:19:13'),(27,'hhi_daily_post_limit','10','STRING','Max social posts per day',0,'social','2026-12-25 15:19:13','2026-12-25 15:19:13');
/*!40000 ALTER TABLE `hh_ai_settings` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_sources`
--

DROP TABLE IF EXISTS `hh_ai_sources`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_sources` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `source_name` varchar(200) NOT NULL,
  `source_type` enum('WHATSAPP_GROUP','WHATSAPP_CHANNEL','WHATSAPP_DM','AGENT_SUBMISSION','MANUAL_FORWARD') NOT NULL,
  `whatsapp_number` varchar(20) DEFAULT NULL,
  `group_identifier` varchar(100) DEFAULT NULL,
  `display_name` varchar(200) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `config_json` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ai_sources_group` (`group_identifier`),
  KEY `idx_ai_sources_active` (`is_active`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_sources`
--

LOCK TABLES `hh_ai_sources` WRITE;
/*!40000 ALTER TABLE `hh_ai_sources` DISABLE KEYS */;
INSERT INTO `hh_ai_sources` VALUES (1,'WhatsApp - Lagos Property Groups','WHATSAPP_GROUP',NULL,'+2348012345678-lagos-properties','Lagos Property Hub',1,'{}','2026-12-25 15:19:13','2026-12-25 15:19:13');
/*!40000 ALTER TABLE `hh_ai_sources` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_task_routes`
--

DROP TABLE IF EXISTS `hh_ai_task_routes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_task_routes` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `task_key` varchar(100) NOT NULL,
  `task_name` varchar(200) NOT NULL,
  `description` text DEFAULT NULL,
  `primary_provider_id` bigint(20) DEFAULT NULL,
  `primary_model_id` bigint(20) DEFAULT NULL,
  `secondary_provider_id` bigint(20) DEFAULT NULL,
  `secondary_model_id` bigint(20) DEFAULT NULL,
  `fallback_model_id` bigint(20) DEFAULT NULL,
  `max_tokens` int(11) DEFAULT NULL,
  `temperature` decimal(4,2) DEFAULT NULL,
  `timeout_seconds` int(11) DEFAULT 60,
  `max_retries` int(11) DEFAULT 2,
  `preferred_response_format` enum('text','json','structured') DEFAULT 'text',
  `max_cost_per_task` decimal(12,6) DEFAULT 0.000000,
  `is_active` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `task_key` (`task_key`),
  KEY `fk_ai_task_routes_primary_provider` (`primary_provider_id`),
  KEY `fk_ai_task_routes_primary_model` (`primary_model_id`),
  KEY `fk_ai_task_routes_secondary_provider` (`secondary_provider_id`),
  KEY `fk_ai_task_routes_secondary_model` (`secondary_model_id`),
  KEY `fk_ai_task_routes_fallback_model` (`fallback_model_id`),
  KEY `idx_ai_task_routes_active` (`is_active`,`task_key`),
  CONSTRAINT `fk_ai_task_routes_fallback_model` FOREIGN KEY (`fallback_model_id`) REFERENCES `hh_ai_models` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_ai_task_routes_primary_model` FOREIGN KEY (`primary_model_id`) REFERENCES `hh_ai_models` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_ai_task_routes_primary_provider` FOREIGN KEY (`primary_provider_id`) REFERENCES `hh_ai_providers` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_ai_task_routes_secondary_model` FOREIGN KEY (`secondary_model_id`) REFERENCES `hh_ai_models` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_ai_task_routes_secondary_provider` FOREIGN KEY (`secondary_provider_id`) REFERENCES `hh_ai_providers` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_task_routes`
--

LOCK TABLES `hh_ai_task_routes` WRITE;
/*!40000 ALTER TABLE `hh_ai_task_routes` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_ai_task_routes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_usage_limits`
--

DROP TABLE IF EXISTS `hh_ai_usage_limits`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_usage_limits` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `scope_type` enum('GLOBAL','DAILY','MONTHLY','PER_MODEL','PER_WORKER','PER_PROVIDER') NOT NULL,
  `scope_key` varchar(200) NOT NULL,
  `daily_token_limit` bigint(20) DEFAULT NULL,
  `monthly_token_limit` bigint(20) DEFAULT NULL,
  `max_spend_decimal` decimal(12,6) DEFAULT NULL,
  `max_spend_currency` varchar(10) DEFAULT 'USD',
  `current_spend_decimal` decimal(12,6) DEFAULT 0.000000,
  `alert_threshold_percent` int(11) DEFAULT 80,
  `is_active` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_ai_usage_limits_scope` (`scope_type`,`scope_key`),
  KEY `idx_ai_usage_limits_active` (`is_active`,`scope_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_usage_limits`
--

LOCK TABLES `hh_ai_usage_limits` WRITE;
/*!40000 ALTER TABLE `hh_ai_usage_limits` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_ai_usage_limits` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_usage_logs`
--

DROP TABLE IF EXISTS `hh_ai_usage_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_usage_logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `request_id` varchar(100) NOT NULL,
  `provider_name` varchar(100) DEFAULT NULL,
  `model_identifier` varchar(200) DEFAULT NULL,
  `task_key` varchar(100) DEFAULT NULL,
  `worker_name` varchar(100) DEFAULT NULL,
  `input_tokens` int(11) DEFAULT 0,
  `output_tokens` int(11) DEFAULT 0,
  `estimated_cost` decimal(12,6) DEFAULT 0.000000,
  `duration_ms` bigint(20) DEFAULT NULL,
  `status` enum('SUCCESS','FAILED','FALLBACK_USED') DEFAULT 'SUCCESS',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_usage_logs_request` (`request_id`),
  KEY `idx_usage_logs_provider_model` (`provider_name`,`model_identifier`),
  KEY `idx_usage_logs_task` (`task_key`),
  KEY `idx_usage_logs_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_usage_logs`
--

LOCK TABLES `hh_ai_usage_logs` WRITE;
/*!40000 ALTER TABLE `hh_ai_usage_logs` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_ai_usage_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_ai_worker_logs`
--

DROP TABLE IF EXISTS `hh_ai_worker_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_ai_worker_logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `worker_name` varchar(100) NOT NULL,
  `job_id` bigint(20) DEFAULT NULL,
  `status` enum('SUCCESS','FAILURE','RETRY') NOT NULL,
  `message` text DEFAULT NULL,
  `execution_time_ms` int(11) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_worker_logs_worker` (`worker_name`,`created_at`),
  KEY `idx_worker_logs_status` (`status`,`created_at`),
  KEY `fk_worker_log_job` (`job_id`),
  CONSTRAINT `fk_worker_log_job` FOREIGN KEY (`job_id`) REFERENCES `hh_ai_processing_jobs` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_ai_worker_logs`
--

LOCK TABLES `hh_ai_worker_logs` WRITE;
/*!40000 ALTER TABLE `hh_ai_worker_logs` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_ai_worker_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_incoming_messages`
--

DROP TABLE IF EXISTS `hh_incoming_messages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_incoming_messages` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `source_id` bigint(20) NOT NULL,
  `source_message_id` varchar(255) NOT NULL,
  `sender_phone_e164` varchar(20) DEFAULT NULL,
  `message_text` text DEFAULT NULL,
  `message_timestamp` datetime DEFAULT NULL,
  `received_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `classification_status` enum('PENDING','CLASSIFIED','FAILED') DEFAULT 'PENDING',
  `message_type` enum('RENTAL','SALE','SHORTLET','COMMERCIAL','LAND','DEVELOPMENT','PROPERTY_MANAGEMENT','DUPLICATE','NON_PROPERTY') DEFAULT NULL,
  `classification_confidence` decimal(5,2) DEFAULT NULL,
  `classification_details` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`classification_details`)),
  `processing_status` enum('PENDING','PROCESSING','CLASSIFIED','AGENT_ONBOARDED','EXTRACTION_DONE','DUPLICATE_CHECKED','VALIDATED','PUBLISHED','REJECTED','FAILED') DEFAULT 'PENDING',
  `is_property_ad` tinyint(1) DEFAULT 0,
  `rejection_reason` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_incoming_source_msg` (`source_id`,`source_message_id`),
  KEY `idx_incoming_status` (`processing_status`),
  KEY `idx_incoming_classification` (`classification_status`),
  KEY `idx_incoming_sender` (`sender_phone_e164`),
  KEY `idx_incoming_received` (`received_at`),
  CONSTRAINT `fk_incoming_source` FOREIGN KEY (`source_id`) REFERENCES `hh_ai_sources` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_incoming_messages`
--

LOCK TABLES `hh_incoming_messages` WRITE;
/*!40000 ALTER TABLE `hh_incoming_messages` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_incoming_messages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_listing_extraction_results`
--

DROP TABLE IF EXISTS `hh_listing_extraction_results`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_listing_extraction_results` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `incoming_message_id` bigint(20) NOT NULL,
  `agent_acquisition_id` bigint(20) DEFAULT NULL,
  `ai_provider_used` varchar(100) DEFAULT NULL,
  `raw_extraction_json` text DEFAULT NULL,
  `confidence_score` decimal(5,2) DEFAULT NULL,
  `overall_confidence` decimal(5,2) DEFAULT NULL,
  `extracted_fields` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`extracted_fields`)),
  `property_type_extracted` varchar(100) DEFAULT NULL,
  `transaction_type_extracted` varchar(50) DEFAULT NULL,
  `bedrooms_extracted` int(11) DEFAULT NULL,
  `bathrooms_extracted` decimal(5,2) DEFAULT NULL,
  `price_extracted` decimal(16,2) DEFAULT NULL,
  `currency_extracted` varchar(10) DEFAULT NULL,
  `location_extracted` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`location_extracted`)),
  `validation_issues` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`validation_issues`)),
  `is_duplicate` tinyint(1) DEFAULT 0,
  `duplicate_of_listing_id` bigint(20) DEFAULT NULL,
  `duplicate_confidence` decimal(5,2) DEFAULT NULL,
  `status` enum('EXTRACTED','VALIDATED','PENDING_REVIEW','REJECTED') DEFAULT 'EXTRACTED',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_extraction_message` (`incoming_message_id`),
  KEY `idx_extraction_agent` (`agent_acquisition_id`),
  KEY `idx_extraction_status` (`status`),
  KEY `idx_extraction_duplicate` (`is_duplicate`),
  CONSTRAINT `fk_extraction_agent` FOREIGN KEY (`agent_acquisition_id`) REFERENCES `hh_agent_acquisitions` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_extraction_message` FOREIGN KEY (`incoming_message_id`) REFERENCES `hh_incoming_messages` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_listing_extraction_results`
--

LOCK TABLES `hh_listing_extraction_results` WRITE;
/*!40000 ALTER TABLE `hh_listing_extraction_results` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_listing_extraction_results` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_listing_source_links`
--

DROP TABLE IF EXISTS `hh_listing_source_links`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_listing_source_links` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `incoming_message_id` bigint(20) NOT NULL,
  `extraction_result_id` bigint(20) DEFAULT NULL,
  `link_confidence` decimal(5,2) DEFAULT NULL,
  `linked_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_source_property` (`property_id`,`incoming_message_id`),
  KEY `idx_source_message` (`incoming_message_id`),
  KEY `idx_source_extraction` (`extraction_result_id`),
  CONSTRAINT `fk_source_extraction` FOREIGN KEY (`extraction_result_id`) REFERENCES `hh_listing_extraction_results` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_source_message` FOREIGN KEY (`incoming_message_id`) REFERENCES `hh_incoming_messages` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_source_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_listing_source_links`
--

LOCK TABLES `hh_listing_source_links` WRITE;
/*!40000 ALTER TABLE `hh_listing_source_links` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_listing_source_links` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_location_content`
--

DROP TABLE IF EXISTS `hh_location_content`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_location_content` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `location_id` bigint(20) DEFAULT NULL,
  `title` varchar(300) NOT NULL,
  `slug` varchar(300) DEFAULT NULL,
  `meta_title` varchar(300) DEFAULT NULL,
  `meta_description` text DEFAULT NULL,
  `h1_heading` varchar(300) DEFAULT NULL,
  `content` longtext DEFAULT NULL,
  `property_type` varchar(100) DEFAULT NULL,
  `transaction_type` varchar(50) DEFAULT NULL,
  `property_count` int(11) DEFAULT 0,
  `status` enum('DRAFT','PUBLISHED','ARCHIVED') DEFAULT 'DRAFT',
  `ai_generated` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `slug` (`slug`),
  KEY `idx_location_content_slug` (`slug`),
  KEY `idx_location_content_location` (`location_id`),
  KEY `idx_location_content_type` (`property_type`,`transaction_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_location_content`
--

LOCK TABLES `hh_location_content` WRITE;
/*!40000 ALTER TABLE `hh_location_content` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_location_content` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_message_attachments`
--

DROP TABLE IF EXISTS `hh_message_attachments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_message_attachments` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `incoming_message_id` bigint(20) NOT NULL,
  `attachment_type` enum('IMAGE','VIDEO','DOCUMENT') NOT NULL,
  `file_url` varchar(500) NOT NULL,
  `file_size_bytes` bigint(20) DEFAULT NULL,
  `mime_type` varchar(100) DEFAULT NULL,
  `sha256_hash` varchar(64) DEFAULT NULL,
  `ai_caption` varchar(500) DEFAULT NULL,
  `display_order` int(11) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_attachment_message` (`incoming_message_id`),
  KEY `idx_attachment_hash` (`sha256_hash`),
  CONSTRAINT `fk_attachment_message` FOREIGN KEY (`incoming_message_id`) REFERENCES `hh_incoming_messages` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_message_attachments`
--

LOCK TABLES `hh_message_attachments` WRITE;
/*!40000 ALTER TABLE `hh_message_attachments` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_message_attachments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_payment_gateway_config`
--

DROP TABLE IF EXISTS `hh_payment_gateway_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_payment_gateway_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `provider` varchar(50) NOT NULL DEFAULT 'flutterwave',
  `secret_key_encrypted` text NOT NULL,
  `public_key_encrypted` text DEFAULT NULL,
  `encryption_key_encrypted` text DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 0,
  `is_test_mode` tinyint(1) DEFAULT 1,
  `webhook_url` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `created_by` bigint(20) DEFAULT NULL,
  `updated_by` bigint(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_hh_payment_gateway_provider` (`provider`),
  KEY `idx_hh_payment_gateway_active` (`is_active`,`provider`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_payment_gateway_config`
--

LOCK TABLES `hh_payment_gateway_config` WRITE;
/*!40000 ALTER TABLE `hh_payment_gateway_config` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_payment_gateway_config` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_payment_transactions`
--

DROP TABLE IF EXISTS `hh_payment_transactions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_payment_transactions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `package_id` bigint(20) DEFAULT NULL,
  `flutterwave_ref` varchar(200) DEFAULT NULL,
  `tx_ref` varchar(200) NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `currency` varchar(10) DEFAULT 'USD',
  `status` enum('PENDING','SUCCESSFUL','FAILED','CANCELLED') DEFAULT 'PENDING',
  `payment_date` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `tx_ref` (`tx_ref`),
  KEY `fk_hh_payment_transactions_package` (`package_id`),
  KEY `idx_hh_payment_transactions_user` (`user_id`),
  KEY `idx_hh_payment_transactions_tx_ref` (`tx_ref`),
  KEY `idx_hh_payment_transactions_status` (`status`),
  CONSTRAINT `fk_hh_payment_transactions_package` FOREIGN KEY (`package_id`) REFERENCES `hh_subscription_packages` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_hh_payment_transactions_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_payment_transactions`
--

LOCK TABLES `hh_payment_transactions` WRITE;
/*!40000 ALTER TABLE `hh_payment_transactions` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_payment_transactions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_seo_articles`
--

DROP TABLE IF EXISTS `hh_seo_articles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_seo_articles` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) DEFAULT NULL,
  `title` varchar(500) NOT NULL,
  `slug` varchar(300) DEFAULT NULL,
  `content` longtext DEFAULT NULL,
  `excerpt` varchar(500) DEFAULT NULL,
  `focus_keyword` varchar(200) DEFAULT NULL,
  `meta_title` varchar(300) DEFAULT NULL,
  `meta_description` text DEFAULT NULL,
  `og_title` varchar(300) DEFAULT NULL,
  `og_description` text DEFAULT NULL,
  `canonical_url` varchar(500) DEFAULT NULL,
  `status` enum('DRAFT','PUBLISHED','ARCHIVED') DEFAULT 'DRAFT',
  `ai_generated` tinyint(1) DEFAULT 1,
  `confidence_score` decimal(5,2) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `published_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `slug` (`slug`),
  KEY `idx_seo_articles_slug` (`slug`),
  KEY `idx_seo_articles_status` (`status`),
  KEY `idx_seo_articles_property` (`property_id`),
  CONSTRAINT `fk_seo_article_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_seo_articles`
--

LOCK TABLES `hh_seo_articles` WRITE;
/*!40000 ALTER TABLE `hh_seo_articles` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_seo_articles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_seo_metadata`
--

DROP TABLE IF EXISTS `hh_seo_metadata`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_seo_metadata` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `slug` varchar(300) DEFAULT NULL,
  `seo_title` varchar(300) DEFAULT NULL,
  `meta_description` text DEFAULT NULL,
  `h1_heading` varchar(300) DEFAULT NULL,
  `property_description_seo` text DEFAULT NULL,
  `canonical_url` varchar(500) DEFAULT NULL,
  `og_title` varchar(300) DEFAULT NULL,
  `og_description` text DEFAULT NULL,
  `og_image_url` varchar(500) DEFAULT NULL,
  `structured_data_json` text DEFAULT NULL,
  `location_keywords` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`location_keywords`)),
  `internal_links_json` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_seo_property` (`property_id`),
  UNIQUE KEY `slug` (`slug`),
  KEY `idx_seo_slug` (`slug`),
  CONSTRAINT `fk_seo_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_seo_metadata`
--

LOCK TABLES `hh_seo_metadata` WRITE;
/*!40000 ALTER TABLE `hh_seo_metadata` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_seo_metadata` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_social_accounts`
--

DROP TABLE IF EXISTS `hh_social_accounts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_social_accounts` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `platform` enum('FACEBOOK','INSTAGRAM','TIKTOK') NOT NULL,
  `account_name` varchar(200) DEFAULT NULL,
  `account_id_external` varchar(255) DEFAULT NULL,
  `access_token_encrypted` text DEFAULT NULL,
  `refresh_token_encrypted` text DEFAULT NULL,
  `token_expires_at` timestamp NULL DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `config_json` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_social_platform_account` (`platform`,`account_id_external`),
  KEY `idx_social_active` (`is_active`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_social_accounts`
--

LOCK TABLES `hh_social_accounts` WRITE;
/*!40000 ALTER TABLE `hh_social_accounts` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_social_accounts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_social_posts`
--

DROP TABLE IF EXISTS `hh_social_posts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_social_posts` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) DEFAULT NULL,
  `account_id` bigint(20) DEFAULT NULL,
  `platform` enum('FACEBOOK','INSTAGRAM','TIKTOK') NOT NULL,
  `post_type` enum('FEED','STORY','VIDEO') DEFAULT 'FEED',
  `caption` text DEFAULT NULL,
  `headline` varchar(500) DEFAULT NULL,
  `hashtags` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`hashtags`)),
  `call_to_action` varchar(255) DEFAULT NULL,
  `media_urls_json` text DEFAULT NULL,
  `scheduled_at` timestamp NULL DEFAULT NULL,
  `posted` tinyint(1) DEFAULT 0,
  `external_post_id` varchar(255) DEFAULT NULL,
  `external_post_url` varchar(500) DEFAULT NULL,
  `status` enum('DRAFT','SCHEDULED','PUBLISHED','FAILED','SKIPPED') DEFAULT 'DRAFT',
  `failure_reason` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_social_posts_status` (`status`),
  KEY `idx_social_posts_scheduled` (`scheduled_at`),
  KEY `idx_social_posts_property` (`property_id`),
  KEY `fk_social_post_account` (`account_id`),
  CONSTRAINT `fk_social_post_account` FOREIGN KEY (`account_id`) REFERENCES `hh_social_accounts` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_social_post_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_social_posts`
--

LOCK TABLES `hh_social_posts` WRITE;
/*!40000 ALTER TABLE `hh_social_posts` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_social_posts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_social_publication_logs`
--

DROP TABLE IF EXISTS `hh_social_publication_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_social_publication_logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `post_id` bigint(20) NOT NULL,
  `status` enum('ATTEMPTED','SUCCESS','FAILED') NOT NULL,
  `response_json` text DEFAULT NULL,
  `error_message` text DEFAULT NULL,
  `engagement_data` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`engagement_data`)),
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_social_log_post` (`post_id`),
  KEY `idx_social_log_created` (`created_at`),
  CONSTRAINT `fk_social_log_post` FOREIGN KEY (`post_id`) REFERENCES `hh_social_posts` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_social_publication_logs`
--

LOCK TABLES `hh_social_publication_logs` WRITE;
/*!40000 ALTER TABLE `hh_social_publication_logs` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_social_publication_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_subscription_packages`
--

DROP TABLE IF EXISTS `hh_subscription_packages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_subscription_packages` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `plan_type` enum('FREE','BASIC','PREMIUM') NOT NULL,
  `description` text DEFAULT NULL,
  `price` decimal(10,2) NOT NULL DEFAULT 0.00,
  `currency` varchar(10) DEFAULT 'USD',
  `duration_days` int(11) NOT NULL DEFAULT 30,
  `swipe_limit` int(11) DEFAULT NULL,
  `features_json` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`features_json`)),
  `is_active` tinyint(1) DEFAULT 1,
  `is_default` tinyint(1) DEFAULT 0,
  `sort_order` int(11) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_hh_subscription_packages_active` (`is_active`,`plan_type`),
  KEY `idx_hh_subscription_packages_default` (`is_default`)
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_subscription_packages`
--

LOCK TABLES `hh_subscription_packages` WRITE;
/*!40000 ALTER TABLE `hh_subscription_packages` DISABLE KEYS */;
INSERT INTO `hh_subscription_packages` VALUES (1,'Free Plan','FREE','7 free likes included',0.00,'USD',365,7,'[\"7_free_swipes\",\"basic_matching\"]',1,1,1,'2026-12-25 15:19:14','2026-12-25 15:19:14'),(2,'Basic Plan','BASIC','Unlimited swipes for 30 days',9.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\"]',1,0,2,'2026-12-25 15:19:14','2026-12-25 15:19:14'),(3,'Premium Plan','PREMIUM','Unlimited swipes with premium features',19.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\",\"advanced_filters\",\"read_receipts\"]',1,0,3,'2026-12-25 15:19:14','2026-12-25 15:19:14'),(4,'Free Plan','FREE','7 free likes included',0.00,'USD',365,7,'[\"7_free_swipes\",\"basic_matching\"]',1,1,1,'2026-12-25 15:51:09','2026-12-25 15:51:09'),(5,'Basic Plan','BASIC','Unlimited swipes for 30 days',9.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\"]',1,0,2,'2026-12-25 15:51:09','2026-12-25 15:51:09'),(6,'Premium Plan','PREMIUM','Unlimited swipes with premium features',19.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\",\"advanced_filters\",\"read_receipts\"]',1,0,3,'2026-12-25 15:51:09','2026-12-25 15:51:09'),(7,'Free Plan','FREE','7 free likes included',0.00,'USD',365,7,'[\"7_free_swipes\",\"basic_matching\"]',1,1,1,'2026-12-26 12:18:47','2026-12-26 12:18:47'),(8,'Basic Plan','BASIC','Unlimited swipes for 30 days',9.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\"]',1,0,2,'2026-12-26 12:18:47','2026-12-26 12:18:47'),(9,'Premium Plan','PREMIUM','Unlimited swipes with premium features',19.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\",\"advanced_filters\",\"read_receipts\"]',1,0,3,'2026-12-26 12:18:47','2026-12-26 12:18:47'),(10,'Free Plan','FREE','7 free likes included',0.00,'USD',365,7,'[\"7_free_swipes\",\"basic_matching\"]',1,1,1,'2026-12-26 12:21:47','2026-12-26 12:21:47'),(11,'Basic Plan','BASIC','Unlimited swipes for 30 days',9.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\"]',1,0,2,'2026-12-26 12:21:47','2026-12-26 12:21:47'),(12,'Premium Plan','PREMIUM','Unlimited swipes with premium features',19.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\",\"advanced_filters\",\"read_receipts\"]',1,0,3,'2026-12-26 12:21:47','2026-12-26 12:21:47');
/*!40000 ALTER TABLE `hh_subscription_packages` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_swipe_limit_config`
--

DROP TABLE IF EXISTS `hh_swipe_limit_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_swipe_limit_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `config_key` varchar(100) NOT NULL,
  `config_value` int(11) NOT NULL DEFAULT 7,
  `description` varchar(500) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `config_key` (`config_key`),
  KEY `idx_hh_swipe_limit_config_key` (`config_key`,`is_active`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_swipe_limit_config`
--

LOCK TABLES `hh_swipe_limit_config` WRITE;
/*!40000 ALTER TABLE `hh_swipe_limit_config` DISABLE KEYS */;
INSERT INTO `hh_swipe_limit_config` VALUES (1,'free_swipe_limit',7,'Number of free swipes before subscription page pops up',1,'2026-12-25 15:19:14','2026-12-25 15:19:14');
/*!40000 ALTER TABLE `hh_swipe_limit_config` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_tiktok_discovery_targets`
--

DROP TABLE IF EXISTS `hh_tiktok_discovery_targets`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_tiktok_discovery_targets` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `target_type` enum('USERNAME','HASHTAG','KEYWORD','URL','MANUAL') NOT NULL,
  `target_value` varchar(2000) NOT NULL,
  `provider` enum('RESEARCH_API','MANUAL','OTHER') NOT NULL DEFAULT 'MANUAL',
  `region_code` varchar(10) DEFAULT NULL,
  `date_from` date DEFAULT NULL,
  `date_to` date DEFAULT NULL,
  `status` enum('PENDING','PROCESSING','COMPLETED','FAILED') NOT NULL DEFAULT 'PENDING',
  `videos_found` int(11) NOT NULL DEFAULT 0,
  `videos_downloaded` int(11) NOT NULL DEFAULT 0,
  `last_cursor` varchar(500) DEFAULT NULL,
  `next_cursor` varchar(500) DEFAULT NULL,
  `has_more` tinyint(1) NOT NULL DEFAULT 0,
  `error_message` text DEFAULT NULL,
  `researched_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tiktok_discovery_target` (`target_type`,`target_value`,`provider`) USING HASH,
  KEY `idx_tiktok_discovery_status` (`status`),
  KEY `idx_tiktok_discovery_type` (`target_type`,`status`),
  KEY `idx_tiktok_discovery_provider` (`provider`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_tiktok_discovery_targets`
--

LOCK TABLES `hh_tiktok_discovery_targets` WRITE;
/*!40000 ALTER TABLE `hh_tiktok_discovery_targets` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_tiktok_discovery_targets` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_tiktok_download_jobs`
--

DROP TABLE IF EXISTS `hh_tiktok_download_jobs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_tiktok_download_jobs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `job_type` enum('VIDEO','PROFILE','CAROUSEL','THUMBNAIL','METADATA') NOT NULL,
  `backend` enum('YT_DLP','TT_DLP','RAPIDOK') NOT NULL DEFAULT 'YT_DLP',
  `target_url` varchar(2000) NOT NULL,
  `target_username` varchar(255) DEFAULT NULL,
  `target_post_id` varchar(100) DEFAULT NULL,
  `status` enum('PENDING','PROCESSING','COMPLETED','FAILED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `priority` int(11) NOT NULL DEFAULT 10,
  `attempt_count` int(11) NOT NULL DEFAULT 0,
  `max_attempts` int(11) NOT NULL DEFAULT 3,
  `error_message` text DEFAULT NULL,
  `result_json` text DEFAULT NULL,
  `progress_percent` int(11) NOT NULL DEFAULT 0,
  `progress_message` varchar(1000) DEFAULT NULL,
  `total_files` int(11) NOT NULL DEFAULT 0,
  `completed_files` int(11) NOT NULL DEFAULT 0,
  `total_bytes` bigint(20) DEFAULT NULL,
  `scheduled_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `started_at` timestamp NULL DEFAULT NULL,
  `completed_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_tiktok_job_status` (`status`,`scheduled_at`),
  KEY `idx_tiktok_job_type` (`job_type`,`status`),
  KEY `idx_tiktok_job_username` (`target_username`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_tiktok_download_jobs`
--

LOCK TABLES `hh_tiktok_download_jobs` WRITE;
/*!40000 ALTER TABLE `hh_tiktok_download_jobs` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_tiktok_download_jobs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_tiktok_download_quota`
--

DROP TABLE IF EXISTS `hh_tiktok_download_quota`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_tiktok_download_quota` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `quota_date` date NOT NULL,
  `requests_count` int(11) NOT NULL DEFAULT 0,
  `downloads_count` int(11) NOT NULL DEFAULT 0,
  `bytes_downloaded` bigint(20) NOT NULL DEFAULT 0,
  `errors_count` int(11) NOT NULL DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `quota_date` (`quota_date`),
  KEY `idx_tiktok_quota_date` (`quota_date`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_tiktok_download_quota`
--

LOCK TABLES `hh_tiktok_download_quota` WRITE;
/*!40000 ALTER TABLE `hh_tiktok_download_quota` DISABLE KEYS */;
INSERT INTO `hh_tiktok_download_quota` VALUES (1,'2026-12-25',0,0,0,0,'2026-12-25 15:19:14','2026-12-25 15:19:14'),(3,'2026-12-26',0,0,0,0,'2026-12-26 12:18:47','2026-12-26 12:18:47');
/*!40000 ALTER TABLE `hh_tiktok_download_quota` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_tiktok_media_files`
--

DROP TABLE IF EXISTS `hh_tiktok_media_files`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_tiktok_media_files` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `download_job_id` bigint(20) NOT NULL,
  `post_id` varchar(100) DEFAULT NULL,
  `media_type` enum('VIDEO','IMAGE','CAROUSEL_ITEM','THUMBNAIL','AUDIO') NOT NULL,
  `original_url` varchar(2000) DEFAULT NULL,
  `cdn_url` varchar(2000) DEFAULT NULL,
  `storage_path` varchar(2000) NOT NULL,
  `storage_url` varchar(2000) DEFAULT NULL,
  `file_size_bytes` bigint(20) DEFAULT NULL,
  `mime_type` varchar(100) DEFAULT NULL,
  `duration_seconds` int(11) DEFAULT NULL,
  `width` int(11) DEFAULT NULL,
  `height` int(11) DEFAULT NULL,
  `description` text DEFAULT NULL,
  `uploader` varchar(255) DEFAULT NULL,
  `uploader_id` varchar(100) DEFAULT NULL,
  `upload_date` date DEFAULT NULL,
  `view_count` bigint(20) DEFAULT NULL,
  `like_count` bigint(20) DEFAULT NULL,
  `comment_count` bigint(20) DEFAULT NULL,
  `is_duplicate` tinyint(1) NOT NULL DEFAULT 0,
  `duplicate_of_file_id` bigint(20) DEFAULT NULL,
  `authorization_verified` tinyint(1) NOT NULL DEFAULT 0,
  `downloaded_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_tiktok_media_job` (`download_job_id`),
  KEY `idx_tiktok_media_post` (`post_id`),
  KEY `idx_tiktok_media_type` (`media_type`),
  KEY `idx_tiktok_media_upload_date` (`upload_date`),
  KEY `idx_tiktok_media_duplicate` (`is_duplicate`),
  KEY `fk_tiktok_media_duplicate` (`duplicate_of_file_id`),
  CONSTRAINT `fk_tiktok_media_duplicate` FOREIGN KEY (`duplicate_of_file_id`) REFERENCES `hh_tiktok_media_files` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_tiktok_media_job` FOREIGN KEY (`download_job_id`) REFERENCES `hh_tiktok_download_jobs` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_tiktok_media_files`
--

LOCK TABLES `hh_tiktok_media_files` WRITE;
/*!40000 ALTER TABLE `hh_tiktok_media_files` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_tiktok_media_files` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `hh_tiktok_video_processing_jobs`
--

DROP TABLE IF EXISTS `hh_tiktok_video_processing_jobs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `hh_tiktok_video_processing_jobs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `media_file_id` bigint(20) NOT NULL,
  `download_job_id` bigint(20) DEFAULT NULL,
  `property_id` bigint(20) DEFAULT NULL,
  `status` enum('PENDING','PROCESSING','COMPLETED','FAILED','CANCELLED') NOT NULL DEFAULT 'PENDING',
  `step` varchar(50) DEFAULT 'QUEUED',
  `progress_percent` int(11) NOT NULL DEFAULT 0,
  `progress_message` varchar(1000) DEFAULT NULL,
  `frames_extracted` int(11) NOT NULL DEFAULT 0,
  `audio_extracted` tinyint(1) NOT NULL DEFAULT 0,
  `transcription` text DEFAULT NULL,
  `vision_analysis` text DEFAULT NULL,
  `property_details` text DEFAULT NULL,
  `error_message` text DEFAULT NULL,
  `attempt_count` int(11) NOT NULL DEFAULT 0,
  `max_attempts` int(11) NOT NULL DEFAULT 3,
  `scheduled_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `started_at` timestamp NULL DEFAULT NULL,
  `completed_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_tiktok_video_job_status` (`status`,`scheduled_at`),
  KEY `idx_tiktok_video_job_media` (`media_file_id`),
  CONSTRAINT `fk_tiktok_video_job_media` FOREIGN KEY (`media_file_id`) REFERENCES `hh_tiktok_media_files` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `hh_tiktok_video_processing_jobs`
--

LOCK TABLES `hh_tiktok_video_processing_jobs` WRITE;
/*!40000 ALTER TABLE `hh_tiktok_video_processing_jobs` DISABLE KEYS */;
/*!40000 ALTER TABLE `hh_tiktok_video_processing_jobs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `housing_advertiser_business_contacts`
--

DROP TABLE IF EXISTS `housing_advertiser_business_contacts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `housing_advertiser_business_contacts` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `advertiser_id` bigint(20) NOT NULL,
  `contact_type` varchar(40) DEFAULT NULL,
  `contact_value` varchar(300) DEFAULT NULL,
  `source_url` varchar(500) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_housing_contact_advertiser` (`advertiser_id`),
  CONSTRAINT `fk_housing_contact_advertiser` FOREIGN KEY (`advertiser_id`) REFERENCES `housing_advertisers` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `housing_advertiser_business_contacts`
--

LOCK TABLES `housing_advertiser_business_contacts` WRITE;
/*!40000 ALTER TABLE `housing_advertiser_business_contacts` DISABLE KEYS */;
/*!40000 ALTER TABLE `housing_advertiser_business_contacts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `housing_advertisers`
--

DROP TABLE IF EXISTS `housing_advertisers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `housing_advertisers` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `public_username` varchar(150) DEFAULT NULL,
  `display_name` varchar(200) DEFAULT NULL,
  `business_name` varchar(200) DEFAULT NULL,
  `advertiser_type` varchar(30) DEFAULT 'UNKNOWN',
  `source_platform` varchar(50) DEFAULT NULL,
  `source_url` varchar(500) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_housing_advertiser_username` (`public_username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `housing_advertisers`
--

LOCK TABLES `housing_advertisers` WRITE;
/*!40000 ALTER TABLE `housing_advertisers` DISABLE KEYS */;
/*!40000 ALTER TABLE `housing_advertisers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `housing_discovery_jobs`
--

DROP TABLE IF EXISTS `housing_discovery_jobs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `housing_discovery_jobs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(150) DEFAULT NULL,
  `status` varchar(20) DEFAULT 'PENDING',
  `search_window_days` int(11) DEFAULT 30,
  `max_results_per_source` int(11) DEFAULT 50,
  `max_queries` int(11) DEFAULT 100,
  `processed` int(11) DEFAULT 0,
  `created_count` int(11) DEFAULT 0,
  `failed_count` int(11) DEFAULT 0,
  `message` varchar(1000) DEFAULT NULL,
  `started_at` datetime DEFAULT NULL,
  `finished_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_housing_job_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `housing_discovery_jobs`
--

LOCK TABLES `housing_discovery_jobs` WRITE;
/*!40000 ALTER TABLE `housing_discovery_jobs` DISABLE KEYS */;
/*!40000 ALTER TABLE `housing_discovery_jobs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `housing_export_reports`
--

DROP TABLE IF EXISTS `housing_export_reports`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `housing_export_reports` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `report_type` varchar(60) DEFAULT NULL,
  `file_path` varchar(500) DEFAULT NULL,
  `row_count` int(11) DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `housing_export_reports`
--

LOCK TABLES `housing_export_reports` WRITE;
/*!40000 ALTER TABLE `housing_export_reports` DISABLE KEYS */;
/*!40000 ALTER TABLE `housing_export_reports` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `housing_property_leads`
--

DROP TABLE IF EXISTS `housing_property_leads`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `housing_property_leads` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_title` varchar(300) DEFAULT NULL,
  `property_description` text DEFAULT NULL,
  `neighbourhood` varchar(150) DEFAULT NULL,
  `city` varchar(30) DEFAULT NULL,
  `lga` varchar(120) DEFAULT NULL,
  `property_type` varchar(80) DEFAULT NULL,
  `bedrooms` int(11) DEFAULT NULL,
  `bathrooms` int(11) DEFAULT NULL,
  `asking_rent` decimal(14,2) DEFAULT NULL,
  `payment_frequency` varchar(40) DEFAULT NULL,
  `agency_fee` decimal(14,2) DEFAULT NULL,
  `caution_fee` decimal(14,2) DEFAULT NULL,
  `other_charges` varchar(300) DEFAULT NULL,
  `advertisement_url` varchar(500) NOT NULL,
  `publication_date` date DEFAULT NULL,
  `discovery_date` date DEFAULT NULL,
  `source_platform` varchar(50) DEFAULT NULL,
  `advertiser_id` bigint(20) DEFAULT NULL,
  `ai_category` varchar(30) DEFAULT NULL,
  `ai_confidence` int(11) DEFAULT NULL,
  `ai_reason` text DEFAULT NULL,
  `duplicate_status` varchar(20) DEFAULT 'UNIQUE',
  `verification_status` varchar(20) DEFAULT 'PENDING',
  `date_verified` tinyint(1) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_housing_lead_url` (`advertisement_url`),
  KEY `idx_housing_lead_neighbourhood` (`neighbourhood`),
  KEY `idx_housing_lead_lga` (`lga`),
  KEY `idx_housing_lead_category` (`ai_category`),
  KEY `idx_housing_lead_verification` (`verification_status`),
  KEY `idx_housing_lead_discovery` (`discovery_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `housing_property_leads`
--

LOCK TABLES `housing_property_leads` WRITE;
/*!40000 ALTER TABLE `housing_property_leads` DISABLE KEYS */;
/*!40000 ALTER TABLE `housing_property_leads` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `housing_source_records`
--

DROP TABLE IF EXISTS `housing_source_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `housing_source_records` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `lead_id` bigint(20) NOT NULL,
  `field_name` varchar(80) DEFAULT NULL,
  `source_url` varchar(500) DEFAULT NULL,
  `raw_value` varchar(1000) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_housing_source_lead` (`lead_id`),
  CONSTRAINT `fk_housing_source_lead` FOREIGN KEY (`lead_id`) REFERENCES `housing_property_leads` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `housing_source_records`
--

LOCK TABLES `housing_source_records` WRITE;
/*!40000 ALTER TABLE `housing_source_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `housing_source_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `housing_verifications`
--

DROP TABLE IF EXISTS `housing_verifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `housing_verifications` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `lead_id` bigint(20) NOT NULL,
  `status` varchar(20) DEFAULT NULL,
  `note` text DEFAULT NULL,
  `reviewed_by` bigint(20) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_housing_verification_lead` (`lead_id`),
  CONSTRAINT `fk_housing_verification_lead` FOREIGN KEY (`lead_id`) REFERENCES `housing_property_leads` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `housing_verifications`
--

LOCK TABLES `housing_verifications` WRITE;
/*!40000 ALTER TABLE `housing_verifications` DISABLE KEYS */;
/*!40000 ALTER TABLE `housing_verifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `landlord_preference_education_level`
--

DROP TABLE IF EXISTS `landlord_preference_education_level`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `landlord_preference_education_level` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `preference_id` bigint(20) NOT NULL,
  `education_level` varchar(50) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_preference_education` (`preference_id`,`education_level`),
  KEY `idx_lpel_preference` (`preference_id`),
  KEY `idx_lpel_education` (`education_level`),
  CONSTRAINT `fk_lpel_preference` FOREIGN KEY (`preference_id`) REFERENCES `landlord_preferences` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `landlord_preference_education_level`
--

LOCK TABLES `landlord_preference_education_level` WRITE;
/*!40000 ALTER TABLE `landlord_preference_education_level` DISABLE KEYS */;
/*!40000 ALTER TABLE `landlord_preference_education_level` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `landlord_preference_employment_type`
--

DROP TABLE IF EXISTS `landlord_preference_employment_type`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `landlord_preference_employment_type` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `preference_id` bigint(20) NOT NULL,
  `employment_type` varchar(50) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_preference_employment` (`preference_id`,`employment_type`),
  KEY `idx_lpet_preference` (`preference_id`),
  KEY `idx_lpet_employment` (`employment_type`),
  CONSTRAINT `fk_lpet_preference` FOREIGN KEY (`preference_id`) REFERENCES `landlord_preferences` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `landlord_preference_employment_type`
--

LOCK TABLES `landlord_preference_employment_type` WRITE;
/*!40000 ALTER TABLE `landlord_preference_employment_type` DISABLE KEYS */;
/*!40000 ALTER TABLE `landlord_preference_employment_type` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `landlord_preference_marital_status`
--

DROP TABLE IF EXISTS `landlord_preference_marital_status`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `landlord_preference_marital_status` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `preference_id` bigint(20) NOT NULL,
  `status` varchar(50) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_preference_status` (`preference_id`,`status`),
  KEY `idx_lpms_preference` (`preference_id`),
  KEY `idx_lpms_status` (`status`),
  CONSTRAINT `fk_lpms_preference` FOREIGN KEY (`preference_id`) REFERENCES `landlord_preferences` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `landlord_preference_marital_status`
--

LOCK TABLES `landlord_preference_marital_status` WRITE;
/*!40000 ALTER TABLE `landlord_preference_marital_status` DISABLE KEYS */;
/*!40000 ALTER TABLE `landlord_preference_marital_status` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `landlord_preferences`
--

DROP TABLE IF EXISTS `landlord_preferences`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `landlord_preferences` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `landlord_id` bigint(20) NOT NULL,
  `property_id` bigint(20) DEFAULT NULL,
  `preferred_marital_status` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL CHECK (json_valid(`preferred_marital_status`)),
  `preferred_employment_type` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL CHECK (json_valid(`preferred_employment_type`)),
  `preferred_education_level` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL CHECK (json_valid(`preferred_education_level`)),
  `min_income` varchar(50) DEFAULT NULL,
  `rent_min` int(11) DEFAULT NULL,
  `rent_max` int(11) DEFAULT NULL,
  `age_min` int(11) DEFAULT 18,
  `age_max` int(11) DEFAULT 99,
  `require_verified` tinyint(1) DEFAULT 0,
  `require_social_profiles` tinyint(1) DEFAULT 0,
  `prefer_no_pets` tinyint(1) DEFAULT 0,
  `prefer_no_smoking` tinyint(1) DEFAULT 0,
  `match_weight_age` int(11) DEFAULT 20,
  `match_weight_income` int(11) DEFAULT 25,
  `match_weight_employment` int(11) DEFAULT 15,
  `match_weight_education` int(11) DEFAULT 15,
  `match_weight_verified` int(11) DEFAULT 25,
  `min_match_score` int(11) DEFAULT 50,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_landlord_preferences_landlord` (`landlord_id`),
  KEY `idx_landlord_preferences_property` (`property_id`),
  CONSTRAINT `fk_preference_landlord` FOREIGN KEY (`landlord_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_preference_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `landlord_preferences`
--

LOCK TABLES `landlord_preferences` WRITE;
/*!40000 ALTER TABLE `landlord_preferences` DISABLE KEYS */;
/*!40000 ALTER TABLE `landlord_preferences` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8 */ ;
/*!50003 SET character_set_results = utf8 */ ;
/*!50003 SET collation_connection  = utf8_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`universal`@`localhost`*/ /*!50003 TRIGGER update_landlord_preferences_timestamp
BEFORE UPDATE ON landlord_preferences
FOR EACH ROW
BEGIN
    SET NEW.updated_at = CURRENT_TIMESTAMP;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `landlord_profiles`
--

DROP TABLE IF EXISTS `landlord_profiles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `landlord_profiles` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `company_name` varchar(255) DEFAULT NULL,
  `business_license` varchar(100) DEFAULT NULL,
  `business_license_url` varchar(500) DEFAULT NULL,
  `kyc_document_url` varchar(500) DEFAULT NULL,
  `is_verified` tinyint(1) DEFAULT 0,
  `verification_date` timestamp NULL DEFAULT NULL,
  `kyc_status` varchar(50) DEFAULT 'PENDING',
  `profile_image_url` varchar(500) DEFAULT NULL,
  `bio` text DEFAULT NULL,
  `total_properties` int(11) DEFAULT 0,
  `total_matches` int(11) DEFAULT 0,
  `is_deleted` tinyint(1) DEFAULT 0,
  `deleted_at` timestamp NULL DEFAULT NULL,
  `deleted_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  KEY `fk_landlord_profiles_deleted_by` (`deleted_by`),
  KEY `idx_landlord_profiles_user` (`user_id`),
  KEY `idx_landlord_profiles_verified` (`is_verified`),
  KEY `idx_landlord_profiles_kyc` (`kyc_status`),
  KEY `idx_landlord_profiles_deleted` (`is_deleted`),
  CONSTRAINT `fk_landlord_profile_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_landlord_profiles_deleted_by` FOREIGN KEY (`deleted_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `landlord_profiles`
--

LOCK TABLES `landlord_profiles` WRITE;
/*!40000 ALTER TABLE `landlord_profiles` DISABLE KEYS */;
/*!40000 ALTER TABLE `landlord_profiles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `llm_configuration_audits`
--

DROP TABLE IF EXISTS `llm_configuration_audits`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `llm_configuration_audits` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `action` varchar(60) DEFAULT NULL,
  `detail` varchar(1000) DEFAULT NULL,
  `actor` bigint(20) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_llm_audit_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `llm_configuration_audits`
--

LOCK TABLES `llm_configuration_audits` WRITE;
/*!40000 ALTER TABLE `llm_configuration_audits` DISABLE KEYS */;
/*!40000 ALTER TABLE `llm_configuration_audits` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `llm_provider_configurations`
--

DROP TABLE IF EXISTS `llm_provider_configurations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `llm_provider_configurations` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(150) NOT NULL,
  `provider_type` varchar(30) NOT NULL,
  `api_key_encrypted` varchar(1000) DEFAULT NULL,
  `api_base_url` varchar(500) DEFAULT NULL,
  `model_identifier` varchar(200) DEFAULT NULL,
  `max_tokens` int(11) DEFAULT 1024,
  `temperature` double DEFAULT 0.7,
  `timeout_ms` int(11) DEFAULT 30000,
  `status` varchar(20) DEFAULT 'ACTIVE',
  `is_default` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_llm_provider_type` (`provider_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `llm_provider_configurations`
--

LOCK TABLES `llm_provider_configurations` WRITE;
/*!40000 ALTER TABLE `llm_provider_configurations` DISABLE KEYS */;
/*!40000 ALTER TABLE `llm_provider_configurations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `llm_usage_logs`
--

DROP TABLE IF EXISTS `llm_usage_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `llm_usage_logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `agent_id` bigint(20) DEFAULT NULL,
  `provider_id` bigint(20) DEFAULT NULL,
  `model` varchar(200) DEFAULT NULL,
  `prompt_tokens` int(11) DEFAULT NULL,
  `completion_tokens` int(11) DEFAULT NULL,
  `latency_ms` bigint(20) DEFAULT NULL,
  `success` tinyint(1) DEFAULT NULL,
  `fallback` tinyint(1) DEFAULT 0,
  `error` varchar(1000) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_llm_usage_provider` (`provider_id`),
  KEY `idx_llm_usage_agent` (`agent_id`),
  KEY `idx_llm_usage_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `llm_usage_logs`
--

LOCK TABLES `llm_usage_logs` WRITE;
/*!40000 ALTER TABLE `llm_usage_logs` DISABLE KEYS */;
/*!40000 ALTER TABLE `llm_usage_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `locations`
--

DROP TABLE IF EXISTS `locations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `locations` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `city` varchar(255) NOT NULL,
  `state` varchar(255) NOT NULL,
  `country` varchar(255) NOT NULL DEFAULT 'Nigeria',
  `parent_id` bigint(20) DEFAULT NULL,
  `latitude` double DEFAULT NULL,
  `longitude` double DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_location_parent` (`parent_id`),
  KEY `idx_location_city` (`city`),
  KEY `idx_location_state` (`state`),
  KEY `idx_location_active` (`is_active`),
  KEY `idx_locations_active_state_city` (`is_active`,`state`,`city`),
  KEY `idx_locations_hierarchy` (`parent_id`,`is_active`),
  CONSTRAINT `fk_location_parent` FOREIGN KEY (`parent_id`) REFERENCES `locations` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=33 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `locations`
--

LOCK TABLES `locations` WRITE;
/*!40000 ALTER TABLE `locations` DISABLE KEYS */;
INSERT INTO `locations` VALUES (1,'Lagos','Lagos','Lagos','Nigeria',NULL,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(2,'Abuja','Abuja','FCT','Nigeria',NULL,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(3,'Ibadan','Ibadan','Oyo','Nigeria',NULL,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(4,'Port Harcourt','Port Harcourt','Rivers','Nigeria',NULL,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(5,'Benin City','Benin City','Edo','Nigeria',NULL,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(6,'Lekki','Lekki','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(7,'Ikoyi','Ikoyi','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(8,'Victoria Island','Victoria Island','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(9,'Yaba','Yaba','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(10,'Ikeja','Ikeja','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(11,'Surulere','Surulere','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(12,'Apapa','Apapa','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(13,'Ojuelegba','Ojuelegba','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(14,'Mushin','Mushin','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(15,'Oshodi','Oshodi','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(16,'Lekki Phase 1','Lekki','Lagos','Nigeria',6,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(17,'Lekki Phase 2','Lekki','Lagos','Nigeria',6,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(18,'Lekki Peninsula','Lekki','Lagos','Nigeria',6,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(19,'Gwagwalada','Gwagwalada','FCT','Nigeria',2,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(20,'Kuje','Kuje','FCT','Nigeria',2,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(21,'Bwari','Bwari','FCT','Nigeria',2,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(22,'Asokoro','Asokoro','FCT','Nigeria',2,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(23,'Maitama','Maitama','FCT','Nigeria',2,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(24,'Wuse 2','Wuse 2','FCT','Nigeria',2,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(25,'Bodija','Bodija','Oyo','Nigeria',3,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(26,'Iwo Road','Iwo Road','Oyo','Nigeria',3,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(27,'Dugbe','Dugbe','Oyo','Nigeria',3,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(28,'Ring Road','Ring Road','Oyo','Nigeria',3,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(29,'GRA','GRA','Rivers','Nigeria',4,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(30,'D-Line','D-Line','Rivers','Nigeria',4,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(31,'Oil Mill','Oil Mill','Rivers','Nigeria',4,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(32,'Trans Amadi','Trans Amadi','Rivers','Nigeria',4,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49');
/*!40000 ALTER TABLE `locations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `login_attempts`
--

DROP TABLE IF EXISTS `login_attempts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `login_attempts` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL,
  `email` varchar(255) NOT NULL,
  `ip_address` varchar(45) NOT NULL,
  `user_agent` text DEFAULT NULL,
  `success` tinyint(1) NOT NULL DEFAULT 0,
  `failure_reason` varchar(100) DEFAULT NULL,
  `attempted_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_login_attempts_user` (`user_id`),
  KEY `idx_login_attempts_email` (`email`),
  KEY `idx_login_attempts_ip` (`ip_address`),
  KEY `idx_login_attempts_time` (`attempted_at`),
  KEY `idx_login_attempts_success` (`success`,`attempted_at`),
  KEY `idx_login_attempts_brute_force` (`email`,`ip_address`,`success`,`attempted_at`),
  CONSTRAINT `fk_login_attempts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `login_attempts`
--

LOCK TABLES `login_attempts` WRITE;
/*!40000 ALTER TABLE `login_attempts` DISABLE KEYS */;
/*!40000 ALTER TABLE `login_attempts` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8 */ ;
/*!50003 SET character_set_results = utf8 */ ;
/*!50003 SET collation_connection  = utf8_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`universal`@`localhost`*/ /*!50003 TRIGGER trg_login_attempts_audit
AFTER INSERT ON login_attempts
FOR EACH ROW
BEGIN
    IF NEW.success = FALSE THEN
        INSERT INTO audit_logs (user_id, action, table_name, record_id, new_value, ip_address, created_at)
        VALUES (NEW.user_id, 'LOGIN_FAILED', 'login_attempts', NEW.id,
                JSON_OBJECT('email', NEW.email, 'ip_address', NEW.ip_address, 'failure_reason', NEW.failure_reason),
                NEW.ip_address, NOW());
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `messages`
--

DROP TABLE IF EXISTS `messages`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `messages` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `conversation_id` bigint(20) NOT NULL,
  `sender_id` bigint(20) NOT NULL,
  `content` text NOT NULL,
  `message_type` varchar(50) DEFAULT 'TEXT',
  `metadata` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`metadata`)),
  `attachment_url` varchar(500) DEFAULT NULL,
  `is_read` tinyint(1) DEFAULT 0,
  `read_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `message_date` date NOT NULL DEFAULT cast(`created_at` as date),
  PRIMARY KEY (`id`),
  KEY `idx_messages_conversation` (`conversation_id`),
  KEY `idx_messages_sender` (`sender_id`),
  KEY `idx_messages_created_at` (`created_at`),
  KEY `idx_messages_conversation_read` (`conversation_id`,`is_read`),
  KEY `idx_messages_conversation_time` (`conversation_id`,`created_at`),
  KEY `idx_messages_sender_read` (`sender_id`,`is_read`,`created_at`),
  KEY `idx_messages_conversation_order` (`conversation_id`,`created_at`),
  KEY `idx_msg_unread` (`conversation_id`,`is_read`,`created_at`),
  KEY `idx_msg_unread_count` (`is_read`,`conversation_id`),
  KEY `idx_messages_read_status` (`conversation_id`,`is_read`,`read_at`),
  KEY `idx_messages_chat_pagination` (`conversation_id`,`created_at`,`id`,`sender_id`,`content`(100)),
  CONSTRAINT `fk_message_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `conversations` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_message_sender` FOREIGN KEY (`sender_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `messages`
--

LOCK TABLES `messages` WRITE;
/*!40000 ALTER TABLE `messages` DISABLE KEYS */;
/*!40000 ALTER TABLE `messages` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8 */ ;
/*!50003 SET character_set_results = utf8 */ ;
/*!50003 SET collation_connection  = utf8_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`universal`@`localhost`*/ /*!50003 TRIGGER IF NOT EXISTS trg_update_conversation_last_message
AFTER INSERT ON messages
FOR EACH ROW
BEGIN
    UPDATE conversations
    SET last_message_at = NEW.created_at,
        updated_at = CURRENT_TIMESTAMP
    WHERE id = NEW.conversation_id;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `notification_logs`
--

DROP TABLE IF EXISTS `notification_logs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `notification_logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `type` varchar(50) NOT NULL,
  `status` varchar(50) NOT NULL,
  `payload` text DEFAULT NULL,
  `whatsapp_message_id` varchar(100) DEFAULT NULL,
  `error_message` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_type` (`type`),
  KEY `idx_status` (`status`),
  KEY `idx_created_at` (`created_at`),
  KEY `idx_notification_logs_user` (`user_id`,`created_at`),
  CONSTRAINT `fk_notification_logs_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notification_logs`
--

LOCK TABLES `notification_logs` WRITE;
/*!40000 ALTER TABLE `notification_logs` DISABLE KEYS */;
/*!40000 ALTER TABLE `notification_logs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notification_preferences`
--

DROP TABLE IF EXISTS `notification_preferences`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `notification_preferences` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `whatsapp_enabled` tinyint(1) DEFAULT 1,
  `whatsapp_match_notifications` tinyint(1) DEFAULT 1,
  `whatsapp_message_notifications` tinyint(1) DEFAULT 1,
  `whatsapp_application_notifications` tinyint(1) DEFAULT 1,
  `whatsapp_marketing` tinyint(1) DEFAULT 0,
  `email_enabled` tinyint(1) DEFAULT 1,
  `email_match_notifications` tinyint(1) DEFAULT 1,
  `email_message_notifications` tinyint(1) DEFAULT 0,
  `email_weekly_digest` tinyint(1) DEFAULT 1,
  `push_enabled` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  KEY `idx_notification_prefs_user` (`user_id`),
  CONSTRAINT `fk_notification_pref_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notification_preferences`
--

LOCK TABLES `notification_preferences` WRITE;
/*!40000 ALTER TABLE `notification_preferences` DISABLE KEYS */;
/*!40000 ALTER TABLE `notification_preferences` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notification_templates`
--

DROP TABLE IF EXISTS `notification_templates`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `notification_templates` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `template_key` varchar(100) NOT NULL,
  `template_name` varchar(200) NOT NULL,
  `language` varchar(10) NOT NULL DEFAULT 'en',
  `channel` varchar(50) NOT NULL DEFAULT 'WHATSAPP',
  `subject` varchar(255) DEFAULT NULL,
  `body` text NOT NULL,
  `variables` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`variables`)),
  `is_active` tinyint(1) DEFAULT 1,
  `version` int(11) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_template_version` (`template_key`,`language`,`version`),
  KEY `idx_notification_templates_key` (`template_key`),
  KEY `idx_notification_templates_active` (`is_active`,`channel`),
  KEY `idx_notification_templates_language` (`language`),
  KEY `idx_notification_template_lookup` (`template_key`,`language`,`is_active`)
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notification_templates`
--

LOCK TABLES `notification_templates` WRITE;
/*!40000 ALTER TABLE `notification_templates` DISABLE KEYS */;
INSERT INTO `notification_templates` VALUES (1,'MATCH_CREATED','Match Created Notification','en','WHATSAPP',NULL,'ðŸŽ‰ Great news! You have a new match for {{property_title}}. Open HouseHunt to start chatting!','[\"property_title\"]',1,1,'2026-10-30 11:42:44','2026-10-30 11:42:44'),(2,'NEW_MESSAGE','New Message Notification','en','WHATSAPP',NULL,'ðŸ’¬ You have a new message from {{sender_name}} about {{property_title}}.','[\"sender_name\", \"property_title\"]',1,1,'2026-10-30 11:42:44','2026-10-30 11:42:44'),(3,'APPLICATION_RECEIVED','Application Received','en','WHATSAPP',NULL,'ðŸ“ New application received for {{property_title}} from {{tenant_name}}.','[\"property_title\", \"tenant_name\"]',1,1,'2026-10-30 11:42:44','2026-10-30 11:42:44'),(4,'MATCH_EXPIRING','Match Expiring Warning','en','WHATSAPP',NULL,'â° Your match for {{property_title}} expires in {{days_left}} days. Take action now!','[\"property_title\", \"days_left\"]',1,1,'2026-10-30 11:42:44','2026-10-30 11:42:44');
/*!40000 ALTER TABLE `notification_templates` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `properties`
--

DROP TABLE IF EXISTS `properties`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `properties` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `landlord_id` bigint(20) NOT NULL,
  `title` varchar(200) NOT NULL,
  `description` text DEFAULT NULL,
  `property_type` varchar(50) NOT NULL,
  `address_line1` varchar(255) NOT NULL,
  `address_line2` varchar(255) DEFAULT NULL,
  `city` varchar(100) NOT NULL,
  `state` varchar(100) NOT NULL,
  `zip_code` varchar(20) NOT NULL,
  `latitude` decimal(10,8) DEFAULT NULL,
  `longitude` decimal(11,8) DEFAULT NULL,
  `bedrooms` int(11) NOT NULL DEFAULT 0,
  `bathrooms` decimal(3,1) NOT NULL DEFAULT 1.0,
  `square_feet` int(11) DEFAULT NULL,
  `rent_amount` decimal(10,2) NOT NULL,
  `deposit_amount` decimal(10,2) DEFAULT 0.00,
  `amenities` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`amenities`)),
  `has_parking` tinyint(1) DEFAULT 0,
  `has_ac` tinyint(1) DEFAULT 0,
  `has_furnished` tinyint(1) DEFAULT 0,
  `pet_friendly` tinyint(1) DEFAULT 0,
  `images` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`images`)),
  `virtual_tour_url` varchar(500) DEFAULT NULL,
  `is_available` tinyint(1) DEFAULT 1,
  `max_matches` int(11) DEFAULT 10,
  `current_matches` int(11) DEFAULT 0,
  `total_applications` int(11) DEFAULT 0,
  `pending_applications` int(11) DEFAULT 0,
  `available_from` date DEFAULT NULL,
  `listing_status` varchar(50) NOT NULL DEFAULT 'ACTIVE',
  `application_deadline` date DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT 0,
  `deleted_at` timestamp NULL DEFAULT NULL,
  `deleted_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `neighbourhood` varchar(150) DEFAULT NULL,
  `videos` longtext DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `fk_properties_deleted_by` (`deleted_by`),
  KEY `idx_properties_landlord` (`landlord_id`),
  KEY `idx_properties_city` (`city`),
  KEY `idx_properties_state` (`state`),
  KEY `idx_properties_type` (`property_type`),
  KEY `idx_properties_status` (`listing_status`),
  KEY `idx_properties_available` (`is_available`),
  KEY `idx_properties_rent` (`rent_amount`),
  KEY `idx_properties_deleted` (`is_deleted`),
  KEY `idx_properties_landlord_status` (`landlord_id`,`is_available`,`listing_status`),
  KEY `idx_properties_search` (`is_available`,`listing_status`,`is_deleted`,`rent_amount`,`created_at`),
  CONSTRAINT `fk_properties_deleted_by` FOREIGN KEY (`deleted_by`) REFERENCES `users` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_property_landlord` FOREIGN KEY (`landlord_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `properties`
--

LOCK TABLES `properties` WRITE;
/*!40000 ALTER TABLE `properties` DISABLE KEYS */;
/*!40000 ALTER TABLE `properties` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8 */ ;
/*!50003 SET character_set_results = utf8 */ ;
/*!50003 SET collation_connection  = utf8_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`universal`@`localhost`*/ /*!50003 TRIGGER update_properties_timestamp
BEFORE UPDATE ON properties
FOR EACH ROW
BEGIN
    SET NEW.updated_at = CURRENT_TIMESTAMP;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `property_agents`
--

DROP TABLE IF EXISTS `property_agents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `property_agents` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `agent_id` bigint(20) NOT NULL,
  `assigned_by` bigint(20) DEFAULT NULL,
  `assigned_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `is_active` tinyint(1) DEFAULT 1,
  `unassigned_at` timestamp NULL DEFAULT NULL,
  `unassigned_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_property_agents_active` (`property_id`,`is_active`),
  KEY `fk_property_agent_assigned_by` (`assigned_by`),
  KEY `fk_property_agent_unassigned_by` (`unassigned_by`),
  KEY `idx_property_agents_property` (`property_id`),
  KEY `idx_property_agents_agent` (`agent_id`),
  KEY `idx_property_agents_active` (`is_active`),
  KEY `idx_property_agents_agent_active` (`agent_id`,`is_active`),
  CONSTRAINT `fk_property_agent_agent` FOREIGN KEY (`agent_id`) REFERENCES `agents` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_property_agent_assigned_by` FOREIGN KEY (`assigned_by`) REFERENCES `users` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_property_agent_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_property_agent_unassigned_by` FOREIGN KEY (`unassigned_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_agents`
--

LOCK TABLES `property_agents` WRITE;
/*!40000 ALTER TABLE `property_agents` DISABLE KEYS */;
/*!40000 ALTER TABLE `property_agents` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_alerts`
--

DROP TABLE IF EXISTS `property_alerts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `property_alerts` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint(20) NOT NULL,
  `property_id` bigint(20) NOT NULL,
  `alert_type` varchar(50) NOT NULL DEFAULT 'NEW_PROPERTY',
  `is_read` tinyint(1) NOT NULL DEFAULT 0,
  `is_sent` tinyint(1) NOT NULL DEFAULT 0,
  `sent_at` datetime DEFAULT NULL,
  `read_at` datetime DEFAULT NULL,
  `notified_via` varchar(100) DEFAULT 'IN_APP',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_alerts_tenant_unread` (`tenant_id`,`is_read`,`created_at`),
  KEY `idx_alerts_property` (`property_id`),
  KEY `idx_alerts_sent` (`is_sent`,`sent_at`),
  CONSTRAINT `fk_alert_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_alert_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_alerts`
--

LOCK TABLES `property_alerts` WRITE;
/*!40000 ALTER TABLE `property_alerts` DISABLE KEYS */;
/*!40000 ALTER TABLE `property_alerts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_amenities`
--

DROP TABLE IF EXISTS `property_amenities`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `property_amenities` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `amenity_key` varchar(100) NOT NULL,
  `amenity_value` varchar(255) DEFAULT NULL,
  `is_highlighted` tinyint(1) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_property_amenity` (`property_id`,`amenity_key`),
  KEY `idx_property_amenities_property` (`property_id`),
  KEY `idx_property_amenities_key` (`amenity_key`),
  KEY `idx_property_amenities_search` (`amenity_key`,`property_id`),
  CONSTRAINT `fk_amenity_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_amenities`
--

LOCK TABLES `property_amenities` WRITE;
/*!40000 ALTER TABLE `property_amenities` DISABLE KEYS */;
/*!40000 ALTER TABLE `property_amenities` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_applications`
--

DROP TABLE IF EXISTS `property_applications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `property_applications` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `tenant_id` bigint(20) NOT NULL,
  `status` varchar(50) NOT NULL DEFAULT 'APPLIED',
  `cover_letter` text DEFAULT NULL,
  `move_in_date` datetime DEFAULT NULL,
  `lease_duration_months` int(11) DEFAULT NULL,
  `matched_at` timestamp NULL DEFAULT NULL,
  `match_id` bigint(20) DEFAULT NULL,
  `tenant_profile_snapshot` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`tenant_profile_snapshot`)),
  `is_deleted` tinyint(1) DEFAULT 0,
  `deleted_at` timestamp NULL DEFAULT NULL,
  `deleted_by` bigint(20) DEFAULT NULL,
  `withdrawn_at` timestamp NULL DEFAULT NULL,
  `withdrawal_reason` varchar(255) DEFAULT NULL,
  `expires_at` timestamp NULL DEFAULT NULL,
  `applied_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_property_applications_unique` (`property_id`,`tenant_id`),
  KEY `idx_pa_property` (`property_id`),
  KEY `idx_pa_status` (`status`),
  KEY `idx_pa_property_status` (`property_id`,`status`),
  KEY `idx_pa_tenant` (`tenant_id`),
  KEY `idx_pa_applied_at` (`applied_at`),
  KEY `idx_property_applications_tenant_id` (`tenant_id`),
  KEY `idx_property_applications_property_status` (`property_id`,`status`),
  KEY `idx_property_applications_tenant` (`tenant_id`,`status`,`applied_at`),
  KEY `idx_property_applications_property` (`property_id`,`status`,`applied_at`),
  KEY `idx_applications_status_landlord` (`property_id`,`status`,`is_deleted`,`applied_at`),
  KEY `idx_applications_landlord_status` (`property_id`,`status`,`is_deleted`),
  KEY `idx_applications_match` (`match_id`),
  KEY `idx_property_applications_status_created` (`status`,`applied_at`),
  KEY `idx_property_applications_property_tenant` (`property_id`,`tenant_id`,`status`),
  KEY `idx_pa_soft_delete` (`property_id`,`is_deleted`,`applied_at`),
  CONSTRAINT `fk_application_match` FOREIGN KEY (`match_id`) REFERENCES `swipe_matches` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_application_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_application_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_applications`
--

LOCK TABLES `property_applications` WRITE;
/*!40000 ALTER TABLE `property_applications` DISABLE KEYS */;
/*!40000 ALTER TABLE `property_applications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_images`
--

DROP TABLE IF EXISTS `property_images`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `property_images` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `image_url` varchar(500) NOT NULL,
  `display_order` int(11) DEFAULT 0,
  `is_primary` tinyint(1) DEFAULT 0,
  `is_deleted` tinyint(1) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_property_images_property` (`property_id`),
  KEY `idx_property_images_primary` (`property_id`,`is_primary`),
  KEY `idx_property_images_order` (`property_id`,`display_order`),
  CONSTRAINT `fk_property_image_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE,
  CONSTRAINT `chk_display_order` CHECK (`display_order` >= 0 and `display_order` <= 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_images`
--

LOCK TABLES `property_images` WRITE;
/*!40000 ALTER TABLE `property_images` DISABLE KEYS */;
/*!40000 ALTER TABLE `property_images` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_likes`
--

DROP TABLE IF EXISTS `property_likes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `property_likes` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `tenant_id` bigint(20) NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'LIKED',
  `eligible` tinyint(1) DEFAULT NULL,
  `evaluation_note` varchar(1000) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_property_likes_property_tenant` (`property_id`,`tenant_id`),
  KEY `idx_property_likes_tenant` (`tenant_id`),
  KEY `idx_property_likes_property` (`property_id`),
  CONSTRAINT `fk_property_likes_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`),
  CONSTRAINT `fk_property_likes_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_likes`
--

LOCK TABLES `property_likes` WRITE;
/*!40000 ALTER TABLE `property_likes` DISABLE KEYS */;
/*!40000 ALTER TABLE `property_likes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_locations`
--

DROP TABLE IF EXISTS `property_locations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `property_locations` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `location_id` bigint(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_property_location` (`property_id`,`location_id`),
  KEY `idx_property_location_property` (`property_id`),
  KEY `idx_property_location_location` (`location_id`),
  CONSTRAINT `fk_property_location_location` FOREIGN KEY (`location_id`) REFERENCES `locations` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_property_location_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_locations`
--

LOCK TABLES `property_locations` WRITE;
/*!40000 ALTER TABLE `property_locations` DISABLE KEYS */;
/*!40000 ALTER TABLE `property_locations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_match_notifications`
--

DROP TABLE IF EXISTS `property_match_notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `property_match_notifications` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `match_id` bigint(20) DEFAULT NULL,
  `property_id` bigint(20) DEFAULT NULL,
  `type` varchar(40) DEFAULT NULL,
  `message` text DEFAULT NULL,
  `is_read` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_pmn_user_read` (`user_id`,`is_read`),
  KEY `idx_pmn_match` (`match_id`),
  CONSTRAINT `fk_pmn_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_match_notifications`
--

LOCK TABLES `property_match_notifications` WRITE;
/*!40000 ALTER TABLE `property_match_notifications` DISABLE KEYS */;
/*!40000 ALTER TABLE `property_match_notifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_matches`
--

DROP TABLE IF EXISTS `property_matches`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `property_matches` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `landlord_id` bigint(20) NOT NULL,
  `tenant_id` bigint(20) NOT NULL,
  `status` varchar(30) NOT NULL DEFAULT 'MATCHED',
  `score` int(11) DEFAULT NULL,
  `evaluation_json` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`evaluation_json`)),
  `matched_at` datetime DEFAULT NULL,
  `responded_at` datetime DEFAULT NULL,
  `declined_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_property_matches_property_tenant` (`property_id`,`tenant_id`),
  KEY `idx_property_matches_tenant` (`tenant_id`),
  KEY `idx_property_matches_landlord` (`landlord_id`),
  CONSTRAINT `fk_property_matches_landlord` FOREIGN KEY (`landlord_id`) REFERENCES `users` (`id`),
  CONSTRAINT `fk_property_matches_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`),
  CONSTRAINT `fk_property_matches_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_matches`
--

LOCK TABLES `property_matches` WRITE;
/*!40000 ALTER TABLE `property_matches` DISABLE KEYS */;
/*!40000 ALTER TABLE `property_matches` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_matching_criteria`
--

DROP TABLE IF EXISTS `property_matching_criteria`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `property_matching_criteria` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `age_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `age_mandatory` tinyint(1) NOT NULL DEFAULT 0,
  `age_min` int(11) DEFAULT NULL,
  `age_max` int(11) DEFAULT NULL,
  `occupation_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `occupation_mandatory` tinyint(1) NOT NULL DEFAULT 0,
  `occupation_value` varchar(500) DEFAULT NULL,
  `income_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `income_mandatory` tinyint(1) NOT NULL DEFAULT 0,
  `min_monthly_income` decimal(14,2) DEFAULT NULL,
  `employment_verification_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `employment_verification_mandatory` tinyint(1) NOT NULL DEFAULT 0,
  `occupants_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `occupants_mandatory` tinyint(1) NOT NULL DEFAULT 0,
  `max_occupants` int(11) DEFAULT NULL,
  `move_in_date_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `move_in_date_mandatory` tinyint(1) NOT NULL DEFAULT 0,
  `available_from` date DEFAULT NULL,
  `lease_duration_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `lease_duration_mandatory` tinyint(1) NOT NULL DEFAULT 0,
  `min_lease_months` int(11) DEFAULT NULL,
  `rental_references_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `rental_references_mandatory` tinyint(1) NOT NULL DEFAULT 0,
  `min_rental_references` int(11) DEFAULT 0,
  `guarantor_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `guarantor_mandatory` tinyint(1) NOT NULL DEFAULT 0,
  `pets_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `pets_mandatory` tinyint(1) NOT NULL DEFAULT 0,
  `pets_allowed` tinyint(1) NOT NULL DEFAULT 0,
  `smoking_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `smoking_mandatory` tinyint(1) NOT NULL DEFAULT 0,
  `smoking_allowed` tinyint(1) NOT NULL DEFAULT 0,
  `other_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `other_mandatory` tinyint(1) NOT NULL DEFAULT 0,
  `other_value` varchar(1000) DEFAULT NULL,
  `gender_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `gender_value` varchar(100) DEFAULT NULL,
  `ethnicity_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `ethnicity_value` varchar(100) DEFAULT NULL,
  `religion_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `religion_value` varchar(100) DEFAULT NULL,
  `marital_status_enabled` tinyint(1) NOT NULL DEFAULT 0,
  `marital_status_value` varchar(100) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pmc_property` (`property_id`),
  CONSTRAINT `fk_pmc_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_matching_criteria`
--

LOCK TABLES `property_matching_criteria` WRITE;
/*!40000 ALTER TABLE `property_matching_criteria` DISABLE KEYS */;
/*!40000 ALTER TABLE `property_matching_criteria` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `property_reviews`
--

DROP TABLE IF EXISTS `property_reviews`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `property_reviews` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `tenant_id` bigint(20) NOT NULL,
  `match_id` bigint(20) DEFAULT NULL,
  `rating` int(11) NOT NULL CHECK (`rating` >= 1 and `rating` <= 5),
  `review_title` varchar(200) DEFAULT NULL,
  `review_text` text DEFAULT NULL,
  `landlord_response` text DEFAULT NULL,
  `landlord_responded_at` timestamp NULL DEFAULT NULL,
  `is_anonymous` tinyint(1) DEFAULT 0,
  `is_verified` tinyint(1) DEFAULT 0,
  `is_deleted` tinyint(1) DEFAULT 0,
  `deleted_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_property_tenant_review` (`property_id`,`tenant_id`),
  KEY `idx_property_reviews_property` (`property_id`,`rating`),
  KEY `idx_property_reviews_tenant` (`tenant_id`),
  KEY `idx_property_reviews_rating` (`rating`),
  KEY `idx_property_reviews_created` (`created_at`),
  KEY `idx_property_reviews_listing` (`property_id`,`is_deleted`,`rating`,`created_at`),
  KEY `fk_review_match` (`match_id`),
  CONSTRAINT `fk_review_match` FOREIGN KEY (`match_id`) REFERENCES `swipe_matches` (`id`) ON DELETE SET NULL,
  CONSTRAINT `fk_review_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_review_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `property_reviews`
--

LOCK TABLES `property_reviews` WRITE;
/*!40000 ALTER TABLE `property_reviews` DISABLE KEYS */;
/*!40000 ALTER TABLE `property_reviews` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `query_performance_log`
--

DROP TABLE IF EXISTS `query_performance_log`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `query_performance_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `query_name` varchar(200) NOT NULL,
  `query_hash` varchar(64) DEFAULT NULL,
  `execution_time_ms` int(11) NOT NULL,
  `rows_affected` int(11) DEFAULT NULL,
  `query_params` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`query_params`)),
  `user_id` bigint(20) DEFAULT NULL,
  `session_id` varchar(100) DEFAULT NULL,
  `executed_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_query_perf_name` (`query_name`,`executed_at`),
  KEY `idx_query_perf_slow` (`execution_time_ms`,`executed_at`),
  KEY `idx_query_perf_time` (`executed_at`),
  KEY `idx_query_perf_user` (`user_id`,`executed_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `query_performance_log`
--

LOCK TABLES `query_performance_log` WRITE;
/*!40000 ALTER TABLE `query_performance_log` DISABLE KEYS */;
/*!40000 ALTER TABLE `query_performance_log` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `retainer_payments`
--

DROP TABLE IF EXISTS `retainer_payments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `retainer_payments` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `agent_id` bigint(20) NOT NULL,
  `month` varchar(7) NOT NULL,
  `amount` decimal(12,2) NOT NULL,
  `currency` varchar(3) NOT NULL DEFAULT 'NGN',
  `status` varchar(20) NOT NULL DEFAULT 'PAID',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_retainer_payments_agent_month` (`agent_id`,`month`),
  KEY `idx_retainer_payments_agent` (`agent_id`),
  KEY `idx_retainer_payments_month` (`month`),
  CONSTRAINT `fk_retainer_payments_agent` FOREIGN KEY (`agent_id`) REFERENCES `agents` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `retainer_payments`
--

LOCK TABLES `retainer_payments` WRITE;
/*!40000 ALTER TABLE `retainer_payments` DISABLE KEYS */;
/*!40000 ALTER TABLE `retainer_payments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `saved_searches`
--

DROP TABLE IF EXISTS `saved_searches`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `saved_searches` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint(20) NOT NULL,
  `search_name` varchar(200) DEFAULT NULL,
  `search_criteria` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin NOT NULL CHECK (json_valid(`search_criteria`)),
  `is_active` tinyint(1) DEFAULT 1,
  `notify_new_matches` tinyint(1) DEFAULT 0,
  `last_notified_at` timestamp NULL DEFAULT NULL,
  `last_alert_sent_at` datetime DEFAULT NULL,
  `result_count` int(11) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_saved_searches_tenant` (`tenant_id`),
  KEY `idx_saved_searches_active` (`is_active`,`notify_new_matches`),
  KEY `idx_saved_searches_notify` (`is_active`,`notify_new_matches`,`last_notified_at`),
  CONSTRAINT `fk_saved_search_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `saved_searches`
--

LOCK TABLES `saved_searches` WRITE;
/*!40000 ALTER TABLE `saved_searches` DISABLE KEYS */;
/*!40000 ALTER TABLE `saved_searches` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `social_account_connections`
--

DROP TABLE IF EXISTS `social_account_connections`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `social_account_connections` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `provider` varchar(20) NOT NULL,
  `display_name` varchar(200) DEFAULT NULL,
  `external_account_id` varchar(200) DEFAULT NULL,
  `access_token_encrypted` varchar(1000) DEFAULT NULL,
  `refresh_token_encrypted` varchar(1000) DEFAULT NULL,
  `token_expires_at` datetime DEFAULT NULL,
  `scopes` varchar(1000) DEFAULT NULL,
  `status` varchar(20) DEFAULT 'CONNECTED',
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_social_account_provider_external` (`provider`,`external_account_id`),
  KEY `idx_social_account_provider` (`provider`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `social_account_connections`
--

LOCK TABLES `social_account_connections` WRITE;
/*!40000 ALTER TABLE `social_account_connections` DISABLE KEYS */;
/*!40000 ALTER TABLE `social_account_connections` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `social_ingestion_jobs`
--

DROP TABLE IF EXISTS `social_ingestion_jobs`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `social_ingestion_jobs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `source_url` varchar(1000) NOT NULL,
  `platform` varchar(20) DEFAULT NULL,
  `status` varchar(30) DEFAULT 'PENDING',
  `method` varchar(20) DEFAULT NULL,
  `attempts` int(11) DEFAULT 0,
  `max_attempts` int(11) DEFAULT 3,
  `records_found` int(11) DEFAULT 0,
  `records_saved` int(11) DEFAULT 0,
  `duplicates` int(11) DEFAULT 0,
  `message` varchar(2000) DEFAULT NULL,
  `external_job_id` varchar(120) DEFAULT NULL,
  `request_json` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`request_json`)),
  `result_json` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`result_json`)),
  `started_at` datetime DEFAULT NULL,
  `finished_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_social_job_url` (`source_url`) USING HASH,
  KEY `idx_social_job_status` (`status`),
  KEY `idx_social_job_platform` (`platform`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `social_ingestion_jobs`
--

LOCK TABLES `social_ingestion_jobs` WRITE;
/*!40000 ALTER TABLE `social_ingestion_jobs` DISABLE KEYS */;
/*!40000 ALTER TABLE `social_ingestion_jobs` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `social_profiles`
--

DROP TABLE IF EXISTS `social_profiles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `social_profiles` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `platform` varchar(50) NOT NULL,
  `profile_url` varchar(500) NOT NULL,
  `is_verified` tinyint(1) DEFAULT 0,
  `verified_at` timestamp NULL DEFAULT NULL,
  `linked_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_social_profile_user_platform` (`user_id`,`platform`),
  KEY `idx_social_profiles_user` (`user_id`),
  KEY `idx_social_profiles_platform` (`platform`),
  CONSTRAINT `fk_social_profile_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `social_profiles`
--

LOCK TABLES `social_profiles` WRITE;
/*!40000 ALTER TABLE `social_profiles` DISABLE KEYS */;
/*!40000 ALTER TABLE `social_profiles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `subscription_plans`
--

DROP TABLE IF EXISTS `subscription_plans`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `subscription_plans` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `plan_code` varchar(50) NOT NULL,
  `plan_name` varchar(100) NOT NULL,
  `description` text DEFAULT NULL,
  `price` decimal(10,2) NOT NULL,
  `currency` varchar(10) DEFAULT 'USD',
  `duration_days` int(11) NOT NULL,
  `max_swipes` int(11) DEFAULT -1,
  `features` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`features`)),
  `is_active` tinyint(1) DEFAULT 1,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `plan_code` (`plan_code`),
  KEY `idx_plans_code` (`plan_code`),
  KEY `idx_plans_active` (`is_active`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `subscription_plans`
--

LOCK TABLES `subscription_plans` WRITE;
/*!40000 ALTER TABLE `subscription_plans` DISABLE KEYS */;
INSERT INTO `subscription_plans` VALUES (1,'FREE','Free Plan','Basic access with limited swipes',0.00,'USD',30,7,'{\"swipes\": 7, \"features\": [\"basic_matching\"]}',1,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(2,'BASIC','Basic Plan','Unlimited swipes for 30 days',9.99,'USD',30,-1,'{\"swipes\": -1, \"features\": [\"unlimited_swipes\", \"priority_visibility\"]}',1,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(3,'PREMIUM','Premium Plan','Unlimited swipes with premium features',19.99,'USD',30,-1,'{\"swipes\": -1, \"features\": [\"unlimited_swipes\", \"priority_visibility\", \"advanced_filters\", \"read_receipts\"]}',1,'2026-10-30 11:42:46','2026-10-30 11:42:46');
/*!40000 ALTER TABLE `subscription_plans` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `subscriptions`
--

DROP TABLE IF EXISTS `subscriptions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `subscriptions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `plan_type` varchar(50) NOT NULL DEFAULT 'FREE',
  `status` varchar(50) NOT NULL DEFAULT 'ACTIVE',
  `start_date` timestamp NOT NULL DEFAULT current_timestamp(),
  `end_date` timestamp NULL DEFAULT NULL,
  `payment_reference` varchar(255) DEFAULT NULL,
  `amount_paid` decimal(10,2) DEFAULT 0.00,
  `currency` varchar(10) DEFAULT 'USD',
  `auto_renew` tinyint(1) DEFAULT 0,
  `cancelled_at` timestamp NULL DEFAULT NULL,
  `cancellation_reason` varchar(500) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_subscriptions_user` (`user_id`),
  KEY `idx_subscriptions_status` (`status`),
  KEY `idx_subscriptions_plan` (`plan_type`),
  KEY `idx_subscriptions_end_date` (`end_date`),
  KEY `idx_subscriptions_user_status` (`user_id`,`status`),
  KEY `idx_subscriptions_active_check` (`user_id`,`status`,`end_date`),
  CONSTRAINT `fk_subscription_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `subscriptions`
--

LOCK TABLES `subscriptions` WRITE;
/*!40000 ALTER TABLE `subscriptions` DISABLE KEYS */;
/*!40000 ALTER TABLE `subscriptions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `swipe_actions`
--

DROP TABLE IF EXISTS `swipe_actions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `swipe_actions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `landlord_id` bigint(20) NOT NULL,
  `tenant_id` bigint(20) NOT NULL,
  `swipe_direction` varchar(50) NOT NULL,
  `swipe_reason` text DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `created_date` date NOT NULL DEFAULT cast(`created_at` as date),
  `swipe_batch_id` varchar(36) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT 0,
  `deleted_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_swipe_actions_batch` (`property_id`,`landlord_id`,`tenant_id`,`swipe_direction`,`swipe_batch_id`),
  KEY `idx_swipe_actions_landlord` (`landlord_id`),
  KEY `idx_swipe_actions_tenant` (`tenant_id`),
  KEY `idx_swipe_actions_property` (`property_id`),
  KEY `idx_swipe_actions_landlord_property` (`landlord_id`,`property_id`),
  KEY `idx_swipe_actions_direction` (`swipe_direction`),
  KEY `idx_swipe_actions_created_at` (`created_at`),
  KEY `idx_swipe_actions_active` (`property_id`,`landlord_id`,`tenant_id`,`is_deleted`),
  KEY `idx_swipe_actions_deleted` (`is_deleted`),
  KEY `idx_swipe_actions_landlord_created` (`landlord_id`,`created_at`),
  KEY `idx_swipe_actions_tenant_created` (`tenant_id`,`created_at`),
  KEY `idx_swipe_actions_property_landlord` (`property_id`,`landlord_id`),
  KEY `idx_swipe_actions_re_swipe_check` (`property_id`,`landlord_id`,`tenant_id`,`swipe_direction`,`created_at`),
  KEY `idx_swipe_actions_re_swipe_check_2` (`property_id`,`landlord_id`,`tenant_id`,`is_deleted`),
  CONSTRAINT `fk_swipe_landlord` FOREIGN KEY (`landlord_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_swipe_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_swipe_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `swipe_actions`
--

LOCK TABLES `swipe_actions` WRITE;
/*!40000 ALTER TABLE `swipe_actions` DISABLE KEYS */;
/*!40000 ALTER TABLE `swipe_actions` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8 */ ;
/*!50003 SET character_set_results = utf8 */ ;
/*!50003 SET collation_connection  = utf8_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`universal`@`localhost`*/ /*!50003 TRIGGER trg_swipe_actions_audit
AFTER UPDATE ON swipe_actions
FOR EACH ROW
BEGIN
    IF OLD.is_deleted = FALSE AND NEW.is_deleted = TRUE THEN
        INSERT INTO audit_logs (user_id, action, table_name, record_id, old_value, new_value, created_at)
        VALUES (NEW.landlord_id, 'SOFT_DELETE', 'swipe_actions', NEW.id, 
                JSON_OBJECT('is_deleted', OLD.is_deleted),
                JSON_OBJECT('is_deleted', NEW.is_deleted, 'deleted_at', NEW.deleted_at),
                NOW());
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `swipe_matches`
--

DROP TABLE IF EXISTS `swipe_matches`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `swipe_matches` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `landlord_id` bigint(20) NOT NULL,
  `tenant_id` bigint(20) NOT NULL,
  `match_status` varchar(50) NOT NULL DEFAULT 'ACTIVE',
  `expires_at` timestamp NULL DEFAULT NULL,
  `expired_at` timestamp NULL DEFAULT NULL,
  `conversation_id` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `version` bigint(20) DEFAULT NULL,
  `matched_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `unmatched_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_swipe_matches_property` (`property_id`),
  KEY `idx_swipe_matches_landlord` (`landlord_id`),
  KEY `idx_swipe_matches_tenant` (`tenant_id`),
  KEY `idx_swipe_matches_status` (`match_status`),
  KEY `idx_swipe_matches_landlord_tenant` (`landlord_id`,`tenant_id`),
  KEY `idx_swipe_matches_property_landlord_tenant` (`property_id`,`landlord_id`,`tenant_id`),
  KEY `idx_swipe_matches_lookup` (`property_id`,`landlord_id`,`tenant_id`,`match_status`),
  KEY `idx_swipe_matches_expires` (`expires_at`,`match_status`),
  KEY `idx_swipe_matches_active` (`match_status`,`created_at`),
  KEY `idx_swipe_matches_expiration` (`match_status`,`expires_at`),
  KEY `idx_swipe_matches_user_lookup` (`landlord_id`,`tenant_id`,`match_status`,`created_at`),
  KEY `idx_swipe_matches_property_lookup` (`property_id`,`match_status`,`created_at`),
  KEY `idx_swipe_matches_conversation` (`conversation_id`),
  CONSTRAINT `fk_match_landlord` FOREIGN KEY (`landlord_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_match_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_match_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_swipe_matches_conversation` FOREIGN KEY (`conversation_id`) REFERENCES `conversations` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `swipe_matches`
--

LOCK TABLES `swipe_matches` WRITE;
/*!40000 ALTER TABLE `swipe_matches` DISABLE KEYS */;
/*!40000 ALTER TABLE `swipe_matches` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8 */ ;
/*!50003 SET character_set_results = utf8 */ ;
/*!50003 SET collation_connection  = utf8_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`universal`@`localhost`*/ /*!50003 TRIGGER trg_swipe_matches_audit
AFTER UPDATE ON swipe_matches
FOR EACH ROW
BEGIN
    IF OLD.match_status != NEW.match_status THEN
        INSERT INTO audit_logs (user_id, action, table_name, record_id, old_value, new_value, created_at)
        VALUES (NEW.landlord_id, 'STATUS_CHANGE', 'swipe_matches', NEW.id,
                JSON_OBJECT('match_status', OLD.match_status),
                JSON_OBJECT('match_status', NEW.match_status, 'expired_at', NEW.expired_at),
                NOW());
    END IF;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `swipe_queue_cache`
--

DROP TABLE IF EXISTS `swipe_queue_cache`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `swipe_queue_cache` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint(20) NOT NULL,
  `tenant_first_name` varchar(100) DEFAULT NULL,
  `tenant_last_name` varchar(100) DEFAULT NULL,
  `tenant_phone` varchar(20) DEFAULT NULL,
  `tenant_date_of_birth` date DEFAULT NULL,
  `tenant_gender` varchar(50) DEFAULT NULL,
  `tenant_marital_status` varchar(50) DEFAULT NULL,
  `tenant_employment_type` varchar(50) DEFAULT NULL,
  `tenant_employer_name` varchar(255) DEFAULT NULL,
  `tenant_income_range` varchar(50) DEFAULT NULL,
  `tenant_education_level` varchar(50) DEFAULT NULL,
  `tenant_is_verified` tinyint(1) DEFAULT NULL,
  `tenant_profile_image_url` varchar(500) DEFAULT NULL,
  `tenant_bio` text DEFAULT NULL,
  `social_profile_count` int(11) DEFAULT 0,
  `preferred_location_ids` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`preferred_location_ids`)),
  `has_applied` tinyint(1) DEFAULT 0,
  `last_refreshed_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `idx_swipe_queue_tenant` (`tenant_id`),
  KEY `idx_swipe_queue_verified` (`tenant_is_verified`),
  KEY `idx_swipe_queue_refreshed` (`last_refreshed_at`),
  KEY `idx_swipe_queue_filter` (`tenant_is_verified`,`tenant_marital_status`,`tenant_employment_type`,`tenant_income_range`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `swipe_queue_cache`
--

LOCK TABLES `swipe_queue_cache` WRITE;
/*!40000 ALTER TABLE `swipe_queue_cache` DISABLE KEYS */;
/*!40000 ALTER TABLE `swipe_queue_cache` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `swipe_tracking`
--

DROP TABLE IF EXISTS `swipe_tracking`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `swipe_tracking` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `total_swipes` int(11) DEFAULT 0,
  `positive_swipes` int(11) DEFAULT 0,
  `negative_swipes` int(11) DEFAULT 0,
  `last_swipe_at` timestamp NULL DEFAULT NULL,
  `last_reset_at` timestamp NULL DEFAULT NULL,
  `free_swipes_used` int(11) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_swipe_tracking_user` (`user_id`),
  KEY `idx_swipe_tracking_user` (`user_id`),
  KEY `idx_swipe_tracking_positive` (`positive_swipes`),
  KEY `idx_swipe_tracking_limit` (`user_id`,`free_swipes_used`),
  CONSTRAINT `fk_swipe_tracking_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `swipe_tracking`
--

LOCK TABLES `swipe_tracking` WRITE;
/*!40000 ALTER TABLE `swipe_tracking` DISABLE KEYS */;
/*!40000 ALTER TABLE `swipe_tracking` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `system_config`
--

DROP TABLE IF EXISTS `system_config`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `system_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `config_key` varchar(100) NOT NULL,
  `config_value` text NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `updated_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `config_key` (`config_key`),
  KEY `idx_system_config_key` (`config_key`),
  KEY `idx_system_config_active` (`is_active`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `system_config`
--

LOCK TABLES `system_config` WRITE;
/*!40000 ALTER TABLE `system_config` DISABLE KEYS */;
INSERT INTO `system_config` VALUES (1,'re_swipe_allowed_after_hours','24','Hours before a user can re-swipe on the same property/tenant combination',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(2,'query.timeout.ms','5000','Default query timeout in milliseconds',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(3,'query.timeout.critical.ms','10000','Critical path query timeout in milliseconds',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(4,'swipe.queue.batch.size','50','Number of tenants to load in swipe queue',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(5,'match.expiration.days','30','Days before match expires',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(6,'max.matches.per.property','10','Maximum active matches per property',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(7,'performance.slow_query_threshold_ms','1000','Threshold in ms to log slow queries',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(8,'performance.enable_query_logging','true','Enable/disable query performance logging',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(9,'performance.log_sample_rate','0.1','Sample rate for query logging (0.1 = 10%)',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46');
/*!40000 ALTER TABLE `system_config` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tenant_preferred_locations`
--

DROP TABLE IF EXISTS `tenant_preferred_locations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tenant_preferred_locations` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint(20) NOT NULL,
  `location_id` bigint(20) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_tenant_location` (`tenant_id`,`location_id`),
  KEY `idx_tenant_location_tenant` (`tenant_id`),
  KEY `idx_tenant_location_location` (`location_id`),
  CONSTRAINT `fk_tenant_location_location` FOREIGN KEY (`location_id`) REFERENCES `locations` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_tenant_location_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tenant_preferred_locations`
--

LOCK TABLES `tenant_preferred_locations` WRITE;
/*!40000 ALTER TABLE `tenant_preferred_locations` DISABLE KEYS */;
/*!40000 ALTER TABLE `tenant_preferred_locations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tenant_profile_summary`
--

DROP TABLE IF EXISTS `tenant_profile_summary`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tenant_profile_summary` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint(20) NOT NULL,
  `first_name` varchar(100) DEFAULT NULL,
  `last_name` varchar(100) DEFAULT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `gender` varchar(50) DEFAULT NULL,
  `marital_status` varchar(50) DEFAULT NULL,
  `employment_type` varchar(50) DEFAULT NULL,
  `employer_name` varchar(255) DEFAULT NULL,
  `income_range` varchar(50) DEFAULT NULL,
  `education_level` varchar(50) DEFAULT NULL,
  `is_verified` tinyint(1) DEFAULT NULL,
  `profile_image_url` varchar(500) DEFAULT NULL,
  `bio` text DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT 0,
  `last_refreshed_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `tenant_id` (`tenant_id`),
  KEY `idx_tps_tenant` (`tenant_id`),
  KEY `idx_tps_filter` (`marital_status`,`employment_type`,`education_level`,`income_range`,`is_verified`),
  KEY `idx_tps_verified` (`is_verified`),
  KEY `idx_tps_deleted` (`is_deleted`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tenant_profile_summary`
--

LOCK TABLES `tenant_profile_summary` WRITE;
/*!40000 ALTER TABLE `tenant_profile_summary` DISABLE KEYS */;
/*!40000 ALTER TABLE `tenant_profile_summary` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tenant_profiles`
--

DROP TABLE IF EXISTS `tenant_profiles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tenant_profiles` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `first_name` varchar(100) NOT NULL,
  `last_name` varchar(100) NOT NULL,
  `phone` varchar(20) DEFAULT NULL,
  `date_of_birth` date DEFAULT NULL,
  `gender` varchar(50) NOT NULL,
  `marital_status` varchar(50) NOT NULL DEFAULT 'SINGLE',
  `employment_type` varchar(50) NOT NULL,
  `employer_name` varchar(255) DEFAULT NULL,
  `job_title` varchar(255) DEFAULT NULL,
  `income_range` varchar(50) NOT NULL,
  `income_verified` tinyint(1) DEFAULT 0,
  `min_budget` int(11) DEFAULT NULL,
  `max_budget` int(11) DEFAULT NULL,
  `move_in_date` date DEFAULT NULL,
  `education_level` varchar(50) NOT NULL,
  `rental_history_years` int(11) DEFAULT 0,
  `previous_landlord_contact` varchar(500) DEFAULT NULL,
  `has_eviction_history` tinyint(1) DEFAULT 0,
  `is_verified` tinyint(1) DEFAULT 0,
  `verification_date` timestamp NULL DEFAULT NULL,
  `kyc_document_url` varchar(500) DEFAULT NULL,
  `kyc_status` varchar(50) DEFAULT 'PENDING',
  `profile_completeness_score` int(11) DEFAULT 0,
  `notify_on_new_property` tinyint(1) NOT NULL DEFAULT 1,
  `avg_response_time_hours` decimal(10,2) DEFAULT NULL,
  `total_responses` int(11) DEFAULT 0,
  `last_response_at` datetime DEFAULT NULL,
  `total_swipes` int(11) DEFAULT 0,
  `total_applications` int(11) DEFAULT 0,
  `total_matches` int(11) DEFAULT 0,
  `bio` text DEFAULT NULL,
  `profile_image_url` varchar(500) DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT 0,
  `deleted_at` timestamp NULL DEFAULT NULL,
  `deleted_by` bigint(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `monthly_income` decimal(14,2) DEFAULT NULL,
  `num_occupants` int(11) DEFAULT NULL,
  `employment_status` varchar(100) DEFAULT NULL,
  `preferred_move_in_date` date DEFAULT NULL,
  `has_guarantor` tinyint(1) NOT NULL DEFAULT 0,
  `has_pets` tinyint(1) NOT NULL DEFAULT 0,
  `smokes` tinyint(1) NOT NULL DEFAULT 0,
  `ethnicity` varchar(100) DEFAULT NULL,
  `religion` varchar(100) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  KEY `fk_tenant_profiles_deleted_by` (`deleted_by`),
  KEY `idx_tenant_profiles_user` (`user_id`),
  KEY `idx_tenant_profiles_gender` (`gender`),
  KEY `idx_tenant_profiles_marital_status` (`marital_status`),
  KEY `idx_tenant_profiles_employment_type` (`employment_type`),
  KEY `idx_tenant_profiles_income_range` (`income_range`),
  KEY `idx_tenant_profiles_education_level` (`education_level`),
  KEY `idx_tenant_profiles_verified` (`is_verified`),
  KEY `idx_tenant_profiles_kyc` (`kyc_status`),
  KEY `idx_tenant_profiles_deleted` (`is_deleted`),
  KEY `idx_tenant_profiles_age` (`date_of_birth`),
  KEY `idx_tenant_profiles_income` (`income_range`),
  KEY `idx_tenant_profiles_budget` (`min_budget`,`max_budget`),
  KEY `idx_tenant_profiles_move_in_date` (`move_in_date`),
  KEY `idx_tenant_profiles_avg_response_time` (`avg_response_time_hours`),
  KEY `idx_tenant_profiles_response_tracking` (`total_responses`,`last_response_at`),
  KEY `idx_tenant_filter_covering` (`marital_status`,`employment_type`,`education_level`,`income_range`,`is_verified`,`is_deleted`),
  KEY `idx_tenant_filter_with_birth` (`marital_status`,`employment_type`,`education_level`,`income_range`,`is_verified`,`is_deleted`,`date_of_birth`),
  KEY `idx_tenant_profiles_active_verified` (`is_verified`,`date_of_birth`),
  KEY `idx_tenant_profiles_id` (`id`),
  CONSTRAINT `fk_tenant_profile_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_tenant_profiles_deleted_by` FOREIGN KEY (`deleted_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tenant_profiles`
--

LOCK TABLES `tenant_profiles` WRITE;
/*!40000 ALTER TABLE `tenant_profiles` DISABLE KEYS */;
/*!40000 ALTER TABLE `tenant_profiles` ENABLE KEYS */;
UNLOCK TABLES;
/*!50003 SET @saved_cs_client      = @@character_set_client */ ;
/*!50003 SET @saved_cs_results     = @@character_set_results */ ;
/*!50003 SET @saved_col_connection = @@collation_connection */ ;
/*!50003 SET character_set_client  = utf8 */ ;
/*!50003 SET character_set_results = utf8 */ ;
/*!50003 SET collation_connection  = utf8_general_ci */ ;
/*!50003 SET @saved_sql_mode       = @@sql_mode */ ;
/*!50003 SET sql_mode              = 'NO_ZERO_IN_DATE,NO_ZERO_DATE,NO_ENGINE_SUBSTITUTION' */ ;
DELIMITER ;;
/*!50003 CREATE*/ /*!50017 DEFINER=`universal`@`localhost`*/ /*!50003 TRIGGER update_tenant_profiles_timestamp
BEFORE UPDATE ON tenant_profiles
FOR EACH ROW
BEGIN
    SET NEW.updated_at = CURRENT_TIMESTAMP;
END */;;
DELIMITER ;
/*!50003 SET sql_mode              = @saved_sql_mode */ ;
/*!50003 SET character_set_client  = @saved_cs_client */ ;
/*!50003 SET character_set_results = @saved_cs_results */ ;
/*!50003 SET collation_connection  = @saved_col_connection */ ;

--
-- Table structure for table `tenant_prospect_activities`
--

DROP TABLE IF EXISTS `tenant_prospect_activities`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tenant_prospect_activities` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `prospect_id` bigint(20) NOT NULL,
  `type` varchar(60) DEFAULT NULL,
  `note` text DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_prospect_activity_prospect` (`prospect_id`),
  CONSTRAINT `fk_prospect_activity` FOREIGN KEY (`prospect_id`) REFERENCES `tenant_prospects` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tenant_prospect_activities`
--

LOCK TABLES `tenant_prospect_activities` WRITE;
/*!40000 ALTER TABLE `tenant_prospect_activities` DISABLE KEYS */;
/*!40000 ALTER TABLE `tenant_prospect_activities` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tenant_prospect_exports`
--

DROP TABLE IF EXISTS `tenant_prospect_exports`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tenant_prospect_exports` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `report_type` varchar(60) DEFAULT NULL,
  `file_path` varchar(500) DEFAULT NULL,
  `row_count` int(11) DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tenant_prospect_exports`
--

LOCK TABLES `tenant_prospect_exports` WRITE;
/*!40000 ALTER TABLE `tenant_prospect_exports` DISABLE KEYS */;
/*!40000 ALTER TABLE `tenant_prospect_exports` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tenant_prospects`
--

DROP TABLE IF EXISTS `tenant_prospects`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tenant_prospects` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `public_username` varchar(150) DEFAULT NULL,
  `display_name` varchar(200) DEFAULT NULL,
  `source_platform` varchar(50) DEFAULT NULL,
  `source_video_url` varchar(500) DEFAULT NULL,
  `source_comment_id` varchar(120) DEFAULT NULL,
  `comment_text` text DEFAULT NULL,
  `discovery_date` date DEFAULT NULL,
  `city` varchar(30) DEFAULT NULL,
  `neighbourhood` varchar(150) DEFAULT NULL,
  `property_type` varchar(80) DEFAULT NULL,
  `bedrooms` int(11) DEFAULT NULL,
  `budget` decimal(14,2) DEFAULT NULL,
  `rental_timeframe` varchar(60) DEFAULT NULL,
  `urgency` varchar(40) DEFAULT NULL,
  `intent_category` varchar(20) DEFAULT NULL,
  `confidence` int(11) DEFAULT NULL,
  `reason` text DEFAULT NULL,
  `review_status` varchar(20) DEFAULT 'PENDING',
  `lead_score` int(11) DEFAULT NULL,
  `campaign_id` bigint(20) DEFAULT NULL,
  `outreach_permission` tinyint(1) NOT NULL DEFAULT 0,
  `data_retention_expiry` date DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_prospect_platform_comment` (`source_platform`,`source_comment_id`),
  KEY `idx_prospect_city` (`city`),
  KEY `idx_prospect_neighbourhood` (`neighbourhood`),
  KEY `idx_prospect_intent` (`intent_category`),
  KEY `idx_prospect_review` (`review_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tenant_prospects`
--

LOCK TABLES `tenant_prospects` WRITE;
/*!40000 ALTER TABLE `tenant_prospects` DISABLE KEYS */;
/*!40000 ALTER TABLE `tenant_prospects` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tenant_response_times`
--

DROP TABLE IF EXISTS `tenant_response_times`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tenant_response_times` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint(20) NOT NULL,
  `landlord_id` bigint(20) NOT NULL,
  `message_id` bigint(20) NOT NULL,
  `response_time_hours` decimal(10,2) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `landlord_id` (`landlord_id`),
  KEY `message_id` (`message_id`),
  KEY `idx_response_times_tenant` (`tenant_id`),
  KEY `idx_response_times_created` (`created_at`),
  CONSTRAINT `tenant_response_times_ibfk_1` FOREIGN KEY (`tenant_id`) REFERENCES `tenant_profiles` (`id`) ON DELETE CASCADE,
  CONSTRAINT `tenant_response_times_ibfk_2` FOREIGN KEY (`landlord_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `tenant_response_times_ibfk_3` FOREIGN KEY (`message_id`) REFERENCES `messages` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tenant_response_times`
--

LOCK TABLES `tenant_response_times` WRITE;
/*!40000 ALTER TABLE `tenant_response_times` DISABLE KEYS */;
/*!40000 ALTER TABLE `tenant_response_times` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tenant_verification_documents`
--

DROP TABLE IF EXISTS `tenant_verification_documents`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `tenant_verification_documents` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `tenant_id` bigint(20) NOT NULL,
  `document_type` varchar(50) NOT NULL,
  `document_url` varchar(500) NOT NULL,
  `verification_status` varchar(50) DEFAULT 'PENDING',
  `verified_by` bigint(20) DEFAULT NULL,
  `verified_at` timestamp NULL DEFAULT NULL,
  `rejection_reason` text DEFAULT NULL,
  `is_deleted` tinyint(1) DEFAULT 0,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_verification_tenant` (`tenant_id`),
  KEY `idx_verification_status` (`verification_status`),
  CONSTRAINT `fk_verification_tenant` FOREIGN KEY (`tenant_id`) REFERENCES `tenant_profiles` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tenant_verification_documents`
--

LOCK TABLES `tenant_verification_documents` WRITE;
/*!40000 ALTER TABLE `tenant_verification_documents` DISABLE KEYS */;
/*!40000 ALTER TABLE `tenant_verification_documents` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_notification_preferences`
--

DROP TABLE IF EXISTS `user_notification_preferences`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `user_notification_preferences` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `email_notifications` tinyint(1) DEFAULT 1,
  `push_notifications` tinyint(1) DEFAULT 1,
  `whatsapp_notifications` tinyint(1) DEFAULT 1,
  `new_match_notification` tinyint(1) DEFAULT 1,
  `new_message_notification` tinyint(1) DEFAULT 1,
  `application_status_notification` tinyint(1) DEFAULT 1,
  `marketing_notifications` tinyint(1) DEFAULT 0,
  `quiet_hours_start` time DEFAULT NULL,
  `quiet_hours_end` time DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `user_id` (`user_id`),
  KEY `idx_unp_user` (`user_id`),
  CONSTRAINT `fk_unp_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_notification_preferences`
--

LOCK TABLES `user_notification_preferences` WRITE;
/*!40000 ALTER TABLE `user_notification_preferences` DISABLE KEYS */;
/*!40000 ALTER TABLE `user_notification_preferences` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_sessions`
--

DROP TABLE IF EXISTS `user_sessions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `user_sessions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `session_token` varchar(255) NOT NULL,
  `device_info` text DEFAULT NULL,
  `ip_address` varchar(45) DEFAULT NULL,
  `user_agent` text DEFAULT NULL,
  `is_active` tinyint(1) DEFAULT 1,
  `last_activity` timestamp NOT NULL DEFAULT current_timestamp(),
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `expires_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_user_sessions_user` (`user_id`),
  KEY `idx_user_sessions_token` (`session_token`),
  KEY `idx_user_sessions_active` (`is_active`,`expires_at`),
  KEY `idx_sessions_cleanup` (`is_active`,`expires_at`),
  CONSTRAINT `fk_session_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_sessions`
--

LOCK TABLES `user_sessions` WRITE;
/*!40000 ALTER TABLE `user_sessions` DISABLE KEYS */;
/*!40000 ALTER TABLE `user_sessions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `users` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `email` varchar(255) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `role` varchar(50) NOT NULL DEFAULT 'TENANT',
  `auth_provider` varchar(255) NOT NULL DEFAULT 'LOCAL',
  `provider_id` varchar(255) DEFAULT NULL,
  `oauth_access_token` text DEFAULT NULL,
  `oauth_refresh_token` text DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `is_agent_active` tinyint(1) DEFAULT 0,
  `is_deleted` tinyint(1) DEFAULT 0,
  `deleted_at` timestamp NULL DEFAULT NULL,
  `deleted_by` bigint(20) DEFAULT NULL,
  `whatsapp_number` varchar(20) DEFAULT NULL,
  `whatsapp_opt_in` tinyint(1) DEFAULT 0,
  `whatsapp_opt_out` tinyint(1) NOT NULL DEFAULT 0,
  `whatsapp_consent_at` timestamp NULL DEFAULT NULL,
  `whatsapp_consent_version` varchar(20) DEFAULT NULL,
  `property_alerts_enabled` tinyint(1) NOT NULL DEFAULT 1,
  `token_version` int(11) DEFAULT 0,
  `last_active_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `email` (`email`),
  KEY `idx_users_email` (`email`),
  KEY `idx_users_role` (`role`),
  KEY `idx_users_active` (`is_active`),
  KEY `idx_users_deleted` (`is_deleted`),
  KEY `idx_users_whatsapp_opt_out` (`whatsapp_opt_out`),
  KEY `idx_users_whatsapp_number_opt_out` (`whatsapp_number`,`whatsapp_opt_out`),
  KEY `idx_users_last_active` (`last_active_at`),
  KEY `idx_users_online` (`is_active`,`last_active_at`),
  KEY `idx_users_agent_active` (`is_agent_active`),
  KEY `fk_users_deleted_by` (`deleted_by`),
  CONSTRAINT `fk_users_deleted_by` FOREIGN KEY (`deleted_by`) REFERENCES `users` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'admin@househunt.ng','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','ADMIN','LOCAL',NULL,NULL,NULL,1,0,0,NULL,NULL,NULL,0,0,NULL,NULL,1,0,NULL,'2026-10-30 11:42:49','2026-10-30 11:48:09'),(2,'landlord1@househunt.ng','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','LANDLORD','LOCAL',NULL,NULL,NULL,1,0,0,NULL,NULL,NULL,0,0,NULL,NULL,1,0,NULL,'2026-10-30 11:42:49','2026-10-30 11:48:09'),(3,'tenant1@househunt.ng','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','TENANT','LOCAL',NULL,NULL,NULL,1,0,0,NULL,NULL,NULL,0,0,NULL,NULL,1,0,NULL,'2026-10-30 11:42:49','2026-10-30 11:48:09');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary table structure for view `v_active_matches`
--

DROP TABLE IF EXISTS `v_active_matches`;
/*!50001 DROP VIEW IF EXISTS `v_active_matches`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_active_matches` AS SELECT
 1 AS `match_id`,
  1 AS `property_id`,
  1 AS `property_title`,
  1 AS `rent_amount`,
  1 AS `address_line1`,
  1 AS `city`,
  1 AS `landlord_id`,
  1 AS `landlord_name`,
  1 AS `tenant_id`,
  1 AS `tenant_name`,
  1 AS `tenant_phone`,
  1 AS `matched_at`,
  1 AS `expires_at`,
  1 AS `conversation_id` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_agent_capacity`
--

DROP TABLE IF EXISTS `v_agent_capacity`;
/*!50001 DROP VIEW IF EXISTS `v_agent_capacity`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_agent_capacity` AS SELECT
 1 AS `agent_id`,
  1 AS `max_appointments_per_day`,
  1 AS `today_count`,
  1 AS `today_pending`,
  1 AS `today_confirmed` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_agent_daily_schedule`
--

DROP TABLE IF EXISTS `v_agent_daily_schedule`;
/*!50001 DROP VIEW IF EXISTS `v_agent_daily_schedule`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_agent_daily_schedule` AS SELECT
 1 AS `agent_id`,
  1 AS `appointment_date`,
  1 AS `total_appointments`,
  1 AS `pending_count`,
  1 AS `confirmed_count`,
  1 AS `completed_count`,
  1 AS `cancelled_count`,
  1 AS `earliest_slot`,
  1 AS `latest_slot` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_appointment_conflicts`
--

DROP TABLE IF EXISTS `v_appointment_conflicts`;
/*!50001 DROP VIEW IF EXISTS `v_appointment_conflicts`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_appointment_conflicts` AS SELECT
 1 AS `appointment_id_1`,
  1 AS `appointment_id_2`,
  1 AS `agent_id`,
  1 AS `appointment_date`,
  1 AS `slot1_start`,
  1 AS `slot1_end`,
  1 AS `slot2_start`,
  1 AS `slot2_end` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_landlord_stats`
--

DROP TABLE IF EXISTS `v_landlord_stats`;
/*!50001 DROP VIEW IF EXISTS `v_landlord_stats`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_landlord_stats` AS SELECT
 1 AS `landlord_id`,
  1 AS `total_properties`,
  1 AS `available_properties`,
  1 AS `total_applications`,
  1 AS `pending_applications`,
  1 AS `total_matches`,
  1 AS `active_matches` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_login_attempts_stats`
--

DROP TABLE IF EXISTS `v_login_attempts_stats`;
/*!50001 DROP VIEW IF EXISTS `v_login_attempts_stats`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_login_attempts_stats` AS SELECT
 1 AS `attempt_date`,
  1 AS `total_attempts`,
  1 AS `successful_logins`,
  1 AS `failed_attempts`,
  1 AS `unique_ips`,
  1 AS `unique_emails` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_property_ratings`
--

DROP TABLE IF EXISTS `v_property_ratings`;
/*!50001 DROP VIEW IF EXISTS `v_property_ratings`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_property_ratings` AS SELECT
 1 AS `property_id`,
  1 AS `property_title`,
  1 AS `review_count`,
  1 AS `average_rating`,
  1 AS `last_review_at` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_tenant_appointment_counts`
--

DROP TABLE IF EXISTS `v_tenant_appointment_counts`;
/*!50001 DROP VIEW IF EXISTS `v_tenant_appointment_counts`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_tenant_appointment_counts` AS SELECT
 1 AS `tenant_id`,
  1 AS `today_count`,
  1 AS `pending_count`,
  1 AS `week_count` */;
SET character_set_client = @saved_cs_client;

--
-- Temporary table structure for view `v_unread_messages`
--

DROP TABLE IF EXISTS `v_unread_messages`;
/*!50001 DROP VIEW IF EXISTS `v_unread_messages`*/;
SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
/*!50001 CREATE VIEW `v_unread_messages` AS SELECT
 1 AS `conversation_id`,
  1 AS `user1_id`,
  1 AS `user2_id`,
  1 AS `unread_for_user1`,
  1 AS `unread_for_user2`,
  1 AS `last_message_at` */;
SET character_set_client = @saved_cs_client;

--
-- Table structure for table `viewing_registrations`
--

DROP TABLE IF EXISTS `viewing_registrations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `viewing_registrations` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `viewing_session_id` bigint(20) NOT NULL,
  `renter_id` bigint(20) NOT NULL,
  `registration_status` varchar(50) NOT NULL DEFAULT 'CONFIRMED',
  `attendance_status` varchar(50) NOT NULL DEFAULT 'PENDING',
  `registered_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `cancelled_at` timestamp NULL DEFAULT NULL,
  `attendance_verified_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_viewing_registrations_session_renter` (`viewing_session_id`,`renter_id`),
  KEY `idx_viewing_registrations_session` (`viewing_session_id`),
  KEY `idx_viewing_registrations_renter` (`renter_id`),
  KEY `idx_viewing_registrations_status` (`registration_status`),
  KEY `idx_viewing_registrations_attendance` (`attendance_status`),
  CONSTRAINT `fk_viewing_registrations_renter` FOREIGN KEY (`renter_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_viewing_registrations_session` FOREIGN KEY (`viewing_session_id`) REFERENCES `viewing_sessions` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `viewing_registrations`
--

LOCK TABLES `viewing_registrations` WRITE;
/*!40000 ALTER TABLE `viewing_registrations` DISABLE KEYS */;
/*!40000 ALTER TABLE `viewing_registrations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `viewing_sessions`
--

DROP TABLE IF EXISTS `viewing_sessions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `viewing_sessions` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `property_id` bigint(20) NOT NULL,
  `agent_id` bigint(20) NOT NULL,
  `scheduled_date` date NOT NULL,
  `start_time` time NOT NULL,
  `end_time` time NOT NULL,
  `meeting_location` varchar(255) DEFAULT NULL,
  `instructions` text DEFAULT NULL,
  `capacity` int(11) DEFAULT NULL,
  `status` varchar(50) NOT NULL DEFAULT 'OPEN',
  `created_by` bigint(20) DEFAULT NULL,
  `cancelled_at` timestamp NULL DEFAULT NULL,
  `completed_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `idx_viewing_sessions_property` (`property_id`),
  KEY `idx_viewing_sessions_agent` (`agent_id`),
  KEY `idx_viewing_sessions_status` (`status`),
  KEY `idx_viewing_sessions_scheduled` (`scheduled_date`),
  CONSTRAINT `fk_viewing_sessions_agent` FOREIGN KEY (`agent_id`) REFERENCES `agents` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_viewing_sessions_property` FOREIGN KEY (`property_id`) REFERENCES `properties` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `viewing_sessions`
--

LOCK TABLES `viewing_sessions` WRITE;
/*!40000 ALTER TABLE `viewing_sessions` DISABLE KEYS */;
/*!40000 ALTER TABLE `viewing_sessions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `whatsapp_contacts`
--

DROP TABLE IF EXISTS `whatsapp_contacts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `whatsapp_contacts` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) NOT NULL,
  `whatsapp_number` varchar(20) DEFAULT NULL,
  `whatsapp_verified` tinyint(1) NOT NULL DEFAULT 0,
  `whatsapp_notifications_enabled` tinyint(1) NOT NULL DEFAULT 1,
  `whatsapp_consent_date` datetime DEFAULT NULL,
  `whatsapp_consent_status` varchar(20) DEFAULT 'PENDING',
  `preferred_notification_channel` varchar(20) DEFAULT 'WHATSAPP',
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wa_contacts_user` (`user_id`),
  CONSTRAINT `fk_wa_contacts_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `whatsapp_contacts`
--

LOCK TABLES `whatsapp_contacts` WRITE;
/*!40000 ALTER TABLE `whatsapp_contacts` DISABLE KEYS */;
/*!40000 ALTER TABLE `whatsapp_contacts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `whatsapp_credentials`
--

DROP TABLE IF EXISTS `whatsapp_credentials`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `whatsapp_credentials` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `whatsapp_enabled` tinyint(1) NOT NULL DEFAULT 1,
  `access_token` varchar(512) DEFAULT NULL,
  `phone_number_id` varchar(100) DEFAULT NULL,
  `business_account_id` varchar(100) DEFAULT NULL,
  `verify_token` varchar(200) DEFAULT NULL,
  `api_version` varchar(20) DEFAULT 'v18.0',
  `app_secret` varchar(512) DEFAULT NULL,
  `default_country_code` varchar(10) DEFAULT '234',
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `whatsapp_credentials`
--

LOCK TABLES `whatsapp_credentials` WRITE;
/*!40000 ALTER TABLE `whatsapp_credentials` DISABLE KEYS */;
/*!40000 ALTER TABLE `whatsapp_credentials` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `whatsapp_message_templates`
--

DROP TABLE IF EXISTS `whatsapp_message_templates`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `whatsapp_message_templates` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `template_key` varchar(100) NOT NULL,
  `template_name` varchar(150) DEFAULT NULL,
  `language` varchar(10) DEFAULT 'en',
  `category` varchar(30) DEFAULT 'UTILITY',
  `body` text NOT NULL,
  `variables` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`variables`)),
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL,
  `updated_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wa_template_key_lang` (`template_key`,`language`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `whatsapp_message_templates`
--

LOCK TABLES `whatsapp_message_templates` WRITE;
/*!40000 ALTER TABLE `whatsapp_message_templates` DISABLE KEYS */;
/*!40000 ALTER TABLE `whatsapp_message_templates` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `whatsapp_notification_queue`
--

DROP TABLE IF EXISTS `whatsapp_notification_queue`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `whatsapp_notification_queue` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `event_id` varchar(80) DEFAULT NULL,
  `recipient_user_id` bigint(20) DEFAULT NULL,
  `notification_type` varchar(40) DEFAULT NULL,
  `template_name` varchar(100) DEFAULT NULL,
  `message_parameters` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`message_parameters`)),
  `related_property_id` bigint(20) DEFAULT NULL,
  `related_match_id` bigint(20) DEFAULT NULL,
  `related_inspection_id` bigint(20) DEFAULT NULL,
  `status` varchar(20) DEFAULT 'PENDING',
  `retry_count` int(11) DEFAULT 0,
  `last_error` varchar(1000) DEFAULT NULL,
  `available_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `sent_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wa_queue_event` (`event_id`),
  KEY `idx_wa_queue_status` (`status`,`available_at`),
  KEY `fk_wa_queue_user` (`recipient_user_id`),
  CONSTRAINT `fk_wa_queue_user` FOREIGN KEY (`recipient_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `whatsapp_notification_queue`
--

LOCK TABLES `whatsapp_notification_queue` WRITE;
/*!40000 ALTER TABLE `whatsapp_notification_queue` DISABLE KEYS */;
/*!40000 ALTER TABLE `whatsapp_notification_queue` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `whatsapp_notifications`
--

DROP TABLE IF EXISTS `whatsapp_notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `whatsapp_notifications` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `event_id` varchar(80) DEFAULT NULL,
  `recipient_user_id` bigint(20) DEFAULT NULL,
  `recipient_phone` varchar(20) DEFAULT NULL,
  `notification_type` varchar(40) DEFAULT NULL,
  `template_name` varchar(100) DEFAULT NULL,
  `message_parameters` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`message_parameters`)),
  `related_property_id` bigint(20) DEFAULT NULL,
  `related_match_id` bigint(20) DEFAULT NULL,
  `related_inspection_id` bigint(20) DEFAULT NULL,
  `whatsapp_message_id` varchar(100) DEFAULT NULL,
  `delivery_status` varchar(20) DEFAULT 'PENDING',
  `retry_count` int(11) DEFAULT 0,
  `last_error` varchar(1000) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  `sent_at` datetime DEFAULT NULL,
  `delivered_at` datetime DEFAULT NULL,
  `read_at` datetime DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wa_notif_event` (`event_id`),
  KEY `idx_wa_notif_recipient` (`recipient_user_id`),
  KEY `idx_wa_notif_status` (`delivery_status`),
  KEY `idx_wa_notif_type` (`notification_type`),
  KEY `idx_wa_notif_msgid` (`whatsapp_message_id`),
  CONSTRAINT `fk_wa_notif_user` FOREIGN KEY (`recipient_user_id`) REFERENCES `users` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `whatsapp_notifications`
--

LOCK TABLES `whatsapp_notifications` WRITE;
/*!40000 ALTER TABLE `whatsapp_notifications` DISABLE KEYS */;
/*!40000 ALTER TABLE `whatsapp_notifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `whatsapp_webhook_events`
--

DROP TABLE IF EXISTS `whatsapp_webhook_events`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!40101 SET character_set_client = utf8 */;
CREATE TABLE `whatsapp_webhook_events` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `event_id` varchar(120) DEFAULT NULL,
  `event_type` varchar(40) DEFAULT NULL,
  `payload` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL CHECK (json_valid(`payload`)),
  `processed` tinyint(1) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_wa_webhook_event` (`event_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `whatsapp_webhook_events`
--

LOCK TABLES `whatsapp_webhook_events` WRITE;
/*!40000 ALTER TABLE `whatsapp_webhook_events` DISABLE KEYS */;
/*!40000 ALTER TABLE `whatsapp_webhook_events` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Final view structure for view `v_active_matches`
--

/*!50001 DROP VIEW IF EXISTS `v_active_matches`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8 */;
/*!50001 SET character_set_results     = utf8 */;
/*!50001 SET collation_connection      = utf8_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`universal`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_active_matches` AS select `sm`.`id` AS `match_id`,`sm`.`property_id` AS `property_id`,`p`.`title` AS `property_title`,`p`.`rent_amount` AS `rent_amount`,`p`.`address_line1` AS `address_line1`,`p`.`city` AS `city`,`sm`.`landlord_id` AS `landlord_id`,concat(`lp`.`first_name`,' ',`lp`.`last_name`) AS `landlord_name`,`sm`.`tenant_id` AS `tenant_id`,concat(`tp`.`first_name`,' ',`tp`.`last_name`) AS `tenant_name`,`tp`.`phone` AS `tenant_phone`,`sm`.`created_at` AS `matched_at`,`sm`.`expires_at` AS `expires_at`,`c`.`id` AS `conversation_id` from ((((((`swipe_matches` `sm` join `properties` `p` on(`sm`.`property_id` = `p`.`id`)) join `users` `u_landlord` on(`sm`.`landlord_id` = `u_landlord`.`id`)) join `landlord_profiles` `lp` on(`u_landlord`.`id` = `lp`.`user_id`)) join `users` `u_tenant` on(`sm`.`tenant_id` = `u_tenant`.`id`)) join `tenant_profiles` `tp` on(`u_tenant`.`id` = `tp`.`user_id`)) left join `conversations` `c` on(`sm`.`id` = `c`.`match_id`)) where `sm`.`match_status` = 'ACTIVE' and (`sm`.`expires_at` is null or `sm`.`expires_at` > current_timestamp()) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_agent_capacity`
--

/*!50001 DROP VIEW IF EXISTS `v_agent_capacity`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8 */;
/*!50001 SET character_set_results     = utf8 */;
/*!50001 SET collation_connection      = utf8_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`universal`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_agent_capacity` AS select `a`.`id` AS `agent_id`,`a`.`max_appointments_per_day` AS `max_appointments_per_day`,sum(case when `apt`.`appointment_date` = curdate() and `apt`.`status` not in ('CANCELLED','NO_SHOW') then 1 else 0 end) AS `today_count`,sum(case when `apt`.`appointment_date` = curdate() and `apt`.`status` = 'PENDING' then 1 else 0 end) AS `today_pending`,sum(case when `apt`.`appointment_date` = curdate() and `apt`.`status` = 'CONFIRMED' then 1 else 0 end) AS `today_confirmed` from (`agents` `a` left join `appointments` `apt` on(`a`.`id` = `apt`.`agent_id`)) where `a`.`is_active` = 1 and `a`.`is_deleted` = 0 group by `a`.`id`,`a`.`max_appointments_per_day` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_agent_daily_schedule`
--

/*!50001 DROP VIEW IF EXISTS `v_agent_daily_schedule`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8 */;
/*!50001 SET character_set_results     = utf8 */;
/*!50001 SET collation_connection      = utf8_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`universal`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_agent_daily_schedule` AS select `a`.`agent_id` AS `agent_id`,`a`.`appointment_date` AS `appointment_date`,count(0) AS `total_appointments`,sum(case when `a`.`status` = 'PENDING' then 1 else 0 end) AS `pending_count`,sum(case when `a`.`status` = 'CONFIRMED' then 1 else 0 end) AS `confirmed_count`,sum(case when `a`.`status` = 'COMPLETED' then 1 else 0 end) AS `completed_count`,sum(case when `a`.`status` = 'CANCELLED' then 1 else 0 end) AS `cancelled_count`,min(`a`.`start_time`) AS `earliest_slot`,max(`a`.`end_time`) AS `latest_slot` from `appointments` `a` where `a`.`status` not in ('CANCELLED','NO_SHOW') group by `a`.`agent_id`,`a`.`appointment_date` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_appointment_conflicts`
--

/*!50001 DROP VIEW IF EXISTS `v_appointment_conflicts`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8 */;
/*!50001 SET character_set_results     = utf8 */;
/*!50001 SET collation_connection      = utf8_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`universal`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_appointment_conflicts` AS select `a1`.`id` AS `appointment_id_1`,`a2`.`id` AS `appointment_id_2`,`a1`.`agent_id` AS `agent_id`,`a1`.`appointment_date` AS `appointment_date`,`a1`.`start_time` AS `slot1_start`,`a1`.`end_time` AS `slot1_end`,`a2`.`start_time` AS `slot2_start`,`a2`.`end_time` AS `slot2_end` from (`appointments` `a1` join `appointments` `a2` on(`a1`.`agent_id` = `a2`.`agent_id` and `a1`.`appointment_date` = `a2`.`appointment_date` and `a1`.`id` <> `a2`.`id` and `a1`.`status` not in ('CANCELLED','NO_SHOW') and `a2`.`status` not in ('CANCELLED','NO_SHOW'))) where `a1`.`start_time` < `a2`.`end_time` and `a1`.`end_time` > `a2`.`start_time` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_landlord_stats`
--

/*!50001 DROP VIEW IF EXISTS `v_landlord_stats`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8 */;
/*!50001 SET character_set_results     = utf8 */;
/*!50001 SET collation_connection      = utf8_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`universal`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_landlord_stats` AS select `lp`.`user_id` AS `landlord_id`,count(distinct `p`.`id`) AS `total_properties`,count(distinct case when `p`.`is_available` = 1 then `p`.`id` end) AS `available_properties`,count(distinct `pa`.`id`) AS `total_applications`,count(distinct case when `pa`.`status` = 'APPLIED' then `pa`.`id` end) AS `pending_applications`,count(distinct `sm`.`id`) AS `total_matches`,count(distinct case when `sm`.`match_status` = 'ACTIVE' then `sm`.`id` end) AS `active_matches` from (((`landlord_profiles` `lp` left join `properties` `p` on(`lp`.`user_id` = `p`.`landlord_id` and `p`.`is_deleted` = 0)) left join `property_applications` `pa` on(`p`.`id` = `pa`.`property_id` and `pa`.`is_deleted` = 0)) left join `swipe_matches` `sm` on(`lp`.`user_id` = `sm`.`landlord_id`)) group by `lp`.`user_id` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_login_attempts_stats`
--

/*!50001 DROP VIEW IF EXISTS `v_login_attempts_stats`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8 */;
/*!50001 SET character_set_results     = utf8 */;
/*!50001 SET collation_connection      = utf8_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`universal`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_login_attempts_stats` AS select cast(`login_attempts`.`attempted_at` as date) AS `attempt_date`,count(0) AS `total_attempts`,sum(case when `login_attempts`.`success` = 1 then 1 else 0 end) AS `successful_logins`,sum(case when `login_attempts`.`success` = 0 then 1 else 0 end) AS `failed_attempts`,count(distinct `login_attempts`.`ip_address`) AS `unique_ips`,count(distinct `login_attempts`.`email`) AS `unique_emails` from `login_attempts` where `login_attempts`.`attempted_at` >= current_timestamp() - interval 30 day group by cast(`login_attempts`.`attempted_at` as date) */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_property_ratings`
--

/*!50001 DROP VIEW IF EXISTS `v_property_ratings`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8 */;
/*!50001 SET character_set_results     = utf8 */;
/*!50001 SET collation_connection      = utf8_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`universal`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_property_ratings` AS select `p`.`id` AS `property_id`,`p`.`title` AS `property_title`,count(`pr`.`id`) AS `review_count`,avg(`pr`.`rating`) AS `average_rating`,max(`pr`.`created_at`) AS `last_review_at` from (`properties` `p` left join `property_reviews` `pr` on(`p`.`id` = `pr`.`property_id` and `pr`.`is_deleted` = 0)) where `p`.`is_deleted` = 0 group by `p`.`id`,`p`.`title` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_tenant_appointment_counts`
--

/*!50001 DROP VIEW IF EXISTS `v_tenant_appointment_counts`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8 */;
/*!50001 SET character_set_results     = utf8 */;
/*!50001 SET collation_connection      = utf8_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`universal`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_tenant_appointment_counts` AS select `appointments`.`tenant_id` AS `tenant_id`,sum(case when `appointments`.`appointment_date` = curdate() then 1 else 0 end) AS `today_count`,sum(case when `appointments`.`status` = 'PENDING' then 1 else 0 end) AS `pending_count`,sum(case when `appointments`.`appointment_date` >= curdate() - interval 7 day then 1 else 0 end) AS `week_count` from `appointments` where `appointments`.`status` <> 'CANCELLED' group by `appointments`.`tenant_id` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;

--
-- Final view structure for view `v_unread_messages`
--

/*!50001 DROP VIEW IF EXISTS `v_unread_messages`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8 */;
/*!50001 SET character_set_results     = utf8 */;
/*!50001 SET collation_connection      = utf8_general_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`universal`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_unread_messages` AS select `c`.`id` AS `conversation_id`,`c`.`user1_id` AS `user1_id`,`c`.`user2_id` AS `user2_id`,count(case when `m`.`is_read` = 0 and `m`.`sender_id` <> `c`.`user1_id` then 1 end) AS `unread_for_user1`,count(case when `m`.`is_read` = 0 and `m`.`sender_id` <> `c`.`user2_id` then 1 end) AS `unread_for_user2`,max(`m`.`created_at`) AS `last_message_at` from (`conversations` `c` left join `messages` `m` on(`c`.`id` = `m`.`conversation_id`)) group by `c`.`id`,`c`.`user1_id`,`c`.`user2_id` */;
/*!50001 SET character_set_client      = @saved_cs_client */;
/*!50001 SET character_set_results     = @saved_cs_results */;
/*!50001 SET collation_connection      = @saved_col_connection */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-26 13:22:39
