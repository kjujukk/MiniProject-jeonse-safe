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
-- Dumping data for table `checklist_item`
--

LOCK TABLES `checklist_item` WRITE;
/*!40000 ALTER TABLE `checklist_item` DISABLE KEYS */;
INSERT INTO `checklist_item` VALUES (1,'BEFORE_CONTRACT','등기부등본 확인','등기부등본을 열람하여 소유자, 근저당권, 압류, 가압류, 신탁등기 등 권리관계를 확인합니다.','https://www.iros.go.kr','REQUIRED',1,1,'2026-12-08 10:32:20','2026-12-16 10:09:33'),(2,'BEFORE_CONTRACT','건축물대장 확인','건축물대장의 주소, 주택 용도, 전용면적 및 위반건축물 여부를 확인합니다.','https://www.gov.kr','REQUIRED',1,2,'2026-12-08 10:32:20','2026-12-08 10:32:20'),(3,'BEFORE_CONTRACT','주변 매매 및 전세 시세 확인','주변 유사 주택의 실거래가를 확인하여 보증금이 적정한지 비교합니다.','https://rt.molit.go.kr','REQUIRED',1,3,'2026-12-08 10:32:20','2026-12-08 10:32:20'),(4,'BEFORE_CONTRACT','선순위채권 확인','근저당권 및 선순위 임차보증금 등 보증금 회수에 영향을 줄 수 있는 채권을 확인합니다.',NULL,'REQUIRED',1,4,'2026-12-08 10:32:20','2026-12-08 10:32:20'),(5,'BEFORE_CONTRACT','임대인 정보 확인','등기부등본상 소유자와 실제 계약 상대방이 일치하는지 확인합니다.',NULL,'REQUIRED',1,5,'2026-12-08 10:32:20','2026-12-08 10:32:20'),(6,'BEFORE_CONTRACT','임대인 세금 체납 여부 확인','임대인의 국세 및 지방세 체납 여부를 관련 열람 절차 또는 납세증명서를 통해 확인합니다.','https://www.hometax.go.kr','REQUIRED',1,6,'2026-12-08 10:32:20','2026-12-08 10:32:20'),(7,'BEFORE_CONTRACT','공인중개사 등록 여부 확인','중개업소를 이용하는 경우 정상적으로 등록된 중개업소인지 확인합니다.','https://www.vworld.kr','CONDITIONAL',1,7,'2026-12-08 10:32:20','2026-12-08 10:32:20'),(8,'BEFORE_CONTRACT','전세보증금 반환보증 가입 가능 여부 확인','보증기관의 가입 조건과 보증금 한도 등을 계약 전에 확인합니다.','https://www.khug.or.kr','REQUIRED',1,8,'2026-12-08 10:32:20','2026-12-08 10:32:20'),(9,'BEFORE_CONTRACT','주택 현장 방문 및 상태 확인','실제 주택을 방문하여 주소, 호실, 시설 상태 및 하자 여부를 확인합니다.',NULL,'REQUIRED',1,9,'2026-12-08 10:32:20','2026-12-08 10:32:20'),(10,'BEFORE_CONTRACT','전세 안전 진단 실행','전세 안전 진단 서비스를 이용하여 전세가율 및 주요 위험 요소를 참고합니다.','/diagnosis','OPTIONAL',1,10,'2026-12-08 10:32:20','2026-12-08 10:32:20'),(11,'CONTRACT_DAY','등기부등본 재확인','계약 직전에 등기부등본을 다시 열람하여 권리관계 변경 여부를 확인합니다.','https://www.iros.go.kr','REQUIRED',1,1,'2026-12-08 10:32:23','2026-12-08 10:32:23'),(12,'CONTRACT_DAY','임대인 신분증 확인','임대인의 신분증과 등기부등본상 소유자 정보가 일치하는지 확인합니다.',NULL,'REQUIRED',1,2,'2026-12-08 10:32:23','2026-12-08 10:32:23'),(13,'CONTRACT_DAY','대리인 계약 권한 확인','대리인과 계약하는 경우 위임장, 인감증명서 및 실제 위임 여부를 확인합니다.',NULL,'CONDITIONAL',1,3,'2026-12-08 10:32:23','2026-12-08 10:32:23'),(14,'CONTRACT_DAY','임대차계약서 내용 확인','주택 주소, 동·호수, 보증금, 계약 기간 및 계약 당사자 정보를 확인합니다.',NULL,'REQUIRED',1,4,'2026-12-08 10:32:23','2026-12-08 10:32:23'),(15,'CONTRACT_DAY','전세 계약 특약 확인','추가 담보권 설정 금지, 반환보증 가입 협조 및 가입 불가 시 계약 해제 조건 등을 협의합니다.',NULL,'REQUIRED',1,5,'2026-12-08 10:32:23','2026-12-08 10:32:23'),(16,'CONTRACT_DAY','계약금 지급 및 증빙 보관','정당한 수령 권한이 확인된 계좌로 계약금을 지급하고 이체 내역과 영수증을 보관합니다.',NULL,'REQUIRED',1,6,'2026-12-08 10:32:23','2026-12-08 10:32:23'),(17,'MOVE_IN','잔금 지급 전 등기부등본 확인','잔금 지급 직전에 새로운 근저당권, 압류 등 권리관계 변동이 없는지 확인합니다.','https://www.iros.go.kr','REQUIRED',1,1,'2026-12-08 10:32:27','2026-12-08 10:32:27'),(18,'MOVE_IN','잔금 지급 및 증빙 보관','계약 내용에 따라 잔금을 지급하고 이체 내역과 영수증을 보관합니다.',NULL,'REQUIRED',1,2,'2026-12-08 10:32:27','2026-12-08 10:32:27'),(19,'MOVE_IN','주택 인도 및 실제 입주','계약한 주택을 인도받고 실제 입주 여부를 확인합니다.',NULL,'REQUIRED',1,3,'2026-12-08 10:32:27','2026-12-08 10:32:27'),(20,'MOVE_IN','전입신고 완료','입주 후 신속하게 전입신고를 진행하고 처리 여부를 확인합니다.','https://www.gov.kr','REQUIRED',1,4,'2026-12-08 10:32:27','2026-12-08 10:32:27'),(21,'MOVE_IN','확정일자 및 임대차 신고 확인','확정일자를 확보하고 임대차 신고 대상인 경우 법정 신고기한 내 신고합니다. 계약 직후부터 진행할 수 있습니다.','https://rtms.molit.go.kr','REQUIRED',1,5,'2026-12-08 10:32:27','2026-12-08 10:32:27'),(22,'AFTER_CONTRACT','전세보증금 반환보증 가입','가입 조건을 충족하는 경우 보증기관의 신청기한 내 반환보증에 가입하고 보증서를 확인합니다.','https://www.khug.or.kr','CONDITIONAL',1,1,'2026-12-08 10:32:32','2026-12-08 10:32:32'),(23,'AFTER_CONTRACT','등기부등본 권리관계 확인','대항력 발생 시점 및 계약 기간 중 소유권과 담보권 등의 변경 여부를 확인합니다.','https://www.iros.go.kr','REQUIRED',1,2,'2026-12-08 10:32:32','2026-12-08 10:32:32'),(24,'AFTER_CONTRACT','계약 만료 및 보증금 반환 준비','계약 만료일과 갱신 거절 통지기한을 확인하고 보증금 반환 일정을 준비합니다.',NULL,'REQUIRED',1,3,'2026-12-08 10:32:32','2026-12-08 10:32:32');
/*!40000 ALTER TABLE `checklist_item` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-16 12:43:15
