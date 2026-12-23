package com.example.headhunting.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.headhunting.dto.MemberDTO;
import com.example.headhunting.dto.ResumeDTO;
import com.example.headhunting.service.ApplicationService;
import com.example.headhunting.service.ResumeService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/resume")
public class ResumeController {

	@Autowired
	private ResumeService resumeService;
	@Autowired
	private ApplicationService applicationService;

//	개인회원 전용 : 비로그인 -> 로그인 페이지, 기업회원 -> 인재 이력서 목록
//	반환값이 null이면 이용 가능, 아니면 이동할 경로
	private String checkPersonal(MemberDTO loginMember) {
		if (loginMember == null) {
			return "redirect:/members/login";
		}
		if (loginMember.isCompany()) {
			return "redirect:/resume/public";
		}
		return null;
	}

//	입력값 정리 및 검증 : 문제가 있으면 오류 메시지, 없으면 null
//	(DB 컬럼 길이를 넘으면 500 오류가 나므로 미리 검사)
	private String validate(ResumeDTO dto) {
		if (dto.getTitle() != null) dto.setTitle(dto.getTitle().trim());
		if (dto.getTitle() == null || dto.getTitle().isEmpty()) {
			return "제목을 입력해 주세요.";
		}
		if (dto.getTitle().length() > 200) {
			return "제목은 200자 이내로 입력해 주세요.";
		}
		if (dto.getDesiredJob() != null && dto.getDesiredJob().length() > 100) {
			return "희망 직무는 100자 이내로 입력해 주세요.";
		}
		if (dto.getDesiredSalary() != null && dto.getDesiredSalary().length() > 50) {
			return "희망 연봉은 50자 이내로 입력해 주세요.";
		}
		if (dto.getIntro() != null && dto.getIntro().length() > 1300) {
			return "자기소개는 1300자 이내로 입력해 주세요.";
		}
//		공개 여부 : 'Y'가 아니면 모두 'N'
		dto.setIsPublic("Y".equals(dto.getIsPublic()) ? "Y" : "N");
		return null;
	}

//	내 이력서 목록 GET /resume/list
	@GetMapping("/list")
	public String list(HttpSession session, Model model) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		String redirect = checkPersonal(loginMember);
		if (redirect != null) return redirect;

		model.addAttribute("resumeList", resumeService.getMyResumes(loginMember.getMemberId()));
		return "resume/list";
	}

//	인재 이력서 목록 (공개된 것만) GET /resume/public  - 기업회원 전용
	@GetMapping("/public")
	public String publicList(HttpSession session, Model model) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		if (loginMember == null) return "redirect:/members/login";
		if (!loginMember.isCompany()) return "redirect:/resume/list";

		model.addAttribute("resumeList", resumeService.getPublicResumes());
		return "resume/public";
	}

//	이력서 상세 GET /resume/detail/{id}
//	- 작성자 본인 : 공개 여부와 관계없이 열람
//	- 기업회원 : 공개(Y)된 이력서, 또는 자기 회사 공고에 지원한 이력서
	@GetMapping("/detail/{id}")
	public String detail(@PathVariable("id") int id, HttpSession session, Model model) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		if (loginMember == null) return "redirect:/members/login";

		ResumeDTO resume = resumeService.getResume(id);
		String backUrl = loginMember.isCompany() ? "redirect:/resume/public" : "redirect:/resume/list";
		if (resume == null) return backUrl;

		boolean owner = resume.getMemberId() == loginMember.getMemberId();
		boolean companyCanView = loginMember.isCompany()
				&& ("Y".equals(resume.getIsPublic())
					|| applicationService.canCompanyView(id, loginMember.getMemberId()));
		if (!owner && !companyCanView) return backUrl;

		model.addAttribute("resume", resume);
		model.addAttribute("owner", owner);
		return "resume/detail";
	}

//	작성 폼 GET /resume/write
	@GetMapping("/write")
	public String writeForm(HttpSession session) {
		String redirect = checkPersonal((MemberDTO) session.getAttribute("loginMember"));
		if (redirect != null) return redirect;
		return "resume/write";
	}

//	작성 처리 POST /resume/write
	@PostMapping("/write")
	public String write(ResumeDTO resumeDTO, HttpSession session, Model model, RedirectAttributes ra) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		String redirect = checkPersonal(loginMember);
		if (redirect != null) return redirect;

		String error = validate(resumeDTO);
		if (error != null) {
//			입력한 내용을 유지한 채 작성 화면으로 다시 이동
			model.addAttribute("error", error);
			model.addAttribute("resume", resumeDTO);
			return "resume/write";
		}

//		작성자 번호는 폼이 아닌 세션에서 설정
		resumeDTO.setMemberId(loginMember.getMemberId());
		resumeService.insertResume(resumeDTO);
		ra.addFlashAttribute("msg", "이력서를 등록했습니다.");
		return "redirect:/resume/list";
	}

//	수정 폼 GET /resume/edit/{id}
	@GetMapping("/edit/{id}")
	public String editForm(@PathVariable("id") int id, HttpSession session, Model model) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		String redirect = checkPersonal(loginMember);
		if (redirect != null) return redirect;

		ResumeDTO resume = resumeService.getResume(id);
//		없는 이력서이거나 내 이력서가 아니면 목록으로
		if (resume == null || resume.getMemberId() != loginMember.getMemberId()) {
			return "redirect:/resume/list";
		}
		model.addAttribute("resume", resume);
		return "resume/edit";
	}

//	수정 처리 POST /resume/edit/{id}
	@PostMapping("/edit/{id}")
	public String edit(@PathVariable("id") int id, ResumeDTO resumeDTO, HttpSession session,
					   Model model, RedirectAttributes ra) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		String redirect = checkPersonal(loginMember);
		if (redirect != null) return redirect;

		resumeDTO.setResumeId(id);
		resumeDTO.setMemberId(loginMember.getMemberId());

		String error = validate(resumeDTO);
		if (error != null) {
			model.addAttribute("error", error);
			model.addAttribute("resume", resumeDTO);
			return "resume/edit";
		}

		resumeService.updateResume(resumeDTO);
		ra.addFlashAttribute("msg", "이력서를 수정했습니다.");
		return "redirect:/resume/list";
	}

//	삭제 처리 POST /resume/delete/{id}
//	공고에 지원한 이력서는 삭제할 수 없음 (지원 내역이 깨지지 않도록)
	@PostMapping("/delete/{id}")
	public String delete(@PathVariable("id") int id, HttpSession session, RedirectAttributes ra) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		String redirect = checkPersonal(loginMember);
		if (redirect != null) return redirect;

		if (applicationService.countByResume(id) > 0) {
			ra.addFlashAttribute("msg", "공고에 지원한 이력서는 삭제할 수 없습니다. (지원을 먼저 취소해 주세요)");
			return "redirect:/resume/list";
		}
		resumeService.deleteResume(id, loginMember.getMemberId());
		ra.addFlashAttribute("msg", "이력서를 삭제했습니다.");
		return "redirect:/resume/list";
	}
}
