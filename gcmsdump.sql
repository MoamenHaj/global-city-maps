CREATE DATABASE  IF NOT EXISTS `gcm` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;
USE `gcm`;
-- MySQL dump 10.13  Distrib 8.0.44, for Win64 (x86_64)
--
-- Host: localhost    Database: gcm
-- ------------------------------------------------------
-- Server version	8.0.44

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `app_user`
--

DROP TABLE IF EXISTS `app_user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `app_user` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `phone` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `password_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `last_login_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `app_user`
--

LOCK TABLES `app_user` WRITE;
/*!40000 ALTER TABLE `app_user` DISABLE KEYS */;
INSERT INTO `app_user` VALUES (1,'Snow','moamen20020@yahoo.com','0584212002','Moamen3119','CUSTOMER',1,'2025-12-20 16:15:01',NULL),(2,'worker_user','moamenhajyousef@gmail.com','','Moamen3119','CONTENT_MANAGER',1,'2025-12-20 17:19:29',NULL),(4,'Manager_user','moamenhajyousef9@gmail.com','','Moamen3119','ADMIN',1,'2025-12-20 17:20:34',NULL);
/*!40000 ALTER TABLE `app_user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `city`
--

DROP TABLE IF EXISTS `city`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `city` (
  `city_id` bigint NOT NULL AUTO_INCREMENT,
  `city_name` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `city_desc` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `map_count` int DEFAULT NULL,
  `price` double DEFAULT NULL,
  PRIMARY KEY (`city_id`),
  UNIQUE KEY `city_name` (`city_name`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `city`
--

LOCK TABLES `city` WRITE;
/*!40000 ALTER TABLE `city` DISABLE KEYS */;
INSERT INTO `city` VALUES (1,'Jerusalem','Historic city with diverse landmarks','2025-12-20 10:51:54',NULL,NULL),(2,'Tel Aviv','Coastal city, nightlife and tech','2025-12-20 10:51:54',NULL,NULL),(3,'Haifa','Port city and gardens','2025-12-20 10:51:54',NULL,NULL),(7,'beersheba\'s','New City','2025-12-24 15:16:07',NULL,NULL),(8,'Eilat','New City','2025-12-25 09:40:15',NULL,NULL),(9,'test','No Description','2025-12-25 19:56:31',NULL,NULL),(10,'test00','No Description','2025-12-26 10:49:56',NULL,NULL),(14,'testing91','Pending Description','2025-12-27 13:17:52',NULL,NULL),(15,'test100','Pending Description','2025-12-27 15:25:19',NULL,NULL),(16,'SnowyTheCat','its the best cat the history knew before ','2025-12-27 19:34:24',NULL,NULL);
/*!40000 ALTER TABLE `city` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `city_map`
--

DROP TABLE IF EXISTS `city_map`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `city_map` (
  `map_id` bigint NOT NULL AUTO_INCREMENT,
  `city_id` bigint NOT NULL,
  `map_title` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `short_desc` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`map_id`),
  KEY `idx_map_city` (`city_id`),
  CONSTRAINT `fk_map_city` FOREIGN KEY (`city_id`) REFERENCES `city` (`city_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `city_map`
--

LOCK TABLES `city_map` WRITE;
/*!40000 ALTER TABLE `city_map` DISABLE KEYS */;
INSERT INTO `city_map` VALUES (1,1,'Old City Map','Gates, quarters, major sites',1,'2025-12-20 10:51:54'),(2,1,'Downtown Map','Markets and central streets',1,'2025-12-20 10:51:54'),(3,2,'Beach Line','Main beaches and promenade',1,'2025-12-20 10:51:54'),(4,2,'City Center','Shopping streets and squares',1,'2025-12-20 10:51:54'),(5,3,'Carmel Area','Viewpoints and hiking routes',1,'2025-12-20 10:51:54'),(8,7,'General Map','Map Description',1,'2025-12-24 13:25:39');
/*!40000 ALTER TABLE `city_map` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `city_pricing`
--

DROP TABLE IF EXISTS `city_pricing`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `city_pricing` (
  `city_id` bigint NOT NULL,
  `purchase_type` enum('ONE_TIME','SUBSCRIPTION') COLLATE utf8mb4_unicode_ci NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `currency` char(3) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ILS',
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`city_id`,`purchase_type`),
  CONSTRAINT `fk_price_city` FOREIGN KEY (`city_id`) REFERENCES `city` (`city_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `city_pricing_chk_1` CHECK ((`price` >= 0))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `city_pricing`
--

LOCK TABLES `city_pricing` WRITE;
/*!40000 ALTER TABLE `city_pricing` DISABLE KEYS */;
INSERT INTO `city_pricing` VALUES (1,'ONE_TIME',39.90,'ILS','2025-12-20 10:51:54'),(2,'ONE_TIME',64.00,'ILS','2025-12-21 17:05:20'),(3,'ONE_TIME',29.90,'ILS','2025-12-20 10:51:54');
/*!40000 ALTER TABLE `city_pricing` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `customer_city_access`
--

DROP TABLE IF EXISTS `customer_city_access`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customer_city_access` (
  `access_id` bigint NOT NULL AUTO_INCREMENT,
  `customer_id` bigint NOT NULL,
  `city_id` bigint NOT NULL,
  `purchase_type` enum('ONE_TIME','SUBSCRIPTION') COLLATE utf8mb4_unicode_ci NOT NULL,
  `start_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `end_at` datetime DEFAULT NULL,
  `price_paid` decimal(10,2) NOT NULL,
  `currency` char(3) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ILS',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`access_id`),
  KEY `idx_access_customer` (`customer_id`),
  KEY `idx_access_city` (`city_id`),
  CONSTRAINT `fk_access_city` FOREIGN KEY (`city_id`) REFERENCES `city` (`city_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_access_customer` FOREIGN KEY (`customer_id`) REFERENCES `app_user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customer_city_access`
--

LOCK TABLES `customer_city_access` WRITE;
/*!40000 ALTER TABLE `customer_city_access` DISABLE KEYS */;
/*!40000 ALTER TABLE `customer_city_access` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `customer_profile`
--

DROP TABLE IF EXISTS `customer_profile`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `customer_profile` (
  `user_id` bigint NOT NULL,
  `first_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `last_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`user_id`),
  CONSTRAINT `fk_customer_user` FOREIGN KEY (`user_id`) REFERENCES `app_user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `customer_profile`
--

LOCK TABLES `customer_profile` WRITE;
/*!40000 ALTER TABLE `customer_profile` DISABLE KEYS */;
INSERT INTO `customer_profile` VALUES (1,'moamen','haj'),(2,'worker','user'),(4,'Manager','user');
/*!40000 ALTER TABLE `customer_profile` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `map`
--

DROP TABLE IF EXISTS `map`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `map` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `provider` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `zoom` int DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `map`
--

LOCK TABLES `map` WRITE;
/*!40000 ALTER TABLE `map` DISABLE KEYS */;
INSERT INTO `map` VALUES (1,'Google',10);
/*!40000 ALTER TABLE `map` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `map_version`
--

DROP TABLE IF EXISTS `map_version`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `map_version` (
  `version_id` bigint NOT NULL AUTO_INCREMENT,
  `map_id` bigint NOT NULL,
  `version_no` int NOT NULL,
  `released_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `notes` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`version_id`),
  UNIQUE KEY `uq_map_version` (`map_id`,`version_no`),
  CONSTRAINT `fk_version_map` FOREIGN KEY (`map_id`) REFERENCES `city_map` (`map_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `map_version`
--

LOCK TABLES `map_version` WRITE;
/*!40000 ALTER TABLE `map_version` DISABLE KEYS */;
/*!40000 ALTER TABLE `map_version` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `modification_request`
--

DROP TABLE IF EXISTS `modification_request`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `modification_request` (
  `request_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `related_entity` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `related_id` bigint DEFAULT NULL,
  `change_type` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `new_data_json` longtext COLLATE utf8mb4_unicode_ci,
  `status` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `request_date` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`request_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `modification_request_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `app_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=191 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `modification_request`
--

LOCK TABLES `modification_request` WRITE;
/*!40000 ALTER TABLE `modification_request` DISABLE KEYS */;
INSERT INTO `modification_request` VALUES (161,1,'POI',NULL,'CREATE','rO0ABXNyABlvcmcuZ2NtLmNvbW1vbi5kdG8uUG9pRHRvhbPRIrdiBKUCAAdEAANsYXREAANsbmdJAApvcmRlckluZGV4TAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wAC2Rlc2NyaXB0aW9udAASTGphdmEvbGFuZy9TdHJpbmc7TAAEbmFtZXEAfgACTAAFcG9pSWRxAH4AAXhwQEBhdY4hllNAQYJ++dsi0QAAAABzcgAOamF2YS5sYW5nLkxvbmc7i+SQzI8j3wIAAUoABXZhbHVleHIAEGphdmEubGFuZy5OdW1iZXKGrJUdC5TgiwIAAHhwAAAAAAAAAAN0AAZoYWlmYQl0AAhoYWlmYXVuaXNxAH4ABAAAAAAAAAAA','APPROVED','2025-12-27 10:52:21'),(162,4,'TOUR',18,'UPDATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uVG91ckR0b0IALqEWghLvAgAJWgALaXNQdXJjaGFzZWREAAVwcmljZUwABmNpdHlJZHQAEExqYXZhL2xhbmcvTG9uZztMAAtkZXNjcmlwdGlvbnQAEkxqYXZhL2xhbmcvU3RyaW5nO0wACGR1cmF0aW9ucQB+AAJMAAZwb2lJZHN0ABBMamF2YS91dGlsL0xpc3Q7TAAIcG9pTmFtZXNxAH4AA0wABnRvdXJJZHEAfgABTAAIdG91ck5hbWVxAH4AAnhwAEAcAAAAAAAAc3IADmphdmEubGFuZy5Mb25nO4vkkMyPI98CAAFKAAV2YWx1ZXhyABBqYXZhLmxhbmcuTnVtYmVyhqyVHQuU4IsCAAB4cAAAAAAAAAADdACyQSBuYXR1cmUtZm9jdXNlZCB0b3VyIGluIHRoZSBDYXJtZWwgYXJlYSwgYmxlbmRpbmcgZ3JlZW4gdHJhaWxzLCBzY2VuaWMgbG9va291dHMsIGFuZCBxdWlldCB1cmJhbiBuYXR1cmUgcGF0aHMuIElkZWFsIGZvciBzaG93Y2FzaW5nIEhhaWZh4oCZcyBiYWxhbmNlIGJldHdlZW4gY2l0eSBhbmQgbGFuZHNjYXBlLnQAAjJoc3IAE2phdmEudXRpbC5BcnJheUxpc3R4gdIdmcdhnQMAAUkABHNpemV4cAAAAAB3BAAAAAB4c3EAfgAKAAAAAHcEAAAAAHhzcQB+AAUAAAAAAAAAEnQAE0Nhcm1lbCBOYXR1cmUgVHJhaWw=','APPROVED','2025-12-27 10:52:59'),(163,4,'TOUR',23,'UPDATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uVG91ckR0b0IALqEWghLvAgAJWgALaXNQdXJjaGFzZWREAAVwcmljZUwABmNpdHlJZHQAEExqYXZhL2xhbmcvTG9uZztMAAtkZXNjcmlwdGlvbnQAEkxqYXZhL2xhbmcvU3RyaW5nO0wACGR1cmF0aW9ucQB+AAJMAAZwb2lJZHN0ABBMamF2YS91dGlsL0xpc3Q7TAAIcG9pTmFtZXNxAH4AA0wABnRvdXJJZHEAfgABTAAIdG91ck5hbWVxAH4AAnhwAEAgAAAAAAAAc3IADmphdmEubGFuZy5Mb25nO4vkkMyPI98CAAFKAAV2YWx1ZXhyABBqYXZhLmxhbmcuTnVtYmVyhqyVHQuU4IsCAAB4cAAAAAAAAAACdAC8QSByZWxheGVkIGNvYXN0YWwgdG91ciBmb2xsb3dpbmcgVGVsIEF2aXbigJlzIGZhbW91cyBzaG9yZWxpbmUuIFRoZSByb3V0ZSBwYXNzZXMgcG9wdWxhciBiZWFjaGVzLCBwcm9tZW5hZGVzLCBhbmQgcGFya3MsIGNhcHR1cmluZyB0aGUgY2l0eeKAmXMgdmlicmFudCBzZWFzaWRlIGN1bHR1cmUgYW5kIG9wZW4gYXRtb3NwaGVyZS50AAIyaHNyABNqYXZhLnV0aWwuQXJyYXlMaXN0eIHSHZnHYZ0DAAFJAARzaXpleHAAAAAAdwQAAAAAeHNxAH4ACgAAAAB3BAAAAAB4c3EAfgAFAAAAAAAAABd0ABRUZWwgQXZpdiBCZWFjaCBWaWJlcw==','APPROVED','2025-12-27 10:57:38'),(164,4,'TOUR',23,'UPDATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uVG91ckR0b0IALqEWghLvAgAJWgALaXNQdXJjaGFzZWREAAVwcmljZUwABmNpdHlJZHQAEExqYXZhL2xhbmcvTG9uZztMAAtkZXNjcmlwdGlvbnQAEkxqYXZhL2xhbmcvU3RyaW5nO0wACGR1cmF0aW9ucQB+AAJMAAZwb2lJZHN0ABBMamF2YS91dGlsL0xpc3Q7TAAIcG9pTmFtZXNxAH4AA0wABnRvdXJJZHEAfgABTAAIdG91ck5hbWVxAH4AAnhwAEAgAAAAAAAAc3IADmphdmEubGFuZy5Mb25nO4vkkMyPI98CAAFKAAV2YWx1ZXhyABBqYXZhLmxhbmcuTnVtYmVyhqyVHQuU4IsCAAB4cAAAAAAAAAACdAC8QSByZWxheGVkIGNvYXN0YWwgdG91ciBmb2xsb3dpbmcgVGVsIEF2aXbigJlzIGZhbW91cyBzaG9yZWxpbmUuIFRoZSByb3V0ZSBwYXNzZXMgcG9wdWxhciBiZWFjaGVzLCBwcm9tZW5hZGVzLCBhbmQgcGFya3MsIGNhcHR1cmluZyB0aGUgY2l0eeKAmXMgdmlicmFudCBzZWFzaWRlIGN1bHR1cmUgYW5kIG9wZW4gYXRtb3NwaGVyZS50AAIyaHNyABNqYXZhLnV0aWwuQXJyYXlMaXN0eIHSHZnHYZ0DAAFJAARzaXpleHAAAAAAdwQAAAAAeHNxAH4ACgAAAAB3BAAAAAB4c3EAfgAFAAAAAAAAABd0ABRUZWwgQXZpdiBCZWFjaCBWaWJlcw==','APPROVED','2025-12-27 11:02:25'),(165,1,'CITY',NULL,'CREATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uQ2l0eUR0b/Y6MjCFlOHUAgAGSQAJbWFwc0NvdW50RAAMb25lVGltZVByaWNlTAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wACGNpdHlOYW1ldAASTGphdmEvbGFuZy9TdHJpbmc7TAAIY3VycmVuY3lxAH4AAkwAC2Rlc2NyaXB0aW9ucQB+AAJ4cAAAAAAAAAAAAAAAAHNyAA5qYXZhLmxhbmcuTG9uZzuL5JDMjyPfAgABSgAFdmFsdWV4cgAQamF2YS5sYW5nLk51bWJlcoaslR0LlOCLAgAAeHAAAAAAAAAAAHQACXRlc3Rpbmc5MXQAASR0ABNQZW5kaW5nIERlc2NyaXB0aW9u','APPROVED','2025-12-27 11:17:48'),(166,4,'TOUR',0,'UPDATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uVG91ckR0b0IALqEWghLvAgAJWgALaXNQdXJjaGFzZWREAAVwcmljZUwABmNpdHlJZHQAEExqYXZhL2xhbmcvTG9uZztMAAtkZXNjcmlwdGlvbnQAEkxqYXZhL2xhbmcvU3RyaW5nO0wACGR1cmF0aW9ucQB+AAJMAAZwb2lJZHN0ABBMamF2YS91dGlsL0xpc3Q7TAAIcG9pTmFtZXNxAH4AA0wABnRvdXJJZHEAfgABTAAIdG91ck5hbWVxAH4AAnhwAEAAAAAAAAAAc3IADmphdmEubGFuZy5Mb25nO4vkkMyPI98CAAFKAAV2YWx1ZXhyABBqYXZhLmxhbmcuTnVtYmVyhqyVHQuU4IsCAAB4cAAAAAAAAAAOdAAEZmRzYXQAATNzcgATamF2YS51dGlsLkFycmF5TGlzdHiB0h2Zx2GdAwABSQAEc2l6ZXhwAAAAAHcEAAAAAHhzcQB+AAoAAAAAdwQAAAAAeHNxAH4ABQAAAAAAAAAAdAADZHNh','REJECTED','2025-12-27 11:22:22'),(167,1,'POI',NULL,'CREATE','rO0ABXNyABlvcmcuZ2NtLmNvbW1vbi5kdG8uUG9pRHRvhbPRIrdiBKUCAAdEAANsYXREAANsbmdJAApvcmRlckluZGV4TAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wAC2Rlc2NyaXB0aW9udAASTGphdmEvbGFuZy9TdHJpbmc7TAAEbmFtZXEAfgACTAAFcG9pSWRxAH4AAXhwQEBhdY4hllNAQYJ++dsi0QAAAABzcgAOamF2YS5sYW5nLkxvbmc7i+SQzI8j3wIAAUoABXZhbHVleHIAEGphdmEubGFuZy5OdW1iZXKGrJUdC5TgiwIAAHhwAAAAAAAAAA50AAV0ZXN0CXQACGhhaWZhdW5pc3EAfgAEAAAAAAAAAAA=','APPROVED','2025-12-27 11:30:25'),(168,4,'TOUR',0,'UPDATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uVG91ckR0b0IALqEWghLvAgAJWgALaXNQdXJjaGFzZWREAAVwcmljZUwABmNpdHlJZHQAEExqYXZhL2xhbmcvTG9uZztMAAtkZXNjcmlwdGlvbnQAEkxqYXZhL2xhbmcvU3RyaW5nO0wACGR1cmF0aW9ucQB+AAJMAAZwb2lJZHN0ABBMamF2YS91dGlsL0xpc3Q7TAAIcG9pTmFtZXNxAH4AA0wABnRvdXJJZHEAfgABTAAIdG91ck5hbWVxAH4AAnhwAEA0AAAAAAAAc3IADmphdmEubGFuZy5Mb25nO4vkkMyPI98CAAFKAAV2YWx1ZXhyABBqYXZhLmxhbmcuTnVtYmVyhqyVHQuU4IsCAAB4cAAAAAAAAAAOdAAFdGVzdAl0AAE0c3IAE2phdmEudXRpbC5BcnJheUxpc3R4gdIdmcdhnQMAAUkABHNpemV4cAAAAAF3BAAAAAFzcQB+AAUAAAAAAAAADXhzcQB+AAoAAAAAdwQAAAAAeHNxAH4ABQAAAAAAAAAAdAADdW5p','REJECTED','2025-12-27 11:31:30'),(169,1,'CITY',NULL,'CREATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uQ2l0eUR0b/Y6MjCFlOHUAgAGSQAJbWFwc0NvdW50RAAMb25lVGltZVByaWNlTAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wACGNpdHlOYW1ldAASTGphdmEvbGFuZy9TdHJpbmc7TAAIY3VycmVuY3lxAH4AAkwAC2Rlc2NyaXB0aW9ucQB+AAJ4cAAAAAAAAAAAAAAAAHNyAA5qYXZhLmxhbmcuTG9uZzuL5JDMjyPfAgABSgAFdmFsdWV4cgAQamF2YS5sYW5nLk51bWJlcoaslR0LlOCLAgAAeHAAAAAAAAAAAHQAB3Rlc3QxMDB0AAEkdAATUGVuZGluZyBEZXNjcmlwdGlvbg==','APPROVED','2025-12-27 13:25:14'),(170,4,'TOUR',NULL,'CREATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uVG91ckR0b0PAs1T31I6UAgAJWgALaXNQdXJjaGFzZWREAAVwcmljZUwABmNpdHlJZHQAEExqYXZhL2xhbmcvTG9uZztMAAtkZXNjcmlwdGlvbnQAEkxqYXZhL2xhbmcvU3RyaW5nO0wACGR1cmF0aW9ucQB+AAJMAAZwb2lJZHN0ABBMamF2YS91dGlsL0xpc3Q7TAAIcG9pTmFtZXNxAH4AA0wABnRvdXJJZHEAfgABTAAIdG91ck5hbWVxAH4AAnhwAEA3AAAAAAAAc3IADmphdmEubGFuZy5Mb25nO4vkkMyPI98CAAFKAAV2YWx1ZXhyABBqYXZhLmxhbmcuTnVtYmVyhqyVHQuU4IsCAAB4cAAAAAAAAAAPdAAIdGVzdDI1MAl0AAE0c3IAE2phdmEudXRpbC5BcnJheUxpc3R4gdIdmcdhnQMAAUkABHNpemV4cAAAAAB3BAAAAAB4c3EAfgAKAAAAAHcEAAAAAHhzcQB+AAUAAAAAAAAAAHQAB3Rlc3QyNTA=','APPROVED','2025-12-27 13:25:42'),(171,1,'POI',NULL,'CREATE','rO0ABXNyABlvcmcuZ2NtLmNvbW1vbi5kdG8uUG9pRHRvhbPRIrdiBKUCAAdEAANsYXREAANsbmdJAApvcmRlckluZGV4TAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wAC2Rlc2NyaXB0aW9udAASTGphdmEvbGFuZy9TdHJpbmc7TAAEbmFtZXEAfgACTAAFcG9pSWRxAH4AAXhwQEBp++dsi0RAQX2yLQ5WBAAAAABzcgAOamF2YS5sYW5nLkxvbmc7i+SQzI8j3wIAAUoABXZhbHVleHIAEGphdmEubGFuZy5OdW1iZXKGrJUdC5TgiwIAAHhwAAAAAAAAAA90AAh0ZXN0MzkwCXQAB3Rlc3QzOTBzcQB+AAQAAAAAAAAAAA==','APPROVED','2025-12-27 13:26:45'),(172,4,'TOUR',30,'UPDATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uVG91ckR0b0PAs1T31I6UAgAJWgALaXNQdXJjaGFzZWREAAVwcmljZUwABmNpdHlJZHQAEExqYXZhL2xhbmcvTG9uZztMAAtkZXNjcmlwdGlvbnQAEkxqYXZhL2xhbmcvU3RyaW5nO0wACGR1cmF0aW9ucQB+AAJMAAZwb2lJZHN0ABBMamF2YS91dGlsL0xpc3Q7TAAIcG9pTmFtZXNxAH4AA0wABnRvdXJJZHEAfgABTAAIdG91ck5hbWVxAH4AAnhwAEA3AAAAAAAAc3IADmphdmEubGFuZy5Mb25nO4vkkMyPI98CAAFKAAV2YWx1ZXhyABBqYXZhLmxhbmcuTnVtYmVyhqyVHQuU4IsCAAB4cAAAAAAAAAAPdAAIdGVzdDI1MAl0AAIyaHNyABNqYXZhLnV0aWwuQXJyYXlMaXN0eIHSHZnHYZ0DAAFJAARzaXpleHAAAAABdwQAAAABc3EAfgAFAAAAAAAAAA54c3EAfgAKAAAAAHcEAAAAAHhzcQB+AAUAAAAAAAAAHnQAB3Rlc3QyNTA=','APPROVED','2025-12-27 13:27:57'),(173,1,'POI',NULL,'CREATE','rO0ABXNyABlvcmcuZ2NtLmNvbW1vbi5kdG8uUG9pRHRvhbPRIrdiBKUCAAdEAANsYXREAANsbmdJAApvcmRlckluZGV4TAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wAC2Rlc2NyaXB0aW9udAASTGphdmEvbGFuZy9TdHJpbmc7TAAEbmFtZXEAfgACTAAFcG9pSWRxAH4AAXhwQEBhR64UeuFAQYKPXCj1wwAAAABzcgAOamF2YS5sYW5nLkxvbmc7i+SQzI8j3wIAAUoABXZhbHVleHIAEGphdmEubGFuZy5OdW1iZXKGrJUdC5TgiwIAAHhwAAAAAAAAAA90AAh0ZXN0MzkwCXQAB3Rlc3QzOTBzcQB+AAQAAAAAAAAAAA==','APPROVED','2025-12-27 13:32:02'),(174,1,'POI',NULL,'CREATE','rO0ABXNyABlvcmcuZ2NtLmNvbW1vbi5kdG8uUG9pRHRvhbPRIrdiBKUCAAdEAANsYXREAANsbmdJAApvcmRlckluZGV4TAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wAC2Rlc2NyaXB0aW9udAASTGphdmEvbGFuZy9TdHJpbmc7TAAEbmFtZXEAfgACTAAFcG9pSWRxAH4AAXhwQEBhR64UeuFAQYKPXCj1wwAAAABzcgAOamF2YS5sYW5nLkxvbmc7i+SQzI8j3wIAAUoABXZhbHVleHIAEGphdmEubGFuZy5OdW1iZXKGrJUdC5TgiwIAAHhwAAAAAAAAAA90AAh0ZXN0MzkwCXQAB3Rlc3QzOTBzcQB+AAQAAAAAAAAAAA==','APPROVED','2025-12-27 13:33:01'),(175,4,'POI',14,'DELETE','Request to delete POI: test390','REJECTED','2025-12-27 13:40:08'),(176,4,'POI',15,'DELETE','Request to delete POI: test390','APPROVED','2025-12-27 13:40:09'),(177,4,'POI',16,'DELETE','Request to delete POI: test390','APPROVED','2025-12-27 13:40:58'),(178,1,'POI',14,'UPDATE','rO0ABXNyABlvcmcuZ2NtLmNvbW1vbi5kdG8uUG9pRHRvhbPRIrdiBKUCAAdEAANsYXREAANsbmdJAApvcmRlckluZGV4TAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wAC2Rlc2NyaXB0aW9udAASTGphdmEvbGFuZy9TdHJpbmc7TAAEbmFtZXEAfgACTAAFcG9pSWRxAH4AAXhwQEAGZmZmZmZAQYKPXCj1wwAAAABzcgAOamF2YS5sYW5nLkxvbmc7i+SQzI8j3wIAAUoABXZhbHVleHIAEGphdmEubGFuZy5OdW1iZXKGrJUdC5TgiwIAAHhwAAAAAAAAAA90AAh0ZXN0MzkwCXQADXRlc3Rjb21wbGV0ZWRzcQB+AAQAAAAAAAAADg==','APPROVED','2025-12-27 13:42:01'),(179,1,'POI',14,'UPDATE','rO0ABXNyABlvcmcuZ2NtLmNvbW1vbi5kdG8uUG9pRHRvhbPRIrdiBKUCAAdEAANsYXREAANsbmdJAApvcmRlckluZGV4TAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wAC2Rlc2NyaXB0aW9udAASTGphdmEvbGFuZy9TdHJpbmc7TAAEbmFtZXEAfgACTAAFcG9pSWRxAH4AAXhwQEBpDLKV6eJAQX9itq59VgAAAABzcgAOamF2YS5sYW5nLkxvbmc7i+SQzI8j3wIAAUoABXZhbHVleHIAEGphdmEubGFuZy5OdW1iZXKGrJUdC5TgiwIAAHhwAAAAAAAAAA90AAh0ZXN0MzkwCXQADXRlc3Rjb21wbGV0ZWRzcQB+AAQAAAAAAAAADg==','APPROVED','2025-12-27 14:09:40'),(180,1,'POI',14,'UPDATE','rO0ABXNyABlvcmcuZ2NtLmNvbW1vbi5kdG8uUG9pRHRvhbPRIrdiBKUCAAdEAANsYXREAANsbmdJAApvcmRlckluZGV4TAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wAC2Rlc2NyaXB0aW9udAASTGphdmEvbGFuZy9TdHJpbmc7TAAEbmFtZXEAfgACTAAFcG9pSWRxAH4AAXhwQEBpNATqSoxAQX7CJoCdSQAAAABzcgAOamF2YS5sYW5nLkxvbmc7i+SQzI8j3wIAAUoABXZhbHVleHIAEGphdmEubGFuZy5OdW1iZXKGrJUdC5TgiwIAAHhwAAAAAAAAAA90AAh0ZXN0MzkwCXQADXRlc3Rjb21wbGV0ZWRzcQB+AAQAAAAAAAAADg==','APPROVED','2025-12-27 14:11:16'),(181,1,'POI',NULL,'CREATE','rO0ABXNyABlvcmcuZ2NtLmNvbW1vbi5kdG8uUG9pRHRvhbPRIrdiBKUCAAdEAANsYXREAANsbmdJAApvcmRlckluZGV4TAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wAC2Rlc2NyaXB0aW9udAASTGphdmEvbGFuZy9TdHJpbmc7TAAEbmFtZXEAfgACTAAFcG9pSWRxAH4AAXhwQEBoJAt4A0dAQX41P3ztkQAAAABzcgAOamF2YS5sYW5nLkxvbmc7i+SQzI8j3wIAAUoABXZhbHVleHIAEGphdmEubGFuZy5OdW1iZXKGrJUdC5TgiwIAAHhwAAAAAAAAAA90AAd0ZXN0MzUwdAAHdGVzdDMwMHNxAH4ABAAAAAAAAAAA','APPROVED','2025-12-27 14:13:53'),(182,4,'TOUR',30,'UPDATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uVG91ckR0b0PAs1T31I6UAgAJWgALaXNQdXJjaGFzZWREAAVwcmljZUwABmNpdHlJZHQAEExqYXZhL2xhbmcvTG9uZztMAAtkZXNjcmlwdGlvbnQAEkxqYXZhL2xhbmcvU3RyaW5nO0wACGR1cmF0aW9ucQB+AAJMAAZwb2lJZHN0ABBMamF2YS91dGlsL0xpc3Q7TAAIcG9pTmFtZXNxAH4AA0wABnRvdXJJZHEAfgABTAAIdG91ck5hbWVxAH4AAnhwAEA3AAAAAAAAc3IADmphdmEubGFuZy5Mb25nO4vkkMyPI98CAAFKAAV2YWx1ZXhyABBqYXZhLmxhbmcuTnVtYmVyhqyVHQuU4IsCAAB4cAAAAAAAAAAPdAAIdGVzdDI1MAl0AAIyaHNyABNqYXZhLnV0aWwuQXJyYXlMaXN0eIHSHZnHYZ0DAAFJAARzaXpleHAAAAACdwQAAAACc3EAfgAFAAAAAAAAAA5zcQB+AAUAAAAAAAAAEXhzcQB+AAoAAAAAdwQAAAAAeHNxAH4ABQAAAAAAAAAedAAHdGVzdDI1MA==','REJECTED','2025-12-27 14:14:31'),(183,4,'TOUR',30,'UPDATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uVG91ckR0b0PAs1T31I6UAgAJWgALaXNQdXJjaGFzZWREAAVwcmljZUwABmNpdHlJZHQAEExqYXZhL2xhbmcvTG9uZztMAAtkZXNjcmlwdGlvbnQAEkxqYXZhL2xhbmcvU3RyaW5nO0wACGR1cmF0aW9ucQB+AAJMAAZwb2lJZHN0ABBMamF2YS91dGlsL0xpc3Q7TAAIcG9pTmFtZXNxAH4AA0wABnRvdXJJZHEAfgABTAAIdG91ck5hbWVxAH4AAnhwAEA3AAAAAAAAc3IADmphdmEubGFuZy5Mb25nO4vkkMyPI98CAAFKAAV2YWx1ZXhyABBqYXZhLmxhbmcuTnVtYmVyhqyVHQuU4IsCAAB4cAAAAAAAAAAPdAAIdGVzdDI1MAl0AAIyaHNyABNqYXZhLnV0aWwuQXJyYXlMaXN0eIHSHZnHYZ0DAAFJAARzaXpleHAAAAABdwQAAAABc3EAfgAFAAAAAAAAABF4c3EAfgAKAAAAAHcEAAAAAHhzcQB+AAUAAAAAAAAAHnQAB3Rlc3QyNTA=','REJECTED','2025-12-27 14:15:40'),(184,4,'TOUR',30,'UPDATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uVG91ckR0b0PAs1T31I6UAgAJWgALaXNQdXJjaGFzZWREAAVwcmljZUwABmNpdHlJZHQAEExqYXZhL2xhbmcvTG9uZztMAAtkZXNjcmlwdGlvbnQAEkxqYXZhL2xhbmcvU3RyaW5nO0wACGR1cmF0aW9ucQB+AAJMAAZwb2lJZHN0ABBMamF2YS91dGlsL0xpc3Q7TAAIcG9pTmFtZXNxAH4AA0wABnRvdXJJZHEAfgABTAAIdG91ck5hbWVxAH4AAnhwAEA3AAAAAAAAc3IADmphdmEubGFuZy5Mb25nO4vkkMyPI98CAAFKAAV2YWx1ZXhyABBqYXZhLmxhbmcuTnVtYmVyhqyVHQuU4IsCAAB4cAAAAAAAAAAPdAAIdGVzdDI1MAl0AAIyaHNyABNqYXZhLnV0aWwuQXJyYXlMaXN0eIHSHZnHYZ0DAAFJAARzaXpleHAAAAACdwQAAAACc3EAfgAFAAAAAAAAABFzcQB+AAUAAAAAAAAADnhzcQB+AAoAAAAAdwQAAAAAeHNxAH4ABQAAAAAAAAAedAAHdGVzdDI1MA==','APPROVED','2025-12-27 14:40:59'),(185,1,'CITY',NULL,'CREATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uQ2l0eUR0b/Y6MjCFlOHUAgAGSQAJbWFwc0NvdW50RAAMb25lVGltZVByaWNlTAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wACGNpdHlOYW1ldAASTGphdmEvbGFuZy9TdHJpbmc7TAAIY3VycmVuY3lxAH4AAkwAC2Rlc2NyaXB0aW9ucQB+AAJ4cAAAAAAAAAAAAAAAAHNyAA5qYXZhLmxhbmcuTG9uZzuL5JDMjyPfAgABSgAFdmFsdWV4cgAQamF2YS5sYW5nLk51bWJlcoaslR0LlOCLAgAAeHAAAAAAAAAAAHQAC1Nub3d5VGhlQ2F0dAABJHQAE1BlbmRpbmcgRGVzY3JpcHRpb24=','APPROVED','2025-12-27 17:34:21'),(186,4,'CITY',16,'UPDATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uQ2l0eUR0b/Y6MjCFlOHUAgAGSQAJbWFwc0NvdW50RAAMb25lVGltZVByaWNlTAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wACGNpdHlOYW1ldAASTGphdmEvbGFuZy9TdHJpbmc7TAAIY3VycmVuY3lxAH4AAkwAC2Rlc2NyaXB0aW9ucQB+AAJ4cAAAAAAAAAAAAAAAAHNyAA5qYXZhLmxhbmcuTG9uZzuL5JDMjyPfAgABSgAFdmFsdWV4cgAQamF2YS5sYW5nLk51bWJlcoaslR0LlOCLAgAAeHAAAAAAAAAAEHQAC1Nub3d5VGhlQ2F0dAABJHQAKWl0cyB0aGUgYmVzdCBjYXQgdGhlIGhpc3Rvcnkga25ldyBiZWZvcmUg','APPROVED','2025-12-27 17:35:11'),(187,4,'TOUR',NULL,'CREATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uVG91ckR0b0PAs1T31I6UAgAJWgALaXNQdXJjaGFzZWREAAVwcmljZUwABmNpdHlJZHQAEExqYXZhL2xhbmcvTG9uZztMAAtkZXNjcmlwdGlvbnQAEkxqYXZhL2xhbmcvU3RyaW5nO0wACGR1cmF0aW9ucQB+AAJMAAZwb2lJZHN0ABBMamF2YS91dGlsL0xpc3Q7TAAIcG9pTmFtZXNxAH4AA0wABnRvdXJJZHEAfgABTAAIdG91ck5hbWVxAH4AAnhwAEA5AAAAAAAAc3IADmphdmEubGFuZy5Mb25nO4vkkMyPI98CAAFKAAV2YWx1ZXhyABBqYXZhLmxhbmcuTnVtYmVyhqyVHQuU4IsCAAB4cAAAAAAAAAAQdAAndGVzdGluZyB0aGUgd2hpdGUgY2F0IFBvd2VyCU1lYWFhYWFhYWF3dAABNXNyABNqYXZhLnV0aWwuQXJyYXlMaXN0eIHSHZnHYZ0DAAFJAARzaXpleHAAAAAAdwQAAAAAeHNxAH4ACgAAAAB3BAAAAAB4c3EAfgAFAAAAAAAAAAB0AAh3aGl0ZUNhdA==','APPROVED','2025-12-27 17:35:52'),(188,1,'POI',NULL,'CREATE','rO0ABXNyABlvcmcuZ2NtLmNvbW1vbi5kdG8uUG9pRHRvhbPRIrdiBKUCAAdEAANsYXREAANsbmdJAApvcmRlckluZGV4TAAGY2l0eUlkdAAQTGphdmEvbGFuZy9Mb25nO0wAC2Rlc2NyaXB0aW9udAASTGphdmEvbGFuZy9TdHJpbmc7TAAEbmFtZXEAfgACTAAFcG9pSWRxAH4AAXhwQD2Ow2VE/jdAQXnYraufVgAAAABzcgAOamF2YS5sYW5nLkxvbmc7i+SQzI8j3wIAAUoABXZhbHVleHIAEGphdmEubGFuZy5OdW1iZXKGrJUdC5TgiwIAAHhwAAAAAAAAABB0ADFpdHMgYSBwZXJmZWN0IGNlbnRlciB0ZXN0aW5nIHBldyBtZXcgY2F0IGNhdCBzZXcJdAAIRWlsYXQgMDFzcQB+AAQAAAAAAAAAAA==','APPROVED','2025-12-27 17:38:04'),(189,4,'TOUR',32,'UPDATE','rO0ABXNyABpvcmcuZ2NtLmNvbW1vbi5kdG8uVG91ckR0b0PAs1T31I6UAgAJWgALaXNQdXJjaGFzZWREAAVwcmljZUwABmNpdHlJZHQAEExqYXZhL2xhbmcvTG9uZztMAAtkZXNjcmlwdGlvbnQAEkxqYXZhL2xhbmcvU3RyaW5nO0wACGR1cmF0aW9ucQB+AAJMAAZwb2lJZHN0ABBMamF2YS91dGlsL0xpc3Q7TAAIcG9pTmFtZXNxAH4AA0wABnRvdXJJZHEAfgABTAAIdG91ck5hbWVxAH4AAnhwAEA5AAAAAAAAc3IADmphdmEubGFuZy5Mb25nO4vkkMyPI98CAAFKAAV2YWx1ZXhyABBqYXZhLmxhbmcuTnVtYmVyhqyVHQuU4IsCAAB4cAAAAAAAAAAQdAAndGVzdGluZyB0aGUgd2hpdGUgY2F0IFBvd2VyCU1lYWFhYWFhYWF3dAACMmhzcgATamF2YS51dGlsLkFycmF5TGlzdHiB0h2Zx2GdAwABSQAEc2l6ZXhwAAAAAXcEAAAAAXNxAH4ABQAAAAAAAAASeHNxAH4ACgAAAAB3BAAAAAB4c3EAfgAFAAAAAAAAACB0AAh3aGl0ZUNhdA==','APPROVED','2025-12-27 17:38:27'),(190,4,'TOUR',32,'DELETE','','APPROVED','2025-12-27 17:39:35');
/*!40000 ALTER TABLE `modification_request` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `password_reset_token`
--

DROP TABLE IF EXISTS `password_reset_token`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `password_reset_token` (
  `token_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `token_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `expires_at` datetime NOT NULL,
  `used_at` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`token_id`),
  KEY `idx_token_user` (`user_id`),
  KEY `idx_token_exp` (`expires_at`),
  CONSTRAINT `fk_token_user` FOREIGN KEY (`user_id`) REFERENCES `app_user` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `password_reset_token`
--

LOCK TABLES `password_reset_token` WRITE;
/*!40000 ALTER TABLE `password_reset_token` DISABLE KEYS */;
/*!40000 ALTER TABLE `password_reset_token` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `poi`
--

DROP TABLE IF EXISTS `poi`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `poi` (
  `poi_id` bigint NOT NULL AUTO_INCREMENT,
  `map_id` bigint NOT NULL,
  `category_id` bigint NOT NULL,
  `poi_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `lat` double DEFAULT NULL,
  `lng` double DEFAULT NULL,
  `description` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `is_accessible` tinyint(1) NOT NULL DEFAULT '0',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `city_id` bigint DEFAULT NULL,
  `poi_desc` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `poi_type` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`poi_id`),
  KEY `fk_poi_cat` (`category_id`),
  KEY `idx_poi_map` (`map_id`),
  KEY `idx_poi_name` (`poi_name`),
  CONSTRAINT `fk_poi_cat` FOREIGN KEY (`category_id`) REFERENCES `poi_category` (`category_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_poi_map` FOREIGN KEY (`map_id`) REFERENCES `city_map` (`map_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `FKsuhsiscw8s99gu2v3vg1a88g9` FOREIGN KEY (`map_id`) REFERENCES `map` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=19 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `poi`
--

LOCK TABLES `poi` WRITE;
/*!40000 ALTER TABLE `poi` DISABLE KEYS */;
INSERT INTO `poi` VALUES (1,1,1,'test',32.829,34.982,'test',0,1,'2025-12-25 21:23:46',9,NULL,NULL),(2,1,1,'test',32.829,34.982,'test',0,1,'2025-12-25 21:38:47',9,NULL,NULL),(3,1,1,'testest',0,0,'tst',0,1,'2025-12-25 21:39:13',9,NULL,NULL),(4,1,1,'test',32.828,32.828,'test',0,1,'2025-12-25 22:46:37',1,NULL,NULL),(5,1,1,'test',32.828,32.828,'test',0,1,'2025-12-26 10:08:49',1,NULL,NULL),(6,1,1,'test',32.828,32.828,'test',0,1,'2025-12-26 10:29:21',1,NULL,NULL),(7,1,1,'test',32.828,32.828,'test',0,1,'2025-12-26 10:46:47',1,NULL,NULL),(8,1,1,'u',32.341,33.333,'hehe',0,1,'2025-12-26 10:49:39',1,NULL,NULL),(9,1,1,'test',32.999,33.999,'twast		',0,1,'2025-12-27 11:05:56',12,NULL,NULL),(11,1,1,'beachtesting',32.077,34.765,'goodbeach	',0,1,'2025-12-27 12:45:00',2,NULL,NULL),(12,1,1,'haifauni',32.7614,35.0195,'haifa	',0,1,'2025-12-27 12:52:30',3,NULL,NULL),(13,1,1,'haifauni',32.7614,35.0195,'test	',0,1,'2025-12-27 13:30:44',14,NULL,NULL),(14,1,1,'testcompleted',32.8219,34.9903,'test390	',0,1,'2025-12-27 15:26:55',15,NULL,NULL),(17,1,1,'test300',32.8136,34.986,'test350',0,1,'2025-12-27 16:14:02',15,NULL,NULL),(18,1,1,'Eilat 01',29.557669,34.951925,'its a perfect center testing pew mew cat cat sew	',0,1,'2025-12-27 19:38:11',16,NULL,NULL);
/*!40000 ALTER TABLE `poi` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `poi_category`
--

DROP TABLE IF EXISTS `poi_category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `poi_category` (
  `category_id` bigint NOT NULL AUTO_INCREMENT,
  `category_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`category_id`),
  UNIQUE KEY `category_name` (`category_name`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `poi_category`
--

LOCK TABLES `poi_category` WRITE;
/*!40000 ALTER TABLE `poi_category` DISABLE KEYS */;
INSERT INTO `poi_category` VALUES (4,'Historical Site'),(5,'Hotel'),(1,'Museum'),(3,'Park'),(2,'Restaurant');
/*!40000 ALTER TABLE `poi_category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pricing_history`
--

DROP TABLE IF EXISTS `pricing_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pricing_history` (
  `history_id` bigint NOT NULL AUTO_INCREMENT,
  `city_id` bigint NOT NULL,
  `purchase_type` enum('ONE_TIME','SUBSCRIPTION') COLLATE utf8mb4_unicode_ci NOT NULL,
  `old_price` decimal(10,2) DEFAULT NULL,
  `new_price` decimal(10,2) NOT NULL,
  `changed_by` bigint DEFAULT NULL,
  `changed_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`history_id`),
  KEY `fk_hist_user` (`changed_by`),
  KEY `idx_hist_city_time` (`city_id`,`changed_at`),
  CONSTRAINT `fk_hist_city` FOREIGN KEY (`city_id`) REFERENCES `city` (`city_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_hist_user` FOREIGN KEY (`changed_by`) REFERENCES `app_user` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pricing_history`
--

LOCK TABLES `pricing_history` WRITE;
/*!40000 ALTER TABLE `pricing_history` DISABLE KEYS */;
/*!40000 ALTER TABLE `pricing_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `purchase`
--

DROP TABLE IF EXISTS `purchase`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `purchase` (
  `purchase_id` bigint NOT NULL AUTO_INCREMENT,
  `purchase_date` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `tour_id` bigint DEFAULT NULL,
  `user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`purchase_id`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `purchase`
--

LOCK TABLES `purchase` WRITE;
/*!40000 ALTER TABLE `purchase` DISABLE KEYS */;
INSERT INTO `purchase` VALUES (1,'2025-12-24 15:46:57',1,4),(2,'2025-12-24 15:47:12',1,1),(3,'2025-12-24 15:50:47',6,1),(4,'2025-12-24 16:11:24',4,1),(5,'2025-12-24 16:14:55',3,1),(6,'2025-12-24 16:18:49',7,1),(7,'2025-12-24 16:28:48',8,1),(8,'2025-12-24 16:35:31',9,1),(9,'2025-12-24 16:41:18',10,1),(10,'2025-12-24 18:43:18',11,1),(11,'2025-12-25 11:59:59',24,1),(12,'2025-12-25 16:48:31',25,1),(13,'2025-12-26 19:59:24',27,1),(14,'2025-12-27 14:41:52',18,1),(15,'2025-12-27 17:47:46',30,1);
/*!40000 ALTER TABLE `purchase` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tour`
--

DROP TABLE IF EXISTS `tour`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tour` (
  `tour_id` bigint NOT NULL AUTO_INCREMENT,
  `city_id` bigint NOT NULL,
  `tour_name` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `general_desc` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `price` double DEFAULT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `map_id` bigint DEFAULT NULL,
  PRIMARY KEY (`tour_id`),
  UNIQUE KEY `UK5hl84lkr4i9g50adgrkupaoir` (`map_id`),
  KEY `idx_tour_city` (`city_id`),
  CONSTRAINT `fk_tour_city` FOREIGN KEY (`city_id`) REFERENCES `city` (`city_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `FKmam6jrfilwf3v8q8694r59xh1` FOREIGN KEY (`map_id`) REFERENCES `map` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=34 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tour`
--

LOCK TABLES `tour` WRITE;
/*!40000 ALTER TABLE `tour` DISABLE KEYS */;
INSERT INTO `tour` VALUES (12,7,'Old Town & Heritage','A heritage tour through Beersheba’s Old City, exploring its origins, historic buildings, and early urban development. The route focuses on the city’s transformation over time.',5,1,'2025-12-25 09:41:32',NULL),(13,7,'Desert Science Route','A modern tour highlighting Beersheba’s role as a center for education, science, and innovation. The route connects academic institutions, research areas, and science-focused attractions.',8,1,'2025-12-25 09:41:33',NULL),(14,7,'Negev Culture Walk','A cultural tour combining parks, art spaces, and community centers. The route reflects Beersheba’s cultural diversity and its growing urban identity in the Negev.',4,1,'2025-12-25 09:41:34',NULL),(15,8,'Coral Beach Snorkel Spots','A coastal tour along Eilat’s southern beaches, focusing on coral reefs, marine life areas, and scenic seaside stops. The tour emphasizes nature, conservation, and relaxation.',4,1,'2025-12-25 09:41:35',NULL),(16,8,'Eilat Mountains Lookouts','A desert landscape tour connecting mountain viewpoints and trail areas around Eilat. The route highlights dramatic scenery, geological features, and panoramic desert views.',7,1,'2025-12-25 09:41:36',NULL),(17,8,'Lagoon & Boardwalk','A relaxed urban-coastal tour around Eilat’s marina, lagoons, and boardwalk. The route combines leisure spots, waterfront paths, and family-friendly attractions.',4,1,'2025-12-25 09:41:37',NULL),(18,3,'Carmel Nature Trail','A nature-focused tour in the Carmel area, blending green trails, scenic lookouts, and quiet urban nature paths. Ideal for showcasing Haifa’s balance between city and landscape.',7,1,'2025-12-25 09:41:38',NULL),(19,3,'German Colony & Food','A cultural and culinary walk along the historic German Colony. The tour highlights preserved architecture, local markets, and food spots, combining history with everyday city life.',6,1,'2025-12-25 09:41:39',NULL),(20,3,'Baháʼí Gardens & Views','A visually striking tour centered around the Baháʼí Gardens and surrounding viewpoints. The route emphasizes symmetry, architecture, and sweeping views of Haifa Bay and the Mediterranean Sea.',7,1,'2025-12-25 09:41:40',NULL),(21,2,'Jaffa Ancient Port','A historical tour through Old Jaffa, combining ancient alleys, religious landmarks, and the historic port. The tour focuses on the city’s layered past, blending archaeology, culture, and seaside views.',6,1,'2025-12-25 09:41:43',NULL),(22,2,'Florentin Street Art','An urban exploration through the Florentin neighborhood, known for its street art, creative energy, and local markets. The tour highlights murals, cultural spots, and the neighborhood’s youthful, alternative spirit.',10,1,'2025-12-25 09:41:44',NULL),(23,2,'Tel Aviv Beach Vibes','A relaxed coastal tour following Tel Aviv’s famous shoreline. The route passes popular beaches, promenades, and parks, capturing the city’s vibrant seaside culture and open atmosphere.',8,1,'2025-12-25 09:41:45',NULL),(24,1,'Mount of Olives Views','A scenic tour along the Mount of Olives, offering panoramic views of the Old City and surrounding areas. The tour connects viewpoints and historic sites, emphasizing geography, spirituality, and visual storytelling.',5,1,'2025-12-25 09:41:47',NULL),(25,1,'Modern Jerusalem Walk','A lively urban tour showcasing modern Jerusalem. The route combines bustling markets, pedestrian streets, and cultural institutions, highlighting the city’s contemporary lifestyle alongside its historic character.',8,1,'2025-12-25 09:41:48',NULL),(28,9,'rwar','rwar',3,1,'2025-12-25 19:56:48',NULL),(29,10,'test09','test23',34,1,'2025-12-26 19:08:23',NULL),(30,15,'test250','test250	',23,1,'2025-12-27 15:25:48',NULL),(31,15,'test250','test250	',23,1,'2025-12-27 16:41:03',NULL),(33,16,'whiteCat','testing the white cat Power	Meaaaaaaaaw',25,1,'2025-12-27 19:38:30',NULL);
/*!40000 ALTER TABLE `tour` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `tour_stop`
--

DROP TABLE IF EXISTS `tour_stop`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `tour_stop` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `tour_id` bigint NOT NULL,
  `poi_id` bigint NOT NULL,
  `stop_order` int NOT NULL,
  `recommended_minutes` int DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uq_tour_order` (`tour_id`,`stop_order`),
  UNIQUE KEY `uq_tour_stop` (`tour_id`,`stop_order`),
  KEY `fk_ts_poi` (`poi_id`),
  CONSTRAINT `fk_tour_stop_poi` FOREIGN KEY (`poi_id`) REFERENCES `poi` (`poi_id`) ON DELETE RESTRICT ON UPDATE CASCADE,
  CONSTRAINT `fk_tour_stop_tour` FOREIGN KEY (`tour_id`) REFERENCES `tour` (`tour_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_ts_poi` FOREIGN KEY (`poi_id`) REFERENCES `poi` (`poi_id`) ON DELETE RESTRICT,
  CONSTRAINT `fk_ts_tour` FOREIGN KEY (`tour_id`) REFERENCES `tour` (`tour_id`) ON DELETE CASCADE
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `tour_stop`
--

LOCK TABLES `tour_stop` WRITE;
/*!40000 ALTER TABLE `tour_stop` DISABLE KEYS */;
INSERT INTO `tour_stop` VALUES (1,24,4,1,30),(2,24,7,2,30),(3,24,5,3,30),(4,28,1,1,30),(5,28,3,2,30),(6,25,8,1,30),(8,30,14,1,30),(11,31,17,1,30),(12,31,14,2,30),(13,33,18,1,30);
/*!40000 ALTER TABLE `tour_stop` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Temporary view structure for view `v_city_summary`
--

DROP TABLE IF EXISTS `v_city_summary`;
/*!50001 DROP VIEW IF EXISTS `v_city_summary`*/;
SET @saved_cs_client     = @@character_set_client;
/*!50503 SET character_set_client = utf8mb4 */;
/*!50001 CREATE VIEW `v_city_summary` AS SELECT 
 1 AS `city_id`,
 1 AS `city_name`,
 1 AS `maps_count`,
 1 AS `one_time_price`,
 1 AS `currency`*/;
SET character_set_client = @saved_cs_client;

--
-- Final view structure for view `v_city_summary`
--

/*!50001 DROP VIEW IF EXISTS `v_city_summary`*/;
/*!50001 SET @saved_cs_client          = @@character_set_client */;
/*!50001 SET @saved_cs_results         = @@character_set_results */;
/*!50001 SET @saved_col_connection     = @@collation_connection */;
/*!50001 SET character_set_client      = utf8mb4 */;
/*!50001 SET character_set_results     = utf8mb4 */;
/*!50001 SET collation_connection      = utf8mb4_0900_ai_ci */;
/*!50001 CREATE ALGORITHM=UNDEFINED */
/*!50013 DEFINER=`root`@`localhost` SQL SECURITY DEFINER */
/*!50001 VIEW `v_city_summary` AS select `c`.`city_id` AS `city_id`,`c`.`city_name` AS `city_name`,count(`m`.`map_id`) AS `maps_count`,`p`.`price` AS `one_time_price`,`p`.`currency` AS `currency` from ((`city` `c` left join `city_map` `m` on(((`m`.`city_id` = `c`.`city_id`) and (`m`.`is_active` = 1)))) join `city_pricing` `p` on(((`p`.`city_id` = `c`.`city_id`) and (`p`.`purchase_type` = 'ONE_TIME')))) group by `c`.`city_id`,`c`.`city_name`,`p`.`price`,`p`.`currency` */;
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

-- Dump completed on 2025-12-27 22:23:27
