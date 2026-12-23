package com.example.headhunting.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.headhunting.dto.ApplicationDTO;
import com.example.headhunting.dto.JobPostDTO;
import com.example.headhunting.dto.MemberDTO;
import com.example.headhunting.dto.ResumeDTO;
import com.example.headhunting.service.ApplicationService;
import com.example.headhunting.service.JobPostService;
import com.example.headhunting.service.ResumeService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/apply")
public class ApplicationController {

	@Autowired
	private ApplicationService applicationService;
	@Autowired
	private JobPostService jobPostService;
	@Autowired
	private ResumeService resumeService;

//	공고에 지원하기 POST /apply/{jobId}  (개인회원)
	@PostMapping("/{jobId}")
	public String apply(@PathVariable("jobId") int jobId,
						@RequestParam(value = "resumeId", required = false) Integer resumeId,
						HttpSession session, RedirectAttributes ra) {

		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		if (loginMember == null) return "redirect:/members/login";

		String back = "redirect:/jobs/detail/" + jobId;

		if (loginMember.isCompany()) {
			ra.addFlashAttribute("msg", "개인회원만 지원할 수 있습니다.");
			return back;
		}

		JobPostDTO job = jobPostService.getJobPostById(jobId);
		if (job == null) return "redirect:/";

		if (ApplicationService.isClosed(job.getDeadline())) {
			ra.addFlashAttribute("msg", "모집이 마감된 공고입니다.");
			return back;
		}
		if (resumeId == null) {
			ra.addFlashAttribute("msg", "지원할 이력서를 선택해 주세요.");
			return back;
		}

//		내 이력서인지 확인 (다른 사람의 이력서 번호를 보내도 지원되지 않도록)
		ResumeDTO resume = resumeService.getResume(resumeId);
		if (resume == null || resume.getMemberId() != loginMember.getMemberId()) {
			ra.addFlashAttribute("msg", "선택한 이력서를 사용할 수 없습니다.");
			return back;
		}
		if (applicationService.exists(jobId, loginMember.getMemberId())) {
			ra.addFlashAttribute("msg", "이미 지원한 공고입니다.");
			return back;
		}

		ApplicationDTO dto = new ApplicationDTO();
		dto.setJobId(jobId);
		dto.setResumeId(resumeId);
		dto.setMemberId(loginMember.getMemberId());
		applicationService.apply(dto);

		ra.addFlashAttribute("msg", "지원이 완료되었습니다. 내 지원내역에서 진행 상태를 확인할 수 있습니다.");
		return back;
	}

//	내 지원내역 GET /apply/my  (개인회원)
	@GetMapping("/my")
	public String my(HttpSession session, Model model) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		if (loginMember == null) return "redirect:/members/login";
		if (loginMember.isCompany()) return "redirect:/apply/manage";

		model.addAttribute("applyList", applicationService.getMyApplications(loginMember.getMemberId()));
		return "apply/my";
	}

//	지원 취소 POST /apply/cancel/{applyId}  (개인회원, '지원완료' 상태만)
	@PostMapping("/cancel/{applyId}")
	public String cancel(@PathVariable("applyId") int applyId, HttpSession session, RedirectAttributes ra) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		if (loginMember == null) return "redirect:/members/login";
		if (loginMember.isCompany()) return "redirect:/apply/manage";

		boolean ok = applicationService.cancel(applyId, loginMember.getMemberId());
		ra.addFlashAttribute("msg", ok ? "지원을 취소했습니다." : "이미 처리된 지원은 취소할 수 없습니다.");
		return "redirect:/apply/my";
	}

//	지원자 관리 : 내 공고 목록 GET /apply/manage  (기업회원)
	@GetMapping("/manage")
	public String manage(HttpSession session, Model model) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		if (loginMember == null) return "redirect:/members/login";
		if (!loginMember.isCompany()) return "redirect:/apply/my";

		model.addAttribute("jobList", applicationService.getCompanyJobs(loginMember.getMemberId()));
		return "apply/manage";
	}

//	공고 1개의 지원자 목록 GET /apply/job/{jobId}  (공고를 등록한 기업회원만)
	@GetMapping("/job/{jobId}")
	public String applicants(@PathVariable("jobId") int jobId, HttpSession session, Model model) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		if (loginMember == null) return "redirect:/members/login";
		if (!loginMember.isCompany()) return "redirect:/apply/my";

		JobPostDTO job = jobPostService.getJobPostById(jobId);
		if (job == null || job.getMemberId() != loginMember.getMemberId()) {
			return "redirect:/apply/manage";
		}
		model.addAttribute("job", job);
		model.addAttribute("applicants", applicationService.getApplicants(jobId));
		model.addAttribute("statusList", ApplicationService.STATUS_LIST);
		return "apply/applicants";
	}

//	지원 상태 변경 POST /apply/status  (공고를 등록한 기업회원만)
	@PostMapping("/status")
	public String updateStatus(@RequestParam("applyId") int applyId,
							   @RequestParam("status") String status,
							   HttpSession session, RedirectAttributes ra) {
		MemberDTO loginMember = (MemberDTO) session.getAttribute("loginMember");
		if (loginMember == null) return "redirect:/members/login";
		if (!loginMember.isCompany()) return "redirect:/apply/my";

		ApplicationDTO apply = applicationService.getApplication(applyId);
		if (apply == null || apply.getJobMemberId() != loginMember.getMemberId()) {
			return "redirect:/apply/manage";
		}
		if (!ApplicationService.isValidStatus(status)) {
			ra.addFlashAttribute("msg", "올바르지 않은 상태 값입니다.");
		} else {
			applicationService.updateStatus(applyId, status);
			ra.addFlashAttribute("msg", "지원 상태를 '" + status + "'(으)로 변경했습니다.");
		}
		return "redirect:/apply/job/" + apply.getJobId();
	}
}
