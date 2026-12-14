package com.example.headhunting.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.headhunting.dto.CommunityDTO;

@Mapper
public interface CommunityMapper {

//	게시글 목록
//	type - 검색 기준(title : 제목, writer : 작성자)
//	keyword - 검색어(빈 문자열이면 전체 게시글 목록 반환)
//	offset - SQL 조회 시작 위치(1페이지 : 0, 2페이지 : 10, 3페이지 : 20...)
//	size - 한페이지에서 표시할 게시글 수
	List<CommunityDTO> selectAll(@Param("type") String type,
								@Param("keyword") String keyword,
								@Param("offset") int offset,
								@Param("size") int size);

//	전체 게시글 수 => 페이징, 검색 결과 수 계산에 사용
	int selectCount(@Param("type") String type,
					@Param("keyword") String keyword);

//	게시글 상세 조회
	CommunityDTO selectById(@Param("communityId") int communityId);

//	조회수 증가 -> 상세보기 화면을 열 때 호출
	void updateViews(@Param("communityId") int communityId);

//	게시글 추가
	void insertCommunity(CommunityDTO communityDTO);

//	게시글 수정 : 제목, 내용 수정
	void updateCommunity(CommunityDTO communityDTO);

//	게시글 삭제 : 게시글 번호에 해당하는 행 삭제
	void deleteCommunity(@Param("communityId") int communityId);

}
