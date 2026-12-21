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

// 공고 수정 : 수정된 행의 개수 반환
int updateJobPost(JobPostDTO jobPostDTO);

// 공고 삭제 : 공고 번호와 작성자 번호 모두 확인
int deleteJobPost(
    @Param("jobId") int jobId,
    @Param("memberId") int memberId
);

}
