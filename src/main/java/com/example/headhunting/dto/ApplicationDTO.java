package com.example.headhunting.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

// APPLICATION 테이블 1개의 행 + 화면 표시용 조인 결과를 담는 클래스
@Data
@NoArgsConstructor
public class ApplicationDTO {
	private int applyId;
	private int jobId;
	private int resumeId;
	private int memberId;			// 지원자 회원 번호
	private String status;			// 지원완료 / 서류합격 / 불합격
	private String appliedAt;

	// ---- 조인으로 가져오는 표시용 값 ----
	private String jobTitle;		// 공고 제목
	private String companyName;		// 회사명
	private String deadline;		// 공고 마감일
	private int jobMemberId;		// 공고를 등록한 기업회원 번호
	private String resumeTitle;		// 지원한 이력서 제목
	private String applicantName;	// 지원자 이름
	private String applicantEmail;	// 지원자 이메일
	private String applicantPhone;	// 지원자 연락처
	private int applyCount;			// 공고별 지원자 수
}
