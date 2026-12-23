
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
import com.example.headhunting.service.ApplicationService;
import com.example.headhunting.service.JobPostService;
import com.example.headhunting.service.ResumeService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/jobs")
public class JobController {

    @Autowired
    private JobPostService jobPostService;

    @Autowired
    private ApplicationService applicationService;

    @Autowired
    private ResumeService resumeService;

    // 채용공고 상세보기 GET /jobs/detail/1
    @GetMapping("/detail/{jobId}")
    public String detail(@PathVariable("jobId") int jobId,
                         Model model, HttpSession session) {

        JobPostDTO job = jobPostService.getJobPostById(jobId);

        // 존재하지 않는 공고번호인 경우 메인으로 이동
        if (job == null) {
            return "redirect:/";
        }

        model.addAttribute("job", job);

        // 마감 여부 (마감된 공고는 지원 불가)
        model.addAttribute("closed", ApplicationService.isClosed(job.getDeadline()));

        // 로그인 회원의 번호를 화면에 전달
        if (session.getAttribute("loginMember") != null) {
            MemberDTO loginMember =
                    (MemberDTO) session.getAttribute("loginMember");

            int loginMemberId = loginMember.getMemberId();
            model.addAttribute("loginMemberId", loginMemberId);

            // 지원하기 영역에 필요한 정보 전달
            if (loginMember.isCompany()) {
                // 공고를 등록한 기업회원 : 지원자 수
                if (loginMemberId == job.getMemberId()) {
                    model.addAttribute("applyCount", applicationService.countByJob(jobId));
                }
            } else {
                // 개인회원 : 내 이력서 목록, 이미 지원했는지 여부
                model.addAttribute("myResumes", resumeService.getMyResumes(loginMemberId));
                model.addAttribute("applied", applicationService.exists(jobId, loginMemberId));
            }
        }

        return "jobs/detail";
    }

    // 공고 등록 페이지 GET /jobs/write (기업회원만)
    @GetMapping("/write")
    public String writeForm(HttpSession session) {

        MemberDTO loginMember =
                (MemberDTO) session.getAttribute("loginMember");

        // 로그인 확인
        if (loginMember == null) {
            return "redirect:/members/login";
        }

        // 기업회원 확인
        if (!loginMember.isCompany()) {
            return "redirect:/";
        }

        return "jobs/write";
    }

    // 공고 등록 POST /jobs/write
    @PostMapping("/write")
    public String write(JobPostDTO jobPostDTO, HttpSession session) {

        MemberDTO loginMember =
                (MemberDTO) session.getAttribute("loginMember");

        // 로그인 확인
        if (loginMember == null) {
            return "redirect:/members/login";
        }

        // 기업회원 확인
        if (!loginMember.isCompany()) {
            return "redirect:/";
        }

        // 작성자 번호와 회사명은 세션에서 설정
        jobPostDTO.setMemberId(loginMember.getMemberId());
        jobPostDTO.setCompanyName(loginMember.getCompanyName());

        jobPostService.insertJobPost(jobPostDTO);

        return "redirect:/";
    }

    // 공고 수정 페이지 GET /jobs/edit/1
    @GetMapping("/edit/{jobId}")
    public String editForm(@PathVariable("jobId") int jobId,
                           HttpSession session, Model model) {

        MemberDTO loginMember =
                (MemberDTO) session.getAttribute("loginMember");

        // 1. 로그인 확인
        if (loginMember == null) {
            return "redirect:/members/login";
        }

        // 2. 기업회원 확인
        if (!loginMember.isCompany()) {
            return "redirect:/";
        }

        // 3. 기존 공고 정보 가져오기
        JobPostDTO job = jobPostService.getJobPostById(jobId);

        if (job == null) {
            return "redirect:/";
        }

        // 4. 작성자 본인 확인
        if (job.getMemberId() != loginMember.getMemberId()) {
            return "redirect:/jobs/detail/" + jobId;
        }

        // 5. 수정 페이지에 공고 정보 전달
        model.addAttribute("job", job);

        return "jobs/edit";
    }

    // 공고 수정 처리 POST /jobs/update
    @PostMapping("/update")
    public String update(JobPostDTO jobPostDTO, HttpSession session) {

        MemberDTO loginMember =
                (MemberDTO) session.getAttribute("loginMember");

        // 1. 로그인 확인
        if (loginMember == null) {
            return "redirect:/members/login";
        }

        // 2. 기업회원 확인
        if (!loginMember.isCompany()) {
            return "redirect:/";
        }

        // 3. 기존 공고 정보 가져오기
        JobPostDTO job =
                jobPostService.getJobPostById(jobPostDTO.getJobId());

        if (job == null) {
            return "redirect:/";
        }

        // 4. 작성자 본인 확인
        if (job.getMemberId() != loginMember.getMemberId()) {
            return "redirect:/jobs/detail/" + job.getJobId();
        }

        // 5. 작성자 번호는 세션에서 설정
        jobPostDTO.setMemberId(loginMember.getMemberId());

        // 6. DB 수정 처리
        int result = jobPostService.updateJobPost(jobPostDTO);

        if (result != 1) {
            return "redirect:/jobs/detail/" + job.getJobId();
        }

        return "redirect:/jobs/detail/" + job.getJobId();
    }

    // 공고 삭제 POST /jobs/delete
    @PostMapping("/delete")
    public String delete(@RequestParam("jobId") int jobId,
                         HttpSession session) {

        MemberDTO loginMember =
                (MemberDTO) session.getAttribute("loginMember");

        // 1. 로그인 확인
        if (loginMember == null) {
            return "redirect:/members/login";
        }

        // 2. 기업회원 확인
        if (!loginMember.isCompany()) {
            return "redirect:/";
        }

        // 3. 기존 공고 정보 가져오기
        JobPostDTO job = jobPostService.getJobPostById(jobId);

        if (job == null) {
            return "redirect:/";
        }

        // 4. 작성자 본인 확인
        if (job.getMemberId() != loginMember.getMemberId()) {
            return "redirect:/jobs/detail/" + jobId;
        }

        // 5. 작성자 번호까지 확인하여 DB 삭제
        int result = jobPostService.deleteJobPost(
                jobId, loginMember.getMemberId());

        if (result != 1) {
            return "redirect:/jobs/detail/" + jobId;
        }

        return "redirect:/";
    }
}
