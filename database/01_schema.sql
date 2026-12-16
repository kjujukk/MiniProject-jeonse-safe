-- MySQL dump 10.13  Distrib 8.0.40, for Win64 (x86_64)
--
-- Host: localhost    Database: jeonse_safe
-- ------------------------------------------------------
-- Server version	8.0.40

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
-- Current Database: `jeonse_safe`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `jeonse_safe` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `jeonse_safe`;

--
-- Table structure for table `batch_job_log`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `batch_job_log` (
  `batch_job_log_id` bigint NOT NULL AUTO_INCREMENT,
  `job_name` varchar(30) NOT NULL,
  `sgg_cd` char(5) NOT NULL,
  `target_ym` char(6) NOT NULL,
  `status` varchar(10) NOT NULL,
  `total_count` int DEFAULT NULL,
  `fetched_count` int NOT NULL DEFAULT '0',
  `saved_count` int NOT NULL DEFAULT '0',
  `failed_count` int NOT NULL DEFAULT '0',
  `retry_count` int NOT NULL DEFAULT '0',
  `error_message` text,
  `started_at` datetime NOT NULL,
  `finished_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`batch_job_log_id`),
  KEY `idx_batch_target` (`job_name`,`sgg_cd`,`target_ym`),
  KEY `idx_batch_status` (`status`,`started_at`)
) ENGINE=InnoDB AUTO_INCREMENT=90 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `board`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `board` (
  `board_id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` bigint NOT NULL,
  `category` varchar(20) NOT NULL,
  `title` varchar(200) NOT NULL,
  `content` text NOT NULL,
  `view_count` int NOT NULL DEFAULT '0',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`board_id`),
  KEY `idx_board_list` (`is_deleted`,`created_at`),
  KEY `idx_board_member` (`member_id`,`created_at`),
  KEY `idx_board_category` (`category`,`created_at`),
  CONSTRAINT `fk_board_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `board_comment`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `board_comment` (
  `board_comment_id` bigint NOT NULL AUTO_INCREMENT,
  `board_id` bigint NOT NULL,
  `member_id` bigint NOT NULL,
  `parent_id` bigint DEFAULT NULL,
  `content` varchar(1000) NOT NULL,
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`board_comment_id`),
  KEY `idx_comment_board` (`board_id`,`created_at`),
  KEY `idx_comment_parent` (`parent_id`,`created_at`),
  KEY `idx_comment_member` (`member_id`),
  CONSTRAINT `fk_comment_board` FOREIGN KEY (`board_id`) REFERENCES `board` (`board_id`),
  CONSTRAINT `fk_comment_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`),
  CONSTRAINT `fk_comment_parent` FOREIGN KEY (`parent_id`) REFERENCES `board_comment` (`board_comment_id`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `board_like`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `board_like` (
  `board_like_id` bigint NOT NULL AUTO_INCREMENT,
  `board_id` bigint NOT NULL,
  `member_id` bigint NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`board_like_id`),
  UNIQUE KEY `uk_board_like` (`board_id`,`member_id`),
  KEY `idx_like_member` (`member_id`),
  CONSTRAINT `fk_like_board` FOREIGN KEY (`board_id`) REFERENCES `board` (`board_id`),
  CONSTRAINT `fk_like_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `building_cache`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `building_cache` (
  `building_id` bigint NOT NULL AUTO_INCREMENT,
  `mgm_bldrgst_pk` varchar(40) NOT NULL,
  `full_cd` char(10) NOT NULL,
  `sgg_cd` char(5) NOT NULL,
  `umd_cd` char(5) NOT NULL,
  `plat_gb_cd` char(1) NOT NULL,
  `jibun_main` char(4) NOT NULL,
  `jibun_sub` char(4) NOT NULL,
  `address_road` varchar(255) DEFAULT NULL,
  `address_jibun` varchar(255) DEFAULT NULL,
  `building_nm` varchar(100) DEFAULT NULL,
  `building_dong` varchar(50) DEFAULT NULL,
  `regstr_gb_cd` char(1) DEFAULT NULL,
  `regstr_kind_cd` char(1) DEFAULT NULL,
  `main_purpose_cd` varchar(5) DEFAULT NULL,
  `main_purpose_nm` varchar(100) DEFAULT NULL,
  `etc_purpose` varchar(255) DEFAULT NULL,
  `structure_nm` varchar(100) DEFAULT NULL,
  `approval_date` date DEFAULT NULL,
  `ground_floor_cnt` smallint DEFAULT NULL,
  `underground_floor_cnt` smallint DEFAULT NULL,
  `household_cnt` int DEFAULT NULL,
  `is_violation` tinyint(1) DEFAULT NULL,
  `fetched_at` datetime NOT NULL,
  `bd_mgt_sn` char(25) DEFAULT NULL,
  `land_type` char(1) DEFAULT NULL,
  `pnu` char(19) DEFAULT NULL,
  `main_atch_gb_cd` char(1) DEFAULT NULL,
  `land_area` decimal(14,4) DEFAULT NULL,
  `building_area` decimal(14,4) DEFAULT NULL,
  `total_area` decimal(14,4) DEFAULT NULL,
  `registry_created_date` date DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`building_id`),
  UNIQUE KEY `mgm_bldrgst_pk` (`mgm_bldrgst_pk`),
  KEY `idx_building_addr` (`full_cd`,`plat_gb_cd`,`jibun_main`,`jibun_sub`),
  KEY `idx_building_cache_expire` (`fetched_at`),
  KEY `idx_building_pnu` (`pnu`),
  KEY `idx_building_management` (`bd_mgt_sn`)
) ENGINE=InnoDB AUTO_INCREMENT=65 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `building_unit_cache`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `building_unit_cache` (
  `building_unit_id` bigint NOT NULL AUTO_INCREMENT,
  `building_id` bigint DEFAULT NULL,
  `mgm_bldrgst_pk` varchar(40) NOT NULL,
  `full_cd` char(10) NOT NULL,
  `plat_gb_cd` char(1) NOT NULL,
  `jibun_main` char(4) NOT NULL,
  `jibun_sub` char(4) NOT NULL,
  `building_nm` varchar(100) DEFAULT NULL,
  `building_dong` varchar(50) DEFAULT NULL,
  `unit_ho` varchar(30) NOT NULL,
  `floor_type_cd` char(2) DEFAULT NULL,
  `floor_type_nm` varchar(20) DEFAULT NULL,
  `floor` smallint DEFAULT NULL,
  `purpose_cd` varchar(5) DEFAULT NULL,
  `purpose_nm` varchar(100) DEFAULT NULL,
  `exclu_use_ar` decimal(10,4) DEFAULT NULL,
  `fetched_at` datetime NOT NULL,
  `sgg_cd` char(5) NOT NULL,
  `umd_cd` char(5) NOT NULL,
  `land_type` char(1) DEFAULT NULL,
  `pnu` char(19) DEFAULT NULL,
  `etc_purpose` varchar(255) DEFAULT NULL,
  `registry_created_date` date DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`building_unit_id`),
  UNIQUE KEY `mgm_bldrgst_pk` (`mgm_bldrgst_pk`),
  KEY `idx_unit_building` (`building_id`,`building_dong`,`unit_ho`),
  KEY `idx_unit_addr` (`pnu`,`building_dong`,`unit_ho`),
  KEY `idx_unit_cache_expire` (`fetched_at`),
  CONSTRAINT `fk_unit_building` FOREIGN KEY (`building_id`) REFERENCES `building_cache` (`building_id`)
) ENGINE=InnoDB AUTO_INCREMENT=4476 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `checklist_item`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `checklist_item` (
  `checklist_item_id` bigint NOT NULL AUTO_INCREMENT,
  `stage` varchar(20) NOT NULL,
  `title` varchar(100) NOT NULL,
  `description` varchar(500) DEFAULT NULL,
  `link_url` varchar(500) DEFAULT NULL,
  `requirement_type` varchar(15) NOT NULL DEFAULT 'OPTIONAL',
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `sort_order` smallint NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`checklist_item_id`),
  UNIQUE KEY `uk_checklist_stage_order` (`stage`,`sort_order`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `diagnosis`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `diagnosis` (
  `diagnosis_id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` bigint NOT NULL,
  `analysis_token_hash` char(64) DEFAULT NULL,
  `building_id` bigint DEFAULT NULL,
  `building_unit_id` bigint DEFAULT NULL,
  `address_road` varchar(255) NOT NULL,
  `address_jibun` varchar(255) DEFAULT NULL,
  `bd_mgt_sn` char(25) DEFAULT NULL,
  `full_cd` char(10) NOT NULL,
  `sgg_cd` char(5) NOT NULL,
  `umd_nm` varchar(30) DEFAULT NULL,
  `land_type` char(1) DEFAULT NULL,
  `jibun_main` char(4) NOT NULL,
  `jibun_sub` char(4) NOT NULL,
  `pnu` char(19) DEFAULT NULL,
  `building_nm` varchar(100) DEFAULT NULL,
  `building_dong` varchar(50) DEFAULT NULL,
  `unit_ho` varchar(30) DEFAULT NULL,
  `house_type` varchar(10) NOT NULL,
  `house_sub_type` varchar(20) DEFAULT NULL,
  `exclu_use_ar` decimal(10,4) NOT NULL,
  `area_source` varchar(20) NOT NULL,
  `deposit` bigint NOT NULL,
  `monthly_rent` bigint NOT NULL DEFAULT '0',
  `senior_claim` bigint DEFAULT NULL,
  `estimated_sale_price` bigint DEFAULT NULL,
  `estimation_method` varchar(30) NOT NULL DEFAULT 'NONE',
  `estimation_sample_count` int NOT NULL DEFAULT '0',
  `estimation_confidence` varchar(10) NOT NULL DEFAULT 'UNKNOWN',
  `jeonse_ratio` decimal(8,2) DEFAULT NULL,
  `debt_ratio` decimal(8,2) DEFAULT NULL,
  `nearby_deposit` bigint DEFAULT NULL,
  `nearby_sample_count` int NOT NULL DEFAULT '0',
  `nearby_ratio` decimal(8,2) DEFAULT NULL,
  `official_price_won` bigint DEFAULT NULL,
  `official_base_year` smallint DEFAULT NULL,
  `official_base_month` tinyint DEFAULT NULL,
  `guarantee_limit` bigint DEFAULT NULL,
  `purpose_nm` varchar(100) DEFAULT NULL,
  `approval_date` date DEFAULT NULL,
  `is_violation` tinyint(1) DEFAULT NULL,
  `total_score` decimal(6,2) DEFAULT NULL,
  `max_score` decimal(6,2) DEFAULT NULL,
  `risk_grade` varchar(10) NOT NULL,
  `data_coverage` decimal(8,2) DEFAULT NULL,
  `rule_version` varchar(20) NOT NULL DEFAULT '1.0',
  `evidence_json` json DEFAULT NULL,
  `analyzed_at` datetime NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`diagnosis_id`),
  UNIQUE KEY `uk_diagnosis_token` (`analysis_token_hash`),
  KEY `idx_diagnosis_member` (`member_id`,`created_at`),
  KEY `idx_diagnosis_region` (`full_cd`,`created_at`),
  KEY `idx_diagnosis_grade` (`risk_grade`,`created_at`),
  KEY `fk_diagnosis_building` (`building_id`),
  KEY `fk_diagnosis_unit` (`building_unit_id`),
  CONSTRAINT `fk_diagnosis_building` FOREIGN KEY (`building_id`) REFERENCES `building_cache` (`building_id`),
  CONSTRAINT `fk_diagnosis_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`),
  CONSTRAINT `fk_diagnosis_unit` FOREIGN KEY (`building_unit_id`) REFERENCES `building_unit_cache` (`building_unit_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `diagnosis_item`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `diagnosis_item` (
  `diagnosis_item_id` bigint NOT NULL AUTO_INCREMENT,
  `diagnosis_id` bigint NOT NULL,
  `item_code` varchar(30) NOT NULL,
  `item_name` varchar(50) NOT NULL,
  `measured_value` varchar(100) DEFAULT NULL,
  `risk_level` varchar(10) NOT NULL,
  `score` smallint DEFAULT NULL,
  `max_score` smallint DEFAULT NULL,
  `description` varchar(1000) DEFAULT NULL,
  `recommendation` varchar(500) DEFAULT NULL,
  `sort_order` smallint NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`diagnosis_item_id`),
  UNIQUE KEY `uk_diagnosis_item` (`diagnosis_id`,`item_code`),
  KEY `idx_item_risk` (`item_code`,`risk_level`),
  CONSTRAINT `fk_item_diagnosis` FOREIGN KEY (`diagnosis_id`) REFERENCES `diagnosis` (`diagnosis_id`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `legal_dong_code`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `legal_dong_code` (
  `full_cd` char(10) NOT NULL,
  `sgg_cd` char(5) NOT NULL,
  `umd_cd` char(5) NOT NULL,
  `full_nm` varchar(100) NOT NULL,
  `sido_nm` varchar(20) NOT NULL,
  `sigungu_nm` varchar(50) DEFAULT NULL,
  `umd_nm` varchar(30) DEFAULT NULL,
  `ri_nm` varchar(30) DEFAULT NULL,
  `region_level` varchar(10) NOT NULL,
  `is_active` tinyint(1) NOT NULL DEFAULT '1',
  `is_collect_target` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`full_cd`),
  KEY `idx_legal_sgg` (`sgg_cd`),
  KEY `idx_legal_dong_match` (`sgg_cd`,`umd_nm`,`is_active`),
  KEY `idx_collect_target` (`is_collect_target`,`is_active`,`sgg_cd`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `member`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `member` (
  `member_id` bigint NOT NULL AUTO_INCREMENT,
  `email` varchar(100) NOT NULL,
  `password_hash` varchar(255) DEFAULT NULL,
  `nickname` varchar(20) NOT NULL,
  `role` varchar(10) NOT NULL DEFAULT 'USER',
  `provider` varchar(10) NOT NULL DEFAULT 'LOCAL',
  `is_deleted` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`member_id`),
  UNIQUE KEY `email` (`email`),
  UNIQUE KEY `nickname` (`nickname`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `member_checklist`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `member_checklist` (
  `member_checklist_id` bigint NOT NULL AUTO_INCREMENT,
  `member_id` bigint NOT NULL,
  `checklist_item_id` bigint NOT NULL,
  `check_status` varchar(15) NOT NULL DEFAULT 'PENDING',
  `checked_at` datetime DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`member_checklist_id`),
  UNIQUE KEY `uk_member_checklist` (`member_id`,`checklist_item_id`),
  KEY `fk_checklist_item` (`checklist_item_id`),
  CONSTRAINT `fk_checklist_item` FOREIGN KEY (`checklist_item_id`) REFERENCES `checklist_item` (`checklist_item_id`),
  CONSTRAINT `fk_checklist_member` FOREIGN KEY (`member_id`) REFERENCES `member` (`member_id`)
) ENGINE=InnoDB AUTO_INCREMENT=50 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `official_price`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `official_price` (
  `official_price_id` bigint NOT NULL AUTO_INCREMENT,
  `pnu` char(19) NOT NULL,
  `full_cd` char(10) NOT NULL,
  `land_type` char(1) NOT NULL,
  `jibun_main` char(4) NOT NULL,
  `jibun_sub` char(4) NOT NULL,
  `building_nm` varchar(100) DEFAULT NULL,
  `building_dong` varchar(50) NOT NULL DEFAULT '',
  `unit_ho` varchar(30) NOT NULL,
  `exclu_use_ar` decimal(10,4) DEFAULT NULL,
  `base_year` smallint NOT NULL,
  `base_month` tinyint NOT NULL,
  `price_won` bigint NOT NULL,
  `fetched_at` datetime NOT NULL,
  `aphus_code` varchar(20) NOT NULL,
  `house_type_cd` varchar(2) DEFAULT NULL,
  `house_type_nm` varchar(20) DEFAULT NULL,
  `floor_nm` varchar(20) DEFAULT NULL,
  `registry_type_cd` char(1) NOT NULL,
  `source_updated_date` date DEFAULT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`official_price_id`),
  UNIQUE KEY `uk_official_price` (`pnu`,`aphus_code`,`building_dong`,`unit_ho`,`base_year`,`base_month`,`registry_type_cd`),
  KEY `idx_official_unit` (`pnu`,`unit_ho`,`base_year`),
  KEY `idx_official_addr` (`full_cd`,`jibun_main`,`jibun_sub`),
  KEY `idx_official_cache_expire` (`fetched_at`)
) ENGINE=InnoDB AUTO_INCREMENT=1106 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `region_stats`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `region_stats` (
  `region_stats_id` bigint NOT NULL AUTO_INCREMENT,
  `full_cd` char(10) NOT NULL,
  `house_type` varchar(10) NOT NULL,
  `stat_ym` char(6) NOT NULL,
  `avg_sale_price` decimal(16,2) DEFAULT NULL,
  `median_sale_price` decimal(16,2) DEFAULT NULL,
  `avg_sale_price_per_m2` decimal(16,2) DEFAULT NULL,
  `avg_jeonse_deposit` decimal(16,2) DEFAULT NULL,
  `median_jeonse_deposit` decimal(16,2) DEFAULT NULL,
  `avg_jeonse_price_per_m2` decimal(16,2) DEFAULT NULL,
  `avg_jeonse_ratio` decimal(8,2) DEFAULT NULL,
  `sale_count` int NOT NULL DEFAULT '0',
  `jeonse_count` int NOT NULL DEFAULT '0',
  `calculated_at` datetime NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`region_stats_id`),
  UNIQUE KEY `uk_region_stats` (`full_cd`,`stat_ym`,`house_type`),
  KEY `idx_region_stats_ym` (`stat_ym`,`house_type`)
) ENGINE=InnoDB AUTO_INCREMENT=557 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `rent_trade`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rent_trade` (
  `rent_trade_id` bigint NOT NULL AUTO_INCREMENT,
  `house_type` varchar(10) NOT NULL,
  `house_sub_type` varchar(20) DEFAULT NULL,
  `sgg_cd` char(5) NOT NULL,
  `umd_cd` char(5) DEFAULT NULL,
  `full_cd` char(10) DEFAULT NULL,
  `umd_nm` varchar(30) DEFAULT NULL,
  `land_type` char(1) DEFAULT NULL,
  `jibun_raw` varchar(30) DEFAULT NULL,
  `jibun_main` char(4) DEFAULT NULL,
  `jibun_sub` char(4) DEFAULT NULL,
  `apt_seq` varchar(20) DEFAULT NULL,
  `building_nm` varchar(100) DEFAULT NULL,
  `building_dong` varchar(50) DEFAULT NULL,
  `road_address_detail` varchar(200) DEFAULT NULL,
  `exclu_use_ar` decimal(10,4) NOT NULL,
  `floor` smallint DEFAULT NULL,
  `build_year` smallint DEFAULT NULL,
  `deposit` bigint NOT NULL,
  `monthly_rent` bigint DEFAULT NULL,
  `deal_date` date NOT NULL,
  `deal_ym` char(6) NOT NULL,
  `contract_type` varchar(10) DEFAULT NULL,
  `contract_term` varchar(20) DEFAULT NULL,
  `pre_deposit` bigint DEFAULT NULL,
  `pre_monthly_rent` bigint DEFAULT NULL,
  `use_rr_right` varchar(10) DEFAULT NULL,
  `trade_hash` char(64) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`rent_trade_id`),
  KEY `idx_rent_building` (`full_cd`,`jibun_main`,`jibun_sub`,`deal_date`),
  KEY `idx_rent_similar` (`full_cd`,`house_type`,`monthly_rent`,`deal_date`),
  KEY `idx_rent_apt` (`apt_seq`,`deal_date`),
  KEY `idx_rent_batch` (`sgg_cd`,`deal_ym`,`house_type`),
  KEY `idx_rent_hash` (`trade_hash`)
) ENGINE=InnoDB AUTO_INCREMENT=19111 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Table structure for table `sale_trade`
--

/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sale_trade` (
  `sale_trade_id` bigint NOT NULL AUTO_INCREMENT,
  `house_type` varchar(10) NOT NULL,
  `house_sub_type` varchar(20) DEFAULT NULL,
  `sgg_cd` char(5) NOT NULL,
  `umd_cd` char(5) DEFAULT NULL,
  `full_cd` char(10) DEFAULT NULL,
  `umd_nm` varchar(30) DEFAULT NULL,
  `land_type` char(1) DEFAULT NULL,
  `jibun_raw` varchar(30) DEFAULT NULL,
  `jibun_main` char(4) DEFAULT NULL,
  `jibun_sub` char(4) DEFAULT NULL,
  `apt_seq` varchar(20) DEFAULT NULL,
  `building_nm` varchar(100) DEFAULT NULL,
  `building_dong` varchar(50) DEFAULT NULL,
  `exclu_use_ar` decimal(10,4) NOT NULL,
  `land_ar` decimal(10,4) DEFAULT NULL,
  `floor` smallint DEFAULT NULL,
  `build_year` smallint DEFAULT NULL,
  `deal_amount` bigint NOT NULL,
  `deal_date` date NOT NULL,
  `deal_ym` char(6) NOT NULL,
  `dealing_gbn` varchar(20) DEFAULT NULL,
  `land_leasehold_gbn` char(1) DEFAULT NULL,
  `is_canceled` tinyint(1) NOT NULL DEFAULT '0',
  `canceled_date` date DEFAULT NULL,
  `trade_hash` char(64) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`sale_trade_id`),
  KEY `idx_sale_building` (`full_cd`,`jibun_main`,`jibun_sub`,`deal_date`),
  KEY `idx_sale_similar` (`full_cd`,`house_type`,`build_year`,`deal_date`),
  KEY `idx_sale_apt` (`apt_seq`,`deal_date`),
  KEY `idx_sale_batch` (`sgg_cd`,`deal_ym`,`house_type`),
  KEY `idx_sale_hash` (`trade_hash`)
) ENGINE=InnoDB AUTO_INCREMENT=11996 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-16 12:43:09
