package com.example.headhunting.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.headhunting.dto.ApplicationDTO;
import com.example.headhunting.mapper.ApplicationMapper;

@Service
public class ApplicationService {

//	지원 상태 (기업회원이 변경 가능한 값)
	public static final String[] STATUS_LIST = { "지원완료", "서류합격", "불합격" };

	@Autowired
	private ApplicationMapper applicationMapper;

//	마감 여부 : 마감일(yyyy-MM-dd) 다음 날부터 마감. 한국 시간 기준
	public static boolean isClosed(String deadline) {
		if (deadline == null || deadline.length() < 10) {
			return false;
		}
		try {
			LocalDate end = LocalDate.parse(deadline.substring(0, 10));
			return end.isBefore(LocalDate.now(ZoneId.of("Asia/Seoul")));
		} catch (Exception e) {
			return false;
		}
	}

	public static boolean isValidStatus(String status) {
		for (String s : STATUS_LIST) {
			if (s.equals(status)) {
				return true;
			}
		}
		return false;
	}

	public void apply(ApplicationDTO dto) { applicationMapper.insertApplication(dto); }

	public boolean exists(int jobId, int memberId) { return applicationMapper.countByJobAndMember(jobId, memberId) > 0; }

	public int countByJob(int jobId) { return applicationMapper.countByJob(jobId); }

	public List<ApplicationDTO> getMyApplications(int memberId) { return applicationMapper.selectByMember(memberId); }

	public List<ApplicationDTO> getCompanyJobs(int memberId) { return applicationMapper.selectCompanyJobs(memberId); }

	public List<ApplicationDTO> getApplicants(int jobId) { return applicationMapper.selectByJob(jobId); }

	public ApplicationDTO getApplication(int applyId) { return applicationMapper.selectById(applyId); }

	public void updateStatus(int applyId, String status) { applicationMapper.updateStatus(applyId, status); }

	public boolean cancel(int applyId, int memberId) { return applicationMapper.deleteApplication(applyId, memberId) > 0; }

	public int countByResume(int resumeId) { return applicationMapper.countByResume(resumeId); }

	public boolean canCompanyView(int resumeId, int companyMemberId) {
		return applicationMapper.countByResumeAndCompany(resumeId, companyMemberId) > 0;
	}
}
