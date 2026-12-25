package com.ashkan.smartclinic.patient;
import com.ashkan.smartclinic.auth.TenantAccessService;
import com.ashkan.smartclinic.common.ApiException;
import com.ashkan.smartclinic.enterprise.BranchRepository;
import org.springframework.stereotype.Service;
import java.util.*;
@Service public class PatientService {
 private final PatientRepository repo; private final TenantAccessService tenants; private final BranchRepository branches;
 public PatientService(PatientRepository repo,TenantAccessService tenants,BranchRepository branches){this.repo=repo;this.tenants=tenants;this.branches=branches;}
 public List<Patient> all(String q,String username){Long scope=tenants.branchId(username);if(scope==null)return q==null||q.isBlank()?repo.findAll():repo.findByFullNameContainingIgnoreCaseOrPhoneContaining(q,q);return q==null||q.isBlank()?repo.findByBranchId(scope):repo.searchInBranch(scope,q);}
 public Patient get(Long id,String username){Patient p=repo.findById(id).orElseThrow(()->ApiException.notFound("Patient"));tenants.requireBranch(username,p.getBranchId());return p;}
 public Patient create(PatientRequest r,String username){Long branchId=resolveBranch(r.branchId(),username);if(repo.existsByEmailIgnoreCase(r.email()))throw ApiException.conflict("A patient with this email already exists");Patient p=new Patient(r.fullName(),r.email().toLowerCase(),r.phone(),r.birthDate(),r.gender(),r.address());p.assignBranch(branchId);return repo.save(p);}
 public Patient update(Long id,PatientRequest r,String username){Patient p=get(id,username);if(r.branchId()!=null&&!Objects.equals(r.branchId(),p.getBranchId()))throw ApiException.conflict("Moving a patient between branches is not supported");if(repo.existsByEmailIgnoreCaseAndIdNot(r.email(),id))throw ApiException.conflict("A patient with this email already exists");p.update(r.fullName(),r.email().toLowerCase(),r.phone(),r.birthDate(),r.gender(),r.address());return repo.save(p);}
 public void delete(Long id,String username){repo.delete(get(id,username));}
 public long count(){return repo.count();}
 public long count(String username){Long branch=tenants.branchId(username);return branch==null?repo.count():repo.countByBranchId(branch);}
 private Long resolveBranch(Long requested,String username){Long scope=tenants.branchId(username);if(scope!=null){if(requested!=null&&!scope.equals(requested))throw ApiException.notFound("Branch");return scope;}Long id=requested!=null?requested:branches.findByCodeIgnoreCase("DEFAULT").map(b->b.getId()).orElseThrow(()->ApiException.conflict("Create a branch before adding patients"));if(!branches.existsById(id))throw ApiException.notFound("Branch");return id;}
}
