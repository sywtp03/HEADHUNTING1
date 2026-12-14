package com.example.headhunting.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.headhunting.dto.CommunityDTO;
import com.example.headhunting.mapper.CommunityMapper;

@Service
public class CommunityService {

	@Autowired
	private CommunityMapper communityMapper;

//	게시글 목록
//	- keyword가 빈 문자열이면 전체 목록, 내용이 있으면 검색 결과 반환
//	- offset, size를 받아 해당 페이지의 게시글 목록을 반환
	public List<CommunityDTO> getCommunityList(String type, String keyword, int offset, int size) {
		return communityMapper.selectAll(type, keyword, offset, size);
	}

//	전체 또는 검색 결과 게시글 수
	public int getCommunityCount(String type, String keyword) {
		return communityMapper.selectCount(type, keyword);
	}

//	상세 조회 : 게시글 번호로 1개 조회
	public CommunityDTO getCommunityById(int communityId) {
		return communityMapper.selectById(communityId);
	}

//	조회수 증가
	public void incrementViews(int communityId) {
		communityMapper.updateViews(communityId);
	}

//	게시글 등록
	public void insertCommunity(CommunityDTO communityDTO) {
		communityMapper.insertCommunity(communityDTO);
	}

//	게시글 수정
	public void updateCommunity(CommunityDTO communityDTO) {
		communityMapper.updateCommunity(communityDTO);
	}

//	게시글 삭제
	public void deleteCommunity(int communityId) {
		communityMapper.deleteCommunity(communityId);
	}

}
