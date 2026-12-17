package com.example.headhunting.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

// COMMUNITY 테이블 1개의 행의 데이터를 담는 클래스
@Data
@NoArgsConstructor
public class CommunityDTO {
	private int communityId;
	private String title;		// 게시글 제목
	private String content;		// 게시글 내용
	private int views;			// 조회수
	private String createdAt;	// 작성일
	private String updatedAt;	// 수정일
	private int memberId;		// 작성자 번호

// DB컬럼에는 없지만 JOIN으로 가져올 필드
	private String writerName;	// 작성자 이름
//	COMMUNITY 테이블 컬럼은 아니지만
//	SQL에서 MEMBER테이블과 JOIN해 가져오는 값

}
