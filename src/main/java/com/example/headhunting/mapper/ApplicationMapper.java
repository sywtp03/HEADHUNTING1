package com.example.headhunting.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.headhunting.dto.ApplicationDTO;

@Mapper
public interface ApplicationMapper {

	int insertApplication(ApplicationDTO applicationDTO);

//	이미 지원했는지 확인
	int countByJobAndMember(@Param("jobId") int jobId, @Param("memberId") int memberId);

//	공고별 지원자 수
	int countByJob(@Param("jobId") int jobId);

//	개인회원 : 내 지원 내역
	List<ApplicationDTO> selectByMember(@Param("memberId") int memberId);

//	기업회원 : 내 공고 목록 + 지원자 수
	List<ApplicationDTO> selectCompanyJobs(@Param("memberId") int memberId);

//	기업회원 : 공고 1개의 지원자 목록
	List<ApplicationDTO> selectByJob(@Param("jobId") int jobId);

	ApplicationDTO selectById(@Param("applyId") int applyId);

	int updateStatus(@Param("applyId") int applyId, @Param("status") String status);

//	지원 취소 : 본인 것 + '지원완료' 상태일 때만
	int deleteApplication(@Param("applyId") int applyId, @Param("memberId") int memberId);

//	이력서로 지원한 건수 (지원에 사용된 이력서는 삭제 불가)
	int countByResume(@Param("resumeId") int resumeId);

//	이 기업의 공고에 지원한 이력서인지 (비공개 이력서도 지원 기업은 열람)
	int countByResumeAndCompany(@Param("resumeId") int resumeId, @Param("companyMemberId") int companyMemberId);
}
