SET FOREIGN_KEY_CHECKS=0;



DROP TABLE IF EXISTS `acquisition_agent_activity_logs`;
CREATE TABLE `acquisition_agent_activity_logs` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `level` varchar(20) DEFAULT 'INFO',
  `message` text DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_acq_log_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


LOCK TABLES `acquisition_agent_activity_logs` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `acquisition_campaigns`;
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


LOCK TABLES `acquisition_campaigns` WRITE;
INSERT INTO `acquisition_campaigns` VALUES (1,'Lagos Renters','LAGOS','tiktok','social','lagos_renters','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(2,'Abuja Renters','ABUJA','tiktok','social','abuja_renters','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(3,'Port Harcourt Renters','PORT_HARCOURT','tiktok','social','ph_renters','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(4,'Student Accommodation',NULL,'tiktok','social','student_accommodation','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(5,'Self-Contained Apartments',NULL,'tiktok','social','self_contained','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(6,'One-Bedroom Apartments',NULL,'tiktok','social','one_bedroom','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(7,'Two-Bedroom Apartments',NULL,'tiktok','social','two_bedroom','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(8,'Affordable Housing',NULL,'tiktok','social','affordable_housing','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(9,'Luxury Apartments',NULL,'tiktok','social','luxury_apartments','/pwa/pages/discover.html',1,'2026-12-25 16:19:16'),(10,'Lagos Renters','LAGOS','tiktok','social','lagos_renters','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(11,'Abuja Renters','ABUJA','tiktok','social','abuja_renters','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(12,'Port Harcourt Renters','PORT_HARCOURT','tiktok','social','ph_renters','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(13,'Student Accommodation',NULL,'tiktok','social','student_accommodation','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(14,'Self-Contained Apartments',NULL,'tiktok','social','self_contained','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(15,'One-Bedroom Apartments',NULL,'tiktok','social','one_bedroom','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(16,'Two-Bedroom Apartments',NULL,'tiktok','social','two_bedroom','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(17,'Affordable Housing',NULL,'tiktok','social','affordable_housing','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(18,'Luxury Apartments',NULL,'tiktok','social','luxury_apartments','/pwa/pages/discover.html',1,'2026-12-25 16:51:09'),(19,'Lagos Renters','LAGOS','tiktok','social','lagos_renters','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(20,'Abuja Renters','ABUJA','tiktok','social','abuja_renters','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(21,'Port Harcourt Renters','PORT_HARCOURT','tiktok','social','ph_renters','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(22,'Student Accommodation',NULL,'tiktok','social','student_accommodation','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(23,'Self-Contained Apartments',NULL,'tiktok','social','self_contained','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(24,'One-Bedroom Apartments',NULL,'tiktok','social','one_bedroom','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(25,'Two-Bedroom Apartments',NULL,'tiktok','social','two_bedroom','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(26,'Affordable Housing',NULL,'tiktok','social','affordable_housing','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(27,'Luxury Apartments',NULL,'tiktok','social','luxury_apartments','/pwa/pages/discover.html',1,'2026-12-26 13:18:47'),(28,'Lagos Renters','LAGOS','tiktok','social','lagos_renters','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(29,'Abuja Renters','ABUJA','tiktok','social','abuja_renters','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(30,'Port Harcourt Renters','PORT_HARCOURT','tiktok','social','ph_renters','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(31,'Student Accommodation',NULL,'tiktok','social','student_accommodation','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(32,'Self-Contained Apartments',NULL,'tiktok','social','self_contained','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(33,'One-Bedroom Apartments',NULL,'tiktok','social','one_bedroom','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(34,'Two-Bedroom Apartments',NULL,'tiktok','social','two_bedroom','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(35,'Affordable Housing',NULL,'tiktok','social','affordable_housing','/pwa/pages/discover.html',1,'2026-12-26 13:21:47'),(36,'Luxury Apartments',NULL,'tiktok','social','luxury_apartments','/pwa/pages/discover.html',1,'2026-12-26 13:21:47');
UNLOCK TABLES;


DROP TABLE IF EXISTS `acquisition_keywords`;
CREATE TABLE `acquisition_keywords` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `phrase` varchar(200) NOT NULL,
  `category` varchar(30) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT 1,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_acq_keyword_phrase` (`phrase`)
) ENGINE=InnoDB AUTO_INCREMENT=69 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


LOCK TABLES `acquisition_keywords` WRITE;
INSERT INTO `acquisition_keywords` VALUES (1,'Looking for a house','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(2,'Looking for an apartment','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(3,'Looking for accommodation','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(4,'Need accommodation','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(5,'Need a room','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(6,'Looking for self contain','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(7,'Looking for a flat','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(8,'House wanted','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(9,'Apartment wanted','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(10,'Accommodation needed','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(11,'Need a place to rent','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(12,'Searching for an apartment','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(13,'Who has a house for rent','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(14,'Any available apartment','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(15,'House hunting','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(16,'Need a mini flat','RENTAL_INTENT',1,'2026-12-25 16:19:16'),(17,'Looking for a room and parlour','RENTAL_INTENT',1,'2026-12-25 16:19:16');
UNLOCK TABLES;


DROP TABLE IF EXISTS `acquisition_neighbourhoods`;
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


LOCK TABLES `acquisition_neighbourhoods` WRITE;
INSERT INTO `acquisition_neighbourhoods` VALUES (70,'Gwarinpa','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(71,'Lugbe','ABUJA','Kuje',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(72,'Kubwa','ABUJA','Bwari',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(73,'Wuse','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(74,'Maitama','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(75,'Jabi','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(76,'Lokogoma','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(77,'Apo','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(78,'Life Camp','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(79,'Asokoro','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(80,'Dutse','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(81,'Kado','ABUJA','AMAC',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(82,'GRA','PORT_HARCOURT','Port Harcourt City',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(83,'Rumuola','PORT_HARCOURT','Port Harcourt City',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(84,'Rumuokoro','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(85,'Woji','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(86,'Peter Odili Road','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(87,'Elelenwo','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(88,'Choba','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(89,'Eliozu','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(90,'Ada George','PORT_HARCOURT','Obio/Akpor',NULL,1,'2026-12-25 16:19:16','2026-12-25 16:19:16'),(181,'Surulere','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(182,'Aguda','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(183,'Ijesha','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(184,'Ojuelegba','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(185,'Yaba','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(186,'Ebute Metta','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(187,'Jibowu','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(188,'Fadeyi','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(189,'Mushin','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(190,'Ilupeju','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(191,'Anthony','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(192,'Maryland','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(193,'Ikeja','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(194,'Oregun','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(195,'Ogba','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(196,'Agege','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(197,'Ogudu','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(198,'Ojota','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(199,'Ketu','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(200,'Mile 12','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(201,'Magodo','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(202,'Gbagada','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(203,'Bariga','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(204,'Somolu','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(205,'Akoka','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(206,'Onipanu','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(207,'Ifako','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(208,'Abule Egba','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(209,'Ipaja','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(210,'Ayobo','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(211,'Alimosho','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(212,'Egbeda','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(213,'Idimu','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(214,'Isolo','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(215,'Okota','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(216,'Festac','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(217,'Amuwo Odofin','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(218,'Satellite Town','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(219,'Ajao Estate','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(220,'Ejigbo','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(221,'Ikotun','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(222,'Iyana Ipaja','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(223,'Iyana Iba','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(224,'Ojo','LAGOS','Lagos Mainland',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(225,'Victoria Island','LAGOS','Lagos Island / Eti-Osa','[\"VI\"]',1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(226,'Ikoyi','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(227,'Lekki Phase 1','LAGOS','Lagos Island / Eti-Osa','[\"Lekki 1\"]',1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(228,'Lekki Phase 2','LAGOS','Lagos Island / Eti-Osa','[\"Lekki 2\"]',1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(229,'Ajah','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(230,'Sangotedo','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(231,'Chevron','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(232,'VGC','LAGOS','Lagos Island / Eti-Osa','[\"Victoria Garden City\"]',1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(233,'Ikate','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(234,'Osapa London','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(235,'Agungi','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(236,'Orchid Road','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(237,'Jakande','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(238,'Oniru','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(239,'Eko Atlantic','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(240,'Banana Island','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(241,'Epe','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(242,'Ibeju Lekki','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(243,'Badore','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(244,'Addo Road','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(245,'Abraham Adesanya','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(246,'Ogombo','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(247,'Awoyaya','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(248,'Lakowe','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47'),(249,'Ikota','LAGOS','Lagos Island / Eti-Osa',NULL,1,'2026-12-26 13:18:47','2026-12-26 13:18:47');
UNLOCK TABLES;


DROP TABLE IF EXISTS `agents`;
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


LOCK TABLES `agents` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `ai_agent_configurations`;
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


LOCK TABLES `ai_agent_configurations` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `amenity_types`;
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


LOCK TABLES `amenity_types` WRITE;
INSERT INTO `amenity_types` VALUES (1,'parking','Parking Space','BUILDING','car',1,1,'2026-10-30 11:42:45'),(2,'ac','Air Conditioning','INDOOR','snowflake',1,2,'2026-10-30 11:42:45'),(3,'furnished','Furnished','INDOOR','couch',1,3,'2026-10-30 11:42:45'),(4,'pet_friendly','Pet Friendly','POLICY','paw',1,4,'2026-10-30 11:42:45'),(5,'pool','Swimming Pool','OUTDOOR','water',1,5,'2026-10-30 11:42:45'),(6,'gym','Gym/Fitness Center','BUILDING','dumbbell',1,6,'2026-10-30 11:42:45'),(7,'security','24/7 Security','SECURITY','shield',1,7,'2026-10-30 11:42:45'),(8,'elevator','Elevator','BUILDING','arrow-up',1,8,'2026-10-30 11:42:45'),(9,'laundry','Laundry Facility','BUILDING','shirt',1,9,'2026-10-30 11:42:45'),(10,'wifi','High-Speed WiFi','INDOOR','wifi',1,10,'2026-10-30 11:42:45'),(11,'balcony','Balcony','INDOOR','sun',1,11,'2026-10-30 11:42:45'),(12,'storage','Storage Space','INDOOR','box',1,12,'2026-10-30 11:42:45'),(13,'garden','Garden','OUTDOOR','leaf',1,13,'2026-10-30 11:42:45'),(14,'generator','Backup Generator','BUILDING','zap',1,14,'2026-10-30 11:42:45'),(15,'water_tank','Water Storage','BUILDING','droplet',1,15,'2026-10-30 11:42:45');
UNLOCK TABLES;


DROP TABLE IF EXISTS `application_status_history`;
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


LOCK TABLES `application_status_history` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `appointments`;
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


LOCK TABLES `appointments` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `audit_logs`;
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


LOCK TABLES `audit_logs` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `blocked_users`;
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


LOCK TABLES `blocked_users` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `conversations`;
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


LOCK TABLES `conversations` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `flyway_schema_history`;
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


LOCK TABLES `flyway_schema_history` WRITE;
INSERT INTO `flyway_schema_history` VALUES (1,'1','base_tables','SQL','V1__base_tables.sql',NULL,'root','2026-10-30 11:58:21',0,1),(2,'2','location_based_filtering','SQL','V2__location_based_filtering.sql',NULL,'root','2026-10-30 11:58:21',0,1),(3,'3','whatsapp_notifications','SQL','V3__whatsapp_notifications.sql',NULL,'root','2026-10-30 11:58:21',0,1),(4,'4','property_applications','SQL','V4__property_applications.sql',NULL,'root','2026-10-30 11:58:21',0,1),(5,'5','composite_indexes_performance','SQL','V5__composite_indexes_performance.sql',NULL,'root','2026-10-30 11:58:21',0,1),(6,'6','soft_delete_support','SQL','V6__soft_delete_support.sql',NULL,'root','2026-10-30 11:58:21',0,1),(7,'7','critical_indexes_and_constraints','SQL','V7__critical_indexes_and_constraints.sql',NULL,'root','2026-10-30 11:58:21',0,1),(8,'8','audit_logs','SQL','V8__audit_logs.sql',NULL,'root','2026-10-30 11:58:21',0,1),(9,'9','missing_indexes_and_fixes','SQL','V9__missing_indexes_and_fixes.sql',NULL,'root','2026-10-30 11:58:21',0,1),(10,'10','critical_production_fixes','SQL','V10__critical_production_fixes.sql',NULL,'root','2026-10-30 11:58:21',0,1),(11,'11','critical_fixes','SQL','V11__critical_fixes.sql',NULL,'root','2026-10-30 11:58:21',0,1),(12,'12','blocked_users','SQL','V12__blocked_users.sql',NULL,'root','2026-10-30 11:58:21',0,1),(13,'13','critical_database_fixes','SQL','V13__critical_database_fixes.sql',NULL,'root','2026-10-30 11:58:21',0,1),(14,'14','database_layer_review_fixes','SQL','V14__database_layer_review_fixes.sql',NULL,'root','2026-10-30 11:58:21',0,1),(15,'15','tenant_profile_indexes','SQL','V15__tenant_profile_indexes.sql',NULL,'root','2026-10-30 11:58:21',0,1),(16,'16','final_gap_resolution','SQL','V16__final_gap_resolution.sql',NULL,'root','2026-10-30 11:58:21',0,1),(17,'17','add_tenant_budget_columns','SQL','V17__add_tenant_budget_columns.sql',NULL,'root','2026-10-30 11:58:21',0,1),(18,'18','composite_covering_index','SQL','V18__composite_covering_index.sql',NULL,'root','2026-10-30 11:58:21',0,1),(19,'19','create_reports_table','SQL','V19__create_reports_table.sql',NULL,'root','2026-10-30 11:58:21',0,1),(20,'20','whatsapp_opt_out','SQL','V20__whatsapp_opt_out.sql',NULL,'root','2026-10-30 11:58:21',0,1),(21,'21','tenant_response_time_tracking','SQL','V21__tenant_response_time_tracking.sql',NULL,'root','2026-10-30 11:58:21',0,1),(22,'22','agent_appointment_system','SQL','V22__agent_appointment_system.sql',NULL,'root','2026-10-30 11:58:21',0,1),(23,'23','appointment_double_booking_constraints','SQL','V23__appointment_double_booking_constraints.sql',NULL,'root','2026-10-30 11:58:21',0,1),(24,'24','subscription_swipe_tracking','SQL','V24__subscription_swipe_tracking.sql',NULL,'root','2026-10-30 11:58:21',0,1),(25,'25','social_profiles_unique_and_conversations_last_message','SQL','V25__social_profiles_unique_and_conversations_last_message.sql',NULL,'root','2026-10-30 11:58:21',0,1),(26,'26a','property_alerts','SQL','V26a__property_alerts.sql',NULL,'root','2026-10-30 11:58:21',0,1),(27,'26b','resolve_deep_gap_analysis','SQL','V26b__resolve_deep_gap_analysis.sql',NULL,'root','2026-10-30 11:58:21',0,1),(28,'27','ab_testing_tables','SQL','V27__ab_testing_tables.sql',NULL,'root','2026-10-30 11:58:21',0,1),(29,'28','consolidated_gap_resolution','SQL','V28__consolidated_gap_resolution.sql',NULL,'root','2026-10-30 11:58:21',0,1);
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_agent_acquisitions`;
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


LOCK TABLES `hh_agent_acquisitions` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_fallback_routes`;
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


LOCK TABLES `hh_ai_fallback_routes` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_gateway_settings`;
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


LOCK TABLES `hh_ai_gateway_settings` WRITE;
INSERT INTO `hh_ai_gateway_settings` VALUES (1,'gateway_enabled','true','STRING','Enable/disable the HH AI Gateway',0,'gateway','2026-12-25 15:19:14','2026-12-25 15:19:14'),(2,'health_check_interval_seconds','300','STRING','Interval between model health checks',0,'monitoring','2026-12-25 15:19:14','2026-12-25 15:19:14'),(3,'health_check_timeout_seconds','15','STRING','Timeout for health check requests',0,'monitoring','2026-12-25 15:19:14','2026-12-25 15:19:14'),(4,'default_max_tokens','4000','STRING','Default max output tokens',0,'defaults','2026-12-25 15:19:14','2026-12-25 15:19:14'),(5,'default_temperature','0.3','STRING','Default temperature',0,'defaults','2026-12-25 15:19:14','2026-12-25 15:19:14'),(6,'default_timeout_seconds','60','STRING','Default request timeout seconds',0,'defaults','2026-12-25 15:19:14','2026-12-25 15:19:14'),(7,'default_max_retries','2','STRING','Default max retries',0,'defaults','2026-12-25 15:19:14','2026-12-25 15:19:14'),(8,'circuit_breaker_failure_threshold','5','STRING','Consecutive failures before circuit opens',0,'resilience','2026-12-25 15:19:14','2026-12-25 15:19:14'),(9,'circuit_breaker_reset_seconds','300','STRING','Seconds before attempting circuit reset',0,'resilience','2026-12-25 15:19:14','2026-12-25 15:19:14'),(10,'enable_cost_tracking','true','STRING','Enable estimated cost tracking',0,'cost','2026-12-25 15:19:14','2026-12-25 15:19:14'),(11,'enable_usage_alerts','true','STRING','Enable usage limit alerts',0,'cost','2026-12-25 15:19:14','2026-12-25 15:19:14');
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_model_capabilities`;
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


LOCK TABLES `hh_ai_model_capabilities` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_model_health`;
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


LOCK TABLES `hh_ai_model_health` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_models`;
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


LOCK TABLES `hh_ai_models` WRITE;
INSERT INTO `hh_ai_models` VALUES (1,3,'GPT-OSS 120B','gpt-oss-120b','https://api.groq.com/openai/v1',NULL,NULL,NULL,NULL,NULL,0,0,0,0,0,0,0,1,1,NULL,NULL,'2026-12-25 15:19:17','2026-12-26 12:21:47');
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_processing_jobs`;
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


LOCK TABLES `hh_ai_processing_jobs` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_prompt_versions`;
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


LOCK TABLES `hh_ai_prompt_versions` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_prompts`;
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


LOCK TABLES `hh_ai_prompts` WRITE;
INSERT INTO `hh_ai_prompts` VALUES (1,'message_classification','1.0.0','You are an AI classifier for real estate WhatsApp messages in Nigeria. Classify each message as one of: RENTAL, SALE, SHORTLET, COMMERCIAL, LAND, DEVELOPMENT, PROPERTY_MANAGEMENT, DUPLICATE, or NON_PROPERTY. Set isPropertyAd=true for any property advertisement. Return JSON only.','Classify this WhatsApp message as a property advertisement type. Return JSON with fields: messageType (enum), isPropertyAd (boolean), confidence (0-100), reason (string), flags (list of strings).\n\nMessage: {{message_text}}\nSource Group: {{source_group}}','{\"type\":\"object\",\"properties\":{\"messageType\":{\"type\":\"string\"},\"isPropertyAd\":{\"type\":\"boolean\"},\"confidence\":{\"type\":\"number\"},\"reason\":{\"type\":\"string\"},\"flags\":{\"type\":\"array\"}},\"required\":[\"messageType\",\"isPropertyAd\",\"confidence\",\"reason\"]}',1,NULL,'2026-12-25 15:19:13','2026-12-25 15:19:13'),(2,'property_extraction','1.0.0','You are a property listing extraction AI. Extract structured property data from Nigerian real estate WhatsApp ads. Parse informal terms: \"4.5m yearly\" = price 4500000, rental period yearly. \"BQ\" = boys quarter. \"250m\" likely means Ã¢â€šÂ¦250 million for sale. Handle Nigerian currency (Ã¢â€šÂ¦ or NGN). Return JSON only with the exact schema provided. Use null for unknown fields. Include a confidence score per field.','Extract property listing data from this WhatsApp advertisement. Parse Nigerian real estate terminology. The sender\'s WhatsApp number is {{sender_phone}}. Return JSON matching this schema:\n{\n  \"overallConfidence\": 85.5,\n  \"property\": {\"title\": \"string\", \"propertyType\": \"string\", \"transactionType\": \"string\", \"bedrooms\": 2, \"bathrooms\": 2.0, \"toilets\": 2, \"livingRooms\": 1, \"floors\": 1, \"furnishingStatus\": \"string\", \"parking\": true, \"propertyCondition\": \"string\", \"facilities\": [\"string\"], \"securityFeatures\": [\"string\"]},\n  \"location\": {\"state\": \"string\", \"city\": \"string\", \"localGovernmentArea\": \"string\", \"neighbourhood\": \"string\", \"estate\": \"string\", \"street\": \"string\", \"nearbyLandmarks\": \"string\", \"latitude\": null, \"longitude\": null},\n  \"financial\": {\"price\": 4500000, \"currency\": \"NGN\", \"rentalPeriod\": \"yearly\", \"agencyFee\": null, \"legalFee\": null, \"cautionFee\": null, \"serviceCharge\": null, \"paymentConditions\": \"string\", \"negotiable\": true},\n  \"agent\": {\"phone\": \"{{sender_phone}}\", \"name\": \"string\", \"company\": \"string\", \"sourceGroup\": \"{{source_group}}\"},\n  \"media\": {\"imageUrls\": [\"string\"], \"imageDescriptions\": [\"string\"]},\n  \"rawText\": \"{{message_text}}\"\n}\n\nMessage text: {{message_text}}','{\"type\":\"object\",\"properties\":{\"overallConfidence\":{\"type\":\"number\"},\"property\":{\"type\":\"object\"},\"location\":{\"type\":\"object\"},\"financial\":{\"type\":\"object\"},\"agent\":{\"type\":\"object\"},\"media\":{\"type\":\"object\"},\"rawText\":{\"type\":\"string\"}},\"required\":[\"overallConfidence\",\"property\",\"location\",\"financial\"]}',1,NULL,'2026-12-25 15:19:13','2026-12-25 15:19:13');
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_providers`;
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


LOCK TABLES `hh_ai_providers` WRITE;
INSERT INTO `hh_ai_providers` VALUES (1,'OpenAI','OPENAI','https://api.openai.com/v1/chat/completions',NULL,'gpt-4o-mini',1,1,'{}','2026-12-25 15:19:13','2026-12-25 15:19:13'),(2,'Anthropic','ANTHROPIC','https://api.anthropic.com/v1/messages',NULL,'claude-3-5-sonnet-20241022',0,2,'{}','2026-12-25 15:19:13','2026-12-25 15:19:13'),(3,'Groq','GROQ',NULL,NULL,NULL,1,0,NULL,'2026-12-25 15:19:17','2026-12-25 15:19:17');
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_requests`;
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


LOCK TABLES `hh_ai_requests` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_settings`;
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


LOCK TABLES `hh_ai_settings` WRITE;
INSERT INTO `hh_ai_settings` VALUES (1,'publishing_mode','HYBRID','STRING','Publishing mode: AUTOMATIC, APPROVAL_REQUIRED, or HYBRID',0,'publishing','2026-12-25 15:15:49','2026-12-25 15:15:49'),(2,'confidence_threshold_auto_publish','0.85','STRING','Minimum AI confidence score for automatic publishing',0,'publishing','2026-12-25 15:15:49','2026-12-25 15:15:49'),(3,'confidence_threshold_review','0.50','STRING','Minimum AI confidence score to avoid rejection',0,'publishing','2026-12-25 15:15:49','2026-12-25 15:15:49'),(4,'social_posting_daily_limit','10','STRING','Maximum social media posts per day',0,'social','2026-12-25 15:15:49','2026-12-25 15:15:49'),(5,'social_preferred_time','{\"facebook\":\"18:00\",\"instagram\":\"12:00\",\"tiktok\":\"19:00\"}','STRING','Preferred posting times per platform',0,'social','2026-12-25 15:15:49','2026-12-25 15:15:49'),(6,'sitemap_enabled','true','STRING','Enable XML sitemap generation',0,'seo','2026-12-25 15:15:49','2026-12-25 15:15:49'),(7,'location_pages_min_properties','5','STRING','Minimum properties needed for a location landing page',0,'seo','2026-12-25 15:15:49','2026-12-25 15:15:49'),(8,'duplicate_detection_threshold','0.80','STRING','Similarity threshold for duplicate detection',0,'duplicates','2026-12-25 15:15:49','2026-12-25 15:15:49'),(9,'openai_model','gpt-4o-mini','STRING','OpenAI model for AI workers',0,'ai','2026-12-25 15:15:49','2026-12-25 15:15:49'),(10,'openai_max_tokens','4000','STRING','Max tokens for OpenAI completions',0,'ai','2026-12-25 15:15:49','2026-12-25 15:15:49'),(11,'openai_temperature','0.3','STRING','Temperature for extraction tasks',0,'ai','2026-12-25 15:15:49','2026-12-25 15:15:49'),(12,'whatsapp_webhook_secret','','STRING','Webhook secret for WhatsApp message verification',0,'whatsapp','2026-12-25 15:15:49','2026-12-25 15:15:49'),(25,'hhi_sitemap_enabled','true','STRING','Enable HHI sitemap generation',0,'seo','2026-12-25 15:19:13','2026-12-25 15:19:13'),(26,'hhi_location_pages_min_properties','5','STRING','Min properties for location landing page',0,'seo','2026-12-25 15:19:13','2026-12-25 15:19:13'),(27,'hhi_daily_post_limit','10','STRING','Max social posts per day',0,'social','2026-12-25 15:19:13','2026-12-25 15:19:13');
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_sources`;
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


LOCK TABLES `hh_ai_sources` WRITE;
INSERT INTO `hh_ai_sources` VALUES (1,'WhatsApp - Lagos Property Groups','WHATSAPP_GROUP',NULL,'+2348012345678-lagos-properties','Lagos Property Hub',1,'{}','2026-12-25 15:19:13','2026-12-25 15:19:13');
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_task_routes`;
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


LOCK TABLES `hh_ai_task_routes` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_usage_limits`;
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


LOCK TABLES `hh_ai_usage_limits` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_usage_logs`;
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


LOCK TABLES `hh_ai_usage_logs` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_ai_worker_logs`;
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


LOCK TABLES `hh_ai_worker_logs` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_incoming_messages`;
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


LOCK TABLES `hh_incoming_messages` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_listing_extraction_results`;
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


LOCK TABLES `hh_listing_extraction_results` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_listing_source_links`;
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


LOCK TABLES `hh_listing_source_links` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_location_content`;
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


LOCK TABLES `hh_location_content` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_message_attachments`;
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


LOCK TABLES `hh_message_attachments` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_payment_gateway_config`;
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


LOCK TABLES `hh_payment_gateway_config` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_payment_transactions`;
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


LOCK TABLES `hh_payment_transactions` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_seo_articles`;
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


LOCK TABLES `hh_seo_articles` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_seo_metadata`;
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


LOCK TABLES `hh_seo_metadata` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_social_accounts`;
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


LOCK TABLES `hh_social_accounts` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_social_posts`;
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


LOCK TABLES `hh_social_posts` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_social_publication_logs`;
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


LOCK TABLES `hh_social_publication_logs` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_subscription_packages`;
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


LOCK TABLES `hh_subscription_packages` WRITE;
INSERT INTO `hh_subscription_packages` VALUES (1,'Free Plan','FREE','7 free likes included',0.00,'USD',365,7,'[\"7_free_swipes\",\"basic_matching\"]',1,1,1,'2026-12-25 15:19:14','2026-12-25 15:19:14'),(2,'Basic Plan','BASIC','Unlimited swipes for 30 days',9.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\"]',1,0,2,'2026-12-25 15:19:14','2026-12-25 15:19:14'),(3,'Premium Plan','PREMIUM','Unlimited swipes with premium features',19.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\",\"advanced_filters\",\"read_receipts\"]',1,0,3,'2026-12-25 15:19:14','2026-12-25 15:19:14'),(4,'Free Plan','FREE','7 free likes included',0.00,'USD',365,7,'[\"7_free_swipes\",\"basic_matching\"]',1,1,1,'2026-12-25 15:51:09','2026-12-25 15:51:09'),(5,'Basic Plan','BASIC','Unlimited swipes for 30 days',9.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\"]',1,0,2,'2026-12-25 15:51:09','2026-12-25 15:51:09'),(6,'Premium Plan','PREMIUM','Unlimited swipes with premium features',19.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\",\"advanced_filters\",\"read_receipts\"]',1,0,3,'2026-12-25 15:51:09','2026-12-25 15:51:09'),(7,'Free Plan','FREE','7 free likes included',0.00,'USD',365,7,'[\"7_free_swipes\",\"basic_matching\"]',1,1,1,'2026-12-26 12:18:47','2026-12-26 12:18:47'),(8,'Basic Plan','BASIC','Unlimited swipes for 30 days',9.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\"]',1,0,2,'2026-12-26 12:18:47','2026-12-26 12:18:47'),(9,'Premium Plan','PREMIUM','Unlimited swipes with premium features',19.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\",\"advanced_filters\",\"read_receipts\"]',1,0,3,'2026-12-26 12:18:47','2026-12-26 12:18:47'),(10,'Free Plan','FREE','7 free likes included',0.00,'USD',365,7,'[\"7_free_swipes\",\"basic_matching\"]',1,1,1,'2026-12-26 12:21:47','2026-12-26 12:21:47'),(11,'Basic Plan','BASIC','Unlimited swipes for 30 days',9.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\"]',1,0,2,'2026-12-26 12:21:47','2026-12-26 12:21:47'),(12,'Premium Plan','PREMIUM','Unlimited swipes with premium features',19.99,'USD',30,NULL,'[\"unlimited_swipes\",\"priority_visibility\",\"advanced_filters\",\"read_receipts\"]',1,0,3,'2026-12-26 12:21:47','2026-12-26 12:21:47');
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_swipe_limit_config`;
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


LOCK TABLES `hh_swipe_limit_config` WRITE;
INSERT INTO `hh_swipe_limit_config` VALUES (1,'free_swipe_limit',7,'Number of free swipes before subscription page pops up',1,'2026-12-25 15:19:14','2026-12-25 15:19:14');
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_tiktok_discovery_targets`;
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


LOCK TABLES `hh_tiktok_discovery_targets` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_tiktok_download_jobs`;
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


LOCK TABLES `hh_tiktok_download_jobs` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_tiktok_download_quota`;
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


LOCK TABLES `hh_tiktok_download_quota` WRITE;
INSERT INTO `hh_tiktok_download_quota` VALUES (1,'2026-12-25',0,0,0,0,'2026-12-25 15:19:14','2026-12-25 15:19:14'),(3,'2026-12-26',0,0,0,0,'2026-12-26 12:18:47','2026-12-26 12:18:47');
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_tiktok_media_files`;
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


LOCK TABLES `hh_tiktok_media_files` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `hh_tiktok_video_processing_jobs`;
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


LOCK TABLES `hh_tiktok_video_processing_jobs` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `housing_advertiser_business_contacts`;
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


LOCK TABLES `housing_advertiser_business_contacts` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `housing_advertisers`;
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


LOCK TABLES `housing_advertisers` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `housing_discovery_jobs`;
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


LOCK TABLES `housing_discovery_jobs` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `housing_export_reports`;
CREATE TABLE `housing_export_reports` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `report_type` varchar(60) DEFAULT NULL,
  `file_path` varchar(500) DEFAULT NULL,
  `row_count` int(11) DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


LOCK TABLES `housing_export_reports` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `housing_property_leads`;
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


LOCK TABLES `housing_property_leads` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `housing_source_records`;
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


LOCK TABLES `housing_source_records` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `housing_verifications`;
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


LOCK TABLES `housing_verifications` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `landlord_preference_education_level`;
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


LOCK TABLES `landlord_preference_education_level` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `landlord_preference_employment_type`;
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


LOCK TABLES `landlord_preference_employment_type` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `landlord_preference_marital_status`;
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


LOCK TABLES `landlord_preference_marital_status` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `landlord_preferences`;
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


LOCK TABLES `landlord_preferences` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `landlord_profiles`;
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


LOCK TABLES `landlord_profiles` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `llm_configuration_audits`;
CREATE TABLE `llm_configuration_audits` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `action` varchar(60) DEFAULT NULL,
  `detail` varchar(1000) DEFAULT NULL,
  `actor` bigint(20) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_llm_audit_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


LOCK TABLES `llm_configuration_audits` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `llm_provider_configurations`;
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


LOCK TABLES `llm_provider_configurations` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `llm_usage_logs`;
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


LOCK TABLES `llm_usage_logs` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `locations`;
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


LOCK TABLES `locations` WRITE;
INSERT INTO `locations` VALUES (1,'Lagos','Lagos','Lagos','Nigeria',NULL,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(2,'Abuja','Abuja','FCT','Nigeria',NULL,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(3,'Ibadan','Ibadan','Oyo','Nigeria',NULL,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(4,'Port Harcourt','Port Harcourt','Rivers','Nigeria',NULL,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(5,'Benin City','Benin City','Edo','Nigeria',NULL,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(6,'Lekki','Lekki','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(7,'Ikoyi','Ikoyi','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(8,'Victoria Island','Victoria Island','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(9,'Yaba','Yaba','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(10,'Ikeja','Ikeja','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(11,'Surulere','Surulere','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(12,'Apapa','Apapa','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(13,'Ojuelegba','Ojuelegba','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(14,'Mushin','Mushin','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(15,'Oshodi','Oshodi','Lagos','Nigeria',1,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(16,'Lekki Phase 1','Lekki','Lagos','Nigeria',6,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(17,'Lekki Phase 2','Lekki','Lagos','Nigeria',6,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(18,'Lekki Peninsula','Lekki','Lagos','Nigeria',6,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(19,'Gwagwalada','Gwagwalada','FCT','Nigeria',2,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(20,'Kuje','Kuje','FCT','Nigeria',2,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(21,'Bwari','Bwari','FCT','Nigeria',2,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(22,'Asokoro','Asokoro','FCT','Nigeria',2,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(23,'Maitama','Maitama','FCT','Nigeria',2,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(24,'Wuse 2','Wuse 2','FCT','Nigeria',2,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(25,'Bodija','Bodija','Oyo','Nigeria',3,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(26,'Iwo Road','Iwo Road','Oyo','Nigeria',3,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(27,'Dugbe','Dugbe','Oyo','Nigeria',3,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(28,'Ring Road','Ring Road','Oyo','Nigeria',3,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(29,'GRA','GRA','Rivers','Nigeria',4,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(30,'D-Line','D-Line','Rivers','Nigeria',4,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(31,'Oil Mill','Oil Mill','Rivers','Nigeria',4,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49'),(32,'Trans Amadi','Trans Amadi','Rivers','Nigeria',4,NULL,NULL,1,'2026-10-30 11:42:49','2026-10-30 11:42:49');
UNLOCK TABLES;


DROP TABLE IF EXISTS `login_attempts`;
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


LOCK TABLES `login_attempts` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `messages`;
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


LOCK TABLES `messages` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `notification_logs`;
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


LOCK TABLES `notification_logs` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `notification_preferences`;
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


LOCK TABLES `notification_preferences` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `notification_templates`;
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


LOCK TABLES `notification_templates` WRITE;
INSERT INTO `notification_templates` VALUES (1,'MATCH_CREATED','Match Created Notification','en','WHATSAPP',NULL,'Ã°Å¸Å½â€° Great news! You have a new match for {{property_title}}. Open HouseHunt to start chatting!','[\"property_title\"]',1,1,'2026-10-30 11:42:44','2026-10-30 11:42:44'),(2,'NEW_MESSAGE','New Message Notification','en','WHATSAPP',NULL,'Ã°Å¸â€™Â¬ You have a new message from {{sender_name}} about {{property_title}}.','[\"sender_name\", \"property_title\"]',1,1,'2026-10-30 11:42:44','2026-10-30 11:42:44'),(3,'APPLICATION_RECEIVED','Application Received','en','WHATSAPP',NULL,'Ã°Å¸â€œÂ New application received for {{property_title}} from {{tenant_name}}.','[\"property_title\", \"tenant_name\"]',1,1,'2026-10-30 11:42:44','2026-10-30 11:42:44'),(4,'MATCH_EXPIRING','Match Expiring Warning','en','WHATSAPP',NULL,'Ã¢ÂÂ° Your match for {{property_title}} expires in {{days_left}} days. Take action now!','[\"property_title\", \"days_left\"]',1,1,'2026-10-30 11:42:44','2026-10-30 11:42:44');
UNLOCK TABLES;


DROP TABLE IF EXISTS `properties`;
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


LOCK TABLES `properties` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `property_agents`;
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


LOCK TABLES `property_agents` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `property_alerts`;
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


LOCK TABLES `property_alerts` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `property_amenities`;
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


LOCK TABLES `property_amenities` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `property_applications`;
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


LOCK TABLES `property_applications` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `property_images`;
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


LOCK TABLES `property_images` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `property_likes`;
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


LOCK TABLES `property_likes` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `property_locations`;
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


LOCK TABLES `property_locations` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `property_match_notifications`;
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


LOCK TABLES `property_match_notifications` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `property_matches`;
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


LOCK TABLES `property_matches` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `property_matching_criteria`;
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


LOCK TABLES `property_matching_criteria` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `property_reviews`;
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


LOCK TABLES `property_reviews` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `query_performance_log`;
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


LOCK TABLES `query_performance_log` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `retainer_payments`;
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


LOCK TABLES `retainer_payments` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `saved_searches`;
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


LOCK TABLES `saved_searches` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `social_account_connections`;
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


LOCK TABLES `social_account_connections` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `social_ingestion_jobs`;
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


LOCK TABLES `social_ingestion_jobs` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `social_profiles`;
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


LOCK TABLES `social_profiles` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `subscription_plans`;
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


LOCK TABLES `subscription_plans` WRITE;
INSERT INTO `subscription_plans` VALUES (1,'FREE','Free Plan','Basic access with limited swipes',0.00,'USD',30,7,'{\"swipes\": 7, \"features\": [\"basic_matching\"]}',1,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(2,'BASIC','Basic Plan','Unlimited swipes for 30 days',9.99,'USD',30,-1,'{\"swipes\": -1, \"features\": [\"unlimited_swipes\", \"priority_visibility\"]}',1,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(3,'PREMIUM','Premium Plan','Unlimited swipes with premium features',19.99,'USD',30,-1,'{\"swipes\": -1, \"features\": [\"unlimited_swipes\", \"priority_visibility\", \"advanced_filters\", \"read_receipts\"]}',1,'2026-10-30 11:42:46','2026-10-30 11:42:46');
UNLOCK TABLES;


DROP TABLE IF EXISTS `subscriptions`;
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


LOCK TABLES `subscriptions` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `swipe_actions`;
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


LOCK TABLES `swipe_actions` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `swipe_matches`;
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


LOCK TABLES `swipe_matches` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `swipe_queue_cache`;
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


LOCK TABLES `swipe_queue_cache` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `swipe_tracking`;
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


LOCK TABLES `swipe_tracking` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `system_config`;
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


LOCK TABLES `system_config` WRITE;
INSERT INTO `system_config` VALUES (1,'re_swipe_allowed_after_hours','24','Hours before a user can re-swipe on the same property/tenant combination',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(2,'query.timeout.ms','5000','Default query timeout in milliseconds',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(3,'query.timeout.critical.ms','10000','Critical path query timeout in milliseconds',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(4,'swipe.queue.batch.size','50','Number of tenants to load in swipe queue',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(5,'match.expiration.days','30','Days before match expires',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(6,'max.matches.per.property','10','Maximum active matches per property',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(7,'performance.slow_query_threshold_ms','1000','Threshold in ms to log slow queries',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(8,'performance.enable_query_logging','true','Enable/disable query performance logging',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46'),(9,'performance.log_sample_rate','0.1','Sample rate for query logging (0.1 = 10%)',1,NULL,'2026-10-30 11:42:46','2026-10-30 11:42:46');
UNLOCK TABLES;


DROP TABLE IF EXISTS `tenant_preferred_locations`;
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


LOCK TABLES `tenant_preferred_locations` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `tenant_profile_summary`;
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


LOCK TABLES `tenant_profile_summary` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `tenant_profiles`;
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


LOCK TABLES `tenant_profiles` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `tenant_prospect_activities`;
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


LOCK TABLES `tenant_prospect_activities` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `tenant_prospect_exports`;
CREATE TABLE `tenant_prospect_exports` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `report_type` varchar(60) DEFAULT NULL,
  `file_path` varchar(500) DEFAULT NULL,
  `row_count` int(11) DEFAULT NULL,
  `created_by` bigint(20) DEFAULT NULL,
  `created_at` datetime NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


LOCK TABLES `tenant_prospect_exports` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `tenant_prospects`;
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


LOCK TABLES `tenant_prospects` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `tenant_response_times`;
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


LOCK TABLES `tenant_response_times` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `tenant_verification_documents`;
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


LOCK TABLES `tenant_verification_documents` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `user_notification_preferences`;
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


LOCK TABLES `user_notification_preferences` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `user_sessions`;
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


LOCK TABLES `user_sessions` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `users`;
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


LOCK TABLES `users` WRITE;
INSERT INTO `users` VALUES (1,'admin@househunt.ng','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','ADMIN','LOCAL',NULL,NULL,NULL,1,0,0,NULL,NULL,NULL,0,0,NULL,NULL,1,0,NULL,'2026-10-30 11:42:49','2026-10-30 11:48:09'),(2,'landlord1@househunt.ng','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','LANDLORD','LOCAL',NULL,NULL,NULL,1,0,0,NULL,NULL,NULL,0,0,NULL,NULL,1,0,NULL,'2026-10-30 11:42:49','2026-10-30 11:48:09'),(3,'tenant1@househunt.ng','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','TENANT','LOCAL',NULL,NULL,NULL,1,0,0,NULL,NULL,NULL,0,0,NULL,NULL,1,0,NULL,'2026-10-30 11:42:49','2026-10-30 11:48:09');
UNLOCK TABLES;


SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
SET character_set_client = @saved_cs_client;


SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
SET character_set_client = @saved_cs_client;


SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
SET character_set_client = @saved_cs_client;


SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
SET character_set_client = @saved_cs_client;


SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
SET character_set_client = @saved_cs_client;


SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
SET character_set_client = @saved_cs_client;


SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
SET character_set_client = @saved_cs_client;


SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
SET character_set_client = @saved_cs_client;


SET @saved_cs_client     = @@character_set_client;
SET character_set_client = utf8;
SET character_set_client = @saved_cs_client;


DROP TABLE IF EXISTS `viewing_registrations`;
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


LOCK TABLES `viewing_registrations` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `viewing_sessions`;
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


LOCK TABLES `viewing_sessions` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `whatsapp_contacts`;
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


LOCK TABLES `whatsapp_contacts` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `whatsapp_credentials`;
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


LOCK TABLES `whatsapp_credentials` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `whatsapp_message_templates`;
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


LOCK TABLES `whatsapp_message_templates` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `whatsapp_notification_queue`;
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


LOCK TABLES `whatsapp_notification_queue` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `whatsapp_notifications`;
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


LOCK TABLES `whatsapp_notifications` WRITE;
UNLOCK TABLES;


DROP TABLE IF EXISTS `whatsapp_webhook_events`;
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


LOCK TABLES `whatsapp_webhook_events` WRITE;
UNLOCK TABLES;
SET FOREIGN_KEY_CHECKS=1;

