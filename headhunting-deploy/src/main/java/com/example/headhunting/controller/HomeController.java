package com.example.headhunting.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.headhunting.dto.JobPostDTO;
import com.example.headhunting.service.JobPostService;

// 서버 루트 주소(localhost:8100)에 접속했을 때 메인 화면을 보여주는
// 컨트롤러
@Controller
public class HomeController {

	@Autowired
	private JobPostService jobPostService;

//	아무 경로 없이 서버 주소만 입력했을 때 ex: localhost:8100
//	메인 「이 공고, 놓치지 마세요!」 박스에 가장 최근 공고 1건을 보여줌
	@GetMapping("/")
	public String home(Model model) {
		JobPostDTO job = jobPostService.getLatestJobPost();
//		공고가 하나도 없으면 job은 null -> 화면에서 "등록된 공고가 없습니다" 표시
		model.addAttribute("job", job);
		return "main";
	}

}
