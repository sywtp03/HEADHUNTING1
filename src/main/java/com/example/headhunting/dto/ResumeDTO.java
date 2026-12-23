package com.example.headhunting.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

// RESUME 테이블 1개의 행의 데이터를 담는 클래스
@Data
@NoArgsConstructor
public class ResumeDTO {
	private int resumeId;
	private int memberId;
	private String title;			// 이력서 제목
	private String intro;			// 자기소개
	private String desiredJob;		// 희망 직무
	private String desiredSalary;	// 희망 연봉
	private String isPublic;		// 공개 여부 : Y(공개) / N(비공개)
	private String createdAt;
	private String updatedAt;
	private String writerName;		// 작성자 이름 (MEMBER 조인 결과)
	private String writerEmail;		// 작성자 이메일 (지원한 기업회원에게만 표시)
	private String writerPhone;		// 작성자 전화번호 (지원한 기업회원에게만 표시)
}
