package com.example.headhunting.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.headhunting.dto.CommunityDTO;
import com.example.headhunting.dto.MemberDTO;
import com.example.headhunting.service.CommunityService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/community")
public class CommunityController {

	@Autowired
	private CommunityService communityService;

//	게시글 목록  GET /community/list?type=title&keyword="검색어"&page=1
//
//	- @RequestParam(defaultValue="") - URL에 ?keyword가 없으면 빈 문자열 사용
//	- @RequestParam(defaultValue="1") - URL에 ?page가 없으면 자동으로 1 사용
	@GetMapping("/list")
	public String list(Model model,
					@RequestParam(name="type", defaultValue="title") String type,
					@RequestParam(name="keyword", defaultValue="") String keyword,
					@RequestParam(name="page", defaultValue="1") int page) {

		int size = 15; // 한 페이지에 표시할 게시글 수
		int offset = (page - 1) * size;  // OFFSET 계산
//		(1페이지 : 0, 2페이지 : 10, 3페이지 : 20,...)

//		게시글 목록 가져오기
		List<CommunityDTO> communityList = communityService.getCommunityList(type, keyword, offset, size);

//		전체 페이지 수 계산
//		ex)  게시글 : 25개 / 10  = 2.5 -> 올림 => 3페이지 필요
		int totalCount = communityService.getCommunityCount(type, keyword); // 게시글 수
		int totalPages = (int)Math.ceil((double)totalCount / size);
//		(int) 강제 형변환 : Math.ceil() 결과는 double타입이므로 int로 변환
//		+) 게시글 0개일때도 최소 1페이지 표시
		if(totalPages == 0) {
			totalPages = 1;
		}

//		Model.addAttribute("키", 값) - HTML파일에서 ${키}로 꺼내 쓸 수 있게 전달
		model.addAttribute("communityList", communityList);
		model.addAttribute("type", type); // 검색 기준을 화면 유지용으로 전달
		model.addAttribute("keyword", keyword); // 검색어를 화면 유지용으로 전달
		model.addAttribute("currentPage", page);  // 현재 페이지를 전달
		model.addAttribute("totalPages", totalPages); // 전체 페이지를 전달

		return "community/list";
	}

//	게시글 상세보기 GET /community/detail/1
	@GetMapping("/detail/{communityId}")
	public String detail(@PathVariable("communityId") int communityId,
						Model model, HttpSession session) {

//		상세보기를 열 때마다 조회수 + 1
//		-> 조회수 증가와 게시글을 따로 호출하는 이유
//		  : 먼저 조회수를 올린 뒤 최신 조회수가 반영된 데이터를 가져오기 위해
		communityService.incrementViews(communityId);

		CommunityDTO community = communityService.getCommunityById(communityId);
//		없는 게시글 번호로 들어오면 목록으로 이동
		if(community == null) {
			return "redirect:/community/list";
		}
		model.addAttribute("community", community);

//		로그인한 회원이 상세페이지로 들어온 경우
//		-> 세션에 로그인한 멤버의 MemberDTO가 있는 경우
		if(session.getAttribute("loginMember") != null) {
//			 로그인한 회원의 memberId꺼내기
//			 -> Model에 로그인 회원 번호를 담아 화면에 전달
			 MemberDTO loginMember = (MemberDTO)session.getAttribute("loginMember");
			 int loginMemberId = loginMember.getMemberId();
			 model.addAttribute("loginMemberId", loginMemberId);
		}

		return "community/detail";
	}

//	게시글 작성 폼으로 이동 GET  /community/write(로그인 필요)
	@GetMapping("/write")
	public String writeForm(HttpSession session) {

//		로그인이 되지 않았을 경우, 로그인 페이지로 이동
		if(session.getAttribute("loginMember") == null) {
			return "redirect:/members/login";
		}

		return "community/write";
	}

//	게시글 작성 POST /community/write
	@PostMapping("/write")
	public String write(CommunityDTO communityDTO, HttpSession session) {
//		로그인 회원 정보 꺼내기
		MemberDTO loginMember = (MemberDTO)session.getAttribute("loginMember");

//		로그인이 되어 있지 않은 경우 로그인 페이지로 돌려보내기
		if(loginMember == null) {
			return "redirect:/members/login";
		}

//		작성자 번호를 세션에서 꺼내 DTO에 설정
//		[왜 폼에서 작성자 번호를 받지 않는지??]
//		HTML 폼 데이터는 브라우저 개발자 도구로 쉽게 변조할 수 있다
//		따라서 작성자 번호처럼 중요한 값은 반드시 서버(세션)에서 직접 가져와 설정하는 것이
//		안전한 방식이다
		communityDTO.setMemberId(loginMember.getMemberId());
		communityService.insertCommunity(communityDTO);

//		추가된 후 게시글 목록 페이지로 이동
//		-> 추가가 중복처리 되지 않게 리다이렉트로 이동
		return "redirect:/community/list";

	}

//	게시글 수정 페이지 이동 GET /community/edit/1 (로그인 + 작성자만)
	@GetMapping("/edit/{communityId}")
	public String editForm(@PathVariable("communityId") int communityId,
						HttpSession session, Model model) {
//		세션에서 로그인 회원 정보 꺼내기
		MemberDTO loginMember = (MemberDTO)session.getAttribute("loginMember");

//		1) 로그인 확인
		if(loginMember == null) { // 로그인이 안된 상태
			return "redirect:/members/login";
		}

//		2) 기존 게시글 정보 가져오기
		CommunityDTO community = communityService.getCommunityById(communityId);
		if(community == null) {
			return "redirect:/community/list";
		}

//		3) 작성자 확인 : 로그인 회원 번호와 게시글 작성자 번호 비교
//		다르면 수정 권한 없음 -> 상세보기로 돌려보냄
		if(community.getMemberId() != loginMember.getMemberId()) {
			return "redirect:/community/detail/" + communityId;
		}

//		4) 해당 게시글 정보를 Model에 넣고 수정 페이지로 보내기
		model.addAttribute("community", community);
		return "community/edit";
	}

//	수정 처리 POST /community/update (폼의 hidden 으로 communityId 전달)
	@PostMapping("/update")
	public String update(CommunityDTO communityDTO, HttpSession session) {

//		작성자 본인인지 DB에서 한번 더 확인
//		[GET 요청에서도 확인했는데 또 함]
//			GET /community/edit/{id}에서 체크했지만,
//			브라우저 개발자 도구로 직접 POST 요청을 보내면 GET 체크를 우회할 수 있다
//			보안 원칙 : 화면에서 막는 것만으로는 충분하지 않다.
//				 	  서버가 항상 최종 판단을 해야한다

//		세션에서 로그인 회원 정보 꺼내기
		MemberDTO loginMember = (MemberDTO)session.getAttribute("loginMember");

//		1) 로그인 확인
		if(loginMember == null) { // 로그인이 안된 상태
			return "redirect:/members/login";
		}

//		2) 기존 게시글 정보 가져오기
		CommunityDTO community = communityService.getCommunityById(communityDTO.getCommunityId());
		if(community == null) {
			return "redirect:/community/list";
		}

//		3) 작성자 확인 : 로그인 회원 번호와 게시글 작성자 번호 비교
//		다르면 수정 권한 없음 -> 상세보기로 돌려보냄
		if(community.getMemberId() != loginMember.getMemberId()) {
			return "redirect:/community/detail/" + community.getCommunityId();
		}

		communityService.updateCommunity(communityDTO);
//		수정 완료 후 해당 게시글 상세페이지로 이동
		return "redirect:/community/detail/" + community.getCommunityId();

	}

//	게시글 삭제 POST /community/delete (로그인 + 작성자만)
//	(1) 로그인 확인 -> (2) 작성자 확인 -> (3) 삭제 처리 -> (4) 게시글 목록으로 이동
//	[삭제를 GET방식이 아닌 POST로 하는 이유]
//		GET 방식이면 <a href="/community/delete/1"> 링크 하나로 삭제가 실행된다
//		카톡 링크 미리보기처럼 URL을 방문하는 것만으로도 기록이 남아 삭제될 수 있어
//		위험하다 POST 방식은 <form method="post">를 통해서만 요청 가능하므로
//		더 안전하다
	@PostMapping("/delete")
	public String delete(@RequestParam("communityId") int communityId,
						HttpSession session) {

		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");

//		1) 로그인 확인
		if(loginMember == null) {
			return "redirect:/members/login";
		}
//		2) 작성자 확인
		CommunityDTO community = communityService.getCommunityById(communityId);
		if(community == null) {
			return "redirect:/community/list";
		}
		if(community.getMemberId() != loginMember.getMemberId()) {
			return "redirect:/community/detail/" + communityId;
		}
//		3) 삭제 실행
		communityService.deleteCommunity(communityId);
//		4) 삭제 완료 후 게시글 목록으로 이동
		return "redirect:/community/list";

	}

}
