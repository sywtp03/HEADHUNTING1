package com.example.headhunting.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.headhunting.dto.JobPostDTO;
import com.example.headhunting.mapper.JobPostMapper;

@Service
public class JobPostService {

	@Autowired
	private JobPostMapper jobPostMapper;

//	메인에 보여줄 가장 최근 공고 1건
	public JobPostDTO getLatestJobPost() {
		return jobPostMapper.selectLatest();
	}

//	상세 조회 : 공고 번호로 1개 조회
	public JobPostDTO getJobPostById(int jobId) {
		return jobPostMapper.selectById(jobId);
	}

//	공고 등록
	public void insertJobPost(JobPostDTO jobPostDTO) {
		jobPostMapper.insertJobPost(jobPostDTO);
	}

//	공고 수정
	public void updateJobPost(JobPostDTO jobPostDTO) {
		jobPostMapper.updateJobPost(jobPostDTO);
	}

//	공고 삭제
	public void deleteJobPost(int jobId) {
		jobPostMapper.deleteJobPost(jobId);
	}

}
