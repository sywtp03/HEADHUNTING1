package com.example.headhunting.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

// JOB_POST 테이블 1개의 행의 데이터를 담는 클래스
@Data
@NoArgsConstructor
public class JobPostDTO {
	private int jobId;
	private int memberId;			// 공고를 등록한 기업회원 번호
	private String title;			// 공고 제목
	private String companyName;		// 회사명
	private String jobPosition;		// 모집 직무
	private String employmentType;	// 고용 형태
	private String career;			// 경력 조건
	private String education;		// 학력 조건
	private String location;		// 근무 지역
	private String salary;			// 급여
	private String deadline;		// 모집 마감일 (yyyy-MM-dd)
	private String content;			// 상세 내용
	private String createdAt;		// 등록일

}
