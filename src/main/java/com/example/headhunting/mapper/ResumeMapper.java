package com.example.headhunting.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.headhunting.dto.ResumeDTO;

@Mapper
public interface ResumeMapper {

//	내 이력서 목록
	List<ResumeDTO> selectByMember(@Param("memberId") int memberId);

//	공개된 이력서 목록 (기업회원이 열람)
	List<ResumeDTO> selectPublic();

//	이력서 1개 조회 (작성자 이름 포함)
	ResumeDTO selectById(@Param("resumeId") int resumeId);

	int insertResume(ResumeDTO resumeDTO);

//	수정 / 삭제는 member_id까지 조건에 넣어 본인 것만 처리
	int updateResume(ResumeDTO resumeDTO);

	int deleteResume(@Param("resumeId") int resumeId, @Param("memberId") int memberId);
}
