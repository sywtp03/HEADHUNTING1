package com.example.headhunting.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.headhunting.dto.ResumeDTO;
import com.example.headhunting.mapper.ResumeMapper;

@Service
public class ResumeService {

	@Autowired
	private ResumeMapper resumeMapper;

	public List<ResumeDTO> getMyResumes(int memberId) {
		return resumeMapper.selectByMember(memberId);
	}

	public List<ResumeDTO> getPublicResumes() {
		return resumeMapper.selectPublic();
	}

	public ResumeDTO getResume(int resumeId) {
		return resumeMapper.selectById(resumeId);
	}

	public void insertResume(ResumeDTO resumeDTO) {
		resumeMapper.insertResume(resumeDTO);
	}

	public void updateResume(ResumeDTO resumeDTO) {
		resumeMapper.updateResume(resumeDTO);
	}

	public void deleteResume(int resumeId, int memberId) {
		resumeMapper.deleteResume(resumeId, memberId);
	}
}
