package com.example.headhunting.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.headhunting.dto.JobPostDTO;
import com.example.headhunting.dto.MemberDTO;
import com.example.headhunting.service.JobPostService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/jobs")
public class JobController {

	@Autowired
	private JobPostService jobPostService;

//	채용공고 상세보기 GET /jobs/detail/1
	@GetMapping("/detail/{jobId}")
	public String detail(@PathVariable("jobId") int jobId,
						Model model, HttpSession session) {

		JobPostDTO job = jobPostService.getJobPostById(jobId);
//		없는 공고번호로 들어오면 메인으로 이동
		if(job == null) {
			return "redirect:/";
		}
		model.addAttribute("job", job);

//		로그인한 회원이 상세페이지로 들어온 경우
//		-> 세션에 로그인한 멤버의 MemberDTO가 있는 경우
		if(session.getAttribute("loginMember") != null) {
//			 로그인한 회원의 memberId꺼내기
//			 -> Model에 로그인 회원 번호를 담아 화면에 전달
//			 화면에서 공고 작성자 번호(job.memberId)와 비교해 수정·삭제 버튼 표시 여부를 결정
			 MemberDTO loginMember = (MemberDTO)session.getAttribute("loginMember");
			 int loginMemberId = loginMember.getMemberId();
			 model.addAttribute("loginMemberId", loginMemberId);
		}

		return "jobs/detail";
	}

//	공고 등록 폼으로 이동 GET /jobs/write (기업회원만)
	@GetMapping("/write")
	public String writeForm(HttpSession session) {
		MemberDTO loginMember = (MemberDTO)session.getAttribute("loginMember");

//		로그인이 되지 않았을 경우, 로그인 페이지로 이동
		if(loginMember == null) {
			return "redirect:/members/login";
		}
//		개인회원인 경우, 메인으로 이동
		if(!loginMember.isCompany()) {
			return "redirect:/";
		}

		return "jobs/write";
	}

//	공고 등록 POST /jobs/write
	@PostMapping("/write")
	public String write(JobPostDTO jobPostDTO, HttpSession session) {
		MemberDTO loginMember = (MemberDTO)session.getAttribute("loginMember");

		if(loginMember == null) {
			return "redirect:/members/login";
		}
		if(!loginMember.isCompany()) {
			return "redirect:/";
		}

//		작성자 번호와 회사명은 폼에서 받지 않고 세션에서 직접 가져와 설정
//		(폼 데이터는 브라우저 개발자 도구로 쉽게 변조할 수 있기 때문)
		jobPostDTO.setMemberId(loginMember.getMemberId());
		jobPostDTO.setCompanyName(loginMember.getCompanyName());
		jobPostService.insertJobPost(jobPostDTO);

//		등록 후 메인으로 이동 -> 추가가 중복처리 되지 않게 리다이렉트로 이동
		return "redirect:/";
	}

//	공고 수정 페이지 이동 GET /jobs/edit/1 (로그인 + 작성자 본인만)
	@GetMapping("/edit/{jobId}")
	public String editForm(@PathVariable("jobId") int jobId,
						HttpSession session, Model model) {
		MemberDTO loginMember = (MemberDTO)session.getAttribute("loginMember");

//		1) 로그인 확인
		if(loginMember == null) {
			return "redirect:/members/login";
		}

//		2) 기존 공고 정보 가져오기
		JobPostDTO job = jobPostService.getJobPostById(jobId);
		if(job == null) {
			return "redirect:/";
		}
// 개인회원은 수정 페이지 접근 불가
if (!loginMember.isCompany()) {
    return "redirect:/";
}

		
//		3) 작성자 확인 : 로그인 회원 번호와 공고 작성자 번호 비교
//		다르면 수정 권한 없음 -> 상세보기로 돌려보냄
		if(job.getMemberId() != loginMember.getMemberId()) {
			return "redirect:/jobs/detail/" + jobId;
		}

//		4) 해당 공고 정보를 Model에 넣고 수정 페이지로 보내기
		model.addAttribute("job", job);
		return "jobs/edit";
	}

//	수정 처리 POST /jobs/update (폼의 hidden 으로 jobId 전달)
@PostMapping("/update")
public String update(JobPostDTO jobPostDTO, HttpSession session) {

    MemberDTO loginMember =
            (MemberDTO) session.getAttribute("loginMember");

   if (loginMember == null) {
    return "redirect:/members/login";
}

// 이 부분에 추가!
if (!loginMember.isCompany()) {
    return "redirect:/";
}

    JobPostDTO job =
            jobPostService.getJobPostById(jobPostDTO.getJobId());

    if (job == null) {
        return "redirect:/";
    }

    if (job.getMemberId() != loginMember.getMemberId()) {
        return "redirect:/jobs/detail/" + job.getJobId();
    }

    // 작성자 번호는 브라우저가 아닌 로그인 세션에서 설정
    jobPostDTO.setMemberId(loginMember.getMemberId());

    int result = jobPostService.updateJobPost(jobPostDTO);

    if (result != 1) {
        return "redirect:/jobs/detail/" + job.getJobId();
    }

    return "redirect:/jobs/detail/" + job.getJobId();
}

//	공고 삭제 POST /jobs/delete (로그인 + 작성자만)
//	(1) 로그인 확인 -> (2) 작성자 확인 -> (3) 삭제 처리 -> (4) 메인으로 이동
//	삭제는 GET이 아닌 POST(form)로 요청
@PostMapping("/delete")
public String delete(@RequestParam("jobId") int jobId,
                     HttpSession session) {

    MemberDTO loginMember =
            (MemberDTO) session.getAttribute("loginMember");

    if (loginMember == null) {
    return "redirect:/members/login";
}

// 이 부분에도 추가!
if (!loginMember.isCompany()) {
    return "redirect:/";
}

    JobPostDTO job = jobPostService.getJobPostById(jobId);

    if (job == null) {
        return "redirect:/";
    }

    if (job.getMemberId() != loginMember.getMemberId()) {
        return "redirect:/jobs/detail/" + jobId;
    }

    int result = jobPostService.deleteJobPost(
            jobId, loginMember.getMemberId());

    if (result != 1) {
        return "redirect:/jobs/detail/" + jobId;
    }

    return "redirect:/";
}

}
