package com.dhaman.campusplacement.application;
import com.dhaman.campusplacement.candidate.Candidate;
import com.dhaman.campusplacement.candidate.CandidateRepository;
import com.dhaman.campusplacement.common.DuplicateResourceException;
import com.dhaman.campusplacement.common.ResourceNotFoundException;
import com.dhaman.campusplacement.job.Job;
import com.dhaman.campusplacement.job.JobRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @Transactional
public class JobApplicationService {
 private final JobApplicationRepository applications;private final CandidateRepository candidates;private final JobRepository jobs;
 public JobApplicationService(JobApplicationRepository applications,CandidateRepository candidates,JobRepository jobs){this.applications=applications;this.candidates=candidates;this.jobs=jobs;}
 public JobApplicationResponse apply(ApplyRequest request){Candidate c=candidates.findById(request.candidateId()).orElseThrow(()->new ResourceNotFoundException("Candidate",request.candidateId()));Job j=jobs.findById(request.jobId()).orElseThrow(()->new ResourceNotFoundException("Job",request.jobId()));return createApplication(c,j);}
 public JobApplicationResponse applyForFirebaseUser(String uid,ApplyForJobRequest request){Candidate c=candidates.findByFirebaseUid(uid).orElseThrow(()->new ResourceNotFoundException("Student profile",uid));Job j=jobs.findById(request.jobId()).orElseThrow(()->new ResourceNotFoundException("Job",request.jobId()));return createApplication(c,j);}
 private JobApplicationResponse createApplication(Candidate c,Job j){if(!j.isActive())throw new IllegalStateException("This job is no longer accepting applications");if(applications.existsByCandidate_IdAndJob_Id(c.getId(),j.getId()))throw new DuplicateResourceException("This candidate has already applied for this job");return JobApplicationResponse.from(applications.save(new JobApplication(c,j)));}
 @Transactional(readOnly=true) public List<JobApplicationResponse> findForCandidate(Long id){if(!candidates.existsById(id))throw new ResourceNotFoundException("Candidate",id);return applications.findByCandidate_IdOrderByAppliedAtDesc(id).stream().map(JobApplicationResponse::from).toList();}
 @Transactional(readOnly=true) public List<JobApplicationResponse> findForFirebaseUser(String uid){Candidate c=candidates.findByFirebaseUid(uid).orElseThrow(()->new ResourceNotFoundException("Student profile",uid));return applications.findByCandidate_IdOrderByAppliedAtDesc(c.getId()).stream().map(JobApplicationResponse::from).toList();}
 @Transactional(readOnly=true) public List<JobApplicationResponse> findForJob(Long id){if(!jobs.existsById(id))throw new ResourceNotFoundException("Job",id);return applications.findByJob_IdOrderByAppliedAtDesc(id).stream().map(JobApplicationResponse::from).toList();}
 @Transactional(readOnly=true) public List<JobApplicationResponse> findForJob(Long id,String uid,boolean officer){Job job=jobs.findById(id).orElseThrow(()->new ResourceNotFoundException("Job",id));ensureOwner(job,uid,officer);return applications.findByJob_IdOrderByAppliedAtDesc(id).stream().map(JobApplicationResponse::from).toList();}
 public JobApplicationResponse updateStatus(Long id,ApplicationStatus next){return transition(getApplication(id),next);}
 public JobApplicationResponse updateStatus(Long id,ApplicationStatus next,String uid,boolean officer){JobApplication application=getApplication(id);ensureOwner(application.getJob(),uid,officer);return transition(application,next);}
 private JobApplication getApplication(Long id){return applications.findById(id).orElseThrow(()->new ResourceNotFoundException("Application",id));}
 private void ensureOwner(Job job,String uid,boolean officer){if(!officer&&(uid==null||!uid.equals(job.getCreatedByFirebaseUid())))throw new AccessDeniedException("Recruiters can view and manage applicants only for their own jobs");}
 private JobApplicationResponse transition(JobApplication application,ApplicationStatus next){ApplicationStatus current=application.getStatus();if(!isAllowedTransition(current,next))throw new IllegalStateException("Cannot change application status from "+current+" to "+next);application.setStatus(next);return JobApplicationResponse.from(applications.save(application));}
 private boolean isAllowedTransition(ApplicationStatus current,ApplicationStatus next){if(current==next)return true;return switch(current){case APPLIED->next==ApplicationStatus.UNDER_REVIEW||next==ApplicationStatus.REJECTED||next==ApplicationStatus.WITHDRAWN;case UNDER_REVIEW->next==ApplicationStatus.SHORTLISTED||next==ApplicationStatus.REJECTED;case SHORTLISTED->next==ApplicationStatus.HIRED||next==ApplicationStatus.REJECTED;case HIRED,REJECTED,WITHDRAWN->false;};}
}
