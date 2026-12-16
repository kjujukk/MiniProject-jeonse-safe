package org.cloud.jeonse.exception;

import org.springframework.http.HttpStatus;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

	BOARD_NOT_FOUND(
	    HttpStatus.NOT_FOUND,
	    "게시글을 찾을 수 없습니다."
		),
	
    INVALID_INPUT(
        HttpStatus.BAD_REQUEST,
        "입력값이 올바르지 않습니다."
    ),
    
    DUPLICATE_NICKNAME(
   	    HttpStatus.CONFLICT,
   	    "이미 사용 중인 닉네임입니다."
   	),

    UNAUTHORIZED(
        HttpStatus.UNAUTHORIZED,
        "로그인이 필요합니다."
    ),

    FORBIDDEN(
        HttpStatus.FORBIDDEN,
        "접근 권한이 없습니다."
    ),
    
    BATCH_JOB_NOT_FOUND(
    	    HttpStatus.NOT_FOUND,
    	    "존재하지 않는 배치 작업입니다."
    	),

    NOT_FOUND(
        HttpStatus.NOT_FOUND,
        "요청한 데이터를 찾을 수 없습니다."
    ),
    
    COMMENT_NOT_FOUND(
    	HttpStatus.NOT_FOUND,
    	"댓글을 찾을 수 없습니다."
    ),

    CONFLICT(
        HttpStatus.CONFLICT,
        "중복 데이터 또는 상태 충돌이 발생했습니다."
    ),

    TOO_MANY_REQUESTS(
        HttpStatus.TOO_MANY_REQUESTS,
        "요청 횟수를 초과했습니다."
    ),
    
    CHECKLIST_ITEM_NOT_FOUND(
    	    HttpStatus.NOT_FOUND,
    	    "존재하지 않는 체크리스트 항목입니다."
    	),

    INTERNAL_SERVER_ERROR(
        HttpStatus.INTERNAL_SERVER_ERROR,
        "서버 내부 오류가 발생했습니다."
    ),

    EXTERNAL_API_ERROR(
        HttpStatus.BAD_GATEWAY,
        "외부 API 연동 중 오류가 발생했습니다."
    ),

    SERVICE_UNAVAILABLE(
        HttpStatus.SERVICE_UNAVAILABLE,
        "서비스를 일시적으로 이용할 수 없습니다."
    );
	
	

    private final HttpStatus status;
    private final String message;
}