// =====================================
// 관리자 대시보드 통계
// =====================================

export interface AdminDashboardStats {
  totalMemberCount: number;
  activeMemberCount: number;
  deletedMemberCount: number;
  adminMemberCount: number;

  diagnosisCount: number;
  boardCount: number;
  commentCount: number;
  likeCount: number;
  checklistItemCount: number;

  saleTradeCount: number;
  rentTradeCount: number;
  regionStatsCount: number;

  totalBatchCount: number;
  successBatchCount: number;
  failedBatchCount: number;
  runningBatchCount: number;
}

// =====================================
// 배치 실행 상태
// =====================================

export type BatchJobStatus = "RUNNING" | "SUCCESS" | "FAILED";

// =====================================
// 배치 실행 이력
// =====================================

export interface BatchJobLog {
  batchJobLogId: number;

  jobName: string;

  sggCd: string;

  targetYm: string;

  status: BatchJobStatus;

  totalCount: number | null;

  fetchedCount: number;

  savedCount: number;

  failedCount: number;

  retryCount: number;

  errorMessage: string | null;

  startedAt: string;

  finishedAt: string | null;

  createdAt: string;

  updatedAt: string;
}

// =====================================
// 관리자 대시보드 응답
// =====================================

export interface AdminDashboard {
  stats: AdminDashboardStats;

  recentBatchJobs: BatchJobLog[];

  generatedAt: string;
}

// =====================================
// 관리자 회원 관리
// =====================================

export type AdminMemberRole = "USER" | "ADMIN";

export type AdminMemberRoleFilter = "ALL" | AdminMemberRole;

export type AdminMemberStatus = "ALL" | "ACTIVE" | "DELETED";

// 관리자 회원 조회 응답

export interface AdminMember {
  memberId: number;

  email: string;

  nickname: string;

  role: AdminMemberRole;

  provider: string;

  isDeleted: boolean;

  createdAt: string;

  updatedAt: string;
}

// 관리자 회원 검색 조건

export interface AdminMemberSearch {
  keyword?: string;

  role?: AdminMemberRoleFilter;

  status?: AdminMemberStatus;

  page?: number;

  size?: number;
}

// =====================================
// 관리자 게시글 관리
// =====================================

export type AdminBoardCategory = "FREE" | "QNA" | "REVIEW" | "WARNING";

export type AdminBoardCategoryFilter = "ALL" | AdminBoardCategory;

export type AdminBoardSearchType = "all" | "title" | "content" | "author";

export type AdminBoardStatus = "ALL" | "ACTIVE" | "DELETED";

// 관리자 게시글 조회 응답

export interface AdminBoard {
  boardId: number;

  memberId: number;

  category: AdminBoardCategory;

  title: string;

  content: string;

  authorName: string;

  authorDeleted: boolean;

  viewCount: number;

  commentCount: number;

  likeCount: number;

  isDeleted: boolean;

  createdAt: string;

  updatedAt: string;
}

// 관리자 게시글 검색 조건

export interface AdminBoardSearch {
  keyword?: string;

  searchType?: AdminBoardSearchType;

  category?: AdminBoardCategoryFilter;

  status?: AdminBoardStatus;

  page?: number;

  size?: number;
}

// =====================================
// 관리자 댓글 관리
// =====================================

export type AdminCommentSearchType =
  | "all"
  | "content"
  | "author"
  | "boardTitle";

export type AdminCommentStatus = "ALL" | "ACTIVE" | "DELETED";

export type AdminCommentType = "ALL" | "COMMENT" | "REPLY";

// 관리자 댓글 조회 응답

export interface AdminComment {
  commentId: number;

  boardId: number;

  memberId: number;

  parentId: number | null;

  boardTitle: string;

  category: AdminBoardCategory;

  boardDeleted: boolean;

  authorName: string;

  authorDeleted: boolean;

  content: string;

  isDeleted: boolean;

  replyCount: number;

  createdAt: string;

  updatedAt: string;
}

// 관리자 댓글 검색 조건

export interface AdminCommentSearch {
  keyword?: string;

  searchType?: AdminCommentSearchType;

  status?: AdminCommentStatus;

  commentType?: AdminCommentType;

  boardId?: number;

  page?: number;

  size?: number;
}

// =====================================
// 관리자 체크리스트 관리
// =====================================

export type AdminChecklistStage =
  | "BEFORE_CONTRACT"
  | "CONTRACT_DAY"
  | "AFTER_CONTRACT"
  | "MOVE_IN";

export type AdminChecklistRequirement = "REQUIRED" | "OPTIONAL" | "CONDITIONAL";

export type AdminChecklistStageFilter = "ALL" | AdminChecklistStage;

export type AdminChecklistRequirementFilter = "ALL" | AdminChecklistRequirement;

export type AdminChecklistStatusFilter = "ALL" | "ACTIVE" | "INACTIVE";

// 관리자 체크리스트 조회 응답

export interface AdminChecklistItem {
  itemId: number;

  stage: AdminChecklistStage;

  title: string;

  description: string | null;

  linkUrl: string | null;

  requirementType: AdminChecklistRequirement;

  isActive: boolean;

  sortOrder: number;

  createdAt: string;

  updatedAt: string;
}

// 체크리스트 등록 및 수정 요청

export interface AdminChecklistRequest {
  stage: AdminChecklistStage;

  title: string;

  description: string | null;

  linkUrl: string | null;

  requirementType: AdminChecklistRequirement;

  sortOrder: number;
}

// 활성화 여부 변경 요청

export interface AdminChecklistStatusRequest {
  isActive: boolean;
}

// =====================================
// 외부 데이터 현황
// =====================================

export interface AdminDataStatus {
  dataCode: string;

  dataName: string;

  totalCount: number;

  earliestPeriod: string | null;

  latestPeriod: string | null;

  lastUpdatedAt: string | null;
}

// =====================================
// 배치 작업 관리
// =====================================

export type AdminBatchJobName =
  | "APT_SALE"
  | "APT_RENT"
  | "RH_SALE"
  | "RH_RENT"
  | "REGION_STATS";

export type AdminBatchStatus = "RUNNING" | "SUCCESS" | "FAILED";

export interface AdminBatchJob {
  batchJobLogId: number;

  jobName: AdminBatchJobName;

  sggCd: string | null;

  targetYm: string | null;

  status: AdminBatchStatus;

  totalCount: number | null;

  fetchedCount: number;

  savedCount: number;

  failedCount: number;

  retryCount: number;

  errorMessage: string | null;

  startedAt: string;

  finishedAt: string | null;

  createdAt: string;

  updatedAt: string;
}

export interface AdminBatchSearch {
  jobName?: AdminBatchJobName;

  status?: AdminBatchStatus;

  sggCd?: string;

  targetYm?: string;

  page?: number;

  size?: number;
}
