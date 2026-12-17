package com.example.headhunting.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

// MEMBER 테이블 1개의 행의 데이터를 담는 클래스
// @Data - 모든 필드의 getter, setter 메서드 자동 생성, toString() 오버라이딩
// @NoArgsConstructor - 생성자 자동 생성
@Data
@NoArgsConstructor
public class MemberDTO {
	private int memberId;
	private String loginId;			// 로그인 아이디
	private String password;		// 비밀번호
	private String memberType;		// 회원 유형 : PERSONAL(개인) / COMPANY(기업)
	private String email;
	private String name;			// 이름 (기업회원은 담당자 이름)
	private String phone;			// 전화번호 (기업회원은 담당자 연락처)
	private String companyName;		// 기업명 (기업회원만)
	private String businessNo;		// 사업자등록번호 (기업회원만, DB 컬럼명은 BIZ_NUMBER)
	private String companyAddress;	// 기업 주소 (기업회원만)

//	기업회원인지 확인 - 화면과 컨트롤러에서 권한 확인에 사용
	public boolean isCompany() {
		return "COMPANY".equals(memberType);
	}

}
