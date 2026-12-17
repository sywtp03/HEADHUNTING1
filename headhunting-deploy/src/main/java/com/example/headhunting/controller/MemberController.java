package com.example.headhunting.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.headhunting.dto.MemberDTO;
import com.example.headhunting.service.MemberService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/members")
public class MemberController {

	@Autowired
	private MemberService memberService;

//	회원가입 폼으로 이동 GET /members/join
	@GetMapping("/join")
	public String joinForm() {
		return "members/join";
	}

//	회원가입 처리 POST /members/join
	@PostMapping("/join")
	public String join(MemberDTO memberDTO,
					@RequestParam("passwordConfirm") String passwordConfirm,
					RedirectAttributes redirectAttributes) {

//		1) 회원 유형 확인 : PERSONAL(개인) 또는 COMPANY(기업)만 가능
		boolean isCompany = "COMPANY".equals(memberDTO.getMemberType());
		boolean isPersonal = "PERSONAL".equals(memberDTO.getMemberType());
		if(!isCompany && !isPersonal) {
			redirectAttributes.addFlashAttribute("errorMsg", "회원 유형을 선택해 주세요.");
			return "redirect:/members/join";
		}

//		2) 공통 필수값 / 비밀번호 확인 (화면에서 막아도 서버가 한번 더 확인)
//		DB의 PASSWORD 컬럼이 VARCHAR2(20) 이므로 20자까지만 가능
		if(isBlank(memberDTO.getLoginId()) || isBlank(memberDTO.getPassword())
				|| isBlank(memberDTO.getEmail()) || isBlank(memberDTO.getName())
				|| memberDTO.getPassword().length() > 20
				|| !memberDTO.getPassword().equals(passwordConfirm)) {
			redirectAttributes.addFlashAttribute("errorMsg", "입력값을 다시 확인해 주세요. (필수 항목, 비밀번호 일치)");
			return "redirect:/members/join";
		}

//		3) 유형별 처리
		if(isCompany) {
//			기업회원은 담당자 연락처, 기업명, 사업자등록번호가 필수
			if(isBlank(memberDTO.getPhone()) || isBlank(memberDTO.getCompanyName())
					|| isBlank(memberDTO.getBusinessNo())) {
				redirectAttributes.addFlashAttribute("errorMsg", "기업회원은 담당자 연락처, 기업명, 사업자등록번호가 필수입니다.");
				return "redirect:/members/join";
			}
		} else {
//			개인회원은 기업 관련 값을 비움
			memberDTO.setCompanyName(null);
			memberDTO.setBusinessNo(null);
			memberDTO.setCompanyAddress(null);
		}

//		4) 아이디 중복확인 - DB에 이미 같은 아이디가 있으면 가입 불가
//		FlashAttribute() => 세션에 데이터를 잠깐 저장 다음 요청에서 꺼내 쓰자마자
//				자동으로 삭제됨
//				=> 새로고침하면 에러가 사라짐
		if(memberService.isLoginIdDuplicated(memberDTO.getLoginId())) {
			redirectAttributes.addFlashAttribute("errorMsg", "이미 사용 중인 아이디입니다. 다른 아이디를 입력해 주세요.");
			return "redirect:/members/join";
		}

		memberService.join(memberDTO);
		return "redirect:/members/login"; // 가입 완료 후 로그인 페이지로 이동
	}

//	아이디 중복 확인 (회원가입 화면 안에서 JavaScript가 호출) GET /members/check-id?loginId=...
//	@ResponseBody - 화면(HTML)이 아니라 값 자체("true" / "false")를 응답으로 돌려줌
//	사용 가능한 아이디면 true, 이미 있으면 false
	@GetMapping("/check-id")
	@ResponseBody
	public boolean checkId(@RequestParam("loginId") String loginId) {
		return !memberService.isLoginIdDuplicated(loginId);
	}

//	로그인 폼으로 이동 GET /members/login
	@GetMapping("/login")
	public String loginForm(HttpSession session) {
//		이미 로그인된 경우 메인으로 이동
		if(session.getAttribute("loginMember") != null) {
			return "redirect:/";
		}
		return "members/login";
	}

//	로그인 처리 POST /members/login
//	@RequestParam("loginId") -> 폼 input의 name 속성값으로 파라미터를 받음
//	login.html의 name="loginId"와 반드시 일치해야함
//	<input name="loginId"> -> @RequestParam("loginId") String loginId로
//	전달됨

//	세션 - 브라우저가 닫힐 때까지, 서버가 기억하고 있어야할 정보를 저장
	@PostMapping("/login")
	public String login(@RequestParam("loginId") String loginId,
						@RequestParam("pwd") String pwd,
						HttpSession session,
						RedirectAttributes redirectAttributes) {
//		DB에서 아이디 및 비밀번호 일치 여부 확인
		MemberDTO loginMember = memberService.login(loginId, pwd);

//		만약, loginMember에 null이 들어간 경우  -> 로그인 실패
		if(loginMember == null) {
//			에러 메시지를 가지고 로그인 페이지로 이동
			redirectAttributes.addFlashAttribute("error", "아이디 또는 비밀번호가 올바르지 않습니다.");
			return "redirect:/members/login";
		}

//		로그인 성공 - 세션에 회원 정보를 저장
		session.setAttribute("loginMember", loginMember);
		return "redirect:/";

	}

//	로그아웃 POST /members/logout
//	로그아웃은 서버의 세션 데이터를 바꾸는 요청이므로 링크(GET)가 아닌 form(POST)으로 요청
	@PostMapping("/logout")
	public String logout(HttpSession session) {
//		로그인된 회원 정보만 삭제
//		=> setAttribute()로 지정한 key로 삭제
		session.removeAttribute("loginMember");
		return "redirect:/";
	}

//	빈 값(null, 공백)인지 확인하는 메서드
	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

}
