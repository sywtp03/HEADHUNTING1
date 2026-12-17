package com.example.headhunting.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.headhunting.dto.JobPostDTO;

@Mapper
public interface JobPostMapper {

//	메인 「이 공고, 놓치지 마세요!」 : 가장 최근에 등록한 공고 1건 (없으면 null)
	JobPostDTO selectLatest();

//	공고 상세 조회
	JobPostDTO selectById(@Param("jobId") int jobId);

//	공고 등록
	void insertJobPost(JobPostDTO jobPostDTO);

//	공고 수정 : 작성자와 회사명을 제외한 내용 수정
	void updateJobPost(JobPostDTO jobPostDTO);

//	공고 삭제
	void deleteJobPost(@Param("jobId") int jobId);

}
