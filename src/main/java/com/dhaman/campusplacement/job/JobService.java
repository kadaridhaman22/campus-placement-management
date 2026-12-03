package com.dhaman.campusplacement.job;
import com.dhaman.campusplacement.common.ResourceNotFoundException;
import com.dhaman.campusplacement.security.PortalRole;
import com.dhaman.campusplacement.security.PortalUser;
import com.dhaman.campusplacement.security.PortalUserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service @Transactional
public class JobService {
 private final JobRepository jobs; private final PortalUserRepository portalUsers;
 public JobService(JobRepository jobs,PortalUserRepository portalUsers){this.jobs=jobs;this.portalUsers=portalUsers;}
 public JobResponse create(JobRequest request){return JobResponse.from(jobs.save(new Job(request.title(),request.company(),request.location(),request.description(),request.salaryRange())));}
 public JobResponse create(JobRequest request,String uid,boolean placementOfficer){
  String company=request.company();
  if(!placementOfficer){PortalUser recruiter=portalUsers.findByFirebaseUidAndActiveTrue(uid).filter(u->u.getRole()==PortalRole.RECRUITER).orElseThrow(()->new AccessDeniedException("An active recruiter account is required"));company=recruiter.getCompanyName();if(company==null||company.isBlank())throw new AccessDeniedException("The recruiter account has no approved company");}
  return JobResponse.from(jobs.save(new Job(request.title(),company,request.location(),request.description(),request.salaryRange(),uid)));
 }
 @Transactional(readOnly=true) public List<JobResponse> findAll(boolean activeOnly){List<Job> result=activeOnly?jobs.findByActiveTrueOrderByCreatedAtDesc():jobs.findAll();return result.stream().map(JobResponse::from).toList();}
 @Transactional(readOnly=true) public List<JobResponse> findOwnedByFirebaseUser(String uid){return jobs.findByCreatedByFirebaseUidOrderByCreatedAtDesc(uid).stream().map(JobResponse::from).toList();}
 @Transactional(readOnly=true) public JobResponse findById(Long id){return JobResponse.from(getJob(id));}
 public JobResponse update(Long id,JobRequest request){Job job=getJob(id);job.update(request.title(),request.company(),request.location(),request.description(),request.salaryRange());return JobResponse.from(jobs.save(job));}
 public JobResponse update(Long id,JobRequest request,String uid,boolean officer){Job job=getJob(id);ensureOwnerOrOfficer(job,uid,officer);String company=officer?request.company():job.getCompany();job.update(request.title(),company,request.location(),request.description(),request.salaryRange());return JobResponse.from(jobs.save(job));}
 public JobResponse close(Long id){Job job=getJob(id);job.close();return JobResponse.from(jobs.save(job));}
 public JobResponse close(Long id,String uid,boolean officer){Job job=getJob(id);ensureOwnerOrOfficer(job,uid,officer);job.close();return JobResponse.from(jobs.save(job));}
 private void ensureOwnerOrOfficer(Job job,String uid,boolean officer){if(!officer&&(uid==null||!uid.equals(job.getCreatedByFirebaseUid())))throw new AccessDeniedException("Recruiters can manage only their own job postings");}
 private Job getJob(Long id){return jobs.findById(id).orElseThrow(()->new ResourceNotFoundException("Job",id));}
}
